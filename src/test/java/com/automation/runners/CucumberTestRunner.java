package com.automation.runners;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;
import org.testng.annotations.DataProvider;

@CucumberOptions(
        // Feature files location
        features = "src/test/resources/features",

        // Step definitions and hooks location
        glue = {"com.automation.stepdefinitions", "com.automation.hooks"},

        // Output formats
        plugin = {
                "io.qameta.allure.cucumber7jvm.AllureCucumber7Jvm",
                "pretty",
                // HTML report
                "html:target/cucumber-reports/cucumber.html",
                // JSON report
                "json:target/cucumber-reports/cucumber.json",
                // JUnit XML report
                "junit:target/cucumber-reports/cucumber.xml"
        },

        // Test execution options
        monochrome = true,
        dryRun = false,

        // Tags filter (run scenarios with specific tags)
        tags = "not @ignore and not @skip"
)
public class CucumberTestRunner extends AbstractTestNGCucumberTests {

    /**
     * Enables parallel execution of scenarios.
     * Returns scenarios as data provider for TestNG parallel execution.
     *
     * @return Scenario data provider
     */
    @DataProvider(parallel = true)
    @Override
    public Object[][] scenarios() {

        return super.scenarios();
    }
}
