package com.langleague.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class StreakIconTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));
    private static final AtomicInteger intCount = new AtomicInteger(random.nextInt() + (2 * Short.MAX_VALUE));

    public static StreakIcon getStreakIconSample1() {
        return new StreakIcon().id(1L).level("level1").minDays(1).iconPath("iconPath1").description("description1");
    }

    public static StreakIcon getStreakIconSample2() {
        return new StreakIcon().id(2L).level("level2").minDays(2).iconPath("iconPath2").description("description2");
    }

    public static StreakIcon getStreakIconRandomSampleGenerator() {
        return new StreakIcon()
            .id(longCount.incrementAndGet())
            .level(UUID.randomUUID().toString())
            .minDays(intCount.incrementAndGet())
            .iconPath(UUID.randomUUID().toString())
            .description(UUID.randomUUID().toString());
    }
}
