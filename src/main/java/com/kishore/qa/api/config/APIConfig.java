package com.kishore.qa.api.config;

import com.kishore.qa.constants.FrameworkConstants;
import com.kishore.qa.utils.ConfigReader;
import io.restassured.RestAssured;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class APIConfig {

    private static final Logger log = LogManager.getLogger(APIConfig.class);

    private static boolean isInitialized = false;

    private APIConfig() {
    }

    public static void setup() {
        if (!isInitialized) {
            RestAssured.baseURI = ConfigReader.getProperty(FrameworkConstants.API_BASE_URL_KEY);
            isInitialized = true;
            log.info("REST Assured base URI set to {}", RestAssured.baseURI);
        }
    }
}