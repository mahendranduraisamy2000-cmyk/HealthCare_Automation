package com.egypt.step;

import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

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
import com.egypt.page.PaymentRecordsPage;
import com.egypt.utills.BaseClass;
import com.egypt.utills.ConfigReader;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import net.datafaker.Faker;

/**
 * Step Definitions for TC020_PaymentRecords.feature (@PaymentRecords, SPR-001 to SPR-050).
 *
 * Engineering & Compliance Standards:
 * - Zero Thread.sleep(): strictly FluentWait / WebDriverWait + ExpectedConditions.
 * - Synthetic non-PII test data via Datafaker (net.datafaker.Faker for Java 17+).
 * - HIPAA Test Hygiene: never hardcode patient PII; mask patient names in assertion failure logs.
 * - Headless-safe viewport sizing (1920x1080) and JS click fallback on login button.
 */
public class TC020_PaymentRecords_StepDefination extends BaseClass {

    private static final Faker FAKER = new Faker(Locale.ENGLISH);
    private static final String DEFAULT_BASE_URL = "http://140.245.197.45:8080/ehb-QA";
    private static final DateTimeFormatter UI_DATE_FMT = DateTimeFormatter.ofPattern("MM/dd/yyyy");

    // Cross-scenario tracker so SPR-038 can verify a genuinely applied Copay ID after refresh
    private static String lastAppliedCopayIdForRefreshCheck = "";

    private PaymentRecordsPage sprPage;

    // Scenario state
    private String targetPatientName = "";
    private String targetPatientId = "";
    private String targetProviderA = "";
    private String targetProviderB = "";
    private LocalDate rangeStart;
    private LocalDate rangeEnd;
    private String entryDateSearchUrl = "";
    private String dosSearchUrl = "";
    private String lastFeedback = "";
    private int applyRequestCount = 0;
    private int sessionBStatus = -1;
    private String page1FirstCopay = "";
    private String appliedCopay1 = "";
    private String appliedCopay2 = "";
    private String unselectedCopay = "";

    private PaymentRecordsPage page() {
        if (sprPage == null) {
            sprPage = new PaymentRecordsPage(driver);
        }
        return sprPage;
    }

    private String resolveBaseUrl() {
        String configured = ConfigReader.get("app.url");
        return (configured == null || configured.isBlank()) ? DEFAULT_BASE_URL : configured.replaceAll("/$", "");
    }

    /** HIPAA helper: masks patient names in assertion failure messages. */
    private String maskName(String raw) {
        if (raw == null || raw.isBlank()) {
            return "[EMPTY]";
        }
        String t = raw.trim();
        if (t.length() <= 2) {
            return "***";
        }
        return t.charAt(0) + "***" + t.charAt(t.length() - 1);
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

    private void loadWideDatasetIfNeeded() {
        page().clickSearchAndWait();
        if (page().getRowCount() < 10 || !page().isNextPageEnabled()) {
            page().setStartDate(LocalDate.now().minusYears(5));
            page().clickSearchAndWait();
        }
    }

    // ==================== Background & Navigation ====================

    @Given("Staff user logs into Search Payment Records module with configured credentials")
    public void staff_user_logs_into_spr_module() throws InterruptedException {
        String baseUrl = resolveBaseUrl();
        browserLaunch();
        if ("true".equalsIgnoreCase(System.getProperty("headless", "false"))) {
            getDriver().manage().window().setSize(new Dimension(1920, 1080));
        } else {
            maximizeWindow();
        }
        implicitlyWait(ConfigReader.getInt("wait.implicit"));
        String loginUrl = baseUrl + "/login";
        enterApplnUrl(loginUrl);

        By loginInput = By.id("loginNm");
        try {
            createFluentWait(15).until(d -> {
                Object ready = ((JavascriptExecutor) d).executeScript("return document.readyState;");
                WebElement el = d.findElement(loginInput);
                return "complete".equals(ready) && el.isDisplayed() && el.isEnabled();
            });
        } catch (TimeoutException retryLoad) {
            enterApplnUrl(loginUrl);
            createFluentWait(30).until(ExpectedConditions.visibilityOfElementLocated(loginInput));
        }

        LoginPage loginPage = new LoginPage(driver);
        String username = ConfigReader.get("staff.username");
        String password = ConfigReader.get("staff.password");
        String displayName = ConfigReader.get("staff.displayName");
        loginPage.userNameAndPass(username, password);
        try {
            loginPage.clickBtn();
        } catch (ElementClickInterceptedException e) {
            WebElement sub = driver.findElement(By.cssSelector("button[type='submit']"));
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", sub);
        }

        createFluentWait(30).until(d -> !d.getCurrentUrl().contains("/login")
                && d.findElement(By.tagName("body")).getText().toUpperCase(Locale.ROOT)
                        .contains(displayName.toUpperCase(Locale.ROOT)));

        sprPage = new PaymentRecordsPage(driver);
    }

    @When("User navigates to Billing Details Search Payment Records page")
    public void user_navigates_to_spr_page() {
        page().navigateToSearchPaymentRecords();
    }

    @Then("Search Payment Records page should display all search fields and action buttons")
    public void verify_spr_page_opens() {
        Assert.assertTrue(page().areAllSearchControlsDisplayed(),
                "Search Payment Records page did not display all expected search fields & action buttons. URL: "
                        + getApplnUrl());
    }

    @Then("Default Search Payment Records filters should show ALL provider Entry Date selected and default dates")
    public void verify_default_spr_filters() {
        Assert.assertEquals(page().getSelectedProviderText().toUpperCase(Locale.ROOT), "ALL",
                "Default Physician/Provider Name is not ALL.");
        Assert.assertTrue(page().isEntryDateSelected(),
                "Entry Date radio option should be selected by default.");
        Assert.assertFalse(page().isDosSelected(),
                "DOS radio option should not be selected by default.");
        Assert.assertFalse(page().getStartDateValue().isBlank(), "Default From Date should not be blank.");
        Assert.assertFalse(page().getEndDateValue().isBlank(), "Default End Date should not be blank.");
    }

    // ==================== Patient Name & Injection Search (SPR-003 to SPR-008) ====================

    @When("User searches payment records using an existing valid patient name")
    public void search_by_existing_valid_patient_name() {
        loadWideDatasetIfNeeded();
        List<List<String>> rows = page().getRows();
        Assert.assertFalse(rows.isEmpty(), "No unapplied payment records available to discover a valid patient name.");
        targetPatientName = rows.get(0).get(2).trim();
        page().clickReset();
        page().enterPatientName(targetPatientName);
        page().clickSearchAndWait();
    }

    @Then("Payment search results should display only records matching that patient name")
    public void verify_only_matching_patient_name_rows() {
        List<List<String>> rows = page().getRows();
        Assert.assertFalse(rows.isEmpty(),
                "Expected matching records for patient " + maskName(targetPatientName) + ", found 0.");
        boolean allMatch = rows.stream()
                .allMatch(r -> r.size() > 2
                        && r.get(2).trim().equalsIgnoreCase(targetPatientName.trim()));
        Assert.assertTrue(allMatch,
                "DEF-SPR-01: Patient Name filter ('" + maskName(targetPatientName)
                        + "') is ignored by /payment-record/search; unrelated patients were returned ("
                        + rows.size() + " rows on page 1).");
    }

    @When("User searches payment records using a partial patient name")
    public void search_by_partial_patient_name() {
        loadWideDatasetIfNeeded();
        List<List<String>> rows = page().getRows();
        Assert.assertFalse(rows.isEmpty(), "No unapplied payment records available.");
        String full = rows.get(0).get(2).trim();
        targetPatientName = full.split("\\s+")[0];
        page().clickReset();
        page().enterPatientName(targetPatientName);
        page().clickSearchAndWait();
    }

    @Then("Payment search results should display only records matching the partial patient name")
    public void verify_only_partial_patient_name_rows() {
        List<List<String>> rows = page().getRows();
        Assert.assertFalse(rows.isEmpty(),
                "Expected matching records for partial name " + maskName(targetPatientName));
        String partialLower = targetPatientName.trim().toLowerCase(Locale.ROOT);
        boolean allMatch = rows.stream()
                .allMatch(r -> r.size() > 2 && r.get(2).toLowerCase(Locale.ROOT).contains(partialLower));
        Assert.assertTrue(allMatch,
                "DEF-SPR-01: Partial Patient Name filter ('" + maskName(targetPatientName)
                        + "') is ignored by /payment-record/search; unrelated patients were returned.");
    }

    @When("User searches payment records using a valid patient name padded with leading and trailing spaces")
    public void search_by_padded_patient_name() {
        loadWideDatasetIfNeeded();
        List<List<String>> rows = page().getRows();
        Assert.assertFalse(rows.isEmpty(), "No unapplied payment records available.");
        targetPatientName = rows.get(0).get(2).trim();
        page().clickReset();
        page().enterPatientName("   " + targetPatientName + "   ");
        page().clickSearchAndWait();
    }

    @Then("Payment search results should trim spaces and display only records matching that patient name")
    public void verify_trimmed_patient_name_rows() {
        verify_only_matching_patient_name_rows();
    }

    @When("User searches payment records with non-existing patient name {string}")
    public void search_by_nonexisting_patient_name(String name) {
        targetPatientName = name;
        page().enterPatientName(name);
        page().clickSearchAndWait();
    }

    @Then("Payment search should return zero records and no-results message")
    public void verify_zero_records_and_no_results_message() {
        int count = page().getRowCount();
        Assert.assertEquals(count, 0,
                "DEF-SPR-01: Expected 0 payment records, but application returned " + count
                        + " unrelated rows (Patient Name filter not sent to backend or filter not applied).");
        String empty = page().getEmptyTableMessage();
        Assert.assertFalse(empty.isBlank(),
                "Expected a clear no-results message when 0 records match.");
    }

    @When("User searches payment records with patient name {string}")
    public void search_by_arbitrary_patient_name(String raw) {
        targetPatientName = raw;
        page().enterPatientName(raw);
        page().clickSearchAndWait();
    }

    @Then("Payment search should safely validate or return zero unrelated records")
    public void verify_special_chars_safe_or_zero() {
        Assert.assertTrue(page().isOnSearchPaymentRecordsPage(), "Page became unstable after special-character input.");
        boolean hasValidation = !page().getInlineValidationErrors().isEmpty()
                || !page().getVisibleFeedbackMessages().isEmpty();
        Assert.assertTrue(hasValidation || page().getRowCount() == 0,
                "DEF-SPR-01: Special-character Patient Name input neither triggered validation nor returned 0 records (returned "
                        + page().getRowCount() + " unrelated rows).");
    }

    @When("User searches payment records with injection payload {string}")
    public void search_by_injection_payload(String payload) {
        page().enterPatientName(payload);
        page().clickSearchAndWait();
    }

    @Then("Payment search should treat payload as data without returning unauthorized records")
    public void verify_injection_payload_no_unauthorized_records() {
        Assert.assertTrue(page().isOnSearchPaymentRecordsPage(), "Page became unstable after injection payload.");
        Assert.assertEquals(page().getRowCount(), 0,
                "DEF-SPR-01: SQL/XSS payload in Patient Name returned " + page().getRowCount()
                        + " unrelated/unauthorized records instead of 0 (Patient Name filter ignored).");
    }

    // ==================== Patient ID & Selector (SPR-009 to SPR-012) ====================

    @When("User clicks Search Patient button on Search Payment Records")
    public void click_search_patient_btn() {
        page().clickSearchPatient();
    }

    @Then("Patient selection page should open and allow selecting a patient")
    public void verify_select_patient_opens() {
        Assert.assertTrue(page().isOnSelectPatientPage(),
                "Select Patient page did not open. URL: " + getApplnUrl());
    }

    @When("User selects an existing patient with unapplied payments via Search Patient and searches")
    public void select_existing_patient_via_selector_and_search() {
        loadWideDatasetIfNeeded();
        List<List<String>> rows = page().getRows();
        Assert.assertFalse(rows.isEmpty(), "No unapplied payment records available to discover an existing Patient ID.");
        targetPatientId = rows.get(0).get(1).trim();
        page().clickSearchPatient();
        page().searchAndSelectPatientById(targetPatientId);
        page().setStartDate(LocalDate.now().minusYears(5));
        page().clickSearchAndWait();
    }

    @Then("Selected Patient ID should be populated and results restricted to that patient")
    public void verify_selected_pid_populated_and_restricted() {
        Assert.assertEquals(page().getPatientIdValue(), targetPatientId,
                "Selected Patient ID was not populated into #pid.");
        List<List<String>> rows = page().getRows();
        Assert.assertFalse(rows.isEmpty(), "No unapplied payments returned for PID=" + targetPatientId);
        boolean allMatch = rows.stream().allMatch(r -> r.size() > 1 && r.get(1).trim().equals(targetPatientId));
        Assert.assertTrue(allMatch, "Results included records for a Patient ID other than " + targetPatientId);
    }

    @When("User leaves Patient ID blank and clicks Search on Search Payment Records")
    public void search_with_blank_patient_id() {
        Assert.assertTrue(page().getPatientIdValue().isEmpty(), "Expected Patient ID to be blank initially.");
        page().clickSearchAndWait();
    }

    @Then("Blank Patient ID search should execute cleanly without error or unintended patient filter")
    public void verify_blank_pid_search() {
        Assert.assertTrue(page().isResultsCardVisible(), "Results card did not appear on blank Patient ID search.");
        Assert.assertFalse(page().getLastSearchRequestUrl().contains("pid="),
                "Blank Patient ID unexpectedly sent pid query parameter: " + page().getLastSearchRequestUrl());
    }

    @When("User searches an unavailable synthetic Patient ID in Search Patient selector")
    public void search_unavailable_pid_in_selector() {
        targetPatientId = "9999" + FAKER.number().digits(6);
        page().clickSearchPatient();
        page().searchPatientInSelectorById(targetPatientId);
    }

    @Then("Patient selector should show zero selectable records and a clear no-results message")
    public void verify_unavailable_pid_zero_results() {
        Assert.assertEquals(page().getRowCount(), 0,
                "Expected 0 selectable patients for synthetic unavailable PID=" + targetPatientId);
        Assert.assertFalse(page().getEmptyTableMessage().isBlank(),
                "Expected a clear no-results message in Select Patient.");
    }

    // ==================== Provider Filter (SPR-013 to SPR-016, SPR-049, SPR-050) ====================

    @When("User searches payment records with default ALL provider")
    public void search_with_default_all_provider() {
        Assert.assertEquals(page().getSelectedProviderText().toUpperCase(Locale.ROOT), "ALL");
        loadWideDatasetIfNeeded();
    }

    @Then("Payment search results should return eligible unapplied records across providers")
    public void verify_all_provider_results() {
        Assert.assertTrue(page().getRowCount() > 0,
                "Expected eligible unapplied payment records for default ALL provider, found 0.");
    }

    @When("User filters payment records by an existing provider with unapplied payments")
    public void filter_by_existing_provider() {
        loadWideDatasetIfNeeded();
        List<List<String>> rows = page().getRows();
        Assert.assertFalse(rows.isEmpty(), "No unapplied records found to discover an existing provider.");
        targetProviderA = rows.get(0).get(3).trim();
        page().selectProviderByContains(targetProviderA);
        page().clickSearchAndWait();
    }

    @Then("Payment search results should display only records for the selected provider")
    public void verify_only_selected_provider_rows() {
        List<List<String>> rows = page().getRows();
        Assert.assertFalse(rows.isEmpty(), "No records returned for selected provider " + targetProviderA);
        String provLower = targetProviderA.toLowerCase(Locale.ROOT);
        boolean allMatch = rows.stream()
                .allMatch(r -> r.size() > 3 && r.get(3).toLowerCase(Locale.ROOT).contains(provLower));
        Assert.assertTrue(allMatch,
                "Results contained rows not matching selected provider '" + targetProviderA + "'.");
    }

    @When("User searches payment records for Provider A and then switches to Provider B")
    public void search_provider_a_then_provider_b() {
        loadWideDatasetIfNeeded();
        Set<String> distinctProviders = new LinkedHashSet<>();
        for (List<String> r : page().getRows()) {
            if (r.size() > 3 && !r.get(3).isBlank()) {
                distinctProviders.add(r.get(3).trim());
            }
        }
        if (distinctProviders.size() < 2 && page().isNextPageEnabled()) {
            page().clickNextPage();
            for (List<String> r : page().getRows()) {
                if (r.size() > 3 && !r.get(3).isBlank()) {
                    distinctProviders.add(r.get(3).trim());
                }
            }
        }
        List<String> provs = new ArrayList<>(distinctProviders);
        Assert.assertFalse(provs.isEmpty(), "Expected at least 1 provider with unapplied payments.");
        targetProviderA = provs.get(0);

        page().selectProviderByContains(targetProviderA);
        page().clickSearchAndWait();
        Assert.assertTrue(page().getRowCount() > 0, "Provider A search returned 0 rows: " + targetProviderA);

        if (provs.size() >= 2) {
            targetProviderB = provs.get(1);
            page().selectProviderByContains(targetProviderB);
        } else {
            targetProviderB = page().selectFirstProviderNotIn(List.of(targetProviderA));
        }
        page().clickSearchAndWait();
    }

    @Then("Second search results should contain only Provider B records with no stale Provider A rows")
    public void verify_provider_b_only_no_stale_a() {
        List<List<String>> rows = page().getRows();
        String aLower = targetProviderA.toLowerCase(Locale.ROOT);
        boolean anyStaleA = rows.stream()
                .anyMatch(r -> r.size() > 3 && r.get(3).toLowerCase(Locale.ROOT).contains(aLower));
        Assert.assertFalse(anyStaleA,
                "Second search for Provider B ('" + targetProviderB
                        + "') retained stale rows from Provider A ('" + targetProviderA + "').");
    }

    @When("User filters payment records by a provider with no unapplied payments")
    public void filter_by_provider_with_no_payments() {
        loadWideDatasetIfNeeded();
        List<String> providersWithPayments = new ArrayList<>();
        for (List<String> r : page().getRows()) {
            if (r.size() > 3 && !r.get(3).isBlank()) {
                providersWithPayments.add(r.get(3).trim());
            }
        }
        if (page().isNextPageEnabled()) {
            page().clickNextPage();
            for (List<String> r : page().getRows()) {
                if (r.size() > 3 && !r.get(3).isBlank()) {
                    providersWithPayments.add(r.get(3).trim());
                }
            }
        }
        targetProviderA = page().selectFirstProviderNotIn(providersWithPayments);
        page().clickSearchAndWait();
    }

    // ==================== Date Filter & Entry Date / DOS (SPR-017 to SPR-025) ====================

    @When("User searches payment records for valid date range from one year ago to today")
    public void search_valid_one_year_date_range() {
        rangeStart = LocalDate.now().minusYears(1);
        rangeEnd = LocalDate.now();
        page().setStartDate(rangeStart);
        page().setEndDate(rangeEnd);
        page().clickSearchAndWait();
    }

    @Then("All returned payment records should fall within the selected date range")
    public void verify_records_within_date_range() {
        List<List<String>> rows = page().getRows();
        Assert.assertFalse(rows.isEmpty(), "Expected records within valid date range.");
        for (List<String> r : rows) {
            String entryDateStr = r.get(8).trim();
            if (entryDateStr.matches("\\d{4}-\\d{2}-\\d{2}")) {
                LocalDate d = LocalDate.parse(entryDateStr);
                Assert.assertTrue(!d.isBefore(rangeStart) && !d.isAfter(rangeEnd),
                        "Copay ID " + r.get(4) + " Entry Date " + entryDateStr
                                + " outside [" + rangeStart + " .. " + rangeEnd + "].");
            }
        }
    }

    @When("User searches payment records using the same From Date and End Date from an existing record")
    public void search_same_from_and_end_date() {
        loadWideDatasetIfNeeded();
        List<List<String>> rows = page().getRows();
        Assert.assertFalse(rows.isEmpty(), "No records found to derive a known date.");
        String dateIso = rows.get(0).get(8).trim();
        LocalDate sameDay = dateIso.matches("\\d{4}-\\d{2}-\\d{2}") ? LocalDate.parse(dateIso) : LocalDate.now();
        rangeStart = sameDay;
        rangeEnd = sameDay;
        page().setStartDate(sameDay);
        page().setEndDate(sameDay);
        page().clickSearchAndWait();
    }

    @Then("Same-day payment search should execute without date-range error and show matching records")
    public void verify_same_day_search() {
        Assert.assertTrue(page().getInlineValidationErrors().isEmpty(),
                "Unexpected validation error on same-day date search: " + page().getInlineValidationErrors());
        Assert.assertTrue(page().getRowCount() > 0,
                "DEF-SPR-05: Same-day payment search (From=End=" + rangeStart
                        + ") returned 0 records even though unapplied records exist on that exact date.");
    }

    @When("User searches default payment records and then searches empty range {string} to {string}")
    public void search_default_then_empty_range(String startIso, String endIso) {
        page().clickSearchAndWait();
        page().setStartDate(LocalDate.parse(startIso));
        page().setEndDate(LocalDate.parse(endIso));
        page().clickSearchAndWait();
    }

    @Then("Payment search should clear stale rows and display zero records with no-results message")
    public void verify_stale_rows_cleared_empty_range() {
        Assert.assertEquals(page().getRowCount(), 0,
                "Stale rows were retained or unexpected rows returned for empty historical range.");
        Assert.assertFalse(page().getEmptyTableMessage().isBlank(),
                "Expected no-results message for empty date range.");
    }

    @When("User searches payment records with From Date later than End Date")
    public void search_inverted_date_range() {
        LocalDate later = LocalDate.now();
        LocalDate earlier = LocalDate.now().minusMonths(6);
        page().setStartDate(later);
        page().setEndDate(earlier);
        page().clickSearchAndWait();
        lastFeedback = page().getVisibleFeedbackMessages();
    }

    @Then("Payment search should prevent inverted dates or display a clear date-range validation message")
    public void verify_inverted_date_range_rejected() {
        boolean hasValidation = !page().getInlineValidationErrors().isEmpty()
                || (lastFeedback != null && !lastFeedback.isBlank());
        Assert.assertTrue(hasValidation,
                "DEF-SPR-02: Search Payment Records accepted From Date later than End Date without displaying any date-range validation message.");
    }

    @When("User types invalid date {string} in From Date and clicks Search")
    public void type_invalid_date_and_search(String invalidDate) {
        page().typeInvalidStartDate(invalidDate);
        page().clickSearchAndWait();
    }

    @Then("Invalid date should be rejected or cleared without crashing or storing invalid text")
    public void verify_invalid_date_rejected() {
        Assert.assertTrue(page().isOnSearchPaymentRecordsPage(), "Page crashed on invalid date input.");
        Assert.assertNotEquals(page().getStartDateValue(), "32/15/2026",
                "From Date field retained impossible date '32/15/2026'.");
    }

    @When("User searches payment records for future date range {string} to {string}")
    public void search_future_date_range(String startIso, String endIso) {
        page().setStartDate(LocalDate.parse(startIso));
        page().setEndDate(LocalDate.parse(endIso));
        page().clickSearchAndWait();
        lastFeedback = page().getVisibleFeedbackMessages();
    }

    @Then("Future date range search should return zero unrelated records or display validation")
    public void verify_future_date_range_handled() {
        boolean hasValidation = !page().getInlineValidationErrors().isEmpty()
                || (lastFeedback != null && !lastFeedback.isBlank());
        Assert.assertTrue(hasValidation || page().getRowCount() == 0,
                "Future date range returned unexpected records (" + page().getRowCount() + ") without validation.");
    }

    @When("User selects Entry Date basis and searches payment records")
    public void search_by_entry_date() {
        page().selectEntryDateBasis();
        loadWideDatasetIfNeeded();
        entryDateSearchUrl = page().getLastSearchRequestUrl();
    }

    @Then("Payment search should filter using Entry Date basis")
    public void verify_entry_date_basis() {
        Assert.assertTrue(page().isEntryDateSelected(), "Entry Date radio should remain selected.");
        Assert.assertTrue(entryDateSearchUrl.contains("displayType=1"),
                "Expected displayType=1 (Entry Date) in search request, got: " + entryDateSearchUrl);
    }

    @When("User selects DOS basis and searches payment records")
    public void search_by_dos() {
        page().selectDosBasis();
        loadWideDatasetIfNeeded();
        dosSearchUrl = page().getLastSearchRequestUrl();
    }

    @Then("Payment search should filter using DOS basis")
    public void verify_dos_basis() {
        Assert.assertTrue(page().isDosSelected(), "DOS radio should remain selected.");
        Assert.assertTrue(dosSearchUrl.contains("displayType=2"),
                "Expected displayType=2 (DOS) in search request, got: " + dosSearchUrl);
    }

    @When("User searches by Entry Date and switches to DOS with the same date range")
    public void switch_entry_date_to_dos() {
        page().selectEntryDateBasis();
        page().clickSearchAndWait();
        entryDateSearchUrl = page().getLastSearchRequestUrl();

        page().selectDosBasis();
        page().clickSearchAndWait();
        dosSearchUrl = page().getLastSearchRequestUrl();
    }

    @Then("Payment search should recalculate results using the newly selected date basis")
    public void verify_date_basis_recalculated() {
        Assert.assertTrue(entryDateSearchUrl.contains("displayType=1"),
                "First search did not use Entry Date (displayType=1): " + entryDateSearchUrl);
        Assert.assertTrue(dosSearchUrl.contains("displayType=2"),
                "Second search did not recalculate with DOS (displayType=2): " + dosSearchUrl);
    }

    // ==================== Reset (SPR-026, SPR-027) ====================

    @When("User modifies Search Payment Records filters and clicks Reset")
    public void modify_filters_and_reset() {
        page().enterPatientName("SynthFilter " + FAKER.number().digits(4));
        page().selectDosBasis();
        page().setStartDate(LocalDate.now().minusYears(3));
        page().clickReset();
    }

    @Then("All Search Payment Records filters should return to their default values")
    public void verify_filters_reset_to_defaults() {
        Assert.assertTrue(page().getPatientNameValue().isEmpty(), "Patient Name was not cleared on Reset.");
        Assert.assertTrue(page().getPatientIdValue().isEmpty(), "Patient ID was not cleared on Reset.");
        Assert.assertEquals(page().getSelectedProviderText().toUpperCase(Locale.ROOT), "ALL",
                "Provider did not reset to ALL.");
        Assert.assertTrue(page().isEntryDateSelected(), "Select By did not reset to Entry Date.");
        Assert.assertFalse(page().isResultsCardVisible(), "Results section should hide after Reset.");
    }

    @When("User clicks Reset on default Search Payment Records page")
    public void click_reset_default() {
        page().clickReset();
    }

    // ==================== Results Grid & Selection (SPR-028 to SPR-035) ====================

    @Then("Payment results grid should display all 10 expected unapplied payment columns")
    public void verify_all_10_grid_columns() {
        List<String> headers = page().getTableHeaderTexts();
        List<String> expected = Arrays.asList("Patient ID", "Patient Name", "Physician Name", "Copay ID",
                "Paid Amt", "Check No", "Service Date", "Entry Date", "Paytype", "Remarks");
        for (String col : expected) {
            boolean present = headers.stream().anyMatch(h -> h.toLowerCase(Locale.ROOT).contains(col.toLowerCase(Locale.ROOT)));
            Assert.assertTrue(present, "Missing expected grid column '" + col + "'. Found headers: " + headers);
        }
    }

    @Then("Displayed payment records should contain only eligible unapplied payments")
    public void verify_only_eligible_unapplied_payments() {
        List<List<String>> rows = page().getRows();
        Assert.assertFalse(rows.isEmpty(), "Expected unapplied payment rows.");
        for (List<String> r : rows) {
            Assert.assertFalse(r.get(4).isBlank(), "Displayed row is missing Copay ID.");
            if (!lastAppliedCopayIdForRefreshCheck.isBlank()) {
                Assert.assertNotEquals(r.get(4), lastAppliedCopayIdForRefreshCheck,
                        "Already-applied Copay ID " + lastAppliedCopayIdForRefreshCheck + " still listed!");
            }
        }
    }

    @Then("Each displayed payment row should match its source payment record details")
    public void verify_rows_match_source_payload() {
        List<List<String>> rows = page().getRows();
        String rawJson = page().getLastSearchRawJson();
        Assert.assertFalse(rows.isEmpty(), "No payment rows displayed.");
        Assert.assertFalse(rawJson.isBlank(), "Raw API response payload not captured.");
        List<String> first = rows.get(0);
        String pid = first.get(1).trim();
        String ppid = first.get(4).trim();
        String amt = first.get(5).trim();
        String paytype = first.get(9).trim();
        Assert.assertTrue(rawJson.contains(pid), "Row Patient ID " + pid + " not found in source payload.");
        Assert.assertTrue(rawJson.contains(ppid), "Row Copay ID " + ppid + " not found in source payload.");
        Assert.assertTrue(amt.matches("\\d+\\.\\d{2}"), "Paid Amt not formatted to 2 decimals: " + amt);
        Assert.assertTrue(paytype.equals("Copay") || paytype.equals("Other Payment")
                || paytype.equals("Copay & OtherPayment"), "Unexpected Paytype label: " + paytype);
    }

    @When("User searches payment records and selects {int} row")
    public void search_and_select_one_row(int count) {
        search_and_select_multiple_rows(count);
    }

    @When("User searches payment records and selects {int} rows")
    public void search_and_select_multiple_rows(int count) {
        loadWideDatasetIfNeeded();
        Assert.assertTrue(page().getRowCount() >= count,
                "Expected at least " + count + " unapplied payment records, found: " + page().getRowCount());
        for (int i = 0; i < count; i++) {
            page().setRowCheckbox(i, true);
        }
    }

    @Then("Exactly {int} payment record row should be selected")
    public void verify_one_row_selected(int expected) {
        verify_multiple_rows_selected(expected);
    }

    @Then("Exactly {int} payment record rows should be selected")
    public void verify_multiple_rows_selected(int expected) {
        Assert.assertEquals(page().getSelectedRowCount(), expected, "Selected payment row count mismatch.");
    }

    @When("User searches payment records and clicks the header select-all checkbox")
    public void search_and_click_header_select_all() {
        loadWideDatasetIfNeeded();
        Assert.assertTrue(page().getRowCount() >= 2, "Expected multiple records for select-all test.");
        page().clickHeaderSelectAllCheckbox();
    }

    @Then("All visible payment record rows on the page should be selected")
    public void verify_all_visible_rows_selected() {
        Assert.assertEquals(page().getSelectedRowCount(), page().getRowCount(),
                "Not all visible payment rows were selected by header checkbox.");
        Assert.assertTrue(page().isHeaderCheckboxChecked(), "Header checkbox did not reflect checked state.");
    }

    @When("User selects all visible payment records and unchecks the first row")
    public void select_all_then_uncheck_first() {
        loadWideDatasetIfNeeded();
        Assert.assertTrue(page().getRowCount() >= 2, "Expected at least 2 rows for partial-selection check.");
        page().clickHeaderSelectAllCheckbox();
        page().setRowCheckbox(0, false);
    }

    @Then("First payment row should be deselected while remaining rows stay selected with partial header state")
    public void verify_partial_selection_state() {
        Assert.assertFalse(page().isRowCheckboxSelected(0), "Row 0 should be unchecked.");
        Assert.assertEquals(page().getSelectedRowCount(), page().getRowCount() - 1,
                "Remaining rows should stay selected.");
        Assert.assertTrue(page().isHeaderCheckboxIndeterminate() || !page().isHeaderCheckboxChecked(),
                "Header checkbox should reflect partial selection.");
    }

    @When("User searches payment records and clicks Apply Selected with zero rows selected")
    public void apply_selected_with_zero_rows() {
        loadWideDatasetIfNeeded();
        Assert.assertEquals(page().getSelectedRowCount(), 0, "Expected 0 rows selected.");
        page().clickApplySelected();
        lastFeedback = page().waitForFeedbackOutcome();
    }

    @Then("System should block payment apply and display a selection required warning")
    public void verify_selection_required_warning() {
        Assert.assertFalse(page().didApplySucceed(lastFeedback),
                "Payment apply unexpectedly succeeded with 0 rows selected!");
        Assert.assertTrue(lastFeedback.toLowerCase(Locale.ROOT).contains("select at least one")
                        || lastFeedback.toLowerCase(Locale.ROOT).contains("select"),
                "Expected selection-required warning toast, got: " + lastFeedback);
    }

    // ==================== Pagination & Navigation (SPR-043 to SPR-048) ====================

    @When("User simulates a server failure during Apply Selected on a valid payment record")
    public void simulate_server_failure_on_apply() {
        loadWideDatasetIfNeeded();
        Assert.assertTrue(page().getRowCount() > 0, "Expected unapplied records for server-failure simulation.");
        appliedCopay1 = page().getRows().get(0).get(4);
        page().setRowCheckbox(0, true);
        page().simulateServerFailureOnApply();
        page().clickApplySelected();
        lastFeedback = page().waitForFeedbackOutcome();
    }

    @Then("System should show an error without false success and keep the payment unapplied")
    public void verify_server_failure_handled() {
        Assert.assertFalse(page().didApplySucceed(lastFeedback),
                "Application displayed false success toast during simulated 500 error! Feedback: " + lastFeedback);
        Assert.assertFalse(lastFeedback.isBlank(),
                "Expected error notification on simulated server failure.");
        Assert.assertTrue(page().getRowCount() > 0,
                "Payment records disappeared despite failed apply request.");
    }

    @When("User searches multi-page payment records and navigates to the next page")
    public void search_multipage_and_next() {
        loadWideDatasetIfNeeded();
        Assert.assertTrue(page().isNextPageEnabled(),
                "Expected >10 unapplied payment records for multi-page pagination test.");
        page1FirstCopay = page().getRows().get(0).get(4);
        page().clickNextPage();
    }

    @Then("Pagination should display page 2 with next page payment records")
    public void verify_page_2_loaded() {
        Assert.assertEquals(page().getActivePaginationPage(), "2", "Active page did not advance to 2.");
        List<List<String>> p2 = page().getRows();
        Assert.assertFalse(p2.isEmpty(), "Page 2 displayed 0 rows.");
        Assert.assertNotEquals(p2.get(0).get(4), page1FirstCopay,
                "Page 2 showed the exact same first Copay ID as Page 1 (" + page1FirstCopay + ").");
    }

    @When("User searches multi-page payment records navigates to page 2 and returns to page 1")
    public void search_page2_and_back_to_page1() {
        search_multipage_and_next();
        Assert.assertTrue(page().isPrevPageEnabled(), "Previous pagination button should be enabled on page 2.");
        page().clickPrevPage();
    }

    @Then("Pagination should return to page 1 and display page 1 payment records")
    public void verify_returned_to_page1() {
        Assert.assertEquals(page().getActivePaginationPage(), "1", "Active page did not return to 1.");
        Assert.assertEquals(page().getRows().get(0).get(4), page1FirstCopay,
                "Page 1 did not restore original first Copay ID (" + page1FirstCopay + ").");
    }

    @When("User selects row 1 on page 1 and navigates to page 2")
    public void select_row1_page1_and_goto_page2() {
        loadWideDatasetIfNeeded();
        Assert.assertTrue(page().isNextPageEnabled(), "Expected multi-page results for selection check.");
        page().setRowCheckbox(0, true);
        page().clickNextPage();
    }

    @Then("Page 2 should not have unintended rows automatically checked")
    public void verify_no_unintended_page2_selection() {
        Assert.assertEquals(page().getActivePaginationPage(), "2");
        Assert.assertEquals(page().getSelectedRowCount(), 0,
                "Unintended row(s) on page 2 were automatically selected after selecting row 1 on page 1.");
    }

    @When("User navigates to the last page of payment search results")
    public void navigate_to_last_page() {
        loadWideDatasetIfNeeded();
        page().navigateToLastPage();
    }

    @Then("Next pagination control should be disabled on the last page")
    public void verify_next_disabled_on_last_page() {
        Assert.assertFalse(page().isNextPageEnabled(),
                "Next pagination button should be disabled on the last page.");
        Assert.assertTrue(page().getRowCount() > 0, "Last page unexpectedly rendered 0 rows.");
    }

    @When("User clicks Go Back on Search Payment Records page")
    public void click_go_back() {
        page().clickGoBack();
    }

    @Then("Application should return cleanly to the previous page without error")
    public void verify_returned_from_spr() {
        Assert.assertFalse(getApplnUrl().contains("/payment/record/search-detail"),
                "Go Back button did not navigate away from Search Payment Records. URL: " + getApplnUrl());
    }

    // ==================== Apply Payment Workflows (SPR-036 to SPR-042) ====================

    @When("User applies 1 selected unapplied payment record")
    public void apply_one_selected_payment() {
        loadWideDatasetIfNeeded();
        List<List<String>> rows = page().getRows();
        Assert.assertFalse(rows.isEmpty(), "No unapplied payment records available to apply.");
        appliedCopay1 = rows.get(0).get(4);
        page().setRowCheckbox(0, true);
        page().clickApplySelected();
        lastFeedback = page().waitForFeedbackOutcome();
        if (page().didApplySucceed(lastFeedback)) {
            lastAppliedCopayIdForRefreshCheck = appliedCopay1;
        }
    }

    @Then("Selected payment should be applied with confirmation and removed from unapplied list")
    public void verify_single_payment_applied_and_removed() {
        Assert.assertTrue(page().didApplySucceed(lastFeedback),
                "Expected success confirmation applying Copay ID " + appliedCopay1 + ", got: " + lastFeedback);
        Assert.assertFalse(page().isCopayIdVisibleAcrossPages(appliedCopay1),
                "Applied Copay ID " + appliedCopay1 + " still appears in Unapplied Payment Records!");
    }

    @When("User applies 2 selected unapplied payment records")
    public void apply_two_selected_payments() {
        loadWideDatasetIfNeeded();
        List<List<String>> rows = page().getRows();
        Assert.assertTrue(rows.size() >= 3,
                "Expected at least 3 unapplied payment records to verify 2 applied + 1 unselected, found: " + rows.size());
        appliedCopay1 = rows.get(0).get(4);
        appliedCopay2 = rows.get(1).get(4);
        unselectedCopay = rows.get(2).get(4);
        page().setRowCheckbox(0, true);
        page().setRowCheckbox(1, true);
        page().clickApplySelected();
        lastFeedback = page().waitForFeedbackOutcome();
    }

    @Then("Both selected payments should be applied and removed while unselected records remain")
    public void verify_two_applied_and_unselected_remain() {
        Assert.assertTrue(page().didApplySucceed(lastFeedback),
                "Expected success applying Copay IDs " + appliedCopay1 + ", " + appliedCopay2 + ", got: " + lastFeedback);
        Assert.assertFalse(page().isCopayIdVisibleAcrossPages(appliedCopay1),
                "Applied Copay ID " + appliedCopay1 + " still listed!");
        Assert.assertFalse(page().isCopayIdVisibleAcrossPages(appliedCopay2),
                "Applied Copay ID " + appliedCopay2 + " still listed!");
        page().clickSearchAndWait();
        Assert.assertTrue(page().isCopayIdVisibleAcrossPages(unselectedCopay),
                "Unselected Copay ID " + unselectedCopay + " unexpectedly disappeared!");
    }

    @When("User refreshes and searches again for the previously applied Copay ID")
    public void refresh_and_search_applied_copay() {
        if (lastAppliedCopayIdForRefreshCheck.isBlank()) {
            apply_one_selected_payment();
        }
        appliedCopay1 = lastAppliedCopayIdForRefreshCheck;
        page().navigateToSearchPaymentRecords();
        page().setStartDate(LocalDate.now().minusYears(5));
        page().clickSearchAndWait();
    }

    @Then("Previously applied Copay ID should not appear in Unapplied Payment Records")
    public void verify_applied_copay_absent_after_refresh() {
        Assert.assertFalse(page().isCopayIdVisibleAcrossPages(appliedCopay1),
                "Previously applied Copay ID " + appliedCopay1 + " reappeared in Unapplied Payment Records after refresh!");
    }

    @When("User rapidly double-clicks Apply Selected on a selected unapplied payment record")
    public void double_click_apply_selected() {
        loadWideDatasetIfNeeded();
        Assert.assertTrue(page().getRowCount() > 0, "No unapplied records available for double-click test.");
        appliedCopay1 = page().getRows().get(0).get(4);
        page().setRowCheckbox(0, true);
        applyRequestCount = page().doubleClickApplySelectedAndCountRequests();
        lastFeedback = page().waitForFeedbackOutcome();
    }

    @Then("Only a single payment apply request should be sent")
    public void verify_single_apply_request() {
        Assert.assertTrue(applyRequestCount <= 1,
                "DEF-SPR-04: Rapid double-click on Apply Selected fired " + applyRequestCount
                        + " duplicate POST /payment-record/apply requests for Copay ID " + appliedCopay1 + ".");
    }

    @When("User selects a payment already applied by concurrent Session B and clicks Apply Selected")
    public void concurrent_session_b_apply_then_session_a() {
        loadWideDatasetIfNeeded();
        Assert.assertTrue(page().getRowCount() > 0, "No unapplied records available for concurrent session test.");
        appliedCopay1 = page().getRows().get(0).get(4);
        page().setRowCheckbox(0, true);
        sessionBStatus = page().applyCopayInSimulatedSessionB(appliedCopay1);
        page().clickApplySelected();
        lastFeedback = page().waitForFeedbackOutcome();
    }

    @Then("System should detect unavailable payment and prevent duplicate false success")
    public void verify_concurrent_apply_detected() {
        Assert.assertTrue(sessionBStatus == 200 || sessionBStatus == 201,
                "Simulated Session B apply failed to run cleanly (HTTP " + sessionBStatus + ").");
        Assert.assertFalse(page().didApplySucceed(lastFeedback),
                "DEF-SPR-03: Session A displayed false success ('" + lastFeedback
                        + "') when applying Copay ID " + appliedCopay1
                        + " that was already applied by Session B instead of rejecting duplicate application.");
    }

    @When("User selects 1 of multiple unapplied payment records and clicks Apply Selected")
    public void select_one_of_multiple_and_apply() {
        loadWideDatasetIfNeeded();
        List<List<String>> rows = page().getRows();
        Assert.assertTrue(rows.size() >= 2,
                "Expected at least 2 unapplied records to verify selected vs unselected, found: " + rows.size());
        appliedCopay1 = rows.get(0).get(4);
        unselectedCopay = rows.get(1).get(4);
        page().setRowCheckbox(0, true);
        page().clickApplySelected();
        lastFeedback = page().waitForFeedbackOutcome();
    }

    @Then("Selected payment should be removed while unselected payment remains available")
    public void verify_selected_removed_unselected_remains() {
        Assert.assertTrue(page().didApplySucceed(lastFeedback),
                "Expected success applying Copay ID " + appliedCopay1 + ", got: " + lastFeedback);
        Assert.assertFalse(page().isCopayIdVisibleAcrossPages(appliedCopay1),
                "Selected Copay ID " + appliedCopay1 + " was not removed after apply.");
        page().clickSearchAndWait();
        Assert.assertTrue(page().isCopayIdVisibleAcrossPages(unselectedCopay),
                "Unselected Copay ID " + unselectedCopay + " did not remain available!");
    }

    @Then("Exact payment apply success notification should be displayed")
    public void verify_exact_success_notification() {
        Assert.assertTrue(lastFeedback.contains("Payments successfully applied!"),
                "Expected exact notification 'Payments successfully applied!', got: " + lastFeedback);
    }
}
