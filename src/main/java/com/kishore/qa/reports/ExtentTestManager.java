package com.kishore.qa.reports;

import com.aventstack.extentreports.ExtentTest;

/**
 * Holds the current test's ExtentTest node, one per thread.

 * Same reason as DriverFactory's ThreadLocal<WebDriver>: a plain static
 * ExtentTest would be overwritten by whichever test started last, so in a
 * parallel run test A's logs would land on test B's node.

 * Not used yet: Day 16's TestNG listener will setTest() on test start and
 * unload() on test finish.
 */
public final class ExtentTestManager {

    private static final ThreadLocal<ExtentTest> currentTest = new ThreadLocal<>();

    private ExtentTestManager() {
        // static-only: not instantiable
    }

    public static ExtentTest getTest() {
        return currentTest.get();
    }

    public static void setTest(ExtentTest test) {
        currentTest.set(test);
    }

    /** Call when a test finishes, so pooled threads don't keep a stale node. */
    public static void unload() {
        currentTest.remove();
    }
}