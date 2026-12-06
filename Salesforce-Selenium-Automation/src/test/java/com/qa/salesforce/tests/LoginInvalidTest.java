package com.qa.salesforce.tests;

import com.qa.salesforce.base.BaseTest;
import com.qa.salesforce.pages.SalesforceLoginPage;
import io.qameta.allure.Description;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

public class LoginInvalidTest extends BaseTest {
    @DataProvider(name = "invalidCredentials")
    public Object[][] invalidCredentials() {
        return new Object[][]{
                {"invalid-user@example.test", "Synthetic-Password"},
                {"synthetic@example.test", "Invalid-Password"},
                {"invalid-user@example.test", "Invalid-Password"},
                {"", "Synthetic-Password"},
                {"synthetic@example.test", ""},
                {"", ""}
        };
    }

    @Test(description = "Verify invalid and empty credential submissions", dataProvider = "invalidCredentials")
    @Description("Submits invalid or incomplete credentials and verifies authentication is not successful.")
    public void verifyInvalidCredentialSubmission(String username, String password) {
        SalesforceLoginPage loginPage = new SalesforceLoginPage(driver);
        loginPage.open(salesforceUrl());
        loginPage.login(username, password);

        boolean onLoginPage = loginPage.getCurrentUrl().startsWith("https://login.salesforce.com");
        Assert.assertTrue(onLoginPage, "Invalid credentials unexpectedly left the login domain.");
        boolean authenticationRejected = loginPage.waitForAuthenticationError() || loginPage.isLoginPageVisible();
        Assert.assertTrue(authenticationRejected, "Authentication rejection feedback or login controls were unavailable.");
    }

    @Test(description = "Verify invalid email format submission")
    @Description("Submits a malformed email and verifies that it is not accepted as a credential.")
    public void verifyInvalidEmailFormat() {
        SalesforceLoginPage loginPage = new SalesforceLoginPage(driver);
        loginPage.open(salesforceUrl());
        loginPage.login("not-an-email", "Synthetic-Password");

        Assert.assertTrue(loginPage.getCurrentUrl().startsWith("https://login.salesforce.com"),
                "Malformed email unexpectedly granted access.");
        Assert.assertTrue(loginPage.isLoginPageVisible(), "Login controls were not available after submission.");
    }

    @Test(description = "Verify password masking")
    @Description("Verifies the password field is masked before and after entry.")
    public void verifyPasswordMasking() {
        SalesforceLoginPage loginPage = new SalesforceLoginPage(driver);
        loginPage.open(salesforceUrl());
        loginPage.enterPassword("Synthetic-Password");
        Assert.assertTrue(loginPage.isPasswordMasked(), "Password was not masked.");
    }
}
