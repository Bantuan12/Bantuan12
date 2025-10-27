package com.langleague.web.rest;

import static com.langleague.domain.SpeakingExerciseAsserts.*;
import static com.langleague.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.langleague.IntegrationTest;
import com.langleague.domain.SpeakingExercise;
import com.langleague.repository.SpeakingExerciseRepository;
import com.langleague.service.dto.SpeakingExerciseDTO;
import com.langleague.service.mapper.SpeakingExerciseMapper;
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
 * Integration tests for the {@link SpeakingExerciseResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class SpeakingExerciseResourceIT {

    private static final String DEFAULT_PROMPT = "AAAAAAAAAA";
    private static final String UPDATED_PROMPT = "BBBBBBBBBB";

    private static final String DEFAULT_SAMPLE_AUDIO = "AAAAAAAAAA";
    private static final String UPDATED_SAMPLE_AUDIO = "BBBBBBBBBB";

    private static final String DEFAULT_TARGET_PHRASE = "AAAAAAAAAA";
    private static final String UPDATED_TARGET_PHRASE = "BBBBBBBBBB";

    private static final String DEFAULT_EVALUATION_METHOD = "AAAAAAAAAA";
    private static final String UPDATED_EVALUATION_METHOD = "BBBBBBBBBB";

    private static final String ENTITY_API_URL = "/api/speaking-exercises";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private SpeakingExerciseRepository speakingExerciseRepository;

    @Autowired
    private SpeakingExerciseMapper speakingExerciseMapper;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restSpeakingExerciseMockMvc;

    private SpeakingExercise speakingExercise;

    private SpeakingExercise insertedSpeakingExercise;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static SpeakingExercise createEntity() {
        return new SpeakingExercise()
            .prompt(DEFAULT_PROMPT)
            .sampleAudio(DEFAULT_SAMPLE_AUDIO)
            .targetPhrase(DEFAULT_TARGET_PHRASE)
            .evaluationMethod(DEFAULT_EVALUATION_METHOD);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static SpeakingExercise createUpdatedEntity() {
        return new SpeakingExercise()
            .prompt(UPDATED_PROMPT)
            .sampleAudio(UPDATED_SAMPLE_AUDIO)
            .targetPhrase(UPDATED_TARGET_PHRASE)
            .evaluationMethod(UPDATED_EVALUATION_METHOD);
    }

    @BeforeEach
    void initTest() {
        speakingExercise = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedSpeakingExercise != null) {
            speakingExerciseRepository.delete(insertedSpeakingExercise);
            insertedSpeakingExercise = null;
        }
    }

    @Test
    @Transactional
    void createSpeakingExercise() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the SpeakingExercise
        SpeakingExerciseDTO speakingExerciseDTO = speakingExerciseMapper.toDto(speakingExercise);
        var returnedSpeakingExerciseDTO = om.readValue(
            restSpeakingExerciseMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(speakingExerciseDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            SpeakingExerciseDTO.class
        );

        // Validate the SpeakingExercise in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedSpeakingExercise = speakingExerciseMapper.toEntity(returnedSpeakingExerciseDTO);
        assertSpeakingExerciseUpdatableFieldsEquals(returnedSpeakingExercise, getPersistedSpeakingExercise(returnedSpeakingExercise));

        insertedSpeakingExercise = returnedSpeakingExercise;
    }

    @Test
    @Transactional
    void createSpeakingExerciseWithExistingId() throws Exception {
        // Create the SpeakingExercise with an existing ID
        speakingExercise.setId(1L);
        SpeakingExerciseDTO speakingExerciseDTO = speakingExerciseMapper.toDto(speakingExercise);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restSpeakingExerciseMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(speakingExerciseDTO)))
            .andExpect(status().isBadRequest());

        // Validate the SpeakingExercise in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void getAllSpeakingExercises() throws Exception {
        // Initialize the database
        insertedSpeakingExercise = speakingExerciseRepository.saveAndFlush(speakingExercise);

        // Get all the speakingExerciseList
        restSpeakingExerciseMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(speakingExercise.getId().intValue())))
            .andExpect(jsonPath("$.[*].prompt").value(hasItem(DEFAULT_PROMPT)))
            .andExpect(jsonPath("$.[*].sampleAudio").value(hasItem(DEFAULT_SAMPLE_AUDIO)))
            .andExpect(jsonPath("$.[*].targetPhrase").value(hasItem(DEFAULT_TARGET_PHRASE)))
            .andExpect(jsonPath("$.[*].evaluationMethod").value(hasItem(DEFAULT_EVALUATION_METHOD)));
    }

    @Test
    @Transactional
    void getSpeakingExercise() throws Exception {
        // Initialize the database
        insertedSpeakingExercise = speakingExerciseRepository.saveAndFlush(speakingExercise);

        // Get the speakingExercise
        restSpeakingExerciseMockMvc
            .perform(get(ENTITY_API_URL_ID, speakingExercise.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(speakingExercise.getId().intValue()))
            .andExpect(jsonPath("$.prompt").value(DEFAULT_PROMPT))
            .andExpect(jsonPath("$.sampleAudio").value(DEFAULT_SAMPLE_AUDIO))
            .andExpect(jsonPath("$.targetPhrase").value(DEFAULT_TARGET_PHRASE))
            .andExpect(jsonPath("$.evaluationMethod").value(DEFAULT_EVALUATION_METHOD));
    }

    @Test
    @Transactional
    void getNonExistingSpeakingExercise() throws Exception {
        // Get the speakingExercise
        restSpeakingExerciseMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingSpeakingExercise() throws Exception {
        // Initialize the database
        insertedSpeakingExercise = speakingExerciseRepository.saveAndFlush(speakingExercise);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the speakingExercise
        SpeakingExercise updatedSpeakingExercise = speakingExerciseRepository.findById(speakingExercise.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedSpeakingExercise are not directly saved in db
        em.detach(updatedSpeakingExercise);
        updatedSpeakingExercise
            .prompt(UPDATED_PROMPT)
            .sampleAudio(UPDATED_SAMPLE_AUDIO)
            .targetPhrase(UPDATED_TARGET_PHRASE)
            .evaluationMethod(UPDATED_EVALUATION_METHOD);
        SpeakingExerciseDTO speakingExerciseDTO = speakingExerciseMapper.toDto(updatedSpeakingExercise);

        restSpeakingExerciseMockMvc
            .perform(
                put(ENTITY_API_URL_ID, speakingExerciseDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(speakingExerciseDTO))
            )
            .andExpect(status().isOk());

        // Validate the SpeakingExercise in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedSpeakingExerciseToMatchAllProperties(updatedSpeakingExercise);
    }

    @Test
    @Transactional
    void putNonExistingSpeakingExercise() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        speakingExercise.setId(longCount.incrementAndGet());

        // Create the SpeakingExercise
        SpeakingExerciseDTO speakingExerciseDTO = speakingExerciseMapper.toDto(speakingExercise);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restSpeakingExerciseMockMvc
            .perform(
                put(ENTITY_API_URL_ID, speakingExerciseDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(speakingExerciseDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the SpeakingExercise in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchSpeakingExercise() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        speakingExercise.setId(longCount.incrementAndGet());

        // Create the SpeakingExercise
        SpeakingExerciseDTO speakingExerciseDTO = speakingExerciseMapper.toDto(speakingExercise);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restSpeakingExerciseMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(speakingExerciseDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the SpeakingExercise in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamSpeakingExercise() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        speakingExercise.setId(longCount.incrementAndGet());

        // Create the SpeakingExercise
        SpeakingExerciseDTO speakingExerciseDTO = speakingExerciseMapper.toDto(speakingExercise);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restSpeakingExerciseMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(speakingExerciseDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the SpeakingExercise in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateSpeakingExerciseWithPatch() throws Exception {
        // Initialize the database
        insertedSpeakingExercise = speakingExerciseRepository.saveAndFlush(speakingExercise);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the speakingExercise using partial update
        SpeakingExercise partialUpdatedSpeakingExercise = new SpeakingExercise();
        partialUpdatedSpeakingExercise.setId(speakingExercise.getId());

        partialUpdatedSpeakingExercise.prompt(UPDATED_PROMPT).sampleAudio(UPDATED_SAMPLE_AUDIO);

        restSpeakingExerciseMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedSpeakingExercise.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedSpeakingExercise))
            )
            .andExpect(status().isOk());

        // Validate the SpeakingExercise in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertSpeakingExerciseUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedSpeakingExercise, speakingExercise),
            getPersistedSpeakingExercise(speakingExercise)
        );
    }

    @Test
    @Transactional
    void fullUpdateSpeakingExerciseWithPatch() throws Exception {
        // Initialize the database
        insertedSpeakingExercise = speakingExerciseRepository.saveAndFlush(speakingExercise);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the speakingExercise using partial update
        SpeakingExercise partialUpdatedSpeakingExercise = new SpeakingExercise();
        partialUpdatedSpeakingExercise.setId(speakingExercise.getId());

        partialUpdatedSpeakingExercise
            .prompt(UPDATED_PROMPT)
            .sampleAudio(UPDATED_SAMPLE_AUDIO)
            .targetPhrase(UPDATED_TARGET_PHRASE)
            .evaluationMethod(UPDATED_EVALUATION_METHOD);

        restSpeakingExerciseMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedSpeakingExercise.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedSpeakingExercise))
            )
            .andExpect(status().isOk());

        // Validate the SpeakingExercise in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertSpeakingExerciseUpdatableFieldsEquals(
            partialUpdatedSpeakingExercise,
            getPersistedSpeakingExercise(partialUpdatedSpeakingExercise)
        );
    }

    @Test
    @Transactional
    void patchNonExistingSpeakingExercise() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        speakingExercise.setId(longCount.incrementAndGet());

        // Create the SpeakingExercise
        SpeakingExerciseDTO speakingExerciseDTO = speakingExerciseMapper.toDto(speakingExercise);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restSpeakingExerciseMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, speakingExerciseDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(speakingExerciseDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the SpeakingExercise in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchSpeakingExercise() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        speakingExercise.setId(longCount.incrementAndGet());

        // Create the SpeakingExercise
        SpeakingExerciseDTO speakingExerciseDTO = speakingExerciseMapper.toDto(speakingExercise);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restSpeakingExerciseMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(speakingExerciseDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the SpeakingExercise in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamSpeakingExercise() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        speakingExercise.setId(longCount.incrementAndGet());

        // Create the SpeakingExercise
        SpeakingExerciseDTO speakingExerciseDTO = speakingExerciseMapper.toDto(speakingExercise);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restSpeakingExerciseMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(speakingExerciseDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the SpeakingExercise in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteSpeakingExercise() throws Exception {
        // Initialize the database
        insertedSpeakingExercise = speakingExerciseRepository.saveAndFlush(speakingExercise);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the speakingExercise
        restSpeakingExerciseMockMvc
            .perform(delete(ENTITY_API_URL_ID, speakingExercise.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return speakingExerciseRepository.count();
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

    protected SpeakingExercise getPersistedSpeakingExercise(SpeakingExercise speakingExercise) {
        return speakingExerciseRepository.findById(speakingExercise.getId()).orElseThrow();
    }

    protected void assertPersistedSpeakingExerciseToMatchAllProperties(SpeakingExercise expectedSpeakingExercise) {
        assertSpeakingExerciseAllPropertiesEquals(expectedSpeakingExercise, getPersistedSpeakingExercise(expectedSpeakingExercise));
    }

    protected void assertPersistedSpeakingExerciseToMatchUpdatableProperties(SpeakingExercise expectedSpeakingExercise) {
        assertSpeakingExerciseAllUpdatablePropertiesEquals(
            expectedSpeakingExercise,
            getPersistedSpeakingExercise(expectedSpeakingExercise)
        );
    }
}
