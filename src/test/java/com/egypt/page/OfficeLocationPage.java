package com.egypt.page;

import java.util.List;
import java.util.Map;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

import com.egypt.utills.BaseClass;
import com.egypt.utills.ConfigReader;

/**
 * Office Location page object - all locators verified against the QA DOM (Ant Design UI).
 * Pages: Create (Location Details -> Confirm -> Complete), Search, View (tabs), Modify.
 */
public class OfficeLocationPage extends BaseClass {

    // ---------- Navigation ----------
    private static final String PRACTICE_DETAILS_MENU = "//span[@class='sidebar-label' and normalize-space()='Practice Details']";
    private static final String OFFICE_LOCATION_MENU = "//a[contains(@class,'submenu-item') and contains(@href,'/location/create') and normalize-space()='Office Location']";
    private static final String BACK_TO_SEARCH_BTN = "//button[normalize-space()='Back to Search']";

    // ---------- Create / Modify form ----------
    private static final String COMPANY_NAME = "//input[@id='prName']";
    private static final String FACILITY_NAME = "//input[@id='oName']";
    private static final String FIRST_NAME = "//input[@id='cFirstName']";
    private static final String LAST_NAME = "//input[@id='cLastName']";
    private static final String ADDRESS1 = "//input[@id='oAddress1']";
    private static final String CITY = "//input[@id='oCity']";
    private static final String GOVERNORATE = "//input[@id='oStateCode']";
    private static final String POSTAL_CODE = "//input[@id='oZip']";
    private static final String DAY_PHONE = "//input[@id='oTelephone1']";
    private static final String EMAIL = "//input[@id='oEmail']";
    private static final String LOCAL_MEDICINE_DISCOUNT = "//input[@id='localDrugDiscount']";
    private static final String IMPORTED_MEDICINE_DISCOUNT = "//input[@id='importDrugDiscount']";
    private static final String LICENSE_ISSUE_DATE = "//input[@id='facilityIdMOHIssue']";
    private static final String LICENSE_EXPIRY_DATE = "//input[@id='facilityIdMOHExpiry']";
    private static final String SELECT_OPTION = "//div[contains(@class,'ant-select-dropdown') and not(contains(@class,'hidden'))]//div[contains(@class,'ant-select-item-option') and @title='%s']";

    // ---------- Create wizard buttons ----------
    private static final String CONTINUE_BTN = "//button[@type='submit' and normalize-space()='Continue']";
    private static final String CLEAR_BTN = "//button[normalize-space()='Clear']";
    private static final String CREATE_LOCATION_BTN = "//button[normalize-space()='Create Location']";
    private static final String CREATE_ANOTHER_BTN = "//button[contains(normalize-space(),'Create Another')]";
    private static final String BACK_TO_EDIT_BTN = "//button[normalize-space()='Back to Edit']";
    private static final String SUBMIT_BTN = "//button[@type='submit' and normalize-space()='Submit']";
    private static final String MODIFY_CONFIRM_BTN = "//button[contains(@class,'ant-btn-primary') and not(@type='submit') and not(contains(normalize-space(),'Back'))]";
    private static final String CHANGES_SAVED = "//*[contains(normalize-space(),'Changes saved') or contains(normalize-space(),'Updated Successfully') or contains(normalize-space(),'updated successfully')][not(contains(@class,'ant-steps'))]";

    // ---------- Search page ----------
    private static final String SEARCH_FACILITY_NAME = "//input[@id='facilityName']";
    private static final String SEARCH_CITY = "//input[@id='city']";
    private static final String SEARCH_GOVERNORATE = "//input[@id='stateCode']/ancestor::div[contains(@class,'ant-select-selector')]";
    private static final String SEARCH_AGAIN_BTN = "//button[normalize-space()='Search Again' or normalize-space()='Search']";
    private static final String RESULT_COUNT = "//*[starts-with(normalize-space(),'Found') and contains(normalize-space(),'Records')]";
    private static final String RESULT_ROWS = "//tr[contains(@class,'ant-table-row')]";
    private static final String NO_DATA = "//*[contains(@class,'ant-empty-description') or normalize-space()='No data']";
    private static final String ROW_VIEW_BTN = "(//tr[contains(@class,'ant-table-row')]//button[normalize-space()='View'])[1]";
    private static final String ROW_EDIT_BTN = "(//tr[contains(@class,'ant-table-row')]//button[normalize-space()='Edit'])[1]";

    // ---------- View page ----------
    private static final String VIEW_HEADER = "//h1[starts-with(normalize-space(),'Location:')] | //h2[starts-with(normalize-space(),'Location:')] | //h3[starts-with(normalize-space(),'Location:')] | //h4[starts-with(normalize-space(),'Location:')]";
    private static final String MODIFY_BTN = "//button[normalize-space()='Modify']";
    private static final String TAB = "//div[@role='tab' and normalize-space()='%s']";
    private static final String ACTIVE_TAB_PANE = "//div[contains(@class,'ant-tabs-tabpane-active')]";

    // ---------- Messages ----------
    private static final String CREATE_LOCATION_HEADER = "//h2[contains(normalize-space(),'Create Location')]";
    private static final String CONFIRM_HEADER = "//*[normalize-space()='Confirm New Location']";
    private static final String ACTIVE_STEP_TITLE = "//div[contains(@class,'ant-steps-item-process')]//div[@class='ant-steps-item-title']";
    private static final String ERROR_MESSAGES = "//div[contains(@class,'ant-form-item-explain-error')][normalize-space()!='']";
    private static final String FIELD_ERROR = "//*[@id='%s']/ancestor::div[contains(concat(' ',normalize-space(@class),' '),' ant-form-item ')][1]//div[contains(@class,'ant-form-item-explain-error')]";
    private static final String ALERT_MESSAGE = "//div[contains(@class,'ant-message-notice') or contains(@class,'ant-notification-notice') or (@role='alert' and contains(@class,'ant-alert'))]";
    private static final String SUCCESS_MESSAGE = "//*[normalize-space()='Location Created Successfully']";
    private static final String LOCATION_ID = "//*[starts-with(normalize-space(),'Location ID:')]";

    /** Feature-file field key -> input id (Create / Modify form) */
    private static final Map<String, String> FIELD_IDS = Map.ofEntries(
            Map.entry("companyName", "prName"),
            Map.entry("facilityName", "oName"),
            Map.entry("firstName", "cFirstName"),
            Map.entry("lastName", "cLastName"),
            Map.entry("address1", "oAddress1"),
            Map.entry("city", "oCity"),
            Map.entry("governorate", "oStateCode"),
            Map.entry("postalCode", "oZip"),
            Map.entry("dayPhone", "oTelephone1"),
            Map.entry("email", "oEmail"),
            Map.entry("localMedicineDiscount", "localDrugDiscount"),
            Map.entry("importedMedicineDiscount", "importDrugDiscount"));

    private WebDriver driver;

    // Constructor
    public OfficeLocationPage(WebDriver driver) {

        if (driver == null) {
            throw new IllegalArgumentException(
                "WebDriver is NULL. Initialize driver before creating OfficeLocationPage."
            );
        }

        this.driver = driver;
        PageFactory.initElements(driver, this);
    }

    @FindBy(xpath = PRACTICE_DETAILS_MENU)
    private WebElement practiceDetailsMenu;

    @FindBy(xpath = OFFICE_LOCATION_MENU)
    private WebElement officeLocationMenu;

    @FindBy(xpath = BACK_TO_SEARCH_BTN)
    private WebElement backToSearchBtn;

    @FindBy(xpath = COMPANY_NAME)
    private WebElement companyName;

    @FindBy(xpath = FACILITY_NAME)
    private WebElement facilityName;

    @FindBy(xpath = CITY)
    private WebElement city;

    @FindBy(xpath = GOVERNORATE)
    private WebElement governorate;

    @FindBy(xpath = POSTAL_CODE)
    private WebElement postalCode;

    @FindBy(xpath = DAY_PHONE)
    private WebElement dayPhone;

    @FindBy(xpath = EMAIL)
    private WebElement email;

    @FindBy(xpath = LOCAL_MEDICINE_DISCOUNT)
    private WebElement localMedicineDiscount;

    @FindBy(xpath = IMPORTED_MEDICINE_DISCOUNT)
    private WebElement importedMedicineDiscount;

    @FindBy(xpath = LICENSE_ISSUE_DATE)
    private WebElement licenseIssueDate;

    @FindBy(xpath = LICENSE_EXPIRY_DATE)
    private WebElement licenseExpiryDate;

    @FindBy(xpath = CONTINUE_BTN)
    private WebElement continueBtn;

    @FindBy(xpath = CLEAR_BTN)
    private WebElement clearBtn;

    @FindBy(xpath = CREATE_LOCATION_BTN)
    private WebElement createLocationBtn;

    @FindBy(xpath = BACK_TO_EDIT_BTN)
    private WebElement backToEditBtn;

    @FindBy(xpath = SUBMIT_BTN)
    private WebElement submitBtn;

    @FindBy(xpath = SEARCH_FACILITY_NAME)
    private WebElement searchFacilityName;

    @FindBy(xpath = SEARCH_CITY)
    private WebElement searchCity;

    @FindBy(xpath = SEARCH_GOVERNORATE)
    private WebElement searchGovernorate;

    @FindBy(xpath = SEARCH_AGAIN_BTN)
    private WebElement searchAgainBtn;

    @FindBy(xpath = ROW_VIEW_BTN)
    private WebElement rowViewBtn;

    @FindBy(xpath = ROW_EDIT_BTN)
    private WebElement rowEditBtn;

    @FindBy(xpath = MODIFY_BTN)
    private WebElement modifyBtn;

    @FindBy(xpath = SUCCESS_MESSAGE)
    private WebElement successMessage;

    @FindBy(xpath = LOCATION_ID)
    private WebElement locationId;

    private int explicitWait() {
        return ConfigReader.getInt("wait.explicit");
    }

    // ---------- Navigation actions ----------
    public void clickPracticeDetails() {
        WebElement menu = clickableOfElementWait(explicitWait(), practiceDetailsMenu);
        safeClickBtn(menu);
    }

    private void ensurePracticeDetailsExpanded() {
        if (!isVisible(OFFICE_LOCATION_MENU)) {
            clickPracticeDetails();
            try {
                explicitWaitDriver(5).until(
                        org.openqa.selenium.support.ui.ExpectedConditions.elementToBeClickable(By.xpath(OFFICE_LOCATION_MENU)));
            } catch (Exception e) {
                if (!isVisible(OFFICE_LOCATION_MENU)) {
                    jsClick(practiceDetailsMenu);
                    explicitWaitDriver(5).until(
                            org.openqa.selenium.support.ui.ExpectedConditions.elementToBeClickable(By.xpath(OFFICE_LOCATION_MENU)));
                }
            }
        }
    }

    public void clickOfficeLocation() {
        ensurePracticeDetailsExpanded();
        WebElement link = clickableOfElementWait(explicitWait(), officeLocationMenu);
        safeClickBtn(link);
        try {
            explicitWaitDriver(8).until(d -> d.getCurrentUrl().contains("/location")
                    && (!d.findElements(By.xpath(FACILITY_NAME)).isEmpty()
                            || !d.findElements(By.xpath(BACK_TO_SEARCH_BTN)).isEmpty()));
        } catch (Exception e) {
            // Retry SPA click once if the first click landed during sidebar accordion transition
            ensurePracticeDetailsExpanded();
            WebElement retryLink = clickableOfElementWait(explicitWait(), officeLocationMenu);
            jsClick(retryLink);
        }
    }

    public void clickBackToSearch() {
        WebElement btn = clickableOfElementWait(explicitWait(), backToSearchBtn);
        safeClickBtn(btn);
        try {
            explicitWaitDriver(5).until(d -> d.getCurrentUrl().contains("/location/search")
                    || !d.findElements(By.xpath(SEARCH_FACILITY_NAME)).isEmpty());
        } catch (Exception e) {
            if (isVisible(BACK_TO_SEARCH_BTN)) {
                jsClick(backToSearchBtn);
            }
        }
    }

    public boolean isPresent(String xpath) {
        return !driver.findElements(By.xpath(xpath)).isEmpty();
    }

    /** True only when the element exists AND is visible (collapsed menus exist in the DOM but are hidden). */
    public boolean isVisible(String xpath) {
        List<WebElement> elements = driver.findElements(By.xpath(xpath));
        return !elements.isEmpty() && displayedMethod(elements.get(0));
    }

    /** Practice Details > Office Location opens the Create Location page directly via SPA routing. */
    public void openCreateLocation() {
        if (!isPresent(FACILITY_NAME) || isPresent(SUBMIT_BTN) || isPresent(SUCCESS_MESSAGE)) {
            if (isPresent(SUCCESS_MESSAGE) && isVisible(CREATE_ANOTHER_BTN)) {
                clickCreateAnother();
            } else {
                clickOfficeLocation();
                try {
                    explicitWaitDriver(8).until(
                            org.openqa.selenium.support.ui.ExpectedConditions.visibilityOfElementLocated(By.xpath(FACILITY_NAME)));
                } catch (Exception e) {
                    // If already on /location/create (e.g. Confirm/Complete), bounce via Back to Search -> Office Location
                    if (isVisible(BACK_TO_SEARCH_BTN)) {
                        clickBackToSearch();
                        explicitWaitDriver(8).until(
                                org.openqa.selenium.support.ui.ExpectedConditions.visibilityOfElementLocated(By.xpath(SEARCH_FACILITY_NAME)));
                    }
                    clickOfficeLocation();
                }
            }
        }
        webdriverWait(explicitWait(), facilityName);
    }

    /** Opens the Office Location search page via SPA routing (avoids deep-link reload spinner in QA). */
    public void openSearchLocation() {
        if (!isVisible(SEARCH_FACILITY_NAME)) {
            if (isVisible(BACK_TO_SEARCH_BTN)) {
                clickBackToSearch();
            } else {
                clickOfficeLocation();
                explicitWaitDriver(explicitWait()).until(
                        org.openqa.selenium.support.ui.ExpectedConditions.elementToBeClickable(By.xpath(BACK_TO_SEARCH_BTN)));
                clickBackToSearch();
            }
        }
        webdriverWait(explicitWait(), searchFacilityName);
    }

    /** Waits until the element located by the XPath is visible and returns it. */
    private WebElement waitFor(String xpath) {
        return new org.openqa.selenium.support.ui.WebDriverWait(driver, java.time.Duration.ofSeconds(explicitWait()))
                .until(org.openqa.selenium.support.ui.ExpectedConditions.visibilityOfElementLocated(By.xpath(xpath)));
    }

    // ---------- Form actions ----------
    private WebElement field(String key) {
        String id = FIELD_IDS.get(key);
        if (id == null) {
            throw new IllegalArgumentException("Unknown field: " + key);
        }
        return findLocatorById(id);
    }

    /** Clears the field with Ctrl+A / Delete (React-controlled inputs ignore WebElement.clear()). */
    private void clearField(WebElement element) {
        webdriverWait(explicitWait(), element);
        element.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.DELETE);
    }

    private void type(WebElement element, String value) {
        clearField(element);
        if (value != null && !value.isEmpty()) {
            elementSendKeys(element, value);
        }
    }

    public void enterField(String key, String value) {
        if ("governorate".equals(key)) {
            selectGovernorate(value);
        } else {
            type(field(key), value);
        }
    }

    /** Fills every key in the map (governorate is selected from the dropdown). */
    public void enterLocationDetails(Map<String, String> data) {
        for (Map.Entry<String, String> entry : data.entrySet()) {
            if (entry.getValue() != null) {
                enterField(entry.getKey(), entry.getValue());
            }
        }
    }

    public void clearMandatoryFields() {
        for (String key : List.of("facilityName", "firstName", "lastName", "address1", "city", "dayPhone")) {
            clearField(field(key));
        }
    }

    public void enterFacilityName(String value) {
        type(facilityName, value);
    }

    public void enterCity(String value) {
        type(city, value);
    }

    public void enterEmail(String value) {
        type(email, value);
    }

    public void enterDayPhone(String value) {
        type(dayPhone, value);
    }

    public void enterPostalCode(String value) {
        type(postalCode, value);
    }

    public void enterDiscount(String fieldName, String value) {
        if (fieldName.equalsIgnoreCase("Local Medicine")) {
            type(localMedicineDiscount, value);
        } else {
            type(importedMedicineDiscount, value);
        }
    }

    private void enterAntDatePicker(WebElement input, String value) {
        String uiDate = value;
        String isoTitle = value;
        if (value != null && value.matches("\\d{4}-\\d{2}-\\d{2}")) {
            String[] p = value.split("-");
            uiDate = p[1] + "/" + p[2] + "/" + p[0];
        } else if (value != null && value.matches("\\d{2}/\\d{2}/\\d{4}")) {
            String[] p = value.split("/");
            isoTitle = p[2] + "-" + p[0] + "-" + p[1];
        }
        scrollElementToCenter(input);
        type(input, uiDate);
        By exactCell = By.xpath(
                "//div[contains(@class,'ant-picker-dropdown') and not(contains(@class,'ant-picker-dropdown-hidden'))]//td[contains(@class,'ant-picker-cell') and @title='"
                        + isoTitle + "']");
        try {
            WebElement cell = explicitWaitDriver(3).until(d -> {
                List<WebElement> list = d.findElements(exactCell);
                return list.isEmpty() ? null : list.get(0);
            });
            String cls = cell.getDomAttribute("class");
            if (cls != null && cls.contains("ant-picker-cell-disabled")) {
                input.sendKeys(Keys.ESCAPE);
            } else {
                jsClick(cell);
            }
        } catch (Exception ignored) {
            input.sendKeys(Keys.TAB);
        }
        try {
            explicitWaitDriver(2).until(d -> d.findElements(By.xpath(
                    "//div[contains(@class,'ant-picker-dropdown') and not(contains(@class,'ant-picker-dropdown-hidden'))]"))
                    .isEmpty());
        } catch (Exception ignored) {
        }
    }

    public void enterLicenseIssueDate(String value) {
        enterAntDatePicker(licenseIssueDate, value);
    }

    public void enterLicenseExpiryDate(String value) {
        enterAntDatePicker(licenseExpiryDate, value);
    }

    /** Ant Design searchable select: scroll to center, open, type and pick the matching option. */
    public void selectGovernorate(String value) {
        scrollElementToCenter(governorate);
        try {
            elementClick(governorate);
        } catch (Exception e) {
            jsClick(governorate);
        }
        governorate.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.DELETE);
        elementSendKeys(governorate, value);
        By optLoc = By.xpath(
                "//div[contains(@class,'ant-select-dropdown') and not(contains(@class,'ant-select-dropdown-hidden'))]//div[contains(@class,'ant-select-item-option') and (@title='"
                        + value + "' or @title='" + value + " Governorate' or contains(@title,'" + value + "'))]");
        try {
            WebElement opt = explicitWaitDriver(5).until(d -> {
                List<WebElement> list = d.findElements(optLoc);
                return list.isEmpty() ? null : list.get(0);
            });
            jsClick(opt);
        } catch (Exception e) {
            governorate.sendKeys(Keys.ENTER);
        }
        waitForAntSpinnersToDisappear();
    }

    public void clickCreateAnother() {
        WebElement btn = waitFor(CREATE_ANOTHER_BTN);
        safeClickBtn(btn);
        webdriverWait(explicitWait(), facilityName);
        waitForAntSpinnersToDisappear();
    }

    /** Extracts the displayed Governorate value from the Location Details View tab (Ant Descriptions or text). */
    public String getViewGovernorateText() {
        List<WebElement> cells = driver.findElements(By.xpath(
                "//th[contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'governorate')]/following-sibling::td[1]"
                        + " | //span[contains(@class,'ant-descriptions-item-label') and contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'governorate')]/following-sibling::span[contains(@class,'ant-descriptions-item-content')][1]"
                        + " | //*[contains(@class,'ant-descriptions-item')][.//*[contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'governorate')]]//*[contains(@class,'ant-descriptions-item-content')]"));
        for (WebElement cell : cells) {
            String txt = cell.getText().trim();
            if (!txt.isEmpty()) {
                return txt;
            }
        }
        String text = getActiveTabText();
        String[] lines = text.split("\\r?\\n");
        for (int i = 0; i < lines.length; i++) {
            String line = lines[i].trim();
            if (line.equalsIgnoreCase("Governorate") && i + 1 < lines.length) {
                return lines[i + 1].trim();
            }
            if (line.toLowerCase().contains("governorate")) {
                String rest = line.replaceFirst("(?i).*governorate\\s*:?\\s*", "").trim();
                if (!rest.isEmpty()) {
                    return rest;
                }
            }
        }
        return "";
    }

    public String getFieldValue(String key) {
        if ("governorate".equals(key)) {
            return getSelectedGovernorate();
        }
        return getDomProperty(field(key), "value");
    }

    public String getSelectedGovernorate() {
        List<WebElement> selected = driver.findElements(By.xpath(
                GOVERNORATE + "/ancestor::div[contains(@class,'ant-select-selector')]//span[contains(@class,'ant-select-selection-item')]"));
        return selected.isEmpty() ? "" : selected.get(0).getText();
    }

    public int getMaxLength(String key) {
        String max = getDomProperty(field(key), "maxLength");
        return max == null || max.isEmpty() ? -1 : Integer.parseInt(max);
    }

    public boolean isReadOnly(String key) {
        return "true".equals(getDomProperty(field(key), "readOnly"));
    }

    // ---------- Create wizard buttons ----------
    private void safeClickBtn(WebElement btn) {
        scrollElementToCenter(btn);
        try {
            elementClick(btn);
        } catch (Exception e) {
            jsClick(btn);
        }
    }

    public void clickContinue() {
        safeClickBtn(continueBtn);
    }

    public void clickClear() {
        safeClickBtn(clearBtn);
    }

    public void clickCreateLocationBtn() {
        safeClickBtn(createLocationBtn);
    }

    public void doubleClickCreateLocationBtn() {
        webdriverWait(explicitWait(), createLocationBtn);
        scrollElementToCenter(createLocationBtn);
        doubleClick(createLocationBtn);
    }

    public void clickBackToEdit() {
        safeClickBtn(backToEditBtn);
    }

    // ---------- Search ----------
    public void enterSearchFacilityName(String value) {
        type(searchFacilityName, value);
    }

    public void enterSearchCity(String value) {
        type(searchCity, value);
    }

    /** Search Governorate Ant select: open, type to filter if searchable, and click matching option. */
    public void selectSearchGovernorate(String value) {
        scrollElementToCenter(searchGovernorate);
        String option = "//div[contains(@class,'ant-select-dropdown') and not(contains(@class,'ant-select-dropdown-hidden'))]//div[contains(@class,'ant-select-item-option') and (@title='"
                + value + "' or @title='" + value + " Governorate' or contains(@title,'" + value + "'))]";
        for (int attempt = 0; attempt < 2; attempt++) {
            safeClickBtn(searchGovernorate);
            List<WebElement> inputs = driver.findElements(By.id("stateCode"));
            if (!inputs.isEmpty() && !"true".equalsIgnoreCase(getDomProperty(inputs.get(0), "readOnly"))) {
                inputs.get(0).sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.DELETE);
                inputs.get(0).sendKeys(value);
            }
            try {
                WebElement opt = explicitWaitDriver(5).until(
                        org.openqa.selenium.support.ui.ExpectedConditions.visibilityOfElementLocated(By.xpath(option)));
                jsClick(opt);
                waitForAntSpinnersToDisappear();
                return;
            } catch (Exception ignored) {
                if (attempt == 1) {
                    WebElement opt = waitFor(option);
                    jsClick(opt);
                }
            }
        }
        waitForAntSpinnersToDisappear();
    }

    public void clickSearchAgain() {
        safeClickBtn(searchAgainBtn);
        waitForAntSpinnersToDisappear();
        try {
            explicitWaitDriver(10).until(d -> d.findElements(By.cssSelector(".ant-spin-spinning")).isEmpty()
                    && (!d.findElements(By.xpath(RESULT_ROWS)).isEmpty()
                            || !d.findElements(By.xpath(NO_DATA)).isEmpty()
                            || !d.findElements(By.xpath(RESULT_COUNT)).isEmpty()));
        } catch (Exception ignored) {
        }
    }

    public int getResultCount() {
        String text = elementGetText(waitFor(RESULT_COUNT));
        return Integer.parseInt(text.replaceAll("\\D+", ""));
    }

    public List<WebElement> getResultRows() {
        return driver.findElements(By.xpath(RESULT_ROWS));
    }

    public boolean isNoRecordsDisplayed() {
        return getResultCount() == 0 || isPresent(NO_DATA);
    }

    public void clickView() {
        safeClickBtn(rowViewBtn);
        waitFor(String.format(TAB, "Location Details"));
    }

    public void clickEdit() {
        safeClickBtn(rowEditBtn);
        webdriverWait(explicitWait(), submitBtn);
    }

    // ---------- View / Modify ----------
    public boolean isViewPageDisplayed() {
        waitForAntSpinnersToDisappear();
        return isPresent(VIEW_HEADER) || getApplnUrl().matches(".*/location/\\d+$");
    }

    public void clickModify() {
        safeClickBtn(modifyBtn);
        webdriverWait(explicitWait(), submitBtn);
    }

    /** Modify wizard: Edit Details -> Submit -> Confirm (Review changes) -> confirm button -> Complete (Changes saved). */
    public void clickSubmit() {
        safeClickBtn(submitBtn);
        waitForAntSpinnersToDisappear();
        List<WebElement> confirmButtons = driver.findElements(By.xpath(MODIFY_CONFIRM_BTN));
        for (WebElement btn : confirmButtons) {
            if (displayedMethod(btn)) {
                safeClickBtn(btn);
                waitForAntSpinnersToDisappear();
                break;
            }
        }
    }

    public boolean isChangesSaved() {
        return isVisible(CHANGES_SAVED) || "Complete".equals(getActiveStep());
    }

    public void clickTab(String tabName) {
        elementClick(waitFor(String.format(TAB, tabName)));
        waitForSeconds();
    }

    public String getActiveTabText() {
        return elementGetText(waitFor(ACTIVE_TAB_PANE));
    }

    // ---------- Verifications ----------
    public boolean isValidationDisplayed() {
        waitForSeconds();
        return isPresent(ERROR_MESSAGES);
    }

    public int validationCount() {
        return driver.findElements(By.xpath(ERROR_MESSAGES)).size();
    }

    public boolean isFieldErrorDisplayed(String key) {
        waitForSeconds();
        return isPresent(String.format(FIELD_ERROR, FIELD_IDS.get(key)));
    }

    public String getFieldError(String key) {
        List<WebElement> errors = driver.findElements(By.xpath(String.format(FIELD_ERROR, FIELD_IDS.get(key))));
        return errors.isEmpty() ? "" : errors.get(0).getText();
    }

    public String getAlertMessages() {
        StringBuilder sb = new StringBuilder();
        for (WebElement e : driver.findElements(By.xpath(ALERT_MESSAGE))) {
            sb.append(e.getText()).append(' ');
        }
        return sb.toString().trim();
    }

    public boolean isOnCreateLocationPage() {
        return isPresent(CREATE_LOCATION_HEADER) && "Location Details".equals(getActiveStep());
    }

    public String getActiveStep() {
        List<WebElement> step = driver.findElements(By.xpath(ACTIVE_STEP_TITLE));
        return step.isEmpty() ? "" : step.get(0).getText();
    }

    public boolean isConfirmationPageDisplayed() {
        waitForSeconds();
        return isPresent(CONFIRM_HEADER) || "Confirm".equals(getActiveStep());
    }

    public boolean isSearchPageDisplayed() {
        waitForSeconds();
        return isPresent(SEARCH_AGAIN_BTN) || getApplnUrl().contains("/location/search");
    }

    public boolean isAlertPresent() {
        try {
            driver.switchTo().alert();
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public String getPageText() {
        return driver.findElement(By.tagName("body")).getText();
    }

    public boolean isSuccessDisplayed() {
        try {
            webdriverWait(explicitWait(), successMessage);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public String getSuccessMessage() {
        return elementGetText(successMessage);
    }

    /** e.g. "Location ID: 10022007 - Auto Schoen Clinic 23689" */
    public String getLocationIdText() {
        return elementGetText(locationId);
    }
}
