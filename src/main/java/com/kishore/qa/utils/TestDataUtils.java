package com.kishore.qa.utils;

import java.util.concurrent.atomic.AtomicLong;

/**
 * Generates unique test data. Static-only utility — no state, no instances.
 *
 * Lives here rather than on BaseTest because test-data generation isn't a
 * lifecycle concern, and this class will grow (unique names, phone numbers).
 */
public final class TestDataUtils {

    private static final String EMAIL_DOMAIN = "@test.com";
    private static final String DEFAULT_PREFIX = "kishore_qa";

    // Millisecond timestamps collide when two threads call this in the same ms.
    // The atomic counter makes every email in a run unique; the timestamp keeps
    // it unique across runs.
    private static final AtomicLong COUNTER = new AtomicLong();

    private TestDataUtils() {
        // utility class — not instantiable
    }

    /** Unique email with the default prefix. */
    public static String uniqueEmail() {
        return uniqueEmail(DEFAULT_PREFIX);
    }

    /** Unique email with a caller-supplied prefix, e.g. "kishore_crud". */
    public static String uniqueEmail(String prefix) {
        return prefix + "_" + System.currentTimeMillis() + "_" + COUNTER.incrementAndGet() + EMAIL_DOMAIN;
    }
}