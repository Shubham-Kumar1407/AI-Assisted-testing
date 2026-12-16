package tests;

import base.BaseTest;
import pages.LoginPage;
import pages.ProductsPage;
import pages.CartPage;

import com.microsoft.playwright.Page;

import org.testng.Assert;
import org.testng.annotations.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static com.microsoft.playwright.assertions
        .PlaywrightAssertions.assertThat;

public class CartTest extends BaseTest {

    private ProductsPage loginToApplication(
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

        return productsPage;
    }


    // TC07 - Add Single Product

    @Test(priority = 1,
            description = "TC07 - Add single product")
    public void addSingleProductTest() {

        ProductsPage productsPage =
                loginToApplication(
                        getProperty("username")
                );

        productsPage.addBackpackToCart();

        assertThat(productsPage.getCartBadge())
                .hasText("1");

        productsPage.openCart();

        CartPage cartPage = new CartPage(page);

        assertThat(cartPage.getCartTitle())
                .hasText("Your Cart");

        assertThat(cartPage.getCartItems())
                .hasCount(1);

        assertThat(cartPage.getCartItemNames())
                .hasText("Sauce Labs Backpack");

        System.out.println(
                "Cart Products: "
                        + cartPage.getProductNames()
        );

        System.out.println(
                "TC07: Single Product Test Passed"
        );
    }


    // TC08 - Add Multiple Products

    @Test(priority = 2,
            description = "TC08 - Add multiple products")
    public void addMultipleProductsTest() {

        ProductsPage productsPage =
                loginToApplication(
                        getProperty("username")
                );

        productsPage.addBackpackToCart();

        productsPage.addBikeLightToCart();

        assertThat(productsPage.getCartBadge())
                .hasText("2");

        productsPage.openCart();

        CartPage cartPage = new CartPage(page);

        assertThat(cartPage.getCartTitle())
                .hasText("Your Cart");

        assertThat(cartPage.getCartItems())
                .hasCount(2);

        List<String> products =
                cartPage.getProductNames();

        Assert.assertTrue(
                products.contains("Sauce Labs Backpack"),
                "Backpack is missing from cart"
        );

        Assert.assertTrue(
                products.contains("Sauce Labs Bike Light"),
                "Bike Light is missing from cart"
        );

        System.out.println(
                "Cart Products: " + products
        );

        System.out.println(
                "TC08: Multiple Products Test Passed"
        );
    }


    // TC09 - Remove Product

    @Test(priority = 3,
            description = "TC09 - Remove product from cart")
    public void removeProductTest() {

        ProductsPage productsPage =
                loginToApplication(
                        getProperty("username")
                );

        productsPage.addBackpackToCart();

        productsPage.addBikeLightToCart();

        productsPage.openCart();

        CartPage cartPage = new CartPage(page);

        assertThat(cartPage.getCartItems())
                .hasCount(2);

        cartPage.removeBackpack();

        assertThat(cartPage.getCartItems())
                .hasCount(1);

        assertThat(cartPage.getCartBadge())
                .hasText("1");

        assertThat(cartPage.getCartItemNames())
                .hasText("Sauce Labs Bike Light");

        Assert.assertFalse(
                cartPage.getProductNames()
                        .contains("Sauce Labs Backpack"),
                "Removed product is still in cart"
        );

        System.out.println(
                "Remaining Products: "
                        + cartPage.getProductNames()
        );

        System.out.println(
                "TC09: Remove Product Test Passed"
        );
    }


    // TC12 - Application Defect Detection

    @Test(priority = 4,
            description = "TC12 - Problem user cart validation")
    public void problemUserCartTest() throws Exception {

        ProductsPage productsPage =
                loginToApplication(
                        getProperty("problemUsername")
                );

        productsPage.addBackpackToCart();

        productsPage.addBikeLightToCart();

        productsPage.openCart();

        CartPage cartPage = new CartPage(page);

        assertThat(cartPage.getCartTitle())
                .hasText("Your Cart");

        try {

            assertThat(cartPage.getCartItems())
                    .hasCount(2);

            List<String> products =
                    cartPage.getProductNames();

            Assert.assertTrue(
                    products.contains("Sauce Labs Backpack"),
                    "Backpack is missing"
            );

            Assert.assertTrue(
                    products.contains("Sauce Labs Bike Light"),
                    "Bike Light is missing"
            );

            System.out.println(
                    "TC12: No cart defect detected"
            );

        } catch (AssertionError error) {

            System.out.println(
                    "WARNING: POSSIBLE APPLICATION BUG"
            );

            System.out.println(
                    "Expected: Backpack and Bike Light"
            );

            System.out.println(
                    "Actual Products: "
                            + cartPage.getProductNames()
            );

            System.out.println(
                    "Actual Cart Count: "
                            + cartPage.getCartItemCount()
            );

            try {

                Path directory = Path.of(
                        getProperty("screenshotPath")
                );

                Files.createDirectories(directory);

                Path screenshot = directory.resolve(
                        "TC12_Cart_Bug_"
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

            throw error;
        }
    }
}