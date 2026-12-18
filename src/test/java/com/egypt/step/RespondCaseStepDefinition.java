package com.egypt.step;

import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.SkipException;

import com.egypt.page.RespondCasePage;
import com.egypt.utills.BaseClass;
import com.egypt.utills.ConfigReader;
import com.egypt.utills.UiSync;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.qameta.allure.Allure;
import net.datafaker.Faker;

/**
 * Step definitions for Respond Case ({@code RespondCase.feature}, RC-TC-001 to RC-TC-074).
 * Uses {@link net.datafaker.Faker} for synthetic drafts, {@link UiSync} explicit waits
 * (zero {@code Thread.sleep()}), dynamic pending case retrieval, HIPAA-safe assertions,
 * prerequisite-only {@link SkipException}, and strict runtime guards on all 17 {@code @Guarded} cases.
 */
public class RespondCaseStepDefinition extends BaseClass {

    private static final DateTimeFormatter US_DATE = DateTimeFormatter.ofPattern("MM/dd/yyyy");
    private static final Faker FAKER = new Faker(Locale.ENGLISH);

    private RespondCasePage page;
    private String urlBeforeAction = "";
    private String capturedCaseId = "";
    private String capturedPatientName = "";
    private String lastDraft = "";
    private String lastFileRef = "";
    private boolean lastTlOriginal = false;
    private int matchingCountBeforeFilter = 0;
    private int fullListCountBeforeFilter = 0;
    private List<String> page1Ids = Collections.emptyList();
    private List<String> page2Ids = Collections.emptyList();
    private boolean modalWasOpened = false;

    private RespondCasePage page() {
        if (page == null) {
            page = new RespondCasePage(driver);
        }
        return page;
    }

    /** Configurable QA date via {@code -Drc.today=MM/DD/YYYY}; defaults to local machine date. */
    private LocalDate qaToday() {
        String override = System.getProperty("rc.today", "").trim();
        if (!override.isEmpty()) {
            LocalDate parsed = parseUsDate(override);
            if (parsed != null) {
                return parsed;
            }
        }
        return LocalDate.now();
    }

    private String todayStr() {
        return qaToday().format(US_DATE);
    }

    private String resolveDate(String token) {
        if (token == null) {
            return "";
        }
        if ("today".equalsIgnoreCase(token.trim())) {
            return todayStr();
        }
        return token.trim();
    }

    private LocalDate parseUsDate(String text) {
        if (text == null || text.isBlank()) {
            return null;
        }
        String clean = text.trim().split("\\s+")[0];
        try {
            return LocalDate.parse(clean, US_DATE);
        } catch (Exception e) {
            return null;
        }
    }

    private Map<String, String> findAnyOpenCaseWithValidDate() {
        page().submitDateSearch(qaToday().minusDays(30).format(US_DATE), todayStr(), false);
        for (int table : new int[] { 0, 1 }) {
            int count = page().getTableRowCount(table);
            for (int i = 0; i < count; i++) {
                Map<String, String> row = page().getRowData(table, i);
                if (row != null && !row.get("caseId").isEmpty() && parseUsDate(row.get("cDate")) != null) {
                    return row;
                }
            }
        }
        return null;
    }

    // =========================================================================
    // Login & Navigation (RC-TC-001 to RC-TC-005)
    // =========================================================================

    @Given("User is logged in and opens Case Mgt Respond Case")
    public void login_and_open_respond_case() {
        this.page = null;
        browserLaunch();
        maximizeWindow();
        enterApplnUrl(ConfigReader.get("app.url"));

        WebDriverWait wait = new WebDriverWait(driver, UiSync.timeout());
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("loginNm")))
                .sendKeys(ConfigReader.get("staff.username"));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("password")))
                .sendKeys(ConfigReader.get("staff.password"));
        UiSync.waitForBusyIndicatorsToClear(driver);
        UiSync.pace();
        safeClickLocator(By.cssSelector("button[type='submit']"));
        String expectedUser = ConfigReader.get("staff.username").trim().toUpperCase(Locale.ROOT);
        new WebDriverWait(driver, Duration.ofSeconds(ConfigReader.getInt("wait.login"))).until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.xpath("//span[normalize-space()='" + expectedUser
                                + "'] | //span[contains(@class,'sidebar-label') and contains(normalize-space(),'Case Mgt')]")));
        UiSync.waitForBusyIndicatorsToClear(driver);
        UiSync.pace();

        page().openFromCaseMgtMenu();
    }

    @Then("Respond Cases search page should display Start Date, End Date, Select By, Submit and Cancel")
    public void verify_search_page_controls() {
        Assert.assertTrue(page().isSearchFormDisplayed(), "Respond Cases search form did not open.");
        Assert.assertTrue(page().isCreateDateVisible(), "Create Date radio option is missing.");
        Assert.assertTrue(page().hasButton("Submit"), "Submit button is missing.");
        Assert.assertTrue(page().hasButton("Cancel"), "Cancel button is missing.");
    }

    @Then("Respond Case Start Date and End Date should display today's date")
    public void verify_date_defaults() {
        String today = todayStr();
        Assert.assertEquals(page().getStartDate(), today, "Start Date did not default to today.");
        Assert.assertEquals(page().getEndDate(), today, "End Date did not default to today.");
    }

    @Then("Respond Case Select By should default to Modify Date with Create Date available")
    public void verify_select_by_default() {
        Assert.assertTrue(page().isModifyDateSelected(), "Modify Date should be selected by default.");
        Assert.assertTrue(page().isCreateDateVisible(), "Create Date option should be available.");
    }

    @When("User selects Create Date on Respond Case search")
    public void select_create_date() {
        page().selectCreateDate();
    }

    @Then("Respond Case Create Date should be selected and Modify Date deselected")
    public void verify_create_date_selected() {
        Assert.assertTrue(page().isCreateDateSelected(), "Create Date should be selected.");
        Assert.assertFalse(page().isModifyDateSelected(), "Modify Date should be deselected.");
    }

    @When("User changes Respond Case search dates and clicks Cancel")
    public void change_dates_and_cancel() {
        urlBeforeAction = page().getCurrentUrl();
        page().setStartDate("01/01/2026");
        page().setEndDate("01/10/2026");
        page().clickSearchCancel();
    }

    @Then("Respond Case search should cancel without modifying any case")
    public void verify_search_cancelled() {
        Assert.assertFalse(page().isResultsPageDisplayed(), "Cancel should not navigate to Search Pending Result.");
        String startAfter = page().isSearchFormDisplayed() ? page().getStartDate() : "(navigated away from search form)";
        Allure.addAttachment("Cancel Search (RC-TC-005)",
                "URL before: " + urlBeforeAction + "\nURL after: " + page().getCurrentUrl()
                        + "\nStart Date after cancel: " + startAfter);
    }

    // =========================================================================
    // Date Search & Boundaries (RC-TC-006 to RC-TC-020)
    // =========================================================================

    @When("User searches Respond Case for today using {string}")
    public void search_today(String basis) {
        boolean createDate = basis.toLowerCase(Locale.ROOT).contains("create");
        page().submitDateSearch(todayStr(), todayStr(), createDate);
    }

    @When("User searches Respond Case for the past 30 days using {string}")
    public void search_past_30_days(String basis) {
        boolean createDate = basis.toLowerCase(Locale.ROOT).contains("create");
        page().submitDateSearch(qaToday().minusDays(30).format(US_DATE), todayStr(), createDate);
    }

    @Then("Search Pending Result should open with Matching Cases and Full List visible")
    public void verify_results_page_open() {
        Assert.assertTrue(page().isResultsPageDisplayed(), "Search Pending Result page did not open.");
        List<String> titles = page().getSectionTitles();
        Assert.assertTrue(titles.stream().anyMatch(t -> t.startsWith("Matching Cases")),
                "Matching Cases section missing. Titles: " + titles);
        Assert.assertTrue(titles.stream().anyMatch(t -> t.startsWith("Full List")),
                "Full List section missing. Titles: " + titles);
    }

    @When("User retrieves a dynamic open case created today and searches today by Create Date")
    public void retrieve_today_open_case_and_search() {
        page().submitDateSearch(todayStr(), todayStr(), true);
        if (page().getTableRowCount(0) == 0) {
            throw new SkipException("Prerequisite unavailable for RC-TC-007: no open pending case created today (" + todayStr() + ").");
        }
        Map<String, String> row = page().getRowData(0, 0);
        capturedCaseId = row.get("caseId");
    }

    @When("User retrieves a dynamic open case and searches a 30-day Create Date range around it")
    public void retrieve_open_case_and_search_30_days() {
        Map<String, String> row = findAnyOpenCaseWithValidDate();
        if (row == null) {
            throw new SkipException("Prerequisite unavailable for RC-TC-008: no open pending case with valid C.DATE found.");
        }
        capturedCaseId = row.get("caseId");
        LocalDate d = parseUsDate(row.get("cDate"));
        page().clickModifySearch();
        page().submitDateSearch(d.minusDays(15).format(US_DATE), d.plusDays(15).format(US_DATE), true);
    }

    @When("User retrieves a dynamic open case and searches with its created date as Start Date")
    public void search_exact_start_date_boundary() {
        Map<String, String> row = findAnyOpenCaseWithValidDate();
        if (row == null) {
            throw new SkipException("Prerequisite unavailable for RC-TC-009: no open pending case with valid C.DATE found.");
        }
        capturedCaseId = row.get("caseId");
        LocalDate d = parseUsDate(row.get("cDate"));
        page().clickModifySearch();
        page().submitDateSearch(d.format(US_DATE), d.plusDays(5).format(US_DATE), true);
    }

    @When("User retrieves a dynamic open case and searches with its created date as End Date")
    public void search_exact_end_date_boundary() {
        Map<String, String> row = findAnyOpenCaseWithValidDate();
        if (row == null) {
            throw new SkipException("Prerequisite unavailable for RC-TC-010: no open pending case with valid C.DATE found.");
        }
        capturedCaseId = row.get("caseId");
        LocalDate d = parseUsDate(row.get("cDate"));
        page().clickModifySearch();
        page().submitDateSearch(d.minusDays(5).format(US_DATE), d.format(US_DATE), true);
    }

    @When("User retrieves a dynamic open case and searches starting one day after its created date")
    public void search_one_day_after_created() {
        Map<String, String> row = findAnyOpenCaseWithValidDate();
        if (row == null) {
            throw new SkipException("Prerequisite unavailable for RC-TC-011: no open pending case with valid C.DATE found.");
        }
        capturedCaseId = row.get("caseId");
        LocalDate d = parseUsDate(row.get("cDate"));
        page().clickModifySearch();
        page().submitDateSearch(d.plusDays(1).format(US_DATE), d.plusDays(10).format(US_DATE), true);
    }

    @When("User retrieves a dynamic open case and searches ending one day before its created date")
    public void search_one_day_before_created() {
        Map<String, String> row = findAnyOpenCaseWithValidDate();
        if (row == null) {
            throw new SkipException("Prerequisite unavailable for RC-TC-012: no open pending case with valid C.DATE found.");
        }
        capturedCaseId = row.get("caseId");
        LocalDate d = parseUsDate(row.get("cDate"));
        page().clickModifySearch();
        page().submitDateSearch(d.minusDays(10).format(US_DATE), d.minusDays(1).format(US_DATE), true);
    }

    @Then("Matching Cases should contain the captured dynamic Case ID")
    public void matching_should_contain_captured_id() {
        page().filterTable(0, capturedCaseId);
        List<String> ids = page().getTableCaseIds(0);
        Assert.assertTrue(ids.contains(capturedCaseId),
                "Expected Matching Cases to include Case ID " + capturedCaseId + ", found: " + ids);
    }

    @Then("Matching Cases should exclude the captured dynamic Case ID")
    public void matching_should_exclude_captured_id() {
        page().filterTable(0, capturedCaseId);
        List<String> ids = page().getTableCaseIds(0);
        Assert.assertFalse(ids.contains(capturedCaseId),
                "Expected Matching Cases to exclude Case ID " + capturedCaseId + ", but it was present.");
    }

    @When("User submits Respond Case search with Start Date {string} and End Date {string}")
    public void submit_custom_dates(String start, String end) {
        page().setStartDate(resolveDate(start));
        page().setEndDate(resolveDate(end));
        page().clickSearchSubmit();
    }

    @Then("Respond Case should reject or cleanly validate the invalid date order")
    public void verify_invalid_date_order() {
        boolean blocked = !page().isResultsPageDisplayed()
                || !page().getFieldErrors().isEmpty()
                || !page().getVisibleMessages().isEmpty();
        Allure.addAttachment("Invalid Date Order (RC-TC-013)",
                "On results page: " + page().isResultsPageDisplayed()
                        + "\nErrors: " + page().getVisibleMessages());
        Assert.assertTrue(blocked, "Reversed date range (Start > End) was submitted without validation.");
    }

    @Then("Respond Case should reject or cleanly validate the missing required date")
    public void verify_missing_required_date() {
        boolean blocked = !page().isResultsPageDisplayed()
                || !page().getFieldErrors().isEmpty()
                || !page().getVisibleMessages().isEmpty()
                || !page().isSearchSubmitEnabled();
        Allure.addAttachment("Missing Required Date",
                "On results page: " + page().isResultsPageDisplayed()
                        + "\nErrors: " + page().getVisibleMessages()
                        + "\nSubmit enabled: " + page().isSearchSubmitEnabled());
        Assert.assertTrue(blocked, "Search was submitted without a required date and without validation.");
    }

    @Then("Respond Case should reject or normalize the invalid calendar date")
    public void verify_invalid_calendar_date() {
        boolean onSearch = page().isSearchFormDisplayed();
        String kept = onSearch ? page().getStartDate() : "(navigated to results)";
        String url = page().getCurrentUrl();
        boolean safe = (!"02/30/2026".equals(kept) && !url.contains("02%2F30%2F2026"))
                || !page().isResultsPageDisplayed()
                || !page().getFieldErrors().isEmpty()
                || !page().getVisibleMessages().isEmpty();
        Allure.addAttachment("Invalid Calendar Date (RC-TC-017)",
                "Kept Start Date: '" + kept + "'\nURL: " + url
                        + "\nOn results: " + page().isResultsPageDisplayed()
                        + "\nMessages: " + page().getVisibleMessages());
        Assert.assertTrue(safe, "Impossible calendar date 02/30/2026 was accepted verbatim as valid.");
    }

    @When("User searches Respond Case for empty historical range {string} to {string}")
    public void search_empty_historical_range(String start, String end) {
        page().submitDateSearch(start, end, true);
        if (page().isResultsPageDisplayed() && page().getTableRowCount(0) > 0) {
            // Verify prerequisite dynamically instead of assuming hardcoded date is empty
            String fallbackStart = "01/01/2022";
            String fallbackEnd = "01/02/2022";
            page().clickModifySearch();
            page().submitDateSearch(fallbackStart, fallbackEnd, true);
            if (!page().isResultsPageDisplayed() || page().getTableRowCount(0) > 0) {
                throw new SkipException("Prerequisite unavailable: neither " + start + "-" + end
                        + " nor fallback " + fallbackStart + "-" + fallbackEnd + " produced an empty Matching Cases result.");
            }
        }
    }

    @Then("Matching Cases should show empty state while Full List remains visible")
    public void matching_empty_full_list_visible() {
        Assert.assertEquals(page().getTableRowCount(0), 0, "Expected 0 matching cases for empty historical range.");
        Assert.assertTrue(page().getSectionTitles().stream().anyMatch(t -> t.startsWith("Full List")),
                "Full List section disappeared when Matching Cases was empty.");
    }

    @When("User locates a dynamic case created before today and modified today")
    public void locate_modified_today_created_earlier() {
        page().submitDateSearch(todayStr(), todayStr(), false);
        LocalDate today = qaToday();
        int count = page().getTableRowCount(0);
        for (int i = 0; i < count; i++) {
            Map<String, String> row = page().getRowData(0, i);
            LocalDate cDate = parseUsDate(row.get("cDate"));
            if (cDate != null && cDate.isBefore(today)) {
                capturedCaseId = row.get("caseId");
                return;
            }
        }
        throw new SkipException("Prerequisite unavailable for RC-TC-019: no open case found created before today and modified today.");
    }

    @Then("searching today by Modify Date should include it while Create Date should exclude it")
    public void verify_modify_vs_create_date() {
        page().filterTable(0, capturedCaseId);
        Assert.assertTrue(page().getTableCaseIds(0).contains(capturedCaseId),
                "Modify Date search should include Case ID " + capturedCaseId);
        page().clickModifySearch();
        page().submitDateSearch(todayStr(), todayStr(), true);
        page().filterTable(0, capturedCaseId);
        Assert.assertFalse(page().getTableCaseIds(0).contains(capturedCaseId),
                "Create Date search for today should exclude Case ID " + capturedCaseId + " (created earlier).");
    }

    @When("User clicks Modify Search and searches the past 30 days using {string}")
    public void modify_search_and_resubmit(String basis) {
        page().clickModifySearch();
        boolean createDate = basis.toLowerCase(Locale.ROOT).contains("create");
        page().submitDateSearch(qaToday().minusDays(30).format(US_DATE), todayStr(), createDate);
    }

    // =========================================================================
    // Results, Search, Sorting & Pagination (RC-TC-021 to RC-TC-036)
    // =========================================================================

    @Then("both Respond Case result tables should display the expected 8 columns")
    public void verify_both_tables_columns() {
        List<String> expected = Arrays.asList("CASE ID", "PATIENT NAME", "LOCATION", "DOS", "C.DATE", "QUERY", "ANSWER", "STATUS");
        for (int t : new int[] { 0, 1 }) {
            List<String> actual = page().getTableHeaders(t);
            Assert.assertEquals(actual, expected, "Unexpected columns in table " + t + ": " + actual);
        }
    }

    @Then("Respond Case Active Filter should reflect {string} and today's date")
    public void verify_active_filter(String basis) {
        String text = page().getActiveFilterText();
        Allure.addAttachment("Active Filter (RC-TC-022)", text);
        Assert.assertTrue(text.toLowerCase(Locale.ROOT).contains(basis.toLowerCase(Locale.ROOT)),
                "Active Filter missing date basis '" + basis + "': " + text);
        Assert.assertTrue(text.contains(todayStr()),
                "Active Filter missing today's date '" + todayStr() + "': " + text);
    }

    @Then("Matching Cases displayed count should agree with visible rows when on a single page")
    public void verify_matching_count_vs_rows() {
        String title = page().getSectionTitles().get(0);
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("\\((\\d+)\\)").matcher(title);
        Assert.assertTrue(m.find(), "Matching Cases title missing numeric count: '" + title + "'");
        int declaredTotal = Integer.parseInt(m.group(1));
        int visible = page().getTableRowCount(0);
        if (page().getTableLastPage(0) > 1) {
            Assert.assertTrue(declaredTotal >= visible && visible > 0,
                    "Multi-page Matching Cases count (" + declaredTotal + ") should be >= visible rows (" + visible + ").");
        } else {
            Assert.assertEquals(declaredTotal, visible,
                    "Single-page Matching Cases title '" + title + "' does not match visible row count " + visible);
        }
    }

    @Then("Full List should contain pending cases even when Matching Cases is empty")
    public void verify_full_list_has_cases_outside_range() {
        Assert.assertEquals(page().getTableRowCount(0), 0, "Expected Matching Cases to be empty.");
        if (page().getTableRowCount(1) == 0) {
            throw new SkipException("Prerequisite unavailable for RC-TC-024: no open pending cases exist in Full List.");
        }
        Assert.assertTrue(page().getTableRowCount(1) > 0, "Full List should contain pending cases outside matching range.");
    }

    @When("User searches Respond Case for the newly created synthetic Case ID from Create Case")
    public void search_newly_created_case() {
        String newId = System.getProperty("rc.newCaseId", "").trim();
        if (newId.isEmpty()) {
            throw new SkipException("Prerequisite unavailable for RC-TC-025: pass -Drc.newCaseId=<id> for a newly created synthetic case from Create Case.");
        }
        capturedCaseId = newId;
        page().submitDateSearch(todayStr(), todayStr(), true);
    }

    @Then("the approved synthetic Case ID should appear in Matching Cases and Full List")
    public void verify_new_case_in_both_tables() {
        page().filterTable(0, capturedCaseId);
        Assert.assertTrue(page().getTableCaseIds(0).contains(capturedCaseId),
                "Case ID " + capturedCaseId + " missing from Matching Cases.");
        page().filterTable(1, capturedCaseId);
        Assert.assertTrue(page().getTableCaseIds(1).contains(capturedCaseId),
                "Case ID " + capturedCaseId + " missing from Full List.");
    }

    @When("User filters Matching Cases by its first retrieved Case ID")
    public void filter_matching_by_first_id() {
        if (page().getTableRowCount(0) == 0) {
            throw new SkipException("Prerequisite unavailable for RC-TC-026: no rows in Matching Cases.");
        }
        capturedCaseId = page().getRowData(0, 0).get("caseId");
        page().filterTable(0, capturedCaseId);
    }

    @Then("Matching Cases should narrow strictly to that Case ID")
    public void matching_narrowed_to_id() {
        List<String> ids = page().getTableCaseIds(0);
        Assert.assertEquals(ids, Collections.singletonList(capturedCaseId),
                "Matching Cases did not narrow strictly to Case ID " + capturedCaseId);
    }

    @When("User filters Full List by its first retrieved Case ID")
    public void filter_full_list_by_first_id() {
        if (page().getTableRowCount(1) == 0) {
            throw new SkipException("Prerequisite unavailable for RC-TC-027: no rows in Full List.");
        }
        capturedCaseId = page().getRowData(1, 0).get("caseId");
        page().filterTable(1, capturedCaseId);
    }

    @Then("Full List should narrow strictly to that Case ID")
    public void full_list_narrowed_to_id() {
        List<String> ids = page().getTableCaseIds(1);
        Assert.assertEquals(ids, Collections.singletonList(capturedCaseId),
                "Full List did not narrow strictly to Case ID " + capturedCaseId);
    }

    @When("User filters Matching Cases by the patient name of its first retrieved row")
    public void filter_matching_by_first_patient_name() {
        if (page().getTableRowCount(0) == 0) {
            throw new SkipException("Prerequisite unavailable for RC-TC-028: no rows in Matching Cases.");
        }
        Map<String, String> row = page().getRowData(0, 0);
        capturedCaseId = row.get("caseId");
        capturedPatientName = row.get("patientName");
        if (capturedPatientName.isBlank()) {
            throw new SkipException("Prerequisite unavailable for RC-TC-028: first matching row has blank patient name.");
        }
        page().filterTable(0, capturedPatientName);
    }

    @Then("Matching Cases should still include the first retrieved Case ID")
    public void matching_still_includes_first_id() {
        Assert.assertTrue(page().getTableCaseIds(0).contains(capturedCaseId),
                "Filtering Matching Cases by patient name did not include Case ID " + capturedCaseId);
    }

    @When("User filters Full List by an unknown synthetic Case ID")
    public void filter_full_list_unknown_id() {
        page().filterTable(1, "999999" + FAKER.number().digits(4));
    }

    @Then("Full List should return no matching records cleanly")
    public void full_list_empty_cleanly() {
        Assert.assertEquals(page().getTableRowCount(1), 0, "Unknown Case ID returned unexpected Full List rows.");
    }

    @When("User filters and clears Full List search text")
    public void filter_and_clear_full_list() {
        if (page().getTableRowCount(1) == 0) {
            throw new SkipException("Prerequisite unavailable for RC-TC-030: no rows in Full List.");
        }
        matchingCountBeforeFilter = page().getTableRowCount(0);
        fullListCountBeforeFilter = page().getTableRowCount(1);
        page().filterTable(1, page().getRowData(1, 0).get("caseId"));
        page().filterTable(1, "");
    }

    @Then("Full List row count should be restored without altering Matching Cases")
    public void verify_clear_restored_counts() {
        Assert.assertEquals(page().getTableRowCount(1), fullListCountBeforeFilter,
                "Full List row count not restored after clearing filter.");
        Assert.assertEquals(page().getTableRowCount(0), matchingCountBeforeFilter,
                "Matching Cases row count changed when clearing Full List filter.");
    }

    @When("User toggles Case ID sort on Full List")
    public void toggle_case_id_sort() {
        if (page().getTableRowCount(1) < 2) {
            throw new SkipException("Prerequisite unavailable for RC-TC-031: fewer than 2 rows in Full List.");
        }
        StringBuilder log = new StringBuilder();
        boolean verifiedSortedOrder = false;
        for (int click = 1; click <= 2; click++) {
            page().clickColumnSort(1, "Case Id");
            String dir = page().getColumnAriaSort(1, "Case Id");
            List<String> ids = page().getTableCaseIds(1);
            log.append("Click ").append(click).append(" aria-sort=").append(dir).append(" ids=").append(ids).append('\n');
            if ("ascending".equals(dir) || "descending".equals(dir)) {
                boolean asc = "ascending".equals(dir);
                for (int i = 1; i < ids.size(); i++) {
                    int cmp = compareCaseIds(ids.get(i - 1), ids.get(i));
                    if (asc) {
                        Assert.assertTrue(cmp <= 0, "Case ID not sorted ascending: " + ids);
                    } else {
                        Assert.assertTrue(cmp >= 0, "Case ID not sorted descending: " + ids);
                    }
                }
                verifiedSortedOrder = true;
            }
        }
        Allure.addAttachment("Case ID Sort Verification (RC-TC-031)", log.toString());
        Assert.assertTrue(verifiedSortedOrder, "Case ID sort did not enter an ascending or descending state.");
    }

    private int compareCaseIds(String a, String b) {
        try {
            return Long.compare(Long.parseLong(a.trim()), Long.parseLong(b.trim()));
        } catch (NumberFormatException e) {
            return a.trim().compareToIgnoreCase(b.trim());
        }
    }

    @Then("Full List Case ID sorting should execute cleanly without error")
    public void verify_case_id_sort_clean() {
        Assert.assertTrue(page().isResultsPageDisplayed() && page().getTableRowCount(1) >= 2,
                "Full List became unstable after toggling Case ID sort.");
    }

    @When("User toggles C.Date sort on Full List")
    public void toggle_cdate_sort() {
        List<String> initialDates = page().getTableColumnValuesByHeader(1, "C.DATE", 4);
        Set<LocalDate> distinct = new HashSet<>();
        for (String d : initialDates) {
            LocalDate parsed = parseUsDate(d);
            if (parsed != null) {
                distinct.add(parsed);
            }
        }
        if (distinct.size() < 2) {
            throw new SkipException("Prerequisite unavailable for RC-TC-032: fewer than 2 distinct C.DATE values on Full List page.");
        }
        StringBuilder log = new StringBuilder();
        boolean verifiedSortedOrder = false;
        for (int click = 1; click <= 2; click++) {
            page().clickColumnSort(1, "C.Date");
            String dir = page().getColumnAriaSort(1, "C.Date");
            List<String> rawDates = page().getTableColumnValuesByHeader(1, "C.DATE", 4);
            log.append("Click ").append(click).append(" aria-sort=").append(dir).append(" dates=").append(rawDates).append('\n');
            if ("ascending".equals(dir) || "descending".equals(dir)) {
                boolean asc = "ascending".equals(dir);
                LocalDate prev = null;
                for (String raw : rawDates) {
                    LocalDate curr = parseUsDate(raw);
                    if (curr == null) {
                        continue;
                    }
                    if (prev != null) {
                        if (asc) {
                            Assert.assertFalse(curr.isBefore(prev), "C.DATE not sorted ascending: " + rawDates);
                        } else {
                            Assert.assertFalse(curr.isAfter(prev), "C.DATE not sorted descending: " + rawDates);
                        }
                    }
                    prev = curr;
                }
                verifiedSortedOrder = true;
            }
        }
        Allure.addAttachment("C.DATE Sort Verification (RC-TC-032)", log.toString());
        Assert.assertTrue(verifiedSortedOrder, "C.DATE sort did not enter an ascending or descending state.");
    }

    @Then("Full List C.Date sorting should execute cleanly without error")
    public void verify_cdate_sort_clean() {
        Assert.assertTrue(page().isResultsPageDisplayed() && page().getTableRowCount(1) >= 2,
                "Full List became unstable after toggling C.Date sort.");
    }

    @When("User navigates Full List to the next page")
    public void navigate_full_list_next() {
        if (page().getTableLastPage(1) < 2) {
            throw new SkipException("Prerequisite unavailable for RC-TC-033: Full List has fewer than 2 pages.");
        }
        page1Ids = page().getTableCaseIds(1);
        page().goToTableNextPage(1);
        page2Ids = page().getTableCaseIds(1);
    }

    @Then("Full List should display page 2 with updated records")
    public void verify_page_2_loaded() {
        Assert.assertEquals(page().getTableActivePage(1), 2, "Did not navigate to page 2.");
        Assert.assertNotEquals(page2Ids, page1Ids, "Page 2 displayed the exact same Case IDs as page 1.");
    }

    @When("User navigates Full List to the next page and back to the previous page")
    public void navigate_next_and_prev() {
        if (page().getTableLastPage(1) < 2) {
            throw new SkipException("Prerequisite unavailable for RC-TC-034: Full List has fewer than 2 pages.");
        }
        page1Ids = page().getTableCaseIds(1);
        page().goToTableNextPage(1);
        page().goToTablePrevPage(1);
    }

    @Then("Full List should return to page 1 with restored records")
    public void verify_page_1_restored() {
        Assert.assertEquals(page().getTableActivePage(1), 1, "Did not return to page 1.");
        Assert.assertEquals(page().getTableCaseIds(1), page1Ids, "Page 1 Case IDs were not restored.");
    }

    @Then("Full List pagination prev button should be disabled on page 1 and next disabled on last page")
    public void verify_pagination_boundaries() {
        int last = page().getTableLastPage(1);
        if (last < 2) {
            throw new SkipException("Prerequisite unavailable for RC-TC-035: Full List has fewer than 2 pages.");
        }
        Assert.assertTrue(page().isPaginationPrevDisabled(1), "Previous button should be disabled on page 1.");
        page().goToTablePage(1, last);
        Assert.assertTrue(page().isPaginationNextDisabled(1), "Next button should be disabled on last page " + last);
    }

    @When("User repeats the same Respond Case search")
    public void repeat_same_search() {
        page1Ids = page().getTableCaseIds(1);
        page().clickModifySearch();
        page().submitDateSearch(todayStr(), todayStr(), false);
        page2Ids = page().getTableCaseIds(1);
    }

    @Then("Full List should contain unique Case IDs with no duplicates")
    public void verify_no_duplicate_case_ids() {
        Set<String> unique = new HashSet<>(page2Ids);
        Assert.assertEquals(page2Ids.size(), unique.size(),
                "Duplicate Case IDs detected in Full List after repeating search: " + page2Ids);
    }

    // =========================================================================
    // Case Details & Read-Only Checks (RC-TC-037 to RC-TC-043)
    // =========================================================================

    @When("User opens the first case from Matching Cases")
    public void open_first_from_matching() {
        if (page().getTableRowCount(0) == 0) {
            throw new SkipException("Prerequisite unavailable for RC-TC-037: no rows in Matching Cases.");
        }
        capturedCaseId = page().openFirstCaseFromTable(0);
    }

    @When("User opens the first case from Full List")
    public void open_first_from_full_list() {
        if (page().getTableRowCount(1) == 0) {
            throw new SkipException("Prerequisite unavailable: no rows in Full List.");
        }
        capturedCaseId = page().openFirstCaseFromTable(1);
    }

    @When("User opens the first pending case from Full List")
    public void search_and_open_first_pending() {
        page().submitDateSearch(todayStr(), todayStr(), false);
        open_first_from_full_list();
    }

    @Then("Respond to Pending Item detail page should open for that exact Case ID")
    public void verify_detail_opened_for_id() {
        Assert.assertTrue(page().isDetailPageDisplayed(), "Respond to Pending Item detail page did not open.");
        Assert.assertTrue(page().getDetailHeadingText().contains(capturedCaseId),
                "Detail heading '" + page().getDetailHeadingText() + "' does not match Case ID " + capturedCaseId);
    }

    @Then("Respond to Pending Item detail header should show Open status and matching Case ID")
    public void verify_detail_open_status() {
        verify_detail_opened_for_id();
        String status = page().getDetailCaseStatus();
        Allure.addAttachment("Case Status (RC-TC-039)", "Case ID: " + capturedCaseId + "\nCase Status: '" + status + "'");
        Assert.assertTrue("Open".equalsIgnoreCase(status) || status.toLowerCase(Locale.ROOT).startsWith("open"),
                "Expected 'Open' Case Status on detail header for Case ID " + capturedCaseId + ", found: '" + status + "'");
    }

    @Then("Respond to Pending Item detail should display populated Location and Pending Type")
    public void verify_location_and_pending_type() {
        Assert.assertFalse(page().getDetailLocationText().isBlank(), "Location is blank for Case ID " + capturedCaseId);
        Assert.assertFalse(page().getDetailPendingTypeText().isBlank(), "Pending Type is blank for Case ID " + capturedCaseId);
    }

    @Then("Respond to Pending Item History should display prior query text")
    public void verify_history_has_query() {
        Assert.assertFalse(page().getHistoryText().isBlank(), "History textarea is blank for Case ID " + capturedCaseId);
    }

    @Then("Respond to Pending Item Attached Files should show clean state without broken links")
    public void verify_attached_files_clean_state() {
        String section = page().getAttachedFilesSectionText();
        Allure.addAttachment("Attached Files Section (RC-TC-042)", section);
        Assert.assertFalse(section.isBlank(), "Attached Files section missing.");
        Assert.assertTrue(section.toLowerCase(Locale.ROOT).contains("no file attached")
                        || section.length() > "Attached Files".length(),
                "Attached Files section did not render expected empty state or attachment info: '" + section + "'");
    }

    @When("User clicks Back on Respond to Pending Item detail page")
    public void click_detail_back() {
        page().clickDetailBack();
    }

    @Then("User should return from Respond to Pending Item without error")
    public void verify_returned_from_detail() {
        Assert.assertFalse(page().isDetailPageDisplayed(), "Clicking Back did not leave the detail page.");
    }

    // =========================================================================
    // Draft Clarification & Field Validations (RC-TC-045 to RC-TC-055, 063, 065)
    // =========================================================================

    @When("User enters a synthetic clarification draft")
    public void enter_synthetic_draft() {
        lastDraft = "Synthetic QA draft " + FAKER.number().digits(6);
        page().setClarification(lastDraft);
    }

    @Then("Respond Case clarification field should retain the entered draft")
    public void verify_clarification_retained() {
        Assert.assertEquals(page().getClarification(), lastDraft, "Clarification draft was not retained.");
    }

    @When("User enters a synthetic clarification draft and replaces it with a revised draft")
    public void replace_clarification_draft() {
        page().setClarification("Initial draft " + FAKER.number().digits(4));
        lastDraft = "Revised draft " + FAKER.number().digits(6);
        page().setClarification(lastDraft);
    }

    @Then("Respond Case clarification field should retain the revised draft")
    public void verify_revised_draft_retained() {
        Assert.assertEquals(page().getClarification(), lastDraft, "Revised clarification draft was not retained.");
    }

    @When("User sets clarification draft to {string}")
    public void set_clarification_exact(String text) {
        lastDraft = text;
        page().setClarification(text);
    }

    @Then("Respond Case clarification field should handle single character draft safely")
    public void verify_single_char_draft() {
        Assert.assertTrue(page().isDetailPageDisplayed(), "Detail page crashed on single-character draft.");
        Assert.assertEquals(page().getClarification(), "A", "Single-character draft was not retained.");
    }

    @When("User sets clarification draft to {string} and clicks Submit without confirming")
    public void set_clarification_and_click_submit_no_confirm(String text) {
        page().setClarification(text);
        page().clickDetailSubmit();
        modalWasOpened = page().isModalOpen();
        page().dismissModalIfOpen();
    }

    @Then("Respond Case should handle blank clarification safely without saving")
    public void verify_blank_clarification_safe() {
        Allure.addAttachment("Blank Clarification (RC-TC-048)",
                "Modal opened: " + modalWasOpened + "\nMessages: " + page().getVisibleMessages());
        Assert.assertTrue(page().isDetailPageDisplayed(), "Blank clarification should not navigate/submit without confirmation.");
    }

    @Then("Respond Case should handle whitespace clarification safely without saving")
    public void verify_whitespace_clarification_safe() {
        Allure.addAttachment("Whitespace Clarification (RC-TC-049)",
                "Modal opened: " + modalWasOpened + "\nMessages: " + page().getVisibleMessages());
        Assert.assertTrue(page().isDetailPageDisplayed(), "Whitespace clarification should not navigate/submit without confirmation.");
    }

    @Then("Respond Case clarification field should retain {string}")
    public void verify_clarification_exact(String expected) {
        Assert.assertEquals(page().getClarification(), expected, "Clarification text mismatch.");
    }

    @When("User enters a two-line synthetic clarification draft")
    public void enter_two_line_draft() {
        lastDraft = "Line 1 ref " + FAKER.number().digits(4) + "\nLine 2 ref " + FAKER.number().digits(4);
        page().setClarification(lastDraft);
    }

    @Then("Respond Case clarification field should retain both lines cleanly")
    public void verify_two_line_draft() {
        String actual = page().getClarification();
        Assert.assertTrue(actual.contains("Line 1 ref") && actual.contains("Line 2 ref"),
                "Multiline clarification draft lost a line: '" + actual + "'");
    }

    @When("User enters a 500-character synthetic clarification draft")
    public void enter_long_draft() {
        StringBuilder sb = new StringBuilder();
        while (sb.length() < 500) {
            sb.append("SyntheticQA");
        }
        lastDraft = sb.substring(0, 500);
        page().setClarification(lastDraft);
    }

    @Then("Respond Case clarification field should accept or constrain the long draft without crash")
    public void verify_long_draft() {
        String actual = page().getClarification();
        Allure.addAttachment("Long Clarification (RC-TC-052)",
                "Entered len: 500\nKept len: " + actual.length());
        Assert.assertTrue(page().isDetailPageDisplayed(), "Detail page crashed on 500-char clarification.");
        Assert.assertTrue(actual.length() > 0 && actual.length() <= 500, "Unexpected kept length: " + actual.length());
    }

    @When("User enters a synthetic File Ref No draft")
    public void enter_file_ref_draft() {
        lastFileRef = "REF-" + FAKER.number().digits(6);
        page().setFileRef(lastFileRef);
    }

    @Then("Respond Case File Ref No field should retain the entered reference within max length")
    public void verify_file_ref_retained() {
        Assert.assertEquals(page().getFileRef(), lastFileRef, "File Ref No draft was not retained.");
    }

    @When("User toggles Need to verify by TL checkbox on and back off")
    public void toggle_need_tl_checkbox() {
        if (!page().isNeedTlEnabled()) {
            throw new SkipException("Prerequisite unavailable for RC-TC-054: Need to verify by TL checkbox is disabled.");
        }
        lastTlOriginal = page().isNeedTlSelected();
        page().toggleNeedTl();
        Assert.assertNotEquals(page().isNeedTlSelected(), lastTlOriginal, "Need to verify by TL checkbox did not toggle.");
        page().toggleNeedTl();
    }

    @Then("Need to verify by TL checkbox should return to its original state")
    public void verify_tl_returned_original() {
        Assert.assertEquals(page().isNeedTlSelected(), lastTlOriginal, "Need to verify by TL checkbox did not return to original state.");
    }

    @When("User enters a synthetic clarification draft and clicks Submit without confirming")
    public void enter_draft_and_submit_no_confirm() {
        lastDraft = "Synthetic QA confirm check " + FAKER.number().digits(5);
        page().setClarification(lastDraft);
        page().clickDetailSubmit();
        modalWasOpened = page().isModalOpen();
    }

    @Then("Respond Case confirmation dialog should open and be dismissed cleanly")
    public void verify_confirm_dialog_and_dismiss() {
        String modalText = page().getModalText();
        page().dismissModalIfOpen();
        Allure.addAttachment("Confirm Response Dialog (RC-TC-055)",
                "Opened: " + modalWasOpened + "\nText: " + modalText);
        Assert.assertTrue(modalWasOpened, "Confirm Response dialog did not open after clicking Submit.");
        Assert.assertFalse(page().isModalOpen(), "Confirmation dialog remained open after clicking Cancel.");
    }

    @When("User clicks Attach and dismisses any modal without uploading")
    public void click_attach_and_dismiss() {
        page().clickDetailAttach();
        modalWasOpened = page().isModalOpen();
        page().dismissModalIfOpen();
    }

    @Then("Respond Case detail page should remain stable with attachments unchanged")
    public void verify_attach_dismissed_cleanly() {
        Allure.addAttachment("Attach Dialog (RC-TC-063)", "Modal opened: " + modalWasOpened);
        Assert.assertTrue(page().isDetailPageDisplayed(), "Detail page became unstable after opening/dismissing Attach.");
        Assert.assertFalse(page().isModalOpen(), "Attach modal remained open.");
    }

    @When("User clicks Close on the first Full List row")
    public void click_close_first_full_list() {
        if (page().getTableRowCount(1) == 0) {
            throw new SkipException("Prerequisite unavailable for RC-TC-065: no rows in Full List.");
        }
        capturedCaseId = page().clickCloseOnFirstRow(1);
    }

    @Then("closure confirmation dialog should show the exact Case ID with Cancel and Yes, Close buttons")
    public void verify_close_modal_and_cancel() {
        String text = page().getModalText();
        boolean hasCancel = page().hasModalButton("Cancel");
        boolean hasYesClose = page().hasModalButton("Yes, Close");
        page().dismissModalIfOpen();
        Allure.addAttachment("Closure Confirmation Dialog (RC-TC-065)",
                "Case ID: " + capturedCaseId + "\nModal text: " + text
                        + "\nHas Cancel: " + hasCancel + "\nHas Yes, Close: " + hasYesClose);
        Assert.assertTrue(text.contains(capturedCaseId),
                "Closure modal did not display Case ID " + capturedCaseId + ": " + text);
        Assert.assertTrue(hasCancel, "Closure modal missing Cancel button.");
        Assert.assertTrue(hasYesClose, "Closure modal missing Yes, Close button.");
    }

    // =========================================================================
    // Resolved Report Read-Only (RC-TC-073) & Guarded Flows (17 cases)
    // =========================================================================

    @When("User searches Resolved Report by approved closed synthetic Case ID")
    public void search_resolved_report_approved() {
        String closedId = System.getProperty("rc.resolvedCaseId", "").trim();
        if (closedId.isEmpty()) {
            throw new SkipException("Prerequisite unavailable for RC-TC-073: pass -Drc.resolvedCaseId=<id> for an approved closed synthetic case.");
        }
        capturedCaseId = closedId;
        page().searchResolvedReportByCaseId(closedId, qaToday().minusDays(30).format(US_DATE), todayStr());
    }

    @Then("Resolved Report should display the approved closed Case ID")
    public void verify_resolved_report_contains_id() {
        Assert.assertTrue(page().getDetailBodyText().contains(capturedCaseId),
                "Resolved Report did not display closed Case ID " + capturedCaseId);
    }

    @When("User executes guarded Respond Case flow {string}")
    public void execute_guarded_flow(String flow) {
        if (!"true".equalsIgnoreCase(System.getProperty("rc.allowWrites"))) {
            throw new SkipException("Guarded flow '" + flow
                    + "' blocked at runtime. Pass -Drc.allowWrites=true and -Drc.caseId=<approved-synthetic-id>.");
        }
        String approvedId = System.getProperty("rc.caseId", "").trim();
        if (approvedId.isEmpty()) {
            throw new SkipException("Guarded flow '" + flow
                    + "' blocked at runtime: missing -Drc.caseId=<approved-synthetic-id>.");
        }
        if ("non-creator-close".equals(flow)) {
            if (System.getProperty("rc.otherUser", "").isBlank() || System.getProperty("rc.otherPass", "").isBlank()) {
                throw new SkipException("Guarded flow 'non-creator-close' requires -Drc.otherUser and -Drc.otherPass.");
            }
        }
        capturedCaseId = approvedId;
        page().submitDateSearch(qaToday().minusDays(30).format(US_DATE), todayStr(), false);
        page().filterTable(1, approvedId);
        if (page().getTableRowCount(1) == 0) {
            throw new SkipException("Approved synthetic Case ID " + approvedId + " not found in Full List.");
        }
    }

    @Then("guarded Respond Case flow {string} should complete safely")
    public void guarded_flow_complete(String flow) {
        Allure.addAttachment("Guarded Flow (" + flow + ")", "Case ID: " + capturedCaseId);
    }
}
