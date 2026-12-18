package com.omega.automation.pages;

import com.omega.automation.config.ConfigReader;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/** Shared behaviour and the site-wide header (present on every page). */
public abstract class BasePage {

    protected final WebDriver driver;
    protected final WebDriverWait wait;
    protected final String baseUrl = ConfigReader.baseUrl();

    private final By searchBox = By.id("search_placeholder");
    private final By signInLink = By.cssSelector("a[href='/login']");
    private final By signOutLink = By.cssSelector("a[href='/logout']");
    private final By cartLink = By.cssSelector("a[href='/orders/shopping_cart']");
    // Logo is a CSS background on <div class="logo"><a href="/"> (no <img>), so match that anchor.
    private final By logo = By.cssSelector(".logo a[href='/'], a[href='/'] img, a.brand-logo");
    private final By accountMenu = By.xpath("//a[normalize-space(.)='Account']");

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(ConfigReader.getInt("timeout.seconds", 20)));
    }

    // ---------- generic helpers ----------
    protected WebElement waitVisible(By by) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(by));
    }

    protected void click(By by) {
        WebElement e = wait.until(ExpectedConditions.elementToBeClickable(by));
        try {
            e.click();
        } catch (Exception ex) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", e);
        }
    }

    protected void type(By by, String text) {
        WebElement e = waitVisible(by);
        e.clear();
        e.sendKeys(text);
    }

    protected String text(By by) {
        return waitVisible(by).getText().trim();
    }

    public boolean isDisplayedAny(By by) {
        List<WebElement> els = driver.findElements(by);
        for (WebElement e : els) {
            try {
                if (e.isDisplayed()) {
                    return true;
                }
            } catch (Exception ignored) {
                // stale
            }
        }
        return false;
    }

    public boolean isPresent(By by) {
        return !driver.findElements(by).isEmpty();
    }

    public String bodyText() {
        return driver.findElement(By.tagName("body")).getText();
    }

    public String title() {
        return driver.getTitle();
    }

    public String currentUrl() {
        return driver.getCurrentUrl();
    }

    public Object js(String script, Object... args) {
        return ((JavascriptExecutor) driver).executeScript(script, args);
    }

    // ---------- header ----------
    /**
     * Sign Out lives in the Account dropdown (hidden until hover), so "displayed" is not a reliable signal.
     * Signed in = a logout link exists in the DOM and the Sign In link is no longer shown.
     */
    public boolean isLoggedIn() {
        return isDisplayedAny(signOutLink) || (isPresent(signOutLink) && !isDisplayedAny(signInLink));
    }

    /** Header link texts/hrefs for diagnostic messages when a login assertion fails. */
    public String headerSnapshot() {
        Object o = js("return Array.from(document.querySelectorAll('a[href=\"/login\"],a[href=\"/logout\"]'))"
                + ".map(a=>a.textContent.trim()+' '+a.getAttribute('href')+' shown='+(a.offsetParent!==null)).join(' | ');");
        return String.valueOf(o);
    }

    public boolean isSignInVisible() {
        return isDisplayedAny(signInLink);
    }

    public boolean isLogoPresent() {
        return isPresent(logo);
    }

    public boolean hasLinkWithText(String linkText) {
        return isPresent(By.xpath("//a[normalize-space(.)=\"" + linkText + "\"]"));
    }

    public boolean isSearchBoxDisplayed() {
        return isDisplayedAny(searchBox);
    }

    public String searchPlaceholder() {
        return driver.findElement(searchBox).getAttribute("placeholder");
    }

    public SearchResultsPage search(String term) {
        WebElement box = waitVisible(searchBox);
        box.clear();
        box.sendKeys(term);
        box.sendKeys(Keys.ENTER);
        try {
            new WebDriverWait(driver, Duration.ofSeconds(30)).until(d -> d.getCurrentUrl().contains("/search"));
        } catch (Exception ignored) {
            // caller asserts on the URL
        }
        return new SearchResultsPage(driver);
    }

    public void logout() {
        List<WebElement> menu = driver.findElements(accountMenu);
        if (!menu.isEmpty()) {
            try {
                new org.openqa.selenium.interactions.Actions(driver).moveToElement(menu.get(0)).perform();
            } catch (Exception ignored) {
                // fall through to JS click
            }
        }
        WebElement out = wait.until(ExpectedConditions.presenceOfElementLocated(signOutLink));
        try {
            out.click();
        } catch (Exception e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", out);
        }
    }

    public CartPage openCart() {
        driver.get(baseUrl + "/orders/shopping_cart");
        return new CartPage(driver);
    }

    public boolean isCartLinkPresent() {
        return isPresent(cartLink);
    }
}
