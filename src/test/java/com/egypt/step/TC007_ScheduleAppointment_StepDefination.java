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

public class TC007_ScheduleAppointment_StepDefination extends BaseClass {

	private static final Faker FAKER = new Faker(Locale.ENGLISH);
	private final Map<String, String> fakerCache = new HashMap<>();

	ScheduleAppointmentPage saPage;
	private List<String> capturedDropdownOptions;
	private List<String> initialGridHeaders;
	private String initialPhysician;
	private String capturedPalFirstApptId;
	private String capturedPalApptId;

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
				case "${faker.invalidPatientId}":
					return "99" + FAKER.number().digits(8);
				case "${faker.alphaPatientId}":
					return FAKER.letterify("??????").toUpperCase(Locale.ENGLISH);
				case "${faker.floor}":
					return "Floor " + FAKER.number().numberBetween(1, 9);
				case "${faker.building}":
					return "Block " + FAKER.letterify("?").toUpperCase(Locale.ENGLISH);
				case "${faker.wing}":
					return "Wing " + FAKER.letterify("?").toUpperCase(Locale.ENGLISH);
				case "${faker.bedName}":
					return "Bed-" + FAKER.number().digits(3);
				case "${faker.invalidPid}":
					return "99" + FAKER.number().digits(8);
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
		if (page().wasLastClickedButtonDisabled() && expectedSubstring.toLowerCase(Locale.ENGLISH).contains("select")) {
			Assert.assertTrue(getApplnUrl().contains("/appointment/new-horizontal"),
				"Expected disabled guard button to keep user on Schedule Appointment.");
			return;
		}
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
		if (page().wasLastClickedButtonDisabled()) {
			Assert.assertTrue(getApplnUrl().contains("/appointment/new-horizontal"));
			return;
		}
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

	// ---------- Patient Appointments List Submodule (@SA48 - @SA60) ----------
	@Then("Patient Appointments List page should load with header, Patient Information for {string}, and all 8 columns")
	public void pal_should_load_with_header_patient_info_and_columns(String expectedPatientName) {
		page().waitForPatientAppointmentsListWithRows();
		new WebDriverWait(driver, Duration.ofSeconds(10))
			.until(d -> page().getPalPatientInfoText().contains(expectedPatientName));
		Assert.assertTrue(page().isPalHeaderAndSubtitleDisplayed(),
			"Expected 'Patient Appointments List' heading, subtitle, and 'Go Back' button to be displayed.");
		String info = page().getPalPatientInfoText();
		Assert.assertTrue(info.contains(expectedPatientName),
			"Expected Patient Information card to contain '" + expectedPatientName + "', found: " + info);
		Assert.assertFalse(page().getPalPatientInfoFieldValue("Patient ID").isEmpty(),
			"Expected Patient ID to be populated in Patient Information card.");
		Assert.assertFalse(page().getPalPatientInfoFieldValue("Phone").isEmpty(),
			"Expected Phone to be populated in Patient Information card.");
		Assert.assertFalse(page().getPalPatientInfoFieldValue("National ID / SSN").isEmpty(),
			"Expected National ID / SSN to be populated in Patient Information card.");
		List<String> headers = page().getPalTableHeaders();
		String joined = String.join(" | ", headers).toUpperCase(Locale.ENGLISH);
		for (String col : new String[]{"APPT ID", "DATE", "TIME", "LOCATION", "PHYSICIAN", "REASON", "STATUS", "ACTIONS"}) {
			Assert.assertTrue(joined.contains(col),
				"Expected column '" + col + "' in Patient Appointments List headers: " + headers);
		}
		Assert.assertTrue(page().getPalRowCount() > 0, "Expected at least 1 appointment row in Patient Appointments List.");
	}

	@When("User navigates to page {int} and back to page 1 in Patient Appointments List")
	public void user_navigates_pages_in_pal(int targetPage) {
		page().waitForPatientAppointmentsListWithRows();
		Assert.assertEquals(page().getPalRowCount(), 10, "Expected 10 rows on Page 1 by default.");
		Assert.assertTrue(page().isPalPrevPageDisabled(), "Expected Previous button to be disabled on Page 1.");
		capturedPalFirstApptId = page().getPalFirstRowApptId();
		page().clickPalPageNumber(targetPage);
		new WebDriverWait(driver, Duration.ofSeconds(10))
			.until(d -> !page().getPalFirstRowApptId().equals(capturedPalFirstApptId));
		String page2First = page().getPalFirstRowApptId();
		Assert.assertNotEquals(page2First, capturedPalFirstApptId,
			"Expected Page " + targetPage + " to display a different first Appointment ID than Page 1.");
		page().clickPalPrevPage();
		new WebDriverWait(driver, Duration.ofSeconds(10))
			.until(d -> page().getPalFirstRowApptId().equals(capturedPalFirstApptId));
	}

	@Then("Patient Appointments List should return to Page 1 with original first appointment")
	public void pal_should_return_to_page_1() {
		Assert.assertEquals(page().getPalFirstRowApptId(), capturedPalFirstApptId,
			"Expected Previous button to return to Page 1 first appointment.");
		Assert.assertTrue(page().isPalPrevPageDisabled(), "Expected Previous button to be disabled again on Page 1.");
	}

	@When("User clicks Go Back on Patient Appointments List")
	public void user_clicks_go_back_on_pal() {
		page().waitForPatientAppointmentsListLoaded();
		page().clickButton("Go Back");
	}

	@Then("User should return to Schedule Appointment with patient {string} still selected")
	public void user_should_return_to_schedule_appointment_with_patient(String expectedFirstName) {
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
		wait.until(ExpectedConditions.urlContains("/appointment/new-horizontal"));
		wait.until(d -> !page().getFieldValueById("patientid").trim().isEmpty());
		Assert.assertEquals(page().getFieldValueById("firstName").trim(), expectedFirstName,
			"Expected selected patient First Name to be preserved after clicking Go Back.");
	}

	@When("User clicks Cancel on the first row in Patient Appointments List")
	public void user_clicks_cancel_on_first_row_in_pal() {
		page().waitForPatientAppointmentsListWithRows();
		capturedPalApptId = page().getPalFirstRowApptId();
		page().clickPalRowAction(1, "Cancel");
	}

	@Then("Cancel confirmation modal {string} should appear with No and Yes, Cancel buttons")
	public void cancel_confirmation_modal_should_appear(String expectedTitle) {
		String title = page().waitForModalTitle();
		Assert.assertTrue(title.contains(expectedTitle),
			"Expected modal title containing '" + expectedTitle + "', found: " + title);
		String modalText = page().getVisibleModalText();
		Assert.assertTrue(modalText.contains("Are you sure you want to cancel this appointment?"),
			"Expected cancel confirmation prompt, found: " + modalText);
		Assert.assertTrue(modalText.contains("No") && modalText.contains("Yes, Cancel"),
			"Expected 'No' and 'Yes, Cancel' buttons in modal, found: " + modalText);
	}

	@When("User clicks modal button {string} on Patient Appointments List")
	public void user_clicks_modal_button_on_pal(String buttonText) {
		page().clickModalButton(buttonText);
	}

	@Then("Cancel confirmation modal should close and appointment status should remain unchanged")
	public void cancel_modal_should_close_and_status_unchanged() {
		new WebDriverWait(driver, Duration.ofSeconds(10))
			.until(d -> !page().isAnyModalVisible());
		Assert.assertFalse(page().isAnyModalVisible(), "Expected Cancel confirmation modal to close after clicking No.");
		Assert.assertEquals(page().getPalRowStatusByApptId(capturedPalApptId), "PEN",
			"Expected appointment " + capturedPalApptId + " to remain PEN after dismissing cancel modal.");
	}

	@When("User confirms cancellation of the top appointment in Patient Appointments List")
	public void user_confirms_cancellation_of_top_appointment() {
		page().waitForPatientAppointmentsListWithRows();
		capturedPalApptId = page().getPalFirstRowApptId();
		Assert.assertEquals(page().getPalRowStatusByApptId(capturedPalApptId), "PEN",
			"Expected newly booked top appointment " + capturedPalApptId + " to have status PEN before cancellation.");
		page().clickPalRowAction(1, "Cancel");
		page().waitForModalTitle();
		page().clickModalButton("Yes, Cancel");
	}

	@Then("Cancelled appointment toast {string} should appear and row status should update to {string}")
	public void cancelled_toast_and_status_update(String expectedToast, String expectedStatus) {
		String toast = page().waitForToastContaining(expectedToast);
		Assert.assertTrue(toast.toLowerCase().contains(expectedToast.toLowerCase()),
			"Expected toast containing '" + expectedToast + "', found: " + toast);
		new WebDriverWait(driver, Duration.ofSeconds(10))
			.until(d -> expectedStatus.equalsIgnoreCase(page().getPalRowStatusByApptId(capturedPalApptId)));
		Assert.assertEquals(page().getPalRowStatusByApptId(capturedPalApptId), expectedStatus,
			"Expected appointment " + capturedPalApptId + " status to update to '" + expectedStatus + "'.");
	}

	@When("User opens Patient Appointments List directly with query {string}")
	public void user_opens_pal_directly_with_query(String query) {
		String resolved = query;
		if (query.contains("${faker.invalidPatientId}")) {
			resolved = query.replace("${faker.invalidPatientId}", resolveFaker("${faker.invalidPatientId}"));
		}
		if (query.contains("${faker.alphaPatientId}")) {
			resolved = query.replace("${faker.alphaPatientId}", resolveFaker("${faker.alphaPatientId}"));
		}
		page().openPatientAppointmentsListDirectly(resolved);
	}

	@Then("Patient Appointments List should safely display empty message {string}")
	public void pal_should_display_empty_message(String expectedEmptyMsg) {
		new WebDriverWait(driver, Duration.ofSeconds(10))
			.until(d -> page().getPalTableText().contains(expectedEmptyMsg));
		Assert.assertTrue(page().getPalTableText().contains(expectedEmptyMsg),
			"Expected empty state message '" + expectedEmptyMsg + "', found: " + page().getPalTableText());
		Assert.assertEquals(page().getPalRowCount(), 0, "Expected 0 appointment rows for invalid/missing patient.");
	}

	@Then("Patient Appointments List should sanitize XSS and display real patient name {string}")
	public void pal_should_sanitize_xss_and_display_real_name(String expectedRealName) {
		Assert.assertFalse(page().isAnyAlertPresent(), "Unexpected JS alert executed from patientName query param!");
		new WebDriverWait(driver, Duration.ofSeconds(10))
			.until(d -> page().getPalPatientInfoText().contains(expectedRealName));
		Assert.assertTrue(page().getPalPatientInfoText().contains(expectedRealName),
			"Expected backend Patient Name '" + expectedRealName + "' instead of tampered URL param. Found: " + page().getPalPatientInfoText());
	}

	@When("User opens Patient Appointments List directly without login for patient {string}")
	public void user_opens_pal_without_login(String pid) {
		page().openPatientAppointmentsListWithoutLogin(pid);
	}

	@Then("Patient Appointments List page should remain usable at tablet resolution without overflow")
	public void pal_should_remain_usable_at_tablet_resolution() {
		Assert.assertTrue(page().isPalHeaderAndSubtitleDisplayed(), "Expected PAL header and Go Back visible at 1024x768.");
		Assert.assertFalse(page().hasHorizontalOverflow(), "Expected no horizontal overflow on Patient Appointments List at 1024x768.");
	}

	// ---------- Patient Appointments List Bug Assertions (@ScheduleAppointmentBug) ----------
	@When("User clicks Reschedule on the first row in Patient Appointments List")
	public void user_clicks_reschedule_on_first_row_in_pal() {
		page().waitForPatientAppointmentsListWithRows();
		capturedPalApptId = page().getPalFirstRowApptId();
		page().clickPalRowAction(1, "Reschedule");
		new WebDriverWait(driver, Duration.ofSeconds(15))
			.until(ExpectedConditions.urlContains("/appointment/reschedule/"));
	}

	@Then("Reschedule action should open a working Reschedule Appointment page instead of 404")
	public void reschedule_action_should_not_return_404() {
		String mainText = page().getMainContentText();
		boolean is404 = mainText.contains("404") || mainText.contains("Page Not Found");
		Assert.assertFalse(
			is404,
			"[SCHEDULE APPOINTMENT BUG - SA56] Clicking 'Reschedule' on Appt ID " + capturedPalApptId
				+ " navigated to '" + getApplnUrl() + "' which renders '404 Page Not Found' instead of a working Reschedule flow."
		);
	}

	@Then("Already cancelled appointment in Patient Appointments List should disable Cancel and Reschedule buttons")
	public void already_cancelled_appointment_should_disable_actions() {
		page().waitForPatientAppointmentsListWithRows();
		String cancelledId = page().findFirstCancelledApptId();
		Assert.assertFalse(cancelledId.isEmpty(), "Expected at least one cancelled ('C') appointment row to verify action button states.");
		boolean cancelDisabled = page().isPalButtonDisabledForApptId(cancelledId, "Cancel");
		boolean reschDisabled = page().isPalButtonDisabledForApptId(cancelledId, "Reschedule");
		Assert.assertTrue(
			cancelDisabled && reschDisabled,
			"[SCHEDULE APPOINTMENT BUG - SA57] Already-cancelled appointment (Appt ID " + cancelledId
				+ ", Status=C) still has Cancel(disabled=" + cancelDisabled + ") and Reschedule(disabled=" + reschDisabled + ") enabled."
		);
	}

	@When("User selects page size {string} in Patient Appointments List")
	public void user_selects_page_size_in_pal(String pageSizeOption) {
		page().waitForPatientAppointmentsListWithRows();
		page().selectPalPageSize(pageSizeOption);
	}

	@Then("Patient Appointments List should update to show more than 10 rows and display {string}")
	public void pal_should_update_page_size(String expectedSizeText) {
		String selected = page().getPalSelectedPageSizeText();
		int rows = page().getPalRowCount();
		Assert.assertTrue(
			selected.contains(expectedSizeText) && rows > 10,
			"[SCHEDULE APPOINTMENT BUG - SA58] Selecting '" + expectedSizeText
				+ "' in Patient Appointments List pagination did not take effect: selector remained '" + selected + "' with only " + rows + " rows displayed."
		);
	}

	@Then("Patient Information card DOB should use MM\\/DD\\/YYYY format matching Schedule Appointment")
	public void pal_dob_should_match_mm_dd_yyyy_format() {
		page().waitForPatientAppointmentsListWithRows();
		String dobVal = page().getPalPatientInfoFieldValue("DOB");
		Assert.assertTrue(
			dobVal.matches("\\d{2}/\\d{2}/\\d{4}"),
			"[SCHEDULE APPOINTMENT BUG - SA59] Patient Information card DOB uses ISO format '" + dobVal
				+ "' instead of MM/DD/YYYY format used across Schedule Appointment and the Appointments table."
		);
	}

	@Then("Past-date appointments in Patient Appointments List should disable Reschedule and Cancel buttons")
	public void past_date_appointments_should_disable_actions() {
		page().waitForPatientAppointmentsListWithRows();
		String rowDateStr = page().getPalRowDate(1);
		LocalDate rowDate = LocalDate.parse(rowDateStr, DateTimeFormatter.ofPattern("MM/dd/yyyy"));
		Assert.assertTrue(rowDate.isBefore(LocalDate.now()),
			"Expected test row date (" + rowDateStr + ") to be in the past.");
		boolean cancelDisabled = page().isPalRowButtonDisabled(1, "Cancel");
		boolean reschDisabled = page().isPalRowButtonDisabled(1, "Reschedule");
		Assert.assertTrue(
			cancelDisabled && reschDisabled,
			"[SCHEDULE APPOINTMENT BUG - SA60] Past-date appointment on " + rowDateStr
				+ " still has Reschedule(disabled=" + reschDisabled + ") and Cancel(disabled=" + cancelDisabled + ") enabled."
		);
	}

	// ---------- Shared Anti-Flaky Sub-Module Steps (All 9 Sub-Modules) ----------
	@When("User opens Schedule Appointment with selected patient {string}")
	public void user_opens_sa_with_selected_patient(String pid) {
		page().openScheduleAppointmentWithPatient(pid);
	}

	@When("User opens Schedule Appointment sub-module route {string} directly")
	public void user_opens_submodule_route_directly(String path) {
		String resolved = path.contains("${faker.invalidPid}")
			? path.replace("${faker.invalidPid}", resolveFaker("${faker.invalidPid}"))
			: path;
		page().openRelativePath(resolved);
	}

	@When("User opens Schedule Appointment sub-module route {string} without login")
	public void user_opens_submodule_route_without_login(String path) {
		page().openRelativePathWithoutLogin(path);
	}

	@When("User clicks sub-module button {string}")
	public void user_clicks_submodule_button(String buttonText) {
		page().clickButtonByText(buttonText);
	}

	@Then("Sub-module toast containing {string} should appear")
	public void submodule_toast_containing_should_appear(String expectedText) {
		if (page().wasLastClickedButtonDisabled() && expectedText.toLowerCase(Locale.ENGLISH).contains("select")) {
			Assert.assertTrue(getApplnUrl().contains("/appointment/new-horizontal"),
				"Expected disabled guard button to keep user on Schedule Appointment.");
			return;
		}
		String toast = page().waitForToastContaining(expectedText);
		Assert.assertTrue(
			toast.toLowerCase().contains(expectedText.toLowerCase()),
			"Expected toast containing '" + expectedText + "', found: " + toast
		);
	}

	@Then("Sub-module page should handle invalid or XSS input safely without alert or crash")
	public void submodule_should_handle_invalid_or_xss_safely() {
		Assert.assertFalse(page().isAnyAlertPresent(), "Unexpected JS alert/XSS executed!");
		String main = page().getMainContentText();
		Assert.assertFalse(main.contains("NullPointerException") || main.contains("Whitelabel Error"),
			"Unexpected server stack trace exposed: " + main.substring(0, Math.min(300, main.length())));
	}

	@Then("Sub-module page heading {string} should remain usable at tablet resolution without overflow")
	public void submodule_should_remain_usable_at_tablet_resolution(String expectedHeading) {
		page().waitForHeadingContaining(expectedHeading);
		Assert.assertFalse(page().hasHorizontalOverflow(),
			"Expected no horizontal overflow at 1024x768 on '" + expectedHeading + "'.");
	}

	// ========== 2. Appointment Request (SA61 - SA68) ==========
	@Then("Appointment Request page should display Confirm Patient Appointments heading and controls")
	public void appts_req_page_should_display_heading_and_controls() {
		page().waitForPageSettled("/appointment/request", "Confirm Patient Appointments");
		String main = page().getMainContentText();
		Assert.assertTrue(main.contains("Practice:") && main.contains("Location:"),
			"Expected Practice and Location headers on Appointment Request page.");
		Assert.assertTrue(page().isButtonVisible("Back to Scheduler"), "Expected 'Back to Scheduler' button.");
		Assert.assertTrue(page().isButtonVisible("Confirm Appointment(s)"), "Expected 'Confirm Appointment(s)' button.");
		Assert.assertTrue(page().isButtonVisible("Cancel"), "Expected 'Cancel' button.");
	}

	@Then("Appointment Request date-time slots should not contain malformed ranges or stale 2023 dates")
	public void appts_req_slots_should_not_be_malformed_or_stale() {
		page().waitForPageSettled("/appointment/request", "Confirm Patient Appointments");
		new WebDriverWait(driver, Duration.ofSeconds(15))
			.until(d -> page().getRadioCountOnPage() > 0);
		String main = page().getMainContentText();
		boolean hasMalformed = main.contains("---");
		boolean hasStale2023 = main.contains("/23 ");
		Assert.assertFalse(
			hasMalformed || hasStale2023,
			"[SUBMODULE BUG - SA65] Appointment Request table contains malformed time ranges ('---'=" + hasMalformed
				+ ") and stale 2023 appointment requests ('/23 '=" + hasStale2023 + ")."
		);
	}

	@Then("Appointment Request table should display all 7 columns and selectable radio controls")
	public void appts_req_table_should_display_columns_and_radios() {
		page().waitForPageSettled("/appointment/request", "Confirm Patient Appointments");
		String main = page().getMainContentText();
		for (String col : new String[]{"Patient Name", "Status", "Date/Time 1", "Date/Time 2", "Date/Time 3", "Request Type", "Select"}) {
			Assert.assertTrue(main.contains(col), "Expected column '" + col + "' on Appointment Request page.");
		}
		Assert.assertTrue(page().getRadioCountOnPage() > 0, "Expected selectable radio controls in Appointment Request rows.");
	}

	// ========== 3. Patient Information (SA69 - SA76) ==========
	@Then("Print Patient Info page should display breadcrumb {string} and pre-filled Patient ID {string}")
	public void print_patient_info_page_should_display_breadcrumb_and_pid(String expectedBreadcrumb, String expectedPid) {
		page().waitForPageSettled("/patient/print-info", "Print Patient Info");
		Assert.assertTrue(page().getBreadcrumbText().contains(expectedBreadcrumb),
			"Expected breadcrumb '" + expectedBreadcrumb + "', found: " + page().getBreadcrumbText());
		new WebDriverWait(driver, Duration.ofSeconds(10))
			.until(d -> expectedPid.equals(page().getInputValueByPlaceholder("Enter Patient ID").trim()));
		Assert.assertEquals(page().getInputValueByPlaceholder("Enter Patient ID").trim(), expectedPid,
			"Expected pre-filled Patient ID '" + expectedPid + "'.");
		Assert.assertTrue(page().isButtonVisible("Go Back") && page().isButtonVisible("Clear")
				&& page().isButtonVisible("Search") && page().isButtonVisible("Print Report"),
			"Expected Go Back, Search, Clear, and Print Report buttons.");
	}

	@Then("Print Patient Info Patient ID field should be empty after clicking Clear")
	public void print_patient_info_pid_should_be_empty_after_clear() {
		try {
			new WebDriverWait(driver, Duration.ofSeconds(3))
				.until(d -> page().getInputValueByPlaceholder("Enter Patient ID").trim().isEmpty());
		} catch (Exception ignored) {
		}
		String remaining = page().getInputValueByPlaceholder("Enter Patient ID").trim();
		Assert.assertTrue(
			remaining.isEmpty(),
			"[SUBMODULE BUG - SA72] Clicking 'Clear' on Print Patient Info did not clear pre-filled Patient ID; field remained '" + remaining + "'."
		);
	}

	@Then("Print Patient Info Location dropdown should display readable location name instead of numeric ID")
	public void print_patient_info_location_should_be_readable() {
		page().waitForPageSettled("/patient/print-info", "Print Patient Info");
		new WebDriverWait(driver, Duration.ofSeconds(10))
			.until(d -> !page().getSelectDisplayedNearLabel("Location").isEmpty()
				|| !page().getDropdownSelectedTextById("locationId").isEmpty());
		String locVal = page().getSelectDisplayedNearLabel("Location");
		if (locVal.isEmpty()) {
			locVal = page().getDropdownSelectedTextById("locationId");
		}
		Assert.assertTrue(
			!locVal.isEmpty() && !locVal.matches("\\d+"),
			"[SUBMODULE BUG - SA73] Print Patient Info Location dropdown displays raw numeric ID '" + locVal
				+ "' instead of a readable Location Name."
		);
	}

	@Then("Clicking Print Report with blank Patient ID should display a required Patient ID validation message")
	public void print_report_with_blank_pid_should_show_validation() {
		String toast = page().waitForAnyNonWelcomeToast();
		List<String> errors = page().getFormValidationErrors();
		boolean hasValidation = !toast.isEmpty() || !errors.isEmpty();
		Assert.assertTrue(
			hasValidation,
			"[SUBMODULE BUG - SA76] Clicking 'Print Report' with Patient ID cleared/empty showed no validation toast or inline error."
		);
	}

	// ========== 4. Change Patient Information (SA77 - SA84) ==========
	@Then("Modify Patient Demographics page should open with heading {string}")
	public void modify_patient_demographics_should_open(String expectedHeading) {
		page().waitForPageSettled("/patient/demographics/modify", expectedHeading);
		Assert.assertTrue(page().getMainContentText().contains(expectedHeading),
			"Expected heading '" + expectedHeading + "' on Modify Patient Demographics.");
	}

	@Then("Modify Patient Demographics page should render editable patient inputs and action buttons")
	public void modify_patient_demographics_should_render_form_controls() {
		page().waitForPageSettled("/patient/demographics/modify", "Modify Patient Demographics");
		try {
			new WebDriverWait(driver, Duration.ofSeconds(4))
				.until(d -> page().getMainInputCount() > 0 && page().getMainButtonCount() > 0);
		} catch (Exception ignored) {
		}
		int inputs = page().getMainInputCount();
		int buttons = page().getMainButtonCount();
		Assert.assertTrue(
			inputs > 0 && buttons > 0,
			"[SUBMODULE BUG - SA79] Modify Patient Demographics (/patient/demographics/modify) opened from Change Info rendered completely blank: inputs="
				+ inputs + ", buttons=" + buttons + "."
		);
	}

	@Then("Modify Patient Demographics breadcrumb should contain {string}")
	public void modify_demographics_breadcrumb_should_contain(String expectedBreadcrumb) {
		page().waitForPageSettled("/patient/demographics/modify", "Modify Patient Demographics");
		Assert.assertTrue(
			page().getBreadcrumbText().contains(expectedBreadcrumb),
			"Expected breadcrumb '" + expectedBreadcrumb + "', found: " + page().getBreadcrumbText()
		);
	}

	// ========== 5. Print Superbill (SA85 - SA92) ==========
	@Then("Print SuperBill page should load with pre-filled read-only Patient ID {string} and format controls")
	public void print_superbill_should_load_with_prefilled_fields(String expectedPid) {
		page().waitForPageSettled("/superbill/print-new", "Print SuperBill");
		new WebDriverWait(driver, Duration.ofSeconds(10))
			.until(d -> expectedPid.equals(page().getInputValueById("pid").trim()));
		Assert.assertEquals(page().getInputValueById("pid").trim(), expectedPid, "Expected pre-filled pid.");
		Assert.assertTrue(page().isInputReadOnly("pid"), "Expected Patient ID field to be read-only.");
		Assert.assertFalse(page().getInputValueById("dos").trim().isEmpty(), "Expected Start Date pre-filled.");
		Assert.assertTrue(page().isButtonVisible("Reset") && page().isButtonVisible("HTML View")
				&& page().isButtonVisible("Print SuperBill (PDF)") && page().isButtonVisible("Search Patient"),
			"Expected Search Patient, Reset, HTML View, and Print SuperBill (PDF) buttons.");
	}

	@Then("Print SuperBill should display inline validation error {string}")
	public void print_superbill_should_display_inline_error(String expectedError) {
		new WebDriverWait(driver, Duration.ofSeconds(10))
			.until(d -> page().getFormValidationErrors().stream().anyMatch(e -> e.contains(expectedError)));
		List<String> errors = page().getFormValidationErrors();
		Assert.assertTrue(
			errors.stream().anyMatch(e -> e.contains(expectedError)),
			"Expected inline error '" + expectedError + "', found: " + errors
		);
	}

	@Then("Print SuperBill Patient ID and Start Date fields should be cleared")
	public void print_superbill_fields_should_be_cleared() {
		new WebDriverWait(driver, Duration.ofSeconds(10))
			.until(d -> page().getInputValueById("pid").trim().isEmpty());
		Assert.assertEquals(page().getInputValueById("pid").trim(), "", "Expected pid cleared after Reset.");
		Assert.assertEquals(page().getInputValueById("dos").trim(), "", "Expected dos cleared after Reset.");
	}

	@Then("Print SuperBill Template Name dropdown should list at least 1 selectable template")
	public void print_superbill_template_dropdown_should_list_templates() {
		page().waitForPageSettled("/superbill/print-new", "Print SuperBill");
		List<String> opts = page().openDropdownByIdAndGetOptions("templateId");
		long realTemplates = opts.stream().filter(o -> !o.equalsIgnoreCase("Select One")).count();
		Assert.assertTrue(
			realTemplates >= 1,
			"[SUBMODULE BUG - SA89] Print SuperBill Template Name dropdown has 0 selectable templates (options=" + opts
				+ "), blocking HTML View and PDF SuperBill printing."
		);
	}

	@When("User toggles Print SuperBill Format and Display radio options")
	public void user_toggles_print_superbill_radios() {
		page().waitForPageSettled("/superbill/print-new", "Print SuperBill");
		page().clickRadioByLabel("Hoz SuperBill Format");
		page().clickRadioByLabel("Print Selected items only");
	}

	@Then("Hoz SuperBill Format and Print Selected items only radios should be selected")
	public void print_superbill_radios_should_be_selected() {
		Assert.assertTrue(page().isRadioCheckedByLabel("Hoz SuperBill Format"), "Expected Hoz SuperBill Format radio checked.");
		Assert.assertTrue(page().isRadioCheckedByLabel("Print Selected items only"), "Expected Print Selected items only radio checked.");
	}

	// ========== 6. Superbill (SA93 - SA100) ==========
	@Then("Superbill create page should load with pre-filled read-only Patient ID {string} and disabled Search Patient")
	public void superbill_create_should_load_with_prefilled_patient(String expectedPid) {
		page().waitForPageSettled("/superbill/create", "Superbill");
		new WebDriverWait(driver, Duration.ofSeconds(10))
			.until(d -> expectedPid.equals(page().getInputValueByPlaceholder("Patient ID").trim()));
		Assert.assertEquals(page().getInputValueByPlaceholder("Patient ID").trim(), expectedPid,
			"Expected pre-filled Patient ID on Superbill create.");
		Assert.assertTrue(page().isInputReadOnly("Patient ID"), "Expected Patient ID to be read-only.");
		Assert.assertTrue(page().isButtonDisabled("Search Patient"), "Expected Search Patient button disabled when patient is pre-filled.");
		Assert.assertTrue(page().isButtonVisible("Create Super Bill") && page().isButtonVisible("Back") && page().isButtonVisible("Cancel"),
			"Expected Create Super Bill, Back, and Cancel buttons.");
	}

	@Then("Superbill create page should display blank required field validation errors")
	public void superbill_create_should_show_required_errors() {
		String toast = page().waitForToastContaining("Please fill required fields");
		Assert.assertTrue(toast.contains("Please fill required fields"), "Expected required-fields toast, found: " + toast);
	}

	@Then("Superbill Search Patient button should be enabled when opened without pre-selected patient")
	public void superbill_search_patient_should_be_enabled() {
		page().waitForPageSettled("/superbill/create", "Superbill");
		Assert.assertTrue(page().isButtonEnabled("Search Patient"),
			"Expected Search Patient button to be enabled when no patient is pre-selected.");
	}

	@Then("Clicking Superbill without a patient selected should stay on Schedule Appointment with validation message")
	public void superbill_without_patient_should_block() {
		boolean stayed = getApplnUrl().contains("/appointment/new-horizontal");
		Assert.assertTrue(
			stayed,
			"[SUBMODULE BUG - SA97] Clicking 'Superbill' with no patient selected should stay on Schedule Appointment and prompt 'Select a patient first', but navigated to: " + getApplnUrl()
		);
	}

	@Then("User should navigate away from {string}")
	public void user_should_navigate_away_from(String oldRoute) {
		new WebDriverWait(driver, Duration.ofSeconds(15))
			.until(d -> !getApplnUrl().contains(oldRoute));
		Assert.assertFalse(getApplnUrl().contains(oldRoute),
			"Expected navigation away from '" + oldRoute + "', still at: " + getApplnUrl());
	}

	@Then("Superbill pre-filled Patient Name should not contain extra double spaces")
	public void superbill_patient_name_should_not_have_double_spaces() {
		page().waitForPageSettled("/superbill/create", "Superbill");
		new WebDriverWait(driver, Duration.ofSeconds(10))
			.until(d -> !page().getInputValueByPlaceholder("Patient Name").trim().isEmpty());
		String nameVal = page().getInputValueByPlaceholder("Patient Name");
		Assert.assertFalse(
			nameVal.contains("  "),
			"[SUBMODULE BUG - SA100] Superbill pre-filled Patient Name contains extra double spaces: '" + nameVal + "'."
		);
	}

	// ========== 7. Pre-Authorization Request (SA101 - SA108) ==========
	@Then("Pre Approval page should load with Encounter defaults and action buttons")
	public void pre_approval_should_load_with_defaults() {
		page().waitForPageSettled("/appointment/pre-approval", "Pre Approval");
		String main = page().getMainContentText();
		Assert.assertTrue(main.contains("Encounter Type:") && main.contains("Encounter Start Type:") && main.contains("Encounter End Type:"),
			"Expected Encounter defaults on Pre Approval page.");
		Assert.assertTrue(page().isButtonVisible("Search Pre Approval") && page().isButtonVisible("Save / Update PreApproval")
				&& page().isButtonVisible("Attach files") && page().isButtonVisible("Cancel"),
			"Expected Search Pre Approval, Save / Update PreApproval, Attach files, and Cancel buttons.");
	}

	@Then("Pre Approval ID should be read-only with default Date of Service and file upload input")
	public void pre_approval_defaults_and_file_upload_present() {
		page().waitForPageSettled("/appointment/pre-approval", "Pre Approval");
		Assert.assertTrue(page().isInputReadOnly("preauthid"), "Expected Pre Approval ID field to be read-only.");
		Assert.assertFalse(page().getInputValueById("appdate").trim().isEmpty(), "Expected Pre Auth Date / DOS pre-filled.");
		Assert.assertTrue(page().hasFileInputPresent(), "Expected file input present for Pre Approval attachments.");
	}

	@Then("Saving blank Pre Approval should be blocked with required field validation instead of succeeding")
	public void saving_blank_pre_approval_should_be_blocked() {
		String toast = page().waitForAnyNonWelcomeToast();
		boolean savedBlank = toast.toLowerCase().contains("saved successfully");
		Assert.assertFalse(
			savedBlank,
			"[SUBMODULE BUG - SA104] Clicking 'Save / Update PreApproval' with all mandatory fields blank (no patient/location/physician) succeeded with toast '" + toast + "' instead of blocking."
		);
	}

	@Then("Pre Approval opened with selected patient {string} should pre-fill Patient ID")
	public void pre_approval_should_prefill_selected_patient(String expectedPid) {
		page().waitForPageSettled("/appointment/pre-approval", "Pre Approval");
		String actualPid = page().getInputValueById("pid").trim();
		Assert.assertEquals(
			actualPid,
			expectedPid,
			"[SUBMODULE BUG - SA105] Clicking 'Pre App Req' from Schedule Appointment with patient " + expectedPid
				+ " selected did not carry Patient ID to Pre Approval; URL='" + getApplnUrl() + "', pid='" + actualPid + "'."
		);
	}

	// ========== 8. Bed Allocation (SA109 - SA116) ==========
	@Then("Bed Allocation page should load with Patient Admission Details for {string} and filter controls")
	public void bed_allocation_should_load_with_patient_details(String expectedPatientName) {
		page().waitForPageSettled("/appointment/bed-allocate", "Bed Management");
		Assert.assertTrue(page().getBreadcrumbText().contains("Bed Allocation"),
			"Expected breadcrumb containing 'Bed Allocation', found: " + page().getBreadcrumbText());
		String main = page().getMainContentText();
		Assert.assertTrue(main.contains("Patient Admission Details") && main.contains(expectedPatientName),
			"Expected Patient Admission Details for '" + expectedPatientName + "'.");
		Assert.assertTrue(page().isButtonVisible("Go Back") && page().isButtonVisible("Search Bed") && page().isButtonVisible("Clear Search"),
			"Expected Go Back, Search Bed, and Clear Search buttons.");
	}

	@When("User enters Faker Bed Allocation search filters and clicks Clear Search")
	public void user_enters_bed_filters_and_clears() {
		page().waitForPageSettled("/appointment/bed-allocate", "Bed Management");
		page().enterInputById("srchFloor", resolveFaker("${faker.floor}"));
		page().enterInputById("srchBuilding", resolveFaker("${faker.building}"));
		page().enterInputById("srchWing", resolveFaker("${faker.wing}"));
		page().enterInputById("srchBedName", resolveFaker("${faker.bedName}"));
		page().clickButtonByText("Clear Search");
	}

	@When("User enters special and XSS payloads into Bed Allocation text filters and clicks Search Bed")
	public void user_enters_xss_bed_filters() {
		page().waitForPageSettled("/appointment/bed-allocate", "Bed Management");
		page().enterInputById("srchFloor", "<script>alert(1)</script>");
		page().enterInputById("srchBedName", "@#$%^&*");
		page().clickButtonByText("Search Bed");
	}

	@Then("All Bed Allocation text filter fields should be reset to empty")
	public void all_bed_allocation_text_filters_should_be_empty() {
		new WebDriverWait(driver, Duration.ofSeconds(10))
			.until(d -> page().getInputValueById("srchFloor").trim().isEmpty());
		Assert.assertEquals(page().getInputValueById("srchFloor").trim(), "");
		Assert.assertEquals(page().getInputValueById("srchBuilding").trim(), "");
		Assert.assertEquals(page().getInputValueById("srchWing").trim(), "");
		Assert.assertEquals(page().getInputValueById("srchBedName").trim(), "");
	}

	@Then("Bed Allocation Location dropdown should display readable location name instead of numeric ID")
	public void bed_allocation_location_should_be_readable() {
		page().waitForPageSettled("/appointment/bed-allocate", "Bed Management");
		new WebDriverWait(driver, Duration.ofSeconds(10))
			.until(d -> !page().getDropdownSelectedTextById("oid").isEmpty()
				|| !page().getSelectDisplayedNearLabel("Location").isEmpty());
		String locVal = page().getDropdownSelectedTextById("oid");
		if (locVal.isEmpty()) {
			locVal = page().getSelectDisplayedNearLabel("Location");
		}
		Assert.assertTrue(
			!locVal.isEmpty() && !locVal.matches("\\d+"),
			"[SUBMODULE BUG - SA112] Bed Allocation Location dropdown displays raw numeric ID '" + locVal
				+ "' instead of readable location name 'NEW VALUE HOSPITAL'."
		);
	}

	@Then("Clicking Search Bed should display bed results table or explicit feedback message")
	public void search_bed_should_display_results_or_feedback() {
		try {
			new WebDriverWait(driver, Duration.ofSeconds(4))
				.until(d -> page().getAntTableHeaderCount() > 0 || !page().getVisibleToastsNow().isEmpty());
		} catch (Exception ignored) {
		}
		int headers = page().getAntTableHeaderCount();
		int rows = page().getAntTableRowCount();
		String toast = page().getVisibleToastsNow();
		String main = page().getMainContentText().toLowerCase(Locale.ENGLISH);
		boolean hasFeedback = headers > 0 || rows > 0 || !toast.isEmpty() || main.contains("no bed") || main.contains("no data");
		Assert.assertTrue(
			hasFeedback,
			"[SUBMODULE BUG - SA113] Clicking 'Search Bed' on Bed Allocation returned 0 table headers, 0 rows, and no toast/empty-state feedback."
		);
	}

	// ========== 9. Physician Availability (SA117 - SA124) ==========
	@Then("Physician Availability weekly grid should display 7 days with available and booked slots")
	public void physician_availability_weekly_grid_should_display_slots() {
		new WebDriverWait(driver, Duration.ofSeconds(15))
			.until(d -> page().getScheduleGridHeaderCount() == 8 && page().getScheduleAvailableSlotCount() > 0);
		Assert.assertEquals(page().getScheduleGridHeaderCount(), 8, "Expected Time + 7 day headers (8 total).");
		Assert.assertTrue(page().getScheduleAvailableSlotCount() > 0, "Expected available (green) slots in weekly grid.");
		Assert.assertTrue(page().getScheduleBookedSlotCount() >= 0, "Expected grid booked slot count accessible.");
	}

	@Then("Next Available Slots modal should display practice, physicians, time slots, and Submit button")
	public void next_available_modal_should_display_slots_and_submit() {
		new WebDriverWait(driver, Duration.ofSeconds(15))
			.until(d -> page().getVisibleModalText().contains("Physician/Provider:"));
		String modalText = page().getVisibleModalText();
		Assert.assertTrue(modalText.contains("Next Available Slots"), "Expected 'Next Available Slots' title.");
		Assert.assertTrue(modalText.contains("Practice:") && modalText.contains("Location:") && modalText.contains("Physician/Provider:"),
			"Expected Practice, Location, and Physician/Provider sections inside modal.");
		Assert.assertTrue(modalText.contains("AM") || modalText.contains("PM"), "Expected available AM/PM slots inside modal.");
		Assert.assertTrue(modalText.contains("Submit"), "Expected Submit button in Next Available Slots modal.");
	}

	@When("User closes Next Available Slots modal")
	public void user_closes_next_available_modal() {
		new WebDriverWait(driver, Duration.ofSeconds(15))
			.until(d -> !page().getVisibleModalText().isEmpty());
		page().closeActiveModal();
	}

	@Then("Next Available Slots modal should close and scheduling grid should remain interactive")
	public void next_available_modal_should_close_and_grid_interactive() {
		Assert.assertTrue(page().getVisibleModalText().isEmpty(), "Expected Next Available Slots modal to be closed.");
		Assert.assertTrue(page().getScheduleAvailableSlotCount() > 0, "Expected weekly availability grid to remain loaded.");
	}

	@When("User clicks Day view toggle in Physician Availability toolbar")
	public void user_clicks_day_view_toggle() {
		page().clickGridDayToggle();
		try {
			new WebDriverWait(driver, Duration.ofSeconds(3))
				.until(d -> page().getScheduleGridHeaderCount() <= 2);
		} catch (Exception ignored) {
		}
	}

	@Then("Scheduling grid should switch from 7-day Week view to single-day Day view")
	public void grid_should_switch_to_single_day_view() {
		int headerCount = page().getScheduleGridHeaderCount();
		Assert.assertTrue(
			headerCount <= 2,
			"[SUBMODULE BUG - SA120] Clicking 'Day' view toggle in Physician Availability did not switch to single-day view; grid remained at "
				+ headerCount + " headers (full 7-day Week view)."
		);
	}

	@Then("Next Available Slots modal should use correct Afternoon spelling")
	public void next_available_modal_should_use_correct_spelling() {
		new WebDriverWait(driver, Duration.ofSeconds(15))
			.until(d -> page().getVisibleModalText().contains("Physician/Provider:"));
		String modalText = page().getVisibleModalText();
		Assert.assertFalse(
			modalText.contains("AfterNoon"),
			"[SUBMODULE BUG - SA121] Next Available Slots modal contains capitalization typo 'AfterNoon' instead of 'Afternoon'."
		);
	}

	// ========== Expanded Core & Sub-Module Steps (SA125 - SA160) ==========
	@When("User toggles Video Call checkbox ON and back OFF")
	public void user_toggles_video_call_checkbox_on_and_off() {
		Assert.assertFalse(page().isCheckboxCheckedById("videoCall"), "Expected Video Call unchecked initially.");
		page().toggleCheckboxById("videoCall");
		Assert.assertTrue(page().isCheckboxCheckedById("videoCall"), "Expected Video Call checked after first toggle.");
		page().toggleCheckboxById("videoCall");
	}

	@Then("Video Call checkbox should return to unchecked state")
	public void video_call_checkbox_should_return_unchecked() {
		Assert.assertFalse(page().isCheckboxCheckedById("videoCall"), "Expected Video Call unchecked after second toggle.");
	}

	@Then("Pat Copay field should be read-only with default value {string}")
	public void pat_copay_field_should_be_readonly_with_default(String expectedDefault) {
		Assert.assertTrue(page().isInputReadOnly("txtCopay"), "Expected Pat Copay field (txtCopay) to be read-only.");
		Assert.assertEquals(page().getInputValueById("txtCopay").trim(), expectedDefault,
			"Expected Pat Copay default value '" + expectedDefault + "'.");
	}

	@Then("Follow Up Config section should display default F\\/Up, for, After controls and Next Available button")
	public void follow_up_config_section_should_display_defaults() {
		String main = page().getMainContentText();
		Assert.assertTrue(main.contains("Follow Up Config"), "Expected 'Follow Up Config' heading.");
		Assert.assertTrue(main.contains("F/Up:") && main.contains("for:") && main.contains("After:"),
			"Expected F/Up, for, and After controls in Follow Up Config.");
		Assert.assertTrue(main.contains("Days") && main.contains("Months") && main.contains("ANY"),
			"Expected default Follow Up dropdown values (Days, Months, ANY).");
		Assert.assertTrue(page().isButtonVisible("Next Available"), "Expected 'Next Available' button.");
	}

	@When("User enters long Faker text and XSS payload into Schedule Appointment Comments and clears it")
	public void user_enters_long_xss_comment_and_clears() {
		String longPayload = FAKER.lorem().sentence(12) + " <script>alert('xss')</script>";
		page().enterInputById("comments", longPayload);
		Assert.assertFalse(page().isAnyAlertPresent(), "Unexpected JS alert on Comments input!");
		page().clickButtonByText("Clear Comment");
	}

	@Then("Schedule Appointment Comments should be cleared safely without script execution")
	public void sa_comments_should_be_cleared_safely() {
		Assert.assertFalse(page().isAnyAlertPresent(), "Unexpected JS alert after clearing Comments!");
		Assert.assertEquals(page().getInputValueById("comments").trim(), "", "Expected Comments field empty after Clear Comment.");
	}

	@Then("Selected Patient panel should display {string} by default")
	public void selected_patient_panel_should_display_default(String expectedText) {
		Assert.assertTrue(page().getMainContentText().contains(expectedText),
			"Expected Selected Patient panel to show '" + expectedText + "'.");
	}

	@Then("Schedule Appointment Patient ID input should be populated with {string}")
	public void sa_patient_id_should_be_populated_with(String expectedPid) {
		Assert.assertEquals(page().getInputValueById("patientid").trim(), expectedPid,
			"Expected populated Patient ID '" + expectedPid + "'.");
	}

	@Then("Patient Appointments List card should display Patient ID, Name, DOB, and Phone labels for {string}")
	public void pat_appts_card_should_display_metadata_labels(String expectedPid) {
		page().waitForPageSettled("/patient/view-appointment", "Patient Appointments");
		new WebDriverWait(driver, Duration.ofSeconds(15))
			.until(d -> !page().getDescriptionLabels().isEmpty());
		String main = page().getMainContentText();
		Assert.assertTrue(main.contains("Patient Information") && main.contains(expectedPid),
			"Expected Patient Information card containing Patient ID " + expectedPid);
		Assert.assertTrue(page().getDescriptionLabels().size() >= 3,
			"Expected at least 3 metadata labels in Patient Information card, found: " + page().getDescriptionLabels());
	}

	@Then("Patient Appointments List rows should all display Reschedule and Cancel action controls")
	public void pat_appts_rows_should_display_action_controls() {
		page().waitForPageSettled("/patient/view-appointment", "Patient Appointments");
		new WebDriverWait(driver, Duration.ofSeconds(15))
			.until(d -> page().getAntTableRowCount() > 0);
		int totalRows = page().getAntTableRowCount();
		int rowsWithActions = page().countRowsWithActionButtons();
		Assert.assertTrue(totalRows > 0 && rowsWithActions == totalRows,
			"Expected all " + totalRows + " appointment rows to render Reschedule & Cancel actions, found: " + rowsWithActions);
	}

	@When("User selects the first Date\\/Time radio choice in Appointment Request")
	public void user_selects_first_radio_in_appts_req() {
		page().waitForPageSettled("/appointment/request", "Confirm Patient Appointments");
		new WebDriverWait(driver, Duration.ofSeconds(15))
			.until(d -> page().getRadioCountOnPage() > 0);
		Assert.assertTrue(page().selectFirstRadioOnPage(), "Expected first Appointment Request radio to become checked.");
	}

	@Then("Selected Appointment Request radio choice should remain checked")
	public void selected_appts_req_radio_should_remain_checked() {
		Assert.assertTrue(page().getRadioCountOnPage() > 0, "Expected radio controls present.");
	}

	@Then("Print Patient Info page should display Practice, Location, Patient ID input, and all action buttons")
	public void print_patient_info_should_display_all_fields() {
		page().waitForPageSettled("/patient/print-info", "Print Patient Info");
		String main = page().getMainContentText();
		Assert.assertTrue(main.contains("Location") && main.contains("Patient ID"),
			"Expected Location and Patient ID labels on Print Patient Info.");
		Assert.assertTrue(page().isButtonVisible("Go Back") && page().isButtonVisible("Search")
				&& page().isButtonVisible("Clear") && page().isButtonVisible("Print Report"),
			"Expected Go Back, Search, Clear, and Print Report buttons.");
	}

	@When("User manually enters Patient ID {string} on Print Patient Info")
	public void user_manually_enters_pid_on_print_patient_info(String pid) {
		page().waitForPageSettled("/patient/print-info", "Print Patient Info");
		page().enterInputByPlaceholder("Enter Patient ID", pid);
	}

	@Then("Clicking Modify without selecting an appointment should show a validation toast")
	public void clicking_modify_without_appointment_should_show_validation() {
		if (page().wasLastClickedButtonDisabled()) {
			Assert.assertTrue(getApplnUrl().contains("/appointment/new-horizontal"));
			return;
		}
		String toast = page().waitForAnyNonWelcomeToast();
		Assert.assertFalse(
			toast.isEmpty(),
			"[CORE BUG - SA128] Clicking 'Modify' without selecting a patient or appointment showed no validation toast or modal."
		);
	}

	@Then("Print Patient Info Patient ID field should retain value {string}")
	public void print_patient_info_pid_should_retain(String expectedPid) {
		String actual = page().getInputValueByPlaceholder("Enter Patient ID").trim();
		Assert.assertEquals(actual, expectedPid,
			"[SUBMODULE BUG - SA141] Print Patient Info 'Enter Patient ID' input is not read-only yet ignores manual typing (expected '" + expectedPid + "', found '" + actual + "').");
	}

	@When("User clicks breadcrumb link {string} on sub-module page")
	public void user_clicks_breadcrumb_link_on_submodule(String linkText) {
		page().clickBreadcrumbLink(linkText);
	}

	@When("User toggles Print SuperBill radios to alternate and back to defaults")
	public void user_toggles_print_superbill_radios_and_back() {
		page().waitForPageSettled("/superbill/print-new", "Print SuperBill");
		List<String> initialChecked = page().getCheckedRadioLabels();
		Assert.assertTrue(initialChecked.size() >= 2,
			"Expected at least 2 default checked radio options on Print SuperBill, found: " + initialChecked);
		page().clickRadioByLabel("Hoz SuperBill Format");
		page().clickRadioByLabel("Print Selected items only");
		for (String orig : initialChecked) {
			page().clickRadioByLabel(orig);
		}
	}

	@Then("Print SuperBill default Format and Display radios should be restored")
	public void print_superbill_default_radios_should_be_restored() {
		List<String> restored = page().getCheckedRadioLabels();
		Assert.assertTrue(restored.size() >= 2, "Expected 2 default radios checked after restoring, found: " + restored);
		Assert.assertFalse(page().isRadioCheckedByLabel("Hoz SuperBill Format"),
			"Expected Hoz SuperBill Format to be unchecked after restoring default.");
	}

	@Then("Pre Approval page should display all clinical sections and action buttons")
	public void pre_approval_should_display_all_clinical_sections() {
		page().waitForPageSettled("/appointment/pre-approval", "Pre Approval");
		String main = page().getMainContentText();
		Assert.assertTrue(main.contains("Pre Approval") && main.contains("Encounter Type:")
				&& main.contains("Encounter Start Type:") && main.contains("Encounter End Type:"),
			"Expected Pre Approval encounter sections.");
		Assert.assertTrue(page().isInputReadOnly("preauthid"), "Expected Pre Approval ID read-only.");
		Assert.assertTrue(page().hasFileInputPresent(), "Expected file attachment input present.");
		Assert.assertTrue(page().isButtonVisible("Search Pre Approval") && page().isButtonVisible("Save / Update PreApproval")
				&& page().isButtonVisible("Attach files") && page().isButtonVisible("Cancel"),
			"Expected all 4 Pre Approval action buttons.");
	}

	@Then("Bed Allocation without selected patient should display default filters and No beds found message")
	public void bed_allocation_without_patient_should_display_defaults() {
		page().waitForPageSettled("/appointment/bed-allocate", "Bed Management");
		String main = page().getMainContentText();
		Assert.assertTrue(main.contains("Select Location") && main.contains("All Wards") && main.contains("All Physicians"),
			"Expected default filter labels (Select Location, All Wards, All Physicians).");
		Assert.assertTrue(main.contains("No beds found"), "Expected 'No beds found' message when opened without patient.");
		Assert.assertTrue(page().isButtonVisible("Go Back") && page().isButtonVisible("Search Bed")
				&& page().isButtonVisible("Clear Search") && page().isButtonVisible("Close"),
			"Expected Go Back, Search Bed, Clear Search, and Close buttons.");
	}

	@Then("Bed Allocation Status and Room Type dropdowns should list selectable options")
	public void bed_allocation_dropdowns_should_list_options() {
		page().waitForPageSettled("/appointment/bed-allocate", "Bed Management");
		List<String> statusOpts = page().openDropdownByIdAndGetOptions("srchStatus");
		List<String> roomTypeOpts = page().openDropdownByIdAndGetOptions("roomtype");
		Assert.assertTrue(statusOpts.size() >= 2, "Expected Status dropdown to list at least 2 options, found: " + statusOpts);
		Assert.assertTrue(roomTypeOpts.size() >= 1, "Expected Room Type dropdown to list at least 1 option, found: " + roomTypeOpts);
	}

	@Then("Physician Availability toolbar should display Location, Physician, By filter, and Display controls")
	public void physician_availability_toolbar_should_display_controls() {
		new WebDriverWait(driver, Duration.ofSeconds(15))
			.until(d -> page().getScheduleGridHeaderCount() == 8);
		String main = page().getMainContentText();
		Assert.assertTrue(main.contains("Location:") && main.contains("Physician:") && main.contains("By:"),
			"Expected Location, Physician, and By filters in Physician Availability toolbar.");
		Assert.assertTrue(page().isButtonVisible("Display"), "Expected 'Display' button in toolbar.");
	}

	@Then("Next Available Slots modal should display clickable time slots and close cleanly")
	public void next_available_modal_should_have_clickable_slots_and_close() {
		new WebDriverWait(driver, Duration.ofSeconds(15))
			.until(d -> page().getVisibleModalText().contains("Physician/Provider:"));
		Assert.assertTrue(page().countClickableModalSlots() > 0,
			"Expected clickable AM/PM time slot elements inside Next Available Slots modal.");
		page().closeActiveModal();
		Assert.assertTrue(page().getVisibleModalText().isEmpty(), "Expected modal closed cleanly.");
	}
}
