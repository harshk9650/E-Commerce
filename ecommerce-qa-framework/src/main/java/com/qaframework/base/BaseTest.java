package com.qaframework.base;

import com.qaframework.config.ConfigReader;
import com.qaframework.utils.ScreenshotUtil;
import io.github.bonigarcia.wdm.WebDriverManager;
import io.qameta.allure.Attachment;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.ITestResult;
import org.testng.annotations.*;

import java.time.Duration;

/**
 * BaseTest — parent class for all Web UI tests.
 * Manages WebDriver setup/teardown and common utilities.
 * All web test classes extend this.
 */
public class BaseTest {

    protected static final Logger log = LogManager.getLogger(BaseTest.class);
    protected static final ConfigReader config = ConfigReader.getInstance();

    protected WebDriver driver;
    protected WebDriverWait wait;

    @BeforeSuite(alwaysRun = true)
    public void globalSetup() {
        log.info("========== QA Automation Suite Started ==========");
    }

    @BeforeMethod(alwaysRun = true)
    @Parameters({"browser"})
    public void setUp(@Optional String browser) {
        String targetBrowser = (browser != null) ? browser : config.getBrowser();
        log.info("Initializing browser: {}", targetBrowser);
        driver = createDriver(targetBrowser);
        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(config.getImplicitWait()));
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(config.getPageLoadTimeout()));
        wait = new WebDriverWait(driver, Duration.ofSeconds(config.getExplicitWait()));
        driver.get(config.getBaseUrl());
        log.info("Navigated to: {}", config.getBaseUrl());
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown(ITestResult result) {
        if (result.getStatus() == ITestResult.FAILURE) {
            log.error("Test FAILED: {}", result.getName());
            captureScreenshot(result.getName());
        } else if (result.getStatus() == ITestResult.SUCCESS) {
            log.info("Test PASSED: {}", result.getName());
        } else {
            log.warn("Test SKIPPED: {}", result.getName());
        }
        if (driver != null) {
            driver.quit();
            log.info("Browser closed.");
        }
    }

    @AfterSuite(alwaysRun = true)
    public void globalTearDown() {
        log.info("========== QA Automation Suite Finished ==========");
    }

    private WebDriver createDriver(String browser) {
        switch (browser.toLowerCase()) {
            case "firefox":
                WebDriverManager.firefoxdriver().setup();
                FirefoxOptions foxOptions = new FirefoxOptions();
                if (config.isHeadless()) foxOptions.addArguments("--headless");
                return new FirefoxDriver(foxOptions);
            case "chrome":
            default:
                WebDriverManager.chromedriver().setup();
                ChromeOptions chromeOptions = new ChromeOptions();
                if (config.isHeadless()) {
                    chromeOptions.addArguments("--headless=new");
                    chromeOptions.addArguments("--no-sandbox");
                    chromeOptions.addArguments("--disable-dev-shm-usage");
                }
                chromeOptions.addArguments("--disable-notifications");
                return new ChromeDriver(chromeOptions);
        }
    }

    @Attachment(value = "Screenshot on failure: {testName}", type = "image/png")
    private byte[] captureScreenshot(String testName) {
        return ScreenshotUtil.captureScreenshot(driver, testName);
    }
}
