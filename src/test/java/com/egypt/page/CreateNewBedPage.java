package com.egypt.page;

import java.time.Duration;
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
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.egypt.utills.BaseClass;
import com.egypt.utills.ConfigReader;

/**
 * Page Object for the Bed Management "Create New Bed" screen and its embedded
 * "+ Create Room" Ant Design modal.
 *
 * <p>All interactions rely strictly on explicit {@link WebDriverWait} conditions
 * (no {@code Thread.sleep}), standard Ant Design {@code .ant-select-selector} /
 * {@code .ant-select-dropdown:not(.ant-select-dropdown-hidden)} handling, and
 * modal-scoped locators so duplicate field IDs ({@code oid}, {@code roomtype},
 * {@code srchBuilding}, {@code srchWing}, {@code srchFloor}) do not collide with
 * the underlying Create New Bed form.</p>
 */
public class CreateNewBedPage extends BaseClass {

    // ---------- Navigation (In-Session Sidebar Flow) ----------
    private static final By PRACTICE_DETAILS_MENU = By.xpath(
            "//span[contains(@class,'sidebar-label') and normalize-space()='Practice Details']");
    private static final By BED_MANAGEMENT_SUBMENU = By.xpath(
            "//a[contains(@class,'submenu-item') and (normalize-space()='Bed Mangement' or normalize-space()='Bed Management')]");
    private static final By CREATE_NEW_BED_NAV_TRIGGER = By.xpath(
            "//button[.//span[contains(normalize-space(),'Create New Bed')] or contains(normalize-space(),'Create New Bed')] | "
            + "//a[contains(normalize-space(),'Create New Bed')]");

    // ---------- Verified Create New Bed Form Locators ----------
    private static final By LOCATION_DROPDOWN_SELECTOR = By.xpath(
            "//label[@for='oid']/ancestor::div[contains(@class,'ant-form-item')]//div[contains(@class,'ant-select-selector')]");
    private static final By LOCATION_INPUT = By.xpath("//input[@id='oid']");

    private static final By ROOM_TYPE_DROPDOWN_SELECTOR = By.xpath(
            "//label[@for='roomtype']/ancestor::div[contains(@class,'ant-form-item')]//div[contains(@class,'ant-select-selector')]");
    private static final By ROOM_TYPE_INPUT = By.xpath("//input[@id='roomtype']");

    private static final By ROOM_NAME_DROPDOWN_SELECTOR = By.xpath(
            "//label[@for='roomId']/ancestor::div[contains(@class,'ant-form-item')]//div[contains(@class,'ant-select-selector')]");
    private static final By ROOM_NAME_INPUT = By.xpath("//input[@id='roomId']");

    private static final By ROOM_CHARGE_TEXT = By.xpath(
            "//span[normalize-space()='Room Charge (Per Day):']/following-sibling::span[contains(@class,'bed-master-charge-text')]");

    private static final By BUILDING_INPUT = By.xpath("//input[@id='srchBuilding']");
    private static final By WING_INPUT = By.xpath("//input[@id='srchWing']");
    private static final By FLOOR_INPUT = By.xpath("//input[@id='srchFloor']");
    private static final By BED_NAME_INPUT = By.xpath("//input[@id='srchBedName']");

    private static final By CREATE_BED_BTN = By.xpath(
            "//div[contains(@class,'bed-master-submit-row')]//button[@type='submit' and .//span[normalize-space()='Create Bed']]");
    private static final By CANCEL_BTN = By.xpath(
            "//div[contains(@class,'bed-master-submit-row')]//button[@type='button' and .//span[normalize-space()='Cancel']]");

    // ---------- Verified Create Room Modal Locators (Scoped to Modal/Dialog/Drawer) ----------
    private static final String MODAL_SCOPE =
            "//*[contains(@class,'ant-modal') or @role='dialog' or contains(@class,'ant-drawer-content')]";
    private static final By MODAL_CONTAINER = By.cssSelector(
            ".ant-modal, .ant-modal-wrap:not([style*='display: none']), .ant-modal-content, [role='dialog'], .ant-drawer-content");
    private static final By MODAL_FIELD_INDICATORS = By.xpath(
            MODAL_SCOPE + "//input[@id='srchRoomName' or @id='srchBuilding' or @id='srchWing' or @id='srchFloor' or @id='floor'] | "
            + MODAL_SCOPE + "//label[contains(normalize-space(),'Room Charge') or normalize-space()='Building' or normalize-space()='Wing' or normalize-space()='Floor' or normalize-space()='Room Name']");

    private static final By MODAL_LOCATION_ANT_SELECT = By.xpath(
            MODAL_SCOPE + "//label[@for='oid' or @title='Location' or starts-with(normalize-space(),'Location')]/ancestor::div[contains(@class,'ant-form-item')][1]//div[contains(@class,'ant-select-selector')] | "
            + MODAL_SCOPE + "//input[@id='oid' or contains(translate(@id,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'location')]/ancestor::div[contains(@class,'ant-select')][1]//div[contains(@class,'ant-select-selector')] | "
            + MODAL_SCOPE + "//span[contains(@class,'ant-select-selection-placeholder') and contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'location')]/ancestor::div[contains(@class,'ant-select-selector')][1]");
    private static final By MODAL_LOCATION_NATIVE_SELECT = By.xpath(
            MODAL_SCOPE + "//label[@for='oid' or @title='Location' or starts-with(normalize-space(),'Location')]/ancestor::div[contains(@class,'ant-form-item') or self::div][1]//select | "
            + MODAL_SCOPE + "//select[@id='oid' or contains(translate(@id,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'location') or contains(translate(@name,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'location') or contains(translate(@name,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'oid')]");

    private static final By MODAL_ROOM_TYPE_ANT_SELECT = By.xpath(
            MODAL_SCOPE + "//label[@for='roomtype' or @title='Room Type' or starts-with(normalize-space(),'Room Type')]/ancestor::div[contains(@class,'ant-form-item')][1]//div[contains(@class,'ant-select-selector')] | "
            + MODAL_SCOPE + "//input[@id='roomtype' or contains(translate(@id,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'roomtype')]/ancestor::div[contains(@class,'ant-select')][1]//div[contains(@class,'ant-select-selector')] | "
            + MODAL_SCOPE + "//span[contains(@class,'ant-select-selection-placeholder') and contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'room type')]/ancestor::div[contains(@class,'ant-select-selector')][1]");
    private static final By MODAL_ROOM_TYPE_NATIVE_SELECT = By.xpath(
            MODAL_SCOPE + "//label[@for='roomtype' or @title='Room Type' or starts-with(normalize-space(),'Room Type')]/ancestor::div[contains(@class,'ant-form-item') or self::div][1]//select | "
            + MODAL_SCOPE + "//select[@id='roomtype' or contains(translate(@id,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'roomtype') or contains(translate(@name,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'roomtype')]");

    private static final By MODAL_ANY_ANT_SELECT = By.xpath(MODAL_SCOPE + "//div[contains(@class,'ant-select-selector')]");
    private static final By MODAL_ANY_NATIVE_SELECT = By.xpath(MODAL_SCOPE + "//select");

    private static final By MODAL_ROOM_CHARGE_INPUT = By.xpath(
            MODAL_SCOPE + "//label[@title='Room Charge (Per Day)' or contains(normalize-space(),'Room Charge')]/ancestor::div[contains(@class,'ant-form-item')][1]//input | "
            + MODAL_SCOPE + "//input[contains(translate(@placeholder,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'charge')]");
    private static final By MODAL_BUILDING_INPUT = By.xpath(
            MODAL_SCOPE + "//input[@id='srchBuilding'] | "
            + MODAL_SCOPE + "//label[normalize-space()='Building' or starts-with(normalize-space(),'Building')]/ancestor::div[contains(@class,'ant-form-item')][1]//input | "
            + MODAL_SCOPE + "//input[contains(translate(@placeholder,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'building')]");
    private static final By MODAL_WING_INPUT = By.xpath(
            MODAL_SCOPE + "//input[@id='srchWing'] | "
            + MODAL_SCOPE + "//label[normalize-space()='Wing' or starts-with(normalize-space(),'Wing')]/ancestor::div[contains(@class,'ant-form-item')][1]//input | "
            + MODAL_SCOPE + "//input[contains(translate(@placeholder,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'wing')]");
    private static final By MODAL_FLOOR_INPUT = By.xpath(
            MODAL_SCOPE + "//input[@id='floor' or @id='srchFloor'] | "
            + MODAL_SCOPE + "//label[normalize-space()='Floor' or starts-with(normalize-space(),'Floor')]/ancestor::div[contains(@class,'ant-form-item')][1]//input | "
            + MODAL_SCOPE + "//input[contains(translate(@placeholder,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'floor')]");
    private static final By MODAL_ROOM_NAME_INPUT = By.xpath(
            MODAL_SCOPE + "//input[@id='srchRoomName'] | "
            + MODAL_SCOPE + "//label[normalize-space()='Room Name' or starts-with(normalize-space(),'Room Name')]/ancestor::div[contains(@class,'ant-form-item')][1]//input | "
            + MODAL_SCOPE + "//input[contains(translate(@placeholder,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'room name')]");
    private static final By MODAL_CREATE_ROOM_BTN = By.xpath(
            MODAL_SCOPE + "//button[@type='submit' and .//span[normalize-space()='Save Room']] | "
            + MODAL_SCOPE + "//button[.//span[normalize-space()='Save Room']]");
    private static final By MODAL_CANCEL_BTN = By.xpath(
            MODAL_SCOPE + "//button[@type='button' and .//span[normalize-space()='Cancel']] | "
            + MODAL_SCOPE + "//button[.//span[normalize-space()='Cancel'] or normalize-space()='Cancel']");

    // ---------- Dynamic Ant Design Dropdown, Validation & Feedback Locators ----------
    private static final By VISIBLE_DROPDOWN_POPUP = By.cssSelector(".ant-select-dropdown:not(.ant-select-dropdown-hidden)");
    private static final By ROOM_NAME_VISIBLE_DROPDOWN_POPUP = By.xpath(
            "//div[contains(@class,'ant-select-dropdown') and not(contains(@class,'ant-select-dropdown-hidden')) and .//*[@id='roomId_list']]");
    private static final By DROPDOWN_OPTION_ITEMS = By.cssSelector(".ant-select-item-option");
    private static final By CREATE_ROOM_TRIGGER_IN_POPUP = By.xpath(
            ".//button[.//span[normalize-space()='Create Room']]");

    private static final By PAGE_FORM_VALIDATION_ERRORS = By.xpath(
            "//div[contains(@class,'ant-form-item-explain-error') and not(ancestor::div[contains(@class,'ant-modal')])][normalize-space()!='']");
    private static final String PAGE_FIELD_VALIDATION_ERROR_XPATH =
            "//label[@for='%s' and not(ancestor::div[contains(@class,'ant-modal')])]"
            + "/ancestor::div[contains(@class,'ant-form-item')][1]"
            + "//div[contains(@class,'ant-form-item-explain-error')][normalize-space()!='']";
    private static final By MODAL_VALIDATION_ERRORS = By.xpath(
            MODAL_SCOPE + "//div[contains(@class,'ant-form-item-explain-error')][normalize-space()!='']");
    private static final By TOAST_MESSAGE = By.cssSelector(".ant-message-notice, .ant-notification-notice");
    private static final By ERROR_FEEDBACK_NOTICE = By.cssSelector(
            ".ant-message-error, .ant-message-warning, .ant-notification-notice-error, .ant-notification-notice-warning, .ant-alert-error, .ant-alert-warning");
    private static final By LOCATION_SELECT_CONTAINER = By.xpath(
            "//label[@for='oid']/ancestor::div[contains(@class,'ant-form-item')]//div[contains(@class,'ant-select')][1]");

    private static final String PAGE_REFRESH_MARKER_KEY = "__bedManagementNoRefreshToken";

    private final WebDriver driver;

    public CreateNewBedPage(WebDriver driver) {
        if (driver == null) {
            throw new IllegalArgumentException(
                    "WebDriver is NULL. Initialize driver before creating CreateNewBedPage.");
        }
        this.driver = driver;
        PageFactory.initElements(driver, this);
    }

    // ---------- Explicit Wait & Utility Helpers ----------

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

    private void clearAndType(By locator, String value) {
        WebElement input = waitVisible(locator);
        scrollIntoView(input);
        try {
            input.click();
        } catch (ElementClickInterceptedException e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", input);
        }
        input.sendKeys(Keys.chord(selectAllModifier(), "a"), Keys.BACK_SPACE);
        if (value != null && !value.isEmpty()) {
            input.sendKeys(value);
        }
    }

    private boolean isElementVisibleNow(By locator) {
        List<WebElement> elements = driver.findElements(locator);
        for (WebElement el : elements) {
            try {
                if (el.isDisplayed()) {
                    return true;
                }
            } catch (StaleElementReferenceException ignored) {
                // Element re-rendered; ignore and inspect remaining candidates
            }
        }
        return false;
    }

    // ---------- Ant Design Select Helpers ----------

    /**
     * Clicks the given {@code .ant-select-selector} element and explicitly waits
     * for the active visible {@code .ant-select-dropdown:not(.ant-select-dropdown-hidden)}
     * popup to render.
     */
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

    /**
     * Selects an Ant Design option by visible text / {@code title} attribute from
     * the currently open visible dropdown popup.
     */
    private String selectAntDropdownOption(By selectorLocator, By searchInputLocator, String optionText) {
        openAntSelectAndGetPopup(selectorLocator);

        // If the underlying input supports search typing, filter virtualized lists
        if (searchInputLocator != null) {
            List<WebElement> inputs = driver.findElements(searchInputLocator);
            if (!inputs.isEmpty()) {
                WebElement input = inputs.get(0);
                String readOnly = input.getDomProperty("readOnly");
                if (!"true".equalsIgnoreCase(readOnly)) {
                    try {
                        input.sendKeys(Keys.chord(selectAllModifier(), "a"), Keys.BACK_SPACE);
                        input.sendKeys(optionText);
                    } catch (Exception ignored) {
                        // Non-editable combobox; proceed with clicking visible option directly
                    }
                }
            }
        }

        WebElement matchedOption = waitExplicit().until(d -> {
            List<WebElement> popups = d.findElements(VISIBLE_DROPDOWN_POPUP);
            for (int i = popups.size() - 1; i >= 0; i--) {
                WebElement popup = popups.get(i);
                try {
                    if (!popup.isDisplayed()) {
                        continue;
                    }
                    List<WebElement> options = popup.findElements(DROPDOWN_OPTION_ITEMS);
                    WebElement partialMatch = null;
                    for (WebElement opt : options) {
                        String text = extractOptionLabel(opt);
                        if (text.equalsIgnoreCase(optionText.trim())) {
                            return opt;
                        }
                        if (partialMatch == null && text.toLowerCase(Locale.ROOT).contains(optionText.trim().toLowerCase(Locale.ROOT))) {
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
        clickDropdownOption(matchedOption);
        waitForDropdownPopupToClose();
        return chosenLabel;
    }

    /**
     * Opens an Ant Design Select dropdown and chooses the first non-placeholder,
     * non-action (i.e. not "+ Create Room") option.
     */
    private String selectFirstValidAntOption(By selectorLocator) {
        openAntSelectAndGetPopup(selectorLocator);

        WebElement firstValidOption = waitExplicit().until(d -> {
            List<WebElement> popups = d.findElements(VISIBLE_DROPDOWN_POPUP);
            for (int i = popups.size() - 1; i >= 0; i--) {
                WebElement popup = popups.get(i);
                try {
                    if (!popup.isDisplayed()) {
                        continue;
                    }
                    List<WebElement> options = popup.findElements(DROPDOWN_OPTION_ITEMS);
                    for (WebElement opt : options) {
                        String label = extractOptionLabel(opt);
                        if (!isPlaceholderOrActionOption(label)) {
                            return opt;
                        }
                    }
                } catch (StaleElementReferenceException ignored) {
                    // Retry on next poll
                }
            }
            return null;
        });

        String chosenLabel = extractOptionLabel(firstValidOption);
        clickDropdownOption(firstValidOption);
        waitForDropdownPopupToClose();
        return chosenLabel;
    }

    private void clickDropdownOption(WebElement option) {
        scrollIntoView(option);
        try {
            option.click();
        } catch (ElementClickInterceptedException | StaleElementReferenceException e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", option);
        }
    }

    private void waitForDropdownPopupToClose() {
        try {
            waitShort(5).until(d -> {
                List<WebElement> popups = d.findElements(VISIBLE_DROPDOWN_POPUP);
                for (WebElement popup : popups) {
                    try {
                        if (popup.isDisplayed()) {
                            return false;
                        }
                    } catch (StaleElementReferenceException ignored) {
                        // Gone from DOM
                    }
                }
                return true;
            });
        } catch (TimeoutException ignored) {
            // Popup remained open (e.g., multi-select or slow close transition)
        }
    }

    private void closeOpenDropdownWithEscape() {
        try {
            driver.switchTo().activeElement().sendKeys(Keys.ESCAPE);
        } catch (Exception ignored) {
            // Best-effort close
        }
        waitForDropdownPopupToClose();
    }

    private String extractOptionLabel(WebElement option) {
        String title = option.getDomAttribute("title");
        if (title != null && !title.trim().isEmpty()) {
            return title.trim();
        }
        return option.getText().trim();
    }

    private boolean isPlaceholderOrActionOption(String label) {
        if (label == null || label.isEmpty()) {
            return true;
        }
        String normalized = label.trim().toLowerCase(Locale.ROOT);
        return normalized.equals("select")
                || normalized.equals("select one")
                || normalized.equals("all")
                || normalized.startsWith("select ")
                || normalized.contains("create room");
    }

    private String getSelectedTextFromSelector(By selectorLocator) {
        WebElement selector = waitVisible(selectorLocator);
        List<WebElement> selected = selector.findElements(By.cssSelector(".ant-select-selection-item"));
        if (!selected.isEmpty()) {
            return selected.get(0).getText().trim();
        }
        return "";
    }

    // ---------- Navigation ----------

    /**
     * Ensures the user is in the authenticated dashboard/app shell before
     * interacting with the sidebar menu.
     */
    private void ensureLoggedInOnAppShell() {
        String currentUrl = driver.getCurrentUrl();
        if (currentUrl != null && currentUrl.toLowerCase(Locale.ROOT).contains("/login")) {
            throw new IllegalStateException(
                    "User is not logged in on the dashboard/app shell. Current URL: " + currentUrl);
        }
        waitVisible(PRACTICE_DETAILS_MENU);
    }

    /**
     * Clicks Practice Details (if not already expanded) and then clicks the
     * "Bed Mangement" child menu item inside the active session.
     */
    private void openBedManagementFromSidebar() {
        ensureLoggedInOnAppShell();
        if (!isElementVisibleNow(BED_MANAGEMENT_SUBMENU)) {
            safeClick(PRACTICE_DETAILS_MENU);
            waitVisible(BED_MANAGEMENT_SUBMENU);
        }
        safeClick(BED_MANAGEMENT_SUBMENU);
    }

    /**
     * Navigates to the Create New Bed screen strictly through the sidebar UI
     * ("Practice Details" -> "Bed Mangement") without issuing a direct URL jump
     * that would redirect to login.
     */
    public void navigateToCreateNewBed() {
        if (isCreateNewBedFormLoaded()) {
            return;
        }

        openBedManagementFromSidebar();

        waitExplicit().until(d ->
                isCreateNewBedFormLoaded() || isElementVisibleNow(CREATE_NEW_BED_NAV_TRIGGER));

        if (!isCreateNewBedFormLoaded() && isElementVisibleNow(CREATE_NEW_BED_NAV_TRIGGER)) {
            safeClick(CREATE_NEW_BED_NAV_TRIGGER);
        }

        waitForCreateNewBedFormReady();
    }

    public void waitForCreateNewBedFormReady() {
        waitVisible(LOCATION_DROPDOWN_SELECTOR);
        waitVisible(BED_NAME_INPUT);
        waitVisible(CREATE_BED_BTN);
    }

    public boolean isCreateNewBedFormLoaded() {
        return isElementVisibleNow(CREATE_BED_BTN)
                && isElementVisibleNow(BED_NAME_INPUT)
                && isElementVisibleNow(LOCATION_DROPDOWN_SELECTOR);
    }

    // ---------- Initial UI State Verifications ----------

    public boolean isBuildingReadOnly() {
        return isInputReadOnlyOrDisabled(BUILDING_INPUT);
    }

    public boolean isWingReadOnly() {
        return isInputReadOnlyOrDisabled(WING_INPUT);
    }

    public boolean isFloorReadOnly() {
        return isInputReadOnlyOrDisabled(FLOOR_INPUT);
    }

    private boolean isInputReadOnlyOrDisabled(By locator) {
        WebElement input = waitVisible(locator);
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

    public String getRoomChargeText() {
        return waitVisible(ROOM_CHARGE_TEXT).getText().trim();
    }

    public boolean areMandatoryFieldsVisible() {
        return isElementVisibleNow(LOCATION_DROPDOWN_SELECTOR)
                && isElementVisibleNow(ROOM_TYPE_DROPDOWN_SELECTOR)
                && isElementVisibleNow(ROOM_NAME_DROPDOWN_SELECTOR)
                && isElementVisibleNow(BED_NAME_INPUT);
    }

    public boolean areCreateAndCancelButtonsVisible() {
        return isElementVisibleNow(CREATE_BED_BTN) && isElementVisibleNow(CANCEL_BTN);
    }

    // ---------- Create New Bed Form Actions ----------

    public String selectLocation(String locationName) {
        return selectAntDropdownOption(LOCATION_DROPDOWN_SELECTOR, LOCATION_INPUT, locationName);
    }

    public String selectFirstAvailableLocation() {
        return selectFirstValidAntOption(LOCATION_DROPDOWN_SELECTOR);
    }

    public String selectRoomType(String roomTypeName) {
        return selectAntDropdownOption(ROOM_TYPE_DROPDOWN_SELECTOR, ROOM_TYPE_INPUT, roomTypeName);
    }

    public String selectFirstAvailableRoomType() {
        return selectFirstValidAntOption(ROOM_TYPE_DROPDOWN_SELECTOR);
    }

    public String selectRoomName(String roomName) {
        return selectAntDropdownOption(ROOM_NAME_DROPDOWN_SELECTOR, ROOM_NAME_INPUT, roomName);
    }

    public String selectFirstAvailableRoomName() {
        return selectFirstValidAntOption(ROOM_NAME_DROPDOWN_SELECTOR);
    }

    public void enterBedName(String bedName) {
        clearAndType(BED_NAME_INPUT, bedName);
    }

    /**
     * Clears the Bed Name input and types the exact raw value (including
     * whitespace-only or boundary-length strings) without trimming.
     */
    public void enterBedNameRaw(String rawBedName) {
        clearAndType(BED_NAME_INPUT, rawBedName);
    }

    public String getBedNameValue() {
        String val = waitVisible(BED_NAME_INPUT).getDomProperty("value");
        return val == null ? "" : val.trim();
    }

    public String getBedNameRawValue() {
        String val = waitVisible(BED_NAME_INPUT).getDomProperty("value");
        return val == null ? "" : val;
    }

    /**
     * Attempts to clear a pre-selected Location dropdown using Ant Design's
     * clear icon ({@code .ant-select-clear}) when available. Returns true if
     * Location is empty afterward.
     */
    public boolean clearLocationIfSelected() {
        if (getSelectedLocationText().isEmpty()) {
            return true;
        }
        try {
            WebElement container = waitVisible(LOCATION_SELECT_CONTAINER);
            moveToElement(container);
            List<WebElement> clearBtns = container.findElements(By.cssSelector(".ant-select-clear"));
            if (!clearBtns.isEmpty()) {
                clickElementSafely(clearBtns.get(0));
                waitShort(5).until(d -> getSelectedLocationText().isEmpty());
            }
        } catch (Exception ignored) {
            // Dropdown may not enable allowClear
        }
        return getSelectedLocationText().isEmpty();
    }

    /**
     * Waits explicitly for Building, Wing, Floor, or Room Charge (Per Day) to
     * auto-populate dynamically after selecting a Room Name.
     */
    public boolean waitForRoomDetailsPopulated(String initialChargeText) {
        try {
            return Boolean.TRUE.equals(waitExplicit().until(d ->
                    !getBuildingValue().isEmpty()
                            || !getWingValue().isEmpty()
                            || !getFloorValue().isEmpty()
                            || (!getRoomChargeText().isEmpty() && !getRoomChargeText().equals(initialChargeText))));
        } catch (TimeoutException e) {
            return false;
        }
    }

    public String getBuildingValue() {
        String val = waitVisible(BUILDING_INPUT).getDomProperty("value");
        return val == null ? "" : val.trim();
    }

    public String getWingValue() {
        String val = waitVisible(WING_INPUT).getDomProperty("value");
        return val == null ? "" : val.trim();
    }

    public String getFloorValue() {
        String val = waitVisible(FLOOR_INPUT).getDomProperty("value");
        return val == null ? "" : val.trim();
    }

    public String getSelectedLocationText() {
        return getSelectedTextFromSelector(LOCATION_DROPDOWN_SELECTOR);
    }

    public String getSelectedRoomTypeText() {
        return getSelectedTextFromSelector(ROOM_TYPE_DROPDOWN_SELECTOR);
    }

    public String getSelectedRoomNameText() {
        return getSelectedTextFromSelector(ROOM_NAME_DROPDOWN_SELECTOR);
    }

    public void clickCreateBed() {
        safeClick(CREATE_BED_BTN);
    }

    /**
     * Submits the Create New Bed form and explicitly waits until creation
     * completes (toast/success notice, redirect away from Create New Bed, or
     * Bed Name field reset) without using {@code Thread.sleep}.
     */
    public boolean submitBedAndWaitForCreation() {
        String bedNameBeforeSubmit = getBedNameValue();
        safeClick(CREATE_BED_BTN);

        return Boolean.TRUE.equals(waitExplicit().until(d -> {
            if (!getVisibleFormValidationErrors().isEmpty() || isErrorFeedbackDisplayed()) {
                return Boolean.FALSE;
            }
            if (isElementVisibleNow(TOAST_MESSAGE)) {
                return Boolean.TRUE;
            }
            if (!isCreateNewBedFormLoaded()) {
                return Boolean.TRUE;
            }
            String currentBedName = getBedNameValue();
            if (!bedNameBeforeSubmit.isEmpty() && currentBedName.isEmpty()) {
                return Boolean.TRUE;
            }
            return null;
        }));
    }

    /**
     * Waits explicitly for Create Bed submission to be rejected via inline
     * Ant Design validation or an error/duplicate toast/alert while remaining
     * on the Create New Bed page.
     */
    public boolean waitForCreateBedRejection() {
        try {
            return Boolean.TRUE.equals(waitShort(10).until(d -> {
                if (!getVisibleFormValidationErrors().isEmpty() || isErrorFeedbackDisplayed()) {
                    return Boolean.TRUE;
                }
                if (!isCreateNewBedFormLoaded()) {
                    return Boolean.FALSE;
                }
                return null;
            }));
        } catch (TimeoutException e) {
            return false;
        }
    }

    public boolean isErrorFeedbackDisplayed() {
        if (isElementVisibleNow(ERROR_FEEDBACK_NOTICE)) {
            return true;
        }
        String toast = getVisibleToastTextNow().toLowerCase(Locale.ROOT);
        return !toast.isEmpty() && (toast.contains("exist")
                || toast.contains("duplicate")
                || toast.contains("already")
                || toast.contains("taken")
                || toast.contains("invalid")
                || toast.contains("error")
                || toast.contains("fail")
                || toast.contains("required")
                || toast.contains("must")
                || toast.contains("cannot")
                || toast.contains("exceed")
                || toast.contains("limit")
                || toast.contains("negative")
                || toast.contains("greater"));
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
        for (WebElement el : driver.findElements(ERROR_FEEDBACK_NOTICE)) {
            try {
                if (el.isDisplayed()) {
                    String text = el.getText().trim();
                    if (!text.isEmpty() && sb.indexOf(text) < 0) {
                        if (sb.length() > 0) {
                            sb.append(" | ");
                        }
                        sb.append(text);
                    }
                }
            } catch (StaleElementReferenceException ignored) {
                // Skip stale alert
            }
        }
        return sb.toString();
    }

    public void clickCancel() {
        safeClick(CANCEL_BTN);
    }

    // ---------- Inline Validation Helpers ----------

    /**
     * Waits explicitly for at least one inline Ant Design validation message to
     * become visible on the Create New Bed form and returns all visible error texts.
     */
    public List<String> waitForAndGetFormValidationErrors() {
        return waitExplicit().until(d -> {
            List<String> errors = getVisibleFormValidationErrors();
            return errors.isEmpty() ? null : errors;
        });
    }

    public List<String> getVisibleFormValidationErrors() {
        List<String> messages = new ArrayList<>();
        List<WebElement> errorEls = driver.findElements(PAGE_FORM_VALIDATION_ERRORS);
        for (WebElement el : errorEls) {
            try {
                if (el.isDisplayed()) {
                    String text = el.getText().trim();
                    if (!text.isEmpty()) {
                        messages.add(text);
                    }
                }
            } catch (StaleElementReferenceException ignored) {
                // Element removed during validation clear
            }
        }
        return messages;
    }

    public String getFieldValidationError(String fieldForId) {
        By fieldError = By.xpath(String.format(PAGE_FIELD_VALIDATION_ERROR_XPATH, fieldForId));
        List<WebElement> els = driver.findElements(fieldError);
        for (WebElement el : els) {
            try {
                if (el.isDisplayed()) {
                    return el.getText().trim();
                }
            } catch (StaleElementReferenceException ignored) {
                // Ignored
            }
        }
        return "";
    }

    /**
     * Waits explicitly until all visible inline validation errors on the Create New
     * Bed form have cleared.
     */
    public boolean waitForFormValidationErrorsToClear() {
        try {
            return waitExplicit().until(d -> getVisibleFormValidationErrors().isEmpty());
        } catch (TimeoutException e) {
            return false;
        }
    }

    // ---------- Create Room Modal Actions (Scoped to Modal) ----------

    /**
     * Stamps a marker on {@code window} so tests can prove no full-page refresh
     * occurred during the Create Room modal workflow.
     */
    public String markPageSessionToken() {
        String token = "bed-session-" + System.nanoTime();
        ((JavascriptExecutor) driver).executeScript(
                "window[arguments[0]] = arguments[1];", PAGE_REFRESH_MARKER_KEY, token);
        return token;
    }

    public boolean isPageSessionTokenIntact(String expectedToken) {
        Object actual = ((JavascriptExecutor) driver).executeScript(
                "return window[arguments[0]] || null;", PAGE_REFRESH_MARKER_KEY);
        return expectedToken != null && expectedToken.equals(actual);
    }

    /**
     * Ensures Location and Room Type are selected on Create New Bed (which scope
     * the Room Name dropdown), opens the Room Name Ant Design dropdown, waits
     * for the visible popup (preferring the popup containing {@code #roomId_list}),
     * clicks the footer {@code Create Room} button inside it (with JS click
     * fallback), and waits for any visible modal/dialog/drawer container or modal
     * form field to appear.
     */
    public void openCreateRoomModalFromRoomNameDropdown() {
        ensureLocationAndRoomTypeSelected();
        openAntSelectAndGetPopup(ROOM_NAME_DROPDOWN_SELECTOR);

        WebElement createRoomButton = waitExplicit().until(d -> {
            // 1. Prefer the visible popup specifically owning #roomId_list
            WebElement btn = findVisibleCreateRoomButtonInPopups(d.findElements(ROOM_NAME_VISIBLE_DROPDOWN_POPUP));
            if (btn != null) {
                return btn;
            }
            // 2. Fallback to any visible non-hidden Ant Design dropdown popup
            return findVisibleCreateRoomButtonInPopups(d.findElements(VISIBLE_DROPDOWN_POPUP));
        });

        scrollIntoView(createRoomButton);
        try {
            waitShort(5).until(ExpectedConditions.elementToBeClickable(createRoomButton)).click();
        } catch (Exception e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", createRoomButton);
        }

        // If native click closed the dropdown before firing React onClick, trigger JS click if still visible
        if (!isCreateRoomModalOpen()) {
            try {
                waitShort(2).until(d -> isCreateRoomModalOpen());
            } catch (TimeoutException ignored) {
                WebElement retryBtn = findVisibleCreateRoomButtonInPopups(driver.findElements(ROOM_NAME_VISIBLE_DROPDOWN_POPUP));
                if (retryBtn == null) {
                    retryBtn = findVisibleCreateRoomButtonInPopups(driver.findElements(VISIBLE_DROPDOWN_POPUP));
                }
                if (retryBtn != null) {
                    ((JavascriptExecutor) driver).executeScript("arguments[0].click();", retryBtn);
                }
            }
        }

        waitForCreateRoomModalVisible();
    }

    /**
     * Ensures Location and Room Type are selected on the Create New Bed form so
     * that cascading Room Name options and the Create Room modal have valid scope.
     */
    public void ensureLocationAndRoomTypeSelected() {
        if (getSelectedLocationText().isEmpty()) {
            selectFirstAvailableLocation();
        }
        if (getSelectedRoomTypeText().isEmpty()) {
            selectFirstAvailableRoomType();
        }
    }

    private WebElement findVisibleCreateRoomButtonInPopups(List<WebElement> popups) {
        for (int i = popups.size() - 1; i >= 0; i--) {
            WebElement popup = popups.get(i);
            try {
                if (!popup.isDisplayed()) {
                    continue;
                }
                List<WebElement> buttons = popup.findElements(CREATE_ROOM_TRIGGER_IN_POPUP);
                for (WebElement button : buttons) {
                    if (button.isDisplayed()) {
                        return button;
                    }
                }
            } catch (StaleElementReferenceException ignored) {
                // Retry on next poll
            }
        }
        return null;
    }

    public void waitForCreateRoomModalVisible() {
        waitExplicit().until(d -> isCreateRoomModalOpen());
    }

    public boolean isCreateRoomModalOpen() {
        return isElementVisibleNow(MODAL_CONTAINER)
                || isElementVisibleNow(MODAL_FIELD_INDICATORS)
                || isElementVisibleNow(MODAL_ROOM_NAME_INPUT)
                || isElementVisibleNow(MODAL_CREATE_ROOM_BTN);
    }

    /**
     * Locates the Location dropdown inside the open Create Room modal/dialog
     * (supporting Ant Design Select and native {@code <select>}). If Location is
     * already pre-selected/disabled or inherited without a separate editable
     * dropdown in the modal, returns the active Location gracefully without
     * timing out so the room form can proceed to submission.
     */
    public String selectModalLocation(String locationName) {
        waitForCreateRoomModalVisible();
        try {
            return selectModalDropdown(
                    MODAL_LOCATION_ANT_SELECT,
                    MODAL_LOCATION_NATIVE_SELECT,
                    0,
                    locationName,
                    true,
                    waitShort(4));
        } catch (TimeoutException notPresentOrNonSelectable) {
            return getSelectedLocationText();
        }
    }

    /**
     * Ensures Room Type is selected inside the open Create Room modal/dialog if
     * a Room Type dropdown is present (supporting both Ant Design Select and
     * native {@code <select>}). If pre-selected/disabled or omitted from the
     * modal, returns the currently selected Room Type cleanly without timing out.
     */
    public String selectModalRoomType(String roomTypeName) {
        waitForCreateRoomModalVisible();
        try {
            return selectModalDropdown(
                    MODAL_ROOM_TYPE_ANT_SELECT,
                    MODAL_ROOM_TYPE_NATIVE_SELECT,
                    1,
                    roomTypeName,
                    true,
                    waitShort(4));
        } catch (TimeoutException notPresentInModal) {
            return getSelectedRoomTypeText();
        }
    }

    private String selectModalDropdown(
            By antSelectLocator,
            By nativeSelectLocator,
            int fallbackSelectIndex,
            String desiredOption,
            boolean keepValidPreselected,
            WebDriverWait locatorWait) {

        WebElement control = locatorWait.until(d -> {
            WebElement el = findFirstVisibleElement(antSelectLocator);
            if (el != null) {
                return el;
            }
            el = findFirstVisibleElement(nativeSelectLocator);
            if (el != null) {
                return el;
            }
            List<WebElement> allAnt = findAllVisibleElements(MODAL_ANY_ANT_SELECT);
            if (fallbackSelectIndex < allAnt.size()) {
                return allAnt.get(fallbackSelectIndex);
            }
            List<WebElement> allNative = findAllVisibleElements(MODAL_ANY_NATIVE_SELECT);
            if (fallbackSelectIndex < allNative.size()) {
                return allNative.get(fallbackSelectIndex);
            }
            return null;
        });

        if ("select".equalsIgnoreCase(control.getTagName())) {
            return selectNativeDropdownOption(control, desiredOption, keepValidPreselected);
        }
        return selectAntDropdownElement(control, desiredOption, keepValidPreselected);
    }

    private String selectNativeDropdownOption(WebElement selectElement, String desiredOption, boolean keepValidPreselected) {
        Select select = new Select(selectElement);
        String current = select.getFirstSelectedOption() == null ? "" : select.getFirstSelectedOption().getText().trim();

        if ((desiredOption == null || desiredOption.trim().isEmpty())
                && keepValidPreselected
                && !isPlaceholderOrActionOption(current)) {
            return current;
        }

        List<WebElement> options = select.getOptions();
        if (desiredOption != null && !desiredOption.trim().isEmpty()) {
            String target = desiredOption.trim();
            for (WebElement opt : options) {
                String label = opt.getText().trim();
                if (label.equalsIgnoreCase(target)) {
                    select.selectByVisibleText(opt.getText());
                    return label;
                }
            }
            for (WebElement opt : options) {
                String label = opt.getText().trim();
                if (label.toLowerCase(Locale.ROOT).contains(target.toLowerCase(Locale.ROOT))) {
                    select.selectByVisibleText(opt.getText());
                    return label;
                }
            }
        }

        for (WebElement opt : options) {
            String label = opt.getText().trim();
            if (!isPlaceholderOrActionOption(label)) {
                select.selectByVisibleText(opt.getText());
                return label;
            }
        }
        return current;
    }

    private String selectAntDropdownElement(WebElement selectorElement, String desiredOption, boolean keepValidPreselected) {
        String current = getSelectedTextFromElement(selectorElement);
        boolean isDisabled = isAntSelectDisabled(selectorElement);

        if (isDisabled && !isPlaceholderOrActionOption(current)) {
            return current;
        }
        if ((desiredOption == null || desiredOption.trim().isEmpty())
                && keepValidPreselected
                && !isPlaceholderOrActionOption(current)) {
            return current;
        }

        clickElementSafely(selectorElement);
        waitExplicit().until(d -> {
            List<WebElement> popups = d.findElements(VISIBLE_DROPDOWN_POPUP);
            for (int i = popups.size() - 1; i >= 0; i--) {
                try {
                    if (popups.get(i).isDisplayed()) {
                        return popups.get(i);
                    }
                } catch (StaleElementReferenceException ignored) {
                    // Retry
                }
            }
            return null;
        });

        WebElement chosenOption = waitExplicit().until(d -> {
            List<WebElement> popups = d.findElements(VISIBLE_DROPDOWN_POPUP);
            for (int i = popups.size() - 1; i >= 0; i--) {
                WebElement popup = popups.get(i);
                try {
                    if (!popup.isDisplayed()) {
                        continue;
                    }
                    List<WebElement> options = popup.findElements(DROPDOWN_OPTION_ITEMS);
                    if (desiredOption != null && !desiredOption.trim().isEmpty()) {
                        String target = desiredOption.trim();
                        WebElement partialMatch = null;
                        for (WebElement opt : options) {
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
                    } else {
                        for (WebElement opt : options) {
                            String label = extractOptionLabel(opt);
                            if (!isPlaceholderOrActionOption(label)) {
                                return opt;
                            }
                        }
                    }
                } catch (StaleElementReferenceException ignored) {
                    // Retry on next poll
                }
            }
            return null;
        });

        String chosenLabel = extractOptionLabel(chosenOption);
        clickDropdownOption(chosenOption);
        waitForDropdownPopupToClose();
        return chosenLabel;
    }

    private boolean isAntSelectDisabled(WebElement selectorElement) {
        try {
            List<WebElement> disabledAncestors = selectorElement.findElements(
                    By.xpath("./ancestor::div[contains(@class,'ant-select-disabled')]"));
            return !disabledAncestors.isEmpty();
        } catch (Exception ignored) {
            return false;
        }
    }

    private String getSelectedTextFromElement(WebElement selectorElement) {
        try {
            List<WebElement> selected = selectorElement.findElements(By.cssSelector(".ant-select-selection-item"));
            if (!selected.isEmpty()) {
                return selected.get(0).getText().trim();
            }
        } catch (StaleElementReferenceException ignored) {
            // Ignored
        }
        return "";
    }

    private WebElement findFirstVisibleElement(By locator) {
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

    private List<WebElement> findAllVisibleElements(By locator) {
        List<WebElement> visible = new ArrayList<>();
        for (WebElement el : driver.findElements(locator)) {
            try {
                if (el.isDisplayed()) {
                    visible.add(el);
                }
            } catch (StaleElementReferenceException ignored) {
                // Skip stale element
            }
        }
        return visible;
    }

    private void clickElementSafely(WebElement element) {
        scrollIntoView(element);
        try {
            element.click();
        } catch (ElementClickInterceptedException | StaleElementReferenceException e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
        }
    }

    private void clearAndTypeVisibleModalInput(By locator, String value) {
        WebElement input = waitExplicit().until(d -> findFirstVisibleElement(locator));
        scrollIntoView(input);
        try {
            input.click();
        } catch (ElementClickInterceptedException e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", input);
        }
        input.sendKeys(Keys.chord(selectAllModifier(), "a"), Keys.BACK_SPACE);
        if (value != null && !value.isEmpty()) {
            input.sendKeys(value);
        }
    }

    public void enterModalRoomCharge(String charge) {
        if (charge != null && !charge.trim().isEmpty()) {
            clearAndTypeVisibleModalInput(MODAL_ROOM_CHARGE_INPUT, charge);
        }
    }

    /**
     * Types a raw charge value (negative, non-numeric, zero, or boundary
     * decimal) into the Create Room modal Room Charge input and tabs out to
     * trigger Ant Design InputNumber normalization/validation.
     */
    public void enterModalRoomChargeRaw(String rawCharge) {
        WebElement input = waitExplicit().until(d -> findFirstVisibleElement(MODAL_ROOM_CHARGE_INPUT));
        scrollIntoView(input);
        try {
            input.click();
        } catch (ElementClickInterceptedException e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", input);
        }
        input.sendKeys(Keys.chord(selectAllModifier(), "a"), Keys.BACK_SPACE);
        if (rawCharge != null && !rawCharge.isEmpty()) {
            input.sendKeys(rawCharge);
        }
        input.sendKeys(Keys.TAB);
    }

    public String getModalRoomChargeValue() {
        WebElement input = findFirstVisibleElement(MODAL_ROOM_CHARGE_INPUT);
        if (input == null) {
            return "";
        }
        String val = input.getDomProperty("value");
        return val == null ? "" : val.trim();
    }

    /**
     * Captures live DOM attributes and current value of the Create Room modal's
     * Room Charge input while the modal is open (for accurate validation reporting).
     */
    public String getModalRoomChargeInputDebugInfo() {
        WebElement input = findFirstVisibleElement(MODAL_ROOM_CHARGE_INPUT);
        if (input == null) {
            return "input=not-found";
        }
        return "type=" + input.getDomAttribute("type")
                + ", min=" + input.getDomAttribute("min")
                + ", step=" + input.getDomAttribute("step")
                + ", inputmode=" + input.getDomAttribute("inputmode")
                + ", value='" + (input.getDomProperty("value") == null ? "" : input.getDomProperty("value")) + "'";
    }

    public void enterModalBuilding(String building) {
        if (building != null && !building.trim().isEmpty()) {
            clearAndTypeVisibleModalInput(MODAL_BUILDING_INPUT, building);
        }
    }

    public void enterModalWing(String wing) {
        if (wing != null && !wing.trim().isEmpty()) {
            clearAndTypeVisibleModalInput(MODAL_WING_INPUT, wing);
        }
    }

    public void enterModalFloor(String floor) {
        if (floor != null && !floor.trim().isEmpty()) {
            clearAndTypeVisibleModalInput(MODAL_FLOOR_INPUT, floor);
        }
    }

    public void enterModalRoomName(String roomName) {
        clearAndTypeVisibleModalInput(MODAL_ROOM_NAME_INPUT, roomName);
    }

    public void clickModalCreateRoomSubmit() {
        clickModalSaveRoomButtonOnly();
        waitForCreateRoomModalToClose();
    }

    /**
     * Clicks the visible Save Room submit button inside the Create Room modal
     * without waiting for the modal to close (used by negative/validation tests
     * that expect rejection feedback while the modal remains open).
     */
    public void clickModalSaveRoomButtonOnly() {
        WebElement submitBtn = waitExplicit().until(d -> findFirstVisibleElement(MODAL_CREATE_ROOM_BTN));
        scrollIntoView(submitBtn);
        try {
            waitShort(5).until(ExpectedConditions.elementToBeClickable(submitBtn)).click();
        } catch (Exception e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", submitBtn);
        }
    }

    /**
     * Waits explicitly for the Create Room modal submission to be rejected via
     * modal inline validation or an error/duplicate toast while the modal stays
     * open. Returns {@code false} if the modal unexpectedly closed cleanly.
     */
    public boolean waitForModalRejection() {
        try {
            return Boolean.TRUE.equals(waitShort(8).until(d -> {
                if (!getModalValidationErrors().isEmpty() || isErrorFeedbackDisplayed()) {
                    return Boolean.TRUE;
                }
                if (!isCreateRoomModalOpen()) {
                    return Boolean.FALSE;
                }
                return null;
            }));
        } catch (TimeoutException e) {
            return isCreateRoomModalOpen();
        }
    }

    /**
     * Performs a quick check (without waiting the full explicit timeout) for
     * whether a room name appears in the Room Name dropdown, suitable for
     * negative assertions such as verifying a canceled room was not saved.
     */
    public boolean isRoomPresentInRoomNameDropdownNow(String roomName) {
        openAntSelectAndGetPopup(ROOM_NAME_DROPDOWN_SELECTOR);

        List<WebElement> roomInputs = driver.findElements(ROOM_NAME_INPUT);
        if (!roomInputs.isEmpty()) {
            WebElement input = roomInputs.get(0);
            if (!"true".equalsIgnoreCase(input.getDomProperty("readOnly"))) {
                try {
                    input.sendKeys(Keys.chord(selectAllModifier(), "a"), Keys.BACK_SPACE);
                    input.sendKeys(roomName);
                } catch (Exception ignored) {
                    // Non-searchable dropdown
                }
            }
        }

        boolean found;
        try {
            found = Boolean.TRUE.equals(waitShort(3).until(d -> {
                List<WebElement> popups = d.findElements(VISIBLE_DROPDOWN_POPUP);
                for (int i = popups.size() - 1; i >= 0; i--) {
                    WebElement popup = popups.get(i);
                    try {
                        if (!popup.isDisplayed()) {
                            continue;
                        }
                        for (WebElement opt : popup.findElements(DROPDOWN_OPTION_ITEMS)) {
                            String label = extractOptionLabel(opt);
                            if (label.equalsIgnoreCase(roomName.trim())
                                    || label.toLowerCase(Locale.ROOT).contains(roomName.trim().toLowerCase(Locale.ROOT))) {
                                return true;
                            }
                        }
                    } catch (StaleElementReferenceException ignored) {
                        // Retry
                    }
                }
                return false;
            }));
        } catch (TimeoutException e) {
            found = false;
        } finally {
            closeOpenDropdownWithEscape();
        }
        return found;
    }

    public void clickModalCancel() {
        WebElement cancelBtn = waitExplicit().until(d -> findFirstVisibleElement(MODAL_CANCEL_BTN));
        clickElementSafely(cancelBtn);
        waitForCreateRoomModalToClose();
    }

    public boolean waitForCreateRoomModalToClose() {
        try {
            return waitExplicit().until(d -> !isCreateRoomModalOpen());
        } catch (TimeoutException e) {
            return false;
        }
    }

    public List<String> getModalValidationErrors() {
        List<String> errors = new ArrayList<>();
        for (WebElement el : driver.findElements(MODAL_VALIDATION_ERRORS)) {
            try {
                if (el.isDisplayed() && !el.getText().trim().isEmpty()) {
                    errors.add(el.getText().trim());
                }
            } catch (StaleElementReferenceException ignored) {
                // Ignored
            }
        }
        return errors;
    }

    /**
     * Reads all visible room options from the Create New Bed Room Name dropdown
     * and closes the popup afterward.
     */
    public List<String> getRoomNameDropdownOptions() {
        openAntSelectAndGetPopup(ROOM_NAME_DROPDOWN_SELECTOR);
        List<String> labels = new ArrayList<>();
        try {
            waitShort(5).until(d -> {
                List<WebElement> popups = d.findElements(VISIBLE_DROPDOWN_POPUP);
                for (int i = popups.size() - 1; i >= 0; i--) {
                    try {
                        if (popups.get(i).isDisplayed()
                                && !popups.get(i).findElements(DROPDOWN_OPTION_ITEMS).isEmpty()) {
                            return true;
                        }
                    } catch (StaleElementReferenceException ignored) {
                        // Retry
                    }
                }
                return false;
            });
        } catch (TimeoutException ignored) {
            // Dropdown may legitimately contain zero rooms
        }

        List<WebElement> popups = driver.findElements(VISIBLE_DROPDOWN_POPUP);
        for (int i = popups.size() - 1; i >= 0; i--) {
            WebElement popup = popups.get(i);
            try {
                if (!popup.isDisplayed()) {
                    continue;
                }
                for (WebElement opt : popup.findElements(DROPDOWN_OPTION_ITEMS)) {
                    String label = extractOptionLabel(opt);
                    if (!label.isEmpty() && !label.toLowerCase(Locale.ROOT).contains("create room")) {
                        labels.add(label);
                    }
                }
                break;
            } catch (StaleElementReferenceException ignored) {
                // Ignored
            }
        }

        closeOpenDropdownWithEscape();
        return labels;
    }

    /**
     * Explicitly waits for a newly created room name to appear in the Room Name
     * dropdown (handling both immediate list updates and searchable virtualized
     * lists) without refreshing the page.
     */
    public boolean waitForRoomOptionInRoomNameDropdown(String expectedRoomName) {
        openAntSelectAndGetPopup(ROOM_NAME_DROPDOWN_SELECTOR);

        // If Room Name select supports search filtering, type to bring virtualized items into view
        List<WebElement> roomInputs = driver.findElements(ROOM_NAME_INPUT);
        if (!roomInputs.isEmpty()) {
            WebElement input = roomInputs.get(0);
            if (!"true".equalsIgnoreCase(input.getDomProperty("readOnly"))) {
                try {
                    input.sendKeys(Keys.chord(selectAllModifier(), "a"), Keys.BACK_SPACE);
                    input.sendKeys(expectedRoomName);
                } catch (Exception ignored) {
                    // Non-searchable dropdown; rely on rendered options
                }
            }
        }

        boolean found;
        try {
            found = Boolean.TRUE.equals(waitExplicit().until(d -> {
                List<WebElement> popups = d.findElements(VISIBLE_DROPDOWN_POPUP);
                for (int i = popups.size() - 1; i >= 0; i--) {
                    WebElement popup = popups.get(i);
                    try {
                        if (!popup.isDisplayed()) {
                            continue;
                        }
                        for (WebElement opt : popup.findElements(DROPDOWN_OPTION_ITEMS)) {
                            String label = extractOptionLabel(opt);
                            if (label.equalsIgnoreCase(expectedRoomName.trim())
                                    || label.toLowerCase(Locale.ROOT).contains(expectedRoomName.trim().toLowerCase(Locale.ROOT))) {
                                return true;
                            }
                        }
                    } catch (StaleElementReferenceException ignored) {
                        // Retry on next poll
                    }
                }
                return false;
            }));
        } catch (TimeoutException e) {
            found = false;
        } finally {
            closeOpenDropdownWithEscape();
        }
        return found;
    }

    public String getLatestToastMessage() {
        try {
            WebElement toast = waitShort(5).until(ExpectedConditions.visibilityOfElementLocated(TOAST_MESSAGE));
            return toast.getText().trim();
        } catch (TimeoutException e) {
            return "";
        }
    }
}
