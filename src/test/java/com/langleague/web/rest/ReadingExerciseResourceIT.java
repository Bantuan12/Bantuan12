package com.langleague.web.rest;

import static com.langleague.domain.ReadingExerciseAsserts.*;
import static com.langleague.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.langleague.IntegrationTest;
import com.langleague.domain.ReadingExercise;
import com.langleague.repository.ReadingExerciseRepository;
import com.langleague.service.dto.ReadingExerciseDTO;
import com.langleague.service.mapper.ReadingExerciseMapper;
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
 * Integration tests for the {@link ReadingExerciseResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class ReadingExerciseResourceIT {

    private static final String DEFAULT_PASSAGE = "AAAAAAAAAA";
    private static final String UPDATED_PASSAGE = "BBBBBBBBBB";

    private static final String DEFAULT_QUESTION = "AAAAAAAAAA";
    private static final String UPDATED_QUESTION = "BBBBBBBBBB";

    private static final String DEFAULT_OPTIONS = "AAAAAAAAAA";
    private static final String UPDATED_OPTIONS = "BBBBBBBBBB";

    private static final String DEFAULT_CORRECT_ANSWER = "AAAAAAAAAA";
    private static final String UPDATED_CORRECT_ANSWER = "BBBBBBBBBB";

    private static final String ENTITY_API_URL = "/api/reading-exercises";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private ReadingExerciseRepository readingExerciseRepository;

    @Autowired
    private ReadingExerciseMapper readingExerciseMapper;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restReadingExerciseMockMvc;

    private ReadingExercise readingExercise;

    private ReadingExercise insertedReadingExercise;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static ReadingExercise createEntity() {
        return new ReadingExercise()
            .passage(DEFAULT_PASSAGE)
            .question(DEFAULT_QUESTION)
            .options(DEFAULT_OPTIONS)
            .correctAnswer(DEFAULT_CORRECT_ANSWER);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static ReadingExercise createUpdatedEntity() {
        return new ReadingExercise()
            .passage(UPDATED_PASSAGE)
            .question(UPDATED_QUESTION)
            .options(UPDATED_OPTIONS)
            .correctAnswer(UPDATED_CORRECT_ANSWER);
    }

    @BeforeEach
    void initTest() {
        readingExercise = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedReadingExercise != null) {
            readingExerciseRepository.delete(insertedReadingExercise);
            insertedReadingExercise = null;
        }
    }

    @Test
    @Transactional
    void createReadingExercise() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the ReadingExercise
        ReadingExerciseDTO readingExerciseDTO = readingExerciseMapper.toDto(readingExercise);
        var returnedReadingExerciseDTO = om.readValue(
            restReadingExerciseMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(readingExerciseDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            ReadingExerciseDTO.class
        );

        // Validate the ReadingExercise in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedReadingExercise = readingExerciseMapper.toEntity(returnedReadingExerciseDTO);
        assertReadingExerciseUpdatableFieldsEquals(returnedReadingExercise, getPersistedReadingExercise(returnedReadingExercise));

        insertedReadingExercise = returnedReadingExercise;
    }

    @Test
    @Transactional
    void createReadingExerciseWithExistingId() throws Exception {
        // Create the ReadingExercise with an existing ID
        readingExercise.setId(1L);
        ReadingExerciseDTO readingExerciseDTO = readingExerciseMapper.toDto(readingExercise);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restReadingExerciseMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(readingExerciseDTO)))
            .andExpect(status().isBadRequest());

        // Validate the ReadingExercise in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void getAllReadingExercises() throws Exception {
        // Initialize the database
        insertedReadingExercise = readingExerciseRepository.saveAndFlush(readingExercise);

        // Get all the readingExerciseList
        restReadingExerciseMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(readingExercise.getId().intValue())))
            .andExpect(jsonPath("$.[*].passage").value(hasItem(DEFAULT_PASSAGE)))
            .andExpect(jsonPath("$.[*].question").value(hasItem(DEFAULT_QUESTION)))
            .andExpect(jsonPath("$.[*].options").value(hasItem(DEFAULT_OPTIONS)))
            .andExpect(jsonPath("$.[*].correctAnswer").value(hasItem(DEFAULT_CORRECT_ANSWER)));
    }

    @Test
    @Transactional
    void getReadingExercise() throws Exception {
        // Initialize the database
        insertedReadingExercise = readingExerciseRepository.saveAndFlush(readingExercise);

        // Get the readingExercise
        restReadingExerciseMockMvc
            .perform(get(ENTITY_API_URL_ID, readingExercise.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(readingExercise.getId().intValue()))
            .andExpect(jsonPath("$.passage").value(DEFAULT_PASSAGE))
            .andExpect(jsonPath("$.question").value(DEFAULT_QUESTION))
            .andExpect(jsonPath("$.options").value(DEFAULT_OPTIONS))
            .andExpect(jsonPath("$.correctAnswer").value(DEFAULT_CORRECT_ANSWER));
    }

    @Test
    @Transactional
    void getNonExistingReadingExercise() throws Exception {
        // Get the readingExercise
        restReadingExerciseMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingReadingExercise() throws Exception {
        // Initialize the database
        insertedReadingExercise = readingExerciseRepository.saveAndFlush(readingExercise);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the readingExercise
        ReadingExercise updatedReadingExercise = readingExerciseRepository.findById(readingExercise.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedReadingExercise are not directly saved in db
        em.detach(updatedReadingExercise);
        updatedReadingExercise
            .passage(UPDATED_PASSAGE)
            .question(UPDATED_QUESTION)
            .options(UPDATED_OPTIONS)
            .correctAnswer(UPDATED_CORRECT_ANSWER);
        ReadingExerciseDTO readingExerciseDTO = readingExerciseMapper.toDto(updatedReadingExercise);

        restReadingExerciseMockMvc
            .perform(
                put(ENTITY_API_URL_ID, readingExerciseDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(readingExerciseDTO))
            )
            .andExpect(status().isOk());

        // Validate the ReadingExercise in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedReadingExerciseToMatchAllProperties(updatedReadingExercise);
    }

    @Test
    @Transactional
    void putNonExistingReadingExercise() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        readingExercise.setId(longCount.incrementAndGet());

        // Create the ReadingExercise
        ReadingExerciseDTO readingExerciseDTO = readingExerciseMapper.toDto(readingExercise);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restReadingExerciseMockMvc
            .perform(
                put(ENTITY_API_URL_ID, readingExerciseDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(readingExerciseDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ReadingExercise in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchReadingExercise() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        readingExercise.setId(longCount.incrementAndGet());

        // Create the ReadingExercise
        ReadingExerciseDTO readingExerciseDTO = readingExerciseMapper.toDto(readingExercise);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restReadingExerciseMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(readingExerciseDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ReadingExercise in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamReadingExercise() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        readingExercise.setId(longCount.incrementAndGet());

        // Create the ReadingExercise
        ReadingExerciseDTO readingExerciseDTO = readingExerciseMapper.toDto(readingExercise);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restReadingExerciseMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(readingExerciseDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the ReadingExercise in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateReadingExerciseWithPatch() throws Exception {
        // Initialize the database
        insertedReadingExercise = readingExerciseRepository.saveAndFlush(readingExercise);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the readingExercise using partial update
        ReadingExercise partialUpdatedReadingExercise = new ReadingExercise();
        partialUpdatedReadingExercise.setId(readingExercise.getId());

        partialUpdatedReadingExercise.passage(UPDATED_PASSAGE).question(UPDATED_QUESTION).options(UPDATED_OPTIONS);

        restReadingExerciseMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedReadingExercise.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedReadingExercise))
            )
            .andExpect(status().isOk());

        // Validate the ReadingExercise in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertReadingExerciseUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedReadingExercise, readingExercise),
            getPersistedReadingExercise(readingExercise)
        );
    }

    @Test
    @Transactional
    void fullUpdateReadingExerciseWithPatch() throws Exception {
        // Initialize the database
        insertedReadingExercise = readingExerciseRepository.saveAndFlush(readingExercise);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the readingExercise using partial update
        ReadingExercise partialUpdatedReadingExercise = new ReadingExercise();
        partialUpdatedReadingExercise.setId(readingExercise.getId());

        partialUpdatedReadingExercise
            .passage(UPDATED_PASSAGE)
            .question(UPDATED_QUESTION)
            .options(UPDATED_OPTIONS)
            .correctAnswer(UPDATED_CORRECT_ANSWER);

        restReadingExerciseMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedReadingExercise.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedReadingExercise))
            )
            .andExpect(status().isOk());

        // Validate the ReadingExercise in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertReadingExerciseUpdatableFieldsEquals(
            partialUpdatedReadingExercise,
            getPersistedReadingExercise(partialUpdatedReadingExercise)
        );
    }

    @Test
    @Transactional
    void patchNonExistingReadingExercise() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        readingExercise.setId(longCount.incrementAndGet());

        // Create the ReadingExercise
        ReadingExerciseDTO readingExerciseDTO = readingExerciseMapper.toDto(readingExercise);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restReadingExerciseMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, readingExerciseDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(readingExerciseDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ReadingExercise in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchReadingExercise() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        readingExercise.setId(longCount.incrementAndGet());

        // Create the ReadingExercise
        ReadingExerciseDTO readingExerciseDTO = readingExerciseMapper.toDto(readingExercise);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restReadingExerciseMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(readingExerciseDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ReadingExercise in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamReadingExercise() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        readingExercise.setId(longCount.incrementAndGet());

        // Create the ReadingExercise
        ReadingExerciseDTO readingExerciseDTO = readingExerciseMapper.toDto(readingExercise);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restReadingExerciseMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(readingExerciseDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the ReadingExercise in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteReadingExercise() throws Exception {
        // Initialize the database
        insertedReadingExercise = readingExerciseRepository.saveAndFlush(readingExercise);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the readingExercise
        restReadingExerciseMockMvc
            .perform(delete(ENTITY_API_URL_ID, readingExercise.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return readingExerciseRepository.count();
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

    protected ReadingExercise getPersistedReadingExercise(ReadingExercise readingExercise) {
        return readingExerciseRepository.findById(readingExercise.getId()).orElseThrow();
    }

    protected void assertPersistedReadingExerciseToMatchAllProperties(ReadingExercise expectedReadingExercise) {
        assertReadingExerciseAllPropertiesEquals(expectedReadingExercise, getPersistedReadingExercise(expectedReadingExercise));
    }

    protected void assertPersistedReadingExerciseToMatchUpdatableProperties(ReadingExercise expectedReadingExercise) {
        assertReadingExerciseAllUpdatablePropertiesEquals(expectedReadingExercise, getPersistedReadingExercise(expectedReadingExercise));
    }
}
