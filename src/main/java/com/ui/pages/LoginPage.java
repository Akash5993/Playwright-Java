package com.ui.pages;

import com.microsoft.playwright.Locator;

/**
 * The login page ("/").
 * CONCEPTS: Page Object Model, encapsulation (private locators), fluent chaining (methods return the next page).
 */
public class LoginPage extends BasePage {

    private final Locator username;
    private final Locator password;
    private final Locator loginButton;
    private final Locator errorMessage;

    public LoginPage() {
        this.username = page.getByTestId("username");
        this.password = page.getByTestId("password");
        this.loginButton = page.getByTestId("login-button");
        this.errorMessage = page.getByTestId("error");
    }

    /** Successful login: the browser lands on the products page. */
    public InventoryPage loginAs(String user, String pass) {
        submit(user, pass);
        return new InventoryPage();
    }

    /** Login expected to fail: the browser stays here so the test can read the error. */
    public LoginPage loginExpectingError(String user, String pass) {
        submit(user, pass);
        return this;
    }

    /** Expose state, don't judge it: the test asserts on this locator. */
    public Locator errorMessage() {
        return errorMessage;
    }

    private void submit(String user, String pass) {
        username.fill(user);
        password.fill(pass);
        loginButton.click();
    }
}
