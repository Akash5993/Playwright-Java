package com.ui.pages;

import com.microsoft.playwright.Locator;

/** Order confirmation ("/checkout-complete.html"). */
public class CheckoutCompletePage extends BasePage {

    private final Locator confirmationHeader;
    private final Locator confirmationText;

    public CheckoutCompletePage() {
        this.confirmationHeader = page.getByTestId("complete-header");
        this.confirmationText = page.getByTestId("complete-text");
    }

    /** "Thank you for your order!" */
    public Locator confirmationHeader() {
        return confirmationHeader;
    }

    public Locator confirmationText() {
        return confirmationText;
    }
}
