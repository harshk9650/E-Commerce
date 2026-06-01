package com.qaframework.utils;

import org.apache.commons.lang3.RandomStringUtils;

import java.util.UUID;

/**
 * TestDataUtil — generates random, unique test data.
 * Keeps tests independent by avoiding hardcoded/shared data.
 */
public class TestDataUtil {

    private TestDataUtil() { /* utility class */ }

    public static String randomEmail() {
        return "qatest_" + RandomStringUtils.randomAlphanumeric(6).toLowerCase() + "@mailtest.com";
    }

    public static String randomUsername() {
        return "user_" + RandomStringUtils.randomAlphanumeric(7);
    }

    public static String randomPassword() {
        return "Pass@" + RandomStringUtils.randomAlphanumeric(8);
    }

    public static String randomPhone() {
        return "9" + RandomStringUtils.randomNumeric(9);
    }

    public static String randomZip() {
        return RandomStringUtils.randomNumeric(6);
    }

    public static String randomAlphaString(int length) {
        return RandomStringUtils.randomAlpha(length);
    }

    public static String randomNumericString(int length) {
        return RandomStringUtils.randomNumeric(length);
    }

    public static String uniqueId() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 10);
    }

    // Preset valid test user credentials (match your test environment)
    public static final String VALID_EMAIL    = "test_qa@automation.com";
    public static final String VALID_PASSWORD = "Test@1234";
    public static final String INVALID_EMAIL  = "wrong@notexist.com";
    public static final String INVALID_PASS   = "wrongpassword";
}
