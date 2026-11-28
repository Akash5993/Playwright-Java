package com.ui.browser;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.ui.config.ConfigReader;

/**
 * Holds the current thread's Playwright objects so parallel test classes never share them
 * (Playwright objects are not thread-safe).
 * PATTERN: ThreadLocal storage behind static methods - the Playwright version of a DriverManager.
 *
 * Lifecycle:  startBrowser()  - once per test class  (Playwright + Browser)
 *             startContext()  - once per test method (BrowserContext + Page, isolated cookies/storage)
 */
public final class PlaywrightManager {

    private static final ThreadLocal<Playwright> PLAYWRIGHT = new ThreadLocal<>();
    private static final ThreadLocal<Browser> BROWSER = new ThreadLocal<>();
    private static final ThreadLocal<BrowserContext> CONTEXT = new ThreadLocal<>();
    private static final ThreadLocal<Page> PAGE = new ThreadLocal<>();

    private PlaywrightManager() {
        // utility class - no instances
    }

    public static void startBrowser() {
        ConfigReader config = ConfigReader.getInstance();
        Playwright playwright = Playwright.create();
        // Lets page objects use getByTestId("...") for saucedemo's data-test attributes
        playwright.selectors().setTestIdAttribute("data-test");
        PLAYWRIGHT.set(playwright);
        BROWSER.set(BrowserFactory.createBrowser(playwright, config.getString("browser"), config.getBoolean("headless")));
    }

    public static void startContext() {
        ConfigReader config = ConfigReader.getInstance();
        BrowserContext context = getBrowser().newContext(new Browser.NewContextOptions()
                .setBaseURL(config.getString("baseUrl")));
        context.setDefaultTimeout(config.getTimeout("timeoutSeconds").toMillis());
        CONTEXT.set(context);
        PAGE.set(context.newPage());
    }

    public static Page getPage() {
        return required(PAGE.get(), "Page", "startContext()");
    }

    public static BrowserContext getContext() {
        return required(CONTEXT.get(), "BrowserContext", "startContext()");
    }

    private static Browser getBrowser() {
        return required(BROWSER.get(), "Browser", "startBrowser()");
    }

    /** Closes the context (and its page). Always clears the ThreadLocals, even if close() throws. */
    public static void closeContext() {
        BrowserContext context = CONTEXT.get();
        try {
            if (context != null) {
                context.close();
            }
        } finally {
            CONTEXT.remove();
            PAGE.remove();
        }
    }

    /** Closes the browser and Playwright. Always clears the ThreadLocals, even if close() throws. */
    public static void closeBrowser() {
        Playwright playwright = PLAYWRIGHT.get();
        try {
            if (playwright != null) {
                playwright.close(); // also closes every browser it launched
            }
        } finally {
            BROWSER.remove();
            PLAYWRIGHT.remove();
        }
    }

    // Fail fast with a clear message instead of a NullPointerException later
    private static <T> T required(T value, String name, String startMethod) {
        if (value == null) {
            throw new IllegalStateException("No " + name + " for thread '" + Thread.currentThread().getName()
                    + "'. Was " + startMethod + " called in the test setup?");
        }
        return value;
    }
}
