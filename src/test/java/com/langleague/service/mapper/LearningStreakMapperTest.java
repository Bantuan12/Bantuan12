package com.langleague.service.mapper;

import static com.langleague.domain.LearningStreakAsserts.*;
import static com.langleague.domain.LearningStreakTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class LearningStreakMapperTest {

    private LearningStreakMapper learningStreakMapper;

    @BeforeEach
    void setUp() {
        learningStreakMapper = new LearningStreakMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getLearningStreakSample1();
        var actual = learningStreakMapper.toEntity(learningStreakMapper.toDto(expected));
        assertLearningStreakAllPropertiesEquals(expected, actual);
    }
}
