package pages;

import com.microsoft.playwright.Page;
import com.microsoft.playwright.Locator;

import java.util.List;

public class CartPage {

    private final Locator cartTitle;
    private final Locator cartItems;
    private final Locator cartItemNames;
    private final Locator cartBadge;
    private final Locator removeBackpackButton;
    private final Locator removeBikeLightButton;
    private final Locator continueShoppingButton;
    private final Locator checkoutButton;

    public CartPage(Page page) {

        cartTitle = page.locator(".title");

        cartItems = page.locator(".cart_item");

        cartItemNames = page.locator(
                ".cart_item .inventory_item_name"
        );

        cartBadge = page.locator(
                ".shopping_cart_badge"
        );

        removeBackpackButton = page.locator(
                "#remove-sauce-labs-backpack"
        );

        removeBikeLightButton = page.locator(
                "#remove-sauce-labs-bike-light"
        );

        continueShoppingButton = page.locator(
                "#continue-shopping"
        );

        checkoutButton = page.locator("#checkout");
    }

    public Locator getCartTitle() {
        return cartTitle;
    }

    public Locator getCartItems() {
        return cartItems;
    }

    public Locator getCartItemNames() {
        return cartItemNames;
    }

    public int getCartItemCount() {
        return cartItems.count();
    }

    public List<String> getProductNames() {
        return cartItemNames.allTextContents();
    }

    public Locator getCartBadge() {
        return cartBadge;
    }

    public void removeBackpack() {
        removeBackpackButton.click();
    }

    public void removeBikeLight() {
        removeBikeLightButton.click();
    }

    public void continueShopping() {
        continueShoppingButton.click();
    }

    public void clickCheckout() {
        checkoutButton.click();
    }
}