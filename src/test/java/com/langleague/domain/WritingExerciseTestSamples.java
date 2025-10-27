package com.langleague.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class WritingExerciseTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));
    private static final AtomicInteger intCount = new AtomicInteger(random.nextInt() + (2 * Short.MAX_VALUE));

    public static WritingExercise getWritingExerciseSample1() {
        return new WritingExercise().id(1L).wordLimit("wordLimit1").maxLength(1);
    }

    public static WritingExercise getWritingExerciseSample2() {
        return new WritingExercise().id(2L).wordLimit("wordLimit2").maxLength(2);
    }

    public static WritingExercise getWritingExerciseRandomSampleGenerator() {
        return new WritingExercise()
            .id(longCount.incrementAndGet())
            .wordLimit(UUID.randomUUID().toString())
            .maxLength(intCount.incrementAndGet());
    }
}
