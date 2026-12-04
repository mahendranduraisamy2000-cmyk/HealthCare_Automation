package com.egypt.page;

import java.time.Duration;
import java.util.List;
import java.util.Map;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.egypt.utills.BaseClass;

public class ModifyPracticeProfilePage extends BaseClass {

    // Tabs / Wizard Steps
    private static final String COMPANY_PROFILE_TAB =
            "//*[(@role='tab' or contains(@class,'ant-steps-item') or self::button or self::a or self::span)][contains(normalize-space(),'Company Profile')]";
    private static final String MANAGEMENT_PROFILE_TAB =
            "//*[(@role='tab' or contains(@class,'ant-steps-item') or self::button or self::a or self::span)][contains(normalize-space(),'Management Profile')]";
    private static final String ACTIVE_STEP_TITLE =
            "//div[contains(@class,'ant-steps-item-active')]//div[@class='ant-steps-item-title'] | //*[@role='tab' and @aria-selected='true']";

    // Company Profile Identification Fields
    private static final String PRACTICE_LEGAL_NAME =
            "//input[@id='prName' or @id='practiceLegalName' or @id='legalName' or @name='practiceLegalName' or preceding::label[contains(normalize-space(),'Practice Legal Name')][1]]";
    private static final String NETWORK_TYPE_DDN =
            "//label[contains(normalize-space(),'Network Type')]/ancestor::div[contains(@class,'ant-form-item')][1]//div[contains(@class,'ant-select')][1] | //label[contains(normalize-space(),'Network Type')]/following::*[self::select or self::input or contains(@class,'ant-select')][1]";
    private static final String CLASSIFICATION_DDN =
            "//label[contains(normalize-space(),'Classification')]/ancestor::div[contains(@class,'ant-form-item')][1]//div[contains(@class,'ant-select')][1] | //label[contains(normalize-space(),'Classification')]/following::*[self::select or contains(@class,'ant-select')][1]";
    private static final String CLASSIFICATION_CLEAR_ICON =
            "//label[contains(normalize-space(),'Classification')]/ancestor::div[contains(@class,'ant-form-item')][1]//span[contains(@class,'ant-select-clear')]";

    // Headquarters Address Fields
    private static final String HQ_ADDRESS_SECTION =
            "//*[contains(normalize-space(),'Headquarters Address') or contains(normalize-space(),'HQ Address')]";
    private static final String HQ_ADDRESS =
            "//input[@id='hqAddress' or @id='hqAddress1' or @id='prAddress1' or @id='address1' or @name='hqAddress' or (preceding::*[contains(normalize-space(),'Headquarters Address')][1] and (contains(@placeholder,'Address') or contains(@id,'Address')))]";
    private static final String HQ_CITY =
            "//input[@id='hqCity' or @id='prCity' or @id='city' or @name='hqCity']";
    private static final String HQ_COUNTRY_DDN =
            "//input[@id='hqCountry' or @id='prCountry' or @id='country']/ancestor::div[contains(@class,'ant-select')][1] | //label[contains(normalize-space(),'Country')]/ancestor::div[contains(@class,'ant-form-item')][1]//div[contains(@class,'ant-select')][1] | //input[@id='hqCountry' or @id='prCountry' or @id='country']";
    private static final String HQ_COUNTRY_INPUT =
            "//input[@id='hqCountry' or @id='prCountry' or @id='country'] | //label[contains(normalize-space(),'Country')]/ancestor::div[contains(@class,'ant-form-item')][1]//input";
    private static final String HQ_ZIP_CODE =
            "//input[@id='hqZip' or @id='hqPostalCode' or @id='prZip' or @id='zipCode' or @name='hqZip']";

    // Billing Address Fields
    private static final String BILLING_ADDRESS_SECTION =
            "//*[contains(normalize-space(),'Billing Address')]";
    private static final String COPY_ADDRESS_TO_BILLING_BTN =
            "//button[contains(normalize-space(),'Copy Address') or contains(normalize-space(),'Copy to Billing') or .//span[contains(normalize-space(),'Copy')]] | //label[contains(normalize-space(),'Same as Headquarters') or contains(normalize-space(),'Copy Address')]";
    private static final String BILLING_ADDRESS =
            "//input[@id='billingAddress' or @id='billingAddress1' or @id='bAddress1' or @name='billingAddress']";
    private static final String BILLING_CITY =
            "//input[@id='billingCity' or @id='bCity' or @name='billingCity']";
    private static final String BILLING_ZIP_CODE =
            "//input[@id='billingZip' or @id='billingPostalCode' or @id='bZip' or @name='billingZip']";

    // Contact, Discount & Footer Fields
    private static final String PHONE_NUMBER =
            "//input[@id='prTelephone1' or @id='phone' or @id='phoneNumber' or @id='oTelephone1' or @name='phone' or preceding::label[contains(normalize-space(),'Phone')][1]]";
    private static final String EMAIL_ADDRESS =
            "//input[@id='prEmail' or @id='email' or @id='emailAddress' or @id='oEmail' or @name='email' or preceding::label[contains(normalize-space(),'Email')][1]]";
    private static final String LOCAL_MEDICINE_DISCOUNT =
            "//input[@id='localDrugDiscount' or @id='localMedicineDiscount' or @name='localDrugDiscount' or preceding::label[contains(normalize-space(),'Local Medicine Discount')][1]]";
    private static final String FOOTER_MESSAGE =
            "//textarea[@id='footerMessage' or @id='prFooter' or @name='footerMessage' or preceding::label[contains(normalize-space(),'Footer Message')][1]] | //input[@id='footerMessage' or @id='prFooter' or @name='footerMessage' or preceding::label[contains(normalize-space(),'Footer Message')][1]]";

    // Management Profile Mandatory Fields
    private static final String MGMT_PREFIX_DDN =
            "//label[contains(normalize-space(),'Prefix')]/ancestor::div[contains(@class,'ant-form-item')][1]//div[contains(@class,'ant-select')][1] | //input[@id='prefix' or @id='mgmtPrefix' or @name='prefix']";
    private static final String MGMT_PREFIX_CLEAR =
            "//label[contains(normalize-space(),'Prefix')]/ancestor::div[contains(@class,'ant-form-item')][1]//span[contains(@class,'ant-select-clear')]";
    private static final String MGMT_FIRST_NAME =
            "//input[@id='cFirstName' or @id='mgmtFirstName' or @id='firstName' or @name='firstName' or preceding::label[contains(normalize-space(),'First Name')][1]]";
    private static final String MGMT_LAST_NAME =
            "//input[@id='cLastName' or @id='mgmtLastName' or @id='lastName' or @name='lastName' or preceding::label[contains(normalize-space(),'Last Name')][1]]";
    private static final String MGMT_MOBILE_NO =
            "//input[@id='mobileNo' or @id='cMobile' or @id='mobile' or @name='mobileNo' or preceding::label[contains(normalize-space(),'Mobile')][1]]";
    private static final String MGMT_NATIONAL_ID =
            "//input[@id='nationalId' or @id='ssn' or @id='cNationalId' or @name='nationalId' or preceding::label[contains(normalize-space(),'National ID')][1]]";

    // Action Buttons & Navigation
    private static final String NEXT_STEP_BTN =
            "//button[contains(normalize-space(),'Next Step') or normalize-space()='Next' or normalize-space()='Continue' or .//span[contains(normalize-space(),'Next Step') or normalize-space()='Next']]";
    private static final String UPDATE_PROFILE_BTN =
            "//button[contains(normalize-space(),'Update Profile') or normalize-space()='Update' or normalize-space()='Save' or .//span[contains(normalize-space(),'Update Profile')]]";
    private static final String BACK_TO_SEARCH_BTN =
            "//button[contains(normalize-space(),'Back to Search') or contains(normalize-space(),'Back') or contains(normalize-space(),'Cancel') or .//span[contains(normalize-space(),'Back')]]";

    // Validation & Success Messages
    private static final String VALIDATION_ERRORS =
            "//div[contains(@class,'ant-form-item-explain-error')][normalize-space()!=''] | //*[contains(@class,'error') or contains(@class,'invalid') or @role='alert'][normalize-space()!='']";
    private static final String SUCCESS_MESSAGE =
            "//*[contains(@class,'ant-message-success') or contains(@class,'ant-notification-notice-success') or contains(@class,'alert-success') or contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'updated successfully') or contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'successfully')]";

    private WebDriver driver;
    private boolean classificationClearSupported = true;

    public ModifyPracticeProfilePage(WebDriver driver) {
        if (driver == null) {
            throw new IllegalArgumentException(
                    "WebDriver is NULL. Initialize driver before creating ModifyPracticeProfilePage.");
        }
        this.driver = driver;
        PageFactory.initElements(driver, this);
    }

    @FindBy(xpath = COMPANY_PROFILE_TAB)
    private WebElement companyProfileTab;

    @FindBy(xpath = MANAGEMENT_PROFILE_TAB)
    private WebElement managementProfileTab;

    @FindBy(xpath = PRACTICE_LEGAL_NAME)
    private WebElement practiceLegalNameInput;

    @FindBy(xpath = NETWORK_TYPE_DDN)
    private WebElement networkTypeField;

    @FindBy(xpath = CLASSIFICATION_DDN)
    private WebElement classificationDropdown;

    @FindBy(xpath = HQ_ADDRESS)
    private WebElement hqAddressInput;

    @FindBy(xpath = HQ_CITY)
    private WebElement hqCityInput;

    @FindBy(xpath = HQ_COUNTRY_DDN)
    private WebElement hqCountryField;

    @FindBy(xpath = HQ_COUNTRY_INPUT)
    private WebElement hqCountryInput;

    @FindBy(xpath = HQ_ZIP_CODE)
    private WebElement hqZipCodeInput;

    @FindBy(xpath = COPY_ADDRESS_TO_BILLING_BTN)
    private WebElement copyAddressToBillingBtn;

    @FindBy(xpath = BILLING_ADDRESS)
    private WebElement billingAddressInput;

    @FindBy(xpath = BILLING_CITY)
    private WebElement billingCityInput;

    @FindBy(xpath = BILLING_ZIP_CODE)
    private WebElement billingZipCodeInput;

    @FindBy(xpath = PHONE_NUMBER)
    private WebElement phoneNumberInput;

    @FindBy(xpath = EMAIL_ADDRESS)
    private WebElement emailAddressInput;

    @FindBy(xpath = LOCAL_MEDICINE_DISCOUNT)
    private WebElement localMedicineDiscountInput;

    @FindBy(xpath = FOOTER_MESSAGE)
    private WebElement footerMessageInput;

    @FindBy(xpath = MGMT_PREFIX_DDN)
    private WebElement mgmtPrefixField;

    @FindBy(xpath = MGMT_FIRST_NAME)
    private WebElement mgmtFirstNameInput;

    @FindBy(xpath = MGMT_LAST_NAME)
    private WebElement mgmtLastNameInput;

    @FindBy(xpath = MGMT_MOBILE_NO)
    private WebElement mgmtMobileNoInput;

    @FindBy(xpath = MGMT_NATIONAL_ID)
    private WebElement mgmtNationalIdInput;

    @FindBy(xpath = NEXT_STEP_BTN)
    private WebElement nextStepBtn;

    @FindBy(xpath = UPDATE_PROFILE_BTN)
    private WebElement updateProfileBtn;

    @FindBy(xpath = BACK_TO_SEARCH_BTN)
    private WebElement backToSearchBtn;

    // -------------------------------------------------------------------------
    // Tab & Wizard Navigation
    // -------------------------------------------------------------------------

    public void openCompanyProfileTab() {
        if (isElementVisible(COMPANY_PROFILE_TAB)) {
            clickableOfElementWait(10, companyProfileTab);
            elementClick(companyProfileTab);
        }
        webdriverWait(15, practiceLegalNameInput);
    }

    public void openManagementProfileTab() {
        clickableOfElementWait(15, managementProfileTab);
        elementClick(managementProfileTab);
        waitForSeconds();
    }

    public String getActiveStepTitle() {
        List<WebElement> active = driver.findElements(By.xpath(ACTIVE_STEP_TITLE));
        for (WebElement el : active) {
            if (displayedMethod(el)) {
                return el.getText().trim();
            }
        }
        return "";
    }

    public void clickNextStep() {
        scrollDownAndScrollUp(false, nextStepBtn);
        clickableOfElementWait(10, nextStepBtn);
        elementClick(nextStepBtn);
        waitForSeconds();
    }

    public void clickUpdateProfile() {
        scrollDownAndScrollUp(false, updateProfileBtn);
        clickableOfElementWait(10, updateProfileBtn);
        elementClick(updateProfileBtn);
        waitForSeconds();
    }

    public void navigateBackToPracticeSearch() {
        if (isElementVisible(BACK_TO_SEARCH_BTN)) {
            clickableOfElementWait(10, backToSearchBtn);
            elementClick(backToSearchBtn);
            waitForSeconds();
        } else {
            new SearchPracticePage(driver).navigateToSearchModifyPractice();
        }
    }

    // -------------------------------------------------------------------------
    // MP015 - MP017: Company Profile Identification
    // -------------------------------------------------------------------------

    public boolean isPracticeLegalNameDisplayed() {
        webdriverWait(10, practiceLegalNameInput);
        return displayedMethod(practiceLegalNameInput);
    }

    public boolean isNetworkTypeDisplayed() {
        webdriverWait(10, networkTypeField);
        return displayedMethod(networkTypeField);
    }

    public boolean isClassificationDisplayed() {
        webdriverWait(10, classificationDropdown);
        return displayedMethod(classificationDropdown);
    }

    public boolean areSavedIdentificationDetailsLoaded() {
        return !safeGetValue(practiceLegalNameInput).isEmpty();
    }

    public void clearPracticeLegalName() {
        clearField(practiceLegalNameInput);
    }

    public void clearClassificationIfSupported() {
        classificationClearSupported = false;
        List<WebElement> clearIcons = driver.findElements(By.xpath(CLASSIFICATION_CLEAR_ICON));
        if (!clearIcons.isEmpty()) {
            try {
                jsClick(clearIcons.get(0));
                classificationClearSupported = true;
                return;
            } catch (Exception ignored) {
                // Fall through
            }
        }
        if ("select".equalsIgnoreCase(classificationDropdown.getTagName())) {
            try {
                selectByIndex(classificationDropdown, 0);
                classificationClearSupported = true;
            } catch (Exception ignored) {
                // Clearing not supported
            }
        }
    }

    public boolean isClassificationClearSupported() {
        return classificationClearSupported;
    }

    // -------------------------------------------------------------------------
    // MP018 - MP019: Headquarters & Billing Address
    // -------------------------------------------------------------------------

    public boolean isHeadquartersAddressDisplayed() {
        return isElementVisible(HQ_ADDRESS_SECTION) || displayedMethod(hqAddressInput);
    }

    public boolean isBillingAddressDisplayed() {
        return isElementVisible(BILLING_ADDRESS_SECTION) || displayedMethod(billingAddressInput);
    }

    public boolean areAddressFieldsAssociatedCorrectly() {
        return displayedMethod(hqAddressInput)
                && displayedMethod(hqCityInput)
                && displayedMethod(hqZipCodeInput)
                && displayedMethod(billingAddressInput)
                && displayedMethod(billingCityInput)
                && displayedMethod(billingZipCodeInput);
    }

    public void enterHeadquartersAddressDetails(Map<String, String> details) {
        if (details == null || details.isEmpty()) {
            return;
        }
        if (details.containsKey("address")) {
            clearAndType(hqAddressInput, details.get("address"));
        }
        if (details.containsKey("city")) {
            clearAndType(hqCityInput, details.get("city"));
        }
        if (details.containsKey("country")) {
            selectOrTypeCountry(details.get("country"));
        }
        if (details.containsKey("zipCode")) {
            clearAndType(hqZipCodeInput, details.get("zipCode"));
        }
    }

    public void clickCopyAddressToBilling() {
        scrollDownAndScrollUp(false, copyAddressToBillingBtn);
        clickableOfElementWait(10, copyAddressToBillingBtn);
        elementClick(copyAddressToBillingBtn);
        waitForSeconds();
    }

    public String getBillingAddressValue() {
        return safeGetValue(billingAddressInput);
    }

    public String getBillingCityValue() {
        return safeGetValue(billingCityInput);
    }

    public String getBillingPostalCodeValue() {
        return safeGetValue(billingZipCodeInput);
    }

    // -------------------------------------------------------------------------
    // MP022 - MP026: Phone, Email & Discount
    // -------------------------------------------------------------------------

    public void enterPhoneNumber(String phone) {
        clearAndType(phoneNumberInput, phone);
    }

    public String getPhoneNumberValue() {
        return safeGetValue(phoneNumberInput);
    }

    public void enterEmailAddress(String email) {
        clearAndType(emailAddressInput, email);
    }

    public void enterLocalMedicineDiscount(String discount) {
        clearAndType(localMedicineDiscountInput, discount);
    }

    public String getLocalMedicineDiscountValue() {
        return safeGetValue(localMedicineDiscountInput);
    }

    public boolean isPhoneValidated(String attemptedPhone) {
        String currentVal = getPhoneNumberValue();
        boolean rejectedOrModified = attemptedPhone != null && !attemptedPhone.trim().equals(currentVal);
        boolean isValidDigits = attemptedPhone != null && attemptedPhone.trim().matches("\\d{10,11}");
        if (isValidDigits) {
            return currentVal.replaceAll("\\D", "").length() >= 10 && !hasFieldError("Phone");
        }
        return rejectedOrModified || isValidationErrorDisplayed();
    }

    public boolean isNegativeDiscountRejected() {
        String currentVal = getLocalMedicineDiscountValue();
        return !currentVal.startsWith("-") || isValidationErrorDisplayed();
    }

    public boolean isDiscountValidatedForMax(String discount) {
        String currentVal = getLocalMedicineDiscountValue();
        int numeric = 0;
        try {
            numeric = Integer.parseInt(discount.trim());
        } catch (NumberFormatException ignored) {
            return isValidationErrorDisplayed();
        }
        if (numeric <= 100) {
            return !hasFieldError("Discount");
        }
        boolean clampedOrRejected = !currentVal.equals(discount.trim());
        return clampedOrRejected || isValidationErrorDisplayed();
    }

    // -------------------------------------------------------------------------
    // MP030: Management Profile Mandatory Fields
    // -------------------------------------------------------------------------

    public void clearManagementMandatoryField(String fieldName) {
        switch (fieldName.trim().toLowerCase()) {
            case "prefix":
                List<WebElement> clearIcons = driver.findElements(By.xpath(MGMT_PREFIX_CLEAR));
                if (!clearIcons.isEmpty()) {
                    jsClick(clearIcons.get(0));
                } else if ("input".equalsIgnoreCase(mgmtPrefixField.getTagName())) {
                    clearField(mgmtPrefixField);
                } else if ("select".equalsIgnoreCase(mgmtPrefixField.getTagName())) {
                    selectByIndex(mgmtPrefixField, 0);
                }
                break;
            case "first name":
                clearField(mgmtFirstNameInput);
                break;
            case "last name":
                clearField(mgmtLastNameInput);
                break;
            case "mobile no":
                clearField(mgmtMobileNoInput);
                break;
            case "national id":
                clearField(mgmtNationalIdInput);
                break;
            default:
                throw new IllegalArgumentException("Unsupported Management Profile field: " + fieldName);
        }
    }

    // -------------------------------------------------------------------------
    // MP047 - MP048: Footer Message & Update Confirmation
    // -------------------------------------------------------------------------

    public void updateFooterMessage(String message) {
        scrollDownAndScrollUp(false, footerMessageInput);
        clearAndType(footerMessageInput, message);
    }

    public String getFooterMessageValue() {
        scrollDownAndScrollUp(false, footerMessageInput);
        return safeGetValue(footerMessageInput);
    }

    public boolean isSuccessConfirmationDisplayed() {
        return isElementVisible(SUCCESS_MESSAGE);
    }

    // -------------------------------------------------------------------------
    // Validation Checks
    // -------------------------------------------------------------------------

    public boolean isValidationErrorDisplayed() {
        return isElementVisible(VALIDATION_ERRORS);
    }

    public boolean hasFieldError(String labelKeyword) {
        String fieldErrorXpath =
                "//label[contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'"
                + labelKeyword.trim().toLowerCase()
                + "')]/ancestor::div[contains(@class,'ant-form-item')][1]//div[contains(@class,'ant-form-item-explain-error')][normalize-space()!='']";
        return isElementVisible(fieldErrorXpath);
    }

    // -------------------------------------------------------------------------
    // Internal Helpers (built on BaseClass methods)
    // -------------------------------------------------------------------------

    private void clearField(WebElement element) {
        webdriverWait(10, element);
        clear(element);
        element.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
    }

    private void clearAndType(WebElement element, String value) {
        clearField(element);
        if (value != null && !value.isEmpty()) {
            elementSendKeys(element, value);
        }
    }

    private String safeGetValue(WebElement element) {
        String val = getDomProperty(element);
        return val == null ? "" : val.trim();
    }

    private void selectOrTypeCountry(String country) {
        webdriverWait(10, hqCountryField);
        String tag = hqCountryField.getTagName();
        if ("input".equalsIgnoreCase(tag)) {
            clearAndType(hqCountryField, country);
            return;
        }
        if ("select".equalsIgnoreCase(tag)) {
            selectByVisiableText(hqCountryField, country);
            return;
        }
        clickableOfElementWait(10, hqCountryField);
        elementClick(hqCountryField);
        String optionXpath =
                "//div[contains(@class,'ant-select-dropdown') and not(contains(@class,'ant-select-dropdown-hidden'))]"
                + "//div[contains(@class,'ant-select-item-option-content') and "
                + "translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz')='"
                + country.trim().toLowerCase().replace("'", "") + "']";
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
            sendKeysAndEnter(hqCountryInput, country);
        }
    }

    private boolean isElementVisible(String xpath) {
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
