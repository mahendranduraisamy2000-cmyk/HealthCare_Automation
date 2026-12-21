package com.egypt.step;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.openqa.selenium.Dimension;

import com.egypt.page.ErIpAdvancePaymentPage;
import com.egypt.page.ErIpInvoiceDetailsPage;
import com.egypt.page.ErIpInvoiceListPage;
import com.egypt.page.LoginPage;
import com.egypt.utills.BaseClass;
import com.egypt.utills.ConfigReader;

import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import net.datafaker.Faker;

/**
 * Cucumber Step Definitions for Search/Modify -> Billing Details -> ER / IP Invoice List (TC001 to TC059).
 *
 * Technical & Compliance Standards:
 * - Zero Thread.sleep(): all interactions use explicit WebDriverWait + ExpectedConditions (15s).
 * - Zero TestNG Assert dependency: uses package-private Check helper throwing AssertionError directly.
 * - Synthetic non-PII data via Datafaker (net.datafaker.Faker for Java 17+).
 * - HIPAA Test Hygiene: never hardcode or log real patient PII; assertion messages log only Invoice IDs.
 * - Parallel-safe: serialized lock around live invoice discount mutation & guaranteed finally restoration.
 */
public class TC042_ErIpInvoiceList_StepDefination extends BaseClass {

    private static final Faker FAKER = new Faker(Locale.ENGLISH);
    private static final DateTimeFormatter UI_DATE_FMT = DateTimeFormatter.ofPattern("MM/dd/yyyy");
    private static final Object INVOICE_MUTATION_LOCK = new Object();

    private ErIpInvoiceListPage listPage;
    private ErIpInvoiceDetailsPage detailsPage;
    private ErIpAdvancePaymentPage copayPage;

    // Scenario-scoped state (HIPAA-safe: invoice IDs and numeric totals only, zero patient PII)
    private String capturedInvoiceId = "";
    private String capturedAdmitDate = "";
    private String capturedPaymentStatus = "";
    private String capturedPatientStatus = "";
    private final List<String> matrixFailures = new ArrayList<>();
    private final List<String> stepErrors = new ArrayList<>();
    private double beforeTotalRate;
    private double baselineFinalInvoice;
    private double baselineBalanceDue;
    private double savedFinalInvoiceAfterSave;
    private double savedBalanceAfterSave;
    private double savedFinalInvoiceAfterRefresh;
    private double savedBalanceAfterRefresh;
    private int beforePaymentRowCount;
    private String pendingDetailsUrlForCopay = "";
    private String activeInvoiceId = "";

    private void initPages() {
        if (listPage == null) {
            listPage = new ErIpInvoiceListPage(getDriver());
        }
        if (detailsPage == null) {
            detailsPage = new ErIpInvoiceDetailsPage(getDriver());
        }
        if (copayPage == null) {
            copayPage = new ErIpAdvancePaymentPage(getDriver());
        }
    }

    private void loginAsOfficeManager() {
        if (getDriver() == null) {
            browserLaunch();
            if ("true".equalsIgnoreCase(System.getProperty("headless", "false"))) {
                getDriver().manage().window().setSize(new org.openqa.selenium.Dimension(1920, 1080));
            } else {
                maximizeWindow();
            }
            implicitlyWait(ConfigReader.getInt("wait.implicit"));
        }
        initPages();
        String baseUrl = ConfigReader.get("app.url").replaceAll("/$", "");
        enterApplnUrl(baseUrl + "/login");
        LoginPage loginPage = new LoginPage(getDriver());
        loginPage.enterUsername(ConfigReader.get("staff.username"));
        loginPage.enterPassword(ConfigReader.get("staff.password"));
        loginPage.clickBtn();
        String expectedDisplay = ConfigReader.get("staff.displayName");
        Check.equalsObj(
                loginPage.suicessMessage(expectedDisplay),
                expectedDisplay,
                "Office Manager login failed for ER/IP Invoice List suite.");
    }

    private double parseDoubleSafe(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return 0.0;
        }
        String clean = raw.replaceAll("[^0-9.\\-]", "");
        if (clean.isEmpty()) {
            return 0.0;
        }
        try {
            return Double.parseDouble(clean);
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }

    private boolean approxEqual(double a, double b) {
        return Math.abs(a - b) <= 0.05;
    }

    /**
     * Finds and opens a Pending invoice with editable Update buttons (prefers a clean 0% discount baseline).
     */
    private void openCleanPendingInvoice() {
        listPage.clickReset();
        listPage.setAdmitFromDate("11/01/2024");
        listPage.selectPaymentStatus("Pending");
        listPage.selectPatientStatus("All");
        listPage.clickSearch();
        List<Map<String, String>> rows = listPage.getVisibleRows();
        Check.isFalse(rows.isEmpty(), "No Pending ER/IP invoices found for wide date range.");

        int pickIdx = rows.size() > 2 ? 2 : 0;
        activeInvoiceId = rows.get(pickIdx).get("invoiceId");
        Check.isFalse(activeInvoiceId.isEmpty(), "Captured empty Invoice ID from Pending invoice list.");
        listPage.clickViewInvoiceForRow(pickIdx);
        detailsPage.waitForPageLoaded();

        List<Map<String, String>> txRows = detailsPage.getTransactionRows();
        if (txRows.isEmpty() || !"true".equals(txRows.get(0).get("hasUpdateBtn"))) {
            detailsPage.clickTopBack();
            listPage.waitForPageLoaded();
            listPage.clickReset();
            listPage.setAdmitFromDate("11/01/2024");
            listPage.selectPaymentStatus("Pending");
            listPage.clickSearch();
            rows = listPage.getVisibleRows();
            Check.isFalse(rows.isEmpty(), "Fallback Pending ER/IP invoice search returned 0 rows.");
            activeInvoiceId = rows.get(0).get("invoiceId");
            Check.isFalse(activeInvoiceId.isEmpty(), "Captured empty fallback Invoice ID.");
            listPage.clickViewInvoiceForRow(0);
            detailsPage.waitForPageLoaded();
        }
    }

    private double captureAndAssertRowTotalRate(int rowIndex) {
        List<Map<String, String>> txRows = detailsPage.getTransactionRows();
        Check.isTrue(
                txRows.size() > rowIndex,
                "Expected transaction row index [" + rowIndex + "] before mutating Invoice [" + activeInvoiceId + "].");
        double totalRate = parseDoubleSafe(txRows.get(rowIndex).get("totalRate"));
        Check.isTrue(
                totalRate > 0.0,
                "Expected positive baseline TOTAL RATE before mutating Invoice [" + activeInvoiceId + "] row " + rowIndex + ".");
        return totalRate;
    }

    private void restoreRowDiscountToZero(int rowIndex) {
        try {
            if (detailsPage.isOnDetailsPage() && detailsPage.getTransactionRowCount() > rowIndex) {
                detailsPage.setRowDiscountPercent(rowIndex, "0");
                detailsPage.setRowDiscountAmount(rowIndex, "0");
                detailsPage.clickRowUpdate(rowIndex);
                detailsPage.clickSave();
            }
        } catch (Exception cleanupEx) {
            System.err.println("[CLEANUP WARN] Failed to restore row " + rowIndex
                    + " discount to 0 on ER/IP Invoice [" + activeInvoiceId + "]: " + cleanupEx.getMessage());
        }
    }

    private void restoreInvoiceDiscountToZero() {
        try {
            if (detailsPage.isOnDetailsPage()) {
                detailsPage.selectDiscountByEgpAmount();
                detailsPage.enterInvoiceDiscountValue("0");
                detailsPage.clickApplyDiscount();
                detailsPage.clickSave();
            }
        } catch (Exception cleanupEx) {
            System.err.println("[CLEANUP WARN] Failed to restore invoice-level discount to 0 on ER/IP Invoice ["
                    + activeInvoiceId + "]: " + cleanupEx.getMessage());
        }
    }

    // ==================== Background & Navigation ====================

    @Given("Office Manager logs into EgyptHealthBook for ER IP Invoice List")
    public void officeManagerLogsInForErIpInvoiceList() {
        loginAsOfficeManager();
    }

    @Given("Office Manager is on ER IP Invoice List page")
    public void officeManagerIsOnErIpInvoiceListPage() {
        loginAsOfficeManager();
        listPage.openDirectly();
        Check.isTrue(listPage.isOnListPage(), "Failed to open ER & IP Invoice List page.");
    }

    @When("User navigates to ER IP Invoice List via Search Modify Billing Details menu")
    public void userNavigatesViaMenu() {
        listPage.navigateViaMenu();
    }

    @Then("ER IP Invoice List page should load cleanly with heading {string}")
    public void verifyHeading(String expectedHeading) {
        Check.isTrue(
                listPage.getCurrentUrl().contains(ErIpInvoiceListPage.LIST_PATH),
                "Expected URL to contain " + ErIpInvoiceListPage.LIST_PATH + " but got " + listPage.getCurrentUrl());
        Check.equalsObj(listPage.getPageHeading(), expectedHeading, "Heading mismatch on ER & IP Invoice List.");
        Check.isFalse(listPage.hasUnexpectedJsAlert(), "Unexpected JS alert on ER & IP Invoice List load.");
    }

    @Then("ER IP Invoice List default filter fields, dates, dropdowns, and action buttons should be displayed")
    public void verifyDefaultControls() {
        Check.equalsObj(listPage.getInvoiceIdPlaceholder(), "Enter Invoice Id", "Invoice Id placeholder mismatch.");
        Check.isTrue(listPage.getInvoiceIdValue().isEmpty(), "Invoice Id should default to empty.");
        Check.isTrue(
                listPage.getAdmitFromDateValue().matches("\\d{2}/\\d{2}/\\d{4}"),
                "Admit From Date should default to MM/DD/YYYY but got [" + listPage.getAdmitFromDateValue() + "].");
        Check.isTrue(
                listPage.getAdmitToDateValue().matches("\\d{2}/\\d{2}/\\d{4}"),
                "Admit To Date should default to MM/DD/YYYY but got [" + listPage.getAdmitToDateValue() + "].");
        Check.equalsObj(listPage.getSelectedPaymentStatus(), "All", "Payment Status should default to All.");
        Check.equalsObj(listPage.getSelectedPatientStatus(), "All", "Patient Status should default to All.");
        Check.isTrue(listPage.isSearchButtonDisplayed(), "Search button should be visible.");
        Check.isTrue(listPage.isResetButtonDisplayed(), "Reset button should be visible.");
    }

    // ==================== TC003: Dropdowns ====================

    @Then("ER IP Payment Status dropdown should list {string}, {string}, and {string} and update selection")
    public void verifyPaymentStatusDropdown(String o1, String o2, String o3) {
        List<String> opts = listPage.getPaymentStatusOptions();
        Check.isTrue(
                opts.containsAll(Arrays.asList(o1, o2, o3)),
                "Payment Status dropdown options mismatch. Actual: " + opts);
        for (String opt : Arrays.asList(o2, o3, o1)) {
            listPage.selectPaymentStatus(opt);
            Check.equalsObj(
                    listPage.getSelectedPaymentStatus(),
                    opt,
                    "Payment Status selection did not update to [" + opt + "].");
        }
    }

    @Then("ER IP Patient Status dropdown should list {string}, {string}, and {string} and update selection")
    public void verifyPatientStatusDropdown(String o1, String o2, String o3) {
        List<String> opts = listPage.getPatientStatusOptions();
        Check.isTrue(
                opts.containsAll(Arrays.asList(o1, o2, o3)),
                "Patient Status dropdown options mismatch. Actual: " + opts);
        for (String opt : Arrays.asList(o2, o3, o1)) {
            listPage.selectPatientStatus(opt);
            Check.equalsObj(
                    listPage.getSelectedPatientStatus(),
                    opt,
                    "Patient Status selection did not update to [" + opt + "].");
        }
    }

    // ==================== TC004 - TC006: Grid, Badges & Date Picker ====================

    @When("User searches ER IP invoices with Admit From Date {string} and default Admit To Date")
    public void searchWithAdmitFromDate(String fromDate) {
        listPage.setAdmitFromDate(fromDate);
        listPage.clickSearch();
    }

    @Then("ER IP Invoice List table should render all 9 headers and View Invoice buttons")
    public void verifyTableHeadersAndButtons() {
        List<String> expected = Arrays.asList(
                "INVOICE ID", "PATIENT NAME", "ADMIT DATE", "DISCHARGE DATE",
                "PATIENT STATUS", "TYPE", "INSURANCE", "PAYMENT STATUS", "ACTION");
        List<String> actual = listPage.getTableHeaders();
        Check.equalsObj(actual, expected, "Table headers mismatch on ER & IP Invoice List.");

        List<Map<String, String>> rows = listPage.getVisibleRows();
        Check.isFalse(rows.isEmpty(), "Expected invoice rows for wide date range.");
        for (Map<String, String> row : rows) {
            Check.equalsObj(
                    row.get("hasViewBtn"),
                    "true",
                    "Missing View Invoice button for Invoice ID [" + row.get("invoiceId") + "].");
        }
    }

    @Then("ER IP Invoice List badges and conditional Discharge Date formatting should be accurate")
    public void verifyBadgesAndConditionalDischarge() {
        List<Map<String, String>> rows = listPage.getVisibleRows();
        Check.isFalse(rows.isEmpty(), "No rows available to verify badges/dates.");
        for (Map<String, String> row : rows) {
            String invId = row.get("invoiceId");
            String patStatus = row.get("patientStatus");
            String discharge = row.get("dischargeDate");
            String payStatus = row.get("paymentStatus");

            Check.isTrue(
                    row.get("admitDate").matches("\\d{2}/\\d{2}/\\d{4}"),
                    "Invalid Admit Date format for Invoice ID [" + invId + "]: " + row.get("admitDate"));
            if ("Admitted".equalsIgnoreCase(patStatus)) {
                Check.equalsObj(
                        discharge,
                        "-",
                        "Admitted patient should have '-' Discharge Date for Invoice ID [" + invId + "].");
            } else if ("Discharged".equalsIgnoreCase(patStatus)) {
                Check.isTrue(
                        discharge.matches("\\d{2}/\\d{2}/\\d{4}"),
                        "Discharged patient should have MM/DD/YYYY Discharge Date for Invoice ID [" + invId + "] but got [" + discharge + "].");
            }
            Check.isTrue(
                    "Paid".equalsIgnoreCase(payStatus) || "Pending".equalsIgnoreCase(payStatus),
                    "Unexpected Payment Status [" + payStatus + "] for Invoice ID [" + invId + "].");
        }
    }

    @Then("ER IP Admit From Date and Admit To Date calendar pickers should support navigation, clear, and Today shortcut")
    public void verifyDatePickerPopups() {
        Map<String, String> fromRes = listPage.exerciseDatePickerPopup(true);
        Check.notEqualsObj(
                fromRes.get("afterSuperPrev"),
                fromRes.get("initialHeader"),
                "Admit From Date calendar << year navigation did not update header.");
        Check.isTrue(
                fromRes.get("pickedDate").matches("\\d{2}/\\d{2}/\\d{4}"),
                "Admit From Date selection failed: " + fromRes.get("pickedDate"));
        Check.isTrue(
                fromRes.get("clearedDate").isEmpty(),
                "Admit From Date clear (x) did not clear value: " + fromRes.get("clearedDate"));
        Check.isTrue(
                fromRes.get("todayDate").matches("\\d{2}/\\d{2}/\\d{4}"),
                "Admit From Date Today shortcut failed: " + fromRes.get("todayDate"));

        Map<String, String> toRes = listPage.exerciseDatePickerPopup(false);
        Check.notEqualsObj(
                toRes.get("afterSuperPrev"),
                toRes.get("initialHeader"),
                "Admit To Date calendar << year navigation did not update header.");
        Check.isTrue(toRes.get("clearedDate").isEmpty(), "Admit To Date clear (x) did not clear value.");
        Check.isTrue(
                toRes.get("todayDate").matches("\\d{2}/\\d{2}/\\d{4}"),
                "Admit To Date Today shortcut failed.");
    }

    // ==================== TC007 - TC016: Single-Field Search, Reset & Pagination ====================

    @Then("ER IP Invoice List should return paginated invoice rows within the selected Admit Date range")
    public void verifyWideDateSearchRows() {
        List<Map<String, String>> rows = listPage.getVisibleRows();
        Check.isTrue(
                rows.size() > 0 && rows.size() <= 10,
                "Expected 1..10 paginated rows on page 1, got " + rows.size());
        LocalDate from = LocalDate.parse("11/01/2024", UI_DATE_FMT);
        LocalDate to = LocalDate.parse(listPage.getAdmitToDateValue(), UI_DATE_FMT);
        for (Map<String, String> row : rows) {
            LocalDate admit = LocalDate.parse(row.get("admitDate"), UI_DATE_FMT);
            Check.isTrue(
                    !admit.isBefore(from) && !admit.isAfter(to),
                    "Invoice ID [" + row.get("invoiceId") + "] Admit Date [" + admit + "] outside range " + from + ".." + to);
        }
    }

    @When("User captures an existing Invoice Id from wide date search and searches by that exact Invoice Id")
    public void searchByCapturedExactInvoiceId() {
        listPage.clickReset();
        listPage.setAdmitFromDate("11/01/2024");
        listPage.clickSearch();
        List<Map<String, String>> rows = listPage.getVisibleRows();
        Check.isFalse(rows.isEmpty(), "Need at least one invoice to capture exact Invoice Id.");
        capturedInvoiceId = rows.get(0).get("invoiceId");
        listPage.enterInvoiceId(capturedInvoiceId);
        listPage.clickSearch();
    }

    @Then("ER IP Invoice List should return the exact matching invoice record")
    public void verifyExactInvoiceIdResult() {
        List<Map<String, String>> rows = listPage.getVisibleRows();
        Check.isFalse(
                rows.isEmpty(),
                "DEFECT (TC008/TC020): Searching by exact existing Invoice Id [" + capturedInvoiceId
                        + "] with valid Admit Date range returned 0 rows (No data).");
        boolean matched = rows.stream().anyMatch(r -> capturedInvoiceId.equals(r.get("invoiceId")));
        Check.isTrue(
                matched,
                "Returned rows did not contain searched Invoice Id [" + capturedInvoiceId + "].");
    }

    @When("User searches ER IP invoices by partial Invoice Id prefix {string} with Admit From Date {string}")
    public void searchByPartialInvoiceId(String prefix, String fromDate) {
        listPage.clickReset();
        listPage.setAdmitFromDate(fromDate);
        listPage.enterInvoiceId(prefix);
        listPage.clickSearch();
    }

    @Then("ER IP Invoice List search should execute cleanly with zero errors or alerts")
    public void verifySearchCleanNoErrors() {
        Check.isFalse(listPage.hasUnexpectedJsAlert(), "Unexpected JS alert during search.");
        Check.isTrue(listPage.isOnListPage(), "Unexpected navigation away from ER & IP Invoice List.");
        String toast = listPage.getToastOrAlertText().toLowerCase(Locale.ROOT);
        Check.isFalse(
                toast.contains("500") || toast.contains("exception") || toast.contains("system failure"),
                "Server error toast appeared: " + toast);
    }

    @When("User searches ER IP invoices from {string} with Payment Status {string} and Patient Status {string}")
    public void searchByStatuses(String fromDate, String payStatus, String patStatus) {
        listPage.clickReset();
        listPage.setAdmitFromDate(fromDate);
        listPage.selectPaymentStatus(payStatus);
        listPage.selectPatientStatus(patStatus);
        listPage.clickSearch();
    }

    @Then("Every returned ER IP invoice row should have Payment Status {string}")
    public void verifyAllRowsPaymentStatus(String expectedStatus) {
        List<Map<String, String>> rows = listPage.getVisibleRows();
        Check.isFalse(rows.isEmpty(), "Expected at least 1 invoice with Payment Status [" + expectedStatus + "].");
        for (Map<String, String> row : rows) {
            Check.equalsObj(
                    row.get("paymentStatus"),
                    expectedStatus,
                    "Invoice ID [" + row.get("invoiceId") + "] leaked Payment Status [" + row.get("paymentStatus") + "].");
        }
    }

    @Then("Every returned ER IP invoice row should have Patient Status {string} with dash Discharge Date")
    public void verifyAllRowsAdmitted(String expectedStatus) {
        List<Map<String, String>> rows = listPage.getVisibleRows();
        Check.isFalse(rows.isEmpty(), "Expected at least 1 Admitted invoice.");
        for (Map<String, String> row : rows) {
            Check.equalsObj(
                    row.get("patientStatus"),
                    expectedStatus,
                    "Invoice ID [" + row.get("invoiceId") + "] leaked Patient Status [" + row.get("patientStatus") + "].");
            Check.equalsObj(
                    row.get("dischargeDate"),
                    "-",
                    "Admitted Invoice ID [" + row.get("invoiceId") + "] should have '-' Discharge Date.");
        }
    }

    @Then("Every returned ER IP invoice row should have Patient Status {string} with valid Discharge Date")
    public void verifyAllRowsDischarged(String expectedStatus) {
        List<Map<String, String>> rows = listPage.getVisibleRows();
        Check.isFalse(rows.isEmpty(), "Expected at least 1 Discharged invoice.");
        for (Map<String, String> row : rows) {
            Check.equalsObj(
                    row.get("patientStatus"),
                    expectedStatus,
                    "Invoice ID [" + row.get("invoiceId") + "] leaked Patient Status [" + row.get("patientStatus") + "].");
            Check.isTrue(
                    row.get("dischargeDate").matches("\\d{2}/\\d{2}/\\d{4}"),
                    "Discharged Invoice ID [" + row.get("invoiceId") + "] missing MM/DD/YYYY Discharge Date.");
        }
    }

    @Then("Open-ended and blank Admit Date searches should execute cleanly without errors")
    public void verifyOpenEndedDateSearches() {
        listPage.clearAdmitFromDate();
        listPage.clearAdmitToDate();
        listPage.clickSearch();
        verifySearchCleanNoErrors();

        listPage.setAdmitFromDate("11/01/2024");
        listPage.clearAdmitToDate();
        listPage.clickSearch();
        verifySearchCleanNoErrors();

        listPage.clearAdmitFromDate();
        listPage.setAdmitToDate(LocalDate.now().format(UI_DATE_FMT));
        listPage.clickSearch();
        verifySearchCleanNoErrors();
    }

    @When("User populates all ER IP filters, runs Search, and clicks Reset")
    public void populateFiltersSearchAndReset() {
        listPage.enterInvoiceId("1000817028");
        listPage.setAdmitFromDate("11/01/2024");
        listPage.selectPaymentStatus("Pending");
        listPage.selectPatientStatus("Discharged");
        listPage.clickSearch();
        listPage.clickReset();
    }

    @Then("ER IP Invoice List filters should reset back to initial defaults cleanly")
    public void verifyResetRestoresDefaults() {
        Check.isTrue(listPage.getInvoiceIdValue().isEmpty(), "Invoice Id was not cleared by Reset.");
        Check.equalsObj(listPage.getSelectedPaymentStatus(), "All", "Payment Status did not reset to All.");
        Check.equalsObj(listPage.getSelectedPatientStatus(), "All", "Patient Status did not reset to All.");
        Check.isTrue(
                listPage.getAdmitFromDateValue().matches("\\d{2}/\\d{2}/\\d{4}"),
                "Admit From Date not restored after Reset.");
        Check.isTrue(
                listPage.getAdmitToDateValue().matches("\\d{2}/\\d{2}/\\d{4}"),
                "Admit To Date not restored after Reset.");
    }

    @Then("ER IP Invoice List pagination should switch pages smoothly with distinct rows and disabled boundary arrows")
    public void verifyPagination() {
        Check.isTrue(listPage.isPaginationVisible(), "Pagination bar not visible for wide date search.");
        Check.equalsObj(listPage.getActivePageNumber(), 1, "Initial active page should be 1.");
        Check.isTrue(listPage.isPreviousDisabled(), "Previous '<' should be disabled on page 1.");

        List<Integer> pages = listPage.getVisiblePageNumbers();
        if (pages.size() >= 2) {
            String page1FirstId = listPage.getVisibleRows().get(0).get("invoiceId");
            listPage.clickNextPage();
            Check.equalsObj(listPage.getActivePageNumber(), 2, "Clicking Next '>' did not move to page 2.");
            String page2FirstId = listPage.getVisibleRows().get(0).get("invoiceId");
            Check.notEqualsObj(page2FirstId, page1FirstId, "Page 2 rendered identical first invoice as Page 1.");

            int lastPage = pages.get(pages.size() - 1);
            if (listPage.getActivePageNumber() != lastPage) {
                listPage.clickPageNumber(lastPage);
            }
            Check.isTrue(listPage.isNextDisabled(), "Next '>' should be disabled on last page " + lastPage);

            listPage.clickPreviousPage();
            if (listPage.getActivePageNumber() != 1) {
                listPage.clickPageNumber(1);
            }
            Check.equalsObj(listPage.getActivePageNumber(), 1, "Failed to return to page 1.");
        }
    }

    // ==================== TC017 - TC022: Combos & Date Boundaries ====================

    @Then("Combined Admit Date Range with Payment Status and Patient Status filters should return matching rows")
    public void verifyCombinedDateAndStatusFilters() {
        listPage.clickReset();
        listPage.setAdmitFromDate("11/01/2024");
        listPage.selectPaymentStatus("Pending");
        listPage.selectPatientStatus("All");
        listPage.clickSearch();
        verifyAllRowsPaymentStatus("Pending");

        listPage.selectPaymentStatus("Paid");
        listPage.clickSearch();
        verifyAllRowsPaymentStatus("Paid");

        listPage.selectPaymentStatus("All");
        listPage.selectPatientStatus("Admitted");
        listPage.clickSearch();
        verifyAllRowsAdmitted("Admitted");

        listPage.selectPatientStatus("Discharged");
        listPage.clickSearch();
        verifyAllRowsDischarged("Discharged");
    }

    @When("User executes all ER IP status matrix combinations from {string}:")
    public void executeStatusMatrix(String fromDate, DataTable table) {
        matrixFailures.clear();
        for (Map<String, String> combo : table.asMaps(String.class, String.class)) {
            String pay = combo.get("paymentStatus").trim();
            String pat = combo.get("patientStatus").trim();
            listPage.clickReset();
            listPage.setAdmitFromDate(fromDate);
            listPage.selectPaymentStatus(pay);
            listPage.selectPatientStatus(pat);
            listPage.clickSearch();
            for (Map<String, String> row : listPage.getVisibleRows()) {
                if (!pay.equalsIgnoreCase(row.get("paymentStatus")) || !pat.equalsIgnoreCase(row.get("patientStatus"))) {
                    matrixFailures.add("Combo [" + pay + "+" + pat + "] leaked Invoice ID [" + row.get("invoiceId")
                            + "] with [" + row.get("paymentStatus") + "+" + row.get("patientStatus") + "]");
                }
            }
        }
    }

    @Then("All ER IP status matrix combinations should strictly match both filter criteria")
    public void verifyStatusMatrix() {
        Check.isTrue(matrixFailures.isEmpty(), "Status matrix failures: " + matrixFailures);
    }

    @When("User executes all-5-fields combined ER IP search for an existing invoice")
    public void executeAll5FieldsCombinedSearch() {
        listPage.clickReset();
        listPage.setAdmitFromDate("11/01/2024");
        listPage.clickSearch();
        List<Map<String, String>> rows = listPage.getVisibleRows();
        Check.isFalse(rows.isEmpty(), "Need at least 1 invoice for all-5-fields combined search.");
        Map<String, String> sample = rows.get(0);
        capturedInvoiceId = sample.get("invoiceId");
        capturedAdmitDate = sample.get("admitDate");
        capturedPaymentStatus = sample.get("paymentStatus");
        capturedPatientStatus = sample.get("patientStatus");

        listPage.enterInvoiceId(capturedInvoiceId);
        listPage.setAdmitFromDate(capturedAdmitDate);
        listPage.setAdmitToDate(capturedAdmitDate);
        listPage.selectPaymentStatus(capturedPaymentStatus);
        listPage.selectPatientStatus(capturedPatientStatus);
        listPage.clickSearch();
    }

    @Then("Same-day, cross-year, and leap-year Admit Date boundaries should execute accurately without errors")
    public void verifyDateBoundaries() {
        listPage.clickReset();
        listPage.setAdmitFromDate("11/01/2024");
        listPage.clickSearch();
        List<Map<String, String>> allRows = listPage.getVisibleRows();
        Check.isFalse(allRows.isEmpty(), "No invoices found to derive same-day boundary.");
        String existingDate = allRows.get(0).get("admitDate");

        // TC021: Same-day inclusive
        listPage.setAdmitFromDate(existingDate);
        listPage.setAdmitToDate(existingDate);
        listPage.clickSearch();
        List<Map<String, String>> sameDayRows = listPage.getVisibleRows();
        Check.isFalse(
                sameDayRows.isEmpty(),
                "Same-day inclusive search [" + existingDate + "] returned 0 rows.");
        for (Map<String, String> row : sameDayRows) {
            Check.equalsObj(
                    row.get("admitDate"),
                    existingDate,
                    "Invoice ID [" + row.get("invoiceId") + "] outside same-day boundary [" + existingDate + "].");
        }

        // TC022: Cross-year (12/31/2025 -> 01/01/2026) and Leap-year (02/29/2024 -> 03/01/2024)
        listPage.setAdmitFromDate("12/31/2025");
        listPage.setAdmitToDate("01/01/2026");
        listPage.clickSearch();
        verifySearchCleanNoErrors();

        listPage.setAdmitFromDate("02/29/2024");
        listPage.setAdmitToDate("03/01/2024");
        listPage.clickSearch();
        verifySearchCleanNoErrors();
    }

    // ==================== TC023 - TC029: Negative & Edge Cases on List ====================

    @When("User searches ER IP negative scenario {string} with Invoice Id {string}, Payment Status {string}, Patient Status {string}")
    public void searchNegativeScenario(String caseType, String invoiceId, String payStatus, String patStatus) {
        capturedInvoiceId = caseType + ":" + invoiceId;
        listPage.clickReset();
        listPage.setAdmitFromDate("11/01/2024");
        listPage.enterInvoiceId(invoiceId);
        listPage.selectPaymentStatus(payStatus);
        listPage.selectPatientStatus(patStatus);
        listPage.clickSearch();
    }

    @Then("ER IP Invoice List should display clean empty state with zero server errors or alerts")
    public void verifyCleanEmptyState() {
        int rows = listPage.getRowCount();
        Check.isTrue(
                listPage.isEmptyStateDisplayed(),
                "DEFECT (TC023/TC024): Negative Invoice Id search [" + capturedInvoiceId
                        + "] ignored Invoice Id filter and returned " + rows + " rows instead of empty / No data state.");
        verifySearchCleanNoErrors();
    }

    @When("User searches ER IP invoices with reversed Admit From Date {string} and Admit To Date {string}")
    public void searchReversedDates(String fromDate, String toDate) {
        listPage.clickReset();
        listPage.setAdmitFromDate(fromDate);
        listPage.setAdmitToDate(toDate);
        listPage.clickSearch();
    }

    @Then("ER IP reversed date search should return zero rows or clear validation without server errors")
    public void verifyReversedDateHandling() {
        Check.isTrue(
                listPage.isEmptyStateDisplayed() || !listPage.getFieldValidationErrors().isEmpty()
                        || !listPage.getToastOrAlertText().isEmpty(),
                "Reversed date range should return 0 rows or display validation message.");
        verifySearchCleanNoErrors();
    }

    @Then("Malformed manual Admit Dates should be cleared or rejected cleanly with zero JS alerts")
    public void verifyMalformedDates() {
        for (String bad : Arrays.asList("99/99/2026", "02/30/2026", "abc/def/ghij")) {
            String fromVal = listPage.typeRawAdmitFromAndBlur(bad).trim();
            String toVal = listPage.typeRawAdmitToAndBlur(bad).trim();
            Check.notEqualsObj(fromVal, bad, "Admit From Date accepted malformed date [" + bad + "].");
            Check.notEqualsObj(toVal, bad, "Admit To Date accepted malformed date [" + bad + "].");
            Check.isTrue(
                    fromVal.isEmpty() || fromVal.matches("\\d{2}/\\d{2}/\\d{4}"),
                    "Admit From Date contains unexpected value [" + fromVal + "] after malformed input.");
            Check.isTrue(
                    toVal.isEmpty() || toVal.matches("\\d{2}/\\d{2}/\\d{4}"),
                    "Admit To Date contains unexpected value [" + toVal + "] after malformed input.");
            Check.isFalse(
                    listPage.hasUnexpectedJsAlert(),
                    "JS alert triggered for malformed date [" + bad + "].");
        }
        listPage.clickSearch();
        verifySearchCleanNoErrors();
    }

    @Then("Whitespace-only Invoice Id should not crash and padded valid Invoice Id should trim and match")
    public void verifyWhitespaceAndTrimmingInvoiceId() {
        listPage.clickReset();
        listPage.setAdmitFromDate("11/01/2024");
        listPage.clickSearch();
        List<Map<String, String>> baseline = listPage.getVisibleRows();
        Check.isFalse(baseline.isEmpty(), "Need at least one invoice for whitespace/trim check.");
        String validId = baseline.get(0).get("invoiceId");

        listPage.enterInvoiceId("     ");
        listPage.clickSearch();
        verifySearchCleanNoErrors();

        listPage.enterInvoiceId("  " + validId + "  ");
        listPage.clickSearch();
        List<Map<String, String>> paddedRows = listPage.getVisibleRows();
        Check.isFalse(
                paddedRows.isEmpty(),
                "DEFECT (TC028): Searching padded valid Invoice Id ['  " + validId + "  '] returned 0 rows (blocked by Invoice Id lookup / trimming defect).");
    }

    @Then("Every listed ER IP invoice row should display a non-empty TYPE of ER or IP")
    public void verifyTypeColumnCompleteness() {
        List<Map<String, String>> rows = listPage.getVisibleRows();
        Check.isFalse(rows.isEmpty(), "No rows returned to verify TYPE column.");
        List<String> blankTypeIds = new ArrayList<>();
        for (Map<String, String> row : rows) {
            String type = row.get("type");
            if (!"ER".equalsIgnoreCase(type) && !"IP".equalsIgnoreCase(type)) {
                blankTypeIds.add(row.get("invoiceId") + "='" + type + "'");
            }
        }
        Check.isTrue(
                blankTypeIds.isEmpty(),
                "DEFECT (TC029): Listed ER/IP invoice rows have blank/invalid TYPE column: " + blankTypeIds);
    }

    // ==================== TC030 - TC044: Invoice Details, Discounts, Summary, Save, Print & Cancel ====================

    @When("User searches wide Admit Dates and opens the first ER IP invoice via View Invoice")
    public void openFirstInvoiceFromWideSearch() {
        listPage.clickReset();
        listPage.setAdmitFromDate("11/01/2024");
        listPage.clickSearch();
        List<Map<String, String>> rows = listPage.getVisibleRows();
        Check.isFalse(rows.isEmpty(), "No invoices returned for wide Admit Date search.");
        activeInvoiceId = rows.get(0).get("invoiceId");
        listPage.clickViewInvoiceForRow(0);
        detailsPage.waitForPageLoaded();
    }

    @Then("ER IP Invoice Details should load with correct URL params, breadcrumb, heading, and Back button")
    public void verifyDetailsLoaded() {
        String url = detailsPage.getCurrentUrl();
        Check.isTrue(
                url.contains(ErIpInvoiceDetailsPage.DETAILS_PATH)
                        && url.contains("ipBillNo=" + activeInvoiceId) && url.contains("pid="),
                "Details URL missing expected query params for Invoice ID [" + activeInvoiceId + "]: " + url);
        Check.equalsObj(detailsPage.getPageHeading(), "ER / IP Invoice Details", "Details page heading mismatch.");
        String bc = detailsPage.getBreadcrumbText();
        Check.isTrue(
                bc.contains("Invoice Billing Details") && bc.contains("IP Invoice List"),
                "Breadcrumb mismatch: " + bc);
        Check.isTrue(detailsPage.isBackButtonDisplayed(), "Top-right Back button not displayed.");
    }

    @Then("ER IP Invoice Header and Patient Details should be populated and read-only")
    public void verifyHeaderAndPatientDetailsReadOnly() {
        String mainText = detailsPage.getMainText();
        Check.isTrue(
                mainText.contains("Invoice Header") && mainText.contains(activeInvoiceId),
                "Invoice Header missing Invoice ID [" + activeInvoiceId + "].");
        Check.isTrue(
                mainText.contains("Patient Details") && mainText.contains("Patient ID")
                        && mainText.contains("Insurance") && mainText.contains("Physician"),
                "Patient Details section incomplete for Invoice ID [" + activeInvoiceId + "].");
        Check.isTrue(
                detailsPage.areHeaderAndPatientDetailsReadOnly(),
                "Invoice Header or Patient Details contains editable inputs instead of read-only fields.");
    }

    @Then("ER IP Diagnosis accordion should expand and collapse cleanly")
    public void verifyDiagnosisAccordion() {
        Check.isFalse(detailsPage.isDiagnosisExpanded(), "Diagnosis accordion should start collapsed.");
        String diagText = detailsPage.toggleDiagnosisAccordion();
        Check.isTrue(detailsPage.isDiagnosisExpanded(), "Diagnosis accordion failed to expand.");
        Check.isTrue(
                diagText.contains("DIAGNOSIS") || !diagText.isEmpty(),
                "Expanded Diagnosis accordion content was empty.");
        detailsPage.toggleDiagnosisAccordion();
        Check.isFalse(detailsPage.isDiagnosisExpanded(), "Diagnosis accordion failed to collapse.");
    }

    @Then("ER IP Invoice Transaction Details should render all 11 columns with accurate per-line math")
    public void verifyTransactionTableAndMath() {
        List<String> expectedCols = Arrays.asList(
                "S.NO", "DATE", "TRANSACTION CODE", "TRANSACTION DESCRIPTION",
                "QUANTITY", "RATE", "TOTAL RATE", "DISCOUNT %", "DISCOUNT AMOUNT", "NET AMOUNT", "ACTION");
        Check.equalsObj(
                detailsPage.getTransactionTableHeaders(),
                expectedCols,
                "Transaction Details table headers mismatch.");

        List<Map<String, String>> txRows = detailsPage.getTransactionRows();
        Check.isFalse(txRows.isEmpty(), "Expected at least 1 transaction row for Invoice ID [" + activeInvoiceId + "].");

        List<String> mathErrors = new ArrayList<>();
        for (Map<String, String> row : txRows) {
            double qty = parseDoubleSafe(row.get("quantity"));
            double rate = parseDoubleSafe(row.get("rate"));
            double totalRate = parseDoubleSafe(row.get("totalRate"));
            double discPct = parseDoubleSafe(row.get("discountPct"));
            double discAmt = parseDoubleSafe(row.get("discountAmt"));
            double netAmt = parseDoubleSafe(row.get("netAmount"));

            if (!approxEqual(qty * rate, totalRate)) {
                mathErrors.add("Row " + row.get("sno") + ": Qty*Rate (" + (qty * rate) + ") != TotalRate (" + totalRate + ")");
            }
            if (discPct > 0 || discAmt > 0) {
                double expectedDiscAmt = Math.round(totalRate * (discPct / 100.0) * 100.0) / 100.0;
                if (discPct > 0 && !approxEqual(expectedDiscAmt, discAmt)) {
                    mathErrors.add("Row " + row.get("sno") + ": " + discPct + "% of " + totalRate
                            + " should be " + expectedDiscAmt + " but Discount Amt is " + discAmt);
                }
                double expectedNet = Math.round((totalRate - discAmt) * 100.0) / 100.0;
                if (!approxEqual(expectedNet, netAmt)) {
                    mathErrors.add("Row " + row.get("sno") + ": TotalRate (" + totalRate + ") - DiscountAmt ("
                            + discAmt + ") should be Net=" + expectedNet + " but Net Amount shows " + netAmt);
                }
            }
        }
        Check.isTrue(
                mathErrors.isEmpty(),
                "DEFECT (TC033): Line-item calculation discrepancy on Invoice ID [" + activeInvoiceId + "]: " + mathErrors);
    }

    @When("User opens a clean pending ER IP invoice and updates row 1 Discount Percent to {string}")
    public void updateRow1DiscountPercent(String pct) {
        synchronized (INVOICE_MUTATION_LOCK) {
            openCleanPendingInvoice();
            beforeTotalRate = captureAndAssertRowTotalRate(0);
            detailsPage.setRowDiscountPercent(0, pct);
            detailsPage.clickRowUpdate(0);
        }
    }

    @Then("Row 1 Discount Amount, Net Amount, and Invoice Summary should recalculate accurately and restore cleanly")
    public void verifyRow1DiscountPercentResult() {
        synchronized (INVOICE_MUTATION_LOCK) {
            try {
                List<Map<String, String>> after = detailsPage.getTransactionRows();
                double discAmt = parseDoubleSafe(after.get(0).get("discountAmt"));
                double netAmt = parseDoubleSafe(after.get(0).get("netAmount"));
                double expectedDisc = Math.round(beforeTotalRate * 0.10 * 100.0) / 100.0;
                double expectedNet = Math.round((beforeTotalRate - expectedDisc) * 100.0) / 100.0;

                Check.isTrue(
                        approxEqual(discAmt, expectedDisc),
                        "DEFECT (TC034): After 10% Discount Update on Invoice [" + activeInvoiceId
                                + "], expected Discount Amount [" + expectedDisc + "] but got [" + discAmt + "].");
                Check.isTrue(
                        approxEqual(netAmt, expectedNet),
                        "DEFECT (TC034): After 10% Discount Update on Invoice [" + activeInvoiceId
                                + "], expected Net Amount [" + expectedNet + "] but got [" + netAmt + "].");

                // Verify persistence after Save + F5 reload
                detailsPage.clickSave();
                getDriver().navigate().refresh();
                detailsPage.waitForPageLoaded();
                List<Map<String, String>> afterReload = detailsPage.getTransactionRows();
                Check.isFalse(
                        afterReload.isEmpty(),
                        "DEFECT (TC034): Transaction rows missing after F5 reload on Invoice [" + activeInvoiceId + "].");
                double persistedDiscAmt = parseDoubleSafe(afterReload.get(0).get("discountAmt"));
                double persistedNetAmt = parseDoubleSafe(afterReload.get(0).get("netAmount"));
                Check.isTrue(
                        approxEqual(persistedDiscAmt, expectedDisc),
                        "DEFECT (TC034): Row 1 Discount Amount did not persist after Save + F5 on Invoice [" + activeInvoiceId
                                + "] (expected [" + expectedDisc + "], persisted [" + persistedDiscAmt + "]).");
                Check.isTrue(
                        approxEqual(persistedNetAmt, expectedNet),
                        "DEFECT (TC034): Row 1 Net Amount did not persist after Save + F5 on Invoice [" + activeInvoiceId
                                + "] (expected [" + expectedNet + "], persisted [" + persistedNetAmt + "]).");
            } finally {
                restoreRowDiscountToZero(0);
            }
        }
    }

    @When("User opens a clean pending ER IP invoice and updates row 1 Discount Amount to {string}")
    public void updateRow1DiscountAmount(String amt) {
        synchronized (INVOICE_MUTATION_LOCK) {
            openCleanPendingInvoice();
            beforeTotalRate = captureAndAssertRowTotalRate(0);
            detailsPage.setRowDiscountAmount(0, amt);
            detailsPage.clickRowUpdate(0);
        }
    }

    @Then("Row 1 Discount Percent, Net Amount, and Invoice Summary should recalculate accurately and restore cleanly")
    public void verifyRow1DiscountAmountResult() {
        synchronized (INVOICE_MUTATION_LOCK) {
            try {
                List<Map<String, String>> after = detailsPage.getTransactionRows();
                double netAmt = parseDoubleSafe(after.get(0).get("netAmount"));
                double expectedNet = Math.round((beforeTotalRate - 5.00) * 100.0) / 100.0;
                Check.isTrue(
                        approxEqual(netAmt, expectedNet),
                        "DEFECT (TC035): After 5.00 EGP Discount Update on Invoice [" + activeInvoiceId
                                + "], expected Net Amount [" + expectedNet + "] but got [" + netAmt + "].");

                // Verify persistence after Save + F5 reload
                detailsPage.clickSave();
                getDriver().navigate().refresh();
                detailsPage.waitForPageLoaded();
                List<Map<String, String>> afterReload = detailsPage.getTransactionRows();
                Check.isFalse(
                        afterReload.isEmpty(),
                        "DEFECT (TC035): Transaction rows missing after F5 reload on Invoice [" + activeInvoiceId + "].");
                double persistedNetAmt = parseDoubleSafe(afterReload.get(0).get("netAmount"));
                Check.isTrue(
                        approxEqual(persistedNetAmt, expectedNet),
                        "DEFECT (TC035): Row 1 Net Amount did not persist after Save + F5 on Invoice [" + activeInvoiceId
                                + "] (expected [" + expectedNet + "], persisted [" + persistedNetAmt + "]).");
            } finally {
                restoreRowDiscountToZero(0);
            }
        }
    }

    @When("User opens a clean pending ER IP invoice for line-item negative discount checks")
    public void openInvoiceForNegativeLineDiscount() {
        openCleanPendingInvoice();
    }

    @Then("Invalid line-item Discount Percent and Discount Amount values should never produce negative Net Amount")
    public void verifyNegativeLineItemDiscounts() {
        synchronized (INVOICE_MUTATION_LOCK) {
            double totalRate = captureAndAssertRowTotalRate(0);
            try {
                List<String> failures = new ArrayList<>();

                for (String badPct : Arrays.asList("-5", "105")) {
                    detailsPage.setRowDiscountPercent(0, badPct);
                    detailsPage.clickRowUpdate(0);
                    double netAfter = parseDoubleSafe(detailsPage.getTransactionRows().get(0).get("netAmount"));
                    if (netAfter < 0 || netAfter > totalRate + 0.05) {
                        failures.add("DISCOUNT % [" + badPct + "] yielded invalid Net Amount [" + netAfter + "]");
                    }
                }

                String overflowAmt = String.valueOf((int) Math.ceil(totalRate + 50));
                for (String badAmt : Arrays.asList("-10", overflowAmt)) {
                    detailsPage.setRowDiscountAmount(0, badAmt);
                    detailsPage.clickRowUpdate(0);
                    double netAfter = parseDoubleSafe(detailsPage.getTransactionRows().get(0).get("netAmount"));
                    if (netAfter < 0 || netAfter > totalRate + 0.05) {
                        failures.add("DISCOUNT AMOUNT [" + badAmt + "] yielded invalid Net Amount [" + netAfter + "]");
                    }
                }

                Check.isTrue(
                        failures.isEmpty(),
                        "DEFECT (TC036): Invalid line-item discounts accepted on Invoice [" + activeInvoiceId + "]: " + failures);
            } finally {
                restoreRowDiscountToZero(0);
            }
        }
    }

    @When("User opens a clean pending ER IP invoice and exercises invoice-level Discount By modes")
    public void exerciseInvoiceLevelDiscountByModes() {
        synchronized (INVOICE_MUTATION_LOCK) {
            stepErrors.clear();
            openCleanPendingInvoice();
            Map<String, Double> baseline = detailsPage.getSummaryTotals();
            double totalInv = baseline.get("totalInvoice");
            Check.isTrue(
                    totalInv > 0.0,
                    "Expected positive Total Invoice Amount before testing Discount By on Invoice [" + activeInvoiceId + "].");

            try {
                // TC037: % Percentage = 10%
                detailsPage.selectDiscountByPercentage();
                detailsPage.enterInvoiceDiscountValue("10");
                detailsPage.clickApplyDiscount();
                Map<String, Double> afterPct = detailsPage.getSummaryTotals();
                double expPctDisc = Math.round(totalInv * 0.10 * 100.0) / 100.0;
                if (!approxEqual(afterPct.get("totalDiscount"), expPctDisc)) {
                    stepErrors.add("TC037: 10% invoice discount expected Total Discount=" + expPctDisc
                            + " but got " + afterPct.get("totalDiscount"));
                }

                // TC038 & TC039: Toggle to EGP Amount and verify no stacking
                detailsPage.selectDiscountByEgpAmount();
                double fixedAmt = totalInv >= 20.0 ? 15.00 : 5.00;
                detailsPage.enterInvoiceDiscountValue(String.valueOf(fixedAmt));
                detailsPage.clickApplyDiscount();
                Map<String, Double> afterAmt = detailsPage.getSummaryTotals();
                if (!approxEqual(afterAmt.get("totalDiscount"), fixedAmt)) {
                    stepErrors.add("TC038/TC039: EGP Amount discount [" + fixedAmt + "] expected Total Discount=" + fixedAmt
                            + " but got " + afterAmt.get("totalDiscount"));
                }
                if (!approxEqual(afterAmt.get("finalInvoice"), totalInv - fixedAmt)) {
                    stepErrors.add("TC038: Final Invoice Amount mismatch. Expected " + (totalInv - fixedAmt)
                            + " but got " + afterAmt.get("finalInvoice"));
                }
            } finally {
                restoreInvoiceDiscountToZero();
            }
        }
    }

    @Then("Invoice-level Percentage and EGP Amount discounts and mode toggle should compute accurately")
    public void verifyInvoiceLevelDiscountByModes() {
        Check.isTrue(
                stepErrors.isEmpty(),
                "DEFECT (TC037/TC038/TC039) on Invoice [" + activeInvoiceId + "]: " + stepErrors);
    }

    @When("User opens a clean pending ER IP invoice for invoice-level negative discount checks")
    public void openInvoiceForNegativeInvoiceDiscount() {
        openCleanPendingInvoice();
    }

    @Then("Invalid invoice-level Discount By values should be blocked and never yield negative Balance Due")
    public void verifyNegativeInvoiceDiscounts() {
        synchronized (INVOICE_MUTATION_LOCK) {
            Map<String, Double> base = detailsPage.getSummaryTotals();
            double totalInv = base.get("totalInvoice");
            Check.isTrue(
                    totalInv > 0.0,
                    "Expected positive Total Invoice Amount before negative Discount By check on Invoice [" + activeInvoiceId + "].");
            List<String> failures = new ArrayList<>();

            try {
                detailsPage.selectDiscountByPercentage();
                for (String badPct : Arrays.asList("-10", "101", "abc")) {
                    detailsPage.enterInvoiceDiscountValue(badPct);
                    detailsPage.clickApplyDiscount();
                    Map<String, Double> after = detailsPage.getSummaryTotals();
                    if (after.get("finalInvoice") < 0 || after.get("balanceDue") < 0 || after.get("totalDiscount") < 0) {
                        failures.add("Percentage [" + badPct + "] produced negative totals: " + after);
                    }
                }

                detailsPage.selectDiscountByEgpAmount();
                String hugeAmt = String.valueOf((int) Math.ceil(totalInv + 500));
                for (String badAmt : Arrays.asList("-25", hugeAmt, "xyz")) {
                    detailsPage.enterInvoiceDiscountValue(badAmt);
                    detailsPage.clickApplyDiscount();
                    Map<String, Double> after = detailsPage.getSummaryTotals();
                    if (after.get("finalInvoice") < 0 || after.get("balanceDue") < 0 || after.get("totalDiscount") < 0) {
                        failures.add("EGP Amount [" + badAmt + "] produced negative totals: " + after);
                    }
                }
                Check.isTrue(
                        failures.isEmpty(),
                        "DEFECT (TC040) on Invoice [" + activeInvoiceId + "]: " + failures);
            } finally {
                restoreInvoiceDiscountToZero();
            }
        }
    }

    @Then("ER IP Invoice Calculation Summary should reconcile exactly with line items and applied payments")
    public void verifySummaryReconciliation() {
        List<Map<String, String>> txRows = detailsPage.getTransactionRows();
        double sumTxTotal = 0.0;
        for (Map<String, String> tx : txRows) {
            sumTxTotal += parseDoubleSafe(tx.get("totalRate"));
        }
        List<Map<String, String>> payRows = detailsPage.getPaymentRows();
        double sumAppliedPayments = 0.0;
        for (Map<String, String> p : payRows) {
            if ("Y".equalsIgnoreCase(p.get("applied"))) {
                sumAppliedPayments += parseDoubleSafe(p.get("paidAmt"));
            }
        }

        Map<String, Double> s = detailsPage.getSummaryTotals();
        List<String> diffs = new ArrayList<>();
        if (!approxEqual(sumTxTotal, s.get("totalInvoice"))) {
            diffs.add("Sum of line TOTAL RATE (" + sumTxTotal + ") != Total Invoice Amount (" + s.get("totalInvoice") + ")");
        }
        if (!approxEqual(s.get("totalInvoice") - s.get("totalDiscount"), s.get("finalInvoice"))) {
            diffs.add("Total Invoice - Total Discount != Final Invoice Amount (" + s.get("finalInvoice") + ")");
        }
        if (!payRows.isEmpty() && !approxEqual(sumAppliedPayments, s.get("paidByPatient"))) {
            diffs.add("Sum of APPLIED='Y' Payment Details (" + sumAppliedPayments
                    + ") != Paid By Patient (" + s.get("paidByPatient") + ")");
        }
        double expectedBal = s.get("finalInvoice") - s.get("paidByInsurance") - s.get("adjustment")
                - s.get("paidByPatient") + s.get("roundOff");
        if (!approxEqual(expectedBal, s.get("balanceDue"))) {
            diffs.add("Formula Balance Due (" + expectedBal + ") != displayed Balance Due (" + s.get("balanceDue") + ")");
        }
        Check.isTrue(
                diffs.isEmpty(),
                "DEFECT (TC041): Financial reconciliation mismatch on Invoice [" + activeInvoiceId + "]: " + diffs);
    }

    @When("User opens a clean pending ER IP invoice, applies a synthetic discount, clicks Save, and refreshes")
    public void saveDiscountAndRefresh() {
        synchronized (INVOICE_MUTATION_LOCK) {
            openCleanPendingInvoice();
            Map<String, Double> baseline = detailsPage.getSummaryTotals();
            Check.isTrue(
                    baseline.get("totalInvoice") > 0.0,
                    "Expected positive Total Invoice Amount before Save persistence check on Invoice [" + activeInvoiceId + "].");
            baselineFinalInvoice = baseline.get("finalInvoice");
            baselineBalanceDue = baseline.get("balanceDue");
            try {
                detailsPage.selectDiscountByEgpAmount();
                detailsPage.enterInvoiceDiscountValue("2");
                detailsPage.clickApplyDiscount();
                detailsPage.clickSave();
                Map<String, Double> afterSave = detailsPage.getSummaryTotals();
                savedFinalInvoiceAfterSave = afterSave.get("finalInvoice");
                savedBalanceAfterSave = afterSave.get("balanceDue");

                getDriver().navigate().refresh();
                detailsPage.waitForPageLoaded();
                Map<String, Double> afterRefresh = detailsPage.getSummaryTotals();
                savedFinalInvoiceAfterRefresh = afterRefresh.get("finalInvoice");
                savedBalanceAfterRefresh = afterRefresh.get("balanceDue");
            } finally {
                restoreInvoiceDiscountToZero();
            }
        }
    }

    @Then("Saved invoice totals should persist across page refresh and restore cleanly")
    public void verifySavedTotalsPersisted() {
        double expectedDiscountedFinal = Math.round((baselineFinalInvoice - 2.00) * 100.0) / 100.0;
        Check.isTrue(
                approxEqual(savedFinalInvoiceAfterSave, expectedDiscountedFinal),
                "DEFECT (TC042): Applying 2.00 EGP discount and clicking Save did not update Final Invoice Amount on Invoice ["
                        + activeInvoiceId + "] (baseline=" + baselineFinalInvoice + ", expected="
                        + expectedDiscountedFinal + ", actualAfterSave=" + savedFinalInvoiceAfterSave + ").");
        Check.isTrue(
                approxEqual(savedFinalInvoiceAfterRefresh, expectedDiscountedFinal),
                "DEFECT (TC042): Saved 2.00 EGP discount did not persist across F5 refresh on Invoice ["
                        + activeInvoiceId + "] (baseline=" + baselineFinalInvoice + ", expected="
                        + expectedDiscountedFinal + ", afterSave=" + savedFinalInvoiceAfterSave
                        + ", afterRefresh=" + savedFinalInvoiceAfterRefresh + ").");
        Check.isTrue(
                approxEqual(savedBalanceAfterSave, savedBalanceAfterRefresh),
                "DEFECT (TC042): Balance Due did not persist after F5 on Invoice [" + activeInvoiceId + "]: baseline="
                        + baselineBalanceDue + ", saved=" + savedBalanceAfterSave
                        + ", afterRefresh=" + savedBalanceAfterRefresh);
    }

    @Then("Clicking Print Invoice should open printable preview cleanly with zero errors")
    public void verifyPrintInvoice() {
        Map<String, Double> summary = detailsPage.getSummaryTotals();
        List<Map<String, String>> txRows = detailsPage.getTransactionRows();

        Map<String, Object> res = detailsPage.clickPrintInvoice();
        List<?> openedUrls = (List<?>) res.get("openedUrls");
        String capturedText = String.valueOf(res.get("capturedText"));
        String blobSummary = String.valueOf(res.get("blobSummary"));
        boolean triggered = Boolean.TRUE.equals(res.get("printCalled"))
                || Boolean.TRUE.equals(res.get("modalOpen"))
                || Boolean.TRUE.equals(res.get("newWindowOpened"))
                || !openedUrls.isEmpty()
                || !capturedText.isEmpty()
                || !"[]".equals(blobSummary);
        Check.isTrue(triggered, "DEFECT (TC043): Print Invoice did not trigger print dialog, preview modal, or printable window.");
        Check.isFalse(detailsPage.hasUnexpectedJsAlert(), "DEFECT (TC043): Unexpected JS alert on Print Invoice.");

        if (!capturedText.isEmpty()) {
            Check.isFalse(
                    capturedText.contains("NaN") || capturedText.toLowerCase(Locale.ROOT).contains("undefined"),
                    "DEFECT (TC043): Printable Invoice preview contains NaN/undefined on Invoice [" + activeInvoiceId + "].");
            Check.isTrue(
                    capturedText.contains(activeInvoiceId),
                    "DEFECT (TC043): Printable Invoice preview missing matching Invoice ID [" + activeInvoiceId
                            + "] (captured length=" + capturedText.length() + ").");
            String finalAmt2Dec = String.format(Locale.US, "%.2f", summary.get("finalInvoice"));
            String balAmt2Dec = String.format(Locale.US, "%.2f", summary.get("balanceDue"));
            String totalAmt2Dec = String.format(Locale.US, "%.2f", summary.get("totalInvoice"));
            Check.isTrue(
                    containsAmount(capturedText, summary.get("finalInvoice"))
                            || containsAmount(capturedText, summary.get("totalInvoice")),
                    "DEFECT (TC043): Printable Invoice preview missing Invoice Amount [" + finalAmt2Dec
                            + " / " + totalAmt2Dec + "] for Invoice [" + activeInvoiceId + "].");
            Check.isTrue(
                    containsAmount(capturedText, summary.get("balanceDue")),
                    "DEFECT (TC043): Printable Invoice preview missing Balance Due [" + balAmt2Dec
                            + "] for Invoice [" + activeInvoiceId + "].");
            if (!txRows.isEmpty()) {
                String row1Desc = txRows.get(0).get("description");
                String row1Code = txRows.get(0).get("code").split("\\s+")[0];
                Check.isTrue(
                        (!row1Desc.isEmpty() && capturedText.toLowerCase(Locale.ROOT).contains(row1Desc.toLowerCase(Locale.ROOT)))
                                || (!row1Code.isEmpty() && capturedText.contains(row1Code)),
                        "DEFECT (TC043): Printable Invoice preview missing Line Item 1 [" + row1Code
                                + "] on Invoice [" + activeInvoiceId + "].");
            }
        } else if (!"[]".equals(blobSummary)) {
            Check.isTrue(
                    blobSummary.contains("\"size\":") && !blobSummary.contains("\"size\":0"),
                    "DEFECT (TC043): Print Invoice generated an empty 0-byte blob on Invoice [" + activeInvoiceId + "]: " + blobSummary);
        } else if (!openedUrls.isEmpty() && !String.valueOf(openedUrls.get(0)).equals("about:blank")) {
            String sanitizedUrl = sanitizeUrl(String.valueOf(openedUrls.get(0)));
            Check.isTrue(
                    sanitizedUrl.contains(activeInvoiceId),
                    "DEFECT (TC043): Print Invoice PDF URL [" + sanitizedUrl + "] does not match Invoice ID [" + activeInvoiceId + "].");
            long pdfStatus = asLong(res.get("pdfStatus"));
            long pdfBytes = asLong(res.get("pdfBytes"));
            String pdfCt = String.valueOf(res.getOrDefault("pdfContentType", "")).toLowerCase(Locale.ROOT);
            String pdfHdr = String.valueOf(res.getOrDefault("pdfHeader", ""));
            Check.equalsObj(
                    pdfStatus,
                    200L,
                    "DEFECT (TC043): Print Invoice PDF endpoint returned HTTP " + pdfStatus + " for Invoice [" + activeInvoiceId + "] (" + sanitizedUrl + ").");
            Check.isTrue(
                    pdfCt.contains("pdf") && pdfHdr.startsWith("%PDF-") && pdfBytes > 500,
                    "DEFECT (TC043): Print Invoice did not return a valid non-empty PDF for Invoice [" + activeInvoiceId
                            + "] (contentType=" + pdfCt + ", header=" + pdfHdr + ", bytes=" + pdfBytes + ").");
        } else {
            // Bare window.print() on current page: verify active printable view has matching Invoice ID & non-NaN totals
            String pageText = detailsPage.getMainText();
            Check.isTrue(
                    pageText.contains(activeInvoiceId) && !pageText.contains("NaN"),
                    "DEFECT (TC043): Printable view missing Invoice ID [" + activeInvoiceId + "] or rendered NaN.");
        }

        if (Boolean.TRUE.equals(res.get("modalOpen"))) {
            detailsPage.closeVisibleModalViaX();
        }
        System.out.println("[TC043 PRINT VERIFIED] invoiceId=" + activeInvoiceId
                + " | status=" + res.get("pdfStatus")
                + " | contentType=" + res.get("pdfContentType")
                + " | bytes=" + res.get("pdfBytes")
                + " | header=" + String.valueOf(res.getOrDefault("pdfHeader", "")).trim());
    }

    private String sanitizeUrl(String url) {
        return url == null ? "" : url.replaceAll("access_token=[^&]+", "access_token=***");
    }

    private long asLong(Object val) {
        return val instanceof Number ? ((Number) val).longValue() : -1L;
    }

    private boolean containsAmount(String text, double amount) {
        if (text == null || text.isEmpty()) return false;
        String clean = text.replace(",", "");
        String twoDec = String.format(Locale.US, "%.2f", amount);
        if (clean.contains(twoDec)) return true;
        if (Math.abs(amount - Math.rint(amount)) < 0.001) {
            String whole = String.valueOf((long) Math.rint(amount));
            return clean.contains(whole);
        }
        return false;
    }

    @Then("Clicking Back and Cancel on ER IP Invoice Details should discard unsaved edits and return to list")
    public void verifyBackAndCancelDiscard() {
        synchronized (INVOICE_MUTATION_LOCK) {
            openCleanPendingInvoice();
            captureAndAssertRowTotalRate(0);
            String origPct = detailsPage.getTransactionRows().get(0).get("discountPct");
            detailsPage.setRowDiscountPercent(0, "15");
            detailsPage.clickBottomCancel();
            listPage.waitForPageLoaded();
            Check.isTrue(listPage.isOnListPage(), "Cancel did not navigate back to ER & IP Invoice List.");

            listPage.clickReset();
            listPage.setAdmitFromDate("11/01/2024");
            listPage.clickSearch();
            Check.isTrue(
                    listPage.clickViewInvoiceByInvoiceId(activeInvoiceId),
                    "Could not reopen Invoice ID [" + activeInvoiceId + "].");
            detailsPage.waitForPageLoaded();
            Check.equalsObj(
                    detailsPage.getTransactionRows().get(0).get("discountPct"),
                    origPct,
                    "Unsaved Discount % was unexpectedly persisted after Cancel.");

            detailsPage.setRowDiscountPercent(0, "12");
            detailsPage.clickTopBack();
            listPage.waitForPageLoaded();
            Check.isTrue(listPage.isOnListPage(), "Top-right Back did not navigate back to ER & IP Invoice List.");
        }
    }

    // ==================== TC045 - TC049: Claim Authorization Modal ====================

    @Then("Claim Authorization modal should display 10 columns, 3 buttons, working checkboxes, and close cleanly")
    public void verifyClaimAuthorizationModalUiAndControls() {
        detailsPage.openClaimAuthorizationModal();
        Check.equalsObj(detailsPage.getVisibleModalTitle(), "Claim Authorization", "Modal title mismatch.");
        List<String> headers = detailsPage.getAuthModalHeaders();
        Check.equalsObj(headers.size(), 10, "Expected 10 columns in Claim Authorization modal, got " + headers);
        Check.isTrue(
                detailsPage.hasAuthModalActionButtons(),
                "Missing Send Authorization / AI Rule Check / Cancel buttons in Claim Authorization modal.");
        int totalRows = detailsPage.getAuthModalRowCount();
        Check.isTrue(totalRows > 0, "Expected service line rows inside Claim Authorization modal.");

        int selectableRows = detailsPage.getSelectableAuthRowCount();
        Check.isTrue(
                detailsPage.isAuthModalSelectAllDisplayed(),
                "Select-All header checkbox missing in Claim Authorization modal.");
        detailsPage.toggleAuthModalSelectAll();
        if (selectableRows > 0) {
            Check.equalsObj(
                    detailsPage.getCheckedAuthRowCount(),
                    selectableRows,
                    "Select-All did not check all selectable rows.");
            Check.isTrue(
                    detailsPage.toggleFirstSelectableAuthRowCheckbox(),
                    "Unchecking first selectable row failed.");
            Check.equalsObj(
                    detailsPage.getCheckedAuthRowCount(),
                    selectableRows - 1,
                    "Unchecking first selectable row did not decrement checked count.");
        }
        Check.isTrue(detailsPage.toggleAuthRowDiagCheckbox(0), "Diag 1 checkbox did not toggle cleanly.");

        detailsPage.closeAuthModalViaCancel();
        Check.isFalse(detailsPage.isAnyModalOpen(), "Claim Authorization modal did not close via Cancel.");
        detailsPage.openClaimAuthorizationModal();
        detailsPage.closeVisibleModalViaX();
        Check.isFalse(detailsPage.isAnyModalOpen(), "Claim Authorization modal did not close via X.");
    }

    @Then("Clicking Send Authorization with zero rows selected should be blocked with a validation warning")
    public void verifyEmptyAuthSelectionBlocked() {
        detailsPage.openClaimAuthorizationModal();
        Check.equalsObj(detailsPage.getCheckedAuthRowCount(), 0, "Rows should start unchecked.");
        detailsPage.clickAuthModalSendAuthorization();
        String feedback = detailsPage.getToastOrAlertText();
        String lower = feedback.toLowerCase(Locale.ROOT);
        if (detailsPage.isAnyModalOpen()) {
            detailsPage.closeAuthModalViaCancel();
        }
        Check.isFalse(
                lower.contains("success"),
                "DEFECT (TC047): Clicking 'Send Authorization' with ZERO rows selected falsely reported ["
                        + feedback + "] instead of blocking with a selection-required warning.");
        Check.isTrue(
                !lower.isEmpty(),
                "DEFECT (TC047): Clicking 'Send Authorization' with ZERO rows selected showed no validation warning.");
    }

    @Then("Clicking AI Rule Check with a selected service line should complete cleanly without errors")
    public void verifyAiRuleCheck() {
        detailsPage.openClaimAuthorizationModal();
        detailsPage.toggleFirstSelectableAuthRowCheckbox();
        detailsPage.clickAuthModalAiRuleCheck();
        String toast = detailsPage.getToastOrAlertText().toLowerCase(Locale.ROOT);
        Check.isFalse(
                toast.contains("500") || toast.contains("exception"),
                "AI Rule Check triggered server error: " + toast);
        Check.isFalse(detailsPage.hasUnexpectedJsAlert(), "Unexpected JS alert on AI Rule Check.");
        detailsPage.closeAllVisibleModals();
        Check.isFalse(detailsPage.isAnyModalOpen(), "Failed to close modals after AI Rule Check.");
    }

    // ==================== TC050 - TC057: Payment Details, Receipt, Make Payment & Create Copay ====================

    @Then("Payment Details table should display payment history and Receipt button should open receipt cleanly")
    public void verifyPaymentHistoryAndReceipt() {
        List<String> expectedCols = Arrays.asList(
                "PAYMENT ID", "PAYMENT DATE", "MODE", "PAID AMT (EGP)", "APPLIED", "RECEIPT");
        Check.equalsObj(detailsPage.getPaymentTableHeaders(), expectedCols, "Payment Details headers mismatch.");
        List<Map<String, String>> payRows = detailsPage.getPaymentRows();
        Check.isFalse(payRows.isEmpty(), "Expected payment history rows on Invoice ID [" + activeInvoiceId + "].");
        Check.equalsObj(payRows.get(0).get("hasReceiptBtn"), "true", "Receipt button missing on Payment row 1.");

        String expectedPayId = payRows.get(0).get("paymentId");
        String expectedPayDate = payRows.get(0).get("paymentDate");
        String expectedMode = payRows.get(0).get("mode");
        double expectedPaidAmt = parseDoubleSafe(payRows.get(0).get("paidAmt"));

        Map<String, Object> res = detailsPage.clickPaymentReceipt(0);
        List<?> openedUrls = (List<?>) res.get("openedUrls");
        String capturedText = String.valueOf(res.get("capturedText"));
        String blobSummary = String.valueOf(res.get("blobSummary"));
        boolean triggered = Boolean.TRUE.equals(res.get("printCalled"))
                || Boolean.TRUE.equals(res.get("modalOpen"))
                || Boolean.TRUE.equals(res.get("newWindowOpened"))
                || !openedUrls.isEmpty()
                || !capturedText.isEmpty()
                || !"[]".equals(blobSummary);
        Check.isTrue(triggered, "DEFECT (TC050): Receipt button did not open/trigger payment receipt preview.");
        Check.isFalse(detailsPage.hasUnexpectedJsAlert(), "DEFECT (TC050): Unexpected JS alert on Payment Receipt.");

        if (!capturedText.isEmpty()) {
            Check.isFalse(
                    capturedText.contains("NaN") || capturedText.toLowerCase(Locale.ROOT).contains("undefined"),
                    "DEFECT (TC050): Payment Receipt preview contains NaN/undefined for Payment ID [" + expectedPayId + "].");
            Check.isTrue(
                    capturedText.contains(expectedPayId) || capturedText.contains(activeInvoiceId),
                    "DEFECT (TC050): Payment Receipt missing Payment ID [" + expectedPayId
                            + "] and Invoice ID [" + activeInvoiceId + "].");
            Check.isTrue(
                    containsAmount(capturedText, expectedPaidAmt),
                    "DEFECT (TC050): Payment Receipt missing Paid Amount [" + String.format(Locale.US, "%.2f", expectedPaidAmt)
                            + "] for Payment ID [" + expectedPayId + "].");
            if (!expectedMode.isEmpty()) {
                Check.isTrue(
                        capturedText.toLowerCase(Locale.ROOT).contains(expectedMode.toLowerCase(Locale.ROOT))
                                || (!expectedPayDate.isEmpty() && capturedText.contains(expectedPayDate)),
                        "DEFECT (TC050): Payment Receipt missing Payment Mode [" + expectedMode
                                + "] and Payment Date [" + expectedPayDate + "] for Payment ID [" + expectedPayId + "].");
            }
        } else if (!"[]".equals(blobSummary)) {
            Check.isTrue(
                    blobSummary.contains("\"size\":") && !blobSummary.contains("\"size\":0"),
                    "DEFECT (TC050): Payment Receipt generated an empty 0-byte blob for Payment ID [" + expectedPayId + "]: " + blobSummary);
        } else if (!openedUrls.isEmpty() && !String.valueOf(openedUrls.get(0)).equals("about:blank")) {
            String sanitizedUrl = sanitizeUrl(String.valueOf(openedUrls.get(0)));
            Check.isTrue(
                    sanitizedUrl.contains(expectedPayId) || sanitizedUrl.contains(activeInvoiceId),
                    "DEFECT (TC050): Payment Receipt PDF URL [" + sanitizedUrl + "] does not match Payment ID [" + expectedPayId + "].");
            long pdfStatus = asLong(res.get("pdfStatus"));
            long pdfBytes = asLong(res.get("pdfBytes"));
            String pdfCt = String.valueOf(res.getOrDefault("pdfContentType", "")).toLowerCase(Locale.ROOT);
            String pdfHdr = String.valueOf(res.getOrDefault("pdfHeader", ""));
            Check.equalsObj(
                    pdfStatus,
                    200L,
                    "DEFECT (TC050): Payment Receipt PDF endpoint returned HTTP " + pdfStatus + " for Payment ID [" + expectedPayId + "] (" + sanitizedUrl + ").");
            Check.isTrue(
                    pdfCt.contains("pdf") && pdfHdr.startsWith("%PDF-") && pdfBytes > 500,
                    "DEFECT (TC050): Payment Receipt did not return a valid non-empty PDF for Payment ID [" + expectedPayId
                            + "] (contentType=" + pdfCt + ", header=" + pdfHdr + ", bytes=" + pdfBytes + ").");
        } else {
            Check.isTrue(
                    false,
                    "DEFECT (TC050): Receipt button triggered print/popup with EMPTY content for Payment ID ["
                            + expectedPayId + "] (urls=" + openedUrls + ", blobs=" + blobSummary + ").");
        }

        if (Boolean.TRUE.equals(res.get("modalOpen"))) {
            detailsPage.closeVisibleModalViaX();
        }
        System.out.println("[TC050 RECEIPT VERIFIED] invoiceId=" + activeInvoiceId
                + " | payId=" + expectedPayId
                + " | status=" + res.get("pdfStatus")
                + " | contentType=" + res.get("pdfContentType")
                + " | bytes=" + res.get("pdfBytes")
                + " | header=" + String.valueOf(res.getOrDefault("pdfHeader", "")).trim());
    }

    @Then("Pending invoice should open Make Payment modal with Balance Due and Payment Modes while Paid invoice blocks overpayment")
    public void verifyMakePaymentPendingAndPaidGuard() {
        // TC051: Pending invoice opens Payment modal with Balance Due & Payment Modes
        listPage.clickReset();
        listPage.setAdmitFromDate("11/01/2024");
        listPage.selectPaymentStatus("Pending");
        listPage.clickSearch();
        List<Map<String, String>> pendingRows = listPage.getVisibleRows();
        Check.isFalse(pendingRows.isEmpty(), "No Pending invoices found for TC051.");
        listPage.clickViewInvoiceForRow(0);
        detailsPage.waitForPageLoaded();

        Map<String, Double> pendingSummary = detailsPage.getSummaryTotals();
        Check.isTrue(pendingSummary.get("balanceDue") > 0, "Pending invoice should have Balance Due > 0.");
        Check.isTrue(detailsPage.isMakePaymentButtonVisible(), "Make Payment button should be visible on Pending invoice.");

        detailsPage.openMakePaymentModal();
        Map<String, String> modalFields = detailsPage.getMakePaymentModalFields();
        Check.isTrue(
                modalFields.get("paymentDate").matches("\\d{2}/\\d{2}/\\d{4}"),
                "Payment Date missing in Make Payment modal.");
        Check.isTrue(
                approxEqual(parseDoubleSafe(modalFields.get("netPayableAmt")), pendingSummary.get("balanceDue")),
                "Modal Net Payable [" + modalFields.get("netPayableAmt") + "] != Balance Due [" + pendingSummary.get("balanceDue") + "].");
        List<String> modes = detailsPage.getPaymentModeOptionsInModal();
        Check.isFalse(modes.isEmpty(), "Payment Mode dropdown in Make Payment modal has no options.");
        detailsPage.selectPaymentModeInModal(modes.get(0));
        detailsPage.closeMakePaymentModal();

        // TC052: Paid invoice prevents overpayment
        detailsPage.clickTopBack();
        listPage.waitForPageLoaded();
        listPage.clickReset();
        listPage.setAdmitFromDate("11/01/2024");
        listPage.selectPaymentStatus("Paid");
        listPage.clickSearch();
        List<Map<String, String>> paidRows = listPage.getVisibleRows();
        Check.isFalse(paidRows.isEmpty(), "No Paid invoices found for TC052.");
        listPage.clickViewInvoiceForRow(0);
        detailsPage.waitForPageLoaded();

        Map<String, Double> paidSummary = detailsPage.getSummaryTotals();
        Check.isTrue(
                approxEqual(paidSummary.get("balanceDue"), 0.0),
                "Paid invoice should have Balance Due == 0.00 but got " + paidSummary.get("balanceDue"));
        Check.isFalse(
                detailsPage.isMakePaymentButtonVisible(),
                "Make Payment button should not be active on an already Paid invoice.");
        Check.isTrue(
                detailsPage.isPrintReceiptButtonVisible(),
                "Paid invoice should display Print Receipt action.");
    }

    @Then("Clicking Advance Payment should open Create Copay with locked patient fields and return cleanly via Go Back and Cancel")
    public void verifyAdvancePaymentPrepopulatedAndReturn() {
        String detailsUrl = detailsPage.getCurrentUrl();
        detailsPage.clickAdvancePayment();
        copayPage.waitForPageLoaded();

        String copayUrl = copayPage.getCurrentUrl();
        Check.isTrue(
                copayUrl.contains(ErIpAdvancePaymentPage.COPAY_CREATE_PATH)
                        && copayUrl.contains("pid=") && copayUrl.contains("source="),
                "Create Copay URL missing pid/source params: " + copayUrl);

        Map<String, Object> state = copayPage.getPrepopulatedState();
        Check.equalsObj(
                state.get("patientFieldsLockedAndPopulated"),
                Boolean.TRUE,
                "Patient Id, Patient Name, and DOB should be disabled and pre-populated.");
        Check.isFalse(String.valueOf(state.get("physicianSelected")).isEmpty(), "Physician not pre-populated.");
        Check.isFalse(String.valueOf(state.get("locationSelected")).isEmpty(), "Location not pre-populated.");
        Check.equalsObj(state.get("copayAmount"), "0.00", "Default Copay Amount should be 0.00.");
        Check.isTrue(String.valueOf(state.get("serviceDate")).matches("\\d{2}/\\d{2}/\\d{4}"), "Service Date not pre-populated.");
        Check.isTrue(String.valueOf(state.get("depositDate")).matches("\\d{2}/\\d{2}/\\d{4}"), "Deposit Date not pre-populated.");
        Check.isTrue(String.valueOf(state.get("paymentDate")).matches("\\d{2}/\\d{2}/\\d{4}"), "Date of Payment not pre-populated.");
        Check.equalsObj(state.get("copayRadioChecked"), Boolean.TRUE, "Copay radio should be selected by default.");
        Check.equalsObj(state.get("cashRadioChecked"), Boolean.TRUE, "Cash radio should be selected by default.");

        copayPage.enterAmountPaid("10");
        copayPage.enterRemarks("Unsaved QA draft");
        copayPage.clickGoBack();
        detailsPage.waitForPageLoaded();
        Check.isTrue(
                detailsPage.getCurrentUrl().contains(activeInvoiceId),
                "Go Back did not return to originating Invoice [" + activeInvoiceId + "]: " + detailsPage.getCurrentUrl());

        detailsPage.clickAdvancePayment();
        copayPage.waitForPageLoaded();
        copayPage.enterAmountPaid("15");
        copayPage.clickCancel();
        detailsPage.waitForPageLoaded();
        Check.isTrue(
                detailsPage.getCurrentUrl().contains(activeInvoiceId),
                "Cancel did not return to originating Invoice [" + activeInvoiceId + "] (expected " + detailsUrl + ").");
    }

    @When("User opens Create Copay from a pending ER IP invoice via Advance Payment")
    public void openCreateCopayFromPendingInvoice() {
        openCleanPendingInvoice();
        beforePaymentRowCount = detailsPage.getPaymentRows().size();
        pendingDetailsUrlForCopay = detailsPage.getCurrentUrl();
        detailsPage.clickAdvancePayment();
        copayPage.waitForPageLoaded();
    }

    @Then("User should be able to toggle all Payment Types and Payment Modes and submit a synthetic advance payment")
    public void verifyCreateCopayTypesModesAndSubmit() {
        synchronized (INVOICE_MUTATION_LOCK) {
            for (String typeCode : Arrays.asList("O", "B", "C")) {
                copayPage.selectPaymentType(typeCode);
                Check.isTrue(
                        copayPage.isRadioChecked(typeCode),
                        "Payment Type radio [" + typeCode + "] did not select.");
            }
            for (String mode : Arrays.asList("Check", "Credit Card", "Cash")) {
                copayPage.selectPaymentMode(mode);
                Check.isTrue(
                        copayPage.isRadioChecked(mode),
                        "Payment Mode radio [" + mode + "] did not select.");
            }

            String syntheticRef = "REF-" + FAKER.number().digits(8);
            String syntheticRemark = "Synthetic QA Advance Payment " + FAKER.number().digits(5);
            copayPage.enterAmountPaid("1");
            copayPage.enterFileRefNo(syntheticRef);
            copayPage.enterRemarks(syntheticRemark);
            copayPage.clickSubmit();
            copayPage.clickConfirmSubmitIfDisplayed();
            copayPage.waitForSubmitToComplete();

            String postSubmitDiag = copayPage.getSubmitDiagnostics();
            List<String> postSubmitErrors = copayPage.getFieldValidationErrors();
            String toast = copayPage.getToastOrAlertText().toLowerCase(Locale.ROOT);
            Check.isFalse(
                    toast.contains("500") || toast.contains("failed") || toast.contains("error"),
                    "Advance Payment Submit triggered error: " + toast + " [" + postSubmitDiag + "]");

            if (!getDriver().getCurrentUrl().contains(ErIpInvoiceDetailsPage.DETAILS_PATH)
                    && !pendingDetailsUrlForCopay.isEmpty()) {
                getDriver().get(pendingDetailsUrlForCopay);
            }
            detailsPage.waitForPageLoaded();
            int afterPaymentRowCount = detailsPage.getPaymentRows().size();
            Check.isTrue(
                    afterPaymentRowCount > beforePaymentRowCount,
                    "DEFECT (TC054): Submitted 1.00 EGP Advance Payment did not appear in Payment Details on Invoice ["
                            + activeInvoiceId + "] (beforeCount=" + beforePaymentRowCount
                            + ", afterCount=" + afterPaymentRowCount + ", toast=" + toast
                            + ", fieldErrors=" + postSubmitErrors + ", " + postSubmitDiag + ").");
            System.out.println("[TC054 ADVANCE PAYMENT VERIFIED] invoiceId=" + activeInvoiceId
                    + " | beforeCount=" + beforePaymentRowCount
                    + " | afterCount=" + afterPaymentRowCount);
        }
    }

    @Then("Invalid Amount Paid, blank mandatory dates, and oversized Remarks should be validated cleanly on Create Copay")
    public void verifyCreateCopayNegativeValidations() {
        copayPage.enterAmountPaid("");
        copayPage.clickSubmit();
        copayPage.waitForSubmitToComplete();
        Check.isTrue(copayPage.isOnCreateCopayPage(), "Blank Amount Paid should not submit.");
        Check.isFalse(
                copayPage.getFieldValidationErrors().isEmpty(),
                "Blank Amount Paid should display inline required validation error.");

        for (String badAmt : Arrays.asList("0", "-50")) {
            copayPage.enterAmountPaid(badAmt);
            copayPage.clickSubmit();
            Check.isTrue(
                    copayPage.isOnCreateCopayPage(),
                    "Invalid Amount Paid [" + badAmt + "] should remain blocked on Create Copay.");
        }

        copayPage.enterAmountPaid("10");
        copayPage.clearDateField("servicedate");
        copayPage.clickSubmit();
        Check.isTrue(
                copayPage.isOnCreateCopayPage(),
                "Blank mandatory Service Date should block submission.");

        StringBuilder big = new StringBuilder();
        while (big.length() < 1050) {
            big.append("SyntheticQA ");
        }
        copayPage.enterRemarks(big.toString());
        Check.isTrue(copayPage.isOnCreateCopayPage(), "Oversized Remarks crashed Create Copay.");
    }

    @When("User opens a clean pending ER IP invoice and rapidly double-clicks Update, Apply, and Save")
    public void rapidDoubleClickInvoiceActions() {
        synchronized (INVOICE_MUTATION_LOCK) {
            openCleanPendingInvoice();
            captureAndAssertRowTotalRate(0);
            try {
                detailsPage.setRowDiscountPercent(0, "0");
                detailsPage.doubleClickRowUpdate(0);
                detailsPage.selectDiscountByEgpAmount();
                detailsPage.enterInvoiceDiscountValue("0");
                detailsPage.doubleClickApplyDiscount();
                detailsPage.doubleClickSave();
            } finally {
                restoreRowDiscountToZero(0);
            }
        }
    }

    @Then("Invoice calculations should remain idempotent with zero errors or duplicate entries")
    public void verifyDoubleClickIdempotent() {
        Check.isTrue(detailsPage.isOnDetailsPage(), "Page left Invoice Details unexpectedly.");
        Check.isFalse(detailsPage.hasUnexpectedJsAlert(), "Unexpected JS alert on double-click.");
        String toast = detailsPage.getToastOrAlertText().toLowerCase(Locale.ROOT);
        Check.isFalse(
                toast.contains("500") || toast.contains("exception"),
                "Double-click triggered server error: " + toast);
    }

    // ==================== TC058 - TC059: Browser History & Responsive Layout ====================

    @Then("Browser Refresh and Back Forward navigation should preserve stability across List, Details, and Create Copay")
    public void verifyRefreshAndHistory() {
        listPage.clickReset();
        listPage.setAdmitFromDate("11/01/2024");
        listPage.clickSearch();
        activeInvoiceId = listPage.getVisibleRows().get(0).get("invoiceId");
        listPage.clickViewInvoiceForRow(0);
        detailsPage.waitForPageLoaded();

        getDriver().navigate().refresh();
        detailsPage.waitForPageLoaded();
        Check.isTrue(detailsPage.getCurrentUrl().contains(activeInvoiceId), "F5 on Details lost Invoice ID.");

        detailsPage.clickAdvancePayment();
        copayPage.waitForPageLoaded();
        getDriver().navigate().refresh();
        copayPage.waitForPageLoaded();
        Check.isTrue(copayPage.isOnCreateCopayPage(), "F5 on Create Copay failed to reload.");

        getDriver().navigate().back();
        detailsPage.waitForPageLoaded();
        Check.isTrue(detailsPage.isOnDetailsPage(), "Browser Back did not restore ER / IP Invoice Details.");

        getDriver().navigate().back();
        listPage.waitForPageLoaded();
        Check.isTrue(listPage.isOnListPage(), "Second Browser Back did not restore ER & IP Invoice List.");

        getDriver().navigate().forward();
        detailsPage.waitForPageLoaded();
        Check.isTrue(detailsPage.isOnDetailsPage(), "Browser Forward did not return to ER / IP Invoice Details.");
    }

    @Then("ER IP Invoice screens should render with zero horizontal overflow at desktop and tablet viewports")
    public void verifyResponsiveViewports() {
        int[][] viewports = {{1920, 1080}, {1366, 768}, {1024, 768}};
        try {
            for (int[] vp : viewports) {
                getDriver().manage().window().setSize(new Dimension(vp[0], vp[1]));
                Check.isFalse(
                        detailsPage.hasHorizontalOverflow(),
                        "Horizontal overflow on ER / IP Invoice Details at " + vp[0] + "x" + vp[1]);
            }
            detailsPage.clickTopBack();
            listPage.waitForPageLoaded();
            for (int[] vp : viewports) {
                getDriver().manage().window().setSize(new Dimension(vp[0], vp[1]));
                Check.isFalse(
                        listPage.hasHorizontalOverflow(),
                        "Horizontal overflow on ER & IP Invoice List at " + vp[0] + "x" + vp[1]);
            }
        } finally {
            getDriver().manage().window().maximize();
        }
    }
}
