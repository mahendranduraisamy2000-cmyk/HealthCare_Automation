package com.egypt.page;

import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.egypt.utills.BaseClass;

/**
 * Page Object for Create Copay (/copay/create) launched via "+ Advance Payment" on ER / IP Invoice Details.
 * Prioritizes By.id and CSS selectors with 15-second explicit WebDriverWait (zero Thread.sleep).
 */
public class ErIpAdvancePaymentPage extends BaseClass {

    public static final String COPAY_CREATE_PATH = "/copay/create";

    // ---------- Heading & Top Navigation ----------
    private static final By PAGE_TITLE = By.cssSelector("main h1, main h2, main h3");
    private static final By GO_BACK_BTN = By.xpath("//main//button[contains(normalize-space(),'Go Back')]");

    // ---------- Locked Patient Info Inputs (verified live DOM: first 3 disabled inputs) ----------
    private static final By DISABLED_PATIENT_INPUTS = By.cssSelector("main input[disabled]");

    // ---------- Verified Live DOM Input IDs ----------
    private static final By PHYSICIAN_SELECT = By.id("doid");
    private static final By INSURANCE_SELECT = By.id("insno");
    private static final By LOCATION_SELECT = By.id("oid");
    private static final By COPAY_AMOUNT_INPUT = By.id("coamt");
    private static final By AMOUNT_PAID_INPUT = By.id("pamt");
    private static final By SERVICE_DATE_INPUT = By.id("servicedate");
    private static final By DEPOSIT_DATE_INPUT = By.id("depdate");
    private static final By PAYMENT_DATE_INPUT = By.id("paymentdate");
    private static final By FILE_REF_INPUT = By.id("filereff");
    private static final By REMARKS_TEXTAREA = By.id("rem");

    // ---------- Action Buttons ----------
    private static final By SUBMIT_BTN = By.cssSelector("main button[type='submit']");
    private static final By CONFIRM_SUBMIT_BTN = By.xpath(
            "//main//button[contains(normalize-space(),'Submit') and not(@disabled)]");
    private static final By BACK_TO_EDIT_BTN = By.xpath(
            "//main//button[contains(normalize-space(),'Back to Edit')]");
    private static final By CANCEL_BTN = By.xpath("//main//button[@type='button' and normalize-space()='Cancel']");

    // ---------- Feedback & Loaders ----------
    private static final By FIELD_ERRORS = By.cssSelector(".ant-form-item-explain-error");
    private static final By TOAST_MESSAGES = By.cssSelector(
            ".ant-message-notice-content, .ant-notification-notice-message, .ant-notification-notice-description, .ant-alert-error .ant-alert-message, .ant-alert-warning .ant-alert-message");
    private static final By LOADING_SPINNER = By.cssSelector(".ant-spin-spinning, main button.ant-btn-loading");

    private final WebDriver driver;
    private final WebDriverWait wait;

    public ErIpAdvancePaymentPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    public void waitForPageLoaded() {
        wait.until(ExpectedConditions.urlContains(COPAY_CREATE_PATH));
        wait.until(ExpectedConditions.visibilityOfElementLocated(AMOUNT_PAID_INPUT));
        wait.until(ExpectedConditions.visibilityOfElementLocated(SUBMIT_BTN));
        waitForLoadersToClear();
        // Wait for async patient + lookup APIs to finish hydrating locked patient fields & Location
        try {
            wait.until(d -> {
                try {
                    List<WebElement> disabledInputs = d.findElements(DISABLED_PATIENT_INPUTS);
                    boolean patientHydrated = disabledInputs.size() >= 3
                            && !safeVal(disabledInputs.get(0)).isEmpty()
                            && !safeVal(disabledInputs.get(1)).isEmpty()
                            && !safeVal(disabledInputs.get(2)).isEmpty();
                    if (!patientHydrated) {
                        return false;
                    }
                    List<WebElement> locInputs = d.findElements(LOCATION_SELECT);
                    if (locInputs.isEmpty()) {
                        return false;
                    }
                    WebElement select = locInputs.get(0)
                            .findElement(By.xpath("./ancestor::div[contains(@class,'ant-select')][1]"));
                    List<WebElement> items = select.findElements(By.cssSelector(".ant-select-selection-item"));
                    return !items.isEmpty() && !items.get(0).getText().trim().isEmpty();
                } catch (StaleElementReferenceException e) {
                    return false;
                }
            });
        } catch (TimeoutException ignored) {
            // Let downstream assertions report exact missing field cleanly
        }
    }

    public boolean isOnCreateCopayPage() {
        return driver.getCurrentUrl().contains(COPAY_CREATE_PATH)
                && !driver.findElements(AMOUNT_PAID_INPUT).isEmpty();
    }

    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }

    public String getPageHeading() {
        for (WebElement h : driver.findElements(PAGE_TITLE)) {
            String t = h.getText().trim();
            if (!t.isEmpty()) return t;
        }
        return "";
    }

    /**
     * Returns pre-population and disabled status without exposing patient PII in logs.
     */
    public Map<String, Object> getPrepopulatedState() {
        Map<String, Object> state = new LinkedHashMap<>();
        List<WebElement> disabledInputs = driver.findElements(DISABLED_PATIENT_INPUTS);
        state.put("disabledPatientFieldCount", disabledInputs.size());
        boolean first3Populated = disabledInputs.size() >= 3
                && !safeVal(disabledInputs.get(0)).isEmpty()
                && !safeVal(disabledInputs.get(1)).isEmpty()
                && !safeVal(disabledInputs.get(2)).isEmpty();
        state.put("patientFieldsLockedAndPopulated", first3Populated);
        state.put("physicianSelected", getAntSelectValue(PHYSICIAN_SELECT));
        state.put("insuranceSelected", getAntSelectValue(INSURANCE_SELECT));
        state.put("locationSelected", getAntSelectValue(LOCATION_SELECT));
        state.put("copayAmount", safeVal(wait.until(ExpectedConditions.presenceOfElementLocated(COPAY_AMOUNT_INPUT))));
        state.put("copayAmountDisabled", !driver.findElement(COPAY_AMOUNT_INPUT).isEnabled());
        state.put("serviceDate", safeVal(driver.findElement(SERVICE_DATE_INPUT)));
        state.put("depositDate", safeVal(driver.findElement(DEPOSIT_DATE_INPUT)));
        state.put("paymentDate", safeVal(driver.findElement(PAYMENT_DATE_INPUT)));
        state.put("copayRadioChecked", isRadioChecked("C"));
        state.put("cashRadioChecked", isRadioChecked("Cash"));
        return state;
    }

    public void enterAmountPaid(String amount) {
        WebElement input = wait.until(ExpectedConditions.visibilityOfElementLocated(AMOUNT_PAID_INPUT));
        clearAndType(input, amount);
    }

    public void selectPaymentType(String valueCode) {
        // C = Copay, O = Other Payment, B = Copay & Other Payment
        By radio = By.cssSelector("main input[type='radio'][value='" + valueCode + "']");
        WebElement input = wait.until(ExpectedConditions.presenceOfElementLocated(radio));
        WebElement label = input.findElement(By.xpath("./ancestor::label[1]"));
        safeClickElement(label);
    }

    public void selectPaymentMode(String mode) {
        // Cash, Check, Credit Card
        By radio = By.cssSelector("main input[type='radio'][value='" + mode + "']");
        WebElement input = wait.until(ExpectedConditions.presenceOfElementLocated(radio));
        WebElement label = input.findElement(By.xpath("./ancestor::label[1]"));
        safeClickElement(label);
    }

    public boolean isRadioChecked(String radioValue) {
        List<WebElement> els = driver.findElements(By.cssSelector("main input[type='radio'][value='" + radioValue + "']"));
        return !els.isEmpty() && els.get(0).isSelected();
    }

    public void enterFileRefNo(String refNo) {
        WebElement input = wait.until(ExpectedConditions.visibilityOfElementLocated(FILE_REF_INPUT));
        clearAndType(input, refNo);
    }

    public void enterRemarks(String remarks) {
        WebElement input = wait.until(ExpectedConditions.visibilityOfElementLocated(REMARKS_TEXTAREA));
        clearAndType(input, remarks);
    }

    public String getRemarksValue() {
        return safeVal(wait.until(ExpectedConditions.visibilityOfElementLocated(REMARKS_TEXTAREA)));
    }

    public void clearDateField(String fieldId) {
        WebElement input = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id(fieldId)));
        WebElement picker = input.findElement(By.xpath("./ancestor::div[contains(@class,'ant-picker')][1]"));
        new Actions(driver).moveToElement(picker).perform();
        List<WebElement> clearBtns = picker.findElements(By.cssSelector(".ant-picker-clear"));
        if (!clearBtns.isEmpty()) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", clearBtns.get(0));
        } else {
            input.click();
            input.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE, Keys.ENTER);
        }
    }

    public void clickSubmit() {
        installXhrHook();
        safeClick(SUBMIT_BTN);
        waitForLoadersToClear();
    }

    /**
     * Handles the 2-step Create Patient Pay / Create Copay confirmation screen:
     * waits for "Confirm Patient Pay details before saving" / "Back to Edit" review view
     * and clicks the confirmation Submit button (zero Thread.sleep).
     */
    public boolean clickConfirmSubmitIfDisplayed() {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(8)).until(d ->
                    !d.findElements(BACK_TO_EDIT_BTN).isEmpty()
                            || (d.findElement(By.tagName("main")).getText().contains("Confirm Patient Pay"))
                            || !d.getCurrentUrl().contains(COPAY_CREATE_PATH)
                            || !getFieldValidationErrors().isEmpty());
        } catch (TimeoutException ignored) {
        }
        boolean onConfirmScreen = !driver.findElements(BACK_TO_EDIT_BTN).isEmpty()
                || (!driver.findElements(By.tagName("main")).isEmpty()
                        && driver.findElement(By.tagName("main")).getText().contains("Confirm Patient Pay"));
        if (onConfirmScreen) {
            safeClick(CONFIRM_SUBMIT_BTN);
            waitForLoadersToClear();
            return true;
        }
        return false;
    }

    private void installXhrHook() {
        try {
            ((JavascriptExecutor) driver).executeScript(
                    "if (!window.__copayHooked) {"
                            + "  window.__copayHooked = true; window.__copayNet = [];"
                            + "  var origFetch = window.fetch;"
                            + "  if (origFetch) { window.fetch = function() {"
                            + "    var url = arguments[0] && arguments[0].url ? arguments[0].url : String(arguments[0]);"
                            + "    return origFetch.apply(this, arguments).then(function(res) {"
                            + "      window.__copayNet.push(res.status + ' ' + url); return res;"
                            + "    }).catch(function(err) {"
                            + "      window.__copayNet.push('ERR ' + url); throw err;"
                            + "    });"
                            + "  }; }"
                            + "  var origOpen = XMLHttpRequest.prototype.open;"
                            + "  var origSend = XMLHttpRequest.prototype.send;"
                            + "  XMLHttpRequest.prototype.open = function(m, u) { this.__u = m + ' ' + u; return origOpen.apply(this, arguments); };"
                            + "  XMLHttpRequest.prototype.send = function() {"
                            + "    this.addEventListener('loadend', function() { window.__copayNet.push(this.status + ' ' + (this.__u || '')); });"
                            + "    return origSend.apply(this, arguments);"
                            + "  };"
                            + "} else { window.__copayNet = []; }");
        } catch (Exception ignored) {
        }
    }

    public String getSubmitDiagnostics() {
        try {
            Object res = ((JavascriptExecutor) driver).executeScript(
                    "var modals = Array.from(document.querySelectorAll('.ant-modal-content')).filter(function(el){"
                            + "  var s = window.getComputedStyle(el); return s.display !== 'none' && s.visibility !== 'hidden';"
                            + "}).map(function(el){ return (el.innerText || '').trim().replace(/\\s+/g,' '); });"
                            + "var errs = Array.from(document.querySelectorAll('.ant-form-item-explain-error, .ant-message-notice-content, .ant-notification-notice, [role=\"alert\"]'))"
                            + "  .map(function(el){ return (el.innerText || '').trim().replace(/\\s+/g,' '); }).filter(Boolean);"
                            + "var sub = document.querySelector('main button[type=\"submit\"]');"
                            + "var pamt = document.getElementById('pamt'); var doid = document.getElementById('doid');"
                            + "var insno = document.getElementById('insno'); var oid = document.getElementById('oid');"
                            + "function selTxt(el){ if(!el) return 'NONE'; var s=el.closest('.ant-select'); var it=s?s.querySelector('.ant-select-selection-item'):null; return it?it.innerText.trim():'EMPTY'; }"
                            + "return 'url=' + window.location.href"
                            + "  + ' | btn=' + (sub ? (sub.innerText.trim() + ':disabled=' + sub.disabled) : 'NONE')"
                            + "  + ' | pamt=' + (pamt ? pamt.value : 'NONE')"
                            + "  + ' | doid=' + selTxt(doid) + ' | insno=' + selTxt(insno) + ' | oid=' + selTxt(oid)"
                            + "  + ' | errs=' + JSON.stringify(errs)"
                            + "  + ' | net=' + JSON.stringify(window.__copayNet || [])"
                            + "  + ' | modals=' + JSON.stringify(modals);");
            return res == null ? "" : String.valueOf(res);
        } catch (Exception e) {
            return "diag-error=" + e.getMessage();
        }
    }

    /**
     * Waits (explicit WebDriverWait, zero Thread.sleep) for Create Copay submission to either
     * redirect back to ER / IP Invoice Details or display a toast / inline validation response.
     */
    public void waitForSubmitToComplete() {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(10)).until(d ->
                    !d.getCurrentUrl().contains(COPAY_CREATE_PATH)
                            || !getToastOrAlertText().isEmpty()
                            || !getFieldValidationErrors().isEmpty());
        } catch (TimeoutException ignored) {
            // Let caller assert final URL/payment persistence state cleanly
        }
        waitForLoadersToClear();
    }

    public void clickGoBack() {
        safeClick(GO_BACK_BTN);
        wait.until(ExpectedConditions.urlContains(ErIpInvoiceDetailsPage.DETAILS_PATH));
    }

    public void clickCancel() {
        safeClick(CANCEL_BTN);
        wait.until(ExpectedConditions.urlContains(ErIpInvoiceDetailsPage.DETAILS_PATH));
    }

    public List<String> getFieldValidationErrors() {
        List<String> errs = new ArrayList<>();
        for (WebElement e : driver.findElements(FIELD_ERRORS)) {
            if (e.isDisplayed() && !e.getText().trim().isEmpty()) {
                errs.add(e.getText().trim());
            }
        }
        return errs;
    }

    public String getToastOrAlertText() {
        StringBuilder sb = new StringBuilder();
        for (WebElement e : driver.findElements(TOAST_MESSAGES)) {
            try {
                if (e.isDisplayed()) {
                    String t = e.getText().trim();
                    if (!t.isEmpty()) {
                        if (sb.length() > 0) sb.append(" | ");
                        sb.append(t);
                    }
                }
            } catch (StaleElementReferenceException ignored) {
            }
        }
        return sb.toString();
    }

    public boolean hasHorizontalOverflow() {
        Object res = ((JavascriptExecutor) driver).executeScript(
                "return document.documentElement.scrollWidth > (window.innerWidth + 24);");
        return Boolean.TRUE.equals(res);
    }

    // ---------- Helpers ----------
    private String getAntSelectValue(By inputLocator) {
        WebElement input = wait.until(ExpectedConditions.presenceOfElementLocated(inputLocator));
        WebElement select = input.findElement(By.xpath("./ancestor::div[contains(@class,'ant-select')][1]"));
        List<WebElement> item = select.findElements(By.cssSelector(".ant-select-selection-item"));
        return item.isEmpty() ? "" : item.get(0).getText().trim();
    }

    private void clearAndType(WebElement input, String value) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", input);
        input.click();
        input.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        if (value != null && !value.isEmpty()) {
            input.sendKeys(value);
        }
    }

    private String safeVal(WebElement el) {
        String v = el.getDomProperty("value");
        return v == null ? "" : v.trim();
    }

    private void safeClick(By locator) {
        WebElement el = wait.until(ExpectedConditions.elementToBeClickable(locator));
        safeClickElement(el);
    }

    private void safeClickElement(WebElement el) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", el);
        try {
            el.click();
        } catch (ElementClickInterceptedException e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", el);
        }
    }

    private void waitForLoadersToClear() {
        try {
            wait.until(ExpectedConditions.invisibilityOfElementLocated(LOADING_SPINNER));
        } catch (TimeoutException ignored) {
        }
    }
}
