package com.egypt.step;

import java.time.Duration;
import java.time.LocalDate;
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

import com.egypt.page.LoginPage;
import com.egypt.page.OnHoldClaimModifyPage;
import com.egypt.utills.BaseClass;
import com.egypt.utills.ConfigReader;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import net.datafaker.Faker;

/**
 * Step Definitions for TC026_OnHoldClaimModify.feature (@OnHoldClaimModify, CLM-001 through CLM-052).
 *
 * Engineering & Compliance Standards:
 * - Zero Thread.sleep(): strictly explicit FluentWait / WebDriverWait + ExpectedConditions.
 * - Synthetic non-PII test data via Datafaker (net.datafaker.Faker for Java 17+).
 * - HIPAA Test Hygiene: never hardcode real patient PII; mask patient names in assertion failure messages.
 * - Headless-safe viewport sizing (1920x1080) and JS fallback click on login submit button.
 */
public class TC026_OnHoldClaimModify_StepDefination extends BaseClass {

    private static final Faker FAKER = new Faker(Locale.ENGLISH);
    private static final String DEFAULT_BASE_URL = "http://140.245.197.45:8080/ehb-QA";

    private OnHoldClaimModifyPage clmPage;
    private String baseUrl = DEFAULT_BASE_URL;

    // Shared scenario state
    private int rowsBeforeAdd = 0;
    private int lastAddedRowIdx = -1;
    private int secondAddedRowIdx = -1;
    private int firstSearchCount = 0;
    private int secondSearchCount = 0;
    private int rapidPutCount = 0;
    private int rapidSearchCount = 0;
    private int putCountAfterCancel = 0;
    private boolean statusSelected = false;
    private boolean unsupportedStatusSelected = false;
    private String initialStatusBeforeInvalid = "";
    private String initialRowAmount = "";
    private String selectedIcdCode = "";
    private String syntheticClaimId = "";
    private String searchedFirstName = "";
    private String lastToast = "";

    private OnHoldClaimModifyPage page() {
        if (clmPage == null) {
            clmPage = new OnHoldClaimModifyPage(driver);
        }
        return clmPage;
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

    // ==================== Given ====================

    @Given("Billing user logs into Claim Modify post-fix module with configured credentials")
    public void billing_user_logs_in() throws InterruptedException {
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
        clmPage = new OnHoldClaimModifyPage(driver);
    }

    // ==================== Navigation & Claim Search Positive (CLM-001 to CLM-006) ====================

    @When("User navigates to Claim Search 10 page")
    public void navigate_to_claim_search_10() {
        page().openClaimSearchPage(baseUrl);
    }

    @Then("Claim Search 10 page should load cleanly without blank screen or stuck spinner")
    public void verify_claim_search_10_loaded() {
        Assert.assertTrue(page().isOnClaimSearchPage(),
                "Claim Search 10 page did not load cleanly. URL: " + getApplnUrl());
        Assert.assertFalse(driver.findElement(By.cssSelector("main")).getText().isBlank(),
                "Claim Search 10 page rendered blank.");
    }

    @When("User opens On Hold QC Claims from application menu")
    public void open_onhold_qc_menu() {
        page().navigateToOnHoldQcMenu();
    }

    @Then("On Hold QC Claims Search page should open successfully")
    public void verify_onhold_qc_opened() {
        Assert.assertTrue(page().isOnOnHoldQcPage(),
                "On Hold QC Claims Search page did not open. URL: " + getApplnUrl());
    }

    @When("User opens Modify Claim Details for Claim ID {string}")
    public void open_modify_claim_details(String claimId) {
        page().openModifyClaimDirectly(baseUrl, claimId);
    }

    @When("User opens and closes the ICD selection panel twice using the close icon")
    public void open_and_close_icd_panel_twice() {
        page().openIcdModalForDiagIndex(0);
        Assert.assertTrue(page().isIcdModalOpen(), "ICD modal did not open on first attempt.");
        page().closeIcdModal();
        Assert.assertFalse(page().isIcdModalOpen(), "ICD modal did not close on first attempt.");

        page().openIcdModalForDiagIndex(0);
        Assert.assertTrue(page().isIcdModalOpen(), "ICD modal did not reopen on second attempt.");
        page().closeIcdModal();
    }

    @Then("ICD panel should close cleanly and Modify Claim page should remain usable")
    public void verify_icd_panel_closed_page_usable() {
        Assert.assertFalse(page().isIcdModalOpen(), "ICD modal remained open after closing.");
        Assert.assertTrue(page().isOnModifyClaimPage(), "Underlying Modify Claim page was not usable.");
    }

    @When("User clicks Submit on Claim Search 10 with default criteria")
    public void submit_search10_default() {
        page().clickSearch10SubmitAndWait();
    }

    @Then("Claim Search 10 should display matching claims or a clear no-records state without error")
    public void verify_search10_results_or_empty() {
        boolean hasRows = page().getSearch10RowCount() > 0;
        boolean hasEmpty = !page().getSearch10EmptyText().isBlank();
        Assert.assertTrue(hasRows || hasEmpty,
                "Claim Search 10 displayed neither rows nor a clear empty state.");
    }

    @When("User searches Claim Search 10 by Claim ID {string} and clicks the Claim ID link")
    public void search_claim10_and_click_link(String claimId) {
        page().enterSearchClaimId(claimId);
        page().clickSearch10SubmitAndWait();
        Assert.assertTrue(page().getSearch10RowCount() > 0,
                "Expected Claim ID=" + claimId + " in Claim Search 10 results, found 0.");
        page().clickClaimIdLinkInSearch10(claimId);
    }

    @Then("Modify Claim Details page should open for Claim ID {string}")
    public void verify_modify_claim_opened_for_id(String claimId) {
        Assert.assertTrue(page().isOnModifyClaimPage(),
                "Modify Claim Details page did not open. URL: " + getApplnUrl());
        Assert.assertTrue(page().getModifyClaimHeading().contains(claimId),
                "Modify Claim heading did not contain Claim ID=" + claimId + ". Got: " + page().getModifyClaimHeading());
    }

    @When("User scrolls down and back up on Modify Claim Details page")
    public void scroll_modify_claim_page() {
        page().scrollToBottomAndTop();
    }

    @Then("Modify Claim Details page should remain intact and usable after scrolling")
    public void verify_modify_claim_intact() {
        Assert.assertTrue(page().isOnModifyClaimPage(), "Modify Claim page broke after scrolling.");
        Assert.assertTrue(page().getServiceLineRowCount() > 0, "Service lines disappeared after scrolling.");
    }

    // ==================== File Ref, ICD, Line Items, Status, Submit (CLM-007 to CLM-020) ====================

    @When("User enters File Ref No {string} on Modify Claim Details")
    public void enter_file_ref_no(String ref) {
        page().enterFileRefNo(ref);
    }

    @Then("File Ref No field should display {string}")
    public void verify_file_ref_no(String expected) {
        Assert.assertEquals(page().getFileRefNo(), expected, "File Ref No mismatch.");
    }

    @When("User clicks the ICD action button for Diagnosis slot {int}")
    public void click_icd_btn(int slotOneBased) {
        page().openIcdModalForDiagIndex(slotOneBased - 1);
    }

    @Then("ICD selection modal should open and display ICD options")
    public void verify_icd_modal_open() {
        Assert.assertTrue(page().isIcdModalOpen(), "ICD selection modal did not open.");
        Assert.assertTrue(page().getIcdModalResultCount() >= 0);
        page().closeIcdModal();
    }

    @When("User opens ICD modal and selects category {string}")
    public void open_icd_and_select_category(String letter) {
        page().openIcdModalForDiagIndex(0);
        page().selectIcdCategoryLetter(letter);
    }

    @Then("ICD category {string} should be highlighted and display related H codes")
    public void verify_icd_category_selected(String letter) {
        Assert.assertTrue(page().isIcdCategorySelected(letter),
                "ICD category '" + letter + "' was not highlighted as selected.");
        Assert.assertTrue(page().getIcdModalResultCount() > 0,
                "Expected related ICD codes for category '" + letter + "', found 0.");
        page().closeIcdModal();
    }

    @When("User opens ICD modal for slot {int} searches and selects ICD code {string}")
    public void select_icd_code_in_slot(int slotOneBased, String code) {
        page().openIcdModalForDiagIndex(slotOneBased - 1);
        page().searchIcdByCodeInModal(code);
        selectedIcdCode = page().clickIcdCodeLinkInModal(code);
    }

    @Then("ICD code starting with {string} should be applied to Diagnosis slot {int}")
    public void verify_icd_applied_in_slot(String expectedPrefix, int slotOneBased) {
        String actual = page().getDiagnosisValue(slotOneBased - 1);
        Assert.assertTrue(actual.toUpperCase(Locale.ROOT).startsWith(expectedPrefix.toUpperCase(Locale.ROOT)),
                "Expected Diagnosis slot " + slotOneBased + " to start with '" + expectedPrefix + "', got: '" + actual + "'");
    }

    @When("User clicks Add Line Item on Modify Claim Details")
    public void click_add_line_item() {
        rowsBeforeAdd = page().getServiceLineRowCount();
        int after = page().clickAddLineItem();
        lastAddedRowIdx = after - 1;
    }

    @Then("A new editable service line row should be added to the table")
    public void verify_line_item_added() {
        Assert.assertEquals(page().getServiceLineRowCount(), rowsBeforeAdd + 1,
                "Add Line Item did not add a new service line row.");
    }

    @When("User adds a line item and enters Code {string}")
    public void add_line_item_enter_code(String code) {
        click_add_line_item();
        page().enterServiceLineCode(lastAddedRowIdx, code);
    }

    @Then("New line item Code field should retain {string}")
    public void verify_line_item_code(String expected) {
        Assert.assertEquals(page().getServiceLineCode(lastAddedRowIdx), expected,
                "Service line Code field did not retain value.");
    }

    @When("User adds a line item and inspects its initial amount field")
    public void add_line_item_inspect_initial_amount() {
        click_add_line_item();
        initialRowAmount = page().getServiceLineAmount(lastAddedRowIdx);
    }

    @Then("Initial line item amount should be {string} and editable")
    public void verify_initial_amount_editable(String expected) {
        Assert.assertEquals(initialRowAmount, expected, "Initial line item amount was not " + expected + ".");
        page().enterServiceLineAmount(lastAddedRowIdx, "25.00");
        Assert.assertEquals(page().getServiceLineAmount(lastAddedRowIdx), "25.00",
                "Amount field was not editable after initial focus.");
    }

    @When("User adds a line item and updates its amount to {string}")
    public void add_line_item_update_amount(String amount) {
        click_add_line_item();
        page().enterServiceLineAmount(lastAddedRowIdx, amount);
    }

    @Then("New line item amount field should display {string}")
    public void verify_line_item_amount(String expected) {
        Assert.assertEquals(page().getServiceLineAmount(lastAddedRowIdx), expected,
                "Line item amount field did not display expected value.");
    }

    @When("User adds a line item and selects line status {string}")
    public void add_line_item_select_status(String statusText) {
        click_add_line_item();
        statusSelected = page().selectServiceLineStatus(lastAddedRowIdx, statusText);
    }

    @Then("Line status dropdown should display {string}")
    public void verify_line_status_displayed(String expected) {
        Assert.assertTrue(statusSelected,
                "DEF-CLM-02: Expected line status option '" + expected + "' was not available/selectable in Status dropdown.");
        Assert.assertEquals(page().getServiceLineStatus(lastAddedRowIdx), expected,
                "Line status dropdown did not retain '" + expected + "'.");
    }

    @When("User populates File Ref No {string} verifies ICD and clicks Submit")
    public void populate_valid_and_click_submit(String fileRef) {
        page().enterFileRefNo(fileRef);
        page().clickModifySubmit();
    }

    @Then("Validation and Rule Check confirmation dialog should open cleanly")
    public void verify_confirm_dialog_opened() {
        Assert.assertTrue(page().waitForConfirmDialog(10),
                "Validation & Rule Check confirmation dialog did not open on valid Submit. Toast: "
                        + page().getVisibleFeedbackMessages());
        page().closeConfirmDialogWithoutSubmitting();
    }

    @When("User populates File Ref No {string} submits and clicks OK on confirmation dialog")
    public void submit_and_confirm_ok(String fileRef) {
        page().enterFileRefNo(fileRef);
        page().clickModifySubmit();
        Assert.assertTrue(page().waitForConfirmDialog(10), "Confirmation dialog did not open.");
        page().clickConfirmOkAndWaitForRedirect();
    }

    @Then("Claim update should succeed and redirect to Claim Search 10 page")
    public void verify_update_succeeded_redirected() {
        Assert.assertTrue(page().isOnClaimSearchPage(),
                "Expected redirect to /claims/search-10 after clicking OK, got: " + getApplnUrl());
    }

    @When("User adds two line items with codes {string} and {string} and amounts {string} and {string}")
    public void add_two_line_items(String c1, String c2, String a1, String a2) {
        int r1 = page().clickAddLineItem() - 1;
        page().enterServiceLineCode(r1, c1);
        page().enterServiceLineAmount(r1, a1);
        lastAddedRowIdx = r1;

        int r2 = page().clickAddLineItem() - 1;
        page().enterServiceLineCode(r2, c2);
        page().enterServiceLineAmount(r2, a2);
        secondAddedRowIdx = r2;
    }

    @Then("Both line items should retain their respective codes and amounts independently")
    public void verify_two_line_items_retained() {
        Assert.assertEquals(page().getServiceLineCode(lastAddedRowIdx), "5544", "Row 1 Code mismatch.");
        Assert.assertEquals(page().getServiceLineAmount(lastAddedRowIdx), "60.00", "Row 1 Amount mismatch.");
        Assert.assertEquals(page().getServiceLineCode(secondAddedRowIdx), "8989", "Row 2 Code mismatch.");
        Assert.assertEquals(page().getServiceLineAmount(secondAddedRowIdx), "100.00", "Row 2 Amount mismatch.");
    }

    @When("User adds two line items and scrolls to bottom and back to top")
    public void add_two_line_items_and_scroll() {
        page().clickAddLineItem();
        page().clickAddLineItem();
        page().scrollToBottomAndTop();
    }

    // ==================== Negative & Boundary Validations (CLM-021 to CLM-037) ====================

    @When("User searches Claim Search 10 by Claim ID {string}")
    public void search_search10_by_claim_id(String claimId) {
        page().enterSearchClaimId(claimId);
        page().clickSearch10SubmitAndWait();
    }

    @Then("Claim Search 10 should return zero matching records without crashing")
    public void verify_search10_zero_records() {
        Assert.assertTrue(page().isOnClaimSearchPage(), "Claim Search 10 crashed.");
        Assert.assertEquals(page().getSearch10RowCount(), 0,
                "Expected 0 records for invalid/nonexistent query, got " + page().getSearch10RowCount());
    }

    @When("User leaves Claim ID and name filters blank and clicks Submit")
    public void search_search10_blank_criteria() {
        page().enterSearchClaimId("");
        page().enterSearchFirstName("");
        page().enterSearchLastName("");
        page().clickSearch10SubmitAndWait();
    }

    @Then("Claim Search 10 should handle default blank criteria safely without error")
    public void verify_search10_blank_safe() {
        Assert.assertTrue(page().isOnClaimSearchPage(), "Claim Search 10 failed on blank criteria.");
    }

    @When("User navigates directly to Modify Claim Details for synthetic nonexistent Claim ID")
    public void navigate_nonexistent_modify_claim() {
        syntheticClaimId = "9999" + FAKER.number().digits(6);
        enterApplnUrl(baseUrl + OnHoldClaimModifyPage.MODIFY_10_PATH + "?claimId=" + syntheticClaimId + "&status=Modify&sourcepage=onholdqc");
        createFluentWait(15).until(d -> !d.findElement(By.tagName("body")).getText().isBlank());
    }

    @Then("Application should handle invalid Claim ID gracefully without displaying another claim")
    public void verify_nonexistent_claim_handled() {
        String body = driver.findElement(By.tagName("body")).getText();
        Assert.assertFalse(body.contains("TypeError:") || body.contains("ReferenceError:"),
                "Unhandled frontend crash for nonexistent Claim ID=" + syntheticClaimId);
        Assert.assertFalse(body.contains("1000958643"),
                "Nonexistent Claim ID=" + syntheticClaimId + " unexpectedly displayed another claim's details!");
    }

    @When("User enters unsupported characters {string} in File Ref No and clicks Submit")
    public void enter_invalid_fileref_and_submit(String invalidRef) {
        page().enterFileRefNo(invalidRef);
        page().clickModifySubmit();
        lastToast = page().getVisibleFeedbackMessages();
    }

    @Then("Invalid characters in File Ref No should be rejected with validation before proceeding")
    public void verify_invalid_fileref_rejected() {
        boolean confirmOpened = page().waitForConfirmDialog(3);
        if (confirmOpened) {
            page().closeConfirmDialogWithoutSubmitting();
        }
        String val = page().getFileRefNo();
        boolean rejected = !val.matches(".*[@#].*") || (!confirmOpened && (!page().getInlineValidationErrors().isEmpty() || !lastToast.isBlank()));
        Assert.assertTrue(rejected,
                "DEF-CLM-01: File Ref No accepted unsupported special characters ('" + val
                        + "') and allowed proceeding to confirmation without validation.");
    }

    @When("User clears all Diagnosis codes enters File Ref No {string} and clicks Submit")
    public void clear_diags_and_submit(String fileRef) {
        page().enterFileRefNo(fileRef);
        page().clearAllDiagnoses();
        page().clickModifySubmit();
        lastToast = page().waitForFeedbackToast(6);
    }

    @Then("Modify Claim submission should be blocked with toast containing {string}")
    public void verify_blocked_with_toast(String expectedSubstr) {
        Assert.assertFalse(page().waitForConfirmDialog(2),
                "Confirm dialog opened despite missing required field (" + expectedSubstr + ")!");
        Assert.assertTrue(lastToast.toLowerCase(Locale.ROOT).contains(expectedSubstr.toLowerCase(Locale.ROOT)),
                "Expected validation toast containing '" + expectedSubstr + "', got: '" + lastToast + "'");
    }

    @When("User searches unavailable ICD code {string} in ICD selection modal")
    public void search_unavailable_icd(String code) {
        page().openIcdModalForDiagIndex(0);
        page().searchIcdByCodeInModal(code);
    }

    @Then("ICD modal should display zero matching codes and not apply an invalid code")
    public void verify_unavailable_icd_zero() {
        Assert.assertEquals(page().getIcdModalResultCount(), 0,
                "Unavailable ICD code unexpectedly returned matching codes.");
        page().closeIcdModal();
        Assert.assertNotEquals(page().getDiagnosisValue(0), "INVALID-999",
                "Invalid ICD code was applied to Diagnosis 1.");
    }

    @When("User clears existing service lines adds a row with blank Code and amount {string} and submits")
    public void blank_service_line_code_submit(String amt) {
        page().enterFileRefNo("1112");
        page().deleteAllServiceLines();
        int rowIdx = page().clickAddLineItem() - 1;
        page().enterServiceLineCode(rowIdx, "");
        page().enterServiceLineAmount(rowIdx, amt);
        page().clickModifySubmit();
        lastToast = page().waitForFeedbackToast(6);
    }

    @When("User adds a line item with invalid Code {string} and amount {string} enters File Ref No {string} and clicks Submit")
    public void invalid_service_line_code_submit(String badCode, String amt, String fileRef) {
        page().enterFileRefNo(fileRef);
        int rowIdx = page().clickAddLineItem() - 1;
        lastAddedRowIdx = rowIdx;
        page().enterServiceLineCode(rowIdx, badCode);
        page().enterServiceLineAmount(rowIdx, amt);
        page().clickModifySubmit();
        lastToast = page().getVisibleFeedbackMessages();
    }

    @Then("Invalid service line Code {string} should be rejected or validated before submission")
    public void verify_invalid_service_code_rejected(String badCode) {
        boolean confirmOpened = page().waitForConfirmDialog(3);
        if (confirmOpened) {
            page().closeConfirmDialogWithoutSubmitting();
        }
        String stored = page().getServiceLineCode(lastAddedRowIdx);
        boolean rejected = !stored.contains("@") || (!confirmOpened && !lastToast.isBlank());
        Assert.assertTrue(rejected,
                "DEF-CLM-03: Service line Code accepted unsupported special characters ('" + stored
                        + "') and allowed proceeding to confirmation without validation.");
    }

    @When("User adds a line item with Code {string} and blank amount enters File Ref No {string} and clicks Submit")
    public void blank_amount_submit(String code, String fileRef) {
        page().enterFileRefNo(fileRef);
        int rowIdx = page().clickAddLineItem() - 1;
        lastAddedRowIdx = rowIdx;
        page().enterServiceLineCode(rowIdx, code);
        page().enterServiceLineAmount(rowIdx, "");
        page().clickModifySubmit();
    }

    @Then("Blank line item amount should default safely or trigger validation without crashing")
    public void verify_blank_amount_handled() {
        Assert.assertTrue(page().isOnModifyClaimPage(), "Page crashed on blank line item amount.");
        if (page().waitForConfirmDialog(2)) {
            page().closeConfirmDialogWithoutSubmitting();
        }
        String val = page().getServiceLineAmount(lastAddedRowIdx);
        Assert.assertTrue(val.equals("0.00") || val.isEmpty() || !page().getVisibleFeedbackMessages().isBlank(),
                "Unexpected amount state after clearing: " + val);
    }

    @When("User adds a line item and enters negative amount {string}")
    public void enter_negative_amount(String negAmt) {
        click_add_line_item();
        page().enterServiceLineAmount(lastAddedRowIdx, negAmt);
    }

    @Then("Negative amount should be rejected or clamped to non-negative value")
    public void verify_negative_amount_clamped() {
        String val = page().getServiceLineAmount(lastAddedRowIdx);
        Assert.assertFalse(val.startsWith("-"),
                "Negative amount was NOT rejected/clamped! Displayed value: " + val);
    }

    @When("User adds a line item and enters alphabetic amount {string}")
    public void enter_alpha_amount(String alpha) {
        click_add_line_item();
        page().enterServiceLineAmount(lastAddedRowIdx, alpha);
    }

    @Then("Alphabetic amount input should be rejected by numeric amount field")
    public void verify_alpha_amount_rejected() {
        String val = page().getServiceLineAmount(lastAddedRowIdx);
        Assert.assertFalse(val.matches(".*[A-Za-z]+.*"),
                "Amount field accepted alphabetic characters: " + val);
    }

    @When("User adds a line item and enters excessive decimal amount {string}")
    public void enter_excessive_decimal_amount(String amt) {
        click_add_line_item();
        page().enterServiceLineAmount(lastAddedRowIdx, amt);
    }

    @Then("Amount field should round or enforce two decimal currency precision")
    public void verify_decimal_precision() {
        String val = page().getServiceLineAmount(lastAddedRowIdx);
        Assert.assertTrue(val.matches("\\d+\\.\\d{2}"),
                "Expected 2-decimal precision currency format, got: " + val);
    }

    @When("User adds a line item and checks default status enforcement")
    public void check_default_status() {
        click_add_line_item();
        initialStatusBeforeInvalid = page().getServiceLineStatus(lastAddedRowIdx);
    }

    @Then("Line item status should enforce a valid default status rather than remaining blank")
    public void verify_default_status_enforced() {
        Assert.assertFalse(initialStatusBeforeInvalid.isBlank(),
                "Newly added service line had a blank status instead of enforcing a valid default status.");
    }

    @When("User attempts to select unsupported status {string} on a line item")
    public void attempt_unsupported_status(String unsupported) {
        click_add_line_item();
        initialStatusBeforeInvalid = page().getServiceLineStatus(lastAddedRowIdx);
        unsupportedStatusSelected = page().selectServiceLineStatus(lastAddedRowIdx, unsupported);
    }

    @Then("Unsupported status should not be selectable and valid status should remain intact")
    public void verify_unsupported_status_rejected() {
        Assert.assertFalse(unsupportedStatusSelected, "Unsupported status was unexpectedly selectable.");
        Assert.assertEquals(page().getServiceLineStatus(lastAddedRowIdx), initialStatusBeforeInvalid,
                "Line item status changed unexpectedly after unsupported selection attempt.");
    }

    @When("User populates File Ref No {string} submits and rapidly double-clicks OK on confirmation dialog")
    public void rapid_double_click_confirm_ok(String fileRef) {
        page().enterFileRefNo(fileRef);
        page().clickModifySubmit();
        Assert.assertTrue(page().waitForConfirmDialog(10), "Confirm dialog did not open.");
        rapidPutCount = page().rapidDoubleClickConfirmOkAndCountPuts();
    }

    @Then("Only a single claim update PUT request should be submitted")
    public void verify_single_put_request() {
        Assert.assertTrue(rapidPutCount <= 1,
                "DEF-CLM-04: Rapid double-click on confirmation OK fired " + rapidPutCount
                        + " concurrent PUT /claims/ requests instead of preventing duplicates.");
    }

    @When("User populates File Ref No {string} clicks Submit and cancels confirmation dialog")
    public void submit_and_cancel_confirm_dialog(String fileRef) {
        page().instrumentModifyPutCounter();
        page().enterFileRefNo(fileRef);
        page().clickModifySubmit();
        Assert.assertTrue(page().waitForConfirmDialog(10), "Confirm dialog did not open.");
        page().closeConfirmDialogWithoutSubmitting();
        putCountAfterCancel = page().getModifyPutCount();
    }

    @Then("Confirmation dialog should close safely with zero PUT requests fired")
    public void verify_confirm_cancelled_zero_puts() {
        Assert.assertEquals(putCountAfterCancel, 0,
                "Cancelling confirmation dialog unexpectedly fired " + putCountAfterCancel + " PUT request(s)!");
        Assert.assertTrue(page().isOnModifyClaimPage(), "Page left Modify Claim unexpectedly after cancel.");
    }

    @When("User populates File Ref No {string} and simulates a server 500 error during claim update")
    public void simulate_server_500_on_update(String fileRef) {
        page().enterFileRefNo(fileRef);
        page().clickModifySubmit();
        Assert.assertTrue(page().waitForConfirmDialog(10), "Confirm dialog did not open.");
        lastToast = page().simulateModifyPutFailureAndConfirmOk();
    }

    @Then("Server error toast should appear with no false success and entered File Ref No retained")
    public void verify_server_error_handled() {
        Assert.assertFalse(lastToast.isBlank(), "Expected error toast on simulated server 500, got none.");
        Assert.assertFalse(lastToast.toLowerCase(Locale.ROOT).contains("updated successfully"),
                "False success message appeared despite server 500: " + lastToast);
        Assert.assertEquals(page().getFileRefNo(), "1112",
                "Entered File Ref No was lost after server 500 error.");
    }

    // ==================== Expanded Claim Search Coverage (CLM-038 to CLM-052) ====================

    @Then("Claim Search 10 results should display only matching Claim ID {string}")
    public void verify_search10_only_matching_claim(String expectedId) {
        List<List<String>> rows = page().getSearch10Rows();
        Assert.assertFalse(rows.isEmpty(), "Expected matching row for Claim ID=" + expectedId + ", found 0.");
        for (List<String> r : rows) {
            Assert.assertEquals(r.get(3), expectedId,
                    "Unrelated Claim ID returned for filter Claim ID=" + expectedId + ": got " + r.get(3));
        }
    }

    @When("User searches Claim Search 10 using first name from an existing search row")
    public void search_search10_by_existing_patient_name() {
        List<List<String>> rows = page().getSearch10Rows();
        Assert.assertFalse(rows.isEmpty(), "Default Claim Search 10 returned 0 rows.");
        String fullName = rows.get(0).get(1).trim();
        searchedFirstName = fullName.split("\\s+")[0];
        page().enterSearchFirstName(searchedFirstName);
        page().clickSearch10SubmitAndWait();
    }

    @Then("Claim Search 10 should display matching claims for that patient")
    public void verify_search10_patient_results() {
        // HIPAA Test Hygiene: never log raw patient name in assertion failure messages
        Assert.assertTrue(page().getSearch10RowCount() > 0,
                "Expected matching claims when searching by existing patient first name, found 0.");
    }

    @When("User selects valid Start Date {string} and clicks Submit on Claim Search 10")
    public void search10_by_valid_start_date(String isoDate) {
        page().selectSearchStartDate(LocalDate.parse(isoDate));
        page().clickSearch10SubmitAndWait();
    }

    @Then("Claim Search 10 should display matching claims for the selected Start Date")
    public void verify_search10_start_date_results() {
        Assert.assertTrue(page().getSearch10RowCount() > 0,
                "Expected claims matching valid Start Date 2025-01-01, found 0.");
    }

    @When("User searches Claim Search 10 with combined Claim ID {string} and Start Date {string}")
    public void search10_combined_claim_and_date(String claimId, String isoDate) {
        page().enterSearchClaimId(claimId);
        page().selectSearchStartDate(LocalDate.parse(isoDate));
        page().clickSearch10SubmitAndWait();
    }

    @When("User searches Claim ID {string} and then clears and submits default search")
    public void search10_first_then_second(String claimId) {
        page().enterSearchClaimId(claimId);
        page().clickSearch10SubmitAndWait();
        firstSearchCount = page().getSearch10RowCount();
        page().clickSearch10Clear();
        secondSearchCount = page().getSearch10RowCount();
    }

    @Then("Latest Claim Search 10 results should replace previous single-claim results")
    public void verify_search10_replaced_results() {
        Assert.assertTrue(secondSearchCount > firstSearchCount,
                "Expected broader second search (" + secondSearchCount + ") to replace single-claim result (" + firstSearchCount + ").");
    }

    @When("User searches Claim Search 10 by synthetic non-existing Claim ID")
    public void search10_nonexisting_claim() {
        syntheticClaimId = "9999" + FAKER.number().digits(6);
        page().enterSearchClaimId(syntheticClaimId);
        page().clickSearch10SubmitAndWait();
    }

    @When("User searches Claim Search 10 by synthetic patient name with no claims")
    public void search10_patient_no_claims() {
        page().enterSearchFirstName("ZZZNoClaims" + FAKER.number().digits(5));
        page().clickSearch10SubmitAndWait();
    }

    @When("User searches Claim Search 10 using partial first name {string}")
    public void search10_partial_name(String partial) {
        page().enterSearchFirstName(partial);
        page().clickSearch10SubmitAndWait();
    }

    @When("User enters Claim ID {string} submits and clicks Clear on Claim Search 10")
    public void search10_enter_submit_clear(String claimId) {
        page().enterSearchClaimId(claimId);
        page().clickSearch10SubmitAndWait();
        page().clickSearch10Clear();
    }

    @Then("Claim Search 10 filters should reset to default values cleanly")
    public void verify_search10_cleared() {
        Assert.assertTrue(page().getSearchClaimIdValue().isBlank(), "Claim ID was not cleared on Clear.");
        Assert.assertTrue(page().getSearchFirstNameValue().isBlank(), "First Name was not cleared on Clear.");
    }

    @When("User simulates a server failure during Claim Search 10 Submit")
    public void simulate_search10_failure() {
        page().enterSearchClaimId("1000958643");
        lastToast = page().simulateSearch10FailureAndSubmit();
    }

    @Then("Claim Search 10 should display an error toast and show zero stale records")
    public void verify_search10_error_handled() {
        Assert.assertFalse(lastToast.isBlank(),
                "Expected error toast on simulated Claim Search 10 failure, got none.");
        Assert.assertEquals(page().getSearch10RowCount(), 0,
                "Stale records remained visible despite Claim Search 10 failure.");
    }

    @When("User enters Claim ID {string} and rapidly double-clicks Submit on Claim Search 10")
    public void rapid_double_click_search10(String claimId) {
        page().enterSearchClaimId(claimId);
        rapidSearchCount = page().rapidDoubleSubmitSearch10AndCount();
    }

    @Then("Repeated Claim Search Submit should prevent duplicate requests or keep results consistent")
    public void verify_search10_rapid_submit() {
        Assert.assertTrue(rapidSearchCount <= 1,
                "DEF-CLM-05: Rapid double-click on Claim Search Submit fired " + rapidSearchCount
                        + " concurrent GET /claims/search-10 requests instead of deduplicating.");
    }

    @When("User selects future Start Date {string} and clicks Submit on Claim Search 10")
    public void search10_future_start_date(String isoDate) {
        page().selectSearchStartDate(LocalDate.parse(isoDate));
        page().clickSearch10SubmitAndWait();
        lastToast = page().getVisibleFeedbackMessages();
    }

    @Then("Future Start Date search on Claim Search 10 should return zero records or show validation")
    public void verify_search10_future_date() {
        boolean hasValidation = !page().getInlineValidationErrors().isEmpty()
                || (lastToast != null && !lastToast.isBlank());
        Assert.assertTrue(hasValidation || page().getSearch10RowCount() == 0,
                "Future Start Date returned unexpected records (" + page().getSearch10RowCount() + ") without validation.");
    }
}
