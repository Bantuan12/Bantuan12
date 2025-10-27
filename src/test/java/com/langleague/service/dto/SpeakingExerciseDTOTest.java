package com.langleague.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.langleague.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class SpeakingExerciseDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(SpeakingExerciseDTO.class);
        SpeakingExerciseDTO speakingExerciseDTO1 = new SpeakingExerciseDTO();
        speakingExerciseDTO1.setId(1L);
        SpeakingExerciseDTO speakingExerciseDTO2 = new SpeakingExerciseDTO();
        assertThat(speakingExerciseDTO1).isNotEqualTo(speakingExerciseDTO2);
        speakingExerciseDTO2.setId(speakingExerciseDTO1.getId());
        assertThat(speakingExerciseDTO1).isEqualTo(speakingExerciseDTO2);
        speakingExerciseDTO2.setId(2L);
        assertThat(speakingExerciseDTO1).isNotEqualTo(speakingExerciseDTO2);
        speakingExerciseDTO1.setId(null);
        assertThat(speakingExerciseDTO1).isNotEqualTo(speakingExerciseDTO2);
    }
}
