package com.langleague.domain;

import static com.langleague.domain.StreakIconTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.langleague.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class StreakIconTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(StreakIcon.class);
        StreakIcon streakIcon1 = getStreakIconSample1();
        StreakIcon streakIcon2 = new StreakIcon();
        assertThat(streakIcon1).isNotEqualTo(streakIcon2);

        streakIcon2.setId(streakIcon1.getId());
        assertThat(streakIcon1).isEqualTo(streakIcon2);

        streakIcon2 = getStreakIconSample2();
        assertThat(streakIcon1).isNotEqualTo(streakIcon2);
    }
}
