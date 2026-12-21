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
 * Page Object Model for post-fix Claim Search (/ehb-QA/claims/search-10),
 * On Hold QC Claims (/ehb-QA/misc/onhold-qc/search),
 * Modify Claim Details (ICD10) (/ehb-QA/claims/modify-10?claimId=...),
 * and its interlinked ICD Search Modal (.legacy-search-lab-modal).
 *
 * Engineering & Compliance Standards:
 * - Prioritizes By.id and stable CSS selectors.
 * - Strictly explicit FluentWait / WebDriverWait + ExpectedConditions (15-25s timeout); zero Thread.sleep().
 * - HIPAA Test Hygiene: never hardcode or log raw patient PII in failure messages.
 */
public class OnHoldClaimModifyPage extends BaseClass {

    public static final String SEARCH_10_PATH = "/claims/search-10";
    public static final String MODIFY_10_PATH = "/claims/modify-10";
    public static final String ONHOLD_QC_PATH = "/misc/onhold-qc/search";
    private static final DateTimeFormatter UI_DATE_FMT = DateTimeFormatter.ofPattern("MM/dd/yyyy");

    private final WebDriverWait wait;

    // ==================== Claim Search (/claims/search-10) Locators ====================
    private static final By SEARCH10_HEADING = By.xpath("//main//h2[contains(normalize-space(),'Search Claim')]");
    private static final By SEARCH10_CLAIM_ID_INPUT = By.id("claimid");
    private static final By SEARCH10_FIRST_NAME_INPUT = By.id("pfnm");
    private static final By SEARCH10_LAST_NAME_INPUT = By.id("plnm");
    private static final By SEARCH10_START_DATE_INPUT = By.id("startDate");
    private static final By SEARCH10_END_DATE_INPUT = By.id("endDate");
    private static final By SEARCH10_SUBMIT_BTN = By.cssSelector("main button[type='submit']");
    private static final By SEARCH10_CLEAR_BTN = By.xpath("//main//button[normalize-space()='Clear']");
    private static final By SEARCH10_ROWS = By.cssSelector("main .search-claims-table .ant-table-tbody tr.ant-table-row");
    private static final By SEARCH10_EMPTY = By.cssSelector("main .search-claims-table .ant-empty-description, main .search-claims-table .ant-table-placeholder");

    // ==================== On Hold QC Claims (/misc/onhold-qc/search) Locators ====================
    private static final By ONHOLD_MENU_LINK = By.cssSelector("a[href*='/misc/onhold-qc/search']");
    private static final By ONHOLD_HEADING = By.xpath("//main//h2[contains(normalize-space(),'Search On Hold QC Claims')]");

    // ==================== Modify Claim Details (ICD10) (/claims/modify-10) Locators ====================
    private static final By MOD10_HEADING = By.xpath("//main//h2[contains(normalize-space(),'Modify Claim Details (ICD10)')]");
    private static final By MOD10_BACK_BTN = By.xpath("//main//button[contains(normalize-space(),'Back to Search')]");
    private static final By MOD10_FILE_REF_INPUT = By.id("fileRefNo");
    private static final By MOD10_DIAG_INPUTS = By.cssSelector("main input[placeholder='ICD Code']");
    private static final By MOD10_ICD_BTNS = By.xpath("//main//button[normalize-space()='ICD']");
    private static final By MOD10_ADD_LINE_BTN = By.xpath("//main//button[contains(normalize-space(),'Add Line Item')]");
    private static final By MOD10_SERVICE_ROWS = By.cssSelector("main .ant-table-tbody tr.ant-table-row");
    private static final By MOD10_SUBMIT_BTN = By.xpath("(//main//button[normalize-space()='Submit'])[1]");
    private static final By MOD10_CANCEL_BTN = By.xpath("(//main//button[normalize-space()='Cancel'])[1]");
    private static final By MOD10_SEARCH_PATIENT_BTN = By.xpath("//main//button[contains(normalize-space(),'Search Patient')]");

    // ==================== ICD Search Modal (.legacy-search-lab-modal) Locators ====================
    private static final By ICD_MODAL = By.cssSelector(".legacy-search-lab-modal .ant-modal-content");
    private static final By ICD_MODAL_CLOSE = By.cssSelector(".legacy-search-lab-modal .ant-modal-close");
    private static final By ICD_SEARCH_BY_SELECT = By.cssSelector(".legacy-search-lab-modal .ant-select-selector");
    private static final By ICD_SEARCH_INPUT = By.cssSelector(".legacy-search-lab-modal input.legacy-search-input");
    private static final By ICD_SEARCH_BTN = By.cssSelector(".legacy-search-lab-modal button.legacy-search-submit-btn");
    private static final By ICD_CODE_LINKS = By.cssSelector(".legacy-search-lab-modal a.legacy-test-code-link");

    // ==================== Confirmation Modal (Validation & Rule Check) Locators ====================
    private static final By CONFIRM_MODAL = By.cssSelector(".ant-modal-confirm .ant-modal-content");
    private static final By CONFIRM_OK_BTN = By.xpath("//div[contains(@class,'ant-modal-confirm')]//button[normalize-space()='OK']");
    private static final By CONFIRM_CANCEL_BTN = By.xpath("//div[contains(@class,'ant-modal-confirm')]//button[normalize-space()='Cancel']");

    // ==================== Shared Ant Design Locators ====================
    private static final By LOADING_SPINNER = By.cssSelector(".ant-spin-spinning");
    private static final By LOADING_BTN = By.cssSelector("main button.ant-btn-loading");
    private static final By VISIBLE_PICKER_DROPDOWN = By.cssSelector(".ant-picker-dropdown:not(.ant-picker-dropdown-hidden)");
    private static final By VISIBLE_SELECT_DROPDOWN = By.cssSelector(".ant-select-dropdown:not(.ant-select-dropdown-hidden)");
    private static final By TOAST_OR_ALERT = By.cssSelector(
            ".ant-message-notice-content, .ant-notification-notice, .ant-alert-message, .ant-alert-description");
    private static final By INLINE_ERRORS = By.cssSelector(".ant-form-item-explain-error");

    public OnHoldClaimModifyPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    private JavascriptExecutor js() {
        return (JavascriptExecutor) driver;
    }

    private FluentWait<WebDriver> fluentWait(int timeoutSec) {
        return new FluentWait<>(driver)
                .withTimeout(Duration.ofSeconds(timeoutSec))
                .pollingEvery(Duration.ofMillis(250))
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

    private void waitForSpinnersGone() {
        try {
            fluentWait(20).until(d -> d.findElements(LOADING_SPINNER).isEmpty()
                    && d.findElements(LOADING_BTN).isEmpty());
        } catch (Exception ignored) {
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

    // ==================== Navigation ====================

    public void openClaimSearchPage(String baseUrl) {
        enterApplnUrl(baseUrl + SEARCH_10_PATH);
        fluentWait(20).until(ExpectedConditions.urlContains(SEARCH_10_PATH));
        fluentWait(20).until(ExpectedConditions.visibilityOfElementLocated(SEARCH10_HEADING));
        fluentWait(20).until(ExpectedConditions.visibilityOfElementLocated(SEARCH10_CLAIM_ID_INPUT));
        waitForSpinnersGone();
    }

    public boolean isOnClaimSearchPage() {
        return getApplnUrl().contains(SEARCH_10_PATH)
                && !driver.findElements(SEARCH10_HEADING).isEmpty();
    }

    public void navigateToOnHoldQcMenu() {
        WebElement link = fluentWait(20).until(ExpectedConditions.presenceOfElementLocated(ONHOLD_MENU_LINK));
        execJsClick(link);
        fluentWait(20).until(ExpectedConditions.urlContains(ONHOLD_QC_PATH));
        fluentWait(20).until(ExpectedConditions.visibilityOfElementLocated(ONHOLD_HEADING));
        waitForSpinnersGone();
    }

    public boolean isOnOnHoldQcPage() {
        return getApplnUrl().contains(ONHOLD_QC_PATH)
                && !driver.findElements(ONHOLD_HEADING).isEmpty();
    }

    public void openModifyClaimDirectly(String baseUrl, String claimId) {
        enterApplnUrl(baseUrl + MODIFY_10_PATH + "?claimId=" + claimId + "&status=Modify&sourcepage=onholdqc");
        fluentWait(20).until(ExpectedConditions.urlContains(MODIFY_10_PATH));
        fluentWait(20).until(ExpectedConditions.visibilityOfElementLocated(MOD10_HEADING));
        fluentWait(20).until(ExpectedConditions.visibilityOfElementLocated(MOD10_FILE_REF_INPUT));
        waitForSpinnersGone();
    }

    public boolean isOnModifyClaimPage() {
        return getApplnUrl().contains(MODIFY_10_PATH)
                && !driver.findElements(MOD10_HEADING).isEmpty();
    }

    public String getModifyClaimHeading() {
        return fluentWait(15).until(ExpectedConditions.visibilityOfElementLocated(MOD10_HEADING)).getText().trim();
    }

    // ==================== Claim Search (/claims/search-10) Actions ====================

    public void enterSearchClaimId(String val) {
        clearAndType(SEARCH10_CLAIM_ID_INPUT, val);
    }

    public String getSearchClaimIdValue() {
        String v = fluentWait(15).until(ExpectedConditions.presenceOfElementLocated(SEARCH10_CLAIM_ID_INPUT))
                .getDomProperty("value");
        return v == null ? "" : v.trim();
    }

    public void enterSearchFirstName(String val) {
        clearAndType(SEARCH10_FIRST_NAME_INPUT, val);
    }

    public String getSearchFirstNameValue() {
        String v = fluentWait(15).until(ExpectedConditions.presenceOfElementLocated(SEARCH10_FIRST_NAME_INPUT))
                .getDomProperty("value");
        return v == null ? "" : v.trim();
    }

    public void enterSearchLastName(String val) {
        clearAndType(SEARCH10_LAST_NAME_INPUT, val);
    }

    public String getSearchStartDateValue() {
        String v = fluentWait(15).until(ExpectedConditions.presenceOfElementLocated(SEARCH10_START_DATE_INPUT))
                .getDomProperty("value");
        return v == null ? "" : v.trim();
    }

    public void selectSearchStartDate(LocalDate targetDate) {
        WebElement inp = fluentWait(15).until(ExpectedConditions.visibilityOfElementLocated(SEARCH10_START_DATE_INPUT));
        scrollCenter(inp);
        safeClick(inp);
        WebElement dropdown = fluentWait(15).until(ExpectedConditions.visibilityOfElementLocated(VISIBLE_PICKER_DROPDOWN));
        String targetIso = targetDate.format(DateTimeFormatter.ISO_LOCAL_DATE);

        int guard = 0;
        while (guard++ < 25) {
            int curYear = Integer.parseInt(dropdown.findElement(By.cssSelector(".ant-picker-year-btn"))
                    .getText().replaceAll("[^0-9]", ""));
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
        fluentWait(10).until(d -> expected.equals(getSearchStartDateValue()));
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

    public void clickSearch10SubmitAndWait() {
        js().executeScript(
                "window.__clmSearchDone = false;"
                        + "if (!window.__clmSearchHooked) {"
                        + "  window.__clmSearchHooked = true;"
                        + "  const oo = XMLHttpRequest.prototype.open, os = XMLHttpRequest.prototype.send;"
                        + "  XMLHttpRequest.prototype.open = function(m, u) { this.__u = u; return oo.apply(this, arguments); };"
                        + "  XMLHttpRequest.prototype.send = function() {"
                        + "    this.addEventListener('loadend', () => { if (this.__u && String(this.__u).includes('/claims/search-10')) window.__clmSearchDone = true; });"
                        + "    return os.apply(this, arguments);"
                        + "  };"
                        + "}");
        WebElement btn = fluentWait(15).until(ExpectedConditions.elementToBeClickable(SEARCH10_SUBMIT_BTN));
        safeClick(btn);
        try {
            fluentWait(20).until(d -> Boolean.TRUE.equals(js().executeScript("return window.__clmSearchDone === true;")));
        } catch (Exception ignored) {
        }
        waitForSpinnersGone();
    }

    public void clickSearch10Clear() {
        WebElement btn = fluentWait(15).until(ExpectedConditions.elementToBeClickable(SEARCH10_CLEAR_BTN));
        safeClick(btn);
        waitForSpinnersGone();
    }

    public int getSearch10RowCount() {
        return driver.findElements(SEARCH10_ROWS).size();
    }

    /** Columns: 0=PID, 1=NAME, 2=DOB, 3=CLAIM ID, 4=CLAIM DATE, 5=DOS, 6=TOTAL CHARGES */
    public List<List<String>> getSearch10Rows() {
        List<List<String>> rows = new ArrayList<>();
        for (WebElement tr : driver.findElements(SEARCH10_ROWS)) {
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

    public String getSearch10EmptyText() {
        StringBuilder sb = new StringBuilder();
        for (WebElement el : driver.findElements(SEARCH10_EMPTY)) {
            String t = el.getText().trim();
            if (!t.isEmpty()) {
                sb.append(t).append(" ");
            }
        }
        return sb.toString().trim();
    }

    public void clickClaimIdLinkInSearch10(String claimId) {
        By linkLoc = By.xpath("//main//a[contains(@class,'claim-link') and normalize-space()='" + claimId + "']");
        WebElement link = fluentWait(15).until(ExpectedConditions.elementToBeClickable(linkLoc));
        scrollCenter(link);
        execJsClick(link);
        fluentWait(20).until(ExpectedConditions.urlContains(MODIFY_10_PATH));
        fluentWait(20).until(ExpectedConditions.visibilityOfElementLocated(MOD10_HEADING));
        fluentWait(20).until(ExpectedConditions.visibilityOfElementLocated(MOD10_FILE_REF_INPUT));
        waitForSpinnersGone();
    }

    public String simulateSearch10FailureAndSubmit() {
        js().executeScript(
                "if (!window.__clmOrigOpenFail) {"
                        + "  window.__clmOrigOpenFail = XMLHttpRequest.prototype.open;"
                        + "  window.__clmOrigSendFail = XMLHttpRequest.prototype.send;"
                        + "}"
                        + "XMLHttpRequest.prototype.open = function(m, u) {"
                        + "  this.__failClmSearch = (u && String(u).includes('/claims/search-10'));"
                        + "  return window.__clmOrigOpenFail.apply(this, arguments);"
                        + "};"
                        + "XMLHttpRequest.prototype.send = function() {"
                        + "  if (this.__failClmSearch) {"
                        + "    const xhr = this;"
                        + "    setTimeout(() => {"
                        + "      Object.defineProperty(xhr, 'readyState', { value: 4, configurable: true });"
                        + "      Object.defineProperty(xhr, 'status', { value: 500, configurable: true });"
                        + "      Object.defineProperty(xhr, 'responseText', { value: JSON.stringify({ success: false, message: 'Simulated claim search service outage' }), configurable: true });"
                        + "      Object.defineProperty(xhr, 'response', { value: xhr.responseText, configurable: true });"
                        + "      if (typeof xhr.onreadystatechange === 'function') xhr.onreadystatechange();"
                        + "      if (typeof xhr.onload === 'function') xhr.onload();"
                        + "      if (typeof xhr.onloadend === 'function') xhr.onloadend();"
                        + "      try { xhr.dispatchEvent(new Event('loadend')); } catch(e) {}"
                        + "    }, 100);"
                        + "    return;"
                        + "  }"
                        + "  return window.__clmOrigSendFail.apply(this, arguments);"
                        + "};");
        WebElement btn = fluentWait(15).until(ExpectedConditions.elementToBeClickable(SEARCH10_SUBMIT_BTN));
        safeClick(btn);
        String msg = waitForFeedbackToast(8);
        waitForSpinnersGone();
        return msg;
    }

    public int rapidDoubleSubmitSearch10AndCount() {
        js().executeScript(
                "window.__clmSearchCount = 0;"
                        + "window.__clmSearchDone = false;"
                        + "if (!window.__clmOrigOpenCnt) {"
                        + "  window.__clmOrigOpenCnt = XMLHttpRequest.prototype.open;"
                        + "  window.__clmOrigSendCnt = XMLHttpRequest.prototype.send;"
                        + "}"
                        + "XMLHttpRequest.prototype.open = function(m, u) {"
                        + "  this.__isClmSearch = (u && String(u).includes('/claims/search-10'));"
                        + "  return window.__clmOrigOpenCnt.apply(this, arguments);"
                        + "};"
                        + "XMLHttpRequest.prototype.send = function() {"
                        + "  if (this.__isClmSearch) {"
                        + "    window.__clmSearchCount++;"
                        + "    this.addEventListener('loadend', () => { window.__clmSearchDone = true; });"
                        + "  }"
                        + "  return window.__clmOrigSendCnt.apply(this, arguments);"
                        + "};");
        WebElement btn = fluentWait(15).until(ExpectedConditions.elementToBeClickable(SEARCH10_SUBMIT_BTN));
        js().executeScript("arguments[0].click(); arguments[0].click();", btn);
        try {
            fluentWait(15).until(d -> Boolean.TRUE.equals(js().executeScript("return window.__clmSearchDone === true;")));
        } catch (Exception ignored) {
        }
        waitForSpinnersGone();
        Object c = js().executeScript("return window.__clmSearchCount || 0;");
        return c instanceof Number ? ((Number) c).intValue() : 0;
    }

    // ==================== Modify Claim Details (ICD10) Actions ====================

    public void enterFileRefNo(String val) {
        clearAndType(MOD10_FILE_REF_INPUT, val);
    }

    public String getFileRefNo() {
        String v = fluentWait(15).until(ExpectedConditions.presenceOfElementLocated(MOD10_FILE_REF_INPUT))
                .getDomProperty("value");
        return v == null ? "" : v;
    }

    public String getDiagnosisValue(int indexZeroBased) {
        List<WebElement> diags = fluentWait(15).until(ExpectedConditions.presenceOfAllElementsLocatedBy(MOD10_DIAG_INPUTS));
        if (indexZeroBased >= diags.size()) {
            return "";
        }
        String v = diags.get(indexZeroBased).getDomProperty("value");
        return v == null ? "" : v.trim();
    }

    public void clearAllDiagnoses() {
        List<WebElement> diags = driver.findElements(MOD10_DIAG_INPUTS);
        for (WebElement el : diags) {
            String v = el.getDomProperty("value");
            if (v != null && !v.isEmpty()) {
                scrollCenter(el);
                safeClick(el);
                el.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
            }
        }
    }

    public void openIcdModalForDiagIndex(int indexZeroBased) {
        List<WebElement> btns = fluentWait(15).until(ExpectedConditions.presenceOfAllElementsLocatedBy(MOD10_ICD_BTNS));
        WebElement btn = btns.get(Math.min(indexZeroBased, btns.size() - 1));
        scrollCenter(btn);
        execJsClick(btn);
        fluentWait(15).until(ExpectedConditions.visibilityOfElementLocated(ICD_MODAL));
    }

    public boolean isIcdModalOpen() {
        return driver.findElements(ICD_MODAL).stream().anyMatch(WebElement::isDisplayed);
    }

    public void closeIcdModal() {
        List<WebElement> btns = driver.findElements(ICD_MODAL_CLOSE);
        if (!btns.isEmpty()) {
            execJsClick(btns.get(0));
            fluentWait(10).until(ExpectedConditions.invisibilityOfElementLocated(ICD_MODAL));
        }
    }

    public void selectIcdCategoryLetter(String letter) {
        By tagLoc = By.xpath(
                "//div[contains(@class,'legacy-search-lab-modal')]//span[contains(@class,'ant-tag-checkable') and normalize-space()='"
                        + letter + "']");
        WebElement tag = fluentWait(15).until(ExpectedConditions.elementToBeClickable(tagLoc));
        execJsClick(tag);
        fluentWait(15).until(d -> d.findElement(tagLoc).getDomAttribute("class").contains("ant-tag-checkable-checked"));
        waitForSpinnersGone();
    }

    public boolean isIcdCategorySelected(String letter) {
        By tagLoc = By.xpath(
                "//div[contains(@class,'legacy-search-lab-modal')]//span[contains(@class,'ant-tag-checkable') and normalize-space()='"
                        + letter + "']");
        List<WebElement> els = driver.findElements(tagLoc);
        return !els.isEmpty() && els.get(0).getDomAttribute("class").contains("ant-tag-checkable-checked");
    }

    public int getIcdModalResultCount() {
        return driver.findElements(ICD_CODE_LINKS).size();
    }

    public void searchIcdByCodeInModal(String code) {
        // Switch Search By dropdown to "Search by Code"
        WebElement sel = fluentWait(10).until(ExpectedConditions.elementToBeClickable(ICD_SEARCH_BY_SELECT));
        sel.click();
        By optLoc = By.xpath(
                "//div[contains(@class,'ant-select-dropdown') and not(contains(@class,'ant-select-dropdown-hidden'))]"
                        + "//div[contains(@class,'ant-select-item-option') and normalize-space()='Search by Code']");
        execJsClick(fluentWait(10).until(ExpectedConditions.elementToBeClickable(optLoc)));

        // Reset alpha to All so exact code search is unrestricted
        By allTag = By.xpath(
                "//div[contains(@class,'legacy-search-lab-modal')]//span[contains(@class,'ant-tag-checkable') and normalize-space()='All']");
        List<WebElement> alls = driver.findElements(allTag);
        if (!alls.isEmpty() && !alls.get(0).getDomAttribute("class").contains("ant-tag-checkable-checked")) {
            execJsClick(alls.get(0));
            waitForSpinnersGone();
        }

        clearAndType(ICD_SEARCH_INPUT, code);
        execJsClick(fluentWait(10).until(ExpectedConditions.elementToBeClickable(ICD_SEARCH_BTN)));
        waitForSpinnersGone();
    }

    public String clickIcdCodeLinkInModal(String exactOrPrefixCode) {
        By linkLoc = By.xpath(
                "//div[contains(@class,'legacy-search-lab-modal')]//a[contains(@class,'legacy-test-code-link') and starts-with(normalize-space(),'"
                        + exactOrPrefixCode + "')]");
        WebElement link = fluentWait(15).until(ExpectedConditions.elementToBeClickable(linkLoc));
        String chosen = link.getText().trim();
        execJsClick(link);
        fluentWait(10).until(ExpectedConditions.invisibilityOfElementLocated(ICD_MODAL));
        return chosen;
    }

    // ==================== Service Lines Table Actions ====================

    public int getServiceLineRowCount() {
        return driver.findElements(MOD10_SERVICE_ROWS).size();
    }

    public int clickAddLineItem() {
        int before = getServiceLineRowCount();
        WebElement btn = fluentWait(15).until(ExpectedConditions.elementToBeClickable(MOD10_ADD_LINE_BTN));
        scrollCenter(btn);
        execJsClick(btn);
        fluentWait(10).until(d -> getServiceLineRowCount() > before);
        return getServiceLineRowCount();
    }

    public void deleteAllServiceLines() {
        int guard = 0;
        while (getServiceLineRowCount() > 1 && guard++ < 25) {
            int before = getServiceLineRowCount();
            List<WebElement> delBtns = driver.findElements(By.cssSelector("main .ant-table-tbody tr.ant-table-row button.ant-btn-dangerous"));
            if (delBtns.isEmpty()) {
                break;
            }
            execJsClick(delBtns.get(delBtns.size() - 1));
            try {
                fluentWait(5).until(d -> getServiceLineRowCount() < before);
            } catch (Exception ignored) {
                break;
            }
        }
        // Clear CPT code on any remaining row(s) that the UI prevents deleting
        int remaining = getServiceLineRowCount();
        for (int i = 0; i < remaining; i++) {
            enterServiceLineCode(i, "");
        }
    }

    private WebElement getServiceLineRow(int rowIndexZeroBased) {
        List<WebElement> rows = fluentWait(15).until(ExpectedConditions.presenceOfAllElementsLocatedBy(MOD10_SERVICE_ROWS));
        return rows.get(rowIndexZeroBased);
    }

    public void enterServiceLineCode(int rowIdx, String code) {
        WebElement row = getServiceLineRow(rowIdx);
        WebElement inp = row.findElement(By.cssSelector("input[placeholder='Code']"));
        scrollCenter(inp);
        safeClick(inp);
        inp.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        if (code != null && !code.isEmpty()) {
            inp.sendKeys(code);
        }
        inp.sendKeys(Keys.TAB);
    }

    public String getServiceLineCode(int rowIdx) {
        WebElement row = getServiceLineRow(rowIdx);
        String v = row.findElement(By.cssSelector("input[placeholder='Code']")).getDomProperty("value");
        return v == null ? "" : v.trim();
    }

    public void enterServiceLineAmount(int rowIdx, String amount) {
        WebElement row = getServiceLineRow(rowIdx);
        List<WebElement> nums = row.findElements(By.cssSelector("input.ant-input-number-input"));
        WebElement amtInp = nums.get(0);
        scrollCenter(amtInp);
        safeClick(amtInp);
        amtInp.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        if (amount != null && !amount.isEmpty()) {
            amtInp.sendKeys(amount);
        }
        amtInp.sendKeys(Keys.TAB);
    }

    public String getServiceLineAmount(int rowIdx) {
        WebElement row = getServiceLineRow(rowIdx);
        List<WebElement> nums = row.findElements(By.cssSelector("input.ant-input-number-input"));
        String v = nums.get(0).getDomProperty("value");
        return v == null ? "" : v.trim();
    }

    public String getServiceLineStatus(int rowIdx) {
        WebElement row = getServiceLineRow(rowIdx);
        List<WebElement> selects = row.findElements(By.cssSelector(".ant-select"));
        WebElement statusSel = selects.get(2);
        List<WebElement> items = statusSel.findElements(By.cssSelector(".ant-select-selection-item"));
        return items.isEmpty() ? "" : items.get(0).getText().trim();
    }

    public boolean selectServiceLineStatus(int rowIdx, String statusText) {
        WebElement row = getServiceLineRow(rowIdx);
        List<WebElement> selects = row.findElements(By.cssSelector(".ant-select-selector"));
        WebElement statusSel = selects.get(2);
        scrollCenter(statusSel);
        statusSel.click();
        WebElement dropdown = fluentWait(10).until(ExpectedConditions.visibilityOfElementLocated(VISIBLE_SELECT_DROPDOWN));

        // Scroll virtual list incrementally to locate target option if virtualized
        By optLoc = By.xpath(
                "//div[contains(@class,'ant-select-dropdown') and not(contains(@class,'ant-select-dropdown-hidden'))]"
                        + "//div[contains(@class,'ant-select-item-option') and normalize-space()='" + statusText + "']");
        List<WebElement> holderList = dropdown.findElements(By.cssSelector(".rc-virtual-list-holder"));
        for (int step = 0; step < 15; step++) {
            List<WebElement> matches = driver.findElements(optLoc);
            if (!matches.isEmpty()) {
                execJsClick(matches.get(0));
                return true;
            }
            if (!holderList.isEmpty()) {
                js().executeScript("arguments[0].scrollTop = arguments[1];", holderList.get(0), step * 180);
            }
        }
        // Reset scroll to top and try once more
        if (!holderList.isEmpty()) {
            js().executeScript("arguments[0].scrollTop = 0;", holderList.get(0));
            List<WebElement> matches = driver.findElements(optLoc);
            if (!matches.isEmpty()) {
                execJsClick(matches.get(0));
                return true;
            }
        }
        // Close dropdown cleanly if not found
        execJsClick(driver.findElement(MOD10_HEADING));
        return false;
    }

    // ==================== Submit, Confirm Dialog, Server Error & Double Submit ====================

    public void clickModifySubmit() {
        WebElement btn = fluentWait(15).until(ExpectedConditions.elementToBeClickable(MOD10_SUBMIT_BTN));
        scrollCenter(btn);
        safeClick(btn);
    }

    public boolean waitForConfirmDialog(int timeoutSec) {
        try {
            return fluentWait(timeoutSec).until(d -> d.findElements(CONFIRM_MODAL).stream().anyMatch(WebElement::isDisplayed));
        } catch (Exception e) {
            return false;
        }
    }

    public void clickConfirmOkAndWaitForRedirect() {
        WebElement okBtn = fluentWait(10).until(ExpectedConditions.elementToBeClickable(CONFIRM_OK_BTN));
        safeClick(okBtn);
        fluentWait(20).until(ExpectedConditions.urlContains(SEARCH_10_PATH));
        fluentWait(20).until(ExpectedConditions.visibilityOfElementLocated(SEARCH10_HEADING));
        waitForSpinnersGone();
    }

    public void closeConfirmDialogWithoutSubmitting() {
        List<WebElement> cancelBtns = driver.findElements(CONFIRM_CANCEL_BTN);
        if (!cancelBtns.isEmpty()) {
            execJsClick(cancelBtns.get(0));
            fluentWait(10).until(ExpectedConditions.invisibilityOfElementLocated(CONFIRM_MODAL));
        }
    }

    public int rapidDoubleClickConfirmOkAndCountPuts() {
        js().executeScript(
                "window.__modPutCount = 0;"
                        + "window.__modPutDone = false;"
                        + "if (!window.__modOrigOpen) {"
                        + "  window.__modOrigOpen = XMLHttpRequest.prototype.open;"
                        + "  window.__modOrigSend = XMLHttpRequest.prototype.send;"
                        + "}"
                        + "XMLHttpRequest.prototype.open = function(m, u) {"
                        + "  this.__isModPut = (String(m).toUpperCase() === 'PUT' && u && String(u).includes('/claims/'));"
                        + "  return window.__modOrigOpen.apply(this, arguments);"
                        + "};"
                        + "XMLHttpRequest.prototype.send = function() {"
                        + "  if (this.__isModPut) {"
                        + "    window.__modPutCount++;"
                        + "    this.addEventListener('loadend', () => { window.__modPutDone = true; });"
                        + "  }"
                        + "  return window.__modOrigSend.apply(this, arguments);"
                        + "};");
        WebElement okBtn = fluentWait(10).until(ExpectedConditions.elementToBeClickable(CONFIRM_OK_BTN));
        js().executeScript("arguments[0].click(); arguments[0].click();", okBtn);
        try {
            fluentWait(15).until(d -> Boolean.TRUE.equals(js().executeScript("return window.__modPutDone === true;")));
        } catch (Exception ignored) {
        }
        Object c = js().executeScript("return window.__modPutCount || 0;");
        return c instanceof Number ? ((Number) c).intValue() : 0;
    }

    public String simulateModifyPutFailureAndConfirmOk() {
        js().executeScript(
                "if (!window.__modOrigOpenFail) {"
                        + "  window.__modOrigOpenFail = XMLHttpRequest.prototype.open;"
                        + "  window.__modOrigSendFail = XMLHttpRequest.prototype.send;"
                        + "}"
                        + "XMLHttpRequest.prototype.open = function(m, u) {"
                        + "  this.__failModPut = (String(m).toUpperCase() === 'PUT' && u && String(u).includes('/claims/'));"
                        + "  return window.__modOrigOpenFail.apply(this, arguments);"
                        + "};"
                        + "XMLHttpRequest.prototype.send = function() {"
                        + "  if (this.__failModPut) {"
                        + "    const xhr = this;"
                        + "    setTimeout(() => {"
                        + "      Object.defineProperty(xhr, 'readyState', { value: 4, configurable: true });"
                        + "      Object.defineProperty(xhr, 'status', { value: 500, configurable: true });"
                        + "      Object.defineProperty(xhr, 'responseText', { value: JSON.stringify({ success: false, message: 'Simulated server error updating claim' }), configurable: true });"
                        + "      Object.defineProperty(xhr, 'response', { value: xhr.responseText, configurable: true });"
                        + "      if (typeof xhr.onreadystatechange === 'function') xhr.onreadystatechange();"
                        + "      if (typeof xhr.onload === 'function') xhr.onload();"
                        + "      if (typeof xhr.onloadend === 'function') xhr.onloadend();"
                        + "      try { xhr.dispatchEvent(new Event('loadend')); } catch(e) {}"
                        + "    }, 100);"
                        + "    return;"
                        + "  }"
                        + "  return window.__modOrigSendFail.apply(this, arguments);"
                        + "};");
        WebElement okBtn = fluentWait(10).until(ExpectedConditions.elementToBeClickable(CONFIRM_OK_BTN));
        safeClick(okBtn);
        return waitForFeedbackToast(8);
    }

    public void instrumentModifyPutCounter() {
        js().executeScript(
                "window.__modPutCount = 0;"
                        + "if (!window.__modOrigOpen2) {"
                        + "  window.__modOrigOpen2 = XMLHttpRequest.prototype.open;"
                        + "  window.__modOrigSend2 = XMLHttpRequest.prototype.send;"
                        + "}"
                        + "XMLHttpRequest.prototype.open = function(m, u) {"
                        + "  this.__isModPut = (String(m).toUpperCase() === 'PUT' && u && String(u).includes('/claims/'));"
                        + "  return window.__modOrigOpen2.apply(this, arguments);"
                        + "};"
                        + "XMLHttpRequest.prototype.send = function() {"
                        + "  if (this.__isModPut) window.__modPutCount++;"
                        + "  return window.__modOrigSend2.apply(this, arguments);"
                        + "};");
    }

    public int getModifyPutCount() {
        Object c = js().executeScript("return window.__modPutCount || 0;");
        return c instanceof Number ? ((Number) c).intValue() : 0;
    }

    // ==================== Scrolling & Feedback ====================

    public void scrollToBottomAndTop() {
        js().executeScript("window.scrollTo({ top: document.body.scrollHeight, behavior: 'instant' });");
        js().executeScript("window.scrollTo({ top: 0, behavior: 'instant' });");
    }

    public String waitForFeedbackToast(int timeoutSec) {
        try {
            String msg = new FluentWait<>(driver)
                    .withTimeout(Duration.ofSeconds(timeoutSec))
                    .pollingEvery(Duration.ofMillis(150))
                    .ignoring(Exception.class)
                    .until(d -> {
                        String t = getVisibleFeedbackMessages();
                        return t.isEmpty() ? null : t;
                    });
            return msg == null ? "" : msg;
        } catch (Exception e) {
            return getVisibleFeedbackMessages();
        }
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
}
