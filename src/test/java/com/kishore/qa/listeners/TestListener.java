package com.kishore.qa.listeners;

import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.Status;
import com.kishore.qa.driver.DriverFactory;
import com.kishore.qa.reports.ExtentReportManager;
import com.kishore.qa.reports.ExtentTestManager;
import com.kishore.qa.utils.ScreenshotUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.testng.ITestListener;
import org.testng.ITestResult;

// Adds every test result to the Extent report. Registered in testng.xml.
public class TestListener implements ITestListener {

    private static final Logger log = LogManager.getLogger(TestListener.class);

    @Override
    public void onTestStart(ITestResult result) {
        String testName = getTestName(result);
        log.info("STARTED: {}", testName);

        ExtentTest test = ExtentReportManager.createTest(testName);
        test.assignCategory(result.getTestContext().getName());   // API Tests, UI Tests or Hybrid Tests
        ExtentTestManager.setTest(test);
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        log.info("PASSED: {}", getTestName(result));
        ExtentTestManager.getTest().pass("Test passed");
        ExtentTestManager.unload();
    }

    @Override
    public void onTestFailure(ITestResult result) {
        log.error("FAILED: {}", getTestName(result), result.getThrowable());
        ExtentTestManager.getTest().fail(result.getThrowable());
        addScreenshot(Status.FAIL);
        ExtentTestManager.unload();
    }

    // TestNG also reports a failed attempt as "skipped" when the test is going to be retried
    @Override
    public void onTestSkipped(ITestResult result) {
        log.warn("SKIPPED: {}", getTestName(result));
        if (ExtentTestManager.getTest() == null) {
            onTestStart(result);   // skipped before it started, so it has no report entry yet
        }

        ExtentTest test = ExtentTestManager.getTest();
        if (result.wasRetried()) {
            test.skip("This attempt failed, running the test again");
            addScreenshot(Status.SKIP);
        } else {
            test.skip("Test skipped");
        }
        if (result.getThrowable() != null) {
            test.skip(result.getThrowable());
        }
        ExtentTestManager.unload();
    }

    private void addScreenshot(Status status) {
        WebDriver driver = DriverFactory.getDriver();
        if (driver == null) {
            return;   // API tests have no browser
        }
        try {
            String image = ScreenshotUtils.captureAsBase64(driver);
            ExtentTestManager.getTest().log(status, "Screenshot",
                    MediaEntityBuilder.createScreenCaptureFromBase64String(image).build());
        } catch (WebDriverException e) {
            log.warn("Could not take screenshot: {}", e.getMessage());
        }
    }

    // DataProvider tests: add only the last value (the scenario name), never the email or password
    private String getTestName(ITestResult result) {
        String name = result.getMethod().getMethodName();
        Object[] params = result.getParameters();
        if (params.length > 0) {
            name = name + " [" + params[params.length - 1] + "]";
        }
        return name;
    }
}
