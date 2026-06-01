package com.qaframework.web;

import com.qaframework.base.BaseTest;
import com.qaframework.pages.HomePage;
import com.qaframework.pages.LoginPage;
import com.qaframework.pages.ProductSearchResultPage;
import com.qaframework.utils.TestDataUtil;
import io.qameta.allure.*;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

/**
 * ProductSearchTest — covers product search and browse scenarios.
 */
@Epic("Product Catalogue")
@Feature("Search Module")
public class ProductSearchTest extends BaseTest {

    private HomePage homePage;

    @BeforeMethod(alwaysRun = true)
    public void loginBeforeTest() {
        LoginPage loginPage = new LoginPage(driver);
        homePage = loginPage.loginAs(TestDataUtil.VALID_EMAIL, TestDataUtil.VALID_PASSWORD);
    }

    @Test(groups = {"smoke", "regression"})
    @Story("Valid product search")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify products are shown when a valid keyword is searched")
    public void testSearch_ValidKeyword() {
        log.info("TC006 - Search with valid keyword");
        ProductSearchResultPage resultPage = homePage.searchFor("laptop");

        Assert.assertTrue(resultPage.areResultsDisplayed(),
                "Search results should be displayed for 'laptop'");
        Assert.assertTrue(resultPage.getResultCount() > 0,
                "At least one result should be returned");
        log.info("TC006 PASSED - Found {} results", resultPage.getResultCount());
    }

    @Test(groups = {"regression"})
    @Story("No results for invalid keyword")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify 'no results' message when keyword has no match")
    public void testSearch_NoResults() {
        log.info("TC007 - Search with keyword that returns no results");
        ProductSearchResultPage resultPage = homePage.searchFor("xyzinvalidproduct12345");

        Assert.assertTrue(resultPage.isNoResultsDisplayed(),
                "No results message should be shown");
        Assert.assertEquals(resultPage.getResultCount(), 0,
                "Result count should be zero");
        log.info("TC007 PASSED");
    }

    @Test(groups = {"regression"})
    @Story("Add product to cart from search")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify a product from search results can be added to cart")
    public void testSearch_AddToCart() {
        log.info("TC008 - Search and add first product to cart");
        String initialCartCount = homePage.getCartItemCount();

        ProductSearchResultPage resultPage = homePage.searchFor("book");
        Assert.assertTrue(resultPage.areResultsDisplayed(), "Pre-condition: results must appear");

        resultPage.addFirstProductToCart();

        // Re-check cart count on homepage
        driver.get(config.getBaseUrl());
        String updatedCartCount = homePage.getCartItemCount();
        Assert.assertNotEquals(updatedCartCount, initialCartCount,
                "Cart count should increase after adding product");
        log.info("TC008 PASSED - Cart updated: {} -> {}", initialCartCount, updatedCartCount);
    }

    @Test(groups = {"regression"})
    @Story("Search is case-insensitive")
    @Severity(SeverityLevel.MINOR)
    @Description("Verify search returns results regardless of letter case")
    public void testSearch_CaseInsensitive() {
        log.info("TC009 - Case-insensitive search");
        ProductSearchResultPage lower = homePage.searchFor("laptop");
        int lowerCount = lower.getResultCount();

        driver.get(config.getBaseUrl());
        homePage = new HomePage(driver);
        ProductSearchResultPage upper = homePage.searchFor("LAPTOP");
        int upperCount = upper.getResultCount();

        Assert.assertEquals(upperCount, lowerCount,
                "Search results should be the same regardless of case");
        log.info("TC009 PASSED - Both cases returned {} results", lowerCount);
    }
}
