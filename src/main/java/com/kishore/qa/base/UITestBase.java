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

    /**
     * Browser: a <parameter name="browser"> in the suite file wins (the
     * cross-browser suite sets one per <test> block). Without one, e.g. in the
     * default testng.xml, config.properties decides.
     *
     * Why @Optional with NO value instead of @Optional("chrome"): TestNG then
     * passes null, and config.properties stays the single source of the default.
     * A hardcoded "chrome" here would silently ignore browser=firefox in config.
     */
    // alwaysRun: with group filtering (-Dgroups=smoke) TestNG skips setup/teardown
    // methods that aren't in the selected group, so the tests would get no browser
    @Parameters("browser")
    @BeforeMethod(alwaysRun = true)
    public void setUp(@Optional String browserParam) {

        String browser = (browserParam != null && !browserParam.isBlank())
                ? browserParam
                : ConfigReader.getProperty(FrameworkConstants.BROWSER_KEY);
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

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        DriverFactory.quitDriver();
    }

    /** This thread's browser. Always use this in tests, never cache it in a field. */
    protected WebDriver getDriver() {
        return DriverFactory.getDriver();
    }
}