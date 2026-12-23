package com.kishore.qa.tests;

import com.kishore.qa.api.services.UserAPI;
import com.kishore.qa.base.UITestBase;
import com.kishore.qa.groups.TestGroups;
import com.kishore.qa.pages.HomePage;
import com.kishore.qa.pages.LoginPage;
import com.kishore.qa.retry.RetryAnalyzer;
import com.kishore.qa.utils.TestDataUtils;
import io.restassured.response.Response;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

// Create a user with the API, log in with that user in the UI, then delete it with the API
public class HybridTest extends UITestBase {

    private static final Logger log = LogManager.getLogger(HybridTest.class);

    private static final String NAME = "HybridUser";
    private static final String PASSWORD = "Hybrid@1234";

    private UserAPI userAPI;
    private String createdEmail;

    @BeforeClass(alwaysRun = true)
    public void initApi() {
        userAPI = new UserAPI();
    }

    @Test(groups = {TestGroups.SMOKE, TestGroups.REGRESSION, TestGroups.HYBRID},
            retryAnalyzer = RetryAnalyzer.class)
    public void apiCreatedUserCanLoginViaUI() {
        // API: create the user
        createdEmail = TestDataUtils.uniqueEmail("kishore_hybrid");
        Response response = userAPI.createUser(NAME, createdEmail, PASSWORD);
        assertEquals(response.jsonPath().getInt("responseCode"), 201,
                "SETUP FAILED: user was not created. Response: " + response.asString());

        // UI: log in with the same user
        HomePage homePage = new HomePage(getDriver());
        LoginPage loginPage = new LoginPage(getDriver());
        homePage.clickSignupLogin();
        loginPage.loginAs(createdEmail, PASSWORD);

        assertTrue(homePage.isUserLoggedIn(NAME), "Login failed for the user created by API");
    }

    // API: delete the user, even if the test failed. Runs before the browser closes.
    @AfterMethod(alwaysRun = true)
    public void deleteCreatedUser() {
        if (createdEmail == null) {
            return;
        }
        try {
            Response response = userAPI.deleteUser(createdEmail, PASSWORD);
            if (response.jsonPath().getInt("responseCode") != 200) {
                log.warn("User not deleted: {}", createdEmail);
            }
        } catch (Exception e) {
            log.warn("User not deleted: {} ({})", createdEmail, e.getMessage());
        }
        createdEmail = null;
    }
}
