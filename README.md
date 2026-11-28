# UI Automation Framework: Playwright + Java + TestNG

[![UI Tests](https://github.com/Akash5993/Playwright-Java/actions/workflows/ui-tests.yml/badge.svg)](https://github.com/Akash5993/Playwright-Java/actions/workflows/ui-tests.yml)

A UI test automation framework for [saucedemo.com](https://www.saucedemo.com), built with Playwright for Java.
It follows the same structure and design patterns as my Selenium + TestNG framework, so the two can be compared side by side.
Every locator in it was observed in the real app (through the Playwright MCP browser) before any test was written.

## Tech stack

| | |
|---|---|
| Language | Java 17 |
| Browser automation | Playwright for Java 1.49.0 (Chromium, Firefox, WebKit) |
| Test framework | TestNG 7.10.2 |
| Build and run | Maven, Surefire running `testng.xml` |

## Prerequisites

- **JDK 17** and **Maven 3.9+** (tested with 3.9.11).
- **Internet access on the first run.** Playwright downloads its browser builds automatically into
  `%LOCALAPPDATA%\ms-playwright` (Windows) or `~/.cache/ms-playwright` (Linux).
  No browser or driver needs to be installed by hand.
- **Node.js** is optional. It is only needed to open traces with `npx` (see below).

## Running the tests

| What | Command |
|---|---|
| All tests (headless, 3 classes in parallel) | `mvn test` |
| One test class | `mvn test -Dtest=LoginTest` |
| One test method | `mvn test -Dtest=LoginTest#validLoginOpensProductsPage` |
| With a visible browser window | `mvn test -Dheadless=false` |
| Another browser | `mvn test -Dbrowser=firefox` (or `webkit`; default `chromium`) |
| Another environment | `mvn test -DbaseUrl=https://your-host` |

Options can be combined, for example `mvn test -Dtest=CartTest -Dheadless=false -Dbrowser=firefox`.

The defaults are in `src/test/resources/config.properties`. A `-D` value always overrides the file:

```properties
browser=chromium
baseUrl=https://www.saucedemo.com
headless=true
# seconds, for actions (click, fill...) and for assertThat
timeoutSeconds=10
```

`-Dtest=...` runs the chosen tests directly instead of through `testng.xml`, so they run one after another rather than in parallel.
Screenshots and traces work the same either way.

## Test results, traces and screenshots

| Output | Location |
|---|---|
| TestNG HTML report | `target/surefire-reports/index.html` |
| Playwright trace, **one per test** (passed or failed) | `target/traces/<Class>_<method>_<timestamp>.zip` |
| Full-page screenshot, **failed tests only** | `target/screenshots/<Class>_<method>_<timestamp>.png` |

### Opening a trace

A trace replays the test step by step, with a screenshot, the DOM, console and network for every action.

With Maven only (no Node.js needed):

```bash
mvn exec:java -Dexec.args="show-trace target/traces/<file>.zip"
```

With Node.js (pin the same version as the framework):

```bash
npx playwright@1.49.0 show-trace target/traces/<file>.zip
```

Replace `<file>` with a name from `target/traces`, e.g. `LoginTest_validLoginOpensProductsPage_<timestamp>.zip`.

## What is tested

| # | Scenario | Test |
|---|---|---|
| 1 | Valid login opens the products page | `LoginTest.validLoginOpensProductsPage` |
| 2-3 | Wrong password, locked-out user and empty username show the right error (one `@DataProvider`, 3 rows) | `LoginTest.invalidLoginShowsError` |
| 4 | Adding two products updates the cart badge and shows Remove buttons | `CartTest.addingTwoProductsUpdatesCartBadgeAndButtons` |
| 5 | The cart lists the added products with price and quantity, in add order | `CartTest.cartListsAddedProductsWithPriceAndQuantity` |
| 6 | Checkout overview shows the correct item total, tax and total | `CheckoutTest.checkoutOverviewShowsCorrectTotals` |
| 6 | Finishing checkout shows the order confirmation | `CheckoutTest.completingCheckoutShowsOrderConfirmation` |
| 7 | Checkout with an empty form shows "First Name is required" | `CheckoutTest.checkoutWithEmptyFormShowsFirstNameError` |
| 8 | Sorting by price (low to high) puts **all** prices in non-decreasing order | `InventoryTest.sortByPriceLowToHighOrdersAllPricesAscending` |

8 scenarios, 10 test runs. Scenario 6 is split into two tests so each test checks one behaviour.

## Project structure

```
src/main/java/com/ui                    framework code
├── config/ConfigReader.java            Singleton: reads config.properties once; -D overrides; fails fast
├── browser/BrowserFactory.java         Factory: "chromium" | "firefox" | "webkit" -> Browser
├── browser/PlaywrightManager.java      ThreadLocal Playwright, Browser, BrowserContext and Page per thread
├── model/
│   ├── Product.java                    enum: name, data-test id, BigDecimal price of each product
│   ├── SortOption.java                 enum: sort dropdown value + label
│   └── Customer.java                   record: checkout buyer details
└── pages/
    ├── BasePage.java                   abstract parent: gives each page the current thread's Page
    ├── components/HeaderComponent.java title, cart icon and cart badge, shared by logged-in pages
    ├── LoginPage.java                  \
    ├── InventoryPage.java               |
    ├── CartPage.java                    |  one page object per page: private locators,
    ├── CheckoutInfoPage.java            |  actions that return the next page (fluent chaining),
    ├── CheckoutOverviewPage.java        |  Locators exposed for assertions, no assertions inside
    └── CheckoutCompletePage.java       /

src/test/java/com/ui                    tests and test infrastructure
├── base/BaseTest.java                  browser per class, fresh context + page + trace per test
├── listeners/ScreenshotListener.java   screenshot on failure (registered with @Listeners on BaseTest)
├── testdata/TestData.java              all test data: users, error messages, customer, expected totals
├── utils/ArtifactPaths.java            file names for traces and screenshots
└── tests/                              LoginTest, CartTest, CheckoutTest, InventoryTest

src/test/resources/config.properties    default settings
testng.xml                              suite: package com.ui.tests, parallel="classes", 3 threads
Jenkinsfile, .github/workflows/         CI pipelines (see Known limitations)
```

## Design patterns and principles

| Pattern / principle | Where | Why |
|---|---|---|
| **Page Object Model** | `pages/` | Tests never touch locators. A UI change is fixed in one class. |
| **Fluent interface** | page methods return the next page | Tests read like the user journey: `loginAs(...).addToCart(...).header().openCart().checkout()`. The return type shows where the browser ends up (`loginAs` vs `loginExpectingError`). |
| **Component object** (composition) | `HeaderComponent` | The header is written once and *used by* four pages, instead of being inherited by pages that don't all have it. |
| **Singleton** | `ConfigReader` | One shared, read-only configuration, loaded once. |
| **Factory** | `BrowserFactory` | Browser launch logic lives in one place; callers only see the `Browser` interface. |
| **ThreadLocal storage** | `PlaywrightManager` | Playwright objects are not thread-safe. Each parallel test class gets its own. |
| **Observer** | `ScreenshotListener` | TestNG publishes test events; the listener reacts to failures without the tests knowing. |
| **Base test class** (inheritance) | `BaseTest` | Setup and teardown are defined once and inherited; tests contain only steps and assertions (SRP). |
| **Type-safe test data** | `Product`, `SortOption` enums, `Customer` record, `TestData` | A test can't use a product that doesn't exist. Data lives in one place. Money is `BigDecimal`, never `double`. |
| **Web-first assertions** | `assertThat(locator)` in tests | Assertions retry until the timeout, so there is no `Thread.sleep` anywhere. |
| **Fail fast** | `ConfigReader`, `PlaywrightManager` | A missing setting or missing browser gives a clear message, not a `NullPointerException` later. |

## Selenium vs Playwright: how this framework compares to its Selenium twin

| Topic | Selenium framework | This framework | Reason for the difference |
|---|---|---|---|
| Config | `ConfigReader` Singleton | Same | none |
| Browser creation | `DriverFactory` (chrome, firefox, edge) | `BrowserFactory` (chromium, firefox, webkit) | Playwright ships its own browser builds; no drivers needed. |
| Per-thread state | `DriverManager`: `ThreadLocal<WebDriver>` | `PlaywrightManager`: ThreadLocal `Playwright`, `Browser`, `BrowserContext`, `Page` | Playwright has more layers. |
| Browser lifetime | New browser per test | One browser per class, new **context** per test | A context gives the same isolation (cookies, storage) as a new browser, at a fraction of the cost. |
| Parallel mode | `parallel="methods"` | `parallel="classes"` | Keeps all of a class's methods on the thread that owns its browser. |
| Waiting | `BasePage` helpers with `WebDriverWait` | None needed | Playwright auto-waits before every action. |
| Page return values | Strings (`getTitle()`) | `Locator`s | A Locator lets `assertThat` retry. A String is a one-time snapshot. |
| Checkout pages | One `CheckoutPage` for 3 screens | One class per screen | Stricter POM, as the brief required. |
| Locators | `By.cssSelector("[data-test='x']")` | `getByTestId("x")` with the test id attribute set to `data-test` | Shorter, and states the intent. |
| On failure | Screenshot | Screenshot **and** a trace for every test | The trace shows every step, not only the final state. |
| Retry | `RetryAnalyzer` retries once | No retry | Retries hide flaky tests; a trace makes the failure easy to investigate instead. |
| Listener registration | `testng.xml` | `@Listeners` on `BaseTest` | Also works with `-Dtest=...` and in the IDE, which bypass `testng.xml`. |
| Chrome password popup | Disabled through ChromeOptions prefs | Not needed | Playwright's Chromium uses a clean profile; the popup appears only in an installed Chrome with password checks on. |

## Continuous integration

- **GitHub Actions** (`.github/workflows/ui-tests.yml`) runs on push and pull request to `main`:
  installs Chromium plus its Linux libraries, runs `mvn -B test -Dheadless=true`,
  and uploads the reports, traces and failure screenshots as artifacts.
  The badge at the top shows the latest result.
- **Jenkins** (`Jenkinsfile`) polls for commits every ~5 minutes, runs the same command, publishes the
  JUnit results, and archives traces and screenshots. Failed tests mark the build UNSTABLE, not FAILED.

## Known limitations

- **Jenkins has not been run yet.** The `Jenkinsfile` has never been executed on a Jenkins server.
  (The GitHub Actions workflow has: its first run on 2026-11-28 passed all 10 tests.)
- **WebKit has not been run.** Chromium (all tests) and Firefox (one test) have.
- **First run can be slow.** On the first run on this machine, Playwright's browser download host
  (`playwright.azureedge.net`) timed out and the run took about 200 s. Later runs took about 20 s.
- **Coverage is limited to the 8 scenarios.** Not covered: the product detail page, the menu and logout,
  removing items from the cart, and the other test users (`problem_user`, `performance_glitch_user`,
  `error_user`, `visual_user`).
- **Expected values are tied to the live demo site.** Prices, totals and messages were recorded on 2026-11-28;
  if saucedemo changes them, the tests fail by design.
