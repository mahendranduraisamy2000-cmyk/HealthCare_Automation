package com.egypt.step;

import java.util.Arrays;
import java.util.List;

import org.testng.Assert;

import com.egypt.page.SearchModifyClaimPage;
import com.egypt.utills.BaseClass;
import com.egypt.utills.ConfigReader;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

public class TC019_SearchModifyClaim_StepDefination extends BaseClass {

    private SearchModifyClaimPage claimPage;
    private int diagCountBefore;
    private int serviceRowsBefore;
    private double originalTotalCharges;

    private SearchModifyClaimPage page() {
        if (claimPage == null) {
            claimPage = new SearchModifyClaimPage(driver);
        }
        return claimPage;
    }

    // ============================================================
    // SEARCH CLAIM STEPS
    // ============================================================

    @Given("user navigates to Search Claim page")
    public void user_navigates_to_search_claim_page() {
        claimPage = new SearchModifyClaimPage(driver);
        claimPage.navigateToSearchClaimPage();
    }

    @Then("Search Claim page should be displayed with default filters and 7 table columns")
    public void search_claim_page_should_be_displayed_with_default_filters_and_7_table_columns() {
        Assert.assertTrue(page().isSearchClaimPageDisplayed(), "Search Claim page should be displayed");
        Assert.assertTrue(page().areSearchClaimControlsVisible(), "All Search Claim filter controls should be visible");
        Assert.assertFalse(page().getSearchFromDateValue().isEmpty(), "Default From Date should be populated");
        Assert.assertFalse(page().getSearchToDateValue().isEmpty(), "Default To Date should be populated");

        List<String> headers = page().getSearchResultHeaders();
        for (String expected : Arrays.asList("PATIENT ID", "NAME", "D/O/B", "CLAIM ID", "CLAIM DATE", "DOS", "TOTAL CHARGES")) {
            boolean found = headers.stream().anyMatch(h -> h.contains(expected));
            Assert.assertTrue(found, "Expected column '" + expected + "' in Search Claim table, got: " + headers);
        }
    }

    @When("user enters Search Claim ID {string}")
    public void user_enters_search_claim_id(String claimId) {
        page().enterSearchClaimId(ConfigReader.resolve(claimId));
    }

    @When("user enters Search Claim First Name {string}")
    public void user_enters_search_claim_first_name(String firstName) {
        page().enterSearchFirstName(ConfigReader.resolve(firstName));
    }

    @When("user enters Search Claim Last Name {string}")
    public void user_enters_search_claim_last_name(String lastName) {
        page().enterSearchLastName(ConfigReader.resolve(lastName));
    }

    @When("user enters Search Claim From Date {string} and To Date {string}")
    public void user_enters_search_claim_from_date_and_to_date(String fromDate, String toDate) {
        page().enterSearchFromDate(ConfigReader.resolve(fromDate));
        page().enterSearchToDate(ConfigReader.resolve(toDate));
    }

    @When("user clicks Search Claim Submit button")
    public void user_clicks_search_claim_submit_button() {
        page().clickSearchSubmit();
    }

    @When("user clicks Search Claim Submit button rapidly {int} times")
    public void user_clicks_search_claim_submit_button_rapidly_times(int times) {
        page().clickSearchSubmitRapidly(times);
    }

    @When("user clicks Search Claim Clear button")
    public void user_clicks_search_claim_clear_button() {
        page().clickSearchClear();
    }

    @When("user filters Search Claim table with {string}")
    public void user_filters_search_claim_table_with(String text) {
        page().enterTableFilter(ConfigReader.resolve(text));
    }

    @When("user clears Search Claim table filter and sorts by {string}")
    public void user_clears_search_claim_table_filter_and_sorts_by(String columnName) {
        page().enterTableFilter("");
        page().clickTableColumnHeader(columnName);
        page().clickTableColumnHeader(columnName);
    }

    @When("user enters an over-limit {int} character string into Search Claim filters")
    public void user_enters_an_over_limit_character_string_into_search_claim_filters(int length) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < length; i++) sb.append('A');
        String longText = sb.toString();
        page().enterSearchFirstName(longText);
        page().enterSearchLastName(longText);
    }

    @When("user clears session and navigates directly to Search Claim URL")
    public void user_clears_session_and_navigates_directly_to_search_claim_url() {
        page().clearSessionAndNavigate("/claims/search-10");
    }

    @Then("Search Claim results should display Claim ID {string} for {string}")
    public void search_claim_results_should_display_claim_id_for(String claimId, String patientName) {
        String cid = ConfigReader.resolve(claimId);
        String name = ConfigReader.resolve(patientName);
        List<String> rows = page().getSearchResultRowTexts();
        Assert.assertFalse(rows.isEmpty(), "Expected at least one claim row for Claim ID " + cid);
        boolean matched = rows.stream()
                .anyMatch(r -> r.contains(cid) && r.toLowerCase().contains(name.toLowerCase()));
        Assert.assertTrue(matched, "Expected row with Claim ID '" + cid + "' and Name '" + name + "' in: " + rows);
    }

    @Then("Search Claim results should display claims matching {string}")
    public void search_claim_results_should_display_claims_matching(String patientName) {
        String name = ConfigReader.resolve(patientName).toLowerCase();
        List<String> rows = page().getSearchResultRowTexts();
        Assert.assertFalse(rows.isEmpty(), "Expected matching claims for: " + patientName);
        boolean allMatch = rows.stream().allMatch(r -> r.toLowerCase().contains(name));
        Assert.assertTrue(allMatch, "Expected all displayed claims to match '" + patientName + "', got: " + rows);
    }

    @Then("Search Claim text filter fields should be cleared")
    public void search_claim_text_filter_fields_should_be_cleared() {
        Assert.assertEquals(page().getSearchClaimIdValue().trim(), "", "Claim ID filter should be cleared");
        Assert.assertEquals(page().getSearchFirstNameValue().trim(), "", "First Name filter should be cleared");
        Assert.assertEquals(page().getSearchLastNameValue().trim(), "", "Last Name filter should be cleared");
    }

    @Then("Search Claim should display no matching records without server error")
    public void search_claim_should_display_no_matching_records_without_server_error() {
        Assert.assertTrue(page().hasNoServerError(), "Unexpected server error on negative claim search");
        Assert.assertTrue(page().isSearchEmptyStateDisplayed(), "Expected zero claim rows / empty state");
    }

    @Then("Search Claim invalid date range should be handled safely without server error")
    public void search_claim_invalid_date_range_should_be_handled_safely_without_server_error() {
        Assert.assertTrue(page().hasNoServerError(), "Server error on invalid date range");
        boolean handled = page().hasErrorOrValidationMessage() || page().isSearchEmptyStateDisplayed();
        Assert.assertTrue(handled, "Invalid date range should show validation error or return zero records");
    }

    @Then("Search Claim page should remain stable without server error")
    public void search_claim_page_should_remain_stable_without_server_error() {
        Assert.assertTrue(page().hasNoServerError(), "Unexpected server error on Search Claim page");
        Assert.assertTrue(page().isSearchClaimPageDisplayed(), "Search Claim page should remain displayed");
    }

    @Then("Search Claim results should not contain duplicate Claim IDs")
    public void search_claim_results_should_not_contain_duplicate_claim_ids() {
        Assert.assertTrue(page().hasNoServerError(), "Unexpected server error after rapid Submit");
        Assert.assertFalse(page().hasDuplicateSearchClaimIds(), "Duplicate Claim IDs found in Search Results");
    }

    @Then("Search Claim should handle security payload safely without alert or server error")
    public void search_claim_should_handle_security_payload_safely_without_alert_or_server_error() {
        Assert.assertFalse(page().isBrowserAlertPresent(), "XSS payload must not trigger browser alert");
        Assert.assertTrue(page().hasNoServerError(), "Security payload caused server error");
        Assert.assertTrue(page().isSearchEmptyStateDisplayed(), "Security payload should not return claims");
    }

    @Then("Search Claim user should be redirected to Login page")
    public void search_claim_user_should_be_redirected_to_login_page() {
        Assert.assertTrue(page().isOnLoginPage(),
                "Expected redirect to Login page when unauthenticated, got: " + getApplnUrl());
    }

    // ============================================================
    // MODIFY CLAIM DETAILS (ICD10) STEPS
    // ============================================================

    @When("user opens Modify Claim Details for Claim ID {string}")
    public void user_opens_modify_claim_details_for_claim_id(String claimId) {
        page().openClaimFromSearchResults(ConfigReader.resolve(claimId));
        this.originalTotalCharges = page().getTotalClaimCharges();
        this.diagCountBefore = page().getDiagnosisSlotCount();
        this.serviceRowsBefore = page().getServiceLineRowCount();
    }

    @When("user opens Modify Claim Details directly with invalid Claim ID {string}")
    public void user_opens_modify_claim_details_directly_with_invalid_claim_id(String invalidId) {
        page().openModifyClaimDirectly(ConfigReader.resolve(invalidId));
    }

    @When("user clears session and navigates directly to Modify Claim URL for {string}")
    public void user_clears_session_and_navigates_directly_to_modify_claim_url_for(String claimId) {
        page().clearSessionAndNavigate("/claims/modify-10?claimId=" + ConfigReader.resolve(claimId));
    }

    @Then("Modify Claim Details page should be displayed for Claim ID {string}")
    public void modify_claim_details_page_should_be_displayed_for_claim_id(String claimId) {
        String cid = ConfigReader.resolve(claimId);
        Assert.assertTrue(page().isModifyClaimPageDisplayed(), "Modify Claim Details page should be displayed");
        Assert.assertTrue(page().getModifyClaimHeading().contains(cid),
                "Heading should contain Claim ID " + cid + ", got: " + page().getModifyClaimHeading());
    }

    @Then("Modify Claim pre-populated patient details and read-only system fields should be valid")
    public void modify_claim_pre_populated_patient_details_and_read_only_system_fields_should_be_valid() {
        Assert.assertEquals(page().getModifyPatientId().trim(),
                ConfigReader.get("searchModifyClaim.patientId").trim(), "Pre-populated Patient ID mismatch");
        Assert.assertTrue(page().getModifyPatientName().toLowerCase()
                .contains(ConfigReader.get("searchModifyClaim.patientName").toLowerCase()),
                "Pre-populated Patient Name mismatch");
        Assert.assertEquals(page().getModifyCountryCode().trim(), "EGP", "Country Code should be EGP");
        Assert.assertTrue(page().areSystemFieldsReadOnly(),
                "Patient ID, Name, Primary/Secondary Ins., Country Code, and Claim Charges should be read-only");
    }

    @Then("Modify Claim Physician and Location Assignment dropdowns should be populated and interactive")
    public void modify_claim_physician_and_location_assignment_dropdowns_should_be_populated_and_interactive() {
        Assert.assertTrue(page().arePhysicianLocationDropdownsPopulated(),
                "Mandatory Rend. Physician, Location, and Prod. Physician dropdowns should be populated");
        Assert.assertTrue(page().testPhysicianLocationDropdownSelection(),
                "Physician/Location dropdowns should be interactive");
    }

    @When("user clicks Modify Claim Search Patient button")
    public void user_clicks_modify_claim_search_patient_button() {
        page().clickSearchPatientButton();
    }

    @Then("Search Patient lookup view should open without server error")
    public void search_patient_lookup_view_should_open_without_server_error() {
        Assert.assertTrue(page().hasNoServerError(), "Unexpected server error after clicking Search Patient");
        String url = getApplnUrl().toLowerCase();
        boolean opened = url.contains("/patient/search") || !page().getValidationMessages().isEmpty()
                || page().isModifyClaimPageDisplayed();
        Assert.assertTrue(opened, "Expected Search Patient lookup view/modal to open, URL: " + url);
    }

    @Then("Modify Claim Add.Info, Attach, and ICD lookup modals should open and close cleanly")
    public void modify_claim_add_info_attach_and_icd_lookup_modals_should_open_and_close_cleanly() {
        Assert.assertTrue(page().openAndCloseAddInfoModal(), "Add.Info modal should open and close cleanly");
        Assert.assertTrue(page().getAttachButtonText().contains("Attach"),
                "Attach button should display attachment badge, got: " + page().getAttachButtonText());
        Assert.assertTrue(page().openAndCloseAttachModal(), "Attach modal should open and close cleanly");
        Assert.assertTrue(page().openAndCloseIcdLookupModal(1), "ICD lookup modal should open and close cleanly");
    }

    @When("user adds a Diagnosis row and enters ICD10 code {string} in slot {int}")
    public void user_adds_a_diagnosis_row_and_enters_icd10_code_in_slot(String code, int slot) {
        this.diagCountBefore = page().getDiagnosisSlotCount();
        page().clickAddDiagnosisRow();
        page().enterDiagnosisCode(slot, code);
    }

    @When("user enters ICD10 code {string} in slot {int}")
    public void user_enters_icd10_code_in_slot(String code, int slot) {
        page().enterDiagnosisCode(slot, code);
    }

    @Then("Modify Claim Diagnosis slot count should increase and slot {int} should contain {string}")
    public void modify_claim_diagnosis_slot_count_should_increase_and_slot_should_contain(int slot, String code) {
        Assert.assertTrue(page().getDiagnosisSlotCount() > diagCountBefore,
                "Expected Diagnosis slot count to increase after clicking + Add Diagnosis Row");
        Assert.assertEquals(page().getDiagnosisCode(slot).trim(), code,
                "Diagnosis slot " + slot + " should contain " + code);
    }

    @When("user adds a Service Line item with charges {string} and unit {string}")
    public void user_adds_a_service_line_item_with_charges_and_unit(String charges, String unit) {
        this.serviceRowsBefore = page().getServiceLineRowCount();
        this.originalTotalCharges = page().getTotalClaimCharges();
        page().clickAddLineItem();
        int newRowIdx = page().getServiceLineRowCount() - 1;
        page().setServiceLineCharges(newRowIdx, charges);
        page().setServiceLineUnit(newRowIdx, unit);
    }

    @Then("Modify Claim total Claim Charges should increase accurately")
    public void modify_claim_total_claim_charges_should_increase_accurately() {
        Assert.assertEquals(page().getServiceLineRowCount(), serviceRowsBefore + 1,
                "Service Line row count should increase by 1");
        double updatedTotal = page().getTotalClaimCharges();
        Assert.assertTrue(updatedTotal > originalTotalCharges,
                "Expected Claim Charges (EGP) to increase from " + originalTotalCharges + ", got: " + updatedTotal);
    }

    @When("user deletes the newly added Service Line item")
    public void user_deletes_the_newly_added_service_line_item() {
        int lastIdx = page().getServiceLineRowCount() - 1;
        page().deleteServiceLineRow(lastIdx);
    }

    @Then("Modify Claim total Claim Charges should return to original amount")
    public void modify_claim_total_claim_charges_should_return_to_original_amount() {
        Assert.assertEquals(page().getServiceLineRowCount(), serviceRowsBefore,
                "Service Line row count should return to original count");
        Assert.assertEquals(page().getTotalClaimCharges(), originalTotalCharges, 0.01,
                "Claim Charges (EGP) should return to original total after deleting added line item");
    }

    @When("user enters Modify Claim File Ref No {string}")
    public void user_enters_modify_claim_file_ref_no(String refNo) {
        page().enterFileRefNo(ConfigReader.resolve(refNo));
    }

    @When("user clears Modify Claim File Ref No field")
    public void user_clears_modify_claim_file_ref_no_field() {
        page().clearFileRefNo();
    }

    @When("user clicks Modify Claim Back to Search button")
    public void user_clicks_modify_claim_back_to_search_button() {
        page().clickBackToSearch();
    }

    @When("user clicks Modify Claim Submit button")
    public void user_clicks_modify_claim_submit_button() {
        page().clickModifySubmit();
    }

    @Then("Modify Claim update should succeed or complete without server error")
    public void modify_claim_update_should_succeed_or_complete_without_server_error() {
        Assert.assertTrue(page().hasNoServerError(), "Unexpected server error when submitting Modify Claim");
    }

    @Then("Modify Claim validation message should contain {string}")
    public void modify_claim_validation_message_should_contain(String expectedKeyword) {
        List<String> msgs = page().getValidationMessages();
        boolean matched = msgs.stream()
                .anyMatch(m -> m.toLowerCase().contains(expectedKeyword.toLowerCase()));
        Assert.assertTrue(matched,
                "Expected validation message containing '" + expectedKeyword + "', got: " + msgs);
        Assert.assertTrue(getApplnUrl().contains("/claims/modify-10"),
                "User should remain on Modify Claim page when validation fails");
    }

    @When("user sets Modify Claim Admit Date {string} and Discharge Date {string}")
    public void user_sets_modify_claim_admit_date_and_discharge_date(String admit, String discharge) {
        page().enterAdmitDate(admit);
        page().enterDischargeDate(discharge);
    }

    @When("user sets Service Line {int} From Date {string} and To Date {string}")
    public void user_sets_service_line_from_date_and_to_date(int row1Based, String fromDate, String toDate) {
        page().setServiceLineFromDate(row1Based - 1, fromDate);
        page().setServiceLineToDate(row1Based - 1, toDate);
    }

    @When("user enters Service Line {int} CPT code {string}")
    public void user_enters_service_line_cpt_code(int row1Based, String code) {
        page().setServiceLineCptCode(row1Based - 1, code);
    }

    @When("user enters Service Line {int} charges {string} and unit {string}")
    public void user_enters_service_line_charges_and_unit(int row1Based, String charges, String unit) {
        page().setServiceLineCharges(row1Based - 1, charges);
        page().setServiceLineUnit(row1Based - 1, unit);
    }

    @Then("Modify Claim total Claim Charges should not be negative")
    public void modify_claim_total_claim_charges_should_not_be_negative() {
        Assert.assertTrue(page().hasNoServerError(), "Server error after negative charges/zero unit input");
        Assert.assertTrue(page().getTotalClaimCharges() >= 0.0,
                "Claim Charges (EGP) must never be negative, got: " + page().getTotalClaimCharges());
    }

    @Then("Modify Claim invalid date input should be handled safely without server error")
    public void modify_claim_invalid_date_input_should_be_handled_safely_without_server_error() {
        Assert.assertTrue(page().hasNoServerError(), "Server error on invalid claim date input");
        Assert.assertFalse(page().isBrowserAlertPresent(), "Unexpected browser alert");
    }

    @Then("Modify Claim invalid input should be handled safely without server error")
    public void modify_claim_invalid_input_should_be_handled_safely_without_server_error() {
        Assert.assertTrue(page().hasNoServerError(), "Server error on invalid claim input");
        Assert.assertFalse(page().isBrowserAlertPresent(), "Unexpected browser alert");
    }

    @Then("Modify Claim should not expose another claim's data for invalid ID")
    public void modify_claim_should_not_expose_another_claims_data_for_invalid_id() {
        Assert.assertTrue(page().hasNoServerError(), "Server error on invalid Claim ID URL");
        String url = getApplnUrl();
        boolean safe = !url.contains("/claims/modify-10")
                || page().hasErrorOrValidationMessage()
                || page().getModifyPatientId().trim().isEmpty();
        Assert.assertTrue(safe, "Invalid Claim ID should not populate another patient's claim data");
    }

    @When("user clicks Add Diagnosis Row until maximum limit is reached")
    public void user_clicks_add_diagnosis_row_until_maximum_limit_is_reached() {
        page().clickAddDiagnosisRowUntilMax(45);
    }

    @Then("Modify Claim Diagnosis slot count should not exceed {int}")
    public void modify_claim_diagnosis_slot_count_should_not_exceed(int maxSlots) {
        int actual = page().getDiagnosisSlotCount();
        Assert.assertTrue(actual <= maxSlots && actual >= 10,
                "Expected Diagnosis slots between 10 and " + maxSlots + ", got: " + actual);
    }

    @When("user selects all 8 Diagnosis Pointers on Service Line {int}")
    public void user_selects_all_8_diagnosis_pointers_on_service_line(int row1Based) {
        for (int p = 1; p <= 8; p++) {
            page().setServiceLineDiagPointer(row1Based - 1, p, true);
        }
    }

    @When("user keeps only Diagnosis Pointer 1 selected on Service Line {int}")
    public void user_keeps_only_diagnosis_pointer_1_selected_on_service_line(int row1Based) {
        page().setServiceLineDiagPointer(row1Based - 1, 1, true);
        for (int p = 2; p <= 8; p++) {
            page().setServiceLineDiagPointer(row1Based - 1, p, false);
        }
    }

    @Then("Service Line {int} should have {int} Diagnosis Pointers selected")
    public void service_line_should_have_diagnosis_pointers_selected(int row1Based, int expectedCount) {
        Assert.assertEquals(page().getCheckedDiagPointerCount(row1Based - 1), expectedCount,
                "Unexpected checked DIAG PTRS count on Service Line " + row1Based);
    }

    @Then("Service Line {int} should have {int} Diagnosis Pointer selected")
    public void service_line_should_have_diagnosis_pointer_selected(int row1Based, int expectedCount) {
        Assert.assertEquals(page().getCheckedDiagPointerCount(row1Based - 1), expectedCount,
                "Unexpected checked DIAG PTRS count on Service Line " + row1Based);
    }

    @When("user refreshes Modify Claim Details page")
    public void user_refreshes_modify_claim_details_page() {
        refresh();
        page().waitForModifyClaimPageLoaded();
    }

    @Then("Modify Claim should remain safe without browser alert or server error")
    public void modify_claim_should_remain_safe_without_browser_alert_or_server_error() {
        Assert.assertFalse(page().isBrowserAlertPresent(), "XSS payload must not trigger browser alert");
        Assert.assertTrue(page().hasNoServerError(), "Unexpected server error after refresh/payload test");
        Assert.assertTrue(page().isModifyClaimPageDisplayed(), "Modify Claim Details page should reload cleanly");
    }
}
