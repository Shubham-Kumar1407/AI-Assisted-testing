package pages;

import com.microsoft.playwright.Page;
import com.microsoft.playwright.Locator;

import java.util.List;

public class CheckoutPage {

    private final Locator checkoutTitle;
    private final Locator firstName;
    private final Locator lastName;
    private final Locator postalCode;
    private final Locator continueButton;
    private final Locator finishButton;
    private final Locator cancelButton;
    private final Locator errorMessage;
    private final Locator itemPrices;
    private final Locator subtotal;
    private final Locator tax;
    private final Locator total;
    private final Locator completeHeader;
    private final Locator backHomeButton;

    public CheckoutPage(Page page) {

        checkoutTitle = page.locator(".title");

        firstName = page.locator("#first-name");

        lastName = page.locator("#last-name");

        postalCode = page.locator("#postal-code");

        continueButton = page.locator("#continue");

        finishButton = page.locator("#finish");

        cancelButton = page.locator("#cancel");

        errorMessage = page.locator(
                "[data-test='error']"
        );

        itemPrices = page.locator(
                ".inventory_item_price"
        );

        subtotal = page.locator(
                ".summary_subtotal_label"
        );

        tax = page.locator(
                ".summary_tax_label"
        );

        total = page.locator(
                ".summary_total_label"
        );

        completeHeader = page.locator(
                ".complete-header"
        );

        backHomeButton = page.locator(
                "#back-to-products"
        );
    }

    public Locator getCheckoutTitle() {
        return checkoutTitle;
    }

    public void enterFirstName(String name) {
        firstName.fill(name);
    }

    public void enterLastName(String name) {
        lastName.fill(name);
    }

    public void enterPostalCode(String code) {
        postalCode.fill(code);
    }

    public void enterCheckoutDetails(
            String fname,
            String lname,
            String zip) {

        enterFirstName(fname);
        enterLastName(lname);
        enterPostalCode(zip);
    }

    public String getFirstNameValue() {
        return firstName.inputValue();
    }

    public String getLastNameValue() {
        return lastName.inputValue();
    }

    public void clickContinue() {
        continueButton.click();
    }

    public void clickFinish() {
        finishButton.click();
    }

    public void clickCancel() {
        cancelButton.click();
    }

    public Locator getErrorMessage() {
        return errorMessage;
    }

    public List<String> getItemPrices() {
        return itemPrices.allTextContents();
    }

    public String getSubtotal() {
        return subtotal.innerText();
    }

    public String getTax() {
        return tax.innerText();
    }

    public String getTotal() {
        return total.innerText();
    }

    public Locator getCompleteHeader() {
        return completeHeader;
    }

    public void clickBackHome() {
        backHomeButton.click();
    }
}