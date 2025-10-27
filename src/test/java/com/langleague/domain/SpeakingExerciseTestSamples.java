package com.langleague.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class SpeakingExerciseTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    public static SpeakingExercise getSpeakingExerciseSample1() {
        return new SpeakingExercise()
            .id(1L)
            .sampleAudio("sampleAudio1")
            .targetPhrase("targetPhrase1")
            .evaluationMethod("evaluationMethod1");
    }

    public static SpeakingExercise getSpeakingExerciseSample2() {
        return new SpeakingExercise()
            .id(2L)
            .sampleAudio("sampleAudio2")
            .targetPhrase("targetPhrase2")
            .evaluationMethod("evaluationMethod2");
    }

    public static SpeakingExercise getSpeakingExerciseRandomSampleGenerator() {
        return new SpeakingExercise()
            .id(longCount.incrementAndGet())
            .sampleAudio(UUID.randomUUID().toString())
            .targetPhrase(UUID.randomUUID().toString())
            .evaluationMethod(UUID.randomUUID().toString());
    }
}
