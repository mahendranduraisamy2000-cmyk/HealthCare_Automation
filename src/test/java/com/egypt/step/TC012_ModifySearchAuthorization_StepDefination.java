package com.egypt.step;

import java.util.List;

import org.testng.Assert;

import com.egypt.page.ModifySearchAuthorizationPage;
import com.egypt.utills.BaseClass;
import com.egypt.utills.ConfigReader;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

public class TC012_ModifySearchAuthorization_StepDefination extends BaseClass {

    private ModifySearchAuthorizationPage searchAuthPage;

    private String enteredPatientId;
    private String enteredNationalId;
    private String enteredFirstName;

    private ModifySearchAuthorizationPage getPage() {
        if (searchAuthPage == null) {
            searchAuthPage = new ModifySearchAuthorizationPage(driver);
        }
        return searchAuthPage;
    }

    // -------------------------------------------------------------------------
    // Background Navigation
    // (user launches the application & user logs in with valid credentials
    //  are reused from TC003_SearchPatient_StepDefination)
    // -------------------------------------------------------------------------

    @Given("user navigates to the Modify Search Authorization page")
    public void user_navigates_to_the_modify_search_authorization_page() {
        searchAuthPage = new ModifySearchAuthorizationPage(driver);
        searchAuthPage.navigateToSearchAuthorizationPage();
    }

    // -------------------------------------------------------------------------
    // Input & Action Steps
    // -------------------------------------------------------------------------

    @When("user enters authorization Patient ID {string}")
    public void user_enters_authorization_patient_id(String patientId) {
        String resolved = ConfigReader.resolve(patientId);
        this.enteredPatientId = resolved;
        getPage().enterPatientId(resolved);
    }

    @When("user enters authorization National ID {string}")
    public void user_enters_authorization_national_id(String nationalId) {
        String resolved = ConfigReader.resolve(nationalId);
        this.enteredNationalId = resolved;
        getPage().enterNationalId(resolved);
    }

    @When("user enters authorization First Name {string}")
    public void user_enters_authorization_first_name(String firstName) {
        String resolved = ConfigReader.resolve(firstName);
        this.enteredFirstName = resolved;
        getPage().enterFirstName(resolved);
    }

    @When("user enters authorization Last Name {string}")
    public void user_enters_authorization_last_name(String lastName) {
        getPage().enterLastName(ConfigReader.resolve(lastName));
    }

    @When("user enters authorization User Name {string}")
    public void user_enters_authorization_user_name(String username) {
        getPage().enterUsername(ConfigReader.resolve(username));
    }

    @When("user selects authorization Order by {string}")
    public void user_selects_authorization_order_by(String option) {
        getPage().selectOrderBy(ConfigReader.resolve(option));
    }

    @When("user clicks authorization Search button")
    public void user_clicks_authorization_search_button() {
        getPage().clickSearchButton();
    }

    @When("user clicks authorization Search button multiple times rapidly")
    public void user_clicks_authorization_search_button_multiple_times_rapidly() {
        getPage().clickSearchButtonMultipleTimes(3);
    }

    @When("user clicks authorization Clear button")
    public void user_clicks_authorization_clear_button() {
        getPage().clickClearButton();
        this.enteredPatientId = null;
        this.enteredNationalId = null;
        this.enteredFirstName = null;
    }

    @When("user clicks authorization Go Back button")
    public void user_clicks_authorization_go_back_button() {
        getPage().clickGoBackButton();
    }

    // -------------------------------------------------------------------------
    // Positive Verification Steps
    // -------------------------------------------------------------------------

    @Then("Modify Search Authorization page should be displayed")
    public void modify_search_authorization_page_should_be_displayed() {
        Assert.assertTrue(getPage().isSearchAuthorizationPageDisplayed(),
                "Modify Search Authorization page is not displayed at /authorization/search");
    }

    @Then("all Modify Search Authorization fields and table headers should be visible")
    public void all_modify_search_authorization_fields_and_table_headers_should_be_visible() {
        Assert.assertTrue(getPage().areAllFieldsAndHeadersVisible(),
                "Not all Modify Search Authorization form controls and expected table headers are visible");
    }

    @Then("Modify Search Authorization Order by dropdown should default to {string}")
    public void modify_search_authorization_order_by_dropdown_should_default_to(String expectedDefault) {
        Assert.assertEquals(getPage().getSelectedOrderBy(), expectedDefault,
                "Order by dropdown did not default to expected option");
    }

    @Then("matching authorization for {string} with Auth No {string} and Auth ID {string} should be displayed")
    public void matching_authorization_with_auth_details_should_be_displayed(
            String fullName, String authNo, String authId) {
        ModifySearchAuthorizationPage page = getPage();
        String name = ConfigReader.resolve(fullName);
        String no = ConfigReader.resolve(authNo);
        String id = ConfigReader.resolve(authId);
        Assert.assertTrue(page.isMatchingTextInResults(name),
                "Expected patient '" + name + "' in Modify Search Authorization results");
        Assert.assertTrue(page.isMatchingTextInResults(no),
                "Expected Auth No '" + no + "' in Modify Search Authorization results");
        Assert.assertTrue(page.isMatchingTextInResults(id),
                "Expected Authorization ID '" + id + "' in Modify Search Authorization results");
    }

    @Then("matching authorization for {string} should be displayed")
    public void matching_authorization_for_should_be_displayed(String fullName) {
        String expected = ConfigReader.resolve(fullName);
        Assert.assertTrue(getPage().isMatchingTextInResults(expected),
                "Expected authorization record for '" + expected + "' to be displayed");
    }

    @Then("all displayed authorization records should match {string}")
    public void all_displayed_authorization_records_should_match(String expectedText) {
        String expected = ConfigReader.resolve(expectedText);
        Assert.assertTrue(getPage().doAllRowsContainText(expected),
                "Expected all displayed authorization rows to match: " + expected);
    }

    @Then("authorization search results should be displayed cleanly")
    public void authorization_search_results_should_be_displayed_cleanly() {
        ModifySearchAuthorizationPage page = getPage();
        Assert.assertTrue(page.hasNoServerError(), "Unexpected server error during authorization search");
        Assert.assertTrue(page.hasResults(), "Expected active authorization records to be displayed");
    }

    @Then("all Modify Search Authorization fields should be cleared")
    public void all_modify_search_authorization_fields_should_be_cleared() {
        Assert.assertTrue(getPage().areAllFieldsCleared(),
                "Expected all Modify Search Authorization inputs to be empty and Order by reset to 'Patient Id'");
    }

    @Then("only authorization records for Patient ID {string} should be displayed")
    public void only_authorization_records_for_patient_id_should_be_displayed(String patientId) {
        String expected = ConfigReader.resolve(patientId);
        Assert.assertTrue(getPage().doAllRowsContainText(expected),
                "Expected all displayed authorization rows to belong exclusively to Patient ID: " + expected);
    }

    @Then("multiple authorization records should be displayed without duplicates")
    public void multiple_authorization_records_should_be_displayed_without_duplicates() {
        ModifySearchAuthorizationPage page = getPage();
        List<String> rows = page.getResultRowTexts();
        Assert.assertTrue(rows.size() >= 2,
                "Expected multiple active authorization rows for patient, found: " + rows.size());
        Assert.assertFalse(page.hasDuplicateResultRows(),
                "Duplicate authorization records were displayed");
    }

    @Then("user should be navigated away from Modify Search Authorization page")
    public void user_should_be_navigated_away_from_modify_search_authorization_page() {
        String currentUrl = getApplnUrl();
        Assert.assertFalse(currentUrl != null && currentUrl.toLowerCase().contains("/authorization/search"),
                "Expected Go Back to leave /authorization/search, but stayed at: " + currentUrl);
    }

    // -------------------------------------------------------------------------
    // Negative, Security, Boundary & Edge Verification Steps
    // -------------------------------------------------------------------------

    @Then("no authorization records should be displayed with empty state message")
    public void no_authorization_records_should_be_displayed_with_empty_state_message() {
        ModifySearchAuthorizationPage page = getPage();
        Assert.assertTrue(page.hasNoServerError(), "Unexpected server error for negative authorization search");
        Assert.assertFalse(page.hasResults(), "Expected zero authorization rows for non-matching criteria");
        Assert.assertTrue(page.isEmptyStateMessageDisplayed(),
                "Expected 'No authorizations matched search criteria.' message to be displayed");
    }

    @Then("invalid authorization National ID should be rejected or show no results")
    public void invalid_authorization_national_id_should_be_rejected_or_show_no_results() {
        ModifySearchAuthorizationPage page = getPage();
        Assert.assertTrue(page.hasNoServerError(), "Server error on invalid National ID");
        Assert.assertFalse(page.hasResults(), "Expected zero records for invalid National ID");
        boolean rejected = page.isValidationMessageDisplayed()
                || page.isEmptyStateMessageDisplayed()
                || (enteredNationalId != null && !enteredNationalId.equals(page.getNationalIdValue()));
        Assert.assertTrue(rejected, "Invalid National ID should be rejected or display empty/validation feedback");
    }

    @Then("invalid authorization input should be rejected or return no records")
    public void invalid_authorization_input_should_be_rejected_or_return_no_records() {
        ModifySearchAuthorizationPage page = getPage();
        Assert.assertTrue(page.hasNoServerError(), "Server error on invalid input");
        boolean rejected = !page.hasResults()
                || page.isValidationMessageDisplayed()
                || page.isEmptyStateMessageDisplayed()
                || (enteredPatientId != null && !enteredPatientId.equals(page.getPatientIdValue()))
                || (enteredFirstName != null && !enteredFirstName.equals(page.getFirstNameValue()));
        Assert.assertTrue(rejected, "Invalid input should be rejected or return zero authorization records");
    }

    @Then("authorization search should handle malicious input safely with no records")
    public void authorization_search_should_handle_malicious_input_safely_with_no_records() {
        ModifySearchAuthorizationPage page = getPage();
        Assert.assertTrue(page.hasNoServerError(), "Malicious payload caused a server error");
        Assert.assertFalse(page.hasResults(), "Malicious payload must not return unauthorized records");
    }

    @Then("authorization boundary input should be handled safely without server error")
    public void authorization_boundary_input_should_be_handled_safely_without_server_error() {
        ModifySearchAuthorizationPage page = getPage();
        Assert.assertTrue(page.hasNoServerError(), "Boundary input caused a server error");
        Assert.assertTrue(page.isSearchAuthorizationPageDisplayed(),
                "Modify Search Authorization page should remain stable after boundary search");
    }

    @Then("authorization National ID length should be validated safely")
    public void authorization_national_id_length_should_be_validated_safely() {
        Assert.assertTrue(getPage().isNationalIdLengthValidated(enteredNationalId),
                "National ID boundary input '" + enteredNationalId + "' was not validated safely");
    }

    @Then("authorization text search {string} should follow configured matching rules")
    public void authorization_text_search_should_follow_configured_matching_rules(String inputText) {
        ModifySearchAuthorizationPage page = getPage();
        String expected = ConfigReader.resolve(inputText).trim();
        Assert.assertTrue(page.hasNoServerError(), "Unexpected server error on case/partial text search");
        if (page.hasResults()) {
            Assert.assertTrue(page.doAllRowsContainText(expected),
                    "Displayed authorization rows did not match search text: " + expected);
        } else {
            Assert.assertTrue(page.isEmptyStateMessageDisplayed(),
                    "Expected matching rows or empty-state message for search text: " + expected);
        }
    }
}
