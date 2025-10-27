package com.langleague.domain;

import static com.langleague.domain.AppUserTestSamples.*;
import static com.langleague.domain.LessonTestSamples.*;
import static com.langleague.domain.UserVocabularyTestSamples.*;
import static com.langleague.domain.WordTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.langleague.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class UserVocabularyTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(UserVocabulary.class);
        UserVocabulary userVocabulary1 = getUserVocabularySample1();
        UserVocabulary userVocabulary2 = new UserVocabulary();
        assertThat(userVocabulary1).isNotEqualTo(userVocabulary2);

        userVocabulary2.setId(userVocabulary1.getId());
        assertThat(userVocabulary1).isEqualTo(userVocabulary2);

        userVocabulary2 = getUserVocabularySample2();
        assertThat(userVocabulary1).isNotEqualTo(userVocabulary2);
    }

    @Test
    void appUserTest() {
        UserVocabulary userVocabulary = getUserVocabularyRandomSampleGenerator();
        AppUser appUserBack = getAppUserRandomSampleGenerator();

        userVocabulary.setAppUser(appUserBack);
        assertThat(userVocabulary.getAppUser()).isEqualTo(appUserBack);

        userVocabulary.appUser(null);
        assertThat(userVocabulary.getAppUser()).isNull();
    }

    @Test
    void lessonTest() {
        UserVocabulary userVocabulary = getUserVocabularyRandomSampleGenerator();
        Lesson lessonBack = getLessonRandomSampleGenerator();

        userVocabulary.setLesson(lessonBack);
        assertThat(userVocabulary.getLesson()).isEqualTo(lessonBack);

        userVocabulary.lesson(null);
        assertThat(userVocabulary.getLesson()).isNull();
    }

    @Test
    void wordTest() {
        UserVocabulary userVocabulary = getUserVocabularyRandomSampleGenerator();
        Word wordBack = getWordRandomSampleGenerator();

        userVocabulary.setWord(wordBack);
        assertThat(userVocabulary.getWord()).isEqualTo(wordBack);

        userVocabulary.word(null);
        assertThat(userVocabulary.getWord()).isNull();
    }
}
