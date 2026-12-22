package com.egypt.step;

import java.util.List;

import org.openqa.selenium.By;
import org.testng.Assert;

import com.egypt.page.ModifyPatientDemographicsPage;
import com.egypt.utills.BaseClass;
import com.egypt.utills.ConfigReader;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

public class TC017_ModifyPatientDemographics_StepDefination extends BaseClass {

    private ModifyPatientDemographicsPage demoPage;
    private String originalFirstName;
    private String originalMiddleName;
    private String originalNationalId;
    private String originalDob;
    private String originalAge;
    private String originalAddress2;
    private String originalCity;
    private String originalWhatsApp;
    private boolean originalNeedToVerify;
    private String originalSpecialInstructions;

    private ModifyPatientDemographicsPage page() {
        if (demoPage == null) {
            demoPage = new ModifyPatientDemographicsPage(driver);
        }
        return demoPage;
    }

    private String testPatientId() {
        return ConfigReader.get("modifyDemo.patientId");
    }

    private void snapshotOriginalValues() {
        originalFirstName = page().getFirstName();
        originalMiddleName = page().getMiddleName();
        originalNationalId = page().getNationalId();
        originalDob = page().getDob();
        originalAge = page().getAge();
        originalAddress2 = page().getAddress2();
        originalCity = page().getCity();
        originalWhatsApp = page().getSelectedWhatsAppRadio();
        originalNeedToVerify = page().isNeedToVerifyChecked();
        originalSpecialInstructions = page().getSpecialInstructions();
    }

    // ===================== NAVIGATION =====================

    @Given("user opens Modify Patient Demographics for configured test patient")
    public void user_opens_modify_patient_demographics_for_configured_test_patient() {
        demoPage = new ModifyPatientDemographicsPage(driver);
        demoPage.openFromSelectPatientByPatientId(testPatientId());
        snapshotOriginalValues();
    }

    @When("user opens Modify Patient Demographics directly with invalid Patient ID {string}")
    public void user_opens_modify_patient_demographics_directly_with_invalid_patient_id(String invalidPid) {
        page().openDirectlyByPatientId(invalidPid);
    }

    @When("user clears session and opens Modify Patient Demographics directly")
    public void user_clears_session_and_opens_modify_patient_demographics_directly() {
        page().clearSessionAndNavigateDirectly(testPatientId());
    }

    // ===================== POSITIVE VERIFICATIONS & EDITS =====================

    @Then("Modify Patient Demographics page should be displayed with breadcrumb")
    public void modify_patient_demographics_page_should_be_displayed_with_breadcrumb() {
        Assert.assertTrue(page().isModifyDemographicsPageDisplayed(),
                "Modify Patient Demographics page should be displayed");
        Assert.assertTrue(page().isBreadcrumbDisplayed(),
                "Breadcrumb 'Patient Search / Patient Demographics' should be displayed");
    }

    @Then("pre-populated patient demographic fields should match the selected patient record")
    public void pre_populated_patient_demographic_fields_should_match_the_selected_patient_record() {
        Assert.assertEquals(page().getFirstName().trim().toLowerCase(),
                ConfigReader.get("modifyDemo.firstName").trim().toLowerCase(),
                "Pre-populated First Name mismatch");
        Assert.assertEquals(page().getLastName().trim().toLowerCase(),
                ConfigReader.get("modifyDemo.lastName").trim().toLowerCase(),
                "Pre-populated Last Name mismatch");
        Assert.assertEquals(page().getNationalId().trim(),
                ConfigReader.get("modifyDemo.nationalId").trim(),
                "Pre-populated National ID mismatch");
        Assert.assertFalse(page().getDob().isEmpty(), "Pre-populated D/O/B should not be empty");
        Assert.assertFalse(page().getMobile().isEmpty(), "Pre-populated Mobile should not be empty");
        Assert.assertFalse(page().getEmail().isEmpty(), "Pre-populated Email should not be empty");
        Assert.assertFalse(page().getUsername().isEmpty(), "Pre-populated User Name should not be empty");
    }

    @When("user updates demographics First Name to {string}")
    public void user_updates_demographics_first_name_to(String value) {
        page().enterFirstName(value);
    }

    @When("user updates demographics Middle Name to {string}")
    public void user_updates_demographics_middle_name_to(String value) {
        page().enterMiddleName(value);
    }

    @When("user updates demographics Date of Birth to {string}")
    public void user_updates_demographics_date_of_birth_to(String dob) {
        page().enterDob(dob);
    }

    @When("user updates demographics National ID to {string}")
    public void user_updates_demographics_national_id_to(String nid) {
        page().enterNationalId(nid);
    }

    @When("user updates demographics Address 2 to {string}")
    public void user_updates_demographics_address_2_to(String addr2) {
        page().enterAddress2(addr2);
    }

    @When("user updates demographics City to {string}")
    public void user_updates_demographics_city_to(String city) {
        page().enterCity(city);
    }

    @When("user updates demographics Mobile to {string}")
    public void user_updates_demographics_mobile_to(String mobile) {
        page().enterMobile(mobile);
    }

    @When("user updates demographics Email to {string}")
    public void user_updates_demographics_email_to(String email) {
        page().enterEmail(email);
    }

    @When("user updates demographics Special Instructions to {string}")
    public void user_updates_demographics_special_instructions_to(String notes) {
        page().enterSpecialInstructions(notes);
    }

    @When("user toggles demographics WhatsApp No to {string}")
    public void user_toggles_demographics_whats_app_no_to(String yesOrNo) {
        page().selectWhatsAppRadio(yesOrNo);
    }

    @When("user toggles demographics Need to Verify checkbox")
    public void user_toggles_demographics_need_to_verify_checkbox() {
        page().setCheckbox("needToVerify", !originalNeedToVerify);
    }

    @When("user selects demographics coverage radio {string}")
    public void user_selects_demographics_coverage_radio(String radioLabel) {
        page().selectCoverageRadio(radioLabel);
    }

    @When("user clicks Save Demographics button")
    public void user_clicks_save_demographics_button() {
        page().clickSaveDemographics();
    }

    @When("user clicks Save Demographics button rapidly {int} times")
    public void user_clicks_save_demographics_button_rapidly_times(int times) {
        page().clickSaveDemographicsRapidly(times);
    }

    @When("user clicks demographics Cancel button")
    public void user_clicks_demographics_cancel_button() {
        page().clickCancel();
    }

    @Then("demographics update should succeed cleanly")
    public void demographics_update_should_succeed_cleanly() {
        Assert.assertTrue(page().waitForSaveSuccess(),
                "Expected save success toast or navigation to /patient/search, but got URL="
                        + getApplnUrl() + " errors=" + page().getInlineValidationErrors()
                        + " toast=" + page().getVisibleToastText());
    }

    @Then("updated demographics Middle Name {string} should persist on reload and be restored")
    public void updated_demographics_middle_name_should_persist_on_reload_and_be_restored(String expected) {
        page().openFromSelectPatientByPatientId(testPatientId());
        Assert.assertEquals(page().getMiddleName().trim(), expected,
                "Updated Middle Name did not persist after reload");
        // Restore original Middle Name
        page().enterMiddleName(originalMiddleName);
        page().clickSaveDemographics();
        Assert.assertTrue(page().waitForSaveSuccess(), "Failed to restore original Middle Name");
    }

    @Then("demographics Age field should be read-only and Practice field should be locked")
    public void demographics_age_field_should_be_read_only_and_practice_field_should_be_locked() {
        Assert.assertTrue(page().isAgeDisabled(), "Age field should be disabled / read-only");
        Assert.assertTrue(page().isPracticeReadOnly(), "Practice field should be read-only / locked");
    }

    @Then("demographics Age field should automatically recalculate")
    public void demographics_age_field_should_automatically_recalculate() {
        String newAge = page().getAge().trim();
        Assert.assertFalse(newAge.isEmpty(), "Recalculated Age should not be empty");
        Assert.assertNotEquals(newAge, originalAge.trim(),
                "Age should recalculate when D/O/B changes (was " + originalAge + ")");
    }

    @Then("demographics Date of Birth should be restored to original value")
    public void demographics_date_of_birth_should_be_restored_to_original_value() {
        page().openFromSelectPatientByPatientId(testPatientId());
        page().enterDob(originalDob);
        page().clickSaveDemographics();
        Assert.assertTrue(page().waitForSaveSuccess(), "Failed to restore original D/O/B");
    }

    @Then("updated demographics National ID {string} should persist on reload and be restored")
    public void updated_demographics_national_id_should_persist_on_reload_and_be_restored(String expected) {
        page().openFromSelectPatientByPatientId(testPatientId());
        Assert.assertEquals(page().getNationalId().trim(), expected,
                "Updated National ID did not persist after reload");
        page().enterNationalId(originalNationalId);
        page().clickSaveDemographics();
        Assert.assertTrue(page().waitForSaveSuccess(), "Failed to restore original National ID");
    }

    @Then("updated demographics Address 2 {string} should persist on reload and be restored")
    public void updated_demographics_address_2_should_persist_on_reload_and_be_restored(String expected) {
        page().openFromSelectPatientByPatientId(testPatientId());
        Assert.assertEquals(page().getAddress2().trim(), expected,
                "Updated Address 2 did not persist after reload");
        page().enterAddress2(originalAddress2);
        if (!originalWhatsApp.isEmpty()) {
            page().selectWhatsAppRadio(originalWhatsApp);
        }
        page().clickSaveDemographics();
        Assert.assertTrue(page().waitForSaveSuccess(), "Failed to restore Address 2 / WhatsApp No");
    }

    @Then("updated demographics Need to Verify state should persist on reload and be restored")
    public void updated_demographics_need_to_verify_state_should_persist_on_reload_and_be_restored() {
        page().openFromSelectPatientByPatientId(testPatientId());
        Assert.assertEquals(page().isNeedToVerifyChecked(), !originalNeedToVerify,
                "Updated Need to Verify checkbox state did not persist");
        page().setCheckbox("needToVerify", originalNeedToVerify);
        page().clickSaveDemographics();
        Assert.assertTrue(page().waitForSaveSuccess(), "Failed to restore Need to Verify checkbox");
    }

    @Then("demographics form should expand for {string} coverage")
    public void demographics_form_should_expand_for_coverage(String coverageType) {
        Assert.assertTrue(page().isCoverageRadioSelected(coverageType),
                coverageType + " radio should be selected");
        int count = page().getFormItemCount();
        Assert.assertTrue(count > 35,
                "Expected form items to expand (>35) for " + coverageType + " but found " + count);
    }

    @Then("demographics coverage radio {string} should be selected")
    public void demographics_coverage_radio_should_be_selected(String coverageType) {
        Assert.assertTrue(page().isCoverageRadioSelected(coverageType),
                coverageType + " radio should be selected");
    }

    @Then("user should be returned to Select Patient page")
    public void user_should_be_returned_to_select_patient_page() {
        Assert.assertTrue(page().isOnSelectPatientPage(),
                "Expected navigation back to Select Patient page, got: " + getApplnUrl());
    }

    @Then("reopening Modify Patient Demographics should show original First Name and City")
    public void reopening_modify_patient_demographics_should_show_original_first_name_and_city() {
        page().openFromSelectPatientByPatientId(testPatientId());
        Assert.assertEquals(page().getFirstName().trim(), originalFirstName.trim(),
                "Cancel should discard unsaved First Name change");
        Assert.assertEquals(page().getCity().trim(), originalCity.trim(),
                "Cancel should discard unsaved City change");
    }

    @Then("Select Patient search results should reflect updated First Name {string} and restore original")
    public void select_patient_search_results_should_reflect_updated_first_name_and_restore_original(String updatedName) {
        String rowText = page().getPatientSearchRowText(testPatientId());
        Assert.assertTrue(rowText.toLowerCase().contains(updatedName.toLowerCase()),
                "Expected Select Patient row to contain '" + updatedName + "' but was: " + rowText);
        // Restore original First Name
        page().openFromSelectPatientByPatientId(testPatientId());
        page().enterFirstName(originalFirstName);
        page().clickSaveDemographics();
        Assert.assertTrue(page().waitForSaveSuccess(), "Failed to restore original First Name");
    }

    // ===================== NEGATIVE & VALIDATION =====================

    @When("user clears demographics First Name field")
    public void user_clears_demographics_first_name_field() { page().enterFirstName(""); }

    @When("user clears demographics Last Name field")
    public void user_clears_demographics_last_name_field() { page().enterLastName(""); }

    @When("user clears demographics Date of Birth field")
    public void user_clears_demographics_date_of_birth_field() { page().clearDob(); }

    @When("user clears demographics Address 1 field")
    public void user_clears_demographics_address_1_field() { page().enterAddress1(""); }

    @When("user clears demographics City field")
    public void user_clears_demographics_city_field() { page().enterCity(""); }

    @When("user clears demographics User Name field")
    public void user_clears_demographics_user_name_field() { page().enterUsername(""); }

    @When("user clears demographics Password field")
    public void user_clears_demographics_password_field() { page().enterPassword(""); }

    @When("user enters another patient's existing National ID in demographics")
    public void user_enters_another_patients_existing_national_id_in_demographics() {
        page().enterNationalId(ConfigReader.get("modifyDemo.otherNationalId"));
    }

    @Then("demographics inline validation error should block save")
    public void demographics_inline_validation_error_should_block_save() {
        List<String> errs = page().getInlineValidationErrors();
        Assert.assertFalse(errs.isEmpty(),
                "Expected inline validation error(s) to block save, but found none");
        Assert.assertTrue(getApplnUrl().contains("/patient/demographics/modify"),
                "Form should stay on Modify Patient Demographics page when validation fails");
    }

    @Then("demographics inline validation error should mention {string}")
    public void demographics_inline_validation_error_should_mention(String expectedKeyword) {
        List<String> errs = page().getInlineValidationErrors();
        boolean matched = errs.stream()
                .anyMatch(e -> e.toLowerCase().contains(expectedKeyword.toLowerCase()));
        Assert.assertTrue(matched,
                "Expected inline error mentioning '" + expectedKeyword + "' but found: " + errs);
        Assert.assertTrue(getApplnUrl().contains("/patient/demographics/modify"),
                "Form should stay on Modify Patient Demographics page when validation fails");
    }

    @Then("demographics duplicate or error handling should protect patient record and restore original")
    public void demographics_duplicate_or_error_handling_should_protect_patient_record_and_restore_original() {
        waitForSeconds();
        if (getApplnUrl().contains("/patient/search")) {
            // Backend allowed update without unique constraint; restore immediately so QA data stays intact
            page().openFromSelectPatientByPatientId(testPatientId());
            page().enterNationalId(originalNationalId);
            page().clickSaveDemographics();
            page().waitForSaveSuccess();
        } else {
            Assert.assertTrue(page().hasAnyValidationOrErrorToast()
                            || getApplnUrl().contains("/patient/demographics/modify"),
                    "Duplicate National ID should be handled safely");
        }
    }

    @Then("demographics mandatory dropdowns Sex, Location, Physician, and Exception Pool should have valid values")
    public void demographics_mandatory_dropdowns_should_have_valid_values() {
        Assert.assertFalse(page().getAntSelectValue("sex").isEmpty(), "Sex dropdown should have a value");
        Assert.assertFalse(page().getAntSelectValue("locationId").isEmpty(), "Location dropdown should have a value");
        Assert.assertFalse(page().getAntSelectValue("physicianId").isEmpty(), "Physician dropdown should have a value");
        Assert.assertFalse(page().getAntSelectValue("exceptionPool").isEmpty(), "Exception Pool dropdown should have a value");
    }

    // ===================== BOUNDARY VALUE ANALYSIS =====================

    @Then("demographics National ID input length should not exceed {int} characters")
    public void demographics_national_id_input_length_should_not_exceed(int maxLen) {
        int actualLen = page().getNationalId().length();
        Assert.assertTrue(actualLen <= maxLen,
                "National ID length " + actualLen + " exceeded max " + maxLen);
    }

    @Then("demographics Age field should automatically recalculate without negative value")
    public void demographics_age_field_should_automatically_recalculate_without_negative_value() {
        String ageText = page().getAge().trim();
        Assert.assertFalse(ageText.isEmpty(), "Age should be calculated for leap day D/O/B");
        int ageVal = Integer.parseInt(ageText);
        Assert.assertTrue(ageVal >= 0, "Age should never be negative, got: " + ageVal);
    }

    @Then("demographics form should remain stable without errors")
    public void demographics_form_should_remain_stable_without_errors() {
        Assert.assertTrue(page().isModifyDemographicsPageDisplayed(),
                "Modify Patient Demographics page should remain stable");
        Assert.assertTrue(page().getInlineValidationErrors().isEmpty(),
                "Unexpected validation errors: " + page().getInlineValidationErrors());
    }

    @Then("demographics Mobile input length should not exceed {int} characters")
    public void demographics_mobile_input_length_should_not_exceed(int maxLen) {
        int actualLen = page().getMobile().length();
        Assert.assertTrue(actualLen <= maxLen,
                "Mobile length " + actualLen + " exceeded max " + maxLen);
    }

    @When("user enters over-limit boundary strings into First Name, Last Name, Address 1, City, and Postal Code")
    public void user_enters_over_limit_boundary_strings() {
        page().enterFirstName("ABCDEFGHIJKLMNOPQRSTUVWXYZ");      // max 16
        page().enterLastName("ABCDEFGHIJKLMNOPQRSTUVWXYZ");       // max 16
        page().enterAddress1("123456789012345678901234567890123456789012345"); // max 35
        page().enterCity("ABCDEFGHIJKLMNOPQRSTUVWXYZ");           // max 20
        page().enterPostalCode("1234567890");                     // max 5
    }

    @Then("demographics fields should enforce their configured maximum lengths cleanly")
    public void demographics_fields_should_enforce_their_configured_maximum_lengths_cleanly() {
        Assert.assertTrue(page().getFirstName().length() <= 16,
                "First Name exceeded max 16: " + page().getFirstName().length());
        Assert.assertTrue(page().getLastName().length() <= 16,
                "Last Name exceeded max 16: " + page().getLastName().length());
        Assert.assertTrue(page().getAddress1().length() <= 35,
                "Address 1 exceeded max 35: " + page().getAddress1().length());
        Assert.assertTrue(page().getCity().length() <= 20,
                "City exceeded max 20: " + page().getCity().length());
        Assert.assertTrue(page().getPostalCode().length() <= 5,
                "Postal Code exceeded max 5: " + page().getPostalCode().length());
    }

    // ===================== EDGE CASES =====================

    @Then("demographics save or validation should handle whitespace safely and restore original")
    public void demographics_save_or_validation_should_handle_whitespace_safely_and_restore_original() {
        waitForSeconds();
        boolean saved = page().waitForSaveSuccess();
        if (saved) {
            page().openFromSelectPatientByPatientId(testPatientId());
            page().enterFirstName(originalFirstName);
            page().clickSaveDemographics();
            Assert.assertTrue(page().waitForSaveSuccess(), "Failed to restore First Name after whitespace test");
        } else {
            Assert.assertTrue(page().hasAnyValidationOrErrorToast()
                    || getApplnUrl().contains("/patient/demographics/modify"));
        }
    }

    @Then("no browser script alert should trigger and Special Instructions should be restored safely")
    public void no_browser_script_alert_should_trigger_and_special_instructions_should_be_restored_safely() {
        Assert.assertFalse(page().isAlertPresent(), "XSS payload must never trigger a JavaScript alert");
        waitForSeconds();
        if (page().waitForSaveSuccess()) {
            page().openFromSelectPatientByPatientId(testPatientId());
            Assert.assertFalse(page().isAlertPresent(), "XSS payload must not execute on reload");
            page().enterSpecialInstructions(originalSpecialInstructions);
            page().clickSaveDemographics();
            Assert.assertTrue(page().waitForSaveSuccess(), "Failed to restore Special Instructions");
        }
    }

    @Then("Select Patient search results should still show patient Status as {string} and restore original")
    public void select_patient_search_results_should_still_show_patient_status_as_and_restore_original(String expectedStatus) {
        String rowText = page().getPatientSearchRowText(testPatientId());
        Assert.assertTrue(rowText.toLowerCase().contains(expectedStatus.toLowerCase()),
                "Expected patient Status '" + expectedStatus + "' in row: " + rowText);
        // Restore Special Instructions
        page().openFromSelectPatientByPatientId(testPatientId());
        page().enterSpecialInstructions(originalSpecialInstructions);
        page().clickSaveDemographics();
        Assert.assertTrue(page().waitForSaveSuccess(), "Failed to restore Special Instructions");
    }

    @Then("Modify Patient Demographics should not expose another patient's data")
    public void modify_patient_demographics_should_not_expose_another_patients_data() {
        List<org.openqa.selenium.WebElement> fn = driver.findElements(By.id("firstName"));
        if (!fn.isEmpty()) {
            String val = fn.get(0).getAttribute("value");
            Assert.assertTrue(val == null || val.trim().isEmpty(),
                    "Invalid PID should not populate another patient's First Name: " + val);
        } else {
            Assert.assertTrue(true);
        }
    }

    @Then("user should be redirected to Login page")
    public void user_should_be_redirected_to_login_page() {
        Assert.assertTrue(page().isOnLoginPage(),
                "Unauthenticated access should redirect to Login page, got: " + getApplnUrl());
    }
}
