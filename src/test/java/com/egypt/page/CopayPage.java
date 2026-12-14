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
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.egypt.utills.BaseClass;
import com.egypt.utills.ConfigReader;

/**
 * Page Object for the EgyptHealthBook "Billing Details -> Patient Pay / CoPay"
 * module, covering both the Select Patient search screen and the Create Copay
 * form screen.
 *
 * <p>Uses verified Ant Design DOM locators and explicit {@link WebDriverWait}
 * conditions throughout (no {@code Thread.sleep}). Instance-scoped driver state
 * keeps this page object thread-safe for parallel TestNG execution.</p>
 */
public class CopayPage extends BaseClass {

    // ==================== 1. Navigation & Select Patient Locators ====================

    private static final By BILLING_DETAILS_MENU = By.xpath(
            "//span[contains(@class,'sidebar-label') and normalize-space()='Billing Details']");
    private static final By PATIENT_PAY_COPAY_SUBMENU = By.xpath(
            "//a[contains(@class,'submenu-item') and normalize-space()='Patient Pay / CoPay'] | "
            + "//span[contains(@class,'submenu-item') and normalize-space()='Patient Pay / CoPay']");

    // Select Patient search inputs
    private static final By PATIENT_ID_INPUT = By.id("pid");
    private static final By NATIONAL_ID_INPUT = By.id("ssn");
    private static final By FIRST_NAME_INPUT = By.id("firstName");
    private static final By LAST_NAME_INPUT = By.id("lastName");
    private static final By USERNAME_INPUT = By.id("usrname");
    private static final By EXT_MED_REC_NO_INPUT = By.id("medno");
    private static final By DOB_INPUT = By.id("dob");

    // Select Patient Ant Design dropdown inputs & selectors
    private static final By ORDER_BY_INPUT = By.id("orderby");
    private static final By ORDER_BY_SELECTOR = By.xpath(
            "//input[@id='orderby']/ancestor::div[contains(@class,'ant-select-selector')][1]");

    private static final By SPORTS_TYPE_INPUT = By.id("sportType");
    private static final By SPORTS_TYPE_SELECTOR = By.xpath(
            "//input[@id='sportType']/ancestor::div[contains(@class,'ant-select-selector')][1]");

    private static final By CLUB_NAME_INPUT = By.id("clubName");
    private static final By CLUB_NAME_SELECT_CONTAINER = By.xpath(
            "//input[@id='clubName']/ancestor::div[contains(concat(' ', normalize-space(@class), ' '), ' ant-select ')][1]");
    private static final By CLUB_NAME_SELECTOR = By.xpath(
            "//input[@id='clubName']/ancestor::div[contains(@class,'ant-select-selector')][1]");

    // Select By radio group (click ancestor label; check checked state on input)
    private static final By SELECT_BY_REGULAR_INPUT = By.cssSelector(
            "input[name='selectBy'][value='Regular Search']");
    private static final By SELECT_BY_REGULAR_LABEL = By.xpath(
            "//input[@name='selectBy' and @value='Regular Search']/ancestor::label[1]");
    private static final By SELECT_BY_STATEMENT_INPUT = By.cssSelector(
            "input[name='selectBy'][value='Statement']");
    private static final By SELECT_BY_STATEMENT_LABEL = By.xpath(
            "//input[@name='selectBy' and @value='Statement']/ancestor::label[1]");

    // Select Patient action buttons
    private static final By CLEAR_BTN = By.xpath(
            "//div[contains(@class,'ps-actions-wrap')]//button[.//span[text()='Clear']]");
    private static final By SEARCH_BTN = By.xpath(
            "//div[contains(@class,'ps-actions-wrap')]//button[.//span[text()='Search']]");
    private static final By NEW_PATIENT_BTN = By.xpath(
            "//div[contains(@class,'ps-actions-wrap')]//button[.//span[text()='New patient']]");

    // Search Results section & Ant Design table
    private static final By SEARCH_RESULTS_HEADER = By.cssSelector(
            ".search-results-section .ant-divider-inner-text");
    private static final By SEARCH_RESULT_ROWS = By.cssSelector(
            "tbody.ant-table-tbody tr.ant-table-row");
    private static final String ROW_SELECT_BTN_BY_PATIENT_ID_XPATH =
            "//tr[@data-row-key='%s']//button[.//span[text()='Select']]";

    // ==================== 2. Create Copay Screen Locators ====================

    private static final By GO_BACK_BTN = By.xpath(
            "//div[contains(@class,'create-copay-header')]//button[.//span[text()='Go Back']]");
    private static final By CREATE_COPAY_SECTION = By.cssSelector(".create-copay-section");
    private static final By READONLY_PATIENT_INFO_INPUTS = By.cssSelector(
            ".create-copay-section input[disabled]");
    private static final String CREATE_COPAY_FIELD_BY_LABEL_XPATH =
            "//div[contains(@class,'create-copay-section')]//label[contains(normalize-space(),'%s')]"
            + "/ancestor::div[contains(concat(' ', normalize-space(@class), ' '), ' ant-form-item ')][1]//input";

    // Create Copay Ant Design dropdowns
    private static final By PHYSICIAN_INPUT = By.id("doid");
    private static final By PHYSICIAN_SELECTOR = By.xpath(
            "//input[@id='doid']/ancestor::div[contains(@class,'ant-select-selector')][1]");

    private static final By INSURANCE_INPUT = By.id("insno");
    private static final By INSURANCE_SELECTOR = By.xpath(
            "//input[@id='insno']/ancestor::div[contains(@class,'ant-select-selector')][1]");

    private static final By LOCATION_INPUT = By.id("oid");
    private static final By LOCATION_SELECTOR = By.xpath(
            "//input[@id='oid']/ancestor::div[contains(@class,'ant-select-selector')][1]");

    // Create Copay amounts, dates, reference & remarks
    private static final By COPAY_AMOUNT_INPUT = By.id("coamt");
    private static final By AMOUNT_PAID_INPUT = By.id("pamt");
    private static final By SERVICE_DATE_INPUT = By.id("servicedate");
    private static final By DEPOSIT_DATE_INPUT = By.id("depdate");
    private static final By PAYMENT_DATE_INPUT = By.id("paymentdate");
    private static final By FILE_REF_NO_INPUT = By.id("filereff");
    private static final By REMARKS_TEXTAREA = By.id("rem");

    // Payment Type & Mode Of Payment radio groups
    private static final String PAYMENT_TYPE_INPUT_CSS = "input[name='paytype'][value='%s']";
    private static final String PAYMENT_TYPE_LABEL_XPATH =
            "//input[@name='paytype' and @value='%s']/ancestor::label[1]";
    private static final String PAYMENT_MODE_INPUT_CSS = "input[name='mode'][value='%s']";
    private static final String PAYMENT_MODE_LABEL_XPATH =
            "//input[@name='mode' and @value='%s']/ancestor::label[1]";

    // Conditional Check payment fields (rendered when Mode Of Payment = Check)
    private static final By CHECK_NO_INPUT = By.xpath(
            "//label[contains(normalize-space(),'Check No')]/ancestor::div[contains(concat(' ', normalize-space(@class), ' '), ' ant-form-item ')][1]//input"
            + " | //input[@id='chkno' or @id='checkno' or @id='checkNo']");
    private static final By CHECK_DATE_INPUT = By.xpath(
            "//label[contains(normalize-space(),'Check Date')]/ancestor::div[contains(concat(' ', normalize-space(@class), ' '), ' ant-form-item ')][1]//input"
            + " | //input[@id='chkdate' or @id='checkdate' or @id='checkDate']");
    private static final By BANK_ISSUED_FORM_ITEM = By.xpath(
            "//label[contains(normalize-space(),'Bank Issued')]/ancestor::div[contains(concat(' ', normalize-space(@class), ' '), ' ant-form-item ')][1]");
    private static final By BANK_ISSUED_INPUT = By.xpath(
            "//label[contains(normalize-space(),'Bank Issued')]/ancestor::div[contains(concat(' ', normalize-space(@class), ' '), ' ant-form-item ')][1]//input"
            + " | //input[@id='bankissued' or @id='bankIssued' or @id='bank']");

    // Create Copay action buttons
    private static final By SUBMIT_BTN = By.xpath(
            "//div[contains(@class,'create-copay-actions')]//button[@type='submit']");
    private static final By CANCEL_BTN = By.xpath(
            "//div[contains(@class,'create-copay-actions')]//button[.//span[text()='Cancel']]");
    private static final By RESET_BTN = By.xpath(
            "//div[contains(@class,'create-copay-actions')]//button[.//span[normalize-space()='Reset' or normalize-space()='Clear']]");

    // ==================== 3. Patient Demographics ("New patient" Branch) Locators ====================

    // Personal & Identity
    private static final By DEMO_PREFIX_INPUT = By.id("prefix");
    private static final By DEMO_PREFIX_SELECTOR = By.xpath(
            "//input[@id='prefix']/ancestor::div[contains(@class,'ant-select-selector')][1]");
    private static final By DEMO_FIRST_NAME_INPUT = By.id("firstName");
    private static final By DEMO_MIDDLE_NAME_INPUT = By.id("middleName");
    private static final By DEMO_LAST_NAME_INPUT = By.id("lastName");
    private static final By DEMO_SUFFIX_INPUT = By.id("suffix");
    private static final By DEMO_SUFFIX_SELECTOR = By.xpath(
            "//input[@id='suffix']/ancestor::div[contains(@class,'ant-select-selector')][1]");
    private static final By DEMO_SSN_INPUT = By.id("ssn");
    private static final By DEMO_DOB_INPUT = By.id("dob");
    private static final By DEMO_AGE_INPUT = By.id("age");
    private static final By DEMO_MARITAL_STATUS_INPUT = By.id("maritalStatus");
    private static final By DEMO_MARITAL_STATUS_SELECTOR = By.xpath(
            "//input[@id='maritalStatus']/ancestor::div[contains(@class,'ant-select-selector')][1]");
    private static final By DEMO_SEX_INPUT = By.id("sex");
    private static final By DEMO_SEX_SELECTOR = By.xpath(
            "//input[@id='sex']/ancestor::div[contains(@class,'ant-select-selector')][1]");

    // Address & Contact
    private static final By DEMO_ADDRESS1_INPUT = By.id("address1");
    private static final By DEMO_ADDRESS2_INPUT = By.id("address2");
    private static final By DEMO_CITY_INPUT = By.id("city");
    private static final By DEMO_STATE_INPUT = By.id("state");
    private static final By DEMO_STATE_SELECTOR = By.xpath(
            "//input[@id='state']/ancestor::div[contains(@class,'ant-select-selector')][1]");
    private static final By DEMO_COUNTRY_INPUT = By.id("country");
    private static final By DEMO_COUNTRY_SELECTOR = By.xpath(
            "//input[@id='country']/ancestor::div[contains(@class,'ant-select-selector')][1]");
    private static final By DEMO_ZIP_INPUT = By.id("zip");
    private static final By DEMO_CELL_PREFIX_INPUT = By.id("cellPrefix");
    private static final By DEMO_CELL_PREFIX_SELECTOR = By.xpath(
            "//input[@id='cellPrefix']/ancestor::div[contains(@class,'ant-select-selector')][1]");
    private static final By DEMO_CELL_PHONE_INPUT = By.id("cellPhone");
    private static final String DEMO_WHATSAPP_INPUT_XPATH =
            "//div[@id='whatsAppNo']//input[@type='radio' and @value='%s'] | //input[@type='radio' and @name='whatsAppNo' and @value='%s']";
    private static final String DEMO_WHATSAPP_LABEL_XPATH =
            "//div[@id='whatsAppNo']//input[@type='radio' and @value='%s']/ancestor::label[1] | //input[@type='radio' and @name='whatsAppNo' and @value='%s']/ancestor::label[1]";
    private static final By DEMO_DAY_PHONE_INPUT = By.id("dayPhone");
    private static final By DEMO_EXT_INPUT = By.id("ext");
    private static final By DEMO_EVE_PHONE_INPUT = By.id("evePhone");
    private static final By DEMO_FILE_REF_NO_INPUT = By.id("fileRefNo");
    private static final By DEMO_EMAIL_INPUT = By.id("email");
    private static final By DEMO_PREF_COMM_INPUT = By.id("prefComm");
    private static final By DEMO_PREF_COMM_SELECTOR = By.xpath(
            "//input[@id='prefComm']/ancestor::div[contains(@class,'ant-select-selector')][1]");
    private static final By DEMO_USERNAME_INPUT = By.id("username");
    private static final By DEMO_PASSWORD_INPUT = By.id("password");

    // Practice & Provider
    private static final By DEMO_PRACTICE_READONLY_INPUT = By.xpath(
            "//label[contains(normalize-space(),'Practice')]/ancestor::div[contains(concat(' ', normalize-space(@class), ' '), ' ant-form-item ')][1]//input"
            + " | //*[self::label or self::span or self::div][normalize-space()='Practice' or normalize-space()='Practice *' or normalize-space()='Practice:']/following::input[1]"
            + " | //input[(@readonly or @disabled) and (contains(translate(@value,'abcdefghijklmnopqrstuvwxyz','ABCDEFGHIJKLMNOPQRSTUVWXYZ'),'NEW VALUE') or contains(translate(@value,'abcdefghijklmnopqrstuvwxyz','ABCDEFGHIJKLMNOPQRSTUVWXYZ'),'HOSPITAL'))]");
    private static final By DEMO_LOCATION_INPUT = By.id("locationId");
    private static final By DEMO_LOCATION_SELECTOR = By.xpath(
            "//input[@id='locationId']/ancestor::div[contains(@class,'ant-select-selector')][1]");
    private static final By DEMO_PHYSICIAN_INPUT = By.id("physicianId");
    private static final By DEMO_PHYSICIAN_SELECT_CONTAINER = By.xpath(
            "//input[@id='physicianId']/ancestor::div[contains(concat(' ', normalize-space(@class), ' '), ' ant-select ')][1]");
    private static final By DEMO_PHYSICIAN_SELECTOR = By.xpath(
            "//input[@id='physicianId']/ancestor::div[contains(@class,'ant-select-selector')][1]");

    // Instructions & Coverage (immediately above .modern-action-bar — never uses dynamic React name=":r..:")
    private static final By DEMO_SPECIAL_INSTRUCTIONS_INPUT = By.id("specialInstructions");
    private static final String DEMO_COVERAGE_INPUT_XPATH =
            "//div[contains(@class,'modern-action-bar')]/preceding::div[contains(@class,'ant-radio-group')][1]//input[@type='radio' and @value='%s'] | "
            + "//label[contains(@class,'ant-radio-wrapper')][.//span[normalize-space()='%s']]//input[@type='radio']";
    private static final String DEMO_COVERAGE_LABEL_XPATH =
            "//div[contains(@class,'modern-action-bar')]/preceding::div[contains(@class,'ant-radio-group')][1]//input[@type='radio' and @value='%s']/ancestor::label[1] | "
            + "//label[contains(@class,'ant-radio-wrapper')][.//span[normalize-space()='%s']]";

    // Patient Demographics action buttons inside .modern-action-bar
    private static final By DEMO_ACTION_BAR = By.cssSelector(".modern-action-bar");
    private static final By DEMO_CANCEL_BTN = By.xpath(
            "//div[contains(@class,'modern-action-bar')]//button[.//span[normalize-space()='Cancel'] or normalize-space()='Cancel']");
    private static final By DEMO_CLEAR_BTN = By.xpath(
            "//div[contains(@class,'modern-action-bar')]//button[.//span[normalize-space()='Clear'] or normalize-space()='Clear']");
    private static final By DEMO_SUBMIT_BTN = By.xpath(
            "//div[contains(@class,'modern-action-bar')]//button[@type='submit']");

    // ==================== Common Ant Design Popups, Spinners & Feedback ====================

    private static final By VISIBLE_DROPDOWN_POPUP = By.cssSelector(
            ".ant-select-dropdown:not(.ant-select-dropdown-hidden)");
    private static final By DROPDOWN_OPTION_ITEMS = By.cssSelector(".ant-select-item-option");
    private static final By LOADING_SPINNER = By.cssSelector(".ant-spin-spinning");
    private static final By TABLE_EMPTY_STATE = By.cssSelector(
            ".ant-table-tbody .ant-empty, .ant-empty-description");
    private static final By FORM_VALIDATION_ERRORS = By.xpath(
            "//div[contains(@class,'ant-form-item-explain-error')][normalize-space()!='']");
    private static final By TOAST_MESSAGE = By.cssSelector(
            ".ant-message-notice, .ant-notification-notice");
    private static final By SUCCESS_NOTICE = By.cssSelector(
            ".ant-message-success, .ant-notification-notice-success, .ant-alert-success");
    private static final By ERROR_NOTICE = By.cssSelector(
            ".ant-message-error, .ant-message-warning, .ant-notification-notice-error, "
            + ".ant-notification-notice-warning, .ant-alert-error, .ant-alert-warning");

    private final WebDriver driver;

    public CopayPage(WebDriver driver) {
        if (driver == null) {
            throw new IllegalArgumentException(
                    "WebDriver is NULL. Initialize driver before creating CopayPage.");
        }
        this.driver = driver;
        PageFactory.initElements(driver, this);
    }

    // ==================== Explicit Wait & Element Helpers ====================

    private int explicitWaitSeconds() {
        return ConfigReader.getInt("wait.explicit");
    }

    private WebDriverWait waitExplicit() {
        return new WebDriverWait(driver, Duration.ofSeconds(explicitWaitSeconds()));
    }

    private WebDriverWait waitShort(long seconds) {
        return new WebDriverWait(driver, Duration.ofSeconds(seconds));
    }

    private Keys selectAllModifier() {
        String os = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
        return os.contains("mac") ? Keys.COMMAND : Keys.CONTROL;
    }

    private WebElement waitVisible(By locator) {
        return waitExplicit().until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    private WebElement waitClickable(By locator) {
        return waitExplicit().until(ExpectedConditions.elementToBeClickable(locator));
    }

    private void scrollIntoView(WebElement element) {
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({block:'center', inline:'nearest'});", element);
    }

    private void safeClick(By locator) {
        WebElement element = waitClickable(locator);
        scrollIntoView(element);
        try {
            element.click();
        } catch (ElementClickInterceptedException | StaleElementReferenceException e) {
            WebElement fresh = waitVisible(locator);
            scrollIntoView(fresh);
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", fresh);
        }
    }

    private void clickElementSafely(WebElement element) {
        scrollIntoView(element);
        try {
            element.click();
        } catch (ElementClickInterceptedException | StaleElementReferenceException e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
        }
    }

    private void clearAndType(By locator, String value) {
        WebElement field = waitVisible(locator);
        scrollIntoView(field);
        try {
            field.click();
        } catch (ElementClickInterceptedException e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", field);
        }
        field.sendKeys(Keys.chord(selectAllModifier(), "a"), Keys.BACK_SPACE);
        if (value != null && !value.isEmpty()) {
            field.sendKeys(value);
        }
    }

    private void enterDatePickerValue(By locator, String dateValue) {
        WebElement input = waitVisible(locator);
        scrollIntoView(input);
        try {
            input.click();
        } catch (ElementClickInterceptedException e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", input);
        }
        input.sendKeys(Keys.chord(selectAllModifier(), "a"), Keys.BACK_SPACE);
        if (dateValue != null && !dateValue.isEmpty()) {
            input.sendKeys(dateValue);
            input.sendKeys(Keys.ENTER);
        }
        input.sendKeys(Keys.TAB);
    }

    private boolean isElementVisibleNow(By locator) {
        for (WebElement el : driver.findElements(locator)) {
            try {
                if (el.isDisplayed()) {
                    return true;
                }
            } catch (StaleElementReferenceException ignored) {
                // Skip stale element
            }
        }
        return false;
    }

    private String getInputValue(By locator) {
        WebElement el = waitVisible(locator);
        String val = el.getDomProperty("value");
        return val == null ? "" : val.trim();
    }

    private String getInputMaxLength(By locator) {
        WebElement el = waitVisible(locator);
        String maxLen = el.getDomAttribute("maxlength");
        return maxLen == null ? "" : maxLen.trim();
    }

    private boolean isFieldReadOnlyOrDisabled(WebElement input) {
        String readOnlyAttr = input.getDomAttribute("readonly");
        String readOnlyProp = input.getDomProperty("readOnly");
        String disabledAttr = input.getDomAttribute("disabled");
        String classAttr = input.getDomAttribute("class");
        boolean hasDisabledClass = classAttr != null && classAttr.contains("ant-input-disabled");
        return readOnlyAttr != null
                || "true".equalsIgnoreCase(readOnlyProp)
                || disabledAttr != null
                || !input.isEnabled()
                || hasDisabledClass;
    }

    // ==================== Ant Design Select Helpers ====================

    private WebElement openAntSelectAndGetPopup(By selectorLocator) {
        safeClick(selectorLocator);
        try {
            return waitForVisibleSelectPopup(waitShort(3));
        } catch (TimeoutException ignored) {
            WebElement selector = waitVisible(selectorLocator);
            scrollIntoView(selector);
            ((JavascriptExecutor) driver).executeScript(
                    "arguments[0].dispatchEvent(new MouseEvent('mousedown', {bubbles:true})); arguments[0].click();",
                    selector);
            return waitForVisibleSelectPopup(waitExplicit());
        }
    }

    private WebElement waitForVisibleSelectPopup(WebDriverWait wait) {
        return wait.until(d -> {
            List<WebElement> popups = d.findElements(VISIBLE_DROPDOWN_POPUP);
            for (int i = popups.size() - 1; i >= 0; i--) {
                WebElement popup = popups.get(i);
                try {
                    if (popup.isDisplayed()) {
                        return popup;
                    }
                } catch (StaleElementReferenceException ignored) {
                    // Retry on next poll
                }
            }
            return null;
        });
    }

    private String selectAntDropdownOption(By selectorLocator, By searchInputLocator, String optionText) {
        openAntSelectAndGetPopup(selectorLocator);

        if (searchInputLocator != null) {
            List<WebElement> inputs = driver.findElements(searchInputLocator);
            if (!inputs.isEmpty()) {
                WebElement input = inputs.get(0);
                if (!"true".equalsIgnoreCase(input.getDomProperty("readOnly"))) {
                    try {
                        input.sendKeys(Keys.chord(selectAllModifier(), "a"), Keys.BACK_SPACE);
                        input.sendKeys(optionText);
                    } catch (Exception ignored) {
                        // Non-searchable combobox; fall through to click visible option
                    }
                }
            }
        }

        String target = optionText.trim();
        WebElement matchedOption = waitExplicit().until(d -> {
            List<WebElement> popups = d.findElements(VISIBLE_DROPDOWN_POPUP);
            for (int i = popups.size() - 1; i >= 0; i--) {
                WebElement popup = popups.get(i);
                try {
                    if (!popup.isDisplayed()) {
                        continue;
                    }
                    WebElement partialMatch = null;
                    for (WebElement opt : popup.findElements(DROPDOWN_OPTION_ITEMS)) {
                        String label = extractOptionLabel(opt);
                        if (label.equalsIgnoreCase(target)) {
                            return opt;
                        }
                        if (partialMatch == null
                                && label.toLowerCase(Locale.ROOT).contains(target.toLowerCase(Locale.ROOT))) {
                            partialMatch = opt;
                        }
                    }
                    if (partialMatch != null) {
                        return partialMatch;
                    }
                } catch (StaleElementReferenceException ignored) {
                    // Retry on next poll
                }
            }
            return null;
        });

        String chosenLabel = extractOptionLabel(matchedOption);
        clickElementSafely(matchedOption);
        waitForDropdownPopupToClose();
        return chosenLabel;
    }

    private String selectFirstValidAntOption(By selectorLocator) {
        openAntSelectAndGetPopup(selectorLocator);

        WebElement firstValid = waitExplicit().until(d -> {
            List<WebElement> popups = d.findElements(VISIBLE_DROPDOWN_POPUP);
            for (int i = popups.size() - 1; i >= 0; i--) {
                WebElement popup = popups.get(i);
                try {
                    if (!popup.isDisplayed()) {
                        continue;
                    }
                    for (WebElement opt : popup.findElements(DROPDOWN_OPTION_ITEMS)) {
                        String label = extractOptionLabel(opt);
                        if (!isPlaceholderOption(label)) {
                            return opt;
                        }
                    }
                } catch (StaleElementReferenceException ignored) {
                    // Retry on next poll
                }
            }
            return null;
        });

        String chosenLabel = extractOptionLabel(firstValid);
        clickElementSafely(firstValid);
        waitForDropdownPopupToClose();
        return chosenLabel;
    }

    private void waitForDropdownPopupToClose() {
        try {
            waitShort(5).until(d -> {
                for (WebElement popup : d.findElements(VISIBLE_DROPDOWN_POPUP)) {
                    try {
                        if (popup.isDisplayed()) {
                            return false;
                        }
                    } catch (StaleElementReferenceException ignored) {
                        // Removed
                    }
                }
                return true;
            });
        } catch (TimeoutException ignored) {
            // Popup remained open
        }
    }

    private String extractOptionLabel(WebElement option) {
        String title = option.getDomAttribute("title");
        if (title != null && !title.trim().isEmpty()) {
            return title.trim();
        }
        return option.getText().trim();
    }

    private boolean isPlaceholderOption(String label) {
        if (label == null || label.trim().isEmpty()) {
            return true;
        }
        String normalized = label.trim().toLowerCase(Locale.ROOT);
        return normalized.equals("select")
                || normalized.equals("select one")
                || normalized.startsWith("select ")
                || normalized.equals("all")
                || normalized.equals("no data");
    }

    private String getSelectedTextFromSelector(By selectorLocator) {
        WebElement selector = waitVisible(selectorLocator);
        List<WebElement> selected = selector.findElements(By.cssSelector(".ant-select-selection-item"));
        return selected.isEmpty() ? "" : selected.get(0).getText().trim();
    }

    // ==================== Navigation ====================

    private void ensureLoggedInOnAppShell() {
        String currentUrl = driver.getCurrentUrl();
        if (currentUrl != null && currentUrl.toLowerCase(Locale.ROOT).contains("/login")) {
            throw new IllegalStateException(
                    "User must be logged in on the dashboard/app shell before navigating to Patient Pay / CoPay. Current URL: "
                            + currentUrl);
        }
        waitVisible(BILLING_DETAILS_MENU);
    }

    /**
     * Navigates through the authenticated sidebar UI ("Billing Details" ->
     * "Patient Pay / CoPay") and waits for the Select Patient screen to load.
     */
    public void navigateToPatientPayCopay() {
        if (isSelectPatientPageLoaded()) {
            return;
        }

        ensureLoggedInOnAppShell();
        if (findFirstVisible(PATIENT_PAY_COPAY_SUBMENU) == null) {
            safeClick(BILLING_DETAILS_MENU);
            waitExplicit().until(d -> findFirstVisible(PATIENT_PAY_COPAY_SUBMENU) != null);
        }

        String urlBeforeClick = driver.getCurrentUrl();
        WebElement submenu = waitExplicit().until(d -> findFirstVisible(PATIENT_PAY_COPAY_SUBMENU));
        clickElementSafely(submenu);

        try {
            waitShort(4).until(d ->
                    isSelectPatientPageLoaded()
                            || (urlBeforeClick != null && !urlBeforeClick.equals(d.getCurrentUrl())));
        } catch (TimeoutException ignored) {
            WebElement visibleSubmenu = findFirstVisible(PATIENT_PAY_COPAY_SUBMENU);
            if (visibleSubmenu != null) {
                scrollIntoView(visibleSubmenu);
                ((JavascriptExecutor) driver).executeScript("arguments[0].click();", visibleSubmenu);
            }
        }

        waitForSelectPatientPageReady();
    }

    private WebElement findFirstVisible(By locator) {
        for (WebElement el : driver.findElements(locator)) {
            try {
                if (el.isDisplayed()) {
                    return el;
                }
            } catch (StaleElementReferenceException ignored) {
                // Continue scanning
            }
        }
        return null;
    }

    private boolean isCopaySelectPatientUrl() {
        String url = driver.getCurrentUrl();
        if (url == null) {
            return false;
        }
        String lower = url.toLowerCase(Locale.ROOT);
        return lower.contains("copay")
                && !lower.contains("/copay/create")
                && !lower.contains("/demographics");
    }

    public void waitForSelectPatientPageReady() {
        waitExplicit().until(d -> isCopaySelectPatientUrl());
        waitVisible(PATIENT_ID_INPUT);
        waitVisible(SEARCH_BTN);
        waitVisible(CLEAR_BTN);
    }

    public boolean isSelectPatientPageLoaded() {
        return isCopaySelectPatientUrl()
                && isElementVisibleNow(PATIENT_ID_INPUT)
                && isElementVisibleNow(SEARCH_BTN)
                && isElementVisibleNow(CLEAR_BTN);
    }

    public void waitForCreateCopayPageReady() {
        waitVisible(CREATE_COPAY_SECTION);
        waitVisible(AMOUNT_PAID_INPUT);
        waitVisible(SUBMIT_BTN);
    }

    public boolean isCreateCopayPageLoaded() {
        return isElementVisibleNow(CREATE_COPAY_SECTION)
                && isElementVisibleNow(AMOUNT_PAID_INPUT)
                && isElementVisibleNow(SUBMIT_BTN);
    }

    // ==================== Select Patient: Search Filters & Controls ====================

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

    public void enterExtMedRecNo(String extMedRecNo) {
        clearAndType(EXT_MED_REC_NO_INPUT, extMedRecNo);
    }

    public void enterDateOfBirth(String dob) {
        enterDatePickerValue(DOB_INPUT, dob);
    }

    public String getPatientIdValue() {
        return getInputValue(PATIENT_ID_INPUT);
    }

    public String getNationalIdValue() {
        return getInputValue(NATIONAL_ID_INPUT);
    }

    public String getFirstNameValue() {
        return getInputValue(FIRST_NAME_INPUT);
    }

    public String getLastNameValue() {
        return getInputValue(LAST_NAME_INPUT);
    }

    public String getUsernameValue() {
        return getInputValue(USERNAME_INPUT);
    }

    public String getExtMedRecNoValue() {
        return getInputValue(EXT_MED_REC_NO_INPUT);
    }

    public String getDateOfBirthValue() {
        return getInputValue(DOB_INPUT);
    }

    public String selectOrderBy(String orderBy) {
        return selectAntDropdownOption(ORDER_BY_SELECTOR, ORDER_BY_INPUT, orderBy);
    }

    public String getSelectedOrderByText() {
        return getSelectedTextFromSelector(ORDER_BY_SELECTOR);
    }

    public String selectSportsType(String sportsType) {
        return selectAntDropdownOption(SPORTS_TYPE_SELECTOR, SPORTS_TYPE_INPUT, sportsType);
    }

    public String selectFirstAvailableSportsType() {
        return selectFirstValidAntOption(SPORTS_TYPE_SELECTOR);
    }

    public String getSelectedSportsTypeText() {
        return getSelectedTextFromSelector(SPORTS_TYPE_SELECTOR);
    }

    public boolean isClubTeamDropdownDisabled() {
        WebElement container = waitVisible(CLUB_NAME_SELECT_CONTAINER);
        String classes = container.getDomAttribute("class");
        boolean containerDisabled = classes != null && classes.contains("ant-select-disabled");
        List<WebElement> inputs = driver.findElements(CLUB_NAME_INPUT);
        boolean inputDisabled = !inputs.isEmpty()
                && (inputs.get(0).getDomAttribute("disabled") != null || !inputs.get(0).isEnabled());
        return containerDisabled || inputDisabled;
    }

    public boolean waitForClubTeamDropdownEnabled() {
        try {
            return Boolean.TRUE.equals(waitExplicit().until(d -> !isClubTeamDropdownDisabled()));
        } catch (TimeoutException e) {
            return false;
        }
    }

    public String selectClubTeam(String clubName) {
        waitForClubTeamDropdownEnabled();
        return selectAntDropdownOption(CLUB_NAME_SELECTOR, CLUB_NAME_INPUT, clubName);
    }

    public String selectFirstAvailableClubTeam() {
        waitForClubTeamDropdownEnabled();
        return selectFirstValidAntOption(CLUB_NAME_SELECTOR);
    }

    public String getSelectedClubTeamText() {
        return getSelectedTextFromSelector(CLUB_NAME_SELECTOR);
    }

    public void selectRegularSearchRadio() {
        safeClick(SELECT_BY_REGULAR_LABEL);
    }

    public void selectStatementRadio() {
        safeClick(SELECT_BY_STATEMENT_LABEL);
    }

    public void selectSearchBy(String option) {
        if ("Statement".equalsIgnoreCase(option.trim())) {
            selectStatementRadio();
        } else {
            selectRegularSearchRadio();
        }
    }

    public boolean isRegularSearchSelected() {
        WebElement radio = waitExplicit().until(ExpectedConditions.presenceOfElementLocated(SELECT_BY_REGULAR_INPUT));
        return radio.isSelected();
    }

    public boolean isStatementSelected() {
        WebElement radio = waitExplicit().until(ExpectedConditions.presenceOfElementLocated(SELECT_BY_STATEMENT_INPUT));
        return radio.isSelected();
    }

    public void clickSearch() {
        safeClick(SEARCH_BTN);
        waitForSearchResultsToSettle();
    }

    public void clickClear() {
        safeClick(CLEAR_BTN);
        waitExplicit().until(d -> areSearchTextFiltersCleared());
    }

    public void clickNewPatient() {
        safeClick(NEW_PATIENT_BTN);
    }

    public boolean areSearchTextFiltersCleared() {
        return getPatientIdValue().isEmpty()
                && getNationalIdValue().isEmpty()
                && getFirstNameValue().isEmpty()
                && getLastNameValue().isEmpty()
                && getUsernameValue().isEmpty()
                && getExtMedRecNoValue().isEmpty()
                && getDateOfBirthValue().isEmpty();
    }

    /** Convenience helper: enters a Patient ID, clicks Search, and waits for results. */
    public void searchPatientById(String patientId) {
        enterPatientId(patientId);
        clickSearch();
    }

    // ==================== Select Patient: Search Results & Row Selection ====================

    public void waitForSearchResultsToSettle() {
        try {
            waitExplicit().until(ExpectedConditions.invisibilityOfElementLocated(LOADING_SPINNER));
        } catch (TimeoutException ignored) {
            // Fast responses may not display a spinner
        }
        waitExplicit().until(d ->
                !d.findElements(SEARCH_RESULT_ROWS).isEmpty()
                        || isElementVisibleNow(TABLE_EMPTY_STATE)
                        || isElementVisibleNow(SEARCH_RESULTS_HEADER)
                        || isElementVisibleNow(ERROR_NOTICE)
                        || !getVisibleFormValidationErrors().isEmpty());
    }

    public String getSearchResultsHeaderText() {
        return waitVisible(SEARCH_RESULTS_HEADER).getText().trim();
    }

    public int getSearchResultRowCount() {
        return driver.findElements(SEARCH_RESULT_ROWS).size();
    }

    public List<String> getSearchResultPatientIds() {
        List<String> ids = new ArrayList<>();
        for (WebElement row : driver.findElements(SEARCH_RESULT_ROWS)) {
            try {
                String key = row.getDomAttribute("data-row-key");
                if (key != null && !key.trim().isEmpty()) {
                    ids.add(key.trim());
                }
            } catch (StaleElementReferenceException ignored) {
                // Skip stale row
            }
        }
        return ids;
    }

    public List<String> getAllSearchResultRowsText() {
        List<String> rows = new ArrayList<>();
        for (WebElement row : driver.findElements(SEARCH_RESULT_ROWS)) {
            try {
                String text = row.getText().trim();
                if (!text.isEmpty()) {
                    rows.add(text);
                }
            } catch (StaleElementReferenceException ignored) {
                // Skip stale row
            }
        }
        return rows;
    }

    public boolean isPatientPresentInResults(String patientId) {
        for (String id : getSearchResultPatientIds()) {
            if (id.equals(patientId.trim())) {
                return true;
            }
        }
        return false;
    }

    public boolean isEmptySearchResultsDisplayed() {
        return getSearchResultRowCount() == 0 || isElementVisibleNow(TABLE_EMPTY_STATE);
    }

    /** Counts visible "Select" action buttons in the Select Patient results table. */
    public int getVisibleRowSelectButtonCount() {
        int count = 0;
        for (WebElement btn : driver.findElements(By.xpath("//tbody[contains(@class,'ant-table-tbody')]//button[.//span[normalize-space()='Select']]"))) {
            try {
                if (btn.isDisplayed()) {
                    count++;
                }
            } catch (StaleElementReferenceException ignored) {
                // Skip stale element
            }
        }
        return count;
    }

    /** Returns true if any visible toast/alert contains a raw 500, SQL error, or generic failure toast. */
    public boolean isServerErrorFeedbackDisplayed() {
        return isServerErrorText(getVisibleToastTextNow(), getVisibleFormValidationErrors());
    }

    /** Evaluates captured toast and inline errors for raw 500, SQL error, or generic error text. */
    public boolean isServerErrorText(String toastText, List<String> inlineErrors) {
        String combined = ((toastText == null ? "" : toastText) + " "
                + (inlineErrors == null ? "" : String.join(" ", inlineErrors)))
                .toLowerCase(Locale.ROOT);
        return combined.contains("500")
                || combined.contains("internal server error")
                || combined.contains("an error occurred")
                || combined.contains("error occurred")
                || combined.contains("something went wrong")
                || combined.contains("unexpected error")
                || combined.contains("exception")
                || combined.contains("nullpointer")
                || combined.contains("stack trace")
                || combined.contains("status code 500")
                || combined.contains("sql syntax")
                || combined.contains("ora-")
                || combined.contains("jdbc");
    }

    /** Returns true if a browser JS alert/confirm/prompt dialog is currently open (dismisses it if found). */
    public boolean isUnexpectedJsAlertPresent() {
        try {
            driver.switchTo().alert().dismiss();
            return true;
        } catch (org.openqa.selenium.NoAlertPresentException e) {
            return false;
        }
    }

    /**
     * Rapidly double-clicks the Create Copay Submit button without artificial sleeps
     * to test double-submit guards. Returns true if the Submit button immediately
     * entered a disabled or ant-btn-loading state after the first click.
     */
    public boolean rapidDoubleClickSubmit() {
        WebElement submitBtn = waitClickable(SUBMIT_BTN);
        scrollIntoView(submitBtn);
        try {
            submitBtn.click();
        } catch (ElementClickInterceptedException e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", submitBtn);
        }

        boolean disabledOrLoadingAfterFirstClick = false;
        try {
            String cls = submitBtn.getDomAttribute("class");
            boolean hasLoadingClass = cls != null && cls.contains("ant-btn-loading");
            boolean disabled = submitBtn.getDomAttribute("disabled") != null || !submitBtn.isEnabled();
            disabledOrLoadingAfterFirstClick = disabled || hasLoadingClass;
        } catch (StaleElementReferenceException e) {
            // Form already navigated/unmounted immediately after click #1
            return true;
        }

        try {
            submitBtn.click();
        } catch (StaleElementReferenceException
                | org.openqa.selenium.ElementNotInteractableException ignored) {
            // Expected if button locked/loading or form navigated away immediately after click #1
            disabledOrLoadingAfterFirstClick = true;
        }
        return disabledOrLoadingAfterFirstClick;
    }

    /**
     * Waits explicitly for Create Copay post-submit resolution (success notice,
     * navigation away, form reset, or validation/error feedback) after clicking Submit.
     */
    public boolean waitForCreateCopayPostSubmitOutcome(String amountBeforeSubmit) {
        try {
            return Boolean.TRUE.equals(waitExplicit().until(d -> {
                if (isUnexpectedJsAlertPresent()) {
                    return Boolean.FALSE;
                }
                if (!getVisibleFormValidationErrors().isEmpty() || isErrorFeedbackDisplayed()) {
                    return Boolean.FALSE;
                }
                if (isSuccessNoticeDisplayed() || !isCreateCopayPageLoaded()) {
                    return Boolean.TRUE;
                }
                String currentAmount = getAmountPaidValue();
                if (amountBeforeSubmit != null && !amountBeforeSubmit.isEmpty() && currentAmount.isEmpty()) {
                    return Boolean.TRUE;
                }
                return null;
            }));
        } catch (TimeoutException e) {
            return false;
        }
    }

    /** Navigates back via browser history and waits for the resulting page shell to stabilize. */
    public void navigateBackAndWaitForSettle() {
        String urlBeforeBack = driver.getCurrentUrl();
        driver.navigate().back();
        try {
            waitShort(8).until(d -> {
                String current = d.getCurrentUrl();
                boolean urlChanged = urlBeforeBack != null && current != null && !current.equals(urlBeforeBack);
                boolean pageReady = isCreateCopayPageLoaded()
                        || isSelectPatientPageLoaded()
                        || isElementVisibleNow(PATIENT_ID_INPUT);
                return urlChanged && pageReady;
            });
        } catch (TimeoutException ignored) {
            // Stayed on same SPA route or history did not change URL; inspect current DOM state
        }
    }

    /** Returns count of currently visible success notices/toasts. */
    public int getVisibleSuccessNoticeCount() {
        int count = 0;
        for (WebElement el : driver.findElements(SUCCESS_NOTICE)) {
            try {
                if (el.isDisplayed() && !el.getText().trim().isEmpty()) {
                    count++;
                }
            } catch (StaleElementReferenceException ignored) {
                // Skip stale
            }
        }
        return count;
    }

    /** Returns visible labels of all currently rendered Ant Design form items on the page. */
    public List<String> getVisibleFormItemLabels() {
        List<String> labels = new ArrayList<>();
        for (WebElement label : driver.findElements(By.cssSelector(".ant-form-item-label label"))) {
            try {
                if (label.isDisplayed()) {
                    String text = label.getText().trim();
                    if (!text.isEmpty()) {
                        labels.add(text);
                    }
                }
            } catch (StaleElementReferenceException ignored) {
                // Skip stale element
            }
        }
        return labels;
    }

    /** Returns visible input/select/textarea count inside the active form. */
    public int getVisibleFormControlCount() {
        int count = 0;
        for (WebElement el : driver.findElements(By.cssSelector("form input:not([type='hidden']):not([type='radio']):not([type='checkbox']), form textarea, form .ant-select-selector"))) {
            try {
                if (el.isDisplayed()) {
                    count++;
                }
            } catch (StaleElementReferenceException ignored) {
                // Skip stale element
            }
        }
        return count;
    }

    /** Checks whether the page has horizontal layout overflow beyond a small tolerance. */
    public boolean hasHorizontalOverflow() {
        Object result = ((JavascriptExecutor) driver).executeScript(
                "return document.documentElement.scrollWidth > (document.documentElement.clientWidth + 24);");
        return Boolean.TRUE.equals(result);
    }

    /**
     * Waits briefly for Patient Demographics form labels/controls to change after
     * toggling Coverage (e.g., Self -> Insured -> Discount Card -> Self).
     */
    public boolean waitForFormLabelsChangeFrom(List<String> previousLabels, int timeoutSeconds) {
        try {
            return Boolean.TRUE.equals(waitShort(timeoutSeconds).until(d -> {
                List<String> current = getVisibleFormItemLabels();
                return !current.equals(previousLabels);
            }));
        } catch (TimeoutException e) {
            return false;
        }
    }

    /**
     * Clicks the Select button for the row matching {@code data-row-key="<patientId>"}
     * (e.g., {@code "1000350462"}) and waits for the Create Copay screen to load.
     */
    public void selectPatientById(String patientId) {
        By selectBtn = By.xpath(String.format(ROW_SELECT_BTN_BY_PATIENT_ID_XPATH, patientId.trim()));
        safeClick(selectBtn);
        waitForCreateCopayPageReady();
    }

    /** Selects the first patient row in the Search Results table and returns its Patient ID. */
    public String selectFirstPatientFromResults() {
        List<String> patientIds = waitExplicit().until(d -> {
            List<String> ids = getSearchResultPatientIds();
            return ids.isEmpty() ? null : ids;
        });
        String firstPatientId = patientIds.get(0);
        selectPatientById(firstPatientId);
        return firstPatientId;
    }

    // ==================== Create Copay: Header & Read-Only Field Verification ====================

    public void clickGoBack() {
        safeClick(GO_BACK_BTN);
    }

    public void clickGoBackAndWaitForSelectPatient() {
        clickGoBack();
        waitForSelectPatientPageReady();
    }

    public List<WebElement> getReadOnlyPatientInfoInputs() {
        waitVisible(CREATE_COPAY_SECTION);
        return driver.findElements(READONLY_PATIENT_INFO_INPUTS);
    }

    public List<String> getReadOnlyPatientInfoValues() {
        List<String> values = new ArrayList<>();
        for (WebElement input : getReadOnlyPatientInfoInputs()) {
            try {
                String val = input.getDomProperty("value");
                values.add(val == null ? "" : val.trim());
            } catch (StaleElementReferenceException ignored) {
                // Skip stale input
            }
        }
        return values;
    }

    /**
     * Verifies that the Patient Id, Patient Name, and D/O/B disabled inputs
     * inside {@code .create-copay-section} are present and read-only/disabled.
     */
    public boolean arePatientInfoFieldsReadOnly() {
        List<WebElement> inputs = getReadOnlyPatientInfoInputs();
        if (inputs.size() < 3) {
            return false;
        }
        for (int i = 0; i < 3; i++) {
            if (!isFieldReadOnlyOrDisabled(inputs.get(i))) {
                return false;
            }
        }
        return true;
    }

    /**
     * Reads a Create Copay section input value by label text (e.g., "Patient Id",
     * "Patient Name", "D/O/B").
     */
    public String getCreateCopayFieldValueByLabel(String labelText) {
        By locator = By.xpath(String.format(CREATE_COPAY_FIELD_BY_LABEL_XPATH, labelText));
        return getInputValue(locator);
    }

    public boolean isCopayAmountReadOnly() {
        return isFieldReadOnlyOrDisabled(waitVisible(COPAY_AMOUNT_INPUT));
    }

    public String getCopayAmountValue() {
        return getInputValue(COPAY_AMOUNT_INPUT);
    }

    public String getAmountPaidMaxLength() {
        return getInputMaxLength(AMOUNT_PAID_INPUT);
    }

    public String getFileRefNoMaxLength() {
        return getInputMaxLength(FILE_REF_NO_INPUT);
    }

    public String getRemarksMaxLength() {
        return getInputMaxLength(REMARKS_TEXTAREA);
    }

    // ==================== Create Copay: Form Entry ====================

    public String selectPhysician(String physicianName) {
        return selectAntDropdownOption(PHYSICIAN_SELECTOR, PHYSICIAN_INPUT, physicianName);
    }

    public String selectFirstAvailablePhysician() {
        return selectFirstValidAntOption(PHYSICIAN_SELECTOR);
    }

    public String getSelectedPhysicianText() {
        return getSelectedTextFromSelector(PHYSICIAN_SELECTOR);
    }

    public String selectInsurance(String insuranceName) {
        return selectAntDropdownOption(INSURANCE_SELECTOR, INSURANCE_INPUT, insuranceName);
    }

    public String selectFirstAvailableInsurance() {
        return selectFirstValidAntOption(INSURANCE_SELECTOR);
    }

    public String getSelectedInsuranceText() {
        return getSelectedTextFromSelector(INSURANCE_SELECTOR);
    }

    public String selectLocation(String locationName) {
        return selectAntDropdownOption(LOCATION_SELECTOR, LOCATION_INPUT, locationName);
    }

    public String selectFirstAvailableLocation() {
        return selectFirstValidAntOption(LOCATION_SELECTOR);
    }

    public String getSelectedLocationText() {
        return getSelectedTextFromSelector(LOCATION_SELECTOR);
    }

    public void enterAmountPaid(String amount) {
        clearAndType(AMOUNT_PAID_INPUT, amount);
    }

    /**
     * Enters a raw Amount Paid value (including blank, negative, or non-numeric
     * inputs) and tabs out to trigger Ant Design validation/sanitization.
     */
    public void enterAmountPaidRaw(String rawAmount) {
        WebElement field = waitVisible(AMOUNT_PAID_INPUT);
        scrollIntoView(field);
        try {
            field.click();
        } catch (ElementClickInterceptedException e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", field);
        }
        field.sendKeys(Keys.chord(selectAllModifier(), "a"), Keys.BACK_SPACE);
        if (rawAmount != null && !rawAmount.isEmpty()) {
            field.sendKeys(rawAmount);
        }
        field.sendKeys(Keys.TAB);
    }

    public String getAmountPaidValue() {
        return getInputValue(AMOUNT_PAID_INPUT);
    }

    public void enterServiceDate(String date) {
        enterDatePickerValue(SERVICE_DATE_INPUT, date);
    }

    public String getServiceDateValue() {
        return getInputValue(SERVICE_DATE_INPUT);
    }

    public void enterDepositDate(String date) {
        enterDatePickerValue(DEPOSIT_DATE_INPUT, date);
    }

    public String getDepositDateValue() {
        return getInputValue(DEPOSIT_DATE_INPUT);
    }

    public void enterPaymentDate(String date) {
        enterDatePickerValue(PAYMENT_DATE_INPUT, date);
    }

    public String getPaymentDateValue() {
        return getInputValue(PAYMENT_DATE_INPUT);
    }

    /**
     * Selects a Payment Type radio option by code ({@code "C"}, {@code "O"},
     * {@code "B"}) or label ({@code "Copay"}, {@code "Other Payment"},
     * {@code "Copay & Other Payment"}).
     */
    public void selectPaymentType(String typeCodeOrLabel) {
        String code = normalizePaymentTypeCode(typeCodeOrLabel);
        safeClick(By.xpath(String.format(PAYMENT_TYPE_LABEL_XPATH, code)));
    }

    public String getSelectedPaymentTypeValue() {
        for (String code : new String[] { "C", "O", "B" }) {
            List<WebElement> radios = driver.findElements(By.cssSelector(String.format(PAYMENT_TYPE_INPUT_CSS, code)));
            if (!radios.isEmpty() && radios.get(0).isSelected()) {
                return code;
            }
        }
        return "";
    }

    private String normalizePaymentTypeCode(String typeCodeOrLabel) {
        if (typeCodeOrLabel == null) {
            throw new IllegalArgumentException("Payment type cannot be null.");
        }
        String normalized = typeCodeOrLabel.trim().toLowerCase(Locale.ROOT);
        if ("c".equals(normalized) || "copay".equals(normalized)) {
            return "C";
        }
        if ("o".equals(normalized) || "other payment".equals(normalized)) {
            return "O";
        }
        if ("b".equals(normalized) || "copay & other payment".equals(normalized) || "both".equals(normalized)) {
            return "B";
        }
        return typeCodeOrLabel.trim().toUpperCase(Locale.ROOT);
    }

    /**
     * Selects a Mode Of Payment radio option ({@code "Cash"}, {@code "Check"},
     * or {@code "Credit Card"}).
     */
    public void selectModeOfPayment(String mode) {
        String normalizedMode = normalizePaymentMode(mode);
        safeClick(By.xpath(String.format(PAYMENT_MODE_LABEL_XPATH, normalizedMode)));
    }

    public String getSelectedModeOfPaymentValue() {
        for (String mode : new String[] { "Cash", "Check", "Credit Card" }) {
            List<WebElement> radios = driver.findElements(By.cssSelector(String.format(PAYMENT_MODE_INPUT_CSS, mode)));
            if (!radios.isEmpty() && radios.get(0).isSelected()) {
                return mode;
            }
        }
        return "";
    }

    private String normalizePaymentMode(String mode) {
        if (mode == null) {
            throw new IllegalArgumentException("Mode of payment cannot be null.");
        }
        String lower = mode.trim().toLowerCase(Locale.ROOT);
        if ("cash".equals(lower)) {
            return "Cash";
        }
        if ("check".equals(lower) || "cheque".equals(lower)) {
            return "Check";
        }
        if ("credit card".equals(lower)) {
            return "Credit Card";
        }
        return mode.trim();
    }

    /**
     * Populates the conditional Check payment fields ({@code Check No},
     * {@code Check Date}, and {@code Bank Issued}) that appear when Mode Of
     * Payment is {@code Check}. If {@code checkDate} is null/blank, reuses the
     * active DatePicker format from {@code Date of Payment} / {@code Service Date}.
     */
    public void enterCheckPaymentDetails(String checkNo, String checkDate, String bankIssued) {
        waitVisible(CHECK_NO_INPUT);
        clearAndType(CHECK_NO_INPUT, checkNo);

        String resolvedDate = (checkDate != null && !checkDate.trim().isEmpty())
                ? checkDate.trim()
                : resolveDefaultCheckDate();
        enterDatePickerValue(CHECK_DATE_INPUT, resolvedDate);

        List<WebElement> bankItems = driver.findElements(BANK_ISSUED_FORM_ITEM);
        if (!bankItems.isEmpty()) {
            List<WebElement> bankSelectors = bankItems.get(0).findElements(By.cssSelector(".ant-select-selector"));
            if (!bankSelectors.isEmpty()) {
                selectFirstValidAntOption(By.xpath(
                        "//label[contains(normalize-space(),'Bank Issued')]/ancestor::div[contains(concat(' ', normalize-space(@class), ' '), ' ant-form-item ')][1]//div[contains(@class,'ant-select-selector')]"));
                return;
            }
        }
        clearAndType(BANK_ISSUED_INPUT, bankIssued);
    }

    private String resolveDefaultCheckDate() {
        String existing = getPaymentDateValue();
        if (existing.isEmpty()) {
            existing = getServiceDateValue();
        }
        if (existing.isEmpty()) {
            existing = getDepositDateValue();
        }
        if (!existing.isEmpty()) {
            return existing;
        }
        return LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
    }

    public String getCheckNoValue() {
        return isElementVisibleNow(CHECK_NO_INPUT) ? getInputValue(CHECK_NO_INPUT) : "";
    }

    public String getBankIssuedValue() {
        return isElementVisibleNow(BANK_ISSUED_INPUT) ? getInputValue(BANK_ISSUED_INPUT) : "";
    }

    public boolean areCheckPaymentFieldsVisible() {
        return isElementVisibleNow(CHECK_NO_INPUT)
                || isElementVisibleNow(CHECK_DATE_INPUT)
                || isElementVisibleNow(BANK_ISSUED_INPUT);
    }

    public boolean waitForCheckPaymentFieldsVisible() {
        try {
            return Boolean.TRUE.equals(waitShort(6).until(d ->
                    isElementVisibleNow(CHECK_NO_INPUT)
                            && isElementVisibleNow(CHECK_DATE_INPUT)
                            && isElementVisibleNow(BANK_ISSUED_INPUT)));
        } catch (TimeoutException e) {
            return false;
        }
    }

    public boolean waitForCheckPaymentFieldsHidden() {
        try {
            return Boolean.TRUE.equals(waitShort(6).until(d -> !areCheckPaymentFieldsVisible()));
        } catch (TimeoutException e) {
            return !areCheckPaymentFieldsVisible();
        }
    }

    public boolean isResetButtonPresentOnCreateCopay() {
        return isElementVisibleNow(RESET_BTN);
    }

    public void clickResetOnCreateCopay() {
        safeClick(RESET_BTN);
    }

    public void enterFileRefNo(String fileRefNo) {
        clearAndType(FILE_REF_NO_INPUT, fileRefNo);
    }

    public String getFileRefNoValue() {
        return getInputValue(FILE_REF_NO_INPUT);
    }

    public void enterRemarks(String remarks) {
        clearAndType(REMARKS_TEXTAREA, remarks);
    }

    public String getRemarksValue() {
        return getInputValue(REMARKS_TEXTAREA);
    }

    /**
     * Reusable helper to populate Create Copay fields. Any {@code null} or blank
     * argument is skipped so both complete and selective-optional-field flows
     * can share this method.
     */
    public void enterCopayDetails(
            String physician,
            String insurance,
            String location,
            String amountPaid,
            String serviceDate,
            String depositDate,
            String paymentDate,
            String paymentType,
            String modeOfPayment,
            String fileRefNo,
            String remarks) {

        if (physician != null && !physician.trim().isEmpty()) {
            selectPhysician(physician);
        }
        if (insurance != null && !insurance.trim().isEmpty()) {
            selectInsurance(insurance);
        }
        if (location != null && !location.trim().isEmpty()) {
            selectLocation(location);
        }
        if (amountPaid != null && !amountPaid.trim().isEmpty()) {
            enterAmountPaid(amountPaid);
        }
        if (serviceDate != null && !serviceDate.trim().isEmpty()) {
            enterServiceDate(serviceDate);
        }
        if (depositDate != null && !depositDate.trim().isEmpty()) {
            enterDepositDate(depositDate);
        }
        if (paymentDate != null && !paymentDate.trim().isEmpty()) {
            enterPaymentDate(paymentDate);
        }
        if (paymentType != null && !paymentType.trim().isEmpty()) {
            selectPaymentType(paymentType);
        }
        if (modeOfPayment != null && !modeOfPayment.trim().isEmpty()) {
            selectModeOfPayment(modeOfPayment);
        }
        if (fileRefNo != null && !fileRefNo.trim().isEmpty()) {
            enterFileRefNo(fileRefNo);
        }
        if (remarks != null && !remarks.trim().isEmpty()) {
            enterRemarks(remarks);
        }
    }

    // ==================== Create Copay: Submit, Cancel & Validation ====================

    public void clickSubmit() {
        safeClick(SUBMIT_BTN);
    }

    /**
     * Submits the Create Copay form and waits explicitly for a success notice,
     * navigation away from the Create Copay form, or form reset without errors.
     */
    public boolean submitCopayAndWaitForSuccess() {
        String amountBeforeSubmit = getAmountPaidValue();
        safeClick(SUBMIT_BTN);

        try {
            return Boolean.TRUE.equals(waitExplicit().until(d -> {
                if (!getVisibleFormValidationErrors().isEmpty() || isErrorFeedbackDisplayed()) {
                    return Boolean.FALSE;
                }
                if (isSuccessNoticeDisplayed()) {
                    return Boolean.TRUE;
                }
                if (!isCreateCopayPageLoaded()) {
                    return Boolean.TRUE;
                }
                String currentAmount = getAmountPaidValue();
                if (!amountBeforeSubmit.isEmpty() && currentAmount.isEmpty()) {
                    return Boolean.TRUE;
                }
                return null;
            }));
        } catch (TimeoutException e) {
            return false;
        }
    }

    /**
     * Waits explicitly for Create Copay submission to be blocked by inline
     * validation errors or an error/warning notice while staying on Create Copay.
     */
    public boolean waitForCreateCopayRejection() {
        try {
            return Boolean.TRUE.equals(waitShort(10).until(d -> {
                if (!getVisibleFormValidationErrors().isEmpty() || isErrorFeedbackDisplayed()) {
                    return Boolean.TRUE;
                }
                if (isSuccessNoticeDisplayed() || !isCreateCopayPageLoaded()) {
                    return Boolean.FALSE;
                }
                return null;
            }));
        } catch (TimeoutException e) {
            return isCreateCopayPageLoaded();
        }
    }

    public boolean isErrorFeedbackDisplayed() {
        if (isErrorNoticeDisplayed()) {
            return true;
        }
        String toast = getVisibleToastTextNow().toLowerCase(Locale.ROOT);
        return !toast.isEmpty() && (toast.contains("invalid")
                || toast.contains("error")
                || toast.contains("fail")
                || toast.contains("required")
                || toast.contains("negative")
                || toast.contains("greater")
                || toast.contains("positive")
                || toast.contains("amount")
                || toast.contains("duplicate")
                || toast.contains("already")
                || toast.contains("exist")
                || toast.contains("zero")
                || toast.contains("decimal")
                || toast.contains("cannot"));
    }

    /**
     * Waits explicitly for Patient Demographics submission to be rejected via
     * inline validation errors or an error/warning toast while remaining on
     * Patient Demographics.
     */
    public boolean waitForPatientDemographicsRejection() {
        try {
            return Boolean.TRUE.equals(waitShort(12).until(d -> {
                if (!getVisibleFormValidationErrors().isEmpty() || isErrorFeedbackDisplayed()) {
                    return Boolean.TRUE;
                }
                if (isSuccessNoticeDisplayed() || !isPatientDemographicsPageLoaded()) {
                    return Boolean.FALSE;
                }
                return null;
            }));
        } catch (TimeoutException e) {
            return isPatientDemographicsPageLoaded()
                    && (!getVisibleFormValidationErrors().isEmpty() || isErrorFeedbackDisplayed());
        }
    }

    public void clickCancel() {
        safeClick(CANCEL_BTN);
    }

    public void clickCancelAndWaitForSelectPatient() {
        clickCancel();
        waitForSelectPatientPageReady();
    }

    public List<String> waitForAndGetFormValidationErrors() {
        return waitExplicit().until(d -> {
            List<String> errors = getVisibleFormValidationErrors();
            return errors.isEmpty() ? null : errors;
        });
    }

    public List<String> getVisibleFormValidationErrors() {
        List<String> errors = new ArrayList<>();
        for (WebElement el : driver.findElements(FORM_VALIDATION_ERRORS)) {
            try {
                if (el.isDisplayed()) {
                    String text = el.getText().trim();
                    if (!text.isEmpty()) {
                        errors.add(text);
                    }
                }
            } catch (StaleElementReferenceException ignored) {
                // Element removed as validation cleared
            }
        }
        return errors;
    }

    public boolean waitForFormValidationErrorsToClear() {
        try {
            return waitExplicit().until(d -> getVisibleFormValidationErrors().isEmpty());
        } catch (TimeoutException e) {
            return false;
        }
    }

    public String getLatestToastMessage() {
        try {
            WebElement toast = waitShort(5).until(ExpectedConditions.visibilityOfElementLocated(TOAST_MESSAGE));
            return toast.getText().trim();
        } catch (TimeoutException e) {
            return "";
        }
    }

    public String getVisibleToastTextNow() {
        StringBuilder sb = new StringBuilder();
        for (WebElement el : driver.findElements(TOAST_MESSAGE)) {
            try {
                if (el.isDisplayed()) {
                    String text = el.getText().trim();
                    if (!text.isEmpty()) {
                        if (sb.length() > 0) {
                            sb.append(" | ");
                        }
                        sb.append(text);
                    }
                }
            } catch (StaleElementReferenceException ignored) {
                // Skip stale toast
            }
        }
        return sb.toString();
    }

    public boolean isSuccessNoticeDisplayed() {
        return isElementVisibleNow(SUCCESS_NOTICE);
    }

    public boolean isErrorNoticeDisplayed() {
        return isElementVisibleNow(ERROR_NOTICE);
    }

    // ==================== 3. Patient Demographics ("New patient" Branch) ====================

    public void clickNewPatientAndWaitForDemographics() {
        clickNewPatient();
        waitForPatientDemographicsPageReady();
    }

    public void waitForPatientDemographicsPageReady() {
        waitVisible(DEMO_ACTION_BAR);
        waitVisible(DEMO_FIRST_NAME_INPUT);
        waitVisible(DEMO_SUBMIT_BTN);
    }

    public boolean isPatientDemographicsPageLoaded() {
        return isElementVisibleNow(DEMO_ACTION_BAR)
                && isElementVisibleNow(DEMO_FIRST_NAME_INPUT)
                && isElementVisibleNow(DEMO_SUBMIT_BTN);
    }

    // ---- Defaults & Read-Only Getters ----

    public String getDemoPrefixValue() {
        return getSelectedTextFromSelector(DEMO_PREFIX_SELECTOR);
    }

    public String getDemoSuffixValue() {
        return getSelectedTextFromSelector(DEMO_SUFFIX_SELECTOR);
    }

    public String getDemoSexValue() {
        return getSelectedTextFromSelector(DEMO_SEX_SELECTOR);
    }

    public String getDemoCountryValue() {
        return getSelectedTextFromSelector(DEMO_COUNTRY_SELECTOR);
    }

    public String getDemoCellPrefixValue() {
        if (isElementVisibleNow(DEMO_CELL_PREFIX_SELECTOR)) {
            return getSelectedTextFromSelector(DEMO_CELL_PREFIX_SELECTOR);
        }
        return getInputValue(DEMO_CELL_PREFIX_INPUT);
    }

    public boolean isDemoAgeDisabled() {
        return isFieldReadOnlyOrDisabled(waitVisible(DEMO_AGE_INPUT));
    }

    public String getDemoPracticeValue() {
        WebElement el = waitForDemoPracticeElement();
        String tag = el.getTagName();
        if ("input".equalsIgnoreCase(tag) || "textarea".equalsIgnoreCase(tag)) {
            String val = el.getDomProperty("value");
            return val == null ? "" : val.trim();
        }
        return el.getText().trim();
    }

    public boolean isDemoPracticeReadOnly() {
        WebElement el = waitForDemoPracticeElement();
        String tag = el.getTagName();
        if ("input".equalsIgnoreCase(tag) || "textarea".equalsIgnoreCase(tag)) {
            return isFieldReadOnlyOrDisabled(el);
        }
        // Non-input static/read-only container (e.g., span/div displaying Practice name)
        return el.isDisplayed() && !el.getText().trim().isEmpty();
    }

    private WebElement waitForDemoPracticeElement() {
        return waitExplicit().until(d -> {
            WebElement found = findFirstVisible(DEMO_PRACTICE_READONLY_INPUT);
            if (found != null) {
                return found;
            }
            // Fallback: read-only text container inside Practice ant-form-item or preceding #locationId
            List<WebElement> containers = d.findElements(By.xpath(
                    "//label[contains(normalize-space(),'Practice')]/ancestor::div[contains(concat(' ', normalize-space(@class), ' '), ' ant-form-item ')][1]//div[contains(@class,'ant-form-item-control-input-content')]"
                    + " | //*[self::div or self::span][contains(normalize-space(),'NEW VALUE HOSPITAL') and not(.//*[contains(normalize-space(),'NEW VALUE HOSPITAL')])]"));
            for (WebElement c : containers) {
                try {
                    if (c.isDisplayed()) {
                        return c;
                    }
                } catch (StaleElementReferenceException ignored) {
                    // Continue scanning
                }
            }
            return null;
        });
    }

    public boolean isDemoWhatsAppOptionSelected(String yesOrNo) {
        By locator = By.xpath(String.format(DEMO_WHATSAPP_INPUT_XPATH, yesOrNo.trim(), yesOrNo.trim()));
        WebElement radio = waitExplicit().until(ExpectedConditions.presenceOfElementLocated(locator));
        return radio.isSelected();
    }

    public void selectDemoWhatsAppOption(String yesOrNo) {
        By label = By.xpath(String.format(DEMO_WHATSAPP_LABEL_XPATH, yesOrNo.trim(), yesOrNo.trim()));
        safeClick(label);
    }

    /**
     * Checks whether the Coverage radio option above {@code .modern-action-bar}
     * is selected (accepts {@code "Self"}/{@code "2"}, {@code "Insured"}/{@code "1"},
     * or {@code "Discount Card"}/{@code "3"}).
     */
    public boolean isDemoCoverageSelected(String coverageLabelOrValue) {
        String[] pair = resolveCoverageValueAndLabel(coverageLabelOrValue);
        By locator = By.xpath(String.format(DEMO_COVERAGE_INPUT_XPATH, pair[0], pair[1]));
        WebElement radio = waitExplicit().until(ExpectedConditions.presenceOfElementLocated(locator));
        return radio.isSelected();
    }

    public void selectDemoCoverage(String coverageLabelOrValue) {
        String[] pair = resolveCoverageValueAndLabel(coverageLabelOrValue);
        By label = By.xpath(String.format(DEMO_COVERAGE_LABEL_XPATH, pair[0], pair[1]));
        safeClick(label);
    }

    private String[] resolveCoverageValueAndLabel(String coverageLabelOrValue) {
        String normalized = coverageLabelOrValue == null ? "" : coverageLabelOrValue.trim().toLowerCase(Locale.ROOT);
        if ("2".equals(normalized) || "self".equals(normalized)) {
            return new String[] { "2", "Self" };
        }
        if ("1".equals(normalized) || "insured".equals(normalized)) {
            return new String[] { "1", "Insured" };
        }
        if ("3".equals(normalized) || "discount card".equals(normalized)) {
            return new String[] { "3", "Discount Card" };
        }
        return new String[] { coverageLabelOrValue.trim(), coverageLabelOrValue.trim() };
    }

    // ---- Demographics Form Input Actions ----

    public String selectDemoPrefix(String prefix) {
        return selectAntDropdownOption(DEMO_PREFIX_SELECTOR, DEMO_PREFIX_INPUT, prefix);
    }

    public void enterDemoFirstName(String firstName) {
        clearAndType(DEMO_FIRST_NAME_INPUT, firstName);
    }

    public String getDemoFirstNameValue() {
        return getInputValue(DEMO_FIRST_NAME_INPUT);
    }

    public void enterDemoMiddleName(String middleName) {
        clearAndType(DEMO_MIDDLE_NAME_INPUT, middleName);
    }

    public void enterDemoLastName(String lastName) {
        clearAndType(DEMO_LAST_NAME_INPUT, lastName);
    }

    public String getDemoLastNameValue() {
        return getInputValue(DEMO_LAST_NAME_INPUT);
    }

    public String selectDemoSuffix(String suffix) {
        return selectAntDropdownOption(DEMO_SUFFIX_SELECTOR, DEMO_SUFFIX_INPUT, suffix);
    }

    public void enterDemoNationalId(String nationalId) {
        clearAndType(DEMO_SSN_INPUT, nationalId);
    }

    public void enterDemoDob(String dob) {
        enterDatePickerValue(DEMO_DOB_INPUT, dob);
    }

    public String selectDemoMaritalStatus(String maritalStatus) {
        return selectAntDropdownOption(DEMO_MARITAL_STATUS_SELECTOR, DEMO_MARITAL_STATUS_INPUT, maritalStatus);
    }

    public String selectDemoSex(String sex) {
        return selectAntDropdownOption(DEMO_SEX_SELECTOR, DEMO_SEX_INPUT, sex);
    }

    public void enterDemoAddress1(String address1) {
        clearAndType(DEMO_ADDRESS1_INPUT, address1);
    }

    public String getDemoAddress1Value() {
        return getInputValue(DEMO_ADDRESS1_INPUT);
    }

    public void enterDemoAddress2(String address2) {
        clearAndType(DEMO_ADDRESS2_INPUT, address2);
    }

    public void enterDemoCity(String city) {
        clearAndType(DEMO_CITY_INPUT, city);
    }

    public String selectDemoState(String state) {
        return selectAntDropdownOption(DEMO_STATE_SELECTOR, DEMO_STATE_INPUT, state);
    }

    public String selectDemoCountry(String country) {
        return selectAntDropdownOption(DEMO_COUNTRY_SELECTOR, DEMO_COUNTRY_INPUT, country);
    }

    public void enterDemoZip(String zip) {
        clearAndType(DEMO_ZIP_INPUT, zip);
    }

    public void enterDemoCellPhone(String cellPhone) {
        clearAndType(DEMO_CELL_PHONE_INPUT, cellPhone);
    }

    public void enterDemoDayPhone(String dayPhone) {
        clearAndType(DEMO_DAY_PHONE_INPUT, dayPhone);
    }

    public void enterDemoExt(String ext) {
        clearAndType(DEMO_EXT_INPUT, ext);
    }

    public void enterDemoEvePhone(String evePhone) {
        clearAndType(DEMO_EVE_PHONE_INPUT, evePhone);
    }

    public void enterDemoFileRefNo(String fileRefNo) {
        clearAndType(DEMO_FILE_REF_NO_INPUT, fileRefNo);
    }

    public void enterDemoEmail(String email) {
        clearAndType(DEMO_EMAIL_INPUT, email);
    }

    public String selectDemoPreferredComm(String prefComm) {
        return selectAntDropdownOption(DEMO_PREF_COMM_SELECTOR, DEMO_PREF_COMM_INPUT, prefComm);
    }

    public void enterDemoUsername(String username) {
        clearAndType(DEMO_USERNAME_INPUT, username);
    }

    public void enterDemoPassword(String password) {
        clearAndType(DEMO_PASSWORD_INPUT, password);
    }

    public void enterDemoSpecialInstructions(String instructions) {
        clearAndType(DEMO_SPECIAL_INSTRUCTIONS_INPUT, instructions);
    }

    // ---- Practice & Provider Cascade (#locationId -> #physicianId) ----

    public String selectDemoLocation(String locationName) {
        return selectAntDropdownOption(DEMO_LOCATION_SELECTOR, DEMO_LOCATION_INPUT, locationName);
    }

    public String selectDemoFirstAvailableLocation() {
        return selectFirstValidAntOption(DEMO_LOCATION_SELECTOR);
    }

    public boolean isDemoPhysicianDropdownDisabled() {
        WebElement container = waitVisible(DEMO_PHYSICIAN_SELECT_CONTAINER);
        String classes = container.getDomAttribute("class");
        boolean containerDisabled = classes != null && classes.contains("ant-select-disabled");
        List<WebElement> inputs = driver.findElements(DEMO_PHYSICIAN_INPUT);
        boolean inputDisabled = !inputs.isEmpty()
                && (inputs.get(0).getDomAttribute("disabled") != null || !inputs.get(0).isEnabled());
        return containerDisabled || inputDisabled;
    }

    public boolean waitForDemoPhysicianDropdownEnabled() {
        try {
            return Boolean.TRUE.equals(waitExplicit().until(d -> !isDemoPhysicianDropdownDisabled()));
        } catch (TimeoutException e) {
            return false;
        }
    }

    /**
     * Selects the first available Location ({@code #locationId}), explicitly waits
     * for Physician ({@code #physicianId}) to become enabled, and dynamically
     * selects the first available option from
     * {@code .ant-select-dropdown:not(.ant-select-dropdown-hidden) .ant-select-item-option}.
     */
    public String selectDemoLocationAndFirstAvailablePhysician() {
        selectDemoFirstAvailableLocation();
        boolean enabled = waitForDemoPhysicianDropdownEnabled();
        if (!enabled) {
            throw new IllegalStateException("Physician dropdown (#physicianId) remained disabled after selecting Location.");
        }
        return selectFirstValidAntOption(DEMO_PHYSICIAN_SELECTOR);
    }

    // ---- Action Bar Buttons & Submission Outcomes ----

    public void clickDemoCancel() {
        safeClick(DEMO_CANCEL_BTN);
    }

    public void clickDemoClear() {
        safeClick(DEMO_CLEAR_BTN);
    }

    public void clickDemoSubmit() {
        safeClick(DEMO_SUBMIT_BTN);
    }

    /**
     * Submits Patient Demographics and waits explicitly for a success notice/banner
     * or navigation away from Patient Demographics without inline validation errors.
     */
    public boolean submitPatientDemographicsAndWaitForSuccess() {
        safeClick(DEMO_SUBMIT_BTN);
        try {
            return Boolean.TRUE.equals(waitExplicit().until(d -> {
                if (!getVisibleFormValidationErrors().isEmpty() || isErrorFeedbackDisplayed()) {
                    return Boolean.FALSE;
                }
                if (isSuccessNoticeDisplayed()) {
                    return Boolean.TRUE;
                }
                if (!isPatientDemographicsPageLoaded()) {
                    return Boolean.TRUE;
                }
                return null;
            }));
        } catch (TimeoutException e) {
            return false;
        }
    }

    /**
     * Extracts any visible success alert / toast text (useful for parsing a
     * newly generated Patient ID if shown after registration).
     */
    public String getVisibleSuccessTextNow() {
        StringBuilder sb = new StringBuilder();
        for (WebElement el : driver.findElements(SUCCESS_NOTICE)) {
            try {
                if (el.isDisplayed()) {
                    String text = el.getText().trim();
                    if (!text.isEmpty()) {
                        if (sb.length() > 0) {
                            sb.append(" | ");
                        }
                        sb.append(text);
                    }
                }
            } catch (StaleElementReferenceException ignored) {
                // Skip stale element
            }
        }
        return sb.toString();
    }
}
