package com.langleague.domain;

import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;

public class WordExampleTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    public static WordExample getWordExampleSample1() {
        return new WordExample().id(1L);
    }

    public static WordExample getWordExampleSample2() {
        return new WordExample().id(2L);
    }

    public static WordExample getWordExampleRandomSampleGenerator() {
        return new WordExample().id(longCount.incrementAndGet());
    }
}
