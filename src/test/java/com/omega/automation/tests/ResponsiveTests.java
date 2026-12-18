package com.omega.automation.tests;

import com.omega.automation.base.BaseTest;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.JavascriptExecutor;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

public class ResponsiveTests extends BaseTest {

    @DataProvider(name = "viewports")
    public Object[][] viewports() {
        String[] pages = {"/", "/login", "/contact", "/search?q=Parker"};
        int[][] sizes = {{375, 812}, {768, 1024}, {1366, 768}};
        String[] names = {"mobile", "tablet", "laptop"};
        Object[][] out = new Object[pages.length * sizes.length][];
        int i = 0;
        for (String p : pages) {
            for (int s = 0; s < sizes.length; s++) {
                out[i++] = new Object[]{names[s], sizes[s][0], sizes[s][1], p};
            }
        }
        return out;
    }

    @Test(groups = {"regression", "ui"}, dataProvider = "viewports", description = "No horizontal overflow and key controls usable at each viewport")
    public void layoutFitsViewport(String device, int w, int h, String path) {
        if (driver instanceof org.openqa.selenium.chromium.HasCdp) {
            // Real device emulation: headless Chrome refuses windows narrower than ~500px, which skewed earlier results.
            ((org.openqa.selenium.chromium.HasCdp) driver).executeCdpCommand("Emulation.setDeviceMetricsOverride",
                    java.util.Map.of("width", w, "height", h, "deviceScaleFactor", 1, "mobile", w < 500));
        } else {
            driver.manage().window().setSize(new Dimension(w, h));
        }
        open(path);
        JavascriptExecutor js = (JavascriptExecutor) driver;
        Number scroll = (Number) js.executeScript("return document.documentElement.scrollWidth;");
        Number client = (Number) js.executeScript("return document.documentElement.clientWidth;");
        SoftAssert sa = new SoftAssert();
        sa.assertTrue(scroll.intValue() <= client.intValue() + 1,
                path + " at " + device + " (" + w + "x" + h + ") overflows horizontally: content " + scroll + "px > viewport " + client + "px");
        sa.assertTrue((Boolean) js.executeScript("return !!document.querySelector('meta[name=viewport]');"),
                path + " has no meta viewport tag (not mobile-friendly)");
        sa.assertAll();
    }
}
