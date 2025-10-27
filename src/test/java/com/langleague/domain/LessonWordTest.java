package com.langleague.domain;

import static com.langleague.domain.LessonTestSamples.*;
import static com.langleague.domain.LessonWordTestSamples.*;
import static com.langleague.domain.WordTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.langleague.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class LessonWordTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(LessonWord.class);
        LessonWord lessonWord1 = getLessonWordSample1();
        LessonWord lessonWord2 = new LessonWord();
        assertThat(lessonWord1).isNotEqualTo(lessonWord2);

        lessonWord2.setId(lessonWord1.getId());
        assertThat(lessonWord1).isEqualTo(lessonWord2);

        lessonWord2 = getLessonWordSample2();
        assertThat(lessonWord1).isNotEqualTo(lessonWord2);
    }

    @Test
    void lessonTest() {
        LessonWord lessonWord = getLessonWordRandomSampleGenerator();
        Lesson lessonBack = getLessonRandomSampleGenerator();

        lessonWord.setLesson(lessonBack);
        assertThat(lessonWord.getLesson()).isEqualTo(lessonBack);

        lessonWord.lesson(null);
        assertThat(lessonWord.getLesson()).isNull();
    }

    @Test
    void wordTest() {
        LessonWord lessonWord = getLessonWordRandomSampleGenerator();
        Word wordBack = getWordRandomSampleGenerator();

        lessonWord.setWord(wordBack);
        assertThat(lessonWord.getWord()).isEqualTo(wordBack);

        lessonWord.word(null);
        assertThat(lessonWord.getWord()).isNull();
    }
}
