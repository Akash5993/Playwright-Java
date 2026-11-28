package com.ui.pages;

import com.microsoft.playwright.Page;
import com.ui.browser.PlaywrightManager;

/**
 * Parent of every page object: gives it the current thread's Page.
 * CONCEPTS: abstraction (can't be created on its own), inheritance, constructor chaining.
 *
 * Unlike the Selenium BasePage there are no click/type/wait helpers here:
 * Playwright locators auto-wait before every action, so wrapping them would add nothing.
 */
public abstract class BasePage {

    protected final Page page;

    protected BasePage() {
        this.page = PlaywrightManager.getPage();
    }
}
