package com.egypt.step;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.testng.Assert;

import com.egypt.page.BumpOutPage;
import com.egypt.page.PhysicianWorkingHoursPage;
import com.egypt.page.ScheduleAppointmentPage;
import com.egypt.utills.BaseClass;

import io.cucumber.java.en.*;

/**
 * Step definitions for Bump Out (@BumpOut: @BO001 - @BO015).
 * Delegates all UI, CI/CD Explicit/FluentWait, Faker data, and cross-module workflows to BumpOutPage,
 * PhysicianWorkingHoursPage, and ScheduleAppointmentPage.
 *
 * Note: Shared steps `the user is logged into the HRMS application and navigates to {string}`,
 * `the user clicks {string}`, and `clicks {string}` are defined in TC009_PhysicianWorkingHours_StepDefination
 * with URL-aware delegation to BumpOutPage when on /system/bump/.
 */
public class TC018_BumpOut_StepDefination extends BaseClass {

	private BumpOutPage bumpPage;
	private PhysicianWorkingHoursPage pwhPage;
	private ScheduleAppointmentPage apptPage;

	private String selectedPhysician = "";
	private String selectedLocation = "";
	private String hospitalA = "";
	private String hospitalB = "";
	private LocalDate fromDate;
	private LocalDate toDate;
	private String inactiveEntityType = "";
	private String inactiveEntityName = "";
	private final Map<String, String> savedBump = new LinkedHashMap<>();
	private final Map<String, String> bookedAppt = new LinkedHashMap<>();

	private BumpOutPage page() {
		if (bumpPage == null) {
			bumpPage = new BumpOutPage(driver);
		}
		return bumpPage;
	}

	private PhysicianWorkingHoursPage pwh() {
		if (pwhPage == null) {
			pwhPage = new PhysicianWorkingHoursPage(driver);
		}
		return pwhPage;
	}

	// ---------------- Background & Navigation (@BO001 - @BO003) ----------------

	@Given("opens the {string} module")
	public void opens_the_module(String moduleName) {
		page().openBumpOutFromSidebar();
	}

	@When("the user opens the {string} page")
	public void the_user_opens_the_page(String pageName) {
		page().openCreateBumpOutPage(false);
	}

	@When("the user opens the {string} page again")
	public void the_user_opens_the_page_again(String pageName) {
		page().openCreateBumpOutPage(true);
	}

	@Given("the user is on the {string} page")
	public void the_user_is_on_the_page(String pageName) {
		page().openCreateBumpOutPage(false);
		Assert.assertTrue(page().isCreateBumpOutPageDisplayed(),
				"Create Bump Out page is not displayed. URL: " + getApplnUrl());
	}

	@Then("the {string} page should be displayed without errors")
	public void the_page_should_be_displayed_without_errors(String pageName) {
		Assert.assertTrue(page().isCreateFormComplete(),
				"Create Bump Out form did not load completely with all fields & buttons. URL: " + getApplnUrl());
		Assert.assertEquals(page().getVisibleFieldErrorCount(), 0,
				"Unexpected validation errors on Create Bump Out load: " + page().getAllVisibleErrorMessages());
	}

	@Then("the Bump Out search page should open without displaying a {string} screen or {string} error")
	public void the_bump_out_search_page_should_open_without_404_error(String errorTitle, String errorPath) {
		Assert.assertFalse(page().is404Displayed(),
				"APP BUG (Back to Search 404): Navigating via Back to Search displayed '"
						+ errorTitle + "' / '" + errorPath + "'. Page text: " + page().getMainText());
	}

	// ---------------- Create, Mandatory & Reset (@BO002, @BO004, @BO005) ----------------

	@When("the user selects a valid physician and location")
	public void the_user_selects_a_valid_physician_and_location() {
		selectedPhysician = page().selectDropdownById("doid", "Dr Karan Appi", true);
		selectedLocation = page().selectDropdownById("oid", "NEW VALUE HOSPITAL", true);
		Assert.assertFalse(selectedPhysician.isEmpty(), "Unable to select a valid physician");
		Assert.assertFalse(selectedLocation.isEmpty(), "Unable to select a valid location");
	}

	@When("selects a valid future date range")
	public void selects_a_valid_future_date_range() {
		fromDate = page().generateFutureDate(25, 45);
		toDate = fromDate.plusDays(2);
		page().enterDate("cfdate", fromDate);
		page().enterDate("ctdate", toDate);
	}

	@When("enters valid remarks")
	public void enters_valid_remarks() {
		page().enterRemarks(page().generateRemarks());
	}

	@Then("a success notification confirming the provider Bump Out was saved should be displayed")
	public void a_success_notification_confirming_the_provider_bump_out_was_saved_should_be_displayed() {
		Assert.assertEquals(page().getVisibleFieldErrorCount(), 0,
				"Unexpected field errors on Bump Out Submit: " + page().getAllVisibleErrorMessages());
		Assert.assertTrue(page().isSuccessToastDisplayed(),
				"Expected success notification after saving Bump Out, but toast was: '" + page().getLastToast() + "'");
	}

	@When("the user leaves mandatory fields blank and clicks {string}")
	public void the_user_leaves_mandatory_fields_blank_and_clicks(String buttonText) {
		page().clickReset();
		page().clickSubmit();
	}

	@Then("required field validation messages should be displayed and no Bump Out record should be saved")
	public void required_field_validation_messages_should_be_displayed_and_no_bump_out_record_should_be_saved() {
		Assert.assertTrue(page().getVisibleFieldErrorCount() > 0 || page().isRejectionOrValidationDisplayed(),
				"Expected required field validation messages when mandatory Bump Out fields are blank. Errors: "
						+ page().getAllVisibleErrorMessages() + " | Toast: '" + page().getLastToast() + "'");
		Assert.assertFalse(page().isSuccessToastDisplayed(),
				"Blank Bump Out form was unexpectedly saved! Toast: '" + page().getLastToast() + "'");
	}

	@When("populates the date range and remarks")
	public void populates_the_date_range_and_remarks() {
		selects_a_valid_future_date_range();
		enters_valid_remarks();
	}

	@Then("entered form fields should be cleared or reset to default values")
	public void entered_form_fields_should_be_cleared_or_reset_to_default_values() {
		Assert.assertTrue(page().getDateValue("cfdate").isEmpty(), "Available Date From was not cleared on Reset");
		Assert.assertTrue(page().getDateValue("ctdate").isEmpty(), "To date was not cleared on Reset");
		Assert.assertTrue(page().getRemarks().isEmpty(), "Remarks were not cleared on Reset");
	}

	// ---------------- Validation & Negative Scenarios (@BO006 - @BO010) ----------------

	@When("selects an {string} and an earlier {string} date")
	public void selects_an_and_an_earlier_date(String fromField, String toField) {
		fromDate = page().generateFutureDate(20, 35);
		toDate = fromDate.minusDays(5);
		page().enterDate("cfdate", fromDate);
		page().enterDate("ctdate", toDate);
		page().enterRemarks(page().generateRemarks());
	}

	@Then("the system should prevent saving the invalid date range and display a validation message")
	public void the_system_should_prevent_saving_the_invalid_date_range_and_display_a_validation_message() {
		boolean rejected = page().wasLastDateBlockedByCalendar()
				|| (page().isRejectionOrValidationDisplayed() && !page().isSuccessToastDisplayed());
		Assert.assertTrue(rejected,
				"APP BUG (Invalid Bump Out date range accepted): Saved To date earlier than Available Date From! Toast: '"
						+ page().getLastToast() + "' | Errors: " + page().getAllVisibleErrorMessages());
	}

	@Given("a valid Bump Out record already exists for a physician, location, and future date range")
	public void a_valid_bump_out_record_already_exists_for_a_physician_location_and_future_date_range() {
		fromDate = page().generateFutureDate(50, 70);
		toDate = fromDate.plusDays(3);
		savedBump.clear();
		savedBump.putAll(page().createBumpOutRecord(
				"Dr Karan Appi", "NEW VALUE HOSPITAL", fromDate, toDate, page().generateRemarks()));
		selectedPhysician = savedBump.get("physician");
		selectedLocation = savedBump.get("location");
	}

	@When("enters the same physician, location, and date range")
	public void enters_the_same_physician_location_and_date_range() {
		page().selectDropdownById("doid", selectedPhysician, false);
		page().selectDropdownById("oid", selectedLocation, false);
		page().enterDate("cfdate", fromDate);
		page().enterDate("ctdate", toDate);
		page().enterRemarks("Duplicate Bump Out check");
	}

	@Then("the system should prevent saving the duplicate Bump Out entry and display a validation message")
	public void the_system_should_prevent_saving_the_duplicate_bump_out_entry_and_display_a_validation_message() {
		boolean rejected = page().isRejectionOrValidationDisplayed() && !page().isSuccessToastDisplayed();
		Assert.assertTrue(rejected,
				"APP BUG (Duplicate Bump Out allowed): Saved exact duplicate Bump Out record! Toast: '"
						+ page().getLastToast() + "' | Errors: " + page().getAllVisibleErrorMessages());
	}

	@Given("an existing Bump Out record is saved for a physician and location over a future date range")
	public void an_existing_bump_out_record_is_saved_for_a_physician_and_location_over_a_future_date_range() {
		fromDate = page().generateFutureDate(75, 95);
		toDate = fromDate.plusDays(5);
		savedBump.clear();
		savedBump.putAll(page().createBumpOutRecord(
				"Dr Karan Appi", "NEW VALUE HOSPITAL", fromDate, toDate, page().generateRemarks()));
		selectedPhysician = savedBump.get("physician");
		selectedLocation = savedBump.get("location");
	}

	@When("the user opens the {string} page for the same physician and location")
	public void the_user_opens_the_page_for_the_same_physician_and_location(String pageName) {
		page().openCreateBumpOutPage(true);
		page().selectDropdownById("doid", selectedPhysician, false);
		page().selectDropdownById("oid", selectedLocation, false);
	}

	@When("enters a partially overlapping date range")
	public void enters_a_partially_overlapping_date_range() {
		// Overlap starts 2 days into existing range and extends 3 days past it
		LocalDate overlapFrom = fromDate.plusDays(2);
		LocalDate overlapTo = toDate.plusDays(3);
		page().enterDate("cfdate", overlapFrom);
		page().enterDate("ctdate", overlapTo);
		page().enterRemarks("Partially overlapping Bump Out check");
	}

	@Then("the system should detect the overlapping date range and prevent saving with a validation error")
	public void the_system_should_detect_the_overlapping_date_range_and_prevent_saving_with_a_validation_error() {
		boolean rejected = page().isRejectionOrValidationDisplayed() && !page().isSuccessToastDisplayed();
		Assert.assertTrue(rejected,
				"APP BUG (Overlapping Bump Out allowed): Saved partially overlapping Bump Out range! Toast: '"
						+ page().getLastToast() + "' | Errors: " + page().getAllVisibleErrorMessages());
	}

	@When("selects a past date earlier than today in {string}")
	public void selects_a_past_date_earlier_than_today_in(String fieldName) {
		fromDate = page().generatePastDate(5, 12);
		toDate = fromDate.plusDays(1);
		page().enterDate("cfdate", fromDate);
		if (!page().wasLastDateBlockedByCalendar()) {
			page().enterDate("ctdate", toDate);
		}
		page().enterRemarks("Past date Bump Out check");
	}

	@Then("past dates should be disabled or the system should prevent submission with a validation error")
	public void past_dates_should_be_disabled_or_the_system_should_prevent_submission_with_a_validation_error() {
		boolean rejected = page().wasLastDateBlockedByCalendar()
				|| (page().isRejectionOrValidationDisplayed() && !page().isSuccessToastDisplayed());
		Assert.assertTrue(rejected,
				"APP BUG (Past date Bump Out allowed): Saved Bump Out for past date "
						+ fromDate.format(BumpOutPage.UI_DATE_FMT) + "! Toast: '" + page().getLastToast() + "'");
	}

	@Given("a {string} is set to status {string}")
	public void a_is_set_to_status(String entityType, String status) {
		inactiveEntityType = entityType.toLowerCase();
		if (inactiveEntityType.contains("physician")) {
			inactiveEntityName = page().createAndDeactivatePhysician();
		} else {
			inactiveEntityName = page().findOrPrepareInactiveLocation();
		}
		Assert.assertNotNull(inactiveEntityName, "Failed to prepare/verify an Inactive " + entityType);
		Assert.assertFalse(inactiveEntityName.trim().isEmpty(), "Inactive " + entityType + " name must not be empty");
	}

	@Then("the inactive {string} should not be selectable or submission for it should be blocked")
	public void the_inactive_should_not_be_selectable_or_submission_for_it_should_be_blocked(String entityType) {
		String targetField = entityType.toLowerCase().contains("physician") ? "doid" : "oid";
		String otherField = "doid".equals(targetField) ? "oid" : "doid";

		// Verify the dropdown actually loaded real options before checking exclusion of the inactive entity
		List<String> loadedOptions = page().getDropdownOptions(targetField);
		Assert.assertFalse(loadedOptions.isEmpty(),
				"Bump Out " + entityType + " dropdown failed to load any options");

		String selected = page().selectDropdownById(targetField, inactiveEntityName, false);
		if (selected.isEmpty()) {
			// Real Inactive entity (verified Inactive on QA) is properly hidden/not selectable -> PASS!
			return;
		}
		// Entity WAS selectable -> verify submission is blocked
		page().selectDropdownById(otherField, "", true);
		LocalDate start = page().generateFutureDate(15, 25);
		page().enterDate("cfdate", start);
		page().enterDate("ctdate", start.plusDays(1));
		page().enterRemarks("Inactive entity Bump Out check");
		page().clickSubmit();
		boolean blocked = page().isRejectionOrValidationDisplayed() && !page().isSuccessToastDisplayed();
		Assert.assertTrue(blocked,
				"APP BUG (Inactive " + entityType + " allowed in Bump Out): Inactive '" + inactiveEntityName
						+ "' was selectable AND saved! Toast: '" + page().getLastToast() + "'");
	}

	// ---------------- End-to-End (E2E) Cross-Module Scenarios (@BO011 - @BO015) ----------------

	// @BO011 - Same-day Bump Out blocks Schedule Appointment booking
	@Given("a physician has active Physician Working Hours configured from {string} to {string} at the primary hospital for today")
	public void a_physician_has_active_pwh_configured_for_today(String fromTime, String toTime) {
		fromDate = LocalDate.now();
		toDate = fromDate;
		Map<String, String> phys = pwh().createNewPhysicianForE2E("NEW VALUE HOSPITAL");
		selectedPhysician = phys.get("firstName");
		selectedLocation = "NEW VALUE HOSPITAL";
		pwh().createWorkingHoursRecord(
				selectedLocation,
				selectedPhysician,
				Collections.singletonList(pwh().dayNameFor(fromDate)),
				fromDate,
				fromDate.plusDays(1),
				"09", "00", "AM",
				"09", "00", "PM",
				"Active",
				"E2E BO011 active working hours for today");
	}

	@When("the user creates and saves a Bump Out for that physician and hospital for today with valid remarks")
	public void the_user_creates_and_saves_a_bump_out_for_that_physician_and_hospital_for_today() {
		savedBump.clear();
		savedBump.putAll(page().createBumpOutRecord(
				selectedPhysician, selectedLocation, fromDate, fromDate, "Same-day E2E Bump Out"));
		Assert.assertTrue(page().isSuccessToastDisplayed(),
				"Failed to save same-day Bump Out. Toast: '" + page().getLastToast() + "'");
	}

	@When("navigates to {string} for the same physician, hospital, and date")
	public void navigates_to_for_the_same_physician_hospital_and_date(String screenName) {
		apptPage = pwh().openScheduleAppointmentPage();
		pwh().selectLocationPhysicianAndDateOnScheduleAppointment(apptPage, selectedLocation, selectedPhysician, fromDate);
		pwh().clickDisplayOnScheduleAppointment(apptPage);
	}

	@Then("the physician should not be available for new appointment bookings on the Bump Out date")
	public void the_physician_should_not_be_available_for_new_appointment_bookings_on_the_bump_out_date() {
		int available = pwh().getAvailableSlotsForDateOnGrid(fromDate);
		Assert.assertEquals(available, 0,
				"APP BUG (Bump Out did not block Schedule Appointment): Found " + available
						+ " available slot(s) on Bump Out date " + fromDate.format(BumpOutPage.UI_DATE_FMT));
	}

	// @BO012 - Bump Out conflicts with Physician Leave Detail
	@Given("a physician has an approved leave record in {string} for a future date range")
	public void a_physician_has_an_approved_leave_record_in_for_a_future_date_range(String moduleName) {
		fromDate = page().generateFutureDate(35, 50);
		toDate = fromDate.plusDays(4);
		selectedPhysician = "Dr Karan Appi";
		selectedLocation = "NEW VALUE HOSPITAL";
		page().createPhysicianLeaveRecord(selectedPhysician, fromDate, toDate, "Annual Approved Leave");
	}

	@When("the user navigates to {string} and selects the same physician and location")
	public void the_user_navigates_to_and_selects_the_same_physician_and_location(String pageName) {
		page().openCreateBumpOutPage(true);
		page().selectDropdownById("doid", selectedPhysician, true);
		page().selectDropdownById("oid", selectedLocation, true);
	}

	@When("selects an overlapping date range within the physician's leave period")
	public void selects_an_overlapping_date_range_within_the_physician_s_leave_period() {
		page().enterDate("cfdate", fromDate.plusDays(1));
		page().enterDate("ctdate", toDate.minusDays(1));
	}

	@When("enters valid remarks and clicks {string}")
	public void enters_valid_remarks_and_clicks(String buttonText) {
		page().enterRemarks(page().generateRemarks());
		page().clickSubmit();
	}

	@Then("the system should prevent saving the Bump Out record and display a leave conflict validation message")
	public void the_system_should_prevent_saving_the_bump_out_record_and_display_a_leave_conflict_validation_message() {
		boolean rejected = page().isRejectionOrValidationDisplayed() && !page().isSuccessToastDisplayed();
		Assert.assertTrue(rejected,
				"APP BUG (Bump Out allowed during approved leave): Saved Bump Out overlapping leave dates! Toast: '"
						+ page().getLastToast() + "'");
	}

	// @BO013 - Prevent Bump Out when physician has no working hours configured
	@Given("a physician has no configured working hours in {string} for a selected location and future date")
	public void a_physician_has_no_configured_working_hours_in_for_a_selected_location_and_future_date(String moduleName) {
		Map<String, String> phys = pwh().createNewPhysicianForE2E("NEW VALUE HOSPITAL");
		selectedPhysician = phys.get("firstName");
		selectedLocation = "NEW VALUE HOSPITAL";
		fromDate = page().generateFutureDate(40, 55);
		toDate = fromDate.plusDays(1);
	}

	@When("the user opens {string} and selects that physician, location, and date")
	public void the_user_opens_and_selects_that_physician_location_and_date(String pageName) {
		page().openCreateBumpOutPage(true);
		page().selectDropdownById("doid", selectedPhysician, false);
		page().selectDropdownById("oid", selectedLocation, true);
		page().enterDate("cfdate", fromDate);
		page().enterDate("ctdate", toDate);
	}

	@Then("the system should prevent creating the Bump Out record and display a missing working hours validation message")
	public void the_system_should_prevent_creating_the_bump_out_record_and_display_a_missing_working_hours_validation_message() {
		boolean rejected = page().isRejectionOrValidationDisplayed() && !page().isSuccessToastDisplayed();
		Assert.assertTrue(rejected,
				"APP BUG (Bump Out allowed without working hours): Saved Bump Out for physician '" + selectedPhysician
						+ "' with zero working hours configured! Toast: '" + page().getLastToast() + "'");
	}

	// @BO014 - Bump Out at Hospital A must not block Hospital B availability
	@Given("a physician has active working hours from {string} to {string} at both {string} and {string}")
	public void a_physician_has_active_working_hours_at_both_hospitals(
			String fromTime, String toTime, String hospA, String hospB) {
		fromDate = LocalDate.now().plusDays(2);
		toDate = fromDate.plusDays(3);
		Map<String, String> phys = pwh().createNewPhysicianForE2E("NEW VALUE HOSPITAL");
		selectedPhysician = phys.get("firstName");

		// Pick 2 distinct available hospitals from Bump Out Location dropdown
		page().openCreateBumpOutPage(true);
		List<String> locs = page().getDropdownOptions("oid");
		hospitalA = "NEW VALUE HOSPITAL";
		hospitalB = "";
		for (String l : locs) {
			if (!l.equalsIgnoreCase(hospitalA)) {
				hospitalB = l;
				break;
			}
		}
		Assert.assertFalse(hospitalB.isEmpty(), "Could not find a second hospital location for multi-hospital E2E test");

		List<String> days = Arrays.asList(
				pwh().dayNameFor(fromDate),
				pwh().dayNameFor(fromDate.plusDays(1)),
				pwh().dayNameFor(fromDate.plusDays(2)));
		pwh().createWorkingHoursRecord(hospitalA, selectedPhysician, days, fromDate, toDate,
				"09", "00", "AM", "05", "00", "PM", "Active", "E2E BO014 Hospital A");
		pwh().createWorkingHoursRecord(hospitalB, selectedPhysician, days, fromDate, toDate,
				"09", "00", "AM", "05", "00", "PM", "Active", "E2E BO014 Hospital B");
	}

	@When("the user creates a Bump Out for the physician at {string} on a future date")
	public void the_user_creates_a_bump_out_for_the_physician_at_on_a_future_date(String hospLabel) {
		page().createBumpOutRecord(selectedPhysician, hospitalA, fromDate, fromDate, "Bump Out at Hospital A only");
	}

	@When("navigates to {string} to check availability for the same physician at {string} on that date")
	public void navigates_to_to_check_availability_for_the_same_physician_at_on_that_date(String screenName, String hospLabel) {
		apptPage = pwh().openScheduleAppointmentPage();
		pwh().selectLocationPhysicianAndDateOnScheduleAppointment(apptPage, hospitalB, selectedPhysician, fromDate);
		pwh().clickDisplayOnScheduleAppointment(apptPage);
	}

	@Then("{string} appointment slots should remain available and unaffected by the {string} Bump Out")
	public void appointment_slots_should_remain_available_and_unaffected(String hospBLabel, String hospALabel) {
		int slotsAtB = pwh().getAvailableSlotsForDateOnGrid(fromDate);
		Assert.assertTrue(slotsAtB > 0 || apptPage.getAvailableSlotCount() > 0,
				"APP BUG (Cross-hospital Bump Out bleed): Hospital B ('" + hospitalB
						+ "') lost all available slots after Bump Out at Hospital A ('" + hospitalA + "')");
	}

	// @BO015 - Bump Out over already booked patient appointment
	@Given("a physician has active working hours from {string} to {string} and a patient appointment is booked on {string} for a future date")
	public void a_physician_has_active_working_hours_and_a_patient_appointment_is_booked(
			String fromTime, String toTime, String screenName) {
		fromDate = LocalDate.now().plusDays(1);
		toDate = fromDate.plusDays(4);
		selectedPhysician = "Dr Karan Appi";
		selectedLocation = "NEW VALUE HOSPITAL";
		pwh().createWorkingHoursRecord(
				selectedLocation,
				selectedPhysician,
				Arrays.asList(pwh().dayNameFor(fromDate), pwh().dayNameFor(fromDate.plusDays(1))),
				fromDate,
				toDate,
				"09", "00", "AM",
				"05", "00", "PM",
				"Active",
				"E2E BO015 active schedule");
		apptPage = pwh().openScheduleAppointmentPage();
		bookedAppt.clear();
		bookedAppt.putAll(pwh().bookAppointmentForSchedule(apptPage, selectedLocation, selectedPhysician, fromDate));
	}

	@When("the user navigates to {string} for that physician, location, and booked date")
	public void the_user_navigates_to_for_that_physician_location_and_booked_date(String pageName) {
		page().openCreateBumpOutPage(true);
		page().selectDropdownById("doid", selectedPhysician, true);
		page().selectDropdownById("oid", selectedLocation, true);
		page().enterDate("cfdate", fromDate);
		page().enterDate("ctdate", fromDate);
	}

	@Then("the system should prevent saving or display a warning for existing booked patient appointments")
	public void the_system_should_prevent_saving_or_display_a_warning_for_existing_booked_patient_appointments() {
		boolean handled = page().isRejectionOrValidationDisplayed() && !page().isSuccessToastDisplayed();
		Assert.assertTrue(handled,
				"APP BUG (Bump Out allowed over booked appointment): Saved Bump Out without warning for booked slot "
						+ bookedAppt + "! Toast: '" + page().getLastToast() + "'");
	}
}
