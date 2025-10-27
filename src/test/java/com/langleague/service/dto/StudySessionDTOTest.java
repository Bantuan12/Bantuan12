package com.langleague.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.langleague.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class StudySessionDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(StudySessionDTO.class);
        StudySessionDTO studySessionDTO1 = new StudySessionDTO();
        studySessionDTO1.setId(1L);
        StudySessionDTO studySessionDTO2 = new StudySessionDTO();
        assertThat(studySessionDTO1).isNotEqualTo(studySessionDTO2);
        studySessionDTO2.setId(studySessionDTO1.getId());
        assertThat(studySessionDTO1).isEqualTo(studySessionDTO2);
        studySessionDTO2.setId(2L);
        assertThat(studySessionDTO1).isNotEqualTo(studySessionDTO2);
        studySessionDTO1.setId(null);
        assertThat(studySessionDTO1).isNotEqualTo(studySessionDTO2);
    }
}
