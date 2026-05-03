package com.automation.hooks;

import com.automation.utils.ExtentReportManager;
import com.automation.utils.TokenManager;
import com.aventstack.extentreports.ExtentTest;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class CucumberHooks {

    private static final Logger logger = LogManager.getLogger(CucumberHooks.class);
    private static boolean extentInitialized = false;

    /**
     * Runs before each scenario.
     * Creates an ExtentReport test entry for the scenario.
     */
    @Before(order = 0)
    public void initExtent(Scenario scenario) {
        if (!extentInitialized) {
            ExtentReportManager.initReports();
            extentInitialized = true;
        }

        String scenarioName = scenario.getName();
        logger.info("===========================================");
        logger.info("SCENARIO STARTED: {}", scenarioName);
        logger.info("===========================================");

        ExtentTest test = ExtentReportManager.createTest(scenarioName);

        // Add tags as categories
        for (String tag : scenario.getSourceTagNames()) {
            test.assignCategory(tag);
        }
    }

    /**
     * Runs before each scenario.
     * Clears tokens from previous scenario.
     */
    @Before(order = 1)
    public void setUp() {
        TokenManager.getInstance().clearAllTokens();
        logger.info("Test setup completed");
    }

    /**
     * Runs after each scenario.
     * Logs PASS / FAIL / SKIP to ExtentReport based on scenario result.
     */
    @After(order = 0)
    public void tearDown(Scenario scenario) {
        String scenarioName = scenario.getName();
        ExtentTest test = ExtentReportManager.getTest();

        if (test != null) {
            if (scenario.isFailed()) {
                logger.error("✗ SCENARIO FAILED: {}", scenarioName);
                test.fail("Scenario FAILED: " + scenarioName);
            } else {
                logger.info("✓ SCENARIO PASSED: {}", scenarioName);
                test.pass("Scenario PASSED: " + scenarioName);
            }
        }

        TokenManager.getInstance().clearAllTokens();
        ExtentReportManager.removeTest();

        logger.info("===========================================");
        logger.info("SCENARIO FINISHED: {}", scenarioName);
        logger.info("===========================================");
    }

    /**
     * Flushes ExtentReport after all scenarios are done.
     * Called via a shutdown hook to ensure report is always generated.
     */
    static {
        Runtime.getRuntime().addShutdownHook(new Thread() {
            @Override
            public void run() {
                ExtentReportManager.flushReports();
            }
        });
    }

    @Before("@authenticated")
    public void setUpAuthenticatedScenario() {
        logger.info("Setting up authenticated test scenario");
    }

    @Before("@data_driven")
    public void setUpDataDrivenScenario() {
        logger.info("Setting up data-driven test scenario");
    }
}
