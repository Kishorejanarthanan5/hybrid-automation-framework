package com.kishore.qa.driver;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import com.kishore.qa.constants.FrameworkConstants;
import com.kishore.qa.utils.ConfigReader;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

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

    /**
     * Headless comes from config (default false; CI sets HEADLESS=true), never
     * hardcoded: local runs stay visible, CI runs without a display.
     *
     * Headless flags:
     *  - --headless=new: the current Chrome/Edge headless mode (plain --headless
     *    is the old, deprecated implementation).
     *  - A fixed 1920x1080 window instead of maximize(): there is no screen to
     *    maximize to, and a fixed size makes CI runs reproducible.
     *  - --disable-dev-shm-usage: Chrome keeps shared memory in /dev/shm. In
     *    Docker containers that is only 64 MB by default and Chrome crashes when
     *    it fills up; this moves it to /tmp. Harmless where /dev/shm is large.
     *  - NOT --no-sandbox: it switches off Chrome's process sandbox (a security
     *    layer). It's only needed when Chrome runs as root, e.g. in Docker.
     *    GitHub's ubuntu runners are full VMs running as a non-root user, so the
     *    sandbox works there. Add it only if a CI run fails with
     *    "No usable sandbox" or "DevToolsActivePort file doesn't exist".
     */
    public static void initDriver(String browserName) {
        boolean headless = Boolean.parseBoolean(ConfigReader.getProperty(FrameworkConstants.HEADLESS_KEY));

        switch (browserName.toLowerCase()) {
            case "chrome":
                setUpDriverBinary(WebDriverManager.chromedriver());
                ChromeOptions options = new ChromeOptions(); // Configure Chrome startup settings
                options.addArguments("--remote-allow-origins=*"); // Handle cross-origin issues in newer Chrome versions
                options.addArguments("--disable-notifications"); // Disable browser notifications
                options.addArguments("--disable-popup-blocking");// Disable popup blocking (prevents unexpected modal behavior issues)
                if (headless) {
                    options.addArguments("--headless=new", "--window-size=1920,1080", "--disable-dev-shm-usage");
                }
                driver.set(new ChromeDriver(options)); // Create and store ChromeDriver for current thread
                break;

            case "firefox":
                setUpDriverBinary(WebDriverManager.firefoxdriver());
                FirefoxOptions firefoxOptions = new FirefoxOptions();
                if (headless) {
                    firefoxOptions.addArguments("-headless", "--width=1920", "--height=1080");
                }
                driver.set(new FirefoxDriver(firefoxOptions)); // Create and store FirefoxDriver for current thread
                break;

            case "edge":
                setUpDriverBinary(WebDriverManager.edgedriver());
                EdgeOptions edgeOptions = new EdgeOptions();
                if (headless) {
                    edgeOptions.addArguments("--headless=new", "--window-size=1920,1080", "--disable-dev-shm-usage");
                }
                driver.set(new EdgeDriver(edgeOptions)); // Create and store EdgeDriver for current thread
                break;

            default:
                throw new IllegalArgumentException("Browser name: " + browserName + " Not supported. Please use Chrome, Edge or Firefox");
        }
        // Every browser gets the SAME window state. Before, only Chrome was
        // maximized: Firefox/Edge opened smaller, which changes the page layout and
        // where ads sit, so cross-browser failures would be about window size, not
        // the browser.
        // Headless already has a fixed window size (see above)
        if (!headless) {
            driver.get().manage().window().maximize();
        }

        log.info("{} browser launched{}", browserName.toLowerCase(), headless ? " (headless)" : "");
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