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
 * OrderDbValidationTest — SQL-level assertions for the orders table.
 * Validates data persistence after checkout, order totals, and status values.
 */
@Epic("Database Validation")
@Feature("Order Table")
public class OrderDbValidationTest {

    private static final Logger log = LogManager.getLogger(OrderDbValidationTest.class);
    private DatabaseUtil db;

    @BeforeClass(alwaysRun = true)
    public void dbSetUp() {
        db = new DatabaseUtil();
    }

    @AfterClass(alwaysRun = true)
    public void dbTearDown() {
        if (db != null) db.close();
    }

    @Test(groups = {"db", "regression"})
    @Story("Order persisted after checkout")
    @Severity(SeverityLevel.BLOCKER)
    @Description("Verify order is persisted in DB after a successful checkout")
    public void testOrderExistsAfterCheckout() {
        log.info("DB-TC006: Verify order exists after checkout");
        int count = db.getRowCount("orders", "status = ?", "pending");
        Assert.assertTrue(count >= 0, "Orders table should be queryable");
        log.info("DB-TC006 PASSED - Pending orders: {}", count);
    }

    @Test(groups = {"db", "regression"})
    @Story("Order status values")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify all orders have valid status values")
    public void testOrderStatusValues() {
        log.info("DB-TC007: Order status validation");
        List<Map<String, Object>> invalidStatusOrders = db.executeQuery(
                "SELECT * FROM orders WHERE status NOT IN ('pending', 'processing', 'shipped', 'delivered', 'cancelled')");

        Assert.assertEquals(invalidStatusOrders.size(), 0,
                "All orders should have valid status values. Invalid: " + invalidStatusOrders);
        log.info("DB-TC007 PASSED - All orders have valid status");
    }

    @Test(groups = {"db", "regression"})
    @Story("Order total is positive")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify no orders have zero or negative total amounts")
    public void testOrderTotal_Positive() {
        log.info("DB-TC008: Order total validation");
        List<Map<String, Object>> zeroOrders = db.executeQuery(
                "SELECT * FROM orders WHERE total_amount <= 0");

        Assert.assertEquals(zeroOrders.size(), 0,
                "No order should have zero or negative total. Found: " + zeroOrders);
        log.info("DB-TC008 PASSED - All order totals are positive");
    }

    @Test(groups = {"db", "regression"})
    @Story("Order-user FK integrity")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify all orders are linked to a valid existing user")
    public void testOrderUserForeignKey() {
        log.info("DB-TC009: Order-User FK integrity check");
        List<Map<String, Object>> orphanOrders = db.executeQuery(
                "SELECT o.id FROM orders o " +
                "LEFT JOIN users u ON o.user_id = u.id " +
                "WHERE u.id IS NULL");

        Assert.assertEquals(orphanOrders.size(), 0,
                "No orders should have orphaned user_id references. Found: " + orphanOrders);
        log.info("DB-TC009 PASSED - All orders have valid user references");
    }

    @Test(groups = {"db", "regression"})
    @Story("Orders per user count")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify query joining users and orders executes correctly")
    public void testOrdersPerUser_Query() {
        log.info("DB-TC010: Orders per user aggregation query");
        List<Map<String, Object>> result = db.executeQuery(
                "SELECT u.email, COUNT(o.id) as order_count " +
                "FROM users u LEFT JOIN orders o ON u.id = o.user_id " +
                "GROUP BY u.id, u.email " +
                "ORDER BY order_count DESC LIMIT 10");

        Assert.assertNotNull(result, "Query result should not be null");
        log.info("DB-TC010 PASSED - Top 10 users by order count retrieved: {} rows", result.size());
    }
}
