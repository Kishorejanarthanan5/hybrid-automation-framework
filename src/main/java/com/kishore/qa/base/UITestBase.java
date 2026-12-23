package com.kishore.qa.base;

import com.kishore.qa.constants.FrameworkConstants;
import com.kishore.qa.driver.DriverFactory;
import com.kishore.qa.utils.ConfigReader;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Optional;
import org.testng.annotations.Parameters;

import java.time.Duration;

// Parent class for UI tests: opens a browser before each test and closes it after
public abstract class UITestBase extends BaseTest {

    private static final Logger log = LogManager.getLogger(UITestBase.class);

    // Browser comes from the TestNG xml if it is set there, otherwise from config.
    // alwaysRun: needed so this also runs with -Dgroups=smoke
    @Parameters("browser")
    @BeforeMethod(alwaysRun = true)
    public void setUp(@Optional String browserParam) {
        String browser = browserParam;
        if (browser == null || browser.isBlank()) {
            browser = ConfigReader.getProperty(FrameworkConstants.BROWSER_KEY);
        }
        String url = ConfigReader.getProperty(FrameworkConstants.URL_KEY);
        int waitTime = Integer.parseInt(ConfigReader.getProperty(FrameworkConstants.IMPLICIT_WAIT_KEY));

        DriverFactory.initDriver(browser);
        WebDriver driver = DriverFactory.getDriver();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(waitTime));

        log.info("Navigating to {}", url);
        driver.get(url);
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        DriverFactory.quitDriver();
    }

    // No WebDriver field here: tests run in parallel and would share it
    protected WebDriver getDriver() {
        return DriverFactory.getDriver();
    }
}
