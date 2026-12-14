package com.egypt.step;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

import org.testng.Assert;

import com.egypt.page.LoginPage;
import com.egypt.page.WriteOffPage;
import com.egypt.utills.BaseClass;
import com.egypt.utills.ConfigReader;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import net.datafaker.Faker;

/**
 * Step Definitions for TC019_WriteOff.feature (@WriteOff, TC_WO_001 to TC_WO_036).
 *
 * Engineering & Compliance Standards:
 * - Zero Thread.sleep(): strictly explicit WebDriverWait + ExpectedConditions.
 * - Synthetic non-PII test data via Datafaker (net.datafaker.Faker for Java 17+).
 * - HIPAA Test Hygiene: never hardcode patient PII; mask patient names/SSNs in assertion logs.
 */
public class TC019_WriteOff_StepDefination extends BaseClass {

    private static final Faker FAKER = new Faker(Locale.ENGLISH);
    private static final String DEFAULT_BASE_URL = "http://140.245.197.45:8080/ehb-QA";
    private static final DateTimeFormatter UI_DATE_FMT = DateTimeFormatter.ofPattern("MM/dd/yyyy");

    private WriteOffPage woPage;

    // Shared scenario state
    private String searchedPid = "";
    private String searchedNationalId = "";
    private String searchedFirstName = "";
    private String searchedLastName = "";
    private String searchedDob = "";
    private LocalDate rangeStart;
    private LocalDate rangeEnd;
    private String page1FirstClaim = "";
    private String enteredReason = "";
    private int attemptedCommentLen = 0;
    private String lastFeedback = "";
    private int duplicateRequestCount = 0;
    private String processedClaimId = "";
    private String processedCpt = "";
    private int preProcessedMatchingLines = 0;
    private String[] locatedStatusRow;

    private WriteOffPage page() {
        if (woPage == null) {
            woPage = new WriteOffPage(driver);
        }
        return woPage;
    }

    private String resolveBaseUrl() {
        String configured = ConfigReader.get("app.url");
        return (configured == null || configured.isBlank()) ? DEFAULT_BASE_URL : configured.replaceAll("/$", "");
    }

    /** HIPAA helper: masks patient names or national IDs in assertion failure logs. */
    private String maskPii(String raw) {
        if (raw == null || raw.isBlank()) {
            return "[EMPTY]";
        }
        String trimmed = raw.trim();
        if (trimmed.length() <= 2) {
            return "***";
        }
        return trimmed.charAt(0) + "***" + trimmed.charAt(trimmed.length() - 1);
    }

    private String syntheticReason() {
        return "QA-WO-" + FAKER.number().digits(5) + " Contractual write-off adjustment review";
    }

    // ==================== Background & Navigation ====================

    @Given("Staff user logs into Write-Off module with configured credentials")
    public void staff_user_logs_into_writeoff_module() throws InterruptedException {
        String baseUrl = resolveBaseUrl();
        browserLaunch();
        maximizeWindow();
        implicitlyWait(ConfigReader.getInt("wait.implicit"));
        enterApplnUrl(baseUrl + "/login");

        LoginPage loginPage = new LoginPage(driver);
        String username = ConfigReader.get("staff.username");
        String password = ConfigReader.get("staff.password");
        String displayName = ConfigReader.get("staff.displayName");
        loginPage.userNameAndPass(username, password);
        loginPage.clickBtn();
        Assert.assertEquals(loginPage.suicessMessage(displayName), displayName,
                "Staff login failed to reach dashboard.");

        woPage = new WriteOffPage(driver);
    }

    @When("User navigates to Reports Write-Off page")
    public void user_navigates_to_writeoff_page() {
        page().navigateToWriteOffPage();
    }

    @Then("Write-Off search page should load cleanly with all expected controls")
    public void writeoff_page_loads_cleanly() {
        Assert.assertTrue(page().areWriteOffControlsDisplayed(),
                "Write-Off search page did not render all expected controls. URL: " + getApplnUrl());
    }

    // ==================== Patient Search (TC_WO_002 to TC_WO_014) ====================

    @When("User searches patient in Write-Off using an existing Patient ID")
    public void search_patient_by_existing_pid() {
        page().openSearchPatient();
        String[] pat = page().discoverFirstExistingPatient();
        searchedPid = pat[0];
        page().clickPatientClear();
        page().enterSearchPatientId(searchedPid);
        page().clickPatientSearch();
    }

    @Then("Matching patient record should be displayed for the searched Patient ID")
    public void verify_patient_by_pid() {
        List<List<String>> rows = page().getPatientResultRows();
        Assert.assertFalse(rows.isEmpty(), "No patient rows returned for PID=" + searchedPid);
        boolean matched = rows.stream().anyMatch(r -> !r.isEmpty() && r.get(0).equals(searchedPid));
        Assert.assertTrue(matched, "Patient search results did not contain expected PID=" + searchedPid);
    }

    @When("User searches patient in Write-Off using an existing National ID")
    public void search_patient_by_existing_national_id() {
        page().openSearchPatient();
        String[] pat = page().discoverFirstExistingPatient();
        searchedPid = pat[0];
        searchedNationalId = pat[4];
        page().clickPatientClear();
        page().enterSearchNationalId(searchedNationalId);
        page().clickPatientSearch();
    }

    @Then("Matching patient record should be displayed for the searched National ID")
    public void verify_patient_by_national_id() {
        List<List<String>> rows = page().getPatientResultRows();
        Assert.assertFalse(rows.isEmpty(),
                "No patient rows returned for National ID=" + maskPii(searchedNationalId) + " (PID=" + searchedPid + ")");
        boolean matched = rows.stream().anyMatch(r -> r.size() > 3 && r.get(3).contains(searchedNationalId));
        Assert.assertTrue(matched,
                "Patient search results did not match National ID=" + maskPii(searchedNationalId));
    }

    @When("User searches patient in Write-Off using an existing First Name")
    public void search_patient_by_existing_first_name() {
        page().openSearchPatient();
        String[] pat = page().discoverFirstExistingPatient();
        searchedPid = pat[0];
        searchedFirstName = pat[1];
        page().clickPatientClear();
        page().enterSearchFirstName(searchedFirstName);
        page().clickPatientSearch();
    }

    @Then("Matching patient records should be displayed for the searched First Name")
    public void verify_patient_by_first_name() {
        List<List<String>> rows = page().getPatientResultRows();
        Assert.assertFalse(rows.isEmpty(),
                "No patient rows returned for First Name=" + maskPii(searchedFirstName) + " (PID=" + searchedPid + ")");
        boolean matched = rows.stream().anyMatch(r -> r.size() > 1
                && r.get(1).toLowerCase(Locale.ROOT).contains(searchedFirstName.toLowerCase(Locale.ROOT)));
        Assert.assertTrue(matched,
                "Patient search results did not match First Name=" + maskPii(searchedFirstName));
    }

    @When("User searches patient in Write-Off using an existing Last Name")
    public void search_patient_by_existing_last_name() {
        page().openSearchPatient();
        String[] pat = page().discoverFirstExistingPatient();
        searchedPid = pat[0];
        searchedLastName = pat[2];
        page().clickPatientClear();
        page().enterSearchLastName(searchedLastName);
        page().clickPatientSearch();
    }

    @Then("Matching patient records should be displayed for the searched Last Name")
    public void verify_patient_by_last_name() {
        List<List<String>> rows = page().getPatientResultRows();
        Assert.assertFalse(rows.isEmpty(),
                "No patient rows returned for Last Name=" + maskPii(searchedLastName) + " (PID=" + searchedPid + ")");
        boolean matched = rows.stream().anyMatch(r -> r.size() > 1
                && r.get(1).toLowerCase(Locale.ROOT).contains(searchedLastName.toLowerCase(Locale.ROOT)));
        Assert.assertTrue(matched,
                "Patient search results did not match Last Name=" + maskPii(searchedLastName));
    }

    @When("User searches patient in Write-Off using an existing Date of Birth")
    public void search_patient_by_existing_dob() {
        page().openSearchPatient();
        String[] pat = page().discoverFirstExistingPatient();
        searchedPid = pat[0];
        searchedDob = pat[3];
        page().clickPatientClear();
        page().enterSearchDob(searchedDob);
        page().clickPatientSearch();
    }

    @Then("Matching patient records should be displayed for the searched Date of Birth")
    public void verify_patient_by_dob() {
        List<List<String>> rows = page().getPatientResultRows();
        Assert.assertFalse(rows.isEmpty(),
                "No patient rows returned for DOB search (PID=" + searchedPid + ")");
        boolean matched = rows.stream().anyMatch(r -> r.size() > 2 && r.get(2).contains(searchedDob));
        Assert.assertTrue(matched,
                "Patient search results did not contain expected DOB match for PID=" + searchedPid);
    }

    @When("User searches patient in Write-Off using an existing SSN")
    public void search_patient_by_existing_ssn() {
        search_patient_by_existing_national_id();
    }

    @Then("Matching patient record should be displayed for the searched SSN")
    public void verify_patient_by_ssn() {
        verify_patient_by_national_id();
    }

    @When("User searches patient in Write-Off using combined Patient ID and Name criteria")
    public void search_patient_by_multiple_criteria() {
        page().openSearchPatient();
        String[] pat = page().discoverFirstExistingPatient();
        searchedPid = pat[0];
        searchedFirstName = pat[1];
        searchedLastName = pat[2];
        page().clickPatientClear();
        page().enterSearchPatientId(searchedPid);
        page().enterSearchFirstName(searchedFirstName);
        page().enterSearchLastName(searchedLastName);
        page().clickPatientSearch();
    }

    @Then("Matching patient record should satisfy all entered search criteria")
    public void verify_patient_by_multiple_criteria() {
        List<List<String>> rows = page().getPatientResultRows();
        Assert.assertFalse(rows.isEmpty(), "No patient rows returned for combined criteria PID=" + searchedPid);
        boolean matched = rows.stream().anyMatch(r -> r.size() > 1
                && r.get(0).equals(searchedPid)
                && r.get(1).toLowerCase(Locale.ROOT).contains(searchedFirstName.toLowerCase(Locale.ROOT))
                && r.get(1).toLowerCase(Locale.ROOT).contains(searchedLastName.toLowerCase(Locale.ROOT)));
        Assert.assertTrue(matched,
                "Combined patient search did not return matching record for PID=" + searchedPid);
    }

    @When("User searches patient in Write-Off with a synthetic non-existing Patient ID")
    public void search_patient_nonexisting_pid() {
        page().openSearchPatient();
        searchedPid = "9999" + FAKER.number().digits(6);
        page().enterSearchPatientId(searchedPid);
        page().clickPatientSearch();
    }

    @Then("Patient search should display zero records and a clear no-results message")
    public void verify_nonexisting_pid_no_results() {
        Assert.assertEquals(page().getPatientResultRowCount(), 0,
                "Expected 0 records for synthetic non-existing PID=" + searchedPid);
        String emptyMsg = page().getEmptyTableMessage();
        Assert.assertFalse(emptyMsg.isBlank(),
                "Expected a clear no-results message for PID=" + searchedPid + ", but none was displayed.");
    }

    @When("User searches patient in Write-Off with invalid National ID format {string}")
    public void search_patient_invalid_national_id(String invalidId) {
        page().openSearchPatient();
        page().enterSearchNationalId(invalidId);
        page().clickPatientSearch();
    }

    @Then("Invalid National ID search should be validated or return zero results stably")
    public void verify_invalid_national_id_handled() {
        Assert.assertTrue(page().isOnSelectPatientPage(), "Application navigated away unexpectedly on invalid National ID.");
        boolean hasValidation = !page().getInlineValidationErrors().isEmpty() || !page().getVisibleFeedbackMessages().isEmpty();
        Assert.assertTrue(hasValidation || page().getPatientResultRowCount() == 0,
                "DEF-WO-07: Invalid National ID ('@@@INVALID###') neither triggered validation nor returned 0 records (returned "
                        + page().getPatientResultRowCount() + " rows).");
    }

    @When("User submits patient search in Write-Off with blank criteria")
    public void search_patient_blank_criteria() {
        page().openSearchPatient();
        page().clickPatientClear();
        page().clickPatientSearch();
    }

    @Then("Blank patient search should follow defined behavior without auto-selecting a patient")
    public void verify_blank_patient_search_behavior() {
        Assert.assertTrue(page().isOnSelectPatientPage(),
                "Blank patient search unexpectedly left Select Patient screen (auto-selected a patient).");
        String fb = page().getVisibleFeedbackMessages().toLowerCase(Locale.ROOT);
        Assert.assertFalse(fb.contains("500") || fb.contains("internal server error"),
                "Blank patient search triggered a server error: " + fb);
    }

    @When("User searches patient in Write-Off with future Date of Birth {string}")
    public void search_patient_future_dob(String futureDob) {
        page().openSearchPatient();
        page().enterSearchDob(futureDob);
        page().clickPatientSearch();
    }

    @Then("Future Date of Birth search should be prevented or return validation or zero results")
    public void verify_future_dob_handled() {
        Assert.assertTrue(page().isOnSelectPatientPage(), "Application became unstable on future DOB search.");
        boolean hasValidation = !page().getInlineValidationErrors().isEmpty() || !page().getVisibleFeedbackMessages().isEmpty();
        Assert.assertTrue(hasValidation || page().getPatientResultRowCount() == 0,
                "Future DOB neither prevented search, showed validation, nor returned 0 records.");
    }

    @When("User opens Search Patient panel and closes it without selecting a patient")
    public void open_and_close_search_patient() {
        page().openSearchPatient();
        page().closeSearchPatient();
    }

    @Then("User should return to Write-Off page with no patient selected")
    public void verify_returned_no_patient_selected() {
        Assert.assertTrue(page().isOnWriteOffPage(),
                "DEF-WO-08: Clicking Cancel in Search Patient redirected to '" + getApplnUrl()
                        + "' instead of returning to Write-Off page (/reports/writeoff/search).");
        Assert.assertTrue(page().getWriteOffSelectedPatientId().isBlank(),
                "Expected Patient ID to remain empty after closing Search Patient without selection.");
    }

    @When("User enters patient search criteria and clicks Clear")
    public void enter_patient_criteria_and_clear() {
        page().openSearchPatient();
        page().enterSearchPatientId("1000" + FAKER.number().digits(5));
        page().enterSearchFirstName("SynthFirst");
        page().enterSearchLastName("SynthLast");
        page().clickPatientClear();
    }

    @Then("Patient search fields should reset to empty values")
    public void verify_patient_fields_cleared() {
        Assert.assertTrue(page().getSearchPatientIdValue().isEmpty(), "Patient ID was not cleared.");
        Assert.assertTrue(page().getSearchFirstNameValue().isEmpty(), "First Name was not cleared.");
        Assert.assertTrue(page().getSearchLastNameValue().isEmpty(), "Last Name was not cleared.");
    }

    // ==================== Write-Off Search & Pagination (TC_WO_015 to TC_WO_019) ====================

    @When("User selects a valid Start Date one year ago and submits Write-Off search")
    public void select_start_date_and_submit() {
        rangeStart = LocalDate.now().minusYears(1);
        rangeEnd = LocalDate.now();
        page().setStartDate(rangeStart);
        page().clickWriteOffSubmitAndWait();
    }

    @Then("Write-Off search results should display unpaid claims correctly")
    public void verify_writeoff_results_displayed() {
        Assert.assertTrue(page().isResultsCardVisible(), "Unpaid Claims Selection card did not appear.");
        Assert.assertTrue(page().getWriteOffRowCount() > 0,
                "Expected unpaid claims for valid Start Date=" + rangeStart + ", found 0.");
    }

    @When("User submits Write-Off search for valid date range from one year ago to today")
    public void submit_writeoff_valid_date_range() {
        rangeStart = LocalDate.now().minusYears(1);
        rangeEnd = LocalDate.now();
        page().setStartDate(rangeStart);
        page().setEndDate(rangeEnd);
        page().clickWriteOffSubmitAndWait();
    }

    @Then("All returned Write-Off claims should fall within the selected date range")
    public void verify_all_claims_within_date_range() {
        List<List<String>> rows = page().getWriteOffRows();
        Assert.assertFalse(rows.isEmpty(), "No Write-Off claims returned for valid date range.");
        for (List<String> row : rows) {
            String dosStr = row.get(3).trim();
            if (!dosStr.isEmpty() && dosStr.matches("\\d{2}/\\d{2}/\\d{4}")) {
                LocalDate dos = LocalDate.parse(dosStr, UI_DATE_FMT);
                Assert.assertTrue(!dos.isBefore(rangeStart) && !dos.isAfter(rangeEnd),
                        "Claim ID " + row.get(1) + " has DOS " + dosStr
                                + " outside selected range [" + rangeStart + " .. " + rangeEnd + "].");
            }
        }
    }

    @When("User submits Write-Off search with Start Date later than End Date")
    public void submit_writeoff_inverted_date_range() {
        LocalDate later = LocalDate.now();
        LocalDate earlier = LocalDate.now().minusYears(1);
        page().setStartDate(later);
        page().setEndDate(earlier);
        page().clickWriteOffSubmitAndWait();
        lastFeedback = page().getVisibleFeedbackMessages();
    }

    @Then("System should display validation or prevent inverted Write-Off date range")
    public void verify_inverted_date_range_rejected() {
        boolean hasValidation = !page().getInlineValidationErrors().isEmpty()
                || (lastFeedback != null && !lastFeedback.isBlank());
        Assert.assertTrue(hasValidation,
                "DEF-WO-01: Write-Off search accepted Start Date later than End Date without displaying any date-range validation message.");
    }

    @When("User submits Write-Off search for date range {string} to {string} with no data")
    public void submit_writeoff_no_data_date_range(String startIso, String endIso) {
        page().setStartDate(LocalDate.parse(startIso));
        page().setEndDate(LocalDate.parse(endIso));
        page().clickWriteOffSubmitAndWait();
    }

    @Then("Write-Off search should display zero claims and no-data message")
    public void verify_writeoff_zero_claims_no_data() {
        Assert.assertEquals(page().getWriteOffRowCount(), 0,
                "Expected 0 claims for empty historical date range.");
        String emptyMsg = page().getEmptyTableMessage();
        Assert.assertFalse(emptyMsg.isBlank(),
                "Expected 'No unpaid claims found for selected criteria.' message, but empty text was blank.");
    }

    @When("User submits default Write-Off search")
    public void submit_default_writeoff_search() {
        page().clickWriteOffSubmitAndWait();
    }

    @When("User submits default Write-Off search and navigates to result page 2")
    public void submit_default_and_goto_page2() {
        page().clickWriteOffSubmitAndWait();
        List<List<String>> p1 = page().getWriteOffRows();
        Assert.assertFalse(p1.isEmpty(), "Default Write-Off search returned 0 rows.");
        page1FirstClaim = p1.get(0).get(1) + "|" + p1.get(0).get(2);
        Assert.assertTrue(page().hasNextPaginationPage(),
                "Expected multi-page Write-Off results for pagination check.");
        page().clickPaginationPage(2);
    }

    @Then("Write-Off result pagination should advance to page 2 and display next page records")
    public void verify_pagination_page2() {
        Assert.assertEquals(page().getActivePaginationPage(), "2",
                "Active pagination page did not advance to 2.");
        List<List<String>> p2 = page().getWriteOffRows();
        Assert.assertFalse(p2.isEmpty(), "Page 2 of Write-Off results displayed 0 rows.");
        String p2FirstClaim = p2.get(0).get(1) + "|" + p2.get(0).get(2);
        Assert.assertNotEquals(p2FirstClaim, page1FirstClaim,
                "Page 2 displayed the exact same first claim/CPT as Page 1 (" + page1FirstClaim + ").");
    }

    // ==================== Selection & Validation (TC_WO_020 to TC_WO_026) ====================

    @When("User submits default Write-Off search and selects {int} eligible record")
    public void submit_and_select_one_record(int count) {
        submit_and_select_multiple_records(count);
    }

    @When("User submits default Write-Off search and selects {int} eligible records")
    public void submit_and_select_multiple_records(int count) {
        page().clickWriteOffSubmitAndWait();
        Assert.assertTrue(page().getWriteOffRowCount() >= count,
                "Expected at least " + count + " Write-Off records, found: " + page().getWriteOffRowCount());
        for (int i = 0; i < count; i++) {
            page().selectWriteOffRowByIndex(i);
        }
    }

    @Then("Exactly {int} Write-Off record checkbox should be selected")
    public void verify_single_checkbox_selected(int expected) {
        verify_multiple_checkboxes_selected(expected);
    }

    @Then("Exactly {int} Write-Off record checkboxes should be selected")
    public void verify_multiple_checkboxes_selected(int expected) {
        Assert.assertEquals(page().getSelectedWriteOffRowCount(), expected,
                "Selected Write-Off row count mismatch.");
        for (int i = 0; i < expected; i++) {
            Assert.assertTrue(page().isWriteOffRowCheckboxSelected(i),
                    "Expected row index " + i + " to be checked.");
        }
    }

    @When("User submits default Write-Off search and clicks Apply Write-Off without selecting any record")
    public void apply_writeoff_without_selection() {
        page().clickWriteOffSubmitAndWait();
        Assert.assertTrue(page().getWriteOffRowCount() > 0, "Expected Write-Off records to render Apply button.");
        Assert.assertEquals(page().getSelectedWriteOffRowCount(), 0, "Expected 0 rows selected initially.");
        page().clickApplyWriteOff();
        lastFeedback = page().waitForFeedbackOutcome();
    }

    @Then("System should prevent write-off and display a selection validation warning")
    public void verify_selection_validation_warning() {
        Assert.assertFalse(page().didWriteOffSucceed(lastFeedback),
                "Write-Off unexpectedly succeeded without any selected record!");
        Assert.assertTrue(lastFeedback.toLowerCase(Locale.ROOT).contains("select at least one")
                        || lastFeedback.toLowerCase(Locale.ROOT).contains("select"),
                "Expected selection validation warning toast, got: " + lastFeedback);
    }

    @When("User submits default Write-Off search and locates a Paid status record")
    public void locate_paid_status_record() {
        page().clickWriteOffSubmitAndWait();
        locatedStatusRow = page().findRowByStatusAcrossPages("Paid", 25);
        Assert.assertNotNull(locatedStatusRow, "No Paid status record found in Write-Off results.");
    }

    @Then("Ineligible Paid status record should not be selectable for write-off")
    public void verify_paid_record_ineligible() {
        int rowIdx = Integer.parseInt(locatedStatusRow[0]);
        boolean disabled = page().isWriteOffRowCheckboxDisabled(rowIdx);
        Assert.assertTrue(disabled,
                "DEF-WO-02: Ineligible 'Paid' Claim ID " + locatedStatusRow[1]
                        + " (CPT " + locatedStatusRow[2] + ") has an enabled checkbox and can be selected for Write-Off.");
    }

    @When("User submits default Write-Off search and enters a valid synthetic write-off reason")
    public void enter_valid_writeoff_reason() {
        page().clickWriteOffSubmitAndWait();
        Assert.assertTrue(page().getWriteOffRowCount() > 0, "Expected Write-Off rows to render comments field.");
        enteredReason = syntheticReason();
        page().enterWriteOffComments(enteredReason);
    }

    @Then("Write-Off comments field should accept and retain the entered reason")
    public void verify_writeoff_reason_retained() {
        Assert.assertEquals(page().getWriteOffCommentsValue(), enteredReason,
                "Write-Off comments textarea did not retain the entered synthetic reason.");
    }

    @When("User submits default Write-Off search and applies Write-Off with blank reason")
    public void apply_writeoff_with_blank_reason() {
        page().clickWriteOffSubmitAndWait();
        Assert.assertTrue(page().getWriteOffRowCount() > 0, "Expected Write-Off rows.");
        page().selectWriteOffRowByIndex(0);
        page().enterWriteOffComments("");
        page().clickApplyWriteOff();
        lastFeedback = page().waitForFeedbackOutcome();
    }

    @Then("System should block Write-Off submission when reason is blank")
    public void verify_blank_reason_blocked() {
        Assert.assertFalse(page().didWriteOffSucceed(lastFeedback),
                "DEF-WO-03: Application allowed Apply Write-Off with blank Write-Off Comments instead of requiring a reason. Feedback: "
                        + lastFeedback);
    }

    @When("User submits default Write-Off search and enters an over-length unsupported write-off comment")
    public void enter_overlength_unsupported_comment() {
        page().clickWriteOffSubmitAndWait();
        Assert.assertTrue(page().getWriteOffRowCount() > 0, "Expected Write-Off rows.");
        StringBuilder sb = new StringBuilder("<script>alert('xss')</script> ");
        while (sb.length() < 2500) {
            sb.append("OVERLENGTH-BOUNDARY-TEST-DATA ");
        }
        attemptedCommentLen = sb.length();
        page().enterWriteOffComments(sb.toString());
    }

    @Then("Write-Off comments field should enforce a maximum length or reject unsupported input")
    public void verify_overlength_comment_restricted() {
        int maxAttr = page().getWriteOffCommentsMaxLength();
        String actual = page().getWriteOffCommentsValue();
        boolean lengthRestricted = (maxAttr > 0 && actual.length() <= maxAttr) || actual.length() < attemptedCommentLen;
        boolean scriptSanitized = !actual.contains("<script>");
        Assert.assertTrue(lengthRestricted || scriptSanitized,
                "DEF-WO-04: Write-Off Comments textarea has no maxlength limit (maxlength=" + maxAttr
                        + ") and accepted " + actual.length() + " chars including raw <script> markup without restriction.");
    }

    // ==================== Write-Off Processing & Workflows (TC_WO_027 to TC_WO_033) ====================

    @When("User submits default Write-Off search and applies Write-Off to an eligible record with valid reason")
    public void apply_writeoff_to_eligible_record() {
        page().clickWriteOffSubmitAndWait();
        List<List<String>> rows = page().getWriteOffRows();
        Assert.assertFalse(rows.isEmpty(), "Expected eligible Write-Off records.");
        processedClaimId = rows.get(0).get(1);
        processedCpt = rows.get(0).get(2);
        preProcessedMatchingLines = (int) rows.stream()
                .filter(r -> r.get(1).equals(processedClaimId) && r.get(2).equals(processedCpt))
                .count();
        page().selectWriteOffRowByIndex(0);
        page().enterWriteOffComments(syntheticReason());
        page().clickApplyWriteOff();
        lastFeedback = page().waitForFeedbackOutcome();
    }

    @Then("Write-Off submission should succeed with confirmation feedback")
    public void verify_writeoff_succeeded() {
        Assert.assertTrue(page().didWriteOffSucceed(lastFeedback),
                "Expected Write-Off success confirmation for Claim ID " + processedClaimId
                        + ", got: " + lastFeedback);
    }

    @When("User submits default Write-Off search and applies Write-Off to a record in status {string}")
    public void apply_writeoff_by_status(String status) {
        page().clickWriteOffSubmitAndWait();
        locatedStatusRow = page().findRowByStatusAcrossPages(status, 25);
        Assert.assertNotNull(locatedStatusRow,
                "No Write-Off record found with status '" + status + "' across search pages.");
        int rowIdx = Integer.parseInt(locatedStatusRow[0]);
        processedClaimId = locatedStatusRow[1];
        page().selectWriteOffRowByIndex(rowIdx);
        page().enterWriteOffComments(syntheticReason() + " [Status: " + status + "]");
        page().clickApplyWriteOff();
        lastFeedback = page().waitForFeedbackOutcome();
    }

    @Then("System should process the {string} record and display workflow outcome feedback")
    public void verify_status_workflow_outcome(String status) {
        Assert.assertFalse(lastFeedback.isBlank(),
                "No outcome feedback displayed after submitting Write-Off for status '" + status
                        + "' (Claim ID " + processedClaimId + ").");
        Assert.assertFalse(lastFeedback.toLowerCase(Locale.ROOT).contains("500"),
                "Unexpected server error for status '" + status + "': " + lastFeedback);
    }

    @When("User submits default Write-Off search and rapidly double-clicks Apply Write-Off on a selected record")
    public void double_click_apply_writeoff() {
        page().clickWriteOffSubmitAndWait();
        Assert.assertTrue(page().getWriteOffRowCount() > 0, "Expected Write-Off records for double-click test.");
        page().selectWriteOffRowByIndex(0);
        page().enterWriteOffComments(syntheticReason() + " [DoubleClickCheck]");
        duplicateRequestCount = page().doubleClickApplyWriteOffAndCountRequests();
        lastFeedback = page().waitForFeedbackOutcome();
    }

    @Then("Only a single write-off submission request should be sent")
    public void verify_single_writeoff_request() {
        Assert.assertTrue(duplicateRequestCount <= 1,
                "DEF-WO-05: Rapid double-click on Apply Write-Off fired " + duplicateRequestCount
                        + " concurrent POST /writeoff/save requests instead of preventing duplicate submission.");
    }

    @When("User simulates a server failure during Write-Off submission for a selected record")
    public void simulate_server_failure_writeoff() {
        page().clickWriteOffSubmitAndWait();
        Assert.assertTrue(page().getWriteOffRowCount() > 0, "Expected Write-Off records for failure test.");
        page().selectWriteOffRowByIndex(0);
        page().enterWriteOffComments(syntheticReason() + " [Simulated500]");
        page().simulateServerFailureOnWriteOffSave();
        page().clickApplyWriteOff();
        lastFeedback = page().waitForFeedbackOutcome();
    }

    @Then("Write-Off page should display an error without false success and keep data consistent")
    public void verify_server_failure_handled_cleanly() {
        Assert.assertFalse(page().didWriteOffSucceed(lastFeedback),
                "Application displayed false success toast on simulated 500 failure! Feedback: " + lastFeedback);
        Assert.assertFalse(lastFeedback.isBlank(),
                "No error toast was displayed on simulated 500 server failure.");
        Assert.assertTrue(page().getWriteOffRowCount() > 0,
                "Table rows disappeared despite failed Write-Off submission.");
    }

    @When("User searches again for the processed Write-Off Claim ID")
    public void search_again_for_processed_claim() {
        Assert.assertTrue(page().didWriteOffSucceed(lastFeedback),
                "Write-Off did not succeed prior to post-submission verification: " + lastFeedback);
        page().enterClaimId(processedClaimId);
        page().clickWriteOffSubmitAndWait();
    }

    @Then("Processed Write-Off record should not remain available for duplicate processing")
    public void verify_processed_record_updated() {
        List<List<String>> afterRows = page().getWriteOffRows();
        long remainingSameLine = afterRows.stream()
                .filter(r -> r.get(1).equals(processedClaimId) && r.get(2).equals(processedCpt))
                .count();
        Assert.assertTrue(remainingSameLine < preProcessedMatchingLines || remainingSameLine == 0,
                "DEF-WO-06: Processed Claim ID " + processedClaimId + " (CPT " + processedCpt
                        + ") still appears unchanged in Unpaid Claims Selection after successful Write-Off (before="
                        + preProcessedMatchingLines + ", after=" + remainingSameLine + ").");
    }

    // ==================== Navigation & Usability (TC_WO_034 to TC_WO_036) ====================

    @When("User clicks Go Back arrow from Write-Off page")
    public void click_go_back_from_writeoff() {
        page().clickGoBack();
    }

    @Then("Application should return cleanly to the previous page")
    public void verify_returned_to_previous_page() {
        Assert.assertFalse(getApplnUrl().contains("/reports/writeoff/search"),
                "Go Back button did not navigate away from Write-Off page. URL: " + getApplnUrl());
    }

    @When("User opens Search Patient and uses browser Back navigation")
    public void open_search_patient_and_browser_back() {
        page().openSearchPatient();
        page().browserBack();
    }

    @Then("Write-Off page should remain usable with no duplicate write-off action triggered")
    public void verify_usable_after_browser_back() {
        Assert.assertTrue(page().areWriteOffControlsDisplayed(),
                "Write-Off page was not cleanly restored after browser Back. URL: " + getApplnUrl());
        String fb = page().getVisibleFeedbackMessages();
        Assert.assertFalse(page().didWriteOffSucceed(fb),
                "Browser Back unexpectedly triggered a Write-Off submission: " + fb);
    }

    @Then("User should be able to scroll smoothly down and up and access lower Write-Off controls")
    public void verify_scroll_and_lower_controls() {
        Assert.assertTrue(page().getWriteOffRowCount() > 0, "Expected Write-Off rows to render lower controls.");
        Assert.assertTrue(page().verifySmoothScrollAndLowerControlsAccessible(),
                "Lower Write-Off controls (Comments / Apply Write-Off) or upper Submit control were not accessible after scrolling.");
    }
}
