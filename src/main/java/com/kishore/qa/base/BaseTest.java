package com.kishore.qa.base;

/**
 * Common parent for all test types. Deliberately thin today — it exists so
 * Week 3's Extent Report and Log4j2 hooks land in one place instead of being
 * duplicated across the UI and API bases.
 *
 * Abstract: never run directly as a test class.
 */
public abstract class BaseTest {
    // Week 3: report node start/stop, test-name logging, result capture
}