package com.egypt.page;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.egypt.utills.BaseClass;
import com.egypt.utills.ConfigReader;

/**
 * Page Object for Create Order -> Order Lab (/patient/search-select?source=OE_LABORDER,
 * /lab/oe-order?pid=...&action=new, and /lab/oe-order-list).
 * Uses strict WebDriverWait + ExpectedConditions (zero Thread.sleep) and prioritizes By.id / CSS selectors.
 */
public class OrderLabPage extends BaseClass {

    public static final String PATIENT_SEARCH_PATH = "/patient/search-select?source=OE_LABORDER";
    public static final String ORDER_ENTRY_PATH = "/lab/oe-order";
    public static final String ORDER_LIST_PATH = "/lab/oe-order-list";

    // ---------- Patient Search (/patient/search-select?source=OE_LABORDER) ----------
    private static final By PATIENT_ID_INPUT = By.id("pid");
    private static final By PATIENT_FIRST_NAME_INPUT = By.id("pfnme");
    private static final By PATIENT_SEARCH_BTN = By.cssSelector("button[type='submit']");
    private static final By TABLE_ROWS = By.cssSelector("tr.ant-table-row");
    private static final By LOADING_SPINNER = By.cssSelector(".ant-spin-spinning");

    // ---------- Lab Order Main Page (/lab/oe-order) ----------
    private static final By DIAG_1_INPUT = By.id("diag1");
    private static final By ICD_BUTTONS = By.cssSelector("button.lab-diag-icd-btn");
    private static final By MAIN_SELECTS = By.cssSelector("main .ant-select");
    private static final By SEARCH_LAB_BTN = By.xpath("//button[contains(normalize-space(),'Search Lab')]");
    private static final By NOTES_TEXTAREA = By.cssSelector("main textarea");
    private static final By EDUCATION_BTN = By.xpath("//button[normalize-space()='Patient Education Material']");
    private static final By CHECK_RULES_BTN = By.xpath("//button[normalize-space()='Check Rules']");
    private static final By AI_RULES_BTN = By.xpath("//button[normalize-space()='AI Rules Check']");
    private static final By SEND_ORDER_BTN = By.xpath("//button[normalize-space()='Send Order to Lab']");
    private static final By ATTACH_BTN = By.xpath("//button[normalize-space()='Attach']");
    private static final By CANCEL_BTN = By.xpath("//button[normalize-space()='Cancel']");

    // ---------- Modals, Dropdowns & Feedback ----------
    private static final By VISIBLE_MODAL_WRAP = By.xpath("//div[contains(@class,'ant-modal-wrap') and not(contains(@style,'display: none'))]");
    private static final By VISIBLE_MODAL_CONTENT = By.xpath("(//div[contains(@class,'ant-modal-wrap') and not(contains(@style,'display: none'))]//div[contains(@class,'ant-modal-content')])[last()]");
    private static final By OPEN_DROPDOWN = By.cssSelector(".ant-select-dropdown:not(.ant-select-dropdown-hidden)");
    private static final By OPEN_DROPDOWN_OPTIONS = By.cssSelector(".ant-select-dropdown:not(.ant-select-dropdown-hidden) .ant-select-item-option");
    private static final By TOAST_OR_ALERT = By.cssSelector(".ant-message-notice-content, .ant-notification-notice, .ant-alert");

    private final WebDriver driver;
    private final WebDriverWait wait;

    public OrderLabPage(WebDriver driver) {
        if (driver == null) {
            throw new IllegalArgumentException("WebDriver is NULL. Initialize driver before creating OrderLabPage.");
        }
        this.driver = driver;
        int timeout = Math.max(15, ConfigReader.getInt("wait.explicit"));
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(timeout));
    }

    // ==================== Internal Wait & Interaction Helpers ====================

    private JavascriptExecutor js() {
        return (JavascriptExecutor) driver;
    }

    private void scrollCenter(WebElement element) {
        js().executeScript("arguments[0].scrollIntoView({behavior:'instant', block:'center', inline:'nearest'});", element);
    }

    private void safeClick(WebElement el) {
        wait.until(ExpectedConditions.visibilityOf(el));
        scrollCenter(el);
        try {
            el.click();
        } catch (ElementClickInterceptedException e) {
            jsClick(el);
        }
    }

    private void safeClick(By locator) {
        WebElement el = wait.until(ExpectedConditions.elementToBeClickable(locator));
        safeClick(el);
    }

    private void waitForSpinnerToFinish() {
        try {
            wait.until(ExpectedConditions.invisibilityOfElementLocated(LOADING_SPINNER));
        } catch (Exception ignored) {
            // Fast responses may not display spinner
        }
    }

    private void waitForModalToClose() {
        wait.until(d -> d.findElements(VISIBLE_MODAL_WRAP).isEmpty());
    }

    public boolean isAnyModalOpen() {
        return !driver.findElements(VISIBLE_MODAL_WRAP).isEmpty();
    }

    public String getVisibleModalText() {
        List<WebElement> modals = driver.findElements(VISIBLE_MODAL_CONTENT);
        return modals.isEmpty() ? "" : modals.get(modals.size() - 1).getText().trim();
    }

    public void closeVisibleModal() {
        By closeBtn = By.xpath(
                "(//div[contains(@class,'ant-modal-wrap') and not(contains(@style,'display: none'))]"
                        + "//button[normalize-space()='Close' or normalize-space()='Cancel' or contains(@class,'ant-modal-close')])[last()]");
        List<WebElement> closes = driver.findElements(closeBtn);
        if (!closes.isEmpty()) {
            jsClick(closes.get(closes.size() - 1));
            waitForModalToClose();
        }
    }

    public String getVisibleFeedbackMessages() {
        StringBuilder sb = new StringBuilder();
        for (WebElement el : driver.findElements(TOAST_OR_ALERT)) {
            String t = el.getText().trim();
            if (!t.isEmpty()) {
                sb.append(t).append(" | ");
            }
        }
        return sb.toString().trim();
    }

    public String waitForFeedbackMessage() {
        try {
            WebElement msg = new WebDriverWait(driver, Duration.ofSeconds(10))
                    .until(ExpectedConditions.visibilityOfElementLocated(TOAST_OR_ALERT));
            return msg.getText().trim();
        } catch (Exception e) {
            return getVisibleFeedbackMessages();
        }
    }

    public String waitForFeedbackMessageExcluding(String excludedSubstring) {
        try {
            return new WebDriverWait(driver, Duration.ofSeconds(12)).until(d -> {
                for (WebElement el : d.findElements(TOAST_OR_ALERT)) {
                    String t = el.getText().trim();
                    if (!t.isEmpty() && (excludedSubstring == null
                            || !t.toLowerCase().contains(excludedSubstring.toLowerCase()))) {
                        return t;
                    }
                }
                return null;
            });
        } catch (Exception e) {
            return getVisibleFeedbackMessages();
        }
    }

    public boolean isModalAddAttachmentEnabled() {
        By addBtn = By.xpath("//div[contains(@class,'ant-modal-wrap') and not(contains(@style,'display: none'))]//button[normalize-space()='Add']");
        WebElement btn = wait.until(ExpectedConditions.visibilityOfElementLocated(addBtn));
        return btn.isEnabled() && btn.getAttribute("disabled") == null;
    }

    public boolean isSelectedProcedureDiagChecked(String testCode, int oneBasedDiagIndex) {
        By cbLoc = By.xpath(
                "(//tr[contains(@class,'ant-table-row') and .//*[normalize-space()='" + testCode
                        + "']])[last()]//input[@type='checkbox'][" + oneBasedDiagIndex + "]");
        List<WebElement> cbs = driver.findElements(cbLoc);
        if (!cbs.isEmpty()) {
            return cbs.get(0).isSelected();
        }
        return isDiagnosisCheckboxChecked(testCode, oneBasedDiagIndex);
    }

    // ==================== Patient Search (/patient/search-select?source=OE_LABORDER) ====================

    public void openOrderLabPatientSearch(String baseUrl) {
        goToUrl(baseUrl.replaceAll("/$", "") + PATIENT_SEARCH_PATH);
        wait.until(ExpectedConditions.visibilityOfElementLocated(PATIENT_ID_INPUT));
        waitForSpinnerToFinish();
    }

    public void searchPatientById(String patientId) {
        WebElement pid = wait.until(ExpectedConditions.visibilityOfElementLocated(PATIENT_ID_INPUT));
        scrollCenter(pid);
        pid.click();
        pid.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        if (patientId != null && !patientId.isEmpty()) {
            pid.sendKeys(patientId);
        }
        triggerPatientSearchAndWait();
    }

    public void searchPatientByFirstName(String partialFirstName) {
        WebElement pid = wait.until(ExpectedConditions.visibilityOfElementLocated(PATIENT_ID_INPUT));
        pid.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        WebElement fn = wait.until(ExpectedConditions.visibilityOfElementLocated(PATIENT_FIRST_NAME_INPUT));
        scrollCenter(fn);
        fn.click();
        fn.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        if (partialFirstName != null && !partialFirstName.isEmpty()) {
            fn.sendKeys(partialFirstName);
        }
        triggerPatientSearchAndWait();
    }

    private void triggerPatientSearchAndWait() {
        List<WebElement> prev = driver.findElements(TABLE_ROWS);
        WebElement oldFirst = prev.isEmpty() ? null : prev.get(0);
        safeClick(PATIENT_SEARCH_BTN);
        try {
            new WebDriverWait(driver, Duration.ofSeconds(3)).until(ExpectedConditions.or(
                    ExpectedConditions.visibilityOfElementLocated(LOADING_SPINNER),
                    oldFirst != null ? ExpectedConditions.stalenessOf(oldFirst)
                            : ExpectedConditions.presenceOfElementLocated(TABLE_ROWS)));
        } catch (Exception ignored) {
            // Fast response
        }
        waitForSpinnerToFinish();
        wait.until(d -> !d.findElements(TABLE_ROWS).isEmpty()
                || !d.findElements(By.cssSelector(".ant-empty, .ant-table-placeholder")).isEmpty());
    }

    public int getPatientRowCount() {
        return driver.findElements(TABLE_ROWS).size();
    }

    public List<String> getPatientRowTexts() {
        List<String> out = new ArrayList<>();
        for (WebElement row : driver.findElements(TABLE_ROWS)) {
            out.add(row.getText().trim());
        }
        return out;
    }

    public void openPatientFromSearchResults(String patientId) {
        By link = By.xpath("//tr[contains(@class,'ant-table-row')]//*[self::a or self::button][normalize-space()='" + patientId + "']");
        safeClick(link);
        wait.until(ExpectedConditions.urlContains(ORDER_ENTRY_PATH));
        waitForOrderEntryLoaded();
    }

    // ==================== Lab Order Entry (/lab/oe-order) ====================

    public void openOrderEntryDirectly(String baseUrl, String patientId) {
        String url = baseUrl.replaceAll("/$", "") + ORDER_ENTRY_PATH
                + (patientId == null || patientId.isEmpty() ? "?action=new" : "?pid=" + patientId + "&action=new");
        goToUrl(url);
    }

    public void waitForOrderEntryLoaded() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(DIAG_1_INPUT));
        wait.until(ExpectedConditions.visibilityOfElementLocated(SEND_ORDER_BTN));
        waitForSpinnerToFinish();
    }

    public boolean isOrderEntryPageDisplayed() {
        return getApplnUrl().contains(ORDER_ENTRY_PATH)
                && !driver.findElements(DIAG_1_INPUT).isEmpty()
                && !driver.findElements(SEND_ORDER_BTN).isEmpty();
    }

    public String getPageBodyText() {
        return driver.findElement(By.tagName("body")).getText();
    }

    // ==================== Laboratory Selection ====================

    private WebElement labSelectElement() {
        wait.until(d -> d.findElements(MAIN_SELECTS).size() >= 3);
        return driver.findElements(MAIN_SELECTS).get(2);
    }

    public String getSelectedLabText() {
        return labSelectElement().getText().replace("\n", " ").trim();
    }

    public void selectLaboratoryByContains(String labNameFragment) {
        WebElement labSel = labSelectElement();
        scrollCenter(labSel);
        new Actions(driver).moveToElement(labSel).click().perform();
        wait.until(ExpectedConditions.visibilityOfElementLocated(OPEN_DROPDOWN));
        By optLoc = By.xpath(
                "//div[contains(@class,'ant-select-dropdown') and not(contains(@class,'ant-select-dropdown-hidden'))]"
                        + "//div[contains(@class,'ant-select-item-option') and contains(normalize-space(),'" + labNameFragment + "')]");
        for (int attempt = 0; attempt < 3; attempt++) {
            try {
                WebElement opt = wait.until(ExpectedConditions.elementToBeClickable(optLoc));
                jsClick(opt);
                break;
            } catch (StaleElementReferenceException ignored) {
                // Retry on Ant virtual list rerender
            }
        }
        wait.until(ExpectedConditions.invisibilityOfElementLocated(OPEN_DROPDOWN));
        waitForSpinnerToFinish();
    }

    public void openSearchLabModal() {
        safeClick(SEARCH_LAB_BTN);
        wait.until(ExpectedConditions.visibilityOfElementLocated(VISIBLE_MODAL_CONTENT));
    }

    public String searchInLabModal(String labName) {
        openSearchLabModal();
        By labNameInput = By.xpath("(//div[contains(@class,'ant-modal-wrap') and not(contains(@style,'display: none'))]//input)[1]");
        WebElement inp = wait.until(ExpectedConditions.visibilityOfElementLocated(labNameInput));
        inp.click();
        inp.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        if (labName != null && !labName.isEmpty()) {
            inp.sendKeys(labName);
        }
        By submitBtn = By.xpath("//div[contains(@class,'ant-modal-wrap') and not(contains(@style,'display: none'))]//button[normalize-space()='Submit']");
        safeClick(submitBtn);
        waitForSpinnerToFinish();
        return getVisibleModalText();
    }

    // ==================== Diagnosis / ICD Selection ====================

    public void openIcdModalForSlot(int zeroBasedSlot) {
        wait.until(d -> d.findElements(ICD_BUTTONS).size() > zeroBasedSlot);
        WebElement btn = driver.findElements(ICD_BUTTONS).get(zeroBasedSlot);
        safeClick(btn);
    }

    public boolean waitForIcdModalVisible() {
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(VISIBLE_MODAL_CONTENT));
            return getVisibleModalText().toUpperCase().contains("ICD");
        } catch (Exception e) {
            return false;
        }
    }

    public String searchInOpenIcdModal(String codeQuery) {
        By searchInput = By.xpath("//div[contains(@class,'ant-modal-wrap') and not(contains(@style,'display: none'))]//input[@placeholder='Search...']");
        WebElement inp = wait.until(ExpectedConditions.visibilityOfElementLocated(searchInput));
        inp.click();
        inp.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        if (codeQuery != null && !codeQuery.isEmpty()) {
            inp.sendKeys(codeQuery);
        }
        By searchBtn = By.xpath("//div[contains(@class,'ant-modal-wrap') and not(contains(@style,'display: none'))]//button[normalize-space()='Search']");
        safeClick(searchBtn);
        waitForSpinnerToFinish();
        return getVisibleModalText();
    }

    public int getIcdModalRowCount() {
        By rows = By.xpath("//div[contains(@class,'ant-modal-wrap') and not(contains(@style,'display: none'))]//tr[contains(@class,'ant-table-row')]");
        return driver.findElements(rows).size();
    }

    public void selectIcdCodeForSlot(int zeroBasedSlot, String icdCode) {
        openIcdModalForSlot(zeroBasedSlot);
        wait.until(ExpectedConditions.visibilityOfElementLocated(VISIBLE_MODAL_CONTENT));
        By codeLink = By.xpath(
                "//div[contains(@class,'ant-modal-wrap') and not(contains(@style,'display: none'))]"
                        + "//a[contains(@class,'legacy-test-code-link') and normalize-space()='" + icdCode + "']");
        if (driver.findElements(codeLink).isEmpty()) {
            searchInOpenIcdModal(icdCode);
        }
        WebElement link = wait.until(ExpectedConditions.elementToBeClickable(codeLink));
        jsClick(link);
        waitForModalToClose();
        wait.until(d -> icdCode.equals(getDiagnosisValue(zeroBasedSlot + 1)));
    }

    public String getDiagnosisValue(int oneBasedSlot) {
        WebElement inp = wait.until(ExpectedConditions.presenceOfElementLocated(By.id("diag" + oneBasedSlot)));
        String val = inp.getDomProperty("value");
        return val == null ? "" : val.trim();
    }

    public void clearDiagnosisSlot(int oneBasedSlot) {
        WebElement inp = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("diag" + oneBasedSlot)));
        scrollCenter(inp);
        inp.click();
        inp.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        inp.sendKeys(Keys.TAB);
        wait.until(d -> getDiagnosisValue(oneBasedSlot).isEmpty());
    }

    public void enterNotesToLab(String notes) {
        WebElement ta = wait.until(ExpectedConditions.visibilityOfElementLocated(NOTES_TEXTAREA));
        scrollCenter(ta);
        ta.click();
        ta.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        ta.sendKeys(notes);
    }

    public String getNotesToLabValue() {
        WebElement ta = wait.until(ExpectedConditions.presenceOfElementLocated(NOTES_TEXTAREA));
        String v = ta.getDomProperty("value");
        return v == null ? "" : v;
    }

    // ==================== Available Tests, Diagnosis Checkbox & Selected Procedures ====================

    private WebElement diagnosisCheckboxForCode(String testCode, int oneBasedDiagIndex) {
        By cbLocator = By.xpath(
                "(//tr[contains(@class,'ant-table-row') and .//a[normalize-space()='" + testCode
                        + "']]//input[contains(@class,'lab-diag-native-checkbox')])[" + oneBasedDiagIndex + "]");
        return wait.until(ExpectedConditions.presenceOfElementLocated(cbLocator));
    }

    public boolean isDiagnosisCheckboxChecked(String testCode, int oneBasedDiagIndex) {
        return diagnosisCheckboxForCode(testCode, oneBasedDiagIndex).isSelected();
    }

    public void toggleDiagnosisCheckboxForTest(String testCode, int oneBasedDiagIndex) {
        WebElement cb = diagnosisCheckboxForCode(testCode, oneBasedDiagIndex);
        wait.until(d -> cb.isEnabled());
        boolean before = cb.isSelected();
        scrollCenter(cb);
        jsClick(cb);
        wait.until(d -> diagnosisCheckboxForCode(testCode, oneBasedDiagIndex).isSelected() != before);
    }

    public void clickTestCodeLink(String testCode) {
        By link = By.xpath("//a[contains(@class,'legacy-test-code-link') and normalize-space()='" + testCode + "']");
        WebElement el = wait.until(ExpectedConditions.presenceOfElementLocated(link));
        scrollCenter(el);
        jsClick(el);
    }

    public void associateDiagnosisAndAddTest(String testCode, int oneBasedDiagIndex) {
        if (!isDiagnosisCheckboxChecked(testCode, oneBasedDiagIndex)) {
            toggleDiagnosisCheckboxForTest(testCode, oneBasedDiagIndex);
        }
        clickTestCodeLink(testCode);
        wait.until(d -> getSelectedProceduresSectionText().contains(testCode));
    }

    public String getSelectedProceduresSectionText() {
        String text = (String) js().executeScript(
                "var t = document.body.innerText; var i = t.indexOf('Selected Procedures List');"
                        + "return i >= 0 ? t.slice(i, i + 800) : '';");
        return text == null ? "" : text;
    }

    // ==================== Patient Education Material, Check Rules, AI Rules Check ====================

    public void clickPatientEducationMaterial() {
        safeClick(EDUCATION_BTN);
    }

    public String openPatientEducationMaterialAndRead() {
        clickPatientEducationMaterial();
        wait.until(ExpectedConditions.visibilityOfElementLocated(VISIBLE_MODAL_CONTENT));
        return getVisibleModalText();
    }

    public void clickCheckRules() {
        safeClick(CHECK_RULES_BTN);
    }

    public void clickAiRulesCheck() {
        safeClick(AI_RULES_BTN);
    }

    public String openAiRulesCheckAndRead() {
        clickAiRulesCheck();
        wait.until(ExpectedConditions.or(
                ExpectedConditions.visibilityOfElementLocated(VISIBLE_MODAL_CONTENT),
                ExpectedConditions.visibilityOfElementLocated(TOAST_OR_ALERT)));
        return isAnyModalOpen() ? getVisibleModalText() : getVisibleFeedbackMessages();
    }

    // ==================== Attachment Modal ====================

    public void openAttachModal() {
        safeClick(ATTACH_BTN);
        wait.until(ExpectedConditions.visibilityOfElementLocated(VISIBLE_MODAL_CONTENT));
    }

    public void clickModalAddAttachment() {
        By addBtn = By.xpath("//div[contains(@class,'ant-modal-wrap') and not(contains(@style,'display: none'))]//button[normalize-space()='Add']");
        safeClick(addBtn);
    }

    public void uploadFileInAttachModal(String absoluteFilePath) {
        By fileInput = By.xpath("//div[contains(@class,'ant-modal-wrap') and not(contains(@style,'display: none'))]//input[@type='file']");
        WebElement inp = wait.until(ExpectedConditions.presenceOfElementLocated(fileInput));
        inp.sendKeys(absoluteFilePath);
        clickModalAddAttachment();
    }

    // ==================== Send Order to Lab, Scroll, Session & Failure Simulation ====================

    public void clickSendOrderToLab() {
        safeClick(SEND_ORDER_BTN);
    }

    public void clickSendOrderRepeatedly(int times) {
        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(SEND_ORDER_BTN));
        scrollCenter(btn);
        for (int i = 0; i < times; i++) {
            jsClick(btn);
        }
    }

    public void scrollPageDownAndUp() {
        js().executeScript("window.scrollTo(0, document.body.scrollHeight);");
        js().executeScript("window.scrollTo(0, 0);");
    }

    public void expireSessionStorageAndCookies() {
        js().executeScript("window.localStorage.clear(); window.sessionStorage.clear();");
        driver.manage().deleteAllCookies();
    }

    public void enableSimulatedLabSave500Error() {
        js().executeScript(
                "window.__origXhrOpen = XMLHttpRequest.prototype.open;"
                        + "window.__origXhrSend = XMLHttpRequest.prototype.send;"
                        + "XMLHttpRequest.prototype.open = function(m, u) { this.__url = u; return window.__origXhrOpen.apply(this, arguments); };"
                        + "XMLHttpRequest.prototype.send = function() {"
                        + "  if (this.__url && this.__url.includes('/lab/order/save')) {"
                        + "    Object.defineProperty(this, 'status', { value: 500 });"
                        + "    Object.defineProperty(this, 'readyState', { value: 4 });"
                        + "    Object.defineProperty(this, 'responseText', { value: JSON.stringify({success:false, message:'Simulated 500 Service Unavailable'}) });"
                        + "    setTimeout(() => { if (this.onreadystatechange) this.onreadystatechange(); if (this.onload) this.onload(); if (this.onloadend) this.onloadend(); }, 50);"
                        + "    return;"
                        + "  }"
                        + "  return window.__origXhrSend.apply(this, arguments);"
                        + "};");
    }

    public void disableSimulatedLabSave500Error() {
        js().executeScript(
                "if (window.__origXhrOpen) XMLHttpRequest.prototype.open = window.__origXhrOpen;"
                        + "if (window.__origXhrSend) XMLHttpRequest.prototype.send = window.__origXhrSend;");
    }

    public void openLabOrderList(String baseUrl) {
        goToUrl(baseUrl.replaceAll("/$", "") + ORDER_LIST_PATH);
        wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//h2[contains(normalize-space(),'Lab Order List')]")));
        waitForSpinnerToFinish();
    }
}
