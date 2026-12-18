package com.omega.automation.tests;

import com.omega.automation.base.BaseTest;
import com.omega.automation.pages.HomePage;
import com.omega.automation.pages.SearchResultsPage;
import com.omega.automation.utils.HealthAssert;
import com.omega.automation.utils.SitePages;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import java.util.List;

public class SearchTests extends BaseTest {

    @Test(groups = {"smoke", "ui"}, description = "Keyword search from the header returns products")
    public void searchByKeywordFromHeader() {
        HomePage home = new HomePage(driver).open();
        SearchResultsPage results = home.search("Parker");
        results.waitForResults();
        Assert.assertTrue(results.currentUrl().contains("/search"), "Not on results page: " + results.currentUrl());
        Assert.assertFalse(results.productHrefs().isEmpty(), "No products for 'Parker'");
        HealthAssert.assertHealthy(driver, "Search results");
    }

    @Test(groups = {"ui"}, description = "Results heading count is consistent with product cards")
    public void headingCountMatchesCards() {
        SearchResultsPage results = new SearchResultsPage(driver).openWithQuery("Parker");
        int count = results.resultCountFromHeading();
        int cards = results.productHrefs().size();
        Assert.assertTrue(count > 0, "Heading count not found / zero: " + count);
        Assert.assertTrue(cards > 0 && cards <= count, "Heading says " + count + " but " + cards + " unique product cards shown");
    }

    @Test(groups = {"ui"}, description = "Part-number search finds the part")
    public void searchByPartNumber() {
        SearchResultsPage results = new SearchResultsPage(driver).openWithQuery("84246");
        Assert.assertFalse(results.productHrefs().isEmpty(), "Part# 84246 returned nothing");
        Assert.assertTrue(results.productHrefs().stream().anyMatch(h -> h.contains("84246")), "No result links to part 84246");
    }

    @Test(groups = {"ui"}, description = "Nonsense search shows no products and no error")
    public void searchNoResults() {
        SearchResultsPage results = new SearchResultsPage(driver).openWithQuery("zzqqxxnotaproduct");
        Assert.assertTrue(results.productHrefs().isEmpty(), "Nonsense term returned products");
        Assert.assertFalse(results.bodyText().toLowerCase().contains("internal server error"));
    }

    @Test(groups = {"ui"}, description = "Empty search does not error")
    public void searchEmpty() {
        SearchResultsPage results = new SearchResultsPage(driver).openWithQuery("");
        HealthAssert.assertHealthy(driver, "Empty search");
        Assert.assertNotNull(results.title());
    }

    @DataProvider(name = "hostileTerms")
    public Object[][] hostileTerms() {
        return new Object[][]{
                {"<script>window.__xss=1</script>"}, {"' OR 1=1 --"}, {"%"}, {"\""}, {"café 日本"}, {"a".repeat(600)}, {"../../etc/passwd"}
        };
    }

    @Test(groups = {"security", "ui"}, dataProvider = "hostileTerms", description = "Hostile / odd search input is handled safely")
    public void hostileSearchInput(String term) {
        new SearchResultsPage(driver).openWithQuery(term);
        String body = driver.getPageSource().toLowerCase();
        SoftAssert sa = new SoftAssert();
        sa.assertFalse(body.contains("sqlexception") || body.contains("stack trace") || body.contains("syntax error"), "Server error leaked");
        sa.assertFalse(body.contains("internal server error"), "500 page shown");
        sa.assertNull(((org.openqa.selenium.JavascriptExecutor) driver).executeScript("return window.__xss || null;"), "Script from search term executed (XSS)");
        sa.assertAll();
    }

    @Test(groups = {"ui"}, description = "Sort options exist and each can be applied")
    public void sortOptionsWork() {
        SearchResultsPage results = new SearchResultsPage(driver).openWithQuery("Parker");
        Assert.assertTrue(results.isSortPresent(), "Sort dropdown missing");
        List<String> opts = results.sortOptions();
        Assert.assertTrue(opts.containsAll(List.of("Relevance", "Availability", "Newest")), "Sort options: " + opts);
        SoftAssert sa = new SoftAssert();
        for (String o : opts) {
            new SearchResultsPage(driver).openWithQuery("Parker").sortBy(o);
            sa.assertFalse(new SearchResultsPage(driver).bodyText().toLowerCase().contains("internal server error"), "Sort '" + o + "' errored");
        }
        sa.assertAll();
    }

    @Test(groups = {"ui"}, description = "Filter panel is shown on results")
    public void filterPanelPresent() {
        SearchResultsPage results = new SearchResultsPage(driver).openWithQuery("Parker");
        Assert.assertTrue(results.isFilterPanelPresent(), "'NARROW DOWN YOUR RESULTS' panel missing");
    }

    @Test(groups = {"ui", "regression"}, description = "Filter panel shows human-readable labels, not raw field names")
    public void facetLabelsAreHumanReadable() {
        new SearchResultsPage(driver).openUrl("/search?q=&condition=productType%3DMatboard&landing=true");
        String body = driver.findElement(org.openqa.selenium.By.tagName("body")).getText();
        java.util.List<String> raw = new java.util.ArrayList<>();
        for (String token : new String[]{"ISCORN", "ISCHOPJOIN", "SHOWONWEB", "ISCHIP", "ISBOX", "PRODUCTTYPE", "RIDEALONG", "ISLENGTH"}) {
            if (body.contains(token)) {
                raw.add(token);
            }
        }
        Assert.assertTrue(raw.isEmpty(), "Internal field names exposed as filter labels: " + raw);
    }

    @DataProvider(name = "categories")
    public Object[][] categories() {
        return SitePages.CATEGORIES;
    }

    @Test(groups = {"smoke", "ui"}, dataProvider = "categories", description = "Category pages list products")
    public void categoryListsProducts(String name, String path) {
        SearchResultsPage results = new SearchResultsPage(driver).openUrl(path);
        Assert.assertTrue(results.hasListingContent(), name + " category shows no products or brand tiles at " + path);
        HealthAssert.assertHealthy(driver, name + " category");
    }
}
