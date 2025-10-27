package com.langleague.domain;

import static com.langleague.domain.LessonSkillTestSamples.*;
import static com.langleague.domain.SpeakingExerciseTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.langleague.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class SpeakingExerciseTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(SpeakingExercise.class);
        SpeakingExercise speakingExercise1 = getSpeakingExerciseSample1();
        SpeakingExercise speakingExercise2 = new SpeakingExercise();
        assertThat(speakingExercise1).isNotEqualTo(speakingExercise2);

        speakingExercise2.setId(speakingExercise1.getId());
        assertThat(speakingExercise1).isEqualTo(speakingExercise2);

        speakingExercise2 = getSpeakingExerciseSample2();
        assertThat(speakingExercise1).isNotEqualTo(speakingExercise2);
    }

    @Test
    void lessonSkillTest() {
        SpeakingExercise speakingExercise = getSpeakingExerciseRandomSampleGenerator();
        LessonSkill lessonSkillBack = getLessonSkillRandomSampleGenerator();

        speakingExercise.setLessonSkill(lessonSkillBack);
        assertThat(speakingExercise.getLessonSkill()).isEqualTo(lessonSkillBack);

        speakingExercise.lessonSkill(null);
        assertThat(speakingExercise.getLessonSkill()).isNull();
    }
}
