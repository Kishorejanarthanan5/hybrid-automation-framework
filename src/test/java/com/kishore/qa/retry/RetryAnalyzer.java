package com.kishore.qa.retry;

import com.kishore.qa.constants.FrameworkConstants;
import com.kishore.qa.utils.ConfigReader;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

/**
 * Re-runs a failed test up to retry.count times (config.properties).
 *
 * Position: retries are for KNOWN environmental flakiness (e.g. the site's
 * ad iframes intercepting clicks). They hide flakiness, so every retry is
 * logged at WARN, and a test that passes only on retry is shown as a
 * WARNING in the report, never as a clean pass. A test that keeps needing
 * retries is a defect to investigate: retries buy time, they don't fix anything.
 *
 * Counter is an INSTANCE field, not static: TestNG creates one analyzer per
 * test method (and one per DataProvider row) and reuses it across that
 * method's attempts (checked in TestNG 7.12 BaseTestMethod). A static counter
 * would be shared by every test, so after the first retries nothing else
 * could retry.
 *
 * Only covers @Test methods. A failing @BeforeMethod is not retried: TestNG
 * skips the test instead.
 *
 * Applied to every test by RetryTransformer. Opt out with @NoRetry.
 */
public class RetryAnalyzer implements IRetryAnalyzer {

    private static final Logger log = LogManager.getLogger(RetryAnalyzer.class);

    private final int maxRetries = readMaxRetries();
    private int retryCount = 0;

    @Override
    public boolean retry(ITestResult result) {
        int failedAttempt = retryCount + 1;

        if (retryCount < maxRetries) {
            retryCount++;
            log.warn("RETRY: attempt {} of {} failed for {}, running it again. Cause: {}",
                    failedAttempt, getMaxAttempts(), testName(result), firstLine(result.getThrowable()));
            return true;
        }

        if (maxRetries > 0) {
            log.warn("NO RETRIES LEFT: attempt {} of {} failed for {}",
                    failedAttempt, getMaxAttempts(), testName(result));
        }
        return false;
    }

    /** Retries used so far. 0 means the test passed or failed on its first attempt. */
    public int getRetryCount() {
        return retryCount;
    }

    /** First attempt plus retries, e.g. retry.count=2 means 3 attempts. */
    public int getMaxAttempts() {
        return maxRetries + 1;
    }

    // ===== Helpers =====

    private static int readMaxRetries() {
        String raw = ConfigReader.getProperty(FrameworkConstants.RETRY_COUNT_KEY).trim();
        try {
            int value = Integer.parseInt(raw);
            if (value < 0) {
                throw new NumberFormatException();
            }
            return value;
        } catch (NumberFormatException e) {
            throw new IllegalStateException("retry.count must be a whole number >= 0, got: '" + raw + "'");
        }
    }

    // Class.method, plus the DataProvider scenario label (last parameter) if any
    private static String testName(ITestResult result) {
        String name = result.getTestClass().getRealClass().getSimpleName()
                + "." + result.getMethod().getMethodName();
        Object[] params = result.getParameters();
        if (params != null && params.length > 0) {
            name += " [" + params[params.length - 1] + "]";
        }
        return name;
    }

    // Selenium exception messages run to many lines (build info, capabilities): keep the log line short
    private static String firstLine(Throwable t) {
        if (t == null || t.getMessage() == null) {
            return t == null ? "unknown" : t.getClass().getSimpleName();
        }
        return t.getMessage().lines().findFirst().orElse("").trim();
    }
}
