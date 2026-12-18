package com.omega.automation.tests;

import com.omega.automation.base.BaseTest;
import com.omega.automation.pages.HomePage;
import com.omega.automation.utils.HealthAssert;
import org.testng.Assert;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

public class HomePageTests extends BaseTest {

    @Test(groups = {"smoke", "ui"}, description = "Home page loads with correct title and is healthy")
    public void homePageLoadsAndIsHealthy() {
        HomePage home = new HomePage(driver).open();
        Assert.assertTrue(home.title().toLowerCase().contains("omega"), "Title was: " + home.title());
        HealthAssert.assertHealthy(driver, "Home page");
    }

    @Test(groups = {"smoke", "ui"}, description = "Primary navigation links are present")
    public void primaryNavigationPresent() {
        HomePage home = new HomePage(driver).open();
        SoftAssert sa = new SoftAssert();
        for (String link : new String[]{"Products", "Specials", "New Collections", "Resources", "Account", "Contact", "Home"}) {
            sa.assertTrue(home.hasLinkWithText(link), "Missing header link: " + link);
        }
        sa.assertAll();
    }

    @Test(groups = {"ui"}, description = "Footer links are present")
    public void footerLinksPresent() {
        HomePage home = new HomePage(driver).open();
        SoftAssert sa = new SoftAssert();
        for (String link : new String[]{"Catalogs", "My Account Info", "New Account", "Privacy Policy"}) {
            sa.assertTrue(home.hasFooterLink(link), "Missing footer link: " + link);
        }
        sa.assertAll();
    }

    @Test(groups = {"smoke", "ui"}, description = "Search box and placeholder")
    public void searchBoxPresent() {
        HomePage home = new HomePage(driver).open();
        Assert.assertTrue(home.isSearchBoxDisplayed(), "Search box not visible");
        Assert.assertTrue(home.searchPlaceholder().toLowerCase().contains("search"), "Placeholder: " + home.searchPlaceholder());
    }

    @Test(groups = {"ui"}, description = "Logo is present and cart link exists")
    public void logoAndCartPresent() {
        HomePage home = new HomePage(driver).open();
        SoftAssert sa = new SoftAssert();
        sa.assertTrue(home.isLogoPresent(), "Logo link/image missing");
        sa.assertTrue(home.isCartLinkPresent(), "Cart link missing");
        sa.assertAll();
    }

    @Test(groups = {"ui"}, description = "Language switcher offers English and Spanish")
    public void languageOptionsPresent() {
        HomePage home = new HomePage(driver).open();
        SoftAssert sa = new SoftAssert();
        sa.assertTrue(home.hasLinkWithText("English"), "English option missing");
        sa.assertTrue(home.hasLinkWithText("Spanish"), "Spanish option missing");
        sa.assertAll();
    }

    @Test(groups = {"ui"}, description = "Anonymous visitor sees Sign In, not signed-in state")
    public void anonymousStateShowsSignIn() {
        HomePage home = new HomePage(driver).open();
        Assert.assertTrue(home.isSignInVisible(), "Sign In link not visible for anonymous visitor");
        Assert.assertFalse(home.isLoggedIn(), "Sign Out visible although nobody is logged in");
    }
}
