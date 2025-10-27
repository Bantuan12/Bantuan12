package com.langleague.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.langleague.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class UserProgressDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(UserProgressDTO.class);
        UserProgressDTO userProgressDTO1 = new UserProgressDTO();
        userProgressDTO1.setId(1L);
        UserProgressDTO userProgressDTO2 = new UserProgressDTO();
        assertThat(userProgressDTO1).isNotEqualTo(userProgressDTO2);
        userProgressDTO2.setId(userProgressDTO1.getId());
        assertThat(userProgressDTO1).isEqualTo(userProgressDTO2);
        userProgressDTO2.setId(2L);
        assertThat(userProgressDTO1).isNotEqualTo(userProgressDTO2);
        userProgressDTO1.setId(null);
        assertThat(userProgressDTO1).isNotEqualTo(userProgressDTO2);
    }
}
