package tests;

import base.BaseTest;
import pages.LoginPage;
import pages.ProductsPage;
import pages.CartPage;
import pages.CheckoutPage;

import com.microsoft.playwright.Page;

import org.testng.Assert;
import org.testng.annotations.Test;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;

import static com.microsoft.playwright.assertions
        .PlaywrightAssertions.assertThat;

public class CheckoutTest extends BaseTest {

    // Common checkout setup

    private CheckoutPage openCheckout(
            String username) {

        LoginPage loginPage = new LoginPage(page);

        loginPage.login(
                username,
                getProperty("password")
        );

        ProductsPage productsPage =
                new ProductsPage(page);

        assertThat(productsPage.getProductsTitle())
                .hasText("Products");

        productsPage.addBackpackToCart();

        productsPage.openCart();

        CartPage cartPage = new CartPage(page);

        assertThat(cartPage.getCartTitle())
                .hasText("Your Cart");

        assertThat(cartPage.getCartItems())
                .hasCount(1);

        assertThat(cartPage.getCartItemNames())
                .hasText("Sauce Labs Backpack");

        cartPage.clickCheckout();

        CheckoutPage checkoutPage =
                new CheckoutPage(page);

        assertThat(checkoutPage.getCheckoutTitle())
                .hasText("Checkout: Your Information");

        return checkoutPage;
    }


    // Convert price text into numeric value

    private BigDecimal convertAmount(String text) {

        return new BigDecimal(
                text.substring(
                        text.indexOf("$") + 1
                ).trim()
        );
    }


    // TC10 - Checkout Without Details

    @Test(priority = 1,
            description = "TC10 - Checkout without details")
    public void emptyCheckoutDetailsTest() {

        CheckoutPage checkoutPage =
                openCheckout(getProperty("username"));

        checkoutPage.clickContinue();

        assertThat(checkoutPage.getErrorMessage())
                .containsText("First Name is required");

        assertThat(checkoutPage.getCheckoutTitle())
                .hasText("Checkout: Your Information");

        System.out.println(
                "First Name validation passed"
        );

        checkoutPage.enterFirstName("Test");

        checkoutPage.clickContinue();

        assertThat(checkoutPage.getErrorMessage())
                .containsText("Last Name is required");

        System.out.println(
                "Last Name validation passed"
        );

        checkoutPage.enterLastName("User");

        checkoutPage.clickContinue();

        assertThat(checkoutPage.getErrorMessage())
                .containsText("Postal Code is required");

        assertThat(checkoutPage.getCheckoutTitle())
                .hasText("Checkout: Your Information");

        System.out.println(
                "Postal Code validation passed"
        );

        System.out.println(
                "TC10: Checkout Validation Passed"
        );
    }


    // TC11 - Complete Checkout

    @Test(priority = 2,
            description = "TC11 - Complete checkout")
    public void completeCheckoutTest() {

        CheckoutPage checkoutPage =
                openCheckout(getProperty("username"));

        checkoutPage.enterCheckoutDetails(
                "Test",
                "User",
                "560001"
        );

        checkoutPage.clickContinue();

        assertThat(checkoutPage.getCheckoutTitle())
                .hasText("Checkout: Overview");

        // Calculate expected subtotal

        BigDecimal expectedSubtotal =
                BigDecimal.ZERO;

        for (String price :
                checkoutPage.getItemPrices()) {

            expectedSubtotal =
                    expectedSubtotal.add(
                            convertAmount(price)
                    );
        }

        BigDecimal actualSubtotal =
                convertAmount(
                        checkoutPage.getSubtotal()
                );

        BigDecimal actualTax =
                convertAmount(
                        checkoutPage.getTax()
                );

        BigDecimal actualTotal =
                convertAmount(
                        checkoutPage.getTotal()
                );

        BigDecimal expectedTotal =
                expectedSubtotal.add(actualTax);

        Assert.assertEquals(
                actualSubtotal.compareTo(expectedSubtotal),
                0,
                "Subtotal calculation is incorrect"
        );

        Assert.assertEquals(
                actualTotal.compareTo(expectedTotal),
                0,
                "Total amount calculation is incorrect"
        );

        System.out.println(
                "Subtotal: $" + actualSubtotal
        );

        System.out.println(
                "Tax: $" + actualTax
        );

        System.out.println(
                "Total: $" + actualTotal
        );

        checkoutPage.clickFinish();

        assertThat(checkoutPage.getCompleteHeader())
                .hasText("Thank you for your order!");

        assertThat(checkoutPage.getCheckoutTitle())
                .hasText("Checkout: Complete!");

        assertThat(page).hasURL(
                getProperty("baseUrl")
                        + "checkout-complete.html"
        );

        System.out.println(
                "Order placed successfully"
        );

        checkoutPage.clickBackHome();

        ProductsPage productsPage =
                new ProductsPage(page);

        assertThat(productsPage.getProductsTitle())
                .hasText("Products");

        System.out.println(
                "TC11: Complete Checkout Passed"
        );
    }


    // TC13 - Problem User Checkout

    @Test(priority = 3,
            description = "TC13 - Problem user checkout")
    public void problemUserCheckoutTest() {

        CheckoutPage checkoutPage =
                openCheckout(
                        getProperty("problemUsername")
                );

        try {

            checkoutPage.enterCheckoutDetails(
                    "Test",
                    "User",
                    "560001"
            );

            System.out.println(
                    "Expected First Name: Test"
            );

            System.out.println(
                    "Actual First Name: "
                            + checkoutPage.getFirstNameValue()
            );

            System.out.println(
                    "Expected Last Name: User"
            );

            System.out.println(
                    "Actual Last Name: "
                            + checkoutPage.getLastNameValue()
            );

            checkoutPage.clickContinue();

            if (checkoutPage.getErrorMessage()
                    .isVisible()) {

                System.out.println(
                        "Application Error: "
                                + checkoutPage.getErrorMessage()
                                .innerText()
                );
            }

            assertThat(checkoutPage.getCheckoutTitle())
                    .hasText("Checkout: Overview");

            checkoutPage.clickFinish();

            assertThat(checkoutPage.getCompleteHeader())
                    .hasText("Thank you for your order!");

            System.out.println(
                    "TC13: No checkout defect detected"
            );

        } catch (AssertionError error) {

            System.out.println(
                    "================================"
            );

            System.out.println(
                    "WARNING: POSSIBLE APPLICATION BUG"
            );

            System.out.println(
                    "Test Case: TC13"
            );

            System.out.println(
                    "Expected: Checkout should complete"
            );

            System.out.println(
                    "Actual URL: " + page.url()
            );

            System.out.println(
                    "Failure: " + error.getMessage()
            );

            try {

                Path directory = Path.of(
                        getProperty("screenshotPath")
                );

                Files.createDirectories(directory);

                Path screenshot = directory.resolve(
                        "TC13_Checkout_Bug_"
                                + System.currentTimeMillis()
                                + ".png"
                );

                page.screenshot(
                        new Page.ScreenshotOptions()
                                .setPath(screenshot)
                                .setFullPage(true)
                );

                System.out.println(
                        "Screenshot saved: " + screenshot
                );

            } catch (Exception screenshotError) {

                error.addSuppressed(screenshotError);
            }

            System.out.println(
                    "================================"
            );

            throw error;
        }
    }
}