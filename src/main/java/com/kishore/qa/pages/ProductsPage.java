package com.kishore.qa.pages;

import com.kishore.qa.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

public class ProductsPage {

    private final WebDriver driver;
    private final WaitUtils wait;

    // ===== Locators =====
    private final By searchInput = By.id("search_product");
    private final By searchBtn = By.id("submit_search");
    private final By searchedProductsTitle = By.cssSelector("h2.title.text-center");
    private final By productsList = By.cssSelector(".single-products");

    private final By firstProduct = By.cssSelector(".product-image-wrapper:first-of-type");
    private final By addToCartInsideProduct = By.cssSelector(".product-overlay .add-to-cart");
    private final By viewCartBtn = By.cssSelector("#cartModal a[href='/view_cart']");

    public ProductsPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WaitUtils(driver);
    }

    // ===== Actions =====
    public void searchProduct(String productName) {
        WebElement input = wait.waitForElementVisible(searchInput);
        input.clear();
        input.sendKeys(productName);
        wait.waitForElementClickable(searchBtn).click();
    }

    // JS click: ad iframe overlay intercepts regular clicks
    public void clickViewCartOnModal() {
        wait.clickWithJS(viewCartBtn);
    }

    public void addFirstProductToCart() {
        // Step 1: Get first product container
        WebElement product = wait.waitForElementVisible(firstProduct);
        // Step 2: Hover to reveal the overlay
        wait.hoverOverElement(firstProduct);
        // Step 3: Find add-to-cart scoped INSIDE this product
        WebElement addToCart = product.findElement(addToCartInsideProduct);
        // Step 4: JS click (ad overlay interference)
        wait.clickWithJS(addToCart);
    }

    // ===== Validations =====
    public boolean isSearchResultsDisplayed() {
        return wait.waitForElementVisible(searchedProductsTitle).isDisplayed();
    }
}