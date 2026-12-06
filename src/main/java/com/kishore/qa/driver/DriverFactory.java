package com.kishore.qa.driver;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.firefox.FirefoxDriver;

public class DriverFactory {

    private static final Logger log = LogManager.getLogger(DriverFactory.class);

    // ThreadLocal ensures each thread gets its own WebDriver instance for parallel execution
    private static ThreadLocal<WebDriver> driver = new ThreadLocal<>();

    // Initialize WebDriver based on the given browser name
    /**
     * Resolves/downloads the driver binary, ONE thread at a time. Under parallel
     * execution several threads called WebDriverManager.setup() at once and raced
     * on the same cache files (Day 20 cross-browser run: "There was an error
     * managing geckodriver ... trying again"). It recovered from the cache that
     * time, but on a machine with an empty cache it can fail outright.
     * Only this quick step is serialized; the browsers still start in parallel.
     */
    private static synchronized void setUpDriverBinary(WebDriverManager manager) {
        manager.setup();
    }

    public static void initDriver(String browserName) {
        switch (browserName.toLowerCase()) {
            case "chrome":
                setUpDriverBinary(WebDriverManager.chromedriver());
                ChromeOptions options = new ChromeOptions(); // Configure Chrome startup settings
                options.addArguments("--remote-allow-origins=*"); // Handle cross-origin issues in newer Chrome versions
                options.addArguments("--disable-notifications"); // Disable browser notifications
                options.addArguments("--disable-popup-blocking");// Disable popup blocking (prevents unexpected modal behavior issues)
                driver.set(new ChromeDriver(options)); // Create and store ChromeDriver for current thread
                break;

            case "firefox":
                setUpDriverBinary(WebDriverManager.firefoxdriver());
                driver.set(new FirefoxDriver()); // Create and store FirefoxDriver for current thread
                break;

            case "edge":
                setUpDriverBinary(WebDriverManager.edgedriver());
                driver.set(new EdgeDriver()); // Create and store EdgeDriver for current thread
                break;

            default:
                throw new IllegalArgumentException("Browser name: " + browserName + " Not supported. Please use Chrome, Edge or Firefox");
        }
        // Every browser gets the SAME window state. Before, only Chrome was
        // maximized: Firefox/Edge opened smaller, which changes the page layout and
        // where ads sit, so cross-browser failures would be about window size, not
        // the browser.
        driver.get().manage().window().maximize();

        log.info("{} browser launched", browserName.toLowerCase());
    }

    // Get WebDriver instance for the current thread
    public static WebDriver getDriver() {
        return driver.get();
    }

    // Quit browser and remove WebDriver instance from ThreadLocal
    public static void quitDriver() {
        if (driver.get() != null) {
            log.info("Quitting browser");
            driver.get().quit(); // Close browser session
            driver.remove(); // Clean up ThreadLocal to avoid memory leaks
        }
    }

}