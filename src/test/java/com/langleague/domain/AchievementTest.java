package com.langleague.domain;

import static com.langleague.domain.AchievementTestSamples.*;
import static com.langleague.domain.UserAchievementTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.langleague.web.rest.TestUtil;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class AchievementTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Achievement.class);
        Achievement achievement1 = getAchievementSample1();
        Achievement achievement2 = new Achievement();
        assertThat(achievement1).isNotEqualTo(achievement2);

        achievement2.setId(achievement1.getId());
        assertThat(achievement1).isEqualTo(achievement2);

        achievement2 = getAchievementSample2();
        assertThat(achievement1).isNotEqualTo(achievement2);
    }

    @Test
    void userAchievementTest() {
        Achievement achievement = getAchievementRandomSampleGenerator();
        UserAchievement userAchievementBack = getUserAchievementRandomSampleGenerator();

        achievement.addUserAchievement(userAchievementBack);
        assertThat(achievement.getUserAchievements()).containsOnly(userAchievementBack);
        assertThat(userAchievementBack.getAchievement()).isEqualTo(achievement);

        achievement.removeUserAchievement(userAchievementBack);
        assertThat(achievement.getUserAchievements()).doesNotContain(userAchievementBack);
        assertThat(userAchievementBack.getAchievement()).isNull();

        achievement.userAchievements(new HashSet<>(Set.of(userAchievementBack)));
        assertThat(achievement.getUserAchievements()).containsOnly(userAchievementBack);
        assertThat(userAchievementBack.getAchievement()).isEqualTo(achievement);

        achievement.setUserAchievements(new HashSet<>());
        assertThat(achievement.getUserAchievements()).doesNotContain(userAchievementBack);
        assertThat(userAchievementBack.getAchievement()).isNull();
    }
}
