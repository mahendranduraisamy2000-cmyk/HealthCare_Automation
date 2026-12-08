package com.egypt.page;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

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
 * Page Object for the Bed Management "Bed Master" search, filter, and results
 * table screen.
 *
 * <p>Uses explicit {@link WebDriverWait} for all interactions (no
 * {@code Thread.sleep}), standard Ant Design {@code .ant-select-selector} /
 * {@code .ant-select-dropdown:not(.ant-select-dropdown-hidden)} dropdown
 * handling, and header-driven Ant Design table column lookups without relying on
 * ephemeral CSS hash classes.</p>
 */
public class BedMasterPage extends BaseClass {

    // ---------- Navigation (In-Session Sidebar Flow) ----------
    private static final By PRACTICE_DETAILS_MENU = By.xpath(
            "//span[contains(@class,'sidebar-label') and normalize-space()='Practice Details']");
    private static final By BED_MANAGEMENT_SUBMENU = By.xpath(
            "//a[contains(@class,'submenu-item') and (contains(normalize-space(),'Bed Mangement') or contains(normalize-space(),'Bed Management') or contains(normalize-space(),'Bed Master'))]");
    private static final By BED_MASTER_VIEW_SWITCH_TRIGGER = By.xpath(
            "//*[contains(@class,'ant-breadcrumb')]//a[contains(normalize-space(),'Bed Master') or contains(normalize-space(),'Bed Management') or contains(normalize-space(),'Bed Mangement')] | "
            + "//div[@role='tab' and (contains(normalize-space(),'Bed Master') or contains(normalize-space(),'Search Bed'))] | "
            + "//div[contains(@class,'bed-master-submit-row')]//button[@type='button' and .//span[normalize-space()='Cancel']]");

    // ---------- Verified Bed Master Header, Indicators & Top-Right Action Buttons ----------
    private static final By BED_MASTER_TABLE_HEADER_INDICATOR = By.xpath(
            "//th[contains(translate(normalize-space(),'abcdefghijklmnopqrstuvwxyz','ABCDEFGHIJKLMNOPQRSTUVWXYZ'),'ROOM TYPE') "
            + "or contains(translate(normalize-space(),'abcdefghijklmnopqrstuvwxyz','ABCDEFGHIJKLMNOPQRSTUVWXYZ'),'BUILDING') "
            + "or contains(translate(normalize-space(),'abcdefghijklmnopqrstuvwxyz','ABCDEFGHIJKLMNOPQRSTUVWXYZ'),'WING') "
            + "or contains(translate(normalize-space(),'abcdefghijklmnopqrstuvwxyz','ABCDEFGHIJKLMNOPQRSTUVWXYZ'),'FLOOR') "
            + "or contains(translate(normalize-space(),'abcdefghijklmnopqrstuvwxyz','ABCDEFGHIJKLMNOPQRSTUVWXYZ'),'BED NAME') "
            + "or contains(translate(normalize-space(),'abcdefghijklmnopqrstuvwxyz','ABCDEFGHIJKLMNOPQRSTUVWXYZ'),'CHARGES')]");
    private static final By BED_MASTER_FILTER_INDICATOR = By.xpath(
            "//input[@placeholder='Search Bed Name' or @placeholder='Search Building' or @placeholder='Search Wing' or @placeholder='Search Floor'] | "
            + "//span[contains(@class,'ant-select-selection-placeholder') and (normalize-space()='All Room Types' or normalize-space()='All Rooms')]");
    private static final By CREATE_NEW_ROOM_BTN = By.xpath("//*[self::button or self::a][contains(.,'Create New Room')]");
    private static final By CREATE_NEW_BED_BTN = By.xpath("//*[self::button or self::a][contains(.,'Create New Bed')]");

    // ---------- Verified Bed Master Filter Action Buttons ----------
    private static final By SEARCH_BTN = By.xpath("//button[.//span[normalize-space()='Search'] or normalize-space()='Search']");
    private static final By CLEAR_BTN = By.xpath("//button[.//span[normalize-space()='Clear'] or normalize-space()='Clear']");

    // ---------- Verified Bed Master Filter Controls ----------
    private static final By LOCATION_DROPDOWN_SELECTOR = By.xpath(
            "//label[@for='oid' or starts-with(normalize-space(),'Location')]/ancestor::div[contains(@class,'ant-form-item') or .//div[contains(@class,'ant-select-selector')]][1]//div[contains(@class,'ant-select-selector')] | "
            + "//*[self::div or self::span or self::label][starts-with(normalize-space(),'Location')]/following-sibling::div[contains(@class,'ant-select')][1]//div[contains(@class,'ant-select-selector')]");
    private static final By LOCATION_INPUT = By.xpath(
            "//label[@for='oid' or starts-with(normalize-space(),'Location')]/ancestor::div[contains(@class,'ant-form-item') or .//div[contains(@class,'ant-select-selector')]][1]//input | "
            + "//*[self::div or self::span or self::label][starts-with(normalize-space(),'Location')]/following-sibling::div[contains(@class,'ant-select')][1]//input");

    private static final By ROOM_TYPE_DROPDOWN_SELECTOR = By.xpath(
            "//label[@for='roomtype' or normalize-space()='Room Type']/ancestor::div[contains(@class,'ant-form-item') or .//div[contains(@class,'ant-select-selector')]][1]//div[contains(@class,'ant-select-selector')] | "
            + "//*[self::div or self::span or self::label][normalize-space()='Room Type']/following-sibling::div[contains(@class,'ant-select')][1]//div[contains(@class,'ant-select-selector')] | "
            + "//span[contains(@class,'ant-select-selection-placeholder') and normalize-space()='All Room Types']/ancestor::div[contains(@class,'ant-select-selector')][1]");
    private static final By ROOM_TYPE_INPUT = By.xpath(
            "//label[@for='roomtype' or normalize-space()='Room Type']/ancestor::div[contains(@class,'ant-form-item') or .//div[contains(@class,'ant-select-selector')]][1]//input | "
            + "//*[self::div or self::span or self::label][normalize-space()='Room Type']/following-sibling::div[contains(@class,'ant-select')][1]//input");

    private static final By ROOM_DROPDOWN_SELECTOR = By.xpath(
            "//label[@for='roomId' or normalize-space()='Room' or normalize-space()='Room Name']/ancestor::div[contains(@class,'ant-form-item') or .//div[contains(@class,'ant-select-selector')]][1]//div[contains(@class,'ant-select-selector')] | "
            + "//*[self::div or self::span or self::label][normalize-space()='Room' or normalize-space()='Room Name']/following-sibling::div[contains(@class,'ant-select')][1]//div[contains(@class,'ant-select-selector')] | "
            + "//span[contains(@class,'ant-select-selection-placeholder') and normalize-space()='All Rooms']/ancestor::div[contains(@class,'ant-select-selector')][1]");
    private static final By ROOM_INPUT = By.xpath(
            "//label[@for='roomId' or normalize-space()='Room' or normalize-space()='Room Name']/ancestor::div[contains(@class,'ant-form-item') or .//div[contains(@class,'ant-select-selector')]][1]//input | "
            + "//*[self::div or self::span or self::label][normalize-space()='Room' or normalize-space()='Room Name']/following-sibling::div[contains(@class,'ant-select')][1]//input");

    private static final By BUILDING_INPUT = By.xpath("//input[@id='srchBuilding' or @placeholder='Search Building']");
    private static final By WING_INPUT = By.xpath("//input[@id='srchWing' or @placeholder='Search Wing']");
    private static final By FLOOR_INPUT = By.xpath("//input[@id='srchFloor' or @placeholder='Search Floor']");
    private static final By BED_NAME_INPUT = By.xpath("//input[@id='srchBedName' or @placeholder='Search Bed Name']");

    // ---------- Dynamic Ant Design Dropdown & Table Locators ----------
    private static final By VISIBLE_DROPDOWN_POPUP = By.cssSelector(".ant-select-dropdown:not(.ant-select-dropdown-hidden)");
    private static final By DROPDOWN_OPTION_ITEMS = By.cssSelector(".ant-select-item-option");

    private static final By RESULTS_TABLE = By.cssSelector(".ant-table");
    private static final By TABLE_LOADING_SPINNER = By.cssSelector(".ant-spin-spinning");
    private static final By TABLE_HEADERS = By.cssSelector(".ant-table-thead th");
    private static final By TABLE_ROWS = By.cssSelector(".ant-table-tbody tr.ant-table-row");
    private static final By TABLE_EMPTY_STATE = By.cssSelector(".ant-table-tbody .ant-empty, .ant-empty-description");
    private static final By ERROR_ALERT_OR_TOAST = By.cssSelector(
            ".ant-message-error, .ant-notification-notice-error, .ant-alert-error");

    private static final String ROW_EDIT_BUTTON_XPATH =
            "//tr[contains(@class,'ant-table-row')][.//td[contains(normalize-space(),'%s')]]//button[.//span[normalize-space()='Edit']]";
    private static final String ROW_DELETE_BUTTON_XPATH =
            "//tr[contains(@class,'ant-table-row')][.//td[contains(normalize-space(),'%s')]]//button[.//span[normalize-space()='Delete'] or normalize-space()='Delete']";
    private static final String ROW_ACTION_BUTTON_XPATH =
            "//tr[contains(@class,'ant-table-row')][.//td[contains(normalize-space(),'%s')]]//button[.//span[normalize-space()='%s'] or normalize-space()='%s']";

    private static final By DELETE_CONFIRM_BUTTON = By.xpath(
            "//div[contains(@class,'ant-popover') and not(contains(@class,'ant-popover-hidden'))]//div[contains(@class,'ant-popconfirm-buttons')]//button[contains(@class,'ant-btn-primary') or contains(@class,'ant-btn-dangerous') or .//span[normalize-space()='Yes' or normalize-space()='OK' or normalize-space()='Delete' or normalize-space()='Confirm']] | "
            + "//div[contains(@class,'ant-modal-content') and not(ancestor::div[contains(translate(@style,' ',''),'display:none')])]//button[contains(@class,'ant-btn-primary') or contains(@class,'ant-btn-dangerous') or .//span[normalize-space()='Yes' or normalize-space()='OK' or normalize-space()='Delete' or normalize-space()='Confirm']]");

    /** Matches raw internal room type codes such as R0015, R0001, etc. */
    private static final Pattern RAW_ROOM_TYPE_CODE_PATTERN = Pattern.compile("^R\\d{2,}$", Pattern.CASE_INSENSITIVE);

    private final WebDriver driver;
    private String defaultLocationText = "";

    public BedMasterPage(WebDriver driver) {
        if (driver == null) {
            throw new IllegalArgumentException(
                    "WebDriver is NULL. Initialize driver before creating BedMasterPage.");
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
                // Ignore stale candidates
            }
        }
        return false;
    }

    // ---------- Ant Design Select Helpers ----------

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
                        // Non-searchable combobox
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
                        String label = extractOptionLabel(opt);
                        if (label.equalsIgnoreCase(optionText.trim())) {
                            return opt;
                        }
                        if (partialMatch == null
                                && label.toLowerCase(Locale.ROOT).contains(optionText.trim().toLowerCase(Locale.ROOT))) {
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
        scrollIntoView(matchedOption);
        try {
            matchedOption.click();
        } catch (ElementClickInterceptedException | StaleElementReferenceException e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", matchedOption);
        }
        waitForDropdownPopupToClose();
        return chosenLabel;
    }

    private List<String> readAntDropdownOptions(By selectorLocator, boolean waitForNonEmptyOptions) {
        openAntSelectAndGetPopup(selectorLocator);

        if (waitForNonEmptyOptions) {
            try {
                waitExplicit().until(d -> {
                    List<WebElement> popups = d.findElements(VISIBLE_DROPDOWN_POPUP);
                    for (int i = popups.size() - 1; i >= 0; i--) {
                        WebElement popup = popups.get(i);
                        try {
                            if (popup.isDisplayed() && !popup.findElements(DROPDOWN_OPTION_ITEMS).isEmpty()) {
                                return true;
                            }
                        } catch (StaleElementReferenceException ignored) {
                            // Retry
                        }
                    }
                    return false;
                });
            } catch (TimeoutException ignored) {
                // Allow returning empty list so assertions report clearly
            }
        }

        List<String> optionLabels = new ArrayList<>();
        List<WebElement> popups = driver.findElements(VISIBLE_DROPDOWN_POPUP);
        for (int i = popups.size() - 1; i >= 0; i--) {
            WebElement popup = popups.get(i);
            try {
                if (!popup.isDisplayed()) {
                    continue;
                }
                for (WebElement opt : popup.findElements(DROPDOWN_OPTION_ITEMS)) {
                    String label = extractOptionLabel(opt);
                    if (!label.isEmpty()) {
                        optionLabels.add(label);
                    }
                }
                break;
            } catch (StaleElementReferenceException ignored) {
                // Retry next popup candidate
            }
        }

        closeOpenDropdownWithEscape();
        return optionLabels;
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
                        // Removed
                    }
                }
                return true;
            });
        } catch (TimeoutException ignored) {
            // Popup remained open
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

    private String getSelectedTextFromSelector(By selectorLocator) {
        if (!isElementVisibleNow(selectorLocator)) {
            return "";
        }
        WebElement selector = waitVisible(selectorLocator);
        List<WebElement> selected = selector.findElements(By.cssSelector(".ant-select-selection-item"));
        return selected.isEmpty() ? "" : selected.get(0).getText().trim();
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
     * "Bed Mangement" child menu item inside the active session, retrying via
     * JS click if the first click is absorbed by sidebar expansion animation.
     */
    private void openBedManagementFromSidebar() {
        ensureLoggedInOnAppShell();
        if (!isElementVisibleNow(BED_MANAGEMENT_SUBMENU)) {
            safeClick(PRACTICE_DETAILS_MENU);
            waitVisible(BED_MANAGEMENT_SUBMENU);
        }
        String urlBeforeClick = driver.getCurrentUrl();
        safeClick(BED_MANAGEMENT_SUBMENU);

        try {
            waitShort(4).until(d ->
                    isBedMasterPageLoaded()
                            || isElementVisibleNow(BED_MASTER_VIEW_SWITCH_TRIGGER)
                            || (urlBeforeClick != null && !urlBeforeClick.equals(d.getCurrentUrl())));
        } catch (TimeoutException ignored) {
            if (isElementVisibleNow(BED_MANAGEMENT_SUBMENU)) {
                WebElement submenu = driver.findElement(BED_MANAGEMENT_SUBMENU);
                scrollIntoView(submenu);
                ((JavascriptExecutor) driver).executeScript("arguments[0].click();", submenu);
            }
        }
    }

    /**
     * Navigates directly to the Bed Master search/list screen strictly through
     * the sidebar UI ("Practice Details" -> "Bed Mangement") without issuing a
     * direct URL jump that would redirect to login. If the sidebar lands on the
     * Create New Bed subview, transitions back to the Bed Master view cleanly.
     */
    public void navigateToBedMaster() {
        if (isAlreadyOnBedMasterScreen()) {
            waitForBedMasterReady();
            return;
        }

        openBedManagementFromSidebar();

        waitExplicit().until(d ->
                isBedMasterPageLoaded() || isElementVisibleNow(BED_MASTER_VIEW_SWITCH_TRIGGER));

        if (!isBedMasterPageLoaded() && isElementVisibleNow(BED_MASTER_VIEW_SWITCH_TRIGGER)) {
            safeClick(BED_MASTER_VIEW_SWITCH_TRIGGER);
        }

        waitForBedMasterReady();
    }

    /**
     * Checks Bed-Master-exclusive indicators before clicking the sidebar so a
     * generic Search/Clear button on another screen cannot skip navigation.
     */
    private boolean isAlreadyOnBedMasterScreen() {
        return isElementVisibleNow(CREATE_NEW_BED_BTN)
                || isElementVisibleNow(CREATE_NEW_ROOM_BTN)
                || isElementVisibleNow(BED_MASTER_TABLE_HEADER_INDICATOR)
                || isElementVisibleNow(BED_MASTER_FILTER_INDICATOR);
    }

    /**
     * Waits for any visible Bed Master control on the page: Search button,
     * Clear button, Create New Bed button, Create New Room button, Bed Master
     * filter controls, or results table/headers.
     */
    public void waitForBedMasterReady() {
        waitExplicit().until(d -> isBedMasterPageLoaded());
        waitForTableToSettle();
        captureDefaultLocationIfUnset();
    }

    public boolean isBedMasterPageLoaded() {
        return isElementVisibleNow(SEARCH_BTN)
                || isElementVisibleNow(CLEAR_BTN)
                || isElementVisibleNow(CREATE_NEW_BED_BTN)
                || isElementVisibleNow(CREATE_NEW_ROOM_BTN)
                || isElementVisibleNow(BED_MASTER_FILTER_INDICATOR)
                || isElementVisibleNow(BED_MASTER_TABLE_HEADER_INDICATOR)
                || isElementVisibleNow(RESULTS_TABLE);
    }

    public void clickCreateNewRoomHeaderButton() {
        safeClick(CREATE_NEW_ROOM_BTN);
    }

    public void clickCreateNewBedHeaderButton() {
        safeClick(CREATE_NEW_BED_BTN);
    }

    private void captureDefaultLocationIfUnset() {
        if (defaultLocationText.isEmpty()) {
            defaultLocationText = getSelectedLocationText();
        }
    }

    // ---------- Filter Interactions ----------

    public String selectLocation(String locationName) {
        return selectAntDropdownOption(LOCATION_DROPDOWN_SELECTOR, LOCATION_INPUT, locationName);
    }

    public String selectRoomType(String roomTypeName) {
        return selectAntDropdownOption(ROOM_TYPE_DROPDOWN_SELECTOR, ROOM_TYPE_INPUT, roomTypeName);
    }

    public String selectRoom(String roomName) {
        return selectAntDropdownOption(ROOM_DROPDOWN_SELECTOR, ROOM_INPUT, roomName);
    }

    public List<String> getRoomTypeDropdownOptions() {
        return readAntDropdownOptions(ROOM_TYPE_DROPDOWN_SELECTOR, true);
    }

    public List<String> getRoomDropdownOptions() {
        return readAntDropdownOptions(ROOM_DROPDOWN_SELECTOR, true);
    }

    /**
     * Waits explicitly for the Room dropdown to be populated with selectable
     * options after Room Type is changed (e.g., set to "All").
     */
    public List<String> waitForRoomDropdownPopulated() {
        return waitExplicit().until(d -> {
            List<String> options = readAntDropdownOptions(ROOM_DROPDOWN_SELECTOR, false);
            List<String> validRooms = new ArrayList<>();
            for (String opt : options) {
                String normalized = opt.trim().toLowerCase(Locale.ROOT);
                if (!normalized.isEmpty() && !normalized.equals("no data")) {
                    validRooms.add(opt.trim());
                }
            }
            return validRooms.isEmpty() ? null : validRooms;
        });
    }

    public void enterBuilding(String building) {
        if (isElementVisibleNow(BUILDING_INPUT)) {
            clearAndType(BUILDING_INPUT, building);
        }
    }

    public void enterWing(String wing) {
        if (isElementVisibleNow(WING_INPUT)) {
            clearAndType(WING_INPUT, wing);
        }
    }

    public void enterFloor(String floor) {
        if (isElementVisibleNow(FLOOR_INPUT)) {
            clearAndType(FLOOR_INPUT, floor);
        }
    }

    public void enterBedName(String bedName) {
        clearAndType(BED_NAME_INPUT, bedName);
    }

    public String getBuildingValue() {
        return getInputValueIfVisible(BUILDING_INPUT);
    }

    public String getWingValue() {
        return getInputValueIfVisible(WING_INPUT);
    }

    public String getFloorValue() {
        return getInputValueIfVisible(FLOOR_INPUT);
    }

    public String getBedNameValue() {
        return getInputValueIfVisible(BED_NAME_INPUT);
    }

    public String getSelectedLocationText() {
        return getSelectedTextFromSelector(LOCATION_DROPDOWN_SELECTOR);
    }

    public String getSelectedRoomTypeText() {
        return getSelectedTextFromSelector(ROOM_TYPE_DROPDOWN_SELECTOR);
    }

    public String getSelectedRoomText() {
        return getSelectedTextFromSelector(ROOM_DROPDOWN_SELECTOR);
    }

    private String getInputValueIfVisible(By locator) {
        if (!isElementVisibleNow(locator)) {
            return "";
        }
        String val = driver.findElement(locator).getDomProperty("value");
        return val == null ? "" : val.trim();
    }

    // ---------- Search & Clear Actions ----------

    public void clickSearch() {
        waitForTableToSettle();
        safeClick(SEARCH_BTN);
        waitForTableToSettle();
    }

    public void clickClear() {
        safeClick(CLEAR_BTN);
        waitForFiltersReset();
        waitForTableToSettle();
    }

    private void waitForFiltersReset() {
        waitExplicit().until(d ->
                getBedNameValue().isEmpty()
                        && getBuildingValue().isEmpty()
                        && getWingValue().isEmpty()
                        && getFloorValue().isEmpty());
    }

    public boolean areTextFiltersCleared() {
        return getBedNameValue().isEmpty()
                && getBuildingValue().isEmpty()
                && getWingValue().isEmpty()
                && getFloorValue().isEmpty();
    }

    public boolean isDropdownResetToDefault(String selectedText) {
        if (selectedText == null || selectedText.trim().isEmpty()) {
            return true;
        }
        String trimmed = selectedText.trim();
        if (!defaultLocationText.isEmpty() && trimmed.equalsIgnoreCase(defaultLocationText)) {
            return true;
        }
        String normalized = trimmed.toLowerCase(Locale.ROOT);
        return normalized.equals("all")
                || normalized.startsWith("all ")
                || normalized.equals("select")
                || normalized.startsWith("select ");
    }

    // ---------- Table Results & Actions ----------

    public void waitForTableToSettle() {
        try {
            waitExplicit().until(ExpectedConditions.invisibilityOfElementLocated(TABLE_LOADING_SPINNER));
        } catch (TimeoutException ignored) {
            // Spinner may not appear for fast responses
        }
        waitExplicit().until(d ->
                !d.findElements(TABLE_ROWS).isEmpty()
                        || isElementVisibleNow(TABLE_EMPTY_STATE)
                        || isElementVisibleNow(RESULTS_TABLE)
                        || isElementVisibleNow(BED_MASTER_TABLE_HEADER_INDICATOR));
    }

    public int getResultRowCount() {
        return driver.findElements(TABLE_ROWS).size();
    }

    public boolean isEmptyStateDisplayed() {
        return isElementVisibleNow(TABLE_EMPTY_STATE);
    }

    public boolean isErrorAlertDisplayed() {
        return isElementVisibleNow(ERROR_ALERT_OR_TOAST);
    }

    /**
     * Explicitly waits for a non-matching search to render zero data rows or
     * Ant Design's empty state, retrying Search once if needed.
     */
    public boolean waitForEmptySearchResults() {
        try {
            return Boolean.TRUE.equals(waitShort(8).until(d ->
                    getResultRowCount() == 0 || isEmptyStateDisplayed()));
        } catch (TimeoutException firstAttempt) {
            safeClick(SEARCH_BTN);
            waitForTableToSettle();
            try {
                return Boolean.TRUE.equals(waitShort(10).until(d ->
                        getResultRowCount() == 0 || isEmptyStateDisplayed()));
            } catch (TimeoutException secondAttempt) {
                return getResultRowCount() == 0 || isEmptyStateDisplayed();
            }
        }
    }

    /**
     * Explicitly waits until at least one data row is rendered in the Bed
     * Master results table. If the table remains empty after Clear (because
     * Clear resets filter inputs without auto-refreshing the table), triggers
     * Search so the table reloads cleanly.
     */
    public boolean waitForTableRowsLoaded() {
        try {
            return Boolean.TRUE.equals(waitShort(3).until(d -> getResultRowCount() > 0));
        } catch (TimeoutException notAutoReloadedAfterClear) {
            safeClick(SEARCH_BTN);
            waitForTableToSettle();
            try {
                return Boolean.TRUE.equals(waitExplicit().until(d -> getResultRowCount() > 0));
            } catch (TimeoutException e) {
                return false;
            }
        }
    }

    public List<String> getAllTableRowsText() {
        List<String> rows = new ArrayList<>();
        for (WebElement row : driver.findElements(TABLE_ROWS)) {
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

    public boolean isBedPresentInTable(String bedName) {
        String target = bedName.trim().toLowerCase(Locale.ROOT);
        for (String rowText : getAllTableRowsText()) {
            if (rowText.toLowerCase(Locale.ROOT).contains(target)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Explicitly waits until a row containing {@code bedName} appears in the
     * Bed Master results table, retrying Search once if an initial page load
     * overwrote the first search click.
     */
    public boolean waitForBedPresentInTable(String bedName) {
        try {
            return Boolean.TRUE.equals(waitShort(8).until(d -> isBedPresentInTable(bedName)));
        } catch (TimeoutException firstAttemptTimedOut) {
            safeClick(SEARCH_BTN);
            waitForTableToSettle();
            try {
                return Boolean.TRUE.equals(waitShort(12).until(d -> isBedPresentInTable(bedName)));
            } catch (TimeoutException secondAttemptTimedOut) {
                return false;
            }
        }
    }

    /**
     * Resolves a zero-based column index from the Ant Design table header
     * ({@code .ant-table-thead th}) by matching the visible header text.
     */
    public int getColumnIndexByHeader(String expectedHeader) {
        List<WebElement> headers = driver.findElements(TABLE_HEADERS);
        String target = expectedHeader.trim().toLowerCase(Locale.ROOT);
        int partialIndex = -1;
        for (int i = 0; i < headers.size(); i++) {
            String headerText = headers.get(i).getText().trim().toLowerCase(Locale.ROOT);
            if (headerText.equals(target)) {
                return i;
            }
            if (partialIndex == -1 && headerText.contains(target)) {
                partialIndex = i;
            }
        }
        return partialIndex;
    }

    /**
     * Returns all non-empty cell values from the column whose header matches
     * {@code headerName} (e.g., "Room Type", "Bed Name").
     */
    public List<String> getColumnValuesByHeader(String headerName) {
        int colIndex = getColumnIndexByHeader(headerName);
        List<String> values = new ArrayList<>();
        if (colIndex < 0) {
            return values;
        }
        List<WebElement> rows = driver.findElements(TABLE_ROWS);
        for (WebElement row : rows) {
            try {
                List<WebElement> cells = row.findElements(By.tagName("td"));
                if (colIndex < cells.size()) {
                    String cellText = cells.get(colIndex).getText().trim();
                    if (!cellText.isEmpty()) {
                        values.add(cellText);
                    }
                }
            } catch (StaleElementReferenceException ignored) {
                // Skip stale row
            }
        }
        return values;
    }

    /**
     * Checks whether a Room Type label is a raw internal code (e.g. {@code R0015})
     * rather than a human-readable label.
     */
    public static boolean isRawRoomTypeCode(String label) {
        return label != null && RAW_ROOM_TYPE_CODE_PATTERN.matcher(label.trim()).matches();
    }

    /**
     * Returns any labels in the given list that look like raw internal Room Type
     * codes (e.g., {@code R0015}).
     */
    public static List<String> findRawRoomTypeCodes(List<String> labels) {
        List<String> offenders = new ArrayList<>();
        for (String label : labels) {
            if (isRawRoomTypeCode(label)) {
                offenders.add(label);
            }
        }
        return offenders;
    }

    public void clickEditForBed(String bedName) {
        By editBtn = By.xpath(String.format(ROW_EDIT_BUTTON_XPATH, bedName));
        safeClick(editBtn);
    }

    public void clickDeleteForBed(String bedName) {
        By deleteBtn = By.xpath(String.format(ROW_DELETE_BUTTON_XPATH, bedName));
        safeClick(deleteBtn);
    }

    /**
     * Confirms an Ant Design Popconfirm, Ant Design Modal confirm dialog, or
     * browser alert triggered after clicking Delete on a Bed Master row.
     */
    public void confirmDeletePrompt() {
        try {
            WebElement confirmBtn = waitExplicit().until(d -> {
                try {
                    d.switchTo().alert().accept();
                    return d.findElement(By.tagName("body"));
                } catch (Exception ignored) {
                    // Not a native JS alert; check Ant Design popconfirm/modal below
                }
                for (WebElement btn : d.findElements(DELETE_CONFIRM_BUTTON)) {
                    try {
                        if (btn.isDisplayed()) {
                            return btn;
                        }
                    } catch (StaleElementReferenceException ignored) {
                        // Retry on next poll
                    }
                }
                return null;
            });

            if (confirmBtn != null && !"body".equalsIgnoreCase(confirmBtn.getTagName())) {
                scrollIntoView(confirmBtn);
                try {
                    waitShort(5).until(ExpectedConditions.elementToBeClickable(confirmBtn)).click();
                } catch (Exception e) {
                    ((JavascriptExecutor) driver).executeScript("arguments[0].click();", confirmBtn);
                }
                try {
                    waitShort(8).until(d -> !isElementVisibleNow(DELETE_CONFIRM_BUTTON));
                } catch (TimeoutException ignored) {
                    // Prompt closed or replaced
                }
            }
        } finally {
            waitForTableToSettle();
        }
    }

    /**
     * Locates the specified bed row in Bed Master (filtering by Bed Name so it
     * is visible on page 1), clicks Delete, confirms the deletion prompt, and
     * explicitly waits until the bed record is removed from the results table.
     */
    public boolean deleteBedAndVerifyRemoved(String bedName) {
        navigateToBedMaster();
        enterBedName(bedName);
        clickSearch();

        if (!isBedPresentInTable(bedName)) {
            return true;
        }

        clickDeleteForBed(bedName);
        confirmDeletePrompt();

        boolean removed;
        try {
            removed = Boolean.TRUE.equals(waitShort(10).until(d -> !isBedPresentInTable(bedName)));
        } catch (TimeoutException e) {
            // Re-run Search once to confirm server state if table did not auto-refresh
            enterBedName(bedName);
            clickSearch();
            removed = !isBedPresentInTable(bedName);
        }
        return removed;
    }

    public void clickRowActionForBed(String bedName, String actionLabel) {
        By actionBtn = By.xpath(String.format(ROW_ACTION_BUTTON_XPATH, bedName, actionLabel, actionLabel));
        safeClick(actionBtn);
    }
}
