package com.kishore.qa.base;

import com.kishore.qa.reports.ExtentReportManager;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeSuite;

// Common parent for UI and API tests: starts and saves the report once per run
public abstract class BaseTest {

    @BeforeSuite(alwaysRun = true)
    public void setUpSuite() {
        ExtentReportManager.initReport();
    }

    @AfterSuite(alwaysRun = true)
    public void flushReport() {
        ExtentReportManager.flushReport();
    }
}
