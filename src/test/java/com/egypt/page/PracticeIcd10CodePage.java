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
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.egypt.utills.BaseClass;
import com.egypt.utills.ConfigReader;

/**
 * Page Object for Practice ICD-10 Code Maintenance:
 * - Create page: /ehb-QA/codes/icd10/create (via SPA sidebar link)
 * - Search page: /ehb-QA/codes/icd10/search (via SPA sidebar link)
 *
 * Strictly uses WebDriverWait + ExpectedConditions (zero Thread.sleep) and prioritizes By.id / CSS selectors.
 */
public class PracticeIcd10CodePage extends BaseClass {

    public static final String CREATE_PATH = "/codes/icd10/create";
    public static final String SEARCH_PATH = "/codes/icd10/search";

    // ---------- Create Page Controls ----------
    private static final By BASE_ICD_INPUT = By.cssSelector("input[placeholder*='base ICD']");
    private static final By PRACTICE_ICD_INPUT = By.id("icdcd");
    private static final By DESCRIPTION_INPUT = By.id("des");
    private static final By EFF_FROM_INPUT = By.id("effFrom");
    private static final By EFF_TO_INPUT = By.id("effTo");
    private static final By SUBMIT_BTN = By.cssSelector("main button[type='submit']");
    private static final By CLEAR_BTN = By.xpath("//main//button[normalize-space()='Clear']");
    private static final By GO_BACK_BTN = By.xpath("//main//button[normalize-space()='Go Back']");

    // ---------- Search Page Controls ----------
    private static final By SEARCH_HEADING = By.xpath("//main//*[self::h1 or self::h2 or self::h3][contains(normalize-space(),'Search Practice ICD-10 Code')]");
    private static final By CREATE_HEADING = By.xpath("//main//*[self::h1 or self::h2 or self::h3][contains(normalize-space(),'ICD Code Creation')]");
    private static final By SEARCH_AGAIN_BTN = By.xpath("//main//button[normalize-space()='Search Again']");
    private static final By TABLE_ROWS = By.cssSelector("main tr.ant-table-row");
    private static final By LOADING_SPINNER = By.cssSelector(".ant-spin-spinning, main button.ant-btn-loading");
    private static final By INLINE_ERRORS = By.cssSelector(".ant-form-item-explain-error");
    private static final By TOAST_OR_ALERT = By.cssSelector(".ant-message-notice-content, .ant-notification-notice, .ant-alert");
    private static final By OPEN_DATE_PANEL = By.cssSelector(".ant-picker-dropdown:not(.ant-picker-dropdown-hidden)");

    private static final DateTimeFormatter UI_DATE_FMT = DateTimeFormatter.ofPattern("MM/dd/yyyy");
    private static final DateTimeFormatter CELL_TITLE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private final WebDriver driver;
    private final WebDriverWait wait;

    public PracticeIcd10CodePage(WebDriver driver) {
        if (driver == null) {
            throw new IllegalArgumentException("WebDriver is NULL. Initialize driver before creating PracticeIcd10CodePage.");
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

    private void clearAndType(By locator, String value) {
        WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
        scrollCenter(el);
        el.click();
        el.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        if (value != null && !value.isEmpty()) {
            el.sendKeys(value);
        }
    }

    // ==================== SPA Navigation ====================

    public void navigateToCreatePage() {
        By link = By.cssSelector("a[href*='/codes/icd10/create']");
        WebElement a = wait.until(ExpectedConditions.presenceOfElementLocated(link));
        jsClick(a);
        wait.until(ExpectedConditions.urlContains(CREATE_PATH));
        wait.until(ExpectedConditions.visibilityOfElementLocated(BASE_ICD_INPUT));
        wait.until(ExpectedConditions.visibilityOfElementLocated(PRACTICE_ICD_INPUT));
        waitForSpinnerToFinish();
    }

    /**
     * After a successful create, the React page schedules a short post-save redirect to
     * /codes/icd10/search and shows a transient Success toast. Wait cleanly for that
     * redirect and toast dismissal before navigating back to Create for a second submit.
     */
    public void waitForPostSaveRedirectAndToastClear() {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(6))
                    .until(ExpectedConditions.urlContains(SEARCH_PATH));
        } catch (Exception ignored) {
            // If app stayed on create page, continue cleanly
        }
        try {
            new WebDriverWait(driver, Duration.ofSeconds(6))
                    .until(d -> getVisibleFeedbackMessages().isEmpty());
        } catch (Exception ignored) {
            // Toast already cleared or sticky
        }
        waitForSpinnerToFinish();
    }

    public void navigateToSearchPage() {
        By link = By.cssSelector("a[href*='/codes/icd10/search']");
        WebElement a = wait.until(ExpectedConditions.presenceOfElementLocated(link));
        jsClick(a);
        wait.until(ExpectedConditions.urlContains(SEARCH_PATH));
        wait.until(ExpectedConditions.presenceOfElementLocated(SEARCH_HEADING));
        wait.until(ExpectedConditions.visibilityOfElementLocated(SEARCH_AGAIN_BTN));
        waitForSpinnerToFinish();
    }

    public boolean isOnCreatePage() {
        return getApplnUrl().contains(CREATE_PATH)
                && !driver.findElements(CREATE_HEADING).isEmpty()
                && !driver.findElements(BASE_ICD_INPUT).isEmpty()
                && !driver.findElements(PRACTICE_ICD_INPUT).isEmpty()
                && !driver.findElements(DESCRIPTION_INPUT).isEmpty()
                && !driver.findElements(EFF_FROM_INPUT).isEmpty()
                && !driver.findElements(EFF_TO_INPUT).isEmpty();
    }

    public boolean isOnSearchPage() {
        return getApplnUrl().contains(SEARCH_PATH) && !driver.findElements(SEARCH_AGAIN_BTN).isEmpty();
    }

    // ==================== Create Page Field Interactions ====================

    public void enterBaseIcdCodeAndLookup(String baseCode) {
        js().executeScript(
                "window.__lookupDone = false;"
                        + "if (!window.__icdLookupHooked) {"
                        + "  window.__icdLookupHooked = true;"
                        + "  const oo = XMLHttpRequest.prototype.open, os = XMLHttpRequest.prototype.send;"
                        + "  XMLHttpRequest.prototype.open = function(m, u) { this.__u = u; return oo.apply(this, arguments); };"
                        + "  XMLHttpRequest.prototype.send = function() {"
                        + "    this.addEventListener('loadend', () => { if (this.__u && this.__u.includes('lookup-master')) window.__lookupDone = true; });"
                        + "    return os.apply(this, arguments);"
                        + "  };"
                        + "}");
        clearAndType(BASE_ICD_INPUT, baseCode);
        driver.findElement(BASE_ICD_INPUT).sendKeys(Keys.TAB);
        if (baseCode != null && !baseCode.isBlank()) {
            try {
                new WebDriverWait(driver, Duration.ofSeconds(6))
                        .until(d -> Boolean.TRUE.equals(js().executeScript("return window.__lookupDone === true;")));
            } catch (Exception ignored) {
                // Handled by caller assertions
            }
        }
    }

    public String getBaseIcdCodeValue() {
        String v = wait.until(ExpectedConditions.presenceOfElementLocated(BASE_ICD_INPUT)).getDomProperty("value");
        return v == null ? "" : v;
    }

    public void enterPracticeIcdCode(String code) {
        clearAndType(PRACTICE_ICD_INPUT, code);
    }

    public String getPracticeIcdCodeValue() {
        String v = wait.until(ExpectedConditions.presenceOfElementLocated(PRACTICE_ICD_INPUT)).getDomProperty("value");
        return v == null ? "" : v;
    }

    public void enterDescription(String desc) {
        clearAndType(DESCRIPTION_INPUT, desc);
    }

    public String getDescriptionValue() {
        String v = wait.until(ExpectedConditions.presenceOfElementLocated(DESCRIPTION_INPUT)).getDomProperty("value");
        return v == null ? "" : v;
    }

    public int getDescriptionMaxLength() {
        String ml = wait.until(ExpectedConditions.presenceOfElementLocated(DESCRIPTION_INPUT)).getAttribute("maxlength");
        try {
            return ml == null || ml.isBlank() ? -1 : Integer.parseInt(ml.trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    // ==================== Date Picker Controls ====================

    public void selectDateViaCalendar(By inputLocator, LocalDate targetDate) {
        WebElement inp = wait.until(ExpectedConditions.visibilityOfElementLocated(inputLocator));
        scrollCenter(inp);
        safeClick(inp);
        wait.until(ExpectedConditions.visibilityOfElementLocated(OPEN_DATE_PANEL));

        // Navigate year using super-prev / super-next buttons inside the visible Ant picker panel
        int targetYear = targetDate.getYear();
        int targetMonth = targetDate.getMonthValue();

        for (int guard = 0; guard < 20; guard++) {
            int currentYear = readVisibleCalendarYear();
            if (currentYear == targetYear) {
                break;
            }
            String btnCls = currentYear < targetYear ? ".ant-picker-header-super-next-btn" : ".ant-picker-header-super-prev-btn";
            WebElement navBtn = wait.until(ExpectedConditions.elementToBeClickable(
                    By.cssSelector(".ant-picker-dropdown:not(.ant-picker-dropdown-hidden) " + btnCls)));
            jsClick(navBtn);
        }

        // Navigate month using prev / next buttons
        for (int guard = 0; guard < 14; guard++) {
            int currentMonth = readVisibleCalendarMonth();
            if (currentMonth == targetMonth) {
                break;
            }
            String btnCls = currentMonth < targetMonth ? ".ant-picker-header-next-btn" : ".ant-picker-header-prev-btn";
            WebElement navBtn = wait.until(ExpectedConditions.elementToBeClickable(
                    By.cssSelector(".ant-picker-dropdown:not(.ant-picker-dropdown-hidden) " + btnCls)));
            jsClick(navBtn);
        }

        String cellTitle = targetDate.format(CELL_TITLE_FMT);
        By dayCell = By.cssSelector(".ant-picker-dropdown:not(.ant-picker-dropdown-hidden) td[title='" + cellTitle + "']");
        WebElement cell = wait.until(ExpectedConditions.elementToBeClickable(dayCell));
        jsClick(cell);
        try {
            new WebDriverWait(driver, Duration.ofSeconds(4))
                    .until(ExpectedConditions.invisibilityOfElementLocated(OPEN_DATE_PANEL));
        } catch (Exception ignored) {
            new Actions(driver).sendKeys(Keys.ESCAPE).perform();
        }
    }

    private int readVisibleCalendarYear() {
        WebElement yrBtn = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector(".ant-picker-dropdown:not(.ant-picker-dropdown-hidden) .ant-picker-year-btn")));
        return Integer.parseInt(yrBtn.getText().replaceAll("\\D", ""));
    }

    private int readVisibleCalendarMonth() {
        WebElement mBtn = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector(".ant-picker-dropdown:not(.ant-picker-dropdown-hidden) .ant-picker-month-btn")));
        String m = mBtn.getText().trim().toLowerCase(Locale.ROOT);
        String[] months = {"jan", "feb", "mar", "apr", "may", "jun", "jul", "aug", "sep", "oct", "nov", "dec"};
        for (int i = 0; i < months.length; i++) {
            if (m.startsWith(months[i])) {
                return i + 1;
            }
        }
        return 1;
    }

    public void setEffectiveFromDate(LocalDate date) {
        selectDateViaCalendar(EFF_FROM_INPUT, date);
    }

    public void setEffectiveToDate(LocalDate date) {
        selectDateViaCalendar(EFF_TO_INPUT, date);
    }

    public void typeMalformedDate(By inputLocator, String rawDateText) {
        WebElement inp = wait.until(ExpectedConditions.visibilityOfElementLocated(inputLocator));
        scrollCenter(inp);
        inp.click();
        inp.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        inp.sendKeys(rawDateText);
        inp.sendKeys(Keys.ENTER);
        inp.sendKeys(Keys.TAB);
    }

    public void typeMalformedEffectiveFrom(String rawDateText) {
        typeMalformedDate(EFF_FROM_INPUT, rawDateText);
    }

    public void clearDateFieldUsingCloseCircle(By inputLocator) {
        WebElement inp = wait.until(ExpectedConditions.visibilityOfElementLocated(inputLocator));
        WebElement picker = inp.findElement(By.xpath("./ancestor::div[contains(@class,'ant-picker')][1]"));
        scrollCenter(picker);
        new Actions(driver).moveToElement(picker).perform();
        List<WebElement> clearIcons = picker.findElements(By.cssSelector(".ant-picker-clear, .anticon-close-circle"));
        if (!clearIcons.isEmpty()) {
            jsClick(clearIcons.get(0));
        } else {
            inp.click();
            inp.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
            inp.sendKeys(Keys.TAB);
        }
    }

    public void clearEffectiveFrom() {
        clearDateFieldUsingCloseCircle(EFF_FROM_INPUT);
    }

    public void clearEffectiveTo() {
        clearDateFieldUsingCloseCircle(EFF_TO_INPUT);
    }

    public String getEffectiveFromValue() {
        String v = wait.until(ExpectedConditions.presenceOfElementLocated(EFF_FROM_INPUT)).getDomProperty("value");
        return v == null ? "" : v.trim();
    }

    public String getEffectiveToValue() {
        String v = wait.until(ExpectedConditions.presenceOfElementLocated(EFF_TO_INPUT)).getDomProperty("value");
        return v == null ? "" : v.trim();
    }

    public static String formatUiDate(LocalDate d) {
        return d.format(UI_DATE_FMT);
    }

    // ==================== Actions & Outcomes ====================

    public void clickFinalSubmission() {
        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(SUBMIT_BTN));
        safeClick(btn);
    }

    public void doubleClickFinalSubmission() {
        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(SUBMIT_BTN));
        scrollCenter(btn);
        jsClick(btn);
        jsClick(btn);
    }

    public void clickClear() {
        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(CLEAR_BTN));
        safeClick(btn);
    }

    public void clickGoBack() {
        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(GO_BACK_BTN));
        safeClick(btn);
    }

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
                if (d.getCurrentUrl().contains("/login") || d.getCurrentUrl().contains(SEARCH_PATH)) {
                    return true;
                }
                if (!getInlineValidationErrors().isEmpty()) {
                    return true;
                }
                return !getVisibleFeedbackMessages().isEmpty();
            });
        } catch (Exception ignored) {
            // Checked below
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
        return lower.contains("saved") || lower.contains("success");
    }

    // ==================== Search Page Operations ====================

    public void searchByIcdCode(String icdCode) {
        js().executeScript(
                "window.__searchDone = false;"
                        + "if (!window.__icdSearchHooked) {"
                        + "  window.__icdSearchHooked = true;"
                        + "  const oo = XMLHttpRequest.prototype.open, os = XMLHttpRequest.prototype.send;"
                        + "  XMLHttpRequest.prototype.open = function(m, u) { this.__u = u; return oo.apply(this, arguments); };"
                        + "  XMLHttpRequest.prototype.send = function() {"
                        + "    this.addEventListener('loadend', () => { if (this.__u && this.__u.includes('practice-icd10/search')) window.__searchDone = true; });"
                        + "    return os.apply(this, arguments);"
                        + "  };"
                        + "}");
        clearAndType(PRACTICE_ICD_INPUT, icdCode == null ? "" : icdCode);
        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(SEARCH_AGAIN_BTN));
        safeClick(btn);
        try {
            new WebDriverWait(driver, Duration.ofSeconds(10))
                    .until(d -> Boolean.TRUE.equals(js().executeScript("return window.__searchDone === true;")));
        } catch (Exception ignored) {
            // Fall through to spinner wait
        }
        waitForSpinnerToFinish();
    }

    public int getSearchResultRowCount() {
        return driver.findElements(TABLE_ROWS).size();
    }

    public List<List<String>> getSearchResultCells() {
        List<List<String>> out = new ArrayList<>();
        for (WebElement row : driver.findElements(TABLE_ROWS)) {
            List<String> cells = new ArrayList<>();
            for (WebElement td : row.findElements(By.tagName("td"))) {
                cells.add(td.getText().replace("\n", " ").trim());
            }
            if (!cells.isEmpty()) {
                out.add(cells);
            }
        }
        return out;
    }

    public void expireSessionStorageAndCookies() {
        js().executeScript("window.localStorage.clear(); window.sessionStorage.clear();");
        driver.manage().deleteAllCookies();
    }
}
