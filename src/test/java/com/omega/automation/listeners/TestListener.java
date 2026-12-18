package com.omega.automation.listeners;

import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.omega.automation.driver.DriverFactory;
import com.omega.automation.utils.ScreenshotUtils;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.util.Arrays;

/** Writes the Extent report (with screenshots) and a flat defects.csv of every failure. */
public class TestListener implements ITestListener {

    private static final ThreadLocal<ExtentTest> CURRENT = new ThreadLocal<>();
    private static final Path DEFECTS = Path.of("target", "defects.csv");

    /** Lets tests add their own steps/notes to the report. */
    public static ExtentTest log() {
        return CURRENT.get();
    }

    @Override
    public void onTestStart(ITestResult r) {
        String name = r.getMethod().getMethodName();
        if (r.getParameters().length > 0) {
            name += " " + Arrays.toString(r.getParameters());
        }
        ExtentTest t = ExtentManager.get().createTest(name, r.getMethod().getDescription());
        t.assignCategory(r.getTestClass().getRealClass().getSimpleName());
        if (r.getMethod().getGroups().length > 0) {
            t.assignCategory(r.getMethod().getGroups());
        }
        CURRENT.set(t);
    }

    @Override
    public void onTestSuccess(ITestResult r) {
        CURRENT.get().pass("Passed");
        TestCaseReport.add(r, "PASS");
    }

    @Override
    public void onTestFailure(ITestResult r) {
        ExtentTest t = CURRENT.get();
        String shot = DriverFactory.get() == null ? null : ScreenshotUtils.base64(DriverFactory.get());
        if (shot != null) {
            t.fail(r.getThrowable(), MediaEntityBuilder.createScreenCaptureFromBase64String(shot, "Failure screenshot").build());
        } else {
            t.fail(r.getThrowable());
        }
        appendDefect(r);
        TestCaseReport.add(r, "FAIL");
    }

    @Override
    public void onTestSkipped(ITestResult r) {
        ExtentTest t = CURRENT.get();
        if (t == null) {
            t = ExtentManager.get().createTest(r.getMethod().getMethodName());
        }
        if (r.wasRetried()) {
            t.warning("Failed - retrying once to rule out flakiness: " + firstLine(r.getThrowable()));
        } else {
            TestCaseReport.add(r, "SKIP");
        }
        t.skip(r.getThrowable() != null ? r.getThrowable().getMessage() : "Skipped");
    }

    @Override
    public void onFinish(ITestContext ctx) {
        ExtentManager.get().flush();
        TestCaseReport.write();
    }

    private static synchronized void appendDefect(ITestResult r) {
        try {
            Files.createDirectories(DEFECTS.getParent());
            if (Files.notExists(DEFECTS)) {
                Files.writeString(DEFECTS, "time,class,test,message\n", StandardOpenOption.CREATE);
            }
            String msg = r.getThrowable() == null ? "" : r.getThrowable().getMessage();
            msg = msg == null ? "" : msg.replace("\"", "'").replaceAll("\\s*\\R\\s*", " | ");
            String line = String.format("%s,%s,\"%s\",\"%s\"%n", LocalDateTime.now(),
                    r.getTestClass().getRealClass().getSimpleName(),
                    r.getMethod().getMethodName() + (r.getParameters().length > 0 ? Arrays.toString(r.getParameters()) : ""),
                    msg);
            Files.writeString(DEFECTS, line, StandardOpenOption.APPEND);
        } catch (IOException ignored) {
            // reporting must never break the run
        }
    }

    private static String firstLine(Throwable t) {
        if (t == null || t.getMessage() == null) {
            return "";
        }
        return t.getMessage().split("\\R")[0];
    }
}
