package com.omega.automation.tests;

import com.omega.automation.base.BaseTest;
import com.omega.automation.pages.ProductDetailPage;
import com.omega.automation.pages.SearchResultsPage;
import com.omega.automation.utils.HealthAssert;
import org.testng.Assert;
import org.testng.annotations.Test;

public class ProductDetailTests extends BaseTest {

    @Test(groups = {"smoke", "ui"}, description = "Product detail page opens from search and is healthy")
    public void productDetailOpensFromSearch() {
        SearchResultsPage results = new SearchResultsPage(driver).openWithQuery("Parker");
        Assert.assertFalse(results.productHrefs().isEmpty(), "No products to open");
        ProductDetailPage pdp = results.openFirstProduct();
        Assert.assertTrue(pdp.currentUrl().contains("/product/detail/"), pdp.currentUrl());
        Assert.assertFalse(pdp.headingText().isBlank(), "Product heading empty");
        Assert.assertTrue(pdp.hasVisibleImage(), "No product image displayed");
        HealthAssert.assertHealthy(driver, "Product detail");
    }

    @Test(groups = {"ui"}, description = "Direct product URL (part 84246) loads")
    public void directProductUrlLoads() {
        driver.get(baseUrl + "/product/detail/1-5-8-black-bullnose-with-silver-scooped-lip-84246-1687455");
        ProductDetailPage pdp = new ProductDetailPage(driver);
        Assert.assertTrue(pdp.bodyText().contains("84246"), "Part number 84246 not shown on its own detail page");
    }

    @Test(groups = {"ui"}, description = "Unknown product URL fails gracefully")
    public void unknownProductHandledGracefully() {
        driver.get(baseUrl + "/product/detail/does-not-exist-000000");
        String body = driver.getPageSource().toLowerCase();
        Assert.assertFalse(body.contains("sqlexception") || body.contains("stack trace") || body.contains("nullpointer"),
                "Technical error details exposed for unknown product");
    }
}
