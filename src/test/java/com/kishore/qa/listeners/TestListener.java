package com.kishore.qa.listeners;

import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.Status;
import com.kishore.qa.driver.DriverFactory;
import com.kishore.qa.reports.ExtentReportManager;
import com.kishore.qa.reports.ExtentTestManager;
import com.kishore.qa.retry.RetryAnalyzer;
import com.kishore.qa.utils.ScreenshotUtils;
import org.openqa.selenium.Capabilities;
import org.openqa.selenium.HasCapabilities;
import org.openqa.selenium.WebDriver;
import org.testng.IRetryAnalyzer;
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
 *
 * Retries (RetryAnalyzer): ONE node per test, however many attempts.
 * TestNG reports a retried attempt as SKIP with wasRetried() = true. Instead
 * of a separate skipped node, the failed attempt is logged on the same node
 * as a WARNING (stack trace + screenshot) and the node is NOT unloaded, so
 * the next attempt (same thread) reuses it. Extent shows a node in its
 * highest status, so:
 *   passed on retry   -> WARNING (yellow): visible as flaky, never a clean pass
 *   failed every time -> FAIL, with each failed attempt's evidence above it
 * Retried tests also get the "Retried" category: one click lists every flaky test.
 */
public class TestListener implements ITestListener {

    private static final Logger log = LogManager.getLogger(TestListener.class);

    @Override
    public void onTestStart(ITestResult result) {
        String name = buildTestName(result);

        // A node left on this thread by a retried attempt of the SAME test: keep using it
        ExtentTest existing = ExtentTestManager.getTest();
        if (existing != null) {
            if (existing.getModel().getName().equals(name)) {
                log.info("RETRY STARTED: {}", name);
                existing.info("Retry attempt starting");
                return;
            }
            ExtentTestManager.unload();   // node from a different test: never reuse it
        }

        log.info("STARTED: {}", name);
        ExtentTest test = ExtentReportManager.createTest(name, buildDescription(result));
        // "API Tests" / "UI Tests" / "Hybrid Tests" from testng.xml: groups the report by layer
        test.assignCategory(result.getTestContext().getName());
        tagBrowser(test);
        ExtentTestManager.setTest(test);
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        String name = buildTestName(result);
        int retries = retriesUsed(result);
        try {
            ExtentTest test = getOrCreateTest(result);
            if (retries > 0) {
                // Loud on purpose: a pass that needed retries is a flaky test, not a pass
                log.warn("PASSED ON RETRY: {} needed {} attempts. Flaky, investigate.", name, retries + 1);
                test.warning("Passed on attempt " + (retries + 1) + ": flaky test, investigate");
            } else {
                log.info("PASSED: {}", name);
                test.pass("Test passed");
            }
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
            int retries = retriesUsed(result);
            if (retries > 0) {
                test.info("Failed on all " + (retries + 1) + " attempts");
            }
            test.fail(result.getThrowable());   // message + full stack trace
            attachScreenshotIfBrowserExists(test, Status.FAIL, "Screenshot at failure");
        } finally {
            ExtentTestManager.unload();
        }
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        if (result.wasRetried()) {
            recordRetriedAttempt(result);   // not a real skip: a failed attempt that will run again
            return;                         // no unload: the next attempt reuses this node
        }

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

    /**
     * A failed attempt that RetryAnalyzer will run again. RetryAnalyzer has
     * already logged it at WARN; here it goes into the report as evidence.
     * Logged as WARNING, not FAIL, so a later pass leaves the node yellow.
     */
    private void recordRetriedAttempt(ITestResult result) {
        ExtentTest test = getOrCreateTest(result);
        int failedAttempt = retriesUsed(result);   // retry() has already counted this attempt
        if (failedAttempt == 1) {
            test.assignCategory("Retried");
        }
        test.warning("Attempt " + failedAttempt + " failed, retrying");
        test.log(Status.WARNING, result.getThrowable());
        attachScreenshotIfBrowserExists(test, Status.WARNING, "Screenshot of failed attempt " + failedAttempt);
    }

    /**
     * Category + info line with the browser this test REALLY ran on, read from
     * the live session's capabilities (not from config or the suite file), so
     * the report can't claim the wrong browser. @BeforeMethod has already
     * started the browser when onTestStart runs. API tests have no driver: no tag.
     */
    private void tagBrowser(ExtentTest test) {
        WebDriver driver = DriverFactory.getDriver();
        if (driver instanceof HasCapabilities hasCapabilities) {
            Capabilities caps = hasCapabilities.getCapabilities();
            test.assignCategory(caps.getBrowserName());
            test.info("Browser: " + caps.getBrowserName() + " " + caps.getBrowserVersion());
        }
    }

    // Retries used by this test so far; 0 if it has no RetryAnalyzer (e.g. @NoRetry)
    private int retriesUsed(ITestResult result) {
        IRetryAnalyzer analyzer = result.getMethod().getRetryAnalyzer(result);
        return (analyzer instanceof RetryAnalyzer retry) ? retry.getRetryCount() : 0;
    }

    private void attachScreenshotIfBrowserExists(ExtentTest test, Status status, String caption) {
        WebDriver driver = DriverFactory.getDriver();
        if (driver == null) {
            test.info("No browser session for this test: screenshot not applicable");
            return;
        }
        try {
            String base64 = ScreenshotUtils.captureAsBase64(driver);
            test.log(status, caption,
                    MediaEntityBuilder.createScreenCaptureFromBase64String(base64, caption).build());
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