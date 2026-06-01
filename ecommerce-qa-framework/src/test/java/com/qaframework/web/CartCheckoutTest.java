package com.qaframework.web;

import com.qaframework.base.BaseTest;
import com.qaframework.pages.*;
import com.qaframework.utils.TestDataUtil;
import io.qameta.allure.*;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

/**
 * CartCheckoutTest — end-to-end cart and checkout flow.
 */
@Epic("Shopping")
@Feature("Cart and Checkout")
public class CartCheckoutTest extends BaseTest {

    private HomePage homePage;

    @BeforeMethod(alwaysRun = true)
    public void loginAndAddProduct() {
        LoginPage loginPage = new LoginPage(driver);
        homePage = loginPage.loginAs(TestDataUtil.VALID_EMAIL, TestDataUtil.VALID_PASSWORD);

        // Add a product to cart before each test
        ProductSearchResultPage results = homePage.searchFor("book");
        results.addFirstProductToCart();
    }

    @Test(groups = {"regression"})
    @Story("View cart")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify items added to cart are visible in the cart page")
    public void testViewCart() {
        log.info("TC010 - View cart contents");
        driver.get(config.getBaseUrl() + "/cart");
        CartPage cartPage = new CartPage(driver);

        Assert.assertFalse(cartPage.isCartEmpty(),
                "Cart should not be empty after adding a product");
        Assert.assertTrue(cartPage.getCartItemCount() >= 1,
                "At least 1 item should be in cart");
        log.info("TC010 PASSED - Cart has {} item(s)", cartPage.getCartItemCount());
    }

    @Test(groups = {"regression"})
    @Story("Remove item from cart")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify an item can be removed from the cart")
    public void testRemoveItemFromCart() {
        log.info("TC011 - Remove item from cart");
        driver.get(config.getBaseUrl() + "/cart");
        CartPage cartPage = new CartPage(driver);

        int beforeRemove = cartPage.getCartItemCount();
        cartPage.removeItem(0);

        // Allow page to refresh
        driver.navigate().refresh();
        int afterRemove = cartPage.getCartItemCount();

        Assert.assertTrue(afterRemove < beforeRemove,
                "Item count should decrease after removal");
        log.info("TC011 PASSED - Items before: {}, after: {}", beforeRemove, afterRemove);
    }

    @Test(groups = {"regression"})
    @Story("End-to-end checkout")
    @Severity(SeverityLevel.BLOCKER)
    @Description("Verify full checkout flow from cart to order confirmation")
    public void testEndToEndCheckout() {
        log.info("TC012 - End-to-end checkout");
        driver.get(config.getBaseUrl() + "/cart");
        CartPage cartPage = new CartPage(driver);
        Assert.assertFalse(cartPage.isCartEmpty(), "Pre-condition: cart must not be empty");

        CheckoutPage checkoutPage = cartPage.proceedToCheckout();
        checkoutPage
                .fillBillingAddress(
                        "Test", "User",
                        TestDataUtil.randomEmail(),
                        "United States", "New York",
                        "123 QA Street", "10001",
                        TestDataUtil.randomPhone()
                )
                .clickContinue()
                .selectCheckPayment()
                .clickContinue()
                .confirmOrder();

        Assert.assertTrue(checkoutPage.isOrderSuccessful(),
                "Order confirmation message should appear");
        log.info("TC012 PASSED - End-to-end checkout successful");
    }
}
