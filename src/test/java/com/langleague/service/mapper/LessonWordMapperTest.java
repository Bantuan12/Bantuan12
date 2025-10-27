package com.langleague.service.mapper;

import static com.langleague.domain.LessonWordAsserts.*;
import static com.langleague.domain.LessonWordTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class LessonWordMapperTest {

    private LessonWordMapper lessonWordMapper;

    @BeforeEach
    void setUp() {
        lessonWordMapper = new LessonWordMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getLessonWordSample1();
        var actual = lessonWordMapper.toEntity(lessonWordMapper.toDto(expected));
        assertLessonWordAllPropertiesEquals(expected, actual);
    }
}
