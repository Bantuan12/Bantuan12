package com.langleague.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class MediaFileTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    public static MediaFile getMediaFileSample1() {
        return new MediaFile().id(1L).fileName("fileName1").fileType("fileType1").url("url1");
    }

    public static MediaFile getMediaFileSample2() {
        return new MediaFile().id(2L).fileName("fileName2").fileType("fileType2").url("url2");
    }

    public static MediaFile getMediaFileRandomSampleGenerator() {
        return new MediaFile()
            .id(longCount.incrementAndGet())
            .fileName(UUID.randomUUID().toString())
            .fileType(UUID.randomUUID().toString())
            .url(UUID.randomUUID().toString());
    }
}
