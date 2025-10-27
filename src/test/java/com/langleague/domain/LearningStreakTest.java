package com.langleague.domain;

import static com.langleague.domain.AppUserTestSamples.*;
import static com.langleague.domain.LearningStreakTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.langleague.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class LearningStreakTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(LearningStreak.class);
        LearningStreak learningStreak1 = getLearningStreakSample1();
        LearningStreak learningStreak2 = new LearningStreak();
        assertThat(learningStreak1).isNotEqualTo(learningStreak2);

        learningStreak2.setId(learningStreak1.getId());
        assertThat(learningStreak1).isEqualTo(learningStreak2);

        learningStreak2 = getLearningStreakSample2();
        assertThat(learningStreak1).isNotEqualTo(learningStreak2);
    }

    @Test
    void appUserTest() {
        LearningStreak learningStreak = getLearningStreakRandomSampleGenerator();
        AppUser appUserBack = getAppUserRandomSampleGenerator();

        learningStreak.setAppUser(appUserBack);
        assertThat(learningStreak.getAppUser()).isEqualTo(appUserBack);

        learningStreak.appUser(null);
        assertThat(learningStreak.getAppUser()).isNull();
    }
}
