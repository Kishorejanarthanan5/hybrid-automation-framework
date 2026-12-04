package com.kishore.qa.listeners;

import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.kishore.qa.driver.DriverFactory;
import com.kishore.qa.reports.ExtentReportManager;
import com.kishore.qa.reports.ExtentTestManager;
import com.kishore.qa.utils.ScreenshotUtils;
import org.openqa.selenium.WebDriver;
import org.testng.ITestListener;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.ITestResult;


/**
 * Feeds the Extent report from TestNG's test lifecycle events.
 *
 * Lives in src/test: it only exists to observe test execution, it is
 * registered in src/test/resources/testng.xml, and no framework (src/main)
 * code uses it. Test code may depend on main code, never the other way round.
 *
 * UI vs API: this listener never asks what KIND of test it is watching.
 * On failure it asks one question: "is there a browser on this thread?"
 * DriverFactory's ThreadLocal returns null for API tests (no browser was ever
 * started), so they get the stack trace and no screenshot. Hybrid tests have
 * a browser, so they get both. Checking for the driver directly, instead of
 * checking the test's base class, keeps the listener independent of the
 * class hierarchy.
 *
 * Ordering (checked in the TestNG 7.12 source, TestInvoker.invokeMethod):
 * onTestFailure runs BEFORE @AfterMethod, so the browser is still open when
 * the screenshot is taken. UITestBase.tearDown() quits it afterwards.
 *
 * Rule: reporting must never hide the real failure. Every terminal method
 * unloads in a finally block, and screenshot problems are logged as a
 * warning instead of thrown.
 */
public class TestListener implements ITestListener {

    private static final Logger log = LogManager.getLogger(TestListener.class);

    @Override
    public void onTestStart(ITestResult result) {
        String name = buildTestName(result);
        log.info("STARTED: {}", name);
        ExtentTest test = ExtentReportManager.createTest(name, buildDescription(result));
        // "API Tests" / "UI Tests" / "Hybrid Tests" from testng.xml: groups the report by layer
        test.assignCategory(result.getTestContext().getName());
        ExtentTestManager.setTest(test);
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        log.info("PASSED: {}", buildTestName(result));
        try {
            getOrCreateTest(result).pass("Test passed");
        } finally {
            ExtentTestManager.unload();
        }
    }

    @Override
    public void onTestFailure(ITestResult result) {
        // Throwable as the last argument: Log4j prints the full stack trace
        log.error("FAILED: {}", buildTestName(result), result.getThrowable());
        try {
            ExtentTest test = getOrCreateTest(result);
            test.fail(result.getThrowable());   // message + full stack trace
            attachScreenshotIfBrowserExists(test);
        } finally {
            ExtentTestManager.unload();
        }
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        log.warn("SKIPPED: {}", buildTestName(result));
        try {
            ExtentTest test = getOrCreateTest(result);
            Throwable reason = result.getThrowable();   // e.g. a failed @BeforeMethod or dependency
            if (reason != null) {
                test.skip(reason);
            } else {
                test.skip("Test skipped");
            }
        } finally {
            ExtentTestManager.unload();
        }
    }

    // onTestFailedWithTimeout: TestNG's default already delegates to onTestFailure.

    // ===== Helpers =====

    private void attachScreenshotIfBrowserExists(ExtentTest test) {
        WebDriver driver = DriverFactory.getDriver();
        if (driver == null) {
            test.info("No browser session for this test: screenshot not applicable");
            return;
        }
        try {
            String base64 = ScreenshotUtils.captureAsBase64(driver);
            test.fail("Screenshot at failure",
                    MediaEntityBuilder.createScreenCaptureFromBase64String(base64, "Failure screenshot").build());
        } catch (RuntimeException e) {
            // e.g. browser crashed or session already gone: report it, don't mask the real failure
            log.warn("Screenshot could not be captured: {}", e.getMessage());
            test.warning("Screenshot could not be captured: " + e.getMessage());
        }
    }

    /**
     * Normally onTestStart has already created the node. This guard covers
     * any path where it hasn't, so a missing node never causes an NPE here.
     */
    private ExtentTest getOrCreateTest(ITestResult result) {
        ExtentTest test = ExtentTestManager.getTest();
        if (test == null) {
            onTestStart(result);
            test = ExtentTestManager.getTest();
        }
        return test;
    }

    /**
     * The @Test description when present (readable), otherwise the method name.
     *
     * DataProvider rows: only the LAST parameter is appended, so the three
     * testInvalidLogin runs become three distinguishable nodes.
     * Convention: every DataProvider row ends with a human-readable scenario
     * label. The other parameters (emails, passwords, tokens) are left out on
     * purpose, so test data never leaks into a report attached to a ticket or
     * shared with a team.
     */
    private String buildTestName(ITestResult result) {
        String description = result.getMethod().getDescription();
        String name = (description != null && !description.isBlank())
                ? description
                : result.getMethod().getMethodName();

        Object[] params = result.getParameters();
        if (params != null && params.length > 0) {
            name += " [" + params[params.length - 1] + "]";
        }
        return name;
    }

    // Shown under the node title: the technical identity, Class.method
    private String buildDescription(ITestResult result) {
        return result.getTestClass().getRealClass().getSimpleName() + "." + result.getMethod().getMethodName();
    }
}