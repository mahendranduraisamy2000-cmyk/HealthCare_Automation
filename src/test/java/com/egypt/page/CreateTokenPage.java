package com.egypt.page;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import org.openqa.selenium.By;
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
 * Page Object for Create New Token (/appointment/token/create?pid=...).
 * Prioritizes By.id and CSS selectors with strict WebDriverWait + ExpectedConditions (zero Thread.sleep).
 */
public class CreateTokenPage extends BaseClass {

    public static final String CREATE_TOKEN_PATH = "/appointment/token/create";

    // ---------- Form Controls (verified live DOM IDs) ----------
    private static final By PAGE_HEADING = By.xpath("//h2[normalize-space()='Create New Token'] | //h3[normalize-space()='Create New Token']");
    private static final By LOCATION_INPUT = By.id("oid");
    private static final By PHYSICIAN_INPUT = By.id("doid");
    private static final By PURPOSE_INPUT = By.id("reason");
    private static final By NOTES_TEXTAREA = By.id("notes");
    private static final By CREATE_TOKEN_BTN = By.cssSelector("button[type='submit']");
    private static final By CANCEL_BTN = By.xpath("//button[@type='button' and normalize-space()='Cancel']");

    // ---------- Dropdown & Validation Selectors ----------
    private static final By OPEN_DROPDOWN = By.cssSelector(".ant-select-dropdown:not(.ant-select-dropdown-hidden)");
    private static final By OPEN_DROPDOWN_OPTIONS = By.cssSelector(".ant-select-dropdown:not(.ant-select-dropdown-hidden) .ant-select-item-option");
    private static final By ALL_FIELD_ERRORS = By.cssSelector(".ant-form-item-explain-error");
    private static final By LOADING_SPINNER = By.cssSelector(".ant-spin-spinning");

    private final WebDriver driver;
    private final WebDriverWait wait;

    public CreateTokenPage(WebDriver driver) {
        if (driver == null) {
            throw new IllegalArgumentException("WebDriver is NULL. Initialize driver before creating CreateTokenPage.");
        }
        this.driver = driver;
        int timeout = Math.max(15, ConfigReader.getInt("wait.explicit"));
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(timeout));
    }

    // ==================== Internal Helpers ====================

    private void scrollCenter(WebElement element) {
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({behavior:'instant', block:'center', inline:'nearest'});", element);
    }

    private void waitForSpinnerToFinish() {
        try {
            wait.until(ExpectedConditions.invisibilityOfElementLocated(LOADING_SPINNER));
        } catch (Exception ignored) {
            // Ignore when no spinner renders
        }
    }

    private WebElement selectorFor(By inputLocator) {
        WebElement input = wait.until(ExpectedConditions.presenceOfElementLocated(inputLocator));
        return input.findElement(By.xpath("./ancestor::div[contains(@class,'ant-select-selector')][1]"));
    }

    private void openDropdown(By inputLocator) {
        WebElement selector = selectorFor(inputLocator);
        scrollCenter(selector);
        new Actions(driver).moveToElement(selector).click().perform();
        wait.until(ExpectedConditions.visibilityOfElementLocated(OPEN_DROPDOWN));
    }

    private void closeDropdown() {
        driver.findElement(By.tagName("body")).sendKeys(Keys.ESCAPE);
        wait.until(ExpectedConditions.invisibilityOfElementLocated(OPEN_DROPDOWN));
    }

    private void selectDropdownOption(By inputLocator, String optionText) {
        openDropdown(inputLocator);
        By optionLocator = By.xpath(
                "//div[contains(@class,'ant-select-dropdown') and not(contains(@class,'ant-select-dropdown-hidden'))]"
                        + "//div[contains(@class,'ant-select-item-option') and (normalize-space(@title)='" + optionText
                        + "' or normalize-space()='" + optionText + "' or contains(normalize-space(),'" + optionText + "'))]");
        WebElement option = wait.until(ExpectedConditions.elementToBeClickable(optionLocator));
        scrollCenter(option);
        try {
            option.click();
        } catch (Exception e) {
            jsClick(option);
        }
        wait.until(ExpectedConditions.invisibilityOfElementLocated(OPEN_DROPDOWN));
    }

    // ==================== Page State & Navigation ====================

    public void waitForPageLoaded() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(NOTES_TEXTAREA));
        wait.until(ExpectedConditions.elementToBeClickable(CREATE_TOKEN_BTN));
        waitForSpinnerToFinish();
    }

    public void openCreateTokenDirectly(String baseUrl, String patientId) {
        goToUrl(baseUrl.replaceAll("/$", "") + CREATE_TOKEN_PATH + "?pid=" + patientId);
    }

    public boolean isCreateTokenPageDisplayed() {
        return getApplnUrl().contains(CREATE_TOKEN_PATH)
                && !driver.findElements(NOTES_TEXTAREA).isEmpty()
                && !driver.findElements(CREATE_TOKEN_BTN).isEmpty();
    }

    public boolean isHeadingVisible() {
        return !driver.findElements(PAGE_HEADING).isEmpty();
    }

    // ==================== Form Actions ====================

    public void selectLocation(String locationName) {
        // Wait until Location options are fetched asynchronously before selecting
        openDropdown(LOCATION_INPUT);
        wait.until(d -> !d.findElements(OPEN_DROPDOWN_OPTIONS).isEmpty());
        By optionLocator = By.xpath(
                "//div[contains(@class,'ant-select-dropdown') and not(contains(@class,'ant-select-dropdown-hidden'))]"
                        + "//div[contains(@class,'ant-select-item-option') and (normalize-space(@title)='" + locationName
                        + "' or normalize-space()='" + locationName + "')]");
        WebElement option = wait.until(ExpectedConditions.elementToBeClickable(optionLocator));
        scrollCenter(option);
        try {
            option.click();
        } catch (Exception e) {
            jsClick(option);
        }
        wait.until(ExpectedConditions.invisibilityOfElementLocated(OPEN_DROPDOWN));
        waitForSpinnerToFinish();
    }

    public List<String> getAvailablePhysicianOptions() {
        openDropdown(PHYSICIAN_INPUT);
        // Wait briefly for either options or empty state inside dropdown
        wait.until(d -> !d.findElements(OPEN_DROPDOWN_OPTIONS).isEmpty()
                || !d.findElements(By.cssSelector(".ant-select-dropdown:not(.ant-select-dropdown-hidden) .ant-empty")).isEmpty());
        List<String> options = new ArrayList<>();
        for (WebElement opt : driver.findElements(OPEN_DROPDOWN_OPTIONS)) {
            String title = opt.getAttribute("title");
            String text = (title != null && !title.trim().isEmpty()) ? title.trim() : opt.getText().trim();
            if (!text.isEmpty()) {
                options.add(text);
            }
        }
        closeDropdown();
        return options;
    }

    public void selectPhysician(String physicianName) {
        openDropdown(PHYSICIAN_INPUT);
        By optionLocator = By.xpath(
                "//div[contains(@class,'ant-select-dropdown') and not(contains(@class,'ant-select-dropdown-hidden'))]"
                        + "//div[contains(@class,'ant-select-item-option') and contains(normalize-space(),'" + physicianName + "')]");
        WebElement option = wait.until(ExpectedConditions.elementToBeClickable(optionLocator));
        scrollCenter(option);
        try {
            option.click();
        } catch (Exception e) {
            jsClick(option);
        }
        wait.until(ExpectedConditions.invisibilityOfElementLocated(OPEN_DROPDOWN));
    }

    public void selectPurposeOfVisit(String purpose) {
        selectDropdownOption(PURPOSE_INPUT, purpose);
    }

    public void enterNotes(String notesText) {
        WebElement notes = wait.until(ExpectedConditions.visibilityOfElementLocated(NOTES_TEXTAREA));
        scrollCenter(notes);
        notes.click();
        notes.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        if (notesText != null && !notesText.isEmpty()) {
            notes.sendKeys(notesText);
        }
    }

    public String getNotesValue() {
        WebElement notes = wait.until(ExpectedConditions.visibilityOfElementLocated(NOTES_TEXTAREA));
        String v = notes.getDomProperty("value");
        return v == null ? "" : v;
    }

    public void clickCreateToken() {
        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(CREATE_TOKEN_BTN));
        scrollCenter(btn);
        try {
            btn.click();
        } catch (Exception e) {
            jsClick(btn);
        }
    }

    public void clickCancel() {
        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(CANCEL_BTN));
        scrollCenter(btn);
        try {
            btn.click();
        } catch (Exception e) {
            jsClick(btn);
        }
        wait.until(d -> !d.getCurrentUrl().contains(CREATE_TOKEN_PATH));
    }

    // ==================== Validation & Security Helpers ====================

    public List<String> getAllValidationErrors() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(ALL_FIELD_ERRORS));
        List<String> errors = new ArrayList<>();
        for (WebElement el : driver.findElements(ALL_FIELD_ERRORS)) {
            String txt = el.getText().trim();
            if (!txt.isEmpty()) {
                errors.add(txt);
            }
        }
        return errors;
    }

    public String getFieldError(String fieldKey) {
        String domId;
        switch (fieldKey.toLowerCase()) {
        case "location":
            domId = "oid";
            break;
        case "physician":
            domId = "doid";
            break;
        case "purpose":
            domId = "reason";
            break;
        default:
            throw new IllegalArgumentException("Unknown Create Token field key: " + fieldKey);
        }
        By errLocator = By.xpath("//*[@id='" + domId
                + "']/ancestor::div[contains(concat(' ',normalize-space(@class),' '),' ant-form-item ')][1]//div[contains(@class,'ant-form-item-explain-error')]");
        WebElement err = wait.until(ExpectedConditions.visibilityOfElementLocated(errLocator));
        return err.getText().trim();
    }

    public boolean isBrowserAlertPresent() {
        try {
            driver.switchTo().alert();
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
