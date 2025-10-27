package com.langleague.domain;

import static com.langleague.domain.StreakMilestoneTestSamples.*;
import static com.langleague.domain.StudySessionTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.langleague.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class StreakMilestoneTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(StreakMilestone.class);
        StreakMilestone streakMilestone1 = getStreakMilestoneSample1();
        StreakMilestone streakMilestone2 = new StreakMilestone();
        assertThat(streakMilestone1).isNotEqualTo(streakMilestone2);

        streakMilestone2.setId(streakMilestone1.getId());
        assertThat(streakMilestone1).isEqualTo(streakMilestone2);

        streakMilestone2 = getStreakMilestoneSample2();
        assertThat(streakMilestone1).isNotEqualTo(streakMilestone2);
    }

    @Test
    void studySessionTest() {
        StreakMilestone streakMilestone = getStreakMilestoneRandomSampleGenerator();
        StudySession studySessionBack = getStudySessionRandomSampleGenerator();

        streakMilestone.setStudySession(studySessionBack);
        assertThat(streakMilestone.getStudySession()).isEqualTo(studySessionBack);

        streakMilestone.studySession(null);
        assertThat(streakMilestone.getStudySession()).isNull();
    }
}
