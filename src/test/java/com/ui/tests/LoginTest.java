package com.ui.tests;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static com.ui.testdata.TestData.LOCKED_OUT_ERROR;
import static com.ui.testdata.TestData.LOCKED_OUT_USER;
import static com.ui.testdata.TestData.PASSWORD;
import static com.ui.testdata.TestData.PRODUCTS_TITLE;
import static com.ui.testdata.TestData.STANDARD_USER;
import static com.ui.testdata.TestData.USERNAME_REQUIRED_ERROR;
import static com.ui.testdata.TestData.WRONG_CREDENTIALS_ERROR;
import static com.ui.testdata.TestData.WRONG_PASSWORD;

import java.util.regex.Pattern;

import com.ui.base.BaseTest;
import com.ui.pages.InventoryPage;
import com.ui.pages.LoginPage;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

/** Scenarios 1-3: valid login, and invalid logins driven by one DataProvider. */
public class LoginTest extends BaseTest {

    @Test
    public void validLoginOpensProductsPage() {
        InventoryPage inventory = new LoginPage().loginAs(STANDARD_USER, PASSWORD);

        assertThat(page()).hasURL(Pattern.compile(".*/inventory\\.html$"));
        assertThat(inventory.header().title()).hasText(PRODUCTS_TITLE);
    }

    /** Each row = one test run: {username, password, expected error}. */
    @DataProvider(name = "invalidLogins")
    public Object[][] invalidLogins() {
        return new Object[][] {
                { STANDARD_USER, WRONG_PASSWORD, WRONG_CREDENTIALS_ERROR },
                { LOCKED_OUT_USER, PASSWORD, LOCKED_OUT_ERROR },
                { "", PASSWORD, USERNAME_REQUIRED_ERROR }
        };
    }

    @Test(dataProvider = "invalidLogins")
    public void invalidLoginShowsError(String username, String password, String expectedError) {
        LoginPage login = new LoginPage().loginExpectingError(username, password);

        assertThat(login.errorMessage()).hasText(expectedError);
    }
}
