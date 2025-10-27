package com.langleague.service.mapper;

import static com.langleague.domain.ExerciseResultAsserts.*;
import static com.langleague.domain.ExerciseResultTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ExerciseResultMapperTest {

    private ExerciseResultMapper exerciseResultMapper;

    @BeforeEach
    void setUp() {
        exerciseResultMapper = new ExerciseResultMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getExerciseResultSample1();
        var actual = exerciseResultMapper.toEntity(exerciseResultMapper.toDto(expected));
        assertExerciseResultAllPropertiesEquals(expected, actual);
    }
}
