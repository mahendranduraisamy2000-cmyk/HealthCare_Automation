package com.egypt.page;

import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.egypt.utills.BaseClass;

/**
 * Page Object for ER / IP Invoice Details (/ip-invoice-billing) including:
 * - Invoice Header & Patient Details
 * - Diagnosis Accordion
 * - Invoice Transaction Details (line-item Discount % / Discount Amount + Update)
 * - Payment Details (Receipt + Advance Payment interlink)
 * - Invoice Calculation Summary (Discount By % Percentage / EGP Amount + Apply)
 * - Claim Authorization Modal (Send Authorization + AI Rule Check)
 * - Make Payment Modal
 * - Bottom Actions (Save, Print Invoice, Make Payment / Print Receipt, Cancel)
 */
public class ErIpInvoiceDetailsPage extends BaseClass {

    public static final String DETAILS_PATH = "/ip-invoice-billing";

    // ---------- Breadcrumb, Heading & Top Action ----------
    private static final By BREADCRUMB_ITEMS = By.cssSelector(".ant-breadcrumb li");
    private static final By PAGE_TITLE = By.cssSelector("main h3.themed-title");
    private static final By TOP_BACK_BTN = By.xpath("//main//button[@type='button' and normalize-space()='Back']");

    // ---------- Diagnosis Accordion ----------
    private static final By DIAGNOSIS_HEADER = By.cssSelector("main .ant-collapse-header");
    private static final By DIAGNOSIS_CONTENT = By.cssSelector("main .ant-collapse-content-box");

    // ---------- Tables (1 = Transaction Details, 2 = Payment Details) ----------
    private static final By ALL_MAIN_TABLES = By.cssSelector("main table");
    private static final By TRANSACTION_ROWS = By.xpath("(//main//table)[1]//tbody//tr[contains(@class,'ant-table-row')]");
    private static final By PAYMENT_ROWS = By.xpath("(//main//table)[2]//tbody//tr[contains(@class,'ant-table-row')]");

    // ---------- Section Action Buttons ----------
    private static final By SEND_AUTH_BTN = By.xpath("//main//button[contains(normalize-space(),'Send Authorization')]");
    private static final By ADVANCE_PAYMENT_BTN = By.xpath("//main//button[contains(normalize-space(),'Advance Payment')]");

    // ---------- Invoice-Level Discount By Controls ----------
    private static final By DISCOUNT_PCT_RADIO = By.cssSelector("main input.ant-radio-button-input[value='precentage']");
    private static final By DISCOUNT_AMT_RADIO = By.cssSelector("main input.ant-radio-button-input[value='amount']");
    private static final By DISCOUNT_VALUE_INPUT = By.cssSelector("main input.ip-discount-input");
    private static final By APPLY_DISCOUNT_BTN = By.xpath("//main//button[normalize-space()='Apply']");

    // ---------- Bottom Action Bar ----------
    private static final By SAVE_BTN = By.xpath("//main//button[normalize-space()='Save']");
    private static final By PRINT_INVOICE_BTN = By.xpath("//main//button[contains(normalize-space(),'Print Invoice')]");
    private static final By MAKE_PAYMENT_BTN = By.xpath("//main//button[contains(normalize-space(),'Make Payment')]");
    private static final By PRINT_RECEIPT_BTN = By.xpath("//main//button[contains(normalize-space(),'Print Receipt')]");
    private static final By CANCEL_BTN = By.xpath("//main//button[normalize-space()='Cancel']");

    // ---------- Claim Authorization Modal ----------
    private static final By VISIBLE_MODAL = By.cssSelector(".ant-modal-wrap:not([style*='display: none']) .ant-modal-content");
    private static final By MODAL_TITLE = By.cssSelector(".ant-modal-wrap:not([style*='display: none']) .ant-modal-title");
    private static final By MODAL_CLOSE_X = By.cssSelector(".ant-modal-wrap:not([style*='display: none']) button.ant-modal-close");
    private static final By AUTH_MODAL_HEADERS = By.cssSelector(".ant-modal-wrap:not([style*='display: none']) table thead th");
    private static final By AUTH_MODAL_ROWS = By.cssSelector(".ant-modal-wrap:not([style*='display: none']) table tbody tr.ant-table-row");
    private static final By AUTH_MODAL_SELECT_ALL = By.cssSelector(".ant-modal-wrap:not([style*='display: none']) table thead input[type='checkbox']");
    private static final By AUTH_MODAL_SEND_BTN = By.cssSelector(".ant-modal-wrap:not([style*='display: none']) button.ip-auth-btn-send");
    private static final By AUTH_MODAL_AI_BTN = By.cssSelector(".ant-modal-wrap:not([style*='display: none']) button.ip-auth-btn-ai");
    private static final By AUTH_MODAL_CANCEL_BTN = By.cssSelector(".ant-modal-wrap:not([style*='display: none']) button.ip-auth-btn-cancel");

    // ---------- Make Payment Modal (verified live DOM IDs) ----------
    private static final By PAY_MODAL_DATE = By.id("paymentDate");
    private static final By PAY_MODAL_DUE = By.id("totalDueAmt");
    private static final By PAY_MODAL_DISCOUNT = By.id("discountAmt");
    private static final By PAY_MODAL_ROUNDOFF = By.id("roundOff");
    private static final By PAY_MODAL_PAID_BY_PAT = By.id("paidByPatient");
    private static final By PAY_MODAL_NET_PAYABLE = By.id("netPayableAmt");
    private static final By PAY_MODAL_MODE = By.id("paymentMode");
    private static final By PAY_MODAL_SAVE_BTN = By.xpath(
            "//div[contains(@class,'ant-modal-wrap') and not(contains(@style,'display: none'))]//button[contains(normalize-space(),'Save Payment')]");
    private static final By PAY_MODAL_CANCEL_BTN = By.xpath(
            "//div[contains(@class,'ant-modal-wrap') and not(contains(@style,'display: none'))]//button[normalize-space()='Cancel']");

    // ---------- Generic Feedback & Loaders ----------
    private static final By OPEN_DROPDOWN = By.cssSelector(".ant-select-dropdown:not(.ant-select-dropdown-hidden)");
    private static final By LOADING_SPINNER = By.cssSelector(".ant-spin-spinning, main button.ant-btn-loading");
    private static final By FIELD_ERRORS = By.cssSelector(".ant-form-item-explain-error");
    private static final By TOAST_MESSAGES = By.cssSelector(
            ".ant-message-notice-content, .ant-notification-notice-message, .ant-notification-notice-description, .ant-alert-error .ant-alert-message, .ant-alert-warning .ant-alert-message, .ant-alert-success .ant-alert-message");

    private static final Pattern NUMBER_PATTERN = Pattern.compile("-?\\d+(?:\\.\\d+)?");

    private final WebDriver driver;
    private final WebDriverWait wait;

    public ErIpInvoiceDetailsPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    public void waitForPageLoaded() {
        wait.until(ExpectedConditions.urlContains(DETAILS_PATH));
        wait.until(ExpectedConditions.visibilityOfElementLocated(PAGE_TITLE));
        wait.until(d -> {
            try {
                if (d.findElements(ALL_MAIN_TABLES).size() < 2) return false;
                String text = d.findElement(By.cssSelector("main")).getText();
                return text.contains("Invoice Header")
                        && text.contains("Total Invoice Amount (EGP):")
                        && text.contains("Balance Due (EGP):")
                        && text.contains("PAYMENT ID");
            } catch (StaleElementReferenceException e) {
                return false;
            }
        });
        waitForLoadersToClear();
        installXhrHook();
    }

    public boolean isOnDetailsPage() {
        return driver.getCurrentUrl().contains(DETAILS_PATH)
                && !driver.findElements(PAGE_TITLE).isEmpty();
    }

    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }

    public String getPageHeading() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(PAGE_TITLE)).getText().trim();
    }

    public String getBreadcrumbText() {
        StringBuilder sb = new StringBuilder();
        for (WebElement li : driver.findElements(BREADCRUMB_ITEMS)) {
            String t = li.getText().trim();
            if (!t.isEmpty()) {
                if (sb.length() > 0) sb.append(" ");
                sb.append(t);
            }
        }
        return sb.toString();
    }

    public String getMainText() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("main"))).getText();
    }

    public boolean isBackButtonDisplayed() {
        return isElementVisible(TOP_BACK_BTN);
    }

    public boolean isMakePaymentButtonVisible() {
        return isElementVisible(MAKE_PAYMENT_BTN);
    }

    public boolean isPrintReceiptButtonVisible() {
        return isElementVisible(PRINT_RECEIPT_BTN);
    }

    /**
     * Checks that Invoice Header & Patient Details fields are displayed as read-only static text (not editable inputs).
     */
    public boolean areHeaderAndPatientDetailsReadOnly() {
        Object res = ((JavascriptExecutor) driver).executeScript(
            "var main = document.querySelector('main');" +
            "if (!main) return false;" +
            "var editable = Array.from(main.querySelectorAll('input, textarea, select')).filter(function(el) {" +
            "  if (el.disabled || el.readOnly || el.type === 'hidden') return false;" +
            "  if (el.closest('table')) return false;" +
            "  if (el.classList.contains('ip-discount-input')) return false;" +
            "  if (el.classList.contains('ant-radio-button-input')) return false;" +
            "  return true;" +
            "});" +
            "return editable.length === 0;");
        return Boolean.TRUE.equals(res);
    }

    // ---------- Diagnosis Accordion ----------
    public boolean isDiagnosisExpanded() {
        WebElement hdr = wait.until(ExpectedConditions.visibilityOfElementLocated(DIAGNOSIS_HEADER));
        return "true".equalsIgnoreCase(hdr.getDomAttribute("aria-expanded"));
    }

    public String toggleDiagnosisAccordion() {
        boolean wasExpanded = isDiagnosisExpanded();
        WebElement hdr = wait.until(ExpectedConditions.elementToBeClickable(DIAGNOSIS_HEADER));
        safeClickElement(hdr);
        wait.until(d -> isDiagnosisExpanded() != wasExpanded);
        if (isDiagnosisExpanded()) {
            try {
                return wait.until(d -> {
                    try {
                        List<WebElement> boxes = d.findElements(DIAGNOSIS_CONTENT);
                        if (boxes.isEmpty()) {
                            return null;
                        }
                        String text = boxes.get(0).getText().trim();
                        return text.isEmpty() ? null : text;
                    } catch (StaleElementReferenceException e) {
                        return null;
                    }
                });
            } catch (TimeoutException ignored) {
                List<WebElement> boxes = driver.findElements(DIAGNOSIS_CONTENT);
                return boxes.isEmpty() ? "" : boxes.get(0).getText().trim();
            }
        }
        return "";
    }

    // ---------- Transaction Details Table ----------
    public List<String> getTransactionTableHeaders() {
        List<WebElement> tables = driver.findElements(ALL_MAIN_TABLES);
        List<String> headers = new ArrayList<>();
        if (!tables.isEmpty()) {
            for (WebElement th : tables.get(0).findElements(By.cssSelector("thead th"))) {
                headers.add(th.getText().trim());
            }
        }
        return headers;
    }

    public int getTransactionRowCount() {
        return driver.findElements(TRANSACTION_ROWS).size();
    }

    public List<Map<String, String>> getTransactionRows() {
        List<Map<String, String>> list = new ArrayList<>();
        for (int attempt = 0; attempt < 4; attempt++) {
            try {
                list.clear();
                List<WebElement> rows = driver.findElements(TRANSACTION_ROWS);
                for (WebElement tr : rows) {
                    List<WebElement> tds = tr.findElements(By.tagName("td"));
                    if (tds.size() >= 11) {
                        Map<String, String> m = new LinkedHashMap<>();
                        m.put("sno", tds.get(0).getText().trim());
                        m.put("date", tds.get(1).getText().trim());
                        m.put("code", tds.get(2).getText().trim());
                        m.put("description", tds.get(3).getText().trim());
                        m.put("quantity", tds.get(4).getText().trim());
                        m.put("rate", tds.get(5).getText().trim());
                        m.put("totalRate", tds.get(6).getText().trim());

                        List<WebElement> pctInputs = tds.get(7).findElements(By.tagName("input"));
                        List<WebElement> amtInputs = tds.get(8).findElements(By.tagName("input"));
                        m.put("discountPct", pctInputs.isEmpty() ? tds.get(7).getText().trim() : safeVal(pctInputs.get(0)));
                        m.put("discountAmt", amtInputs.isEmpty() ? tds.get(8).getText().trim() : safeVal(amtInputs.get(0)));
                        m.put("netAmount", tds.get(9).getText().trim());
                        m.put("hasUpdateBtn", tds.get(10).findElements(By.xpath(".//button[normalize-space()='Update']")).isEmpty()
                                ? "false" : "true");
                        list.add(m);
                    }
                }
                return list;
            } catch (StaleElementReferenceException ignored) {
                waitForLoadersToClear();
            }
        }
        return list;
    }

    public void setRowDiscountPercent(int rowIndex, String percentValue) {
        for (int attempt = 0; attempt < 3; attempt++) {
            try {
                WebElement row = getTransactionRowElement(rowIndex);
                WebElement input = row.findElements(By.tagName("td")).get(7).findElement(By.tagName("input"));
                clearAndType(input, percentValue);
                return;
            } catch (StaleElementReferenceException ignored) {
                waitForLoadersToClear();
            }
        }
    }

    public void setRowDiscountAmount(int rowIndex, String amountValue) {
        for (int attempt = 0; attempt < 3; attempt++) {
            try {
                WebElement row = getTransactionRowElement(rowIndex);
                WebElement input = row.findElements(By.tagName("td")).get(8).findElement(By.tagName("input"));
                clearAndType(input, amountValue);
                return;
            } catch (StaleElementReferenceException ignored) {
                waitForLoadersToClear();
            }
        }
    }

    public void clickRowUpdate(int rowIndex) {
        installXhrHook();
        long beforeSeq = readDoneSeq();
        WebElement row = getTransactionRowElement(rowIndex);
        WebElement btn = row.findElement(By.xpath(".//button[normalize-space()='Update']"));
        safeClickElement(btn);
        waitForNetworkSettle(beforeSeq);
    }

    public void doubleClickRowUpdate(int rowIndex) {
        installXhrHook();
        long beforeSeq = readDoneSeq();
        WebElement row = getTransactionRowElement(rowIndex);
        WebElement btn = row.findElement(By.xpath(".//button[normalize-space()='Update']"));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", btn);
        ((JavascriptExecutor) driver).executeScript("arguments[0].click(); arguments[0].click();", btn);
        waitForNetworkSettle(beforeSeq);
    }

    // ---------- Payment Details Table ----------
    public List<String> getPaymentTableHeaders() {
        List<WebElement> tables = driver.findElements(ALL_MAIN_TABLES);
        List<String> headers = new ArrayList<>();
        if (tables.size() >= 2) {
            for (WebElement th : tables.get(1).findElements(By.cssSelector("thead th"))) {
                headers.add(th.getText().trim());
            }
        }
        return headers;
    }

    public List<Map<String, String>> getPaymentRows() {
        List<Map<String, String>> list = new ArrayList<>();
        for (int attempt = 0; attempt < 4; attempt++) {
            try {
                list.clear();
                List<WebElement> rows = driver.findElements(PAYMENT_ROWS);
                for (WebElement tr : rows) {
                    List<WebElement> tds = tr.findElements(By.tagName("td"));
                    if (tds.size() >= 6) {
                        Map<String, String> m = new LinkedHashMap<>();
                        m.put("paymentId", tds.get(0).getText().trim());
                        m.put("paymentDate", tds.get(1).getText().trim());
                        m.put("mode", tds.get(2).getText().trim());
                        m.put("paidAmt", tds.get(3).getText().trim());
                        m.put("applied", tds.get(4).getText().trim());
                        m.put("hasReceiptBtn", tds.get(5).findElements(By.xpath(".//button[normalize-space()='Receipt']")).isEmpty()
                                ? "false" : "true");
                        list.add(m);
                    }
                }
                return list;
            } catch (StaleElementReferenceException ignored) {
                waitForLoadersToClear();
            }
        }
        return list;
    }

    /**
     * Clicks Receipt button on a Payment Details row with print/window hook so headless/headed print dialog does not block.
     */
    public Map<String, Object> clickPaymentReceipt(int rowIndex) {
        installPrintAndPopupHooks();
        Set<String> beforeHandles = driver.getWindowHandles();
        List<WebElement> rows = driver.findElements(PAYMENT_ROWS);
        WebElement btn = rows.get(rowIndex).findElement(By.xpath(".//button[normalize-space()='Receipt']"));
        safeClickElement(btn);
        return inspectPrintOrPopupResult(beforeHandles);
    }

    public void clickAdvancePayment() {
        safeClick(ADVANCE_PAYMENT_BTN);
        wait.until(ExpectedConditions.urlContains(ErIpAdvancePaymentPage.COPAY_CREATE_PATH));
    }

    // ---------- Invoice-Level Discount By ----------
    public void selectDiscountByPercentage() {
        WebElement radio = wait.until(ExpectedConditions.presenceOfElementLocated(DISCOUNT_PCT_RADIO));
        WebElement label = radio.findElement(By.xpath("./ancestor::label[1]"));
        safeClickElement(label);
    }

    public void selectDiscountByEgpAmount() {
        WebElement radio = wait.until(ExpectedConditions.presenceOfElementLocated(DISCOUNT_AMT_RADIO));
        WebElement label = radio.findElement(By.xpath("./ancestor::label[1]"));
        safeClickElement(label);
    }

    public void enterInvoiceDiscountValue(String value) {
        WebElement input = wait.until(ExpectedConditions.visibilityOfElementLocated(DISCOUNT_VALUE_INPUT));
        clearAndType(input, value);
    }

    public String getInvoiceDiscountValue() {
        WebElement input = wait.until(ExpectedConditions.visibilityOfElementLocated(DISCOUNT_VALUE_INPUT));
        return safeVal(input);
    }

    public boolean isApplyDiscountEnabled() {
        WebElement btn = wait.until(ExpectedConditions.presenceOfElementLocated(APPLY_DISCOUNT_BTN));
        return btn.isEnabled();
    }

    public void clickApplyDiscount() {
        installXhrHook();
        long beforeSeq = readDoneSeq();
        WebElement btn = wait.until(ExpectedConditions.presenceOfElementLocated(APPLY_DISCOUNT_BTN));
        if (btn.isEnabled()) {
            safeClickElement(btn);
            waitForNetworkSettle(beforeSeq);
        }
    }

    public void doubleClickApplyDiscount() {
        installXhrHook();
        long beforeSeq = readDoneSeq();
        WebElement btn = wait.until(ExpectedConditions.presenceOfElementLocated(APPLY_DISCOUNT_BTN));
        if (btn.isEnabled()) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click(); arguments[0].click();", btn);
            waitForNetworkSettle(beforeSeq);
        }
    }

    // ---------- Financial Summary ----------
    public Map<String, Double> getSummaryTotals() {
        Map<String, Double> map = new LinkedHashMap<>();
        String text = getMainText();
        map.put("totalInvoice", extractSummaryAmount(text, "Total Invoice Amount (EGP):"));
        map.put("totalDiscount", extractSummaryAmount(text, "Total Discount (EGP):"));
        map.put("finalInvoice", extractSummaryAmount(text, "Final Invoice Amount (EGP):"));
        map.put("paidByInsurance", extractSummaryAmount(text, "Paid By Insurance (EGP):"));
        map.put("adjustment", extractSummaryAmount(text, "Adjustment (EGP):"));
        map.put("paidByPatient", extractSummaryAmount(text, "Paid By Patient (EGP):"));
        map.put("roundOff", extractSummaryAmount(text, "Round Off (EGP):"));
        map.put("balanceDue", extractSummaryAmount(text, "Balance Due (EGP):"));
        return map;
    }

    private double extractSummaryAmount(String pageText, String label) {
        int idx = pageText.indexOf(label);
        if (idx < 0) return 0.0;
        String tail = pageText.substring(idx + label.length()).trim();
        Matcher m = NUMBER_PATTERN.matcher(tail);
        if (m.find()) {
            return Double.parseDouble(m.group());
        }
        return 0.0;
    }

    // ---------- Bottom Bar Actions ----------
    public void clickSave() {
        installXhrHook();
        long beforeSeq = readDoneSeq();
        safeClick(SAVE_BTN);
        waitForNetworkSettle(beforeSeq);
    }

    public void doubleClickSave() {
        installXhrHook();
        long beforeSeq = readDoneSeq();
        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(SAVE_BTN));
        ((JavascriptExecutor) driver).executeScript("arguments[0].click(); arguments[0].click();", btn);
        waitForNetworkSettle(beforeSeq);
    }

    public Map<String, Object> clickPrintInvoice() {
        installPrintAndPopupHooks();
        Set<String> beforeHandles = driver.getWindowHandles();
        safeClick(PRINT_INVOICE_BTN);
        return inspectPrintOrPopupResult(beforeHandles);
    }

    public void clickTopBack() {
        safeClick(TOP_BACK_BTN);
        wait.until(ExpectedConditions.urlContains(ErIpInvoiceListPage.LIST_PATH));
    }

    public void clickBottomCancel() {
        safeClick(CANCEL_BTN);
        wait.until(ExpectedConditions.urlContains(ErIpInvoiceListPage.LIST_PATH));
    }

    // ---------- Claim Authorization Modal ----------
    public void openClaimAuthorizationModal() {
        safeClick(SEND_AUTH_BTN);
        wait.until(ExpectedConditions.visibilityOfElementLocated(VISIBLE_MODAL));
    }

    public boolean isAnyModalOpen() {
        try {
            Object res = ((JavascriptExecutor) driver).executeScript(
                "return Array.from(document.querySelectorAll('.ant-modal-wrap')).some(function(w) {" +
                "  var cs = getComputedStyle(w);" +
                "  if (cs.display === 'none' || cs.visibility === 'hidden') return false;" +
                "  var m = w.querySelector('.ant-modal');" +
                "  if (!m) return false;" +
                "  var mcs = getComputedStyle(m);" +
                "  return parseFloat(mcs.opacity || '1') > 0.2 && !m.className.includes('leave');" +
                "});");
            return Boolean.TRUE.equals(res);
        } catch (Exception e) {
            return false;
        }
    }

    public String getVisibleModalTitle() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(MODAL_TITLE)).getText().trim();
    }

    public List<String> getAuthModalHeaders() {
        List<String> headers = new ArrayList<>();
        for (WebElement th : driver.findElements(AUTH_MODAL_HEADERS)) {
            headers.add(th.getText().trim());
        }
        return headers;
    }

    public int getAuthModalRowCount() {
        return driver.findElements(AUTH_MODAL_ROWS).size();
    }

    public boolean hasAuthModalActionButtons() {
        return isElementVisible(AUTH_MODAL_SEND_BTN)
                && isElementVisible(AUTH_MODAL_AI_BTN)
                && isElementVisible(AUTH_MODAL_CANCEL_BTN);
    }

    public void toggleAuthModalSelectAll() {
        WebElement cb = wait.until(ExpectedConditions.presenceOfElementLocated(AUTH_MODAL_SELECT_ALL));
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", cb);
    }

    public int getSelectableAuthRowCount() {
        int count = 0;
        for (WebElement tr : driver.findElements(AUTH_MODAL_ROWS)) {
            List<WebElement> cbs = tr.findElements(By.cssSelector("td:nth-child(1) input[type='checkbox']"));
            if (!cbs.isEmpty() && cbs.get(0).isEnabled()) count++;
        }
        return count;
    }

    public void closeAllVisibleModals() {
        for (int i = 0; i < 4 && isAnyModalOpen(); i++) {
            List<WebElement> dismissBtns = driver.findElements(By.xpath(
                    "//div[contains(@class,'ant-modal-wrap') and not(contains(@style,'display: none'))]"
                    + "//button[contains(@class,'ip-auth-btn-cancel') or normalize-space()='Cancel' or normalize-space()='Close' or normalize-space()='OK' or contains(@class,'ant-modal-close')]"));
            if (!dismissBtns.isEmpty()) {
                WebElement topBtn = dismissBtns.get(dismissBtns.size() - 1);
                ((JavascriptExecutor) driver).executeScript("arguments[0].click();", topBtn);
            } else {
                new Actions(driver).sendKeys(Keys.ESCAPE).perform();
            }
            try {
                new WebDriverWait(driver, Duration.ofSeconds(6)).until(d -> !isAnyModalOpen());
            } catch (TimeoutException ignored) {
                new Actions(driver).sendKeys(Keys.ESCAPE).perform();
            }
        }
    }

    public boolean isAuthModalSelectAllDisplayed() {
        List<WebElement> els = driver.findElements(AUTH_MODAL_SELECT_ALL);
        return !els.isEmpty();
    }

    public int getCheckedAuthRowCount() {
        int count = 0;
        for (WebElement tr : driver.findElements(AUTH_MODAL_ROWS)) {
            List<WebElement> cbs = tr.findElements(By.cssSelector("td:nth-child(1) input[type='checkbox']"));
            if (!cbs.isEmpty() && cbs.get(0).isSelected()) count++;
        }
        return count;
    }

    public boolean toggleFirstSelectableAuthRowCheckbox() {
        for (WebElement tr : driver.findElements(AUTH_MODAL_ROWS)) {
            List<WebElement> cbs = tr.findElements(By.cssSelector("td:nth-child(1) input[type='checkbox']"));
            if (!cbs.isEmpty() && cbs.get(0).isEnabled()) {
                ((JavascriptExecutor) driver).executeScript("arguments[0].click();", cbs.get(0));
                return true;
            }
        }
        return false;
    }

    public void toggleAuthRowCheckbox(int rowIndex) {
        List<WebElement> rows = driver.findElements(AUTH_MODAL_ROWS);
        List<WebElement> cbs = rows.get(rowIndex).findElements(By.cssSelector("td:nth-child(1) input[type='checkbox']"));
        if (!cbs.isEmpty()) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", cbs.get(0));
        }
    }

    public boolean toggleAuthRowDiagCheckbox(int rowIndex) {
        List<WebElement> rows = driver.findElements(AUTH_MODAL_ROWS);
        WebElement cb = rows.get(rowIndex).findElement(By.cssSelector("td:nth-child(7) input[type='checkbox']"));
        boolean before = cb.isSelected();
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", cb);
        return cb.isSelected() != before;
    }

    public void clickAuthModalSendAuthorization() {
        installXhrHook();
        long beforeSeq = readDoneSeq();
        safeClick(AUTH_MODAL_SEND_BTN);
        waitForNetworkSettle(beforeSeq);
    }

    public void clickAuthModalAiRuleCheck() {
        installXhrHook();
        long beforeSeq = readDoneSeq();
        safeClick(AUTH_MODAL_AI_BTN);
        waitForNetworkSettle(beforeSeq);
    }

    public void closeAuthModalViaCancel() {
        safeClick(AUTH_MODAL_CANCEL_BTN);
        wait.until(ExpectedConditions.invisibilityOfElementLocated(VISIBLE_MODAL));
    }

    public void closeVisibleModalViaX() {
        safeClick(MODAL_CLOSE_X);
        wait.until(ExpectedConditions.invisibilityOfElementLocated(VISIBLE_MODAL));
    }

    // ---------- Make Payment Modal ----------
    public void openMakePaymentModal() {
        safeClick(MAKE_PAYMENT_BTN);
        wait.until(ExpectedConditions.visibilityOfElementLocated(PAY_MODAL_NET_PAYABLE));
    }

    public Map<String, String> getMakePaymentModalFields() {
        Map<String, String> fields = new LinkedHashMap<>();
        fields.put("paymentDate", safeVal(wait.until(ExpectedConditions.visibilityOfElementLocated(PAY_MODAL_DATE))));
        fields.put("totalDueAmt", safeVal(wait.until(ExpectedConditions.visibilityOfElementLocated(PAY_MODAL_DUE))));
        fields.put("discountAmt", safeVal(wait.until(ExpectedConditions.visibilityOfElementLocated(PAY_MODAL_DISCOUNT))));
        fields.put("roundOff", safeVal(wait.until(ExpectedConditions.visibilityOfElementLocated(PAY_MODAL_ROUNDOFF))));
        fields.put("paidByPatient", safeVal(wait.until(ExpectedConditions.visibilityOfElementLocated(PAY_MODAL_PAID_BY_PAT))));
        fields.put("netPayableAmt", safeVal(wait.until(ExpectedConditions.visibilityOfElementLocated(PAY_MODAL_NET_PAYABLE))));
        return fields;
    }

    public List<String> getPaymentModeOptionsInModal() {
        WebElement input = wait.until(ExpectedConditions.presenceOfElementLocated(PAY_MODAL_MODE));
        WebElement selector = input.findElement(By.xpath("./ancestor::div[contains(@class,'ant-select-selector')][1]"));
        safeClickElement(selector);
        WebElement dropdown = wait.until(ExpectedConditions.visibilityOfElementLocated(OPEN_DROPDOWN));
        List<String> opts = new ArrayList<>();
        for (WebElement opt : dropdown.findElements(By.cssSelector(".ant-select-item-option"))) {
            String t = opt.getText().trim();
            if (!t.isEmpty()) opts.add(t);
        }
        new Actions(driver).sendKeys(Keys.ESCAPE).perform();
        wait.until(ExpectedConditions.invisibilityOfElementLocated(OPEN_DROPDOWN));
        return opts;
    }

    public void selectPaymentModeInModal(String mode) {
        WebElement input = wait.until(ExpectedConditions.presenceOfElementLocated(PAY_MODAL_MODE));
        WebElement selector = input.findElement(By.xpath("./ancestor::div[contains(@class,'ant-select-selector')][1]"));
        safeClickElement(selector);
        WebElement dropdown = wait.until(ExpectedConditions.visibilityOfElementLocated(OPEN_DROPDOWN));
        for (WebElement opt : dropdown.findElements(By.cssSelector(".ant-select-item-option"))) {
            if (opt.getText().trim().equalsIgnoreCase(mode)) {
                safeClickElement(opt);
                wait.until(ExpectedConditions.invisibilityOfElementLocated(OPEN_DROPDOWN));
                return;
            }
        }
        new Actions(driver).sendKeys(Keys.ESCAPE).perform();
    }

    public void closeMakePaymentModal() {
        safeClick(PAY_MODAL_CANCEL_BTN);
        wait.until(ExpectedConditions.invisibilityOfElementLocated(VISIBLE_MODAL));
    }

    // ---------- Feedback & Health ----------
    public String getToastOrAlertText() {
        StringBuilder sb = new StringBuilder();
        for (WebElement e : driver.findElements(TOAST_MESSAGES)) {
            try {
                if (e.isDisplayed()) {
                    String t = e.getText().trim();
                    if (!t.isEmpty()) {
                        if (sb.length() > 0) sb.append(" | ");
                        sb.append(t);
                    }
                }
            } catch (StaleElementReferenceException ignored) {
            }
        }
        return sb.toString();
    }

    public List<String> getFieldValidationErrors() {
        List<String> errs = new ArrayList<>();
        for (WebElement e : driver.findElements(FIELD_ERRORS)) {
            if (e.isDisplayed() && !e.getText().trim().isEmpty()) {
                errs.add(e.getText().trim());
            }
        }
        return errs;
    }

    public boolean hasUnexpectedJsAlert() {
        try {
            Alert alert = driver.switchTo().alert();
            alert.dismiss();
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public boolean hasHorizontalOverflow() {
        Object res = ((JavascriptExecutor) driver).executeScript(
                "return document.documentElement.scrollWidth > (window.innerWidth + 24);");
        return Boolean.TRUE.equals(res);
    }

    // ---------- Internal Helpers ----------
    private WebElement getTransactionRowElement(int rowIndex) {
        List<WebElement> rows = wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(TRANSACTION_ROWS));
        if (rowIndex < 0 || rowIndex >= rows.size()) {
            throw new IllegalArgumentException("Transaction row index " + rowIndex + " out of bounds for " + rows.size());
        }
        return rows.get(rowIndex);
    }

    private void clearAndType(WebElement input, String value) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", input);
        try {
            input.click();
        } catch (ElementClickInterceptedException e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].focus(); arguments[0].click();", input);
        }
        input.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        if (value != null && !value.isEmpty()) {
            input.sendKeys(value);
        }
        input.sendKeys(Keys.TAB);
    }

    private String safeVal(WebElement el) {
        String v = el.getDomProperty("value");
        return v == null ? "" : v.trim();
    }

    private void installPrintAndPopupHooks() {
        ((JavascriptExecutor) driver).executeScript(
            "window.__printCalled = false;" +
            "window.__openedUrls = [];" +
            "window.__capturedPrintHtml = '';" +
            "window.__capturedBlobs = [];" +
            "window.print = function() { window.__printCalled = true; };" +
            "if (!window.__origCreateObjectURL && window.URL && window.URL.createObjectURL) {" +
            "  window.__origCreateObjectURL = window.URL.createObjectURL.bind(window.URL);" +
            "  window.URL.createObjectURL = function(obj) {" +
            "    try { window.__capturedBlobs.push({ type: obj && obj.type ? obj.type : '', size: obj && obj.size ? obj.size : 0 }); } catch(e){}" +
            "    return window.__origCreateObjectURL(obj);" +
            "  };" +
            "}" +
            "if (!window.__origOpenFn) { window.__origOpenFn = window.open; }" +
            "window.open = function(u) {" +
            "  window.__openedUrls.push(u || 'about:blank');" +
            "  return {" +
            "    document: {" +
            "      open: function(){}," +
            "      write: function(s){ window.__capturedPrintHtml += String(s || ''); }," +
            "      writeln: function(s){ window.__capturedPrintHtml += String(s || '') + '\\n'; }," +
            "      close: function(){}" +
            "    }," +
            "    focus: function(){}," +
            "    print: function(){ window.__printCalled = true; }," +
            "    close: function(){}" +
            "  };" +
            "};");
    }

    private Map<String, Object> inspectPrintOrPopupResult(Set<String> beforeHandles) {
        Map<String, Object> res = new LinkedHashMap<>();
        try {
            new WebDriverWait(driver, Duration.ofSeconds(8)).until(d -> {
                Boolean printed = (Boolean) ((JavascriptExecutor) d).executeScript("return !!window.__printCalled;");
                Number opened = (Number) ((JavascriptExecutor) d).executeScript("return (window.__openedUrls || []).length;");
                Number htmlLen = (Number) ((JavascriptExecutor) d).executeScript("return (window.__capturedPrintHtml || '').length;");
                Number blobLen = (Number) ((JavascriptExecutor) d).executeScript("return (window.__capturedBlobs || []).length;");
                boolean newWin = d.getWindowHandles().size() > beforeHandles.size();
                boolean modal = isElementVisible(VISIBLE_MODAL);
                return Boolean.TRUE.equals(printed)
                        || (opened != null && opened.intValue() > 0)
                        || (htmlLen != null && htmlLen.intValue() > 0)
                        || (blobLen != null && blobLen.intValue() > 0)
                        || newWin
                        || modal;
            });
        } catch (TimeoutException ignored) {
        }
        // Wait briefly for any async popup document.write or modal body hydration to finish (explicit wait, zero Thread.sleep)
        try {
            new WebDriverWait(driver, Duration.ofSeconds(3)).until(d -> {
                Boolean ready = (Boolean) ((JavascriptExecutor) d).executeScript(
                        "return (window.__capturedPrintHtml || '').length > 40" +
                        "  || (window.__capturedBlobs || []).length > 0" +
                        "  || Array.from(document.querySelectorAll('.ant-modal-content')).some(function(m){" +
                        "       var cs = getComputedStyle(m); return cs.display !== 'none' && (m.innerText || '').trim().length > 40;" +
                        "     })" +
                        "  || Array.from(document.querySelectorAll('iframe')).some(function(f){" +
                        "       try { return (f.contentDocument && f.contentDocument.body && f.contentDocument.body.innerText || '').trim().length > 40; } catch(e){ return false; }" +
                        "     });");
                return Boolean.TRUE.equals(ready);
            });
        } catch (TimeoutException ignored) {
        }

        Boolean printed = (Boolean) ((JavascriptExecutor) driver).executeScript("return !!window.__printCalled;");
        @SuppressWarnings("unchecked")
        List<String> urls = (List<String>) ((JavascriptExecutor) driver).executeScript("return window.__openedUrls || [];");
        String capturedHtml = String.valueOf(((JavascriptExecutor) driver).executeScript("return window.__capturedPrintHtml || '';"));
        String capturedHtmlText = String.valueOf(((JavascriptExecutor) driver).executeScript(
                "var h = window.__capturedPrintHtml || '';" +
                "if (!h) return '';" +
                "var d = document.createElement('div'); d.innerHTML = h;" +
                "d.querySelectorAll('script,style').forEach(function(n){ n.remove(); });" +
                "return (d.innerText || d.textContent || '').replace(/\\s+/g, ' ').trim();"));
        String iframeText = String.valueOf(((JavascriptExecutor) driver).executeScript(
                "var out = [];" +
                "document.querySelectorAll('iframe').forEach(function(f){" +
                "  try { var t = (f.contentDocument && f.contentDocument.body && f.contentDocument.body.innerText || '').replace(/\\s+/g, ' ').trim(); if (t) out.push(t); } catch(e){}" +
                "});" +
                "return out.join(' | ');"));
        String blobSummary = String.valueOf(((JavascriptExecutor) driver).executeScript(
                "return JSON.stringify(window.__capturedBlobs || []);"));
        boolean modalOpen = isElementVisible(VISIBLE_MODAL);
        String modalContent = modalOpen ? driver.findElement(VISIBLE_MODAL).getText().replaceAll("\\s+", " ").trim() : "";

        String combinedText = !capturedHtmlText.isEmpty() ? capturedHtmlText
                : (!modalContent.isEmpty() ? modalContent : iframeText);

        res.put("printCalled", Boolean.TRUE.equals(printed));
        res.put("openedUrls", urls == null ? List.of() : urls);
        res.put("modalOpen", modalOpen);
        res.put("modalContent", modalContent);
        res.put("capturedHtml", capturedHtml);
        res.put("capturedText", combinedText);
        res.put("iframeText", iframeText);
        res.put("blobSummary", blobSummary);
        res.put("newWindowOpened", driver.getWindowHandles().size() > beforeHandles.size());
        if (urls != null && !urls.isEmpty() && !urls.get(0).equals("about:blank")) {
            res.putAll(fetchOpenedPdfMetadata(urls.get(0)));
        }
        return res;
    }

    /**
     * Fetches the PDF endpoint opened by Print Invoice / Receipt inside the authenticated browser context
     * and validates HTTP status, Content-Type, byte size, and %PDF- magic header (zero token logging).
     */
    @SuppressWarnings("unchecked")
    private Map<String, Object> fetchOpenedPdfMetadata(String url) {
        Map<String, Object> meta = new LinkedHashMap<>();
        try {
            Object raw = ((JavascriptExecutor) driver).executeAsyncScript(
                "var u = arguments[0]; var cb = arguments[arguments.length - 1];" +
                "fetch(u, { credentials: 'include' }).then(function(r) {" +
                "  var status = r.status; var ct = r.headers.get('content-type') || '';" +
                "  return r.arrayBuffer().then(function(buf) {" +
                "    var bytes = new Uint8Array(buf);" +
                "    var hdr = ''; for (var i = 0; i < Math.min(8, bytes.length); i++) hdr += String.fromCharCode(bytes[i]);" +
                "    cb({ pdfStatus: status, pdfContentType: ct, pdfBytes: bytes.length, pdfHeader: hdr });" +
                "  });" +
                "}).catch(function(e) { cb({ pdfStatus: -1, pdfContentType: '', pdfBytes: 0, pdfHeader: 'ERR:' + e.message }); });",
                url);
            if (raw instanceof Map) {
                meta.putAll((Map<String, Object>) raw);
            }
        } catch (Exception e) {
            meta.put("pdfStatus", -1);
            meta.put("pdfContentType", "");
            meta.put("pdfBytes", 0);
            meta.put("pdfHeader", "ERR:" + e.getMessage());
        }
        return meta;
    }

    private void safeClick(By locator) {
        WebElement el = wait.until(ExpectedConditions.elementToBeClickable(locator));
        safeClickElement(el);
    }

    private void safeClickElement(WebElement el) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", el);
        try {
            el.click();
        } catch (ElementClickInterceptedException e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", el);
        }
    }

    private boolean isElementVisible(By locator) {
        try {
            List<WebElement> els = driver.findElements(locator);
            return !els.isEmpty() && els.get(0).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    private void waitForLoadersToClear() {
        try {
            wait.until(ExpectedConditions.invisibilityOfElementLocated(LOADING_SPINNER));
        } catch (TimeoutException ignored) {
        }
    }

    private void installXhrHook() {
        ((JavascriptExecutor) driver).executeScript(
            "if (!window.__erIpDetHook) {" +
            "  window.__erIpDetHook = true;" +
            "  window.__erIpDetPending = 0;" +
            "  window.__erIpDetDoneSeq = 0;" +
            "  var origOpen = XMLHttpRequest.prototype.open;" +
            "  var origSend = XMLHttpRequest.prototype.send;" +
            "  XMLHttpRequest.prototype.open = function() { this.__track = true; return origOpen.apply(this, arguments); };" +
            "  XMLHttpRequest.prototype.send = function() {" +
            "    if (this.__track) { window.__erIpDetPending++; this.addEventListener('loadend', function() { window.__erIpDetPending = Math.max(0, window.__erIpDetPending - 1); window.__erIpDetDoneSeq++; }); }" +
            "    return origSend.apply(this, arguments);" +
            "  };" +
            "  if (window.fetch) {" +
            "    var origFetch = window.fetch;" +
            "    window.fetch = function() {" +
            "      window.__erIpDetPending++;" +
            "      return origFetch.apply(this, arguments).finally(function() { window.__erIpDetPending = Math.max(0, window.__erIpDetPending - 1); window.__erIpDetDoneSeq++; });" +
            "    };" +
            "  }" +
            "}");
    }

    private long readDoneSeq() {
        Object o = ((JavascriptExecutor) driver).executeScript("return window.__erIpDetDoneSeq || 0;");
        return o instanceof Number ? ((Number) o).longValue() : 0L;
    }

    private void waitForNetworkSettle(long beforeSeq) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(10)).until(d -> {
                Object res = ((JavascriptExecutor) d).executeScript(
                        "return (window.__erIpDetDoneSeq || 0) > arguments[0] && (window.__erIpDetPending || 0) === 0;",
                        beforeSeq);
                return Boolean.TRUE.equals(res);
            });
        } catch (TimeoutException ignored) {
        }
        waitForLoadersToClear();
    }
}
