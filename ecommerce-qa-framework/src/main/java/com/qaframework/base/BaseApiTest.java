package com.qaframework.base;

import com.qaframework.config.ConfigReader;
import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.filter.log.RequestLoggingFilter;
import io.restassured.filter.log.ResponseLoggingFilter;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import io.restassured.specification.ResponseSpecification;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.annotations.BeforeClass;

import java.util.concurrent.TimeUnit;

/**
 * BaseApiTest — base class for all REST API tests.
 * Sets up RequestSpec and ResponseSpec with base URI, headers, logging.
 */
public class BaseApiTest {

    protected static final Logger log = LogManager.getLogger(BaseApiTest.class);
    protected static final ConfigReader config = ConfigReader.getInstance();

    protected RequestSpecification requestSpec;
    protected ResponseSpecification responseSpec;

    @BeforeClass(alwaysRun = true)
    public void apiSetUp() {
        RestAssured.baseURI = config.getApiBaseUrl();

        requestSpec = new RequestSpecBuilder()
                .setBaseUri(config.getApiBaseUrl())
                .setContentType(ContentType.JSON)
                .setAccept(ContentType.JSON)
                .addFilter(new RequestLoggingFilter())
                .addFilter(new ResponseLoggingFilter())
                .build();

        responseSpec = new ResponseSpecBuilder()
                .expectResponseTime(org.hamcrest.Matchers.lessThan(
                        (long) config.getApiTimeout()), TimeUnit.SECONDS)
                .build();

        log.info("API Base URI set to: {}", config.getApiBaseUrl());
    }

    /**
     * Returns a RequestSpecification with Bearer token auth header.
     */
    protected RequestSpecification withAuth(String token) {
        return RestAssured.given()
                .spec(requestSpec)
                .header("Authorization", "Bearer " + token);
    }
}
