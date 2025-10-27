package com.langleague.web.rest;

import static com.langleague.domain.ListeningExerciseAsserts.*;
import static com.langleague.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.langleague.IntegrationTest;
import com.langleague.domain.ListeningExercise;
import com.langleague.repository.ListeningExerciseRepository;
import com.langleague.service.dto.ListeningExerciseDTO;
import com.langleague.service.mapper.ListeningExerciseMapper;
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
 * Integration tests for the {@link ListeningExerciseResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class ListeningExerciseResourceIT {

    private static final String DEFAULT_AUDIO_PATH = "AAAAAAAAAA";
    private static final String UPDATED_AUDIO_PATH = "BBBBBBBBBB";

    private static final String DEFAULT_TRANSCRIPT = "AAAAAAAAAA";
    private static final String UPDATED_TRANSCRIPT = "BBBBBBBBBB";

    private static final String DEFAULT_QUESTION = "AAAAAAAAAA";
    private static final String UPDATED_QUESTION = "BBBBBBBBBB";

    private static final String DEFAULT_OPTION_A = "AAAAAAAAAA";
    private static final String UPDATED_OPTION_A = "BBBBBBBBBB";

    private static final String DEFAULT_OPTION_B = "AAAAAAAAAA";
    private static final String UPDATED_OPTION_B = "BBBBBBBBBB";

    private static final String DEFAULT_OPTION_C = "AAAAAAAAAA";
    private static final String UPDATED_OPTION_C = "BBBBBBBBBB";

    private static final String DEFAULT_CORRECT_OPTION = "AAAAAAAAAA";
    private static final String UPDATED_CORRECT_OPTION = "BBBBBBBBBB";

    private static final Integer DEFAULT_CHART = 1;
    private static final Integer UPDATED_CHART = 2;

    private static final String ENTITY_API_URL = "/api/listening-exercises";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private ListeningExerciseRepository listeningExerciseRepository;

    @Autowired
    private ListeningExerciseMapper listeningExerciseMapper;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restListeningExerciseMockMvc;

    private ListeningExercise listeningExercise;

    private ListeningExercise insertedListeningExercise;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static ListeningExercise createEntity() {
        return new ListeningExercise()
            .audioPath(DEFAULT_AUDIO_PATH)
            .transcript(DEFAULT_TRANSCRIPT)
            .question(DEFAULT_QUESTION)
            .optionA(DEFAULT_OPTION_A)
            .optionB(DEFAULT_OPTION_B)
            .optionC(DEFAULT_OPTION_C)
            .correctOption(DEFAULT_CORRECT_OPTION)
            .chart(DEFAULT_CHART);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static ListeningExercise createUpdatedEntity() {
        return new ListeningExercise()
            .audioPath(UPDATED_AUDIO_PATH)
            .transcript(UPDATED_TRANSCRIPT)
            .question(UPDATED_QUESTION)
            .optionA(UPDATED_OPTION_A)
            .optionB(UPDATED_OPTION_B)
            .optionC(UPDATED_OPTION_C)
            .correctOption(UPDATED_CORRECT_OPTION)
            .chart(UPDATED_CHART);
    }

    @BeforeEach
    void initTest() {
        listeningExercise = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedListeningExercise != null) {
            listeningExerciseRepository.delete(insertedListeningExercise);
            insertedListeningExercise = null;
        }
    }

    @Test
    @Transactional
    void createListeningExercise() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the ListeningExercise
        ListeningExerciseDTO listeningExerciseDTO = listeningExerciseMapper.toDto(listeningExercise);
        var returnedListeningExerciseDTO = om.readValue(
            restListeningExerciseMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(listeningExerciseDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            ListeningExerciseDTO.class
        );

        // Validate the ListeningExercise in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedListeningExercise = listeningExerciseMapper.toEntity(returnedListeningExerciseDTO);
        assertListeningExerciseUpdatableFieldsEquals(returnedListeningExercise, getPersistedListeningExercise(returnedListeningExercise));

        insertedListeningExercise = returnedListeningExercise;
    }

    @Test
    @Transactional
    void createListeningExerciseWithExistingId() throws Exception {
        // Create the ListeningExercise with an existing ID
        listeningExercise.setId(1L);
        ListeningExerciseDTO listeningExerciseDTO = listeningExerciseMapper.toDto(listeningExercise);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restListeningExerciseMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(listeningExerciseDTO)))
            .andExpect(status().isBadRequest());

        // Validate the ListeningExercise in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void getAllListeningExercises() throws Exception {
        // Initialize the database
        insertedListeningExercise = listeningExerciseRepository.saveAndFlush(listeningExercise);

        // Get all the listeningExerciseList
        restListeningExerciseMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(listeningExercise.getId().intValue())))
            .andExpect(jsonPath("$.[*].audioPath").value(hasItem(DEFAULT_AUDIO_PATH)))
            .andExpect(jsonPath("$.[*].transcript").value(hasItem(DEFAULT_TRANSCRIPT)))
            .andExpect(jsonPath("$.[*].question").value(hasItem(DEFAULT_QUESTION)))
            .andExpect(jsonPath("$.[*].optionA").value(hasItem(DEFAULT_OPTION_A)))
            .andExpect(jsonPath("$.[*].optionB").value(hasItem(DEFAULT_OPTION_B)))
            .andExpect(jsonPath("$.[*].optionC").value(hasItem(DEFAULT_OPTION_C)))
            .andExpect(jsonPath("$.[*].correctOption").value(hasItem(DEFAULT_CORRECT_OPTION)))
            .andExpect(jsonPath("$.[*].chart").value(hasItem(DEFAULT_CHART)));
    }

    @Test
    @Transactional
    void getListeningExercise() throws Exception {
        // Initialize the database
        insertedListeningExercise = listeningExerciseRepository.saveAndFlush(listeningExercise);

        // Get the listeningExercise
        restListeningExerciseMockMvc
            .perform(get(ENTITY_API_URL_ID, listeningExercise.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(listeningExercise.getId().intValue()))
            .andExpect(jsonPath("$.audioPath").value(DEFAULT_AUDIO_PATH))
            .andExpect(jsonPath("$.transcript").value(DEFAULT_TRANSCRIPT))
            .andExpect(jsonPath("$.question").value(DEFAULT_QUESTION))
            .andExpect(jsonPath("$.optionA").value(DEFAULT_OPTION_A))
            .andExpect(jsonPath("$.optionB").value(DEFAULT_OPTION_B))
            .andExpect(jsonPath("$.optionC").value(DEFAULT_OPTION_C))
            .andExpect(jsonPath("$.correctOption").value(DEFAULT_CORRECT_OPTION))
            .andExpect(jsonPath("$.chart").value(DEFAULT_CHART));
    }

    @Test
    @Transactional
    void getNonExistingListeningExercise() throws Exception {
        // Get the listeningExercise
        restListeningExerciseMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingListeningExercise() throws Exception {
        // Initialize the database
        insertedListeningExercise = listeningExerciseRepository.saveAndFlush(listeningExercise);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the listeningExercise
        ListeningExercise updatedListeningExercise = listeningExerciseRepository.findById(listeningExercise.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedListeningExercise are not directly saved in db
        em.detach(updatedListeningExercise);
        updatedListeningExercise
            .audioPath(UPDATED_AUDIO_PATH)
            .transcript(UPDATED_TRANSCRIPT)
            .question(UPDATED_QUESTION)
            .optionA(UPDATED_OPTION_A)
            .optionB(UPDATED_OPTION_B)
            .optionC(UPDATED_OPTION_C)
            .correctOption(UPDATED_CORRECT_OPTION)
            .chart(UPDATED_CHART);
        ListeningExerciseDTO listeningExerciseDTO = listeningExerciseMapper.toDto(updatedListeningExercise);

        restListeningExerciseMockMvc
            .perform(
                put(ENTITY_API_URL_ID, listeningExerciseDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(listeningExerciseDTO))
            )
            .andExpect(status().isOk());

        // Validate the ListeningExercise in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedListeningExerciseToMatchAllProperties(updatedListeningExercise);
    }

    @Test
    @Transactional
    void putNonExistingListeningExercise() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        listeningExercise.setId(longCount.incrementAndGet());

        // Create the ListeningExercise
        ListeningExerciseDTO listeningExerciseDTO = listeningExerciseMapper.toDto(listeningExercise);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restListeningExerciseMockMvc
            .perform(
                put(ENTITY_API_URL_ID, listeningExerciseDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(listeningExerciseDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ListeningExercise in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchListeningExercise() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        listeningExercise.setId(longCount.incrementAndGet());

        // Create the ListeningExercise
        ListeningExerciseDTO listeningExerciseDTO = listeningExerciseMapper.toDto(listeningExercise);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restListeningExerciseMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(listeningExerciseDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ListeningExercise in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamListeningExercise() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        listeningExercise.setId(longCount.incrementAndGet());

        // Create the ListeningExercise
        ListeningExerciseDTO listeningExerciseDTO = listeningExerciseMapper.toDto(listeningExercise);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restListeningExerciseMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(listeningExerciseDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the ListeningExercise in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateListeningExerciseWithPatch() throws Exception {
        // Initialize the database
        insertedListeningExercise = listeningExerciseRepository.saveAndFlush(listeningExercise);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the listeningExercise using partial update
        ListeningExercise partialUpdatedListeningExercise = new ListeningExercise();
        partialUpdatedListeningExercise.setId(listeningExercise.getId());

        partialUpdatedListeningExercise
            .question(UPDATED_QUESTION)
            .optionA(UPDATED_OPTION_A)
            .optionB(UPDATED_OPTION_B)
            .correctOption(UPDATED_CORRECT_OPTION);

        restListeningExerciseMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedListeningExercise.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedListeningExercise))
            )
            .andExpect(status().isOk());

        // Validate the ListeningExercise in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertListeningExerciseUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedListeningExercise, listeningExercise),
            getPersistedListeningExercise(listeningExercise)
        );
    }

    @Test
    @Transactional
    void fullUpdateListeningExerciseWithPatch() throws Exception {
        // Initialize the database
        insertedListeningExercise = listeningExerciseRepository.saveAndFlush(listeningExercise);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the listeningExercise using partial update
        ListeningExercise partialUpdatedListeningExercise = new ListeningExercise();
        partialUpdatedListeningExercise.setId(listeningExercise.getId());

        partialUpdatedListeningExercise
            .audioPath(UPDATED_AUDIO_PATH)
            .transcript(UPDATED_TRANSCRIPT)
            .question(UPDATED_QUESTION)
            .optionA(UPDATED_OPTION_A)
            .optionB(UPDATED_OPTION_B)
            .optionC(UPDATED_OPTION_C)
            .correctOption(UPDATED_CORRECT_OPTION)
            .chart(UPDATED_CHART);

        restListeningExerciseMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedListeningExercise.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedListeningExercise))
            )
            .andExpect(status().isOk());

        // Validate the ListeningExercise in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertListeningExerciseUpdatableFieldsEquals(
            partialUpdatedListeningExercise,
            getPersistedListeningExercise(partialUpdatedListeningExercise)
        );
    }

    @Test
    @Transactional
    void patchNonExistingListeningExercise() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        listeningExercise.setId(longCount.incrementAndGet());

        // Create the ListeningExercise
        ListeningExerciseDTO listeningExerciseDTO = listeningExerciseMapper.toDto(listeningExercise);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restListeningExerciseMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, listeningExerciseDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(listeningExerciseDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ListeningExercise in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchListeningExercise() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        listeningExercise.setId(longCount.incrementAndGet());

        // Create the ListeningExercise
        ListeningExerciseDTO listeningExerciseDTO = listeningExerciseMapper.toDto(listeningExercise);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restListeningExerciseMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(listeningExerciseDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ListeningExercise in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamListeningExercise() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        listeningExercise.setId(longCount.incrementAndGet());

        // Create the ListeningExercise
        ListeningExerciseDTO listeningExerciseDTO = listeningExerciseMapper.toDto(listeningExercise);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restListeningExerciseMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(listeningExerciseDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the ListeningExercise in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteListeningExercise() throws Exception {
        // Initialize the database
        insertedListeningExercise = listeningExerciseRepository.saveAndFlush(listeningExercise);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the listeningExercise
        restListeningExerciseMockMvc
            .perform(delete(ENTITY_API_URL_ID, listeningExercise.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return listeningExerciseRepository.count();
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

    protected ListeningExercise getPersistedListeningExercise(ListeningExercise listeningExercise) {
        return listeningExerciseRepository.findById(listeningExercise.getId()).orElseThrow();
    }

    protected void assertPersistedListeningExerciseToMatchAllProperties(ListeningExercise expectedListeningExercise) {
        assertListeningExerciseAllPropertiesEquals(expectedListeningExercise, getPersistedListeningExercise(expectedListeningExercise));
    }

    protected void assertPersistedListeningExerciseToMatchUpdatableProperties(ListeningExercise expectedListeningExercise) {
        assertListeningExerciseAllUpdatablePropertiesEquals(
            expectedListeningExercise,
            getPersistedListeningExercise(expectedListeningExercise)
        );
    }
}
