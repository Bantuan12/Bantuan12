package com.langleague.web.rest;

import static com.langleague.domain.ExerciseResultAsserts.*;
import static com.langleague.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.langleague.IntegrationTest;
import com.langleague.domain.ExerciseResult;
import com.langleague.repository.ExerciseResultRepository;
import com.langleague.service.dto.ExerciseResultDTO;
import com.langleague.service.mapper.ExerciseResultMapper;
import jakarta.persistence.EntityManager;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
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
 * Integration tests for the {@link ExerciseResultResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class ExerciseResultResourceIT {

    private static final String DEFAULT_EXERCISE_TYPE = "AAAAAAAAAA";
    private static final String UPDATED_EXERCISE_TYPE = "BBBBBBBBBB";

    private static final Integer DEFAULT_SCORE = 1;
    private static final Integer UPDATED_SCORE = 2;

    private static final String DEFAULT_ANSWER = "AAAAAAAAAA";
    private static final String UPDATED_ANSWER = "BBBBBBBBBB";

    private static final String DEFAULT_AUDIO_PATH = "AAAAAAAAAA";
    private static final String UPDATED_AUDIO_PATH = "BBBBBBBBBB";

    private static final Instant DEFAULT_SUBMITTED_AT = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_SUBMITTED_AT = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final String ENTITY_API_URL = "/api/exercise-results";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private ExerciseResultRepository exerciseResultRepository;

    @Autowired
    private ExerciseResultMapper exerciseResultMapper;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restExerciseResultMockMvc;

    private ExerciseResult exerciseResult;

    private ExerciseResult insertedExerciseResult;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static ExerciseResult createEntity() {
        return new ExerciseResult()
            .exerciseType(DEFAULT_EXERCISE_TYPE)
            .score(DEFAULT_SCORE)
            .answer(DEFAULT_ANSWER)
            .audioPath(DEFAULT_AUDIO_PATH)
            .submittedAt(DEFAULT_SUBMITTED_AT);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static ExerciseResult createUpdatedEntity() {
        return new ExerciseResult()
            .exerciseType(UPDATED_EXERCISE_TYPE)
            .score(UPDATED_SCORE)
            .answer(UPDATED_ANSWER)
            .audioPath(UPDATED_AUDIO_PATH)
            .submittedAt(UPDATED_SUBMITTED_AT);
    }

    @BeforeEach
    void initTest() {
        exerciseResult = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedExerciseResult != null) {
            exerciseResultRepository.delete(insertedExerciseResult);
            insertedExerciseResult = null;
        }
    }

    @Test
    @Transactional
    void createExerciseResult() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the ExerciseResult
        ExerciseResultDTO exerciseResultDTO = exerciseResultMapper.toDto(exerciseResult);
        var returnedExerciseResultDTO = om.readValue(
            restExerciseResultMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(exerciseResultDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            ExerciseResultDTO.class
        );

        // Validate the ExerciseResult in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedExerciseResult = exerciseResultMapper.toEntity(returnedExerciseResultDTO);
        assertExerciseResultUpdatableFieldsEquals(returnedExerciseResult, getPersistedExerciseResult(returnedExerciseResult));

        insertedExerciseResult = returnedExerciseResult;
    }

    @Test
    @Transactional
    void createExerciseResultWithExistingId() throws Exception {
        // Create the ExerciseResult with an existing ID
        exerciseResult.setId(1L);
        ExerciseResultDTO exerciseResultDTO = exerciseResultMapper.toDto(exerciseResult);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restExerciseResultMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(exerciseResultDTO)))
            .andExpect(status().isBadRequest());

        // Validate the ExerciseResult in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void getAllExerciseResults() throws Exception {
        // Initialize the database
        insertedExerciseResult = exerciseResultRepository.saveAndFlush(exerciseResult);

        // Get all the exerciseResultList
        restExerciseResultMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(exerciseResult.getId().intValue())))
            .andExpect(jsonPath("$.[*].exerciseType").value(hasItem(DEFAULT_EXERCISE_TYPE)))
            .andExpect(jsonPath("$.[*].score").value(hasItem(DEFAULT_SCORE)))
            .andExpect(jsonPath("$.[*].answer").value(hasItem(DEFAULT_ANSWER)))
            .andExpect(jsonPath("$.[*].audioPath").value(hasItem(DEFAULT_AUDIO_PATH)))
            .andExpect(jsonPath("$.[*].submittedAt").value(hasItem(DEFAULT_SUBMITTED_AT.toString())));
    }

    @Test
    @Transactional
    void getExerciseResult() throws Exception {
        // Initialize the database
        insertedExerciseResult = exerciseResultRepository.saveAndFlush(exerciseResult);

        // Get the exerciseResult
        restExerciseResultMockMvc
            .perform(get(ENTITY_API_URL_ID, exerciseResult.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(exerciseResult.getId().intValue()))
            .andExpect(jsonPath("$.exerciseType").value(DEFAULT_EXERCISE_TYPE))
            .andExpect(jsonPath("$.score").value(DEFAULT_SCORE))
            .andExpect(jsonPath("$.answer").value(DEFAULT_ANSWER))
            .andExpect(jsonPath("$.audioPath").value(DEFAULT_AUDIO_PATH))
            .andExpect(jsonPath("$.submittedAt").value(DEFAULT_SUBMITTED_AT.toString()));
    }

    @Test
    @Transactional
    void getNonExistingExerciseResult() throws Exception {
        // Get the exerciseResult
        restExerciseResultMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingExerciseResult() throws Exception {
        // Initialize the database
        insertedExerciseResult = exerciseResultRepository.saveAndFlush(exerciseResult);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the exerciseResult
        ExerciseResult updatedExerciseResult = exerciseResultRepository.findById(exerciseResult.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedExerciseResult are not directly saved in db
        em.detach(updatedExerciseResult);
        updatedExerciseResult
            .exerciseType(UPDATED_EXERCISE_TYPE)
            .score(UPDATED_SCORE)
            .answer(UPDATED_ANSWER)
            .audioPath(UPDATED_AUDIO_PATH)
            .submittedAt(UPDATED_SUBMITTED_AT);
        ExerciseResultDTO exerciseResultDTO = exerciseResultMapper.toDto(updatedExerciseResult);

        restExerciseResultMockMvc
            .perform(
                put(ENTITY_API_URL_ID, exerciseResultDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(exerciseResultDTO))
            )
            .andExpect(status().isOk());

        // Validate the ExerciseResult in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedExerciseResultToMatchAllProperties(updatedExerciseResult);
    }

    @Test
    @Transactional
    void putNonExistingExerciseResult() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        exerciseResult.setId(longCount.incrementAndGet());

        // Create the ExerciseResult
        ExerciseResultDTO exerciseResultDTO = exerciseResultMapper.toDto(exerciseResult);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restExerciseResultMockMvc
            .perform(
                put(ENTITY_API_URL_ID, exerciseResultDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(exerciseResultDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ExerciseResult in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchExerciseResult() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        exerciseResult.setId(longCount.incrementAndGet());

        // Create the ExerciseResult
        ExerciseResultDTO exerciseResultDTO = exerciseResultMapper.toDto(exerciseResult);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restExerciseResultMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(exerciseResultDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ExerciseResult in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamExerciseResult() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        exerciseResult.setId(longCount.incrementAndGet());

        // Create the ExerciseResult
        ExerciseResultDTO exerciseResultDTO = exerciseResultMapper.toDto(exerciseResult);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restExerciseResultMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(exerciseResultDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the ExerciseResult in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateExerciseResultWithPatch() throws Exception {
        // Initialize the database
        insertedExerciseResult = exerciseResultRepository.saveAndFlush(exerciseResult);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the exerciseResult using partial update
        ExerciseResult partialUpdatedExerciseResult = new ExerciseResult();
        partialUpdatedExerciseResult.setId(exerciseResult.getId());

        partialUpdatedExerciseResult.score(UPDATED_SCORE).audioPath(UPDATED_AUDIO_PATH);

        restExerciseResultMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedExerciseResult.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedExerciseResult))
            )
            .andExpect(status().isOk());

        // Validate the ExerciseResult in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertExerciseResultUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedExerciseResult, exerciseResult),
            getPersistedExerciseResult(exerciseResult)
        );
    }

    @Test
    @Transactional
    void fullUpdateExerciseResultWithPatch() throws Exception {
        // Initialize the database
        insertedExerciseResult = exerciseResultRepository.saveAndFlush(exerciseResult);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the exerciseResult using partial update
        ExerciseResult partialUpdatedExerciseResult = new ExerciseResult();
        partialUpdatedExerciseResult.setId(exerciseResult.getId());

        partialUpdatedExerciseResult
            .exerciseType(UPDATED_EXERCISE_TYPE)
            .score(UPDATED_SCORE)
            .answer(UPDATED_ANSWER)
            .audioPath(UPDATED_AUDIO_PATH)
            .submittedAt(UPDATED_SUBMITTED_AT);

        restExerciseResultMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedExerciseResult.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedExerciseResult))
            )
            .andExpect(status().isOk());

        // Validate the ExerciseResult in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertExerciseResultUpdatableFieldsEquals(partialUpdatedExerciseResult, getPersistedExerciseResult(partialUpdatedExerciseResult));
    }

    @Test
    @Transactional
    void patchNonExistingExerciseResult() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        exerciseResult.setId(longCount.incrementAndGet());

        // Create the ExerciseResult
        ExerciseResultDTO exerciseResultDTO = exerciseResultMapper.toDto(exerciseResult);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restExerciseResultMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, exerciseResultDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(exerciseResultDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ExerciseResult in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchExerciseResult() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        exerciseResult.setId(longCount.incrementAndGet());

        // Create the ExerciseResult
        ExerciseResultDTO exerciseResultDTO = exerciseResultMapper.toDto(exerciseResult);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restExerciseResultMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(exerciseResultDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ExerciseResult in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamExerciseResult() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        exerciseResult.setId(longCount.incrementAndGet());

        // Create the ExerciseResult
        ExerciseResultDTO exerciseResultDTO = exerciseResultMapper.toDto(exerciseResult);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restExerciseResultMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(exerciseResultDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the ExerciseResult in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteExerciseResult() throws Exception {
        // Initialize the database
        insertedExerciseResult = exerciseResultRepository.saveAndFlush(exerciseResult);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the exerciseResult
        restExerciseResultMockMvc
            .perform(delete(ENTITY_API_URL_ID, exerciseResult.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return exerciseResultRepository.count();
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

    protected ExerciseResult getPersistedExerciseResult(ExerciseResult exerciseResult) {
        return exerciseResultRepository.findById(exerciseResult.getId()).orElseThrow();
    }

    protected void assertPersistedExerciseResultToMatchAllProperties(ExerciseResult expectedExerciseResult) {
        assertExerciseResultAllPropertiesEquals(expectedExerciseResult, getPersistedExerciseResult(expectedExerciseResult));
    }

    protected void assertPersistedExerciseResultToMatchUpdatableProperties(ExerciseResult expectedExerciseResult) {
        assertExerciseResultAllUpdatablePropertiesEquals(expectedExerciseResult, getPersistedExerciseResult(expectedExerciseResult));
    }
}
