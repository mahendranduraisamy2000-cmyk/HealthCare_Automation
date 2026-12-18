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
 * Page Object for Search/Modify -> Billing Details -> Practice ICD10 Code (/codes/icd10/search).
 * Strictly uses By.id and CSS selectors with explicit WebDriverWait + ExpectedConditions (zero Thread.sleep).
 */
public class PracticeIcd10SearchPage extends BaseClass {

    public static final String SEARCH_PATH = "/codes/icd10/search";

    // ---------- Sidebar Navigation (verified live QA DOM) ----------
    private static final By SEARCH_MODIFY_MENU = By.xpath(
            "//span[@class='sidebar-label' and normalize-space()='Search/Modify']");
    private static final By BILLING_DETAILS_NESTED = By.xpath(
            "//div[contains(@class,'submenu-item') and contains(@class,'nested-trigger')]//span[normalize-space()='Billing Details']");
    private static final By PRACTICE_ICD10_LINK = By.cssSelector(
            "a.nested-link[href*='/codes/icd10/search']");

    // ---------- Heading & Search Controls (verified live QA DOM) ----------
    private static final By PAGE_TITLE = By.cssSelector("main h2.themed-title");
    private static final By ICD_CODE_INPUT = By.id("icdcd");
    private static final By DESCRIPTION_TEXTAREA = By.id("des");
    private static final By YEAR_CURRENT_RADIO = By.cssSelector("main input[name='cyear'][value='1']");
    private static final By YEAR_PREVIOUS_RADIO = By.cssSelector("main input[name='cyear'][value='2']");
    private static final By ORDER_BY_INPUT = By.id("orderby");

    // ---------- Action Buttons ----------
    private static final By SEARCH_AGAIN_BTN = By.xpath("//main//button[@type='submit' and normalize-space()='Search Again']");
    private static final By CLEAR_BTN = By.xpath("//main//button[@type='button' and normalize-space()='Clear']");
    private static final By CANCEL_BTN = By.xpath("//main//button[@type='button' and normalize-space()='Cancel']");

    // ---------- Dropdown, Table, Pagination & Feedback ----------
    private static final By OPEN_DROPDOWN = By.cssSelector(".ant-select-dropdown:not(.ant-select-dropdown-hidden)");
    private static final By TABLE_ELEMENT = By.cssSelector("main table");
    private static final By TABLE_HEADERS = By.cssSelector("main table thead th");
    private static final By RESULT_ROWS = By.cssSelector("main table tbody tr.ant-table-row");
    private static final By EMPTY_STATE = By.cssSelector("main .ant-empty, main .ant-empty-description");
    private static final By LOADING_SPINNER = By.cssSelector(".ant-spin-spinning, main button.ant-btn-loading");
    private static final By TOAST_MESSAGES = By.cssSelector(
            ".ant-message-notice-content, .ant-notification-notice-message, .ant-alert-message");
    private static final By PAGINATION_NEXT = By.cssSelector("main .ant-pagination-next");
    private static final By PAGINATION_PREV = By.cssSelector("main .ant-pagination-prev");
    private static final By PAGINATION_ACTIVE = By.cssSelector("main .ant-pagination-item-active");

    private final WebDriver driver;
    private final WebDriverWait wait;

    public PracticeIcd10SearchPage(WebDriver driver) {
        if (driver == null) {
            throw new IllegalArgumentException(
                    "WebDriver is NULL. Initialize driver before creating PracticeIcd10SearchPage.");
        }
        this.driver = driver;
        int timeout = Math.max(15, ConfigReader.getInt("wait.explicit"));
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(timeout));
    }

    // ==================== Internal Helpers ====================

    private JavascriptExecutor js() {
        return (JavascriptExecutor) driver;
    }

    private void scrollCenter(WebElement element) {
        js().executeScript(
                "arguments[0].scrollIntoView({behavior:'instant', block:'center', inline:'nearest'});", element);
    }

    private void safeClick(By locator) {
        WebElement el = wait.until(ExpectedConditions.elementToBeClickable(locator));
        scrollCenter(el);
        try {
            el.click();
        } catch (ElementClickInterceptedException e) {
            js().executeScript("arguments[0].click();", el);
        }
    }

    private void safeType(By locator, String value) {
        for (int attempt = 0; attempt < 3; attempt++) {
            try {
                WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
                scrollCenter(el);
                try {
                    el.click();
                } catch (ElementClickInterceptedException e) {
                    js().executeScript("arguments[0].focus(); arguments[0].click();", el);
                }
                el.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.DELETE);
                if (value != null && !value.isEmpty()) {
                    el.sendKeys(value);
                }
                return;
            } catch (StaleElementReferenceException e) {
                if (attempt == 2) {
                    throw e;
                }
            }
        }
    }

    private WebElement antSelectContainer(By inputLocator) {
        WebElement input = wait.until(ExpectedConditions.presenceOfElementLocated(inputLocator));
        return input.findElement(By.xpath(
                "./ancestor::div[contains(@class,'ant-select-single') or contains(@class,'ant-select-multiple')][1]"));
    }

    private WebElement antSelectSelector(By inputLocator) {
        WebElement input = wait.until(ExpectedConditions.presenceOfElementLocated(inputLocator));
        return input.findElement(By.xpath("./ancestor::div[contains(@class,'ant-select-selector')][1]"));
    }

    private void closeAnyOpenDropdown() {
        if (!driver.findElements(OPEN_DROPDOWN).isEmpty()) {
            try {
                new Actions(driver).sendKeys(Keys.ESCAPE).perform();
            } catch (Exception ignored) {
                // fallback click on heading
            }
            if (!driver.findElements(OPEN_DROPDOWN).isEmpty()) {
                WebElement title = driver.findElements(PAGE_TITLE).stream().findFirst().orElse(null);
                if (title != null) {
                    new Actions(driver).moveToElement(title).click().perform();
                }
            }
            try {
                new WebDriverWait(driver, Duration.ofSeconds(3))
                        .until(ExpectedConditions.invisibilityOfElementLocated(OPEN_DROPDOWN));
            } catch (TimeoutException ignored) {
                // proceed
            }
        }
    }

    private WebElement openDropdownFor(By inputLocator) {
        closeAnyOpenDropdown();
        WebElement selector = antSelectSelector(inputLocator);
        scrollCenter(selector);
        try {
            selector.click();
        } catch (Exception e) {
            js().executeScript("arguments[0].click();", selector);
        }
        return wait.until(d -> {
            List<WebElement> visible = new ArrayList<>();
            for (WebElement dd : d.findElements(OPEN_DROPDOWN)) {
                try {
                    if (dd.isDisplayed()) {
                        visible.add(dd);
                    }
                } catch (StaleElementReferenceException ignored) {
                    // retry
                }
            }
            return visible.isEmpty() ? null : visible.get(visible.size() - 1);
        });
    }

    private void installSearchXhrHook() {
        js().executeScript(
                "window.__icd10SearchSeq = (window.__icd10SearchSeq || 0);"
                        + "window.__icd10SearchDoneSeq = window.__icd10SearchDoneSeq || 0;"
                        + "if (!window.__icd10SearchHooked) {"
                        + "  window.__icd10SearchHooked = true;"
                        + "  const oo = XMLHttpRequest.prototype.open, os = XMLHttpRequest.prototype.send;"
                        + "  XMLHttpRequest.prototype.open = function(m, u) { this.__u = u; return oo.apply(this, arguments); };"
                        + "  XMLHttpRequest.prototype.send = function() {"
                        + "    if (this.__u && (this.__u.includes('icd10') || this.__u.includes('search'))) {"
                        + "      this.addEventListener('loadend', () => { window.__icd10SearchDoneSeq = (window.__icd10SearchDoneSeq || 0) + 1; });"
                        + "    }"
                        + "    return os.apply(this, arguments);"
                        + "  };"
                        + "  const origFetch = window.fetch;"
                        + "  if (origFetch) {"
                        + "    window.fetch = function(url) {"
                        + "      const p = origFetch.apply(this, arguments);"
                        + "      const u = typeof url === 'string' ? url : (url && url.url ? url.url : '');"
                        + "      if (u.includes('icd10') || u.includes('search')) {"
                        + "        p.finally(() => { window.__icd10SearchDoneSeq = (window.__icd10SearchDoneSeq || 0) + 1; });"
                        + "      }"
                        + "      return p;"
                        + "    };"
                        + "  }"
                        + "}");
    }

    private long readSearchDoneSeq() {
        Object val = js().executeScript("return window.__icd10SearchDoneSeq || 0;");
        return val instanceof Number ? ((Number) val).longValue() : 0L;
    }

    private void waitForSpinnersGone() {
        try {
            wait.until(ExpectedConditions.invisibilityOfElementLocated(LOADING_SPINNER));
        } catch (TimeoutException ignored) {
            // proceed
        }
    }

    // ==================== Navigation ====================

    public void navigateViaMenu() {
        safeClick(SEARCH_MODIFY_MENU);
        safeClick(BILLING_DETAILS_NESTED);
        safeClick(PRACTICE_ICD10_LINK);
        waitForPageLoaded();
    }

    public void openDirectly(String baseUrl) {
        goToUrl(baseUrl.replaceAll("/$", "") + SEARCH_PATH);
    }

    public void waitForPageLoaded() {
        wait.until(ExpectedConditions.urlContains(SEARCH_PATH));
        wait.until(ExpectedConditions.visibilityOfElementLocated(PAGE_TITLE));
        wait.until(ExpectedConditions.visibilityOfElementLocated(ICD_CODE_INPUT));
        wait.until(ExpectedConditions.visibilityOfElementLocated(SEARCH_AGAIN_BTN));
        waitForSpinnersGone();
    }

    public boolean isSearchPageDisplayed() {
        return getApplnUrl().contains(SEARCH_PATH)
                && !driver.findElements(PAGE_TITLE).isEmpty()
                && !driver.findElements(ICD_CODE_INPUT).isEmpty()
                && !driver.findElements(SEARCH_AGAIN_BTN).isEmpty();
    }

    public String getPageHeading() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(PAGE_TITLE)).getText().trim();
    }

    // ==================== Filter Actions & Getters ====================

    public void enterIcdCode(String code) {
        safeType(ICD_CODE_INPUT, code);
    }

    public void enterDescription(String description) {
        safeType(DESCRIPTION_TEXTAREA, description);
    }

    public void selectYearRange(String yearRange) {
        By target = "Previous Year".equalsIgnoreCase(yearRange) ? YEAR_PREVIOUS_RADIO : YEAR_CURRENT_RADIO;
        WebElement radio = wait.until(ExpectedConditions.presenceOfElementLocated(target));
        WebElement label = radio.findElement(By.xpath("./ancestor::label[1]"));
        scrollCenter(label);
        try {
            label.click();
        } catch (ElementClickInterceptedException e) {
            js().executeScript("arguments[0].click();", label);
        }
    }

    public List<String> getOrderByOptions() {
        WebElement dropdown = openDropdownFor(ORDER_BY_INPUT);
        List<String> options = new ArrayList<>();
        for (WebElement opt : dropdown.findElements(By.cssSelector(".ant-select-item-option"))) {
            String title = opt.getDomAttribute("title");
            String text = (title != null && !title.trim().isEmpty()) ? title.trim() : opt.getText().trim();
            if (!text.isEmpty() && !options.contains(text)) {
                options.add(text);
            }
        }
        closeAnyOpenDropdown();
        return options;
    }

    public void selectOrderBy(String optionText) {
        WebElement dropdown = openDropdownFor(ORDER_BY_INPUT);
        WebElement option = wait.until(d -> {
            for (WebElement o : dropdown.findElements(By.cssSelector(".ant-select-item-option"))) {
                try {
                    String title = o.getDomAttribute("title");
                    String text = o.getText().trim();
                    if ((title != null && title.trim().equalsIgnoreCase(optionText))
                            || text.equalsIgnoreCase(optionText)) {
                        return o;
                    }
                } catch (StaleElementReferenceException ignored) {
                    return null;
                }
            }
            return null;
        });
        scrollCenter(option);
        try {
            option.click();
        } catch (Exception e) {
            js().executeScript("arguments[0].click();", option);
        }
        closeAnyOpenDropdown();
    }

    public String getIcdCodeValue() {
        String v = wait.until(ExpectedConditions.visibilityOfElementLocated(ICD_CODE_INPUT)).getDomProperty("value");
        return v == null ? "" : v;
    }

    public String getIcdCodePlaceholder() {
        String v = wait.until(ExpectedConditions.visibilityOfElementLocated(ICD_CODE_INPUT)).getDomAttribute("placeholder");
        return v == null ? "" : v;
    }

    public String getDescriptionValue() {
        String v = wait.until(ExpectedConditions.visibilityOfElementLocated(DESCRIPTION_TEXTAREA)).getDomProperty("value");
        return v == null ? "" : v;
    }

    public String getDescriptionPlaceholder() {
        String v = wait.until(ExpectedConditions.visibilityOfElementLocated(DESCRIPTION_TEXTAREA)).getDomAttribute("placeholder");
        return v == null ? "" : v;
    }

    public boolean isCurrentYearSelected() {
        return wait.until(ExpectedConditions.presenceOfElementLocated(YEAR_CURRENT_RADIO)).isSelected();
    }

    public boolean isPreviousYearSelected() {
        return wait.until(ExpectedConditions.presenceOfElementLocated(YEAR_PREVIOUS_RADIO)).isSelected();
    }

    public String getSelectedOrderBy() {
        WebElement container = antSelectContainer(ORDER_BY_INPUT);
        List<WebElement> item = container.findElements(By.cssSelector(".ant-select-selection-item"));
        if (!item.isEmpty()) {
            return item.get(0).getText().trim();
        }
        List<WebElement> ph = container.findElements(By.cssSelector(".ant-select-selection-placeholder"));
        return ph.isEmpty() ? "" : ph.get(0).getText().trim();
    }

    public boolean isSearchAgainButtonVisible() {
        return !driver.findElements(SEARCH_AGAIN_BTN).isEmpty()
                && driver.findElement(SEARCH_AGAIN_BTN).isDisplayed();
    }

    public boolean isClearButtonVisible() {
        return !driver.findElements(CLEAR_BTN).isEmpty()
                && driver.findElement(CLEAR_BTN).isDisplayed();
    }

    public boolean isCancelButtonVisible() {
        return !driver.findElements(CANCEL_BTN).isEmpty()
                && driver.findElement(CANCEL_BTN).isDisplayed();
    }

    public boolean isResultsTableDisplayed() {
        List<WebElement> tables = driver.findElements(TABLE_ELEMENT);
        for (WebElement t : tables) {
            try {
                if (t.isDisplayed()) {
                    return true;
                }
            } catch (StaleElementReferenceException ignored) {
                // ignore
            }
        }
        return false;
    }

    // ==================== Form Actions ====================

    public void clickSearchAgainAndWait() {
        installSearchXhrHook();
        long beforeSeq = readSearchDoneSeq();
        safeClick(SEARCH_AGAIN_BTN);
        try {
            new WebDriverWait(driver, Duration.ofSeconds(15))
                    .until(d -> readSearchDoneSeq() > beforeSeq);
        } catch (TimeoutException ignored) {
            // Fall through to spinner wait
        }
        waitForSpinnersGone();
        // Wait briefly for DOM table paint after XHR settles
        try {
            new WebDriverWait(driver, Duration.ofSeconds(3)).until(d ->
                    !isSpinnerVisible()
                            && (!d.findElements(RESULT_ROWS).isEmpty()
                            || !d.findElements(EMPTY_STATE).isEmpty()
                            || !isResultsTableDisplayed()));
        } catch (TimeoutException ignored) {
            // Proceed
        }
    }

    public void rapidClickSearchAgain(int times) {
        installSearchXhrHook();
        long beforeSeq = readSearchDoneSeq();
        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(SEARCH_AGAIN_BTN));
        scrollCenter(btn);
        for (int i = 0; i < times; i++) {
            try {
                btn.click();
            } catch (Exception e) {
                js().executeScript("arguments[0].click();", btn);
            }
        }
        try {
            new WebDriverWait(driver, Duration.ofSeconds(15))
                    .until(d -> readSearchDoneSeq() > beforeSeq && !isSpinnerVisible());
        } catch (TimeoutException ignored) {
            // Proceed
        }
        waitForSpinnersGone();
    }

    public void clickClear() {
        safeClick(CLEAR_BTN);
        waitForSpinnersGone();
    }

    public void clickCancel() {
        safeClick(CANCEL_BTN);
    }

    // ==================== Table, Pagination & Row Navigation ====================

    public List<String> getTableHeaders() {
        wait.until(ExpectedConditions.presenceOfElementLocated(TABLE_HEADERS));
        List<String> headers = new ArrayList<>();
        for (WebElement th : driver.findElements(TABLE_HEADERS)) {
            String txt = th.getText().trim();
            if (!txt.isEmpty()) {
                headers.add(txt);
            }
        }
        return headers;
    }

    public int getResultRowCount() {
        return driver.findElements(RESULT_ROWS).size();
    }

    public boolean isEmptyOrNoResults() {
        return getResultRowCount() == 0;
    }

    public List<Map<String, String>> getResultRowsAsMaps() {
        List<Map<String, String>> results = new ArrayList<>();
        for (WebElement row : driver.findElements(RESULT_ROWS)) {
            try {
                List<WebElement> cells = row.findElements(By.cssSelector("td.ant-table-cell"));
                if (cells.size() >= 4) {
                    Map<String, String> map = new LinkedHashMap<>();
                    map.put("icdCode", cells.get(0).getText().trim());
                    map.put("description", cells.get(1).getText().trim());
                    map.put("effectiveFrom", cells.get(2).getText().trim());
                    map.put("effectiveTo", cells.get(3).getText().trim());
                    String rowKey = row.getDomAttribute("data-row-key");
                    map.put("rowKey", rowKey == null ? "" : rowKey);
                    results.add(map);
                }
            } catch (StaleElementReferenceException ignored) {
                // retry via caller if needed
            }
        }
        return results;
    }

    public Map<String, String> findRowByIcdCode(String icdCode) {
        for (Map<String, String> row : getResultRowsAsMaps()) {
            if (icdCode.equalsIgnoreCase(row.get("icdCode"))) {
                return row;
            }
        }
        return null;
    }

    public Map<String, String> findRowByIcdAndEffectiveFrom(String icdCode, String effFrom) {
        for (Map<String, String> row : getResultRowsAsMaps()) {
            if (icdCode.equalsIgnoreCase(row.get("icdCode"))
                    && effFrom.equalsIgnoreCase(row.get("effectiveFrom"))) {
                return row;
            }
        }
        return null;
    }

    public boolean hasClickableCodeLinks() {
        List<WebElement> links = driver.findElements(By.cssSelector("main table tbody tr.ant-table-row button.table-link-btn"));
        return !links.isEmpty();
    }

    public void clickIcdCodeLink(String icdCode) {
        By btnLocator = By.xpath(
                "//main//table//tbody//tr[contains(@class,'ant-table-row')]//button[contains(@class,'table-link-btn') and normalize-space()='"
                        + icdCode + "']");
        safeClick(btnLocator);
    }

    public void clickIcdCodeLinkForRow(String icdCode, String effFrom) {
        By rowBtn = By.xpath(
                "//main//table//tbody//tr[@data-row-key='" + icdCode + "-" + effFrom
                        + "']//button[contains(@class,'table-link-btn')]");
        List<WebElement> direct = driver.findElements(rowBtn);
        if (!direct.isEmpty()) {
            safeClick(rowBtn);
            return;
        }
        By fallback = By.xpath(
                "//main//table//tbody//tr[contains(@class,'ant-table-row') and td[3][normalize-space()='" + effFrom
                        + "']]//button[contains(@class,'table-link-btn') and normalize-space()='" + icdCode + "']");
        safeClick(fallback);
    }

    public boolean hasNextPageEnabled() {
        List<WebElement> next = driver.findElements(PAGINATION_NEXT);
        if (next.isEmpty()) {
            return false;
        }
        String cls = next.get(0).getDomAttribute("class");
        return cls != null && !cls.contains("ant-pagination-disabled");
    }

    public String getActivePageNumber() {
        List<WebElement> active = driver.findElements(PAGINATION_ACTIVE);
        return active.isEmpty() ? "" : active.get(0).getText().trim();
    }

    public void goToNextPage() {
        String before = getActivePageNumber();
        safeClick(PAGINATION_NEXT);
        waitForSpinnersGone();
        wait.until(d -> !getActivePageNumber().equals(before));
    }

    public void goToPreviousPage() {
        String before = getActivePageNumber();
        safeClick(PAGINATION_PREV);
        waitForSpinnersGone();
        wait.until(d -> !getActivePageNumber().equals(before));
    }

    public boolean isSpinnerVisible() {
        for (WebElement sp : driver.findElements(LOADING_SPINNER)) {
            try {
                if (sp.isDisplayed()) {
                    return true;
                }
            } catch (StaleElementReferenceException ignored) {
                // ignore
            }
        }
        return false;
    }

    public String getToastOrAlertText() {
        StringBuilder sb = new StringBuilder();
        for (WebElement e : driver.findElements(TOAST_MESSAGES)) {
            try {
                if (e.isDisplayed() && !e.getText().trim().isEmpty()) {
                    String txt = e.getText().trim();
                    if (!txt.toLowerCase(Locale.ROOT).contains("welcome back")) {
                        sb.append(txt).append(" ");
                    }
                }
            } catch (StaleElementReferenceException ignored) {
                // ignore
            }
        }
        return sb.toString().trim();
    }

    public boolean isSafeFromErrors() {
        try {
            Alert alert = driver.switchTo().alert();
            alert.dismiss();
            return false;
        } catch (Exception ignored) {
            // Expected: no JS alert
        }
        String body = driver.findElement(By.tagName("body")).getText().toLowerCase(Locale.ROOT);
        return !body.contains("whitelabel error page")
                && !body.contains("http status 500")
                && !body.contains("jdbcconnectionexception")
                && !body.contains("sqlgrammarexception")
                && !body.contains("entitymanager");
    }

    public boolean hasHorizontalOverflow() {
        Object overflow = js().executeScript(
                "return document.documentElement.scrollWidth > document.documentElement.clientWidth + 20;");
        return Boolean.TRUE.equals(overflow);
    }
}
