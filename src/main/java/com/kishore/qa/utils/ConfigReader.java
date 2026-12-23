package com.kishore.qa.utils;

import com.kishore.qa.constants.FrameworkConstants;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

/**
 * Reads a config value. It looks in this order and returns the first value found:
 *   1. Maven command line          -Dbrowser=firefox
 *   2. Environment variable        VALID_EMAIL (GitHub Secrets)
 *   3. config.properties           local file, not pushed to GitHub
 *   4. config.defaults.properties  default settings
 */
public final class ConfigReader {

    private static final Properties defaults = load(FrameworkConstants.DEFAULTS_CONFIG_PATH);
    private static final Properties local = load(FrameworkConstants.CONFIG_PATH);

    private ConfigReader() {
    }

    public static String getProperty(String key) {
        String envName = key.toUpperCase().replace('.', '_');   // valid.email -> VALID_EMAIL

        String value = System.getProperty(key);
        if (isEmpty(value)) {
            value = System.getenv(envName);
        }
        if (isEmpty(value)) {
            value = local.getProperty(key);
        }
        if (isEmpty(value)) {
            value = defaults.getProperty(key);
        }
        if (isEmpty(value)) {
            throw new IllegalStateException("Missing config key '" + key
                    + "'. Add it to config.properties or set the environment variable " + envName);
        }
        return value;
    }

    private static boolean isEmpty(String value) {
        return value == null || value.isBlank();
    }

    private static Properties load(String path) {
        Properties properties = new Properties();
        File file = new File(path);
        if (!file.exists()) {
            return properties;   // normal in GitHub Actions: config.properties is not there
        }
        try (FileInputStream input = new FileInputStream(file)) {
            properties.load(input);
        } catch (IOException e) {
            throw new IllegalStateException("Could not read config file: " + path, e);
        }
        return properties;
    }
}
