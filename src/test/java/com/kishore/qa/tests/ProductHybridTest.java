package com.kishore.qa.tests;

import com.kishore.qa.api.services.ProductAPI;
import com.kishore.qa.base.UITestBase;
import com.kishore.qa.groups.TestGroups;
import com.kishore.qa.pages.HomePage;
import com.kishore.qa.pages.ProductsPage;
import com.kishore.qa.retry.RetryAnalyzer;
import io.restassured.response.Response;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.util.List;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;

// Search the same product in the API and the UI, and compare the number of results
public class ProductHybridTest extends UITestBase {

    private static final String SEARCH_TERM = "dress";

    private ProductAPI productAPI;

    @BeforeClass(alwaysRun = true)
    public void initApi() {
        productAPI = new ProductAPI();
    }

    @Test(groups = {TestGroups.REGRESSION, TestGroups.HYBRID}, retryAnalyzer = RetryAnalyzer.class)
    public void uiSearchCountMatchesApiSearchCount() {
        // API: get the expected products
        Response response = productAPI.searchProduct(SEARCH_TERM);
        assertEquals(response.getStatusCode(), 200, "SETUP FAILED: API search");
        List<String> apiNames = response.jsonPath().getList("products.name");
        assertFalse(apiNames.isEmpty(), "SETUP FAILED: API returned no products");

        // UI: search the same product
        HomePage homePage = new HomePage(getDriver());
        ProductsPage productsPage = new ProductsPage(getDriver());
        homePage.clickProducts();
        productsPage.searchProduct(SEARCH_TERM);
        List<String> uiNames = productsPage.getDisplayedProductNames();

        assertEquals(uiNames.size(), apiNames.size(),
                "Product count is different. API: " + apiNames + " UI: " + uiNames);
    }
}
