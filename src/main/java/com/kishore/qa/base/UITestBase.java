package com.kishore.qa.base;

import com.kishore.qa.constants.FrameworkConstants;
import com.kishore.qa.driver.DriverFactory;
import com.kishore.qa.utils.ConfigReader;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import java.time.Duration;

/**
 * Parent for UI tests. Owns the full browser lifecycle — one driver per
 * test method, torn down after each.
 *
 * No WebDriver instance field. TestNG creates ONE instance per test class and
 * all its methods share it. Under parallel="methods", a field written in
 * @BeforeMethod by thread A is overwritten by thread B, and test A ends up
 * driving test B's browser. getDriver() reads DriverFactory's ThreadLocal,
 * so each thread always gets its own browser.
 */
public abstract class UITestBase extends BaseTest {

    private static final Logger log = LogManager.getLogger(UITestBase.class);

    @BeforeMethod
    public void setUp() {

        String browser = ConfigReader.getProperty(FrameworkConstants.BROWSER_KEY);
        String url = ConfigReader.getProperty(FrameworkConstants.URL_KEY);

        int waitTime = Integer.parseInt(
                ConfigReader.getProperty(FrameworkConstants.IMPLICIT_WAIT_KEY)
        );

        DriverFactory.initDriver(browser);
        WebDriver driver = DriverFactory.getDriver();

        log.info("Navigating to {}", url);
        driver.get(url);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(waitTime));
    }

    @AfterMethod
    public void tearDown() {
        DriverFactory.quitDriver();
    }

    /** This thread's browser. Always use this in tests, never cache it in a field. */
    protected WebDriver getDriver() {
        return DriverFactory.getDriver();
    }
}