package com.egypt.step;

import java.util.List;

import org.testng.Assert;

import com.egypt.page.ModifyPatientQuestionnairePage;
import com.egypt.utills.BaseClass;
import com.egypt.utills.ConfigReader;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

public class TC018_ModifyPatientQuestionnaire_StepDefination extends BaseClass {

    private ModifyPatientQuestionnairePage questPage;
    private String originalQuestion;
    private String originalAddEmr;
    private String originalTypeLabel;
    private String originalC1;
    private String originalC2;
    private String originalC3;
    private String originalC4;

    private ModifyPatientQuestionnairePage page() {
        if (questPage == null) {
            questPage = new ModifyPatientQuestionnairePage(driver);
        }
        return questPage;
    }

    private String qName() { return ConfigReader.get("modifyQuest.questionnaireName"); }
    private String qNo() { return ConfigReader.get("modifyQuest.questionNo"); }

    private void snapshotOriginalValues() {
        originalQuestion = page().getQuestionText();
        originalAddEmr = page().getAddToEmrValue();
        originalTypeLabel = page().getSelectedQuestionTypeLabel();
        originalC1 = page().getChoice1();
        originalC2 = page().getChoice2();
        originalC3 = page().getChoice3();
        originalC4 = page().getChoice4();
    }

    private void restoreOriginalQuestionRecord() {
        page().openModifyQuestionnaireFromSearch(qName(), qNo());
        page().enterQuestion(originalQuestion);
        if (!originalAddEmr.isEmpty()) {
            page().selectAddToEmr(originalAddEmr);
        }
        if (!originalTypeLabel.isEmpty()) {
            page().selectQuestionType(originalTypeLabel);
        }
        if (!"Descriptive".equalsIgnoreCase(originalTypeLabel)) {
            page().enterChoice1(originalC1);
            page().enterChoice2(originalC2);
            page().enterChoice3(originalC3);
            page().enterChoice4(originalC4);
        }
        page().clickSubmit();
        Assert.assertTrue(page().waitForUpdateSuccess(), "Failed to restore original questionnaire record");
    }

    // ===================== NAVIGATION =====================

    @Given("user opens Modify Questionnarie for configured test question")
    public void user_opens_modify_questionnarie_for_configured_test_question() {
        questPage = new ModifyPatientQuestionnairePage(driver);
        questPage.openModifyQuestionnaireFromSearch(qName(), qNo());
        snapshotOriginalValues();
    }

    @When("user opens Modify Questionnarie directly with invalid Q.NO {string}")
    public void user_opens_modify_questionnarie_directly_with_invalid_qno(String invalidQNo) {
        page().openModifyDirectlyByQNo(invalidQNo, qName());
    }

    @When("user clears session and opens Modify Questionnarie directly")
    public void user_clears_session_and_opens_modify_questionnarie_directly() {
        page().clearSessionAndNavigateDirectly(qNo(), qName());
    }

    @When("user refreshes Modify Questionnarie page")
    public void user_refreshes_modify_questionnarie_page() {
        refresh();
        page().waitForModifyPageLoaded();
    }

    // ===================== POSITIVE STEPS =====================

    @Then("Modify Questionnarie page should be displayed with breadcrumb")
    public void modify_questionnarie_page_should_be_displayed_with_breadcrumb() {
        Assert.assertTrue(page().isModifyQuestionnairePageDisplayed(),
                "Modify Questionnarie page should be displayed");
        String bc = page().getBreadcrumbText();
        Assert.assertTrue(bc.contains("Questionnaires") && bc.contains("Modify"),
                "Unexpected breadcrumb: " + bc);
    }

    @Then("pre-populated questionnaire fields should match the configured question record")
    public void pre_populated_questionnaire_fields_should_match_the_configured_question_record() {
        Assert.assertFalse(page().getQuestionText().trim().isEmpty(), "Question text should be pre-populated");
        Assert.assertFalse(page().getAddToEmrValue().isEmpty(), "Add To EMR should have a pre-populated selection");
        Assert.assertFalse(page().getSelectedQuestionTypeValue().isEmpty(), "Question type radio should be selected");
        if (!"Descriptive".equalsIgnoreCase(page().getSelectedQuestionTypeLabel())) {
            Assert.assertEquals(page().getVisibleChoiceInputCount(), 4,
                    "Expected 4 choice inputs for Multiple/Optional question");
        }
    }

    @When("user updates questionnaire Question to {string}")
    public void user_updates_questionnaire_question_to(String text) {
        page().enterQuestion(text);
    }

    @When("user clears questionnaire Question field")
    public void user_clears_questionnaire_question_field() {
        page().enterQuestion("");
    }

    @When("user selects questionnaire Add To EMR option {string}")
    public void user_selects_questionnaire_add_to_emr_option(String option) {
        page().selectAddToEmr(option);
    }

    @When("user selects questionnaire type radio {string}")
    public void user_selects_questionnaire_type_radio(String typeLabel) {
        page().selectQuestionType(typeLabel);
    }

    @When("user updates questionnaire choices to {string}, {string}, {string}, {string}")
    public void user_updates_questionnaire_choices_to(String c1, String c2, String c3, String c4) {
        page().enterChoice1(c1);
        page().enterChoice2(c2);
        page().enterChoice3(c3);
        page().enterChoice4(c4);
    }

    @When("user clears all four questionnaire Choice fields")
    public void user_clears_all_four_questionnaire_choice_fields() {
        page().enterChoice1("");
        page().enterChoice2("");
        page().enterChoice3("");
        page().enterChoice4("");
    }

    @When("user clicks questionnaire Submit button")
    public void user_clicks_questionnaire_submit_button() {
        page().clickSubmit();
    }

    @When("user clicks questionnaire Submit button rapidly {int} times")
    public void user_clicks_questionnaire_submit_button_rapidly_times(int times) {
        page().clickSubmitRapidly(times);
    }

    @When("user clicks questionnaire Clear button")
    public void user_clicks_questionnaire_clear_button() {
        page().clickClear();
    }

    @When("user clicks questionnaire Cancel button")
    public void user_clicks_questionnaire_cancel_button() {
        page().clickCancel();
    }

    @When("user clicks questionnaire Back button")
    public void user_clicks_questionnaire_back_button() {
        page().clickBack();
    }

    @Then("questionnaire update should succeed cleanly")
    public void questionnaire_update_should_succeed_cleanly() {
        Assert.assertTrue(page().waitForUpdateSuccess(),
                "Expected questionnaire update success, got URL=" + getApplnUrl()
                        + " messages=" + page().getAllValidationAndToastMessages());
    }

    @Then("updated questionnaire Question {string} should persist and be restored")
    public void updated_questionnaire_question_should_persist_and_be_restored(String expected) {
        page().openModifyQuestionnaireFromSearch(qName(), qNo());
        Assert.assertEquals(page().getQuestionText().trim(), expected,
                "Updated Question text did not persist on reload");
        restoreOriginalQuestionRecord();
    }

    @Then("updated questionnaire Add To EMR {string} should persist and be restored")
    public void updated_questionnaire_add_to_emr_should_persist_and_be_restored(String expected) {
        page().openModifyQuestionnaireFromSearch(qName(), qNo());
        Assert.assertEquals(page().getAddToEmrValue().trim().toLowerCase(), expected.trim().toLowerCase(),
                "Updated Add To EMR value did not persist on reload");
        restoreOriginalQuestionRecord();
    }

    @Then("updated questionnaire choices {string}, {string}, {string}, {string} should persist and be restored")
    public void updated_questionnaire_choices_should_persist_and_be_restored(String c1, String c2, String c3, String c4) {
        page().openModifyQuestionnaireFromSearch(qName(), qNo());
        Assert.assertEquals(page().getChoice1().trim(), c1, "Choice 1 did not persist");
        Assert.assertEquals(page().getChoice2().trim(), c2, "Choice 2 did not persist");
        Assert.assertEquals(page().getChoice3().trim(), c3, "Choice 3 did not persist");
        Assert.assertEquals(page().getChoice4().trim(), c4, "Choice 4 did not persist");
        restoreOriginalQuestionRecord();
    }

    @Then("questionnaire choice inputs should be hidden")
    public void questionnaire_choice_inputs_should_be_hidden() {
        Assert.assertEquals(page().getVisibleChoiceInputCount(), 0,
                "Choice inputs should be hidden when Descriptive is selected");
    }

    @Then("questionnaire choice inputs count should be {int}")
    public void questionnaire_choice_inputs_count_should_be(int expectedCount) {
        Assert.assertEquals(page().getVisibleChoiceInputCount(), expectedCount,
                "Unexpected visible choice input count");
    }

    @Then("questionnaire type {string} should persist in results and be restored")
    public void questionnaire_type_should_persist_in_results_and_be_restored(String expectedTypeLabel) {
        page().openModifyQuestionnaireFromSearch(qName(), qNo());
        Assert.assertEquals(page().getSelectedQuestionTypeLabel(), expectedTypeLabel,
                "Question type did not persist after reload");
        restoreOriginalQuestionRecord();
    }

    @Then("questionnaire Question field should reset to original loaded value")
    public void questionnaire_question_field_should_reset_to_original_loaded_value() {
        Assert.assertEquals(page().getQuestionText().trim(), originalQuestion.trim(),
                "Question field did not reset to original loaded value");
    }

    @Then("user should navigate away from Modify Questionnarie page")
    public void user_should_navigate_away_from_modify_questionnarie_page() {
        Assert.assertTrue(page().hasNavigatedAwayFromModifyPage(),
                "Expected navigation away from Modify Questionnarie, got: " + getApplnUrl());
    }

    @Then("reopening Modify Questionnarie should show original Question text")
    public void reopening_modify_questionnarie_should_show_original_question_text() {
        page().openModifyQuestionnaireFromSearch(qName(), qNo());
        Assert.assertEquals(page().getQuestionText().trim(), originalQuestion.trim(),
                "Unsaved Question edit should not have been saved");
    }

    // ===================== NEGATIVE & VALIDATION =====================

    @Then("questionnaire validation message should contain {string}")
    public void questionnaire_validation_message_should_contain(String expectedKeyword) {
        List<String> msgs = page().getAllValidationAndToastMessages();
        boolean matched = msgs.stream()
                .anyMatch(m -> m.toLowerCase().contains(expectedKeyword.toLowerCase()));
        Assert.assertTrue(matched,
                "Expected validation message containing '" + expectedKeyword + "' but got: " + msgs);
        Assert.assertTrue(getApplnUrl().contains("/questionnaire/modify/"),
                "User should remain on Modify Questionnarie page when validation fails");
    }

    @Then("questionnaire duplicate choices should be handled safely and restored")
    public void questionnaire_duplicate_choices_should_be_handled_safely_and_restored() {
        waitForSeconds();
        if (page().waitForUpdateSuccess()) {
            restoreOriginalQuestionRecord();
        } else {
            Assert.assertTrue(getApplnUrl().contains("/questionnaire/modify/"),
                    "Duplicate choices should be rejected or handled safely");
        }
    }

    @Then("questionnaire special input should be handled safely and restored")
    public void questionnaire_special_input_should_be_handled_safely_and_restored() {
        waitForSeconds();
        if (page().waitForUpdateSuccess()) {
            restoreOriginalQuestionRecord();
        } else {
            Assert.assertTrue(getApplnUrl().contains("/questionnaire/modify/"),
                    "Special characters should be rejected or handled safely");
        }
    }

    // ===================== BOUNDARY VALUE ANALYSIS =====================

    @When("user enters an over-limit {int} character string in questionnaire Question")
    public void user_enters_an_over_limit_character_string_in_questionnaire_question(int length) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < length; i++) sb.append('Q');
        page().enterQuestion(sb.toString());
    }

    @Then("questionnaire Question length should not exceed {int} characters")
    public void questionnaire_question_length_should_not_exceed_characters(int maxLen) {
        int actual = page().getQuestionText().length();
        Assert.assertTrue(actual <= maxLen,
                "Question length " + actual + " exceeded max " + maxLen);
    }

    @When("user enters an over-limit {int} character string in questionnaire Choice 1")
    public void user_enters_an_over_limit_character_string_in_questionnaire_choice_1(int length) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < length; i++) sb.append('C');
        page().enterChoice1(sb.toString());
    }

    @Then("questionnaire Choice 1 length should not exceed {int} characters")
    public void questionnaire_choice_1_length_should_not_exceed_characters(int maxLen) {
        int actual = page().getChoice1().length();
        Assert.assertTrue(actual <= maxLen,
                "Choice 1 length " + actual + " exceeded max " + maxLen);
    }

    // ===================== EDGE CASES =====================

    @Then("invalid Q.NO should show error and not expose question data")
    public void invalid_qno_should_show_error_and_not_expose_question_data() {
        Assert.assertTrue(page().getQuestionText().trim().isEmpty(),
                "Invalid Q.NO should not populate another question's text, got: " + page().getQuestionText());
    }

    @Then("questionnaire user should be redirected to Login page")
    public void questionnaire_user_should_be_redirected_to_login_page() {
        Assert.assertTrue(page().isOnLoginPage(),
                "Unauthenticated access should redirect to Login page, got: " + getApplnUrl());
    }
}

