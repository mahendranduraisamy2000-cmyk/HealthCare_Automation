package com.egypt.step;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.ElementNotInteractableException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.FluentWait;
import org.testng.Assert;

import com.egypt.page.CreatecasePage;
import com.egypt.page.LoginPage;
import com.egypt.utills.BaseClass;
import com.egypt.utills.ConfigReader;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import net.datafaker.Faker;

/**
 * Step Definitions for TC038_Createcase.feature (@Createcase, CM-001 through CM-046).
 *
 * Engineering & Compliance Standards:
 * - Zero Thread.sleep(): strictly explicit FluentWait / WebDriverWait + ExpectedConditions.
 * - Synthetic non-PII test data via Datafaker (net.datafaker.Faker for Java 17+).
 * - HIPAA Test Hygiene: never hardcode real patient PII; mask patient names in assertion failure messages.
 * - Headless-safe viewport sizing (1920x1080) and JS fallback click on login submit button.
 */
public class TC038_Createcase_StepDefination extends BaseClass {

    private static final Faker FAKER = new Faker(Locale.ENGLISH);
    private static final String DEFAULT_BASE_URL = "http://140.245.197.45:8080/ehb-QA";
    private static final DateTimeFormatter UI_DATE_FMT = DateTimeFormatter.ofPattern("MM/dd/yyyy");

    private CreatecasePage cpPage;
    private String baseUrl = DEFAULT_BASE_URL;

    // Shared scenario state
    private boolean menuOpened = false;
    private List<String> observedOptions;
    private String selectedLocation = "";
    private String selectedPatientPid = "";
    private String selectedPatientName = "";
    private String capturedPracticeName = "";
    private String syntheticFileRef = "";
    private String syntheticQuery = "";
    private String expectedDos = "";
    private String lastToast = "";
    private String generatedPendingId = "";
    private String attachedFileName = "";
    private String modifyPageText = "";
    private List<String> modifyPageFieldValues;
    private List<String> selectedUsers;
    private boolean futureDateDisabled = false;
    private int rapidPostCount = 0;
    private int postCountAfterCancelOrBack = 0;
    private Path tempFileToCleanup;

    private CreatecasePage page() {
        if (cpPage == null) {
            cpPage = new CreatecasePage(driver);
        }
        return cpPage;
    }

    private FluentWait<WebDriver> createFluentWait(int timeoutSec) {
        return new FluentWait<>(driver)
                .withTimeout(Duration.ofSeconds(timeoutSec))
                .pollingEvery(Duration.ofMillis(250))
                .ignoring(NoSuchElementException.class)
                .ignoring(StaleElementReferenceException.class)
                .ignoring(ElementNotInteractableException.class)
                .ignoring(ElementClickInterceptedException.class);
    }

    private String resolveBaseUrl() {
        String raw = System.getProperty("base.url");
        if (raw == null || raw.isBlank()) {
            raw = ConfigReader.get("app.url");
        }
        if (raw == null || raw.isBlank()) {
            return DEFAULT_BASE_URL;
        }
        int idx = raw.indexOf("/login");
        String cleaned = idx > 0 ? raw.substring(0, idx) : raw;
        return cleaned.endsWith("/") ? cleaned.substring(0, cleaned.length() - 1) : cleaned;
    }

    private void ensureHeadlessViewport() {
        if ("true".equalsIgnoreCase(System.getProperty("headless"))) {
            try {
                driver.manage().window().setSize(new Dimension(1920, 1080));
            } catch (Exception ignored) {
            }
        }
    }

    private void cleanupTempFile() {
        if (tempFileToCleanup != null) {
            try {
                Files.deleteIfExists(tempFileToCleanup);
            } catch (IOException ignored) {
            }
            tempFileToCleanup = null;
        }
    }

    // ==================== Given Steps ====================

    @Given("Staff user logs into Case Management module with configured credentials")
    public void staff_user_logs_into_case_management() throws InterruptedException {
        baseUrl = resolveBaseUrl();
        browserLaunch();
        maximizeWindow();
        ensureHeadlessViewport();
        implicitlyWait(ConfigReader.getInt("wait.implicit"));
        enterApplnUrl(baseUrl + "/login");

        LoginPage loginPage = new LoginPage(driver);
        String username = ConfigReader.get("staff.username");
        String password = ConfigReader.get("staff.password");

        try {
            createFluentWait(12).until(ExpectedConditions.visibilityOfElementLocated(By.id("loginNm")));
        } catch (TimeoutException e) {
            enterApplnUrl(baseUrl + "/login");
            createFluentWait(25).until(ExpectedConditions.visibilityOfElementLocated(By.id("loginNm")));
        }
        loginPage.userNameAndPass(username, password);
        try {
            loginPage.clickBtn();
        } catch (Exception e) {
            WebElement btn = createFluentWait(15)
                    .until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("button[type='submit']")));
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", btn);
        }

        createFluentWait(25).until(d -> !d.getCurrentUrl().contains("/login"));
        cpPage = new CreatecasePage(driver);
    }

    @Given("Unauthenticated user opens Case Management browser session")
    public void unauthenticated_user_opens_session() {
        baseUrl = resolveBaseUrl();
        browserLaunch();
        maximizeWindow();
        ensureHeadlessViewport();
        implicitlyWait(ConfigReader.getInt("wait.implicit"));
        cpPage = new CreatecasePage(driver);
    }

    // ==================== Navigation & Practice/Location (CM-001 to CM-006) ====================

    @When("User opens the Case Management menu")
    public void user_opens_case_management_menu() {
        menuOpened = page().openCaseManagementMenu();
    }

    @Then("Case Management menu and its available options should be displayed")
    public void verify_case_management_menu_options() {
        Assert.assertTrue(menuOpened, "Case Management menu failed to open.");
        List<String> links = page().getCaseManagementMenuLinks();
        Assert.assertFalse(links.isEmpty(), "Expected Case Management submenu options (Create Case / Case), found none.");
    }

    @When("User navigates to Create Pending page from Case Management menu")
    public void navigate_to_create_pending() {
        page().navigateToCreatePendingViaMenu();
        capturedPracticeName = page().getPracticeName();
    }

    @Then("Create Pending page should open and display all expected form sections")
    public void verify_create_pending_sections() {
        Assert.assertTrue(page().isOnCreatePendingPage(),
                "Create Pending page did not open. Current URL: " + getApplnUrl());
        Assert.assertTrue(page().areAllSectionsVisible(),
                "Expected sections (Practice & Patient Information, Pending Details, Assignment & Query) were not all visible.");
    }

    @Then("Practice Name field should be populated with the user mapped practice")
    public void verify_default_practice_name() {
        String practice = page().getPracticeName();
        Assert.assertFalse(practice.isBlank(), "Practice Name field was blank.");
        Assert.assertNotEquals(practice.toLowerCase(Locale.ROOT), "loading...",
                "Practice Name remained stuck on 'Loading...'.");
    }

    @When("User reviews available Location options on Create Pending")
    public void review_location_options() {
        observedOptions = page().getLocationOptions();
    }

    @Then("Available locations for the practice should be displayed")
    public void verify_location_options_displayed() {
        Assert.assertNotNull(observedOptions, "Location dropdown options were null.");
        Assert.assertFalse(observedOptions.isEmpty(), "Location dropdown contained no options.");
    }

    @When("User selects a valid Location on Create Pending")
    public void select_valid_location() {
        selectedLocation = page().selectFirstAvailableLocation();
    }

    @Then("Selected Location should be displayed and retained in the form")
    public void verify_selected_location_retained() {
        Assert.assertEquals(page().getSelectedLocation(), selectedLocation,
                "Selected Location was not retained in the form.");
    }

    @When("User leaves Location at default unselected and attempts to submit with other mandatory fields completed")
    public void attempt_submit_without_location() {
        page().selectUsersByCount(1);
        syntheticQuery = "AutoQA-CM006-" + FAKER.number().digits(6) + " Verify default location handling.";
        page().enterClarificationQuery(syntheticQuery);
        page().clickPrimarySubmit();
        lastToast = page().getVisibleFeedbackMessages();
    }

    @Then("Location handling should match configured mandatory or default-All rule without crashing")
    public void verify_location_handling() {
        Assert.assertTrue(page().isOnCreatePendingPage(), "Page crashed when submitting with default Location.");
        boolean confirmOpened = page().isConfirmModalVisible();
        boolean blockedWithValidation = lastToast != null && !lastToast.isBlank();
        if (confirmOpened) {
            page().closeConfirmModal();
        }
        Assert.assertTrue(confirmOpened || blockedWithValidation,
                "Neither confirmation modal (Location optional/All) nor validation message appeared.");
    }

    // ==================== Patient Search (CM-007 to CM-011) ====================

    @When("User clicks Patient Search and searches with valid patient name {string}")
    public void search_patient_valid_name(String name) {
        page().clickSearchPatient();
        page().searchPatientOnSearchPage(name);
    }

    @Then("Matching patients should be returned and selectable")
    public void verify_matching_patients_returned() {
        Assert.assertTrue(page().getPatientSearchRowCount() > 0,
                "Expected matching patients in Patient Search, found 0.");
    }

    @When("User clicks Patient Search and searches with a synthetic non-existing patient name")
    public void search_patient_nonexisting() {
        page().clickSearchPatient();
        page().searchPatientOnSearchPage("ZZZ_NoPatient_" + FAKER.number().digits(6));
    }

    @Then("No unrelated patient should be returned or selected")
    public void verify_no_unrelated_patient() {
        Assert.assertEquals(page().getPatientSearchRowCount(), 0,
                "Non-existing patient search unexpectedly returned " + page().getPatientSearchRowCount() + " row(s).");
        Assert.assertTrue(getApplnUrl().contains(CreatecasePage.PATIENT_SEARCH_PATH),
                "Unintended navigation occurred after empty patient search.");
    }

    @When("User clicks Patient Search and searches with blank criteria")
    public void search_patient_blank() {
        page().clickSearchPatient();
        page().searchPatientOnSearchPage("");
    }

    @Then("System should handle blank patient search safely without selecting an unintended patient")
    public void verify_blank_patient_search_safe() {
        Assert.assertTrue(getApplnUrl().contains(CreatecasePage.PATIENT_SEARCH_PATH),
                "Blank patient search auto-selected or exited Patient Search unexpectedly. URL: " + getApplnUrl());
    }

    @When("User selects a patient from Patient Search for Create Pending")
    public void select_patient_for_create_pending() {
        page().clickSearchPatient();
        page().searchPatientOnSearchPage("a");
        Assert.assertTrue(page().getPatientSearchRowCount() > 0, "No patient rows available to select.");
        String[] pair = page().selectFirstPatientAndReturn();
        selectedPatientPid = pair[0];
        selectedPatientName = pair[1];
    }

    @When("User clicks the clear icon in Patient Name on Create Pending")
    public void clear_selected_patient() {
        page().clearSelectedPatient();
    }

    @Then("Patient selection should be cleared from the Create Pending form")
    public void verify_patient_cleared() {
        Assert.assertTrue(page().getSelectedPatientName().isBlank(),
                "Patient Name was not cleared after clicking clear (X) icon.");
    }

    @Then("Selected Patient Name and URL PID should match the patient chosen by the user")
    public void verify_selected_patient_identity() {
        // HIPAA Test Hygiene: use assertTrue with masked message (log only PID, never raw patient name)
        Assert.assertTrue(getApplnUrl().contains("pid=" + selectedPatientPid),
                "Create Pending URL did not preserve chosen PID=" + selectedPatientPid + ".");
        String displayed = page().getSelectedPatientName();
        String[] parts = selectedPatientName.trim().split("\\s+");
        String firstToken = parts.length > 0 ? parts[0].toLowerCase(Locale.ROOT) : "";
        String lastToken = parts.length > 1 ? parts[parts.length - 1].toLowerCase(Locale.ROOT) : firstToken;
        String dispLower = displayed.toLowerCase(Locale.ROOT);
        Assert.assertTrue(!displayed.isBlank() && dispLower.contains(firstToken) && dispLower.contains(lastToken),
                "Displayed patient value did not match chosen patient identity for PID=" + selectedPatientPid + ".");
    }

    // ==================== Pending Details (CM-012 to CM-021) ====================

    @When("User opens Pending Status dropdown on Create Pending")
    public void open_pending_status() {
        observedOptions = page().getPendingStatusOptions();
    }

    @Then("Pending Status options should include Both, Internal, and Client")
    public void verify_pending_status_options() {
        Assert.assertTrue(observedOptions.containsAll(Arrays.asList("Both", "Internal", "Client")),
                "Expected Pending Status options [Both, Internal, Client], got: " + observedOptions);
    }

    @When("User selects Pending Status {string} on Create Pending")
    public void select_pending_status(String status) {
        page().selectPendingStatus(status);
    }

    @Then("Pending Status {string} should be displayed and retained")
    public void verify_pending_status_retained(String expected) {
        Assert.assertEquals(page().getSelectedPendingStatus(), expected,
                "Pending Status did not retain selected value.");
    }

    @When("User verifies Pending Status default selection and attempts submit without clearing it")
    public void verify_pending_status_default() {
        Assert.assertEquals(page().getSelectedPendingStatus(), "Both",
                "Expected Pending Status to default to 'Both'.");
        page().selectUsersByCount(1);
        page().enterClarificationQuery("AutoQA-CM014-" + FAKER.number().digits(5) + " status check");
        page().clickPrimarySubmit();
    }

    @Then("Pending Status should enforce a valid default or block empty submission cleanly")
    public void verify_pending_status_enforced() {
        Assert.assertFalse(page().getSelectedPendingStatus().isBlank(),
                "Pending Status became blank unexpectedly.");
        if (page().isConfirmModalVisible()) {
            page().closeConfirmModal();
        }
    }

    @When("User opens Pending Type dropdown on Create Pending")
    public void open_pending_type() {
        observedOptions = page().getPendingTypeOptions();
    }

    @Then("Pending Type dropdown should display Demographics, Superbill, Claim, Payment, Verification, and Statement")
    public void verify_pending_type_options() {
        List<String> expected = Arrays.asList("Demographics", "Superbill", "Claim", "Payment", "Verification", "Statement");
        Assert.assertTrue(observedOptions.containsAll(expected),
                "Missing expected Pending Type options. Expected " + expected + " but got: " + observedOptions);
    }

    @Then("Each available Pending Type should be individually selectable and displayed accurately")
    public void verify_each_pending_type_selectable() {
        List<String> types = Arrays.asList("Demographics", "Superbill", "Claim", "Payment", "Verification", "Statement");
        for (String t : types) {
            page().selectPendingType(t);
            Assert.assertEquals(page().getSelectedPendingType(), t,
                    "Pending Type '" + t + "' was not retained after selection.");
        }
    }

    @When("User leaves Pending Type at default Select and attempts to submit with mandatory fields completed")
    public void attempt_submit_without_pending_type() {
        Assert.assertEquals(page().getSelectedPendingType(), "Select", "Pending Type default was not 'Select'.");
        page().selectUsersByCount(1);
        page().enterClarificationQuery("AutoQA-CM017-" + FAKER.number().digits(5) + " default pending type check");
        page().clickPrimarySubmit();
        lastToast = page().getVisibleFeedbackMessages();
    }

    @Then("Pending Type handling should match configured optional or mandatory rule cleanly")
    public void verify_pending_type_handling() {
        boolean confirmOpened = page().waitForConfirmModal(5);
        boolean hasValidation = (lastToast != null && !lastToast.isBlank())
                || !page().getVisibleFeedbackMessages().isBlank();
        if (confirmOpened) {
            page().closeConfirmModal();
        }
        Assert.assertTrue(confirmOpened || hasValidation,
                "Neither confirmation modal (optional Pending Type) nor validation appeared.");
    }

    @When("User enters a valid synthetic File Reference Number")
    public void enter_valid_file_ref() {
        syntheticFileRef = "REF-" + FAKER.number().digits(8);
        page().enterFileRefNo(syntheticFileRef);
    }

    @Then("Entered File Reference Number should be accepted and retained in the form")
    public void verify_file_ref_retained() {
        Assert.assertEquals(page().getFileRefNo(), syntheticFileRef,
                "File Ref No was not retained accurately.");
    }

    @When("User enters unsupported special characters {string} in File Reference Number with valid mandatory details")
    public void enter_invalid_file_ref(String invalidRef) {
        page().enterFileRefNo(invalidRef);
        page().selectUsersByCount(1);
        page().enterClarificationQuery("AutoQA-CM019-" + FAKER.number().digits(5) + " invalid file ref check");
        page().clickPrimarySubmit();
        lastToast = page().getVisibleFeedbackMessages();
    }

    @Then("Invalid File Reference Number characters should be rejected or validated before saving")
    public void verify_invalid_file_ref_rejected() {
        String actual = page().getFileRefNo();
        boolean confirmOpened = page().isConfirmModalVisible();
        if (confirmOpened) {
            page().closeConfirmModal();
        }
        boolean hasUnsupportedChars = actual.matches(".*[!@#$%^&*()<>].*");
        boolean rejected = !hasUnsupportedChars || (lastToast != null && !lastToast.isBlank() && !confirmOpened);
        Assert.assertTrue(rejected,
                "DEF-CM-01: File Ref No accepted unsupported special/script characters ('" + actual
                        + "') and allowed proceeding to confirmation without any input validation.");
    }

    @When("User checks Need to verify by TL checkbox")
    public void check_tl_checkbox() {
        page().setTlVerifyChecked(true);
    }

    @Then("Need to verify by TL checkbox should show selected state")
    public void verify_tl_checkbox_selected() {
        Assert.assertTrue(page().isTlVerifyChecked(), "Need to verify by TL checkbox did not show selected state.");
    }

    @When("User submits a valid pending request with TL verification unchecked")
    public void submit_valid_pending_tl_unchecked() {
        page().setTlVerifyChecked(false);
        page().selectPendingStatus("Internal");
        page().selectPendingType("Claim");
        syntheticFileRef = "REF-" + FAKER.number().digits(6);
        page().enterFileRefNo(syntheticFileRef);
        page().selectUsersByCount(1);
        syntheticQuery = "AutoQA-CM-" + FAKER.number().digits(6) + " Verify pending creation with TL unchecked.";
        page().enterClarificationQuery(syntheticQuery);
        generatedPendingId = page().submitAndConfirmPending();
    }

    @Then("Pending request should be created successfully with a unique Pending ID")
    public void verify_pending_created_with_id() {
        Assert.assertFalse(generatedPendingId.isBlank(),
                "Expected unique Pending ID after submission, but none was captured. Alert='"
                        + page().getSavedAlertText() + "', Feedback='" + page().getVisibleFeedbackMessages() + "'");
        Assert.assertTrue(generatedPendingId.matches("\\d+"),
                "Generated Pending ID was not numeric: " + generatedPendingId);
    }

    // ==================== Assignment (CM-022 to CM-025) ====================

    @When("User opens Users dropdown on Create Pending")
    public void open_users_dropdown() {
        observedOptions = page().getAvailableUsers();
    }

    @Then("Available assignable users should be displayed")
    public void verify_assignable_users_displayed() {
        Assert.assertNotNull(observedOptions, "Users list was null.");
        Assert.assertFalse(observedOptions.isEmpty(), "Expected assignable users in Users dropdown, found 0.");
    }

    @When("User assigns {int} valid user(s) from Users dropdown")
    public void assign_users(int count) {
        selectedUsers = page().selectUsersByCount(count);
    }

    @Then("Assigned {int} user(s) should be displayed and retained in Users field")
    public void verify_assigned_users(int count) {
        List<String> displayed = page().getSelectedUsers();
        Assert.assertEquals(displayed.size(), count,
                "Expected " + count + " selected user(s) in Users field, found: " + displayed.size());
    }

    @When("User leaves Users blank fills valid DOS and Clarification Query and clicks Submit")
    public void submit_without_users() {
        syntheticQuery = "AutoQA-CM025-" + FAKER.number().digits(5) + " missing users check";
        page().enterClarificationQuery(syntheticQuery);
        lastToast = page().clickPrimarySubmitExpectingValidationToast();
    }

    @Then("Submission should be blocked with validation message {string}")
    public void verify_blocked_with_exact_toast(String expectedMsg) {
        Assert.assertFalse(page().isConfirmModalVisible(),
                "Confirm modal opened despite missing mandatory field! Expected block: " + expectedMsg);
        Assert.assertTrue(lastToast.toLowerCase(Locale.ROOT).contains(expectedMsg.toLowerCase(Locale.ROOT)),
                "Expected validation toast containing '" + expectedMsg + "', but got: '" + lastToast + "'");
    }

    // ==================== Date of Service (CM-026 to CM-028) ====================

    @When("User selects a valid past Date of Service from calendar picker")
    public void select_valid_past_dos() {
        LocalDate target = LocalDate.now().minusDays(2);
        expectedDos = target.format(UI_DATE_FMT);
        page().selectValidPastDateOfService(target);
    }

    @Then("Selected Date of Service should be displayed in MM\\/DD\\/YYYY format and retained")
    public void verify_dos_retained() {
        String actual = page().getDateOfServiceValue();
        Assert.assertEquals(actual, expectedDos, "Date of Service mismatch.");
        Assert.assertTrue(actual.matches("\\d{2}/\\d{2}/\\d{4}"),
                "Date of Service not in MM/DD/YYYY format: " + actual);
    }

    @When("User clears Date of Service fills valid Users and Clarification Query and clicks Submit")
    public void submit_without_dos() {
        page().selectUsersByCount(1);
        page().clearDateOfService();
        page().enterClarificationQuery("AutoQA-CM027-" + FAKER.number().digits(5) + " missing DOS check");
        lastToast = page().clickPrimarySubmitExpectingValidationToast();
    }

    @When("User checks future Date of Service enforcement on Create Pending")
    public void check_future_dos() {
        futureDateDisabled = page().isTomorrowDisabledInDosPicker();
        page().selectUsersByCount(1);
        page().enterClarificationQuery("AutoQA-CM028-" + FAKER.number().digits(5) + " future DOS check");
        String futureDate = LocalDate.now().plusDays(10).format(UI_DATE_FMT);
        page().typeDateOfServiceRaw(futureDate);
        lastToast = page().clickPrimarySubmitExpectingValidationToast();
    }

    @Then("Future Date of Service should be disabled in calendar or rejected with clear validation")
    public void verify_future_dos_enforced() {
        boolean rejected = futureDateDisabled
                || lastToast.toLowerCase(Locale.ROOT).contains("less than or equal")
                || lastToast.toLowerCase(Locale.ROOT).contains("valid date");
        Assert.assertTrue(rejected,
                "Future Date of Service was neither disabled in calendar nor rejected by validation. Toast: " + lastToast);
    }

    // ==================== Clarification Query (CM-029 to CM-032) ====================

    @When("User enters a valid synthetic Clarification Query")
    public void enter_valid_query() {
        syntheticQuery = "AutoQA-CM029-" + FAKER.number().digits(6) + " Requesting CPT and diagnosis clarification.";
        page().enterClarificationQuery(syntheticQuery);
    }

    @Then("Entered Clarification Query should be accepted and remain visible")
    public void verify_query_retained() {
        Assert.assertEquals(page().getClarificationQuery(), syntheticQuery,
                "Clarification Query was not retained.");
    }

    @When("User selects valid Users keeps DOS leaves Clarification Query blank and clicks Submit")
    public void submit_blank_query() {
        page().selectUsersByCount(1);
        page().enterClarificationQuery("");
        lastToast = page().clickPrimarySubmitExpectingValidationToast();
    }

    @When("User enters Clarification Query with permitted punctuation {string}")
    public void enter_punctuation_query(String text) {
        syntheticQuery = text;
        page().enterClarificationQuery(text);
    }

    @Then("Permitted punctuation in Clarification Query should be accepted and retained safely")
    public void verify_punctuation_query_retained() {
        Assert.assertEquals(page().getClarificationQuery(), syntheticQuery,
                "Clarification Query with punctuation was altered or dropped.");
    }

    @When("User enters an excessively long 5500-character Clarification Query with valid Users and attempts Submit")
    public void enter_excessively_long_query() {
        page().selectUsersByCount(1);
        StringBuilder sb = new StringBuilder();
        while (sb.length() < 5500) {
            sb.append("AutoQA-LongQuery-Clarification-Boundary-Test-");
        }
        syntheticQuery = sb.substring(0, 5500);
        page().enterClarificationQuery(syntheticQuery);
        page().clickPrimarySubmit();
        lastToast = page().getVisibleFeedbackMessages();
    }

    @Then("Clarification Query should enforce a maximum character length or show clear validation feedback")
    public void verify_query_max_length_enforced() {
        int maxAttr = page().getClarificationQueryMaxLength();
        int actualLen = page().getClarificationQuery().length();
        boolean confirmOpened = page().isConfirmModalVisible();
        if (confirmOpened) {
            page().closeConfirmModal();
        }
        boolean enforced = (maxAttr > 0 && actualLen <= maxAttr)
                || actualLen < 5500
                || (!confirmOpened && lastToast != null && !lastToast.isBlank());
        Assert.assertTrue(enforced,
                "DEF-CM-02: Clarification Query textarea has no maxlength restriction (maxlength=" + maxAttr
                        + ") and accepted all " + actualLen + " characters into confirmation without validation feedback.");
    }

    // ==================== Attachments (CM-033 to CM-035) ====================

    @When("User attaches a supported synthetic TXT file within size limit")
    public void attach_supported_txt_file() throws IOException {
        tempFileToCleanup = Files.createTempFile("autoqa_pending_doc_", ".txt");
        Files.writeString(tempFileToCleanup, "Synthetic non-PII supporting document for Case Management QA.", StandardCharsets.UTF_8);
        attachedFileName = tempFileToCleanup.getFileName().toString();
        lastToast = page().uploadFileInAttachModalAndTryAdd(tempFileToCleanup);
    }

    @Then("Uploaded file name should be visible in Attached Files summary")
    public void verify_supported_file_attached() {
        try {
            List<String> files = page().getAttachedFileNames();
            Assert.assertTrue(files.contains(attachedFileName),
                    "Expected attached file '" + attachedFileName + "' in summary, found: " + files);
        } finally {
            cleanupTempFile();
        }
    }

    @When("User attempts to attach an unsupported EXE file")
    public void attach_unsupported_exe_file() throws IOException {
        tempFileToCleanup = Files.createTempFile("autoqa_unsupported_", ".exe");
        Files.writeString(tempFileToCleanup, "MZ-SYNTHETIC-TEST-NOT-EXECUTABLE", StandardCharsets.UTF_8);
        attachedFileName = tempFileToCleanup.getFileName().toString();
        lastToast = page().uploadFileInAttachModalAndTryAdd(tempFileToCleanup);
    }

    @Then("Unsupported file type should be rejected with a clear message and not attached")
    public void verify_unsupported_file_rejected() {
        try {
            List<String> files = page().getAttachedFileNames();
            boolean attached = files.contains(attachedFileName);
            Assert.assertFalse(attached,
                    "DEF-CM-03: Create Pending Attach modal accepted unsupported .exe file ('" + attachedFileName
                            + "') without file-type validation or accept filter!");
            Assert.assertFalse(lastToast.isBlank(),
                    "Expected clear rejection message for unsupported .exe file, got none.");
        } finally {
            cleanupTempFile();
        }
    }

    @When("User attempts to attach a file exceeding the 4 MB size limit")
    public void attach_oversized_file() throws IOException {
        tempFileToCleanup = Files.createTempFile("autoqa_oversized_", ".txt");
        byte[] data = new byte[4_250_000];
        Arrays.fill(data, (byte) 'A');
        Files.write(tempFileToCleanup, data);
        attachedFileName = tempFileToCleanup.getFileName().toString();
        lastToast = page().uploadFileInAttachModalAndTryAdd(tempFileToCleanup);
    }

    @Then("Oversized file upload should be blocked with a clear 4 MB size validation message")
    public void verify_oversized_file_blocked() {
        try {
            Assert.assertFalse(page().getAttachedFileNames().contains(attachedFileName),
                    "Oversized (>4 MB) file was unexpectedly attached!");
            Assert.assertTrue(lastToast.toLowerCase(Locale.ROOT).contains("4 mb")
                            || lastToast.toLowerCase(Locale.ROOT).contains("exceeds"),
                    "Expected 4 MB limit error toast, but got: '" + lastToast + "'");
        } finally {
            cleanupTempFile();
        }
    }

    // ==================== Submission, Recovery, Navigation, Integrity & Security (CM-036 to CM-046) ====================

    @When("User completes all valid mandatory details with attachment and submits")
    public void submit_complete_valid_with_attachment() throws IOException {
        select_patient_for_create_pending();
        selectedLocation = page().selectFirstAvailableLocation();
        page().selectPendingStatus("Both");
        page().selectPendingType("Claim");
        syntheticFileRef = "REF-" + FAKER.number().digits(7);
        page().enterFileRefNo(syntheticFileRef);
        page().setTlVerifyChecked(true);
        page().selectUsersByCount(1);
        syntheticQuery = "AutoQA-CM036-" + FAKER.number().digits(6) + " Complete end-to-end submission with attachment.";
        page().enterClarificationQuery(syntheticQuery);
        attach_supported_txt_file();
        try {
            generatedPendingId = page().submitAndConfirmPending();
        } finally {
            cleanupTempFile();
        }
    }

    @When("User creates a valid pending request and opens the saved record by Pending ID")
    public void create_and_verify_saved_record() {
        page().selectPendingStatus("Internal");
        page().selectPendingType("Superbill");
        syntheticFileRef = "REF-" + FAKER.number().digits(7);
        page().enterFileRefNo(syntheticFileRef);
        page().selectUsersByCount(1);
        syntheticQuery = "AutoQA-CM037-" + FAKER.number().digits(6) + " Verify saved pending persistence.";
        page().enterClarificationQuery(syntheticQuery);
        generatedPendingId = page().submitAndConfirmPending();
        Assert.assertFalse(generatedPendingId.isBlank(), "Failed to capture generated Pending ID in CM-037.");
        modifyPageText = page().openModifyPendingByIdAndReadBody(baseUrl, generatedPendingId);
        modifyPageFieldValues = page().getModifyPendingAllFieldValues();
    }

    @Then("Saved pending record should be retrievable and match the submitted values")
    public void verify_saved_record_matches() {
        boolean queryFound = modifyPageText.contains(syntheticQuery)
                || modifyPageFieldValues.stream().anyMatch(v -> v.contains(syntheticQuery));
        boolean refFound = modifyPageText.contains(syntheticFileRef)
                || modifyPageFieldValues.stream().anyMatch(v -> v.contains(syntheticFileRef));
        Assert.assertTrue(queryFound || refFound,
                "Saved Pending ID=" + generatedPendingId
                        + " did not display matching submitted Query or File Ref on Modify Pending page.");
    }

    @When("User completes valid mandatory details and rapidly double-clicks Submit on confirmation modal")
    public void rapid_double_click_submit_confirm() {
        page().selectUsersByCount(1);
        syntheticQuery = "AutoQA-CM038-" + FAKER.number().digits(6) + " Double-click deduplication check.";
        page().enterClarificationQuery(syntheticQuery);
        rapidPostCount = page().rapidDoubleSubmitOnConfirmAndCountPosts();
    }

    @Then("Only a single pending creation request should be submitted")
    public void verify_single_pending_post() {
        Assert.assertTrue(rapidPostCount <= 1,
                "DEF-CM-04: Rapid double-click on Confirm Submit fired " + rapidPostCount
                        + " concurrent POST /pending requests instead of preventing duplicates.");
    }

    @When("User fills form values leaves Users blank and clicks Submit")
    public void fill_values_without_users_and_submit() {
        page().selectPendingStatus("Client");
        page().selectPendingType("Payment");
        syntheticFileRef = "REF-" + FAKER.number().digits(6);
        page().enterFileRefNo(syntheticFileRef);
        syntheticQuery = "AutoQA-CM039-" + FAKER.number().digits(6) + " Retain values after validation failure.";
        page().enterClarificationQuery(syntheticQuery);
        lastToast = page().clickPrimarySubmitExpectingValidationToast();
    }

    @Then("Validation failure should occur while retaining all previously entered valid field values")
    public void verify_values_retained_after_validation() {
        Assert.assertTrue(lastToast.toLowerCase(Locale.ROOT).contains("select user"),
                "Expected 'Select user to address' validation toast, got: " + lastToast);
        Assert.assertEquals(page().getSelectedPendingStatus(), "Client", "Pending Status lost after validation failure.");
        Assert.assertEquals(page().getSelectedPendingType(), "Payment", "Pending Type lost after validation failure.");
        Assert.assertEquals(page().getFileRefNo(), syntheticFileRef, "File Ref No lost after validation failure.");
        Assert.assertEquals(page().getClarificationQuery(), syntheticQuery, "Clarification Query lost after validation failure.");
    }

    @When("User enters unsaved data and clicks Cancel on Create Pending")
    public void enter_unsaved_data_and_cancel() {
        page().instrumentPendingPostCounter();
        page().enterFileRefNo("UNSAVED-" + FAKER.number().digits(4));
        page().enterClarificationQuery("Unsaved query cancelled by user.");
        page().clickCancel();
        postCountAfterCancelOrBack = page().getPendingPostCount();
    }

    @When("User clicks Back without submitting on Create Pending")
    public void click_back_without_submitting() {
        page().instrumentPendingPostCounter();
        page().enterClarificationQuery("Unsaved query abandoned via Back.");
        page().clickBack();
        postCountAfterCancelOrBack = page().getPendingPostCount();
    }

    @Then("User should leave Create Pending workflow without creating a pending record")
    public void verify_left_without_creating() {
        Assert.assertFalse(getApplnUrl().contains(CreatecasePage.CREATE_PATH),
                "Did not leave Create Pending page. URL: " + getApplnUrl());
        Assert.assertEquals(postCountAfterCancelOrBack, 0,
                "Unexpected POST /pending request was fired despite clicking Cancel/Back!");
    }

    @When("User triggers missing Users validation then selects a valid User and clicks Submit")
    public void trigger_validation_then_correct() {
        page().enterClarificationQuery("AutoQA-CM042-" + FAKER.number().digits(5) + " Validation recovery check.");
        lastToast = page().clickPrimarySubmitExpectingValidationToast();
        Assert.assertTrue(lastToast.toLowerCase(Locale.ROOT).contains("select user"),
                "Precondition failed: missing Users did not trigger expected validation toast.");
        page().selectUsersByCount(1);
        page().clickPrimarySubmit();
    }

    @Then("Validation should clear and Confirm Pending Creation modal should open")
    public void verify_validation_cleared_confirm_opened() {
        Assert.assertTrue(page().waitForConfirmModal(8),
                "Confirm Pending Creation modal did not open after correcting missing Users field.");
        page().closeConfirmModal();
    }

    @When("User selects a patient and location creates a pending request and inspects the saved record")
    public void create_with_patient_and_location_and_inspect() {
        capturedPracticeName = page().getPracticeName();
        select_patient_for_create_pending();
        selectedLocation = page().selectFirstAvailableLocation();
        page().selectPendingType("Verification");
        page().selectUsersByCount(1);
        syntheticQuery = "AutoQA-CM043-" + FAKER.number().digits(6) + " Patient/practice/location association.";
        page().enterClarificationQuery(syntheticQuery);
        generatedPendingId = page().submitAndConfirmPending();
        Assert.assertFalse(generatedPendingId.isBlank(), "Failed to capture Pending ID in CM-043.");
        modifyPageText = page().openModifyPendingByIdAndReadBody(baseUrl, generatedPendingId);
        modifyPageFieldValues = page().getModifyPendingAllFieldValues();
    }

    @Then("Saved pending record should match the selected patient, practice, and location")
    public void verify_patient_practice_location_association() {
        // HIPAA Test Hygiene: never print raw patient name in assertion failure messages
        boolean practiceMatch = modifyPageText.contains(capturedPracticeName)
                || modifyPageFieldValues.stream().anyMatch(v -> v.contains(capturedPracticeName));
        String[] parts = selectedPatientName.trim().split("\\s+");
        String firstToken = parts.length > 0 ? parts[0].toLowerCase(Locale.ROOT) : "";
        String lastToken = parts.length > 1 ? parts[parts.length - 1].toLowerCase(Locale.ROOT) : firstToken;
        String allSavedLower = (modifyPageText + " " + String.join(" ", modifyPageFieldValues)).toLowerCase(Locale.ROOT);
        boolean patientMatch = allSavedLower.contains(selectedPatientPid.toLowerCase(Locale.ROOT))
                || (allSavedLower.contains(firstToken) && allSavedLower.contains(lastToken));
        boolean locationMatch = modifyPageText.contains(selectedLocation)
                || modifyPageFieldValues.stream().anyMatch(v -> v.contains(selectedLocation));
        Assert.assertTrue(practiceMatch,
                "Saved Pending ID=" + generatedPendingId + " did not match Practice=" + capturedPracticeName);
        Assert.assertTrue(patientMatch,
                "Saved Pending ID=" + generatedPendingId + " did not match chosen patient PID=" + selectedPatientPid);
        Assert.assertTrue(locationMatch,
                "Saved Pending ID=" + generatedPendingId + " did not match Location=" + selectedLocation);
    }

    @When("Unauthenticated user navigates directly to Create Pending URL")
    public void unauthenticated_navigate_create_pending() {
        enterApplnUrl(baseUrl + CreatecasePage.CREATE_PATH);
        try {
            createFluentWait(8).until(ExpectedConditions.urlContains("/login"));
        } catch (TimeoutException ignored) {
        }
    }

    @Then("Unauthorized access to Create Pending should be denied and redirected to login")
    public void verify_unauthorized_denied() {
        boolean onLogin = getApplnUrl().contains("/login") || !driver.findElements(By.id("loginNm")).isEmpty();
        Assert.assertTrue(onLogin,
                "DEF-CM-05: Unauthenticated direct access to /pending/create was NOT redirected to /login! URL: "
                        + getApplnUrl());
    }

    @When("User fills valid mandatory fields expires session storage and cookies and submits")
    public void expire_session_and_submit() {
        page().selectUsersByCount(1);
        syntheticQuery = "AutoQA-CM045-" + FAKER.number().digits(6) + " Expired session submit check.";
        page().enterClarificationQuery(syntheticQuery);
        page().expireSessionStorageAndCookies();
        generatedPendingId = page().submitAndConfirmPending();
        lastToast = page().getVisibleFeedbackMessages();
    }

    @Then("Expired session submission should be blocked or redirected to login without creating a pending record")
    public void verify_expired_session_blocked() {
        boolean redirected = getApplnUrl().contains("/login");
        boolean created = generatedPendingId != null && !generatedPendingId.isBlank();
        Assert.assertFalse(created,
                "DEF-CM-06: Expired session still created Pending ID=" + generatedPendingId
                        + " instead of redirecting to login or returning 401!");
        boolean blocked = redirected || (lastToast != null && !lastToast.isBlank());
        Assert.assertTrue(blocked,
                "DEF-CM-06: Expired session neither redirected to login nor displayed an auth error. URL: "
                        + getApplnUrl());
    }

    @Then("Post-submit state should display the generated Pending ID and reset form inputs to prevent silent duplicates")
    public void verify_post_submit_state() {
        verify_pending_created_with_id();
        Assert.assertTrue(page().getSavedAlertText().contains(generatedPendingId),
                "Generated Pending ID=" + generatedPendingId + " was not visible in post-submit alert.");
        Assert.assertTrue(page().getClarificationQuery().isBlank(),
                "Clarification Query did not reset after successful submission.");
        Assert.assertTrue(page().getSelectedUsers().isEmpty(),
                "Users selection did not reset after successful submission.");
        Assert.assertTrue(page().getFileRefNo().isBlank(),
                "File Ref No did not reset after successful submission.");
    }
}
