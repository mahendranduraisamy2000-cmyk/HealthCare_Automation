package com.egypt.page;

import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.egypt.utills.BaseClass;
import com.egypt.utills.ConfigReader;

/**
 * Physician page object (Practice Details > Physician).
 * Locators verified against the QA DOM (Ant Design UI). Uses BaseClass helper methods.
 */
public class PhysicianPage extends BaseClass {

    // ---------- Navigation ----------
    private static final String PHYSICIAN_MENU = "//a[contains(@class,'submenu-item') and normalize-space()='Physician']";

    // ---------- Create Physician page ----------
    private static final String CREATE_HEADER = "//*[self::h1 or self::h2 or self::h3 or self::h4][normalize-space()='Create Physician']";
    private static final String TAB = "//div[@role='tab' and normalize-space()='%s']";
    private static final String RADIO_BY_LABEL = "//label[contains(@class,'ant-radio-wrapper')][.//span[normalize-space()='%s']]";
    private static final String INPUT_BY_ID = "//input[@id='%s']";
    private static final String SELECT_BOX = "//input[@id='%s']/ancestor::div[contains(@class,'ant-select-selector')]";
    private static final String VISIBLE_OPTIONS = "//div[contains(@class,'ant-select-dropdown') and not(contains(@class,'ant-select-dropdown-hidden'))]//div[contains(@class,'ant-select-item-option')]";
    private static final String SUBMIT_BTN = "//button[@type='submit' and normalize-space()='Submit']";
    private static final String FINAL_SUBMISSION_BTN = "//button[normalize-space()='Final Submission']";
    private static final String CLEAR_BTN = "//button[normalize-space()='Clear']";
    private static final String CANCEL_BTN = "//button[normalize-space()='Cancel']";
    private static final String FILE_INPUTS = "//input[@type='file']";
    private static final String FIELD_ERROR = "//input[@id='%s']/ancestor::div[contains(concat(' ',normalize-space(@class),' '),' ant-form-item ')][1]//div[contains(@class,'ant-form-item-explain-error')]";
    private static final String ALL_ERRORS = "//div[contains(@class,'ant-form-item-explain-error')][normalize-space()!='']";
    private static final String TOAST_MESSAGE = "//div[contains(@class,'ant-message-notice') or contains(@class,'ant-notification-notice')]";
    private static final String SUCCESS_BANNER = "//*[contains(normalize-space(),'created successfully') or contains(normalize-space(),'Created Successfully') or contains(normalize-space(),'saved successfully') or contains(normalize-space(),'Physician created')]";

    // ---------- Provider Details & Insurance Company tabs ----------
    private static final String ACTIVE_PANE = "//div[contains(@class,'ant-tabs-tabpane-active')]";
    private static final String PROVIDER_DETAILS_HEADING = ACTIVE_PANE + "//*[contains(normalize-space(),'Provider Identification & Billing Numbers')]";
    private static final String INSURANCE_SELECT_BOX = ACTIVE_PANE + "//div[contains(@class,'ant-select-selector')]";
    private static final String INSURANCE_ROW_INPUTS = ACTIVE_PANE + "//table//tbody/tr[1]//input";
    private static final String INSURANCE_ROWS = ACTIVE_PANE + "//table//tbody/tr[.//input]";
    private static final String ADD_MORE_INSURANCE_BTN = ACTIVE_PANE + "//button[contains(normalize-space(),'Add More')]";
    private static final String VIEW_INSURANCE_COMPANIES_BTN = ACTIVE_PANE + "//button[contains(normalize-space(),'View Insurance Companies')]";
    private static final String MODAL_OR_DRAWER = "//div[contains(@class,'ant-modal-content') or contains(@class,'ant-drawer-content')]";

    /** Provider Details text inputs: logical key -> {placeholder, label keyword}. */
    private static final Map<String, String[]> PROVIDER_FIELDS = new LinkedHashMap<>();
    static {
        PROVIDER_FIELDS.put("ein", new String[] { "EIN", "Employer Identification No" });
        PROVIDER_FIELDS.put("medicareNo", new String[] { "Medicare No", "Medicare No" });
        PROVIDER_FIELDS.put("taxonomyCode", new String[] { "Taxonomy Code", "Taxonomy code" });
        PROVIDER_FIELDS.put("bcbsNo", new String[] { "BCBS No", "Blue Cross/Blue Shield No" });
        PROVIDER_FIELDS.put("medicaidNo", new String[] { "Medicaid No", "Medicaid No" });
        PROVIDER_FIELDS.put("upinNo", new String[] { "UPIN No", "UPIN No" });
        PROVIDER_FIELDS.put("tricareNo", new String[] { "Tricare/Champus No", "Tricare/Champus No" });
        PROVIDER_FIELDS.put("cliaNo", new String[] { "CLIA No", "CLIA No" });
        PROVIDER_FIELDS.put("specialtyLicenceNo", new String[] { "Specialty Licence No", "Specialty Licence No" });
        PROVIDER_FIELDS.put("anesthesiaLicenceNo", new String[] { "Anesthesia Licence No", "Anesthesia Licence No" });
        PROVIDER_FIELDS.put("dentistLicenceNo", new String[] { "Dentist Licence No", "Dentist Licence No" });
    }

    // ---------- Search / Modify / Modal ----------
    private static final String SEARCH_BTN = "//button[@type='submit' and normalize-space()='Search']";
    private static final String RESULT_ROWS = "//tr[contains(@class,'ant-table-row')]";
    private static final String NO_RECORDS = "//*[contains(normalize-space(),'No physician records matched')]";
    private static final String MODIFY_HEADER = "//*[self::h1 or self::h2 or self::h3 or self::h4][normalize-space()='Modify Physician']";
    private static final String ROW_ACTION_BTN = "(//tr[contains(@class,'ant-table-row')]//button[normalize-space()='%s' or .//span[normalize-space()='%s']])[1]";
    private static final String MODAL_CONFIRM_BTN = "//div[contains(@class,'ant-modal-content')]//button[normalize-space()='%s']";

    /** Mandatory text inputs on the Create Physician form (Specialty / Governorate are dropdowns, empty by default). */
    private static final List<String> MANDATORY_TEXT_FIELDS = List.of("firstName", "lastName", "address1", "city", "userName", "password");

    /** Governorate code -> display title in Ant Select dropdown. */
    private static final Map<String, String> GOVERNORATE_CODES = Map.of(
            "01", "Cairo Governorate",
            "02", "Alexandria Governorate",
            "03", "Port Said Governorate",
            "04", "Suez Governorate",
            "11", "Damietta",
            "12", "Dakahlia Governorate",
            "21", "Giza Governorate");

    /** Mandatory field id -> expected validation message (as shown in the application). */
    private static final Map<String, String> MANDATORY_MESSAGES = new LinkedHashMap<>();
    static {
        MANDATORY_MESSAGES.put("firstName", "First name is required");
        MANDATORY_MESSAGES.put("lastName", "Last name is required");
        MANDATORY_MESSAGES.put("specialtyCode", "Specialty is required");
        MANDATORY_MESSAGES.put("address1", "Address 1 is required");
        MANDATORY_MESSAGES.put("city", "City is required");
        MANDATORY_MESSAGES.put("stateCode", "Governorate is required");
        MANDATORY_MESSAGES.put("userName", "User Name is required");
        MANDATORY_MESSAGES.put("password", "Password is required");
    }

    private static final ThreadLocal<String> LATEST_TOAST = ThreadLocal.withInitial(() -> "");
    private WebDriver driver;
    private String lastToast = "";

    // Constructor
    public PhysicianPage(WebDriver driver) {

        if (driver == null) {
            throw new IllegalArgumentException(
                "WebDriver is NULL. Initialize driver before creating PhysicianPage."
            );
        }

        this.driver = driver;
        PageFactory.initElements(driver, this);
    }

    @FindBy(xpath = PHYSICIAN_MENU)
    private WebElement physicianMenu;

    @FindBy(xpath = SUBMIT_BTN)
    private WebElement submitBtn;

    @FindBy(xpath = FINAL_SUBMISSION_BTN)
    private WebElement finalSubmissionBtn;

    @FindBy(xpath = CLEAR_BTN)
    private WebElement clearBtn;

    // ---------- helpers ----------
    private int explicitWait() {
        return ConfigReader.getInt("wait.explicit");
    }

    private String baseUrl() {
        return ConfigReader.get("app.url").replaceAll("/$", "");
    }

    private WebElement waitFor(String xpath) {
        return new WebDriverWait(driver, Duration.ofSeconds(explicitWait()))
                .until(ExpectedConditions.visibilityOfElementLocated(By.xpath(xpath)));
    }

    private boolean isVisible(String xpath) {
        List<WebElement> elements = driver.findElements(By.xpath(xpath));
        return !elements.isEmpty() && displayedMethod(elements.get(0));
    }

    private void scrollToCenter(WebElement element) {
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({behavior: 'instant', block: 'center', inline: 'nearest'});", element);
    }

    private void safeClick(WebElement element) {
        scrollToCenter(element);
        try {
            elementClick(element);
        } catch (ElementClickInterceptedException e) {
            jsClick(element);
        }
    }

    private void clearAndType(WebElement element, String value) {
        scrollToCenter(element);
        element.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.DELETE);
        if (value != null && !value.isEmpty()) {
            elementSendKeys(element, value);
        }
    }

    // ---------- Navigation ----------
    public void clickPhysicianMenu() {
        elementClick(physicianMenu);
    }

    private static final By PRACTICE_DETAILS_MENU = By.xpath(
            "//span[contains(@class,'sidebar-label') and normalize-space()='Practice Details']");
    private static final By BACK_TO_SEARCH_BTN = By.xpath(
            "//button[contains(normalize-space(),'Back to Search') or contains(normalize-space(),'Search Physician')]");
    private static final By ADD_NEW_PHYSICIAN_BTN = By.xpath(
            "//button[contains(normalize-space(),'Add New Physician') or contains(normalize-space(),'Create Physician') or contains(normalize-space(),'Create New Physician') or contains(normalize-space(),'Create Another')]");

    private void navigateToPhysicianViaSidebar() {
        List<WebElement> subItems = driver.findElements(By.xpath(PHYSICIAN_MENU));
        boolean subVisible = subItems.stream().anyMatch(BaseClass::displayedMethod);
        if (!subVisible) {
            List<WebElement> practiceMenus = driver.findElements(PRACTICE_DETAILS_MENU);
            if (!practiceMenus.isEmpty()) {
                safeClick(practiceMenus.get(0));
            }
        }
        try {
            WebElement menu = new WebDriverWait(driver, Duration.ofSeconds(10))
                    .until(ExpectedConditions.visibilityOfElementLocated(By.xpath(PHYSICIAN_MENU)));
            safeClick(menu);
        } catch (Exception ignored) {
        }
    }

    /** Practice Details > Physician opens the Create Physician page via SPA navigation (avoids deep-link spinner hangs). */
    public void openCreatePage() {
        if (!isVisible(CREATE_HEADER)) {
            List<WebElement> addBtns = driver.findElements(ADD_NEW_PHYSICIAN_BTN);
            boolean clickedAdd = false;
            for (WebElement btn : addBtns) {
                if (displayedMethod(btn) && enabledMethod(btn)) {
                    safeClick(btn);
                    clickedAdd = true;
                    break;
                }
            }
            if (!clickedAdd) {
                navigateToPhysicianViaSidebar();
            }
            try {
                new WebDriverWait(driver, Duration.ofSeconds(12))
                        .until(ExpectedConditions.or(
                                ExpectedConditions.visibilityOfElementLocated(By.xpath(CREATE_HEADER)),
                                ExpectedConditions.visibilityOfElementLocated(ADD_NEW_PHYSICIAN_BTN)));
                if (!isVisible(CREATE_HEADER)) {
                    for (WebElement btn : driver.findElements(ADD_NEW_PHYSICIAN_BTN)) {
                        if (displayedMethod(btn) && enabledMethod(btn)) {
                            safeClick(btn);
                            break;
                        }
                    }
                }
            } catch (Exception ignored) {
            }
            if (!isVisible(CREATE_HEADER)) {
                goToUrl(baseUrl() + "/physician/create");
            }
        }
        waitFor(CREATE_HEADER);
        webdriverWait(explicitWait(), submitBtn);
    }

    public void openSearchPage() {
        if (!isVisible(SEARCH_BTN)) {
            List<WebElement> backBtns = driver.findElements(BACK_TO_SEARCH_BTN);
            boolean clickedBack = false;
            for (WebElement btn : backBtns) {
                if (displayedMethod(btn) && enabledMethod(btn)) {
                    safeClick(btn);
                    clickedBack = true;
                    break;
                }
            }
            if (!clickedBack) {
                navigateToPhysicianViaSidebar();
                try {
                    new WebDriverWait(driver, Duration.ofSeconds(12))
                            .until(ExpectedConditions.or(
                                    ExpectedConditions.visibilityOfElementLocated(By.xpath(SEARCH_BTN)),
                                    ExpectedConditions.visibilityOfElementLocated(BACK_TO_SEARCH_BTN)));
                    if (!isVisible(SEARCH_BTN)) {
                        for (WebElement btn : driver.findElements(BACK_TO_SEARCH_BTN)) {
                            if (displayedMethod(btn) && enabledMethod(btn)) {
                                safeClick(btn);
                                break;
                            }
                        }
                    }
                } catch (Exception ignored) {
                }
            }
            if (!isVisible(SEARCH_BTN)) {
                goToUrl(baseUrl() + "/physician/search");
            }
        }
        waitFor(SEARCH_BTN);
    }

    public void switchToTab(String tabName) {
        WebElement tab = waitFor(String.format(TAB, tabName));
        safeClick(tab);
        waitForSeconds();
    }

    // ---------- Create form actions ----------
    /** React-controlled inputs ignore WebElement.clear() - use Ctrl+A / Delete. */
    public void clearMandatoryFields() {
        for (String id : MANDATORY_TEXT_FIELDS) {
            WebElement field = findLocatorById(id);
            scrollToCenter(field);
            field.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.DELETE);
        }
    }

    public void enterText(String id, String value) {
        WebElement field = waitFor(String.format(INPUT_BY_ID, id));
        clearAndType(field, value);
    }

    public void enterDate(String id, String dateValue) {
        WebElement field = waitFor(String.format(INPUT_BY_ID, id));
        clearAndType(field, dateValue);
        field.sendKeys(Keys.ENTER);
        field.sendKeys(Keys.TAB);
    }

    public void selectRadioByLabel(String labelText) {
        WebElement radio = waitFor(String.format(RADIO_BY_LABEL, labelText));
        safeClick(radio);
    }

    /** Opens an Ant Design Select by input id and clicks the matching option (supports code mapping for Governorate). */
    public void selectDropdownByText(String id, String text) {
        String target = "stateCode".equals(id) ? GOVERNORATE_CODES.getOrDefault(text, text) : text;
        WebElement box = waitFor(String.format(SELECT_BOX, id));
        safeClick(box);

        // If the select is searchable (not readonly), type to filter
        WebElement input = findLocatorById(id);
        if (!"true".equals(getDomProperty(input, "readOnly"))) {
            input.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.DELETE);
            elementSendKeys(input, target);
        }

        String exactOption = VISIBLE_OPTIONS + "[@title='" + target + "' or normalize-space()='" + target + "']";
        String containsOption = VISIBLE_OPTIONS + "[contains(@title,'" + target + "') or contains(normalize-space(),'" + target + "')]";

        List<WebElement> matches = driver.findElements(By.xpath(exactOption));
        if (matches.isEmpty()) {
            matches = driver.findElements(By.xpath(containsOption));
        }
        if (matches.isEmpty()) {
            // Scroll virtualized Ant list until the option is rendered
            for (int i = 0; i < 120 && matches.isEmpty(); i++) {
                driver.switchTo().activeElement().sendKeys(Keys.ARROW_DOWN);
                matches = driver.findElements(By.xpath(exactOption));
                if (matches.isEmpty()) {
                    matches = driver.findElements(By.xpath(containsOption));
                }
            }
        }
        if (!matches.isEmpty()) {
            jsClick(matches.get(0));
        } else {
            // Fallback: press Enter on the filtered option
            input.sendKeys(Keys.ENTER);
        }
    }

    /** Selects the first non-placeholder option of an Ant Design Select. */
    public void selectFirstValidOption(String id) {
        WebElement box = waitFor(String.format(SELECT_BOX, id));
        safeClick(box);
        List<WebElement> options = driver.findElements(By.xpath(VISIBLE_OPTIONS));
        for (WebElement opt : options) {
            String title = opt.getDomAttribute("title");
            if (title != null && !title.equalsIgnoreCase("Select One") && !title.equalsIgnoreCase("SELECT")) {
                jsClick(opt);
                return;
            }
        }
    }

    /** Configures Practice & Access section on the Physician tab (without touching Location 1, which overwrites address/phone). */
    public void configurePracticeAndAccess() {
        selectDropdownByText("groupPhysician", "No");
        selectDropdownByText("practiceType", "REG");
    }

    /** Enters Provider Identification and Billing details on the Provider Details tab. */
    public void enterProviderIdentificationAndBilling(String ein, String taxonomyCode) {
        enterText("ein", ein);
        enterText("tin", taxonomyCode);
    }

    /** Enters Regulatory Authority details (located on the Physician tab). */
    public void enterRegulatoryAuthorityDetails(String mohId) {
        if (!isVisible(String.format(INPUT_BY_ID, "mohId"))) {
            switchToTab("Physician");
        }
        enterText("mohId", mohId);
    }

    /** Adds an Insurance Company mapping row on the Add Insurance Company tab. */
    public void addInsuranceCompanyMapping(String companyName, String groupId, String providerId, String medicarePercent, String grade) {
        WebElement selectBox = waitFor(INSURANCE_SELECT_BOX);
        safeClick(selectBox);

        String optionXpath = VISIBLE_OPTIONS + "[contains(@title,'" + companyName + "') or contains(normalize-space(),'" + companyName + "')]";
        List<WebElement> opts = driver.findElements(By.xpath(optionXpath));
        if (!opts.isEmpty()) {
            jsClick(opts.get(0));
        } else {
            List<WebElement> allOpts = driver.findElements(By.xpath(VISIBLE_OPTIONS));
            if (!allOpts.isEmpty()) {
                jsClick(allOpts.get(0));
            }
        }

        List<WebElement> rowInputs = driver.findElements(By.xpath(INSURANCE_ROW_INPUTS));
        String[] values = { groupId, providerId, medicarePercent, grade };
        int valIdx = 0;
        for (WebElement input : rowInputs) {
            if ("search".equals(input.getDomAttribute("type"))) {
                continue;
            }
            if (valIdx < values.length && displayedMethod(input) && enabledMethod(input)) {
                clearAndType(input, values[valIdx++]);
            }
        }
    }

    /** Clicks Clear button on Create Physician page. */
    public void clickClear() {
        safeClick(clearBtn);
        waitForSeconds();
    }

    /** Uploads files to Photo Link (index 0) and Resume Attachment (index 1). */
    public void uploadPhotoAndResume(String photoPath, String resumePath) {
        List<WebElement> fileInputs = driver.findElements(By.xpath(FILE_INPUTS));
        if (fileInputs.size() < 2) {
            throw new IllegalStateException("Expected 2 file inputs (Photo Link & Resume Attachment), found: " + fileInputs.size());
        }
        fileInputs.get(0).sendKeys(photoPath);
        fileInputs.get(1).sendKeys(resumePath);
        waitForSeconds();
    }

    public boolean isAttachmentDisplayed(String fileName) {
        return driver.findElement(By.tagName("main")).getText().contains(fileName);
    }

    /** Clicks Submit and captures any toast notification before it auto-dismisses. */
    public void clickSubmit() {
        clickAndCaptureToast(submitBtn);
    }

    /** Clicks Final Submission (on Add Insurance Company tab) or Submit (on Physician tab) and captures toast. */
    public void clickFinalSubmission() {
        WebElement button = isVisible(FINAL_SUBMISSION_BTN) ? finalSubmissionBtn : submitBtn;
        clickAndCaptureToast(button);
    }

    private void clickAndCaptureToast(WebElement button) {
        safeClick(button);
        lastToast = "";
        LATEST_TOAST.set("");
        for (int i = 0; i < 20 && lastToast.isEmpty(); i++) {
            lastToast = getToastMessages();
            if (!lastToast.isEmpty()) {
                LATEST_TOAST.set(lastToast);
                break;
            }
            try {
                Thread.sleep(300);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        waitForSeconds();
    }

    // ---------- Verifications ----------
    public String getFieldError(String id) {
        List<WebElement> errors = driver.findElements(By.xpath(String.format(FIELD_ERROR, id)));
        return errors.isEmpty() ? "" : errors.get(0).getText().trim();
    }

    public boolean isFieldErrorDisplayed(String id) {
        return !getFieldError(id).isEmpty();
    }

    /** Checks HTML5 input constraint validity (e.g. type="email" native validation). */
    public boolean isInputValid(String id) {
        WebElement field = findLocatorById(id);
        Object result = ((org.openqa.selenium.JavascriptExecutor) driver)
                .executeScript("return arguments[0].checkValidity();", field);
        return Boolean.TRUE.equals(result);
    }

    /** Returns the browser's native HTML5 validation tooltip message (e.g. "Please include an '@' in the email address..."). */
    public String getInputValidationMessage(String id) {
        String msg = getDomProperty(findLocatorById(id), "validationMessage");
        return msg == null ? "" : msg.trim();
    }

    public int getErrorCount() {
        return driver.findElements(By.xpath(ALL_ERRORS)).size();
    }

    public String getAllErrorMessages() {
        StringBuilder sb = new StringBuilder();
        for (WebElement e : driver.findElements(By.xpath(ALL_ERRORS))) {
            String msg = getDomProperty(e, "textContent");
            if (msg != null && !msg.trim().isEmpty()) {
                sb.append("[").append(msg.trim()).append("] ");
            }
        }
        return sb.toString().trim();
    }

    /** Returns a description of every mandatory field whose message is missing or wrong (empty = all OK). */
    public String getMissingMandatoryMessages() {
        StringBuilder sb = new StringBuilder();
        MANDATORY_MESSAGES.forEach((id, expected) -> {
            String actual = getFieldError(id);
            if (!expected.equals(actual)) {
                sb.append("\n  ").append(id).append(": expected '").append(expected)
                  .append("' but was '").append(actual).append("'");
            }
        });
        return sb.toString();
    }

    public String getToastMessages() {
        StringBuilder sb = new StringBuilder();
        for (WebElement t : driver.findElements(By.xpath(TOAST_MESSAGE))) {
            String text = t.getText().trim();
            if (!text.isEmpty() && !sb.toString().contains(text)) {
                sb.append(text).append(' ');
            }
        }
        return sb.toString().trim();
    }

    public String getLastToast() {
        return lastToast.isEmpty() ? LATEST_TOAST.get() : lastToast;
    }

    public static String getLatestToast() {
        return LATEST_TOAST.get();
    }

    public boolean isSuccessMessageDisplayed() {
        String toast = getLastToast().toLowerCase();
        return toast.contains("saved") || toast.contains("success") || toast.contains("created") || isVisible(SUCCESS_BANNER);
    }

    public boolean isPhysicianFoundInSearch(String firstName) {
        return countPhysiciansInSearch(firstName) > 0;
    }

    public int countPhysiciansInSearch(String firstName) {
        openSearchPage();
        searchByFirstName(firstName);
        int count = 0;
        for (WebElement row : driver.findElements(By.xpath(RESULT_ROWS))) {
            if (row.getText().contains(firstName)) {
                count++;
            }
        }
        return count;
    }

    public String getFieldValue(String id) {
        String val = getDomProperty(findLocatorById(id), "value");
        return val == null ? "" : val.trim();
    }

    public String getSelectedDropdownText(String id) {
        List<WebElement> item = driver.findElements(By.xpath(
                String.format(SELECT_BOX, id) + "//span[contains(@class,'ant-select-selection-item')]"));
        return item.isEmpty() ? "" : item.get(0).getText().trim();
    }

    public String getFirstSearchRowText() {
        List<WebElement> rows = driver.findElements(By.xpath(RESULT_ROWS));
        return rows.isEmpty() ? "" : rows.get(0).getText().trim();
    }

    public void openFirstSearchResultForEdit() {
        WebElement editBtn = waitFor(String.format(ROW_ACTION_BTN, "Edit", "Edit"));
        elementClick(editBtn);
        waitFor(MODIFY_HEADER);
        waitFor(String.format(INPUT_BY_ID, "firstName"));
        waitForSeconds();
    }

    public void searchByFirstName(String firstName) {
        enterText("firstName", firstName);
        elementClick(waitFor(SEARCH_BTN));
        waitForAntSpinnersToDisappear();
        waitForSeconds();
        if (driver.findElements(By.xpath(RESULT_ROWS)).isEmpty()) {
            // Retry search once for intermittent /physician/search 0-row latency in CI
            elementClick(waitFor(SEARCH_BTN));
            waitForAntSpinnersToDisappear();
            waitForSeconds();
        }
    }

    public void clickFirstRowAction(String action) {
        waitForAntSpinnersToDisappear();
        if (driver.findElements(By.xpath(RESULT_ROWS)).isEmpty()) {
            throw new AssertionError("No Physician search result rows found to click '" + action
                    + "' (possible /physician/search 0-row regression).");
        }
        WebElement btn = waitFor(String.format(ROW_ACTION_BTN, action, action));
        elementClick(btn);
        waitForSeconds();
    }

    public void confirmModalAction(String buttonText) {
        WebElement confirmBtn = waitFor(String.format(MODAL_CONFIRM_BTN, buttonText));
        clickAndCaptureToast(confirmBtn);
    }

    public boolean isNoRecordsDisplayed() {
        return driver.findElements(By.xpath(RESULT_ROWS)).isEmpty() || isVisible(NO_RECORDS);
    }

    public boolean isModifyPageDisplayed() {
        return isVisible(MODIFY_HEADER) && getApplnUrl().contains("/modify");
    }

    public boolean isCreatePageDisplayed() {
        return isVisible(CREATE_HEADER) && getApplnUrl().contains("/physician/create");
    }

    // ---------- Provider Details tab helpers ----------

    public boolean isProviderDetailsTabDisplayed() {
        return isVisible(PROVIDER_DETAILS_HEADING);
    }

    public List<String> getProviderFieldKeys() {
        return new ArrayList<>(PROVIDER_FIELDS.keySet());
    }

    private WebElement findProviderInput(String key) {
        String[] meta = PROVIDER_FIELDS.get(key);
        if (meta == null) {
            throw new IllegalArgumentException("Unknown Provider Details field key: " + key);
        }
        String byPlaceholder = ACTIVE_PANE + "//input[@placeholder='" + meta[0] + "']";
        List<WebElement> found = driver.findElements(By.xpath(byPlaceholder));
        if (!found.isEmpty()) {
            return found.get(0);
        }
        String byLabel = ACTIVE_PANE + "//div[contains(@class,'ant-form-item')][.//label[contains(normalize-space(),'"
                + meta[1] + "')]]//input";
        return waitFor(byLabel);
    }

    private WebElement findSelectBoxByLabel(String labelKeyword) {
        String xpath = ACTIVE_PANE + "//div[contains(@class,'ant-form-item')][.//label[contains(normalize-space(),'"
                + labelKeyword + "')]]//div[contains(@class,'ant-select-selector')]";
        return waitFor(xpath);
    }

    public void enterProviderField(String key, String value) {
        clearAndType(findProviderInput(key), value);
    }

    public String getProviderFieldValue(String key) {
        String val = getDomProperty(findProviderInput(key), "value");
        return val == null ? "" : val.trim();
    }

    public void clearAllProviderFields() {
        for (String key : PROVIDER_FIELDS.keySet()) {
            clearAndType(findProviderInput(key), "");
        }
    }

    private void waitForDropdownsClosed() {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(3))
                    .until(d -> d.findElements(By.xpath(VISIBLE_OPTIONS)).isEmpty());
        } catch (Exception ignored) {
        }
    }

    private void waitForDropdownOptions(String optionsXpath) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(5))
                    .until(ExpectedConditions.presenceOfElementLocated(By.xpath(optionsXpath)));
        } catch (Exception ignored) {
        }
    }

    private void waitForDropdownOptions() {
        waitForDropdownOptions(VISIBLE_OPTIONS);
    }

    public String selectFirstValidOptionByLabel(String labelKeyword) {
        waitForDropdownsClosed();
        WebElement box = findSelectBoxByLabel(labelKeyword);
        safeClick(box);

        String optionsXpath = VISIBLE_OPTIONS;
        List<WebElement> inputs = box.findElements(By.xpath(".//input[@aria-controls]"));
        if (!inputs.isEmpty()) {
            String listId = inputs.get(0).getDomAttribute("aria-controls");
            if (listId != null && !listId.isEmpty()) {
                optionsXpath = "//*[@id='" + listId
                        + "']/ancestor::div[contains(@class,'ant-select-dropdown')][1]//div[contains(@class,'ant-select-item-option')]";
            }
        }

        waitForDropdownOptions(optionsXpath);
        List<WebElement> opts = driver.findElements(By.xpath(optionsXpath));
        if (opts.isEmpty()) {
            opts = driver.findElements(By.xpath(VISIBLE_OPTIONS));
        }

        for (WebElement opt : opts) {
            String title = opt.getDomAttribute("title");
            String text = (title != null && !title.trim().isEmpty()) ? title.trim() : opt.getText().trim();
            if (!text.isEmpty() && !text.equalsIgnoreCase("Select One") && !text.equalsIgnoreCase("SELECT")) {
                jsClick(opt);
                waitForDropdownsClosed();
                String selected = getSelectedDropdownTextByLabel(labelKeyword);
                return selected.isEmpty() ? text : selected;
            }
        }
        driver.switchTo().activeElement().sendKeys(Keys.ESCAPE);
        waitForDropdownsClosed();
        return "";
    }

    public String getSelectedDropdownTextByLabel(String labelKeyword) {
        String xpath = ACTIVE_PANE + "//div[contains(@class,'ant-form-item')][.//label[contains(normalize-space(),'"
                + labelKeyword + "')]]//span[contains(@class,'ant-select-selection-item')]";
        List<WebElement> items = driver.findElements(By.xpath(xpath));
        if (items.isEmpty()) {
            return "";
        }
        String text = items.get(0).getText().trim();
        return (text.equalsIgnoreCase("Select One") || text.equalsIgnoreCase("SELECT")) ? "" : text;
    }

    public void clickCancel() {
        WebElement cancelBtn = waitFor(CANCEL_BTN);
        safeClick(cancelBtn);
        waitForSeconds();
    }

    // ---------- Add Insurance Company tab helpers ----------

    public int getInsuranceRowCount() {
        return driver.findElements(By.xpath(INSURANCE_ROWS)).size();
    }

    public void clickAddMoreInsurance() {
        WebElement btn = waitFor(ADD_MORE_INSURANCE_BTN);
        safeClick(btn);
    }

    public void clickViewInsuranceCompanies() {
        WebElement btn = waitFor(VIEW_INSURANCE_COMPANIES_BTN);
        safeClick(btn);
        waitForSeconds();
    }

    public boolean isModalOrDrawerDisplayed() {
        return isVisible(MODAL_OR_DRAWER);
    }

    public void deleteInsuranceRow(int rowIndex) {
        String rowXpath = "(" + INSURANCE_ROWS + ")[" + rowIndex + "]";
        String deleteXpath = rowXpath + "//td[last()]//button | "
                + rowXpath + "//td[last()]//*[contains(@class,'anticon-delete')]";
        WebElement deleteBtn = waitFor(deleteXpath);
        safeClick(deleteBtn);
    }

    public void addInsuranceCompanyMappingForRow(int rowIndex, String companyName, String groupId,
            String providerId, String medicarePercent, String grade) {
        String rowXpath = "(" + INSURANCE_ROWS + ")[" + rowIndex + "]";
        WebElement selectBox = waitFor(rowXpath + "//div[contains(@class,'ant-select-selector')]");
        safeClick(selectBox);
        waitForDropdownOptions();

        String optionXpath = VISIBLE_OPTIONS + "[contains(@title,'" + companyName
                + "') or contains(normalize-space(),'" + companyName + "')]";
        List<WebElement> opts = driver.findElements(By.xpath(optionXpath));
        if (!opts.isEmpty()) {
            jsClick(opts.get(0));
        } else {
            for (WebElement opt : driver.findElements(By.xpath(VISIBLE_OPTIONS))) {
                String title = opt.getDomAttribute("title");
                String text = (title != null && !title.trim().isEmpty()) ? title.trim() : opt.getText().trim();
                if (!text.isEmpty() && !text.equalsIgnoreCase("Select One") && !text.equalsIgnoreCase("SELECT")) {
                    jsClick(opt);
                    break;
                }
            }
        }

        enterInsuranceRowField(rowIndex, "Group Id", groupId);
        enterInsuranceRowField(rowIndex, "Provider Id", providerId);
        enterInsuranceRowField(rowIndex, "%", medicarePercent);
        enterInsuranceRowField(rowIndex, "Grade", grade);
    }

    private WebElement findInsuranceRowInput(int rowIndex, String placeholder) {
        String rowXpath = "(" + INSURANCE_ROWS + ")[" + rowIndex + "]";
        return waitFor(rowXpath + "//input[@placeholder='" + placeholder + "']");
    }

    public void enterInsuranceRowField(int rowIndex, String placeholder, String value) {
        clearAndType(findInsuranceRowInput(rowIndex, placeholder), value);
    }

    public String getInsuranceRowFieldValue(int rowIndex, String placeholder) {
        String val = getDomProperty(findInsuranceRowInput(rowIndex, placeholder), "value");
        return val == null ? "" : val.trim();
    }

    public String getInsuranceRowSelectedCompany(int rowIndex) {
        String rowXpath = "(" + INSURANCE_ROWS + ")[" + rowIndex + "]";
        List<WebElement> items = driver.findElements(
                By.xpath(rowXpath + "//span[contains(@class,'ant-select-selection-item')]"));
        if (items.isEmpty()) {
            return "";
        }
        String text = items.get(0).getText().trim();
        return (text.equalsIgnoreCase("Select One") || text.equalsIgnoreCase("SELECT")) ? "" : text;
    }

    public String mapExactInsuranceCompanyForRow(int rowIndex, String companyName, String groupId,
            String providerId, String medicarePercent, String grade) {
        String rowXpath = "(" + INSURANCE_ROWS + ")[" + rowIndex + "]";
        WebElement selectBox = waitFor(rowXpath + "//div[contains(@class,'ant-select-selector')]");
        safeClick(selectBox);
        waitForDropdownOptions();

        List<WebElement> searchInputs = driver.findElements(By.xpath(rowXpath + "//input[@type='search' or @role='combobox']"));
        if (!searchInputs.isEmpty() && !"true".equals(getDomProperty(searchInputs.get(0), "readOnly"))) {
            WebElement searchInput = searchInputs.get(0);
            searchInput.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.DELETE);
            elementSendKeys(searchInput, companyName);
            waitForAntSpinnersToDisappear();
        }

        String exactXpath = VISIBLE_OPTIONS + "[normalize-space(@title)='" + companyName
                + "' or normalize-space()='" + companyName + "']";
        String containsXpath = VISIBLE_OPTIONS + "[contains(@title,'" + companyName
                + "') or contains(normalize-space(),'" + companyName + "')]";

        List<WebElement> matches = driver.findElements(By.xpath(exactXpath));
        if (matches.isEmpty()) {
            matches = driver.findElements(By.xpath(containsXpath));
        }
        if (matches.isEmpty()) {
            for (int i = 0; i < 120 && matches.isEmpty(); i++) {
                driver.switchTo().activeElement().sendKeys(Keys.ARROW_DOWN);
                matches = driver.findElements(By.xpath(exactXpath));
                if (matches.isEmpty()) {
                    matches = driver.findElements(By.xpath(containsXpath));
                }
            }
        }

        if (!matches.isEmpty()) {
            jsClick(matches.get(0));
        } else {
            driver.switchTo().activeElement().sendKeys(Keys.ESCAPE);
            return "";
        }

        enterInsuranceRowField(rowIndex, "Group Id", groupId);
        enterInsuranceRowField(rowIndex, "Provider Id", providerId);
        enterInsuranceRowField(rowIndex, "%", medicarePercent);
        enterInsuranceRowField(rowIndex, "Grade", grade);

        return getInsuranceRowSelectedCompany(rowIndex);
    }
}
