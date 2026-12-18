package com.egypt.page;

import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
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
import com.egypt.utills.ConfigReader;

/**
 * Page Object for Search/Modify -> Billing Details -> Master CPT Code
 * (/codes/master-cpt/search).
 * Strictly prioritizes By.id and CSS selectors with explicit WebDriverWait +
 * ExpectedConditions (zero Thread.sleep).
 */
public class MasterCptSearchPage extends BaseClass {

    public static final String SEARCH_PATH = "/codes/master-cpt/search";

    // ---------- Sidebar Navigation (verified live QA DOM) ----------
    private static final By SEARCH_MODIFY_MENU = By.xpath(
            "//span[@class='sidebar-label' and normalize-space()='Search/Modify']");
    private static final By BILLING_DETAILS_NESTED = By.xpath(
            "//div[contains(@class,'submenu-item') and contains(@class,'nested-trigger')]//span[normalize-space()='Billing Details']");
    private static final By MASTER_CPT_LINK = By.cssSelector(
            "a.nested-link[href*='/codes/master-cpt/search']");

    // ---------- Heading & Search Controls (verified live QA DOM) ----------
    private static final By PAGE_TITLE = By.cssSelector("main h2.themed-title");
    private static final By CPT_CODE_INPUT = By.id("cptcd");
    private static final By PRICE_INPUT = By.id("pri");
    private static final By DESCRIPTION_INPUT = By.id("des");
    private static final By ORDER_BY_INPUT = By.id("orderby");

    // ---------- Action Buttons ----------
    private static final By CONTROL_PANEL_BTN = By.xpath(
            "//main//button[@type='button' and contains(normalize-space(),'Control Panel')]");
    private static final By SEARCH_BTN = By.cssSelector("main button[type='submit']");
    private static final By CLEAR_BTN = By.xpath(
            "//main//button[@type='button' and contains(normalize-space(),'Clear')]");

    // ---------- A-Z Alphabet Filter Bar, Dropdown, Table, Pagination & Feedback
    // ----------
    private static final By ALPHA_BUTTONS = By.cssSelector("main button.ant-btn-sm");
    private static final By OPEN_DROPDOWN = By.cssSelector(".ant-select-dropdown:not(.ant-select-dropdown-hidden)");
    private static final By TABLE_ELEMENT = By.cssSelector("main table");
    private static final By TABLE_HEADERS = By.cssSelector("main table thead th");
    private static final By RESULT_ROWS = By.cssSelector("main table tbody tr.ant-table-row");
    private static final By EMPTY_STATE = By.cssSelector("main .ant-empty, main .ant-empty-description");
    private static final By LOADING_SPINNER = By.cssSelector(".ant-spin-spinning, main button.ant-btn-loading");
    private static final By FIELD_ERRORS = By.cssSelector(".ant-form-item-explain-error");
    private static final By TOAST_MESSAGES = By.cssSelector(
            ".ant-message-notice-content, .ant-notification-notice-message, .ant-notification-notice-description, .ant-alert-message");
    private static final By PAGINATION_CONTAINER = By.cssSelector("main .ant-pagination");
    private static final By PAGINATION_NEXT = By.cssSelector("main .ant-pagination-next");
    private static final By PAGINATION_PREV = By.cssSelector("main .ant-pagination-prev");
    private static final By PAGINATION_ACTIVE = By.cssSelector("main .ant-pagination-item-active");
    private static final By PAGINATION_ITEMS = By.cssSelector("main .ant-pagination-item");
    private static final By PAGE_SIZE_SELECTOR = By.cssSelector("main .ant-pagination-options .ant-select-selector");

    private static final Pattern DATE_PATTERN = Pattern.compile("\\d{2}/\\d{2}/\\d{4}");
    private static final Pattern PRICE_NUM_PATTERN = Pattern.compile("([0-9]+(?:\\.[0-9]+)?)");

    private final WebDriver driver;
    private final WebDriverWait wait;

    public MasterCptSearchPage(WebDriver driver) {
        if (driver == null) {
            throw new IllegalArgumentException(
                    "WebDriver is NULL. Initialize driver before creating MasterCptSearchPage.");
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

    private void safeClickElement(WebElement el) {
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
                // fallback below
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
        return waitForVisibleDropdown();
    }

    private WebElement waitForVisibleDropdown() {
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
                "window.__mcptDoneSeq = window.__mcptDoneSeq || 0;"
                        + "if (!window.__mcptHooked) {"
                        + "  window.__mcptHooked = true;"
                        + "  const oo = XMLHttpRequest.prototype.open, os = XMLHttpRequest.prototype.send;"
                        + "  XMLHttpRequest.prototype.open = function(m, u) { this.__u = u; return oo.apply(this, arguments); };"
                        + "  XMLHttpRequest.prototype.send = function() {"
                        + "    if (this.__u && (this.__u.includes('cpt') || this.__u.includes('search') || this.__u.includes('master'))) {"
                        + "      this.addEventListener('loadend', () => { window.__mcptDoneSeq = (window.__mcptDoneSeq || 0) + 1; });"
                        + "    }"
                        + "    return os.apply(this, arguments);"
                        + "  };"
                        + "  const origFetch = window.fetch;"
                        + "  if (origFetch) {"
                        + "    window.fetch = function(url) {"
                        + "      const p = origFetch.apply(this, arguments);"
                        + "      const u = typeof url === 'string' ? url : (url && url.url ? url.url : '');"
                        + "      if (u.includes('cpt') || u.includes('search') || u.includes('master')) {"
                        + "        p.finally(() => { window.__mcptDoneSeq = (window.__mcptDoneSeq || 0) + 1; });"
                        + "      }"
                        + "      return p;"
                        + "    };"
                        + "  }"
                        + "}");
    }

    private long readSearchDoneSeq() {
        Object val = js().executeScript("return window.__mcptDoneSeq || 0;");
        return val instanceof Number ? ((Number) val).longValue() : 0L;
    }

    private void waitForSpinnersGone() {
        try {
            wait.until(ExpectedConditions.invisibilityOfElementLocated(LOADING_SPINNER));
        } catch (TimeoutException ignored) {
            // proceed
        }
    }

    private void waitForNetworkSettle(long beforeSeq) {
        try {
            wait.until(d -> {
                long now = readSearchDoneSeq();
                boolean noSpin = d.findElements(LOADING_SPINNER).stream().noneMatch(e -> {
                    try {
                        return e.isDisplayed();
                    } catch (StaleElementReferenceException ex) {
                        return false;
                    }
                });
                return now > beforeSeq && noSpin;
            });
        } catch (TimeoutException ignored) {
            // proceed to DOM state check
        }
        waitForSpinnersGone();
    }

    // ==================== Navigation ====================

    public void navigateViaMenu() {
        safeClick(SEARCH_MODIFY_MENU);
        safeClick(BILLING_DETAILS_NESTED);
        safeClick(MASTER_CPT_LINK);
        waitForPageLoaded();
    }

    public void openDirectly(String baseUrl) {
        goToUrl(baseUrl.replaceAll("/$", "") + SEARCH_PATH);
        waitForPageLoaded();
    }

    public void waitForPageLoaded() {
        wait.until(ExpectedConditions.urlContains(SEARCH_PATH));
        wait.until(ExpectedConditions.visibilityOfElementLocated(PAGE_TITLE));
        wait.until(ExpectedConditions.visibilityOfElementLocated(CPT_CODE_INPUT));
        wait.until(ExpectedConditions.visibilityOfElementLocated(SEARCH_BTN));
        waitForSpinnersGone();
    }

    public boolean isSearchPageDisplayed() {
        return getApplnUrl().contains(SEARCH_PATH)
                && !driver.findElements(PAGE_TITLE).isEmpty()
                && !driver.findElements(CPT_CODE_INPUT).isEmpty()
                && !driver.findElements(SEARCH_BTN).isEmpty();
    }

    public String getPageHeading() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(PAGE_TITLE)).getText().trim();
    }

    public boolean isControlPanelButtonVisible() {
        return !driver.findElements(CONTROL_PANEL_BTN).isEmpty()
                && driver.findElements(CONTROL_PANEL_BTN).get(0).isDisplayed();
    }

    public boolean areActionButtonsVisible() {
        return !driver.findElements(SEARCH_BTN).isEmpty()
                && !driver.findElements(CLEAR_BTN).isEmpty()
                && isControlPanelButtonVisible();
    }

    public void clickControlPanel() {
        safeClick(CONTROL_PANEL_BTN);
        wait.until(ExpectedConditions.not(ExpectedConditions.urlContains(SEARCH_PATH)));
    }

    // ==================== Filter Actions & Getters ====================

    public void enterCptCode(String code) {
        safeType(CPT_CODE_INPUT, code);
    }

    public void enterPriceGte(String price) {
        safeType(PRICE_INPUT, price);
    }

    public void enterDescription(String description) {
        safeType(DESCRIPTION_INPUT, description);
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
        safeClickElement(option);
        closeAnyOpenDropdown();
    }

    public String getCptCodeValue() {
        String v = wait.until(ExpectedConditions.visibilityOfElementLocated(CPT_CODE_INPUT)).getDomProperty("value");
        return v == null ? "" : v;
    }

    public String getCptCodePlaceholder() {
        String v = wait.until(ExpectedConditions.visibilityOfElementLocated(CPT_CODE_INPUT))
                .getDomAttribute("placeholder");
        return v == null ? "" : v;
    }

    public String getPriceValue() {
        String v = wait.until(ExpectedConditions.visibilityOfElementLocated(PRICE_INPUT)).getDomProperty("value");
        return v == null ? "" : v;
    }

    public String getPricePlaceholder() {
        String v = wait.until(ExpectedConditions.visibilityOfElementLocated(PRICE_INPUT))
                .getDomAttribute("placeholder");
        return v == null ? "" : v;
    }

    public String getDescriptionValue() {
        String v = wait.until(ExpectedConditions.visibilityOfElementLocated(DESCRIPTION_INPUT)).getDomProperty("value");
        return v == null ? "" : v;
    }

    public String getDescriptionPlaceholder() {
        String v = wait.until(ExpectedConditions.visibilityOfElementLocated(DESCRIPTION_INPUT))
                .getDomAttribute("placeholder");
        return v == null ? "" : v;
    }

    public String getSelectedOrderBy() {
        WebElement container = antSelectContainer(ORDER_BY_INPUT);
        List<WebElement> items = container.findElements(By.cssSelector(".ant-select-selection-item"));
        if (!items.isEmpty()) {
            return items.get(0).getText().trim();
        }
        return "";
    }

    public boolean hasDollarIconOnPriceField() {
        Object res = js().executeScript(
                "const el = document.getElementById('pri');"
                        + "const wrap = el ? el.closest('.ant-input-affix-wrapper, .ant-form-item-control-input') : null;"
                        + "return wrap ? (wrap.querySelector('[aria-label=\"dollar\"], .anticon-dollar') !== null) : false;");
        return Boolean.TRUE.equals(res);
    }

    // ==================== Search, Clear & Alphabet Filter ====================

    public void clickSearchAndWait() {
        installSearchXhrHook();
        long beforeSeq = readSearchDoneSeq();
        safeClick(SEARCH_BTN);
        waitForNetworkSettle(beforeSeq);
        // Also ensure table or empty state or validation error is rendered
        try {
            wait.until(d -> !d.findElements(RESULT_ROWS).isEmpty()
                    || !d.findElements(EMPTY_STATE).isEmpty()
                    || !d.findElements(FIELD_ERRORS).isEmpty()
                    || !d.findElements(TOAST_MESSAGES).isEmpty()
                    || !d.findElements(TABLE_ELEMENT).isEmpty());
        } catch (TimeoutException ignored) {
            // Checked in caller assertions
        }
    }

    public void rapidClickSearch(int times) {
        installSearchXhrHook();
        long beforeSeq = readSearchDoneSeq();
        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(SEARCH_BTN));
        scrollCenter(btn);
        for (int i = 0; i < times; i++) {
            try {
                btn.click();
            } catch (Exception e) {
                js().executeScript("arguments[0].click();", btn);
            }
        }
        waitForNetworkSettle(beforeSeq);
    }

    public void clickClear() {
        safeClick(CLEAR_BTN);
        wait.until(d -> getCptCodeValue().isEmpty()
                && getPriceValue().isEmpty()
                && getDescriptionValue().isEmpty());
        waitForSpinnersGone();
    }

    public int getAlphabetButtonsCount() {
        return driver.findElements(ALPHA_BUTTONS).size();
    }

    public void clickAlphabetLetter(String letter) {
        installSearchXhrHook();
        long beforeSeq = readSearchDoneSeq();
        By btnLocator = By.xpath(
                "//main//button[contains(@class,'ant-btn-sm') and normalize-space()='" + letter.toUpperCase(Locale.ROOT)
                        + "']");
        safeClick(btnLocator);
        waitForNetworkSettle(beforeSeq);
    }

    public boolean isAlphabetLetterActive(String letter) {
        By btnLocator = By.xpath(
                "//main//button[contains(@class,'ant-btn-sm') and normalize-space()='" + letter.toUpperCase(Locale.ROOT)
                        + "']");
        List<WebElement> btns = driver.findElements(btnLocator);
        if (btns.isEmpty()) {
            return false;
        }
        String cls = btns.get(0).getDomAttribute("class");
        return cls != null && cls.contains("ant-btn-primary");
    }

    public String getActiveAlphabetLetter() {
        for (WebElement btn : driver.findElements(ALPHA_BUTTONS)) {
            String cls = btn.getDomAttribute("class");
            if (cls != null && cls.contains("ant-btn-primary")) {
                return btn.getText().trim();
            }
        }
        return "";
    }

    // ==================== Results Table Inspection ====================

    public boolean isResultsTableVisible() {
        List<WebElement> tables = driver.findElements(TABLE_ELEMENT);
        return !tables.isEmpty() && tables.get(0).isDisplayed();
    }

    public List<String> getTableHeaders() {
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

    public boolean isEmptyStateDisplayed() {
        if (!driver.findElements(RESULT_ROWS).isEmpty()) {
            return false;
        }
        return !driver.findElements(EMPTY_STATE).isEmpty() || getResultRowCount() == 0;
    }

    public List<Map<String, String>> getResultRows() {
        List<Map<String, String>> rows = new ArrayList<>();
        for (int attempt = 0; attempt < 3; attempt++) {
            try {
                rows.clear();
                for (WebElement tr : driver.findElements(RESULT_ROWS)) {
                    List<WebElement> tds = tr.findElements(By.tagName("td"));
                    if (tds.size() >= 5) {
                        Map<String, String> row = new LinkedHashMap<>();
                        String codeText = tds.get(0).getText().trim();
                        String descText = tds.get(1).getText().trim();
                        String priceText = tds.get(2).getText().trim();
                        String validityText = tds.get(3).getText().trim();

                        List<String> dates = extractDates(validityText);
                        String fromDate = dates.size() >= 1 ? dates.get(0) : "";
                        String toDate = dates.size() >= 2 ? dates.get(1) : "";

                        boolean hasLink = !tds.get(0).findElements(By.cssSelector("button.ant-btn-link, a")).isEmpty();
                        boolean hasEditIcon = !tds.get(4).findElements(By.cssSelector("button, [aria-label='edit']"))
                                .isEmpty();

                        row.put("code", codeText);
                        row.put("description", descText);
                        row.put("price", priceText);
                        row.put("validityRaw", validityText);
                        row.put("fromDate", fromDate);
                        row.put("toDate", toDate);
                        row.put("hasLink", String.valueOf(hasLink));
                        row.put("hasEditIcon", String.valueOf(hasEditIcon));
                        rows.add(row);
                    }
                }
                return rows;
            } catch (StaleElementReferenceException e) {
                if (attempt == 2) {
                    throw e;
                }
            }
        }
        return rows;
    }

    private List<String> extractDates(String text) {
        List<String> dates = new ArrayList<>();
        if (text == null) {
            return dates;
        }
        Matcher m = DATE_PATTERN.matcher(text);
        while (m.find()) {
            dates.add(m.group());
        }
        return dates;
    }

    public static Double parsePriceValue(String priceText) {
        if (priceText == null) {
            return null;
        }
        Matcher m = PRICE_NUM_PATTERN.matcher(priceText.replace(",", ""));
        if (m.find()) {
            return Double.parseDouble(m.group(1));
        }
        return null;
    }

    public List<String> getToastMessages() {
        List<String> msgs = new ArrayList<>();
        for (WebElement el : driver.findElements(TOAST_MESSAGES)) {
            try {
                if (el.isDisplayed()) {
                    String txt = el.getText().trim();
                    if (!txt.isEmpty()) {
                        msgs.add(txt);
                    }
                }
            } catch (StaleElementReferenceException ignored) {
                // ignore fading toast
            }
        }
        return msgs;
    }

    public List<String> getInlineErrors() {
        List<String> errors = new ArrayList<>();
        for (WebElement el : driver.findElements(FIELD_ERRORS)) {
            try {
                if (el.isDisplayed()) {
                    String txt = el.getText().trim();
                    if (!txt.isEmpty()) {
                        errors.add(txt);
                    }
                }
            } catch (StaleElementReferenceException ignored) {
                // ignore
            }
        }
        return errors;
    }

    public boolean hasServerErrorMessage() {
        String joined = String.join(" ", getToastMessages()).toLowerCase(Locale.ROOT);
        return joined.contains("500") || joined.contains("internal server error");
    }

    public boolean isAnyAlertPresentAndDismiss() {
        try {
            Alert alert = driver.switchTo().alert();
            alert.dismiss();
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    // ==================== Navigation to Modify ====================

    public void clickCptCodeLink(int rowIndex) {
        List<WebElement> rows = wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(RESULT_ROWS));
        if (rowIndex < 0 || rowIndex >= rows.size()) {
            throw new IllegalArgumentException("Invalid rowIndex " + rowIndex + " for row count " + rows.size());
        }
        WebElement link = rows.get(rowIndex)
                .findElement(By.cssSelector("td:nth-child(1) button.ant-btn-link, td:nth-child(1) a"));
        safeClickElement(link);
        wait.until(ExpectedConditions.urlContains(MasterCptModifyPage.MODIFY_PATH));
    }

    public void clickCptCodeLinkByCode(String code) {
        List<WebElement> rows = wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(RESULT_ROWS));
        for (WebElement tr : rows) {
            WebElement firstCell = tr.findElement(By.cssSelector("td:nth-child(1)"));
            if (firstCell.getText().trim().equalsIgnoreCase(code.trim())) {
                WebElement link = firstCell.findElement(By.cssSelector("button.ant-btn-link, a"));
                safeClickElement(link);
                wait.until(ExpectedConditions.urlContains(MasterCptModifyPage.MODIFY_PATH));
                return;
            }
        }
        throw new IllegalStateException("CPT code link not found in Registry Results for code: " + code);
    }

    public void clickEditIcon(int rowIndex) {
        List<WebElement> rows = wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(RESULT_ROWS));
        if (rowIndex < 0 || rowIndex >= rows.size()) {
            throw new IllegalArgumentException("Invalid rowIndex " + rowIndex + " for row count " + rows.size());
        }
        WebElement editBtn = rows.get(rowIndex).findElement(By.cssSelector("td:nth-child(5) button"));
        safeClickElement(editBtn);
        wait.until(ExpectedConditions.urlContains(MasterCptModifyPage.MODIFY_PATH));
    }

    public void clickEditIconByCode(String code) {
        List<WebElement> rows = wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(RESULT_ROWS));
        for (WebElement tr : rows) {
            WebElement firstCell = tr.findElement(By.cssSelector("td:nth-child(1)"));
            if (firstCell.getText().trim().equalsIgnoreCase(code.trim())) {
                WebElement editBtn = tr.findElement(By.cssSelector("td:nth-child(5) button"));
                safeClickElement(editBtn);
                wait.until(ExpectedConditions.urlContains(MasterCptModifyPage.MODIFY_PATH));
                return;
            }
        }
        throw new IllegalStateException("Edit icon not found in Registry Results for code: " + code);
    }

    // ==================== Pagination & Page Size ====================

    public boolean isPaginationVisible() {
        List<WebElement> els = driver.findElements(PAGINATION_CONTAINER);
        return !els.isEmpty() && els.get(0).isDisplayed();
    }

    public int getActivePageNumber() {
        List<WebElement> active = driver.findElements(PAGINATION_ACTIVE);
        if (active.isEmpty()) {
            return 0;
        }
        String digits = active.get(0).getText().replaceAll("\\D", "");
        return digits.isEmpty() ? 0 : Integer.parseInt(digits);
    }

    public boolean isPrevPageDisabled() {
        List<WebElement> prev = driver.findElements(PAGINATION_PREV);
        if (prev.isEmpty()) {
            return true;
        }
        String cls = prev.get(0).getDomAttribute("class");
        return cls != null && cls.contains("ant-pagination-disabled");
    }

    public boolean isNextPageDisabled() {
        List<WebElement> next = driver.findElements(PAGINATION_NEXT);
        if (next.isEmpty()) {
            return true;
        }
        String cls = next.get(0).getDomAttribute("class");
        return cls != null && cls.contains("ant-pagination-disabled");
    }

    public void clickNextPage() {
        int before = getActivePageNumber();
        installSearchXhrHook();
        long beforeSeq = readSearchDoneSeq();
        WebElement nextBtn = wait.until(ExpectedConditions.presenceOfElementLocated(PAGINATION_NEXT));
        js().executeScript("arguments[0].scrollIntoView({block:'center'}); arguments[0].click();", nextBtn);
        wait.until(d -> getActivePageNumber() == before + 1 || readSearchDoneSeq() > beforeSeq);
        waitForSpinnersGone();
    }

    public void clickPrevPage() {
        int before = getActivePageNumber();
        installSearchXhrHook();
        long beforeSeq = readSearchDoneSeq();
        WebElement prevBtn = wait.until(ExpectedConditions.presenceOfElementLocated(PAGINATION_PREV));
        js().executeScript("arguments[0].scrollIntoView({block:'center'}); arguments[0].click();", prevBtn);
        wait.until(d -> getActivePageNumber() == Math.max(1, before - 1) || readSearchDoneSeq() > beforeSeq);
        waitForSpinnersGone();
    }

    public void clickPageNumber(int pageNumber) {
        installSearchXhrHook();
        long beforeSeq = readSearchDoneSeq();
        By pageItem = By.cssSelector("main .ant-pagination-item-" + pageNumber);
        WebElement item = wait.until(ExpectedConditions.presenceOfElementLocated(pageItem));
        js().executeScript("arguments[0].scrollIntoView({block:'center'}); arguments[0].click();", item);
        wait.until(d -> getActivePageNumber() == pageNumber || readSearchDoneSeq() > beforeSeq);
        waitForSpinnersGone();
    }

    public int getLastPageNumber() {
        int max = 1;
        for (WebElement item : driver.findElements(PAGINATION_ITEMS)) {
            String digits = item.getText().replaceAll("\\D", "");
            if (!digits.isEmpty()) {
                max = Math.max(max, Integer.parseInt(digits));
            }
        }
        return max;
    }

    public void clickLastPage() {
        int last = getLastPageNumber();
        clickPageNumber(last);
    }

    public String getPageSizeText() {
        List<WebElement> els = driver.findElements(PAGE_SIZE_SELECTOR);
        return els.isEmpty() ? "" : els.get(0).getText().trim();
    }

    public void selectPageSize(int pageSize) {
        closeAnyOpenDropdown();
        installSearchXhrHook();
        long beforeSeq = readSearchDoneSeq();
        WebElement selector = wait.until(ExpectedConditions.presenceOfElementLocated(PAGE_SIZE_SELECTOR));
        js().executeScript("arguments[0].scrollIntoView({behavior:'instant', block:'center'});", selector);
        try {
            new Actions(driver).moveToElement(selector).click().perform();
        } catch (Exception e) {
            js().executeScript(
                    "arguments[0].dispatchEvent(new MouseEvent('mousedown', {bubbles:true}));"
                            + "arguments[0].dispatchEvent(new MouseEvent('mouseup', {bubbles:true}));"
                            + "arguments[0].click();",
                    selector);
        }
        WebElement dropdown = waitForVisibleDropdown();
        String target = pageSize + " / page";
        WebElement opt = wait.until(d -> {
            for (WebElement o : dropdown.findElements(By.cssSelector(".ant-select-item-option"))) {
                try {
                    String title = o.getDomAttribute("title");
                    String txt = o.getText().trim();
                    if ((title != null && title.trim().equalsIgnoreCase(target))
                            || txt.equalsIgnoreCase(target)
                            || txt.startsWith(pageSize + " ")) {
                        return o;
                    }
                } catch (StaleElementReferenceException ignored) {
                    return null;
                }
            }
            return null;
        });
        js().executeScript("arguments[0].scrollIntoView({block:'center'}); arguments[0].click();", opt);
        wait.until(d -> getPageSizeText().startsWith(String.valueOf(pageSize)) || readSearchDoneSeq() > beforeSeq);
        waitForSpinnersGone();
    }

    // ==================== Layout Check ====================

    public boolean hasHorizontalOverflow() {
        Object overflow = js().executeScript(
                "return document.documentElement.scrollWidth > (document.documentElement.clientWidth + 4);");
        return Boolean.TRUE.equals(overflow);
    }
}
