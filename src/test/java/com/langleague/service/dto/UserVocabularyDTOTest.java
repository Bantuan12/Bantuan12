package com.langleague.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.langleague.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class UserVocabularyDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(UserVocabularyDTO.class);
        UserVocabularyDTO userVocabularyDTO1 = new UserVocabularyDTO();
        userVocabularyDTO1.setId(1L);
        UserVocabularyDTO userVocabularyDTO2 = new UserVocabularyDTO();
        assertThat(userVocabularyDTO1).isNotEqualTo(userVocabularyDTO2);
        userVocabularyDTO2.setId(userVocabularyDTO1.getId());
        assertThat(userVocabularyDTO1).isEqualTo(userVocabularyDTO2);
        userVocabularyDTO2.setId(2L);
        assertThat(userVocabularyDTO1).isNotEqualTo(userVocabularyDTO2);
        userVocabularyDTO1.setId(null);
        assertThat(userVocabularyDTO1).isNotEqualTo(userVocabularyDTO2);
    }
}
