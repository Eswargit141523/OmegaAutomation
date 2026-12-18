package com.omega.automation.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class SearchResultsPage extends BasePage {

    private final By heading = By.xpath("//h3[contains(.,'matched your selection') or contains(.,'products matched')]");
    private final By productLinks = By.cssSelector("a[href*='/product/detail/']");
    private final By sortSelect = By.xpath("//select[option[@value='relevance']]");
    private final By filterPanel = By.xpath("//p[contains(@class,'filter') and contains(normalize-space(.),'NARROW DOWN YOUR RESULTS')]");

    public SearchResultsPage(WebDriver driver) {
        super(driver);
    }

    public SearchResultsPage openWithQuery(String query) {
        driver.get(baseUrl + "/search?q=" + java.net.URLEncoder.encode(query, java.nio.charset.StandardCharsets.UTF_8));
        waitForResults();
        return this;
    }

    public SearchResultsPage openUrl(String path) {
        driver.get(baseUrl + path);
        waitForResults();
        return this;
    }

    /** Waits for the results page to settle (heading, product cards, or a no-results state). */
    public void waitForResults() {
        try {
            new org.openqa.selenium.support.ui.WebDriverWait(driver, java.time.Duration.ofSeconds(10)).until(
                    ExpectedConditions.or(
                            ExpectedConditions.presenceOfElementLocated(productLinks),
                            ExpectedConditions.presenceOfElementLocated(landingTiles)));
        } catch (Exception ignored) {
            // no products / tiles: a legitimate "no results" state; tests assert on it
        }
    }

    /** Category landing pages show brand/collection tiles instead of product cards. */
    public boolean hasListingContent() {
        return !productHrefs().isEmpty() || isPresent(landingTiles);
    }

    private final By landingTiles = By.xpath("//a[contains(@href,'condition=') and (contains(@href,'brand%3D') "
            + "or contains(@href,'cat2%3D') or contains(@href,'collection'))]");

    public int resultCountFromHeading() {
        List<WebElement> h = driver.findElements(heading);
        if (h.isEmpty()) {
            return -1;
        }
        Matcher m = Pattern.compile("(\\d[\\d,]*)").matcher(h.get(0).getText());
        return m.find() ? Integer.parseInt(m.group(1).replace(",", "")) : -1;
    }

    public Set<String> productHrefs() {
        Set<String> hrefs = new LinkedHashSet<>();
        for (WebElement e : driver.findElements(productLinks)) {
            String h = e.getAttribute("href");
            if (h != null) {
                hrefs.add(h);
            }
        }
        return hrefs;
    }

    public ProductDetailPage openFirstProduct() {
        String href = productHrefs().iterator().next();
        driver.get(href);
        return new ProductDetailPage(driver);
    }

    public List<String> sortOptions() {
        return new Select(driver.findElement(sortSelect)).getOptions().stream().map(WebElement::getText).toList();
    }

    public void sortBy(String visibleText) {
        new Select(driver.findElement(sortSelect)).selectByVisibleText(visibleText);
    }

    public boolean isSortPresent() {
        return isPresent(sortSelect);
    }

    public boolean isFilterPanelPresent() {
        try {
            wait.until(d -> isPresent(filterPanel));
        } catch (Exception ignored) {
            // report absence below
        }
        return isPresent(filterPanel);
    }
}
