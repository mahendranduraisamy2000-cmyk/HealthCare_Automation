package com.egypt.page;

import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.ElementNotInteractableException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.FluentWait;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.egypt.utills.BaseClass;

/**
 * Page Object Model for Billing Details -> Payment Records
 * (/ehb-QA/payment/record/search-detail) and its interlinked Select Patient screen
 * (/ehb-QA/patient/search?source=paymentrecord).
 *
 * Engineering & Compliance Standards:
 * - Prioritizes By.id and stable CSS selectors.
 * - Strictly explicit FluentWait / WebDriverWait + ExpectedConditions (zero Thread.sleep()).
 * - HIPAA Test Hygiene: never hardcode patient PII; callers mask names in assertion logs.
 */
public class PaymentRecordsPage extends BaseClass {

    private static final String SPR_PATH = "/payment/record/search-detail";
    private static final String PATIENT_SEARCH_PATH = "/patient/search";
    private static final DateTimeFormatter UI_DATE_FMT = DateTimeFormatter.ofPattern("MM/dd/yyyy");

    private final WebDriverWait wait;

    // ==================== Payment Records Locators ====================
    private static final By PAGE_HEADING = By.xpath("//main//h2[contains(normalize-space(),'Search Payment Records')]");
    private static final By PATIENT_NAME_INPUT = By.id("patientName");
    private static final By PATIENT_ID_INPUT = By.id("pid");
    private static final By PHYSICIAN_INPUT = By.id("doid");
    private static final By START_DATE_INPUT = By.id("startDate");
    private static final By END_DATE_INPUT = By.id("endDate");
    private static final By RADIO_ENTRY_DATE = By.cssSelector("input[name='displayType'][value='1']");
    private static final By RADIO_DOS = By.cssSelector("input[name='displayType'][value='2']");

    private static final By SEARCH_PATIENT_BTN = By.xpath("//main//button[contains(normalize-space(),'Search Patient')]");
    private static final By RESET_BTN = By.xpath("//main//button[normalize-space()='Reset']");
    private static final By SEARCH_BTN = By.cssSelector("main button[type='submit']");
    private static final By GO_BACK_BTN = By.xpath("//main//button[contains(normalize-space(),'Go Back')]");

    // ==================== Results Grid & Apply Locators ====================
    private static final By RESULTS_CARD_TITLE = By.xpath("//main//*[contains(normalize-space(),'Unapplied Payment Records')]");
    private static final By APPLY_SELECTED_BTN = By.xpath("//main//button[contains(normalize-space(),'Apply Selected')]");
    private static final By TABLE_HEADERS = By.cssSelector(".ant-table-thead th");
    private static final By DATA_ROWS = By.cssSelector(".ant-table-tbody tr.ant-table-row");
    private static final By HEADER_CHECKBOX = By.cssSelector(".ant-table-thead input[type='checkbox']");
    private static final By HEADER_CHECKBOX_WRAPPER = By.cssSelector(".ant-table-thead .ant-checkbox");
    private static final By EMPTY_PLACEHOLDER = By.cssSelector(".ant-table-placeholder, .ant-empty-description");

    // ==================== Select Patient Locators ====================
    private static final By SELECT_PATIENT_HEADING = By.xpath("//main//h2[contains(normalize-space(),'Select Patient')]");
    private static final By PAT_SEARCH_BTN = By.xpath("//main//button[normalize-space()='Search']");

    // ==================== Ant Design Shared Locators ====================
    private static final By LOADING_SPINNER = By.cssSelector(".ant-spin-spinning");
    private static final By LOADING_BTN = By.cssSelector("main button.ant-btn-loading");
    private static final By TOAST_OR_ALERT = By.cssSelector(
            ".ant-message-notice-content, .ant-notification-notice, .ant-alert-message, .ant-alert-description");
    private static final By INLINE_ERRORS = By.cssSelector(".ant-form-item-explain-error");
    private static final By VISIBLE_PICKER_DROPDOWN = By.cssSelector(".ant-picker-dropdown:not(.ant-picker-dropdown-hidden)");
    private static final By OPEN_SELECT_DROPDOWN = By.cssSelector(".ant-select-dropdown:not(.ant-select-dropdown-hidden)");

    public PaymentRecordsPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    private JavascriptExecutor js() {
        return (JavascriptExecutor) driver;
    }

    private FluentWait<WebDriver> fluentWait(int timeoutSec) {
        return new FluentWait<>(driver)
                .withTimeout(Duration.ofSeconds(timeoutSec))
                .pollingEvery(Duration.ofMillis(300))
                .ignoring(NoSuchElementException.class)
                .ignoring(StaleElementReferenceException.class)
                .ignoring(ElementNotInteractableException.class)
                .ignoring(ElementClickInterceptedException.class);
    }

    private void scrollCenter(WebElement el) {
        js().executeScript("arguments[0].scrollIntoView({block:'center', inline:'nearest'});", el);
    }

    private void execJsClick(WebElement el) {
        js().executeScript("arguments[0].click();", el);
    }

    private void safeClick(WebElement el) {
        wait.until(ExpectedConditions.visibilityOf(el));
        scrollCenter(el);
        try {
            el.click();
        } catch (ElementClickInterceptedException e) {
            execJsClick(el);
        }
    }

    private void clearAndType(By locator, String value) {
        WebElement el = fluentWait(15).until(ExpectedConditions.visibilityOfElementLocated(locator));
        scrollCenter(el);
        safeClick(el);
        el.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        if (value != null && !value.isEmpty()) {
            el.sendKeys(value);
        }
    }

    private void waitForSpinnersGone() {
        try {
            fluentWait(20).until(d -> d.findElements(LOADING_SPINNER).isEmpty()
                    && d.findElements(LOADING_BTN).isEmpty());
        } catch (Exception ignored) {
            // Fast response
        }
    }

    // ==================== SPA Navigation ====================

    public void navigateToSearchPaymentRecords() {
        By link = By.cssSelector("a[href*='/payment/record/search-detail']");
        WebElement a = fluentWait(20).until(ExpectedConditions.presenceOfElementLocated(link));
        execJsClick(a);
        fluentWait(20).until(ExpectedConditions.urlContains(SPR_PATH));
        fluentWait(20).until(ExpectedConditions.visibilityOfElementLocated(PAGE_HEADING));
        fluentWait(20).until(ExpectedConditions.visibilityOfElementLocated(SEARCH_BTN));
        waitForSpinnersGone();
    }

    public boolean isOnSearchPaymentRecordsPage() {
        return getApplnUrl().contains(SPR_PATH)
                && !driver.findElements(PAGE_HEADING).isEmpty()
                && !driver.findElements(SEARCH_BTN).isEmpty();
    }

    public boolean areAllSearchControlsDisplayed() {
        return isOnSearchPaymentRecordsPage()
                && !driver.findElements(PATIENT_NAME_INPUT).isEmpty()
                && !driver.findElements(PATIENT_ID_INPUT).isEmpty()
                && !driver.findElements(PHYSICIAN_INPUT).isEmpty()
                && !driver.findElements(START_DATE_INPUT).isEmpty()
                && !driver.findElements(END_DATE_INPUT).isEmpty()
                && !driver.findElements(RADIO_ENTRY_DATE).isEmpty()
                && !driver.findElements(RADIO_DOS).isEmpty()
                && !driver.findElements(SEARCH_PATIENT_BTN).isEmpty()
                && !driver.findElements(RESET_BTN).isEmpty()
                && !driver.findElements(GO_BACK_BTN).isEmpty();
    }

    public void clickGoBack() {
        WebElement btn = fluentWait(15).until(ExpectedConditions.elementToBeClickable(GO_BACK_BTN));
        safeClick(btn);
    }

    // ==================== Filter Field Accessors & Controls ====================

    public void enterPatientName(String name) {
        clearAndType(PATIENT_NAME_INPUT, name);
    }

    public String getPatientNameValue() {
        String v = fluentWait(15).until(ExpectedConditions.presenceOfElementLocated(PATIENT_NAME_INPUT))
                .getDomProperty("value");
        return v == null ? "" : v;
    }

    public String getPatientIdValue() {
        String v = fluentWait(15).until(ExpectedConditions.presenceOfElementLocated(PATIENT_ID_INPUT))
                .getDomProperty("value");
        return v == null ? "" : v.trim();
    }

    public String getSelectedProviderText() {
        List<WebElement> items = driver.findElements(By.xpath(
                "//input[@id='doid']/ancestor::div[contains(@class,'ant-select-selector')]//span[contains(@class,'ant-select-selection-item')]"));
        return items.isEmpty() ? "" : items.get(0).getText().trim();
    }

    public String getStartDateValue() {
        String v = fluentWait(15).until(ExpectedConditions.presenceOfElementLocated(START_DATE_INPUT))
                .getDomProperty("value");
        return v == null ? "" : v.trim();
    }

    public String getEndDateValue() {
        String v = fluentWait(15).until(ExpectedConditions.presenceOfElementLocated(END_DATE_INPUT))
                .getDomProperty("value");
        return v == null ? "" : v.trim();
    }

    public boolean isEntryDateSelected() {
        return fluentWait(15).until(ExpectedConditions.presenceOfElementLocated(RADIO_ENTRY_DATE)).isSelected();
    }

    public boolean isDosSelected() {
        return fluentWait(15).until(ExpectedConditions.presenceOfElementLocated(RADIO_DOS)).isSelected();
    }

    public void selectEntryDateBasis() {
        WebElement radio = fluentWait(15).until(ExpectedConditions.presenceOfElementLocated(RADIO_ENTRY_DATE));
        if (!radio.isSelected()) {
            execJsClick(radio);
            fluentWait(10).until(d -> d.findElement(RADIO_ENTRY_DATE).isSelected());
        }
    }

    public void selectDosBasis() {
        WebElement radio = fluentWait(15).until(ExpectedConditions.presenceOfElementLocated(RADIO_DOS));
        if (!radio.isSelected()) {
            execJsClick(radio);
            fluentWait(10).until(d -> d.findElement(RADIO_DOS).isSelected());
        }
    }

    public void selectProviderByContains(String providerFragment) {
        waitForSpinnersGone();
        By optLoc = By.xpath(
                "//div[contains(@class,'ant-select-dropdown') and not(contains(@class,'ant-select-dropdown-hidden'))]"
                        + "//div[contains(@class,'ant-select-item-option')]");
        String[] tokens = providerFragment.trim().toLowerCase(Locale.ROOT).split("\\s+");
        WebElement chosen = null;
        for (int attempt = 0; attempt < 4; attempt++) {
            WebElement input = fluentWait(15).until(ExpectedConditions.presenceOfElementLocated(PHYSICIAN_INPUT));
            WebElement selector = input.findElement(By.xpath("./ancestor::div[contains(@class,'ant-select-selector')][1]"));
            scrollCenter(selector);
            boolean open = driver.findElements(OPEN_SELECT_DROPDOWN).stream().anyMatch(WebElement::isDisplayed);
            if (!open) {
                try {
                    new Actions(driver).moveToElement(selector).click().perform();
                } catch (Exception e) {
                    safeClick(selector);
                }
                try {
                    fluentWait(5).until(ExpectedConditions.visibilityOfElementLocated(OPEN_SELECT_DROPDOWN));
                } catch (Exception ignored) {
                }
            }
            List<WebElement> initHolders = driver.findElements(By.cssSelector(
                    ".ant-select-dropdown:not(.ant-select-dropdown-hidden) .rc-virtual-list-holder"));
            if (!initHolders.isEmpty()) {
                js().executeScript("arguments[0].scrollTop = 0;", initHolders.get(0));
            }
            try {
                chosen = new FluentWait<>(driver)
                        .withTimeout(Duration.ofSeconds(20))
                        .pollingEvery(Duration.ofMillis(150))
                        .ignoring(NoSuchElementException.class)
                        .ignoring(StaleElementReferenceException.class)
                        .until(d -> {
                            for (WebElement o : d.findElements(optLoc)) {
                                if (!o.isDisplayed()) {
                                    continue;
                                }
                                String txt = o.getText().trim().toLowerCase(Locale.ROOT);
                                boolean allTokensMatch = true;
                                for (String tok : tokens) {
                                    if (!tok.isEmpty() && !txt.contains(tok)) {
                                        allTokensMatch = false;
                                        break;
                                    }
                                }
                                if (allTokensMatch) {
                                    return o;
                                }
                            }
                            List<WebElement> holders = d.findElements(By.cssSelector(
                                    ".ant-select-dropdown:not(.ant-select-dropdown-hidden) .rc-virtual-list-holder"));
                            if (!holders.isEmpty()) {
                                js().executeScript(
                                        "const h = arguments[0];"
                                                + "if (h.scrollTop + h.clientHeight >= h.scrollHeight - 2) { h.scrollTop = 0; }"
                                                + "else { h.scrollTop += 200; }",
                                        holders.get(0));
                            }
                            return null;
                        });
                if (chosen != null) {
                    break;
                }
            } catch (TimeoutException retry) {
                if (attempt == 3) {
                    throw retry;
                }
                try {
                    new Actions(driver).sendKeys(Keys.ESCAPE).perform();
                } catch (Exception ignored) {
                }
            }
        }
        execJsClick(chosen);
        try {
            fluentWait(5).until(ExpectedConditions.invisibilityOfElementLocated(OPEN_SELECT_DROPDOWN));
        } catch (Exception ignored) {
        }
    }

    public String selectFirstProviderNotIn(List<String> excludedFragments) {
        waitForSpinnersGone();
        By optLoc = By.xpath(
                "//div[contains(@class,'ant-select-dropdown') and not(contains(@class,'ant-select-dropdown-hidden'))]"
                        + "//div[contains(@class,'ant-select-item-option')]");
        WebElement input = fluentWait(15).until(ExpectedConditions.presenceOfElementLocated(PHYSICIAN_INPUT));
        WebElement selector = input.findElement(By.xpath("./ancestor::div[contains(@class,'ant-select-selector')][1]"));
        scrollCenter(selector);
        safeClick(selector);

        WebElement chosen = fluentWait(10).until(d -> {
            for (WebElement o : d.findElements(optLoc)) {
                if (!o.isDisplayed()) {
                    continue;
                }
                String txt = o.getText().trim();
                if (txt.isEmpty() || txt.equalsIgnoreCase("ALL")) {
                    continue;
                }
                String lower = txt.toLowerCase(Locale.ROOT);
                boolean excluded = excludedFragments.stream()
                        .anyMatch(ex -> !ex.isBlank() && lower.contains(ex.toLowerCase(Locale.ROOT)));
                if (!excluded) {
                    return o;
                }
            }
            return null;
        });
        String label = chosen.getText().trim();
        execJsClick(chosen);
        try {
            fluentWait(5).until(ExpectedConditions.invisibilityOfElementLocated(OPEN_SELECT_DROPDOWN));
        } catch (Exception ignored) {
        }
        return label;
    }

    // ==================== Date Picker Controls ====================

    public void selectDateViaCalendar(By inputLocator, LocalDate targetDate) {
        WebElement inp = fluentWait(15).until(ExpectedConditions.visibilityOfElementLocated(inputLocator));
        scrollCenter(inp);
        safeClick(inp);

        WebElement dropdown = fluentWait(15).until(ExpectedConditions.visibilityOfElementLocated(VISIBLE_PICKER_DROPDOWN));
        String targetIso = targetDate.format(DateTimeFormatter.ISO_LOCAL_DATE);

        int guard = 0;
        while (guard++ < 35) {
            String headerYearText = dropdown.findElement(By.cssSelector(".ant-picker-year-btn"))
                    .getText().replaceAll("[^0-9]", "");
            int curYear = Integer.parseInt(headerYearText);
            if (curYear == targetDate.getYear()) {
                break;
            }
            if (curYear < targetDate.getYear()) {
                execJsClick(dropdown.findElement(By.cssSelector(".ant-picker-header-super-next-btn")));
            } else {
                execJsClick(dropdown.findElement(By.cssSelector(".ant-picker-header-super-prev-btn")));
            }
        }

        guard = 0;
        while (guard++ < 15) {
            int curMonth = parseShortMonth(dropdown.findElement(By.cssSelector(".ant-picker-month-btn")).getText());
            if (curMonth == targetDate.getMonthValue()) {
                break;
            }
            if (curMonth < targetDate.getMonthValue()) {
                execJsClick(dropdown.findElement(By.cssSelector(".ant-picker-header-next-btn")));
            } else {
                execJsClick(dropdown.findElement(By.cssSelector(".ant-picker-header-prev-btn")));
            }
        }

        WebElement cell = fluentWait(10).until(d -> dropdown.findElement(
                By.cssSelector("td.ant-picker-cell-in-view[title='" + targetIso + "']")));
        execJsClick(cell);
        String expected = targetDate.format(UI_DATE_FMT);
        fluentWait(10).until(d -> expected.equals(d.findElement(inputLocator).getDomProperty("value")));
        try {
            new WebDriverWait(driver, Duration.ofSeconds(3))
                    .until(ExpectedConditions.invisibilityOfElementLocated(VISIBLE_PICKER_DROPDOWN));
        } catch (Exception ignored) {
            inp.sendKeys(Keys.ESCAPE);
        }
    }

    private int parseShortMonth(String label) {
        String m = label.trim().toLowerCase(Locale.ROOT);
        String[] months = { "jan", "feb", "mar", "apr", "may", "jun", "jul", "aug", "sep", "oct", "nov", "dec" };
        for (int i = 0; i < months.length; i++) {
            if (m.startsWith(months[i])) {
                return i + 1;
            }
        }
        return 1;
    }

    public void setStartDate(LocalDate date) {
        selectDateViaCalendar(START_DATE_INPUT, date);
    }

    public void setEndDate(LocalDate date) {
        selectDateViaCalendar(END_DATE_INPUT, date);
    }

    public void typeInvalidStartDate(String raw) {
        WebElement inp = fluentWait(15).until(ExpectedConditions.visibilityOfElementLocated(START_DATE_INPUT));
        scrollCenter(inp);
        safeClick(inp);
        inp.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        inp.sendKeys(raw);
        inp.sendKeys(Keys.ENTER);
        inp.sendKeys(Keys.TAB);
    }

    // ==================== Select Patient Flow ====================

    public void clickSearchPatient() {
        WebElement btn = fluentWait(15).until(ExpectedConditions.elementToBeClickable(SEARCH_PATIENT_BTN));
        safeClick(btn);
        fluentWait(20).until(ExpectedConditions.urlContains(PATIENT_SEARCH_PATH));
        fluentWait(20).until(ExpectedConditions.visibilityOfElementLocated(SELECT_PATIENT_HEADING));
        waitForSpinnersGone();
    }

    public boolean isOnSelectPatientPage() {
        return getApplnUrl().contains(PATIENT_SEARCH_PATH)
                && !driver.findElements(SELECT_PATIENT_HEADING).isEmpty();
    }

    public void searchAndSelectPatientById(String pid) {
        clearAndType(By.id("pid"), pid);
        clickSelectPatientSearchBtn();
        By selectBtn = By.xpath("//tr[contains(@class,'ant-table-row')][.//td[normalize-space()='" + pid
                + "']]//button[contains(normalize-space(),'Select')]");
        WebElement btn = fluentWait(15).until(ExpectedConditions.elementToBeClickable(selectBtn));
        safeClick(btn);
        fluentWait(20).until(ExpectedConditions.urlContains(SPR_PATH));
        fluentWait(20).until(ExpectedConditions.visibilityOfElementLocated(PAGE_HEADING));
    }

    public void searchPatientInSelectorById(String pid) {
        clearAndType(By.id("pid"), pid);
        clickSelectPatientSearchBtn();
    }

    private void clickSelectPatientSearchBtn() {
        js().executeScript(
                "window.__patSelDone = false;"
                        + "if (!window.__patSelHooked) {"
                        + "  window.__patSelHooked = true;"
                        + "  const oo = XMLHttpRequest.prototype.open, os = XMLHttpRequest.prototype.send;"
                        + "  XMLHttpRequest.prototype.open = function(m, u) { this.__u = u; return oo.apply(this, arguments); };"
                        + "  XMLHttpRequest.prototype.send = function() {"
                        + "    this.addEventListener('loadend', () => { if (this.__u && this.__u.includes('/patient/search')) window.__patSelDone = true; });"
                        + "    return os.apply(this, arguments);"
                        + "  };"
                        + "}");
        WebElement btn = fluentWait(15).until(ExpectedConditions.elementToBeClickable(PAT_SEARCH_BTN));
        safeClick(btn);
        try {
            fluentWait(15).until(d -> Boolean.TRUE.equals(js().executeScript("return window.__patSelDone === true;")));
        } catch (Exception ignored) {
        }
        waitForSpinnersGone();
    }

    // ==================== Search & Reset Actions ====================

    public void clickReset() {
        WebElement btn = fluentWait(15).until(ExpectedConditions.elementToBeClickable(RESET_BTN));
        safeClick(btn);
    }

    public void clickSearchAndWait() {
        js().executeScript(
                "window.__sprSearchDone = false;"
                        + "window.__sprLastUrl = '';"
                        + "window.__sprLastRawJson = '';"
                        + "if (!window.__sprSearchHooked) {"
                        + "  window.__sprSearchHooked = true;"
                        + "  const oo = XMLHttpRequest.prototype.open, os = XMLHttpRequest.prototype.send;"
                        + "  XMLHttpRequest.prototype.open = function(m, u) { this.__u = u; return oo.apply(this, arguments); };"
                        + "  XMLHttpRequest.prototype.send = function() {"
                        + "    this.addEventListener('loadend', () => {"
                        + "      if (this.__u && this.__u.includes('/payment-record/search')) {"
                        + "        window.__sprSearchDone = true;"
                        + "        window.__sprLastUrl = this.__u;"
                        + "        try { window.__sprLastRawJson = String(this.responseText || ''); } catch(e) {}"
                        + "      }"
                        + "    });"
                        + "    return os.apply(this, arguments);"
                        + "  };"
                        + "}");
        WebElement btn = fluentWait(15).until(ExpectedConditions.elementToBeClickable(SEARCH_BTN));
        safeClick(btn);
        try {
            fluentWait(25).until(d -> Boolean.TRUE.equals(js().executeScript("return window.__sprSearchDone === true;")));
        } catch (Exception ignored) {
        }
        waitForSpinnersGone();
    }

    public String getLastSearchRequestUrl() {
        Object u = js().executeScript("return window.__sprLastUrl || '';");
        return u == null ? "" : u.toString();
    }

    public String getLastSearchRawJson() {
        Object r = js().executeScript("return window.__sprLastRawJson || '';");
        return r == null ? "" : r.toString();
    }

    public boolean isResultsCardVisible() {
        return !driver.findElements(RESULTS_CARD_TITLE).isEmpty();
    }

    public List<String> getTableHeaderTexts() {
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
        return driver.findElements(DATA_ROWS).size();
    }

    public List<List<String>> getRows() {
        List<List<String>> rows = new ArrayList<>();
        for (WebElement tr : driver.findElements(DATA_ROWS)) {
            List<String> cells = new ArrayList<>();
            for (WebElement td : tr.findElements(By.tagName("td"))) {
                cells.add(td.getText().trim());
            }
            if (!cells.isEmpty()) {
                rows.add(cells);
            }
        }
        return rows;
    }

    public String getEmptyTableMessage() {
        StringBuilder sb = new StringBuilder();
        for (WebElement e : driver.findElements(EMPTY_PLACEHOLDER)) {
            String t = e.getText().trim();
            if (!t.isEmpty()) {
                sb.append(t).append(" ");
            }
        }
        return sb.toString().trim();
    }

    // ==================== Selection & Header Checkbox ====================

    public void setRowCheckbox(int rowIndex, boolean checked) {
        List<WebElement> rows = fluentWait(15).until(ExpectedConditions.presenceOfAllElementsLocatedBy(DATA_ROWS));
        WebElement cb = rows.get(rowIndex).findElement(By.cssSelector("input[type='checkbox']"));
        scrollCenter(cb);
        if (cb.isSelected() != checked) {
            execJsClick(cb);
        }
    }

    public boolean isRowCheckboxSelected(int rowIndex) {
        List<WebElement> rows = driver.findElements(DATA_ROWS);
        if (rowIndex >= rows.size()) {
            return false;
        }
        return rows.get(rowIndex).findElement(By.cssSelector("input[type='checkbox']")).isSelected();
    }

    public int getSelectedRowCount() {
        int c = 0;
        for (WebElement cb : driver.findElements(By.cssSelector(".ant-table-tbody tr.ant-table-row input[type='checkbox']"))) {
            if (cb.isSelected()) {
                c++;
            }
        }
        return c;
    }

    public void clickHeaderSelectAllCheckbox() {
        WebElement cb = fluentWait(15).until(ExpectedConditions.presenceOfElementLocated(HEADER_CHECKBOX));
        scrollCenter(cb);
        execJsClick(cb);
    }

    public boolean isHeaderCheckboxChecked() {
        List<WebElement> cbs = driver.findElements(HEADER_CHECKBOX);
        return !cbs.isEmpty() && cbs.get(0).isSelected();
    }

    public boolean isHeaderCheckboxIndeterminate() {
        List<WebElement> wraps = driver.findElements(HEADER_CHECKBOX_WRAPPER);
        if (wraps.isEmpty()) {
            return false;
        }
        String cls = wraps.get(0).getAttribute("class");
        return cls != null && cls.contains("ant-checkbox-indeterminate");
    }

    // ==================== Pagination ====================

    public String getActivePaginationPage() {
        List<WebElement> active = driver.findElements(By.cssSelector(".ant-pagination-item-active"));
        return active.isEmpty() ? "" : active.get(0).getText().trim();
    }

    public boolean isNextPageEnabled() {
        return !driver.findElements(By.cssSelector(".ant-pagination-next:not(.ant-pagination-disabled)")).isEmpty();
    }

    public boolean isPrevPageEnabled() {
        return !driver.findElements(By.cssSelector(".ant-pagination-prev:not(.ant-pagination-disabled)")).isEmpty();
    }

    public void clickNextPage() {
        String before = getActivePaginationPage();
        WebElement next = fluentWait(10).until(ExpectedConditions.elementToBeClickable(
                By.cssSelector(".ant-pagination-next:not(.ant-pagination-disabled)")));
        safeClick(next);
        fluentWait(10).until(d -> !before.equals(getActivePaginationPage()));
    }

    public void clickPrevPage() {
        String before = getActivePaginationPage();
        WebElement prev = fluentWait(10).until(ExpectedConditions.elementToBeClickable(
                By.cssSelector(".ant-pagination-prev:not(.ant-pagination-disabled)")));
        safeClick(prev);
        fluentWait(10).until(d -> !before.equals(getActivePaginationPage()));
    }

    public void navigateToLastPage() {
        int guard = 0;
        while (guard++ < 30 && isNextPageEnabled()) {
            clickNextPage();
        }
    }

    // ==================== Apply Selected & Concurrency / Failure Hooks ====================

    public void clickApplySelected() {
        WebElement btn = fluentWait(15).until(ExpectedConditions.elementToBeClickable(APPLY_SELECTED_BTN));
        safeClick(btn);
    }

    public int doubleClickApplySelectedAndCountRequests() {
        js().executeScript(
                "window.__sprApplyCount = 0;"
                        + "window.__sprApplyDone = false;"
                        + "if (!window.__sprApplyCountHooked) {"
                        + "  window.__sprApplyCountHooked = true;"
                        + "  const oo = XMLHttpRequest.prototype.open, os = XMLHttpRequest.prototype.send;"
                        + "  XMLHttpRequest.prototype.open = function(m, u) { this.__u = u; return oo.apply(this, arguments); };"
                        + "  XMLHttpRequest.prototype.send = function() {"
                        + "    if (this.__u && this.__u.includes('/payment-record/apply')) {"
                        + "      window.__sprApplyCount++;"
                        + "      this.addEventListener('loadend', () => { window.__sprApplyDone = true; });"
                        + "    }"
                        + "    return os.apply(this, arguments);"
                        + "  };"
                        + "}");
        WebElement btn = fluentWait(15).until(ExpectedConditions.elementToBeClickable(APPLY_SELECTED_BTN));
        scrollCenter(btn);
        execJsClick(btn);
        execJsClick(btn);
        try {
            fluentWait(15).until(d -> Boolean.TRUE.equals(js().executeScript("return window.__sprApplyDone === true;")));
        } catch (Exception ignored) {
        }
        Object cnt = js().executeScript("return window.__sprApplyCount || 0;");
        return cnt instanceof Number ? ((Number) cnt).intValue() : 0;
    }

    public int applyCopayInSimulatedSessionB(String copayId) {
        Object status = js().executeAsyncScript(
                "const copayId = Number(arguments[0]);"
                        + "const cb = arguments[arguments.length - 1];"
                        + "const uid = sessionStorage.getItem('userId') || '10010962';"
                        + "let tok = '';"
                        + "for (let i = 0; i < sessionStorage.length; i++) {"
                        + "  const k = sessionStorage.key(i);"
                        + "  if (k && k.toLowerCase().includes('token')) { tok = sessionStorage.getItem(k) || ''; break; }"
                        + "}"
                        + "if (!tok) {"
                        + "  for (let i = 0; i < localStorage.length; i++) {"
                        + "    const k = localStorage.key(i);"
                        + "    if (k && k.toLowerCase().includes('token')) { tok = localStorage.getItem(k) || ''; break; }"
                        + "  }"
                        + "}"
                        + "const hdrs = { 'Content-Type': 'application/json' };"
                        + "if (tok) hdrs['Authorization'] = 'Bearer ' + tok;"
                        + "fetch('/ehb-QA/api/v1/payment-record/apply', {"
                        + "  method: 'POST', credentials: 'include', headers: hdrs,"
                        + "  body: JSON.stringify({ copayIds: [copayId], userId: uid })"
                        + "}).then(r => cb(r.status)).catch(() => cb(-1));",
                copayId);
        return status instanceof Number ? ((Number) status).intValue() : -1;
    }

    public void simulateServerFailureOnApply() {
        js().executeScript(
                "if (!window.__origSprOpen) {"
                        + "  window.__origSprOpen = XMLHttpRequest.prototype.open;"
                        + "  window.__origSprSend = XMLHttpRequest.prototype.send;"
                        + "}"
                        + "XMLHttpRequest.prototype.open = function(m, u) {"
                        + "  this.__sprFailMock = (u && String(u).includes('/payment-record/apply'));"
                        + "  return window.__origSprOpen.apply(this, arguments);"
                        + "};"
                        + "XMLHttpRequest.prototype.send = function() {"
                        + "  if (this.__sprFailMock) {"
                        + "    const xhr = this;"
                        + "    setTimeout(() => {"
                        + "      Object.defineProperty(xhr, 'readyState', { value: 4, configurable: true });"
                        + "      Object.defineProperty(xhr, 'status', { value: 500, configurable: true });"
                        + "      Object.defineProperty(xhr, 'responseText', { value: JSON.stringify({ success: false, message: 'Simulated server failure during payment apply' }), configurable: true });"
                        + "      Object.defineProperty(xhr, 'response', { value: xhr.responseText, configurable: true });"
                        + "      if (typeof xhr.onreadystatechange === 'function') xhr.onreadystatechange();"
                        + "      if (typeof xhr.onload === 'function') xhr.onload();"
                        + "      if (typeof xhr.onloadend === 'function') xhr.onloadend();"
                        + "    }, 100);"
                        + "    return;"
                        + "  }"
                        + "  return window.__origSprSend.apply(this, arguments);"
                        + "};");
    }

    public String getVisibleFeedbackMessages() {
        StringBuilder sb = new StringBuilder();
        for (WebElement el : driver.findElements(TOAST_OR_ALERT)) {
            try {
                String t = el.getText().trim();
                if (!t.isEmpty() && !t.toLowerCase(Locale.ROOT).contains("welcome back")) {
                    sb.append(t).append(" | ");
                }
            } catch (StaleElementReferenceException ignored) {
                // Transient toast dismissed during read
            }
        }
        return sb.toString().trim();
    }

    public List<String> getInlineValidationErrors() {
        List<String> errs = new ArrayList<>();
        for (WebElement el : driver.findElements(INLINE_ERRORS)) {
            String t = el.getText().trim();
            if (!t.isEmpty()) {
                errs.add(t);
            }
        }
        return errs;
    }

    public String waitForFeedbackOutcome() {
        try {
            fluentWait(15).until(d -> !getVisibleFeedbackMessages().isEmpty()
                    || !getInlineValidationErrors().isEmpty());
        } catch (Exception ignored) {
        }
        waitForSpinnersGone();
        String msg = getVisibleFeedbackMessages();
        List<String> errs = getInlineValidationErrors();
        if (!errs.isEmpty()) {
            msg = (msg + " INLINE: " + String.join("; ", errs)).trim();
        }
        return msg;
    }

    public boolean didApplySucceed(String feedback) {
        String lower = feedback == null ? "" : feedback.toLowerCase(Locale.ROOT);
        return lower.contains("payments successfully applied") || lower.contains("successfully applied");
    }

    public boolean isCopayIdVisibleAcrossPages(String copayId) {
        List<WebElement> p1 = driver.findElements(By.cssSelector(".ant-pagination-item-1"));
        if (!p1.isEmpty() && !"1".equals(getActivePaginationPage())) {
            try {
                safeClick(p1.get(0));
                fluentWait(5).until(d -> "1".equals(getActivePaginationPage()));
            } catch (Exception ignored) {
            }
        }
        int guard = 0;
        while (guard++ < 25) {
            for (List<String> r : getRows()) {
                if (r.size() > 4 && r.get(4).equals(copayId)) {
                    return true;
                }
            }
            if (!isNextPageEnabled()) {
                break;
            }
            clickNextPage();
        }
        return false;
    }
}
