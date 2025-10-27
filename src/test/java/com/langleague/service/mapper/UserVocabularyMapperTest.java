package com.langleague.service.mapper;

import static com.langleague.domain.UserVocabularyAsserts.*;
import static com.langleague.domain.UserVocabularyTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class UserVocabularyMapperTest {

    private UserVocabularyMapper userVocabularyMapper;

    @BeforeEach
    void setUp() {
        userVocabularyMapper = new UserVocabularyMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getUserVocabularySample1();
        var actual = userVocabularyMapper.toEntity(userVocabularyMapper.toDto(expected));
        assertUserVocabularyAllPropertiesEquals(expected, actual);
    }
}
