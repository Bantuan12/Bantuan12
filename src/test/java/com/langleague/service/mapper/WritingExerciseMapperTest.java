package com.langleague.service.mapper;

import static com.langleague.domain.WritingExerciseAsserts.*;
import static com.langleague.domain.WritingExerciseTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class WritingExerciseMapperTest {

    private WritingExerciseMapper writingExerciseMapper;

    @BeforeEach
    void setUp() {
        writingExerciseMapper = new WritingExerciseMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getWritingExerciseSample1();
        var actual = writingExerciseMapper.toEntity(writingExerciseMapper.toDto(expected));
        assertWritingExerciseAllPropertiesEquals(expected, actual);
    }
}
