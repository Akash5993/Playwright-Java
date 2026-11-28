package com.ui.pages.components;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.ui.pages.CartPage;

/**
 * The header shown on every page after login: page title, cart icon and cart badge.
 * PATTERN: Component Object - composition over inheritance. Pages that have a header
 * HAVE-A HeaderComponent, so its locators are written once (DRY).
 */
public class HeaderComponent {

    private final Locator title;
    private final Locator cartLink;
    private final Locator cartBadge;

    public HeaderComponent(Page page) {
        this.title = page.getByTestId("title");
        this.cartLink = page.getByTestId("shopping-cart-link");
        this.cartBadge = page.getByTestId("shopping-cart-badge");
    }

    public CartPage openCart() {
        cartLink.click();
        return new CartPage();
    }

    /** Page title, e.g. "Products", "Your Cart", "Checkout: Overview". */
    public Locator title() {
        return title;
    }

    /** Number of items in the cart. Not in the page at all while the cart is empty. */
    public Locator cartBadge() {
        return cartBadge;
    }
}
