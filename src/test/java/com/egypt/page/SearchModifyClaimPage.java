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

/**
 * Page Object Model for Search Claim (/claims/search-10) and
 * Modify Claim Details (ICD10) (/claims/modify-10?claimId=...).
 * Uses existing BaseClass methods without modifying BaseClass.
 */
public class SearchModifyClaimPage extends BaseClass {

    // ==================== Navigation ====================
    private static final By SEARCH_MODIFY_MENU = By.xpath(
            "//span[contains(@class,'sidebar-label') and contains(normalize-space(),'Search/Modify')]");
    private static final By SEARCH_CLAIM_SUBMENU = By.xpath(
            "//a[contains(@href,'/claims/search-10')]");

    // ==================== Search Claim Page (/claims/search-10) ====================
    private static final By SEARCH_CLAIM_HEADING = By.xpath(
            "//h2[contains(normalize-space(),'Search Claim')]");
    private static final By CLAIM_ID_INPUT = By.id("claimid");
    private static final By FIRST_NAME_INPUT = By.id("pfnm");
    private static final By LAST_NAME_INPUT = By.id("plnm");
    private static final By FROM_DATE_INPUT = By.id("startDate");
    private static final By TO_DATE_INPUT = By.id("endDate");
    private static final By SEARCH_SUBMIT_BTN = By.xpath(
            "//button[@type='submit' and contains(normalize-space(),'Submit')]");
    private static final By SEARCH_CLEAR_BTN = By.xpath(
            "//button[@type='button' and contains(normalize-space(),'Clear')]");
    private static final By TABLE_FILTER_INPUT = By.xpath(
            "//input[contains(@placeholder,'Filter table')]");
    private static final By TABLE_HEADERS = By.xpath(
            "//div[contains(@class,'ant-table')]//thead//th");
    private static final By DATA_ROWS = By.xpath(
            "//div[contains(@class,'ant-table')]//tbody//tr[not(contains(@class,'ant-table-placeholder')) and not(contains(@class,'ant-table-measure-row'))]");
    private static final By CLAIM_LINKS = By.xpath(
            "//div[contains(@class,'ant-table')]//tbody//tr[not(contains(@class,'ant-table-placeholder')) and not(contains(@class,'ant-table-measure-row'))]//a");
    private static final By EMPTY_STATE = By.cssSelector(
            ".ant-empty, .ant-table-placeholder");

    // ==================== Modify Claim Details (ICD10) (/claims/modify-10) ====================
    private static final By MODIFY_CLAIM_HEADING = By.xpath(
            "//h2[contains(normalize-space(),'Modify Claim Details (ICD10)')]");
    private static final By BACK_TO_SEARCH_BTN = By.xpath(
            "//button[contains(normalize-space(),'Back to Search')]");
    private static final By PATIENT_ID_INPUT = By.xpath(
            "//input[@placeholder='Patient ID']");
    private static final By SEARCH_PATIENT_BTN = By.xpath(
            "//button[contains(normalize-space(),'Search Patient')]");
    private static final By PATIENT_NAME_INPUT = By.xpath(
            "//input[@placeholder='Patient Name']");
    private static final By PRIMARY_INS_INPUT = By.xpath(
            "//input[@placeholder='Primary Insurance']");
    private static final By SECONDARY_INS_INPUT = By.xpath(
            "//input[@placeholder='Secondary Insurance']");
    private static final By COUNTRY_CODE_INPUT = By.xpath(
            "//label[normalize-space()='Country Code']/ancestor::div[contains(@class,'ant-form-item')]//input");
    private static final By FILE_REF_NO_INPUT = By.id("fileRefNo");
    private static final By ADMIT_DATE_INPUT = By.xpath(
            "//label[normalize-space()='Admit Date']/ancestor::div[contains(@class,'ant-form-item')]//input");
    private static final By DISCHARGE_DATE_INPUT = By.xpath(
            "//label[normalize-space()='Discharge Date']/ancestor::div[contains(@class,'ant-form-item')]//input");

    // Physician & Location Dropdowns
    private static final By REND_PHYSICIAN_SELECT = By.xpath(
            "//input[@id='doid']/ancestor::div[contains(@class,'ant-select')][1]");
    private static final By LOCATION_SELECT = By.xpath(
            "//input[@id='locid']/ancestor::div[contains(@class,'ant-select')][1]");
    private static final By PROD_PHYSICIAN_SELECT = By.xpath(
            "//input[@id='prdoid']/ancestor::div[contains(@class,'ant-select')][1]");
    private static final By REF_PHYSICIAN_SELECT = By.xpath(
            "//input[@id='refdoid']/ancestor::div[contains(@class,'ant-select')][1]");
    private static final By ORD_PHYSICIAN_SELECT = By.xpath(
            "//input[@id='orddoid']/ancestor::div[contains(@class,'ant-select')][1]");
    private static final By SUP_PHYSICIAN_SELECT = By.xpath(
            "//input[@id='supdoid']/ancestor::div[contains(@class,'ant-select')][1]");

    // Service Details Toolbar & Footer Buttons
    private static final By ADD_INFO_BTN = By.xpath(
            "//button[contains(normalize-space(),'Add.Info')]");
    private static final By ATTACH_BTN = By.xpath(
            "//button[contains(normalize-space(),'Attach')]");
    private static final By MODIFY_SUBMIT_BTNS = By.xpath(
            "//button[@type='button' and contains(normalize-space(),'Submit')]");
    private static final By MODIFY_CLEAR_BTNS = By.xpath(
            "//button[@type='button' and contains(normalize-space(),'Clear')]");
    private static final By MODIFY_CANCEL_BTNS = By.xpath(
            "//button[@type='button' and contains(normalize-space(),'Cancel')]");

    // Diagnosis Details (ICD10 Codes 1 - 40)
    private static final By ADD_DIAGNOSIS_ROW_BTN = By.xpath(
            "//button[contains(normalize-space(),'Add Diagnosis Row')]");
    private static final By DIAGNOSIS_INPUTS = By.xpath(
            "//input[contains(@placeholder,'ICD')]");
    private static final By DIAGNOSIS_ICD_BTNS = By.xpath(
            "//button[normalize-space()='ICD']");

    // Service Lines Table & Claim Charges
    private static final By ADD_LINE_ITEM_BTN = By.xpath(
            "//button[contains(normalize-space(),'Add Line Item')]");
    private static final By CLAIM_TOTAL_CHARGES_INPUT = By.xpath(
            "//*[contains(normalize-space(),'Claim Charges')]/following::input[@readonly][1]");

    // Modals, Validation & Toast Feedback
    private static final By VISIBLE_MODAL = By.xpath(
            "//div[contains(@class,'ant-modal-wrap') and not(contains(@style,'display: none'))]//div[contains(@class,'ant-modal-content')]");
    private static final By VISIBLE_MODAL_CLOSE = By.xpath(
            "//div[contains(@class,'ant-modal-wrap') and not(contains(@style,'display: none'))]//button[contains(@class,'ant-modal-close')]");
    private static final By INLINE_ERRORS = By.cssSelector(".ant-form-item-explain-error");
    private static final By ANT_TOASTS = By.cssSelector(".ant-message-notice, .ant-notification-notice");
    private static final By ACTIVE_DROPDOWN_OPTIONS = By.xpath(
            "//div[contains(@class,'ant-select-dropdown') and not(contains(@class,'ant-select-dropdown-hidden'))]//div[contains(@class,'ant-select-item-option')]");

    public SearchModifyClaimPage(WebDriver driver) {
        if (driver == null) {
            throw new IllegalArgumentException(
                    "WebDriver is NULL. Initialize driver before creating SearchModifyClaimPage.");
        }
        BaseClass.driver = driver;
        PageFactory.initElements(driver, this);
    }

    // ==================== Private Helpers ====================

    private WebDriverWait waitSec(int seconds) {
        return new WebDriverWait(driver, Duration.ofSeconds(seconds));
    }

    private void waitForSpinnersGone() {
        try {
            waitSec(12).until(d -> d.findElements(By.cssSelector(".ant-spin-spinning")).isEmpty());
        } catch (Exception ignored) {
        }
    }

    private void scrollToCenter(WebElement el) {
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({behavior:'instant', block:'center', inline:'nearest'});", el);
    }

    private void safeClick(WebElement el) {
        scrollToCenter(el);
        try {
            el.click();
        } catch (Exception e) {
            jsClick(el);
        }
    }

    private void clearAndType(WebElement el, String value) {
        scrollToCenter(el);
        safeClick(el);
        el.sendKeys(Keys.chord(Keys.CONTROL, "a"));
        el.sendKeys(Keys.BACK_SPACE);
        if (value != null && !value.isEmpty()) {
            elementSendKeys(el, value);
        }
    }

    private void setDateInput(WebElement el, String dateValue) {
        scrollToCenter(el);
        safeClick(el);
        el.sendKeys(Keys.chord(Keys.CONTROL, "a"));
        el.sendKeys(Keys.BACK_SPACE);
        if (dateValue != null && !dateValue.isEmpty()) {
            elementSendKeys(el, dateValue);
            el.sendKeys(Keys.ENTER);
        }
        el.sendKeys(Keys.TAB);
    }

    private void waitForLoginCompleted() {
        waitSec(35).until(d -> {
            String url = d.getCurrentUrl().toLowerCase();
            return !url.contains("login")
                    && d.findElements(By.id("loginNm")).isEmpty()
                    && !d.findElements(By.xpath("//span[contains(@class,'sidebar-label')]")).isEmpty();
        });
    }

    // ==================== Navigation Methods ====================

    public void navigateToSearchClaimPage() {
        waitForLoginCompleted();
        List<WebElement> link = driver.findElements(SEARCH_CLAIM_SUBMENU);
        if (!link.isEmpty()) {
            jsClick(link.get(0));
        } else {
            List<WebElement> sm = driver.findElements(SEARCH_MODIFY_MENU);
            if (!sm.isEmpty()) {
                jsClick(sm.get(0));
                waitForSeconds();
            }
            String url = ConfigReader.get("app.url").replaceAll("/+$", "") + "/claims/search-10";
            goToUrl(url);
        }
        waitForSearchClaimPageLoaded();
    }

    public void waitForSearchClaimPageLoaded() {
        waitForPageReady();
        waitSec(25).until(ExpectedConditions.visibilityOfElementLocated(SEARCH_CLAIM_HEADING));
        waitSec(20).until(ExpectedConditions.visibilityOfElementLocated(CLAIM_ID_INPUT));
        waitForSpinnersGone();
        waitForSeconds();
    }

    public void openClaimFromSearchResults(String claimId) {
        if (!getApplnUrl().contains("/claims/search-10")) {
            navigateToSearchClaimPage();
        }
        enterSearchClaimId(claimId);
        clickSearchSubmit();
        By linkBy = By.xpath("//div[contains(@class,'ant-table')]//tbody//a[normalize-space()='" + claimId + "']");
        List<WebElement> exact = driver.findElements(linkBy);
        if (!exact.isEmpty()) {
            safeClick(exact.get(0));
        } else {
            WebElement first = waitSec(15).until(ExpectedConditions.elementToBeClickable(CLAIM_LINKS));
            safeClick(first);
        }
        waitForModifyClaimPageLoaded();
    }

    public void openModifyClaimDirectly(String claimId) {
        String url = ConfigReader.get("app.url").replaceAll("/+$", "")
                + "/claims/modify-10?claimId=" + claimId;
        goToUrl(url);
        waitForPageReady();
        waitForSpinnersGone();
        waitForSeconds();
    }

    public void waitForModifyClaimPageLoaded() {
        waitForPageReady();
        waitSec(25).until(ExpectedConditions.visibilityOfElementLocated(MODIFY_CLAIM_HEADING));
        waitSec(20).until(ExpectedConditions.presenceOfElementLocated(FILE_REF_NO_INPUT));
        waitForSpinnersGone();
        waitForSeconds();
    }

    public void clearSessionAndNavigate(String relativePath) {
        driver.manage().deleteAllCookies();
        ((JavascriptExecutor) driver).executeScript(
                "window.localStorage.clear(); window.sessionStorage.clear();");
        String url = ConfigReader.get("app.url").replaceAll("/+$", "") + relativePath;
        goToUrl(url);
        waitForPageReady();
        waitForSeconds();
    }

    public boolean isOnLoginPage() {
        String url = getApplnUrl().toLowerCase();
        return url.contains("login") || !driver.findElements(By.id("loginNm")).isEmpty();
    }

    // ==================== Search Claim Actions & Getters ====================

    public boolean isSearchClaimPageDisplayed() {
        try {
            WebElement h = waitSec(15).until(ExpectedConditions.visibilityOfElementLocated(SEARCH_CLAIM_HEADING));
            return displayedMethod(h) && getApplnUrl().contains("/claims/search-10");
        } catch (Exception e) {
            return false;
        }
    }

    public boolean areSearchClaimControlsVisible() {
        return !driver.findElements(CLAIM_ID_INPUT).isEmpty()
                && !driver.findElements(FIRST_NAME_INPUT).isEmpty()
                && !driver.findElements(LAST_NAME_INPUT).isEmpty()
                && !driver.findElements(FROM_DATE_INPUT).isEmpty()
                && !driver.findElements(TO_DATE_INPUT).isEmpty()
                && !driver.findElements(SEARCH_SUBMIT_BTN).isEmpty()
                && !driver.findElements(SEARCH_CLEAR_BTN).isEmpty()
                && !driver.findElements(TABLE_FILTER_INPUT).isEmpty();
    }

    public List<String> getSearchResultHeaders() {
        List<String> headers = new ArrayList<>();
        for (WebElement th : driver.findElements(TABLE_HEADERS)) {
            String txt = elementGetText(th).trim();
            if (!txt.isEmpty()) {
                headers.add(txt.toUpperCase());
            }
        }
        return headers;
    }

    public String getSearchFromDateValue() {
        return driver.findElement(FROM_DATE_INPUT).getAttribute("value");
    }

    public String getSearchToDateValue() {
        return driver.findElement(TO_DATE_INPUT).getAttribute("value");
    }

    public String getSearchClaimIdValue() {
        return driver.findElement(CLAIM_ID_INPUT).getAttribute("value");
    }

    public String getSearchFirstNameValue() {
        return driver.findElement(FIRST_NAME_INPUT).getAttribute("value");
    }

    public String getSearchLastNameValue() {
        return driver.findElement(LAST_NAME_INPUT).getAttribute("value");
    }

    public void enterSearchClaimId(String val) {
        WebElement el = waitSec(15).until(ExpectedConditions.visibilityOfElementLocated(CLAIM_ID_INPUT));
        clearAndType(el, val);
    }

    public void enterSearchFirstName(String val) {
        WebElement el = waitSec(15).until(ExpectedConditions.visibilityOfElementLocated(FIRST_NAME_INPUT));
        clearAndType(el, val);
    }

    public void enterSearchLastName(String val) {
        WebElement el = waitSec(15).until(ExpectedConditions.visibilityOfElementLocated(LAST_NAME_INPUT));
        clearAndType(el, val);
    }

    public void enterSearchFromDate(String dateStr) {
        WebElement el = waitSec(15).until(ExpectedConditions.visibilityOfElementLocated(FROM_DATE_INPUT));
        setDateInput(el, dateStr);
    }

    public void enterSearchToDate(String dateStr) {
        WebElement el = waitSec(15).until(ExpectedConditions.visibilityOfElementLocated(TO_DATE_INPUT));
        setDateInput(el, dateStr);
    }

    public void enterTableFilter(String val) {
        WebElement el = waitSec(15).until(ExpectedConditions.visibilityOfElementLocated(TABLE_FILTER_INPUT));
        clearAndType(el, val);
        waitForSeconds();
    }

    public void clickSearchSubmit() {
        safeClickLocator(SEARCH_SUBMIT_BTN);
        waitForSpinnersGone();
        waitForSeconds();
    }

    public void clickSearchSubmitRapidly(int times) {
        WebElement btn = waitSec(15).until(ExpectedConditions.elementToBeClickable(SEARCH_SUBMIT_BTN));
        for (int i = 0; i < times; i++) {
            jsClick(btn);
        }
        waitForSpinnersGone();
        waitForSeconds();
    }

    public void clickSearchClear() {
        safeClickLocator(SEARCH_CLEAR_BTN);
        waitForSpinnersGone();
        waitForSeconds();
    }

    public void clickTableColumnHeader(String columnName) {
        By headerBy = By.xpath("//div[contains(@class,'ant-table')]//thead//th[contains(translate(normalize-space(),'abcdefghijklmnopqrstuvwxyz','ABCDEFGHIJKLMNOPQRSTUVWXYZ'),'"
                + columnName.toUpperCase() + "')]");
        safeClickLocator(headerBy);
        waitForSeconds();
    }

    public List<String> getSearchResultRowTexts() {
        List<String> rows = new ArrayList<>();
        for (WebElement tr : driver.findElements(DATA_ROWS)) {
            String txt = tr.getText().replaceAll("\\s+", " ").trim();
            if (!txt.isEmpty()) {
                rows.add(txt);
            }
        }
        return rows;
    }

    public boolean hasSearchResults() {
        return !getSearchResultRowTexts().isEmpty();
    }

    public boolean isSearchEmptyStateDisplayed() {
        return !hasSearchResults() || !driver.findElements(EMPTY_STATE).isEmpty();
    }

    public boolean hasDuplicateSearchClaimIds() {
        List<String> seen = new ArrayList<>();
        for (WebElement a : driver.findElements(CLAIM_LINKS)) {
            String id = a.getText().trim();
            if (!id.isEmpty()) {
                if (seen.contains(id)) return true;
                seen.add(id);
            }
        }
        return false;
    }

    // ==================== Modify Claim Details Actions & Getters ====================

    public boolean isModifyClaimPageDisplayed() {
        try {
            WebElement h = waitSec(15).until(ExpectedConditions.visibilityOfElementLocated(MODIFY_CLAIM_HEADING));
            return displayedMethod(h) && getApplnUrl().contains("/claims/modify-10");
        } catch (Exception e) {
            return false;
        }
    }

    public String getModifyClaimHeading() {
        WebElement h = waitSec(15).until(ExpectedConditions.visibilityOfElementLocated(MODIFY_CLAIM_HEADING));
        return elementGetText(h).trim();
    }

    public String getModifyPatientId() {
        return driver.findElement(PATIENT_ID_INPUT).getAttribute("value");
    }

    public String getModifyPatientName() {
        return driver.findElement(PATIENT_NAME_INPUT).getAttribute("value");
    }

    public String getModifyCountryCode() {
        return driver.findElement(COUNTRY_CODE_INPUT).getAttribute("value");
    }

    public String getFileRefNo() {
        return driver.findElement(FILE_REF_NO_INPUT).getAttribute("value");
    }

    public String getAdmitDate() {
        return driver.findElement(ADMIT_DATE_INPUT).getAttribute("value");
    }

    public String getDischargeDate() {
        return driver.findElement(DISCHARGE_DATE_INPUT).getAttribute("value");
    }

    public boolean isInputReadOnlyOrDisabled(By locator) {
        WebElement el = driver.findElement(locator);
        String ro = el.getAttribute("readonly");
        String dis = el.getAttribute("disabled");
        return ro != null || dis != null || !el.isEnabled();
    }

    public boolean areSystemFieldsReadOnly() {
        return isInputReadOnlyOrDisabled(PATIENT_ID_INPUT)
                && isInputReadOnlyOrDisabled(PATIENT_NAME_INPUT)
                && isInputReadOnlyOrDisabled(PRIMARY_INS_INPUT)
                && isInputReadOnlyOrDisabled(SECONDARY_INS_INPUT)
                && isInputReadOnlyOrDisabled(COUNTRY_CODE_INPUT)
                && isInputReadOnlyOrDisabled(CLAIM_TOTAL_CHARGES_INPUT);
    }

    public void enterFileRefNo(String val) {
        WebElement el = waitSec(15).until(ExpectedConditions.visibilityOfElementLocated(FILE_REF_NO_INPUT));
        clearAndType(el, val);
    }

    public void clearFileRefNo() {
        enterFileRefNo("");
    }

    public void enterAdmitDate(String dateStr) {
        WebElement el = waitSec(15).until(ExpectedConditions.visibilityOfElementLocated(ADMIT_DATE_INPUT));
        setDateInput(el, dateStr);
    }

    public void enterDischargeDate(String dateStr) {
        WebElement el = waitSec(15).until(ExpectedConditions.visibilityOfElementLocated(DISCHARGE_DATE_INPUT));
        setDateInput(el, dateStr);
    }

    public String getDropdownSelectedText(By selectLocator) {
        WebElement box = driver.findElement(selectLocator);
        List<WebElement> items = box.findElements(By.cssSelector(".ant-select-selection-item"));
        return items.isEmpty() ? "" : items.get(0).getText().trim();
    }

    public boolean arePhysicianLocationDropdownsPopulated() {
        return !getDropdownSelectedText(REND_PHYSICIAN_SELECT).isEmpty()
                && !getDropdownSelectedText(LOCATION_SELECT).isEmpty()
                && !getDropdownSelectedText(PROD_PHYSICIAN_SELECT).isEmpty();
    }

    public boolean selectAlternateDropdownOption(By selectLocator) {
        WebElement box = waitSec(15).until(ExpectedConditions.visibilityOfElementLocated(selectLocator));
        String current = getDropdownSelectedText(selectLocator);
        safeClick(box);
        waitForSeconds();
        List<WebElement> options = driver.findElements(ACTIVE_DROPDOWN_OPTIONS);
        for (WebElement opt : options) {
            String txt = opt.getText().trim();
            if (!txt.isEmpty() && !txt.equals(current)) {
                safeClick(opt);
                waitForSeconds();
                return true;
            }
        }
        // Close dropdown cleanly if only 1 option exists
        try {
            driver.findElement(MODIFY_CLAIM_HEADING).click();
        } catch (Exception ignored) {
        }
        return !options.isEmpty();
    }

    public boolean testPhysicianLocationDropdownSelection() {
        return selectAlternateDropdownOption(REF_PHYSICIAN_SELECT)
                || selectAlternateDropdownOption(ORD_PHYSICIAN_SELECT)
                || selectAlternateDropdownOption(SUP_PHYSICIAN_SELECT)
                || arePhysicianLocationDropdownsPopulated();
    }

    public void clickSearchPatientButton() {
        safeClickLocator(SEARCH_PATIENT_BTN);
        waitForPageReady();
        waitForSeconds();
    }

    public void clickBackToSearch() {
        safeClickLocator(BACK_TO_SEARCH_BTN);
        waitForPageReady();
        waitForSeconds();
    }

    // ==================== Modals: Add.Info, Attach, ICD Lookup ====================

    public boolean openAndCloseAddInfoModal() {
        safeClickLocator(ADD_INFO_BTN);
        waitForSeconds();
        boolean opened = !driver.findElements(VISIBLE_MODAL).isEmpty();
        closeVisibleModalIfPresent();
        return opened;
    }

    public String getAttachButtonText() {
        return elementGetText(waitSec(15).until(ExpectedConditions.visibilityOfElementLocated(ATTACH_BTN))).trim();
    }

    public boolean openAndCloseAttachModal() {
        safeClickLocator(ATTACH_BTN);
        waitForSeconds();
        boolean opened = !driver.findElements(VISIBLE_MODAL).isEmpty();
        closeVisibleModalIfPresent();
        return opened;
    }

    public boolean openAndCloseIcdLookupModal(int slotIndex1Based) {
        List<WebElement> btns = driver.findElements(DIAGNOSIS_ICD_BTNS);
        if (slotIndex1Based < 1 || slotIndex1Based > btns.size()) {
            return false;
        }
        safeClick(btns.get(slotIndex1Based - 1));
        waitForSeconds();
        boolean opened = !driver.findElements(VISIBLE_MODAL).isEmpty();
        closeVisibleModalIfPresent();
        return opened;
    }

    public void closeVisibleModalIfPresent() {
        List<WebElement> closeBtns = driver.findElements(VISIBLE_MODAL_CLOSE);
        if (!closeBtns.isEmpty()) {
            jsClick(closeBtns.get(closeBtns.size() - 1));
            waitForSeconds();
        }
    }

    // ==================== Diagnosis Details (ICD10 1 - 40) ====================

    public int getDiagnosisSlotCount() {
        return driver.findElements(DIAGNOSIS_INPUTS).size();
    }

    public void clickAddDiagnosisRow() {
        safeClickLocator(ADD_DIAGNOSIS_ROW_BTN);
        waitForSeconds();
    }

    public void clickAddDiagnosisRowUntilMax(int maxAttempts) {
        for (int i = 0; i < maxAttempts; i++) {
            List<WebElement> btns = driver.findElements(ADD_DIAGNOSIS_ROW_BTN);
            if (btns.isEmpty() || !btns.get(0).isEnabled()) {
                break;
            }
            int before = getDiagnosisSlotCount();
            safeClick(btns.get(0));
            int after = getDiagnosisSlotCount();
            if (after == before || after >= 40) {
                break;
            }
        }
    }

    public void enterDiagnosisCode(int slot1Based, String code) {
        List<WebElement> inputs = driver.findElements(DIAGNOSIS_INPUTS);
        WebElement el = inputs.get(slot1Based - 1);
        clearAndType(el, code);
    }

    public String getDiagnosisCode(int slot1Based) {
        List<WebElement> inputs = driver.findElements(DIAGNOSIS_INPUTS);
        return inputs.get(slot1Based - 1).getAttribute("value");
    }

    // ==================== Service Lines Table & Charges ====================

    public List<WebElement> getServiceLineRows() {
        return driver.findElements(DATA_ROWS);
    }

    public int getServiceLineRowCount() {
        return getServiceLineRows().size();
    }

    public void clickAddLineItem() {
        safeClickLocator(ADD_LINE_ITEM_BTN);
        waitForSeconds();
    }

    public void deleteServiceLineRow(int rowIndex0Based) {
        List<WebElement> rows = getServiceLineRows();
        if (rowIndex0Based >= 0 && rowIndex0Based < rows.size()) {
            WebElement delBtn = rows.get(rowIndex0Based).findElement(By.cssSelector("button.ant-btn-dangerous"));
            safeClick(delBtn);
            waitForSeconds();
        }
    }

    public void setServiceLineFromDate(int rowIndex0Based, String dateVal) {
        WebElement row = getServiceLineRows().get(rowIndex0Based);
        WebElement inp = row.findElements(By.tagName("td")).get(0).findElement(By.tagName("input"));
        setDateInput(inp, dateVal);
    }

    public void setServiceLineToDate(int rowIndex0Based, String dateVal) {
        WebElement row = getServiceLineRows().get(rowIndex0Based);
        WebElement inp = row.findElements(By.tagName("td")).get(1).findElement(By.tagName("input"));
        setDateInput(inp, dateVal);
    }

    public void setServiceLineCptCode(int rowIndex0Based, String code) {
        WebElement row = getServiceLineRows().get(rowIndex0Based);
        WebElement inp = row.findElements(By.tagName("td")).get(4).findElement(By.tagName("input"));
        clearAndType(inp, code);
    }

    public String getServiceLineCptCode(int rowIndex0Based) {
        WebElement row = getServiceLineRows().get(rowIndex0Based);
        return row.findElements(By.tagName("td")).get(4).findElement(By.tagName("input")).getAttribute("value");
    }

    public void setServiceLineDiagPointer(int rowIndex0Based, int ptr1Based, boolean checked) {
        WebElement row = getServiceLineRows().get(rowIndex0Based);
        List<WebElement> boxes = row.findElements(By.tagName("td")).get(5)
                .findElements(By.cssSelector("input[type='checkbox']"));
        WebElement cb = boxes.get(ptr1Based - 1);
        if (cb.isSelected() != checked) {
            jsClick(cb);
        }
    }

    public int getCheckedDiagPointerCount(int rowIndex0Based) {
        WebElement row = getServiceLineRows().get(rowIndex0Based);
        List<WebElement> boxes = row.findElements(By.tagName("td")).get(5)
                .findElements(By.cssSelector("input[type='checkbox']"));
        int count = 0;
        for (WebElement cb : boxes) {
            if (cb.isSelected()) count++;
        }
        return count;
    }

    public void setServiceLineCharges(int rowIndex0Based, String charges) {
        WebElement row = getServiceLineRows().get(rowIndex0Based);
        WebElement inp = row.findElements(By.tagName("td")).get(6).findElement(By.tagName("input"));
        clearAndType(inp, charges);
        inp.sendKeys(Keys.TAB);
        waitForSeconds();
    }

    public String getServiceLineCharges(int rowIndex0Based) {
        WebElement row = getServiceLineRows().get(rowIndex0Based);
        return row.findElements(By.tagName("td")).get(6).findElement(By.tagName("input")).getAttribute("value");
    }

    public void setServiceLineUnit(int rowIndex0Based, String unit) {
        WebElement row = getServiceLineRows().get(rowIndex0Based);
        WebElement inp = row.findElements(By.tagName("td")).get(7).findElement(By.tagName("input"));
        clearAndType(inp, unit);
        inp.sendKeys(Keys.TAB);
        waitForSeconds();
    }

    public String getServiceLineUnit(int rowIndex0Based) {
        WebElement row = getServiceLineRows().get(rowIndex0Based);
        return row.findElements(By.tagName("td")).get(7).findElement(By.tagName("input")).getAttribute("value");
    }

    public double getTotalClaimCharges() {
        WebElement el = waitSec(15).until(ExpectedConditions.presenceOfElementLocated(CLAIM_TOTAL_CHARGES_INPUT));
        String raw = el.getAttribute("value");
        if (raw == null || raw.trim().isEmpty()) return 0.0;
        try {
            return Double.parseDouble(raw.replace(",", "").trim());
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }

    // ==================== Modify Actions: Submit, Clear, Cancel ====================

    public void clickModifySubmit() {
        List<WebElement> btns = driver.findElements(MODIFY_SUBMIT_BTNS);
        safeClick(btns.get(0));
        waitForSpinnersGone();
        waitForSeconds();
    }

    public void clickModifySubmitRapidly(int times) {
        List<WebElement> btns = driver.findElements(MODIFY_SUBMIT_BTNS);
        WebElement btn = btns.get(0);
        for (int i = 0; i < times; i++) {
            jsClick(btn);
        }
        waitForSpinnersGone();
        waitForSeconds();
    }

    public void clickModifyClear() {
        List<WebElement> btns = driver.findElements(MODIFY_CLEAR_BTNS);
        safeClick(btns.get(0));
        waitForSeconds();
    }

    public void clickModifyCancel() {
        List<WebElement> btns = driver.findElements(MODIFY_CANCEL_BTNS);
        safeClick(btns.get(0));
        waitForPageReady();
        waitForSeconds();
    }

    // ==================== Validation, Toast & Safety Checks ====================

    public List<String> getValidationMessages() {
        List<String> msgs = new ArrayList<>();
        for (WebElement e : driver.findElements(INLINE_ERRORS)) {
            String t = e.getText().trim();
            if (!t.isEmpty()) msgs.add(t);
        }
        for (WebElement e : driver.findElements(ANT_TOASTS)) {
            String t = e.getText().trim();
            if (!t.isEmpty()) msgs.add(t);
        }
        return msgs;
    }

    public boolean hasErrorOrValidationMessage() {
        return !driver.findElements(INLINE_ERRORS).isEmpty()
                || !driver.findElements(By.cssSelector(".ant-message-error, .ant-message-warning, .ant-notification-notice-error, .ant-alert-error")).isEmpty();
    }

    public boolean hasSuccessToast() {
        return !driver.findElements(By.cssSelector(".ant-message-success, .ant-notification-notice-success, .ant-alert-success")).isEmpty();
    }

    public boolean hasNoServerError() {
        String body = driver.findElement(By.tagName("body")).getText().toLowerCase();
        return !body.contains("whitelabel error")
                && !body.contains("internal server error")
                && !body.contains("http status 500")
                && !body.contains("status code 500");
    }

    public boolean isBrowserAlertPresent() {
        try {
            driver.switchTo().alert();
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
