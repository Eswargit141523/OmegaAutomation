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

Credentials are never committed. Pick one of these (highest priority first):

1. `-Domega.account=... -Domega.password=...` on the command line
2. Environment variables `OMEGA_ACCOUNT` / `OMEGA_PASSWORD`
3. A git-ignored `config.local.properties` in the project root:

```properties
omega.account=YOUR_ACCOUNT
omega.password=YOUR_PASSWORD
```

Never put real credentials in `src/test/resources/config.properties` (it is tracked).

```powershell
mvn clean test '-Dheadless=true'
```

In PowerShell quote every `-D...` argument. In cmd.exe do not use quotes: `mvn clean test -Dheadless=true`.

Without credentials the public tests run and the authenticated ones are skipped. Smoke suite:

```powershell
mvn clean test '-Dsuite=src/test/resources/testng-smoke.xml' '-Dheadless=true'
```

Run one test: `mvn test '-Dtest=SearchTests#filterPanelPresent'`.

Outputs in `target/`: `extent-report/OmegaAutomationReport.html`, `testcase-report.html` and `.csv` (pass/fail per test case), `defects.csv` (failures only).
Local runs end in BUILD SUCCESS even when tests fail (`testFailureIgnore=true`); read the reports for results.

## GitHub

Repository: https://github.com/Eswargit141523/OmegaAutomation (branch `master`).

```powershell
git add .
git commit -m "Describe your change"
git push
```

## Jenkins: nightly run and daily e-mail

The `Jenkinsfile` runs the regression suite every day (`cron('H 7 * * *')`, about 07:00 on the Jenkins server's time zone), publishes the reports and e-mails them.

### 1. Prerequisites on the Jenkins server
- Chrome installed on the build agent (tests run headless).
- Plugins: Git, Pipeline, JUnit, HTML Publisher, Email Extension (plus Credentials Binding, normally bundled).

### 2. One-time Jenkins configuration
1. **Manage Jenkins > Tools**: add a Maven installation named `Maven3` and a JDK named `JDK17`. If you use other names, edit the `tools` block in the `Jenkinsfile`.
2. **Manage Jenkins > System > Extended E-mail Notification**: set the SMTP server, port and, if required, SMTP credentials. For Gmail use `smtp.gmail.com`, port 465 with SSL (or 587 with TLS) and an app password.
3. **Manage Jenkins > Credentials > (global) > Add Credentials**:
   - Kind: *Username with password*
   - ID: `omega-login` (must match exactly)
   - Username: your Omega account number; Password: your Omega password

### 3. Create the job
1. **New Item** > name `OmegaAutomation` > **Pipeline**.
2. Under *Pipeline*, choose **Pipeline script from SCM**.
3. SCM: **Git**, Repository URL `https://github.com/Eswargit141523/OmegaAutomation.git`, Branch `*/master`. If the repository is private, add GitHub credentials (username and a personal access token).
4. Script Path: `Jenkinsfile`. Save.

### 4. First run
1. Click **Build Now** once so Jenkins reads the cron trigger and parameters from the `Jenkinsfile`.
2. From then on use **Build with Parameters**.
3. A full run takes about 12 minutes. When it finishes you should get:
   - an e-mail to the recipient with `OmegaAutomationReport.html`, `testcase-report.html`, `testcase-report.csv` and `defects.csv` attached
   - the same files under **Build Artifacts**, and the Extent report under the **HTML report** link
   - test trends from the JUnit results

### 5. Change the schedule or recipients
- Recipients: edit the default of the `RECIPIENTS` parameter in the `Jenkinsfile` (comma separated), or override it per run.
- Schedule: edit `cron('H 7 * * *')` and push. The `H` lets Jenkins pick a minute so jobs do not all start at once.

### 6. Troubleshooting
| Symptom | Fix |
|---|---|
| No e-mail arrives | Check SMTP settings under Extended E-mail Notification, spam folder, and the build console for `emailext` errors |
| Authenticated tests are skipped | Credential `omega-login` is missing or the id is wrong |
| `Tool type "maven" does not have an install of "Maven3"` | Tool names in Jenkins differ from the `Jenkinsfile` |
| Browser fails to start | Chrome is not installed on the agent |
| Build is green but tests failed | Expected: failures are reported, not fatal. Read the reports |

### 7. Optional: run on every push
Add a GitHub webhook to `http://<jenkins-host>/github-webhook/` (needs the GitHub plugin) and enable *GitHub hook trigger for GITScm polling* on the job.
