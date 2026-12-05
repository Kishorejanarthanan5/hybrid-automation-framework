package com.kishore.qa.tests;

import com.kishore.qa.base.UITestBase;
import com.kishore.qa.pages.CartPage;
import com.kishore.qa.pages.HomePage;
import com.kishore.qa.pages.ProductsPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class ProductTest extends UITestBase {

    @Test
    public void testProductSearch() {
        HomePage homePage = new HomePage(getDriver());
        ProductsPage productsPage = new ProductsPage(getDriver());

        homePage.clickProducts();
        productsPage.searchProduct("Dress");

        Assert.assertTrue(productsPage.isSearchResultsDisplayed(),
                "Search results are not displayed properly");
    }

    @Test
    public void testAddToCart() {
        HomePage homePage = new HomePage(getDriver());
        ProductsPage productsPage = new ProductsPage(getDriver());
        CartPage cartPage = new CartPage(getDriver());

        homePage.clickProducts();

        productsPage.addFirstProductToCart();
        productsPage.clickViewCartOnModal();

        Assert.assertTrue(cartPage.isCartPageDisplayed(),
                "Cart page not displayed after adding product");
    }
}
