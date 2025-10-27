package com.langleague.service.mapper;

import static com.langleague.domain.UserProgressAsserts.*;
import static com.langleague.domain.UserProgressTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class UserProgressMapperTest {

    private UserProgressMapper userProgressMapper;

    @BeforeEach
    void setUp() {
        userProgressMapper = new UserProgressMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getUserProgressSample1();
        var actual = userProgressMapper.toEntity(userProgressMapper.toDto(expected));
        assertUserProgressAllPropertiesEquals(expected, actual);
    }
}
