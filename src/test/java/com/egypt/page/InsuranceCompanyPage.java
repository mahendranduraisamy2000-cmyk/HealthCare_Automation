package com.egypt.page;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.egypt.utills.BaseClass;
import com.egypt.utills.ConfigReader;

/**
 * Page Object for Practice Details -> Insurance Company end-to-end workflows:
 *  - Create Practice Insurance Company (/practice/insurance/create) 3-step wizard
 *  - Search & Modify Insurance Company (/insurance/search, /modify/practice-insurancecompany)
 *  - Add Insurance to Physician modal & Physician Insurance tab (/physician/search, /physician/{id}/modify)
 *  - Patient Search & Modify Patient Demographics Insurance mapping (/patient/search, /patient/demographics/modify)
 * All locators verified against the live QA Ant Design DOM (http://140.245.197.45:8080/ehb-QA).
 */
public class InsuranceCompanyPage extends BaseClass {

    public static final String DEFAULT_BASE_URL = "http://140.245.197.45:8080/ehb-QA";
    public static final String CREATE_PATH = "/practice/insurance/create";
    public static final String INSURANCE_SEARCH_PATH = "/insurance/search";
    public static final String PHYSICIAN_SEARCH_PATH = "/physician/search";
    public static final String PATIENT_SEARCH_PATH = "/patient/search";
    public static final String PATIENT_MODIFY_PATH = "/patient/demographics/modify?pid=";

    // ---------- Navigation ----------
    private static final String PRACTICE_DETAILS_MENU = "//span[contains(@class,'sidebar-label') and normalize-space()='Practice Details']";
    private static final String INSURANCE_COMPANY_MENU = "//a[contains(@class,'submenu-item') and contains(@href,'/practice/insurance/create') and normalize-space()='Insurance Company']";

    // ---------- Create Page Header & Stepper ----------
    private static final String PAGE_HEADER = "//h2[contains(normalize-space(),'Create Practice Insurance Company')]";
    private static final String ACTIVE_STEP_TITLE = "//div[contains(@class,'ant-steps-item-process')]//div[@class='ant-steps-item-title']";
    private static final String SECTION_DIVIDER = "//span[contains(@class,'ant-divider-inner-text') and normalize-space()='%s']";

    // ---------- Step 1 Form Inputs (verified DOM IDs) ----------
    private static final String EXISTING_COMPANIES_ID = "oldinsno";
    private static final String COMPANY_NAME_ID = "insnm";
    private static final String PLAN_NAME_ID = "pname";
    private static final String INSURANCE_NAME_ID = "insurnme";
    private static final String PAYER_TYPE_ID = "ptype";
    private static final String PROCESSING_MODE_ID = "pmode";
    private static final String CONTACT_PERSON_ID = "cname";
    private static final String CONTACT_PHONE_ID = "ctel";
    private static final String ADDRESS1_ID = "add1";
    private static final String ADDRESS2_ID = "add2";
    private static final String CITY_ID = "city";
    private static final String GOVERNORATE_ID = "stcd";
    private static final String POSTAL_CODE_ID = "zip";
    private static final String EMAIL_ID = "email";
    private static final String TEL_NO1_ID = "tel1";
    private static final String TEL_NO2_ID = "tel2";
    private static final String FAX_NO_ID = "fax";
    private static final String WEBSITE_ID = "url";
    private static final String MEDIGAP_NO_ID = "medi";
    private static final String CLAIM_OFFICE_NO_ID = "claoff";
    private static final String CONTRACT_PERCENTAGE_ID = "contractPercenage";
    private static final String AVAILITY_PAYOR_ID = "ch1_payorId";
    private static final String FREE_CLAIMS_PAYOR_ID = "ch2_payorId";
    private static final String MCKESSON_PAYOR_ID = "ch3_payorId";
    private static final String SEND_TO_ID = "chpayortype";
    private static final String SUBMITTER_ID = "submiterid";
    private static final String REMARKS_ID = "rem";

    // ---------- Buttons on Create Wizard ----------
    private static final String TOP_CANCEL_BTN = "(//button[normalize-space()='Cancel'])[1]";
    private static final String BOTTOM_CANCEL_BTN = "(//button[normalize-space()='Cancel'])[last()]";
    private static final String SUBMIT_BTN = "//button[@type='submit' and normalize-space()='Submit']";
    private static final String CLEAR_BTN = "//button[@type='button' and normalize-space()='Clear']";
    private static final String ADD_INSURANCE_TO_PHYSICIAN_BTN = "//button[contains(normalize-space(),'Add Insurance to Physician')]";
    private static final String BACK_TO_EDIT_BTN = "//button[normalize-space()='Back to Edit']";
    private static final String CONFIRM_AND_CREATE_BTN = "//button[normalize-space()='Confirm & Create']";
    private static final String SUCCESS_TITLE = "//div[contains(@class,'ant-result-title') and contains(normalize-space(),'Practice Insurance Company Created Successfully')]";
    private static final String SUCCESS_SUBTITLE = "//div[contains(@class,'ant-result-subtitle')]";
    private static final String GO_TO_SEARCH_BTN = "//button[normalize-space()='Go to Search']";
    private static final String CREATE_ANOTHER_BTN = "//button[normalize-space()='Create Another']";

    // ---------- Add Insurance to Physician Modal ----------
    private static final String MODAL_ROOT = "//div[contains(@class,'ant-modal-content')]";
    private static final String MODAL_TITLE = "//div[contains(@class,'ant-modal-title') and normalize-space()='Add Insurance to Physician']";
    private static final String MODAL_PHYSICIAN_ID = "doid";
    private static final String MODAL_INSURANCE_NAME_ID = "insNm";
    private static final String MODAL_GROUP_ID = "insgrId";
    private static final String MODAL_PROVIDER_ID = "insprId";
    private static final String MODAL_MED_PCT_ID = "medPercentage";
    private static final String MODAL_SUBMIT_BTN = "//div[contains(@class,'ant-modal-content')]//button[normalize-space()='Submit']";
    private static final String MODAL_CANCEL_BTN = "//div[contains(@class,'ant-modal-content')]//button[normalize-space()='Cancel']";
    private static final String MODAL_ERRORS = "//div[contains(@class,'ant-modal-content')]//div[contains(@class,'ant-form-item-explain-error')][normalize-space()!='']";

    // ---------- Insurance Search & Modify Page ----------
    private static final String INS_SEARCH_NAME_ID = "name";
    private static final String INS_SEARCH_SUBMIT_BTN = "//button[@type='submit' and normalize-space()='Submit']";
    private static final String TABLE_ROWS = "//tr[contains(@class,'ant-table-row')]";
    private static final String FIRST_ROW_ACTION_BTN = "(//tr[contains(@class,'ant-table-row')])[1]//button";

    // ---------- Physician Search & Modify Page ----------
    private static final String PHYS_SEARCH_BTN = "//button[normalize-space()='Search']";
    private static final String PHYS_ADD_INS_TAB = "//div[normalize-space()='Add Insurance Company']";
    private static final String PHYS_VIEW_INS_BTN = "//button[contains(normalize-space(),'View Insurance Companies')]";

    // ---------- Patient Search & Modify Demographics Insurance ----------
    private static final String PAT_SEARCH_PID_ID = "pid";
    private static final String PAT_SEARCH_BTN = "//button[@type='submit' or normalize-space()='Search']";
    private static final String PAT_SAVE_DEMO_BTN = "//button[normalize-space()='Save Demographics']";
    private static final String PAT_EMAIL_ID = "email";
    private static final String PAT_PRIM_INS_ID = "primInsCompanyId";
    private static final String PAT_PRIM_GROUP_ID = "primGroupNo";
    private static final String PAT_PRIM_POLICY_ID = "primPolicyNo";
    private static final String PAT_PRIM_EFF_FROM_ID = "primEffFromDate";
    private static final String PAT_PRIM_EFF_END_ID = "primEffEndDate";
    private static final String PAT_SEC_INS_ID = "secInsCompanyId";
    private static final String PAT_SEC_GROUP_ID = "secGroupNo";
    private static final String PAT_SEC_POLICY_ID = "secPolicyNo";
    private static final String PAT_SEC_EFF_FROM_ID = "secEffFromDate";
    private static final String PAT_SEC_EFF_END_ID = "secEffEndDate";

    // ---------- Validation & Feedback ----------
    private static final String ALL_ERROR_MESSAGES = "//div[contains(@class,'ant-form-item-explain-error')][normalize-space()!='']";
    private static final String FIELD_ERROR_BY_ID = "//*[@id='%s']/ancestor::div[contains(concat(' ',normalize-space(@class),' '),' ant-form-item ')][1]//div[contains(@class,'ant-form-item-explain-error')]";
    private static final String ALERT_TOAST_MESSAGES = "//div[contains(@class,'ant-message-notice') or contains(@class,'ant-notification-notice') or (@role='alert' and contains(@class,'ant-alert'))]";

    private static final Map<String, String> FIELD_IDS = Map.ofEntries(
            Map.entry("existingCompany", EXISTING_COMPANIES_ID),
            Map.entry("companyName", COMPANY_NAME_ID),
            Map.entry("planName", PLAN_NAME_ID),
            Map.entry("insuranceName", INSURANCE_NAME_ID),
            Map.entry("payerType", PAYER_TYPE_ID),
            Map.entry("processingMode", PROCESSING_MODE_ID),
            Map.entry("contactPerson", CONTACT_PERSON_ID),
            Map.entry("contactPhone", CONTACT_PHONE_ID),
            Map.entry("address1", ADDRESS1_ID),
            Map.entry("address2", ADDRESS2_ID),
            Map.entry("city", CITY_ID),
            Map.entry("governorate", GOVERNORATE_ID),
            Map.entry("postalCode", POSTAL_CODE_ID),
            Map.entry("email", EMAIL_ID),
            Map.entry("telNo1", TEL_NO1_ID),
            Map.entry("telNo2", TEL_NO2_ID),
            Map.entry("faxNo", FAX_NO_ID),
            Map.entry("webSite", WEBSITE_ID),
            Map.entry("medigapNo", MEDIGAP_NO_ID),
            Map.entry("claimOfficeNo", CLAIM_OFFICE_NO_ID),
            Map.entry("contractPercentage", CONTRACT_PERCENTAGE_ID),
            Map.entry("availityPayorId", AVAILITY_PAYOR_ID),
            Map.entry("freeClaimsPayorId", FREE_CLAIMS_PAYOR_ID),
            Map.entry("mcKessonPayorId", MCKESSON_PAYOR_ID),
            Map.entry("sendTo", SEND_TO_ID),
            Map.entry("submitterId", SUBMITTER_ID),
            Map.entry("remarks", REMARKS_ID));

    private final WebDriver driver;
    private final WebDriverWait wait;

    public InsuranceCompanyPage(WebDriver driver) {
        if (driver == null) {
            throw new IllegalArgumentException(
                    "WebDriver is NULL. Initialize driver before creating InsuranceCompanyPage.");
        }
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(ConfigReader.getInt("wait.explicit")));
        PageFactory.initElements(driver, this);
    }

    @FindBy(xpath = PRACTICE_DETAILS_MENU)
    private WebElement practiceDetailsMenu;

    @FindBy(xpath = INSURANCE_COMPANY_MENU)
    private WebElement insuranceCompanyMenu;

    @FindBy(id = COMPANY_NAME_ID)
    private WebElement companyNameInput;

    @FindBy(id = SUBMITTER_ID)
    private WebElement submitterIdInput;

    @FindBy(id = REMARKS_ID)
    private WebElement remarksInput;

    @FindBy(xpath = SUBMIT_BTN)
    private WebElement submitBtn;

    @FindBy(xpath = CLEAR_BTN)
    private WebElement clearBtn;

    @FindBy(xpath = ADD_INSURANCE_TO_PHYSICIAN_BTN)
    private WebElement addInsuranceToPhysicianBtn;

    @FindBy(xpath = BACK_TO_EDIT_BTN)
    private WebElement backToEditBtn;

    @FindBy(xpath = CONFIRM_AND_CREATE_BTN)
    private WebElement confirmAndCreateBtn;

    @FindBy(xpath = GO_TO_SEARCH_BTN)
    private WebElement goToSearchBtn;

    @FindBy(xpath = CREATE_ANOTHER_BTN)
    private WebElement createAnotherBtn;

    // ==================== Internal Helpers ====================

    public void pause(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private void scrollCenter(WebElement element) {
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({behavior:'instant', block:'center', inline:'nearest'});", element);
    }

    private void safeClick(WebElement element) {
        wait.until(ExpectedConditions.visibilityOf(element));
        scrollCenter(element);
        try {
            element.click();
        } catch (Exception e) {
            jsClick(element);
        }
    }

    public boolean isPresent(String xpath) {
        return !driver.findElements(By.xpath(xpath)).isEmpty();
    }

    public boolean isVisible(String xpath) {
        List<WebElement> list = driver.findElements(By.xpath(xpath));
        return !list.isEmpty() && displayedMethod(list.get(0));
    }

    private WebElement fieldElement(String key) {
        String id = FIELD_IDS.get(key);
        if (id == null) {
            throw new IllegalArgumentException("Unknown Insurance Company field key: " + key);
        }
        return wait.until(ExpectedConditions.presenceOfElementLocated(By.id(id)));
    }

    private void clearAndType(WebElement element, String value) {
        wait.until(ExpectedConditions.visibilityOf(element));
        scrollCenter(element);
        try {
            element.click();
        } catch (Exception e) {
            jsClick(element);
        }
        element.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.DELETE);
        if (value != null && !value.isEmpty()) {
            element.sendKeys(value);
        }
    }

    private void openAntSelect(String inputId) {
        WebElement selector = wait.until(ExpectedConditions.presenceOfElementLocated(
                By.xpath("//input[@id='" + inputId + "']/ancestor::div[contains(@class,'ant-select-selector')]")));
        scrollCenter(selector);
        pause(200);
        try {
            new Actions(driver).moveToElement(selector).click().perform();
        } catch (Exception e) {
            ((JavascriptExecutor) driver).executeScript(
                    "arguments[0].dispatchEvent(new MouseEvent('mousedown', {bubbles:true})); arguments[0].click();",
                    selector);
        }
        pause(450);
    }

    public List<String> getDropdownOptions(String inputId) {
        openAntSelect(inputId);
        List<String> options = new ArrayList<>();
        List<WebElement> els = driver.findElements(By.cssSelector(
                ".ant-select-dropdown:not(.ant-select-dropdown-hidden) .ant-select-item-option"));
        for (WebElement el : els) {
            String title = el.getAttribute("title");
            String text = (title != null && !title.trim().isEmpty()) ? title.trim() : el.getText().trim();
            if (!text.isEmpty()) {
                options.add(text);
            }
        }
        // Close dropdown cleanly
        try {
            driver.findElement(By.tagName("h2")).click();
        } catch (Exception ignored) {
            driver.findElement(By.tagName("body")).sendKeys(Keys.ESCAPE);
        }
        pause(250);
        return options;
    }

    private void selectAntDropdownOption(String inputId, String optionText) {
        openAntSelect(inputId);
        String optionXpath = "//div[contains(@class,'ant-select-dropdown') and not(contains(@class,'ant-select-dropdown-hidden'))]"
                + "//div[contains(@class,'ant-select-item-option') and (normalize-space(@title)='" + optionText
                + "' or normalize-space()='" + optionText + "')]";
        List<WebElement> options = driver.findElements(By.xpath(optionXpath));
        if (options.isEmpty()) {
            WebElement input = driver.findElement(By.id(inputId));
            input.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.DELETE);
            input.sendKeys(optionText);
            pause(500);
            options = driver.findElements(By.xpath(optionXpath));
        }
        if (!options.isEmpty()) {
            scrollCenter(options.get(0));
            try {
                options.get(0).click();
            } catch (Exception e) {
                jsClick(options.get(0));
            }
        } else {
            driver.findElement(By.id(inputId)).sendKeys(Keys.ENTER);
        }
        pause(400);
    }

    // ==================== Navigation ====================

    public void navigateToCreateInsuranceCompanyViaMenu(String baseUrl) {
        if (!isVisible(INSURANCE_COMPANY_MENU)) {
            safeClick(practiceDetailsMenu);
            pause(600);
        }
        if (isVisible(INSURANCE_COMPANY_MENU)) {
            safeClick(insuranceCompanyMenu);
        } else {
            goToUrl(baseUrl.replaceAll("/$", "") + CREATE_PATH);
        }
        wait.until(ExpectedConditions.visibilityOf(companyNameInput));
    }

    public void openCreateInsuranceCompanyDirectly(String baseUrl) {
        goToUrl(baseUrl.replaceAll("/$", "") + CREATE_PATH);
    }

    public void waitForCreateFormLoaded() {
        wait.until(ExpectedConditions.visibilityOf(companyNameInput));
    }

    public void openInsuranceSearchPage(String baseUrl) {
        goToUrl(baseUrl.replaceAll("/$", "") + INSURANCE_SEARCH_PATH);
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id(INS_SEARCH_NAME_ID)));
    }

    public void openPatientSearchPage(String baseUrl) {
        goToUrl(baseUrl.replaceAll("/$", "") + PATIENT_SEARCH_PATH);
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id(PAT_SEARCH_PID_ID)));
    }

    public void openPatientModifyDirectly(String baseUrl, String pid) {
        goToUrl(baseUrl.replaceAll("/$", "") + PATIENT_MODIFY_PATH + pid);
        try {
            wait.until(ExpectedConditions.or(
                    ExpectedConditions.visibilityOfElementLocated(By.id(PAT_PRIM_GROUP_ID)),
                    ExpectedConditions.visibilityOfElementLocated(By.id("loginNm"))));
        } catch (Exception ignored) {
            // Proceed to URL assertion
        }
        pause(1500);
    }

    public void openPhysicianSearchPage(String baseUrl) {
        goToUrl(baseUrl.replaceAll("/$", "") + PHYSICIAN_SEARCH_PATH);
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(PHYS_SEARCH_BTN)));
    }

    // ==================== Create Form Verification & Entry ====================

    public boolean isOnCreateInsurancePage() {
        return isVisible(PAGE_HEADER) && "Insurance Details".equals(getActiveStep());
    }

    public String getActiveStep() {
        List<WebElement> step = driver.findElements(By.xpath(ACTIVE_STEP_TITLE));
        return step.isEmpty() ? "" : step.get(0).getText().trim();
    }

    public boolean areAllFormSectionsDisplayed() {
        for (String sec : List.of("Select Existing Company", "Company Information",
                "Address & Contact Details", "Clearinghouse & Processing Details", "Remarks")) {
            if (!isPresent(String.format(SECTION_DIVIDER, sec))) {
                return false;
            }
        }
        return isPresent(SUBMIT_BTN) && isPresent(CLEAR_BTN) && isPresent(TOP_CANCEL_BTN);
    }

    public boolean areCoreFieldsPresent() {
        for (String id : FIELD_IDS.values()) {
            if (driver.findElements(By.id(id)).isEmpty()) {
                return false;
            }
        }
        return true;
    }

    public void enterField(String key, String value) {
        if (value == null) {
            return;
        }
        switch (key) {
        case "existingCompany":
            selectExistingCompany(value);
            break;
        case "payerType":
            selectAntDropdownOption(PAYER_TYPE_ID, value);
            break;
        case "processingMode":
            selectAntDropdownOption(PROCESSING_MODE_ID, value);
            break;
        case "governorate":
            selectGovernorate(value);
            break;
        case "sendTo":
            selectAntDropdownOption(SEND_TO_ID, value);
            break;
        default:
            clearAndType(fieldElement(key), value);
            break;
        }
    }

    public void enterDetails(Map<String, String> data) {
        for (Map.Entry<String, String> entry : data.entrySet()) {
            if (entry.getValue() != null) {
                enterField(entry.getKey(), entry.getValue());
            }
        }
    }

    public void selectExistingCompany(String companyTitle) {
        selectAntDropdownOption(EXISTING_COMPANIES_ID, companyTitle);
        pause(1200);
    }

    public List<String> getExistingCompaniesOptions() {
        return getDropdownOptions(EXISTING_COMPANIES_ID);
    }

    public List<String> getPayerTypeOptions() {
        return getDropdownOptions(PAYER_TYPE_ID);
    }

    public List<String> getProcessingModeOptions() {
        return getDropdownOptions(PROCESSING_MODE_ID);
    }

    public void selectGovernorate(String governorate) {
        WebElement govInput = wait.until(ExpectedConditions.presenceOfElementLocated(By.id(GOVERNORATE_ID)));
        scrollCenter(govInput);
        openAntSelect(GOVERNORATE_ID);
        govInput.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.DELETE);
        govInput.sendKeys(governorate);
        pause(400);
        String optionXpath = "//div[contains(@class,'ant-select-dropdown') and not(contains(@class,'ant-select-dropdown-hidden'))]"
                + "//div[contains(@class,'ant-select-item-option') and @title='" + governorate + "']";
        List<WebElement> opts = driver.findElements(By.xpath(optionXpath));
        if (!opts.isEmpty()) {
            jsClick(opts.get(0));
        } else {
            govInput.sendKeys(Keys.ENTER);
        }
        pause(300);
    }

    /** Changes the country dialing code dropdown associated with a phone input (contactPhone/telNo1/telNo2/faxNo). */
    public void selectPhoneCountryCode(String phoneFieldKey, String codeOptionPrefix) {
        String phoneInputId = FIELD_IDS.get(phoneFieldKey);
        WebElement codeSelector = wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath(
                "//input[@id='" + phoneInputId
                        + "']/ancestor::div[contains(@class,'ant-form-item-control')][1]//div[contains(@class,'ant-select-selector')]")));
        scrollCenter(codeSelector);
        new Actions(driver).moveToElement(codeSelector).click().perform();
        pause(500);
        String optXpath = "//div[contains(@class,'ant-select-dropdown') and not(contains(@class,'ant-select-dropdown-hidden'))]"
                + "//div[contains(@class,'ant-select-item-option') and contains(@title,'" + codeOptionPrefix + "')]";
        WebElement opt = wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath(optXpath)));
        scrollCenter(opt);
        jsClick(opt);
        pause(400);
    }

    public String getPhoneCountryCode(String phoneFieldKey) {
        String phoneInputId = FIELD_IDS.get(phoneFieldKey);
        List<WebElement> items = driver.findElements(By.xpath(
                "//input[@id='" + phoneInputId
                        + "']/ancestor::div[contains(@class,'ant-form-item-control')][1]//span[contains(@class,'ant-select-selection-item')]"));
        return items.isEmpty() ? "" : items.get(0).getText().trim();
    }

    public String getFieldValue(String key) {
        if ("governorate".equals(key) || "payerType".equals(key) || "processingMode".equals(key)
                || "sendTo".equals(key) || "existingCompany".equals(key)) {
            return getSelectedDropdownText(FIELD_IDS.get(key));
        }
        WebElement el = fieldElement(key);
        String val = getDomProperty(el, "value");
        return val == null ? "" : val;
    }

    public String getSelectedDropdownText(String inputId) {
        List<WebElement> selected = driver.findElements(By.xpath(
                "//input[@id='" + inputId
                        + "']/ancestor::div[contains(@class,'ant-select-selector')]//span[contains(@class,'ant-select-selection-item')]"));
        return selected.isEmpty() ? "" : selected.get(0).getText().trim();
    }

    public boolean isSubmitterIdEnabled() {
        return enabledMethod(submitterIdInput);
    }

    public String getRemarksCounterText() {
        scrollCenter(remarksInput);
        String dataCount = (String) ((JavascriptExecutor) driver).executeScript(
                "var wrap = document.querySelector('#rem').closest('.ant-input-textarea-show-count, .ant-input-show-count, .ant-form-item-control');"
                        + "if (!wrap) return '';"
                        + "var attr = wrap.getAttribute('data-count');"
                        + "if (attr) return attr;"
                        + "var cnt = wrap.querySelector('.ant-input-data-count');"
                        + "return cnt ? cnt.innerText.trim() : wrap.innerText.trim();");
        return dataCount == null ? "" : dataCount.trim();
    }

    // ==================== Create Wizard Buttons ====================

    public void clickSubmit() {
        safeClick(submitBtn);
        pause(1300);
    }

    public void clickClear() {
        safeClick(clearBtn);
        pause(600);
    }

    public void clickTopCancel() {
        WebElement btn = wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath(TOP_CANCEL_BTN)));
        safeClick(btn);
        pause(1200);
    }

    public void clickBottomCancel() {
        WebElement btn = wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath(BOTTOM_CANCEL_BTN)));
        safeClick(btn);
        pause(1200);
    }

    public void clickBackToEdit() {
        safeClick(backToEditBtn);
        wait.until(ExpectedConditions.visibilityOf(companyNameInput));
        pause(400);
    }

    public void clickConfirmAndCreate() {
        safeClick(confirmAndCreateBtn);
        pause(1500);
    }

    public void clickCreateAnother() {
        safeClick(createAnotherBtn);
        wait.until(ExpectedConditions.visibilityOf(companyNameInput));
        pause(400);
    }

    public void clickGoToSearch() {
        safeClick(goToSearchBtn);
        pause(1200);
    }

    public boolean isConfirmStepDisplayed() {
        return "Confirm".equals(getActiveStep()) && isVisible(CONFIRM_AND_CREATE_BTN);
    }

    public boolean isCompleteStepDisplayed() {
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(SUCCESS_TITLE)));
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public String getSuccessTitleText() {
        return elementGetText(wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(SUCCESS_TITLE))));
    }

    public String getSuccessSubtitleText() {
        List<WebElement> sub = driver.findElements(By.xpath(SUCCESS_SUBTITLE));
        return sub.isEmpty() ? "" : sub.get(0).getText().trim();
    }

    public boolean areCompleteStepActionsDisplayed() {
        return isVisible(GO_TO_SEARCH_BTN) && isVisible(CREATE_ANOTHER_BTN);
    }

    // ==================== Add Insurance to Physician Modal ====================

    public void clickAddInsuranceToPhysician() {
        safeClick(addInsuranceToPhysicianBtn);
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(MODAL_TITLE)));
        pause(400);
    }

    public boolean isAddPhysicianModalVisible() {
        return isVisible(MODAL_TITLE) && isVisible(MODAL_ROOT);
    }

    public String getModalInsuranceCompanyName() {
        WebElement inp = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id(MODAL_INSURANCE_NAME_ID)));
        String val = getDomProperty(inp, "value");
        return val == null ? "" : val;
    }

    /** Maps a physician via the Add Insurance to Physician modal and returns any toast/alert message. */
    public String mapInsuranceToPhysicianInModal(String physicianName, String groupId, String providerId, String medPct) {
        clickAddInsuranceToPhysician();
        selectAntDropdownOption(MODAL_PHYSICIAN_ID, physicianName);
        if (groupId != null && !groupId.isEmpty()) {
            clearAndType(driver.findElement(By.id(MODAL_GROUP_ID)), groupId);
        }
        clearAndType(driver.findElement(By.id(MODAL_PROVIDER_ID)), providerId);
        if (medPct != null && !medPct.isEmpty()) {
            clearAndType(driver.findElement(By.id(MODAL_MED_PCT_ID)), medPct);
        }
        clickModalSubmit();
        pause(1200);
        return getAlertMessages();
    }

    public void clickModalSubmit() {
        WebElement btn = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(MODAL_SUBMIT_BTN)));
        safeClick(btn);
        pause(600);
    }

    public void clickModalCancel() {
        WebElement btn = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(MODAL_CANCEL_BTN)));
        safeClick(btn);
        pause(600);
    }

    public List<String> getModalValidationErrors() {
        return driver.findElements(By.xpath(MODAL_ERRORS)).stream()
                .map(e -> e.getText().trim())
                .filter(s -> !s.isEmpty())
                .toList();
    }

    // ==================== Insurance Search & Modify ====================

    public void searchInsuranceByName(String companyName) {
        WebElement inp = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id(INS_SEARCH_NAME_ID)));
        clearAndType(inp, companyName);
        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(By.xpath(INS_SEARCH_SUBMIT_BTN)));
        safeClick(btn);
        pause(2000);
    }

    public List<String> getTableRowTexts() {
        List<String> rows = new ArrayList<>();
        for (WebElement row : driver.findElements(By.xpath(TABLE_ROWS))) {
            rows.add(row.getText().trim());
        }
        return rows;
    }

    public boolean openFirstInsuranceResultForModify() {
        List<WebElement> btns = driver.findElements(By.xpath(FIRST_ROW_ACTION_BTN));
        if (btns.isEmpty()) {
            return false;
        }
        safeClick(btns.get(0));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id(COMPANY_NAME_ID)));
        pause(800);
        return true;
    }

    public String getModifyInsuranceFieldById(String domId) {
        List<WebElement> els = driver.findElements(By.id(domId));
        if (els.isEmpty()) {
            return "";
        }
        String val = getDomProperty(els.get(0), "value");
        return val == null ? "" : val.trim();
    }

    // ==================== Physician Search & Insurance Verification ====================

    public boolean openPhysicianModifyByName(String baseUrl, String physicianFullName) {
        openPhysicianSearchPage(baseUrl);
        safeClick(wait.until(ExpectedConditions.elementToBeClickable(By.xpath(PHYS_SEARCH_BTN))));
        pause(2000);
        List<WebElement> rows = driver.findElements(By.xpath(TABLE_ROWS));
        String token = physicianFullName.split("\\s+").length > 1
                ? physicianFullName.split("\\s+")[1] : physicianFullName;
        for (WebElement row : rows) {
            if (row.getText().toLowerCase().contains(token.toLowerCase())) {
                List<WebElement> editBtns = row.findElements(By.xpath(".//button[normalize-space()='Edit']"));
                if (!editBtns.isEmpty()) {
                    safeClick(editBtns.get(0));
                    pause(2000);
                    return true;
                }
            }
        }
        return false;
    }

    public String getPhysicianAssociatedInsuranceText() {
        WebElement tab = wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath(PHYS_ADD_INS_TAB)));
        safeClick(tab);
        pause(1200);
        List<WebElement> viewBtns = driver.findElements(By.xpath(PHYS_VIEW_INS_BTN));
        if (!viewBtns.isEmpty() && displayedMethod(viewBtns.get(0))) {
            safeClick(viewBtns.get(0));
            pause(1200);
        }
        return getPageBodyText();
    }

    // ==================== Patient Search & Modify Insurance ====================

    public void searchPatientById(String baseUrl, String patientId) {
        openPatientSearchPage(baseUrl);
        WebElement pidInp = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id(PAT_SEARCH_PID_ID)));
        clearAndType(pidInp, patientId);
        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(By.xpath(PAT_SEARCH_BTN)));
        safeClick(btn);
        pause(2000);
    }

    public boolean openPatientModifyFromSearchResults(String patientId) {
        List<WebElement> links = driver.findElements(By.xpath(
                "//tr[contains(@class,'ant-table-row')]//a[normalize-space()='" + patientId + "']"));
        if (links.isEmpty()) {
            return false;
        }
        safeClick(links.get(0));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(PAT_SAVE_DEMO_BTN)));
        pause(1200);
        return true;
    }

    public boolean isInsuranceAvailableInPatientDropdown(String companyName) {
        openAntSelect(PAT_PRIM_INS_ID);
        WebElement inp = driver.findElement(By.id(PAT_PRIM_INS_ID));
        inp.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.DELETE);
        inp.sendKeys(companyName);
        pause(700);
        List<WebElement> opts = driver.findElements(By.cssSelector(
                ".ant-select-dropdown:not(.ant-select-dropdown-hidden) .ant-select-item-option"));
        boolean found = false;
        for (WebElement o : opts) {
            String title = o.getAttribute("title");
            String txt = (title != null && !title.isEmpty()) ? title : o.getText();
            if (txt.toLowerCase().contains(companyName.toLowerCase())) {
                found = true;
                break;
            }
        }
        try {
            driver.findElement(By.tagName("h2")).click();
        } catch (Exception ignored) {
            inp.sendKeys(Keys.ESCAPE);
        }
        pause(300);
        return found;
    }

    public void selectPatientPrimaryInsurance(String companyName) {
        selectAntDropdownOption(PAT_PRIM_INS_ID, companyName);
    }

    public void selectPatientSecondaryInsurance(String companyName) {
        selectAntDropdownOption(PAT_SEC_INS_ID, companyName);
    }

    public String getPatientSelectedPrimaryInsurance() {
        return getSelectedDropdownText(PAT_PRIM_INS_ID);
    }

    public String getPatientSelectedSecondaryInsurance() {
        return getSelectedDropdownText(PAT_SEC_INS_ID);
    }

    private void setAntDate(String inputId, String dateStr) {
        WebElement inp = wait.until(ExpectedConditions.presenceOfElementLocated(By.id(inputId)));
        scrollCenter(inp);
        ((JavascriptExecutor) driver).executeScript("arguments[0].focus(); arguments[0].click();", inp);
        pause(200);
        inp.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        if (dateStr != null && !dateStr.isEmpty()) {
            String formatted = dateStr;
            if (dateStr.matches("\\d{4}-\\d{2}-\\d{2}")) {
                String[] p = dateStr.split("-");
                formatted = p[1] + "/" + p[2] + "/" + p[0];
            }
            inp.sendKeys(formatted);
            // TAB (not ENTER) - ENTER inside Ant DatePicker submits the surrounding form prematurely
            inp.sendKeys(Keys.TAB);
        } else {
            List<WebElement> clearIcons = inp.findElements(By.xpath(
                    "./ancestor::div[contains(@class,'ant-picker')][1]//span[contains(@class,'ant-picker-clear')]"));
            if (!clearIcons.isEmpty()) {
                jsClick(clearIcons.get(0));
            }
            inp.sendKeys(Keys.TAB);
        }
        pause(300);
    }

    public void fillPatientPrimaryInsuranceDetails(String companyName, String groupNo, String policyNo,
            String effFrom, String effEnd) {
        // Ensure required patient email is filled if empty so demographics form saves cleanly
        List<WebElement> emailEls = driver.findElements(By.id(PAT_EMAIL_ID));
        if (!emailEls.isEmpty()) {
            String curEmail = getDomProperty(emailEls.get(0), "value");
            if (curEmail == null || curEmail.trim().isEmpty()) {
                clearAndType(emailEls.get(0), "qa.patient@example.com");
            }
        }
        if (companyName != null) {
            selectPatientPrimaryInsurance(companyName);
        }
        clearAndType(driver.findElement(By.id(PAT_PRIM_GROUP_ID)), groupNo);
        clearAndType(driver.findElement(By.id(PAT_PRIM_POLICY_ID)), policyNo);
        setAntDate(PAT_PRIM_EFF_FROM_ID, effFrom);
        setAntDate(PAT_PRIM_EFF_END_ID, effEnd);
    }

    public void fillPatientSecondaryInsuranceDetails(String companyName, String groupNo, String policyNo,
            String effFrom, String effEnd) {
        if (companyName != null) {
            selectPatientSecondaryInsurance(companyName);
        }
        clearAndType(driver.findElement(By.id(PAT_SEC_GROUP_ID)), groupNo);
        clearAndType(driver.findElement(By.id(PAT_SEC_POLICY_ID)), policyNo);
        setAntDate(PAT_SEC_EFF_FROM_ID, effFrom);
        setAntDate(PAT_SEC_EFF_END_ID, effEnd);
    }

    public void clearPatientPrimaryPolicyFields() {
        clearAndType(driver.findElement(By.id(PAT_PRIM_GROUP_ID)), "");
        clearAndType(driver.findElement(By.id(PAT_PRIM_POLICY_ID)), "");
        setAntDate(PAT_PRIM_EFF_FROM_ID, "");
        setAntDate(PAT_PRIM_EFF_END_ID, "");
    }

    public String getPatientFieldValueById(String id) {
        List<WebElement> els = driver.findElements(By.id(id));
        if (els.isEmpty()) {
            return "";
        }
        String v = getDomProperty(els.get(0), "value");
        return v == null ? "" : v.trim();
    }

    public void clickSavePatientDemographics() {
        WebElement btn = wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath(PAT_SAVE_DEMO_BTN)));
        safeClick(btn);
        pause(2000);
    }

    // ==================== Validation & General Helpers ====================

    public List<String> getAllValidationErrors() {
        return driver.findElements(By.xpath(ALL_ERROR_MESSAGES)).stream()
                .map(e -> e.getText().trim())
                .filter(s -> !s.isEmpty())
                .toList();
    }

    public String getFieldError(String key) {
        String id = FIELD_IDS.get(key);
        if (id == null) {
            throw new IllegalArgumentException("Unknown field key: " + key);
        }
        List<WebElement> errs = driver.findElements(By.xpath(String.format(FIELD_ERROR_BY_ID, id)));
        return errs.isEmpty() ? "" : errs.get(0).getText().trim();
    }

    public boolean hasFieldError(String key) {
        return !getFieldError(key).isEmpty();
    }

    public String getAlertMessages() {
        StringBuilder sb = new StringBuilder();
        for (WebElement e : driver.findElements(By.xpath(ALERT_TOAST_MESSAGES))) {
            String t = e.getText().trim();
            if (!t.isEmpty()) {
                sb.append(t).append(" | ");
            }
        }
        return sb.toString().trim();
    }

    public boolean isAlertPresent() {
        try {
            driver.switchTo().alert();
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public String getPageBodyText() {
        return driver.findElement(By.tagName("body")).getText();
    }
}
