package com.langleague.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.langleague.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class LessonWordDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(LessonWordDTO.class);
        LessonWordDTO lessonWordDTO1 = new LessonWordDTO();
        lessonWordDTO1.setId(1L);
        LessonWordDTO lessonWordDTO2 = new LessonWordDTO();
        assertThat(lessonWordDTO1).isNotEqualTo(lessonWordDTO2);
        lessonWordDTO2.setId(lessonWordDTO1.getId());
        assertThat(lessonWordDTO1).isEqualTo(lessonWordDTO2);
        lessonWordDTO2.setId(2L);
        assertThat(lessonWordDTO1).isNotEqualTo(lessonWordDTO2);
        lessonWordDTO1.setId(null);
        assertThat(lessonWordDTO1).isNotEqualTo(lessonWordDTO2);
    }
}
