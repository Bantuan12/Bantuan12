package com.langleague.web.rest;

import static com.langleague.domain.UserVocabularyAsserts.*;
import static com.langleague.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.langleague.IntegrationTest;
import com.langleague.domain.UserVocabulary;
import com.langleague.repository.UserVocabularyRepository;
import com.langleague.service.dto.UserVocabularyDTO;
import com.langleague.service.mapper.UserVocabularyMapper;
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
 * Integration tests for the {@link UserVocabularyResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class UserVocabularyResourceIT {

    private static final Boolean DEFAULT_REMEMBERED = false;
    private static final Boolean UPDATED_REMEMBERED = true;

    private static final Boolean DEFAULT_IS_MEMORIZED = false;
    private static final Boolean UPDATED_IS_MEMORIZED = true;

    private static final Instant DEFAULT_LAST_REVIEWED = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_LAST_REVIEWED = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final String ENTITY_API_URL = "/api/user-vocabularies";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private UserVocabularyRepository userVocabularyRepository;

    @Autowired
    private UserVocabularyMapper userVocabularyMapper;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restUserVocabularyMockMvc;

    private UserVocabulary userVocabulary;

    private UserVocabulary insertedUserVocabulary;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static UserVocabulary createEntity() {
        return new UserVocabulary().remembered(DEFAULT_REMEMBERED).isMemorized(DEFAULT_IS_MEMORIZED).lastReviewed(DEFAULT_LAST_REVIEWED);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static UserVocabulary createUpdatedEntity() {
        return new UserVocabulary().remembered(UPDATED_REMEMBERED).isMemorized(UPDATED_IS_MEMORIZED).lastReviewed(UPDATED_LAST_REVIEWED);
    }

    @BeforeEach
    void initTest() {
        userVocabulary = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedUserVocabulary != null) {
            userVocabularyRepository.delete(insertedUserVocabulary);
            insertedUserVocabulary = null;
        }
    }

    @Test
    @Transactional
    void createUserVocabulary() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the UserVocabulary
        UserVocabularyDTO userVocabularyDTO = userVocabularyMapper.toDto(userVocabulary);
        var returnedUserVocabularyDTO = om.readValue(
            restUserVocabularyMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(userVocabularyDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            UserVocabularyDTO.class
        );

        // Validate the UserVocabulary in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedUserVocabulary = userVocabularyMapper.toEntity(returnedUserVocabularyDTO);
        assertUserVocabularyUpdatableFieldsEquals(returnedUserVocabulary, getPersistedUserVocabulary(returnedUserVocabulary));

        insertedUserVocabulary = returnedUserVocabulary;
    }

    @Test
    @Transactional
    void createUserVocabularyWithExistingId() throws Exception {
        // Create the UserVocabulary with an existing ID
        userVocabulary.setId(1L);
        UserVocabularyDTO userVocabularyDTO = userVocabularyMapper.toDto(userVocabulary);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restUserVocabularyMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(userVocabularyDTO)))
            .andExpect(status().isBadRequest());

        // Validate the UserVocabulary in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void getAllUserVocabularies() throws Exception {
        // Initialize the database
        insertedUserVocabulary = userVocabularyRepository.saveAndFlush(userVocabulary);

        // Get all the userVocabularyList
        restUserVocabularyMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(userVocabulary.getId().intValue())))
            .andExpect(jsonPath("$.[*].remembered").value(hasItem(DEFAULT_REMEMBERED)))
            .andExpect(jsonPath("$.[*].isMemorized").value(hasItem(DEFAULT_IS_MEMORIZED)))
            .andExpect(jsonPath("$.[*].lastReviewed").value(hasItem(DEFAULT_LAST_REVIEWED.toString())));
    }

    @Test
    @Transactional
    void getUserVocabulary() throws Exception {
        // Initialize the database
        insertedUserVocabulary = userVocabularyRepository.saveAndFlush(userVocabulary);

        // Get the userVocabulary
        restUserVocabularyMockMvc
            .perform(get(ENTITY_API_URL_ID, userVocabulary.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(userVocabulary.getId().intValue()))
            .andExpect(jsonPath("$.remembered").value(DEFAULT_REMEMBERED))
            .andExpect(jsonPath("$.isMemorized").value(DEFAULT_IS_MEMORIZED))
            .andExpect(jsonPath("$.lastReviewed").value(DEFAULT_LAST_REVIEWED.toString()));
    }

    @Test
    @Transactional
    void getNonExistingUserVocabulary() throws Exception {
        // Get the userVocabulary
        restUserVocabularyMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingUserVocabulary() throws Exception {
        // Initialize the database
        insertedUserVocabulary = userVocabularyRepository.saveAndFlush(userVocabulary);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the userVocabulary
        UserVocabulary updatedUserVocabulary = userVocabularyRepository.findById(userVocabulary.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedUserVocabulary are not directly saved in db
        em.detach(updatedUserVocabulary);
        updatedUserVocabulary.remembered(UPDATED_REMEMBERED).isMemorized(UPDATED_IS_MEMORIZED).lastReviewed(UPDATED_LAST_REVIEWED);
        UserVocabularyDTO userVocabularyDTO = userVocabularyMapper.toDto(updatedUserVocabulary);

        restUserVocabularyMockMvc
            .perform(
                put(ENTITY_API_URL_ID, userVocabularyDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(userVocabularyDTO))
            )
            .andExpect(status().isOk());

        // Validate the UserVocabulary in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedUserVocabularyToMatchAllProperties(updatedUserVocabulary);
    }

    @Test
    @Transactional
    void putNonExistingUserVocabulary() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        userVocabulary.setId(longCount.incrementAndGet());

        // Create the UserVocabulary
        UserVocabularyDTO userVocabularyDTO = userVocabularyMapper.toDto(userVocabulary);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restUserVocabularyMockMvc
            .perform(
                put(ENTITY_API_URL_ID, userVocabularyDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(userVocabularyDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the UserVocabulary in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchUserVocabulary() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        userVocabulary.setId(longCount.incrementAndGet());

        // Create the UserVocabulary
        UserVocabularyDTO userVocabularyDTO = userVocabularyMapper.toDto(userVocabulary);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restUserVocabularyMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(userVocabularyDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the UserVocabulary in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamUserVocabulary() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        userVocabulary.setId(longCount.incrementAndGet());

        // Create the UserVocabulary
        UserVocabularyDTO userVocabularyDTO = userVocabularyMapper.toDto(userVocabulary);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restUserVocabularyMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(userVocabularyDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the UserVocabulary in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateUserVocabularyWithPatch() throws Exception {
        // Initialize the database
        insertedUserVocabulary = userVocabularyRepository.saveAndFlush(userVocabulary);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the userVocabulary using partial update
        UserVocabulary partialUpdatedUserVocabulary = new UserVocabulary();
        partialUpdatedUserVocabulary.setId(userVocabulary.getId());

        partialUpdatedUserVocabulary.isMemorized(UPDATED_IS_MEMORIZED);

        restUserVocabularyMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedUserVocabulary.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedUserVocabulary))
            )
            .andExpect(status().isOk());

        // Validate the UserVocabulary in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertUserVocabularyUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedUserVocabulary, userVocabulary),
            getPersistedUserVocabulary(userVocabulary)
        );
    }

    @Test
    @Transactional
    void fullUpdateUserVocabularyWithPatch() throws Exception {
        // Initialize the database
        insertedUserVocabulary = userVocabularyRepository.saveAndFlush(userVocabulary);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the userVocabulary using partial update
        UserVocabulary partialUpdatedUserVocabulary = new UserVocabulary();
        partialUpdatedUserVocabulary.setId(userVocabulary.getId());

        partialUpdatedUserVocabulary.remembered(UPDATED_REMEMBERED).isMemorized(UPDATED_IS_MEMORIZED).lastReviewed(UPDATED_LAST_REVIEWED);

        restUserVocabularyMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedUserVocabulary.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedUserVocabulary))
            )
            .andExpect(status().isOk());

        // Validate the UserVocabulary in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertUserVocabularyUpdatableFieldsEquals(partialUpdatedUserVocabulary, getPersistedUserVocabulary(partialUpdatedUserVocabulary));
    }

    @Test
    @Transactional
    void patchNonExistingUserVocabulary() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        userVocabulary.setId(longCount.incrementAndGet());

        // Create the UserVocabulary
        UserVocabularyDTO userVocabularyDTO = userVocabularyMapper.toDto(userVocabulary);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restUserVocabularyMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, userVocabularyDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(userVocabularyDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the UserVocabulary in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchUserVocabulary() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        userVocabulary.setId(longCount.incrementAndGet());

        // Create the UserVocabulary
        UserVocabularyDTO userVocabularyDTO = userVocabularyMapper.toDto(userVocabulary);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restUserVocabularyMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(userVocabularyDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the UserVocabulary in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamUserVocabulary() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        userVocabulary.setId(longCount.incrementAndGet());

        // Create the UserVocabulary
        UserVocabularyDTO userVocabularyDTO = userVocabularyMapper.toDto(userVocabulary);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restUserVocabularyMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(userVocabularyDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the UserVocabulary in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteUserVocabulary() throws Exception {
        // Initialize the database
        insertedUserVocabulary = userVocabularyRepository.saveAndFlush(userVocabulary);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the userVocabulary
        restUserVocabularyMockMvc
            .perform(delete(ENTITY_API_URL_ID, userVocabulary.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return userVocabularyRepository.count();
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

    protected UserVocabulary getPersistedUserVocabulary(UserVocabulary userVocabulary) {
        return userVocabularyRepository.findById(userVocabulary.getId()).orElseThrow();
    }

    protected void assertPersistedUserVocabularyToMatchAllProperties(UserVocabulary expectedUserVocabulary) {
        assertUserVocabularyAllPropertiesEquals(expectedUserVocabulary, getPersistedUserVocabulary(expectedUserVocabulary));
    }

    protected void assertPersistedUserVocabularyToMatchUpdatableProperties(UserVocabulary expectedUserVocabulary) {
        assertUserVocabularyAllUpdatablePropertiesEquals(expectedUserVocabulary, getPersistedUserVocabulary(expectedUserVocabulary));
    }
}
