package com.kishore.qa.pages;

import com.kishore.qa.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class HomePage {

    private final WebDriver driver;
    private final WaitUtils wait;

    // ===== Locators =====
    private final By signupLoginLink = By.cssSelector("a[href='/login']");
    private final By productsLink = By.cssSelector("a[href='/products']");
    private final By loggedInUser = By.xpath("//a[.//b]");

    public HomePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WaitUtils(driver);
    }

    // ===== Actions =====
    public void clickSignupLogin() {
        wait.waitForElementClickable(signupLoginLink).click();
    }

    // JS click: ad iframe overlay intercepts regular clicks
    /**
     * Navigates to the Products page and returns only once it is actually there.
     * A JS click starts the navigation and returns immediately. The home page
     * ALSO shows products (same .product-image-wrapper class), so without this
     * wait the next step can grab a product from the OLD page, which then goes
     * stale when /products loads. Chromedriver waits for pending navigations and
     * hid this; geckodriver (Firefox) doesn't (Day 20 cross-browser run).
     */
    public void clickProducts() {
        wait.clickWithJS(productsLink);
        wait.waitForUrlContains("/products");
    }

    // ===== Validations =====
    // Basic check (any user logged in)
    public boolean isUserLoggedIn() {
        return wait.waitForElementVisible(loggedInUser).isDisplayed();
    }

    // Strong check (specific user)
    public boolean isUserLoggedIn(String username) {
        By dynamicUser = By.xpath("//a[.//b[text()='" + username + "']]");
        return wait.waitForElementVisible(dynamicUser).isDisplayed();
    }
}