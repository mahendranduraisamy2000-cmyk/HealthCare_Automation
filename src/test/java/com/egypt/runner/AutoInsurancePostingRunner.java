package com.egypt.runner;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;

/**
 * Dedicated runner for Auto Insurance Posting (TC037_AutoInsurancePosting.feature).
 * Runs in visible (non-headless) Chrome and excludes @Guarded live-posting scenarios by default.
 *
 * Terminal: mvn clean test "-Dtest=AutoInsurancePostingRunner"
 * Demo pace: mvn clean test "-Dtest=AutoInsurancePostingRunner" "-Daction.delay.ms=1000"
 */
@CucumberOptions(
    features = "src/test/resources/Feature/TC037_AutoInsurancePosting.feature",
    glue = {"com.egypt.step", "com.egypt.hooks"},
    tags = "@AutoInsurancePosting and not @Guarded",
    plugin = {
        "pretty",
        "html:target/cucumber-reports/auto-insurance-posting.html",
        "io.qameta.allure.cucumber7jvm.AllureCucumber7Jvm"
    },
    monochrome = true
)
public class AutoInsurancePostingRunner extends AbstractTestNGCucumberTests {
    static {
        if (System.getProperty("headless") == null) {
            System.setProperty("headless", "false");
        }
    }
}
