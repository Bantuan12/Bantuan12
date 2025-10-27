package com.langleague.service.mapper;

import static com.langleague.domain.SpeakingExerciseAsserts.*;
import static com.langleague.domain.SpeakingExerciseTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class SpeakingExerciseMapperTest {

    private SpeakingExerciseMapper speakingExerciseMapper;

    @BeforeEach
    void setUp() {
        speakingExerciseMapper = new SpeakingExerciseMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getSpeakingExerciseSample1();
        var actual = speakingExerciseMapper.toEntity(speakingExerciseMapper.toDto(expected));
        assertSpeakingExerciseAllPropertiesEquals(expected, actual);
    }
}
