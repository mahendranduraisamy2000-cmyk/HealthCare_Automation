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
 * Page Object Model for EHR Fee List (/reports/ehr-fee-list) and
 * Invoice Details Edit/Modify (/superbill/invoice-billing?claimid=...).
 * Reuses existing BaseClass methods without modifying BaseClass.java.
 */
public class EhrFeeInvoiceModifyPage extends BaseClass {

    // ==================== Navigation ====================
    private static final By EHR_FEE_LIST_NAV_LINK = By.xpath(
            "//a[contains(@href,'/reports/ehr-fee-list')]");

    // ==================== EHR Fee List (/reports/ehr-fee-list) ====================
    private static final By LIST_HEADING = By.xpath(
            "//h2[contains(normalize-space(),'EHR Fee List')]");
    private static final By LIST_INVOICE_ID_INPUT = By.id("invoiceId");
    private static final By LIST_FROM_DATE_INPUT = By.id("fromDate");
    private static final By LIST_TO_DATE_INPUT = By.id("toDate");
    private static final By LIST_PAYMENT_STATUS_SELECT = By.xpath(
            "//input[@id='paymentStatus']/ancestor::div[contains(@class,'ant-select')][1]");
    private static final By LIST_SEARCH_BTN = By.xpath(
            "//button[@type='submit' and contains(normalize-space(),'Search Invoice')]");
    private static final By LIST_CANCEL_BTN = By.xpath(
            "//button[@type='button' and contains(normalize-space(),'Cancel')]");
    private static final By LIST_TABLE_HEADERS = By.xpath(
            "//table//thead//th");
    private static final By LIST_DATA_ROWS = By.xpath(
            "//table//tbody//tr[not(contains(@class,'ant-table-placeholder')) and not(contains(@class,'ant-table-measure-row')) and not(contains(normalize-space(),'No data available'))]");

    // ==================== Invoice Details (/superbill/invoice-billing) ====================
    private static final By DETAILS_HEADING = By.xpath(
            "//h2[contains(normalize-space(),'Invoice Details')]");
    private static final By DETAILS_BACK_BTN = By.xpath(
            "//button[contains(normalize-space(),'Back')]");
    private static final By DETAILS_APPLY_BTN = By.xpath(
            "//button[contains(normalize-space(),'Apply')]");
    private static final By DETAILS_SAVE_BTN = By.xpath(
            "//button[contains(normalize-space(),'Save')]");
    private static final By DETAILS_PRINT_BTN = By.xpath(
            "//button[contains(normalize-space(),'Print Invoice')]");
    private static final By DETAILS_SUBMIT_CLAIM_BTN = By.xpath(
            "//button[contains(normalize-space(),'Submit Claim')]");
    private static final By DETAILS_MAKE_PAYMENT_BTN = By.xpath(
            "//button[contains(normalize-space(),'Make Payment')]");
    private static final By DETAILS_CANCEL_BTN = By.xpath(
            "//button[contains(normalize-space(),'Cancel')]");

    // Radio buttons: Percentage / Amount
    private static final By RADIO_PERCENTAGE = By.xpath(
            "//input[@type='radio' and @value='Percentage']");
    private static final By RADIO_AMOUNT = By.xpath(
            "//input[@type='radio' and @value='Amount']");

    // Ant InputNumber fields on Invoice Details
    // Editable inputs (not disabled): [0]=Line Discount %, [1]=Line Discount Amt, [2]=Line Net Amt, [3]=Invoice-level Discount input
    private static final By EDITABLE_NUM_INPUTS = By.xpath(
            "//input[contains(@class,'ant-input-number-input') and not(@disabled)]");
    // Disabled summary inputs: [0]=Preview, [1]=Total Discount, [2]=Final Invoice Amt, [3]=Paid By Insurance, [4]=Adjustment, [5]=Paid By Patient, [6]=RoundOff, [7]=Balance Due
    private static final By DISABLED_NUM_INPUTS = By.xpath(
            "//input[contains(@class,'ant-input-number-input') and @disabled]");

    private static final By FEEDBACK_ELEMENTS = By.cssSelector(
            ".ant-message-notice-content, .ant-notification-notice, .ant-form-item-explain-error, .ant-alert-message");

    public EhrFeeInvoiceModifyPage(WebDriver webDriver) {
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
        WebElement el = waitFor(15).until(ExpectedConditions.visibilityOfElementLocated(locator));
        scrollAndJsClick(el);
        ((JavascriptExecutor) driver).executeScript("arguments[0].focus();", el);
        el.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        if (value != null && !value.isEmpty()) {
            elementSendKeys(el, value);
        }
    }

    private void clearAndTypeElement(WebElement el, String value) {
        scrollAndJsClick(el);
        ((JavascriptExecutor) driver).executeScript("arguments[0].focus();", el);
        el.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        if (value != null && !value.isEmpty()) {
            elementSendKeys(el, value);
        }
        el.sendKeys(Keys.TAB);
        sleepMs(350);
    }

    private void clearAndTypeDate(By locator, String value) {
        WebElement el = waitFor(15).until(ExpectedConditions.visibilityOfElementLocated(locator));
        scrollAndJsClick(el);
        ((JavascriptExecutor) driver).executeScript("arguments[0].focus();", el);
        el.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        if (value != null && !value.isEmpty()) {
            el.sendKeys(value);
            sleepMs(200);
            el.sendKeys(Keys.ENTER);
            sleepMs(200);
            el.sendKeys(Keys.TAB);
        }
        try {
            new Actions(driver).sendKeys(Keys.ESCAPE).perform();
        } catch (Exception ignore) {}
        sleepMs(300);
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

    public void navigateToEhrFeeListPage() {
        waitForLoginCompleted();
        List<WebElement> link = driver.findElements(EHR_FEE_LIST_NAV_LINK);
        if (!link.isEmpty()) {
            jsClick(link.get(0));
        } else {
            String baseUrl = ConfigReader.get("app.url").replaceAll("/+$", "");
            goToUrl(baseUrl + "/reports/ehr-fee-list");
        }
        waitForPageReady();
        waitFor(25).until(ExpectedConditions.visibilityOfElementLocated(LIST_HEADING));
        waitFor(15).until(ExpectedConditions.visibilityOfElementLocated(LIST_INVOICE_ID_INPUT));
        waitForSpinnersGone();
    }

    public void openInvoiceDetailsFromList(String invoiceId, String fromDate, String toDate) {
        navigateToEhrFeeListPage();
        enterListDates(fromDate, toDate);
        enterListInvoiceId(invoiceId);
        clickListSearchInvoice();
        By viewBtn = By.xpath("//table//tbody//tr[contains(normalize-space(),'" + invoiceId + "')]//button[contains(normalize-space(),'View')]");
        if (!driver.findElements(viewBtn).isEmpty()) {
            clickViewForInvoice(invoiceId);
        } else {
            navigateDirectlyToInvoiceDetails(invoiceId);
        }
    }

    public void navigateDirectlyToInvoiceDetails(String invoiceId) {
        String baseUrl = ConfigReader.get("app.url").replaceAll("/+$", "");
        goToUrl(baseUrl + "/superbill/invoice-billing?claimid=" + invoiceId);
        waitForPageReady();
        try {
            waitFor(12).until(d -> d.getCurrentUrl().toLowerCase().contains("login")
                    || !d.findElements(DETAILS_HEADING).isEmpty());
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
    // EHR FEE LIST METHODS
    // ============================================================

    public boolean isEhrFeeListPageDisplayed() {
        try {
            return waitFor(15).until(ExpectedConditions.visibilityOfElementLocated(LIST_HEADING)).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public boolean areListControlsVisible() {
        return !driver.findElements(LIST_INVOICE_ID_INPUT).isEmpty()
                && !driver.findElements(LIST_FROM_DATE_INPUT).isEmpty()
                && !driver.findElements(LIST_TO_DATE_INPUT).isEmpty()
                && !driver.findElements(LIST_PAYMENT_STATUS_SELECT).isEmpty()
                && !driver.findElements(LIST_SEARCH_BTN).isEmpty()
                && !driver.findElements(LIST_CANCEL_BTN).isEmpty();
    }

    public String getListInvoiceIdValue() {
        return driver.findElement(LIST_INVOICE_ID_INPUT).getAttribute("value");
    }

    public String getListFromDateValue() {
        return driver.findElement(LIST_FROM_DATE_INPUT).getAttribute("value");
    }

    public String getListToDateValue() {
        return driver.findElement(LIST_TO_DATE_INPUT).getAttribute("value");
    }

    public List<String> getListTableHeaders() {
        List<String> headers = new ArrayList<>();
        for (WebElement th : driver.findElements(LIST_TABLE_HEADERS)) {
            String t = th.getText().trim().toUpperCase();
            if (!t.isEmpty()) headers.add(t);
        }
        return headers;
    }

    public List<String> getListRowTexts() {
        List<String> rows = new ArrayList<>();
        for (WebElement tr : driver.findElements(LIST_DATA_ROWS)) {
            String t = tr.getText().replace("\n", " ").replaceAll("\\s+", " ").trim();
            if (!t.isEmpty() && !t.toLowerCase().contains("no data available")) {
                rows.add(t);
            }
        }
        return rows;
    }

    public boolean isListEmpty() {
        return getListRowTexts().isEmpty();
    }

    public void enterListInvoiceId(String invoiceId) {
        clearAndType(LIST_INVOICE_ID_INPUT, invoiceId);
    }

    public void enterListDates(String fromDate, String toDate) {
        clearAndTypeDate(LIST_FROM_DATE_INPUT, fromDate);
        clearAndTypeDate(LIST_TO_DATE_INPUT, toDate);
    }

    public void selectListPaymentStatus(String status) {
        WebElement sel = waitFor(10).until(ExpectedConditions.visibilityOfElementLocated(LIST_PAYMENT_STATUS_SELECT));
        JavascriptExecutor jse = (JavascriptExecutor) driver;
        jse.executeScript("arguments[0].scrollIntoView({block:'center'});", sel);
        jse.executeScript(
                "var s = arguments[0].querySelector('.ant-select-selector') || arguments[0];" +
                "s.dispatchEvent(new MouseEvent('mousedown', {bubbles:true, cancelable:true, view:window}));" +
                "s.click();", sel);
        sleepMs(400);
        Boolean clicked = (Boolean) jse.executeScript(
                "var target = arguments[0].trim().toLowerCase();" +
                "var dds = Array.from(document.querySelectorAll('.ant-select-dropdown')).filter(d => !d.classList.contains('ant-select-dropdown-hidden'));" +
                "if (!dds.length) return false;" +
                "var opts = Array.from(dds[dds.length - 1].querySelectorAll('.ant-select-item-option'));" +
                "var m = opts.find(o => (o.innerText || o.textContent || '').trim().toLowerCase() === target);" +
                "if (m) { m.click(); return true; }" +
                "return false;", status);
        if (!Boolean.TRUE.equals(clicked)) {
            new Actions(driver).sendKeys(Keys.ESCAPE).perform();
            throw new RuntimeException("Payment Status option not found: " + status);
        }
        sleepMs(300);
    }

    public void clickListSearchInvoice() {
        WebElement btn = waitFor(10).until(ExpectedConditions.elementToBeClickable(LIST_SEARCH_BTN));
        scrollAndJsClick(btn);
        waitForSpinnersGone();
    }

    public void clickListSearchRapidly(int times) {
        WebElement btn = waitFor(10).until(ExpectedConditions.elementToBeClickable(LIST_SEARCH_BTN));
        for (int i = 0; i < times; i++) {
            scrollAndJsClick(btn);
            sleepMs(100);
        }
        waitForSpinnersGone();
    }

    public void clickListCancel() {
        WebElement btn = waitFor(10).until(ExpectedConditions.elementToBeClickable(LIST_CANCEL_BTN));
        scrollAndJsClick(btn);
        waitForSpinnersGone();
    }

    public void clickViewForInvoice(String invoiceId) {
        By viewBtn = By.xpath("//table//tbody//tr[contains(normalize-space(),'" + invoiceId + "')]//button[contains(normalize-space(),'View')]");
        WebElement btn = waitFor(15).until(ExpectedConditions.presenceOfElementLocated(viewBtn));
        scrollAndJsClick(btn);
        waitForPageReady();
        waitFor(20).until(ExpectedConditions.visibilityOfElementLocated(DETAILS_HEADING));
        waitForSpinnersGone();
    }

    // ============================================================
    // INVOICE DETAILS METHODS
    // ============================================================

    public boolean isInvoiceDetailsPageDisplayed() {
        try {
            return waitFor(15).until(ExpectedConditions.visibilityOfElementLocated(DETAILS_HEADING)).isDisplayed()
                    && driver.getCurrentUrl().toLowerCase().contains("invoice-billing");
        } catch (Exception e) {
            return false;
        }
    }

    public String getPageBodyText() {
        return driver.findElement(By.tagName("body")).getText();
    }

    private List<WebElement> getEditableNumInputs() {
        return waitFor(10).until(d -> {
            List<WebElement> list = d.findElements(EDITABLE_NUM_INPUTS);
            return list.size() >= 4 ? list : null;
        });
    }

    private List<WebElement> getDisabledNumInputs() {
        return waitFor(10).until(d -> {
            List<WebElement> list = d.findElements(DISABLED_NUM_INPUTS);
            return list.size() >= 8 ? list : null;
        });
    }

    // Line-item editable inputs: [0]=Discount %, [1]=Discount Amt, [2]=Net Amt; [3]=Invoice-level Discount value
    public void setLineDiscountPercent(String val) {
        clearAndTypeElement(getEditableNumInputs().get(0), val);
    }

    public void setLineDiscountAmount(String val) {
        clearAndTypeElement(getEditableNumInputs().get(1), val);
    }

    public void setLineNetAmount(String val) {
        clearAndTypeElement(getEditableNumInputs().get(2), val);
    }

    public void setInvoiceLevelDiscountInput(String val) {
        clearAndTypeElement(getEditableNumInputs().get(3), val);
    }

    public String getLineDiscountPercentValue() { return getEditableNumInputs().get(0).getAttribute("value"); }
    public String getLineDiscountAmountValue()  { return getEditableNumInputs().get(1).getAttribute("value"); }
    public String getLineNetAmountValue()       { return getEditableNumInputs().get(2).getAttribute("value"); }
    public String getInvoiceLevelDiscountValue(){ return getEditableNumInputs().get(3).getAttribute("value"); }

    // Summary disabled inputs: [0]=Preview, [1]=Total Discount, [2]=Final Invoice Amt, [3]=Paid By Insurance, [4]=Adjustment, [5]=Paid By Patient, [6]=RoundOff, [7]=Balance Due
    public int getDisabledSummaryInputCount() {
        return getDisabledNumInputs().size();
    }

    public String getDiscountPreviewValue()     { return getDisabledNumInputs().get(0).getAttribute("value"); }
    public String getTotalDiscountValue()       { return getDisabledNumInputs().get(1).getAttribute("value"); }
    public String getFinalInvoiceAmountValue()  { return getDisabledNumInputs().get(2).getAttribute("value"); }
    public String getPaidByInsuranceValue()     { return getDisabledNumInputs().get(3).getAttribute("value"); }
    public String getAdjustmentValue()          { return getDisabledNumInputs().get(4).getAttribute("value"); }
    public String getPaidByPatientValue()       { return getDisabledNumInputs().get(5).getAttribute("value"); }
    public String getRoundOffValue()            { return getDisabledNumInputs().get(6).getAttribute("value"); }
    public String getBalanceDueValue()          { return getDisabledNumInputs().get(7).getAttribute("value"); }

    public double parseNumeric(String val) {
        if (val == null || val.trim().isEmpty()) return 0.0;
        return Double.parseDouble(val.trim().replace(",", ""));
    }

    public boolean verifyAllSummaryFieldsDisabled() {
        List<WebElement> disabled = getDisabledNumInputs();
        if (disabled.size() < 8) return false;
        for (WebElement el : disabled) {
            if (el.isEnabled()) return false;
        }
        return true;
    }

    public void selectDiscountByPercentage() {
        WebElement r = waitFor(10).until(ExpectedConditions.presenceOfElementLocated(RADIO_PERCENTAGE));
        scrollAndJsClick(r);
        sleepMs(250);
    }

    public void selectDiscountByAmount() {
        WebElement r = waitFor(10).until(ExpectedConditions.presenceOfElementLocated(RADIO_AMOUNT));
        scrollAndJsClick(r);
        sleepMs(250);
    }

    public void clickApplyDiscount() {
        WebElement btn = waitFor(10).until(ExpectedConditions.elementToBeClickable(DETAILS_APPLY_BTN));
        scrollAndJsClick(btn);
        sleepMs(500);
    }

    public void clickApplyRapidly(int times) {
        WebElement btn = waitFor(10).until(ExpectedConditions.elementToBeClickable(DETAILS_APPLY_BTN));
        for (int i = 0; i < times; i++) {
            scrollAndJsClick(btn);
            sleepMs(100);
        }
        sleepMs(500);
    }

    public void clickSaveInvoice() {
        WebElement btn = waitFor(10).until(ExpectedConditions.elementToBeClickable(DETAILS_SAVE_BTN));
        scrollAndJsClick(btn);
        sleepMs(1800);
    }

    public void clickSaveRapidly(int times) {
        for (int i = 0; i < times; i++) {
            try {
                List<WebElement> btns = driver.findElements(DETAILS_SAVE_BTN);
                if (!btns.isEmpty()) {
                    scrollAndJsClick(btns.get(0));
                }
            } catch (Exception ignore) {}
            sleepMs(120);
        }
        sleepMs(1800);
    }

    public void clickDetailsCancel() {
        WebElement btn = waitFor(10).until(ExpectedConditions.elementToBeClickable(DETAILS_CANCEL_BTN));
        scrollAndJsClick(btn);
        waitForPageReady();
        sleepMs(1200);
    }

    public void clickDetailsBack() {
        WebElement btn = waitFor(10).until(ExpectedConditions.elementToBeClickable(DETAILS_BACK_BTN));
        scrollAndJsClick(btn);
        waitForPageReady();
        sleepMs(1200);
    }

    public boolean areActionButtonsReady() {
        return isButtonVisibleAndEnabled(DETAILS_SAVE_BTN)
                && isButtonVisibleAndEnabled(DETAILS_PRINT_BTN)
                && isButtonVisibleAndEnabled(DETAILS_SUBMIT_CLAIM_BTN)
                && isButtonVisibleAndEnabled(DETAILS_MAKE_PAYMENT_BTN)
                && isButtonVisibleAndEnabled(DETAILS_CANCEL_BTN)
                && isButtonVisibleAndEnabled(DETAILS_BACK_BTN);
    }

    private boolean isButtonVisibleAndEnabled(By locator) {
        List<WebElement> btns = driver.findElements(locator);
        return !btns.isEmpty() && btns.get(0).isDisplayed() && btns.get(0).isEnabled();
    }

    public void restoreZeroDiscountAndSave() {
        try {
            selectDiscountByAmount();
            setInvoiceLevelDiscountInput("0");
            clickApplyDiscount();
            selectDiscountByPercentage();
            setInvoiceLevelDiscountInput("0");
            clickApplyDiscount();
            setLineDiscountPercent("0");
            setLineDiscountAmount("0");
            setLineNetAmount("30");
            clickSaveInvoice();
        } catch (Exception ignore) {}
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

    public boolean hasNoNaNOrInfinityInSummary() {
        for (WebElement el : getDisabledNumInputs()) {
            String v = String.valueOf(el.getAttribute("value")).toLowerCase();
            if (v.contains("nan") || v.contains("infinity")) return false;
        }
        for (WebElement el : getEditableNumInputs()) {
            String v = String.valueOf(el.getAttribute("value")).toLowerCase();
            if (v.contains("nan") || v.contains("infinity")) return false;
        }
        return true;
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
        waitFor(20).until(ExpectedConditions.visibilityOfElementLocated(DETAILS_HEADING));
        waitForSpinnersGone();
    }
}
