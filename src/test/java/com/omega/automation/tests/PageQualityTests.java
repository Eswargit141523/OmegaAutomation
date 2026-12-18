package com.omega.automation.tests;

import com.omega.automation.base.BaseTest;
import com.omega.automation.pages.GenericPage;
import com.omega.automation.utils.HealthAssert;
import com.omega.automation.utils.HttpUtils;
import com.omega.automation.utils.SitePages;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.net.URI;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** Sweeps every known public page for generic defects, and crawls links for breakage. */
public class PageQualityTests extends BaseTest {

    @DataProvider(name = "publicPages", parallel = false)
    public Object[][] publicPages() {
        return SitePages.PUBLIC;
    }

    @Test(groups = {"regression", "quality"}, dataProvider = "publicPages", description = "Public page loads and has no console/image/load defects")
    public void publicPageIsHealthy(String name, String path) {
        new GenericPage(driver).open(path);
        HealthAssert.assertHealthy(driver, name);
    }

    @Test(groups = {"regression", "quality"}, description = "Every link on the home page resolves (no 4xx/5xx)")
    public void homePageLinksAreNotBroken() {
        driver.get(baseUrl + "/");
        Set<String> urls = collectLinks();
        List<String> broken = new ArrayList<>();
        for (String u : urls) {
            int s = HttpUtils.status(u);
            if (s == -1 || s >= 400) {
                broken.add(s + "  " + u);
            }
        }
        Assert.assertTrue(broken.isEmpty(), broken.size() + " broken link(s) of " + urls.size() + " checked:\n - " + String.join("\n - ", broken));
    }

    @Test(groups = {"regression", "quality"}, description = "Footer/catalog PDFs are downloadable")
    public void catalogPdfLinksWork() {
        driver.get(baseUrl + "/resources/catalogs");
        Set<String> pdfs = new LinkedHashSet<>();
        for (WebElement a : driver.findElements(By.cssSelector("a[href*='.pdf']"))) {
            pdfs.add(a.getAttribute("href"));
        }
        Assert.assertFalse(pdfs.isEmpty(), "No PDF links found on catalogs page");
        List<String> broken = new ArrayList<>();
        for (String p : pdfs) {
            int s = HttpUtils.status(p.split("#")[0]);
            if (s == -1 || s >= 400) {
                broken.add(s + "  " + p);
            }
        }
        Assert.assertTrue(broken.isEmpty(), "Broken PDFs:\n - " + String.join("\n - ", broken));
    }

    @Test(groups = {"regression", "quality"}, description = "Unknown URL returns a proper not-found page")
    public void unknownUrlReturns404Page() throws Exception {
        int status = HttpUtils.status(baseUrl + "/this-page-does-not-exist-" + System.currentTimeMillis());
        Assert.assertTrue(status == 404 || status == 410, "Unknown URL returned HTTP " + status + " (expected 404)");
    }

    private Set<String> collectLinks() {
        Set<String> out = new LinkedHashSet<>();
        for (WebElement a : driver.findElements(By.cssSelector("a[href]"))) {
            String h = a.getAttribute("href");
            if (h == null || !(h.startsWith("http://") || h.startsWith("https://"))) {
                continue;
            }
            try {
                URI u = URI.create(h.split("#")[0]);
                if (u.getHost() != null && !h.endsWith("/logout") && !u.getPath().endsWith("/logout")) {
                    out.add(u.toString());
                }
            } catch (IllegalArgumentException ignored) {
                // malformed href: reported by the link check below via status -1 only if parseable
            }
        }
        return out;
    }
}
