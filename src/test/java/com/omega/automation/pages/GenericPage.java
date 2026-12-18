package com.omega.automation.pages;

import org.openqa.selenium.WebDriver;

/** Page object for any content page where only generic checks are needed. */
public class GenericPage extends BasePage {

    public GenericPage(WebDriver driver) {
        super(driver);
    }

    public GenericPage open(String path) {
        driver.get(path.startsWith("http") ? path : baseUrl + path);
        return this;
    }
}
