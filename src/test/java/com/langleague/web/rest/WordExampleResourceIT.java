package com.langleague.web.rest;

import static com.langleague.domain.WordExampleAsserts.*;
import static com.langleague.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.langleague.IntegrationTest;
import com.langleague.domain.WordExample;
import com.langleague.repository.WordExampleRepository;
import com.langleague.service.dto.WordExampleDTO;
import com.langleague.service.mapper.WordExampleMapper;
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
 * Integration tests for the {@link WordExampleResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class WordExampleResourceIT {

    private static final String DEFAULT_EXAMPLE_TEXT = "AAAAAAAAAA";
    private static final String UPDATED_EXAMPLE_TEXT = "BBBBBBBBBB";

    private static final String DEFAULT_TRANSLATION = "AAAAAAAAAA";
    private static final String UPDATED_TRANSLATION = "BBBBBBBBBB";

    private static final String ENTITY_API_URL = "/api/word-examples";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private WordExampleRepository wordExampleRepository;

    @Autowired
    private WordExampleMapper wordExampleMapper;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restWordExampleMockMvc;

    private WordExample wordExample;

    private WordExample insertedWordExample;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static WordExample createEntity() {
        return new WordExample().exampleText(DEFAULT_EXAMPLE_TEXT).translation(DEFAULT_TRANSLATION);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static WordExample createUpdatedEntity() {
        return new WordExample().exampleText(UPDATED_EXAMPLE_TEXT).translation(UPDATED_TRANSLATION);
    }

    @BeforeEach
    void initTest() {
        wordExample = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedWordExample != null) {
            wordExampleRepository.delete(insertedWordExample);
            insertedWordExample = null;
        }
    }

    @Test
    @Transactional
    void createWordExample() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the WordExample
        WordExampleDTO wordExampleDTO = wordExampleMapper.toDto(wordExample);
        var returnedWordExampleDTO = om.readValue(
            restWordExampleMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(wordExampleDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            WordExampleDTO.class
        );

        // Validate the WordExample in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedWordExample = wordExampleMapper.toEntity(returnedWordExampleDTO);
        assertWordExampleUpdatableFieldsEquals(returnedWordExample, getPersistedWordExample(returnedWordExample));

        insertedWordExample = returnedWordExample;
    }

    @Test
    @Transactional
    void createWordExampleWithExistingId() throws Exception {
        // Create the WordExample with an existing ID
        wordExample.setId(1L);
        WordExampleDTO wordExampleDTO = wordExampleMapper.toDto(wordExample);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restWordExampleMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(wordExampleDTO)))
            .andExpect(status().isBadRequest());

        // Validate the WordExample in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void getAllWordExamples() throws Exception {
        // Initialize the database
        insertedWordExample = wordExampleRepository.saveAndFlush(wordExample);

        // Get all the wordExampleList
        restWordExampleMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(wordExample.getId().intValue())))
            .andExpect(jsonPath("$.[*].exampleText").value(hasItem(DEFAULT_EXAMPLE_TEXT)))
            .andExpect(jsonPath("$.[*].translation").value(hasItem(DEFAULT_TRANSLATION)));
    }

    @Test
    @Transactional
    void getWordExample() throws Exception {
        // Initialize the database
        insertedWordExample = wordExampleRepository.saveAndFlush(wordExample);

        // Get the wordExample
        restWordExampleMockMvc
            .perform(get(ENTITY_API_URL_ID, wordExample.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(wordExample.getId().intValue()))
            .andExpect(jsonPath("$.exampleText").value(DEFAULT_EXAMPLE_TEXT))
            .andExpect(jsonPath("$.translation").value(DEFAULT_TRANSLATION));
    }

    @Test
    @Transactional
    void getNonExistingWordExample() throws Exception {
        // Get the wordExample
        restWordExampleMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingWordExample() throws Exception {
        // Initialize the database
        insertedWordExample = wordExampleRepository.saveAndFlush(wordExample);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the wordExample
        WordExample updatedWordExample = wordExampleRepository.findById(wordExample.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedWordExample are not directly saved in db
        em.detach(updatedWordExample);
        updatedWordExample.exampleText(UPDATED_EXAMPLE_TEXT).translation(UPDATED_TRANSLATION);
        WordExampleDTO wordExampleDTO = wordExampleMapper.toDto(updatedWordExample);

        restWordExampleMockMvc
            .perform(
                put(ENTITY_API_URL_ID, wordExampleDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(wordExampleDTO))
            )
            .andExpect(status().isOk());

        // Validate the WordExample in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedWordExampleToMatchAllProperties(updatedWordExample);
    }

    @Test
    @Transactional
    void putNonExistingWordExample() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        wordExample.setId(longCount.incrementAndGet());

        // Create the WordExample
        WordExampleDTO wordExampleDTO = wordExampleMapper.toDto(wordExample);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restWordExampleMockMvc
            .perform(
                put(ENTITY_API_URL_ID, wordExampleDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(wordExampleDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the WordExample in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchWordExample() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        wordExample.setId(longCount.incrementAndGet());

        // Create the WordExample
        WordExampleDTO wordExampleDTO = wordExampleMapper.toDto(wordExample);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restWordExampleMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(wordExampleDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the WordExample in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamWordExample() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        wordExample.setId(longCount.incrementAndGet());

        // Create the WordExample
        WordExampleDTO wordExampleDTO = wordExampleMapper.toDto(wordExample);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restWordExampleMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(wordExampleDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the WordExample in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateWordExampleWithPatch() throws Exception {
        // Initialize the database
        insertedWordExample = wordExampleRepository.saveAndFlush(wordExample);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the wordExample using partial update
        WordExample partialUpdatedWordExample = new WordExample();
        partialUpdatedWordExample.setId(wordExample.getId());

        partialUpdatedWordExample.exampleText(UPDATED_EXAMPLE_TEXT);

        restWordExampleMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedWordExample.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedWordExample))
            )
            .andExpect(status().isOk());

        // Validate the WordExample in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertWordExampleUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedWordExample, wordExample),
            getPersistedWordExample(wordExample)
        );
    }

    @Test
    @Transactional
    void fullUpdateWordExampleWithPatch() throws Exception {
        // Initialize the database
        insertedWordExample = wordExampleRepository.saveAndFlush(wordExample);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the wordExample using partial update
        WordExample partialUpdatedWordExample = new WordExample();
        partialUpdatedWordExample.setId(wordExample.getId());

        partialUpdatedWordExample.exampleText(UPDATED_EXAMPLE_TEXT).translation(UPDATED_TRANSLATION);

        restWordExampleMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedWordExample.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedWordExample))
            )
            .andExpect(status().isOk());

        // Validate the WordExample in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertWordExampleUpdatableFieldsEquals(partialUpdatedWordExample, getPersistedWordExample(partialUpdatedWordExample));
    }

    @Test
    @Transactional
    void patchNonExistingWordExample() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        wordExample.setId(longCount.incrementAndGet());

        // Create the WordExample
        WordExampleDTO wordExampleDTO = wordExampleMapper.toDto(wordExample);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restWordExampleMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, wordExampleDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(wordExampleDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the WordExample in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchWordExample() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        wordExample.setId(longCount.incrementAndGet());

        // Create the WordExample
        WordExampleDTO wordExampleDTO = wordExampleMapper.toDto(wordExample);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restWordExampleMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(wordExampleDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the WordExample in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamWordExample() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        wordExample.setId(longCount.incrementAndGet());

        // Create the WordExample
        WordExampleDTO wordExampleDTO = wordExampleMapper.toDto(wordExample);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restWordExampleMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(wordExampleDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the WordExample in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteWordExample() throws Exception {
        // Initialize the database
        insertedWordExample = wordExampleRepository.saveAndFlush(wordExample);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the wordExample
        restWordExampleMockMvc
            .perform(delete(ENTITY_API_URL_ID, wordExample.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return wordExampleRepository.count();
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

    protected WordExample getPersistedWordExample(WordExample wordExample) {
        return wordExampleRepository.findById(wordExample.getId()).orElseThrow();
    }

    protected void assertPersistedWordExampleToMatchAllProperties(WordExample expectedWordExample) {
        assertWordExampleAllPropertiesEquals(expectedWordExample, getPersistedWordExample(expectedWordExample));
    }

    protected void assertPersistedWordExampleToMatchUpdatableProperties(WordExample expectedWordExample) {
        assertWordExampleAllUpdatablePropertiesEquals(expectedWordExample, getPersistedWordExample(expectedWordExample));
    }
}
