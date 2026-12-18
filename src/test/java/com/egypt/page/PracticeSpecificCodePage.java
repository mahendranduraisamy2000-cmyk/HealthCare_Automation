package com.egypt.page;

import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.egypt.utills.BaseClass;
import com.egypt.utills.ConfigReader;

/**
 * Page Object for Practice Specific Code:
 * - Create page: /ehb-QA/codes/cpt/create (via SPA sidebar link)
 * - Search page: /ehb-QA/codes/cpt/search (via SPA sidebar link)
 *
 * Uses strict WebDriverWait + ExpectedConditions (zero Thread.sleep) and prioritizes By.id / CSS selectors.
 */
public class PracticeSpecificCodePage extends BaseClass {

    public static final String CREATE_PATH = "/codes/cpt/create";
    public static final String SEARCH_PATH = "/codes/cpt/search";

    // ---------- Shared / Create Form Controls (By.id) ----------
    private static final By CODE_TYPE_INPUT = By.id("codeType");
    private static final By ENTER_CODE_INPUT = By.id("enterCode");
    private static final By NEW_PSC_CODE_INPUT = By.id("cptcd");
    private static final By MODIFIER_INPUT = By.id("modifier");
    private static final By DEFAULT_PRICE_INPUT = By.id("deprice");
    private static final By PERCENTAGE_INPUT = By.id("percentage");
    private static final By ADJUSTED_PRICE_INPUT = By.id("adjustedFinalPrice");
    private static final By APPROVAL_INPUT = By.id("approval");
    private static final By FEE_SCHEDULE_INPUT = By.id("feeSchedule");
    private static final By DESCRIPTION_INPUT = By.id("des");
    private static final By REMARKS_INPUT = By.id("rem");

    private static final By SUBMIT_BTN = By.cssSelector("main button[type='submit']");
    private static final By CLEAR_BTN = By.xpath("//main//button[normalize-space()='Clear']");
    private static final By TABLE_ROWS = By.cssSelector("main tr.ant-table-row");
    private static final By LOADING_SPINNER = By.cssSelector(".ant-spin-spinning");
    private static final By OPEN_DROPDOWN = By.cssSelector(".ant-select-dropdown:not(.ant-select-dropdown-hidden)");
    private static final By INLINE_ERRORS = By.cssSelector(".ant-form-item-explain-error");
    private static final By TOAST_OR_ALERT = By.cssSelector(".ant-message-notice-content, .ant-notification-notice, .ant-alert");

    private final WebDriver driver;
    private final WebDriverWait wait;

    public PracticeSpecificCodePage(WebDriver driver) {
        if (driver == null) {
            throw new IllegalArgumentException("WebDriver is NULL. Initialize driver before creating PracticeSpecificCodePage.");
        }
        this.driver = driver;
        int timeout = Math.max(15, ConfigReader.getInt("wait.explicit"));
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(timeout));
    }

    // ==================== Internal Helpers ====================

    private JavascriptExecutor js() {
        return (JavascriptExecutor) driver;
    }

    private void scrollCenter(WebElement el) {
        js().executeScript("arguments[0].scrollIntoView({behavior:'instant', block:'center', inline:'nearest'});", el);
    }

    private void safeClick(WebElement el) {
        wait.until(ExpectedConditions.visibilityOf(el));
        scrollCenter(el);
        try {
            el.click();
        } catch (ElementClickInterceptedException e) {
            jsClick(el);
        }
    }

    private void waitForSpinnerToFinish() {
        try {
            wait.until(ExpectedConditions.invisibilityOfElementLocated(LOADING_SPINNER));
        } catch (Exception ignored) {
            // Fast response
        }
    }

    private WebElement antSelectContainerFor(By inputId) {
        WebElement inp = wait.until(ExpectedConditions.presenceOfElementLocated(inputId));
        return inp.findElement(By.xpath("./ancestor::div[contains(@class,'ant-select')][1]"));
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

    private void closeAnyOpenDropdown() {
        if (!driver.findElements(OPEN_DROPDOWN).isEmpty()) {
            new Actions(driver).sendKeys(Keys.ESCAPE).perform();
            try {
                new WebDriverWait(driver, Duration.ofSeconds(3))
                        .until(ExpectedConditions.invisibilityOfElementLocated(OPEN_DROPDOWN));
            } catch (Exception ignored) {
                // Click neutral title as fallback
                List<WebElement> titles = driver.findElements(By.cssSelector("main h2, main h1"));
                if (!titles.isEmpty()) {
                    jsClick(titles.get(0));
                }
            }
        }
    }

    // ==================== SPA Navigation ====================

    public void navigateToCreatePage() {
        By link = By.cssSelector("a[href*='/codes/cpt/create']");
        WebElement a = wait.until(ExpectedConditions.presenceOfElementLocated(link));
        jsClick(a);
        wait.until(ExpectedConditions.urlContains(CREATE_PATH));
        wait.until(ExpectedConditions.presenceOfElementLocated(ENTER_CODE_INPUT));
        wait.until(ExpectedConditions.presenceOfElementLocated(NEW_PSC_CODE_INPUT));
        waitForSpinnerToFinish();
    }

    public void navigateToSearchPage() {
        By link = By.cssSelector("a[href*='/codes/cpt/search']");
        WebElement a = wait.until(ExpectedConditions.presenceOfElementLocated(link));
        jsClick(a);
        wait.until(ExpectedConditions.urlContains(SEARCH_PATH));
        wait.until(ExpectedConditions.presenceOfElementLocated(
                By.xpath("//main//*[self::h1 or self::h2 or self::h3][contains(normalize-space(),'Search Code')]")));
        waitForSpinnerToFinish();
    }

    public boolean isOnCreatePage() {
        return getApplnUrl().contains(CREATE_PATH) && !driver.findElements(ENTER_CODE_INPUT).isEmpty();
    }

    public boolean isOnSearchPage() {
        return getApplnUrl().contains(SEARCH_PATH)
                && !driver.findElements(By.xpath("//main//button[normalize-space()='Search']")).isEmpty();
    }

    // ==================== Dropdown Operations ====================

    public List<String> getAllDropdownOptions(By inputId) {
        closeAnyOpenDropdown();
        WebElement sel = antSelectContainerFor(inputId);
        scrollCenter(sel);
        new Actions(driver).moveToElement(sel).click().perform();
        wait.until(ExpectedConditions.visibilityOfElementLocated(OPEN_DROPDOWN));

        // Reset virtual scroll to top with scroll event so top items always render
        js().executeScript(
                "var dds = [...document.querySelectorAll('.ant-select-dropdown:not(.ant-select-dropdown-hidden)')];"
                        + "var dd = dds[dds.length - 1];"
                        + "var h = dd ? dd.querySelector('.rc-virtual-list-holder') : null;"
                        + "if (h) { h.scrollTop = 0; h.dispatchEvent(new Event('scroll')); }");

        Set<String> all = new LinkedHashSet<>();
        for (int step = 0; step < 25; step++) {
            @SuppressWarnings("unchecked")
            List<String> visible = (List<String>) js().executeScript(
                    "var dds = [...document.querySelectorAll('.ant-select-dropdown:not(.ant-select-dropdown-hidden)')];"
                            + "var dd = dds[dds.length - 1]; if (!dd) return [];"
                            + "return [...dd.querySelectorAll('.ant-select-item-option')].map(o => o.innerText.trim());");
            if (visible != null) {
                all.addAll(visible);
            }
            Boolean atEnd = (Boolean) js().executeScript(
                    "var dds = [...document.querySelectorAll('.ant-select-dropdown:not(.ant-select-dropdown-hidden)')];"
                            + "var dd = dds[dds.length - 1];"
                            + "var h = dd ? dd.querySelector('.rc-virtual-list-holder') : null;"
                            + "if (!h) return true;"
                            + "var prev = h.scrollTop; h.scrollTop += 100; h.dispatchEvent(new Event('scroll'));"
                            + "return h.scrollTop === prev;");
            if (Boolean.TRUE.equals(atEnd)) {
                break;
            }
        }
        // Reset back to top before closing
        js().executeScript(
                "var dds = [...document.querySelectorAll('.ant-select-dropdown:not(.ant-select-dropdown-hidden)')];"
                        + "var dd = dds[dds.length - 1];"
                        + "var h = dd ? dd.querySelector('.rc-virtual-list-holder') : null;"
                        + "if (h) { h.scrollTop = 0; h.dispatchEvent(new Event('scroll')); }");
        closeAnyOpenDropdown();
        return new ArrayList<>(all);
    }

    public List<String> getCodeTypeOptions() {
        return getAllDropdownOptions(CODE_TYPE_INPUT);
    }

    public boolean selectDropdownOptionExact(By inputId, String exactLabel) {
        closeAnyOpenDropdown();
        WebElement sel = antSelectContainerFor(inputId);
        scrollCenter(sel);
        new Actions(driver).moveToElement(sel).click().perform();
        wait.until(ExpectedConditions.visibilityOfElementLocated(OPEN_DROPDOWN));

        // Reset virtual scroll to top with scroll event
        js().executeScript(
                "var dds = [...document.querySelectorAll('.ant-select-dropdown:not(.ant-select-dropdown-hidden)')];"
                        + "var dd = dds[dds.length - 1];"
                        + "var h = dd ? dd.querySelector('.rc-virtual-list-holder') : null;"
                        + "if (h) { h.scrollTop = 0; h.dispatchEvent(new Event('scroll')); }");

        boolean selected = false;
        for (int step = 0; step < 25; step++) {
            Boolean clicked = (Boolean) js().executeScript(
                    "var target = arguments[0].toUpperCase();"
                            + "var dds = [...document.querySelectorAll('.ant-select-dropdown:not(.ant-select-dropdown-hidden)')];"
                            + "var dd = dds[dds.length - 1]; if (!dd) return false;"
                            + "for (var o of dd.querySelectorAll('.ant-select-item-option')) {"
                            + "  if (o.innerText.trim().toUpperCase() === target) { o.click(); return true; }"
                            + "}"
                            + "var h = dd.querySelector('.rc-virtual-list-holder');"
                            + "if (h) { h.scrollTop += 100; h.dispatchEvent(new Event('scroll')); }"
                            + "return false;",
                    exactLabel);
            if (Boolean.TRUE.equals(clicked)) {
                selected = true;
                break;
            }
        }
        if (selected) {
            try {
                new WebDriverWait(driver, Duration.ofSeconds(4))
                        .until(ExpectedConditions.invisibilityOfElementLocated(OPEN_DROPDOWN));
            } catch (Exception ignored) {
                closeAnyOpenDropdown();
            }
        } else {
            closeAnyOpenDropdown();
        }
        return selected;
    }

    /**
     * Selects a Code Type option. When allowQaTypoFallback is true, maps "SCIENTIFIC" to QA's
     * existing dropdown label "SCENTIFIC" if exact "SCIENTIFIC" is not present.
     */
    public boolean selectCodeType(String codeType, boolean allowQaTypoFallback) {
        if (selectDropdownOptionExact(CODE_TYPE_INPUT, codeType)) {
            return true;
        }
        if (allowQaTypoFallback && "SCIENTIFIC".equalsIgnoreCase(codeType)) {
            return selectDropdownOptionExact(CODE_TYPE_INPUT, "SCENTIFIC");
        }
        return false;
    }

    public String getSelectedCodeType() {
        return antSelectContainerFor(CODE_TYPE_INPUT).getText().replace("\n", " ").trim();
    }

    public boolean selectFeeSchedule(String yesOrNo) {
        return selectDropdownOptionExact(FEE_SCHEDULE_INPUT, yesOrNo);
    }

    public String getSelectedFeeSchedule() {
        return antSelectContainerFor(FEE_SCHEDULE_INPUT).getText().replace("\n", " ").trim();
    }

    // ==================== Create Form Field Entry ====================

    public void enterSourceCode(String code) {
        clearAndType(ENTER_CODE_INPUT, code);
    }

    public void enterNewPracticeSpecificCode(String code) {
        clearAndType(NEW_PSC_CODE_INPUT, code);
    }

    public void enterModifier(String modifier) {
        clearAndType(MODIFIER_INPUT, modifier);
    }

    public boolean isModifierEnabled() {
        WebElement el = wait.until(ExpectedConditions.presenceOfElementLocated(MODIFIER_INPUT));
        return el.isEnabled();
    }

    public String getModifierValue() {
        WebElement el = wait.until(ExpectedConditions.presenceOfElementLocated(MODIFIER_INPUT));
        String v = el.getDomProperty("value");
        return v == null ? "" : v.trim();
    }

    public void enterDefaultInsurancePrice(String price) {
        clearAndType(DEFAULT_PRICE_INPUT, price);
    }

    public String getDefaultInsurancePriceValue() {
        WebElement el = wait.until(ExpectedConditions.presenceOfElementLocated(DEFAULT_PRICE_INPUT));
        String v = el.getDomProperty("value");
        return v == null ? "" : v.trim();
    }

    public void enterPercentage(String percentage) {
        clearAndType(PERCENTAGE_INPUT, percentage);
    }

    public void enterAdjustedFinalPrice(String adjustedPrice) {
        clearAndType(ADJUSTED_PRICE_INPUT, adjustedPrice);
    }

    public void enterDescription(String description) {
        clearAndType(DESCRIPTION_INPUT, description);
    }

    public void enterRemarks(String remarks) {
        clearAndType(REMARKS_INPUT, remarks);
    }

    public void clickSubmit() {
        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(SUBMIT_BTN));
        safeClick(btn);
    }

    public void clickClear() {
        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(CLEAR_BTN));
        safeClick(btn);
    }

    // ==================== Validation, Toast & Feedback ====================

    public List<String> getInlineValidationErrors() {
        List<String> errs = new ArrayList<>();
        for (WebElement e : driver.findElements(INLINE_ERRORS)) {
            String t = e.getText().trim();
            if (!t.isEmpty()) {
                errs.add(t);
            }
        }
        return errs;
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

    public String waitForSubmitOutcome() {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(12)).until(d -> {
                if (d.getCurrentUrl().contains(SEARCH_PATH)) {
                    return true;
                }
                if (!getInlineValidationErrors().isEmpty()) {
                    return true;
                }
                return !getVisibleFeedbackMessages().isEmpty();
            });
        } catch (Exception ignored) {
            // Evaluate state below
        }
        waitForSpinnerToFinish();
        String feedback = getVisibleFeedbackMessages();
        List<String> errs = getInlineValidationErrors();
        if (!errs.isEmpty()) {
            feedback = (feedback + " INLINE: " + String.join("; ", errs)).trim();
        }
        return feedback;
    }

    public boolean didSaveSucceed(String outcomeText) {
        String lower = outcomeText == null ? "" : outcomeText.toLowerCase(Locale.ROOT);
        return lower.contains("saved successfully") || lower.contains("created successfully")
                || getApplnUrl().contains(SEARCH_PATH);
    }

    // ==================== Search Page Operations (/codes/cpt/search) ====================

    public void searchByCodeTypeAndOptionalCode(String codeType, String codeFilter, boolean allowQaTypoFallback) {
        boolean picked = selectCodeType(codeType, allowQaTypoFallback);
        if (!picked) {
            throw new IllegalStateException("Code Type '" + codeType + "' was not found in Search Code Type dropdown.");
        }
        clearAndType(NEW_PSC_CODE_INPUT, codeFilter == null ? "" : codeFilter);
        List<WebElement> prev = driver.findElements(TABLE_ROWS);
        WebElement oldFirst = prev.isEmpty() ? null : prev.get(0);
        clickSubmit();
        try {
            new WebDriverWait(driver, Duration.ofSeconds(4)).until(ExpectedConditions.or(
                    ExpectedConditions.visibilityOfElementLocated(LOADING_SPINNER),
                    oldFirst != null ? ExpectedConditions.stalenessOf(oldFirst)
                            : ExpectedConditions.presenceOfElementLocated(TABLE_ROWS)));
        } catch (Exception ignored) {
            // Fast response
        }
        waitForSpinnerToFinish();
        wait.until(d -> !d.findElements(TABLE_ROWS).isEmpty()
                || !d.findElements(By.cssSelector(".ant-empty, .ant-table-placeholder")).isEmpty());
    }

    public int getSearchResultRowCount() {
        return driver.findElements(TABLE_ROWS).size();
    }

    public List<List<String>> getSearchResultCells() {
        List<List<String>> rowsOut = new ArrayList<>();
        for (WebElement row : driver.findElements(TABLE_ROWS)) {
            List<String> cells = new ArrayList<>();
            for (WebElement td : row.findElements(By.tagName("td"))) {
                cells.add(td.getText().replace("\n", " ").trim());
            }
            if (!cells.isEmpty()) {
                rowsOut.add(cells);
            }
        }
        return rowsOut;
    }

    public String getPageBodyText() {
        return driver.findElement(By.tagName("body")).getText();
    }
}
