package com.qa.salesforce.tests;

import com.qa.salesforce.base.BaseTest;
import com.qa.salesforce.pages.SalesforceLoginPage;
import io.qameta.allure.Description;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.Test;

public class LoginValidTest extends BaseTest {
    @Test(description = "Verify login page navigation and primary controls")
    @Description("Verifies the verified Salesforce login URL renders the username, password, and login controls.")
    public void verifyLoginPageRendering() {
        SalesforceLoginPage loginPage = new SalesforceLoginPage(driver);
        loginPage.open(salesforceUrl());

        Assert.assertTrue(loginPage.isLoginPageVisible(), "The login page did not expose all primary controls.");
        Assert.assertTrue(loginPage.isPasswordMasked(), "The password field was not masked.");
        Assert.assertTrue(loginPage.getCurrentUrl().startsWith("https://"), "The login page did not use HTTPS.");
    }

    @Test(description = "Verify username and password field entry")
    @Description("Verifies user input can be entered into both authentication fields.")
    public void verifyFieldEntryAndRememberMe() {
        SalesforceLoginPage loginPage = new SalesforceLoginPage(driver);
        loginPage.open(salesforceUrl());

        loginPage.enterUsername("synthetic@example.test");
        loginPage.enterPassword("Synthetic-Password");
        Assert.assertEquals(loginPage.getUsernameValue(), "synthetic@example.test");
        Assert.assertTrue(loginPage.isPasswordMasked());

        loginPage.setRememberMe(true);
        Assert.assertTrue(loginPage.isRememberMeSelected(), "Remember Me was not selected.");
        loginPage.setRememberMe(false);
        Assert.assertFalse(loginPage.isRememberMeSelected(), "Remember Me remained selected.");
    }

    @Test(description = "Verify forgot password navigation")
    @Description("Verifies the forgot-password link navigates away from the login route.")
    public void verifyForgotPasswordNavigation() {
        SalesforceLoginPage loginPage = new SalesforceLoginPage(driver);
        loginPage.open(salesforceUrl());
        Assert.assertTrue(loginPage.clickForgotPasswordAndVerifyNavigation(),
                "Forgot Password did not navigate to another page.");
    }

    @Test(description = "Verify free trial navigation")
    @Description("Verifies the free-trial registration link navigates away from the login route.")
    public void verifyFreeTrialNavigation() {
        SalesforceLoginPage loginPage = new SalesforceLoginPage(driver);
        loginPage.open(salesforceUrl());
        Assert.assertTrue(loginPage.clickFreeTrialAndVerifyNavigation(),
                "Free Trial registration did not navigate to another page.");
    }

    @Test(description = "Verify successful authentication with approved test credentials")
    @Description("Requires SALESFORCE_VALID_USERNAME and SALESFORCE_VALID_PASSWORD. No credentials are invented.")
    public void verifySuccessfulLogin() {
        String username = valueOrDefault("SALESFORCE_VALID_USERNAME", "");
        String password = valueOrDefault("SALESFORCE_VALID_PASSWORD", "");
        if (username.isBlank() || password.isBlank()) {
            throw new SkipException("Approved Salesforce test credentials are not configured.");
        }

        SalesforceLoginPage loginPage = new SalesforceLoginPage(driver);
        loginPage.open(salesforceUrl());
        loginPage.login(username, password);

        loginPage.waitForNavigationAwayFrom(salesforceUrl());
        Assert.assertFalse(loginPage.getCurrentUrl().startsWith(salesforceUrl()),
                "Successful login did not leave the login route.");
    }
}
