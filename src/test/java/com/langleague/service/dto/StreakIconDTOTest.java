package com.langleague.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.langleague.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class StreakIconDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(StreakIconDTO.class);
        StreakIconDTO streakIconDTO1 = new StreakIconDTO();
        streakIconDTO1.setId(1L);
        StreakIconDTO streakIconDTO2 = new StreakIconDTO();
        assertThat(streakIconDTO1).isNotEqualTo(streakIconDTO2);
        streakIconDTO2.setId(streakIconDTO1.getId());
        assertThat(streakIconDTO1).isEqualTo(streakIconDTO2);
        streakIconDTO2.setId(2L);
        assertThat(streakIconDTO1).isNotEqualTo(streakIconDTO2);
        streakIconDTO1.setId(null);
        assertThat(streakIconDTO1).isNotEqualTo(streakIconDTO2);
    }
}
