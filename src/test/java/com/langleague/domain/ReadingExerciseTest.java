package com.langleague.domain;

import static com.langleague.domain.LessonSkillTestSamples.*;
import static com.langleague.domain.ReadingExerciseTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.langleague.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class ReadingExerciseTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(ReadingExercise.class);
        ReadingExercise readingExercise1 = getReadingExerciseSample1();
        ReadingExercise readingExercise2 = new ReadingExercise();
        assertThat(readingExercise1).isNotEqualTo(readingExercise2);

        readingExercise2.setId(readingExercise1.getId());
        assertThat(readingExercise1).isEqualTo(readingExercise2);

        readingExercise2 = getReadingExerciseSample2();
        assertThat(readingExercise1).isNotEqualTo(readingExercise2);
    }

    @Test
    void lessonSkillTest() {
        ReadingExercise readingExercise = getReadingExerciseRandomSampleGenerator();
        LessonSkill lessonSkillBack = getLessonSkillRandomSampleGenerator();

        readingExercise.setLessonSkill(lessonSkillBack);
        assertThat(readingExercise.getLessonSkill()).isEqualTo(lessonSkillBack);

        readingExercise.lessonSkill(null);
        assertThat(readingExercise.getLessonSkill()).isNull();
    }
}
