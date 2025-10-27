package com.langleague.service.mapper;

import static com.langleague.domain.LessonSkillAsserts.*;
import static com.langleague.domain.LessonSkillTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class LessonSkillMapperTest {

    private LessonSkillMapper lessonSkillMapper;

    @BeforeEach
    void setUp() {
        lessonSkillMapper = new LessonSkillMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getLessonSkillSample1();
        var actual = lessonSkillMapper.toEntity(lessonSkillMapper.toDto(expected));
        assertLessonSkillAllPropertiesEquals(expected, actual);
    }
}
