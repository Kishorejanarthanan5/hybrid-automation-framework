package com.kishore.qa.retry;

import com.kishore.qa.constants.FrameworkConstants;
import com.kishore.qa.utils.ConfigReader;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

// Runs a failed test again. Used only on UI and hybrid tests, where ads and
// slow page loads can fail a test. The number of retries is retry.count in config.
public class RetryAnalyzer implements IRetryAnalyzer {

    private static final Logger log = LogManager.getLogger(RetryAnalyzer.class);

    private final int maxRetries = Integer.parseInt(ConfigReader.getProperty(FrameworkConstants.RETRY_COUNT_KEY));
    private int retryCount = 0;

    @Override
    public boolean retry(ITestResult result) {
        if (retryCount < maxRetries) {
            retryCount++;
            log.warn("{} failed. Retry {} of {}", result.getMethod().getMethodName(), retryCount, maxRetries);
            return true;
        }
        return false;
    }
}
