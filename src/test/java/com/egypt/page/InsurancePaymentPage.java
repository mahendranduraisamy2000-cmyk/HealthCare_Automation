package com.egypt.page;

import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.egypt.utills.BaseClass;
import com.egypt.utills.UiSync;

/**
 * Page Object for Billing Details -> Insurance Payment ("Payment Line Item Posting", /payment/new).
 * Locators verified against the live QA DOM. Uses explicit waits only (no Thread.sleep) and the
 * optional {@link UiSync#pace()} after meaningful actions.
 */
public class InsurancePaymentPage extends BaseClass {

    // ---------- Navigation & headings ----------
    private static final By BILLING_DETAILS_MENU =
            By.xpath("//span[contains(@class,'sidebar-label') and normalize-space()='Billing Details']");
    private static final By INSURANCE_PAYMENT_LINK = By.cssSelector("a.submenu-item[href$='/payment/new']");
    private static final By PAGE_HEADING = By.cssSelector("h2.payment-new-main-title");
    private static final By POST_PAYMENT_TITLE =
            By.xpath("//div[contains(@class,'ant-card-head-title') and contains(normalize-space(),'Post Payment')]");

    // ---------- Search section ----------
    public static final String FIRST_NAME = "firstName";
    public static final String LAST_NAME = "lastName";
    public static final String PATIENT_ID = "pid";
    public static final String CLAIM_ID = "claimId";
    public static final String PATIENT_NAME = "patientName";
    public static final String DOS_FROM = "dosFrom";
    public static final String DOS_TO = "dosTo";

    // ---------- Post Payment section ----------
    public static final String FOR_CLAIM_NO = "lineclaimId";
    public static final String LINE_NO = "claimservid";
    public static final String ALLOWED_PER_CONTRACT = "allowedContract";
    public static final String RENDERING_PHYSICIAN = "renderingPhysician";
    public static final String PRODUCTION_PHYSICIAN = "productionPhysician";
    public static final String PRIMARY_INSURANCE = "primaryInsurance";
    public static final String SECONDARY_INSURANCE = "secondaryInsurance";
    public static final String DEPOSIT_DATE = "depdate";
    public static final String CLAIM_AMOUNT = "ipogamt";
    public static final String OUTSTANDING_BALANCE = "ipcuamt";
    public static final String ALLOWED_AMOUNT = "insalamt";
    public static final String PAID_AMOUNT = "pamt";
    public static final String PATIENT_COPAY = "copay";
    public static final String PAYMENT_COMMENTS = "comments";
    public static final String ADJUSTMENT = "adjus";
    public static final String BALANCE_DUE = "nbal";
    public static final String DENIAL_CODE = "deniedcode";
    public static final String DENIAL_REASON = "denialReason";
    public static final String STAFF_COMMENTS = "staffComments";

    /** Display name -> element id for the editable amount fields. */
    public static final Map<String, String> AMOUNT_FIELDS = new LinkedHashMap<>();
    /** Display name -> element id for fields that should be protected (read-only). */
    public static final Map<String, String> PROTECTED_FIELDS = new LinkedHashMap<>();

    static {
        AMOUNT_FIELDS.put("Allowed Amount", ALLOWED_AMOUNT);
        AMOUNT_FIELDS.put("Paid Amount", PAID_AMOUNT);
        AMOUNT_FIELDS.put("Patient Co-Pay", PATIENT_COPAY);

        PROTECTED_FIELDS.put("Patient Name", PATIENT_NAME);
        PROTECTED_FIELDS.put("For Claim No", FOR_CLAIM_NO);
        PROTECTED_FIELDS.put("Line No", LINE_NO);
        PROTECTED_FIELDS.put("Allowed Per Contract", ALLOWED_PER_CONTRACT);
        PROTECTED_FIELDS.put("Rendering Physician", RENDERING_PHYSICIAN);
        PROTECTED_FIELDS.put("Production Physician", PRODUCTION_PHYSICIAN);
        PROTECTED_FIELDS.put("Primary Insurance", PRIMARY_INSURANCE);
        PROTECTED_FIELDS.put("Secondary Insurance", SECONDARY_INSURANCE);
        PROTECTED_FIELDS.put("Claim Amount", CLAIM_AMOUNT);
        PROTECTED_FIELDS.put("Outstanding Balance", OUTSTANDING_BALANCE);
        PROTECTED_FIELDS.put("Adjustment/Write Off", ADJUSTMENT);
        PROTECTED_FIELDS.put("Balance Due", BALANCE_DUE);
    }

    /** Payment type radio labels in screen order. */
    public static final String[] PAYMENT_TYPES = {
            "Primary Insurance", "Secondary Insurance", "Patient Refund", "Insurance Refund" };

    private static final By PAYMENT_TYPE_RADIOS = By.cssSelector("input.ant-radio-input[name='srlkupid']");
    private static final By STATUS_SELECT =
            By.xpath("//input[@id='deniedstatus']/ancestor::div[contains(@class,'ant-select')][1]");
    private static final By OPEN_DROPDOWN_OPTIONS =
            By.cssSelector(".ant-select-dropdown:not(.ant-select-dropdown-hidden) .ant-select-item-option");

    // ---------- Buttons ----------
    private static final By SEARCH_PATIENT_NAME_BTN = button("Search PatientName");
    private static final By SEARCH_PATIENT_BTN = button("Search Patient");
    private static final By SEARCH_CLAIM_BTN = button("Search Claim");
    private static final By APPLY_COPAY_BTN = button("Apply Copay");
    private static final By RETRIEVE_LINE_ITEMS_BTN = button("Retrieve Line Items");
    private static final By SEARCH_CLEAR_BTN = By.xpath(
            "//button[not(contains(@class,'payment-new-round-btn')) and (normalize-space()='Clear' or .//span[normalize-space()='Clear'])]");
    private static final By POST_CLEAR_BTN = By.xpath(
            "//button[contains(@class,'payment-new-round-btn') and (normalize-space()='Clear' or .//span[normalize-space()='Clear'])]");
    private static final By APPLY_PAYMENTS_BTN = By.cssSelector("button[type='submit'].payment-new-round-btn");
    private static final By ATTACH_BTN = button("Attach");

    // ---------- Line items table & feedback ----------
    private static final By LINE_ROWS = By.cssSelector(".ant-layout-content .ant-table-tbody tr.ant-table-row");
    private static final By EMPTY_TABLE = By.cssSelector(".ant-layout-content .ant-table-placeholder");
    private static final By TOASTS = By.cssSelector(".ant-message-notice-content");
    private static final By FIELD_ERRORS = By.cssSelector(".ant-form-item-explain-error");
    private static final By OPEN_MODAL = By.cssSelector(".ant-modal-wrap:not([style*='display: none']) .ant-modal-content");

    // ---------- Patient search page (opened by Search PatientName) ----------
    private static final By NAME_SEARCH_ROWS = By.cssSelector(".ant-table-tbody tr.ant-table-row[data-row-key]");
    private static final By NAME_SEARCH_EMPTY = By.xpath(
            "//*[contains(@class,'ant-empty') or contains(normalize-space(),'did not yield') or contains(normalize-space(),'No data')]");

    /** Words that indicate a raw technical error leaked to the user interface. */
    private static final String[] TECHNICAL_ERROR_MARKERS = {
            "Exception", "java.", "SQLGrammar", "could not extract ResultSet", "NumberFormat",
            "INTERNAL_ERROR", "Stack trace", "at com.", "at org." };

    private final WebDriver driver;
    private final WebDriverWait wait;
    private final JavascriptExecutor js;

    public InsurancePaymentPage(WebDriver driver) {
        if (driver == null) {
            throw new IllegalArgumentException("WebDriver is null. Initialize driver before creating InsurancePaymentPage.");
        }
        this.driver = driver;
        this.wait = new WebDriverWait(driver, UiSync.timeout());
        this.js = (JavascriptExecutor) driver;
    }

    private static By button(String text) {
        return By.xpath("//button[normalize-space()='" + text + "' or .//span[normalize-space()='" + text + "']]");
    }

    // =====================================================================
    // Navigation
    // =====================================================================

    public void openFromBillingMenu() {
        WebElement billing = wait.until(ExpectedConditions.elementToBeClickable(BILLING_DETAILS_MENU));
        scrollToCenter(billing);
        billing.click();
        UiSync.pace();
        WebElement link = wait.until(ExpectedConditions.presenceOfElementLocated(INSURANCE_PAYMENT_LINK));
        clickWithScript(link);
        waitForPageLoad();
        UiSync.pace();
    }

    public void waitForPageLoad() {
        wait.until(ExpectedConditions.urlContains("/payment/new"));
        wait.until(ExpectedConditions.visibilityOfElementLocated(PAGE_HEADING));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id(PATIENT_ID)));
        waitForPageReady();
        UiSync.waitForBusyIndicatorsToClear(driver);
        installNetworkMonitor();
    }

    public boolean isOnPaymentPage() {
        return driver.getCurrentUrl().contains("/payment/new") && !driver.findElements(PAGE_HEADING).isEmpty();
    }

    public String getHeadingText() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(PAGE_HEADING)).getText().trim();
    }

    public boolean isPostPaymentSectionDisplayed() {
        return isVisible(POST_PAYMENT_TITLE) && isVisible(APPLY_PAYMENTS_BTN);
    }

    public boolean isSearchSectionDisplayed() {
        return isVisible(By.id(FIRST_NAME)) && isVisible(By.id(LAST_NAME)) && isVisible(By.id(PATIENT_ID))
                && isVisible(By.id(CLAIM_ID)) && isVisible(By.id(DOS_FROM)) && isVisible(By.id(DOS_TO))
                && isVisible(RETRIEVE_LINE_ITEMS_BTN);
    }

    // =====================================================================
    // Field helpers
    // =====================================================================

    /** Clears the field and types the value (value may be empty). */
    public void typeInto(String fieldId, String value) {
        WebElement input = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id(fieldId)));
        scrollToCenter(input);
        js.executeScript("arguments[0].focus();", input);
        input.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        if (value != null && !value.isEmpty()) {
            input.sendKeys(value);
        }
        UiSync.pace();
    }

    /** Types the value and leaves the field so the screen applies its formatting and calculations. */
    public void typeAndLeave(String fieldId, String value) {
        typeInto(fieldId, value);
        WebElement input = driver.findElement(By.id(fieldId));
        input.sendKeys(Keys.TAB);
        UiSync.waitForBusyIndicatorsToClear(driver);
    }

    /** Types into an Ant Design date picker and confirms with Enter, then leaves the field. */
    public void typeDate(String fieldId, String value) {
        WebElement input = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id(fieldId)));
        scrollToCenter(input);
        js.executeScript("arguments[0].click(); arguments[0].focus();", input);
        input.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        if (value != null && !value.isEmpty()) {
            input.sendKeys(value);
            input.sendKeys(Keys.ENTER);
        }
        input.sendKeys(Keys.TAB);
        closeOpenPickers();
        UiSync.pace();
    }

    /** Attempts to type into a field and leave it, without clearing first (used for protected fields). */
    public void attemptTyping(String fieldId, String value) {
        WebElement input = wait.until(ExpectedConditions.presenceOfElementLocated(By.id(fieldId)));
        scrollToCenter(input);
        js.executeScript("arguments[0].focus();", input);
        input.sendKeys(value);
        input.sendKeys(Keys.TAB);
        UiSync.pace();
    }

    public String getValue(String fieldId) {
        WebElement el = wait.until(ExpectedConditions.presenceOfElementLocated(By.id(fieldId)));
        String v = el.getAttribute("value");
        return v == null ? "" : v;
    }

    public boolean isReadOnly(String fieldId) {
        WebElement el = wait.until(ExpectedConditions.presenceOfElementLocated(By.id(fieldId)));
        String ro = el.getAttribute("readonly");
        return (ro != null && !"false".equalsIgnoreCase(ro)) || !el.isEnabled();
    }

    public Integer getMaxLength(String fieldId) {
        WebElement el = wait.until(ExpectedConditions.presenceOfElementLocated(By.id(fieldId)));
        String max = el.getAttribute("maxlength");
        try {
            return max == null ? null : Integer.valueOf(max);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    // =====================================================================
    // Searches (each returns the new feedback message shown, or "" when none)
    // =====================================================================

    public String searchByPatientId(String patientId) {
        typeInto(PATIENT_ID, patientId);
        return clickAndCaptureFeedback(SEARCH_PATIENT_BTN);
    }

    public String searchByClaimId(String claimId) {
        typeInto(CLAIM_ID, claimId);
        return clickAndCaptureFeedback(SEARCH_CLAIM_BTN);
    }

    public String clickRetrieveLineItems() {
        return clickAndCaptureFeedback(RETRIEVE_LINE_ITEMS_BTN);
    }

    public String clickApplyPayments() {
        return clickAndCaptureFeedback(APPLY_PAYMENTS_BTN);
    }

    public boolean isApplyPaymentsEnabled() {
        return wait.until(ExpectedConditions.presenceOfElementLocated(APPLY_PAYMENTS_BTN)).isEnabled();
    }

    public boolean isApplyCopayDisplayed() {
        return isVisible(APPLY_COPAY_BTN);
    }

    /** Search PatientName opens the shared patient search page. Returns the feedback if it stays on this page. */
    public String searchByPatientName(String firstName, String lastName) {
        typeInto(FIRST_NAME, firstName);
        typeInto(LAST_NAME, lastName);
        String before = driver.getCurrentUrl();
        List<WebElement> toastsBefore = driver.findElements(TOASTS);
        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(SEARCH_PATIENT_NAME_BTN));
        clickWithScript(btn);
        wait.until(d -> !d.getCurrentUrl().equals(before) || newToast(toastsBefore) != null);
        if (driver.getCurrentUrl().contains("/patient/search")) {
            waitForNameSearchResults();
            UiSync.pace();
            return "";
        }
        String toast = textOf(newToast(toastsBefore));
        UiSync.pace();
        return toast;
    }

    public boolean isOnPatientNameSearchPage() {
        return driver.getCurrentUrl().contains("/patient/search") && driver.getCurrentUrl().contains("payment");
    }

    private void waitForNameSearchResults() {
        waitForPageReady();
        wait.until(d -> !d.findElements(NAME_SEARCH_ROWS).isEmpty() || !d.findElements(NAME_SEARCH_EMPTY).isEmpty()
                || !d.findElements(TOASTS).isEmpty());
        UiSync.waitForBusyIndicatorsToClear(driver);
    }

    public List<String> getNameSearchPatientIds() {
        List<String> ids = new ArrayList<>();
        for (WebElement row : driver.findElements(NAME_SEARCH_ROWS)) {
            String key = row.getAttribute("data-row-key");
            if (key != null && !key.isBlank()) {
                ids.add(key.trim());
            }
        }
        return ids;
    }

    /** Selects a patient on the name search page and waits to return to Insurance Payment. */
    public String selectPatientFromNameSearch(String patientId) {
        By selectBtn = By.xpath("//tr[@data-row-key='" + patientId + "']//button[normalize-space()='Select' or .//span[normalize-space()='Select']]");
        WebElement btn = wait.until(ExpectedConditions.presenceOfElementLocated(selectBtn));
        installNetworkMonitor();
        clickWithScript(btn);
        wait.until(ExpectedConditions.urlContains("/payment/new"));
        waitForPageLoad();
        // The selected patient triggers a claims request; wait for it (or its error) to finish
        waitForNetworkIdle();
        String toast = waitBrieflyForAnyToast();
        UiSync.pace();
        return toast;
    }

    // =====================================================================
    // Line items
    // =====================================================================

    public int getLineItemCount() {
        return driver.findElements(LINE_ROWS).size();
    }

    public boolean isLineTableEmpty() {
        return getLineItemCount() == 0 && !driver.findElements(EMPTY_TABLE).isEmpty();
    }

    /** Returns each line item row as header -> cell text. */
    public List<Map<String, String>> getLineItems() {
        List<String> headers = new ArrayList<>();
        for (WebElement th : driver.findElements(By.cssSelector(".ant-layout-content .ant-table-thead th"))) {
            headers.add(th.getText().trim().toUpperCase());
        }
        List<Map<String, String>> rows = new ArrayList<>();
        for (WebElement tr : driver.findElements(LINE_ROWS)) {
            List<WebElement> tds = tr.findElements(By.tagName("td"));
            Map<String, String> row = new LinkedHashMap<>();
            for (int i = 0; i < tds.size() && i < headers.size(); i++) {
                row.put(headers.get(i), tds.get(i).getText().trim());
            }
            rows.add(row);
        }
        return rows;
    }

    /** Clicks the Action control of the given line (0-based) and waits for the Post Payment fields to fill. */
    public void selectLineItem(int index) {
        List<WebElement> rows = wait.until(d -> {
            List<WebElement> r = d.findElements(LINE_ROWS);
            return r.size() > index ? r : null;
        });
        WebElement row = rows.get(index);
        List<WebElement> actions = row.findElements(By.cssSelector("td:last-child button, td:last-child a, td:last-child input"));
        clickWithScript(actions.isEmpty() ? row : actions.get(0));
        wait.until(d -> !getValue(FOR_CLAIM_NO).isBlank());
        UiSync.waitForBusyIndicatorsToClear(driver);
        UiSync.pace();
    }

    // =====================================================================
    // Clear buttons
    // =====================================================================

    public void clickSearchClear() {
        clickWithScript(wait.until(ExpectedConditions.elementToBeClickable(SEARCH_CLEAR_BTN)));
        wait.until(d -> getValue(PATIENT_ID).isEmpty());
        UiSync.waitForBusyIndicatorsToClear(driver);
        UiSync.pace();
    }

    public void clickPostPaymentClear() {
        clickWithScript(wait.until(ExpectedConditions.elementToBeClickable(POST_CLEAR_BTN)));
        wait.until(d -> getValue(PAYMENT_COMMENTS).isEmpty());
        UiSync.pace();
    }

    // =====================================================================
    // Payment type, status & denial
    // =====================================================================

    public void selectPaymentType(String label) {
        WebElement radio = findPaymentTypeRadio(label);
        if (!radio.isSelected()) {
            clickWithScript(radio);
            wait.until(d -> findPaymentTypeRadio(label).isSelected());
        }
        UiSync.pace();
    }

    public List<String> getSelectedPaymentTypes() {
        List<String> selected = new ArrayList<>();
        for (WebElement r : driver.findElements(PAYMENT_TYPE_RADIOS)) {
            if (r.isSelected()) {
                selected.add(r.getAttribute("value"));
            }
        }
        return selected;
    }

    private WebElement findPaymentTypeRadio(String label) {
        for (WebElement r : driver.findElements(PAYMENT_TYPE_RADIOS)) {
            String value = r.getAttribute("value");
            if (value != null && value.trim().equalsIgnoreCase(label.trim())) {
                return r;
            }
        }
        throw new IllegalArgumentException("Payment type radio not found: " + label);
    }

    /** Describes which Post Payment inputs are editable for the current payment type (for evidence). */
    public String describeEditableFields() {
        return String.valueOf(js.executeScript(
                "return Array.from(document.querySelectorAll('.ant-layout-content input:not([type=radio]), .ant-layout-content textarea'))"
                        + ".filter(i => i.offsetParent !== null)"
                        + ".map(i => { const it = i.closest('.ant-form-item'); const l = it && it.querySelector('label') ? it.querySelector('label').innerText.trim() : i.id;"
                        + " return l + (i.disabled ? ' [disabled]' : '') + (i.readOnly ? ' [read-only]' : ''); }).join(', ');"));
    }

    public List<String> getStatusOptions() {
        openStatusDropdown();
        List<WebElement> opts = waitForDropdownOptions(OPEN_DROPDOWN_OPTIONS, UiSync.timeoutSeconds());
        List<String> names = new ArrayList<>();
        for (WebElement o : opts) {
            String t = o.getText().trim();
            if (!t.isEmpty()) {
                names.add(t);
            }
        }
        closeOpenDropdown();
        return names;
    }

    public void selectStatus(String optionText) {
        openStatusDropdown();
        for (WebElement o : waitForDropdownOptions(OPEN_DROPDOWN_OPTIONS, UiSync.timeoutSeconds())) {
            if (o.getText().trim().equalsIgnoreCase(optionText.trim())) {
                clickWithScript(o);
                wait.until(d -> d.findElements(OPEN_DROPDOWN_OPTIONS).isEmpty());
                UiSync.pace();
                return;
            }
        }
        closeOpenDropdown();
        throw new IllegalArgumentException("Status option not found: " + optionText);
    }

    // =====================================================================
    // Attach & context navigation
    // =====================================================================

    /** Clicks Attach and uploads the given file if a file input becomes available. Returns feedback text. */
    public String attachFile(String absolutePath) {
        List<WebElement> toastsBefore = driver.findElements(TOASTS);
        clickWithScript(wait.until(ExpectedConditions.elementToBeClickable(ATTACH_BTN)));
        By fileInput = By.cssSelector("input[type='file']");
        wait.until(d -> !d.findElements(fileInput).isEmpty() || newToast(toastsBefore) != null
                || !d.findElements(OPEN_MODAL).isEmpty());
        List<WebElement> inputs = driver.findElements(fileInput);
        if (!inputs.isEmpty()) {
            inputs.get(0).sendKeys(absolutePath);
            waitForNetworkIdle();
            UiSync.waitForBusyIndicatorsToClear(driver);
        }
        String feedback = waitBrieflyForAnyToast();
        UiSync.pace();
        return feedback;
    }

    /** Clicks a context button (Demographics, Claim, Transactions) and reports where it led. */
    public String openContext(String buttonText) {
        String beforeUrl = driver.getCurrentUrl();
        Set<String> beforeHandles = driver.getWindowHandles();
        clickWithScript(wait.until(ExpectedConditions.elementToBeClickable(button(buttonText))));
        try {
            wait.until(d -> !d.getCurrentUrl().equals(beforeUrl) || d.getWindowHandles().size() > beforeHandles.size()
                    || !d.findElements(OPEN_MODAL).isEmpty());
        } catch (TimeoutException e) {
            return "no navigation";
        }
        String result;
        if (driver.getWindowHandles().size() > beforeHandles.size()) {
            String original = driver.getWindowHandle();
            String opened = "";
            for (String h : driver.getWindowHandles()) {
                if (!beforeHandles.contains(h)) {
                    driver.switchTo().window(h);
                    waitForPageReady();
                    opened = driver.getCurrentUrl();
                    driver.close();
                }
            }
            driver.switchTo().window(original);
            result = "new tab: " + opened;
        } else if (!driver.getCurrentUrl().equals(beforeUrl)) {
            waitForPageReady();
            result = "navigated: " + driver.getCurrentUrl();
        } else {
            result = "modal opened";
        }
        UiSync.pace();
        return result;
    }

    public void returnToPaymentPage() {
        if (!driver.findElements(OPEN_MODAL).isEmpty()) {
            driver.findElement(By.tagName("body")).sendKeys(Keys.ESCAPE);
            wait.until(d -> d.findElements(OPEN_MODAL).isEmpty());
        }
        if (!isOnPaymentPage()) {
            driver.navigate().back();
            waitForPageLoad();
        }
        UiSync.pace();
    }

    // =====================================================================
    // Feedback, errors & network evidence
    // =====================================================================

    /** All visible messages: toasts, inline field errors and modal text. */
    public String getVisibleMessages() {
        List<String> parts = new ArrayList<>();
        for (By by : new By[] { TOASTS, FIELD_ERRORS, OPEN_MODAL }) {
            for (WebElement el : driver.findElements(by)) {
                try {
                    if (el.isDisplayed() && !el.getText().isBlank()) {
                        parts.add(el.getText().trim().replaceAll("\\s+", " "));
                    }
                } catch (StaleElementReferenceException ignored) {
                    // message closed while reading
                }
            }
        }
        return String.join(" | ", parts);
    }

    /** Returns the first technical-error marker visible to the user, or null when the UI looks clean. */
    public String findVisibleTechnicalError() {
        String text = getVisibleMessages() + " " + String.valueOf(js.executeScript(
                "const m = document.querySelector('.ant-layout-content, main'); return m ? m.innerText : document.body.innerText;"));
        for (String marker : TECHNICAL_ERROR_MARKERS) {
            if (text.contains(marker)) {
                return marker;
            }
        }
        return null;
    }

    /** Summary of the most recent claims (line items) API response, e.g. "HTTP 500 INTERNAL_ERROR". */
    public String getLastClaimsResponseSummary() {
        Object r = js.executeScript(
                "const n = (window.__ipNet || []).filter(e => e.url.indexOf('/payment/claims') >= 0); if (!n.length) return '';"
                        + " const e = n[n.length - 1]; let code = ''; try { const j = JSON.parse(e.body); code = j.errorCode || (j.success === false ? 'success=false' : ''); } catch (x) {}"
                        + " return 'HTTP ' + e.status + (code ? ' ' + code : '');");
        return r == null ? "" : r.toString();
    }

    /** Number of successful write requests (POST/PUT) sent to payment APIs since the page loaded. */
    public int getSuccessfulPaymentWriteCount() {
        Object r = js.executeScript(
                "return (window.__ipNet || []).filter(e => (e.method === 'POST' || e.method === 'PUT') && e.url.indexOf('payment') >= 0"
                        + " && e.status >= 200 && e.status < 300 && e.body.indexOf('\"success\":false') < 0).length;");
        return r == null ? 0 : ((Number) r).intValue();
    }

    public String getPaymentWriteRequests() {
        Object r = js.executeScript(
                "return (window.__ipNet || []).filter(e => e.method === 'POST' || e.method === 'PUT')"
                        + ".map(e => e.method + ' ' + e.url.split('?')[0] + ' -> ' + e.status).join('; ');");
        return r == null ? "" : r.toString();
    }

    private void installNetworkMonitor() {
        js.executeScript(
                "if (!window.__ipHooked) { window.__ipHooked = true; window.__ipNet = []; window.__ipInFlight = 0; window.__ipDone = 0;"
                        + " const oo = XMLHttpRequest.prototype.open, os = XMLHttpRequest.prototype.send;"
                        + " XMLHttpRequest.prototype.open = function (m, u) { this.__m = m; this.__u = u; return oo.apply(this, arguments); };"
                        + " XMLHttpRequest.prototype.send = function () { window.__ipInFlight++; this.addEventListener('loadend', () => {"
                        + "   let b = ''; try { b = String(this.responseText || '').slice(0, 400); } catch (x) {}"
                        + "   window.__ipNet.push({ method: String(this.__m).toUpperCase(), url: String(this.__u), status: this.status, body: b });"
                        + "   window.__ipInFlight = Math.max(0, window.__ipInFlight - 1); window.__ipDone++; });"
                        + "   return os.apply(this, arguments); }; }");
    }

    private long networkDone() {
        Object r = js.executeScript("return window.__ipDone || 0;");
        return r == null ? 0 : ((Number) r).longValue();
    }

    private void waitForNetworkIdle() {
        installNetworkMonitor();
        wait.until(d -> ((Number) js.executeScript("return window.__ipInFlight || 0;")).longValue() == 0);
    }

    /**
     * Clicks a button and waits for its outcome: either a new message, or a finished server request
     * followed by its message. Returns the new message text ("" when the action showed none).
     */
    private String clickAndCaptureFeedback(By buttonLocator) {
        installNetworkMonitor();
        long doneBefore = networkDone();
        List<WebElement> toastsBefore = driver.findElements(TOASTS);
        WebElement btn = wait.until(ExpectedConditions.presenceOfElementLocated(buttonLocator));
        clickWithScript(btn);
        try {
            wait.until(d -> newToast(toastsBefore) != null
                    || (networkDone() > doneBefore && ((Number) js.executeScript("return window.__ipInFlight || 0;")).longValue() == 0));
        } catch (TimeoutException e) {
            // Neither a message nor a request: the click had no visible effect (recorded as "")
        }
        WebElement toast = newToast(toastsBefore);
        if (toast == null) {
            try {
                toast = new WebDriverWait(driver, Duration.ofSeconds(3)).until(d -> newToast(toastsBefore));
            } catch (TimeoutException ignored) {
                // no message followed the request
            }
        }
        UiSync.waitForBusyIndicatorsToClear(driver);
        String text = textOf(toast);
        UiSync.pace();
        return text;
    }

    private String waitBrieflyForAnyToast() {
        try {
            WebElement t = new WebDriverWait(driver, Duration.ofSeconds(3)).until(d -> {
                for (WebElement el : d.findElements(TOASTS)) {
                    if (el.isDisplayed() && !el.getText().isBlank()) {
                        return el;
                    }
                }
                return null;
            });
            return textOf(t);
        } catch (TimeoutException e) {
            return "";
        }
    }

    private WebElement newToast(List<WebElement> before) {
        for (WebElement el : driver.findElements(TOASTS)) {
            try {
                if (!before.contains(el) && el.isDisplayed() && !el.getText().isBlank()) {
                    return el;
                }
            } catch (StaleElementReferenceException ignored) {
                // message closed while checking
            }
        }
        return null;
    }

    private String textOf(WebElement el) {
        if (el == null) {
            return "";
        }
        try {
            return el.getText().trim().replaceAll("\\s+", " ");
        } catch (StaleElementReferenceException e) {
            return "";
        }
    }

    // =====================================================================
    // Low-level helpers
    // =====================================================================

    private boolean isVisible(By locator) {
        for (WebElement el : driver.findElements(locator)) {
            try {
                if (el.isDisplayed()) {
                    return true;
                }
            } catch (StaleElementReferenceException ignored) {
                // re-rendered
            }
        }
        return false;
    }

    /** Opens the Status dropdown with the keyboard (reliable for Ant Design selects near the page bottom). */
    private void openStatusDropdown() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(STATUS_SELECT));
        WebElement input = driver.findElement(By.id("deniedstatus"));
        scrollToCenter(input);
        js.executeScript("arguments[0].focus();", input);
        input.sendKeys(Keys.ARROW_DOWN);
        wait.until(ExpectedConditions.visibilityOfElementLocated(OPEN_DROPDOWN_OPTIONS));
    }

    private void closeOpenDropdown() {
        WebElement active = driver.switchTo().activeElement();
        active.sendKeys(Keys.ESCAPE);
        wait.until(d -> {
            for (WebElement o : d.findElements(OPEN_DROPDOWN_OPTIONS)) {
                if (o.isDisplayed()) {
                    return false;
                }
            }
            return true;
        });
    }

    private void closeOpenPickers() {
        By openPicker = By.cssSelector(".ant-picker-dropdown:not(.ant-picker-dropdown-hidden)");
        if (isVisible(openPicker)) {
            driver.switchTo().activeElement().sendKeys(Keys.ESCAPE);
            wait.until(d -> !isVisible(openPicker));
        }
    }

    private void scrollToCenter(WebElement el) {
        js.executeScript("arguments[0].scrollIntoView({block:'center'});", el);
    }

    private void clickWithScript(WebElement el) {
        scrollToCenter(el);
        js.executeScript("arguments[0].click();", el);
    }
}
