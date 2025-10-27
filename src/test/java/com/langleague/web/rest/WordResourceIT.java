package com.langleague.web.rest;

import static com.langleague.domain.WordAsserts.*;
import static com.langleague.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.langleague.IntegrationTest;
import com.langleague.domain.Word;
import com.langleague.repository.WordRepository;
import com.langleague.service.dto.WordDTO;
import com.langleague.service.mapper.WordMapper;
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
 * Integration tests for the {@link WordResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class WordResourceIT {

    private static final String DEFAULT_TEXT = "AAAAAAAAAA";
    private static final String UPDATED_TEXT = "BBBBBBBBBB";

    private static final String DEFAULT_MEANING = "AAAAAAAAAA";
    private static final String UPDATED_MEANING = "BBBBBBBBBB";

    private static final String DEFAULT_PRONUNCIATION = "AAAAAAAAAA";
    private static final String UPDATED_PRONUNCIATION = "BBBBBBBBBB";

    private static final String DEFAULT_PART_OF_SPEECH = "AAAAAAAAAA";
    private static final String UPDATED_PART_OF_SPEECH = "BBBBBBBBBB";

    private static final String DEFAULT_IMAGE_URL = "AAAAAAAAAA";
    private static final String UPDATED_IMAGE_URL = "BBBBBBBBBB";

    private static final String ENTITY_API_URL = "/api/words";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private WordRepository wordRepository;

    @Autowired
    private WordMapper wordMapper;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restWordMockMvc;

    private Word word;

    private Word insertedWord;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Word createEntity() {
        return new Word()
            .text(DEFAULT_TEXT)
            .meaning(DEFAULT_MEANING)
            .pronunciation(DEFAULT_PRONUNCIATION)
            .partOfSpeech(DEFAULT_PART_OF_SPEECH)
            .imageUrl(DEFAULT_IMAGE_URL);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Word createUpdatedEntity() {
        return new Word()
            .text(UPDATED_TEXT)
            .meaning(UPDATED_MEANING)
            .pronunciation(UPDATED_PRONUNCIATION)
            .partOfSpeech(UPDATED_PART_OF_SPEECH)
            .imageUrl(UPDATED_IMAGE_URL);
    }

    @BeforeEach
    void initTest() {
        word = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedWord != null) {
            wordRepository.delete(insertedWord);
            insertedWord = null;
        }
    }

    @Test
    @Transactional
    void createWord() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the Word
        WordDTO wordDTO = wordMapper.toDto(word);
        var returnedWordDTO = om.readValue(
            restWordMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(wordDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            WordDTO.class
        );

        // Validate the Word in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedWord = wordMapper.toEntity(returnedWordDTO);
        assertWordUpdatableFieldsEquals(returnedWord, getPersistedWord(returnedWord));

        insertedWord = returnedWord;
    }

    @Test
    @Transactional
    void createWordWithExistingId() throws Exception {
        // Create the Word with an existing ID
        word.setId(1L);
        WordDTO wordDTO = wordMapper.toDto(word);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restWordMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(wordDTO)))
            .andExpect(status().isBadRequest());

        // Validate the Word in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkTextIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        word.setText(null);

        // Create the Word, which fails.
        WordDTO wordDTO = wordMapper.toDto(word);

        restWordMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(wordDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllWords() throws Exception {
        // Initialize the database
        insertedWord = wordRepository.saveAndFlush(word);

        // Get all the wordList
        restWordMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(word.getId().intValue())))
            .andExpect(jsonPath("$.[*].text").value(hasItem(DEFAULT_TEXT)))
            .andExpect(jsonPath("$.[*].meaning").value(hasItem(DEFAULT_MEANING)))
            .andExpect(jsonPath("$.[*].pronunciation").value(hasItem(DEFAULT_PRONUNCIATION)))
            .andExpect(jsonPath("$.[*].partOfSpeech").value(hasItem(DEFAULT_PART_OF_SPEECH)))
            .andExpect(jsonPath("$.[*].imageUrl").value(hasItem(DEFAULT_IMAGE_URL)));
    }

    @Test
    @Transactional
    void getWord() throws Exception {
        // Initialize the database
        insertedWord = wordRepository.saveAndFlush(word);

        // Get the word
        restWordMockMvc
            .perform(get(ENTITY_API_URL_ID, word.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(word.getId().intValue()))
            .andExpect(jsonPath("$.text").value(DEFAULT_TEXT))
            .andExpect(jsonPath("$.meaning").value(DEFAULT_MEANING))
            .andExpect(jsonPath("$.pronunciation").value(DEFAULT_PRONUNCIATION))
            .andExpect(jsonPath("$.partOfSpeech").value(DEFAULT_PART_OF_SPEECH))
            .andExpect(jsonPath("$.imageUrl").value(DEFAULT_IMAGE_URL));
    }

    @Test
    @Transactional
    void getNonExistingWord() throws Exception {
        // Get the word
        restWordMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingWord() throws Exception {
        // Initialize the database
        insertedWord = wordRepository.saveAndFlush(word);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the word
        Word updatedWord = wordRepository.findById(word.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedWord are not directly saved in db
        em.detach(updatedWord);
        updatedWord
            .text(UPDATED_TEXT)
            .meaning(UPDATED_MEANING)
            .pronunciation(UPDATED_PRONUNCIATION)
            .partOfSpeech(UPDATED_PART_OF_SPEECH)
            .imageUrl(UPDATED_IMAGE_URL);
        WordDTO wordDTO = wordMapper.toDto(updatedWord);

        restWordMockMvc
            .perform(put(ENTITY_API_URL_ID, wordDTO.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(wordDTO)))
            .andExpect(status().isOk());

        // Validate the Word in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedWordToMatchAllProperties(updatedWord);
    }

    @Test
    @Transactional
    void putNonExistingWord() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        word.setId(longCount.incrementAndGet());

        // Create the Word
        WordDTO wordDTO = wordMapper.toDto(word);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restWordMockMvc
            .perform(put(ENTITY_API_URL_ID, wordDTO.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(wordDTO)))
            .andExpect(status().isBadRequest());

        // Validate the Word in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchWord() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        word.setId(longCount.incrementAndGet());

        // Create the Word
        WordDTO wordDTO = wordMapper.toDto(word);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restWordMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(wordDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Word in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamWord() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        word.setId(longCount.incrementAndGet());

        // Create the Word
        WordDTO wordDTO = wordMapper.toDto(word);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restWordMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(wordDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Word in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateWordWithPatch() throws Exception {
        // Initialize the database
        insertedWord = wordRepository.saveAndFlush(word);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the word using partial update
        Word partialUpdatedWord = new Word();
        partialUpdatedWord.setId(word.getId());

        partialUpdatedWord.text(UPDATED_TEXT).meaning(UPDATED_MEANING);

        restWordMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedWord.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedWord))
            )
            .andExpect(status().isOk());

        // Validate the Word in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertWordUpdatableFieldsEquals(createUpdateProxyForBean(partialUpdatedWord, word), getPersistedWord(word));
    }

    @Test
    @Transactional
    void fullUpdateWordWithPatch() throws Exception {
        // Initialize the database
        insertedWord = wordRepository.saveAndFlush(word);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the word using partial update
        Word partialUpdatedWord = new Word();
        partialUpdatedWord.setId(word.getId());

        partialUpdatedWord
            .text(UPDATED_TEXT)
            .meaning(UPDATED_MEANING)
            .pronunciation(UPDATED_PRONUNCIATION)
            .partOfSpeech(UPDATED_PART_OF_SPEECH)
            .imageUrl(UPDATED_IMAGE_URL);

        restWordMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedWord.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedWord))
            )
            .andExpect(status().isOk());

        // Validate the Word in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertWordUpdatableFieldsEquals(partialUpdatedWord, getPersistedWord(partialUpdatedWord));
    }

    @Test
    @Transactional
    void patchNonExistingWord() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        word.setId(longCount.incrementAndGet());

        // Create the Word
        WordDTO wordDTO = wordMapper.toDto(word);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restWordMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, wordDTO.getId()).contentType("application/merge-patch+json").content(om.writeValueAsBytes(wordDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Word in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchWord() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        word.setId(longCount.incrementAndGet());

        // Create the Word
        WordDTO wordDTO = wordMapper.toDto(word);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restWordMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(wordDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Word in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamWord() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        word.setId(longCount.incrementAndGet());

        // Create the Word
        WordDTO wordDTO = wordMapper.toDto(word);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restWordMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(wordDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Word in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteWord() throws Exception {
        // Initialize the database
        insertedWord = wordRepository.saveAndFlush(word);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the word
        restWordMockMvc
            .perform(delete(ENTITY_API_URL_ID, word.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return wordRepository.count();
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

    protected Word getPersistedWord(Word word) {
        return wordRepository.findById(word.getId()).orElseThrow();
    }

    protected void assertPersistedWordToMatchAllProperties(Word expectedWord) {
        assertWordAllPropertiesEquals(expectedWord, getPersistedWord(expectedWord));
    }

    protected void assertPersistedWordToMatchUpdatableProperties(Word expectedWord) {
        assertWordAllUpdatablePropertiesEquals(expectedWord, getPersistedWord(expectedWord));
    }
}
