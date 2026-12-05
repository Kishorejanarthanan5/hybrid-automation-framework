package com.kishore.qa.api.config;

import com.kishore.qa.constants.FrameworkConstants;
import com.kishore.qa.utils.ConfigReader;
import io.restassured.RestAssured;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * One-time REST Assured setup, called from every API service constructor.
 *
 * synchronized, because under parallel execution two threads can call setup()
 * at once. Setting the URI twice would be harmless (same value). The real
 * risk is VISIBILITY: without synchronization, thread B can see
 * isInitialized == true but still see the OLD RestAssured.baseURI
 * (localhost), skip setup, and send its requests to the wrong host. The lock
 * guarantees that whoever finds isInitialized true also sees the base URI
 * that was written before it.
 */
public final class APIConfig {

    private static final Logger log = LogManager.getLogger(APIConfig.class);

    private static boolean isInitialized = false;

    private APIConfig() {
    }

    public static synchronized void setup() {
        if (!isInitialized) {
            RestAssured.baseURI = ConfigReader.getProperty(FrameworkConstants.API_BASE_URL_KEY);
            isInitialized = true;
            log.info("REST Assured base URI set to {}", RestAssured.baseURI);
        }
    }
}