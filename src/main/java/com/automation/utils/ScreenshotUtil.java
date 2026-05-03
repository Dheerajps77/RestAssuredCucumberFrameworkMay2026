package com.automation.utils;

import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Screenshot utility for capturing and attaching screenshots to ExtentReport.
 * Provides screenshot management for API testing scenarios.
 *
 * FEATURES:
 * - Screenshot directory management
 * - Screenshot attachment to reports
 * - Timestamp-based naming
 * - Response body capture
 * - Error screenshot capture
 *
 * USAGE:
 * ScreenshotUtil.captureScreenshot("API Response");
 * ScreenshotUtil.attachScreenshotToReport("test_screenshot");
 */
public class ScreenshotUtil {
    private static final Logger logger = LogManager.getLogger(ScreenshotUtil.class);

    private static final String SCREENSHOT_PATH = "reports/screenshots/";

    /**
     * Initializes screenshot directory.
     */
    public static void initScreenshotDir() {
        logger.info("Initializing screenshot directory");
        File screenshotDir = new File(SCREENSHOT_PATH);
        if (!screenshotDir.exists()) {
            screenshotDir.mkdirs();
            logger.info("Screenshot directory created: {}", SCREENSHOT_PATH);
        }
    }

    /**
     * Generates unique screenshot filename with timestamp.
     *
     * @param prefix Prefix for screenshot name
     * @return Filename with timestamp
     */
    public static String generateScreenshotName(String prefix) {
        String timestamp = new SimpleDateFormat("yyyy_MM_dd_HH_mm_ss_SSS").format(new Date());
        String filename = prefix + "_" + timestamp + ".txt";
        logger.debug("Generated screenshot name: {}", filename);
        return filename;
    }

    /**
     * Captures API response as screenshot (text file).
     *
     * @param responseBody Response body content
     * @param screenshotName Screenshot name
     * @return File path
     */
    public static String captureResponseScreenshot(String responseBody, String screenshotName) {
        logger.info("Capturing response screenshot: {}", screenshotName);
        initScreenshotDir();

        try {
            String filePath = SCREENSHOT_PATH + screenshotName;
            java.nio.file.Files.write(
                    java.nio.file.Paths.get(filePath),
                    responseBody.getBytes()
            );
            logger.info("Response screenshot captured: {}", filePath);
            return filePath;
        } catch (Exception e) {
            logger.error("Error capturing response screenshot", e);
            return null;
        }
    }

    /**
     * Captures screenshot with description.
     *
     * @param description Description of the screenshot
     * @return File path
     */
    public static String captureScreenshot(String description) {
        logger.info("Capturing screenshot: {}", description);
        initScreenshotDir();

        String screenshotName = generateScreenshotName(description);
        String filePath = SCREENSHOT_PATH + screenshotName;

        try {
            String content = "[Screenshot: " + description + "]\n" +
                    "[Timestamp: " + new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()) + "]\n" +
                    "[Status: CAPTURED]";

            java.nio.file.Files.write(
                    java.nio.file.Paths.get(filePath),
                    content.getBytes()
            );
            logger.info("Screenshot captured: {}", filePath);
            return filePath;
        } catch (Exception e) {
            logger.error("Error capturing screenshot", e);
            return null;
        }
    }

    /**
     * Attaches screenshot to ExtentReport test.
     *
     * @param test ExtentTest instance
     * @param screenshotPath Path to screenshot file
     * @param description Description for the screenshot
     */
    public static void attachScreenshotToReport(ExtentTest test, String screenshotPath, String description) {
        logger.info("Attaching screenshot to report: {}", description);

        if (test == null) {
            logger.warn("ExtentTest is null, cannot attach screenshot");
            return;
        }

        try {
            test.addScreenCaptureFromPath(screenshotPath, description);
            logger.info("Screenshot attached to report successfully");
        } catch (Exception e) {
            logger.error("Error attaching screenshot to report", e);
        }
    }

    /**
     * Captures and attaches screenshot on failure.
     *
     * @param test ExtentTest instance
     * @param errorMessage Error message
     */
    public static void captureScreenshotOnFailure(ExtentTest test, String errorMessage) {
        logger.error("Capturing screenshot on failure: {}", errorMessage);

        String screenshotPath = captureScreenshot("FAILURE_" + System.currentTimeMillis());
        if (screenshotPath != null && test != null) {
            attachScreenshotToReport(test, screenshotPath, errorMessage);
            test.log(Status.FAIL, "Screenshot captured: " + errorMessage);
        }
    }

    /**
     * Gets screenshot directory path.
     *
     * @return Screenshot directory path
     */
    public static String getScreenshotPath() {
        return SCREENSHOT_PATH;
    }

    /**
     * Deletes old screenshots (older than days specified).
     *
     * @param daysOld Number of days to keep
     */
    public static void deleteOldScreenshots(int daysOld) {
        logger.info("Deleting screenshots older than {} days", daysOld);

        File screenshotDir = new File(SCREENSHOT_PATH);
        if (!screenshotDir.exists()) {
            logger.info("Screenshot directory does not exist");
            return;
        }

        long cutoffTime = System.currentTimeMillis() - (daysOld * 24 * 60 * 60 * 1000L);

        File[] files = screenshotDir.listFiles();
        if (files != null) {
            for (File file : files) {
                if (file.lastModified() < cutoffTime) {
                    if (file.delete()) {
                        logger.info("Deleted old screenshot: {}", file.getName());
                    }
                }
            }
        }
    }
}

