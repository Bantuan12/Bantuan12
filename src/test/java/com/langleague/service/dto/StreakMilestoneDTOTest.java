package com.langleague.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.langleague.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class StreakMilestoneDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(StreakMilestoneDTO.class);
        StreakMilestoneDTO streakMilestoneDTO1 = new StreakMilestoneDTO();
        streakMilestoneDTO1.setId(1L);
        StreakMilestoneDTO streakMilestoneDTO2 = new StreakMilestoneDTO();
        assertThat(streakMilestoneDTO1).isNotEqualTo(streakMilestoneDTO2);
        streakMilestoneDTO2.setId(streakMilestoneDTO1.getId());
        assertThat(streakMilestoneDTO1).isEqualTo(streakMilestoneDTO2);
        streakMilestoneDTO2.setId(2L);
        assertThat(streakMilestoneDTO1).isNotEqualTo(streakMilestoneDTO2);
        streakMilestoneDTO1.setId(null);
        assertThat(streakMilestoneDTO1).isNotEqualTo(streakMilestoneDTO2);
    }
}
