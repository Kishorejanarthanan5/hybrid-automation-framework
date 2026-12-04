package com.kishore.qa.base;

import com.kishore.qa.reports.ExtentReportManager;
import org.apache.logging.log4j.jul.Log4jBridgeHandler;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeSuite;

/**
 * Common parent for all test types, so suite-level hooks (reporting and
 * logging setup) live in one place instead of being duplicated across the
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

    /**
     * One @BeforeSuite method, not two: TestNG doesn't guarantee the order of
     * several @BeforeSuite methods in one class, and the logging bridge must be
     * in place before anything else runs.
     */
    @BeforeSuite(alwaysRun = true)
    public void setUpSuite() {
        // Selenium logs through java.util.logging (JUL), not SLF4J.
        // This routes JUL into Log4j2, so Selenium's messages use log4j2.xml's
        // format, appenders and levels (org.openqa.selenium = WARN).
        //   true  -> remove JUL's own console handler (no duplicate red lines)
        //   null  -> no suffix on JUL logger names
        //   true  -> propagate log4j2.xml levels to JUL, so filtered messages
        //            are never even created
        // Calling it again is harmless: the first argument clears existing handlers.
        Log4jBridgeHandler.install(true, null, true);

        ExtentReportManager.initReport();
    }

    @AfterSuite(alwaysRun = true)
    public void flushReport() {
        ExtentReportManager.flushReport();
    }
}
