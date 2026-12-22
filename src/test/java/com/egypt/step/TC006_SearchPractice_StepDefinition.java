package com.egypt.step;

import java.util.ArrayList;
import java.util.List;

import org.openqa.selenium.WebDriver;
import org.testng.Assert;

import com.egypt.page.SearchPracticePage;
import com.egypt.page.SearchPracticePage.ResultColumn;
import com.egypt.utills.BaseClass;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

/**
 * Step definitions for Search and Modify Practice Profile (MP001–MP014).
 * Uses composition with {@link BaseClass#getDriver()} and scenario-scoped state
 * reset via Cucumber hooks to avoid cross-scenario leakage.
 */
public class TC006_SearchPractice_StepDefinition {

    private static final class ScenarioState {
        SearchPracticePage searchPracticePage;
        String enteredPracticeName;
        String selectedClassification;
        String selectedOrganizationType;
        String enteredCity;
        String selectedGovernorate;
        String enteredPostalCode;
        List<String> pageOneRecords = new ArrayList<>();
        List<String> returnedPageOneRecords = new ArrayList<>();
        boolean navigatedToNextPage;

        void resetFilters() {
            enteredPracticeName = null;
            selectedClassification = null;
            selectedOrganizationType = null;
            enteredCity = null;
            selectedGovernorate = null;
            enteredPostalCode = null;
        }

        void resetAll() {
            searchPracticePage = null;
            resetFilters();
            pageOneRecords.clear();
            returnedPageOneRecords.clear();
            navigatedToNextPage = false;
        }
    }

    private final ScenarioState state = new ScenarioState();

    @Before
    public void resetScenarioState() {
        state.resetAll();
    }

    @After
    public void clearScenarioState() {
        state.resetAll();
    }

    private WebDriver activeDriver() {
        WebDriver threadDriver = BaseClass.getDriver();
        return threadDriver != null ? threadDriver : BaseClass.driver;
    }

    private SearchPracticePage getSearchPracticePage() {
        if (state.searchPracticePage == null) {
            state.searchPracticePage = new SearchPracticePage(activeDriver());
        }
        return state.searchPracticePage;
    }

    // -------------------------------------------------------------------------
    // Reusable Column & Field Assertion Helpers
    // -------------------------------------------------------------------------

    private void assertColumnDisplaysValue(ResultColumn column, String expectedValue) {
        SearchPracticePage page = getSearchPracticePage();
        Assert.assertTrue(page.hasSearchResults(),
                "Expected non-empty search results before verifying " + column.getDisplayName());
        Assert.assertTrue(page.isValueDisplayedInColumn(column, expectedValue),
                "Expected " + column.getDisplayName() + " column to display '" + expectedValue
                        + "', actual column values: " + page.getColumnCellTexts(column));
    }

    private void assertAllRowsMatchColumn(ResultColumn column, String expectedValue, String label) {
        SearchPracticePage page = getSearchPracticePage();
        Assert.assertTrue(page.hasSearchResults(),
                "Expected non-empty search results when verifying " + label + " '" + expectedValue + "'");
        Assert.assertTrue(page.doAllRowsMatchColumn(column, expectedValue),
                "Expected every row's " + column.getDisplayName() + " column to match " + label
                        + " '" + expectedValue + "', actual values: " + page.getColumnCellTexts(column));
    }

    private void assertFilterEmpty(String fieldName, String actualValue) {
        Assert.assertTrue(actualValue.isEmpty(),
                "Expected " + fieldName + " field to be empty after Reset, but found: '" + actualValue + "'");
    }

    private void assertDropdownAtDefault(String dropdownName, String actualValue) {
        Assert.assertTrue(getSearchPracticePage().isDropdownAtDefault(actualValue),
                "Expected " + dropdownName + " dropdown to return to default after Reset, but found: '"
                        + actualValue + "'");
    }

    // -------------------------------------------------------------------------
    // Background Navigation Steps
    // (Login & launch steps are provided by Common_StepDefination / TC001_Login_StepDefination)
    // -------------------------------------------------------------------------

    @Given("user navigates to Search Modify Practice")
    public void user_navigates_to_search_modify_practice() {
        state.searchPracticePage = new SearchPracticePage(activeDriver());
        state.searchPracticePage.navigateToSearchModifyPractice();
    }

    @Given("Modify Practice search page is displayed")
    public void modify_practice_search_page_is_displayed() {
        Assert.assertTrue(getSearchPracticePage().isModifyPracticeSearchPageDisplayed(),
                "Modify Practice search page is not displayed");
    }

    // -------------------------------------------------------------------------
    // Filter Entry & Selection Steps
    // -------------------------------------------------------------------------

    @When("user enters Practice Name {string}")
    public void user_enters_practice_name(String practiceName) {
        state.enteredPracticeName = practiceName;
        getSearchPracticePage().enterPracticeName(practiceName);
    }

    @When("user selects Classification {string}")
    public void user_selects_classification(String classification) {
        state.selectedClassification = classification;
        getSearchPracticePage().selectClassification(classification);
    }

    @When("user selects Organization Type {string}")
    public void user_selects_organization_type(String organizationType) {
        state.selectedOrganizationType = organizationType;
        getSearchPracticePage().selectOrganizationType(organizationType);
    }

    @When("user enters City {string}")
    public void user_enters_city(String city) {
        state.enteredCity = city;
        getSearchPracticePage().enterCity(city);
    }

    @When("user selects Governorate {string}")
    public void user_selects_governorate(String governorate) {
        state.selectedGovernorate = governorate;
        getSearchPracticePage().selectGovernorate(governorate);
    }

    @When("user enters Postal Code {string}")
    public void user_enters_postal_code(String postalCode) {
        state.enteredPostalCode = postalCode;
        getSearchPracticePage().enterPostalCode(postalCode);
    }

    // -------------------------------------------------------------------------
    // Action Steps
    // -------------------------------------------------------------------------

    @When("user clicks Search Practices")
    public void user_clicks_search_practices() {
        getSearchPracticePage().clickSearchPractices();
    }

    @When("user clicks Search Practices without entering criteria")
    public void user_clicks_search_practices_without_entering_criteria() {
        getSearchPracticePage().clickSearchPractices();
    }

    @When("user clicks Reset")
    public void user_clicks_reset() {
        getSearchPracticePage().clickReset();
        state.resetFilters();
    }

    @When("user clicks Edit for practice {string}")
    public void user_clicks_edit_for_practice(String practiceName) {
        getSearchPracticePage().clickEditForPractice(practiceName);
    }

    @When("user navigates to the next page")
    public void user_navigates_to_the_next_page() {
        SearchPracticePage page = getSearchPracticePage();
        state.pageOneRecords = page.getSearchResultRowTexts();
        Assert.assertFalse(state.pageOneRecords.isEmpty(),
                "Expected page 1 records before attempting next-page pagination");
        state.navigatedToNextPage = page.clickNextPage();
        Assert.assertTrue(state.navigatedToNextPage,
                "Expected next page navigation to succeed (Next button was disabled or unavailable)");
    }

    @When("user navigates to the previous page")
    public void user_navigates_to_the_previous_page() {
        Assert.assertTrue(state.navigatedToNextPage,
                "Cannot navigate to previous page because next page navigation did not succeed");
        SearchPracticePage page = getSearchPracticePage();
        boolean navigatedBack = page.clickPreviousPage();
        Assert.assertTrue(navigatedBack,
                "Expected previous page navigation to succeed (Previous button was disabled or unavailable)");
        state.returnedPageOneRecords = page.getSearchResultRowTexts();
    }

    // -------------------------------------------------------------------------
    // Verification Steps - MP001 to MP008
    // -------------------------------------------------------------------------

    @Then("matching practice {string} should be displayed")
    public void matching_practice_should_be_displayed(String practiceName) {
        assertColumnDisplaysValue(ResultColumn.PRACTICE_NAME, practiceName);
    }

    @Then("result should display Classification {string}")
    public void result_should_display_classification(String classification) {
        assertColumnDisplaysValue(ResultColumn.CLASSIFICATION, classification);
    }

    @Then("result should display Location {string}")
    public void result_should_display_location(String city) {
        assertColumnDisplaysValue(ResultColumn.LOCATION, city);
    }

    @Then("result should display ZIP {string}")
    public void result_should_display_zip(String zipCode) {
        assertColumnDisplaysValue(ResultColumn.ZIP, zipCode);
    }

    @Then("result should display Organization Type {string}")
    public void result_should_display_organization_type(String organizationType) {
        assertColumnDisplaysValue(ResultColumn.ORGANIZATION_TYPE, organizationType);
    }

    @Then("Edit action should be available")
    public void edit_action_should_be_available() {
        Assert.assertTrue(getSearchPracticePage().isEditActionAvailable(),
                "Expected Edit action to be available in search results");
    }

    @Then("matching practices containing {string} should be displayed")
    public void matching_practices_containing_should_be_displayed(String partialName) {
        assertAllRowsMatchColumn(ResultColumn.PRACTICE_NAME, partialName, "Practice Name");
    }

    @Then("all displayed practices should have Classification {string}")
    public void all_displayed_practices_should_have_classification(String classification) {
        assertAllRowsMatchColumn(ResultColumn.CLASSIFICATION, classification, "Classification");
    }

    @Then("all displayed practices should have Organization Type {string}")
    public void all_displayed_practices_should_have_organization_type(String organizationType) {
        assertAllRowsMatchColumn(ResultColumn.ORGANIZATION_TYPE, organizationType, "Organization Type");
    }

    @Then("all displayed practices should belong to City {string}")
    public void all_displayed_practices_should_belong_to_city(String city) {
        assertAllRowsMatchColumn(ResultColumn.LOCATION, city, "City");
    }

    @Then("all displayed practices should belong to Governorate {string}")
    public void all_displayed_practices_should_belong_to_governorate(String governorate) {
        assertAllRowsMatchColumn(ResultColumn.LOCATION, governorate, "Governorate");
    }

    @Then("matching practices with Postal Code {string} should be displayed")
    public void matching_practices_with_postal_code_should_be_displayed(String postalCode) {
        assertAllRowsMatchColumn(ResultColumn.ZIP, postalCode, "Postal Code");
    }

    @Then("only practices matching all entered criteria should be displayed")
    public void only_practices_matching_all_entered_criteria_should_be_displayed() {
        SearchPracticePage page = getSearchPracticePage();
        Assert.assertTrue(page.hasSearchResults(),
                "Expected at least one practice matching all entered criteria");
        if (state.enteredPracticeName != null) {
            assertAllRowsMatchColumn(ResultColumn.PRACTICE_NAME, state.enteredPracticeName, "Practice Name");
        }
        if (state.selectedClassification != null) {
            assertAllRowsMatchColumn(ResultColumn.CLASSIFICATION, state.selectedClassification, "Classification");
        }
        if (state.selectedOrganizationType != null) {
            assertAllRowsMatchColumn(ResultColumn.ORGANIZATION_TYPE, state.selectedOrganizationType, "Organization Type");
        }
        if (state.enteredCity != null) {
            assertAllRowsMatchColumn(ResultColumn.LOCATION, state.enteredCity, "City");
        }
        if (state.selectedGovernorate != null) {
            assertAllRowsMatchColumn(ResultColumn.LOCATION, state.selectedGovernorate, "Governorate");
        }
        if (state.enteredPostalCode != null) {
            assertAllRowsMatchColumn(ResultColumn.ZIP, state.enteredPostalCode, "Postal Code");
        }
    }

    // -------------------------------------------------------------------------
    // Verification Steps - MP009 to MP011 (Negative)
    // -------------------------------------------------------------------------

    @Then("application should follow configured empty search behavior")
    public void application_should_follow_configured_empty_search_behavior() {
        SearchPracticePage page = getSearchPracticePage();
        Assert.assertTrue(page.hasNoApplicationError(),
                "Empty search triggered an unexpected application or server error");
        boolean returnedUnfilteredList = page.hasSearchResults() && !page.isValidationMessageDisplayed();
        boolean blockedWithValidation = !page.hasSearchResults() && page.isValidationMessageDisplayed();
        Assert.assertTrue(returnedUnfilteredList || blockedWithValidation,
                "Expected empty search to either return the unfiltered practice list without errors "
                        + "or block with an explicit validation message (hasResults=" + page.hasSearchResults()
                        + ", validationShown=" + page.isValidationMessageDisplayed() + ")");
    }

    @Then("no application error should occur")
    public void no_application_error_should_occur() {
        Assert.assertTrue(getSearchPracticePage().hasNoApplicationError(),
                "Unexpected application or server error occurred");
    }

    @Then("no matching practice records should be displayed")
    public void no_matching_practice_records_should_be_displayed() {
        Assert.assertFalse(getSearchPracticePage().hasSearchResults(),
                "Expected zero matching practice records");
    }

    @Then("No Records Found message should appear")
    public void no_records_found_message_should_appear() {
        Assert.assertTrue(getSearchPracticePage().isNoRecordsMessageDisplayed(),
                "Expected 'No Records Found' or empty-state message to appear");
    }

    @Then("invalid Postal Code should be rejected or handled correctly")
    public void invalid_postal_code_should_be_rejected_or_handled_correctly() {
        Assert.assertTrue(getSearchPracticePage().isInvalidPostalCodeHandled(state.enteredPostalCode),
                "Invalid Postal Code '" + state.enteredPostalCode + "' was not rejected or handled cleanly");
    }

    // -------------------------------------------------------------------------
    // Verification Steps - MP012 (Reset)
    // -------------------------------------------------------------------------

    @Then("Practice Name should be empty")
    public void practice_name_should_be_empty() {
        assertFilterEmpty("Practice Name", getSearchPracticePage().getPracticeNameValue());
    }

    @Then("City should be empty")
    public void city_should_be_empty() {
        assertFilterEmpty("City", getSearchPracticePage().getCityValue());
    }

    @Then("Postal Code should be empty")
    public void postal_code_should_be_empty() {
        assertFilterEmpty("Postal Code", getSearchPracticePage().getPostalCodeValue());
    }

    @Then("Classification should return to default")
    public void classification_should_return_to_default() {
        assertDropdownAtDefault("Classification", getSearchPracticePage().getSelectedClassification());
    }

    @Then("Organization Type should return to default")
    public void organization_type_should_return_to_default() {
        assertDropdownAtDefault("Organization Type", getSearchPracticePage().getSelectedOrganizationType());
    }

    @Then("Governorate should return to default")
    public void governorate_should_return_to_default() {
        assertDropdownAtDefault("Governorate", getSearchPracticePage().getSelectedGovernorate());
    }

    // -------------------------------------------------------------------------
    // Verification Steps - MP013 (Result Count & Pagination)
    // -------------------------------------------------------------------------

    @Then("total search result count should be displayed")
    public void total_search_result_count_should_be_displayed() {
        Assert.assertTrue(getSearchPracticePage().isResultCountDisplayed(),
                "Expected total search result count to be displayed");
    }

    @Then("result records should be displayed correctly")
    public void result_records_should_be_displayed_correctly() {
        SearchPracticePage page = getSearchPracticePage();
        List<String> rows = page.getSearchResultRowTexts();
        Assert.assertFalse(rows.isEmpty(), "Expected practice result records to be displayed");
        Assert.assertFalse(page.hasDuplicateRows(rows), "Duplicate practice records found on page 1");
    }

    @Then("next page records should be displayed")
    public void next_page_records_should_be_displayed() {
        Assert.assertTrue(state.navigatedToNextPage,
                "Expected next page navigation to have occurred before verifying page 2 records");
        List<String> pageTwoRecords = getSearchPracticePage().getSearchResultRowTexts();
        Assert.assertFalse(pageTwoRecords.isEmpty(), "Expected practice records on next page");
        Assert.assertNotEquals(pageTwoRecords, state.pageOneRecords,
                "Expected next page to display a different set of practice records than page 1");
    }

    @Then("previous page records should be displayed")
    public void previous_page_records_should_be_displayed() {
        Assert.assertTrue(state.navigatedToNextPage,
                "Expected next page navigation to have occurred before verifying return to page 1");
        Assert.assertFalse(state.returnedPageOneRecords.isEmpty(),
                "Expected previous page records to be displayed");
        Assert.assertEquals(state.returnedPageOneRecords, state.pageOneRecords,
                "Returning to previous page did not restore original page 1 records");
    }

    @Then("duplicate or missing records should not occur")
    public void duplicate_or_missing_records_should_not_occur() {
        SearchPracticePage page = getSearchPracticePage();
        Assert.assertFalse(state.returnedPageOneRecords.isEmpty(),
                "Expected returned page 1 records to be non-empty");
        Assert.assertFalse(page.hasDuplicateRows(state.returnedPageOneRecords),
                "Duplicate records detected after pagination");
        Assert.assertEquals(state.returnedPageOneRecords.size(), state.pageOneRecords.size(),
                "Missing or extra records detected after navigating back to page 1");
    }

    // -------------------------------------------------------------------------
    // Verification Steps - MP014 (Open Practice for Modification)
    // -------------------------------------------------------------------------

    @Then("Modify Profile page should be displayed")
    public void modify_profile_page_should_be_displayed() {
        Assert.assertTrue(getSearchPracticePage().isModifyProfilePageDisplayed(),
                "Expected Modify Profile page to be displayed after clicking Edit");
    }

    @Then("selected practice {string} should be opened")
    public void selected_practice_should_be_opened(String practiceName) {
        Assert.assertTrue(getSearchPracticePage().isSelectedPracticeOpened(practiceName),
                "Expected selected practice '" + practiceName + "' to be opened on Modify Profile page");
    }
}
