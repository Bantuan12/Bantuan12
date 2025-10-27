package com.langleague.web.rest;

import static com.langleague.domain.WordRelationAsserts.*;
import static com.langleague.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.langleague.IntegrationTest;
import com.langleague.domain.WordRelation;
import com.langleague.domain.enumeration.RelationType;
import com.langleague.repository.WordRelationRepository;
import com.langleague.service.dto.WordRelationDTO;
import com.langleague.service.mapper.WordRelationMapper;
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
 * Integration tests for the {@link WordRelationResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class WordRelationResourceIT {

    private static final RelationType DEFAULT_RELATION_TYPE = RelationType.SYNONYM;
    private static final RelationType UPDATED_RELATION_TYPE = RelationType.ANTONYM;

    private static final String DEFAULT_DESCRIPTION = "AAAAAAAAAA";
    private static final String UPDATED_DESCRIPTION = "BBBBBBBBBB";

    private static final String ENTITY_API_URL = "/api/word-relations";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private WordRelationRepository wordRelationRepository;

    @Autowired
    private WordRelationMapper wordRelationMapper;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restWordRelationMockMvc;

    private WordRelation wordRelation;

    private WordRelation insertedWordRelation;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static WordRelation createEntity() {
        return new WordRelation().relationType(DEFAULT_RELATION_TYPE).description(DEFAULT_DESCRIPTION);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static WordRelation createUpdatedEntity() {
        return new WordRelation().relationType(UPDATED_RELATION_TYPE).description(UPDATED_DESCRIPTION);
    }

    @BeforeEach
    void initTest() {
        wordRelation = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedWordRelation != null) {
            wordRelationRepository.delete(insertedWordRelation);
            insertedWordRelation = null;
        }
    }

    @Test
    @Transactional
    void createWordRelation() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the WordRelation
        WordRelationDTO wordRelationDTO = wordRelationMapper.toDto(wordRelation);
        var returnedWordRelationDTO = om.readValue(
            restWordRelationMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(wordRelationDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            WordRelationDTO.class
        );

        // Validate the WordRelation in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedWordRelation = wordRelationMapper.toEntity(returnedWordRelationDTO);
        assertWordRelationUpdatableFieldsEquals(returnedWordRelation, getPersistedWordRelation(returnedWordRelation));

        insertedWordRelation = returnedWordRelation;
    }

    @Test
    @Transactional
    void createWordRelationWithExistingId() throws Exception {
        // Create the WordRelation with an existing ID
        wordRelation.setId(1L);
        WordRelationDTO wordRelationDTO = wordRelationMapper.toDto(wordRelation);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restWordRelationMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(wordRelationDTO)))
            .andExpect(status().isBadRequest());

        // Validate the WordRelation in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void getAllWordRelations() throws Exception {
        // Initialize the database
        insertedWordRelation = wordRelationRepository.saveAndFlush(wordRelation);

        // Get all the wordRelationList
        restWordRelationMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(wordRelation.getId().intValue())))
            .andExpect(jsonPath("$.[*].relationType").value(hasItem(DEFAULT_RELATION_TYPE.toString())))
            .andExpect(jsonPath("$.[*].description").value(hasItem(DEFAULT_DESCRIPTION)));
    }

    @Test
    @Transactional
    void getWordRelation() throws Exception {
        // Initialize the database
        insertedWordRelation = wordRelationRepository.saveAndFlush(wordRelation);

        // Get the wordRelation
        restWordRelationMockMvc
            .perform(get(ENTITY_API_URL_ID, wordRelation.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(wordRelation.getId().intValue()))
            .andExpect(jsonPath("$.relationType").value(DEFAULT_RELATION_TYPE.toString()))
            .andExpect(jsonPath("$.description").value(DEFAULT_DESCRIPTION));
    }

    @Test
    @Transactional
    void getNonExistingWordRelation() throws Exception {
        // Get the wordRelation
        restWordRelationMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingWordRelation() throws Exception {
        // Initialize the database
        insertedWordRelation = wordRelationRepository.saveAndFlush(wordRelation);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the wordRelation
        WordRelation updatedWordRelation = wordRelationRepository.findById(wordRelation.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedWordRelation are not directly saved in db
        em.detach(updatedWordRelation);
        updatedWordRelation.relationType(UPDATED_RELATION_TYPE).description(UPDATED_DESCRIPTION);
        WordRelationDTO wordRelationDTO = wordRelationMapper.toDto(updatedWordRelation);

        restWordRelationMockMvc
            .perform(
                put(ENTITY_API_URL_ID, wordRelationDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(wordRelationDTO))
            )
            .andExpect(status().isOk());

        // Validate the WordRelation in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedWordRelationToMatchAllProperties(updatedWordRelation);
    }

    @Test
    @Transactional
    void putNonExistingWordRelation() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        wordRelation.setId(longCount.incrementAndGet());

        // Create the WordRelation
        WordRelationDTO wordRelationDTO = wordRelationMapper.toDto(wordRelation);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restWordRelationMockMvc
            .perform(
                put(ENTITY_API_URL_ID, wordRelationDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(wordRelationDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the WordRelation in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchWordRelation() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        wordRelation.setId(longCount.incrementAndGet());

        // Create the WordRelation
        WordRelationDTO wordRelationDTO = wordRelationMapper.toDto(wordRelation);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restWordRelationMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(wordRelationDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the WordRelation in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamWordRelation() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        wordRelation.setId(longCount.incrementAndGet());

        // Create the WordRelation
        WordRelationDTO wordRelationDTO = wordRelationMapper.toDto(wordRelation);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restWordRelationMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(wordRelationDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the WordRelation in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateWordRelationWithPatch() throws Exception {
        // Initialize the database
        insertedWordRelation = wordRelationRepository.saveAndFlush(wordRelation);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the wordRelation using partial update
        WordRelation partialUpdatedWordRelation = new WordRelation();
        partialUpdatedWordRelation.setId(wordRelation.getId());

        restWordRelationMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedWordRelation.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedWordRelation))
            )
            .andExpect(status().isOk());

        // Validate the WordRelation in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertWordRelationUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedWordRelation, wordRelation),
            getPersistedWordRelation(wordRelation)
        );
    }

    @Test
    @Transactional
    void fullUpdateWordRelationWithPatch() throws Exception {
        // Initialize the database
        insertedWordRelation = wordRelationRepository.saveAndFlush(wordRelation);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the wordRelation using partial update
        WordRelation partialUpdatedWordRelation = new WordRelation();
        partialUpdatedWordRelation.setId(wordRelation.getId());

        partialUpdatedWordRelation.relationType(UPDATED_RELATION_TYPE).description(UPDATED_DESCRIPTION);

        restWordRelationMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedWordRelation.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedWordRelation))
            )
            .andExpect(status().isOk());

        // Validate the WordRelation in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertWordRelationUpdatableFieldsEquals(partialUpdatedWordRelation, getPersistedWordRelation(partialUpdatedWordRelation));
    }

    @Test
    @Transactional
    void patchNonExistingWordRelation() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        wordRelation.setId(longCount.incrementAndGet());

        // Create the WordRelation
        WordRelationDTO wordRelationDTO = wordRelationMapper.toDto(wordRelation);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restWordRelationMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, wordRelationDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(wordRelationDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the WordRelation in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchWordRelation() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        wordRelation.setId(longCount.incrementAndGet());

        // Create the WordRelation
        WordRelationDTO wordRelationDTO = wordRelationMapper.toDto(wordRelation);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restWordRelationMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(wordRelationDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the WordRelation in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamWordRelation() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        wordRelation.setId(longCount.incrementAndGet());

        // Create the WordRelation
        WordRelationDTO wordRelationDTO = wordRelationMapper.toDto(wordRelation);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restWordRelationMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(wordRelationDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the WordRelation in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteWordRelation() throws Exception {
        // Initialize the database
        insertedWordRelation = wordRelationRepository.saveAndFlush(wordRelation);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the wordRelation
        restWordRelationMockMvc
            .perform(delete(ENTITY_API_URL_ID, wordRelation.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return wordRelationRepository.count();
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

    protected WordRelation getPersistedWordRelation(WordRelation wordRelation) {
        return wordRelationRepository.findById(wordRelation.getId()).orElseThrow();
    }

    protected void assertPersistedWordRelationToMatchAllProperties(WordRelation expectedWordRelation) {
        assertWordRelationAllPropertiesEquals(expectedWordRelation, getPersistedWordRelation(expectedWordRelation));
    }

    protected void assertPersistedWordRelationToMatchUpdatableProperties(WordRelation expectedWordRelation) {
        assertWordRelationAllUpdatablePropertiesEquals(expectedWordRelation, getPersistedWordRelation(expectedWordRelation));
    }
}
