package com.langleague.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.langleague.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class ReadingExerciseDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(ReadingExerciseDTO.class);
        ReadingExerciseDTO readingExerciseDTO1 = new ReadingExerciseDTO();
        readingExerciseDTO1.setId(1L);
        ReadingExerciseDTO readingExerciseDTO2 = new ReadingExerciseDTO();
        assertThat(readingExerciseDTO1).isNotEqualTo(readingExerciseDTO2);
        readingExerciseDTO2.setId(readingExerciseDTO1.getId());
        assertThat(readingExerciseDTO1).isEqualTo(readingExerciseDTO2);
        readingExerciseDTO2.setId(2L);
        assertThat(readingExerciseDTO1).isNotEqualTo(readingExerciseDTO2);
        readingExerciseDTO1.setId(null);
        assertThat(readingExerciseDTO1).isNotEqualTo(readingExerciseDTO2);
    }
}
