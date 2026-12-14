package com.egypt.step;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;

import com.egypt.page.EhrFeeClaimPage;
import com.egypt.page.EhrFeeInvoiceBillingPage;
import com.egypt.page.EhrFeeInvoiceBillingPage.PdfCaptureResult;
import com.egypt.page.EhrFeeSelectPatientPage;
import com.egypt.page.LoginPage;
import com.egypt.utills.BaseClass;
import com.egypt.utills.ConfigReader;
import com.egypt.utills.UiSync;

import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.qameta.allure.Allure;
import net.datafaker.Faker;

/**
 * Step definitions for the EHR Fee test suite ({@code TC017_EhrFee.feature}).
 * Integrates cleanly into the existing framework without modifying BaseClass, Hooks, or TestRunnerClass.
 * Uses {@link net.datafaker.Faker} for synthetic non-PII negative test inputs and masks patient names in logs/assertions.
 */
public class TC017_EhrFee_StepDefination extends BaseClass {

    private static final Duration WAIT_TIMEOUT = UiSync.timeout();
    private static final Faker FAKER = new Faker(Locale.ENGLISH);

    /**
     * Reusable isolated unsaved Claim ID created once per suite run for read-only / unsaved-discount tests
     * to avoid spamming duplicate invoices in the shared QA database.
     */
    private static String sharedUnsavedClaimId;
    private static String sharedWritableClaimId;

    private final Map<String, String> fakerCache = new HashMap<>();

    private EhrFeeSelectPatientPage selectPatientPage;
    private EhrFeeClaimPage claimPage;
    private EhrFeeInvoiceBillingPage invoicePage;

    private String activeClaimId;
    private String lastSaveToast;
    private PdfCaptureResult firstPdf;
    private PdfCaptureResult secondPdf;

    private EhrFeeSelectPatientPage selectPage() {
        if (selectPatientPage == null) {
            selectPatientPage = new EhrFeeSelectPatientPage(driver);
        }
        return selectPatientPage;
    }

    private EhrFeeClaimPage feeClaimPage() {
        if (claimPage == null) {
            claimPage = new EhrFeeClaimPage(driver);
        }
        return claimPage;
    }

    private EhrFeeInvoiceBillingPage billingPage() {
        if (invoicePage == null) {
            invoicePage = new EhrFeeInvoiceBillingPage(driver);
        }
        return invoicePage;
    }

    private String resolveValue(String raw) {
        if (raw == null) {
            return "";
        }
        String trimmed = raw;
        if (trimmed.contains("${faker.")) {
            if (trimmed.contains("${faker.unrelatedLastName}")) {
                String fakeLast = fakerCache.computeIfAbsent("unrelatedLastName",
                        k -> "ZzNoMatch" + FAKER.number().digits(5));
                trimmed = trimmed.replace("${faker.unrelatedLastName}", fakeLast);
            }
            if (trimmed.contains("${faker.mrn}")) {
                String fakeMrn = fakerCache.computeIfAbsent("mrn",
                        k -> "MRN-" + FAKER.number().digits(8));
                trimmed = trimmed.replace("${faker.mrn}", fakeMrn);
            }
            if (trimmed.contains("${faker.unknownPatientId}")) {
                String fakePid = fakerCache.computeIfAbsent("unknownPatientId",
                        k -> "999" + FAKER.number().digits(7));
                trimmed = trimmed.replace("${faker.unknownPatientId}", fakePid);
            }
        }
        // Resolve ${config.key} even when padded with whitespace (e.g. "  ${searchPatient.firstName}  ")
        int start = trimmed.indexOf("${");
        while (start >= 0) {
            int end = trimmed.indexOf('}', start + 2);
            if (end < 0) {
                break;
            }
            String token = trimmed.substring(start, end + 1);
            String resolved = ConfigReader.resolve(token);
            trimmed = trimmed.substring(0, start) + resolved + trimmed.substring(end + 1);
            start = trimmed.indexOf("${", start + resolved.length());
        }
        return trimmed;
    }

    private void launchAndLoginAsStaff() {
        browserLaunch();
        maximizeWindow();
        enterApplnUrl(ConfigReader.get("app.url"));

        WebDriverWait wait = new WebDriverWait(driver, WAIT_TIMEOUT);
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("loginNm")))
                .sendKeys(ConfigReader.get("staff.username"));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("password")))
                .sendKeys(ConfigReader.get("staff.password"));
        UiSync.pace();
        wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector("button[type='submit']"))).click();
        // Login landing can be slower than normal page actions; reuse the existing wait.login setting
        new WebDriverWait(driver, Duration.ofSeconds(ConfigReader.getInt("wait.login"))).until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.xpath("//span[contains(@class,'sidebar-label') and normalize-space()='Billing Details']")));
        UiSync.waitForBusyIndicatorsToClear(driver);
        UiSync.pace();
    }

    private String createFreshInvoiceForPatient(String patientId) {
        selectPage().openFromBillingMenu();
        selectPage().enterPatientId(patientId);
        selectPage().clickSearch();
        Assert.assertTrue(selectPage().hasPatientIdInResults(patientId),
                "Patient ID " + patientId + " was not found in EHR Fee Select Patient results.");
        selectPage().selectPatientById(patientId);
        feeClaimPage().waitForPageLoad();
        feeClaimPage().clickCreateAndOpenInvoiceBilling();
        billingPage().waitForPageLoad();
        return billingPage().getClaimId();
    }

    private void openInvoiceByClaimId(String claimId) {
        String baseUrl = ConfigReader.get("app.url").replaceAll("/+$", "");
        driver.get(baseUrl + "/claims/invoice-billing?claimId=" + claimId);
        billingPage().waitForPageLoad();
    }

    // =========================================================================
    // NAVIGATION & ACCESS
    // =========================================================================

    @Given("User is logged in and navigates to Billing Details EHR Fee")
    public void user_is_logged_in_and_navigates_to_billing_details_ehr_fee() {
        launchAndLoginAsStaff();
        selectPage().openFromBillingMenu();
    }

    @Then("EHR Fee Select Patient page should open in EHR Fee context")
    public void ehr_fee_select_patient_page_should_open_in_ehr_fee_context() {
        Assert.assertTrue(selectPage().isSelectPatientPageDisplayed(),
                "Select Patient heading is not displayed.");
        Assert.assertTrue(selectPage().isEhrFeeContextActive(),
                "Expected URL to contain source=ehrclaim, but was: " + driver.getCurrentUrl());
    }

    @Then("EHR Fee default search mode should display Order By {string} and a valid Select By option")
    public void ehr_fee_default_search_mode_should_display(String expectedOrderBy) {
        String actualOrderBy = selectPage().getSelectedOrderBy();
        String actualSelectBy = selectPage().getSelectedSearchMode();
        Allure.addAttachment("Observed Default Search Mode (EHR-TC-020)",
                "Order By: " + actualOrderBy + "\nSelect By: " + actualSelectBy);
        Assert.assertEquals(actualOrderBy, expectedOrderBy,
                "Unexpected default Order By value on EHR Fee Select Patient page.");
        Assert.assertTrue("Regular Search".equals(actualSelectBy) || "Statement".equals(actualSelectBy),
                "Expected a valid Select By default radio option, but found: '" + actualSelectBy + "'");
    }

    @When("User clicks Cancel on EHR Fee Select Patient page")
    public void user_clicks_cancel_on_ehr_fee_select_patient_page() {
        selectPage().clickCancel();
    }

    @Then("User should navigate away from EHR Fee Select Patient page")
    public void user_should_navigate_away_from_ehr_fee_select_patient_page() {
        String url = driver.getCurrentUrl();
        Assert.assertFalse(url.contains("source=ehrclaim"),
                "Cancel did not leave the EHR Fee Select Patient page. Current URL: " + url);
    }

    @Given("User navigates directly to EHR Fee Select Patient URL without authentication")
    public void user_navigates_directly_to_ehr_fee_url_without_authentication() {
        browserLaunch();
        maximizeWindow();
        String baseUrl = ConfigReader.get("app.url").replaceAll("/+$", "");
        enterApplnUrl(baseUrl + "/patient/search?source=ehrclaim");
        UiSync.pace();
    }

    @Then("User should be redirected to the login page from EHR Fee")
    public void user_should_be_redirected_to_login_page_from_ehr_fee() {
        WebDriverWait wait = new WebDriverWait(driver, WAIT_TIMEOUT);
        wait.until(ExpectedConditions.or(
                ExpectedConditions.urlContains("/login"),
                ExpectedConditions.visibilityOfElementLocated(By.id("loginNm"))));
        LoginPage loginPage = new LoginPage(driver);
        Assert.assertTrue(driver.getCurrentUrl().contains("/login") || loginPage.isLoginPageDisplayed(),
                "Unauthenticated access to EHR Fee did not redirect to login. URL: " + driver.getCurrentUrl());
    }

    // =========================================================================
    // PATIENT SEARCH
    // =========================================================================

    @When("User enters EHR Fee search criterion {string} with value {string}")
    public void user_enters_ehr_fee_search_criterion(String criterion, String rawValue) {
        String value = resolveValue(rawValue);
        switch (criterion.trim().toLowerCase(Locale.ROOT)) {
            case "patient id":
                selectPage().enterPatientId(value);
                break;
            case "national id":
                selectPage().enterNationalId(value);
                break;
            case "first name":
                selectPage().enterFirstName(value);
                break;
            case "last name":
                selectPage().enterLastName(value);
                break;
            case "username":
                selectPage().enterUsername(value);
                break;
            case "ext med rec no":
                selectPage().enterExtMedRecNo(value);
                break;
            case "dob":
                selectPage().enterDob(value);
                break;
            default:
                throw new IllegalArgumentException("Unsupported EHR Fee search criterion: " + criterion);
        }
    }

    @When("User clicks Search on EHR Fee Select Patient page")
    public void user_clicks_search_on_ehr_fee_select_patient_page() {
        selectPage().clickSearch();
    }

    @When("User clicks Clear on EHR Fee Select Patient page")
    public void user_clicks_clear_on_ehr_fee_select_patient_page() {
        selectPage().clickClear();
    }

    @Then("EHR Fee search results should include patient ID {string}")
    public void ehr_fee_search_results_should_include_patient_id(String rawPatientId) {
        String expectedId = resolveValue(rawPatientId);
        List<String> actualIds = selectPage().getResultPatientIds();
        Assert.assertTrue(actualIds.contains(expectedId),
                "Expected Patient ID " + expectedId + " in EHR Fee search results, found IDs: " + actualIds);
    }

    @Then("EHR Fee search should return no matching patient records")
    public void ehr_fee_search_should_return_no_matching_patient_records() {
        Assert.assertEquals(selectPage().getResultRowCount(), 0,
                "Expected 0 matching patient rows, but found: " + selectPage().getResultPatientIds());
        Assert.assertTrue(selectPage().hasNoResultsMessage(),
                "Expected clear 'no results' feedback when no patient matches.");
    }

    @Then("EHR Fee search should complete cleanly without application error")
    public void ehr_fee_search_should_complete_cleanly_without_application_error() {
        Assert.assertTrue(selectPage().isSelectPatientPageDisplayed(),
                "Select Patient page crashed or navigated unexpectedly. URL: " + driver.getCurrentUrl());
        Assert.assertTrue(selectPage().getResultRowCount() > 0 || selectPage().hasNoResultsMessage(),
                "Expected either matching rows or clean empty-state feedback after search.");
    }

    @When("User verifies all EHR Fee Order By options with patient ID {string}")
    public void user_verifies_all_ehr_fee_order_by_options(String rawPatientId) {
        String pid = resolveValue(rawPatientId);
        List<String> options = selectPage().getAvailableOrderByOptions();
        Assert.assertFalse(options.isEmpty(), "Order By dropdown has no selectable options.");
        selectPage().enterPatientId(pid);
        for (String opt : options) {
            selectPage().selectOrderBy(opt);
            Assert.assertEquals(selectPage().getSelectedOrderBy(), opt,
                    "Order By selection did not update to: " + opt);
            selectPage().clickSearch();
            Assert.assertTrue(selectPage().hasPatientIdInResults(pid),
                    "Patient ID " + pid + " missing when ordered by " + opt);
        }
    }

    @When("User selects EHR Fee Select By mode {string} and searches patient ID {string}")
    public void user_selects_ehr_fee_select_by_mode_and_searches(String mode, String rawPatientId) {
        String pid = resolveValue(rawPatientId);
        if ("Statement".equalsIgnoreCase(mode.trim())) {
            selectPage().selectStatement();
        } else {
            selectPage().selectRegularSearch();
        }
        selectPage().enterPatientId(pid);
        selectPage().clickSearch();
    }

    @Then("EHR Fee search criteria fields should be reset to blank")
    public void ehr_fee_search_criteria_fields_should_be_reset_to_blank() {
        String[] fieldIds = {"pid", "ssn", "firstName", "lastName", "usrname", "medno"};
        for (String id : fieldIds) {
            Assert.assertEquals(selectPage().getFieldValue(id), "",
                    "Field #" + id + " was not cleared after clicking Clear.");
        }
    }

    @Then("EHR Fee Club dropdown should be disabled before selecting a Sports Type")
    public void ehr_fee_club_dropdown_should_be_disabled_before_selecting_sport() {
        Assert.assertTrue(selectPage().isClubDropdownDisabled(),
                "Club / Team Name dropdown should be disabled until Sports Type is selected.");
    }

    @When("User selects EHR Fee Sports Type {string} and searches")
    public void user_selects_ehr_fee_sports_type_and_searches(String rawSport) {
        selectPage().selectSportsType(resolveValue(rawSport));
        selectPage().clickSearch();
    }

    @When("User selects the first available EHR Fee Club or Team Name and searches")
    public void user_selects_first_available_club_and_searches() {
        Assert.assertFalse(selectPage().isClubDropdownDisabled(),
                "Club / Team Name dropdown remained disabled after selecting Sports Type.");
        String club = selectPage().selectFirstAvailableClub();
        Allure.addAttachment("Club / Team Name Filter (EHR-TC-023)",
                club.isBlank() ? "No clubs configured in QA for selected sport; verified dropdown enabled and empty state handled."
                        : "Selected club: " + club);
        selectPage().clickSearch();
    }

    @When("User clicks New patient on EHR Fee Select Patient page")
    public void user_clicks_new_patient_on_ehr_fee_select_patient_page() {
        selectPage().clickNewPatient();
    }

    @Then("EHR Fee New patient registration workflow should open without saving")
    public void ehr_fee_new_patient_registration_workflow_should_open() {
        String url = driver.getCurrentUrl();
        Assert.assertTrue(url.contains("/patient/demographics"),
                "Expected New patient registration route (/patient/demographics), but was: " + url);
    }

    // =========================================================================
    // PATIENT SELECTION & CONTEXT
    // =========================================================================

    @When("User searches and selects EHR Fee patient ID {string}")
    public void user_searches_and_selects_ehr_fee_patient_id(String rawPatientId) {
        String pid = resolveValue(rawPatientId);
        selectPage().enterPatientId(pid);
        selectPage().clickSearch();
        Assert.assertTrue(selectPage().hasPatientIdInResults(pid),
                "Patient ID " + pid + " not returned in Select Patient results.");
        selectPage().selectPatientById(pid);
        feeClaimPage().waitForPageLoad();
    }

    @Then("EHR Fee claim screen should display patient ID {string} with EHR001 selected")
    public void ehr_fee_claim_screen_should_display_patient_with_ehr001(String rawPatientId) {
        String expectedPid = resolveValue(rawPatientId);
        Assert.assertTrue(feeClaimPage().isDisplayed(), "EHR Fee claim page did not load.");
        Assert.assertEquals(feeClaimPage().getDisplayedPatientId(), expectedPid,
                "EHR Fee screen displayed wrong Patient ID.");
        Assert.assertFalse(feeClaimPage().getDisplayedPatientName().isBlank(),
                "Patient name input is blank for Patient ID " + expectedPid);
        Assert.assertTrue(feeClaimPage().isEhrVisitFeeSelected(),
                "Expected EHR Visit Fee (EHR001) to be selected by default.");
    }

    @When("User clicks Search Patient on EHR Fee claim screen and selects patient ID {string}")
    public void user_clicks_search_patient_and_selects_second_patient(String rawPatientId) {
        feeClaimPage().clickSearchPatient();
        selectPage().waitForPageLoad();
        user_searches_and_selects_ehr_fee_patient_id(rawPatientId);
    }

    @Then("EHR Fee claim screen should display patient ID {string} with no stale context from {string}")
    public void ehr_fee_claim_screen_should_display_second_patient_without_stale_context(
            String rawSecondPid, String rawFirstPid) {
        String secondPid = resolveValue(rawSecondPid);
        String firstPid = resolveValue(rawFirstPid);
        String actualPid = feeClaimPage().getDisplayedPatientId();
        Assert.assertEquals(actualPid, secondPid,
                "Switched patient context expected Patient ID " + secondPid + " but was " + actualPid);
        Assert.assertNotEquals(actualPid, firstPid,
                "Stale Patient ID " + firstPid + " remained after switching patients.");
    }

    // =========================================================================
    // INVOICE BILLING BASELINE
    // =========================================================================

    @When("User searches, selects patient ID {string}, and creates an EHR Visit Fee invoice")
    public void user_creates_ehr_visit_fee_invoice(String rawPatientId) {
        String pid = resolveValue(rawPatientId);
        user_searches_and_selects_ehr_fee_patient_id(pid);
        feeClaimPage().clickCreateAndOpenInvoiceBilling();
        billingPage().waitForPageLoad();
        activeClaimId = billingPage().getClaimId();
        Assert.assertFalse(activeClaimId.isBlank(), "Generated Claim ID was blank on Invoice Billing page.");
        if (sharedUnsavedClaimId == null) {
            sharedUnsavedClaimId = activeClaimId;
        }
    }

    @Given("User is logged in on a fresh isolated EHR Fee invoice for patient ID {string}")
    public void user_is_logged_in_on_fresh_isolated_invoice(String rawPatientId) {
        String pid = resolveValue(rawPatientId);
        launchAndLoginAsStaff();
        if (sharedUnsavedClaimId == null) {
            sharedUnsavedClaimId = createFreshInvoiceForPatient(pid);
        } else {
            openInvoiceByClaimId(sharedUnsavedClaimId);
        }
        activeClaimId = sharedUnsavedClaimId;
        Assert.assertEquals(billingPage().getTotalDiscount(), "0.00",
                "Shared unsaved Claim #" + activeClaimId + " was expected to start undiscounted (0.00).");
    }

    @Given("User is logged in on a dedicated writable EHR Fee invoice for patient ID {string}")
    public void user_is_logged_in_on_dedicated_writable_invoice(String rawPatientId) {
        String pid = resolveValue(rawPatientId);
        launchAndLoginAsStaff();
        if (sharedWritableClaimId == null) {
            sharedWritableClaimId = createFreshInvoiceForPatient(pid);
        } else {
            openInvoiceByClaimId(sharedWritableClaimId);
        }
        activeClaimId = sharedWritableClaimId;
    }

    @Then("EHR Fee Invoice Billing page should display the expected baseline details:")
    public void ehr_fee_invoice_billing_should_display_baseline_details(DataTable table) {
        Map<String, String> expected = table.asMap(String.class, String.class);
        String claimId = billingPage().getClaimId();
        Assert.assertTrue(billingPage().isDisplayed(), "Invoice Billing page is not displayed.");
        Assert.assertEquals(billingPage().getPatientContextField("Patient ID"), resolveValue(expected.get("PatientId")),
                "Patient ID mismatch on Claim #" + claimId);
        Assert.assertEquals(billingPage().getServiceCode(), expected.get("ServiceCode"),
                "Service Code mismatch on Claim #" + claimId);
        Assert.assertEquals(billingPage().getServiceDescription(), expected.get("ServiceDescription"),
                "Service Description mismatch on Claim #" + claimId);
        Assert.assertEquals(billingPage().getServiceQuantity(), expected.get("Quantity"),
                "Quantity mismatch on Claim #" + claimId);
        Assert.assertEquals(billingPage().getServiceRate(), expected.get("Rate"),
                "Rate mismatch on Claim #" + claimId);
        Assert.assertEquals(billingPage().getServiceTotalRate(), expected.get("TotalRate"),
                "Total Rate mismatch on Claim #" + claimId);
        Assert.assertEquals(billingPage().getTotalDiscount(), expected.get("TotalDiscount"),
                "Total Discount mismatch on Claim #" + claimId);
        Assert.assertEquals(billingPage().getFinalInvoiceAmount(), expected.get("FinalInvoiceAmount"),
                "Final Invoice Amount mismatch on Claim #" + claimId);
        Assert.assertEquals(billingPage().getBalanceDue(), expected.get("BalanceDue"),
                "Balance Due mismatch on Claim #" + claimId);
    }

    @Then("EHR Fee Invoice Billing should satisfy quantity-rate consistency, balance formula, and EGP two-decimal precision")
    public void ehr_fee_invoice_billing_math_and_currency_precision() {
        String claimId = billingPage().getClaimId();
        BigDecimal qty = new BigDecimal(billingPage().getServiceQuantity());
        BigDecimal rate = new BigDecimal(billingPage().getServiceRate());
        BigDecimal totalRate = new BigDecimal(billingPage().getServiceTotalRate());
        BigDecimal discount = new BigDecimal(billingPage().getTotalDiscount());
        BigDecimal finalAmt = new BigDecimal(billingPage().getFinalInvoiceAmount());
        BigDecimal paidIns = new BigDecimal(billingPage().getSummaryFieldByLabel("Paid By Insurance"));
        BigDecimal paidPat = new BigDecimal(billingPage().getSummaryFieldByLabel("Paid By Patient"));
        BigDecimal balanceDue = new BigDecimal(billingPage().getBalanceDue());

        Assert.assertEquals(qty.multiply(rate).compareTo(totalRate), 0,
                "Quantity * Rate does not equal Total Rate on Claim #" + claimId);
        Assert.assertEquals(totalRate.subtract(discount).compareTo(finalAmt), 0,
                "Total Rate - Discount does not equal Final Amount on Claim #" + claimId);
        Assert.assertEquals(finalAmt.subtract(paidIns).subtract(paidPat).compareTo(balanceDue), 0,
                "Balance Due does not match Final Amount - Payments on Claim #" + claimId);

        Assert.assertTrue(billingPage().hasEgpCurrencyLabels(),
                "Expected EGP currency labels in Invoice Billing table and summary on Claim #" + claimId);
        String twoDecimalRegex = "^\\d+\\.\\d{2}$";
        Assert.assertTrue(billingPage().getServiceRate().matches(twoDecimalRegex), "Rate is not 2-decimal formatted.");
        Assert.assertTrue(billingPage().getTotalDiscount().matches(twoDecimalRegex), "Discount is not 2-decimal formatted.");
        Assert.assertTrue(billingPage().getFinalInvoiceAmount().matches(twoDecimalRegex), "Final Amount is not 2-decimal formatted.");
        Assert.assertTrue(billingPage().getBalanceDue().matches(twoDecimalRegex), "Balance Due is not 2-decimal formatted.");
    }

    // =========================================================================
    // DISCOUNTS
    // =========================================================================

    @When("User applies EHR Fee {string} discount of {string}")
    public void user_applies_ehr_fee_discount(String mode, String value) {
        billingPage().applyDiscount(mode, value);
    }

    @Then("EHR Fee invoice totals should show discount {string}, final amount {string}, and balance due {string}")
    public void ehr_fee_invoice_totals_should_show(String expectedDiscount, String expectedFinal, String expectedBalance) {
        String claimId = billingPage().getClaimId();
        Assert.assertEquals(billingPage().getTotalDiscount(), expectedDiscount,
                "Total Discount mismatch on Claim #" + claimId);
        Assert.assertEquals(billingPage().getFinalInvoiceAmount(), expectedFinal,
                "Final Invoice Amount mismatch on Claim #" + claimId);
        Assert.assertEquals(billingPage().getBalanceDue(), expectedBalance,
                "Balance Due mismatch on Claim #" + claimId);
    }

    @Then("EHR Fee invoice totals should remain non-negative and uncorrupted with expected final {string}")
    public void ehr_fee_invoice_totals_should_remain_non_negative(String expectedFinal) {
        String claimId = billingPage().getClaimId();
        BigDecimal finalAmt = new BigDecimal(billingPage().getFinalInvoiceAmount());
        BigDecimal balanceAmt = new BigDecimal(billingPage().getBalanceDue());
        Assert.assertTrue(finalAmt.compareTo(BigDecimal.ZERO) >= 0,
                "Final Invoice Amount became negative (" + finalAmt + ") on Claim #" + claimId);
        Assert.assertTrue(balanceAmt.compareTo(BigDecimal.ZERO) >= 0,
                "Balance Due became negative (" + balanceAmt + ") on Claim #" + claimId);
        Assert.assertEquals(billingPage().getFinalInvoiceAmount(), expectedFinal,
                "Unexpected Final Invoice Amount after boundary/invalid discount on Claim #" + claimId);
    }

    // =========================================================================
    // SAVE & PERSISTENCE
    // =========================================================================

    @When("User navigates away from Invoice Billing without saving and reopens the same invoice")
    public void user_navigates_away_without_saving_and_reopens() {
        String claimIdToReopen = billingPage().getClaimId();
        selectPage().openFromBillingMenu();
        openInvoiceByClaimId(claimIdToReopen);
    }

    @When("User clicks Save on EHR Fee Invoice Billing")
    public void user_clicks_save_on_ehr_fee_invoice_billing() {
        lastSaveToast = billingPage().clickSaveAndWaitForToast();
    }

    @Then("EHR Fee invoice save confirmation should be displayed")
    public void ehr_fee_invoice_save_confirmation_should_be_displayed() {
        Assert.assertTrue(lastSaveToast != null && lastSaveToast.toLowerCase(Locale.ROOT).contains("saved"),
                "Expected invoice save confirmation toast on Claim #" + activeClaimId + ", got: '" + lastSaveToast + "'");
    }

    @When("User reloads the same EHR Fee invoice")
    public void user_reloads_the_same_ehr_fee_invoice() {
        driver.navigate().refresh();
        billingPage().waitForPageLoad();
    }

    // =========================================================================
    // PRINT INVOICE & PDF CONSISTENCY
    // =========================================================================

    @When("User prints the EHR Fee invoice without saving")
    public void user_prints_the_ehr_fee_invoice_without_saving() {
        firstPdf = billingPage().printInvoiceAndCapturePdf();
        attachRedactedPdfEvidence("Printed PDF (Unsaved - Claim #" + activeClaimId + ")", firstPdf);
    }

    @When("User prints the EHR Fee invoice")
    public void user_prints_the_ehr_fee_invoice() {
        firstPdf = billingPage().printInvoiceAndCapturePdf();
        attachRedactedPdfEvidence("Printed PDF (Claim #" + activeClaimId + ")", firstPdf);
    }

    @When("User prints the EHR Fee invoice a second time")
    public void user_prints_the_ehr_fee_invoice_a_second_time() {
        secondPdf = billingPage().printInvoiceAndCapturePdf();
        attachRedactedPdfEvidence("Printed PDF #2 (Claim #" + activeClaimId + ")", secondPdf);
    }

    @Then("the generated EHR Fee PDF should reflect discount {string}, final amount {string}, and balance due {string}")
    public void generated_ehr_fee_pdf_should_reflect_totals(
            String expectedDiscount, String expectedFinal, String expectedBalance) {
        Assert.assertNotNull(firstPdf, "PDF capture result was null for Claim #" + activeClaimId);
        Assert.assertTrue(firstPdf.isValidPdfHeader() && firstPdf.getByteLength() > 500,
                "Generated file is not a valid PDF for Claim #" + activeClaimId);

        String pdfText = firstPdf.getExtractedText();
        String expectedDiscountFragment = "Total Discount (EGP) " + expectedDiscount;
        String expectedFinalFragment = "Final Invoice Amount (EGP) " + expectedFinal;
        String expectedBalanceFragment = "Balance Due (EGP) " + expectedBalance;

        Assert.assertTrue(pdfText.contains(expectedDiscountFragment),
                "PDF discount mismatch on Claim #" + activeClaimId + ". Expected '" + expectedDiscountFragment
                        + "' in PDF, actual PDF financial section: " + extractFinancialTail(pdfText));
        Assert.assertTrue(pdfText.contains(expectedFinalFragment),
                "PDF final amount mismatch on Claim #" + activeClaimId + ". Expected '" + expectedFinalFragment
                        + "' in PDF, actual PDF financial section: " + extractFinancialTail(pdfText));
        Assert.assertTrue(pdfText.contains(expectedBalanceFragment),
                "PDF balance due mismatch on Claim #" + activeClaimId + ". Expected '" + expectedBalanceFragment
                        + "' in PDF, actual PDF financial section: " + extractFinancialTail(pdfText));
    }

    @Then("the generated EHR Fee PDF should match the active Claim ID, patient ID {string}, service {string}, and currency {string}")
    public void generated_ehr_fee_pdf_should_match_context(
            String rawPatientId, String serviceCode, String currency) {
        String expectedPid = resolveValue(rawPatientId);
        String pdfText = firstPdf.getExtractedText();
        Assert.assertTrue(pdfText.contains("Invoice No: " + activeClaimId),
                "PDF missing active Claim ID " + activeClaimId);
        Assert.assertTrue(pdfText.contains("Patient ID " + expectedPid),
                "PDF missing selected Patient ID " + expectedPid + " on Claim #" + activeClaimId);
        Assert.assertTrue(pdfText.contains(serviceCode) && pdfText.contains("EHR FEE"),
                "PDF missing service " + serviceCode + " / EHR FEE on Claim #" + activeClaimId);
        Assert.assertTrue(pdfText.contains(currency),
                "PDF missing currency " + currency + " on Claim #" + activeClaimId);
    }

    @Then("both printed EHR Fee PDFs should have identical totals and leave invoice UI unchanged at {string}")
    public void both_printed_pdfs_should_be_identical(String expectedUiFinal) {
        Assert.assertNotNull(firstPdf, "First PDF capture missing.");
        Assert.assertNotNull(secondPdf, "Second PDF capture missing.");
        Assert.assertEquals(extractFinancialTail(secondPdf.getExtractedText()),
                extractFinancialTail(firstPdf.getExtractedText()),
                "Repeated printing produced inconsistent financial totals for Claim #" + activeClaimId);
        Assert.assertEquals(billingPage().getFinalInvoiceAmount(), expectedUiFinal,
                "Repeated printing altered invoice UI final amount for Claim #" + activeClaimId);
        Assert.assertEquals(billingPage().getBalanceDue(), expectedUiFinal,
                "Repeated printing altered invoice UI balance due for Claim #" + activeClaimId);
    }

    // =========================================================================
    // REGRESSION & SESSION SECURITY
    // =========================================================================

    @When("User returns to Billing Details EHR Fee and creates an invoice for patient ID {string}")
    public void user_returns_to_ehr_fee_and_creates_invoice_for_second_patient(String rawPatientId) {
        String secondPid = resolveValue(rawPatientId);
        activeClaimId = createFreshInvoiceForPatient(secondPid);
    }

    @Then("EHR Fee Invoice Billing should belong strictly to patient ID {string} with no data leakage from {string}")
    public void ehr_fee_invoice_should_have_no_cross_patient_leakage(String rawSecondPid, String rawFirstPid) {
        String secondPid = resolveValue(rawSecondPid);
        String firstPid = resolveValue(rawFirstPid);
        String actualPid = billingPage().getPatientContextField("Patient ID");
        String maskedName = EhrFeeInvoiceBillingPage.maskPatientName(billingPage().getPatientContextField("Patient Name"));

        Assert.assertEquals(actualPid, secondPid,
                "Expected Patient ID " + secondPid + " (patient " + maskedName + ") on Claim #" + activeClaimId
                        + ", found " + actualPid);
        Assert.assertNotEquals(actualPid, firstPid,
                "Cross-patient data leakage: Patient ID " + firstPid + " appeared on Claim #" + activeClaimId);

        PdfCaptureResult secondPatientPdf = billingPage().printInvoiceAndCapturePdf();
        String pdfText = secondPatientPdf.getExtractedText();
        Assert.assertTrue(pdfText.contains("Patient ID " + secondPid),
                "PDF for Claim #" + activeClaimId + " missing Patient ID " + secondPid);
        Assert.assertFalse(pdfText.contains(firstPid),
                "Cross-patient PDF leakage: Patient ID " + firstPid + " found inside Claim #" + activeClaimId + " PDF.");
    }

    @When("User expires the active browser session on Invoice Billing")
    public void user_expires_active_browser_session() {
        JavascriptExecutor js = (JavascriptExecutor) driver;
        js.executeScript("window.localStorage.clear(); window.sessionStorage.clear();");
        driver.manage().deleteAllCookies();
    }

    @Then("refreshing EHR Fee Invoice Billing should enforce secure session re-authentication")
    public void refreshing_invoice_billing_should_enforce_reauth() {
        driver.navigate().refresh();
        WebDriverWait wait = new WebDriverWait(driver, WAIT_TIMEOUT);
        wait.until(ExpectedConditions.or(
                ExpectedConditions.urlContains("/login"),
                ExpectedConditions.visibilityOfElementLocated(By.id("loginNm"))));
        Assert.assertTrue(driver.getCurrentUrl().contains("/login")
                        || !driver.findElements(By.id("loginNm")).isEmpty(),
                "Expired session did not redirect to login on Invoice Billing refresh. URL: " + driver.getCurrentUrl());
    }

    // =========================================================================
    // HIPAA-SAFE HELPERS
    // =========================================================================

    private String extractFinancialTail(String pdfText) {
        int idx = pdfText.indexOf("Total Invoice Amount");
        return idx >= 0 ? pdfText.substring(idx) : pdfText;
    }

    private void attachRedactedPdfEvidence(String title, PdfCaptureResult pdf) {
        // Mask patient name in attached PDF snippet for HIPAA test hygiene
        String sanitized = pdf.getExtractedText()
                .replaceAll("Patient Name\\s+.*?\\s+DOB", "Patient Name [REDACTED] DOB");
        Allure.addAttachment(title,
                "Bytes: " + pdf.getByteLength()
                        + "\nContent-Type: " + pdf.getContentType()
                        + "\nOpened New Tab: " + pdf.isOpenedNewTab()
                        + "\nExtracted Text (PII Redacted):\n" + sanitized);
    }
}
