package tests;

import base.BaseTest;
import pages.LoginPage;

import org.testng.annotations.Test;

import static com.microsoft.playwright.assertions
        .PlaywrightAssertions.assertThat;

public class LoginTest extends BaseTest {

    @Test(priority = 1,
            description = "TC01 - Verify valid login")
    public void validLoginTest() {

        LoginPage loginPage = new LoginPage(page);

        loginPage.login(
                getProperty("username"),
                getProperty("password")
        );

        assertThat(loginPage.getProductsTitle())
                .hasText("Products");

        assertThat(page).hasURL(
                getProperty("baseUrl") + "inventory.html"
        );

        System.out.println(
                "TC01: Valid Login Passed"
        );
    }

    @Test(priority = 2,
            description = "TC02 - Verify invalid password")
    public void invalidPasswordTest() {

        LoginPage loginPage = new LoginPage(page);

        loginPage.login(
                getProperty("username"),
                getProperty("invalidPassword")
        );

        assertThat(loginPage.getErrorMessage())
                .containsText(
                        "Username and password do not match"
                );

        System.out.println(
                "TC02: Invalid Password Test Passed"
        );
    }

    @Test(priority = 3,
            description = "TC03 - Verify locked out user")
    public void lockedOutUserTest() {

        LoginPage loginPage = new LoginPage(page);

        loginPage.login(
                getProperty("lockedUsername"),
                getProperty("password")
        );

        assertThat(loginPage.getErrorMessage())
                .containsText(
                        "Sorry, this user has been locked out"
                );

        System.out.println(
                "TC03: Locked Out User Test Passed"
        );
    }

    @Test(priority = 4,
            description = "TC04 - Verify empty credentials")
    public void emptyCredentialsTest() {

        LoginPage loginPage = new LoginPage(page);

        loginPage.login("", "");

        assertThat(loginPage.getErrorMessage())
                .containsText("Username is required");

        System.out.println(
                "TC04: Empty Credentials Test Passed"
        );
    }
}