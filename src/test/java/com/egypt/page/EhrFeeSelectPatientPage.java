package com.egypt.page;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.egypt.utills.BaseClass;
import com.egypt.utills.UiSync;

/**
 * Page Object Model for Billing Details -> EHR Fee -> Select Patient
 * ({@code /ehb-QA/patient/search?source=ehrclaim}).
 * Uses {@link By} locators prioritizing IDs and CSS selectors with explicit {@link WebDriverWait}.
 */
public class EhrFeeSelectPatientPage extends BaseClass {

    private static final Duration WAIT_TIMEOUT = UiSync.timeout();

    // Sidebar Navigation
    private static final By BILLING_DETAILS_MENU =
            By.xpath("//span[contains(@class,'sidebar-label') and normalize-space()='Billing Details']");
    private static final By EHR_FEE_SUBMENU =
            By.cssSelector("a.submenu-item[href*='source=ehrclaim']");

    // Page Header & Actions
    private static final By PAGE_HEADING =
            By.xpath("//h2[normalize-space()='Select Patient']");
    private static final By CANCEL_BTN =
            By.xpath("//button[@type='button' and (normalize-space()='Cancel' or .//span[normalize-space()='Cancel'])]");
    private static final By CLEAR_BTN =
            By.xpath("//button[@type='button' and (normalize-space()='Clear' or .//span[normalize-space()='Clear'])]");
    private static final By SEARCH_BTN =
            By.cssSelector("form button[type='submit'], .ant-form button[type='submit']");
    private static final By NEW_PATIENT_BTN =
            By.xpath("//button[@type='button' and (normalize-space()='New patient' or .//span[normalize-space()='New patient'])]");

    // Search Inputs (verified DOM IDs)
    private static final By PATIENT_ID_INPUT = By.id("pid");
    private static final By NATIONAL_ID_INPUT = By.id("ssn");
    private static final By FIRST_NAME_INPUT = By.id("firstName");
    private static final By LAST_NAME_INPUT = By.id("lastName");
    private static final By USERNAME_INPUT = By.id("usrname");
    private static final By EXT_MED_REC_NO_INPUT = By.id("medno");
    private static final By DOB_INPUT = By.id("dob");

    // Dropdowns (Ant Design Select)
    private static final By ORDER_BY_SELECT =
            By.xpath("//input[@id='orderby']/ancestor::div[contains(@class,'ant-select')][1]");
    private static final By ORDER_BY_SELECTED_ITEM =
            By.xpath("//input[@id='orderby']/ancestor::div[contains(@class,'ant-select')][1]//span[contains(@class,'ant-select-selection-item')]");
    private static final By SPORTS_TYPE_SELECT =
            By.xpath("//input[@id='sportType']/ancestor::div[contains(@class,'ant-select')][1]");
    private static final By CLUB_NAME_INPUT = By.id("clubName");
    private static final By CLUB_NAME_SELECT =
            By.xpath("//input[@id='clubName']/ancestor::div[contains(@class,'ant-select')][1]");
    private static final By VISIBLE_DROPDOWN_OPTIONS =
            By.cssSelector(".ant-select-dropdown:not(.ant-select-dropdown-hidden) .ant-select-item-option");

    // Select By Radio Buttons
    private static final By REGULAR_SEARCH_RADIO =
            By.cssSelector("input[name='selectBy'][value='Regular Search']");
    private static final By STATEMENT_RADIO =
            By.cssSelector("input[name='selectBy'][value='Statement']");

    // Results Table & Feedback
    private static final By LOADING_SPINNER = By.cssSelector(".ant-spin-spinning");
    private static final By TABLE_BODY = By.cssSelector(".ant-table-tbody");
    private static final By DATA_ROWS =
            By.cssSelector(".ant-table-tbody tr.ant-table-row[data-row-key]");
    private static final By NO_RESULTS_TEXT =
            By.xpath("//*[contains(@class,'ant-empty') or contains(normalize-space(),'Your search did not yield any results') or contains(normalize-space(),'No data')]");

    private final WebDriver driver;
    private final WebDriverWait wait;
    private final JavascriptExecutor js;

    public EhrFeeSelectPatientPage(WebDriver driver) {
        if (driver == null) {
            throw new IllegalArgumentException("WebDriver is null. Initialize driver before creating EhrFeeSelectPatientPage.");
        }
        this.driver = driver;
        this.wait = new WebDriverWait(driver, WAIT_TIMEOUT);
        this.js = (JavascriptExecutor) driver;
    }

    public void openFromBillingMenu() {
        WebElement billing = wait.until(ExpectedConditions.elementToBeClickable(BILLING_DETAILS_MENU));
        scrollIntoView(billing);
        billing.click();
        UiSync.pace();
        WebElement ehrFeeLink = wait.until(ExpectedConditions.elementToBeClickable(EHR_FEE_SUBMENU));
        scrollIntoView(ehrFeeLink);
        ehrFeeLink.click();
        waitForPageLoad();
        UiSync.pace();
    }

    public void waitForPageLoad() {
        wait.until(ExpectedConditions.urlContains("/patient/search"));
        wait.until(ExpectedConditions.visibilityOfElementLocated(PAGE_HEADING));
        wait.until(ExpectedConditions.visibilityOfElementLocated(PATIENT_ID_INPUT));
        waitForPageReady();
        UiSync.waitForBusyIndicatorsToClear(driver);
    }

    public boolean isSelectPatientPageDisplayed() {
        return !driver.findElements(PAGE_HEADING).isEmpty()
                && driver.findElement(PAGE_HEADING).isDisplayed();
    }

    public boolean isEhrFeeContextActive() {
        return driver.getCurrentUrl().contains("source=ehrclaim");
    }

    public void enterPatientId(String patientId) {
        clearAndType(PATIENT_ID_INPUT, patientId);
    }

    public void enterNationalId(String nationalId) {
        clearAndType(NATIONAL_ID_INPUT, nationalId);
    }

    public void enterFirstName(String firstName) {
        clearAndType(FIRST_NAME_INPUT, firstName);
    }

    public void enterLastName(String lastName) {
        clearAndType(LAST_NAME_INPUT, lastName);
    }

    public void enterUsername(String username) {
        clearAndType(USERNAME_INPUT, username);
    }

    public void enterExtMedRecNo(String mrn) {
        clearAndType(EXT_MED_REC_NO_INPUT, mrn);
    }

    public void enterDob(String dob) {
        WebElement input = wait.until(ExpectedConditions.visibilityOfElementLocated(DOB_INPUT));
        scrollIntoView(input);
        js.executeScript("arguments[0].click(); arguments[0].focus();", input);
        input.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        input.sendKeys(dob.replace('-', '/'));
        input.sendKeys(Keys.ENTER);
        input.sendKeys(Keys.TAB);
        UiSync.pace();
    }

    public void selectRegularSearch() {
        WebElement radio = wait.until(ExpectedConditions.presenceOfElementLocated(REGULAR_SEARCH_RADIO));
        if (!radio.isSelected()) {
            scrollAndJsClick(radio);
            wait.until(d -> d.findElement(REGULAR_SEARCH_RADIO).isSelected());
            UiSync.pace();
        }
    }

    public void selectStatement() {
        WebElement radio = wait.until(ExpectedConditions.presenceOfElementLocated(STATEMENT_RADIO));
        if (!radio.isSelected()) {
            scrollAndJsClick(radio);
            wait.until(d -> d.findElement(STATEMENT_RADIO).isSelected());
            UiSync.pace();
        }
    }

    public String getSelectedSearchMode() {
        WebElement regular = wait.until(ExpectedConditions.presenceOfElementLocated(REGULAR_SEARCH_RADIO));
        if (regular.isSelected()) {
            return "Regular Search";
        }
        WebElement statement = driver.findElement(STATEMENT_RADIO);
        if (statement.isSelected()) {
            return "Statement";
        }
        return "";
    }

    public String getSelectedOrderBy() {
        WebElement selected = wait.until(ExpectedConditions.visibilityOfElementLocated(ORDER_BY_SELECTED_ITEM));
        return selected.getText().trim();
    }

    public List<String> getAvailableOrderByOptions() {
        WebElement dropdown = wait.until(ExpectedConditions.elementToBeClickable(ORDER_BY_SELECT));
        scrollIntoView(dropdown);
        dropdown.click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(VISIBLE_DROPDOWN_OPTIONS));
        List<String> options = new ArrayList<>();
        for (WebElement opt : driver.findElements(VISIBLE_DROPDOWN_OPTIONS)) {
            String txt = opt.getText().trim();
            if (!txt.isEmpty()) {
                options.add(txt);
            }
        }
        WebElement heading = driver.findElement(PAGE_HEADING);
        heading.click();
        wait.until(d -> d.findElements(VISIBLE_DROPDOWN_OPTIONS).isEmpty());
        return options;
    }

    public void selectOrderBy(String optionText) {
        selectAntOption(ORDER_BY_SELECT, optionText);
    }

    public void selectSportsType(String sportName) {
        selectAntOption(SPORTS_TYPE_SELECT, sportName);
        wait.until(d -> d.findElement(CLUB_NAME_INPUT).isEnabled()
                || !d.findElement(SPORTS_TYPE_SELECT).getText().contains("Select Sport"));
    }

    public boolean isClubDropdownDisabled() {
        WebElement clubInput = wait.until(ExpectedConditions.presenceOfElementLocated(CLUB_NAME_INPUT));
        return !clubInput.isEnabled();
    }

    public String selectFirstAvailableClub() {
        WebElement dropdown = wait.until(ExpectedConditions.elementToBeClickable(CLUB_NAME_SELECT));
        scrollIntoView(dropdown);
        dropdown.click();
        By openPopup = By.cssSelector(".ant-select-dropdown:not(.ant-select-dropdown-hidden)");
        wait.until(ExpectedConditions.visibilityOfElementLocated(openPopup));
        List<WebElement> opts = driver.findElements(VISIBLE_DROPDOWN_OPTIONS);
        if (opts.isEmpty()) {
            // Close empty dropdown popup cleanly when QA has no clubs configured for the selected sport
            driver.findElement(PAGE_HEADING).click();
            return "";
        }
        String chosen = opts.get(0).getText().trim();
        scrollIntoView(opts.get(0));
        opts.get(0).click();
        wait.until(d -> d.findElements(VISIBLE_DROPDOWN_OPTIONS).isEmpty());
        UiSync.pace();
        return chosen;
    }

    public void clickClear() {
        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(CLEAR_BTN));
        scrollAndJsClick(btn);
        wait.until(d -> d.findElement(PATIENT_ID_INPUT).getAttribute("value").isEmpty()
                && d.findElement(FIRST_NAME_INPUT).getAttribute("value").isEmpty()
                && d.findElement(LAST_NAME_INPUT).getAttribute("value").isEmpty());
        UiSync.pace();
    }

    public void clickCancel() {
        String beforeUrl = driver.getCurrentUrl();
        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(CANCEL_BTN));
        scrollAndJsClick(btn);
        wait.until(ExpectedConditions.not(ExpectedConditions.urlToBe(beforeUrl)));
        UiSync.pace();
    }

    public void clickNewPatient() {
        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(NEW_PATIENT_BTN));
        scrollAndJsClick(btn);
        wait.until(ExpectedConditions.urlContains("/patient/demographics"));
        UiSync.pace();
    }

    public void clickSearch() {
        js.executeScript(
                "if (!window.__ehrNetHooked) {\n"
                + "  window.__ehrNetHooked = true;\n"
                + "  window.__ehrInFlight = 0;\n"
                + "  window.__ehrCompleted = 0;\n"
                + "  const origOpen = XMLHttpRequest.prototype.open;\n"
                + "  const origSend = XMLHttpRequest.prototype.send;\n"
                + "  XMLHttpRequest.prototype.open = function() { return origOpen.apply(this, arguments); };\n"
                + "  XMLHttpRequest.prototype.send = function() {\n"
                + "    window.__ehrInFlight++;\n"
                + "    this.addEventListener('loadend', () => { window.__ehrInFlight = Math.max(0, window.__ehrInFlight - 1); window.__ehrCompleted++; });\n"
                + "    return origSend.apply(this, arguments);\n"
                + "  };\n"
                + "  const origFetch = window.fetch;\n"
                + "  window.fetch = function() {\n"
                + "    window.__ehrInFlight++;\n"
                + "    return origFetch.apply(this, arguments).finally(() => { window.__ehrInFlight = Math.max(0, window.__ehrInFlight - 1); window.__ehrCompleted++; });\n"
                + "  };\n"
                + "}");
        long completedBefore = ((Number) js.executeScript("return window.__ehrCompleted || 0;")).longValue();
        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(SEARCH_BTN));
        scrollAndJsClick(btn);
        waitForSearchToSettle(completedBefore);
        UiSync.pace();
    }

    private void waitForSearchToSettle(long completedBefore) {
        wait.until(d -> {
            long completedNow = ((Number) js.executeScript("return window.__ehrCompleted || 0;")).longValue();
            long inFlight = ((Number) js.executeScript("return window.__ehrInFlight || 0;")).longValue();
            boolean spinnerGone = d.findElements(LOADING_SPINNER).isEmpty();
            boolean hasDomState = !d.findElements(DATA_ROWS).isEmpty()
                    || !d.findElements(NO_RESULTS_TEXT).isEmpty()
                    || !d.findElements(By.cssSelector(".ant-form-item-explain-error")).isEmpty();
            return completedNow > completedBefore && inFlight == 0 && spinnerGone && hasDomState;
        });
    }

    public int getResultRowCount() {
        return driver.findElements(DATA_ROWS).size();
    }

    public List<String> getResultPatientIds() {
        List<String> ids = new ArrayList<>();
        for (WebElement row : driver.findElements(DATA_ROWS)) {
            String key = row.getAttribute("data-row-key");
            if (key != null && !key.isBlank()) {
                ids.add(key.trim());
            }
        }
        return ids;
    }

    public boolean hasPatientIdInResults(String patientId) {
        return getResultPatientIds().contains(patientId.trim());
    }

    public boolean hasNoResultsMessage() {
        return getResultRowCount() == 0 && !driver.findElements(NO_RESULTS_TEXT).isEmpty();
    }

    public String getFieldValue(String inputId) {
        WebElement el = wait.until(ExpectedConditions.presenceOfElementLocated(By.id(inputId)));
        String val = el.getAttribute("value");
        return val == null ? "" : val;
    }

    public void selectPatientById(String patientId) {
        By rowSelectBtn = By.xpath(
                "//tr[@data-row-key='" + patientId.trim() + "']//button[normalize-space()='Select' or .//span[normalize-space()='Select']]");
        WebElement btn = wait.until(ExpectedConditions.presenceOfElementLocated(rowSelectBtn));
        scrollAndJsClick(btn);
        wait.until(ExpectedConditions.urlContains("/superbill/ehr-fee-claim"));
        UiSync.pace();
    }

    private void selectAntOption(By selectLocator, String optionText) {
        WebElement dropdown = wait.until(ExpectedConditions.elementToBeClickable(selectLocator));
        scrollIntoView(dropdown);
        dropdown.click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(VISIBLE_DROPDOWN_OPTIONS));
        List<WebElement> opts = driver.findElements(VISIBLE_DROPDOWN_OPTIONS);
        for (WebElement opt : opts) {
            if (opt.getText().trim().equalsIgnoreCase(optionText.trim())) {
                scrollIntoView(opt);
                opt.click();
                wait.until(d -> d.findElements(VISIBLE_DROPDOWN_OPTIONS).isEmpty());
                UiSync.pace();
                return;
            }
        }
        throw new IllegalArgumentException("Dropdown option not found: " + optionText);
    }

    private void clearAndType(By locator, String text) {
        WebElement input = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
        scrollIntoView(input);
        js.executeScript("arguments[0].focus();", input);
        input.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        if (text != null && !text.isEmpty()) {
            input.sendKeys(text);
        }
        UiSync.pace();
    }

    private void scrollIntoView(WebElement element) {
        js.executeScript("arguments[0].scrollIntoView({block:'center'});", element);
    }

    private void scrollAndJsClick(WebElement element) {
        scrollIntoView(element);
        js.executeScript("arguments[0].click();", element);
    }
}
