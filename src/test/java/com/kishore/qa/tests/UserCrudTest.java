package com.kishore.qa.tests;

import com.kishore.qa.api.services.UserAPI;
import com.kishore.qa.base.APITestBase;
import com.kishore.qa.groups.TestGroups;
import com.kishore.qa.utils.TestDataUtils;
import io.restassured.path.json.JsonPath;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;

// Create -> read -> update -> read -> delete -> read, all on the same user.
// After every change the user is read again, to check it was really saved.
// singleThreaded: the steps share one user, so they must run in order on one thread.
// No retry here: creating or deleting the same user twice would fail.
@Test(singleThreaded = true, groups = {TestGroups.REGRESSION, TestGroups.API})
public class UserCrudTest extends APITestBase {

    private static final Logger log = LogManager.getLogger(UserCrudTest.class);

    private static final String PASSWORD = "Test@1234";
    private static final String NAME = "Kishore CRUD";
    private static final String CITY = "Coimbatore";
    private static final String UPDATED_NAME = "Kishore Updated";
    private static final String UPDATED_CITY = "Chennai";

    private UserAPI userAPI;
    private String email;
    private boolean userDeleted = false;

    @BeforeClass(alwaysRun = true)
    public void setUp() {
        userAPI = new UserAPI();
        email = TestDataUtils.uniqueEmail("kishore_crud");
    }

    @Test
    public void createUser() {
        JsonPath body = userAPI.createUser(NAME, email, PASSWORD).jsonPath();

        assertEquals(body.getInt("responseCode"), 201, "Create responseCode");
        assertEquals(body.getString("message"), "User created!", "Create message");
    }

    @Test(dependsOnMethods = "createUser")
    public void getUserAfterCreate() {
        JsonPath body = userAPI.getUserByEmail(email).jsonPath();

        assertEquals(body.getInt("responseCode"), 200, "Get responseCode");
        assertEquals(body.getString("user.email"), email, "Email");
        assertEquals(body.getString("user.city"), CITY, "City");
    }

    @Test(dependsOnMethods = "getUserAfterCreate")
    public void updateUser() {
        JsonPath body = userAPI.updateUser(email, PASSWORD, UPDATED_NAME, UPDATED_CITY).jsonPath();

        assertEquals(body.getInt("responseCode"), 200, "Update responseCode");
        assertEquals(body.getString("message"), "User updated!", "Update message");
    }

    @Test(dependsOnMethods = "updateUser")
    public void verifyUpdatePersisted() {
        JsonPath body = userAPI.getUserByEmail(email).jsonPath();

        assertEquals(body.getInt("responseCode"), 200, "Get responseCode");
        assertEquals(body.getString("user.name"), UPDATED_NAME, "Name was not updated");
        assertEquals(body.getString("user.city"), UPDATED_CITY, "City was not updated");
    }

    @Test(dependsOnMethods = "verifyUpdatePersisted")
    public void deleteUser() {
        JsonPath body = userAPI.deleteUser(email, PASSWORD).jsonPath();

        assertEquals(body.getInt("responseCode"), 200, "Delete responseCode");
        assertEquals(body.getString("message"), "Account deleted!", "Delete message");
        userDeleted = true;
    }

    @Test(dependsOnMethods = "deleteUser")
    public void verifyUserGone() {
        JsonPath body = userAPI.getUserByEmail(email).jsonPath();

        assertEquals(body.getInt("responseCode"), 404, "Deleted user still exists");
    }

    // Delete the user if the chain stopped before the delete step
    @AfterClass(alwaysRun = true)
    public void cleanUp() {
        if (userDeleted) {
            return;
        }
        try {
            userAPI.deleteUser(email, PASSWORD);
        } catch (Exception e) {
            log.warn("User not deleted: {} ({})", email, e.getMessage());
        }
    }
}
