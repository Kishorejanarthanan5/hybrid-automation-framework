# Hybrid Automation Framework

[![Tests](https://github.com/Kishorejanarthanan5/hybrid-automation-framework/actions/workflows/tests.yml/badge.svg)](https://github.com/Kishorejanarthanan5/hybrid-automation-framework/actions/workflows/tests.yml)

A UI + API test automation framework for [automationexercise.com](https://automationexercise.com), built with Java, Selenium WebDriver, REST Assured and TestNG.

It covers three kinds of tests:

- **UI tests** that drive the browser through Page Objects
- **API tests** that hit the REST endpoints directly, including a full CRUD lifecycle
- **Hybrid tests** that combine both layers: the API sets up test data or acts as the source of truth, and the UI verifies what the user sees

Around them: Extent HTML reports with screenshots on failure, Log4j2 logging, a retry policy that keeps flaky tests visible, parallel execution, a cross-browser suite (Chrome, Firefox, Edge), and a GitHub Actions pipeline that runs the suite headless on every push.

## Tech Stack

| Area | Tool |
|------|------|
| Language | Java 17 |
| Build | Maven (Surefire runs the TestNG suite) |
| UI automation | Selenium WebDriver 4, WebDriverManager |
| API automation | REST Assured 5 |
| Test runner | TestNG 7 |
| Reporting | Extent Reports 5 (Spark HTML) |
| Logging | Log4j2, with SLF4J and java.util.logging bridges |
| CI | GitHub Actions (headless Chrome) |

## Project Structure

```
src
├── main/java/com/kishore/qa
│   ├── api
│   │   ├── config/APIConfig.java        # One-time, thread-safe REST Assured setup
│   │   └── services/                    # ProductAPI, UserAPI: one class per resource
│   ├── base
│   │   ├── BaseTest.java                # Suite hooks: logging bridge, report start/flush
│   │   ├── UITestBase.java              # Browser per test method; browser from suite parameter or config
│   │   └── APITestBase.java             # API setup, no browser
│   ├── constants/                       # FrameworkConstants, APIEndpoints
│   ├── driver/DriverFactory.java        # ThreadLocal WebDriver (Chrome, Firefox, Edge)
│   ├── pages/                           # HomePage, LoginPage, ProductsPage, CartPage
│   ├── reports/                         # ExtentReportManager (one report), ExtentTestManager (ThreadLocal node)
│   └── utils/                           # ConfigReader, WaitUtils, TestDataUtils, ScreenshotUtils
├── main/resources
│   ├── config.defaults.properties       # Committed, non-secret defaults
│   └── config.properties                # Local only (gitignored): secrets + overrides
└── test
    ├── java/com/kishore/qa
    │   ├── listeners/TestListener.java  # TestNG events -> Extent report + log
    │   ├── retry/                       # RetryAnalyzer, RetryTransformer, @NoRetry
    │   └── tests/                       # Test classes
    └── resources
        ├── testng.xml                   # Default suite: API, UI, Hybrid (parallel)
        ├── testng-crossbrowser.xml      # UI + Hybrid on Chrome, Firefox, Edge
        └── log4j2.xml                   # Console + rolling file appenders
```

## Test Coverage

18 tests in the default suite.

### UI

| Test | What it verifies |
|------|------------------|
| `LoginTest.testValidLogin` | A registered user can log in and sees "Logged in as <name>" |
| `LoginTest.testInvalidLogin` (×3, DataProvider) | Login error for an unregistered email, a wrong password, and a whitespace-only password |
| `ProductTest.testProductSearch` | Searching shows the "Searched Products" results view |
| `ProductTest.testAddToCart` | A product can be added to the cart and the cart page opens |

### API

| Test | What it verifies |
|------|------------------|
| `ProductAPITest.testGetAllProducts` | `GET /productsList` returns 200 |
| `ProductAPITest.testSearchProduct` | `POST /searchProduct` returns matching products |
| `UserAPITest.testCreateUser` | `POST /createAccount` creates a user (responseCode 201) |
| `UserAPITest.testGetUserByEmail` | `GET /getUserDetailByEmail` returns the right user |
| `UserCrudTest` (6 chained steps) | Create → read → update → read → delete → read. Each write is followed by a read, so the test proves the change **persisted**, not just that the API said it worked |

### Hybrid (UI + API)

| Test | What it verifies |
|------|------------------|
| `HybridTest.apiCreatedUserCanLoginViaUI` | Creates a user via API in under a second, logs in through the UI, then deletes the user via API |
| `ProductHybridTest.uiSearchResultsMatchApiSearchResults` | The UI search renders the same number of products the API returns for the same term |

## Test Groups

Every test carries TestNG groups along two independent dimensions (constants in `TestGroups`, so a typo in code is a compile error):

| Group | Tests | Why |
|-------|-------|-----|
| `smoke` | `testValidLogin`, `testGetAllProducts`, `HybridTest` | If any of these fails, the build is unusable: login is the gate to every user flow (and proves the test account works), the API is up and serving data, and the API and UI layers work together. One per layer, about a minute. Chosen for criticality, not speed |
| `regression` | All tests | Identical to the full suite today; useful once a test is deliberately left out (e.g. quarantined) |
| `api` / `ui` / `hybrid` | By layer | Same split as the `<test>` blocks in `testng.xml`, but blocks can't be selected from the command line and groups can |

```bash
mvn clean test -Dgroups=smoke         # 3 critical tests
mvn clean test -Dgroups=api           # API layer only
mvn clean test -Dgroups=smoke,ui      # either group (OR)
```

`-Dgroups` works together with the suite file: Surefire passes it to TestNG, which applies it on top of `testng.xml`, so listeners, parallel settings and retries all still apply. Two rules keep group runs correct:
- **Every setup/teardown method has `alwaysRun = true`.** Under group filtering, TestNG skips configuration methods that aren't in the selected group, so without it a smoke run would start without a browser.
- **The CRUD chain's groups are set once at class level**, so a group selection can never include a step but not the step it depends on.

## Reporting

Each run writes a self-contained HTML report to `reports/report_<timestamp>.html` (timestamped, so earlier runs are kept).

- **One node per test**, created by `TestListener`. DataProvider rows are separate nodes, named by their scenario label (e.g. `testInvalidLogin [registered email, wrong password]`). Only the label is used, never the full parameter list, so credentials never end up in a report.
- **Screenshots on failure**, embedded as base64 so the report is a single file you can email or attach to a ticket. API tests have no browser, so their failures get the stack trace and a "no browser session" note instead of a screenshot. The listener checks "is there a browser on this thread?", not "what kind of test is this?".
- **Actual browser per node**, read from the live session's capabilities (e.g. `Browser: firefox 148.0`) and used as a category. The report shows what ran, not what was requested.
- **Categories** group nodes by suite block (`API Tests`, `UI Tests`, `Hybrid Tests`), by browser, and by `Retried`.
- **Reporting never hides the real failure.** If a screenshot can't be taken, it is logged as a warning, not thrown.

## Logging

Log4j2 writes to the console and to `logs/automation.log` (one file per run; the previous 10 runs are archived).

- One logger per class, so verbosity can be tuned per class in `log4j2.xml`.
- The thread name is in every line, so parallel runs stay readable.
- Selenium logs through java.util.logging and TestNG/WebDriverManager through SLF4J. Both are bridged into Log4j2, so everything goes to the same file with the same format and levels (Selenium at WARN).
- API calls log the endpoint and identifying fields. **Passwords are never logged.**

## Retry Policy

Retries are for **environmental** flakiness only, such as the site's ad overlays intercepting clicks. They don't fix anything; they buy time.

- **Applied globally** through an `IAnnotationTransformer` registered in `testng.xml`, so new tests can't forget it. The count comes from `retry.count` in config (default 2, so up to 3 attempts).
- **Every retry is logged at WARN** with the attempt number and the cause: `RETRY: attempt 1 of 3 failed for ProductTest.testAddToCart ...`
- **A test that passes only on retry is shown as a WARNING (yellow) in the report, never a clean pass.** Failed attempts are logged on the same node as warnings, with their own screenshots, so the evidence stays visible. Retried tests also get the `Retried` category: one click lists every flaky test.
- **Opt-out with a required reason:** `@NoRetry(reason = "...")`. The CRUD chain uses it: create and delete can't safely run twice, so a retry would fail with a misleading "email already exists" or "account not found" and hide the real error.
- **A test that fails the same way on every attempt is a bug, not flakiness.** That's how the ad-overlay click and two Firefox-only bugs (see Cross-Browser) were found and fixed, instead of being retried.

## Parallel Execution

`testng.xml` runs with `parallel="methods"` and `thread-count="3"` (at most 3 browsers at once; Chrome is heavy, and more threads start causing timeouts).

What makes it safe:
- **No shared WebDriver field.** TestNG shares one test-class instance across its methods, so a driver stored in a field lets one test drive another test's browser. `UITestBase.getDriver()` reads a ThreadLocal instead.
- **Thread-safe shared state:** `APIConfig.setup()` is `synchronized` (for visibility: otherwise a thread could see the "initialized" flag but a stale base URI), unique emails use an atomic counter, the API cleanup list is a `CopyOnWriteArrayList`, and the Extent report and driver binary setup are synchronized.
- **The stateful CRUD chain** runs on one thread (`@Test(singleThreaded = true)`) while everything else runs in parallel around it.

## Cross-Browser

`testng-crossbrowser.xml` runs the UI and Hybrid tests on Chrome, Firefox and Edge. Each `<test>` block sets a `browser` parameter; without one (the default suite), `config.properties` decides. API tests aren't included: they never open a browser.

Every browser runs with the same window state (maximized), so failures come from the browser, not the window size. The first cross-browser run found two bugs that Chrome had been hiding, both in the framework's own code:
- **A hover on an element outside the viewport.** Chromedriver scrolls for you, but geckodriver follows the W3C spec and throws. Fix: scroll the element to the centre before hovering.
- **A race after a JavaScript click.** Chromedriver waits for pending navigations, geckodriver doesn't, so the next step found a product on the old page. Fix: wait for the new URL after the click.

## Continuous Integration

`.github/workflows/tests.yml` runs the default suite on every push and pull request to `master` (and on demand from the Actions tab):

- **Pull requests run `smoke` (3 tests) for fast feedback; pushes to `master` run the full suite.** A manual run from the Actions tab can choose any groups.
- **Headless Chrome on `ubuntu-latest`** (4 vCPU for public repositories, so `thread-count="3"` fits). Headless is a config flag, not hardcoded: local runs stay visible, CI sets `HEADLESS=true`.
- **No config file in CI, and no secret ever on disk.** `config.properties` is gitignored, so `ConfigReader` falls back to environment variables. The test account comes from GitHub Secrets (`VALID_EMAIL`, `VALID_PASSWORD`, `VALID_USERNAME`); every other key has a committed default.
- **A green build must mean tests ran.** A step reads `testng-results.xml` and fails the job if the total is 0, which also catches a group typo such as `-Dgroups=smok` that selects nothing.
- **The Extent report, logs and TestNG results are uploaded as artifacts on every run, including failed ones**, which is when they matter most.
- Maven dependencies are cached between runs; a newer push to the same branch cancels the run in progress.

## Other Design Decisions

- **API for test data setup.** Creating a user through the signup form takes 30+ seconds and ties the login test to signup. Creating it through the API takes under a second, and the test only exercises the behaviour it is verifying.
- **API as source of truth.** `ProductHybridTest` checks that the UI renders what the backend returned. That catches integration bugs (pagination, filtering, caching, rendering) that UI-only or API-only tests miss.
- **Verify after write.** The CRUD chain reads the user back after every create, update and delete instead of trusting the response message.
- **Assert on the body, not just the status.** This API returns HTTP 200 for almost everything; the real result is in the `responseCode` field of the body. Tests check both.
- **Cleanup always runs.** Tests that create users delete them in `@AfterMethod` / `@AfterClass` with `alwaysRun = true`, so a failed UI step doesn't leave accounts behind.
- **Explicit waits only.** The implicit wait is 0; mixing implicit and explicit waits makes timeouts unpredictable. After a click that changes the page, the next step waits for something that exists only on the new page.
- **JavaScript clicks where needed.** The site's ad overlays intercept normal clicks on some elements; `WaitUtils.clickWithJS` handles those cases, and each use is commented.
- **No assertions in Page Objects.** Pages expose actions and data (e.g. `getDisplayedProductNames()`); tests decide what is correct.

## How the Failure Handling Was Verified

Reporting and recovery code doesn't affect whether tests pass, so it can be broken for weeks without anyone noticing. Each path was checked by deliberately breaking tests:

- A test that passes on its second attempt: one yellow node, the failed attempt's screenshot attached, `PASSED ON RETRY` in the log.
- DataProvider rows: each row gets its own retry counter (attempt 1 → 2 → 3 for every row).
- A UI failure: the screenshot renders in the report.
- An API failure: no browser, no `NullPointerException` in the listener, the real assertion visible.
- `@NoRetry`: the CRUD chain fails once, with no retry, and its dependent steps are reported as skipped.
- Parallel: five consecutive clean runs of the full suite.

## Running the Tests

Prerequisites: Java 17, Maven, and Chrome (plus Firefox and Edge for the cross-browser suite).

1. Copy `src/main/resources/config.properties.example` to `config.properties` and fill in your test account. That's the only required setup: every other key has a default.
2. Run:

```bash
# Default suite (API + UI + Hybrid, parallel)
mvn clean test

# Cross-browser suite
mvn clean test -Dtestng.suite=src/test/resources/testng-crossbrowser.xml

# Only some groups (see Test Groups)
mvn clean test -Dgroups=smoke
```

In IntelliJ: right-click `testng.xml` (or `testng-crossbrowser.xml`) and choose Run. Running a single class from the editor gutter skips the suite file, so the listener and retry transformer aren't loaded.

Output: `reports/` (HTML reports) and `logs/` (log files), both gitignored.

### Configuration

`ConfigReader` checks these sources in order; the first non-blank value wins:

1. JVM system property: `-Dbrowser=firefox`
2. Environment variable, with the key upper-cased and dots as underscores: `BROWSER=firefox`, `VALID_EMAIL=...`
3. `config.properties` (gitignored, optional): local secrets and overrides
4. `config.defaults.properties` (committed): non-secret defaults

A key found nowhere fails immediately with a message saying where to set it. A blank value counts as missing, because GitHub Actions turns a secret that doesn't exist into an empty string.

| Key | Purpose |
|-----|---------|
| `browser` | Default browser (`chrome`, `firefox`, `edge`) when the suite sets none |
| `headless` | `true` runs browsers without a window (CI) |
| `url`, `api.baseUrl` | UI and API base URLs |
| `implicit.wait`, `explicit.wait` | Waits in seconds (implicit stays 0) |
| `valid.email`, `valid.password`, `valid.username` | Test account: **secrets**, never committed |
| `invalid.*` | Negative-test data |
| `report.path` | Folder for HTML reports |
| `retry.count` | Retries per failed test (0 disables) |

## Roadmap

- Database layer for UI + API + DB validation