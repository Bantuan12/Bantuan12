package com.langleague.web.rest;

import static com.langleague.domain.UserAchievementAsserts.*;
import static com.langleague.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.langleague.IntegrationTest;
import com.langleague.domain.UserAchievement;
import com.langleague.repository.UserAchievementRepository;
import com.langleague.service.dto.UserAchievementDTO;
import com.langleague.service.mapper.UserAchievementMapper;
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
 * Integration tests for the {@link UserAchievementResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class UserAchievementResourceIT {

    private static final Instant DEFAULT_AWARDED_TO = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_AWARDED_TO = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final String ENTITY_API_URL = "/api/user-achievements";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private UserAchievementRepository userAchievementRepository;

    @Autowired
    private UserAchievementMapper userAchievementMapper;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restUserAchievementMockMvc;

    private UserAchievement userAchievement;

    private UserAchievement insertedUserAchievement;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static UserAchievement createEntity() {
        return new UserAchievement().awardedTo(DEFAULT_AWARDED_TO);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static UserAchievement createUpdatedEntity() {
        return new UserAchievement().awardedTo(UPDATED_AWARDED_TO);
    }

    @BeforeEach
    void initTest() {
        userAchievement = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedUserAchievement != null) {
            userAchievementRepository.delete(insertedUserAchievement);
            insertedUserAchievement = null;
        }
    }

    @Test
    @Transactional
    void createUserAchievement() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the UserAchievement
        UserAchievementDTO userAchievementDTO = userAchievementMapper.toDto(userAchievement);
        var returnedUserAchievementDTO = om.readValue(
            restUserAchievementMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(userAchievementDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            UserAchievementDTO.class
        );

        // Validate the UserAchievement in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedUserAchievement = userAchievementMapper.toEntity(returnedUserAchievementDTO);
        assertUserAchievementUpdatableFieldsEquals(returnedUserAchievement, getPersistedUserAchievement(returnedUserAchievement));

        insertedUserAchievement = returnedUserAchievement;
    }

    @Test
    @Transactional
    void createUserAchievementWithExistingId() throws Exception {
        // Create the UserAchievement with an existing ID
        userAchievement.setId(1L);
        UserAchievementDTO userAchievementDTO = userAchievementMapper.toDto(userAchievement);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restUserAchievementMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(userAchievementDTO)))
            .andExpect(status().isBadRequest());

        // Validate the UserAchievement in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void getAllUserAchievements() throws Exception {
        // Initialize the database
        insertedUserAchievement = userAchievementRepository.saveAndFlush(userAchievement);

        // Get all the userAchievementList
        restUserAchievementMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(userAchievement.getId().intValue())))
            .andExpect(jsonPath("$.[*].awardedTo").value(hasItem(DEFAULT_AWARDED_TO.toString())));
    }

    @Test
    @Transactional
    void getUserAchievement() throws Exception {
        // Initialize the database
        insertedUserAchievement = userAchievementRepository.saveAndFlush(userAchievement);

        // Get the userAchievement
        restUserAchievementMockMvc
            .perform(get(ENTITY_API_URL_ID, userAchievement.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(userAchievement.getId().intValue()))
            .andExpect(jsonPath("$.awardedTo").value(DEFAULT_AWARDED_TO.toString()));
    }

    @Test
    @Transactional
    void getNonExistingUserAchievement() throws Exception {
        // Get the userAchievement
        restUserAchievementMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingUserAchievement() throws Exception {
        // Initialize the database
        insertedUserAchievement = userAchievementRepository.saveAndFlush(userAchievement);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the userAchievement
        UserAchievement updatedUserAchievement = userAchievementRepository.findById(userAchievement.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedUserAchievement are not directly saved in db
        em.detach(updatedUserAchievement);
        updatedUserAchievement.awardedTo(UPDATED_AWARDED_TO);
        UserAchievementDTO userAchievementDTO = userAchievementMapper.toDto(updatedUserAchievement);

        restUserAchievementMockMvc
            .perform(
                put(ENTITY_API_URL_ID, userAchievementDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(userAchievementDTO))
            )
            .andExpect(status().isOk());

        // Validate the UserAchievement in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedUserAchievementToMatchAllProperties(updatedUserAchievement);
    }

    @Test
    @Transactional
    void putNonExistingUserAchievement() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        userAchievement.setId(longCount.incrementAndGet());

        // Create the UserAchievement
        UserAchievementDTO userAchievementDTO = userAchievementMapper.toDto(userAchievement);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restUserAchievementMockMvc
            .perform(
                put(ENTITY_API_URL_ID, userAchievementDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(userAchievementDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the UserAchievement in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchUserAchievement() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        userAchievement.setId(longCount.incrementAndGet());

        // Create the UserAchievement
        UserAchievementDTO userAchievementDTO = userAchievementMapper.toDto(userAchievement);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restUserAchievementMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(userAchievementDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the UserAchievement in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamUserAchievement() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        userAchievement.setId(longCount.incrementAndGet());

        // Create the UserAchievement
        UserAchievementDTO userAchievementDTO = userAchievementMapper.toDto(userAchievement);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restUserAchievementMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(userAchievementDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the UserAchievement in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateUserAchievementWithPatch() throws Exception {
        // Initialize the database
        insertedUserAchievement = userAchievementRepository.saveAndFlush(userAchievement);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the userAchievement using partial update
        UserAchievement partialUpdatedUserAchievement = new UserAchievement();
        partialUpdatedUserAchievement.setId(userAchievement.getId());

        partialUpdatedUserAchievement.awardedTo(UPDATED_AWARDED_TO);

        restUserAchievementMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedUserAchievement.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedUserAchievement))
            )
            .andExpect(status().isOk());

        // Validate the UserAchievement in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertUserAchievementUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedUserAchievement, userAchievement),
            getPersistedUserAchievement(userAchievement)
        );
    }

    @Test
    @Transactional
    void fullUpdateUserAchievementWithPatch() throws Exception {
        // Initialize the database
        insertedUserAchievement = userAchievementRepository.saveAndFlush(userAchievement);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the userAchievement using partial update
        UserAchievement partialUpdatedUserAchievement = new UserAchievement();
        partialUpdatedUserAchievement.setId(userAchievement.getId());

        partialUpdatedUserAchievement.awardedTo(UPDATED_AWARDED_TO);

        restUserAchievementMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedUserAchievement.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedUserAchievement))
            )
            .andExpect(status().isOk());

        // Validate the UserAchievement in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertUserAchievementUpdatableFieldsEquals(
            partialUpdatedUserAchievement,
            getPersistedUserAchievement(partialUpdatedUserAchievement)
        );
    }

    @Test
    @Transactional
    void patchNonExistingUserAchievement() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        userAchievement.setId(longCount.incrementAndGet());

        // Create the UserAchievement
        UserAchievementDTO userAchievementDTO = userAchievementMapper.toDto(userAchievement);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restUserAchievementMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, userAchievementDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(userAchievementDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the UserAchievement in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchUserAchievement() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        userAchievement.setId(longCount.incrementAndGet());

        // Create the UserAchievement
        UserAchievementDTO userAchievementDTO = userAchievementMapper.toDto(userAchievement);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restUserAchievementMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(userAchievementDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the UserAchievement in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamUserAchievement() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        userAchievement.setId(longCount.incrementAndGet());

        // Create the UserAchievement
        UserAchievementDTO userAchievementDTO = userAchievementMapper.toDto(userAchievement);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restUserAchievementMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(userAchievementDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the UserAchievement in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteUserAchievement() throws Exception {
        // Initialize the database
        insertedUserAchievement = userAchievementRepository.saveAndFlush(userAchievement);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the userAchievement
        restUserAchievementMockMvc
            .perform(delete(ENTITY_API_URL_ID, userAchievement.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return userAchievementRepository.count();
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

    protected UserAchievement getPersistedUserAchievement(UserAchievement userAchievement) {
        return userAchievementRepository.findById(userAchievement.getId()).orElseThrow();
    }

    protected void assertPersistedUserAchievementToMatchAllProperties(UserAchievement expectedUserAchievement) {
        assertUserAchievementAllPropertiesEquals(expectedUserAchievement, getPersistedUserAchievement(expectedUserAchievement));
    }

    protected void assertPersistedUserAchievementToMatchUpdatableProperties(UserAchievement expectedUserAchievement) {
        assertUserAchievementAllUpdatablePropertiesEquals(expectedUserAchievement, getPersistedUserAchievement(expectedUserAchievement));
    }
}
