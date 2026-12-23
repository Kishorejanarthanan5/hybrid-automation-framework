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

// Creates the HTML report. One report per run, shared by all tests.
// Methods are synchronized because tests run in parallel.
public final class ExtentReportManager {

    private static final Logger log = LogManager.getLogger(ExtentReportManager.class);

    private static ExtentReports extent;
    private static String reportFilePath;

    private ExtentReportManager() {
    }

    public static synchronized void initReport() {
        if (extent != null) {
            return;
        }
        reportFilePath = buildReportFilePath();

        ExtentSparkReporter spark = new ExtentSparkReporter(reportFilePath);
        spark.config().setReportName("Hybrid Automation Framework - Test Results");
        spark.config().setDocumentTitle("Automation Report");
        spark.config().setTheme(Theme.STANDARD);

        extent = new ExtentReports();
        extent.attachReporter(spark);
        extent.setSystemInfo("OS", System.getProperty("os.name"));
        extent.setSystemInfo("Java", System.getProperty("java.version"));
        extent.setSystemInfo("Default browser", ConfigReader.getProperty(FrameworkConstants.BROWSER_KEY));
        extent.setSystemInfo("UI URL", ConfigReader.getProperty(FrameworkConstants.URL_KEY));
        extent.setSystemInfo("API Base URL", ConfigReader.getProperty(FrameworkConstants.API_BASE_URL_KEY));

        log.info("Extent report started: {}", reportFilePath);
    }

    public static synchronized ExtentTest createTest(String name) {
        return extent.createTest(name);
    }

    // The HTML file is written only when flush() is called
    public static synchronized void flushReport() {
        if (extent != null) {
            extent.flush();
            log.info("Extent report saved: {}", reportFilePath);
        }
    }

    // Example: reports/report_2026-11-30_08-15-22.html
    private static String buildReportFilePath() {
        String folder = ConfigReader.getProperty(FrameworkConstants.REPORT_PATH_KEY);
        String timestamp = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern(FrameworkConstants.REPORT_TIMESTAMP_PATTERN));
        String fileName = FrameworkConstants.REPORT_FILE_PREFIX + timestamp + ".html";
        return Paths.get(System.getProperty("user.dir"), folder, fileName).toString();
    }
}
