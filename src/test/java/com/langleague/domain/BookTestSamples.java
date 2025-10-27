package com.langleague.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class BookTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    public static Book getBookSample1() {
        return new Book().id(1L).title("title1").level("level1").thumbnail("thumbnail1");
    }

    public static Book getBookSample2() {
        return new Book().id(2L).title("title2").level("level2").thumbnail("thumbnail2");
    }

    public static Book getBookRandomSampleGenerator() {
        return new Book()
            .id(longCount.incrementAndGet())
            .title(UUID.randomUUID().toString())
            .level(UUID.randomUUID().toString())
            .thumbnail(UUID.randomUUID().toString());
    }
}
