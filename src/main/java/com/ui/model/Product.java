package com.ui.model;

import java.math.BigDecimal;

/**
 * The six products on saucedemo, exactly as seen in the app.
 * testId is the product part of its data-test values, e.g. "add-to-cart-sauce-labs-backpack".
 * CONCEPT: an enum gives type safety - a test can't add a product that doesn't exist.
 */
public enum Product {

    BACKPACK("Sauce Labs Backpack", "sauce-labs-backpack", "29.99"),
    BIKE_LIGHT("Sauce Labs Bike Light", "sauce-labs-bike-light", "9.99"),
    BOLT_T_SHIRT("Sauce Labs Bolt T-Shirt", "sauce-labs-bolt-t-shirt", "15.99"),
    FLEECE_JACKET("Sauce Labs Fleece Jacket", "sauce-labs-fleece-jacket", "49.99"),
    ONESIE("Sauce Labs Onesie", "sauce-labs-onesie", "7.99"),
    RED_T_SHIRT("Test.allTheThings() T-Shirt (Red)", "test.allthethings()-t-shirt-(red)", "15.99");

    private final String displayName;
    private final String testId;
    private final BigDecimal price;

    Product(String displayName, String testId, String price) {
        this.displayName = displayName;
        this.testId = testId;
        this.price = new BigDecimal(price); // BigDecimal, not double: money must be exact
    }

    public String displayName() {
        return displayName;
    }

    public String testId() {
        return testId;
    }

    public BigDecimal price() {
        return price;
    }

    /** Price as the app shows it, e.g. "$29.99". */
    public String displayPrice() {
        return "$" + price.toPlainString();
    }
}
