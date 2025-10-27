package com.langleague.domain;

import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;

public class LessonWordTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    public static LessonWord getLessonWordSample1() {
        return new LessonWord().id(1L);
    }

    public static LessonWord getLessonWordSample2() {
        return new LessonWord().id(2L);
    }

    public static LessonWord getLessonWordRandomSampleGenerator() {
        return new LessonWord().id(longCount.incrementAndGet());
    }
}
