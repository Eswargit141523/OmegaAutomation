package com.omega.automation.base;

import com.omega.automation.config.ConfigReader;
import com.omega.automation.driver.DriverFactory;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

/** Fresh browser per test method: isolates sessions and makes parallel runs safe. */
public abstract class BaseTest {

    protected WebDriver driver;
    protected final String baseUrl = ConfigReader.baseUrl();

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        driver = DriverFactory.init();
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        DriverFactory.quit();
    }

    protected void open(String path) {
        driver.get(path.startsWith("http") ? path : baseUrl + path);
    }
}
