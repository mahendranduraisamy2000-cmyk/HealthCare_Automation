package com.egypt.runner;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;

@CucumberOptions(
    features = "src/test/resources/Feature",
    glue = {"com.egypt.step", "com.egypt.hooks"},

    tags = "@TC02",

    plugin = {
        "pretty",
        "html:target/cucumber-reports/cucumber-pretty.html",
        "io.qameta.allure.cucumber7jvm.AllureCucumber7Jvm"
    },

    monochrome = true
)

public class TestRunnerClass extends AbstractTestNGCucumberTests {
}
