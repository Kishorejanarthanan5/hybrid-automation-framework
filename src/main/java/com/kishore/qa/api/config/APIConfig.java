package com.kishore.qa.api.config;

import com.kishore.qa.constants.FrameworkConstants;
import com.kishore.qa.utils.ConfigReader;
import io.restassured.RestAssured;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

// Sets the REST Assured base URL once for all API calls
public final class APIConfig {

    private static final Logger log = LogManager.getLogger(APIConfig.class);

    private static boolean isInitialized = false;

    private APIConfig() {
    }

    // synchronized: parallel tests can call this at the same time
    public static synchronized void setup() {
        if (!isInitialized) {
            RestAssured.baseURI = ConfigReader.getProperty(FrameworkConstants.API_BASE_URL_KEY);
            isInitialized = true;
            log.info("REST Assured base URI set to {}", RestAssured.baseURI);
        }
    }
}
