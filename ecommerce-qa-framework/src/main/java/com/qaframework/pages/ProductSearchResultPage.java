package com.qaframework.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;
import java.util.stream.Collectors;

/**
 * ProductSearchResultPage — Page Object for product search results.
 */
public class ProductSearchResultPage extends BasePage {

    private final By productTitles      = By.cssSelector(".product-title a");
    private final By productPrices      = By.cssSelector(".product-price span");
    private final By addToCartButtons   = By.cssSelector("input[value='Add to cart']");
    private final By noResultsMsg       = By.cssSelector(".no-result");
    private final By searchResultsCount = By.cssSelector(".product-selectors");
    private final By sortDropdown       = By.id("products-orderby");
    private final By pageTitle          = By.cssSelector(".page-title h1");

    public ProductSearchResultPage(WebDriver driver) {
        super(driver);
    }

    public List<String> getProductTitles() {
        return driver.findElements(productTitles)
                .stream()
                .map(WebElement::getText)
                .collect(Collectors.toList());
    }

    public List<String> getProductPrices() {
        return driver.findElements(productPrices)
                .stream()
                .map(WebElement::getText)
                .collect(Collectors.toList());
    }

    public int getResultCount() {
        return driver.findElements(productTitles).size();
    }

    public boolean isNoResultsDisplayed() {
        return isDisplayed(noResultsMsg);
    }

    public ProductSearchResultPage addFirstProductToCart() {
        List<WebElement> buttons = driver.findElements(addToCartButtons);
        if (!buttons.isEmpty()) {
            jsClick(buttons.get(0));
            log.info("Added first product to cart");
        }
        return this;
    }

    public boolean areResultsDisplayed() {
        return driver.findElements(productTitles).size() > 0;
    }

    public String getPageTitle() {
        return getText(pageTitle);
    }
}
