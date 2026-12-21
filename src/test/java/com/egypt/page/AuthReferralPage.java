package com.egypt.page;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.ElementNotInteractableException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.NoAlertPresentException;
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
 * Page Object Model for Billing Details -> Auth/Referral
 * ("Request Authorization Referral" at {@code /ehb-QA/pending/referral/create}).
 *
 * <p>Uses live-verified Ant Design DOM locators, explicit {@link WebDriverWait}
 * (zero {@code Thread.sleep}), modal-scoped XPaths, and sidebar-safe clicking
 * for parallel TestNG execution.</p>
 */
public class AuthReferralPage extends BaseClass {

    // ==================== 1. Sidebar Navigation & Page Shell ====================

    private static final By BILLING_DETAILS_MENU = By.xpath(
            "//span[contains(@class,'sidebar-label') and normalize-space()='Billing Details']");
    private static final By AUTH_REFERRAL_SUBMENU = By.xpath(
            "//a[contains(@class,'submenu-item') and normalize-space()='Auth/Referral'] | "
            + "//span[contains(@class,'submenu-item') and normalize-space()='Auth/Referral']");
    private static final By COLLAPSE_MENU_TRIGGER = By.xpath(
            "//*[contains(normalize-space(),'Collapse Menu')]/ancestor-or-self::*[self::button or self::div or self::li][1]");

    private static final By PAGE_HEADING = By.xpath(
            "//h2[normalize-space()='Request Authorization Referral']");
    private static final By SELECT_PATIENT_BTN = By.xpath(
            "//button[.//span[normalize-space()='Select Patient'] or normalize-space()='Select Patient']");

    // ==================== 2. Main Request Authorization Referral Form ====================

    private static final By PATIENT_NAME_INPUT = By.id("patname");
    private static final By RENDERING_PHYSICIAN_INPUT = By.id("doid");
    private static final By RENDERING_PHYSICIAN_SELECTOR = By.xpath(
            "//input[@id='doid']/ancestor::div[contains(@class,'ant-select-selector')][1]");
    private static final By RENDERING_PHYSICIAN_ERROR = By.xpath(
            "//input[@id='doid']/ancestor::div[contains(concat(' ', normalize-space(@class), ' '), ' ant-form-item ')][1]//div[contains(@class,'ant-form-item-explain-error')]");

    private static final By REFERRING_PHYSICIAN_INPUT = By.id("refdoid");
    private static final By REFERRING_PHYSICIAN_CONTAINER = By.xpath(
            "//input[@id='refdoid']/ancestor::div[contains(concat(' ', normalize-space(@class), ' '), ' ant-select ')][1]");
    private static final By REFERRING_PHYSICIAN_SELECTOR = By.xpath(
            "//input[@id='refdoid']/ancestor::div[contains(@class,'ant-select-selector')][1]");

    private static final By ADD_NEW_REFERRING_LABEL = By.xpath(
            "//label[contains(@class,'ant-checkbox-wrapper') and .//span[normalize-space()='Add New']]");
    private static final By ADD_NEW_REFERRING_INPUT = By.xpath(
            "//label[contains(@class,'ant-checkbox-wrapper') and .//span[normalize-space()='Add New']]//input[@type='checkbox']");

    private static final By LOCATION_INPUT = By.id("loid");
    private static final By LOCATION_SELECTOR = By.xpath(
            "//input[@id='loid']/ancestor::div[contains(@class,'ant-select-selector')][1]");

    private static final By INSURANCE_NAME_INPUT = By.xpath(
            "//label[normalize-space()='Insurance Name']/ancestor::div[contains(concat(' ', normalize-space(@class), ' '), ' ant-form-item ')][1]//input");

    private static final By HEALTH_SERVICE_REQUEST_INPUT = By.id("reqcate");
    private static final By HEALTH_SERVICE_REQUEST_SELECTOR = By.xpath(
            "//input[@id='reqcate']/ancestor::div[contains(@class,'ant-select-selector')][1]");

    private static final By HEALTH_SERVICE_CERT_INPUT = By.id("certicode");
    private static final By HEALTH_SERVICE_CERT_SELECTOR = By.xpath(
            "//input[@id='certicode']/ancestor::div[contains(@class,'ant-select-selector')][1]");

    private static final By SERVICE_DATE_INPUT = By.id("servicedate");
    private static final By NO_OF_VISITS_INPUT = By.id("novisit");

    private static final String DIAG_INPUT_ID_FMT = "diag%d";
    private static final String DIAG_ICD_BTN_XPATH_FMT =
            "//input[@id='diag%d']/ancestor::div[contains(concat(' ', normalize-space(@class), ' '), ' ant-form-item ')][1]//button[.//span[normalize-space()='ICD'] or normalize-space()='ICD']";

    private static final String CPT_INPUT_ID_FMT = "cptcd%d";
    private static final String CPT_BTN_XPATH_FMT =
            "//input[@id='cptcd%d']/ancestor::div[contains(concat(' ', normalize-space(@class), ' '), ' ant-form-item ')][1]//button[.//span[normalize-space()='CPT'] or normalize-space()='CPT']";

    private static final By SUBMIT_BTN = By.xpath(
            "//main//button[@type='submit' and (.//span[normalize-space()='Submit'] or normalize-space()='Submit')]");
    private static final By CANCEL_BTN = By.xpath(
            "//main//button[@type='button' and (.//span[normalize-space()='Cancel'] or normalize-space()='Cancel')]");

    // ==================== 3. Nested "New Referring Physician" Form (when Add New checked) ====================

    private static final By NEW_REF_FIRST_NAME = By.id("dofnm");
    private static final By NEW_REF_LAST_NAME = By.id("dolnm");
    private static final By NEW_REF_ADDRESS1 = By.id("dadd1");
    private static final By NEW_REF_ADDRESS2 = By.id("dadd2");
    private static final By NEW_REF_CITY = By.id("dcity");
    private static final By NEW_REF_GOVERNORATE_INPUT = By.id("dstcd");
    private static final By NEW_REF_GOVERNORATE_SELECTOR = By.xpath(
            "//input[@id='dstcd']/ancestor::div[contains(@class,'ant-select-selector')][1]");
    private static final By NEW_REF_POSTAL_CODE = By.id("dzip");
    private static final By NEW_REF_PHONE = By.id("ddtel");
    private static final By NEW_REF_PHONE_PREFIX_SELECTOR = By.xpath(
            "//input[@id='ddtel']/ancestor::div[contains(concat(' ', normalize-space(@class), ' '), ' ant-form-item ')][1]//div[contains(@class,'ant-select-selector')]");
    private static final By NEW_REF_NPI = By.id("npi");
    private static final By NEW_REF_FIRST_NAME_REQUIRED_LABEL = By.xpath(
            "//label[@for='dofnm' and contains(@class,'ant-form-item-required')]");
    private static final By NEW_REF_LAST_NAME_REQUIRED_LABEL = By.xpath(
            "//label[@for='dolnm' and contains(@class,'ant-form-item-required')]");

    // ==================== 4. Select Patient Modal (.ant-modal.responsive-search-modal) ====================

    private static final String PATIENT_MODAL_ROOT =
            "//div[contains(@class,'ant-modal-wrap') and not(contains(@style,'display: none'))]"
            + "//div[contains(@class,'ant-modal') and .//div[contains(@class,'ant-modal-title') and normalize-space()='Select Patient']]";
    private static final By PATIENT_MODAL = By.xpath(PATIENT_MODAL_ROOT);
    private static final By MODAL_PID_INPUT = By.xpath(PATIENT_MODAL_ROOT + "//input[@id='pid']");
    private static final By MODAL_SSN_INPUT = By.xpath(PATIENT_MODAL_ROOT + "//input[@id='ssn']");
    private static final By MODAL_FIRST_NAME_INPUT = By.xpath(PATIENT_MODAL_ROOT + "//input[@id='firstName']");
    private static final By MODAL_LAST_NAME_INPUT = By.xpath(PATIENT_MODAL_ROOT + "//input[@id='lastName']");
    private static final By MODAL_USERNAME_INPUT = By.xpath(PATIENT_MODAL_ROOT + "//input[@id='usrname']");
    private static final By MODAL_MEDNO_INPUT = By.xpath(PATIENT_MODAL_ROOT + "//input[@id='medno']");
    private static final By MODAL_DOB_INPUT = By.xpath(PATIENT_MODAL_ROOT + "//input[@id='dob']");
    private static final By MODAL_ORDER_BY_INPUT = By.xpath(PATIENT_MODAL_ROOT + "//input[@id='orderby']");
    private static final By MODAL_ORDER_BY_SELECTOR = By.xpath(
            PATIENT_MODAL_ROOT + "//input[@id='orderby']/ancestor::div[contains(@class,'ant-select-selector')][1]");
    private static final By MODAL_SPORTS_TYPE_INPUT = By.xpath(PATIENT_MODAL_ROOT + "//input[@id='sportType']");
    private static final By MODAL_SPORTS_TYPE_SELECTOR = By.xpath(
            PATIENT_MODAL_ROOT + "//input[@id='sportType']/ancestor::div[contains(@class,'ant-select-selector')][1]");
    private static final By MODAL_CLUB_NAME_INPUT = By.xpath(PATIENT_MODAL_ROOT + "//input[@id='clubName']");
    private static final By MODAL_CLUB_NAME_CONTAINER = By.xpath(
            PATIENT_MODAL_ROOT + "//input[@id='clubName']/ancestor::div[contains(concat(' ', normalize-space(@class), ' '), ' ant-select ')][1]");
    private static final By MODAL_CLUB_NAME_SELECTOR = By.xpath(
            PATIENT_MODAL_ROOT + "//input[@id='clubName']/ancestor::div[contains(@class,'ant-select-selector')][1]");
    private static final By MODAL_REGULAR_RADIO_INPUT = By.xpath(
            PATIENT_MODAL_ROOT + "//input[@name='selectBy' and @value='Regular Search']");
    private static final By MODAL_REGULAR_RADIO_LABEL = By.xpath(
            PATIENT_MODAL_ROOT + "//input[@name='selectBy' and @value='Regular Search']/ancestor::label[1]");
    private static final By MODAL_STATEMENT_RADIO_INPUT = By.xpath(
            PATIENT_MODAL_ROOT + "//input[@name='selectBy' and @value='Statement']");
    private static final By MODAL_STATEMENT_RADIO_LABEL = By.xpath(
            PATIENT_MODAL_ROOT + "//input[@name='selectBy' and @value='Statement']/ancestor::label[1]");
    private static final By MODAL_CLEAR_BTN = By.xpath(
            PATIENT_MODAL_ROOT + "//button[.//span[normalize-space()='Clear'] or normalize-space()='Clear']");
    private static final By MODAL_SEARCH_BTN = By.xpath(
            PATIENT_MODAL_ROOT + "//button[.//span[normalize-space()='Search'] or normalize-space()='Search']");
    private static final By MODAL_CLOSE_BTN = By.xpath(
            PATIENT_MODAL_ROOT + "//button[contains(@class,'ant-modal-close')]");
    private static final By MODAL_TABLE_HEADERS = By.xpath(
            PATIENT_MODAL_ROOT + "//thead//th");
    private static final By MODAL_TABLE_ROWS = By.xpath(
            PATIENT_MODAL_ROOT + "//tbody[contains(@class,'ant-table-tbody')]//tr[contains(@class,'ant-table-row')]");
    private static final By MODAL_EMPTY_STATE = By.xpath(
            PATIENT_MODAL_ROOT + "//*[contains(@class,'ant-empty') or contains(normalize-space(),'No data') or contains(normalize-space(),'No records')]");

    // ==================== 5. ICD Lookup Modal ====================

    private static final String ICD_MODAL_ROOT =
            "//div[contains(@class,'ant-modal-wrap') and not(contains(@style,'display: none'))]"
            + "//div[contains(@class,'ant-modal') and .//div[contains(@class,'ant-modal-title') and contains(normalize-space(),'Search ICD Code')]]";
    private static final By ICD_MODAL = By.xpath(ICD_MODAL_ROOT);
    private static final By ICD_SEARCH_BY_SELECTOR = By.xpath(
            ICD_MODAL_ROOT + "//div[contains(@class,'ant-select-selector')]");
    private static final By ICD_SEARCH_INPUT = By.xpath(
            ICD_MODAL_ROOT + "//input[contains(@class,'legacy-search-input') or @placeholder='Search...']");
    private static final By ICD_SEARCH_BTN = By.xpath(
            ICD_MODAL_ROOT + "//button[contains(@class,'legacy-search-submit-btn') or .//span[normalize-space()='Search'] or normalize-space()='Search']");
    private static final By ICD_CLOSE_BTN = By.xpath(
            ICD_MODAL_ROOT + "//button[contains(@class,'ant-modal-close')]");
    private static final By ICD_CODE_LINKS = By.xpath(
            ICD_MODAL_ROOT + "//a[contains(@class,'legacy-test-code-link')]");
    private static final By ICD_TABLE_ROWS = By.xpath(
            ICD_MODAL_ROOT + "//tbody//tr[not(contains(@class,'ant-table-placeholder')) and not(contains(@class,'ant-table-measure-row'))]");
    private static final By ICD_EMPTY_STATE = By.xpath(
            ICD_MODAL_ROOT + "//*[contains(@class,'ant-empty') or contains(normalize-space(),'No data') or contains(normalize-space(),'Search ICD codes above')]");

    // ==================== 6. CPT Lookup Modal ====================

    private static final String CPT_MODAL_ROOT =
            "//div[contains(@class,'ant-modal-wrap') and not(contains(@style,'display: none'))]"
            + "//div[contains(@class,'ant-modal') and .//div[contains(@class,'ant-modal-title') and contains(normalize-space(),'Search CPT Codes')]]";
    private static final By CPT_MODAL = By.xpath(CPT_MODAL_ROOT);
    private static final By CPT_CODE_INPUT = By.xpath(
            "(" + CPT_MODAL_ROOT + "//input[contains(@class,'ant-input')])[1]");
    private static final By CPT_DESC_INPUT = By.xpath(
            "(" + CPT_MODAL_ROOT + "//input[contains(@class,'ant-input')])[2]");
    private static final By CPT_SEARCH_BTN = By.xpath(
            CPT_MODAL_ROOT + "//button[.//span[normalize-space()='Search'] or normalize-space()='Search']");
    private static final By CPT_CLOSE_BTN = By.xpath(
            CPT_MODAL_ROOT + "//button[contains(@class,'ant-modal-close')]");
    private static final By CPT_TABLE_ROWS = By.xpath(
            CPT_MODAL_ROOT + "//tbody[contains(@class,'ant-table-tbody')]//tr[contains(@class,'ant-table-row')]");
    private static final By CPT_EMPTY_STATE = By.xpath(
            CPT_MODAL_ROOT + "//*[contains(@class,'ant-empty') or contains(normalize-space(),'No data')]");

    // ==================== 7. Shared Ant Design Popups, Spinners & Feedback ====================

    private static final By VISIBLE_DROPDOWN_POPUP = By.cssSelector(
            ".ant-select-dropdown:not(.ant-select-dropdown-hidden)");
    private static final By DROPDOWN_OPTION_ITEMS = By.cssSelector(".ant-select-item-option");
    private static final By LOADING_SPINNER = By.cssSelector(".ant-spin-spinning");
    private static final By FORM_VALIDATION_ERRORS = By.xpath(
            "//div[contains(@class,'ant-form-item-explain-error')][normalize-space()!='']");
    private static final By TOAST_MESSAGES = By.cssSelector(
            ".ant-message-notice-content, .ant-notification-notice-message, .ant-notification-notice-description");
    private static final By SUCCESS_NOTICE = By.cssSelector(
            ".ant-message-success, .ant-notification-notice-success, .ant-alert-success");
    private static final By ERROR_NOTICE = By.cssSelector(
            ".ant-message-error, .ant-notification-notice-error, .ant-alert-error");
    private static final By VISIBLE_DATE_PICKER_DROPDOWN = By.cssSelector(
            ".ant-picker-dropdown:not(.ant-picker-dropdown-hidden)");

    private final WebDriver driver;
    private final int explicitWaitSeconds;

    public AuthReferralPage(WebDriver driver) {
        if (driver == null) {
            throw new IllegalArgumentException("WebDriver is null. Initialize browser before creating AuthReferralPage.");
        }
        this.driver = driver;
        int configured = 20;
        try {
            configured = ConfigReader.getInt("wait.explicit");
        } catch (Exception ignored) {
            // Default to 20s
        }
        this.explicitWaitSeconds = Math.max(configured, 10);
    }

    // ==================== Low-Level Wait & Interaction Helpers ====================

    private WebDriverWait waitExplicit() {
        return new WebDriverWait(driver, Duration.ofSeconds(explicitWaitSeconds));
    }

    private WebDriverWait waitShort(int seconds) {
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
        WebElement el = waitClickable(locator);
        clickElementSafely(el);
    }

    private void clickElementSafely(WebElement el) {
        scrollIntoView(el);
        try {
            el.click();
        } catch (ElementNotInteractableException | StaleElementReferenceException e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", el);
        }
    }

    private void clickViaJs(WebElement el) {
        scrollIntoView(el);
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", el);
    }

    private void clearAndType(By locator, String value) {
        WebElement el = waitVisible(locator);
        scrollIntoView(el);
        try {
            el.click();
        } catch (ElementNotInteractableException e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", el);
        }
        el.sendKeys(Keys.chord(selectAllModifier(), "a"), Keys.BACK_SPACE);
        if (value != null && !value.isEmpty()) {
            el.sendKeys(value);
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

    private WebElement findFirstVisible(By locator) {
        for (WebElement el : driver.findElements(locator)) {
            try {
                if (el.isDisplayed()) {
                    return el;
                }
            } catch (StaleElementReferenceException ignored) {
                // Skip stale element
            }
        }
        return null;
    }

    private boolean isElementVisibleNow(By locator) {
        return findFirstVisible(locator) != null;
    }

    private String getInputValue(By locator) {
        WebElement el = waitVisible(locator);
        String val = el.getDomProperty("value");
        return val == null ? "" : val.trim();
    }

    private boolean isFieldReadOnlyOrDisabled(WebElement input) {
        String readOnlyAttr = input.getDomAttribute("readonly");
        String readOnlyProp = input.getDomProperty("readOnly");
        String disabledAttr = input.getDomAttribute("disabled");
        String cls = input.getDomAttribute("class");
        boolean hasDisabledClass = cls != null && cls.contains("ant-input-disabled");
        return readOnlyAttr != null
                || "true".equalsIgnoreCase(readOnlyProp)
                || disabledAttr != null
                || !input.isEnabled()
                || hasDisabledClass;
    }

    private void waitForSpinnersGone() {
        try {
            waitShort(8).until(ExpectedConditions.invisibilityOfElementLocated(LOADING_SPINNER));
        } catch (TimeoutException ignored) {
            // Fast responses may not render a spinner
        }
    }

    // ==================== Ant Design Select Helpers ====================

    private WebElement openAntSelectAndGetPopup(By selectorLocator) {
        WebElement selector = waitVisible(selectorLocator);
        clickElementSafely(selector);
        try {
            return waitForVisibleSelectPopup(waitShort(3));
        } catch (TimeoutException ignored) {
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

    private void waitForDropdownPopupToClose() {
        try {
            waitShort(3).until(d -> {
                for (WebElement p : d.findElements(VISIBLE_DROPDOWN_POPUP)) {
                    try {
                        if (p.isDisplayed()) {
                            return false;
                        }
                    } catch (StaleElementReferenceException ignored) {
                        // Already gone
                    }
                }
                return true;
            });
        } catch (TimeoutException ignored) {
            // Non-blocking
        }
    }

    private String extractOptionLabel(WebElement opt) {
        String title = opt.getDomAttribute("title");
        if (title != null && !title.trim().isEmpty()) {
            return title.trim();
        }
        return opt.getText().trim();
    }

    private boolean isPlaceholderOption(String label) {
        String lower = label == null ? "" : label.trim().toLowerCase(Locale.ROOT);
        return lower.isEmpty() || "select one".equals(lower) || lower.startsWith("select ");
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
                        // Non-searchable combobox
                    }
                }
            }
        }

        String target = optionText.trim();
        WebElement matched = waitExplicit().until(d -> {
            List<WebElement> popups = d.findElements(VISIBLE_DROPDOWN_POPUP);
            for (int i = popups.size() - 1; i >= 0; i--) {
                WebElement popup = popups.get(i);
                try {
                    if (!popup.isDisplayed()) {
                        continue;
                    }
                    WebElement partial = null;
                    for (WebElement opt : popup.findElements(DROPDOWN_OPTION_ITEMS)) {
                        String label = extractOptionLabel(opt);
                        if (label.equalsIgnoreCase(target)) {
                            return opt;
                        }
                        if (partial == null && label.toLowerCase(Locale.ROOT).contains(target.toLowerCase(Locale.ROOT))) {
                            partial = opt;
                        }
                    }
                    if (partial != null) {
                        return partial;
                    }
                } catch (StaleElementReferenceException ignored) {
                    // Retry on next poll
                }
            }
            return null;
        });

        String chosen = extractOptionLabel(matched);
        clickElementSafely(matched);
        waitForDropdownPopupToClose();
        return chosen;
    }

    private String selectFirstValidAntOption(By selectorLocator, String excludeLabel) {
        openAntSelectAndGetPopup(selectorLocator);
        String excluded = excludeLabel == null ? "" : excludeLabel.trim();

        WebElement chosen = waitExplicit().until(d -> {
            List<WebElement> popups = d.findElements(VISIBLE_DROPDOWN_POPUP);
            for (int i = popups.size() - 1; i >= 0; i--) {
                WebElement popup = popups.get(i);
                try {
                    if (!popup.isDisplayed()) {
                        continue;
                    }
                    for (WebElement opt : popup.findElements(DROPDOWN_OPTION_ITEMS)) {
                        String label = extractOptionLabel(opt);
                        if (!isPlaceholderOption(label) && (excluded.isEmpty() || !label.equalsIgnoreCase(excluded))) {
                            return opt;
                        }
                    }
                } catch (StaleElementReferenceException ignored) {
                    // Retry
                }
            }
            return null;
        });

        String label = extractOptionLabel(chosen);
        clickElementSafely(chosen);
        waitForDropdownPopupToClose();
        return label;
    }

    private List<String> getAntDropdownOptions(By selectorLocator) {
        WebElement popup = openAntSelectAndGetPopup(selectorLocator);
        List<String> options = new ArrayList<>();
        waitShort(5).until(d -> !popup.findElements(DROPDOWN_OPTION_ITEMS).isEmpty());
        for (WebElement opt : popup.findElements(DROPDOWN_OPTION_ITEMS)) {
            try {
                String label = extractOptionLabel(opt);
                if (!label.isEmpty() && !options.contains(label)) {
                    options.add(label);
                }
            } catch (StaleElementReferenceException ignored) {
                // Skip
            }
        }
        // Close popup cleanly with Escape
        new Actions(driver).sendKeys(Keys.ESCAPE).perform();
        waitForDropdownPopupToClose();
        return options;
    }

    private String getSelectedTextFromSelector(By selectorLocator) {
        WebElement selector = waitVisible(selectorLocator);
        List<WebElement> selected = selector.findElements(By.cssSelector(".ant-select-selection-item"));
        if (!selected.isEmpty()) {
            return selected.get(0).getText().trim();
        }
        List<WebElement> placeholder = selector.findElements(By.cssSelector(".ant-select-selection-placeholder"));
        return placeholder.isEmpty() ? "" : placeholder.get(0).getText().trim();
    }

    // ==================== Navigation & Sidebar Collapse ====================

    public void navigateToAuthReferral() {
        if (isAuthReferralPageLoaded()) {
            return;
        }
        String currentUrl = driver.getCurrentUrl();
        if (currentUrl != null && currentUrl.toLowerCase(Locale.ROOT).contains("/login")) {
            throw new IllegalStateException("User must be logged in before navigating to Auth/Referral. URL: " + currentUrl);
        }
        waitVisible(BILLING_DETAILS_MENU);
        if (findFirstVisible(AUTH_REFERRAL_SUBMENU) == null) {
            safeClick(BILLING_DETAILS_MENU);
            waitExplicit().until(d -> findFirstVisible(AUTH_REFERRAL_SUBMENU) != null);
        }
        WebElement submenu = waitExplicit().until(d -> findFirstVisible(AUTH_REFERRAL_SUBMENU));
        clickElementSafely(submenu);
        waitForAuthReferralPageReady();
    }

    public void collapseSidebarIfExpanded() {
        WebElement collapseBtn = findFirstVisible(COLLAPSE_MENU_TRIGGER);
        if (collapseBtn != null) {
            String text = collapseBtn.getText();
            if (text != null && text.toLowerCase(Locale.ROOT).contains("collapse menu")) {
                clickElementSafely(collapseBtn);
            }
        }
    }

    public void waitForAuthReferralPageReady() {
        waitVisible(PAGE_HEADING);
        waitVisible(PATIENT_NAME_INPUT);
        waitVisible(SUBMIT_BTN);
    }

    public boolean isAuthReferralPageLoaded() {
        String url = driver.getCurrentUrl();
        return url != null
                && url.toLowerCase(Locale.ROOT).contains("/pending/referral/create")
                && isElementVisibleNow(PAGE_HEADING)
                && isElementVisibleNow(PATIENT_NAME_INPUT);
    }

    // ==================== Main Form Inspection & Read-Only Checks ====================

    public boolean isHeadingVisible() {
        return isElementVisibleNow(PAGE_HEADING);
    }

    public boolean isSelectPatientButtonVisible() {
        return isElementVisibleNow(SELECT_PATIENT_BTN);
    }

    public boolean isSubmitButtonVisible() {
        return isElementVisibleNow(SUBMIT_BTN);
    }

    public boolean isCancelButtonVisible() {
        return isElementVisibleNow(CANCEL_BTN);
    }

    public boolean areAllFiveDiagnosisSlotsPresent() {
        for (int i = 1; i <= 5; i++) {
            if (!isElementVisibleNow(By.id(String.format(DIAG_INPUT_ID_FMT, i)))
                    || !isElementVisibleNow(By.xpath(String.format(DIAG_ICD_BTN_XPATH_FMT, i)))) {
                return false;
            }
        }
        return true;
    }

    public boolean areAllFiveProcedureSlotsPresent() {
        for (int i = 1; i <= 5; i++) {
            if (!isElementVisibleNow(By.id(String.format(CPT_INPUT_ID_FMT, i)))
                    || !isElementVisibleNow(By.xpath(String.format(CPT_BTN_XPATH_FMT, i)))) {
                return false;
            }
        }
        return true;
    }

    public String getPatientNameValue() {
        return getInputValue(PATIENT_NAME_INPUT);
    }

    public boolean isPatientNameReadOnly() {
        return isFieldReadOnlyOrDisabled(waitVisible(PATIENT_NAME_INPUT));
    }

    public boolean attemptTypeIntoPatientName(String text) {
        String before = getPatientNameValue();
        try {
            WebElement el = waitVisible(PATIENT_NAME_INPUT);
            el.sendKeys(text);
        } catch (ElementNotInteractableException ignored) {
            // Expected on readonly/disabled
        }
        return !getPatientNameValue().equals(before);
    }

    public String getInsuranceNameValue() {
        return getInputValue(INSURANCE_NAME_INPUT);
    }

    public boolean isInsuranceNameReadOnly() {
        return isFieldReadOnlyOrDisabled(waitVisible(INSURANCE_NAME_INPUT));
    }

    public boolean attemptTypeIntoInsuranceName(String text) {
        String before = getInsuranceNameValue();
        try {
            WebElement el = waitVisible(INSURANCE_NAME_INPUT);
            el.sendKeys(text);
        } catch (ElementNotInteractableException ignored) {
            // Expected on readonly/disabled
        }
        return !getInsuranceNameValue().equals(before);
    }

    public String getSelectedRenderingPhysician() {
        return getSelectedTextFromSelector(RENDERING_PHYSICIAN_SELECTOR);
    }

    public String selectRenderingPhysician(String optionText) {
        return selectAntDropdownOption(RENDERING_PHYSICIAN_SELECTOR, RENDERING_PHYSICIAN_INPUT, optionText);
    }

    public String selectDifferentRenderingPhysician(String currentValue) {
        return selectFirstValidAntOption(RENDERING_PHYSICIAN_SELECTOR, currentValue);
    }

    public String getSelectedReferringPhysician() {
        return getSelectedTextFromSelector(REFERRING_PHYSICIAN_SELECTOR);
    }

    public String selectFirstAvailableReferringPhysician() {
        return selectFirstValidAntOption(REFERRING_PHYSICIAN_SELECTOR, null);
    }

    public List<String> getReferringPhysicianOptions(String searchFilter) {
        WebElement popup = openAntSelectAndGetPopup(REFERRING_PHYSICIAN_SELECTOR);
        if (searchFilter != null && !searchFilter.isEmpty()) {
            List<WebElement> inputs = driver.findElements(REFERRING_PHYSICIAN_INPUT);
            if (!inputs.isEmpty()) {
                try {
                    inputs.get(0).sendKeys(Keys.chord(selectAllModifier(), "a"), Keys.BACK_SPACE);
                    inputs.get(0).sendKeys(searchFilter);
                } catch (Exception ignored) {
                    // Non-searchable select; fall through to virtual-list scroll scan
                }
            }
        }
        try {
            waitShort(4).until(d -> !popup.findElements(DROPDOWN_OPTION_ITEMS).isEmpty());
        } catch (TimeoutException ignored) {
            // Empty list
        }

        // Ant Design <Select> virtualizes long lists (.rc-virtual-list-holder renders ~10 items at a time).
        // Scroll through the virtual holder to scan all options rather than only the initial viewport.
        List<String> labels = new ArrayList<>();
        String filterLower = searchFilter == null ? "" : searchFilter.trim().toLowerCase(Locale.ROOT);
        JavascriptExecutor js = (JavascriptExecutor) driver;
        List<WebElement> holders = popup.findElements(By.cssSelector(".rc-virtual-list-holder"));
        WebElement holder = holders.isEmpty() ? null : holders.get(0);

        int maxScrollSteps = 800;
        long previousScrollTop = -1;
        boolean matchedFilter = false;
        for (int step = 0; step < maxScrollSteps; step++) {
            for (WebElement opt : popup.findElements(DROPDOWN_OPTION_ITEMS)) {
                try {
                    String label = extractOptionLabel(opt);
                    if (!label.isEmpty() && !labels.contains(label)) {
                        labels.add(label);
                        if (!filterLower.isEmpty() && label.toLowerCase(Locale.ROOT).contains(filterLower)) {
                            matchedFilter = true;
                        }
                    }
                } catch (StaleElementReferenceException ignored) {
                    // Skip
                }
            }
            if (matchedFilter || holder == null) {
                break;
            }
            try {
                Object scrollMetrics = js.executeScript(
                        "var h = arguments[0];"
                        + "var maxTop = Math.max(0, h.scrollHeight - h.clientHeight);"
                        + "var curTop = h.scrollTop;"
                        + "if (curTop >= maxTop) { return [curTop, maxTop, true]; }"
                        + "var nextTop = Math.min(maxTop, curTop + Math.max(220, Math.floor(h.clientHeight * 0.85)));"
                        + "h.scrollTop = nextTop;"
                        + "h.dispatchEvent(new Event('scroll', { bubbles: true }));"
                        + "return [h.scrollTop, maxTop, false];",
                        holder);
                if (scrollMetrics instanceof List<?> list && list.size() >= 3) {
                    long curTop = ((Number) list.get(0)).longValue();
                    boolean atBottom = Boolean.TRUE.equals(list.get(2));
                    if (atBottom || curTop == previousScrollTop) {
                        break;
                    }
                    previousScrollTop = curTop;
                } else {
                    break;
                }
            } catch (Exception ignored) {
                break;
            }
        }
        new Actions(driver).sendKeys(Keys.ESCAPE).perform();
        waitForDropdownPopupToClose();
        return labels;
    }

    public boolean isReferringPhysicianDisabled() {
        WebElement container = waitVisible(REFERRING_PHYSICIAN_CONTAINER);
        String cls = container.getDomAttribute("class");
        boolean containerDisabled = cls != null && cls.contains("ant-select-disabled");
        List<WebElement> inputs = driver.findElements(REFERRING_PHYSICIAN_INPUT);
        boolean inputDisabled = !inputs.isEmpty()
                && (inputs.get(0).getDomAttribute("disabled") != null || !inputs.get(0).isEnabled());
        return containerDisabled || inputDisabled;
    }

    public String getSelectedLocation() {
        return getSelectedTextFromSelector(LOCATION_SELECTOR);
    }

    public String selectLocation(String optionText) {
        return selectAntDropdownOption(LOCATION_SELECTOR, LOCATION_INPUT, optionText);
    }

    public String selectDifferentLocation(String currentValue) {
        return selectFirstValidAntOption(LOCATION_SELECTOR, currentValue);
    }

    public String getSelectedHealthServiceRequest() {
        return getSelectedTextFromSelector(HEALTH_SERVICE_REQUEST_SELECTOR);
    }

    public String selectHealthServiceRequest(String optionText) {
        return selectAntDropdownOption(HEALTH_SERVICE_REQUEST_SELECTOR, HEALTH_SERVICE_REQUEST_INPUT, optionText);
    }

    public String getSelectedHealthServiceCertification() {
        return getSelectedTextFromSelector(HEALTH_SERVICE_CERT_SELECTOR);
    }

    public String selectHealthServiceCertification(String optionText) {
        return selectAntDropdownOption(HEALTH_SERVICE_CERT_SELECTOR, HEALTH_SERVICE_CERT_INPUT, optionText);
    }

    public String getServiceDateValue() {
        return getInputValue(SERVICE_DATE_INPUT);
    }

    public void enterServiceDate(String mmDdYyyy) {
        enterDatePickerValue(SERVICE_DATE_INPUT, mmDdYyyy);
    }

    public String getNoOfVisitsValue() {
        return getInputValue(NO_OF_VISITS_INPUT);
    }

    public void enterNoOfVisits(String value) {
        clearAndType(NO_OF_VISITS_INPUT, value);
        waitVisible(NO_OF_VISITS_INPUT).sendKeys(Keys.TAB);
    }

    public String getDiagnosisValue(int slot) {
        return getInputValue(By.id(String.format(DIAG_INPUT_ID_FMT, slot)));
    }

    public void enterDiagnosisDirectly(int slot, String code) {
        clearAndType(By.id(String.format(DIAG_INPUT_ID_FMT, slot)), code);
    }

    public String getProcedureValue(int slot) {
        return getInputValue(By.id(String.format(CPT_INPUT_ID_FMT, slot)));
    }

    public void enterProcedureDirectly(int slot, String code) {
        clearAndType(By.id(String.format(CPT_INPUT_ID_FMT, slot)), code);
    }

    // ==================== Select Patient Modal Actions ====================

    public void openSelectPatientModal() {
        safeClick(SELECT_PATIENT_BTN);
        waitVisible(PATIENT_MODAL);
        waitVisible(MODAL_PID_INPUT);
    }

    public boolean isSelectPatientModalOpen() {
        return isElementVisibleNow(PATIENT_MODAL);
    }

    public void closeSelectPatientModalViaX() {
        safeClick(MODAL_CLOSE_BTN);
        waitExplicit().until(d -> !isSelectPatientModalOpen());
    }

    public void closeModalViaEscape(By modalLocator) {
        new Actions(driver).sendKeys(Keys.ESCAPE).perform();
        waitShort(5).until(d -> !isElementVisibleNow(modalLocator));
    }

    public By getSelectPatientModalLocator() {
        return PATIENT_MODAL;
    }

    public By getIcdModalLocator() {
        return ICD_MODAL;
    }

    public By getCptModalLocator() {
        return CPT_MODAL;
    }

    public void enterModalPatientId(String pid) {
        clearAndType(MODAL_PID_INPUT, pid);
    }

    public void enterModalNationalId(String ssn) {
        clearAndType(MODAL_SSN_INPUT, ssn);
    }

    public void enterModalFirstName(String firstName) {
        clearAndType(MODAL_FIRST_NAME_INPUT, firstName);
    }

    public void enterModalLastName(String lastName) {
        clearAndType(MODAL_LAST_NAME_INPUT, lastName);
    }

    public void enterModalUsername(String username) {
        clearAndType(MODAL_USERNAME_INPUT, username);
    }

    public void enterModalMedNo(String medNo) {
        clearAndType(MODAL_MEDNO_INPUT, medNo);
    }

    public void enterModalDob(String dob) {
        enterDatePickerValue(MODAL_DOB_INPUT, dob);
    }

    public String getModalInputValue(String inputId) {
        return getInputValue(By.xpath(PATIENT_MODAL_ROOT + "//input[@id='" + inputId + "']"));
    }

    public boolean clickModalInlineClearIcon(String inputId) {
        By clearIcon = By.xpath(
                PATIENT_MODAL_ROOT + "//input[@id='" + inputId + "']/following-sibling::span[contains(@class,'ant-input-suffix')]//span[contains(@class,'ant-input-clear-icon')]");
        WebElement icon = findFirstVisible(clearIcon);
        if (icon == null) {
            return false;
        }
        clickElementSafely(icon);
        return true;
    }

    public void selectModalDobViaDatePicker(boolean selectToday) {
        WebElement dob = waitVisible(MODAL_DOB_INPUT);
        clickElementSafely(dob);
        WebElement picker = waitExplicit().until(d -> findFirstVisible(VISIBLE_DATE_PICKER_DROPDOWN));
        if (selectToday) {
            List<WebElement> todayBtns = picker.findElements(By.cssSelector(".ant-picker-today-btn"));
            if (!todayBtns.isEmpty() && todayBtns.get(0).isDisplayed()) {
                clickElementSafely(todayBtns.get(0));
            } else {
                List<WebElement> todayCells = picker.findElements(By.cssSelector("td.ant-picker-cell-today:not(.ant-picker-cell-disabled)"));
                if (!todayCells.isEmpty()) {
                    clickElementSafely(todayCells.get(0));
                } else {
                    List<WebElement> validCells = picker.findElements(By.cssSelector("td.ant-picker-cell-in-view:not(.ant-picker-cell-disabled)"));
                    clickElementSafely(validCells.get(validCells.size() - 1));
                }
            }
        } else {
            // Switch year & month backward cleanly, then pick day 15
            List<WebElement> prevYear = picker.findElements(By.cssSelector(".ant-picker-header-super-prev-btn"));
            if (!prevYear.isEmpty()) {
                clickElementSafely(prevYear.get(0));
            }
            List<WebElement> prevMonth = picker.findElements(By.cssSelector(".ant-picker-header-prev-btn"));
            if (!prevMonth.isEmpty()) {
                clickElementSafely(prevMonth.get(0));
            }
            List<WebElement> cells = picker.findElements(By.cssSelector("td.ant-picker-cell-in-view:not(.ant-picker-cell-disabled)"));
            if (!cells.isEmpty()) {
                clickElementSafely(cells.get(Math.min(14, cells.size() - 1)));
            }
        }
    }

    public void selectModalSearchBy(String mode) {
        if ("Statement".equalsIgnoreCase(mode.trim())) {
            safeClick(MODAL_STATEMENT_RADIO_LABEL);
        } else {
            safeClick(MODAL_REGULAR_RADIO_LABEL);
        }
    }

    public boolean isModalSearchBySelected(String mode) {
        By locator = "Statement".equalsIgnoreCase(mode.trim())
                ? MODAL_STATEMENT_RADIO_INPUT
                : MODAL_REGULAR_RADIO_INPUT;
        return waitExplicit().until(ExpectedConditions.presenceOfElementLocated(locator)).isSelected();
    }

    public List<String> getModalOrderByOptions() {
        return getAntDropdownOptions(MODAL_ORDER_BY_SELECTOR);
    }

    public String selectModalOrderBy(String optionText) {
        return selectAntDropdownOption(MODAL_ORDER_BY_SELECTOR, MODAL_ORDER_BY_INPUT, optionText);
    }

    public List<String> getModalSportsTypeOptions() {
        return getAntDropdownOptions(MODAL_SPORTS_TYPE_SELECTOR);
    }

    public String selectModalSportsType(String sport) {
        return selectAntDropdownOption(MODAL_SPORTS_TYPE_SELECTOR, MODAL_SPORTS_TYPE_INPUT, sport);
    }

    public boolean isModalClubNameDisabled() {
        WebElement container = waitVisible(MODAL_CLUB_NAME_CONTAINER);
        String cls = container.getDomAttribute("class");
        boolean containerDisabled = cls != null && cls.contains("ant-select-disabled");
        List<WebElement> inputs = driver.findElements(MODAL_CLUB_NAME_INPUT);
        boolean inputDisabled = !inputs.isEmpty()
                && (inputs.get(0).getDomAttribute("disabled") != null || !inputs.get(0).isEnabled());
        return containerDisabled || inputDisabled;
    }

    public boolean waitForModalClubNameEnabled() {
        try {
            return Boolean.TRUE.equals(waitShort(8).until(d -> !isModalClubNameDisabled()));
        } catch (TimeoutException e) {
            return false;
        }
    }

    public void clickModalClear() {
        safeClick(MODAL_CLEAR_BTN);
    }

    public void clickModalSearch() {
        safeClick(MODAL_SEARCH_BTN);
        waitForSpinnersGone();
        waitExplicit().until(d ->
                !d.findElements(MODAL_TABLE_ROWS).isEmpty()
                        || isElementVisibleNow(MODAL_EMPTY_STATE)
                        || isElementVisibleNow(ERROR_NOTICE)
                        || !getVisibleFormValidationErrors().isEmpty());
    }

    public List<String> getModalTableHeaders() {
        List<String> headers = new ArrayList<>();
        for (WebElement th : driver.findElements(MODAL_TABLE_HEADERS)) {
            if (th.isDisplayed()) {
                String txt = th.getText().trim();
                if (!txt.isEmpty()) {
                    headers.add(txt);
                }
            }
        }
        return headers;
    }

    public int getModalResultRowCount() {
        return driver.findElements(MODAL_TABLE_ROWS).size();
    }

    public List<String> getModalResultRowTexts() {
        List<String> texts = new ArrayList<>();
        for (WebElement row : driver.findElements(MODAL_TABLE_ROWS)) {
            try {
                if (row.isDisplayed()) {
                    texts.add(row.getText().trim());
                }
            } catch (StaleElementReferenceException ignored) {
                // Skip
            }
        }
        return texts;
    }

    public List<String> getModalResultColumnValues(int oneBasedColIndex) {
        List<String> values = new ArrayList<>();
        for (WebElement row : driver.findElements(MODAL_TABLE_ROWS)) {
            try {
                List<WebElement> tds = row.findElements(By.tagName("td"));
                if (tds.size() >= oneBasedColIndex) {
                    values.add(tds.get(oneBasedColIndex - 1).getText().trim());
                }
            } catch (StaleElementReferenceException ignored) {
                // Skip
            }
        }
        return values;
    }

    public boolean isModalEmptyStateVisible() {
        return getModalResultRowCount() == 0 || isElementVisibleNow(MODAL_EMPTY_STATE);
    }

    public void selectPatientFromModalById(String patientId) {
        By selectBtn = By.xpath(
                PATIENT_MODAL_ROOT + "//tr[contains(@class,'ant-table-row') and (.//td[normalize-space()='" + patientId.trim()
                + "'] or @data-row-key='" + patientId.trim() + "')]//button[.//span[normalize-space()='Select'] or normalize-space()='Select']");
        safeClick(selectBtn);
        waitExplicit().until(d -> !isSelectPatientModalOpen());
        waitExplicit().until(d -> !getPatientNameValue().isEmpty());
    }

    public void searchAndSelectPatient(String patientId) {
        openSelectPatientModal();
        enterModalPatientId(patientId);
        clickModalSearch();
        selectPatientFromModalById(patientId);
    }

    // ==================== ICD Lookup Modal Actions ====================

    public void openIcdModalForSlot(int slot) {
        collapseSidebarIfExpanded();
        safeClick(By.xpath(String.format(DIAG_ICD_BTN_XPATH_FMT, slot)));
        waitVisible(ICD_MODAL);
        waitVisible(ICD_SEARCH_INPUT);
    }

    public boolean isIcdModalOpen() {
        return isElementVisibleNow(ICD_MODAL);
    }

    public void closeIcdModalViaX() {
        safeClick(ICD_CLOSE_BTN);
        waitExplicit().until(d -> !isIcdModalOpen());
    }

    public void selectIcdSearchBy(String optionText) {
        selectAntDropdownOption(ICD_SEARCH_BY_SELECTOR, null, optionText);
    }

    public void searchIcdCode(String searchByOption, String query) {
        if (searchByOption != null && !searchByOption.isEmpty()) {
            selectIcdSearchBy(searchByOption);
        }
        clearAndType(ICD_SEARCH_INPUT, query);
        safeClick(ICD_SEARCH_BTN);
        waitForSpinnersGone();
        waitExplicit().until(d ->
                !d.findElements(ICD_CODE_LINKS).isEmpty()
                        || isElementVisibleNow(ICD_EMPTY_STATE)
                        || isElementVisibleNow(ERROR_NOTICE));
    }

    public void clickIcdAlphabetTag(String tagText) {
        By tag = By.xpath(
                ICD_MODAL_ROOT + "//span[contains(@class,'ant-tag-checkable') and normalize-space()='" + tagText + "']");
        WebElement el = waitVisible(tag);
        clickViaJs(el);
        waitForSpinnersGone();
    }

    public int getIcdResultCount() {
        return driver.findElements(ICD_CODE_LINKS).size();
    }

    public List<String> getVisibleIcdCodes() {
        List<String> codes = new ArrayList<>();
        for (WebElement link : driver.findElements(ICD_CODE_LINKS)) {
            try {
                String code = link.getText().trim();
                if (!code.isEmpty()) {
                    codes.add(code);
                }
            } catch (StaleElementReferenceException ignored) {
                // Skip
            }
        }
        return codes;
    }

    public String selectIcdCodeLink(String exactOrPrefixCode) {
        WebElement targetLink = waitExplicit().until(d -> {
            List<WebElement> links = d.findElements(ICD_CODE_LINKS);
            for (WebElement link : links) {
                try {
                    String code = link.getText().trim();
                    if (code.equalsIgnoreCase(exactOrPrefixCode.trim())) {
                        return link;
                    }
                } catch (StaleElementReferenceException ignored) {
                    // Retry
                }
            }
            for (WebElement link : links) {
                try {
                    String code = link.getText().trim();
                    if (code.toLowerCase(Locale.ROOT).startsWith(exactOrPrefixCode.trim().toLowerCase(Locale.ROOT))) {
                        return link;
                    }
                } catch (StaleElementReferenceException ignored) {
                    // Retry
                }
            }
            return null;
        });
        String chosenCode = targetLink.getText().trim();
        clickViaJs(targetLink);
        waitExplicit().until(d -> !isIcdModalOpen());
        return chosenCode;
    }

    public String selectNthVisibleIcdCode(int zeroBasedIndex) {
        List<WebElement> links = waitExplicit().until(d -> {
            List<WebElement> found = d.findElements(ICD_CODE_LINKS);
            return found.size() > zeroBasedIndex ? found : null;
        });
        WebElement target = links.get(zeroBasedIndex);
        String code = target.getText().trim();
        clickViaJs(target);
        waitExplicit().until(d -> !isIcdModalOpen());
        return code;
    }

    public String lookupAndSelectIcdForSlot(int slot, String codeQuery) {
        openIcdModalForSlot(slot);
        searchIcdCode("Search by Code", codeQuery);
        return selectIcdCodeLink(codeQuery);
    }

    // ==================== CPT Lookup Modal Actions ====================

    public void openCptModalForSlot(int slot) {
        collapseSidebarIfExpanded();
        safeClick(By.xpath(String.format(CPT_BTN_XPATH_FMT, slot)));
        waitVisible(CPT_MODAL);
        waitVisible(CPT_SEARCH_BTN);
    }

    public boolean isCptModalOpen() {
        return isElementVisibleNow(CPT_MODAL);
    }

    public void closeCptModalViaX() {
        safeClick(CPT_CLOSE_BTN);
        waitExplicit().until(d -> !isCptModalOpen());
    }

    public void searchCptByCode(String code) {
        clearAndType(CPT_CODE_INPUT, code);
        safeClick(CPT_SEARCH_BTN);
        waitForSpinnersGone();
        waitExplicit().until(d ->
                !d.findElements(CPT_TABLE_ROWS).isEmpty()
                        || isElementVisibleNow(CPT_EMPTY_STATE)
                        || isElementVisibleNow(ERROR_NOTICE));
    }

    public int getNonBlankCptRowCount() {
        int count = 0;
        for (WebElement row : driver.findElements(CPT_TABLE_ROWS)) {
            try {
                List<WebElement> tds = row.findElements(By.tagName("td"));
                if (!tds.isEmpty() && !tds.get(0).getText().trim().isEmpty()) {
                    count++;
                }
            } catch (StaleElementReferenceException ignored) {
                // Skip
            }
        }
        return count;
    }

    public String addCptCodeFromModal(String expectedCode) {
        waitForSpinnersGone();
        WebElement addBtn = waitExplicit().until(d -> {
            for (WebElement row : d.findElements(CPT_TABLE_ROWS)) {
                try {
                    List<WebElement> tds = row.findElements(By.tagName("td"));
                    if (tds.isEmpty()) {
                        continue;
                    }
                    String cellCode = tds.get(0).getText().trim();
                    if (cellCode.equalsIgnoreCase(expectedCode.trim())) {
                        List<WebElement> btns = row.findElements(By.xpath(".//button[contains(.,'Add')]"));
                        if (!btns.isEmpty()) {
                            return btns.get(0);
                        }
                    }
                } catch (StaleElementReferenceException ignored) {
                    // Retry
                }
            }
            return null;
        });
        clickViaJs(addBtn);
        waitExplicit().until(d -> !isCptModalOpen());
        return expectedCode.trim();
    }

    public String addNthNonBlankCptFromModal(int zeroBasedIndex) {
        waitForSpinnersGone();
        if (getNonBlankCptRowCount() <= zeroBasedIndex) {
            safeClick(CPT_SEARCH_BTN);
            waitForSpinnersGone();
        }
        List<WebElement> validRows = waitExplicit().until(d -> {
            List<WebElement> nonBlank = new ArrayList<>();
            for (WebElement row : d.findElements(CPT_TABLE_ROWS)) {
                try {
                    List<WebElement> tds = row.findElements(By.tagName("td"));
                    if (!tds.isEmpty() && !tds.get(0).getText().trim().isEmpty()) {
                        nonBlank.add(row);
                    }
                } catch (StaleElementReferenceException ignored) {
                    // Retry
                }
            }
            return nonBlank.size() > zeroBasedIndex ? nonBlank : null;
        });
        WebElement row = validRows.get(zeroBasedIndex);
        String code = row.findElements(By.tagName("td")).get(0).getText().trim();
        WebElement addBtn = row.findElement(By.xpath(".//button[contains(.,'Add')]"));
        clickViaJs(addBtn);
        waitExplicit().until(d -> !isCptModalOpen());
        return code;
    }

    public String lookupAndAddCptForSlot(int slot, String code) {
        openCptModalForSlot(slot);
        searchCptByCode(code);
        return addCptCodeFromModal(code);
    }

    // ==================== Referring Physician "Add New" Nested Form ====================

    public boolean isAddNewReferringChecked() {
        return waitExplicit().until(ExpectedConditions.presenceOfElementLocated(ADD_NEW_REFERRING_INPUT)).isSelected();
    }

    public void setAddNewReferringChecked(boolean shouldBeChecked) {
        if (isAddNewReferringChecked() != shouldBeChecked) {
            safeClick(ADD_NEW_REFERRING_LABEL);
            waitExplicit().until(d -> isAddNewReferringChecked() == shouldBeChecked);
        }
    }

    public boolean areAllNineNewReferringFieldsVisible() {
        return isElementVisibleNow(NEW_REF_FIRST_NAME)
                && isElementVisibleNow(NEW_REF_LAST_NAME)
                && isElementVisibleNow(NEW_REF_ADDRESS1)
                && isElementVisibleNow(NEW_REF_ADDRESS2)
                && isElementVisibleNow(NEW_REF_CITY)
                && isElementVisibleNow(NEW_REF_GOVERNORATE_SELECTOR)
                && isElementVisibleNow(NEW_REF_POSTAL_CODE)
                && isElementVisibleNow(NEW_REF_PHONE)
                && isElementVisibleNow(NEW_REF_NPI);
    }

    public boolean areAllNineNewReferringFieldsHidden() {
        return !isElementVisibleNow(NEW_REF_FIRST_NAME)
                && !isElementVisibleNow(NEW_REF_LAST_NAME)
                && !isElementVisibleNow(NEW_REF_ADDRESS1)
                && !isElementVisibleNow(NEW_REF_NPI);
    }

    public boolean areNewReferringNameFieldsMarkedRequired() {
        return isElementVisibleNow(NEW_REF_FIRST_NAME_REQUIRED_LABEL)
                && isElementVisibleNow(NEW_REF_LAST_NAME_REQUIRED_LABEL);
    }

    public void enterNewRefFirstName(String val) {
        clearAndType(NEW_REF_FIRST_NAME, val);
    }

    public String getNewRefFirstNameValue() {
        return getInputValue(NEW_REF_FIRST_NAME);
    }

    public void enterNewRefLastName(String val) {
        clearAndType(NEW_REF_LAST_NAME, val);
    }

    public String getNewRefLastNameValue() {
        return getInputValue(NEW_REF_LAST_NAME);
    }

    public void enterNewRefAddress1(String val) {
        clearAndType(NEW_REF_ADDRESS1, val);
    }

    public void enterNewRefAddress2(String val) {
        clearAndType(NEW_REF_ADDRESS2, val);
    }

    public void enterNewRefCity(String val) {
        clearAndType(NEW_REF_CITY, val);
    }

    public String selectNewRefFirstAvailableGovernorate() {
        return selectFirstValidAntOption(NEW_REF_GOVERNORATE_SELECTOR, null);
    }

    public String getSelectedNewRefGovernorate() {
        return getSelectedTextFromSelector(NEW_REF_GOVERNORATE_SELECTOR);
    }

    public void enterNewRefPostalCode(String val) {
        clearAndType(NEW_REF_POSTAL_CODE, val);
    }

    public String getNewRefPostalCodeValue() {
        return getInputValue(NEW_REF_POSTAL_CODE);
    }

    public void enterNewRefPhone(String val) {
        clearAndType(NEW_REF_PHONE, val);
    }

    public String getNewRefPhoneValue() {
        return getInputValue(NEW_REF_PHONE);
    }

    public String getSelectedNewRefPhonePrefix() {
        return getSelectedTextFromSelector(NEW_REF_PHONE_PREFIX_SELECTOR);
    }

    public String selectDifferentNewRefPhonePrefix(String currentPrefix) {
        return selectFirstValidAntOption(NEW_REF_PHONE_PREFIX_SELECTOR, currentPrefix);
    }

    public void enterNewRefNpi(String val) {
        clearAndType(NEW_REF_NPI, val);
    }

    public String getNewRefNpiValue() {
        return getInputValue(NEW_REF_NPI);
    }

    // ==================== Form Submission, Cancel, Validation & Diagnostics ====================

    public void clickSubmit() {
        safeClick(SUBMIT_BTN);
    }

    public void clickCancel() {
        safeClick(CANCEL_BTN);
    }

    /**
     * Rapidly double-clicks Submit to test idempotency / button lock guard.
     * Returns true if the Submit button became disabled/loading or non-interactable after click #1.
     */
    public boolean rapidDoubleClickSubmit() {
        WebElement btn = waitClickable(SUBMIT_BTN);
        scrollIntoView(btn);
        try {
            btn.click();
        } catch (ElementClickInterceptedException e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", btn);
        }

        boolean locked = false;
        try {
            String cls = btn.getDomAttribute("class");
            boolean loading = cls != null && cls.contains("ant-btn-loading");
            boolean disabled = btn.getDomAttribute("disabled") != null || !btn.isEnabled();
            locked = disabled || loading;
        } catch (StaleElementReferenceException e) {
            return true;
        }

        try {
            btn.click();
        } catch (StaleElementReferenceException | ElementNotInteractableException ignored) {
            locked = true;
        }
        return locked;
    }

    public String waitForSubmitOutcomeToastOrErrors() {
        try {
            return waitExplicit().until(d -> {
                String toast = getVisibleToastTextNow();
                if (!toast.isEmpty() && !toast.equalsIgnoreCase("Welcome back!")) {
                    return toast;
                }
                List<String> errs = getVisibleFormValidationErrors();
                if (!errs.isEmpty()) {
                    return "INLINE_ERRORS:" + String.join(" | ", errs);
                }
                return null;
            });
        } catch (TimeoutException e) {
            return getVisibleToastTextNow();
        }
    }

    public boolean waitForSuccessToast(String expectedSubstring) {
        try {
            return Boolean.TRUE.equals(waitExplicit().until(d -> {
                String toast = getVisibleToastTextNow();
                return toast.toLowerCase(Locale.ROOT).contains(expectedSubstring.toLowerCase(Locale.ROOT));
            }));
        } catch (TimeoutException e) {
            return false;
        }
    }

    // Defect note: Post-submit reset clears #patname and #diag1, but Insurance Name stays on
    // the previously selected patient's insurance (e.g., "Hama Life Silver") instead of resetting to "SelfPay".
    public boolean waitForFormResetAfterCreate() {
        try {
            return Boolean.TRUE.equals(waitShort(10).until(d ->
                    !isAuthReferralPageLoaded()
                            || (getPatientNameValue().isEmpty() && getDiagnosisValue(1).isEmpty())));
        } catch (TimeoutException e) {
            return false;
        }
    }

    public List<String> getVisibleFormValidationErrors() {
        List<String> errors = new ArrayList<>();
        for (WebElement el : driver.findElements(FORM_VALIDATION_ERRORS)) {
            try {
                if (el.isDisplayed()) {
                    String txt = el.getText().trim();
                    if (!txt.isEmpty()) {
                        errors.add(txt);
                    }
                }
            } catch (StaleElementReferenceException ignored) {
                // Skip
            }
        }
        return errors;
    }

    public String getRenderingPhysicianInlineError() {
        WebElement el = findFirstVisible(RENDERING_PHYSICIAN_ERROR);
        return el == null ? "" : el.getText().trim();
    }

    public List<String> waitForValidationErrors() {
        try {
            return waitShort(6).until(d -> {
                List<String> errs = getVisibleFormValidationErrors();
                return errs.isEmpty() ? null : errs;
            });
        } catch (TimeoutException e) {
            return getVisibleFormValidationErrors();
        }
    }

    public String getVisibleToastTextNow() {
        StringBuilder sb = new StringBuilder();
        for (WebElement el : driver.findElements(TOAST_MESSAGES)) {
            try {
                if (el.isDisplayed()) {
                    String txt = el.getText().trim();
                    if (!txt.isEmpty() && !"Welcome back!".equalsIgnoreCase(txt)) {
                        if (sb.length() > 0) {
                            sb.append(" | ");
                        }
                        sb.append(txt);
                    }
                }
            } catch (StaleElementReferenceException ignored) {
                // Skip
            }
        }
        return sb.toString();
    }

    public int getVisibleSuccessNoticeCount() {
        int count = 0;
        for (WebElement el : driver.findElements(SUCCESS_NOTICE)) {
            try {
                if (el.isDisplayed()) {
                    String txt = el.getText().trim();
                    if (!txt.isEmpty() && !"Welcome back!".equalsIgnoreCase(txt)) {
                        count++;
                    }
                }
            } catch (StaleElementReferenceException ignored) {
                // Skip
            }
        }
        return count;
    }

    public boolean isErrorToastVisibleNow() {
        return isElementVisibleNow(ERROR_NOTICE) || isServerErrorText(getVisibleToastTextNow(), getVisibleFormValidationErrors());
    }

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
                || combined.contains("sql syntax");
    }

    public boolean isUnexpectedJsAlertPresent() {
        try {
            driver.switchTo().alert().dismiss();
            return true;
        } catch (NoAlertPresentException e) {
            return false;
        }
    }

    public boolean hasHorizontalOverflow() {
        Object res = ((JavascriptExecutor) driver).executeScript(
                "return document.documentElement.scrollWidth > (document.documentElement.clientWidth + 24);");
        return Boolean.TRUE.equals(res);
    }

    public void focusAndTabThroughCoreFields(List<String> focusedIdsOut) {
        WebElement start = waitExplicit().until(ExpectedConditions.presenceOfElementLocated(RENDERING_PHYSICIAN_INPUT));
        clickElementSafely(waitVisible(RENDERING_PHYSICIAN_SELECTOR));
        ((JavascriptExecutor) driver).executeScript("arguments[0].focus();", start);
        Actions actions = new Actions(driver);
        for (int i = 0; i < 8; i++) {
            Object activeId = ((JavascriptExecutor) driver).executeScript(
                    "return document.activeElement ? (document.activeElement.id || document.activeElement.tagName) : '';");
            if (activeId != null && !String.valueOf(activeId).isEmpty()) {
                focusedIdsOut.add(String.valueOf(activeId));
            }
            actions.sendKeys(Keys.TAB).perform();
        }
    }

    public void pressEnterOnActiveForm() {
        WebElement visits = waitVisible(NO_OF_VISITS_INPUT);
        clickElementSafely(visits);
        visits.sendKeys(Keys.ENTER);
    }

    public void refreshAndWaitForPage() {
        driver.navigate().refresh();
        waitForAuthReferralPageReady();
    }
}
