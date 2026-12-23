package com.kishore.qa.driver;

import com.kishore.qa.constants.FrameworkConstants;
import com.kishore.qa.utils.ConfigReader;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

public class DriverFactory {

    private static final Logger log = LogManager.getLogger(DriverFactory.class);

    // ThreadLocal gives each thread its own browser in parallel runs
    private static final ThreadLocal<WebDriver> driver = new ThreadLocal<>();

    // Start the given browser and store it for the current thread
    public static void initDriver(String browserName) {
        // headless = no browser window, used in GitHub Actions
        boolean headless = Boolean.parseBoolean(ConfigReader.getProperty(FrameworkConstants.HEADLESS_KEY));

        switch (browserName.toLowerCase()) {
            case "chrome":
                setUpDriverBinary(WebDriverManager.chromedriver());
                ChromeOptions chromeOptions = new ChromeOptions();
                chromeOptions.addArguments("--remote-allow-origins=*");
                chromeOptions.addArguments("--disable-notifications");
                chromeOptions.addArguments("--disable-popup-blocking");
                if (headless) {
                    chromeOptions.addArguments("--headless=new", "--window-size=1920,1080", "--disable-dev-shm-usage");
                }
                driver.set(new ChromeDriver(chromeOptions));
                break;

            case "firefox":
                setUpDriverBinary(WebDriverManager.firefoxdriver());
                FirefoxOptions firefoxOptions = new FirefoxOptions();
                if (headless) {
                    firefoxOptions.addArguments("-headless", "--width=1920", "--height=1080");
                }
                driver.set(new FirefoxDriver(firefoxOptions));
                break;

            case "edge":
                setUpDriverBinary(WebDriverManager.edgedriver());
                EdgeOptions edgeOptions = new EdgeOptions();
                if (headless) {
                    edgeOptions.addArguments("--headless=new", "--window-size=1920,1080", "--disable-dev-shm-usage");
                }
                driver.set(new EdgeDriver(edgeOptions));
                break;

            default:
                throw new IllegalArgumentException("Browser '" + browserName
                        + "' is not supported. Please use chrome, firefox or edge");
        }

        if (!headless) {
            driver.get().manage().window().maximize();
        }
        log.info("{} browser launched", browserName);
    }

    // synchronized: parallel threads must not download the driver at the same time
    private static synchronized void setUpDriverBinary(WebDriverManager manager) {
        manager.setup();
    }

    // Get the browser of the current thread (null for API tests)
    public static WebDriver getDriver() {
        return driver.get();
    }

    // Close the browser and clear it from the current thread
    public static void quitDriver() {
        if (driver.get() != null) {
            log.info("Quitting browser");
            driver.get().quit();
            driver.remove();
        }
    }
}
