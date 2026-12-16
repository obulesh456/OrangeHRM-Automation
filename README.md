# OrangeHRM UI Automation Framework

UI test automation for the [OrangeHRM demo](https://opensource-demo.orangehrmlive.com/) with
**Selenium 4.55, Java 11, TestNG 7.12, Maven and Allure 2**.

It covers Login, Dashboard, Admin (users, locations), PIM (employees) and Recruitment (candidates),
with positive, negative and data-driven (Excel) tests.

## Features

| Area | How |
|---|---|
| Page objects | One style: `private final By` locators + `BasePage` helpers (no PageFactory) |
| Waits | Explicit waits only. No implicit wait, no `Thread.sleep` |
| Environments | `qa` (default) and `stage`, chosen with `-Denv` |
| Secrets | Admin password only from environment variable `ORANGEHRM_ADMIN_PASSWORD`; masked in logs and reports |
| Groups | `smoke` and `regression`; `-Dgroups` works with any suite |
| Retry | Failed tests re-run `retry.count` times (`RetryAnalyzer` + `RetryTransformer`) |
| Parallel | `parallel="methods"`, 3 threads; one browser per thread (`ThreadLocal`) |
| Cross-browser | Chrome, Firefox, Edge; browser from the suite XML (`@Parameters`), local or Selenium Grid |
| Test data | Excel (Apache POI) + unique generated data (`TestDataUtils`); everything a test creates is deleted after it (`cleanupAfterTest`) |
| Reports | Allure only: steps, severity, description, screenshot on failure, environment info |
| Logs | Log4j2 to console and `logs/`; every line shows thread and test name |
| Code checks | Checkstyle (`checkstyle.xml`) runs on every build and fails it on a violation: naming, imports, braces, empty catch blocks, and framework rules (no `Thread.sleep`, no implicit wait, no `printStackTrace`, no `System.out`) |
| CI | Azure Pipelines: smoke on every push, regression nightly |

## Project structure

```
OrangeHRM-Automation/
├── src/main/java/
│   ├── base/
│   │   ├── BasePage.java          # wait/click/type helpers for all pages
│   │   └── DriverFactory.java     # Chrome/Firefox/Edge, local or Grid, ThreadLocal driver
│   ├── pages/                     # LoginPage, DashboardPage, AdminPage, AddLocationPage,
│   │                              # PIMPage, RecruitmentPage
│   └── utils/
│       ├── ConfigReader.java      # config + env files, -D overrides, secrets from env vars
│       ├── ExcelUtils.java        # Excel reader (Apache POI)
│       ├── LoggerUtils.java
│       ├── OrangeHrmApi.java      # OrangeHRM REST API: create test data, delete it after tests
│       ├── ScreenshotUtils.java
│       └── TestDataUtils.java     # unique names, e-mails, employee ids
├── src/test/java/
│   ├── base/
│   │   ├── BaseTest.java          # browser per test, loginAsAdmin(), test data clean-up
│   │   └── TestGroups.java        # "smoke", "regression"
│   ├── dataproviders/LoginDataProvider.java
│   ├── listeners/
│   │   ├── TestListener.java          # logs, screenshot to Allure, Allure environment
│   │   ├── RetryAnalyzer.java         # re-runs failed tests
│   │   ├── RetryTransformer.java      # adds RetryAnalyzer to every test
│   │   └── GroupsFromCommandLine.java # -Dgroups support
│   └── tests/                     # LoginTests, DashboardTests, AdminTests, PIMTests,
│                                  # RecruitmentTests, AddLocationTests, AddLocationNegativeTests
├── src/test/resources/
│   ├── config/
│   │   ├── config.properties      # common settings
│   │   ├── qa.properties          # url, username for qa
│   │   └── stage.properties       # url, username for stage
│   ├── testdata/TestData.xlsx     # Login sheet
│   ├── allure.properties
│   └── log4j2.xml
├── testng.xml                     # all tests (default)
├── smoke.xml                      # smoke group
├── regression.xml                 # regression group
├── cross-browser.xml              # Login + Dashboard smoke tests on Chrome, Firefox and Edge
├── testng-negative.xml            # Add Location negative tests only
├── docker-compose.yml             # local Selenium Grid: hub + Chrome, Firefox, Edge nodes
├── checkstyle.xml                 # code rules, checked on every build
└── azure-pipelines.yml
```

## Prerequisites

- Java 11 or newer
- Maven 3.6+
- Chrome (Firefox and Edge only for cross-browser runs).
- Drivers come from Selenium Manager (built into Selenium): it finds the driver for the installed
  browser, and downloads a browser that is missing (for example Firefox). No WebDriverManager, no driver files.
- Docker, only for the local Selenium Grid.

## Credentials

The admin password is **not** stored in any file or in Git.
Set the environment variable `ORANGEHRM_ADMIN_PASSWORD` before running tests:

```bash
# PowerShell (current window only)
$env:ORANGEHRM_ADMIN_PASSWORD = "<password>"

# Git Bash / Linux / macOS
export ORANGEHRM_ADMIN_PASSWORD="<password>"
```

- If it is not set, tests fail at once with a clear message.
- In Excel test data, write `${ORANGEHRM_ADMIN_PASSWORD}` instead of the real password.
- Passwords show as `********` in logs and are never stored in Allure results (steps that take a password
  use `Allure.step(...)` without arguments: `@Step` would store every argument, even "masked" ones).
- CI: add `ORANGEHRM_ADMIN_PASSWORD` as a secret pipeline variable in Azure Pipelines (Edit > Variables > Keep this value secret).

## Running tests

```bash
mvn clean test                                   # all tests (testng.xml), qa, Chrome
mvn clean test -DsuiteXmlFile=smoke.xml          # smoke suite
mvn clean test -DsuiteXmlFile=regression.xml     # regression suite
mvn clean test -DsuiteXmlFile=cross-browser.xml  # Login + Dashboard smoke tests on Chrome, Firefox, Edge
mvn checkstyle:check                             # code rules only
```

Options (combine as needed):

| Option | Meaning | Default |
|---|---|---|
| `-Denv=stage` | environment (`qa`, `stage`) | `qa` |
| `-Dgroups=smoke` | run only these groups (comma separated); overrides the suite's groups | from suite |
| `-Dbrowser=firefox` | browser for all tests; overrides the suite XML | suite XML, then config |
| `-Dheadless=true` | no browser window (1920x1080) | `false` |
| `-Dretry.count=0` | retries for a failed test | `1` |
| `-Dgrid=true -DgridUrl=http://host:4444` | run on Selenium Grid | local |

Any key from `config.properties` can be overridden with `-Dkey=value`.

### Selenium Grid (Docker)

```bash
docker compose up -d                                         # hub + Chrome, Firefox, Edge nodes
mvn clean test -Dgrid=true -DsuiteXmlFile=smoke.xml          # gridUrl defaults to http://localhost:4444
mvn clean test -Dgrid=true -DsuiteXmlFile=cross-browser.xml
docker compose down
```

Grid UI: http://localhost:4444. Image versions in `docker-compose.yml` match the Selenium version in `pom.xml`.

## Configuration

- `config.properties`: browser, headless, `timeout` (explicit wait), `page.load.timeout`,
  `testdata.path`, `retry.count`.
- `qa.properties` / `stage.properties`: `url`, `valid.username`.
  `stage.properties` points to the demo site until a stage server exists: change its `url`.
- Lookup order: `-Dkey` > environment file > `config.properties`.
  A missing required key stops the run with a message that names the key and the files.

## Reports, screenshots and logs

```bash
mvn allure:serve    # build the report and open it in the browser
mvn allure:report   # build it into target/site/allure-maven-plugin
```

- Raw results: `target/allure-results` (includes `environment.properties`: env, url, browser, Java, OS).
- Each test shows its steps (`@Step` on page methods), severity, description and feature.
- On failure: a screenshot is attached to the Allure test and saved in `screenshots/`.
- Logs: `logs/application.log`, format `time [thread] [test] LEVEL - message`.
- `@Step` needs the AspectJ agent, which the Surefire `argLine` in `pom.xml` adds.

## Writing a new test

1. Add locators and actions to a page in `src/main/java/pages` (extend `BasePage`, use `By`,
   put `@Step` on public actions).
2. Add a test class in `src/test/java/tests` that extends `BaseTest`.
3. Start with `loginAsAdmin()`, use `getDriver()` for new pages, and `TestDataUtils` for data you create.
   Call `cleanupAfterTest(...)` before each step that creates data, so it is deleted after the test.
   To set up data quickly, create it through `api()` (OrangeHRM REST API) instead of the UI.
4. Add `groups = {TestGroups.REGRESSION}` (and `TestGroups.SMOKE` for key checks),
   `@Severity`, `@Description`, and the class to the suite XML files.
5. Do not store anything in fields of the test class: tests run in parallel.

## CI (Azure Pipelines)

| Trigger | Suite |
|---|---|
| Every push (any branch), PR to `main` | `smoke.xml` |
| Nightly 02:00 IST (20:30 UTC) on `main` | `regression.xml` |

The pipeline (`azure-pipelines.yml`) runs headless Chrome on Java 11 with `-Denv=qa`. It builds the
Allure HTML report even when tests fail, and keeps the Allure report/results, screenshots and logs
as build artifacts.
