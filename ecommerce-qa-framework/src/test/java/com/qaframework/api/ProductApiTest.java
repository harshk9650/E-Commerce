package com.qaframework.api;

import com.qaframework.base.BaseApiTest;
import io.qameta.allure.*;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

/**
 * ProductApiTest — covers the /products (unknown) RESTful resource on reqres.in.
 * Demonstrates GET list, GET by ID, and schema validation.
 */
@Epic("API Testing")
@Feature("Product API")
public class ProductApiTest extends BaseApiTest {

    private static final String PRODUCTS_ENDPOINT = "/unknown";

    @Test(groups = {"api", "regression"})
    @Story("GET all products")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify GET /products returns 200 with product list")
    public void testGetAllProducts() {
        log.info("PROD-TC001: GET /unknown (products list)");
        given()
            .spec(requestSpec)
        .when()
            .get(PRODUCTS_ENDPOINT)
        .then()
            .statusCode(200)
            .body("data", notNullValue())
            .body("data.size()", greaterThan(0))
            .body("total", greaterThan(0))
            .body("per_page", notNullValue());

        log.info("PROD-TC001 PASSED");
    }

    @Test(groups = {"api", "regression"})
    @Story("GET single product")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify GET /products/{id} returns correct product with all fields")
    public void testGetSingleProduct() {
        log.info("PROD-TC002: GET /unknown/2");
        Response response =
            given()
                .spec(requestSpec)
            .when()
                .get(PRODUCTS_ENDPOINT + "/2")
            .then()
                .statusCode(200)
                .body("data.id", equalTo(2))
                .body("data.name", notNullValue())
                .body("data.year", notNullValue())
                .body("data.color", notNullValue())
                .body("data.pantone_value", notNullValue())
                .extract().response();

        String productName = response.jsonPath().getString("data.name");
        Assert.assertNotNull(productName, "Product name should not be null");
        log.info("PROD-TC002 PASSED - Product: {}", productName);
    }

    @Test(groups = {"api", "regression"})
    @Story("Product list - schema validation")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify each product in the list has required fields")
    public void testProductList_SchemaValidation() {
        log.info("PROD-TC003: Schema validation for product list");
        Response response =
            given()
                .spec(requestSpec)
            .when()
                .get(PRODUCTS_ENDPOINT)
            .then()
                .statusCode(200)
                .extract().response();

        List<Integer> ids    = response.jsonPath().getList("data.id");
        List<String> names   = response.jsonPath().getList("data.name");
        List<Integer> years  = response.jsonPath().getList("data.year");
        List<String> colors  = response.jsonPath().getList("data.color");

        Assert.assertFalse(ids.isEmpty(),    "IDs list should not be empty");
        Assert.assertFalse(names.isEmpty(),  "Names list should not be empty");
        Assert.assertFalse(years.isEmpty(),  "Years list should not be empty");
        Assert.assertFalse(colors.isEmpty(), "Colors list should not be empty");

        // All IDs should be positive
        ids.forEach(id -> Assert.assertTrue(id > 0, "Product ID must be positive"));
        log.info("PROD-TC003 PASSED - Validated {} products", ids.size());
    }

    @Test(groups = {"api", "regression"})
    @Story("Product not found")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify 404 for non-existent product ID")
    public void testGetProduct_NotFound() {
        log.info("PROD-TC004: GET /unknown/9999");
        given()
            .spec(requestSpec)
        .when()
            .get(PRODUCTS_ENDPOINT + "/9999")
        .then()
            .statusCode(404);

        log.info("PROD-TC004 PASSED");
    }
}
