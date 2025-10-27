package com.langleague.service.mapper;

import static com.langleague.domain.MediaFileAsserts.*;
import static com.langleague.domain.MediaFileTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class MediaFileMapperTest {

    private MediaFileMapper mediaFileMapper;

    @BeforeEach
    void setUp() {
        mediaFileMapper = new MediaFileMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getMediaFileSample1();
        var actual = mediaFileMapper.toEntity(mediaFileMapper.toDto(expected));
        assertMediaFileAllPropertiesEquals(expected, actual);
    }
}
