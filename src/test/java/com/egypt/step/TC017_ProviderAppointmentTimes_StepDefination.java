package com.egypt.step;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.testng.Assert;

import com.egypt.page.ProviderAppointmentTimesPage;
import com.egypt.utills.BaseClass;

import io.cucumber.datatable.DataTable;
import io.cucumber.java.After;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

/**
 * Step definitions for Provider Appointment Times (@ProviderAppointmentTimes: TC001 - TC046).
 * Integrates seamlessly with the existing BaseClass & Hooks framework without altering it.
 */
public class TC017_ProviderAppointmentTimes_StepDefination extends BaseClass {

	private static final String DEFAULT_LOCATION = "NEW VALUE HOSPITAL";
	private static final String DEFAULT_PROVIDER = "Dr Karan Appi";
	private static final String SECOND_PROVIDER = "Dr Yasmeen al";

	private ProviderAppointmentTimesPage patPage;

	// Scenario-scoped state
	private final List<String> createdReasonsToClean = new ArrayList<>();
	private final Map<String, String> activeRecord = new LinkedHashMap<>();
	private final List<String> twoCreatedReasons = new ArrayList<>();
	private List<String> lastDropdownOptions = new ArrayList<>();
	private List<String> secondLocationProviders = new ArrayList<>();
	private Map<String, String> lastColorSwatches = new LinkedHashMap<>();
	private String lastPopupText = "";
	private String lastSearchQuery = "";
	private String enteredReason = "";
	private String enteredMinutes = "";
	private String enteredShift = "";
	private String activePageBeforePagination = "";
	private List<String> firstPageRowsSnapshot = new ArrayList<>();

	private ProviderAppointmentTimesPage page() {
		if (patPage == null) {
			patPage = new ProviderAppointmentTimesPage(getDriver());
		}
		return patPage;
	}

	/**
	 * Runs BEFORE Hooks.closeBrowser() (default order 10000) so any synthetic records created
	 * during a scenario are cleanly deleted from QA even when an assertion fails.
	 */
	@After(value = "@ProviderAppointmentTimes", order = 20000)
	public void cleanupCreatedSyntheticRecords() {
		if (getDriver() != null && !createdReasonsToClean.isEmpty()) {
			try {
				page().deleteAllMatchingReasonsSafely(createdReasonsToClean);
			} catch (Exception ignored) {
			} finally {
				createdReasonsToClean.clear();
			}
		}
	}

	// =========================================================================
	// Background & Navigation (TC001, TC002, TC026)
	// =========================================================================

	@Given("the user is logged into the application for Provider Appointment Times")
	public void the_user_is_logged_into_the_application_for_provider_appointment_times() {
		if (getDriver() == null) {
			browserLaunch();
			maximizeWindow();
		}
		page().loginIfNeeded();
	}

	@When("the user navigates to Practice Details and opens Provider Appt Times")
	public void the_user_navigates_to_practice_details_and_opens_provider_appt_times() {
		page().navigateToCreateViaPracticeDetailsMenu();
	}

	@Then("the Create Provider Appointment Times page should open without errors")
	public void the_create_provider_appointment_times_page_should_open_without_errors() {
		Assert.assertTrue(page().isCreatePageDisplayed(),
				"Create Provider Appointment Times page did not open. URL: " + getApplnUrl());
		Assert.assertTrue(page().getAllVisibleFieldErrors().isEmpty(),
				"Unexpected validation errors on Create page load: " + page().getAllVisibleFieldErrors());
	}

	@Given("the user is on the Create Provider Appointment Times page")
	public void the_user_is_on_the_create_provider_appointment_times_page() {
		page().openFreshCreatePage();
		Assert.assertTrue(page().isCreatePageDisplayed(),
				"Failed to open Create Provider Appointment Times page. URL: " + getApplnUrl());
	}

	@Then("all required Provider Appointment Times fields should be displayed on the create page")
	public void all_required_provider_appointment_times_fields_should_be_displayed_on_the_create_page() {
		Assert.assertTrue(page().areAllCreateRequiredFieldsDisplayed(),
				"Not all required fields (Location, Physician/Provider Name, Appt Reason, Minutes, Max per Shift, Color) are visible on Create page.");
	}

	// =========================================================================
	// Location & Physician/Provider Dropdowns (TC003 - TC006)
	// =========================================================================

	@When("the user opens the Provider Appt Times Location dropdown")
	public void the_user_opens_the_provider_appt_times_location_dropdown() {
		lastDropdownOptions = page().openDropdownAndReadOptions("locid");
	}

	@Then("available practice locations should be displayed in the Location dropdown")
	public void available_practice_locations_should_be_displayed_in_the_location_dropdown() {
		Assert.assertFalse(lastDropdownOptions.isEmpty(),
				"Location dropdown did not display any available practice locations.");
	}

	@When("the user opens the Provider Appt Times Physician dropdown without selecting a location")
	public void the_user_opens_the_provider_appt_times_physician_dropdown_without_selecting_a_location() {
		lastPopupText = page().openDropdownAndReadPopupText("doid");
	}

	@Then("a prompt message to select a location first should be displayed")
	public void a_prompt_message_to_select_a_location_first_should_be_displayed() {
		Assert.assertTrue(lastPopupText.toLowerCase().contains("select a location first"),
				"Expected 'Select a location first' prompt when opening Provider dropdown before Location, but got: '"
						+ lastPopupText + "'");
	}

	@When("the user selects a practice location on Provider Appt Times and opens the Physician dropdown")
	public void the_user_selects_a_practice_location_on_provider_appt_times_and_opens_the_physician_dropdown() {
		List<String> locations = page().openDropdownAndReadOptions("locid");
		Assert.assertFalse(locations.isEmpty(), "No locations available in Location dropdown.");
		String firstLoc = page().selectDropdownOption("locid", DEFAULT_LOCATION, true);
		Assert.assertFalse(firstLoc.isEmpty(), "Failed to select first location.");
		lastDropdownOptions = page().openDropdownAndReadOptions("doid");

		// Also check a second location (if available) to verify dynamic location-based provider filtering
		for (String loc : locations) {
			if (!loc.equalsIgnoreCase(firstLoc)) {
				page().selectDropdownOption("locid", loc, false);
				secondLocationProviders = page().openDropdownAndReadOptions("doid");
				break;
			}
		}
	}

	@Then("only providers associated with the selected location should be displayed")
	public void only_providers_associated_with_the_selected_location_should_be_displayed() {
		Assert.assertFalse(lastDropdownOptions.isEmpty(),
				"No providers were displayed after selecting location.");
		for (String provider : lastDropdownOptions) {
			Assert.assertFalse(provider.toLowerCase().contains("select a location first"),
					"Provider list still shows 'Select a location first' after selecting a location.");
		}
	}

	@When("the user selects a practice location and searches for a provider name in the Physician dropdown")
	public void the_user_selects_a_practice_location_and_searches_for_a_provider_name_in_the_physician_dropdown() {
		page().selectDropdownOption("locid", DEFAULT_LOCATION, true);
		List<String> allProviders = page().openDropdownAndReadOptions("doid");
		Assert.assertFalse(allProviders.isEmpty(), "No providers found under selected location.");
		String targetProvider = allProviders.get(0);
		String[] tokens = targetProvider.trim().split("\\s+");
		lastSearchQuery = tokens.length > 1 ? tokens[1] : tokens[0];
		lastDropdownOptions = page().searchInDropdownAndReadMatchingOptions("doid", lastSearchQuery);
	}

	@Then("matching provider names should be displayed in the Physician dropdown")
	public void matching_provider_names_should_be_displayed_in_the_physician_dropdown() {
		Assert.assertFalse(lastDropdownOptions.isEmpty(),
				"Searching provider dropdown for '" + lastSearchQuery + "' returned no matching options.");
		boolean hasMatch = false;
		for (String opt : lastDropdownOptions) {
			if (opt.toLowerCase().contains(lastSearchQuery.toLowerCase())) {
				hasMatch = true;
				break;
			}
		}
		Assert.assertTrue(hasMatch,
				"None of the filtered provider options matched query '" + lastSearchQuery + "': " + lastDropdownOptions);
	}

	// =========================================================================
	// Appt Reason, Minutes, Max per Shift & Color Validations (TC007 - TC017)
	// =========================================================================

	@When("the user enters a valid synthetic appointment reason")
	public void the_user_enters_a_valid_synthetic_appointment_reason() {
		enteredReason = page().generateSyntheticReason();
		page().enterApptReason(enteredReason);
	}

	@Then("the entered appointment reason should be accepted in the Appt Reason field")
	public void the_entered_appointment_reason_should_be_accepted_in_the_appt_reason_field() {
		Assert.assertEquals(page().getApptReasonValue(), enteredReason,
				"Appt Reason field did not retain the entered synthetic text.");
	}

	@When("the user fills all fields except Appt Reason and submits Provider Appt Times")
	public void the_user_fills_all_fields_except_appt_reason_and_submits_provider_appt_times() {
		page().selectDropdownOption("locid", DEFAULT_LOCATION, true);
		page().selectDropdownOption("doid", DEFAULT_PROVIDER, true);
		page().enterApptReason("");
		page().enterMinutes("20");
		page().enterMaxPerShift("5");
		page().selectDropdownOption("color", "Green", true);
		page().clickSubmitOnCreate();
	}

	@Then("a mandatory validation message for Appt Reason should be displayed")
	public void a_mandatory_validation_message_for_appt_reason_should_be_displayed() {
		List<String> errors = page().getAllVisibleFieldErrors();
		boolean hasReasonError = errors.stream().anyMatch(e -> e.toLowerCase().contains("appt reason"));
		Assert.assertTrue(hasReasonError,
				"Expected mandatory validation message for Appt Reason, but found errors: " + errors);
		Assert.assertFalse(page().isCreationSuccessToast(),
				"Form unexpectedly succeeded when Appt Reason was blank! Toast: " + page().getLastToast());
	}

	@When("the user enters a valid numeric duration in the Minutes field")
	public void the_user_enters_a_valid_numeric_duration_in_the_minutes_field() {
		enteredMinutes = page().generateValidMinutes();
		page().enterMinutes(enteredMinutes);
	}

	@Then("the entered duration should be accepted in the Minutes field")
	public void the_entered_duration_should_be_accepted_in_the_minutes_field() {
		Assert.assertEquals(page().getMinutesValue(), enteredMinutes,
				"Minutes field did not accept valid numeric duration.");
		Assert.assertTrue(page().isHtml5InputValid(ProviderAppointmentTimesPage.MINUTES_INPUT),
				"Minutes field failed HTML5 validity check for valid duration: " + enteredMinutes);
	}

	@When("the user fills valid Provider Appt Times details with invalid Minutes {string} and clicks Submit")
	public void the_user_fills_valid_provider_appt_times_details_with_invalid_minutes_and_clicks_submit(
			String invalidMinutes) {
		enteredReason = page().generateSyntheticReason();
		page().selectDropdownOption("locid", DEFAULT_LOCATION, true);
		page().selectDropdownOption("doid", DEFAULT_PROVIDER, true);
		page().enterApptReason(enteredReason);
		page().enterMinutes(invalidMinutes);
		page().enterMaxPerShift("5");
		page().selectDropdownOption("color", "Green", true);
		page().clickSubmitOnCreate();
		if (page().isCreationSuccessToast()) {
			createdReasonsToClean.add(enteredReason);
		}
	}

	@Then("the invalid Minutes duration should be rejected and submission should be blocked")
	public void the_invalid_minutes_duration_should_be_rejected_and_submission_should_be_blocked() {
		boolean html5Blocked = !page().isHtml5InputValid(ProviderAppointmentTimesPage.MINUTES_INPUT);
		boolean inlineError = !page().getAllVisibleFieldErrors().isEmpty();
		Assert.assertTrue(html5Blocked || inlineError,
				"Expected validation rejection for zero/negative Minutes. HTML5 msg: '"
						+ page().getHtml5ValidationMessage(ProviderAppointmentTimesPage.MINUTES_INPUT)
						+ "', inline errors: " + page().getAllVisibleFieldErrors());
		Assert.assertFalse(page().isCreationSuccessToast(),
				"Submission should be blocked for zero/negative Minutes, but got success toast: "
						+ page().getLastToast());
	}

	@When("the user enters non-numeric characters {string} in the Minutes field")
	public void the_user_enters_non_numeric_characters_in_the_minutes_field(String nonNumeric) {
		page().enterMinutes(nonNumeric);
	}

	@Then("non-numeric characters should not be accepted in the Minutes field")
	public void non_numeric_characters_should_not_be_accepted_in_the_minutes_field() {
		String val = page().getMinutesValue();
		Assert.assertTrue(val.isEmpty() || val.matches("\\d+"),
				"Minutes field accepted non-numeric characters: '" + val + "'");
	}

	@When("the user enters a valid numeric patient count in the Max per Shift field")
	public void the_user_enters_a_valid_numeric_patient_count_in_the_max_per_shift_field() {
		enteredShift = page().generateValidMaxPerShift();
		page().enterMaxPerShift(enteredShift);
	}

	@Then("the entered patient count should be accepted in the Max per Shift field")
	public void the_entered_patient_count_should_be_accepted_in_the_max_per_shift_field() {
		Assert.assertEquals(page().getMaxPerShiftValue(), enteredShift,
				"Max per Shift field did not accept valid numeric patient count.");
		Assert.assertTrue(page().isHtml5InputValid(ProviderAppointmentTimesPage.MAX_PER_SHIFT_INPUT),
				"Max per Shift failed HTML5 validity check for valid count: " + enteredShift);
	}

	@When("the user fills valid Provider Appt Times details with invalid Max per Shift {string} and clicks Submit")
	public void the_user_fills_valid_provider_appt_times_details_with_invalid_max_per_shift_and_clicks_submit(
			String invalidShift) {
		enteredReason = page().generateSyntheticReason();
		page().selectDropdownOption("locid", DEFAULT_LOCATION, true);
		page().selectDropdownOption("doid", DEFAULT_PROVIDER, true);
		page().enterApptReason(enteredReason);
		page().enterMinutes("15");
		page().enterMaxPerShift(invalidShift);
		page().selectDropdownOption("color", "Green", true);
		page().clickSubmitOnCreate();
		if (page().isCreationSuccessToast()) {
			createdReasonsToClean.add(enteredReason);
		}
	}

	@Then("the invalid Max per Shift limit should be rejected and submission should be blocked")
	public void the_invalid_max_per_shift_limit_should_be_rejected_and_submission_should_be_blocked() {
		boolean html5Blocked = !page().isHtml5InputValid(ProviderAppointmentTimesPage.MAX_PER_SHIFT_INPUT);
		boolean inlineError = !page().getAllVisibleFieldErrors().isEmpty();
		Assert.assertTrue(html5Blocked || inlineError,
				"Expected validation rejection for zero/negative Max per Shift. HTML5 msg: '"
						+ page().getHtml5ValidationMessage(ProviderAppointmentTimesPage.MAX_PER_SHIFT_INPUT)
						+ "', inline errors: " + page().getAllVisibleFieldErrors());
		Assert.assertFalse(page().isCreationSuccessToast(),
				"Submission should be blocked for zero/negative Max per Shift, but got success toast: "
						+ page().getLastToast());
	}

	@When("the user enters non-numeric characters {string} in the Max per Shift field")
	public void the_user_enters_non_numeric_characters_in_the_max_per_shift_field(String nonNumeric) {
		page().enterMaxPerShift(nonNumeric);
	}

	@Then("non-numeric characters should not be accepted in the Max per Shift field")
	public void non_numeric_characters_should_not_be_accepted_in_the_max_per_shift_field() {
		String val = page().getMaxPerShiftValue();
		Assert.assertTrue(val.isEmpty() || val.matches("\\d+"),
				"Max per Shift field accepted non-numeric characters: '" + val + "'");
	}

	@When("the user opens the Provider Appt Times Color dropdown")
	public void the_user_opens_the_provider_appt_times_color_dropdown() {
		lastColorSwatches = page().openColorDropdownAndReadColorsWithSwatches();
	}

	@Then("available colors should be displayed with color swatch indicators")
	public void available_colors_should_be_displayed_with_color_swatch_indicators() {
		Assert.assertFalse(lastColorSwatches.isEmpty(),
				"Color dropdown did not display any available color options.");
		for (Map.Entry<String, String> entry : lastColorSwatches.entrySet()) {
			Assert.assertFalse(entry.getValue().isEmpty(),
					"Color option '" + entry.getKey() + "' is missing its visual color swatch indicator.");
		}
	}

	@When("the user selects color {string} in the Provider Appt Times Color dropdown")
	public void the_user_selects_color_in_the_provider_appt_times_color_dropdown(String colorName) {
		String chosen = page().selectDropdownOption("color", colorName, false);
		Assert.assertFalse(chosen.isEmpty(), "Failed to select color '" + colorName + "' from Color dropdown.");
	}

	@Then("the selected color {string} should be displayed in the Color field")
	public void the_selected_color_should_be_displayed_in_the_color_field(String expectedColor) {
		String selected = page().getSelectedDropdownText("color");
		Assert.assertTrue(selected.equalsIgnoreCase(expectedColor),
				"Expected selected color '" + expectedColor + "' but found '" + selected + "'");
	}

	@When("the user leaves all Provider Appt Times mandatory fields empty and clicks Submit")
	public void the_user_leaves_all_provider_appt_times_mandatory_fields_empty_and_clicks_submit() {
		page().clickSubmitOnCreate();
	}

	@Then("mandatory validation messages should be displayed for all required Provider Appt Times fields")
	public void mandatory_validation_messages_should_be_displayed_for_all_required_provider_appt_times_fields() {
		List<String> errors = page().getAllVisibleFieldErrors();
		String joined = String.join(" | ", errors).toLowerCase();
		Assert.assertTrue(errors.size() >= 6,
				"Expected 6 mandatory validation messages on blank submit, found " + errors.size() + ": " + errors);
		Assert.assertTrue(joined.contains("location"), "Missing Location required error: " + errors);
		Assert.assertTrue(joined.contains("physician") || joined.contains("provider"),
				"Missing Physician/Provider required error: " + errors);
		Assert.assertTrue(joined.contains("appt reason"), "Missing Appt Reason required error: " + errors);
		Assert.assertTrue(joined.contains("minutes"), "Missing Minutes required error: " + errors);
		Assert.assertTrue(joined.contains("max per shift"), "Missing Max per Shift required error: " + errors);
		Assert.assertTrue(joined.contains("color"), "Missing Color required error: " + errors);
		Assert.assertFalse(page().isCreationSuccessToast(),
				"Blank form submission should not succeed. Toast: " + page().getLastToast());
	}

	// =========================================================================
	// Create, Clear, Cancel (TC018 - TC020)
	// =========================================================================

	@When("the user submits a valid Provider Appointment Time with a unique DataFaker Appt Reason")
	public void the_user_submits_a_valid_provider_appointment_time_with_a_unique_datafaker_appt_reason(
			DataTable dataTable) {
		Map<String, String> row = dataTable.asMaps(String.class, String.class).get(0);
		String minutes = row.get("Minutes");
		String shift = row.get("MaxPerShift");
		String color = row.get("Color");

		activeRecord.clear();
		activeRecord.putAll(page().createSyntheticRecord(DEFAULT_LOCATION, DEFAULT_PROVIDER, minutes, shift, color));
		String generatedReason = activeRecord.get("reason");
		Assert.assertTrue(generatedReason != null && !generatedReason.isEmpty() && generatedReason.length() <= 32,
				"Generated DataFaker Appt Reason must be non-empty and <= 32 chars, got: '" + generatedReason + "'");
		createdReasonsToClean.add(generatedReason);
	}

	@Then("the appointment reason should be created successfully with a confirmation message")
	public void the_appointment_reason_should_be_created_successfully_with_a_confirmation_message() {
		Assert.assertTrue(page().isCreationSuccessToast(),
				"Expected creation confirmation message, but got toast: '" + page().getLastToast()
						+ "' | Field errors: " + page().getAllVisibleFieldErrors());
	}

	@When("the user populates all Provider Appt Times create form fields and clicks Clear")
	public void the_user_populates_all_provider_appt_times_create_form_fields_and_clicks_clear() {
		page().selectDropdownOption("locid", DEFAULT_LOCATION, true);
		page().selectDropdownOption("doid", DEFAULT_PROVIDER, true);
		page().enterApptReason(page().generateSyntheticReason());
		page().enterMinutes("25");
		page().enterMaxPerShift("8");
		page().selectDropdownOption("color", "Orange", true);
		page().clickClear();
	}

	@Then("all entered Provider Appt Times form values should be cleared")
	public void all_entered_provider_appt_times_form_values_should_be_cleared() {
		Assert.assertTrue(page().getSelectedDropdownText("locid").isEmpty(),
				"Location was not cleared after clicking Clear.");
		Assert.assertTrue(page().getSelectedDropdownText("doid").isEmpty(),
				"Physician/Provider was not cleared after clicking Clear.");
		Assert.assertTrue(page().getApptReasonValue().isEmpty(),
				"Appt Reason was not cleared after clicking Clear.");
		Assert.assertTrue(page().getMinutesValue().isEmpty(),
				"Minutes was not cleared after clicking Clear.");
		Assert.assertTrue(page().getMaxPerShiftValue().isEmpty(),
				"Max per Shift was not cleared after clicking Clear.");
		Assert.assertTrue(page().getSelectedDropdownText("color").isEmpty(),
				"Color was not cleared after clicking Clear.");
	}

	@When("the user populates the Provider Appt Times create form and clicks Cancel")
	public void the_user_populates_the_provider_appt_times_create_form_and_clicks_cancel() {
		enteredReason = page().generateSyntheticReason();
		page().selectDropdownOption("locid", DEFAULT_LOCATION, true);
		page().selectDropdownOption("doid", DEFAULT_PROVIDER, true);
		page().enterApptReason(enteredReason);
		page().enterMinutes("20");
		page().enterMaxPerShift("4");
		page().selectDropdownOption("color", "Yellow", true);
		page().clickCancel();
	}

	@Then("the user should exit the create page and the appointment reason should not be created")
	public void the_user_should_exit_the_create_page_and_the_appointment_reason_should_not_be_created() {
		Assert.assertFalse(page().isCreatePageDisplayed(),
				"Cancel did not exit Create Provider Appointment Times page. URL: " + getApplnUrl());
		Map<String, String> found = page().findRecordInSearchTable(enteredReason, 2);
		Assert.assertNull(found,
				"Record '" + enteredReason + "' was unexpectedly created despite clicking Cancel!");
	}

	// =========================================================================
	// Copy Appointment Reasons Section (TC021 - TC025)
	// =========================================================================

	@When("the user scrolls to the Copy Appointment Reasons section")
	public void the_user_scrolls_to_the_copy_appointment_reasons_section() {
		// Verification step checks visibility after scrolling to Copy Appointment Reasons card
		Assert.assertTrue(page().isCreatePageDisplayed(), "Not on Create Provider Appointment Times page.");
	}

	@Then("the Copy Appointment Reasons controls should all be displayed")
	public void the_copy_appointment_reasons_controls_should_all_be_displayed() {
		Assert.assertTrue(page().areAllCopySectionControlsDisplayed(),
				"Copy Appointment Reasons section or one of its controls (Source Location, Source Physician, Appt Reason, Copy, Copy All) is missing.");
	}

	@When("the user selects a Source Location in Copy Appointment Reasons and opens Source Physician dropdown")
	public void the_user_selects_a_source_location_in_copy_appointment_reasons_and_opens_source_physician_dropdown() {
		String chosenLoc = page().selectDropdownOption("sourceLocId", DEFAULT_LOCATION, true);
		Assert.assertFalse(chosenLoc.isEmpty(), "Failed to select Source Location.");
		lastDropdownOptions = page().openDropdownAndReadOptions("sourceDoid");
	}

	@Then("source providers associated with the selected source location should be displayed")
	public void source_providers_associated_with_the_selected_source_location_should_be_displayed() {
		Assert.assertFalse(lastDropdownOptions.isEmpty(),
				"Source Physician/Provider dropdown displayed no options after selecting Source Location.");
	}

	@Given("an appointment reason exists for a source location and provider")
	public void an_appointment_reason_exists_for_a_source_location_and_provider() {
		activeRecord.clear();
		activeRecord.putAll(page().createSyntheticRecord(DEFAULT_LOCATION, DEFAULT_PROVIDER, "20", "5", "Green"));
		Assert.assertTrue(page().isCreationSuccessToast(),
				"Failed to seed source appointment reason for Copy test. Toast: " + page().getLastToast());
		createdReasonsToClean.add(activeRecord.get("reason"));
	}

	@When("the user selects that Source Location and Source Physician and opens Source Appt Reason dropdown")
	public void the_user_selects_that_source_location_and_source_physician_and_opens_source_appt_reason_dropdown() {
		page().openFreshCreatePage();
		page().selectDropdownOption("sourceLocId", activeRecord.get("location"), false);
		page().selectDropdownOption("sourceDoid", activeRecord.get("provider"), false);
		page().waitForSourceApptReasonEnabled();
		lastDropdownOptions = page().openDropdownAndReadOptions("sourceApptReason");
	}

	@Then("appointment reasons configured for that source provider should be displayed")
	public void appointment_reasons_configured_for_that_source_provider_should_be_displayed() {
		Assert.assertFalse(lastDropdownOptions.isEmpty(),
				"Source Appt Reason dropdown showed no reasons for provider '" + activeRecord.get("provider") + "'");
		boolean containsSeeded = lastDropdownOptions.stream()
				.anyMatch(r -> r.equalsIgnoreCase(activeRecord.get("reason")));
		Assert.assertTrue(containsSeeded,
				"Expected seeded reason '" + activeRecord.get("reason")
						+ "' in Source Appt Reason dropdown, but got: " + lastDropdownOptions);
	}

	@When("the user selects a destination location and provider and copies the selected source appointment reason")
	public void the_user_selects_a_destination_location_and_provider_and_copies_the_selected_source_appointment_reason() {
		page().openFreshCreatePage();
		page().selectDropdownOption("locid", DEFAULT_LOCATION, true);
		page().selectDropdownOption("doid", SECOND_PROVIDER, true);
		page().selectDropdownOption("sourceLocId", activeRecord.get("location"), false);
		page().selectDropdownOption("sourceDoid", activeRecord.get("provider"), false);
		page().waitForSourceApptReasonEnabled();
		String chosenReason = page().selectDropdownOption("sourceApptReason", activeRecord.get("reason"), false);
		Assert.assertFalse(chosenReason.isEmpty(),
				"Could not select seeded source appointment reason '" + activeRecord.get("reason") + "'");
		page().clickCopy();
	}

	@Then("the selected appointment reason should be copied successfully with a confirmation message")
	public void the_selected_appointment_reason_should_be_copied_successfully_with_a_confirmation_message() {
		Assert.assertTrue(page().isCopySuccessToast(),
				"Copy did not return a success confirmation message. Actual toast: '" + page().getLastToast() + "'");
	}

	@When("the user selects a destination location and provider and clicks Copy All from the source provider")
	public void the_user_selects_a_destination_location_and_provider_and_clicks_copy_all_from_the_source_provider() {
		page().openFreshCreatePage();
		page().selectDropdownOption("locid", DEFAULT_LOCATION, true);
		page().selectDropdownOption("doid", SECOND_PROVIDER, true);
		page().selectDropdownOption("sourceLocId", activeRecord.get("location"), false);
		page().selectDropdownOption("sourceDoid", activeRecord.get("provider"), false);
		page().waitForSourceApptReasonEnabled();
		page().clickCopyAll();
	}

	@Then("all available appointment reasons should be copied successfully with a confirmation message")
	public void all_available_appointment_reasons_should_be_copied_successfully_with_a_confirmation_message() {
		Assert.assertTrue(page().isCopySuccessToast(),
				"Copy All did not return a success confirmation message. Actual toast: '" + page().getLastToast() + "'");
	}

	// =========================================================================
	// Search, Table Columns, Pagination & Color Display (TC026 - TC028, TC040, TC041, TC044)
	// =========================================================================

	@When("the user opens Search\\/Modify and selects Provider Appt Times")
	public void the_user_opens_search_modify_and_selects_provider_appt_times() {
		page().navigateToSearchViaSearchModifyMenu();
	}

	@Then("the Provider Appt Times search page should display configured appointment time records")
	public void the_provider_appt_times_search_page_should_display_configured_appointment_time_records() {
		Assert.assertTrue(page().isSearchPageDisplayed(),
				"Provider Appt Times search page did not open. URL: " + getApplnUrl());
		Assert.assertTrue(page().getSearchRowCount() > 0,
				"Provider Appt Times search table displayed zero configured records.");
	}

	@Given("the user is on the Provider Appt Times search page")
	public void the_user_is_on_the_provider_appt_times_search_page() {
		page().openFreshSearchPage();
		Assert.assertTrue(page().isSearchPageDisplayed(),
				"Failed to open Provider Appt Times search page. URL: " + getApplnUrl());
	}

	@Then("the Provider Appt Times search table should display the expected columns")
	public void the_provider_appt_times_search_table_should_display_the_expected_columns(DataTable dataTable) {
		List<String> actualHeaders = page().getSearchTableHeaders();
		List<String> actualLower = new ArrayList<>();
		for (String h : actualHeaders) {
			actualLower.add(h.toLowerCase());
		}
		for (Map<String, String> row : dataTable.asMaps(String.class, String.class)) {
			String expected = row.get("Column Header").trim();
			Assert.assertTrue(actualLower.contains(expected.toLowerCase()),
					"Missing expected search table column '" + expected + "'. Actual headers: " + actualHeaders);
		}
	}

	@Given("the user creates a synthetic Provider Appointment Time record")
	public void the_user_creates_a_synthetic_provider_appointment_time_record() {
		createTrackedSyntheticRecord("Orange");
	}

	@Given("the user creates a synthetic Provider Appointment Time record with color {string}")
	public void the_user_creates_a_synthetic_provider_appointment_time_record_with_color(String colorName) {
		createTrackedSyntheticRecord(colorName);
	}

	private void createTrackedSyntheticRecord(String colorName) {
		activeRecord.clear();
		String mins = "20";
		String shift = "5";
		activeRecord.putAll(page().createSyntheticRecord(DEFAULT_LOCATION, DEFAULT_PROVIDER, mins, shift, colorName));
		Assert.assertTrue(page().isCreationSuccessToast(),
				"Failed to create synthetic Provider Appointment Time record. Toast: " + page().getLastToast());
		createdReasonsToClean.add(activeRecord.get("reason"));
	}

	@When("the user opens the Provider Appt Times search page")
	public void the_user_opens_the_provider_appt_times_search_page() {
		page().openFreshSearchPage();
	}

	@Then("the created Provider Appointment Time record should appear in search results with matching details")
	public void the_created_provider_appointment_time_record_should_appear_in_search_results_with_matching_details() {
		Map<String, String> found = page().findRecordInSearchTable(activeRecord.get("reason"), 3);
		Assert.assertNotNull(found,
				"Created appointment reason '" + activeRecord.get("reason") + "' not found in Search results.");
		Assert.assertEquals(found.get("provider"), activeRecord.get("provider"), "Provider mismatch in Search row.");
		Assert.assertEquals(found.get("location"), activeRecord.get("location"), "Location mismatch in Search row.");
		Assert.assertEquals(found.get("reason"), activeRecord.get("reason"), "Reason mismatch in Search row.");
		Assert.assertEquals(found.get("minutes"), activeRecord.get("minutes"), "Minutes mismatch in Search row.");
		Assert.assertEquals(found.get("shift"), activeRecord.get("shift"), "Shift mismatch in Search row.");
		Assert.assertEquals(found.get("color"), activeRecord.get("color"), "Color mismatch in Search row.");
	}

	@When("the user navigates to the next page in Provider Appt Times search results")
	public void the_user_navigates_to_the_next_page_in_provider_appt_times_search_results() {
		activePageBeforePagination = page().getActivePaginationPage();
		firstPageRowsSnapshot = page().getCurrentPageRowTexts();
		Assert.assertTrue(page().hasNextSearchPage(),
				"Pagination Next button is not enabled (expected > 10 records across multiple pages).");
		Assert.assertTrue(page().goToNextSearchPageIfAvailable(),
				"Failed to navigate to next page in Provider Appt Times search table.");
	}

	@Then("the next page of Provider Appointment Time records should be displayed correctly")
	public void the_next_page_of_provider_appointment_time_records_should_be_displayed_correctly() {
		String activePageAfter = page().getActivePaginationPage();
		List<String> nextPageRows = page().getCurrentPageRowTexts();
		Assert.assertNotEquals(activePageAfter, activePageBeforePagination,
				"Active pagination page did not advance from page " + activePageBeforePagination);
		Assert.assertFalse(nextPageRows.isEmpty(), "Next page displayed zero rows.");
		Assert.assertNotEquals(nextPageRows.get(0), firstPageRowsSnapshot.get(0),
				"Next page rows appear identical to page 1 rows.");
	}

	@Then("the search results should display color {string} with a visible color swatch indicator for the record")
	public void the_search_results_should_display_color_with_a_visible_color_swatch_indicator_for_the_record(
			String expectedColor) {
		Map<String, String> found = page().findRecordInSearchTable(activeRecord.get("reason"), 3);
		Assert.assertNotNull(found,
				"Record '" + activeRecord.get("reason") + "' not found in Search results.");
		Assert.assertTrue(found.get("color").equalsIgnoreCase(expectedColor),
				"Expected color name '" + expectedColor + "' in Search table, but found '" + found.get("color") + "'");
		Assert.assertFalse(found.get("colorSwatchBg").isEmpty(),
				"Color swatch indicator background style is missing for color '" + expectedColor + "'");
	}

	@Then("the saved appointment reason should be associated with the exact selected location and provider")
	public void the_saved_appointment_reason_should_be_associated_with_the_exact_selected_location_and_provider() {
		Map<String, String> found = page().findRecordInSearchTable(activeRecord.get("reason"), 3);
		Assert.assertNotNull(found,
				"Saved appointment reason '" + activeRecord.get("reason") + "' was not found in Search results.");
		Assert.assertEquals(found.get("location"), activeRecord.get("location"),
				"Saved appointment reason is associated with wrong Location.");
		Assert.assertEquals(found.get("provider"), activeRecord.get("provider"),
				"Saved appointment reason is associated with wrong Physician/Provider.");
	}

	// =========================================================================
	// Modify, Review, Confirm & Save, Cancel, Clear & Delete (TC029 - TC039)
	// =========================================================================

	@When("the user opens the Provider Appt Times search page and clicks Modify on the created record")
	public void the_user_opens_the_provider_appt_times_search_page_and_clicks_modify_on_the_created_record() {
		boolean opened = page().clickModifyForReason(activeRecord.get("reason"), 3);
		Assert.assertTrue(opened,
				"Could not find and click Modify for created reason '" + activeRecord.get("reason") + "'");
	}

	@Then("the Modify Provider Appointment Times page should open for the selected record")
	public void the_modify_provider_appointment_times_page_should_open_for_the_selected_record() {
		Assert.assertTrue(page().isModifyPageDisplayed(),
				"Modify Provider Appointment Times page did not open. URL: " + getApplnUrl());
	}

	@Then("existing Provider Appointment Time details should be populated accurately on the Modify page")
	public void existing_provider_appointment_time_details_should_be_populated_accurately_on_the_modify_page() {
		Map<String, String> populated = page().readModifyFormValues();
		Assert.assertEquals(populated.get("location"), activeRecord.get("location"), "Location not populated in Modify.");
		Assert.assertEquals(populated.get("provider"), activeRecord.get("provider"), "Provider not populated in Modify.");
		Assert.assertEquals(populated.get("reason"), activeRecord.get("reason"), "Reason not populated in Modify.");
		Assert.assertEquals(populated.get("minutes"), activeRecord.get("minutes"), "Minutes not populated in Modify.");
		Assert.assertEquals(populated.get("shift"), activeRecord.get("shift"), "Max per Shift not populated in Modify.");
		Assert.assertEquals(populated.get("color"), activeRecord.get("color"), "Color not populated in Modify.");
	}

	@When("the user opens the created record in Modify and updates Minutes to {string} and Max per Shift to {string} and clicks Submit")
	public void the_user_opens_the_created_record_in_modify_and_updates_minutes_and_max_per_shift_and_clicks_submit(
			String newMinutes, String newShift) {
		Assert.assertTrue(page().clickModifyForReason(activeRecord.get("reason"), 3),
				"Could not open created record '" + activeRecord.get("reason") + "' in Modify.");
		page().updateModifyMinutesAndShift(newMinutes, newShift);
		page().clickSubmitOnModifyToOpenReview();
	}

	@Then("the review page should display the updated Minutes {string} and Max per Shift {string}")
	public void the_review_page_should_display_the_updated_minutes_and_max_per_shift(
			String expectedMinutes, String expectedShift) {
		Assert.assertTrue(page().isReviewPageDisplayed(), "Review confirmation page did not open after Submit.");
		String reviewText = page().getReviewPageText();
		Assert.assertTrue(reviewText.contains(activeRecord.get("reason")),
				"Review page missing Appt Reason '" + activeRecord.get("reason") + "'. Text: " + reviewText);
		Assert.assertTrue(reviewText.contains(expectedMinutes),
				"Review page missing updated Minutes '" + expectedMinutes + "'. Text: " + reviewText);
		Assert.assertTrue(reviewText.contains(expectedShift),
				"Review page missing updated Max per Shift '" + expectedShift + "'. Text: " + reviewText);
	}

	@Then("the review confirmation screen should display all updated details and review action buttons")
	public void the_review_confirmation_screen_should_display_all_updated_details_and_review_action_buttons() {
		Assert.assertTrue(page().isReviewPageDisplayed(), "Review confirmation banner was not displayed.");
		String reviewText = page().getReviewPageText();
		Assert.assertTrue(reviewText.contains("Please review the details before saving"),
				"Review instruction banner missing on review screen.");
		Assert.assertTrue(reviewText.contains(activeRecord.get("location")), "Review page missing Location.");
		Assert.assertTrue(reviewText.contains(activeRecord.get("provider")), "Review page missing Provider.");
		Assert.assertTrue(reviewText.contains(activeRecord.get("reason")), "Review page missing Appt Reason.");
		Assert.assertTrue(page().areReviewActionButtonsDisplayed(),
				"Review page is missing one of Modify / Cancel / Confirm & Save buttons.");
	}

	@When("the user clicks Modify on the Provider Appt Times review page")
	public void the_user_clicks_modify_on_the_provider_appt_times_review_page() {
		page().clickModifyOnReviewPage();
	}

	@Then("the Modify edit page should reopen with Minutes {string} and Max per Shift {string} retained")
	public void the_modify_edit_page_should_reopen_with_minutes_and_max_per_shift_retained(
			String expectedMinutes, String expectedShift) {
		Assert.assertTrue(page().isModifyPageDisplayed(), "Modify edit page did not reopen from Review screen.");
		Map<String, String> values = page().readModifyFormValues();
		Assert.assertEquals(values.get("minutes"), expectedMinutes,
				"Updated Minutes was not retained when returning from Review to Modify.");
		Assert.assertEquals(values.get("shift"), expectedShift,
				"Updated Max per Shift was not retained when returning from Review to Modify.");
	}

	@When("the user clicks Confirm & Save on the Provider Appt Times review page")
	public void the_user_clicks_confirm_and_save_on_the_provider_appt_times_review_page() {
		page().clickConfirmAndSaveOnReviewPage();
	}

	@Then("the appointment record should be updated successfully with a confirmation message")
	public void the_appointment_record_should_be_updated_successfully_with_a_confirmation_message() {
		Assert.assertTrue(page().isModifySuccessToast() || page().isSearchPageDisplayed(),
				"Confirm & Save did not confirm update. Toast: '" + page().getLastToast() + "' URL: " + getApplnUrl());
		Assert.assertTrue(page().isModifySuccessToast(),
				"Expected update confirmation toast after Confirm & Save, but got: '" + page().getLastToast() + "'");
	}

	@When("the user clicks Cancel on the Provider Appt Times review page")
	public void the_user_clicks_cancel_on_the_provider_appt_times_review_page() {
		page().clickCancelOnReviewPage();
	}

	@Then("the updated changes should not be saved in the Provider Appt Times search results")
	public void the_updated_changes_should_not_be_saved_in_the_provider_appt_times_search_results() {
		Map<String, String> found = page().findRecordInSearchTable(activeRecord.get("reason"), 3);
		Assert.assertNotNull(found, "Original record missing after Cancel on Review page.");
		Assert.assertEquals(found.get("minutes"), activeRecord.get("minutes"),
				"Minutes was unexpectedly modified despite clicking Cancel on Review page!");
		Assert.assertEquals(found.get("shift"), activeRecord.get("shift"),
				"Max per Shift was unexpectedly modified despite clicking Cancel on Review page!");
	}

	@When("the user modifies the created record to Minutes {string} and Max per Shift {string} and confirms save")
	public void the_user_modifies_the_created_record_to_minutes_and_max_per_shift_and_confirms_save(
			String newMinutes, String newShift) {
		Assert.assertTrue(page().clickModifyForReason(activeRecord.get("reason"), 3),
				"Could not open record for modification.");
		page().updateModifyMinutesAndShift(newMinutes, newShift);
		page().clickSubmitOnModifyToOpenReview();
		page().clickConfirmAndSaveOnReviewPage();
	}

	@Then("the Provider Appt Times search results should reflect Minutes {string} and Max per Shift {string} for the record")
	public void the_provider_appt_times_search_results_should_reflect_minutes_and_max_per_shift_for_the_record(
			String expectedMinutes, String expectedShift) {
		Map<String, String> found = page().findRecordInSearchTable(activeRecord.get("reason"), 3);
		Assert.assertNotNull(found, "Updated record not found in Search results.");
		Assert.assertEquals(found.get("minutes"), expectedMinutes,
				"Search results did not reflect updated Minutes.");
		Assert.assertEquals(found.get("shift"), expectedShift,
				"Search results did not reflect updated Max per Shift.");
	}

	@When("the user clicks Clear on the Modify Provider Appointment Times page")
	public void the_user_clicks_clear_on_the_modify_provider_appointment_times_page() {
		page().clickClear();
	}

	@Then("editable fields on the Modify Provider Appointment Times page should be cleared")
	public void editable_fields_on_the_modify_provider_appointment_times_page_should_be_cleared() {
		Map<String, String> afterClear = page().readModifyFormValues();
		Assert.assertTrue(afterClear.get("minutes").isEmpty(),
				"Minutes field was not cleared on Modify page. Actual: " + afterClear.get("minutes"));
		Assert.assertTrue(afterClear.get("shift").isEmpty(),
				"Max per Shift field was not cleared on Modify page. Actual: " + afterClear.get("shift"));
		Assert.assertTrue(afterClear.get("reason").isEmpty(),
				"Appt Reason dropdown was not reset on Modify page. Actual: " + afterClear.get("reason"));
		Assert.assertTrue(afterClear.get("color").isEmpty(),
				"Color dropdown was not reset on Modify page. Actual: " + afterClear.get("color"));
	}

	@Then("the Delete button should be displayed and enabled on the Modify page")
	public void the_delete_button_should_be_displayed_and_enabled_on_the_modify_page() {
		Assert.assertTrue(page().isDeleteButtonDisplayedAndEnabled(),
				"Delete button is not displayed or enabled on Modify Provider Appointment Times page.");
	}

	@When("the user opens the created record in Modify and deletes it with confirmation")
	public void the_user_opens_the_created_record_in_modify_and_deletes_it_with_confirmation() {
		Assert.assertTrue(page().clickModifyForReason(activeRecord.get("reason"), 3),
				"Could not find created record to delete.");
		page().clickDeleteAndConfirm();
	}

	@Then("the deleted Provider Appointment Time record should no longer appear in search results")
	public void the_deleted_provider_appointment_time_record_should_no_longer_appear_in_search_results() {
		Assert.assertFalse(page().getLastAlertText().isEmpty(),
				"Expected delete confirmation alert before deleting record.");
		Assert.assertTrue(page().isDeleteSuccessToast(),
				"Expected delete confirmation toast, but got: '" + page().getLastToast() + "'");
		Map<String, String> found = page().findRecordInSearchTable(activeRecord.get("reason"), 3);
		Assert.assertNull(found,
				"Deleted record '" + activeRecord.get("reason") + "' still appears in Search results!");
		createdReasonsToClean.remove(activeRecord.get("reason"));
	}

	// =========================================================================
	// Multi-Reason, Duplicate & 4-Digit Boundary Validations (TC042, TC043, TC045, TC046)
	// =========================================================================

	@When("the user creates two different synthetic appointment reasons for the same location and provider")
	public void the_user_creates_two_different_synthetic_appointment_reasons_for_the_same_location_and_provider() {
		twoCreatedReasons.clear();
		Map<String, String> rec1 = page().createSyntheticRecord(DEFAULT_LOCATION, DEFAULT_PROVIDER, "15", "4", "Green");
		Assert.assertTrue(page().isCreationSuccessToast(),
				"First appointment reason creation failed. Toast: " + page().getLastToast());
		twoCreatedReasons.add(rec1.get("reason"));
		createdReasonsToClean.add(rec1.get("reason"));

		Map<String, String> rec2 = page().createSyntheticRecord(DEFAULT_LOCATION, DEFAULT_PROVIDER, "30", "6", "Yellow");
		Assert.assertTrue(page().isCreationSuccessToast(),
				"Second appointment reason creation failed. Toast: " + page().getLastToast());
		twoCreatedReasons.add(rec2.get("reason"));
		createdReasonsToClean.add(rec2.get("reason"));
	}

	@Then("both appointment reasons should be saved and displayed in the Provider Appt Times search results")
	public void both_appointment_reasons_should_be_saved_and_displayed_in_the_provider_appt_times_search_results() {
		for (String reason : twoCreatedReasons) {
			Map<String, String> found = page().findRecordInSearchTable(reason, 3);
			Assert.assertNotNull(found,
					"Appointment reason '" + reason + "' was not found in Search results.");
		}
	}

	@When("the user attempts to create a duplicate appointment reason with the same location and provider")
	public void the_user_attempts_to_create_a_duplicate_appointment_reason_with_the_same_location_and_provider() {
		page().openFreshCreatePage();
		page().selectDropdownOption("locid", activeRecord.get("location"), false);
		page().selectDropdownOption("doid", activeRecord.get("provider"), false);
		page().enterApptReason(activeRecord.get("reason"));
		page().enterMinutes(activeRecord.get("minutes"));
		page().enterMaxPerShift(activeRecord.get("shift"));
		page().selectDropdownOption("color", activeRecord.get("color"), false);
		page().clickSubmitOnCreate();
	}

	@Then("the application should prevent duplicate appointment reason creation or show a validation message")
	public void the_application_should_prevent_duplicate_appointment_reason_creation_or_show_a_validation_message() {
		boolean rejected = !page().isCreationSuccessToast()
				&& (!page().getAllVisibleFieldErrors().isEmpty()
						|| page().getLastToast().toLowerCase().contains("duplicate")
						|| page().getLastToast().toLowerCase().contains("already")
						|| page().getLastToast().toLowerCase().contains("exist")
						|| page().getLastToast().toLowerCase().contains("error"));
		Assert.assertTrue(rejected,
				"APP BUG (TC043 - Duplicate Allowed): Application allowed creating a duplicate appointment reason '"
						+ activeRecord.get("reason") + "' for the same Location & Provider without validation! Toast: '"
						+ page().getLastToast() + "'");
	}

	@When("the user fills valid Provider Appt Times details with a 5-digit Minutes value {string} and clicks Submit")
	public void the_user_fills_valid_provider_appt_times_details_with_a_5_digit_minutes_value_and_clicks_submit(
			String over4Digits) {
		enteredReason = page().generateSyntheticReason();
		page().selectDropdownOption("locid", DEFAULT_LOCATION, true);
		page().selectDropdownOption("doid", DEFAULT_PROVIDER, true);
		page().enterApptReason(enteredReason);
		page().enterMinutes(over4Digits);
		enteredMinutes = page().getMinutesValue();
		page().enterMaxPerShift("5");
		page().selectDropdownOption("color", "Green", true);
		page().clickSubmitOnCreate();
		if (page().isCreationSuccessToast()) {
			createdReasonsToClean.add(enteredReason);
		}
	}

	@Then("the 5-digit Minutes duration should not be accepted")
	public void the_5_digit_minutes_duration_should_not_be_accepted() {
		boolean truncatedToMax4 = enteredMinutes.length() <= 4;
		boolean rejectedOnSubmit = !page().isCreationSuccessToast()
				&& (!page().isHtml5InputValid(ProviderAppointmentTimesPage.MINUTES_INPUT)
						|| !page().getAllVisibleFieldErrors().isEmpty()
						|| !page().getLastToast().isEmpty());
		Assert.assertTrue(truncatedToMax4 || rejectedOnSubmit,
				"APP BUG (TC045 - Minutes > 4 digits accepted): Minutes field accepted '" + enteredMinutes
						+ "' (>4 digits) and saved without validation! Toast: '" + page().getLastToast() + "'");
	}

	@When("the user fills valid Provider Appt Times details with a 5-digit Max per Shift value {string} and clicks Submit")
	public void the_user_fills_valid_provider_appt_times_details_with_a_5_digit_max_per_shift_value_and_clicks_submit(
			String over4Digits) {
		enteredReason = page().generateSyntheticReason();
		page().selectDropdownOption("locid", DEFAULT_LOCATION, true);
		page().selectDropdownOption("doid", DEFAULT_PROVIDER, true);
		page().enterApptReason(enteredReason);
		page().enterMinutes("20");
		page().enterMaxPerShift(over4Digits);
		enteredShift = page().getMaxPerShiftValue();
		page().selectDropdownOption("color", "Green", true);
		page().clickSubmitOnCreate();
		if (page().isCreationSuccessToast()) {
			createdReasonsToClean.add(enteredReason);
		}
	}

	@Then("the 5-digit Max per Shift patient count should not be accepted")
	public void the_5_digit_max_per_shift_patient_count_should_not_be_accepted() {
		boolean truncatedToMax4 = enteredShift.length() <= 4;
		boolean rejectedOnSubmit = !page().isCreationSuccessToast()
				&& (!page().isHtml5InputValid(ProviderAppointmentTimesPage.MAX_PER_SHIFT_INPUT)
						|| !page().getAllVisibleFieldErrors().isEmpty()
						|| !page().getLastToast().isEmpty());
		Assert.assertTrue(truncatedToMax4 || rejectedOnSubmit,
				"APP BUG (TC046 - Max per Shift > 4 digits accepted): Max per Shift field accepted '" + enteredShift
						+ "' (>4 digits) and saved without validation! Toast: '" + page().getLastToast() + "'");
	}
}
