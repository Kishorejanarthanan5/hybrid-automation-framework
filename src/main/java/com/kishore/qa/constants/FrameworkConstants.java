package com.kishore.qa.constants;

public final class FrameworkConstants {

    // Private constructor to prevent instantiation
    private FrameworkConstants() {}

    // ===== File Paths =====
    // Optional, gitignored: local secrets and overrides
    public static final String CONFIG_PATH =
            System.getProperty("user.dir") + "/src/main/resources/config.properties";
    // Required, committed: non-secret defaults
    public static final String DEFAULTS_CONFIG_PATH =
            System.getProperty("user.dir") + "/src/main/resources/config.defaults.properties";

    // ===== Config Keys =====
    public static final String BROWSER_KEY = "browser";
    public static final String HEADLESS_KEY = "headless";
    public static final String URL_KEY = "url";
    public static final String IMPLICIT_WAIT_KEY = "implicit.wait";
    public static final String EXPLICIT_WAIT_KEY = "explicit.wait";
    public static final String API_BASE_URL_KEY = "api.baseUrl";
    public static final String REPORT_PATH_KEY = "report.path";
    public static final String RETRY_COUNT_KEY = "retry.count";

    // ===== Reporting =====
    public static final String REPORT_FILE_PREFIX = "report_";
    // No colons: they are illegal in Windows file names
    public static final String REPORT_TIMESTAMP_PATTERN = "yyyy-MM-dd_HH-mm-ss";

    // ===== Default Values =====
    public static final int DEFAULT_EXPLICIT_WAIT = 10;
}