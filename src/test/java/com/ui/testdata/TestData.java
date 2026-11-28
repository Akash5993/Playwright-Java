package com.ui.testdata;

import java.math.BigDecimal;

import com.ui.model.Customer;

/**
 * All test data in one place. Every value below was recorded from the real app during exploration.
 * Tests reference these constants instead of repeating literals.
 */
public final class TestData {

    private TestData() {
        // constants only - no instances
    }

    // Users (one password for all saucedemo users)
    public static final String STANDARD_USER = "standard_user";
    public static final String LOCKED_OUT_USER = "locked_out_user";
    public static final String PASSWORD = "secret_sauce";
    public static final String WRONG_PASSWORD = "wrong_password";

    // Error messages, exactly as the app shows them
    public static final String WRONG_CREDENTIALS_ERROR =
            "Epic sadface: Username and password do not match any user in this service";
    public static final String LOCKED_OUT_ERROR = "Epic sadface: Sorry, this user has been locked out.";
    public static final String USERNAME_REQUIRED_ERROR = "Epic sadface: Username is required";
    public static final String FIRST_NAME_REQUIRED_ERROR = "Error: First Name is required";

    // Page titles and confirmation text
    public static final String PRODUCTS_TITLE = "Products";
    public static final String CART_TITLE = "Your Cart";
    public static final String CHECKOUT_INFO_TITLE = "Checkout: Your Information";
    public static final String ORDER_CONFIRMATION = "Thank you for your order!";

    // Checkout buyers
    public static final Customer CUSTOMER = new Customer("John", "Doe", "12345");
    public static final Customer EMPTY_CUSTOMER = new Customer("", "", "");

    // Expected totals for Product.BACKPACK + Product.ONESIE, as recorded in the app
    public static final BigDecimal BACKPACK_ONESIE_ITEM_TOTAL = new BigDecimal("37.98");
    public static final BigDecimal BACKPACK_ONESIE_TAX = new BigDecimal("3.04");
    public static final BigDecimal BACKPACK_ONESIE_TOTAL = new BigDecimal("41.02");
}
