package com.egypt.page;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.egypt.utills.BaseClass;
import com.egypt.utills.ConfigReader;

public class ModifyPatientDemographicsPage extends BaseClass {

    // ==================== Select Patient Navigation Locators ====================
    private static final By SEARCH_PID_INPUT = By.id("pid");
    private static final By SEARCH_BUTTON = By.xpath("//button[.//span[normalize-space()='Search'] or normalize-space()='Search']");
    private static final By RESULT_ROWS = By.xpath(
            "//div[contains(@class,'ant-table')]//tbody//tr[not(contains(@class,'ant-table-placeholder')) and not(contains(@class,'ant-table-measure-row'))]");
    private static final By DEMO_LINK_FIRST_ROW = By.xpath(
            "//div[contains(@class,'ant-table')]//tbody//a[normalize-space()='Demo.' or normalize-space()='Demo']");

    // ==================== Modify Patient Demographics Header & Actions ====================
    private static final By PAGE_HEADING = By.xpath("//h2[contains(normalize-space(),'Modify Patient Demographics')]");
    private static final By BREADCRUMB = By.xpath("//nav[contains(@class,'ant-breadcrumb')]");
    private static final By BREADCRUMB_PATIENT_SEARCH = By.xpath(
            "//nav[contains(@class,'ant-breadcrumb')]//*[self::a or self::span][normalize-space()='Patient Search']");
    private static final By FORM_ITEMS = By.cssSelector("form .ant-form-item");
    private static final By SAVE_DEMOGRAPHICS_BTN = By.xpath(
            "//form//button[contains(normalize-space(),'Save Demographics')]");
    private static final By CANCEL_BTN = By.xpath(
            "//form//button[normalize-space()='Cancel']");

    // ==================== Text / Masked / Date Inputs ====================
    private static final By FIRST_NAME_INPUT = By.id("firstName");
    private static final By MIDDLE_NAME_INPUT = By.id("middleName");
    private static final By LAST_NAME_INPUT = By.id("lastName");
    private static final By NATIONAL_ID_INPUT = By.id("ssn");
    private static final By DOB_INPUT = By.id("dob");
    private static final By AGE_INPUT = By.id("age");
    private static final By ADDRESS1_INPUT = By.id("address1");
    private static final By ADDRESS2_INPUT = By.id("address2");
    private static final By CITY_INPUT = By.id("city");
    private static final By POSTAL_CODE_INPUT = By.id("zip");
    private static final By MOBILE_INPUT = By.id("cellPhone");
    private static final By DAY_PHONE_INPUT = By.id("dayPhone");
    private static final By EXT_INPUT = By.id("ext");
    private static final By EVE_PHONE_INPUT = By.id("evePhone");
    private static final By FILE_REF_NO_INPUT = By.id("fileRefNo");
    private static final By EMAIL_INPUT = By.id("email");
    private static final By USERNAME_INPUT = By.id("username");
    private static final By PASSWORD_INPUT = By.id("password");
    private static final By PRACTICE_READONLY_INPUT = By.xpath(
            "//label[normalize-space()='Practice']/ancestor::div[contains(@class,'ant-form-item')]//input");
    private static final By SPECIAL_INSTRUCTIONS_TEXTAREA = By.id("specialInstructions");

    // ==================== Checkboxes & Radios ====================
    private static final By ELIGIBLE_CHECKBOX = By.id("eligible");
    private static final By NEED_TO_VERIFY_CHECKBOX = By.id("needToVerify");

    // ==================== Validation & Feedback ====================
    private static final By INLINE_ERRORS = By.cssSelector(".ant-form-item-explain-error");
    private static final By ANT_TOAST_NOTICES = By.cssSelector(".ant-message-notice, .ant-notification-notice");
    private static final By ACTIVE_DROPDOWN_OPTIONS = By.xpath(
            "//div[contains(@class,'ant-select-dropdown') and not(contains(@class,'ant-select-dropdown-hidden'))]//div[contains(@class,'ant-select-item-option')]");

    public ModifyPatientDemographicsPage(WebDriver driver) {
        BaseClass.driver = driver;
        PageFactory.initElements(driver, this);
    }

    // ==================== Navigation ====================

    private void waitForLoginCompleted() {
        explicitWaitDriver(35).until(d -> {
            String url = d.getCurrentUrl().toLowerCase();
            boolean notOnLogin = !url.contains("login") && d.findElements(By.id("loginNm")).isEmpty();
            boolean hasNavOrPage = !d.findElements(By.xpath(
                    "//a[contains(normalize-space(),'Search patient')] | //span[contains(normalize-space(),'Search patient')] | //input[@id='pid']")).isEmpty();
            return notOnLogin && hasNavOrPage;
        });
    }

    public void openFromSelectPatientByPatientId(String patientId) {
        waitForLoginCompleted();
        if (driver.findElements(SEARCH_PID_INPUT).isEmpty()) {
            List<WebElement> searchMenu = driver.findElements(By.xpath(
                    "//a[contains(normalize-space(),'Search patient')] | //span[contains(normalize-space(),'Search patient')]"));
            if (!searchMenu.isEmpty()) {
                jsClick(searchMenu.get(0));
            } else {
                String searchUrl = ConfigReader.get("app.url").replaceAll("/+$", "") + "/patient/search";
                goToUrl(searchUrl);
            }
        }
        waitForPageReady();
        WebElement pidEl = waitForVisibleLocator(SEARCH_PID_INPUT);
        clearField(pidEl);
        elementSendKeys(pidEl, patientId);
        safeClickLocator(SEARCH_BUTTON);
        waitForAntSpinnersToDisappear();
        WebElement demoLink = waitForClickableLocator(DEMO_LINK_FIRST_ROW);
        jsClick(demoLink);
        waitForDemographicsFormLoaded();
    }

    public void openDirectlyByPatientId(String patientId) {
        String url = ConfigReader.get("app.url").replaceAll("/+$", "")
                + "/patient/demographics/modify?pid=" + patientId;
        goToUrl(url);
        waitForPageReady();
        waitForAntSpinnersToDisappear();
    }

    public void waitForDemographicsFormLoaded() {
        waitForPageReady();
        explicitWaitDriver(30).until(d ->
                d.getCurrentUrl().contains("/patient/demographics/modify")
                        && d.findElements(FORM_ITEMS).size() > 20
                        && !d.findElements(SAVE_DEMOGRAPHICS_BTN).isEmpty()
                        && !d.findElements(FIRST_NAME_INPUT).isEmpty());
        waitForAntSpinnersToDisappear();
        waitForSeconds();
    }

    public boolean isModifyDemographicsPageDisplayed() {
        try {
            waitForVisibleLocator(PAGE_HEADING);
            return displayedMethod(driver.findElement(PAGE_HEADING))
                    && getApplnUrl().contains("/patient/demographics/modify");
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isBreadcrumbDisplayed() {
        try {
            WebElement bc = waitForVisibleLocator(BREADCRUMB);
            String txt = elementGetText(bc);
            return txt.contains("Patient Search") && txt.contains("Patient Demographics");
        } catch (Exception e) {
            return false;
        }
    }

    public void clickBreadcrumbPatientSearch() {
        WebElement el = waitForClickableLocator(BREADCRUMB_PATIENT_SEARCH);
        jsClick(el);
        waitForPageReady();
    }

    public boolean isOnSelectPatientPage() {
        try {
            explicitWaitDriver(15).until(ExpectedConditions.urlContains("/patient/search"));
            return getApplnUrl().contains("/patient/search");
        } catch (Exception e) {
            return getApplnUrl().contains("/patient/search");
        }
    }

    public boolean isOnLoginPage() {
        try {
            explicitWaitDriver(10).until(d ->
                    d.getCurrentUrl().toLowerCase().contains("login")
                            || !d.findElements(By.id("loginNm")).isEmpty());
            return getApplnUrl().toLowerCase().contains("login")
                    || !driver.findElements(By.id("loginNm")).isEmpty();
        } catch (Exception e) {
            return false;
        }
    }

    public int getFormItemCount() {
        return driver.findElements(FORM_ITEMS).size();
    }

    // ==================== Field Value Helpers ====================

    private void clearField(WebElement el) {
        scrollElementToCenter(el);
        try {
            el.click();
        } catch (Exception ignored) {
            jsClick(el);
        }
        el.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
    }

    private void clearAndTypeByLocator(By locator, String value) {
        WebElement el = waitForVisibleLocator(locator);
        clearField(el);
        if (value != null && !value.isEmpty()) {
            el.sendKeys(value);
        }
    }

    private String getInputValue(By locator) {
        WebElement el = waitForVisibleLocator(locator);
        String val = getDomProperty(el, "value");
        return val == null ? "" : val;
    }

    public String getFirstName() { return getInputValue(FIRST_NAME_INPUT); }
    public String getMiddleName() { return getInputValue(MIDDLE_NAME_INPUT); }
    public String getLastName() { return getInputValue(LAST_NAME_INPUT); }
    public String getNationalId() { return getInputValue(NATIONAL_ID_INPUT); }
    public String getDob() { return getInputValue(DOB_INPUT); }
    public String getAge() { return getInputValue(AGE_INPUT); }
    public String getAddress1() { return getInputValue(ADDRESS1_INPUT); }
    public String getAddress2() { return getInputValue(ADDRESS2_INPUT); }
    public String getCity() { return getInputValue(CITY_INPUT); }
    public String getPostalCode() { return getInputValue(POSTAL_CODE_INPUT); }
    public String getMobile() { return getInputValue(MOBILE_INPUT); }
    public String getEmail() { return getInputValue(EMAIL_INPUT); }
    public String getUsername() { return getInputValue(USERNAME_INPUT); }
    public String getSpecialInstructions() { return getInputValue(SPECIAL_INSTRUCTIONS_TEXTAREA); }

    public int getFieldMaxLength(By locator) {
        WebElement el = waitForVisibleLocator(locator);
        String max = el.getAttribute("maxlength");
        try {
            return max == null ? -1 : Integer.parseInt(max.trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    public boolean isAgeDisabled() {
        WebElement el = waitForVisibleLocator(AGE_INPUT);
        return !enabledMethod(el) || "true".equalsIgnoreCase(el.getAttribute("disabled"));
    }

    public boolean isPracticeReadOnly() {
        WebElement el = waitForVisibleLocator(PRACTICE_READONLY_INPUT);
        return "true".equalsIgnoreCase(el.getAttribute("readonly"))
                || !enabledMethod(el);
    }

    // ==================== Field Edit Actions ====================

    public void enterFirstName(String value) { clearAndTypeByLocator(FIRST_NAME_INPUT, value); }
    public void enterMiddleName(String value) { clearAndTypeByLocator(MIDDLE_NAME_INPUT, value); }
    public void enterLastName(String value) { clearAndTypeByLocator(LAST_NAME_INPUT, value); }
    public void enterNationalId(String value) { clearAndTypeByLocator(NATIONAL_ID_INPUT, value); }
    public void enterAddress1(String value) { clearAndTypeByLocator(ADDRESS1_INPUT, value); }
    public void enterAddress2(String value) { clearAndTypeByLocator(ADDRESS2_INPUT, value); }
    public void enterCity(String value) { clearAndTypeByLocator(CITY_INPUT, value); }
    public void enterPostalCode(String value) { clearAndTypeByLocator(POSTAL_CODE_INPUT, value); }
    public void enterMobile(String value) { clearAndTypeByLocator(MOBILE_INPUT, value); }
    public void enterEmail(String value) { clearAndTypeByLocator(EMAIL_INPUT, value); }
    public void enterUsername(String value) { clearAndTypeByLocator(USERNAME_INPUT, value); }
    public void enterPassword(String value) { clearAndTypeByLocator(PASSWORD_INPUT, value); }
    public void enterSpecialInstructions(String value) { clearAndTypeByLocator(SPECIAL_INSTRUCTIONS_TEXTAREA, value); }

    public void enterDob(String mmddyyyy) {
        WebElement dobEl = waitForVisibleLocator(DOB_INPUT);
        scrollElementToCenter(dobEl);
        List<WebElement> clearIcons = driver.findElements(By.xpath(
                "//input[@id='dob']/following-sibling::span[contains(@class,'ant-picker-clear')]"));
        if (!clearIcons.isEmpty()) {
            try {
                jsClick(clearIcons.get(0));
            } catch (Exception ignored) {
            }
        }
        clearField(dobEl);
        if (mmddyyyy != null && !mmddyyyy.isEmpty()) {
            dobEl.sendKeys(mmddyyyy);
            waitForSeconds();
            // Click the highlighted/selected calendar cell if popup is open (avoids Keys.ENTER submitting the form)
            List<WebElement> selectedCells = driver.findElements(By.xpath(
                    "//div[contains(@class,'ant-picker-dropdown') and not(contains(@class,'ant-picker-dropdown-hidden'))]//td[contains(@class,'ant-picker-cell-selected')]//div[contains(@class,'ant-picker-cell-inner')]"));
            if (!selectedCells.isEmpty()) {
                jsClick(selectedCells.get(0));
            } else {
                dobEl.sendKeys(Keys.TAB);
            }
        } else {
            dobEl.sendKeys(Keys.TAB);
        }
        waitForSeconds();
    }

    public void clearDob() {
        WebElement dobEl = waitForVisibleLocator(DOB_INPUT);
        scrollElementToCenter(dobEl);
        List<WebElement> clearIcons = driver.findElements(By.xpath(
                "//input[@id='dob']/following-sibling::span[contains(@class,'ant-picker-clear')]"));
        if (!clearIcons.isEmpty()) {
            try {
                jsClick(clearIcons.get(0));
            } catch (Exception ignored) {
            }
        }
        clearField(dobEl);
        dobEl.sendKeys(Keys.TAB);
    }

    // ==================== Ant Design Dropdowns ====================

    public String getAntSelectValue(String inputId) {
        By selItem = By.xpath("//input[@id='" + inputId
                + "']/ancestor::div[contains(@class,'ant-select')]//span[contains(@class,'ant-select-selection-item')]");
        List<WebElement> items = driver.findElements(selItem);
        return items.isEmpty() ? "" : elementGetText(items.get(0)).trim();
    }

    public void selectAntDropdownByText(String inputId, String optionText) {
        By selectBox = By.xpath("//input[@id='" + inputId + "']/ancestor::div[contains(@class,'ant-select')]");
        WebElement box = waitForVisibleLocator(selectBox);
        scrollElementToCenter(box);
        jsClick(box);
        waitForSeconds();

        List<WebElement> options = waitForDropdownOptions(ACTIVE_DROPDOWN_OPTIONS, 10);
        for (WebElement opt : options) {
            if (elementGetText(opt).trim().equalsIgnoreCase(optionText.trim())) {
                jsClick(opt);
                waitForSeconds();
                return;
            }
        }
        // Fallback: partial contains match
        for (WebElement opt : options) {
            if (elementGetText(opt).trim().toLowerCase().contains(optionText.trim().toLowerCase())) {
                jsClick(opt);
                waitForSeconds();
                return;
            }
        }
        // Close dropdown cleanly if option not found
        driver.findElement(By.id(inputId)).sendKeys(Keys.ESCAPE);
    }

    public List<String> getAntDropdownOptionTexts(String inputId) {
        By selectBox = By.xpath("//input[@id='" + inputId + "']/ancestor::div[contains(@class,'ant-select')]");
        WebElement box = waitForVisibleLocator(selectBox);
        scrollElementToCenter(box);
        jsClick(box);
        waitForSeconds();
        List<String> texts = new ArrayList<>();
        List<WebElement> options = driver.findElements(ACTIVE_DROPDOWN_OPTIONS);
        for (WebElement opt : options) {
            String t = elementGetText(opt).trim();
            if (!t.isEmpty()) texts.add(t);
        }
        try {
            driver.findElement(By.id(inputId)).sendKeys(Keys.ESCAPE);
        } catch (Exception ignored) {
        }
        return texts;
    }

    // ==================== Checkboxes & Radios ====================

    private WebElement waitForPresentLocator(By locator) {
        return explicitWaitDriver(15).until(ExpectedConditions.presenceOfElementLocated(locator));
    }

    public boolean isEligibleChecked() {
        return selectedMethod(waitForPresentLocator(ELIGIBLE_CHECKBOX));
    }

    public boolean isNeedToVerifyChecked() {
        return selectedMethod(waitForPresentLocator(NEED_TO_VERIFY_CHECKBOX));
    }

    public void setCheckbox(String id, boolean desiredState) {
        WebElement cb = waitForPresentLocator(By.id(id));
        WebElement label = waitForVisibleLocator(By.xpath("//input[@id='" + id + "']/ancestor::label"));
        scrollElementToCenter(label);
        if (selectedMethod(cb) != desiredState) {
            try {
                elementClick(label);
            } catch (Exception e) {
                jsClick(label);
            }
            waitForSeconds();
        }
    }

    public void selectWhatsAppRadio(String yesOrNo) {
        By rad = By.xpath("//input[@name='whatsAppNo' and @value='" + yesOrNo + "']/ancestor::label");
        WebElement el = waitForVisibleLocator(rad);
        scrollElementToCenter(el);
        jsClick(el);
    }

    public String getSelectedWhatsAppRadio() {
        List<WebElement> checked = driver.findElements(By.xpath("//input[@name='whatsAppNo' and @checked]"));
        if (!checked.isEmpty()) return checked.get(0).getAttribute("value");
        for (WebElement r : driver.findElements(By.name("whatsAppNo"))) {
            if (selectedMethod(r)) return r.getAttribute("value");
        }
        return "";
    }

    public void selectCoverageRadio(String label) {
        By rad = By.xpath("//form//label[contains(@class,'ant-radio-wrapper') and contains(normalize-space(),'" + label + "')]");
        WebElement el = waitForVisibleLocator(rad);
        scrollElementToCenter(el);
        jsClick(el);
        waitForSeconds();
    }

    public boolean isCoverageRadioSelected(String label) {
        By inp = By.xpath("//form//label[contains(@class,'ant-radio-wrapper') and contains(normalize-space(),'" + label + "')]//input[@type='radio']");
        List<WebElement> list = driver.findElements(inp);
        return !list.isEmpty() && selectedMethod(list.get(0));
    }

    // ==================== Buttons & Feedback ====================

    public void clickSaveDemographics() {
        WebElement btn = waitForVisibleLocator(SAVE_DEMOGRAPHICS_BTN);
        scrollElementToCenter(btn);
        jsClick(btn);
        waitForSeconds();
    }

    public void clickSaveDemographicsRapidly(int times) {
        WebElement btn = waitForVisibleLocator(SAVE_DEMOGRAPHICS_BTN);
        scrollElementToCenter(btn);
        for (int i = 0; i < times; i++) {
            try {
                jsClick(btn);
            } catch (Exception ignored) {
                break;
            }
        }
        waitForSeconds();
    }

    public void clickCancel() {
        WebElement btn = waitForVisibleLocator(CANCEL_BTN);
        scrollElementToCenter(btn);
        jsClick(btn);
        waitForPageReady();
    }

    public boolean waitForSaveSuccess() {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(15)).until(d -> {
                if (d.getCurrentUrl().contains("/patient/search")) return true;
                for (WebElement n : d.findElements(ANT_TOAST_NOTICES)) {
                    String txt = n.getText().toLowerCase();
                    if (txt.contains("success") || txt.contains("updated")) return true;
                }
                return false;
            });
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public List<String> getInlineValidationErrors() {
        List<String> errs = new ArrayList<>();
        for (WebElement el : driver.findElements(INLINE_ERRORS)) {
            if (displayedMethod(el)) {
                String t = elementGetText(el).trim();
                if (!t.isEmpty()) errs.add(t);
            }
        }
        return errs;
    }

    public String getVisibleToastText() {
        StringBuilder sb = new StringBuilder();
        for (WebElement el : driver.findElements(ANT_TOAST_NOTICES)) {
            String t = elementGetText(el).trim();
            if (!t.isEmpty()) {
                if (sb.length() > 0) sb.append(" | ");
                sb.append(t);
            }
        }
        return sb.toString();
    }

    public boolean hasAnyValidationOrErrorToast() {
        if (!getInlineValidationErrors().isEmpty()) return true;
        String toast = getVisibleToastText().toLowerCase();
        return toast.contains("error") || toast.contains("invalid")
                || toast.contains("duplicate") || toast.contains("already")
                || toast.contains("exist") || toast.contains("required")
                || toast.contains("failed");
    }

    public void clearSessionAndNavigateDirectly(String patientId) {
        driver.manage().deleteAllCookies();
        ((JavascriptExecutor) driver).executeScript(
                "window.localStorage.clear(); window.sessionStorage.clear();");
        openDirectlyByPatientId(patientId);
    }

    public String getPatientSearchRowText(String patientId) {
        waitForLoginCompleted();
        if (driver.findElements(SEARCH_PID_INPUT).isEmpty()) {
            String searchUrl = ConfigReader.get("app.url").replaceAll("/+$", "") + "/patient/search";
            goToUrl(searchUrl);
        }
        waitForPageReady();
        WebElement pidEl = waitForVisibleLocator(SEARCH_PID_INPUT);
        clearField(pidEl);
        elementSendKeys(pidEl, patientId);
        safeClickLocator(SEARCH_BUTTON);
        waitForAntSpinnersToDisappear();
        waitForVisibleLocator(RESULT_ROWS);
        List<WebElement> rows = driver.findElements(RESULT_ROWS);
        return rows.isEmpty() ? "" : elementGetText(rows.get(0));
    }

    public boolean isAlertPresent() {
        try {
            driver.switchTo().alert();
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
