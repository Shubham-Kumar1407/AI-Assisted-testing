package pages;

import com.microsoft.playwright.Page;
import com.microsoft.playwright.Locator;

import java.util.List;

public class ProductsPage {

    private final Page page;

    private final Locator productsTitle;
    private final Locator productItems;
    private final Locator productNames;
    private final Locator productPrices;
    private final Locator sortDropdown;
    private final Locator cartIcon;
    private final Locator cartBadge;
    private final Locator menuButton;
    private final Locator logoutButton;
    private final Locator productDetailsName;

    public ProductsPage(Page page) {

        this.page = page;

        productsTitle = page.locator(".title");

        productItems = page.locator(".inventory_item");

        productNames = page.locator(
                ".inventory_item_name"
        );

        productPrices = page.locator(
                ".inventory_item_price"
        );

        sortDropdown = page.locator(
                ".product_sort_container"
        );

        cartIcon = page.locator(
                ".shopping_cart_link"
        );

        cartBadge = page.locator(
                ".shopping_cart_badge"
        );

        menuButton = page.locator(
                "#react-burger-menu-btn"
        );

        logoutButton = page.locator(
                "#logout_sidebar_link"
        );

        productDetailsName = page.locator(
                ".inventory_details_name"
        );
    }

    public Locator getProductsTitle() {
        return productsTitle;
    }

    public Locator getProductItems() {
        return productItems;
    }

    public int getProductCount() {
        return productItems.count();
    }

    public List<String> getProductNames() {
        return productNames.allTextContents();
    }

    public List<String> getProductPrices() {
        return productPrices.allTextContents();
    }

    public Locator getPriceLocator() {
        return productPrices;
    }

    public void sortPriceLowToHigh() {
        sortDropdown.selectOption("lohi");
    }

    public void sortPriceHighToLow() {
        sortDropdown.selectOption("hilo");
    }

    public void sortNameAToZ() {
        sortDropdown.selectOption("az");
    }

    public void sortNameZToA() {
        sortDropdown.selectOption("za");
    }

    public void openProduct(String productName) {

        page.getByText(
                productName,
                new Page.GetByTextOptions()
                        .setExact(true)
        ).click();
    }

    public Locator getProductDetailsName() {
        return productDetailsName;
    }

    public void addBackpackToCart() {

        page.locator(
                "#add-to-cart-sauce-labs-backpack"
        ).click();
    }

    public void addBikeLightToCart() {

        page.locator(
                "#add-to-cart-sauce-labs-bike-light"
        ).click();
    }

    public void removeBackpackFromCart() {

        page.locator(
                "#remove-sauce-labs-backpack"
        ).click();
    }

    public Locator getCartBadge() {
        return cartBadge;
    }

    public void openCart() {
        cartIcon.click();
    }

    public void logout() {

        menuButton.click();

        logoutButton.click();
    }
}