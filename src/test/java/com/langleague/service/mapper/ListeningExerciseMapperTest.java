package com.langleague.service.mapper;

import static com.langleague.domain.ListeningExerciseAsserts.*;
import static com.langleague.domain.ListeningExerciseTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ListeningExerciseMapperTest {

    private ListeningExerciseMapper listeningExerciseMapper;

    @BeforeEach
    void setUp() {
        listeningExerciseMapper = new ListeningExerciseMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getListeningExerciseSample1();
        var actual = listeningExerciseMapper.toEntity(listeningExerciseMapper.toDto(expected));
        assertListeningExerciseAllPropertiesEquals(expected, actual);
    }
}
