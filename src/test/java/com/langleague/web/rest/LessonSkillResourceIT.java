package com.langleague.web.rest;

import static com.langleague.domain.LessonSkillAsserts.*;
import static com.langleague.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.langleague.IntegrationTest;
import com.langleague.domain.LessonSkill;
import com.langleague.repository.LessonSkillRepository;
import com.langleague.service.dto.LessonSkillDTO;
import com.langleague.service.mapper.LessonSkillMapper;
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
 * Integration tests for the {@link LessonSkillResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class LessonSkillResourceIT {

    private static final String DEFAULT_EXERCISE_TYPE = "AAAAAAAAAA";
    private static final String UPDATED_EXERCISE_TYPE = "BBBBBBBBBB";

    private static final String DEFAULT_HAS = "AAAAAAAAAA";
    private static final String UPDATED_HAS = "BBBBBBBBBB";

    private static final String ENTITY_API_URL = "/api/lesson-skills";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private LessonSkillRepository lessonSkillRepository;

    @Autowired
    private LessonSkillMapper lessonSkillMapper;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restLessonSkillMockMvc;

    private LessonSkill lessonSkill;

    private LessonSkill insertedLessonSkill;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static LessonSkill createEntity() {
        return new LessonSkill().exerciseType(DEFAULT_EXERCISE_TYPE).has(DEFAULT_HAS);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static LessonSkill createUpdatedEntity() {
        return new LessonSkill().exerciseType(UPDATED_EXERCISE_TYPE).has(UPDATED_HAS);
    }

    @BeforeEach
    void initTest() {
        lessonSkill = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedLessonSkill != null) {
            lessonSkillRepository.delete(insertedLessonSkill);
            insertedLessonSkill = null;
        }
    }

    @Test
    @Transactional
    void createLessonSkill() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the LessonSkill
        LessonSkillDTO lessonSkillDTO = lessonSkillMapper.toDto(lessonSkill);
        var returnedLessonSkillDTO = om.readValue(
            restLessonSkillMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(lessonSkillDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            LessonSkillDTO.class
        );

        // Validate the LessonSkill in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedLessonSkill = lessonSkillMapper.toEntity(returnedLessonSkillDTO);
        assertLessonSkillUpdatableFieldsEquals(returnedLessonSkill, getPersistedLessonSkill(returnedLessonSkill));

        insertedLessonSkill = returnedLessonSkill;
    }

    @Test
    @Transactional
    void createLessonSkillWithExistingId() throws Exception {
        // Create the LessonSkill with an existing ID
        lessonSkill.setId(1L);
        LessonSkillDTO lessonSkillDTO = lessonSkillMapper.toDto(lessonSkill);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restLessonSkillMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(lessonSkillDTO)))
            .andExpect(status().isBadRequest());

        // Validate the LessonSkill in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void getAllLessonSkills() throws Exception {
        // Initialize the database
        insertedLessonSkill = lessonSkillRepository.saveAndFlush(lessonSkill);

        // Get all the lessonSkillList
        restLessonSkillMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(lessonSkill.getId().intValue())))
            .andExpect(jsonPath("$.[*].exerciseType").value(hasItem(DEFAULT_EXERCISE_TYPE)))
            .andExpect(jsonPath("$.[*].has").value(hasItem(DEFAULT_HAS)));
    }

    @Test
    @Transactional
    void getLessonSkill() throws Exception {
        // Initialize the database
        insertedLessonSkill = lessonSkillRepository.saveAndFlush(lessonSkill);

        // Get the lessonSkill
        restLessonSkillMockMvc
            .perform(get(ENTITY_API_URL_ID, lessonSkill.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(lessonSkill.getId().intValue()))
            .andExpect(jsonPath("$.exerciseType").value(DEFAULT_EXERCISE_TYPE))
            .andExpect(jsonPath("$.has").value(DEFAULT_HAS));
    }

    @Test
    @Transactional
    void getNonExistingLessonSkill() throws Exception {
        // Get the lessonSkill
        restLessonSkillMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingLessonSkill() throws Exception {
        // Initialize the database
        insertedLessonSkill = lessonSkillRepository.saveAndFlush(lessonSkill);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the lessonSkill
        LessonSkill updatedLessonSkill = lessonSkillRepository.findById(lessonSkill.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedLessonSkill are not directly saved in db
        em.detach(updatedLessonSkill);
        updatedLessonSkill.exerciseType(UPDATED_EXERCISE_TYPE).has(UPDATED_HAS);
        LessonSkillDTO lessonSkillDTO = lessonSkillMapper.toDto(updatedLessonSkill);

        restLessonSkillMockMvc
            .perform(
                put(ENTITY_API_URL_ID, lessonSkillDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(lessonSkillDTO))
            )
            .andExpect(status().isOk());

        // Validate the LessonSkill in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedLessonSkillToMatchAllProperties(updatedLessonSkill);
    }

    @Test
    @Transactional
    void putNonExistingLessonSkill() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        lessonSkill.setId(longCount.incrementAndGet());

        // Create the LessonSkill
        LessonSkillDTO lessonSkillDTO = lessonSkillMapper.toDto(lessonSkill);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restLessonSkillMockMvc
            .perform(
                put(ENTITY_API_URL_ID, lessonSkillDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(lessonSkillDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the LessonSkill in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchLessonSkill() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        lessonSkill.setId(longCount.incrementAndGet());

        // Create the LessonSkill
        LessonSkillDTO lessonSkillDTO = lessonSkillMapper.toDto(lessonSkill);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restLessonSkillMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(lessonSkillDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the LessonSkill in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamLessonSkill() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        lessonSkill.setId(longCount.incrementAndGet());

        // Create the LessonSkill
        LessonSkillDTO lessonSkillDTO = lessonSkillMapper.toDto(lessonSkill);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restLessonSkillMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(lessonSkillDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the LessonSkill in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateLessonSkillWithPatch() throws Exception {
        // Initialize the database
        insertedLessonSkill = lessonSkillRepository.saveAndFlush(lessonSkill);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the lessonSkill using partial update
        LessonSkill partialUpdatedLessonSkill = new LessonSkill();
        partialUpdatedLessonSkill.setId(lessonSkill.getId());

        restLessonSkillMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedLessonSkill.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedLessonSkill))
            )
            .andExpect(status().isOk());

        // Validate the LessonSkill in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertLessonSkillUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedLessonSkill, lessonSkill),
            getPersistedLessonSkill(lessonSkill)
        );
    }

    @Test
    @Transactional
    void fullUpdateLessonSkillWithPatch() throws Exception {
        // Initialize the database
        insertedLessonSkill = lessonSkillRepository.saveAndFlush(lessonSkill);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the lessonSkill using partial update
        LessonSkill partialUpdatedLessonSkill = new LessonSkill();
        partialUpdatedLessonSkill.setId(lessonSkill.getId());

        partialUpdatedLessonSkill.exerciseType(UPDATED_EXERCISE_TYPE).has(UPDATED_HAS);

        restLessonSkillMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedLessonSkill.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedLessonSkill))
            )
            .andExpect(status().isOk());

        // Validate the LessonSkill in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertLessonSkillUpdatableFieldsEquals(partialUpdatedLessonSkill, getPersistedLessonSkill(partialUpdatedLessonSkill));
    }

    @Test
    @Transactional
    void patchNonExistingLessonSkill() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        lessonSkill.setId(longCount.incrementAndGet());

        // Create the LessonSkill
        LessonSkillDTO lessonSkillDTO = lessonSkillMapper.toDto(lessonSkill);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restLessonSkillMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, lessonSkillDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(lessonSkillDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the LessonSkill in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchLessonSkill() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        lessonSkill.setId(longCount.incrementAndGet());

        // Create the LessonSkill
        LessonSkillDTO lessonSkillDTO = lessonSkillMapper.toDto(lessonSkill);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restLessonSkillMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(lessonSkillDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the LessonSkill in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamLessonSkill() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        lessonSkill.setId(longCount.incrementAndGet());

        // Create the LessonSkill
        LessonSkillDTO lessonSkillDTO = lessonSkillMapper.toDto(lessonSkill);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restLessonSkillMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(lessonSkillDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the LessonSkill in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteLessonSkill() throws Exception {
        // Initialize the database
        insertedLessonSkill = lessonSkillRepository.saveAndFlush(lessonSkill);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the lessonSkill
        restLessonSkillMockMvc
            .perform(delete(ENTITY_API_URL_ID, lessonSkill.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return lessonSkillRepository.count();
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

    protected LessonSkill getPersistedLessonSkill(LessonSkill lessonSkill) {
        return lessonSkillRepository.findById(lessonSkill.getId()).orElseThrow();
    }

    protected void assertPersistedLessonSkillToMatchAllProperties(LessonSkill expectedLessonSkill) {
        assertLessonSkillAllPropertiesEquals(expectedLessonSkill, getPersistedLessonSkill(expectedLessonSkill));
    }

    protected void assertPersistedLessonSkillToMatchUpdatableProperties(LessonSkill expectedLessonSkill) {
        assertLessonSkillAllUpdatablePropertiesEquals(expectedLessonSkill, getPersistedLessonSkill(expectedLessonSkill));
    }
}
