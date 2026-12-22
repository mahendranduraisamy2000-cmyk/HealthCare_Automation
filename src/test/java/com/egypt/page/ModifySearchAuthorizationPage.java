package com.egypt.page;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.egypt.utills.BaseClass;
import com.egypt.utills.ConfigReader;

/**
 * Page Object Model for EgyHB Pro "Modify Search Authorization"
 * ({@code /ehb-QA/authorization/search}).
 * All DOM IDs are verified against the live QA Ant Design UI.
 */
public class ModifySearchAuthorizationPage extends BaseClass {

    // Navigation & Page Header
    private static final String SIDEBAR_LOADED =
            "//span[@class='sidebar-label' and contains(normalize-space(),'Patient Details')]";
    private static final String PAGE_HEADING =
            "//h2[contains(normalize-space(),'Search Authorization')]";
    private static final String PAGE_SUBTITLE =
            "//*[contains(normalize-space(),'Look up active patient insurance authorizations')]";
    private static final String GO_BACK_BTN =
            "//button[contains(normalize-space(),'Go Back') or .//span[contains(normalize-space(),'Go Back')]]";

    // Verified QA Search Criteria Inputs (/ehb-QA/authorization/search)
    private static final String PATIENT_ID_INPUT = "//input[@id='pid']";
    private static final String NATIONAL_ID_INPUT = "//input[@id='sosec']";
    private static final String FIRST_NAME_INPUT = "//input[@id='pfnme']";
    private static final String LAST_NAME_INPUT = "//input[@id='plnme']";
    private static final String USERNAME_INPUT = "//input[@id='usrname']";
    private static final String ORDER_BY_DDN =
            "//input[@id='orderby']/ancestor::div[contains(@class,'ant-select')][1]";
    private static final String ORDER_BY_INPUT = "//input[@id='orderby']";

    // Action Buttons
    private static final String CLEAR_BTN =
            "//button[normalize-space()='Clear' or .//span[normalize-space()='Clear']]";
    private static final String SEARCH_BTN =
            "//button[normalize-space()='Search' or .//span[normalize-space()='Search']]";

    // Results Table, Empty State & Validation Feedback
    private static final String TABLE_HEADERS = "//div[contains(@class,'ant-table')]//thead//th";
    private static final String RESULT_ROWS =
            "//div[contains(@class,'ant-table')]//tbody//tr[not(contains(@class,'ant-table-placeholder')) "
            + "and not(contains(@class,'measure')) "
            + "and not(contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'no authorizations')) "
            + "and not(contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'no data'))]";
    private static final String EMPTY_STATE_MSG =
            "//*[contains(normalize-space(),'No authorizations matched search criteria.') "
            + "or contains(@class,'ant-empty')]";
    private static final String VALIDATION_MSG =
            "//*[contains(@class,'ant-form-item-explain-error') or contains(@class,'ant-message-error') or contains(@class,'error') or @role='alert'][normalize-space()!='']";

    private static final List<String> EXPECTED_HEADERS = Arrays.asList(
            "AUTH NO", "PATIENT ID", "NAME", "AUTHORIZATION ID", "NO.OF VISITS", "STARTDATE", "FROMDATE");

    private WebDriver driver;

    public ModifySearchAuthorizationPage(WebDriver driver) {
        if (driver == null) {
            throw new IllegalArgumentException(
                    "WebDriver is NULL. Initialize driver before creating ModifySearchAuthorizationPage.");
        }
        this.driver = driver;
        PageFactory.initElements(driver, this);
    }

    @FindBy(xpath = SIDEBAR_LOADED)
    private WebElement sidebarLoaded;

    @FindBy(xpath = PAGE_HEADING)
    private WebElement pageHeading;

    @FindBy(xpath = PAGE_SUBTITLE)
    private WebElement pageSubtitle;

    @FindBy(xpath = GO_BACK_BTN)
    private WebElement goBackBtn;

    @FindBy(xpath = PATIENT_ID_INPUT)
    private WebElement patientIdInput;

    @FindBy(xpath = NATIONAL_ID_INPUT)
    private WebElement nationalIdInput;

    @FindBy(xpath = FIRST_NAME_INPUT)
    private WebElement firstNameInput;

    @FindBy(xpath = LAST_NAME_INPUT)
    private WebElement lastNameInput;

    @FindBy(xpath = USERNAME_INPUT)
    private WebElement usernameInput;

    @FindBy(xpath = ORDER_BY_DDN)
    private WebElement orderByDropdown;

    @FindBy(xpath = ORDER_BY_INPUT)
    private WebElement orderByInput;

    @FindBy(xpath = CLEAR_BTN)
    private WebElement clearBtn;

    @FindBy(xpath = SEARCH_BTN)
    private WebElement searchBtn;

    // -------------------------------------------------------------------------
    // Navigation & Page State
    // -------------------------------------------------------------------------

    public void navigateToSearchAuthorizationPage() {
        webdriverWait(ConfigReader.getInt("wait.explicit"), sidebarLoaded);
        if (!getApplnUrl().toLowerCase().contains("/authorization/search")) {
            String appUrl = ConfigReader.get("app.url");
            int idx = appUrl.toLowerCase().indexOf("/ehb-qa");
            String baseUrl = idx >= 0 ? appUrl.substring(0, idx + "/ehb-QA".length()) : appUrl;
            goToUrl(baseUrl + "/authorization/search");
        }
        webdriverWait(ConfigReader.getInt("wait.explicit"), pageHeading);
    }

    public boolean isSearchAuthorizationPageDisplayed() {
        webdriverWait(15, pageHeading);
        return displayedMethod(pageHeading)
                && displayedMethod(pageSubtitle)
                && getApplnUrl().toLowerCase().contains("/authorization/search");
    }

    public boolean areAllFieldsAndHeadersVisible() {
        WebElement[] controls = {
                patientIdInput, nationalIdInput, firstNameInput, lastNameInput,
                usernameInput, orderByDropdown, clearBtn, searchBtn, goBackBtn
        };
        for (WebElement control : controls) {
            webdriverWait(10, control);
            if (!displayedMethod(control)) {
                return false;
            }
        }
        List<String> actualHeaders = getTableHeaders();
        for (String expectedHeader : EXPECTED_HEADERS) {
            if (!actualHeaders.contains(expectedHeader)) {
                return false;
            }
        }
        return true;
    }

    public List<String> getTableHeaders() {
        List<String> headers = new ArrayList<>();
        for (WebElement th : driver.findElements(By.xpath(TABLE_HEADERS))) {
            if (displayedMethod(th)) {
                headers.add(th.getText().trim().toUpperCase());
            }
        }
        return headers;
    }

    // -------------------------------------------------------------------------
    // Search Criteria Input & Dropdown Actions
    // -------------------------------------------------------------------------

    public void enterPatientId(String patientId) {
        clearAndType(patientIdInput, patientId);
    }

    public String getPatientIdValue() {
        return safeGetValue(patientIdInput);
    }

    public void enterNationalId(String nationalId) {
        webdriverWait(15, nationalIdInput);
        try {
            new WebDriverWait(driver, Duration.ofSeconds(5)).until(d -> {
                String placeholder = nationalIdInput.getDomAttribute("placeholder");
                String maxLen = nationalIdInput.getDomAttribute("maxlength");
                return (placeholder != null && placeholder.contains("-")) || "18".equals(maxLen);
            });
        } catch (TimeoutException ignored) {
            // Proceed even if practice uses unmasked National ID
        }
        clearAndType(nationalIdInput, nationalId);
    }

    public String getNationalIdValue() {
        return safeGetValue(nationalIdInput);
    }

    public void enterFirstName(String firstName) {
        clearAndType(firstNameInput, firstName);
    }

    public String getFirstNameValue() {
        return safeGetValue(firstNameInput);
    }

    public void enterLastName(String lastName) {
        clearAndType(lastNameInput, lastName);
    }

    public String getLastNameValue() {
        return safeGetValue(lastNameInput);
    }

    public void enterUsername(String username) {
        clearAndType(usernameInput, username);
    }

    public String getUsernameValue() {
        return safeGetValue(usernameInput);
    }

    public void selectOrderBy(String optionText) {
        clickableOfElementWait(10, orderByDropdown);
        elementClick(orderByDropdown);
        String optionXpath =
                "//div[contains(@class,'ant-select-dropdown') and not(contains(@class,'ant-select-dropdown-hidden'))]"
                + "//div[contains(@class,'ant-select-item-option-content') and "
                + "translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz')='"
                + optionText.trim().toLowerCase().replace("'", "") + "']";
        try {
            WebElement option = new WebDriverWait(driver, Duration.ofSeconds(5))
                    .until(d -> {
                        List<WebElement> matches = d.findElements(By.xpath(optionXpath));
                        for (WebElement m : matches) {
                            if (displayedMethod(m)) {
                                return m;
                            }
                        }
                        return null;
                    });
            elementClick(option);
        } catch (TimeoutException e) {
            if (displayedMethod(orderByInput) && enabledMethod(orderByInput)) {
                sendKeysAndEnter(orderByInput, optionText);
            }
        }
    }

    public String getSelectedOrderBy() {
        List<WebElement> selected = driver.findElements(By.xpath(
                ORDER_BY_INPUT + "/ancestor::div[contains(@class,'ant-select-selector')]//span[contains(@class,'ant-select-selection-item')]"));
        return selected.isEmpty() ? "" : selected.get(0).getText().trim();
    }

    // -------------------------------------------------------------------------
    // Action Buttons
    // -------------------------------------------------------------------------

    public void clickSearchButton() {
        clickableOfElementWait(10, searchBtn);
        elementClick(searchBtn);
        waitForSearchToFinish();
    }

    public void clickSearchButtonMultipleTimes(int times) {
        clickableOfElementWait(10, searchBtn);
        for (int i = 0; i < times; i++) {
            try {
                if (enabledMethod(searchBtn)) {
                    jsClick(searchBtn);
                }
            } catch (Exception ignored) {
                // Button may briefly enter loading/disabled state between rapid clicks
            }
        }
        waitForSearchToFinish();
    }

    public void clickClearButton() {
        clickableOfElementWait(10, clearBtn);
        elementClick(clearBtn);
    }

    public void clickGoBackButton() {
        clickableOfElementWait(10, goBackBtn);
        elementClick(goBackBtn);
        waitForSeconds();
    }

    // -------------------------------------------------------------------------
    // Results, Validation & Boundary Verification
    // -------------------------------------------------------------------------

    public List<String> getResultRowTexts() {
        List<String> rowsText = new ArrayList<>();
        for (WebElement row : driver.findElements(By.xpath(RESULT_ROWS))) {
            if (displayedMethod(row)) {
                String text = row.getText().trim();
                if (!text.isEmpty()) {
                    rowsText.add(text);
                }
            }
        }
        return rowsText;
    }

    public boolean hasResults() {
        return !getResultRowTexts().isEmpty();
    }

    public boolean isMatchingTextInResults(String expectedText) {
        if (expectedText == null || expectedText.trim().isEmpty()) {
            return false;
        }
        String lower = expectedText.trim().toLowerCase();
        for (String row : getResultRowTexts()) {
            if (row.toLowerCase().contains(lower)) {
                return true;
            }
        }
        return false;
    }

    public boolean doAllRowsContainText(String expectedText) {
        List<String> rows = getResultRowTexts();
        if (rows.isEmpty() || expectedText == null || expectedText.trim().isEmpty()) {
            return false;
        }
        String lower = expectedText.trim().toLowerCase();
        for (String row : rows) {
            if (!row.toLowerCase().contains(lower)) {
                return false;
            }
        }
        return true;
    }

    public boolean hasDuplicateResultRows() {
        List<String> rows = getResultRowTexts();
        Set<String> unique = new HashSet<>(rows);
        return unique.size() < rows.size();
    }

    public boolean isEmptyStateMessageDisplayed() {
        return isElementVisible(EMPTY_STATE_MSG);
    }

    public boolean isValidationMessageDisplayed() {
        return isElementVisible(VALIDATION_MSG);
    }

    public boolean areAllFieldsCleared() {
        return getPatientIdValue().isEmpty()
                && getNationalIdValue().isEmpty()
                && getFirstNameValue().isEmpty()
                && getLastNameValue().isEmpty()
                && getUsernameValue().isEmpty()
                && "Patient Id".equalsIgnoreCase(getSelectedOrderBy());
    }

    public boolean hasNoServerError() {
        String source = driver.getPageSource();
        if (source == null) {
            return true;
        }
        String lower = source.toLowerCase();
        return !lower.contains("whitelabel error page")
                && !lower.contains("http status 500")
                && !lower.contains("internal server error")
                && !lower.contains("uncaught syntaxerror");
    }

    public boolean isNationalIdLengthValidated(String attemptedNationalId) {
        String maxLenAttr = nationalIdInput.getDomAttribute("maxlength");
        String currentVal = getNationalIdValue();
        boolean withinMax = true;
        if (maxLenAttr != null && !maxLenAttr.isEmpty()) {
            try {
                int maxLen = Integer.parseInt(maxLenAttr.trim());
                withinMax = currentVal.length() <= maxLen;
            } catch (NumberFormatException ignored) {
                // Ignore non-numeric maxlength
            }
        }
        boolean handled = hasResults()
                || isEmptyStateMessageDisplayed()
                || isValidationMessageDisplayed()
                || (attemptedNationalId != null && !attemptedNationalId.trim().equals(currentVal));
        return withinMax && handled && hasNoServerError();
    }

    // -------------------------------------------------------------------------
    // Internal Helpers (built on BaseClass methods)
    // -------------------------------------------------------------------------

    private void clearAndType(WebElement element, String value) {
        webdriverWait(10, element);
        clear(element);
        element.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        if (value != null && !value.isEmpty()) {
            elementSendKeys(element, value);
        }
    }

    private String safeGetValue(WebElement element) {
        String val = getDomProperty(element);
        return val == null ? "" : val.trim();
    }

    private void waitForSearchToFinish() {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(15)).until(d -> {
                String cls = searchBtn.getDomAttribute("class");
                return cls == null || !cls.contains("ant-btn-loading");
            });
        } catch (TimeoutException ignored) {
            // Proceed to result verification
        }
        waitForSeconds();
    }

    private boolean isElementVisible(String xpath) {
        for (WebElement element : driver.findElements(By.xpath(xpath))) {
            try {
                if (displayedMethod(element)) {
                    return true;
                }
            } catch (Exception ignored) {
                // Ignore stale elements
            }
        }
        return false;
    }
}
