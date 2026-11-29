package com.kishore.qa.pages;

import com.kishore.qa.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

public class LoginPage {

    private final WebDriver driver;
    private final WaitUtils wait;

    // ===== Locators =====
    private final By emailInput = By.cssSelector("input[data-qa='login-email']");
    private final By passwordInput = By.cssSelector("input[data-qa='login-password']");
    private final By loginButton = By.cssSelector("button[data-qa='login-button']");
    private final By loginError = By.xpath("//form[@action='/login']//p[contains(text(),'incorrect')]");

    public LoginPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WaitUtils(driver);
    }

    // ===== Actions =====
    public void enterEmail(String email) {
        WebElement field = wait.waitForElementVisible(emailInput);
        field.clear();
        field.sendKeys(email);
    }

    public void enterPassword(String password) {
        WebElement field = wait.waitForElementVisible(passwordInput);
        field.clear();
        field.sendKeys(password);
    }

    // JS click: ad iframe overlay intercepts regular clicks
    public void clickLogin() {
        wait.clickWithJS(loginButton);
    }

    public void loginAs(String email, String password) {
        enterEmail(email);
        enterPassword(password);
        clickLogin();
    }

    // ===== Validations =====
    public boolean isLoginErrorDisplayed() {
        return wait.waitForElementVisible(loginError).isDisplayed();
    }
}