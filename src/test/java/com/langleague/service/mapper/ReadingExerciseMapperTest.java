package com.langleague.service.mapper;

import static com.langleague.domain.ReadingExerciseAsserts.*;
import static com.langleague.domain.ReadingExerciseTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ReadingExerciseMapperTest {

    private ReadingExerciseMapper readingExerciseMapper;

    @BeforeEach
    void setUp() {
        readingExerciseMapper = new ReadingExerciseMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getReadingExerciseSample1();
        var actual = readingExerciseMapper.toEntity(readingExerciseMapper.toDto(expected));
        assertReadingExerciseAllPropertiesEquals(expected, actual);
    }
}
