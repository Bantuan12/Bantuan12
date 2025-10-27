package com.langleague.service.mapper;

import static com.langleague.domain.WordAsserts.*;
import static com.langleague.domain.WordTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class WordMapperTest {

    private WordMapper wordMapper;

    @BeforeEach
    void setUp() {
        wordMapper = new WordMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getWordSample1();
        var actual = wordMapper.toEntity(wordMapper.toDto(expected));
        assertWordAllPropertiesEquals(expected, actual);
    }
}
