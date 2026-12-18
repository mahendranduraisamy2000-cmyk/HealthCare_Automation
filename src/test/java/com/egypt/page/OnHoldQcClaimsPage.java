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
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.FluentWait;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.egypt.utills.BaseClass;

/**
 * Page Object Model for On Hold QC Claims (/ehb-QA/misc/onhold-qc/search),
 * its inline PatientSearchModal, and Claim Details/Modify page
 * (/ehb-QA/claims/modify?claimId=...&status=Modify&sourcepage=onholdqc).
 *
 * Engineering & Compliance Standards:
 * - Prioritizes By.id and stable CSS selectors.
 * - Strictly explicit FluentWait / WebDriverWait + ExpectedConditions (zero Thread.sleep()).
 * - HIPAA Test Hygiene: never hardcode real patient PII in assertions.
 */
public class OnHoldQcClaimsPage extends BaseClass {

    public static final String SEARCH_PATH = "/misc/onhold-qc/search";
    public static final String CLAIM_MODIFY_PATH = "/claims/modify";
    private static final DateTimeFormatter UI_DATE_FMT = DateTimeFormatter.ofPattern("MM/dd/yyyy");

    private final WebDriverWait wait;

    // ==================== Search On Hold QC Claims Locators ====================
    private static final By PAGE_HEADING = By.xpath("//main//h2[contains(normalize-space(),'Search On Hold QC Claims')]");
    private static final By PROVIDER_INPUT = By.id("doid");
    private static final By PATIENT_NAME_INPUT = By.id("patientName");
    private static final By PATIENT_ID_INPUT = By.cssSelector("main input#pid");
    private static final By CLAIM_ID_INPUT = By.id("claimId");
    private static final By START_DATE_INPUT = By.id("startDate");
    private static final By END_DATE_INPUT = By.id("endDate");

    private static final By SEARCH_PATIENT_BTN = By.xpath("//main//button[contains(normalize-space(),'Search Patient')]");
    private static final By RESET_BTN = By.xpath("//main//button[normalize-space()='Reset']");
    private static final By SUBMIT_BTN = By.cssSelector("main button[type='submit']");
    private static final By GO_BACK_BTN = By.xpath("//main//button[contains(normalize-space(),'Go Back')]");

    // ==================== Results Table Locators ====================
    private static final By RESULTS_CARD_TITLE = By.xpath("//main//*[contains(normalize-space(),'ON HOLD QC CLAIMS')]");
    private static final By DATA_ROWS = By.cssSelector("main .ant-table-tbody tr.ant-table-row");
    private static final By EMPTY_PLACEHOLDER = By.cssSelector("main .ant-table-placeholder, main .ant-empty-description");
    private static final By TABLE_HEADERS = By.cssSelector("main .ant-table-thead th");

    // ==================== Patient Search Modal Locators (scoped to .ant-modal-content) ====================
    private static final By MODAL_CONTENT = By.cssSelector(".ant-modal-content");
    private static final By MODAL_CLOSE_BTN = By.cssSelector(".ant-modal-close");
    private static final By MODAL_PID_INPUT = By.cssSelector(".ant-modal-content #pid");
    private static final By MODAL_FIRST_NAME_INPUT = By.cssSelector(".ant-modal-content #firstName");
    private static final By MODAL_LAST_NAME_INPUT = By.cssSelector(".ant-modal-content #lastName");
    private static final By MODAL_SEARCH_BTN = By.xpath("//div[contains(@class,'ant-modal-content')]//button[normalize-space()='Search']");
    private static final By MODAL_CLEAR_BTN = By.xpath("//div[contains(@class,'ant-modal-content')]//button[normalize-space()='Clear']");
    private static final By MODAL_ROWS = By.cssSelector(".ant-modal-content .ant-table-tbody tr.ant-table-row");
    private static final By MODAL_EMPTY = By.cssSelector(".ant-modal-content .ant-empty-description, .ant-modal-content .ant-table-placeholder");

    // ==================== Claim Details / Modify Page Locators ====================
    private static final By CLAIM_DETAILS_HEADING = By.xpath("//main//h2[contains(normalize-space(),'Modify Claim') or contains(normalize-space(),'Claim')]");
    private static final By CLAIM_UPDATE_BTN = By.xpath("//main//button[normalize-space()='Update Claim']");
    private static final By CLAIM_CANCEL_BTN = By.xpath("//main//button[normalize-space()='Cancel']");

    // ==================== Ant Design Shared Locators ====================
    private static final By LOADING_SPINNER = By.cssSelector(".ant-spin-spinning");
    private static final By LOADING_BTN = By.cssSelector("main button.ant-btn-loading");
    private static final By VISIBLE_PICKER_DROPDOWN = By.cssSelector(".ant-picker-dropdown:not(.ant-picker-dropdown-hidden)");
    private static final By TOAST_OR_ALERT = By.cssSelector(
            ".ant-message-notice-content, .ant-notification-notice, .ant-alert-message, .ant-alert-description");
    private static final By INLINE_ERRORS = By.cssSelector(".ant-form-item-explain-error");

    public OnHoldQcClaimsPage(WebDriver driver) {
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
            fluentWait(25).until(d -> d.findElements(LOADING_SPINNER).isEmpty()
                    && d.findElements(LOADING_BTN).isEmpty());
        } catch (Exception ignored) {
        }
    }

    // ==================== SPA Navigation ====================

    public void navigateViaMenuToOnHoldQcClaims() {
        By link = By.cssSelector("a[href*='/misc/onhold-qc/search']");
        WebElement a = fluentWait(20).until(ExpectedConditions.presenceOfElementLocated(link));
        execJsClick(a);
        fluentWait(20).until(ExpectedConditions.urlContains(SEARCH_PATH));
        fluentWait(20).until(ExpectedConditions.visibilityOfElementLocated(PAGE_HEADING));
        fluentWait(20).until(ExpectedConditions.visibilityOfElementLocated(SUBMIT_BTN));
        waitForSpinnersGone();
    }

    public boolean isOnSearchPage() {
        return getApplnUrl().contains(SEARCH_PATH)
                && !driver.findElements(PAGE_HEADING).isEmpty()
                && !driver.findElements(SUBMIT_BTN).isEmpty();
    }

    public boolean areSearchControlsDisplayed() {
        return isOnSearchPage()
                && !driver.findElements(PROVIDER_INPUT).isEmpty()
                && !driver.findElements(PATIENT_NAME_INPUT).isEmpty()
                && !driver.findElements(PATIENT_ID_INPUT).isEmpty()
                && !driver.findElements(CLAIM_ID_INPUT).isEmpty()
                && !driver.findElements(START_DATE_INPUT).isEmpty()
                && !driver.findElements(END_DATE_INPUT).isEmpty()
                && !driver.findElements(SEARCH_PATIENT_BTN).isEmpty()
                && !driver.findElements(RESET_BTN).isEmpty()
                && !driver.findElements(GO_BACK_BTN).isEmpty();
    }

    public void clickGoBack() {
        WebElement btn = fluentWait(15).until(ExpectedConditions.elementToBeClickable(GO_BACK_BTN));
        safeClick(btn);
    }

    public void browserBack() {
        driver.navigate().back();
    }

    public void browserForward() {
        driver.navigate().forward();
    }

    public void refreshPage() {
        driver.navigate().refresh();
    }

    // ==================== Form Inputs & Actions ====================

    public void enterClaimId(String claimId) {
        clearAndType(CLAIM_ID_INPUT, claimId);
    }

    public String getClaimIdValue() {
        String v = fluentWait(15).until(ExpectedConditions.presenceOfElementLocated(CLAIM_ID_INPUT))
                .getDomProperty("value");
        return v == null ? "" : v;
    }

    public int getClaimIdMaxLength() {
        String attr = fluentWait(15).until(ExpectedConditions.presenceOfElementLocated(CLAIM_ID_INPUT))
                .getAttribute("maxlength");
        if (attr == null || attr.isBlank()) {
            return -1;
        }
        try {
            return Integer.parseInt(attr.trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    public String getPatientIdValue() {
        String v = fluentWait(15).until(ExpectedConditions.presenceOfElementLocated(PATIENT_ID_INPUT))
                .getDomProperty("value");
        return v == null ? "" : v.trim();
    }

    public String getPatientNameValue() {
        String v = fluentWait(15).until(ExpectedConditions.presenceOfElementLocated(PATIENT_NAME_INPUT))
                .getDomProperty("value");
        return v == null ? "" : v.trim();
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

    public void clickReset() {
        WebElement btn = fluentWait(15).until(ExpectedConditions.elementToBeClickable(RESET_BTN));
        safeClick(btn);
    }

    public void clickSubmitAndWait() {
        js().executeScript(
                "window.__ohqcSearchDone = false;"
                        + "window.__ohqcLastStatus = 0;"
                        + "if (!window.__ohqcHooked) {"
                        + "  window.__ohqcHooked = true;"
                        + "  const oo = XMLHttpRequest.prototype.open, os = XMLHttpRequest.prototype.send;"
                        + "  XMLHttpRequest.prototype.open = function(m, u) { this.__u = u; return oo.apply(this, arguments); };"
                        + "  XMLHttpRequest.prototype.send = function() {"
                        + "    this.addEventListener('loadend', () => {"
                        + "      if (this.__u && this.__u.includes('/onhold-qc/search')) {"
                        + "        window.__ohqcSearchDone = true;"
                        + "        window.__ohqcLastStatus = this.status;"
                        + "      }"
                        + "    });"
                        + "    return os.apply(this, arguments);"
                        + "  };"
                        + "}");
        WebElement btn = fluentWait(15).until(ExpectedConditions.elementToBeClickable(SUBMIT_BTN));
        safeClick(btn);
        try {
            fluentWait(25).until(d -> Boolean.TRUE.equals(js().executeScript("return window.__ohqcSearchDone === true;"))
                    || d.getCurrentUrl().contains("/login"));
        } catch (Exception ignored) {
        }
        waitForSpinnersGone();
    }

    public int rapidDoubleSubmitAndCountRequests() {
        js().executeScript(
                "window.__ohqcReqCount = 0;"
                        + "window.__ohqcReqDone = false;"
                        + "if (!window.__ohqcCountHooked) {"
                        + "  window.__ohqcCountHooked = true;"
                        + "  const oo = XMLHttpRequest.prototype.open, os = XMLHttpRequest.prototype.send;"
                        + "  XMLHttpRequest.prototype.open = function(m, u) { this.__u = u; return oo.apply(this, arguments); };"
                        + "  XMLHttpRequest.prototype.send = function() {"
                        + "    if (this.__u && this.__u.includes('/onhold-qc/search')) {"
                        + "      window.__ohqcReqCount++;"
                        + "      this.addEventListener('loadend', () => { window.__ohqcReqDone = true; });"
                        + "    }"
                        + "    return os.apply(this, arguments);"
                        + "  };"
                        + "}");
        WebElement btn = fluentWait(15).until(ExpectedConditions.elementToBeClickable(SUBMIT_BTN));
        scrollCenter(btn);
        execJsClick(btn);
        execJsClick(btn);
        try {
            fluentWait(20).until(d -> Boolean.TRUE.equals(js().executeScript("return window.__ohqcReqDone === true;")));
        } catch (Exception ignored) {
        }
        waitForSpinnersGone();
        Object cnt = js().executeScript("return window.__ohqcReqCount || 0;");
        return cnt instanceof Number ? ((Number) cnt).intValue() : 0;
    }

    public void simulateSlowNetworkOnSearch(int delayMs) {
        js().executeScript(
                "const delay = arguments[0];"
                        + "if (!window.__origOhqcOpenSlow) {"
                        + "  window.__origOhqcOpenSlow = XMLHttpRequest.prototype.open;"
                        + "  window.__origOhqcSendSlow = XMLHttpRequest.prototype.send;"
                        + "}"
                        + "XMLHttpRequest.prototype.open = function(m, u) {"
                        + "  this.__slowOhqc = (u && String(u).includes('/onhold-qc/search'));"
                        + "  return window.__origOhqcOpenSlow.apply(this, arguments);"
                        + "};"
                        + "XMLHttpRequest.prototype.send = function() {"
                        + "  const args = arguments, xhr = this;"
                        + "  if (this.__slowOhqc) {"
                        + "    setTimeout(() => window.__origOhqcSendSlow.apply(xhr, args), delay);"
                        + "    return;"
                        + "  }"
                        + "  return window.__origOhqcSendSlow.apply(this, arguments);"
                        + "};",
                delayMs);
    }

    public boolean clickSubmitAndObserveLoadingIndicator() {
        WebElement btn = fluentWait(15).until(ExpectedConditions.elementToBeClickable(SUBMIT_BTN));
        safeClick(btn);
        boolean sawLoading = false;
        try {
            sawLoading = new FluentWait<>(driver)
                    .withTimeout(Duration.ofSeconds(5))
                    .pollingEvery(Duration.ofMillis(100))
                    .ignoring(Exception.class)
                    .until(d -> !d.findElements(LOADING_BTN).isEmpty() || !d.findElements(LOADING_SPINNER).isEmpty());
        } catch (Exception ignored) {
        }
        waitForSpinnersGone();
        return sawLoading;
    }

    public void simulateNetworkFailureOnSearch() {
        js().executeScript(
                "if (!window.__origOhqcOpenFail) {"
                        + "  window.__origOhqcOpenFail = XMLHttpRequest.prototype.open;"
                        + "  window.__origOhqcSendFail = XMLHttpRequest.prototype.send;"
                        + "}"
                        + "window.__ohqcSearchDone = false;"
                        + "XMLHttpRequest.prototype.open = function(m, u) {"
                        + "  this.__failOhqc = (u && String(u).includes('/onhold-qc/search'));"
                        + "  return window.__origOhqcOpenFail.apply(this, arguments);"
                        + "};"
                        + "XMLHttpRequest.prototype.send = function() {"
                        + "  if (this.__failOhqc) {"
                        + "    const xhr = this;"
                        + "    setTimeout(() => {"
                        + "      Object.defineProperty(xhr, 'readyState', { value: 4, configurable: true });"
                        + "      Object.defineProperty(xhr, 'status', { value: 500, configurable: true });"
                        + "      Object.defineProperty(xhr, 'statusText', { value: 'Internal Server Error', configurable: true });"
                        + "      Object.defineProperty(xhr, 'responseText', { value: JSON.stringify({ success: false, message: 'Simulated network interruption during search' }), configurable: true });"
                        + "      Object.defineProperty(xhr, 'response', { value: xhr.responseText, configurable: true });"
                        + "      if (typeof xhr.onreadystatechange === 'function') xhr.onreadystatechange();"
                        + "      if (typeof xhr.onload === 'function') xhr.onload();"
                        + "      if (typeof xhr.onloadend === 'function') xhr.onloadend();"
                        + "      try { xhr.dispatchEvent(new Event('loadend')); } catch(e) {}"
                        + "      window.__ohqcSearchDone = true;"
                        + "    }, 100);"
                        + "    return;"
                        + "  }"
                        + "  return window.__origOhqcSendFail.apply(this, arguments);"
                        + "};");
    }

    public String clickSubmitAndWaitForFeedback() {
        WebElement btn = fluentWait(15).until(ExpectedConditions.elementToBeClickable(SUBMIT_BTN));
        safeClick(btn);
        String feedback = "";
        try {
            feedback = new FluentWait<>(driver)
                    .withTimeout(Duration.ofSeconds(10))
                    .pollingEvery(Duration.ofMillis(100))
                    .ignoring(Exception.class)
                    .until(d -> {
                        String msg = getVisibleFeedbackMessages();
                        return msg.isEmpty() ? null : msg;
                    });
        } catch (Exception ignored) {
        }
        waitForSpinnersGone();
        return feedback != null ? feedback : getVisibleFeedbackMessages();
    }

    public void expireSessionStorageAndCookies() {
        js().executeScript("try { window.localStorage.clear(); window.sessionStorage.clear(); } catch(e) {}");
        driver.manage().deleteAllCookies();
    }

    // ==================== Date Picker Controls ====================

    public void openStartDatePicker() {
        WebElement inp = fluentWait(15).until(ExpectedConditions.visibilityOfElementLocated(START_DATE_INPUT));
        scrollCenter(inp);
        safeClick(inp);
        fluentWait(10).until(ExpectedConditions.visibilityOfElementLocated(VISIBLE_PICKER_DROPDOWN));
    }

    public boolean isDatePickerOpen() {
        return driver.findElements(VISIBLE_PICKER_DROPDOWN).stream().anyMatch(WebElement::isDisplayed);
    }

    public void closeDatePickerWithoutSelection() {
        WebElement inp = fluentWait(10).until(ExpectedConditions.presenceOfElementLocated(START_DATE_INPUT));
        inp.sendKeys(Keys.ESCAPE);
        if (isDatePickerOpen()) {
            execJsClick(driver.findElement(PAGE_HEADING));
        }
        try {
            fluentWait(5).until(ExpectedConditions.invisibilityOfElementLocated(VISIBLE_PICKER_DROPDOWN));
        } catch (Exception ignored) {
        }
    }

    public void clearStartDateUsingCloseIcon() {
        WebElement inp = fluentWait(15).until(ExpectedConditions.visibilityOfElementLocated(START_DATE_INPUT));
        WebElement picker = inp.findElement(By.xpath("./ancestor::div[contains(@class,'ant-picker')][1]"));
        List<WebElement> clearIcons = picker.findElements(By.cssSelector(".ant-picker-clear, .anticon-close-circle"));
        if (!clearIcons.isEmpty()) {
            execJsClick(clearIcons.get(0));
        } else {
            inp.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE, Keys.ESCAPE);
        }
    }

    public String navigateStartDatePickerToYear(int targetYear) {
        if (!isDatePickerOpen()) {
            openStartDatePicker();
        }
        WebElement dropdown = fluentWait(10).until(ExpectedConditions.visibilityOfElementLocated(VISIBLE_PICKER_DROPDOWN));
        int guard = 0;
        while (guard++ < 35) {
            String yrTxt = dropdown.findElement(By.cssSelector(".ant-picker-year-btn")).getText().replaceAll("[^0-9]", "");
            int curYear = Integer.parseInt(yrTxt);
            if (curYear == targetYear) {
                return yrTxt;
            }
            if (curYear < targetYear) {
                execJsClick(dropdown.findElement(By.cssSelector(".ant-picker-header-super-next-btn")));
            } else {
                execJsClick(dropdown.findElement(By.cssSelector(".ant-picker-header-super-prev-btn")));
            }
        }
        return dropdown.findElement(By.cssSelector(".ant-picker-year-btn")).getText().replaceAll("[^0-9]", "");
    }

    public String navigateStartDatePickerToMonth(int targetMonth) {
        if (!isDatePickerOpen()) {
            openStartDatePicker();
        }
        WebElement dropdown = fluentWait(10).until(ExpectedConditions.visibilityOfElementLocated(VISIBLE_PICKER_DROPDOWN));
        int guard = 0;
        while (guard++ < 15) {
            String mTxt = dropdown.findElement(By.cssSelector(".ant-picker-month-btn")).getText().trim();
            int curMonth = parseShortMonth(mTxt);
            if (curMonth == targetMonth) {
                return mTxt;
            }
            if (curMonth < targetMonth) {
                execJsClick(dropdown.findElement(By.cssSelector(".ant-picker-header-next-btn")));
            } else {
                execJsClick(dropdown.findElement(By.cssSelector(".ant-picker-header-prev-btn")));
            }
        }
        return dropdown.findElement(By.cssSelector(".ant-picker-month-btn")).getText().trim();
    }

    public void selectStartDate(LocalDate targetDate) {
        selectDateViaCalendar(START_DATE_INPUT, targetDate);
    }

    public void selectEndDate(LocalDate targetDate) {
        selectDateViaCalendar(END_DATE_INPUT, targetDate);
    }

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

    public int countDisabledCellsInOpenPicker() {
        if (!isDatePickerOpen()) {
            openStartDatePicker();
        }
        return driver.findElements(By.cssSelector(
                ".ant-picker-dropdown:not(.ant-picker-dropdown-hidden) td.ant-picker-cell-disabled")).size();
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

    // ==================== Patient Search Modal ====================

    public void openPatientSearchModal() {
        WebElement btn = fluentWait(15).until(ExpectedConditions.elementToBeClickable(SEARCH_PATIENT_BTN));
        safeClick(btn);
        fluentWait(15).until(ExpectedConditions.visibilityOfElementLocated(MODAL_CONTENT));
        fluentWait(15).until(ExpectedConditions.visibilityOfElementLocated(MODAL_PID_INPUT));
    }

    public boolean isPatientSearchModalVisible() {
        return driver.findElements(MODAL_CONTENT).stream().anyMatch(WebElement::isDisplayed);
    }

    public void closePatientSearchModal() {
        List<WebElement> closeBtns = driver.findElements(MODAL_CLOSE_BTN);
        if (!closeBtns.isEmpty()) {
            execJsClick(closeBtns.get(0));
            try {
                fluentWait(10).until(ExpectedConditions.invisibilityOfElementLocated(MODAL_CONTENT));
            } catch (Exception ignored) {
            }
        }
    }

    public void enterModalPatientId(String pid) {
        clearAndType(MODAL_PID_INPUT, pid);
    }

    public void enterModalFirstName(String firstName) {
        clearAndType(MODAL_FIRST_NAME_INPUT, firstName);
    }

    public void enterModalLastName(String lastName) {
        clearAndType(MODAL_LAST_NAME_INPUT, lastName);
    }

    public void clickModalSearchAndWait() {
        js().executeScript(
                "window.__patModalDone = false;"
                        + "if (!window.__patModalHooked) {"
                        + "  window.__patModalHooked = true;"
                        + "  const oo = XMLHttpRequest.prototype.open, os = XMLHttpRequest.prototype.send;"
                        + "  XMLHttpRequest.prototype.open = function(m, u) { this.__u = u; return oo.apply(this, arguments); };"
                        + "  XMLHttpRequest.prototype.send = function() {"
                        + "    this.addEventListener('loadend', () => { if (this.__u && this.__u.includes('/patient/search')) window.__patModalDone = true; });"
                        + "    return os.apply(this, arguments);"
                        + "  };"
                        + "}");
        WebElement btn = fluentWait(15).until(ExpectedConditions.elementToBeClickable(MODAL_SEARCH_BTN));
        safeClick(btn);
        try {
            fluentWait(15).until(d -> Boolean.TRUE.equals(js().executeScript("return window.__patModalDone === true;")));
        } catch (Exception ignored) {
        }
        waitForSpinnersGone();
    }

    public void clickModalClear() {
        WebElement btn = fluentWait(15).until(ExpectedConditions.elementToBeClickable(MODAL_CLEAR_BTN));
        safeClick(btn);
    }

    public int getModalRowCount() {
        return driver.findElements(MODAL_ROWS).size();
    }

    public String getModalEmptyText() {
        StringBuilder sb = new StringBuilder();
        for (WebElement e : driver.findElements(MODAL_EMPTY)) {
            String t = e.getText().trim();
            if (!t.isEmpty()) {
                sb.append(t).append(" ");
            }
        }
        return sb.toString().trim();
    }

    /**
     * Clicks Select on the first matching row in PatientSearchModal and returns its PID.
     */
    public String selectFirstPatientInModal() {
        List<WebElement> rows = fluentWait(15).until(ExpectedConditions.presenceOfAllElementsLocatedBy(MODAL_ROWS));
        String pid = rows.get(0).findElements(By.tagName("td")).get(0).getText().trim();
        WebElement selBtn = rows.get(0).findElement(By.xpath(".//button[contains(normalize-space(),'Select')]"));
        execJsClick(selBtn);
        try {
            fluentWait(10).until(ExpectedConditions.invisibilityOfElementLocated(MODAL_CONTENT));
        } catch (Exception ignored) {
        }
        return pid;
    }

    // ==================== Results Table, Pagination & Claim Details ====================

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

    /** Columns: 0=Patient Name, 1=Claim ID, 2=DOS, 3=CPT, 4=Claim Status */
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

    public String clickClaimIdLink(String claimId) {
        By linkLoc = By.xpath("//main//tbody//a[normalize-space()='" + claimId + "']");
        WebElement link = fluentWait(15).until(ExpectedConditions.elementToBeClickable(linkLoc));
        scrollCenter(link);
        execJsClick(link);
        fluentWait(20).until(ExpectedConditions.urlContains(CLAIM_MODIFY_PATH));
        fluentWait(20).until(ExpectedConditions.visibilityOfElementLocated(CLAIM_DETAILS_HEADING));
        waitForSpinnersGone();
        return getApplnUrl();
    }

    public String clickFirstClaimIdLink() {
        WebElement link = fluentWait(15).until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("main .ant-table-tbody tr.ant-table-row a")));
        String id = link.getText().trim();
        execJsClick(link);
        fluentWait(20).until(ExpectedConditions.urlContains(CLAIM_MODIFY_PATH));
        fluentWait(20).until(ExpectedConditions.visibilityOfElementLocated(CLAIM_DETAILS_HEADING));
        waitForSpinnersGone();
        return id;
    }

    public boolean isOnClaimDetailsPage() {
        return getApplnUrl().contains(CLAIM_MODIFY_PATH)
                && !driver.findElements(CLAIM_DETAILS_HEADING).isEmpty();
    }

    public void clickClaimDetailsCancel() {
        WebElement btn = fluentWait(15).until(ExpectedConditions.elementToBeClickable(CLAIM_CANCEL_BTN));
        safeClick(btn);
        try {
            fluentWait(15).until(d -> !d.getCurrentUrl().contains(CLAIM_MODIFY_PATH));
        } catch (Exception ignored) {
        }
        waitForSpinnersGone();
    }

    public boolean modifyAnyEditableFieldOnClaimDetails(String syntheticVal) {
        List<WebElement> inputs = driver.findElements(By.cssSelector(
                "main input:not([type='hidden']):not([type='checkbox']):not([type='radio']):not([disabled]):not([readonly]), main textarea:not([disabled]):not([readonly])"));
        for (WebElement el : inputs) {
            if (el.isDisplayed() && el.isEnabled()) {
                scrollCenter(el);
                safeClick(el);
                el.sendKeys(Keys.chord(Keys.CONTROL, "a"), syntheticVal);
                return true;
            }
        }
        return false;
    }

    public String getActivePaginationPage() {
        List<WebElement> active = driver.findElements(By.cssSelector("main .ant-pagination-item-active"));
        return active.isEmpty() ? "" : active.get(0).getText().trim();
    }

    public boolean isNextPageEnabled() {
        return !driver.findElements(By.cssSelector("main .ant-pagination-next:not(.ant-pagination-disabled)")).isEmpty();
    }

    public boolean isPrevPageEnabled() {
        return !driver.findElements(By.cssSelector("main .ant-pagination-prev:not(.ant-pagination-disabled)")).isEmpty();
    }

    public void clickNextPage() {
        String before = getActivePaginationPage();
        WebElement next = fluentWait(10).until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("main .ant-pagination-next:not(.ant-pagination-disabled)")));
        safeClick(next);
        fluentWait(10).until(d -> !before.equals(getActivePaginationPage()));
    }

    public void clickPrevPage() {
        String before = getActivePaginationPage();
        WebElement prev = fluentWait(10).until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("main .ant-pagination-prev:not(.ant-pagination-disabled)")));
        safeClick(prev);
        fluentWait(10).until(d -> !before.equals(getActivePaginationPage()));
    }

    // ==================== Scrolling, Zoom & Feedback ====================

    public long scrollDownPage() {
        js().executeScript("window.scrollTo({ top: document.body.scrollHeight, behavior: 'instant' });");
        Object y = js().executeScript("return window.pageYOffset || document.documentElement.scrollTop || 0;");
        return y instanceof Number ? ((Number) y).longValue() : 0L;
    }

    public long scrollUpPage() {
        js().executeScript("window.scrollTo({ top: 0, behavior: 'instant' });");
        Object y = js().executeScript("return window.pageYOffset || document.documentElement.scrollTop || 0;");
        return y instanceof Number ? ((Number) y).longValue() : 0L;
    }

    public void setBrowserZoom(String percent) {
        js().executeScript("document.body.style.zoom = arguments[0];", percent);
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

    // ==================== Extended Date Picker & Security Helpers (OQC-012..OQC-048) ====================

    public boolean openStartDateYearPanel() {
        if (!isDatePickerOpen()) {
            openStartDatePicker();
        }
        WebElement dropdown = fluentWait(10).until(ExpectedConditions.visibilityOfElementLocated(VISIBLE_PICKER_DROPDOWN));
        WebElement yearBtn = fluentWait(10).until(d -> dropdown.findElement(By.cssSelector(".ant-picker-year-btn")));
        execJsClick(yearBtn);
        return fluentWait(10).until(d -> !d.findElements(By.cssSelector(
                ".ant-picker-dropdown:not(.ant-picker-dropdown-hidden) .ant-picker-year-panel")).isEmpty());
    }

    public boolean isYearPanelDisplayed() {
        return !driver.findElements(By.cssSelector(
                ".ant-picker-dropdown:not(.ant-picker-dropdown-hidden) .ant-picker-year-panel")).isEmpty();
    }

    public int getModalSelectButtonCount() {
        return driver.findElements(By.xpath(
                "//div[contains(@class,'ant-modal-content')]//button[contains(normalize-space(),'Select')]")).size();
    }

    public boolean hasActiveJsAlert() {
        try {
            driver.switchTo().alert();
            return true;
        } catch (org.openqa.selenium.NoAlertPresentException e) {
            return false;
        }
    }

    // ==================== Modify Claim Page Verification Helpers (OQC-046..OQC-048) ====================

    public String getClaimDetailsHeadingText() {
        WebElement h = fluentWait(15).until(ExpectedConditions.visibilityOfElementLocated(CLAIM_DETAILS_HEADING));
        return h.getText().trim();
    }

    public void waitForModifyClaimLoadSettled() {
        fluentWait(15).until(ExpectedConditions.visibilityOfElementLocated(CLAIM_DETAILS_HEADING));
        try {
            new FluentWait<>(driver)
                    .withTimeout(Duration.ofSeconds(6))
                    .pollingEvery(Duration.ofMillis(200))
                    .ignoring(Exception.class)
                    .until(d -> {
                        String text = d.findElement(By.cssSelector("main")).getText();
                        boolean hasError = text.toLowerCase(Locale.ROOT).contains("error loading claim");
                        boolean hasPatVal = !getModifyClaimTextInputValues().isEmpty()
                                && !getModifyClaimTextInputValues().get(0).isBlank();
                        return hasError || hasPatVal;
                    });
        } catch (Exception ignored) {
        }
    }

    public String getClaimDetailsErrorText() {
        String mainText = driver.findElement(By.cssSelector("main")).getText();
        for (String line : mainText.split("\\r?\\n")) {
            String trimmed = line.trim();
            if (trimmed.toLowerCase(Locale.ROOT).contains("error loading")
                    || trimmed.toLowerCase(Locale.ROOT).contains("error updating")
                    || trimmed.toLowerCase(Locale.ROOT).contains("failed to load")) {
                return trimmed;
            }
        }
        return "";
    }

    public boolean isUpdateClaimButtonVisible() {
        return driver.findElements(CLAIM_UPDATE_BTN).stream().anyMatch(WebElement::isDisplayed);
    }

    public boolean isUpdateClaimButtonEnabled() {
        List<WebElement> btns = driver.findElements(CLAIM_UPDATE_BTN);
        if (btns.isEmpty()) {
            return false;
        }
        WebElement btn = btns.get(0);
        return btn.isDisplayed() && btn.isEnabled() && btn.getDomAttribute("disabled") == null;
    }

    public List<String> getModifyClaimTextInputValues() {
        List<String> vals = new ArrayList<>();
        for (WebElement el : driver.findElements(By.cssSelector("main fieldset input"))) {
            String val = el.getDomProperty("value");
            vals.add(val == null ? "" : val.trim());
        }
        return vals;
    }

    /**
     * Checks whether the core Modify Claim fields (Patient ID, Patient Name, Claim Date, Physician, Location)
     * are blank/unloaded.
     */
    public boolean areModifyClaimCoreFieldsBlank() {
        Object result = js().executeScript(
                "const inputs = Array.from(document.querySelectorAll('main fieldset input[type=\"text\"], main fieldset input:not([type])'));"
                        + "const patAndDateEmpty = inputs.slice(0, 3).every(i => !(i.value || '').trim());"
                        + "const selects = Array.from(document.querySelectorAll('main fieldset select'));"
                        + "const physLocEmpty = selects.slice(0, 2).every(s => !(s.value || '').trim());"
                        + "return patAndDateEmpty && physLocEmpty;");
        return Boolean.TRUE.equals(result);
    }

    /**
     * Instruments window.fetch, clicks Update Claim, waits for either an outbound PUT request or status message,
     * and returns "PUT_COUNT=<n>;MSG=<text>".
     */
    public String clickUpdateClaimAndObserveSubmission() {
        js().executeScript(
                "window.__modifyPutCount = 0;"
                        + "window.__modifyPutDone = false;"
                        + "if (!window.__origFetchOhqc) {"
                        + "  window.__origFetchOhqc = window.fetch;"
                        + "}"
                        + "window.fetch = function(url, opts) {"
                        + "  const method = (opts && opts.method ? String(opts.method) : 'GET').toUpperCase();"
                        + "  if (method === 'PUT' && String(url).includes('/claims/')) {"
                        + "    window.__modifyPutCount++;"
                        + "  }"
                        + "  return window.__origFetchOhqc.apply(this, arguments).finally(() => {"
                        + "    if (method === 'PUT' && String(url).includes('/claims/')) window.__modifyPutDone = true;"
                        + "  });"
                        + "};");
        WebElement btn = fluentWait(10).until(ExpectedConditions.elementToBeClickable(CLAIM_UPDATE_BTN));
        safeClick(btn);
        try {
            new FluentWait<>(driver)
                    .withTimeout(Duration.ofSeconds(8))
                    .pollingEvery(Duration.ofMillis(200))
                    .ignoring(Exception.class)
                    .until(d -> Boolean.TRUE.equals(js().executeScript("return window.__modifyPutDone === true;"))
                            || !getClaimDetailsErrorText().isEmpty());
        } catch (Exception ignored) {
        }
        Object cnt = js().executeScript("return window.__modifyPutCount || 0;");
        int putCount = cnt instanceof Number ? ((Number) cnt).intValue() : 0;
        String msg = getClaimDetailsErrorText();
        return "PUT_COUNT=" + putCount + ";MSG=" + msg;
    }

    public void restoreFetchHook() {
        js().executeScript("if (window.__origFetchOhqc) { window.fetch = window.__origFetchOhqc; }");
    }
}
