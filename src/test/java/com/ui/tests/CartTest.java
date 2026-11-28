package com.ui.tests;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static com.ui.model.Product.BACKPACK;
import static com.ui.model.Product.ONESIE;
import static com.ui.testdata.TestData.PASSWORD;
import static com.ui.testdata.TestData.STANDARD_USER;

import com.ui.base.BaseTest;
import com.ui.pages.CartPage;
import com.ui.pages.InventoryPage;
import com.ui.pages.LoginPage;
import org.testng.annotations.Test;

/** Scenarios 4-5: adding products, and what the cart then shows. */
public class CartTest extends BaseTest {

    @Test
    public void addingTwoProductsUpdatesCartBadgeAndButtons() {
        InventoryPage inventory = new LoginPage()
                .loginAs(STANDARD_USER, PASSWORD)
                .addToCart(BACKPACK)
                .addToCart(ONESIE);

        assertThat(inventory.header().cartBadge()).hasText("2");
        assertThat(inventory.removeButton(BACKPACK)).isVisible();
        assertThat(inventory.removeButton(ONESIE)).isVisible();
    }

    @Test
    public void cartListsAddedProductsWithPriceAndQuantity() {
        CartPage cart = new LoginPage()
                .loginAs(STANDARD_USER, PASSWORD)
                .addToCart(BACKPACK)
                .addToCart(ONESIE)
                .header().openCart();

        // Array form checks count, order and text of every row at once.
        // Order = add order: verified 2026-11-28 by adding Backpack/Onesie in both orders.
        assertThat(cart.itemNames()).hasText(new String[] { BACKPACK.displayName(), ONESIE.displayName() });
        assertThat(cart.itemPrices()).hasText(new String[] { BACKPACK.displayPrice(), ONESIE.displayPrice() });
        assertThat(cart.itemQuantities()).hasText(new String[] { "1", "1" });
    }
}
