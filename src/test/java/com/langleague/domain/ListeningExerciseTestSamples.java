package com.langleague.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class ListeningExerciseTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));
    private static final AtomicInteger intCount = new AtomicInteger(random.nextInt() + (2 * Short.MAX_VALUE));

    public static ListeningExercise getListeningExerciseSample1() {
        return new ListeningExercise()
            .id(1L)
            .audioPath("audioPath1")
            .optionA("optionA1")
            .optionB("optionB1")
            .optionC("optionC1")
            .correctOption("correctOption1")
            .chart(1);
    }

    public static ListeningExercise getListeningExerciseSample2() {
        return new ListeningExercise()
            .id(2L)
            .audioPath("audioPath2")
            .optionA("optionA2")
            .optionB("optionB2")
            .optionC("optionC2")
            .correctOption("correctOption2")
            .chart(2);
    }

    public static ListeningExercise getListeningExerciseRandomSampleGenerator() {
        return new ListeningExercise()
            .id(longCount.incrementAndGet())
            .audioPath(UUID.randomUUID().toString())
            .optionA(UUID.randomUUID().toString())
            .optionB(UUID.randomUUID().toString())
            .optionC(UUID.randomUUID().toString())
            .correctOption(UUID.randomUUID().toString())
            .chart(intCount.incrementAndGet());
    }
}
