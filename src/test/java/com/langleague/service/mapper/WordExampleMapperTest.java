package com.langleague.service.mapper;

import static com.langleague.domain.WordExampleAsserts.*;
import static com.langleague.domain.WordExampleTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class WordExampleMapperTest {

    private WordExampleMapper wordExampleMapper;

    @BeforeEach
    void setUp() {
        wordExampleMapper = new WordExampleMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getWordExampleSample1();
        var actual = wordExampleMapper.toEntity(wordExampleMapper.toDto(expected));
        assertWordExampleAllPropertiesEquals(expected, actual);
    }
}
