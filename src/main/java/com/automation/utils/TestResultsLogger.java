package com.automation.utils;

import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * TestResultsLogger utility for centralized test result logging.
 * Integrates with both Log4j2 and ExtentReport for comprehensive logging.
 *
 * PURPOSE:
 * - Log test results to both log file and ExtentReport
 * - Centralize PASS/FAIL/SKIP/INFO logging
 * - Automatic synchronization with ExtentReport
 * - Consistent logging format
 *
 * FEATURES:
 * - Dual logging (file + report)
 * - Test status tracking
 * - Automatic timestamps
 * - Exception handling
 * - Detailed stack traces
 *
 * USAGE:
 * TestResultsLogger.pass(test, "Test step passed");
 * TestResultsLogger.fail(test, "Test step failed", exception);
 * TestResultsLogger.skip(test, "Test skipped");
 * TestResultsLogger.info(test, "Test info message");
 */
public class TestResultsLogger {
    private static final Logger resultsLogger = LogManager.getLogger("com.automation.tests.results");
    private static final Logger logger = LogManager.getLogger(TestResultsLogger.class);

    /**
     * Logs PASS result to both log file and ExtentReport.
     *
     * @param test ExtentTest instance
     * @param message Pass message
     */
    public static void pass(ExtentTest test, String message) {
        logger.info("✓ PASS: {}", message);
        resultsLogger.info("[PASS] {}", message);

        if (test != null) {
            test.log(Status.PASS, message);
        }
    }

    /**
     * Logs FAIL result to both log file and ExtentReport.
     *
     * @param test ExtentTest instance
     * @param message Fail message
     */
    public static void fail(ExtentTest test, String message) {
        logger.error("✗ FAIL: {}", message);
        resultsLogger.error("[FAIL] {}", message);

        if (test != null) {
            test.log(Status.FAIL, message);
        }
    }

    /**
     * Logs FAIL result with exception to both log file and ExtentReport.
     *
     * @param test ExtentTest instance
     * @param message Fail message
     * @param exception Exception object
     */
    public static void fail(ExtentTest test, String message, Throwable exception) {
        String exceptionMsg = exception != null ? exception.getMessage() : "Unknown error";
        logger.error("✗ FAIL: {} - Exception: {}", message, exceptionMsg, exception);
        resultsLogger.error("[FAIL] {} - Exception: {}", message, exceptionMsg);

        if (test != null) {
            test.log(Status.FAIL, message);
            test.log(Status.FAIL, "Exception: " + exceptionMsg);
            if (exception != null) {
                test.log(Status.FAIL, exception);
            }
        }
    }

    /**
     * Logs SKIP result to both log file and ExtentReport.
     *
     * @param test ExtentTest instance
     * @param message Skip message
     */
    public static void skip(ExtentTest test, String message) {
        logger.warn("⊗ SKIP: {}", message);
        resultsLogger.warn("[SKIP] {}", message);

        if (test != null) {
            test.log(Status.SKIP, message);
        }
    }

    /**
     * Logs INFO message to both log file and ExtentReport.
     *
     * @param test ExtentTest instance
     * @param message Info message
     */
    public static void info(ExtentTest test, String message) {
        logger.info("ℹ INFO: {}", message);
        resultsLogger.info("[INFO] {}", message);

        if (test != null) {
            test.log(Status.INFO, message);
        }
    }

    /**
     * Logs WARNING message to both log file and ExtentReport.
     *
     * @param test ExtentTest instance
     * @param message Warning message
     */
    public static void warning(ExtentTest test, String message) {
        logger.warn("⚠ WARNING: {}", message);
        resultsLogger.warn("[WARNING] {}", message);

        if (test != null) {
            test.log(Status.WARNING, message);
        }
    }

    /**
     * Logs test start to log file.
     *
     * @param testName Test name
     */
    public static void testStart(String testName) {
        String separator = "=".repeat(80);
        resultsLogger.info("{}", separator);
        resultsLogger.info("TEST START: {}", testName);
        resultsLogger.info("Timestamp: {}", System.currentTimeMillis());
        resultsLogger.info("{}", separator);
    }

    /**
     * Logs test end with status to log file.
     *
     * @param testName Test name
     * @param status Test status (PASS/FAIL/SKIP)
     */
    public static void testEnd(String testName, String status) {
        String separator = "=".repeat(80);
        resultsLogger.info("{}", separator);
        resultsLogger.info("TEST END: {} - Status: {}", testName, status);
        resultsLogger.info("Timestamp: {}", System.currentTimeMillis());
        resultsLogger.info("{}", separator);
    }

    /**
     * Logs API call details to log file.
     *
     * @param method HTTP method
     * @param endpoint API endpoint
     * @param statusCode Response status code
     * @param responseTime Response time in ms
     */
    public static void logAPICall(String method, String endpoint, int statusCode, long responseTime) {
        logger.info("API CALL: {} {} - Status: {} - Time: {}ms", method, endpoint, statusCode, responseTime);
        resultsLogger.info("[API] {} {} - Status: {} - Time: {}ms", method, endpoint, statusCode, responseTime);
    }

    /**
     * Logs assertion result to log file and report.
     *
     * @param test ExtentTest instance
     * @param actual Actual value
     * @param expected Expected value
     * @param passed Assertion result
     */
    public static void assertion(ExtentTest test, Object actual, Object expected, boolean passed) {
        String message = String.format("Assertion - Expected: %s, Actual: %s", expected, actual);

        if (passed) {
            pass(test, message + " [PASSED]");
        } else {
            fail(test, message + " [FAILED]");
        }
    }

    /**
     * Logs step execution result.
     *
     * @param test ExtentTest instance
     * @param stepName Step name
     * @param result Result (PASS/FAIL/SKIP)
     * @param details Additional details
     */
    public static void logStep(ExtentTest test, String stepName, String result, String details) {
        String message = stepName + " - " + result;
        if (details != null && !details.isEmpty()) {
            message += " (" + details + ")";
        }

        switch (result.toUpperCase()) {
            case "PASS":
                pass(test, message);
                break;
            case "FAIL":
                fail(test, message);
                break;
            case "SKIP":
                skip(test, message);
                break;
            default:
                info(test, message);
        }
    }

    /**
     * Logs test execution metrics.
     *
     * @param testName Test name
     * @param executionTime Execution time in ms
     * @param status Test status
     */
    public static void logMetrics(String testName, long executionTime, String status) {
        String message = String.format("Test: %s - Status: %s - Execution Time: %dms",
                testName, status, executionTime);
        resultsLogger.info("[METRICS] {}", message);
    }

    /**
     * Gets the test results logger.
     *
     * @return Logger instance
     */
    public static Logger getResultsLogger() {
        return resultsLogger;
    }
}