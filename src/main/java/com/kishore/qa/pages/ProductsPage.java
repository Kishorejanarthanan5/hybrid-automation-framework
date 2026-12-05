package com.kishore.qa.pages;

import com.kishore.qa.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;
import java.util.stream.Collectors;

public class ProductsPage {

    private static final String SEARCHED_HEADING = "Searched Products";

    private final WebDriver driver;
    private final WaitUtils wait;

    // ===== Locators =====
    private final By searchInput = By.id("search_product");
    private final By searchBtn = By.id("submit_search");
    // Scoped to the product grid: "All Products" before search, "Searched Products" after
    private final By resultsHeading = By.cssSelector(".features_items h2.title");
    // Name lives in .productinfo <p>. The hidden .product-overlay repeats it,
    // so a broader locator (e.g. ".single-products p") would double-count.
    private final By productNames = By.cssSelector(".features_items .productinfo p");

    private final By firstProduct = By.cssSelector(".product-image-wrapper:first-of-type");
    private final By addToCartInsideProduct = By.cssSelector(".product-overlay .add-to-cart");
    private final By viewCartBtn = By.cssSelector("#cartModal a[href='/view_cart']");

    public ProductsPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WaitUtils(driver);
    }

    // ===== Actions =====

    /**
     * Searches and waits until the results page has actually loaded.
     * Without the waits, a caller reading the grid straight after the click
     * can read the OLD "All Products" grid before navigation completes.
     */
    public void searchProduct(String productName) {
        WebElement input = wait.waitForElementVisible(searchInput);
        input.clear();
        input.sendKeys(productName);
        // JS click: the bottom ad bar (div.grippy-host) can cover the search button
        wait.clickWithJS(searchBtn);
        wait.waitForUrlContains("search=");
        wait.waitForTextInElement(resultsHeading, SEARCHED_HEADING);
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

    // ===== Data extraction (no assertions in page objects) =====

    /**
     * Product names currently rendered in the grid, trimmed.
     * Returns an empty list (not an exception) when nothing is shown,
     * so the test's count assertion reports "expected 9 but found 0".
     */
    public List<String> getDisplayedProductNames() {
        return driver.findElements(productNames).stream()
                .map(element -> element.getText().trim())
                .collect(Collectors.toList());
    }

    // ===== Validations =====

    // Checks the heading TEXT: the heading element exists before searching too
    public boolean isSearchResultsDisplayed() {
        return wait.waitForElementVisible(resultsHeading).getText().trim()
                .equalsIgnoreCase(SEARCHED_HEADING);
    }
}