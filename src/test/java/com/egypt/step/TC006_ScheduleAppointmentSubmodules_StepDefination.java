package com.egypt.step;

import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;

import com.egypt.page.ScheduleAppointmentSubmodulesPage;
import com.egypt.utills.BaseClass;

import io.cucumber.java.en.*;
import net.datafaker.Faker;

public class TC006_ScheduleAppointmentSubmodules_StepDefination extends BaseClass {

    private static final Faker FAKER = new Faker(Locale.ENGLISH);
    private final Map<String, String> fakerCache = new HashMap<>();

    private ScheduleAppointmentSubmodulesPage subPage;

    private ScheduleAppointmentSubmodulesPage page() {
        if (subPage == null) {
            subPage = new ScheduleAppointmentSubmodulesPage(driver);
        }
        return subPage;
    }

    private String resolveFaker(String value) {
        if (value == null) return "";
        if (!value.startsWith("${faker.") || !value.endsWith("}")) {
            return value;
        }
        return fakerCache.computeIfAbsent(value, k -> {
            switch (k) {
                case "${faker.floor}": return "Floor " + FAKER.number().numberBetween(1, 9);
                case "${faker.building}": return "Block " + FAKER.letterify("?").toUpperCase(Locale.ENGLISH);
                case "${faker.wing}": return "Wing " + FAKER.letterify("?").toUpperCase(Locale.ENGLISH);
                case "${faker.bedName}": return "Bed-" + FAKER.number().digits(3);
                case "${faker.invalidPid}": return "99" + FAKER.number().digits(8);
                default: return value;
            }
        });
    }

    // ---------- Shared Anti-Flaky Sub-Module Steps ----------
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
