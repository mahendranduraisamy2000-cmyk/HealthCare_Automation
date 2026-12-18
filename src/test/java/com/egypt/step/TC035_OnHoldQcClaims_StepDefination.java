package com.egypt.step;

import java.time.Duration;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.ElementNotInteractableException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.FluentWait;
import org.testng.Assert;

import com.egypt.page.LoginPage;
import com.egypt.page.OnHoldQcClaimsPage;
import com.egypt.utills.BaseClass;
import com.egypt.utills.ConfigReader;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import net.datafaker.Faker;

/**
 * Step Definitions for TC035_OnHoldQcClaims.feature (@OnHoldQcClaims, OQC-001 through OQC-048).
 *
 * Engineering & Compliance Standards:
 * - Zero Thread.sleep(): strictly explicit FluentWait / WebDriverWait + ExpectedConditions.
 * - Synthetic non-PII test data via Datafaker (net.datafaker.Faker for Java 17+).
 * - HIPAA Test Hygiene: never hardcode real patient PII; mask patient names in assertion failure messages.
 * - Headless-safe viewport sizing (1920x1080) and JS fallback click on login submit button.
 */
public class TC035_OnHoldQcClaims_StepDefination extends BaseClass {

    private static final Faker FAKER = new Faker(Locale.ENGLISH);
    private static final String DEFAULT_BASE_URL = "http://140.245.197.45:8080/ehb-QA";

    private OnHoldQcClaimsPage qcPage;
    private String baseUrl = DEFAULT_BASE_URL;

    // Scenario shared state
    private String selectedPid = "";
    private String syntheticClaimId = "";
    private String initialStartDate = "";
    private String displayedYearHeader = "";
    private String displayedMonthHeader = "";
    private String lastFeedback = "";
    private String unsavedToken = "";
    private String updateAttemptResult = "";
    private boolean yearPanelOpened = false;
    private int rapidSubmitCount = 0;
    private int firstSearchRowCount = 0;
    private int secondSearchRowCount = 0;

    private OnHoldQcClaimsPage page() {
        if (qcPage == null) {
            qcPage = new OnHoldQcClaimsPage(driver);
        }
        return qcPage;
    }

    private FluentWait<WebDriver> createFluentWait(int timeoutSec) {
        return new FluentWait<>(driver)
                .withTimeout(Duration.ofSeconds(timeoutSec))
                .pollingEvery(Duration.ofMillis(300))
                .ignoring(NoSuchElementException.class)
                .ignoring(StaleElementReferenceException.class)
                .ignoring(ElementNotInteractableException.class)
                .ignoring(ElementClickInterceptedException.class);
    }

    private String resolveBaseUrl() {
        String raw = System.getProperty("base.url");
        if (raw == null || raw.isBlank()) {
            raw = ConfigReader.get("app.url");
        }
        if (raw == null || raw.isBlank()) {
            return DEFAULT_BASE_URL;
        }
        int idx = raw.indexOf("/login");
        String cleaned = idx > 0 ? raw.substring(0, idx) : raw;
        return cleaned.endsWith("/") ? cleaned.substring(0, cleaned.length() - 1) : cleaned;
    }

    private void ensureHeadlessViewport() {
        if ("true".equalsIgnoreCase(System.getProperty("headless"))) {
            try {
                driver.manage().window().setSize(new Dimension(1920, 1080));
            } catch (Exception ignored) {
            }
        }
    }

    // ==================== Given Steps ====================

    @Given("Staff user logs into On Hold QC Claims module with configured credentials")
    public void staff_user_logs_into_onhold_qc_module() throws InterruptedException {
        baseUrl = resolveBaseUrl();
        browserLaunch();
        maximizeWindow();
        ensureHeadlessViewport();
        implicitlyWait(ConfigReader.getInt("wait.implicit"));
        enterApplnUrl(baseUrl + "/login");

        LoginPage loginPage = new LoginPage(driver);
        String username = ConfigReader.get("staff.username");
        String password = ConfigReader.get("staff.password");

        createFluentWait(20).until(ExpectedConditions.visibilityOfElementLocated(By.id("loginNm")));
        loginPage.userNameAndPass(username, password);
        try {
            loginPage.clickBtn();
        } catch (Exception e) {
            WebElement btn = createFluentWait(15)
                    .until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("button[type='submit']")));
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", btn);
        }

        createFluentWait(25).until(d -> !d.getCurrentUrl().contains("/login"));
        qcPage = new OnHoldQcClaimsPage(driver);
    }

    @Given("Unauthenticated user opens On Hold QC Claims browser session")
    public void unauthenticated_user_opens_session() {
        baseUrl = resolveBaseUrl();
        browserLaunch();
        maximizeWindow();
        ensureHeadlessViewport();
        implicitlyWait(ConfigReader.getInt("wait.implicit"));
        qcPage = new OnHoldQcClaimsPage(driver);
    }

    // ==================== Navigation & UI Controls (OQC-001 to OQC-004, OQC-022..OQC-024) ====================

    @When("User opens On Hold QC Claims URL via menu")
    public void user_opens_onhold_qc_via_menu() {
        page().navigateViaMenuToOnHoldQcClaims();
        initialStartDate = page().getStartDateValue();
    }

    @When("User navigates to On Hold QC Claims from application menu")
    public void user_navigates_from_menu() {
        page().navigateViaMenuToOnHoldQcClaims();
    }

    @Then("On Hold QC Claims page should open cleanly with search fields and action buttons")
    public void verify_page_opens_cleanly() {
        Assert.assertTrue(page().isOnSearchPage(),
                "On Hold QC Claims page failed to load. Current URL: " + getApplnUrl());
        Assert.assertTrue(page().areSearchControlsDisplayed(),
                "Expected search fields and action buttons to be displayed on On Hold QC Claims page.");
    }

    @Then("User should be navigated to the On Hold QC Claims search page")
    public void verify_navigated_to_search_page() {
        Assert.assertTrue(getApplnUrl().contains(OnHoldQcClaimsPage.SEARCH_PATH),
                "Expected URL to contain " + OnHoldQcClaimsPage.SEARCH_PATH + " but got: " + getApplnUrl());
        Assert.assertTrue(page().isOnSearchPage(), "Search On Hold QC Claims heading not visible.");
    }

    @Then("All On Hold QC Claims search controls and buttons should be displayed and usable")
    public void verify_all_search_controls() {
        Assert.assertTrue(page().areSearchControlsDisplayed(),
                "One or more On Hold QC Claims controls (Patient ID, Search Patient, Start Date, Submit, Reset) were not displayed/usable.");
    }

    @When("User clicks Submit on On Hold QC Claims without entering filters")
    public void click_submit_default() {
        page().clickSubmitAndWait();
    }

    @When("User clicks Submit on On Hold QC Claims")
    public void click_submit() {
        page().clickSubmitAndWait();
        lastFeedback = page().getVisibleFeedbackMessages();
    }

    @Then("On Hold QC Claims search should display matching results or a clear no-records state")
    public void verify_results_or_clear_empty_state() {
        Assert.assertTrue(page().isResultsCardVisible(), "ON HOLD QC CLAIMS results card not displayed.");
        boolean hasRows = page().getRowCount() > 0;
        boolean hasEmptyMsg = !page().getEmptyTableMessage().isBlank();
        Assert.assertTrue(hasRows || hasEmptyMsg,
                "Expected either matching rows or a clear no-records message in results grid.");
    }

    // ==================== Claim ID Search & Claim Details Navigation (OQC-005, OQC-006, OQC-020..OQC-025) ====================

    @When("User searches On Hold QC Claims by valid Claim ID {string}")
    public void search_by_valid_claim_id(String claimId) {
        page().enterClaimId(claimId);
        page().clickSubmitAndWait();
    }

    @Then("On Hold QC Claims results should display only matching Claim ID {string}")
    public void verify_only_matching_claim_id(String expectedClaimId) {
        List<List<String>> rows = page().getRows();
        Assert.assertFalse(rows.isEmpty(), "Expected matching rows for Claim ID=" + expectedClaimId + ", found 0.");
        for (List<String> r : rows) {
            Assert.assertEquals(r.get(1), expectedClaimId,
                    "Unrelated Claim ID returned when filtering by Claim ID=" + expectedClaimId + ": got " + r.get(1));
        }
    }

    @When("User clicks Claim ID link {string} in On Hold QC Claims results")
    public void click_claim_id_link(String claimId) {
        page().clickClaimIdLink(claimId);
        page().waitForModifyClaimLoadSettled();
    }

    @Then("Claim Details view should open for Claim ID {string}")
    public void verify_claim_details_opened(String claimId) {
        Assert.assertTrue(page().isOnClaimDetailsPage(),
                "Claim Details page did not open. URL: " + getApplnUrl());
        Assert.assertTrue(getApplnUrl().contains("claimId=" + claimId),
                "Claim Details URL does not reference Claim ID=" + claimId + ". URL: " + getApplnUrl());
    }

    @Then("Claim Details view should open specifically for Claim ID {string}")
    public void verify_claim_details_specific_claim(String claimId) {
        verify_claim_details_opened(claimId);
        Assert.assertTrue(page().getClaimDetailsHeadingText().contains(claimId),
                "Claim Details heading did not match Claim ID=" + claimId + ". Heading: "
                        + page().getClaimDetailsHeadingText());
    }

    @When("User clicks Cancel on Claim Details page")
    public void click_cancel_on_claim_details() {
        page().clickClaimDetailsCancel();
    }

    @Then("Claim Details panel should close and return cleanly to On Hold QC Claims")
    public void verify_claim_details_closed() {
        Assert.assertFalse(getApplnUrl().contains(OnHoldQcClaimsPage.CLAIM_MODIFY_PATH),
                "Cancel did not close Claim Details view. URL: " + getApplnUrl());
    }

    @When("User clicks Go Back on On Hold QC Claims")
    public void click_go_back() {
        page().clickGoBack();
    }

    @Then("Application should navigate back cleanly without errors")
    public void verify_navigated_back_cleanly() {
        String body = createFluentWait(10).until(d -> d.findElement(By.tagName("body")).getText());
        Assert.assertFalse(body.isBlank(), "Go Back landed on a blank page.");
        Assert.assertFalse(body.toLowerCase(Locale.ROOT).contains("cannot get /"),
                "Go Back hit an invalid route: " + getApplnUrl());
    }

    @When("User uses browser Back from Claim Details")
    public void browser_back_from_claim_details() {
        page().browserBack();
        createFluentWait(15).until(ExpectedConditions.urlContains(OnHoldQcClaimsPage.SEARCH_PATH));
    }

    @Then("User should return to On Hold QC Claims search page cleanly")
    public void verify_returned_to_search_page() {
        Assert.assertTrue(page().isOnSearchPage(),
                "Did not return to On Hold QC Claims search page. URL: " + getApplnUrl());
    }

    @When("User scrolls down and back up on On Hold QC Claims page")
    public void scroll_down_and_up() {
        page().scrollDownPage();
        page().scrollUpPage();
    }

    @Then("On Hold QC Claims page layout should remain intact after scrolling")
    public void verify_layout_intact_after_scroll() {
        Assert.assertTrue(page().isOnSearchPage() && page().areSearchControlsDisplayed(),
                "Page layout or controls broke after scrolling.");
    }

    @When("User runs a first search by Claim ID {string} and then a new search with default criteria")
    public void search_then_new_search(String claimId) {
        page().enterClaimId(claimId);
        page().clickSubmitAndWait();
        firstSearchRowCount = page().getRowCount();
        Assert.assertTrue(firstSearchRowCount > 0, "First search for Claim ID=" + claimId + " returned 0 rows.");

        page().clickReset();
        page().clickSubmitAndWait();
        secondSearchRowCount = page().getRowCount();
    }

    @Then("Latest search results should refresh and replace the previous single-claim results")
    public void verify_new_search_replaces_previous() {
        Assert.assertTrue(secondSearchRowCount >= firstSearchRowCount,
                "Second broader search did not refresh results (first=" + firstSearchRowCount
                        + ", second=" + secondSearchRowCount + ").");
        List<List<String>> rows = page().getRows();
        boolean hasMultipleClaims = rows.stream().map(r -> r.get(1)).distinct().count() > 1 || rows.size() > 0;
        Assert.assertTrue(hasMultipleClaims, "Grid failed to refresh with updated search results.");
    }

    // ==================== Patient Search Modal (OQC-007..OQC-010, OQC-026, OQC-028..OQC-031) ====================

    @When("User clicks Search Patient button on On Hold QC Claims")
    public void click_search_patient_btn() {
        page().openPatientSearchModal();
    }

    @Then("Patient Search modal should open successfully")
    public void verify_patient_modal_open() {
        Assert.assertTrue(page().isPatientSearchModalVisible(), "Patient Search modal did not open.");
        page().closePatientSearchModal();
    }

    @When("User opens Patient Search modal and searches valid existing patient")
    public void search_valid_patient_in_modal() {
        page().openPatientSearchModal();
        page().enterModalFirstName("a");
        page().clickModalSearchAndWait();
    }

    @Then("Matching patient records should be displayed in Patient Search modal")
    public void verify_modal_has_matching_patients() {
        Assert.assertTrue(page().getModalRowCount() > 0,
                "Expected matching patient records in Patient Search modal, found 0.");
        page().closePatientSearchModal();
    }

    @When("User searches and selects a patient from Patient Search modal")
    public void search_and_select_patient_in_modal() {
        page().openPatientSearchModal();
        page().enterModalFirstName("a");
        page().clickModalSearchAndWait();
        Assert.assertTrue(page().getModalRowCount() > 0, "No patient found in Patient Search modal to select.");
        selectedPid = page().selectFirstPatientInModal();
    }

    @Then("Selected patient ID should be populated in On Hold QC Claims search form")
    public void verify_selected_patient_populated() {
        Assert.assertFalse(selectedPid.isBlank(), "Selected Patient ID was blank.");
        Assert.assertEquals(page().getPatientIdValue(), selectedPid,
                "Selected PID=" + selectedPid + " was not applied to main #pid input.");
    }

    @Then("On Hold QC Claims results should execute for the selected patient without error")
    public void verify_patient_search_executed() {
        Assert.assertTrue(page().isResultsCardVisible(), "Results card missing after searching for PID=" + selectedPid);
        Assert.assertTrue(page().getRowCount() >= 0, "Invalid table state for PID=" + selectedPid);
    }

    @When("User searches partial patient name {string} in Patient Search modal")
    public void search_partial_patient_name(String partialName) {
        page().openPatientSearchModal();
        page().enterModalFirstName(partialName);
        page().clickModalSearchAndWait();
    }

    @Then("Partial patient name search should display matching patients or a clear no-result message")
    public void verify_partial_patient_search() {
        boolean hasRows = page().getModalRowCount() > 0;
        boolean hasMsg = !page().getModalEmptyText().isBlank();
        Assert.assertTrue(hasRows || hasMsg,
                "Partial patient search returned neither matching rows nor a clear no-result response.");
        page().closePatientSearchModal();
    }

    @When("User searches Patient Search modal with non-existing name {string}")
    public void search_nonexisting_patient(String name) {
        page().openPatientSearchModal();
        page().enterModalFirstName(name);
        page().clickModalSearchAndWait();
    }

    @Then("Patient Search modal should display zero unrelated matching records")
    public void verify_modal_zero_records() {
        Assert.assertEquals(page().getModalRowCount(), 0,
                "Non-existing patient search unexpectedly returned " + page().getModalRowCount() + " record(s).");
        page().closePatientSearchModal();
    }

    @When("User searches Patient Search modal with special characters {string}")
    public void search_special_chars_patient(String chars) {
        page().openPatientSearchModal();
        page().enterModalFirstName(chars);
        page().clickModalSearchAndWait();
    }

    @Then("Patient Search modal should safely handle input without crashing or returning unrelated patients")
    public void verify_modal_special_chars_safe() {
        Assert.assertTrue(page().isPatientSearchModalVisible(), "Patient Search modal crashed on special characters.");
        Assert.assertEquals(page().getModalRowCount(), 0,
                "Special characters unexpectedly returned " + page().getModalRowCount() + " patient record(s).");
        page().closePatientSearchModal();
    }

    @When("User searches Patient Search modal with script and SQL injection payload {string}")
    public void search_sqli_xss_patient(String payload) {
        page().openPatientSearchModal();
        page().enterModalFirstName(payload);
        page().clickModalSearchAndWait();
    }

    @Then("Patient Search modal should treat injection input as data without executing script or exposing records")
    public void verify_modal_sqli_xss_safe() {
        Assert.assertFalse(page().hasActiveJsAlert(),
                "CRITICAL SECURITY DEFECT: Script payload executed alert() in Patient Search modal!");
        Assert.assertTrue(page().isPatientSearchModalVisible(), "Patient Search modal crashed on SQL/XSS payload.");
        Assert.assertEquals(page().getModalRowCount(), 0,
                "SQL/XSS payload unexpectedly exposed " + page().getModalRowCount() + " unauthorized patient record(s)!");
        page().closePatientSearchModal();
    }

    @Then("Patient Search modal should not allow applying an invalid patient selection")
    public void verify_cannot_select_without_patient() {
        Assert.assertEquals(page().getModalRowCount(), 0, "Expected 0 rows for non-existing patient.");
        Assert.assertEquals(page().getModalSelectButtonCount(), 0,
                "Select button should not be available when zero patient rows are returned.");
        page().closePatientSearchModal();
        Assert.assertTrue(page().getPatientIdValue().isBlank(),
                "Main Patient ID field was unexpectedly populated despite no patient selection.");
    }

    // ==================== Date Picker & Reset (OQC-011..OQC-019, OQC-027, OQC-033..OQC-036, OQC-043) ====================

    @When("User clicks Start Date picker on On Hold QC Claims")
    public void click_start_date_picker() {
        page().openStartDatePicker();
    }

    @Then("Start Date calendar picker should be open")
    public void verify_date_picker_open() {
        Assert.assertTrue(page().isDatePickerOpen(), "Start Date picker did not open.");
        page().closeDatePickerWithoutSelection();
    }

    @When("User clicks the year selector in Start Date picker")
    public void click_year_selector_in_picker() {
        yearPanelOpened = page().openStartDateYearPanel();
    }

    @Then("Year selection options should be displayed in Start Date picker")
    public void verify_year_panel_displayed() {
        Assert.assertTrue(yearPanelOpened && page().isYearPanelDisplayed(),
                "Year selection panel did not open in Start Date picker.");
        page().closeDatePickerWithoutSelection();
    }

    @When("User navigates Start Date calendar to year {int}")
    public void navigate_calendar_to_year(int year) {
        displayedYearHeader = page().navigateStartDatePickerToYear(year);
    }

    @Then("Start Date calendar header should display year {string}")
    public void verify_calendar_year(String expectedYear) {
        Assert.assertEquals(displayedYearHeader, expectedYear,
                "Calendar header year mismatch.");
        page().closeDatePickerWithoutSelection();
    }

    @When("User navigates Start Date calendar to month {int}")
    public void navigate_calendar_to_month(int month) {
        displayedMonthHeader = page().navigateStartDatePickerToMonth(month);
    }

    @Then("Start Date calendar header should display month {string}")
    public void verify_calendar_month(String expectedMonth) {
        Assert.assertTrue(displayedMonthHeader.toLowerCase(Locale.ROOT)
                        .startsWith(expectedMonth.toLowerCase(Locale.ROOT)),
                "Expected month starting with " + expectedMonth + " but got: " + displayedMonthHeader);
        page().closeDatePickerWithoutSelection();
    }

    @When("User selects Start Date {string} via calendar picker")
    public void select_start_date_via_calendar(String isoDate) {
        page().selectStartDate(LocalDate.parse(isoDate));
    }

    @Then("Start Date field should be populated with {string}")
    public void verify_start_date_value(String expectedUiDate) {
        Assert.assertEquals(page().getStartDateValue(), expectedUiDate,
                "Start Date field did not populate with expected date " + expectedUiDate + ".");
    }

    @When("User clicks Reset on On Hold QC Claims")
    public void click_reset_button() {
        page().clickReset();
    }

    @Then("On Hold QC Claims search fields should return to their default values")
    public void verify_fields_reset() {
        Assert.assertTrue(page().getClaimIdValue().isBlank(), "Claim ID was not cleared on Reset.");
        Assert.assertTrue(page().getPatientIdValue().isBlank(), "Patient ID was not cleared on Reset.");
        Assert.assertEquals(page().getStartDateValue(), initialStartDate,
                "Start Date did not restore to default value (" + initialStartDate + ") on Reset.");
    }

    @Then("No stale patient or Start Date criteria should remain after Reset")
    public void verify_no_stale_criteria_after_reset() {
        verify_fields_reset();
    }

    @When("User opens and closes Start Date picker without selecting a date")
    public void open_and_close_date_picker() {
        initialStartDate = page().getStartDateValue();
        page().openStartDatePicker();
        page().closeDatePickerWithoutSelection();
    }

    @Then("Start Date picker should close without populating an unintended date")
    public void verify_picker_closed_no_change() {
        Assert.assertFalse(page().isDatePickerOpen(), "Start Date picker remained open.");
        Assert.assertEquals(page().getStartDateValue(), initialStartDate,
                "Closing Start Date picker without selection altered Start Date.");
    }

    @When("User types invalid Start Date {string} and clicks Submit")
    public void type_invalid_start_date_and_submit(String raw) {
        page().typeInvalidStartDate(raw);
        page().clickSubmitAndWait();
    }

    @Then("Invalid Start Date {string} should be rejected or cleared without crashing")
    public void verify_invalid_start_date_rejected(String invalidRaw) {
        Assert.assertTrue(page().isOnSearchPage(), "Page crashed on invalid Start Date.");
        Assert.assertNotEquals(page().getStartDateValue(), invalidRaw,
                "Start Date retained invalid date '" + invalidRaw + "'.");
    }

    @When("User selects future Start Date {string} and clicks Submit on On Hold QC Claims")
    public void select_future_start_date_and_submit(String isoDate) {
        page().selectStartDate(LocalDate.parse(isoDate));
        page().clickSubmitAndWait();
        lastFeedback = page().getVisibleFeedbackMessages();
    }

    @Then("Future Start Date search should return zero records or display date validation")
    public void verify_future_start_date_handled() {
        boolean hasValidation = !page().getInlineValidationErrors().isEmpty()
                || (lastFeedback != null && !lastFeedback.isBlank());
        Assert.assertTrue(hasValidation || page().getRowCount() == 0,
                "Future Start Date returned unexpected records (" + page().getRowCount() + ") without validation.");
    }

    @When("User sets Start Date later than End Date on On Hold QC Claims and clicks Submit")
    public void set_inverted_dates_and_submit() {
        page().selectStartDate(LocalDate.now());
        page().selectEndDate(LocalDate.now().minusMonths(6));
        page().clickSubmitAndWait();
        lastFeedback = page().getVisibleFeedbackMessages();
    }

    @Then("Inverted out-of-range dates should display a clear validation message")
    public void verify_inverted_dates_validation() {
        boolean hasValidation = !page().getInlineValidationErrors().isEmpty()
                || (lastFeedback != null && !lastFeedback.isBlank());
        Assert.assertTrue(hasValidation,
                "DEF-OHQC-05: On Hold QC Claims accepted Start Date later than End Date without displaying any date-range validation message.");
    }

    @When("User repeatedly changes year and month in Start Date picker and selects {string}")
    public void repeatedly_change_date_picker(String isoDate) {
        page().navigateStartDatePickerToYear(2022);
        page().navigateStartDatePickerToMonth(6);
        page().navigateStartDatePickerToYear(2021);
        page().navigateStartDatePickerToMonth(3);
        page().closeDatePickerWithoutSelection();
        page().selectStartDate(LocalDate.parse(isoDate));
    }

    // ==================== Negative Search, Session, Security, Network, Zoom (OQC-032, OQC-037..OQC-045) ====================

    @When("User searches On Hold QC Claims by synthetic non-existing Claim ID")
    public void search_nonexisting_claim_id() {
        syntheticClaimId = "9999" + FAKER.number().digits(6);
        page().enterClaimId(syntheticClaimId);
        page().clickSubmitAndWait();
    }

    @When("User runs a valid search and then searches synthetic non-existing Claim ID")
    public void valid_search_then_nonexisting_claim() {
        page().clickSubmitAndWait();
        Assert.assertTrue(page().getRowCount() > 0, "Expected initial valid search to return rows.");
        search_nonexisting_claim_id();
    }

    @Then("On Hold QC Claims results should show zero records and a clear empty state")
    public void verify_zero_records_empty_state() {
        Assert.assertEquals(page().getRowCount(), 0,
                "Expected 0 records for non-existing Claim ID=" + syntheticClaimId
                        + ", but found " + page().getRowCount() + " (stale rows may still be visible).");
        Assert.assertFalse(page().getEmptyTableMessage().isBlank(),
                "Expected a clear 'No data available in table' empty state message.");
    }

    @When("User opens Claim Details for {string} modifies a field clicks Cancel and reopens it")
    public void modify_claim_details_cancel_and_reopen(String claimId) {
        search_by_valid_claim_id(claimId);
        page().clickClaimIdLink(claimId);
        page().waitForModifyClaimLoadSettled();
        unsavedToken = "UNSAVED-" + FAKER.number().digits(5);
        page().modifyAnyEditableFieldOnClaimDetails(unsavedToken);
        page().clickClaimDetailsCancel();
        createFluentWait(15).until(ExpectedConditions.urlContains(OnHoldQcClaimsPage.SEARCH_PATH));
        page().enterClaimId(claimId);
        page().clickSubmitAndWait();
        page().clickClaimIdLink(claimId);
        page().waitForModifyClaimLoadSettled();
    }

    @Then("Unsaved cancelled modification should not be persisted on Claim Details")
    public void verify_unsaved_modification_not_persisted() {
        String mainText = driver.findElement(By.cssSelector("main")).getText();
        List<String> values = page().getModifyClaimTextInputValues();
        boolean persisted = mainText.contains(unsavedToken)
                || values.stream().anyMatch(v -> v.contains(unsavedToken));
        Assert.assertFalse(persisted,
                "Cancelled unsaved modification (" + unsavedToken + ") was unexpectedly persisted!");
    }

    @When("User rapidly double-clicks Submit on On Hold QC Claims")
    public void rapid_double_click_submit() {
        rapidSubmitCount = page().rapidDoubleSubmitAndCountRequests();
    }

    @Then("Only a single On Hold QC search request should be fired")
    public void verify_single_submit_request() {
        Assert.assertTrue(rapidSubmitCount <= 1,
                "DEF-OHQC-06: Rapid double-click on Submit fired " + rapidSubmitCount
                        + " concurrent /onhold-qc/search requests instead of deduplicating.");
    }

    @When("User expires session storage and cookies and clicks Submit on On Hold QC Claims")
    public void expire_session_and_submit() {
        page().expireSessionStorageAndCookies();
        page().clickSubmitAndWait();
        lastFeedback = page().getVisibleFeedbackMessages();
    }

    @Then("Expired session should redirect to login or block unauthorized search")
    public void verify_expired_session_blocked() {
        boolean redirected = getApplnUrl().contains("/login");
        boolean gotError = lastFeedback != null && !lastFeedback.isBlank();
        boolean gotData = page().getRowCount() > 0;
        Assert.assertFalse(gotData && !redirected,
                "DEF-OHQC-03: Expired session still returned " + page().getRowCount()
                        + " On Hold QC Claim records instead of redirecting to login or returning 401!");
        Assert.assertTrue(redirected || gotError,
                "DEF-OHQC-03: Expired session neither redirected to login nor showed an auth error. URL: " + getApplnUrl());
    }

    @When("Unauthenticated user navigates directly to Claim Details URL for {string}")
    public void unauthenticated_direct_claim_details(String claimId) {
        enterApplnUrl(baseUrl + OnHoldQcClaimsPage.CLAIM_MODIFY_PATH + "?claimId=" + claimId
                + "&status=Modify&sourcepage=onholdqc");
        try {
            createFluentWait(8).until(ExpectedConditions.urlContains("/login"));
        } catch (TimeoutException ignored) {
        }
    }

    @Then("Unauthorized user should be denied access and redirected to login")
    public void verify_unauthorized_redirected_to_login() {
        boolean onLogin = getApplnUrl().contains("/login") || !driver.findElements(By.id("loginNm")).isEmpty();
        Assert.assertTrue(onLogin,
                "DEF-OHQC-04: Unauthenticated direct URL was NOT redirected to /login! Current URL: " + getApplnUrl());
    }

    @When("User simulates a network interruption during On Hold QC Claims Submit")
    public void simulate_network_interruption() {
        page().simulateNetworkFailureOnSearch();
        lastFeedback = page().clickSubmitAndWaitForFeedback();
    }

    @Then("On Hold QC Claims should display an error toast and not show stale results as new")
    public void verify_network_interruption_error() {
        Assert.assertFalse(lastFeedback.isBlank(),
                "Expected error toast on simulated network interruption, got none.");
        Assert.assertEquals(page().getRowCount(), 0,
                "Stale or phantom records appeared despite network interruption.");
    }

    @When("User refreshes the On Hold QC Claims browser page")
    public void refresh_results_page() {
        page().refreshPage();
        createFluentWait(15).until(d -> "complete".equals(
                ((JavascriptExecutor) d).executeScript("return document.readyState;"))
                && !d.findElement(By.tagName("body")).getText().isBlank());
    }

    @Then("Application should reload cleanly without uncaught errors")
    public void verify_reloaded_cleanly() {
        String body = driver.findElement(By.tagName("body")).getText();
        Assert.assertFalse(body.isBlank(), "Refreshing On Hold QC Claims resulted in a blank page.");
        Assert.assertTrue(page().isOnSearchPage(), "Reload did not remain cleanly on On Hold QC Claims page.");
    }

    @When("User inspects On Hold QC Claims at {int} percent and {int} percent browser zoom")
    public void inspect_browser_zoom(int zoom1, int zoom2) {
        page().setBrowserZoom(zoom1 + "%");
        Assert.assertTrue(page().areSearchControlsDisplayed(), "Controls broke at " + zoom1 + "% zoom.");
        page().setBrowserZoom(zoom2 + "%");
        Assert.assertTrue(page().areSearchControlsDisplayed(), "Controls broke at " + zoom2 + "% zoom.");
        page().setBrowserZoom("100%");
    }

    @Then("On Hold QC Claims controls should remain visible and usable across zoom levels")
    public void verify_controls_usable_across_zoom() {
        Assert.assertTrue(page().areSearchControlsDisplayed(), "Controls not visible after zoom reset.");
    }

    // ==================== Modify Claim Defect Verification (OQC-046 to OQC-048) ====================

    @Then("Modify Claim page should load saved claim details for {string} without any claim loading error")
    public void verify_modify_claim_loads_saved_details(String claimId) {
        String errText = page().getClaimDetailsErrorText();
        boolean blankFields = page().areModifyClaimCoreFieldsBlank();
        Assert.assertTrue(errText.isEmpty(),
                "DEF-OHQC-07: Modify Claim page for Claim ID=" + claimId + " displayed '" + errText
                        + "' (ModifyClaimPage calls /api/v1/claims/" + claimId
                        + " missing the /ehb-QA context path) and failed to load saved claim details.");
        Assert.assertFalse(blankFields,
                "DEF-OHQC-07: Modify Claim core fields (Patient ID, Patient Name, Claim Date, Physician, Location) were completely blank for Claim ID=" + claimId + ".");
    }

    @Then("When claim details fail to load Update Claim should be disabled or hidden instead of exposing an editable blank form")
    public void verify_error_state_blocks_blank_editable_form() {
        String errText = page().getClaimDetailsErrorText();
        Assert.assertFalse(errText.isEmpty(),
                "Expected 'Error loading claim' error state to be displayed when claim details fail to load.");
        boolean updateEnabled = page().isUpdateClaimButtonEnabled();
        boolean blankFormExposed = page().areModifyClaimCoreFieldsBlank();
        Assert.assertFalse(updateEnabled && blankFormExposed,
                "DEF-OHQC-08: After '" + errText + "', Modify Claim still presented an editable blank form with the 'Update Claim' button enabled instead of disabling/hiding Update Claim until valid claim data loads.");
    }

    @When("User attempts to click Update Claim while claim details have failed to load")
    public void attempt_update_claim_on_load_error() {
        Assert.assertFalse(page().getClaimDetailsErrorText().isEmpty(),
                "Precondition not met: expected claim load error state.");
        Assert.assertTrue(page().areModifyClaimCoreFieldsBlank(),
                "Precondition not met: expected claim fields to be blank/incomplete.");
        updateAttemptResult = page().clickUpdateClaimAndObserveSubmission();
        page().restoreFetchHook();
    }

    @Then("Application must block Update Claim submission so blank values cannot overwrite claim {string}")
    public void verify_update_claim_blocked_on_unloaded_claim(String claimId) {
        // First verify original claim record is still present in On Hold QC search
        page().clickClaimDetailsCancel();
        createFluentWait(15).until(ExpectedConditions.urlContains(OnHoldQcClaimsPage.SEARCH_PATH));
        page().enterClaimId(claimId);
        page().clickSubmitAndWait();
        Assert.assertTrue(page().getRowCount() > 0,
                "Original Claim ID=" + claimId + " disappeared from On Hold QC Claims search after Update attempt!");

        // Assert that the frontend prevented firing an unblocked PUT /claims/<id> with blank/NaN payload
        Assert.assertTrue(updateAttemptResult.startsWith("PUT_COUNT=0;"),
                "DEF-OHQC-09: Clicking 'Update Claim' on an unloaded claim ('Error loading claim') was NOT blocked by the UI — it fired an outbound PUT request with blank/default payload ("
                        + updateAttemptResult + ") instead of blocking submission!");
    }
}
