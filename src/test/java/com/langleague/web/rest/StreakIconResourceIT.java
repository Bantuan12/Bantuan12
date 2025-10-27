package com.langleague.web.rest;

import static com.langleague.domain.StreakIconAsserts.*;
import static com.langleague.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.langleague.IntegrationTest;
import com.langleague.domain.StreakIcon;
import com.langleague.repository.StreakIconRepository;
import com.langleague.service.dto.StreakIconDTO;
import com.langleague.service.mapper.StreakIconMapper;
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
 * Integration tests for the {@link StreakIconResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class StreakIconResourceIT {

    private static final String DEFAULT_LEVEL = "AAAAAAAAAA";
    private static final String UPDATED_LEVEL = "BBBBBBBBBB";

    private static final Integer DEFAULT_MIN_DAYS = 1;
    private static final Integer UPDATED_MIN_DAYS = 2;

    private static final String DEFAULT_ICON_PATH = "AAAAAAAAAA";
    private static final String UPDATED_ICON_PATH = "BBBBBBBBBB";

    private static final String DEFAULT_DESCRIPTION = "AAAAAAAAAA";
    private static final String UPDATED_DESCRIPTION = "BBBBBBBBBB";

    private static final String ENTITY_API_URL = "/api/streak-icons";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private StreakIconRepository streakIconRepository;

    @Autowired
    private StreakIconMapper streakIconMapper;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restStreakIconMockMvc;

    private StreakIcon streakIcon;

    private StreakIcon insertedStreakIcon;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static StreakIcon createEntity() {
        return new StreakIcon().level(DEFAULT_LEVEL).minDays(DEFAULT_MIN_DAYS).iconPath(DEFAULT_ICON_PATH).description(DEFAULT_DESCRIPTION);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static StreakIcon createUpdatedEntity() {
        return new StreakIcon().level(UPDATED_LEVEL).minDays(UPDATED_MIN_DAYS).iconPath(UPDATED_ICON_PATH).description(UPDATED_DESCRIPTION);
    }

    @BeforeEach
    void initTest() {
        streakIcon = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedStreakIcon != null) {
            streakIconRepository.delete(insertedStreakIcon);
            insertedStreakIcon = null;
        }
    }

    @Test
    @Transactional
    void createStreakIcon() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the StreakIcon
        StreakIconDTO streakIconDTO = streakIconMapper.toDto(streakIcon);
        var returnedStreakIconDTO = om.readValue(
            restStreakIconMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(streakIconDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            StreakIconDTO.class
        );

        // Validate the StreakIcon in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedStreakIcon = streakIconMapper.toEntity(returnedStreakIconDTO);
        assertStreakIconUpdatableFieldsEquals(returnedStreakIcon, getPersistedStreakIcon(returnedStreakIcon));

        insertedStreakIcon = returnedStreakIcon;
    }

    @Test
    @Transactional
    void createStreakIconWithExistingId() throws Exception {
        // Create the StreakIcon with an existing ID
        streakIcon.setId(1L);
        StreakIconDTO streakIconDTO = streakIconMapper.toDto(streakIcon);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restStreakIconMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(streakIconDTO)))
            .andExpect(status().isBadRequest());

        // Validate the StreakIcon in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void getAllStreakIcons() throws Exception {
        // Initialize the database
        insertedStreakIcon = streakIconRepository.saveAndFlush(streakIcon);

        // Get all the streakIconList
        restStreakIconMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(streakIcon.getId().intValue())))
            .andExpect(jsonPath("$.[*].level").value(hasItem(DEFAULT_LEVEL)))
            .andExpect(jsonPath("$.[*].minDays").value(hasItem(DEFAULT_MIN_DAYS)))
            .andExpect(jsonPath("$.[*].iconPath").value(hasItem(DEFAULT_ICON_PATH)))
            .andExpect(jsonPath("$.[*].description").value(hasItem(DEFAULT_DESCRIPTION)));
    }

    @Test
    @Transactional
    void getStreakIcon() throws Exception {
        // Initialize the database
        insertedStreakIcon = streakIconRepository.saveAndFlush(streakIcon);

        // Get the streakIcon
        restStreakIconMockMvc
            .perform(get(ENTITY_API_URL_ID, streakIcon.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(streakIcon.getId().intValue()))
            .andExpect(jsonPath("$.level").value(DEFAULT_LEVEL))
            .andExpect(jsonPath("$.minDays").value(DEFAULT_MIN_DAYS))
            .andExpect(jsonPath("$.iconPath").value(DEFAULT_ICON_PATH))
            .andExpect(jsonPath("$.description").value(DEFAULT_DESCRIPTION));
    }

    @Test
    @Transactional
    void getNonExistingStreakIcon() throws Exception {
        // Get the streakIcon
        restStreakIconMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingStreakIcon() throws Exception {
        // Initialize the database
        insertedStreakIcon = streakIconRepository.saveAndFlush(streakIcon);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the streakIcon
        StreakIcon updatedStreakIcon = streakIconRepository.findById(streakIcon.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedStreakIcon are not directly saved in db
        em.detach(updatedStreakIcon);
        updatedStreakIcon.level(UPDATED_LEVEL).minDays(UPDATED_MIN_DAYS).iconPath(UPDATED_ICON_PATH).description(UPDATED_DESCRIPTION);
        StreakIconDTO streakIconDTO = streakIconMapper.toDto(updatedStreakIcon);

        restStreakIconMockMvc
            .perform(
                put(ENTITY_API_URL_ID, streakIconDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(streakIconDTO))
            )
            .andExpect(status().isOk());

        // Validate the StreakIcon in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedStreakIconToMatchAllProperties(updatedStreakIcon);
    }

    @Test
    @Transactional
    void putNonExistingStreakIcon() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        streakIcon.setId(longCount.incrementAndGet());

        // Create the StreakIcon
        StreakIconDTO streakIconDTO = streakIconMapper.toDto(streakIcon);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restStreakIconMockMvc
            .perform(
                put(ENTITY_API_URL_ID, streakIconDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(streakIconDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the StreakIcon in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchStreakIcon() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        streakIcon.setId(longCount.incrementAndGet());

        // Create the StreakIcon
        StreakIconDTO streakIconDTO = streakIconMapper.toDto(streakIcon);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restStreakIconMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(streakIconDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the StreakIcon in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamStreakIcon() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        streakIcon.setId(longCount.incrementAndGet());

        // Create the StreakIcon
        StreakIconDTO streakIconDTO = streakIconMapper.toDto(streakIcon);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restStreakIconMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(streakIconDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the StreakIcon in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateStreakIconWithPatch() throws Exception {
        // Initialize the database
        insertedStreakIcon = streakIconRepository.saveAndFlush(streakIcon);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the streakIcon using partial update
        StreakIcon partialUpdatedStreakIcon = new StreakIcon();
        partialUpdatedStreakIcon.setId(streakIcon.getId());

        partialUpdatedStreakIcon.level(UPDATED_LEVEL);

        restStreakIconMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedStreakIcon.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedStreakIcon))
            )
            .andExpect(status().isOk());

        // Validate the StreakIcon in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertStreakIconUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedStreakIcon, streakIcon),
            getPersistedStreakIcon(streakIcon)
        );
    }

    @Test
    @Transactional
    void fullUpdateStreakIconWithPatch() throws Exception {
        // Initialize the database
        insertedStreakIcon = streakIconRepository.saveAndFlush(streakIcon);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the streakIcon using partial update
        StreakIcon partialUpdatedStreakIcon = new StreakIcon();
        partialUpdatedStreakIcon.setId(streakIcon.getId());

        partialUpdatedStreakIcon
            .level(UPDATED_LEVEL)
            .minDays(UPDATED_MIN_DAYS)
            .iconPath(UPDATED_ICON_PATH)
            .description(UPDATED_DESCRIPTION);

        restStreakIconMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedStreakIcon.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedStreakIcon))
            )
            .andExpect(status().isOk());

        // Validate the StreakIcon in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertStreakIconUpdatableFieldsEquals(partialUpdatedStreakIcon, getPersistedStreakIcon(partialUpdatedStreakIcon));
    }

    @Test
    @Transactional
    void patchNonExistingStreakIcon() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        streakIcon.setId(longCount.incrementAndGet());

        // Create the StreakIcon
        StreakIconDTO streakIconDTO = streakIconMapper.toDto(streakIcon);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restStreakIconMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, streakIconDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(streakIconDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the StreakIcon in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchStreakIcon() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        streakIcon.setId(longCount.incrementAndGet());

        // Create the StreakIcon
        StreakIconDTO streakIconDTO = streakIconMapper.toDto(streakIcon);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restStreakIconMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(streakIconDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the StreakIcon in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamStreakIcon() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        streakIcon.setId(longCount.incrementAndGet());

        // Create the StreakIcon
        StreakIconDTO streakIconDTO = streakIconMapper.toDto(streakIcon);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restStreakIconMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(streakIconDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the StreakIcon in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteStreakIcon() throws Exception {
        // Initialize the database
        insertedStreakIcon = streakIconRepository.saveAndFlush(streakIcon);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the streakIcon
        restStreakIconMockMvc
            .perform(delete(ENTITY_API_URL_ID, streakIcon.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return streakIconRepository.count();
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

    protected StreakIcon getPersistedStreakIcon(StreakIcon streakIcon) {
        return streakIconRepository.findById(streakIcon.getId()).orElseThrow();
    }

    protected void assertPersistedStreakIconToMatchAllProperties(StreakIcon expectedStreakIcon) {
        assertStreakIconAllPropertiesEquals(expectedStreakIcon, getPersistedStreakIcon(expectedStreakIcon));
    }

    protected void assertPersistedStreakIconToMatchUpdatableProperties(StreakIcon expectedStreakIcon) {
        assertStreakIconAllUpdatablePropertiesEquals(expectedStreakIcon, getPersistedStreakIcon(expectedStreakIcon));
    }
}
