package com.egypt.step;

import java.util.Map;

import org.testng.Assert;

import com.egypt.page.ModifyPracticeProfilePage;
import com.egypt.page.SearchPracticePage;
import com.egypt.utills.BaseClass;

import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

public class TC006_ModifyPracticeProfile_StepDefination extends BaseClass {

    private SearchPracticePage searchPracticePage;
    private ModifyPracticeProfilePage modifyProfilePage;

    private String selectedPracticeName;
    private String stepBeforeNext;
    private String enteredPhone;
    private String enteredDiscount;
    private Map<String, String> enteredHqAddress;

    private SearchPracticePage getSearchPracticePage() {
        if (searchPracticePage == null) {
            searchPracticePage = new SearchPracticePage(driver);
        }
        return searchPracticePage;
    }

    private ModifyPracticeProfilePage getModifyProfilePage() {
        if (modifyProfilePage == null) {
            modifyProfilePage = new ModifyPracticeProfilePage(driver);
        }
        return modifyProfilePage;
    }

    // -------------------------------------------------------------------------
    // Background Steps
    // (user launches the application & user logs in with valid credentials
    //  are reused from TC003_SearchPatient_StepDefination)
    // -------------------------------------------------------------------------

    @Given("user opens Modify Practice")
    public void user_opens_modify_practice() {
        searchPracticePage = new SearchPracticePage(driver);
        searchPracticePage.navigateToSearchModifyPractice();
    }

    @Given("user searches for Practice Name {string}")
    public void user_searches_for_practice_name(String practiceName) {
        this.selectedPracticeName = practiceName;
        SearchPracticePage page = getSearchPracticePage();
        page.enterPracticeName(practiceName);
        page.clickSearchPractices();
    }

    @Given("user clicks Edit for the selected practice")
    public void user_clicks_edit_for_the_selected_practice() {
        getSearchPracticePage().clickEditForPractice(selectedPracticeName);
    }

    @Given("Modify Profile page is displayed")
    public void modify_profile_page_is_displayed() {
        Assert.assertTrue(getSearchPracticePage().isModifyProfilePageDisplayed(),
                "Modify Profile page is not displayed");
    }

    // -------------------------------------------------------------------------
    // MP015 - Company Profile
    // -------------------------------------------------------------------------

    @When("user opens Company Profile tab")
    public void user_opens_company_profile_tab() {
        getModifyProfilePage().openCompanyProfileTab();
    }

    @Then("Practice Legal Name should be displayed")
    public void practice_legal_name_should_be_displayed() {
        Assert.assertTrue(getModifyProfilePage().isPracticeLegalNameDisplayed(),
                "Practice Legal Name field should be displayed");
    }

    @Then("Network Type should be displayed")
    public void network_type_should_be_displayed() {
        Assert.assertTrue(getModifyProfilePage().isNetworkTypeDisplayed(),
                "Network Type field should be displayed");
    }

    @Then("Classification should be displayed")
    public void classification_should_be_displayed() {
        Assert.assertTrue(getModifyProfilePage().isClassificationDisplayed(),
                "Classification field should be displayed");
    }

    @Then("saved practice identification details should be loaded")
    public void saved_practice_identification_details_should_be_loaded() {
        Assert.assertTrue(getModifyProfilePage().areSavedIdentificationDetailsLoaded(),
                "Saved practice identification details were not loaded");
    }

    // -------------------------------------------------------------------------
    // MP016 & MP017 - Mandatory Company Profile Fields
    // -------------------------------------------------------------------------

    @When("user clears Practice Legal Name")
    public void user_clears_practice_legal_name() {
        ModifyPracticeProfilePage page = getModifyProfilePage();
        this.stepBeforeNext = page.getActiveStepTitle();
        page.clearPracticeLegalName();
    }

    @When("user clicks Next Step")
    public void user_clicks_next_step() {
        getModifyProfilePage().clickNextStep();
    }

    @Then("Practice Legal Name mandatory validation should appear")
    public void practice_legal_name_mandatory_validation_should_appear() {
        ModifyPracticeProfilePage page = getModifyProfilePage();
        Assert.assertTrue(page.hasFieldError("Legal Name") || page.isValidationErrorDisplayed(),
                "Expected mandatory validation error for Practice Legal Name");
    }

    @Then("user should not proceed to the next step")
    public void user_should_not_proceed_to_the_next_step() {
        ModifyPracticeProfilePage page = getModifyProfilePage();
        String currentStep = page.getActiveStepTitle();
        if (stepBeforeNext != null && !stepBeforeNext.isEmpty() && !currentStep.isEmpty()) {
            Assert.assertEquals(currentStep, stepBeforeNext,
                    "User should remain on the same step when mandatory validation fails");
        } else {
            Assert.assertTrue(page.isPracticeLegalNameDisplayed(),
                    "User should remain on Company Profile step when validation fails");
        }
    }

    @When("user clears Classification if clearing is supported")
    public void user_clears_classification_if_clearing_is_supported() {
        getModifyProfilePage().clearClassificationIfSupported();
    }

    @Then("Classification mandatory validation should appear")
    public void classification_mandatory_validation_should_appear() {
        ModifyPracticeProfilePage page = getModifyProfilePage();
        if (page.isClassificationClearSupported()) {
            Assert.assertTrue(page.hasFieldError("Classification") || page.isValidationErrorDisplayed(),
                    "Expected mandatory validation error for Classification");
        } else {
            Assert.assertTrue(page.isClassificationDisplayed(),
                    "Classification does not allow clearing to empty (enforced at UI level)");
        }
    }

    // -------------------------------------------------------------------------
    // MP018 & MP019 - Address Details & Copy Address
    // -------------------------------------------------------------------------

    @Then("Headquarters Address details should be displayed")
    public void headquarters_address_details_should_be_displayed() {
        Assert.assertTrue(getModifyProfilePage().isHeadquartersAddressDisplayed(),
                "Headquarters Address details should be displayed");
    }

    @Then("Billing Address details should be displayed")
    public void billing_address_details_should_be_displayed() {
        Assert.assertTrue(getModifyProfilePage().isBillingAddressDisplayed(),
                "Billing Address details should be displayed");
    }

    @Then("address values should be associated with correct fields")
    public void address_values_should_be_associated_with_correct_fields() {
        Assert.assertTrue(getModifyProfilePage().areAddressFieldsAssociatedCorrectly(),
                "Headquarters and Billing address fields are not properly mapped");
    }

    @When("user enters Headquarters Address details")
    public void user_enters_headquarters_address_details(DataTable dataTable) {
        this.enteredHqAddress = dataTable.asMap(String.class, String.class);
        getModifyProfilePage().enterHeadquartersAddressDetails(this.enteredHqAddress);
    }

    @When("user clicks Copy Address to Billing")
    public void user_clicks_copy_address_to_billing() {
        getModifyProfilePage().clickCopyAddressToBilling();
    }

    @Then("Billing Address should contain the copied address values")
    public void billing_address_should_contain_the_copied_address_values() {
        String expectedAddress = enteredHqAddress != null ? enteredHqAddress.get("address") : "";
        String actualBillingAddress = getModifyProfilePage().getBillingAddressValue();
        Assert.assertTrue(actualBillingAddress.toLowerCase().contains(expectedAddress.toLowerCase()),
                "Expected Billing Address to contain '" + expectedAddress + "' but found '" + actualBillingAddress + "'");
    }

    @Then("Billing City should be {string}")
    public void billing_city_should_be(String expectedCity) {
        Assert.assertEquals(getModifyProfilePage().getBillingCityValue(), expectedCity,
                "Billing City did not match copied Headquarters City");
    }

    @Then("Billing Postal Code should be {string}")
    public void billing_postal_code_should_be(String expectedZip) {
        Assert.assertEquals(getModifyProfilePage().getBillingPostalCodeValue(), expectedZip,
                "Billing Postal Code did not match copied Headquarters Postal Code");
    }

    // -------------------------------------------------------------------------
    // MP022, MP023, MP025, MP026 - Phone, Email & Discount Validation
    // -------------------------------------------------------------------------

    @When("user enters Phone Number {string}")
    public void user_enters_phone_number(String phone) {
        this.enteredPhone = phone;
        getModifyProfilePage().enterPhoneNumber(phone);
    }

    @Then("phone number should be validated according to configured rules")
    public void phone_number_should_be_validated_according_to_configured_rules() {
        Assert.assertTrue(getModifyProfilePage().isPhoneValidated(enteredPhone),
                "Phone number '" + enteredPhone + "' was not validated according to configured rules");
    }

    @When("user enters Email Address {string}")
    public void user_enters_email_address(String email) {
        getModifyProfilePage().enterEmailAddress(email);
    }

    @Then("invalid email validation should be displayed")
    public void invalid_email_validation_should_be_displayed() {
        ModifyPracticeProfilePage page = getModifyProfilePage();
        Assert.assertTrue(page.hasFieldError("Email") || page.isValidationErrorDisplayed(),
                "Expected invalid email validation error to be displayed");
    }

    @When("user enters Local Medicine Discount {string}")
    public void user_enters_local_medicine_discount(String discount) {
        this.enteredDiscount = discount;
        getModifyProfilePage().enterLocalMedicineDiscount(discount);
    }

    @Then("negative discount value should be rejected")
    public void negative_discount_value_should_be_rejected() {
        Assert.assertTrue(getModifyProfilePage().isNegativeDiscountRejected(),
                "Negative Local Medicine Discount should be rejected");
    }

    @Then("discount should be validated according to configured maximum")
    public void discount_should_be_validated_according_to_configured_maximum() {
        Assert.assertTrue(getModifyProfilePage().isDiscountValidatedForMax(enteredDiscount),
                "Local Medicine Discount '" + enteredDiscount + "' was not validated against configured maximum");
    }

    // -------------------------------------------------------------------------
    // MP030 - Management Profile Mandatory Fields
    // -------------------------------------------------------------------------

    @When("user opens Management Profile")
    public void user_opens_management_profile() {
        getModifyProfilePage().openManagementProfileTab();
    }

    @When("user clears mandatory field {string}")
    public void user_clears_mandatory_field(String field) {
        getModifyProfilePage().clearManagementMandatoryField(field);
    }

    @Then("mandatory validation should appear for {string}")
    public void mandatory_validation_should_appear_for(String field) {
        ModifyPracticeProfilePage page = getModifyProfilePage();
        Assert.assertTrue(page.hasFieldError(field) || page.isValidationErrorDisplayed(),
                "Expected mandatory validation error for Management Profile field: " + field);
    }

    // -------------------------------------------------------------------------
    // MP047 & MP048 - Update Profile & Persistence
    // -------------------------------------------------------------------------

    @When("user updates Footer Message to {string}")
    public void user_updates_footer_message_to(String message) {
        getModifyProfilePage().updateFooterMessage(message);
    }

    @When("user clicks Update Profile")
    public void user_clicks_update_profile() {
        getModifyProfilePage().clickUpdateProfile();
    }

    @Then("Practice Profile should be updated successfully")
    public void practice_profile_should_be_updated_successfully() {
        ModifyPracticeProfilePage page = getModifyProfilePage();
        Assert.assertFalse(page.isValidationErrorDisplayed(),
                "Unexpected validation error while updating Practice Profile");
    }

    @Then("success confirmation message should be displayed")
    public void success_confirmation_message_should_be_displayed() {
        Assert.assertTrue(getModifyProfilePage().isSuccessConfirmationDisplayed(),
                "Expected success confirmation message after updating Practice Profile");
    }

    @When("user navigates back to Practice search")
    public void user_navigates_back_to_practice_search() {
        getModifyProfilePage().navigateBackToPracticeSearch();
    }

    @When("user opens the selected practice")
    public void user_opens_the_selected_practice() {
        getSearchPracticePage().clickEditForPractice(selectedPracticeName);
    }

    @Then("Footer Message should display {string}")
    public void footer_message_should_display(String expectedMessage) {
        Assert.assertEquals(getModifyProfilePage().getFooterMessageValue(), expectedMessage,
                "Updated Footer Message did not persist after reopening Practice Profile");
    }
}
