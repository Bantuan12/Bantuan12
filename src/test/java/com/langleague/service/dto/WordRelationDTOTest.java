package com.langleague.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.langleague.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class WordRelationDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(WordRelationDTO.class);
        WordRelationDTO wordRelationDTO1 = new WordRelationDTO();
        wordRelationDTO1.setId(1L);
        WordRelationDTO wordRelationDTO2 = new WordRelationDTO();
        assertThat(wordRelationDTO1).isNotEqualTo(wordRelationDTO2);
        wordRelationDTO2.setId(wordRelationDTO1.getId());
        assertThat(wordRelationDTO1).isEqualTo(wordRelationDTO2);
        wordRelationDTO2.setId(2L);
        assertThat(wordRelationDTO1).isNotEqualTo(wordRelationDTO2);
        wordRelationDTO1.setId(null);
        assertThat(wordRelationDTO1).isNotEqualTo(wordRelationDTO2);
    }
}
