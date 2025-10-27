package com.langleague.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.langleague.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class ListeningExerciseDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(ListeningExerciseDTO.class);
        ListeningExerciseDTO listeningExerciseDTO1 = new ListeningExerciseDTO();
        listeningExerciseDTO1.setId(1L);
        ListeningExerciseDTO listeningExerciseDTO2 = new ListeningExerciseDTO();
        assertThat(listeningExerciseDTO1).isNotEqualTo(listeningExerciseDTO2);
        listeningExerciseDTO2.setId(listeningExerciseDTO1.getId());
        assertThat(listeningExerciseDTO1).isEqualTo(listeningExerciseDTO2);
        listeningExerciseDTO2.setId(2L);
        assertThat(listeningExerciseDTO1).isNotEqualTo(listeningExerciseDTO2);
        listeningExerciseDTO1.setId(null);
        assertThat(listeningExerciseDTO1).isNotEqualTo(listeningExerciseDTO2);
    }
}
