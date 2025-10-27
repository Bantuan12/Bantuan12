package com.langleague.service.mapper;

import static com.langleague.domain.StudySessionAsserts.*;
import static com.langleague.domain.StudySessionTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class StudySessionMapperTest {

    private StudySessionMapper studySessionMapper;

    @BeforeEach
    void setUp() {
        studySessionMapper = new StudySessionMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getStudySessionSample1();
        var actual = studySessionMapper.toEntity(studySessionMapper.toDto(expected));
        assertStudySessionAllPropertiesEquals(expected, actual);
    }
}
