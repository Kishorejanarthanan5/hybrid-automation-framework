package com.kishore.qa.tests;

import com.kishore.qa.api.services.UserAPI;
import com.kishore.qa.base.UITestBase;
import com.kishore.qa.groups.TestGroups;
import com.kishore.qa.pages.HomePage;
import com.kishore.qa.pages.LoginPage;
import com.kishore.qa.utils.TestDataUtils;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

/**
 * Hybrid test: API for data setup and teardown, UI for the behaviour under test.
 *
 * Extends UITestBase for the browser lifecycle. UserAPI is used directly,
 * because APIConfig.setup() is idempotent, so no second base class is needed.
 *
 * User creation lives inside the @Test so the flow reads top to bottom.
 * The create response is asserted with a "SETUP FAILED" message, so a broken
 * precondition is never mistaken for a login bug.
 */
public class HybridTest extends UITestBase {

    private static final Logger log = LogManager.getLogger(HybridTest.class);

    private static final String PASSWORD = "Hybrid@1234";
    // Single word, no quotes: HomePage builds an XPath with text()='<name>'
    private static final String NAME     = "HybridUser";

    private UserAPI userAPI;
    // null until the API create is attempted. Safe under parallel="methods" only because
    // this class has ONE @Test: a second test would share this field across threads.
    private String createdEmail;

    @BeforeClass(alwaysRun = true)
    public void initApi() {
        userAPI = new UserAPI();   // once per class, not per method
    }

    @Test(description = "User created via API can log in via UI",
          groups = {TestGroups.SMOKE, TestGroups.REGRESSION, TestGroups.HYBRID})
    public void apiCreatedUserCanLoginViaUI() {
        // ---- Step 1-2 (API): create user and fail fast if setup broke ----
        createdEmail = TestDataUtils.uniqueEmail("kishore_hybrid");
        Response createResponse = userAPI.createUser(NAME, createdEmail, PASSWORD);
        JsonPath body = createResponse.jsonPath();

        assertEquals(body.getInt("responseCode"), 201,
                "SETUP FAILED: API user creation did not succeed. Body: " + body.prettify());

        // ---- Step 3-4 (UI): browser already on home page via UITestBase ----
        HomePage homePage = new HomePage(getDriver());
        LoginPage loginPage = new LoginPage(getDriver());

        homePage.clickSignupLogin();
        loginPage.loginAs(createdEmail, PASSWORD);

        // ---- Step 5 (UI): assert with the API-created name, not config ----
        assertTrue(homePage.isUserLoggedIn(NAME),
                "Login failed: 'Logged in as " + NAME + "' not shown for " + createdEmail);
    }

    // ---- Step 6 (API): cleanup ----
    // Subclass @AfterMethod runs BEFORE UITestBase.tearDown(), so the user is
    // deleted first, then the browser quits. alwaysRun covers UI failures.
    @AfterMethod(alwaysRun = true)
    public void deleteCreatedUser() {
        if (createdEmail == null) {
            return;   // create never ran, nothing to clean up
        }
        try {
            Response response = userAPI.deleteUser(createdEmail, PASSWORD);
            int code = response.jsonPath().getInt("responseCode");
            if (code != 200) {
                log.warn("Cleanup failed for {} -> {}", createdEmail, response.asString());
            }
        } catch (Exception e) {
            log.warn("Cleanup threw for {}: {}", createdEmail, e.getMessage());
        } finally {
            createdEmail = null;   // don't leak into the next method if more tests are added
        }
    }
}