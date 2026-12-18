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
 * Page Object for Search/Modify -> Billing Details -> Practice ICD10 Code -> Modify ICD Code
 * (/codes/icd10/modify?effdate=MM/DD/YYYY&icd=CODE).
 * Strictly uses By.id and CSS selectors with explicit WebDriverWait + ExpectedConditions (zero Thread.sleep).
 */
public class PracticeIcd10ModifyPage extends BaseClass {

    public static final String MODIFY_PATH = "/codes/icd10/modify";

    // ---------- Heading & Mandatory Notice (verified live QA DOM) ----------
    private static final By PAGE_TITLE = By.cssSelector("main h2.themed-title");
    private static final By MANDATORY_NOTICE = By.cssSelector("main span.ant-typography-secondary");

    // ---------- Form Fields (verified live QA DOM IDs) ----------
    private static final By PRACTICE_ICD_CODE_INPUT = By.id("icdcd");
    private static final By DESCRIPTION_TEXTAREA = By.id("des");
    private static final By EFFECTIVE_FROM_INPUT = By.id("effFrom");
    private static final By EFFECTIVE_TO_INPUT = By.id("effTo");

    // ---------- Action Buttons ----------
    private static final By SUBMIT_BTN = By.xpath("//main//button[@type='submit' and normalize-space()='Submit']");
    private static final By CLEAR_BTN = By.xpath("//main//button[@type='button' and normalize-space()='Clear']");
    private static final By CANCEL_BTN = By.xpath("//main//button[@type='button' and normalize-space()='Cancel']");

    // ---------- Calendar, Validation & Feedback ----------
    private static final By OPEN_DATE_PANEL = By.cssSelector(".ant-picker-dropdown:not(.ant-picker-dropdown-hidden)");
    private static final By LOADING_SPINNER = By.cssSelector(".ant-spin-spinning, main button.ant-btn-loading");
    private static final By FIELD_ERRORS = By.cssSelector(".ant-form-item-explain-error");
    private static final By TOAST_MESSAGES = By.cssSelector(
            ".ant-message-notice-content, .ant-notification-notice-message, .ant-notification-notice-description, .ant-alert-message");

    private static final DateTimeFormatter CELL_TITLE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private final WebDriver driver;
    private final WebDriverWait wait;

    public PracticeIcd10ModifyPage(WebDriver driver) {
        if (driver == null) {
            throw new IllegalArgumentException(
                    "WebDriver is NULL. Initialize driver before creating PracticeIcd10ModifyPage.");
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
                // Commit Ant Design DatePicker via TAB + heading click (never Keys.ENTER which can submit form)
                el.sendKeys(Keys.TAB);
                WebElement title = driver.findElements(PAGE_TITLE).stream().findFirst().orElse(null);
                if (title != null) {
                    new Actions(driver).moveToElement(title).click().perform();
                }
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

        for (int guard = 0; guard < 20; guard++) {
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
        WebElement title = driver.findElements(PAGE_TITLE).stream().findFirst().orElse(null);
        if (title != null) {
            new Actions(driver).moveToElement(title).click().perform();
        }
    }

    // ==================== Page State & Verification ====================

    public void waitForPageLoaded() {
        wait.until(ExpectedConditions.urlContains(MODIFY_PATH));
        wait.until(ExpectedConditions.visibilityOfElementLocated(PAGE_TITLE));
        wait.until(ExpectedConditions.visibilityOfElementLocated(PRACTICE_ICD_CODE_INPUT));
        wait.until(ExpectedConditions.visibilityOfElementLocated(DESCRIPTION_TEXTAREA));
        wait.until(ExpectedConditions.visibilityOfElementLocated(EFFECTIVE_FROM_INPUT));
        wait.until(ExpectedConditions.visibilityOfElementLocated(EFFECTIVE_TO_INPUT));
        wait.until(ExpectedConditions.visibilityOfElementLocated(SUBMIT_BTN));
        waitForSpinnersGone();
        // Wait for async record hydration (icdcd, description, effFrom, and effTo all populated)
        try {
            new WebDriverWait(driver, Duration.ofSeconds(12))
                    .until(d -> !getPracticeIcdCodeValue().isEmpty()
                            && !getDescriptionValue().isEmpty()
                            && !getEffectiveFromValue().isEmpty()
                            && !getEffectiveToValue().isEmpty());
        } catch (TimeoutException ignored) {
            // Checked in caller assertions
        }
    }

    public boolean isModifyPageDisplayed() {
        return getApplnUrl().contains(MODIFY_PATH)
                && !driver.findElements(PRACTICE_ICD_CODE_INPUT).isEmpty()
                && !driver.findElements(DESCRIPTION_TEXTAREA).isEmpty()
                && !driver.findElements(SUBMIT_BTN).isEmpty();
    }

    public String getPageHeading() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(PAGE_TITLE)).getText().trim();
    }

    public String getMandatoryNoticeText() {
        List<WebElement> notices = driver.findElements(MANDATORY_NOTICE);
        return notices.isEmpty() ? "" : notices.get(0).getText().trim();
    }

    public boolean isPracticeIcdCodeReadOnlyOrDisabled() {
        WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(PRACTICE_ICD_CODE_INPUT));
        String ro = el.getDomAttribute("readonly");
        String dis = el.getDomAttribute("disabled");
        return !el.isEnabled() || ro != null || dis != null;
    }

    public String attemptEditPracticeIcdCode(String textToTry) {
        WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(PRACTICE_ICD_CODE_INPUT));
        scrollCenter(el);
        try {
            el.click();
            el.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE, textToTry);
        } catch (Exception ignored) {
            // Expected if disabled/non-interactable
        }
        return getPracticeIcdCodeValue();
    }

    public boolean areActionButtonsVisible() {
        return !driver.findElements(SUBMIT_BTN).isEmpty()
                && !driver.findElements(CLEAR_BTN).isEmpty()
                && !driver.findElements(CANCEL_BTN).isEmpty();
    }

    // ==================== Field Readers & Writers ====================

    public String getPracticeIcdCodeValue() {
        String v = wait.until(ExpectedConditions.presenceOfElementLocated(PRACTICE_ICD_CODE_INPUT)).getDomProperty("value");
        return v == null ? "" : v.trim();
    }

    public String getDescriptionValue() {
        String v = wait.until(ExpectedConditions.presenceOfElementLocated(DESCRIPTION_TEXTAREA)).getDomProperty("value");
        return v == null ? "" : v;
    }

    public String getEffectiveFromValue() {
        String v = wait.until(ExpectedConditions.presenceOfElementLocated(EFFECTIVE_FROM_INPUT)).getDomProperty("value");
        return v == null ? "" : v.trim();
    }

    public String getEffectiveToValue() {
        String v = wait.until(ExpectedConditions.presenceOfElementLocated(EFFECTIVE_TO_INPUT)).getDomProperty("value");
        return v == null ? "" : v.trim();
    }

    public void enterDescription(String description) {
        clearAndType(DESCRIPTION_TEXTAREA, description);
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

    // ==================== Actions & Outcomes ====================

    public void clickSubmit() {
        safeClick(SUBMIT_BTN);
    }

    public void doubleClickSubmit() {
        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(SUBMIT_BTN));
        scrollCenter(btn);
        try {
            btn.click();
        } catch (ElementClickInterceptedException e) {
            js().executeScript("arguments[0].click();", btn);
        }
        try {
            btn.click();
        } catch (StaleElementReferenceException | ElementClickInterceptedException ignored) {
            // Expected when first click navigates or disables button
        }
    }

    public void clickClear() {
        safeClick(CLEAR_BTN);
    }

    public void clickCancel() {
        safeClick(CANCEL_BTN);
    }

    public String waitForFeedbackOrNavigation(int timeoutSec) {
        try {
            return new WebDriverWait(driver, Duration.ofSeconds(timeoutSec)).until(d -> {
                String toast = getToastOrAlertText();
                if (!toast.isEmpty()) {
                    return toast;
                }
                List<String> errs = getValidationErrors();
                if (!errs.isEmpty()) {
                    return String.join(" | ", errs);
                }
                if (d.getCurrentUrl().contains(PracticeIcd10SearchPage.SEARCH_PATH)
                        || d.getCurrentUrl().contains("/login")) {
                    return "NAVIGATED:" + d.getCurrentUrl();
                }
                return null;
            });
        } catch (TimeoutException e) {
            return "";
        }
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
                    String txt = e.getText().trim();
                    if (!txt.toLowerCase(Locale.ROOT).contains("welcome back")
                            && !sb.toString().contains(txt)) {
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
