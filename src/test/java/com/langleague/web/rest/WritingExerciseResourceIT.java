package com.langleague.web.rest;

import static com.langleague.domain.WritingExerciseAsserts.*;
import static com.langleague.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.langleague.IntegrationTest;
import com.langleague.domain.WritingExercise;
import com.langleague.repository.WritingExerciseRepository;
import com.langleague.service.dto.WritingExerciseDTO;
import com.langleague.service.mapper.WritingExerciseMapper;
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
 * Integration tests for the {@link WritingExerciseResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class WritingExerciseResourceIT {

    private static final String DEFAULT_PROMPT = "AAAAAAAAAA";
    private static final String UPDATED_PROMPT = "BBBBBBBBBB";

    private static final String DEFAULT_WORD_LIMIT = "AAAAAAAAAA";
    private static final String UPDATED_WORD_LIMIT = "BBBBBBBBBB";

    private static final Integer DEFAULT_MAX_LENGTH = 1;
    private static final Integer UPDATED_MAX_LENGTH = 2;

    private static final String DEFAULT_SAMPLE_ANSWER = "AAAAAAAAAA";
    private static final String UPDATED_SAMPLE_ANSWER = "BBBBBBBBBB";

    private static final String ENTITY_API_URL = "/api/writing-exercises";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private WritingExerciseRepository writingExerciseRepository;

    @Autowired
    private WritingExerciseMapper writingExerciseMapper;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restWritingExerciseMockMvc;

    private WritingExercise writingExercise;

    private WritingExercise insertedWritingExercise;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static WritingExercise createEntity() {
        return new WritingExercise()
            .prompt(DEFAULT_PROMPT)
            .wordLimit(DEFAULT_WORD_LIMIT)
            .maxLength(DEFAULT_MAX_LENGTH)
            .sampleAnswer(DEFAULT_SAMPLE_ANSWER);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static WritingExercise createUpdatedEntity() {
        return new WritingExercise()
            .prompt(UPDATED_PROMPT)
            .wordLimit(UPDATED_WORD_LIMIT)
            .maxLength(UPDATED_MAX_LENGTH)
            .sampleAnswer(UPDATED_SAMPLE_ANSWER);
    }

    @BeforeEach
    void initTest() {
        writingExercise = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedWritingExercise != null) {
            writingExerciseRepository.delete(insertedWritingExercise);
            insertedWritingExercise = null;
        }
    }

    @Test
    @Transactional
    void createWritingExercise() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the WritingExercise
        WritingExerciseDTO writingExerciseDTO = writingExerciseMapper.toDto(writingExercise);
        var returnedWritingExerciseDTO = om.readValue(
            restWritingExerciseMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(writingExerciseDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            WritingExerciseDTO.class
        );

        // Validate the WritingExercise in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedWritingExercise = writingExerciseMapper.toEntity(returnedWritingExerciseDTO);
        assertWritingExerciseUpdatableFieldsEquals(returnedWritingExercise, getPersistedWritingExercise(returnedWritingExercise));

        insertedWritingExercise = returnedWritingExercise;
    }

    @Test
    @Transactional
    void createWritingExerciseWithExistingId() throws Exception {
        // Create the WritingExercise with an existing ID
        writingExercise.setId(1L);
        WritingExerciseDTO writingExerciseDTO = writingExerciseMapper.toDto(writingExercise);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restWritingExerciseMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(writingExerciseDTO)))
            .andExpect(status().isBadRequest());

        // Validate the WritingExercise in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void getAllWritingExercises() throws Exception {
        // Initialize the database
        insertedWritingExercise = writingExerciseRepository.saveAndFlush(writingExercise);

        // Get all the writingExerciseList
        restWritingExerciseMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(writingExercise.getId().intValue())))
            .andExpect(jsonPath("$.[*].prompt").value(hasItem(DEFAULT_PROMPT)))
            .andExpect(jsonPath("$.[*].wordLimit").value(hasItem(DEFAULT_WORD_LIMIT)))
            .andExpect(jsonPath("$.[*].maxLength").value(hasItem(DEFAULT_MAX_LENGTH)))
            .andExpect(jsonPath("$.[*].sampleAnswer").value(hasItem(DEFAULT_SAMPLE_ANSWER)));
    }

    @Test
    @Transactional
    void getWritingExercise() throws Exception {
        // Initialize the database
        insertedWritingExercise = writingExerciseRepository.saveAndFlush(writingExercise);

        // Get the writingExercise
        restWritingExerciseMockMvc
            .perform(get(ENTITY_API_URL_ID, writingExercise.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(writingExercise.getId().intValue()))
            .andExpect(jsonPath("$.prompt").value(DEFAULT_PROMPT))
            .andExpect(jsonPath("$.wordLimit").value(DEFAULT_WORD_LIMIT))
            .andExpect(jsonPath("$.maxLength").value(DEFAULT_MAX_LENGTH))
            .andExpect(jsonPath("$.sampleAnswer").value(DEFAULT_SAMPLE_ANSWER));
    }

    @Test
    @Transactional
    void getNonExistingWritingExercise() throws Exception {
        // Get the writingExercise
        restWritingExerciseMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingWritingExercise() throws Exception {
        // Initialize the database
        insertedWritingExercise = writingExerciseRepository.saveAndFlush(writingExercise);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the writingExercise
        WritingExercise updatedWritingExercise = writingExerciseRepository.findById(writingExercise.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedWritingExercise are not directly saved in db
        em.detach(updatedWritingExercise);
        updatedWritingExercise
            .prompt(UPDATED_PROMPT)
            .wordLimit(UPDATED_WORD_LIMIT)
            .maxLength(UPDATED_MAX_LENGTH)
            .sampleAnswer(UPDATED_SAMPLE_ANSWER);
        WritingExerciseDTO writingExerciseDTO = writingExerciseMapper.toDto(updatedWritingExercise);

        restWritingExerciseMockMvc
            .perform(
                put(ENTITY_API_URL_ID, writingExerciseDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(writingExerciseDTO))
            )
            .andExpect(status().isOk());

        // Validate the WritingExercise in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedWritingExerciseToMatchAllProperties(updatedWritingExercise);
    }

    @Test
    @Transactional
    void putNonExistingWritingExercise() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        writingExercise.setId(longCount.incrementAndGet());

        // Create the WritingExercise
        WritingExerciseDTO writingExerciseDTO = writingExerciseMapper.toDto(writingExercise);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restWritingExerciseMockMvc
            .perform(
                put(ENTITY_API_URL_ID, writingExerciseDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(writingExerciseDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the WritingExercise in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchWritingExercise() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        writingExercise.setId(longCount.incrementAndGet());

        // Create the WritingExercise
        WritingExerciseDTO writingExerciseDTO = writingExerciseMapper.toDto(writingExercise);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restWritingExerciseMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(writingExerciseDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the WritingExercise in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamWritingExercise() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        writingExercise.setId(longCount.incrementAndGet());

        // Create the WritingExercise
        WritingExerciseDTO writingExerciseDTO = writingExerciseMapper.toDto(writingExercise);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restWritingExerciseMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(writingExerciseDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the WritingExercise in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateWritingExerciseWithPatch() throws Exception {
        // Initialize the database
        insertedWritingExercise = writingExerciseRepository.saveAndFlush(writingExercise);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the writingExercise using partial update
        WritingExercise partialUpdatedWritingExercise = new WritingExercise();
        partialUpdatedWritingExercise.setId(writingExercise.getId());

        partialUpdatedWritingExercise.wordLimit(UPDATED_WORD_LIMIT).sampleAnswer(UPDATED_SAMPLE_ANSWER);

        restWritingExerciseMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedWritingExercise.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedWritingExercise))
            )
            .andExpect(status().isOk());

        // Validate the WritingExercise in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertWritingExerciseUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedWritingExercise, writingExercise),
            getPersistedWritingExercise(writingExercise)
        );
    }

    @Test
    @Transactional
    void fullUpdateWritingExerciseWithPatch() throws Exception {
        // Initialize the database
        insertedWritingExercise = writingExerciseRepository.saveAndFlush(writingExercise);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the writingExercise using partial update
        WritingExercise partialUpdatedWritingExercise = new WritingExercise();
        partialUpdatedWritingExercise.setId(writingExercise.getId());

        partialUpdatedWritingExercise
            .prompt(UPDATED_PROMPT)
            .wordLimit(UPDATED_WORD_LIMIT)
            .maxLength(UPDATED_MAX_LENGTH)
            .sampleAnswer(UPDATED_SAMPLE_ANSWER);

        restWritingExerciseMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedWritingExercise.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedWritingExercise))
            )
            .andExpect(status().isOk());

        // Validate the WritingExercise in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertWritingExerciseUpdatableFieldsEquals(
            partialUpdatedWritingExercise,
            getPersistedWritingExercise(partialUpdatedWritingExercise)
        );
    }

    @Test
    @Transactional
    void patchNonExistingWritingExercise() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        writingExercise.setId(longCount.incrementAndGet());

        // Create the WritingExercise
        WritingExerciseDTO writingExerciseDTO = writingExerciseMapper.toDto(writingExercise);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restWritingExerciseMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, writingExerciseDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(writingExerciseDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the WritingExercise in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchWritingExercise() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        writingExercise.setId(longCount.incrementAndGet());

        // Create the WritingExercise
        WritingExerciseDTO writingExerciseDTO = writingExerciseMapper.toDto(writingExercise);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restWritingExerciseMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(writingExerciseDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the WritingExercise in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamWritingExercise() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        writingExercise.setId(longCount.incrementAndGet());

        // Create the WritingExercise
        WritingExerciseDTO writingExerciseDTO = writingExerciseMapper.toDto(writingExercise);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restWritingExerciseMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(writingExerciseDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the WritingExercise in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteWritingExercise() throws Exception {
        // Initialize the database
        insertedWritingExercise = writingExerciseRepository.saveAndFlush(writingExercise);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the writingExercise
        restWritingExerciseMockMvc
            .perform(delete(ENTITY_API_URL_ID, writingExercise.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return writingExerciseRepository.count();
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

    protected WritingExercise getPersistedWritingExercise(WritingExercise writingExercise) {
        return writingExerciseRepository.findById(writingExercise.getId()).orElseThrow();
    }

    protected void assertPersistedWritingExerciseToMatchAllProperties(WritingExercise expectedWritingExercise) {
        assertWritingExerciseAllPropertiesEquals(expectedWritingExercise, getPersistedWritingExercise(expectedWritingExercise));
    }

    protected void assertPersistedWritingExerciseToMatchUpdatableProperties(WritingExercise expectedWritingExercise) {
        assertWritingExerciseAllUpdatablePropertiesEquals(expectedWritingExercise, getPersistedWritingExercise(expectedWritingExercise));
    }
}
