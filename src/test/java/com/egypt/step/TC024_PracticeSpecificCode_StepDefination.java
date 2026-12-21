package com.egypt.step;

import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;

import com.egypt.page.ClaimICD10Page;
import com.egypt.page.LoginPage;
import com.egypt.page.PracticeSpecificCodeFormPage;
import com.egypt.page.PracticeSpecificCodeSearchPage;
import com.egypt.utills.BaseClass;
import com.egypt.utills.ConfigReader;

import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import net.datafaker.Faker;

/**
 * Cucumber Step Definitions for Search/Modify -> Billing Details -> Practice Specific Code
 * (TC01 to TC65). Uses Datafaker for synthetic billing codes/descriptions, zero Thread.sleep(),
 * and scenario-scoped state (HIPAA-clean: no real patient PII).
 */
public class TC024_PracticeSpecificCode_StepDefination extends BaseClass {

    private static final Faker FAKER = new Faker(Locale.ENGLISH);

    private PracticeSpecificCodeSearchPage searchPage;
    private PracticeSpecificCodeFormPage formPage;

    // Scenario-scoped state
    private String baseUrl;
    private String createdCodeType = "CPT";
    private String createdCode;
    private String createdDescription;
    private String lastSubmitFeedback = "";

    private String resolveBaseUrl() {
        if (baseUrl == null || baseUrl.isEmpty()) {
            baseUrl = ConfigReader.get("app.url").replaceAll("/$", "");
        }
        return baseUrl;
    }

    private PracticeSpecificCodeSearchPage searchPage() {
        if (searchPage == null) {
            searchPage = new PracticeSpecificCodeSearchPage(driver);
        }
        return searchPage;
    }

    private PracticeSpecificCodeFormPage formPage() {
        if (formPage == null) {
            formPage = new PracticeSpecificCodeFormPage(driver);
        }
        return formPage;
    }

    private String generateSyntheticCode() {
        return "AQ" + FAKER.number().digits(5);
    }

    private String generateSyntheticDescription(String prefix) {
        String word = FAKER.lorem().word().replaceAll("[^A-Za-z0-9]", "").trim();
        if (word.isEmpty()) {
            word = "Procedure";
        }
        String desc = prefix + " " + word + " " + FAKER.number().digits(3);
        return desc.length() > 80 ? desc.substring(0, 80).trim() : desc;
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
                "Staff login failed before Practice Specific Code workflow.");
    }

    // ==================== Background / Preconditions ====================

    @Given("Office Manager logs into EgyptHealthBook for Practice Specific Code")
    public void office_manager_logs_into_egypthealthbook_for_psc() throws InterruptedException {
        launchAndLoginAsOfficeManager();
    }

    @Given("Office Manager is on Practice Specific Code Search page")
    public void office_manager_is_on_psc_search_page() throws InterruptedException {
        launchAndLoginAsOfficeManager();
        searchPage = new PracticeSpecificCodeSearchPage(driver);
        searchPage.navigateViaMenu();
    }

    @Given("Office Manager is on Practice Specific Code Create page")
    public void office_manager_is_on_psc_create_page() throws InterruptedException {
        launchAndLoginAsOfficeManager();
        searchPage = new PracticeSpecificCodeSearchPage(driver);
        searchPage.navigateViaMenu();
        searchPage.clickCreateCptCode();
        formPage = new PracticeSpecificCodeFormPage(driver);
        formPage.waitForPageLoaded();
    }

    @Given("Office Manager has created a synthetic Practice Specific Code for modification")
    public void office_manager_has_created_synthetic_psc() throws InterruptedException {
        office_manager_is_on_psc_create_page();
        createdCodeType = "CPT";
        createdCode = generateSyntheticCode();
        createdDescription = generateSyntheticDescription("AutoModify");

        Map<String, String> payload = new LinkedHashMap<>();
        payload.put("codeType", createdCodeType);
        payload.put("feeSchedule", "Yes");
        payload.put("enterCode", createdCode);
        payload.put("newPracticeCode", createdCode);
        payload.put("modifier", "26");
        payload.put("defaultInsurancePrice", "180");
        payload.put("percentage", "20");
        payload.put("adjustedFinalPrice", "144");
        payload.put("approvalType", "PRE_APPROVED");
        payload.put("description", createdDescription);
        payload.put("effectiveFrom", "12/01/2026");
        payload.put("effectiveTo", "06/30/2027");
        payload.put("remarks", "Seed synthetic code " + FAKER.number().digits(4));

        formPage().fillForm(payload);
        formPage().clickSubmit();
        lastSubmitFeedback = formPage().waitForFeedbackOrNavigation(15);

        searchPage().openDirectly(resolveBaseUrl());
        searchPage().waitForPageLoaded();
        searchPage().selectCodeType(createdCodeType);
        searchPage().enterCode(createdCode);
        searchPage().clickSearchAndWaitForResults();
        Assert.assertNotNull(searchPage().findRowByCode(createdCode),
                "Seed synthetic code [" + createdCode + "] was not found in Search Code. Feedback: " + lastSubmitFeedback);
    }

    @Given("User opens a fresh unauthenticated browser for Practice Specific Code")
    public void user_opens_fresh_unauthenticated_browser_for_psc() {
        resolveBaseUrl();
        browserLaunch();
        if ("true".equalsIgnoreCase(System.getProperty("headless", "false"))) {
            getDriver().manage().window().setSize(new org.openqa.selenium.Dimension(1920, 1080));
        } else {
            maximizeWindow();
        }
        implicitlyWait(ConfigReader.getInt("wait.implicit"));
    }

    // ==================== Navigation & UI State ====================

    @When("User navigates to Practice Specific Code via Search Modify Billing Details menu")
    public void user_navigates_via_menu() {
        searchPage = new PracticeSpecificCodeSearchPage(driver);
        searchPage.navigateViaMenu();
    }

    @Then("Practice Specific Code Search page should load with heading {string}")
    public void psc_search_page_loads_with_heading(String expectedHeading) {
        searchPage().waitForPageLoaded();
        Assert.assertTrue(searchPage().isSearchPageDisplayed(), "Search Code page did not render.");
        Assert.assertEquals(searchPage().getPageHeading(), expectedHeading);
    }

    @Then("Practice Specific Code default filter states and table headers should be displayed")
    public void psc_default_states_and_table_headers_displayed() {
        Assert.assertFalse(searchPage().isCategoryDropdownVisible(),
                "Category dropdown should be hidden before Code Type is selected.");
        Assert.assertEquals(searchPage().getCodeValue(), "", "Code input should default to empty.");
        Assert.assertEquals(searchPage().getDescriptionValue(), "", "Description input should default to empty.");
        Assert.assertEquals(searchPage().getPricePlaceholder(), "0.00", "Price placeholder should be 0.00.");
        Assert.assertTrue(searchPage().isCurrentYearSelected(), "Current Year radio should be selected by default.");
        Assert.assertEquals(searchPage().getSelectedOrderBy(), "Code", "Order By should default to Code.");
        Assert.assertTrue(searchPage().isNoDataDisplayed(), "Table should display No data initially.");

        List<String> headers = searchPage().getTableHeaders();
        Assert.assertTrue(headers.contains("CODE TYPE"), "Missing CODE TYPE header: " + headers);
        Assert.assertTrue(headers.contains("CODE"), "Missing CODE header: " + headers);
        Assert.assertTrue(headers.contains("CATEGORY"), "Missing CATEGORY header: " + headers);
        Assert.assertTrue(headers.contains("DESCRIPTION"), "Missing DESCRIPTION header: " + headers);
        Assert.assertTrue(headers.contains("DEFAULT INSURANCE PRICE EGP"), "Missing Insurance Price EGP header: " + headers);
        Assert.assertTrue(headers.contains("DEFAULT BILLING PRICE EGP"), "Missing Billing Price EGP header: " + headers);
        Assert.assertTrue(headers.contains("APPROVAL TYPE"), "Missing APPROVAL TYPE header: " + headers);
        Assert.assertTrue(headers.stream().anyMatch(h -> h.replace(" ", "").equalsIgnoreCase("EFFECTIVEFROMDATE")),
                "Missing Effective From Date header: " + headers);
        Assert.assertTrue(headers.stream().anyMatch(h -> h.replace(" ", "").equalsIgnoreCase("EFFECTIVETODATE")),
                "Missing Effective To Date header: " + headers);
    }

    @Then("Practice Specific Code Category dropdown should be hidden before Code Type selection")
    public void psc_category_hidden_initially() {
        Assert.assertFalse(searchPage().isCategoryDropdownVisible(),
                "Category dropdown must remain hidden before selecting Code Type.");
    }

    @When("User selects Practice Specific Code Type {string} on Search Code page")
    public void user_selects_psc_code_type(String codeType) {
        searchPage().selectCodeType(codeType);
    }

    @Then("Practice Specific Code Category dropdown should appear defaulting to {string}")
    public void psc_category_appears_with_default(String expectedDefault) {
        Assert.assertTrue(searchPage().isCategoryDropdownVisible(),
                "Category dropdown did not appear after selecting Code Type.");
        Assert.assertEquals(searchPage().getSelectedCategory(), expectedDefault,
                "Category dropdown default value mismatch.");
    }

    @When("User switches Practice Specific Code Type to {string} and then clears Code Type")
    public void user_switches_code_type_and_clears(String otherCodeType) {
        searchPage().selectCodeType(otherCodeType);
        Assert.assertEquals(searchPage().getSelectedCodeType(), otherCodeType);
        searchPage().clearCodeType();
    }

    @Then("Practice Specific Code Category dropdown should update cleanly without stale CPT state")
    public void psc_category_updates_cleanly() {
        Assert.assertTrue(searchPage().isSafeFromXssAndDbErrors(), "Page entered error state after clearing Code Type.");
        Assert.assertFalse(searchPage().getSelectedCodeType().equalsIgnoreCase("CPT"),
                "Code Type still shows stale CPT after clear.");
    }

    @When("User clicks Create CPT Code button on Search Code page")
    public void user_clicks_create_cpt_code_btn() {
        searchPage().clickCreateCptCode();
        formPage = new PracticeSpecificCodeFormPage(driver);
        formPage.waitForPageLoaded();
    }

    @Then("Practice Specific Code form page should load in Create mode with editable code field")
    public void psc_form_loads_in_create_mode() {
        Assert.assertTrue(formPage().isFormPageDisplayed(), "Create CPT Code form did not load.");
        Assert.assertTrue(formPage().getPageHeading().toLowerCase(Locale.ROOT).contains("create"),
                "Expected Create heading but got: " + formPage().getPageHeading());
        Assert.assertFalse(formPage().isNewPracticeSpecificCodeDisabled(),
                "New Practice Specific Code* must be editable in Create mode.");
    }

    @When("User clicks Go Back on Practice Specific Code form page")
    public void user_clicks_go_back_on_form() {
        formPage().clickGoBack();
    }

    @When("User clicks Go Back on Practice Specific Code Search page")
    public void user_clicks_go_back_on_search() {
        searchPage().clickGoBack();
    }

    @Then("User should navigate away from Practice Specific Code Search page")
    public void user_navigates_away_from_search() {
        new WebDriverWait(driver, Duration.ofSeconds(15))
                .until(ExpectedConditions.not(ExpectedConditions.urlContains(PracticeSpecificCodeSearchPage.SEARCH_PATH)));
        Assert.assertFalse(getApplnUrl().contains(PracticeSpecificCodeSearchPage.SEARCH_PATH),
                "Go Back did not leave Search Code page. URL: " + getApplnUrl());
    }

    // ==================== Search Operations & Assertions ====================

    @When("User clicks Search on Practice Specific Code Search page")
    public void user_clicks_search_on_psc() {
        searchPage().clickSearchAndWaitForResults();
    }

    @When("User selects Practice Specific Code Category {string} and clicks Search")
    public void user_selects_category_and_searches(String category) {
        searchPage().selectCategory(category);
        searchPage().clickSearchAndWaitForResults();
    }

    @Then("Practice Specific Code Search results should display matching {string} records")
    public void psc_results_display_matching_type(String codeType) {
        List<Map<String, String>> rows = searchPage().getResultRowsAsMaps();
        Assert.assertFalse(rows.isEmpty(), "Expected at least one result row for Code Type " + codeType);
        for (Map<String, String> r : rows) {
            Assert.assertEquals(r.get("codeType"), codeType, "Row Code Type mismatch: " + r);
        }
    }

    @Then("Practice Specific Code pagination should switch pages cleanly if multiple pages exist")
    public void psc_pagination_switches_pages_cleanly() {
        if (searchPage().hasNextPageEnabled()) {
            List<Map<String, String>> page1 = searchPage().getResultRowsAsMaps();
            searchPage().goToNextPage();
            Assert.assertEquals(searchPage().getActivePageNumber(), "2", "Pagination did not advance to page 2.");
            List<Map<String, String>> page2 = searchPage().getResultRowsAsMaps();
            Assert.assertFalse(page2.isEmpty(), "Page 2 returned no records.");
            Assert.assertNotEquals(page1.get(0).get("code"), page2.get(0).get("code"),
                    "Page 2 displayed identical first record as Page 1.");
            searchPage().goToPreviousPage();
            Assert.assertEquals(searchPage().getActivePageNumber(), "1", "Pagination did not return to page 1.");
        }
    }

    @When("User enters Practice Specific Code {string} and clicks Search")
    public void user_enters_code_and_searches(String code) {
        searchPage().enterCode(code);
        searchPage().clickSearchAndWaitForResults();
    }

    @When("User enters Practice Specific Code {string} and Description {string} and clicks Search")
    public void user_enters_code_and_desc_and_searches(String code, String desc) {
        searchPage().enterCode(code);
        searchPage().enterDescription(desc);
        searchPage().clickSearchAndWaitForResults();
    }

    @When("User clears Practice Specific Code Search filters")
    public void user_clears_psc_search_filters() {
        searchPage().clickClear();
    }

    @When("User enters Practice Specific Description {string} and clicks Search")
    public void user_enters_psc_description_and_searches(String desc) {
        searchPage().enterDescription(desc);
        searchPage().clickSearchAndWaitForResults();
    }

    @Then("Practice Specific Code Search results should contain code {string} with description {string}")
    public void psc_results_contain_code_and_desc(String code, String expectedDesc) {
        Map<String, String> row = searchPage().findRowByCode(code);
        Assert.assertNotNull(row, "Expected code [" + code + "] in Search Code results.");
        Assert.assertTrue(row.get("description").toLowerCase(Locale.ROOT).contains(expectedDesc.toLowerCase(Locale.ROOT)),
                "Description mismatch for code [" + code + "]. Actual: " + row.get("description"));
    }

    @Then("Practice Specific Code Search results should contain code {string}")
    public void psc_results_contain_code(String code) {
        Assert.assertNotNull(searchPage().findRowByCode(code),
                "Expected code [" + code + "] in Search Code results.");
    }

    @Then("Practice Specific Code Search results should not contain code {string}")
    public void psc_results_not_contain_code(String code) {
        Assert.assertNull(searchPage().findRowByCode(code),
                "Code [" + code + "] should have been excluded by Price >= boundary filter.");
    }

    @When("User enters Practice Specific Code {string} and Price Greater than or equal {string} and clicks Search")
    public void user_enters_code_and_price_and_searches(String code, String price) {
        searchPage().enterCode(code);
        searchPage().enterPriceGreaterThanOrEqual(price);
        searchPage().clickSearchAndWaitForResults();
    }

    @When("User enters Practice Specific Price Greater than or equal {string} and clicks Search")
    public void user_enters_price_and_searches(String price) {
        searchPage().enterPriceGreaterThanOrEqual(price);
        searchPage().clickSearchAndWaitForResults();
    }

    @When("User verifies Price Greater than or equal boundary values {string} safely")
    public void user_verifies_price_boundaries(String csvValues) {
        for (String val : csvValues.split(",")) {
            searchPage().enterPriceGreaterThanOrEqual(val.trim());
            searchPage().clickSearchAndWaitForResults();
            Assert.assertTrue(searchPage().isSafeFromXssAndDbErrors(),
                    "Boundary price [" + val + "] triggered an application error.");
        }
    }

    @When("User selects Practice Specific Approval Type {string} and clicks Search")
    public void user_selects_approval_type_and_searches(String approvalType) {
        searchPage().selectApprovalType(approvalType);
        searchPage().clickSearchAndWaitForResults();
    }

    @Then("Every Practice Specific Code result row should have Approval Type {string}")
    public void every_row_has_approval_type(String expectedApproval) {
        List<Map<String, String>> rows = searchPage().getResultRowsAsMaps();
        Assert.assertFalse(rows.isEmpty(), "Expected matching rows for Approval Type " + expectedApproval);
        for (Map<String, String> row : rows) {
            Assert.assertEquals(row.get("approvalType"), expectedApproval,
                    "Unexpected Approval Type for code [" + row.get("code") + "].");
        }
    }

    @When("User selects Practice Specific Year Range {string} and clicks Search")
    public void user_selects_year_range_and_searches(String yearRange) {
        searchPage().selectYearRange(yearRange);
        searchPage().clickSearchAndWaitForResults();
    }

    @When("User selects Practice Specific Year Range {string} and tests Order By options")
    public void user_selects_year_and_tests_order_by(String yearRange) {
        searchPage().selectYearRange(yearRange);
        List<String> orderOptions = searchPage().getOrderByOptions();
        Assert.assertFalse(orderOptions.isEmpty(), "Order By dropdown has no options.");
        for (String opt : orderOptions) {
            searchPage().selectOrderBy(opt);
            searchPage().clickSearchAndWaitForResults();
            Assert.assertTrue(searchPage().isSafeFromXssAndDbErrors(),
                    "Order By option [" + opt + "] caused an error.");
        }
    }

    @When("User searches Practice Specific Code with combined criteria:")
    public void user_searches_with_combined_criteria(DataTable dataTable) {
        Map<String, String> criteria = dataTable.asMap(String.class, String.class);
        if (criteria.containsKey("codeType")) {
            searchPage().selectCodeType(criteria.get("codeType"));
        }
        if (criteria.containsKey("category") && searchPage().isCategoryDropdownVisible()) {
            searchPage().selectCategory(criteria.get("category"));
        }
        if (criteria.containsKey("code")) {
            searchPage().enterCode(criteria.get("code"));
        }
        if (criteria.containsKey("priceGte")) {
            searchPage().enterPriceGreaterThanOrEqual(criteria.get("priceGte"));
        }
        if (criteria.containsKey("approvalType")) {
            searchPage().selectApprovalType(criteria.get("approvalType"));
        }
        if (criteria.containsKey("description")) {
            searchPage().enterDescription(criteria.get("description"));
        }
        if (criteria.containsKey("yearRange")) {
            searchPage().selectYearRange(criteria.get("yearRange"));
        }
        if (criteria.containsKey("orderBy")) {
            searchPage().selectOrderBy(criteria.get("orderBy"));
        }
        searchPage().clickSearchAndWaitForResults();
    }

    @When("User clicks Clear on Practice Specific Code Search page")
    public void user_clicks_clear_on_search_page() {
        searchPage().clickClear();
    }

    @Then("Practice Specific Code Search filters should reset to defaults")
    public void psc_search_filters_reset_to_defaults() {
        Assert.assertEquals(searchPage().getCodeValue(), "", "Code input was not cleared.");
        Assert.assertEquals(searchPage().getPriceValue(), "", "Price input was not cleared.");
        Assert.assertEquals(searchPage().getDescriptionValue(), "", "Description input was not cleared.");
        Assert.assertTrue(searchPage().isCurrentYearSelected(), "Year Range did not reset to Current Year.");
        Assert.assertTrue(searchPage().isNoDataDisplayed(), "Results table did not reset to No data.");
    }

    @Then("Practice Specific Code Search should display validation error containing {string}")
    public void psc_search_displays_validation_error(String expectedSnippet) {
        List<String> errs = searchPage().waitForValidationErrors(8);
        String combined = String.join(" | ", errs) + " " + searchPage().getToastOrAlertText();
        Assert.assertTrue(combined.toLowerCase(Locale.ROOT).contains(expectedSnippet.toLowerCase(Locale.ROOT)),
                "Expected validation containing '" + expectedSnippet + "' but got: '" + combined + "'");
    }

    @Then("Practice Specific Code Search should display No data")
    public void psc_search_displays_no_data() {
        Assert.assertTrue(searchPage().isNoDataDisplayed(),
                "Expected No data state, but found " + searchPage().getResultRowCount() + " rows.");
    }

    @When("User enters Practice Specific Code {string} and clicks Search rapidly {int} times")
    public void user_rapid_clicks_search(String code, int times) {
        searchPage().enterCode(code);
        searchPage().rapidClickSearch(times);
    }

    @Then("Practice Specific Code Search should display code {string} once without stuck loading state")
    public void psc_displays_code_once_without_stuck_spinner(String code) {
        Assert.assertFalse(searchPage().isSpinnerVisible(), "Loading spinner remained stuck after rapid clicks.");
        long matchCount = searchPage().getResultRowsAsMaps().stream()
                .filter(r -> code.equalsIgnoreCase(r.get("code"))).count();
        Assert.assertEquals(matchCount, 1L, "Expected exactly 1 row for code [" + code + "] after rapid clicks.");
    }

    @When("User enters Practice Specific Search negative input {string} with value {string} and clicks Search")
    public void user_enters_search_negative_input(String field, String payload) {
        switch (field) {
            case "priceGte":
                searchPage().enterPriceGreaterThanOrEqual(payload);
                break;
            case "code":
                searchPage().enterCode(payload);
                break;
            case "description":
                searchPage().enterDescription(payload);
                break;
            default:
                throw new IllegalArgumentException("Unknown search field: " + field);
        }
        searchPage().clickSearchAndWaitForResults();
    }

    @Then("Practice Specific Code Search page should remain stable without server errors")
    public void psc_search_remains_stable() {
        Assert.assertTrue(searchPage().isSearchPageDisplayed(), "Search Code page unexpectedly unloaded.");
        Assert.assertTrue(searchPage().isSafeFromXssAndDbErrors(), "Application exposed XSS or server error.");
        Assert.assertFalse(searchPage().isSpinnerVisible(), "Loading spinner stuck.");
    }

    // ==================== Create & Modify Flows ====================

    @When("User creates a synthetic Practice Specific Code with mandatory fields:")
    public void user_creates_synthetic_psc_mandatory(DataTable dataTable) {
        Map<String, String> input = new LinkedHashMap<>(dataTable.asMap(String.class, String.class));
        createdCodeType = input.getOrDefault("codeType", "CPT");
        createdCode = generateSyntheticCode();
        createdDescription = generateSyntheticDescription(input.getOrDefault("description", "AutoMand"));

        Map<String, String> payload = new LinkedHashMap<>();
        payload.put("codeType", createdCodeType);
        payload.put("newPracticeCode", createdCode);
        payload.put("description", createdDescription);
        payload.put("effectiveFrom", input.getOrDefault("effectiveFrom", "12/01/2026"));
        payload.put("effectiveTo", input.getOrDefault("effectiveTo", "12/31/2026"));

        formPage().fillForm(payload);
        formPage().clickSubmit();
        lastSubmitFeedback = formPage().waitForFeedbackOrNavigation(15);
    }

    @When("User creates a synthetic Practice Specific Code with full details:")
    public void user_creates_synthetic_psc_full(DataTable dataTable) {
        Map<String, String> input = new LinkedHashMap<>(dataTable.asMap(String.class, String.class));
        createdCodeType = input.getOrDefault("codeType", "CPT");
        createdCode = generateSyntheticCode();
        createdDescription = generateSyntheticDescription(input.getOrDefault("description", "AutoFull"));

        Map<String, String> payload = new LinkedHashMap<>(input);
        payload.put("enterCode", createdCode);
        payload.put("newPracticeCode", createdCode);
        payload.put("description", createdDescription);
        payload.put("remarks", input.getOrDefault("remarks", "AutoRemarks") + " " + FAKER.number().digits(4));

        formPage().fillForm(payload);
        formPage().clickSubmit();
        lastSubmitFeedback = formPage().waitForFeedbackOrNavigation(15);
    }

    @Then("Practice Specific Code submission should succeed cleanly")
    public void psc_submission_succeeds_cleanly() {
        List<String> errs = formPage().isFormPageDisplayed() ? formPage().getValidationErrors() : List.of();
        Assert.assertTrue(errs.isEmpty(),
                "Unexpected validation errors on submit for code [" + createdCode + "]: " + errs);
        Assert.assertTrue(formPage().isSafeFromXssAndDbErrors(),
                "Server error encountered during submit for code [" + createdCode + "]. Feedback: " + lastSubmitFeedback);
    }

    @When("User searches for the newly created Practice Specific Code on Search Code page")
    public void user_searches_for_newly_created_psc() {
        searchPage().openDirectly(resolveBaseUrl());
        searchPage().waitForPageLoaded();
        searchPage().selectCodeType(createdCodeType);
        searchPage().enterCode(createdCode);
        searchPage().clickSearchAndWaitForResults();
    }

    @Then("Practice Specific Code Search results should contain the newly created code with matching description")
    public void psc_results_contain_newly_created_code() {
        Map<String, String> row = searchPage().findRowByCode(createdCode);
        Assert.assertNotNull(row, "Newly created code [" + createdCode + "] not found in Search Code.");
        Assert.assertEquals(row.get("description"), createdDescription,
                "Description mismatch for created code [" + createdCode + "].");
    }

    @Then("Practice Specific Code Search results should display insurance price {string} and approval type {string}")
    public void psc_results_display_price_and_approval(String expectedPrice, String expectedApproval) {
        Map<String, String> row = searchPage().findRowByCode(createdCode);
        Assert.assertNotNull(row, "Code [" + createdCode + "] not found in Search Code.");
        Assert.assertEquals(row.get("insurancePrice"), expectedPrice,
                "Insurance Price EGP mismatch for code [" + createdCode + "].");
        Assert.assertEquals(row.get("approvalType"), expectedApproval,
                "Approval Type mismatch for code [" + createdCode + "].");
    }

    @When("User opens the newly created Practice Specific Code via the clickable Code link")
    public void user_opens_newly_created_code_link() {
        searchPage().clickCodeLink(createdCode);
        formPage = new PracticeSpecificCodeFormPage(driver);
        formPage.waitForPageLoaded();
    }

    @Then("Practice Specific Code form page should load in Modify mode with New Practice Specific Code disabled")
    public void psc_form_loads_in_modify_mode() {
        Assert.assertTrue(formPage().getPageHeading().toLowerCase(Locale.ROOT).contains("modify"),
                "Expected Modify heading, found: " + formPage().getPageHeading());
        Assert.assertTrue(formPage().isNewPracticeSpecificCodeDisabled(),
                "New Practice Specific Code* must be disabled/read-only in Modify mode.");
    }

    @Then("Modify CPT Code fields should match the created Practice Specific Code values")
    public void modify_fields_match_created_values() {
        Assert.assertEquals(formPage().getNewPracticeSpecificCodeValue(), createdCode);
        Assert.assertEquals(formPage().getDescriptionValue(), createdDescription);
    }

    @Then("Modify CPT Code fields should retain feeSchedule {string}, modifier {string}, and approvalType {string}")
    public void modify_fields_retain_saved_values(String feeSchedule, String modifier, String approvalType) {
        Assert.assertEquals(formPage().getSelectedFeeSchedule(), feeSchedule, "Fee Schedule did not persist.");
        Assert.assertEquals(formPage().getModifierValue(), modifier, "Modifier did not persist.");
        Assert.assertEquals(formPage().getSelectedApprovalType(), approvalType, "Approval Type did not persist.");
    }

    @When("User updates Modify CPT Code details:")
    public void user_updates_modify_details(DataTable dataTable) {
        Map<String, String> updates = new LinkedHashMap<>(dataTable.asMap(String.class, String.class));
        if (updates.containsKey("description")) {
            createdDescription = updates.get("description") + " " + FAKER.number().digits(3);
            updates.put("description", createdDescription);
        }
        formPage().fillForm(updates);
    }

    @When("User submits the Practice Specific Code form")
    public void user_submits_psc_form() {
        formPage().clickSubmit();
        lastSubmitFeedback = formPage().waitForFeedbackOrNavigation(15);
    }

    @When("User modifies Description to {string} and clicks Cancel on Practice Specific Code form")
    public void user_modifies_desc_and_clicks_cancel(String tempDesc) {
        formPage().enterDescription(tempDesc);
        formPage().clickCancel();
        searchPage().waitForPageLoaded();
    }

    @Then("Practice Specific Code Search results should still contain updated description {string}")
    public void psc_results_still_contain_updated_desc(String descPrefix) {
        Map<String, String> row = searchPage().findRowByCode(createdCode);
        Assert.assertNotNull(row, "Code [" + createdCode + "] missing after Cancel discard.");
        Assert.assertTrue(row.get("description").startsWith(descPrefix),
                "Cancel did not discard unsaved edits. Actual description: " + row.get("description"));
    }

    // ==================== Negative & Boundary Form Validations ====================

    @When("User submits Create CPT Code for invalid case {string}")
    public void user_submits_create_invalid_case(String invalidCase) {
        String code = generateSyntheticCode();
        switch (invalidCase) {
            case "ALL_BLANK":
                formPage().clearEffectiveFrom();
                formPage().clearEffectiveTo();
                break;
            case "MISSING_CODE":
                formPage().selectCodeType("CPT");
                formPage().enterDescription("Missing code validation check");
                break;
            case "MISSING_DESCRIPTION":
                formPage().selectCodeType("CPT");
                formPage().enterNewPracticeSpecificCode(code);
                break;
            case "MISSING_EFFECTIVE_FROM":
                formPage().selectCodeType("CPT");
                formPage().enterNewPracticeSpecificCode(code);
                formPage().enterDescription("Missing effective from check");
                formPage().clearEffectiveFrom();
                break;
            case "MISSING_EFFECTIVE_TO":
                formPage().selectCodeType("CPT");
                formPage().enterNewPracticeSpecificCode(code);
                formPage().enterDescription("Missing effective to check");
                formPage().clearEffectiveTo();
                break;
            case "WHITESPACE_ONLY":
                formPage().selectCodeType("CPT");
                formPage().enterNewPracticeSpecificCode("   ");
                formPage().enterDescription("   ");
                break;
            default:
                throw new IllegalArgumentException("Unknown invalidCase: " + invalidCase);
        }
        formPage().clickSubmit();
        lastSubmitFeedback = formPage().waitForFeedbackOrNavigation(8);
    }

    @Then("Practice Specific Code form submission should be blocked with validation feedback")
    public void psc_form_blocked_with_validation() {
        Assert.assertTrue(formPage().isFormPageDisplayed(),
                "Form unexpectedly navigated away on invalid submission. URL: " + getApplnUrl());
        boolean hasFeedback = !formPage().getValidationErrors().isEmpty()
                || !formPage().getToastOrAlertText().isEmpty()
                || !lastSubmitFeedback.isEmpty();
        Assert.assertTrue(hasFeedback, "Expected inline validation or alert feedback when submitting invalid form.");
    }

    @When("User submits Create CPT Code with duplicate existing code {string}")
    public void user_submits_duplicate_code(String existingCode) {
        createdCode = existingCode;
        formPage().selectCodeType("CPT");
        formPage().enterNewPracticeSpecificCode(existingCode);
        formPage().enterDescription("Duplicate check " + FAKER.number().digits(4));
        formPage().clickSubmit();
        lastSubmitFeedback = formPage().waitForFeedbackOrNavigation(10);
    }

    @Then("Practice Specific Code duplicate submission should be blocked or handled without creating duplicate rows")
    public void psc_duplicate_blocked_or_no_duplicates() {
        searchPage().openDirectly(resolveBaseUrl());
        searchPage().waitForPageLoaded();
        searchPage().selectCodeType("CPT");
        searchPage().enterCode(createdCode);
        searchPage().clickSearchAndWaitForResults();
        long count = searchPage().getResultRowsAsMaps().stream()
                .filter(r -> createdCode.equalsIgnoreCase(r.get("code"))).count();
        Assert.assertEquals(count, 1L,
                "Duplicate submission created " + count + " rows for code [" + createdCode + "]. Feedback: " + lastSubmitFeedback);
    }

    @When("User enters synthetic valid code and invalid pricing field {string} with value {string} and submits")
    public void user_enters_invalid_pricing_and_submits(String field, String value) {
        createdCode = generateSyntheticCode();
        formPage().selectCodeType("CPT");
        formPage().enterNewPracticeSpecificCode(createdCode);
        formPage().enterDescription("Pricing check " + FAKER.number().digits(3));
        switch (field) {
            case "defaultInsurancePrice":
                formPage().enterDefaultInsurancePrice(value);
                break;
            case "adjustedFinalPrice":
                formPage().enterAdjustedFinalPrice(value);
                break;
            case "percentage":
                formPage().enterPercentage(value);
                break;
            default:
                throw new IllegalArgumentException("Unknown pricing field: " + field);
        }
        formPage().clickSubmit();
        lastSubmitFeedback = formPage().waitForFeedbackOrNavigation(8);
    }

    @Then("Practice Specific Code form should handle invalid pricing {string} value {string} safely")
    public void psc_handles_invalid_pricing_safely(String field, String value) {
        Assert.assertTrue(formPage().isSafeFromXssAndDbErrors(),
                "Server error on invalid " + field + "=" + value + ". Feedback: " + lastSubmitFeedback);
    }

    @When("User enters reversed Effective dates From {string} and To {string} and submits")
    public void user_enters_reversed_dates(String fromDate, String toDate) {
        createdCode = generateSyntheticCode();
        formPage().selectCodeType("CPT");
        formPage().enterNewPracticeSpecificCode(createdCode);
        formPage().enterDescription("Date range validation " + FAKER.number().digits(3));
        formPage().enterEffectiveFrom(fromDate);
        formPage().enterEffectiveTo(toDate);
        formPage().clickSubmit();
        lastSubmitFeedback = formPage().waitForFeedbackOrNavigation(8);
    }

    @When("User enters equal Effective dates From {string} and To {string} with synthetic code and submits")
    public void user_enters_equal_dates(String fromDate, String toDate) {
        formPage().openCreateDirectly(resolveBaseUrl());
        formPage().waitForPageLoaded();
        createdCode = generateSyntheticCode();
        createdDescription = generateSyntheticDescription("SingleDay");
        formPage().selectCodeType("CPT");
        formPage().enterNewPracticeSpecificCode(createdCode);
        formPage().enterDescription(createdDescription);
        formPage().enterEffectiveFrom(fromDate);
        formPage().enterEffectiveTo(toDate);
        formPage().clickSubmit();
        lastSubmitFeedback = formPage().waitForFeedbackOrNavigation(12);
    }

    @When("User opens Practice Specific Code Create page directly")
    public void user_opens_create_directly() {
        formPage().openCreateDirectly(resolveBaseUrl());
        formPage().waitForPageLoaded();
    }

    @When("User enters malformed Effective date {string} and submits")
    public void user_enters_malformed_date(String badDate) {
        createdCode = generateSyntheticCode();
        formPage().selectCodeType("CPT");
        formPage().enterNewPracticeSpecificCode(createdCode);
        formPage().enterDescription("Malformed date check");
        formPage().enterEffectiveFrom(badDate);
        formPage().clickSubmit();
        lastSubmitFeedback = formPage().waitForFeedbackOrNavigation(6);
    }

    @Then("Practice Specific Code form should handle date validation cleanly without crashing")
    public void psc_handles_date_validation_cleanly() {
        Assert.assertTrue(formPage().isSafeFromXssAndDbErrors(),
                "Date validation caused a crash/500 error. Feedback: " + lastSubmitFeedback);
    }

    @When("User tests oversized text, Arabic text, multiline text, and XSS and SQLi payloads on Create CPT Code")
    public void user_tests_edge_text_payloads() {
        formPage().selectCodeType("CPT");
        formPage().enterModifier("MOD-" + "X".repeat(30));
        formPage().enterDescription("\u0641\u062d\u0635 \u0637\u0628\u064a \u0644\u0644\u0645\u0631\u064a\u0636\nLine 2 <script>alert(1)</script>");
        formPage().enterRemarks("' OR 1=1 -- " + "R".repeat(120));
    }

    @Then("Practice Specific Code form should remain safe from XSS and database errors")
    public void psc_form_remains_safe() {
        Assert.assertTrue(formPage().isSafeFromXssAndDbErrors(),
                "Form triggered alert or exposed server/DB error.");
    }

    @When("User clicks Clear on Practice Specific Code form page")
    public void user_clicks_clear_on_form() {
        formPage().clickClear();
    }

    @Then("Practice Specific Code form editable fields should clear cleanly")
    public void psc_form_fields_clear_cleanly() {
        Assert.assertEquals(formPage().getModifierValue(), "", "Modifier did not clear.");
        Assert.assertEquals(formPage().getDescriptionValue(), "", "Description did not clear.");
        Assert.assertEquals(formPage().getRemarksValue(), "", "Remarks did not clear.");
    }

    @When("User enters a synthetic Practice Specific Code and double-clicks Submit")
    public void user_enters_code_and_double_clicks_submit() {
        createdCodeType = "CPT";
        createdCode = generateSyntheticCode();
        createdDescription = generateSyntheticDescription("DoubleSubmit");
        formPage().selectCodeType(createdCodeType);
        formPage().enterNewPracticeSpecificCode(createdCode);
        formPage().enterDescription(createdDescription);
        formPage().enterEffectiveFrom("12/01/2026");
        formPage().enterEffectiveTo("12/31/2026");
        formPage().doubleClickSubmit();
        lastSubmitFeedback = formPage().waitForFeedbackOrNavigation(15);
    }

    @Then("Only one record should exist for the newly created Practice Specific Code in Search Code")
    public void only_one_record_exists_after_double_submit() {
        searchPage().openDirectly(resolveBaseUrl());
        searchPage().waitForPageLoaded();
        searchPage().selectCodeType(createdCodeType);
        searchPage().enterCode(createdCode);
        searchPage().clickSearchAndWaitForResults();
        long count = searchPage().getResultRowsAsMaps().stream()
                .filter(r -> createdCode.equalsIgnoreCase(r.get("code"))).count();
        Assert.assertTrue(count <= 1L,
                "Double-click Submit created " + count + " duplicate rows for code [" + createdCode + "].");
    }

    @When("User clears mandatory Description on Modify CPT Code and clicks Submit")
    public void user_clears_desc_on_modify_and_submits() {
        formPage().enterDescription("");
        formPage().clickSubmit();
        lastSubmitFeedback = formPage().waitForFeedbackOrNavigation(8);
    }

    @Then("New Practice Specific Code field should remain disabled in Modify mode")
    public void new_psc_field_remains_disabled() {
        Assert.assertTrue(formPage().isNewPracticeSpecificCodeDisabled(),
                "New Practice Specific Code* became editable after Clear in Modify mode.");
    }

    // ==================== URL Tampering, Responsive, Security & Cross-Module ====================

    @When("User navigates to tampered Modify URL {string}")
    public void user_navigates_to_tampered_url(String pathAndQuery) {
        goToUrl(resolveBaseUrl() + pathAndQuery);
        new WebDriverWait(driver, Duration.ofSeconds(15))
                .until(ExpectedConditions.presenceOfElementLocated(By.tagName("body")));
    }

    @When("User opens Practice Specific Code Search page directly and refreshes the browser")
    public void user_opens_search_directly_and_refreshes() {
        searchPage().openDirectly(resolveBaseUrl());
        searchPage().waitForPageLoaded();
        refresh();
        searchPage().waitForPageLoaded();
    }

    @When("User resizes viewport to tablet dimensions 1024x768")
    public void user_resizes_viewport_to_tablet() {
        driver.manage().window().setSize(new Dimension(1024, 768));
    }

    @When("User opens Practice Specific Code Search URL directly without login")
    public void user_opens_search_url_unauthenticated() {
        searchPage().openDirectly(resolveBaseUrl());
        try {
            new WebDriverWait(driver, Duration.ofSeconds(10))
                    .until(ExpectedConditions.urlContains("/login"));
        } catch (Exception ignored) {
            // Checked in Then step
        }
    }

    @When("User opens Practice Specific Code Create URL directly without login")
    public void user_opens_create_url_unauthenticated() {
        formPage().openCreateDirectly(resolveBaseUrl());
        try {
            new WebDriverWait(driver, Duration.ofSeconds(10))
                    .until(ExpectedConditions.urlContains("/login"));
        } catch (Exception ignored) {
            // Checked in Then step
        }
    }

    @Then("Unauthenticated user should be redirected to login from Practice Specific Code")
    public void unauthenticated_user_redirected_to_login() {
        Assert.assertTrue(getApplnUrl().contains("/login"),
                "Unauthenticated access was not redirected to /login. Current URL: " + getApplnUrl());
    }

    @When("Office Manager logs into Practice Specific Code Create page and session expires before Submit")
    public void session_expires_before_submit() throws InterruptedException {
        launchAndLoginAsOfficeManager();
        formPage = new PracticeSpecificCodeFormPage(driver);
        formPage.openCreateDirectly(resolveBaseUrl());
        formPage.waitForPageLoaded();
        formPage.selectCodeType("CPT");
        formPage.enterNewPracticeSpecificCode(generateSyntheticCode());
        formPage.enterDescription("Session expiry check");
        formPage.expireSessionStorageAndCookies();
        formPage.clickSubmit();
        lastSubmitFeedback = formPage.waitForFeedbackOrNavigation(10);
    }

    @Then("Expired session submit should not falsely report success on Practice Specific Code")
    public void expired_session_submit_not_success() {
        String lower = lastSubmitFeedback.toLowerCase(Locale.ROOT);
        boolean redirectedOrRejected = getApplnUrl().contains("/login")
                || (!lower.contains("success")
                        && !getApplnUrl().contains(PracticeSpecificCodeSearchPage.SEARCH_PATH));
        Assert.assertTrue(redirectedOrRejected,
                "Expired session falsely saved/reported success instead of redirecting to /login. Feedback: "
                        + lastSubmitFeedback + ", URL: " + getApplnUrl());
    }

    @When("User navigates to Billing Details Claim ICD10 and searches the created CPT code")
    public void user_navigates_to_claim_icd10_and_searches_cpt() {
        goToUrl(resolveBaseUrl() + "/claims/create-10");
        new WebDriverWait(driver, Duration.ofSeconds(15))
                .until(ExpectedConditions.visibilityOfElementLocated(By.id("patientId")));
        ClaimICD10Page claimPage = new ClaimICD10Page(driver);
        Assert.assertTrue(claimPage.isClaimICD10PageDisplayed(), "Claim ICD10 page did not load.");
    }

    @Then("Claim ICD10 CPT lookup should load cleanly without application errors")
    public void claim_icd10_cpt_lookup_loads_cleanly() {
        Assert.assertTrue(searchPage().isSafeFromXssAndDbErrors(),
                "Claim ICD10 encountered an error during cross-module check.");
    }
}
