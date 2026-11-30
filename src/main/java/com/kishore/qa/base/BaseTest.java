package com.kishore.qa.base;

import com.kishore.qa.reports.ExtentReportManager;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeSuite;

/**
 * Common parent for all test types, so suite-level hooks (reporting now,
 * Log4j2 later) live in one place instead of being duplicated across the
 * UI and API bases.
 *
 * @BeforeSuite / @AfterSuite run ONCE per suite, even though every test
 * class inherits them and testng.xml has several <test> blocks.
 * (@BeforeTest / @AfterTest would run once per <test> block instead.)
 *
 * alwaysRun = true: still runs if tests are filtered by groups, and the
 * flush still happens when tests fail.
 *
 * Abstract: never run directly as a test class.
 */
public abstract class BaseTest {

    @BeforeSuite(alwaysRun = true)
    public void startReport() {
        ExtentReportManager.initReport();
    }

    @AfterSuite(alwaysRun = true)
    public void flushReport() {
        ExtentReportManager.flushReport();
    }
}