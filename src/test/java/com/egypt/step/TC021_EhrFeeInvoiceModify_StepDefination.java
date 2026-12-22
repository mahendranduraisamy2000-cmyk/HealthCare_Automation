package com.egypt.step;

import java.util.Arrays;
import java.util.List;

import org.testng.Assert;

import com.egypt.page.EhrFeeInvoiceModifyPage;
import com.egypt.utills.BaseClass;
import com.egypt.utills.ConfigReader;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

public class TC021_EhrFeeInvoiceModify_StepDefination extends BaseClass {

    private EhrFeeInvoiceModifyPage eflPage;

    private EhrFeeInvoiceModifyPage page() {
        if (eflPage == null) {
            eflPage = new EhrFeeInvoiceModifyPage(driver);
        }
        return eflPage;
    }

    // ============================================================
    // PART 1: EHR FEE LIST STEPS (EFL001 - EFL012)
    // ============================================================

    @Given("user navigates to EHR Fee List page")
    public void user_navigates_to_ehr_fee_list_page() {
        eflPage = new EhrFeeInvoiceModifyPage(driver);
        eflPage.navigateToEhrFeeListPage();
    }

    @Then("EHR Fee List page should display default filters, buttons, and 5 table columns")
    public void ehr_fee_list_page_should_display_default_filters_buttons_and_5_table_columns() {
        Assert.assertTrue(page().isEhrFeeListPageDisplayed(), "EHR Fee List heading should be visible");
        Assert.assertTrue(page().areListControlsVisible(), "All EHR Fee List filter controls should be visible");
        Assert.assertFalse(page().getListFromDateValue().isEmpty(), "Default From Date should be populated");
        Assert.assertFalse(page().getListToDateValue().isEmpty(), "Default To Date should be populated");

        List<String> headers = page().getListTableHeaders();
        for (String expected : Arrays.asList("INVOICE ID", "INVOICE DATE", "PATIENT NAME", "PAYMENT STATUS", "ACTION")) {
            boolean found = headers.stream().anyMatch(h -> h.contains(expected));
            Assert.assertTrue(found, "Expected column '" + expected + "' in EHR Fee List table, got: " + headers);
        }
    }

    @When("user enters EHR Fee List Invoice Id {string}")
    public void user_enters_ehr_fee_list_invoice_id(String id) {
        page().enterListInvoiceId(ConfigReader.resolve(id));
    }

    @When("user enters EHR Fee List From Date {string} and To Date {string}")
    public void user_enters_ehr_fee_list_from_date_and_to_date(String fromDate, String toDate) {
        page().enterListDates(ConfigReader.resolve(fromDate), ConfigReader.resolve(toDate));
    }

    @When("user selects EHR Fee List Payment Status {string}")
    public void user_selects_ehr_fee_list_payment_status(String status) {
        page().selectListPaymentStatus(status);
    }

    @When("user clicks EHR Fee List Search Invoice button")
    public void user_clicks_ehr_fee_list_search_invoice_button() {
        page().clickListSearchInvoice();
    }

    @When("user clicks EHR Fee List Search Invoice button rapidly {int} times")
    public void user_clicks_ehr_fee_list_search_invoice_button_rapidly_times(int times) {
        page().clickListSearchRapidly(times);
    }

    @When("user clicks EHR Fee List Cancel button")
    public void user_clicks_ehr_fee_list_cancel_button() {
        page().clickListCancel();
    }

    @When("user clicks View button for EHR Fee Invoice {string}")
    public void user_clicks_view_button_for_ehr_fee_invoice(String invoiceId) {
        page().clickViewForInvoice(ConfigReader.resolve(invoiceId));
    }

    @When("user clears session and navigates directly to EHR Fee List URL")
    public void user_clears_session_and_navigates_directly_to_ehr_fee_list_url() {
        page().clearSessionAndNavigate("/reports/ehr-fee-list");
    }

    @Then("EHR Fee List results should display Invoice {string} for {string}")
    public void ehr_fee_list_results_should_display_invoice_for(String invoiceId, String patientName) {
        String id = ConfigReader.resolve(invoiceId);
        String name = ConfigReader.resolve(patientName);
        List<String> rows = page().getListRowTexts();
        Assert.assertFalse(rows.isEmpty(), "Expected at least 1 row for Invoice " + id);
        boolean found = rows.stream().anyMatch(r -> r.contains(id) && r.contains(name));
        Assert.assertTrue(found, "Expected row with Invoice '" + id + "' and '" + name + "', got: " + rows);
    }

    @Then("EHR Fee List results should contain only {string} status rows")
    public void ehr_fee_list_results_should_contain_only_status_rows(String expectedStatus) {
        List<String> rows = page().getListRowTexts();
        Assert.assertFalse(rows.isEmpty(), "Expected at least 1 matching row for status: " + expectedStatus);
        for (String row : rows) {
            Assert.assertTrue(row.toLowerCase().contains(expectedStatus.toLowerCase()),
                    "Row did not match status '" + expectedStatus + "': " + row);
        }
    }

    @Then("EHR Fee List should cycle through All, Paid, and Not Paid Payment Status options cleanly")
    public void ehr_fee_list_should_cycle_through_payment_status_options_cleanly() {
        for (String status : Arrays.asList("Paid", "Not Paid", "All")) {
            page().selectListPaymentStatus(status);
            page().clickListSearchInvoice();
            Assert.assertTrue(page().hasNoJsAlertAndNoServerCrash(), "No error when filtering by status: " + status);
        }
        Assert.assertFalse(page().getListRowTexts().isEmpty(), "All status should display invoices in range");
    }

    @Then("EHR Fee List Invoice Id filter should be cleared cleanly")
    public void ehr_fee_list_invoice_id_filter_should_be_cleared_cleanly() {
        Assert.assertTrue(page().hasNoJsAlertAndNoServerCrash(), "No crash after clicking Cancel");
        Assert.assertTrue(page().getListInvoiceIdValue().isEmpty(), "Invoice Id filter should be cleared on Cancel");
    }

    @Then("EHR Fee List should display zero matching records without error")
    public void ehr_fee_list_should_display_zero_matching_records_without_error() {
        Assert.assertTrue(page().hasNoJsAlertAndNoServerCrash(), "No JS alert or HTTP 500 error");
        Assert.assertTrue(page().isListEmpty(),
                "Expected empty EHR Fee List table, but found rows: " + page().getListRowTexts());
    }

    @Then("EHR Fee List should reject inverted date range or return zero records")
    public void ehr_fee_list_should_reject_inverted_date_range_or_return_zero_records() {
        Assert.assertTrue(page().hasNoJsAlertAndNoServerCrash(), "No server crash on inverted dates");
        String fb = page().getVisibleFeedbackText();
        Assert.assertTrue(!fb.isEmpty() || page().isListEmpty(),
                "Expected validation error or empty rows for From Date > To Date, got: " + page().getListRowTexts());
    }

    @Then("EHR Fee List should handle unsafe input and rapid clicks cleanly")
    public void ehr_fee_list_should_handle_unsafe_input_and_rapid_clicks_cleanly() {
        Assert.assertTrue(page().hasNoJsAlertAndNoServerCrash(), "No JS alert or HTTP 500 error");
        Assert.assertTrue(page().isListEmpty(),
                "Unsafe payload should not expose invoice rows: " + page().getListRowTexts());
    }

    @Then("EHR Fee unauthorized access should redirect to Login page")
    public void ehr_fee_unauthorized_access_should_redirect_to_login_page() {
        Assert.assertTrue(page().isOnLoginPage(),
                "Expected redirect to Login page, current URL: " + driver.getCurrentUrl());
    }

    // ============================================================
    // PART 2: MODIFY INVOICE DETAILS (#1000817509 - Hesham Abbas)
    // ============================================================

    @Given("user opens EHR Fee Invoice Details for {string}")
    public void user_opens_ehr_fee_invoice_details_for(String invoiceId) {
        eflPage = new EhrFeeInvoiceModifyPage(driver);
        eflPage.openInvoiceDetailsFromList(
                ConfigReader.resolve(invoiceId),
                ConfigReader.get("ehrFeeInvoice.fromDate"),
                ConfigReader.get("ehrFeeInvoice.toDate"));
    }

    @Then("Invoice Details page should display Invoice {string} for {string} with EHR001 and 30.00 balance")
    public void invoice_details_page_should_display_invoice_for_with_ehr001_and_balance(String invoiceId, String patientName) {
        String id = ConfigReader.resolve(invoiceId);
        String name = ConfigReader.resolve(patientName);
        Assert.assertTrue(page().isInvoiceDetailsPageDisplayed(), "Invoice Details page should be open");

        String body = page().getPageBodyText();
        Assert.assertTrue(body.contains(id), "Expected Invoice No " + id);
        Assert.assertTrue(body.contains(name), "Expected Patient Name " + name);
        Assert.assertTrue(body.contains(ConfigReader.get("ehrFeeInvoice.patientId")), "Expected Patient ID");
        Assert.assertTrue(body.contains(ConfigReader.get("ehrFeeInvoice.insurance")), "Expected Insurance Hama Life Silver");
        Assert.assertTrue(body.contains(ConfigReader.get("ehrFeeInvoice.serviceCode")), "Expected Service Code EHR001");
        Assert.assertEquals(page().parseNumeric(page().getBalanceDueValue()), 30.0, 0.01, "Expected Balance Due 30.00");
    }

    @Then("all 8 Invoice Details Financial Summary fields should be disabled and read-only")
    public void all_8_invoice_details_financial_summary_fields_should_be_disabled_and_read_only() {
        Assert.assertTrue(page().getDisabledSummaryInputCount() >= 8, "Expected 8 disabled financial summary fields");
        Assert.assertTrue(page().verifyAllSummaryFieldsDisabled(), "All Financial Summary fields should be disabled");
    }

    @When("user updates line-item DISCOUNT percent to {string} and saves Invoice Details")
    public void user_updates_line_item_discount_percent_to_and_saves_invoice_details(String pct) {
        page().setLineDiscountPercent(pct);
        page().clickSaveInvoice();
    }

    @Then("Invoice Details should show Total Discount {string} and Balance Due {string}, persist on reload, then restore zero")
    public void invoice_details_should_show_totals_persist_on_reload_then_restore_zero(String expDisc, String expBal) {
        double expectedDiscount = Double.parseDouble(expDisc);
        double expectedBalance = Double.parseDouble(expBal);
        try {
            Assert.assertEquals(page().parseNumeric(page().getTotalDiscountValue()), expectedDiscount, 0.05,
                    "Total Discount mismatch before reload");
            Assert.assertEquals(page().parseNumeric(page().getBalanceDueValue()), expectedBalance, 0.05,
                    "Balance Due mismatch before reload");

            page().refreshPage();
            Assert.assertEquals(page().parseNumeric(page().getTotalDiscountValue()), expectedDiscount, 0.05,
                    "Total Discount should persist after reload");
            Assert.assertEquals(page().parseNumeric(page().getBalanceDueValue()), expectedBalance, 0.05,
                    "Balance Due should persist after reload");
        } finally {
            page().restoreZeroDiscountAndSave();
        }
    }

    @When("user updates line-item DISCOUNT AMT to {string} and saves Invoice Details")
    public void user_updates_line_item_discount_amt_to_and_saves_invoice_details(String amt) {
        page().setLineDiscountAmount(amt);
        page().clickSaveInvoice();
    }

    @When("user applies invoice-level Percentage discount {string} and saves Invoice Details")
    public void user_applies_invoice_level_percentage_discount_and_saves(String pct) {
        page().selectDiscountByPercentage();
        page().setInvoiceLevelDiscountInput(pct);
        page().clickApplyDiscount();
        page().clickSaveInvoice();
    }

    @When("user applies invoice-level Amount discount {string} and saves Invoice Details")
    public void user_applies_invoice_level_amount_discount_and_saves(String amt) {
        page().selectDiscountByAmount();
        page().setInvoiceLevelDiscountInput(amt);
        page().clickApplyDiscount();
        page().clickSaveInvoice();
    }

    @When("user applies Percentage discount {string} and then switches to Amount discount {string}")
    public void user_applies_percentage_discount_and_then_switches_to_amount_discount(String pct, String amt) {
        page().selectDiscountByPercentage();
        page().setInvoiceLevelDiscountInput(pct);
        page().clickApplyDiscount();

        page().selectDiscountByAmount();
        page().setInvoiceLevelDiscountInput(amt);
        page().clickApplyDiscount();
    }

    @Then("Invoice Details should replace discount cleanly with Total Discount {string} and Balance Due {string}")
    public void invoice_details_should_replace_discount_cleanly(String expDisc, String expBal) {
        Assert.assertEquals(page().parseNumeric(page().getTotalDiscountValue()), Double.parseDouble(expDisc), 0.05,
                "Switching discount mode should replace previous discount without stacking");
        Assert.assertEquals(page().parseNumeric(page().getBalanceDueValue()), Double.parseDouble(expBal), 0.05,
                "Balance Due should reflect replaced discount cleanly");
    }

    @When("user applies {string} percent discount, saves, resets discount to 0, and saves again")
    public void user_applies_percent_discount_saves_resets_to_zero_and_saves(String pct) {
        page().selectDiscountByPercentage();
        page().setInvoiceLevelDiscountInput(pct);
        page().clickApplyDiscount();
        page().clickSaveInvoice();

        page().setInvoiceLevelDiscountInput("0");
        page().clickApplyDiscount();
        page().clickSaveInvoice();
    }

    @Then("reloading Invoice Details should restore Total Discount 0 and Balance Due 30.00")
    public void reloading_invoice_details_should_restore_zero_and_30() {
        try {
            page().refreshPage();
            Assert.assertEquals(page().parseNumeric(page().getTotalDiscountValue()), 0.0, 0.01, "Total Discount should reset to 0");
            Assert.assertEquals(page().parseNumeric(page().getBalanceDueValue()), 30.0, 0.01, "Balance Due should restore to 30.00");
        } finally {
            page().restoreZeroDiscountAndSave();
        }
    }

    @Then("Save, Print Invoice, Submit Claim, Make Payment, Cancel, and Back buttons should all be visible and enabled")
    public void all_invoice_details_action_buttons_should_be_visible_and_enabled() {
        Assert.assertTrue(page().areActionButtonsReady(), "All Invoice Details action buttons should be visible and enabled");
    }

    @When("user enters unsaved discount {string} and exits via Cancel and Back buttons")
    public void user_enters_unsaved_discount_and_exits_via_cancel_and_back(String pct) {
        page().setLineDiscountPercent(pct);
        page().clickDetailsCancel();
        Assert.assertTrue(page().hasNoJsAlertAndNoServerCrash(), "Cancel should exit cleanly");

        page().navigateDirectlyToInvoiceDetails(ConfigReader.get("ehrFeeInvoice.invoiceId"));
        Assert.assertEquals(page().parseNumeric(page().getTotalDiscountValue()), 0.0, 0.01,
                "Unsaved edit should be discarded after Cancel");

        page().setLineDiscountPercent(pct);
        page().clickDetailsBack();
        Assert.assertTrue(page().hasNoJsAlertAndNoServerCrash(), "Back should exit cleanly");
    }

    @Then("reopening Invoice {string} should retain original 0 discount and 30.00 balance")
    public void reopening_invoice_should_retain_original_values(String invoiceId) {
        page().navigateDirectlyToInvoiceDetails(ConfigReader.resolve(invoiceId));
        Assert.assertEquals(page().parseNumeric(page().getTotalDiscountValue()), 0.0, 0.01, "Total Discount should remain 0");
        Assert.assertEquals(page().parseNumeric(page().getBalanceDueValue()), 30.0, 0.01, "Balance Due should remain 30.00");
    }

    @When("user enters negative Percentage discount {string} and clicks Apply")
    public void user_enters_negative_percentage_discount_and_clicks_apply(String negPct) {
        page().selectDiscountByPercentage();
        page().setInvoiceLevelDiscountInput(negPct);
        page().clickApplyDiscount();
    }

    @When("user enters negative Amount discount {string} and clicks Apply")
    public void user_enters_negative_amount_discount_and_clicks_apply(String negAmt) {
        page().selectDiscountByAmount();
        page().setInvoiceLevelDiscountInput(negAmt);
        page().clickApplyDiscount();
    }

    @Then("Invoice Details should reject negative discount and never inflate Balance Due above 30.00")
    public void invoice_details_should_reject_negative_discount() {
        double bal = page().parseNumeric(page().getBalanceDueValue());
        double disc = page().parseNumeric(page().getTotalDiscountValue());
        Assert.assertTrue(page().hasNoJsAlertAndNoServerCrash(), "No crash on negative discount");
        Assert.assertTrue(disc >= 0.0 && bal <= 30.01,
                "Negative discount must be rejected; got Total Discount=" + disc + ", Balance Due=" + bal);
    }

    @When("user enters over-100 Percentage discount {string} and clicks Apply")
    public void user_enters_over_100_percentage_discount_and_clicks_apply(String pct) {
        page().selectDiscountByPercentage();
        page().setInvoiceLevelDiscountInput(pct);
        page().clickApplyDiscount();
    }

    @When("user enters over-total Amount discount {string} and clicks Apply")
    public void user_enters_over_total_amount_discount_and_clicks_apply(String amt) {
        page().selectDiscountByAmount();
        page().setInvoiceLevelDiscountInput(amt);
        page().clickApplyDiscount();
    }

    @Then("Invoice Details should reject excessive discount and never produce negative Balance Due")
    public void invoice_details_should_reject_excessive_discount() {
        double bal = page().parseNumeric(page().getBalanceDueValue());
        double disc = page().parseNumeric(page().getTotalDiscountValue());
        Assert.assertTrue(page().hasNoJsAlertAndNoServerCrash(), "No crash on excessive discount");
        Assert.assertTrue(bal >= 0.0 && disc <= 30.01,
                "Excessive discount must not produce negative Balance Due; got Total Discount=" + disc + ", Balance Due=" + bal);
    }

    @When("user enters non-numeric {string} and blank values into Invoice Details discount inputs")
    public void user_enters_non_numeric_and_blank_values(String badText) {
        page().selectDiscountByPercentage();
        page().setInvoiceLevelDiscountInput(badText);
        page().clickApplyDiscount();
        page().setLineDiscountPercent("");
        page().setInvoiceLevelDiscountInput("");
        page().clickApplyDiscount();
    }

    @Then("Invoice Details should remain free of NaN or Infinity and avoid server crash")
    public void invoice_details_should_remain_free_of_nan_or_infinity() {
        Assert.assertTrue(page().hasNoJsAlertAndNoServerCrash(), "No crash on non-numeric/blank discount");
        Assert.assertTrue(page().hasNoNaNOrInfinityInSummary(), "Financial Summary must not contain NaN or Infinity");
    }

    @When("user edits line-item NET AMOUNT directly to {string}")
    public void user_edits_line_item_net_amount_directly_to(String badNet) {
        page().setLineNetAmount(badNet);
    }

    @Then("Invoice Details should prevent negative or out-of-range NET AMOUNT balance")
    public void invoice_details_should_prevent_negative_net_amount() {
        double net = page().parseNumeric(page().getLineNetAmountValue());
        double bal = page().parseNumeric(page().getBalanceDueValue());
        Assert.assertTrue(page().hasNoJsAlertAndNoServerCrash(), "No crash on invalid NET AMOUNT");
        Assert.assertTrue(net >= 0.0 && net <= 30.01 && bal >= 0.0 && bal <= 30.01,
                "Invalid NET AMOUNT must be constrained to [0, 30.00]; got Net=" + net + ", Balance Due=" + bal);
    }

    @When("user accesses Invoice Details with invalid ID {string} and then accesses {string} after logout")
    public void user_accesses_invoice_details_with_invalid_id_and_after_logout(String invalidId, String validId) {
        page().navigateDirectlyToInvoiceDetails(ConfigReader.resolve(invalidId));
        Assert.assertTrue(page().hasNoJsAlertAndNoServerCrash(), "Invalid invoiceId should not trigger HTTP 500");
        Assert.assertFalse(page().getPageBodyText().contains(ConfigReader.get("ehrFeeInvoice.patientName")),
                "Invalid invoiceId must not expose Hesham Abbas invoice data");
        page().clearSessionAndNavigate("/superbill/invoice-billing?claimid=" + ConfigReader.resolve(validId));
    }

    @When("user verifies exact boundary discounts 0, 100 percent and 30.00 EGP amount")
    public void user_verifies_exact_boundary_discounts() {
        page().selectDiscountByPercentage();
        page().setInvoiceLevelDiscountInput("100");
        page().clickApplyDiscount();
        Assert.assertEquals(page().parseNumeric(page().getBalanceDueValue()), 0.0, 0.01, "100% discount should yield 0.00 balance");

        page().selectDiscountByAmount();
        page().setInvoiceLevelDiscountInput("30");
        page().clickApplyDiscount();
        Assert.assertEquals(page().parseNumeric(page().getBalanceDueValue()), 0.0, 0.01, "30.00 EGP discount should yield 0.00 balance");

        page().setInvoiceLevelDiscountInput("0");
        page().clickApplyDiscount();
        Assert.assertEquals(page().parseNumeric(page().getBalanceDueValue()), 30.0, 0.01, "0 discount should restore 30.00 balance");
    }

    @Then("boundary discount calculations should remain accurate without overflow")
    public void boundary_discount_calculations_should_remain_accurate() {
        Assert.assertTrue(page().hasNoNaNOrInfinityInSummary(), "No NaN/Infinity on boundary calculations");
        Assert.assertTrue(page().hasNoJsAlertAndNoServerCrash(), "No crash on boundary discount values");
    }

    @When("user tests multi-decimal 33.333 percent, 10.555 EGP, leading zeros 00010, and numeric overflow")
    public void user_tests_multi_decimal_leading_zeros_and_overflow() {
        page().selectDiscountByPercentage();
        page().setInvoiceLevelDiscountInput("33.333");
        page().clickApplyDiscount();
        Assert.assertTrue(page().hasNoNaNOrInfinityInSummary(), "33.333% should calculate cleanly");

        page().selectDiscountByAmount();
        page().setInvoiceLevelDiscountInput("10.555");
        page().clickApplyDiscount();
        Assert.assertTrue(page().hasNoNaNOrInfinityInSummary(), "10.555 EGP should calculate cleanly");

        page().setInvoiceLevelDiscountInput("00010");
        page().clickApplyDiscount();
        Assert.assertEquals(page().parseNumeric(page().getTotalDiscountValue()), 10.0, 0.05, "00010 should parse cleanly as 10");

        page().setInvoiceLevelDiscountInput("999999999999");
        page().clickApplyDiscount();
    }

    @Then("precision and overflow discount inputs should be handled safely")
    public void precision_and_overflow_inputs_should_be_handled_safely() {
        Assert.assertTrue(page().hasNoJsAlertAndNoServerCrash(), "No server/UI crash on overflow input");
        Assert.assertTrue(page().hasNoNaNOrInfinityInSummary(), "No NaN/Infinity after overflow input");
        double bal = page().parseNumeric(page().getBalanceDueValue());
        Assert.assertTrue(bal >= 0.0, "Overflow discount must not produce negative Balance Due; got: " + bal);
    }

    @When("user tests XSS SQLi payloads, refreshes page to discard unsaved edits, and rapidly clicks Apply and Save 3 times")
    public void user_tests_security_refresh_and_rapid_clicks() {
        page().setInvoiceLevelDiscountInput("<script>alert(1)</script>");
        page().clickApplyDiscount();
        page().setLineDiscountPercent("' OR '1'='1");
        Assert.assertTrue(page().hasNoJsAlertAndNoServerCrash(), "No JS alert or crash on XSS/SQLi payloads");

        page().setLineDiscountPercent("15");
        page().refreshPage();
        Assert.assertEquals(page().parseNumeric(page().getTotalDiscountValue()), 0.0, 0.01,
                "Browser refresh should discard unsaved discount edits");

        page().selectDiscountByPercentage();
        page().setInvoiceLevelDiscountInput("10");
        page().clickApplyRapidly(3);
        Assert.assertEquals(page().parseNumeric(page().getTotalDiscountValue()), 3.0, 0.05,
                "Rapid Apply clicks should not stack discount multiple times");
        page().clickSaveRapidly(3);
    }

    @Then("Invoice Details should stay idempotent after rapid saves and restore zero cleanly")
    public void invoice_details_should_stay_idempotent_and_restore_zero() {
        try {
            Assert.assertTrue(page().hasNoJsAlertAndNoServerCrash(), "Rapid Save clicks should not cause server error");
            page().refreshPage();
            Assert.assertEquals(page().parseNumeric(page().getTotalDiscountValue()), 3.0, 0.05,
                    "Saved discount should be idempotent (3.00 EGP)");
        } finally {
            page().restoreZeroDiscountAndSave();
        }
    }
}
