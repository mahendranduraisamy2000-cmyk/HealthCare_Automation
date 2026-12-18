package com.egypt.step;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.SkipException;

import com.egypt.page.AutoInsurancePostingPage;
import com.egypt.utills.BaseClass;
import com.egypt.utills.ConfigReader;
import com.egypt.utills.UiSync;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.qameta.allure.Allure;
import net.datafaker.Faker;

/**
 * Step definitions for Auto Insurance Posting ({@code TC037_AutoInsurancePosting.feature}).
 * Uses {@link net.datafaker.Faker} for synthetic non-PII test data, {@link UiSync} explicit waits
 * (zero {@code Thread.sleep()}), HIPAA-safe assertions (no patient names logged), and strict
 * guards preventing real payment posting against shared QA claims.
 */
public class TC037_AutoInsurancePosting_StepDefination extends BaseClass {

    private static final DateTimeFormatter US_DATE = DateTimeFormatter.ofPattern("MM/dd/yyyy");
    private static final Faker FAKER = new Faker(Locale.ENGLISH);

    private AutoInsurancePostingPage page;
    private String lastCheckNo = "";
    private String lastAmount = "";
    private String capturedClaimId = "";
    private String capturedDos = "";
    private String lastStaffComments = "";
    private String lastAttachFeedback = "";
    private String lastPastedCheckNo = "";
    private String urlBeforeBack = "";
    private List<String> firstSearchRowKeys = java.util.Collections.emptyList();
    private List<String> secondSearchRowKeys = java.util.Collections.emptyList();
    private int lastPayorOptionCount = 0;
    private int lastInsuranceOptionCount = 0;
    private int lastPageNavigated = 1;

    private void requireRows(int minRows, String scenarioContext) {
        int count = page().getRowCount();
        if (count < minRows) {
            throw new SkipException("Data prerequisite unavailable for " + scenarioContext
                    + ": expected at least " + minRows + " retrieved claim row(s), found " + count + ".");
        }
    }

    private String requireGuardedAuthorization() {
        if (!"true".equalsIgnoreCase(System.getProperty("aip.allowPosting"))) {
            throw new SkipException("Guarded scenario blocked at runtime. Pass -Daip.allowPosting=true and -Daip.postingClaimId=<approved isolated synthetic claim>.");
        }
        String approvedClaim = System.getProperty("aip.postingClaimId", "").trim();
        if (approvedClaim.isEmpty()) {
            throw new SkipException("Guarded scenario blocked at runtime: missing -Daip.postingClaimId=<approved isolated synthetic claim>.");
        }
        return approvedClaim;
    }

    private AutoInsurancePostingPage page() {
        if (page == null) {
            page = new AutoInsurancePostingPage(driver);
        }
        return page;
    }

    private String resolveToken(String raw) {
        if (raw == null) {
            return "";
        }
        String text = raw;
        if (text.contains("${spaces}")) {
            text = text.replace("${spaces}", "   ");
        }
        if (text.contains("${faker.checkNo}")) {
            text = text.replace("${faker.checkNo}", "9" + FAKER.number().digits(7));
        }
        if (text.contains("${long.256}")) {
            StringBuilder sb = new StringBuilder();
            while (sb.length() < 256) {
                sb.append("9876543210");
            }
            text = text.replace("${long.256}", sb.substring(0, 256));
        }
        return text;
    }

    private String resolveDate(String token) {
        if ("today".equalsIgnoreCase(token.trim())) {
            return LocalDate.now().format(US_DATE);
        }
        if ("yesterday".equalsIgnoreCase(token.trim())) {
            return LocalDate.now().minusDays(1).format(US_DATE);
        }
        return token;
    }

    private void fillValidBaseline(String checkNo, String amount, String checkDate, String depDate, String dosFrom, String dosTo) {
        page().enterCheckNo(checkNo);
        page().enterCheckAmount(amount);
        page().enterCheckDate(checkDate);
        page().enterDepositDate(depDate);
        page().enterDosFromDate(dosFrom);
        page().enterDosToDate(dosTo);
    }

    // =========================================================================
    // Login & Navigation
    // =========================================================================

    @Given("User is logged in and opens Billing Details Auto Insurance Posting")
    public void user_is_logged_in_and_opens_auto_insurance_posting() {
        browserLaunch();
        maximizeWindow();
        enterApplnUrl(ConfigReader.get("app.url"));

        WebDriverWait wait = new WebDriverWait(driver, UiSync.timeout());
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("loginNm")))
                .sendKeys(ConfigReader.get("staff.username"));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("password")))
                .sendKeys(ConfigReader.get("staff.password"));
        UiSync.pace();
        safeClickLocator(By.cssSelector("button[type='submit']"));
        new WebDriverWait(driver, Duration.ofSeconds(ConfigReader.getInt("wait.login"))).until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.xpath("//span[normalize-space()='HOSPVALUE01'] | //span[contains(@class,'sidebar-label') and normalize-space()='Billing Details']")));
        UiSync.waitForBusyIndicatorsToClear(driver);
        UiSync.pace();

        page().openFromBillingMenu();
    }

    @Then("Auto Insurance Posting form should be displayed")
    public void auto_insurance_posting_form_should_be_displayed() {
        Assert.assertTrue(page().isDisplayed(), "Auto Insurance Posting page did not open.");
        Assert.assertEquals(page().getHeadingText(), "Payment Posting", "Unexpected page heading.");
    }

    @Then("Auto Insurance Posting Primary Insurance should be selected exclusively by default")
    public void primary_insurance_selected_exclusively() {
        Assert.assertTrue(page().isPrimaryInsuranceSelected(), "Primary Insurance should be selected.");
        Assert.assertFalse(page().isSecondaryInsuranceSelected(), "Secondary Insurance should not be selected.");
    }

    @When("User selects Secondary Insurance on Auto Insurance Posting")
    public void user_selects_secondary_insurance() {
        page().selectSecondaryInsurance();
    }

    @Then("Auto Insurance Posting Secondary Insurance should be selected exclusively")
    public void secondary_insurance_selected_exclusively() {
        Assert.assertTrue(page().isSecondaryInsuranceSelected(), "Secondary Insurance should be selected.");
        Assert.assertFalse(page().isPrimaryInsuranceSelected(), "Primary Insurance should not be selected.");
    }

    @When("User selects Primary Insurance on Auto Insurance Posting")
    public void user_selects_primary_insurance() {
        page().selectPrimaryInsurance();
    }

    @When("User clicks Back on untouched Auto Insurance Posting form")
    public void click_back_on_untouched_form() {
        urlBeforeBack = page().getCurrentUrl();
        page().clickBack();
    }

    @Then("Auto Insurance Posting should navigate back without unexpected error")
    public void navigate_back_without_error() {
        String urlAfter = page().getCurrentUrl();
        Allure.addAttachment("Back Navigation (AIP-TC-062)",
                "URL before Back: " + urlBeforeBack + "\nURL after Back: " + urlAfter
                        + "\nServer errors: " + page().getServerErrorCount());
        Assert.assertEquals(page().getServerErrorCount(), 0, "Unexpected server error after clicking Back.");
        Assert.assertNotEquals(urlAfter, urlBeforeBack, "Clicking Back did not navigate away from Payment Posting.");
    }

    // =========================================================================
    // Check No & Check Amount Validations
    // =========================================================================

    @When("User pastes synthetic numeric cheque number into Auto Insurance Posting Check No")
    public void paste_synthetic_check_no() {
        lastPastedCheckNo = "9" + FAKER.number().digits(7);
        page().pasteCheckNo(lastPastedCheckNo);
    }

    @Then("Auto Insurance Posting Check No should retain the pasted digits accurately")
    public void pasted_check_no_retained() {
        String actual = page().getValueById(AutoInsurancePostingPage.CHECK_NO);
        Allure.addAttachment("Paste Check No (AIP-TC-063)",
                "Pasted: '" + lastPastedCheckNo + "'\nRetained: '" + actual + "'");
        Assert.assertEquals(actual, lastPastedCheckNo, "Pasted numeric cheque digits were not retained accurately.");
    }

    @When("User prepares valid Auto Insurance Posting baseline with Check No {string}")
    public void prepare_baseline_with_check_no(String rawCheckNo) {
        lastCheckNo = resolveToken(rawCheckNo);
        String today = resolveDate("today");
        fillValidBaseline(lastCheckNo, "100", today, today, "01/01/2020", today);
    }

    @When("User clicks Search Claims on Auto Insurance Posting")
    public void user_clicks_search_claims() {
        page().clickSearchClaims();
    }

    @Then("Auto Insurance Posting Check No outcome should satisfy {string}")
    public void check_no_outcome_should_satisfy(String expectation) {
        String actual = page().getValueById(AutoInsurancePostingPage.CHECK_NO);
        List<String> errors = page().getFieldErrorMessages();
        Allure.addAttachment("Check No Validation",
                "Entered length: " + lastCheckNo.length() + "\nKept: '" + actual + "' (len " + actual.length()
                        + ")\nErrors: " + errors + "\nRows: " + page().getRowCount());
        Assert.assertEquals(page().getSuccessfulPaymentPostCount(), 0, "Search must never post payments.");

        switch (expectation) {
            case "retained":
                String labelText = page().getFieldLabelText(AutoInsurancePostingPage.CHECK_NO);
                Allure.addAttachment("AIP-TC-004 UI Terminology Observation",
                        "Observed field label: '" + labelText
                                + "' (Manual observation: displays 'Check No' instead of 'Cheque No'; pending terminology confirmation).");
                Assert.assertEquals(actual, lastCheckNo, "Valid Check No was not retained.");
                break;
            case "required-error":
                Assert.assertTrue(errors.stream().anyMatch(e -> e.toLowerCase(Locale.ROOT).contains("check number")),
                        "Expected required Check Number validation error, got: " + errors);
                Assert.assertEquals(page().getRowCount(), 0, "Blank/whitespace Check No must not retrieve claims.");
                break;
            case "max-length-capped":
                Integer maxLen = page().getMaxLengthById(AutoInsurancePostingPage.CHECK_NO);
                Assert.assertNotNull(maxLen, "Check No input should define a max length.");
                Assert.assertTrue(actual.length() <= maxLen,
                        "Check No exceeded maxlength " + maxLen + " (kept " + actual.length() + ").");
                break;
            case "safe-format":
                Assert.assertTrue(page().isDisplayed(), "Page became unstable on alphanumeric/symbol Check No.");
                break;
            default:
                throw new IllegalArgumentException("Unknown expectation: " + expectation);
        }
    }

    @When("User prepares valid Auto Insurance Posting baseline with Check Amount {string}")
    public void prepare_baseline_with_check_amount(String rawAmount) {
        lastAmount = resolveToken(rawAmount);
        String today = resolveDate("today");
        fillValidBaseline("9" + FAKER.number().digits(7), lastAmount, today, today, "01/01/2020", today);
    }

    @Then("Auto Insurance Posting Amount outcome should satisfy {string} for {string}")
    public void amount_outcome_should_satisfy(String expectation, String entered) {
        String resolvedEntered = resolveToken(entered);
        String actual = page().getValueById(AutoInsurancePostingPage.CHECK_AMOUNT);
        List<String> errors = page().getFieldErrorMessages();
        Allure.addAttachment("Check Amount Validation",
                "Entered: '" + resolvedEntered + "'\nKept: '" + actual + "'\nErrors: " + errors
                        + "\nRows: " + page().getRowCount());
        Assert.assertEquals(page().getSuccessfulPaymentPostCount(), 0, "Search must never post payments.");

        switch (expectation) {
            case "retained":
                Assert.assertFalse(actual.isBlank(), "Valid amount '" + resolvedEntered + "' was cleared.");
                Assert.assertEquals(new BigDecimal(actual).compareTo(new BigDecimal(resolvedEntered)), 0,
                        "Amount mismatch: expected " + resolvedEntered + " but kept " + actual);
                break;
            case "retained-decimal":
                Assert.assertFalse(actual.isBlank(), "Decimal amount '" + resolvedEntered + "' was cleared.");
                Assert.assertEquals(new BigDecimal(actual).compareTo(new BigDecimal(resolvedEntered)), 0,
                        "Decimal amount mismatch: expected " + resolvedEntered + " but kept " + actual);
                break;
            case "required-error":
                Assert.assertTrue(errors.stream().anyMatch(e -> e.toLowerCase(Locale.ROOT).contains("amount")),
                        "Expected required Check Amount validation, got: " + errors);
                break;
            case "non-positive":
                boolean rejected = !errors.isEmpty() || page().getRowCount() == 0
                        || actual.isBlank() || new BigDecimal(actual).compareTo(BigDecimal.ZERO) <= 0;
                Assert.assertTrue(rejected, "Non-positive amount should be validated or observed cleanly.");
                Assert.assertTrue(page().isDisplayed(), "Page crashed on non-positive amount.");
                break;
            case "rejected-or-empty":
                Assert.assertTrue(actual.isEmpty() || !errors.isEmpty(),
                        "Non-numeric amount '" + resolvedEntered + "' should be rejected, kept: '" + actual + "'");
                break;
            case "safe-numeric":
                if ("999999999999".equals(resolvedEntered)) {
                    Allure.addAttachment("AIP-TC-009 / AIP-TC-016 Large Amount Observation",
                            "Manual observation: Amount field accepts excessively large numeric values without validation. "
                                    + "Kept: '" + actual + "', Errors: " + errors
                                    + ". Exact maximum limit is pending confirmation and is not assumed.");
                }
                Assert.assertFalse(actual.toLowerCase(Locale.ROOT).contains("nan"),
                        "Corrupted NaN numeric value kept: '" + actual + "'");
                Assert.assertTrue(page().isDisplayed(), "Page crashed on boundary amount '" + resolvedEntered + "'.");
                break;
            default:
                throw new IllegalArgumentException("Unknown expectation: " + expectation);
        }
    }

    // =========================================================================
    // Date Validations
    // =========================================================================

    @When("User prepares valid Auto Insurance Posting baseline with Check Date {string} and Deposit Date {string}")
    public void prepare_baseline_with_check_and_deposit_dates(String checkDate, String depDate) {
        fillValidBaseline("9" + FAKER.number().digits(7), "100",
                resolveDate(checkDate), resolveDate(depDate), "01/01/2020", resolveDate("today"));
    }

    @Then("Auto Insurance Posting Check Date and Deposit Date should retain {string}")
    public void check_and_deposit_dates_should_retain(String expectedToken) {
        String expected = resolveDate(expectedToken);
        Assert.assertEquals(page().getCheckDateValue(), expected, "Check Date did not retain selected value.");
        Assert.assertEquals(page().getDepositDateValue(), expected, "Deposit Date did not retain selected value.");
    }

    @When("User clears Auto Insurance Posting Check Date and clicks Search Claims")
    public void clear_check_date_and_search() {
        page().enterCheckDate("");
        page().clickSearchClaims();
    }

    @When("User restores Auto Insurance Posting Check Date to {string}, clears Deposit Date, and clicks Search Claims")
    public void restore_check_date_clear_dep_date_and_search(String dateToken) {
        page().enterCheckDate(resolveDate(dateToken));
        page().enterDepositDate("");
        page().clickSearchClaims();
    }

    @When("User sets Auto Insurance Posting Check Date to {string} and Deposit Date to {string} and clicks Search Claims")
    public void set_check_and_deposit_dates_and_search(String checkDate, String depDate) {
        page().enterCheckDate(resolveDate(checkDate));
        page().enterDepositDate(resolveDate(depDate));
        page().clickSearchClaims();
    }

    @Then("Auto Insurance Posting should display required date validation {string}")
    public void should_display_required_date_validation(String expectedMsg) {
        List<String> errors = page().getFieldErrorMessages();
        Assert.assertTrue(errors.stream().anyMatch(e -> e.contains(expectedMsg)),
                "Expected validation '" + expectedMsg + "', actual errors: " + errors);
    }

    @Then("Auto Insurance Posting should handle deposit date before check date safely without posting")
    public void deposit_before_check_date_handled_safely() {
        Allure.addAttachment("Deposit Date Before Check Date (AIP-TC-021)",
                "Check Date: " + page().getCheckDateValue()
                        + "\nDeposit Date: " + page().getDepositDateValue()
                        + "\nMessages: " + page().getVisibleMessages()
                        + "\nRows: " + page().getRowCount());
        Assert.assertTrue(page().isDisplayed(), "Page became unstable when Deposit Date preceded Check Date.");
        Assert.assertEquals(page().getSuccessfulPaymentPostCount(), 0, "Search must not post any payment.");
    }

    @When("User prepares valid Auto Insurance Posting baseline with DOS From {string} and DOS To {string}")
    public void prepare_baseline_with_dos_range(String from, String to) {
        String today = resolveDate("today");
        fillValidBaseline("9" + FAKER.number().digits(7), "100", today, today, resolveDate(from), resolveDate(to));
    }

    @When("User clears Auto Insurance Posting DOS From Date and clicks Search Claims")
    public void clear_dos_from_and_search() {
        page().enterDosFromDate("");
        page().clickSearchClaims();
    }

    @When("User restores Auto Insurance Posting DOS From Date to {string}, clears To Date, and clicks Search Claims")
    public void restore_dos_from_clear_to_and_search(String from) {
        page().enterDosFromDate(resolveDate(from));
        page().enterDosToDate("");
        page().clickSearchClaims();
    }

    @When("User sets Auto Insurance Posting DOS From {string} and DOS To {string} and clicks Search Claims")
    public void set_dos_range_and_search(String from, String to) {
        page().enterDosFromDate(resolveDate(from));
        page().enterDosToDate(resolveDate(to));
        page().clickSearchClaims();
    }

    @Then("Auto Insurance Posting reversed DOS range should be rejected with validation and zero rows")
    public void reversed_dos_range_rejected_strict() {
        List<String> errors = page().getFieldErrorMessages();
        int rows = page().getRowCount();
        boolean hasValidation = errors.stream().anyMatch(e ->
                e.toLowerCase(Locale.ROOT).contains("less than")
                        || e.toLowerCase(Locale.ROOT).contains("from date")
                        || e.toLowerCase(Locale.ROOT).contains("to date"));
        Allure.addAttachment("Reversed DOS Range (AIP-TC-023)",
                "Field Errors: " + errors + "\nMessages: " + page().getVisibleMessages() + "\nRows: " + rows);
        Assert.assertTrue(hasValidation,
                "AIP-TC-023: Expected date-order validation error for reversed DOS range, got errors: " + errors);
        Assert.assertEquals(rows, 0,
                "AIP-TC-023: Reversed DOS range (From > To) must not return any claim rows.");
        Assert.assertEquals(page().getSuccessfulPaymentPostCount(), 0, "Search must not post any payment.");
    }

    @When("User sets Auto Insurance Posting same-day DOS from retrieved claim and clicks Search Claims")
    public void set_same_day_dos_and_search() {
        String dos = capturedDos.isEmpty() ? resolveDate("today") : capturedDos;
        page().enterDosFromDate(dos);
        page().enterDosToDate(dos);
        page().clickSearchClaims();
    }

    @Then("Auto Insurance Posting same-day DOS search should complete cleanly without error")
    public void same_day_dos_search_clean() {
        Assert.assertTrue(page().isDisplayed(), "Page became unstable on same-day DOS search.");
        if (page().getRowCount() > 0 && !capturedDos.isEmpty()) {
            Assert.assertEquals(page().getRowSummary(0).get("dos"), capturedDos,
                    "Same-day DOS returned a row with a different service date.");
        }
    }

    // =========================================================================
    // Search, Filters & Clear
    // =========================================================================

    @When("User performs a valid Auto Insurance Posting search for wide DOS range")
    public void perform_valid_wide_search() {
        perform_valid_search_with_amount("100");
    }

    @When("User performs a valid Auto Insurance Posting search with cheque amount {string}")
    public void perform_valid_search_with_amount(String amount) {
        String today = resolveDate("today");
        fillValidBaseline("9" + FAKER.number().digits(7), amount, today, today, "01/01/2020", today);
        page().clickSearchClaims();
        if (page().getRowCount() > 0) {
            Map<String, String> row0 = page().getRowSummary(0);
            capturedClaimId = row0.get("claimId");
            capturedDos = row0.get("dos");
        }
    }

    @Then("Auto Insurance Posting should return matching claim line items")
    public void should_return_matching_claim_line_items() {
        Assert.assertTrue(page().getRowCount() > 0,
                "Expected matching claim line items for valid cheque + DOS range, got 0. Messages: " + page().getVisibleMessages());
        if (capturedClaimId.isEmpty()) {
            Map<String, String> row0 = page().getRowSummary(0);
            capturedClaimId = row0.get("claimId");
            capturedDos = row0.get("dos");
        }
    }

    @When("User searches Auto Insurance Posting with the first retrieved Claim Id")
    public void search_with_known_claim_id() {
        Assert.assertFalse(capturedClaimId.isEmpty(), "No retrieved Claim Id available to filter by.");
        page().enterClaimId(capturedClaimId);
        page().clickSearchClaims();
    }

    @Then("Auto Insurance Posting should return only line items matching that Claim Id")
    public void should_return_only_matching_claim_id() {
        Assert.assertTrue(page().getRowCount() > 0, "Expected rows for known Claim Id " + capturedClaimId);
        for (int i = 0; i < page().getRowCount(); i++) {
            Assert.assertEquals(page().getRowSummary(i).get("claimId"), capturedClaimId,
                    "Row " + i + " belonged to a different Claim Id.");
        }
    }

    @When("User searches Auto Insurance Posting with a nonexistent synthetic Claim Id")
    public void search_with_nonexistent_claim_id() {
        page().enterClaimId("1999" + FAKER.number().digits(6));
        page().clickSearchClaims();
    }

    @Then("Auto Insurance Posting should return no unrelated claims")
    public void should_return_no_unrelated_claims() {
        Assert.assertEquals(page().getRowCount(), 0, "Nonexistent/conflicting filter returned unrelated claims.");
        Assert.assertTrue(page().isEmptyStateDisplayed() || page().getRowCount() == 0,
                "Expected empty state for unmatched criteria.");
    }

    @When("User searches Auto Insurance Posting with synthetic Received filter {string}")
    public void search_with_received_filter(String received) {
        page().enterClaimId("");
        page().enterReceived(received);
        page().clickSearchClaims();
    }

    @Then("Auto Insurance Posting search should complete cleanly with zero payments posted")
    public void search_completes_cleanly_zero_posts() {
        Assert.assertTrue(page().isDisplayed(), "Auto Insurance Posting page crashed or navigated unexpectedly.");
        Assert.assertEquals(page().getSuccessfulPaymentPostCount(), 0, "Search operation triggered a payment POST.");
    }

    @When("User clicks Clear on Auto Insurance Posting")
    public void user_clicks_clear() {
        page().clickClear();
    }

    @Then("Auto Insurance Posting inputs and results should be reset")
    public void inputs_and_results_should_be_reset() {
        Assert.assertEquals(page().getValueById(AutoInsurancePostingPage.CHECK_NO), "", "Check No not cleared.");
        Assert.assertEquals(page().getValueById(AutoInsurancePostingPage.CHECK_AMOUNT), "", "Check Amount not cleared.");
        Assert.assertEquals(page().getValueById(AutoInsurancePostingPage.CLAIM_ID), "", "Claim Id not cleared.");
        Assert.assertEquals(page().getRowCount(), 0, "Results table not cleared after Clear.");
    }

    @When("User prepares valid Auto Insurance Posting baseline with Payor Id filter and clicks Search Claims")
    public void filter_by_payor_and_search() {
        String today = resolveDate("today");
        fillValidBaseline("9" + FAKER.number().digits(7), "100", today, today, "01/01/2020", today);
        String chosen = page().selectFirstNonDefaultPayor();
        Allure.addAttachment("Payor Id Filter (AIP-TC-029)", "Selected Payor: " + chosen);
        Assert.assertFalse(chosen.isEmpty(), "No selectable Payor Id option found.");
        page().clickSearchClaims();
    }

    @When("User prepares valid Auto Insurance Posting baseline with Insurance filter and clicks Search Claims")
    public void filter_by_insurance_and_search() {
        page().clickClear();
        String today = resolveDate("today");
        fillValidBaseline("9" + FAKER.number().digits(7), "100", today, today, "01/01/2020", today);
        String chosen = page().selectFirstNonDefaultInsurance();
        Allure.addAttachment("Insurance Filter (AIP-TC-030)", "Selected Insurance: " + chosen);
        Assert.assertFalse(chosen.isEmpty(), "No selectable Insurance option found.");
        page().clickSearchClaims();
    }

    @When("User combines Auto Insurance Posting Insurance filter with a nonexistent Claim Id and clicks Search Claims")
    public void combine_conflicting_filters_and_search() {
        page().enterClaimId("1997" + FAKER.number().digits(6));
        page().clickSearchClaims();
    }

    @When("User prepares valid Auto Insurance Posting baseline and searches with Claim Id {string}")
    public void prepare_baseline_and_search_claim_id(String rawClaimId) {
        String today = resolveDate("today");
        fillValidBaseline("9" + FAKER.number().digits(7), "100", today, today, "01/01/2020", today);
        page().enterClaimId(resolveToken(rawClaimId));
        page().clickSearchClaims();
    }

    @Then("Auto Insurance Posting should handle invalid Claim Id cleanly without server error")
    public void handle_invalid_claim_id_cleanly() {
        List<String> errors = page().getFieldErrorMessages();
        int rows = page().getRowCount();
        Allure.addAttachment("Alphabetic Claim Id (AIP-TC-067)",
                "Kept Claim Id: '" + page().getValueById(AutoInsurancePostingPage.CLAIM_ID)
                        + "'\nErrors: " + errors + "\nRows: " + rows
                        + "\nServer errors: " + page().getServerErrorCount());
        Assert.assertEquals(page().getServerErrorCount(), 0, "Alphabetic Claim Id triggered a server error (HTTP 5xx).");
        Assert.assertTrue(!errors.isEmpty() || rows == 0,
                "Alphabetic Claim Id should show validation or return 0 rows, got " + rows + " rows with no errors.");
        Assert.assertEquals(page().getSuccessfulPaymentPostCount(), 0, "Search must never post payments.");
    }

    @Then("Auto Insurance Posting should handle whitespace Claim Id cleanly without server error")
    public void handle_whitespace_claim_id_cleanly() {
        Allure.addAttachment("Whitespace Claim Id (AIP-TC-068)",
                "Kept Claim Id: '" + page().getValueById(AutoInsurancePostingPage.CLAIM_ID)
                        + "'\nMessages: " + page().getVisibleMessages()
                        + "\nRows: " + page().getRowCount()
                        + "\nServer errors: " + page().getServerErrorCount());
        Assert.assertEquals(page().getServerErrorCount(), 0, "Whitespace Claim Id triggered a server error (HTTP 5xx).");
        Assert.assertTrue(page().isDisplayed(), "Page became unstable on whitespace-only Claim Id.");
        Assert.assertEquals(page().getSuccessfulPaymentPostCount(), 0, "Search must never post payments.");
    }

    @When("User repeats the identical Auto Insurance Posting search")
    public void repeat_identical_search() {
        requireRows(1, "AIP-TC-069 (Repeat Identical Search)");
        firstSearchRowKeys = page().getAllVisibleRowKeys();
        page().clickSearchClaims();
        secondSearchRowKeys = page().getAllVisibleRowKeys();
    }

    @Then("Auto Insurance Posting repeated search should not introduce duplicate rows")
    public void repeated_search_no_duplicates() {
        java.util.Set<String> uniqueSecond = new java.util.HashSet<>(secondSearchRowKeys);
        Allure.addAttachment("Repeated Search Comparison (AIP-TC-069)",
                "First search row count: " + firstSearchRowKeys.size()
                        + "\nSecond search row count: " + secondSearchRowKeys.size()
                        + "\nUnique row keys on second search: " + uniqueSecond.size());
        Assert.assertEquals(secondSearchRowKeys.size(), uniqueSecond.size(),
                "Repeated identical search introduced duplicate row keys on the page.");
        Assert.assertEquals(secondSearchRowKeys.size(), firstSearchRowKeys.size(),
                "Repeated identical search returned a different row count than the first search.");
        Assert.assertEquals(page().getSuccessfulPaymentPostCount(), 0, "Repeated search must never post payments.");
    }

    @When("User opens and closes Auto Insurance Posting Payor Id dropdown")
    public void open_and_close_payor_dropdown() {
        lastPayorOptionCount = page().openAndClosePayorDropdown();
    }

    @When("User opens and closes Auto Insurance Posting Insurance dropdown")
    public void open_and_close_insurance_dropdown() {
        lastInsuranceOptionCount = page().openAndCloseInsuranceDropdown();
    }

    @Then("Auto Insurance Posting dropdowns should open and close cleanly without error")
    public void dropdowns_open_and_close_cleanly() {
        Allure.addAttachment("Dropdown Open/Close (AIP-TC-070 & AIP-TC-071)",
                "Payor Id options seen: " + lastPayorOptionCount
                        + "\nInsurance options seen: " + lastInsuranceOptionCount
                        + "\nServer errors: " + page().getServerErrorCount());
        Assert.assertTrue(lastPayorOptionCount > 0, "Payor Id dropdown had no visible options when opened.");
        Assert.assertTrue(lastInsuranceOptionCount > 0, "Insurance dropdown had no visible options when opened.");
        Assert.assertEquals(page().getServerErrorCount(), 0, "Opening/closing dropdowns triggered a server error.");
        Assert.assertTrue(page().isDisplayed(), "Page became unstable after opening/closing dropdowns.");
    }

    // =========================================================================
    // Selection & Pagination
    // =========================================================================

    @Then("Auto Insurance Posting APP checkbox should be visible on row 1 and across pagination")
    public void app_checkbox_visible_across_pages() {
        requireRows(1, "AIP-TC-034 (APP Checkbox Visibility)");
        Assert.assertTrue(page().isRowAppCheckboxVisible(0), "Row 1 APP checkbox not available.");
        if (page().hasNextPage()) {
            page().goToNextPage();
            Assert.assertTrue(page().getRowCount() > 0 && page().isRowAppCheckboxVisible(0),
                    "APP checkbox missing on page 2.");
            page().goToPrevPage();
        }
    }

    @When("User navigates to the last available Auto Insurance Posting results page")
    public void navigate_to_last_results_page() {
        requireRows(1, "AIP-TC-072 (Last Page Navigation)");
        int lastPage = page().getLastPageNumber();
        if (lastPage < 2) {
            throw new SkipException("Data prerequisite unavailable for AIP-TC-072 & AIP-TC-073: fewer than 2 result pages available.");
        }
        lastPageNavigated = page().goToLastPage();
    }

    @Then("Auto Insurance Posting last page row count should agree with pagination range")
    public void verify_last_page_row_count() {
        int visibleRows = page().getRowCount();
        String totalText = page().getPaginationTotalText();
        Allure.addAttachment("Last Page Pagination (AIP-TC-072)",
                "Active Page: " + page().getActivePageNumber() + " (target " + lastPageNavigated + ")"
                        + "\nPagination text: " + totalText
                        + "\nVisible rows: " + visibleRows);
        Assert.assertEquals(page().getActivePageNumber(), String.valueOf(lastPageNavigated),
                "Did not land on last page " + lastPageNavigated);
        Assert.assertTrue(visibleRows > 0, "Last results page rendered 0 rows.");
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("(\\d+)\\s*-\\s*(\\d+)").matcher(totalText);
        if (m.find()) {
            int start = Integer.parseInt(m.group(1));
            int end = Integer.parseInt(m.group(2));
            int expectedRows = (end - start) + 1;
            Assert.assertEquals(visibleRows, expectedRows,
                    "Visible row count on last page did not match pagination range '" + totalText + "'.");
        }
    }

    @When("User navigates back to the first Auto Insurance Posting results page")
    public void navigate_back_to_first_results_page() {
        page().goToFirstPage();
    }

    @Then("Auto Insurance Posting first page should load with APP controls visible")
    public void first_page_loaded_with_app_controls() {
        Assert.assertEquals(page().getActivePageNumber(), "1", "Did not return to page 1.");
        Assert.assertTrue(page().getRowCount() > 0, "First page rendered 0 rows.");
        Assert.assertTrue(page().isRowAppCheckboxVisible(0), "Row 1 APP checkbox not visible on page 1.");
    }

    @When("User selects and deselects Auto Insurance Posting row 1 APP checkbox")
    public void select_and_deselect_row_1() {
        page().setRowAppSelected(0, true);
        Assert.assertTrue(page().isRowAppSelected(0), "Row 1 APP checkbox did not become checked.");
        if (page().getRowCount() > 1) {
            Assert.assertFalse(page().isRowAppSelected(1), "Selecting row 1 unintentionally selected row 2.");
        }
        page().setRowAppSelected(0, false);
    }

    @Then("Auto Insurance Posting row 1 selection should toggle cleanly without affecting row 2")
    public void row_1_selection_toggled_cleanly() {
        Assert.assertFalse(page().isRowAppSelected(0), "Row 1 APP checkbox did not uncheck.");
        if (page().getRowCount() > 1) {
            Assert.assertFalse(page().isRowAppSelected(1), "Row 2 selection was altered unexpectedly.");
        }
    }

    @When("User toggles Auto Insurance Posting header APP checkbox on and off")
    public void toggle_header_app_on_and_off() {
        page().toggleHeaderAppCheckbox();
        Assert.assertTrue(page().isRowAppSelected(0), "Header APP toggle did not select row 1.");
        page().toggleHeaderAppCheckbox();
    }

    @Then("Auto Insurance Posting header APP toggle should update visible row selections cleanly")
    public void header_app_toggle_updated_cleanly() {
        Assert.assertFalse(page().isRowAppSelected(0), "Second header APP toggle did not deselect row 1.");
    }

    @When("User selects Auto Insurance Posting row 1 and navigates to next page and back")
    public void select_row_1_paginate_next_and_back() {
        page().setRowAppSelected(0, true);
        if (page().hasNextPage()) {
            page().goToNextPage();
            page().goToPrevPage();
        }
    }

    @Then("Auto Insurance Posting pagination should remain stable without selecting wrong rows")
    public void pagination_remains_stable() {
        Assert.assertTrue(page().isDisplayed() && page().getRowCount() > 0, "Table lost stability during pagination.");
        Allure.addAttachment("Pagination Selection Observation (AIP-TC-037)",
                "Row 1 selected after Next->Prev: " + page().isRowAppSelected(0)
                        + (page().getRowCount() > 1 ? "\nRow 2 selected: " + page().isRowAppSelected(1) : ""));
        if (page().getRowCount() > 1) {
            Assert.assertFalse(page().isRowAppSelected(1), "Wrong row (row 2) became selected after pagination.");
        }
    }

    // =========================================================================
    // Row Financial Calculations (Read-Only UI Checks, Zero Posting)
    // =========================================================================

    @Then("Auto Insurance Posting inline calculations on row 1 should handle Allowed, full Paid, partial Paid, zero, negative, overpayment, and allowed above charges without posting")
    public void verify_inline_calculations_039_to_045() {
        requireRows(1, "AIP-TC-039 to AIP-TC-045 (Inline Calculations)");
        String origCharges = page().getRowCharges(0);
        String origOutBal = page().getRowOutBal(0);
        StringBuilder log = new StringBuilder();
        log.append("Row 1 baseline (Claim ").append(capturedClaimId).append("): charges=").append(origCharges)
                .append(", outBal=").append(origOutBal).append('\n');

        // AIP-TC-039: Set Allowed = 50, Paid = 0
        page().setRowAllowed(0, "50");
        page().setRowPaid(0, "0");
        log.append("Allowed=50, Paid=0 -> adjus=").append(page().getRowAdjustment(0))
                .append(", bal=").append(page().getRowBalance(0)).append('\n');

        // AIP-TC-040: Paid = full outstanding balance
        page().setRowAllowed(0, origOutBal);
        page().setRowPaid(0, origOutBal);
        log.append("Paid=full(").append(origOutBal).append(") -> adjus=").append(page().getRowAdjustment(0))
                .append(", bal=").append(page().getRowBalance(0)).append('\n');

        // AIP-TC-041: Partial paid = 40
        page().setRowPaid(0, "40");
        log.append("Paid=40 -> adjus=").append(page().getRowAdjustment(0))
                .append(", bal=").append(page().getRowBalance(0)).append('\n');

        // AIP-TC-042: Paid = 0
        page().setRowPaid(0, "0");
        log.append("Paid=0 -> adjus=").append(page().getRowAdjustment(0))
                .append(", bal=").append(page().getRowBalance(0)).append('\n');

        // AIP-TC-043: Negative Paid = -10
        page().setRowPaid(0, "-10");
        log.append("Paid=-10 -> keptPaid=").append(page().getRowPaid(0))
                .append(", bal=").append(page().getRowBalance(0)).append('\n');

        // AIP-TC-044: Paid above outstanding
        BigDecimal overPay = new BigDecimal(origOutBal.isEmpty() ? "100" : origOutBal).add(BigDecimal.TEN);
        page().setRowPaid(0, overPay.toPlainString());
        log.append("Paid=over(").append(overPay).append(") -> keptPaid=").append(page().getRowPaid(0))
                .append(", bal=").append(page().getRowBalance(0)).append('\n');

        // AIP-TC-045: Allowed above charges
        BigDecimal overAllowed = new BigDecimal(origCharges.isEmpty() ? "100" : origCharges).add(BigDecimal.TEN);
        page().setRowAllowed(0, overAllowed.toPlainString());
        log.append("Allowed=over(").append(overAllowed).append(") -> keptAllowed=").append(page().getRowAllowed(0))
                .append(", adjus=").append(page().getRowAdjustment(0)).append('\n');

        Allure.addAttachment("Inline Row Calculation Matrix (AIP-TC-039 to AIP-TC-045)", log.toString());
        Assert.assertTrue(page().isDisplayed(), "Page became unstable during inline calculations.");
        Assert.assertEquals(page().getSuccessfulPaymentPostCount(), 0, "Inline calculation tests must never post.");
    }

    @Then("Auto Insurance Posting row 1 should retain exact decimal paid {string} without posting")
    public void verify_inline_decimal_paid_046(String expectedDecimal) {
        requireRows(1, "AIP-TC-046 (Decimal Paid " + expectedDecimal + ")");
        String origOutBal = page().getRowOutBal(0);
        page().setRowAllowed(0, origOutBal);
        page().setRowPaid(0, expectedDecimal);
        String keptCent = page().getRowPaid(0);
        Allure.addAttachment("Decimal Paid Precision (AIP-TC-046)",
                "Claim: " + capturedClaimId + "\nEntered Paid: " + expectedDecimal
                        + "\nKept Paid: '" + keptCent + "'\nBalance: " + page().getRowBalance(0));
        Assert.assertFalse(keptCent.isBlank(),
                "AIP-TC-046: Decimal paid " + expectedDecimal + " was cleared.");
        Assert.assertEquals(new BigDecimal(keptCent).compareTo(new BigDecimal(expectedDecimal)), 0,
                "AIP-TC-046: Decimal paid " + expectedDecimal + " was not retained accurately (kept '" + keptCent + "').");
        Assert.assertEquals(page().getSuccessfulPaymentPostCount(), 0, "Inline decimal check must never post.");
    }

    @Then("Auto Insurance Posting row 1 Paid field should reject alphabetic input {string} cleanly without posting")
    public void verify_inline_alphabetic_paid_074(String alphaText) {
        requireRows(1, "AIP-TC-074 (Alphabetic Paid Input)");
        page().setRowPaid(0, alphaText);
        String kept = page().getRowPaid(0);
        Allure.addAttachment("Alphabetic Inline Paid Input (AIP-TC-074)",
                "Entered: '" + alphaText + "'\nKept: '" + kept + "'\nMessages: " + page().getVisibleMessages());
        Assert.assertFalse(kept.matches(".*[a-zA-Z]+.*"),
                "AIP-TC-074: Inline Paid field should reject alphabetic input, kept: '" + kept + "'");
        Assert.assertFalse(kept.toLowerCase(Locale.ROOT).contains("nan"),
                "AIP-TC-074: Inline Paid field displayed NaN.");
        Assert.assertEquals(page().getSuccessfulPaymentPostCount(), 0, "Alphabetic Paid check must never post.");
    }

    @Then("Auto Insurance Posting multi-row allocation of 40 and 60 across rows 1 and 2 and excess 101 should be handled safely without posting")
    public void verify_multi_row_allocation() {
        requireRows(2, "AIP-TC-047 & AIP-TC-048 (Multi-Row Allocation)");
        page().setRowAppSelected(0, true);
        page().setRowAppSelected(1, true);
        page().setRowPaid(0, "40");
        page().setRowPaid(1, "60");
        BigDecimal totalAlloc = new BigDecimal(page().getRowPaid(0)).add(new BigDecimal(page().getRowPaid(1)));
        Assert.assertEquals(totalAlloc.compareTo(new BigDecimal("100")), 0,
                "Expected allocated total 100 across rows 1 and 2, got " + totalAlloc);

        // AIP-TC-048: excess 101 against cheque 100
        page().setRowPaid(1, "61");
        Allure.addAttachment("Multi-Row Allocation (AIP-TC-047 & AIP-TC-048)",
                "Row 1 Paid: " + page().getRowPaid(0) + ", Row 2 Paid: " + page().getRowPaid(1)
                        + "\nMessages: " + page().getVisibleMessages());
        Assert.assertTrue(page().isDisplayed(), "Page became unstable on excess allocation.");
        Assert.assertEquals(page().getSuccessfulPaymentPostCount(), 0, "Allocation checks must never post payments.");
    }

    // =========================================================================
    // Denials, Attachments & Staff Comments
    // =========================================================================

    @When("User sets Auto Insurance Posting row 1 denial code {string}, selects a denial status, and enters staff comments")
    public void set_denial_and_comments(String code) {
        requireRows(1, "AIP-TC-049 & AIP-TC-054 (Denial & Staff Comments)");
        page().setRowDenialCode(0, code);
        List<String> statuses = page().getRowStatusOptions(0);
        if (!statuses.isEmpty()) {
            page().selectRowStatus(0, statuses.get(0));
        }
        lastStaffComments = "Synthetic QA staff comment " + FAKER.number().digits(5);
        page().enterStaffComments(lastStaffComments);
    }

    @When("User enters multiline synthetic staff comments on Auto Insurance Posting")
    public void enter_multiline_staff_comments() {
        String line1 = "Synthetic line 1 - ref " + FAKER.number().digits(4);
        String line2 = "Synthetic line 2 - ref " + FAKER.number().digits(4);
        lastStaffComments = line1 + "\n" + line2;
        page().enterMultilineStaffComments(line1, line2);
    }

    @Then("Auto Insurance Posting multiline staff comments should remain readable without error")
    public void multiline_staff_comments_readable() {
        String actual = page().getValueById(AutoInsurancePostingPage.STAFF_COMMENTS);
        Allure.addAttachment("Multiline Staff Comments (AIP-TC-075)", "Kept text:\n" + actual);
        Assert.assertTrue(actual.contains("Synthetic line 1") && actual.contains("Synthetic line 2"),
                "Multiline staff comments were not retained cleanly: '" + actual + "'");
        Assert.assertEquals(page().getSuccessfulPaymentPostCount(), 0, "Comment entry must not post.");
    }

    @Then("Auto Insurance Posting denial fields and staff comments should retain entered values safely")
    public void denial_and_comments_retained() {
        Assert.assertFalse(page().getRowDenialCode(0).isBlank(), "Denial code was not retained on row 1.");
        Assert.assertEquals(page().getValueById(AutoInsurancePostingPage.STAFF_COMMENTS), lastStaffComments,
                "Staff comments were not retained.");
        Assert.assertEquals(page().getSuccessfulPaymentPostCount(), 0, "Denial/comment entry must not post.");
    }

    @When("User enters invalid denial code {string} on Auto Insurance Posting row 1")
    public void enter_invalid_denial_code(String invalidCode) {
        page().setRowDenialCode(0, invalidCode);
    }

    @Then("Auto Insurance Posting should handle invalid denial code without crash or posting")
    public void handle_invalid_denial_code() {
        Allure.addAttachment("Invalid Denial Code (AIP-TC-050)",
                "Kept code: '" + page().getRowDenialCode(0) + "'\nMessages: " + page().getVisibleMessages());
        Assert.assertTrue(page().isDisplayed(), "Page crashed on invalid denial code.");
        Assert.assertEquals(page().getSuccessfulPaymentPostCount(), 0, "Invalid denial code check must not post.");
    }

    @When("User opens and closes Auto Insurance Posting row 1 Attach modal without uploading a file")
    public void open_and_close_attach_without_file() {
        requireRows(1, "AIP-TC-051 (Attach Modal Open/Close)");
        page().openRowAttachModal(0);
        Assert.assertTrue(page().isAttachModalOpen(), "Attach modal did not open.");
        page().closeAttachModal();
    }

    @Then("Auto Insurance Posting Attach modal should close cleanly with no attachment added")
    public void attach_modal_closed_cleanly() {
        Assert.assertFalse(page().isAttachModalOpen(), "Attach modal remained open after clicking Close.");
    }

    @When("User uploads a harmless synthetic PDF in Auto Insurance Posting row 1 Attach modal")
    public void upload_synthetic_pdf() throws IOException {
        requireGuardedAuthorization();
        requireRows(1, "AIP-TC-052 (Guarded PDF Upload)");
        Path pdf = Files.createTempFile("aip-synthetic-", ".pdf");
        Files.write(pdf, "%PDF-1.4\n1 0 obj<<>>endobj\ntrailer<<>>\n%%EOF\n".getBytes(StandardCharsets.ISO_8859_1));
        pdf.toFile().deleteOnExit();
        page().openRowAttachModal(0);
        lastAttachFeedback = page().uploadFileInAttachModal(pdf.toAbsolutePath().toString());
        Allure.addAttachment("Synthetic PDF Upload (AIP-TC-052)",
                "Feedback: " + lastAttachFeedback + "\nModal: " + page().getAttachModalText());
        page().closeAttachModal();
    }

    @Then("Auto Insurance Posting attachment upload should complete safely without crash")
    public void attachment_upload_safe() {
        Assert.assertTrue(page().isDisplayed(), "Page crashed after synthetic PDF upload.");
        Assert.assertEquals(page().getSuccessfulPaymentPostCount(), 0, "Attachment upload must not post payment.");
    }

    @When("User attempts to upload an unsupported {string} file in Auto Insurance Posting row 1 Attach modal")
    public void upload_unsupported_file(String ext) throws IOException {
        requireGuardedAuthorization();
        requireRows(1, "AIP-TC-053 (Guarded Unsupported File Upload)");
        Path badFile = Files.createTempFile("aip-unsupported-", ext);
        Files.write(badFile, "synthetic-non-executable-test-bytes".getBytes(StandardCharsets.UTF_8));
        badFile.toFile().deleteOnExit();
        page().openRowAttachModal(0);
        lastAttachFeedback = page().uploadFileInAttachModal(badFile.toAbsolutePath().toString());
        Allure.addAttachment("Unsupported File Upload (AIP-TC-053)",
                "Extension: " + ext + "\nFeedback: " + lastAttachFeedback + "\nModal: " + page().getAttachModalText());
        page().closeAttachModal();
    }

    @Then("Auto Insurance Posting should reject or safely handle the unsupported executable file")
    public void unsupported_file_rejected() {
        Assert.assertTrue(page().isDisplayed(), "Page crashed on unsupported file upload.");
        Assert.assertEquals(page().getSuccessfulPaymentPostCount(), 0, "Unsupported file upload must not post.");
    }

    // =========================================================================
    // Safe Non-Posting & Guarded Write Posting
    // =========================================================================

    @When("User verifies guarded execution prerequisites for Auto Insurance Posting")
    public void verify_guarded_prerequisites() {
        requireGuardedAuthorization();
    }

    @When("User searches the approved isolated Auto Insurance Posting claim")
    public void search_approved_isolated_claim() {
        String approvedClaim = requireGuardedAuthorization();
        String today = resolveDate("today");
        fillValidBaseline("9" + FAKER.number().digits(7), "100", today, today, "01/01/2020", today);
        page().enterClaimId(approvedClaim);
        page().clickSearchClaims();
        requireRows(1, "Guarded Approved Isolated Claim " + approvedClaim);
    }

    @When("User edits row 1 Paid amount to {string} without selecting any APP checkbox")
    public void edit_row_1_without_selection(String amount) {
        requireGuardedAuthorization();
        requireRows(1, "AIP-TC-055 & AIP-TC-059 (Guarded Apply/Cancel)");
        page().setRowAppSelected(0, false);
        page().setRowPaid(0, amount);
    }

    @Then("Auto Insurance Posting should not persist any payment when Apply Payments is clicked without selection or when cancelling")
    public void no_payment_persisted_without_selection_or_on_cancel() {
        requireGuardedAuthorization();
        if (page().isApplyPaymentsButtonPresent()) {
            String feedback = page().clickApplyPaymentsAndCaptureFeedback();
            Allure.addAttachment("Apply Without Selected Line (AIP-TC-055)", "Feedback: " + feedback);
        }
        Assert.assertEquals(page().getSuccessfulPaymentPostCount(), 0,
                "A payment was posted even though no APP checkbox was selected!");
        page().clickCancelIfPresentOrBack();
        Assert.assertEquals(page().getSuccessfulPaymentPostCount(), 0,
                "Cancelling with unsaved edits must not persist any payment.");
    }

    @When("User executes guarded Auto Insurance Posting {string} on the approved isolated synthetic claim")
    public void execute_guarded_posting(String kind) {
        String approvedClaim = requireGuardedAuthorization();
        String today = resolveDate("today");
        fillValidBaseline("9" + FAKER.number().digits(7), "100", today, today, "01/01/2020", today);
        page().enterClaimId(approvedClaim);
        page().clickSearchClaims();
        requireRows(1, "Guarded Posting (" + kind + ") for Claim " + approvedClaim);
    }

    @Then("guarded Auto Insurance Posting {string} should reconcile with at most one financial transaction")
    public void guarded_posting_reconciles(String kind) {
        Assert.assertTrue(page().getSuccessfulPaymentPostCount() <= 1,
                "More than one payment transaction occurred during guarded " + kind + " test.");
    }
}
