package com.ui.pages;

import com.microsoft.playwright.Locator;
import com.ui.model.Customer;
import com.ui.pages.components.HeaderComponent;

/**
 * Checkout step one, "Checkout: Your Information" ("/checkout-step-one.html").
 * One class per checkout screen (the Selenium framework combines all three into one CheckoutPage).
 */
public class CheckoutInfoPage extends BasePage {

    private final HeaderComponent header;
    private final Locator firstName;
    private final Locator lastName;
    private final Locator postalCode;
    private final Locator continueButton;
    private final Locator errorMessage;

    public CheckoutInfoPage() {
        this.header = new HeaderComponent(page);
        this.firstName = page.getByTestId("firstName");
        this.lastName = page.getByTestId("lastName");
        this.postalCode = page.getByTestId("postalCode");
        this.continueButton = page.getByTestId("continue");
        this.errorMessage = page.getByTestId("error");
    }

    public HeaderComponent header() {
        return header;
    }

    /** Valid details: the browser moves on to the overview. */
    public CheckoutOverviewPage continueWith(Customer customer) {
        submit(customer);
        return new CheckoutOverviewPage();
    }

    /** Invalid details: the browser stays here so the test can read the error. */
    public CheckoutInfoPage continueExpectingError(Customer customer) {
        submit(customer);
        return this;
    }

    public Locator errorMessage() {
        return errorMessage;
    }

    private void submit(Customer customer) {
        firstName.fill(customer.firstName());
        lastName.fill(customer.lastName());
        postalCode.fill(customer.postalCode());
        continueButton.click();
    }
}
