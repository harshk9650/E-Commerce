package com.qaframework.mobile;

import com.qaframework.base.BaseMobileTest;
import com.qaframework.utils.TestDataUtil;
import io.appium.java_client.AppiumBy;
import io.qameta.allure.*;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * MobileLoginTest — Appium test cases for Android login screen.
 *
 * PREREQUISITES:
 *   1. Appium server running: appium --address 127.0.0.1 --port 4723
 *   2. Android emulator/device connected: adb devices
 *   3. APK path configured in config.properties
 *
 * Run: mvn test -Dgroups=mobile
 */
@Epic("Mobile Testing")
@Feature("Mobile Login")
public class MobileLoginTest extends BaseMobileTest {

    // Locators — using Accessibility IDs and XPaths (update to match your actual app)
    private static final String EMAIL_FIELD_ID    = "com.demo.ecommerce:id/et_email";
    private static final String PASSWORD_FIELD_ID = "com.demo.ecommerce:id/et_password";
    private static final String LOGIN_BUTTON_ID   = "com.demo.ecommerce:id/btn_login";
    private static final String ERROR_TOAST_ID    = "com.demo.ecommerce:id/tv_error";
    private static final String HOME_SCREEN_ID    = "com.demo.ecommerce:id/home_container";

    @Test(groups = {"mobile", "regression"})
    @Story("Valid mobile login")
    @Severity(SeverityLevel.BLOCKER)
    @Description("Verify a valid user can log in on the Android app")
    public void testMobileLogin_Valid() {
        log.info("MOB-TC001: Valid mobile login");

        WebElement emailField = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        AppiumBy.id(EMAIL_FIELD_ID)));
        emailField.clear();
        emailField.sendKeys(TestDataUtil.VALID_EMAIL);

        driver.findElement(AppiumBy.id(PASSWORD_FIELD_ID)).sendKeys(TestDataUtil.VALID_PASSWORD);
        driver.findElement(AppiumBy.id(LOGIN_BUTTON_ID)).click();

        WebElement homeScreen = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        AppiumBy.id(HOME_SCREEN_ID)));

        Assert.assertTrue(homeScreen.isDisplayed(),
                "Home screen should be visible after successful login");
        log.info("MOB-TC001 PASSED - Mobile login successful");
    }

    @Test(groups = {"mobile", "regression"})
    @Story("Invalid mobile login")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify error is shown for invalid credentials on Android app")
    public void testMobileLogin_Invalid() {
        log.info("MOB-TC002: Invalid mobile login");

        WebElement emailField = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        AppiumBy.id(EMAIL_FIELD_ID)));
        emailField.sendKeys(TestDataUtil.INVALID_EMAIL);
        driver.findElement(AppiumBy.id(PASSWORD_FIELD_ID)).sendKeys(TestDataUtil.INVALID_PASS);
        driver.findElement(AppiumBy.id(LOGIN_BUTTON_ID)).click();

        WebElement errorMsg = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        AppiumBy.id(ERROR_TOAST_ID)));

        Assert.assertTrue(errorMsg.isDisplayed(),
                "Error message should appear for invalid credentials");
        log.info("MOB-TC002 PASSED - Error shown correctly");
    }

    @Test(groups = {"mobile", "regression"})
    @Story("Mobile login - empty fields")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify validation messages appear when login is submitted empty")
    public void testMobileLogin_EmptyFields() {
        log.info("MOB-TC003: Mobile login with empty fields");

        wait.until(ExpectedConditions.visibilityOfElementLocated(
                AppiumBy.id(LOGIN_BUTTON_ID))).click();

        WebElement errorMsg = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        AppiumBy.id(ERROR_TOAST_ID)));

        Assert.assertTrue(errorMsg.isDisplayed(),
                "Validation message should appear for empty fields");
        log.info("MOB-TC003 PASSED");
    }
}
