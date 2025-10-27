package com.langleague.domain;

import static com.langleague.domain.AppUserTestSamples.*;
import static com.langleague.domain.StreakMilestoneTestSamples.*;
import static com.langleague.domain.StudySessionTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.langleague.web.rest.TestUtil;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class StudySessionTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(StudySession.class);
        StudySession studySession1 = getStudySessionSample1();
        StudySession studySession2 = new StudySession();
        assertThat(studySession1).isNotEqualTo(studySession2);

        studySession2.setId(studySession1.getId());
        assertThat(studySession1).isEqualTo(studySession2);

        studySession2 = getStudySessionSample2();
        assertThat(studySession1).isNotEqualTo(studySession2);
    }

    @Test
    void streakMilestoneTest() {
        StudySession studySession = getStudySessionRandomSampleGenerator();
        StreakMilestone streakMilestoneBack = getStreakMilestoneRandomSampleGenerator();

        studySession.addStreakMilestone(streakMilestoneBack);
        assertThat(studySession.getStreakMilestones()).containsOnly(streakMilestoneBack);
        assertThat(streakMilestoneBack.getStudySession()).isEqualTo(studySession);

        studySession.removeStreakMilestone(streakMilestoneBack);
        assertThat(studySession.getStreakMilestones()).doesNotContain(streakMilestoneBack);
        assertThat(streakMilestoneBack.getStudySession()).isNull();

        studySession.streakMilestones(new HashSet<>(Set.of(streakMilestoneBack)));
        assertThat(studySession.getStreakMilestones()).containsOnly(streakMilestoneBack);
        assertThat(streakMilestoneBack.getStudySession()).isEqualTo(studySession);

        studySession.setStreakMilestones(new HashSet<>());
        assertThat(studySession.getStreakMilestones()).doesNotContain(streakMilestoneBack);
        assertThat(streakMilestoneBack.getStudySession()).isNull();
    }

    @Test
    void appUserTest() {
        StudySession studySession = getStudySessionRandomSampleGenerator();
        AppUser appUserBack = getAppUserRandomSampleGenerator();

        studySession.setAppUser(appUserBack);
        assertThat(studySession.getAppUser()).isEqualTo(appUserBack);

        studySession.appUser(null);
        assertThat(studySession.getAppUser()).isNull();
    }
}
