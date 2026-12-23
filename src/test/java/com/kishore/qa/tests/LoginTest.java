package com.kishore.qa.tests;

import com.kishore.qa.base.UITestBase;
import com.kishore.qa.groups.TestGroups;
import com.kishore.qa.pages.HomePage;
import com.kishore.qa.pages.LoginPage;
import com.kishore.qa.retry.RetryAnalyzer;
import com.kishore.qa.utils.ConfigReader;
import com.kishore.qa.utils.TestDataUtils;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

public class LoginTest extends UITestBase {

    // Keep the scenario name last: the report shows only the last column
    @DataProvider(name = "invalidCredentials")
    public Object[][] invalidCredentials() {
        String validEmail = ConfigReader.getProperty("valid.email");
        return new Object[][] {
                { TestDataUtils.uniqueEmail("unregistered"), "AnyPass123", "unregistered email" },
                { validEmail, "DefinitelyWrong123", "registered email, wrong password" },
                { validEmail, "   ", "registered email, whitespace-only password" }
        };
    }

    @Test(groups = {TestGroups.SMOKE, TestGroups.REGRESSION, TestGroups.UI},
            retryAnalyzer = RetryAnalyzer.class)
    public void testValidLogin() {
        HomePage homePage = new HomePage(getDriver());
        LoginPage loginPage = new LoginPage(getDriver());

        homePage.clickSignupLogin();
        loginPage.loginAs(ConfigReader.getProperty("valid.email"), ConfigReader.getProperty("valid.password"));

        Assert.assertTrue(homePage.isUserLoggedIn(ConfigReader.getProperty("valid.username")),
                "Login failed: username not displayed after login");
    }

    @Test(dataProvider = "invalidCredentials", groups = {TestGroups.REGRESSION, TestGroups.UI},
            retryAnalyzer = RetryAnalyzer.class)
    public void testInvalidLogin(String email, String password, String scenario) {
        HomePage homePage = new HomePage(getDriver());
        LoginPage loginPage = new LoginPage(getDriver());

        homePage.clickSignupLogin();
        loginPage.loginAs(email, password);

        Assert.assertTrue(loginPage.isLoginErrorDisplayed(), "Login error not shown for: " + scenario);
    }
}
