package com.kishore.qa.reports;

import com.aventstack.extentreports.ExtentTest;

// Keeps the current test's report entry, one per thread (same idea as DriverFactory)
public final class ExtentTestManager {

    private static final ThreadLocal<ExtentTest> currentTest = new ThreadLocal<>();

    private ExtentTestManager() {
    }

    public static ExtentTest getTest() {
        return currentTest.get();
    }

    public static void setTest(ExtentTest test) {
        currentTest.set(test);
    }

    public static void unload() {
        currentTest.remove();
    }
}
