package com.langleague.service.mapper;

import static com.langleague.domain.StreakIconAsserts.*;
import static com.langleague.domain.StreakIconTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class StreakIconMapperTest {

    private StreakIconMapper streakIconMapper;

    @BeforeEach
    void setUp() {
        streakIconMapper = new StreakIconMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getStreakIconSample1();
        var actual = streakIconMapper.toEntity(streakIconMapper.toDto(expected));
        assertStreakIconAllPropertiesEquals(expected, actual);
    }
}
