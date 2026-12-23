package com.kishore.qa.pages;

import com.kishore.qa.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.ArrayList;
import java.util.List;

public class ProductsPage {

    private static final String SEARCHED_HEADING = "Searched Products";

    private final WebDriver driver;
    private final WaitUtils wait;

    // ===== Locators =====
    private final By searchInput = By.id("search_product");
    private final By searchBtn = By.id("submit_search");
    private final By resultsHeading = By.cssSelector(".features_items h2.title");
    private final By productNames = By.cssSelector(".features_items .productinfo p");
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
        wait.clickWithJS(searchBtn);   // JS click because ads can cover the button

        // Wait for the results page, so we don't read the old product list
        wait.waitForUrlContains("search=");
        wait.waitForTextInElement(resultsHeading, SEARCHED_HEADING);
    }

    public void addFirstProductToCart() {
        WebElement product = wait.waitForElementVisible(firstProduct);
        wait.hoverOverElement(firstProduct);   // Add to cart shows only on hover
        WebElement addToCart = product.findElement(addToCartInsideProduct);
        wait.clickWithJS(addToCart);
    }

    public void clickViewCartOnModal() {
        wait.clickWithJS(viewCartBtn);
    }

    public List<String> getDisplayedProductNames() {
        List<String> names = new ArrayList<>();
        for (WebElement product : driver.findElements(productNames)) {
            names.add(product.getText().trim());
        }
        return names;
    }

    // ===== Validations =====
    public boolean isSearchResultsDisplayed() {
        String heading = wait.waitForElementVisible(resultsHeading).getText().trim();
        return heading.equalsIgnoreCase(SEARCHED_HEADING);
    }
}
