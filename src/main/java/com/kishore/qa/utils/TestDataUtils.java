package com.kishore.qa.utils;

/**
 * Generates unique test data. Static-only utility — no state, no instances.
 *
 * Lives here rather than on BaseTest because test-data generation isn't a
 * lifecycle concern, and this class will grow (unique names, phone numbers).
 */
public final class TestDataUtils {

    private static final String EMAIL_DOMAIN = "@test.com";
    private static final String DEFAULT_PREFIX = "kishore_qa";

    private TestDataUtils() {
        // utility class — not instantiable
    }

    /** Unique email with the default prefix. */
    public static String uniqueEmail() {
        return uniqueEmail(DEFAULT_PREFIX);
    }

    /** Unique email with a caller-supplied prefix, e.g. "kishore_crud". */
    public static String uniqueEmail(String prefix) {
        return prefix + "_" + System.currentTimeMillis() + EMAIL_DOMAIN;
    }
}