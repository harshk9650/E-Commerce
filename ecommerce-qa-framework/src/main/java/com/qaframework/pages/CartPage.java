package com.qaframework.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

/**
 * CartPage — Page Object for the shopping cart.
 */
public class CartPage extends BasePage {

    private final By cartItems          = By.cssSelector(".cart-item-row");
    private final By itemNames          = By.cssSelector(".product-name");
    private final By itemPrices         = By.cssSelector(".product-unit-price");
    private final By itemQuantities     = By.cssSelector(".qty-input");
    private final By orderTotal         = By.cssSelector(".order-total td:last-child");
    private final By termsCheckbox      = By.id("termsofservice");
    private final By checkoutButton     = By.id("checkout");
    private final By removeButtons      = By.cssSelector(".remove-btn");
    private final By emptyCartMsg       = By.cssSelector(".order-summary-content");

    public CartPage(WebDriver driver) {
        super(driver);
    }

    public int getCartItemCount() {
        return driver.findElements(cartItems).size();
    }

    public boolean isCartEmpty() {
        String msg = getText(emptyCartMsg);
        return msg.contains("Your Shopping Cart is empty");
    }

    public String getOrderTotal() {
        return getText(orderTotal);
    }

    public List<WebElement> getCartItems() {
        return driver.findElements(cartItems);
    }

    public CartPage updateQuantity(int itemIndex, int quantity) {
        List<WebElement> qtyFields = driver.findElements(itemQuantities);
        if (itemIndex < qtyFields.size()) {
            qtyFields.get(itemIndex).clear();
            qtyFields.get(itemIndex).sendKeys(String.valueOf(quantity));
        }
        return this;
    }

    public CartPage removeItem(int itemIndex) {
        List<WebElement> removeBtns = driver.findElements(removeButtons);
        if (itemIndex < removeBtns.size()) {
            removeBtns.get(itemIndex).click();
            log.info("Removed item at index: {}", itemIndex);
        }
        return this;
    }

    public CheckoutPage proceedToCheckout() {
        click(termsCheckbox);
        click(checkoutButton);
        log.info("Proceeding to checkout");
        return new CheckoutPage(driver);
    }
}
