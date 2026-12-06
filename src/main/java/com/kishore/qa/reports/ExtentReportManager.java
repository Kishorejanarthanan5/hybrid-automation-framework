package com.kishore.qa.reports;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import com.kishore.qa.constants.FrameworkConstants;
import com.kishore.qa.utils.ConfigReader;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Owns the single ExtentReports instance for a suite run.
 * ExtentReports = the report itself: one per run, shared by every test.
 * (Per-test nodes are ExtentTest objects: see ExtentTestManager.)

 * Lifecycle: BaseTest @BeforeSuite calls initReport(), @AfterSuite calls
 * flushReport(). Without flush() no HTML is written, and Extent does not
 * throw: it only logs. Hence the console lines here, so a missing report is
 * visible in the run output.

 * Methods are synchronized so the shared instance is created once and seen
 * by every thread once parallel execution is enabled.
 */
public final class ExtentReportManager {

    private static final String REPORT_NAME = "Hybrid Automation Framework - Test Results";
    private static final String DOCUMENT_TITLE = "Automation Report";
    private static final String DISPLAY_TIMESTAMP_FORMAT = "dd MMM yyyy HH:mm:ss";

    private static final Logger log = LogManager.getLogger(ExtentReportManager.class);

    private static ExtentReports extent;
    private static String reportFilePath;

    private ExtentReportManager() {
        // static-only: not instantiable
    }

    /** Creates and configures the report. Idempotent: later calls do nothing. */
    public static synchronized void initReport() {
        if (extent != null) {
            return;
        }

        reportFilePath = buildReportFilePath();

        // Spark = the HTML reporter. Creates the reports/ folder itself if missing.
        ExtentSparkReporter spark = new ExtentSparkReporter(reportFilePath);
        spark.config().setReportName(REPORT_NAME);
        spark.config().setDocumentTitle(DOCUMENT_TITLE);
        spark.config().setTheme(Theme.STANDARD);
        spark.config().setTimeStampFormat(DISPLAY_TIMESTAMP_FORMAT);
        spark.config().setEncoding("UTF-8");

        extent = new ExtentReports();
        extent.attachReporter(spark);

        // Environment panel on the dashboard: shows WHAT the run was against
        extent.setSystemInfo("OS", System.getProperty("os.name"));
        extent.setSystemInfo("Java", System.getProperty("java.version"));
        // Only the DEFAULT now: a suite parameter can override it per <test> block.
        // Each node shows the browser it actually ran on (TestListener).
        extent.setSystemInfo("Default browser (config)", ConfigReader.getProperty(FrameworkConstants.BROWSER_KEY));
        extent.setSystemInfo("Headless", ConfigReader.getProperty(FrameworkConstants.HEADLESS_KEY));
        extent.setSystemInfo("UI URL", ConfigReader.getProperty(FrameworkConstants.URL_KEY));
        extent.setSystemInfo("API Base URL", ConfigReader.getProperty(FrameworkConstants.API_BASE_URL_KEY));

        log.info("Extent report initialised: {}", reportFilePath);
    }

    /** The shared report. Day 16's listener uses this to create test nodes. */
    public static synchronized ExtentReports getReport() {
        if (extent == null) {
            throw new IllegalStateException(
                    "ExtentReports not initialised. initReport() runs in BaseTest @BeforeSuite.");
        }
        return extent;
    }

    /**
     * Creates a test node in the shared report. Synchronized because
     * ExtentReports.createTest itself is not, and several threads will call
     * this at once when parallel execution is enabled.
     */
    public static synchronized ExtentTest createTest(String name, String description) {
        return getReport().createTest(name, description);
    }

    /** Writes the HTML file. Safe to call more than once. */
    public static synchronized void flushReport() {
        if (extent == null) {
            log.warn("Extent flush skipped: report was never initialised");
            return;
        }
        extent.flush();
        log.info("Extent report written: {}", reportFilePath);
    }

    // e.g. <project>/reports/report_2026-11-30_08-15-22.html
    private static String buildReportFilePath() {
        String reportDir = ConfigReader.getProperty(FrameworkConstants.REPORT_PATH_KEY);
        String timestamp = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern(FrameworkConstants.REPORT_TIMESTAMP_PATTERN));
        String fileName = FrameworkConstants.REPORT_FILE_PREFIX + timestamp + ".html";

        return Paths.get(System.getProperty("user.dir"), reportDir, fileName).toString();
    }
}