package com.qaframework.web;

import com.qaframework.base.BaseTest;
import com.qaframework.pages.HomePage;
import com.qaframework.pages.LoginPage;
import com.qaframework.utils.TestDataUtil;
import io.qameta.allure.*;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * LoginTest — covers all login/logout scenarios.
 *
 * Tags:
 *   @regression — included in full regression suite
 *   @smoke      — included in smoke/sanity suite
 */
@Epic("Authentication")
@Feature("Login Module")
public class LoginTest extends BaseTest {

    @Test(groups = {"smoke", "regression"})
    @Story("Valid login")
    @Severity(SeverityLevel.BLOCKER)
    @Description("Verify that a registered user can log in with valid credentials")
    public void testValidLogin() {
        log.info("TC001 - Valid Login");
        LoginPage loginPage = new LoginPage(driver);
        HomePage homePage = loginPage.loginAs(TestDataUtil.VALID_EMAIL, TestDataUtil.VALID_PASSWORD);

        Assert.assertTrue(homePage.isUserLoggedIn(),
                "User should be logged in after valid credentials");
        log.info("TC001 PASSED - User logged in successfully");
    }

    @Test(groups = {"regression"})
    @Story("Invalid login - wrong password")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify error message is shown for invalid credentials")
    public void testInvalidLogin_WrongPassword() {
        log.info("TC002 - Invalid Login (wrong password)");
        LoginPage loginPage = new LoginPage(driver);
        loginPage.loginWithInvalidCredentials(TestDataUtil.VALID_EMAIL, TestDataUtil.INVALID_PASS);

        Assert.assertTrue(loginPage.isErrorMessageDisplayed(),
                "Error message should be displayed for wrong password");
        Assert.assertFalse(loginPage.isLogoutLinkPresent(),
                "User should NOT be logged in");
        log.info("TC002 PASSED - Error message displayed as expected");
    }

    @Test(groups = {"regression"})
    @Story("Invalid login - unregistered email")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify error for unregistered email address")
    public void testInvalidLogin_UnregisteredEmail() {
        log.info("TC003 - Invalid Login (unregistered email)");
        LoginPage loginPage = new LoginPage(driver);
        loginPage.loginWithInvalidCredentials(TestDataUtil.INVALID_EMAIL, TestDataUtil.VALID_PASSWORD);

        Assert.assertTrue(loginPage.isErrorMessageDisplayed(),
                "Error should appear for unregistered email");
        log.info("TC003 PASSED");
    }

    @Test(groups = {"regression"})
    @Story("Invalid login - empty credentials")
    @Severity(SeverityLevel.MINOR)
    @Description("Verify validation when login is submitted with empty fields")
    public void testLogin_EmptyCredentials() {
        log.info("TC004 - Login with empty credentials");
        LoginPage loginPage = new LoginPage(driver);
        loginPage.loginWithInvalidCredentials("", "");

        Assert.assertTrue(loginPage.isErrorMessageDisplayed(),
                "Error should appear for empty credentials");
        log.info("TC004 PASSED");
    }

    @Test(groups = {"regression"})
    @Story("Logout")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify that a logged-in user can successfully log out")
    public void testLogout() {
        log.info("TC005 - Logout");
        LoginPage loginPage = new LoginPage(driver);
        HomePage homePage = loginPage.loginAs(TestDataUtil.VALID_EMAIL, TestDataUtil.VALID_PASSWORD);
        Assert.assertTrue(homePage.isUserLoggedIn(), "Pre-condition: user must be logged in");

        homePage.logout();
        Assert.assertFalse(homePage.isUserLoggedIn(),
                "User should NOT be logged in after logout");
        log.info("TC005 PASSED - Logout successful");
    }
}
