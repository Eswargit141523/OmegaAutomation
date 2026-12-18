package com.omega.automation.tests;

import com.omega.automation.base.BaseTest;
import com.omega.automation.config.ConfigReader;
import com.omega.automation.pages.GenericPage;
import com.omega.automation.pages.LoginPage;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

public class LoginTests extends BaseTest {

    // Deliberately improbable account number so no real customer is ever locked out.
    private static final String FAKE_ACCOUNT = "987654321";

    @Test(groups = {"smoke", "ui", "auth"}, description = "Login form renders with expected controls")
    public void loginFormRenders() {
        LoginPage login = new LoginPage(driver).open();
        SoftAssert sa = new SoftAssert();
        sa.assertTrue(login.areFieldsDisplayed(), "Account/password/submit not all visible");
        sa.assertEquals(login.passwordFieldType(), "password", "Password must be masked");
        sa.assertTrue(login.isRememberMePresent(), "'Keep me logged in' checkbox missing");
        sa.assertTrue(login.isForgotPasswordPresent(), "Forgot-password link missing");
        sa.assertAll();
    }

    @Test(groups = {"smoke", "auth"}, description = "Invalid credentials are rejected")
    public void invalidCredentialsRejected() {
        LoginPage login = new LoginPage(driver).open();
        login.login(FAKE_ACCOUNT, "WrongPass#123");
        Assert.assertFalse(login.waitForLoginOutcome(), "Bogus credentials appear to have logged in");
        Assert.assertFalse(login.isLoggedIn(), "Sign Out visible after invalid login");
        Assert.assertTrue(login.currentUrl().contains("/login") || login.isSignInVisible(), "Unexpected landing page: " + login.currentUrl());
    }

    @Test(groups = {"auth"}, description = "Submitting an empty form does not log in")
    public void emptyFormRejected() {
        LoginPage login = new LoginPage(driver).open();
        login.submitEmpty();
        Assert.assertFalse(login.isLoggedIn());
        Assert.assertTrue(login.isOnLoginPage(), "Left the login page with empty credentials: " + login.currentUrl());
    }

    @Test(groups = {"auth"}, description = "Numeric account field rejects letters")
    public void accountFieldRejectsLetters() {
        LoginPage login = new LoginPage(driver).open();
        Assert.assertEquals(login.accountFieldType(), "number");
        login.login("abcdef", "x");
        Assert.assertTrue(login.accountValue().isEmpty(), "Letters accepted in account field: " + login.accountValue());
    }

    @DataProvider(name = "injection")
    public Object[][] injection() {
        return new Object[][]{
                {"' OR '1'='1"}, {"\" OR \"\"=\""}, {"<script>alert(1)</script>"}, {"admin'--"}, {"%00"}
        };
    }

    @Test(groups = {"security", "auth"}, dataProvider = "injection", description = "Injection payloads in password never authenticate")
    public void injectionInPasswordRejected(String payload) {
        LoginPage login = new LoginPage(driver).open();
        login.login(FAKE_ACCOUNT, payload);
        login.waitForLoginOutcome();
        Assert.assertFalse(login.isLoggedIn(), "Injection payload authenticated: " + payload);
        String src = driver.getPageSource().toLowerCase();
        Assert.assertFalse(src.contains("sqlexception") || src.contains("stack trace") || src.contains("syntax error"),
                "Server error details leaked for payload: " + payload);
    }

    @Test(groups = {"ui"}, description = "Forgot-password link is interactive and does not break the page")
    public void forgotPasswordInteractive() {
        LoginPage login = new LoginPage(driver).open();
        Assert.assertTrue(login.isForgotPasswordPresent(), "Forgot-password link missing");
        driver.findElement(org.openqa.selenium.By.xpath("//*[contains(normalize-space(.),'click here if forgot')]")).click();
        Assert.assertFalse(new GenericPage(driver).bodyText().toLowerCase().contains("internal server error"));
    }

    @Test(groups = {"smoke", "auth"}, description = "Valid credentials log the customer in")
    public void validLogin() {
        requireCredentials();
        LoginPage login = new LoginPage(driver).open();
        login.login(ConfigReader.get("omega.account"), ConfigReader.get("omega.password"));
        Assert.assertTrue(login.waitForLoginOutcome(), "Login did not succeed");
        Assert.assertTrue(login.isLoggedIn(), "Not signed in after login; URL: " + login.currentUrl() + "; header: " + login.headerSnapshot());
    }

    @Test(groups = {"auth"}, description = "Logout ends the session and protects account pages")
    public void logoutEndsSession() {
        requireCredentials();
        LoginPage login = new LoginPage(driver).open();
        login.login(ConfigReader.get("omega.account"), ConfigReader.get("omega.password"));
        Assert.assertTrue(login.waitForLoginOutcome(), "Login failed");
        login.logout();
        driver.get(baseUrl + "/account");
        Assert.assertTrue(driver.getCurrentUrl().contains("login") || login.isOnLoginPage(),
                "Account page still reachable after logout: " + driver.getCurrentUrl());
    }

    private void requireCredentials() {
        if (!ConfigReader.hasCredentials()) {
            throw new SkipException("No credentials supplied");
        }
    }
}
