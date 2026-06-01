package com.qaframework.utils;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import com.qaframework.config.ConfigReader;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * ExtentReportManager — thread-safe Extent Reports manager.
 * Generates a rich HTML report after each test run.
 *
 * Usage in tests:
 *   ExtentTest test = ExtentReportManager.createTest("LoginTest - valid credentials");
 *   test.pass("Login successful");
 *   ExtentReportManager.flush();  // in @AfterSuite
 */
public class ExtentReportManager {

    private static final Logger log = LogManager.getLogger(ExtentReportManager.class);
    private static ExtentReports extent;
    private static final ThreadLocal<ExtentTest> testThread = new ThreadLocal<>();

    private ExtentReportManager() {}

    public static synchronized ExtentReports getExtentReports() {
        if (extent == null) {
            ConfigReader config = ConfigReader.getInstance();
            String timestamp = LocalDateTime.now()
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss"));
            String reportPath = config.getExtentReportDir()
                    + "/QA_Report_" + timestamp + ".html";

            ExtentSparkReporter spark = new ExtentSparkReporter(reportPath);
            spark.config().setDocumentTitle("E-Commerce QA Report");
            spark.config().setReportName("Automation Test Report");
            spark.config().setTheme(Theme.DARK);
            spark.config().setEncoding("UTF-8");

            extent = new ExtentReports();
            extent.attachReporter(spark);
            extent.setSystemInfo("Project", "E-Commerce QA Automation Framework");
            extent.setSystemInfo("Tester", System.getProperty("user.name"));
            extent.setSystemInfo("OS", System.getProperty("os.name"));
            extent.setSystemInfo("Java Version", System.getProperty("java.version"));

            log.info("Extent Report initialized at: {}", reportPath);
        }
        return extent;
    }

    public static ExtentTest createTest(String testName) {
        ExtentTest test = getExtentReports().createTest(testName);
        testThread.set(test);
        return test;
    }

    public static ExtentTest createTest(String testName, String description) {
        ExtentTest test = getExtentReports().createTest(testName, description);
        testThread.set(test);
        return test;
    }

    public static ExtentTest getTest() {
        return testThread.get();
    }

    public static void flush() {
        if (extent != null) {
            extent.flush();
            log.info("Extent Report flushed.");
        }
    }
}
