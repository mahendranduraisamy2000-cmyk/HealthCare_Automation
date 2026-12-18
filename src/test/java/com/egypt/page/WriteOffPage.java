package com.egypt.page;

import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.egypt.utills.BaseClass;

/**
 * Page Object Model for Reports -> Write-Off (/ehb-QA/reports/writeoff/search)
 * and its interlinked Select Patient screen (/ehb-QA/patient/search?source=writeoff).
 *
 * Engineering & Compliance Standards:
 * - Prioritizes By.id and stable CSS selectors.
 * - Strict WebDriverWait + ExpectedConditions (15-30s timeout); zero Thread.sleep().
 * - HIPAA Test Hygiene: never hardcode patient PII; callers mask names in assertion logs.
 */
public class WriteOffPage extends BaseClass {

    private static final String WRITEOFF_PATH = "/reports/writeoff/search";
    private static final String PATIENT_SEARCH_PATH = "/patient/search";
    private static final DateTimeFormatter UI_DATE_FMT = DateTimeFormatter.ofPattern("MM/dd/yyyy");

    private final WebDriverWait wait;
    private final WebDriverWait searchWait;

    // ==================== Write-Off Search Page Locators ====================
    private static final By WRITEOFF_HEADING = By.xpath("//main//h2[contains(normalize-space(),'WriteOff Claims')]");
    private static final By PHYSICIAN_INPUT = By.id("doid");
    private static final By PATIENT_NAME_INPUT = By.id("patientName");
    private static final By PATIENT_ID_INPUT = By.id("pid");
    private static final By CLAIM_ID_INPUT = By.id("claimId");
    private static final By START_DATE_INPUT = By.id("startDate");
    private static final By END_DATE_INPUT = By.id("endDate");

    private static final By SEARCH_PATIENT_BTN = By.xpath("//main//button[contains(normalize-space(),'Search Patient')]");
    private static final By RESET_BTN = By.xpath("//main//button[normalize-space()='Reset']");
    private static final By SUBMIT_BTN = By.cssSelector("main button[type='submit']");
    private static final By GO_BACK_BTN = By.xpath("//main//button[contains(normalize-space(),'Go Back')]");

    // ==================== Write-Off Results & Action Form Locators ====================
    private static final By RESULTS_CARD_TITLE = By.xpath("//main//*[contains(normalize-space(),'Unpaid Claims Selection')]");
    private static final By DATA_ROWS = By.cssSelector(".ant-table-tbody tr.ant-table-row");
    private static final By EMPTY_PLACEHOLDER = By.cssSelector(".ant-table-placeholder, .ant-empty-description");
    private static final By COMMENTS_TEXTAREA = By.cssSelector("main textarea[placeholder*='reason'], main textarea[placeholder*='write-off'], main textarea");
    private static final By APPLY_WRITEOFF_BTN = By.xpath("//main//button[contains(normalize-space(),'Apply Write-Off')]");

    // ==================== Select Patient Page Locators (/patient/search?source=writeoff) ====================
    private static final By SELECT_PATIENT_HEADING = By.xpath("//main//h2[contains(normalize-space(),'Select Patient')]");
    private static final By PAT_PID_INPUT = By.id("pid");
    private static final By PAT_SSN_INPUT = By.id("ssn");
    private static final By PAT_FIRST_NAME_INPUT = By.id("firstName");
    private static final By PAT_LAST_NAME_INPUT = By.id("lastName");
    private static final By PAT_DOB_INPUT = By.id("dob");
    private static final By PAT_SEARCH_BTN = By.xpath("//main//button[normalize-space()='Search']");
    private static final By PAT_CLEAR_BTN = By.xpath("//main//button[normalize-space()='Clear']");
    private static final By PAT_CANCEL_BTN = By.xpath("//main//button[normalize-space()='Cancel']");

    // ==================== Shared Ant Design Locators ====================
    private static final By LOADING_SPINNER = By.cssSelector(".ant-spin-spinning");
    private static final By LOADING_BTN = By.cssSelector("main button.ant-btn-loading");
    private static final By TOAST_OR_ALERT = By.cssSelector(
            ".ant-message-notice-content, .ant-notification-notice, .ant-alert-message, .ant-alert-description");
    private static final By INLINE_ERRORS = By.cssSelector(".ant-form-item-explain-error");
    private static final By VISIBLE_PICKER_DROPDOWN = By.cssSelector(".ant-picker-dropdown:not(.ant-picker-dropdown-hidden)");

    public WriteOffPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        this.searchWait = new WebDriverWait(driver, Duration.ofSeconds(30));
    }

    private JavascriptExecutor js() {
        return (JavascriptExecutor) driver;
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
        WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
        scrollCenter(el);
        el.click();
        el.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        if (value != null && !value.isEmpty()) {
            el.sendKeys(value);
        }
    }

    private void waitForSpinnersGone(WebDriverWait w) {
        try {
            w.until(d -> d.findElements(LOADING_SPINNER).isEmpty() && d.findElements(LOADING_BTN).isEmpty());
        } catch (Exception ignored) {
            // Best effort
        }
    }

    // ==================== SPA Navigation ====================

    public void navigateToWriteOffPage() {
        By link = By.cssSelector("a[href*='/reports/writeoff/search']");
        WebElement a = wait.until(ExpectedConditions.presenceOfElementLocated(link));
        execJsClick(a);
        wait.until(ExpectedConditions.urlContains(WRITEOFF_PATH));
        wait.until(ExpectedConditions.visibilityOfElementLocated(WRITEOFF_HEADING));
        wait.until(ExpectedConditions.visibilityOfElementLocated(START_DATE_INPUT));
        wait.until(ExpectedConditions.visibilityOfElementLocated(SUBMIT_BTN));
        waitForSpinnersGone(wait);
    }

    public boolean isOnWriteOffPage() {
        return getApplnUrl().contains(WRITEOFF_PATH)
                && !driver.findElements(WRITEOFF_HEADING).isEmpty()
                && !driver.findElements(START_DATE_INPUT).isEmpty()
                && !driver.findElements(END_DATE_INPUT).isEmpty()
                && !driver.findElements(SUBMIT_BTN).isEmpty();
    }

    public boolean areWriteOffControlsDisplayed() {
        return isOnWriteOffPage()
                && !driver.findElements(PHYSICIAN_INPUT).isEmpty()
                && !driver.findElements(PATIENT_NAME_INPUT).isEmpty()
                && !driver.findElements(PATIENT_ID_INPUT).isEmpty()
                && !driver.findElements(CLAIM_ID_INPUT).isEmpty()
                && !driver.findElements(SEARCH_PATIENT_BTN).isEmpty()
                && !driver.findElements(RESET_BTN).isEmpty()
                && !driver.findElements(GO_BACK_BTN).isEmpty();
    }

    public void openSearchPatient() {
        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(SEARCH_PATIENT_BTN));
        safeClick(btn);
        wait.until(ExpectedConditions.urlContains(PATIENT_SEARCH_PATH));
        wait.until(ExpectedConditions.visibilityOfElementLocated(SELECT_PATIENT_HEADING));
        wait.until(ExpectedConditions.visibilityOfElementLocated(PAT_PID_INPUT));
        waitForSpinnersGone(wait);
    }

    public boolean isOnSelectPatientPage() {
        return getApplnUrl().contains(PATIENT_SEARCH_PATH)
                && !driver.findElements(SELECT_PATIENT_HEADING).isEmpty();
    }

    public void closeSearchPatient() {
        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(PAT_CANCEL_BTN));
        safeClick(btn);
        wait.until(d -> !d.getCurrentUrl().contains(PATIENT_SEARCH_PATH));
    }

    public void clickGoBack() {
        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(GO_BACK_BTN));
        safeClick(btn);
    }

    public void browserBack() {
        driver.navigate().back();
    }

    // ==================== Select Patient Operations ====================

    public void enterSearchPatientId(String pid) {
        clearAndType(PAT_PID_INPUT, pid);
    }

    public void enterSearchNationalId(String nationalId) {
        clearAndType(PAT_SSN_INPUT, nationalId);
    }

    public void enterSearchFirstName(String firstName) {
        clearAndType(PAT_FIRST_NAME_INPUT, firstName);
    }

    public void enterSearchLastName(String lastName) {
        clearAndType(PAT_LAST_NAME_INPUT, lastName);
    }

    public void enterSearchDob(String mmddyyyy) {
        WebElement inp = wait.until(ExpectedConditions.visibilityOfElementLocated(PAT_DOB_INPUT));
        scrollCenter(inp);
        inp.click();
        inp.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        if (mmddyyyy != null && !mmddyyyy.isEmpty()) {
            inp.sendKeys(mmddyyyy);
            inp.sendKeys(Keys.ENTER);
        }
        inp.sendKeys(Keys.TAB);
    }

    public void clickPatientSearch() {
        js().executeScript(
                "window.__patSearchDone = false;"
                        + "if (!window.__patSearchHooked) {"
                        + "  window.__patSearchHooked = true;"
                        + "  const oo = XMLHttpRequest.prototype.open, os = XMLHttpRequest.prototype.send;"
                        + "  XMLHttpRequest.prototype.open = function(m, u) { this.__u = u; return oo.apply(this, arguments); };"
                        + "  XMLHttpRequest.prototype.send = function() {"
                        + "    this.addEventListener('loadend', () => { if (this.__u && this.__u.includes('/patient/search')) window.__patSearchDone = true; });"
                        + "    return os.apply(this, arguments);"
                        + "  };"
                        + "}");
        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(PAT_SEARCH_BTN));
        safeClick(btn);
        try {
            wait.until(d -> Boolean.TRUE.equals(js().executeScript("return window.__patSearchDone === true;")));
        } catch (Exception ignored) {
            // Validation may block API call on invalid input
        }
        waitForSpinnersGone(wait);
    }

    public void clickPatientClear() {
        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(PAT_CLEAR_BTN));
        safeClick(btn);
        wait.until(ExpectedConditions.visibilityOfElementLocated(PAT_PID_INPUT));
    }

    public String getPatientFieldValue(By locator) {
        String v = wait.until(ExpectedConditions.presenceOfElementLocated(locator)).getDomProperty("value");
        return v == null ? "" : v.trim();
    }

    public String getSearchPatientIdValue() { return getPatientFieldValue(PAT_PID_INPUT); }
    public String getSearchNationalIdValue() { return getPatientFieldValue(PAT_SSN_INPUT); }
    public String getSearchFirstNameValue() { return getPatientFieldValue(PAT_FIRST_NAME_INPUT); }
    public String getSearchLastNameValue() { return getPatientFieldValue(PAT_LAST_NAME_INPUT); }
    public String getSearchDobValue() { return getPatientFieldValue(PAT_DOB_INPUT); }

    public int getPatientResultRowCount() {
        return driver.findElements(DATA_ROWS).size();
    }

    public List<List<String>> getPatientResultRows() {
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
        List<WebElement> els = driver.findElements(EMPTY_PLACEHOLDER);
        StringBuilder sb = new StringBuilder();
        for (WebElement e : els) {
            String t = e.getText().trim();
            if (!t.isEmpty()) {
                sb.append(t).append(" ");
            }
        }
        return sb.toString().trim();
    }

    /**
     * Dynamically discovers an existing patient record from live QA patient search results
     * (never hardcodes real patient PII). Returns [pid, firstName, lastName, dob, nationalId].
     */
    public String[] discoverFirstExistingPatient() {
        clickPatientSearch();
        wait.until(d -> getPatientResultRowCount() > 0);
        List<List<String>> rows = getPatientResultRows();
        for (List<String> r : rows) {
            // Columns: 0=PID, 1=Full Name, 2=DOB (MM/dd/yyyy), 3=National ID/SSN
            if (r.size() >= 4 && !r.get(0).isBlank() && !r.get(1).isBlank()
                    && !r.get(2).isBlank() && !r.get(3).isBlank() && !"-".equals(r.get(3))) {
                String pid = r.get(0).trim();
                String[] parts = r.get(1).trim().split("\\s+");
                String firstName = parts[0];
                String lastName = parts[parts.length - 1];
                String dob = r.get(2).trim();
                String nationalId = r.get(3).trim();
                return new String[] { pid, firstName, lastName, dob, nationalId };
            }
        }
        List<String> first = rows.get(0);
        String[] parts = first.get(1).trim().split("\\s+");
        return new String[] { first.get(0).trim(), parts[0], parts[parts.length - 1],
                first.size() > 2 ? first.get(2).trim() : "", first.size() > 3 ? first.get(3).trim() : "" };
    }

    public String getWriteOffSelectedPatientId() {
        String v = wait.until(ExpectedConditions.presenceOfElementLocated(PATIENT_ID_INPUT)).getDomProperty("value");
        return v == null ? "" : v.trim();
    }

    // ==================== Write-Off Date Pickers & Search ====================

    public void selectDateViaCalendar(By inputLocator, LocalDate targetDate) {
        WebElement inp = wait.until(ExpectedConditions.visibilityOfElementLocated(inputLocator));
        scrollCenter(inp);
        safeClick(inp);

        WebElement dropdown = wait.until(ExpectedConditions.visibilityOfElementLocated(VISIBLE_PICKER_DROPDOWN));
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

        WebElement cell = wait.until(d -> dropdown.findElement(
                By.cssSelector("td.ant-picker-cell-in-view[title='" + targetIso + "']")));
        execJsClick(cell);
        String expected = targetDate.format(UI_DATE_FMT);
        wait.until(d -> expected.equals(d.findElement(inputLocator).getDomProperty("value")));
        // Wait for calendar popover to close before next interaction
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

    public String getStartDateValue() {
        String v = wait.until(ExpectedConditions.presenceOfElementLocated(START_DATE_INPUT)).getDomProperty("value");
        return v == null ? "" : v.trim();
    }

    public String getEndDateValue() {
        String v = wait.until(ExpectedConditions.presenceOfElementLocated(END_DATE_INPUT)).getDomProperty("value");
        return v == null ? "" : v.trim();
    }

    public void enterClaimId(String claimId) {
        clearAndType(CLAIM_ID_INPUT, claimId);
    }

    public void clickWriteOffReset() {
        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(RESET_BTN));
        safeClick(btn);
    }

    public void clickWriteOffSubmitAndWait() {
        js().executeScript(
                "window.__woSearchDone = false;"
                        + "if (!window.__woSearchHooked) {"
                        + "  window.__woSearchHooked = true;"
                        + "  const oo = XMLHttpRequest.prototype.open, os = XMLHttpRequest.prototype.send;"
                        + "  XMLHttpRequest.prototype.open = function(m, u) { this.__u = u; return oo.apply(this, arguments); };"
                        + "  XMLHttpRequest.prototype.send = function() {"
                        + "    this.addEventListener('loadend', () => { if (this.__u && this.__u.includes('/writeoff/search')) window.__woSearchDone = true; });"
                        + "    return os.apply(this, arguments);"
                        + "  };"
                        + "}");
        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(SUBMIT_BTN));
        safeClick(btn);
        try {
            searchWait.until(d -> Boolean.TRUE.equals(js().executeScript("return window.__woSearchDone === true;")));
        } catch (Exception ignored) {
            // In case client validation blocked the request
        }
        waitForSpinnersGone(searchWait);
    }

    public boolean isResultsCardVisible() {
        return !driver.findElements(RESULTS_CARD_TITLE).isEmpty();
    }

    public int getWriteOffRowCount() {
        return driver.findElements(DATA_ROWS).size();
    }

    /**
     * Returns visible Write-Off table rows.
     * Column indices: 0=Checkbox, 1=Claim ID, 2=CPT, 3=DOS, 4=Charges, 5=Allowed,
     * 6=Ins.Paid, 7=Pat.Paid, 8=Adjus, 9=Bal, 10=Status
     */
    public List<List<String>> getWriteOffRows() {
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

    public String getActivePaginationPage() {
        List<WebElement> active = driver.findElements(By.cssSelector(".ant-pagination-item-active"));
        return active.isEmpty() ? "" : active.get(0).getText().trim();
    }

    public boolean hasNextPaginationPage() {
        List<WebElement> next = driver.findElements(By.cssSelector(".ant-pagination-next:not(.ant-pagination-disabled)"));
        return !next.isEmpty();
    }

    public void clickPaginationPage(int pageNum) {
        By pageItem = By.cssSelector(".ant-pagination-item-" + pageNum);
        WebElement item = wait.until(ExpectedConditions.elementToBeClickable(pageItem));
        safeClick(item);
        wait.until(d -> String.valueOf(pageNum).equals(getActivePaginationPage()));
    }

    public void clickNextPaginationPage() {
        String before = getActivePaginationPage();
        WebElement next = wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector(".ant-pagination-next:not(.ant-pagination-disabled)")));
        safeClick(next);
        wait.until(d -> !before.equals(getActivePaginationPage()));
    }

    // ==================== Selection & Status Targeting ====================

    public void selectWriteOffRowByIndex(int rowIndex) {
        List<WebElement> rows = wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(DATA_ROWS));
        WebElement cb = rows.get(rowIndex).findElement(By.cssSelector("input[type='checkbox']"));
        scrollCenter(cb);
        if (!cb.isSelected()) {
            execJsClick(cb);
        }
    }

    public boolean isWriteOffRowCheckboxSelected(int rowIndex) {
        List<WebElement> rows = driver.findElements(DATA_ROWS);
        if (rowIndex >= rows.size()) {
            return false;
        }
        return rows.get(rowIndex).findElement(By.cssSelector("input[type='checkbox']")).isSelected();
    }

    public boolean isWriteOffRowCheckboxDisabled(int rowIndex) {
        List<WebElement> rows = driver.findElements(DATA_ROWS);
        if (rowIndex >= rows.size()) {
            return false;
        }
        return !rows.get(rowIndex).findElement(By.cssSelector("input[type='checkbox']")).isEnabled();
    }

    public int getSelectedWriteOffRowCount() {
        int count = 0;
        for (WebElement cb : driver.findElements(By.cssSelector(".ant-table-tbody tr.ant-table-row input[type='checkbox']"))) {
            if (cb.isSelected()) {
                count++;
            }
        }
        return count;
    }

    /**
     * Scans pagination pages for the first row matching the target status (case-insensitive).
     * Returns [rowIndexOnCurrentPage, claimId, cpt, status] or null if not found.
     */
    public String[] findRowByStatusAcrossPages(String targetStatus, int maxPages) {
        int pagesChecked = 0;
        while (pagesChecked++ < maxPages) {
            List<List<String>> rows = getWriteOffRows();
            for (int i = 0; i < rows.size(); i++) {
                List<String> r = rows.get(i);
                String status = r.get(r.size() - 1).trim();
                if (status.equalsIgnoreCase(targetStatus)) {
                    return new String[] { String.valueOf(i), r.get(1), r.get(2), status };
                }
            }
            if (!hasNextPaginationPage()) {
                break;
            }
            clickNextPaginationPage();
        }
        return null;
    }

    // ==================== Write-Off Reason & Apply Actions ====================

    public void enterWriteOffComments(String comment) {
        WebElement ta = wait.until(ExpectedConditions.presenceOfElementLocated(COMMENTS_TEXTAREA));
        js().executeScript("window.scrollTo(0, document.body.scrollHeight);");
        scrollCenter(ta);
        wait.until(ExpectedConditions.visibilityOf(ta));
        safeClick(ta);
        js().executeScript("arguments[0].focus();", ta);
        ta.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        if (comment != null && !comment.isEmpty()) {
            ta.sendKeys(comment);
        }
    }

    public String getWriteOffCommentsValue() {
        String v = wait.until(ExpectedConditions.presenceOfElementLocated(COMMENTS_TEXTAREA)).getDomProperty("value");
        return v == null ? "" : v;
    }

    public int getWriteOffCommentsMaxLength() {
        String attr = wait.until(ExpectedConditions.presenceOfElementLocated(COMMENTS_TEXTAREA)).getAttribute("maxlength");
        if (attr == null || attr.isBlank()) {
            return -1;
        }
        try {
            return Integer.parseInt(attr.trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    public void clickApplyWriteOff() {
        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(APPLY_WRITEOFF_BTN));
        safeClick(btn);
    }

    /**
     * Installs an XHR send counter on /writeoff/save, clicks Apply Write-Off twice rapidly,
     * and returns how many POST /writeoff/save requests actually fired.
     */
    public int doubleClickApplyWriteOffAndCountRequests() {
        js().executeScript(
                "window.__woSaveCount = 0;"
                        + "window.__woSaveDone = false;"
                        + "if (!window.__woSaveCountHooked) {"
                        + "  window.__woSaveCountHooked = true;"
                        + "  const oo = XMLHttpRequest.prototype.open, os = XMLHttpRequest.prototype.send;"
                        + "  XMLHttpRequest.prototype.open = function(m, u) { this.__u = u; return oo.apply(this, arguments); };"
                        + "  XMLHttpRequest.prototype.send = function() {"
                        + "    if (this.__u && this.__u.includes('/writeoff/save')) {"
                        + "      window.__woSaveCount++;"
                        + "      this.addEventListener('loadend', () => { window.__woSaveDone = true; });"
                        + "    }"
                        + "    return os.apply(this, arguments);"
                        + "  };"
                        + "}");
        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(APPLY_WRITEOFF_BTN));
        scrollCenter(btn);
        execJsClick(btn);
        execJsClick(btn);
        try {
            wait.until(d -> Boolean.TRUE.equals(js().executeScript("return window.__woSaveDone === true;")));
        } catch (Exception ignored) {
            // Checked via feedback below
        }
        Object cnt = js().executeScript("return window.__woSaveCount || 0;");
        return cnt instanceof Number ? ((Number) cnt).intValue() : 0;
    }

    /**
     * Simulates a server 500 failure on POST /writeoff/save in-browser without modifying backend data.
     */
    public void simulateServerFailureOnWriteOffSave() {
        js().executeScript(
                "if (!window.__origXhrOpenForFail) {"
                        + "  window.__origXhrOpenForFail = XMLHttpRequest.prototype.open;"
                        + "  window.__origXhrSendForFail = XMLHttpRequest.prototype.send;"
                        + "}"
                        + "XMLHttpRequest.prototype.open = function(m, u) {"
                        + "  this.__failMock = (u && String(u).includes('/writeoff/save'));"
                        + "  return window.__origXhrOpenForFail.apply(this, arguments);"
                        + "};"
                        + "XMLHttpRequest.prototype.send = function() {"
                        + "  if (this.__failMock) {"
                        + "    const xhr = this;"
                        + "    setTimeout(() => {"
                        + "      Object.defineProperty(xhr, 'readyState', { value: 4, configurable: true });"
                        + "      Object.defineProperty(xhr, 'status', { value: 500, configurable: true });"
                        + "      Object.defineProperty(xhr, 'responseText', { value: JSON.stringify({ success: false, message: 'Simulated server failure during write-off submission' }), configurable: true });"
                        + "      Object.defineProperty(xhr, 'response', { value: xhr.responseText, configurable: true });"
                        + "      if (typeof xhr.onreadystatechange === 'function') xhr.onreadystatechange();"
                        + "      if (typeof xhr.onload === 'function') xhr.onload();"
                        + "      if (typeof xhr.onloadend === 'function') xhr.onloadend();"
                        + "    }, 100);"
                        + "    return;"
                        + "  }"
                        + "  return window.__origXhrSendForFail.apply(this, arguments);"
                        + "};");
    }

    public String getVisibleFeedbackMessages() {
        StringBuilder sb = new StringBuilder();
        for (WebElement el : driver.findElements(TOAST_OR_ALERT)) {
            String t = el.getText().trim();
            if (!t.isEmpty() && !t.toLowerCase(Locale.ROOT).contains("welcome back")) {
                sb.append(t).append(" | ");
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
            new WebDriverWait(driver, Duration.ofSeconds(12)).until(d ->
                    !getVisibleFeedbackMessages().isEmpty() || !getInlineValidationErrors().isEmpty());
        } catch (Exception ignored) {
            // Checked by caller
        }
        waitForSpinnersGone(wait);
        String msg = getVisibleFeedbackMessages();
        List<String> errs = getInlineValidationErrors();
        if (!errs.isEmpty()) {
            msg = (msg + " INLINE: " + String.join("; ", errs)).trim();
        }
        return msg;
    }

    public boolean didWriteOffSucceed(String outcome) {
        String lower = outcome == null ? "" : outcome.toLowerCase(Locale.ROOT);
        return lower.contains("write-off successfully applied") || lower.contains("successfully applied");
    }

    public boolean verifySmoothScrollAndLowerControlsAccessible() {
        WebElement applyBtn = wait.until(ExpectedConditions.presenceOfElementLocated(APPLY_WRITEOFF_BTN));
        WebElement comments = wait.until(ExpectedConditions.presenceOfElementLocated(COMMENTS_TEXTAREA));
        js().executeScript("window.scrollTo({ top: document.body.scrollHeight, behavior: 'instant' });");
        scrollCenter(applyBtn);
        boolean lowerReady = applyBtn.isDisplayed() && applyBtn.isEnabled() && comments.isDisplayed() && comments.isEnabled();
        js().executeScript("window.scrollTo({ top: 0, behavior: 'instant' });");
        WebElement submitBtn = wait.until(ExpectedConditions.visibilityOfElementLocated(SUBMIT_BTN));
        boolean upperReady = submitBtn.isDisplayed() && submitBtn.isEnabled();
        return lowerReady && upperReady;
    }
}
