package com.langleague.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.langleague.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class WordExampleDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(WordExampleDTO.class);
        WordExampleDTO wordExampleDTO1 = new WordExampleDTO();
        wordExampleDTO1.setId(1L);
        WordExampleDTO wordExampleDTO2 = new WordExampleDTO();
        assertThat(wordExampleDTO1).isNotEqualTo(wordExampleDTO2);
        wordExampleDTO2.setId(wordExampleDTO1.getId());
        assertThat(wordExampleDTO1).isEqualTo(wordExampleDTO2);
        wordExampleDTO2.setId(2L);
        assertThat(wordExampleDTO1).isNotEqualTo(wordExampleDTO2);
        wordExampleDTO1.setId(null);
        assertThat(wordExampleDTO1).isNotEqualTo(wordExampleDTO2);
    }
}
