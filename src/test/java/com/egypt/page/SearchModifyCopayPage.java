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
 * Page Object Model for Search Patient Pay / Co-Pay (/copay/search)
 * and Modify Copay (/copay/{id}/modify).
 * Reuses existing BaseClass methods without modifying BaseClass.java.
 */
public class SearchModifyCopayPage extends BaseClass {

    // ==================== Navigation ====================
    private static final By COPAY_SEARCH_NAV_LINK = By.xpath("//a[contains(@href,'/copay/search')]");

    // ==================== Search Patient Pay / Co-Pay (/copay/search) ====================
    private static final By SEARCH_HEADING = By.xpath("//h2[contains(normalize-space(),'Search Patient Pay')]");
    private static final By SEARCH_COPAY_ID_INPUT = By.id("ppid");
    private static final By SEARCH_FIRST_NAME_INPUT = By.id("pfnm");
    private static final By SEARCH_LAST_NAME_INPUT = By.id("plnm");
    private static final By SEARCH_FROM_DATE_INPUT = By.id("startDate");
    private static final By SEARCH_TO_DATE_INPUT = By.id("endDate");
    private static final By SEARCH_SUBMIT_BTN = By.xpath("//button[@type='submit' and contains(normalize-space(),'Submit')]");
    private static final By SEARCH_CLEAR_BTN = By.xpath("//button[@type='button' and contains(normalize-space(),'Clear')]");
    private static final By SEARCH_CANCEL_BTN = By.xpath("//button[@type='button' and contains(normalize-space(),'Cancel')]");
    private static final By SEARCH_GOBACK_BTN = By.xpath("//button[@type='button' and contains(normalize-space(),'Go Back')]");
    private static final By TABLE_SEARCH_INPUT = By.xpath("//input[contains(@placeholder,'Search patient pay')]");
    private static final By TABLE_HEADERS = By.xpath("//div[contains(@class,'ant-table')]//thead//th");
    private static final By TABLE_ROWS = By.xpath(
            "//div[contains(@class,'ant-table')]//tbody//tr[not(contains(@class,'ant-table-placeholder')) and not(contains(@class,'ant-table-measure-row'))]");

    // ==================== Modify Copay (/copay/{id}/modify) ====================
    private static final By MODIFY_HEADING = By.xpath("//h2[contains(normalize-space(),'Modify Copay')]");
    private static final By PATIENT_ID_INPUT = By.id("pid");
    private static final By PATIENT_NAME_INPUT = By.id("patientName");
    private static final By PHYSICIAN_SELECT = By.xpath("//input[@id='doid']/ancestor::div[contains(@class,'ant-select')][1]");
    private static final By LOCATION_SELECT = By.xpath("//input[@id='oid']/ancestor::div[contains(@class,'ant-select')][1]");
    private static final By INSURANCE_SELECT = By.xpath("//input[@id='insno']/ancestor::div[contains(@class,'ant-select')][1]");
    private static final By COPAY_AMT_INPUT = By.id("coamt");
    private static final By AMOUNT_PAID_INPUT = By.id("pamt");
    private static final By SERVICE_DATE_INPUT = By.id("servicedate");
    private static final By DEPOSIT_DATE_INPUT = By.id("depdate");
    private static final By FILE_REF_INPUT = By.id("filereff");

    // Payment Type radios (C=Copay, O=Other Payment, B=Copay & Other Payment)
    private static final By PAYTYPE_COPAY = By.cssSelector("input[name='paytype'][value='C']");
    private static final By PAYTYPE_OTHER = By.cssSelector("input[name='paytype'][value='O']");
    private static final By PAYTYPE_BOTH = By.cssSelector("input[name='paytype'][value='B']");

    // Mode of Payment radios (Cash, Check, Credit)
    private static final By MODE_CASH = By.cssSelector("input[name='mode'][value='Cash']");
    private static final By MODE_CHECK = By.cssSelector("input[name='mode'][value='Check']");
    private static final By MODE_CREDIT = By.cssSelector("input[name='mode'][value='Credit']");

    // Conditional Check & Credit Card inputs
    private static final By CHECK_NO_INPUT = By.id("chqno");
    private static final By CHECK_DATE_INPUT = By.id("checkdate");
    private static final By BANK_ISSUED_INPUT = By.id("issbnk");
    private static final By CREDIT_CARD_INPUT = By.id("ccno");
    private static final By EXP_DATE_INPUT = By.id("expdate");
    private static final By CREDIT_CARD_TYPE_SELECT = By.xpath("//input[@id='cctype']/ancestor::div[contains(@class,'ant-select')][1]");

    private static final By PAYMENT_DATE_INPUT = By.id("paymentdate");
    private static final By REMARKS_TEXTAREA = By.id("rem");

    private static final By ATTACHMENT_BTN = By.xpath("//button[contains(normalize-space(),'Attachment')]");
    private static final By COMMENTS_BTN = By.xpath("//button[normalize-space()='comments']");
    private static final By ADD_REMARK_BTN = By.xpath("//button[normalize-space()='Add']");
    private static final By MODIFY_SUBMIT_BTN = By.xpath("//button[@type='submit' and contains(normalize-space(),'Submit')]");
    private static final By MODIFY_CLEAR_BTN = By.xpath("//button[@type='button' and contains(normalize-space(),'Clear')]");
    private static final By MODIFY_CANCEL_BTN = By.xpath("//button[@type='button' and contains(normalize-space(),'Cancel')]");
    private static final By MODIFY_GOBACK_BTN = By.xpath("//button[@type='button' and contains(normalize-space(),'Go Back')]");

    private static final By VISIBLE_MODAL = By.xpath(
            "//div[contains(@class,'ant-modal-wrap') and not(contains(@style,'display: none'))]//div[contains(@class,'ant-modal-content')]");
    private static final By MODAL_CLOSE_BTN = By.xpath(
            "//div[contains(@class,'ant-modal-wrap') and not(contains(@style,'display: none'))]//button[contains(@class,'ant-modal-close')]");
    private static final By FEEDBACK_ELEMENTS = By.cssSelector(
            ".ant-message-notice-content, .ant-notification-notice, .ant-form-item-explain-error, .ant-alert-message");

    public SearchModifyCopayPage(WebDriver webDriver) {
        PageFactory.initElements(webDriver, this);
    }

    private WebDriverWait waitFor(int seconds) {
        return new WebDriverWait(driver, Duration.ofSeconds(seconds));
    }

    private void sleepMs(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private void scrollAndJsClick(WebElement el) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", el);
        jsClick(el);
    }

    private void clearAndType(By locator, String value) {
        WebElement el = waitFor(15).until(ExpectedConditions.presenceOfElementLocated(locator));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", el);
        el = waitFor(15).until(ExpectedConditions.visibilityOfElementLocated(locator));
        scrollAndJsClick(el);
        ((JavascriptExecutor) driver).executeScript("arguments[0].focus();", el);
        el.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        if (value != null && !value.isEmpty()) {
            elementSendKeys(el, value);
        }
    }

    private void dismissOpenDatePickers() {
        try {
            new Actions(driver).sendKeys(Keys.ESCAPE).perform();
        } catch (Exception ignore) {}
        try {
            ((JavascriptExecutor) driver).executeScript(
                    "if (document.activeElement && document.activeElement.blur) document.activeElement.blur();");
        } catch (Exception ignore) {}
    }

    private void clearAndTypeDate(By locator, String value, boolean pressEnter) {
        WebElement el = waitFor(15).until(ExpectedConditions.presenceOfElementLocated(locator));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", el);
        el = waitFor(15).until(ExpectedConditions.visibilityOfElementLocated(locator));
        scrollAndJsClick(el);
        ((JavascriptExecutor) driver).executeScript("arguments[0].focus();", el);
        el.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        if (value != null && !value.isEmpty()) {
            el.sendKeys(value);
            sleepMs(250);
            if (pressEnter) {
                el.sendKeys(Keys.ENTER);
                sleepMs(200);
            }
            el.sendKeys(Keys.TAB);
        } else {
            try {
                WebElement picker = el.findElement(By.xpath("./ancestor::div[contains(@class,'ant-picker')][1]"));
                List<WebElement> clearBtns = picker.findElements(By.cssSelector(".ant-picker-clear"));
                if (!clearBtns.isEmpty()) jsClick(clearBtns.get(0));
            } catch (Exception ignore) {}
            el.sendKeys(Keys.TAB);
        }
        dismissOpenDatePickers();
        sleepMs(250);
    }

    private void waitForSpinnersGone() {
        sleepMs(700);
        try {
            waitFor(12).until(d -> d.findElements(By.cssSelector(".ant-spin-spinning")).isEmpty());
        } catch (Exception ignore) {}
        sleepMs(350);
    }

    private void waitForLoginCompleted() {
        waitFor(30).until(d -> {
            String url = d.getCurrentUrl().toLowerCase();
            return !url.contains("login")
                    && d.findElements(By.id("loginNm")).isEmpty()
                    && !d.findElements(By.xpath("//span[contains(@class,'sidebar-label')]")).isEmpty();
        });
    }

    // ============================================================
    // NAVIGATION
    // ============================================================

    public void navigateToSearchCopayPage() {
        waitForLoginCompleted();
        List<WebElement> link = driver.findElements(COPAY_SEARCH_NAV_LINK);
        if (!link.isEmpty()) {
            jsClick(link.get(0));
        } else {
            String baseUrl = ConfigReader.get("app.url").replaceAll("/+$", "");
            goToUrl(baseUrl + "/copay/search");
        }
        waitForPageReady();
        waitFor(25).until(ExpectedConditions.visibilityOfElementLocated(SEARCH_HEADING));
        waitFor(15).until(ExpectedConditions.visibilityOfElementLocated(SEARCH_COPAY_ID_INPUT));
        waitForSpinnersGone();
    }

    public void openModifyCopayFromSearch(String copayId) {
        navigateToSearchCopayPage();
        enterSearchDates(ConfigReader.get("modifyCopay.searchFromDate"), ConfigReader.get("modifyCopay.searchToDate"));
        enterSearchCopayId(copayId);
        clickSearchSubmit();
        By link = By.xpath("//div[contains(@class,'ant-table')]//tbody//a[normalize-space()='" + copayId + "']");
        if (driver.findElements(link).isEmpty()) {
            try {
                enterTableFilter(copayId);
            } catch (Exception ignore) {}
        }
        if (!driver.findElements(link).isEmpty()) {
            clickCopayIdLink(copayId);
        } else {
            navigateDirectlyToModifyCopay(copayId);
            waitFor(20).until(ExpectedConditions.visibilityOfElementLocated(MODIFY_HEADING));
            waitFor(15).until(ExpectedConditions.visibilityOfElementLocated(AMOUNT_PAID_INPUT));
            waitForSpinnersGone();
        }
    }

    public void navigateDirectlyToModifyCopay(String copayId) {
        String baseUrl = ConfigReader.get("app.url").replaceAll("/+$", "");
        goToUrl(baseUrl + "/copay/" + copayId + "/modify");
        waitForPageReady();
        try {
            waitFor(10).until(d -> {
                String url = d.getCurrentUrl().toLowerCase();
                if (url.contains("login")) return true;
                List<WebElement> pids = d.findElements(PATIENT_ID_INPUT);
                if (!pids.isEmpty()) {
                    String pid = pids.get(0).getAttribute("value");
                    if (pid != null && !pid.trim().isEmpty()) return true;
                }
                return false;
            });
        } catch (Exception ignore) {}
        waitForSpinnersGone();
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
    // SEARCH PATIENT PAY / CO-PAY METHODS
    // ============================================================

    public boolean isSearchCopayPageDisplayed() {
        try {
            return waitFor(15).until(ExpectedConditions.visibilityOfElementLocated(SEARCH_HEADING)).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public boolean areSearchControlsVisible() {
        return !driver.findElements(SEARCH_COPAY_ID_INPUT).isEmpty()
                && !driver.findElements(SEARCH_FIRST_NAME_INPUT).isEmpty()
                && !driver.findElements(SEARCH_LAST_NAME_INPUT).isEmpty()
                && !driver.findElements(SEARCH_FROM_DATE_INPUT).isEmpty()
                && !driver.findElements(SEARCH_TO_DATE_INPUT).isEmpty()
                && !driver.findElements(SEARCH_SUBMIT_BTN).isEmpty()
                && !driver.findElements(SEARCH_CLEAR_BTN).isEmpty()
                && !driver.findElements(SEARCH_CANCEL_BTN).isEmpty()
                && !driver.findElements(SEARCH_GOBACK_BTN).isEmpty();
    }

    public String getSearchCopayIdValue()   { return driver.findElement(SEARCH_COPAY_ID_INPUT).getAttribute("value"); }
    public String getSearchFirstNameValue() { return driver.findElement(SEARCH_FIRST_NAME_INPUT).getAttribute("value"); }
    public String getSearchLastNameValue()  { return driver.findElement(SEARCH_LAST_NAME_INPUT).getAttribute("value"); }

    public void enterSearchCopayId(String id)   { clearAndType(SEARCH_COPAY_ID_INPUT, id); }
    public void enterSearchFirstName(String fn) { clearAndType(SEARCH_FIRST_NAME_INPUT, fn); }
    public void enterSearchLastName(String ln)  { clearAndType(SEARCH_LAST_NAME_INPUT, ln); }

    public void enterSearchDates(String fromDate, String toDate) {
        clearAndTypeDate(SEARCH_FROM_DATE_INPUT, fromDate, true);
        clearAndTypeDate(SEARCH_TO_DATE_INPUT, toDate, true);
    }

    public void clickSearchSubmit() {
        WebElement btn = waitFor(10).until(ExpectedConditions.elementToBeClickable(SEARCH_SUBMIT_BTN));
        scrollAndJsClick(btn);
        waitForSpinnersGone();
    }

    public void clickSearchSubmitRapidly(int times) {
        for (int i = 0; i < times; i++) {
            try {
                List<WebElement> btns = driver.findElements(SEARCH_SUBMIT_BTN);
                if (!btns.isEmpty()) scrollAndJsClick(btns.get(0));
            } catch (Exception ignore) {}
            sleepMs(100);
        }
        waitForSpinnersGone();
    }

    public void clickSearchClear() {
        WebElement btn = waitFor(10).until(ExpectedConditions.elementToBeClickable(SEARCH_CLEAR_BTN));
        scrollAndJsClick(btn);
        waitForSpinnersGone();
    }

    public void enterTableFilter(String text) {
        clearAndType(TABLE_SEARCH_INPUT, text);
        sleepMs(500);
    }

    public void clickTableColumnHeader(String columnName) {
        By col = By.xpath("//div[contains(@class,'ant-table')]//thead//th[contains(translate(normalize-space(),'abcdefghijklmnopqrstuvwxyz','ABCDEFGHIJKLMNOPQRSTUVWXYZ'),'"
                + columnName.toUpperCase() + "')]");
        WebElement th = waitFor(10).until(ExpectedConditions.elementToBeClickable(col));
        scrollAndJsClick(th);
        sleepMs(400);
    }

    public List<String> getSearchTableHeaders() {
        List<String> headers = new ArrayList<>();
        for (WebElement th : driver.findElements(TABLE_HEADERS)) {
            String t = th.getText().trim().toUpperCase();
            if (!t.isEmpty()) headers.add(t);
        }
        return headers;
    }

    public List<String> getSearchResultRows() {
        List<String> rows = new ArrayList<>();
        for (WebElement tr : driver.findElements(TABLE_ROWS)) {
            String t = tr.getText().replace("\n", " ").replaceAll("\\s+", " ").trim();
            if (!t.isEmpty() && !t.toLowerCase().contains("no data")) rows.add(t);
        }
        return rows;
    }

    public boolean isSearchTableEmpty() {
        return getSearchResultRows().isEmpty();
    }

    public void clickCopayIdLink(String copayId) {
        By link = By.xpath("//div[contains(@class,'ant-table')]//tbody//a[normalize-space()='" + copayId + "']");
        WebElement el = waitFor(15).until(ExpectedConditions.presenceOfElementLocated(link));
        scrollAndJsClick(el);
        waitForPageReady();
        waitFor(20).until(ExpectedConditions.visibilityOfElementLocated(MODIFY_HEADING));
        waitFor(15).until(ExpectedConditions.visibilityOfElementLocated(AMOUNT_PAID_INPUT));
        waitForSpinnersGone();
    }

    // ============================================================
    // MODIFY COPAY (#10200397) METHODS
    // ============================================================

    public boolean isModifyCopayPageDisplayed() {
        try {
            return waitFor(15).until(ExpectedConditions.visibilityOfElementLocated(MODIFY_HEADING)).isDisplayed()
                    && driver.getCurrentUrl().toLowerCase().contains("/copay/");
        } catch (Exception e) {
            return false;
        }
    }

    public String getPatientIdValue()    { return driver.findElement(PATIENT_ID_INPUT).getAttribute("value"); }
    public String getPatientNameValue()  { return driver.findElement(PATIENT_NAME_INPUT).getAttribute("value"); }
    public String getCoPayAmountValue()  { return driver.findElement(COPAY_AMT_INPUT).getAttribute("value"); }
    public String getAmountPaidValue()   { return driver.findElement(AMOUNT_PAID_INPUT).getAttribute("value"); }
    public String getServiceDateValue()  { return driver.findElement(SERVICE_DATE_INPUT).getAttribute("value"); }
    public String getDepositDateValue()  { return driver.findElement(DEPOSIT_DATE_INPUT).getAttribute("value"); }
    public String getPaymentDateValue()  { return driver.findElement(PAYMENT_DATE_INPUT).getAttribute("value"); }
    public String getFileRefValue()      { return driver.findElement(FILE_REF_INPUT).getAttribute("value"); }
    public String getRemarksValue()      { return driver.findElement(REMARKS_TEXTAREA).getAttribute("value"); }
    public String getCheckNoValue()      { return driver.findElement(CHECK_NO_INPUT).getAttribute("value"); }
    public String getBankIssuedValue()   { return driver.findElement(BANK_ISSUED_INPUT).getAttribute("value"); }
    public String getCreditCardValue()   { return driver.findElement(CREDIT_CARD_INPUT).getAttribute("value"); }

    public String getSelectDisplayedText(By selectLocator) {
        WebElement sel = waitFor(10).until(ExpectedConditions.visibilityOfElementLocated(selectLocator));
        List<WebElement> items = sel.findElements(By.cssSelector(".ant-select-selection-item"));
        return items.isEmpty() ? sel.getText().trim() : items.get(0).getText().trim();
    }

    public String getPhysicianText() { return getSelectDisplayedText(PHYSICIAN_SELECT); }
    public String getLocationText()  { return getSelectDisplayedText(LOCATION_SELECT); }
    public String getInsuranceText() { return getSelectDisplayedText(INSURANCE_SELECT); }

    public void selectAntDropdownOption(By selectLocator, String optionText) {
        WebElement sel = waitFor(10).until(ExpectedConditions.visibilityOfElementLocated(selectLocator));
        JavascriptExecutor jse = (JavascriptExecutor) driver;
        jse.executeScript("arguments[0].scrollIntoView({block:'center'});", sel);
        sleepMs(150);
        jse.executeScript(
                "var s = arguments[0].querySelector('.ant-select-selector') || arguments[0];" +
                "s.dispatchEvent(new MouseEvent('mousedown', {bubbles:true, cancelable:true, view:window}));" +
                "s.dispatchEvent(new MouseEvent('mouseup', {bubbles:true, cancelable:true, view:window}));" +
                "s.click();", sel);
        sleepMs(400);

        for (int attempt = 0; attempt < 50; attempt++) {
            Boolean clicked = (Boolean) jse.executeScript(
                    "var target = arguments[0].trim().toLowerCase();" +
                    "var dds = Array.from(document.querySelectorAll('.ant-select-dropdown')).filter(d => !d.classList.contains('ant-select-dropdown-hidden'));" +
                    "if (!dds.length) return false;" +
                    "var opts = Array.from(dds[dds.length - 1].querySelectorAll('.ant-select-item-option'));" +
                    "var exact = opts.find(o => (o.innerText || o.textContent || '').trim().toLowerCase() === target);" +
                    "var match = exact || opts.find(o => (o.innerText || o.textContent || '').trim().toLowerCase().includes(target));" +
                    "if (match) { match.click(); return true; }" +
                    "return false;", optionText);
            if (Boolean.TRUE.equals(clicked)) {
                sleepMs(350);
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
            if (!Boolean.TRUE.equals(scrolled)) break;
            sleepMs(100);
        }
        new Actions(driver).sendKeys(Keys.ESCAPE).perform();
        throw new RuntimeException("Option not found in Ant dropdown: " + optionText);
    }

    public void selectLocation(String value) { selectAntDropdownOption(LOCATION_SELECT, value); }
    public void selectCreditCardType(String value) { selectAntDropdownOption(CREDIT_CARD_TYPE_SELECT, value); }

    public boolean verifyReadOnlyAndDisabledCashFields() {
        By[] roFields = {PATIENT_ID_INPUT, PATIENT_NAME_INPUT, COPAY_AMT_INPUT};
        for (By loc : roFields) {
            WebElement el = waitFor(10).until(ExpectedConditions.visibilityOfElementLocated(loc));
            String before = String.valueOf(el.getAttribute("value"));
            try { el.sendKeys("HACK99"); } catch (Exception ignore) {}
            if (!before.equals(String.valueOf(el.getAttribute("value")))) return false;
        }
        boolean checkDisabled = !driver.findElement(CHECK_NO_INPUT).isEnabled()
                && !driver.findElement(BANK_ISSUED_INPUT).isEnabled();
        boolean cardDisabled = !driver.findElement(CREDIT_CARD_INPUT).isEnabled()
                && !driver.findElement(By.id("cctype")).isEnabled();
        return checkDisabled && cardDisabled;
    }

    public void setAmountPaid(String val)  { clearAndType(AMOUNT_PAID_INPUT, val); }
    public void setServiceDate(String val) { clearAndTypeDate(SERVICE_DATE_INPUT, val, false); }
    public void setDepositDate(String val) { clearAndTypeDate(DEPOSIT_DATE_INPUT, val, false); }
    public void setPaymentDate(String val) { clearAndTypeDate(PAYMENT_DATE_INPUT, val, false); }
    public void setFileRef(String val)     { clearAndType(FILE_REF_INPUT, val); }
    public void setRemarks(String val)     { clearAndType(REMARKS_TEXTAREA, val); }
    public void setCheckNo(String val)     { clearAndType(CHECK_NO_INPUT, val); }
    public void setCheckDate(String val)   { clearAndTypeDate(CHECK_DATE_INPUT, val, false); }
    public void setBankIssued(String val)  { clearAndType(BANK_ISSUED_INPUT, val); }
    public void setCreditCard(String val)  { clearAndType(CREDIT_CARD_INPUT, val); }
    public void setExpDate(String val)     { clearAndTypeDate(EXP_DATE_INPUT, val, false); }

    public void selectPayType(String type) {
        By loc = "O".equalsIgnoreCase(type) ? PAYTYPE_OTHER : ("B".equalsIgnoreCase(type) ? PAYTYPE_BOTH : PAYTYPE_COPAY);
        scrollAndJsClick(waitFor(10).until(ExpectedConditions.presenceOfElementLocated(loc)));
        sleepMs(300);
    }

    public boolean isPayTypeSelected(String type) {
        By loc = "O".equalsIgnoreCase(type) ? PAYTYPE_OTHER : ("B".equalsIgnoreCase(type) ? PAYTYPE_BOTH : PAYTYPE_COPAY);
        return driver.findElement(loc).isSelected();
    }

    public void selectPaymentMode(String mode) {
        By loc = "Check".equalsIgnoreCase(mode) ? MODE_CHECK : ("Credit".equalsIgnoreCase(mode) ? MODE_CREDIT : MODE_CASH);
        scrollAndJsClick(waitFor(10).until(ExpectedConditions.presenceOfElementLocated(loc)));
        sleepMs(400);
    }

    public boolean isPaymentModeSelected(String mode) {
        By loc = "Check".equalsIgnoreCase(mode) ? MODE_CHECK : ("Credit".equalsIgnoreCase(mode) ? MODE_CREDIT : MODE_CASH);
        return driver.findElement(loc).isSelected();
    }

    public boolean areCheckFieldsEnabledAndCardDisabled() {
        return driver.findElement(CHECK_NO_INPUT).isEnabled()
                && driver.findElement(BANK_ISSUED_INPUT).isEnabled()
                && !driver.findElement(CREDIT_CARD_INPUT).isEnabled();
    }

    public boolean areCardFieldsEnabledAndCheckDisabled() {
        return driver.findElement(CREDIT_CARD_INPUT).isEnabled()
                && !driver.findElement(CREDIT_CARD_TYPE_SELECT).getAttribute("class").contains("disabled")
                && !driver.findElement(CHECK_NO_INPUT).isEnabled();
    }

    public boolean areUtilityControlsVisible() {
        return !driver.findElements(ATTACHMENT_BTN).isEmpty()
                && !driver.findElements(COMMENTS_BTN).isEmpty()
                && !driver.findElements(ADD_REMARK_BTN).isEmpty();
    }

    public void clickAttachmentBtn() {
        scrollAndJsClick(waitFor(10).until(ExpectedConditions.elementToBeClickable(ATTACHMENT_BTN)));
        sleepMs(800);
    }

    public boolean isModalVisible() {
        for (WebElement el : driver.findElements(VISIBLE_MODAL)) {
            try { if (el.isDisplayed()) return true; } catch (Exception ignore) {}
        }
        return false;
    }

    public void closeVisibleModal() {
        for (WebElement btn : driver.findElements(MODAL_CLOSE_BTN)) {
            try { if (btn.isDisplayed()) jsClick(btn); } catch (Exception ignore) {}
        }
        sleepMs(500);
    }

    public void acceptConfirmAmountModalIfPresent() {
        sleepMs(700);
        By okBtn = By.xpath(
                "//div[contains(@class,'ant-modal-wrap') and not(contains(@style,'display: none'))]"
                + "//button[normalize-space()='OK' or contains(normalize-space(),'OK')]");
        for (WebElement btn : driver.findElements(okBtn)) {
            try {
                if (btn.isDisplayed()) {
                    scrollAndJsClick(btn);
                    sleepMs(1800);
                    return;
                }
            } catch (Exception ignore) {}
        }
    }

    public void clickModifySubmit() {
        dismissOpenDatePickers();
        WebElement btn = waitFor(15).until(ExpectedConditions.presenceOfElementLocated(MODIFY_SUBMIT_BTN));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", btn);
        waitFor(10).until(ExpectedConditions.elementToBeClickable(btn));
        scrollAndJsClick(btn);
        acceptConfirmAmountModalIfPresent();
        sleepMs(1500);
    }

    public void clickModifySubmitRapidly(int times) {
        for (int i = 0; i < times; i++) {
            try {
                List<WebElement> btns = driver.findElements(MODIFY_SUBMIT_BTN);
                if (!btns.isEmpty()) scrollAndJsClick(btns.get(0));
            } catch (Exception ignore) {}
            sleepMs(120);
        }
        acceptConfirmAmountModalIfPresent();
        sleepMs(1500);
    }

    public void clickModifyClear() {
        scrollAndJsClick(waitFor(10).until(ExpectedConditions.elementToBeClickable(MODIFY_CLEAR_BTN)));
        sleepMs(500);
    }

    public void clickModifyCancel() {
        scrollAndJsClick(waitFor(10).until(ExpectedConditions.elementToBeClickable(MODIFY_CANCEL_BTN)));
        waitForPageReady();
        sleepMs(1200);
    }

    public void clickModifyGoBack() {
        scrollAndJsClick(waitFor(10).until(ExpectedConditions.elementToBeClickable(MODIFY_GOBACK_BTN)));
        waitForPageReady();
        sleepMs(1200);
    }

    public void restoreBaseline10200397() {
        try {
            navigateDirectlyToModifyCopay(ConfigReader.get("modifyCopay.copayId"));
            waitFor(15).until(ExpectedConditions.visibilityOfElementLocated(AMOUNT_PAID_INPUT));
            selectLocation(ConfigReader.get("modifyCopay.location"));
            setAmountPaid(ConfigReader.get("modifyCopay.amountPaid"));
            setServiceDate(ConfigReader.get("modifyCopay.serviceDate"));
            setDepositDate(ConfigReader.get("modifyCopay.depositDate"));
            setPaymentDate(ConfigReader.get("modifyCopay.paymentDate"));
            setFileRef("");
            selectPayType("C");
            selectPaymentMode("Cash");
            setRemarks("");
            clickModifySubmit();
        } catch (Exception ignore) {}
    }

    public double parseNumeric(String val) {
        if (val == null || val.trim().isEmpty()) return 0.0;
        return Double.parseDouble(val.trim().replace(",", ""));
    }

    public String getVisibleFeedbackText() {
        StringBuilder sb = new StringBuilder();
        for (WebElement el : driver.findElements(FEEDBACK_ELEMENTS)) {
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
            return false;
        } catch (Exception expectedNoAlert) {}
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
        waitFor(20).until(ExpectedConditions.visibilityOfElementLocated(MODIFY_HEADING));
        waitFor(15).until(d -> {
            try {
                String pid = d.findElement(PATIENT_ID_INPUT).getAttribute("value");
                return pid != null && !pid.trim().isEmpty();
            } catch (Exception e) {
                return false;
            }
        });
        waitForSpinnersGone();
    }
}
