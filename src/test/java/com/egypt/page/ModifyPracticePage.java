package com.egypt.page;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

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

public class ModifyPracticePage extends BaseClass {

    // ---------- Sidebar Navigation ----------
    private static final String SEARCH_MODIFY_MENU = "//span[@class='sidebar-label' and normalize-space()='Search/Modify']";
    private static final String MODIFY_PRACTICE_SUBMENU = "//a[contains(@class,'submenu-item') and contains(@href,'/practice/modify') and normalize-space()='Modify Practice']";

    // ---------- Page Header & Tabs ----------
    private static final String PAGE_HEADING = "//h1[contains(normalize-space(),'Modify Profile')] | //h2[contains(normalize-space(),'Modify Profile')]";
    private static final String BACK_BTN = "//button[normalize-space()='Back' or .//span[normalize-space()='Back']]";
    private static final String COMPANY_PROFILE_TAB = "//div[@role='tab' and contains(normalize-space(),'Company Profile')]";
    private static final String DEFAULT_SETTINGS_TAB = "//div[@role='tab' and contains(normalize-space(),'Default Settings')]";
    private static final String HEADER_PRACTICE_BANNER = "//*[not(*) and contains(normalize-space(),'HOSPVALUE01') and contains(normalize-space(),'--')]";

    // ---------- Tab 1: Practice Identification & Addresses ----------
    private static final String PR_NAME = "//input[@id='prName']";
    private static final String NETWORK_TYPE_SELECT = "//input[@id='networkType']/ancestor::div[contains(@class,'ant-select')]";
    private static final String NETWORK_TYPE_LABEL = "//label[@for='networkType']";
    private static final String CLASSIFICATION_SELECT = "//input[@id='classification']/ancestor::div[contains(@class,'ant-select')]";
    private static final String P_ADDRESS1 = "//input[@id='pAddress1']";
    private static final String P_ADDRESS2 = "//input[@id='pAddress2']";
    private static final String P_CITY = "//input[@id='pCity']";
    private static final String P_COUNTRY_SELECT = "//input[@id='pcountry']/ancestor::div[contains(@class,'ant-select')]";
    private static final String P_STATE_SELECT = "//input[@id='pStateCode']/ancestor::div[contains(@class,'ant-select')]";
    private static final String P_ZIP = "//input[@id='pZip']";
    private static final String COPY_ADDRESS_BTN = "//button[contains(normalize-space(),'Copy Address to Billing')]";

    // ---------- Tab 1: Billing / Remittance Details ----------
    private static final String PT_ADDRESS1 = "//input[@id='ptAddress1']";
    private static final String PT_ADDRESS2 = "//input[@id='ptAddress2']";
    private static final String PT_CITY = "//input[@id='ptCity']";
    private static final String PT_COUNTRY_SELECT = "//input[@id='ptcountry']/ancestor::div[contains(@class,'ant-select')]";
    private static final String PT_STATE_SELECT = "//input[@id='ptStateCode']/ancestor::div[contains(@class,'ant-select')]";
    private static final String PT_ZIP = "//input[@id='ptZip']";
    private static final String PT_PHONE = "//input[@id='ptPhoneNo']";
    private static final String PT_FAX = "//input[@id='ptFax']";
    private static final String PT_EMAIL = "//input[@id='ptEmail']";
    private static final String ORG_TYPE_SELECT = "//input[@id='orgCode']/ancestor::div[contains(@class,'ant-select')]";
    private static final String PR_DESC = "//textarea[@id='prDesc']";
    private static final String PAT_STMT = "//input[@id='patstmt']";
    private static final String PRAC_TYPE_SELECT = "//input[@id='practype']/ancestor::div[contains(@class,'ant-select')]";
    private static final String PROVIDER = "//input[@id='provider']";

    // ---------- Tab 1: Medicine Discounts & Group IDs ----------
    private static final String LOCAL_DRUG_DISCOUNT = "//input[@id='localDrugDiscount']";
    private static final String IMPORT_DRUG_DISCOUNT = "//input[@id='importDrugDiscount']";
    private static final String TPA_CHRONIC_DISCOUNT = "//input[@id='tpaChronicDiscount']";
    private static final String TPA_NON_CHRONIC_DISCOUNT = "//input[@id='tpaNonChronicDiscount']";
    private static final String PAT_CHRONIC_DISCOUNT = "//input[@id='chronicDiscount']";
    private static final String PAT_NON_CHRONIC_DISCOUNT = "//input[@id='nonChronicDiscount']";
    private static final String PG_TAX_ID = "//input[@id='pgTaxId']";
    private static final String PG_MEDICARE = "//input[@id='pgMedicare']";
    private static final String PG_MEDICAID = "//input[@id='pgMedicaid']";
    private static final String PG_BCBS = "//input[@id='pgBcBs']";
    private static final String PG_TRICARE = "//input[@id='pgTericareChampus']";
    private static final String NPI = "//input[@id='npi']";
    private static final String MEDICARE_RR = "//input[@id='medicarerr']";

    // ---------- Tab 1: Management Profile ----------
    private static final String OM_PREFIX_SELECT = "//input[@id='omPrefix']/ancestor::div[contains(@class,'ant-select')]";
    private static final String OM_FIRST_NAME = "//input[@id='omFirstName']";
    private static final String OM_MIDDLE_NAME = "//input[@id='omMiddleName']";
    private static final String OM_LAST_NAME = "//input[@id='omLastName']";
    private static final String OM_CELL = "//input[@id='omCell']";
    private static final String OM_SSN = "//input[@id='omSSN']";
    private static final String OM_SEX_SELECT = "//input[@id='omSex']/ancestor::div[contains(@class,'ant-select')]";
    private static final String OM_DOB = "//input[@id='omDob']";
    private static final String OM_DAY_PHONE = "//input[@id='omDayPhone']";
    private static final String OM_EXT = "//input[@id='ext']";
    private static final String OM_EVE_PHONE = "//input[@id='omEvePhone']";
    private static final String OM_EMAIL = "//input[@id='omEmail']";
    private static final String P_USERNAME = "//input[@id='pUserName']";
    private static final String P_PASSWORD = "//input[@id='pPassword']";
    private static final String P_PASSWORD_EYE = "//input[@id='pPassword']/following-sibling::span//span[contains(@class,'ant-input-password-icon')] | //span[contains(@class,'ant-input-password-icon')]";
    private static final String BILLING_AGENT_SELECT = "//input[@id='pomba']/ancestor::div[contains(@class,'ant-select')]";
    private static final String TRANSCRIPTION_AGENCY_SELECT = "//input[@id='associatedTA']/ancestor::div[contains(@class,'ant-select')]";

    // ---------- Tab 1 Action Buttons ----------
    private static final String NEXT_STEP_BTN = "//button[normalize-space()='Next Step' or .//span[normalize-space()='Next Step']]";
    private static final String RESET_BTN = "//button[normalize-space()='Reset' or .//span[normalize-space()='Reset']]";
    private static final String CANCEL_BTN = "//button[normalize-space()='Cancel' or .//span[normalize-space()='Cancel']]";

    // ---------- Tab 2: Default Settings & Workflow ----------
    private static final String PREVIOUS_BTN = "//button[normalize-space()='Previous' or .//span[normalize-space()='Previous']]";
    private static final String UPDATE_PROFILE_BTN = "//button[@type='submit' and (normalize-space()='Update Profile' or .//span[normalize-space()='Update Profile'])]";
    private static final String DEF_MIN_STMT_AMT = "//input[@id='practiceDefaults_txtPatMinAmt']";
    private static final String DEF_DEL_MIN_AMT = "//input[@id='practiceDefaults_txtDelMinAmt']";
    private static final String DEF_DEL_MIN_AGE = "//input[@id='practiceDefaults_txtDelMinAge']";
    private static final String DEF_CITY = "//input[@id='practiceDefaults_city']";
    private static final String DEF_AREA_CODE = "//input[@id='practiceDefaults_areacode']";
    private static final String DEF_MED_LOCALITY = "//input[@id='practiceDefaults_medlocality']";
    private static final String DEF_ALLOWABLE_PCT = "//input[@id='practiceDefaults_medpercentage']";
    private static final String DEF_FOOTER_MSG = "//textarea[@id='practiceDefaults_foot']";
    private static final String DEF_APPT_BY_SELECT = "//input[@id='practiceDefaults_appby']/ancestor::div[contains(@class,'ant-select')]";
    private static final String DEF_FEE_TYPE_SELECT = "//input[@id='practiceDefaults_feeType']/ancestor::div[contains(@class,'ant-select')]";
    private static final String DEF_HEADER_FONT_SELECT = "//input[@id='practiceDefaults_headerfont']/ancestor::div[contains(@class,'ant-select')]";

    // ---------- Common Ant Design Helpers ----------
    private static final String FORM_ERRORS = "//div[contains(@class,'ant-form-item-explain-error')][normalize-space()!='']";
    private static final String TOAST_MESSAGE = "//div[contains(@class,'ant-message-notice')]";
    private static final String VISIBLE_DROPDOWN_OPTION = "(//div[contains(@class,'ant-select-dropdown') and not(contains(@class,'ant-select-dropdown-hidden'))])[last()]//div[contains(@class,'ant-select-item-option') and normalize-space()='%s']";

    private WebDriver driver;

    public ModifyPracticePage(WebDriver driver) {
        if (driver == null) {
            throw new IllegalArgumentException("WebDriver is NULL. Initialize driver before creating ModifyPracticePage.");
        }
        this.driver = driver;
        PageFactory.initElements(driver, this);
    }

    @FindBy(xpath = SEARCH_MODIFY_MENU) private WebElement searchModifyMenu;
    @FindBy(xpath = MODIFY_PRACTICE_SUBMENU) private WebElement modifyPracticeSubmenu;
    @FindBy(xpath = PAGE_HEADING) private WebElement pageHeading;
    @FindBy(xpath = BACK_BTN) private WebElement backBtn;
    @FindBy(xpath = COMPANY_PROFILE_TAB) private WebElement companyProfileTab;
    @FindBy(xpath = DEFAULT_SETTINGS_TAB) private WebElement defaultSettingsTab;
    @FindBy(xpath = PR_NAME) private WebElement prName;
    @FindBy(xpath = NETWORK_TYPE_SELECT) private WebElement networkTypeSelect;
    @FindBy(xpath = CLASSIFICATION_SELECT) private WebElement classificationSelect;
    @FindBy(xpath = P_ADDRESS1) private WebElement pAddress1;
    @FindBy(xpath = P_ADDRESS2) private WebElement pAddress2;
    @FindBy(xpath = P_CITY) private WebElement pCity;
    @FindBy(xpath = P_COUNTRY_SELECT) private WebElement pCountrySelect;
    @FindBy(xpath = P_STATE_SELECT) private WebElement pStateSelect;
    @FindBy(xpath = P_ZIP) private WebElement pZip;
    @FindBy(xpath = COPY_ADDRESS_BTN) private WebElement copyAddressBtn;
    @FindBy(xpath = PT_ADDRESS1) private WebElement ptAddress1;
    @FindBy(xpath = PT_ADDRESS2) private WebElement ptAddress2;
    @FindBy(xpath = PT_CITY) private WebElement ptCity;
    @FindBy(xpath = PT_COUNTRY_SELECT) private WebElement ptCountrySelect;
    @FindBy(xpath = PT_STATE_SELECT) private WebElement ptStateSelect;
    @FindBy(xpath = PT_ZIP) private WebElement ptZip;
    @FindBy(xpath = PT_PHONE) private WebElement ptPhone;
    @FindBy(xpath = PT_FAX) private WebElement ptFax;
    @FindBy(xpath = PT_EMAIL) private WebElement ptEmail;
    @FindBy(xpath = ORG_TYPE_SELECT) private WebElement orgTypeSelect;
    @FindBy(xpath = PR_DESC) private WebElement prDesc;
    @FindBy(xpath = PAT_STMT) private WebElement patStmt;
    @FindBy(xpath = PRAC_TYPE_SELECT) private WebElement pracTypeSelect;
    @FindBy(xpath = PROVIDER) private WebElement provider;
    @FindBy(xpath = LOCAL_DRUG_DISCOUNT) private WebElement localDrugDiscount;
    @FindBy(xpath = IMPORT_DRUG_DISCOUNT) private WebElement importDrugDiscount;
    @FindBy(xpath = TPA_CHRONIC_DISCOUNT) private WebElement tpaChronicDiscount;
    @FindBy(xpath = TPA_NON_CHRONIC_DISCOUNT) private WebElement tpaNonChronicDiscount;
    @FindBy(xpath = PAT_CHRONIC_DISCOUNT) private WebElement patChronicDiscount;
    @FindBy(xpath = PAT_NON_CHRONIC_DISCOUNT) private WebElement patNonChronicDiscount;
    @FindBy(xpath = PG_TAX_ID) private WebElement pgTaxId;
    @FindBy(xpath = PG_MEDICARE) private WebElement pgMedicare;
    @FindBy(xpath = PG_MEDICAID) private WebElement pgMedicaid;
    @FindBy(xpath = PG_BCBS) private WebElement pgBcbs;
    @FindBy(xpath = PG_TRICARE) private WebElement pgTricare;
    @FindBy(xpath = NPI) private WebElement npi;
    @FindBy(xpath = MEDICARE_RR) private WebElement medicareRR;
    @FindBy(xpath = OM_PREFIX_SELECT) private WebElement omPrefixSelect;
    @FindBy(xpath = OM_FIRST_NAME) private WebElement omFirstName;
    @FindBy(xpath = OM_MIDDLE_NAME) private WebElement omMiddleName;
    @FindBy(xpath = OM_LAST_NAME) private WebElement omLastName;
    @FindBy(xpath = OM_CELL) private WebElement omCell;
    @FindBy(xpath = OM_SSN) private WebElement omSsn;
    @FindBy(xpath = OM_SEX_SELECT) private WebElement omSexSelect;
    @FindBy(xpath = OM_DOB) private WebElement omDob;
    @FindBy(xpath = OM_DAY_PHONE) private WebElement omDayPhone;
    @FindBy(xpath = OM_EXT) private WebElement omExt;
    @FindBy(xpath = OM_EVE_PHONE) private WebElement omEvePhone;
    @FindBy(xpath = OM_EMAIL) private WebElement omEmail;
    @FindBy(xpath = P_USERNAME) private WebElement pUsername;
    @FindBy(xpath = P_PASSWORD) private WebElement pPassword;
    @FindBy(xpath = P_PASSWORD_EYE) private WebElement pPasswordEye;
    @FindBy(xpath = BILLING_AGENT_SELECT) private WebElement billingAgentSelect;
    @FindBy(xpath = TRANSCRIPTION_AGENCY_SELECT) private WebElement transcriptionAgencySelect;
    @FindBy(xpath = NEXT_STEP_BTN) private WebElement nextStepBtn;
    @FindBy(xpath = RESET_BTN) private WebElement resetBtn;
    @FindBy(xpath = CANCEL_BTN) private WebElement cancelBtn;
    @FindBy(xpath = PREVIOUS_BTN) private WebElement previousBtn;
    @FindBy(xpath = UPDATE_PROFILE_BTN) private WebElement updateProfileBtn;
    @FindBy(xpath = DEF_MIN_STMT_AMT) private WebElement defMinStmtAmt;
    @FindBy(xpath = DEF_DEL_MIN_AMT) private WebElement defDelMinAmt;
    @FindBy(xpath = DEF_DEL_MIN_AGE) private WebElement defDelMinAge;
    @FindBy(xpath = DEF_CITY) private WebElement defCity;
    @FindBy(xpath = DEF_AREA_CODE) private WebElement defAreaCode;
    @FindBy(xpath = DEF_MED_LOCALITY) private WebElement defMedLocality;
    @FindBy(xpath = DEF_ALLOWABLE_PCT) private WebElement defAllowablePct;
    @FindBy(xpath = DEF_FOOTER_MSG) private WebElement defFooterMsg;
    @FindBy(xpath = DEF_APPT_BY_SELECT) private WebElement defApptBySelect;
    @FindBy(xpath = DEF_FEE_TYPE_SELECT) private WebElement defFeeTypeSelect;
    @FindBy(xpath = DEF_HEADER_FONT_SELECT) private WebElement defHeaderFontSelect;

    // ---------- Helpers ----------
    private void scrollAndClick(WebElement el) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        wait.until(ExpectedConditions.visibilityOf(el));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center', inline:'nearest'});", el);
        try {
            wait.until(ExpectedConditions.elementToBeClickable(el)).click();
        } catch (ElementClickInterceptedException e) {
            jsClick(el);
        }
    }

    private void clearAndType(WebElement el, String text) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        wait.until(ExpectedConditions.visibilityOf(el));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center', inline:'nearest'}); arguments[0].focus();", el);
        el.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        if (text != null && !text.isEmpty()) {
            el.sendKeys(text);
        }
    }

    private void openAntSelect(WebElement selectContainer) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        wait.until(ExpectedConditions.visibilityOf(selectContainer));
        WebElement selector = selectContainer.findElement(By.cssSelector(".ant-select-selector"));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center', inline:'nearest'});", selector);
        try {
            wait.until(ExpectedConditions.elementToBeClickable(selector)).click();
        } catch (ElementClickInterceptedException e) {
            ((JavascriptExecutor) driver).executeScript(
                "arguments[0].dispatchEvent(new MouseEvent('mousedown', {bubbles: true})); arguments[0].click();",
                selector
            );
        }
    }

    private void selectAntOption(WebElement selectContainer, String optionText) {
        openAntSelect(selectContainer);
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        WebElement option = wait.until(ExpectedConditions.elementToBeClickable(
            By.xpath(String.format(VISIBLE_DROPDOWN_OPTION, optionText))
        ));
        try {
            option.click();
        } catch (ElementClickInterceptedException e) {
            jsClick(option);
        }
        wait.until(d -> getSelectText(selectContainer).contains(optionText));
    }

    private String getSelectText(WebElement selectContainer) {
        List<WebElement> items = selectContainer.findElements(By.cssSelector(".ant-select-selection-item"));
        if (!items.isEmpty()) {
            return items.get(0).getText().trim();
        }
        return selectContainer.getText().trim();
    }

    // ---------- Navigation ----------
    public void navigateToModifyPractice() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(25));
        wait.until(ExpectedConditions.visibilityOf(searchModifyMenu));

        boolean navigated = false;
        for (int attempt = 0; attempt < 3 && !navigated; attempt++) {
            try {
                scrollAndClick(searchModifyMenu);
                WebElement sub = new WebDriverWait(driver, Duration.ofSeconds(6))
                        .until(ExpectedConditions.visibilityOfElementLocated(By.xpath(MODIFY_PRACTICE_SUBMENU)));
                scrollAndClick(sub);
                navigated = true;
            } catch (Exception e) {
                List<WebElement> links = driver.findElements(By.xpath(MODIFY_PRACTICE_SUBMENU));
                if (!links.isEmpty()) {
                    try {
                        jsClick(links.get(0));
                        navigated = true;
                    } catch (Exception ignored) {
                    }
                }
            }
        }
        if (!navigated || !driver.getCurrentUrl().contains("/practice/modify")) {
            String baseUrl = ConfigReader.get("app.url").replaceAll("/+$", "");
            goToUrl(baseUrl + "/practice/modify");
        }

        wait.until(ExpectedConditions.urlContains("/practice/modify"));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("prName")));
        wait.until(d -> {
            String val = d.findElement(By.id("prName")).getDomProperty("value");
            return val != null && !val.trim().isEmpty();
        });
    }

    // ---------- Tab 1 Checks ----------
    public boolean areModifyPracticeTab1ElementsDisplayed() {
        return displayedMethod(pageHeading)
            && displayedMethod(companyProfileTab)
            && displayedMethod(defaultSettingsTab)
            && displayedMethod(prName)
            && displayedMethod(pAddress1)
            && displayedMethod(pCity)
            && displayedMethod(copyAddressBtn)
            && displayedMethod(ptAddress1)
            && displayedMethod(ptCity)
            && displayedMethod(ptPhone)
            && displayedMethod(pgTaxId)
            && displayedMethod(npi)
            && displayedMethod(omFirstName)
            && displayedMethod(omLastName)
            && displayedMethod(pUsername)
            && displayedMethod(pPassword)
            && displayedMethod(nextStepBtn)
            && displayedMethod(resetBtn)
            && displayedMethod(cancelBtn);
    }

    public String getPageHeadingText() {
        return elementGetText(pageHeading).trim();
    }

    public boolean isCompanyProfileTabActive() {
        return "true".equals(companyProfileTab.getDomAttribute("aria-selected"));
    }

    public boolean isDefaultSettingsTabActive() {
        return "true".equals(defaultSettingsTab.getDomAttribute("aria-selected"));
    }

    public void clickDefaultSettingsTab() {
        scrollAndClick(defaultSettingsTab);
        new WebDriverWait(driver, Duration.ofSeconds(10))
            .until(d -> isDefaultSettingsTabActive());
    }

    public void clickCompanyProfileTab() {
        scrollAndClick(companyProfileTab);
        new WebDriverWait(driver, Duration.ofSeconds(10))
            .until(d -> isCompanyProfileTabActive());
    }

    public String getFieldValueById(String id) {
        WebElement el = driver.findElement(By.id(id));
        String val = el.getDomProperty("value");
        return val == null ? "" : val;
    }

    public void enterFieldById(String id, String value) {
        clearAndType(driver.findElement(By.id(id)), value);
    }

    public String getSelectedDropdownValue(String fieldId) {
        WebElement container = driver.findElement(By.xpath("//input[@id='" + fieldId + "']/ancestor::div[contains(@class,'ant-select')]"));
        return getSelectText(container);
    }

    public void selectDropdownById(String fieldId, String optionText) {
        WebElement container = driver.findElement(By.xpath("//input[@id='" + fieldId + "']/ancestor::div[contains(@class,'ant-select')]"));
        selectAntOption(container, optionText);
    }

    public void selectSearchableCountry(String fieldId, String countryName) {
        WebElement container = driver.findElement(By.xpath("//input[@id='" + fieldId + "']/ancestor::div[contains(@class,'ant-select')]"));
        scrollAndClick(container);
        WebElement input = driver.findElement(By.id(fieldId));
        input.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        input.sendKeys(countryName);
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        WebElement option = wait.until(ExpectedConditions.elementToBeClickable(
            By.xpath(String.format(VISIBLE_DROPDOWN_OPTION, countryName))
        ));
        try {
            option.click();
        } catch (ElementClickInterceptedException e) {
            jsClick(option);
        }
        wait.until(ExpectedConditions.textToBePresentInElement(container, countryName));
    }

    public void clickCopyAddressToBilling() {
        scrollAndClick(copyAddressBtn);
    }

    public void clickNextStep() {
        scrollAndClick(nextStepBtn);
    }

    public void clickReset() {
        scrollAndClick(resetBtn);
    }

    public void clickCancel() {
        scrollAndClick(cancelBtn);
    }

    public void clickBack() {
        scrollAndClick(backBtn);
    }

    public void clickPrevious() {
        scrollAndClick(previousBtn);
    }

    public boolean isAdminAccountReadOnly() {
        String ro = pUsername.getDomAttribute("readonly");
        return ro != null && ("true".equalsIgnoreCase(ro) || ro.isEmpty() || "readonly".equalsIgnoreCase(ro));
    }

    public boolean isPasswordReadOnly() {
        String ro = pPassword.getDomAttribute("readonly");
        return ro != null && ("true".equalsIgnoreCase(ro) || ro.isEmpty() || "readonly".equalsIgnoreCase(ro));
    }

    public String getPasswordInputType() {
        return getDomProperty(pPassword, "type");
    }

    public void clickPasswordEyeIcon() {
        scrollAndClick(pPasswordEye);
    }

    public int getFieldMaxLength(String id) {
        String ml = driver.findElement(By.id(id)).getDomAttribute("maxlength");
        if (ml == null || ml.trim().isEmpty()) {
            return -1;
        }
        return Integer.parseInt(ml.trim());
    }

    public boolean isLabelMarkedRequired(String forId) {
        List<WebElement> labels = driver.findElements(By.xpath("//label[@for='" + forId + "']"));
        if (labels.isEmpty()) return false;
        String cls = labels.get(0).getDomAttribute("class");
        return cls != null && cls.contains("ant-form-item-required");
    }

    // ---------- Tab 2 Controls ----------
    public boolean areDefaultSettingsElementsDisplayed() {
        return displayedMethod(defMinStmtAmt)
            && displayedMethod(defDelMinAmt)
            && displayedMethod(defDelMinAge)
            && displayedMethod(defAllowablePct)
            && displayedMethod(defFooterMsg)
            && displayedMethod(previousBtn)
            && displayedMethod(updateProfileBtn);
    }

    public void selectTab2Radio(String radioName, String value) {
        WebElement radio = driver.findElement(By.xpath("//input[@type='radio' and @name='" + radioName + "' and @value='" + value + "']"));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", radio);
        jsClick(radio);
    }

    public boolean isTab2RadioSelected(String radioName, String value) {
        WebElement radio = driver.findElement(By.xpath("//input[@type='radio' and @name='" + radioName + "' and @value='" + value + "']"));
        return selectedMethod(radio);
    }

    public void toggleAuthorizationCheckbox(String labelText) {
        WebElement cb = driver.findElement(By.xpath("//label[contains(normalize-space(),'" + labelText + "')]//input[@type='checkbox']"));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", cb);
        jsClick(cb);
    }

    public boolean isAuthorizationCheckboxChecked(String labelText) {
        WebElement cb = driver.findElement(By.xpath("//label[contains(normalize-space(),'" + labelText + "')]//input[@type='checkbox']"));
        return selectedMethod(cb);
    }

    public String getDelinquentAlertPrefixText() {
        WebElement wrapper = driver.findElement(By.xpath("//input[@id='practiceDefaults_txtDelMinAmt']/ancestor::span[contains(@class,'ant-input-affix-wrapper')] | //input[@id='practiceDefaults_txtDelMinAmt']/parent::*"));
        return wrapper.getText().trim();
    }

    // ---------- Validation & Banner Helpers ----------
    public List<String> getFormValidationMessages() {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(8))
                .until(ExpectedConditions.visibilityOfElementLocated(By.xpath(FORM_ERRORS)));
        } catch (Exception ignored) {
        }
        return collectVisibleErrors();
    }

    public List<String> getFormValidationMessagesOrEmpty() {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(2))
                .until(ExpectedConditions.visibilityOfElementLocated(By.xpath(FORM_ERRORS)));
        } catch (Exception ignored) {
        }
        return collectVisibleErrors();
    }

    private List<String> collectVisibleErrors() {
        Object result = ((JavascriptExecutor) driver).executeScript(
            "return Array.from(document.querySelectorAll('.ant-form-item-explain-error'))" +
            ".filter(function(el){ return el.offsetParent !== null && el.innerText.trim().length > 0; })" +
            ".map(function(el){ return el.innerText.trim(); });"
        );
        List<String> messages = new ArrayList<>();
        if (result instanceof List<?>) {
            for (Object item : (List<?>) result) {
                if (item != null) {
                    messages.add(String.valueOf(item));
                }
            }
        }
        return messages;
    }

    public String getToastMessageText() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        WebElement toast = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(TOAST_MESSAGE)));
        return toast.getText().trim();
    }

    public String getHeaderPracticeBannerText() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        WebElement banner = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(HEADER_PRACTICE_BANNER)));
        return banner.getText().trim();
    }
}
