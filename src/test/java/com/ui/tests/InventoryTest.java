package com.ui.tests;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static com.ui.model.SortOption.PRICE_LOW_TO_HIGH;
import static com.ui.testdata.TestData.PASSWORD;
import static com.ui.testdata.TestData.STANDARD_USER;

import java.math.BigDecimal;
import java.util.List;

import com.ui.base.BaseTest;
import com.ui.model.Product;
import com.ui.pages.InventoryPage;
import com.ui.pages.LoginPage;
import org.testng.Assert;
import org.testng.annotations.Test;

/** Scenario 8 (edge case): sorting the product list. */
public class InventoryTest extends BaseTest {

    @Test
    public void sortByPriceLowToHighOrdersAllPricesAscending() {
        InventoryPage inventory = new LoginPage()
                .loginAs(STANDARD_USER, PASSWORD)
                .sortBy(PRICE_LOW_TO_HIGH);

        // Web-first sync points: the new sort is applied and every product is listed
        assertThat(inventory.activeSortOption()).hasText(PRICE_LOW_TO_HIGH.label());
        assertThat(inventory.itemPrices()).hasCount(Product.values().length);

        // Read ALL prices ("$7.99" -> 7.99) and check each one is >= the one before it
        List<BigDecimal> prices = inventory.itemPrices().allTextContents().stream()
                .map(text -> new BigDecimal(text.trim().replace("$", "")))
                .toList();
        for (int i = 1; i < prices.size(); i++) {
            Assert.assertTrue(prices.get(i - 1).compareTo(prices.get(i)) <= 0,
                    "Prices are not in non-decreasing order: " + prices);
        }
    }
}
