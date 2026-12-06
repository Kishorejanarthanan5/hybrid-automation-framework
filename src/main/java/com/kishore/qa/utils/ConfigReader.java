package com.kishore.qa.utils;

import com.kishore.qa.constants.FrameworkConstants;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Properties;

/**
 * Layered configuration. For each key, the first source that has a non-blank
 * value wins:
 *
 *   1. JVM system property      -Dvalid.email=...        (one-off overrides)
 *   2. Environment variable      VALID_EMAIL=...          (CI: GitHub Secrets)
 *   3. config.properties         gitignored, OPTIONAL     (local secrets/overrides)
 *   4. config.defaults.properties  committed              (non-secret defaults)
 *
 * Env var name = key upper-cased with dots as underscores:
 *   valid.email -> VALID_EMAIL, api.baseUrl -> API_BASEURL, headless -> HEADLESS
 *
 * Still fails fast: a key found in no source throws immediately, naming all
 * three places it can be set. Secrets (valid.*) are deliberately NOT in the
 * defaults file, so a missing secret fails at the first lookup instead of a
 * test logging in with a placeholder.
 *
 * Blank counts as missing. In GitHub Actions, ${{ secrets.X }} for a secret that
 * doesn't exist becomes an EMPTY string, not "unset": without this rule the
 * framework would silently use "" as the password.
 */
public final class ConfigReader {

    private static final Logger log = LogManager.getLogger(ConfigReader.class);

    // Class loading runs these once, thread-safely (JVM class initialization)
    private static final Properties defaults = load(FrameworkConstants.DEFAULTS_CONFIG_PATH, true);
    private static final Properties local = load(FrameworkConstants.CONFIG_PATH, false);

    private ConfigReader() {
        // static-only: not instantiable
    }

    public static String getProperty(String key) {
        String value = System.getProperty(key);
        if (isBlank(value)) {
            value = System.getenv(toEnvName(key));
        }
        if (isBlank(value)) {
            value = local.getProperty(key);
        }
        if (isBlank(value)) {
            value = defaults.getProperty(key);
        }
        if (isBlank(value)) {
            throw new IllegalStateException("Missing config key '" + key + "'. Set it in "
                    + "src/main/resources/config.properties (local), as environment variable "
                    + toEnvName(key) + " (CI), or with -D" + key + "=...");
        }
        return value;
    }

    /** valid.email -> VALID_EMAIL */
    static String toEnvName(String key) {
        return key.toUpperCase(Locale.ROOT).replace('.', '_');
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private static Properties load(String path, boolean required) {
        Properties props = new Properties();
        Path file = Path.of(path);
        if (!Files.exists(file)) {
            if (required) {
                throw new IllegalStateException("Required config file not found: " + path);
            }
            // Normal in CI: values come from environment variables instead
            log.info("No local config file at {}: using environment variables and defaults", path);
            return props;
        }
        try (FileInputStream fis = new FileInputStream(file.toFile())) {
            props.load(fis);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to read config file: " + path, e);
        }
        return props;
    }
}
