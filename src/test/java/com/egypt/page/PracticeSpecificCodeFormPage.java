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
 * Page Object for Create / Modify CPT Code (/codes/cpt/create and /codes/cpt/create?cptcd=...&codeType=...).
 * Prioritizes By.id and CSS selectors with strict WebDriverWait + ExpectedConditions (zero Thread.sleep).
 */
public class PracticeSpecificCodeFormPage extends BaseClass {

    public static final String CREATE_PATH = "/codes/cpt/create";

    // ---------- Header & Mandatory Notice ----------
    private static final By PAGE_TITLE = By.cssSelector("h2.themed-title");
    private static final By GO_BACK_BTN = By.xpath("//button[@type='button' and normalize-space()='Go Back']");

    // ---------- Form Fields (verified live QA DOM IDs) ----------
    private static final By CODE_TYPE_INPUT = By.id("codeType");
    private static final By FEE_SCHEDULE_INPUT = By.id("feeSchedule");
    private static final By ENTER_CODE_INPUT = By.id("enterCode");
    private static final By NEW_PRACTICE_CODE_INPUT = By.id("cptcd");
    private static final By MODIFIER_INPUT = By.id("modifier");
    private static final By DEFAULT_INSURANCE_PRICE_INPUT = By.id("deprice");
    private static final By PERCENTAGE_INPUT = By.id("percentage");
    private static final By ADJUSTED_FINAL_PRICE_INPUT = By.id("adjustedFinalPrice");
    private static final By APPROVAL_TYPE_INPUT = By.id("approval");
    private static final By DESCRIPTION_TEXTAREA = By.id("des");
    private static final By EFFECTIVE_FROM_INPUT = By.id("effFrom");
    private static final By EFFECTIVE_TO_INPUT = By.id("effTo");
    private static final By REMARKS_TEXTAREA = By.id("rem");

    // ---------- Form Action Buttons ----------
    private static final By SUBMIT_BTN = By.xpath("//form//button[@type='submit' and normalize-space()='Submit']");
    private static final By CLEAR_BTN = By.xpath("//form//button[@type='button' and normalize-space()='Clear']");
    private static final By CANCEL_BTN = By.xpath("//form//button[@type='button' and normalize-space()='Cancel']");

    // ---------- Dropdown, Validation & Feedback ----------
    private static final By OPEN_DROPDOWN = By.cssSelector(".ant-select-dropdown:not(.ant-select-dropdown-hidden)");
    private static final By LOADING_SPINNER = By.cssSelector(".ant-spin-spinning");
    private static final By FIELD_ERRORS = By.cssSelector(".ant-form-item-explain-error");
    private static final By TOAST_MESSAGES = By.cssSelector(
            ".ant-message-notice-content, .ant-notification-notice-message, .ant-notification-notice-description, .ant-alert-message");

    private final WebDriver driver;
    private final WebDriverWait wait;

    public PracticeSpecificCodeFormPage(WebDriver driver) {
        if (driver == null) {
            throw new IllegalArgumentException(
                    "WebDriver is NULL. Initialize driver before creating PracticeSpecificCodeFormPage.");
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

    private void setDateField(By locator, String dateMmDdYyyy) {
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
                if (dateMmDdYyyy != null && !dateMmDdYyyy.isEmpty()) {
                    el.sendKeys(dateMmDdYyyy);
                }
                // Use TAB + click heading to commit Ant Design DatePicker without triggering form ENTER submit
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

    private void clearDateField(By locator) {
        WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
        scrollCenter(el);
        WebElement picker = el.findElement(By.xpath("./ancestor::div[contains(@class,'ant-picker')][1]"));
        new Actions(driver).moveToElement(picker).perform();
        List<WebElement> clearIcon = picker.findElements(By.cssSelector(".ant-picker-clear"));
        if (!clearIcon.isEmpty()) {
            js().executeScript("arguments[0].click();", clearIcon.get(0));
        } else {
            el.click();
            el.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.DELETE, Keys.TAB);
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

    private void selectDropdownByText(By inputLocator, String optionText) {
        closeAnyOpenDropdown();
        WebElement selector = antSelectSelector(inputLocator);
        scrollCenter(selector);
        try {
            selector.click();
        } catch (Exception e) {
            js().executeScript("arguments[0].click();", selector);
        }
        WebElement dropdown = wait.until(d -> {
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
            // proceed
        }
    }

    // ==================== Page State & Navigation ====================

    public void waitForPageLoaded() {
        wait.until(ExpectedConditions.urlContains(CREATE_PATH));
        // Wait on form-exclusive controls (effFrom & enterCode) so we never match Search page's #cptcd
        wait.until(ExpectedConditions.visibilityOfElementLocated(ENTER_CODE_INPUT));
        wait.until(ExpectedConditions.visibilityOfElementLocated(EFFECTIVE_FROM_INPUT));
        wait.until(ExpectedConditions.visibilityOfElementLocated(DESCRIPTION_TEXTAREA));
        waitForSpinnersGone();
    }

    public void openCreateDirectly(String baseUrl) {
        goToUrl(baseUrl.replaceAll("/$", "") + CREATE_PATH);
    }

    public void openModifyDirectly(String baseUrl, String queryParams) {
        goToUrl(baseUrl.replaceAll("/$", "") + CREATE_PATH + queryParams);
    }

    public boolean isFormPageDisplayed() {
        return getApplnUrl().contains(CREATE_PATH)
                && !driver.findElements(ENTER_CODE_INPUT).isEmpty()
                && !driver.findElements(EFFECTIVE_FROM_INPUT).isEmpty();
    }

    public String getPageHeading() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(PAGE_TITLE)).getText().trim();
    }

    public boolean isNewPracticeSpecificCodeDisabled() {
        WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(NEW_PRACTICE_CODE_INPUT));
        return !el.isEnabled() || el.getDomAttribute("disabled") != null;
    }

    // ==================== Field Entry ====================

    public void selectCodeType(String codeType) {
        selectDropdownByText(CODE_TYPE_INPUT, codeType);
    }

    public void selectFeeSchedule(String yesOrNo) {
        selectDropdownByText(FEE_SCHEDULE_INPUT, yesOrNo);
    }

    public void enterCode(String code) {
        clearAndType(ENTER_CODE_INPUT, code);
    }

    public void enterNewPracticeSpecificCode(String code) {
        clearAndType(NEW_PRACTICE_CODE_INPUT, code);
    }

    public void enterModifier(String modifier) {
        clearAndType(MODIFIER_INPUT, modifier);
    }

    public void enterDefaultInsurancePrice(String price) {
        clearAndType(DEFAULT_INSURANCE_PRICE_INPUT, price);
    }

    public void enterPercentage(String pct) {
        clearAndType(PERCENTAGE_INPUT, pct);
    }

    public void enterAdjustedFinalPrice(String price) {
        clearAndType(ADJUSTED_FINAL_PRICE_INPUT, price);
    }

    public void selectApprovalType(String approvalType) {
        selectDropdownByText(APPROVAL_TYPE_INPUT, approvalType);
    }

    public void enterDescription(String description) {
        clearAndType(DESCRIPTION_TEXTAREA, description);
    }

    public void enterEffectiveFrom(String dateMmDdYyyy) {
        setDateField(EFFECTIVE_FROM_INPUT, dateMmDdYyyy);
    }

    public void enterEffectiveTo(String dateMmDdYyyy) {
        setDateField(EFFECTIVE_TO_INPUT, dateMmDdYyyy);
    }

    public void clearEffectiveFrom() {
        clearDateField(EFFECTIVE_FROM_INPUT);
    }

    public void clearEffectiveTo() {
        clearDateField(EFFECTIVE_TO_INPUT);
    }

    public void enterRemarks(String remarks) {
        clearAndType(REMARKS_TEXTAREA, remarks);
    }

    public void fillForm(Map<String, String> data) {
        if (data.containsKey("codeType") && !data.get("codeType").isEmpty()) {
            selectCodeType(data.get("codeType"));
        }
        if (data.containsKey("feeSchedule") && !data.get("feeSchedule").isEmpty()) {
            selectFeeSchedule(data.get("feeSchedule"));
        }
        if (data.containsKey("enterCode")) {
            enterCode(data.get("enterCode"));
        }
        if (data.containsKey("newPracticeCode") && !isNewPracticeSpecificCodeDisabled()) {
            enterNewPracticeSpecificCode(data.get("newPracticeCode"));
        }
        if (data.containsKey("modifier")) {
            enterModifier(data.get("modifier"));
        }
        if (data.containsKey("defaultInsurancePrice")) {
            enterDefaultInsurancePrice(data.get("defaultInsurancePrice"));
        }
        if (data.containsKey("percentage")) {
            enterPercentage(data.get("percentage"));
        }
        if (data.containsKey("adjustedFinalPrice")) {
            enterAdjustedFinalPrice(data.get("adjustedFinalPrice"));
        }
        if (data.containsKey("approvalType") && !data.get("approvalType").isEmpty()) {
            selectApprovalType(data.get("approvalType"));
        }
        if (data.containsKey("description")) {
            enterDescription(data.get("description"));
        }
        if (data.containsKey("effectiveFrom")) {
            if (data.get("effectiveFrom").isEmpty()) {
                clearEffectiveFrom();
            } else {
                enterEffectiveFrom(data.get("effectiveFrom"));
            }
        }
        if (data.containsKey("effectiveTo")) {
            if (data.get("effectiveTo").isEmpty()) {
                clearEffectiveTo();
            } else {
                enterEffectiveTo(data.get("effectiveTo"));
            }
        }
        if (data.containsKey("remarks")) {
            enterRemarks(data.get("remarks"));
        }
    }

    // ==================== Field Readers ====================

    public String getSelectedCodeType() {
        return getSelectedDropdownText(CODE_TYPE_INPUT);
    }

    public String getSelectedFeeSchedule() {
        return getSelectedDropdownText(FEE_SCHEDULE_INPUT);
    }

    public String getSelectedApprovalType() {
        return getSelectedDropdownText(APPROVAL_TYPE_INPUT);
    }

    public String getEnterCodeValue() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(ENTER_CODE_INPUT)).getDomProperty("value");
    }

    public String getNewPracticeSpecificCodeValue() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(NEW_PRACTICE_CODE_INPUT)).getDomProperty("value");
    }

    public String getModifierValue() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(MODIFIER_INPUT)).getDomProperty("value");
    }

    public String getDefaultInsurancePriceValue() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(DEFAULT_INSURANCE_PRICE_INPUT)).getDomProperty("value");
    }

    public String getPercentageValue() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(PERCENTAGE_INPUT)).getDomProperty("value");
    }

    public String getAdjustedFinalPriceValue() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(ADJUSTED_FINAL_PRICE_INPUT)).getDomProperty("value");
    }

    public String getDescriptionValue() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(DESCRIPTION_TEXTAREA)).getDomProperty("value");
    }

    public String getEffectiveFromValue() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(EFFECTIVE_FROM_INPUT)).getDomProperty("value");
    }

    public String getEffectiveToValue() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(EFFECTIVE_TO_INPUT)).getDomProperty("value");
    }

    public String getRemarksValue() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(REMARKS_TEXTAREA)).getDomProperty("value");
    }

    public Map<String, String> readAllFieldValues() {
        Map<String, String> values = new LinkedHashMap<>();
        values.put("codeType", getSelectedCodeType());
        values.put("feeSchedule", getSelectedFeeSchedule());
        values.put("enterCode", getEnterCodeValue());
        values.put("newPracticeCode", getNewPracticeSpecificCodeValue());
        values.put("modifier", getModifierValue());
        values.put("defaultInsurancePrice", getDefaultInsurancePriceValue());
        values.put("percentage", getPercentageValue());
        values.put("adjustedFinalPrice", getAdjustedFinalPriceValue());
        values.put("approvalType", getSelectedApprovalType());
        values.put("description", getDescriptionValue());
        values.put("effectiveFrom", getEffectiveFromValue());
        values.put("effectiveTo", getEffectiveToValue());
        values.put("remarks", getRemarksValue());
        return values;
    }

    // ==================== Form Actions ====================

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
            // Expected when first click immediately disables button or navigates away
        }
    }

    public void clickClear() {
        safeClick(CLEAR_BTN);
    }

    public void clickCancel() {
        safeClick(CANCEL_BTN);
    }

    public void clickGoBack() {
        safeClick(GO_BACK_BTN);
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
                if (d.getCurrentUrl().contains(PracticeSpecificCodeSearchPage.SEARCH_PATH)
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
                    if (!sb.toString().contains(txt)) {
                        sb.append(txt).append(" ");
                    }
                }
            } catch (StaleElementReferenceException ignored) {
                // ignore
            }
        }
        return sb.toString().trim();
    }

    public void expireSessionStorageAndCookies() {
        js().executeScript("window.localStorage.clear(); window.sessionStorage.clear();");
        driver.manage().deleteAllCookies();
    }

    public boolean isSafeFromXssAndDbErrors() {
        try {
            Alert alert = driver.switchTo().alert();
            alert.dismiss();
            return false;
        } catch (Exception ignored) {
            // Expected: no alert
        }
        String body = driver.findElement(By.tagName("body")).getText().toLowerCase(Locale.ROOT);
        return !body.contains("whitelabel error page")
                && !body.contains("http status 500")
                && !body.contains("jdbcconnectionexception")
                && !body.contains("sqlgrammarexception")
                && !body.contains("entitymanager");
    }
}
