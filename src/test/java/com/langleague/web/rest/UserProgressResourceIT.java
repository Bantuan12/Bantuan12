package com.langleague.web.rest;

import static com.langleague.domain.UserProgressAsserts.*;
import static com.langleague.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.langleague.IntegrationTest;
import com.langleague.domain.UserProgress;
import com.langleague.repository.UserProgressRepository;
import com.langleague.service.dto.UserProgressDTO;
import com.langleague.service.mapper.UserProgressMapper;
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
 * Integration tests for the {@link UserProgressResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class UserProgressResourceIT {

    private static final Integer DEFAULT_PERCENT = 1;
    private static final Integer UPDATED_PERCENT = 2;

    private static final Instant DEFAULT_LAST_ACCESSED = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_LAST_ACCESSED = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final String ENTITY_API_URL = "/api/user-progresses";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private UserProgressRepository userProgressRepository;

    @Autowired
    private UserProgressMapper userProgressMapper;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restUserProgressMockMvc;

    private UserProgress userProgress;

    private UserProgress insertedUserProgress;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static UserProgress createEntity() {
        return new UserProgress().percent(DEFAULT_PERCENT).lastAccessed(DEFAULT_LAST_ACCESSED);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static UserProgress createUpdatedEntity() {
        return new UserProgress().percent(UPDATED_PERCENT).lastAccessed(UPDATED_LAST_ACCESSED);
    }

    @BeforeEach
    void initTest() {
        userProgress = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedUserProgress != null) {
            userProgressRepository.delete(insertedUserProgress);
            insertedUserProgress = null;
        }
    }

    @Test
    @Transactional
    void createUserProgress() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the UserProgress
        UserProgressDTO userProgressDTO = userProgressMapper.toDto(userProgress);
        var returnedUserProgressDTO = om.readValue(
            restUserProgressMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(userProgressDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            UserProgressDTO.class
        );

        // Validate the UserProgress in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedUserProgress = userProgressMapper.toEntity(returnedUserProgressDTO);
        assertUserProgressUpdatableFieldsEquals(returnedUserProgress, getPersistedUserProgress(returnedUserProgress));

        insertedUserProgress = returnedUserProgress;
    }

    @Test
    @Transactional
    void createUserProgressWithExistingId() throws Exception {
        // Create the UserProgress with an existing ID
        userProgress.setId(1L);
        UserProgressDTO userProgressDTO = userProgressMapper.toDto(userProgress);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restUserProgressMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(userProgressDTO)))
            .andExpect(status().isBadRequest());

        // Validate the UserProgress in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void getAllUserProgresses() throws Exception {
        // Initialize the database
        insertedUserProgress = userProgressRepository.saveAndFlush(userProgress);

        // Get all the userProgressList
        restUserProgressMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(userProgress.getId().intValue())))
            .andExpect(jsonPath("$.[*].percent").value(hasItem(DEFAULT_PERCENT)))
            .andExpect(jsonPath("$.[*].lastAccessed").value(hasItem(DEFAULT_LAST_ACCESSED.toString())));
    }

    @Test
    @Transactional
    void getUserProgress() throws Exception {
        // Initialize the database
        insertedUserProgress = userProgressRepository.saveAndFlush(userProgress);

        // Get the userProgress
        restUserProgressMockMvc
            .perform(get(ENTITY_API_URL_ID, userProgress.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(userProgress.getId().intValue()))
            .andExpect(jsonPath("$.percent").value(DEFAULT_PERCENT))
            .andExpect(jsonPath("$.lastAccessed").value(DEFAULT_LAST_ACCESSED.toString()));
    }

    @Test
    @Transactional
    void getNonExistingUserProgress() throws Exception {
        // Get the userProgress
        restUserProgressMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingUserProgress() throws Exception {
        // Initialize the database
        insertedUserProgress = userProgressRepository.saveAndFlush(userProgress);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the userProgress
        UserProgress updatedUserProgress = userProgressRepository.findById(userProgress.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedUserProgress are not directly saved in db
        em.detach(updatedUserProgress);
        updatedUserProgress.percent(UPDATED_PERCENT).lastAccessed(UPDATED_LAST_ACCESSED);
        UserProgressDTO userProgressDTO = userProgressMapper.toDto(updatedUserProgress);

        restUserProgressMockMvc
            .perform(
                put(ENTITY_API_URL_ID, userProgressDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(userProgressDTO))
            )
            .andExpect(status().isOk());

        // Validate the UserProgress in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedUserProgressToMatchAllProperties(updatedUserProgress);
    }

    @Test
    @Transactional
    void putNonExistingUserProgress() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        userProgress.setId(longCount.incrementAndGet());

        // Create the UserProgress
        UserProgressDTO userProgressDTO = userProgressMapper.toDto(userProgress);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restUserProgressMockMvc
            .perform(
                put(ENTITY_API_URL_ID, userProgressDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(userProgressDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the UserProgress in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchUserProgress() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        userProgress.setId(longCount.incrementAndGet());

        // Create the UserProgress
        UserProgressDTO userProgressDTO = userProgressMapper.toDto(userProgress);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restUserProgressMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(userProgressDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the UserProgress in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamUserProgress() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        userProgress.setId(longCount.incrementAndGet());

        // Create the UserProgress
        UserProgressDTO userProgressDTO = userProgressMapper.toDto(userProgress);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restUserProgressMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(userProgressDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the UserProgress in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateUserProgressWithPatch() throws Exception {
        // Initialize the database
        insertedUserProgress = userProgressRepository.saveAndFlush(userProgress);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the userProgress using partial update
        UserProgress partialUpdatedUserProgress = new UserProgress();
        partialUpdatedUserProgress.setId(userProgress.getId());

        partialUpdatedUserProgress.lastAccessed(UPDATED_LAST_ACCESSED);

        restUserProgressMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedUserProgress.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedUserProgress))
            )
            .andExpect(status().isOk());

        // Validate the UserProgress in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertUserProgressUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedUserProgress, userProgress),
            getPersistedUserProgress(userProgress)
        );
    }

    @Test
    @Transactional
    void fullUpdateUserProgressWithPatch() throws Exception {
        // Initialize the database
        insertedUserProgress = userProgressRepository.saveAndFlush(userProgress);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the userProgress using partial update
        UserProgress partialUpdatedUserProgress = new UserProgress();
        partialUpdatedUserProgress.setId(userProgress.getId());

        partialUpdatedUserProgress.percent(UPDATED_PERCENT).lastAccessed(UPDATED_LAST_ACCESSED);

        restUserProgressMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedUserProgress.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedUserProgress))
            )
            .andExpect(status().isOk());

        // Validate the UserProgress in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertUserProgressUpdatableFieldsEquals(partialUpdatedUserProgress, getPersistedUserProgress(partialUpdatedUserProgress));
    }

    @Test
    @Transactional
    void patchNonExistingUserProgress() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        userProgress.setId(longCount.incrementAndGet());

        // Create the UserProgress
        UserProgressDTO userProgressDTO = userProgressMapper.toDto(userProgress);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restUserProgressMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, userProgressDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(userProgressDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the UserProgress in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchUserProgress() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        userProgress.setId(longCount.incrementAndGet());

        // Create the UserProgress
        UserProgressDTO userProgressDTO = userProgressMapper.toDto(userProgress);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restUserProgressMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(userProgressDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the UserProgress in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamUserProgress() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        userProgress.setId(longCount.incrementAndGet());

        // Create the UserProgress
        UserProgressDTO userProgressDTO = userProgressMapper.toDto(userProgress);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restUserProgressMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(userProgressDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the UserProgress in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteUserProgress() throws Exception {
        // Initialize the database
        insertedUserProgress = userProgressRepository.saveAndFlush(userProgress);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the userProgress
        restUserProgressMockMvc
            .perform(delete(ENTITY_API_URL_ID, userProgress.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return userProgressRepository.count();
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

    protected UserProgress getPersistedUserProgress(UserProgress userProgress) {
        return userProgressRepository.findById(userProgress.getId()).orElseThrow();
    }

    protected void assertPersistedUserProgressToMatchAllProperties(UserProgress expectedUserProgress) {
        assertUserProgressAllPropertiesEquals(expectedUserProgress, getPersistedUserProgress(expectedUserProgress));
    }

    protected void assertPersistedUserProgressToMatchUpdatableProperties(UserProgress expectedUserProgress) {
        assertUserProgressAllUpdatablePropertiesEquals(expectedUserProgress, getPersistedUserProgress(expectedUserProgress));
    }
}
