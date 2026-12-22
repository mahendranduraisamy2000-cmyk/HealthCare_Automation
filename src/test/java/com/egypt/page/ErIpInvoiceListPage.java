package com.egypt.page;

import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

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
import com.egypt.utills.ConfigReader;

/**
 * Page Object for Search/Modify -> Billing Details -> ER / IP Invoice List (/ip-invoice-list).
 * Prioritizes By.id and CSS selectors with 15-second explicit WebDriverWait (zero Thread.sleep).
 */
public class ErIpInvoiceListPage extends BaseClass {

    public static final String LIST_PATH = "/ip-invoice-list";

    // ---------- Navigation Menu Locators ----------
    private static final By SEARCH_MODIFY_MENU = By.xpath(
            "//span[@class='sidebar-label' and normalize-space()='Search/Modify']");
    private static final By BILLING_DETAILS_NESTED = By.xpath(
            "//div[contains(@class,'submenu-item') and contains(@class,'nested-trigger')]//span[normalize-space()='Billing Details']");
    private static final By ER_IP_INVOICE_LINK = By.cssSelector(
            "a.nested-link[href*='/ip-invoice-list']");

    // ---------- Filter Inputs & Dropdowns (verified live DOM IDs) ----------
    private static final By PAGE_TITLE = By.cssSelector("main h3.themed-title");
    private static final By INVOICE_ID_INPUT = By.id("invoice_No");
    private static final By ADMIT_FROM_INPUT = By.id("fromdate");
    private static final By ADMIT_TO_INPUT = By.id("todate");
    private static final By PAYMENT_STATUS_INPUT = By.id("status");
    private static final By PATIENT_STATUS_INPUT = By.id("patStatus");

    // ---------- Action Buttons ----------
    private static final By SEARCH_BTN = By.cssSelector("main button[type='submit']");
    private static final By RESET_BTN = By.xpath(
            "//main//button[@type='button' and normalize-space()='Reset']");

    // ---------- Dropdowns, Calendar, Table, Pagination & Feedback ----------
    private static final By OPEN_DROPDOWN = By.cssSelector(".ant-select-dropdown:not(.ant-select-dropdown-hidden)");
    private static final By OPEN_PICKER_DROPDOWN = By.cssSelector(".ant-picker-dropdown:not(.ant-picker-dropdown-hidden)");
    private static final By TABLE_HEADERS = By.cssSelector("main table thead th");
    private static final By RESULT_ROWS = By.cssSelector("main table tbody tr.ant-table-row");
    private static final By EMPTY_STATE = By.cssSelector("main .ant-empty, main .ant-empty-description");
    private static final By LOADING_SPINNER = By.cssSelector(".ant-spin-spinning, main button.ant-btn-loading");
    private static final By FIELD_ERRORS = By.cssSelector(".ant-form-item-explain-error");
    private static final By TOAST_MESSAGES = By.cssSelector(
            ".ant-message-notice-content, .ant-notification-notice-message, .ant-notification-notice-description, .ant-alert-error .ant-alert-message, .ant-alert-warning .ant-alert-message");
    private static final By PAGINATION_CONTAINER = By.cssSelector("main .ant-pagination");
    private static final By PAGINATION_PREV = By.cssSelector("main .ant-pagination-prev");
    private static final By PAGINATION_NEXT = By.cssSelector("main .ant-pagination-next");
    private static final By PAGINATION_ACTIVE = By.cssSelector("main .ant-pagination-item-active");
    private static final By PAGINATION_ITEMS = By.cssSelector("main .ant-pagination-item");

    private final WebDriver driver;
    private final WebDriverWait wait;

    public ErIpInvoiceListPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    // ---------- Navigation ----------
    public void navigateViaMenu() {
        safeClick(SEARCH_MODIFY_MENU);
        safeClick(BILLING_DETAILS_NESTED);
        safeClick(ER_IP_INVOICE_LINK);
        waitForPageLoaded();
    }

    public void openDirectly() {
        String baseUrl = ConfigReader.get("app.url").replaceAll("/$", "");
        driver.get(baseUrl + LIST_PATH);
        waitForPageLoaded();
    }

    public void waitForPageLoaded() {
        wait.until(ExpectedConditions.urlContains(LIST_PATH));
        wait.until(ExpectedConditions.visibilityOfElementLocated(PAGE_TITLE));
        wait.until(ExpectedConditions.visibilityOfElementLocated(INVOICE_ID_INPUT));
        wait.until(ExpectedConditions.visibilityOfElementLocated(SEARCH_BTN));
        waitForLoadersToClear();
        installXhrHook();
    }

    public boolean isOnListPage() {
        try {
            return driver.getCurrentUrl().contains(LIST_PATH)
                    && !driver.findElements(INVOICE_ID_INPUT).isEmpty()
                    && !driver.findElements(SEARCH_BTN).isEmpty();
        } catch (Exception e) {
            return false;
        }
    }

    public String getPageHeading() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(PAGE_TITLE)).getText().trim();
    }

    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }

    // ---------- Field Getters & Defaults ----------
    public String getInvoiceIdValue() {
        String v = wait.until(ExpectedConditions.visibilityOfElementLocated(INVOICE_ID_INPUT)).getDomProperty("value");
        return v == null ? "" : v;
    }

    public String getInvoiceIdPlaceholder() {
        String v = wait.until(ExpectedConditions.visibilityOfElementLocated(INVOICE_ID_INPUT)).getDomAttribute("placeholder");
        return v == null ? "" : v;
    }

    public String getAdmitFromDateValue() {
        String v = wait.until(ExpectedConditions.visibilityOfElementLocated(ADMIT_FROM_INPUT)).getDomProperty("value");
        return v == null ? "" : v;
    }

    public String getAdmitToDateValue() {
        String v = wait.until(ExpectedConditions.visibilityOfElementLocated(ADMIT_TO_INPUT)).getDomProperty("value");
        return v == null ? "" : v;
    }

    public String getSelectedPaymentStatus() {
        return getAntSelectValue(PAYMENT_STATUS_INPUT);
    }

    public String getSelectedPatientStatus() {
        return getAntSelectValue(PATIENT_STATUS_INPUT);
    }

    public boolean isSearchButtonDisplayed() {
        return isElementVisible(SEARCH_BTN);
    }

    public boolean isResetButtonDisplayed() {
        return isElementVisible(RESET_BTN);
    }

    // ---------- Field Actions ----------
    public void enterInvoiceId(String invoiceId) {
        WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(INVOICE_ID_INPUT));
        el.click();
        el.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        if (invoiceId != null && !invoiceId.isEmpty()) {
            el.sendKeys(invoiceId);
        }
    }

    public void setAdmitFromDate(String mmddyyyy) {
        setAntDatePicker(ADMIT_FROM_INPUT, mmddyyyy);
    }

    public void setAdmitToDate(String mmddyyyy) {
        setAntDatePicker(ADMIT_TO_INPUT, mmddyyyy);
    }

    public void clearAdmitFromDate() {
        clearAntDatePicker(ADMIT_FROM_INPUT);
    }

    public void clearAdmitToDate() {
        clearAntDatePicker(ADMIT_TO_INPUT);
    }

    public String typeRawDateAndBlur(By dateInputLocator, String rawValue) {
        WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(dateInputLocator));
        el.click();
        el.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        el.sendKeys(rawValue);
        el.sendKeys(Keys.TAB);
        closeAnyOpenPicker();
        try {
            new WebDriverWait(driver, Duration.ofSeconds(3)).until(d -> {
                String v = d.findElement(dateInputLocator).getDomProperty("value");
                return v == null || !rawValue.equals(v.trim());
            });
        } catch (TimeoutException ignored) {
            // If DatePicker genuinely retained the malformed text, return it so assertion fails
        }
        String val = driver.findElement(dateInputLocator).getDomProperty("value");
        return val == null ? "" : val;
    }

    public String typeRawAdmitFromAndBlur(String rawValue) {
        return typeRawDateAndBlur(ADMIT_FROM_INPUT, rawValue);
    }

    public String typeRawAdmitToAndBlur(String rawValue) {
        return typeRawDateAndBlur(ADMIT_TO_INPUT, rawValue);
    }

    /**
     * Exercises calendar navigation (<, >, <<, >>), date selection, clear (x), and Today shortcut.
     */
    public Map<String, String> exerciseDatePickerPopup(boolean isFromDate) {
        By locator = isFromDate ? ADMIT_FROM_INPUT : ADMIT_TO_INPUT;
        Map<String, String> results = new LinkedHashMap<>();

        WebElement input = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
        safeClickElement(input);
        WebElement popup = wait.until(ExpectedConditions.visibilityOfElementLocated(OPEN_PICKER_DROPDOWN));

        String initialHeader = popup.findElement(By.cssSelector(".ant-picker-header-view")).getText().trim();
        results.put("initialHeader", initialHeader);

        // Navigate previous year (<<) and previous month (<) using JS click to avoid picker transition interception
        JavascriptExecutor js = (JavascriptExecutor) driver;
        js.executeScript("arguments[0].click();", popup.findElement(By.cssSelector(".ant-picker-header-super-prev-btn")));
        String afterSuperPrev = popup.findElement(By.cssSelector(".ant-picker-header-view")).getText().trim();
        results.put("afterSuperPrev", afterSuperPrev);

        js.executeScript("arguments[0].click();", popup.findElement(By.cssSelector(".ant-picker-header-prev-btn")));
        String afterPrevMonth = popup.findElement(By.cssSelector(".ant-picker-header-view")).getText().trim();
        results.put("afterPrevMonth", afterPrevMonth);

        // Navigate next month (>) and next year (>>)
        js.executeScript("arguments[0].click();", popup.findElement(By.cssSelector(".ant-picker-header-next-btn")));
        js.executeScript("arguments[0].click();", popup.findElement(By.cssSelector(".ant-picker-header-super-next-btn")));

        // Pick day 10 of visible month
        List<WebElement> cells = popup.findElements(By.cssSelector("td.ant-picker-cell-in-view .ant-picker-cell-inner"));
        for (WebElement cell : cells) {
            if ("10".equals(cell.getText().trim())) {
                js.executeScript("arguments[0].click();", cell);
                break;
            }
        }
        String pickedVal = input.getDomProperty("value");
        results.put("pickedDate", pickedVal == null ? "" : pickedVal);

        // Clear via (x) icon
        clearAntDatePicker(locator);
        String clearedVal = input.getDomProperty("value");
        results.put("clearedDate", clearedVal == null ? "" : clearedVal);

        // Reopen and click Today
        safeClickElement(input);
        popup = wait.until(ExpectedConditions.visibilityOfElementLocated(OPEN_PICKER_DROPDOWN));
        WebElement todayBtn = wait.until(ExpectedConditions.presenceOfElementLocated(
                By.cssSelector(".ant-picker-dropdown:not(.ant-picker-dropdown-hidden) .ant-picker-now-btn, .ant-picker-dropdown:not(.ant-picker-dropdown-hidden) .ant-picker-today-btn")));
        js.executeScript("arguments[0].click();", todayBtn);
        String todayVal = input.getDomProperty("value");
        results.put("todayDate", todayVal == null ? "" : todayVal);

        closeAnyOpenPicker();
        try {
            new WebDriverWait(driver, Duration.ofSeconds(3))
                    .until(ExpectedConditions.invisibilityOfElementLocated(OPEN_PICKER_DROPDOWN));
        } catch (TimeoutException ignored) {
        }
        return results;
    }

    public List<String> getPaymentStatusOptions() {
        return getAntSelectOptions(PAYMENT_STATUS_INPUT);
    }

    public List<String> getPatientStatusOptions() {
        return getAntSelectOptions(PATIENT_STATUS_INPUT);
    }

    public void selectPaymentStatus(String optionText) {
        selectAntOption(PAYMENT_STATUS_INPUT, optionText);
    }

    public void selectPatientStatus(String optionText) {
        selectAntOption(PATIENT_STATUS_INPUT, optionText);
    }

    public void clickSearch() {
        installXhrHook();
        long beforeSeq = readDoneSeq();
        safeClick(SEARCH_BTN);
        waitForNetworkSettle(beforeSeq);
    }

    public void clickReset() {
        installXhrHook();
        long beforeSeq = readDoneSeq();
        safeClick(RESET_BTN);
        waitForNetworkSettle(beforeSeq);
    }

    // ---------- Results Grid & Rows ----------
    public List<String> getTableHeaders() {
        List<String> headers = new ArrayList<>();
        for (WebElement th : driver.findElements(TABLE_HEADERS)) {
            String t = th.getText().trim();
            if (!t.isEmpty()) {
                headers.add(t);
            }
        }
        return headers;
    }

    public int getRowCount() {
        return driver.findElements(RESULT_ROWS).size();
    }

    public boolean isEmptyStateDisplayed() {
        return isElementVisible(EMPTY_STATE) || getRowCount() == 0;
    }

    /**
     * Reads all visible invoice rows into structured maps (HIPAA-safe: stores masked patient indicator, never logs PII).
     */
    public List<Map<String, String>> getVisibleRows() {
        List<Map<String, String>> rows = new ArrayList<>();
        for (int attempt = 0; attempt < 3; attempt++) {
            try {
                rows.clear();
                List<WebElement> trs = driver.findElements(RESULT_ROWS);
                for (WebElement tr : trs) {
                    List<WebElement> tds = tr.findElements(By.tagName("td"));
                    if (tds.size() >= 9) {
                        Map<String, String> row = new LinkedHashMap<>();
                        row.put("invoiceId", tds.get(0).getText().trim());
                        row.put("hasPatientName", tds.get(1).getText().trim().isEmpty() ? "false" : "true");
                        row.put("admitDate", tds.get(2).getText().trim());
                        row.put("dischargeDate", tds.get(3).getText().trim());
                        row.put("patientStatus", tds.get(4).getText().trim());
                        row.put("type", tds.get(5).getText().trim());
                        row.put("insurance", tds.get(6).getText().trim());
                        row.put("paymentStatus", tds.get(7).getText().trim());
                        row.put("hasViewBtn", tds.get(8).findElements(
                                By.xpath(".//button[contains(normalize-space(),'View Invoice')]")).isEmpty()
                                ? "false" : "true");
                        rows.add(row);
                    }
                }
                return rows;
            } catch (StaleElementReferenceException ignored) {
                // Retry once table settles
            }
        }
        return rows;
    }

    public void clickViewInvoiceForRow(int rowIndex) {
        List<WebElement> rows = wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(RESULT_ROWS));
        if (rowIndex < 0 || rowIndex >= rows.size()) {
            throw new IllegalArgumentException("Row index " + rowIndex + " out of bounds for " + rows.size() + " rows");
        }
        WebElement viewBtn = rows.get(rowIndex).findElement(
                By.xpath(".//button[contains(normalize-space(),'View Invoice')]"));
        safeClickElement(viewBtn);
        wait.until(ExpectedConditions.urlContains(ErIpInvoiceDetailsPage.DETAILS_PATH));
    }

    public boolean clickViewInvoiceByInvoiceId(String invoiceId) {
        List<WebElement> rows = driver.findElements(RESULT_ROWS);
        for (WebElement tr : rows) {
            List<WebElement> tds = tr.findElements(By.tagName("td"));
            if (!tds.isEmpty() && invoiceId.equals(tds.get(0).getText().trim())) {
                WebElement viewBtn = tr.findElement(By.xpath(".//button[contains(normalize-space(),'View Invoice')]"));
                safeClickElement(viewBtn);
                wait.until(ExpectedConditions.urlContains(ErIpInvoiceDetailsPage.DETAILS_PATH));
                return true;
            }
        }
        return false;
    }

    // ---------- Pagination ----------
    public boolean isPaginationVisible() {
        return isElementVisible(PAGINATION_CONTAINER);
    }

    public int getActivePageNumber() {
        List<WebElement> active = driver.findElements(PAGINATION_ACTIVE);
        if (active.isEmpty()) return 1;
        try {
            return Integer.parseInt(active.get(0).getText().trim());
        } catch (NumberFormatException e) {
            return 1;
        }
    }

    public boolean isPreviousDisabled() {
        List<WebElement> prev = driver.findElements(PAGINATION_PREV);
        if (prev.isEmpty()) return true;
        String cls = prev.get(0).getDomAttribute("class");
        String aria = prev.get(0).getDomAttribute("aria-disabled");
        return (cls != null && cls.contains("ant-pagination-disabled")) || "true".equalsIgnoreCase(aria);
    }

    public boolean isNextDisabled() {
        List<WebElement> next = driver.findElements(PAGINATION_NEXT);
        if (next.isEmpty()) return true;
        String cls = next.get(0).getDomAttribute("class");
        String aria = next.get(0).getDomAttribute("aria-disabled");
        return (cls != null && cls.contains("ant-pagination-disabled")) || "true".equalsIgnoreCase(aria);
    }

    public List<Integer> getVisiblePageNumbers() {
        List<Integer> pages = new ArrayList<>();
        for (WebElement item : driver.findElements(PAGINATION_ITEMS)) {
            try {
                pages.add(Integer.parseInt(item.getText().trim()));
            } catch (NumberFormatException ignored) {
            }
        }
        return pages;
    }

    public void clickNextPage() {
        int before = getActivePageNumber();
        safeClick(PAGINATION_NEXT);
        wait.until(d -> getActivePageNumber() != before || isNextDisabled());
        waitForLoadersToClear();
    }

    public void clickPreviousPage() {
        int before = getActivePageNumber();
        safeClick(PAGINATION_PREV);
        wait.until(d -> getActivePageNumber() != before || isPreviousDisabled());
        waitForLoadersToClear();
    }

    public void clickPageNumber(int pageNumber) {
        By pageLocator = By.cssSelector("main .ant-pagination-item-" + pageNumber);
        safeClick(pageLocator);
        wait.until(d -> getActivePageNumber() == pageNumber);
        waitForLoadersToClear();
    }

    // ---------- Feedback & Health Checks ----------
    public List<String> getFieldValidationErrors() {
        List<String> errs = new ArrayList<>();
        for (WebElement e : driver.findElements(FIELD_ERRORS)) {
            if (e.isDisplayed()) {
                String t = e.getText().trim();
                if (!t.isEmpty()) errs.add(t);
            }
        }
        return errs;
    }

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

    // ---------- Internal Helpers (Zero Thread.sleep) ----------
    private String getAntSelectValue(By inputLocator) {
        WebElement input = wait.until(ExpectedConditions.presenceOfElementLocated(inputLocator));
        WebElement select = input.findElement(By.xpath("./ancestor::div[contains(@class,'ant-select')][1]"));
        List<WebElement> item = select.findElements(By.cssSelector(".ant-select-selection-item"));
        return item.isEmpty() ? "" : item.get(0).getText().trim();
    }

    private List<String> getAntSelectOptions(By inputLocator) {
        WebElement input = wait.until(ExpectedConditions.presenceOfElementLocated(inputLocator));
        WebElement selector = input.findElement(By.xpath("./ancestor::div[contains(@class,'ant-select-selector')][1]"));
        safeClickElement(selector);
        WebElement dropdown = wait.until(ExpectedConditions.visibilityOfElementLocated(OPEN_DROPDOWN));
        List<String> options = new ArrayList<>();
        for (WebElement opt : dropdown.findElements(By.cssSelector(".ant-select-item-option"))) {
            String t = opt.getText().trim();
            if (!t.isEmpty()) options.add(t);
        }
        new Actions(driver).sendKeys(Keys.ESCAPE).perform();
        wait.until(ExpectedConditions.invisibilityOfElementLocated(OPEN_DROPDOWN));
        return options;
    }

    private void selectAntOption(By inputLocator, String optionText) {
        WebElement input = wait.until(ExpectedConditions.presenceOfElementLocated(inputLocator));
        WebElement selector = input.findElement(By.xpath("./ancestor::div[contains(@class,'ant-select-selector')][1]"));
        safeClickElement(selector);
        WebElement dropdown = wait.until(ExpectedConditions.visibilityOfElementLocated(OPEN_DROPDOWN));
        List<WebElement> opts = dropdown.findElements(By.cssSelector(".ant-select-item-option"));
        for (WebElement opt : opts) {
            if (opt.getText().trim().equalsIgnoreCase(optionText.trim())) {
                safeClickElement(opt);
                wait.until(ExpectedConditions.invisibilityOfElementLocated(OPEN_DROPDOWN));
                return;
            }
        }
        new Actions(driver).sendKeys(Keys.ESCAPE).perform();
        throw new IllegalArgumentException("Option [" + optionText + "] not found in dropdown");
    }

    private void setAntDatePicker(By inputLocator, String mmddyyyy) {
        WebElement input = wait.until(ExpectedConditions.visibilityOfElementLocated(inputLocator));
        safeClickElement(input);
        input.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        if (mmddyyyy != null && !mmddyyyy.isEmpty()) {
            input.sendKeys(mmddyyyy);
            input.sendKeys(Keys.ENTER);
        } else {
            clearAntDatePicker(inputLocator);
        }
        closeAnyOpenPicker();
    }

    private void clearAntDatePicker(By inputLocator) {
        WebElement input = wait.until(ExpectedConditions.visibilityOfElementLocated(inputLocator));
        WebElement picker = input.findElement(By.xpath("./ancestor::div[contains(@class,'ant-picker')][1]"));
        new Actions(driver).moveToElement(picker).perform();
        List<WebElement> clearBtns = picker.findElements(By.cssSelector(".ant-picker-clear"));
        if (!clearBtns.isEmpty()) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", clearBtns.get(0));
        } else {
            input.click();
            input.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE, Keys.ENTER);
        }
        closeAnyOpenPicker();
    }

    private void closeAnyOpenPicker() {
        try {
            if (!driver.findElements(OPEN_PICKER_DROPDOWN).isEmpty()) {
                new Actions(driver).sendKeys(Keys.ESCAPE).perform();
            }
        } catch (Exception ignored) {
        }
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
            "if (!window.__erIpNetHook) {" +
            "  window.__erIpNetHook = true;" +
            "  window.__erIpPending = 0;" +
            "  window.__erIpDoneSeq = 0;" +
            "  var origOpen = XMLHttpRequest.prototype.open;" +
            "  var origSend = XMLHttpRequest.prototype.send;" +
            "  XMLHttpRequest.prototype.open = function() { this.__track = true; return origOpen.apply(this, arguments); };" +
            "  XMLHttpRequest.prototype.send = function() {" +
            "    if (this.__track) { window.__erIpPending++; this.addEventListener('loadend', function() { window.__erIpPending = Math.max(0, window.__erIpPending - 1); window.__erIpDoneSeq++; }); }" +
            "    return origSend.apply(this, arguments);" +
            "  };" +
            "  if (window.fetch) {" +
            "    var origFetch = window.fetch;" +
            "    window.fetch = function() {" +
            "      window.__erIpPending++;" +
            "      return origFetch.apply(this, arguments).finally(function() { window.__erIpPending = Math.max(0, window.__erIpPending - 1); window.__erIpDoneSeq++; });" +
            "    };" +
            "  }" +
            "}");
    }

    private long readDoneSeq() {
        Object o = ((JavascriptExecutor) driver).executeScript("return window.__erIpDoneSeq || 0;");
        return o instanceof Number ? ((Number) o).longValue() : 0L;
    }

    private void waitForNetworkSettle(long beforeSeq) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(10)).until(d -> {
                Object res = ((JavascriptExecutor) d).executeScript(
                        "return (window.__erIpDoneSeq || 0) > arguments[0] && (window.__erIpPending || 0) === 0;",
                        beforeSeq);
                return Boolean.TRUE.equals(res);
            });
        } catch (TimeoutException ignored) {
        }
        waitForLoadersToClear();
    }
}
