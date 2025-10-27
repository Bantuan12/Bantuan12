package com.langleague.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class LessonSkillTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    public static LessonSkill getLessonSkillSample1() {
        return new LessonSkill().id(1L).exerciseType("exerciseType1");
    }

    public static LessonSkill getLessonSkillSample2() {
        return new LessonSkill().id(2L).exerciseType("exerciseType2");
    }

    public static LessonSkill getLessonSkillRandomSampleGenerator() {
        return new LessonSkill().id(longCount.incrementAndGet()).exerciseType(UUID.randomUUID().toString());
    }
}
