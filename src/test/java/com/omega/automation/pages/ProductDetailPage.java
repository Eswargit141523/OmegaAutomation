package com.omega.automation.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class ProductDetailPage extends BasePage {

    private final By heading = By.cssSelector("h1, h2, h3");
    private final By mainImage = By.cssSelector("img");
    // Best-effort locator; refine once the authenticated product DOM is inspected.
    // The product page has no <h1-h3>; the name sits in an element with a title attribute. Ordering is the "Order" button.
    private final By addToCart = By.cssSelector("a.btn-order, a[href^='/product/order/item/']");

    public ProductDetailPage(WebDriver driver) {
        super(driver);
    }

    public String headingText() {
        try {
            wait.until(d -> d.findElements(heading).stream().anyMatch(e -> e.isDisplayed() && !e.getText().isBlank()));
        } catch (Exception ignored) {
            // report empty below
        }
        String h = driver.findElements(heading).stream().filter(org.openqa.selenium.WebElement::isDisplayed)
                .map(e -> e.getText().trim()).filter(t -> !t.isEmpty()).findFirst().orElse("");
        return h.isEmpty() ? title() : h; // no semantic heading on this site: fall back to the page title (part number)
    }

    public boolean hasVisibleImage() {
        return isDisplayedAny(mainImage);
    }

    public boolean isAddToCartAvailable() {
        return isDisplayedAny(addToCart);
    }

    public void addToCart() {
        click(addToCart);
    }
}
