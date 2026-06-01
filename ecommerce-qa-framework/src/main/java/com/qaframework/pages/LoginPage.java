package com.qaframework.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * LoginPage — Page Object for the login/authentication page.
 * Encapsulates all login-related locators and actions.
 */
public class LoginPage extends BasePage {

    // --- Locators ---
    private final By emailField      = By.id("Email");
    private final By passwordField   = By.id("Password");
    private final By loginButton     = By.cssSelector("input[value='Log in']");
    private final By errorMessage    = By.cssSelector(".validation-summary-errors");
    private final By logoutLink      = By.cssSelector("a[href='/logout']");
    private final By registerLink    = By.cssSelector("a[href='/register']");
    private final By forgotPwdLink   = By.cssSelector("a[href='/passwordrecovery']");
    private final By accountName     = By.cssSelector(".account");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    // --- Actions ---

    public LoginPage navigateTo() {
        driver.get(driver.getCurrentUrl().split("/")[0] + "//demowebshop.tricentis.com/login");
        log.info("Navigated to Login page");
        return this;
    }

    public LoginPage enterEmail(String email) {
        type(emailField, email);
        return this;
    }

    public LoginPage enterPassword(String password) {
        type(passwordField, password);
        return this;
    }

    public HomePage clickLogin() {
        click(loginButton);
        log.info("Login button clicked");
        return new HomePage(driver);
    }

    /**
     * Full login flow in one call.
     */
    public HomePage loginAs(String email, String password) {
        log.info("Logging in as: {}", email);
        enterEmail(email);
        enterPassword(password);
        return clickLogin();
    }

    public LoginPage loginWithInvalidCredentials(String email, String password) {
        enterEmail(email);
        enterPassword(password);
        click(loginButton);
        return this;
    }

    // --- Assertions support ---

    public boolean isErrorMessageDisplayed() {
        return isDisplayed(errorMessage);
    }

    public String getErrorMessage() {
        return getText(errorMessage);
    }

    public boolean isLogoutLinkPresent() {
        return isDisplayed(logoutLink);
    }

    public String getLoggedInAccountName() {
        return getText(accountName);
    }
}
