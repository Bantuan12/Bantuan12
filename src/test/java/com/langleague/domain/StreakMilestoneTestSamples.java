package com.langleague.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class StreakMilestoneTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));
    private static final AtomicInteger intCount = new AtomicInteger(random.nextInt() + (2 * Short.MAX_VALUE));

    public static StreakMilestone getStreakMilestoneSample1() {
        return new StreakMilestone().id(1L).milestoneDays(1).rewardName("rewardName1");
    }

    public static StreakMilestone getStreakMilestoneSample2() {
        return new StreakMilestone().id(2L).milestoneDays(2).rewardName("rewardName2");
    }

    public static StreakMilestone getStreakMilestoneRandomSampleGenerator() {
        return new StreakMilestone()
            .id(longCount.incrementAndGet())
            .milestoneDays(intCount.incrementAndGet())
            .rewardName(UUID.randomUUID().toString());
    }
}
