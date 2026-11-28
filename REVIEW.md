# Review report: Playwright Java framework for saucedemo.com

Built with Claude Code (AI assistant) over four phases, each approved before the next began.
This report records what each phase produced, the decisions taken and why, how the tests were checked,
and the mistakes the AI made that review caught.

## 1. What each phase produced

| Phase | Output |
|---|---|
| **1. Explore** | Walked the whole app in a real browser through Playwright MCP: three login cases plus empty fields, product list, add to cart, cart, both checkout steps, order confirmation, product detail page. Recorded a `data-test` locator for every element used, the exact error messages, the prices, and the checkout totals for Backpack + Onesie ($37.98 / $3.04 / $41.02). Proposed 8 scenarios; approved unchanged. |
| **2. Framework** | First a JUnit 5 skeleton. Then, at the user's request, rebuilt to mirror the user's Selenium + TestNG framework (`C:\Users\akash\UI Automation`): ConfigReader, BrowserFactory, PlaywrightManager, BasePage, HeaderComponent, 6 page objects, model enums/record, BaseTest, ScreenshotListener, testng.xml, Jenkinsfile, GitHub Actions workflow. Checked with temporary tests (since deleted). |
| **3. Tests** | `TestData` plus 4 test classes covering the 8 scenarios in 10 test runs, all passing. Two small page object additions (`activeSortOption()`, `SortOption.label()`). Review round: listener moved to `@Listeners`, mutation checks, cart order verified. |
| **4. Docs** | Git repository, `README.md`, this report. No framework or test code changed. Pushed to https://github.com/Akash5993/Playwright-Java, where the first GitHub Actions run passed (check 9). |

## 2. Decisions and their reasons

### Made by the user

| Decision | Reason |
|---|---|
| Mirror the Selenium framework (package `com.ui`, same layers and patterns) | Compare the two frameworks side by side, and explain one consistent design in interviews. |
| **TestNG instead of JUnit 5** (overrode the original brief) | Matches the Selenium framework one to one: `testng.xml`, `@DataProvider`, `ITestListener`. |
| **No retry analyzer** (the Selenium framework has one) | Retries hide flaky tests. Playwright saves a trace for every test, so a failure can be investigated instead of retried away. |
| Jenkinsfile and GitHub Actions workflow | Same CI setup as the Selenium framework. |
| One page class per checkout screen | Required by the original brief (the Selenium framework combines them). |

### Made during implementation

| Decision | Reason |
|---|---|
| **Parallel by class** (`parallel="classes"`, 3 threads) | The brief asks for one Browser per test class. Playwright objects are not thread-safe, so they live in ThreadLocals. TestNG's class mode keeps a class's `@BeforeClass`, test methods and `@AfterClass` on one thread, so each class's browser is used only by the thread that created it. Method mode (used by the Selenium framework) would move methods across threads, away from their browser. Verified: two classes ran on threads `-1` and `-2`. |
| Browser per class, fresh BrowserContext + Page per test | A context isolates cookies and storage like a new browser does, but is much cheaper to create. |
| **Two plain TestNG `Assert`s** where the rule is "web-first `assertThat` only" | Both compare values that aren't on the page, so a web-first assertion can't express them. (1) `CheckoutTest`: item total computed from `Product` enum prices vs the recorded 37.98. It runs before the browser opens, so a wrong enum price fails at once; the app's own total is then checked with `assertThat`. (2) `InventoryTest`: parsed prices must be in non-decreasing order. It runs only after two web-first waits (the sort label changed; all 6 prices are listed), so it never reads a half-updated list. |
| Page objects return `Locator`, not String | `assertThat(locator)` retries until the timeout. A String would be read once, with no retry. |
| No wait helpers in `BasePage` | Playwright auto-waits before every action; wrappers would add nothing. |
| `HeaderComponent` (composition) instead of a header in `BasePage` | The login page has no header, so it must not inherit one. |
| `@Listeners(ScreenshotListener.class)` on `BaseTest`, removed from `testng.xml` | Registered in `testng.xml` only, the listener didn't run with `mvn test -Dtest=...` (found in Phase 3). One registration place also means it can't run twice. |
| Scenario 6 split into two tests (totals; confirmation) | The brief asks for one behaviour per test. |
| `Product` and `SortOption` enums, `Customer` record, `BigDecimal` prices | Type safety, one source for recorded values, exact money arithmetic. |
| Browsers limited to chromium, firefox, webkit (no installed Chrome) | Installed Chrome is where the password-breach popup comes from (see section 4). |
| Config keys `baseUrl`, `timeoutSeconds` (Selenium uses `base.url`, `timeout.seconds`) | The brief requires `-DbaseUrl`; the other keys follow the same style. |
| Trace and screenshot names include a timestamp | The 3 DataProvider rows share a method name and would otherwise overwrite each other. |

## 3. Checks performed

Every change made for a check was reverted, and every temporary test deleted.

| # | Check | Result |
|---|---|---|
| 1 | Phase 2 wiring: one passing and one deliberately failing temporary test, in two classes | Classes ran on separate threads. The failing test got a full-page screenshot. Both got traces. |
| 2 | `-Dbrowser=firefox` override | The test passed; the trace records `"browserName":"firefox"`. |
| 3 | **Mutation:** Onesie price in `Product` changed from 7.99 to 8.99 | Exactly the two expected tests failed. `CheckoutTest.checkoutOverviewShowsCorrectTotals` failed on the enum check (`expected [37.98] but found [38.98]`) before opening a browser. `CartTest.cartListsAddedProductsWithPriceAndQuantity` failed on the price the app shows (`expected [$29.99, $8.99]`). |
| 4 | **Listener:** title expectation changed to "Products-WRONG", run alone with `-Dtest=...` and through the full suite | Each run gave exactly 1 screenshot and 1 `[Screenshot]` log line: works with `-Dtest`, not registered twice. |
| 5 | **Mutation:** sort test changed to sort high to low (label updated to match, so only the order check can fail) | Failed at the order check (`InventoryTest.java:36`), not the label wait (line 28): `Prices are not in non-decreasing order: [49.99, 29.99, 15.99, 15.99, 9.99, 7.99]`. |
| 6 | **Cart order:** Backpack then Onesie, and Onesie then Backpack | The cart followed the add order both times, so the ordered check was kept and marked as verified. |
| 7 | Phase 4: headed run, `-DbaseUrl` override, both trace viewer commands | Headed run passed. A wrong host made the login time out, which shows the override is read. `mvn exec:java ... show-trace --help` and `npx playwright@1.49.0 show-trace --help` both work. |
| 8 | Final full run | `mvn test`: 10 tests, 0 failures. No `Thread.sleep` or hard waits in the code, no assertions in `src/main`. |
| 9 | First GitHub Actions run, after the push to GitHub ([run 46141301023](https://github.com/Akash5993/Playwright-Java/actions/runs/46141301023)) | Passed in about 1 min 10 s on ubuntu-latest. The log shows `Tests run: 10, Failures: 0`, so the tests really ran. The Linux browser install step worked as written. The `playwright-traces` (3.7 MB) and `test-reports` artifacts were uploaded; there was no screenshots artifact because nothing failed. |

## 4. AI mistakes caught in review

1. **Phase 1, misdiagnosed "app bug" (localStorage).** Right after login, Add to cart and product links did nothing. The AI tried 5 times, then found that seeding `localStorage` `cart-contents = []` made it work. It concluded that a missing key was an app bug, and recommended a workaround that would have hidden the real cause.
   The user then pointed out a Chrome window saying the password was in a data breach, which they had been closing by hand. A recheck from the same fresh state, with nothing seeded, worked: the native popup was blocking clicks.
   The "fix" had only looked like one because that test skipped the login, so no popup appeared. The AI could not see the popup, because it isn't part of the page. Even so, it should have treated "nothing seeded, still fails" vs "seeded, works" as unproven while the two runs also differed in whether a login happened.
   The user's Selenium framework already documents this popup in its `DriverFactory`.
2. **Phase 2, listener registered only in `testng.xml`.** Running a single class with `-Dtest=...` skipped `testng.xml`, so failures there produced no screenshot. The AI found this during its own mutation check in Phase 3 and reported it instead of fixing it silently. The user asked for the fix (decision table above).
3. **Phase 3, unverified assumptions in the first test version.** The cart test assumed the cart lists items in add order, based on one observation in Phase 1. Nobody had shown that the sort test's order check could fail. Both were listed as unverified in the Phase 3 report; the review asked for checks 5 and 6, which confirmed both.
4. **Phase 4, overstated pattern name.** The README draft called `BaseTest` a "Template method". It only shares a lifecycle through inheritance and has no abstract steps for subclasses to fill in, so the README now calls it a base test class.

## 5. Still not verified

- **Jenkins:** the `Jenkinsfile` has never run on a Jenkins server. (GitHub Actions has: check 9.)
- **Failure path on CI:** the GitHub workflow has only run green, so the failure-screenshots upload step (`if: failure()`) hasn't been exercised there yet.
- **WebKit:** not run.
- **Headed run:** passed, but nobody watched the window during the final checks.
- **Browser download timeout:** the first run on this machine timed out downloading from `playwright.azureedge.net` but passed using cached browsers. A machine without cached browsers has not been tried.
