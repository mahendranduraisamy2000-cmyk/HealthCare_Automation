package com.egypt.page;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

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
 * Page Object for Order Imaging:
 * - /patient/search-select?source=OE_IMAGEORDER
 * - /imaging/oe-order?pid=...&action=new
 * - /imaging/oe-order-list
 * - /imaging/oe-order-details?laborderid=...
 *
 * Strictly uses WebDriverWait + ExpectedConditions (zero Thread.sleep) and prioritizes By.id / CSS selectors.
 */
public class OrderImagingPage extends BaseClass {

    public static final String PATIENT_SEARCH_PATH = "/patient/search-select?source=OE_IMAGEORDER";
    public static final String ORDER_ENTRY_PATH = "/imaging/oe-order";
    public static final String ORDER_LIST_PATH = "/imaging/oe-order-list";
    public static final String ORDER_DETAILS_PATH = "/imaging/oe-order-details";

    private static final Pattern ORDER_ID_PATTERN = Pattern.compile("Order\\s*#?\\s*:?\\s*(\\d+)", Pattern.CASE_INSENSITIVE);

    // ---------- Patient Search ----------
    private static final By PATIENT_ID_INPUT = By.id("pid");
    private static final By PATIENT_FIRST_NAME_INPUT = By.id("pfnme");
    private static final By PATIENT_SEARCH_BTN = By.cssSelector("button[type='submit']");
    private static final By TABLE_ROWS = By.cssSelector("tr.ant-table-row");
    private static final By LOADING_SPINNER = By.cssSelector(".ant-spin-spinning");

    // ---------- Imaging Order Entry (/imaging/oe-order) ----------
    private static final By DIAG_1_INPUT = By.id("diag1");
    private static final By ICD_BUTTONS = By.cssSelector("button.lab-diag-icd-btn");
    private static final By MAIN_SELECTS = By.cssSelector("main .ant-select");
    private static final By CHECK_RULES_BTN = By.xpath("//button[normalize-space()='Check Rules']");
    private static final By AI_RULES_BTN = By.xpath("//button[normalize-space()='AI Rules Check']");
    private static final By SEND_ORDER_BTN = By.xpath("//button[normalize-space()='Send Order']");
    private static final By ATTACH_BTN = By.xpath("//button[normalize-space()='Attach']");

    // ---------- Modals, Dropdowns & Feedback ----------
    private static final By VISIBLE_MODAL_WRAP = By.xpath("//div[contains(@class,'ant-modal-wrap') and not(contains(@style,'display: none'))]");
    private static final By VISIBLE_MODAL_CONTENT = By.xpath("(//div[contains(@class,'ant-modal-wrap') and not(contains(@style,'display: none'))]//div[contains(@class,'ant-modal-content')])[last()]");
    private static final By OPEN_DROPDOWN = By.cssSelector(".ant-select-dropdown:not(.ant-select-dropdown-hidden)");
    private static final By TOAST_OR_ALERT = By.cssSelector(".ant-message-notice-content, .ant-notification-notice, .ant-alert");

    private final WebDriver driver;
    private final WebDriverWait wait;

    public OrderImagingPage(WebDriver driver) {
        if (driver == null) {
            throw new IllegalArgumentException("WebDriver is NULL. Initialize driver before creating OrderImagingPage.");
        }
        this.driver = driver;
        int timeout = Math.max(15, ConfigReader.getInt("wait.explicit"));
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(timeout));
    }

    // ==================== Internal Helpers ====================

    private JavascriptExecutor js() {
        return (JavascriptExecutor) driver;
    }

    private void scrollCenter(WebElement el) {
        js().executeScript("arguments[0].scrollIntoView({behavior:'instant', block:'center', inline:'nearest'});", el);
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
            // Fast response without visible spinner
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
            WebElement msg = new WebDriverWait(driver, Duration.ofSeconds(12))
                    .until(ExpectedConditions.visibilityOfElementLocated(TOAST_OR_ALERT));
            return msg.getText().trim();
        } catch (Exception e) {
            return getVisibleFeedbackMessages();
        }
    }

    public String waitForFeedbackMessageExcluding(String excludedSubstring) {
        try {
            return new WebDriverWait(driver, Duration.ofSeconds(15)).until(d -> {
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

    public String extractOrderId(String feedbackMessage) {
        if (feedbackMessage == null) {
            return "";
        }
        Matcher m = ORDER_ID_PATTERN.matcher(feedbackMessage);
        return m.find() ? m.group(1) : "";
    }

    public String getPageBodyText() {
        return driver.findElement(By.tagName("body")).getText();
    }

    // ==================== Patient Search (/patient/search-select?source=OE_IMAGEORDER) ====================

    public void openImagingPatientSearch(String baseUrl) {
        goToUrl(baseUrl.replaceAll("/$", "") + PATIENT_SEARCH_PATH);
        wait.until(ExpectedConditions.visibilityOfElementLocated(PATIENT_ID_INPUT));
        waitForSpinnerToFinish();
    }

    public boolean arePatientSearchControlsVisible() {
        return !driver.findElements(PATIENT_ID_INPUT).isEmpty()
                && !driver.findElements(PATIENT_FIRST_NAME_INPUT).isEmpty()
                && !driver.findElements(PATIENT_SEARCH_BTN).isEmpty();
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
        for (WebElement r : driver.findElements(TABLE_ROWS)) {
            out.add(r.getText().trim());
        }
        return out;
    }

    public void goToSearchResultPage(int pageNumber) {
        By pageBtn = By.cssSelector(".ant-pagination-item-" + pageNumber);
        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(pageBtn));
        scrollCenter(btn);
        jsClick(btn);
        waitForSpinnerToFinish();
        wait.until(ExpectedConditions.presenceOfElementLocated(
                By.cssSelector(".ant-pagination-item-" + pageNumber + ".ant-pagination-item-active")));
    }

    public boolean isSearchResultPageActive(int pageNumber) {
        return !driver.findElements(
                By.cssSelector(".ant-pagination-item-" + pageNumber + ".ant-pagination-item-active")).isEmpty();
    }

    public void openPatientFromSearchResults(String patientId) {
        By link = By.xpath("//tr[contains(@class,'ant-table-row')]//*[self::a or self::button][normalize-space()='" + patientId + "']");
        safeClick(link);
        wait.until(ExpectedConditions.urlContains(ORDER_ENTRY_PATH));
        waitForOrderEntryLoaded();
    }

    // ==================== Imaging Order Entry (/imaging/oe-order) ====================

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

    private WebElement providerSelectElement() {
        wait.until(d -> d.findElements(MAIN_SELECTS).size() >= 3);
        return driver.findElements(MAIN_SELECTS).get(2);
    }

    public String getSelectedProviderText() {
        return providerSelectElement().getText().replace("\n", " ").trim();
    }

    public void selectImagingProvider(String providerNameFragment) {
        WebElement sel = providerSelectElement();
        scrollCenter(sel);
        new Actions(driver).moveToElement(sel).click().perform();
        wait.until(ExpectedConditions.visibilityOfElementLocated(OPEN_DROPDOWN));
        By optLoc = By.xpath(
                "//div[contains(@class,'ant-select-dropdown') and not(contains(@class,'ant-select-dropdown-hidden'))]"
                        + "//div[contains(@class,'ant-select-item-option') and contains(normalize-space(),'" + providerNameFragment + "')]");
        for (int attempt = 0; attempt < 3; attempt++) {
            try {
                WebElement opt = wait.until(ExpectedConditions.elementToBeClickable(optLoc));
                jsClick(opt);
                break;
            } catch (StaleElementReferenceException ignored) {
                // Retry on Ant virtual dropdown rerender
            }
        }
        wait.until(ExpectedConditions.invisibilityOfElementLocated(OPEN_DROPDOWN));
        waitForSpinnerToFinish();
    }

    // ==================== ICD / Diagnosis ====================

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

    public int getIcdModalRowCount() {
        By rows = By.xpath("//div[contains(@class,'ant-modal-wrap') and not(contains(@style,'display: none'))]//tr[contains(@class,'ant-table-row')]");
        return driver.findElements(rows).size();
    }

    public void searchInOpenIcdModal(String codeQuery) {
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
    }

    public void selectIcdCodeForSlot(int zeroBasedSlot, String icdCode) {
        openIcdModalForSlot(zeroBasedSlot);
        wait.until(ExpectedConditions.visibilityOfElementLocated(VISIBLE_MODAL_CONTENT));
        waitForSpinnerToFinish();
        By anyModalRow = By.xpath("//div[contains(@class,'ant-modal-wrap') and not(contains(@style,'display: none'))]//tr[contains(@class,'ant-table-row')]");
        try {
            new WebDriverWait(driver, Duration.ofSeconds(8)).until(ExpectedConditions.presenceOfElementLocated(anyModalRow));
        } catch (Exception ignored) {
            // Fall through to search
        }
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

    // ==================== Procedures & Diagnosis Checkboxes ====================

    public int getAvailableProcedureCount() {
        return driver.findElements(By.cssSelector("a.legacy-test-code-link")).size();
    }

    private WebElement diagnosisCheckboxForProcedure(String procedureCode, int oneBasedDiagIndex) {
        By cbLocator = By.xpath(
                "(//tr[contains(@class,'ant-table-row') and .//a[normalize-space()='" + procedureCode
                        + "']]//input[@type='checkbox'])[" + oneBasedDiagIndex + "]");
        return wait.until(ExpectedConditions.presenceOfElementLocated(cbLocator));
    }

    public boolean isDiagnosisCheckboxChecked(String procedureCode, int oneBasedDiagIndex) {
        return diagnosisCheckboxForProcedure(procedureCode, oneBasedDiagIndex).isSelected();
    }

    public void setDiagnosisCheckboxForProcedure(String procedureCode, int oneBasedDiagIndex, boolean shouldBeChecked) {
        WebElement cb = diagnosisCheckboxForProcedure(procedureCode, oneBasedDiagIndex);
        wait.until(d -> cb.isEnabled());
        if (cb.isSelected() != shouldBeChecked) {
            scrollCenter(cb);
            jsClick(cb);
            wait.until(d -> diagnosisCheckboxForProcedure(procedureCode, oneBasedDiagIndex).isSelected() == shouldBeChecked);
        }
    }

    public void clickProcedureCodeLink(String procedureCode) {
        By link = By.xpath("//a[contains(@class,'legacy-test-code-link') and normalize-space()='" + procedureCode + "']");
        WebElement el = wait.until(ExpectedConditions.presenceOfElementLocated(link));
        scrollCenter(el);
        jsClick(el);
    }

    public void associateDiagnosisAndAddProcedure(String procedureCode, int... oneBasedDiagSlots) {
        for (int slot : oneBasedDiagSlots) {
            setDiagnosisCheckboxForProcedure(procedureCode, slot, true);
        }
        clickProcedureCodeLink(procedureCode);
        wait.until(d -> getSelectedProceduresSectionText().contains(procedureCode));
    }

    public String getSelectedProceduresSectionText() {
        String text = (String) js().executeScript(
                "var t = document.body.innerText; var i = t.indexOf('Selected Procedures List');"
                        + "return i >= 0 ? t.slice(i, i + 900) : '';");
        return text == null ? "" : text;
    }

    // ==================== Check Rules, AI Rules Check & Attachment ====================

    public boolean isCheckRulesButtonVisible() {
        return !driver.findElements(CHECK_RULES_BTN).isEmpty() && driver.findElement(CHECK_RULES_BTN).isDisplayed();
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

    public void openAttachModal() {
        safeClick(ATTACH_BTN);
        wait.until(ExpectedConditions.visibilityOfElementLocated(VISIBLE_MODAL_CONTENT));
    }

    public boolean isAttachFileInputAvailable() {
        By fileInput = By.xpath("//div[contains(@class,'ant-modal-wrap') and not(contains(@style,'display: none'))]//input[@type='file']");
        return !driver.findElements(fileInput).isEmpty();
    }

    public void chooseFileInAttachModalWithoutAdd(String absoluteFilePath) {
        By fileInput = By.xpath("//div[contains(@class,'ant-modal-wrap') and not(contains(@style,'display: none'))]//input[@type='file']");
        WebElement inp = wait.until(ExpectedConditions.presenceOfElementLocated(fileInput));
        inp.sendKeys(absoluteFilePath);
    }

    public void clickModalAddAttachment() {
        By addBtn = By.xpath("//div[contains(@class,'ant-modal-wrap') and not(contains(@style,'display: none'))]//button[normalize-space()='Add']");
        safeClick(addBtn);
    }

    public void uploadFileInAttachModal(String absoluteFilePath) {
        chooseFileInAttachModalWithoutAdd(absoluteFilePath);
        clickModalAddAttachment();
    }

    public int getAttachmentModalRowCount() {
        By rows = By.xpath("//div[contains(@class,'ant-modal-wrap') and not(contains(@style,'display: none'))]//tr[contains(@class,'ant-table-row')]");
        return driver.findElements(rows).size();
    }

    // ==================== Send Order, Order List, Order Details & Skip Approval ====================

    public void clickSendOrder() {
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

    public void openImagingOrderList(String baseUrl) {
        goToUrl(baseUrl.replaceAll("/$", "") + ORDER_LIST_PATH);
        wait.until(ExpectedConditions.presenceOfElementLocated(
                By.xpath("//*[self::h1 or self::h2 or self::h3][contains(normalize-space(),'Image Order List')]")));
        waitForSpinnerToFinish();
    }

    public int getOrderListRowCount() {
        return driver.findElements(TABLE_ROWS).size();
    }

    public String getOrderListRowText(String orderId) {
        By rowLoc = By.xpath("//tr[contains(@class,'ant-table-row') and .//*[contains(normalize-space(),'" + orderId + "')]]");
        List<WebElement> rows = driver.findElements(rowLoc);
        return rows.isEmpty() ? "" : rows.get(0).getText().replace("\n", " | ").trim();
    }

    public void openOrderDetailsByOrderId(String baseUrl, String orderId) {
        By orderLink = By.xpath("//tr[contains(@class,'ant-table-row')]//a[normalize-space()='" + orderId + "']");
        if (!driver.findElements(orderLink).isEmpty()) {
            safeClick(orderLink);
        } else {
            goToUrl(baseUrl.replaceAll("/$", "") + ORDER_DETAILS_PATH + "?laborderid=" + orderId);
        }
        wait.until(ExpectedConditions.urlContains(ORDER_DETAILS_PATH));
        wait.until(ExpectedConditions.presenceOfElementLocated(
                By.xpath("//*[contains(normalize-space(),'Scan Order Details')]")));
        waitForSpinnerToFinish();
    }

    public void clickCloseOnOrderDetails() {
        By closeBtn = By.xpath("(//main//button[normalize-space()='Close'])[1]");
        safeClick(closeBtn);
        wait.until(ExpectedConditions.urlContains(ORDER_LIST_PATH));
        waitForSpinnerToFinish();
        wait.until(ExpectedConditions.presenceOfElementLocated(TABLE_ROWS));
    }

    public boolean hasSkipApprovalForOrder(String orderId) {
        By skipBtn = By.xpath("//tr[contains(@class,'ant-table-row') and .//*[contains(normalize-space(),'" + orderId
                + "')]]//button[normalize-space()='Skip Approval']");
        return !driver.findElements(skipBtn).isEmpty();
    }

    public String clickSkipApprovalForOrder(String orderId) {
        By skipBtn = By.xpath("//tr[contains(@class,'ant-table-row') and .//*[contains(normalize-space(),'" + orderId
                + "')]]//button[normalize-space()='Skip Approval']");
        safeClick(skipBtn);
        // Handle confirmation modal/popover if presented
        By confirmBtn = By.xpath(
                "//div[contains(@class,'ant-modal-wrap') and not(contains(@style,'display: none'))]"
                        + "//button[normalize-space()='OK' or normalize-space()='Yes' or normalize-space()='Confirm' or contains(normalize-space(),'Skip')] | "
                        + "//div[contains(@class,'ant-popover') and not(contains(@class,'ant-popover-hidden'))]"
                        + "//button[normalize-space()='OK' or normalize-space()='Yes' or normalize-space()='Confirm']");
        try {
            WebElement ok = new WebDriverWait(driver, Duration.ofSeconds(3))
                    .until(ExpectedConditions.elementToBeClickable(confirmBtn));
            jsClick(ok);
        } catch (Exception ignored) {
            // Direct action without confirmation popover
        }
        String feedback = waitForFeedbackMessage();
        waitForSpinnerToFinish();
        return feedback;
    }

    public boolean isAnySkipApprovalButtonVisible() {
        return !driver.findElements(By.xpath("//button[normalize-space()='Skip Approval']")).isEmpty();
    }
}
