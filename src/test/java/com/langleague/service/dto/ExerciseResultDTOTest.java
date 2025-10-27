package com.langleague.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.langleague.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class ExerciseResultDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(ExerciseResultDTO.class);
        ExerciseResultDTO exerciseResultDTO1 = new ExerciseResultDTO();
        exerciseResultDTO1.setId(1L);
        ExerciseResultDTO exerciseResultDTO2 = new ExerciseResultDTO();
        assertThat(exerciseResultDTO1).isNotEqualTo(exerciseResultDTO2);
        exerciseResultDTO2.setId(exerciseResultDTO1.getId());
        assertThat(exerciseResultDTO1).isEqualTo(exerciseResultDTO2);
        exerciseResultDTO2.setId(2L);
        assertThat(exerciseResultDTO1).isNotEqualTo(exerciseResultDTO2);
        exerciseResultDTO1.setId(null);
        assertThat(exerciseResultDTO1).isNotEqualTo(exerciseResultDTO2);
    }
}
