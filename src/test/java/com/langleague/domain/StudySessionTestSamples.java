package com.langleague.domain;

import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class StudySessionTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));
    private static final AtomicInteger intCount = new AtomicInteger(random.nextInt() + (2 * Short.MAX_VALUE));

    public static StudySession getStudySessionSample1() {
        return new StudySession().id(1L).durationMinutes(1);
    }

    public static StudySession getStudySessionSample2() {
        return new StudySession().id(2L).durationMinutes(2);
    }

    public static StudySession getStudySessionRandomSampleGenerator() {
        return new StudySession().id(longCount.incrementAndGet()).durationMinutes(intCount.incrementAndGet());
    }
}
