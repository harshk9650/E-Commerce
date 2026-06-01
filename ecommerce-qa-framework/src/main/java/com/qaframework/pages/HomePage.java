package com.qaframework.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;
import java.util.stream.Collectors;

/**
 * HomePage — Page Object for the e-commerce home/dashboard page.
 */
public class HomePage extends BasePage {

    private final By searchBox          = By.id("small-searchterms");
    private final By searchButton       = By.cssSelector("input[value='Search']");
    private final By cartCount          = By.cssSelector("#topcartlink .cart-qty");
    private final By navCategories      = By.cssSelector(".top-menu > li > a");
    private final By featuredProducts   = By.cssSelector(".product-grid .product-item");
    private final By logoutLink         = By.cssSelector("a[href='/logout']");
    private final By accountLink        = By.cssSelector(".account");

    public HomePage(WebDriver driver) {
        super(driver);
    }

    public ProductSearchResultPage searchFor(String keyword) {
        log.info("Searching for: {}", keyword);
        type(searchBox, keyword);
        click(searchButton);
        return new ProductSearchResultPage(driver);
    }

    public String getCartItemCount() {
        return getText(cartCount);
    }

    public List<String> getNavigationCategories() {
        return driver.findElements(navCategories)
                .stream()
                .map(WebElement::getText)
                .collect(Collectors.toList());
    }

    public int getFeaturedProductCount() {
        return driver.findElements(featuredProducts).size();
    }

    public boolean isUserLoggedIn() {
        return isDisplayed(accountLink);
    }

    public String getLoggedInUser() {
        return getText(accountLink);
    }

    public LoginPage logout() {
        click(logoutLink);
        return new LoginPage(driver);
    }

    public boolean isHomePageLoaded() {
        return getCurrentUrl().contains("demowebshop") && isDisplayed(searchBox);
    }
}
