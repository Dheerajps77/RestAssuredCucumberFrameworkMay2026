package com.automation.utils;

import com.automation.config.ConfigurationConstants;
import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * ExtentReport utility for generating beautiful HTML test reports.
 * Thread-safe with ThreadLocal for parallel execution support.
 *
 * LIFECYCLE:
 *   initReports()   → call once at suite start (via ExtentReportListener)
 *   createTest()    → call at each test start
 *   getTest()       → use in test body to log steps
 *   removeTest()    → call at each test end
 *   flushReports()  → call once at suite end (generates HTML)
 */
public class ExtentReportManager {
    private static final Logger logger = LogManager.getLogger(ExtentReportManager.class);

    private static ExtentReports extent;
    private static final ThreadLocal<ExtentTest> extentTest = new ThreadLocal<>();

    private ExtentReportManager() {
        // Prevent instantiation
    }

    /**
     * Initializes ExtentReports with Spark Reporter.
     * Safe to call multiple times — only initializes once.
     */
    public static synchronized void initReports() {
        if (extent != null) {
            return;
        }
        logger.info("Initializing ExtentReports");

        File reportDir = new File(ConfigurationConstants.EXTENT_REPORT_DIR);
        if (!reportDir.exists()) {
            reportDir.mkdirs();
        }

        String timestamp = new SimpleDateFormat("yyyy_MM_dd_HH_mm_ss").format(new Date());
        String reportFilePath = ConfigurationConstants.EXTENT_REPORT_DIR
                + "/ExtentReport_" + timestamp + ".html";

        ExtentSparkReporter sparkReporter = new ExtentSparkReporter(reportFilePath);
        sparkReporter.config().setReportName(ConfigurationConstants.EXTENT_REPORT_NAME);
        sparkReporter.config().setDocumentTitle(ConfigurationConstants.EXTENT_REPORT_DOCUMENT_TITLE);
        sparkReporter.config().setTheme(Theme.DARK);
        sparkReporter.config().setTimeStampFormat("yyyy-MM-dd HH:mm:ss");

        extent = new ExtentReports();
        extent.attachReporter(sparkReporter);

        extent.setSystemInfo("OS", System.getProperty("os.name"));
        extent.setSystemInfo("Java Version", System.getProperty("java.version"));
        extent.setSystemInfo("User", System.getProperty("user.name"));
        extent.setSystemInfo("Framework", "REST Assured + TestNG + Cucumber");

        logger.info("ExtentReport initialized → {}", reportFilePath);
    }

    /**
     * Creates a new test entry in the report.
     */
    public static ExtentTest createTest(String testName) {
        ExtentTest test = extent.createTest(testName);
        extentTest.set(test);
        return test;
    }

    /**
     * Creates a new test entry with description.
     */
    public static ExtentTest createTest(String testName, String description) {
        ExtentTest test = extent.createTest(testName, description);
        extentTest.set(test);
        return test;
    }

    /**
     * Gets the current thread's ExtentTest instance.
     */
    public static ExtentTest getTest() {
        return extentTest.get();
    }

    /** Logs PASS status. */
    public static void logPass(String message) {
        logger.info("✓ PASS: {}", message);
        ExtentTest test = extentTest.get();
        if (test != null) {
            test.log(Status.PASS, message);
        }
    }

    /** Logs FAIL status. */
    public static void logFail(String message) {
        logger.error("✗ FAIL: {}", message);
        ExtentTest test = extentTest.get();
        if (test != null) {
            test.log(Status.FAIL, message);
        }
    }

    /** Logs FAIL status with exception. */
    public static void logFail(String message, Throwable exception) {
        logger.error("✗ FAIL: {} → {}", message, exception.getMessage(), exception);
        ExtentTest test = extentTest.get();
        if (test != null) {
            test.log(Status.FAIL, message);
            test.log(Status.FAIL, exception);
        }
    }

    /** Logs SKIP status. */
    public static void logSkip(String message) {
        logger.warn("⊘ SKIP: {}", message);
        ExtentTest test = extentTest.get();
        if (test != null) {
            test.log(Status.SKIP, message);
        }
    }

    /** Logs INFO status. */
    public static void logInfo(String message) {
        logger.info("ℹ INFO: {}", message);
        ExtentTest test = extentTest.get();
        if (test != null) {
            test.log(Status.INFO, message);
        }
    }

    /** Logs WARNING status. */
    public static void logWarning(String message) {
        logger.warn("⚠ WARNING: {}", message);
        ExtentTest test = extentTest.get();
        if (test != null) {
            test.log(Status.WARNING, message);
        }
    }

    /** Adds category/tag to the current test. */
    public static void addCategory(String category) {
        ExtentTest test = extentTest.get();
        if (test != null) {
            test.assignCategory(category);
        }
    }

    /** Adds author to the current test. */
    public static void addAuthor(String author) {
        ExtentTest test = extentTest.get();
        if (test != null) {
            test.assignAuthor(author);
        }
    }

    /** Removes the current test from ThreadLocal. */
    public static void removeTest() {
        extentTest.remove();
    }

    /**
     * Flushes and generates the HTML report file.
     * MUST be called at end of suite.
     */
    public static synchronized void flushReports() {
        if (extent != null) {
            extent.flush();
            logger.info("ExtentReport flushed → HTML report generated");
        }
    }

    /** Returns the report directory path. */
    public static String getReportPath() {
        return ConfigurationConstants.EXTENT_REPORT_DIR;
    }
}
