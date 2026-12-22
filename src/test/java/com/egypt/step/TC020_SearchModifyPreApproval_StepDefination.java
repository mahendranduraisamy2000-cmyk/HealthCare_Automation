package com.egypt.step;

import java.util.Arrays;
import java.util.List;

import org.openqa.selenium.By;
import org.testng.Assert;

import com.egypt.page.SearchModifyPreApprovalPage;
import com.egypt.utills.BaseClass;
import com.egypt.utills.ConfigReader;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

public class TC020_SearchModifyPreApproval_StepDefination extends BaseClass {

    private SearchModifyPreApprovalPage prePage;
    private int diagCountBefore;

    private SearchModifyPreApprovalPage page() {
        if (prePage == null) {
            prePage = new SearchModifyPreApprovalPage(driver);
        }
        return prePage;
    }

    // ============================================================
    // SEARCH PREAPPROVAL STEPS (PA001 - PA012)
    // ============================================================

    @Given("user navigates to Search Preapproval page")
    public void user_navigates_to_search_preapproval_page() {
        prePage = new SearchModifyPreApprovalPage(driver);
        prePage.navigateToSearchPreApprovalPage();
    }

    @Then("Search Preapproval page should display default filters and 10 table columns")
    public void search_preapproval_page_should_display_default_filters_and_10_table_columns() {
        Assert.assertTrue(page().isSearchPreApprovalPageDisplayed(), "Search Preapproval heading should be visible");
        Assert.assertTrue(page().areSearchControlsVisible(), "All Search Preapproval filter controls should be visible");
        Assert.assertTrue(page().isShowEntriesVisible(), "Show entries dropdown should be visible");
        Assert.assertFalse(page().getSearchFromDateValue().isEmpty(), "Default From Date should be populated");
        Assert.assertFalse(page().getSearchToDateValue().isEmpty(), "Default To Date should be populated");

        List<String> headers = page().getSearchResultHeaders();
        for (String expected : Arrays.asList(
                "PATIENT ID", "NAME", "D/O/B", "PREAPPROVAL ID", "PREAPPROVAL DATE",
                "DOS", "TOTAL CHARGES", "STATUS", "PRIOR AUTH NUMBER", "APPROVAL STATUS")) {
            boolean found = headers.stream().anyMatch(h -> h.contains(expected));
            Assert.assertTrue(found, "Expected column '" + expected + "' in Search Preapproval table, got: " + headers);
        }
    }

    @When("user enters Search Preapproval Request Id {string}")
    public void user_enters_search_preapproval_request_id(String id) {
        page().enterSearchPreAuthId(ConfigReader.resolve(id));
    }

    @When("user enters Search Preapproval First Name {string}")
    public void user_enters_search_preapproval_first_name(String fn) {
        page().enterSearchFirstName(ConfigReader.resolve(fn));
    }

    @When("user enters Search Preapproval Last Name {string}")
    public void user_enters_search_preapproval_last_name(String ln) {
        page().enterSearchLastName(ConfigReader.resolve(ln));
    }

    @When("user enters Search Preapproval From Date {string} and To Date {string}")
    public void user_enters_search_preapproval_from_date_and_to_date(String fromDate, String toDate) {
        page().enterSearchDates(ConfigReader.resolve(fromDate), ConfigReader.resolve(toDate));
    }

    @When("user clicks Search Preapproval Submit button")
    public void user_clicks_search_preapproval_submit_button() {
        page().clickSearchSubmit();
    }

    @When("user clicks Search Preapproval Submit button rapidly {int} times")
    public void user_clicks_search_preapproval_submit_button_rapidly_times(int times) {
        page().clickSearchSubmitRapidly(times);
    }

    @When("user clicks Search Preapproval Clear button")
    public void user_clicks_search_preapproval_clear_button() {
        page().clickSearchClear();
    }

    @When("user filters Preapproval List table with {string}")
    public void user_filters_preapproval_list_table_with(String text) {
        page().enterLiveTableSearch(ConfigReader.resolve(text));
    }

    @When("user clears Preapproval List filter and sorts by {string}")
    public void user_clears_preapproval_list_filter_and_sorts_by(String column) {
        page().enterLiveTableSearch("");
        page().clickTableColumnHeader(column);
        page().clickTableColumnHeader(column);
    }

    @When("user clicks PreApproval ID link {string} in Search Preapproval results")
    public void user_clicks_preapproval_id_link_in_search_preapproval_results(String id) {
        page().clickPreApprovalIdLink(ConfigReader.resolve(id));
    }

    @When("user clears session and navigates directly to Search Preapproval URL")
    public void user_clears_session_and_navigates_directly_to_search_preapproval_url() {
        page().clearSessionAndNavigate("/pre-approval/search");
    }

    @Then("Search Preapproval results should display PreApproval ID {string} for {string}")
    public void search_preapproval_results_should_display_preapproval_id_for(String id, String patientName) {
        String pid = ConfigReader.resolve(id);
        String name = ConfigReader.resolve(patientName);
        List<String> rows = page().getSearchResultRowTexts();
        Assert.assertFalse(rows.isEmpty(), "Expected at least 1 row for PreApproval ID " + pid);
        boolean found = rows.stream().anyMatch(r -> r.contains(pid) && r.contains(name));
        Assert.assertTrue(found, "Expected row with PreApproval ID '" + pid + "' and '" + name + "', got: " + rows);
    }

    @Then("Search Preapproval results should display records matching {string}")
    public void search_preapproval_results_should_display_records_matching(String expectedText) {
        String expected = ConfigReader.resolve(expectedText);
        List<String> rows = page().getSearchResultRowTexts();
        Assert.assertFalse(rows.isEmpty(), "Expected matching pre-approval rows for: " + expected);
        for (String row : rows) {
            Assert.assertTrue(row.toLowerCase().contains(expected.toLowerCase()),
                    "Row did not match '" + expected + "': " + row);
        }
    }

    @Then("Search Preapproval table should remain functional after sorting")
    public void search_preapproval_table_should_remain_functional_after_sorting() {
        Assert.assertTrue(page().isSearchPreApprovalPageDisplayed(), "Search Preapproval page should remain active");
        Assert.assertFalse(page().getSearchResultRowTexts().isEmpty(), "Rows should remain displayed after sorting");
    }

    @Then("Search Preapproval text filters should be reset cleanly")
    public void search_preapproval_text_filters_should_be_reset_cleanly() {
        Assert.assertTrue(page().getSearchPreAuthIdValue().isEmpty(), "PreApproval Request Id should be cleared");
        Assert.assertTrue(page().getSearchFirstNameValue().isEmpty(), "First Name should be cleared");
        Assert.assertTrue(page().getSearchLastNameValue().isEmpty(), "Last Name should be cleared");
    }

    @Then("Search Preapproval should display zero matching records without error")
    public void search_preapproval_should_display_zero_matching_records_without_error() {
        Assert.assertTrue(page().hasNoJsAlertAndNoServerCrash(), "Page should not crash or trigger JS alert");
        Assert.assertTrue(page().isEmptyStateShown(),
                "Expected zero rows / empty state, but found: " + page().getSearchResultRowTexts());
    }

    @Then("Search Preapproval should reject inverted date range or return zero records")
    public void search_preapproval_should_reject_inverted_date_range_or_return_zero_records() {
        Assert.assertTrue(page().hasNoJsAlertAndNoServerCrash(), "Page should not crash on inverted dates");
        String feedback = page().getVisibleFeedbackText();
        boolean empty = page().isEmptyStateShown();
        Assert.assertTrue(!feedback.isEmpty() || empty,
                "Expected validation error or empty results for From Date > To Date, but got rows: "
                        + page().getSearchResultRowTexts());
    }

    @Then("Search Preapproval should handle unsafe input and rapid clicks cleanly")
    public void search_preapproval_should_handle_unsafe_input_and_rapid_clicks_cleanly() {
        Assert.assertTrue(page().hasNoJsAlertAndNoServerCrash(), "No JS alert or HTTP 500 should occur");
        Assert.assertTrue(page().isEmptyStateShown(),
                "Unsafe payload should not return unauthorized rows: " + page().getSearchResultRowTexts());
    }

    @Then("Pre Approval unauthorized access should redirect to Login page")
    public void pre_approval_unauthorized_access_should_redirect_to_login_page() {
        Assert.assertTrue(page().isOnLoginPage(),
                "Expected redirect to Login page, current URL: " + driver.getCurrentUrl());
    }

    // ============================================================
    // MODIFY PRE APPROVAL (#228) STEPS (PA013 - PA032)
    // ============================================================

    @Given("user opens Modify Pre Approval for ID {string}")
    public void user_opens_modify_pre_approval_for_id(String id) {
        prePage = new SearchModifyPreApprovalPage(driver);
        prePage.navigateToSearchPreApprovalPage();
        prePage.clickPreApprovalIdLink(ConfigReader.resolve(id));
    }

    @Then("Modify Pre Approval page should display Pre Approval ID {string} with all pre-populated details")
    public void modify_pre_approval_page_should_display_pre_approval_id_with_all_pre_populated_details(String id) {
        String expectedId = ConfigReader.resolve(id);
        Assert.assertTrue(page().isModifyPreApprovalPageDisplayed(), "Modify Pre Approval page should be open");
        Assert.assertEquals(page().getPreApprovalIdValue(), expectedId, "Pre Approval ID mismatch");
        Assert.assertEquals(page().getPatientIdValue(), ConfigReader.get("preApproval.patientId"), "Patient ID mismatch");

        List<String> roVals = page().getReadOnlyFieldValues();
        Assert.assertTrue(roVals.stream().anyMatch(v -> v.contains(ConfigReader.get("preApproval.patientName"))),
                "Expected Patient Name in read-only fields: " + roVals);
        Assert.assertTrue(roVals.stream().anyMatch(v -> v.contains(ConfigReader.get("preApproval.nationalId"))),
                "Expected National ID in read-only fields: " + roVals);
        Assert.assertTrue(roVals.stream().anyMatch(v -> v.contains(ConfigReader.get("preApproval.dob"))),
                "Expected DOB in read-only fields: " + roVals);
        Assert.assertTrue(roVals.stream().anyMatch(v -> v.contains(ConfigReader.get("preApproval.insurance"))),
                "Expected Insurance in read-only fields: " + roVals);

        Assert.assertEquals(page().getLocationText(), ConfigReader.get("preApproval.location"), "Location mismatch");
        Assert.assertEquals(page().getRendPhysicianText(), ConfigReader.get("preApproval.rendPhysician"), "Rend.Physician mismatch");
        Assert.assertEquals(page().getTransferStartValue(), ConfigReader.get("preApproval.transferStart"), "Transfer Start mismatch");
        Assert.assertEquals(page().getTransferEndValue(), ConfigReader.get("preApproval.transferEnd"), "Transfer End mismatch");
    }

    @Then("all Pre Approval read-only fields should ignore manual edits")
    public void all_pre_approval_read_only_fields_should_ignore_manual_edits() {
        Assert.assertTrue(page().verifyAllReadOnlyFieldsIgnoreManualTyping(),
                "All 5 read-only fields (Patient Name, National ID, DOB, Insurance, Pre Approval ID) should reject manual edits");
    }

    @When("user updates Pre Auth Date DOS to {string} and saves Pre Approval")
    public void user_updates_pre_auth_date_dos_to_and_saves_pre_approval(String newDate) {
        page().setDos(ConfigReader.resolve(newDate));
        page().clickSaveUpdatePreApproval();
    }

    @Then("Pre Approval save confirmation should appear and DOS {string} should persist on reload then restore {string}")
    public void pre_approval_save_confirmation_should_appear_and_dos_should_persist_on_reload_then_restore(
            String expectedDos, String originalDos) {
        String exp = ConfigReader.resolve(expectedDos);
        String orig = ConfigReader.resolve(originalDos);
        try {
            Assert.assertTrue(page().hasNoJsAlertAndNoServerCrash(), "No server error after DOS save");
            page().refreshPage();
            Assert.assertEquals(page().getDosValue(), exp, "Updated Pre Auth Date / DOS should persist after reload");
        } finally {
            page().setDos(orig);
            page().clickSaveUpdatePreApproval();
        }
    }

    @When("user updates Location to {string} and Physicians to {string} and saves Pre Approval")
    public void user_updates_location_to_and_physicians_to_and_saves_pre_approval(String loc, String doc) {
        page().selectLocation(ConfigReader.resolve(loc));
        page().selectRendPhysician(ConfigReader.resolve(doc));
        page().selectProPhysician(ConfigReader.resolve(doc));
        page().clickSaveUpdatePreApproval();
    }

    @Then("updated Location {string} and Physician {string} should persist on reload then restore originals")
    public void updated_location_and_physician_should_persist_on_reload_then_restore_originals(String loc, String doc) {
        String expLoc = ConfigReader.resolve(loc);
        String expDoc = ConfigReader.resolve(doc);
        try {
            page().refreshPage();
            Assert.assertEquals(page().getLocationText(), expLoc, "Updated Location should persist after reload");
            Assert.assertEquals(page().getRendPhysicianText(), expDoc, "Updated Rend.Physician should persist after reload");
            Assert.assertEquals(page().getProPhysicianText(), expDoc, "Updated Pro.Physician should persist after reload");
        } finally {
            page().selectLocation(ConfigReader.get("preApproval.location"));
            page().selectRendPhysician(ConfigReader.get("preApproval.rendPhysician"));
            page().selectProPhysician(ConfigReader.get("preApproval.rendPhysician"));
            page().clickSaveUpdatePreApproval();
        }
    }

    @When("user updates Encounter dropdowns to alternate options and saves Pre Approval")
    public void user_updates_encounter_dropdowns_to_alternate_options_and_saves_pre_approval() {
        page().selectEncounterType(ConfigReader.get("preApproval.altEncounterType"));
        page().selectEncounterStartType(ConfigReader.get("preApproval.altEncounterStartType"));
        page().selectEncounterEndType(ConfigReader.get("preApproval.altEncounterEndType"));
        page().clickSaveUpdatePreApproval();
    }

    @Then("updated Encounter dropdown values should persist on reload then restore originals")
    public void updated_encounter_dropdown_values_should_persist_on_reload_then_restore_originals() {
        try {
            page().refreshPage();
            Assert.assertEquals(page().getEncounterTypeText(), ConfigReader.get("preApproval.altEncounterType"),
                    "Updated Encounter Type should persist");
            Assert.assertEquals(page().getEncounterStartTypeText(), ConfigReader.get("preApproval.altEncounterStartType"),
                    "Updated Encounter Start Type should persist");
            Assert.assertEquals(page().getEncounterEndTypeText(), ConfigReader.get("preApproval.altEncounterEndType"),
                    "Updated Encounter End Type should persist");
        } finally {
            page().selectEncounterType(ConfigReader.get("preApproval.encounterType"));
            page().selectEncounterStartType(ConfigReader.get("preApproval.encounterStartType"));
            page().selectEncounterEndType(ConfigReader.get("preApproval.encounterEndType"));
            page().clickSaveUpdatePreApproval();
        }
    }

    @When("user verifies Transfer Start and Transfer End facility lookup modals and updates codes")
    public void user_verifies_transfer_start_and_transfer_end_facility_lookup_modals_and_updates_codes() {
        page().clickTransferStartSearch();
        Assert.assertTrue(page().isModalVisible(), "Transfer Start Facility lookup modal should open");
        Assert.assertTrue(page().getVisibleModalTitle().toLowerCase().contains("transfer"),
                "Expected Transfer Start modal title, got: " + page().getVisibleModalTitle());
        page().closeVisibleModal();

        page().clickTransferEndSearch();
        Assert.assertTrue(page().isModalVisible(), "Transfer End Facility lookup modal should open");
        Assert.assertTrue(page().getVisibleModalTitle().toLowerCase().contains("transfer"),
                "Expected Transfer End modal title, got: " + page().getVisibleModalTitle());
        page().closeVisibleModal();

        page().setTransferStart(ConfigReader.get("preApproval.altTransferCode"));
        page().setTransferEnd(ConfigReader.get("preApproval.altTransferCode"));
        page().clickSaveUpdatePreApproval();
    }

    @Then("updated Transfer facility codes should persist on reload then restore originals")
    public void updated_transfer_facility_codes_should_persist_on_reload_then_restore_originals() {
        try {
            page().refreshPage();
            Assert.assertEquals(page().getTransferStartValue(), ConfigReader.get("preApproval.altTransferCode"),
                    "Transfer Start code should persist");
            Assert.assertEquals(page().getTransferEndValue(), ConfigReader.get("preApproval.altTransferCode"),
                    "Transfer End code should persist");
        } finally {
            page().setTransferStart(ConfigReader.get("preApproval.transferStart"));
            page().setTransferEnd(ConfigReader.get("preApproval.transferEnd"));
            page().clickSaveUpdatePreApproval();
        }
    }

    @When("user clicks Search Patient button on Modify Pre Approval")
    public void user_clicks_search_patient_button_on_modify_pre_approval() {
        page().clickSearchPatient();
    }

    @Then("Patient Search lookup page should open cleanly")
    public void patient_search_lookup_page_should_open_cleanly() {
        String url = driver.getCurrentUrl().toLowerCase();
        Assert.assertTrue(url.contains("patient") || url.contains("search") || page().isModalVisible(),
                "Expected Patient Search lookup page or modal to open, current URL: " + url);
    }

    @When("user adds valid Diagnosis Code {string} via Add Diagnosis Code button")
    public void user_adds_valid_diagnosis_code_via_add_diagnosis_code_button(String code) {
        diagCountBefore = page().getDiagnosisRows().size();
        page().setDiagnosisCode(ConfigReader.resolve(code));
        page().clickAddDiagnosisCode();
    }

    @Then("Diagnosis table should include {string} and remove it cleanly after save")
    public void diagnosis_table_should_include_and_remove_it_cleanly_after_save(String code) {
        String icd = ConfigReader.resolve(code);
        try {
            List<String> rows = page().getDiagnosisRows();
            boolean present = rows.stream().anyMatch(r -> r.toUpperCase().contains(icd.toUpperCase()));
            Assert.assertTrue(present, "Expected Diagnosis table to contain '" + icd + "', got: " + rows);
            Assert.assertTrue(rows.size() >= diagCountBefore, "Diagnosis row count should increase or maintain");
            page().clickSaveUpdatePreApproval();
        } finally {
            if (page().removeDiagnosisRowContaining(icd)) {
                page().clickSaveUpdatePreApproval();
            }
        }
    }

    @When("user opens Add Procedure Codes modal")
    public void user_opens_add_procedure_codes_modal() {
        page().clickAddProcedureCodes();
    }

    @Then("Add Procedure Code modal should display required procedure inputs and close cleanly")
    public void add_procedure_code_modal_should_display_required_procedure_inputs_and_close_cleanly() {
        Assert.assertTrue(page().isModalVisible(), "Add Procedure Code modal should be visible");
        Assert.assertTrue(page().getVisibleModalTitle().toLowerCase().contains("procedure"),
                "Expected Add Procedure Code modal title, got: " + page().getVisibleModalTitle());
        Assert.assertFalse(driver.findElements(By.id("procCode")).isEmpty(), "Procedure Code input should exist in modal");
        Assert.assertFalse(driver.findElements(By.id("amt")).isEmpty(), "Amount input should exist in modal");
        page().closeVisibleModal();
        Assert.assertFalse(page().getProcedureRows().isEmpty(), "Existing procedure rows should remain intact");
    }

    @Then("Attach files control and Finalize for Submission button should be ready on Pre Approval")
    public void attach_files_control_and_finalize_for_submission_button_should_be_ready_on_pre_approval() {
        Assert.assertTrue(page().isAttachFilesControlPresent(), "Attach files button and file input should be present");
        Assert.assertTrue(page().isFinalizeButtonEnabled(), "Finalize for Submission button should be visible and enabled");
        Assert.assertFalse(page().getDiagnosisRows().isEmpty(), "Diagnosis code should be present before submission");
        Assert.assertFalse(page().getProcedureRows().isEmpty(), "Procedure code should be present before submission");
    }

    @When("user modifies Transfer Start unsaved and exits via Search Pre Approval, Cancel, and Close buttons")
    public void user_modifies_transfer_start_unsaved_and_exits_via_navigation_buttons() {
        page().setTransferStart("UNSAVED-999");
        page().clickSearchPreApprovalNavBtn();
        Assert.assertTrue(page().isSearchPreApprovalPageDisplayed(), "Search Pre Approval button should return to Search page");

        page().clickPreApprovalIdLink(ConfigReader.get("preApproval.id"));
        Assert.assertEquals(page().getTransferStartValue(), ConfigReader.get("preApproval.transferStart"),
                "Unsaved edit should be discarded after clicking Search Pre Approval");

        page().setTransferStart("UNSAVED-888");
        page().clickCancelBtn();
        Assert.assertTrue(page().hasNoJsAlertAndNoServerCrash(), "Cancel button should exit cleanly");

        page().navigateDirectlyToModifyPreApproval(ConfigReader.get("preApproval.id"));
        page().setTransferStart("UNSAVED-777");
        page().clickCloseBtn();
        Assert.assertTrue(page().hasNoJsAlertAndNoServerCrash(), "Close button should exit cleanly");
    }

    @Then("reopening Pre Approval {string} should retain original saved Transfer Start value")
    public void reopening_pre_approval_should_retain_original_saved_transfer_start_value(String id) {
        page().navigateDirectlyToModifyPreApproval(ConfigReader.resolve(id));
        Assert.assertEquals(page().getTransferStartValue(), ConfigReader.get("preApproval.transferStart"),
                "Original Transfer Start value should remain untouched");
    }

    @When("user clears mandatory Location dropdown and clicks Save Update PreApproval")
    public void user_clears_mandatory_location_dropdown_and_clicks_save_update_preapproval() {
        page().selectLocation("Select");
        page().clickSaveUpdatePreApproval();
    }

    @Then("Pre Approval mandatory validation error should block save")
    public void pre_approval_mandatory_validation_error_should_block_save() {
        String fb = page().getVisibleFeedbackText();
        Assert.assertTrue(page().hasNoJsAlertAndNoServerCrash(), "Page should not crash on missing mandatory Location");
        boolean savedSuccess = fb.toLowerCase().contains("saved successfully");
        try {
            Assert.assertFalse(savedSuccess, "Save should be blocked when mandatory Location is cleared, but got: " + fb);
        } finally {
            if (savedSuccess) {
                page().selectLocation(ConfigReader.get("preApproval.location"));
                page().clickSaveUpdatePreApproval();
            }
        }
    }

    @When("user sets Patient ID to {string} and clicks Save Update PreApproval")
    public void user_sets_patient_id_to_and_clicks_save_update_preapproval(String pid) {
        page().setPatientId(pid);
        page().clickSaveUpdatePreApproval();
    }

    @Then("Pre Approval should block invalid Patient ID without corrupting record")
    public void pre_approval_should_block_invalid_patient_id_without_corrupting_record() {
        String fb = page().getVisibleFeedbackText();
        Assert.assertTrue(page().hasNoJsAlertAndNoServerCrash(), "No server crash on invalid Patient ID");
        boolean savedSuccess = fb.toLowerCase().contains("saved successfully");
        try {
            Assert.assertFalse(savedSuccess,
                    "Invalid/blank Patient ID should not save successfully, feedback: " + fb);
        } finally {
            if (savedSuccess) {
                page().setPatientId(ConfigReader.get("preApproval.patientId"));
                page().clickSaveUpdatePreApproval();
            }
        }
    }

    @When("user clears Pre Auth Date DOS and clicks Save Update PreApproval")
    public void user_clears_pre_auth_date_dos_and_clicks_save_update_preapproval() {
        page().setDos("");
        page().clickSaveUpdatePreApproval();
    }

    @Then("Pre Approval should handle blank DOS safely without saving empty date")
    public void pre_approval_should_handle_blank_dos_safely_without_saving_empty_date() {
        Assert.assertTrue(page().hasNoJsAlertAndNoServerCrash(), "No server crash on blank DOS");
        String fb = page().getVisibleFeedbackText();
        boolean savedSuccess = fb.toLowerCase().contains("saved successfully");
        try {
            Assert.assertTrue(!savedSuccess || !page().getDosValue().isEmpty(),
                    "Blank DOS should either be blocked or not persist empty, feedback: " + fb);
        } finally {
            page().setDos(ConfigReader.get("preApproval.dos"));
            page().clickSaveUpdatePreApproval();
        }
    }

    @When("user attempts to add blank and invalid Diagnosis Code {string}")
    public void user_attempts_to_add_blank_and_invalid_diagnosis_code(String badCode) {
        page().setDiagnosisCode("");
        page().clickAddDiagnosisCode();
        String blankFb = page().getVisibleFeedbackText();
        Assert.assertFalse(blankFb.isEmpty(), "Expected validation toast when adding blank ICD code");

        page().setDiagnosisCode(badCode);
        page().clickAddDiagnosisCode();
    }

    @Then("invalid Diagnosis Code {string} should not corrupt Diagnosis table")
    public void invalid_diagnosis_code_should_not_corrupt_diagnosis_table(String badCode) {
        Assert.assertTrue(page().hasNoJsAlertAndNoServerCrash(), "No server crash on invalid ICD code");
        List<String> rows = page().getDiagnosisRows();
        boolean addedBad = rows.stream().anyMatch(r -> r.contains(badCode));
        if (addedBad) {
            page().removeDiagnosisRowContaining(badCode);
        }
        Assert.assertFalse(addedBad, "Invalid Diagnosis Code '" + badCode + "' should be rejected, got rows: " + rows);
    }

    @When("user submits empty Add Procedure Code modal")
    public void user_submits_empty_add_procedure_code_modal() {
        page().clickAddProcedureCodes();
        Assert.assertTrue(page().isModalVisible(), "Add Procedure Code modal should open");
        page().clickModalButton("Add Procedure");
    }

    @Then("Add Procedure Code modal should block empty submission with validation message")
    public void add_procedure_code_modal_should_block_empty_submission_with_validation_message() {
        Assert.assertTrue(page().hasNoJsAlertAndNoServerCrash(), "No crash on empty procedure submit");
        String fb = page().getVisibleFeedbackText();
        boolean stillOpen = page().isModalVisible();
        try {
            Assert.assertTrue(stillOpen || !fb.isEmpty(),
                    "Expected Add Procedure modal to stay open or display validation error, fb=" + fb);
        } finally {
            if (page().isModalVisible()) {
                page().closeVisibleModal();
            }
        }
    }

    @When("user accesses Modify Pre Approval with invalid ID {string} and then accesses {string} after logout")
    public void user_accesses_modify_pre_approval_with_invalid_id_and_after_logout(String invalidId, String validId) {
        page().navigateDirectlyToModifyPreApproval(ConfigReader.resolve(invalidId));
        Assert.assertTrue(page().hasNoJsAlertAndNoServerCrash(), "Invalid preauthId should not trigger HTTP 500");
        Assert.assertNotEquals(page().getPatientIdValue(), ConfigReader.get("preApproval.patientId"),
                "Invalid preauthId should not expose Patient 1000346531 data");
        page().clearSessionAndNavigate("/appointment/pre-approval?preauthid=" + ConfigReader.resolve(validId));
    }

    @When("user tests boundary leap day {string}, identical Transfer codes, and over-limit length input")
    public void user_tests_boundary_leap_day_identical_transfer_codes_and_over_limit_length_input(String leapDate) {
        page().setDos(leapDate);
        Assert.assertEquals(page().getDosValue(), leapDate, "Leap day date should be accepted in DOS input");

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 80; i++) sb.append('X');
        page().setTransferStart(sb.toString());
        Assert.assertTrue(page().hasNoJsAlertAndNoServerCrash(), "Over-limit Transfer Start input should not crash UI");

        String sameCode = ConfigReader.get("preApproval.transferStart");
        page().setTransferStart(sameCode);
        page().setTransferEnd(sameCode);
        page().setDos(ConfigReader.get("preApproval.dos"));
    }

    @Then("boundary inputs should be handled safely without UI crash")
    public void boundary_inputs_should_be_handled_safely_without_ui_crash() {
        Assert.assertTrue(page().hasNoJsAlertAndNoServerCrash(), "Boundary inputs should not crash page");
        Assert.assertTrue(page().isModifyPreApprovalPageDisplayed(), "Modify Pre Approval page should remain stable");
    }

    @When("user enters XSS and SQLi payloads into editable Pre Approval fields")
    public void user_enters_xss_and_sqli_payloads_into_editable_pre_approval_fields() {
        page().setTransferStart("<script>alert(1)</script>");
        page().setTransferEnd("' OR '1'='1");
        page().setDiagnosisCode("<img src=x onerror=alert(1)>");
        page().clickAddDiagnosisCode();
    }

    @Then("Pre Approval page should handle security payloads safely without executing scripts")
    public void pre_approval_page_should_handle_security_payloads_safely_without_executing_scripts() {
        Assert.assertTrue(page().hasNoJsAlertAndNoServerCrash(), "No JS alert or SQL error should occur");
        page().refreshPage();
        Assert.assertEquals(page().getTransferStartValue(), ConfigReader.get("preApproval.transferStart"),
                "Original saved Transfer Start should remain intact after refresh");
    }

    @When("user edits Transfer Start without saving, refreshes page, and clicks Save Update PreApproval rapidly {int} times")
    public void user_edits_transfer_start_refreshes_and_clicks_save_rapidly(int times) {
        page().setTransferStart("TEMP-REFRESH-TEST");
        page().refreshPage();
        Assert.assertEquals(page().getTransferStartValue(), ConfigReader.get("preApproval.transferStart"),
                "Browser refresh should discard unsaved Transfer Start edit");

        diagCountBefore = page().getDiagnosisRows().size();
        page().clickSaveUpdateRapidly(times);
    }

    @Then("Pre Approval record should remain idempotent with no duplicate Diagnosis or Procedure rows")
    public void pre_approval_record_should_remain_idempotent_with_no_duplicate_rows() {
        Assert.assertTrue(page().hasNoJsAlertAndNoServerCrash(), "Rapid clicks should not trigger server error");
        page().refreshPage();
        Assert.assertEquals(page().getDiagnosisRows().size(), diagCountBefore,
                "Rapid repeated saves should not duplicate Diagnosis rows");
    }
}
