package com.kishore.qa.tests;

import com.kishore.qa.base.UITestBase;
import com.kishore.qa.pages.HomePage;
import com.kishore.qa.pages.LoginPage;
import com.kishore.qa.utils.ConfigReader;
import com.kishore.qa.utils.TestDataUtils;
import com.kishore.qa.groups.TestGroups;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

public class LoginTest extends UITestBase {

    // Columns: email, password, scenario label.
    // Keep the label LAST: TestListener shows only the last column in the
    // report node name, so credentials never appear in the report.
    @DataProvider(name = "invalidCredentials")
    public Object[][] invalidCredentials() {
        return new Object[][] {
                { TestDataUtils.uniqueEmail("unregistered"), "AnyPass123",
                        "unregistered email" },

                { ConfigReader.getProperty("valid.email"), "DefinitelyWrong123",
                        "registered email, wrong password" },

                { ConfigReader.getProperty("valid.email"), "   ",
                        "registered email, whitespace-only password" }
        };
    }

    @Test(groups = {TestGroups.SMOKE, TestGroups.REGRESSION, TestGroups.UI})
    public void testValidLogin() {
        HomePage homePage = new HomePage(getDriver());
        LoginPage loginPage = new LoginPage(getDriver());
        homePage.clickSignupLogin();
        loginPage.loginAs(ConfigReader.getProperty("valid.email"), ConfigReader.getProperty("valid.password"));
        Assert.assertTrue(homePage.isUserLoggedIn(ConfigReader.getProperty("valid.username")),
                "Login failed: Expected username not displayed after login");
    }

    @Test(dataProvider = "invalidCredentials", groups = {TestGroups.REGRESSION, TestGroups.UI})
    public void testInvalidLogin(String email, String password, String scenario) {
        HomePage homePage = new HomePage(getDriver());
        homePage.clickSignupLogin();
        LoginPage loginPage = new LoginPage(getDriver());
        loginPage.loginAs(email, password);

        Assert.assertTrue(loginPage.isLoginErrorDisplayed(),
                "Expected site login error for scenario: " + scenario);
    }
}