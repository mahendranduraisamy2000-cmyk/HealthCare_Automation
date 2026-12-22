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
 * Page Object Model for Search Claim Results (Copay / Patient Payment)
 * (/payment/record/search -> /payment/record/search/results) and
 * Modify Payment (/payment/record/modify?paymentId=...).
 * Reuses existing BaseClass methods without modifying BaseClass.java.
 */
public class ModifyPatientPaymentPage extends BaseClass {

    // ==================== Search Payment Criteria (/payment/record/search) ====================
    private static final By PAYMENT_NAV_LINK = By.xpath("//a[contains(@href,'/payment/record/search') and not(contains(@href,'search-detail'))]");
    private static final By CRITERIA_HEADING = By.xpath("//h2[contains(normalize-space(),'Search Claim')]");
    private static final By CRITERIA_START_DATE = By.id("startDate");
    private static final By CRITERIA_END_DATE = By.id("endDate");
    private static final By CRITERIA_COPAY_RADIO = By.cssSelector("input[name='payType'][value='0']");
    private static final By CRITERIA_SEARCH_BTN = By.xpath("//button[@type='submit' and contains(normalize-space(),'Search')]");

    // ==================== Search Claim Results (/payment/record/search/results) ====================
    private static final By RESULTS_HEADING = By.xpath("//h2[contains(normalize-space(),'Search Claim Results')]");
    private static final By BACK_TO_CRITERIA_BTN = By.xpath("//button[contains(normalize-space(),'Back to Criteria')]");
    private static final By LIVE_SEARCH_INPUT = By.xpath("//input[contains(@placeholder,'Search ClaimNo')]");
    private static final By RESULTS_HEADERS = By.xpath("//div[contains(@class,'ant-table')]//thead//th");
    private static final By RESULTS_ROWS = By.xpath(
            "//div[contains(@class,'ant-table')]//tbody//tr[not(contains(@class,'ant-table-placeholder')) and not(contains(@class,'ant-table-measure-row'))]");

    // ==================== Modify Payment (/payment/record/modify) ====================
    private static final By MODIFY_HEADING = By.xpath("//h2[contains(normalize-space(),'Modify Payment')]");
    private static final By PATIENT_NAME_INPUT = By.id("patientName");
    private static final By PATIENT_ID_INPUT = By.id("patientId");
    private static final By CLAIM_NO_INPUT = By.id("claimId");
    private static final By LINE_ITEM_INPUT = By.id("claimServId");
    private static final By DEPOSIT_DATE_INPUT = By.id("depdate");
    private static final By PAYMENT_DATE_INPUT = By.id("trandate");
    private static final By CLAIM_AMOUNT_INPUT = By.id("charges");
    private static final By COPAY_AMOUNT_INPUT = By.id("copay");
    private static final By COMMENTS_TEXTAREA = By.id("comments");
    private static final By SUBMIT_BTN = By.xpath("//button[@type='submit' and contains(normalize-space(),'Submit')]");
    private static final By CANCEL_BTN = By.xpath("//button[@type='button' and contains(normalize-space(),'Cancel')]");
    private static final By BACK_BTN = By.xpath("//button[@type='button' and contains(normalize-space(),'Back')]");

    private static final By FEEDBACK_ELEMENTS = By.cssSelector(
            ".ant-message-notice-content, .ant-notification-notice, .ant-form-item-explain-error, .ant-alert-message");

    public ModifyPatientPaymentPage(WebDriver webDriver) {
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

    private void clearAndTypeModifyDate(By locator, String value) {
        WebElement el = waitFor(15).until(ExpectedConditions.visibilityOfElementLocated(locator));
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
            try {
                WebElement picker = el.findElement(By.xpath("./ancestor::div[contains(@class,'ant-picker')][1]"));
                List<WebElement> clearBtns = picker.findElements(By.cssSelector(".ant-picker-clear"));
                if (!clearBtns.isEmpty()) jsClick(clearBtns.get(0));
            } catch (Exception ignore) {}
            el.sendKeys(Keys.TAB);
        }
        sleepMs(300);
    }

    private void clearAndTypeDate(By locator, String value) {
        WebElement el = waitFor(15).until(ExpectedConditions.visibilityOfElementLocated(locator));
        scrollAndJsClick(el);
        ((JavascriptExecutor) driver).executeScript("arguments[0].focus();", el);
        el.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        if (value != null && !value.isEmpty()) {
            el.sendKeys(value);
            sleepMs(200);
            el.sendKeys(Keys.TAB);
        } else {
            try {
                WebElement picker = el.findElement(By.xpath("./ancestor::div[contains(@class,'ant-picker')][1]"));
                List<WebElement> clearBtns = picker.findElements(By.cssSelector(".ant-picker-clear"));
                if (!clearBtns.isEmpty()) jsClick(clearBtns.get(0));
            } catch (Exception ignore) {}
            el.sendKeys(Keys.TAB);
        }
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

    public void navigateToCopaySearchResults() {
        waitForLoginCompleted();
        List<WebElement> link = driver.findElements(PAYMENT_NAV_LINK);
        if (!link.isEmpty()) {
            jsClick(link.get(0));
        } else {
            String baseUrl = ConfigReader.get("app.url").replaceAll("/+$", "");
            goToUrl(baseUrl + "/payment/record/search");
        }
        waitForPageReady();
        waitFor(20).until(ExpectedConditions.visibilityOfElementLocated(CRITERIA_START_DATE));

        // Select Copay radio first, then set date range without pressing ENTER
        WebElement copay = waitFor(10).until(ExpectedConditions.presenceOfElementLocated(CRITERIA_COPAY_RADIO));
        scrollAndJsClick(copay);
        sleepMs(250);
        clearAndTypeDate(CRITERIA_START_DATE, ConfigReader.get("modifyPayment.searchFromDate"));
        clearAndTypeDate(CRITERIA_END_DATE, ConfigReader.get("modifyPayment.searchToDate"));

        WebElement searchBtn = waitFor(10).until(ExpectedConditions.elementToBeClickable(CRITERIA_SEARCH_BTN));
        scrollAndJsClick(searchBtn);
        waitForPageReady();
        waitFor(25).until(ExpectedConditions.visibilityOfElementLocated(RESULTS_HEADING));
        waitForSpinnersGone();
    }

    public void openModifyPaymentForClaim(String claimNo) {
        navigateToCopaySearchResults();
        clickClaimNoLink(claimNo);
    }

    public void navigateDirectlyToModifyPayment(String paymentId) {
        String baseUrl = ConfigReader.get("app.url").replaceAll("/+$", "");
        goToUrl(baseUrl + "/payment/record/modify?paymentId=" + paymentId + "&payType=0");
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
    // SEARCH CLAIM RESULTS (COPAY) METHODS
    // ============================================================

    public boolean isCopayResultsPageDisplayed() {
        try {
            return waitFor(15).until(ExpectedConditions.visibilityOfElementLocated(RESULTS_HEADING)).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isSearchCriteriaPageDisplayed() {
        try {
            return waitFor(15).until(ExpectedConditions.visibilityOfElementLocated(CRITERIA_HEADING)).isDisplayed()
                    && !driver.findElements(CRITERIA_START_DATE).isEmpty();
        } catch (Exception e) {
            return false;
        }
    }

    public String getPageBodyText() {
        return driver.findElement(By.tagName("body")).getText();
    }

    public List<String> getResultsTableHeaders() {
        List<String> headers = new ArrayList<>();
        for (WebElement th : driver.findElements(RESULTS_HEADERS)) {
            String t = th.getText().trim().toUpperCase();
            if (!t.isEmpty()) headers.add(t);
        }
        return headers;
    }

    public List<String> getResultsRowTexts() {
        List<String> rows = new ArrayList<>();
        for (WebElement tr : driver.findElements(RESULTS_ROWS)) {
            String t = tr.getText().replace("\n", " ").replaceAll("\\s+", " ").trim();
            if (!t.isEmpty() && !t.toLowerCase().contains("no data")) {
                rows.add(t);
            }
        }
        return rows;
    }

    public boolean isResultsEmpty() {
        return getResultsRowTexts().isEmpty();
    }

    public void enterLiveSearch(String text) {
        WebElement el = waitFor(15).until(ExpectedConditions.visibilityOfElementLocated(LIVE_SEARCH_INPUT));
        scrollAndJsClick(el);
        ((JavascriptExecutor) driver).executeScript("arguments[0].focus();", el);
        el.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        if (text != null && !text.isEmpty()) {
            elementSendKeys(el, text);
        }
        el.sendKeys(Keys.ENTER);
        List<WebElement> searchBtns = driver.findElements(By.cssSelector(".ant-input-search-button"));
        if (!searchBtns.isEmpty()) {
            scrollAndJsClick(searchBtns.get(0));
        }
        sleepMs(600);
    }

    public void clickResultsColumnHeader(String columnName) {
        By col = By.xpath("//div[contains(@class,'ant-table')]//thead//th[contains(translate(normalize-space(),'abcdefghijklmnopqrstuvwxyz','ABCDEFGHIJKLMNOPQRSTUVWXYZ'),'"
                + columnName.toUpperCase() + "')]");
        WebElement th = waitFor(10).until(ExpectedConditions.elementToBeClickable(col));
        scrollAndJsClick(th);
        sleepMs(400);
    }

    public void clickClaimNoLink(String claimNo) {
        By link = By.xpath("//div[contains(@class,'ant-table')]//tbody//a[normalize-space()='" + claimNo + "']");
        WebElement el = waitFor(15).until(ExpectedConditions.presenceOfElementLocated(link));
        scrollAndJsClick(el);
        waitForPageReady();
        waitFor(20).until(ExpectedConditions.visibilityOfElementLocated(MODIFY_HEADING));
        waitFor(15).until(ExpectedConditions.visibilityOfElementLocated(COPAY_AMOUNT_INPUT));
        waitForSpinnersGone();
    }

    public void clickBackToCriteria() {
        WebElement btn = waitFor(10).until(ExpectedConditions.elementToBeClickable(BACK_TO_CRITERIA_BTN));
        scrollAndJsClick(btn);
        waitForPageReady();
        sleepMs(1000);
    }

    // ============================================================
    // MODIFY PAYMENT METHODS
    // ============================================================

    public boolean isModifyPaymentPageDisplayed() {
        try {
            return waitFor(15).until(ExpectedConditions.visibilityOfElementLocated(MODIFY_HEADING)).isDisplayed()
                    && driver.getCurrentUrl().toLowerCase().contains("/payment/record/modify");
        } catch (Exception e) {
            return false;
        }
    }

    public String getPatientNameValue() { return driver.findElement(PATIENT_NAME_INPUT).getAttribute("value"); }
    public String getPatientIdValue()   { return driver.findElement(PATIENT_ID_INPUT).getAttribute("value"); }
    public String getClaimNoValue()     { return driver.findElement(CLAIM_NO_INPUT).getAttribute("value"); }
    public String getLineItemValue()    { return driver.findElement(LINE_ITEM_INPUT).getAttribute("value"); }
    public String getDepositDateValue() { return driver.findElement(DEPOSIT_DATE_INPUT).getAttribute("value"); }
    public String getPaymentDateValue() { return driver.findElement(PAYMENT_DATE_INPUT).getAttribute("value"); }
    public String getClaimAmountValue() { return driver.findElement(CLAIM_AMOUNT_INPUT).getAttribute("value"); }
    public String getCopayAmountValue() { return driver.findElement(COPAY_AMOUNT_INPUT).getAttribute("value"); }
    public String getCommentsValue()    { return driver.findElement(COMMENTS_TEXTAREA).getAttribute("value"); }

    public boolean verifyAll5ReadOnlyFieldsIgnoreTyping() {
        By[] roLocators = {PATIENT_NAME_INPUT, PATIENT_ID_INPUT, CLAIM_NO_INPUT, LINE_ITEM_INPUT, CLAIM_AMOUNT_INPUT};
        for (By loc : roLocators) {
            WebElement el = waitFor(10).until(ExpectedConditions.visibilityOfElementLocated(loc));
            String before = String.valueOf(el.getAttribute("value"));
            try {
                el.sendKeys("HACK99");
            } catch (Exception ignore) {}
            String after = String.valueOf(el.getAttribute("value"));
            if (!before.equals(after)) return false;
        }
        return true;
    }

    public void setDepositDate(String date) { clearAndTypeModifyDate(DEPOSIT_DATE_INPUT, date); }
    public void setPaymentDate(String date) { clearAndTypeModifyDate(PAYMENT_DATE_INPUT, date); }
    public void setCopayAmount(String amt)  { clearAndType(COPAY_AMOUNT_INPUT, amt); }
    public void setComments(String text)    { clearAndType(COMMENTS_TEXTAREA, text); }

    public void clickSubmit() {
        WebElement btn = waitFor(10).until(ExpectedConditions.elementToBeClickable(SUBMIT_BTN));
        scrollAndJsClick(btn);
        sleepMs(1800);
    }

    public void clickSubmitRapidly(int times) {
        for (int i = 0; i < times; i++) {
            try {
                List<WebElement> btns = driver.findElements(SUBMIT_BTN);
                if (!btns.isEmpty()) scrollAndJsClick(btns.get(0));
            } catch (Exception ignore) {}
            sleepMs(120);
        }
        sleepMs(1800);
    }

    public void clickCancel() {
        WebElement btn = waitFor(10).until(ExpectedConditions.elementToBeClickable(CANCEL_BTN));
        scrollAndJsClick(btn);
        waitForPageReady();
        sleepMs(1200);
    }

    public void clickBack() {
        WebElement btn = waitFor(10).until(ExpectedConditions.elementToBeClickable(BACK_BTN));
        scrollAndJsClick(btn);
        waitForPageReady();
        sleepMs(1200);
    }

    public void restoreBaselineRecord() {
        try {
            if (!driver.getCurrentUrl().toLowerCase().contains("/payment/record/modify")) {
                navigateDirectlyToModifyPayment(ConfigReader.get("modifyPayment.paymentId"));
            }
            waitFor(15).until(ExpectedConditions.visibilityOfElementLocated(DEPOSIT_DATE_INPUT));
            setDepositDate(ConfigReader.get("modifyPayment.validDate"));
            setPaymentDate(ConfigReader.get("modifyPayment.validDate"));
            setCopayAmount(ConfigReader.get("modifyPayment.copay"));
            setComments("");
            clickSubmit();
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
        waitForSpinnersGone();
    }
}
