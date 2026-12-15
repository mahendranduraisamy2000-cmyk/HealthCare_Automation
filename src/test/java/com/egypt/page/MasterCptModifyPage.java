package com.egypt.page;

import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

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
 * Page Object for Search/Modify -> Billing Details -> Master CPT Code -> Modify Master CPT Code
 * (/codes/modify-master-cpt?cptcode=...&effecfrom=...&effecto=...).
 * Strictly prioritizes By.id and CSS selectors with explicit WebDriverWait + ExpectedConditions (zero Thread.sleep).
 */
public class MasterCptModifyPage extends BaseClass {

    public static final String MODIFY_PATH = "/codes/modify-master-cpt";

    // ---------- Heading & Section Locators (verified live QA DOM) ----------
    private static final By PAGE_TITLE = By.cssSelector("main h3.ant-typography");
    private static final By BACK_BTN = By.xpath(
            "//main//button[@type='button' and contains(normalize-space(),'Back')]");

    // ---------- Form Fields (verified live QA DOM IDs) ----------
    private static final By CPT_IDENTIFIER_INPUT = By.id("cptcd");
    private static final By MARKET_VALUATION_INPUT = By.id("pri");
    private static final By DESCRIPTION_TEXTAREA = By.id("des");
    private static final By DESCRIPTION_COUNTER_WRAP = By.cssSelector("main .ant-input-textarea-show-count");
    private static final By EFFECTIVE_FROM_INPUT = By.id("effFrom");
    private static final By EFFECTIVE_TO_INPUT = By.id("effTo");

    // ---------- Action Buttons ----------
    private static final By UPDATE_REGISTRY_BTN = By.cssSelector("main button[type='submit']");
    private static final By REVERT_CHANGES_BTN = By.xpath(
            "//main//button[@type='button' and contains(normalize-space(),'Revert Changes')]");
    private static final By CANCEL_BTN = By.xpath(
            "//main//button[@type='button' and contains(normalize-space(),'Cancel')]");

    // ---------- Calendar, Validation & Feedback ----------
    private static final By OPEN_DATE_PANEL = By.cssSelector(".ant-picker-dropdown:not(.ant-picker-dropdown-hidden)");
    private static final By LOADING_SPINNER = By.cssSelector(".ant-spin-spinning, main button.ant-btn-loading");
    private static final By FIELD_ERRORS = By.cssSelector(".ant-form-item-explain-error");
    private static final By TOAST_MESSAGES = By.cssSelector(
            ".ant-message-notice-content, .ant-notification-notice-message, .ant-notification-notice-description, .ant-alert-message");

    private static final DateTimeFormatter CELL_TITLE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private final WebDriver driver;
    private final WebDriverWait wait;

    public MasterCptModifyPage(WebDriver driver) {
        if (driver == null) {
            throw new IllegalArgumentException(
                    "WebDriver is NULL. Initialize driver before creating MasterCptModifyPage.");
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

    private void waitForSpinnersGone() {
        try {
            wait.until(ExpectedConditions.invisibilityOfElementLocated(LOADING_SPINNER));
        } catch (TimeoutException ignored) {
            // proceed
        }
    }

    private void clearAndType(By locator, String value) {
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

    private void blurField() {
        WebElement title = driver.findElements(PAGE_TITLE).stream().findFirst().orElse(null);
        if (title != null) {
            new Actions(driver).moveToElement(title).click().perform();
        }
    }

    private void setDateByKeyboard(By locator, String mmDdYyyy) {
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
                if (mmDdYyyy != null && !mmDdYyyy.isEmpty()) {
                    el.sendKeys(mmDdYyyy);
                }
                // Commit Ant Design DatePicker via TAB + heading click (never Keys.ENTER)
                el.sendKeys(Keys.TAB);
                blurField();
                return;
            } catch (StaleElementReferenceException e) {
                if (attempt == 2) {
                    throw e;
                }
            }
        }
    }

    private void selectDateViaCalendar(By inputLocator, LocalDate targetDate) {
        WebElement inp = wait.until(ExpectedConditions.visibilityOfElementLocated(inputLocator));
        scrollCenter(inp);
        try {
            inp.click();
        } catch (ElementClickInterceptedException e) {
            js().executeScript("arguments[0].click();", inp);
        }
        wait.until(ExpectedConditions.visibilityOfElementLocated(OPEN_DATE_PANEL));

        int targetYear = targetDate.getYear();
        int targetMonth = targetDate.getMonthValue();

        for (int guard = 0; guard < 25; guard++) {
            int currentYear = readVisibleCalendarYear();
            if (currentYear == targetYear) {
                break;
            }
            String btnCls = currentYear < targetYear
                    ? ".ant-picker-header-super-next-btn"
                    : ".ant-picker-header-super-prev-btn";
            WebElement navBtn = wait.until(ExpectedConditions.elementToBeClickable(
                    By.cssSelector(".ant-picker-dropdown:not(.ant-picker-dropdown-hidden) " + btnCls)));
            js().executeScript("arguments[0].click();", navBtn);
        }

        for (int guard = 0; guard < 14; guard++) {
            int currentMonth = readVisibleCalendarMonth();
            if (currentMonth == targetMonth) {
                break;
            }
            String btnCls = currentMonth < targetMonth
                    ? ".ant-picker-header-next-btn"
                    : ".ant-picker-header-prev-btn";
            WebElement navBtn = wait.until(ExpectedConditions.elementToBeClickable(
                    By.cssSelector(".ant-picker-dropdown:not(.ant-picker-dropdown-hidden) " + btnCls)));
            js().executeScript("arguments[0].click();", navBtn);
        }

        String cellTitle = targetDate.format(CELL_TITLE_FMT);
        By dayCell = By.cssSelector(
                ".ant-picker-dropdown:not(.ant-picker-dropdown-hidden) td[title='" + cellTitle + "']");
        WebElement cell = wait.until(ExpectedConditions.elementToBeClickable(dayCell));
        js().executeScript("arguments[0].click();", cell);
        try {
            new WebDriverWait(driver, Duration.ofSeconds(4))
                    .until(ExpectedConditions.invisibilityOfElementLocated(OPEN_DATE_PANEL));
        } catch (TimeoutException ignored) {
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

    private void clearDateField(By locator) {
        WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
        scrollCenter(el);
        WebElement picker = el.findElement(By.xpath("./ancestor::div[contains(@class,'ant-picker')][1]"));
        new Actions(driver).moveToElement(picker).perform();
        List<WebElement> clearIcons = picker.findElements(By.cssSelector(".ant-picker-clear, .anticon-close-circle"));
        if (!clearIcons.isEmpty()) {
            js().executeScript("arguments[0].click();", clearIcons.get(0));
        } else {
            el.click();
            el.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.DELETE, Keys.TAB);
        }
        blurField();
    }

    private void installUpdateXhrHook() {
        js().executeScript(
                "window.__mcptModDoneSeq = window.__mcptModDoneSeq || 0;"
                        + "if (!window.__mcptModHooked) {"
                        + "  window.__mcptModHooked = true;"
                        + "  const oo = XMLHttpRequest.prototype.open, os = XMLHttpRequest.prototype.send;"
                        + "  XMLHttpRequest.prototype.open = function(m, u) { this.__u = u; return oo.apply(this, arguments); };"
                        + "  XMLHttpRequest.prototype.send = function() {"
                        + "    if (this.__u && (this.__u.includes('cpt') || this.__u.includes('modify') || this.__u.includes('update'))) {"
                        + "      this.addEventListener('loadend', () => { window.__mcptModDoneSeq = (window.__mcptModDoneSeq || 0) + 1; });"
                        + "    }"
                        + "    return os.apply(this, arguments);"
                        + "  };"
                        + "  const origFetch = window.fetch;"
                        + "  if (origFetch) {"
                        + "    window.fetch = function(url) {"
                        + "      const p = origFetch.apply(this, arguments);"
                        + "      const u = typeof url === 'string' ? url : (url && url.url ? url.url : '');"
                        + "      if (u.includes('cpt') || u.includes('modify') || u.includes('update')) {"
                        + "        p.finally(() => { window.__mcptModDoneSeq = (window.__mcptModDoneSeq || 0) + 1; });"
                        + "      }"
                        + "      return p;"
                        + "    };"
                        + "  }"
                        + "}");
    }

    private long readUpdateDoneSeq() {
        Object val = js().executeScript("return window.__mcptModDoneSeq || 0;");
        return val instanceof Number ? ((Number) val).longValue() : 0L;
    }

    // ==================== Page State & Verification ====================

    public void waitForPageLoaded() {
        wait.until(ExpectedConditions.urlContains(MODIFY_PATH));
        wait.until(ExpectedConditions.visibilityOfElementLocated(PAGE_TITLE));
        wait.until(ExpectedConditions.visibilityOfElementLocated(CPT_IDENTIFIER_INPUT));
        wait.until(ExpectedConditions.visibilityOfElementLocated(MARKET_VALUATION_INPUT));
        wait.until(ExpectedConditions.visibilityOfElementLocated(DESCRIPTION_TEXTAREA));
        wait.until(ExpectedConditions.visibilityOfElementLocated(EFFECTIVE_FROM_INPUT));
        wait.until(ExpectedConditions.visibilityOfElementLocated(EFFECTIVE_TO_INPUT));
        wait.until(ExpectedConditions.visibilityOfElementLocated(UPDATE_REGISTRY_BTN));
        waitForSpinnersGone();
        // Wait for async React form hydration so all pre-populated fields settle before editing
        try {
            new WebDriverWait(driver, Duration.ofSeconds(12))
                    .until(d -> !getCptIdentifierValue().isEmpty()
                            && !getDescriptionValue().isEmpty()
                            && !getEffectiveFromValue().isEmpty()
                            && !getEffectiveToValue().isEmpty());
        } catch (TimeoutException ignored) {
            // Checked in caller assertions
        }
    }

    public boolean isModifyPageDisplayed() {
        return getApplnUrl().contains(MODIFY_PATH)
                && !driver.findElements(CPT_IDENTIFIER_INPUT).isEmpty()
                && !driver.findElements(DESCRIPTION_TEXTAREA).isEmpty()
                && !driver.findElements(UPDATE_REGISTRY_BTN).isEmpty();
    }

    public String getPageHeading() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(PAGE_TITLE)).getText().trim();
    }

    public boolean areAllSectionAndActionElementsVisible() {
        String mainText = driver.findElement(By.tagName("main")).getText();
        return mainText.contains("Code Metadata")
                && mainText.contains("Life-cycle & Validity")
                && !driver.findElements(BACK_BTN).isEmpty()
                && !driver.findElements(UPDATE_REGISTRY_BTN).isEmpty()
                && !driver.findElements(REVERT_CHANGES_BTN).isEmpty()
                && !driver.findElements(CANCEL_BTN).isEmpty();
    }

    public boolean hasDollarIconOnValuationField() {
        Object res = js().executeScript(
                "const el = document.getElementById('pri');"
                        + "const wrap = el ? el.closest('.ant-input-number-affix-wrapper, .ant-form-item-control-input') : null;"
                        + "return wrap ? (wrap.querySelector('[aria-label=\"dollar\"], .anticon-dollar') !== null) : false;");
        return Boolean.TRUE.equals(res);
    }

    public boolean isCptIdentifierReadOnlyOrDisabled() {
        WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(CPT_IDENTIFIER_INPUT));
        String ro = el.getDomAttribute("readonly");
        String dis = el.getDomAttribute("disabled");
        return !el.isEnabled() || ro != null || dis != null;
    }

    // ==================== Field Readers & Writers ====================

    public String getCptIdentifierValue() {
        String v = wait.until(ExpectedConditions.presenceOfElementLocated(CPT_IDENTIFIER_INPUT)).getDomProperty("value");
        return v == null ? "" : v.trim();
    }

    public String getMarketValuationValue() {
        String v = wait.until(ExpectedConditions.presenceOfElementLocated(MARKET_VALUATION_INPUT)).getDomProperty("value");
        return v == null ? "" : v.trim();
    }

    public String getDescriptionValue() {
        String v = wait.until(ExpectedConditions.presenceOfElementLocated(DESCRIPTION_TEXTAREA)).getDomProperty("value");
        return v == null ? "" : v;
    }

    public String getDescriptionCounterText() {
        List<WebElement> els = driver.findElements(DESCRIPTION_COUNTER_WRAP);
        if (els.isEmpty()) {
            return "";
        }
        String dc = els.get(0).getDomAttribute("data-count");
        return dc == null ? "" : dc.trim();
    }

    public String getEffectiveFromValue() {
        String v = wait.until(ExpectedConditions.presenceOfElementLocated(EFFECTIVE_FROM_INPUT)).getDomProperty("value");
        return v == null ? "" : v.trim();
    }

    public String getEffectiveToValue() {
        String v = wait.until(ExpectedConditions.presenceOfElementLocated(EFFECTIVE_TO_INPUT)).getDomProperty("value");
        return v == null ? "" : v.trim();
    }

    public void enterCptIdentifier(String code) {
        clearAndType(CPT_IDENTIFIER_INPUT, code);
    }

    public void clearCptIdentifier() {
        clearAndType(CPT_IDENTIFIER_INPUT, "");
    }

    public void enterMarketValuation(String valuation) {
        clearAndType(MARKET_VALUATION_INPUT, valuation);
        wait.until(ExpectedConditions.visibilityOfElementLocated(MARKET_VALUATION_INPUT)).sendKeys(Keys.TAB);
        blurField();
    }

    public void enterDescription(String description) {
        clearAndType(DESCRIPTION_TEXTAREA, description);
    }

    public void clearDescription() {
        clearAndType(DESCRIPTION_TEXTAREA, "");
    }

    public void enterEffectiveFromByKeyboard(String mmDdYyyy) {
        setDateByKeyboard(EFFECTIVE_FROM_INPUT, mmDdYyyy);
    }

    public void enterEffectiveToByKeyboard(String mmDdYyyy) {
        setDateByKeyboard(EFFECTIVE_TO_INPUT, mmDdYyyy);
    }

    public void selectEffectiveFromCalendar(LocalDate date) {
        selectDateViaCalendar(EFFECTIVE_FROM_INPUT, date);
    }

    public void selectEffectiveToCalendar(LocalDate date) {
        selectDateViaCalendar(EFFECTIVE_TO_INPUT, date);
    }

    public void clearEffectiveFrom() {
        clearDateField(EFFECTIVE_FROM_INPUT);
    }

    public void clearEffectiveTo() {
        clearDateField(EFFECTIVE_TO_INPUT);
    }

    // ==================== Form Actions ====================

    public void clickBack() {
        safeClick(BACK_BTN);
        wait.until(ExpectedConditions.urlContains(MasterCptSearchPage.SEARCH_PATH));
    }

    public void clickCancel() {
        safeClick(CANCEL_BTN);
        wait.until(ExpectedConditions.urlContains(MasterCptSearchPage.SEARCH_PATH));
    }

    public void clickRevertChanges() {
        safeClick(REVERT_CHANGES_BTN);
        waitForSpinnersGone();
    }

    public String clickUpdateRegistryAndCaptureFeedback() {
        installUpdateXhrHook();
        long beforeSeq = readUpdateDoneSeq();
        safeClick(UPDATE_REGISTRY_BTN);
        return waitAfterUpdateClick(beforeSeq);
    }

    public String doubleClickUpdateRegistryAndCaptureFeedback() {
        installUpdateXhrHook();
        long beforeSeq = readUpdateDoneSeq();
        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(UPDATE_REGISTRY_BTN));
        scrollCenter(btn);
        try {
            btn.click();
        } catch (ElementClickInterceptedException e) {
            js().executeScript("arguments[0].click();", btn);
        }
        // Second rapid click; if first click already triggered navigation/unmount, treat stale element cleanly
        try {
            List<WebElement> btns = driver.findElements(UPDATE_REGISTRY_BTN);
            if (!btns.isEmpty() && btns.get(0).isEnabled()) {
                btns.get(0).click();
            }
        } catch (StaleElementReferenceException | ElementClickInterceptedException ignored) {
            // Expected when first click already disabled button or navigated away
        }
        return waitAfterUpdateClick(beforeSeq);
    }

    private String waitAfterUpdateClick(long beforeSeq) {
        final String[] captured = {""};
        try {
            new WebDriverWait(driver, Duration.ofSeconds(15)).until(d -> {
                List<String> toasts = getToastMessages();
                if (!toasts.isEmpty()) {
                    captured[0] = String.join(" | ", toasts);
                    return true;
                }
                List<String> errors = getInlineErrors();
                if (!errors.isEmpty()) {
                    captured[0] = "INLINE: " + String.join(" | ", errors);
                    return true;
                }
                if (d.getCurrentUrl().contains(MasterCptSearchPage.SEARCH_PATH)) {
                    captured[0] = "REDIRECTED_TO_SEARCH";
                    return true;
                }
                return readUpdateDoneSeq() > beforeSeq;
            });
        } catch (TimeoutException ignored) {
            // proceed
        }
        waitForSpinnersGone();
        if (captured[0].isEmpty()) {
            List<String> toasts = getToastMessages();
            List<String> errors = getInlineErrors();
            if (!toasts.isEmpty()) {
                captured[0] = String.join(" | ", toasts);
            } else if (!errors.isEmpty()) {
                captured[0] = "INLINE: " + String.join(" | ", errors);
            } else if (driver.getCurrentUrl().contains(MasterCptSearchPage.SEARCH_PATH)) {
                captured[0] = "REDIRECTED_TO_SEARCH";
            }
        }
        return captured[0];
    }

    // ==================== Validation, Feedback & Layout ====================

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
                // ignore
            }
        }
        return msgs;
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

    public boolean hasHorizontalOverflow() {
        Object overflow = js().executeScript(
                "return document.documentElement.scrollWidth > (document.documentElement.clientWidth + 4);");
        return Boolean.TRUE.equals(overflow);
    }
}
