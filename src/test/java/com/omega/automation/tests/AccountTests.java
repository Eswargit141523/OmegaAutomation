package com.omega.automation.tests;

import com.omega.automation.base.AuthBaseTest;
import com.omega.automation.pages.GenericPage;
import com.omega.automation.utils.HealthAssert;
import com.omega.automation.utils.SitePages;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

/** Needs credentials; skipped automatically without them. */
public class AccountTests extends AuthBaseTest {

    @DataProvider(name = "accountPages")
    public Object[][] accountPages() {
        return SitePages.ACCOUNT;
    }

    @Test(groups = {"smoke", "auth"}, description = "Signed-in header state")
    public void headerShowsSignedInState() {
        GenericPage page = new GenericPage(driver).open("/");
        Assert.assertTrue(page.isLoggedIn(), "Sign Out not shown after login; header: " + page.headerSnapshot());
    }

    @Test(groups = {"auth", "regression"}, dataProvider = "accountPages", description = "Customer page loads, stays authenticated and is healthy")
    public void accountPageLoadsHealthy(String name, String path) {
        GenericPage page = new GenericPage(driver).open(path);
        Assert.assertFalse(page.currentUrl().contains("/login"), name + " bounced a logged-in user to login: " + page.currentUrl());
        HealthAssert.assertHealthy(driver, name);
    }

    @Test(groups = {"auth", "regression"}, description = "Session persists across navigation")
    public void sessionPersists() {
        GenericPage page = new GenericPage(driver).open("/products1");
        Assert.assertTrue(page.isLoggedIn(), "Session lost on /products1");
        page.open("/contact");
        Assert.assertTrue(page.isLoggedIn(), "Session lost on /contact");
        driver.navigate().back();
        Assert.assertTrue(page.isLoggedIn(), "Session lost after browser Back");
    }

    @Test(groups = {"auth", "security"}, description = "Back button after logout does not expose account data")
    public void backAfterLogoutDoesNotLeakAccount() {
        GenericPage page = new GenericPage(driver).open("/account");
        page.logout();
        driver.navigate().back();
        driver.navigate().refresh();
        Assert.assertTrue(driver.getCurrentUrl().contains("login") || page.isSignInVisible(),
                "Account page still accessible after logout + Back: " + driver.getCurrentUrl());
    }
}
