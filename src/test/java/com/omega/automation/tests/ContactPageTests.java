package com.omega.automation.tests;

import com.omega.automation.base.BaseTest;
import com.omega.automation.pages.ContactPage;
import com.omega.automation.utils.HealthAssert;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

public class ContactPageTests extends BaseTest {

    @Test(groups = {"smoke", "ui"}, description = "Contact page lists every Omega location, phone and email")
    public void contactDetailsPresent() {
        ContactPage contact = new ContactPage(driver).open();
        String body = contact.bodyText();
        SoftAssert sa = new SoftAssert();
        for (String loc : new String[]{"Omega East", "Omega Central", "Omega South", "Omega West LA", "Omega West SF", "Omega Canada"}) {
            sa.assertTrue(body.contains(loc), "Location missing: " + loc);
        }
        sa.assertTrue(body.contains("1-800-289-6634"), "Toll-free number missing");
        sa.assertTrue(contact.hasMailtoLink("info@omegamoulding.com"), "mailto link missing");
        sa.assertAll();
        HealthAssert.assertHealthy(driver, "Contact page");
    }
}
