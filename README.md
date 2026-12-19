# Hybrid Automation Framework

[![Tests](https://github.com/Kishorejanarthanan5/hybrid-automation-framework/actions/workflows/tests.yml/badge.svg)](https://github.com/Kishorejanarthanan5/hybrid-automation-framework/actions/workflows/tests.yml)

A UI + API test automation framework for [automationexercise.com](https://automationexercise.com) in Java, with Selenium WebDriver, REST Assured and TestNG. It runs UI tests, API tests and **hybrid tests** that use the API to set up data or as the source of truth, and the UI to verify what the user sees. GitHub Actions runs it headless on every push.

## Highlights

- **Hybrid tests:** a user is created through the API in under a second, then the UI test exercises only login; another test checks that the UI shows exactly what the API returned.
- **Parallel-safe:** ThreadLocal WebDriver, no shared driver field, a stateful CRUD chain kept on one thread.
- **Flakiness stays visible:** retries are logged at WARN, and a test that passes only on retry shows yellow in the report, never green.
- **Layered config with no secrets on disk in CI:** `-D` › environment variable › local file › committed defaults, failing fast on a missing key.
- **CI that can't lie:** smoke tests on pull requests, the full suite on `master`, and the build fails if 0 tests ran.
- **Verified, not assumed:** every failure path (retry, screenshots, skips, API failures) was checked by deliberately breaking tests.

## Architecture

```mermaid
flowchart TD
    subgraph test["src/test"]
        T["Test classes<br/>UI · API · Hybrid"]
        LR["TestListener<br/>RetryTransformer"]
    end
    subgraph main["src/main"]
        BASE["UITestBase · APITestBase<br/>(extend BaseTest)"]
        PO["Page Objects"]
        SVC["API services<br/>ProductAPI · UserAPI"]
        WU["WaitUtils"]
        DF["DriverFactory<br/>ThreadLocal WebDriver"]
        AC["APIConfig<br/>REST Assured"]
        REP["Extent report<br/>+ ScreenshotUtils"]
        CFG["ConfigReader<br/>-D › env › local file › defaults"]
    end
    T -- extends --> BASE
    T --> PO
    T --> SVC
    PO --> WU
    BASE -- "browser per test" --> DF
    BASE --> AC
    SVC --> AC
    BASE -- "start / flush" --> REP
    LR -- "pass / fail / retry" --> REP
    LR -- "screenshot on failure" --> DF
    DF --> CFG
    AC --> CFG
```

Tests never create browsers or HTTP clients themselves: base classes own the lifecycle, and every setting comes from `ConfigReader`.

### A hybrid test, end to end

```mermaid
sequenceDiagram
    participant T as HybridTest
    participant API as UserAPI (REST Assured)
    participant UI as Browser (Page Objects)
    participant S as automationexercise.com
    T->>API: createUser(name, unique email, password)
    API->>S: POST /createAccount
    S-->>API: responseCode 201
    Note over T,API: Setup in under a second. Not 201 = "SETUP FAILED", not a login bug
    T->>UI: open Signup / Login, log in with those credentials
    UI->>S: login form
    T->>UI: isUserLoggedIn(name)?
    Note over T,UI: The only behaviour under test: UI login
    T->>API: deleteUser (@AfterMethod, alwaysRun)
    API->>S: DELETE /deleteAccount
```

## Quick Start

Prerequisites: Java 17, Maven 3.6.3+, Chrome.

1. Clone:
   ```bash
   git clone https://github.com/Kishorejanarthanan5/hybrid-automation-framework.git
   cd hybrid-automation-framework
   ```
2. Create a free account on [automationexercise.com](https://automationexercise.com/login) (Signup / Login). The login tests need a real account.
3. Copy the config example and fill in that account:
   ```bash
   cp src/main/resources/config.properties.example src/main/resources/config.properties     # macOS / Linux
   copy src\main\resources\config.properties.example src\main\resources\config.properties   # Windows
   ```
   `valid.username` is the name the site shows after login ("Logged in as **name**"), matched exactly, case included. Instead of the file you can set `VALID_EMAIL`, `VALID_PASSWORD` and `VALID_USERNAME` as environment variables.
4. Run:
   ```bash
   mvn clean test
   ```

18 tests run, up to 3 browsers at a time. The HTML report is written to `reports/`, logs to `logs/`. If step 3 is skipped, the tests that need the account fail immediately with a message naming the missing key and where to set it.

In IntelliJ, right-click `src/test/resources/testng.xml` and choose Run. Running a single class from the editor gutter skips the suite file, so the listener and retry transformer aren't loaded.

## What's Tested

| Layer | Test | Verifies |
|-------|------|----------|
| UI | `LoginTest.testValidLogin` | A registered user can log in |
| UI | `LoginTest.testInvalidLogin` (×3) | Errors for an unknown email, a wrong password, a whitespace-only password |
| UI | `ProductTest.testProductSearch` | Search shows the results view |
| UI | `ProductTest.testAddToCart` | A product reaches the cart |
| API | `ProductAPITest` (×2) | Product list and product search |
| API | `UserAPITest` (×2) | Create a user; look a user up by email |
| API | `UserCrudTest` (6 chained steps) | Create → read → update → read → delete → read: every write is read back, proving it **persisted** |
| Hybrid | `HybridTest` | A user created via API can log in via UI, then is deleted via API |
| Hybrid | `ProductHybridTest` | The UI search shows as many products as the API returns |

## Design Decisions

### Test design
- **The API sets up test data.** Signing up through the UI takes 30+ seconds and ties a login test to signup; the API takes under a second.
- **The API is the source of truth.** Comparing the UI with the API response catches integration bugs (filtering, caching, rendering) that single-layer tests miss.
- **Assert on the body, not just the status.** This API returns HTTP 200 for almost everything; the real result is the `responseCode` in the body.
- **Cleanup always runs** (`alwaysRun = true`), so a failed UI step never leaves accounts behind.
- **No assertions in Page Objects.** Pages expose actions and data; tests decide what is correct.

### Stability
- **Explicit waits only** (implicit wait 0). After a click that changes the page, the next step waits for something that exists only on the new page.
- **JavaScript clicks only where ad overlays intercept real clicks**, each one commented.
- **Retries are for environmental flakiness only.** Applied globally by an annotation transformer; every retry is logged at WARN with its cause; failed attempts stay on the report node as warnings with their screenshots; a pass on retry renders yellow and lands in a `Retried` category.
- **`@NoRetry(reason = "...")` with a required reason.** The CRUD chain opts out: create and delete can't safely run twice, so a retry would fail with a misleading "email already exists".
- **The same failure on every attempt is a bug, not flakiness.** That's how an ad-overlay click and two Firefox-only bugs were found and fixed instead of retried.

### Parallel execution
- `parallel="methods"`, `thread-count="3"`. TestNG shares one test-class instance across its methods, so the browser is read from a ThreadLocal through `getDriver()`, never kept in a field.
- Shared state is thread-safe: `APIConfig.setup()` is `synchronized` (for visibility: otherwise a thread could see the "initialized" flag but a stale base URI), unique emails use an atomic counter, driver binary setup and report node creation are synchronized.
- The stateful CRUD chain runs on one thread (`singleThreaded = true`) while the rest runs in parallel around it.

### Reporting and logging
- **Extent report:** one node per test, DataProvider rows named by their scenario label only (never credentials), base64 screenshots embedded so the report is a single file, the real browser and version read from the live session.
- **The listener asks "is there a browser on this thread?"**, not "what kind of test is this?". API failures get a stack trace, UI failures also get a screenshot, and a failed screenshot is a warning, never an exception that hides the real failure.
- **Log4j2** with the thread name on every line. Selenium (java.util.logging) and TestNG/WebDriverManager (SLF4J) are bridged into the same file. Passwords are never logged.

### Configuration and CI
- **Layered config:** `-D` › environment variable (`valid.email` → `VALID_EMAIL`) › gitignored `config.properties` › committed `config.defaults.properties`. Secrets are deliberately absent from the defaults, so a missing one fails at the first lookup.
- **A blank value counts as missing:** GitHub Actions turns a secret that doesn't exist into an empty string, which would otherwise become an empty password.
- **CI:** pull requests run the `smoke` group (fast feedback), pushes to `master` run everything, headless Chrome. Reports and logs are uploaded on every run, including failed ones. A step fails the build if 0 tests ran, which also catches a group typo like `-Dgroups=smok`.

## Verified, Not Assumed

Reporting and recovery code doesn't affect whether tests pass, so it can be broken for weeks unnoticed. Each path was checked by breaking tests on purpose:

- A test passing on its 2nd attempt: one yellow node, the attempt's screenshot attached, `PASSED ON RETRY` logged. DataProvider rows each get their own retry counter.
- UI failure: the screenshot renders. API failure: no `NullPointerException` in the listener, the real assertion visible.
- `@NoRetry`: the CRUD chain fails once and its dependent steps are reported as skipped.
- Five consecutive clean parallel runs; the cross-browser suite on Chrome, Firefox and Edge.

Bugs this turned up, all in the framework's own code:

| Found by | Bug | Fix |
|----------|-----|-----|
| Parallel audit | A `WebDriver` field in the UI base class let one test drive another test's browser | Read the ThreadLocal via `getDriver()` |
| Retry logs | An ad bar covered the search button on every attempt | JavaScript click |
| Firefox | Hover on an element outside the viewport (chromedriver scrolls for you, geckodriver follows the spec) | Scroll to centre first |
| Firefox | After a JavaScript click, the next step read the old page (chromedriver waits for navigation, geckodriver doesn't) | Wait for the new URL |
| Test groups | Under `-Dgroups`, TestNG skips setup methods outside the group: smoke runs would have had no browser | `alwaysRun = true` on every setup/teardown method |

## Reference

### Running options

```bash
mvn clean test                                                            # default suite
mvn clean test -Dgroups=smoke                                             # 3 critical tests
mvn clean test -Dgroups=api                                               # one layer (also: ui, hybrid)
mvn clean test -Dtestng.suite=src/test/resources/testng-crossbrowser.xml  # Chrome + Firefox + Edge
mvn clean test -Dheadless=true                                            # no browser windows
```

### Test groups

| Group | Tests | Why |
|-------|-------|-----|
| `smoke` | `testValidLogin`, `testGetAllProducts`, `HybridTest` | If one fails, the build is unusable: login gates every user flow, the API is up, and the layers work together. One per layer, chosen for criticality, not speed |
| `regression` | All | Equal to the full suite today; useful once a test is deliberately left out |
| `api` / `ui` / `hybrid` | By layer | Same split as the `<test>` blocks, but selectable from the command line |

`-Dgroups` works with the suite file: Surefire passes it to TestNG, which applies it on top of `testng.xml`, so listeners, retries and parallel settings still apply. Group names are constants in `TestGroups`.

### Configuration keys

| Key | Purpose |
|-----|---------|
| `browser` | `chrome` (default), `firefox` or `edge`, when the suite sets none |
| `headless` | `true` runs without browser windows (CI) |
| `url`, `api.baseUrl` | UI and API base URLs |
| `implicit.wait`, `explicit.wait` | Seconds (implicit stays 0) |
| `valid.email`, `valid.password`, `valid.username` | Test account: secrets, never committed |
| `invalid.*` | Negative-test data |
| `report.path` | Folder for HTML reports |
| `retry.count` | Retries per failed test (0 disables) |

### Tech stack

Java 17 · Maven (Surefire) · Selenium WebDriver 4 + WebDriverManager · REST Assured 5 · TestNG 7 · Extent Reports 5 · Log4j2 · GitHub Actions

### Project structure

```
src/main/java/com/kishore/qa
├── api/          APIConfig (REST Assured setup), services: ProductAPI, UserAPI
├── base/         BaseTest (suite hooks), UITestBase (browser per test), APITestBase
├── constants/    FrameworkConstants, APIEndpoints
├── driver/       DriverFactory (ThreadLocal WebDriver: Chrome, Firefox, Edge)
├── pages/        HomePage, LoginPage, ProductsPage, CartPage
├── reports/      ExtentReportManager, ExtentTestManager
└── utils/        ConfigReader, WaitUtils, TestDataUtils, ScreenshotUtils
src/main/resources  config.defaults.properties (committed), config.properties (local, gitignored)
src/test/java/com/kishore/qa
├── groups/       TestGroups
├── listeners/    TestListener
├── retry/        RetryAnalyzer, RetryTransformer, @NoRetry
└── tests/        test classes
src/test/resources  testng.xml, testng-crossbrowser.xml, log4j2.xml
.github/workflows/tests.yml
```

## Roadmap

- Database layer for UI + API + DB validation