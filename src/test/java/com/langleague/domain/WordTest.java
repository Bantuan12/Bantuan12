package com.langleague.domain;

import static com.langleague.domain.LessonWordTestSamples.*;
import static com.langleague.domain.UserVocabularyTestSamples.*;
import static com.langleague.domain.WordExampleTestSamples.*;
import static com.langleague.domain.WordTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.langleague.web.rest.TestUtil;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class WordTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Word.class);
        Word word1 = getWordSample1();
        Word word2 = new Word();
        assertThat(word1).isNotEqualTo(word2);

        word2.setId(word1.getId());
        assertThat(word1).isEqualTo(word2);

        word2 = getWordSample2();
        assertThat(word1).isNotEqualTo(word2);
    }

    @Test
    void wordExampleTest() {
        Word word = getWordRandomSampleGenerator();
        WordExample wordExampleBack = getWordExampleRandomSampleGenerator();

        word.addWordExample(wordExampleBack);
        assertThat(word.getWordExamples()).containsOnly(wordExampleBack);
        assertThat(wordExampleBack.getWord()).isEqualTo(word);

        word.removeWordExample(wordExampleBack);
        assertThat(word.getWordExamples()).doesNotContain(wordExampleBack);
        assertThat(wordExampleBack.getWord()).isNull();

        word.wordExamples(new HashSet<>(Set.of(wordExampleBack)));
        assertThat(word.getWordExamples()).containsOnly(wordExampleBack);
        assertThat(wordExampleBack.getWord()).isEqualTo(word);

        word.setWordExamples(new HashSet<>());
        assertThat(word.getWordExamples()).doesNotContain(wordExampleBack);
        assertThat(wordExampleBack.getWord()).isNull();
    }

    @Test
    void userVocabularyTest() {
        Word word = getWordRandomSampleGenerator();
        UserVocabulary userVocabularyBack = getUserVocabularyRandomSampleGenerator();

        word.addUserVocabulary(userVocabularyBack);
        assertThat(word.getUserVocabularies()).containsOnly(userVocabularyBack);
        assertThat(userVocabularyBack.getWord()).isEqualTo(word);

        word.removeUserVocabulary(userVocabularyBack);
        assertThat(word.getUserVocabularies()).doesNotContain(userVocabularyBack);
        assertThat(userVocabularyBack.getWord()).isNull();

        word.userVocabularies(new HashSet<>(Set.of(userVocabularyBack)));
        assertThat(word.getUserVocabularies()).containsOnly(userVocabularyBack);
        assertThat(userVocabularyBack.getWord()).isEqualTo(word);

        word.setUserVocabularies(new HashSet<>());
        assertThat(word.getUserVocabularies()).doesNotContain(userVocabularyBack);
        assertThat(userVocabularyBack.getWord()).isNull();
    }

    @Test
    void lessonWordTest() {
        Word word = getWordRandomSampleGenerator();
        LessonWord lessonWordBack = getLessonWordRandomSampleGenerator();

        word.addLessonWord(lessonWordBack);
        assertThat(word.getLessonWords()).containsOnly(lessonWordBack);
        assertThat(lessonWordBack.getWord()).isEqualTo(word);

        word.removeLessonWord(lessonWordBack);
        assertThat(word.getLessonWords()).doesNotContain(lessonWordBack);
        assertThat(lessonWordBack.getWord()).isNull();

        word.lessonWords(new HashSet<>(Set.of(lessonWordBack)));
        assertThat(word.getLessonWords()).containsOnly(lessonWordBack);
        assertThat(lessonWordBack.getWord()).isEqualTo(word);

        word.setLessonWords(new HashSet<>());
        assertThat(word.getLessonWords()).doesNotContain(lessonWordBack);
        assertThat(lessonWordBack.getWord()).isNull();
    }
}
