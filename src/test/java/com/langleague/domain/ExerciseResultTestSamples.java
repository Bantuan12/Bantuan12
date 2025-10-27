package com.langleague.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class ExerciseResultTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));
    private static final AtomicInteger intCount = new AtomicInteger(random.nextInt() + (2 * Short.MAX_VALUE));

    public static ExerciseResult getExerciseResultSample1() {
        return new ExerciseResult().id(1L).exerciseType("exerciseType1").score(1).audioPath("audioPath1");
    }

    public static ExerciseResult getExerciseResultSample2() {
        return new ExerciseResult().id(2L).exerciseType("exerciseType2").score(2).audioPath("audioPath2");
    }

    public static ExerciseResult getExerciseResultRandomSampleGenerator() {
        return new ExerciseResult()
            .id(longCount.incrementAndGet())
            .exerciseType(UUID.randomUUID().toString())
            .score(intCount.incrementAndGet())
            .audioPath(UUID.randomUUID().toString());
    }
}
