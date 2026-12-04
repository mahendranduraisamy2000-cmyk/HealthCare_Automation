package com.egypt.page;

import java.time.Duration;
import java.util.ArrayList;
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

public class SearchPracticePage extends BaseClass {

    // Navigation Locators (Ant Design Sidebar)
    private static final String SEARCH_MODIFY_MENU =
            "//span[@class='sidebar-label' and contains(normalize-space(),'Search/Modify')]";

    // Page Headings
    private static final String MODIFY_PRACTICE_HEADING =
            "//*[self::h1 or self::h2 or self::h3 or self::span or self::div][contains(normalize-space(),'Practice Management') or contains(normalize-space(),'Modify Practice') or contains(normalize-space(),'Search Practice')]";
    private static final String MODIFY_PROFILE_HEADING =
            "//*[self::h1 or self::h2 or self::h3 or self::span or self::div][contains(normalize-space(),'Modify Profile') or contains(normalize-space(),'Practice Profile') or contains(normalize-space(),'Edit Practice')]";

    // Search Filter Inputs (verified QA DOM IDs on /ehb-QA/practice/search)
    private static final String PRACTICE_NAME_INPUT = "//input[@id='practiceName']";
    private static final String CITY_INPUT = "//input[@id='city']";
    private static final String POSTAL_CODE_INPUT = "//input[@id='zip']";

    // Search Filter Dropdowns (verified Ant Design Select containers & search inputs)
    private static final String CLASSIFICATION_DDN =
            "//input[@id='classification']/ancestor::div[contains(@class,'ant-select')][1]";
    private static final String CLASSIFICATION_INPUT = "//input[@id='classification']";
    private static final String ORGANIZATION_TYPE_DDN =
            "//input[@id='orgCode']/ancestor::div[contains(@class,'ant-select')][1]";
    private static final String ORGANIZATION_TYPE_INPUT = "//input[@id='orgCode']";
    private static final String GOVERNORATE_DDN =
            "//input[@id='stateCode']/ancestor::div[contains(@class,'ant-select')][1]";
    private static final String GOVERNORATE_INPUT = "//input[@id='stateCode']";

    // Action Buttons
    private static final String SEARCH_PRACTICES_BTN =
            "//button[contains(normalize-space(),'Search Practices') or .//span[contains(normalize-space(),'Search Practices')] or normalize-space()='Search' or .//span[normalize-space()='Search']]";
    private static final String RESET_BTN =
            "//button[normalize-space()='Reset' or .//span[normalize-space()='Reset'] or normalize-space()='Clear' or .//span[normalize-space()='Clear']]";

    // Results Table, Empty State, Count, Pagination & Edit Actions
    private static final String RESULT_ROWS =
            "//div[contains(@class,'ant-table')]//tbody//tr[not(contains(@class,'ant-table-placeholder')) "
            + "and not(contains(@class,'measure')) "
            + "and not(contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'no record')) "
            + "and not(contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'did not yield')) "
            + "and not(contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'no data'))]";
    private static final String NO_RECORDS_MSG =
            "//*[contains(@class,'ant-empty') "
            + "or contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'no records found') "
            + "or contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'no record') "
            + "or contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'did not yield') "
            + "or contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'no data')]";
    private static final String VALIDATION_MSG =
            "//*[contains(@class,'ant-form-item-explain-error') or contains(@class,'error') or contains(@class,'invalid') or contains(@class,'toast') or contains(@class,'alert') or @role='alert'][normalize-space()!='']";
    private static final String RESULT_COUNT_LABEL =
            "//*[contains(@class,'ant-pagination-total-text') "
            + "or contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'search results') "
            + "or contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'total') "
            + "or contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'found') "
            + "or contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'showing')]";
    private static final String NEXT_PAGE_BTN =
            "//li[contains(@class,'ant-pagination-next')]//button | //li[contains(@class,'ant-pagination-next')]";
    private static final String PREV_PAGE_BTN =
            "//li[contains(@class,'ant-pagination-prev')]//button | //li[contains(@class,'ant-pagination-prev')]";
    private static final String EDIT_ACTION_IN_ROWS =
            "//div[contains(@class,'ant-table')]//tbody//tr//*[normalize-space()='Edit' or normalize-space()='Modify' or @aria-label='edit' or contains(@title,'Edit')]";

    private WebDriver driver;

    public SearchPracticePage(WebDriver driver) {
        if (driver == null) {
            throw new IllegalArgumentException(
                    "WebDriver is NULL. Initialize driver before creating SearchPracticePage.");
        }
        this.driver = driver;
        PageFactory.initElements(driver, this);
    }

    @FindBy(xpath = SEARCH_MODIFY_MENU)
    private WebElement searchModifyMenu;

    @FindBy(xpath = MODIFY_PRACTICE_HEADING)
    private WebElement modifyPracticeHeading;

    @FindBy(xpath = MODIFY_PROFILE_HEADING)
    private WebElement modifyProfileHeading;

    @FindBy(xpath = PRACTICE_NAME_INPUT)
    private WebElement practiceNameInput;

    @FindBy(xpath = CITY_INPUT)
    private WebElement cityInput;

    @FindBy(xpath = POSTAL_CODE_INPUT)
    private WebElement postalCodeInput;

    @FindBy(xpath = CLASSIFICATION_DDN)
    private WebElement classificationDropdown;

    @FindBy(xpath = CLASSIFICATION_INPUT)
    private WebElement classificationInput;

    @FindBy(xpath = ORGANIZATION_TYPE_DDN)
    private WebElement organizationTypeDropdown;

    @FindBy(xpath = ORGANIZATION_TYPE_INPUT)
    private WebElement organizationTypeInput;

    @FindBy(xpath = GOVERNORATE_DDN)
    private WebElement governorateDropdown;

    @FindBy(xpath = GOVERNORATE_INPUT)
    private WebElement governorateInput;

    @FindBy(xpath = SEARCH_PRACTICES_BTN)
    private WebElement searchPracticesBtn;

    @FindBy(xpath = RESET_BTN)
    private WebElement resetBtn;

    // -------------------------------------------------------------------------
    // Navigation & Page State
    // -------------------------------------------------------------------------

    public void navigateToSearchModifyPractice() {
        // Wait for post-login dashboard sidebar before navigating
        webdriverWait(ConfigReader.getInt("wait.explicit"), searchModifyMenu);
        if (!getApplnUrl().toLowerCase().contains("/practice/search")) {
            String appUrl = ConfigReader.get("app.url");
            int idx = appUrl.toLowerCase().indexOf("/ehb-qa");
            String baseUrl = idx >= 0 ? appUrl.substring(0, idx + "/ehb-QA".length()) : appUrl;
            goToUrl(baseUrl + "/practice/search");
        }
        webdriverWait(ConfigReader.getInt("wait.explicit"), practiceNameInput);
    }

    public boolean isModifyPracticeSearchPageDisplayed() {
        webdriverWait(15, practiceNameInput);
        boolean headingOrUrl = isElementPresentAndVisible(MODIFY_PRACTICE_HEADING)
                || getApplnUrl().toLowerCase().contains("practice");
        return displayedMethod(practiceNameInput) && headingOrUrl;
    }

    public boolean isModifyProfilePageDisplayed() {
        try {
            webdriverWait(15, modifyProfileHeading);
            return displayedMethod(modifyProfileHeading);
        } catch (Exception e) {
            String url = getApplnUrl().toLowerCase();
            return url.contains("modify") || url.contains("edit") || url.contains("profile");
        }
    }

    public boolean isSelectedPracticeOpened(String expectedPracticeName) {
        if (expectedPracticeName == null || expectedPracticeName.trim().isEmpty()) {
            return false;
        }
        String expected = expectedPracticeName.trim().toLowerCase();
        String currentInputVal = getPracticeNameValue().toLowerCase();
        if (currentInputVal.contains(expected)) {
            return true;
        }
        String pageSource = driver.getPageSource();
        return pageSource != null && pageSource.toLowerCase().contains(expected);
    }

    // -------------------------------------------------------------------------
    // Filter Field Actions
    // -------------------------------------------------------------------------

    public void enterPracticeName(String practiceName) {
        clearAndType(practiceNameInput, practiceName);
    }

    public String getPracticeNameValue() {
        return safeGetValue(practiceNameInput);
    }

    public void enterCity(String city) {
        clearAndType(cityInput, city);
    }

    public String getCityValue() {
        return safeGetValue(cityInput);
    }

    public void enterPostalCode(String postalCode) {
        clearAndType(postalCodeInput, postalCode);
    }

    public String getPostalCodeValue() {
        return safeGetValue(postalCodeInput);
    }

    public void selectClassification(String classification) {
        selectAntDropdownOption(classificationDropdown, classificationInput, classification);
    }

    public String getSelectedClassification() {
        return getSelectedDropdownValue(classificationDropdown, CLASSIFICATION_INPUT);
    }

    public void selectOrganizationType(String organizationType) {
        selectAntDropdownOption(organizationTypeDropdown, organizationTypeInput, organizationType);
    }

    public String getSelectedOrganizationType() {
        return getSelectedDropdownValue(organizationTypeDropdown, ORGANIZATION_TYPE_INPUT);
    }

    public void selectGovernorate(String governorate) {
        selectAntDropdownOption(governorateDropdown, governorateInput, governorate);
    }

    public String getSelectedGovernorate() {
        return getSelectedDropdownValue(governorateDropdown, GOVERNORATE_INPUT);
    }

    // -------------------------------------------------------------------------
    // Button & Pagination Actions
    // -------------------------------------------------------------------------

    public void clickSearchPractices() {
        clickableOfElementWait(10, searchPracticesBtn);
        elementClick(searchPracticesBtn);
        waitForSearchToFinish();
    }

    public void clickReset() {
        clickableOfElementWait(10, resetBtn);
        elementClick(resetBtn);
    }

    public void clickEditForPractice(String practiceName) {
        String rowEditXpath =
                "//div[contains(@class,'ant-table')]//tbody//tr[contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'"
                + practiceName.trim().toLowerCase().replace("'", "")
                + "')]//*[normalize-space()='Edit' or normalize-space()='Modify' or @aria-label='edit' or contains(@title,'Edit')][1]";
        List<WebElement> rowEdits = driver.findElements(By.xpath(rowEditXpath));
        if (!rowEdits.isEmpty()) {
            clickableOfElementWait(10, rowEdits.get(0));
            elementClick(rowEdits.get(0));
        } else {
            WebElement firstEdit = findLocatorByXpath("(" + EDIT_ACTION_IN_ROWS + ")[1]");
            clickableOfElementWait(10, firstEdit);
            elementClick(firstEdit);
        }
        waitForSeconds();
    }

    public boolean isNextPageEnabled() {
        List<WebElement> nextItems = driver.findElements(By.xpath("//li[contains(@class,'ant-pagination-next')]"));
        if (nextItems.isEmpty()) {
            return false;
        }
        String cls = nextItems.get(0).getDomAttribute("class");
        String ariaDisabled = nextItems.get(0).getDomAttribute("aria-disabled");
        return (cls == null || !cls.contains("ant-pagination-disabled"))
                && !"true".equalsIgnoreCase(ariaDisabled);
    }

    public boolean clickNextPage() {
        if (!isNextPageEnabled()) {
            return false;
        }
        WebElement nextBtn = findLocatorByXpath(NEXT_PAGE_BTN);
        clickableOfElementWait(10, nextBtn);
        elementClick(nextBtn);
        waitForSeconds();
        return true;
    }

    public boolean isPreviousPageEnabled() {
        List<WebElement> prevItems = driver.findElements(By.xpath("//li[contains(@class,'ant-pagination-prev')]"));
        if (prevItems.isEmpty()) {
            return false;
        }
        String cls = prevItems.get(0).getDomAttribute("class");
        String ariaDisabled = prevItems.get(0).getDomAttribute("aria-disabled");
        return (cls == null || !cls.contains("ant-pagination-disabled"))
                && !"true".equalsIgnoreCase(ariaDisabled);
    }

    public boolean clickPreviousPage() {
        if (!isPreviousPageEnabled()) {
            return false;
        }
        WebElement prevBtn = findLocatorByXpath(PREV_PAGE_BTN);
        clickableOfElementWait(10, prevBtn);
        elementClick(prevBtn);
        waitForSeconds();
        return true;
    }

    // -------------------------------------------------------------------------
    // Result, Reset & Validation Checks
    // -------------------------------------------------------------------------

    public List<String> getSearchResultRowTexts() {
        List<String> rowsText = new ArrayList<>();
        List<WebElement> rows = driver.findElements(By.xpath(RESULT_ROWS));
        for (WebElement row : rows) {
            if (displayedMethod(row)) {
                String text = row.getText().trim();
                if (!text.isEmpty()) {
                    rowsText.add(text);
                }
            }
        }
        return rowsText;
    }

    public boolean hasSearchResults() {
        return !getSearchResultRowTexts().isEmpty();
    }

    public boolean isMatchingTextDisplayedInResults(String expectedText) {
        if (expectedText == null || expectedText.trim().isEmpty()) {
            return false;
        }
        String lower = expectedText.trim().toLowerCase();
        for (String rowText : getSearchResultRowTexts()) {
            if (rowText.toLowerCase().contains(lower)) {
                return true;
            }
        }
        return false;
    }

    public boolean doAllRowsContainText(String expectedText) {
        List<String> rows = getSearchResultRowTexts();
        if (rows.isEmpty() || expectedText == null || expectedText.trim().isEmpty()) {
            return false;
        }
        String lower = expectedText.trim().toLowerCase();
        for (String rowText : rows) {
            if (!rowText.toLowerCase().contains(lower)) {
                return false;
            }
        }
        return true;
    }

    public boolean isEditActionAvailable() {
        return isElementPresentAndVisible(EDIT_ACTION_IN_ROWS);
    }

    public boolean isNoRecordsMessageDisplayed() {
        return isElementPresentAndVisible(NO_RECORDS_MSG);
    }

    public boolean isValidationMessageDisplayed() {
        return isElementPresentAndVisible(VALIDATION_MSG);
    }

    public boolean isResultCountDisplayed() {
        return isElementPresentAndVisible(RESULT_COUNT_LABEL);
    }

    public boolean hasNoApplicationError() {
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

    public boolean isDropdownAtDefault(String selectedValue) {
        if (selectedValue == null || selectedValue.trim().isEmpty()) {
            return true;
        }
        String lower = selectedValue.trim().toLowerCase();
        return lower.startsWith("select") || lower.equals("all") || lower.equals("--select--");
    }

    public boolean isInvalidPostalCodeHandled(String attemptedPostalCode) {
        String currentVal = getPostalCodeValue();
        boolean rejectedByInput = attemptedPostalCode != null
                && !attemptedPostalCode.trim().equals(currentVal);
        return rejectedByInput
                || isValidationMessageDisplayed()
                || isNoRecordsMessageDisplayed()
                || !hasSearchResults();
    }

    public boolean hasDuplicateRows(List<String> rows) {
        Set<String> unique = new HashSet<>(rows);
        return unique.size() < rows.size();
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

    private void selectAntDropdownOption(WebElement dropdownContainer, WebElement searchInput, String optionText) {
        if (optionText == null || optionText.trim().isEmpty()) {
            return;
        }
        webdriverWait(10, dropdownContainer);
        if ("select".equalsIgnoreCase(dropdownContainer.getTagName())) {
            selectByVisiableText(dropdownContainer, optionText);
            return;
        }
        clickableOfElementWait(10, dropdownContainer);
        elementClick(dropdownContainer);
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
            sendKeysAndEnter(searchInput, optionText);
        }
    }

    private String getSelectedDropdownValue(WebElement dropdownContainer, String inputXpath) {
        if ("select".equalsIgnoreCase(dropdownContainer.getTagName())) {
            String first = getfirstOption(dropdownContainer);
            return first == null ? "" : first.trim();
        }
        List<WebElement> selected = driver.findElements(By.xpath(
                inputXpath + "/ancestor::div[contains(@class,'ant-select-selector')]//span[contains(@class,'ant-select-selection-item')]"));
        return selected.isEmpty() ? "" : selected.get(0).getText().trim();
    }

    private void waitForSearchToFinish() {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(15)).until(d -> {
                String cls = searchPracticesBtn.getDomAttribute("class");
                return cls == null || !cls.contains("ant-btn-loading");
            });
        } catch (TimeoutException ignored) {
            // Proceed to result verification
        }
        waitForSeconds();
    }

    private boolean isElementPresentAndVisible(String xpath) {
        List<WebElement> elements = driver.findElements(By.xpath(xpath));
        for (WebElement element : elements) {
            try {
                if (displayedMethod(element)) {
                    return true;
                }
            } catch (Exception ignored) {
                // Ignore stale or detached element
            }
        }
        return false;
    }
}
