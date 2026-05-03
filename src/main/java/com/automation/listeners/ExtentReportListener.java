package com.automation.listeners;

import com.automation.config.ConfigurationConstants;
import com.automation.utils.ExtentReportManager;
import com.aventstack.extentreports.ExtentTest;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;
import org.testng.ISuiteListener;
import org.testng.ISuite;

/**
 * TestNG Listener that automatically integrates with ExtentReport.
 * Captures PASS / FAIL / SKIP results and logs them to ExtentReport + log file.
 *
 * HOW IT WORKS:
 * - onStart(ISuite)     → Initializes ExtentReport once per suite
 * - onTestStart          → Creates a new test entry in ExtentReport
 * - onTestSuccess        → Marks test as PASS
 * - onTestFailure        → Marks test as FAIL with exception
 * - onTestSkipped        → Marks test as SKIP with reason
 * - onFinish(ISuite)     → Flushes (generates) the HTML report
 *
 * REGISTRATION:
 * Add to testng.xml:
 *   <listeners>
 *       <listener class-name="com.automation.listeners.ExtentReportListener"/>
 *   </listeners>
 */
public class ExtentReportListener implements ITestListener, ISuiteListener {

    private static final Logger logger = LogManager.getLogger(ExtentReportListener.class);

    // ==================== SUITE LEVEL ====================

    @Override
    public void onStart(ISuite suite) {
        logger.info("========== SUITE STARTED: {} ==========", suite.getName());
        ExtentReportManager.initReports();
    }

    @Override
    public void onFinish(ISuite suite) {
        logger.info("========== SUITE FINISHED: {} ==========", suite.getName());
        ExtentReportManager.flushReports();
    }

    // ==================== TEST LEVEL ====================

    @Override
    public void onTestStart(ITestResult result) {
        String testName = result.getMethod().getMethodName();
        String description = result.getMethod().getDescription();
        if (description == null || description.isEmpty()) {
            description = testName;
        }

        logger.info("▶ TEST STARTED: {}", testName);

        ExtentTest test = ExtentReportManager.createTest(testName, description);

        // Add categories based on test class
        String className = result.getTestClass().getRealClass().getSimpleName();
        test.assignCategory(className);

        // Add groups as categories
        String[] groups = result.getMethod().getGroups();
        if (groups.length > 0) {
            test.assignCategory(groups);
        }
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        String testName = result.getMethod().getMethodName();
        long duration = result.getEndMillis() - result.getStartMillis();

        logger.info("✓ TEST PASSED: {} ({}ms)", testName, duration);

        ExtentTest test = ExtentReportManager.getTest();
        if (test != null) {
            test.pass("Test PASSED in " + duration + "ms");
        }
    }

    @Override
    public void onTestFailure(ITestResult result) {
        String testName = result.getMethod().getMethodName();
        Throwable throwable = result.getThrowable();
        long duration = result.getEndMillis() - result.getStartMillis();

        logger.error("✗ TEST FAILED: {} ({}ms)", testName, duration);
        if (throwable != null) {
            logger.error("Failure reason: {}", throwable.getMessage(), throwable);
        }

        ExtentTest test = ExtentReportManager.getTest();
        if (test != null) {
            test.fail("Test FAILED in " + duration + "ms");
            if (throwable != null) {
                test.fail(throwable);
            }
        }
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        String testName = result.getMethod().getMethodName();
        Throwable throwable = result.getThrowable();

        logger.warn("⊘ TEST SKIPPED: {}", testName);

        ExtentTest test = ExtentReportManager.createTest(testName, "SKIPPED");
        if (test != null) {
            if (throwable != null) {
                test.skip("Test SKIPPED: " + throwable.getMessage());
            } else {
                test.skip("Test SKIPPED");
            }
        }
    }

    @Override
    public void onTestFailedButWithinSuccessPercentage(ITestResult result) {
        // Not commonly used
    }

    @Override
    public void onStart(ITestContext context) {
        logger.info("--- Test Context Started: {} ---", context.getName());
    }

    @Override
    public void onFinish(ITestContext context) {
        int passed = context.getPassedTests().size();
        int failed = context.getFailedTests().size();
        int skipped = context.getSkippedTests().size();

        logger.info("--- Test Context Finished: {} ---", context.getName());
        logger.info("Results: PASSED={}, FAILED={}, SKIPPED={}", passed, failed, skipped);
    }
}