package com.egypt.page;

import java.nio.file.Path;
import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.ElementNotInteractableException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.FluentWait;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.egypt.utills.BaseClass;

/**
 * Page Object Model for Case Management -> Create Pending (/ehb-QA/pending/create),
 * interlinked Patient Search (/ehb-QA/patient/search?source=pending),
 * Search Pending (/ehb-QA/pending/search), and Modify Pending (/ehb-QA/pending/modify?pendid=...).
 *
 * Engineering & Compliance Standards:
 * - Prioritizes By.id and stable CSS selectors.
 * - Strictly explicit FluentWait / WebDriverWait + ExpectedConditions (15-25s timeout); zero Thread.sleep().
 * - HIPAA Test Hygiene: never hardcode real patient PII in assertions.
 */
public class CreatecasePage extends BaseClass {

    public static final String CREATE_PATH = "/pending/create";
    public static final String SEARCH_PATH = "/pending/search";
    public static final String MODIFY_PATH = "/pending/modify";
    public static final String PATIENT_SEARCH_PATH = "/patient/search";
    private static final DateTimeFormatter UI_DATE_FMT = DateTimeFormatter.ofPattern("MM/dd/yyyy");
    private static final Pattern PENDING_ID_PATTERN = Pattern.compile("Pending Id:\\s*(\\d+)", Pattern.CASE_INSENSITIVE);

    private final WebDriverWait wait;

    // ==================== Sidebar & Navigation Locators ====================
    private static final By CASE_MGT_MENU_TRIGGER = By.xpath(
            "//*[self::span or self::div or self::a][normalize-space()='Case Mgt']");
    private static final By CREATE_CASE_LINK = By.cssSelector("a[href*='/pending/create']");
    private static final By SEARCH_CASE_LINK = By.cssSelector("a[href*='/pending/search']");
    private static final By RESPOND_CASE_LINK = By.cssSelector("a[href*='/pending/case-response/search']");

    // ==================== Create Pending Page Locators ====================
    private static final By PAGE_TITLE = By.cssSelector("h2.cp-title");
    private static final By BACK_BTN = By.cssSelector("button.cp-back-btn");
    private static final By SAVED_ALERT = By.cssSelector(".cp-saved-alert");
    private static final By PRACTICE_NAME_INPUT = By.cssSelector("input.cp-readonly-input");
    private static final By PATIENT_NAME_INPUT = By.cssSelector("main input[placeholder='Search patient name']");
    private static final By PATIENT_CLEAR_ICON = By.cssSelector(".cp-clear-icon");
    private static final By PATIENT_SEARCH_BTN = By.cssSelector("button.cp-patient-search-btn");

    private static final By LOCATION_SELECT = By.xpath(
            "//div[contains(@class,'ant-form-item')][.//label[normalize-space()='Location']]//div[contains(@class,'ant-select-selector')]");
    private static final By LOCATION_VALUE = By.xpath(
            "//div[contains(@class,'ant-form-item')][.//label[normalize-space()='Location']]//span[contains(@class,'ant-select-selection-item')]");

    private static final By PENDING_STATUS_SELECT = By.xpath(
            "//div[contains(@class,'ant-form-item')][.//label[normalize-space()='Pending Status']]//div[contains(@class,'ant-select-selector')]");
    private static final By PENDING_STATUS_VALUE = By.xpath(
            "//div[contains(@class,'ant-form-item')][.//label[normalize-space()='Pending Status']]//span[contains(@class,'ant-select-selection-item')]");

    private static final By PENDING_TYPE_SELECT = By.xpath(
            "//div[contains(@class,'ant-form-item')][.//label[normalize-space()='Pending Type']]//div[contains(@class,'ant-select-selector')]");
    private static final By PENDING_TYPE_VALUE = By.xpath(
            "//div[contains(@class,'ant-form-item')][.//label[normalize-space()='Pending Type']]//span[contains(@class,'ant-select-selection-item')]");

    private static final By FILE_REF_INPUT = By.cssSelector("main input[placeholder='Enter file ref no']");
    private static final By TL_VERIFY_CHECKBOX = By.cssSelector(".cp-checkbox-item input[type='checkbox']");
    private static final By TL_VERIFY_LABEL = By.cssSelector(".cp-checkbox-item .ant-checkbox-wrapper");

    private static final By USERS_SELECT = By.cssSelector(".cp-users-select .ant-select-selector");
    private static final By USERS_SELECTED_ITEMS = By.cssSelector(".cp-users-select .ant-select-selection-item-content");

    private static final By DOS_INPUT = By.cssSelector(".cp-full-width input[placeholder='MM/DD/YYYY']");
    private static final By CLARIFICATION_TEXTAREA = By.cssSelector("main textarea[placeholder='Enter clarification query...']");

    private static final By ATTACH_BTN = By.xpath("//div[contains(@class,'cp-action-bar')]//button[contains(normalize-space(),'Attach')]");
    private static final By SUBMIT_BTN = By.cssSelector(".cp-action-bar button.cp-btn-primary");
    private static final By CANCEL_BTN = By.xpath("//div[contains(@class,'cp-action-bar')]//button[normalize-space()='Cancel']");

    // ==================== Attach Document Modal Locators ====================
    private static final By ATTACH_MODAL = By.xpath("//div[contains(@class,'ant-modal-content')][.//*[contains(normalize-space(),'Attach Document')]]");
    private static final By ATTACH_FILE_INPUT = By.cssSelector(".ant-modal-content input[type='file']");
    private static final By ATTACH_ADD_BTN = By.xpath("//div[contains(@class,'ant-modal-content')][.//*[contains(normalize-space(),'Attach Document')]]//button[normalize-space()='Add']");
    private static final By ATTACH_CANCEL_BTN = By.xpath("//div[contains(@class,'ant-modal-content')][.//*[contains(normalize-space(),'Attach Document')]]//button[normalize-space()='Cancel']");
    private static final By ATTACHED_CHIP_NAMES = By.cssSelector(".cp-attached-chip-name");

    // ==================== Confirm Pending Creation Modal Locators ====================
    private static final By CONFIRM_MODAL = By.xpath("//div[contains(@class,'ant-modal-content')][.//*[contains(normalize-space(),'Confirm Pending Creation')]]");
    private static final By CONFIRM_SUBMIT_BTN = By.xpath("//div[contains(@class,'ant-modal-content')][.//*[contains(normalize-space(),'Confirm Pending Creation')]]//button[normalize-space()='Submit']");
    private static final By CONFIRM_CANCEL_BTN = By.xpath("//div[contains(@class,'ant-modal-content')][.//*[contains(normalize-space(),'Confirm Pending Creation')]]//button[normalize-space()='Cancel']");

    // ==================== Patient Search Page (/patient/search?source=pending) Locators ====================
    private static final By PAT_FIRST_NAME_INPUT = By.id("firstName");
    private static final By PAT_SEARCH_BTN = By.xpath("//main//button[normalize-space()='Search']");
    private static final By PAT_CLEAR_BTN = By.xpath("//main//button[normalize-space()='Clear']");
    private static final By PAT_CANCEL_BTN = By.xpath("//main//button[normalize-space()='Cancel']");
    private static final By PAT_ROWS = By.cssSelector("main .ant-table-tbody tr.ant-table-row");
    private static final By PAT_EMPTY = By.cssSelector("main .ant-table-placeholder, main .ant-empty-description");

    // ==================== Shared Ant Design Locators ====================
    private static final By VISIBLE_SELECT_OPTIONS = By.cssSelector(
            ".ant-select-dropdown:not(.ant-select-dropdown-hidden) .ant-select-item-option");
    private static final By VISIBLE_PICKER_DROPDOWN = By.cssSelector(
            ".ant-picker-dropdown:not(.ant-picker-dropdown-hidden)");
    private static final By TOAST_OR_ALERT = By.cssSelector(
            ".ant-message-notice-content, .ant-notification-notice, .ant-alert-message, .ant-alert-description");
    private static final By LOADING_SPINNER = By.cssSelector(".ant-spin-spinning");

    public CreatecasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    private JavascriptExecutor js() {
        return (JavascriptExecutor) driver;
    }

    private FluentWait<WebDriver> fluentWait(int timeoutSec) {
        return new FluentWait<>(driver)
                .withTimeout(Duration.ofSeconds(timeoutSec))
                .pollingEvery(Duration.ofMillis(250))
                .ignoring(NoSuchElementException.class)
                .ignoring(StaleElementReferenceException.class)
                .ignoring(ElementNotInteractableException.class)
                .ignoring(ElementClickInterceptedException.class);
    }

    private void scrollCenter(WebElement el) {
        js().executeScript("arguments[0].scrollIntoView({block:'center', inline:'nearest'});", el);
    }

    private void execJsClick(WebElement el) {
        js().executeScript("arguments[0].click();", el);
    }

    private void safeClick(WebElement el) {
        wait.until(ExpectedConditions.visibilityOf(el));
        scrollCenter(el);
        try {
            el.click();
        } catch (ElementClickInterceptedException e) {
            execJsClick(el);
        }
    }

    private void waitForSpinnersGone() {
        try {
            fluentWait(20).until(d -> d.findElements(LOADING_SPINNER).isEmpty());
        } catch (Exception ignored) {
        }
    }

    // ==================== Navigation & Menu ====================

    public boolean openCaseManagementMenu() {
        WebElement menu = fluentWait(15).until(ExpectedConditions.presenceOfElementLocated(CASE_MGT_MENU_TRIGGER));
        execJsClick(menu);
        return fluentWait(10).until(d -> !d.findElements(CREATE_CASE_LINK).isEmpty()
                || !d.findElements(SEARCH_CASE_LINK).isEmpty());
    }

    public List<String> getCaseManagementMenuLinks() {
        List<String> links = new ArrayList<>();
        for (By loc : new By[] { CREATE_CASE_LINK, SEARCH_CASE_LINK, RESPOND_CASE_LINK }) {
            for (WebElement el : driver.findElements(loc)) {
                String t = el.getAttribute("textContent");
                if (t != null && !t.trim().isEmpty()) {
                    links.add(t.trim());
                }
            }
        }
        return links;
    }

    public void navigateToCreatePendingViaMenu() {
        openCaseManagementMenu();
        WebElement link = fluentWait(15).until(ExpectedConditions.presenceOfElementLocated(CREATE_CASE_LINK));
        execJsClick(link);
        fluentWait(20).until(ExpectedConditions.urlContains(CREATE_PATH));
        fluentWait(20).until(ExpectedConditions.visibilityOfElementLocated(PAGE_TITLE));
        fluentWait(20).until(d -> {
            String val = d.findElement(PRACTICE_NAME_INPUT).getDomProperty("value");
            return val != null && !val.isBlank() && !"Loading...".equalsIgnoreCase(val.trim());
        });
        waitForSpinnersGone();
    }

    public boolean isOnCreatePendingPage() {
        return getApplnUrl().contains(CREATE_PATH) && !driver.findElements(PAGE_TITLE).isEmpty();
    }

    public boolean areAllSectionsVisible() {
        String mainText = driver.findElement(By.cssSelector("main")).getText();
        return mainText.contains("Practice & Patient Information")
                && mainText.contains("Pending Details")
                && mainText.contains("Assignment & Query");
    }

    public void clickBack() {
        WebElement btn = fluentWait(15).until(ExpectedConditions.elementToBeClickable(BACK_BTN));
        safeClick(btn);
        fluentWait(15).until(d -> !d.getCurrentUrl().contains(CREATE_PATH));
    }

    public void clickCancel() {
        WebElement btn = fluentWait(15).until(ExpectedConditions.elementToBeClickable(CANCEL_BTN));
        safeClick(btn);
        fluentWait(15).until(d -> !d.getCurrentUrl().contains(CREATE_PATH));
    }

    // ==================== Practice, Location, Status, Type ====================

    public String getPracticeName() {
        WebElement el = fluentWait(15).until(ExpectedConditions.visibilityOfElementLocated(PRACTICE_NAME_INPUT));
        String v = el.getDomProperty("value");
        return v == null ? "" : v.trim();
    }

    private void closeAnyOpenDropdown() {
        if (!driver.findElements(VISIBLE_SELECT_OPTIONS).isEmpty()) {
            try {
                driver.findElement(PAGE_TITLE).click();
                fluentWait(5).until(d -> d.findElements(VISIBLE_SELECT_OPTIONS).isEmpty());
            } catch (Exception ignored) {
            }
        }
    }

    private List<String> openSelectAndReadOptions(By selectLocator) {
        closeAnyOpenDropdown();
        WebElement sel = fluentWait(15).until(ExpectedConditions.elementToBeClickable(selectLocator));
        scrollCenter(sel);
        sel.click();
        fluentWait(10).until(d -> d.findElements(VISIBLE_SELECT_OPTIONS).stream()
                .anyMatch(e -> {
                    String txt = e.getText();
                    return txt != null && !txt.trim().isEmpty();
                }));
        List<String> opts = new ArrayList<>();
        for (WebElement opt : driver.findElements(VISIBLE_SELECT_OPTIONS)) {
            String t = opt.getText().trim();
            if (!t.isEmpty()) {
                opts.add(t);
            }
        }
        return opts;
    }

    private void selectOptionByText(By selectLocator, String optionText) {
        closeAnyOpenDropdown();
        WebElement sel = fluentWait(15).until(ExpectedConditions.elementToBeClickable(selectLocator));
        scrollCenter(sel);
        sel.click();
        By optLoc = By.xpath(
                "//div[contains(@class,'ant-select-dropdown') and not(contains(@class,'ant-select-dropdown-hidden'))]"
                        + "//div[contains(@class,'ant-select-item-option') and normalize-space()='" + optionText + "']");
        WebElement opt = fluentWait(10).until(ExpectedConditions.elementToBeClickable(optLoc));
        execJsClick(opt);
        closeAnyOpenDropdown();
    }

    public List<String> getLocationOptions() {
        List<String> opts = openSelectAndReadOptions(LOCATION_SELECT);
        closeAnyOpenDropdown();
        return opts;
    }

    public String selectFirstAvailableLocation() {
        List<String> opts = openSelectAndReadOptions(LOCATION_SELECT);
        if (opts.isEmpty()) {
            closeAnyOpenDropdown();
            opts = openSelectAndReadOptions(LOCATION_SELECT);
        }
        String chosen = opts.size() > 1 ? opts.get(1) : opts.get(0);
        By optLoc = By.xpath(
                "//div[contains(@class,'ant-select-dropdown') and not(contains(@class,'ant-select-dropdown-hidden'))]"
                        + "//div[contains(@class,'ant-select-item-option') and normalize-space()='" + chosen + "']");
        execJsClick(fluentWait(10).until(ExpectedConditions.elementToBeClickable(optLoc)));
        closeAnyOpenDropdown();
        return chosen;
    }

    public String getSelectedLocation() {
        List<WebElement> els = driver.findElements(LOCATION_VALUE);
        return els.isEmpty() ? "" : els.get(0).getText().trim();
    }

    public List<String> getPendingStatusOptions() {
        List<String> opts = openSelectAndReadOptions(PENDING_STATUS_SELECT);
        closeAnyOpenDropdown();
        return opts;
    }

    public void selectPendingStatus(String status) {
        selectOptionByText(PENDING_STATUS_SELECT, status);
    }

    public String getSelectedPendingStatus() {
        List<WebElement> els = driver.findElements(PENDING_STATUS_VALUE);
        return els.isEmpty() ? "" : els.get(0).getText().trim();
    }

    public List<String> getPendingTypeOptions() {
        List<String> opts = openSelectAndReadOptions(PENDING_TYPE_SELECT);
        closeAnyOpenDropdown();
        return opts;
    }

    public void selectPendingType(String type) {
        selectOptionByText(PENDING_TYPE_SELECT, type);
    }

    public String getSelectedPendingType() {
        List<WebElement> els = driver.findElements(PENDING_TYPE_VALUE);
        return els.isEmpty() ? "" : els.get(0).getText().trim();
    }

    // ==================== Patient Search Integration (/patient/search?source=pending) ====================

    public void clickSearchPatient() {
        WebElement btn = fluentWait(15).until(ExpectedConditions.elementToBeClickable(PATIENT_SEARCH_BTN));
        safeClick(btn);
        fluentWait(15).until(ExpectedConditions.urlContains(PATIENT_SEARCH_PATH));
        fluentWait(15).until(ExpectedConditions.visibilityOfElementLocated(PAT_FIRST_NAME_INPUT));
    }

    public void searchPatientOnSearchPage(String firstName) {
        WebElement inp = fluentWait(15).until(ExpectedConditions.visibilityOfElementLocated(PAT_FIRST_NAME_INPUT));
        inp.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        if (firstName != null && !firstName.isEmpty()) {
            inp.sendKeys(firstName);
        }
        js().executeScript(
                "window.__cpPatDone = false;"
                        + "if (!window.__cpPatHooked) {"
                        + "  window.__cpPatHooked = true;"
                        + "  const oo = XMLHttpRequest.prototype.open, os = XMLHttpRequest.prototype.send;"
                        + "  XMLHttpRequest.prototype.open = function(m,u){ this.__u = u; return oo.apply(this, arguments); };"
                        + "  XMLHttpRequest.prototype.send = function(){"
                        + "    this.addEventListener('loadend', () => { if (this.__u && this.__u.includes('/patient/search')) window.__cpPatDone = true; });"
                        + "    return os.apply(this, arguments);"
                        + "  };"
                        + "}");
        WebElement searchBtn = fluentWait(15).until(ExpectedConditions.elementToBeClickable(PAT_SEARCH_BTN));
        safeClick(searchBtn);
        try {
            fluentWait(15).until(d -> Boolean.TRUE.equals(js().executeScript("return window.__cpPatDone === true;"))
                    || !d.findElements(PAT_ROWS).isEmpty()
                    || !d.findElements(PAT_EMPTY).isEmpty());
        } catch (Exception ignored) {
        }
        waitForSpinnersGone();
    }

    public int getPatientSearchRowCount() {
        return driver.findElements(PAT_ROWS).size();
    }

    /**
     * Selects the first patient row on /patient/search?source=pending and returns [pid, patientName].
     */
    public String[] selectFirstPatientAndReturn() {
        List<WebElement> rows = fluentWait(15).until(ExpectedConditions.presenceOfAllElementsLocatedBy(PAT_ROWS));
        List<WebElement> tds = rows.get(0).findElements(By.tagName("td"));
        String pid = tds.get(0).getText().trim();
        String name = tds.size() > 1 ? tds.get(1).getText().trim() : "";
        WebElement selBtn = rows.get(0).findElement(By.xpath(".//button[contains(normalize-space(),'Select')]"));
        execJsClick(selBtn);
        fluentWait(20).until(ExpectedConditions.urlContains(CREATE_PATH));
        fluentWait(20).until(ExpectedConditions.visibilityOfElementLocated(PAGE_TITLE));
        fluentWait(20).until(ExpectedConditions.visibilityOfElementLocated(PATIENT_NAME_INPUT));
        fluentWait(20).until(d -> {
            String val = d.findElement(PRACTICE_NAME_INPUT).getDomProperty("value");
            return val != null && !val.isBlank() && !"Loading...".equalsIgnoreCase(val.trim());
        });
        waitForSpinnersGone();
        return new String[] { pid, name };
    }

    public String getSelectedPatientName() {
        WebElement el = fluentWait(15).until(ExpectedConditions.visibilityOfElementLocated(PATIENT_NAME_INPUT));
        String v = el.getDomProperty("value");
        return v == null ? "" : v.trim();
    }

    public void clearSelectedPatient() {
        WebElement x = fluentWait(10).until(ExpectedConditions.elementToBeClickable(PATIENT_CLEAR_ICON));
        execJsClick(x);
        fluentWait(10).until(d -> {
            String v = d.findElement(PATIENT_NAME_INPUT).getDomProperty("value");
            return v == null || v.isBlank();
        });
    }

    // ==================== File Ref No, TL Checkbox, Users, DOS, Query ====================

    public void enterFileRefNo(String val) {
        WebElement el = fluentWait(15).until(ExpectedConditions.visibilityOfElementLocated(FILE_REF_INPUT));
        scrollCenter(el);
        safeClick(el);
        el.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        if (val != null && !val.isEmpty()) {
            el.sendKeys(val);
        }
    }

    public String getFileRefNo() {
        String v = fluentWait(15).until(ExpectedConditions.presenceOfElementLocated(FILE_REF_INPUT))
                .getDomProperty("value");
        return v == null ? "" : v;
    }

    public void setTlVerifyChecked(boolean checked) {
        WebElement cb = fluentWait(15).until(ExpectedConditions.presenceOfElementLocated(TL_VERIFY_CHECKBOX));
        if (cb.isSelected() != checked) {
            safeClick(fluentWait(15).until(ExpectedConditions.elementToBeClickable(TL_VERIFY_LABEL)));
        }
    }

    public boolean isTlVerifyChecked() {
        return fluentWait(15).until(ExpectedConditions.presenceOfElementLocated(TL_VERIFY_CHECKBOX)).isSelected();
    }

    public List<String> getAvailableUsers() {
        List<String> users = openSelectAndReadOptions(USERS_SELECT);
        closeAnyOpenDropdown();
        return users;
    }

    public List<String> selectUsersByCount(int count) {
        closeAnyOpenDropdown();
        WebElement sel = fluentWait(15).until(ExpectedConditions.elementToBeClickable(USERS_SELECT));
        scrollCenter(sel);
        sel.click();
        fluentWait(10).until(d -> !d.findElements(VISIBLE_SELECT_OPTIONS).isEmpty());
        List<WebElement> opts = driver.findElements(VISIBLE_SELECT_OPTIONS);
        List<String> selected = new ArrayList<>();
        int max = Math.min(count, opts.size());
        for (int i = 0; i < max; i++) {
            String name = opts.get(i).getText().trim();
            execJsClick(opts.get(i));
            selected.add(name);
        }
        closeAnyOpenDropdown();
        return selected;
    }

    public List<String> getSelectedUsers() {
        List<String> names = new ArrayList<>();
        for (WebElement el : driver.findElements(USERS_SELECTED_ITEMS)) {
            String t = el.getText().trim();
            if (!t.isEmpty()) {
                names.add(t);
            }
        }
        return names;
    }

    public String getDateOfServiceValue() {
        String v = fluentWait(15).until(ExpectedConditions.presenceOfElementLocated(DOS_INPUT))
                .getDomProperty("value");
        return v == null ? "" : v.trim();
    }

    public void clearDateOfService() {
        WebElement inp = fluentWait(15).until(ExpectedConditions.visibilityOfElementLocated(DOS_INPUT));
        WebElement picker = inp.findElement(By.xpath("./ancestor::div[contains(@class,'ant-picker')][1]"));
        List<WebElement> clearIcons = picker.findElements(By.cssSelector(".ant-picker-clear, .anticon-close-circle"));
        if (!clearIcons.isEmpty()) {
            execJsClick(clearIcons.get(0));
        } else {
            safeClick(inp);
            inp.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE, Keys.ENTER);
        }
        fluentWait(10).until(d -> getDateOfServiceValue().isEmpty());
    }

    public void selectValidPastDateOfService(LocalDate targetDate) {
        WebElement inp = fluentWait(15).until(ExpectedConditions.visibilityOfElementLocated(DOS_INPUT));
        scrollCenter(inp);
        safeClick(inp);
        WebElement dropdown = fluentWait(10).until(ExpectedConditions.visibilityOfElementLocated(VISIBLE_PICKER_DROPDOWN));
        String targetIso = targetDate.format(DateTimeFormatter.ISO_LOCAL_DATE);
        // Navigate month backward if target is in previous month
        if (targetDate.getMonthValue() != LocalDate.now().getMonthValue()
                || targetDate.getYear() != LocalDate.now().getYear()) {
            execJsClick(dropdown.findElement(By.cssSelector(".ant-picker-header-prev-btn")));
        }
        WebElement cell = fluentWait(10).until(d -> dropdown.findElement(
                By.cssSelector("td.ant-picker-cell-in-view[title='" + targetIso + "']")));
        execJsClick(cell);
        String expected = targetDate.format(UI_DATE_FMT);
        fluentWait(10).until(d -> expected.equals(getDateOfServiceValue()));
    }

    public boolean isTomorrowDisabledInDosPicker() {
        WebElement inp = fluentWait(15).until(ExpectedConditions.visibilityOfElementLocated(DOS_INPUT));
        scrollCenter(inp);
        safeClick(inp);
        WebElement dropdown = fluentWait(10).until(ExpectedConditions.visibilityOfElementLocated(VISIBLE_PICKER_DROPDOWN));
        String tomorrowIso = LocalDate.now().plusDays(1).format(DateTimeFormatter.ISO_LOCAL_DATE);
        List<WebElement> disabledCells = dropdown.findElements(
                By.cssSelector("td.ant-picker-cell-disabled[title='" + tomorrowIso + "']"));
        // Also check any disabled cell if tomorrow crosses month boundary
        boolean disabled = !disabledCells.isEmpty()
                || !dropdown.findElements(By.cssSelector("td.ant-picker-cell-disabled")).isEmpty();
        inp.sendKeys(Keys.ESCAPE);
        return disabled;
    }

    public void typeDateOfServiceRaw(String rawDate) {
        WebElement inp = fluentWait(15).until(ExpectedConditions.visibilityOfElementLocated(DOS_INPUT));
        scrollCenter(inp);
        safeClick(inp);
        inp.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        inp.sendKeys(rawDate);
        inp.sendKeys(Keys.ENTER);
        inp.sendKeys(Keys.TAB);
    }

    public void enterClarificationQuery(String text) {
        WebElement ta = fluentWait(15).until(ExpectedConditions.visibilityOfElementLocated(CLARIFICATION_TEXTAREA));
        scrollCenter(ta);
        safeClick(ta);
        ta.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        if (text != null && !text.isEmpty()) {
            if (text.length() > 500) {
                js().executeScript(
                        "const el = arguments[0], val = arguments[1];"
                                + "const setter = Object.getOwnPropertyDescriptor(window.HTMLTextAreaElement.prototype, 'value').set;"
                                + "setter.call(el, val);"
                                + "el.dispatchEvent(new Event('input', { bubbles: true }));",
                        ta, text);
            } else {
                ta.sendKeys(text);
            }
        }
    }

    public String getClarificationQuery() {
        String v = fluentWait(15).until(ExpectedConditions.presenceOfElementLocated(CLARIFICATION_TEXTAREA))
                .getDomProperty("value");
        return v == null ? "" : v;
    }

    public int getClarificationQueryMaxLength() {
        String attr = fluentWait(15).until(ExpectedConditions.presenceOfElementLocated(CLARIFICATION_TEXTAREA))
                .getAttribute("maxlength");
        if (attr == null || attr.isBlank()) {
            return -1;
        }
        try {
            return Integer.parseInt(attr.trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    // ==================== Attachment Modal ====================

    public void openAttachModal() {
        WebElement btn = fluentWait(15).until(ExpectedConditions.elementToBeClickable(ATTACH_BTN));
        safeClick(btn);
        fluentWait(15).until(ExpectedConditions.visibilityOfElementLocated(ATTACH_MODAL));
    }

    public String uploadFileInAttachModalAndTryAdd(Path filePath) {
        openAttachModal();
        WebElement fileInput = fluentWait(15).until(ExpectedConditions.presenceOfElementLocated(ATTACH_FILE_INPUT));
        fileInput.sendKeys(filePath.toAbsolutePath().toString());
        // Wait briefly for either Add button to become enabled OR an error toast to appear
        String toast = "";
        try {
            toast = new FluentWait<>(driver)
                    .withTimeout(Duration.ofSeconds(5))
                    .pollingEvery(Duration.ofMillis(150))
                    .ignoring(Exception.class)
                    .until(d -> {
                        String msg = getVisibleFeedbackMessages();
                        if (!msg.isEmpty()) {
                            return msg;
                        }
                        List<WebElement> addBtns = d.findElements(ATTACH_ADD_BTN);
                        if (!addBtns.isEmpty() && addBtns.get(0).isEnabled()
                                && addBtns.get(0).getDomAttribute("disabled") == null) {
                            return "READY_TO_ADD";
                        }
                        return null;
                    });
        } catch (Exception ignored) {
        }

        if ("READY_TO_ADD".equals(toast)) {
            WebElement addBtn = fluentWait(10).until(ExpectedConditions.elementToBeClickable(ATTACH_ADD_BTN));
            execJsClick(addBtn);
            fluentWait(10).until(ExpectedConditions.invisibilityOfElementLocated(ATTACH_MODAL));
            return "";
        } else {
            // Close modal cleanly if file was rejected
            List<WebElement> cancelBtns = driver.findElements(ATTACH_CANCEL_BTN);
            if (!cancelBtns.isEmpty()) {
                execJsClick(cancelBtns.get(0));
                try {
                    fluentWait(8).until(ExpectedConditions.invisibilityOfElementLocated(ATTACH_MODAL));
                } catch (Exception ignored) {
                }
            }
            return toast != null ? toast : getVisibleFeedbackMessages();
        }
    }

    public List<String> getAttachedFileNames() {
        List<String> names = new ArrayList<>();
        for (WebElement el : driver.findElements(ATTACHED_CHIP_NAMES)) {
            String t = el.getText().trim();
            if (!t.isEmpty()) {
                names.add(t);
            }
        }
        return names;
    }

    // ==================== Submit, Confirm Modal, Double-Click & Session ====================

    public void clickPrimarySubmit() {
        WebElement btn = fluentWait(15).until(ExpectedConditions.elementToBeClickable(SUBMIT_BTN));
        safeClick(btn);
    }

    public String clickPrimarySubmitExpectingValidationToast() {
        clickPrimarySubmit();
        try {
            String msg = new FluentWait<>(driver)
                    .withTimeout(Duration.ofSeconds(8))
                    .pollingEvery(Duration.ofMillis(150))
                    .ignoring(Exception.class)
                    .until(d -> {
                        String fb = getVisibleFeedbackMessages();
                        return fb.isEmpty() ? null : fb;
                    });
            return msg == null ? "" : msg;
        } catch (Exception e) {
            return getVisibleFeedbackMessages();
        }
    }

    public boolean isConfirmModalVisible() {
        return driver.findElements(CONFIRM_MODAL).stream().anyMatch(WebElement::isDisplayed);
    }

    public boolean waitForConfirmModal(int timeoutSec) {
        try {
            return fluentWait(timeoutSec).until(d -> isConfirmModalVisible());
        } catch (Exception e) {
            return isConfirmModalVisible();
        }
    }

    public void closeConfirmModal() {
        List<WebElement> btns = driver.findElements(CONFIRM_CANCEL_BTN);
        if (!btns.isEmpty()) {
            execJsClick(btns.get(0));
            try {
                fluentWait(8).until(ExpectedConditions.invisibilityOfElementLocated(CONFIRM_MODAL));
            } catch (Exception ignored) {
            }
        }
    }

    /**
     * Clicks Submit, confirms in Confirm Pending Creation modal, waits for .cp-saved-alert,
     * and returns the extracted Pending ID (or empty string if submission failed).
     */
    public String submitAndConfirmPending() {
        clickPrimarySubmit();
        fluentWait(15).until(ExpectedConditions.visibilityOfElementLocated(CONFIRM_MODAL));
        WebElement confirmSubmit = fluentWait(15).until(ExpectedConditions.elementToBeClickable(CONFIRM_SUBMIT_BTN));
        safeClick(confirmSubmit);

        try {
            fluentWait(20).until(d -> !d.findElements(SAVED_ALERT).isEmpty()
                    || !getVisibleFeedbackMessages().isEmpty());
        } catch (Exception ignored) {
        }
        waitForSpinnersGone();
        return getSavedPendingId();
    }

    /**
     * Instruments XHR to count POST /pending calls, opens Confirm modal, rapidly double-clicks Confirm Submit,
     * and returns the number of POST /pending calls fired.
     */
    public int rapidDoubleSubmitOnConfirmAndCountPosts() {
        js().executeScript(
                "window.__cpPostCount = 0;"
                        + "window.__cpPostDone = false;"
                        + "if (!window.__cpOrigOpen) {"
                        + "  window.__cpOrigOpen = XMLHttpRequest.prototype.open;"
                        + "  window.__cpOrigSend = XMLHttpRequest.prototype.send;"
                        + "}"
                        + "XMLHttpRequest.prototype.open = function(m, u) {"
                        + "  this.__isCreatePend = (String(m).toUpperCase() === 'POST' && u && /\\/pending(\\?|$)/.test(String(u)));"
                        + "  return window.__cpOrigOpen.apply(this, arguments);"
                        + "};"
                        + "XMLHttpRequest.prototype.send = function() {"
                        + "  if (this.__isCreatePend) {"
                        + "    window.__cpPostCount++;"
                        + "    this.addEventListener('loadend', () => { window.__cpPostDone = true; });"
                        + "  }"
                        + "  return window.__cpOrigSend.apply(this, arguments);"
                        + "};");

        clickPrimarySubmit();
        fluentWait(15).until(ExpectedConditions.visibilityOfElementLocated(CONFIRM_MODAL));
        WebElement confirmSubmit = fluentWait(15).until(ExpectedConditions.elementToBeClickable(CONFIRM_SUBMIT_BTN));
        js().executeScript("arguments[0].click(); arguments[0].click();", confirmSubmit);
        try {
            fluentWait(15).until(d -> Boolean.TRUE.equals(js().executeScript("return window.__cpPostDone === true;")));
        } catch (Exception ignored) {
        }
        waitForSpinnersGone();
        Object count = js().executeScript("return window.__cpPostCount || 0;");
        return count instanceof Number ? ((Number) count).intValue() : 0;
    }

    public void instrumentPendingPostCounter() {
        js().executeScript(
                "window.__cpPostCount = 0;"
                        + "if (!window.__cpOrigOpen2) {"
                        + "  window.__cpOrigOpen2 = XMLHttpRequest.prototype.open;"
                        + "  window.__cpOrigSend2 = XMLHttpRequest.prototype.send;"
                        + "}"
                        + "XMLHttpRequest.prototype.open = function(m, u) {"
                        + "  this.__isCreatePend = (String(m).toUpperCase() === 'POST' && u && /\\/pending(\\?|$)/.test(String(u)));"
                        + "  return window.__cpOrigOpen2.apply(this, arguments);"
                        + "};"
                        + "XMLHttpRequest.prototype.send = function() {"
                        + "  if (this.__isCreatePend) window.__cpPostCount++;"
                        + "  return window.__cpOrigSend2.apply(this, arguments);"
                        + "};");
    }

    public int getPendingPostCount() {
        Object count = js().executeScript("return window.__cpPostCount || 0;");
        return count instanceof Number ? ((Number) count).intValue() : 0;
    }

    public String getSavedAlertText() {
        List<WebElement> alerts = driver.findElements(SAVED_ALERT);
        return alerts.isEmpty() ? "" : alerts.get(0).getText().trim();
    }

    public String getSavedPendingId() {
        String alertText = getSavedAlertText();
        Matcher m = PENDING_ID_PATTERN.matcher(alertText);
        if (m.find()) {
            return m.group(1);
        }
        String fb = getVisibleFeedbackMessages();
        m = PENDING_ID_PATTERN.matcher(fb);
        return m.find() ? m.group(1) : "";
    }

    public void expireSessionStorageAndCookies() {
        js().executeScript("try { window.localStorage.clear(); window.sessionStorage.clear(); } catch(e) {}");
        driver.manage().deleteAllCookies();
    }

    public String getVisibleFeedbackMessages() {
        StringBuilder sb = new StringBuilder();
        for (WebElement el : driver.findElements(TOAST_OR_ALERT)) {
            try {
                String t = el.getText().trim();
                if (!t.isEmpty() && !t.toLowerCase(Locale.ROOT).contains("welcome back")) {
                    sb.append(t).append(" | ");
                }
            } catch (StaleElementReferenceException ignored) {
            }
        }
        return sb.toString().trim();
    }

    // ==================== Verification on Modify Pending & Search Pending ====================

    public String openModifyPendingByIdAndReadBody(String baseUrl, String pendingId) {
        enterApplnUrl(baseUrl + MODIFY_PATH + "?pendid=" + pendingId);
        fluentWait(20).until(ExpectedConditions.urlContains(MODIFY_PATH));
        waitForSpinnersGone();
        fluentWait(20).until(d -> !d.findElement(By.cssSelector("main")).getText().isBlank());
        return driver.findElement(By.cssSelector("main")).getText();
    }

    public List<String> getModifyPendingAllFieldValues() {
        List<String> vals = new ArrayList<>();
        for (WebElement el : driver.findElements(By.cssSelector("main input, main textarea"))) {
            String v = el.getDomProperty("value");
            if (v != null && !v.isBlank()) {
                vals.add(v.trim());
            }
        }
        for (WebElement el : driver.findElements(By.cssSelector("main .ant-select-selection-item"))) {
            String t = el.getText().trim();
            if (!t.isEmpty()) {
                vals.add(t);
            }
        }
        return vals;
    }

    public boolean searchPendingAndFindQuery(String baseUrl, String querySnippet) {
        enterApplnUrl(baseUrl + SEARCH_PATH);
        fluentWait(20).until(ExpectedConditions.urlContains(SEARCH_PATH));
        WebElement searchBtn = fluentWait(15).until(ExpectedConditions.elementToBeClickable(
                By.xpath("//main//button[@type='submit' or normalize-space()='Search']")));
        safeClick(searchBtn);
        waitForSpinnersGone();
        fluentWait(15).until(d -> !d.findElements(By.cssSelector("main .pending-results-card")).isEmpty());
        String tableText = driver.findElement(By.cssSelector("main .pending-results-card")).getText();
        return tableText.contains(querySnippet);
    }
}
