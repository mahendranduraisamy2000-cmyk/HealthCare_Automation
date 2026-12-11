package com.egypt.runner;

import org.testng.annotations.DataProvider;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;

/**
 * Rerun TestRunner for automatically re-executing only the failed scenarios
 * captured by TestRunnerClass in target/failed_scenarios.txt (CI/CD retry stage).
 * Supports parallel execution via TestNG DataProvider.
 */
@CucumberOptions(
		features = "@target/failed_scenarios.txt",
		glue = { "com.egypt.step", "com.egypt.hooks" },
		plugin = {
				"pretty",
				"summary",
				"html:target/cucumber-reports/rerun-failed-report.html",
				"json:target/cucumber-reports/rerun-failed-report.json",
				"io.qameta.allure.cucumber7jvm.AllureCucumber7Jvm"
		},
		monochrome = true
)
public class FailedTestRunner extends AbstractTestNGCucumberTests {

	@Override
	@DataProvider(parallel = true)
	public Object[][] scenarios() {
		return super.scenarios();
	}
}
