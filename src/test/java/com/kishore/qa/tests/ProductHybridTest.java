package com.kishore.qa.tests;

import com.kishore.qa.api.services.ProductAPI;
import com.kishore.qa.base.UITestBase;
import com.kishore.qa.groups.TestGroups;
import com.kishore.qa.pages.HomePage;
import com.kishore.qa.pages.ProductsPage;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.util.List;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

/**
 * Hybrid test #2: cross-layer data consistency.
 *
 * The API search response is the source of truth; the UI must render the
 * same number of products for the same term. Layer-isolated tests can both
 * pass while this integration is broken (pagination, filtering, caching,
 * rendering).
 *
 * Read-only test: nothing is created, so no cleanup is needed.
 */
public class ProductHybridTest extends UITestBase {

    private static final String SEARCH_TERM = "dress";

    private ProductAPI productAPI;

    @BeforeClass(alwaysRun = true)
    public void initApi() {
        productAPI = new ProductAPI();
    }

    @Test(description = "UI search renders the same number of products the API returns",
          groups = {TestGroups.REGRESSION, TestGroups.HYBRID})
    public void uiSearchResultsMatchApiSearchResults() {
        // ---- Step 1 (API): get the source of truth ----
        Response response = productAPI.searchProduct(SEARCH_TERM);
        assertEquals(response.getStatusCode(), 200, "SETUP FAILED: API search HTTP status");

        List<String> apiNames = JsonPath.from(response.asString())
                .getList("products.name", String.class);

        // ---- Step 2 (API): fail fast if there is nothing to compare ----
        assertTrue(apiNames != null && !apiNames.isEmpty(),
                "SETUP FAILED: API returned no products for '" + SEARCH_TERM + "'");

        // ---- Step 3-4 (UI): same search, read what the page renders ----
        HomePage homePage = new HomePage(getDriver());
        ProductsPage productsPage = new ProductsPage(getDriver());

        homePage.clickProducts();
        productsPage.searchProduct(SEARCH_TERM);
        List<String> uiNames = productsPage.getDisplayedProductNames();

        // ---- Step 5 (both): UI must match the API ----
        // Both lists go in the message so a failure shows WHICH products differ
        assertEquals(uiNames.size(), apiNames.size(),
                "UI rendered a different number of products than the API returned for '"
                        + SEARCH_TERM + "'\n  API: " + apiNames + "\n  UI : " + uiNames);
    }
}