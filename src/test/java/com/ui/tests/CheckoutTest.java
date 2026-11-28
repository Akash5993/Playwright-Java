package com.ui.tests;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static com.ui.model.Product.BACKPACK;
import static com.ui.model.Product.ONESIE;
import static com.ui.testdata.TestData.BACKPACK_ONESIE_ITEM_TOTAL;
import static com.ui.testdata.TestData.BACKPACK_ONESIE_TAX;
import static com.ui.testdata.TestData.BACKPACK_ONESIE_TOTAL;
import static com.ui.testdata.TestData.CHECKOUT_INFO_TITLE;
import static com.ui.testdata.TestData.CUSTOMER;
import static com.ui.testdata.TestData.EMPTY_CUSTOMER;
import static com.ui.testdata.TestData.FIRST_NAME_REQUIRED_ERROR;
import static com.ui.testdata.TestData.ORDER_CONFIRMATION;
import static com.ui.testdata.TestData.PASSWORD;
import static com.ui.testdata.TestData.STANDARD_USER;

import java.math.BigDecimal;
import java.util.regex.Pattern;

import com.ui.base.BaseTest;
import com.ui.pages.CheckoutCompletePage;
import com.ui.pages.CheckoutInfoPage;
import com.ui.pages.CheckoutOverviewPage;
import com.ui.pages.LoginPage;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Scenarios 6-7: checkout. Scenario 6 is split into two tests (totals, confirmation)
 * so each test checks one behaviour.
 */
public class CheckoutTest extends BaseTest {

    @Test
    public void checkoutOverviewShowsCorrectTotals() {
        // Data check first (plain Java, no page): a wrong price in the Product enum fails here
        BigDecimal itemTotal = BACKPACK.price().add(ONESIE.price());
        Assert.assertEquals(itemTotal, BACKPACK_ONESIE_ITEM_TOTAL,
                "Item total computed from Product enum prices vs total recorded in the app");

        CheckoutOverviewPage overview = new LoginPage()
                .loginAs(STANDARD_USER, PASSWORD)
                .addToCart(BACKPACK)
                .addToCart(ONESIE)
                .header().openCart()
                .checkout()
                .continueWith(CUSTOMER);

        // App check: a wrong value shown by the app fails here
        assertThat(overview.subtotal()).hasText("Item total: $" + itemTotal.toPlainString());
        assertThat(overview.tax()).hasText("Tax: $" + BACKPACK_ONESIE_TAX.toPlainString());
        assertThat(overview.total()).hasText("Total: $" + BACKPACK_ONESIE_TOTAL.toPlainString());
    }

    @Test
    public void completingCheckoutShowsOrderConfirmation() {
        CheckoutCompletePage complete = new LoginPage()
                .loginAs(STANDARD_USER, PASSWORD)
                .addToCart(BACKPACK)
                .header().openCart()
                .checkout()
                .continueWith(CUSTOMER)
                .finish();

        assertThat(page()).hasURL(Pattern.compile(".*/checkout-complete\\.html$"));
        assertThat(complete.confirmationHeader()).hasText(ORDER_CONFIRMATION);
    }

    @Test
    public void checkoutWithEmptyFormShowsFirstNameError() {
        CheckoutInfoPage info = new LoginPage()
                .loginAs(STANDARD_USER, PASSWORD)
                .addToCart(BACKPACK)
                .header().openCart()
                .checkout()
                .continueExpectingError(EMPTY_CUSTOMER);

        assertThat(info.errorMessage()).hasText(FIRST_NAME_REQUIRED_ERROR);
        assertThat(info.header().title()).hasText(CHECKOUT_INFO_TITLE); // still on step one
    }
}
