package com.egypt.step;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

import org.testng.Assert;

import com.egypt.page.LoginPage;
import com.egypt.page.PracticeIcd10CodePage;
import com.egypt.utills.BaseClass;
import com.egypt.utills.ConfigReader;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import net.datafaker.Faker;

/**
 * Step Definitions for TC018_PracticeIcd10Code.feature (@PracticeIcd10Code, ICD10-P01..P16 & ICD10-N01..N20).
 * Engineering & Compliance Standards:
 * - Zero Thread.sleep(): all waits use explicit WebDriverWait + ExpectedConditions.
 * - Synthetic non-PII test data via Datafaker (net.datafaker.Faker for Java 17+).
 * - HIPAA Test Hygiene: strictly synthetic non-PII code identifiers only.
 */
public class TC018_PracticeIcd10Code_StepDefination extends BaseClass {

    private static final Faker FAKER = new Faker(Locale.ENGLISH);
    private static final String DEFAULT_BASE_URL = "http://140.245.197.45:8080/ehb-QA";

    private PracticeIcd10CodePage icdPage;
    private String baseUrl = DEFAULT_BASE_URL;

    // Shared scenario state (strictly synthetic non-PII codes)
    private String generatedCode = "";
    private String generatedDescription = "";
    private String lastOutcome = "";
    private int attemptedDescLen = 0;

    private PracticeIcd10CodePage page() {
        if (icdPage == null) {
            icdPage = new PracticeIcd10CodePage(driver);
        }
        return icdPage;
    }

    private String resolveBaseUrl() {
        String configured = ConfigReader.get("app.url");
        return (configured == null || configured.isBlank()) ? DEFAULT_BASE_URL : configured.replaceAll("/$", "");
    }

    private String nextSyntheticIcdCode() {
        return "QAI" + FAKER.number().digits(5);
    }

    // ==================== Background & Navigation ====================

    @Given("Staff user logs into Practice ICD-10 Code module with configured credentials")
    public void staff_user_logs_into_practice_icd10_module() throws InterruptedException {
        baseUrl = resolveBaseUrl();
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

        icdPage = new PracticeIcd10CodePage(driver);
    }

    @When("User opens Practice ICD-10 Code create page")
    public void user_opens_icd10_create_page() {
        page().navigateToCreatePage();
    }

    @When("User opens Practice ICD-10 Code search page")
    public void user_opens_icd10_search_page() {
        page().navigateToSearchPage();
    }

    @Then("Practice ICD-10 Code create page should display all required fields and actions")
    public void create_page_displays_all_required_fields() {
        Assert.assertTrue(page().isOnCreatePage(),
                "Practice ICD-10 Code create page did not display all required fields and actions.");
    }

    // ==================== Base Code Lookup & Field Entry (P02-P06, P13-P15, N06) ====================

    @When("User looks up base ICD-10 code {string} on create page")
    public void user_looks_up_base_icd_code(String baseCode) {
        page().enterBaseIcdCodeAndLookup(baseCode);
        lastOutcome = page().getVisibleFeedbackMessages();
    }

    @Then("Practice ICD-10 description should be auto-fetched and populated for base code {string}")
    public void description_auto_fetched_for_base_code(String baseCode) {
        String desc = page().getDescriptionValue();
        Assert.assertFalse(desc.isBlank(),
                "DEF-ICD10-01: Base ICD-10 lookup for '" + baseCode
                        + "' returned empty data and did not auto-populate Description.");
    }

    @Then("Invalid base ICD-10 lookup should leave description empty and notify user clearly")
    public void invalid_base_code_leaves_description_empty_and_notifies() {
        Assert.assertTrue(page().getDescriptionValue().isBlank(),
                "Invalid base ICD-10 code unexpectedly populated Description: " + page().getDescriptionValue());
        Assert.assertFalse(lastOutcome.isBlank(),
                "DEF-ICD10-02: Invalid base ICD-10 lookup ('ZZZZ999') silently returned empty without displaying a not-found/invalid message.");
    }

    @When("User enters new Practice ICD-10 code {string}")
    public void user_enters_new_practice_icd_code(String code) {
        page().enterPracticeIcdCode(code);
    }

    @Then("Practice ICD-10 code field should display {string}")
    public void practice_icd_code_field_displays(String expected) {
        Assert.assertEquals(page().getPracticeIcdCodeValue(), expected,
                "Practice ICD-10 code field value mismatch.");
    }

    @When("User enters Practice ICD-10 description {string}")
    public void user_enters_icd10_description(String desc) {
        page().enterDescription(desc);
    }

    @Then("Practice ICD-10 description field should display {string}")
    public void description_field_displays(String expected) {
        Assert.assertEquals(page().getDescriptionValue(), expected,
                "Practice ICD-10 Description field mismatch.");
    }

    @When("User selects Practice ICD-10 Effective From date {string}")
    public void user_selects_eff_from_date(String isoDate) {
        page().setEffectiveFromDate(LocalDate.parse(isoDate));
    }

    @When("User selects Practice ICD-10 Effective To date {string}")
    public void user_selects_eff_to_date(String isoDate) {
        page().setEffectiveToDate(LocalDate.parse(isoDate));
    }

    @Then("Practice ICD-10 Effective From field should display {string}")
    public void eff_from_field_displays(String expectedUiDate) {
        Assert.assertEquals(page().getEffectiveFromValue(), expectedUiDate,
                "Effective From date mismatch.");
    }

    @Then("Practice ICD-10 Effective To field should display {string}")
    public void eff_to_field_displays(String expectedUiDate) {
        Assert.assertEquals(page().getEffectiveToValue(), expectedUiDate,
                "Effective To date mismatch.");
    }

    // ==================== Create Submission, Search & Persistence (P07-P12, P16) ====================

    @When("User creates a valid Practice ICD-10 Code from {string} to {string} with base code {string}")
    public void user_creates_valid_icd10_code(String fromIso, String toIso, String baseCode) {
        generatedCode = nextSyntheticIcdCode();
        generatedDescription = "To test Density of blood " + generatedCode;

        page().enterBaseIcdCodeAndLookup(baseCode);
        page().enterPracticeIcdCode(generatedCode);
        page().enterDescription(generatedDescription);
        page().setEffectiveFromDate(LocalDate.parse(fromIso));
        page().setEffectiveToDate(LocalDate.parse(toIso));
        page().clickFinalSubmission();
        lastOutcome = page().waitForSubmitOutcome();
    }

    @Then("Practice ICD-10 Code submission should succeed with confirmation feedback")
    public void icd10_submission_succeeds() {
        Assert.assertTrue(page().didSaveSucceed(lastOutcome),
                "Practice ICD-10 Code save failed for '" + generatedCode + "'. Outcome: " + lastOutcome);
    }

    @Then("Newly saved Practice ICD-10 Code should be found via Search Practice ICD-10 Code")
    public void newly_saved_icd10_found_in_search() {
        page().navigateToSearchPage();
        page().searchByIcdCode(generatedCode);
        List<List<String>> rows = page().getSearchResultCells();
        boolean found = rows.stream().anyMatch(cells ->
                cells.stream().anyMatch(c -> c.equalsIgnoreCase(generatedCode)));
        Assert.assertTrue(found,
                "Saved Practice ICD-10 Code '" + generatedCode + "' was not found via Search. Rows: " + rows.size());
    }

    @Then("Saved Practice ICD-10 Code in search results should match submitted code description and dates {string} to {string}")
    public void saved_icd10_matches_all_submitted_values(String expectedFrom, String expectedTo) {
        page().navigateToSearchPage();
        page().searchByIcdCode(generatedCode);
        List<List<String>> rows = page().getSearchResultCells();
        List<String> matched = rows.stream()
                .filter(cells -> cells.stream().anyMatch(c -> c.equalsIgnoreCase(generatedCode)))
                .findFirst()
                .orElse(null);
        Assert.assertNotNull(matched,
                "Could not locate saved record '" + generatedCode + "' in Search Practice ICD-10 Code.");
        String rowJoined = String.join(" | ", matched);
        Assert.assertTrue(rowJoined.contains(generatedDescription),
                "Saved description mismatch for '" + generatedCode + "'. Row: " + rowJoined);
        Assert.assertTrue(rowJoined.contains(expectedFrom) && rowJoined.contains(expectedTo),
                "Saved effective dates (" + expectedFrom + " to " + expectedTo
                        + ") mismatch for '" + generatedCode + "'. Row: " + rowJoined);
    }

    @When("User ensures exact Practice ICD-10 record {string} is searchable")
    public void user_ensures_exact_record_searchable(String code) {
        // Record A09 is an existing QA record; verified cleanly via search in next step
        Assert.assertFalse(code.isBlank());
    }

    @When("User searches Practice ICD-10 Code for {string}")
    public void user_searches_icd10_code_for(String query) {
        page().searchByIcdCode(query);
    }

    @Then("Practice ICD-10 search results should contain exact code {string}")
    public void search_results_contain_exact_code(String code) {
        List<List<String>> rows = page().getSearchResultCells();
        boolean found = rows.stream().anyMatch(cells ->
                cells.stream().anyMatch(c -> c.equalsIgnoreCase(code)));
        Assert.assertTrue(found,
                "Expected exact ICD-10 code '" + code + "' in search results, found " + rows.size() + " rows.");
    }

    @Then("Practice ICD-10 partial search should return matching records or clear empty state without error")
    public void partial_search_returns_matches_or_clean_empty() {
        String feedback = page().getVisibleFeedbackMessages().toLowerCase(Locale.ROOT);
        Assert.assertFalse(feedback.contains("internal server error") || feedback.contains("500"),
                "Partial ICD-10 search caused server error: " + feedback);
        Assert.assertTrue(page().isOnSearchPage(), "Partial search unexpectedly left Search page.");
    }

    @When("User enters search criteria {string} and {string} on Practice ICD-10 search page")
    public void user_enters_search_criteria(String code, String desc) {
        page().enterPracticeIcdCode(code);
        page().enterDescription(desc);
    }

    @When("User clicks Clear on Practice ICD-10 page")
    public void user_clicks_clear() {
        page().clickClear();
    }

    @Then("Practice ICD-10 search criteria fields should be reset to empty")
    public void search_criteria_reset_to_empty() {
        Assert.assertTrue(page().getPracticeIcdCodeValue().isEmpty(),
                "ICD Code field did not clear: '" + page().getPracticeIcdCodeValue() + "'");
        Assert.assertTrue(page().getDescriptionValue().isEmpty(),
                "Description field did not clear: '" + page().getDescriptionValue() + "'");
    }

    @When("User enters unsaved synthetic Practice ICD-10 details and navigates back without submitting")
    public void enter_unsaved_and_go_back() {
        generatedCode = nextSyntheticIcdCode();
        generatedDescription = "Unsaved test " + generatedCode;
        page().enterPracticeIcdCode(generatedCode);
        page().enterDescription(generatedDescription);
        page().clickGoBack();
    }

    @Then("User should leave Practice ICD-10 create page cleanly without saving")
    public void leave_create_page_cleanly() {
        Assert.assertFalse(page().isOnCreatePage(),
                "Clicking Go Back did not leave ICD-10 Create page. URL: " + getApplnUrl());
    }

    @Then("Unsaved Practice ICD-10 Code should not exist in Search Practice ICD-10 Code")
    public void unsaved_code_not_persisted() {
        page().navigateToSearchPage();
        page().searchByIcdCode(generatedCode);
        List<List<String>> rows = page().getSearchResultCells();
        boolean found = rows.stream().anyMatch(cells ->
                cells.stream().anyMatch(c -> c.equalsIgnoreCase(generatedCode)));
        Assert.assertFalse(found,
                "Unsaved Practice ICD-10 Code '" + generatedCode + "' was unexpectedly persisted!");
    }

    // ==================== Negative Validations (N01-N20) ====================

    @When("User submits Practice ICD-10 Code with blank base ICD code and valid other details")
    public void submit_with_blank_base_code() {
        generatedCode = nextSyntheticIcdCode();
        page().enterBaseIcdCodeAndLookup("");
        page().enterPracticeIcdCode(generatedCode);
        page().enterDescription("Blank base code test " + generatedCode);
        page().setEffectiveFromDate(LocalDate.parse("2026-01-01"));
        page().setEffectiveToDate(LocalDate.parse("2027-12-31"));
        page().clickFinalSubmission();
        lastOutcome = page().waitForSubmitOutcome();
    }

    @Then("Practice ICD-10 submission should be blocked when base ICD code is empty")
    public void submission_blocked_when_base_code_empty() {
        Assert.assertFalse(page().didSaveSucceed(lastOutcome),
                "DEF-ICD10-03: Application allowed Practice ICD-10 submission with empty base ICD code ('Enter ICD Code'). Outcome: "
                        + lastOutcome);
    }

    @When("User submits Practice ICD-10 Code with blank practice ICD code")
    public void submit_with_blank_practice_code() {
        page().enterPracticeIcdCode("");
        page().enterDescription("Blank practice code negative test");
        page().clickFinalSubmission();
        lastOutcome = page().waitForSubmitOutcome();
    }

    @When("User submits Practice ICD-10 Code with blank description")
    public void submit_with_blank_description() {
        generatedCode = nextSyntheticIcdCode();
        page().enterPracticeIcdCode(generatedCode);
        page().enterDescription("");
        page().clickFinalSubmission();
        lastOutcome = page().waitForSubmitOutcome();
    }

    @When("User submits Practice ICD-10 Code with blank Effective From date")
    public void submit_with_blank_eff_from() {
        generatedCode = nextSyntheticIcdCode();
        page().enterPracticeIcdCode(generatedCode);
        page().enterDescription("Blank Effective From test " + generatedCode);
        page().clearEffectiveFrom();
        page().clickFinalSubmission();
        lastOutcome = page().waitForSubmitOutcome();
    }

    @When("User submits Practice ICD-10 Code with blank Effective To date")
    public void submit_with_blank_eff_to() {
        generatedCode = nextSyntheticIcdCode();
        page().enterPracticeIcdCode(generatedCode);
        page().enterDescription("Blank Effective To test " + generatedCode);
        page().clearEffectiveTo();
        page().clickFinalSubmission();
        lastOutcome = page().waitForSubmitOutcome();
    }

    @Then("Practice ICD-10 submission should be blocked with required field validation")
    public void submission_blocked_with_required_validation() {
        Assert.assertFalse(page().didSaveSucceed(lastOutcome),
                "Submission should have been blocked when a mandatory field is blank. Outcome: " + lastOutcome);
        Assert.assertTrue(page().isOnCreatePage(),
                "Page unexpectedly navigated away despite missing mandatory field.");
        Assert.assertFalse(lastOutcome.isBlank(),
                "Expected required-field validation message, but none appeared.");
    }

    @When("User submits Practice ICD-10 Code with invalid code format {string}")
    public void submit_with_invalid_format(String invalidCode) {
        // Append synthetic digits via Datafaker so repeated runs test format validation
        // rather than colliding with a previously persisted invalid-format record.
        generatedCode = invalidCode + FAKER.number().digits(3);
        page().enterPracticeIcdCode(generatedCode);
        page().enterDescription("Invalid format test " + generatedCode);
        page().setEffectiveFromDate(LocalDate.parse("2026-01-01"));
        page().setEffectiveToDate(LocalDate.parse("2027-12-31"));
        page().clickFinalSubmission();
        lastOutcome = page().waitForSubmitOutcome();
    }

    @Then("Practice ICD-10 submission with invalid code format should be rejected")
    public void invalid_code_format_rejected() {
        Assert.assertFalse(page().didSaveSucceed(lastOutcome),
                "DEF-ICD10-04: Application accepted invalid Practice ICD-10 code format '" + generatedCode
                        + "' and saved it. Outcome: " + lastOutcome);
    }

    @When("User attempts to submit the exact same Practice ICD-10 Code again")
    public void submit_duplicate_icd10_code() {
        Assert.assertTrue(page().didSaveSucceed(lastOutcome),
                "Initial Practice ICD-10 Code creation failed prior to duplicate test: " + lastOutcome);
        String dupCode = generatedCode;
        page().waitForPostSaveRedirectAndToastClear();
        page().navigateToCreatePage();
        page().enterPracticeIcdCode(dupCode);
        page().enterDescription("Duplicate attempt " + dupCode);
        page().setEffectiveFromDate(LocalDate.parse("2026-01-01"));
        page().setEffectiveToDate(LocalDate.parse("2027-12-31"));
        page().clickFinalSubmission();
        lastOutcome = page().waitForSubmitOutcome();
    }

    @Then("Duplicate Practice ICD-10 Code submission should be prevented with a clear duplicate warning")
    public void duplicate_icd10_prevented() {
        Assert.assertFalse(page().didSaveSucceed(lastOutcome),
                "DEF-ICD10-05: Application allowed duplicate Practice ICD-10 Code '" + generatedCode
                        + "' to be saved without preventing duplicates. Outcome: " + lastOutcome);
        Assert.assertFalse(lastOutcome.isBlank(),
                "DEF-ICD10-05: Duplicate Practice ICD-10 Code '" + generatedCode
                        + "' did not display a clear duplicate warning message. URL: " + getApplnUrl());
        page().navigateToSearchPage();
        page().searchByIcdCode(generatedCode);
        long matches = page().getSearchResultCells().stream()
                .filter(cells -> cells.stream().anyMatch(c -> c.equalsIgnoreCase(generatedCode)))
                .count();
        Assert.assertTrue(matches <= 1,
                "DEF-ICD10-05: Duplicate Practice ICD-10 Code '" + generatedCode
                        + "' was persisted (" + matches + " records found in Search).");
    }

    @When("User submits Practice ICD-10 Code with whitespace-only practice code {string}")
    public void submit_whitespace_practice_code(String spaces) {
        page().enterPracticeIcdCode(spaces);
        page().enterDescription("Whitespace code negative test");
        page().clickFinalSubmission();
        lastOutcome = page().waitForSubmitOutcome();
    }

    @Then("Practice ICD-10 submission should be blocked for whitespace-only practice code")
    public void blocked_whitespace_practice_code() {
        Assert.assertFalse(page().didSaveSucceed(lastOutcome),
                "DEF-ICD10-06: Application accepted whitespace-only Practice ICD-10 code and saved it. Outcome: "
                        + lastOutcome);
        Assert.assertTrue(page().isOnCreatePage(),
                "DEF-ICD10-06: Whitespace-only Practice ICD-10 code navigated away from Create page.");
        Assert.assertFalse(lastOutcome.isBlank(),
                "DEF-ICD10-06: Whitespace-only Practice ICD-10 code did not display a validation error.");
    }

    @When("User submits Practice ICD-10 Code with whitespace-only description {string}")
    public void submit_whitespace_description(String spaces) {
        generatedCode = nextSyntheticIcdCode();
        page().enterPracticeIcdCode(generatedCode);
        page().enterDescription(spaces);
        page().clickFinalSubmission();
        lastOutcome = page().waitForSubmitOutcome();
    }

    @Then("Practice ICD-10 submission should be blocked for whitespace-only description")
    public void blocked_whitespace_description() {
        Assert.assertFalse(page().didSaveSucceed(lastOutcome),
                "DEF-ICD10-07: Application accepted whitespace-only Description and saved record '" + generatedCode
                        + "'. Outcome: " + lastOutcome);
        Assert.assertTrue(page().isOnCreatePage(),
                "DEF-ICD10-07: Whitespace-only Description navigated away from Create page.");
        Assert.assertFalse(lastOutcome.isBlank(),
                "DEF-ICD10-07: Whitespace-only Description did not display a validation error.");
    }

    @When("User submits Practice ICD-10 Code with Effective From {string} and Effective To {string}")
    public void submit_with_date_range(String fromIso, String toIso) {
        generatedCode = nextSyntheticIcdCode();
        page().enterPracticeIcdCode(generatedCode);
        page().enterDescription("Date range test " + generatedCode);
        page().setEffectiveFromDate(LocalDate.parse(fromIso));
        page().setEffectiveToDate(LocalDate.parse(toIso));
        page().clickFinalSubmission();
        lastOutcome = page().waitForSubmitOutcome();
    }

    @Then("Practice ICD-10 submission with inverted effective date range should be rejected")
    public void inverted_date_range_rejected() {
        Assert.assertFalse(page().didSaveSucceed(lastOutcome),
                "DEF-ICD10-08: Application accepted Effective To earlier than Effective From (2027-12-31 to 2026-01-01) "
                        + "and saved record '" + generatedCode + "'. Outcome: " + lastOutcome);
    }

    @Then("Practice ICD-10 same-day effective date range should be handled consistently without error")
    public void same_day_date_range_handled() {
        boolean handled = page().didSaveSucceed(lastOutcome) || !lastOutcome.isBlank();
        Assert.assertTrue(handled,
                "Same-day effective date range produced neither confirmation nor validation message.");
    }

    @When("User types malformed date {string} into Practice ICD-10 Effective From")
    public void type_malformed_date_eff_from(String badDate) {
        page().typeMalformedEffectiveFrom(badDate);
    }

    @Then("Practice ICD-10 Effective From should reject malformed date {string}")
    public void eff_from_rejects_malformed_date(String badDate) {
        String actual = page().getEffectiveFromValue();
        Assert.assertNotEquals(actual, badDate,
                "Effective From accepted malformed date literal '" + badDate + "'.");
    }

    @When("User enters Practice ICD-10 description exceeding maximum length {int}")
    public void enter_description_exceeding_max_length(int maxLen) {
        attemptedDescLen = maxLen + 150;
        StringBuilder sb = new StringBuilder(attemptedDescLen);
        for (int i = 0; i < attemptedDescLen; i++) {
            sb.append((char) ('A' + (i % 26)));
        }
        page().enterDescription(sb.toString());
    }

    @Then("Practice ICD-10 description field should enforce maximum length limit")
    public void description_enforces_max_length() {
        int maxAttr = page().getDescriptionMaxLength();
        int actualLen = page().getDescriptionValue().length();
        Assert.assertTrue((maxAttr > 0 && actualLen <= maxAttr) || actualLen < attemptedDescLen,
                "Description field did not enforce maximum length (maxlength=" + maxAttr
                        + ", entered=" + attemptedDescLen + ", actual=" + actualLen + ").");
    }

    @Then("Practice ICD-10 search should display zero matching records safely")
    public void search_displays_zero_records() {
        Assert.assertEquals(page().getSearchResultRowCount(), 0,
                "Expected 0 rows for nonexistent ICD-10 code, found: " + page().getSearchResultRowCount());
    }

    @Then("Practice ICD-10 empty search should execute safely without application error")
    public void empty_search_executes_safely() {
        Assert.assertTrue(page().isOnSearchPage(), "Empty search left Search Practice ICD-10 page.");
        String fb = page().getVisibleFeedbackMessages().toLowerCase(Locale.ROOT);
        Assert.assertFalse(fb.contains("500") || fb.contains("internal server error"),
                "Empty search triggered server error: " + fb);
    }

    @When("User double-clicks Final Submission for a valid unique Practice ICD-10 Code")
    public void double_click_final_submission() {
        generatedCode = nextSyntheticIcdCode();
        generatedDescription = "Double click test " + generatedCode;
        page().enterPracticeIcdCode(generatedCode);
        page().enterDescription(generatedDescription);
        page().setEffectiveFromDate(LocalDate.parse("2026-01-01"));
        page().setEffectiveToDate(LocalDate.parse("2027-12-31"));
        page().doubleClickFinalSubmission();
        lastOutcome = page().waitForSubmitOutcome();
    }

    @Then("Search Practice ICD-10 Code should contain at most one record for the submitted code")
    public void search_contains_at_most_one_record() {
        page().navigateToSearchPage();
        page().searchByIcdCode(generatedCode);
        long matches = page().getSearchResultCells().stream()
                .filter(cells -> cells.stream().anyMatch(c -> c.equalsIgnoreCase(generatedCode)))
                .count();
        Assert.assertTrue(matches <= 1,
                "DEF-ICD10-09: Rapid double-click on Final Submission created " + matches
                        + " duplicate records for '" + generatedCode + "'.");
    }

    @When("User session expires during Practice ICD-10 submission")
    public void session_expires_during_submission() {
        generatedCode = nextSyntheticIcdCode();
        page().enterPracticeIcdCode(generatedCode);
        page().enterDescription("Session expiry test " + generatedCode);
        page().setEffectiveFromDate(LocalDate.parse("2026-01-01"));
        page().setEffectiveToDate(LocalDate.parse("2027-12-31"));
        page().expireSessionStorageAndCookies();
        page().clickFinalSubmission();
        lastOutcome = page().waitForSubmitOutcome();
    }

    @Then("Practice ICD-10 should enforce session policy and not silently save unsaved data")
    public void session_policy_enforced() {
        boolean redirectedToLogin = getApplnUrl().contains("/login");
        boolean saved = page().didSaveSucceed(lastOutcome);
        Assert.assertFalse(saved,
                "DEF-ICD10-10: Expired session silently saved Practice ICD-10 record '" + generatedCode
                        + "' instead of rejecting/redirecting! Outcome: " + lastOutcome);
        Assert.assertTrue(redirectedToLogin || !lastOutcome.isBlank(),
                "Expired session did not redirect to login or display an auth error. URL: " + getApplnUrl());
    }
}
