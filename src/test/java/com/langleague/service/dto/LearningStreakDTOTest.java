package com.langleague.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.langleague.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class LearningStreakDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(LearningStreakDTO.class);
        LearningStreakDTO learningStreakDTO1 = new LearningStreakDTO();
        learningStreakDTO1.setId(1L);
        LearningStreakDTO learningStreakDTO2 = new LearningStreakDTO();
        assertThat(learningStreakDTO1).isNotEqualTo(learningStreakDTO2);
        learningStreakDTO2.setId(learningStreakDTO1.getId());
        assertThat(learningStreakDTO1).isEqualTo(learningStreakDTO2);
        learningStreakDTO2.setId(2L);
        assertThat(learningStreakDTO1).isNotEqualTo(learningStreakDTO2);
        learningStreakDTO1.setId(null);
        assertThat(learningStreakDTO1).isNotEqualTo(learningStreakDTO2);
    }
}
