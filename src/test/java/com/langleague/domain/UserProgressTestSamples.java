package com.langleague.domain;

import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class UserProgressTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));
    private static final AtomicInteger intCount = new AtomicInteger(random.nextInt() + (2 * Short.MAX_VALUE));

    public static UserProgress getUserProgressSample1() {
        return new UserProgress().id(1L).percent(1);
    }

    public static UserProgress getUserProgressSample2() {
        return new UserProgress().id(2L).percent(2);
    }

    public static UserProgress getUserProgressRandomSampleGenerator() {
        return new UserProgress().id(longCount.incrementAndGet()).percent(intCount.incrementAndGet());
    }
}
