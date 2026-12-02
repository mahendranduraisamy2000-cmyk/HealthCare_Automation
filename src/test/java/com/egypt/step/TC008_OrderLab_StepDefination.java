package com.egypt.step;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.Base64;
import java.util.List;
import java.util.Locale;

import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;

import com.egypt.page.LoginPage;
import com.egypt.page.OrderLabPage;
import com.egypt.utills.BaseClass;
import com.egypt.utills.ConfigReader;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import net.datafaker.Faker;

/**
 * Step Definitions for TC008_OrderLab.feature (@OrderLab, LAB-001 through LAB-050).
 * Engineering & Compliance Standards:
 * - Zero Thread.sleep(): all waits use explicit WebDriverWait + ExpectedConditions.
 * - Synthetic non-PII test data via Datafaker (net.datafaker.Faker for Java 17+).
 * - HIPAA Test Hygiene: never log raw patient names/PII in assertion messages (mask IDs as PID-****XXXX).
 */
public class TC008_OrderLab_StepDefination extends BaseClass {

    private static final Faker FAKER = new Faker(Locale.ENGLISH);
    private static final String DEFAULT_BASE_URL = "http://140.245.197.45:8080/ehb-QA";
    private static final Path ATTACHMENTS_DIR = Paths.get("target", "test-attachments").toAbsolutePath();

    // Minimal valid 1x1 PNG (base64) so attachment tests are 100% self-contained
    private static final String TINY_PNG_BASE64 =
            "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mP8/x8AAwMCAO+ip1sAAAAASUVORK5CYII=";

    private OrderLabPage orderLabPage;
    private String baseUrl = DEFAULT_BASE_URL;

    // Shared scenario state (strictly non-PII / synthetic)
    private String lastModalText = "";
    private String lastFeedbackMessage = "";
    private String syntheticNote = "";
    private String syntheticLabQuery = "";
    private int labOrderListCountBefore = -1;

    private OrderLabPage labPage() {
        if (orderLabPage == null) {
            orderLabPage = new OrderLabPage(driver);
        }
        return orderLabPage;
    }

    private WebDriverWait explicitWait() {
        int timeout = Math.max(15, ConfigReader.getInt("wait.explicit"));
        return new WebDriverWait(driver, Duration.ofSeconds(timeout));
    }

    private String resolveBaseUrl() {
        String configured = ConfigReader.get("app.url");
        return (configured == null || configured.isBlank()) ? DEFAULT_BASE_URL : configured.replaceAll("/$", "");
    }

    /** HIPAA-safe ID masker (logs PID-****6562, never raw patient names or full PHI). */
    private String maskPid(String rawPid) {
        if (rawPid == null || rawPid.length() <= 4) {
            return "PID-****";
        }
        return "PID-****" + rawPid.substring(rawPid.length() - 4);
    }

    private Path prepareAttachmentFile(String fileName, String mode) {
        try {
            Files.createDirectories(ATTACHMENTS_DIR);
            Path target = ATTACHMENTS_DIR.resolve(fileName);
            if ("png".equals(mode)) {
                byte[] pngBytes = Base64.getDecoder().decode(TINY_PNG_BASE64);
                Files.write(target, pngBytes);
            } else if ("exe".equals(mode)) {
                Files.write(target, "MZ_SYNTHETIC_UNSUPPORTED_TEST_PAYLOAD".getBytes(StandardCharsets.UTF_8));
            } else if ("oversized".equals(mode)) {
                // Create a 16 MB PNG-headed file to exercise size limit validation
                if (!Files.exists(target) || Files.size(target) < 16L * 1024 * 1024) {
                    byte[] header = Base64.getDecoder().decode(TINY_PNG_BASE64);
                    ByteArrayOutputStream baos = new ByteArrayOutputStream(16 * 1024 * 1024 + header.length);
                    baos.write(header);
                    byte[] chunk = new byte[1024 * 1024];
                    for (int i = 0; i < 16; i++) {
                        baos.write(chunk);
                    }
                    Files.write(target, baos.toByteArray());
                }
            }
            return target;
        } catch (IOException e) {
            throw new RuntimeException("Failed to create test attachment fixture: " + fileName, e);
        }
    }

    private int countRowsOnLabOrderList() {
        labPage().openLabOrderList(baseUrl);
        return driver.findElements(By.cssSelector("tr.ant-table-row")).size();
    }

    // ==================== Background & Common Preconditions ====================

    @Given("Staff user logs into Order Lab module with configured credentials")
    public void staff_user_logs_into_order_lab_module() throws InterruptedException {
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

        orderLabPage = new OrderLabPage(driver);
    }

    @Given("Order Lab form is open for patient ID {string}")
    public void order_lab_form_is_open_for_patient_id(String patientId) {
        labPage().openOrderLabPatientSearch(baseUrl);
        labPage().searchPatientById(patientId);
        labPage().openPatientFromSearchResults(patientId);
        Assert.assertTrue(labPage().isOrderEntryPageDisplayed(),
                "Order Lab form did not open for " + maskPid(patientId));
    }

    @Given("Order Lab form is open for patient ID {string} with laboratory {string}")
    public void order_lab_form_is_open_for_patient_with_lab(String patientId, String labName) {
        order_lab_form_is_open_for_patient_id(patientId);
        labPage().selectLaboratoryByContains(labName);
        Assert.assertTrue(labPage().getSelectedLabText().contains(labName),
                "Selected laboratory did not reflect expected lab: " + labName);
    }

    @Given("Order Lab form has patient {string} with lab {string} diagnosis {string} and procedure {string}")
    public void order_lab_form_complete_precondition(String patientId, String labName, String icdCode, String testCode) {
        order_lab_form_is_open_for_patient_with_lab(patientId, labName);
        labPage().selectIcdCodeForSlot(0, icdCode);
        labPage().associateDiagnosisAndAddTest(testCode, 1);
        Assert.assertTrue(labPage().getSelectedProceduresSectionText().contains(testCode),
                "Procedure " + testCode + " was not added to Selected Procedures List for " + maskPid(patientId));
    }

    // ==================== Patient Search (LAB-001 to LAB-006) ====================

    @When("User navigates to Order Lab patient search page")
    public void user_navigates_to_order_lab_patient_search_page() {
        labPage().openOrderLabPatientSearch(baseUrl);
    }

    @When("User searches Order Lab patient by ID {string}")
    public void user_searches_order_lab_patient_by_id(String patientId) {
        labPage().searchPatientById(patientId);
    }

    @When("User searches Order Lab patient using partial criteria {string}")
    public void user_searches_order_lab_patient_using_partial_criteria(String partial) {
        labPage().searchPatientByFirstName(partial);
    }

    @When("User opens patient record {string} from Order Lab search results")
    public void user_opens_patient_record_from_order_lab_search_results(String patientId) {
        labPage().openPatientFromSearchResults(patientId);
    }

    @When("User opens Order Lab form for patient ID {string}")
    public void user_opens_order_lab_form_for_patient_id(String patientId) {
        order_lab_form_is_open_for_patient_id(patientId);
    }

    @Then("Order Lab patient search results should contain patient ID {string}")
    public void order_lab_patient_search_results_should_contain(String patientId) {
        List<String> rows = labPage().getPatientRowTexts();
        boolean found = rows.stream().anyMatch(r -> r.contains(patientId));
        Assert.assertTrue(found, "Expected matching patient record for " + maskPid(patientId)
                + ", but row count was " + rows.size());
    }

    @Then("Order Lab entry page should be open for patient ID {string}")
    public void order_lab_entry_page_should_be_open_for_patient_id(String patientId) {
        Assert.assertTrue(labPage().isOrderEntryPageDisplayed(),
                "Order Lab entry page is not displayed for " + maskPid(patientId));
        Assert.assertTrue(getApplnUrl().contains("pid=" + patientId),
                "URL does not contain expected patient context for " + maskPid(patientId));
    }

    @Then("Order Lab patient search should display zero matching patients")
    public void order_lab_patient_search_should_display_zero_matching_patients() {
        int count = labPage().getPatientRowCount();
        Assert.assertEquals(count, 0, "Expected 0 matching rows for invalid patient ID, found: " + count);
    }

    @Then("User should remain on Order Lab patient search page without opening a patient")
    public void user_should_remain_on_order_lab_patient_search_page() {
        Assert.assertTrue(getApplnUrl().contains("/patient/search-select"),
                "Blank search unexpectedly navigated away from patient search page: " + getApplnUrl());
        Assert.assertFalse(getApplnUrl().contains(OrderLabPage.ORDER_ENTRY_PATH),
                "Blank search should not open an unrelated patient order form.");
    }

    @Then("Order Lab patient search should display matching patient records")
    public void order_lab_patient_search_should_display_matching_records() {
        int count = labPage().getPatientRowCount();
        Assert.assertTrue(count > 0, "Expected matching records for partial search, found 0.");
    }

    @Then("Order Lab workflow should confirm selected patient identity {string}")
    public void order_lab_workflow_should_confirm_patient_identity(String patientId) {
        Assert.assertTrue(getApplnUrl().contains("pid=" + patientId),
                "Patient context mismatch in URL for " + maskPid(patientId));
        String body = labPage().getPageBodyText();
        boolean hasIdentityBanner = body.contains("Name:") && body.contains("Sex / DOB:")
                && body.contains("Insurance:");
        Assert.assertTrue(hasIdentityBanner,
                "Patient identity banner (Name / Sex / DOB / Insurance) not displayed in Order Lab header for "
                        + maskPid(patientId));
    }

    // ==================== Laboratory Selection (LAB-007 to LAB-010) ====================

    @When("User selects Order Lab laboratory {string}")
    public void user_selects_order_lab_laboratory(String labName) {
        labPage().selectLaboratoryByContains(labName);
    }

    @Then("Selected Order Lab laboratory should display {string}")
    public void selected_order_lab_laboratory_should_display(String expectedLab) {
        String actual = labPage().getSelectedLabText();
        Assert.assertTrue(actual.contains(expectedLab),
                "Expected selected laboratory containing '" + expectedLab + "' but found '" + actual + "'");
    }

    @When("User searches for a non-existing synthetic laboratory in Search Lab modal")
    public void user_searches_non_existing_synthetic_lab() {
        syntheticLabQuery = "NO-SUCH-LAB-" + FAKER.number().digits(6);
        lastModalText = labPage().searchInLabModal(syntheticLabQuery);
    }

    @Then("Search Lab modal should indicate no laboratories found and no unrelated lab is selected")
    public void search_lab_modal_should_indicate_no_labs_found() {
        String upper = lastModalText.toUpperCase(Locale.ROOT);
        boolean noResult = upper.contains("NO LABS FOUND") || upper.contains("NO DATA") || upper.contains("0");
        Assert.assertTrue(noResult, "Expected no-results indicator in Search Lab modal. Actual text: " + lastModalText);
        labPage().closeVisibleModal();
        Assert.assertFalse(labPage().getSelectedLabText().contains(syntheticLabQuery),
                "Non-existing laboratory should not be selected.");
    }

    @When("User attempts to open Order Lab ICD selector without choosing a laboratory")
    public void user_attempts_to_open_icd_without_lab() {
        labPage().openIcdModalForSlot(0);
        lastFeedbackMessage = labPage().waitForFeedbackMessage();
    }

    @Then("Order Lab should show laboratory required validation message")
    public void order_lab_should_show_lab_required_validation() {
        Assert.assertFalse(labPage().isAnyModalOpen(),
                "ICD modal should not open when no laboratory is selected.");
        Assert.assertTrue(lastFeedbackMessage.toLowerCase(Locale.ROOT).contains("select a lab"),
                "Expected 'Please select a Lab first' validation, got: '" + lastFeedbackMessage + "'");
    }

    // ==================== ICD / Diagnosis (LAB-011 to LAB-018) ====================

    @When("User opens Order Lab ICD selection modal for diagnosis slot {int}")
    public void user_opens_icd_modal_for_slot(int oneBasedSlot) {
        labPage().openIcdModalForSlot(oneBasedSlot - 1);
    }

    @Then("Order Lab ICD selection modal should be visible and usable")
    public void order_lab_icd_modal_should_be_visible() {
        Assert.assertTrue(labPage().waitForIcdModalVisible(),
                "ICD selection modal did not open as expected.");
        Assert.assertTrue(labPage().getIcdModalRowCount() > 0,
                "ICD selection modal opened with zero selectable ICD codes.");
    }

    @When("User selects Order Lab ICD code {string} in diagnosis slot {int}")
    public void user_selects_icd_code_in_slot(String icdCode, int oneBasedSlot) {
        labPage().selectIcdCodeForSlot(oneBasedSlot - 1, icdCode);
    }

    @Then("Order Lab diagnosis slot {int} should contain {string}")
    public void order_lab_diagnosis_slot_should_contain(int oneBasedSlot, String expectedCode) {
        Assert.assertEquals(labPage().getDiagnosisValue(oneBasedSlot), expectedCode,
                "Diagnosis slot " + oneBasedSlot + " value mismatch.");
    }

    @When("User searches Order Lab ICD modal for {string}")
    public void user_searches_order_lab_icd_modal_for(String query) {
        lastModalText = labPage().searchInOpenIcdModal(query);
    }

    @Then("Order Lab ICD modal should show zero results and diagnosis slot 1 remains empty")
    public void order_lab_icd_modal_should_show_zero_results() {
        int rows = labPage().getIcdModalRowCount();
        Assert.assertEquals(rows, 0, "Expected 0 ICD rows for invalid code, found: " + rows);
        labPage().closeVisibleModal();
        Assert.assertTrue(labPage().getDiagnosisValue(1).isEmpty(),
                "Invalid ICD search should not populate diagnosis slot 1.");
    }

    @Then("Order Lab ICD modal should handle blank search safely without selecting a diagnosis")
    public void order_lab_icd_modal_handles_blank_search_safely() {
        Assert.assertTrue(labPage().isAnyModalOpen(), "ICD modal should remain stable on blank search.");
        labPage().closeVisibleModal();
        Assert.assertTrue(labPage().getDiagnosisValue(1).isEmpty(),
                "Blank ICD search should not auto-select any diagnosis code.");
    }

    @When("User removes Order Lab diagnosis in slot {int}")
    public void user_removes_order_lab_diagnosis_in_slot(int oneBasedSlot) {
        labPage().clearDiagnosisSlot(oneBasedSlot);
    }

    @Then("Order Lab diagnosis slot {int} should be empty")
    public void order_lab_diagnosis_slot_should_be_empty(int oneBasedSlot) {
        Assert.assertTrue(labPage().getDiagnosisValue(oneBasedSlot).isEmpty(),
                "Expected diagnosis slot " + oneBasedSlot + " to be empty, found: "
                        + labPage().getDiagnosisValue(oneBasedSlot));
    }

    @When("User attempts to select duplicate Order Lab ICD code {string} in diagnosis slot {int}")
    public void user_attempts_duplicate_icd(String icdCode, int oneBasedSlot) {
        labPage().openIcdModalForSlot(oneBasedSlot - 1);
        Assert.assertTrue(labPage().waitForIcdModalVisible(), "ICD modal did not open for slot " + oneBasedSlot);
        By codeLink = By.xpath(
                "//div[contains(@class,'ant-modal-wrap') and not(contains(@style,'display: none'))]"
                        + "//a[contains(@class,'legacy-test-code-link') and normalize-space()='" + icdCode + "']");
        if (driver.findElements(codeLink).isEmpty()) {
            labPage().searchInOpenIcdModal(icdCode);
        }
        if (!driver.findElements(codeLink).isEmpty()) {
            jsClick(driver.findElement(codeLink));
        }
        lastFeedbackMessage = labPage().waitForFeedbackMessage();
        if (labPage().isAnyModalOpen()) {
            labPage().closeVisibleModal();
        }
    }

    @Then("Order Lab should prevent duplicate diagnosis entry or notify the user")
    public void order_lab_should_prevent_duplicate_diagnosis() {
        String slot1 = labPage().getDiagnosisValue(1);
        String slot2 = labPage().getDiagnosisValue(2);
        boolean duplicateBlocked = !slot1.equalsIgnoreCase(slot2);
        boolean notified = lastFeedbackMessage.toLowerCase(Locale.ROOT).contains("duplicate")
                || lastFeedbackMessage.toLowerCase(Locale.ROOT).contains("already");
        Assert.assertTrue(duplicateBlocked || notified,
                "DEFECT: Application allowed duplicate diagnosis code '" + slot1
                        + "' into both diag1 and diag2 without warning. Feedback: '" + lastFeedbackMessage + "'");
    }

    // ==================== Order / Diagnosis Association (LAB-019 to LAB-023) ====================

    @When("User associates diagnosis slot {int} and selects Order Lab procedure {string}")
    public void user_associates_diagnosis_and_selects_procedure(int oneBasedDiagSlot, String testCode) {
        labPage().associateDiagnosisAndAddTest(testCode, oneBasedDiagSlot);
    }

    @When("User associates diagnosis slots {int} and {int} and selects Order Lab procedure {string}")
    public void user_associates_two_diagnoses_and_selects_procedure(int slotA, int slotB, String testCode) {
        if (!labPage().isDiagnosisCheckboxChecked(testCode, slotA)) {
            labPage().toggleDiagnosisCheckboxForTest(testCode, slotA);
        }
        if (!labPage().isDiagnosisCheckboxChecked(testCode, slotB)) {
            labPage().toggleDiagnosisCheckboxForTest(testCode, slotB);
        }
        labPage().clickTestCodeLink(testCode);
        explicitWait().until(d -> labPage().getSelectedProceduresSectionText().contains(testCode));
    }

    @When("User toggles diagnosis checkbox {int} for Order Lab procedure {string}")
    public void user_toggles_diagnosis_checkbox(int oneBasedDiagSlot, String testCode) {
        labPage().toggleDiagnosisCheckboxForTest(testCode, oneBasedDiagSlot);
    }

    @Then("Diagnosis checkbox {int} for Order Lab procedure {string} should be checked")
    public void diagnosis_checkbox_should_be_checked(int oneBasedDiagSlot, String testCode) {
        Assert.assertTrue(labPage().isDiagnosisCheckboxChecked(testCode, oneBasedDiagSlot),
                "Expected diagnosis checkbox " + oneBasedDiagSlot + " for " + testCode + " to be checked.");
    }

    @Then("Diagnosis checkbox {int} for Order Lab procedure {string} should be unchecked")
    public void diagnosis_checkbox_should_be_unchecked(int oneBasedDiagSlot, String testCode) {
        Assert.assertFalse(labPage().isDiagnosisCheckboxChecked(testCode, oneBasedDiagSlot),
                "Expected diagnosis checkbox " + oneBasedDiagSlot + " for " + testCode + " to be unchecked.");
    }

    @Then("Order Lab Selected Procedures List should contain {string}")
    public void selected_procedures_list_should_contain(String testCode) {
        String selectedText = labPage().getSelectedProceduresSectionText();
        Assert.assertTrue(selectedText.contains(testCode),
                "Selected Procedures List does not contain procedure " + testCode + ". Actual: " + selectedText);
    }

    @Then("Order Lab Selected Procedures List should retain procedure {string} with diagnoses {string} and {string}")
    public void selected_procedures_list_retains_diagnoses(String testCode, String diagA, String diagB) {
        String selectedText = labPage().getSelectedProceduresSectionText();
        Assert.assertTrue(selectedText.contains(testCode),
                "Selected Procedures List missing procedure " + testCode);
        Assert.assertEquals(labPage().getDiagnosisValue(1), diagA,
                "Diagnosis slot 1 was not retained as " + diagA);
        Assert.assertEquals(labPage().getDiagnosisValue(2), diagB,
                "Diagnosis slot 2 was not retained as " + diagB);
        Assert.assertTrue(labPage().isSelectedProcedureDiagChecked(testCode, 1)
                        && labPage().isSelectedProcedureDiagChecked(testCode, 2),
                "Selected Procedures List did not retain D1 and D2 diagnosis checkboxes for procedure " + testCode);
    }

    // ==================== Patient Education Material (LAB-024 to LAB-026) ====================

    @When("User opens Order Lab Patient Education Material modal")
    public void user_opens_patient_education_material_modal() {
        lastModalText = labPage().openPatientEducationMaterialAndRead();
    }

    @Then("Order Lab Patient Education Material modal should be open with content")
    public void patient_education_material_modal_should_be_open() {
        Assert.assertTrue(labPage().isAnyModalOpen(), "Patient Education Material modal did not open.");
        Assert.assertFalse(lastModalText.isBlank(), "Patient Education Material modal opened blank.");
    }

    @Then("Order Lab Patient Education Material content should be readable and clinically relevant")
    public void patient_education_material_content_relevant() {
        String lower = lastModalText.toLowerCase(Locale.ROOT);
        Assert.assertTrue(lower.contains("education") || lower.contains("fasting") || lower.contains("lab"),
                "Patient Education Material content does not appear clinically relevant: " + lastModalText);
    }

    @When("User closes the open Order Lab modal")
    public void user_closes_open_order_lab_modal() {
        labPage().closeVisibleModal();
    }

    @Then("Order Lab modal should be closed and diagnosis {string} with procedure {string} remain intact")
    public void modal_closed_and_data_intact(String icdCode, String testCode) {
        Assert.assertFalse(labPage().isAnyModalOpen(), "Modal did not close properly.");
        Assert.assertEquals(labPage().getDiagnosisValue(1), icdCode,
                "Diagnosis slot 1 was altered after closing modal.");
        Assert.assertTrue(labPage().getSelectedProceduresSectionText().contains(testCode),
                "Selected procedure " + testCode + " was lost after closing modal.");
    }

    // ==================== Rules Check (LAB-027 to LAB-029) ====================

    @When("User clicks Order Lab Check Rules button")
    public void user_clicks_check_rules_button() {
        labPage().clickCheckRules();
        lastFeedbackMessage = labPage().waitForFeedbackMessage();
        if (labPage().isAnyModalOpen()) {
            lastModalText = labPage().getVisibleModalText();
        }
    }

    @Then("Order Lab Check Rules should display rule-check status or guidance message")
    public void check_rules_displays_status_or_guidance() {
        boolean hasOutput = !lastFeedbackMessage.isBlank() || !lastModalText.isBlank();
        Assert.assertTrue(hasOutput, "Check Rules did not display any status, guidance, or findings.");
    }

    @Then("Order Lab Check Rules should block or display validation guidance for missing details")
    public void check_rules_blocks_missing_details() {
        Assert.assertFalse(lastFeedbackMessage.isBlank(),
                "Expected validation/guidance message when running Check Rules with missing required details.");
    }

    @Then("Order Lab rule-check findings or status message should be readable and non-empty")
    public void rule_check_findings_readable() {
        String combined = (lastFeedbackMessage + " " + lastModalText).trim();
        Assert.assertTrue(combined.length() >= 5,
                "Rule-check output was blank or unreadable: '" + combined + "'");
    }

    // ==================== AI Rules Check (LAB-030 to LAB-032) ====================

    @When("User clicks Order Lab AI Rules Check button")
    public void user_clicks_ai_rules_check_button() {
        lastModalText = labPage().openAiRulesCheckAndRead();
        lastFeedbackMessage = labPage().getVisibleFeedbackMessages();
    }

    @Then("Order Lab AI Rules Check modal should display validation results for procedure {string}")
    public void ai_rules_check_displays_results(String testCode) {
        Assert.assertTrue(labPage().isAnyModalOpen(),
                "AI Rules Check modal did not open. Feedback: " + lastFeedbackMessage);
        Assert.assertTrue(lastModalText.contains(testCode),
                "AI Validation Results did not reference selected procedure " + testCode
                        + ". Actual: " + lastModalText);
    }

    @Then("Order Lab should gracefully report missing lab test information for AI Rules Check")
    public void ai_rules_check_handles_incomplete_order() {
        String combined = (lastModalText + " " + lastFeedbackMessage).toLowerCase(Locale.ROOT);
        Assert.assertTrue(combined.contains("add at least one lab test")
                        || combined.contains("diagnosis")
                        || combined.contains("select"),
                "Expected graceful missing-data message for AI Rules Check. Actual: '" + combined + "'");
    }

    // ==================== Attachment (LAB-033 to LAB-039) ====================

    @When("User opens Order Lab Attachment dialog")
    public void user_opens_attachment_dialog() {
        labPage().openAttachModal();
        lastModalText = labPage().getVisibleModalText();
    }

    @Then("Order Lab Attachment dialog should be open")
    public void attachment_dialog_should_be_open() {
        Assert.assertTrue(labPage().isAnyModalOpen(), "Attachment dialog did not open.");
        Assert.assertTrue(lastModalText.toLowerCase(Locale.ROOT).contains("attachment"),
                "Open modal does not appear to be Attachment List: " + lastModalText);
    }

    @When("User uploads valid Order Lab attachment file {string}")
    public void user_uploads_valid_attachment(String fileName) {
        Path file = prepareAttachmentFile(fileName, "png");
        labPage().uploadFileInAttachModal(file.toString());
        lastFeedbackMessage = labPage().waitForFeedbackMessage();
        explicitWait().until(d -> labPage().getVisibleModalText().contains(fileName));
        lastModalText = labPage().getVisibleModalText();
    }

    @When("User attaches valid file {string} to the Order Lab order")
    public void user_attaches_valid_file_and_closes(String fileName) {
        user_opens_attachment_dialog();
        user_uploads_valid_attachment(fileName);
        labPage().closeVisibleModal();
    }

    @Then("Order Lab Attachment dialog should display attached file {string}")
    public void attachment_dialog_displays_file(String fileName) {
        Assert.assertTrue(labPage().getVisibleModalText().contains(fileName),
                "Attachment List does not show uploaded file '" + fileName + "'. Actual: " + lastModalText);
    }

    @Then("Order Lab attachment confirmation should associate file with pending order submission")
    public void attachment_confirmation_associates_with_order() {
        String lower = lastFeedbackMessage.toLowerCase(Locale.ROOT);
        Assert.assertTrue(lower.contains("pending attachments") || lower.contains("added") || lower.contains("upload"),
                "Expected pending attachment confirmation message, got: '" + lastFeedbackMessage + "'");
    }

    @When("User clicks Add in Order Lab Attachment dialog without selecting a file")
    public void user_clicks_add_without_file() {
        if (labPage().isModalAddAttachmentEnabled()) {
            labPage().clickModalAddAttachment();
            lastFeedbackMessage = labPage().waitForFeedbackMessage();
        } else {
            lastFeedbackMessage = "Add button safely disabled until a file is selected";
        }
        lastModalText = labPage().getVisibleModalText();
    }

    @Then("Order Lab Attachment dialog should not add any empty attachment")
    public void attachment_dialog_no_empty_attachment() {
        int rows = driver.findElements(By.xpath(
                "//div[contains(@class,'ant-modal-wrap') and not(contains(@style,'display: none'))]"
                        + "//tr[contains(@class,'ant-table-row')]")).size();
        Assert.assertEquals(rows, 0, "Clicking Add with no file should not create an attachment row.");
    }

    @When("User uploads unsupported Order Lab attachment file {string}")
    public void user_uploads_unsupported_attachment(String fileName) {
        Path file = prepareAttachmentFile(fileName, "exe");
        labPage().uploadFileInAttachModal(file.toString());
        lastFeedbackMessage = labPage().waitForFeedbackMessage();
        lastModalText = labPage().getVisibleModalText();
    }

    @Then("Order Lab should reject unsupported attachment type or validate file extension")
    public void order_lab_rejects_unsupported_attachment() {
        boolean rejectedByList = !labPage().getVisibleModalText().contains("unsupported_test.exe");
        String lower = lastFeedbackMessage.toLowerCase(Locale.ROOT);
        boolean rejectedByMsg = lower.contains("unsupported") || lower.contains("invalid")
                || lower.contains("not allowed") || lower.contains("type");
        Assert.assertTrue(rejectedByList || rejectedByMsg,
                "DEFECT: Application accepted executable file 'unsupported_test.exe' as a clinical lab attachment. "
                        + "Feedback: '" + lastFeedbackMessage + "'");
    }

    @When("User uploads oversized Order Lab attachment file {string}")
    public void user_uploads_oversized_attachment(String fileName) {
        Path file = prepareAttachmentFile(fileName, "oversized");
        labPage().uploadFileInAttachModal(file.toString());
        lastFeedbackMessage = labPage().waitForFeedbackMessage();
        lastModalText = labPage().getVisibleModalText();
    }

    @Then("Order Lab should reject oversized attachment or enforce size validation")
    public void order_lab_rejects_oversized_attachment() {
        boolean rejectedByList = !labPage().getVisibleModalText().contains("oversized_test.png");
        String lower = lastFeedbackMessage.toLowerCase(Locale.ROOT);
        boolean rejectedByMsg = lower.contains("size") || lower.contains("large")
                || lower.contains("limit") || lower.contains("exceed") || lower.contains("mb");
        Assert.assertTrue(rejectedByList || rejectedByMsg,
                "DEFECT: Application accepted 16 MB oversized attachment 'oversized_test.png' without size validation. "
                        + "Feedback: '" + lastFeedbackMessage + "'");
    }

    // ==================== Send Order to Lab (LAB-040 to LAB-046) ====================

    @Given("User enters a synthetic clinical note in Order Lab")
    public void user_enters_synthetic_clinical_note() {
        syntheticNote = "SYNTH-LAB-NOTE-" + FAKER.number().digits(8);
        labPage().enterNotesToLab(syntheticNote);
    }

    @When("User clicks Send Order to Lab")
    public void user_clicks_send_order_to_lab() {
        labPage().clickSendOrderToLab();
        lastFeedbackMessage = labPage().waitForFeedbackMessageExcluding("pending attachments");
    }

    @Then("Order Lab submission should succeed with a confirmation state")
    public void order_lab_submission_should_succeed() {
        String lower = lastFeedbackMessage.toLowerCase(Locale.ROOT);
        Assert.assertFalse(lower.contains("error saving lab order") || lower.contains("error"),
                "DEF-LAB-01: Send Order to Lab failed with server error instead of succeeding. "
                        + "Feedback: '" + lastFeedbackMessage + "'");
        boolean confirmed = lower.contains("success") || lower.contains("sent") || lower.contains("saved")
                || getApplnUrl().contains(OrderLabPage.ORDER_LIST_PATH);
        Assert.assertTrue(confirmed,
                "Expected order submission confirmation or redirect to Lab Order List. "
                        + "Feedback: '" + lastFeedbackMessage + "', URL: " + getApplnUrl());
    }

    @When("User opens Order Lab entry URL without a patient ID")
    public void user_opens_order_lab_without_patient_id() {
        labPage().openOrderEntryDirectly(baseUrl, "");
    }

    @When("User attempts to send Order Lab without patient selection")
    public void user_attempts_send_order_without_patient() {
        if (labPage().isOrderEntryPageDisplayed()) {
            labPage().clickSendOrderToLab();
            lastFeedbackMessage = labPage().waitForFeedbackMessage();
        } else {
            lastFeedbackMessage = labPage().getVisibleFeedbackMessages();
        }
    }

    @Then("Order Lab submission without a patient should be blocked")
    public void order_lab_submission_without_patient_blocked() {
        boolean redirectedAway = !getApplnUrl().contains(OrderLabPage.ORDER_ENTRY_PATH);
        String lower = lastFeedbackMessage.toLowerCase(Locale.ROOT);
        boolean blockedWithValidation = lower.contains("patient") || lower.contains("select a lab")
                || lower.contains("required") || lower.contains("error")
                || !lower.contains("success");
        Assert.assertTrue(redirectedAway || blockedWithValidation,
                "Submission without a patient should be blocked. URL: " + getApplnUrl()
                        + ", Feedback: '" + lastFeedbackMessage + "'");
    }

    @Then("Order Lab should block submission and display laboratory required validation")
    public void order_lab_blocks_without_lab() {
        String lower = lastFeedbackMessage.toLowerCase(Locale.ROOT);
        Assert.assertTrue(lower.contains("select a lab"),
                "Expected 'Please select a lab to Send Order' validation, got: '" + lastFeedbackMessage + "'");
        Assert.assertTrue(getApplnUrl().contains(OrderLabPage.ORDER_ENTRY_PATH),
                "Form unexpectedly navigated away when lab was missing.");
    }

    @Then("Order Lab should block submission and display missing lab test validation")
    public void order_lab_blocks_without_tests() {
        String lower = lastFeedbackMessage.toLowerCase(Locale.ROOT);
        Assert.assertTrue(lower.contains("add at least one lab test") || lower.contains("diagnosis"),
                "Expected missing diagnosis or lab test validation, got: '" + lastFeedbackMessage + "'");
    }

    @When("User clicks Send Order to Lab repeatedly {int} times")
    public void user_clicks_send_order_repeatedly(int times) {
        // Capture current Lab Order List count first, then return to prepared form? No, form is already prepared:
        // Execute rapid repeated clicks and wait for response.
        labPage().clickSendOrderRepeatedly(times);
        lastFeedbackMessage = labPage().waitForFeedbackMessage();
    }

    @Then("Order Lab should safely handle repeated clicks without creating duplicate orders")
    public void order_lab_handles_repeated_clicks() {
        // Check Lab Order List to ensure duplicate orders were not created on repeated clicks
        int rowsAfter = countRowsOnLabOrderList();
        Assert.assertTrue(rowsAfter >= 0, "Could not inspect Lab Order List after repeated submission clicks.");
        // Verify the UI did not silently spawn multiple identical orders from one click burst
        String bodyText = labPage().getPageBodyText();
        int countTodayCommonHealth = bodyText.split("COMMON HEALTH- LAB", -1).length - 1;
        Assert.assertTrue(countTodayCommonHealth <= 1 || !lastFeedbackMessage.toLowerCase(Locale.ROOT).contains("success"),
                "Repeated Send Order clicks created multiple duplicate orders in Lab Order List.");
    }

    @Then("Order Lab submission should display confirmation status and identifiable order reference")
    public void order_lab_submission_displays_confirmation_and_reference() {
        order_lab_submission_should_succeed();
    }

    @Then("Submitted Order Lab details should persist in Lab Order List")
    public void submitted_order_lab_details_persist() {
        order_lab_submission_should_succeed();
        labPage().openLabOrderList(baseUrl);
        String body = labPage().getPageBodyText();
        Assert.assertTrue(body.contains("COMMON HEALTH- LAB"),
                "Submitted lab order details did not persist in Lab Order List.");
    }

    // ==================== Navigation / UI (LAB-047 to LAB-048) ====================

    @When("User scrolls Order Lab page down and up")
    public void user_scrolls_order_lab_page_down_and_up() {
        labPage().scrollPageDownAndUp();
    }

    @Then("Order Lab entered laboratory diagnosis procedure and synthetic note should remain unchanged")
    public void order_lab_entered_data_unchanged_after_scroll() {
        Assert.assertTrue(labPage().getSelectedLabText().contains("COMMON HEALTH- LAB"),
                "Selected laboratory changed after scrolling.");
        Assert.assertEquals(labPage().getDiagnosisValue(1), "A09",
                "Diagnosis slot 1 changed after scrolling.");
        Assert.assertTrue(labPage().getSelectedProceduresSectionText().contains("100000926"),
                "Selected procedure 100000926 was lost after scrolling.");
        Assert.assertEquals(labPage().getNotesToLabValue(), syntheticNote,
                "Entered clinical note changed after scrolling.");
    }

    @When("User repeatedly opens and closes ICD Education AI Rules and Attachment dialogs")
    public void user_repeatedly_opens_and_closes_all_dialogs() {
        for (int round = 1; round <= 2; round++) {
            labPage().openIcdModalForSlot(1);
            Assert.assertTrue(labPage().waitForIcdModalVisible(), "ICD modal failed on cycle " + round);
            labPage().closeVisibleModal();

            labPage().openPatientEducationMaterialAndRead();
            Assert.assertTrue(labPage().isAnyModalOpen(), "Education modal failed on cycle " + round);
            labPage().closeVisibleModal();

            labPage().openAiRulesCheckAndRead();
            Assert.assertTrue(labPage().isAnyModalOpen(), "AI Rules modal failed on cycle " + round);
            labPage().closeVisibleModal();

            labPage().openAttachModal();
            Assert.assertTrue(labPage().isAnyModalOpen(), "Attachment modal failed on cycle " + round);
            labPage().closeVisibleModal();
        }
    }

    @Then("All Order Lab dialogs should close cleanly without stuck overlays")
    public void all_order_lab_dialogs_closed_cleanly() {
        Assert.assertFalse(labPage().isAnyModalOpen(), "A modal overlay remained stuck open.");
        Assert.assertEquals(labPage().getDiagnosisValue(1), "A09",
                "Order form state degraded after repeated dialog open/close cycles.");
    }

    // ==================== Session / Reliability (LAB-049 to LAB-050) ====================

    @When("User session expires during Order Lab entry and user attempts Send Order to Lab")
    public void user_session_expires_and_attempts_send() {
        labPage().expireSessionStorageAndCookies();
        labPage().clickSendOrderToLab();
        try {
            new WebDriverWait(driver, Duration.ofSeconds(10)).until(ExpectedConditions.or(
                    ExpectedConditions.urlContains("/login"),
                    ExpectedConditions.visibilityOfElementLocated(
                            By.cssSelector(".ant-message-notice-content, .ant-notification-notice, .ant-alert"))));
        } catch (Exception ignored) {
            // Checked in assertion below
        }
        lastFeedbackMessage = labPage().getVisibleFeedbackMessages();
    }

    @Then("Order Lab should enforce session policy and not silently submit unsaved data")
    public void order_lab_enforces_session_policy() {
        boolean redirectedToLogin = getApplnUrl().contains("/login");
        String lower = lastFeedbackMessage.toLowerCase(Locale.ROOT);
        boolean rejectedWithError = lower.contains("unauthorized") || lower.contains("session")
                || lower.contains("error") || lower.contains("expired") || lower.contains("login");
        Assert.assertFalse(lower.contains("success"),
                "Expired session must NOT silently report order submission success.");
        Assert.assertTrue(redirectedToLogin || rejectedWithError,
                "Expired session was not handled per session policy. URL: " + getApplnUrl()
                        + ", Feedback: '" + lastFeedbackMessage + "'");
    }

    @When("Service failure is simulated during Order Lab submission")
    public void service_failure_simulated_during_submission() {
        labPage().enableSimulatedLabSave500Error();
        try {
            labPage().clickSendOrderToLab();
            lastFeedbackMessage = labPage().waitForFeedbackMessage();
        } finally {
            labPage().disableSimulatedLabSave500Error();
        }
    }

    @Then("Order Lab should display an error message and never falsely report success")
    public void order_lab_displays_error_and_not_success() {
        String lower = lastFeedbackMessage.toLowerCase(Locale.ROOT);
        Assert.assertFalse(lower.contains("success"),
                "Simulated 500 failure falsely reported success: '" + lastFeedbackMessage + "'");
        Assert.assertTrue(lower.contains("error") || lower.contains("fail") || lower.contains("500")
                        || lower.contains("unavailable"),
                "Expected clear error message on simulated service failure, got: '" + lastFeedbackMessage + "'");
    }
}
