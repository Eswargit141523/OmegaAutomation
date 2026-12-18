# Omega Moulding UI Automation

Selenium 4 + Java 17 + Maven + TestNG + Page Object Model + Extent Reports, wired for GitHub and Jenkins
(nightly cron and a daily e-mailed report).

Application under test: https://omega.cloud.enliv.com/

## Layout

```
src/test/java/com/omega/automation
  config/      ConfigReader        -D flag > env var > config.properties
  driver/      DriverFactory       ThreadLocal driver (chrome | firefox | edge, headless option)
  base/        BaseTest, AuthBaseTest (auto sign-in, skips if no credentials)
  pages/       POM classes (BasePage holds the shared header)
  utils/       PageHealthChecker (generic defect detector), HttpUtils, SitePages, HealthAssert
  listeners/   TestListener (Extent + screenshots + defects.csv), RetryTransformer (1 retry)
  tests/       Home, Login, Search, ProductDetail, Contact, PageQuality, Security, Responsive, Account, Cart
src/test/resources  config.properties, testng-regression.xml, testng-smoke.xml
Jenkinsfile
```

## What is checked

| Area | Examples |
|---|---|
| Functional UI | header/footer, search (keyword, part#, empty, no-result, sort, filters), categories, product detail, contact, login/logout |
| Defect sweep (every public page) | console errors, broken images, mixed content, error text, empty title, load time over threshold; warnings for alt/label/lang/viewport/h1/duplicate ids |
| Links | every home-page link and the catalog PDFs return < 400; unknown URL returns 404 |
| Security hygiene | HTTP to HTTPS redirect, security headers, protected pages need login, cookie flags, injection and XSS payloads in login/search, sensitive paths |
| Responsive | no horizontal overflow at mobile / tablet / laptop on key pages |
| Authenticated (needs credentials) | all account pages, session persistence, logout and Back, cart |

A failed test is a candidate defect. Each failure is in the Extent report (with screenshot) and in `target/defects.csv`.

## Run locally

Credentials are never stored in the repo. Pass them at run time:

```powershell
mvn clean test '-Domega.account=YOUR_ACCOUNT' '-Domega.password=YOUR_PASSWORD'
```

(In PowerShell, quote every `-D...` argument or it is split at the dots.)

Without credentials the public tests run and the authenticated ones are skipped.

```powershell
mvn clean test '-Dsuite=src/test/resources/testng-smoke.xml' '-Dbrowser=chrome' '-Dheadless=true'
```

Reports: `target/extent-report/OmegaAutomationReport.html`, `target/defects.csv`.

## GitHub

```powershell
git init
git add .
git commit -m "Initial Omega automation framework"
git branch -M main
git remote add origin https://github.com/<you>/omega-automation.git
git push -u origin main
```

## Jenkins: nightly run and daily e-mail

1. Plugins: Git, Pipeline, JUnit, HTML Publisher, Email Extension.
2. Global tools: Maven named `Maven3`, JDK named `JDK17` (or edit the Jenkinsfile).
3. Manage Jenkins > System: set the SMTP server (Extended E-mail Notification) so mail can be sent.
4. Credentials: add a *Username with password* credential, id `omega-login` (account number as username).
5. New Item > Pipeline > *Pipeline script from SCM* > your GitHub repo, branch `main`, script path `Jenkinsfile`.
6. Run once manually so Jenkins reads the `cron('H 7 * * *')` trigger and the build parameters. After that it runs daily.
7. Change the recipient with the `RECIPIENTS` parameter default in the Jenkinsfile (comma separated).
8. Optional: add a GitHub webhook so each push also triggers a smoke run.
