package com.ui.browser;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Playwright;

/**
 * Launches a browser based on a name such as "chromium".
 * PATTERN: Factory - launch logic lives in one place; callers only see the Browser interface.
 */
public final class BrowserFactory {

    private BrowserFactory() {
        // utility class - no instances
    }

    public static Browser createBrowser(Playwright playwright, String browserName, boolean headless) {
        BrowserType.LaunchOptions options = new BrowserType.LaunchOptions().setHeadless(headless);
        return switch (browserName.trim().toLowerCase()) {
            case "chromium" -> playwright.chromium().launch(options);
            case "firefox" -> playwright.firefox().launch(options);
            case "webkit" -> playwright.webkit().launch(options);
            default -> throw new IllegalArgumentException(
                    "Unsupported browser '" + browserName + "'. Supported: chromium, firefox, webkit");
        };
    }
}
