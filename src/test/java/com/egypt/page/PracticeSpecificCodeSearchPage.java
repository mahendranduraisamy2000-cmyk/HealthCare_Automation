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
import org.openqa.selenium.NoSuchElementException;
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
 * Page Object for Search/Modify -> Billing Details -> Practice Specific Code (/codes/cpt/search).
 * Prioritizes By.id and CSS selectors with strict WebDriverWait + ExpectedConditions (zero Thread.sleep).
 */
public class PracticeSpecificCodeSearchPage extends BaseClass {

    public static final String SEARCH_PATH = "/codes/cpt/search";

    // ---------- Sidebar Navigation (verified live QA DOM) ----------
    private static final By SEARCH_MODIFY_MENU = By.xpath(
            "//span[@class='sidebar-label' and normalize-space()='Search/Modify']");
    private static final By BILLING_DETAILS_NESTED = By.xpath(
            "//div[contains(@class,'submenu-item') and contains(@class,'nested-trigger')]//span[normalize-space()='Billing Details']");
    private static final By PRACTICE_SPECIFIC_CODE_LINK = By.cssSelector(
            "a.nested-link[href*='/codes/cpt/search']");

    // ---------- Header & Top Actions ----------
    private static final By PAGE_TITLE = By.cssSelector("h2.search-cpt-title");
    private static final By GO_BACK_BTN = By.xpath("//button[@type='button' and normalize-space()='Go Back']");
    private static final By CREATE_CPT_CODE_BTN = By.xpath("//button[@type='button' and normalize-space()='Create CPT Code']");

    // ---------- Search Filter Controls (verified By.id & CSS) ----------
    private static final By CODE_TYPE_INPUT = By.id("codeType");
    private static final By CATEGORY_INPUT = By.id("category");
    private static final By CODE_INPUT = By.id("cptcd");
    private static final By PRICE_GTE_INPUT = By.id("deprice");
    private static final By APPROVAL_TYPE_INPUT = By.id("approval");
    private static final By DESCRIPTION_INPUT = By.id("des");
    private static final By YEAR_CURRENT_RADIO = By.cssSelector("input[name='cyear'][value='1']");
    private static final By YEAR_PREVIOUS_RADIO = By.cssSelector("input[name='cyear'][value='2']");
    private static final By ORDER_BY_INPUT = By.id("orderBy");

    // ---------- Form Action Buttons ----------
    private static final By SEARCH_BTN = By.xpath("//form//button[@type='submit' and normalize-space()='Search']");
    private static final By CLEAR_BTN = By.xpath("//form//button[@type='button' and normalize-space()='Clear']");
    private static final By CANCEL_BTN = By.xpath("//form//button[@type='button' and normalize-space()='Cancel']");

    // ---------- Dropdown, Table, Pagination & Feedback ----------
    private static final By OPEN_DROPDOWN = By.cssSelector(".ant-select-dropdown:not(.ant-select-dropdown-hidden)");
    private static final By TABLE_HEADERS = By.cssSelector("table thead th");
    private static final By RESULT_ROWS = By.cssSelector("table tbody tr.ant-table-row");
    private static final By EMPTY_STATE = By.cssSelector("table tbody .ant-empty, .ant-empty-description");
    private static final By LOADING_SPINNER = By.cssSelector(".ant-spin-spinning");
    private static final By FIELD_ERRORS = By.cssSelector(".ant-form-item-explain-error");
    private static final By TOAST_MESSAGES = By.cssSelector(
            ".ant-message-notice-content, .ant-notification-notice-message, .ant-alert-message");
    private static final By PAGINATION_NEXT = By.cssSelector(".ant-pagination-next");
    private static final By PAGINATION_PREV = By.cssSelector(".ant-pagination-prev");
    private static final By PAGINATION_ACTIVE = By.cssSelector(".ant-pagination-item-active");

    private final WebDriver driver;
    private final WebDriverWait wait;

    public PracticeSpecificCodeSearchPage(WebDriver driver) {
        if (driver == null) {
            throw new IllegalArgumentException(
                    "WebDriver is NULL. Initialize driver before creating PracticeSpecificCodeSearchPage.");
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
                // Proceed even if Ant Design keeps dropdown node mounted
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

    private void selectDropdownByText(By inputLocator, String optionText) {
        WebElement dropdown = openDropdownFor(inputLocator);
        WebElement option = wait.until(d -> {
            List<WebElement> opts = dropdown.findElements(By.cssSelector(".ant-select-item-option"));
            for (WebElement o : opts) {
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

    public List<String> getDropdownOptions(By inputLocator) {
        WebElement dropdown = openDropdownFor(inputLocator);
        List<String> values = new ArrayList<>();
        for (WebElement opt : dropdown.findElements(By.cssSelector(".ant-select-item-option"))) {
            String title = opt.getDomAttribute("title");
            String text = (title != null && !title.trim().isEmpty()) ? title.trim() : opt.getText().trim();
            if (!text.isEmpty() && !values.contains(text)) {
                values.add(text);
            }
        }
        closeAnyOpenDropdown();
        return values;
    }

    private String getSelectedDropdownText(By inputLocator) {
        WebElement container = antSelectContainer(inputLocator);
        List<WebElement> item = container.findElements(By.cssSelector(".ant-select-selection-item"));
        if (!item.isEmpty()) {
            return item.get(0).getText().trim();
        }
        List<WebElement> placeholder = container.findElements(By.cssSelector(".ant-select-selection-placeholder"));
        return placeholder.isEmpty() ? "" : placeholder.get(0).getText().trim();
    }

    private void waitForSpinnersGone() {
        try {
            wait.until(ExpectedConditions.invisibilityOfElementLocated(LOADING_SPINNER));
        } catch (TimeoutException ignored) {
            // Continue if no spinner appeared
        }
    }

    // ==================== Navigation ====================

    public void navigateViaMenu() {
        safeClick(SEARCH_MODIFY_MENU);
        safeClick(BILLING_DETAILS_NESTED);
        safeClick(PRACTICE_SPECIFIC_CODE_LINK);
        waitForPageLoaded();
    }

    public void openDirectly(String baseUrl) {
        goToUrl(baseUrl.replaceAll("/$", "") + SEARCH_PATH);
    }

    public void waitForPageLoaded() {
        wait.until(ExpectedConditions.urlContains(SEARCH_PATH));
        wait.until(ExpectedConditions.visibilityOfElementLocated(PAGE_TITLE));
        wait.until(ExpectedConditions.visibilityOfElementLocated(CODE_INPUT));
        waitForSpinnersGone();
    }

    public boolean isSearchPageDisplayed() {
        return getApplnUrl().contains(SEARCH_PATH)
                && !driver.findElements(PAGE_TITLE).isEmpty()
                && !driver.findElements(CODE_INPUT).isEmpty();
    }

    public String getPageHeading() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(PAGE_TITLE)).getText().trim();
    }

    public void clickCreateCptCode() {
        safeClick(CREATE_CPT_CODE_BTN);
    }

    public void clickGoBack() {
        safeClick(GO_BACK_BTN);
    }

    public void clickCancel() {
        safeClick(CANCEL_BTN);
    }

    public void clickClear() {
        safeClick(CLEAR_BTN);
        waitForSpinnersGone();
    }

    public void clickSearch() {
        safeClick(SEARCH_BTN);
        waitForSpinnersGone();
    }

    public void clickSearchAndWaitForResults() {
        List<WebElement> previousRows = driver.findElements(RESULT_ROWS);
        WebElement firstOldRow = previousRows.isEmpty() ? null : previousRows.get(0);
        safeClick(SEARCH_BTN);
        // Allow brief moment for spinner or row refresh to start via explicit poll
        try {
            new WebDriverWait(driver, Duration.ofSeconds(2)).until(d ->
                    isSpinnerVisible()
                    || !d.findElements(FIELD_ERRORS).isEmpty()
                    || (firstOldRow != null && isStale(firstOldRow))
                    || (firstOldRow == null && !d.findElements(RESULT_ROWS).isEmpty()));
        } catch (TimeoutException ignored) {
            // Fast response or unchanged empty state
        }
        wait.until(d -> {
            for (WebElement sp : d.findElements(LOADING_SPINNER)) {
                try {
                    if (sp.isDisplayed()) {
                        return false;
                    }
                } catch (StaleElementReferenceException ignored) {
                    return false;
                }
            }
            return !d.findElements(RESULT_ROWS).isEmpty()
                    || !d.findElements(EMPTY_STATE).isEmpty()
                    || !d.findElements(FIELD_ERRORS).isEmpty();
        });
    }

    private boolean isStale(WebElement el) {
        try {
            el.isDisplayed();
            return false;
        } catch (StaleElementReferenceException e) {
            return true;
        }
    }

    public List<String> waitForValidationErrors(int timeoutSec) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(timeoutSec))
                    .until(ExpectedConditions.visibilityOfElementLocated(FIELD_ERRORS));
        } catch (TimeoutException ignored) {
            // return whatever is present
        }
        return getValidationErrors();
    }

    public void rapidClickSearch(int times) {
        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(SEARCH_BTN));
        scrollCenter(btn);
        for (int i = 0; i < times; i++) {
            try {
                btn.click();
            } catch (Exception e) {
                js().executeScript("arguments[0].click();", btn);
            }
        }
        waitForSpinnersGone();
        wait.until(d -> !d.findElements(RESULT_ROWS).isEmpty() || !d.findElements(EMPTY_STATE).isEmpty());
    }

    // ==================== Filter Actions & State ====================

    public void selectCodeType(String codeType) {
        selectDropdownByText(CODE_TYPE_INPUT, codeType);
        waitForSpinnersGone();
    }

    public void clearCodeType() {
        WebElement container = antSelectContainer(CODE_TYPE_INPUT);
        new Actions(driver).moveToElement(container).perform();
        List<WebElement> clearIcon = container.findElements(By.cssSelector(".ant-select-clear"));
        if (!clearIcon.isEmpty()) {
            js().executeScript("arguments[0].click();", clearIcon.get(0));
            waitForSpinnersGone();
        }
    }

    public boolean isCategoryDropdownVisible() {
        List<WebElement> els = driver.findElements(CATEGORY_INPUT);
        if (els.isEmpty()) {
            return false;
        }
        try {
            WebElement container = els.get(0).findElement(By.xpath("./ancestor::div[contains(@class,'ant-select')][1]"));
            return container.isDisplayed();
        } catch (NoSuchElementException | StaleElementReferenceException e) {
            return false;
        }
    }

    public void selectCategory(String category) {
        wait.until(d -> isCategoryDropdownVisible());
        selectDropdownByText(CATEGORY_INPUT, category);
    }

    public List<String> getCodeTypeOptions() {
        return getDropdownOptions(CODE_TYPE_INPUT);
    }

    public List<String> getCategoryOptions() {
        wait.until(d -> isCategoryDropdownVisible());
        return getDropdownOptions(CATEGORY_INPUT);
    }

    public List<String> getApprovalTypeOptions() {
        return getDropdownOptions(APPROVAL_TYPE_INPUT);
    }

    public List<String> getOrderByOptions() {
        return getDropdownOptions(ORDER_BY_INPUT);
    }

    public void enterCode(String code) {
        safeType(CODE_INPUT, code);
    }

    public void enterPriceGreaterThanOrEqual(String price) {
        safeType(PRICE_GTE_INPUT, price);
    }

    public void selectApprovalType(String approvalType) {
        selectDropdownByText(APPROVAL_TYPE_INPUT, approvalType);
    }

    public void enterDescription(String description) {
        safeType(DESCRIPTION_INPUT, description);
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

    public void selectOrderBy(String orderBy) {
        selectDropdownByText(ORDER_BY_INPUT, orderBy);
    }

    public String getSelectedCodeType() {
        return getSelectedDropdownText(CODE_TYPE_INPUT);
    }

    public String getSelectedCategory() {
        return isCategoryDropdownVisible() ? getSelectedDropdownText(CATEGORY_INPUT) : "";
    }

    public String getSelectedApprovalType() {
        return getSelectedDropdownText(APPROVAL_TYPE_INPUT);
    }

    public String getSelectedOrderBy() {
        return getSelectedDropdownText(ORDER_BY_INPUT);
    }

    public String getCodeValue() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(CODE_INPUT)).getDomProperty("value");
    }

    public String getPriceValue() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(PRICE_GTE_INPUT)).getDomProperty("value");
    }

    public String getPricePlaceholder() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(PRICE_GTE_INPUT)).getDomAttribute("placeholder");
    }

    public String getDescriptionValue() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(DESCRIPTION_INPUT)).getDomProperty("value");
    }

    public boolean isCurrentYearSelected() {
        return wait.until(ExpectedConditions.presenceOfElementLocated(YEAR_CURRENT_RADIO)).isSelected();
    }

    public boolean isPreviousYearSelected() {
        return wait.until(ExpectedConditions.presenceOfElementLocated(YEAR_PREVIOUS_RADIO)).isSelected();
    }

    // ==================== Table, Pagination & Validations ====================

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

    public boolean isNoDataDisplayed() {
        if (getResultRowCount() > 0) {
            return false;
        }
        for (WebElement e : driver.findElements(EMPTY_STATE)) {
            try {
                if (e.isDisplayed()) {
                    return true;
                }
            } catch (StaleElementReferenceException ignored) {
                // ignore
            }
        }
        return driver.findElements(RESULT_ROWS).isEmpty();
    }

    public List<Map<String, String>> getResultRowsAsMaps() {
        List<Map<String, String>> results = new ArrayList<>();
        List<WebElement> rows = driver.findElements(RESULT_ROWS);
        for (WebElement row : rows) {
            List<WebElement> cells = row.findElements(By.cssSelector("td.ant-table-cell"));
            if (cells.size() >= 9) {
                Map<String, String> map = new LinkedHashMap<>();
                map.put("codeType", cells.get(0).getText().trim());
                map.put("code", cells.get(1).getText().trim());
                map.put("category", cells.get(2).getText().trim());
                map.put("description", cells.get(3).getText().trim());
                map.put("insurancePrice", cells.get(4).getText().trim());
                map.put("billingPrice", cells.get(5).getText().trim());
                map.put("approvalType", cells.get(6).getText().trim());
                map.put("effectiveFrom", cells.get(7).getText().trim());
                map.put("effectiveTo", cells.get(8).getText().trim());
                results.add(map);
            }
        }
        return results;
    }

    public Map<String, String> findRowByCode(String code) {
        for (Map<String, String> row : getResultRowsAsMaps()) {
            if (code.equalsIgnoreCase(row.get("code"))) {
                return row;
            }
        }
        return null;
    }

    public void clickCodeLink(String code) {
        By link = By.xpath("//table//tbody//tr[contains(@class,'ant-table-row')]//a[contains(@class,'search-cpt-code-link') and normalize-space()='"
                + code + "']");
        safeClick(link);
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

    public List<String> getValidationErrors() {
        List<String> errs = new ArrayList<>();
        for (WebElement e : driver.findElements(FIELD_ERRORS)) {
            try {
                if (e.isDisplayed() && !e.getText().trim().isEmpty()) {
                    errs.add(e.getText().trim());
                }
            } catch (StaleElementReferenceException ignored) {
                // ignore
            }
        }
        return errs;
    }

    public String getToastOrAlertText() {
        StringBuilder sb = new StringBuilder();
        for (WebElement e : driver.findElements(TOAST_MESSAGES)) {
            try {
                if (e.isDisplayed() && !e.getText().trim().isEmpty()) {
                    sb.append(e.getText().trim()).append(" ");
                }
            } catch (StaleElementReferenceException ignored) {
                // ignore
            }
        }
        return sb.toString().trim();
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

    public boolean isSafeFromXssAndDbErrors() {
        try {
            Alert alert = driver.switchTo().alert();
            alert.dismiss();
            return false;
        } catch (Exception ignored) {
            // Expected: no alert triggered
        }
        String body = driver.findElement(By.tagName("body")).getText().toLowerCase(Locale.ROOT);
        return !body.contains("whitelabel error page")
                && !body.contains("http status 500")
                && !body.contains("jdbcconnectionexception")
                && !body.contains("sqlgrammarexception")
                && !body.contains("entitymanager");
    }
}
