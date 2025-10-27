package com.langleague.domain;

import static com.langleague.domain.LessonSkillTestSamples.*;
import static com.langleague.domain.WritingExerciseTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.langleague.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class WritingExerciseTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(WritingExercise.class);
        WritingExercise writingExercise1 = getWritingExerciseSample1();
        WritingExercise writingExercise2 = new WritingExercise();
        assertThat(writingExercise1).isNotEqualTo(writingExercise2);

        writingExercise2.setId(writingExercise1.getId());
        assertThat(writingExercise1).isEqualTo(writingExercise2);

        writingExercise2 = getWritingExerciseSample2();
        assertThat(writingExercise1).isNotEqualTo(writingExercise2);
    }

    @Test
    void lessonSkillTest() {
        WritingExercise writingExercise = getWritingExerciseRandomSampleGenerator();
        LessonSkill lessonSkillBack = getLessonSkillRandomSampleGenerator();

        writingExercise.setLessonSkill(lessonSkillBack);
        assertThat(writingExercise.getLessonSkill()).isEqualTo(lessonSkillBack);

        writingExercise.lessonSkill(null);
        assertThat(writingExercise.getLessonSkill()).isNull();
    }
}
