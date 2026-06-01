package com.qaframework.api;

import com.qaframework.base.BaseApiTest;
import io.qameta.allure.*;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

/**
 * AuthApiTest — covers /register and /login API endpoints.
 * Tests successful auth, token generation, and error handling.
 */
@Epic("API Testing")
@Feature("Authentication API")
public class AuthApiTest extends BaseApiTest {

    private static final String REGISTER_ENDPOINT = "/register";
    private static final String LOGIN_ENDPOINT     = "/login";

    @Test(groups = {"api", "smoke", "regression"})
    @Story("Successful registration")
    @Severity(SeverityLevel.BLOCKER)
    @Description("Verify /register returns 200 and a token for valid payload")
    public void testRegister_Success() {
        log.info("AUTH-TC001: POST /register - success");
        String body = "{ \"email\": \"eve.holt@reqres.in\", \"password\": \"pistol\" }";

        Response response =
            given()
                .spec(requestSpec)
                .body(body)
            .when()
                .post(REGISTER_ENDPOINT)
            .then()
                .statusCode(200)
                .body("id", notNullValue())
                .body("token", notNullValue())
                .extract().response();

        String token = response.jsonPath().getString("token");
        Assert.assertNotNull(token, "Token must be present after successful registration");
        Assert.assertFalse(token.isEmpty(), "Token must not be empty");
        log.info("AUTH-TC001 PASSED - Token: {}", token);
    }

    @Test(groups = {"api", "regression"})
    @Story("Registration - missing password")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify /register returns 400 when password is missing")
    public void testRegister_MissingPassword() {
        log.info("AUTH-TC002: POST /register - missing password");
        String body = "{ \"email\": \"sydney@fife.com\" }";

        given()
            .spec(requestSpec)
            .body(body)
        .when()
            .post(REGISTER_ENDPOINT)
        .then()
            .statusCode(400)
            .body("error", equalTo("Missing password"));

        log.info("AUTH-TC002 PASSED");
    }

    @Test(groups = {"api", "smoke", "regression"})
    @Story("Successful login")
    @Severity(SeverityLevel.BLOCKER)
    @Description("Verify /login returns 200 and a valid token")
    public void testLogin_Success() {
        log.info("AUTH-TC003: POST /login - success");
        String body = "{ \"email\": \"eve.holt@reqres.in\", \"password\": \"cityslicka\" }";

        Response response =
            given()
                .spec(requestSpec)
                .body(body)
            .when()
                .post(LOGIN_ENDPOINT)
            .then()
                .statusCode(200)
                .body("token", notNullValue())
                .extract().response();

        String token = response.jsonPath().getString("token");
        Assert.assertFalse(token.isEmpty(), "Login token should not be empty");
        log.info("AUTH-TC003 PASSED - Login token: {}", token);
    }

    @Test(groups = {"api", "regression"})
    @Story("Login - missing password")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify /login returns 400 with error message when password is absent")
    public void testLogin_MissingPassword() {
        log.info("AUTH-TC004: POST /login - missing password");
        String body = "{ \"email\": \"peter@klaven.com\" }";

        given()
            .spec(requestSpec)
            .body(body)
        .when()
            .post(LOGIN_ENDPOINT)
        .then()
            .statusCode(400)
            .body("error", equalTo("Missing password"));

        log.info("AUTH-TC004 PASSED");
    }

    @Test(groups = {"api", "regression"})
    @Story("Response time SLA")
    @Severity(SeverityLevel.MINOR)
    @Description("Verify /login responds within acceptable SLA (3 seconds)")
    public void testLogin_ResponseTime() {
        log.info("AUTH-TC005: Login response time check");
        String body = "{ \"email\": \"eve.holt@reqres.in\", \"password\": \"cityslicka\" }";

        Response response =
            given()
                .spec(requestSpec)
                .body(body)
            .when()
                .post(LOGIN_ENDPOINT)
            .then()
                .statusCode(200)
                .extract().response();

        long responseTime = response.getTime();
        Assert.assertTrue(responseTime < 3000,
                "Response time " + responseTime + "ms exceeds 3000ms SLA");
        log.info("AUTH-TC005 PASSED - Response time: {}ms", responseTime);
    }
}
