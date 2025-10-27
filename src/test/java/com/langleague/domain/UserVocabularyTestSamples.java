package com.langleague.domain;

import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;

public class UserVocabularyTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    public static UserVocabulary getUserVocabularySample1() {
        return new UserVocabulary().id(1L);
    }

    public static UserVocabulary getUserVocabularySample2() {
        return new UserVocabulary().id(2L);
    }

    public static UserVocabulary getUserVocabularyRandomSampleGenerator() {
        return new UserVocabulary().id(longCount.incrementAndGet());
    }
}
