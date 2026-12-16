package com.egypt.page;

import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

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
import com.egypt.utills.ConfigReader;
import com.egypt.utills.UiSync;

/**
 * Page Object Model for Billing Details -> Auto Ins Posting ({@code /ehb-QA/payment/check}).
 * Uses verified {@link By} ID and CSS locators, explicit {@link WebDriverWait} (15s default via
 * {@link UiSync}), zero {@code Thread.sleep()}, and HIPAA-safe helpers.
 */
public class AutoInsurancePostingPage extends BaseClass {

    // ---------- Navigation & Header ----------
    private static final By BILLING_DETAILS_MENU =
            By.xpath("//span[contains(@class,'sidebar-label') and normalize-space()='Billing Details']");
    private static final By AUTO_INS_POSTING_LINK =
            By.cssSelector("a.submenu-item[href*='/payment/check']");
    private static final By PAGE_HEADING = By.cssSelector("h2.payment-check-title");

    // ---------- Insurance Type Radios ----------
    private static final By PRIMARY_INS_RADIO = By.cssSelector("input.ant-radio-input[name='insuranceType'][value='1']");
    private static final By SECONDARY_INS_RADIO = By.cssSelector("input.ant-radio-input[name='insuranceType'][value='2']");

    // ---------- Form Inputs (verified DOM IDs) ----------
    public static final String CHECK_NO = "checkNo";
    public static final String CHECK_AMOUNT = "checkAmount";
    public static final String CLAIM_ID = "claimId";
    public static final String RECEIVED = "received";
    public static final String PAYOR_ID = "payorId";
    public static final String INSURANCE_ID = "insNo";
    public static final String STAFF_COMMENTS = "staffComments";

    private static final By CHECK_DATE_INPUT = dateInputByLabel("Check Date");
    private static final By DEPOSIT_DATE_INPUT = dateInputByLabel("Dep. Date");
    private static final By DOS_FROM_INPUT = dateInputByLabel("DOS From Date");
    private static final By DOS_TO_INPUT = dateInputByLabel("To Date");

    private static final By PAYOR_SELECT =
            By.xpath("//input[@id='payorId']/ancestor::div[contains(@class,'ant-select')][1]");
    private static final By INSURANCE_SELECT =
            By.xpath("//input[@id='insNo']/ancestor::div[contains(@class,'ant-select')][1]");
    private static final By OPEN_DROPDOWN_OPTIONS =
            By.cssSelector(".ant-select-dropdown:not(.ant-select-dropdown-hidden) .ant-select-item-option");

    // ---------- Action Buttons ----------
    private static final By SEARCH_CLAIMS_BTN = buttonByText("Search Claims");
    private static final By CLEAR_BTN = buttonByText("Clear");
    private static final By BACK_BTN = buttonByText("Back");
    private static final By APPLY_PAYMENTS_BTN = buttonByText("Apply Payments");
    private static final By CANCEL_BTN = buttonByText("Cancel");

    // ---------- Results Table & Pagination ----------
    private static final By TABLE_ROWS = By.xpath(
            "//div[contains(@class,'ant-table-container') and not(ancestor::div[contains(@class,'ant-modal')])]//tbody//tr[contains(@class,'ant-table-row') and @data-row-key]");
    private static final By TABLE_PLACEHOLDER = By.xpath(
            "//div[contains(@class,'ant-table-container') and not(ancestor::div[contains(@class,'ant-modal')])]//tbody//tr[contains(@class,'ant-table-placeholder')]");
    private static final By HEADER_APP_CHECKBOX = By.xpath(
            "//div[contains(@class,'ant-table-container') and not(ancestor::div[contains(@class,'ant-modal')])]//thead//input[@type='checkbox']");
    private static final By PAGINATION_NEXT = By.cssSelector(".ant-pagination-next button");
    private static final By PAGINATION_PREV = By.cssSelector(".ant-pagination-prev button");
    private static final By PAGINATION_ACTIVE = By.cssSelector(".ant-pagination-item-active");

    // ---------- Attach Modal & Feedback ----------
    private static final By OPEN_MODAL = By.cssSelector(".ant-modal-wrap:not([style*='display: none']) .ant-modal-content");
    private static final By MODAL_FILE_INPUT = By.cssSelector(".ant-modal-wrap:not([style*='display: none']) input[type='file']");
    private static final By MODAL_CLOSE_BTN = By.xpath(
            "//div[contains(@class,'ant-modal-wrap') and not(contains(@style,'display: none'))]//button[normalize-space()='Close' or .//span[normalize-space()='Close'] or contains(@class,'ant-modal-close')]");
    private static final By MODAL_UPLOAD_BTN = By.xpath(
            "//div[contains(@class,'ant-modal-wrap') and not(contains(@style,'display: none'))]//button[normalize-space()='Upload Document' or .//span[normalize-space()='Upload Document']]");

    private static final By FIELD_ERRORS = By.cssSelector(".ant-form-item-explain-error");
    private static final By TOASTS = By.cssSelector(".ant-message-notice-content, .ant-notification-notice");

    private final WebDriver driver;
    private final WebDriverWait wait;
    private final JavascriptExecutor js;

    public AutoInsurancePostingPage(WebDriver driver) {
        if (driver == null) {
            throw new IllegalArgumentException("WebDriver is null. Initialize driver before creating AutoInsurancePostingPage.");
        }
        this.driver = driver;
        this.wait = new WebDriverWait(driver, UiSync.timeout());
        this.js = (JavascriptExecutor) driver;
    }

    private static By dateInputByLabel(String labelContains) {
        return By.xpath("//label[contains(normalize-space(),'" + labelContains
                + "')]/ancestor::div[contains(@class,'ant-form-item')]//input[contains(@class,'payment-check-date-text-input')]");
    }

    private static By buttonByText(String text) {
        return By.xpath("//button[normalize-space()='" + text + "' or .//span[normalize-space()='" + text + "']]");
    }

    // =========================================================================
    // Navigation
    // =========================================================================

    public void openFromBillingMenu() {
        List<WebElement> billingItems = driver.findElements(BILLING_DETAILS_MENU);
        if (!billingItems.isEmpty() && billingItems.get(0).isDisplayed()) {
            WebElement billing = wait.until(ExpectedConditions.elementToBeClickable(BILLING_DETAILS_MENU));
            scrollToCenter(billing);
            billing.click();
            UiSync.pace();
            WebElement link = wait.until(ExpectedConditions.presenceOfElementLocated(AUTO_INS_POSTING_LINK));
            clickWithScript(link);
        } else {
            String baseUrl = ConfigReader.get("app.url").replaceAll("/+$", "");
            driver.get(baseUrl + "/payment/check");
        }
        waitForPageLoad();
        UiSync.pace();
    }

    public void waitForPageLoad() {
        wait.until(ExpectedConditions.urlContains("/payment/check"));
        wait.until(ExpectedConditions.visibilityOfElementLocated(PAGE_HEADING));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id(CHECK_NO)));
        waitForPageReady();
        UiSync.waitForBusyIndicatorsToClear(driver);
        installNetworkMonitor();
    }

    public boolean isDisplayed() {
        return driver.getCurrentUrl().contains("/payment/check")
                && !driver.findElements(PAGE_HEADING).isEmpty();
    }

    public String getHeadingText() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(PAGE_HEADING)).getText().trim();
    }

    // =========================================================================
    // Insurance Type Radios
    // =========================================================================

    public void selectPrimaryInsurance() {
        WebElement radio = wait.until(ExpectedConditions.presenceOfElementLocated(PRIMARY_INS_RADIO));
        if (!radio.isSelected()) {
            clickWithScript(radio);
            wait.until(d -> d.findElement(PRIMARY_INS_RADIO).isSelected());
        }
        UiSync.pace();
    }

    public void selectSecondaryInsurance() {
        WebElement radio = wait.until(ExpectedConditions.presenceOfElementLocated(SECONDARY_INS_RADIO));
        if (!radio.isSelected()) {
            clickWithScript(radio);
            wait.until(d -> d.findElement(SECONDARY_INS_RADIO).isSelected());
        }
        UiSync.pace();
    }

    public boolean isPrimaryInsuranceSelected() {
        return wait.until(ExpectedConditions.presenceOfElementLocated(PRIMARY_INS_RADIO)).isSelected();
    }

    public boolean isSecondaryInsuranceSelected() {
        return wait.until(ExpectedConditions.presenceOfElementLocated(SECONDARY_INS_RADIO)).isSelected();
    }

    // =========================================================================
    // Form Inputs
    // =========================================================================

    public void enterCheckNo(String value) {
        typeById(CHECK_NO, value);
    }

    public void enterCheckAmount(String value) {
        typeById(CHECK_AMOUNT, value);
    }

    public void enterClaimId(String value) {
        typeById(CLAIM_ID, value);
    }

    public void enterReceived(String value) {
        typeById(RECEIVED, value);
    }

    public void enterStaffComments(String value) {
        typeById(STAFF_COMMENTS, value);
    }

    public void enterMultilineStaffComments(String line1, String line2) {
        WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id(STAFF_COMMENTS)));
        scrollToCenter(el);
        js.executeScript("arguments[0].focus();", el);
        el.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        el.sendKeys(line1, Keys.ENTER, line2);
        el.sendKeys(Keys.TAB);
        UiSync.pace();
    }

    public void pasteCheckNo(String value) {
        WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id(CHECK_NO)));
        scrollToCenter(el);
        js.executeScript("arguments[0].focus();", el);
        el.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        try {
            java.awt.datatransfer.StringSelection sel = new java.awt.datatransfer.StringSelection(value);
            java.awt.Toolkit.getDefaultToolkit().getSystemClipboard().setContents(sel, null);
            el.sendKeys(Keys.chord(Keys.CONTROL, "v"));
        } catch (Throwable ignored) {
            el.sendKeys(value);
        }
        el.sendKeys(Keys.TAB);
        UiSync.pace();
    }

    public String getFieldLabelText(String inputId) {
        List<WebElement> labels = driver.findElements(By.cssSelector("label[for='" + inputId + "']"));
        if (!labels.isEmpty()) {
            return labels.get(0).getText().trim();
        }
        return "";
    }

    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }

    public void enterCheckDate(String mmddyyyy) {
        typeByLocator(CHECK_DATE_INPUT, mmddyyyy);
    }

    public void enterDepositDate(String mmddyyyy) {
        typeByLocator(DEPOSIT_DATE_INPUT, mmddyyyy);
    }

    public void enterDosFromDate(String mmddyyyy) {
        typeByLocator(DOS_FROM_INPUT, mmddyyyy);
    }

    public void enterDosToDate(String mmddyyyy) {
        typeByLocator(DOS_TO_INPUT, mmddyyyy);
    }

    public String getValueById(String id) {
        WebElement el = wait.until(ExpectedConditions.presenceOfElementLocated(By.id(id)));
        String val = el.getAttribute("value");
        return val == null ? "" : val;
    }

    public Integer getMaxLengthById(String id) {
        WebElement el = wait.until(ExpectedConditions.presenceOfElementLocated(By.id(id)));
        String max = el.getAttribute("maxlength");
        try {
            return max == null ? null : Integer.valueOf(max);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public String getCheckDateValue() {
        return getValueByLocator(CHECK_DATE_INPUT);
    }

    public String getDepositDateValue() {
        return getValueByLocator(DEPOSIT_DATE_INPUT);
    }

    public String getDosFromValue() {
        return getValueByLocator(DOS_FROM_INPUT);
    }

    public String getDosToValue() {
        return getValueByLocator(DOS_TO_INPUT);
    }

    public String selectFirstNonDefaultPayor() {
        return selectFirstNonDefaultOption(PAYOR_SELECT);
    }

    public String selectFirstNonDefaultInsurance() {
        return selectFirstNonDefaultOption(INSURANCE_SELECT);
    }

    public int openAndClosePayorDropdown() {
        return openAndCloseDropdown(PAYOR_SELECT);
    }

    public int openAndCloseInsuranceDropdown() {
        return openAndCloseDropdown(INSURANCE_SELECT);
    }

    private int openAndCloseDropdown(By selectLocator) {
        WebElement dropdown = wait.until(ExpectedConditions.elementToBeClickable(selectLocator));
        scrollToCenter(dropdown);
        dropdown.click();
        List<WebElement> opts = waitForDropdownOptions(OPEN_DROPDOWN_OPTIONS, UiSync.timeoutSeconds());
        int count = opts.size();
        UiSync.pace();
        driver.switchTo().activeElement().sendKeys(Keys.ESCAPE);
        wait.until(d -> d.findElements(OPEN_DROPDOWN_OPTIONS).isEmpty());
        UiSync.pace();
        return count;
    }

    private String selectFirstNonDefaultOption(By selectLocator) {
        WebElement dropdown = wait.until(ExpectedConditions.elementToBeClickable(selectLocator));
        scrollToCenter(dropdown);
        dropdown.click();
        List<WebElement> opts = waitForDropdownOptions(OPEN_DROPDOWN_OPTIONS, UiSync.timeoutSeconds());
        for (WebElement opt : opts) {
            String txt = opt.getText().trim();
            if (!txt.isEmpty() && !txt.equalsIgnoreCase("Select One")) {
                scrollToCenter(opt);
                clickWithScript(opt);
                wait.until(d -> d.findElements(OPEN_DROPDOWN_OPTIONS).isEmpty());
                UiSync.pace();
                return txt;
            }
        }
        driver.switchTo().activeElement().sendKeys(Keys.ESCAPE);
        return "";
    }

    // =========================================================================
    // Search & Clear
    // =========================================================================

    public void clickSearchClaims() {
        installNetworkMonitor();
        long doneBefore = getCompletedNetworkCount();
        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(SEARCH_CLAIMS_BTN));
        clickWithScript(btn);
        try {
            wait.until(d -> !d.findElements(FIELD_ERRORS).isEmpty()
                    || (getCompletedNetworkCount() > doneBefore && getInFlightNetworkCount() == 0));
        } catch (TimeoutException ignored) {
            // Client-side validation or already settled
        }
        UiSync.waitForBusyIndicatorsToClear(driver);
        UiSync.pace();
    }

    public void clickClear() {
        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(CLEAR_BTN));
        clickWithScript(btn);
        wait.until(d -> getValueById(CHECK_NO).isEmpty());
        UiSync.waitForBusyIndicatorsToClear(driver);
        UiSync.pace();
    }

    public void clickBack() {
        String before = driver.getCurrentUrl();
        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(BACK_BTN));
        clickWithScript(btn);
        wait.until(ExpectedConditions.not(ExpectedConditions.urlToBe(before)));
        UiSync.pace();
    }

    public boolean isApplyPaymentsButtonPresent() {
        return !driver.findElements(APPLY_PAYMENTS_BTN).isEmpty()
                && driver.findElement(APPLY_PAYMENTS_BTN).isDisplayed();
    }

    public String clickApplyPaymentsAndCaptureFeedback() {
        installNetworkMonitor();
        long doneBefore = getCompletedNetworkCount();
        List<WebElement> toastsBefore = driver.findElements(TOASTS);
        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(APPLY_PAYMENTS_BTN));
        clickWithScript(btn);
        try {
            new WebDriverWait(driver, Duration.ofSeconds(5)).until(d ->
                    hasNewToast(toastsBefore)
                            || !d.findElements(FIELD_ERRORS).isEmpty()
                            || (getCompletedNetworkCount() > doneBefore && getInFlightNetworkCount() == 0));
        } catch (TimeoutException ignored) {
            // No new feedback
        }
        UiSync.waitForBusyIndicatorsToClear(driver);
        UiSync.pace();
        return getVisibleMessages();
    }

    public void clickCancelIfPresentOrBack() {
        if (!driver.findElements(CANCEL_BTN).isEmpty() && driver.findElement(CANCEL_BTN).isDisplayed()) {
            clickWithScript(driver.findElement(CANCEL_BTN));
            UiSync.pace();
        } else {
            clickBack();
        }
    }

    // =========================================================================
    // Results Table, Pagination & Selection
    // =========================================================================

    public int getRowCount() {
        return driver.findElements(TABLE_ROWS).size();
    }

    public boolean isEmptyStateDisplayed() {
        return getRowCount() == 0 && !driver.findElements(TABLE_PLACEHOLDER).isEmpty();
    }

    public Map<String, String> getRowSummary(int rowIndex) {
        WebElement row = getRow(rowIndex);
        List<WebElement> tds = row.findElements(By.tagName("td"));
        Map<String, String> info = new LinkedHashMap<>();
        info.put("rowKey", row.getAttribute("data-row-key"));
        info.put("claimId", tds.size() > 2 ? tds.get(2).getText().trim() : "");
        info.put("cpt", tds.size() > 3 ? tds.get(3).getText().trim() : "");
        info.put("dos", tds.size() > 4 ? tds.get(4).getText().trim() : "");
        info.put("charges", getRowTextInput(row, 0));
        info.put("outBal", getRowTextInput(row, 1));
        info.put("allowed", getRowTextInput(row, 2));
        info.put("paid", getRowTextInput(row, 3));
        info.put("adjus", getRowTextInput(row, 4));
        info.put("bal", getRowTextInput(row, 5));
        info.put("dCode", getRowTextInput(row, 7));
        return info;
    }

    public boolean isRowAppCheckboxVisible(int rowIndex) {
        WebElement cb = getRow(rowIndex).findElement(By.cssSelector("input[type='checkbox']"));
        return cb.isEnabled();
    }

    public boolean isRowAppSelected(int rowIndex) {
        return getRow(rowIndex).findElement(By.cssSelector("input[type='checkbox']")).isSelected();
    }

    public void setRowAppSelected(int rowIndex, boolean select) {
        WebElement cb = getRow(rowIndex).findElement(By.cssSelector("input[type='checkbox']"));
        if (cb.isSelected() != select) {
            clickWithScript(cb);
            wait.until(d -> isRowAppSelected(rowIndex) == select);
        }
        UiSync.pace();
    }

    public boolean isHeaderAppSelected() {
        return wait.until(ExpectedConditions.presenceOfElementLocated(HEADER_APP_CHECKBOX)).isSelected();
    }

    public void toggleHeaderAppCheckbox() {
        WebElement cb = wait.until(ExpectedConditions.presenceOfElementLocated(HEADER_APP_CHECKBOX));
        clickWithScript(cb);
        UiSync.pace();
    }

    public boolean hasNextPage() {
        List<WebElement> next = driver.findElements(PAGINATION_NEXT);
        return !next.isEmpty() && next.get(0).isEnabled();
    }

    public void goToNextPage() {
        String activeBefore = getActivePageNumber();
        WebElement next = wait.until(ExpectedConditions.elementToBeClickable(PAGINATION_NEXT));
        clickWithScript(next);
        wait.until(d -> !getActivePageNumber().equals(activeBefore));
        UiSync.waitForBusyIndicatorsToClear(driver);
        UiSync.pace();
    }

    public void goToPrevPage() {
        String activeBefore = getActivePageNumber();
        WebElement prev = wait.until(ExpectedConditions.elementToBeClickable(PAGINATION_PREV));
        clickWithScript(prev);
        wait.until(d -> !getActivePageNumber().equals(activeBefore));
        UiSync.waitForBusyIndicatorsToClear(driver);
        UiSync.pace();
    }

    public String getActivePageNumber() {
        List<WebElement> active = driver.findElements(PAGINATION_ACTIVE);
        return active.isEmpty() ? "1" : active.get(0).getText().trim();
    }

    public List<String> getAllVisibleRowKeys() {
        List<String> keys = new ArrayList<>();
        for (WebElement row : driver.findElements(TABLE_ROWS)) {
            String key = row.getAttribute("data-row-key");
            keys.add(key == null ? "" : key.trim());
        }
        return keys;
    }

    public String getPaginationTotalText() {
        List<WebElement> total = driver.findElements(By.cssSelector(".ant-pagination-total-text"));
        return total.isEmpty() ? "" : total.get(0).getText().trim();
    }

    public int getLastPageNumber() {
        int max = 1;
        for (WebElement item : driver.findElements(By.cssSelector(".ant-pagination-item"))) {
            String title = item.getAttribute("title");
            String text = title != null && !title.isBlank() ? title.trim() : item.getText().trim();
            try {
                int n = Integer.parseInt(text);
                if (n > max) {
                    max = n;
                }
            } catch (NumberFormatException ignored) {
                // non-numeric item
            }
        }
        return max;
    }

    public void goToPage(int pageNumber) {
        String target = String.valueOf(pageNumber);
        if (target.equals(getActivePageNumber())) {
            return;
        }
        By pageLocator = By.cssSelector(".ant-pagination-item-" + pageNumber);
        WebElement pageBtn = wait.until(ExpectedConditions.elementToBeClickable(pageLocator));
        clickWithScript(pageBtn);
        wait.until(d -> target.equals(getActivePageNumber()));
        UiSync.waitForBusyIndicatorsToClear(driver);
        UiSync.pace();
    }

    public int goToLastPage() {
        int last = getLastPageNumber();
        goToPage(last);
        return last;
    }

    public void goToFirstPage() {
        goToPage(1);
    }

    // =========================================================================
    // Row Inline Financial Calculations & Denial Fields
    // =========================================================================

    public void setRowAllowed(int rowIndex, String value) {
        setRowTextInput(rowIndex, 2, value);
    }

    public void setRowPaid(int rowIndex, String value) {
        setRowTextInput(rowIndex, 3, value);
    }

    public void setRowDenialCode(int rowIndex, String value) {
        setRowTextInput(rowIndex, 7, value);
    }

    public String getRowCharges(int rowIndex) {
        return getRowTextInput(getRow(rowIndex), 0);
    }

    public String getRowOutBal(int rowIndex) {
        return getRowTextInput(getRow(rowIndex), 1);
    }

    public String getRowAllowed(int rowIndex) {
        return getRowTextInput(getRow(rowIndex), 2);
    }

    public String getRowPaid(int rowIndex) {
        return getRowTextInput(getRow(rowIndex), 3);
    }

    public String getRowAdjustment(int rowIndex) {
        return getRowTextInput(getRow(rowIndex), 4);
    }

    public String getRowBalance(int rowIndex) {
        return getRowTextInput(getRow(rowIndex), 5);
    }

    public String getRowDenialCode(int rowIndex) {
        return getRowTextInput(getRow(rowIndex), 7);
    }

    public String getRowStatus(int rowIndex) {
        WebElement sel = getRow(rowIndex).findElement(By.cssSelector(".ant-select"));
        return sel.getText().trim();
    }

    public List<String> getRowStatusOptions(int rowIndex) {
        WebElement sel = getRow(rowIndex).findElement(By.cssSelector(".ant-select"));
        scrollToCenter(sel);
        sel.click();
        List<WebElement> opts = waitForDropdownOptions(OPEN_DROPDOWN_OPTIONS, UiSync.timeoutSeconds());
        List<String> names = new ArrayList<>();
        for (WebElement o : opts) {
            String t = o.getText().trim();
            if (!t.isEmpty()) {
                names.add(t);
            }
        }
        driver.switchTo().activeElement().sendKeys(Keys.ESCAPE);
        return names;
    }

    public void selectRowStatus(int rowIndex, String optionText) {
        WebElement sel = getRow(rowIndex).findElement(By.cssSelector(".ant-select"));
        scrollToCenter(sel);
        sel.click();
        for (WebElement o : waitForDropdownOptions(OPEN_DROPDOWN_OPTIONS, UiSync.timeoutSeconds())) {
            if (o.getText().trim().equalsIgnoreCase(optionText.trim())) {
                clickWithScript(o);
                wait.until(d -> d.findElements(OPEN_DROPDOWN_OPTIONS).isEmpty());
                UiSync.pace();
                return;
            }
        }
        driver.switchTo().activeElement().sendKeys(Keys.ESCAPE);
    }

    // =========================================================================
    // Attachments Modal
    // =========================================================================

    public void openRowAttachModal(int rowIndex) {
        WebElement btn = getRow(rowIndex).findElement(By.xpath(".//button[contains(normalize-space(),'Attach')]"));
        clickWithScript(btn);
        wait.until(ExpectedConditions.visibilityOfElementLocated(OPEN_MODAL));
        UiSync.pace();
    }

    public boolean isAttachModalOpen() {
        return !driver.findElements(OPEN_MODAL).isEmpty()
                && driver.findElement(OPEN_MODAL).isDisplayed();
    }

    public String getAttachModalText() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(OPEN_MODAL)).getText().trim();
    }

    public String uploadFileInAttachModal(String absoluteFilePath) {
        List<WebElement> toastsBefore = driver.findElements(TOASTS);
        WebElement fileInput = wait.until(ExpectedConditions.presenceOfElementLocated(MODAL_FILE_INPUT));
        fileInput.sendKeys(absoluteFilePath);
        if (!driver.findElements(MODAL_UPLOAD_BTN).isEmpty() && driver.findElement(MODAL_UPLOAD_BTN).isEnabled()) {
            clickWithScript(driver.findElement(MODAL_UPLOAD_BTN));
        }
        try {
            new WebDriverWait(driver, Duration.ofSeconds(5)).until(d -> hasNewToast(toastsBefore));
        } catch (TimeoutException ignored) {
            // Feedback may be inline inside modal
        }
        UiSync.waitForBusyIndicatorsToClear(driver);
        UiSync.pace();
        return getVisibleMessages();
    }

    public void closeAttachModal() {
        if (isAttachModalOpen()) {
            WebElement closeBtn = wait.until(ExpectedConditions.presenceOfElementLocated(MODAL_CLOSE_BTN));
            clickWithScript(closeBtn);
            wait.until(d -> d.findElements(OPEN_MODAL).isEmpty());
            UiSync.pace();
        }
    }

    // =========================================================================
    // Validation, Feedback & Network Safety Helpers
    // =========================================================================

    public List<String> getFieldErrorMessages() {
        List<String> errs = new ArrayList<>();
        for (WebElement el : driver.findElements(FIELD_ERRORS)) {
            try {
                if (el.isDisplayed() && !el.getText().isBlank()) {
                    errs.add(el.getText().trim());
                }
            } catch (StaleElementReferenceException ignored) {
                // Element refreshed
            }
        }
        return errs;
    }

    public String getVisibleMessages() {
        List<String> msgs = new ArrayList<>(getFieldErrorMessages());
        for (WebElement el : driver.findElements(TOASTS)) {
            try {
                if (el.isDisplayed() && !el.getText().isBlank()) {
                    msgs.add(el.getText().trim().replaceAll("\\s+", " "));
                }
            } catch (StaleElementReferenceException ignored) {
                // Toast dismissed
            }
        }
        return String.join(" | ", msgs);
    }

    public int getSuccessfulPaymentPostCount() {
        Object res = js.executeScript(
                "return (window.__aipNet || []).filter(e => (e.method === 'POST' || e.method === 'PUT')"
                        + " && /(apply|post|save|submit)/i.test(e.url)"
                        + " && !/(search|upload|attach|auth|login)/i.test(e.url)"
                        + " && e.status >= 200 && e.status < 300).length;");
        return res == null ? 0 : ((Number) res).intValue();
    }

    public int getServerErrorCount() {
        Object res = js.executeScript(
                "return (window.__aipNet || []).filter(e => e.status >= 500).length;");
        return res == null ? 0 : ((Number) res).intValue();
    }

    private void installNetworkMonitor() {
        js.executeScript(
                "if (!window.__aipHooked) {\n"
                + "  window.__aipHooked = true; window.__aipNet = []; window.__aipInFlight = 0; window.__aipDone = 0;\n"
                + "  const oo = XMLHttpRequest.prototype.open, os = XMLHttpRequest.prototype.send;\n"
                + "  XMLHttpRequest.prototype.open = function(m, u) { this.__m = m; this.__u = u; return oo.apply(this, arguments); };\n"
                + "  XMLHttpRequest.prototype.send = function() {\n"
                + "    window.__aipInFlight++;\n"
                + "    this.addEventListener('loadend', () => {\n"
                + "      window.__aipNet.push({ method: String(this.__m).toUpperCase(), url: String(this.__u), status: this.status });\n"
                + "      window.__aipInFlight = Math.max(0, window.__aipInFlight - 1); window.__aipDone++;\n"
                + "    });\n"
                + "    return os.apply(this, arguments);\n"
                + "  };\n"
                + "  const of = window.fetch;\n"
                + "  window.fetch = function(u, opts) {\n"
                + "    window.__aipInFlight++;\n"
                + "    const m = (opts && opts.method) ? String(opts.method).toUpperCase() : 'GET';\n"
                + "    return of.apply(this, arguments).then(r => {\n"
                + "      window.__aipNet.push({ method: m, url: String(u), status: r.status });\n"
                + "      return r;\n"
                + "    }).finally(() => { window.__aipInFlight = Math.max(0, window.__aipInFlight - 1); window.__aipDone++; });\n"
                + "  };\n"
                + "}");
    }

    private long getCompletedNetworkCount() {
        Object r = js.executeScript("return window.__aipDone || 0;");
        return r == null ? 0 : ((Number) r).longValue();
    }

    private long getInFlightNetworkCount() {
        Object r = js.executeScript("return window.__aipInFlight || 0;");
        return r == null ? 0 : ((Number) r).longValue();
    }

    private boolean hasNewToast(List<WebElement> before) {
        for (WebElement el : driver.findElements(TOASTS)) {
            try {
                if (!before.contains(el) && el.isDisplayed() && !el.getText().isBlank()) {
                    return true;
                }
            } catch (StaleElementReferenceException ignored) {
                // dismissed
            }
        }
        return false;
    }

    private WebElement getRow(int rowIndex) {
        List<WebElement> rows = wait.until(d -> {
            List<WebElement> found = d.findElements(TABLE_ROWS);
            return found.size() > rowIndex ? found : null;
        });
        return rows.get(rowIndex);
    }

    private String getRowTextInput(WebElement row, int inputIndex) {
        List<WebElement> inputs = row.findElements(By.cssSelector("input:not([type='checkbox']):not([type='search'])"));
        if (inputs.size() <= inputIndex) {
            return "";
        }
        String v = inputs.get(inputIndex).getAttribute("value");
        return v == null ? "" : v.trim();
    }

    private void setRowTextInput(int rowIndex, int inputIndex, String value) {
        List<WebElement> inputs = getRow(rowIndex).findElements(By.cssSelector("input:not([type='checkbox']):not([type='search'])"));
        if (inputs.size() <= inputIndex) {
            throw new IllegalStateException("Expected at least " + (inputIndex + 1) + " row inputs, found " + inputs.size());
        }
        WebElement inp = inputs.get(inputIndex);
        scrollToCenter(inp);
        js.executeScript("arguments[0].focus();", inp);
        inp.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        if (value != null && !value.isEmpty()) {
            inp.sendKeys(value);
        }
        inp.sendKeys(Keys.TAB);
        UiSync.pace();
    }

    private void typeById(String id, String value) {
        typeByLocator(By.id(id), value);
    }

    private void typeByLocator(By locator, String value) {
        WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
        scrollToCenter(el);
        js.executeScript("arguments[0].focus();", el);
        el.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        if (value != null && !value.isEmpty()) {
            el.sendKeys(value);
        }
        el.sendKeys(Keys.TAB);
        UiSync.pace();
    }

    private String getValueByLocator(By locator) {
        WebElement el = wait.until(ExpectedConditions.presenceOfElementLocated(locator));
        String v = el.getAttribute("value");
        return v == null ? "" : v;
    }

    private void scrollToCenter(WebElement el) {
        js.executeScript("arguments[0].scrollIntoView({block:'center'});", el);
    }

    private void clickWithScript(WebElement el) {
        scrollToCenter(el);
        js.executeScript("arguments[0].click();", el);
    }
}
