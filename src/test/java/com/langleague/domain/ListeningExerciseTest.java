package com.langleague.domain;

import static com.langleague.domain.LessonSkillTestSamples.*;
import static com.langleague.domain.ListeningExerciseTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.langleague.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class ListeningExerciseTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(ListeningExercise.class);
        ListeningExercise listeningExercise1 = getListeningExerciseSample1();
        ListeningExercise listeningExercise2 = new ListeningExercise();
        assertThat(listeningExercise1).isNotEqualTo(listeningExercise2);

        listeningExercise2.setId(listeningExercise1.getId());
        assertThat(listeningExercise1).isEqualTo(listeningExercise2);

        listeningExercise2 = getListeningExerciseSample2();
        assertThat(listeningExercise1).isNotEqualTo(listeningExercise2);
    }

    @Test
    void lessonSkillTest() {
        ListeningExercise listeningExercise = getListeningExerciseRandomSampleGenerator();
        LessonSkill lessonSkillBack = getLessonSkillRandomSampleGenerator();

        listeningExercise.setLessonSkill(lessonSkillBack);
        assertThat(listeningExercise.getLessonSkill()).isEqualTo(lessonSkillBack);

        listeningExercise.lessonSkill(null);
        assertThat(listeningExercise.getLessonSkill()).isNull();
    }
}
