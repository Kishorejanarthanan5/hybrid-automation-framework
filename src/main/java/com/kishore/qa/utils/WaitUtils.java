package com.kishore.qa.utils;

import com.kishore.qa.constants.FrameworkConstants;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.interactions.Actions;
import java.time.Duration;

public class WaitUtils {

    private final WebDriver driver;
    private final WebDriverWait wait;

    public WaitUtils(WebDriver driver) {
        this.driver = driver;

        int timeout = Integer.parseInt(
                ConfigReader.getProperty(FrameworkConstants.EXPLICIT_WAIT_KEY)
        );

        this.wait = new WebDriverWait(driver, Duration.ofSeconds(timeout));
    }

    // Wait until element is visible
    public WebElement waitForElementVisible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    // Wait until element is clickable
    public WebElement waitForElementClickable(By locator) {
        return wait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    // Wait until URL contains a specific fragment
    public boolean waitForUrlContains(String urlFragment) {
        return wait.until(ExpectedConditions.urlContains(urlFragment));
    }

    /**
     * Wait until the element's text contains the expected value, IGNORING CASE.
     * getText() returns rendered text, so CSS text-transform: uppercase turns
     * "Searched Products" into "SEARCHED PRODUCTS". ExpectedConditions'
     * built-in text check is case-sensitive and would never match.
     */
    public boolean waitForTextInElement(By locator, String text) {
        String expected = text.toLowerCase();
        return wait.until(d -> {
            try {
                return d.findElement(locator).getText().toLowerCase().contains(expected);
            } catch (StaleElementReferenceException e) {
                return false;   // page re-rendered mid-check (search navigates), poll again
            }
        });
    }

    // Wait until hover method
    public void hoverOverElement(By locator) {
        WebElement element = waitForElementVisible(locator);
        // Scroll to the middle of the viewport BEFORE moving the mouse. Firefox
        // (geckodriver) follows the W3C spec strictly: moving the pointer to an
        // element outside the viewport throws MoveTargetOutOfBoundsException.
        // Chrome/Edge passed the same hover because their driver scrolled for us,
        // which hid the problem. 'center' also keeps the element clear of the
        // ad bar fixed to the bottom of the page.
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({block: 'center'});", element);
        new Actions(driver).moveToElement(element).perform();
    }

    public void clickWithJS(By locator) {
        WebElement element = waitForElementVisible(locator);
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
    }

    // For elements already located (e.g., scoped inside a parent element)
    public void clickWithJS(WebElement element) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
    }
}