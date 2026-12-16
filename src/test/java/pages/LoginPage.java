package pages;

import com.microsoft.playwright.Page;
import com.microsoft.playwright.Locator;

public class LoginPage {

    private final Page page;

    private final Locator usernameInput;
    private final Locator passwordInput;
    private final Locator loginButton;
    private final Locator errorMessage;
    private final Locator productsTitle;

    public LoginPage(Page page) {

        this.page = page;

        usernameInput = page.locator("#user-name");

        passwordInput = page.locator("#password");

        loginButton = page.locator("#login-button");

        errorMessage = page.locator(
                "[data-test='error']"
        );

        productsTitle = page.locator(".title");
    }

    public void enterUsername(String username) {

        usernameInput.fill(username);
    }

    public void enterPassword(String password) {

        passwordInput.fill(password);
    }

    public void clickLogin() {

        loginButton.click();
    }

    public void login(String username, String password) {

        enterUsername(username);
        enterPassword(password);
        clickLogin();
    }

    public Locator getErrorMessage() {

        return errorMessage;
    }

    public Locator getProductsTitle() {

        return productsTitle;
    }

    public Locator getLoginButton() {

        return loginButton;
    }
}