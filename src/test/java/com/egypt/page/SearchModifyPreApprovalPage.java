package com.egypt.page;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.egypt.utills.BaseClass;
import com.egypt.utills.ConfigReader;

/**
 * Page Object Model for Search Preapproval (/pre-approval/search) and
 * Modify Pre Approval (/appointment/pre-approval?preauthid=228).
 * Reuses existing BaseClass methods without modifying BaseClass.
 */
public class SearchModifyPreApprovalPage extends BaseClass {

    // ==================== Navigation ====================
    private static final By SEARCH_MODIFY_MENU = By.xpath(
            "//span[contains(@class,'sidebar-label') and contains(normalize-space(),'Search/Modify')]");
    private static final By SEARCH_PREAPPROVAL_SUBMENU = By.xpath(
            "//a[contains(@href,'/pre-approval/search')]");

    // ==================== Search Preapproval (/pre-approval/search) ====================
    private static final By SEARCH_HEADING = By.xpath(
            "//h2[contains(normalize-space(),'Search Preapproval')]");
    private static final By SEARCH_PREAUTH_ID_INPUT = By.id("claimid");
    private static final By SEARCH_FIRST_NAME_INPUT = By.id("pfnm");
    private static final By SEARCH_LAST_NAME_INPUT = By.id("plnm");
    private static final By SEARCH_FROM_DATE_INPUT = By.id("fromDate");
    private static final By SEARCH_TO_DATE_INPUT = By.id("toDate");
    private static final By SEARCH_SUBMIT_BTN = By.xpath(
            "//button[@type='submit' and contains(normalize-space(),'Submit')]");
    private static final By SEARCH_CLEAR_BTN = By.xpath(
            "//button[@type='button' and contains(normalize-space(),'Clear')]");
    private static final By TABLE_SEARCH_INPUT = By.xpath(
            "//input[contains(@placeholder,'Search preapprovals')]");
    private static final By SHOW_ENTRIES_SELECT = By.xpath(
            "//div[contains(@class,'ant-select')][.//input[@type='search']]");
    private static final By TABLE_HEADERS = By.xpath(
            "//div[contains(@class,'ant-table')]//thead//th");
    private static final By DATA_ROWS = By.xpath(
            "//div[contains(@class,'ant-table')]//tbody//tr[not(contains(@class,'ant-table-placeholder')) and not(contains(@class,'ant-table-measure-row'))]");
    private static final By EMPTY_STATE = By.cssSelector(
            ".ant-empty, .ant-table-placeholder");

    // ==================== Modify Pre Approval (/appointment/pre-approval?preauthid=...) ====================
    private static final By MODIFY_HEADING = By.xpath(
            "//h2[contains(normalize-space(),'Pre Approval')]");
    private static final By SEARCH_PREAPPROVAL_NAV_BTN = By.xpath(
            "//button[contains(normalize-space(),'Search Pre Approval')]");
    private static final By CANCEL_BTN = By.xpath(
            "//button[contains(normalize-space(),'Cancel')]");
    private static final By CLOSE_BTN = By.xpath(
            "//button[contains(normalize-space(),'Close') and not(ancestor::div[contains(@class,'ant-modal')])]");
    private static final By PATIENT_ID_INPUT = By.id("pid");
    private static final By SEARCH_PATIENT_BTN = By.xpath(
            "//button[contains(normalize-space(),'Search Patient')]");
    private static final By PREAUTH_DOS_INPUT = By.id("appdate");
    private static final By PREAUTH_ID_INPUT = By.id("preauthid");

    // Read-only inputs on Modify Pre Approval (Patient Name, National ID, DOB, Insurance, Pre Approval ID)
    private static final By READONLY_INPUTS = By.xpath("//input[@readonly and @type='text']");

    // Dropdowns (Ant Design ant-select)
    private static final By LOCATION_SELECT = By.xpath(
            "//input[@id='oid']/ancestor::div[contains(@class,'ant-select')][1]");
    private static final By REND_PHYSICIAN_SELECT = By.xpath(
            "//input[@id='doid']/ancestor::div[contains(@class,'ant-select')][1]");
    private static final By PRO_PHYSICIAN_SELECT = By.xpath(
            "//input[@id='proddoid']/ancestor::div[contains(@class,'ant-select')][1]");
    private static final By ENCOUNTER_TYPE_SELECT = By.xpath(
            "//input[@id='encounterType']/ancestor::div[contains(@class,'ant-select')][1]");
    private static final By ENCOUNTER_START_SELECT = By.xpath(
            "//input[@id='encounterStartType']/ancestor::div[contains(@class,'ant-select')][1]");
    private static final By ENCOUNTER_END_SELECT = By.xpath(
            "//input[@id='encounterEndType']/ancestor::div[contains(@class,'ant-select')][1]");

    // Encounter Transfer & Diagnosis inputs/buttons
    private static final By TRANSFER_START_INPUT = By.id("encounterTransferStartPreAuth");
    private static final By TRANSFER_END_INPUT = By.id("encounterTransferEndPreAuth");
    private static final By TRANSFER_START_SEARCH_BTN = By.xpath(
            "//input[@id='encounterTransferStartPreAuth']/following::button[contains(normalize-space(),'Search')][1]");
    private static final By TRANSFER_END_SEARCH_BTN = By.xpath(
            "//input[@id='encounterTransferEndPreAuth']/following::button[contains(normalize-space(),'Search')][1]");
    private static final By DIAGNOSIS_CODE_INPUT = By.xpath(
            "//input[@placeholder='Enter ICD Code']");
    private static final By DIAGNOSIS_SEARCH_BTN = By.xpath(
            "//input[@placeholder='Enter ICD Code']/following::button[contains(normalize-space(),'Search')][1]");
    private static final By ADD_DIAGNOSIS_BTN = By.xpath(
            "//button[contains(normalize-space(),'Add Diagnosis Code')]");
    private static final By ADD_PROCEDURE_BTN = By.xpath(
            "//button[contains(normalize-space(),'Add Procedure Codes')]");
    private static final By ATTACH_FILES_BTN = By.xpath(
            "//button[contains(normalize-space(),'Attach files')]");
    private static final By FILE_INPUT = By.xpath("//input[@type='file']");
    private static final By SAVE_UPDATE_BTN = By.xpath(
            "//button[contains(normalize-space(),'Save / Update PreApproval')]");
    private static final By FINALIZE_BTN = By.xpath(
            "//button[contains(normalize-space(),'Finalize for Submission')]");

    // Tables on Modify Pre Approval (case-insensitive header match for CSS uppercase headers)
    private static final By DIAGNOSIS_TABLE_ROWS = By.xpath(
            "//table[.//th[contains(translate(normalize-space(),'abcdefghijklmnopqrstuvwxyz','ABCDEFGHIJKLMNOPQRSTUVWXYZ'),'DIAGNOSIS CODE')]]//tbody//tr[not(contains(@class,'ant-table-placeholder')) and not(contains(@class,'ant-table-measure-row'))]");
    private static final By PROCEDURE_TABLE_ROWS = By.xpath(
            "//table[.//th[contains(translate(normalize-space(),'abcdefghijklmnopqrstuvwxyz','ABCDEFGHIJKLMNOPQRSTUVWXYZ'),'PROCEDURE CODE')]]//tbody//tr[not(contains(@class,'ant-table-placeholder')) and not(contains(@class,'ant-table-measure-row'))]");

    // Modals & Feedback
    private static final By VISIBLE_MODAL = By.xpath(
            "//div[contains(@class,'ant-modal-wrap') and not(contains(@style,'display: none'))]//div[contains(@class,'ant-modal-content')]");
    private static final By MODAL_TITLE = By.xpath(
            "//div[contains(@class,'ant-modal-wrap') and not(contains(@style,'display: none'))]//div[contains(@class,'ant-modal-title')]");
    private static final By MODAL_CLOSE_BTN = By.xpath(
            "//div[contains(@class,'ant-modal-wrap') and not(contains(@style,'display: none'))]//button[contains(@class,'ant-modal-close')]");
    private static final By TOAST_OR_ALERT = By.cssSelector(
            ".ant-message-notice-content, .ant-notification-notice, .ant-form-item-explain-error, .ant-alert-message");

    public SearchModifyPreApprovalPage(WebDriver driver) {
        SearchModifyPreApprovalPage.driver = driver;
        PageFactory.initElements(driver, this);
    }

    private WebDriverWait shortWait(int seconds) {
        return new WebDriverWait(driver, Duration.ofSeconds(seconds));
    }

    private void scrollAndJsClick(WebElement el) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", el);
        jsClick(el);
    }

    private void clearAndType(By locator, String value) {
        WebElement el = shortWait(15).until(ExpectedConditions.visibilityOfElementLocated(locator));
        scrollAndJsClick(el);
        ((JavascriptExecutor) driver).executeScript("arguments[0].focus();", el);
        el.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        if (value != null && !value.isEmpty()) {
            elementSendKeys(el, value);
        }
    }

    private void clearAndTypeDate(By locator, String value) {
        WebElement el = shortWait(15).until(ExpectedConditions.visibilityOfElementLocated(locator));
        scrollAndJsClick(el);
        ((JavascriptExecutor) driver).executeScript("arguments[0].focus();", el);
        el.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        if (value != null && !value.isEmpty()) {
            el.sendKeys(value);
            sleepMs(250);
            el.sendKeys(Keys.ENTER);
            sleepMs(250);
            el.sendKeys(Keys.TAB);
        } else {
            // Also click clear icon inside ant-picker if present
            try {
                WebElement picker = el.findElement(By.xpath("./ancestor::div[contains(@class,'ant-picker')][1]"));
                List<WebElement> clearBtns = picker.findElements(By.cssSelector(".ant-picker-clear"));
                if (!clearBtns.isEmpty()) jsClick(clearBtns.get(0));
            } catch (Exception ignore) {}
            el.sendKeys(Keys.TAB);
        }
        sleepMs(350);
    }

    private void sleepMs(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private void waitForTableRefresh() {
        sleepMs(1000);
        try {
            shortWait(12).until(d -> d.findElements(By.cssSelector(".ant-spin-spinning")).isEmpty());
        } catch (Exception ignore) {}
        sleepMs(400);
    }

    // ============================================================
    // NAVIGATION
    // ============================================================

    private void waitForLoginCompleted() {
        shortWait(30).until(d -> {
            String url = d.getCurrentUrl().toLowerCase();
            return !url.contains("login")
                    && d.findElements(By.id("loginNm")).isEmpty()
                    && !d.findElements(By.xpath("//span[contains(@class,'sidebar-label')]")).isEmpty();
        });
    }

    public void navigateToSearchPreApprovalPage() {
        waitForLoginCompleted();
        List<WebElement> link = driver.findElements(SEARCH_PREAPPROVAL_SUBMENU);
        if (!link.isEmpty()) {
            jsClick(link.get(0));
        } else {
            List<WebElement> sm = driver.findElements(SEARCH_MODIFY_MENU);
            if (!sm.isEmpty()) {
                jsClick(sm.get(0));
                sleepMs(600);
            }
            String baseUrl = ConfigReader.get("app.url").replaceAll("/+$", "");
            goToUrl(baseUrl + "/pre-approval/search");
        }
        waitForPageReady();
        shortWait(25).until(ExpectedConditions.visibilityOfElementLocated(SEARCH_HEADING));
        shortWait(20).until(ExpectedConditions.visibilityOfElementLocated(SEARCH_PREAUTH_ID_INPUT));
        waitForTableRefresh();
    }

    public void navigateDirectlyToModifyPreApproval(String preauthId) {
        String baseUrl = ConfigReader.get("app.url").replaceAll("/+$", "");
        goToUrl(baseUrl + "/appointment/pre-approval?preauthid=" + preauthId);
        waitForPageReady();
        sleepMs(2000);
    }

    public void clearSessionAndNavigate(String relativePath) {
        driver.manage().deleteAllCookies();
        ((JavascriptExecutor) driver).executeScript("window.localStorage.clear(); window.sessionStorage.clear();");
        String baseUrl = ConfigReader.get("app.url").replaceAll("/+$", "");
        goToUrl(baseUrl + relativePath);
        waitForPageReady();
        sleepMs(1500);
    }

    // ============================================================
    // SEARCH PREAPPROVAL ACTIONS & GETTERS
    // ============================================================

    public boolean isSearchPreApprovalPageDisplayed() {
        try {
            return shortWait(10).until(ExpectedConditions.visibilityOfElementLocated(SEARCH_HEADING)).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public boolean areSearchControlsVisible() {
        return !driver.findElements(SEARCH_PREAUTH_ID_INPUT).isEmpty()
                && !driver.findElements(SEARCH_FIRST_NAME_INPUT).isEmpty()
                && !driver.findElements(SEARCH_LAST_NAME_INPUT).isEmpty()
                && !driver.findElements(SEARCH_FROM_DATE_INPUT).isEmpty()
                && !driver.findElements(SEARCH_TO_DATE_INPUT).isEmpty()
                && !driver.findElements(SEARCH_SUBMIT_BTN).isEmpty()
                && !driver.findElements(SEARCH_CLEAR_BTN).isEmpty()
                && !driver.findElements(TABLE_SEARCH_INPUT).isEmpty();
    }

    public String getSearchFromDateValue() {
        return driver.findElement(SEARCH_FROM_DATE_INPUT).getAttribute("value");
    }

    public String getSearchToDateValue() {
        return driver.findElement(SEARCH_TO_DATE_INPUT).getAttribute("value");
    }

    public String getSearchPreAuthIdValue() {
        return driver.findElement(SEARCH_PREAUTH_ID_INPUT).getAttribute("value");
    }

    public String getSearchFirstNameValue() {
        return driver.findElement(SEARCH_FIRST_NAME_INPUT).getAttribute("value");
    }

    public String getSearchLastNameValue() {
        return driver.findElement(SEARCH_LAST_NAME_INPUT).getAttribute("value");
    }

    public List<String> getSearchResultHeaders() {
        List<String> list = new ArrayList<>();
        for (WebElement th : driver.findElements(TABLE_HEADERS)) {
            String t = th.getText().trim().toUpperCase();
            if (!t.isEmpty()) list.add(t);
        }
        return list;
    }

    public List<String> getSearchResultRowTexts() {
        List<String> list = new ArrayList<>();
        for (WebElement tr : driver.findElements(DATA_ROWS)) {
            String t = tr.getText().replace("\n", " ").replaceAll("\\s+", " ").trim();
            if (!t.isEmpty()) list.add(t);
        }
        return list;
    }

    public boolean isEmptyStateShown() {
        return getSearchResultRowTexts().isEmpty() || !driver.findElements(EMPTY_STATE).isEmpty();
    }

    public void enterSearchPreAuthId(String id) {
        clearAndType(SEARCH_PREAUTH_ID_INPUT, id);
    }

    public void enterSearchFirstName(String fn) {
        clearAndType(SEARCH_FIRST_NAME_INPUT, fn);
    }

    public void enterSearchLastName(String ln) {
        clearAndType(SEARCH_LAST_NAME_INPUT, ln);
    }

    public void enterSearchDates(String fromDate, String toDate) {
        clearAndTypeDate(SEARCH_FROM_DATE_INPUT, fromDate);
        clearAndTypeDate(SEARCH_TO_DATE_INPUT, toDate);
    }

    public void clickSearchSubmit() {
        WebElement btn = shortWait(10).until(ExpectedConditions.elementToBeClickable(SEARCH_SUBMIT_BTN));
        jsClick(btn);
        waitForTableRefresh();
    }

    public void clickSearchSubmitRapidly(int times) {
        WebElement btn = shortWait(10).until(ExpectedConditions.elementToBeClickable(SEARCH_SUBMIT_BTN));
        for (int i = 0; i < times; i++) {
            jsClick(btn);
            sleepMs(100);
        }
        waitForTableRefresh();
    }

    public void clickSearchClear() {
        WebElement btn = shortWait(10).until(ExpectedConditions.elementToBeClickable(SEARCH_CLEAR_BTN));
        jsClick(btn);
        waitForTableRefresh();
    }

    public void enterLiveTableSearch(String text) {
        clearAndType(TABLE_SEARCH_INPUT, text);
        sleepMs(500);
    }

    public void clickTableColumnHeader(String columnName) {
        By col = By.xpath("//div[contains(@class,'ant-table')]//thead//th[contains(translate(normalize-space(),'abcdefghijklmnopqrstuvwxyz','ABCDEFGHIJKLMNOPQRSTUVWXYZ'),'"
                + columnName.toUpperCase() + "')]");
        WebElement th = shortWait(10).until(ExpectedConditions.elementToBeClickable(col));
        jsClick(th);
        sleepMs(400);
    }

    public boolean isShowEntriesVisible() {
        return !driver.findElements(SHOW_ENTRIES_SELECT).isEmpty();
    }

    public void clickPreApprovalIdLink(String preauthId) {
        By link = By.xpath("//div[contains(@class,'ant-table')]//tbody//a[normalize-space()='" + preauthId + "']");
        WebElement el = shortWait(15).until(ExpectedConditions.presenceOfElementLocated(link));
        jsClick(el);
        waitForPageReady();
        shortWait(20).until(ExpectedConditions.visibilityOfElementLocated(PREAUTH_ID_INPUT));
        sleepMs(1500);
    }

    // ============================================================
    // MODIFY PRE APPROVAL (#228) GETTERS & ACTIONS
    // ============================================================

    public boolean isModifyPreApprovalPageDisplayed() {
        try {
            return shortWait(15).until(ExpectedConditions.visibilityOfElementLocated(MODIFY_HEADING)).isDisplayed()
                    && driver.getCurrentUrl().toLowerCase().contains("/appointment/pre-approval");
        } catch (Exception e) {
            return false;
        }
    }

    public String getPatientIdValue() {
        return driver.findElement(PATIENT_ID_INPUT).getAttribute("value");
    }

    public String getPreApprovalIdValue() {
        return driver.findElement(PREAUTH_ID_INPUT).getAttribute("value");
    }

    public String getDosValue() {
        return driver.findElement(PREAUTH_DOS_INPUT).getAttribute("value");
    }

    public String getTransferStartValue() {
        return driver.findElement(TRANSFER_START_INPUT).getAttribute("value");
    }

    public String getTransferEndValue() {
        return driver.findElement(TRANSFER_END_INPUT).getAttribute("value");
    }

    public List<String> getReadOnlyFieldValues() {
        List<String> vals = new ArrayList<>();
        for (WebElement el : driver.findElements(READONLY_INPUTS)) {
            vals.add(String.valueOf(el.getAttribute("value")));
        }
        return vals;
    }

    public boolean verifyAllReadOnlyFieldsIgnoreManualTyping() {
        List<WebElement> roInputs = driver.findElements(READONLY_INPUTS);
        if (roInputs.size() < 5) return false;
        for (WebElement el : roInputs) {
            String before = String.valueOf(el.getAttribute("value"));
            try {
                el.sendKeys("HACK");
            } catch (Exception ignore) {}
            String after = String.valueOf(el.getAttribute("value"));
            if (!before.equals(after)) return false;
        }
        return true;
    }

    public String getSelectDisplayedText(By selectLocator) {
        WebElement sel = shortWait(10).until(ExpectedConditions.visibilityOfElementLocated(selectLocator));
        List<WebElement> items = sel.findElements(By.cssSelector(".ant-select-selection-item"));
        return items.isEmpty() ? sel.getText().trim() : items.get(0).getText().trim();
    }

    public String getLocationText() { return getSelectDisplayedText(LOCATION_SELECT); }
    public String getRendPhysicianText() { return getSelectDisplayedText(REND_PHYSICIAN_SELECT); }
    public String getProPhysicianText() { return getSelectDisplayedText(PRO_PHYSICIAN_SELECT); }
    public String getEncounterTypeText() { return getSelectDisplayedText(ENCOUNTER_TYPE_SELECT); }
    public String getEncounterStartTypeText() { return getSelectDisplayedText(ENCOUNTER_START_SELECT); }
    public String getEncounterEndTypeText() { return getSelectDisplayedText(ENCOUNTER_END_SELECT); }

    public void selectAntDropdownOption(By selectLocator, String optionText) {
        WebElement sel = shortWait(10).until(ExpectedConditions.visibilityOfElementLocated(selectLocator));
        JavascriptExecutor jse = (JavascriptExecutor) driver;
        jse.executeScript("arguments[0].scrollIntoView({block:'center'});", sel);
        sleepMs(200);

        // Open Ant Design dropdown reliably (mousedown on .ant-select-selector triggers Ant rc-select open)
        jse.executeScript(
                "var s = arguments[0].querySelector('.ant-select-selector') || arguments[0];" +
                "s.dispatchEvent(new MouseEvent('mousedown', {bubbles:true, cancelable:true, view:window}));" +
                "s.dispatchEvent(new MouseEvent('mouseup', {bubbles:true, cancelable:true, view:window}));" +
                "s.click();", sel);
        sleepMs(400);

        // Verify dropdown opened; if not, focus inner search input and press SPACE
        Boolean isOpen = (Boolean) jse.executeScript(
                "return Array.from(document.querySelectorAll('.ant-select-dropdown')).some(d => !d.classList.contains('ant-select-dropdown-hidden'));");
        if (!Boolean.TRUE.equals(isOpen)) {
            List<WebElement> inp = sel.findElements(By.cssSelector("input.ant-select-selection-search-input"));
            if (!inp.isEmpty()) {
                jse.executeScript("arguments[0].focus();", inp.get(0));
                inp.get(0).sendKeys(Keys.SPACE);
                sleepMs(400);
            }
        }

        // Scroll to top of virtual list first, then step down until target option is found and clicked
        jse.executeScript(
                "var dds = Array.from(document.querySelectorAll('.ant-select-dropdown')).filter(d => !d.classList.contains('ant-select-dropdown-hidden'));" +
                "if (dds.length) { var h = dds[dds.length - 1].querySelector('.rc-virtual-list-holder'); if (h) { h.scrollTop = 0; h.dispatchEvent(new Event('scroll', {bubbles:true})); } }");
        sleepMs(150);

        for (int attempt = 0; attempt < 60; attempt++) {
            Boolean clicked = (Boolean) jse.executeScript(
                    "var target = arguments[0].trim().toLowerCase();" +
                    "var dds = Array.from(document.querySelectorAll('.ant-select-dropdown')).filter(d => !d.classList.contains('ant-select-dropdown-hidden'));" +
                    "if (!dds.length) return false;" +
                    "var dd = dds[dds.length - 1];" +
                    "var opts = Array.from(dd.querySelectorAll('.ant-select-item-option'));" +
                    "var exact = opts.find(o => (o.innerText || o.textContent || '').trim().toLowerCase() === target);" +
                    "var match = exact || opts.find(o => (o.innerText || o.textContent || '').trim().toLowerCase().includes(target));" +
                    "if (match) { match.click(); return true; }" +
                    "return false;", optionText);
            if (Boolean.TRUE.equals(clicked)) {
                sleepMs(400);
                return;
            }
            Boolean scrolled = (Boolean) jse.executeScript(
                    "var dds = Array.from(document.querySelectorAll('.ant-select-dropdown')).filter(d => !d.classList.contains('ant-select-dropdown-hidden'));" +
                    "if (!dds.length) return false;" +
                    "var holder = dds[dds.length - 1].querySelector('.rc-virtual-list-holder');" +
                    "if (!holder) return false;" +
                    "var prev = holder.scrollTop;" +
                    "holder.scrollTop = prev + 160;" +
                    "holder.dispatchEvent(new Event('scroll', {bubbles:true}));" +
                    "return holder.scrollTop > prev;");
            if (!Boolean.TRUE.equals(scrolled)) {
                break;
            }
            sleepMs(100);
        }
        new Actions(driver).sendKeys(Keys.ESCAPE).perform();
        throw new RuntimeException("Option not found in Ant dropdown: " + optionText);
    }

    public void selectLocation(String value) { selectAntDropdownOption(LOCATION_SELECT, value); }
    public void selectRendPhysician(String value) { selectAntDropdownOption(REND_PHYSICIAN_SELECT, value); }
    public void selectProPhysician(String value) { selectAntDropdownOption(PRO_PHYSICIAN_SELECT, value); }
    public void selectEncounterType(String value) { selectAntDropdownOption(ENCOUNTER_TYPE_SELECT, value); }
    public void selectEncounterStartType(String value) { selectAntDropdownOption(ENCOUNTER_START_SELECT, value); }
    public void selectEncounterEndType(String value) { selectAntDropdownOption(ENCOUNTER_END_SELECT, value); }

    public void setDos(String dateVal) { clearAndTypeDate(PREAUTH_DOS_INPUT, dateVal); }
    public void setPatientId(String pid) { clearAndType(PATIENT_ID_INPUT, pid); }
    public void setTransferStart(String code) { clearAndType(TRANSFER_START_INPUT, code); }
    public void setTransferEnd(String code) { clearAndType(TRANSFER_END_INPUT, code); }
    public void setDiagnosisCode(String code) { clearAndType(DIAGNOSIS_CODE_INPUT, code); }

    public void clickTransferStartSearch() {
        jsClick(shortWait(10).until(ExpectedConditions.presenceOfElementLocated(TRANSFER_START_SEARCH_BTN)));
        sleepMs(1000);
    }

    public void clickTransferEndSearch() {
        jsClick(shortWait(10).until(ExpectedConditions.presenceOfElementLocated(TRANSFER_END_SEARCH_BTN)));
        sleepMs(1000);
    }

    public void clickDiagnosisSearch() {
        jsClick(shortWait(10).until(ExpectedConditions.presenceOfElementLocated(DIAGNOSIS_SEARCH_BTN)));
        sleepMs(1000);
    }

    public void clickAddDiagnosisCode() {
        jsClick(shortWait(10).until(ExpectedConditions.elementToBeClickable(ADD_DIAGNOSIS_BTN)));
        sleepMs(1000);
    }

    public void clickAddProcedureCodes() {
        jsClick(shortWait(10).until(ExpectedConditions.elementToBeClickable(ADD_PROCEDURE_BTN)));
        sleepMs(1000);
    }

    public void clickSearchPatient() {
        jsClick(shortWait(10).until(ExpectedConditions.elementToBeClickable(SEARCH_PATIENT_BTN)));
        waitForPageReady();
        sleepMs(1500);
    }

    public void clickSaveUpdatePreApproval() {
        jsClick(shortWait(10).until(ExpectedConditions.elementToBeClickable(SAVE_UPDATE_BTN)));
        sleepMs(2000);
    }

    public void clickSaveUpdateRapidly(int times) {
        WebElement btn = shortWait(10).until(ExpectedConditions.elementToBeClickable(SAVE_UPDATE_BTN));
        for (int i = 0; i < times; i++) {
            jsClick(btn);
            sleepMs(120);
        }
        sleepMs(2000);
    }

    public void clickSearchPreApprovalNavBtn() {
        jsClick(shortWait(10).until(ExpectedConditions.elementToBeClickable(SEARCH_PREAPPROVAL_NAV_BTN)));
        waitForPageReady();
        sleepMs(1500);
    }

    public void clickCancelBtn() {
        jsClick(shortWait(10).until(ExpectedConditions.elementToBeClickable(CANCEL_BTN)));
        waitForPageReady();
        sleepMs(1500);
    }

    public void clickCloseBtn() {
        jsClick(shortWait(10).until(ExpectedConditions.elementToBeClickable(CLOSE_BTN)));
        waitForPageReady();
        sleepMs(1500);
    }

    public boolean isAttachFilesControlPresent() {
        return !driver.findElements(ATTACH_FILES_BTN).isEmpty() && !driver.findElements(FILE_INPUT).isEmpty();
    }

    public boolean isFinalizeButtonEnabled() {
        List<WebElement> btns = driver.findElements(FINALIZE_BTN);
        return !btns.isEmpty() && btns.get(0).isDisplayed() && btns.get(0).isEnabled();
    }

    // ==================== Diagnosis & Procedure Tables ====================

    public List<String> getDiagnosisRows() {
        List<String> rows = new ArrayList<>();
        for (WebElement tr : driver.findElements(DIAGNOSIS_TABLE_ROWS)) {
            String t = tr.getText().replace("\n", " ").replaceAll("\\s+", " ").trim();
            if (!t.isEmpty()) rows.add(t);
        }
        return rows;
    }

    public List<String> getProcedureRows() {
        List<String> rows = new ArrayList<>();
        for (WebElement tr : driver.findElements(PROCEDURE_TABLE_ROWS)) {
            String t = tr.getText().replace("\n", " ").replaceAll("\\s+", " ").trim();
            if (!t.isEmpty()) rows.add(t);
        }
        return rows;
    }

    public boolean removeDiagnosisRowContaining(String code) {
        By removeBtn = By.xpath(
                "//table[.//th[contains(translate(normalize-space(),'abcdefghijklmnopqrstuvwxyz','ABCDEFGHIJKLMNOPQRSTUVWXYZ'),'DIAGNOSIS CODE')]]//tbody//tr[contains(normalize-space(),'" + code + "')]//button[contains(normalize-space(),'Remove')]");
        List<WebElement> btns = driver.findElements(removeBtn);
        if (btns.isEmpty()) return false;
        jsClick(btns.get(0));
        sleepMs(700);
        return true;
    }

    // ==================== Modals & Feedback ====================

    public boolean isModalVisible() {
        for (WebElement el : driver.findElements(VISIBLE_MODAL)) {
            try {
                if (el.isDisplayed()) return true;
            } catch (Exception ignore) {}
        }
        return false;
    }

    public String getVisibleModalTitle() {
        for (WebElement el : driver.findElements(MODAL_TITLE)) {
            try {
                if (el.isDisplayed()) {
                    String txt = el.getText().trim();
                    if (!txt.isEmpty()) return txt;
                }
            } catch (Exception ignore) {}
        }
        return "";
    }

    public void clickModalButton(String buttonText) {
        By btn = By.xpath(
                "//div[contains(@class,'ant-modal-wrap') and not(contains(@style,'display: none'))]//button[contains(normalize-space(),'" + buttonText + "')]");
        for (WebElement el : driver.findElements(btn)) {
            try {
                if (el.isDisplayed()) {
                    jsClick(el);
                    sleepMs(800);
                    return;
                }
            } catch (Exception ignore) {}
        }
        WebElement el = shortWait(10).until(ExpectedConditions.elementToBeClickable(btn));
        jsClick(el);
        sleepMs(800);
    }

    public void closeVisibleModal() {
        boolean closed = false;
        for (WebElement btn : driver.findElements(MODAL_CLOSE_BTN)) {
            try {
                if (btn.isDisplayed()) {
                    jsClick(btn);
                    closed = true;
                }
            } catch (Exception ignore) {}
        }
        if (!closed) {
            new Actions(driver).sendKeys(Keys.ESCAPE).perform();
        }
        sleepMs(600);
    }

    public String getVisibleFeedbackText() {
        StringBuilder sb = new StringBuilder();
        for (WebElement el : driver.findElements(TOAST_OR_ALERT)) {
            try {
                if (el.isDisplayed()) {
                    String t = el.getText().trim();
                    if (!t.isEmpty()) {
                        if (sb.length() > 0) sb.append(" | ");
                        sb.append(t);
                    }
                }
            } catch (Exception ignore) {}
        }
        return sb.toString();
    }

    public boolean hasNoJsAlertAndNoServerCrash() {
        try {
            driver.switchTo().alert().dismiss();
            return false; // Unexpected JS alert triggered (XSS!)
        } catch (Exception expectedNoAlert) {
            // No alert present -> safe
        }
        String src = driver.getPageSource().toLowerCase();
        return !src.contains("whitelabel error page") && !src.contains("http status 500") && !src.contains("internal server error");
    }

    public boolean isOnLoginPage() {
        String url = driver.getCurrentUrl().toLowerCase();
        return url.contains("login") || !driver.findElements(By.xpath("//input[@type='password']")).isEmpty();
    }

    public void refreshPage() {
        driver.navigate().refresh();
        waitForPageReady();
        sleepMs(1800);
    }
}
