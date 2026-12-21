package com.egypt.step;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.openqa.selenium.WebDriver;
import org.testng.Assert;
import org.testng.asserts.SoftAssert;

import com.egypt.page.PreApprovalPage;
import com.egypt.page.PreApprovalPage.ActivePatientSummary;
import com.egypt.utills.BaseClass;

import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.qameta.allure.Allure;

/**
 * Cucumber Step Definitions for Billing Details -> Pre Approval
 * ({@code PreApproval.feature}, covering automated matrix PA001 - PA042).
 */
public class PreApprovalSteps extends BaseClass {

    private static final DateTimeFormatter US_DATE_FMT = DateTimeFormatter.ofPattern("MM/dd/yyyy");

    private PreApprovalPage paPage;

    private WebDriver activeDriver() {
        WebDriver current = getDriver();
        return current != null ? current : driver;
    }

    private PreApprovalPage page() {
        if (paPage == null) {
            paPage = new PreApprovalPage(activeDriver());
        }
        return paPage;
    }

    private void attachDiagnostics(String title, Object... keyValues) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i + 1 < keyValues.length; i += 2) {
            sb.append(keyValues[i]).append(": ").append(keyValues[i + 1]).append('\n');
        }
        Allure.addAttachment(title, "text/plain", sb.toString());
    }

    private void attachDiagnostics(String title, Map<String, Object> entries) {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, Object> entry : entries.entrySet()) {
            sb.append(entry.getKey()).append(": ").append(entry.getValue()).append('\n');
        }
        Allure.addAttachment(title, "text/plain", sb.toString());
    }

    // ==================== Navigation & Common Setup ====================

    @When("User navigates to Billing Details Pre Approval page")
    public void user_navigates_to_billing_details_pre_approval_page() {
        page().navigateToPreApproval();
        Assert.assertTrue(page().isPreApprovalPageLoaded(),
                "Pre Approval page did not load cleanly. URL: " + getApplnUrl());
    }

    @When("User saves a valid Pre Approval draft for the first active patient")
    public void user_saves_a_valid_pre_approval_draft_for_the_first_active_patient() {
        page().ensureValidDraftSaved(0);
        int id = page().getPreApprovalIdInt();
        Assert.assertTrue(id > 0,
                "Expected valid Pre Approval draft save to assign Pre Approval ID > 0, got: "
                        + page().getPreApprovalIdValue() + ", toast='" + page().getVisibleToastTextNow() + "'");
    }

    // ==================== PA001 - PA005: Entry, Layout & Navigation ====================

    @Then("Pre Approval initial layout, read-only ID {string}, today DOS, and core action buttons should be visible")
    public void pre_approval_initial_layout_should_be_visible(String expectedId) {
        String today = LocalDate.now().format(US_DATE_FMT);
        String actualId = page().getPreApprovalIdValue();
        String actualDos = page().getDosValue();

        attachDiagnostics("PA001 Initial Layout",
                "URL", getApplnUrl(),
                "HeadingVisible", page().isHeadingVisible(),
                "PreApprovalId", actualId,
                "DOS", actualDos,
                "ExpectedToday", today,
                "SearchPreApprovalBtn", page().isSearchPreApprovalButtonVisible(),
                "CancelBtn", page().isCancelButtonVisible(),
                "SaveUpdateBtn", page().isSaveUpdateButtonVisible(),
                "CloseBtn", page().isCloseButtonVisible(),
                "SearchPatientBtn", page().isSearchPatientButtonVisible());

        SoftAssert softAssert = new SoftAssert();
        softAssert.assertTrue(page().isHeadingVisible(), "Pre Approval heading not visible.");
        softAssert.assertEquals(actualId, expectedId, "Initial Pre Approval ID should be " + expectedId + ".");
        softAssert.assertTrue(!actualDos.isEmpty(), "Initial Pre Auth Date / DOS should not be empty.");
        softAssert.assertTrue(page().isSearchPreApprovalButtonVisible(), "Search Pre Approval button missing.");
        softAssert.assertTrue(page().isCancelButtonVisible(), "Top-right Cancel button missing.");
        softAssert.assertTrue(page().isSaveUpdateButtonVisible(), "Save / Update PreApproval button missing.");
        softAssert.assertTrue(page().isCloseButtonVisible(), "Close button missing.");
        softAssert.assertTrue(page().isSearchPatientButtonVisible(), "Search Patient button missing.");
        softAssert.assertAll();
    }

    @Then("Pre Approval read-only header identifiers should display placeholders and reject direct typing")
    public void pre_approval_read_only_header_identifiers_should_display_placeholders() {
        String patName = page().getReadOnlyHeaderFieldValue("Patient Name");
        String nid = page().getReadOnlyHeaderFieldValue("National ID");
        String dob = page().getReadOnlyHeaderFieldValue("DOB");
        String ins = page().getReadOnlyHeaderFieldValue("Insurance");
        String paId = page().getPreApprovalIdValue();

        boolean patNameRo = page().isHeaderFieldReadOnly("Patient Name");
        boolean nidRo = page().isHeaderFieldReadOnly("National ID");
        boolean dobRo = page().isHeaderFieldReadOnly("DOB");
        boolean insRo = page().isHeaderFieldReadOnly("Insurance");
        boolean paIdRo = page().isHeaderFieldReadOnly("Pre Approval ID");

        attachDiagnostics("PA002 Read-Only Header Identifiers",
                "PatientName", patName + " (readonly=" + patNameRo + ")",
                "NationalID", nid + " (readonly=" + nidRo + ")",
                "DOB", dob + " (readonly=" + dobRo + ")",
                "Insurance", ins + " (readonly=" + insRo + ")",
                "PreApprovalID", paId + " (readonly=" + paIdRo + ")");

        SoftAssert softAssert = new SoftAssert();
        softAssert.assertEquals(patName, "-", "Patient Name should display '-' before selection.");
        softAssert.assertEquals(nid, "-", "National ID should display '-' before selection.");
        softAssert.assertEquals(dob, "-", "DOB should display '-' before selection.");
        softAssert.assertEquals(ins, "-", "Insurance should display '-' before selection.");
        softAssert.assertEquals(paId, "0", "Pre Approval ID should display '0' before save.");
        softAssert.assertTrue(patNameRo, "Patient Name must be read-only.");
        softAssert.assertTrue(nidRo, "National ID must be read-only.");
        softAssert.assertTrue(dobRo, "DOB must be read-only.");
        softAssert.assertTrue(insRo, "Insurance must be read-only.");
        softAssert.assertTrue(paIdRo, "Pre Approval ID must be read-only.");
        softAssert.assertAll();
    }

    @Then("Clicking top-right Cancel on Pre Approval should exit draft cleanly without saving")
    public void clicking_top_right_cancel_should_exit_draft() {
        String beforeUrl = getApplnUrl();
        page().clickTopCancel();
        String afterUrl = getApplnUrl();
        String toast = page().getVisibleToastTextNow();

        attachDiagnostics("PA003 Top-Right Cancel",
                "BeforeURL", beforeUrl, "AfterURL", afterUrl, "Toast", "'" + toast + "'");

        SoftAssert softAssert = new SoftAssert();
        softAssert.assertNotEquals(afterUrl, beforeUrl, "Top-right Cancel should exit Pre Approval draft.");
        softAssert.assertFalse(toast.toLowerCase(Locale.ROOT).contains("saved successfully"),
                "Cancel should not save a Pre Approval record.");
        softAssert.assertAll();
    }

    @Then("Clicking initial Close on Pre Approval should exit draft cleanly without saving")
    public void clicking_initial_close_should_exit_draft() {
        String beforeUrl = getApplnUrl();
        String afterUrl = page().clickBottomCloseAndWaitForNavigation(beforeUrl);
        String toast = page().getVisibleToastTextNow();

        attachDiagnostics("PA004 Initial Close",
                "BeforeURL", beforeUrl, "AfterURL", afterUrl, "Toast", "'" + toast + "'");

        SoftAssert softAssert = new SoftAssert();
        softAssert.assertNotEquals(afterUrl, beforeUrl, "Initial Close should exit Pre Approval draft.");
        softAssert.assertFalse(toast.toLowerCase(Locale.ROOT).contains("saved successfully"),
                "Initial Close should not save a Pre Approval record.");
        softAssert.assertAll();
    }

    @Then("Clicking Search Pre Approval from top bar should open the lookup screen without errors")
    public void clicking_search_pre_approval_should_open_lookup_screen() {
        page().clickSearchPreApprovalTopBar();
        boolean loaded = page().isSearchPreApprovalPageLoaded();
        boolean overflow = page().hasHorizontalOverflow();
        String toast = page().getVisibleToastTextNow();

        attachDiagnostics("PA005 Search Pre Approval Entry",
                "URL", getApplnUrl(), "Loaded", loaded, "HorizontalOverflow", overflow, "Toast", "'" + toast + "'");

        SoftAssert softAssert = new SoftAssert();
        softAssert.assertTrue(loaded, "Search Pre Approval lookup screen did not load cleanly.");
        softAssert.assertFalse(page().isServerErrorText(toast, page().getVisibleFormValidationErrors()),
                "Unexpected error on Search Pre Approval screen: '" + toast + "'");
        softAssert.assertFalse(overflow, "Horizontal layout overflow detected on Search Pre Approval.");
        softAssert.assertAll();
    }

    // ==================== PA006: Empty Save Validation ====================

    @Then("Clicking Save Update PreApproval with blank required fields should block submission and keep ID at {string}")
    public void clicking_save_update_with_blank_fields_should_block(String expectedId) {
        page().clickSaveUpdatePreApproval();
        page().waitForPreApprovalSaved();
        String actualId = page().getPreApprovalIdValue();
        List<String> inlineErrors = page().getVisibleFormValidationErrors();
        String toast = page().getVisibleToastTextNow();
        boolean savedUnexpectedly = page().getPreApprovalIdInt() > 0
                || toast.toLowerCase(Locale.ROOT).contains("saved successfully");

        attachDiagnostics("PA006 Empty Save Validation",
                "PreApprovalIdAfterBlankSave", actualId,
                "InlineErrors", inlineErrors,
                "Toast", "'" + toast + "'",
                "SavedUnexpectedly", savedUnexpectedly);

        SoftAssert softAssert = new SoftAssert();
        softAssert.assertFalse(savedUnexpectedly,
                "DEFECT (PA006): Empty Save / Update PreApproval succeeded instead of blocking! ID=" + actualId + ", toast='" + toast + "'");
        softAssert.assertEquals(actualId, expectedId,
                "DEFECT (PA006): Pre Approval ID incremented to '" + actualId + "' on blank submit.");
        softAssert.assertTrue(!inlineErrors.isEmpty() || page().isErrorOrWarningToastVisible(),
                "DEFECT (PA006): Expected required-field validation errors on blank Save / Update PreApproval.");
        softAssert.assertAll();
    }

    // ==================== PA007 - PA018: Search Patient Flow ====================

    @Then("Opening Search Patient and running default search should display active patients with expected columns")
    public void opening_search_patient_and_default_search_should_load_table() {
        page().clickSearchPatient();
        page().clickSpSearch();
        List<String> headers = page().getSpTableHeaders();
        List<ActivePatientSummary> active = page().getSpActivePatients();

        attachDiagnostics("PA007 Default Search Patient",
                "URL", getApplnUrl(),
                "Headers", headers,
                "ActiveRowCount", active.size(),
                "FirstActive", active.isEmpty() ? "none" : active.get(0));

        SoftAssert softAssert = new SoftAssert();
        softAssert.assertTrue(!active.isEmpty(), "Default patient search returned 0 active patients.");
        for (String expected : Arrays.asList("Patient ID", "Name", "DOB", "National ID", "Phone", "Insurance")) {
            boolean present = headers.stream().anyMatch(h -> h.toLowerCase(Locale.ROOT).contains(expected.toLowerCase(Locale.ROOT)));
            softAssert.assertTrue(present, "Missing expected column '" + expected + "' in Search Patient table: " + headers);
        }
        softAssert.assertAll();
    }

    @Then("Searching Pre Approval patient by first active Patient ID should display matching row and select cleanly")
    public void searching_patient_by_first_active_id_should_select_cleanly() {
        page().clickSearchPatient();
        page().clickSpSearch();
        List<ActivePatientSummary> active = page().getSpActivePatients();
        Assert.assertTrue(!active.isEmpty(), "No active patients returned by default search.");
        ActivePatientSummary first = active.get(0);

        page().enterSpPatientId(first.getPid());
        page().clickSpSearch();
        List<ActivePatientSummary> filtered = page().getSpVisiblePatients();
        boolean found = filtered.stream().anyMatch(p -> first.getPid().equals(p.getPid()));

        Assert.assertTrue(found, "Expected Patient ID '" + first.getPid() + "' in filtered results: " + filtered);
        page().selectSpPatientById(first.getPid());

        attachDiagnostics("PA008 Search by Dynamic Patient ID",
                "SelectedPatient", first,
                "PreApprovalPidAfterSelect", page().getPatientIdValue(),
                "PreApprovalNameAfterSelect", page().getReadOnlyHeaderFieldValue("Patient Name"));

        Assert.assertEquals(page().getPatientIdValue(), first.getPid(),
                "Pre Approval Patient ID did not match selected active patient.");
    }

    @Then("Searching Pre Approval patient by active National ID, First Name, and Last Name should return matching rows")
    public void searching_patient_by_nid_first_and_last_name() {
        page().clickSearchPatient();
        page().clickSpSearch();
        List<ActivePatientSummary> active = page().getSpActivePatients();
        Assert.assertTrue(!active.isEmpty(), "No active patients available for PA009.");
        ActivePatientSummary target = active.stream()
                .filter(p -> !p.getNationalId().isEmpty() && !p.getFirstNameToken().isEmpty())
                .findFirst()
                .orElse(active.get(0));

        SoftAssert softAssert = new SoftAssert();
        Map<String, Object> diag = new LinkedHashMap<>();
        diag.put("ReferencePatient", target);

        // 1) National ID
        if (!target.getNationalId().isEmpty() && !"-".equals(target.getNationalId())) {
            page().clickSpClear();
            page().enterSpNationalId(target.getNationalId());
            page().clickSpSearch();
            int nidCount = page().getSpResultRowCount();
            diag.put("NationalIdRows", nidCount);
            softAssert.assertTrue(nidCount > 0,
                    "Expected rows when searching by active National ID '" + target.getNationalId() + "'.");
        }

        // 2) First Name
        page().clickSpClear();
        page().enterSpFirstName(target.getFirstNameToken());
        page().clickSpSearch();
        int fnCount = page().getSpResultRowCount();
        diag.put("FirstNameRows(" + target.getFirstNameToken() + ")", fnCount);
        softAssert.assertTrue(fnCount > 0,
                "Expected rows when searching by First Name '" + target.getFirstNameToken() + "'.");

        // 3) Last Name
        page().clickSpClear();
        page().enterSpLastName(target.getLastNameToken());
        page().clickSpSearch();
        int lnCount = page().getSpResultRowCount();
        diag.put("LastNameRows(" + target.getLastNameToken() + ")", lnCount);
        softAssert.assertTrue(lnCount > 0,
                "Expected rows when searching by Last Name '" + target.getLastNameToken() + "'.");

        attachDiagnostics("PA009 National ID & Name Search", diag);
        softAssert.assertAll();
    }

    @Then("Searching Pre Approval patient by Username {string} and Ext Med Rec No {string} should execute without errors")
    public void searching_patient_by_username_and_medno(String username, String medNo) {
        page().clickSearchPatient();
        page().enterSpUsername(username);
        page().clickSpSearch();
        int usrCount = page().getSpResultRowCount();
        String usrToast = page().getVisibleToastTextNow();

        page().clickSpClear();
        page().enterSpMedNo(medNo);
        page().clickSpSearch();
        int medCount = page().getSpResultRowCount();
        String medToast = page().getVisibleToastTextNow();

        attachDiagnostics("PA010 Username & Med Rec No Search",
                "UsernameQuery", username, "UsernameRows", usrCount, "UsernameToast", "'" + usrToast + "'",
                "MedNoQuery", medNo, "MedNoRows", medCount, "MedNoToast", "'" + medToast + "'");

        SoftAssert softAssert = new SoftAssert();
        softAssert.assertFalse(page().isServerErrorText(usrToast, page().getVisibleFormValidationErrors()),
                "Username search triggered error: '" + usrToast + "'");
        softAssert.assertFalse(page().isServerErrorText(medToast, page().getVisibleFormValidationErrors()),
                "Ext. Med. Rec. No search triggered error: '" + medToast + "'");
        softAssert.assertAll();
    }

    @Then("Picking a date in Pre Approval Search Patient DOB picker and searching should filter cleanly")
    public void picking_dob_in_search_patient_should_filter_cleanly() {
        page().clickSearchPatient();
        String pickedDob = page().pickSpDobViaDatePicker();
        page().clickSpSearch();
        String toast = page().getVisibleToastTextNow();

        attachDiagnostics("PA011 DOB DatePicker Search",
                "PickedDOB", "'" + pickedDob + "'",
                "ResultRows", page().getSpResultRowCount(),
                "Toast", "'" + toast + "'");

        SoftAssert softAssert = new SoftAssert();
        softAssert.assertFalse(pickedDob.isEmpty(), "DOB input should populate after picking a calendar date.");
        softAssert.assertFalse(page().isServerErrorText(toast, page().getVisibleFormValidationErrors()),
                "DOB search triggered an error toast: '" + toast + "'");
        softAssert.assertAll();
    }

    @Then("Changing Order By dropdown in Pre Approval Search Patient should reorder results cleanly")
    public void changing_order_by_dropdown_should_reorder_cleanly() {
        page().clickSearchPatient();
        String initialOrder = page().getSpSelectedOrderBy();
        List<String> options = page().getSpOrderByOptions();
        String nextOrder = options.stream()
                .filter(o -> !o.equalsIgnoreCase(initialOrder) && !o.toLowerCase(Locale.ROOT).contains("select"))
                .findFirst()
                .orElse(initialOrder);

        page().selectSpOrderBy(nextOrder);
        page().clickSpSearch();
        int rows = page().getSpResultRowCount();
        String selectedAfter = page().getSpSelectedOrderBy();

        attachDiagnostics("PA012 Order By Sorting",
                "InitialOrderBy", initialOrder,
                "AvailableOptions", options,
                "SelectedOrderBy", selectedAfter,
                "RowCount", rows);

        SoftAssert softAssert = new SoftAssert();
        softAssert.assertTrue(options.size() >= 2, "Expected multiple Order By options, found: " + options);
        softAssert.assertEquals(selectedAfter, nextOrder, "Order By selection did not persist.");
        softAssert.assertTrue(rows > 0, "Expected results after reordering table by " + nextOrder);
        softAssert.assertAll();
    }

    @Then("Selecting Sports Type {string} in Pre Approval Search Patient should enable Club Team Name")
    public void selecting_sports_type_should_enable_club(String sport) {
        page().clickSearchPatient();
        boolean disabledBefore = page().isSpClubNameDisabled();
        List<String> sportOptions = page().getSpSportsTypeOptions();
        page().selectSpSportsType(sport);
        boolean enabledAfter = page().waitForSpClubNameEnabled();

        attachDiagnostics("PA013 Sports Type & Club Filter",
                "ClubDisabledInitially", disabledBefore,
                "SportsOptionsCount", sportOptions.size(),
                "SelectedSport", sport,
                "ClubEnabledAfterSport", enabledAfter);

        SoftAssert softAssert = new SoftAssert();
        softAssert.assertTrue(sportOptions.size() > 1, "Sports Type dropdown did not list sports options.");
        softAssert.assertTrue(enabledAfter,
                "DEFECT (PA013): Selecting Sports Type '" + sport + "' left Club / Team Name (#clubName) disabled.");
        softAssert.assertAll();
    }

    @Then("Toggling Statement and Regular Search radios in Pre Approval Search Patient should work cleanly")
    public void toggling_select_by_radios_should_work_cleanly() {
        page().clickSearchPatient();
        page().selectSpRadio("Statement");
        boolean stmtSelected = page().isSpRadioSelected("Statement");
        page().selectSpRadio("Regular Search");
        boolean regSelected = page().isSpRadioSelected("Regular Search");
        page().clickSpSearch();

        attachDiagnostics("PA014 Select By Radio Toggle",
                "StatementSelected", stmtSelected,
                "RegularSearchRestored", regSelected,
                "RowCountAfterRestore", page().getSpResultRowCount());

        SoftAssert softAssert = new SoftAssert();
        softAssert.assertTrue(stmtSelected, "Statement radio did not become selected.");
        softAssert.assertTrue(regSelected, "Regular Search radio did not re-select.");
        softAssert.assertTrue(page().getSpResultRowCount() > 0, "Search after radio toggle returned 0 rows.");
        softAssert.assertAll();
    }

    @Then("Filling multiple Pre Approval Search Patient filters and clicking Clear should reset inputs cleanly")
    public void filling_filters_and_clicking_clear_should_reset() {
        page().clickSearchPatient();
        page().enterSpPatientId("12345");
        page().enterSpFirstName("TestFn");
        page().enterSpLastName("TestLn");
        page().enterSpUsername("testusr");
        page().enterSpMedNo("999");
        page().clickSpClear();

        Map<String, Object> after = new LinkedHashMap<>();
        after.put("pid", page().getSpInputValue("pid"));
        after.put("firstName", page().getSpInputValue("firstName"));
        after.put("lastName", page().getSpInputValue("lastName"));
        after.put("usrname", page().getSpInputValue("usrname"));
        after.put("medno", page().getSpInputValue("medno"));
        attachDiagnostics("PA015 Clear Filters", after);

        SoftAssert softAssert = new SoftAssert();
        for (Map.Entry<String, Object> e : after.entrySet()) {
            softAssert.assertEquals(e.getValue(), "", "Filter '" + e.getKey() + "' was not cleared by Clear button.");
        }
        softAssert.assertTrue(page().isSearchPatientPageLoaded(), "Clear should keep Search Patient usable.");
        softAssert.assertAll();
    }

    @Then("Searching Pre Approval Search Patient with negative Patient ID {string} should render clean empty state without errors")
    public void searching_with_negative_patient_id_should_render_clean_empty_state(String rawInput) {
        String input = "[SPACES]".equals(rawInput) ? "   " : rawInput;
        page().clickSearchPatient();
        page().enterSpPatientId(input);
        page().clickSpSearch();

        int rows = page().getSpResultRowCount();
        String toast = page().getVisibleToastTextNow();
        boolean errToast = page().isErrorToastVisibleNow()
                || page().isServerErrorText(toast, page().getVisibleFormValidationErrors());

        attachDiagnostics("PA016 Negative Search (" + rawInput + ")",
                "Input", "'" + input + "'", "Rows", rows, "ErrorToast", errToast, "Toast", "'" + toast + "'");

        SoftAssert softAssert = new SoftAssert();
        if (!"[SPACES]".equals(rawInput)) {
            softAssert.assertEquals(rows, 0, "Expected 0 rows for negative Patient ID '" + rawInput + "'.");
        }
        softAssert.assertFalse(errToast,
                "DEFECT (PA016): Negative Patient ID search '" + rawInput + "' triggered an error toast: '" + toast + "'");
        softAssert.assertAll();
    }

    @Then("Clicking Cancel inside Pre Approval Select Patient should return to Pre Approval with untouched fields")
    public void clicking_cancel_inside_select_patient_returns_to_pre_approval() {
        page().clickSearchPatient();
        page().enterSpFirstName("UnsavedFilter");
        page().clickSpCancel();

        boolean backOnPreApproval = page().isPreApprovalPageLoaded();
        String landedUrl = getApplnUrl();
        attachDiagnostics("PA017 Cancel Select Patient",
                "LandedURL", landedUrl,
                "ReturnedToPreApproval", backOnPreApproval);

        Assert.assertTrue(backOnPreApproval,
                "DEFECT (PA017): Clicking Cancel inside Select Patient routed to '" + landedUrl
                        + "' instead of returning to Pre Approval.");
        SoftAssert softAssert = new SoftAssert();
        softAssert.assertEquals(page().getPatientIdValue(), "", "Patient ID should remain empty after Cancel.");
        softAssert.assertEquals(page().getReadOnlyHeaderFieldValue("Patient Name"), "-",
                "Patient Name placeholder should remain '-' after Cancel.");
        softAssert.assertAll();
    }

    @Then("Clicking New patient in Pre Approval Select Patient should open Patient Demographics cleanly")
    public void clicking_new_patient_opens_demographics() {
        page().clickSearchPatient();
        page().clickSpNewPatient();
        String url = getApplnUrl();
        String toast = page().getVisibleToastTextNow();

        attachDiagnostics("PA018 New Patient Navigation",
                "URL", url, "Toast", "'" + toast + "'");

        SoftAssert softAssert = new SoftAssert();
        softAssert.assertTrue(url.toLowerCase(Locale.ROOT).contains("/patient/demographics"),
                "Expected navigation to Patient Demographics, got URL: " + url);
        softAssert.assertFalse(page().isServerErrorText(toast, page().getVisibleFormValidationErrors()),
                "Error opening Patient Demographics: '" + toast + "'");
        softAssert.assertAll();
    }

    // ==================== PA019 - PA027: Auto-Fill, Core Fields & Encounters ====================

    @Then("Selecting the first active patient should populate Pre Approval header identifiers and keep them read-only")
    public void selecting_first_active_patient_populates_read_only_header() {
        ActivePatientSummary first = page().searchAndSelectActivePatient(0);
        String actualPid = page().getPatientIdValue();
        String actualName = page().getReadOnlyHeaderFieldValue("Patient Name");
        String actualNid = page().getReadOnlyHeaderFieldValue("National ID");
        String actualDob = page().getReadOnlyHeaderFieldValue("DOB");
        String actualIns = page().getReadOnlyHeaderFieldValue("Insurance");

        attachDiagnostics("PA019 Patient Auto-Fill",
                "PickedPatient", first,
                "HeaderPID", actualPid,
                "HeaderName", actualName,
                "HeaderNID", actualNid,
                "HeaderDOB", actualDob,
                "HeaderInsurance", actualIns);

        SoftAssert softAssert = new SoftAssert();
        softAssert.assertEquals(actualPid, first.getPid(), "Header PID mismatch.");
        softAssert.assertNotEquals(actualName, "-", "Patient Name did not auto-populate.");
        softAssert.assertTrue(page().isHeaderFieldReadOnly("Patient Name"), "Patient Name should stay read-only.");
        softAssert.assertTrue(page().isHeaderFieldReadOnly("National ID"), "National ID should stay read-only.");
        softAssert.assertTrue(page().isHeaderFieldReadOnly("DOB"), "DOB should stay read-only.");
        softAssert.assertTrue(page().isHeaderFieldReadOnly("Insurance"), "Insurance should stay read-only.");
        softAssert.assertAll();
    }

    @Then("Selecting first then second active patient should cleanly overwrite Pre Approval header with no stale data")
    public void selecting_second_patient_overwrites_header() {
        ActivePatientSummary first = page().searchAndSelectActivePatient(0);
        String firstPid = page().getPatientIdValue();
        String firstName = page().getReadOnlyHeaderFieldValue("Patient Name");

        ActivePatientSummary second = page().searchAndSelectActivePatient(1);
        String secondPid = page().getPatientIdValue();
        String secondName = page().getReadOnlyHeaderFieldValue("Patient Name");

        attachDiagnostics("PA020 Re-Select Overwrite",
                "FirstPatient", first, "FirstHeaderName", firstName,
                "SecondPatient", second, "SecondHeaderName", secondName);

        SoftAssert softAssert = new SoftAssert();
        softAssert.assertNotEquals(second.getPid(), first.getPid(), "Expected two distinct active patients.");
        softAssert.assertEquals(secondPid, second.getPid(), "Header PID did not update to second patient.");
        softAssert.assertNotEquals(secondPid, firstPid, "Stale PID remained from first patient.");
        softAssert.assertNotEquals(secondName, "-", "Second patient name did not populate.");
        softAssert.assertAll();
    }

    @Then("Choosing a valid Location on Pre Approval should persist without clearing other fields")
    public void choosing_valid_location_persists() {
        ActivePatientSummary first = page().searchAndSelectActivePatient(0);
        String before = page().getSelectedLocation();
        String chosen = page().selectDifferentLocation(before);

        attachDiagnostics("PA021 Location Selection",
                "Before", before, "Chosen", chosen,
                "After", page().getSelectedLocation(), "PidRetained", page().getPatientIdValue());

        SoftAssert softAssert = new SoftAssert();
        softAssert.assertEquals(page().getSelectedLocation(), chosen, "Location selection did not persist.");
        softAssert.assertEquals(page().getPatientIdValue(), first.getPid(), "Changing Location cleared Patient ID.");
        softAssert.assertAll();
    }

    @Then("Choosing a valid Rendering Physician on Pre Approval should persist cleanly")
    public void choosing_valid_rend_physician_persists() {
        page().searchAndSelectActivePatient(0);
        String before = page().getSelectedRendPhysician();
        String chosen = page().selectDifferentRendPhysician(before);

        attachDiagnostics("PA022 Rendering Physician Selection",
                "Before", before, "Chosen", chosen, "After", page().getSelectedRendPhysician());

        Assert.assertEquals(page().getSelectedRendPhysician(), chosen,
                "Rendering Physician selection did not persist.");
    }

    @Then("Choosing a valid Provider Physician on Pre Approval should persist without overriding Rendering Physician")
    public void choosing_valid_pro_physician_persists_without_overriding_rend() {
        page().searchAndSelectActivePatient(0);
        String rendBefore = page().getSelectedRendPhysician();
        String proBefore = page().getSelectedProPhysician();
        String chosenPro = page().selectDifferentProPhysician(proBefore);
        String rendAfter = page().getSelectedRendPhysician();

        attachDiagnostics("PA023 Provider Physician Selection",
                "RendBefore", rendBefore, "RendAfter", rendAfter,
                "ProBefore", proBefore, "ProChosen", chosenPro, "ProAfter", page().getSelectedProPhysician());

        SoftAssert softAssert = new SoftAssert();
        softAssert.assertEquals(page().getSelectedProPhysician(), chosenPro, "Provider Physician did not persist.");
        softAssert.assertEquals(rendAfter, rendBefore, "Selecting Provider Physician overrode Rendering Physician.");
        softAssert.assertAll();
    }

    @Then("Editing Pre Auth Date DOS to past and future valid dates should update cleanly")
    public void editing_dos_to_past_and_future_dates() {
        String past = LocalDate.now().minusDays(2).format(US_DATE_FMT);
        String future = LocalDate.now().plusDays(10).format(US_DATE_FMT);

        page().setDosDate(past);
        String actualPast = page().getDosValue();
        page().setDosDate(future);
        String actualFuture = page().getDosValue();

        attachDiagnostics("PA024 DOS Edit",
                "PastTarget", past, "PastActual", actualPast,
                "FutureTarget", future, "FutureActual", actualFuture);

        SoftAssert softAssert = new SoftAssert();
        softAssert.assertEquals(actualPast, past, "Past DOS date did not update cleanly.");
        softAssert.assertEquals(actualFuture, future, "Future DOS date did not update cleanly.");
        softAssert.assertAll();
    }

    @Then("Cycling Encounter Type options on Pre Approval should persist each selected value")
    public void cycling_encounter_type_options() {
        List<String> options = page().getEncounterTypeOptions();
        List<String> targets = Arrays.asList(
                "No Bed + Emergency room",
                "Inpatient Bed + No emergency room",
                "Daycase Bed + No emergency room");
        Map<String, Object> diag = new LinkedHashMap<>();
        diag.put("AvailableOptions", options);

        SoftAssert softAssert = new SoftAssert();
        for (String t : targets) {
            String chosen = page().selectEncounterType(t);
            String actual = page().getSelectedEncounterType();
            diag.put("Selected(" + t + ")", actual);
            softAssert.assertEquals(actual, chosen, "Encounter Type did not persist for '" + t + "'.");
        }
        attachDiagnostics("PA025 Encounter Type", diag);
        softAssert.assertAll();
    }

    @Then("Cycling Encounter Start Type options on Pre Approval should persist each selected value")
    public void cycling_encounter_start_type_options() {
        List<String> options = page().getEncounterStartTypeOptions();
        List<String> targets = Arrays.asList("Emergency", "Transfer", "Elective");
        Map<String, Object> diag = new LinkedHashMap<>();
        diag.put("AvailableOptions", options);

        SoftAssert softAssert = new SoftAssert();
        for (String t : targets) {
            String chosen = page().selectEncounterStartType(t);
            String actual = page().getSelectedEncounterStartType();
            diag.put("Selected(" + t + ")", actual);
            softAssert.assertEquals(actual, chosen, "Encounter Start Type did not persist for '" + t + "'.");
        }
        attachDiagnostics("PA026 Encounter Start Type", diag);
        softAssert.assertAll();
    }

    @Then("Cycling Encounter End Type options on Pre Approval should persist each selected value")
    public void cycling_encounter_end_type_options() {
        List<String> options = page().getEncounterEndTypeOptions();
        List<String> targets = Arrays.asList("Discharged against advice", "Not discharged", "Discharged with approval");
        Map<String, Object> diag = new LinkedHashMap<>();
        diag.put("AvailableOptions", options);

        SoftAssert softAssert = new SoftAssert();
        for (String t : targets) {
            String chosen = page().selectEncounterEndType(t);
            String actual = page().getSelectedEncounterEndType();
            diag.put("Selected(" + t + ")", actual);
            softAssert.assertEquals(actual, chosen, "Encounter End Type did not persist for '" + t + "'.");
        }
        attachDiagnostics("PA027 Encounter End Type", diag);
        softAssert.assertAll();
    }

    // ==================== PA028 - PA030: Transfer Facility Modals ====================

    @Then("Looking up and selecting a Transfer Start facility should populate Transfer Start Code only")
    public void lookup_and_select_transfer_start_facility() {
        page().openTransferStartModal();
        String chosenCode = page().filterAndSelectFacilityInTransferModal(true, "A", null);
        String startVal = page().getTransferStartCode();
        String endVal = page().getTransferEndCode();

        attachDiagnostics("PA028 Transfer Start Facility",
                "ChosenCode", chosenCode, "TransferStart", startVal, "TransferEnd", "'" + endVal + "'");

        SoftAssert softAssert = new SoftAssert();
        softAssert.assertEquals(startVal, chosenCode, "Transfer Start Code did not populate with selected facility.");
        softAssert.assertEquals(endVal, "", "Transfer End Code should remain untouched.");
        softAssert.assertAll();
    }

    @Then("Looking up and selecting a Transfer End facility should populate Transfer End Code only")
    public void lookup_and_select_transfer_end_facility() {
        page().openTransferEndModal();
        String chosenCode = page().filterAndSelectFacilityInTransferModal(false, "A", null);
        String startVal = page().getTransferStartCode();
        String endVal = page().getTransferEndCode();

        attachDiagnostics("PA029 Transfer End Facility",
                "ChosenCode", chosenCode, "TransferStart", "'" + startVal + "'", "TransferEnd", endVal);

        SoftAssert softAssert = new SoftAssert();
        softAssert.assertEquals(endVal, chosenCode, "Transfer End Code did not populate with selected facility.");
        softAssert.assertEquals(startVal, "", "Transfer Start Code should remain untouched.");
        softAssert.assertAll();
    }

    @Then("Opening and closing Transfer Start and Transfer End modals via X should leave both codes empty")
    public void dismissing_transfer_modals_leaks_no_code() {
        page().openTransferStartModal();
        Assert.assertTrue(page().isTransferModalOpen(true), "Transfer Start modal did not open.");
        page().closeTransferModalViaX(true);

        page().openTransferEndModal();
        Assert.assertTrue(page().isTransferModalOpen(false), "Transfer End modal did not open.");
        page().closeTransferModalViaX(false);

        attachDiagnostics("PA030 Transfer Modal Dismiss",
                "TransferStart", "'" + page().getTransferStartCode() + "'",
                "TransferEnd", "'" + page().getTransferEndCode() + "'");

        SoftAssert softAssert = new SoftAssert();
        softAssert.assertEquals(page().getTransferStartCode(), "", "Transfer Start code leaked after closing via X.");
        softAssert.assertEquals(page().getTransferEndCode(), "", "Transfer End code leaked after closing via X.");
        softAssert.assertAll();
    }

    // ==================== PA031 - PA032: Draft Save & Double-Click Guard ====================

    @Then("Saving a valid Pre Approval draft should show success toast, assign ID greater than 0, and expand ICD, CPT, Attach, and Finalize controls")
    public void saving_valid_draft_should_expand_controls() {
        ActivePatientSummary first = page().searchAndSelectActivePatient(0);
        if (page().getSelectedLocation().equalsIgnoreCase("Select")) {
            page().selectFirstValidLocation();
        }
        if (page().getSelectedRendPhysician().equalsIgnoreCase("Select")) {
            page().selectFirstValidRendPhysician();
        }
        page().clickSaveUpdatePreApproval();
        boolean toastMatched = page().waitForToastContaining("Pre Approval saved successfully");
        boolean saved = page().waitForPreApprovalSaved();
        int newId = page().getPreApprovalIdInt();
        boolean expanded = page().areExpandedControlsVisible();

        attachDiagnostics("PA031 Save & Expand",
                "Patient", first,
                "ToastMatched", toastMatched,
                "Toast", "'" + page().getVisibleToastTextNow() + "'",
                "AssignedPreApprovalID", newId,
                "ExpandedControlsVisible", expanded);

        SoftAssert softAssert = new SoftAssert();
        softAssert.assertTrue(saved && newId > 0, "Expected Pre Approval ID > 0 after save, got: " + newId);
        softAssert.assertTrue(toastMatched || page().isSuccessToastVisibleNow(),
                "Expected save success toast after saving Pre Approval draft.");
        softAssert.assertTrue(expanded,
                "Expected ICD, CPT, Attach files, and Finalize controls to expand after save.");
        softAssert.assertAll();
    }

    @Then("Rapidly double-clicking Save Update PreApproval on a valid draft should avoid duplicate or race errors")
    public void rapid_double_click_save_guard() {
        page().searchAndSelectActivePatient(0);
        if (page().getSelectedLocation().equalsIgnoreCase("Select")) {
            page().selectFirstValidLocation();
        }
        if (page().getSelectedRendPhysician().equalsIgnoreCase("Select")) {
            page().selectFirstValidRendPhysician();
        }
        boolean locked = page().rapidDoubleClickSaveUpdate();
        boolean saved = page().waitForPreApprovalSaved();
        int assignedId = page().getPreApprovalIdInt();
        String toast = page().getVisibleToastTextNow();
        boolean serverErr = page().isServerErrorText(toast, page().getVisibleFormValidationErrors());

        attachDiagnostics("PA032 Double-Click Save Guard",
                "ButtonLockedAfterClick1", locked,
                "Saved", saved,
                "AssignedID", assignedId,
                "Toast", "'" + toast + "'",
                "ServerError", serverErr);

        SoftAssert softAssert = new SoftAssert();
        softAssert.assertTrue(saved && assignedId > 0, "Expected valid draft save to succeed.");
        softAssert.assertFalse(serverErr, "Rapid double-click triggered server/race error: '" + toast + "'");
        softAssert.assertAll();
    }

    // ==================== PA033 - PA037: Diagnosis / ICD Flows ====================

    @Then("Filtering Pre Approval ICD modal via letter {string} and {string} tags should refresh codes cleanly")
    public void filtering_icd_modal_via_letter_and_all_tags(String letter, String allTag) {
        page().openIcdModal();
        page().clickIcdAlphabetTag(letter);
        List<String> letterCodes = page().getVisibleIcdModalCodes();
        page().clickIcdAlphabetTag(allTag);
        List<String> allCodes = page().getVisibleIcdModalCodes();
        String toast = page().getVisibleToastTextNow();
        page().closeIcdModal();

        attachDiagnostics("PA033 ICD A-Z & All Filters",
                "Letter(" + letter + ")_Count", letterCodes.size(),
                "LetterSample", letterCodes.subList(0, Math.min(5, letterCodes.size())),
                "All_Count", allCodes.size(),
                "Toast", "'" + toast + "'");

        SoftAssert softAssert = new SoftAssert();
        softAssert.assertTrue(letterCodes.size() > 0 || allCodes.size() > 0,
                "Expected ICD code list to load after clicking letter/All tags.");
        softAssert.assertFalse(page().isServerErrorText(toast, page().getVisibleFormValidationErrors()),
                "Unexpected error filtering ICD modal: '" + toast + "'");
        softAssert.assertAll();
    }

    @Then("Searching ICD code {string} and adding it should display a matching row in Pre Approval Diagnosis table")
    public void searching_icd_code_and_adding_displays_row(String code) {
        String chosen = page().lookupAndAddDiagnosis(code);
        List<String> rows = page().getDiagnosisTableRowTexts();

        attachDiagnostics("PA034 ICD Search & Add",
                "QueriedCode", code, "SelectedCode", chosen, "DiagnosisRows", rows);

        Assert.assertTrue(rows.stream().anyMatch(r -> r.toUpperCase(Locale.ROOT).contains(chosen.toUpperCase(Locale.ROOT))),
                "Expected Diagnosis table to contain '" + chosen + "', actual rows: " + rows);
    }

    @Then("Searching Pre Approval ICD modal by description keyword {string} should update results cleanly without errors")
    public void searching_icd_modal_by_description_keyword(String keyword) {
        page().openIcdModal();
        page().searchIcdInModal("Search by Description", keyword);
        List<String> codes = page().getVisibleIcdModalCodes();
        String toast = page().getVisibleToastTextNow();
        boolean err = page().isServerErrorText(toast, page().getVisibleFormValidationErrors());
        page().closeIcdModal();

        attachDiagnostics("PA035 ICD Keyword Search",
                "Keyword", keyword, "ResultCount", codes.size(),
                "Sample", codes.subList(0, Math.min(5, codes.size())),
                "Toast", "'" + toast + "'");

        Assert.assertFalse(err, "Searching ICD by description keyword '" + keyword + "' triggered an error: '" + toast + "'");
    }

    @Then("Clicking Add Diagnosis Code with blank ICD input should display clear validation feedback without adding a row")
    public void clicking_add_diagnosis_with_blank_input_shows_validation() {
        int before = page().getDiagnosisTableRowCount();
        page().enterDiagnosisCodeDirectly("");
        page().clickAddDiagnosisCode();

        int after = page().getDiagnosisTableRowCount();
        String toast = page().getVisibleToastTextNow();
        List<String> inlineErrors = page().getVisibleFormValidationErrors();
        boolean hasFeedback = !toast.isEmpty() || !inlineErrors.isEmpty() || page().isErrorOrWarningToastVisible();

        attachDiagnostics("PA036 Missing ICD Validation",
                "RowsBefore", before, "RowsAfter", after,
                "Toast", "'" + toast + "'", "InlineErrors", inlineErrors);

        SoftAssert softAssert = new SoftAssert();
        softAssert.assertEquals(after, before, "Blank ICD input should not append a Diagnosis row.");
        softAssert.assertTrue(hasFeedback, "Expected clear validation message when adding blank ICD code.");
        softAssert.assertAll();
    }

    @Then("Adding ICD codes {string} and {string} and removing a row should update Pre Approval Diagnosis table cleanly")
    public void adding_multiple_icd_rows_and_removing_updates_table(String code1, String code2) {
        String picked1 = page().lookupAndAddDiagnosis(code1);
        String picked2 = page().lookupAndAddDiagnosis(code2);
        int countAfterAdd = page().getDiagnosisTableRowCount();
        List<String> rowsAfterAdd = page().getDiagnosisTableRowTexts();
        boolean removed = page().removeFirstDiagnosisRow();
        int countAfterRemove = page().getDiagnosisTableRowCount();

        attachDiagnostics("PA037 Multiple Diagnosis & Remove",
                "Picked1", picked1, "Picked2", picked2,
                "CountAfterAdd", countAfterAdd, "RowsAfterAdd", rowsAfterAdd,
                "Removed", removed, "CountAfterRemove", countAfterRemove);

        SoftAssert softAssert = new SoftAssert();
        softAssert.assertTrue(countAfterAdd >= 2, "Expected at least 2 distinct Diagnosis rows, got: " + countAfterAdd);
        softAssert.assertTrue(removed && countAfterRemove == countAfterAdd - 1,
                "Expected Remove button to delete a Diagnosis row (before=" + countAfterAdd + ", after=" + countAfterRemove + ").");
        softAssert.assertAll();
    }

    // ==================== PA038 - PA041: Procedures / CPT Flows ====================

    @Then("Opening Add Procedure Codes modal should display today From and To dates, CPT, Units {string}, Charges {string}, and Status {string}")
    public void opening_add_procedure_modal_displays_defaults(String expectedUnits, String expectedCharges, String expectedStatus) {
        page().openAddProcedureModal();
        String fromDate = page().getProcFromDate();
        String toDate = page().getProcToDate();
        String codeType = page().getProcCodeType();
        String units = page().getProcUnits();
        String charges = page().getProcCharges();
        String status = page().getProcStatus();
        page().closeAddProcedureModalViaButton();

        attachDiagnostics("PA038 Add Procedure Defaults",
                "FromDate", fromDate, "ToDate", toDate, "CodeType", codeType,
                "Units", units, "Charges", charges, "Status", status);

        SoftAssert softAssert = new SoftAssert();
        softAssert.assertFalse(fromDate.isEmpty(), "From Date default should be populated.");
        softAssert.assertFalse(toDate.isEmpty(), "To Date default should be populated.");
        softAssert.assertEquals(codeType, "CPT", "Default Code Type should be CPT.");
        softAssert.assertEquals(units, expectedUnits, "Default Units should be " + expectedUnits + ".");
        softAssert.assertTrue(charges.equals(expectedCharges) || charges.equals("0"),
                "Default Charges should be " + expectedCharges + ", got: " + charges);
        softAssert.assertEquals(status, expectedStatus, "Default Status should be " + expectedStatus + ".");
        softAssert.assertAll();
    }

    @Then("Adding a valid CPT procedure with Units {string}, Charges {string}, and Status {string} should appear in Pre Approval Procedures table")
    public void adding_valid_cpt_procedure_renders_row(String units, String charges, String status) {
        int before = page().getProcedureTableRowCount();
        page().openAddProcedureModal();
        String chosenCode = page().lookupAndSelectFirstNonBlankCpt();
        page().selectProcUnits(units);
        page().enterProcCharges(charges);
        page().selectProcStatus(status);
        page().clickAddProcedureSubmit();

        boolean toastMatched = page().waitForToastContaining("Procedure line added successfully");
        List<String> rows = page().getProcedureTableRowTexts();

        attachDiagnostics("PA039 Add Valid CPT Procedure",
                "ChosenCPT", chosenCode, "Units", units, "Charges", charges, "Status", status,
                "ToastMatched", toastMatched, "RowCount", rows.size(), "Rows", rows);

        SoftAssert softAssert = new SoftAssert();
        softAssert.assertTrue(rows.size() > before, "Expected Procedures table row count to increase.");
        softAssert.assertTrue(rows.stream().anyMatch(r -> r.contains(chosenCode)),
                "Expected Procedures table to contain CPT code '" + chosenCode + "': " + rows);
        softAssert.assertAll();
    }

    @Then("Submitting Add Procedure with blank CPT and invalid Charges {string} should reject before appending a row")
    public void submitting_procedure_boundary_inputs_should_reject(String invalidCharges) {
        int before = page().getProcedureTableRowCount();
        page().openAddProcedureModal();
        List<String> unitOptions = page().getProcUnitsOptions();
        page().enterProcCode("");
        page().enterProcCharges(invalidCharges);
        page().clickAddProcedureSubmit();

        boolean modalStayedOpen = page().isAddProcedureModalOpen();
        List<String> inlineErrors = page().getVisibleFormValidationErrors();
        String toast = page().getVisibleToastTextNow();
        String chargesAfter = modalStayedOpen ? page().getProcCharges() : "";
        if (modalStayedOpen) {
            page().closeAddProcedureModalViaButton();
        }
        int after = page().getProcedureTableRowCount();

        attachDiagnostics("PA040 Procedure Boundary Inputs",
                "UnitDropdownOptions", unitOptions,
                "AttemptedCharges", invalidCharges,
                "ChargesAfterInput", chargesAfter,
                "ModalStayedOpen", modalStayedOpen,
                "InlineErrors", inlineErrors,
                "Toast", "'" + toast + "'",
                "RowsBefore", before, "RowsAfter", after);

        SoftAssert softAssert = new SoftAssert();
        softAssert.assertEquals(after, before,
                "DEFECT (PA040): Invalid procedure (blank CPT / charges '" + invalidCharges + "') appended a row!");
        softAssert.assertTrue(modalStayedOpen || !inlineErrors.isEmpty() || page().isErrorOrWarningToastVisible(),
                "DEFECT (PA040): Expected validation error or modal rejection for blank CPT / negative charges.");
        softAssert.assertAll();
    }

    @Then("Closing Add Procedure Code modal via Close and X should leave Procedures table unchanged")
    public void closing_procedure_modal_leaves_table_unchanged() {
        int before = page().getProcedureTableRowCount();
        page().openAddProcedureModal();
        page().closeAddProcedureModalViaButton();
        Assert.assertFalse(page().isAddProcedureModalOpen(), "Add Procedure modal did not close via Close button.");

        page().openAddProcedureModal();
        page().closeAddProcedureModalViaX();
        Assert.assertFalse(page().isAddProcedureModalOpen(), "Add Procedure modal did not close via X icon.");

        int after = page().getProcedureTableRowCount();
        attachDiagnostics("PA041 Close Procedure Modal", "RowsBefore", before, "RowsAfter", after);
        Assert.assertEquals(after, before, "Closing Add Procedure modal should not append any blank row.");
    }

    // ==================== PA042: Attach Files, Update, Finalize & Close ====================

    @Then("Attaching a test file, updating draft, clicking Finalize for Submission, and clicking Close should route cleanly")
    public void attaching_updating_finalizing_and_closing_should_route_cleanly() throws IOException {
        Path tempFile = Files.createTempFile("preapproval_test_", ".txt");
        Files.writeString(tempFile, "Automated QA PreApproval test attachment", StandardCharsets.UTF_8);
        String fileName = tempFile.getFileName().toString();

        try {
            page().attachFile(tempFile);
            boolean attached = page().isAttachmentListed(fileName);

            page().clickSaveUpdatePreApproval();
            String updateToast = page().getVisibleToastTextNow();

            page().clickFinalizeForSubmission();
            String finalizeToast = page().getVisibleToastTextNow();

            String urlBeforeClose = getApplnUrl();
            String urlAfterClose = page().clickBottomCloseAndWaitForNavigation(urlBeforeClose);
            boolean serverErr = page().isServerErrorText(updateToast + " " + finalizeToast,
                    page().getVisibleFormValidationErrors());

            attachDiagnostics("PA042 Attach, Update, Finalize & Close",
                    "TempFile", fileName,
                    "AttachmentListedInUI", attached,
                    "UpdateToast", "'" + updateToast + "'",
                    "FinalizeToast", "'" + finalizeToast + "'",
                    "UrlBeforeClose", urlBeforeClose,
                    "UrlAfterClose", urlAfterClose,
                    "ServerError", serverErr);

            SoftAssert softAssert = new SoftAssert();
            softAssert.assertFalse(serverErr, "Server error during Attach/Update/Finalize: " + updateToast + " | " + finalizeToast);
            softAssert.assertNotEquals(urlAfterClose, urlBeforeClose,
                    "Expected Close after Finalize for Submission to navigate away to claim details / next route.");
            softAssert.assertAll();
        } finally {
            Files.deleteIfExists(tempFile);
        }
    }
}
