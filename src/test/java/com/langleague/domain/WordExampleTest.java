package com.langleague.domain;

import static com.langleague.domain.WordExampleTestSamples.*;
import static com.langleague.domain.WordTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.langleague.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class WordExampleTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(WordExample.class);
        WordExample wordExample1 = getWordExampleSample1();
        WordExample wordExample2 = new WordExample();
        assertThat(wordExample1).isNotEqualTo(wordExample2);

        wordExample2.setId(wordExample1.getId());
        assertThat(wordExample1).isEqualTo(wordExample2);

        wordExample2 = getWordExampleSample2();
        assertThat(wordExample1).isNotEqualTo(wordExample2);
    }

    @Test
    void wordTest() {
        WordExample wordExample = getWordExampleRandomSampleGenerator();
        Word wordBack = getWordRandomSampleGenerator();

        wordExample.setWord(wordBack);
        assertThat(wordExample.getWord()).isEqualTo(wordBack);

        wordExample.word(null);
        assertThat(wordExample.getWord()).isNull();
    }
}
