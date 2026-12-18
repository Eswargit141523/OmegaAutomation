package com.omega.automation.utils;

import com.omega.automation.listeners.TestListener;
import org.openqa.selenium.WebDriver;
import org.testng.Assert;

public final class HealthAssert {

    private HealthAssert() {
    }

    /** Runs the generic page checks; warnings go to the report, defects fail the test with every finding listed. */
    public static void assertHealthy(WebDriver driver, String label) {
        PageHealthChecker.Result r = PageHealthChecker.check(driver);
        if (TestListener.log() != null) {
            TestListener.log().info(label + " loaded in " + r.loadMs + " ms");
            r.warnings.forEach(w -> TestListener.log().warning(w));
        }
        Assert.assertTrue(r.clean(), label + " [" + driver.getCurrentUrl() + "] has defects:\n - "
                + String.join("\n - ", r.defects));
    }
}
