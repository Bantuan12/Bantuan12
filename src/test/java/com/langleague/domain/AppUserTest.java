package com.langleague.domain;

import static com.langleague.domain.AppUserTestSamples.*;
import static com.langleague.domain.CommentTestSamples.*;
import static com.langleague.domain.ExerciseResultTestSamples.*;
import static com.langleague.domain.LearningStreakTestSamples.*;
import static com.langleague.domain.StudySessionTestSamples.*;
import static com.langleague.domain.UserAchievementTestSamples.*;
import static com.langleague.domain.UserProgressTestSamples.*;
import static com.langleague.domain.UserVocabularyTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.langleague.web.rest.TestUtil;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class AppUserTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(AppUser.class);
        AppUser appUser1 = getAppUserSample1();
        AppUser appUser2 = new AppUser();
        assertThat(appUser1).isNotEqualTo(appUser2);

        appUser2.setId(appUser1.getId());
        assertThat(appUser1).isEqualTo(appUser2);

        appUser2 = getAppUserSample2();
        assertThat(appUser1).isNotEqualTo(appUser2);
    }

    @Test
    void commentTest() {
        AppUser appUser = getAppUserRandomSampleGenerator();
        Comment commentBack = getCommentRandomSampleGenerator();

        appUser.addComment(commentBack);
        assertThat(appUser.getComments()).containsOnly(commentBack);
        assertThat(commentBack.getAppUser()).isEqualTo(appUser);

        appUser.removeComment(commentBack);
        assertThat(appUser.getComments()).doesNotContain(commentBack);
        assertThat(commentBack.getAppUser()).isNull();

        appUser.comments(new HashSet<>(Set.of(commentBack)));
        assertThat(appUser.getComments()).containsOnly(commentBack);
        assertThat(commentBack.getAppUser()).isEqualTo(appUser);

        appUser.setComments(new HashSet<>());
        assertThat(appUser.getComments()).doesNotContain(commentBack);
        assertThat(commentBack.getAppUser()).isNull();
    }

    @Test
    void exerciseResultTest() {
        AppUser appUser = getAppUserRandomSampleGenerator();
        ExerciseResult exerciseResultBack = getExerciseResultRandomSampleGenerator();

        appUser.addExerciseResult(exerciseResultBack);
        assertThat(appUser.getExerciseResults()).containsOnly(exerciseResultBack);
        assertThat(exerciseResultBack.getAppUser()).isEqualTo(appUser);

        appUser.removeExerciseResult(exerciseResultBack);
        assertThat(appUser.getExerciseResults()).doesNotContain(exerciseResultBack);
        assertThat(exerciseResultBack.getAppUser()).isNull();

        appUser.exerciseResults(new HashSet<>(Set.of(exerciseResultBack)));
        assertThat(appUser.getExerciseResults()).containsOnly(exerciseResultBack);
        assertThat(exerciseResultBack.getAppUser()).isEqualTo(appUser);

        appUser.setExerciseResults(new HashSet<>());
        assertThat(appUser.getExerciseResults()).doesNotContain(exerciseResultBack);
        assertThat(exerciseResultBack.getAppUser()).isNull();
    }

    @Test
    void userProgressTest() {
        AppUser appUser = getAppUserRandomSampleGenerator();
        UserProgress userProgressBack = getUserProgressRandomSampleGenerator();

        appUser.addUserProgress(userProgressBack);
        assertThat(appUser.getUserProgresses()).containsOnly(userProgressBack);
        assertThat(userProgressBack.getAppUser()).isEqualTo(appUser);

        appUser.removeUserProgress(userProgressBack);
        assertThat(appUser.getUserProgresses()).doesNotContain(userProgressBack);
        assertThat(userProgressBack.getAppUser()).isNull();

        appUser.userProgresses(new HashSet<>(Set.of(userProgressBack)));
        assertThat(appUser.getUserProgresses()).containsOnly(userProgressBack);
        assertThat(userProgressBack.getAppUser()).isEqualTo(appUser);

        appUser.setUserProgresses(new HashSet<>());
        assertThat(appUser.getUserProgresses()).doesNotContain(userProgressBack);
        assertThat(userProgressBack.getAppUser()).isNull();
    }

    @Test
    void userVocabularyTest() {
        AppUser appUser = getAppUserRandomSampleGenerator();
        UserVocabulary userVocabularyBack = getUserVocabularyRandomSampleGenerator();

        appUser.addUserVocabulary(userVocabularyBack);
        assertThat(appUser.getUserVocabularies()).containsOnly(userVocabularyBack);
        assertThat(userVocabularyBack.getAppUser()).isEqualTo(appUser);

        appUser.removeUserVocabulary(userVocabularyBack);
        assertThat(appUser.getUserVocabularies()).doesNotContain(userVocabularyBack);
        assertThat(userVocabularyBack.getAppUser()).isNull();

        appUser.userVocabularies(new HashSet<>(Set.of(userVocabularyBack)));
        assertThat(appUser.getUserVocabularies()).containsOnly(userVocabularyBack);
        assertThat(userVocabularyBack.getAppUser()).isEqualTo(appUser);

        appUser.setUserVocabularies(new HashSet<>());
        assertThat(appUser.getUserVocabularies()).doesNotContain(userVocabularyBack);
        assertThat(userVocabularyBack.getAppUser()).isNull();
    }

    @Test
    void userAchievementTest() {
        AppUser appUser = getAppUserRandomSampleGenerator();
        UserAchievement userAchievementBack = getUserAchievementRandomSampleGenerator();

        appUser.addUserAchievement(userAchievementBack);
        assertThat(appUser.getUserAchievements()).containsOnly(userAchievementBack);
        assertThat(userAchievementBack.getAppUser()).isEqualTo(appUser);

        appUser.removeUserAchievement(userAchievementBack);
        assertThat(appUser.getUserAchievements()).doesNotContain(userAchievementBack);
        assertThat(userAchievementBack.getAppUser()).isNull();

        appUser.userAchievements(new HashSet<>(Set.of(userAchievementBack)));
        assertThat(appUser.getUserAchievements()).containsOnly(userAchievementBack);
        assertThat(userAchievementBack.getAppUser()).isEqualTo(appUser);

        appUser.setUserAchievements(new HashSet<>());
        assertThat(appUser.getUserAchievements()).doesNotContain(userAchievementBack);
        assertThat(userAchievementBack.getAppUser()).isNull();
    }

    @Test
    void learningStreakTest() {
        AppUser appUser = getAppUserRandomSampleGenerator();
        LearningStreak learningStreakBack = getLearningStreakRandomSampleGenerator();

        appUser.addLearningStreak(learningStreakBack);
        assertThat(appUser.getLearningStreaks()).containsOnly(learningStreakBack);
        assertThat(learningStreakBack.getAppUser()).isEqualTo(appUser);

        appUser.removeLearningStreak(learningStreakBack);
        assertThat(appUser.getLearningStreaks()).doesNotContain(learningStreakBack);
        assertThat(learningStreakBack.getAppUser()).isNull();

        appUser.learningStreaks(new HashSet<>(Set.of(learningStreakBack)));
        assertThat(appUser.getLearningStreaks()).containsOnly(learningStreakBack);
        assertThat(learningStreakBack.getAppUser()).isEqualTo(appUser);

        appUser.setLearningStreaks(new HashSet<>());
        assertThat(appUser.getLearningStreaks()).doesNotContain(learningStreakBack);
        assertThat(learningStreakBack.getAppUser()).isNull();
    }

    @Test
    void studySessionTest() {
        AppUser appUser = getAppUserRandomSampleGenerator();
        StudySession studySessionBack = getStudySessionRandomSampleGenerator();

        appUser.addStudySession(studySessionBack);
        assertThat(appUser.getStudySessions()).containsOnly(studySessionBack);
        assertThat(studySessionBack.getAppUser()).isEqualTo(appUser);

        appUser.removeStudySession(studySessionBack);
        assertThat(appUser.getStudySessions()).doesNotContain(studySessionBack);
        assertThat(studySessionBack.getAppUser()).isNull();

        appUser.studySessions(new HashSet<>(Set.of(studySessionBack)));
        assertThat(appUser.getStudySessions()).containsOnly(studySessionBack);
        assertThat(studySessionBack.getAppUser()).isEqualTo(appUser);

        appUser.setStudySessions(new HashSet<>());
        assertThat(appUser.getStudySessions()).doesNotContain(studySessionBack);
        assertThat(studySessionBack.getAppUser()).isNull();
    }
}
