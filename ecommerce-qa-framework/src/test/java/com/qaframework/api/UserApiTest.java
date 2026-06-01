package com.qaframework.api;

import com.qaframework.base.BaseApiTest;
import io.qameta.allure.*;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

/**
 * UserApiTest — tests for the /users RESTful endpoint.
 * Uses reqres.in as a live mock API backend.
 *
 * Covers: GET list, GET single, POST create, PUT update, DELETE
 */
@Epic("API Testing")
@Feature("User API")
public class UserApiTest extends BaseApiTest {

    private static final String USERS_ENDPOINT = "/users";

    @Test(groups = {"api", "regression"})
    @Story("GET all users")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify GET /users returns 200 with a list of users")
    public void testGetAllUsers() {
        log.info("API-TC001: GET /users");
        given()
            .spec(requestSpec)
            .queryParam("page", 1)
        .when()
            .get(USERS_ENDPOINT)
        .then()
            .spec(responseSpec)
            .statusCode(200)
            .body("data", notNullValue())
            .body("data.size()", greaterThan(0))
            .body("data[0].id", notNullValue())
            .body("data[0].email", notNullValue());

        log.info("API-TC001 PASSED");
    }

    @Test(groups = {"api", "regression"})
    @Story("GET single user")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify GET /users/{id} returns correct user data")
    public void testGetSingleUser() {
        log.info("API-TC002: GET /users/2");
        Response response =
            given()
                .spec(requestSpec)
            .when()
                .get(USERS_ENDPOINT + "/2")
            .then()
                .statusCode(200)
                .body("data.id", equalTo(2))
                .body("data.email", notNullValue())
                .body("data.first_name", notNullValue())
                .extract().response();

        String email = response.jsonPath().getString("data.email");
        Assert.assertNotNull(email, "Email should not be null");
        Assert.assertTrue(email.contains("@"), "Email should be valid format");
        log.info("API-TC002 PASSED - User email: {}", email);
    }

    @Test(groups = {"api", "regression"})
    @Story("GET user - not found")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify 404 is returned for a non-existent user")
    public void testGetUser_NotFound() {
        log.info("API-TC003: GET /users/9999");
        given()
            .spec(requestSpec)
        .when()
            .get(USERS_ENDPOINT + "/9999")
        .then()
            .statusCode(404)
            .body(equalTo("{}"));

        log.info("API-TC003 PASSED");
    }

    @Test(groups = {"api", "regression"})
    @Story("POST create user")
    @Severity(SeverityLevel.BLOCKER)
    @Description("Verify POST /users creates a new user and returns 201")
    public void testCreateUser() {
        log.info("API-TC004: POST /users");
        String requestBody = "{ \"name\": \"QA Engineer\", \"job\": \"Automation Tester\" }";

        Response response =
            given()
                .spec(requestSpec)
                .body(requestBody)
            .when()
                .post(USERS_ENDPOINT)
            .then()
                .statusCode(201)
                .body("name", equalTo("QA Engineer"))
                .body("job", equalTo("Automation Tester"))
                .body("id", notNullValue())
                .body("createdAt", notNullValue())
                .extract().response();

        String userId = response.jsonPath().getString("id");
        Assert.assertNotNull(userId, "Created user should have an ID");
        log.info("API-TC004 PASSED - Created user ID: {}", userId);
    }

    @Test(groups = {"api", "regression"})
    @Story("PUT update user")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify PUT /users/{id} updates user and returns 200")
    public void testUpdateUser() {
        log.info("API-TC005: PUT /users/2");
        String updatedBody = "{ \"name\": \"Updated Name\", \"job\": \"Senior QA\" }";

        given()
            .spec(requestSpec)
            .body(updatedBody)
        .when()
            .put(USERS_ENDPOINT + "/2")
        .then()
            .statusCode(200)
            .body("name", equalTo("Updated Name"))
            .body("job", equalTo("Senior QA"))
            .body("updatedAt", notNullValue());

        log.info("API-TC005 PASSED");
    }

    @Test(groups = {"api", "regression"})
    @Story("PATCH partial update")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify PATCH /users/{id} allows partial update")
    public void testPatchUser() {
        log.info("API-TC006: PATCH /users/2");
        String patchBody = "{ \"job\": \"Lead QA Analyst\" }";

        given()
            .spec(requestSpec)
            .body(patchBody)
        .when()
            .patch(USERS_ENDPOINT + "/2")
        .then()
            .statusCode(200)
            .body("job", equalTo("Lead QA Analyst"))
            .body("updatedAt", notNullValue());

        log.info("API-TC006 PASSED");
    }

    @Test(groups = {"api", "regression"})
    @Story("DELETE user")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify DELETE /users/{id} returns 204 No Content")
    public void testDeleteUser() {
        log.info("API-TC007: DELETE /users/2");
        given()
            .spec(requestSpec)
        .when()
            .delete(USERS_ENDPOINT + "/2")
        .then()
            .statusCode(204);

        log.info("API-TC007 PASSED");
    }

    @Test(groups = {"api", "regression"})
    @Story("GET paginated users")
    @Severity(SeverityLevel.MINOR)
    @Description("Verify pagination works correctly")
    public void testGetUsers_Pagination() {
        log.info("API-TC008: Pagination test");
        Response page1 =
            given()
                .spec(requestSpec)
                .queryParam("page", 1)
            .when()
                .get(USERS_ENDPOINT)
            .then()
                .statusCode(200)
                .extract().response();

        Response page2 =
            given()
                .spec(requestSpec)
                .queryParam("page", 2)
            .when()
                .get(USERS_ENDPOINT)
            .then()
                .statusCode(200)
                .extract().response();

        int page1First = page1.jsonPath().getInt("data[0].id");
        int page2First = page2.jsonPath().getInt("data[0].id");
        Assert.assertNotEquals(page1First, page2First,
                "Page 1 and Page 2 should return different users");
        log.info("API-TC008 PASSED - Page1 first ID: {}, Page2 first ID: {}", page1First, page2First);
    }
}
