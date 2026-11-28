package com.ui.pages;

import com.microsoft.playwright.Locator;
import com.ui.pages.components.HeaderComponent;

/** The shopping cart ("/cart.html"). */
public class CartPage extends BasePage {

    private final HeaderComponent header;
    private final Locator itemNames;
    private final Locator itemPrices;
    private final Locator itemQuantities;
    private final Locator checkoutButton;

    public CartPage() {
        this.header = new HeaderComponent(page);
        this.itemNames = page.getByTestId("inventory-item-name");
        this.itemPrices = page.getByTestId("inventory-item-price");
        this.itemQuantities = page.getByTestId("item-quantity");
        this.checkoutButton = page.getByTestId("checkout");
    }

    public HeaderComponent header() {
        return header;
    }

    public CheckoutInfoPage checkout() {
        checkoutButton.click();
        return new CheckoutInfoPage();
    }

    public Locator itemNames() {
        return itemNames;
    }

    public Locator itemPrices() {
        return itemPrices;
    }

    public Locator itemQuantities() {
        return itemQuantities;
    }
}
