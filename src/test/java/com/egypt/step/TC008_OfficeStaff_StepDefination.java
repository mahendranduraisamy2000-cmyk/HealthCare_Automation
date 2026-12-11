package com.egypt.step;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.testng.Assert;

import com.egypt.page.OfficeStaffPage;
import com.egypt.utills.BaseClass;

import io.cucumber.java.en.*;

/**
 * Step definitions for Office Staff Management (@OfficeStaff).
 * Keeps steps thin by delegating all UI/wait/workflow logic to OfficeStaffPage (which uses BaseClass methods).
 */
public class TC008_OfficeStaff_StepDefination extends BaseClass {

	public static final Map<String, String> SAVED_STAFF = new ConcurrentHashMap<>();
	public static final Map<String, String> CURRENT_STAFF = new ConcurrentHashMap<>();
	public static volatile String newlyCreatedLocationName = "";

	OfficeStaffPage staffPage;
	Map<String, String> originalStaff = new LinkedHashMap<>();
	Map<String, String> fullModifyData = new LinkedHashMap<>();
	Map<String, String> clearResetSnapshot = new LinkedHashMap<>();
	String updatedFirstName = "";
	String updatedLastName = "";

	private OfficeStaffPage page() {
		if (staffPage == null) {
			staffPage = new OfficeStaffPage(driver);
		}
		return staffPage;
	}

	private Map<String, String> currentStaff() {
		if (!CURRENT_STAFF.containsKey("firstName")) {
			Map<String, String> fresh = page().generateFreshStaffData();
			// Preserve any keys already selected earlier in the scenario (e.g. location/provider in @AT002)
			fresh.forEach(CURRENT_STAFF::putIfAbsent);
		}
		return CURRENT_STAFF;
	}

	private void ensureSeedStaff(boolean requireFreshActive) {
		if (!requireFreshActive && !SAVED_STAFF.isEmpty()) {
			return;
		}
		Map<String, String> seed = page().createSeedStaffRecord();
		Assert.assertEquals(page().getErrorCount(), 0,
				"Failed to create seed Office Staff. Errors: " + page().getAllErrorMessages()
						+ " | Toast: '" + page().getLastToast() + "'");
		SAVED_STAFF.clear();
		SAVED_STAFF.putAll(seed);
	}

	/** Called from Common_StepDefination when selecting newly created Office Location in @AT002. */
	public static void selectNewlyCreatedLocationForOfficeStaff() {
		OfficeStaffPage page = new OfficeStaffPage(driver);
		if (newlyCreatedLocationName == null || newlyCreatedLocationName.isEmpty()) {
			newlyCreatedLocationName = page.createPrerequisiteOfficeLocation();
		}
		String selected = page.selectLocation(newlyCreatedLocationName, false);
		Assert.assertTrue(selected.toLowerCase().contains(newlyCreatedLocationName.toLowerCase()),
				"Expected newly created Office Location '" + newlyCreatedLocationName
						+ "' to be selected, but was '" + selected + "'");
		CURRENT_STAFF.put("location", selected);
	}

	// ---------------- Navigation ----------------

	@When("User opens Office Staff")
	public void user_opens_office_staff() {
		CURRENT_STAFF.clear();
		page().openOfficeStaffFromSidebar();
	}

	@When("User opens Create Office Staff page")
	public void user_opens_create_office_staff_page() {
		CURRENT_STAFF.clear();
		page().openCreatePage();
		Assert.assertTrue(page().isCreatePageDisplayed(),
				"Create Office Staff page not displayed. URL: " + getApplnUrl());
	}

	// ---------------- Create / Form Steps ----------------

	@When("User selects Location {string}")
	public void user_selects_location(String locationName) {
		String selected = page().selectLocation(locationName, true);
		Assert.assertFalse(selected.isEmpty(), "Unable to select Location: " + locationName);
		currentStaff().put("location", selected);
	}

	@When("User selects Provider {string}")
	public void user_selects_provider(String providerName) {
		String selected = page().selectProvider(providerName, true);
		Assert.assertFalse(selected.isEmpty(), "Unable to select Provider: " + providerName);
		currentStaff().put("provider", selected);
	}

	@When("User selects an available Provider")
	public void user_selects_an_available_provider() {
		String selected = page().selectProvider("", true);
		Assert.assertFalse(selected.isEmpty(), "No available Provider option could be selected");
		currentStaff().put("provider", selected);
	}

	@When("User enters valid staff details")
	public void user_enters_valid_staff_details() {
		page().fillStaffDetails(currentStaff());
	}

	@When("User enters valid username and password")
	public void user_enters_valid_username_and_password() {
		page().fillCredentials(currentStaff());
	}

	@When("User selects User Type {string}")
	public void user_selects_user_type(String userType) {
		String selected = page().selectUserType(userType);
		Assert.assertFalse(selected.isEmpty(), "Unable to select User Type: " + userType);
		currentStaff().put("userType", selected);
	}

	@When("User clicks Save")
	public void user_clicks_save() {
		page().clickSave();
	}

	@When("User clicks Cancel")
	public void user_clicks_cancel() {
		page().clickCancel();
	}

	// ---------------- Create Verifications ----------------

	@Then("Office Staff should be created successfully")
	public void office_staff_should_be_created_successfully() {
		Assert.assertEquals(page().getErrorCount(), 0,
				"Validation errors after Save: " + page().getAllErrorMessages()
						+ " | Toast: '" + page().getLastToast() + "'");
		String firstName = currentStaff().get("firstName");
		page().searchStaff(firstName, "firstName");
		Assert.assertTrue(page().countMatchingRows(firstName) >= 1,
				"Created Office Staff '" + firstName + "' not found in search. Toast: '" + page().getLastToast() + "'");
		SAVED_STAFF.clear();
		SAVED_STAFF.putAll(currentStaff());
	}

	@Then("Created staff should be associated with the selected Office Location")
	public void created_staff_should_be_associated_with_the_selected_office_location() {
		String expectedLocation = currentStaff().get("location");
		Assert.assertNotNull(expectedLocation, "No selected Office Location recorded");
		Assert.assertTrue(page().isAssociatedWithLocation(expectedLocation),
				"Created Office Staff is not associated with Office Location: " + expectedLocation);
	}

	@Then("Selected User Type {string} should be saved correctly")
	public void selected_user_type_should_be_saved_correctly(String expectedUserType) {
		String actualSelected = currentStaff().getOrDefault("userType", expectedUserType);
		Assert.assertTrue(page().isUserTypeSavedCorrectly(actualSelected),
				"Expected User Type '" + actualSelected + "' (for '" + expectedUserType + "') was not saved");
	}

	// ---------------- Search, Modify, Cancel, Deactivate (@AT003 - @AT005, @AT008) ----------------

	@When("User searches for an existing staff record")
	public void user_searches_for_an_existing_staff_record() {
		ensureSeedStaff(false);
		page().searchStaff(SAVED_STAFF.get("firstName"), "firstName");
		if (page().countMatchingRows(SAVED_STAFF.get("firstName")) < 1) {
			// Self-heal if an earlier scenario modified or removed the cached seed record
			ensureSeedStaff(true);
			page().searchStaff(SAVED_STAFF.get("firstName"), "firstName");
		}
		originalStaff.clear();
		originalStaff.putAll(SAVED_STAFF);
		Assert.assertTrue(page().countMatchingRows(SAVED_STAFF.get("firstName")) >= 1,
				"Existing staff record '" + SAVED_STAFF.get("firstName") + "' not found");
	}

	@When("User searches for an active staff record")
	public void user_searches_for_an_active_staff_record() {
		ensureSeedStaff(true);
		originalStaff.clear();
		originalStaff.putAll(SAVED_STAFF);
		page().searchStaff(SAVED_STAFF.get("firstName"), "firstName");
		Assert.assertTrue(page().countMatchingRows(SAVED_STAFF.get("firstName")) >= 1,
				"Active staff record '" + SAVED_STAFF.get("firstName") + "' not found");
	}

	@When("User clicks Modify")
	public void user_clicks_modify() {
		page().clickModifyOnFirstRow();
	}

	@When("User updates First Name and Last Name")
	public void user_updates_first_name_and_last_name() {
		updatedFirstName = page().generateUpdatedFirstName("Upd");
		updatedLastName = page().generateUpdatedLastName();
		page().updateFirstAndLastName(updatedFirstName, updatedLastName);
	}

	@When("User updates staff details")
	public void user_updates_staff_details() {
		updatedFirstName = page().generateUpdatedFirstName("Tmp");
		updatedLastName = page().generateUpdatedLastName();
		page().updateFirstAndLastName(updatedFirstName, updatedLastName);
	}

	@Then("Office Staff details should be updated successfully")
	public void office_staff_details_should_be_updated_successfully() {
		Assert.assertEquals(page().getErrorCount(), 0,
				"Validation errors during Office Staff update: " + page().getAllErrorMessages()
						+ " | Toast: '" + page().getLastToast() + "'");
	}

	@Then("Updated staff details should be displayed correctly")
	public void updated_staff_details_should_be_displayed_correctly() {
		page().searchStaff(updatedFirstName, "firstName");
		String rowText = page().getFirstRowText();
		Assert.assertTrue(rowText.contains(updatedFirstName) && rowText.contains(updatedLastName),
				"Updated staff details '" + updatedFirstName + " " + updatedLastName + "' not displayed: " + rowText);
		SAVED_STAFF.put("firstName", updatedFirstName);
		SAVED_STAFF.put("lastName", updatedLastName);
	}

	@Then("User should navigate back without saving changes")
	public void user_should_navigate_back_without_saving_changes() {
		Assert.assertFalse(page().isModifyPageDisplayed(),
				"User remained on Modify Office Staff page after Cancel. URL: " + getApplnUrl());
		Assert.assertFalse(page().getLastToast().toLowerCase().contains("updated"),
				"Changes were unexpectedly saved after Cancel. Toast: '" + page().getLastToast() + "'");
	}

	@Then("Original staff details should remain unchanged")
	public void original_staff_details_should_remain_unchanged() {
		String origFirst = originalStaff.get("firstName");
		String origLast = originalStaff.get("lastName");
		page().searchStaff(origFirst, "firstName");
		String rowText = page().getFirstRowText();
		Assert.assertTrue(rowText.contains(origFirst) && rowText.contains(origLast),
				"Original staff details '" + origFirst + " " + origLast + "' not preserved. Row: " + rowText);
	}

	@When("User clicks Status")
	public void user_clicks_status() {
		page().clickStatusOnFirstRow();
	}

	@When("User confirms the status change by clicking Yes")
	public void user_confirms_the_status_change_by_clicking_yes() {
		page().confirmStatusChangeYes();
	}

	@Then("Office Staff status should be changed to {string}")
	public void office_staff_status_should_be_changed_to(String expectedStatus) {
		page().searchStaff(originalStaff.get("firstName"), "firstName");
		String rowText = page().getFirstRowText();
		Assert.assertTrue(rowText.toLowerCase().contains(expectedStatus.toLowerCase()),
				"Expected status '" + expectedStatus + "' not displayed in row: " + rowText);
	}

	@Then("Previously saved staff details should be displayed correctly")
	public void previously_saved_staff_details_should_be_displayed_correctly() {
		Assert.assertEquals(page().getFirstName(), originalStaff.get("firstName"), "Saved First Name mismatch");
		Assert.assertEquals(page().getLastName(), originalStaff.get("lastName"), "Saved Last Name mismatch");
		String savedEmail = page().getEmail();
		if (!savedEmail.isEmpty()) {
			Assert.assertEquals(savedEmail, originalStaff.get("email"), "Saved Email mismatch");
		}
		String savedUsername = page().getUsername();
		if (!savedUsername.isEmpty()) {
			Assert.assertEquals(savedUsername.toLowerCase(), originalStaff.get("userName").toLowerCase(),
					"Saved Username mismatch");
		}
	}

	@Then("Selected Location Provider and User Type should be retained")
	public void selected_location_provider_and_user_type_should_be_retained() {
		String expectedLoc = originalStaff.getOrDefault("location", "");
		String expectedProv = originalStaff.getOrDefault("provider", "");
		String expectedType = originalStaff.getOrDefault("userType", "");
		if (!expectedLoc.isEmpty()) {
			Assert.assertTrue(page().getSelectedLocation().toLowerCase().contains(expectedLoc.toLowerCase()),
					"Location not retained. Expected '" + expectedLoc + "' but was '" + page().getSelectedLocation() + "'");
		}
		if (!expectedProv.isEmpty()) {
			Assert.assertTrue(page().getSelectedProvider().toLowerCase().contains(expectedProv.toLowerCase()),
					"Provider not retained. Expected '" + expectedProv + "' but was '" + page().getSelectedProvider() + "'");
		}
		if (!expectedType.isEmpty()) {
			Assert.assertTrue(page().getSelectedUserType().toLowerCase().contains(expectedType.toLowerCase()),
					"User Type not retained. Expected '" + expectedType + "' but was '" + page().getSelectedUserType() + "'");
		}
	}

	// ---------------- Duplicate Validation (@AT006 & @AT009) ----------------

	@When("User enters an existing username")
	public void user_enters_an_existing_username() {
		ensureSeedStaff(false);
		page().openCreatePage();
		CURRENT_STAFF.clear();
		CURRENT_STAFF.putAll(page().generateFreshStaffData());
		CURRENT_STAFF.put("userName", SAVED_STAFF.get("userName"));
		page().enterUsername(SAVED_STAFF.get("userName"));
	}

	@When("User completes remaining mandatory fields with valid test data")
	public void user_completes_remaining_mandatory_fields_with_valid_test_data() {
		page().fillRemainingMandatoryFields(currentStaff());
	}

	@When("User enters the same Office Staff details as an existing record")
	public void user_enters_the_same_office_staff_details_as_an_existing_record() {
		ensureSeedStaff(false);
		page().openCreatePage();
		CURRENT_STAFF.clear();
		CURRENT_STAFF.putAll(SAVED_STAFF);
		page().fillCompleteStaffForm(SAVED_STAFF);
	}

	@Then("Duplicate username validation message should be displayed")
	public void duplicate_username_validation_message_should_be_displayed() {
		Assert.assertTrue(page().isDuplicateRejected(),
				"Duplicate username '" + currentStaff().get("userName")
						+ "' was not rejected. Errors: " + page().getAllErrorMessages()
						+ " | Toast: '" + page().getLastToast() + "' | URL: " + getApplnUrl());
	}

	@Then("Duplicate Office Staff validation message should be displayed")
	public void duplicate_office_staff_validation_message_should_be_displayed() {
		Assert.assertTrue(page().isDuplicateRejected(),
				"Duplicate Office Staff record was not rejected. Errors: " + page().getAllErrorMessages()
						+ " | Toast: '" + page().getLastToast() + "' | URL: " + getApplnUrl());
	}

	@Then("Duplicate Office Staff record should not be created")
	public void duplicate_office_staff_record_should_not_be_created() {
		String existingFirst = SAVED_STAFF.get("firstName");
		page().searchStaff(existingFirst, "firstName");
		Assert.assertTrue(page().countMatchingRows(existingFirst) <= 1,
				"Duplicate Office Staff record created for: " + existingFirst);

		String attemptFirst = currentStaff().get("firstName");
		if (attemptFirst != null && !attemptFirst.equalsIgnoreCase(existingFirst)) {
			page().searchStaff(attemptFirst, "firstName");
			Assert.assertEquals(page().countMatchingRows(attemptFirst), 0,
					"Staff record with duplicate username was unexpectedly created: " + attemptFirst);
		}
	}

	// ---------------- All-Fields Modify & Negative Scenarios (@AT010 - @AT016) ----------------

	@When("User updates all editable Office Staff fields with valid details")
	public void user_updates_all_editable_office_staff_fields_with_valid_details() {
		fullModifyData.clear();
		fullModifyData.putAll(page().generateFullModifyData());
		page().updateAllEditableFields(fullModifyData);
		updatedFirstName = fullModifyData.get("firstName");
		updatedLastName = fullModifyData.get("lastName");
	}

	@Then("All updated Office Staff fields should be persisted correctly")
	public void all_updated_office_staff_fields_should_be_persisted_correctly() {
		page().searchStaff(updatedFirstName, "firstName");
		Assert.assertTrue(page().countMatchingRows(updatedFirstName) >= 1,
				"Modified Office Staff '" + updatedFirstName + "' not found in search after full update");
		page().clickModifyOnFirstRow();
		List<String> mismatches = page().verifyAllModifiedFieldsPersisted(fullModifyData);
		Assert.assertTrue(mismatches.isEmpty(),
				"Modified Office Staff fields did not persist: " + String.join(" | ", mismatches));
		SAVED_STAFF.putAll(fullModifyData);
	}

	@When("User clears all mandatory editable fields on Modify Office Staff page")
	public void user_clears_all_mandatory_editable_fields_on_modify_office_staff_page() {
		page().clearAllMandatoryEditableFields();
	}

	@Then("Mandatory field validation messages should be displayed on Modify Office Staff page")
	public void mandatory_field_validation_messages_should_be_displayed_on_modify_office_staff_page() {
		String[] requiredLabels = { "First", "Last", "Address1", "City", "Password" };
		for (String label : requiredLabels) {
			String err = page().getFieldErrorByLabel(label);
			Assert.assertFalse(err.isEmpty(),
					"Expected mandatory validation error for '" + label + "' on Modify Office Staff page. All errors: "
							+ page().getAllErrorMessages());
		}
	}

	@Then("Office Staff modification should not be saved")
	public void office_staff_modification_should_not_be_saved() {
		Assert.assertTrue(page().isModifyPageDisplayed(),
				"Expected user to remain on Modify Office Staff page when validation fails. URL: " + getApplnUrl());
		Assert.assertTrue(page().getErrorCount() > 0,
				"Expected inline validation errors on Modify Office Staff page");
		String toast = page().getLastToast().toLowerCase();
		Assert.assertFalse(toast.contains("updated"),
				"Modify Office Staff unexpectedly succeeded despite validation errors. Toast: '" + page().getLastToast() + "'");
	}

	@When("User enters invalid email {string} on Modify Office Staff page")
	public void user_enters_invalid_email_on_modify_office_staff_page(String invalidEmail) {
		page().enterEmail(invalidEmail);
	}

	@Then("Field validation message should be displayed for {string} on Modify Office Staff page")
	public void field_validation_message_should_be_displayed_for_on_modify_office_staff_page(String fieldLabel) {
		String err = page().getFieldErrorByLabel(fieldLabel);
		Assert.assertFalse(err.isEmpty(),
				"Expected validation error for '" + fieldLabel + "' on Modify Office Staff page. All errors: "
						+ page().getAllErrorMessages() + " | Toast: '" + page().getLastToast() + "'");
	}

	@When("User enters invalid National ID {string} Postal Code {string} and Day Phone {string} on Modify Office Staff page")
	public void user_enters_invalid_national_id_postal_code_and_day_phone_on_modify_office_staff_page(
			String invalidNid, String invalidZip, String invalidPhone) {
		page().enterNationalId(invalidNid);
		page().enterPostalCode(invalidZip);
		page().enterDayPhone(invalidPhone);
	}

	@Then("Format validation messages should be displayed for National ID Postal Code and Day Phone on Modify Office Staff page")
	public void format_validation_messages_should_be_displayed_for_national_id_postal_code_and_day_phone_on_modify_office_staff_page() {
		String[] labels = { "National ID", "Postal Code", "Day Phone No" };
		for (String label : labels) {
			String err = page().getFieldErrorByLabel(label);
			Assert.assertFalse(err.isEmpty(),
					"Expected format validation error for '" + label + "' on Modify Office Staff page. All errors: "
							+ page().getAllErrorMessages());
		}
	}

	@When("User enters short password {string} on Modify Office Staff page")
	public void user_enters_short_password_on_modify_office_staff_page(String shortPwd) {
		page().enterPassword(shortPwd);
	}

	@Then("Practice Name and User Name fields should be read-only on Modify Office Staff page")
	public void practice_name_and_user_name_fields_should_be_read_only_on_modify_office_staff_page() {
		Assert.assertTrue(page().isFieldReadOnlyByLabel("Practice Name"),
				"Expected Practice Name field to be read-only on Modify Office Staff page");
		Assert.assertTrue(page().isFieldReadOnlyByLabel("User Name"),
				"Expected User Name field to be read-only on Modify Office Staff page");
	}

	@Then("User Name should not change when attempting to edit it on Modify Office Staff page")
	public void user_name_should_not_change_when_attempting_to_edit_it_on_modify_office_staff_page() {
		String before = page().getUsername();
		String after = page().attemptToEditReadOnlyUsername("HACKEDUSER99");
		Assert.assertEquals(after, before,
				"Read-only User Name changed unexpectedly from '" + before + "' to '" + after + "'");
	}

	@When("User edits multiple staff fields on Modify Office Staff page")
	public void user_edits_multiple_staff_fields_on_modify_office_staff_page() {
		clearResetSnapshot.clear();
		clearResetSnapshot.putAll(page().captureEditableSnapshot());
		page().enterTitle("Temporary Title");
		page().enterFirstName(page().generateUpdatedFirstName("Clr"));
		page().enterLastName(page().generateUpdatedLastName());
		page().enterAddress1("999 Temporary Reset Lane");
		page().enterRemarks("Temporary remarks before Clear");
	}

	@When("User clicks Clear on Modify Office Staff page")
	public void user_clicks_clear_on_modify_office_staff_page() {
		page().clickClear();
	}

	@Then("Modified Office Staff fields should be reset to original saved values")
	public void modified_office_staff_fields_should_be_reset_to_original_saved_values() {
		Assert.assertTrue(page().isModifyPageDisplayed(),
				"Expected user to stay on Modify Office Staff page after Clear");
		Assert.assertEquals(page().getTitle(), clearResetSnapshot.get("title"), "Title did not reset after Clear");
		Assert.assertEquals(page().getFirstName(), clearResetSnapshot.get("firstName"), "First Name did not reset after Clear");
		Assert.assertEquals(page().getLastName(), clearResetSnapshot.get("lastName"), "Last Name did not reset after Clear");
		Assert.assertEquals(page().getAddress1(), clearResetSnapshot.get("address1"), "Address1 did not reset after Clear");
		Assert.assertEquals(page().getRemarks(), clearResetSnapshot.get("remarks"), "Remarks did not reset after Clear");
	}
}
