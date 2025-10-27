package com.langleague.domain;

import static com.langleague.domain.AchievementTestSamples.*;
import static com.langleague.domain.AppUserTestSamples.*;
import static com.langleague.domain.UserAchievementTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.langleague.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class UserAchievementTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(UserAchievement.class);
        UserAchievement userAchievement1 = getUserAchievementSample1();
        UserAchievement userAchievement2 = new UserAchievement();
        assertThat(userAchievement1).isNotEqualTo(userAchievement2);

        userAchievement2.setId(userAchievement1.getId());
        assertThat(userAchievement1).isEqualTo(userAchievement2);

        userAchievement2 = getUserAchievementSample2();
        assertThat(userAchievement1).isNotEqualTo(userAchievement2);
    }

    @Test
    void appUserTest() {
        UserAchievement userAchievement = getUserAchievementRandomSampleGenerator();
        AppUser appUserBack = getAppUserRandomSampleGenerator();

        userAchievement.setAppUser(appUserBack);
        assertThat(userAchievement.getAppUser()).isEqualTo(appUserBack);

        userAchievement.appUser(null);
        assertThat(userAchievement.getAppUser()).isNull();
    }

    @Test
    void achievementTest() {
        UserAchievement userAchievement = getUserAchievementRandomSampleGenerator();
        Achievement achievementBack = getAchievementRandomSampleGenerator();

        userAchievement.setAchievement(achievementBack);
        assertThat(userAchievement.getAchievement()).isEqualTo(achievementBack);

        userAchievement.achievement(null);
        assertThat(userAchievement.getAchievement()).isNull();
    }
}
