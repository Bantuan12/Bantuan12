package com.langleague.web.rest;

import static com.langleague.domain.LessonWordAsserts.*;
import static com.langleague.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.langleague.IntegrationTest;
import com.langleague.domain.LessonWord;
import com.langleague.repository.LessonWordRepository;
import com.langleague.service.dto.LessonWordDTO;
import com.langleague.service.mapper.LessonWordMapper;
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
 * Integration tests for the {@link LessonWordResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class LessonWordResourceIT {

    private static final String ENTITY_API_URL = "/api/lesson-words";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private LessonWordRepository lessonWordRepository;

    @Autowired
    private LessonWordMapper lessonWordMapper;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restLessonWordMockMvc;

    private LessonWord lessonWord;

    private LessonWord insertedLessonWord;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static LessonWord createEntity() {
        return new LessonWord();
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static LessonWord createUpdatedEntity() {
        return new LessonWord();
    }

    @BeforeEach
    void initTest() {
        lessonWord = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedLessonWord != null) {
            lessonWordRepository.delete(insertedLessonWord);
            insertedLessonWord = null;
        }
    }

    @Test
    @Transactional
    void createLessonWord() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the LessonWord
        LessonWordDTO lessonWordDTO = lessonWordMapper.toDto(lessonWord);
        var returnedLessonWordDTO = om.readValue(
            restLessonWordMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(lessonWordDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            LessonWordDTO.class
        );

        // Validate the LessonWord in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedLessonWord = lessonWordMapper.toEntity(returnedLessonWordDTO);
        assertLessonWordUpdatableFieldsEquals(returnedLessonWord, getPersistedLessonWord(returnedLessonWord));

        insertedLessonWord = returnedLessonWord;
    }

    @Test
    @Transactional
    void createLessonWordWithExistingId() throws Exception {
        // Create the LessonWord with an existing ID
        lessonWord.setId(1L);
        LessonWordDTO lessonWordDTO = lessonWordMapper.toDto(lessonWord);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restLessonWordMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(lessonWordDTO)))
            .andExpect(status().isBadRequest());

        // Validate the LessonWord in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void getAllLessonWords() throws Exception {
        // Initialize the database
        insertedLessonWord = lessonWordRepository.saveAndFlush(lessonWord);

        // Get all the lessonWordList
        restLessonWordMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(lessonWord.getId().intValue())));
    }

    @Test
    @Transactional
    void getLessonWord() throws Exception {
        // Initialize the database
        insertedLessonWord = lessonWordRepository.saveAndFlush(lessonWord);

        // Get the lessonWord
        restLessonWordMockMvc
            .perform(get(ENTITY_API_URL_ID, lessonWord.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(lessonWord.getId().intValue()));
    }

    @Test
    @Transactional
    void getNonExistingLessonWord() throws Exception {
        // Get the lessonWord
        restLessonWordMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingLessonWord() throws Exception {
        // Initialize the database
        insertedLessonWord = lessonWordRepository.saveAndFlush(lessonWord);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the lessonWord
        LessonWord updatedLessonWord = lessonWordRepository.findById(lessonWord.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedLessonWord are not directly saved in db
        em.detach(updatedLessonWord);
        LessonWordDTO lessonWordDTO = lessonWordMapper.toDto(updatedLessonWord);

        restLessonWordMockMvc
            .perform(
                put(ENTITY_API_URL_ID, lessonWordDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(lessonWordDTO))
            )
            .andExpect(status().isOk());

        // Validate the LessonWord in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedLessonWordToMatchAllProperties(updatedLessonWord);
    }

    @Test
    @Transactional
    void putNonExistingLessonWord() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        lessonWord.setId(longCount.incrementAndGet());

        // Create the LessonWord
        LessonWordDTO lessonWordDTO = lessonWordMapper.toDto(lessonWord);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restLessonWordMockMvc
            .perform(
                put(ENTITY_API_URL_ID, lessonWordDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(lessonWordDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the LessonWord in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchLessonWord() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        lessonWord.setId(longCount.incrementAndGet());

        // Create the LessonWord
        LessonWordDTO lessonWordDTO = lessonWordMapper.toDto(lessonWord);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restLessonWordMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(lessonWordDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the LessonWord in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamLessonWord() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        lessonWord.setId(longCount.incrementAndGet());

        // Create the LessonWord
        LessonWordDTO lessonWordDTO = lessonWordMapper.toDto(lessonWord);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restLessonWordMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(lessonWordDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the LessonWord in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateLessonWordWithPatch() throws Exception {
        // Initialize the database
        insertedLessonWord = lessonWordRepository.saveAndFlush(lessonWord);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the lessonWord using partial update
        LessonWord partialUpdatedLessonWord = new LessonWord();
        partialUpdatedLessonWord.setId(lessonWord.getId());

        restLessonWordMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedLessonWord.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedLessonWord))
            )
            .andExpect(status().isOk());

        // Validate the LessonWord in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertLessonWordUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedLessonWord, lessonWord),
            getPersistedLessonWord(lessonWord)
        );
    }

    @Test
    @Transactional
    void fullUpdateLessonWordWithPatch() throws Exception {
        // Initialize the database
        insertedLessonWord = lessonWordRepository.saveAndFlush(lessonWord);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the lessonWord using partial update
        LessonWord partialUpdatedLessonWord = new LessonWord();
        partialUpdatedLessonWord.setId(lessonWord.getId());

        restLessonWordMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedLessonWord.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedLessonWord))
            )
            .andExpect(status().isOk());

        // Validate the LessonWord in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertLessonWordUpdatableFieldsEquals(partialUpdatedLessonWord, getPersistedLessonWord(partialUpdatedLessonWord));
    }

    @Test
    @Transactional
    void patchNonExistingLessonWord() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        lessonWord.setId(longCount.incrementAndGet());

        // Create the LessonWord
        LessonWordDTO lessonWordDTO = lessonWordMapper.toDto(lessonWord);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restLessonWordMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, lessonWordDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(lessonWordDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the LessonWord in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchLessonWord() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        lessonWord.setId(longCount.incrementAndGet());

        // Create the LessonWord
        LessonWordDTO lessonWordDTO = lessonWordMapper.toDto(lessonWord);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restLessonWordMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(lessonWordDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the LessonWord in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamLessonWord() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        lessonWord.setId(longCount.incrementAndGet());

        // Create the LessonWord
        LessonWordDTO lessonWordDTO = lessonWordMapper.toDto(lessonWord);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restLessonWordMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(lessonWordDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the LessonWord in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteLessonWord() throws Exception {
        // Initialize the database
        insertedLessonWord = lessonWordRepository.saveAndFlush(lessonWord);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the lessonWord
        restLessonWordMockMvc
            .perform(delete(ENTITY_API_URL_ID, lessonWord.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return lessonWordRepository.count();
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

    protected LessonWord getPersistedLessonWord(LessonWord lessonWord) {
        return lessonWordRepository.findById(lessonWord.getId()).orElseThrow();
    }

    protected void assertPersistedLessonWordToMatchAllProperties(LessonWord expectedLessonWord) {
        assertLessonWordAllPropertiesEquals(expectedLessonWord, getPersistedLessonWord(expectedLessonWord));
    }

    protected void assertPersistedLessonWordToMatchUpdatableProperties(LessonWord expectedLessonWord) {
        assertLessonWordAllUpdatablePropertiesEquals(expectedLessonWord, getPersistedLessonWord(expectedLessonWord));
    }
}
