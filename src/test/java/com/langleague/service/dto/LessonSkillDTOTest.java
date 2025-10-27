package com.langleague.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.langleague.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class LessonSkillDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(LessonSkillDTO.class);
        LessonSkillDTO lessonSkillDTO1 = new LessonSkillDTO();
        lessonSkillDTO1.setId(1L);
        LessonSkillDTO lessonSkillDTO2 = new LessonSkillDTO();
        assertThat(lessonSkillDTO1).isNotEqualTo(lessonSkillDTO2);
        lessonSkillDTO2.setId(lessonSkillDTO1.getId());
        assertThat(lessonSkillDTO1).isEqualTo(lessonSkillDTO2);
        lessonSkillDTO2.setId(2L);
        assertThat(lessonSkillDTO1).isNotEqualTo(lessonSkillDTO2);
        lessonSkillDTO1.setId(null);
        assertThat(lessonSkillDTO1).isNotEqualTo(lessonSkillDTO2);
    }
}
