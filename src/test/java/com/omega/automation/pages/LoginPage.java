package com.omega.automation.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class LoginPage extends BasePage {

    private final By account = By.id("acc");
    private final By password = By.id("password");
    private final By submit = By.id("log_me");
    private final By rememberMe = By.id("rememberme");
    private final By forgotPassword = By.xpath("//*[contains(normalize-space(.),'click here if forgot')]");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public LoginPage open() {
        driver.get(baseUrl + "/login");
        waitVisible(account);
        return this;
    }

    public void login(String acc, String pwd) {
        type(account, acc);
        type(password, pwd);
        click(submit);
    }

    public void submitEmpty() {
        click(submit);
    }

    /** True once the user is signed in; false if still on the login page after the wait. */
    public boolean waitForLoginOutcome() {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(15))
                    .until(d -> !d.getCurrentUrl().contains("/login") || isLoggedIn());
        } catch (Exception e) {
            return false;
        }
        return isLoggedIn() || !currentUrl().contains("/login");
    }

    public boolean areFieldsDisplayed() {
        return isDisplayedAny(account) && isDisplayedAny(password) && isDisplayedAny(submit);
    }

    public String passwordFieldType() {
        return driver.findElement(password).getAttribute("type");
    }

    public String accountFieldType() {
        return driver.findElement(account).getAttribute("type");
    }

    public String accountValue() {
        return driver.findElement(account).getAttribute("value");
    }

    public boolean isRememberMePresent() {
        return isPresent(rememberMe);
    }

    public boolean isForgotPasswordPresent() {
        return isPresent(forgotPassword);
    }

    public boolean isOnLoginPage() {
        return currentUrl().contains("/login") && isDisplayedAny(account);
    }
}
