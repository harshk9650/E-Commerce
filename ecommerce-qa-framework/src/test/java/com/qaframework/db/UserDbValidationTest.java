package com.qaframework.db;

import com.qaframework.utils.DatabaseUtil;
import io.qameta.allure.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.util.List;
import java.util.Map;

/**
 * UserDbValidationTest — SQL-level assertions for the users table.
 *
 * NOTE: These tests require a running MySQL instance with the ecommerce_test schema.
 * Schema setup script: src/test/resources/sql/schema.sql
 * To run these only: mvn test -Dgroups=db
 */
@Epic("Database Validation")
@Feature("User Table")
public class UserDbValidationTest {

    private static final Logger log = LogManager.getLogger(UserDbValidationTest.class);
    private DatabaseUtil db;

    @BeforeClass(alwaysRun = true)
    public void dbSetUp() {
        db = new DatabaseUtil();
        log.info("DB connection established for UserDbValidationTest");
    }

    @AfterClass(alwaysRun = true)
    public void dbTearDown() {
        if (db != null) db.close();
    }

    @Test(groups = {"db", "regression"})
    @Story("User record exists after registration")
    @Severity(SeverityLevel.BLOCKER)
    @Description("Verify that a registered user exists in the users table")
    public void testUserExistsInDb() {
        log.info("DB-TC001: Verify user exists in DB");
        boolean exists = db.recordExists("users", "email = ?", "test_qa@automation.com");
        Assert.assertTrue(exists,
                "User 'test_qa@automation.com' should exist in the users table");
        log.info("DB-TC001 PASSED");
    }

    @Test(groups = {"db", "regression"})
    @Story("User data integrity")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify all required user fields are populated correctly")
    public void testUserDataIntegrity() {
        log.info("DB-TC002: User data integrity check");
        List<Map<String, Object>> rows = db.executeQuery(
                "SELECT * FROM users WHERE email = ?", "test_qa@automation.com");

        Assert.assertFalse(rows.isEmpty(), "Query should return at least one row");
        Map<String, Object> user = rows.get(0);

        Assert.assertNotNull(user.get("id"),         "User ID must not be null");
        Assert.assertNotNull(user.get("email"),      "Email must not be null");
        Assert.assertNotNull(user.get("first_name"), "First name must not be null");
        Assert.assertNotNull(user.get("created_at"), "Created date must not be null");

        log.info("DB-TC002 PASSED - User: {}", user);
    }

    @Test(groups = {"db", "regression"})
    @Story("User count")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify total user count is greater than zero")
    public void testUserCount_GreaterThanZero() {
        log.info("DB-TC003: User count check");
        int count = db.getRowCount("users", null);
        Assert.assertTrue(count > 0, "User table should have at least one record");
        log.info("DB-TC003 PASSED - Total users: {}", count);
    }

    @Test(groups = {"db", "regression"})
    @Story("No duplicate emails")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify no duplicate email addresses exist in the users table")
    public void testNoDuplicateEmails() {
        log.info("DB-TC004: Duplicate email check");
        List<Map<String, Object>> duplicates = db.executeQuery(
                "SELECT email, COUNT(*) as cnt FROM users GROUP BY email HAVING COUNT(*) > 1");

        Assert.assertEquals(duplicates.size(), 0,
                "No duplicate emails should exist in users table. Found: " + duplicates);
        log.info("DB-TC004 PASSED - No duplicate emails found");
    }

    @Test(groups = {"db", "regression"})
    @Story("Active users query")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify active users can be retrieved correctly")
    public void testActiveUsersQuery() {
        log.info("DB-TC005: Active users query");
        List<Map<String, Object>> activeUsers = db.executeQuery(
                "SELECT * FROM users WHERE status = ? AND created_at >= DATE_SUB(NOW(), INTERVAL 30 DAY)",
                "active");
        // Assertion: result should not throw exception; list may be empty in test env
        Assert.assertNotNull(activeUsers, "Query result should not be null");
        log.info("DB-TC005 PASSED - Active users in last 30 days: {}", activeUsers.size());
    }
}
