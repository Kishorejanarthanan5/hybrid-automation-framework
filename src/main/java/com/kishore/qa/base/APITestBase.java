package com.kishore.qa.base;

import com.kishore.qa.api.config.APIConfig;
import org.testng.annotations.BeforeClass;

/**
 * Parent for API tests. No browser, no driver — just REST Assured setup.
 *
 * alwaysRun = true so setup still fires when dependent tests in the class
 * would otherwise be skipped.
 */
public abstract class APITestBase extends BaseTest {

    @BeforeClass(alwaysRun = true)
    public void setUpAPI() {
        APIConfig.setup();
    }
}