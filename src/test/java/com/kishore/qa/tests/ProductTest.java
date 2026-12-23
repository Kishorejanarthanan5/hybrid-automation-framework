package com.kishore.qa.tests;

import com.kishore.qa.base.UITestBase;
import com.kishore.qa.groups.TestGroups;
import com.kishore.qa.pages.CartPage;
import com.kishore.qa.pages.HomePage;
import com.kishore.qa.pages.ProductsPage;
import com.kishore.qa.retry.RetryAnalyzer;
import org.testng.Assert;
import org.testng.annotations.Test;

public class ProductTest extends UITestBase {

    @Test(groups = {TestGroups.REGRESSION, TestGroups.UI}, retryAnalyzer = RetryAnalyzer.class)
    public void testProductSearch() {
        HomePage homePage = new HomePage(getDriver());
        ProductsPage productsPage = new ProductsPage(getDriver());

        homePage.clickProducts();
        productsPage.searchProduct("Dress");

        Assert.assertTrue(productsPage.isSearchResultsDisplayed(), "Search results are not displayed");
    }

    @Test(groups = {TestGroups.REGRESSION, TestGroups.UI}, retryAnalyzer = RetryAnalyzer.class)
    public void testAddToCart() {
        HomePage homePage = new HomePage(getDriver());
        ProductsPage productsPage = new ProductsPage(getDriver());
        CartPage cartPage = new CartPage(getDriver());

        homePage.clickProducts();
        productsPage.addFirstProductToCart();
        String productName = productsPage.getDisplayedProductNames().get(0);
        productsPage.clickViewCartOnModal();

        Assert.assertTrue(cartPage.isCartPageDisplayed(), "Cart page is not displayed");
        Assert.assertTrue(cartPage.isProductInCart(productName), "'" + productName + "' is not in the cart");
    }
}
