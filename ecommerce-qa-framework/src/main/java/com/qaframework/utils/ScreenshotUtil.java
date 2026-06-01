package com.qaframework.utils;

import com.qaframework.config.ConfigReader;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * ScreenshotUtil — captures and saves screenshots on test failure.
 * Returns byte[] for Allure attachment; also saves PNG to disk.
 */
public class ScreenshotUtil {

    private static final Logger log = LogManager.getLogger(ScreenshotUtil.class);
    private static final ConfigReader config = ConfigReader.getInstance();
    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss");

    private ScreenshotUtil() { /* utility class */ }

    /**
     * Captures screenshot, saves to disk, returns bytes for Allure.
     *
     * @param driver   active WebDriver
     * @param testName name of the failing test
     * @return screenshot bytes
     */
    public static byte[] captureScreenshot(WebDriver driver, String testName) {
        try {
            byte[] screenshotBytes = ((TakesScreenshot) driver)
                    .getScreenshotAs(OutputType.BYTES);

            String timestamp = LocalDateTime.now().format(FORMATTER);
            String fileName = testName + "_" + timestamp + ".png";
            String dirPath = config.getScreenshotsDir();

            Path dir = Paths.get(dirPath);
            if (!Files.exists(dir)) {
                Files.createDirectories(dir);
            }

            Path filePath = dir.resolve(fileName);
            Files.write(filePath, screenshotBytes);
            log.info("Screenshot saved: {}", filePath.toAbsolutePath());

            return screenshotBytes;
        } catch (IOException e) {
            log.error("Failed to save screenshot: {}", e.getMessage());
            return new byte[0];
        }
    }

    /**
     * Captures and saves screenshot, returns the file path.
     */
    public static String captureAndGetPath(WebDriver driver, String testName) {
        try {
            File srcFile = ((TakesScreenshot) driver)
                    .getScreenshotAs(OutputType.FILE);

            String timestamp = LocalDateTime.now().format(FORMATTER);
            String fileName = testName + "_" + timestamp + ".png";
            String dirPath = config.getScreenshotsDir();

            Path dir = Paths.get(dirPath);
            if (!Files.exists(dir)) {
                Files.createDirectories(dir);
            }

            Path destPath = dir.resolve(fileName);
            Files.copy(srcFile.toPath(), destPath);
            return destPath.toAbsolutePath().toString();
        } catch (IOException e) {
            log.error("Failed to capture screenshot: {}", e.getMessage());
            return null;
        }
    }
}
