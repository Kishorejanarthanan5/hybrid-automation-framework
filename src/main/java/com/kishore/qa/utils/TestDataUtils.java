package com.kishore.qa.utils;

import java.util.concurrent.atomic.AtomicLong;

public final class TestDataUtils {

    // Two parallel tests can get the same timestamp, so a counter is added too
    private static final AtomicLong COUNTER = new AtomicLong();

    private TestDataUtils() {
    }

    public static String uniqueEmail() {
        return uniqueEmail("kishore_qa");
    }

    public static String uniqueEmail(String prefix) {
        return prefix + "_" + System.currentTimeMillis() + "_" + COUNTER.incrementAndGet() + "@test.com";
    }
}
