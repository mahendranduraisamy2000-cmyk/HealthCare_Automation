package com.egypt.step;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.testng.Assert;

import com.egypt.page.PhysicianLeaveDetailsPage;
import com.egypt.utills.BaseClass;

import io.cucumber.datatable.DataTable;
import io.cucumber.java.After;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

/**
 * Step definitions for Physician Leave Details (@PhysicianLeaveDetails: TC001 - TC048).
 * Thread-safe for parallel execution via BaseClass.getDriver() and isolated future date windows.
 */
public class TC028_PhysicianLeaveDetails_StepDefination extends BaseClass {

	private static final String DEFAULT_PHYSICIAN = "Yasmeen al";
	private static final String PAGINATION_PHYSICIAN = "Karan Appi";

	private PhysicianLeaveDetailsPage pldPage;

	// Scenario-scoped state (thread-safe per Cucumber scenario instance)
	private final List<String[]> leavesToCleanup = new ArrayList<>(); // [physician, reason, fromDate]
	private final Map<String, String> activeLeave = new LinkedHashMap<>();
	private List<String> lastDropdownOptions = new ArrayList<>();
	private List<String> firstPhysicianRows = new ArrayList<>();
	private String firstPhysicianName = "";
	private String secondPhysicianName = "";
	private String selectedPickerValue = "";
	private String enteredReason = "";
	private String enteredRemarks = "";
	private String updatedReason = "";
	private String updatedRemarks = "";
	private String updatedFromDateStr = "";
	private String updatedToDateStr = "";
	private String updatedFromHr = "";
	private String updatedFromMin = "";
	private String updatedToHr = "";
	private String updatedToMin = "";
	private String activeLocation = "";
	private String activePageBeforePagination = "";
	private List<String> firstPageRowsSnapshot = new ArrayList<>();
	private String over128EnteredValue = "";

	private PhysicianLeaveDetailsPage page() {
		if (pldPage == null) {
			pldPage = new PhysicianLeaveDetailsPage(getDriver());
		}
		return pldPage;
	}

	private void trackForCleanup(String physician, String reason, String fromDate) {
		leavesToCleanup.add(new String[] { physician, reason == null ? "" : reason, fromDate == null ? "" : fromDate });
	}

	/**
	 * Runs BEFORE Hooks.closeBrowser() (default order 10000) to clean up any synthetic leave records
	 * created during the scenario even if an assertion fails.
	 */
	@After(value = "@PhysicianLeaveDetails", order = 20000)
	public void cleanupCreatedLeaves() {
		if (getDriver() != null && !leavesToCleanup.isEmpty()) {
			try {
				for (String[] item : new ArrayList<>(leavesToCleanup)) {
					page().deleteAllMatchingLeavesSafely(item[0], item[1], item[2]);
				}
			} catch (Exception ignored) {
			} finally {
				leavesToCleanup.clear();
			}
		}
	}

	// =========================================================================
	// Background & Search Page Navigation (TC001 - TC008, TC027)
	// =========================================================================

	@Given("the user is logged into the application for Physician Leave Details")
	public void the_user_is_logged_into_the_application_for_physician_leave_details() {
		if (getDriver() == null) {
			browserLaunch();
			maximizeWindow();
		}
		page().loginIfNeeded();
	}

	@When("the user navigates to Practice Details and clicks Physician Leave Detail")
	public void the_user_navigates_to_practice_details_and_clicks_physician_leave_detail() {
		page().navigateToPhysicianLeaveViaPracticeDetails();
	}

	@Then("the Physician Leave Details page should open without errors")
	public void the_physician_leave_details_page_should_open_without_errors() {
		Assert.assertTrue(page().isCreatePageDisplayed() || page().isSearchPageDisplayed(),
				"Physician Leave Details page did not open. URL: " + getApplnUrl());
		Assert.assertTrue(page().getAllVisibleFieldErrors().isEmpty(),
				"Unexpected validation errors on page load: " + page().getAllVisibleFieldErrors());
		if (page().isCreatePageDisplayed()) {
			page().clickBackToSearch();
		}
		Assert.assertTrue(page().isSearchPageDisplayed(),
				"Physician Leave Details search page did not open without errors. URL: " + getApplnUrl());
	}

	@Given("the user is on the Physician Leave Details search page")
	public void the_user_is_on_the_physician_leave_details_search_page() {
		page().openFreshSearchPage();
		Assert.assertTrue(page().isSearchPageDisplayed(),
				"Failed to open Physician Leave Details search page. URL: " + getApplnUrl());
	}

	@Then("the Create Leave button should be displayed on the Physician Leave Details search page")
	public void the_create_leave_button_should_be_displayed_on_the_physician_leave_details_search_page() {
		Assert.assertTrue(page().isCreateLeaveButtonDisplayed(),
				"Create Leave button is not displayed on Search Physician Leave Details page.");
	}

	@When("the user opens the Physician Leave Details search physician dropdown")
	public void the_user_opens_the_physician_leave_details_search_physician_dropdown() {
		lastDropdownOptions = page().openDropdownAndReadOptions("doid");
	}

	@Then("available physician names should be displayed in the Physician Leave Details dropdown")
	public void available_physician_names_should_be_displayed_in_the_physician_leave_details_dropdown() {
		Assert.assertFalse(lastDropdownOptions.isEmpty(),
				"Physician/Provider Name dropdown did not display any available physician names.");
	}

	@When("the user selects a physician with leave records on Physician Leave Details search")
	public void the_user_selects_a_physician_with_leave_records_on_physician_leave_details_search() {
		String chosen = page().selectPhysicianOnSearch(PAGINATION_PHYSICIAN);
		Assert.assertFalse(chosen.isEmpty(), "Failed to select physician on Search Physician Leave Details.");
	}

	@Then("leave records related to the selected physician should be displayed")
	public void leave_records_related_to_the_selected_physician_should_be_displayed() {
		Assert.assertTrue(page().getSearchRowCount() > 0,
				"Expected leave records to be displayed for selected physician, but found 0 rows.");
	}

	@When("the user selects a physician and clicks Physician\\/Provider Profile")
	public void the_user_selects_a_physician_and_clicks_physician_provider_profile() {
		page().selectPhysicianOnSearch(PAGINATION_PHYSICIAN);
		page().clickProfileButton();
	}

	@Then("the selected physician profile page should open successfully")
	public void the_selected_physician_profile_page_should_open_successfully() {
		Assert.assertTrue(page().isProfilePageDisplayed(),
				"Selected Physician/Provider Profile page did not open. URL: " + getApplnUrl());
	}

	@When("the user selects a physician and clicks Physician\\/Provider Working Hours")
	public void the_user_selects_a_physician_and_clicks_physician_provider_working_hours() {
		page().selectPhysicianOnSearch(PAGINATION_PHYSICIAN);
		page().clickWorkingHoursButton();
	}

	@Then("the selected physician working hours page should open successfully")
	public void the_selected_physician_working_hours_page_should_open_successfully() {
		Assert.assertTrue(page().isWorkingHoursPageDisplayed(),
				"Selected Physician/Provider Working Hours page did not open. URL: " + getApplnUrl());
	}

	@Then("the Physician Leave Details search table should display the expected columns")
	public void the_physician_leave_details_search_table_should_display_the_expected_columns(DataTable dataTable) {
		List<String> actualHeaders = page().getSearchTableHeaders();
		List<String> actualLower = new ArrayList<>();
		for (String h : actualHeaders) {
			actualLower.add(h.toLowerCase());
		}
		for (Map<String, String> row : dataTable.asMaps(String.class, String.class)) {
			String expected = row.get("Column Header").trim();
			Assert.assertTrue(actualLower.contains(expected.toLowerCase()),
					"Missing expected table column '" + expected + "'. Actual headers: " + actualHeaders);
		}
	}

	@When("the user clicks Create Leave on the Physician Leave Details search page")
	public void the_user_clicks_create_leave_on_the_physician_leave_details_search_page() {
		page().clickCreateLeaveButton();
	}

	@Then("the Create Physician Leave Details form should open successfully")
	public void the_create_physician_leave_details_form_should_open_successfully() {
		Assert.assertTrue(page().isCreatePageDisplayed(),
				"Create Physician Leave Details form did not open. URL: " + getApplnUrl());
	}

	// =========================================================================
	// Create Form Validations, Pickers & Submission (TC009 - TC027)
	// =========================================================================

	@Given("the user is on the Create Physician Leave Details page")
	public void the_user_is_on_the_create_physician_leave_details_page() {
		page().openFreshCreatePage();
		Assert.assertTrue(page().isCreatePageDisplayed(),
				"Failed to open Create Physician Leave Details page. URL: " + getApplnUrl());
	}

	@When("the user leaves Physician Name empty and submits Create Physician Leave")
	public void the_user_leaves_physician_name_empty_and_submits_create_physician_leave() {
		LocalDate start = page().allocateUniqueFutureStartDate();
		page().enterDateTime(PhysicianLeaveDetailsPage.LEAVE_FROM_INPUT,
				start.format(PhysicianLeaveDetailsPage.UI_DATE_FMT) + " 09:00 AM");
		page().enterDateTime(PhysicianLeaveDetailsPage.LEAVE_TO_INPUT,
				start.plusDays(1).format(PhysicianLeaveDetailsPage.UI_DATE_FMT) + " 05:00 PM");
		page().clickSubmitOnForm();
	}

	@Then("a mandatory validation message for Physician Name should be displayed")
	public void a_mandatory_validation_message_for_physician_name_should_be_displayed() {
		List<String> errors = page().getAllVisibleFieldErrors();
		boolean found = errors.stream().anyMatch(e -> e.toLowerCase().contains("physician"));
		Assert.assertTrue(found, "Expected mandatory Physician Name validation message, got: " + errors);
		Assert.assertFalse(page().isConfirmationPageDisplayed(),
				"Should not advance to Confirmation page when Physician Name is empty.");
	}

	@When("the user opens the Create Physician Leave physician dropdown")
	public void the_user_opens_the_create_physician_leave_physician_dropdown() {
		lastDropdownOptions = page().openDropdownAndReadOptions("doid");
	}

	@When("the user selects a physician, leaves Leave From Date empty, enters Leave To Date and clicks Submit")
	public void the_user_selects_physician_leaves_from_date_empty_enters_to_date_and_clicks_submit() {
		page().selectDropdownOption("doid", DEFAULT_PHYSICIAN, true);
		LocalDate start = page().allocateUniqueFutureStartDate();
		page().enterDateTime(PhysicianLeaveDetailsPage.LEAVE_TO_INPUT,
				start.format(PhysicianLeaveDetailsPage.UI_DATE_FMT) + " 05:00 PM");
		page().clickSubmitOnForm();
	}

	@Then("a mandatory validation message for Leave From Date should be displayed")
	public void a_mandatory_validation_message_for_leave_from_date_should_be_displayed() {
		List<String> errors = page().getAllVisibleFieldErrors();
		boolean found = errors.stream().anyMatch(e -> e.toLowerCase().contains("leave from"));
		Assert.assertTrue(found, "Expected mandatory Leave From Date validation message, got: " + errors);
		Assert.assertFalse(page().isConfirmationPageDisplayed(),
				"Should not advance to Confirmation page when Leave From Date is empty.");
	}

	@When("the user selects a physician, enters Leave From Date, leaves Leave To Date empty and clicks Submit")
	public void the_user_selects_physician_enters_from_date_leaves_to_date_empty_and_clicks_submit() {
		page().selectDropdownOption("doid", DEFAULT_PHYSICIAN, true);
		LocalDate start = page().allocateUniqueFutureStartDate();
		page().enterDateTime(PhysicianLeaveDetailsPage.LEAVE_FROM_INPUT,
				start.format(PhysicianLeaveDetailsPage.UI_DATE_FMT) + " 09:00 AM");
		page().clickSubmitOnForm();
	}

	@Then("a mandatory validation message for Leave To Date should be displayed")
	public void a_mandatory_validation_message_for_leave_to_date_should_be_displayed() {
		List<String> errors = page().getAllVisibleFieldErrors();
		boolean found = errors.stream().anyMatch(e -> e.toLowerCase().contains("leave to"));
		Assert.assertTrue(found, "Expected mandatory Leave To Date validation message, got: " + errors);
		Assert.assertFalse(page().isConfirmationPageDisplayed(),
				"Should not advance to Confirmation page when Leave To Date is empty.");
	}

	@When("the user opens the Leave From Date calendar picker")
	public void the_user_opens_the_leave_from_date_calendar_picker() {
		page().openDateTimePicker(PhysicianLeaveDetailsPage.LEAVE_FROM_INPUT);
	}

	@When("the user opens the Leave To Date calendar picker")
	public void the_user_opens_the_leave_to_date_calendar_picker() {
		page().openDateTimePicker(PhysicianLeaveDetailsPage.LEAVE_TO_INPUT);
	}

	@Then("the Physician Leave date and time picker popup should be displayed")
	public void the_physician_leave_date_and_time_picker_popup_should_be_displayed() {
		Assert.assertTrue(page().isDateTimePickerPopupVisible(),
				"Date and time picker popup did not open.");
	}

	@When("the user selects date, hour, minute and AM\\/PM from the Leave From Date picker and clicks OK")
	public void the_user_selects_date_hour_minute_and_ampm_from_the_leave_from_date_picker_and_clicks_ok() {
		selectedPickerValue = page().selectDateTimeViaPickerControls(
				PhysicianLeaveDetailsPage.LEAVE_FROM_INPUT, "10", "30", "AM");
	}

	@Then("the selected date and time should be displayed in the Leave From Date field")
	public void the_selected_date_and_time_should_be_displayed_in_the_leave_from_date_field() {
		Assert.assertFalse(selectedPickerValue.isEmpty(), "Leave From Date field remained empty after picker OK.");
		Assert.assertTrue(selectedPickerValue.contains("10:30 AM"),
				"Expected selected time '10:30 AM' in Leave From Date field, got: '" + selectedPickerValue + "'");
	}

	@When("the user enters a Leave From Date later than Leave To Date and clicks Submit")
	public void the_user_enters_a_leave_from_date_later_than_leave_to_date_and_clicks_submit() {
		LocalDate start = page().allocateUniqueFutureStartDate();
		page().selectDropdownOption("doid", DEFAULT_PHYSICIAN, true);
		page().enterDateTime(PhysicianLeaveDetailsPage.LEAVE_FROM_INPUT,
				start.plusDays(3).format(PhysicianLeaveDetailsPage.UI_DATE_FMT) + " 10:00 AM");
		page().enterDateTime(PhysicianLeaveDetailsPage.LEAVE_TO_INPUT,
				start.format(PhysicianLeaveDetailsPage.UI_DATE_FMT) + " 05:00 PM");
		page().clickSubmitOnForm();
	}

	@Then("a date range validation message should be displayed and the leave should not be saved")
	public void a_date_range_validation_message_should_be_displayed_and_the_leave_should_not_be_saved() {
		Assert.assertFalse(page().isConfirmationPageDisplayed(),
				"Invalid date/time range unexpectedly advanced to Confirmation page.");
		Assert.assertTrue(page().isErrorToastOrFieldErrorDisplayed(),
				"Expected date/time range validation error, got toast: '" + page().getLastToast()
						+ "', field errors: " + page().getAllVisibleFieldErrors());
	}

	@When("the user submits a same-day leave with Leave From Time earlier than Leave To Time")
	public void the_user_submits_a_same_day_leave_with_leave_from_time_earlier_than_leave_to_time() {
		LocalDate day = page().allocateUniqueFutureStartDate();
		String dateStr = day.format(PhysicianLeaveDetailsPage.UI_DATE_FMT);
		enteredReason = page().generateSyntheticLeaveReason();
		page().selectDropdownOption("doid", DEFAULT_PHYSICIAN, true);
		page().enterDateTime(PhysicianLeaveDetailsPage.LEAVE_FROM_INPUT, dateStr + " 09:00 AM");
		page().enterDateTime(PhysicianLeaveDetailsPage.LEAVE_TO_INPUT, dateStr + " 03:00 PM");
		page().enterReason(enteredReason);
		page().clickSubmitOnForm();
		trackForCleanup(DEFAULT_PHYSICIAN, enteredReason, dateStr);
	}

	@When("the user submits a multi-day Physician Leave with unique DataFaker details")
	public void the_user_submits_a_multi_day_physician_leave_with_unique_datafaker_details(DataTable dataTable) {
		Map<String, String> row = dataTable.asMaps(String.class, String.class).get(0);
		int durationDays = Integer.parseInt(row.get("DurationDays").trim());
		String fromTime = row.get("FromTime").trim();
		String toTime = row.get("ToTime").trim();

		LocalDate start = page().allocateUniqueFutureStartDate();
		LocalDate end = start.plusDays(durationDays);
		enteredReason = page().generateSyntheticLeaveReason();
		enteredRemarks = page().generateSyntheticRemarks();

		page().selectDropdownOption("doid", DEFAULT_PHYSICIAN, true);
		page().enterDateTime(PhysicianLeaveDetailsPage.LEAVE_FROM_INPUT,
				start.format(PhysicianLeaveDetailsPage.UI_DATE_FMT) + " " + fromTime);
		page().enterDateTime(PhysicianLeaveDetailsPage.LEAVE_TO_INPUT,
				end.format(PhysicianLeaveDetailsPage.UI_DATE_FMT) + " " + toTime);
		page().enterReason(enteredReason);
		page().enterRemarks(enteredRemarks);
		page().clickSubmitOnForm();
		trackForCleanup(DEFAULT_PHYSICIAN, enteredReason, start.format(PhysicianLeaveDetailsPage.UI_DATE_FMT));
	}

	@Then("the leave confirmation page should open and final save should succeed")
	public void the_leave_confirmation_page_should_open_and_final_save_should_succeed() {
		Assert.assertTrue(page().isConfirmationPageDisplayed(),
				"Confirmation page did not open. Toast: '" + page().getLastToast()
						+ "', errors: " + page().getAllVisibleFieldErrors());
		page().clickFinalSubmitOnConfirmation();
		Assert.assertTrue(page().isSaveSuccessToast(),
				"Expected leave saved confirmation toast, got: '" + page().getLastToast() + "'");
	}

	@When("the user enters a synthetic Reason For Leave text")
	public void the_user_enters_a_synthetic_reason_for_leave_text() {
		enteredReason = page().generateSyntheticLeaveReason();
		page().enterReason(enteredReason);
	}

	@Then("the entered Reason For Leave should be displayed accurately")
	public void the_entered_reason_for_leave_should_be_displayed_accurately() {
		Assert.assertEquals(page().getInputValue(PhysicianLeaveDetailsPage.REASON_TEXTAREA), enteredReason,
				"Reason For Leave textarea did not retain the entered synthetic text.");
	}

	@When("the user enters synthetic Remarks text on Create Physician Leave")
	public void the_user_enters_synthetic_remarks_text_on_create_physician_leave() {
		enteredRemarks = page().generateSyntheticRemarks();
		page().enterRemarks(enteredRemarks);
	}

	@Then("the entered Remarks text should be displayed accurately")
	public void the_entered_remarks_text_should_be_displayed_accurately() {
		Assert.assertEquals(page().getInputValue(PhysicianLeaveDetailsPage.REMARKS_TEXTAREA), enteredRemarks,
				"Remarks textarea did not retain the entered synthetic text.");
	}

	@When("the user submits valid Physician Leave dates with Reason and Remarks left empty")
	public void the_user_submits_valid_physician_leave_dates_with_reason_and_remarks_left_empty() {
		LocalDate start = page().allocateUniqueFutureStartDate();
		LocalDate end = start.plusDays(1);
		String startStr = start.format(PhysicianLeaveDetailsPage.UI_DATE_FMT);
		page().selectDropdownOption("doid", DEFAULT_PHYSICIAN, true);
		page().enterDateTime(PhysicianLeaveDetailsPage.LEAVE_FROM_INPUT, startStr + " 09:00 AM");
		page().enterDateTime(PhysicianLeaveDetailsPage.LEAVE_TO_INPUT,
				end.format(PhysicianLeaveDetailsPage.UI_DATE_FMT) + " 04:00 PM");
		page().enterReason("");
		page().enterRemarks("");
		page().clickSubmitOnForm();
		trackForCleanup(DEFAULT_PHYSICIAN, "", startStr);
	}

	@When("the user enters complete synthetic Physician Leave details and clicks Submit to review")
	public void the_user_enters_complete_synthetic_physician_leave_details_and_clicks_submit_to_review() {
		LocalDate start = page().allocateUniqueFutureStartDate();
		LocalDate end = start.plusDays(2);
		String fromDateStr = start.format(PhysicianLeaveDetailsPage.UI_DATE_FMT);
		String toDateStr = end.format(PhysicianLeaveDetailsPage.UI_DATE_FMT);
		enteredReason = page().generateSyntheticLeaveReason();
		enteredRemarks = page().generateSyntheticRemarks();

		String chosenDoc = page().selectDropdownOption("doid", DEFAULT_PHYSICIAN, true);
		page().enterDateTime(PhysicianLeaveDetailsPage.LEAVE_FROM_INPUT, fromDateStr + " 09:00 AM");
		page().enterDateTime(PhysicianLeaveDetailsPage.LEAVE_TO_INPUT, toDateStr + " 05:00 PM");
		page().enterReason(enteredReason);
		page().enterRemarks(enteredRemarks);
		page().clickSubmitOnForm();

		activeLeave.clear();
		activeLeave.put("physician", chosenDoc);
		activeLeave.put("fromDate", fromDateStr);
		activeLeave.put("toDate", toDateStr);
		activeLeave.put("reason", enteredReason);
		activeLeave.put("remarks", enteredRemarks);
	}

	@Then("the Physician Leave confirmation page should display the physician, dates, times, reason and remarks")
	public void the_physician_leave_confirmation_page_should_display_all_details() {
		Assert.assertTrue(page().isConfirmationPageDisplayed(),
				"Confirm Physician Leave Details page did not open.");
		String text = page().getMainPageText();
		Assert.assertTrue(text.toLowerCase().contains(activeLeave.get("physician").toLowerCase()),
				"Confirmation page missing physician '" + activeLeave.get("physician") + "'. Text: " + text);
		Assert.assertTrue(text.contains(activeLeave.get("fromDate")),
				"Confirmation page missing Leave From Date '" + activeLeave.get("fromDate") + "'.");
		Assert.assertTrue(text.contains(activeLeave.get("toDate")),
				"Confirmation page missing Leave To Date '" + activeLeave.get("toDate") + "'.");
		Assert.assertTrue(text.contains("09 : 00 AM") || text.contains("09:00 AM"),
				"Confirmation page missing Leave From Time.");
		Assert.assertTrue(text.contains("05 : 00 PM") || text.contains("05:00 PM"),
				"Confirmation page missing Leave To Time.");

		List<String> taVals = page().getConfirmationTextareaValues();
		Assert.assertTrue(taVals.contains(activeLeave.get("reason")),
				"Confirmation page missing Reason For Leave '" + activeLeave.get("reason") + "'. Textareas: " + taVals);
		Assert.assertTrue(taVals.contains(activeLeave.get("remarks")),
				"Confirmation page missing Remarks '" + activeLeave.get("remarks") + "'. Textareas: " + taVals);
	}

	@When("the user clicks Modify on the Physician Leave confirmation page")
	public void the_user_clicks_modify_on_the_physician_leave_confirmation_page() {
		page().clickModifyOnConfirmation();
	}

	@Then("the Create Physician Leave form should reopen with the entered details retained")
	public void the_create_physician_leave_form_should_reopen_with_the_entered_details_retained() {
		Assert.assertTrue(page().isCreatePageDisplayed(),
				"Create Physician Leave form did not reopen after clicking Modify on Confirmation page.");
		Assert.assertEquals(page().getInputValue(PhysicianLeaveDetailsPage.REASON_TEXTAREA), activeLeave.get("reason"),
				"Reason For Leave was not retained when returning from Confirmation page.");
		Assert.assertEquals(page().getInputValue(PhysicianLeaveDetailsPage.REMARKS_TEXTAREA), activeLeave.get("remarks"),
				"Remarks was not retained when returning from Confirmation page.");
		Assert.assertTrue(page().getInputValue(PhysicianLeaveDetailsPage.LEAVE_FROM_INPUT)
				.contains(activeLeave.get("fromDate")),
				"Leave From Date was not retained when returning from Confirmation page.");
	}

	@When("the user clicks final Submit on the Physician Leave confirmation page")
	public void the_user_clicks_final_submit_on_the_physician_leave_confirmation_page() {
		trackForCleanup(DEFAULT_PHYSICIAN, activeLeave.get("reason"), activeLeave.get("fromDate"));
		page().clickFinalSubmitOnConfirmation();
	}

	@Then("a leave saved confirmation message should be displayed")
	public void a_leave_saved_confirmation_message_should_be_displayed() {
		Assert.assertTrue(page().isSaveSuccessToast(),
				"Expected 'Your Information has been saved.' confirmation message, got: '" + page().getLastToast() + "'");
	}

	@When("the user populates all Create Physician Leave fields and clicks Clear")
	public void the_user_populates_all_create_physician_leave_fields_and_clicks_clear() {
		LocalDate start = page().allocateUniqueFutureStartDate();
		page().selectDropdownOption("doid", DEFAULT_PHYSICIAN, true);
		page().enterDateTime(PhysicianLeaveDetailsPage.LEAVE_FROM_INPUT,
				start.format(PhysicianLeaveDetailsPage.UI_DATE_FMT) + " 09:00 AM");
		page().enterDateTime(PhysicianLeaveDetailsPage.LEAVE_TO_INPUT,
				start.plusDays(1).format(PhysicianLeaveDetailsPage.UI_DATE_FMT) + " 05:00 PM");
		page().enterReason(page().generateSyntheticLeaveReason());
		page().enterRemarks(page().generateSyntheticRemarks());
		page().clickClear();
	}

	@Then("all entered values on Create Physician Leave should be cleared")
	public void all_entered_values_on_create_physician_leave_should_be_cleared() {
		Assert.assertTrue(page().getInputValue(PhysicianLeaveDetailsPage.LEAVE_FROM_INPUT).isEmpty(),
				"Leave From Date was not cleared.");
		Assert.assertTrue(page().getInputValue(PhysicianLeaveDetailsPage.LEAVE_TO_INPUT).isEmpty(),
				"Leave To Date was not cleared.");
		Assert.assertTrue(page().getInputValue(PhysicianLeaveDetailsPage.REASON_TEXTAREA).isEmpty(),
				"Reason For Leave was not cleared.");
		Assert.assertTrue(page().getInputValue(PhysicianLeaveDetailsPage.REMARKS_TEXTAREA).isEmpty(),
				"Remarks was not cleared.");
	}

	@When("the user populates Create Physician Leave fields and clicks Cancel")
	public void the_user_populates_create_physician_leave_fields_and_clicks_cancel() {
		LocalDate start = page().allocateUniqueFutureStartDate();
		enteredReason = page().generateSyntheticLeaveReason();
		page().selectDropdownOption("doid", DEFAULT_PHYSICIAN, true);
		page().enterDateTime(PhysicianLeaveDetailsPage.LEAVE_FROM_INPUT,
				start.format(PhysicianLeaveDetailsPage.UI_DATE_FMT) + " 09:00 AM");
		page().enterDateTime(PhysicianLeaveDetailsPage.LEAVE_TO_INPUT,
				start.plusDays(1).format(PhysicianLeaveDetailsPage.UI_DATE_FMT) + " 05:00 PM");
		page().enterReason(enteredReason);
		page().clickCancelOnCreate();
	}

	@Then("the user should exit Create Physician Leave and the leave record should not be saved")
	public void the_user_should_exit_create_physician_leave_and_the_leave_record_should_not_be_saved() {
		Assert.assertFalse(page().isCreatePageDisplayed(),
				"Cancel did not exit Create Physician Leave page. URL: " + getApplnUrl());
		Map<String, String> found = page().findLeaveRecordInSearch(DEFAULT_PHYSICIAN, enteredReason, null, null, 3);
		Assert.assertNull(found, "Cancelled leave record '" + enteredReason + "' was unexpectedly saved!");
	}

	@When("the user clicks Back to Search on Create Physician Leave Details")
	public void the_user_clicks_back_to_search_on_create_physician_leave_details() {
		page().clickBackToSearch();
	}

	@Then("the Physician Leave Details search page should be displayed")
	public void the_physician_leave_details_search_page_should_be_displayed() {
		Assert.assertTrue(page().isSearchPageDisplayed(),
				"Search Physician Leave Details page was not displayed. URL: " + getApplnUrl());
	}

	// =========================================================================
	// Modify, Update, Clear & Delete Flows (TC028 - TC038, TC047 - TC048)
	// =========================================================================

	@Given("the user creates a synthetic Physician Leave record")
	public void the_user_creates_a_synthetic_physician_leave_record() {
		LocalDate start = page().allocateUniqueFutureStartDate();
		LocalDate end = start.plusDays(2);
		String reason = page().generateSyntheticLeaveReason();
		String remarks = page().generateSyntheticRemarks();

		activeLeave.clear();
		activeLeave.putAll(page().createSyntheticLeaveRecord(
				DEFAULT_PHYSICIAN, start, end, "09:00 AM", "05:00 PM", reason, remarks));
		Assert.assertTrue(page().isSaveSuccessToast(),
				"Failed to seed synthetic Physician Leave record. Toast: '" + page().getLastToast() + "'");
		trackForCleanup(DEFAULT_PHYSICIAN, reason, activeLeave.get("fromDate"));
	}

	@When("the user opens the created Physician Leave record in Modify from Search")
	public void the_user_opens_the_created_physician_leave_record_in_modify_from_search() {
		Map<String, String> opened = page().openModifyForLeaveRecord(
				DEFAULT_PHYSICIAN, activeLeave.get("reason"), activeLeave.get("fromDate"), null, 5);
		Assert.assertNotNull(opened,
				"Could not find created leave record '" + activeLeave.get("reason") + "' on Search page.");
		activeLocation = opened.get("location");
	}

	@Then("the Modify Physician Leave Details page should open for the selected record")
	public void the_modify_physician_leave_details_page_should_open_for_the_selected_record() {
		Assert.assertTrue(page().isModifyPageDisplayed(),
				"Modify Physician Leave Details page did not open. URL: " + getApplnUrl());
	}

	@Then("existing Physician Leave details should be populated accurately on the Modify page")
	public void existing_physician_leave_details_should_be_populated_accurately_on_the_modify_page() {
		Map<String, String> vals = page().readModifyPageValues();
		Assert.assertEquals(vals.get("fromDate"), activeLeave.get("fromDate"), "Leave From Date mismatch in Modify.");
		Assert.assertEquals(vals.get("toDate"), activeLeave.get("toDate"), "Leave To Date mismatch in Modify.");
		Assert.assertEquals(vals.get("fromHr"), "09", "Leave From Hour mismatch in Modify.");
		Assert.assertEquals(vals.get("toHr"), "05", "Leave To Hour mismatch in Modify.");
		Assert.assertEquals(vals.get("reason"), activeLeave.get("reason"), "Reason For Leave mismatch in Modify.");
		Assert.assertEquals(vals.get("remarks"), activeLeave.get("remarks"), "Remarks mismatch in Modify.");
		Assert.assertTrue(vals.get("pageText").toLowerCase().contains(activeLocation.toLowerCase()),
				"Location '" + activeLocation + "' not displayed on Modify page.");
	}

	@When("the user updates the leave dates on Modify Physician Leave and clicks Submit")
	public void the_user_updates_the_leave_dates_on_modify_physician_leave_and_clicks_submit() {
		the_user_opens_the_created_physician_leave_record_in_modify_from_search();
		LocalDate origFrom = LocalDate.parse(activeLeave.get("fromDate"), PhysicianLeaveDetailsPage.UI_DATE_FMT);
		updatedFromDateStr = origFrom.plusDays(1).format(PhysicianLeaveDetailsPage.UI_DATE_FMT);
		updatedToDateStr = origFrom.plusDays(3).format(PhysicianLeaveDetailsPage.UI_DATE_FMT);
		page().updateModifyDates(updatedFromDateStr, updatedToDateStr);
		page().clickSubmitOnForm();
	}

	@Then("the Modify confirmation page should display the updated leave dates")
	public void the_modify_confirmation_page_should_display_the_updated_leave_dates() {
		Assert.assertTrue(page().isConfirmationPageDisplayed(),
				"Modify confirmation page did not open after updating dates. Toast: " + page().getLastToast());
		String text = page().getMainPageText();
		Assert.assertTrue(text.contains(updatedFromDateStr),
				"Modify confirmation missing updated From Date '" + updatedFromDateStr + "'. Text: " + text);
		Assert.assertTrue(text.contains(updatedToDateStr),
				"Modify confirmation missing updated To Date '" + updatedToDateStr + "'. Text: " + text);
	}

	@When("the user updates the leave times on Modify Physician Leave and clicks Submit")
	public void the_user_updates_the_leave_times_on_modify_physician_leave_and_clicks_submit() {
		the_user_opens_the_created_physician_leave_record_in_modify_from_search();
		updatedFromHr = "10";
		updatedFromMin = "15";
		updatedToHr = "04";
		updatedToMin = "30";
		page().updateModifyTimes(updatedFromHr, updatedFromMin, updatedToHr, updatedToMin);
		page().clickSubmitOnForm();
	}

	@Then("the Modify confirmation page should display the updated leave times")
	public void the_modify_confirmation_page_should_display_the_updated_leave_times() {
		Assert.assertTrue(page().isConfirmationPageDisplayed(),
				"Modify confirmation page did not open after updating times. Toast: " + page().getLastToast());
		String text = page().getMainPageText();
		Assert.assertTrue(text.contains(updatedFromHr + " : " + updatedFromMin)
				|| text.contains(updatedFromHr + ":" + updatedFromMin),
				"Modify confirmation missing updated From Time '10:15'. Text: " + text);
		Assert.assertTrue(text.contains(updatedToHr + " : " + updatedToMin)
				|| text.contains(updatedToHr + ":" + updatedToMin),
				"Modify confirmation missing updated To Time '04:30'. Text: " + text);
	}

	@When("the user updates Reason For Leave on Modify Physician Leave and confirms save")
	public void the_user_updates_reason_for_leave_on_modify_physician_leave_and_confirms_save() {
		the_user_opens_the_created_physician_leave_record_in_modify_from_search();
		updatedReason = page().generateSyntheticLeaveReason();
		page().enterReason(updatedReason);
		page().clickSubmitOnForm();
		Assert.assertTrue(page().isConfirmationPageDisplayed(), "Modify confirmation page did not open.");
		Assert.assertTrue(page().getConfirmationTextareaValues().contains(updatedReason),
				"Updated Reason For Leave not shown on Modify confirmation page.");
		trackForCleanup(DEFAULT_PHYSICIAN, updatedReason, activeLeave.get("fromDate"));
		page().clickFinalSubmitOnConfirmation();
	}

	@Then("the updated Reason For Leave should be confirmed and saved successfully")
	public void the_updated_reason_for_leave_should_be_confirmed_and_saved_successfully() {
		Assert.assertTrue(page().isSaveSuccessToast(),
				"Expected update confirmation toast after updating Reason, got: '" + page().getLastToast() + "'");
	}

	@When("the user updates Remarks on Modify Physician Leave and confirms save")
	public void the_user_updates_remarks_on_modify_physician_leave_and_confirms_save() {
		the_user_opens_the_created_physician_leave_record_in_modify_from_search();
		updatedRemarks = page().generateSyntheticRemarks();
		page().enterRemarks(updatedRemarks);
		page().clickSubmitOnForm();
		Assert.assertTrue(page().isConfirmationPageDisplayed(), "Modify confirmation page did not open.");
		Assert.assertTrue(page().getConfirmationTextareaValues().contains(updatedRemarks),
				"Updated Remarks not shown on Modify confirmation page.");
		page().clickFinalSubmitOnConfirmation();
	}

	@Then("the updated Remarks should be confirmed and saved successfully")
	public void the_updated_remarks_should_be_confirmed_and_saved_successfully() {
		Assert.assertTrue(page().isSaveSuccessToast(),
				"Expected update confirmation toast after updating Remarks, got: '" + page().getLastToast() + "'");
	}

	@When("the user modifies Reason For Leave and dates on the created leave record and confirms save")
	public void the_user_modifies_reason_and_dates_on_created_leave_record_and_confirms_save() {
		the_user_opens_the_created_physician_leave_record_in_modify_from_search();
		LocalDate origFrom = LocalDate.parse(activeLeave.get("fromDate"), PhysicianLeaveDetailsPage.UI_DATE_FMT);
		updatedFromDateStr = origFrom.plusDays(1).format(PhysicianLeaveDetailsPage.UI_DATE_FMT);
		updatedToDateStr = origFrom.plusDays(3).format(PhysicianLeaveDetailsPage.UI_DATE_FMT);
		updatedReason = page().generateSyntheticLeaveReason();

		page().updateModifyDates(updatedFromDateStr, updatedToDateStr);
		page().enterReason(updatedReason);
		page().clickSubmitOnForm();
		Assert.assertTrue(page().isConfirmationPageDisplayed(), "Modify confirmation page did not open.");
		trackForCleanup(DEFAULT_PHYSICIAN, updatedReason, updatedFromDateStr);
		page().clickFinalSubmitOnConfirmation();
		Assert.assertTrue(page().isSaveSuccessToast(),
				"Update confirmation toast missing. Actual: '" + page().getLastToast() + "'");
	}

	@Then("the Physician Leave search results should reflect the latest updated leave details")
	public void the_physician_leave_search_results_should_reflect_the_latest_updated_leave_details() {
		Map<String, String> found = page().findLeaveRecordInSearch(
				DEFAULT_PHYSICIAN, updatedReason, updatedFromDateStr, activeLocation, 5);
		Assert.assertNotNull(found,
				"Updated leave record '" + updatedReason + "' at location '" + activeLocation + "' not found in Search.");
		Assert.assertEquals(found.get("fromDate"), updatedFromDateStr, "Updated Leave From Date not reflected in Search.");
		Assert.assertEquals(found.get("toDate"), updatedToDateStr, "Updated Leave To Date not reflected in Search.");
		Assert.assertEquals(found.get("reason"), updatedReason, "Updated Reason not reflected in Search.");
	}

	@When("the user opens the created Physician Leave record in Modify, edits Reason and Remarks, and clicks Clear")
	public void the_user_opens_modify_edits_reason_remarks_and_clicks_clear() {
		the_user_opens_the_created_physician_leave_record_in_modify_from_search();
		page().enterReason("Temp Edited Reason");
		page().enterRemarks("Temp Edited Remarks");
		page().clickClear();
	}

	@Then("the Modify Physician Leave fields should reset or clear according to application behavior")
	public void the_modify_physician_leave_fields_should_reset_or_clear_according_to_application_behavior() {
		Map<String, String> afterClear = page().readModifyPageValues();
		boolean reasonResetOrCleared = afterClear.get("reason").isEmpty()
				|| afterClear.get("reason").equals(activeLeave.get("reason"));
		boolean remarksResetOrCleared = afterClear.get("remarks").isEmpty()
				|| afterClear.get("remarks").equals(activeLeave.get("remarks"));
		Assert.assertTrue(reasonResetOrCleared,
				"Reason neither cleared nor reset to original value after Clear. Actual: '" + afterClear.get("reason") + "'");
		Assert.assertTrue(remarksResetOrCleared,
				"Remarks neither cleared nor reset to original value after Clear. Actual: '" + afterClear.get("remarks") + "'");
	}

	@Then("the Delete button should be displayed and enabled on Modify Physician Leave")
	public void the_delete_button_should_be_displayed_and_enabled_on_modify_physician_leave() {
		Assert.assertTrue(page().isDeleteButtonDisplayedAndEnabled(),
				"Delete button is not displayed or enabled on Modify Physician Leave Details page.");
	}

	@When("the user opens the created Physician Leave record in Modify and confirms deletion")
	public void the_user_opens_the_created_physician_leave_record_in_modify_and_confirms_deletion() {
		the_user_opens_the_created_physician_leave_record_in_modify_from_search();
		page().clickDeleteAndConfirmModal();
	}

	@Then("a Physician Leave deletion confirmation message should be displayed")
	public void a_physician_leave_deletion_confirmation_message_should_be_displayed() {
		Assert.assertTrue(page().isDeleteSuccessToast(),
				"Expected deletion confirmation message, got toast: '" + page().getLastToast() + "'");
	}

	@Then("the deleted Physician Leave record should no longer appear in search results for that location")
	public void the_deleted_physician_leave_record_should_no_longer_appear_in_search_results_for_that_location() {
		Map<String, String> found = page().findLeaveRecordInSearch(
				DEFAULT_PHYSICIAN, activeLeave.get("reason"), activeLeave.get("fromDate"), activeLocation, 5);
		Assert.assertNull(found,
				"Deleted leave record '" + activeLeave.get("reason") + "' at location '" + activeLocation
						+ "' still appears in Search results!");
	}

	// =========================================================================
	// Physician Switching & Pagination (TC039 - TC040)
	// =========================================================================

	@When("the user selects a first physician and then switches to a second physician on Physician Leave Details search")
	public void the_user_selects_first_and_switches_to_second_physician_on_search() {
		firstPhysicianName = page().selectPhysicianOnSearch(PAGINATION_PHYSICIAN);
		firstPhysicianRows = page().getCurrentPageRowTexts();
		secondPhysicianName = page().selectPhysicianOnSearch(DEFAULT_PHYSICIAN);
	}

	@Then("leave records displayed should update for the newly selected physician")
	public void leave_records_displayed_should_update_for_the_newly_selected_physician() {
		Assert.assertNotEquals(firstPhysicianName, secondPhysicianName,
				"Selected first and second physicians should be different.");
		String selectedNow = page().getSelectedDropdownText("doid");
		Assert.assertTrue(selectedNow.toLowerCase().contains(DEFAULT_PHYSICIAN.toLowerCase()),
				"Search dropdown did not switch to second physician '" + DEFAULT_PHYSICIAN + "'. Selected: " + selectedNow);
		List<String> secondRows = page().getCurrentPageRowTexts();
		Assert.assertFalse(firstPhysicianRows.equals(secondRows) && !firstPhysicianRows.isEmpty(),
				"Search results did not update after switching from '" + firstPhysicianName + "' to '" + secondPhysicianName + "'");
	}

	@When("the user selects a physician with multiple pages of leave records and clicks the next page arrow")
	public void the_user_selects_physician_with_multiple_pages_and_clicks_next() {
		if (!page().hasNextSearchPage()) {
			page().selectPhysicianOnSearch("AutoAbel Thiel");
		}
		if (!page().hasNextSearchPage()) {
			List<String> physicians = page().openDropdownAndReadOptions("doid");
			for (int i = 0; i < Math.min(8, physicians.size()) && !page().hasNextSearchPage(); i++) {
				page().selectPhysicianOnSearch(physicians.get(i));
			}
		}
		activePageBeforePagination = page().getActivePaginationPage();
		firstPageRowsSnapshot = page().getCurrentPageRowTexts();
		Assert.assertTrue(page().hasNextSearchPage(),
				"Expected a physician with multiple pages of leave records, but Next button is disabled.");
		Assert.assertTrue(page().goToNextSearchPageIfAvailable(), "Failed to navigate to next pagination page.");
	}

	@Then("the next page of Physician Leave records should be displayed correctly")
	public void the_next_page_of_physician_leave_records_should_be_displayed_correctly() {
		String activePageAfter = page().getActivePaginationPage();
		List<String> nextRows = page().getCurrentPageRowTexts();
		Assert.assertNotEquals(activePageAfter, activePageBeforePagination,
				"Active pagination page did not change from page " + activePageBeforePagination);
		Assert.assertFalse(nextRows.isEmpty(), "Next pagination page displayed zero leave records.");
		Assert.assertNotEquals(nextRows.get(0), firstPageRowsSnapshot.get(0),
				"Next page displayed the exact same first row as page 1.");
	}

	// =========================================================================
	// Negative, Boundary, Overlap, Duplicate & Delete-Cancel (TC041 - TC048)
	// =========================================================================

	@When("the user enters the same date with Leave From Time later than Leave To Time and clicks Submit")
	public void the_user_enters_same_date_with_from_time_later_than_to_time_and_clicks_submit() {
		LocalDate day = page().allocateUniqueFutureStartDate();
		String dateStr = day.format(PhysicianLeaveDetailsPage.UI_DATE_FMT);
		page().selectDropdownOption("doid", DEFAULT_PHYSICIAN, true);
		page().enterDateTime(PhysicianLeaveDetailsPage.LEAVE_FROM_INPUT, dateStr + " 05:00 PM");
		page().enterDateTime(PhysicianLeaveDetailsPage.LEAVE_TO_INPUT, dateStr + " 09:00 AM");
		page().clickSubmitOnForm();
	}

	@When("the user attempts to create an overlapping leave schedule for the same physician")
	public void the_user_attempts_to_create_an_overlapping_leave_schedule_for_the_same_physician() {
		LocalDate origFrom = LocalDate.parse(activeLeave.get("fromDate"), PhysicianLeaveDetailsPage.UI_DATE_FMT);
		LocalDate overlapFrom = origFrom.plusDays(1); // Partial/mid-range overlap into existing leave
		LocalDate overlapTo = origFrom.plusDays(3);
		String overlapReason = page().generateSyntheticLeaveReason();

		page().openFreshCreatePage();
		page().selectDropdownOption("doid", DEFAULT_PHYSICIAN, true);
		page().enterDateTime(PhysicianLeaveDetailsPage.LEAVE_FROM_INPUT,
				overlapFrom.format(PhysicianLeaveDetailsPage.UI_DATE_FMT) + " 10:00 AM");
		page().enterDateTime(PhysicianLeaveDetailsPage.LEAVE_TO_INPUT,
				overlapTo.format(PhysicianLeaveDetailsPage.UI_DATE_FMT) + " 04:00 PM");
		page().enterReason(overlapReason);
		page().clickSubmitOnForm();
		if (page().isConfirmationPageDisplayed()) {
			trackForCleanup(DEFAULT_PHYSICIAN, overlapReason, overlapFrom.format(PhysicianLeaveDetailsPage.UI_DATE_FMT));
			page().clickFinalSubmitOnConfirmation();
		}
	}

	@Then("the system should prevent saving the overlapping leave schedule and show a validation message")
	public void the_system_should_prevent_saving_the_overlapping_leave_schedule_and_show_a_validation_message() {
		boolean rejected = !page().isSaveSuccessToast() && page().isErrorToastOrFieldErrorDisplayed();
		Assert.assertTrue(rejected,
				"APP BUG (TC042 - Overlapping Leave Allowed): System saved overlapping leave schedule without validation! Toast: '"
						+ page().getLastToast() + "'");
	}

	@When("the user attempts to create an exact duplicate leave schedule with the same dates and times")
	public void the_user_attempts_to_create_an_exact_duplicate_leave_schedule_with_the_same_dates_and_times() {
		page().openFreshCreatePage();
		page().selectDropdownOption("doid", DEFAULT_PHYSICIAN, true);
		page().enterDateTime(PhysicianLeaveDetailsPage.LEAVE_FROM_INPUT,
				activeLeave.get("fromDate") + " " + activeLeave.get("fromTime"));
		page().enterDateTime(PhysicianLeaveDetailsPage.LEAVE_TO_INPUT,
				activeLeave.get("toDate") + " " + activeLeave.get("toTime"));
		page().enterReason(activeLeave.get("reason"));
		page().clickSubmitOnForm();
		if (page().isConfirmationPageDisplayed()) {
			page().clickFinalSubmitOnConfirmation();
		}
	}

	@Then("the system should prevent creating the duplicate leave schedule and show a validation message")
	public void the_system_should_prevent_creating_the_duplicate_leave_schedule_and_show_a_validation_message() {
		boolean rejected = !page().isSaveSuccessToast() && page().isErrorToastOrFieldErrorDisplayed();
		Assert.assertTrue(rejected,
				"Expected duplicate leave validation error (e.g. 'Physician Leave Already Exist.'), but got toast: '"
						+ page().getLastToast() + "'");
	}

	@When("the user enters an invalid date and time format {string} in Leave From Date and clicks Submit")
	public void the_user_enters_invalid_date_time_format_in_leave_from_date_and_clicks_submit(String invalidFormat) {
		page().selectDropdownOption("doid", DEFAULT_PHYSICIAN, true);
		page().enterRawDateTextAndBlur(PhysicianLeaveDetailsPage.LEAVE_FROM_INPUT, invalidFormat);
		LocalDate start = page().allocateUniqueFutureStartDate();
		page().enterDateTime(PhysicianLeaveDetailsPage.LEAVE_TO_INPUT,
				start.format(PhysicianLeaveDetailsPage.UI_DATE_FMT) + " 05:00 PM");
		page().clickSubmitOnForm();
	}

	@Then("the invalid date and time should not be accepted and a validation message should be displayed")
	public void the_invalid_date_and_time_should_not_be_accepted_and_a_validation_message_should_be_displayed() {
		Assert.assertTrue(page().getInputValue(PhysicianLeaveDetailsPage.LEAVE_FROM_INPUT).isEmpty(),
				"Invalid date/time format was not rejected by Leave From Date field.");
		Assert.assertFalse(page().isConfirmationPageDisplayed(),
				"Invalid date/time format unexpectedly advanced to Confirmation page.");
		Assert.assertTrue(page().isErrorToastOrFieldErrorDisplayed(),
				"Expected validation error after invalid date/time format. Field errors: "
						+ page().getAllVisibleFieldErrors());
	}

	@When("the user attempts to create a Physician Leave with past dates")
	public void the_user_attempts_to_create_a_physician_leave_with_past_dates() {
		// Backend allows current year or 1 year prior; use 2 years in the past to trigger past-year restriction
		LocalDate pastStart = LocalDate.now().minusYears(2).withMonth(6).withDayOfMonth(15);
		LocalDate pastEnd = LocalDate.now().plusDays(3);
		String pastReason = page().generateSyntheticLeaveReason();
		String pastFromStr = pastStart.format(PhysicianLeaveDetailsPage.UI_DATE_FMT);

		page().selectDropdownOption("doid", DEFAULT_PHYSICIAN, true);
		page().enterDateTime(PhysicianLeaveDetailsPage.LEAVE_FROM_INPUT, pastFromStr + " 09:00 AM");
		page().enterDateTime(PhysicianLeaveDetailsPage.LEAVE_TO_INPUT,
				pastEnd.format(PhysicianLeaveDetailsPage.UI_DATE_FMT) + " 05:00 PM");
		page().enterReason(pastReason);
		page().clickSubmitOnForm();
		if (page().isConfirmationPageDisplayed()) {
			trackForCleanup(DEFAULT_PHYSICIAN, pastReason, pastFromStr);
			page().clickFinalSubmitOnConfirmation();
		}
	}

	@Then("past leave scheduling should be prevented with a validation message")
	public void past_leave_scheduling_should_be_prevented_with_a_validation_message() {
		boolean rejected = !page().isSaveSuccessToast() && page().isErrorToastOrFieldErrorDisplayed();
		Assert.assertTrue(rejected,
				"APP BUG (TC045 - Past Date Leave Allowed): Application saved a leave schedule with past dates without validation! Toast: '"
						+ page().getLastToast() + "'");
	}

	@When("the user enters more than 128 characters in Reason For Leave")
	public void the_user_enters_more_than_128_characters_in_reason_for_leave() {
		String over128 = page().generateOver128CharReason();
		page().enterReason(over128);
		over128EnteredValue = page().getInputValue(PhysicianLeaveDetailsPage.REASON_TEXTAREA);
	}

	@Then("Reason For Leave should restrict input to at most 128 characters")
	public void reason_for_leave_should_restrict_input_to_at_most_128_characters() {
		Assert.assertTrue(over128EnteredValue.length() <= 128,
				"Reason For Leave accepted " + over128EnteredValue.length() + " characters (exceeds 128-char limit).");
	}

	@When("the user opens the created Physician Leave record in Modify, clicks Delete, and cancels the confirmation modal")
	public void the_user_opens_modify_clicks_delete_and_cancels_modal() {
		the_user_opens_the_created_physician_leave_record_in_modify_from_search();
		page().clickDeleteAndCancelModal();
	}

	@Then("the Physician Leave record should remain unchanged in search results")
	public void the_physician_leave_record_should_remain_unchanged_in_search_results() {
		Assert.assertTrue(page().isModifyPageDisplayed(),
				"Cancelling Delete modal should keep user on Modify page.");
		Map<String, String> found = page().findLeaveRecordInSearch(
				DEFAULT_PHYSICIAN, activeLeave.get("reason"), activeLeave.get("fromDate"), activeLocation, 5);
		Assert.assertNotNull(found,
				"Leave record '" + activeLeave.get("reason") + "' at '" + activeLocation
						+ "' disappeared despite cancelling Delete confirmation!");
	}

	@When("the user sets Leave From Date later than Leave To Date on Modify Physician Leave and clicks Submit")
	public void the_user_sets_from_date_later_than_to_date_on_modify_and_clicks_submit() {
		the_user_opens_the_created_physician_leave_record_in_modify_from_search();
		LocalDate origFrom = LocalDate.parse(activeLeave.get("fromDate"), PhysicianLeaveDetailsPage.UI_DATE_FMT);
		page().updateModifyDates(
				origFrom.plusDays(5).format(PhysicianLeaveDetailsPage.UI_DATE_FMT),
				origFrom.format(PhysicianLeaveDetailsPage.UI_DATE_FMT));
		page().clickSubmitOnForm();
	}

	@Then("a Modify date validation message should be displayed and the leave should not be updated")
	public void a_modify_date_validation_message_should_be_displayed_and_the_leave_should_not_be_updated() {
		Assert.assertFalse(page().isConfirmationPageDisplayed(),
				"Modify with invalid date range unexpectedly opened Confirmation page.");
		Assert.assertTrue(page().isErrorToastOrFieldErrorDisplayed(),
				"Expected Modify date range validation message (e.g. 'Leave From Date should be less than Leave To Date'), got toast: '"
						+ page().getLastToast() + "'");
	}
}
