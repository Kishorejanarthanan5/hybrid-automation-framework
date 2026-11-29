# Hybrid Automation Framework

A UI + API test automation framework for [automationexercise.com](https://automationexercise.com), built with Java, Selenium WebDriver, REST Assured and TestNG.

It covers three kinds of tests:

- **UI tests** that drive the browser through Page Objects
- **API tests** that hit the REST endpoints directly, including a full CRUD lifecycle
- **Hybrid tests** that combine both layers: the API sets up test data or acts as the source of truth, and the UI verifies what the user sees

## Tech Stack

| Area | Tool |
|------|------|
| Language | Java 17 |
| Build | Maven |
| UI automation | Selenium WebDriver 4, WebDriverManager |
| API automation | REST Assured 5 |
| Test runner | TestNG 7 |

## Project Structure

```
src
├── main/java/com/kishore/qa
│   ├── api
│   │   ├── config/APIConfig.java        # One-time, idempotent REST Assured setup
│   │   └── services/                    # ProductAPI, UserAPI: one class per resource
│   ├── base
│   │   ├── BaseTest.java                # Common parent (reporting/logging hooks go here)
│   │   ├── UITestBase.java              # Browser lifecycle per test method
│   │   └── APITestBase.java             # API setup, no browser
│   ├── constants/                       # FrameworkConstants, APIEndpoints
│   ├── driver/DriverFactory.java        # ThreadLocal WebDriver (Chrome, Firefox, Edge)
│   ├── pages/                           # HomePage, LoginPage, ProductsPage, CartPage
│   └── utils/                           # ConfigReader, WaitUtils, TestDataUtils
├── main/resources/config.properties
└── test
    ├── java/com/kishore/qa/tests/       # Test classes
    └── resources/testng.xml             # Suite: API, UI and Hybrid test groups
```

## Test Coverage

18 tests in total.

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

## Design Decisions

- **API for test data setup.** Creating a user through the signup form takes 30+ seconds and ties the login test to signup. Creating it through the API takes under a second, and the test only exercises the behaviour it is verifying.
- **API as source of truth.** `ProductHybridTest` checks that the UI renders what the backend returned. That catches integration bugs (pagination, filtering, caching, rendering) that UI-only or API-only tests miss.
- **Idempotent API config.** `APIConfig.setup()` runs only once, so hybrid tests extend `UITestBase` for the browser lifecycle and create API service objects directly. No second base class, no duplicate setup.
- **Verify after write.** The CRUD chain reads the user back after every create, update and delete instead of trusting the response message.
- **Assert on the body, not just the status.** This API returns HTTP 200 for almost everything; the real result is in the `responseCode` field of the body. Tests check both.
- **Cleanup always runs.** Tests that create users delete them in `@AfterMethod` / `@AfterClass` with `alwaysRun = true`, so a failed UI step doesn't leave accounts behind.
- **Unique test data.** `TestDataUtils` generates unique emails per run, so reruns never hit "email already exists".
- **ThreadLocal WebDriver.** Each thread gets its own browser, ready for parallel execution.
- **JavaScript clicks where needed.** The site's ad iframes intercept normal clicks on some elements; `WaitUtils.clickWithJS` handles those cases, and each use is commented.
- **No assertions in Page Objects.** Pages expose actions and data (e.g. `getDisplayedProductNames()`); tests decide what is correct.

## Running the Tests

Prerequisites: Java 17, Maven, and Chrome (or Firefox/Edge).

```bash
mvn clean test
```

The Maven Surefire plugin runs `src/test/resources/testng.xml`. Settings such as browser, URLs and wait times live in `src/main/resources/config.properties`.

## Roadmap

- Extent Reports and Log4j2 logging, hooked in through `BaseTest`
- Screenshots on failure
- Parallel execution
- CI pipeline (GitHub Actions)