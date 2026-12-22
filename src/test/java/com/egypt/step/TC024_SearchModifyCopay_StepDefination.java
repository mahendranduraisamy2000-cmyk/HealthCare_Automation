package com.egypt.step;

import java.util.Arrays;
import java.util.List;

import org.testng.Assert;

import com.egypt.page.SearchModifyCopayPage;
import com.egypt.utills.BaseClass;
import com.egypt.utills.ConfigReader;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

public class TC024_SearchModifyCopay_StepDefination extends BaseClass {

    private SearchModifyCopayPage copayPage;

    private SearchModifyCopayPage page() {
        if (copayPage == null) {
            copayPage = new SearchModifyCopayPage(driver);
        }
        return copayPage;
    }

    // ============================================================
    // PART 1: SEARCH PATIENT PAY / CO-PAY (MCP001 - MCP012)
    // ============================================================

    @Given("user navigates to Search Patient Pay Co-Pay page")
    public void user_navigates_to_search_patient_pay_copay_page() {
        copayPage = new SearchModifyCopayPage(driver);
        copayPage.navigateToSearchCopayPage();
    }

    @When("user enters Search Copay Id {string}")
    public void user_enters_search_copay_id(String id) {
        page().enterSearchCopayId(ConfigReader.resolve(id));
    }

    @When("user enters Search Copay First Name {string} and Last Name {string}")
    public void user_enters_search_copay_first_and_last_name(String fn, String ln) {
        page().enterSearchFirstName(ConfigReader.resolve(fn));
        page().enterSearchLastName(ConfigReader.resolve(ln));
    }

    @When("user enters Search Copay From Date {string} and To Date {string}")
    public void user_enters_search_copay_dates(String fromDate, String toDate) {
        page().enterSearchDates(ConfigReader.resolve(fromDate), ConfigReader.resolve(toDate));
    }

    @When("user clicks Search Copay Submit button")
    public void user_clicks_search_copay_submit_button() {
        page().clickSearchSubmit();
    }

    @When("user clicks Search Copay Submit button rapidly {int} times")
    public void user_clicks_search_copay_submit_rapidly(int times) {
        page().clickSearchSubmitRapidly(times);
    }

    @When("user clicks Search Copay Clear button")
    public void user_clicks_search_copay_clear_button() {
        page().clickSearchClear();
    }

    @When("user filters Search Copay table with {string} and sorts by {string}")
    public void user_filters_search_copay_table_and_sorts(String text, String col) {
        page().enterTableFilter(ConfigReader.resolve(text));
        Assert.assertFalse(page().isSearchTableEmpty(), "Live table filter should find matching copay row");
        page().enterTableFilter("");
        page().clickTableColumnHeader(col);
        page().clickTableColumnHeader(col);
    }

    @When("user clicks Search Copay Id link {string}")
    public void user_clicks_search_copay_id_link(String copayId) {
        page().clickCopayIdLink(ConfigReader.resolve(copayId));
    }

    @When("user clears session and navigates directly to Search Copay URL")
    public void user_clears_session_and_navigates_directly_to_search_copay_url() {
        page().clearSessionAndNavigate("/copay/search");
    }

    @Then("Search Patient Pay Co-Pay page should display all filter controls and 8 table columns")
    public void search_copay_page_should_display_controls_and_8_columns() {
        Assert.assertTrue(page().isSearchCopayPageDisplayed(), "Search Patient Pay / Co-Pay heading should be visible");
        Assert.assertTrue(page().areSearchControlsVisible(), "All Search Patient Pay / Co-Pay controls should be visible");
        List<String> headers = page().getSearchTableHeaders();
        for (String expected : Arrays.asList(
                "PATIENT ID", "NAME", "D/O/B", "PATIENT PAY", "SERVICE DATE", "PAID AMOUNT", "PAYMENT MODE", "ACTION")) {
            boolean found = headers.stream().anyMatch(h -> h.contains(expected));
            Assert.assertTrue(found, "Expected column '" + expected + "' in Search Copay table, got: " + headers);
        }
    }

    @Then("Search Copay results should display Copay Id {string} for {string}")
    public void search_copay_results_should_display_copay_id_for(String copayId, String patientName) {
        String id = ConfigReader.resolve(copayId);
        String name = ConfigReader.resolve(patientName);
        List<String> rows = page().getSearchResultRows();
        Assert.assertFalse(rows.isEmpty(), "Expected matching Copay row for " + id);
        boolean found = rows.stream().anyMatch(r -> r.contains(id) && r.toLowerCase().contains(name.toLowerCase()));
        Assert.assertTrue(found, "Expected row containing '" + id + "' and '" + name + "', got: " + rows);
    }

    @Then("Search Copay results table should remain functional after sorting")
    public void search_copay_table_should_remain_functional_after_sorting() {
        Assert.assertTrue(page().isSearchCopayPageDisplayed(), "Search Copay page should remain active");
        Assert.assertFalse(page().isSearchTableEmpty(), "Rows should remain displayed after sorting");
    }

    @Then("Search Copay text filters should be cleared cleanly")
    public void search_copay_text_filters_should_be_cleared_cleanly() {
        Assert.assertTrue(page().getSearchCopayIdValue().isEmpty(), "Copay ID should be cleared");
        Assert.assertTrue(page().getSearchFirstNameValue().isEmpty(), "First Name should be cleared");
        Assert.assertTrue(page().getSearchLastNameValue().isEmpty(), "Last Name should be cleared");
    }

    @Then("Search Copay should display zero matching records without error")
    public void search_copay_should_display_zero_matching_records_without_error() {
        Assert.assertTrue(page().hasNoJsAlertAndNoServerCrash(), "No JS alert or HTTP 500 error");
        Assert.assertTrue(page().isSearchTableEmpty(),
                "Expected empty Copay search table, got: " + page().getSearchResultRows());
    }

    @Then("Search Copay should reject inverted date range or return zero records")
    public void search_copay_should_reject_inverted_date_range() {
        Assert.assertTrue(page().hasNoJsAlertAndNoServerCrash(), "No server crash on inverted dates");
        String fb = page().getVisibleFeedbackText();
        Assert.assertTrue(!fb.isEmpty() || page().isSearchTableEmpty(),
                "Expected validation error or empty rows for From Date > To Date, got: " + page().getSearchResultRows());
    }

    @Then("Search Copay should handle unsafe input and rapid clicks cleanly")
    public void search_copay_should_handle_unsafe_input_and_rapid_clicks() {
        Assert.assertTrue(page().hasNoJsAlertAndNoServerCrash(), "No JS alert or HTTP 500 error");
        Assert.assertTrue(page().isSearchTableEmpty(),
                "Unsafe payload should not expose copay rows: " + page().getSearchResultRows());
    }

    @Then("Modify Copay unauthorized access should redirect to Login page")
    public void modify_copay_unauthorized_access_should_redirect_to_login() {
        Assert.assertTrue(page().isOnLoginPage(), "Expected redirect to Login page, current URL: " + driver.getCurrentUrl());
    }

    // ============================================================
    // PART 2: MODIFY COPAY #10200397 (MCP013 - MCP032)
    // ============================================================

    @Given("user opens Modify Copay for ID {string}")
    public void user_opens_modify_copay_for_id(String copayId) {
        copayPage = new SearchModifyCopayPage(driver);
        copayPage.openModifyCopayFromSearch(ConfigReader.resolve(copayId));
    }

    @Then("Modify Copay page should display pre-populated details for {string}")
    public void modify_copay_page_should_display_pre_populated_details_for(String copayId) {
        Assert.assertTrue(page().isModifyCopayPageDisplayed(), "Modify Copay page should be displayed");
        Assert.assertTrue(driver.getCurrentUrl().contains(ConfigReader.resolve(copayId)), "URL should contain copay ID");
        Assert.assertEquals(page().getPatientIdValue(), ConfigReader.get("modifyCopay.patientId"), "Patient ID mismatch");
        Assert.assertEquals(page().getPatientNameValue(), ConfigReader.get("modifyCopay.patientName"), "Patient Name mismatch");
        Assert.assertEquals(page().getLocationText(), ConfigReader.get("modifyCopay.location"), "Location mismatch");
        Assert.assertEquals(page().parseNumeric(page().getAmountPaidValue()), 50.0, 0.01, "Amount Paid mismatch");
        Assert.assertTrue(page().isPayTypeSelected("C"), "Copay radio should be selected");
        Assert.assertTrue(page().isPaymentModeSelected("Cash"), "Cash mode should be selected");
    }

    @Then("Modify Copay read-only fields and Cash-disabled Check and Card fields should be locked")
    public void modify_copay_read_only_and_disabled_fields_should_be_locked() {
        Assert.assertTrue(page().verifyReadOnlyAndDisabledCashFields(),
                "Patient Id, Patient Name, Co Pay Amount should be read-only and Check/Card inputs disabled under Cash mode");
    }

    @When("user updates Modify Copay Amount Paid to {string} and submits")
    public void user_updates_modify_copay_amount_paid_and_submits(String amt) {
        page().setAmountPaid(ConfigReader.resolve(amt));
        page().clickModifySubmit();
    }

    @Then("Modify Copay should persist Amount Paid {string} on reload then restore baseline")
    public void modify_copay_should_persist_amount_paid_and_restore(String expectedAmt) {
        double exp = Double.parseDouble(ConfigReader.resolve(expectedAmt));
        try {
            page().navigateDirectlyToModifyCopay(ConfigReader.get("modifyCopay.copayId"));
            Assert.assertEquals(page().parseNumeric(page().getAmountPaidValue()), exp, 0.01,
                    "Updated Amount Paid should persist after reload");
        } finally {
            page().restoreBaseline10200397();
        }
    }

    @When("user updates Modify Copay Location to {string} and File Ref No to {string} and submits")
    public void user_updates_location_and_file_ref_and_submits(String loc, String fileRef) {
        page().selectLocation(ConfigReader.resolve(loc));
        page().setFileRef(ConfigReader.resolve(fileRef));
        page().clickModifySubmit();
    }

    @Then("Modify Copay should persist Location {string} and File Ref No {string} then restore baseline")
    public void modify_copay_should_persist_location_and_file_ref_and_restore(String loc, String fileRef) {
        String expLoc = ConfigReader.resolve(loc);
        String expRef = ConfigReader.resolve(fileRef);
        try {
            page().navigateDirectlyToModifyCopay(ConfigReader.get("modifyCopay.copayId"));
            Assert.assertEquals(page().getLocationText(), expLoc, "Updated Location should persist");
            Assert.assertEquals(page().getFileRefValue().trim(), expRef, "Updated File Ref No should persist");
        } finally {
            page().restoreBaseline10200397();
        }
    }

    @When("user updates Modify Copay Service Date, Deposit Date, and Date of Payment to {string} and submits")
    public void user_updates_all_three_dates_and_submits(String newDate) {
        String d = ConfigReader.resolve(newDate);
        page().setServiceDate(d);
        page().setDepositDate(d);
        page().setPaymentDate(d);
        page().clickModifySubmit();
    }

    @Then("Modify Copay should persist updated dates {string} on reload then restore baseline")
    public void modify_copay_should_persist_updated_dates_and_restore(String expectedDate) {
        String exp = ConfigReader.resolve(expectedDate);
        try {
            page().navigateDirectlyToModifyCopay(ConfigReader.get("modifyCopay.copayId"));
            Assert.assertEquals(page().getServiceDateValue(), exp, "Updated Service Date should persist");
            Assert.assertEquals(page().getDepositDateValue(), exp, "Updated Deposit Date should persist");
            Assert.assertEquals(page().getPaymentDateValue(), exp, "Updated Date of Payment should persist");
        } finally {
            page().restoreBaseline10200397();
        }
    }

    @When("user switches Modify Copay Payment Type to {string} and submits")
    public void user_switches_pay_type_and_submits(String typeCode) {
        page().selectPayType(typeCode);
        page().clickModifySubmit();
    }

    @Then("Modify Copay should persist Payment Type {string} on reload then restore baseline")
    public void modify_copay_should_persist_pay_type_and_restore(String typeCode) {
        try {
            page().navigateDirectlyToModifyCopay(ConfigReader.get("modifyCopay.copayId"));
            Assert.assertTrue(page().isPayTypeSelected(typeCode), "Selected Payment Type '" + typeCode + "' should persist");
        } finally {
            page().restoreBaseline10200397();
        }
    }

    @When("user switches Mode of Payment to Check, verifies fields enable, fills valid Check details, and submits")
    public void user_switches_mode_to_check_and_submits() {
        page().selectPaymentMode("Check");
        Assert.assertTrue(page().areCheckFieldsEnabledAndCardDisabled(),
                "Check fields should enable while Credit Card fields stay disabled");
        page().setCheckNo("CHK10025");
        page().setCheckDate("12/16/2026");
        page().setBankIssued("National Bank");
        page().clickModifySubmit();
    }

    @Then("Modify Copay should persist Check payment mode and details then restore baseline")
    public void modify_copay_should_persist_check_details_and_restore() {
        try {
            page().navigateDirectlyToModifyCopay(ConfigReader.get("modifyCopay.copayId"));
            Assert.assertTrue(page().isPaymentModeSelected("Check"), "Check payment mode should persist");
            Assert.assertEquals(page().getCheckNoValue().trim(), "CHK10025", "Check No should persist");
            Assert.assertEquals(page().getBankIssuedValue().trim(), "National Bank", "Bank Issued should persist");
        } finally {
            page().restoreBaseline10200397();
        }
    }

    @When("user switches Mode of Payment to Credit Card, verifies fields enable, fills valid Card details, and submits")
    public void user_switches_mode_to_credit_card_and_submits() {
        page().selectPaymentMode("Credit");
        Assert.assertTrue(page().areCardFieldsEnabledAndCheckDisabled(),
                "Credit Card fields should enable while Check fields stay disabled");
        page().setCreditCard("4111111111111111");
        page().setExpDate("12/31/2028");
        page().selectCreditCardType("Visa");
        page().clickModifySubmit();
    }

    @Then("Modify Copay should persist Credit Card payment mode and details then restore baseline")
    public void modify_copay_should_persist_card_details_and_restore() {
        try {
            page().navigateDirectlyToModifyCopay(ConfigReader.get("modifyCopay.copayId"));
            Assert.assertTrue(page().isPaymentModeSelected("Credit"), "Credit Card payment mode should persist");
            Assert.assertTrue(page().getCreditCardValue().contains("1111"), "Credit Card number should persist");
        } finally {
            page().restoreBaseline10200397();
        }
    }

    @When("user verifies Attachment and comments controls and saves Remarks {string}")
    public void user_verifies_attachment_and_saves_remarks(String note) {
        Assert.assertTrue(page().areUtilityControlsVisible(), "Attachment, comments, and Add buttons should be visible");
        page().clickAttachmentBtn();
        if (page().isModalVisible()) {
            page().closeVisibleModal();
        }
        page().setRemarks(note);
        page().clickModifySubmit();
    }

    @Then("Modify Copay should persist Remarks {string} on reload then restore baseline")
    public void modify_copay_should_persist_remarks_and_restore(String expectedNote) {
        try {
            page().navigateDirectlyToModifyCopay(ConfigReader.get("modifyCopay.copayId"));
            Assert.assertTrue(page().getRemarksValue().contains(expectedNote),
                    "Updated Remarks should persist, got: " + page().getRemarksValue());
        } finally {
            page().restoreBaseline10200397();
        }
    }

    @When("user tests Clear, Cancel, and Go Back buttons after unsaved Modify Copay edits")
    public void user_tests_clear_cancel_and_goback_buttons() {
        page().setFileRef("TEMP-CLEAR");
        page().clickModifyClear();
        Assert.assertTrue(page().hasNoJsAlertAndNoServerCrash(), "Clear button should work without crash");

        page().navigateDirectlyToModifyCopay(ConfigReader.get("modifyCopay.copayId"));
        page().setAmountPaid("99.00");
        page().clickModifyCancel();
        Assert.assertTrue(page().hasNoJsAlertAndNoServerCrash(), "Cancel button should exit cleanly");

        page().navigateDirectlyToModifyCopay(ConfigReader.get("modifyCopay.copayId"));
        page().setAmountPaid("88.00");
        page().clickModifyGoBack();
        Assert.assertTrue(page().hasNoJsAlertAndNoServerCrash(), "Go Back button should exit cleanly");
    }

    @Then("reopening Modify Copay {string} should retain original Amount Paid 50.00")
    public void reopening_modify_copay_should_retain_original_amount(String copayId) {
        page().navigateDirectlyToModifyCopay(ConfigReader.resolve(copayId));
        Assert.assertEquals(page().parseNumeric(page().getAmountPaidValue()), 50.0, 0.01,
                "Original Amount Paid 50.00 should remain untouched");
    }

    @When("user enters invalid Amount Paid {string} and clicks Modify Copay Submit")
    public void user_enters_invalid_amount_paid_and_submits(String badAmt) {
        page().setAmountPaid(badAmt);
        page().clickModifySubmit();
    }

    @Then("Modify Copay should block invalid Amount Paid without corrupting saved record")
    public void modify_copay_should_block_invalid_amount_paid() {
        String fb = page().getVisibleFeedbackText();
        Assert.assertTrue(page().hasNoJsAlertAndNoServerCrash(), "No server crash on invalid Amount Paid");
        boolean savedOk = fb.toLowerCase().contains("success") || fb.toLowerCase().contains("updated")
                || !driver.getCurrentUrl().toLowerCase().contains("/modify");
        try {
            Assert.assertFalse(savedOk,
                    "Invalid/negative/blank Amount Paid must be rejected, fb='" + fb + "', url=" + driver.getCurrentUrl());
        } finally {
            if (savedOk) {
                page().restoreBaseline10200397();
            }
        }
    }

    @When("user clears mandatory Service Date on Modify Copay and clicks Submit")
    public void user_clears_mandatory_service_date_and_submits() {
        page().setServiceDate("");
        page().clickModifySubmit();
    }

    @Then("Modify Copay should block missing mandatory date with validation feedback")
    public void modify_copay_should_block_missing_mandatory_date() {
        String fb = page().getVisibleFeedbackText();
        Assert.assertTrue(page().hasNoJsAlertAndNoServerCrash(), "No crash on missing Service Date");
        boolean savedOk = fb.toLowerCase().contains("success") || !driver.getCurrentUrl().toLowerCase().contains("/modify");
        try {
            Assert.assertFalse(savedOk, "Blank mandatory Service Date must be blocked, fb='" + fb + "'");
        } finally {
            if (savedOk) page().restoreBaseline10200397();
        }
    }

    @When("user enters future Service Date {string} on Modify Copay and clicks Submit")
    public void user_enters_future_service_date_and_submits(String futureDate) {
        page().setServiceDate(futureDate);
        page().clickModifySubmit();
    }

    @Then("Modify Copay should reject far future Service Date cleanly")
    public void modify_copay_should_reject_future_service_date() {
        String fb = page().getVisibleFeedbackText();
        Assert.assertTrue(page().hasNoJsAlertAndNoServerCrash(), "No crash on future date");
        boolean savedOk = fb.toLowerCase().contains("success") || !driver.getCurrentUrl().toLowerCase().contains("/modify");
        try {
            Assert.assertFalse(savedOk, "Far future Service Date 12/31/2035 should be rejected, fb='" + fb + "'");
        } finally {
            if (savedOk) page().restoreBaseline10200397();
        }
    }

    @When("user selects Check mode with empty Check fields and clicks Submit")
    public void user_selects_check_mode_with_empty_fields_and_submits() {
        page().selectPaymentMode("Check");
        page().setCheckNo("");
        page().setBankIssued("");
        page().clickModifySubmit();
    }

    @When("user selects Credit Card mode with empty Card fields and clicks Submit")
    public void user_selects_card_mode_with_empty_fields_and_submits() {
        page().selectPaymentMode("Credit");
        page().setCreditCard("");
        page().clickModifySubmit();
    }

    @Then("Modify Copay should block incomplete conditional payment mode details")
    public void modify_copay_should_block_incomplete_conditional_mode_details() {
        String fb = page().getVisibleFeedbackText();
        Assert.assertTrue(page().hasNoJsAlertAndNoServerCrash(), "No crash on incomplete Check/Card fields");
        boolean savedOk = fb.toLowerCase().contains("success") || !driver.getCurrentUrl().toLowerCase().contains("/modify");
        try {
            Assert.assertFalse(savedOk, "Incomplete Check/Credit Card details must be blocked, fb='" + fb + "'");
        } finally {
            if (savedOk) page().restoreBaseline10200397();
        }
    }

    @When("user enters non-numeric {string} into Amount Paid on Modify Copay")
    public void user_enters_non_numeric_into_amount_paid(String badText) {
        page().setAmountPaid(badText);
        page().clickModifySubmit();
    }

    @Then("Modify Copay should reject non-numeric Amount Paid without NaN or crash")
    public void modify_copay_should_reject_non_numeric_amount_paid() {
        Assert.assertTrue(page().hasNoJsAlertAndNoServerCrash(), "No crash on non-numeric Amount Paid");
        if (page().isModifyCopayPageDisplayed()) {
            String val = String.valueOf(page().getAmountPaidValue()).toLowerCase();
            Assert.assertFalse(val.contains("nan") || val.contains("abc"),
                    "Amount Paid type=number should block non-numeric text, got: " + val);
        } else {
            page().restoreBaseline10200397();
        }
    }

    @When("user accesses Modify Copay with invalid ID {string} and then accesses {string} after logout")
    public void user_accesses_modify_copay_invalid_id_and_after_logout(String invalidId, String validId) {
        page().navigateDirectlyToModifyCopay(ConfigReader.resolve(invalidId));
        Assert.assertTrue(page().hasNoJsAlertAndNoServerCrash(), "Invalid Copay ID should not trigger HTTP 500");
        Assert.assertFalse(driver.findElement(org.openqa.selenium.By.tagName("body")).getText()
                        .contains(ConfigReader.get("modifyCopay.patientName")),
                "Invalid Copay ID must not expose Wasim Ahmed Shaikh's data");
        page().clearSessionAndNavigate("/copay/" + ConfigReader.resolve(validId) + "/modify");
    }

    @When("user tests boundary Amount Paid values 0.01, 50.555, 00050.00, and -0.01")
    public void user_tests_boundary_amount_paid_values() {
        page().setAmountPaid("0.01");
        Assert.assertEquals(page().parseNumeric(page().getAmountPaidValue()), 0.01, 0.001, "0.01 should be accepted");
        page().setAmountPaid("50.555");
        Assert.assertTrue(page().hasNoJsAlertAndNoServerCrash(), "50.555 should not crash UI");
        page().setAmountPaid("00050.00");
        Assert.assertTrue(page().hasNoJsAlertAndNoServerCrash(), "00050.00 should not crash UI");
        page().setAmountPaid("-0.01");
        page().clickModifySubmit();
    }

    @When("user tests File Ref No and Remarks boundary lengths and Arabic Unicode text")
    public void user_tests_file_ref_and_remarks_boundaries() {
        StringBuilder sb = new StringBuilder("A - ملاحظات الدفع - ");
        for (int i = 0; i < 200; i++) sb.append('R');
        page().setFileRef("A");
        page().setRemarks(sb.toString());
        page().clickModifySubmit();
    }

    @Then("boundary text inputs should be handled safely then restore baseline")
    public void boundary_text_inputs_should_be_handled_safely_and_restore() {
        try {
            Assert.assertTrue(page().hasNoJsAlertAndNoServerCrash(), "Boundary/Unicode text should not crash server");
        } finally {
            page().restoreBaseline10200397();
        }
    }

    @When("user tests XSS SQLi in Remarks, refreshes to discard unsaved edits, and rapidly clicks Submit 3 times")
    public void user_tests_xss_refresh_and_rapid_submit() {
        page().setFileRef("<script>alert(1)</script>");
        page().setRemarks("' OR '1'='1; -- <img src=x onerror=alert(1)>");
        page().setAmountPaid("99.00");
        Assert.assertTrue(page().hasNoJsAlertAndNoServerCrash(), "No XSS alert should execute");

        page().refreshPage();
        Assert.assertEquals(page().parseNumeric(page().getAmountPaidValue()), 50.0, 0.01,
                "Browser refresh should discard unsaved Amount Paid edit");

        page().setRemarks("Rapid submit idempotency test");
        page().clickModifySubmitRapidly(3);
    }

    @Then("Modify Copay should stay idempotent with no errors then restore baseline")
    public void modify_copay_should_stay_idempotent_and_restore() {
        try {
            Assert.assertTrue(page().hasNoJsAlertAndNoServerCrash(), "Rapid Submit clicks should not cause server error");
        } finally {
            page().restoreBaseline10200397();
        }
    }
}
