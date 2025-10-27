package com.langleague.service.mapper;

import static com.langleague.domain.WordRelationAsserts.*;
import static com.langleague.domain.WordRelationTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class WordRelationMapperTest {

    private WordRelationMapper wordRelationMapper;

    @BeforeEach
    void setUp() {
        wordRelationMapper = new WordRelationMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getWordRelationSample1();
        var actual = wordRelationMapper.toEntity(wordRelationMapper.toDto(expected));
        assertWordRelationAllPropertiesEquals(expected, actual);
    }
}
