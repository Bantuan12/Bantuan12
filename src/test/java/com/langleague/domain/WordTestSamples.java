package com.langleague.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class WordTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    public static Word getWordSample1() {
        return new Word().id(1L).text("text1").pronunciation("pronunciation1").partOfSpeech("partOfSpeech1").imageUrl("imageUrl1");
    }

    public static Word getWordSample2() {
        return new Word().id(2L).text("text2").pronunciation("pronunciation2").partOfSpeech("partOfSpeech2").imageUrl("imageUrl2");
    }

    public static Word getWordRandomSampleGenerator() {
        return new Word()
            .id(longCount.incrementAndGet())
            .text(UUID.randomUUID().toString())
            .pronunciation(UUID.randomUUID().toString())
            .partOfSpeech(UUID.randomUUID().toString())
            .imageUrl(UUID.randomUUID().toString());
    }
}
