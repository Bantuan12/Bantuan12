package com.langleague.web.rest;

import static com.langleague.domain.StudySessionAsserts.*;
import static com.langleague.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.langleague.IntegrationTest;
import com.langleague.domain.StudySession;
import com.langleague.repository.StudySessionRepository;
import com.langleague.service.dto.StudySessionDTO;
import com.langleague.service.mapper.StudySessionMapper;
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
 * Integration tests for the {@link StudySessionResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class StudySessionResourceIT {

    private static final Instant DEFAULT_START_AT = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_START_AT = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Instant DEFAULT_END_AT = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_END_AT = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Integer DEFAULT_DURATION_MINUTES = 1;
    private static final Integer UPDATED_DURATION_MINUTES = 2;

    private static final String ENTITY_API_URL = "/api/study-sessions";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private StudySessionRepository studySessionRepository;

    @Autowired
    private StudySessionMapper studySessionMapper;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restStudySessionMockMvc;

    private StudySession studySession;

    private StudySession insertedStudySession;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static StudySession createEntity() {
        return new StudySession().startAt(DEFAULT_START_AT).endAt(DEFAULT_END_AT).durationMinutes(DEFAULT_DURATION_MINUTES);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static StudySession createUpdatedEntity() {
        return new StudySession().startAt(UPDATED_START_AT).endAt(UPDATED_END_AT).durationMinutes(UPDATED_DURATION_MINUTES);
    }

    @BeforeEach
    void initTest() {
        studySession = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedStudySession != null) {
            studySessionRepository.delete(insertedStudySession);
            insertedStudySession = null;
        }
    }

    @Test
    @Transactional
    void createStudySession() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the StudySession
        StudySessionDTO studySessionDTO = studySessionMapper.toDto(studySession);
        var returnedStudySessionDTO = om.readValue(
            restStudySessionMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(studySessionDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            StudySessionDTO.class
        );

        // Validate the StudySession in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedStudySession = studySessionMapper.toEntity(returnedStudySessionDTO);
        assertStudySessionUpdatableFieldsEquals(returnedStudySession, getPersistedStudySession(returnedStudySession));

        insertedStudySession = returnedStudySession;
    }

    @Test
    @Transactional
    void createStudySessionWithExistingId() throws Exception {
        // Create the StudySession with an existing ID
        studySession.setId(1L);
        StudySessionDTO studySessionDTO = studySessionMapper.toDto(studySession);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restStudySessionMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(studySessionDTO)))
            .andExpect(status().isBadRequest());

        // Validate the StudySession in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void getAllStudySessions() throws Exception {
        // Initialize the database
        insertedStudySession = studySessionRepository.saveAndFlush(studySession);

        // Get all the studySessionList
        restStudySessionMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(studySession.getId().intValue())))
            .andExpect(jsonPath("$.[*].startAt").value(hasItem(DEFAULT_START_AT.toString())))
            .andExpect(jsonPath("$.[*].endAt").value(hasItem(DEFAULT_END_AT.toString())))
            .andExpect(jsonPath("$.[*].durationMinutes").value(hasItem(DEFAULT_DURATION_MINUTES)));
    }

    @Test
    @Transactional
    void getStudySession() throws Exception {
        // Initialize the database
        insertedStudySession = studySessionRepository.saveAndFlush(studySession);

        // Get the studySession
        restStudySessionMockMvc
            .perform(get(ENTITY_API_URL_ID, studySession.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(studySession.getId().intValue()))
            .andExpect(jsonPath("$.startAt").value(DEFAULT_START_AT.toString()))
            .andExpect(jsonPath("$.endAt").value(DEFAULT_END_AT.toString()))
            .andExpect(jsonPath("$.durationMinutes").value(DEFAULT_DURATION_MINUTES));
    }

    @Test
    @Transactional
    void getNonExistingStudySession() throws Exception {
        // Get the studySession
        restStudySessionMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingStudySession() throws Exception {
        // Initialize the database
        insertedStudySession = studySessionRepository.saveAndFlush(studySession);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the studySession
        StudySession updatedStudySession = studySessionRepository.findById(studySession.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedStudySession are not directly saved in db
        em.detach(updatedStudySession);
        updatedStudySession.startAt(UPDATED_START_AT).endAt(UPDATED_END_AT).durationMinutes(UPDATED_DURATION_MINUTES);
        StudySessionDTO studySessionDTO = studySessionMapper.toDto(updatedStudySession);

        restStudySessionMockMvc
            .perform(
                put(ENTITY_API_URL_ID, studySessionDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(studySessionDTO))
            )
            .andExpect(status().isOk());

        // Validate the StudySession in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedStudySessionToMatchAllProperties(updatedStudySession);
    }

    @Test
    @Transactional
    void putNonExistingStudySession() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        studySession.setId(longCount.incrementAndGet());

        // Create the StudySession
        StudySessionDTO studySessionDTO = studySessionMapper.toDto(studySession);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restStudySessionMockMvc
            .perform(
                put(ENTITY_API_URL_ID, studySessionDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(studySessionDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the StudySession in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchStudySession() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        studySession.setId(longCount.incrementAndGet());

        // Create the StudySession
        StudySessionDTO studySessionDTO = studySessionMapper.toDto(studySession);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restStudySessionMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(studySessionDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the StudySession in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamStudySession() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        studySession.setId(longCount.incrementAndGet());

        // Create the StudySession
        StudySessionDTO studySessionDTO = studySessionMapper.toDto(studySession);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restStudySessionMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(studySessionDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the StudySession in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateStudySessionWithPatch() throws Exception {
        // Initialize the database
        insertedStudySession = studySessionRepository.saveAndFlush(studySession);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the studySession using partial update
        StudySession partialUpdatedStudySession = new StudySession();
        partialUpdatedStudySession.setId(studySession.getId());

        partialUpdatedStudySession.startAt(UPDATED_START_AT).endAt(UPDATED_END_AT);

        restStudySessionMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedStudySession.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedStudySession))
            )
            .andExpect(status().isOk());

        // Validate the StudySession in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertStudySessionUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedStudySession, studySession),
            getPersistedStudySession(studySession)
        );
    }

    @Test
    @Transactional
    void fullUpdateStudySessionWithPatch() throws Exception {
        // Initialize the database
        insertedStudySession = studySessionRepository.saveAndFlush(studySession);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the studySession using partial update
        StudySession partialUpdatedStudySession = new StudySession();
        partialUpdatedStudySession.setId(studySession.getId());

        partialUpdatedStudySession.startAt(UPDATED_START_AT).endAt(UPDATED_END_AT).durationMinutes(UPDATED_DURATION_MINUTES);

        restStudySessionMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedStudySession.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedStudySession))
            )
            .andExpect(status().isOk());

        // Validate the StudySession in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertStudySessionUpdatableFieldsEquals(partialUpdatedStudySession, getPersistedStudySession(partialUpdatedStudySession));
    }

    @Test
    @Transactional
    void patchNonExistingStudySession() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        studySession.setId(longCount.incrementAndGet());

        // Create the StudySession
        StudySessionDTO studySessionDTO = studySessionMapper.toDto(studySession);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restStudySessionMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, studySessionDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(studySessionDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the StudySession in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchStudySession() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        studySession.setId(longCount.incrementAndGet());

        // Create the StudySession
        StudySessionDTO studySessionDTO = studySessionMapper.toDto(studySession);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restStudySessionMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(studySessionDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the StudySession in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamStudySession() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        studySession.setId(longCount.incrementAndGet());

        // Create the StudySession
        StudySessionDTO studySessionDTO = studySessionMapper.toDto(studySession);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restStudySessionMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(studySessionDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the StudySession in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteStudySession() throws Exception {
        // Initialize the database
        insertedStudySession = studySessionRepository.saveAndFlush(studySession);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the studySession
        restStudySessionMockMvc
            .perform(delete(ENTITY_API_URL_ID, studySession.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return studySessionRepository.count();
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

    protected StudySession getPersistedStudySession(StudySession studySession) {
        return studySessionRepository.findById(studySession.getId()).orElseThrow();
    }

    protected void assertPersistedStudySessionToMatchAllProperties(StudySession expectedStudySession) {
        assertStudySessionAllPropertiesEquals(expectedStudySession, getPersistedStudySession(expectedStudySession));
    }

    protected void assertPersistedStudySessionToMatchUpdatableProperties(StudySession expectedStudySession) {
        assertStudySessionAllUpdatablePropertiesEquals(expectedStudySession, getPersistedStudySession(expectedStudySession));
    }
}
