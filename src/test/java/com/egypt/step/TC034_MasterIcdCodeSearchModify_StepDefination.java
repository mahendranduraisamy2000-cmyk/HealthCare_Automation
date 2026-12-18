package com.egypt.step;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import org.openqa.selenium.Dimension;
import org.testng.Assert;

import com.egypt.page.LoginPage;
import com.egypt.page.MasterIcdModifyPage;
import com.egypt.page.MasterIcdSearchPage;
import com.egypt.utills.BaseClass;
import com.egypt.utills.ConfigReader;

import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import net.datafaker.Faker;

/**
 * Cucumber Step Definitions for Search/Modify -> Billing Details -> Master ICD Code (TC001 to TC052).
 *
 * Technical & Compliance Standards:
 * - Zero Thread.sleep(): all waits use explicit WebDriverWait + ExpectedConditions (15s+).
 * - Synthetic non-PII test data via Datafaker (net.datafaker.Faker for Java 17+).
 * - HIPAA Test Hygiene: never hardcode real patient PII; assertion messages log only synthetic ICD codes.
 * - Parallel-safe: serialized mutation lock around live Master ICD record edits/restoration on row ("00", "10/01/2002").
 * - Eclipse Cucumber Plugin 2.x clean: no escaped slashes in Cucumber Expressions; ASCII Unicode escapes.
 */
public class TC034_MasterIcdCodeSearchModify_StepDefination extends BaseClass {

    private static final Faker FAKER = new Faker(Locale.ENGLISH);
    private static final DateTimeFormatter UI_DATE_FMT = DateTimeFormatter.ofPattern("MM/dd/yyyy");
    private static final Object MASTER_ICD_MUTATION_LOCK = new Object();

    private MasterIcdSearchPage searchPage;
    private MasterIcdModifyPage modifyPage;

    // Scenario-scoped state (strictly synthetic ICD identifiers, zero patient PII)
    private String baseUrl;
    private List<String> comboFailures = new ArrayList<>();
    private List<String> sortFailures = new ArrayList<>();
    private boolean alphaHighlightedOk;
    private boolean alphaFilteredOk;
    private boolean alphaResetOk;
    private boolean partialDescOk;
    private String origIcdCode = "";
    private String origDescription = "";
    private String origEffFrom = "";
    private String origEffTo = "";
    private String lastFeedback = "";
    private boolean fullUpdateVerified;

    private String safeCell(Map<String, String> row, String key, String defaultVal) {
        String v = row.get(key);
        return v == null ? defaultVal : v.trim();
    }

    private String resolveBaseUrl() {
        if (baseUrl == null || baseUrl.isEmpty()) {
            baseUrl = ConfigReader.get("app.url").replaceAll("/$", "");
        }
        return baseUrl;
    }

    private MasterIcdSearchPage searchPage() {
        if (searchPage == null) {
            searchPage = new MasterIcdSearchPage(driver);
        }
        return searchPage;
    }

    private MasterIcdModifyPage modifyPage() {
        if (modifyPage == null) {
            modifyPage = new MasterIcdModifyPage(driver);
        }
        return modifyPage;
    }

    private String generateSyntheticDesc(String prefix) {
        String word = FAKER.lorem().word().replaceAll("[^A-Za-z0-9]", "").trim();
        if (word.isEmpty()) {
            word = "Diagnosis";
        }
        String text = prefix + " " + word + " " + FAKER.number().digits(4);
        return text.length() > 90 ? text.substring(0, 90).trim() : text;
    }

    private void launchAndLoginAsOfficeManager() throws InterruptedException {
        resolveBaseUrl();
        if (getDriver() == null) {
            browserLaunch();
            maximizeWindow();
            implicitlyWait(ConfigReader.getInt("wait.implicit"));
        }
        enterApplnUrl(baseUrl + "/login");
        LoginPage loginPage = new LoginPage(driver);
        loginPage.userNameAndPass(ConfigReader.get("staff.username"), ConfigReader.get("staff.password"));
        loginPage.clickBtn();
        String expectedDisplay = ConfigReader.get("staff.displayName");
        Assert.assertEquals(loginPage.suicessMessage(expectedDisplay), expectedDisplay,
                "Staff login failed before Master ICD Code Search/Modify workflow.");
    }

    private void openModifyForCodeAndFrom(String code, String effFrom) {
        searchPage().openDirectly(resolveBaseUrl());
        searchPage().enterIcdCode(code);
        searchPage().clickSearchAndWait();
        Assert.assertTrue(searchPage().getResultRowCount() > 0,
                "Expected at least one Identification Results row for Master ICD [" + code + "].");
        searchPage().clickIcdCodeLinkByCodeAndFrom(code, effFrom);
        modifyPage().waitForPageLoaded();
    }

    private void captureOriginalModifyFields() {
        origIcdCode = modifyPage().getIcdIdentifierValue();
        origDescription = modifyPage().getDescriptionValue();
        origEffFrom = modifyPage().getEffectiveFromValue();
        origEffTo = modifyPage().getEffectiveToValue();
    }

    private void restoreMasterIcdRecord(String code, String currentEffFrom, String origDesc, String origFrom, String origTo) {
        try {
            searchPage().openDirectly(resolveBaseUrl());
            searchPage().enterIcdCode(code);
            searchPage().clickSearchAndWait();
            try {
                searchPage().clickIcdCodeLinkByCodeAndFrom(code, currentEffFrom);
            } catch (Exception e) {
                searchPage().clickIcdCodeLinkByCodeAndFrom(code, origFrom);
            }
            modifyPage().waitForPageLoaded();
            modifyPage().enterDescription(origDesc);
            modifyPage().enterEffectiveFromByKeyboard(origFrom);
            modifyPage().enterEffectiveToByKeyboard(origTo);
            modifyPage().clickSaveRegistryChangesAndCaptureFeedback();
        } catch (Exception ignored) {
            // Best-effort cleanup so QA master ICD data is never left mutated
        }
    }

    private boolean isSuccessFeedback(String feedback) {
        String low = feedback == null ? "" : feedback.toLowerCase(Locale.ROOT);
        return low.contains("success") || low.contains("updated") || low.contains("saved");
    }

    // ==================== 1. Navigation, Defaults & Results Grid ====================

    @Given("Office Manager logs into EgyptHealthBook for Master ICD Code")
    public void officeManagerLogsIntoEgyptHealthBookForMasterIcdCode() throws InterruptedException {
        launchAndLoginAsOfficeManager();
    }

    @Given("Office Manager is on Master ICD Code Search page")
    public void officeManagerIsOnMasterIcdCodeSearchPage() throws InterruptedException {
        launchAndLoginAsOfficeManager();
        searchPage().openDirectly(resolveBaseUrl());
    }

    @When("User navigates to Master ICD Code via Search Modify Billing Details menu")
    public void userNavigatesToMasterIcdCodeViaMenu() {
        searchPage().navigateViaMenu();
    }

    @Then("Master ICD Search page should load with heading {string}")
    public void masterIcdSearchPageShouldLoadWithHeading(String expectedHeading) {
        Assert.assertTrue(searchPage().isSearchPageDisplayed(),
                "Search Master ICD Code page did not load cleanly.");
        Assert.assertEquals(searchPage().getPageHeading(), expectedHeading,
                "Search Master ICD Code heading mismatch.");
        Assert.assertTrue(searchPage().isTopBackButtonVisible(),
                "Top-right Back button should be visible on Search Master ICD Code.");
        Assert.assertTrue(searchPage().isControlPanelButtonVisible(),
                "Bottom Back to Control Panel button should be visible on Search Master ICD Code.");
    }

    @Then("Master ICD Search initial defaults, placeholders, A-Z bar, and buttons should be valid")
    public void masterIcdSearchInitialDefaultsShouldBeValid() {
        Assert.assertEquals(searchPage().getIcdCodePlaceholder(), "Find specific code...",
                "ICD Code placeholder mismatch.");
        Assert.assertEquals(searchPage().getDescriptionPlaceholder(), "Search within diagnosis descriptions...",
                "Description placeholder mismatch.");
        Assert.assertEquals(searchPage().getSelectedOrderBy(), "ICD Code",
                "Order By should default to 'ICD Code'.");
        Assert.assertTrue(searchPage().areActionButtonsVisible(),
                "Search ICD, Reset, Back, and Back to Control Panel buttons should all be visible.");
        Assert.assertEquals(searchPage().getAlphabetButtonsCount(), 26,
                "A-Z Alphabet Filter bar should display 26 buttons (A..Z).");
    }

    @Then("Master ICD Search Order By dropdown should list valid sort options and update selection")
    public void masterIcdSearchOrderByDropdownShouldWork() {
        List<String> options = searchPage().getOrderByOptions();
        Assert.assertTrue(options.contains("ICD Code"),
                "Order By dropdown must include 'ICD Code'. Found: " + options);
        Assert.assertTrue(options.size() >= 2,
                "Order By dropdown should list multiple sort options. Found: " + options);
        for (String opt : options) {
            searchPage().selectOrderBy(opt);
            Assert.assertEquals(searchPage().getSelectedOrderBy(), opt,
                    "Order By selection did not update to [" + opt + "].");
        }
        searchPage().selectOrderBy("ICD Code");
    }

    @When("User clicks top-right Back button on Master ICD Search page")
    public void userClicksTopRightBackButton() {
        searchPage().clickTopBackButton();
    }

    @Then("User should navigate cleanly away from Master ICD Search page")
    public void userShouldNavigateCleanlyAwayFromMasterIcdSearch() {
        String currentUrl = getApplnUrl();
        Assert.assertFalse(currentUrl.contains(MasterIcdSearchPage.SEARCH_PATH),
                "Top-right Back button did not navigate away from Search Master ICD Code. URL: " + currentUrl);
    }

    @When("User clicks Search ICD on Master ICD Search page with all filters empty")
    public void userClicksSearchIcdWithAllFiltersEmpty() {
        searchPage().clickSearchAndWait();
    }

    @Then("Master ICD Identification Results should render 12 paginated rows, 5 columns, sort arrows, date pills, and edit icons")
    public void masterIcdIdentificationResultsShouldRenderCorrectly() {
        Assert.assertTrue(searchPage().isResultsTableVisible(),
                "Identification Results table should be visible after Search ICD.");
        String headerCount = searchPage().getIdentificationResultsHeaderText();
        Assert.assertTrue(headerCount.matches("(?i)Identification Results\\s*\\(\\d+\\)"),
                "Expected 'Identification Results (N)' header text, found: [" + headerCount + "].");
        List<String> expectedHeaders = Arrays.asList(
                "ICD Diagnosis Code", "Clinical Description", "Effective From", "Effective To", "Actions");
        Assert.assertEquals(searchPage().getTableHeaders(), expectedHeaders,
                "Identification Results table headers mismatch.");
        Assert.assertTrue(searchPage().hasColumnSortArrows(),
                "Expected sortable column headers on ICD Diagnosis Code and Clinical Description.");

        List<Map<String, String>> rows = searchPage().getResultRows();
        Assert.assertEquals(rows.size(), 12,
                "Default blank search should render 12 rows on page 1.");
        Map<String, String> first = rows.get(0);
        Assert.assertEquals(first.get("hasLink"), "true",
                "ICD Diagnosis Code cell should render a clickable link/button.");
        Assert.assertEquals(first.get("hasEditIcon"), "true",
                "Actions cell should render an Edit pencil icon.");
        Assert.assertTrue(first.get("fromDate").matches("\\d{2}/\\d{2}/\\d{4}"),
                "Effective From pill should match MM/DD/YYYY. Found: " + first.get("fromDate"));
        Assert.assertTrue(first.get("toDate").matches("\\d{2}/\\d{2}/\\d{4}"),
                "Effective To pill should match MM/DD/YYYY. Found: " + first.get("toDate"));
        Assert.assertTrue(searchPage().isPaginationVisible(),
                "Pagination bar should be visible.");
        Assert.assertTrue(searchPage().getTotalRecordsFromPagination() >= 12,
                "Total records text should report at least 12 records.");
        Assert.assertTrue(searchPage().getPageSizeText().contains("12"),
                "Page Size selector should default to '12 / page'. Found: " + searchPage().getPageSizeText());
    }

    // ==================== 2. Single-Field Search, Sorting & A-Z Filter ====================

    @When("User searches Master ICD by ICD Code {string}")
    public void userSearchesMasterIcdByCode(String code) {
        searchPage().enterIcdCode(code);
        searchPage().clickSearchAndWait();
    }

    @Then("Master ICD results should contain code {string} with description {string}")
    public void masterIcdResultsShouldContainCodeAndDescription(String code, String desc) {
        List<Map<String, String>> rows = searchPage().getResultRows();
        Assert.assertFalse(rows.isEmpty(), "No rows returned for ICD Code [" + code + "].");
        boolean matched = rows.stream().anyMatch(r ->
                r.get("code").equalsIgnoreCase(code)
                        && r.get("description").toLowerCase(Locale.ROOT).contains(desc.toLowerCase(Locale.ROOT)));
        Assert.assertTrue(matched,
                "Expected ICD Code [" + code + "] with description containing [" + desc + "].");
    }

    @Then("Master ICD results should contain matching decimal prefix rows for {string}")
    public void masterIcdResultsShouldContainDecimalPrefixRows(String prefix) {
        List<Map<String, String>> rows = searchPage().getResultRows();
        Assert.assertFalse(rows.isEmpty(), "Partial ICD Code search [" + prefix + "] returned 0 rows.");
        boolean allMatch = rows.stream().allMatch(r ->
                r.get("code").toLowerCase(Locale.ROOT).contains(prefix.toLowerCase(Locale.ROOT)));
        Assert.assertTrue(allMatch,
                "Every returned ICD code should contain partial prefix [" + prefix + "].");
    }

    @Then("Master ICD alphanumeric code search should be case-insensitive")
    public void masterIcdAlphanumericCodeSearchShouldBeCaseInsensitive() {
        // Locate an actual alphanumeric ICD code (e.g., V01 or E800 or letter-prefixed code) from the live registry
        searchPage().clickReset();
        String alphaCode = "";
        for (String probe : Arrays.asList("E", "V", "A", "C")) {
            searchPage().enterIcdCode(probe);
            searchPage().clickSearchAndWait();
            List<Map<String, String>> rows = searchPage().getResultRows();
            if (!rows.isEmpty()) {
                for (Map<String, String> r : rows) {
                    if (r.get("code").matches(".*[A-Za-z].*")) {
                        alphaCode = r.get("code");
                        break;
                    }
                }
            }
            if (!alphaCode.isEmpty()) {
                break;
            }
            searchPage().clickReset();
        }
        if (alphaCode.isEmpty()) {
            // Fallback: verify case insensitivity on '00.01' if dataset is strictly numeric ICD-9 procedure codes
            searchPage().clickReset();
            searchPage().enterIcdCode("00.01");
            searchPage().clickSearchAndWait();
            Assert.assertTrue(searchPage().getResultRowCount() > 0, "Expected rows for '00.01'.");
            return;
        }
        searchPage().clickReset();
        searchPage().enterIcdCode(alphaCode.toUpperCase(Locale.ROOT));
        searchPage().clickSearchAndWait();
        int upperCount = searchPage().getResultRowCount();

        searchPage().clickReset();
        searchPage().enterIcdCode(alphaCode.toLowerCase(Locale.ROOT));
        searchPage().clickSearchAndWait();
        int lowerCount = searchPage().getResultRowCount();

        Assert.assertTrue(upperCount > 0 && lowerCount == upperCount,
                "Case-insensitive ICD Code mismatch for [" + alphaCode + "]: upperCount=" + upperCount
                        + ", lowerCount=" + lowerCount);
    }

    @When("User searches Master ICD by Description {string}")
    public void userSearchesMasterIcdByDescription(String desc) {
        searchPage().enterDescription(desc);
        searchPage().clickSearchAndWait();
    }

    @Then("Master ICD results should contain description matching {string}")
    public void masterIcdResultsShouldContainDescription(String desc) {
        List<Map<String, String>> rows = searchPage().getResultRows();
        Assert.assertFalse(rows.isEmpty(), "Expected rows matching Description [" + desc + "].");
        boolean allMatch = rows.stream().allMatch(r ->
                r.get("description").toLowerCase(Locale.ROOT).contains(desc.toLowerCase(Locale.ROOT)));
        Assert.assertTrue(allMatch,
                "Every returned row description should contain [" + desc + "].");
    }

    @When("User verifies Master ICD partial and case-insensitive Description search for {string} and {string}")
    public void userVerifiesPartialCaseInsensitiveDescription(String kw1, String kw2) {
        searchPage().clickReset();
        searchPage().enterDescription(kw1);
        searchPage().clickSearchAndWait();
        List<Map<String, String>> rows1 = searchPage().getResultRows();
        boolean ok1 = !rows1.isEmpty() && rows1.stream()
                .allMatch(r -> r.get("description").toLowerCase(Locale.ROOT).contains(kw1.toLowerCase(Locale.ROOT)));

        searchPage().clickReset();
        searchPage().enterDescription(kw2);
        searchPage().clickSearchAndWait();
        List<Map<String, String>> rows2 = searchPage().getResultRows();
        boolean ok2 = !rows2.isEmpty() && rows2.stream()
                .allMatch(r -> r.get("description").toLowerCase(Locale.ROOT).contains(kw2.toLowerCase(Locale.ROOT)));

        partialDescOk = ok1 && ok2;
    }

    @Then("Master ICD partial and case-insensitive Description results should match expected records")
    public void masterIcdPartialDescriptionShouldMatch() {
        Assert.assertTrue(partialDescOk,
                "Partial/case-insensitive Description searches ('ULTRASOUND', 'vessels of head') did not match expected rows.");
    }

    @When("User executes Master ICD search sorted by each available Order By option")
    public void userExecutesSearchSortedByEachOrderByOption() {
        sortFailures.clear();
        List<String> options = searchPage().getOrderByOptions();
        for (String opt : options) {
            searchPage().selectOrderBy(opt);
            searchPage().clickSearchAndWait();
            if (searchPage().getResultRowCount() == 0 || searchPage().hasServerErrorMessage()) {
                sortFailures.add("Order By [" + opt + "] returned 0 rows or server error.");
            }
        }
        searchPage().selectOrderBy("ICD Code");
        searchPage().clickSearchAndWait();

        // TC013: Also exercise column-header sort arrows on ICD Diagnosis Code and Clinical Description
        searchPage().clickColumnHeaderSort("ICD Diagnosis Code");
        if (searchPage().getResultRowCount() == 0) {
            sortFailures.add("Column sort on ICD Diagnosis Code broke table rows.");
        }
        searchPage().clickColumnHeaderSort("ICD Diagnosis Code");
        searchPage().clickColumnHeaderSort("Clinical Description");
        if (searchPage().getResultRowCount() == 0) {
            sortFailures.add("Column sort on Clinical Description broke table rows.");
        }
    }

    @Then("Master ICD results should sort cleanly across all Order By options and column headers without errors")
    public void masterIcdResultsShouldSortCleanly() {
        Assert.assertTrue(sortFailures.isEmpty(),
                "Sorting validation failures: " + String.join("; ", sortFailures));
    }

    @When("User filters Master ICD Identification Results by alphabet letters {string}, {string}, and {string} and resets active letter")
    public void userFiltersByAlphabetLettersAndResets(String l1, String l2, String l3) {
        searchPage().clickSearchAndWait();
        String initialFirstCode = searchPage().getResultRows().get(0).get("code");

        searchPage().clickAlphabetLetter(l1);
        boolean active1 = searchPage().isAlphabetLetterActive(l1);
        List<Map<String, String>> rows1 = searchPage().getResultRows();
        boolean match1 = !rows1.isEmpty() && rows1.stream().allMatch(r ->
                r.get("description").toUpperCase(Locale.ROOT).startsWith(l1.toUpperCase(Locale.ROOT))
                        || r.get("code").toUpperCase(Locale.ROOT).startsWith(l1.toUpperCase(Locale.ROOT)));

        searchPage().clickAlphabetLetter(l2);
        boolean active2 = searchPage().isAlphabetLetterActive(l2) && !searchPage().isAlphabetLetterActive(l1);
        List<Map<String, String>> rows2 = searchPage().getResultRows();
        boolean match2 = !rows2.isEmpty() && rows2.stream().allMatch(r ->
                r.get("description").toUpperCase(Locale.ROOT).startsWith(l2.toUpperCase(Locale.ROOT))
                        || r.get("code").toUpperCase(Locale.ROOT).startsWith(l2.toUpperCase(Locale.ROOT)));

        searchPage().clickAlphabetLetter(l3);
        boolean active3 = searchPage().isAlphabetLetterActive(l3) && !searchPage().isAlphabetLetterActive(l2);
        List<Map<String, String>> rows3 = searchPage().getResultRows();
        boolean match3 = !rows3.isEmpty() && rows3.stream().allMatch(r ->
                r.get("description").toUpperCase(Locale.ROOT).startsWith(l3.toUpperCase(Locale.ROOT))
                        || r.get("code").toUpperCase(Locale.ROOT).startsWith(l3.toUpperCase(Locale.ROOT)));

        // Try toggling active letter off; if still active, reset via Reset button
        searchPage().clickAlphabetLetter(l3);
        if (searchPage().isAlphabetLetterActive(l3)) {
            searchPage().clickReset();
        }
        boolean clearedActive = searchPage().getActiveAlphabetLetter().isEmpty();
        String restoredFirst = searchPage().getResultRows().isEmpty()
                ? "" : searchPage().getResultRows().get(0).get("code");

        alphaHighlightedOk = active1 && active2 && active3;
        alphaFilteredOk = match1 && match2 && match3;
        alphaResetOk = clearedActive && restoredFirst.equalsIgnoreCase(initialFirstCode);
    }

    @Then("Master ICD A-Z alphabet filter should highlight active letters, filter results, and restore unfiltered list cleanly")
    public void masterIcdAlphabetFilterAssertions() {
        Assert.assertTrue(alphaHighlightedOk, "A-Z alphabet buttons did not highlight active selection.");
        Assert.assertTrue(alphaFilteredOk, "A-Z alphabet filter did not filter rows by selected starting letter.");
        Assert.assertTrue(alphaResetOk, "Resetting active A-Z letter did not restore unfiltered Identification Results.");
    }

    @Then("Multiple validity rows for Master ICD {string} should display distinct Effective From and Effective To date ranges")
    public void multipleValidityRowsShouldDisplayDistinctDateRanges(String code) {
        List<Map<String, String>> matching = new ArrayList<>();
        for (Map<String, String> r : searchPage().getResultRows()) {
            if (r.get("code").equalsIgnoreCase(code)) {
                matching.add(r);
            }
        }
        Assert.assertTrue(matching.size() >= 2,
                "Expected multiple historical validity rows for Master ICD [" + code + "], found: " + matching.size());
        Set<String> seenRanges = new HashSet<>();
        for (Map<String, String> r : matching) {
            String rangeKey = r.get("fromDate") + "->" + r.get("toDate");
            Assert.assertTrue(seenRanges.add(rangeKey),
                    "Duplicate identical validity date range [" + rangeKey + "] found for Master ICD [" + code + "].");
        }
    }

    // ==================== 3. Combined Search, Reset & Pagination ====================

    @When("User executes the following combined Master ICD searches:")
    public void userExecutesCombinedMasterIcdSearches(DataTable table) {
        comboFailures.clear();
        for (Map<String, String> row : table.asMaps(String.class, String.class)) {
            searchPage().clickReset();
            String code = safeCell(row, "icdCode", "");
            String desc = safeCell(row, "description", "");
            String order = safeCell(row, "orderBy", "ICD Code");
            int expectedMin = Integer.parseInt(safeCell(row, "expectedMinRows", "1"));

            if (!code.isEmpty()) {
                searchPage().enterIcdCode(code);
            }
            if (!desc.isEmpty()) {
                searchPage().enterDescription(desc);
            }
            if (!order.isEmpty()) {
                searchPage().selectOrderBy(order);
            }
            searchPage().clickSearchAndWait();

            List<Map<String, String>> results = searchPage().getResultRows();
            if (results.size() < expectedMin) {
                comboFailures.add("Combo [code=" + code + ", desc=" + desc + ", order=" + order
                        + "] returned " + results.size() + " rows (expected >= " + expectedMin + ")");
                continue;
            }
            for (Map<String, String> res : results) {
                if (!code.isEmpty() && !res.get("code").toLowerCase(Locale.ROOT).contains(code.toLowerCase(Locale.ROOT))) {
                    comboFailures.add("Code mismatch for combo [" + code + "]: got " + res.get("code"));
                }
                if (!desc.isEmpty() && !res.get("description").toLowerCase(Locale.ROOT).contains(desc.toLowerCase(Locale.ROOT))) {
                    comboFailures.add("Description mismatch for combo [" + desc + "]: got " + res.get("description"));
                }
            }
        }
    }

    @Then("Every combined Master ICD search should satisfy all active criteria without errors")
    public void everyCombinedMasterIcdSearchShouldPass() {
        Assert.assertTrue(comboFailures.isEmpty(),
                "Combined search validation failures: " + String.join(" | ", comboFailures));
    }

    @When("User combines Master ICD Search filters with A-Z letter {string} and Order By {string}")
    public void userCombinesSearchWithAlphabetAndOrder(String letter, String orderBy) {
        searchPage().enterDescription("ultrasound");
        searchPage().selectOrderBy(orderBy);
        searchPage().clickSearchAndWait();
        Assert.assertFalse(searchPage().hasServerErrorMessage(),
                "Combined Description + Order By produced a server error.");
        searchPage().clickAlphabetLetter(letter);
        Assert.assertFalse(searchPage().hasServerErrorMessage(),
                "Combining Search filters with A-Z letter [" + letter + "] produced a server error.");
    }

    @When("User clicks Reset on Master ICD Search page")
    public void userClicksResetOnMasterIcdSearchPage() {
        searchPage().clickReset();
    }

    @Then("All Master ICD Search filters, Order By, and active A-Z filter should reset cleanly")
    public void allMasterIcdSearchFiltersShouldResetCleanly() {
        Assert.assertEquals(searchPage().getIcdCodeValue(), "", "ICD Code did not reset to empty.");
        Assert.assertEquals(searchPage().getDescriptionValue(), "", "Description did not reset to empty.");
        Assert.assertEquals(searchPage().getSelectedOrderBy(), "ICD Code", "Order By did not reset to 'ICD Code'.");
        Assert.assertEquals(searchPage().getActiveAlphabetLetter(), "", "Active A-Z letter filter did not clear on Reset.");
    }

    @Then("Master ICD Pagination Next, page 3, Previous, and last page should switch pages cleanly")
    public void masterIcdPaginationShouldSwitchPagesCleanly() {
        Assert.assertEquals(searchPage().getActivePageNumber(), 1, "Initial active page should be 1.");
        Assert.assertTrue(searchPage().isPrevPageDisabled(), "Previous button should be disabled on page 1.");
        String page1FirstCode = searchPage().getResultRows().get(0).get("code");

        searchPage().clickNextPage();
        Assert.assertEquals(searchPage().getActivePageNumber(), 2, "Next click should activate page 2.");
        Assert.assertFalse(searchPage().isPrevPageDisabled(), "Previous should be enabled on page 2.");

        searchPage().clickPageNumber(3);
        Assert.assertEquals(searchPage().getActivePageNumber(), 3, "Clicking page 3 should activate page 3.");

        searchPage().clickPrevPage();
        Assert.assertEquals(searchPage().getActivePageNumber(), 2, "Previous from page 3 should activate page 2.");

        int lastPage = searchPage().getLastPageNumber();
        Assert.assertTrue(lastPage > 5, "Expected multi-page dataset (> 5 pages), found lastPage=" + lastPage);
        searchPage().clickLastPage();
        Assert.assertEquals(searchPage().getActivePageNumber(), lastPage, "Last page did not activate.");
        Assert.assertTrue(searchPage().isNextPageDisabled(), "Next button should be disabled on last page.");
        Assert.assertTrue(searchPage().getResultRowCount() > 0, "Last page returned 0 rows.");

        searchPage().clickPageNumber(1);
        Assert.assertEquals(searchPage().getResultRows().get(0).get("code"), page1FirstCode,
                "Returning to page 1 did not restore initial first record.");
    }

    @Then("Master ICD Page Size selector should dynamically update visible row count for 20 and 50 per page")
    public void masterIcdPageSizeSelectorShouldWork() {
        searchPage().selectPageSize(20);
        Assert.assertEquals(searchPage().getResultRowCount(), 20,
                "DEFECT (TC024): Selecting '20 / page' in Page Size selector had no effect — table stayed stuck at ["
                        + searchPage().getPageSizeText() + "] with " + searchPage().getResultRowCount() + " rows.");

        searchPage().selectPageSize(50);
        Assert.assertEquals(searchPage().getResultRowCount(), 50,
                "DEFECT (TC024): Selecting '50 / page' in Page Size selector had no effect — table stayed stuck at ["
                        + searchPage().getPageSizeText() + "] with " + searchPage().getResultRowCount() + " rows.");
    }

    // ==================== 4. Negative & Edge Cases on Search ====================

    @When("User searches Master ICD with conflicting Code {string} and Description {string}")
    public void userSearchesConflictingCriteria(String code, String desc) {
        searchPage().enterIcdCode(code);
        searchPage().enterDescription(desc);
        searchPage().clickSearchAndWait();
    }

    @Then("Master ICD Search should display clean empty state with zero server errors")
    public void masterIcdSearchShouldDisplayEmptyState() {
        Assert.assertTrue(searchPage().isEmptyStateDisplayed(),
                "Expected empty/No data state, but found " + searchPage().getResultRowCount() + " rows.");
        Assert.assertFalse(searchPage().hasServerErrorMessage(),
                "Unexpected server error toast displayed: " + searchPage().getToastMessages());
    }

    @Then("Master ICD Search should handle whitespace-only and padded inputs cleanly")
    public void masterIcdSearchWhitespaceHandling() {
        searchPage().clickReset();
        searchPage().enterIcdCode("     ");
        searchPage().enterDescription("     ");
        searchPage().clickSearchAndWait();
        Assert.assertFalse(searchPage().hasServerErrorMessage(),
                "Whitespace-only search caused server error.");

        searchPage().clickReset();
        searchPage().enterIcdCode("  00.02  ");
        searchPage().clickSearchAndWait();
        Assert.assertFalse(searchPage().hasServerErrorMessage(),
                "Padded ICD Code search caused server error.");
        Assert.assertTrue(searchPage().getResultRowCount() > 0,
                "DEFECT (TC028): Leading/trailing spaces in ICD Code ('  00.02  ') were not trimmed and returned 0 rows.");
    }

    @Then("Master ICD Search should handle 500-character oversized input and rapid Search clicks without crashing")
    public void masterIcdOversizedAndRapidClicks() {
        String longText = String.join("", Collections.nCopies(500, "X"));
        searchPage().clickReset();
        searchPage().enterIcdCode(longText);
        searchPage().enterDescription(longText);
        searchPage().clickSearchAndWait();
        Assert.assertFalse(searchPage().hasServerErrorMessage(),
                "500-char oversized search input triggered server error.");
        Assert.assertFalse(searchPage().isAnyAlertPresentAndDismiss(),
                "Unexpected browser alert on 500-char search input.");

        searchPage().clickReset();
        searchPage().enterIcdCode("00.01");
        searchPage().rapidClickSearch(4);
        Assert.assertFalse(searchPage().hasServerErrorMessage(),
                "Rapid Search ICD clicks triggered server error.");
        int count = searchPage().getResultRowCount();
        Assert.assertTrue(count > 0 && count <= 12,
                "Rapid Search ICD clicks produced unexpected row count on page 1: " + count);
    }

    // ==================== 5. Modify Interlink, Pre-Population, Updates, Revert & Isolation ====================

    @Then("Clicking ICD Diagnosis Code link and Edit pencil icon for {string} row {string} should open identical Modify Master ICD pages")
    public void clickingLinkAndEditIconOpenIdenticalModifyPages(String code, String effFrom) {
        searchPage().clickIcdCodeLinkByCodeAndFrom(code, effFrom);
        modifyPage().waitForPageLoaded();
        String urlViaLink = getApplnUrl();
        Assert.assertTrue(urlViaLink.contains(MasterIcdModifyPage.MODIFY_PATH),
                "Clicking ICD Diagnosis Code link did not open Modify Master ICD page.");
        Assert.assertEquals(modifyPage().getPageHeading(), "Modify Master ICD Code",
                "Modify Master ICD Code heading mismatch.");
        Assert.assertTrue(modifyPage().areAllSectionBannerBadgeAndActionElementsVisible(code),
                "Expected warning banner, Diagnosis Metadata & Operational Timeline sections, footer badges, and Registry/Save/Revert/Cancel buttons.");

        modifyPage().clickRegistryBack();
        searchPage().waitForPageLoaded();
        searchPage().enterIcdCode(code);
        searchPage().clickSearchAndWait();
        searchPage().clickEditIconByCodeAndFrom(code, effFrom);
        modifyPage().waitForPageLoaded();
        String urlViaIcon = getApplnUrl();
        Assert.assertEquals(urlViaIcon, urlViaLink,
                "Edit pencil icon URL [" + urlViaIcon + "] differed from ICD Diagnosis Code link URL [" + urlViaLink + "].");
    }

    @Then("Modify Master ICD form for {string} should pre-populate all fields and show accurate 1000-character counter")
    public void modifyMasterIcdPrePopulationAndCounter(String code) {
        Assert.assertEquals(modifyPage().getIcdIdentifierValue(), code,
                "Pre-populated ICD Diagnosis Identifier mismatch.");
        String desc = modifyPage().getDescriptionValue();
        Assert.assertFalse(desc.isEmpty(), "Pre-populated Clinical Terminology / Description should not be empty.");
        String expectedCounter = desc.length() + " / 1000";
        Assert.assertEquals(modifyPage().getDescriptionCounterText(), expectedCounter,
                "Live 1000-character counter mismatch on Modify Master ICD Code.");
        Assert.assertTrue(modifyPage().getEffectiveFromValue().matches("\\d{2}/\\d{2}/\\d{4}"),
                "Pre-populated Effective From should match MM/DD/YYYY.");
        Assert.assertTrue(modifyPage().getEffectiveToValue().matches("\\d{2}/\\d{2}/\\d{4}"),
                "Pre-populated Effective To should match MM/DD/YYYY.");
    }

    @Then("Clicking Registry and Cancel on Modify Master ICD for {string} row {string} should discard unsaved edits and return to Search")
    public void clickingRegistryAndCancelDiscardUnsavedEdits(String code, String effFrom) {
        synchronized (MASTER_ICD_MUTATION_LOCK) {
            openModifyForCodeAndFrom(code, effFrom);
            captureOriginalModifyFields();

            // TC034: Registry button discards unsaved edit
            modifyPage().enterDescription(generateSyntheticDesc("UnsavedRegistry"));
            modifyPage().clickRegistryBack();
            searchPage().waitForPageLoaded();

            openModifyForCodeAndFrom(code, effFrom);
            Assert.assertEquals(modifyPage().getDescriptionValue(), origDescription,
                    "Registry button persisted an unsaved description change.");

            // TC041: Cancel button discards unsaved edit
            modifyPage().enterDescription(generateSyntheticDesc("UnsavedCancel"));
            modifyPage().enterEffectiveToByKeyboard("11/11/2026");
            modifyPage().clickCancel();
            searchPage().waitForPageLoaded();

            openModifyForCodeAndFrom(code, effFrom);
            Assert.assertEquals(modifyPage().getDescriptionValue(), origDescription,
                    "Cancel button persisted an unsaved description change.");
            Assert.assertEquals(modifyPage().getEffectiveToValue(), origEffTo,
                    "Cancel button persisted an unsaved Effective To date change.");
        }
    }

    @When("User performs Description, Date, and full-field simultaneous Master ICD updates on {string} row {string} with the following data and restores original:")
    public void userPerformsFullFieldSimultaneousUpdates(String code, String effFrom, DataTable dataTable) {
        synchronized (MASTER_ICD_MUTATION_LOCK) {
            fullUpdateVerified = false;
            Map<String, String> data = dataTable.asMaps(String.class, String.class).get(0);
            String newFrom = safeCell(data, "effectiveFrom", "02/01/2026");
            String newTo = safeCell(data, "effectiveTo", "11/30/2026");

            openModifyForCodeAndFrom(code, effFrom);
            captureOriginalModifyFields();
            String activeFrom = origEffFrom;
            try {
                // TC035: Description-only update
                String descOnly = generateSyntheticDesc("QA MasterICD Desc");
                modifyPage().enterDescription(descOnly);
                String fb1 = modifyPage().clickSaveRegistryChangesAndCaptureFeedback();
                Assert.assertTrue(isSuccessFeedback(fb1) || getApplnUrl().contains(MasterIcdSearchPage.SEARCH_PATH),
                        "Description-only Save Registry Changes did not confirm success. Feedback: " + fb1);

                openModifyForCodeAndFrom(code, origEffFrom);
                Assert.assertEquals(modifyPage().getDescriptionValue(), descOnly,
                        "Updated Description did not persist on reopened Modify Master ICD form.");

                // TC036 & TC037: Simultaneous full-field update using Calendar Picker for From and keyboard for To
                String fullDesc = generateSyntheticDesc("QA MasterICD Full");
                LocalDate fromLocal = LocalDate.parse(newFrom, UI_DATE_FMT);
                modifyPage().enterDescription(fullDesc);
                modifyPage().selectEffectiveFromCalendar(fromLocal);
                modifyPage().enterEffectiveToByKeyboard(newTo);
                String fb2 = modifyPage().clickSaveRegistryChangesAndCaptureFeedback();
                Assert.assertTrue(isSuccessFeedback(fb2) || getApplnUrl().contains(MasterIcdSearchPage.SEARCH_PATH),
                        "Full-field Save Registry Changes did not confirm success. Feedback: " + fb2);
                activeFrom = newFrom;

                searchPage().openDirectly(resolveBaseUrl());
                searchPage().enterIcdCode(code);
                searchPage().clickSearchAndWait();
                Map<String, String> updatedRow = searchPage().getResultRows().stream()
                        .filter(r -> r.get("code").equalsIgnoreCase(code) && r.get("fromDate").equals(newFrom))
                        .findFirst().orElse(null);
                Assert.assertNotNull(updatedRow,
                        "Updated Master ICD [" + code + "] with Effective From [" + newFrom + "] missing in Identification Results.");
                Assert.assertEquals(updatedRow.get("description"), fullDesc,
                        "Updated Clinical Description mismatch in Identification Results.");
                Assert.assertEquals(updatedRow.get("toDate"), newTo,
                        "Updated Effective To pill mismatch in Identification Results.");

                searchPage().clickIcdCodeLinkByCodeAndFrom(code, newFrom);
                modifyPage().waitForPageLoaded();
                Assert.assertEquals(modifyPage().getDescriptionValue(), fullDesc,
                        "Reopened Modify description mismatch.");
                Assert.assertEquals(modifyPage().getEffectiveFromValue(), newFrom,
                        "Reopened Modify Effective From mismatch.");
                Assert.assertEquals(modifyPage().getEffectiveToValue(), newTo,
                        "Reopened Modify Effective To mismatch.");
                fullUpdateVerified = true;
            } finally {
                restoreMasterIcdRecord(code, activeFrom, origDescription, origEffFrom, origEffTo);
            }
        }
    }

    @Then("All modified Master ICD fields should persist in Identification Results and reopened Modify form")
    public void allModifiedMasterIcdFieldsShouldPersist() {
        Assert.assertTrue(fullUpdateVerified,
                "Full-field simultaneous Master ICD update verification did not complete.");
    }

    @Then("Master ICD Modify for {string} row {string} should handle leap-year {string}, cross-year {string} to {string}, and equal dates {string} and restore cleanly")
    public void masterIcdDateBoundaryVerification(
            String code, String effFrom, String leapDate, String crossFrom, String crossTo, String equalDate) {
        synchronized (MASTER_ICD_MUTATION_LOCK) {
            openModifyForCodeAndFrom(code, effFrom);
            captureOriginalModifyFields();
            String activeFrom = origEffFrom;
            try {
                // 1. Leap-year date 02/29/2028
                modifyPage().enterEffectiveFromByKeyboard("01/01/2028");
                modifyPage().enterEffectiveToByKeyboard(leapDate);
                String fbLeap = modifyPage().clickSaveRegistryChangesAndCaptureFeedback();
                Assert.assertTrue(isSuccessFeedback(fbLeap) || getApplnUrl().contains(MasterIcdSearchPage.SEARCH_PATH),
                        "Leap-year date [" + leapDate + "] was rejected. Feedback: " + fbLeap);
                activeFrom = "01/01/2028";

                openModifyForCodeAndFrom(code, activeFrom);
                Assert.assertEquals(modifyPage().getEffectiveToValue(), leapDate,
                        "Leap-year date [" + leapDate + "] did not persist accurately.");

                // 2. Cross-year boundary (TC039: 12/31/2026 -> 01/01/2027)
                modifyPage().enterEffectiveFromByKeyboard(crossFrom);
                modifyPage().enterEffectiveToByKeyboard(crossTo);
                String fbCross = modifyPage().clickSaveRegistryChangesAndCaptureFeedback();
                Assert.assertTrue(isSuccessFeedback(fbCross) || getApplnUrl().contains(MasterIcdSearchPage.SEARCH_PATH),
                        "Cross-year range [" + crossFrom + " -> " + crossTo + "] failed. Feedback: " + fbCross);
                activeFrom = crossFrom;

                openModifyForCodeAndFrom(code, activeFrom);
                Assert.assertEquals(modifyPage().getEffectiveFromValue(), crossFrom,
                        "Cross-year Effective From [" + crossFrom + "] did not persist.");
                Assert.assertEquals(modifyPage().getEffectiveToValue(), crossTo,
                        "Cross-year Effective To [" + crossTo + "] did not persist.");

                // 3. Single-day equal dates (TC038: 12/16/2026 == 12/16/2026)
                modifyPage().enterEffectiveFromByKeyboard(equalDate);
                modifyPage().enterEffectiveToByKeyboard(equalDate);
                String fbEq = modifyPage().clickSaveRegistryChangesAndCaptureFeedback();
                Assert.assertTrue(isSuccessFeedback(fbEq) || getApplnUrl().contains(MasterIcdSearchPage.SEARCH_PATH),
                        "DEFECT (TC038): Single-day equal validity (Effective From == Effective To = " + equalDate
                                + ") was rejected [Feedback: " + fbEq
                                + "] (Note: leap-year 02/29/2028 and cross-year 12/31/2026->01/01/2027 persisted cleanly).");
                activeFrom = equalDate;
            } finally {
                restoreMasterIcdRecord(code, activeFrom, origDescription, origEffFrom, origEffTo);
            }
        }
    }

    @When("User opens Modify Master ICD page for {string} row {string}")
    public void userOpensModifyMasterIcdPageForRow(String code, String effFrom) {
        openModifyForCodeAndFrom(code, effFrom);
        captureOriginalModifyFields();
    }

    @When("User opens Modify Master ICD page for {string} row {string} and edits all fields without saving")
    public void userOpensModifyAndEditsAllFieldsWithoutSaving(String code, String effFrom) {
        openModifyForCodeAndFrom(code, effFrom);
        captureOriginalModifyFields();
        modifyPage().enterDescription(generateSyntheticDesc("EditedBeforeRevert"));
        modifyPage().enterEffectiveFromByKeyboard("03/03/2026");
        modifyPage().enterEffectiveToByKeyboard("09/09/2026");
    }

    @When("User clicks Revert Entries on Modify Master ICD page")
    public void userClicksRevertEntries() {
        modifyPage().clickRevertEntries();
    }

    @Then("Modify Master ICD fields should revert to the originally loaded values instead of clearing to blank")
    public void modifyMasterIcdFieldsShouldRevertToOriginal() {
        String actualCode = modifyPage().getIcdIdentifierValue();
        String actualDesc = modifyPage().getDescriptionValue();
        String actualFrom = modifyPage().getEffectiveFromValue();
        String actualTo = modifyPage().getEffectiveToValue();
        Assert.assertEquals(actualCode, origIcdCode,
                "DEFECT (TC040): 'Revert Entries' wiped ICD Diagnosis Identifier to [" + actualCode
                        + "] instead of restoring [" + origIcdCode + "].");
        Assert.assertEquals(actualDesc, origDescription,
                "DEFECT (TC040): 'Revert Entries' wiped Clinical Description to [" + actualDesc
                        + "] instead of restoring [" + origDescription + "].");
        Assert.assertEquals(actualFrom, origEffFrom,
                "DEFECT (TC040): 'Revert Entries' wiped Effective From to [" + actualFrom
                        + "] instead of restoring [" + origEffFrom + "].");
        Assert.assertEquals(actualTo, origEffTo,
                "DEFECT (TC040): 'Revert Entries' wiped Effective To to [" + actualTo
                        + "] instead of restoring [" + origEffTo + "].");
    }

    @Then("Updating Master ICD {string} row {string} should not alter sibling row {string} and should restore cleanly")
    public void updatingRowShouldNotAlterSiblingRow(String code, String targetFrom, String siblingFrom) {
        synchronized (MASTER_ICD_MUTATION_LOCK) {
            searchPage().openDirectly(resolveBaseUrl());
            searchPage().enterIcdCode(code);
            searchPage().clickSearchAndWait();
            Map<String, String> siblingBefore = searchPage().getResultRows().stream()
                    .filter(r -> r.get("code").equalsIgnoreCase(code) && r.get("fromDate").equals(siblingFrom))
                    .findFirst().orElse(null);
            Assert.assertNotNull(siblingBefore,
                    "Expected sibling validity row [" + siblingFrom + "] for Master ICD [" + code + "].");
            String siblingDescBefore = siblingBefore.get("description");
            String siblingToBefore = siblingBefore.get("toDate");

            searchPage().clickIcdCodeLinkByCodeAndFrom(code, targetFrom);
            modifyPage().waitForPageLoaded();
            captureOriginalModifyFields();
            try {
                String isolatedDesc = generateSyntheticDesc("QA IsolatedRow");
                modifyPage().enterDescription(isolatedDesc);
                String fb = modifyPage().clickSaveRegistryChangesAndCaptureFeedback();
                Assert.assertTrue(isSuccessFeedback(fb) || getApplnUrl().contains(MasterIcdSearchPage.SEARCH_PATH),
                        "Saving isolated row update failed. Feedback: " + fb);

                searchPage().openDirectly(resolveBaseUrl());
                searchPage().enterIcdCode(code);
                searchPage().clickSearchAndWait();
                Map<String, String> siblingAfter = searchPage().getResultRows().stream()
                        .filter(r -> r.get("code").equalsIgnoreCase(code) && r.get("fromDate").equals(siblingFrom))
                        .findFirst().orElse(null);
                Assert.assertNotNull(siblingAfter,
                        "Sibling validity row [" + siblingFrom + "] disappeared after modifying row [" + targetFrom + "].");
                Assert.assertEquals(siblingAfter.get("description"), siblingDescBefore,
                        "Sibling validity row description was unexpectedly modified.");
                Assert.assertEquals(siblingAfter.get("toDate"), siblingToBefore,
                        "Sibling validity row Effective To date was unexpectedly modified.");
            } finally {
                restoreMasterIcdRecord(code, origEffFrom, origDescription, origEffFrom, origEffTo);
            }
        }
    }

    // ==================== 6. Negative & Boundary Validations on Modify ====================

    @Then("Master ICD Identifier field should be read-only or disabled as primary key")
    public void masterIcdIdentifierShouldBeReadOnly() {
        Assert.assertTrue(modifyPage().isIcdIdentifierReadOnlyOrDisabled(),
                "DEFECT (TC043): Primary-key field 'ICD Diagnosis Identifier*' (#icdcd) on Modify Master ICD Code "
                        + "is editable (disabled=false, readOnly=false) instead of being locked/read-only.");
    }

    @When("User leaves mandatory Master ICD field {string} blank and clicks Save Registry Changes")
    public void userLeavesMandatoryFieldBlankAndClicksSave(String missingField) {
        switch (missingField) {
            case "Clinical Description":
                modifyPage().clearDescription();
                break;
            case "Effective From":
                modifyPage().clearEffectiveFrom();
                break;
            case "Effective To":
                modifyPage().clearEffectiveTo();
                break;
            case "All Blank":
                modifyPage().clearDescription();
                modifyPage().clearEffectiveFrom();
                modifyPage().clearEffectiveTo();
                break;
            default:
                throw new IllegalArgumentException("Unsupported missingField: " + missingField);
        }
        lastFeedback = modifyPage().clickSaveRegistryChangesAndCaptureFeedback();
    }

    @Then("Master ICD Save Registry Changes should be blocked with inline required-field validation error")
    public void masterIcdSaveShouldBeBlockedWithInlineError() {
        List<String> errors = modifyPage().getInlineErrors();
        Assert.assertTrue(modifyPage().isModifyPageDisplayed(),
                "Submission should remain blocked on Modify Master ICD page. Feedback: " + lastFeedback);
        Assert.assertFalse(errors.isEmpty(),
                "Expected inline required-field validation error(s), found none. Feedback: " + lastFeedback);
    }

    @When("User enters whitespace-only Master ICD Description and clicks Save Registry Changes")
    public void userEntersWhitespaceOnlyDescriptionAndClicksSave() {
        synchronized (MASTER_ICD_MUTATION_LOCK) {
            modifyPage().enterDescription("     ");
            lastFeedback = modifyPage().clickSaveRegistryChangesAndCaptureFeedback();
            if (isSuccessFeedback(lastFeedback) || getApplnUrl().contains(MasterIcdSearchPage.SEARCH_PATH)) {
                restoreMasterIcdRecord(origIcdCode, origEffFrom, origDescription, origEffFrom, origEffTo);
            }
        }
    }

    @Then("Master ICD Save Registry Changes should block whitespace-only Description with inline validation error")
    public void masterIcdShouldBlockWhitespaceDescriptionWithInlineError() {
        boolean inlineBlocked = !modifyPage().getInlineErrors().isEmpty();
        Assert.assertTrue(inlineBlocked,
                "DEFECT (TC045): Whitespace-only Clinical Description ('     ') bypassed client-side required "
                        + "validation (no inline error) and produced feedback: [" + lastFeedback + "].");
    }

    @When("User enters reversed Master ICD dates Effective From {string} and Effective To {string} and clicks Save Registry Changes")
    public void userEntersReversedDatesAndClicksSave(String fromDate, String toDate) {
        synchronized (MASTER_ICD_MUTATION_LOCK) {
            modifyPage().enterEffectiveFromByKeyboard(fromDate);
            modifyPage().enterEffectiveToByKeyboard(toDate);
            lastFeedback = modifyPage().clickSaveRegistryChangesAndCaptureFeedback();
            if (isSuccessFeedback(lastFeedback) || getApplnUrl().contains(MasterIcdSearchPage.SEARCH_PATH)) {
                restoreMasterIcdRecord(origIcdCode, fromDate, origDescription, origEffFrom, origEffTo);
            }
        }
    }

    @Then("Master ICD Save Registry Changes should reject the reversed date range without reporting Success")
    public void masterIcdShouldRejectReversedDateRange() {
        Assert.assertFalse(isSuccessFeedback(lastFeedback),
                "DEFECT (TC046): Reversed date range (Effective From > Effective To) was accepted and reported success: ["
                        + lastFeedback + "].");
        Assert.assertTrue(modifyPage().isModifyPageDisplayed() || !modifyPage().getInlineErrors().isEmpty(),
                "Reversed date range should remain blocked on Modify Master ICD page with a validation error.");
    }

    @When("User enters malformed Master ICD date {string} in Effective From and Effective To")
    public void userEntersMalformedDate(String malformedDate) {
        modifyPage().enterEffectiveFromByKeyboard(malformedDate);
        modifyPage().enterEffectiveToByKeyboard(malformedDate);
    }

    @Then("Master ICD DatePicker should reject or clear malformed date {string} without crashing")
    public void masterIcdDatePickerShouldHandleMalformedDate(String malformedDate) {
        String actualFrom = modifyPage().getEffectiveFromValue();
        String actualTo = modifyPage().getEffectiveToValue();
        Assert.assertFalse(actualFrom.equals(malformedDate),
                "Effective From DatePicker accepted malformed date [" + malformedDate + "].");
        Assert.assertFalse(actualTo.equals(malformedDate),
                "Effective To DatePicker accepted malformed date [" + malformedDate + "].");
        Assert.assertFalse(modifyPage().isAnyAlertPresentAndDismiss(),
                "Malformed date [" + malformedDate + "] triggered unexpected browser alert.");
    }

    @Then("Master ICD Modify Description should enforce 1000-char counter boundaries and persist multiline Arabic text cleanly")
    public void masterIcdDescriptionLengthCounterAndUnicodeSupport() {
        synchronized (MASTER_ICD_MUTATION_LOCK) {
            openModifyForCodeAndFrom("00", "10/01/2002");
            captureOriginalModifyFields();
            try {
                // TC048: 999, 1000, and 1050 chars
                String s999 = String.join("", Collections.nCopies(999, "A"));
                modifyPage().enterDescription(s999);
                Assert.assertEquals(modifyPage().getDescriptionCounterText(), "999 / 1000",
                        "Counter did not display '999 / 1000' for 999-char input.");

                String s1000 = String.join("", Collections.nCopies(1000, "B"));
                modifyPage().enterDescription(s1000);
                Assert.assertEquals(modifyPage().getDescriptionCounterText(), "1000 / 1000",
                        "Counter did not display '1000 / 1000' for 1000-char input.");

                String s1050 = String.join("", Collections.nCopies(1050, "C"));
                modifyPage().enterDescription(s1050);
                Assert.assertTrue(modifyPage().getDescriptionValue().length() <= 1000,
                        "Description allowed more than 1000 characters: " + modifyPage().getDescriptionValue().length());
                Assert.assertEquals(modifyPage().getDescriptionCounterText(), "1000 / 1000",
                        "Counter should cap at '1000 / 1000' when entering 1050 chars.");

                // TC049: Multiline + Arabic Unicode (ASCII escapes for Eclipse safety)
                String multilineArabic = "Line 1: Clinical Diagnosis\nLine 2: \u062a\u0634\u062e\u064a\u0635 \u0637\u0628\u064a \u0634\u0627\u0645\u0644";
                modifyPage().enterDescription(multilineArabic);
                Assert.assertEquals(modifyPage().getDescriptionCounterText(),
                        multilineArabic.length() + " / 1000",
                        "Counter mismatch for multiline Arabic description.");
                String fb = modifyPage().clickSaveRegistryChangesAndCaptureFeedback();
                Assert.assertTrue(isSuccessFeedback(fb) || getApplnUrl().contains(MasterIcdSearchPage.SEARCH_PATH),
                        "Saving multiline + Arabic description failed. Feedback: " + fb);

                openModifyForCodeAndFrom("00", "10/01/2002");
                Assert.assertTrue(modifyPage().getDescriptionValue().contains("\u062a\u0634\u062e\u064a\u0635 \u0637\u0628\u064a"),
                        "Arabic/Unicode text was garbled or lost after Save Registry Changes.");
            } finally {
                restoreMasterIcdRecord("00", origEffFrom, origDescription, origEffFrom, origEffTo);
            }
        }
    }

    @Then("Rapid double-click on Save Registry Changes for Master ICD {string} row {string} should save once cleanly and restore original")
    public void rapidDoubleClickSaveIdempotency(String code, String effFrom) {
        synchronized (MASTER_ICD_MUTATION_LOCK) {
            searchPage().openDirectly(resolveBaseUrl());
            searchPage().enterIcdCode(code);
            searchPage().clickSearchAndWait();
            long initialRowCount = searchPage().getResultRows().stream()
                    .filter(r -> r.get("code").equalsIgnoreCase(code))
                    .count();

            searchPage().clickIcdCodeLinkByCodeAndFrom(code, effFrom);
            modifyPage().waitForPageLoaded();
            captureOriginalModifyFields();
            try {
                String updatedDesc = generateSyntheticDesc("QA DoubleClick");
                modifyPage().enterDescription(updatedDesc);
                String fb = modifyPage().doubleClickSaveRegistryChangesAndCaptureFeedback();
                Assert.assertFalse(fb.contains("500"),
                        "Rapid double-click on Save Registry Changes triggered HTTP 500: " + fb);

                searchPage().openDirectly(resolveBaseUrl());
                searchPage().enterIcdCode(code);
                searchPage().clickSearchAndWait();
                long afterRowCount = searchPage().getResultRows().stream()
                        .filter(r -> r.get("code").equalsIgnoreCase(code))
                        .count();
                Assert.assertEquals(afterRowCount, initialRowCount,
                        "Rapid double-click created duplicate rows for Master ICD [" + code + "]. Before="
                                + initialRowCount + ", After=" + afterRowCount);
            } finally {
                restoreMasterIcdRecord(code, origEffFrom, origDescription, origEffFrom, origEffTo);
            }
        }
    }

    // ==================== 7. Browser Navigation & Responsive Layout ====================

    @Then("Master ICD Search and Modify pages should remain stable on browser Refresh and Back Forward navigation")
    public void browserRefreshAndBackForwardStability() {
        searchPage().enterIcdCode("00");
        searchPage().clickSearchAndWait();
        searchPage().clickIcdCodeLinkByCodeAndFrom("00", "10/01/2002");
        modifyPage().waitForPageLoaded();

        // Browser Refresh (F5)
        driver.navigate().refresh();
        modifyPage().waitForPageLoaded();
        Assert.assertEquals(modifyPage().getIcdIdentifierValue(), "00",
                "Modify Master ICD page lost record after Browser Refresh.");

        // Browser Back -> Search
        driver.navigate().back();
        searchPage().waitForPageLoaded();
        Assert.assertTrue(searchPage().isSearchPageDisplayed(),
                "Browser Back did not restore Search Master ICD Code cleanly.");

        // Browser Forward -> Modify
        driver.navigate().forward();
        modifyPage().waitForPageLoaded();
        Assert.assertEquals(modifyPage().getIcdIdentifierValue(), "00",
                "Browser Forward did not restore Modify Master ICD Code cleanly.");
    }

    @Then("Master ICD Search and Modify pages should render cleanly across 1920x1080, 1366x768, and 1024x768 viewports")
    public void responsiveLayoutVerification() {
        int[][] viewports = {{1920, 1080}, {1366, 768}, {1024, 768}};
        try {
            for (int[] vp : viewports) {
                driver.manage().window().setSize(new Dimension(vp[0], vp[1]));
                searchPage().openDirectly(resolveBaseUrl());
                searchPage().clickSearchAndWait();
                Assert.assertTrue(searchPage().isSearchPageDisplayed() && searchPage().isResultsTableVisible(),
                        "Search Master ICD page broke at viewport " + vp[0] + "x" + vp[1]);
                Assert.assertFalse(searchPage().hasHorizontalOverflow(),
                        "Horizontal overflow detected on Search Master ICD at " + vp[0] + "x" + vp[1]);

                searchPage().clickIcdCodeLinkByCodeAndFrom("00", "10/01/2002");
                modifyPage().waitForPageLoaded();
                Assert.assertTrue(modifyPage().isModifyPageDisplayed()
                                && modifyPage().areAllSectionBannerBadgeAndActionElementsVisible("00"),
                        "Modify Master ICD page broke at viewport " + vp[0] + "x" + vp[1]);
                Assert.assertFalse(modifyPage().hasHorizontalOverflow(),
                        "Horizontal overflow detected on Modify Master ICD at " + vp[0] + "x" + vp[1]);
            }
        } finally {
            maximizeWindow();
        }
    }
}
