package com.egypt.step;

import org.testng.Assert;

import com.egypt.page.OfficeLocationPage;
import com.egypt.page.PhysicianPage;
import com.egypt.utills.BaseClass;

import io.cucumber.java.en.*;

/**
 * Steps shared by more than one module (same Gherkin text in Office Location and Physician).
 * Cucumber allows a step text only once, so the step checks the current page URL and
 * delegates to the right page object.
 */
public class Common_StepDefination extends BaseClass {

	private boolean onPhysicianPage() {
		return getApplnUrl().contains("/physician/");
	}

	@When("User navigates to Practice Details")
	public void user_navigates_to_practice_details() {
		// Sidebar menu is the same for every module
		new OfficeLocationPage(driver).clickPracticeDetails();
	}

	@When("User leaves all mandatory fields empty")
	public void user_leaves_all_mandatory_fields_empty() {
		if (onPhysicianPage()) {
			new PhysicianPage(driver).clearMandatoryFields();
		} else {
			new OfficeLocationPage(driver).clearMandatoryFields();
		}
	}

	@When("User selects Governorate {string}")
	public void user_selects_governorate(String governorate) {
		if (onPhysicianPage()) {
			new PhysicianPage(driver).selectDropdownByText("stateCode", governorate);
		} else {
			new OfficeLocationPage(driver).selectSearchGovernorate(governorate);
		}
	}

	@Then("Mandatory field validation messages should be displayed")
	public void mandatory_field_validation_messages_should_be_displayed() {
		if (onPhysicianPage()) {
			String missing = new PhysicianPage(driver).getMissingMandatoryMessages();
			Assert.assertTrue(missing.isEmpty(), "Physician mandatory validation messages missing/wrong:" + missing);
		} else {
			Assert.assertTrue(new OfficeLocationPage(driver).isValidationDisplayed(),
					"Mandatory validation messages not displayed");
		}
	}
}
