package com.egypt.step;

import org.testng.Assert;

import com.egypt.page.OfficeLocationPage;
import com.egypt.page.OfficeStaffPage;
import com.egypt.page.PhysicianPage;
import com.egypt.utills.BaseClass;

import io.cucumber.java.en.*;

/**
 * Steps shared by more than one module (same Gherkin text in Office Location, Physician, and Office Staff).
 * Cucumber allows a step text only once, so the step checks the current page URL and
 * delegates to the right page object.
 */
public class Common_StepDefination extends BaseClass {

	private boolean onPhysicianPage() {
		return getApplnUrl().contains("/physician/");
	}

	private boolean onOfficeStaffPage() {
		return getApplnUrl().toLowerCase().contains("staff");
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

	@When("User selects the newly created Office Location")
	public void user_selects_the_newly_created_office_location() {
		if (onOfficeStaffPage()) {
			TC008_OfficeStaff_StepDefination.selectNewlyCreatedLocationForOfficeStaff();
		} else {
			String locationName = TC007_Physician_StepDefination.CREATED_LOCATION.get("facilityName");
			Assert.assertNotNull(locationName, "No newly created Office Location available to select");
			PhysicianPage physicianPage = new PhysicianPage(driver);
			physicianPage.selectDropdownByText("locId1", locationName);
			waitForSeconds();
			String selected = physicianPage.getSelectedDropdownText("locId1");
			Assert.assertTrue(selected.contains(locationName),
					"Selected Location 1 expected '" + locationName + "' but was '" + selected + "'");
		}
	}

	@Then("Success confirmation should be displayed")
	public void success_confirmation_should_be_displayed() {
		if (onOfficeStaffPage()) {
			OfficeStaffPage page = new OfficeStaffPage(driver);
			String toast = OfficeStaffPage.getLatestToast();
			boolean ok = page.isSuccessMessageDisplayed() || !toast.isEmpty();
			Assert.assertTrue(ok, "Office Staff success confirmation was not displayed. Toast: '" + toast + "'");
		} else {
			String toast = PhysicianPage.getLatestToast();
			Assert.assertFalse(toast.isEmpty(), "Physician success confirmation toast was not displayed");
		}
	}
}
