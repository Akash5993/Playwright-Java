package com.ui.pages;

import com.microsoft.playwright.Locator;
import com.ui.pages.components.HeaderComponent;

/** Checkout step two, "Checkout: Overview" ("/checkout-step-two.html"). */
public class CheckoutOverviewPage extends BasePage {

    private final HeaderComponent header;
    private final Locator itemNames;
    private final Locator subtotal;
    private final Locator tax;
    private final Locator total;
    private final Locator finishButton;

    public CheckoutOverviewPage() {
        this.header = new HeaderComponent(page);
        this.itemNames = page.getByTestId("inventory-item-name");
        this.subtotal = page.getByTestId("subtotal-label");
        this.tax = page.getByTestId("tax-label");
        this.total = page.getByTestId("total-label");
        this.finishButton = page.getByTestId("finish");
    }

    public HeaderComponent header() {
        return header;
    }

    public CheckoutCompletePage finish() {
        finishButton.click();
        return new CheckoutCompletePage();
    }

    public Locator itemNames() {
        return itemNames;
    }

    /** e.g. "Item total: $37.98" */
    public Locator subtotal() {
        return subtotal;
    }

    /** e.g. "Tax: $3.04" */
    public Locator tax() {
        return tax;
    }

    /** e.g. "Total: $41.02" */
    public Locator total() {
        return total;
    }
}
