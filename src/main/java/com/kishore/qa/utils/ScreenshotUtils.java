package com.kishore.qa.utils;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

/**
 * Captures screenshots. Knows HOW to take one; it does not decide WHEN
 * (that's the listener) and does no reporting or asserting.
 *
 * Format: BASE64, not a file path.
 *  + Embedded in the HTML, so the report is one self-contained file you can
 *    email, attach to a ticket, or download from CI with nothing missing.
 *  + No broken images when the report is moved or zipped.
 *  - Report size grows by roughly 100-300 KB per screenshot. Fine here:
 *    screenshots are only taken on failure.
 *
 * No test-name parameter: with base64 there is no file to name. The caption
 * is supplied by the caller when attaching to the report.
 */
public final class ScreenshotUtils {

    private ScreenshotUtils() {
        // static-only: not instantiable
    }

    /**
     * @param driver a live browser session; must not be null. Whether a browser
     *               exists at all is the caller's decision (API tests have none).
     * @return the PNG screenshot as a raw base64 string
     */
    public static String captureAsBase64(WebDriver driver) {
        if (driver == null) {
            throw new IllegalArgumentException("Cannot take a screenshot: driver is null");
        }
        return ((TakesScreenshot) driver).getScreenshotAs(OutputType.BASE64);
    }
}