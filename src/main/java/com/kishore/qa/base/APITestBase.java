package com.kishore.qa.base;

import com.kishore.qa.api.config.APIConfig;
import org.testng.annotations.BeforeClass;

// Parent class for API tests. No browser is opened.
public abstract class APITestBase extends BaseTest {

    @BeforeClass(alwaysRun = true)
    public void setUpAPI() {
        APIConfig.setup();
    }
}
