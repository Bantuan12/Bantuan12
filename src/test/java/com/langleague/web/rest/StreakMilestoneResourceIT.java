package com.langleague.web.rest;

import static com.langleague.domain.StreakMilestoneAsserts.*;
import static com.langleague.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.langleague.IntegrationTest;
import com.langleague.domain.StreakMilestone;
import com.langleague.repository.StreakMilestoneRepository;
import com.langleague.service.dto.StreakMilestoneDTO;
import com.langleague.service.mapper.StreakMilestoneMapper;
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
 * Integration tests for the {@link StreakMilestoneResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class StreakMilestoneResourceIT {

    private static final Integer DEFAULT_MILESTONE_DAYS = 1;
    private static final Integer UPDATED_MILESTONE_DAYS = 2;

    private static final String DEFAULT_REWARD_NAME = "AAAAAAAAAA";
    private static final String UPDATED_REWARD_NAME = "BBBBBBBBBB";

    private static final String ENTITY_API_URL = "/api/streak-milestones";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private StreakMilestoneRepository streakMilestoneRepository;

    @Autowired
    private StreakMilestoneMapper streakMilestoneMapper;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restStreakMilestoneMockMvc;

    private StreakMilestone streakMilestone;

    private StreakMilestone insertedStreakMilestone;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static StreakMilestone createEntity() {
        return new StreakMilestone().milestoneDays(DEFAULT_MILESTONE_DAYS).rewardName(DEFAULT_REWARD_NAME);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static StreakMilestone createUpdatedEntity() {
        return new StreakMilestone().milestoneDays(UPDATED_MILESTONE_DAYS).rewardName(UPDATED_REWARD_NAME);
    }

    @BeforeEach
    void initTest() {
        streakMilestone = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedStreakMilestone != null) {
            streakMilestoneRepository.delete(insertedStreakMilestone);
            insertedStreakMilestone = null;
        }
    }

    @Test
    @Transactional
    void createStreakMilestone() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the StreakMilestone
        StreakMilestoneDTO streakMilestoneDTO = streakMilestoneMapper.toDto(streakMilestone);
        var returnedStreakMilestoneDTO = om.readValue(
            restStreakMilestoneMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(streakMilestoneDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            StreakMilestoneDTO.class
        );

        // Validate the StreakMilestone in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedStreakMilestone = streakMilestoneMapper.toEntity(returnedStreakMilestoneDTO);
        assertStreakMilestoneUpdatableFieldsEquals(returnedStreakMilestone, getPersistedStreakMilestone(returnedStreakMilestone));

        insertedStreakMilestone = returnedStreakMilestone;
    }

    @Test
    @Transactional
    void createStreakMilestoneWithExistingId() throws Exception {
        // Create the StreakMilestone with an existing ID
        streakMilestone.setId(1L);
        StreakMilestoneDTO streakMilestoneDTO = streakMilestoneMapper.toDto(streakMilestone);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restStreakMilestoneMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(streakMilestoneDTO)))
            .andExpect(status().isBadRequest());

        // Validate the StreakMilestone in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void getAllStreakMilestones() throws Exception {
        // Initialize the database
        insertedStreakMilestone = streakMilestoneRepository.saveAndFlush(streakMilestone);

        // Get all the streakMilestoneList
        restStreakMilestoneMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(streakMilestone.getId().intValue())))
            .andExpect(jsonPath("$.[*].milestoneDays").value(hasItem(DEFAULT_MILESTONE_DAYS)))
            .andExpect(jsonPath("$.[*].rewardName").value(hasItem(DEFAULT_REWARD_NAME)));
    }

    @Test
    @Transactional
    void getStreakMilestone() throws Exception {
        // Initialize the database
        insertedStreakMilestone = streakMilestoneRepository.saveAndFlush(streakMilestone);

        // Get the streakMilestone
        restStreakMilestoneMockMvc
            .perform(get(ENTITY_API_URL_ID, streakMilestone.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(streakMilestone.getId().intValue()))
            .andExpect(jsonPath("$.milestoneDays").value(DEFAULT_MILESTONE_DAYS))
            .andExpect(jsonPath("$.rewardName").value(DEFAULT_REWARD_NAME));
    }

    @Test
    @Transactional
    void getNonExistingStreakMilestone() throws Exception {
        // Get the streakMilestone
        restStreakMilestoneMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingStreakMilestone() throws Exception {
        // Initialize the database
        insertedStreakMilestone = streakMilestoneRepository.saveAndFlush(streakMilestone);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the streakMilestone
        StreakMilestone updatedStreakMilestone = streakMilestoneRepository.findById(streakMilestone.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedStreakMilestone are not directly saved in db
        em.detach(updatedStreakMilestone);
        updatedStreakMilestone.milestoneDays(UPDATED_MILESTONE_DAYS).rewardName(UPDATED_REWARD_NAME);
        StreakMilestoneDTO streakMilestoneDTO = streakMilestoneMapper.toDto(updatedStreakMilestone);

        restStreakMilestoneMockMvc
            .perform(
                put(ENTITY_API_URL_ID, streakMilestoneDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(streakMilestoneDTO))
            )
            .andExpect(status().isOk());

        // Validate the StreakMilestone in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedStreakMilestoneToMatchAllProperties(updatedStreakMilestone);
    }

    @Test
    @Transactional
    void putNonExistingStreakMilestone() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        streakMilestone.setId(longCount.incrementAndGet());

        // Create the StreakMilestone
        StreakMilestoneDTO streakMilestoneDTO = streakMilestoneMapper.toDto(streakMilestone);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restStreakMilestoneMockMvc
            .perform(
                put(ENTITY_API_URL_ID, streakMilestoneDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(streakMilestoneDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the StreakMilestone in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchStreakMilestone() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        streakMilestone.setId(longCount.incrementAndGet());

        // Create the StreakMilestone
        StreakMilestoneDTO streakMilestoneDTO = streakMilestoneMapper.toDto(streakMilestone);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restStreakMilestoneMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(streakMilestoneDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the StreakMilestone in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamStreakMilestone() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        streakMilestone.setId(longCount.incrementAndGet());

        // Create the StreakMilestone
        StreakMilestoneDTO streakMilestoneDTO = streakMilestoneMapper.toDto(streakMilestone);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restStreakMilestoneMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(streakMilestoneDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the StreakMilestone in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateStreakMilestoneWithPatch() throws Exception {
        // Initialize the database
        insertedStreakMilestone = streakMilestoneRepository.saveAndFlush(streakMilestone);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the streakMilestone using partial update
        StreakMilestone partialUpdatedStreakMilestone = new StreakMilestone();
        partialUpdatedStreakMilestone.setId(streakMilestone.getId());

        partialUpdatedStreakMilestone.milestoneDays(UPDATED_MILESTONE_DAYS);

        restStreakMilestoneMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedStreakMilestone.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedStreakMilestone))
            )
            .andExpect(status().isOk());

        // Validate the StreakMilestone in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertStreakMilestoneUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedStreakMilestone, streakMilestone),
            getPersistedStreakMilestone(streakMilestone)
        );
    }

    @Test
    @Transactional
    void fullUpdateStreakMilestoneWithPatch() throws Exception {
        // Initialize the database
        insertedStreakMilestone = streakMilestoneRepository.saveAndFlush(streakMilestone);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the streakMilestone using partial update
        StreakMilestone partialUpdatedStreakMilestone = new StreakMilestone();
        partialUpdatedStreakMilestone.setId(streakMilestone.getId());

        partialUpdatedStreakMilestone.milestoneDays(UPDATED_MILESTONE_DAYS).rewardName(UPDATED_REWARD_NAME);

        restStreakMilestoneMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedStreakMilestone.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedStreakMilestone))
            )
            .andExpect(status().isOk());

        // Validate the StreakMilestone in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertStreakMilestoneUpdatableFieldsEquals(
            partialUpdatedStreakMilestone,
            getPersistedStreakMilestone(partialUpdatedStreakMilestone)
        );
    }

    @Test
    @Transactional
    void patchNonExistingStreakMilestone() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        streakMilestone.setId(longCount.incrementAndGet());

        // Create the StreakMilestone
        StreakMilestoneDTO streakMilestoneDTO = streakMilestoneMapper.toDto(streakMilestone);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restStreakMilestoneMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, streakMilestoneDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(streakMilestoneDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the StreakMilestone in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchStreakMilestone() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        streakMilestone.setId(longCount.incrementAndGet());

        // Create the StreakMilestone
        StreakMilestoneDTO streakMilestoneDTO = streakMilestoneMapper.toDto(streakMilestone);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restStreakMilestoneMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(streakMilestoneDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the StreakMilestone in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamStreakMilestone() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        streakMilestone.setId(longCount.incrementAndGet());

        // Create the StreakMilestone
        StreakMilestoneDTO streakMilestoneDTO = streakMilestoneMapper.toDto(streakMilestone);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restStreakMilestoneMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(streakMilestoneDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the StreakMilestone in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteStreakMilestone() throws Exception {
        // Initialize the database
        insertedStreakMilestone = streakMilestoneRepository.saveAndFlush(streakMilestone);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the streakMilestone
        restStreakMilestoneMockMvc
            .perform(delete(ENTITY_API_URL_ID, streakMilestone.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return streakMilestoneRepository.count();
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

    protected StreakMilestone getPersistedStreakMilestone(StreakMilestone streakMilestone) {
        return streakMilestoneRepository.findById(streakMilestone.getId()).orElseThrow();
    }

    protected void assertPersistedStreakMilestoneToMatchAllProperties(StreakMilestone expectedStreakMilestone) {
        assertStreakMilestoneAllPropertiesEquals(expectedStreakMilestone, getPersistedStreakMilestone(expectedStreakMilestone));
    }

    protected void assertPersistedStreakMilestoneToMatchUpdatableProperties(StreakMilestone expectedStreakMilestone) {
        assertStreakMilestoneAllUpdatablePropertiesEquals(expectedStreakMilestone, getPersistedStreakMilestone(expectedStreakMilestone));
    }
}
