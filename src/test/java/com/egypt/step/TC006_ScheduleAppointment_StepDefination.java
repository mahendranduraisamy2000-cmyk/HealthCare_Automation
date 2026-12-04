package com.egypt.step;

import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;

import com.egypt.page.ScheduleAppointmentPage;
import com.egypt.utills.BaseClass;

import io.cucumber.java.en.*;
import net.datafaker.Faker;

public class TC006_ScheduleAppointment_StepDefination extends BaseClass {

	private static final Faker FAKER = new Faker(Locale.ENGLISH);
	private final Map<String, String> fakerCache = new HashMap<>();

	ScheduleAppointmentPage saPage;
	private List<String> capturedDropdownOptions;
	private List<String> initialGridHeaders;
	private String initialPhysician;

	private String resolveFaker(String value) {
		if (value == null) return "";
		if (!value.startsWith("${faker.") || !value.endsWith("}")) {
			return value;
		}
		return fakerCache.computeIfAbsent(value, k -> {
			switch (k) {
				case "${faker.nonExistentPatient}":
					return "NoSuchPat" + FAKER.number().digits(8);
				case "${faker.comment}":
					return "QA Appt " + FAKER.lorem().word() + " " + FAKER.number().digits(4);
				default:
					return value;
			}
		});
	}

	private ScheduleAppointmentPage page() {
		if (saPage == null) {
			saPage = new ScheduleAppointmentPage(driver);
		}
		return saPage;
	}

	// ---------- Access, Layout & Navigation ----------
	@Given("User opens Schedule Appointment URL directly without logging in")
	public void user_opens_schedule_appointment_url_directly_without_logging_in() {
		saPage = new ScheduleAppointmentPage(driver);
		saPage.openDirectUrlWithoutLogin();
	}

	@Then("User should be redirected to login page for Schedule Appointment")
	public void user_should_be_redirected_to_login_page_for_schedule_appointment() {
		Assert.assertTrue(
			getApplnUrl().contains("/login"),
			"Expected unauthenticated redirect to /login, found: " + getApplnUrl()
		);
	}

	@When("User navigates to Schedule Appointment page")
	public void user_navigates_to_schedule_appointment_page() {
		saPage = new ScheduleAppointmentPage(driver);
		saPage.navigateToScheduleAppointment();
	}

	@Then("Schedule Appointment page should open with breadcrumb {string}")
	public void schedule_appointment_page_should_open_with_breadcrumb(String expectedBreadcrumb) {
		Assert.assertTrue(getApplnUrl().contains("/appointment/new-horizontal"), "Unexpected URL: " + getApplnUrl());
		Assert.assertTrue(
			page().getBreadcrumbText().contains(expectedBreadcrumb),
			"Expected breadcrumb containing '" + expectedBreadcrumb + "', found: " + page().getBreadcrumbText()
		);
	}

	@Then("all Schedule Appointment layout sections should be displayed")
	public void all_schedule_appointment_layout_sections_should_be_displayed() {
		Assert.assertTrue(
			page().areAllMainLayoutSectionsDisplayed(),
			"Expected search form, action buttons, balance/copay/status row, Follow Up Config, weekly grid, and slot panel to display."
		);
	}

	@When("User clicks Home in Schedule Appointment breadcrumb")
	public void user_clicks_home_in_schedule_appointment_breadcrumb() {
		page().clickBreadcrumbHome();
	}

	@Then("User should navigate to Schedule Appointment target URL containing {string}")
	public void user_should_navigate_to_target_url(String expectedPath) {
		new WebDriverWait(driver, Duration.ofSeconds(15))
			.until(ExpectedConditions.urlContains(expectedPath));
		Assert.assertTrue(
			getApplnUrl().contains(expectedPath),
			"Expected URL to contain '" + expectedPath + "', found: " + getApplnUrl()
		);
	}

	// ---------- Patient Search & Selection ----------
	@When("User enters {string} into Schedule Appointment field {string}")
	public void user_enters_into_schedule_appointment_field(String value, String fieldId) {
		page().enterFieldById(fieldId, resolveFaker(value));
	}

	@When("User clicks Schedule Appointment button {string}")
	public void user_clicks_schedule_appointment_button(String buttonText) {
		page().clickButton(buttonText);
	}

	@When("User selects the first matching patient from search results")
	public void user_selects_first_matching_patient() {
		page().selectFirstPatientFromSearchResults();
	}

	@Then("Selected Patient panel should display patient {string} with a Patient ID")
	public void selected_patient_panel_should_display_patient(String expectedName) {
		String panel = page().getSelectedPatientPanelText();
		String pid = page().getFieldValueById("patientid").trim();
		Assert.assertTrue(panel.contains(expectedName), "Expected Selected Patient panel to contain '" + expectedName + "', found: " + panel);
		Assert.assertFalse(pid.isEmpty(), "Expected Patient ID to be populated.");
	}

	@Then("Schedule Appointment patient search results should contain {string}")
	public void schedule_appointment_patient_search_results_should_contain(String expectedText) {
		String resultsText = page().getSelectPatientSearchResultText();
		Assert.assertTrue(
			resultsText.contains(expectedText),
			"Expected search results to contain '" + expectedText + "', found: " + resultsText
		);
	}

	@Then("Schedule Appointment search should handle invalid input safely without script execution")
	public void search_should_handle_invalid_input_safely() {
		Assert.assertFalse(page().isAnyAlertPresent(), "Unexpected JS alert/XSS executed!");
		String resultsText = page().getSelectPatientSearchResultText();
		Assert.assertTrue(
			resultsText.contains("Your search did not yield any results") || !resultsText.contains("Exception"),
			"Expected safe no-results handling without stack trace, found: " + resultsText
		);
	}

	@Then("Schedule Appointment search fields and Selected Patient panel should be reset")
	public void search_fields_and_selected_patient_should_be_reset() {
		Assert.assertEquals(page().getFieldValueById("firstName").trim(), "");
		Assert.assertEquals(page().getFieldValueById("lastName").trim(), "");
		Assert.assertEquals(page().getFieldValueById("patientid").trim(), "");
		Assert.assertTrue(
			page().getSelectedPatientPanelText().contains("No Patient Selected"),
			"Expected 'No Patient Selected' after Clear, found: " + page().getSelectedPatientPanelText()
		);
	}

	// ---------- Dropdowns, Checkbox, Comments & Balance ----------
	@When("User opens Schedule Appointment dropdown {string}")
	public void user_opens_schedule_appointment_dropdown(String fieldId) {
		capturedDropdownOptions = page().openDropdownAndGetOptions(fieldId);
	}

	@Then("Schedule Appointment dropdown should list at least {int} options including {string}")
	public void dropdown_should_list_options_including(int minCount, String expectedOption) {
		Assert.assertTrue(capturedDropdownOptions.size() >= minCount, "Expected >= " + minCount + " options, found: " + capturedDropdownOptions);
		Assert.assertTrue(
			capturedDropdownOptions.stream().anyMatch(o -> o.contains(expectedOption)),
			"Expected option containing '" + expectedOption + "' in: " + capturedDropdownOptions
		);
	}

	@When("User selects Schedule Appointment dropdown {string} option {string}")
	public void user_selects_schedule_appointment_dropdown_option(String fieldId, String optionText) {
		page().selectDropdownOption(fieldId, optionText);
	}

	@When("User selects first option in Schedule Appointment dropdown {string}")
	public void user_selects_first_option_in_dropdown(String fieldId) {
		page().selectFirstDropdownOption(fieldId);
	}

	@Then("Schedule Appointment dropdown {string} should display {string}")
	public void schedule_appointment_dropdown_should_display(String fieldId, String expectedText) {
		Assert.assertTrue(
			page().getSelectedDropdownValue(fieldId).contains(expectedText),
			"Expected dropdown '" + fieldId + "' to display '" + expectedText + "', found: " + page().getSelectedDropdownValue(fieldId)
		);
	}

	@Then("Schedule Appointment dropdown {string} should not show placeholder {string}")
	public void dropdown_should_not_show_placeholder(String fieldId, String placeholder) {
		String actual = page().getSelectedDropdownValue(fieldId);
		Assert.assertFalse(actual.equalsIgnoreCase(placeholder) || actual.isEmpty(), "Expected a selected option for " + fieldId + ", found: " + actual);
	}

	@Then("Video Call checkbox should be unticked by default")
	public void video_call_checkbox_should_be_unticked_by_default() {
		Assert.assertFalse(page().isVideoCallChecked(), "Expected Video Call checkbox to be unticked by default.");
	}

	@Then("Pat Balance field should be read-only")
	public void pat_balance_field_should_be_read_only() {
		Assert.assertTrue(page().isPatBalanceReadOnly(), "Expected Pat Balance field to be read-only.");
	}

	@Then("Schedule Appointment Comments field should be empty")
	public void comments_field_should_be_empty() {
		Assert.assertEquals(page().getFieldValueById("comments").trim(), "");
	}

	// ---------- Toasts, Modals & Booking ----------
	@Then("Schedule Appointment toast message containing {string} should be displayed")
	public void toast_message_containing_should_be_displayed(String expectedSubstring) {
		String toast = page().waitForToastText();
		Assert.assertTrue(
			toast.toLowerCase().contains(expectedSubstring.toLowerCase()),
			"Expected toast containing '" + expectedSubstring + "', found: " + toast
		);
	}

	@Then("Schedule Appointment modal with title containing {string} should open")
	public void modal_with_title_containing_should_open(String expectedTitle) {
		String title = page().waitForModalTitle();
		Assert.assertTrue(
			title.toLowerCase().contains(expectedTitle.toLowerCase()),
			"Expected modal title containing '" + expectedTitle + "', found: " + title
		);
	}

	@When("User clicks an Available slot in the weekly grid")
	public void user_clicks_available_slot_in_weekly_grid() {
		page().clickFirstAvailableGridSlot();
	}

	@When("User clicks the last Available slot in the weekly grid")
	public void user_clicks_last_available_slot_in_weekly_grid() {
		page().clickLastAvailableGridSlot();
	}

	@When("User confirms appointment booking if confirmation modal appears")
	public void user_confirms_appointment_booking_if_modal_appears() {
		page().confirmBookingModalIfVisible();
	}

	// ---------- Weekly Grid & Right Panel ----------
	@Then("Weekly scheduling grid should display 7 days with 20-minute time slots")
	public void weekly_grid_should_display_7_days_and_slots() {
		List<String> headers = page().getGridDayHeaders();
		Assert.assertEquals(headers.size(), 8, "Expected Time + 7 day headers (8 total), found: " + headers);
		Assert.assertTrue(page().getGridRowCount() >= 20, "Expected >= 20 time slot rows, found: " + page().getGridRowCount());
		Assert.assertTrue(page().getAvailableSlotCount() > 0, "Expected available green slots in weekly grid.");
	}

	@When("User navigates forward and back in the weekly grid")
	public void user_navigates_forward_and_back_in_grid() {
		initialGridHeaders = page().getGridDayHeaders();
		page().clickGridNextWeekArrow();
		new WebDriverWait(driver, Duration.ofSeconds(10))
			.until(d -> !page().getGridDayHeaders().equals(initialGridHeaders));
	}

	@Then("Weekly grid day headers should update to the new date range")
	public void weekly_grid_day_headers_should_update() {
		List<String> updated = page().getGridDayHeaders();
		Assert.assertNotEquals(updated, initialGridHeaders, "Expected weekly grid headers to shift after clicking next arrow.");
		page().clickGridPrevWeekArrow();
	}

	@When("User changes Grid Location filter to {string}")
	public void user_changes_grid_location_filter(String locName) {
		page().selectGridLocation(locName);
	}

	@Then("Grid Location filter should display {string}")
	public void grid_location_filter_should_display(String expectedLoc) {
		Assert.assertTrue(
			page().getGridLocationText().contains(expectedLoc),
			"Expected Grid Location '" + expectedLoc + "', found: " + page().getGridLocationText()
		);
	}

	@When("User changes Grid Physician filter to another physician")
	public void user_changes_grid_physician_filter() {
		initialPhysician = page().getGridPhysicianText();
		page().selectGridPhysicianSecondOption();
	}

	@Then("Grid Physician filter should update from the initial physician")
	public void grid_physician_filter_should_update() {
		String updated = page().getGridPhysicianText();
		Assert.assertFalse(updated.isEmpty(), "Expected Grid Physician to remain selected.");
		Assert.assertNotEquals(updated, initialPhysician, "Expected Grid Physician to change from '" + initialPhysician + "'.");
	}

	@Then("Appointment Date, Day Time, and Right Slot Panel should sync with the selected slot")
	public void appointment_date_time_and_panel_should_sync() {
		Assert.assertFalse(page().getFieldValueById("appdate").trim().isEmpty(), "Expected Date field to sync with clicked grid slot.");
		Assert.assertNotEquals(page().getSelectedDropdownValue("hr1"), "Hour", "Expected Hour to sync.");
		Assert.assertTrue(
			page().getRightSlotPanelText().contains("Selected"),
			"Expected right-side slot panel to mark slot as Selected. Found: " + page().getRightSlotPanelText()
		);
	}

	@When("User resizes browser viewport to tablet width {int}x{int}")
	public void user_resizes_browser_viewport(int width, int height) {
		page().resizeViewport(width, height);
	}

	@Then("Schedule Appointment page should remain usable at tablet resolution")
	public void page_should_remain_usable_at_tablet_resolution() {
		Assert.assertTrue(page().isButtonDisplayed("+ New App"), "Expected + New App button visible at tablet width.");
		Assert.assertTrue(page().isButtonDisplayed("Search Patient"), "Expected Search Patient button visible at tablet width.");
	}

	// ---------- Schedule Appointment Bug Assertions (@ScheduleAppointmentBug) ----------
	@Then("Schedule Appointment defaults should pre-fill today Date and default Day Time")
	public void schedule_appointment_defaults_should_prefill_date_and_time() {
		String today = LocalDate.now().format(DateTimeFormatter.ofPattern("MM/dd/yyyy"));
		String actualDate = page().getFieldValueById("appdate").trim();
		String actualHr = page().getSelectedDropdownValue("hr1");
		Assert.assertTrue(
			!actualDate.isEmpty() && !actualHr.equalsIgnoreCase("Hour"),
			"[SCHEDULE APPOINTMENT BUG - SA03] Expected Date pre-filled with today ('" + today + "') and default Day Time (legacy: 01:00 AM), but migrated page loaded Date='" + actualDate + "' and Hour='" + actualHr + "'."
		);
	}

	@Then("Selected Patient details should populate Phone and readable Category name")
	public void selected_patient_details_should_populate_phone_and_category() {
		String phoneVal = page().getFieldValueById("phone").trim();
		String categoryVal = page().getSelectedDropdownValue("category");
		boolean categoryIsNumericId = categoryVal.matches("\\d+");
		Assert.assertTrue(
			!phoneVal.isEmpty() && !categoryIsNumericId,
			"[SCHEDULE APPOINTMENT BUG - SA09] After selecting patient Ahad Aasif (1000350462), expected Phone '(948) 773 4927' and readable Category name, but found Phone='" + phoneVal + "' (empty) and Category='" + categoryVal + "' (raw numeric ID)."
		);
	}

	@Then("Blank Search Patient click should show validation message and stay on Schedule Appointment page")
	public void blank_search_patient_should_stay_and_warn() {
		boolean stayed = getApplnUrl().contains("/appointment/new-horizontal");
		String toast = page().getVisibleToastsNow();
		Assert.assertTrue(
			stayed && !toast.isEmpty(),
			"[SCHEDULE APPOINTMENT BUG - SA10] Clicking 'Search Patient' with all fields empty should show a validation message without running search, but navigated to '" + getApplnUrl() + "' with toast='" + toast + "'."
		);
	}

	@Then("Booking without Reason should be blocked with a required Reason validation message")
	public void booking_without_reason_should_be_blocked() {
		String toast = page().waitForToastText();
		boolean created = toast.toLowerCase().contains("created successfully");
		Assert.assertFalse(
			created,
			"[SCHEDULE APPOINTMENT BUG - SA22] Clicking '+ New App' with Reason empty should block booking with a validation message, but appointment was created: '" + toast + "'."
		);
	}

	@Then("Booking without selecting a slot should show a clear select-slot validation message")
	public void booking_without_slot_should_show_select_slot_message() {
		String toast = page().waitForToastText();
		Assert.assertTrue(
			toast.toLowerCase().contains("slot") || toast.toLowerCase().contains("date") || toast.toLowerCase().contains("time"),
			"[SCHEDULE APPOINTMENT BUG - SA25] Clicking '+ New App' with patient selected but no slot should show a clear 'select a slot' validation message, but showed raw error: '" + toast + "'."
		);
	}

	@Then("Clicking Change status without selecting an appointment should show a validation message")
	public void change_status_without_appointment_should_show_message() {
		String toast = page().getVisibleToastsNow();
		Assert.assertFalse(
			toast.isEmpty(),
			"[SCHEDULE APPOINTMENT BUG - SA29] Clicking 'Change' (status) with no appointment selected should show a validation message, but failed silently with no feedback."
		);
	}

	@Then("Clicking Pat Info without a patient selected should block with a message")
	public void pat_info_without_patient_should_block() {
		boolean stayed = getApplnUrl().contains("/appointment/new-horizontal");
		Assert.assertTrue(
			stayed,
			"[SCHEDULE APPOINTMENT BUG - SA45] Clicking 'Pat Info' with no patient selected should block with 'Select a patient first' (like Pat Appts & Change Info), but navigated to: " + getApplnUrl()
		);
	}

	@Then("Clicking Print Superbill without an appointment selected should block with a message")
	public void print_superbill_without_appointment_should_block() {
		boolean stayed = getApplnUrl().contains("/appointment/new-horizontal");
		Assert.assertTrue(
			stayed,
			"[SCHEDULE APPOINTMENT BUG - SA46] Clicking 'Print Superbill' with no appointment selected should block with a validation message, but navigated to: " + getApplnUrl()
		);
	}
}
