package com.langleague.web.rest;

import static com.langleague.domain.LearningStreakAsserts.*;
import static com.langleague.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.langleague.IntegrationTest;
import com.langleague.domain.LearningStreak;
import com.langleague.repository.LearningStreakRepository;
import com.langleague.service.dto.LearningStreakDTO;
import com.langleague.service.mapper.LearningStreakMapper;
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
 * Integration tests for the {@link LearningStreakResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class LearningStreakResourceIT {

    private static final Integer DEFAULT_CURRENT_STREAK = 1;
    private static final Integer UPDATED_CURRENT_STREAK = 2;

    private static final Integer DEFAULT_LONGEST_STREAK = 1;
    private static final Integer UPDATED_LONGEST_STREAK = 2;

    private static final Instant DEFAULT_LAST_STUDY_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_LAST_STUDY_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final String DEFAULT_ICON_URL = "AAAAAAAAAA";
    private static final String UPDATED_ICON_URL = "BBBBBBBBBB";

    private static final String ENTITY_API_URL = "/api/learning-streaks";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private LearningStreakRepository learningStreakRepository;

    @Autowired
    private LearningStreakMapper learningStreakMapper;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restLearningStreakMockMvc;

    private LearningStreak learningStreak;

    private LearningStreak insertedLearningStreak;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static LearningStreak createEntity() {
        return new LearningStreak()
            .currentStreak(DEFAULT_CURRENT_STREAK)
            .longestStreak(DEFAULT_LONGEST_STREAK)
            .lastStudyDate(DEFAULT_LAST_STUDY_DATE)
            .iconUrl(DEFAULT_ICON_URL);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static LearningStreak createUpdatedEntity() {
        return new LearningStreak()
            .currentStreak(UPDATED_CURRENT_STREAK)
            .longestStreak(UPDATED_LONGEST_STREAK)
            .lastStudyDate(UPDATED_LAST_STUDY_DATE)
            .iconUrl(UPDATED_ICON_URL);
    }

    @BeforeEach
    void initTest() {
        learningStreak = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedLearningStreak != null) {
            learningStreakRepository.delete(insertedLearningStreak);
            insertedLearningStreak = null;
        }
    }

    @Test
    @Transactional
    void createLearningStreak() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the LearningStreak
        LearningStreakDTO learningStreakDTO = learningStreakMapper.toDto(learningStreak);
        var returnedLearningStreakDTO = om.readValue(
            restLearningStreakMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(learningStreakDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            LearningStreakDTO.class
        );

        // Validate the LearningStreak in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedLearningStreak = learningStreakMapper.toEntity(returnedLearningStreakDTO);
        assertLearningStreakUpdatableFieldsEquals(returnedLearningStreak, getPersistedLearningStreak(returnedLearningStreak));

        insertedLearningStreak = returnedLearningStreak;
    }

    @Test
    @Transactional
    void createLearningStreakWithExistingId() throws Exception {
        // Create the LearningStreak with an existing ID
        learningStreak.setId(1L);
        LearningStreakDTO learningStreakDTO = learningStreakMapper.toDto(learningStreak);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restLearningStreakMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(learningStreakDTO)))
            .andExpect(status().isBadRequest());

        // Validate the LearningStreak in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void getAllLearningStreaks() throws Exception {
        // Initialize the database
        insertedLearningStreak = learningStreakRepository.saveAndFlush(learningStreak);

        // Get all the learningStreakList
        restLearningStreakMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(learningStreak.getId().intValue())))
            .andExpect(jsonPath("$.[*].currentStreak").value(hasItem(DEFAULT_CURRENT_STREAK)))
            .andExpect(jsonPath("$.[*].longestStreak").value(hasItem(DEFAULT_LONGEST_STREAK)))
            .andExpect(jsonPath("$.[*].lastStudyDate").value(hasItem(DEFAULT_LAST_STUDY_DATE.toString())))
            .andExpect(jsonPath("$.[*].iconUrl").value(hasItem(DEFAULT_ICON_URL)));
    }

    @Test
    @Transactional
    void getLearningStreak() throws Exception {
        // Initialize the database
        insertedLearningStreak = learningStreakRepository.saveAndFlush(learningStreak);

        // Get the learningStreak
        restLearningStreakMockMvc
            .perform(get(ENTITY_API_URL_ID, learningStreak.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(learningStreak.getId().intValue()))
            .andExpect(jsonPath("$.currentStreak").value(DEFAULT_CURRENT_STREAK))
            .andExpect(jsonPath("$.longestStreak").value(DEFAULT_LONGEST_STREAK))
            .andExpect(jsonPath("$.lastStudyDate").value(DEFAULT_LAST_STUDY_DATE.toString()))
            .andExpect(jsonPath("$.iconUrl").value(DEFAULT_ICON_URL));
    }

    @Test
    @Transactional
    void getNonExistingLearningStreak() throws Exception {
        // Get the learningStreak
        restLearningStreakMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingLearningStreak() throws Exception {
        // Initialize the database
        insertedLearningStreak = learningStreakRepository.saveAndFlush(learningStreak);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the learningStreak
        LearningStreak updatedLearningStreak = learningStreakRepository.findById(learningStreak.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedLearningStreak are not directly saved in db
        em.detach(updatedLearningStreak);
        updatedLearningStreak
            .currentStreak(UPDATED_CURRENT_STREAK)
            .longestStreak(UPDATED_LONGEST_STREAK)
            .lastStudyDate(UPDATED_LAST_STUDY_DATE)
            .iconUrl(UPDATED_ICON_URL);
        LearningStreakDTO learningStreakDTO = learningStreakMapper.toDto(updatedLearningStreak);

        restLearningStreakMockMvc
            .perform(
                put(ENTITY_API_URL_ID, learningStreakDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(learningStreakDTO))
            )
            .andExpect(status().isOk());

        // Validate the LearningStreak in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedLearningStreakToMatchAllProperties(updatedLearningStreak);
    }

    @Test
    @Transactional
    void putNonExistingLearningStreak() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        learningStreak.setId(longCount.incrementAndGet());

        // Create the LearningStreak
        LearningStreakDTO learningStreakDTO = learningStreakMapper.toDto(learningStreak);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restLearningStreakMockMvc
            .perform(
                put(ENTITY_API_URL_ID, learningStreakDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(learningStreakDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the LearningStreak in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchLearningStreak() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        learningStreak.setId(longCount.incrementAndGet());

        // Create the LearningStreak
        LearningStreakDTO learningStreakDTO = learningStreakMapper.toDto(learningStreak);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restLearningStreakMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(learningStreakDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the LearningStreak in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamLearningStreak() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        learningStreak.setId(longCount.incrementAndGet());

        // Create the LearningStreak
        LearningStreakDTO learningStreakDTO = learningStreakMapper.toDto(learningStreak);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restLearningStreakMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(learningStreakDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the LearningStreak in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateLearningStreakWithPatch() throws Exception {
        // Initialize the database
        insertedLearningStreak = learningStreakRepository.saveAndFlush(learningStreak);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the learningStreak using partial update
        LearningStreak partialUpdatedLearningStreak = new LearningStreak();
        partialUpdatedLearningStreak.setId(learningStreak.getId());

        partialUpdatedLearningStreak.longestStreak(UPDATED_LONGEST_STREAK).iconUrl(UPDATED_ICON_URL);

        restLearningStreakMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedLearningStreak.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedLearningStreak))
            )
            .andExpect(status().isOk());

        // Validate the LearningStreak in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertLearningStreakUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedLearningStreak, learningStreak),
            getPersistedLearningStreak(learningStreak)
        );
    }

    @Test
    @Transactional
    void fullUpdateLearningStreakWithPatch() throws Exception {
        // Initialize the database
        insertedLearningStreak = learningStreakRepository.saveAndFlush(learningStreak);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the learningStreak using partial update
        LearningStreak partialUpdatedLearningStreak = new LearningStreak();
        partialUpdatedLearningStreak.setId(learningStreak.getId());

        partialUpdatedLearningStreak
            .currentStreak(UPDATED_CURRENT_STREAK)
            .longestStreak(UPDATED_LONGEST_STREAK)
            .lastStudyDate(UPDATED_LAST_STUDY_DATE)
            .iconUrl(UPDATED_ICON_URL);

        restLearningStreakMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedLearningStreak.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedLearningStreak))
            )
            .andExpect(status().isOk());

        // Validate the LearningStreak in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertLearningStreakUpdatableFieldsEquals(partialUpdatedLearningStreak, getPersistedLearningStreak(partialUpdatedLearningStreak));
    }

    @Test
    @Transactional
    void patchNonExistingLearningStreak() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        learningStreak.setId(longCount.incrementAndGet());

        // Create the LearningStreak
        LearningStreakDTO learningStreakDTO = learningStreakMapper.toDto(learningStreak);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restLearningStreakMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, learningStreakDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(learningStreakDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the LearningStreak in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchLearningStreak() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        learningStreak.setId(longCount.incrementAndGet());

        // Create the LearningStreak
        LearningStreakDTO learningStreakDTO = learningStreakMapper.toDto(learningStreak);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restLearningStreakMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(learningStreakDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the LearningStreak in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamLearningStreak() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        learningStreak.setId(longCount.incrementAndGet());

        // Create the LearningStreak
        LearningStreakDTO learningStreakDTO = learningStreakMapper.toDto(learningStreak);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restLearningStreakMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(learningStreakDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the LearningStreak in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteLearningStreak() throws Exception {
        // Initialize the database
        insertedLearningStreak = learningStreakRepository.saveAndFlush(learningStreak);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the learningStreak
        restLearningStreakMockMvc
            .perform(delete(ENTITY_API_URL_ID, learningStreak.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return learningStreakRepository.count();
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

    protected LearningStreak getPersistedLearningStreak(LearningStreak learningStreak) {
        return learningStreakRepository.findById(learningStreak.getId()).orElseThrow();
    }

    protected void assertPersistedLearningStreakToMatchAllProperties(LearningStreak expectedLearningStreak) {
        assertLearningStreakAllPropertiesEquals(expectedLearningStreak, getPersistedLearningStreak(expectedLearningStreak));
    }

    protected void assertPersistedLearningStreakToMatchUpdatableProperties(LearningStreak expectedLearningStreak) {
        assertLearningStreakAllUpdatablePropertiesEquals(expectedLearningStreak, getPersistedLearningStreak(expectedLearningStreak));
    }
}
