package com.egypt.step;

import java.util.ArrayList;
import java.util.List;

import org.testng.Assert;

import com.egypt.page.SearchPracticePage;
import com.egypt.utills.BaseClass;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

public class TC005_SearchPractice_StepDefination extends BaseClass {

    private SearchPracticePage searchPracticePage;

    private String enteredPracticeName;
    private String selectedClassification;
    private String selectedOrganizationType;
    private String enteredPostalCode;

    private List<String> pageOneRecords = new ArrayList<>();
    private List<String> pageTwoRecords = new ArrayList<>();
    private List<String> returnedPageOneRecords = new ArrayList<>();
    private boolean navigatedToNextPage = false;

    private SearchPracticePage getSearchPracticePage() {
        if (searchPracticePage == null) {
            searchPracticePage = new SearchPracticePage(driver);
        }
        return searchPracticePage;
    }

    // -------------------------------------------------------------------------
    // Background Navigation Steps
    // (user launches the application & user logs in with valid credentials
    //  are reused from TC003_SearchPatient_StepDefination)
    // -------------------------------------------------------------------------

    @Given("user navigates to Search Modify Practice")
    public void user_navigates_to_search_modify_practice() {
        searchPracticePage = new SearchPracticePage(driver);
        searchPracticePage.navigateToSearchModifyPractice();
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
        this.enteredPracticeName = practiceName;
        getSearchPracticePage().enterPracticeName(practiceName);
    }

    @When("user selects Classification {string}")
    public void user_selects_classification(String classification) {
        this.selectedClassification = classification;
        getSearchPracticePage().selectClassification(classification);
    }

    @When("user selects Organization Type {string}")
    public void user_selects_organization_type(String organizationType) {
        this.selectedOrganizationType = organizationType;
        getSearchPracticePage().selectOrganizationType(organizationType);
    }

    @When("user enters City {string}")
    public void user_enters_city(String city) {
        getSearchPracticePage().enterCity(city);
    }

    @When("user selects Governorate {string}")
    public void user_selects_governorate(String governorate) {
        getSearchPracticePage().selectGovernorate(governorate);
    }

    @When("user enters Postal Code {string}")
    public void user_enters_postal_code(String postalCode) {
        this.enteredPostalCode = postalCode;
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
        this.enteredPracticeName = null;
        this.selectedClassification = null;
        this.selectedOrganizationType = null;
        this.enteredPostalCode = null;
    }

    @When("user clicks Edit for practice {string}")
    public void user_clicks_edit_for_practice(String practiceName) {
        getSearchPracticePage().clickEditForPractice(practiceName);
    }

    @When("user navigates to the next page")
    public void user_navigates_to_the_next_page() {
        SearchPracticePage page = getSearchPracticePage();
        this.pageOneRecords = page.getSearchResultRowTexts();
        this.navigatedToNextPage = page.clickNextPage();
    }

    @When("user navigates to the previous page")
    public void user_navigates_to_the_previous_page() {
        SearchPracticePage page = getSearchPracticePage();
        if (this.navigatedToNextPage) {
            page.clickPreviousPage();
        }
        this.returnedPageOneRecords = page.getSearchResultRowTexts();
    }

    // -------------------------------------------------------------------------
    // Verification Steps - MP001 to MP008
    // -------------------------------------------------------------------------

    @Then("matching practice {string} should be displayed")
    public void matching_practice_should_be_displayed(String practiceName) {
        Assert.assertTrue(getSearchPracticePage().isMatchingTextDisplayedInResults(practiceName),
                "Expected matching practice '" + practiceName + "' to be displayed");
    }

    @Then("result should display Classification {string}")
    public void result_should_display_classification(String classification) {
        Assert.assertTrue(getSearchPracticePage().isMatchingTextDisplayedInResults(classification),
                "Expected Classification '" + classification + "' in search results");
    }

    @Then("result should display Location {string}")
    public void result_should_display_location(String city) {
        Assert.assertTrue(getSearchPracticePage().isMatchingTextDisplayedInResults(city),
                "Expected Location '" + city + "' in search results");
    }

    @Then("result should display ZIP {string}")
    public void result_should_display_zip(String zipCode) {
        Assert.assertTrue(getSearchPracticePage().isMatchingTextDisplayedInResults(zipCode),
                "Expected ZIP '" + zipCode + "' in search results");
    }

    @Then("result should display Organization Type {string}")
    public void result_should_display_organization_type(String organizationType) {
        Assert.assertTrue(getSearchPracticePage().isMatchingTextDisplayedInResults(organizationType),
                "Expected Organization Type '" + organizationType + "' in search results");
    }

    @Then("Edit action should be available")
    public void edit_action_should_be_available() {
        Assert.assertTrue(getSearchPracticePage().isEditActionAvailable(),
                "Expected Edit action to be available in search results");
    }

    @Then("matching practices containing {string} should be displayed")
    public void matching_practices_containing_should_be_displayed(String partialName) {
        Assert.assertTrue(getSearchPracticePage().doAllRowsContainText(partialName),
                "Expected all displayed practices to contain: " + partialName);
    }

    @Then("all displayed practices should have Classification {string}")
    public void all_displayed_practices_should_have_classification(String classification) {
        Assert.assertTrue(getSearchPracticePage().doAllRowsContainText(classification),
                "Expected all displayed practices to have Classification: " + classification);
    }

    @Then("all displayed practices should have Organization Type {string}")
    public void all_displayed_practices_should_have_organization_type(String organizationType) {
        Assert.assertTrue(getSearchPracticePage().doAllRowsContainText(organizationType),
                "Expected all displayed practices to have Organization Type: " + organizationType);
    }

    @Then("all displayed practices should belong to City {string}")
    public void all_displayed_practices_should_belong_to_city(String city) {
        Assert.assertTrue(getSearchPracticePage().doAllRowsContainText(city),
                "Expected all displayed practices to belong to City: " + city);
    }

    @Then("all displayed practices should belong to Governorate {string}")
    public void all_displayed_practices_should_belong_to_governorate(String governorate) {
        Assert.assertTrue(getSearchPracticePage().doAllRowsContainText(governorate),
                "Expected all displayed practices to belong to Governorate: " + governorate);
    }

    @Then("matching practices with Postal Code {string} should be displayed")
    public void matching_practices_with_postal_code_should_be_displayed(String postalCode) {
        Assert.assertTrue(getSearchPracticePage().doAllRowsContainText(postalCode),
                "Expected displayed practices to match Postal Code: " + postalCode);
    }

    @Then("only practices matching all entered criteria should be displayed")
    public void only_practices_matching_all_entered_criteria_should_be_displayed() {
        SearchPracticePage page = getSearchPracticePage();
        Assert.assertTrue(page.hasSearchResults(),
                "Expected at least one practice matching all entered criteria");
        if (enteredPracticeName != null) {
            Assert.assertTrue(page.doAllRowsContainText(enteredPracticeName),
                    "Displayed rows did not all match Practice Name: " + enteredPracticeName);
        }
        if (selectedClassification != null) {
            Assert.assertTrue(page.doAllRowsContainText(selectedClassification),
                    "Displayed rows did not all match Classification: " + selectedClassification);
        }
        if (selectedOrganizationType != null) {
            Assert.assertTrue(page.doAllRowsContainText(selectedOrganizationType),
                    "Displayed rows did not all match Organization Type: " + selectedOrganizationType);
        }
        if (enteredPostalCode != null) {
            Assert.assertTrue(page.doAllRowsContainText(enteredPostalCode),
                    "Displayed rows did not all match Postal Code: " + enteredPostalCode);
        }
    }

    // -------------------------------------------------------------------------
    // Verification Steps - MP009 to MP011 (Negative)
    // -------------------------------------------------------------------------

    @Then("application should follow configured empty search behavior")
    public void application_should_follow_configured_empty_search_behavior() {
        SearchPracticePage page = getSearchPracticePage();
        boolean handled = page.hasSearchResults()
                || page.isValidationMessageDisplayed()
                || page.isNoRecordsMessageDisplayed();
        Assert.assertTrue(handled,
                "Expected configured empty search results, validation message, or empty state");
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
        Assert.assertTrue(getSearchPracticePage().isInvalidPostalCodeHandled(enteredPostalCode),
                "Invalid Postal Code '" + enteredPostalCode + "' was not rejected or handled cleanly");
    }

    // -------------------------------------------------------------------------
    // Verification Steps - MP012 (Reset)
    // -------------------------------------------------------------------------

    @Then("Practice Name should be empty")
    public void practice_name_should_be_empty() {
        Assert.assertTrue(getSearchPracticePage().getPracticeNameValue().isEmpty(),
                "Expected Practice Name field to be empty after Reset");
    }

    @Then("City should be empty")
    public void city_should_be_empty() {
        Assert.assertTrue(getSearchPracticePage().getCityValue().isEmpty(),
                "Expected City field to be empty after Reset");
    }

    @Then("Postal Code should be empty")
    public void postal_code_should_be_empty() {
        Assert.assertTrue(getSearchPracticePage().getPostalCodeValue().isEmpty(),
                "Expected Postal Code field to be empty after Reset");
    }

    @Then("Classification should return to default")
    public void classification_should_return_to_default() {
        SearchPracticePage page = getSearchPracticePage();
        Assert.assertTrue(page.isDropdownAtDefault(page.getSelectedClassification()),
                "Expected Classification dropdown to return to default after Reset");
    }

    @Then("Organization Type should return to default")
    public void organization_type_should_return_to_default() {
        SearchPracticePage page = getSearchPracticePage();
        Assert.assertTrue(page.isDropdownAtDefault(page.getSelectedOrganizationType()),
                "Expected Organization Type dropdown to return to default after Reset");
    }

    @Then("Governorate should return to default")
    public void governorate_should_return_to_default() {
        SearchPracticePage page = getSearchPracticePage();
        Assert.assertTrue(page.isDropdownAtDefault(page.getSelectedGovernorate()),
                "Expected Governorate dropdown to return to default after Reset");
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
        SearchPracticePage page = getSearchPracticePage();
        this.pageTwoRecords = page.getSearchResultRowTexts();
        Assert.assertFalse(this.pageTwoRecords.isEmpty(),
                "Expected practice records on next page");
        if (this.navigatedToNextPage) {
            Assert.assertNotEquals(this.pageTwoRecords, this.pageOneRecords,
                    "Expected next page to display a different set of practice records");
        }
    }

    @Then("previous page records should be displayed")
    public void previous_page_records_should_be_displayed() {
        Assert.assertFalse(this.returnedPageOneRecords.isEmpty(),
                "Expected previous page records to be displayed");
        if (this.navigatedToNextPage) {
            Assert.assertEquals(this.returnedPageOneRecords, this.pageOneRecords,
                    "Returning to previous page did not restore original page 1 records");
        }
    }

    @Then("duplicate or missing records should not occur")
    public void duplicate_or_missing_records_should_not_occur() {
        SearchPracticePage page = getSearchPracticePage();
        Assert.assertFalse(page.hasDuplicateRows(this.returnedPageOneRecords),
                "Duplicate records detected after pagination");
        Assert.assertEquals(this.returnedPageOneRecords.size(), this.pageOneRecords.size(),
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
