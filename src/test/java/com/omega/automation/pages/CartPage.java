package com.omega.automation.pages;

import org.openqa.selenium.WebDriver;

public class CartPage extends BasePage {

    public CartPage(WebDriver driver) {
        super(driver);
    }

    public CartPage open() {
        driver.get(baseUrl + "/orders/shopping_cart");
        return this;
    }

    public boolean isCartUrl() {
        return currentUrl().contains("shopping_cart");
    }
}
