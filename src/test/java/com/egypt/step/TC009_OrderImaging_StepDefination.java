package com.egypt.step;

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
import com.egypt.page.OrderImagingPage;
import com.egypt.utills.BaseClass;
import com.egypt.utills.ConfigReader;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import net.datafaker.Faker;

/**
 * Step Definitions for TC009_OrderImaging.feature (@OrderImaging, TC-IMG-001 through TC-IMG-032).
 * Engineering & Compliance Standards:
 * - Zero Thread.sleep(): all waits use explicit WebDriverWait + ExpectedConditions.
 * - Synthetic non-PII data via Datafaker (net.datafaker.Faker for Java 17+).
 * - HIPAA Test Hygiene: never log raw patient names/PII in assertion messages (mask IDs as PID-****XXXX).
 */
public class TC009_OrderImaging_StepDefination extends BaseClass {

    private static final Faker FAKER = new Faker(Locale.ENGLISH);
    private static final String DEFAULT_BASE_URL = "http://140.245.197.45:8080/ehb-QA";
    private static final Path ATTACHMENTS_DIR = Paths.get("target", "test-attachments").toAbsolutePath();

    private static final String TINY_PNG_BASE64 =
            "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mP8/x8AAwMCAO+ip1sAAAAASUVORK5CYII=";

    private OrderImagingPage imagingPage;
    private String baseUrl = DEFAULT_BASE_URL;

    // Shared scenario state (non-PII identifiers only)
    private String lastFeedbackMessage = "";
    private String lastModalText = "";
    private String generatedOrderId = "";
    private int orderListCountBefore = -1;
    private boolean unauthorizedDenied = false;

    private OrderImagingPage page() {
        if (imagingPage == null) {
            imagingPage = new OrderImagingPage(driver);
        }
        return imagingPage;
    }

    private WebDriverWait explicitWait() {
        int timeout = Math.max(15, ConfigReader.getInt("wait.explicit"));
        return new WebDriverWait(driver, Duration.ofSeconds(timeout));
    }

    private String resolveBaseUrl() {
        String configured = ConfigReader.get("app.url");
        return (configured == null || configured.isBlank()) ? DEFAULT_BASE_URL : configured.replaceAll("/$", "");
    }

    /** HIPAA-safe ID masker (logs PID-****7234, never raw patient names or full PHI). */
    private String maskPid(String rawPid) {
        if (rawPid == null || rawPid.length() <= 4) {
            return "PID-****";
        }
        return "PID-****" + rawPid.substring(rawPid.length() - 4);
    }

    private Path prepareAttachmentFile(String fileName, boolean isPng) {
        try {
            Files.createDirectories(ATTACHMENTS_DIR);
            Path target = ATTACHMENTS_DIR.resolve(fileName);
            if (isPng) {
                Files.write(target, Base64.getDecoder().decode(TINY_PNG_BASE64));
            } else {
                Files.write(target, "MZ_SYNTHETIC_UNSUPPORTED_IMAGING_TEST".getBytes(StandardCharsets.UTF_8));
            }
            return target;
        } catch (IOException e) {
            throw new RuntimeException("Failed to prepare attachment fixture: " + fileName, e);
        }
    }

    // ==================== Setup & Preconditions ====================

    @Given("Staff user logs into Order Imaging module with configured credentials")
    public void staff_user_logs_into_order_imaging_module() throws InterruptedException {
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
                "Staff login did not reach dashboard.");

        imagingPage = new OrderImagingPage(driver);
    }

    @Given("Order Imaging form is open for patient {string}")
    public void order_imaging_form_is_open_for_patient(String patientId) {
        page().openImagingPatientSearch(baseUrl);
        page().searchPatientById(patientId);
        page().openPatientFromSearchResults(patientId);
        Assert.assertTrue(page().isOrderEntryPageDisplayed(),
                "Order Imaging form did not open for " + maskPid(patientId));
    }

    @Given("Order Imaging form is open for patient {string} with provider {string}")
    public void order_imaging_form_open_with_provider(String patientId, String provider) {
        order_imaging_form_is_open_for_patient(patientId);
        page().selectImagingProvider(provider);
        Assert.assertTrue(page().getSelectedProviderText().contains(provider),
                "Selected imaging provider did not match expected: " + provider);
    }

    @Given("Order Imaging form is ready for patient {string} with provider {string} diagnosis {string} and procedure {string}")
    public void order_imaging_form_ready(String patientId, String provider, String icdCode, String procedureCode) {
        order_imaging_form_open_with_provider(patientId, provider);
        page().selectIcdCodeForSlot(0, icdCode);
        page().associateDiagnosisAndAddProcedure(procedureCode, 1);
        Assert.assertTrue(page().getSelectedProceduresSectionText().contains(procedureCode),
                "Procedure " + procedureCode + " not added for " + maskPid(patientId));
    }

    @Given("User records current Order Imaging list count before submission")
    public void user_records_current_order_list_count() {
        page().openImagingOrderList(baseUrl);
        orderListCountBefore = page().getOrderListRowCount();
    }

    // ==================== Patient Search & Selection (TC-IMG-001 to TC-IMG-005, 024-025) ====================

    @When("User navigates to Order Imaging patient search page")
    public void user_navigates_to_order_imaging_patient_search_page() {
        page().openImagingPatientSearch(baseUrl);
    }

    @Then("Order Imaging patient search page title and search controls should be visible without errors")
    public void order_imaging_patient_search_visible_without_errors() {
        String title = driver.getTitle();
        Assert.assertFalse(title == null || title.isBlank(), "Page title was blank.");
        Assert.assertTrue(page().arePatientSearchControlsVisible(),
                "Expected Order Imaging patient search controls (#pid, #pfnme, Search) to be visible.");
        String bodyLower = page().getPageBodyText().toLowerCase(Locale.ROOT);
        Assert.assertFalse(bodyLower.contains("whitelabel error") || bodyLower.contains("internal server error"),
                "Unexpected server error displayed on Order Imaging patient search page.");
    }

    @When("User searches Order Imaging patient by ID {string}")
    public void user_searches_order_imaging_patient_by_id(String patientId) {
        page().searchPatientById(patientId);
    }

    @When("User searches Order Imaging patient using a non-existing synthetic patient ID")
    public void user_searches_non_existing_synthetic_patient_id() {
        String syntheticMissingPid = "99999" + FAKER.number().digits(5);
        page().searchPatientById(syntheticMissingPid);
    }

    @Then("Order Imaging patient search results should contain only matching patient {string}")
    public void order_imaging_results_contain_only_matching_patient(String patientId) {
        List<String> rows = page().getPatientRowTexts();
        Assert.assertEquals(rows.size(), 1,
                "Expected exactly 1 matching row for " + maskPid(patientId) + ", found: " + rows.size());
        Assert.assertTrue(rows.get(0).contains(patientId),
                "Search result row did not match " + maskPid(patientId));
    }

    @Then("Order Imaging patient search should display zero matching patients")
    public void order_imaging_search_zero_matching_patients() {
        int count = page().getPatientRowCount();
        Assert.assertEquals(count, 0, "Expected 0 matching patients for non-existing ID, found: " + count);
    }

    @When("User navigates to Order Imaging search results page {int}")
    public void user_navigates_to_search_results_page(int pageNum) {
        page().goToSearchResultPage(pageNum);
    }

    @Then("Order Imaging search results page {int} should be active with patient records")
    public void order_imaging_search_page_active_with_records(int pageNum) {
        Assert.assertTrue(page().isSearchResultPageActive(pageNum),
                "Pagination indicator did not reflect active page " + pageNum);
        Assert.assertTrue(page().getPatientRowCount() > 0,
                "Expected patient records on search results page " + pageNum);
    }

    @When("User selects patient {string} from Order Imaging search results")
    public void user_selects_patient_from_results(String patientId) {
        page().openPatientFromSearchResults(patientId);
    }

    @Then("Order Imaging new order page should be open for patient {string}")
    public void order_imaging_new_order_page_open(String patientId) {
        Assert.assertTrue(page().isOrderEntryPageDisplayed(),
                "Order Imaging entry page did not open for " + maskPid(patientId));
        Assert.assertTrue(getApplnUrl().contains("pid=" + patientId) && getApplnUrl().contains("action=new"),
                "URL missing expected patient/action context for " + maskPid(patientId) + ": " + getApplnUrl());
    }

    @Then("Order Imaging form should display patient context and order entry sections without errors")
    public void order_imaging_form_displays_context_and_sections() {
        String body = page().getPageBodyText();
        Assert.assertTrue(body.contains("Name:") && body.contains("Sex / DOB:"),
                "Patient context banner missing on Order Imaging form.");
        Assert.assertTrue(page().getAvailableProcedureCount() > 0,
                "Available Imaging procedures table did not load.");
        Assert.assertFalse(body.toLowerCase(Locale.ROOT).contains("internal server error"),
                "Server error rendered on Order Imaging form.");
    }

    // ==================== Provider, Diagnosis & Procedure Selection (TC-IMG-006 to TC-IMG-012, 026) ====================

    @When("User selects Order Imaging provider {string}")
    public void user_selects_order_imaging_provider(String provider) {
        page().selectImagingProvider(provider);
    }

    @Then("Selected Order Imaging provider should display {string}")
    public void selected_order_imaging_provider_should_display(String expectedProvider) {
        String actual = page().getSelectedProviderText();
        Assert.assertTrue(actual.contains(expectedProvider),
                "Expected provider containing '" + expectedProvider + "', found '" + actual + "'");
    }

    @When("User opens Order Imaging ICD modal for diagnosis slot {int}")
    public void user_opens_order_imaging_icd_modal(int oneBasedSlot) {
        page().openIcdModalForSlot(oneBasedSlot - 1);
    }

    @Then("Order Imaging ICD selection modal should be open and usable")
    public void order_imaging_icd_modal_open_and_usable() {
        Assert.assertTrue(page().waitForIcdModalVisible(), "ICD selection modal did not open.");
        Assert.assertTrue(page().getIcdModalRowCount() > 0, "ICD selection modal displayed 0 rows.");
    }

    @When("User selects Order Imaging ICD code {string} in diagnosis slot {int}")
    public void user_selects_order_imaging_icd_code(String icdCode, int oneBasedSlot) {
        page().selectIcdCodeForSlot(oneBasedSlot - 1, icdCode);
    }

    @Then("Order Imaging diagnosis slot {int} should contain {string}")
    public void order_imaging_diagnosis_slot_should_contain(int oneBasedSlot, String expectedCode) {
        Assert.assertEquals(page().getDiagnosisValue(oneBasedSlot), expectedCode,
                "Diagnosis slot " + oneBasedSlot + " mismatch.");
    }

    @When("User selects diagnosis checkboxes {int} and {int} for Order Imaging procedure {string}")
    public void user_selects_two_diagnosis_checkboxes(int slotA, int slotB, String procedureCode) {
        page().setDiagnosisCheckboxForProcedure(procedureCode, slotA, true);
        page().setDiagnosisCheckboxForProcedure(procedureCode, slotB, true);
    }

    @Then("Diagnosis checkboxes {int} and {int} for Order Imaging procedure {string} should be selected")
    public void diagnosis_checkboxes_should_be_selected(int slotA, int slotB, String procedureCode) {
        Assert.assertTrue(page().isDiagnosisCheckboxChecked(procedureCode, slotA),
                "Diagnosis checkbox " + slotA + " not selected for procedure " + procedureCode);
        Assert.assertTrue(page().isDiagnosisCheckboxChecked(procedureCode, slotB),
                "Diagnosis checkbox " + slotB + " not selected for procedure " + procedureCode);
    }

    @When("User associates diagnosis slot {int} and selects Order Imaging procedure {string}")
    public void user_associates_diagnosis_and_selects_procedure(int oneBasedSlot, String procedureCode) {
        page().associateDiagnosisAndAddProcedure(procedureCode, oneBasedSlot);
    }

    @Then("Order Imaging Selected Procedures List should contain {string}")
    public void order_imaging_selected_procedures_should_contain(String procedureCode) {
        String text = page().getSelectedProceduresSectionText();
        Assert.assertTrue(text.contains(procedureCode),
                "Selected Procedures List missing procedure " + procedureCode + ". Actual: " + text);
    }

    @When("User attempts to add Order Imaging procedure {string} with diagnosis checkbox {int} unchecked")
    public void user_attempts_add_procedure_with_checkbox_unchecked(String procedureCode, int oneBasedSlot) {
        page().setDiagnosisCheckboxForProcedure(procedureCode, oneBasedSlot, false);
        page().clickProcedureCodeLink(procedureCode);
        lastFeedbackMessage = page().waitForFeedbackMessage();
    }

    @Then("Unchecked diagnosis should block adding procedure {string} to Selected Procedures List")
    public void unchecked_diagnosis_blocks_procedure(String procedureCode) {
        Assert.assertFalse(page().isDiagnosisCheckboxChecked(procedureCode, 1),
                "Diagnosis checkbox 1 unexpectedly became checked.");
        Assert.assertFalse(page().getSelectedProceduresSectionText().contains(procedureCode),
                "Procedure " + procedureCode + " should NOT be added when diagnosis checkbox is unchecked.");
        Assert.assertTrue(lastFeedbackMessage.toLowerCase(Locale.ROOT).contains("diagnos"),
                "Expected diagnosis-selection validation message, got: '" + lastFeedbackMessage + "'");
    }

    // ==================== Check Rules & AI Rules Check (TC-IMG-013 to TC-IMG-015) ====================

    @When("User clicks Order Imaging Check Rules button")
    public void user_clicks_check_rules() {
        Assert.assertTrue(page().isCheckRulesButtonVisible(), "Check Rules button is not visible.");
        page().clickCheckRules();
        lastFeedbackMessage = page().waitForFeedbackMessage();
        if (page().isAnyModalOpen()) {
            lastModalText = page().getVisibleModalText();
        }
    }

    @Then("Order Imaging Check Rules should display a readable validation result or guidance message")
    public void check_rules_displays_readable_output() {
        String combined = (lastFeedbackMessage + " " + lastModalText).trim();
        Assert.assertTrue(combined.length() >= 5,
                "Check Rules did not display a readable result or guidance message.");
    }

    @When("User clicks Order Imaging AI Rules Check button")
    public void user_clicks_ai_rules_check() {
        lastModalText = page().openAiRulesCheckAndRead();
        lastFeedbackMessage = page().getVisibleFeedbackMessages();
    }

    @Then("Order Imaging AI Rules Check should display validation results for procedure {string}")
    public void ai_rules_check_displays_results(String procedureCode) {
        Assert.assertTrue(page().isAnyModalOpen(),
                "AI Rules Check modal did not open. Feedback: " + lastFeedbackMessage);
        Assert.assertTrue(lastModalText.contains(procedureCode),
                "AI Validation Results did not reference procedure " + procedureCode + ". Actual: " + lastModalText);
    }

    @When("User closes the open Order Imaging modal")
    public void user_closes_open_order_imaging_modal() {
        page().closeVisibleModal();
    }

    @Then("Order Imaging modal should close cleanly and retain diagnosis {string} and procedure {string}")
    public void modal_closes_cleanly_and_retains_data(String icdCode, String procedureCode) {
        Assert.assertFalse(page().isAnyModalOpen(), "Modal remained open after clicking Close.");
        Assert.assertEquals(page().getDiagnosisValue(1), icdCode, "Diagnosis slot 1 lost after closing modal.");
        Assert.assertTrue(page().getSelectedProceduresSectionText().contains(procedureCode),
                "Procedure " + procedureCode + " lost after closing modal.");
    }

    // ==================== Attachments (TC-IMG-016 to TC-IMG-018, 028) ====================

    @When("User opens Order Imaging Attachment panel")
    public void user_opens_attachment_panel() {
        page().openAttachModal();
        lastModalText = page().getVisibleModalText();
    }

    @Then("Order Imaging Attachment panel and file chooser should be visible")
    public void attachment_panel_and_file_chooser_visible() {
        Assert.assertTrue(page().isAnyModalOpen(), "Attachment modal did not open.");
        Assert.assertTrue(page().isAttachFileInputAvailable(), "File chooser input not found in Attachment modal.");
    }

    @When("User uploads valid Order Imaging attachment {string}")
    public void user_uploads_valid_attachment(String fileName) {
        Path file = prepareAttachmentFile(fileName, true);
        page().uploadFileInAttachModal(file.toString());
        lastFeedbackMessage = page().waitForFeedbackMessage();
        explicitWait().until(d -> page().getVisibleModalText().contains(fileName));
        lastModalText = page().getVisibleModalText();
    }

    @Then("Order Imaging Attachment panel should display attached file {string}")
    public void attachment_panel_displays_file(String fileName) {
        Assert.assertTrue(page().getVisibleModalText().contains(fileName),
                "Expected attached file '" + fileName + "' in Document List. Actual: " + lastModalText);
    }

    @When("User selects Order Imaging file {string} without clicking Add")
    public void user_selects_file_without_add(String fileName) {
        Path file = prepareAttachmentFile(fileName, true);
        page().chooseFileInAttachModalWithoutAdd(file.toString());
    }

    @Then("Order Imaging Attachment panel should not falsely show {string} as uploaded")
    public void attachment_panel_does_not_falsely_show_uploaded(String fileName) {
        Assert.assertEquals(page().getAttachmentModalRowCount(), 0,
                "Closing attachment panel without Add should not show any uploaded attachment row.");
        Assert.assertFalse(page().getVisibleModalText().contains(fileName),
                "Unuploaded file '" + fileName + "' was falsely shown as attached.");
    }

    @When("User uploads unsupported Order Imaging attachment {string}")
    public void user_uploads_unsupported_attachment(String fileName) {
        Path file = prepareAttachmentFile(fileName, false);
        page().uploadFileInAttachModal(file.toString());
        lastFeedbackMessage = page().waitForFeedbackMessage();
        lastModalText = page().getVisibleModalText();
    }

    @Then("Order Imaging should reject unsupported attachment and not show it as uploaded")
    public void order_imaging_rejects_unsupported_attachment() {
        boolean notInList = !page().getVisibleModalText().contains("unsupported_imaging_test.exe");
        String lower = lastFeedbackMessage.toLowerCase(Locale.ROOT);
        boolean rejectedMsg = lower.contains("unsupported") || lower.contains("invalid")
                || lower.contains("not allowed") || lower.contains("type");
        Assert.assertTrue(notInList || rejectedMsg,
                "DEF-IMG-01: Order Imaging Attachment panel accepted executable file 'unsupported_imaging_test.exe' "
                        + "without file-type validation. Feedback: '" + lastFeedbackMessage + "'");
    }

    // ==================== Order Submission, Order List, Details & Skip Approval (TC-IMG-019 to 024, 027, 029-032) ====================

    @When("User clicks Order Imaging Send Order button")
    public void user_clicks_send_order() {
        page().clickSendOrder();
        lastFeedbackMessage = page().waitForFeedbackMessageExcluding("pending attachments");
        generatedOrderId = page().extractOrderId(lastFeedbackMessage);
    }

    @Then("Order Imaging submission should succeed with a generated Order ID")
    public void order_imaging_submission_succeeds_with_order_id() {
        String lower = lastFeedbackMessage.toLowerCase(Locale.ROOT);
        Assert.assertTrue(lower.contains("created successfully") || lower.contains("success"),
                "Expected Imaging order success confirmation, got: '" + lastFeedbackMessage + "'");
        Assert.assertFalse(generatedOrderId.isBlank(),
                "No generated Order ID captured from confirmation message: '" + lastFeedbackMessage + "'");
    }

    @Then("Newly generated Order Imaging record should appear in Image Order List with provider {string}")
    public void newly_generated_order_appears_in_list(String expectedProvider) {
        page().openImagingOrderList(baseUrl);
        String rowText = page().getOrderListRowText(generatedOrderId);
        Assert.assertFalse(rowText.isBlank(),
                "Generated Order ID " + generatedOrderId + " not found in Image Order List.");
        Assert.assertTrue(rowText.contains(expectedProvider),
                "Order " + generatedOrderId + " row did not contain provider '" + expectedProvider
                        + "'. Row: " + rowText);
    }

    @When("User opens the generated Order Imaging record in Scan Order Details")
    public void user_opens_generated_order_in_details() {
        page().openImagingOrderList(baseUrl);
        page().openOrderDetailsByOrderId(baseUrl, generatedOrderId);
    }

    @Then("Scan Order Details should display the generated Order ID and patient {string}")
    public void scan_order_details_displays_id_and_patient(String patientId) {
        Assert.assertTrue(getApplnUrl().contains("laborderid=" + generatedOrderId),
                "Scan Order Details URL does not match generated Order ID " + generatedOrderId);
        String body = page().getPageBodyText();
        Assert.assertTrue(body.contains(generatedOrderId),
                "Scan Order Details does not display Order ID " + generatedOrderId);
        Assert.assertTrue(body.contains(patientId),
                "Scan Order Details does not match patient " + maskPid(patientId));
    }

    @When("User clicks Close on Scan Order Details")
    public void user_clicks_close_on_scan_order_details() {
        page().clickCloseOnOrderDetails();
    }

    @Then("User should return to Image Order List cleanly")
    public void user_returns_to_image_order_list_cleanly() {
        Assert.assertTrue(getApplnUrl().contains(OrderImagingPage.ORDER_LIST_PATH),
                "Clicking Close on Scan Order Details did not return to Image Order List. URL: " + getApplnUrl());
        Assert.assertTrue(page().getOrderListRowCount() > 0,
                "Image Order List had no visible rows after returning.");
    }

    @When("User opens Image Order List and triggers Skip Approval for the generated order")
    public void user_triggers_skip_approval_for_generated_order() {
        page().openImagingOrderList(baseUrl);
        Assert.assertTrue(page().hasSkipApprovalForOrder(generatedOrderId),
                "Skip Approval control not available for newly created Order ID " + generatedOrderId);
        lastFeedbackMessage = page().clickSkipApprovalForOrder(generatedOrderId);
    }

    @Then("Order Imaging Skip Approval should update approval status or display clear confirmation")
    public void skip_approval_updates_status_or_confirms() {
        page().openImagingOrderList(baseUrl);
        String updatedRow = page().getOrderListRowText(generatedOrderId);
        boolean approved = updatedRow.toLowerCase(Locale.ROOT).contains("approved")
                || !page().hasSkipApprovalForOrder(generatedOrderId);
        boolean hasMsg = !lastFeedbackMessage.isBlank();
        Assert.assertTrue(approved || hasMsg,
                "Skip Approval did not update status or show confirmation for Order ID " + generatedOrderId
                        + ". Row: " + updatedRow);
    }

    @When("User opens Order Imaging entry URL without selecting a patient")
    public void user_opens_order_imaging_without_patient() {
        page().openOrderEntryDirectly(baseUrl, "");
    }

    @When("User attempts to send Order Imaging without patient selection")
    public void user_attempts_send_without_patient() {
        if (page().isOrderEntryPageDisplayed()) {
            page().clickSendOrder();
            lastFeedbackMessage = page().waitForFeedbackMessage();
            generatedOrderId = page().extractOrderId(lastFeedbackMessage);
        } else {
            lastFeedbackMessage = page().getVisibleFeedbackMessages();
            generatedOrderId = "";
        }
    }

    @Then("Order Imaging submission without patient should be blocked and no order ID generated")
    public void submission_without_patient_blocked() {
        Assert.assertTrue(generatedOrderId.isBlank(),
                "Order should NOT be created without a selected patient, got Order ID: " + generatedOrderId);
        boolean redirected = !getApplnUrl().contains(OrderImagingPage.ORDER_ENTRY_PATH);
        boolean blocked = !lastFeedbackMessage.toLowerCase(Locale.ROOT).contains("created successfully");
        Assert.assertTrue(redirected || blocked,
                "Submission without patient was not blocked. Feedback: '" + lastFeedbackMessage + "'");
    }

    @Then("Order Imaging should display required field validation and create no order")
    public void order_imaging_displays_required_validation() {
        Assert.assertTrue(generatedOrderId.isBlank(),
                "Incomplete imaging order should not generate Order ID: " + generatedOrderId);
        String lower = lastFeedbackMessage.toLowerCase(Locale.ROOT);
        Assert.assertTrue(lower.contains("select an imaging center") || lower.contains("required")
                        || lower.contains("diagnosis") || lower.contains("select"),
                "Expected required-field validation message, got: '" + lastFeedbackMessage + "'");
    }

    @When("User clicks Order Imaging Send Order button rapidly {int} times")
    public void user_clicks_send_order_rapidly(int times) {
        page().clickSendOrderRepeatedly(times);
        lastFeedbackMessage = page().waitForFeedbackMessage();
        generatedOrderId = page().extractOrderId(lastFeedbackMessage);
    }

    @Then("Image Order List should contain at most one new order from the repeated submission")
    public void image_order_list_at_most_one_new_order() {
        page().openImagingOrderList(baseUrl);
        int countAfter = page().getOrderListRowCount();
        int delta = countAfter - orderListCountBefore;
        Assert.assertTrue(delta <= 1,
                "DEF-IMG-02: Rapid repeated Send Order clicks created " + delta
                        + " duplicate imaging orders (before=" + orderListCountBefore + ", after=" + countAfter + ").");
    }

    @Given("Unauthorized user attempts to access Order Imaging approval controls")
    public void unauthorized_user_attempts_access_approval_controls() throws InterruptedException {
        baseUrl = resolveBaseUrl();
        browserLaunch();
        maximizeWindow();
        implicitlyWait(ConfigReader.getInt("wait.implicit"));
        imagingPage = new OrderImagingPage(driver);

        // Attempt login with non-staff/patient credentials from config; if rejected or restricted, verify Skip Approval is blocked
        enterApplnUrl(baseUrl + "/login");
        LoginPage loginPage = new LoginPage(driver);
        loginPage.userNameAndPass(ConfigReader.get("patient.username"), ConfigReader.get("patient.password"));
        loginPage.clickBtn();
        try {
            new WebDriverWait(driver, Duration.ofSeconds(6)).until(ExpectedConditions.or(
                    ExpectedConditions.not(ExpectedConditions.urlContains("/login")),
                    ExpectedConditions.visibilityOfElementLocated(
                            By.cssSelector(".ant-message-notice-content, .ant-alert, .ant-notification-notice"))));
        } catch (Exception ignored) {
            // Evaluate resulting URL / access below
        }
        goToUrl(baseUrl + OrderImagingPage.ORDER_LIST_PATH);
        try {
            new WebDriverWait(driver, Duration.ofSeconds(6)).until(ExpectedConditions.or(
                    ExpectedConditions.urlContains("/login"),
                    ExpectedConditions.presenceOfElementLocated(By.cssSelector("main"))));
        } catch (Exception ignored) {
            // Checked below
        }
        boolean redirectedToLogin = getApplnUrl().contains("/login");
        boolean skipVisible = !redirectedToLogin && page().isAnySkipApprovalButtonVisible();
        unauthorizedDenied = redirectedToLogin || !skipVisible;
    }

    @Then("Unauthorized user should be denied Skip Approval access")
    public void unauthorized_user_denied_skip_approval() {
        Assert.assertTrue(unauthorizedDenied,
                "Unauthorized role unexpectedly gained access to Skip Approval on " + getApplnUrl());
    }

    @When("User navigates across Order Imaging panels and scrolls the order form")
    public void user_navigates_across_panels_and_scrolls() {
        page().openIcdModalForSlot(2);
        Assert.assertTrue(page().waitForIcdModalVisible(), "ICD modal did not open during section navigation.");
        page().closeVisibleModal();

        page().openAiRulesCheckAndRead();
        if (page().isAnyModalOpen()) {
            page().closeVisibleModal();
        }

        page().openAttachModal();
        page().closeVisibleModal();

        page().scrollPageDownAndUp();
    }

    @Then("Order Imaging provider {string} diagnoses {string} and {string} and procedure {string} should remain intact")
    public void order_imaging_data_remains_intact(String provider, String diag1, String diag2, String procedureCode) {
        Assert.assertTrue(page().getSelectedProviderText().contains(provider),
                "Provider selection lost after navigating sections.");
        Assert.assertEquals(page().getDiagnosisValue(1), diag1, "Diagnosis 1 lost after navigating sections.");
        Assert.assertEquals(page().getDiagnosisValue(2), diag2, "Diagnosis 2 lost after navigating sections.");
        Assert.assertTrue(page().getSelectedProceduresSectionText().contains(procedureCode),
                "Procedure " + procedureCode + " lost after navigating sections.");
    }

    @Then("Scan Order Details should match submitted patient {string} provider {string} and procedure {string}")
    public void scan_order_details_matches_submitted(String patientId, String provider, String procedureCode) {
        String body = page().getPageBodyText();
        Assert.assertTrue(body.contains(generatedOrderId),
                "Order Details missing Order ID " + generatedOrderId);
        Assert.assertTrue(body.contains(patientId),
                "Order Details missing patient " + maskPid(patientId));
        Assert.assertTrue(body.contains(provider),
                "Order Details missing provider '" + provider + "' for Order ID " + generatedOrderId);
        Assert.assertTrue(body.contains(procedureCode),
                "Order Details missing procedure code '" + procedureCode + "' for Order ID " + generatedOrderId);
    }
}
