package com.qa.webshop.utils;

import com.qa.webshop.config.ConfigLoader;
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
 * Utility for capturing browser screenshots.
 *
 * Screenshots are saved to the configured path with a timestamped filename.
 * Automatically creates parent directories if they don't exist.
 *
 * Used by:
 * - ExtentReportListener (on test failure)
 * - BasePage (on-demand capture)
 */
public class ScreenshotUtil {

    private static final Logger log = LogManager.getLogger(ScreenshotUtil.class);
    private static final DateTimeFormatter TIMESTAMP_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss-SSS");

    private ScreenshotUtil() {}

    /**
     * Captures a screenshot and saves it to the configured screenshots directory.
     *
     * @param driver  The current WebDriver instance
     * @param name    Logical name for the screenshot (e.g., test method name)
     * @return        Absolute path of saved screenshot, or null if capture failed
     */
    public static String capture(WebDriver driver, String name) {
        if (driver == null) {
            log.warn("Screenshot skipped — WebDriver is null.");
            return null;
        }

        try {
            String screenshotDir = ConfigLoader.getInstance().getConfig()
                .getReporting().getScreenshotsPath();

            // Ensure directory exists
            Path dir = Paths.get(screenshotDir);
            Files.createDirectories(dir);

            String timestamp = LocalDateTime.now().format(TIMESTAMP_FORMAT);
            String sanitizedName = sanitizeFileName(name);
            String fileName = String.format("%s_%s.png", sanitizedName, timestamp);
            Path screenshotPath = dir.resolve(fileName);

            // Capture and save
            File srcFile = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            Files.copy(srcFile.toPath(), screenshotPath);

            log.info("Screenshot saved: {}", screenshotPath.toAbsolutePath());
            return screenshotPath.toAbsolutePath().toString();

        } catch (IOException e) {
            log.error("Failed to save screenshot for '{}': {}", name, e.getMessage(), e);
            return null;
        } catch (Exception e) {
            log.error("Unexpected error capturing screenshot for '{}': {}", name, e.getMessage(), e);
            return null;
        }
    }

    /**
     * Captures screenshot and returns it as a Base64-encoded string.
     * Used by ExtentReports for inline embedding in the HTML report.
     *
     * @param driver  The current WebDriver instance
     * @return        Base64 screenshot string, or null if capture failed
     */
    public static String captureAsBase64(WebDriver driver) {
        if (driver == null) return null;
        try {
            return ((TakesScreenshot) driver).getScreenshotAs(OutputType.BASE64);
        } catch (Exception e) {
            log.error("Failed to capture base64 screenshot: {}", e.getMessage());
            return null;
        }
    }

    /**
     * Sanitizes a string for use as a filename by replacing non-alphanumeric chars.
     */
    private static String sanitizeFileName(String name) {
        return name == null ? "screenshot" : name.replaceAll("[^a-zA-Z0-9_\\-]", "_");
    }
}
