package com.egypt.runner;

import org.testng.annotations.Listeners;

import com.egypt.listener.AllureReportListener;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;

/**
 * Dedicated sequential runner for Respond Case (RespondCase.feature).
 * Runs in visible (non-headless) Chrome by default, excludes all 17 @Guarded
 * data-changing scenarios, and automatically generates &amp; opens an isolated
 * standalone Allure HTML report via {@link AllureReportListener}.
 *
 * Eclipse  : Right-click -&gt; Run As -&gt; TestNG Test
 * Terminal : mvn test "-Dtest=RespondCaseRunner" "-Dheadless=false"
 * Demo pace: mvn test "-Dtest=RespondCaseRunner" "-Dheadless=false" "-Daction.delay.ms=1000"
 */
@Listeners(AllureReportListener.class)
@CucumberOptions(
    features = "src/test/resources/Feature/RespondCase.feature",
    glue = {"com.egypt.step", "com.egypt.hooks"},
    tags = "@RespondCase and not @Guarded",
    plugin = {
        "pretty",
        "html:target/cucumber-reports/respond-case.html",
        "io.qameta.allure.cucumber7jvm.AllureCucumber7Jvm"
    },
    monochrome = true
)
public class RespondCaseRunner extends AbstractTestNGCucumberTests {
    static {
        if (System.getProperty("headless") == null) {
            System.setProperty("headless", "false");
        }
    }
}
