package com.omega.automation.pages;

import org.openqa.selenium.WebDriver;

public class HomePage extends BasePage {

    public HomePage(WebDriver driver) {
        super(driver);
    }

    public HomePage open() {
        driver.get(baseUrl + "/");
        return this;
    }

    public boolean hasFooterLink(String text) {
        return hasLinkWithText(text);
    }
}
