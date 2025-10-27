package com.langleague.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class WordRelationTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    public static WordRelation getWordRelationSample1() {
        return new WordRelation().id(1L).description("description1");
    }

    public static WordRelation getWordRelationSample2() {
        return new WordRelation().id(2L).description("description2");
    }

    public static WordRelation getWordRelationRandomSampleGenerator() {
        return new WordRelation().id(longCount.incrementAndGet()).description(UUID.randomUUID().toString());
    }
}
