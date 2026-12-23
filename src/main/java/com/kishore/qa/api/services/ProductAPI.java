package com.kishore.qa.api.services;

import com.kishore.qa.api.config.APIConfig;
import com.kishore.qa.constants.APIEndpoints;
import io.restassured.response.Response;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import static io.restassured.RestAssured.given;

public class ProductAPI {

    private static final Logger log = LogManager.getLogger(ProductAPI.class);

    public ProductAPI() {
        APIConfig.setup();
    }

    public Response getAllProducts() {
        log.info("GET {}", APIEndpoints.GET_ALL_PRODUCTS);
        return given()
                .when()
                .get(APIEndpoints.GET_ALL_PRODUCTS);
    }

    public Response searchProduct(String productName) {
        log.info("POST {} search_product='{}'", APIEndpoints.SEARCH_PRODUCT, productName);
        return given()
                .formParam("search_product", productName)
                .when()
                .post(APIEndpoints.SEARCH_PRODUCT);
    }
}
