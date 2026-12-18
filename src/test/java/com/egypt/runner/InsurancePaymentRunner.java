package com.egypt.runner;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;

/**
 * Dedicated runner for the Insurance Payment module (TC036_InsurancePayment.feature).
 * Runs one scenario at a time. Scenarios tagged @Guarded (real payment posting) are excluded.
 *
 * Eclipse         : right-click -> Run As -> TestNG Test
 * Antigravity IDE : Terminal -> Run Task -> "Run Insurance Payment tests"
 * Terminal        : mvn clean test "-Dtest=InsurancePaymentRunner"
 * Demo pace       : add "-Daction.delay.ms=1000"
 */
@CucumberOptions(
    features = "src/test/resources/Feature/TC036_InsurancePayment.feature",
    glue = {"com.egypt.step", "com.egypt.hooks"},
    tags = "@InsurancePayment and not @Guarded",
    plugin = {
        "pretty",
        "html:target/cucumber-reports/insurance-payment.html",
        "io.qameta.allure.cucumber7jvm.AllureCucumber7Jvm"
    },
    monochrome = true
)
public class InsurancePaymentRunner extends AbstractTestNGCucumberTests {
}
