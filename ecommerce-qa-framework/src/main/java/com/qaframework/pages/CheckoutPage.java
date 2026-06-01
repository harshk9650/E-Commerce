package com.qaframework.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * CheckoutPage — Page Object for the multi-step checkout flow.
 */
public class CheckoutPage extends BasePage {

    // Billing address
    private final By firstNameField     = By.id("BillingNewAddress_FirstName");
    private final By lastNameField      = By.id("BillingNewAddress_LastName");
    private final By emailField         = By.id("BillingNewAddress_Email");
    private final By countryDropdown    = By.id("BillingNewAddress_CountryId");
    private final By cityField          = By.id("BillingNewAddress_City");
    private final By addressField       = By.id("BillingNewAddress_Address1");
    private final By zipField           = By.id("BillingNewAddress_ZipPostalCode");
    private final By phoneField         = By.id("BillingNewAddress_PhoneNumber");
    private final By continueButton     = By.cssSelector("#billing-buttons-container input.button-1");

    // Payment
    private final By checkPaymentRadio  = By.id("paymentmethod_0");
    private final By paymentContinue    = By.cssSelector("#payment-method-buttons-container input.button-1");
    private final By confirmOrderBtn    = By.cssSelector("#confirm-order-buttons-container input.button-1");
    private final By orderConfirmMsg    = By.cssSelector(".order-completed .title");

    public CheckoutPage(WebDriver driver) {
        super(driver);
    }

    public CheckoutPage fillBillingAddress(String firstName, String lastName, String email,
                                           String country, String city, String address,
                                           String zip, String phone) {
        type(firstNameField, firstName);
        type(lastNameField, lastName);
        type(emailField, email);
        type(cityField, city);
        type(addressField, address);
        type(zipField, zip);
        type(phoneField, phone);
        log.info("Billing address filled for: {} {}", firstName, lastName);
        return this;
    }

    public CheckoutPage clickContinue() {
        click(continueButton);
        return this;
    }

    public CheckoutPage selectCheckPayment() {
        click(checkPaymentRadio);
        click(paymentContinue);
        return this;
    }

    public CheckoutPage confirmOrder() {
        click(confirmOrderBtn);
        log.info("Order confirmed");
        return this;
    }

    public boolean isOrderSuccessful() {
        return getText(orderConfirmMsg).toLowerCase().contains("your order has been successfully processed");
    }
}
