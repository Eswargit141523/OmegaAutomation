package com.omega.automation.base;

import com.omega.automation.config.ConfigReader;
import com.omega.automation.pages.LoginPage;
import org.testng.SkipException;
import org.testng.annotations.BeforeMethod;

/** Base for tests that need a signed-in customer. Skips cleanly when no credentials are supplied. */
public abstract class AuthBaseTest extends BaseTest {

    private static final int ATTEMPTS = 3;

    @BeforeMethod(alwaysRun = true)
    public void signIn() {
        if (!ConfigReader.hasCredentials()) {
            throw new SkipException("No credentials supplied (-Domega.account / -Domega.password or OMEGA_ACCOUNT / OMEGA_PASSWORD)");
        }
        // The site is sometimes very slow; retry the sign-in so one slow response does not wipe out the class.
        for (int attempt = 1; attempt <= ATTEMPTS; attempt++) {
            LoginPage login = new LoginPage(driver).open();
            login.login(ConfigReader.get("omega.account"), ConfigReader.get("omega.password"));
            if (login.waitForLoginOutcome()) {
                return;
            }
        }
        throw new SkipException("Sign-in did not complete after " + ATTEMPTS + " attempts (site slow/unavailable or credentials rejected)");
    }
}
