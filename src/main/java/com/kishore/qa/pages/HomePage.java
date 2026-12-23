package com.kishore.qa.pages;

import com.kishore.qa.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class HomePage {

    private final WaitUtils wait;

    // ===== Locators =====
    private final By signupLoginLink = By.cssSelector("a[href='/login']");
    private final By productsLink = By.cssSelector("a[href='/products']");

    public HomePage(WebDriver driver) {
        this.wait = new WaitUtils(driver);
    }

    // ===== Actions =====
    public void clickSignupLogin() {
        wait.waitForElementClickable(signupLoginLink).click();
    }

    // JS click because ads can cover the link
    public void clickProducts() {
        wait.clickWithJS(productsLink);
        wait.waitForUrlContains("/products");
    }

    // ===== Validations =====
    // Checks the "Logged in as <username>" link in the header
    public boolean isUserLoggedIn(String username) {
        By loggedInUser = By.xpath("//a[.//b[text()='" + username + "']]");
        return wait.waitForElementVisible(loggedInUser).isDisplayed();
    }
}
