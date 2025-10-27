package com.langleague.domain;

import static com.langleague.domain.AppUserTestSamples.*;
import static com.langleague.domain.LessonTestSamples.*;
import static com.langleague.domain.UserProgressTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.langleague.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class UserProgressTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(UserProgress.class);
        UserProgress userProgress1 = getUserProgressSample1();
        UserProgress userProgress2 = new UserProgress();
        assertThat(userProgress1).isNotEqualTo(userProgress2);

        userProgress2.setId(userProgress1.getId());
        assertThat(userProgress1).isEqualTo(userProgress2);

        userProgress2 = getUserProgressSample2();
        assertThat(userProgress1).isNotEqualTo(userProgress2);
    }

    @Test
    void appUserTest() {
        UserProgress userProgress = getUserProgressRandomSampleGenerator();
        AppUser appUserBack = getAppUserRandomSampleGenerator();

        userProgress.setAppUser(appUserBack);
        assertThat(userProgress.getAppUser()).isEqualTo(appUserBack);

        userProgress.appUser(null);
        assertThat(userProgress.getAppUser()).isNull();
    }

    @Test
    void lessonTest() {
        UserProgress userProgress = getUserProgressRandomSampleGenerator();
        Lesson lessonBack = getLessonRandomSampleGenerator();

        userProgress.setLesson(lessonBack);
        assertThat(userProgress.getLesson()).isEqualTo(lessonBack);

        userProgress.lesson(null);
        assertThat(userProgress.getLesson()).isNull();
    }
}
