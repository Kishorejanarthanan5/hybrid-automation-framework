package com.kishore.qa.api.services;

import com.kishore.qa.api.config.APIConfig;
import com.kishore.qa.constants.APIEndpoints;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import static io.restassured.RestAssured.given;

public class UserAPI {

    // Never log passwords here
    private static final Logger log = LogManager.getLogger(UserAPI.class);

    private static final String DEFAULT_CITY = "Coimbatore";

    public UserAPI() {
        APIConfig.setup();
    }

    public Response createUser(String name, String email, String password) {
        log.info("POST {} name='{}' email='{}'", APIEndpoints.CREATE_ACCOUNT, name, email);
        return userForm(name, email, password, DEFAULT_CITY)
                .when()
                .post(APIEndpoints.CREATE_ACCOUNT);
    }

    public Response updateUser(String email, String password, String name, String city) {
        log.info("PUT {} email='{}' name='{}' city='{}'", APIEndpoints.UPDATE_ACCOUNT, email, name, city);
        return userForm(name, email, password, city)
                .when()
                .put(APIEndpoints.UPDATE_ACCOUNT);
    }

    // Email is not logged: tests call this with the real test account
    public Response getUserByEmail(String email) {
        log.info("GET {}", APIEndpoints.GET_USER_BY_EMAIL);
        return given()
                .queryParam("email", email)
                .when()
                .get(APIEndpoints.GET_USER_BY_EMAIL);
    }

    public Response deleteUser(String email, String password) {
        log.info("DELETE {} email='{}'", APIEndpoints.DELETE_ACCOUNT, email);
        return given()
                .formParam("email", email)
                .formParam("password", password)
                .when()
                .delete(APIEndpoints.DELETE_ACCOUNT);
    }

    // Create and update need the same full form, so it is built in one place
    private RequestSpecification userForm(String name, String email, String password, String city) {
        return given()
                .formParam("name", name)
                .formParam("email", email)
                .formParam("password", password)
                .formParam("title", "Mr")
                .formParam("birth_date", "1")
                .formParam("birth_month", "January")
                .formParam("birth_year", "1990")
                .formParam("firstname", name)
                .formParam("lastname", "Automation")
                .formParam("company", "Test Co")
                .formParam("address1", "1 Test Street")
                .formParam("address2", "Block B")
                .formParam("country", "India")
                .formParam("state", "Tamil Nadu")
                .formParam("city", city)
                .formParam("zipcode", "641001")
                .formParam("mobile_number", "9999999999");
    }
}
