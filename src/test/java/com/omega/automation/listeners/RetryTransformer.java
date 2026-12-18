package com.omega.automation.listeners;

import com.omega.automation.config.ConfigReader;
import org.testng.IAnnotationTransformer;
import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;
import org.testng.SkipException;
import org.testng.annotations.ITestAnnotation;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

/** Applies a single retry to every test so transient network blips are not reported as defects. */
public class RetryTransformer implements IAnnotationTransformer {

    public static class Retry implements IRetryAnalyzer {
        private int attempts = 0;

        @Override
        public boolean retry(ITestResult result) {
            if (result.getThrowable() instanceof SkipException) {
                return false;
            }
            return attempts++ < ConfigReader.getInt("retry.count", 1);
        }
    }

    @Override
    public void transform(ITestAnnotation annotation, Class testClass, Constructor testConstructor, Method testMethod) {
        annotation.setRetryAnalyzer(Retry.class);
    }
}
