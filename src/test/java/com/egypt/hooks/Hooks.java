package com.egypt.hooks;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import com.egypt.utills.BaseClass;
import com.egypt.utills.ConfigReader;

import io.cucumber.java.After;
import io.cucumber.java.AfterStep;
import io.cucumber.java.BeforeAll;
import io.cucumber.java.Scenario;

public class Hooks extends BaseClass {

	private static final Path ALLURE_RESULTS = Paths.get("target", "allure-results");

	// Runs once before all scenarios - adds Environment and Categories to the Allure report
	@BeforeAll
	public static void setUpReport() throws IOException {
		Files.createDirectories(ALLURE_RESULTS);

		Files.writeString(ALLURE_RESULTS.resolve("environment.properties"),
				"Application=" + ConfigReader.get("app.name") + "\n"
				+ "Environment=" + ConfigReader.get("app.environment") + "\n"
				+ "URL=" + ConfigReader.get("app.url") + "\n"
				+ "Browser=" + ConfigReader.get("browser") + "\n"
				+ "OS=" + System.getProperty("os.name") + "\n"
				+ "Java=" + System.getProperty("java.version") + "\n");

		Files.writeString(ALLURE_RESULTS.resolve("categories.json"),
				"[\n"
				+ "  {\"name\": \"Element not found / Timeout\", \"matchedStatuses\": [\"broken\", \"failed\"], \"messageRegex\": \".*(TimeoutException|NoSuchElementException).*\"},\n"
				+ "  {\"name\": \"Assertion failures\", \"matchedStatuses\": [\"failed\"], \"messageRegex\": \".*(expected|AssertionError).*\"},\n"
				+ "  {\"name\": \"Other errors\", \"matchedStatuses\": [\"broken\"]}\n"
				+ "]\n");
	}

	// Screenshot only when a step fails - attached to the failed step in the report
	@AfterStep
	public void screenshotOnFailure(Scenario scenario) {
		WebDriver currentDriver = getDriver();
		if (scenario.isFailed() && currentDriver != null) {
			try {
				byte[] screenshot = ((TakesScreenshot) currentDriver).getScreenshotAs(OutputType.BYTES);
				scenario.attach(screenshot, "image/png", "Failure Screenshot");
			} catch (Exception e) {
				System.out.println("Unable to capture screenshot: " + e.getMessage());
			}
		}
	}

	@After
	public void closeBrowser() {
		quitDriver();
	}
}
