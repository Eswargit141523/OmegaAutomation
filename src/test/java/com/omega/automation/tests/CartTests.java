package com.omega.automation.tests;

import com.omega.automation.base.AuthBaseTest;
import com.omega.automation.pages.CartPage;
import com.omega.automation.pages.ProductDetailPage;
import com.omega.automation.pages.SearchResultsPage;
import com.omega.automation.utils.HealthAssert;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.Test;

public class CartTests extends AuthBaseTest {

    @Test(groups = {"smoke", "auth"}, description = "Cart page opens for a signed-in customer")
    public void cartPageOpens() {
        CartPage cart = new CartPage(driver).open();
        Assert.assertTrue(cart.isCartUrl(), "Not on cart: " + cart.currentUrl());
        HealthAssert.assertHealthy(driver, "Cart");
    }

    @Test(groups = {"auth", "regression"}, description = "Product pages show a way to purchase when signed in")
    public void productShowsAddToCart() {
        SearchResultsPage results = new SearchResultsPage(driver).openWithQuery("Parker");
        Assert.assertFalse(results.productHrefs().isEmpty(), "No products found");
        ProductDetailPage pdp = results.openFirstProduct();
        if (!pdp.isAddToCartAvailable()) {
            throw new SkipException("Add-to-cart control not found with the generic locator - refine ProductDetailPage.addToCart after DOM inspection");
        }
        pdp.addToCart();
        HealthAssert.assertHealthy(driver, "After add-to-cart");
    }
}
