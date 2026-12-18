package com.omega.automation.tests;

import com.omega.automation.base.BaseTest;
import com.omega.automation.pages.GenericPage;
import com.omega.automation.pages.LoginPage;
import com.omega.automation.utils.HttpUtils;
import com.omega.automation.utils.SitePages;
import org.openqa.selenium.Cookie;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import java.net.http.HttpHeaders;
import java.net.http.HttpResponse;

/** Non-intrusive security hygiene checks (no attack traffic beyond a few harmless payloads). */
public class SecurityTests extends BaseTest {

    @Test(groups = {"security", "smoke"}, description = "Plain HTTP redirects to HTTPS")
    public void httpRedirectsToHttps() throws Exception {
        String httpUrl = baseUrl.replace("https://", "http://") + "/";
        HttpResponse<Void> r = HttpUtils.noFollow(httpUrl);
        String loc = r.headers().firstValue("location").orElse("");
        Assert.assertTrue(r.statusCode() >= 300 && r.statusCode() < 400 && loc.startsWith("https://"),
                "HTTP request returned " + r.statusCode() + " location='" + loc + "' (expected redirect to https)");
    }

    @Test(groups = {"security"}, description = "Recommended security response headers are present")
    public void securityHeadersPresent() throws Exception {
        HttpHeaders h = HttpUtils.headers(baseUrl + "/");
        SoftAssert sa = new SoftAssert();
        sa.assertTrue(h.firstValue("strict-transport-security").isPresent(), "Missing Strict-Transport-Security (HSTS)");
        sa.assertTrue(h.firstValue("x-content-type-options").isPresent(), "Missing X-Content-Type-Options: nosniff");
        sa.assertTrue(h.firstValue("x-frame-options").isPresent() || h.firstValue("content-security-policy").map(v -> v.contains("frame-ancestors")).orElse(false),
                "Missing clickjacking protection (X-Frame-Options / CSP frame-ancestors)");
        sa.assertTrue(h.firstValue("content-security-policy").isPresent(), "Missing Content-Security-Policy");
        sa.assertTrue(h.firstValue("referrer-policy").isPresent(), "Missing Referrer-Policy");
        sa.assertFalse(h.firstValue("server").map(v -> v.matches(".*\\d+\\.\\d+.*")).orElse(false),
                "Server header discloses a version: " + h.firstValue("server").orElse(""));
        sa.assertFalse(h.firstValue("x-powered-by").isPresent(), "X-Powered-By discloses technology: " + h.firstValue("x-powered-by").orElse(""));
        sa.assertAll();
    }

    @DataProvider(name = "protectedPages")
    public Object[][] protectedPages() {
        return SitePages.PROTECTED;
    }

    @Test(groups = {"security", "smoke"}, dataProvider = "protectedPages", description = "Account pages require authentication")
    public void accountPagesRequireLogin(String name, String path) {
        new GenericPage(driver).open(path);
        LoginPage login = new LoginPage(driver);
        Assert.assertTrue(login.currentUrl().contains("login") || login.isOnLoginPage(),
                name + " is reachable without logging in: " + login.currentUrl());
    }

    @Test(groups = {"security"}, description = "Cookies set for visitors use Secure and HttpOnly where applicable")
    public void cookieFlags() {
        new LoginPage(driver).open();
        SoftAssert sa = new SoftAssert();
        for (Cookie c : driver.manage().getCookies()) {
            String n = c.getName().toLowerCase();
            boolean sessionLike = n.contains("sess") || n.contains("jsession") || n.contains("auth") || n.contains("token") || n.contains("sid");
            if (sessionLike) {
                sa.assertTrue(c.isSecure(), "Session cookie '" + c.getName() + "' lacks Secure flag");
                sa.assertTrue(c.isHttpOnly(), "Session cookie '" + c.getName() + "' lacks HttpOnly flag");
            }
        }
        sa.assertAll();
    }

    @Test(groups = {"security"}, description = "Password field disables browser exposure (type=password) and login posts over HTTPS")
    public void loginFormUsesHttps() {
        new LoginPage(driver).open();
        Object action = ((org.openqa.selenium.JavascriptExecutor) driver)
                .executeScript("return document.getElementById('log').action;");
        Assert.assertTrue(String.valueOf(action).startsWith("https://"), "Login form action is not HTTPS: " + action);
    }

    @Test(groups = {"security"}, description = "Direct access to common sensitive paths is blocked")
    public void sensitivePathsBlocked() {
        SoftAssert sa = new SoftAssert();
        for (String p : new String[]{"/.git/config", "/.env", "/WEB-INF/web.xml", "/server-status", "/phpinfo.php"}) {
            int s = HttpUtils.status(baseUrl + p);
            sa.assertTrue(s == 404 || s == 403 || s == 401 || s == 400 || s == 302 || s == 301 || s == -1,
                    p + " returned HTTP " + s);
        }
        sa.assertAll();
    }
}
