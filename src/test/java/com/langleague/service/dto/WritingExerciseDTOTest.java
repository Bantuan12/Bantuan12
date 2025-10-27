package com.langleague.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.langleague.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class WritingExerciseDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(WritingExerciseDTO.class);
        WritingExerciseDTO writingExerciseDTO1 = new WritingExerciseDTO();
        writingExerciseDTO1.setId(1L);
        WritingExerciseDTO writingExerciseDTO2 = new WritingExerciseDTO();
        assertThat(writingExerciseDTO1).isNotEqualTo(writingExerciseDTO2);
        writingExerciseDTO2.setId(writingExerciseDTO1.getId());
        assertThat(writingExerciseDTO1).isEqualTo(writingExerciseDTO2);
        writingExerciseDTO2.setId(2L);
        assertThat(writingExerciseDTO1).isNotEqualTo(writingExerciseDTO2);
        writingExerciseDTO1.setId(null);
        assertThat(writingExerciseDTO1).isNotEqualTo(writingExerciseDTO2);
    }
}
