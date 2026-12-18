package com.omega.automation.driver;

import com.omega.automation.config.ConfigReader;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.logging.LogType;
import org.openqa.selenium.logging.LoggingPreferences;

import java.time.Duration;
import java.util.logging.Level;

/** Thread-safe WebDriver provider. Selenium Manager resolves the browser driver automatically. */
public final class DriverFactory {

    private static final ThreadLocal<WebDriver> TL = new ThreadLocal<>();

    private DriverFactory() {
    }

    public static WebDriver get() {
        return TL.get();
    }

    public static WebDriver init() {
        String browser = ConfigReader.get("browser").toLowerCase();
        boolean headless = ConfigReader.getBool("headless");
        WebDriver driver;
        switch (browser) {
            case "firefox" -> {
                FirefoxOptions o = new FirefoxOptions();
                if (headless) {
                    o.addArguments("-headless");
                }
                driver = new FirefoxDriver(o);
            }
            case "edge" -> {
                EdgeOptions o = new EdgeOptions();
                if (headless) {
                    o.addArguments("--headless=new");
                }
                o.addArguments("--window-size=1920,1080");
                driver = new EdgeDriver(o);
            }
            default -> {
                ChromeOptions o = new ChromeOptions();
                if (headless) {
                    o.addArguments("--headless=new");
                }
                o.addArguments("--window-size=1920,1080", "--no-sandbox", "--disable-dev-shm-usage",
                        "--disable-notifications", "--remote-allow-origins=*");
                LoggingPreferences logs = new LoggingPreferences();
                logs.enable(LogType.BROWSER, Level.ALL);
                o.setCapability("goog:loggingPrefs", logs);
                driver = new ChromeDriver(o);
            }
        }
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(60));
        if (headless) {
            driver.manage().window().setSize(new Dimension(1920, 1080));
        } else {
            driver.manage().window().maximize();
        }
        TL.set(driver);
        return driver;
    }

    public static void quit() {
        WebDriver d = TL.get();
        if (d != null) {
            try {
                d.quit();
            } catch (Exception ignored) {
                // browser already gone
            }
            TL.remove();
        }
    }
}
