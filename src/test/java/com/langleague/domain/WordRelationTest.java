package com.langleague.domain;

import static com.langleague.domain.WordRelationTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.langleague.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class WordRelationTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(WordRelation.class);
        WordRelation wordRelation1 = getWordRelationSample1();
        WordRelation wordRelation2 = new WordRelation();
        assertThat(wordRelation1).isNotEqualTo(wordRelation2);

        wordRelation2.setId(wordRelation1.getId());
        assertThat(wordRelation1).isEqualTo(wordRelation2);

        wordRelation2 = getWordRelationSample2();
        assertThat(wordRelation1).isNotEqualTo(wordRelation2);
    }
}
