package com.langleague.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class LearningStreakTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));
    private static final AtomicInteger intCount = new AtomicInteger(random.nextInt() + (2 * Short.MAX_VALUE));

    public static LearningStreak getLearningStreakSample1() {
        return new LearningStreak().id(1L).currentStreak(1).longestStreak(1).iconUrl("iconUrl1");
    }

    public static LearningStreak getLearningStreakSample2() {
        return new LearningStreak().id(2L).currentStreak(2).longestStreak(2).iconUrl("iconUrl2");
    }

    public static LearningStreak getLearningStreakRandomSampleGenerator() {
        return new LearningStreak()
            .id(longCount.incrementAndGet())
            .currentStreak(intCount.incrementAndGet())
            .longestStreak(intCount.incrementAndGet())
            .iconUrl(UUID.randomUUID().toString());
    }
}
