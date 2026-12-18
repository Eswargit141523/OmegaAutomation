package com.omega.automation.listeners;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import com.omega.automation.config.ConfigReader;

public final class ExtentManager {

    public static final String REPORT_PATH = "target/extent-report/OmegaAutomationReport.html";
    private static ExtentReports extent;

    private ExtentManager() {
    }

    public static synchronized ExtentReports get() {
        if (extent == null) {
            ExtentSparkReporter spark = new ExtentSparkReporter(REPORT_PATH);
            spark.config().setDocumentTitle("Omega Moulding - Automation Report");
            spark.config().setReportName("Omega Moulding UI Regression");
            spark.config().setTheme(Theme.STANDARD);
            spark.config().setTimeStampFormat("dd MMM yyyy HH:mm:ss");
            extent = new ExtentReports();
            extent.attachReporter(spark);
            extent.setSystemInfo("Application", ConfigReader.baseUrl());
            extent.setSystemInfo("Browser", ConfigReader.get("browser") + (ConfigReader.getBool("headless") ? " (headless)" : ""));
            extent.setSystemInfo("OS", System.getProperty("os.name"));
            extent.setSystemInfo("Java", System.getProperty("java.version"));
            extent.setSystemInfo("Credentials supplied", String.valueOf(ConfigReader.hasCredentials()));
        }
        return extent;
    }
}
