package com.langleague.web.rest;

import static com.langleague.domain.MediaFileAsserts.*;
import static com.langleague.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.langleague.IntegrationTest;
import com.langleague.domain.MediaFile;
import com.langleague.repository.MediaFileRepository;
import com.langleague.service.dto.MediaFileDTO;
import com.langleague.service.mapper.MediaFileMapper;
import jakarta.persistence.EntityManager;
import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/**
 * Integration tests for the {@link MediaFileResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class MediaFileResourceIT {

    private static final String DEFAULT_FILE_NAME = "AAAAAAAAAA";
    private static final String UPDATED_FILE_NAME = "BBBBBBBBBB";

    private static final String DEFAULT_FILE_TYPE = "AAAAAAAAAA";
    private static final String UPDATED_FILE_TYPE = "BBBBBBBBBB";

    private static final String DEFAULT_URL = "AAAAAAAAAA";
    private static final String UPDATED_URL = "BBBBBBBBBB";

    private static final String ENTITY_API_URL = "/api/media-files";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private MediaFileRepository mediaFileRepository;

    @Autowired
    private MediaFileMapper mediaFileMapper;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restMediaFileMockMvc;

    private MediaFile mediaFile;

    private MediaFile insertedMediaFile;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static MediaFile createEntity() {
        return new MediaFile().fileName(DEFAULT_FILE_NAME).fileType(DEFAULT_FILE_TYPE).url(DEFAULT_URL);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static MediaFile createUpdatedEntity() {
        return new MediaFile().fileName(UPDATED_FILE_NAME).fileType(UPDATED_FILE_TYPE).url(UPDATED_URL);
    }

    @BeforeEach
    void initTest() {
        mediaFile = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedMediaFile != null) {
            mediaFileRepository.delete(insertedMediaFile);
            insertedMediaFile = null;
        }
    }

    @Test
    @Transactional
    void createMediaFile() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the MediaFile
        MediaFileDTO mediaFileDTO = mediaFileMapper.toDto(mediaFile);
        var returnedMediaFileDTO = om.readValue(
            restMediaFileMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(mediaFileDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            MediaFileDTO.class
        );

        // Validate the MediaFile in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedMediaFile = mediaFileMapper.toEntity(returnedMediaFileDTO);
        assertMediaFileUpdatableFieldsEquals(returnedMediaFile, getPersistedMediaFile(returnedMediaFile));

        insertedMediaFile = returnedMediaFile;
    }

    @Test
    @Transactional
    void createMediaFileWithExistingId() throws Exception {
        // Create the MediaFile with an existing ID
        mediaFile.setId(1L);
        MediaFileDTO mediaFileDTO = mediaFileMapper.toDto(mediaFile);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restMediaFileMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(mediaFileDTO)))
            .andExpect(status().isBadRequest());

        // Validate the MediaFile in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void getAllMediaFiles() throws Exception {
        // Initialize the database
        insertedMediaFile = mediaFileRepository.saveAndFlush(mediaFile);

        // Get all the mediaFileList
        restMediaFileMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(mediaFile.getId().intValue())))
            .andExpect(jsonPath("$.[*].fileName").value(hasItem(DEFAULT_FILE_NAME)))
            .andExpect(jsonPath("$.[*].fileType").value(hasItem(DEFAULT_FILE_TYPE)))
            .andExpect(jsonPath("$.[*].url").value(hasItem(DEFAULT_URL)));
    }

    @Test
    @Transactional
    void getMediaFile() throws Exception {
        // Initialize the database
        insertedMediaFile = mediaFileRepository.saveAndFlush(mediaFile);

        // Get the mediaFile
        restMediaFileMockMvc
            .perform(get(ENTITY_API_URL_ID, mediaFile.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(mediaFile.getId().intValue()))
            .andExpect(jsonPath("$.fileName").value(DEFAULT_FILE_NAME))
            .andExpect(jsonPath("$.fileType").value(DEFAULT_FILE_TYPE))
            .andExpect(jsonPath("$.url").value(DEFAULT_URL));
    }

    @Test
    @Transactional
    void getNonExistingMediaFile() throws Exception {
        // Get the mediaFile
        restMediaFileMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingMediaFile() throws Exception {
        // Initialize the database
        insertedMediaFile = mediaFileRepository.saveAndFlush(mediaFile);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the mediaFile
        MediaFile updatedMediaFile = mediaFileRepository.findById(mediaFile.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedMediaFile are not directly saved in db
        em.detach(updatedMediaFile);
        updatedMediaFile.fileName(UPDATED_FILE_NAME).fileType(UPDATED_FILE_TYPE).url(UPDATED_URL);
        MediaFileDTO mediaFileDTO = mediaFileMapper.toDto(updatedMediaFile);

        restMediaFileMockMvc
            .perform(
                put(ENTITY_API_URL_ID, mediaFileDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(mediaFileDTO))
            )
            .andExpect(status().isOk());

        // Validate the MediaFile in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedMediaFileToMatchAllProperties(updatedMediaFile);
    }

    @Test
    @Transactional
    void putNonExistingMediaFile() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        mediaFile.setId(longCount.incrementAndGet());

        // Create the MediaFile
        MediaFileDTO mediaFileDTO = mediaFileMapper.toDto(mediaFile);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restMediaFileMockMvc
            .perform(
                put(ENTITY_API_URL_ID, mediaFileDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(mediaFileDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the MediaFile in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchMediaFile() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        mediaFile.setId(longCount.incrementAndGet());

        // Create the MediaFile
        MediaFileDTO mediaFileDTO = mediaFileMapper.toDto(mediaFile);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restMediaFileMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(mediaFileDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the MediaFile in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamMediaFile() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        mediaFile.setId(longCount.incrementAndGet());

        // Create the MediaFile
        MediaFileDTO mediaFileDTO = mediaFileMapper.toDto(mediaFile);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restMediaFileMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(mediaFileDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the MediaFile in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateMediaFileWithPatch() throws Exception {
        // Initialize the database
        insertedMediaFile = mediaFileRepository.saveAndFlush(mediaFile);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the mediaFile using partial update
        MediaFile partialUpdatedMediaFile = new MediaFile();
        partialUpdatedMediaFile.setId(mediaFile.getId());

        partialUpdatedMediaFile.fileType(UPDATED_FILE_TYPE).url(UPDATED_URL);

        restMediaFileMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedMediaFile.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedMediaFile))
            )
            .andExpect(status().isOk());

        // Validate the MediaFile in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertMediaFileUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedMediaFile, mediaFile),
            getPersistedMediaFile(mediaFile)
        );
    }

    @Test
    @Transactional
    void fullUpdateMediaFileWithPatch() throws Exception {
        // Initialize the database
        insertedMediaFile = mediaFileRepository.saveAndFlush(mediaFile);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the mediaFile using partial update
        MediaFile partialUpdatedMediaFile = new MediaFile();
        partialUpdatedMediaFile.setId(mediaFile.getId());

        partialUpdatedMediaFile.fileName(UPDATED_FILE_NAME).fileType(UPDATED_FILE_TYPE).url(UPDATED_URL);

        restMediaFileMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedMediaFile.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedMediaFile))
            )
            .andExpect(status().isOk());

        // Validate the MediaFile in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertMediaFileUpdatableFieldsEquals(partialUpdatedMediaFile, getPersistedMediaFile(partialUpdatedMediaFile));
    }

    @Test
    @Transactional
    void patchNonExistingMediaFile() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        mediaFile.setId(longCount.incrementAndGet());

        // Create the MediaFile
        MediaFileDTO mediaFileDTO = mediaFileMapper.toDto(mediaFile);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restMediaFileMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, mediaFileDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(mediaFileDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the MediaFile in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchMediaFile() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        mediaFile.setId(longCount.incrementAndGet());

        // Create the MediaFile
        MediaFileDTO mediaFileDTO = mediaFileMapper.toDto(mediaFile);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restMediaFileMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(mediaFileDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the MediaFile in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamMediaFile() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        mediaFile.setId(longCount.incrementAndGet());

        // Create the MediaFile
        MediaFileDTO mediaFileDTO = mediaFileMapper.toDto(mediaFile);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restMediaFileMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(mediaFileDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the MediaFile in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteMediaFile() throws Exception {
        // Initialize the database
        insertedMediaFile = mediaFileRepository.saveAndFlush(mediaFile);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the mediaFile
        restMediaFileMockMvc
            .perform(delete(ENTITY_API_URL_ID, mediaFile.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return mediaFileRepository.count();
    }

    protected void assertIncrementedRepositoryCount(long countBefore) {
        assertThat(countBefore + 1).isEqualTo(getRepositoryCount());
    }

    protected void assertDecrementedRepositoryCount(long countBefore) {
        assertThat(countBefore - 1).isEqualTo(getRepositoryCount());
    }

    protected void assertSameRepositoryCount(long countBefore) {
        assertThat(countBefore).isEqualTo(getRepositoryCount());
    }

    protected MediaFile getPersistedMediaFile(MediaFile mediaFile) {
        return mediaFileRepository.findById(mediaFile.getId()).orElseThrow();
    }

    protected void assertPersistedMediaFileToMatchAllProperties(MediaFile expectedMediaFile) {
        assertMediaFileAllPropertiesEquals(expectedMediaFile, getPersistedMediaFile(expectedMediaFile));
    }

    protected void assertPersistedMediaFileToMatchUpdatableProperties(MediaFile expectedMediaFile) {
        assertMediaFileAllUpdatablePropertiesEquals(expectedMediaFile, getPersistedMediaFile(expectedMediaFile));
    }
}
