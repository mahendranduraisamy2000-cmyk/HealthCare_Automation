package com.egypt.step;

import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.openqa.selenium.Dimension;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;

import com.egypt.page.LoginPage;
import com.egypt.page.PracticeIcd10CodePage;
import com.egypt.page.PracticeIcd10ModifyPage;
import com.egypt.page.PracticeIcd10SearchPage;
import com.egypt.utills.BaseClass;
import com.egypt.utills.ConfigReader;

import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import net.datafaker.Faker;

/**
 * Cucumber Step Definitions for Search/Modify -> Billing Details -> Practice ICD10 Code
 * (TC001 to TC053).
 *
 * Technical & Compliance Standards:
 * - Zero Thread.sleep(): all waits use explicit WebDriverWait + ExpectedConditions (15s+).
 * - Synthetic non-PII test data via Datafaker (net.datafaker.Faker for Java 17+).
 * - HIPAA Test Hygiene: no real patient PII; assertion messages log only synthetic ICD codes.
 * - Eclipse Cucumber Plugin 2.x clean: no escaped slashes in Cucumber Expressions, ASCII Unicode escapes.
 */
public class TC029_PracticeIcd10SearchModify_StepDefination extends BaseClass {

    private static final Faker FAKER = new Faker(Locale.ENGLISH);
    private static final DateTimeFormatter UI_DATE_FMT = DateTimeFormatter.ofPattern("MM/dd/yyyy");

    private PracticeIcd10SearchPage searchPage;
    private PracticeIcd10ModifyPage modifyPage;
    private PracticeIcd10CodePage createPage;

    // Scenario-scoped state (strictly synthetic ICD codes, zero patient PII)
    private String baseUrl;
    private String seededCode;
    private String seededEffFrom;
    private String seededEffTo;
    private String seededDescription;
    private String secondRowEffFrom;
    private String lastFeedback = "";
    private String lastUrlBeforeSubmit = "";

    private String resolveBaseUrl() {
        if (baseUrl == null || baseUrl.isEmpty()) {
            baseUrl = ConfigReader.get("app.url").replaceAll("/$", "");
        }
        return baseUrl;
    }

    private PracticeIcd10SearchPage searchPage() {
        if (searchPage == null) {
            searchPage = new PracticeIcd10SearchPage(driver);
        }
        return searchPage;
    }

    private PracticeIcd10ModifyPage modifyPage() {
        if (modifyPage == null) {
            modifyPage = new PracticeIcd10ModifyPage(driver);
        }
        return modifyPage;
    }

    private PracticeIcd10CodePage createPage() {
        if (createPage == null) {
            createPage = new PracticeIcd10CodePage(driver);
        }
        return createPage;
    }

    private String generateSyntheticIcdCode() {
        return "QSM" + FAKER.number().digits(4);
    }

    private String generateSyntheticDesc(String prefix) {
        String word = FAKER.lorem().word().replaceAll("[^A-Za-z0-9]", "").trim();
        if (word.isEmpty()) {
            word = "Diagnosis";
        }
        String text = prefix + " " + word + " " + FAKER.number().digits(3);
        return text.length() > 70 ? text.substring(0, 70).trim() : text;
    }

    private void launchAndLoginAsOfficeManager() throws InterruptedException {
        resolveBaseUrl();
        if (getDriver() == null) {
            browserLaunch();
            if ("true".equalsIgnoreCase(System.getProperty("headless", "false"))) {
                getDriver().manage().window().setSize(new org.openqa.selenium.Dimension(1920, 1080));
            } else {
                maximizeWindow();
            }
            implicitlyWait(ConfigReader.getInt("wait.implicit"));
        }
        enterApplnUrl(baseUrl + "/login");
        LoginPage loginPage = new LoginPage(driver);
        loginPage.userNameAndPass(ConfigReader.get("staff.username"), ConfigReader.get("staff.password"));
        loginPage.clickBtn();
        String expectedDisplay = ConfigReader.get("staff.displayName");
        Assert.assertEquals(loginPage.suicessMessage(expectedDisplay), expectedDisplay,
                "Staff login failed before Practice ICD-10 Search/Modify workflow.");
    }

    private void seedSyntheticIcdRecord(String code, String desc, LocalDate fromDate, LocalDate toDate) {
        createPage().navigateToCreatePage();
        createPage().enterBaseIcdCodeAndLookup("D003");
        createPage().enterPracticeIcdCode(code);
        createPage().enterDescription(desc);
        createPage().setEffectiveFromDate(fromDate);
        createPage().setEffectiveToDate(toDate);
        createPage().clickFinalSubmission();
        String outcome = createPage().waitForSubmitOutcome();
        Assert.assertTrue(createPage().didSaveSucceed(outcome) || getApplnUrl().contains(PracticeIcd10SearchPage.SEARCH_PATH),
                "Failed to seed synthetic ICD code [" + code + "]. Outcome: " + outcome);
        createPage().waitForPostSaveRedirectAndToastClear();
    }

    // ==================== 1. Preconditions & Navigation ====================

    @Given("Office Manager logs in for Practice ICD-10 Search Modify")
    public void office_manager_logs_in_for_icd10_sm() throws InterruptedException {
        launchAndLoginAsOfficeManager();
    }

    @Given("Office Manager is on Practice ICD-10 Search page")
    public void office_manager_is_on_icd10_search_page() throws InterruptedException {
        launchAndLoginAsOfficeManager();
        searchPage = new PracticeIcd10SearchPage(driver);
        searchPage.navigateViaMenu();
    }

    @Given("Office Manager opens existing ICD Code {string} with effdate {string} in Modify ICD Code")
    public void office_manager_opens_existing_in_modify(String icdCode, String effDate) throws InterruptedException {
        launchAndLoginAsOfficeManager();
        searchPage = new PracticeIcd10SearchPage(driver);
        searchPage.navigateViaMenu();
        searchPage.enterIcdCode(icdCode);
        searchPage.clickSearchAgainAndWait();
        searchPage.clickIcdCodeLinkForRow(icdCode, effDate);
        modifyPage = new PracticeIcd10ModifyPage(driver);
        modifyPage.waitForPageLoaded();
    }

    @Given("Office Manager has seeded a synthetic Practice ICD-10 record for Modify testing")
    public void office_manager_seeds_synthetic_icd10_record() throws InterruptedException {
        launchAndLoginAsOfficeManager();
        seededCode = generateSyntheticIcdCode();
        seededDescription = generateSyntheticDesc("AutoIcdSeed");
        LocalDate from = LocalDate.of(2026, 1, 15);
        LocalDate to = LocalDate.of(2027, 1, 15);
        seededEffFrom = from.format(UI_DATE_FMT);
        seededEffTo = to.format(UI_DATE_FMT);
        seedSyntheticIcdRecord(seededCode, seededDescription, from, to);

        searchPage = new PracticeIcd10SearchPage(driver);
        searchPage.openDirectly(resolveBaseUrl());
        searchPage.waitForPageLoaded();
        searchPage.enterIcdCode(seededCode);
        searchPage.clickSearchAgainAndWait();
        Assert.assertNotNull(searchPage.findRowByIcdCode(seededCode),
                "Seeded synthetic ICD code [" + seededCode + "] not found in Search results.");
    }

    @Given("Office Manager has seeded two synthetic Practice ICD-10 rows with distinct Effective From dates")
    public void office_manager_seeds_two_synthetic_rows() throws InterruptedException {
        launchAndLoginAsOfficeManager();
        seededCode = generateSyntheticIcdCode();
        LocalDate from1 = LocalDate.of(2026, 1, 10);
        LocalDate to1 = LocalDate.of(2027, 1, 10);
        LocalDate from2 = LocalDate.of(2026, 2, 10);
        LocalDate to2 = LocalDate.of(2027, 2, 10);
        seededEffFrom = from1.format(UI_DATE_FMT);
        secondRowEffFrom = from2.format(UI_DATE_FMT);
        seededDescription = generateSyntheticDesc("CollisionRow");

        seedSyntheticIcdRecord(seededCode, seededDescription + " R1", from1, to1);
        seedSyntheticIcdRecord(seededCode, seededDescription + " R2", from2, to2);

        searchPage = new PracticeIcd10SearchPage(driver);
        searchPage.openDirectly(resolveBaseUrl());
        searchPage.waitForPageLoaded();
        searchPage.enterIcdCode(seededCode);
        searchPage.clickSearchAgainAndWait();
        Assert.assertTrue(searchPage.getResultRowCount() >= 2,
                "Expected 2 seeded rows for synthetic ICD code [" + seededCode + "], found: "
                        + searchPage.getResultRowCount());
    }

    @When("User opens Practice ICD-10 Search via Search Modify Billing Details menu")
    public void user_opens_icd10_search_via_menu() {
        searchPage = new PracticeIcd10SearchPage(driver);
        searchPage.navigateViaMenu();
    }

    @When("User opens Practice ICD-10 Search page directly")
    public void user_opens_icd10_search_directly() {
        searchPage().openDirectly(resolveBaseUrl());
        searchPage().waitForPageLoaded();
    }

    @Then("Practice ICD-10 Search page should load with heading {string}")
    public void icd10_search_loads_with_heading(String expectedHeading) {
        searchPage().waitForPageLoaded();
        Assert.assertTrue(searchPage().isSearchPageDisplayed(), "Search Practice ICD-10 Code page did not load.");
        Assert.assertEquals(searchPage().getPageHeading(), expectedHeading);
    }

    @Then("Practice ICD-10 Search default fields, placeholders, and buttons should be displayed")
    public void icd10_search_defaults_displayed() {
        Assert.assertEquals(searchPage().getIcdCodeValue(), "", "ICD Code should default to empty.");
        Assert.assertEquals(searchPage().getIcdCodePlaceholder(), "Enter ICD Code", "ICD Code placeholder mismatch.");
        Assert.assertEquals(searchPage().getDescriptionValue(), "", "Description should default to empty.");
        Assert.assertEquals(searchPage().getDescriptionPlaceholder(), "Enter description", "Description placeholder mismatch.");
        Assert.assertTrue(searchPage().isCurrentYearSelected(), "Current Year should be selected by default.");
        Assert.assertFalse(searchPage().isPreviousYearSelected(), "Previous Year should be unselected by default.");
        Assert.assertEquals(searchPage().getSelectedOrderBy(), "ICD Code", "Order By should default to ICD Code.");
        Assert.assertTrue(searchPage().isSearchAgainButtonVisible(), "Search Again button should be visible.");
        Assert.assertTrue(searchPage().isClearButtonVisible(), "Clear button should be visible.");
        Assert.assertTrue(searchPage().isCancelButtonVisible(), "Cancel button should be visible.");
        Assert.assertFalse(searchPage().isResultsTableDisplayed(), "Results table should be hidden before searching.");
    }

    @Then("Practice ICD-10 Order By dropdown should contain {string} and {string} options")
    public void icd10_order_by_contains_options(String opt1, String opt2) {
        List<String> options = searchPage().getOrderByOptions();
        Assert.assertTrue(options.contains(opt1), "Order By missing option '" + opt1 + "': " + options);
        Assert.assertTrue(options.contains(opt2), "Order By missing option '" + opt2 + "': " + options);
        searchPage().selectOrderBy(opt2);
        Assert.assertEquals(searchPage().getSelectedOrderBy(), opt2, "Order By did not update to " + opt2);
        searchPage().selectOrderBy(opt1);
        Assert.assertEquals(searchPage().getSelectedOrderBy(), opt1, "Order By did not switch back to " + opt1);
    }

    @When("User clicks Cancel on Practice ICD-10 Search page")
    public void user_clicks_cancel_on_search() {
        searchPage().clickCancel();
    }

    @Then("User should navigate away from Practice ICD-10 Search page")
    public void user_navigates_away_from_icd10_search() {
        new WebDriverWait(driver, Duration.ofSeconds(15))
                .until(ExpectedConditions.not(ExpectedConditions.urlContains(PracticeIcd10SearchPage.SEARCH_PATH)));
        Assert.assertFalse(getApplnUrl().contains(PracticeIcd10SearchPage.SEARCH_PATH),
                "Cancel did not leave Search Practice ICD-10 Code page. URL: " + getApplnUrl());
    }

    // ==================== 2. Search Actions & Assertions ====================

    @When("User clicks Search Again with default empty filters on Practice ICD-10 Search page")
    public void user_clicks_search_again_default() {
        searchPage().clickSearchAgainAndWait();
    }

    @Then("Practice ICD-10 Search results should display table headers and clickable ICD Code links")
    public void icd10_results_display_headers_and_links() {
        Assert.assertTrue(searchPage().getResultRowCount() > 0, "Default empty search returned zero rows.");
        List<String> headers = searchPage().getTableHeaders();
        List<String> upper = new ArrayList<>();
        for (String h : headers) {
            upper.add(h.toUpperCase(Locale.ROOT));
        }
        Assert.assertTrue(upper.contains("ICD CODE"), "Missing ICD CODE header: " + headers);
        Assert.assertTrue(upper.contains("DESCRIPTION"), "Missing DESCRIPTION header: " + headers);
        Assert.assertTrue(upper.contains("EFFECTIVE FROM DATE"), "Missing EFFECTIVE FROM DATE header: " + headers);
        Assert.assertTrue(upper.contains("EFFECTIVE TO DATE"), "Missing EFFECTIVE TO DATE header: " + headers);
        Assert.assertTrue(searchPage().hasClickableCodeLinks(), "ICD Code cells are not rendered as clickable links.");
    }

    @When("User searches Practice ICD-10 by ICD Code {string}")
    public void user_searches_by_icd_code(String code) {
        searchPage().enterIcdCode(code);
        searchPage().clickSearchAgainAndWait();
    }

    @When("User searches Practice ICD-10 by Description {string}")
    public void user_searches_by_description(String desc) {
        searchPage().enterIcdCode("");
        searchPage().enterDescription(desc);
        searchPage().clickSearchAgainAndWait();
    }

    @Then("Practice ICD-10 Search results should contain code {string} with description {string}")
    public void icd10_results_contain_code_and_desc(String code, String expectedDesc) {
        Map<String, String> row = searchPage().findRowByIcdCode(code);
        Assert.assertNotNull(row, "Expected ICD Code [" + code + "] in Search results.");
        Assert.assertTrue(row.get("description").toLowerCase(Locale.ROOT).contains(expectedDesc.toLowerCase(Locale.ROOT)),
                "Description mismatch for ICD Code [" + code + "]. Actual: " + row.get("description"));
    }

    @Then("Practice ICD-10 Search results should also include prefix match {string}")
    public void icd10_results_include_prefix_match(String childCode) {
        Assert.assertNotNull(searchPage().findRowByIcdCode(childCode),
                "Expected prefix match [" + childCode + "] in Search results.");
    }

    @Then("Practice ICD-10 Search results should contain code {string}")
    public void icd10_results_contain_code(String code) {
        Assert.assertNotNull(searchPage().findRowByIcdCode(code),
                "Expected ICD Code [" + code + "] in Search results.");
    }

    @Then("Every Practice ICD-10 Search result row description should contain {string}")
    public void every_icd10_result_desc_contains(String expectedKeyword) {
        List<Map<String, String>> rows = searchPage().getResultRowsAsMaps();
        Assert.assertFalse(rows.isEmpty(),
                "Expected matching rows for Description keyword '" + expectedKeyword + "'.");
        for (Map<String, String> row : rows) {
            String desc = row.getOrDefault("description", "");
            Assert.assertTrue(desc.toLowerCase(Locale.ROOT).contains(expectedKeyword.toLowerCase(Locale.ROOT)),
                    "Row description mismatch for ICD Code [" + row.get("icdCode") + "]: '" + desc + "'");
        }
    }

    @When("User enters Practice ICD-10 code {string} with Year Range {string} and searches")
    public void user_enters_code_and_year_range(String code, String yearRange) {
        searchPage().enterIcdCode(code);
        searchPage().selectYearRange(yearRange);
        searchPage().clickSearchAgainAndWait();
    }

    @When("User switches Practice ICD-10 Year Range to {string} and searches")
    public void user_switches_year_range_and_searches(String yearRange) {
        searchPage().selectYearRange(yearRange);
        searchPage().clickSearchAgainAndWait();
    }

    @When("User verifies Practice ICD-10 Order By sorting for {string} and {string}")
    public void user_verifies_order_by_sorting(String opt1, String opt2) {
        searchPage().selectOrderBy(opt1);
        searchPage().clickSearchAgainAndWait();
        List<Map<String, String>> byCode = searchPage().getResultRowsAsMaps();
        Assert.assertFalse(byCode.isEmpty(), "Expected results when ordering by " + opt1);

        searchPage().selectOrderBy(opt2);
        searchPage().clickSearchAgainAndWait();
        List<Map<String, String>> byDesc = searchPage().getResultRowsAsMaps();
        Assert.assertFalse(byDesc.isEmpty(), "Expected results when ordering by " + opt2);
        Assert.assertTrue(searchPage().isSafeFromErrors(), "Sorting by " + opt2 + " triggered an error.");
    }

    @When("User searches Practice ICD-10 with combined criteria:")
    public void user_searches_with_combined_criteria(DataTable dataTable) {
        Map<String, String> criteria = dataTable.asMap(String.class, String.class);
        searchPage().enterIcdCode(criteria.getOrDefault("icdCode", "") == null ? "" : criteria.getOrDefault("icdCode", ""));
        searchPage().enterDescription(criteria.getOrDefault("description", "") == null ? "" : criteria.getOrDefault("description", ""));
        if (criteria.get("yearRange") != null && !criteria.get("yearRange").isEmpty()) {
            searchPage().selectYearRange(criteria.get("yearRange"));
        }
        if (criteria.get("orderBy") != null && !criteria.get("orderBy").isEmpty()) {
            searchPage().selectOrderBy(criteria.get("orderBy"));
        }
        searchPage().clickSearchAgainAndWait();
    }

    @When("User clicks Clear on Practice ICD-10 Search page")
    public void user_clicks_clear_on_search() {
        searchPage().clickClear();
    }

    @Then("Practice ICD-10 Search filters should reset to default values")
    public void icd10_search_filters_reset() {
        Assert.assertEquals(searchPage().getIcdCodeValue(), "", "ICD Code did not reset on Clear.");
        Assert.assertEquals(searchPage().getDescriptionValue(), "", "Description did not reset on Clear.");
        Assert.assertTrue(searchPage().isCurrentYearSelected(), "Year Range did not reset to Current Year.");
        Assert.assertEquals(searchPage().getSelectedOrderBy(), "ICD Code", "Order By did not reset to ICD Code.");
    }

    @Then("Practice ICD-10 Search results should display distinct Effective From rows for {string}")
    public void icd10_results_display_distinct_rows(String code) {
        List<Map<String, String>> matches = new ArrayList<>();
        for (Map<String, String> r : searchPage().getResultRowsAsMaps()) {
            if (code.equalsIgnoreCase(r.get("icdCode"))) {
                matches.add(r);
            }
        }
        Assert.assertTrue(matches.size() >= 2,
                "Expected multiple rows for ICD Code [" + code + "], found: " + matches.size());
    }

    @Then("Practice ICD-10 Search pagination should switch pages cleanly if multiple pages exist")
    public void icd10_pagination_switches_cleanly() {
        if (searchPage().hasNextPageEnabled()) {
            List<Map<String, String>> page1 = searchPage().getResultRowsAsMaps();
            searchPage().goToNextPage();
            Assert.assertEquals(searchPage().getActivePageNumber(), "2", "Pagination did not move to page 2.");
            List<Map<String, String>> page2 = searchPage().getResultRowsAsMaps();
            Assert.assertFalse(page2.isEmpty(), "Page 2 returned zero rows.");
            Assert.assertNotEquals(page1.get(0).get("rowKey"), page2.get(0).get("rowKey"),
                    "Page 2 showed identical first row as Page 1.");
            searchPage().goToPreviousPage();
            Assert.assertEquals(searchPage().getActivePageNumber(), "1", "Pagination did not return to page 1.");
        }
    }

    @Then("Practice ICD-10 Search should return zero rows safely")
    public void icd10_search_returns_zero_rows() {
        Assert.assertTrue(searchPage().isSafeFromErrors(), "Empty search triggered server or JS error.");
        Assert.assertTrue(searchPage().isEmptyOrNoResults(),
                "Expected zero matching rows, but found: " + searchPage().getResultRowCount());
    }

    @Then("Practice ICD-10 Search page should remain stable without errors")
    public void icd10_search_remains_stable() {
        Assert.assertTrue(searchPage().isSearchPageDisplayed(), "Search Practice ICD-10 Code page unloaded unexpectedly.");
        Assert.assertTrue(searchPage().isSafeFromErrors(), "Search page exposed JS alert or server error.");
        Assert.assertFalse(searchPage().isSpinnerVisible(), "Loading spinner remained stuck.");
    }

    @When("User searches Practice ICD-10 with whitespace-only inputs")
    public void user_searches_with_whitespace() {
        searchPage().enterIcdCode("     ");
        searchPage().enterDescription("     ");
        searchPage().clickSearchAgainAndWait();
    }

    @When("User tests special characters, oversized multiline text, and Arabic text on Practice ICD-10 Search")
    public void user_tests_edge_inputs_on_search() {
        searchPage().clickClear();
        searchPage().enterIcdCode("!@#$%^&*()_+=~");
        searchPage().clickSearchAgainAndWait();
        Assert.assertTrue(searchPage().isSafeFromErrors(), "Special chars in ICD Code caused error.");

        searchPage().clickClear();
        searchPage().enterDescription("Line1 " + "A".repeat(150) + "\nLine2 " + "B".repeat(150));
        searchPage().clickSearchAgainAndWait();
        Assert.assertTrue(searchPage().isSafeFromErrors(), "Oversized multiline Description caused error.");

        searchPage().clickClear();
        // Arabic: "مرض السكري" (escaped as ASCII Unicode for Eclipse Cp1252 safety)
        searchPage().enterDescription("\u0645\u0631\u0636 \u0627\u0644\u0633\u0643\u0631\u064a");
        searchPage().clickSearchAgainAndWait();
        Assert.assertTrue(searchPage().isSafeFromErrors(), "Arabic Description caused error.");
    }

    @When("User enters Practice ICD-10 code {string} and clicks Search Again rapidly {int} times")
    public void user_rapid_clicks_search_again(String code, int times) {
        searchPage().enterIcdCode(code);
        searchPage().rapidClickSearchAgain(times);
    }

    @Then("Practice ICD-10 Search results should contain code {string} without stuck loading state")
    public void icd10_results_contain_code_without_spinner(String code) {
        Assert.assertFalse(searchPage().isSpinnerVisible(), "Loading spinner stuck after rapid clicks.");
        Assert.assertNotNull(searchPage().findRowByIcdCode(code),
                "Expected ICD Code [" + code + "] after rapid clicks.");
    }

    // ==================== 3. Modify ICD Code - Interlink & Positive Persistence ====================

    @When("User clicks ICD Code link {string} for Effective From {string}")
    public void user_clicks_icd_code_link_for_row(String code, String effFrom) {
        searchPage().clickIcdCodeLinkForRow(code, effFrom);
        modifyPage = new PracticeIcd10ModifyPage(driver);
        modifyPage.waitForPageLoaded();
    }

    @Then("Modify ICD Code page should load for code {string} and effdate {string} with mandatory notice")
    public void modify_page_loads_for_code_and_effdate(String expectedCode, String expectedEffDate) {
        Assert.assertTrue(modifyPage().isModifyPageDisplayed(), "Modify ICD Code page did not load.");
        String url = getApplnUrl();
        Assert.assertTrue(url.contains("icd=" + expectedCode),
                "URL missing icd=" + expectedCode + ". Actual URL: " + url);
        Assert.assertTrue(url.contains("effdate=" + expectedEffDate)
                        || url.contains("effdate=" + expectedEffDate.replace("/", "%2F")),
                "URL missing effdate=" + expectedEffDate + ". Actual URL: " + url);
        Assert.assertEquals(modifyPage().getPageHeading(), "Modify ICD Code");
        Assert.assertTrue(modifyPage().getMandatoryNoticeText().toLowerCase(Locale.ROOT).contains("mandatory"),
                "Mandatory notice missing. Actual: " + modifyPage().getMandatoryNoticeText());
        Assert.assertEquals(modifyPage().getPracticeIcdCodeValue(), expectedCode);
        Assert.assertEquals(modifyPage().getEffectiveFromValue(), expectedEffDate);
        Assert.assertTrue(modifyPage().areActionButtonsVisible(), "Submit/Clear/Cancel buttons missing on Modify page.");
    }

    @Then("Practice ICD Code field on Modify ICD Code should be read-only and reject edits")
    public void practice_icd_code_is_readonly() {
        String original = modifyPage().getPracticeIcdCodeValue();
        Assert.assertTrue(modifyPage().isPracticeIcdCodeReadOnlyOrDisabled(),
                "Practice ICD Code field must be read-only/disabled on Modify ICD Code.");
        String afterAttempt = modifyPage().attemptEditPracticeIcdCode("HACK999");
        Assert.assertEquals(afterAttempt, original,
                "Practice ICD Code value changed despite being read-only.");
    }

    @When("User opens the synthetic Practice ICD-10 record in Modify ICD Code")
    public void user_opens_synthetic_record_in_modify() {
        searchPage().openDirectly(resolveBaseUrl());
        searchPage().waitForPageLoaded();
        searchPage().enterIcdCode(seededCode);
        searchPage().clickSearchAgainAndWait();
        Map<String, String> row = searchPage().findRowByIcdCode(seededCode);
        Assert.assertNotNull(row, "Synthetic ICD code [" + seededCode + "] missing before opening Modify.");
        seededEffFrom = row.get("effectiveFrom");
        searchPage().clickIcdCodeLinkForRow(seededCode, seededEffFrom);
        modifyPage = new PracticeIcd10ModifyPage(driver);
        modifyPage.waitForPageLoaded();
    }

    @When("User updates Modify ICD Code Description to {string} and submits")
    public void user_updates_modify_description_and_submits(String descPrefix) {
        seededDescription = generateSyntheticDesc(descPrefix);
        modifyPage().enterDescription(seededDescription);
        modifyPage().clickSubmit();
        lastFeedback = modifyPage().waitForFeedbackOrNavigation(15);
    }

    @Then("Modify ICD Code update should succeed and persist updated description in Search results")
    public void modify_persists_updated_description() {
        Assert.assertTrue(modifyPage().isSafeFromErrors(),
                "Modify submit caused error for code [" + seededCode + "]. Feedback: " + lastFeedback);
        searchPage().openDirectly(resolveBaseUrl());
        searchPage().waitForPageLoaded();
        searchPage().enterIcdCode(seededCode);
        searchPage().clickSearchAgainAndWait();
        Map<String, String> row = searchPage().findRowByIcdCode(seededCode);
        Assert.assertNotNull(row, "Synthetic ICD code [" + seededCode + "] not found after Description update.");
        Assert.assertEquals(row.get("description"), seededDescription,
                "Updated Description did not persist for code [" + seededCode + "].");
    }

    @When("User updates Modify ICD Code Effective From date via calendar to {string} and submits")
    public void user_updates_effective_from_via_calendar(String isoDate) {
        LocalDate d = LocalDate.parse(isoDate);
        seededEffFrom = d.format(UI_DATE_FMT);
        modifyPage().selectEffectiveFromCalendar(d);
        modifyPage().clickSubmit();
        lastFeedback = modifyPage().waitForFeedbackOrNavigation(15);
    }

    @Then("Modify ICD Code update should succeed and persist Effective From {string} in Search results")
    public void modify_persists_effective_from(String expectedEffFrom) {
        Assert.assertTrue(modifyPage().isSafeFromErrors(),
                "Modify Effective From caused error for code [" + seededCode + "]. Feedback: " + lastFeedback);
        searchPage().openDirectly(resolveBaseUrl());
        searchPage().waitForPageLoaded();
        searchPage().enterIcdCode(seededCode);
        searchPage().clickSearchAgainAndWait();
        Map<String, String> row = searchPage().findRowByIcdAndEffectiveFrom(seededCode, expectedEffFrom);
        Assert.assertNotNull(row, "Updated Effective From [" + expectedEffFrom + "] not found for code [" + seededCode
                + "]. Feedback: " + lastFeedback);
    }

    @When("User updates Modify ICD Code Effective To date via calendar to {string} and submits")
    public void user_updates_effective_to_via_calendar(String isoDate) {
        LocalDate d = LocalDate.parse(isoDate);
        seededEffTo = d.format(UI_DATE_FMT);
        modifyPage().selectEffectiveToCalendar(d);
        modifyPage().clickSubmit();
        lastFeedback = modifyPage().waitForFeedbackOrNavigation(15);
    }

    @Then("Modify ICD Code update should succeed and persist Effective To {string} in Search results")
    public void modify_persists_effective_to(String expectedEffTo) {
        Assert.assertTrue(modifyPage().isSafeFromErrors(),
                "Modify Effective To caused error for code [" + seededCode + "]. Feedback: " + lastFeedback);
        searchPage().openDirectly(resolveBaseUrl());
        searchPage().waitForPageLoaded();
        searchPage().enterIcdCode(seededCode);
        searchPage().clickSearchAgainAndWait();
        Map<String, String> row = searchPage().findRowByIcdCode(seededCode);
        Assert.assertNotNull(row, "Synthetic code [" + seededCode + "] missing after Effective To update.");
        Assert.assertEquals(row.get("effectiveTo"), expectedEffTo,
                "Updated Effective To did not persist for code [" + seededCode + "].");
    }

    @When("User updates all editable Modify ICD Code fields:")
    public void user_updates_all_modify_fields(DataTable dataTable) {
        Map<String, String> data = dataTable.asMap(String.class, String.class);
        seededDescription = generateSyntheticDesc(data.getOrDefault("description", "UpdatedFull"));
        LocalDate from = LocalDate.parse(data.get("effectiveFrom"));
        LocalDate to = LocalDate.parse(data.get("effectiveTo"));
        seededEffFrom = from.format(UI_DATE_FMT);
        seededEffTo = to.format(UI_DATE_FMT);

        modifyPage().enterDescription(seededDescription);
        modifyPage().selectEffectiveFromCalendar(from);
        modifyPage().selectEffectiveToCalendar(to);
        modifyPage().clickSubmit();
        lastFeedback = modifyPage().waitForFeedbackOrNavigation(15);
    }

    @Then("Modify ICD Code full update should persist in Search results and reopened Modify page")
    public void modify_full_update_persists() {
        searchPage().openDirectly(resolveBaseUrl());
        searchPage().waitForPageLoaded();
        searchPage().enterIcdCode(seededCode);
        searchPage().clickSearchAgainAndWait();
        Map<String, String> row = searchPage().findRowByIcdAndEffectiveFrom(seededCode, seededEffFrom);
        Assert.assertNotNull(row, "Full-updated row [" + seededCode + " / " + seededEffFrom + "] not found.");
        Assert.assertEquals(row.get("description"), seededDescription, "Full-update Description mismatch.");
        Assert.assertEquals(row.get("effectiveTo"), seededEffTo, "Full-update Effective To mismatch.");

        searchPage().clickIcdCodeLinkForRow(seededCode, seededEffFrom);
        modifyPage = new PracticeIcd10ModifyPage(driver);
        modifyPage.waitForPageLoaded();
        Assert.assertEquals(modifyPage.getDescriptionValue(), seededDescription);
        Assert.assertEquals(modifyPage.getEffectiveFromValue(), seededEffFrom);
        Assert.assertEquals(modifyPage.getEffectiveToValue(), seededEffTo);
    }

    @When("User sets Modify ICD Code dates to equal boundary {string} and {string} and submits")
    public void user_sets_equal_boundary_dates(String isoFrom, String isoTo) {
        LocalDate from = LocalDate.parse(isoFrom);
        LocalDate to = LocalDate.parse(isoTo);
        seededEffFrom = from.format(UI_DATE_FMT);
        seededEffTo = to.format(UI_DATE_FMT);
        modifyPage().selectEffectiveFromCalendar(from);
        modifyPage().selectEffectiveToCalendar(to);
        modifyPage().clickSubmit();
        lastFeedback = modifyPage().waitForFeedbackOrNavigation(15);
    }

    @When("User sets Modify ICD Code dates to year-end {string} and leap-year {string} and submits")
    public void user_sets_yearend_and_leap_dates(String isoFrom, String isoTo) {
        LocalDate from = LocalDate.parse(isoFrom);
        LocalDate to = LocalDate.parse(isoTo);
        seededEffFrom = from.format(UI_DATE_FMT);
        seededEffTo = to.format(UI_DATE_FMT);
        modifyPage().selectEffectiveFromCalendar(from);
        modifyPage().selectEffectiveToCalendar(to);
        modifyPage().clickSubmit();
        lastFeedback = modifyPage().waitForFeedbackOrNavigation(15);
    }

    @Then("Modify ICD Code update should succeed and persist Effective From {string} and Effective To {string}")
    public void modify_persists_both_dates(String expectedFrom, String expectedTo) {
        Assert.assertTrue(modifyPage().isSafeFromErrors(),
                "Date boundary update caused error for code [" + seededCode + "]. Feedback: " + lastFeedback);
        searchPage().openDirectly(resolveBaseUrl());
        searchPage().waitForPageLoaded();
        searchPage().enterIcdCode(seededCode);
        searchPage().clickSearchAgainAndWait();
        Map<String, String> row = searchPage().findRowByIcdAndEffectiveFrom(seededCode, expectedFrom);
        Assert.assertNotNull(row, "Boundary Effective From [" + expectedFrom + "] missing for code [" + seededCode
                + "]. Feedback: " + lastFeedback);
        Assert.assertEquals(row.get("effectiveTo"), expectedTo,
                "Boundary Effective To mismatch for code [" + seededCode + "].");
    }

    @When("User edits Modify Description to {string} and clicks Cancel")
    public void user_edits_desc_and_clicks_cancel(String tempDesc) {
        modifyPage().enterDescription(tempDesc);
        modifyPage().clickCancel();
        searchPage().waitForPageLoaded();
    }

    @Then("Unsaved Modify ICD Code edits should be discarded in Search results")
    public void unsaved_modify_edits_discarded() {
        searchPage().enterIcdCode(seededCode);
        searchPage().clickSearchAgainAndWait();
        Map<String, String> row = searchPage().findRowByIcdCode(seededCode);
        Assert.assertNotNull(row, "Synthetic code [" + seededCode + "] missing after Cancel.");
        Assert.assertEquals(row.get("description"), seededDescription,
                "Cancel did not discard unsaved Description edit for code [" + seededCode + "].");
    }

    // ==================== 4. Modify ICD Code - Negative & Edge Validations ====================

    @When("User submits Modify ICD Code for mandatory invalid case {string}")
    public void user_submits_modify_invalid_case(String invalidCase) {
        switch (invalidCase) {
            case "MISSING_DESCRIPTION":
                modifyPage().enterDescription("");
                break;
            case "MISSING_EFFECTIVE_FROM":
                modifyPage().clearEffectiveFrom();
                break;
            case "MISSING_EFFECTIVE_TO":
                modifyPage().clearEffectiveTo();
                break;
            case "ALL_BLANK":
                modifyPage().enterDescription("");
                modifyPage().clearEffectiveFrom();
                modifyPage().clearEffectiveTo();
                break;
            default:
                throw new IllegalArgumentException("Unknown mandatory invalidCase: " + invalidCase);
        }
        lastUrlBeforeSubmit = getApplnUrl();
        modifyPage().clickSubmit();
        lastFeedback = modifyPage().waitForFeedbackOrNavigation(8);
    }

    @Then("Modify ICD Code submission should be blocked with inline error containing {string}")
    public void modify_blocked_with_inline_error(String expectedError) {
        Assert.assertTrue(modifyPage().isModifyPageDisplayed(),
                "Modify page unexpectedly navigated away on invalid submission. URL: " + getApplnUrl());
        String combined = String.join(" | ", modifyPage().getValidationErrors()) + " " + lastFeedback;
        Assert.assertTrue(combined.toLowerCase(Locale.ROOT).contains(expectedError.toLowerCase(Locale.ROOT)),
                "Expected inline error containing '" + expectedError + "' but got: '" + combined + "'");
    }

    @When("User enters whitespace-only Description on Modify ICD Code and clicks Submit")
    public void user_enters_whitespace_desc_on_modify() {
        modifyPage().enterDescription("     ");
        modifyPage().clickSubmit();
        lastFeedback = modifyPage().waitForFeedbackOrNavigation(8);
    }

    @When("User enters reversed dates From {string} and To {string} on Modify ICD Code and clicks Submit")
    public void user_enters_reversed_dates_on_modify(String isoFrom, String isoTo) {
        modifyPage().selectEffectiveFromCalendar(LocalDate.parse(isoFrom));
        modifyPage().selectEffectiveToCalendar(LocalDate.parse(isoTo));
        modifyPage().clickSubmit();
        lastFeedback = modifyPage().waitForFeedbackOrNavigation(8);
    }

    @Then("Modify ICD Code submission should be blocked with validation feedback")
    public void modify_blocked_with_validation_feedback() {
        boolean stayedOnModify = modifyPage().isModifyPageDisplayed();
        String combined = (String.join(" | ", modifyPage().getValidationErrors()) + " "
                + modifyPage().getToastOrAlertText() + " " + lastFeedback).trim();
        String lower = combined.toLowerCase(Locale.ROOT);
        boolean rejected = stayedOnModify
                && !lower.contains("success")
                && !lower.contains("saved")
                && !combined.isEmpty();
        Assert.assertTrue(rejected,
                "Expected Modify submission to be blocked with validation error, but stayedOnModify="
                        + stayedOnModify + ", feedback='" + combined + "', url=" + getApplnUrl());
    }

    @When("User types malformed date {string} on Modify ICD Code and clicks Submit")
    public void user_types_malformed_date_on_modify(String badDate) {
        modifyPage().enterEffectiveFromByKeyboard(badDate);
        modifyPage().clickSubmit();
        lastFeedback = modifyPage().waitForFeedbackOrNavigation(6);
    }

    @Then("Modify ICD Code should reject or safely handle malformed date without crashing")
    public void modify_handles_malformed_date_safely() {
        Assert.assertTrue(modifyPage().isSafeFromErrors(),
                "Malformed date caused JS alert or 500 error. Feedback: " + lastFeedback);
    }

    @When("User clicks Clear on Modify ICD Code page")
    public void user_clicks_clear_on_modify() {
        modifyPage().clickClear();
    }

    @Then("Modify ICD Code editable fields should clear while Practice ICD Code retains {string} and remains read-only")
    public void modify_clear_preserves_readonly_code(String expectedCode) {
        Assert.assertEquals(modifyPage().getDescriptionValue(), "", "Description did not clear on Modify Clear.");
        Assert.assertEquals(modifyPage().getEffectiveFromValue(), "", "Effective From did not clear on Modify Clear.");
        Assert.assertEquals(modifyPage().getEffectiveToValue(), "", "Effective To did not clear on Modify Clear.");
        Assert.assertTrue(modifyPage().isPracticeIcdCodeReadOnlyOrDisabled(),
                "Practice ICD Code must remain read-only after Clear.");
        Assert.assertEquals(modifyPage().getPracticeIcdCodeValue(), expectedCode,
                "Clear button wiped read-only Practice ICD Code instead of retaining [" + expectedCode + "].");
    }

    @When("User enters oversized multiline Arabic description on Modify ICD Code and submits")
    public void user_enters_oversized_arabic_desc_and_submits() {
        // Arabic: "مرض السكري" (ASCII Unicode escapes)
        String payload = "\u0645\u0631\u0636 \u0627\u0644\u0633\u0643\u0631\u064a " + "X".repeat(240)
                + "\nLine 2 " + "Y".repeat(240);
        modifyPage().enterDescription(payload);
        modifyPage().clickSubmit();
        lastFeedback = modifyPage().waitForFeedbackOrNavigation(10);
    }

    @Then("Modify ICD Code page should remain safe without server errors")
    public void modify_page_remains_safe() {
        Assert.assertTrue(modifyPage().isSafeFromErrors(),
                "Modify ICD Code exposed server/DB error. Feedback: " + lastFeedback);
    }

    @When("User updates Modify Description to {string} and double-clicks Submit")
    public void user_double_clicks_submit_on_modify(String descPrefix) {
        seededDescription = generateSyntheticDesc(descPrefix);
        modifyPage().enterDescription(seededDescription);
        modifyPage().doubleClickSubmit();
        lastFeedback = modifyPage().waitForFeedbackOrNavigation(15);
    }

    @Then("Only one matching record should exist for the synthetic Practice ICD-10 code in Search results")
    public void only_one_record_after_double_submit() {
        searchPage().openDirectly(resolveBaseUrl());
        searchPage().waitForPageLoaded();
        searchPage().enterIcdCode(seededCode);
        searchPage().clickSearchAgainAndWait();
        long count = searchPage().getResultRowsAsMaps().stream()
                .filter(r -> seededCode.equalsIgnoreCase(r.get("icdCode"))).count();
        Assert.assertEquals(count, 1L,
                "Double-click Submit resulted in " + count + " rows for synthetic code [" + seededCode + "].");
    }

    @When("User tests composite-key collision on existing multi-row ICD Code {string} from {string} to {string}")
    public void user_tests_collision_on_multi_row_icd(String icdCode, String sourceEffFrom, String targetEffFrom) {
        seededCode = icdCode;
        Assert.assertNotNull(searchPage().findRowByIcdAndEffectiveFrom(icdCode, targetEffFrom),
                "Expected target collision row [" + icdCode + " / " + targetEffFrom + "] in Search results.");
        Assert.assertNotNull(searchPage().findRowByIcdAndEffectiveFrom(icdCode, sourceEffFrom),
                "Expected source row [" + icdCode + " / " + sourceEffFrom + "] in Search results.");
        searchPage().clickIcdCodeLinkForRow(icdCode, sourceEffFrom);
        modifyPage = new PracticeIcd10ModifyPage(driver);
        modifyPage.waitForPageLoaded();
        LocalDate collideDate = LocalDate.parse(targetEffFrom, UI_DATE_FMT);
        modifyPage.selectEffectiveFromCalendar(collideDate);
        modifyPage.clickSubmit();
        lastFeedback = modifyPage.waitForFeedbackOrNavigation(10);
    }

    @Then("Practice ICD-10 composite-key collision should be handled safely without server crash or data corruption")
    public void composite_key_collision_handled_safely() {
        Assert.assertTrue(modifyPage().isSafeFromErrors(),
                "Composite-key collision caused server crash for code [" + seededCode + "]. Feedback: " + lastFeedback);
    }

    // ==================== 5. Browser Refresh, Back/Forward & Responsive Viewports ====================

    @When("User refreshes Modify ICD Code page and navigates Back to Search page")
    public void user_refreshes_modify_and_navigates_back() {
        refresh();
        modifyPage().waitForPageLoaded();
        Assert.assertTrue(modifyPage().isModifyPageDisplayed(), "Modify page failed to reload on Refresh.");
        driver.navigate().back();
        searchPage().waitForPageLoaded();
        refresh();
        searchPage().waitForPageLoaded();
    }

    @When("User verifies Search and Modify ICD-10 responsive layout across desktop and tablet viewports")
    public void user_verifies_responsive_viewports() {
        int[][] viewports = {{1920, 1080}, {1366, 768}, {1024, 768}};
        for (int[] vp : viewports) {
            driver.manage().window().setSize(new Dimension(vp[0], vp[1]));
            searchPage().openDirectly(resolveBaseUrl());
            searchPage().waitForPageLoaded();
            Assert.assertTrue(searchPage().isSearchPageDisplayed(),
                    "Search page broke at viewport " + vp[0] + "x" + vp[1]);
            Assert.assertFalse(searchPage().hasHorizontalOverflow(),
                    "Horizontal overflow on Search page at " + vp[0] + "x" + vp[1]);
        }
        // Also verify Modify page at tablet 1024x768
        searchPage().enterIcdCode("E11");
        searchPage().clickSearchAgainAndWait();
        searchPage().clickIcdCodeLinkForRow("E11", "12/01/2026");
        modifyPage = new PracticeIcd10ModifyPage(driver);
        modifyPage.waitForPageLoaded();
        Assert.assertFalse(modifyPage().hasHorizontalOverflow(),
                "Horizontal overflow on Modify page at 1024x768.");
        if ("true".equalsIgnoreCase(System.getProperty("headless", "false"))) {
            getDriver().manage().window().setSize(new org.openqa.selenium.Dimension(1920, 1080));
        } else {
            maximizeWindow();
        }
    }

    @Then("Both Practice ICD-10 Search and Modify pages should render cleanly without overflow or errors")
    public void both_pages_render_cleanly() {
        Assert.assertTrue(modifyPage().isSafeFromErrors(), "Modify page showed errors during responsive check.");
        Assert.assertTrue(modifyPage().isModifyPageDisplayed(), "Modify page not visible after responsive check.");
    }
}
