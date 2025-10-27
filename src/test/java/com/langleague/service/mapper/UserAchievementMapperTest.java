package com.langleague.service.mapper;

import static com.langleague.domain.UserAchievementAsserts.*;
import static com.langleague.domain.UserAchievementTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class UserAchievementMapperTest {

    private UserAchievementMapper userAchievementMapper;

    @BeforeEach
    void setUp() {
        userAchievementMapper = new UserAchievementMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getUserAchievementSample1();
        var actual = userAchievementMapper.toEntity(userAchievementMapper.toDto(expected));
        assertUserAchievementAllPropertiesEquals(expected, actual);
    }
}
