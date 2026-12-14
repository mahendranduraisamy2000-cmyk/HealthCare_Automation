package com.egypt.step;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.openqa.selenium.WebDriver;
import org.testng.Assert;

import com.egypt.page.CopayPage;
import com.egypt.utills.BaseClass;
import com.egypt.utills.TestDataGenerator;

import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.qameta.allure.Allure;
import net.datafaker.Faker;

/**
 * Cucumber Step Definitions for the Billing Details -> Patient Pay / CoPay
 * module ({@code TC017_Copay.feature}).
 *
 * <p>Uses {@link CopayPage}, ThreadLocal-safe {@link BaseClass#getDriver()},
 * TestNG assertions, and Allure reporting via {@code AllureCucumber7Jvm} and
 * {@code Hooks.screenshotOnFailure}.</p>
 */
public class TC017_CopaySteps extends BaseClass {

    private static final Faker FAKER = new Faker(Locale.ENGLISH);
    private static final Pattern PATIENT_ID_PATTERN = Pattern.compile("(?i)patient\\s*id\\s*[:#]?\\s*(\\d{6,})");

    private CopayPage copayPage;

    // Scenario-scoped state
    private boolean copaySubmitSucceeded;
    private String amountPaidBeforeSubmit;
    private String enteredFileRefNo;
    private String enteredRemarks;

    // Double-submit & browser back state (@CP025)
    private boolean doubleSubmitButtonLocked;
    private boolean doubleSubmitFirstOutcomeSucceeded;
    private int successNoticeCountAfterDoubleSubmit;
    private String urlAfterSubmit;
    private String urlAfterBrowserBack;
    private String staleAmountAfterBack;
    private String staleFileRefAfterBack;
    private String toastAfterBack;
    private boolean serverErrorAfterDoubleSubmitOrBack;

    // Duplicate NID-only state (@CP056)
    private String secondAttemptUsername;
    private String secondAttemptEmail;

    // New Patient Demographics scenario state (@CP054)
    private String registeredFirstName;
    private String registeredLastName;
    private String registeredNationalId;
    private String registeredAddress1;
    private String registeredCity;
    private String registeredMobile;
    private String registeredEmail;
    private String registeredUsername;
    private String registeredPatientId;
    private boolean patientRegistrationSucceeded;

    private WebDriver activeDriver() {
        WebDriver current = getDriver();
        return current != null ? current : driver;
    }

    private CopayPage page() {
        if (copayPage == null) {
            copayPage = new CopayPage(activeDriver());
        }
        return copayPage;
    }

    private void ensureCreateCopayDropdownContextSelected() {
        if (page().getSelectedPhysicianText().isEmpty()) {
            page().selectFirstAvailablePhysician();
        }
        if (page().getSelectedInsuranceText().isEmpty()) {
            page().selectFirstAvailableInsurance();
        }
        if (page().getSelectedLocationText().isEmpty()) {
            page().selectFirstAvailableLocation();
        }
    }

    // ==================== Navigation & Select Patient ====================

    @When("User navigates to Billing Details Patient Pay CoPay page")
    public void user_navigates_to_billing_details_patient_pay_copay_page() {
        copayPage = new CopayPage(activeDriver());
        copayPage.navigateToPatientPayCopay();
        Assert.assertTrue(copayPage.isSelectPatientPageLoaded(),
                "Patient Pay / CoPay Select Patient page did not load. Current URL: " + getApplnUrl());
    }

    @When("User runs a wildcard search on Copay Select Patient page")
    public void user_runs_a_wildcard_search_on_copay_select_patient_page() {
        page().clickSearch();
        Assert.assertTrue(page().getSearchResultRowCount() > 0,
                "Expected wildcard search on Copay Select Patient page to return at least one patient row.");
    }

    @When("User selects Copay patient ID {string} from search results")
    public void user_selects_copay_patient_id_from_search_results(String patientId) {
        if (!page().isPatientPresentInResults(patientId)) {
            // If pagination places the target patient past page 1 of wildcard results, filter by exact ID
            page().searchPatientById(patientId);
        }
        Assert.assertTrue(page().isPatientPresentInResults(patientId),
                "Patient ID '" + patientId + "' was not found in Copay Select Patient results. Visible IDs: "
                        + page().getSearchResultPatientIds());
        page().selectPatientById(patientId);
    }

    @When("User searches Copay Select Patient by exact Patient ID {string}")
    public void user_searches_copay_select_patient_by_exact_patient_id(String patientId) {
        page().searchPatientById(patientId);
    }

    @Then("Copay Select Patient results table should display patient ID {string}")
    public void copay_select_patient_results_table_should_display_patient_id(String patientId) {
        Assert.assertTrue(page().getSearchResultRowCount() >= 1,
                "Expected at least one result row when searching for Patient ID '" + patientId + "'.");
        Assert.assertTrue(page().isPatientPresentInResults(patientId),
                "Expected Patient ID '" + patientId + "' in results table, but found IDs: "
                        + page().getSearchResultPatientIds());
    }

    @Then("Copay Select Patient should render a clean empty state without errors for {string}")
    public void copay_select_patient_should_render_a_clean_empty_state_without_errors_for(String query) {
        int rowCount = page().getSearchResultRowCount();
        int selectButtonCount = page().getVisibleRowSelectButtonCount();
        boolean emptyState = page().isEmptySearchResultsDisplayed();
        List<String> inlineErrors = page().getVisibleFormValidationErrors();
        String toast = page().getVisibleToastTextNow();
        boolean serverError = page().isServerErrorText(toast, inlineErrors);

        Allure.addAttachment("Copay Negative Search Diagnostics (" + query + ")",
                "Query=" + query
                        + "\nRowCount=" + rowCount
                        + "\nVisibleSelectButtons=" + selectButtonCount
                        + "\nEmptyStateDisplayed=" + emptyState
                        + "\nServerErrorDisplayed=" + serverError
                        + "\nInlineErrors=" + inlineErrors
                        + "\nToast='" + toast + "'"
                        + "\nURL=" + getApplnUrl());

        Assert.assertFalse(serverError,
                "Unexpected server/500 error displayed when searching Select Patient for '" + query
                        + "'. Toast='" + toast + "', Errors=" + inlineErrors);
        Assert.assertEquals(rowCount, 0,
                "Expected 0 patient rows for invalid/non-existent query '" + query + "', but found " + rowCount + ".");
        Assert.assertEquals(selectButtonCount, 0,
                "Expected no Select action buttons when query '" + query + "' returns no patients.");
        Assert.assertTrue(emptyState || !inlineErrors.isEmpty(),
                "Expected clean empty-results state or inline field validation for query '" + query + "'.");
        Assert.assertTrue(page().isSelectPatientPageLoaded() && !page().isCreateCopayPageLoaded(),
                "Expected user to remain on Copay Select Patient without entering Create Copay for query '" + query + "'.");
    }

    @When("User searches and selects Copay patient ID {string}")
    public void user_searches_and_selects_copay_patient_id(String patientId) {
        page().searchPatientById(patientId);
        Assert.assertTrue(page().isPatientPresentInResults(patientId),
                "Patient ID '" + patientId + "' was not found in Copay Select Patient results.");
        page().selectPatientById(patientId);
        Assert.assertTrue(page().isCreateCopayPageLoaded(),
                "Create Copay page did not open after selecting Patient ID '" + patientId + "'.");
    }

    // ==================== Select Patient: Clear & Radio Reset (@CP019) ====================

    @When("User enters Copay Select Patient ID {string} and selects search mode {string}")
    public void user_enters_copay_select_patient_id_and_selects_search_mode(String patientId, String searchMode) {
        page().enterPatientId(patientId);
        page().selectSearchBy(searchMode);
        Assert.assertEquals(page().getPatientIdValue(), patientId,
                "Patient ID input did not retain '" + patientId + "'.");
        if ("Statement".equalsIgnoreCase(searchMode.trim())) {
            Assert.assertTrue(page().isStatementSelected(),
                    "Expected 'Statement' radio button to be selected before clicking Clear.");
        }
    }

    @When("User clicks Clear on Copay Select Patient page")
    public void user_clicks_clear_on_copay_select_patient_page() {
        page().clickClear();
    }

    @Then("Copay Select Patient filters should reset and {string} mode should be selected")
    public void copay_select_patient_filters_should_reset_and_mode_should_be_selected(String expectedMode) {
        Assert.assertTrue(page().areSearchTextFiltersCleared(),
                "Expected all Copay Select Patient text filters to reset after Clear, but Patient ID='"
                        + page().getPatientIdValue() + "'.");
        if ("Regular Search".equalsIgnoreCase(expectedMode.trim())) {
            Assert.assertTrue(page().isRegularSearchSelected(),
                    "Expected 'Regular Search' radio mode to be selected after Clear.");
        } else {
            Assert.assertTrue(page().isStatementSelected(),
                    "Expected 'Statement' radio mode to be selected after Clear.");
        }
    }

    // ==================== Create Copay: Read-Only Verification (@CP001) ====================

    @Then("Create Copay page should open with read-only patient info for {string} and {string}")
    public void create_copay_page_should_open_with_read_only_patient_info_for_and(
            String expectedPatientId, String expectedPatientName) {
        Assert.assertTrue(page().isCreateCopayPageLoaded(),
                "Expected Create Copay page to be displayed. Current URL: " + getApplnUrl());
        Assert.assertTrue(page().arePatientInfoFieldsReadOnly(),
                "Expected Patient Id, Patient Name, and D/O/B inputs inside .create-copay-section to be read-only/disabled.");

        List<String> readOnlyValues = page().getReadOnlyPatientInfoValues();
        Allure.addAttachment("Create Copay Read-Only Patient Info", String.join(" | ", readOnlyValues));

        boolean hasPatientId = readOnlyValues.stream().anyMatch(v -> v.contains(expectedPatientId));
        boolean hasPatientName = readOnlyValues.stream()
                .anyMatch(v -> v.equalsIgnoreCase(expectedPatientName) || v.toLowerCase().contains(expectedPatientName.toLowerCase()));

        Assert.assertTrue(hasPatientId,
                "Expected read-only patient info to include Patient ID '" + expectedPatientId
                        + "', but values were: " + readOnlyValues);
        Assert.assertTrue(hasPatientName,
                "Expected read-only patient info to include Patient Name '" + expectedPatientName
                        + "', but values were: " + readOnlyValues);
    }

    @Then("Create Copay Amount field should be read-only with value {string}")
    public void create_copay_amount_field_should_be_read_only_with_value(String expectedCopayAmount) {
        Assert.assertTrue(page().isCopayAmountReadOnly(),
                "Expected Copay Amount (EGP) input (#coamt) to be read-only/disabled.");
        Assert.assertEquals(page().getCopayAmountValue(), expectedCopayAmount,
                "Unexpected default Copay Amount (EGP) value in #coamt.");
    }

    // ==================== Create Copay: Valid Submissions (@CP023) ====================

    @When("User enters Create Copay details with amount {string}, payment type {string}, mode {string}, file ref {string}, and remarks {string}")
    public void user_enters_create_copay_details(
            String amount, String payType, String mode, String fileRef, String remarks) {
        ensureCreateCopayDropdownContextSelected();
        enteredFileRefNo = generateUniqueCopayFileRef(fileRef);
        enteredRemarks = generateCopayRemarks(remarks);

        StringBuilder dynamicLog = new StringBuilder()
                .append("Amount=").append(amount)
                .append("\nPaymentType=").append(payType)
                .append("\nMode=").append(mode)
                .append("\nFileRefNo=").append(enteredFileRefNo).append(" (len=").append(enteredFileRefNo.length()).append(")")
                .append("\nRemarks=").append(enteredRemarks).append(" (len=").append(enteredRemarks.length()).append(")");

        page().enterCopayDetails(
                null,
                null,
                null,
                amount,
                null,
                null,
                null,
                payType,
                mode,
                enteredFileRefNo,
                enteredRemarks);

        if ("Check".equalsIgnoreCase(mode.trim()) || "Cheque".equalsIgnoreCase(mode.trim())) {
            String checkNo = "CHK" + FAKER.number().digits(6);
            String bankIssued = generateBankName();
            page().enterCheckPaymentDetails(checkNo, null, bankIssued);
            dynamicLog.append("\nCheckNo=").append(checkNo)
                    .append("\nBankIssued=").append(bankIssued);
        }

        Allure.addAttachment("Create Copay Dynamic Input", dynamicLog.toString());
        Assert.assertEquals(page().getAmountPaidValue(), amount,
                "Amount Paid input (#pamt) did not match entered amount.");
        Assert.assertEquals(page().getSelectedPaymentTypeValue(), payType.trim().toUpperCase(),
                "Expected Payment Type radio '" + payType + "' to be selected.");
        Assert.assertEquals(page().getSelectedModeOfPaymentValue(), mode.trim(),
                "Expected Mode Of Payment radio '" + mode + "' to be selected.");
        Assert.assertEquals(page().getFileRefNoValue(), enteredFileRefNo,
                "File Ref No input (#filereff) did not match generated value.");
        Assert.assertEquals(page().getRemarksValue(), enteredRemarks,
                "Remarks textarea (#rem) did not match generated value.");
    }

    @When("User submits the Create Copay form")
    public void user_submits_the_create_copay_form() {
        copaySubmitSucceeded = page().submitCopayAndWaitForSuccess();
    }

    @Then("Create Copay submission should succeed")
    public void create_copay_submission_should_succeed() {
        Assert.assertTrue(copaySubmitSucceeded,
                "Expected Create Copay submission to succeed. Inline errors="
                        + page().getVisibleFormValidationErrors()
                        + ", toast='" + page().getVisibleToastTextNow() + "', URL=" + getApplnUrl());
    }

    // ==================== Create Copay: Double-Submit Guard & Browser Back (@CP025) ====================

    @When("User performs rapid double-submit on Create Copay and triggers browser back navigation")
    public void user_performs_rapid_double_submit_on_create_copay_and_triggers_browser_back_navigation() {
        ensureCreateCopayDropdownContextSelected();
        enteredFileRefNo = generateUniqueCopayFileRef("REF-DBL");
        enteredRemarks = generateCopayRemarks("Rapid double-submit and back check");
        amountPaidBeforeSubmit = "125.00";

        page().enterCopayDetails(
                null,
                null,
                null,
                amountPaidBeforeSubmit,
                null,
                null,
                null,
                "C",
                "Cash",
                enteredFileRefNo,
                enteredRemarks);

        doubleSubmitButtonLocked = page().rapidDoubleClickSubmit();
        doubleSubmitFirstOutcomeSucceeded = page().waitForCreateCopayPostSubmitOutcome(amountPaidBeforeSubmit);
        successNoticeCountAfterDoubleSubmit = page().getVisibleSuccessNoticeCount();
        urlAfterSubmit = getApplnUrl();
        boolean errAfterSubmit = page().isServerErrorFeedbackDisplayed();

        page().navigateBackAndWaitForSettle();
        urlAfterBrowserBack = getApplnUrl();
        toastAfterBack = page().getVisibleToastTextNow();
        boolean errAfterBack = page().isServerErrorFeedbackDisplayed();
        serverErrorAfterDoubleSubmitOrBack = errAfterSubmit || errAfterBack;

        if (page().isCreateCopayPageLoaded()) {
            staleAmountAfterBack = page().getAmountPaidValue();
            staleFileRefAfterBack = page().getFileRefNoValue();
        } else {
            staleAmountAfterBack = "";
            staleFileRefAfterBack = "";
        }

        Allure.addAttachment("Double-Submit & Browser Back Diagnostics",
                "SubmittedAmount=" + amountPaidBeforeSubmit
                        + "\nSubmittedFileRef=" + enteredFileRefNo
                        + "\nSubmitButtonLockedOnFirstClick=" + doubleSubmitButtonLocked
                        + "\nFirstSubmitSucceeded=" + doubleSubmitFirstOutcomeSucceeded
                        + "\nSuccessNoticeCountAfterDoubleSubmit=" + successNoticeCountAfterDoubleSubmit
                        + "\nURLAfterSubmit=" + urlAfterSubmit
                        + "\nURLAfterBrowserBack=" + urlAfterBrowserBack
                        + "\nCreateCopayLoadedAfterBack=" + page().isCreateCopayPageLoaded()
                        + "\nStaleAmountAfterBack='" + staleAmountAfterBack + "'"
                        + "\nStaleFileRefAfterBack='" + staleFileRefAfterBack + "'"
                        + "\nToastAfterBack='" + toastAfterBack + "'"
                        + "\nServerError=" + serverErrorAfterDoubleSubmitOrBack);
    }

    @Then("Create Copay double-submit and browser back should not cause duplicate submissions, stale payment data, or server errors")
    public void create_copay_double_submit_and_browser_back_should_be_clean() {
        Assert.assertFalse(serverErrorAfterDoubleSubmitOrBack,
                "DEFECT: Server/error toast occurred during rapid double-submit or browser back navigation. "
                        + "ToastAfterBack='" + toastAfterBack + "', URLAfterBack=" + urlAfterBrowserBack);
        Assert.assertTrue(doubleSubmitFirstOutcomeSucceeded,
                "Expected initial Create Copay submission to succeed cleanly before browser back check.");
        Assert.assertTrue(successNoticeCountAfterDoubleSubmit <= 1,
                "DEFECT: Rapid double-clicking Submit generated " + successNoticeCountAfterDoubleSubmit
                        + " duplicate success notices (missing double-submit guard). ButtonLocked="
                        + doubleSubmitButtonLocked);
        Assert.assertTrue(doubleSubmitButtonLocked,
                "DEFECT: Submit button did not enter a disabled/loading state immediately after first click (vulnerable to rapid double-submit duplicate payments). "
                        + "SuccessNoticeCount=" + successNoticeCountAfterDoubleSubmit);
        if (page().isCreateCopayPageLoaded()) {
            Assert.assertNotEquals(staleFileRefAfterBack, enteredFileRefNo,
                    "DEFECT: Browser back exposed stale previously submitted File Ref No '" + enteredFileRefNo
                            + "' on Create Copay form.");
            Assert.assertNotEquals(staleAmountAfterBack, amountPaidBeforeSubmit,
                    "DEFECT: Browser back exposed stale previously submitted Amount Paid '" + amountPaidBeforeSubmit
                            + "' on Create Copay form.");
        }
    }

    // ==================== Create Copay: Invalid Amount Validation (@CP030) ====================

    @When("User submits Create Copay with invalid Amount Paid {string}")
    public void user_submits_create_copay_with_invalid_amount_paid(String invalidAmount) {
        ensureCreateCopayDropdownContextSelected();
        page().enterAmountPaidRaw(invalidAmount);
        amountPaidBeforeSubmit = page().getAmountPaidValue();
        page().clickSubmit();
    }

    @Then("Create Copay submission should be blocked or show validation errors for Amount Paid {string}")
    public void create_copay_submission_should_be_blocked_or_show_validation_errors_for_amount_paid(
            String invalidAmount) {
        boolean rejected = page().waitForCreateCopayRejection();
        List<String> errors = page().getVisibleFormValidationErrors();
        String toast = page().getVisibleToastTextNow();

        Assert.assertTrue(rejected,
                "Expected invalid Amount Paid '" + invalidAmount + "' (field value before submit='"
                        + amountPaidBeforeSubmit + "') to be rejected on Create Copay, but submission was not blocked. "
                        + "Errors=" + errors + ", toast='" + toast + "', URL=" + getApplnUrl());
        Assert.assertTrue(page().isCreateCopayPageLoaded(),
                "Expected user to remain on Create Copay page when Amount Paid '" + invalidAmount + "' is invalid.");
    }

    // ==================== Create Copay: Zero-Amount & Precision Boundaries (@CP031) ====================

    @When("User tests Create Copay Amount Paid boundary input {string}")
    public void user_tests_create_copay_amount_paid_boundary_input(String boundaryAmount) {
        ensureCreateCopayDropdownContextSelected();
        page().enterFileRefNo(generateUniqueCopayFileRef("REF-CP-BND"));
        page().enterRemarks(generateCopayRemarks("Amount boundary test " + boundaryAmount));
        page().enterAmountPaidRaw(boundaryAmount);
        amountPaidBeforeSubmit = page().getAmountPaidValue();
        page().clickSubmit();
    }

    @Then("Create Copay should reject zero amount or enforce 2-decimal currency precision for {string}")
    public void create_copay_should_reject_zero_amount_or_enforce_2_decimal_currency_precision_for(
            String boundaryAmount) {
        boolean rejected = page().waitForCreateCopayRejection();
        List<String> errors = page().getVisibleFormValidationErrors();
        String toast = page().getVisibleToastTextNow();
        boolean serverError = page().isServerErrorFeedbackDisplayed();
        boolean stillOnCreateCopay = page().isCreateCopayPageLoaded();
        boolean enforcedTwoDecimalsBeforeSubmit = amountPaidBeforeSubmit != null
                && !amountPaidBeforeSubmit.isEmpty()
                && amountPaidBeforeSubmit.matches("^\\d+(\\.\\d{1,2})?$")
                && !amountPaidBeforeSubmit.equals(boundaryAmount);

        Allure.addAttachment("Create Copay Amount Boundary Diagnostics (" + boundaryAmount + ")",
                "TypedAmount=" + boundaryAmount
                        + "\nDomValueBeforeSubmit='" + amountPaidBeforeSubmit + "'"
                        + "\nEnforcedTwoDecimalsBeforeSubmit=" + enforcedTwoDecimalsBeforeSubmit
                        + "\nRejectedOnSubmit=" + rejected
                        + "\nStillOnCreateCopay=" + stillOnCreateCopay
                        + "\nServerError=" + serverError
                        + "\nInlineErrors=" + errors
                        + "\nToast='" + toast + "'"
                        + "\nURL=" + getApplnUrl());

        Assert.assertFalse(serverError,
                "Unexpected 500/server error when submitting Amount Paid '" + boundaryAmount + "'. Toast='" + toast + "'");

        boolean isZeroBoundary = "0".equals(boundaryAmount.trim()) || "0.00".equals(boundaryAmount.trim());
        if (isZeroBoundary) {
            Assert.assertTrue(rejected && stillOnCreateCopay && (!errors.isEmpty() || !toast.isEmpty()),
                    "DEFECT: Create Copay did not reject zero-amount copay '" + boundaryAmount
                            + "' with a validation error. DomValueBeforeSubmit='" + amountPaidBeforeSubmit
                            + "', stillOnCreateCopay=" + stillOnCreateCopay
                            + ", errors=" + errors + ", toast='" + toast + "', URL=" + getApplnUrl());
        } else {
            boolean precisionEnforced = enforcedTwoDecimalsBeforeSubmit || (rejected && stillOnCreateCopay);
            Assert.assertTrue(precisionEnforced,
                    "DEFECT: Create Copay accepted excessive decimal precision '" + boundaryAmount
                            + "' without truncating/rounding to 2 decimals or rejecting submission. "
                            + "DomValueBeforeSubmit='" + amountPaidBeforeSubmit
                            + "', stillOnCreateCopay=" + stillOnCreateCopay
                            + ", errors=" + errors + ", toast='" + toast + "', URL=" + getApplnUrl());
        }
    }

    // ==================== Create Copay: Injection & Max-Length Boundaries (@CP032) ====================

    @Then("Create Copay File Ref and Remarks should enforce maxlength limits and safely handle XSS and SQL injection inputs")
    public void create_copay_file_ref_and_remarks_should_enforce_maxlength_and_handle_injection_safely() {
        ensureCreateCopayDropdownContextSelected();

        // 1. Max-length clamping check (#filereff maxlength=20, #rem maxlength=240)
        String overLongFileRef = "REF123456789012345678901234567"; // 30 chars
        StringBuilder overLongRemarksBuilder = new StringBuilder();
        while (overLongRemarksBuilder.length() < 260) {
            overLongRemarksBuilder.append("COPAY_MAXLEN_TEST_0123456789_");
        }
        String overLongRemarks = overLongRemarksBuilder.substring(0, 260);

        page().enterFileRefNo(overLongFileRef);
        page().enterRemarks(overLongRemarks);
        String actualClampedFileRef = page().getFileRefNoValue();
        String actualClampedRemarks = page().getRemarksValue();

        // 2. XSS & SQLi payload submission check
        String sqliFileRef = "' OR '1'='1"; // 11 chars <= 20
        String xssSqliRemarks = "<script>alert(1)</script> ' OR '1'='1"; // 39 chars <= 240
        page().enterCopayDetails(
                null,
                null,
                null,
                "110.00",
                null,
                null,
                null,
                "C",
                "Cash",
                sqliFileRef,
                xssSqliRemarks);

        String domFileRefPayload = page().getFileRefNoValue();
        String domRemarksPayload = page().getRemarksValue();
        page().clickSubmit();
        boolean submitOutcome = page().waitForCreateCopayPostSubmitOutcome("110.00");
        boolean jsAlertFired = page().isUnexpectedJsAlertPresent();
        boolean serverError = page().isServerErrorFeedbackDisplayed();
        List<String> inlineErrors = page().getVisibleFormValidationErrors();
        String toast = page().getVisibleToastTextNow();

        Allure.addAttachment("Create Copay Security & Max-Length Diagnostics",
                "OverLongFileRef(30) -> ActualLen=" + actualClampedFileRef.length() + ", Value='" + actualClampedFileRef + "'"
                        + "\nOverLongRemarks(260) -> ActualLen=" + actualClampedRemarks.length()
                        + "\nPayloadFileRef='" + sqliFileRef + "' -> DomValue='" + domFileRefPayload + "'"
                        + "\nPayloadRemarks='" + xssSqliRemarks + "' -> DomValue='" + domRemarksPayload + "'"
                        + "\nSubmitOutcomeSuccess=" + submitOutcome
                        + "\nJsAlertExecuted=" + jsAlertFired
                        + "\nServerError=" + serverError
                        + "\nInlineErrors=" + inlineErrors
                        + "\nToast='" + toast + "'"
                        + "\nURL=" + getApplnUrl());

        Assert.assertTrue(actualClampedFileRef.length() <= 20,
                "DEFECT: File Ref No (#filereff) did not enforce maxlength=20; accepted length="
                        + actualClampedFileRef.length());
        Assert.assertTrue(actualClampedRemarks.length() <= 240,
                "DEFECT: Remarks (#rem) did not enforce maxlength=240; accepted length="
                        + actualClampedRemarks.length());
        Assert.assertFalse(jsAlertFired,
                "CRITICAL SECURITY DEFECT: Unescaped XSS payload '<script>alert(1)</script>' executed a JS alert dialog!");
        Assert.assertFalse(serverError,
                "DEFECT: SQL/XSS payload in File Ref/Remarks triggered a server/SQL error. Toast='"
                        + toast + "', Errors=" + inlineErrors);
    }

    // ==================== Create Copay: Cancel Without Saving (@CP042) ====================

    @When("User enters draft Amount Paid {string} and Remarks {string} on Create Copay page")
    public void user_enters_draft_amount_paid_and_remarks_on_create_copay_page(String draftAmount, String draftRemarks) {
        page().enterAmountPaid(draftAmount);
        page().enterRemarks(draftRemarks);
        Assert.assertEquals(page().getAmountPaidValue(), draftAmount,
                "Draft Amount Paid did not populate before Cancel.");
        Assert.assertEquals(page().getRemarksValue(), draftRemarks,
                "Draft Remarks did not populate before Cancel.");
    }

    @When("User clicks Cancel on Create Copay page")
    public void user_clicks_cancel_on_create_copay_page() {
        page().clickCancelAndWaitForSelectPatient();
    }

    @Then("User should return to Copay Select Patient page without saving")
    public void user_should_return_to_copay_select_patient_page_without_saving() {
        Assert.assertTrue(page().isSelectPatientPageLoaded(),
                "Expected Cancel on Create Copay to navigate back to Select Patient. Current URL: " + getApplnUrl());
        Assert.assertFalse(page().isSuccessNoticeDisplayed(),
                "Unexpected save success notice displayed after clicking Cancel on Create Copay.");
    }

    // ==================== Patient Demographics ("New patient" Branch: @CP044, @CP050, @CP054) ====================

    @When("User clicks New patient on Copay Select Patient page")
    public void user_clicks_new_patient_on_copay_select_patient_page() {
        page().clickNewPatientAndWaitForDemographics();
        Assert.assertTrue(page().isPatientDemographicsPageLoaded(),
                "Patient Demographics page did not open after clicking 'New patient'. Current URL: " + getApplnUrl());
    }

    @Then("Copay Patient Demographics page should open with default field values")
    public void copay_patient_demographics_page_should_open_with_default_field_values() {
        Assert.assertTrue(page().isPatientDemographicsPageLoaded(),
                "Expected Patient Demographics page to be displayed.");
        Assert.assertEquals(page().getDemoPrefixValue(), "Mr",
                "Expected default Prefix (#prefix) to be 'Mr'.");
        Assert.assertEquals(page().getDemoSuffixValue(), "None",
                "Expected default Suffix (#suffix) to be 'None'.");
        Assert.assertEquals(page().getDemoSexValue(), "Male",
                "Expected default Sex (#sex) to be 'Male'.");
        Assert.assertEquals(page().getDemoCountryValue(), "Egypt",
                "Expected default Country (#country) to be 'Egypt'.");
        Assert.assertEquals(page().getDemoCellPrefixValue(), "+20",
                "Expected default Cell Prefix (#cellPrefix) to be '+20'.");
        Assert.assertTrue(page().isDemoWhatsAppOptionSelected("Yes"),
                "Expected WhatsApp radio (whatsAppNo) default to be 'Yes'.");
        Assert.assertTrue(page().isDemoCoverageSelected("Self"),
                "Expected Coverage radio default above .modern-action-bar to be 'Self' (value='2').");
        Assert.assertTrue(page().isDemoAgeDisabled(),
                "Expected Age (#age) field to be disabled.");
        Assert.assertTrue(page().isDemoPracticeReadOnly(),
                "Expected Practice field to be read-only.");
        Assert.assertTrue(page().isDemoPhysicianDropdownDisabled(),
                "Expected Physician (#physicianId) to start disabled until Location (#locationId) is selected.");
    }

    @Then("Toggling Copay Patient Demographics Coverage across Self, Insured, Discount Card, and back to Self should work cleanly without stale errors or layout breakage")
    public void toggling_copay_patient_demographics_coverage_should_work_cleanly() {
        Assert.assertTrue(page().isPatientDemographicsPageLoaded(),
                "Expected Patient Demographics page to be displayed.");
        Assert.assertTrue(page().isDemoCoverageSelected("Self"),
                "Expected Coverage radio to default to 'Self' (value='2').");

        List<String> selfInitialLabels = page().getVisibleFormItemLabels();
        int selfInitialControls = page().getVisibleFormControlCount();
        boolean overflowSelfInitial = page().hasHorizontalOverflow();

        // 1. Toggle to Insured (value="1")
        page().selectDemoCoverage("Insured");
        Assert.assertTrue(page().isDemoCoverageSelected("Insured"),
                "Expected Coverage radio 'Insured' (value='1') to be selected after click.");
        page().waitForFormLabelsChangeFrom(selfInitialLabels, 3);
        List<String> insuredLabels = page().getVisibleFormItemLabels();
        int insuredControls = page().getVisibleFormControlCount();
        boolean overflowInsured = page().hasHorizontalOverflow();
        boolean serverErrInsured = page().isServerErrorFeedbackDisplayed();

        // 2. Toggle to Discount Card (value="3")
        page().selectDemoCoverage("Discount Card");
        Assert.assertTrue(page().isDemoCoverageSelected("Discount Card"),
                "Expected Coverage radio 'Discount Card' (value='3') to be selected after click.");
        page().waitForFormLabelsChangeFrom(insuredLabels, 3);
        List<String> discountLabels = page().getVisibleFormItemLabels();
        int discountControls = page().getVisibleFormControlCount();
        boolean overflowDiscount = page().hasHorizontalOverflow();
        boolean serverErrDiscount = page().isServerErrorFeedbackDisplayed();

        // 3. Toggle back to Self (value="2")
        page().selectDemoCoverage("Self");
        Assert.assertTrue(page().isDemoCoverageSelected("Self"),
                "Expected Coverage radio 'Self' (value='2') to be re-selected cleanly.");
        page().waitForFormLabelsChangeFrom(discountLabels, 3);
        List<String> selfRestoredLabels = page().getVisibleFormItemLabels();
        int selfRestoredControls = page().getVisibleFormControlCount();
        boolean overflowSelfRestored = page().hasHorizontalOverflow();
        List<String> staleErrors = page().getVisibleFormValidationErrors();

        List<String> insuredAdded = new ArrayList<>(insuredLabels);
        insuredAdded.removeAll(selfInitialLabels);
        List<String> discountAdded = new ArrayList<>(discountLabels);
        discountAdded.removeAll(selfInitialLabels);

        Allure.addAttachment("Patient Demographics Coverage Toggle Diagnostics",
                "Self(initial) controls=" + selfInitialControls + ", overflow=" + overflowSelfInitial + ", labels=" + selfInitialLabels
                        + "\nInsured controls=" + insuredControls + ", overflow=" + overflowInsured + ", addedLabels=" + insuredAdded
                        + "\nDiscount Card controls=" + discountControls + ", overflow=" + overflowDiscount + ", addedLabels=" + discountAdded
                        + "\nSelf(restored) controls=" + selfRestoredControls + ", overflow=" + overflowSelfRestored
                        + "\nStaleValidationErrors=" + staleErrors);

        Assert.assertFalse(serverErrInsured || serverErrDiscount,
                "Unexpected server/UI error while toggling Coverage radio options.");
        Assert.assertFalse(overflowSelfInitial || overflowInsured || overflowDiscount || overflowSelfRestored,
                "Detected horizontal layout overflow while toggling Coverage options.");
        Assert.assertTrue(staleErrors.isEmpty(),
                "Expected no stale inline validation errors after switching Coverage back to Self, but found: " + staleErrors);
        Assert.assertEquals(selfRestoredLabels, selfInitialLabels,
                "Expected dynamic Insurance/Discount fields to hide cleanly when switching back to Self.");
        Assert.assertEquals(selfRestoredControls, selfInitialControls,
                "Expected visible form control count to match baseline after switching back to Self.");
        Assert.assertTrue(insuredControls > selfInitialControls || !insuredAdded.isEmpty(),
                "Expected selecting 'Insured' coverage to reveal dynamic insurance fields. Baseline controls="
                        + selfInitialControls + ", Insured controls=" + insuredControls + ", addedLabels=" + insuredAdded);
        Assert.assertTrue(discountControls > selfInitialControls || !discountAdded.isEmpty(),
                "Expected selecting 'Discount Card' coverage to reveal dynamic discount card fields. Baseline controls="
                        + selfInitialControls + ", Discount controls=" + discountControls + ", addedLabels=" + discountAdded);
    }

    @When("User clicks Submit on Copay Patient Demographics page without filling mandatory fields")
    public void user_clicks_submit_on_copay_patient_demographics_page_without_filling_mandatory_fields() {
        page().clickDemoSubmit();
    }

    @Then("Copay Patient Demographics submission should be blocked with validation errors")
    public void copay_patient_demographics_submission_should_be_blocked_with_validation_errors() {
        List<String> errors = page().waitForAndGetFormValidationErrors();
        Allure.addAttachment("Patient Demographics Mandatory Validation Errors", String.join("\n", errors));
        Assert.assertFalse(errors.isEmpty(),
                "Expected inline validation errors when submitting Patient Demographics with missing mandatory (*) fields.");
        Assert.assertTrue(page().isPatientDemographicsPageLoaded(),
                "Expected user to remain on Patient Demographics page when mandatory fields are missing.");
    }

    @When("User registers a new Self patient on Copay Patient Demographics with unique details")
    public void user_registers_a_new_self_patient_on_copay_patient_demographics_with_unique_details() {
        registeredFirstName = alphaOnly(TestDataGenerator.firstName(), "AutoPat", 12);
        registeredLastName = alphaOnly(TestDataGenerator.lastName(), "Copay", 12);
        registeredNationalId = generateEgyptianNationalId14();
        registeredAddress1 = generateAddress1();
        registeredCity = generateCity();
        registeredMobile = generateEgyptCell10();
        registeredEmail = generateEmail(registeredFirstName, registeredLastName);
        registeredUsername = generateUsername(registeredFirstName);
        String registeredPassword = "Pat@" + FAKER.number().digits(6);

        Allure.addAttachment("Registered Self Patient Test Data",
                "Name=" + registeredFirstName + " " + registeredLastName
                        + "\nNationalID=" + registeredNationalId
                        + "\nDOB=01/01/1999"
                        + "\nAddress1=" + registeredAddress1
                        + "\nCity=" + registeredCity
                        + "\nMobile=+20 " + registeredMobile
                        + "\nEmail=" + registeredEmail
                        + "\nUsername=" + registeredUsername);

        page().enterDemoFirstName(registeredFirstName);
        page().enterDemoLastName(registeredLastName);
        page().enterDemoNationalId(registeredNationalId);
        page().enterDemoDob("01/01/1999");
        page().enterDemoAddress1(registeredAddress1);
        page().enterDemoCity(registeredCity);
        page().enterDemoCellPhone(registeredMobile);
        page().enterDemoEmail(registeredEmail);
        page().enterDemoUsername(registeredUsername);
        page().enterDemoPassword(registeredPassword);

        // Select Location first, wait for Physician to become enabled, then select first available Physician
        page().selectDemoLocationAndFirstAvailablePhysician();

        // Ensure Self (value="2") coverage is selected
        if (!page().isDemoCoverageSelected("Self")) {
            page().selectDemoCoverage("Self");
        }

        patientRegistrationSucceeded = page().submitPatientDemographicsAndWaitForSuccess();
        if (patientRegistrationSucceeded) {
            String successBanner = page().getVisibleSuccessTextNow();
            Matcher m = PATIENT_ID_PATTERN.matcher(successBanner);
            if (m.find()) {
                registeredPatientId = m.group(1);
            }
        }
    }

    @Then("New Copay patient registration should succeed")
    public void new_copay_patient_registration_should_succeed() {
        Assert.assertTrue(patientRegistrationSucceeded,
                "Expected new Self patient registration to succeed. Inline errors="
                        + page().getVisibleFormValidationErrors()
                        + ", toast='" + page().getVisibleToastTextNow() + "', URL=" + getApplnUrl());
    }

    @When("User searches and selects the newly registered patient on Copay Select Patient page")
    public void user_searches_and_selects_the_newly_registered_patient_on_copay_select_patient_page() {
        // If registration already redirected directly into Create Copay for this patient, keep it
        if (page().isCreateCopayPageLoaded()) {
            return;
        }

        page().navigateToPatientPayCopay();
        if (registeredPatientId != null && !registeredPatientId.isEmpty()) {
            page().searchPatientById(registeredPatientId);
        } else {
            page().enterNationalId(registeredNationalId);
            page().clickSearch();
            if (page().getSearchResultRowCount() == 0) {
                page().clickClear();
                page().enterUsername(registeredUsername);
                page().clickSearch();
            }
        }

        Assert.assertTrue(page().getSearchResultRowCount() >= 1,
                "Newly registered patient (NID=" + registeredNationalId + ", username=" + registeredUsername
                        + ", pid=" + registeredPatientId + ") was not found in Copay Select Patient results.");

        if (registeredPatientId != null && !registeredPatientId.isEmpty()
                && page().isPatientPresentInResults(registeredPatientId)) {
            page().selectPatientById(registeredPatientId);
        } else {
            registeredPatientId = page().selectFirstPatientFromResults();
        }
    }

    @Then("Create Copay page should open for the newly registered patient")
    public void create_copay_page_should_open_for_the_newly_registered_patient() {
        Assert.assertTrue(page().isCreateCopayPageLoaded(),
                "Expected Create Copay page to open for newly registered patient '" + registeredFirstName
                        + " " + registeredLastName + "'. Current URL: " + getApplnUrl());
        Assert.assertTrue(page().arePatientInfoFieldsReadOnly(),
                "Expected read-only patient info fields inside .create-copay-section.");
        List<String> readOnlyValues = page().getReadOnlyPatientInfoValues();
        boolean matchesName = readOnlyValues.stream().anyMatch(v ->
                v.toLowerCase(Locale.ROOT).contains(registeredFirstName.toLowerCase(Locale.ROOT))
                        || v.toLowerCase(Locale.ROOT).contains(registeredLastName.toLowerCase(Locale.ROOT)));
        Assert.assertTrue(matchesName,
                "Expected Create Copay read-only patient info to display newly registered patient '"
                        + registeredFirstName + " " + registeredLastName + "', but got: " + readOnlyValues);
    }

    // ==================== Duplicate Patient Registration Validation (@CP055) ====================

    @When("User attempts to register a duplicate patient with the same National ID and User Name on Copay Patient Demographics")
    public void user_attempts_to_register_a_duplicate_patient_with_same_nid_and_username() {
        Assert.assertNotNull(registeredNationalId, "Baseline registeredNationalId must be populated before duplicate attempt.");
        Assert.assertNotNull(registeredUsername, "Baseline registeredUsername must be populated before duplicate attempt.");

        page().navigateToPatientPayCopay();
        page().clickNewPatientAndWaitForDemographics();
        Assert.assertTrue(page().isPatientDemographicsPageLoaded(),
                "Patient Demographics page did not open for duplicate patient registration test.");

        String dupFirstName = alphaOnly(TestDataGenerator.firstName(), "DupPat", 12);
        String dupLastName = alphaOnly(TestDataGenerator.lastName(), "Verify", 12);
        String dupAddress1 = generateAddress1();
        String dupCity = generateCity();
        String dupMobile = generateEgyptCell10();
        String dupEmail = generateEmail(dupFirstName, dupLastName);
        String dupPassword = "Pat@" + FAKER.number().digits(6);

        Allure.addAttachment("Duplicate Patient Attempt Input",
                "DuplicateOf=" + registeredFirstName + " " + registeredLastName
                        + "\nReusedNationalID=" + registeredNationalId
                        + "\nReusedUsername=" + registeredUsername
                        + "\nNewName=" + dupFirstName + " " + dupLastName
                        + "\nNewMobile=+20 " + dupMobile
                        + "\nNewEmail=" + dupEmail);

        page().enterDemoFirstName(dupFirstName);
        page().enterDemoLastName(dupLastName);
        page().enterDemoNationalId(registeredNationalId);
        page().enterDemoDob("01/01/1999");
        page().enterDemoAddress1(dupAddress1);
        page().enterDemoCity(dupCity);
        page().enterDemoCellPhone(dupMobile);
        page().enterDemoEmail(dupEmail);
        page().enterDemoUsername(registeredUsername);
        page().enterDemoPassword(dupPassword);
        page().selectDemoLocationAndFirstAvailablePhysician();

        if (!page().isDemoCoverageSelected("Self")) {
            page().selectDemoCoverage("Self");
        }
        page().clickDemoSubmit();
    }

    @Then("Duplicate Copay patient registration should be blocked with a clean validation error")
    public void duplicate_copay_patient_registration_should_be_blocked_with_clean_validation() {
        boolean rejected = page().waitForPatientDemographicsRejection();
        List<String> inlineErrors = page().getVisibleFormValidationErrors();
        String toast = page().getVisibleToastTextNow();
        boolean serverError = page().isServerErrorFeedbackDisplayed();
        boolean stillOnDemographics = page().isPatientDemographicsPageLoaded();

        Allure.addAttachment("Duplicate Patient Registration Diagnostics",
                "ReusedNationalID=" + registeredNationalId
                        + "\nReusedUsername=" + registeredUsername
                        + "\nRejected=" + rejected
                        + "\nStillOnDemographics=" + stillOnDemographics
                        + "\nServerError=" + serverError
                        + "\nInlineErrors=" + inlineErrors
                        + "\nToast='" + toast + "'"
                        + "\nURL=" + getApplnUrl());

        Assert.assertFalse(serverError,
                "DEFECT: Duplicate patient registration triggered a raw 500/server error instead of a clean validation message. "
                        + "Toast='" + toast + "', Errors=" + inlineErrors);
        Assert.assertTrue(rejected && stillOnDemographics,
                "DEFECT: Duplicate patient registration with existing National ID (" + registeredNationalId
                        + ") and User Name (" + registeredUsername + ") was NOT blocked! "
                        + "StillOnDemographics=" + stillOnDemographics + ", Errors=" + inlineErrors
                        + ", Toast='" + toast + "', URL=" + getApplnUrl());
        Assert.assertTrue(!inlineErrors.isEmpty() || !toast.isEmpty(),
                "Expected a clear inline validation or error toast explaining the duplicate National ID / User Name.");
    }

    // ==================== Duplicate National ID Only Validation (@CP056) ====================

    @When("User attempts to register a second patient reusing only National ID and Mobile with a new unique User Name and Email")
    public void user_attempts_to_register_second_patient_reusing_only_nid_and_mobile() {
        Assert.assertNotNull(registeredNationalId, "Baseline registeredNationalId must be populated before duplicate NID attempt.");
        Assert.assertNotNull(registeredMobile, "Baseline registeredMobile must be populated before duplicate NID attempt.");

        page().navigateToPatientPayCopay();
        page().clickNewPatientAndWaitForDemographics();
        Assert.assertTrue(page().isPatientDemographicsPageLoaded(),
                "Patient Demographics page did not open for duplicate National ID test.");

        String dupFirstName = alphaOnly(TestDataGenerator.firstName(), "DupNid", 12);
        String dupLastName = alphaOnly(TestDataGenerator.lastName(), "Check", 12);
        String dupAddress1 = generateAddress1();
        String dupCity = generateCity();
        secondAttemptEmail = generateEmail(dupFirstName, dupLastName);
        secondAttemptUsername = generateUsername(dupFirstName);
        String dupPassword = "Pat@" + FAKER.number().digits(6);

        Allure.addAttachment("Duplicate NID-Only Attempt Input",
                "BaselinePatient=" + registeredFirstName + " " + registeredLastName
                        + "\nReusedNationalID=" + registeredNationalId
                        + "\nReusedMobile=+20 " + registeredMobile
                        + "\nBrandNewName=" + dupFirstName + " " + dupLastName
                        + "\nBrandNewUsername=" + secondAttemptUsername + " (baseline=" + registeredUsername + ")"
                        + "\nBrandNewEmail=" + secondAttemptEmail + " (baseline=" + registeredEmail + ")");

        page().enterDemoFirstName(dupFirstName);
        page().enterDemoLastName(dupLastName);
        page().enterDemoNationalId(registeredNationalId);
        page().enterDemoDob("01/01/1999");
        page().enterDemoAddress1(dupAddress1);
        page().enterDemoCity(dupCity);
        page().enterDemoCellPhone(registeredMobile);
        page().enterDemoEmail(secondAttemptEmail);
        page().enterDemoUsername(secondAttemptUsername);
        page().enterDemoPassword(dupPassword);
        page().selectDemoLocationAndFirstAvailablePhysician();

        if (!page().isDemoCoverageSelected("Self")) {
            page().selectDemoCoverage("Self");
        }
        page().clickDemoSubmit();
    }

    @Then("Duplicate National ID registration should be blocked independently with a clean validation error")
    public void duplicate_national_id_registration_should_be_blocked_independently() {
        boolean rejected = page().waitForPatientDemographicsRejection();
        List<String> inlineErrors = page().getVisibleFormValidationErrors();
        String toast = page().getVisibleToastTextNow();
        boolean serverError = page().isServerErrorFeedbackDisplayed();
        boolean stillOnDemographics = page().isPatientDemographicsPageLoaded();

        Allure.addAttachment("Duplicate NID-Only Diagnostics",
                "ReusedNationalID=" + registeredNationalId
                        + "\nReusedMobile=+20 " + registeredMobile
                        + "\nNewUsername=" + secondAttemptUsername
                        + "\nRejected=" + rejected
                        + "\nStillOnDemographics=" + stillOnDemographics
                        + "\nServerError=" + serverError
                        + "\nInlineErrors=" + inlineErrors
                        + "\nToast='" + toast + "'"
                        + "\nURL=" + getApplnUrl());

        Assert.assertFalse(serverError,
                "DEFECT: Duplicate National ID registration triggered a raw 500/server error. Toast='"
                        + toast + "', Errors=" + inlineErrors);
        Assert.assertTrue(rejected && stillOnDemographics,
                "DEFECT: Duplicate National ID (" + registeredNationalId + ") and Mobile (+20 " + registeredMobile
                        + ") SLIPPED THROUGH when User Name (" + secondAttemptUsername + ") and Email ("
                        + secondAttemptEmail + ") were unique! StillOnDemographics=" + stillOnDemographics
                        + ", Errors=" + inlineErrors + ", Toast='" + toast + "', URL=" + getApplnUrl());
        Assert.assertTrue(!inlineErrors.isEmpty() || !toast.isEmpty(),
                "Expected a clear validation or error message blocking duplicate National ID '" + registeredNationalId + "'.");
    }

    // ==================== Datafaker Helpers (aligned with TC003 & TestDataGenerator) ====================

    /** Letters-only name clamped to {@code maxLen} (used for #firstName / #lastName, maxlength=16). */
    private String alphaOnly(String raw, String fallback, int maxLen) {
        String clean = raw == null ? "" : raw.replaceAll("[^A-Za-z]", "");
        if (clean.length() < 3) {
            clean = fallback;
        }
        return clean.length() > maxLen ? clean.substring(0, maxLen) : clean;
    }

    /** 14-digit Egyptian National ID aligned with DOB 1999-01-01 (matches TC003 ${faker.nid14}, maxlength=18). */
    private String generateEgyptianNationalId14() {
        return "29901011" + FAKER.number().digits(6);
    }

    /** 10-digit Egyptian mobile under default +20 prefix (matches TC003 ${faker.egyptCell10}, maxlength=14). */
    private String generateEgyptCell10() {
        String[] prefixes = { "10", "11", "12", "15" };
        return prefixes[FAKER.number().numberBetween(0, prefixes.length)] + FAKER.number().digits(8);
    }

    /** Sanitized street address clamped to #address1 maxlength=35. */
    private String generateAddress1() {
        String clean = FAKER.address().streetAddress().replaceAll("[^A-Za-z0-9 .\\-,]", "").trim();
        if (clean.isEmpty()) {
            clean = "12 Nile Corniche";
        }
        return clean.length() > 35 ? clean.substring(0, 35).trim() : clean;
    }

    /** Sanitized city name clamped to #city maxlength=20. */
    private String generateCity() {
        String clean = FAKER.address().cityName().replaceAll("[^A-Za-z ]", "").trim();
        if (clean.isEmpty()) {
            clean = "Cairo";
        }
        return clean.length() > 20 ? clean.substring(0, 20).trim() : clean;
    }

    /** Unique email via TestDataGenerator with extra Faker digits (<= 32 chars, well within #email maxlength=64). */
    private String generateEmail(String firstName, String lastName) {
        return TestDataGenerator.email(firstName, lastName + FAKER.number().digits(2));
    }

    /** Alphanumeric username clamped to #username maxlength=16 (matches TC003 convention). */
    private String generateUsername(String firstName) {
        String username = ("cp" + alphaOnly(firstName, "pat", 6) + FAKER.number().digits(5))
                .toLowerCase(Locale.ROOT);
        return username.length() > 16 ? username.substring(0, 16) : username;
    }

    /**
     * Generates a unique Faker-backed File Ref No clamped to #filereff maxlength=20
     * so repeated @CP023 runs never collide on duplicate references.
     */
    private String generateUniqueCopayFileRef(String baseFileRef) {
        String suffix = "-" + FAKER.number().digits(5);
        String trimmed = baseFileRef == null ? "" : baseFileRef.trim();
        if (trimmed.isEmpty() || "${faker.fileRef}".equalsIgnoreCase(trimmed)) {
            return ("REF-" + FAKER.bothify("??-######")).toUpperCase(Locale.ROOT);
        }
        String sanitizedBase = trimmed.replaceAll("[^A-Za-z0-9\\-_/]", "");
        int maxBaseLen = 20 - suffix.length();
        if (sanitizedBase.length() > maxBaseLen) {
            sanitizedBase = sanitizedBase.substring(0, maxBaseLen);
        }
        return sanitizedBase + suffix;
    }

    /**
     * Generates realistic Faker-backed Copay Remarks clamped to #rem maxlength=240.
     */
    private String generateCopayRemarks(String baseRemarks) {
        String fakerNote = FAKER.lorem().sentence(4).replaceAll("[^A-Za-z0-9 .,\\-]", "").trim();
        String trimmed = baseRemarks == null ? "" : baseRemarks.trim();
        String combined;
        if (trimmed.isEmpty() || "${faker.remarks}".equalsIgnoreCase(trimmed)) {
            combined = "Copay payment recorded - " + fakerNote;
        } else {
            combined = trimmed + " - " + fakerNote;
        }
        return combined.length() > 240 ? combined.substring(0, 240).trim() : combined;
    }

    /** Realistic bank name for conditional Check payment mode (<= 30 chars). */
    private String generateBankName() {
        String[] banks = { "National Bank of Egypt", "Commercial Intl Bank", "Banque Misr", "QNB Alahli Bank" };
        return banks[FAKER.number().numberBetween(0, banks.length)];
    }
}
