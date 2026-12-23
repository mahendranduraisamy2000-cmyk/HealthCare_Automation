package com.egypt.step;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.testng.Assert;

import com.egypt.page.BumpOutPage;
import com.egypt.page.PhysicianWorkingHoursPage;
import com.egypt.page.ScheduleAppointmentPage;
import com.egypt.utills.BaseClass;
import com.egypt.utills.ConfigReader;

import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.*;

/**
 * Step definitions for Physician Working Hours (@PhysicianWorkingHours: @PHW001 - @PHW025).
 * Delegates all UI, Explicit/FluentWait, Faker data, and Schedule Appointment logic to PhysicianWorkingHoursPage.
 */
public class TC011_PhysicianWorkingHours_StepDefination extends BaseClass {

	private static final Map<String, String> LAST_CREATED_RECORD = new ConcurrentHashMap<>();

	private PhysicianWorkingHoursPage pwhPage;
	private ScheduleAppointmentPage apptPage;

	private List<String> lastDropdownOptions = new ArrayList<>();
	private List<String> selectedDays = new ArrayList<>();
	private String selectedLocation = "";
	private String selectedPhysician = "";
	private LocalDate selectedFromDate;
	private LocalDate selectedToDate;
	private String expectedRemarks = "";
	private String updatedRemarks = "";
	private String firstPhysicianName = "";
	private String secondPhysicianName = "";
	private List<String> firstPhysicianRows = new ArrayList<>();
	private final Map<String, String> activeRecord = new LinkedHashMap<>();
	private final Map<String, String> bookedSlot = new LinkedHashMap<>();

	private PhysicianWorkingHoursPage page() {
		if (pwhPage == null) {
			pwhPage = new PhysicianWorkingHoursPage(driver);
		}
		return pwhPage;
	}

	private ScheduleAppointmentPage schedulePage() {
		if (apptPage == null) {
			apptPage = page().openScheduleAppointmentPage();
		}
		return apptPage;
	}

	private void ensureSeedWorkingHoursRecord() {
		if (!LAST_CREATED_RECORD.isEmpty() && LAST_CREATED_RECORD.containsKey("physician")) {
			return;
		}
		LocalDate from = page().generateFutureStartDate(3, 10);
		LocalDate to = from.plusDays(7);
		String day = page().dayNameFor(from);
		Map<String, String> rec = page().createWorkingHoursRecord(
				"NEW VALUE HOSPITAL",
				"Dr Karan Appi",
				Collections.singletonList(day),
				from,
				to,
				"09", "00", "AM",
				"05", "00", "PM",
				"Active",
				page().generateFakerRemarks());
		LAST_CREATED_RECORD.clear();
		LAST_CREATED_RECORD.putAll(rec);
	}

	// ---------------- Background & Navigation (@PHW001) ----------------

	@Given("the user is logged into the HRMS application and navigates to {string}")
	public void the_user_is_logged_into_the_hrms_application_and_navigates_to(String section) {
		if (getDriver() == null) {
			browserLaunch();
			maximizeWindow();
		}
		page().loginAndOpenPracticeDetails();
	}

	@Given("opens the {string} page")
	public void opens_the_page(String pageName) {
		if (pageName.toLowerCase().contains("search")) {
			page().openSearchPage();
		} else {
			page().clickPhysicianWorkingHrsMenu();
		}
	}

	@When("the user clicks {string}")
	public void the_user_clicks(String menuText) {
		if (getApplnUrl().toLowerCase().contains("/system/bump/")
				|| "Back to Search".equalsIgnoreCase(menuText)) {
			new BumpOutPage(driver).clickBackToSearch();
		} else {
			page().clickPhysicianWorkingHrsMenu();
		}
	}

	@Then("the Physician Working Hours page should open without errors")
	public void the_physician_working_hours_page_should_open_without_errors() {
		Assert.assertTrue(page().isCreatePageDisplayed() || page().isSearchPageDisplayed(),
				"Physician Working Hours page did not open. URL: " + getApplnUrl());
		Assert.assertEquals(page().getVisibleFieldErrorCount(), 0,
				"Unexpected errors on Physician Working Hours page: " + page().getAllVisibleErrorMessages());
	}

	@When("the user clicks the {string} option")
	public void the_user_clicks_the_option(String option) {
		if ("Create".equalsIgnoreCase(option)) {
			page().openCreatePage();
		} else {
			page().openSearchPage();
		}
	}

	@Then("the Create Physician Working Hours form should load with all visible fields and action buttons")
	public void the_create_physician_working_hours_form_should_load_with_all_visible_fields_and_action_buttons() {
		Assert.assertTrue(page().isCreatePageDisplayed(),
				"Create Physician Working Hours screen not displayed. URL: " + getApplnUrl());
		Assert.assertTrue(page().isCreateFormLoadedWithAllFieldsAndButtons(),
				"Not all expected form fields, 7 days of week, and Save/Reset/Back buttons are visible on Create form");
	}

	@Given("the user is on the Create Physician Working Hours screen")
	public void the_user_is_on_the_create_physician_working_hours_screen() {
		page().openCreatePage();
		Assert.assertTrue(page().isCreatePageDisplayed(),
				"Unable to open Create Physician Working Hours screen. URL: " + getApplnUrl());
	}

	// ---------------- Dropdowns (@PHW002, @PHW009) ----------------

	@When("the user opens the {string} dropdown")
	public void the_user_opens_the_dropdown(String dropdownName) {
		String id = page().mapDropdownLabelToId(dropdownName);
		lastDropdownOptions = page().openDropdownAndReadOptions(id);
	}

	@When("the user clicks the {string} dropdown")
	public void the_user_clicks_the_dropdown(String fieldName) {
		String id = page().mapDropdownLabelToId(fieldName);
		lastDropdownOptions = page().openDropdownAndReadOptions(id);
	}

	@Then("available {string} options should be displayed")
	public void available_options_should_be_displayed(String fieldName) {
		Assert.assertFalse(lastDropdownOptions.isEmpty(),
				"Expected non-empty dropdown options for '" + fieldName + "', but none were displayed");
	}

	@When("the user selects a valid location and physician")
	public void the_user_selects_a_valid_location_and_physician() {
		selectedLocation = page().selectDropdownById("oid", "NEW VALUE HOSPITAL", true);
		selectedPhysician = page().selectDropdownById("doid", "Dr Karan Appi", true);
	}

	@Then("the selected location and physician should be displayed correctly")
	public void the_selected_location_and_physician_should_be_displayed_correctly() {
		Assert.assertFalse(selectedLocation.isEmpty(), "Location was not selected");
		Assert.assertFalse(selectedPhysician.isEmpty(), "Physician was not selected");
		Assert.assertTrue(page().getSelectedDropdownText("oid").toLowerCase().contains(selectedLocation.toLowerCase()),
				"Selected Location mismatch. Expected '" + selectedLocation + "', got '" + page().getSelectedDropdownText("oid") + "'");
		Assert.assertTrue(page().getSelectedDropdownText("doid").toLowerCase().contains(selectedPhysician.toLowerCase()),
				"Selected Physician mismatch. Expected '" + selectedPhysician + "', got '" + page().getSelectedDropdownText("doid") + "'");
	}

	// ---------------- Days of Week (@PHW003) ----------------

	@Then("all days of the week from {string} to {string} should be displayed")
	public void all_days_of_the_week_from_to_should_be_displayed(String startDay, String endDay) {
		List<String> displayed = page().getDisplayedDayLabels();
		List<String> expected = PhysicianWorkingHoursPage.allSevenDays();
		Assert.assertEquals(displayed, expected,
				"Days of Week mismatch. Expected " + expected + " but displayed " + displayed);
	}

	@When("the user selects multiple days of the week")
	public void the_user_selects_multiple_days_of_the_week(DataTable dataTable) {
		selectedDays = new ArrayList<>();
		List<Map<String, String>> rows = dataTable.asMaps(String.class, String.class);
		for (Map<String, String> row : rows) {
			String day = row.get("Day");
			if (day != null && !day.trim().isEmpty()) {
				selectedDays.add(day.trim());
			}
		}
		page().uncheckAllDays();
		page().selectDays(selectedDays);
	}

	@Then("all selected days should remain selected")
	public void all_selected_days_should_remain_selected() {
		for (String day : selectedDays) {
			Assert.assertTrue(page().isDaySelected(day), "Expected day '" + day + "' to remain selected");
		}
	}

	// ---------------- Date Range (@PHW004, @PHW005) ----------------

	@When("the user opens the {string} calendar and selects a start date using faker")
	public void the_user_opens_the_calendar_and_selects_a_start_date_using_faker(String fieldName) {
		selectedFromDate = page().generateFutureStartDate(2, 12);
		page().enterDate("availableDateFrom", selectedFromDate);
	}

	@When("opens the {string} calendar and selects a later end date using faker")
	public void opens_the_calendar_and_selects_a_later_end_date_using_faker(String fieldName) {
		selectedToDate = selectedFromDate.plusDays(10);
		page().enterDate("availableDateTo", selectedToDate);
	}

	@Then("the selected date range should be displayed correctly")
	public void the_selected_date_range_should_be_displayed_correctly() {
		Assert.assertEquals(page().getDateValue("availableDateFrom"),
				selectedFromDate.format(PhysicianWorkingHoursPage.UI_DATE_FMT),
				"Available Date From mismatch");
		Assert.assertEquals(page().getDateValue("availableDateTo"),
				selectedToDate.format(PhysicianWorkingHoursPage.UI_DATE_FMT),
				"Available Date To mismatch");
	}

	@When("the user selects an {string} and an earlier {string} using faker")
	public void the_user_selects_an_and_an_earlier_using_faker(String fromField, String toField) {
		page().selectDropdownById("oid", "NEW VALUE HOSPITAL", true);
		page().selectDropdownById("doid", "Dr Karan Appi", true);
		page().selectDays(Collections.singletonList("Monday"));
		selectedFromDate = page().generateFutureStartDate(15, 25);
		selectedToDate = selectedFromDate.minusDays(5);
		page().enterDate("availableDateFrom", selectedFromDate);
		page().enterDate("availableDateTo", selectedToDate);
		page().selectTime("start", "09", "00", "AM");
		page().selectTime("end", "05", "00", "PM");
		if (!page().wasLastDatePreventedByCalendar()) {
			page().clickSave();
		}
	}

	@Then("the system should prevent or display validation for an invalid date range")
	public void the_system_should_prevent_or_display_validation_for_an_invalid_date_range() {
		boolean rejected = page().wasLastDatePreventedByCalendar()
				|| page().isErrorOrValidationDisplayed()
				|| !page().isSuccessToastDisplayed();
		Assert.assertTrue(rejected,
				"System accepted Available Date To earlier than Available Date From! Toast: '"
						+ page().getLastToast() + "' | Errors: " + page().getAllVisibleErrorMessages());
	}

	// ---------------- Timings & Lunch Break (@PHW006 - @PHW008) ----------------

	@When("the user selects daily working {string} and {string} using faker")
	public void the_user_selects_daily_working_and_using_faker(String fromField, String toField) {
		page().selectTime("start", "09", "00", "AM");
		page().selectTime("end", "05", "00", "PM");
	}

	@When("selects {string} and {string} timings")
	public void selects_and_timings(String fromField, String toField) {
		if (fromField.toLowerCase().contains("repeat")) {
			page().selectTime("lunchRepFrom", "03", "00", "PM");
			page().selectTime("lunchRepTo", "03", "30", "PM");
		} else {
			page().selectTime("lunchFrom", "01", "00", "PM");
			page().selectTime("lunchTo", "02", "00", "PM");
		}
	}

	@Then("the selected working, lunch break, and repeat lunch timings should be displayed correctly")
	public void the_selected_working_lunch_break_and_repeat_lunch_timings_should_be_displayed_correctly() {
		Assert.assertEquals(page().getSelectedTime("start"), "09:00 AM", "Working From Time mismatch");
		Assert.assertEquals(page().getSelectedTime("end"), "05:00 PM", "Working To Time mismatch");
		Assert.assertEquals(page().getSelectedTime("lunchFrom"), "01:00 PM", "Lunch Break From mismatch");
		Assert.assertEquals(page().getSelectedTime("lunchTo"), "02:00 PM", "Lunch Break To mismatch");
		Assert.assertEquals(page().getSelectedTime("lunchRepFrom"), "03:00 PM", "Repeat Lunch Break From mismatch");
		Assert.assertEquals(page().getSelectedTime("lunchRepTo"), "03:30 PM", "Repeat Lunch Break To mismatch");
	}

	@When("the user enters valid details with {string} earlier than {string} using faker")
	public void the_user_enters_valid_details_with_earlier_than_using_faker(String toField, String fromField) {
		page().selectDropdownById("oid", "NEW VALUE HOSPITAL", true);
		page().selectDropdownById("doid", "Dr Karan Appi", true);
		page().uncheckAllDays();
		page().selectDays(Collections.singletonList("Tuesday"));
		LocalDate from = page().generateFutureStartDate(5, 15);
		page().enterDate("availableDateFrom", from);
		page().enterDate("availableDateTo", from.plusDays(7));
		// Invalid working hours: From 05:00 PM -> To 09:00 AM
		page().selectTime("start", "05", "00", "PM");
		page().selectTime("end", "09", "00", "AM");
		page().enterRemarks(page().generateFakerRemarks());
	}

	@When("clicks {string}")
	public void clicks(String buttonText) {
		String url = getApplnUrl().toLowerCase();
		if (url.contains("/system/bump/")) {
			BumpOutPage bumpPage = new BumpOutPage(driver);
			if ("Submit".equalsIgnoreCase(buttonText) || "Save".equalsIgnoreCase(buttonText)) {
				bumpPage.clickSubmit();
			} else if ("Reset".equalsIgnoreCase(buttonText)) {
				bumpPage.clickReset();
			} else if ("Back to Search".equalsIgnoreCase(buttonText)) {
				bumpPage.clickBackToSearch();
			} else {
				throw new IllegalArgumentException("Unsupported Bump Out button text: " + buttonText);
			}
			return;
		}
		if ("Add Template".equalsIgnoreCase(buttonText) || url.contains("superbill") || url.contains("template")) {
			com.egypt.page.SuperbillTemplatePage sbPage = new com.egypt.page.SuperbillTemplatePage(driver);
			if ("Add Template".equalsIgnoreCase(buttonText)) {
				sbPage.clickAddTemplate();
			} else if ("Close".equalsIgnoreCase(buttonText)) {
				sbPage.clickClose();
			} else if ("Back".equalsIgnoreCase(buttonText)) {
				sbPage.clickBack();
			} else if ("Save".equalsIgnoreCase(buttonText) || "Submit".equalsIgnoreCase(buttonText)) {
				sbPage.clickAddTemplate();
			} else {
				throw new IllegalArgumentException("Unsupported Superbill Template button text: " + buttonText);
			}
			return;
		}
		if ("Save".equalsIgnoreCase(buttonText) || "Submit".equalsIgnoreCase(buttonText)) {
			page().clickSave();
		} else if ("Reset".equalsIgnoreCase(buttonText)) {
			page().clickReset();
		} else if ("Display".equalsIgnoreCase(buttonText)) {
			page().clickDisplayOnScheduleAppointment(schedulePage());
		} else {
			throw new IllegalArgumentException("Unsupported button text: " + buttonText);
		}
	}

	@Then("the system should prevent or display validation for invalid working hours")
	public void the_system_should_prevent_or_display_validation_for_invalid_working_hours() {
		boolean rejected = page().isErrorOrValidationDisplayed() && !page().isSuccessToastDisplayed();
		Assert.assertTrue(rejected,
				"System accepted daily working To Time earlier than From Time! Toast: '"
						+ page().getLastToast() + "' | Errors: " + page().getAllVisibleErrorMessages());
	}

	@When("the user selects daily working hours and enters lunch break timings outside working hours using faker")
	public void the_user_selects_daily_working_hours_and_enters_lunch_break_timings_outside_working_hours_using_faker() {
		page().selectDropdownById("oid", "NEW VALUE HOSPITAL", true);
		page().selectDropdownById("doid", "Dr Karan Appi", true);
		page().uncheckAllDays();
		page().selectDays(Collections.singletonList("Wednesday"));
		LocalDate from = page().generateFutureStartDate(5, 15);
		page().enterDate("availableDateFrom", from);
		page().enterDate("availableDateTo", from.plusDays(7));
		// Working hours 09:00 AM - 05:00 PM; Lunch break outside: 06:00 PM - 07:00 PM
		page().selectTime("start", "09", "00", "AM");
		page().selectTime("end", "05", "00", "PM");
		page().selectTime("lunchFrom", "06", "00", "PM");
		page().selectTime("lunchTo", "07", "00", "PM");
		page().enterRemarks(page().generateFakerRemarks());
	}

	@Then("the system should prevent or display validation for invalid lunch timings")
	public void the_system_should_prevent_or_display_validation_for_invalid_lunch_timings() {
		boolean rejected = page().isErrorOrValidationDisplayed() && !page().isSuccessToastDisplayed();
		Assert.assertTrue(rejected,
				"System accepted lunch break outside working hours! Toast: '"
						+ page().getLastToast() + "' | Errors: " + page().getAllVisibleErrorMessages());
	}

	// ---------------- Remarks (@PHW010) ----------------

	@When("the user enters dynamic remarks text using faker")
	public void the_user_enters_dynamic_remarks_text_using_faker() {
		expectedRemarks = page().generateFakerRemarks();
		page().enterRemarks(expectedRemarks);
	}

	@Then("the entered remarks should be displayed correctly")
	public void the_entered_remarks_should_be_displayed_correctly() {
		Assert.assertEquals(page().getRemarks(), expectedRemarks, "Entered Remarks mismatch");
	}

	@When("the user attempts to enter more than 500 characters in the Remarks field using faker")
	public void the_user_attempts_to_enter_more_than_500_characters_in_the_remarks_field_using_faker() {
		String overLimit = page().generateOver500CharRemarks();
		page().enterRemarks(overLimit);
	}

	@Then("the Remarks field should not accept more than 500 characters")
	public void the_remarks_field_should_not_accept_more_than_500_characters() {
		int actualLen = page().getRemarks().length();
		Assert.assertTrue(actualLen <= 500,
				"Remarks field accepted " + actualLen + " characters (limit is 500)");
	}

	// ---------------- Mandatory & Reset (@PHW011, @PHW012) ----------------

	@When("the user leaves required fields blank and clicks {string}")
	public void the_user_leaves_required_fields_blank_and_clicks(String buttonText) {
		page().clickReset();
		page().clickSave();
	}

	@Then("required field validation should be displayed and the record should not be saved")
	public void required_field_validation_should_be_displayed_and_the_record_should_not_be_saved() {
		Assert.assertTrue(page().getVisibleFieldErrorCount() > 0 || page().isErrorOrValidationDisplayed(),
				"Expected mandatory field validation errors when required fields are blank. Errors: "
						+ page().getAllVisibleErrorMessages() + " | Toast: '" + page().getLastToast() + "'");
		Assert.assertFalse(page().isSuccessToastDisplayed(),
				"Blank Physician Working Hours form was unexpectedly saved! Toast: '" + page().getLastToast() + "'");
	}

	@When("the user populates form fields with faker data")
	public void the_user_populates_form_fields_with_faker_data() {
		page().selectDropdownById("oid", "NEW VALUE HOSPITAL", true);
		page().selectDropdownById("doid", "Dr Karan Appi", true);
		page().selectDays(Arrays.asList("Monday", "Wednesday"));
		LocalDate from = page().generateFutureStartDate(3, 8);
		page().enterDate("availableDateFrom", from);
		page().enterDate("availableDateTo", from.plusDays(5));
		page().selectTime("start", "09", "00", "AM");
		page().selectTime("end", "05", "00", "PM");
		page().enterRemarks(page().generateFakerRemarks());
	}

	@Then("entered details should be cleared or reset to their default values")
	public void entered_details_should_be_cleared_or_reset_to_their_default_values() {
		Assert.assertTrue(page().getRemarks().isEmpty(), "Remarks should be cleared after Reset");
		Assert.assertEquals(page().getSelectedDayCount(), 0, "Selected Days of Week should be cleared after Reset");
		Assert.assertTrue(page().getDateValue("availableDateFrom").isEmpty(),
				"Available Date From should be cleared after Reset");
		Assert.assertTrue(page().getDateValue("availableDateTo").isEmpty(),
				"Available Date To should be cleared after Reset");
	}

	// ---------------- Create + Search + Modify + Table/Pagination (@PHW013 - @PHW016) ----------------

	@When("the user enters all required working hours details using faker")
	public void the_user_enters_all_required_working_hours_details_using_faker() {
		activeRecord.clear();
		String loc = page().selectDropdownById("oid", "NEW VALUE HOSPITAL", true);
		String doc = page().selectDropdownById("doid", "Dr Karan Appi", true);
		LocalDate from = page().generateFutureStartDate(20, 40);
		LocalDate to = from.plusDays(7);
		String day = page().dayNameFor(from);
		String remarks = page().generateFakerRemarks();

		page().uncheckAllDays();
		page().selectDays(Collections.singletonList(day));
		page().enterDate("availableDateFrom", from);
		page().enterDate("availableDateTo", to);
		page().selectTime("start", "09", "00", "AM");
		page().selectTime("end", "05", "00", "PM");
		page().selectDropdownById("status", "Active", false);
		page().enterRemarks(remarks);

		activeRecord.put("location", loc);
		activeRecord.put("physician", doc);
		activeRecord.put("day", day);
		activeRecord.put("fromDate", from.format(PhysicianWorkingHoursPage.UI_DATE_FMT));
		activeRecord.put("toDate", to.format(PhysicianWorkingHoursPage.UI_DATE_FMT));
		activeRecord.put("fromTime", "09:00 AM");
		activeRecord.put("toTime", "05:00 PM");
		activeRecord.put("remarks", remarks);
	}

	@Then("working hours should be saved successfully and a confirmation message should appear")
	public void working_hours_should_be_saved_successfully_and_a_confirmation_message_should_appear() {
		Assert.assertEquals(page().getVisibleFieldErrorCount(), 0,
				"Unexpected validation errors on Save: " + page().getAllVisibleErrorMessages());
		Assert.assertTrue(page().isSuccessToastDisplayed(),
				"Expected confirmation toast after saving Physician Working Hours, got: '" + page().getLastToast() + "'");
		LAST_CREATED_RECORD.clear();
		LAST_CREATED_RECORD.putAll(activeRecord);
	}

	@When("the user opens {string} and selects the physician")
	public void the_user_opens_and_selects_the_physician(String pageTitle) {
		String targetDoc = activeRecord.getOrDefault("physician",
				LAST_CREATED_RECORD.getOrDefault("physician", "Dr Karan Appi"));
		page().selectPhysicianOnSearch(targetDoc);
	}

	@Then("saved working hour records should be displayed for the selected physician")
	public void saved_working_hour_records_should_be_displayed_for_the_selected_physician() {
		Assert.assertTrue(page().getSearchRowCount() >= 1,
				"No working hour records displayed for physician '" + activeRecord.get("physician") + "'");
	}

	@Given("the user is on the {string} screen")
	public void the_user_is_on_the_screen(String screenName) {
		if (screenName.toLowerCase().contains("search")) {
			page().openSearchPage();
		} else {
			page().openCreatePage();
		}
	}

	@When("the user selects the first physician and reviews the records")
	public void the_user_selects_the_first_physician_and_reviews_the_records() {
		firstPhysicianName = page().selectPhysicianOnSearch("Dr Karan Appi");
		firstPhysicianRows = page().getAllRowTexts();
	}

	@When("selects a second physician")
	public void selects_a_second_physician() {
		secondPhysicianName = page().selectPhysicianOnSearch("Dr Ramesh Babu");
		if (secondPhysicianName.equalsIgnoreCase(firstPhysicianName)) {
			secondPhysicianName = page().selectPhysicianOnSearchByIndex(2);
		}
	}

	@Then("only the second physician's working hour records should be displayed")
	public void only_the_second_physician_s_working_hour_records_should_be_displayed() {
		String currentDoc = page().getSelectedDropdownText("doid");
		Assert.assertTrue(currentDoc.toLowerCase().contains(secondPhysicianName.toLowerCase()),
				"Selected physician did not switch. Expected '" + secondPhysicianName + "', got '" + currentDoc + "'");
		List<String> secondRows = page().getAllRowTexts();
		if (!firstPhysicianRows.isEmpty() && !secondRows.isEmpty()) {
			Assert.assertNotEquals(secondRows, firstPhysicianRows,
					"Search results did not refresh when switching from '" + firstPhysicianName + "' to '" + secondPhysicianName + "'");
		}
	}

	@Given("the user is on the {string} screen with saved records for a physician")
	public void the_user_is_on_the_screen_with_saved_records_for_a_physician(String screenName) {
		ensureSeedWorkingHoursRecord();
		String doc = LAST_CREATED_RECORD.getOrDefault("physician", "Dr Karan Appi");
		page().selectPhysicianOnSearch(doc);
		Assert.assertTrue(page().getSearchRowCount() >= 1,
				"No saved working hour records found for physician: " + doc);
	}

	@When("the user clicks {string} for a working hour record")
	public void the_user_clicks_for_a_working_hour_record(String actionText) {
		page().clickModifyOnFirstRow();
	}

	@Then("the selected working hour details should open for editing")
	public void the_selected_working_hour_details_should_open_for_editing() {
		Assert.assertTrue(page().isModifyModalOpen(),
				"Modify Physician Working Hours modal did not open");
		Assert.assertFalse(page().getDateValue("availableDateFrom").isEmpty(),
				"Available Date From was not populated in Modify modal");
	}

	@When("the user updates the working hour details using faker and clicks {string}")
	public void the_user_updates_the_working_hour_details_using_faker_and_clicks(String buttonText) {
		updatedRemarks = page().generateFakerRemarks();
		page().selectTime("start", "10", "00", "AM");
		page().selectTime("end", "06", "00", "PM");
		page().enterRemarks(updatedRemarks);
		page().clickSave();
	}

	@Then("updated working hour details should be saved and displayed correctly")
	public void updated_working_hour_details_should_be_saved_and_displayed_correctly() {
		Assert.assertEquals(page().getVisibleFieldErrorCount(), 0,
				"Validation errors during Modify save: " + page().getAllVisibleErrorMessages());
		Assert.assertTrue(page().isSuccessToastDisplayed() || !page().isModifyModalOpen(),
				"Updated working hour details did not save cleanly. Toast: '" + page().getLastToast() + "'");
		String doc = LAST_CREATED_RECORD.getOrDefault("physician", "Dr Karan Appi");
		page().selectPhysicianOnSearch(doc);
		Assert.assertTrue(page().getSearchRowCount() >= 1, "Updated records not displayed on Search page");
	}

	@Given("the user is on the {string} screen with search results")
	public void the_user_is_on_the_screen_with_search_results(String screenName) {
		page().selectPhysicianOnSearch("Dr Karan Appi");
		if (page().getSearchRowCount() == 0) {
			ensureSeedWorkingHoursRecord();
			page().selectPhysicianOnSearch(LAST_CREATED_RECORD.get("physician"));
		}
		Assert.assertTrue(page().getSearchRowCount() >= 1, "Search results table is empty");
	}

	@Then("the table should display the following columns")
	public void the_table_should_display_the_following_columns(DataTable dataTable) {
		List<String> actualHeaders = page().getTableColumnHeaders();
		List<String> actualLower = new ArrayList<>();
		for (String h : actualHeaders) {
			actualLower.add(h.toLowerCase());
		}
		for (Map<String, String> row : dataTable.asMaps(String.class, String.class)) {
			String expectedCol = row.get("Column Name").trim();
			Assert.assertTrue(actualLower.contains(expectedCol.toLowerCase()),
					"Missing expected table column '" + expectedCol + "'. Actual columns: " + actualHeaders);
		}
	}

	@Then("pagination controls should navigate across pages when multiple pages exist")
	public void pagination_controls_should_navigate_across_pages_when_multiple_pages_exist() {
		Assert.assertTrue(page().verifyPaginationNavigationIfMultiplePages(),
				"Pagination navigation across pages failed on Search Physician Working Hours");
	}

	// ============================================================================
	// CRITICAL DEFECT REGRESSION SCENARIOS (@PHW017 - @PHW025)
	// ============================================================================

	// @PHW017 - Overlapping schedule across different hospitals
	@Given("a physician has active Physician Working Hours configured at a primary hospital for a specific date range and time slot using faker")
	public void a_physician_has_active_physician_working_hours_configured_at_a_primary_hospital() {
		selectedFromDate = page().generateFutureStartDate(30, 50);
		selectedToDate = selectedFromDate.plusDays(7);
		String day = page().dayNameFor(selectedFromDate);
		activeRecord.clear();
		activeRecord.putAll(page().createWorkingHoursRecord(
				"NEW VALUE HOSPITAL",
				"Dr Karan Appi",
				Collections.singletonList(day),
				selectedFromDate,
				selectedToDate,
				"09", "00", "AM",
				"01", "00", "PM",
				"Active",
				page().generateFakerRemarks()));
	}

	@When("the user opens the Create Physician Working Hours screen for a different hospital")
	public void the_user_opens_the_create_physician_working_hours_screen_for_a_different_hospital() {
		page().openFreshCreatePage();
		String primaryLoc = activeRecord.getOrDefault("location", "NEW VALUE HOSPITAL");
		List<String> locs = page().openDropdownAndReadOptions("oid");
		String differentLoc = "";
		for (String l : locs) {
			if (!l.equalsIgnoreCase(primaryLoc)) {
				differentLoc = l;
				break;
			}
		}
		Assert.assertFalse(differentLoc.isEmpty(), "Could not find a second hospital location for overlap test");
		selectedLocation = page().selectDropdownById("oid", differentLoc, false);
	}

	@When("selects the same physician with overlapping date, day, and working time details")
	public void selects_the_same_physician_with_overlapping_date_day_and_working_time_details() {
		page().selectDropdownById("doid", activeRecord.get("physician"), false);
		page().uncheckAllDays();
		page().selectDays(Collections.singletonList(activeRecord.get("day")));
		page().enterDate("availableDateFrom", selectedFromDate);
		page().enterDate("availableDateTo", selectedToDate);
		page().selectTime("start", "10", "00", "AM");
		page().selectTime("end", "02", "00", "PM");
		page().selectDropdownById("status", "Active", false);
		page().enterRemarks(page().generateFakerRemarks());
	}

	@Then("the system should prevent saving and display an overlapping schedule validation message")
	public void the_system_should_prevent_saving_and_display_an_overlapping_schedule_validation_message() {
		boolean rejected = page().isErrorOrValidationDisplayed() && !page().isSuccessToastDisplayed();
		Assert.assertTrue(rejected,
				"APP BUG (Overlapping schedule allowed across hospitals): Saved overlapping timings without validation! Toast: '"
						+ page().getLastToast() + "' | Errors: " + page().getAllVisibleErrorMessages());
	}

	// @PHW018 - Prevent modifying working hours when appointment is booked
	@Given("a physician has active working hours and a patient appointment is booked on {string} within that schedule")
	public void a_physician_has_active_working_hours_and_a_patient_appointment_is_booked(String screenName) {
		selectedFromDate = LocalDate.now().plusDays(1);
		selectedToDate = selectedFromDate.plusDays(5);
		String day = page().dayNameFor(selectedFromDate);
		activeRecord.clear();
		activeRecord.putAll(page().createWorkingHoursRecord(
				"NEW VALUE HOSPITAL",
				"Dr Karan Appi",
				Arrays.asList(day, page().dayNameFor(selectedFromDate.plusDays(1))),
				selectedFromDate,
				selectedToDate,
				"09", "00", "AM",
				"05", "00", "PM",
				"Active",
				page().generateFakerRemarks()));

		apptPage = page().openScheduleAppointmentPage();
		bookedSlot.clear();
		bookedSlot.putAll(page().bookAppointmentForSchedule(
				apptPage, activeRecord.get("location"), activeRecord.get("physician"), selectedFromDate));
	}

	@When("the user opens that Physician Working Hours record for editing")
	public void the_user_opens_that_physician_working_hours_record_for_editing() {
		page().selectPhysicianOnSearch(activeRecord.getOrDefault("physician", "Dr Karan Appi"));
		boolean opened = page().clickModifyOnMatchingRow(activeRecord.get("location"), activeRecord.get("fromDate"));
		if (!opened) {
			page().clickModifyOnFirstRow();
		}
		Assert.assertTrue(page().isModifyModalOpen(), "Modify modal did not open for target working hours record");
	}

	@When("attempts to modify the schedule details and clicks {string}")
	public void attempts_to_modify_the_schedule_details_and_clicks(String buttonText) {
		page().selectTime("start", "11", "00", "AM");
		page().selectTime("end", "03", "00", "PM");
		page().enterRemarks("Attempt modify over booked appointment");
		page().clickSave();
	}

	@Then("the system should restrict modifying the schedule or display a booked appointment validation warning")
	public void the_system_should_restrict_modifying_the_schedule_or_display_a_booked_appointment_validation_warning() {
		boolean rejected = page().isErrorOrValidationDisplayed() && !page().isSuccessToastDisplayed();
		Assert.assertTrue(rejected,
				"APP BUG (Modify allowed with booked appointment): Schedule modified without warning! Toast: '"
						+ page().getLastToast() + "' | BookedSlot: " + bookedSlot);
	}

	// @PHW019 - Past available dates blocked on Schedule Appointment
	@Given("a physician has a Physician Working Hours record with an available date in the past")
	public void a_physician_has_a_physician_working_hours_record_with_an_available_date_in_the_past() {
		selectedFromDate = page().generatePastDate(5, 10);
		selectedToDate = selectedFromDate.plusDays(2);
		String day = page().dayNameFor(selectedFromDate);
		activeRecord.clear();
		activeRecord.putAll(page().createWorkingHoursRecord(
				"NEW VALUE HOSPITAL",
				"Dr Karan Appi",
				Collections.singletonList(day),
				selectedFromDate,
				selectedToDate,
				"09", "00", "AM",
				"05", "00", "PM",
				"Active",
				page().generateFakerRemarks()));
	}

	@When("the user opens {string} and selects that location, physician, and past available date")
	public void the_user_opens_and_selects_that_location_physician_and_past_available_date(String screenName) {
		apptPage = page().openScheduleAppointmentPage();
		page().selectLocationPhysicianAndDateOnScheduleAppointment(
				apptPage, activeRecord.get("location"), activeRecord.get("physician"), selectedFromDate);
	}

	@Then("past date slots should be disabled or blocked from patient appointment booking")
	public void past_date_slots_should_be_disabled_or_blocked_from_patient_appointment_booking() {
		int availableForPast = page().getAvailableSlotsForDateOnGrid(selectedFromDate);
		Assert.assertEquals(availableForPast, 0,
				"APP BUG (Past date booking enabled): Found " + availableForPast
						+ " available slot(s) for past date " + selectedFromDate.format(PhysicianWorkingHoursPage.UI_DATE_FMT));
	}

	// @PHW020 - Status update Active -> Inactive persists
	@Given("an existing Physician Working Hours record with Status {string} is opened for editing")
	public void an_existing_physician_working_hours_record_with_status_is_opened_for_editing(String status) {
		LocalDate from = page().generateFutureStartDate(45, 60);
		LocalDate to = from.plusDays(5);
		activeRecord.clear();
		activeRecord.putAll(page().createWorkingHoursRecord(
				"NEW VALUE HOSPITAL",
				"Dr Karan Appi",
				Collections.singletonList(page().dayNameFor(from)),
				from,
				to,
				"09", "00", "AM",
				"05", "00", "PM",
				status,
				page().generateFakerRemarks()));

		page().selectPhysicianOnSearch(activeRecord.get("physician"));
		boolean opened = page().clickModifyOnMatchingRow(activeRecord.get("location"), activeRecord.get("fromDate"));
		if (!opened) {
			page().clickModifyOnFirstRow();
		}
		Assert.assertTrue(page().isModifyModalOpen(), "Modify modal did not open");
	}

	@When("the user changes the Status dropdown to {string} and clicks {string}")
	public void the_user_changes_the_status_dropdown_to_and_clicks(String newStatus, String buttonText) {
		page().selectDropdownById("status", newStatus, false);
		page().clickSave();
	}

	@When("reopens or views the updated record in {string}")
	public void reopens_or_views_the_updated_record_in(String screenName) {
		page().selectPhysicianOnSearch(activeRecord.get("physician"));
		boolean opened = page().clickModifyOnMatchingRow(activeRecord.get("location"), activeRecord.get("fromDate"));
		if (!opened) {
			page().clickModifyOnFirstRow();
		}
		Assert.assertTrue(page().isModifyModalOpen(), "Could not reopen updated record in Modify modal");
	}

	@Then("the record Status should be updated and displayed as {string}")
	public void the_record_status_should_be_updated_and_displayed_as(String expectedStatus) {
		String actualStatus = page().getSelectedDropdownText("status");
		Assert.assertEquals(actualStatus.toLowerCase(), expectedStatus.toLowerCase(),
				"APP BUG (Status did not update): Expected Status '" + expectedStatus + "', but found '" + actualStatus + "'");
	}

	// @PHW021 & @PHW022 - Edit validations
	@Given("an existing Physician Working Hours record is opened for editing")
	public void an_existing_physician_working_hours_record_is_opened_for_editing() {
		ensureSeedWorkingHoursRecord();
		page().selectPhysicianOnSearch(LAST_CREATED_RECORD.getOrDefault("physician", "Dr Karan Appi"));
		page().clickModifyOnFirstRow();
		Assert.assertTrue(page().isModifyModalOpen(), "Modify modal did not open");
	}

	@When("the user enters a {string} time that is later than the {string} time using faker")
	public void the_user_enters_a_time_that_is_later_than_the_time_using_faker(String fromField, String toField) {
		// Lunch Break From 03:00 PM -> Lunch Break To 01:00 PM (invalid)
		page().selectTime("lunchFrom", "03", "00", "PM");
		page().selectTime("lunchTo", "01", "00", "PM");
	}

	@Then("the system should prevent saving and display validation for invalid lunch break timings")
	public void the_system_should_prevent_saving_and_display_validation_for_invalid_lunch_break_timings() {
		boolean rejected = (page().isErrorOrValidationDisplayed() || page().isModifyModalOpen())
				&& !page().isSuccessToastDisplayed();
		Assert.assertTrue(rejected,
				"APP BUG (Invalid lunch break saved on Edit): Accepted Lunch From later than Lunch To! Toast: '"
						+ page().getLastToast() + "' | Errors: " + page().getAllVisibleErrorMessages());
	}

	@When("the user sets {string} to a date later than {string} using faker")
	public void the_user_sets_to_a_date_later_than_using_faker(String fromField, String toField) {
		selectedFromDate = page().generateFutureStartDate(20, 30);
		selectedToDate = selectedFromDate.minusDays(6);
		page().enterDate("availableDateFrom", selectedFromDate);
		page().enterDate("availableDateTo", selectedToDate);
	}

	@Then("the system should prevent saving and display validation for an invalid available date range")
	public void the_system_should_prevent_saving_and_display_validation_for_an_invalid_available_date_range() {
		boolean rejected = page().wasLastDatePreventedByCalendar()
				|| ((page().isErrorOrValidationDisplayed() || page().isModifyModalOpen())
						&& !page().isSuccessToastDisplayed());
		Assert.assertTrue(rejected,
				"APP BUG (Invalid date range saved on Edit): Accepted Available Date From later than To! Toast: '"
						+ page().getLastToast() + "' | Errors: " + page().getAllVisibleErrorMessages());
	}

	// @PHW023 - Lunch break overlapping a booked appointment slot
	@Given("a patient appointment is already booked for a specific slot on {string}")
	public void a_patient_appointment_is_already_booked_for_a_specific_slot_on(String screenName) {
		a_physician_has_active_working_hours_and_a_patient_appointment_is_booked(screenName);
	}

	@When("the user opens Physician Working Hours for that physician and location")
	public void the_user_opens_physician_working_hours_for_that_physician_and_location() {
		the_user_opens_that_physician_working_hours_record_for_editing();
	}

	@When("configures lunch break timings overlapping the already booked appointment slot and clicks {string}")
	public void configures_lunch_break_timings_overlapping_the_already_booked_appointment_slot_and_clicks(String buttonText) {
		String hr = bookedSlot.getOrDefault("hr", "09");
		String ampm = bookedSlot.getOrDefault("ampm", "AM");
		if (hr == null || hr.isEmpty()) {
			hr = "09";
		}
		if (ampm == null || ampm.isEmpty()) {
			ampm = "AM";
		}
		String paddedHr = hr.length() == 1 ? "0" + hr : hr;
		int nextHrInt = Integer.parseInt(paddedHr) % 12 + 1;
		String nextHr = nextHrInt < 10 ? "0" + nextHrInt : String.valueOf(nextHrInt);
		String nextAmpm = ("11".equals(paddedHr) && "AM".equalsIgnoreCase(ampm)) ? "PM" : ampm;

		page().selectTime("lunchFrom", paddedHr, "00", ampm);
		page().selectTime("lunchTo", nextHr, "00", nextAmpm);
		page().clickSave();
	}

	@Then("the system should prevent saving and display validation that the slot already has a booked appointment")
	public void the_system_should_prevent_saving_and_display_validation_that_the_slot_already_has_a_booked_appointment() {
		boolean rejected = page().isErrorOrValidationDisplayed() && !page().isSuccessToastDisplayed();
		Assert.assertTrue(rejected,
				"APP BUG (Lunch break over booked appointment allowed): Saved lunch break overlapping booked slot "
						+ bookedSlot + "! Toast: '" + page().getLastToast() + "'");
	}

	// @PHW024 - Inactive working hours should produce no bookable slots
	@Given("the user creates a Physician Working Hours record with Status set to {string} using faker")
	public void the_user_creates_a_physician_working_hours_record_with_status_set_to_using_faker(String status) {
		selectedFromDate = page().generateFutureStartDate(65, 80);
		selectedToDate = selectedFromDate.plusDays(4);
		activeRecord.clear();
		activeRecord.putAll(page().createWorkingHoursRecord(
				"NEW VALUE HOSPITAL",
				"Dr Ramesh Babu",
				Collections.singletonList(page().dayNameFor(selectedFromDate)),
				selectedFromDate,
				selectedToDate,
				"09", "00", "AM",
				"05", "00", "PM",
				status,
				page().generateFakerRemarks()));
	}

	@When("the user opens {string} and selects that location, physician, and configured date")
	public void the_user_opens_and_selects_that_location_physician_and_configured_date(String screenName) {
		apptPage = page().openScheduleAppointmentPage();
		page().selectLocationPhysicianAndDateOnScheduleAppointment(
				apptPage, activeRecord.get("location"), activeRecord.get("physician"), selectedFromDate);
		page().clickDisplayOnScheduleAppointment(apptPage);
	}

	@Then("no bookable appointment slots should be available for that inactive schedule")
	public void no_bookable_appointment_slots_should_be_available_for_that_inactive_schedule() {
		int slots = page().getAvailableSlotsForDateOnGrid(selectedFromDate);
		Assert.assertEquals(slots, 0,
				"APP BUG (Inactive schedule slots visible): Found " + slots
						+ " bookable slot(s) on " + selectedFromDate.format(PhysicianWorkingHoursPage.UI_DATE_FMT)
						+ " for Inactive working hours");
	}

	// @PHW025 - Slots open only within configured Available Date range
	@Given("the user creates Physician Working Hours for a specific hospital, physician, days of week, and a defined {string} and {string} range using faker")
	public void the_user_creates_physician_working_hours_for_defined_date_range(String fromField, String toField) {
		selectedFromDate = LocalDate.now().plusDays(2);
		selectedToDate = selectedFromDate.plusDays(2);
		List<String> days = Arrays.asList(
				page().dayNameFor(selectedFromDate),
				page().dayNameFor(selectedFromDate.plusDays(1)),
				page().dayNameFor(selectedToDate));
		activeRecord.clear();
		activeRecord.putAll(page().createWorkingHoursRecord(
				"NEW VALUE HOSPITAL",
				"Dr Karan Appi",
				days,
				selectedFromDate,
				selectedToDate,
				"09", "00", "AM",
				"05", "00", "PM",
				"Active",
				page().generateFakerRemarks()));
	}

	@When("the user opens {string} for that hospital and physician")
	public void the_user_opens_for_that_hospital_and_physician(String screenName) {
		apptPage = page().openScheduleAppointmentPage();
		page().selectLocationPhysicianAndDateOnScheduleAppointment(
				apptPage, activeRecord.get("location"), activeRecord.get("physician"), selectedFromDate);
		page().clickDisplayOnScheduleAppointment(apptPage);
	}

	@Then("appointment slots should be displayed as available on dates within the configured date range")
	public void appointment_slots_should_be_displayed_as_available_on_dates_within_the_configured_date_range() {
		int inRangeSlots = page().getAvailableSlotsForDateOnGrid(selectedFromDate);
		Assert.assertTrue(inRangeSlots > 0,
				"Expected available appointment slots within configured range on "
						+ selectedFromDate.format(PhysicianWorkingHoursPage.UI_DATE_FMT)
						+ ", but found 0");
	}

	@Then("appointment slots should not be available on dates outside the configured date range")
	public void appointment_slots_should_not_be_available_on_dates_outside_the_configured_date_range() {
		LocalDate outsideDate = selectedToDate.plusDays(14);
		page().selectLocationPhysicianAndDateOnScheduleAppointment(
				apptPage, activeRecord.get("location"), activeRecord.get("physician"), outsideDate);
		page().clickDisplayOnScheduleAppointment(apptPage);
		int outsideSlots = page().getAvailableSlotsForDateOnGrid(outsideDate);
		Assert.assertEquals(outsideSlots, 0,
				"APP BUG (Slots shown outside Available Date range): Found " + outsideSlots
						+ " available slot(s) on outside date " + outsideDate.format(PhysicianWorkingHoursPage.UI_DATE_FMT));
	}

	// ============================================================================
	// END-TO-END FLOW (@PHW026: Create Physician -> PWH -> Schedule Appointment)
	// ============================================================================

	@Given("the user creates a new physician associated with a valid hospital using faker")
	public void the_user_creates_a_new_physician_associated_with_a_valid_hospital_using_faker() {
		Map<String, String> phys = page().createNewPhysicianForE2E("NEW VALUE HOSPITAL");
		Assert.assertTrue(phys.getOrDefault("errors", "").isEmpty(),
				"Failed to create new Physician for E2E flow. Errors: " + phys.get("errors")
						+ " | Toast: '" + phys.get("toast") + "'");
		activeRecord.clear();
		activeRecord.put("location", phys.get("location"));
		activeRecord.put("physicianFirstName", phys.get("firstName"));
		activeRecord.put("physicianLastName", phys.get("lastName"));
		activeRecord.put("physician", phys.get("firstName"));
	}

	@When("the user creates active Physician Working Hours for the newly created physician using faker")
	public void the_user_creates_active_physician_working_hours_for_the_newly_created_physician_using_faker() {
		selectedFromDate = LocalDate.now().plusDays(1);
		selectedToDate = selectedFromDate.plusDays(6);
		Map<String, String> rec = page().createWorkingHoursRecord(
				activeRecord.get("location"),
				activeRecord.get("physicianFirstName"),
				PhysicianWorkingHoursPage.allSevenDays(),
				selectedFromDate,
				selectedToDate,
				"09", "00", "AM",
				"05", "00", "PM",
				"Active",
				page().generateFakerRemarks());
		Assert.assertEquals(page().getVisibleFieldErrorCount(), 0,
				"Validation errors creating PWH for new physician: " + page().getAllVisibleErrorMessages());
		Assert.assertTrue(page().isSuccessToastDisplayed(),
				"Expected confirmation toast creating PWH for new physician, got: '" + page().getLastToast() + "'");
		activeRecord.putAll(rec);
	}

	@Then("saved working hour records should be displayed for the newly created physician in {string}")
	public void saved_working_hour_records_should_be_displayed_for_the_newly_created_physician_in(String screenName) {
		page().selectPhysicianOnSearch(activeRecord.get("physicianFirstName"));
		Assert.assertTrue(page().getSearchRowCount() >= 1,
				"No saved Physician Working Hours displayed for newly created physician '"
						+ activeRecord.get("physician") + "'");
	}

	@When("the user opens {string} for the newly created physician and configured date")
	public void the_user_opens_for_the_newly_created_physician_and_configured_date(String screenName) {
		apptPage = page().openScheduleAppointmentPage();
		page().selectLocationPhysicianAndDateOnScheduleAppointment(
				apptPage, activeRecord.get("location"), activeRecord.get("physicianFirstName"), selectedFromDate);
		page().clickDisplayOnScheduleAppointment(apptPage);
	}

	@Then("available appointment slots should be displayed for the newly created physician")
	public void available_appointment_slots_should_be_displayed_for_the_newly_created_physician() {
		int slots = page().getAvailableSlotsForDateOnGrid(selectedFromDate);
		Assert.assertTrue(slots > 0 || apptPage.getAvailableSlotCount() > 0,
				"Expected available slots on Schedule Appointment for newly created physician '"
						+ activeRecord.get("physician") + "' on "
						+ selectedFromDate.format(PhysicianWorkingHoursPage.UI_DATE_FMT)
						+ ", but found 0");
	}

	@When("the user books a patient appointment for the newly created physician on an available slot")
	public void the_user_books_a_patient_appointment_for_the_newly_created_physician_on_an_available_slot() {
		bookedSlot.clear();
		bookedSlot.putAll(page().bookAppointmentForSchedule(
				apptPage, activeRecord.get("location"), activeRecord.get("physicianFirstName"), selectedFromDate));
	}

	@Then("the patient appointment should be booked successfully for the newly created physician")
	public void the_patient_appointment_should_be_booked_successfully_for_the_newly_created_physician() {
		Assert.assertFalse(bookedSlot.isEmpty(),
				"Could not select/book an available slot for newly created physician '" + activeRecord.get("physician") + "'");
		Assert.assertFalse(bookedSlot.getOrDefault("appDate", "").isEmpty(),
				"Appointment date was not populated when booking slot for newly created physician");
	}
}
