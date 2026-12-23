package com.kishore.qa.tests;

import com.kishore.qa.api.services.UserAPI;
import com.kishore.qa.base.APITestBase;
import com.kishore.qa.groups.TestGroups;
import com.kishore.qa.utils.ConfigReader;
import com.kishore.qa.utils.TestDataUtils;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

public class UserAPITest extends APITestBase {

    private static final Logger log = LogManager.getLogger(UserAPITest.class);

    private static final String PASSWORD = "Test@1234";

    private UserAPI userAPI;
    private String createdEmail;   // used only by testCreateUser and its cleanup

    @BeforeClass(alwaysRun = true)
    public void setUp() {
        userAPI = new UserAPI();
    }

    @Test(groups = {TestGroups.REGRESSION, TestGroups.API})
    public void testCreateUser() {
        createdEmail = TestDataUtils.uniqueEmail();

        Response response = userAPI.createUser("Kishore", createdEmail, PASSWORD);

        // This API returns HTTP 200 even for errors, so also check responseCode in the body
        assertEquals(response.getStatusCode(), 200, "HTTP status");
        JsonPath body = new JsonPath(response.asString());
        assertEquals(body.getInt("responseCode"), 201, "API responseCode");
        assertEquals(body.getString("message"), "User created!", "API message");
    }

    @Test(groups = {TestGroups.REGRESSION, TestGroups.API})
    public void testGetUserByEmail() {
        String email = ConfigReader.getProperty("valid.email");

        Response response = userAPI.getUserByEmail(email);

        assertEquals(response.getStatusCode(), 200, "HTTP status");
        JsonPath body = new JsonPath(response.asString());
        assertEquals(body.getInt("responseCode"), 200, "API responseCode");
        // assertTrue, not assertEquals: a failure must not print the real email in the report
        assertTrue(email.equals(body.getString("user.email")), "API returned a different email");
    }

    @AfterClass(alwaysRun = true)
    public void deleteCreatedUser() {
        if (createdEmail == null) {
            return;
        }
        Response response = userAPI.deleteUser(createdEmail, PASSWORD);
        if (response.jsonPath().getInt("responseCode") != 200) {
            log.warn("User not deleted: {}", createdEmail);
        }
    }
}
