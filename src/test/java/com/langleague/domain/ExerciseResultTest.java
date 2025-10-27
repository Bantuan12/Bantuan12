package com.langleague.domain;

import static com.langleague.domain.AppUserTestSamples.*;
import static com.langleague.domain.ExerciseResultTestSamples.*;
import static com.langleague.domain.SkillTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.langleague.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class ExerciseResultTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(ExerciseResult.class);
        ExerciseResult exerciseResult1 = getExerciseResultSample1();
        ExerciseResult exerciseResult2 = new ExerciseResult();
        assertThat(exerciseResult1).isNotEqualTo(exerciseResult2);

        exerciseResult2.setId(exerciseResult1.getId());
        assertThat(exerciseResult1).isEqualTo(exerciseResult2);

        exerciseResult2 = getExerciseResultSample2();
        assertThat(exerciseResult1).isNotEqualTo(exerciseResult2);
    }

    @Test
    void appUserTest() {
        ExerciseResult exerciseResult = getExerciseResultRandomSampleGenerator();
        AppUser appUserBack = getAppUserRandomSampleGenerator();

        exerciseResult.setAppUser(appUserBack);
        assertThat(exerciseResult.getAppUser()).isEqualTo(appUserBack);

        exerciseResult.appUser(null);
        assertThat(exerciseResult.getAppUser()).isNull();
    }

    @Test
    void skillTest() {
        ExerciseResult exerciseResult = getExerciseResultRandomSampleGenerator();
        Skill skillBack = getSkillRandomSampleGenerator();

        exerciseResult.setSkill(skillBack);
        assertThat(exerciseResult.getSkill()).isEqualTo(skillBack);

        exerciseResult.skill(null);
        assertThat(exerciseResult.getSkill()).isNull();
    }
}
