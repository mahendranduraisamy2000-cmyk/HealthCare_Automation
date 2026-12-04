package com.egypt.step;

import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.openqa.selenium.By;
import org.testng.Assert;

import com.egypt.page.PatientQuestionnairePage;
import com.egypt.utills.BaseClass;

import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import net.datafaker.Faker;

public class TC013_PatientQuestionnaire_StepDefination extends BaseClass {

    private static final Faker FAKER = new Faker(Locale.ENGLISH);
    private final Map<String, String> fakerCache = new HashMap<>();

    private PatientQuestionnairePage pqPage;
    private String lastCreatedName;
    private String lastToast;
    private String selectedPhysician;

    private String resolveFaker(String value) {
        if (value == null) return "";
        if (!value.startsWith("${faker.") || !value.endsWith("}")) {
            return value;
        }
        return fakerCache.computeIfAbsent(value, k -> {
            switch (k) {
                case "${faker.questionnaireName}":
                    return "Intake " + FAKER.lorem().word() + " " + FAKER.number().digits(3);
                case "${faker.question}":
                    return "Do you experience " + FAKER.lorem().word() + " symptoms? (" + FAKER.number().digits(3) + ")";
                case "${faker.choice}":
                    return "Option " + FAKER.lorem().word() + " " + FAKER.number().digits(2);
                default:
                    return value;
            }
        });
    }

    private PatientQuestionnairePage page() {
        if (pqPage == null) {
            pqPage = new PatientQuestionnairePage(driver);
        }
        return pqPage;
    }

    // ---------- Navigation ----------
    @When("User navigates to Patient Questionnaire page")
    public void user_navigates_to_patient_questionnaire_page() {
        pqPage = new PatientQuestionnairePage(driver);
        pqPage.navigateToPatientQuestionnaire();
    }

    @Then("Create Questionnaire page should be displayed with breadcrumb {string}")
    public void create_questionnaire_page_should_be_displayed_with_breadcrumb(String expectedBreadcrumb) {
        Assert.assertTrue(page().isCreateQuestionnairePageDisplayed(),
            "Create Questionnaire form controls should all be displayed");
        String actual = page().getBreadcrumbText();
        Assert.assertTrue(actual.contains(expectedBreadcrumb),
            "Expected breadcrumb to contain '" + expectedBreadcrumb + "' but was: " + actual);
    }

    @Then("Patient Questionnaire default values should be valid")
    public void patient_questionnaire_default_values_should_be_valid() {
        String physician = page().getSelectedDropdownValue("doid");
        String addChart = page().getSelectedDropdownValue("addChart");
        String addEmr = page().getSelectedDropdownValue("addEmr");
        Assert.assertTrue("All".equalsIgnoreCase(physician) || "All Physicians".equalsIgnoreCase(physician),
            "Expected default Physician 'All', got: " + physician);
        Assert.assertEquals(addChart, "Yes", "Expected Add To Chart default = Yes");
        Assert.assertEquals(addEmr, "No", "Expected Add To EMR default = No");
        Assert.assertEquals(page().getQuestionText(), "", "Expected Question textarea empty by default");
        Assert.assertEquals(page().getSelectedQuestionType(), "Descriptive", "Expected Descriptive selected by default");
        Assert.assertTrue(page().areAllChoicesDisabled(), "Expected Choice 1-4 disabled by default");
    }

    @When("User clicks Questionnaires in the breadcrumb")
    public void user_clicks_questionnaires_in_breadcrumb() {
        page().clickBreadcrumbQuestionnaires();
    }

    @Then("Questionnaires search list page should be displayed")
    public void questionnaires_search_list_page_should_be_displayed() {
        Assert.assertTrue(page().isSearchQuestionnairePageDisplayed(),
            "Expected Search Questionnaire page (/templates/question/search), actual URL: " + getApplnUrl());
    }

    @When("User clicks Patient Questionnaire Back button")
    public void user_clicks_pq_back_button() {
        page().clickBackButton();
        waitForSeconds();
    }

    @When("User clicks Patient Questionnaire Cancel button")
    public void user_clicks_pq_cancel_button() {
        page().clickCancelButton();
        waitForSeconds();
    }

    @Then("User should return to previous home page")
    public void user_should_return_to_previous_home_page() {
        Assert.assertFalse(getApplnUrl().contains("/templates/questionnaire/create"),
            "Expected navigation away from Create Questionnaire, still at: " + getApplnUrl());
    }

    @When("User opens Patient Questionnaire URL directly without login")
    public void user_opens_pq_url_directly_without_login() {
        pqPage = new PatientQuestionnairePage(driver);
        pqPage.openQuestionnaireDirectlyWithoutSession();
    }

    @Then("User should be redirected to login page from Patient Questionnaire")
    public void user_should_be_redirected_to_login_page_from_pq() {
        Assert.assertTrue(getApplnUrl().contains("/login"),
            "Expected redirect to /login, actual URL: " + getApplnUrl());
    }

    // ---------- Physician & Dropdowns ----------
    @Then("Physician dropdown should list All and practice physicians")
    public void physician_dropdown_should_list_all_and_practice_physicians() {
        List<String> opts = page().openDropdownAndGetOptions("doid");
        Assert.assertTrue(opts.contains("All"), "Expected 'All' in Physician dropdown: " + opts);
        Assert.assertTrue(opts.size() > 1, "Expected practice physicians listed alongside 'All': " + opts);
    }

    @When("User selects a specific physician on Patient Questionnaire")
    public void user_selects_specific_physician() {
        selectedPhysician = page().selectFirstSpecificPhysician();
        Assert.assertNotNull(selectedPhysician);
    }

    @When("User selects Patient Questionnaire dropdown {string} option {string}")
    public void user_selects_pq_dropdown_option(String fieldId, String option) {
        page().selectDropdownOption(fieldId, option);
    }

    @Then("Add To Chart and Add To EMR dropdowns should both offer Yes and No")
    public void add_to_chart_and_emr_should_offer_yes_and_no() {
        List<String> chartOpts = page().openDropdownAndGetOptions("addChart");
        List<String> emrOpts = page().openDropdownAndGetOptions("addEmr");
        Assert.assertTrue(chartOpts.contains("Yes") && chartOpts.contains("No"),
            "Add To Chart should contain Yes & No: " + chartOpts);
        Assert.assertTrue(emrOpts.contains("Yes") && emrOpts.contains("No"),
            "Add To EMR should contain Yes & No: " + emrOpts);
    }

    // ---------- Fields & Choices ----------
    @When("User enters Questionnaire Name {string}")
    public void user_enters_questionnaire_name(String name) {
        page().enterQuestionnaireName(resolveFaker(name));
    }

    @When("User enters unique Questionnaire Name with prefix {string}")
    public void user_enters_unique_questionnaire_name(String prefix) {
        String word = FAKER.lorem().word().replaceAll("[^A-Za-z]", "");
        if (word.isEmpty()) word = "Form";
        lastCreatedName = prefix + "_" + word + "_" + FAKER.number().digits(4);
        page().enterQuestionnaireName(lastCreatedName);
    }

    @Then("Questionnaire Name field value should be {string}")
    public void questionnaire_name_field_value_should_be(String expected) {
        Assert.assertEquals(page().getQuestionnaireName(), resolveFaker(expected));
    }

    @When("User enters Question {string}")
    public void user_enters_question(String text) {
        page().enterQuestion(resolveFaker(text));
    }

    @When("User enters multiline Question")
    public void user_enters_multiline_question() {
        page().enterQuestion("Line 1: Do you take medication?\nLine 2: Please list dosages.");
    }

    @Then("Question field should retain multiline line break")
    public void question_field_should_retain_multiline() {
        String val = page().getQuestionText();
        Assert.assertTrue(val.contains("Line 1:") && val.contains("\n") && val.contains("Line 2:"),
            "Expected multiline question preserved, actual: " + val);
    }

    @Then("Question field should enforce maximum length of 1024 characters")
    public void question_field_should_enforce_max_length_1024() {
        Assert.assertEquals(page().getFieldMaxLength("question"), 1024,
            "Expected Question textarea maxlength = 1024");
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 1100; i++) sb.append('A');
        page().enterQuestion(sb.toString());
        Assert.assertEquals(page().getQuestionText().length(), 1024,
            "Question input should cap length at 1024 characters");
    }

    @When("User selects Question Type {string}")
    public void user_selects_question_type(String typeLabel) {
        page().selectQuestionType(typeLabel);
    }

    @Then("All 4 question types should be displayed and mutually exclusive")
    public void all_4_question_types_displayed_and_exclusive() {
        String[] types = {"Descriptive", "Multiple", "Option", "Form Attach"};
        for (String t : types) {
            Assert.assertTrue(page().isQuestionTypeDisplayed(t), "Question type missing: " + t);
            page().selectQuestionType(t);
            Assert.assertEquals(page().getSelectedQuestionType(), t);
            Assert.assertEquals(page().getCheckedQuestionTypeCount(), 1,
                "Only one question type radio should be checked at a time");
        }
    }

    @Then("Choice fields should be enabled")
    public void choice_fields_should_be_enabled() {
        Assert.assertTrue(page().areAllChoicesEnabled(), "Expected Choice 1-4 to be enabled");
    }

    @Then("Choice fields should be disabled")
    public void choice_fields_should_be_disabled() {
        Assert.assertTrue(page().areAllChoicesDisabled(), "Expected Choice 1-4 to be disabled");
    }

    @When("User enters Choice {int} as {string}")
    public void user_enters_choice(int idx, String val) {
        page().enterChoice(idx, val);
    }

    @Then("Choice {int} should be cleared and disabled")
    public void choice_should_be_cleared_and_disabled(int idx) {
        Assert.assertEquals(page().getChoiceValue(idx), "", "Expected Choice " + idx + " cleared");
        Assert.assertTrue(page().isChoiceDisabled(idx), "Expected Choice " + idx + " disabled");
    }

    @Then("Choice fields should enforce maximum length of 200 characters and accept Arabic text")
    public void choice_fields_maxlength_and_arabic() {
        Assert.assertEquals(page().getFieldMaxLength("choice1"), 200, "Expected choice1 maxlength=200");
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 230; i++) sb.append('B');
        page().enterChoice(1, sb.toString());
        Assert.assertEquals(page().getChoiceValue(1).length(), 200, "Choice 1 should cap at 200 chars");
        page().enterChoice(2, "نعم بالتأكيد");
        Assert.assertEquals(page().getChoiceValue(2), "نعم بالتأكيد");
    }

    // ---------- File Attachments ----------
    @When("User attaches valid PDF file {string}")
    public void user_attaches_valid_pdf(String fileName) throws Exception {
        Path p = page().createTempTestFile(fileName, "%PDF-1.4\n1 0 obj<<>>endobj\ntrailer<<>>\n%%EOF\n".getBytes(StandardCharsets.UTF_8));
        page().attachFile(p);
        lastToast = page().waitForNonLoginToast(10);
    }

    @When("User attaches valid PNG file {string}")
    public void user_attaches_valid_png(String fileName) throws Exception {
        byte[] pngHeader = new byte[]{(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A, 0, 0, 0, 0};
        Path p = page().createTempTestFile(fileName, pngHeader);
        page().attachFile(p);
        lastToast = page().waitForNonLoginToast(10);
    }

    @When("User attaches unsupported file {string}")
    public void user_attaches_unsupported_file(String fileName) throws Exception {
        Path p = page().createTempTestFile(fileName, "unsupported content".getBytes(StandardCharsets.UTF_8));
        page().attachFile(p);
        lastToast = page().waitForNonLoginToast(10);
    }

    @When("User attaches empty 0 KB file {string}")
    public void user_attaches_empty_file(String fileName) throws Exception {
        Path p = page().createTempTestFile(fileName, new byte[0]);
        page().attachFile(p);
        lastToast = page().waitForNonLoginToast(10);
    }

    @Then("Attached file {string} should be accepted with toast containing {string}")
    public void attached_file_should_be_accepted(String fileName, String expectedToast) {
        Assert.assertTrue(lastToast.contains(expectedToast),
            "Expected toast containing '" + expectedToast + "' but got: '" + lastToast + "'");
        Assert.assertTrue(page().isAttachedFileNameVisible(fileName),
            "Expected file name '" + fileName + "' displayed on page");
    }

    @Then("Unsupported file should be rejected with toast containing {string}")
    public void unsupported_file_should_be_rejected(String expectedToast) {
        Assert.assertTrue(lastToast.contains(expectedToast),
            "Expected rejection toast containing '" + expectedToast + "' but got: '" + lastToast + "'");
    }

    // ---------- Submit / Review / Clear / List ----------
    @When("User clicks Patient Questionnaire Submit button")
    public void user_clicks_pq_submit_button() {
        page().clickSubmitButton();
    }

    @When("User submits and confirms Patient Questionnaire save")
    public void user_submits_and_confirms_pq_save() {
        lastToast = page().submitAndConfirmSave();
    }

    @Then("Patient Questionnaire should be saved successfully")
    public void pq_should_be_saved_successfully() {
        Assert.assertTrue(lastToast.contains("Questionnaire created successfully"),
            "Expected 'Questionnaire created successfully' toast, got: '" + lastToast + "'");
        Assert.assertTrue(getApplnUrl().contains("/templates/question/search"),
            "Expected redirect to /templates/question/search after save, got: " + getApplnUrl());
    }

    @Then("Patient Questionnaire Review screen should be displayed")
    public void pq_review_screen_should_be_displayed() {
        Assert.assertTrue(page().isReviewScreenDisplayed(),
            "Expected Review screen ('Review questionnaire details before saving') to be displayed");
    }

    @When("User clicks Modify on Review screen")
    public void user_clicks_modify_on_review_screen() {
        page().clickModifyOnReviewScreen();
    }

    @When("User clicks Patient Questionnaire Clear button")
    public void user_clicks_pq_clear_button() {
        page().clickClearButton();
        waitForSeconds();
    }

    @Then("Patient Questionnaire form should reset to defaults")
    public void pq_form_should_reset_to_defaults() {
        Assert.assertEquals(page().getQuestionnaireName(), "", "Expected Questionnaire Name cleared");
        Assert.assertEquals(page().getQuestionText(), "", "Expected Question cleared");
        Assert.assertTrue(page().areAllChoicesDisabled(), "Expected Choice fields disabled after Clear");
    }

    @Then("Patient Questionnaire validation error containing {string} should be displayed")
    public void pq_validation_error_should_be_displayed(String expectedMsg) {
        List<String> fieldErrs = page().getVisibleFieldValidationErrors();
        String toast = page().waitForNonLoginToast(6);
        boolean matched = toast.contains(expectedMsg);
        for (String fe : fieldErrs) {
            if (fe.contains(expectedMsg)) {
                matched = true;
                break;
            }
        }
        Assert.assertTrue(matched,
            "Expected validation message containing '" + expectedMsg + "', fieldErrors=" + fieldErrs + ", toast='" + toast + "'");
    }

    @Then("Created questionnaire should appear in Questionnaires search list")
    public void created_questionnaire_should_appear_in_search_list() {
        Assert.assertTrue(page().searchQuestionnaireByName(lastCreatedName),
            "Expected newly created questionnaire '" + lastCreatedName + "' to be selectable and return rows in Search Questionnaire");
    }

    // ---------- Security & Usability ----------
    @Then("No script should execute and no database error should be exposed")
    public void no_script_and_no_db_error() {
        Assert.assertFalse(page().hasAlertDialogOpen(), "XSS alert dialog executed!");
        Assert.assertFalse(page().hasDatabaseErrorLeaked(), "Database error details leaked on page!");
    }

    @When("User clears session and attempts to submit Patient Questionnaire")
    public void user_clears_session_and_submits() {
        page().clearSessionStorageAndCookies();
        page().clickSubmitButton();
        waitForSeconds();
        // If review screen opened client-side, attempt final submit to trigger auth check
        if (page().isReviewScreenDisplayed()) {
            page().clickSubmitButton();
            waitForSeconds();
        }
    }

    @When("User refreshes the Patient Questionnaire page")
    public void user_refreshes_pq_page() {
        driver.navigate().refresh();
        new org.openqa.selenium.support.ui.WebDriverWait(driver, java.time.Duration.ofSeconds(20))
            .until(org.openqa.selenium.support.ui.ExpectedConditions.visibilityOfElementLocated(By.id("question")));
    }

    @Then("Keyboard Tab navigation and responsive layout should work cleanly")
    public void keyboard_and_responsive_should_work() {
        Assert.assertTrue(page().canNavigateControlsWithTabKey(),
            "Expected Tab key to move focus cleanly through form inputs");
        Assert.assertFalse(page().hasHorizontalOverflowAt(1366, 768),
            "Unexpected horizontal overflow at 1366x768");
        Assert.assertFalse(page().hasHorizontalOverflowAt(1024, 768),
            "Unexpected horizontal overflow at 1024x768");
    }

    // ---------- Verified Bug Assertions (@PatientQuestionnaireBug) ----------
    @Then("Spaces-only Questionnaire Name should be rejected as empty")
    public void spaces_only_qname_should_be_rejected() {
        boolean onReview = page().isReviewScreenDisplayed();
        Assert.assertFalse(onReview,
            "[PATIENT QUESTIONNAIRE BUG - PQ12] Submitting spaces-only Questionnaire Name ('   ') proceeded to Review screen instead of rejecting whitespace-only input.");
    }

    @Then("Questionnaire Name should enforce a maximum length limit")
    public void qname_should_enforce_max_length() {
        int ml = page().getFieldMaxLength("qname");
        Assert.assertTrue(ml > 0,
            "[PATIENT QUESTIONNAIRE BUG - PQ14] Questionnaire Name (#qname) has no maxlength attribute (accepts unbounded text), unlike Question (1024) and Choice 1-4 (200).");
    }

    @Then("Form Attach should keep Choice fields disabled")
    public void form_attach_should_keep_choices_disabled() {
        Assert.assertTrue(page().areAllChoicesDisabled(),
            "[PATIENT QUESTIONNAIRE BUG - PQ25] Selecting 'Form Attach' question type enabled Choice 1-4 inputs (disabled=false) instead of keeping them disabled.");
    }

    @Then("Attach button should be disabled when Descriptive is selected")
    public void attach_button_should_be_disabled_on_descriptive() {
        Assert.assertTrue(page().isAttachButtonDisabled(),
            "[PATIENT QUESTIONNAIRE BUG - PQ27] 'Attach' button remains enabled (disabled=false) when 'Descriptive' question type is selected.");
    }

    @Then("Duplicate choices should be blocked with a validation message")
    public void duplicate_choices_should_be_blocked() {
        boolean onReview = page().isReviewScreenDisplayed();
        Assert.assertFalse(onReview,
            "[PATIENT QUESTIONNAIRE BUG - PQ31] Submitting duplicate Choice 1 & Choice 2 values ('Same' / 'Same') proceeded to Review screen with no duplicate validation error.");
    }

    @Then("Form Attach submit without file should be blocked with a validation message")
    public void form_attach_without_file_should_be_blocked() {
        boolean onReview = page().isReviewScreenDisplayed();
        Assert.assertFalse(onReview,
            "[PATIENT QUESTIONNAIRE BUG - PQ35] Submitting 'Form Attach' without attaching any file proceeded to Review screen without a file-required validation message.");
    }

    @Then("Empty 0 KB file should be rejected with a validation message")
    public void empty_zero_kb_file_should_be_rejected() {
        Assert.assertFalse(lastToast.contains("attached successfully"),
            "[PATIENT QUESTIONNAIRE BUG - PQ37] Uploading an empty 0 KB file ('empty.pdf') succeeded with toast '" + lastToast + "' instead of being rejected.");
    }

    @Then("Expired session submit should redirect to login page")
    public void expired_session_submit_should_redirect_to_login() {
        Assert.assertTrue(getApplnUrl().contains("/login"),
            "[PATIENT QUESTIONNAIRE BUG - PQ43] Submitting after clearing browser session/cookies was not blocked and did not redirect to /login; actual URL: " + getApplnUrl());
    }

    @Then("Questionnaire labels, headings, and physician dropdown should have no typos or duplicates")
    public void ui_spelling_and_dropdown_parity_check() {
        String labelText = page().getQuestionnaireNameLabelText();
        boolean hasDupPhysicians = page().hasDuplicatePhysicianOptions();
        page().clickBreadcrumbQuestionnaires();
        String searchHeading = page().getSearchPageHeading();
        Assert.assertTrue(
            !labelText.contains("Questionnarie") && !searchHeading.contains("Questionnarie") && !hasDupPhysicians,
            "[PATIENT QUESTIONNAIRE BUG - PQ42] UI spelling & dropdown issues: Label='" + labelText
                + "', Search Heading='" + searchHeading + "', Duplicate Physicians in dropdown=" + hasDupPhysicians
        );
    }
}
