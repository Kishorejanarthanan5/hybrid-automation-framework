# Hybrid Automation Framework

[![Tests](https://github.com/Kishorejanarthanan5/hybrid-automation-framework/actions/workflows/tests.yml/badge.svg)](https://github.com/Kishorejanarthanan5/hybrid-automation-framework/actions/workflows/tests.yml)

A UI and API test automation project for [automationexercise.com](https://automationexercise.com), a practice e-commerce site. I built it while moving from manual testing to automation.

**Tools:** Java 17, Selenium WebDriver, REST Assured, TestNG, Maven, Extent Reports, Log4j2, GitHub Actions

## What it does

- **UI tests** with the Page Object Model
- **API tests** with REST Assured, including a full create, read, update and delete flow for a user
- **Hybrid tests** that use both: create a user with the API, then log in with that user in the browser
- Runs tests in parallel, on Chrome, Firefox and Edge
- HTML report with a screenshot for every failed UI test
- Runs automatically on GitHub Actions

## How it is organised

```mermaid
flowchart LR
    T["Tests"] --> P["Page Objects"]
    T --> A["API services"]
    P --> D["DriverFactory<br/>(browser)"]
    A --> R["REST Assured"]
    D --> C["ConfigReader"]
    R --> C
    T --> E["TestListener<br/>(Extent report)"]
```

```
src/main/java/com/kishore/qa
├── api/          API setup and services (ProductAPI, UserAPI)
├── base/         parent classes for UI and API tests
├── constants/    config keys and API endpoints
├── driver/       DriverFactory (opens and closes browsers)
├── pages/        page objects
├── reports/      Extent report setup
└── utils/        config, waits, screenshots, test data
src/test/java/com/kishore/qa
├── groups/       TestNG group names
├── listeners/    TestListener
├── retry/        RetryAnalyzer
└── tests/        test classes
```

## How to run

You need Java 17, Maven and Chrome.

1. Clone the project:
   ```bash
   git clone https://github.com/Kishorejanarthanan5/hybrid-automation-framework.git
   cd hybrid-automation-framework
   ```
2. Create a free account on [automationexercise.com](https://automationexercise.com/login).
3. In `src/main/resources`, copy `config.properties.example` to `config.properties` and fill in that account. `valid.username` must match the name shown after login ("Logged in as ...").
4. Run the tests:
   ```bash
   mvn clean test
   ```

The report is saved in `reports/` and the log in `logs/`.

| Command | What it runs |
|---------|--------------|
| `mvn clean test` | All 18 tests |
| `mvn clean test -Dgroups=smoke` | The 3 most important tests |
| `mvn clean test -Dgroups=api` | One type of test (also `ui` or `hybrid`) |
| `mvn clean test -Dheadless=true` | All tests without opening browser windows |
| `mvn clean test -Dtestng.suite=src/test/resources/testng-crossbrowser.xml` | UI and hybrid tests on Chrome, Firefox and Edge |

## Test cases

| Type | Class | What it checks |
|------|-------|----------------|
| UI | `LoginTest` | Valid login, and 3 invalid logins with a DataProvider |
| UI | `ProductTest` | Product search, and adding a product to the cart |
| API | `ProductAPITest` | Product list and product search |
| API | `UserAPITest` | Create a user, get a user by email |
| API | `UserCrudTest` | Create, update and delete a user, reading it back after each step |
| Hybrid | `HybridTest` | A user created with the API can log in through the UI |
| Hybrid | `ProductHybridTest` | Search shows the same number of products in the UI and the API |

## GitHub Actions

- Pull request: runs the smoke tests
- Push to `master`: runs all tests

The report and logs can be downloaded from each run. Login details are stored in GitHub Secrets.

## What I learned

- **Parallel runs need ThreadLocal.** With a normal `WebDriver` field, tests running at the same time would share one browser.
- **Ads can cover buttons on this site.** A normal click failed every time on the search button, so I used a JavaScript click there.
- **Firefox behaves differently from Chrome.** I had to scroll to a product before hovering over it, and wait for the new page after a click.
- **Status code 200 is not enough.** This API returns 200 even for errors, so the tests also check `responseCode` in the response body.
- **Retry is not a fix.** It is used only for UI and hybrid tests, and every retry shows in the log and the report.

## Next step

- Add database validation
