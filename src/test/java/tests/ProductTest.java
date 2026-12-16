package tests;

import base.BaseTest;
import pages.LoginPage;
import pages.ProductsPage;

import org.testng.Assert;
import org.testng.annotations.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import static com.microsoft.playwright.assertions
        .PlaywrightAssertions.assertThat;

public class ProductTest extends BaseTest {

    private ProductsPage loginToApplication() {

        LoginPage loginPage = new LoginPage(page);

        loginPage.login(
                getProperty("username"),
                getProperty("password")
        );

        ProductsPage productsPage =
                new ProductsPage(page);

        assertThat(productsPage.getProductsTitle())
                .hasText("Products");

        return productsPage;
    }

    private BigDecimal convertPrice(String price) {

        return new BigDecimal(
                price.replace("$", "").trim()
        );
    }

    // TC05 - Verify Product Listing

    @Test(priority = 1,
            description = "TC05 - Verify product listing")
    public void productListingTest() {

        ProductsPage productsPage =
                loginToApplication();

        assertThat(productsPage.getProductItems())
                .hasCount(6);

        List<String> productNames =
                productsPage.getProductNames();

        Assert.assertTrue(
                productNames.contains(
                        "Sauce Labs Backpack"
                ),
                "Sauce Labs Backpack is missing"
        );

        Assert.assertTrue(
                productNames.contains(
                        "Sauce Labs Bike Light"
                ),
                "Sauce Labs Bike Light is missing"
        );

        System.out.println(
                "Total Products: "
                        + productsPage.getProductCount()
        );

        for (String product : productNames) {

            System.out.println(product);
        }

        System.out.println(
                "TC05: Product Listing Test Passed"
        );
    }

    // TC06 - Verify Low to High Price Sorting

    @Test(priority = 2,
            description = "TC06 - Price Low to High")
    public void priceLowToHighTest() {

        ProductsPage productsPage =
                loginToApplication();

        assertThat(productsPage.getProductItems())
                .hasCount(6);

        List<String> expectedPrices =
                new ArrayList<>(
                        productsPage.getProductPrices()
                );

        expectedPrices.sort(
                Comparator.comparing(this::convertPrice)
        );

        productsPage.sortPriceLowToHigh();

        assertThat(productsPage.getPriceLocator())
                .hasText(
                        expectedPrices.toArray(
                                new String[0]
                        )
                );

        System.out.println(
                "Expected Prices: " + expectedPrices
        );

        System.out.println(
                "Actual Prices: "
                        + productsPage.getProductPrices()
        );

        System.out.println(
                "TC06: Low to High Sorting Passed"
        );
    }

    // TC06B - Verify High to Low Price Sorting

    @Test(priority = 3,
            description = "TC06B - Price High to Low")
    public void priceHighToLowTest() {

        ProductsPage productsPage =
                loginToApplication();

        assertThat(productsPage.getProductItems())
                .hasCount(6);

        List<String> expectedPrices =
                new ArrayList<>(
                        productsPage.getProductPrices()
                );

        expectedPrices.sort(
                Comparator.comparing(this::convertPrice)
                        .reversed()
        );

        productsPage.sortPriceHighToLow();

        assertThat(productsPage.getPriceLocator())
                .hasText(
                        expectedPrices.toArray(
                                new String[0]
                        )
                );

        System.out.println(
                "Expected Prices: " + expectedPrices
        );

        System.out.println(
                "Actual Prices: "
                        + productsPage.getProductPrices()
        );

        System.out.println(
                "TC06B: High to Low Sorting Passed"
        );
    }

    // TC15 - Verify Product Details

    @Test(priority = 4,
            description = "TC15 - Verify product details")
    public void productDetailsTest() {

        ProductsPage productsPage =
                loginToApplication();

        productsPage.openProduct(
                "Sauce Labs Backpack"
        );

        assertThat(productsPage.getProductDetailsName())
                .hasText("Sauce Labs Backpack");

        Assert.assertTrue(
                page.url().contains("inventory-item.html"),
                "Product details page did not open"
        );

        System.out.println(
                "TC15: Product Details Test Passed"
        );
    }

    // TC14 - Verify Logout

    @Test(priority = 5,
            description = "TC14 - Verify logout")
    public void logoutTest() {

        ProductsPage productsPage =
                loginToApplication();

        productsPage.logout();

        LoginPage loginPage = new LoginPage(page);

        assertThat(loginPage.getLoginButton())
                .isVisible();

        assertThat(page)
                .hasURL(getProperty("baseUrl"));

        System.out.println(
                "TC14: Logout Test Passed"
        );
    }
}