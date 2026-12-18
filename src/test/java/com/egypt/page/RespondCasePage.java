package com.egypt.page;

import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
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
 * Page Object Model for Case Mgt -&gt; Respond Case ({@code /ehb-QA/pending/case-response/search}),
 * Search Pending Result, Respond to Pending Item ({@code /ehb-QA/pending/response/create/{id}}),
 * and Resolved Report ({@code /ehb-QA/pending/resolved-report}).
 * Uses verified {@link By} ID/CSS locators, explicit {@link WebDriverWait} (via {@link UiSync}),
 * zero {@code Thread.sleep()}, and HIPAA-safe helpers.
 */
public class RespondCasePage extends BaseClass {

    // ---------- Navigation ----------
    private static final By CASE_MGT_MENU = By.xpath(
            "//span[contains(@class,'sidebar-label') and contains(normalize-space(),'Case Mgt')]");
    private static final By RESPOND_CASE_LINK = By.cssSelector("a.submenu-item[href*='/pending/case-response/search']");
    private static final By RESOLVED_REPORT_LINK = By.cssSelector("a.submenu-item[href*='/pending/resolved-report']");

    // ---------- Search Form ----------
    private static final By PAGE_TITLE = By.cssSelector("h2.scr-title");
    private static final By START_DATE_INPUT = By.xpath(
            "//label[contains(normalize-space(),'Start Date')]/following::input[@placeholder='MM/DD/YYYY'][1]");
    private static final By END_DATE_INPUT = By.xpath(
            "//label[contains(normalize-space(),'End Date')]/following::input[@placeholder='MM/DD/YYYY'][1]");
    private static final By MODIFY_DATE_RADIO = By.cssSelector("input.ant-radio-input[value='1']");
    private static final By CREATE_DATE_RADIO = By.cssSelector("input.ant-radio-input[value='2']");

    // ---------- Results Page ----------
    private static final By SECTION_TITLES = By.cssSelector("h4.scr-section-title");
    private static final By MATCHING_SEARCH_INPUT = By.cssSelector("input[placeholder*='Search matching cases']");
    private static final By FULL_LIST_SEARCH_INPUT = By.cssSelector("input[placeholder*='Search full list']");
    private static final By TABLE_WRAPPERS = By.cssSelector(".ant-table-wrapper");

    // ---------- Detail Page (/pending/response/create/{id}) ----------
    private static final By DETAIL_HEADING = By.xpath("//h2[contains(normalize-space(),'Respond to Pending Item')]");
    public static final By LOCATION_SELECT = By.xpath("//input[@id='loid']/ancestor::div[contains(@class,'ant-select')][1]");
    public static final By PENDING_TYPE_SELECT = By.xpath("//input[@id='ptype']/ancestor::div[contains(@class,'ant-select')][1]");
    public static final By FILE_REF_INPUT = By.id("fileref");
    public static final By NEED_TL_CHECKBOX = By.id("needTL");
    public static final By CLARIFICATION_TEXTAREA = By.id("clarification");
    public static final By HISTORY_TEXTAREA = By.id("history");

    // ---------- Resolved Report (/pending/resolved-report) ----------
    public static final By RR_CASE_ID_INPUT = By.id("pendid");
    public static final By RR_START_DATE_INPUT = By.id("startDate");
    public static final By RR_END_DATE_INPUT = By.id("endDate");

    // ---------- Modals & Feedback ----------
    private static final By OPEN_MODAL = By.cssSelector(".ant-modal-wrap:not([style*='display: none']) .ant-modal-content");
    private static final By MODAL_FILE_INPUT = By.cssSelector(".ant-modal-wrap:not([style*='display: none']) input[type='file']");
    private static final By FIELD_ERRORS = By.cssSelector(".ant-form-item-explain-error");
    private static final By TOASTS = By.cssSelector(".ant-message-notice-content, .ant-notification-notice, .ant-alert-error");

    private final WebDriver driver;
    private final WebDriverWait wait;
    private final JavascriptExecutor js;

    public RespondCasePage(WebDriver driver) {
        if (driver == null) {
            throw new IllegalArgumentException("WebDriver is null.");
        }
        this.driver = driver;
        this.wait = new WebDriverWait(driver, UiSync.timeout());
        this.js = (JavascriptExecutor) driver;
    }

    // =========================================================================
    // Navigation
    // =========================================================================

    public void openFromCaseMgtMenu() {
        List<WebElement> menus = driver.findElements(CASE_MGT_MENU);
        if (!menus.isEmpty() && menus.get(0).isDisplayed()) {
            List<WebElement> links = driver.findElements(RESPOND_CASE_LINK);
            if (links.isEmpty() || !links.get(0).isDisplayed()) {
                clickWithScript(menus.get(0));
            }
            WebElement link = wait.until(ExpectedConditions.presenceOfElementLocated(RESPOND_CASE_LINK));
            clickWithScript(link);
        } else {
            String base = ConfigReader.get("app.url").replaceAll("/+$", "");
            driver.get(base + "/pending/case-response/search");
        }
        waitForSearchForm();
    }

    public void openResolvedReport() {
        String base = ConfigReader.get("app.url").replaceAll("/+$", "");
        driver.get(base + "/pending/resolved-report");
        wait.until(ExpectedConditions.visibilityOfElementLocated(RR_CASE_ID_INPUT));
        UiSync.waitForBusyIndicatorsToClear(driver);
        UiSync.pace();
    }

    public void waitForSearchForm() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(PAGE_TITLE));
        wait.until(ExpectedConditions.visibilityOfElementLocated(START_DATE_INPUT));
        UiSync.waitForBusyIndicatorsToClear(driver);
        UiSync.pace();
    }

    public boolean isSearchFormDisplayed() {
        return !driver.findElements(PAGE_TITLE).isEmpty()
                && driver.findElement(PAGE_TITLE).getText().trim().equalsIgnoreCase("Respond Cases")
                && !driver.findElements(START_DATE_INPUT).isEmpty()
                && !driver.findElements(END_DATE_INPUT).isEmpty();
    }

    public boolean isResultsPageDisplayed() {
        return !driver.findElements(PAGE_TITLE).isEmpty()
                && driver.findElement(PAGE_TITLE).getText().trim().equalsIgnoreCase("Search Pending Result");
    }

    public boolean isDetailPageDisplayed() {
        return !driver.findElements(DETAIL_HEADING).isEmpty()
                && driver.findElement(DETAIL_HEADING).isDisplayed();
    }

    public String getPageTitle() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(PAGE_TITLE)).getText().trim();
    }

    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }

    // =========================================================================
    // Search Form Actions
    // =========================================================================

    public String getStartDate() {
        return getInputValue(START_DATE_INPUT);
    }

    public String getEndDate() {
        return getInputValue(END_DATE_INPUT);
    }

    public void setStartDate(String mmddyyyy) {
        typeDateInput(START_DATE_INPUT, mmddyyyy);
    }

    public void setEndDate(String mmddyyyy) {
        typeDateInput(END_DATE_INPUT, mmddyyyy);
    }

    public boolean isStartDateReadOnly() {
        return Boolean.TRUE.equals(js.executeScript("return !!arguments[0].readOnly;",
                wait.until(ExpectedConditions.presenceOfElementLocated(START_DATE_INPUT))));
    }

    public boolean isModifyDateSelected() {
        return wait.until(ExpectedConditions.presenceOfElementLocated(MODIFY_DATE_RADIO)).isSelected();
    }

    public boolean isCreateDateSelected() {
        return wait.until(ExpectedConditions.presenceOfElementLocated(CREATE_DATE_RADIO)).isSelected();
    }

    public boolean isCreateDateVisible() {
        return !driver.findElements(CREATE_DATE_RADIO).isEmpty();
    }

    public void selectModifyDate() {
        clickWithScript(wait.until(ExpectedConditions.presenceOfElementLocated(MODIFY_DATE_RADIO)));
        wait.until(d -> isModifyDateSelected());
        UiSync.pace();
    }

    public void selectCreateDate() {
        clickWithScript(wait.until(ExpectedConditions.presenceOfElementLocated(CREATE_DATE_RADIO)));
        wait.until(d -> isCreateDateSelected());
        UiSync.pace();
    }

    public void clickSearchSubmit() {
        WebElement btn = wait.until(ExpectedConditions.presenceOfElementLocated(buttonByText("Submit")));
        clickWithScript(btn);
        UiSync.waitForBusyIndicatorsToClear(driver);
        // Wait briefly for either results heading, inline error, or toast
        try {
            new WebDriverWait(driver, Duration.ofSeconds(10))
                    .ignoring(StaleElementReferenceException.class)
                    .until(d -> isResultsPageDisplayed() || !getFieldErrors().isEmpty() || !getVisibleMessages().isEmpty());
        } catch (TimeoutException ignored) {
            // Handled by caller assertions
        }
        UiSync.waitForBusyIndicatorsToClear(driver);
        UiSync.pace();
    }

    public boolean isSearchSubmitEnabled() {
        List<WebElement> btns = driver.findElements(buttonByText("Submit"));
        return !btns.isEmpty() && btns.get(0).isEnabled();
    }

    public void clickSearchCancel() {
        clickWithScript(wait.until(ExpectedConditions.presenceOfElementLocated(buttonByText("Cancel"))));
        UiSync.waitForBusyIndicatorsToClear(driver);
        UiSync.pace();
    }

    public void submitDateSearch(String startDate, String endDate, boolean createDate) {
        if (!isSearchFormDisplayed()) {
            openFromCaseMgtMenu();
        }
        setStartDate(startDate);
        setEndDate(endDate);
        if (createDate) {
            selectCreateDate();
        } else {
            selectModifyDate();
        }
        clickSearchSubmit();
        if (isResultsPageDisplayed()) {
            waitForResultsTablesLoaded();
        }
    }

    public void waitForResultsTablesLoaded() {
        wait.until(ExpectedConditions.numberOfElementsToBeMoreThan(TABLE_WRAPPERS, 1));
        UiSync.waitForBusyIndicatorsToClear(driver);
        wait.until(d -> d.findElements(By.cssSelector(".ant-table-wrapper .ant-spin-spinning")).isEmpty());
    }

    public void clickModifySearch() {
        clickWithScript(wait.until(ExpectedConditions.presenceOfElementLocated(buttonByText("Modify Search"))));
        waitForSearchForm();
    }

    // =========================================================================
    // Results Page Inspection (tableIndex: 0 = Matching Cases, 1 = Full List)
    // =========================================================================

    public List<String> getSectionTitles() {
        List<String> titles = new ArrayList<>();
        for (WebElement el : driver.findElements(SECTION_TITLES)) {
            titles.add(el.getText().trim());
        }
        return titles;
    }

    public String getActiveFilterText() {
        Object res = js.executeScript(
                "const el = Array.from(document.querySelectorAll('div,span,p'))"
                        + ".find(e => !e.closest('.config-panel') && (e.innerText||'').includes('Active Filter')"
                        + " && e.innerText.trim().length < 220);"
                        + "return el ? el.innerText.replace(/\\s+/g,' ').trim() : '';");
        return res == null ? "" : res.toString();
    }

    public List<String> getTableHeaders(int tableIndex) {
        WebElement wrapper = getTableWrapper(tableIndex);
        List<String> headers = new ArrayList<>();
        for (WebElement th : wrapper.findElements(By.cssSelector("thead th"))) {
            String t = th.getText().trim().replaceAll("\\s+", " ");
            if (!t.isEmpty()) {
                headers.add(t.toUpperCase(Locale.ROOT));
            }
        }
        return headers;
    }

    public int getTableRowCount(int tableIndex) {
        WebElement wrapper = getTableWrapper(tableIndex);
        return wrapper.findElements(By.cssSelector("tbody tr.ant-table-row")).size();
    }

    public boolean isTableEmpty(int tableIndex) {
        return getTableRowCount(tableIndex) == 0;
    }

    public Map<String, Integer> getHeaderIndexMap(int tableIndex) {
        Map<String, Integer> map = new LinkedHashMap<>();
        List<String> headers = getTableHeaders(tableIndex);
        for (int i = 0; i < headers.size(); i++) {
            map.put(headers.get(i), i);
        }
        return map;
    }

    public List<String> getTableCaseIds(int tableIndex) {
        for (int attempt = 0; attempt < 2; attempt++) {
            try {
                int colIdx = getHeaderIndexMap(tableIndex).getOrDefault("CASE ID", 0);
                WebElement wrapper = getTableWrapper(tableIndex);
                List<WebElement> cells = wrapper.findElements(
                        By.cssSelector("tbody tr.ant-table-row td:nth-child(" + (colIdx + 1) + ")"));
                List<String> ids = new ArrayList<>(cells.size());
                for (WebElement td : cells) {
                    ids.add(td.getText().trim());
                }
                return ids;
            } catch (StaleElementReferenceException e) {
                if (attempt == 1) {
                    throw e;
                }
            }
        }
        return new ArrayList<>();
    }

    public List<String> getTableColumnValuesByHeader(int tableIndex, String headerName, int fallbackIndex) {
        int colIdx = getHeaderIndexMap(tableIndex).getOrDefault(headerName.toUpperCase(Locale.ROOT), fallbackIndex);
        WebElement wrapper = getTableWrapper(tableIndex);
        List<WebElement> cells = wrapper.findElements(
                By.cssSelector("tbody tr.ant-table-row td:nth-child(" + (colIdx + 1) + ")"));
        List<String> vals = new ArrayList<>(cells.size());
        for (WebElement td : cells) {
            vals.add(td.getText().trim());
        }
        return vals;
    }

    public List<String> getTableColumnValues(int tableIndex, int colIndex) {
        WebElement wrapper = getTableWrapper(tableIndex);
        List<WebElement> cells = wrapper.findElements(
                By.cssSelector("tbody tr.ant-table-row td:nth-child(" + (colIndex + 1) + ")"));
        List<String> vals = new ArrayList<>(cells.size());
        for (WebElement td : cells) {
            vals.add(td.getText().trim());
        }
        return vals;
    }

    public Map<String, String> getRowData(int tableIndex, int rowIndex) {
        Map<String, Integer> hdr = getHeaderIndexMap(tableIndex);
        WebElement wrapper = getTableWrapper(tableIndex);
        List<WebElement> rows = wrapper.findElements(By.cssSelector("tbody tr.ant-table-row"));
        if (rows.size() <= rowIndex) {
            return null;
        }
        List<WebElement> tds = rows.get(rowIndex).findElements(By.tagName("td"));
        Map<String, String> m = new LinkedHashMap<>();
        m.put("caseId", cellText(tds, hdr.getOrDefault("CASE ID", 0)));
        m.put("patientName", cellText(tds, hdr.getOrDefault("PATIENT NAME", 1)));
        m.put("location", cellText(tds, hdr.getOrDefault("LOCATION", 2)));
        m.put("dos", cellText(tds, hdr.getOrDefault("DOS", 3)));
        m.put("cDate", cellText(tds, hdr.getOrDefault("C.DATE", 4)));
        m.put("query", cellText(tds, hdr.getOrDefault("QUERY", 5)));
        m.put("answer", cellText(tds, hdr.getOrDefault("ANSWER", 6)));
        m.put("status", cellText(tds, hdr.getOrDefault("STATUS", 7)));
        return m;
    }

    private String cellText(List<WebElement> tds, int index) {
        return (index >= 0 && index < tds.size()) ? tds.get(index).getText().trim() : "";
    }

    public void filterTable(int tableIndex, String query) {
        By locator = tableIndex == 0 ? MATCHING_SEARCH_INPUT : FULL_LIST_SEARCH_INPUT;
        List<String> beforeIds = getTableCaseIds(tableIndex);
        WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
        scrollToCenter(el);
        el.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        if (query != null && !query.isEmpty()) {
            el.sendKeys(query);
        }
        try {
            new WebDriverWait(driver, Duration.ofSeconds(4))
                    .ignoring(StaleElementReferenceException.class)
                    .until(d -> !getTableCaseIds(tableIndex).equals(beforeIds));
        } catch (TimeoutException ignored) {
            // Query may legitimately match the exact same set of visible rows
        }
        UiSync.waitForBusyIndicatorsToClear(driver);
        UiSync.pace();
    }

    public String getColumnAriaSort(int tableIndex, String columnLabelContains) {
        WebElement wrapper = getTableWrapper(tableIndex);
        String needle = columnLabelContains.toLowerCase(Locale.ROOT);
        for (WebElement th : wrapper.findElements(By.cssSelector("thead th"))) {
            String aria = th.getAttribute("aria-label");
            String txt = th.getText();
            if ((aria != null && aria.toLowerCase(Locale.ROOT).contains(needle))
                    || (txt != null && txt.toLowerCase(Locale.ROOT).contains(needle))) {
                String sort = th.getAttribute("aria-sort");
                return sort == null ? "" : sort.trim().toLowerCase(Locale.ROOT);
            }
        }
        return "";
    }

    public void clickColumnSort(int tableIndex, String columnLabelContains) {
        WebElement wrapper = getTableWrapper(tableIndex);
        String needle = columnLabelContains.toLowerCase(Locale.ROOT);
        for (WebElement th : wrapper.findElements(By.cssSelector("thead th"))) {
            String aria = th.getAttribute("aria-label");
            String txt = th.getText();
            if ((aria != null && aria.toLowerCase(Locale.ROOT).contains(needle))
                    || (txt != null && txt.toLowerCase(Locale.ROOT).contains(needle))) {
                scrollToCenter(th);
                clickWithScript(th);
                UiSync.waitForBusyIndicatorsToClear(driver);
                UiSync.pace();
                return;
            }
        }
        throw new IllegalStateException("Sortable column not found: " + columnLabelContains);
    }

    public String getTablePaginationText(int tableIndex) {
        WebElement wrapper = getTableWrapper(tableIndex);
        List<WebElement> pag = wrapper.findElements(By.cssSelector(".ant-pagination-total-text"));
        return pag.isEmpty() ? "" : pag.get(0).getText().trim();
    }

    public int getTableLastPage(int tableIndex) {
        WebElement wrapper = getTableWrapper(tableIndex);
        int max = 1;
        for (WebElement item : wrapper.findElements(By.cssSelector(".ant-pagination-item"))) {
            try {
                int n = Integer.parseInt(item.getText().trim());
                if (n > max) {
                    max = n;
                }
            } catch (NumberFormatException ignored) {
                // ignore ellipsis
            }
        }
        return max;
    }

    public int getTableActivePage(int tableIndex) {
        WebElement wrapper = getTableWrapper(tableIndex);
        List<WebElement> active = wrapper.findElements(By.cssSelector(".ant-pagination-item-active"));
        if (active.isEmpty()) {
            return 1;
        }
        try {
            return Integer.parseInt(active.get(0).getText().trim());
        } catch (NumberFormatException e) {
            return 1;
        }
    }

    public boolean isPaginationPrevDisabled(int tableIndex) {
        WebElement wrapper = getTableWrapper(tableIndex);
        List<WebElement> btns = wrapper.findElements(By.cssSelector(".ant-pagination-prev button"));
        return btns.isEmpty() || !btns.get(0).isEnabled();
    }

    public boolean isPaginationNextDisabled(int tableIndex) {
        WebElement wrapper = getTableWrapper(tableIndex);
        List<WebElement> btns = wrapper.findElements(By.cssSelector(".ant-pagination-next button"));
        return btns.isEmpty() || !btns.get(0).isEnabled();
    }

    public void goToTableNextPage(int tableIndex) {
        int before = getTableActivePage(tableIndex);
        WebElement btn = getTableWrapper(tableIndex).findElement(By.cssSelector(".ant-pagination-next button"));
        clickWithScript(btn);
        wait.until(d -> getTableActivePage(tableIndex) != before);
        UiSync.waitForBusyIndicatorsToClear(driver);
        UiSync.pace();
    }

    public void goToTablePrevPage(int tableIndex) {
        int before = getTableActivePage(tableIndex);
        WebElement btn = getTableWrapper(tableIndex).findElement(By.cssSelector(".ant-pagination-prev button"));
        clickWithScript(btn);
        wait.until(d -> getTableActivePage(tableIndex) != before);
        UiSync.waitForBusyIndicatorsToClear(driver);
        UiSync.pace();
    }

    public void goToTablePage(int tableIndex, int pageNum) {
        if (getTableActivePage(tableIndex) == pageNum) {
            return;
        }
        WebElement item = getTableWrapper(tableIndex).findElement(By.cssSelector(".ant-pagination-item-" + pageNum));
        clickWithScript(item);
        wait.until(d -> getTableActivePage(tableIndex) == pageNum);
        UiSync.waitForBusyIndicatorsToClear(driver);
        UiSync.pace();
    }

    public String openFirstCaseFromTable(int tableIndex) {
        WebElement wrapper = getTableWrapper(tableIndex);
        WebElement link = wrapper.findElement(By.cssSelector("tbody tr.ant-table-row span.scr-case-link"));
        String caseId = link.getText().trim();
        scrollToCenter(link);
        clickWithScript(link);
        wait.until(ExpectedConditions.visibilityOfElementLocated(DETAIL_HEADING));
        UiSync.waitForBusyIndicatorsToClear(driver);
        UiSync.pace();
        return caseId;
    }

    public void openCaseByIdFromTable(int tableIndex, String caseId) {
        filterTable(tableIndex, caseId);
        WebElement wrapper = getTableWrapper(tableIndex);
        WebElement link = wrapper.findElement(By.xpath(
                ".//tbody//tr[contains(@class,'ant-table-row')]//span[contains(@class,'scr-case-link') and normalize-space()='" + caseId + "']"));
        scrollToCenter(link);
        clickWithScript(link);
        wait.until(ExpectedConditions.visibilityOfElementLocated(DETAIL_HEADING));
        UiSync.waitForBusyIndicatorsToClear(driver);
        UiSync.pace();
    }

    public String clickCloseOnFirstRow(int tableIndex) {
        WebElement wrapper = getTableWrapper(tableIndex);
        WebElement row = wrapper.findElement(By.cssSelector("tbody tr.ant-table-row"));
        String caseId = row.findElement(By.tagName("td")).getText().trim();
        WebElement closeBtn = row.findElement(By.xpath(".//button[contains(normalize-space(),'Close')]"));
        scrollToCenter(closeBtn);
        clickWithScript(closeBtn);
        wait.until(ExpectedConditions.visibilityOfElementLocated(OPEN_MODAL));
        UiSync.pace();
        return caseId;
    }

    // =========================================================================
    // Detail Page Actions
    // =========================================================================

    public String getDetailHeadingText() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(DETAIL_HEADING)).getText().trim();
    }

    public String getDetailBodyText() {
        Object res = js.executeScript("return document.body.innerText;");
        return res == null ? "" : res.toString();
    }

    /**
     * Reads the value directly associated with the "Case Status" label in the detail header
     * (never scanning sidebar text like "Open Report").
     */
    public String getDetailCaseStatus() {
        Object res = js.executeScript(
                "const nodes = Array.from(document.querySelectorAll('div,span,label,p,th,td'))"
                        + ".filter(e => !e.closest('.config-panel') && e.children.length === 0"
                        + " && (e.innerText || '').trim().toLowerCase() === 'case status');"
                        + "for (const n of nodes) {"
                        + "  if (n.nextElementSibling && n.nextElementSibling.innerText.trim()) return n.nextElementSibling.innerText.trim();"
                        + "  const p = n.parentElement;"
                        + "  if (p) {"
                        + "    const txt = p.innerText.replace(/Case Status/i, '').trim();"
                        + "    if (txt) return txt.split('\\n')[0].trim();"
                        + "  }"
                        + "}"
                        + "return '';");
        return res == null ? "" : res.toString().trim();
    }

    /**
     * Reads the text directly inside the "Attached Files" form section.
     */
    public String getAttachedFilesSectionText() {
        Object res = js.executeScript(
                "const lbl = Array.from(document.querySelectorAll('label'))"
                        + ".find(l => (l.innerText || '').trim().toLowerCase() === 'attached files');"
                        + "if (!lbl) return '';"
                        + "const item = lbl.closest('.ant-form-item') || lbl.parentElement;"
                        + "return item ? item.innerText.replace(/\\s+/g,' ').trim() : '';");
        return res == null ? "" : res.toString();
    }

    public String getDetailLocationText() {
        return wait.until(ExpectedConditions.presenceOfElementLocated(LOCATION_SELECT)).getText().trim();
    }

    public String getDetailPendingTypeText() {
        return wait.until(ExpectedConditions.presenceOfElementLocated(PENDING_TYPE_SELECT)).getText().trim();
    }

    public String getHistoryText() {
        return getInputValue(HISTORY_TEXTAREA);
    }

    public void setClarification(String text) {
        WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(CLARIFICATION_TEXTAREA));
        scrollToCenter(el);
        el.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        if (text != null && !text.isEmpty()) {
            el.sendKeys(text);
        }
        UiSync.pace();
    }

    public String getClarification() {
        return getInputValue(CLARIFICATION_TEXTAREA);
    }

    public void setFileRef(String text) {
        WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(FILE_REF_INPUT));
        scrollToCenter(el);
        el.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        if (text != null && !text.isEmpty()) {
            el.sendKeys(text);
        }
        UiSync.pace();
    }

    public String getFileRef() {
        return getInputValue(FILE_REF_INPUT);
    }

    public boolean isNeedTlSelected() {
        return wait.until(ExpectedConditions.presenceOfElementLocated(NEED_TL_CHECKBOX)).isSelected();
    }

    public boolean isNeedTlEnabled() {
        return wait.until(ExpectedConditions.presenceOfElementLocated(NEED_TL_CHECKBOX)).isEnabled();
    }

    public void toggleNeedTl() {
        clickWithScript(wait.until(ExpectedConditions.presenceOfElementLocated(NEED_TL_CHECKBOX)));
        UiSync.pace();
    }

    public void clickDetailSubmit() {
        clickWithScript(wait.until(ExpectedConditions.presenceOfElementLocated(buttonByText("Submit"))));
        try {
            new WebDriverWait(driver, Duration.ofSeconds(5)).until(d ->
                    isModalOpen() || !getFieldErrors().isEmpty() || !getVisibleMessages().isEmpty());
        } catch (TimeoutException ignored) {
            // Checked by caller
        }
        UiSync.pace();
    }

    public void clickDetailCancel() {
        clickWithScript(wait.until(ExpectedConditions.presenceOfElementLocated(buttonByText("Cancel"))));
        UiSync.waitForBusyIndicatorsToClear(driver);
        UiSync.pace();
    }

    public void clickDetailBack() {
        clickWithScript(wait.until(ExpectedConditions.presenceOfElementLocated(buttonByText("Back"))));
        UiSync.waitForBusyIndicatorsToClear(driver);
        UiSync.pace();
    }

    public void clickDetailAttach() {
        clickWithScript(wait.until(ExpectedConditions.presenceOfElementLocated(buttonByText("Attach"))));
        try {
            new WebDriverWait(driver, Duration.ofSeconds(5)).until(d -> isModalOpen());
        } catch (TimeoutException ignored) {
            // Native picker or inline flow
        }
        UiSync.pace();
    }

    // =========================================================================
    // Modal & Resolved Report Helpers
    // =========================================================================

    public boolean isModalOpen() {
        return !driver.findElements(OPEN_MODAL).isEmpty() && driver.findElement(OPEN_MODAL).isDisplayed();
    }

    public String getModalText() {
        return isModalOpen() ? driver.findElement(OPEN_MODAL).getText().replaceAll("\\s+", " ").trim() : "";
    }

    public boolean hasModalButton(String text) {
        return !driver.findElements(By.xpath(
                "//div[contains(@class,'ant-modal-wrap') and not(contains(@style,'display: none'))]"
                        + "//button[normalize-space()='" + text + "' or .//span[normalize-space()='" + text + "']]")).isEmpty();
    }

    public void clickModalButton(String text) {
        WebElement btn = wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath(
                "//div[contains(@class,'ant-modal-wrap') and not(contains(@style,'display: none'))]"
                        + "//button[normalize-space()='" + text + "' or .//span[normalize-space()='" + text + "']]")));
        clickWithScript(btn);
        UiSync.waitForBusyIndicatorsToClear(driver);
        UiSync.pace();
    }

    public void dismissModalIfOpen() {
        if (isModalOpen()) {
            if (hasModalButton("Cancel")) {
                clickModalButton("Cancel");
            } else if (hasModalButton("Close")) {
                clickModalButton("Close");
            } else {
                List<WebElement> x = driver.findElements(By.cssSelector(".ant-modal-wrap:not([style*='display: none']) .ant-modal-close"));
                if (!x.isEmpty()) {
                    clickWithScript(x.get(0));
                }
            }
            try {
                new WebDriverWait(driver, Duration.ofSeconds(5)).until(d -> !isModalOpen());
            } catch (TimeoutException ignored) {
                // ignore
            }
        }
    }

    public void searchResolvedReportByCaseId(String caseId, String startDate, String endDate) {
        openResolvedReport();
        typeDateInput(RR_START_DATE_INPUT, startDate);
        typeDateInput(RR_END_DATE_INPUT, endDate);
        WebElement idEl = wait.until(ExpectedConditions.visibilityOfElementLocated(RR_CASE_ID_INPUT));
        idEl.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE, caseId);
        clickWithScript(wait.until(ExpectedConditions.presenceOfElementLocated(buttonByText("HTML FORMAT"))));
        UiSync.waitForBusyIndicatorsToClear(driver);
        UiSync.pace();
    }

    public boolean isFileInputPresentInModal() {
        return !driver.findElements(MODAL_FILE_INPUT).isEmpty();
    }

    // =========================================================================
    // Validation & Low-Level Utilities
    // =========================================================================

    public List<String> getFieldErrors() {
        List<String> errs = new ArrayList<>();
        for (WebElement el : driver.findElements(FIELD_ERRORS)) {
            try {
                if (el.isDisplayed() && !el.getText().isBlank()) {
                    errs.add(el.getText().trim());
                }
            } catch (StaleElementReferenceException ignored) {
                // ignore
            }
        }
        return errs;
    }

    public String getVisibleMessages() {
        List<String> msgs = new ArrayList<>(getFieldErrors());
        for (WebElement el : driver.findElements(TOASTS)) {
            try {
                if (el.isDisplayed() && !el.getText().isBlank()) {
                    msgs.add(el.getText().trim().replaceAll("\\s+", " "));
                }
            } catch (StaleElementReferenceException ignored) {
                // ignore
            }
        }
        return String.join(" | ", msgs);
    }

    public boolean hasButton(String text) {
        return !driver.findElements(buttonByText(text)).isEmpty();
    }

    private WebElement getTableWrapper(int index) {
        List<WebElement> wrappers = wait.until(d -> {
            List<WebElement> found = d.findElements(TABLE_WRAPPERS);
            return found.size() > index ? found : null;
        });
        return wrappers.get(index);
    }

    private void typeDateInput(By locator, String value) {
        WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
        scrollToCenter(el);
        el.click();
        el.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        if (value != null && !value.isEmpty()) {
            el.sendKeys(value);
        }
        el.sendKeys(Keys.ESCAPE);
        el.sendKeys(Keys.TAB);
        UiSync.pace();
    }

    private String getInputValue(By locator) {
        WebElement el = wait.until(ExpectedConditions.presenceOfElementLocated(locator));
        String v = el.getAttribute("value");
        return v == null ? "" : v;
    }

    private void scrollToCenter(WebElement el) {
        js.executeScript("arguments[0].scrollIntoView({block:'center', inline:'center'});", el);
    }

    private void clickWithScript(WebElement el) {
        scrollToCenter(el);
        js.executeScript("arguments[0].click();", el);
    }

    private static By buttonByText(String text) {
        return By.xpath("//button[not(ancestor::*[contains(@class,'config-panel')])"
                + " and (normalize-space()='" + text + "' or .//span[normalize-space()='" + text + "'])]");
    }
}
