package com.langleague.service.mapper;

import static com.langleague.domain.StreakMilestoneAsserts.*;
import static com.langleague.domain.StreakMilestoneTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class StreakMilestoneMapperTest {

    private StreakMilestoneMapper streakMilestoneMapper;

    @BeforeEach
    void setUp() {
        streakMilestoneMapper = new StreakMilestoneMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getStreakMilestoneSample1();
        var actual = streakMilestoneMapper.toEntity(streakMilestoneMapper.toDto(expected));
        assertStreakMilestoneAllPropertiesEquals(expected, actual);
    }
}
