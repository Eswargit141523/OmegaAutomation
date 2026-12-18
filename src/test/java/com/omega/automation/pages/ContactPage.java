package com.omega.automation.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class ContactPage extends BasePage {

    public ContactPage(WebDriver driver) {
        super(driver);
    }

    public ContactPage open() {
        driver.get(baseUrl + "/contact");
        return this;
    }

    public boolean hasMailtoLink(String email) {
        return isPresent(By.cssSelector("a[href='mailto:" + email + "']"));
    }
}
