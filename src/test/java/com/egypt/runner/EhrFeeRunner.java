package com.egypt.runner;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;

/**
 * Dedicated runner for the EHR Fee module only (TC019_EhrFee.feature).
 *
 * How to run manually:
 * - Eclipse : Right-click this file -> Run As -> TestNG Test
 * - Antigravity IDE : Open this file -> click the Run (play) icon next to the
 * class name
 * - Terminal : mvn clean test "-Dtest=EhrFeeRunner"
 *
 * Run one test case only (terminal): mvn clean test "-Dtest=EhrFeeRunner"
 * "-Dcucumber.filter.tags=@EHR-TC-051"
 *
 * The shared TestRunnerClass is left untouched.
 */
@CucumberOptions(features = "src/test/resources/Feature/TC017_EhrFee.feature", glue = { "com.egypt.step",
        "com.egypt.hooks" }, tags = "@EhrFee", plugin = {
                "pretty",
                "html:target/cucumber-reports/ehr-fee.html",
                "io.qameta.allure.cucumber7jvm.AllureCucumber7Jvm"
        }, monochrome = true)
public class EhrFeeRunner extends AbstractTestNGCucumberTests {
}
