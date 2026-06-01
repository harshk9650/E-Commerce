package com.qaframework.base;

import com.qaframework.config.ConfigReader;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import java.net.MalformedURLException;
import java.net.URL;
import java.nio.file.Paths;
import java.time.Duration;

/**
 * BaseMobileTest — parent class for all Appium/Android tests.
 * Manages AndroidDriver lifecycle.
 * Requires: Appium server running + Android emulator/device connected.
 */
public class BaseMobileTest {

    protected static final Logger log = LogManager.getLogger(BaseMobileTest.class);
    protected static final ConfigReader config = ConfigReader.getInstance();

    protected AndroidDriver driver;
    protected WebDriverWait wait;

    @BeforeMethod(alwaysRun = true)
    public void mobileSetUp() throws MalformedURLException {
        log.info("Starting Appium session for device: {}", config.getDeviceName());

        UiAutomator2Options options = new UiAutomator2Options()
                .setDeviceName(config.getDeviceName())
                .setPlatformName(config.getPlatformName())
                .setPlatformVersion(config.getPlatformVersion())
                .setAppPackage(config.getAppPackage())
                .setAppActivity(config.getAppActivity())
                .setApp(Paths.get(config.getAppPath()).toAbsolutePath().toString())
                .setAutoGrantPermissions(true)
                .setNoReset(false);

        driver = new AndroidDriver(new URL(config.getAppiumServerUrl()), options);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(config.getImplicitWait()));
        wait = new WebDriverWait(driver, Duration.ofSeconds(config.getExplicitWait()));
        log.info("Appium session started. Session ID: {}", driver.getSessionId());
    }

    @AfterMethod(alwaysRun = true)
    public void mobileTearDown() {
        if (driver != null) {
            driver.quit();
            log.info("Appium session terminated.");
        }
    }
}
