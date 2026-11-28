package com.ui.pages;

import com.microsoft.playwright.Locator;
import com.ui.model.Product;
import com.ui.model.SortOption;
import com.ui.pages.components.HeaderComponent;

/**
 * The products page ("/inventory.html").
 * CONCEPTS: dynamic locators built from the Product enum, fluent chaining, composition (header).
 */
public class InventoryPage extends BasePage {

    private final HeaderComponent header;
    private final Locator sortDropdown;
    private final Locator activeSortOption;
    private final Locator itemNames;
    private final Locator itemPrices;

    public InventoryPage() {
        this.header = new HeaderComponent(page);
        this.sortDropdown = page.getByTestId("product-sort-container");
        this.activeSortOption = page.getByTestId("active-option");
        this.itemNames = page.getByTestId("inventory-item-name");
        this.itemPrices = page.getByTestId("inventory-item-price");
    }

    public HeaderComponent header() {
        return header;
    }

    /** Stays on this page, so tests can chain: addToCart(A).addToCart(B). */
    public InventoryPage addToCart(Product product) {
        page.getByTestId("add-to-cart-" + product.testId()).click();
        return this;
    }

    public InventoryPage sortBy(SortOption option) {
        sortDropdown.selectOption(option.value());
        return this;
    }

    /** The button an added product shows instead of "Add to cart". */
    public Locator removeButton(Product product) {
        return page.getByTestId("remove-" + product.testId());
    }

    /** Label of the selected sort option, e.g. "Price (low to high)". */
    public Locator activeSortOption() {
        return activeSortOption;
    }

    public Locator itemNames() {
        return itemNames;
    }

    public Locator itemPrices() {
        return itemPrices;
    }
}
