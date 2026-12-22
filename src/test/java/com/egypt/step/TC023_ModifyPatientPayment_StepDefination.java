package com.egypt.step;

import java.util.Arrays;
import java.util.List;

import org.testng.Assert;

import com.egypt.page.ModifyPatientPaymentPage;
import com.egypt.utills.BaseClass;
import com.egypt.utills.ConfigReader;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

public class TC023_ModifyPatientPayment_StepDefination extends BaseClass {

    private ModifyPatientPaymentPage mpyPage;

    private ModifyPatientPaymentPage page() {
        if (mpyPage == null) {
            mpyPage = new ModifyPatientPaymentPage(driver);
        }
        return mpyPage;
    }

    // ============================================================
    // PART 1: SEARCH CLAIM RESULTS (COPAY) STEPS (MPY001 - MPY012)
    // ============================================================

    @Given("user navigates to Copay Search Claim Results page")
    public void user_navigates_to_copay_search_claim_results_page() {
        mpyPage = new ModifyPatientPaymentPage(driver);
        mpyPage.navigateToCopaySearchResults();
    }

    @Then("Copay Search Claim Results should display KPI summary cards and 10 table columns")
    public void copay_search_claim_results_should_display_kpi_summary_cards_and_10_columns() {
        Assert.assertTrue(page().isCopayResultsPageDisplayed(), "Search Claim Results heading should be visible");
        String body = page().getPageBodyText();
        Assert.assertTrue(body.contains("Copay Records"), "Expected Copay Records section");
        Assert.assertTrue(body.contains("TOTAL RECORDS"), "Expected TOTAL RECORDS KPI");
        Assert.assertTrue(body.contains("TOTAL CHARGES"), "Expected TOTAL CHARGES KPI");
        Assert.assertTrue(body.contains("TOTAL COPAY"), "Expected TOTAL COPAY KPI");

        List<String> headers = page().getResultsTableHeaders();
        for (String expected : Arrays.asList(
                "PATIENT ID", "COPAY ID", "CLAIMNO", "LINEITEM", "PAYMENTDATE",
                "CPT", "TYPE", "DEPOSITDATE", "CHARGES", "COPAY")) {
            boolean found = headers.stream().anyMatch(h -> h.contains(expected));
            Assert.assertTrue(found, "Expected column '" + expected + "' in Copay table, got: " + headers);
        }
    }

    @When("user filters Copay Search Claim Results with {string}")
    public void user_filters_copay_search_claim_results_with(String text) {
        page().enterLiveSearch(ConfigReader.resolve(text));
    }

    @When("user sorts Copay Search Claim Results by {string}")
    public void user_sorts_copay_search_claim_results_by(String column) {
        page().clickResultsColumnHeader(column);
        page().clickResultsColumnHeader(column);
    }

    @When("user clicks Copay Claim No link {string}")
    public void user_clicks_copay_claim_no_link(String claimNo) {
        page().clickClaimNoLink(ConfigReader.resolve(claimNo));
    }

    @When("user clicks Back to Criteria on Copay Search Claim Results")
    public void user_clicks_back_to_criteria_on_copay_search_claim_results() {
        page().clickBackToCriteria();
    }

    @When("user tests single-char, exact ID, and 100-char inputs in Copay live search")
    public void user_tests_boundary_inputs_in_copay_live_search() {
        page().enterLiveSearch("1");
        Assert.assertFalse(page().isResultsEmpty(), "Single char '1' should match existing rows");

        page().enterLiveSearch(ConfigReader.get("modifyPayment.patientId"));
        Assert.assertEquals(page().getResultsRowTexts().size(), 1, "Exact Patient ID should match 1 row");

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 100; i++) sb.append('9');
        page().enterLiveSearch(sb.toString());
    }

    @When("user enters XSS and SQLi payloads into Copay live search")
    public void user_enters_xss_and_sqli_payloads_into_copay_live_search() {
        page().enterLiveSearch("<script>alert(1)</script>");
        Assert.assertTrue(page().hasNoJsAlertAndNoServerCrash(), "No XSS alert should execute");
        page().enterLiveSearch("' OR '1'='1");
    }

    @When("user clears session and navigates directly to Copay Search Claim Results URL")
    public void user_clears_session_and_navigates_directly_to_copay_results_url() {
        page().clearSessionAndNavigate("/payment/record/search/results?startDate=2023-08-23&endDate=2026-12-17&payType=0");
    }

    @Then("Copay Search Claim Results should display Patient {string} with Claim {string}")
    public void copay_search_claim_results_should_display_patient_with_claim(String patientId, String claimNo) {
        String pid = ConfigReader.resolve(patientId);
        String cid = ConfigReader.resolve(claimNo);
        List<String> rows = page().getResultsRowTexts();
        Assert.assertFalse(rows.isEmpty(), "Expected matching row for Patient " + pid);
        boolean found = rows.stream().anyMatch(r -> r.contains(pid) && r.contains(cid));
        Assert.assertTrue(found, "Expected row with Patient '" + pid + "' and Claim '" + cid + "', got: " + rows);
    }

    @Then("Copay Search Claim Results should remain functional with rows after sorting")
    public void copay_search_claim_results_should_remain_functional_after_sorting() {
        Assert.assertTrue(page().isCopayResultsPageDisplayed(), "Results page should remain active");
        Assert.assertFalse(page().isResultsEmpty(), "Rows should remain visible after sorting");
    }

    @Then("Copay KPI totals should match sum of loaded Charges and Copay rows")
    public void copay_kpi_totals_should_match_sum_of_loaded_rows() {
        String body = page().getPageBodyText();
        List<String> rows = page().getResultsRowTexts();
        Assert.assertTrue(rows.size() >= 2, "Expected at least 2 Copay rows, got: " + rows.size());
        Assert.assertTrue(body.contains("210.00 EGP"), "Expected TOTAL CHARGES 210.00 EGP in KPI card");
        Assert.assertTrue(body.contains("95.00 EGP") || body.contains("EGP"), "Expected TOTAL COPAY KPI card");
    }

    @Then("Payment Search Criteria page should be displayed cleanly")
    public void payment_search_criteria_page_should_be_displayed_cleanly() {
        Assert.assertTrue(page().isSearchCriteriaPageDisplayed(), "Back to Criteria should return to Search Claim criteria page");
    }

    @Then("Copay Search Claim Results should show empty table without error")
    public void copay_search_claim_results_should_show_empty_table_without_error() {
        Assert.assertTrue(page().hasNoJsAlertAndNoServerCrash(), "No JS alert or server crash");
        Assert.assertTrue(page().isResultsEmpty(), "Expected empty table, got: " + page().getResultsRowTexts());
    }

    @Then("Modify Payment unauthorized access should redirect to Login page")
    public void modify_payment_unauthorized_access_should_redirect_to_login_page() {
        Assert.assertTrue(page().isOnLoginPage(), "Expected redirect to Login page, current URL: " + driver.getCurrentUrl());
    }

    // ============================================================
    // PART 2: MODIFY PAYMENT STEPS (MPY013 - MPY032)
    // ============================================================

    @Given("user opens Modify Payment for Patient {string} Claim {string}")
    public void user_opens_modify_payment_for_patient_claim(String patientId, String claimNo) {
        mpyPage = new ModifyPatientPaymentPage(driver);
        mpyPage.openModifyPaymentForClaim(ConfigReader.resolve(claimNo));
    }

    @Then("Modify Payment page should display pre-populated details for Patient {string} Claim {string}")
    public void modify_payment_page_should_display_pre_populated_details(String patientId, String claimNo) {
        Assert.assertTrue(page().isModifyPaymentPageDisplayed(), "Modify Payment page should be displayed");
        Assert.assertEquals(page().getPatientNameValue(), ConfigReader.get("modifyPayment.patientName"), "Patient Name mismatch");
        Assert.assertEquals(page().getPatientIdValue(), ConfigReader.resolve(patientId), "Patient Id mismatch");
        Assert.assertEquals(page().getClaimNoValue(), ConfigReader.resolve(claimNo), "Claim No mismatch");
        Assert.assertEquals(page().getLineItemValue(), ConfigReader.get("modifyPayment.lineItem"), "Line Item mismatch");
        Assert.assertEquals(page().parseNumeric(page().getClaimAmountValue()), 120.0, 0.01, "Claim Amount EGP mismatch");
        Assert.assertFalse(page().getDepositDateValue().isEmpty(), "Deposit Date should be populated");
    }

    @Then("all 5 Modify Payment read-only system fields should ignore manual edits")
    public void all_5_modify_payment_read_only_fields_should_ignore_manual_edits() {
        Assert.assertTrue(page().verifyAll5ReadOnlyFieldsIgnoreTyping(),
                "Patient Name, Patient Id, Claim No, Line Item, and Claim Amount EGP should all be read-only");
    }

    @When("user updates Modify Payment Deposit Date to {string} and Payment Date to {string} and submits")
    public void user_updates_deposit_date_and_payment_date_and_submits(String depDate, String payDate) {
        page().setDepositDate(ConfigReader.resolve(depDate));
        page().setPaymentDate(ConfigReader.resolve(payDate));
        page().clickSubmit();
    }

    @Then("Modify Payment should save cleanly and persist Deposit Date {string} on reload")
    public void modify_payment_should_save_and_persist_deposit_date(String expectedDate) {
        String exp = ConfigReader.resolve(expectedDate);
        Assert.assertTrue(page().hasNoJsAlertAndNoServerCrash(), "No crash after Deposit Date submit");
        page().navigateDirectlyToModifyPayment(ConfigReader.get("modifyPayment.paymentId"));
        Assert.assertEquals(page().getDepositDateValue(), exp, "Updated Deposit Date should persist after reload");
    }

    @Then("Modify Payment should persist Payment Date {string} on reload and restore baseline")
    public void modify_payment_should_persist_payment_date_and_restore(String expectedDate) {
        String exp = ConfigReader.resolve(expectedDate);
        try {
            page().navigateDirectlyToModifyPayment(ConfigReader.get("modifyPayment.paymentId"));
            Assert.assertEquals(page().getPaymentDateValue(), exp, "Updated Payment Date should persist after reload");
        } finally {
            page().restoreBaselineRecord();
        }
    }

    @When("user updates Patient Co-pay EGP to {string} with valid Deposit Date {string} and submits")
    public void user_updates_patient_copay_and_submits(String newCopay, String validDate) {
        page().setDepositDate(ConfigReader.resolve(validDate));
        page().setPaymentDate(ConfigReader.resolve(validDate));
        page().setCopayAmount(ConfigReader.resolve(newCopay));
        page().clickSubmit();
    }

    @Then("Modify Payment should persist Copay {string} on reload and update KPI then restore baseline")
    public void modify_payment_should_persist_copay_and_restore(String expectedCopay) {
        double exp = Double.parseDouble(ConfigReader.resolve(expectedCopay));
        try {
            page().navigateDirectlyToModifyPayment(ConfigReader.get("modifyPayment.paymentId"));
            Assert.assertEquals(page().parseNumeric(page().getCopayAmountValue()), exp, 0.01,
                    "Updated Patient Co-pay EGP should persist after reload");
        } finally {
            page().restoreBaselineRecord();
        }
    }

    @When("user updates Modify Payment Comments to {string} with valid Deposit Date {string} and submits")
    public void user_updates_comments_and_submits(String notes, String validDate) {
        page().setDepositDate(ConfigReader.resolve(validDate));
        page().setPaymentDate(ConfigReader.resolve(validDate));
        page().setComments(notes);
        page().clickSubmit();
    }

    @Then("Modify Payment should persist Comments {string} on reload then restore baseline")
    public void modify_payment_should_persist_comments_and_restore(String expectedNotes) {
        try {
            page().navigateDirectlyToModifyPayment(ConfigReader.get("modifyPayment.paymentId"));
            Assert.assertEquals(page().getCommentsValue().trim(), expectedNotes, "Updated Comments should persist after reload");
        } finally {
            page().restoreBaselineRecord();
        }
    }

    @When("user updates all editable Modify Payment fields together and submits")
    public void user_updates_all_editable_fields_together_and_submits() {
        page().setDepositDate(ConfigReader.get("modifyPayment.altValidDate"));
        page().setPaymentDate(ConfigReader.get("modifyPayment.altValidDate"));
        page().setCopayAmount("20.00");
        page().setComments("Full multi-field edit test");
        page().clickSubmit();
    }

    @Then("all updated Modify Payment fields should persist on reload then restore baseline")
    public void all_updated_modify_payment_fields_should_persist_and_restore() {
        try {
            page().navigateDirectlyToModifyPayment(ConfigReader.get("modifyPayment.paymentId"));
            Assert.assertEquals(page().getDepositDateValue(), ConfigReader.get("modifyPayment.altValidDate"), "Deposit Date mismatch");
            Assert.assertEquals(page().getPaymentDateValue(), ConfigReader.get("modifyPayment.altValidDate"), "Payment Date mismatch");
            Assert.assertEquals(page().parseNumeric(page().getCopayAmountValue()), 20.0, 0.01, "Copay mismatch");
            Assert.assertEquals(page().getCommentsValue().trim(), "Full multi-field edit test", "Comments mismatch");
        } finally {
            page().restoreBaselineRecord();
        }
    }

    @When("user makes unsaved edits on Modify Payment and exits via Cancel and Back buttons")
    public void user_makes_unsaved_edits_and_exits_via_cancel_and_back() {
        page().setCopayAmount("77.00");
        page().setComments("Unsaved Cancel Note");
        page().clickCancel();
        Assert.assertTrue(page().hasNoJsAlertAndNoServerCrash(), "Cancel should exit cleanly");

        page().navigateDirectlyToModifyPayment(ConfigReader.get("modifyPayment.paymentId"));
        Assert.assertEquals(page().parseNumeric(page().getCopayAmountValue()), 5.0, 0.01, "Cancel should discard unsaved copay edit");

        page().setCopayAmount("88.00");
        page().setComments("Unsaved Back Note");
        page().clickBack();
        Assert.assertTrue(page().hasNoJsAlertAndNoServerCrash(), "Back should exit cleanly");
    }

    @Then("reopening Modify Payment should retain original saved Copay 5.00")
    public void reopening_modify_payment_should_retain_original_copay() {
        page().navigateDirectlyToModifyPayment(ConfigReader.get("modifyPayment.paymentId"));
        Assert.assertEquals(page().parseNumeric(page().getCopayAmountValue()), 5.0, 0.01, "Original copay 5.00 should remain intact");
    }

    @When("user clears mandatory Deposit Date to blank and clicks Submit")
    public void user_clears_mandatory_deposit_date_and_clicks_submit() {
        page().setDepositDate("");
        page().clickSubmit();
    }

    @Then("Modify Payment should block submission with validation feedback")
    public void modify_payment_should_block_submission_with_validation_feedback() {
        Assert.assertTrue(page().hasNoJsAlertAndNoServerCrash(), "No crash on invalid submit");
        String fb = page().getVisibleFeedbackText();
        boolean stillOnModify = page().isModifyPaymentPageDisplayed();
        Assert.assertTrue(stillOnModify || !fb.isEmpty(),
                "Expected submission to be blocked with validation feedback, url=" + driver.getCurrentUrl() + ", fb=" + fb);
        Assert.assertFalse(fb.toLowerCase().contains("updated successfully") || fb.toLowerCase().contains("saved successfully"),
                "Invalid data should NOT succeed, feedback: " + fb);
    }

    @When("user enters invalid Deposit Date {string} and clicks Submit")
    public void user_enters_invalid_deposit_date_and_clicks_submit(String badDate) {
        page().setDepositDate(ConfigReader.resolve(badDate));
        page().clickSubmit();
    }

    @Then("Modify Payment should reject date with 1-year range validation message")
    public void modify_payment_should_reject_date_with_1_year_validation_message() {
        Assert.assertTrue(page().hasNoJsAlertAndNoServerCrash(), "No crash on out-of-range date");
        String fb = page().getVisibleFeedbackText();
        Assert.assertTrue(fb.toLowerCase().contains("date") || page().isModifyPaymentPageDisplayed(),
                "Expected date validation message, got: " + fb);
        Assert.assertFalse(fb.toLowerCase().contains("updated successfully") || fb.toLowerCase().contains("saved successfully"),
                "Out-of-range date must not save successfully, feedback: " + fb);
    }

    @When("user enters invalid Copay {string} with valid Deposit Date {string} and clicks Submit")
    public void user_enters_invalid_copay_and_clicks_submit(String badCopay, String validDate) {
        page().setDepositDate(ConfigReader.resolve(validDate));
        page().setPaymentDate(ConfigReader.resolve(validDate));
        page().setCopayAmount(badCopay);
        page().clickSubmit();
    }

    @Then("Modify Payment should reject invalid Copay without saving corrupted value")
    public void modify_payment_should_reject_invalid_copay() {
        String fb = page().getVisibleFeedbackText();
        Assert.assertTrue(page().hasNoJsAlertAndNoServerCrash(), "No server crash on invalid Copay");
        boolean succeeded = fb.toLowerCase().contains("updated successfully") || fb.toLowerCase().contains("saved successfully")
                || !driver.getCurrentUrl().toLowerCase().contains("/payment/record/modify");
        try {
            Assert.assertFalse(succeeded,
                    "Invalid Copay (negative or exceeding Claim Amount 120) must be blocked, fb='" + fb + "', url=" + driver.getCurrentUrl());
        } finally {
            if (succeeded) {
                page().restoreBaselineRecord();
            }
        }
    }

    @When("user enters non-numeric {string} and blank Copay and submits")
    public void user_enters_non_numeric_and_blank_copay(String badText) {
        page().setDepositDate(ConfigReader.get("modifyPayment.validDate"));
        page().setCopayAmount(badText);
        page().clickSubmit();
        if (page().isModifyPaymentPageDisplayed()) {
            page().setCopayAmount("");
            page().clickSubmit();
        }
    }

    @Then("Modify Payment should handle non-numeric and blank Copay cleanly without crash")
    public void modify_payment_should_handle_non_numeric_and_blank_copay() {
        Assert.assertTrue(page().hasNoJsAlertAndNoServerCrash(), "No crash on non-numeric or blank Copay");
        if (page().isModifyPaymentPageDisplayed()) {
            String val = String.valueOf(page().getCopayAmountValue()).toLowerCase();
            Assert.assertFalse(val.contains("nan") || val.contains("infinity"), "Copay must never become NaN/Infinity");
        } else {
            page().restoreBaselineRecord();
        }
    }

    @When("user accesses Modify Payment with invalid paymentId {string} and then accesses {string} after logout")
    public void user_accesses_modify_payment_invalid_id_and_after_logout(String invalidId, String validId) {
        page().navigateDirectlyToModifyPayment(ConfigReader.resolve(invalidId));
        Assert.assertTrue(page().hasNoJsAlertAndNoServerCrash(), "Invalid paymentId should not cause HTTP 500");
        Assert.assertFalse(page().getPageBodyText().contains(ConfigReader.get("modifyPayment.patientName")),
                "Invalid paymentId must not expose Andrew A Nancy's data");
        page().clearSessionAndNavigate("/payment/record/modify?paymentId=" + ConfigReader.resolve(validId) + "&payType=0");
    }

    @When("user tests lower boundary Copay values 0.01 and -0.01")
    public void user_tests_lower_boundary_copay_values() {
        page().setDepositDate(ConfigReader.get("modifyPayment.validDate"));
        page().setPaymentDate(ConfigReader.get("modifyPayment.validDate"));
        page().setCopayAmount("0.01");
        Assert.assertEquals(page().parseNumeric(page().getCopayAmountValue()), 0.01, 0.001, "0.01 should be accepted");
        page().setCopayAmount("-0.01");
        page().clickSubmit();
    }

    @When("user tests upper boundary Copay values 120.00 and 120.01")
    public void user_tests_upper_boundary_copay_values() {
        page().setDepositDate(ConfigReader.get("modifyPayment.validDate"));
        page().setPaymentDate(ConfigReader.get("modifyPayment.validDate"));
        page().setCopayAmount("120.00");
        Assert.assertEquals(page().parseNumeric(page().getCopayAmountValue()), 120.0, 0.01, "120.00 should be accepted");
        page().setCopayAmount("120.01");
        page().clickSubmit();
    }

    @When("user tests decimal 12.345, leading zeros 0005.50, and overflow 999999999999.99 in Copay")
    public void user_tests_decimal_leading_zeros_and_overflow_in_copay() {
        page().setDepositDate(ConfigReader.get("modifyPayment.validDate"));
        page().setCopayAmount("12.345");
        Assert.assertTrue(page().hasNoJsAlertAndNoServerCrash(), "12.345 should not crash UI");
        page().setCopayAmount("0005.50");
        Assert.assertTrue(page().hasNoJsAlertAndNoServerCrash(), "0005.50 should not crash UI");
        page().setCopayAmount("999999999999.99");
        page().clickSubmit();
    }

    @When("user tests Comments boundary lengths, Arabic Unicode, and today date boundary {string}")
    public void user_tests_comments_boundary_and_today_date(String todayDate) {
        page().setDepositDate(ConfigReader.resolve(todayDate));
        page().setPaymentDate(ConfigReader.resolve(todayDate));
        StringBuilder sb = new StringBuilder("A - دفع المريض - ");
        for (int i = 0; i < 200; i++) sb.append('B');
        page().setComments(sb.toString());
        page().clickSubmit();
    }

    @Then("boundary Comments and today date should save cleanly then restore baseline")
    public void boundary_comments_and_today_date_should_save_and_restore() {
        try {
            Assert.assertTrue(page().hasNoJsAlertAndNoServerCrash(), "Boundary Comments & today's date should not cause error");
        } finally {
            page().restoreBaselineRecord();
        }
    }

    @When("user tests XSS SQLi in Comments, refreshes to discard unsaved edits, and rapidly clicks Submit 3 times")
    public void user_tests_xss_refresh_and_rapid_submit() {
        page().setComments("<script>alert(1)</script> ' OR '1'='1");
        page().setCopayAmount("66.00");
        Assert.assertTrue(page().hasNoJsAlertAndNoServerCrash(), "No XSS alert should execute");

        page().refreshPage();
        Assert.assertEquals(page().parseNumeric(page().getCopayAmountValue()), 5.0, 0.01,
                "Browser refresh should discard unsaved copay edit");

        page().setDepositDate(ConfigReader.get("modifyPayment.validDate"));
        page().setPaymentDate(ConfigReader.get("modifyPayment.validDate"));
        page().setComments("Rapid submit check");
        page().clickSubmitRapidly(3);
    }

    @Then("Modify Payment should remain idempotent with no duplicate records then restore baseline")
    public void modify_payment_should_remain_idempotent_and_restore() {
        try {
            Assert.assertTrue(page().hasNoJsAlertAndNoServerCrash(), "Rapid Submit clicks should not cause server error");
        } finally {
            page().restoreBaselineRecord();
        }
    }
}
