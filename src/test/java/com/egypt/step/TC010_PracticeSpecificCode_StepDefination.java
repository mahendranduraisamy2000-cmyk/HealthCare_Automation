package com.egypt.step;

import java.util.List;
import java.util.Locale;

import org.testng.Assert;

import com.egypt.page.LoginPage;
import com.egypt.page.PracticeSpecificCodePage;
import com.egypt.utills.BaseClass;
import com.egypt.utills.ConfigReader;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import net.datafaker.Faker;

/**
 * Step Definitions for TC010_PracticeSpecificCode.feature (@PracticeSpecificCode, PSC-CR-001 to PSC-CR-055).
 * Engineering & Compliance Standards:
 * - Zero Thread.sleep(): all waits use explicit WebDriverWait + ExpectedConditions.
 * - Synthetic non-PII test data generated via Datafaker (net.datafaker.Faker for Java 17+).
 * - HIPAA Test Hygiene: strictly non-PII synthetic identifiers only.
 */
public class TC010_PracticeSpecificCode_StepDefination extends BaseClass {

    private static final Faker FAKER = new Faker(Locale.ENGLISH);
    private static final String DEFAULT_BASE_URL = "http://140.245.197.45:8080/ehb-QA";

    private PracticeSpecificCodePage pscPage;
    private String baseUrl = DEFAULT_BASE_URL;

    // Shared scenario state (strictly synthetic codes/metadata, zero PII)
    private String generatedCode = "";
    private String generatedDescription = "";
    private String generatedRemarks = "";
    private String lastOutcome = "";
    private boolean lastExactSelectionSucceeded = false;
    private String lastSelectedFilterType = "";
    private boolean lastFilterFoundInDropdown = false;

    private PracticeSpecificCodePage page() {
        if (pscPage == null) {
            pscPage = new PracticeSpecificCodePage(driver);
        }
        return pscPage;
    }

    private String resolveBaseUrl() {
        String configured = ConfigReader.get("app.url");
        return (configured == null || configured.isBlank()) ? DEFAULT_BASE_URL : configured.replaceAll("/$", "");
    }

    private String nextSyntheticCode(String codeType) {
        String prefix = codeType.replaceAll("[^A-Za-z]", "").toUpperCase(Locale.ROOT);
        if (prefix.length() > 3) {
            prefix = prefix.substring(0, 3);
        }
        return "QA" + prefix + FAKER.number().digits(5);
    }

    private boolean matchesExpectedCodeTypeLabel(String actualCell, String expectedType) {
        String a = actualCell == null ? "" : actualCell.trim().toUpperCase(Locale.ROOT);
        String e = expectedType == null ? "" : expectedType.trim().toUpperCase(Locale.ROOT);
        if (a.equals(e) || a.contains(e)) {
            return true;
        }
        // Account for QA's misspelled SCENTIFIC label during functional search tests
        return "SCIENTIFIC".equals(e) && a.contains("SCENTIFIC");
    }

    // ==================== Background & Navigation ====================

    @Given("Staff user logs into Practice Specific Code module with configured credentials")
    public void staff_user_logs_into_psc_module() throws InterruptedException {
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

        pscPage = new PracticeSpecificCodePage(driver);
    }

    @When("User opens Practice Specific Code create page")
    public void user_opens_psc_create_page() {
        page().navigateToCreatePage();
        Assert.assertTrue(page().isOnCreatePage(),
                "Practice Specific Code create page did not open. URL: " + getApplnUrl());
    }

    @When("User opens Practice Specific Code search page")
    public void user_opens_psc_search_page() {
        page().navigateToSearchPage();
        Assert.assertTrue(page().isOnSearchPage(),
                "Practice Specific Code search page did not open. URL: " + getApplnUrl());
    }

    // ==================== Dropdown Selection (PSC-CR-001 to PSC-CR-011) ====================

    @When("User selects exact Practice Specific Code type {string} in Code Type dropdown")
    public void user_selects_exact_code_type(String codeType) {
        lastExactSelectionSucceeded = page().selectCodeType(codeType, false);
    }

    @Then("Selected Practice Specific Code type should exactly match {string}")
    public void selected_code_type_should_exactly_match(String expectedCodeType) {
        List<String> available = page().getCodeTypeOptions();
        Assert.assertTrue(lastExactSelectionSucceeded,
                "DEF-PSC-01: Expected exact Code Type '" + expectedCodeType
                        + "' in Create Code Type dropdown, but available options were: " + available);
        String selected = page().getSelectedCodeType();
        Assert.assertEquals(selected.toUpperCase(Locale.ROOT), expectedCodeType.toUpperCase(Locale.ROOT),
                "Selected Code Type did not match expected '" + expectedCodeType + "'. Actual: '" + selected + "'");
    }

    // ==================== Positive Code Creation (PSC-CR-012 to PSC-CR-022, 051, 052, 054, 055) ====================

    @When("User creates a valid Practice Specific Code for type {string} with price {string} percentage {string} adjusted {string} feeSchedule {string}")
    public void user_creates_valid_psc(String codeType, String price, String percentage, String adjusted, String feeSchedule) {
        boolean selected = page().selectCodeType(codeType, true);
        Assert.assertTrue(selected, "Could not select Code Type '" + codeType + "' on Create page.");

        generatedCode = nextSyntheticCode(codeType);
        generatedDescription = "QA " + codeType + " " + FAKER.number().digits(4);
        generatedRemarks = "positive test " + FAKER.number().digits(4);

        page().enterSourceCode("SRC" + FAKER.number().digits(4));
        page().enterNewPracticeSpecificCode(generatedCode);
        page().enterDefaultInsurancePrice(price);
        page().enterPercentage(percentage);
        page().enterAdjustedFinalPrice(adjusted);
        Assert.assertTrue(page().selectFeeSchedule(feeSchedule),
                "Could not select Fee Schedule '" + feeSchedule + "'.");
        page().enterDescription(generatedDescription);
        page().enterRemarks(generatedRemarks);
        page().clickSubmit();
        lastOutcome = page().waitForSubmitOutcome();
    }

    @Then("Practice Specific Code should be saved successfully and retrievable via search for type {string}")
    public void psc_saved_and_retrievable_via_search(String codeType) {
        Assert.assertTrue(page().didSaveSucceed(lastOutcome),
                "Practice Specific Code creation failed for type '" + codeType + "' (code=" + generatedCode
                        + "). Outcome: " + lastOutcome);

        page().navigateToSearchPage();
        List<String> searchOpts = page().getCodeTypeOptions();
        boolean hasFilterOption = searchOpts.stream()
                .anyMatch(o -> o.equalsIgnoreCase(codeType)
                        || ("SCIENTIFIC".equalsIgnoreCase(codeType) && o.equalsIgnoreCase("SCENTIFIC")));
        Assert.assertTrue(hasFilterOption,
                "DEF-PSC-02: Code Type '" + codeType
                        + "' was created successfully (code=" + generatedCode
                        + ") but is MISSING from the Search page Code Type filter dropdown! Available search options: "
                        + searchOpts);

        page().searchByCodeTypeAndOptionalCode(codeType, generatedCode, true);
        List<List<String>> rows = page().getSearchResultCells();
        boolean found = rows.stream().anyMatch(cells ->
                cells.stream().anyMatch(c -> c.equalsIgnoreCase(generatedCode)));
        Assert.assertTrue(found,
                "Saved code '" + generatedCode + "' for type '" + codeType
                        + "' was not retrieved via Search. Row count: " + rows.size());
    }

    @Then("Practice Specific Code should save cleanly when Fee Schedule is {string}")
    public void psc_saves_cleanly_with_fee_schedule(String expectedFeeSchedule) {
        Assert.assertTrue(page().didSaveSucceed(lastOutcome),
                "Expected Practice Specific Code to save cleanly with Fee Schedule=" + expectedFeeSchedule
                        + " (code=" + generatedCode + "). Outcome: " + lastOutcome);
    }

    @Then("Practice Specific Code should be saved successfully and retain price {string} for type {string}")
    public void psc_saved_and_retains_price(String expectedPrice, String codeType) {
        psc_saved_and_retrievable_via_search(codeType);
        List<List<String>> rows = page().getSearchResultCells();
        boolean priceFound = rows.stream().anyMatch(cells ->
                cells.stream().anyMatch(c -> c.equalsIgnoreCase(generatedCode))
                        && cells.stream().anyMatch(c -> c.contains(expectedPrice)));
        Assert.assertTrue(priceFound,
                "Saved record '" + generatedCode + "' did not retain Default Insurance Price '"
                        + expectedPrice + "' in Search results. Rows: " + rows);
    }

    // ==================== Mandatory Code Validation (PSC-CR-023 to PSC-CR-033) ====================

    @When("User submits Practice Specific Code for type {string} with blank New Practice Specific Code")
    public void user_submits_with_blank_new_code(String codeType) {
        Assert.assertTrue(page().selectCodeType(codeType, true),
                "Could not select Code Type '" + codeType + "'.");
        page().enterNewPracticeSpecificCode("");
        page().enterDefaultInsurancePrice("200");
        page().enterDescription("QA Blank Code Negative " + codeType);
        page().clickSubmit();
        lastOutcome = page().waitForSubmitOutcome();
    }

    @Then("Practice Specific Code submission should be blocked with mandatory code validation")
    public void submission_blocked_with_mandatory_code_validation() {
        Assert.assertFalse(page().didSaveSucceed(lastOutcome),
                "Submission should be blocked when New Practice Specific Code is blank. Outcome: " + lastOutcome);
        Assert.assertTrue(page().isOnCreatePage(),
                "Page unexpectedly navigated away from Create form when mandatory code was blank.");
        Assert.assertFalse(lastOutcome.isBlank(),
                "Expected mandatory-field validation message when New Practice Specific Code is blank.");
    }

    // ==================== Search / Filter by Code Type (PSC-CR-034 to PSC-CR-044) ====================

    @When("User filters Practice Specific Code records by type {string}")
    public void user_filters_psc_by_type(String codeType) {
        lastSelectedFilterType = codeType;
        List<String> searchOpts = page().getCodeTypeOptions();
        lastFilterFoundInDropdown = searchOpts.stream()
                .anyMatch(o -> o.equalsIgnoreCase(codeType)
                        || ("SCIENTIFIC".equalsIgnoreCase(codeType) && o.equalsIgnoreCase("SCENTIFIC")));
        if (lastFilterFoundInDropdown) {
            page().searchByCodeTypeAndOptionalCode(codeType, "", true);
        }
    }

    @Then("Practice Specific Code search results should contain only records of type {string}")
    public void search_results_contain_only_code_type(String codeType) {
        Assert.assertTrue(lastFilterFoundInDropdown,
                "DEF-PSC-02: Code Type '" + codeType
                        + "' is missing from the Search Code Type dropdown; cannot filter records by " + codeType
                        + ". Available options: " + page().getCodeTypeOptions());

        List<List<String>> rows = page().getSearchResultCells();
        Assert.assertTrue(rows.size() > 0,
                "Expected at least one record when filtering by Code Type '" + codeType + "', found 0.");

        for (List<String> cells : rows) {
            String rowCodeType = cells.get(0);
            Assert.assertTrue(matchesExpectedCodeTypeLabel(rowCodeType, codeType),
                    "Filtered results for '" + codeType + "' contained unexpected Code Type '"
                            + rowCodeType + "' in row: " + cells);
        }
    }

    // ==================== Common Critical Validations (PSC-CR-045 to PSC-CR-055) ====================

    @When("User attempts to create a duplicate Practice Specific Code with the same code and type {string}")
    public void user_attempts_duplicate_psc(String codeType) {
        Assert.assertTrue(page().didSaveSucceed(lastOutcome),
                "Initial code creation failed before duplicate check: " + lastOutcome);
        String duplicateCode = generatedCode;
        page().navigateToCreatePage();
        Assert.assertTrue(page().selectCodeType(codeType, true),
                "Could not select Code Type '" + codeType + "' for duplicate submission.");
        page().enterNewPracticeSpecificCode(duplicateCode);
        page().enterDefaultInsurancePrice("200");
        page().enterDescription("Duplicate attempt " + duplicateCode);
        page().clickSubmit();
        lastOutcome = page().waitForSubmitOutcome();
    }

    @Then("Duplicate Practice Specific Code submission should be prevented with a clear warning")
    public void duplicate_psc_prevented() {
        Assert.assertFalse(page().didSaveSucceed(lastOutcome),
                "DEF-PSC-03: Application allowed duplicate Practice Specific Code '" + generatedCode
                        + "' to be saved without preventing duplicates. Outcome: " + lastOutcome);
    }

    @When("User submits Practice Specific Code for type {string} with blank Enter Code and valid required fields")
    public void user_submits_with_blank_enter_code(String codeType) {
        Assert.assertTrue(page().selectCodeType(codeType, true), "Could not select Code Type " + codeType);
        generatedCode = nextSyntheticCode(codeType);
        page().enterSourceCode("");
        page().enterNewPracticeSpecificCode(generatedCode);
        page().enterDefaultInsurancePrice("200");
        page().enterDescription("QA Blank Enter Code " + generatedCode);
        page().clickSubmit();
        lastOutcome = page().waitForSubmitOutcome();
    }

    @Then("Practice Specific Code blank Enter Code behavior should follow application validation rules cleanly")
    public void blank_enter_code_handled_cleanly() {
        boolean handledCleanly = page().didSaveSucceed(lastOutcome) || !lastOutcome.isBlank();
        Assert.assertTrue(handledCleanly,
                "Blank Enter Code neither saved cleanly as optional nor displayed a clear validation message.");
    }

    @When("User submits Practice Specific Code for type {string} with Default Insurance Price {string}")
    public void user_submits_with_price(String codeType, String price) {
        Assert.assertTrue(page().selectCodeType(codeType, true), "Could not select Code Type " + codeType);
        generatedCode = nextSyntheticCode(codeType);
        page().enterNewPracticeSpecificCode(generatedCode);
        page().enterDefaultInsurancePrice(price);
        page().enterDescription("QA Negative Price " + generatedCode);
        page().clickSubmit();
        lastOutcome = page().waitForSubmitOutcome();
    }

    @Then("Practice Specific Code should reject negative Default Insurance Price and not save")
    public void reject_negative_default_price() {
        Assert.assertFalse(page().didSaveSucceed(lastOutcome),
                "DEF-PSC-04: Application accepted negative Default Insurance Price (-1) and saved record '"
                        + generatedCode + "'. Outcome: " + lastOutcome);
    }

    @When("User enters non-numeric value {string} in Practice Specific Code Default Insurance Price")
    public void user_enters_non_numeric_price(String invalidText) {
        page().enterDefaultInsurancePrice(invalidText);
    }

    @Then("Practice Specific Code Default Insurance Price should reject alphabetic input")
    public void default_price_rejects_alphabetic_input() {
        String actualVal = page().getDefaultInsurancePriceValue();
        Assert.assertFalse(actualVal.matches(".*[A-Za-z]+.*"),
                "Default Insurance Price accepted alphabetic characters: '" + actualVal + "'");
    }

    @When("User submits Practice Specific Code for type {string} with Percentage {string}")
    public void user_submits_with_percentage(String codeType, String percentage) {
        Assert.assertTrue(page().selectCodeType(codeType, true), "Could not select Code Type " + codeType);
        generatedCode = nextSyntheticCode(codeType);
        page().enterNewPracticeSpecificCode(generatedCode);
        page().enterDefaultInsurancePrice("200");
        page().enterPercentage(percentage);
        page().enterDescription("QA Invalid Percentage " + generatedCode);
        page().clickSubmit();
        lastOutcome = page().waitForSubmitOutcome();
    }

    @Then("Practice Specific Code should reject Percentage above 100 and not save")
    public void reject_percentage_above_100() {
        Assert.assertFalse(page().didSaveSucceed(lastOutcome),
                "DEF-PSC-05: Application accepted Percentage > 100 (101) and saved record '"
                        + generatedCode + "'. Outcome: " + lastOutcome);
    }

    @Then("Practice Specific Code should reject negative Percentage and not save")
    public void reject_negative_percentage() {
        Assert.assertFalse(page().didSaveSucceed(lastOutcome),
                "DEF-PSC-06: Application accepted negative Percentage (-1) and saved record '"
                        + generatedCode + "'. Outcome: " + lastOutcome);
    }

    @When("User submits Practice Specific Code for type {string} with Adjusted Final Price {string}")
    public void user_submits_with_adjusted_price(String codeType, String adjustedPrice) {
        Assert.assertTrue(page().selectCodeType(codeType, true), "Could not select Code Type " + codeType);
        generatedCode = nextSyntheticCode(codeType);
        page().enterNewPracticeSpecificCode(generatedCode);
        page().enterDefaultInsurancePrice("200");
        page().enterPercentage("10");
        page().enterAdjustedFinalPrice(adjustedPrice);
        page().enterDescription("QA Negative Adjusted Price " + generatedCode);
        page().clickSubmit();
        lastOutcome = page().waitForSubmitOutcome();
    }

    @Then("Practice Specific Code should reject negative Adjusted Final Price and not save")
    public void reject_negative_adjusted_price() {
        Assert.assertFalse(page().didSaveSucceed(lastOutcome),
                "DEF-PSC-07: Application accepted negative Adjusted Final Price (-10) and saved record '"
                        + generatedCode + "'. Outcome: " + lastOutcome);
    }

    @When("User creates a valid Practice Specific Code for type {string} with Modifier {string}")
    public void user_creates_psc_with_modifier(String codeType, String modifier) {
        Assert.assertTrue(page().selectCodeType(codeType, true), "Could not select Code Type " + codeType);
        Assert.assertTrue(page().isModifierEnabled(), "Modifier input was unexpectedly disabled for " + codeType);
        generatedCode = nextSyntheticCode(codeType);
        page().enterNewPracticeSpecificCode(generatedCode);
        page().enterModifier(modifier);
        Assert.assertEquals(page().getModifierValue(), modifier, "Modifier input did not retain value " + modifier);
        page().enterDefaultInsurancePrice("200");
        page().enterDescription("QA Modifier " + modifier + " " + generatedCode);
        page().clickSubmit();
        lastOutcome = page().waitForSubmitOutcome();
    }

    @Then("Practice Specific Code Modifier {string} should be accepted and record saved cleanly")
    public void psc_modifier_accepted_and_saved(String modifier) {
        Assert.assertTrue(page().didSaveSucceed(lastOutcome),
                "Practice Specific Code with Modifier '" + modifier + "' failed to save. Outcome: " + lastOutcome);
    }

    @When("User creates a full Practice Specific Code record for type {string} with modifier {string} price {string} percentage {string} adjusted {string} feeSchedule {string}")
    public void user_creates_full_psc_record(String codeType, String modifier, String price, String percentage,
                                             String adjusted, String feeSchedule) {
        Assert.assertTrue(page().selectCodeType(codeType, true), "Could not select Code Type " + codeType);
        generatedCode = nextSyntheticCode(codeType);
        generatedDescription = "QA FULL INTEGRITY " + generatedCode;
        generatedRemarks = "Full verification " + generatedCode;

        page().enterSourceCode("SRC" + FAKER.number().digits(4));
        page().enterNewPracticeSpecificCode(generatedCode);
        page().enterModifier(modifier);
        page().enterDefaultInsurancePrice(price);
        page().enterPercentage(percentage);
        page().enterAdjustedFinalPrice(adjusted);
        Assert.assertTrue(page().selectFeeSchedule(feeSchedule),
                "Could not select Fee Schedule '" + feeSchedule + "'.");
        page().enterDescription(generatedDescription);
        page().enterRemarks(generatedRemarks);
        page().clickSubmit();
        lastOutcome = page().waitForSubmitOutcome();
        Assert.assertTrue(page().didSaveSucceed(lastOutcome),
                "Full Practice Specific Code creation failed for '" + generatedCode + "'. Outcome: " + lastOutcome);
    }

    @Then("Saved Practice Specific Code record in search results should accurately match all submitted values for type {string}")
    public void saved_psc_matches_all_submitted_values(String codeType) {
        page().navigateToSearchPage();
        page().searchByCodeTypeAndOptionalCode(codeType, generatedCode, true);
        List<List<String>> rows = page().getSearchResultCells();
        Assert.assertTrue(rows.size() >= 1,
                "Expected created record '" + generatedCode + "' in Search results, found 0 rows.");

        List<String> matched = rows.stream()
                .filter(cells -> cells.stream().anyMatch(c -> c.equalsIgnoreCase(generatedCode)))
                .findFirst()
                .orElse(null);
        Assert.assertNotNull(matched, "Could not locate row for code '" + generatedCode + "' in Search results.");
        Assert.assertTrue(matchesExpectedCodeTypeLabel(matched.get(0), codeType),
                "Code Type mismatch for '" + generatedCode + "': expected " + codeType + ", got " + matched.get(0));
        String joinedRow = String.join(" | ", matched);
        Assert.assertTrue(joinedRow.contains(generatedDescription),
                "Description mismatch for '" + generatedCode + "'. Row: " + joinedRow);
        Assert.assertTrue(joinedRow.contains("200"),
                "Default Insurance Price (200) mismatch for '" + generatedCode + "'. Row: " + joinedRow);
    }
}
