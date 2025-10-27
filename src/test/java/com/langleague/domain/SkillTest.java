package com.langleague.domain;

import static com.langleague.domain.ExerciseResultTestSamples.*;
import static com.langleague.domain.LessonSkillTestSamples.*;
import static com.langleague.domain.SkillTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.langleague.web.rest.TestUtil;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class SkillTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Skill.class);
        Skill skill1 = getSkillSample1();
        Skill skill2 = new Skill();
        assertThat(skill1).isNotEqualTo(skill2);

        skill2.setId(skill1.getId());
        assertThat(skill1).isEqualTo(skill2);

        skill2 = getSkillSample2();
        assertThat(skill1).isNotEqualTo(skill2);
    }

    @Test
    void lessonSkillTest() {
        Skill skill = getSkillRandomSampleGenerator();
        LessonSkill lessonSkillBack = getLessonSkillRandomSampleGenerator();

        skill.addLessonSkill(lessonSkillBack);
        assertThat(skill.getLessonSkills()).containsOnly(lessonSkillBack);
        assertThat(lessonSkillBack.getSkill()).isEqualTo(skill);

        skill.removeLessonSkill(lessonSkillBack);
        assertThat(skill.getLessonSkills()).doesNotContain(lessonSkillBack);
        assertThat(lessonSkillBack.getSkill()).isNull();

        skill.lessonSkills(new HashSet<>(Set.of(lessonSkillBack)));
        assertThat(skill.getLessonSkills()).containsOnly(lessonSkillBack);
        assertThat(lessonSkillBack.getSkill()).isEqualTo(skill);

        skill.setLessonSkills(new HashSet<>());
        assertThat(skill.getLessonSkills()).doesNotContain(lessonSkillBack);
        assertThat(lessonSkillBack.getSkill()).isNull();
    }

    @Test
    void exerciseResultTest() {
        Skill skill = getSkillRandomSampleGenerator();
        ExerciseResult exerciseResultBack = getExerciseResultRandomSampleGenerator();

        skill.addExerciseResult(exerciseResultBack);
        assertThat(skill.getExerciseResults()).containsOnly(exerciseResultBack);
        assertThat(exerciseResultBack.getSkill()).isEqualTo(skill);

        skill.removeExerciseResult(exerciseResultBack);
        assertThat(skill.getExerciseResults()).doesNotContain(exerciseResultBack);
        assertThat(exerciseResultBack.getSkill()).isNull();

        skill.exerciseResults(new HashSet<>(Set.of(exerciseResultBack)));
        assertThat(skill.getExerciseResults()).containsOnly(exerciseResultBack);
        assertThat(exerciseResultBack.getSkill()).isEqualTo(skill);

        skill.setExerciseResults(new HashSet<>());
        assertThat(skill.getExerciseResults()).doesNotContain(exerciseResultBack);
        assertThat(exerciseResultBack.getSkill()).isNull();
    }
}
