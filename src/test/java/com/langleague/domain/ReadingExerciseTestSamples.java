package com.langleague.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class ReadingExerciseTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    public static ReadingExercise getReadingExerciseSample1() {
        return new ReadingExercise().id(1L).correctAnswer("correctAnswer1");
    }

    public static ReadingExercise getReadingExerciseSample2() {
        return new ReadingExercise().id(2L).correctAnswer("correctAnswer2");
    }

    public static ReadingExercise getReadingExerciseRandomSampleGenerator() {
        return new ReadingExercise().id(longCount.incrementAndGet()).correctAnswer(UUID.randomUUID().toString());
    }
}
