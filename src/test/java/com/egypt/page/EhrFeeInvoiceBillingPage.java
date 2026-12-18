package com.egypt.page;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Base64;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.Inflater;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.egypt.utills.BaseClass;
import com.egypt.utills.UiSync;

/**
 * Page Object Model for EHR Fee Invoice Billing
 * ({@code /ehb-QA/claims/invoice-billing?claimId=<claimId>}).
 * Enforces explicit {@link WebDriverWait} interactions (no Thread.sleep),
 * CSS/{@link By} locators, pure-Java PDF blob text verification, and HIPAA PII masking.
 */
public class EhrFeeInvoiceBillingPage extends BaseClass {

    private static final Duration WAIT_TIMEOUT = UiSync.timeout();

    // Header & Context
    private static final By INVOICE_TITLE = By.cssSelector("h3.claims-inv-title");
    private static final By STATUS_TAG = By.cssSelector(".claims-inv-status-tag");
    private static final By FIELD_LABELS = By.cssSelector(".claims-inv-field-label");
    private static final By FIELD_VALUES = By.cssSelector(".claims-inv-field-value");

    // Service Table (Row 1)
    private static final By SERVICE_ROW_1 = By.cssSelector("tbody tr.ant-table-row[data-row-key='1']");
    private static final By SERVICE_ROW_1_CELLS = By.cssSelector("tbody tr.ant-table-row[data-row-key='1'] td");
    private static final By SERVICE_ROW_1_CODE = By.cssSelector("tbody tr.ant-table-row[data-row-key='1'] .ant-tag");
    private static final By SERVICE_ROW_1_NET = By.cssSelector("tbody tr.ant-table-row[data-row-key='1'] .claims-inv-net-amount");
    private static final By SERVICE_ROW_1_INPUTS = By.cssSelector("tbody tr.ant-table-row[data-row-key='1'] input.ant-input-number-input");
    private static final By SUMMARY_TOTAL = By.cssSelector(".claims-inv-summary-total");
    private static final By TABLE_HEADERS = By.cssSelector(".ant-table-thead th");

    // Discount Panel
    private static final By PERCENTAGE_RADIO = By.cssSelector(".claims-inv-panel input.ant-radio-input[value='percent']");
    private static final By AMOUNT_RADIO = By.cssSelector(".claims-inv-panel input.ant-radio-input[value='amount']");
    private static final By DISCOUNT_INPUT = By.cssSelector(".claims-inv-discount-input input.ant-input-number-input");
    private static final By APPLY_DISCOUNT_BTN = By.cssSelector("button.claims-inv-apply-btn");

    // Financial Summary Panel
    private static final By TOTAL_DISCOUNT_VALUE = By.cssSelector(".claims-inv-totals-value-semi");
    private static final By FINAL_AMOUNT_VALUE = By.cssSelector(".claims-inv-totals-value-bold");
    private static final By BALANCE_DUE_VALUE = By.cssSelector(".claims-inv-balance-value");
    private static final By TOTALS_LABELS = By.cssSelector(".claims-inv-totals-label, .claims-inv-balance-label");

    // Footer Actions
    private static final By SAVE_BTN =
            By.xpath("//div[contains(@class,'claims-inv-footer-actions')]//button[normalize-space()='Save' or .//span[normalize-space()='Save']]");
    private static final By PRINT_INVOICE_BTN =
            By.xpath("//div[contains(@class,'claims-inv-footer-actions')]//button[normalize-space()='Print Invoice' or .//span[normalize-space()='Print Invoice']]");
    private static final By CANCEL_BTN =
            By.xpath("//div[contains(@class,'claims-inv-footer-actions')]//button[normalize-space()='Cancel' or .//span[normalize-space()='Cancel']]");

    // Notifications / Alerts
    private static final By TOAST_MESSAGES = By.cssSelector(".ant-message-notice-content");

    private final WebDriver driver;
    private final WebDriverWait wait;
    private final JavascriptExecutor js;

    public EhrFeeInvoiceBillingPage(WebDriver driver) {
        if (driver == null) {
            throw new IllegalArgumentException("WebDriver is null. Initialize driver before creating EhrFeeInvoiceBillingPage.");
        }
        this.driver = driver;
        this.wait = new WebDriverWait(driver, WAIT_TIMEOUT);
        this.js = (JavascriptExecutor) driver;
    }

    public void waitForPageLoad() {
        wait.until(ExpectedConditions.urlContains("/claims/invoice-billing"));
        wait.until(ExpectedConditions.visibilityOfElementLocated(INVOICE_TITLE));
        wait.until(ExpectedConditions.visibilityOfElementLocated(SERVICE_ROW_1));
        waitForPageReady();
        UiSync.waitForBusyIndicatorsToClear(driver);
    }

    public boolean isDisplayed() {
        return driver.getCurrentUrl().contains("/claims/invoice-billing")
                && !driver.findElements(INVOICE_TITLE).isEmpty();
    }

    public String getClaimId() {
        String title = wait.until(ExpectedConditions.visibilityOfElementLocated(INVOICE_TITLE)).getText().trim();
        Matcher m = Pattern.compile("#(\\d+)").matcher(title);
        if (m.find()) {
            return m.group(1);
        }
        String url = driver.getCurrentUrl();
        Matcher um = Pattern.compile("claimId=(\\d+)").matcher(url);
        return um.find() ? um.group(1) : "";
    }

    public String getStatusText() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(STATUS_TAG)).getText().trim();
    }

    public String getPatientContextField(String labelName) {
        List<WebElement> labels = driver.findElements(FIELD_LABELS);
        List<WebElement> values = driver.findElements(FIELD_VALUES);
        int count = Math.min(labels.size(), values.size());
        for (int i = 0; i < count; i++) {
            if (labels.get(i).getText().trim().equalsIgnoreCase(labelName.trim())) {
                return values.get(i).getText().trim();
            }
        }
        return "";
    }

    public String getServiceCode() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(SERVICE_ROW_1_CODE)).getText().trim();
    }

    public String getServiceDescription() {
        return getRowCellText(3);
    }

    public String getServiceQuantity() {
        return getRowCellText(4);
    }

    public String getServiceRate() {
        return getRowCellText(5);
    }

    public String getServiceTotalRate() {
        return getRowCellText(6);
    }

    public String getServiceNetAmount() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(SERVICE_ROW_1_NET)).getText().trim();
    }

    public String getRowDiscountPercent() {
        List<WebElement> inputs = driver.findElements(SERVICE_ROW_1_INPUTS);
        return inputs.size() >= 1 ? inputs.get(0).getAttribute("value").trim() : "";
    }

    public String getRowDiscountAmount() {
        List<WebElement> inputs = driver.findElements(SERVICE_ROW_1_INPUTS);
        return inputs.size() >= 2 ? inputs.get(1).getAttribute("value").trim() : "";
    }

    public String getSummaryTotalAmount() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(SUMMARY_TOTAL)).getText().trim();
    }

    public String getTotalDiscount() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(TOTAL_DISCOUNT_VALUE)).getText().trim();
    }

    public String getFinalInvoiceAmount() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(FINAL_AMOUNT_VALUE)).getText().trim();
    }

    public String getBalanceDue() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(BALANCE_DUE_VALUE)).getText().trim();
    }

    public String getSummaryFieldByLabel(String labelContains) {
        By valueLocator = By.xpath(
                "//div[contains(@class,'claims-inv-totals-label') and contains(normalize-space(),'" + labelContains
                        + "')]/following-sibling::div[1]");
        return wait.until(ExpectedConditions.visibilityOfElementLocated(valueLocator)).getText().trim();
    }

    public boolean hasEgpCurrencyLabels() {
        boolean tableHasEgp = driver.findElements(TABLE_HEADERS).stream()
                .anyMatch(h -> h.getText().contains("EGP"));
        boolean summaryHasEgp = driver.findElements(TOTALS_LABELS).stream()
                .anyMatch(l -> l.getText().contains("EGP"));
        return tableHasEgp && summaryHasEgp;
    }

    public void selectDiscountMode(String mode) {
        By radioLocator = "amount".equalsIgnoreCase(mode.trim()) ? AMOUNT_RADIO : PERCENTAGE_RADIO;
        WebElement radio = wait.until(ExpectedConditions.presenceOfElementLocated(radioLocator));
        if (!radio.isSelected()) {
            scrollAndJsClick(radio);
            wait.until(d -> d.findElement(radioLocator).isSelected());
        }
    }

    public void applyDiscount(String mode, String value) {
        selectDiscountMode(mode);
        WebElement input = wait.until(ExpectedConditions.presenceOfElementLocated(DISCOUNT_INPUT));
        scrollIntoView(input);
        js.executeScript("arguments[0].focus();", input);
        input.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        if (value != null && !value.isEmpty()) {
            input.sendKeys(value);
        }
        input.sendKeys(Keys.TAB);

        WebElement applyBtn = wait.until(ExpectedConditions.elementToBeClickable(APPLY_DISCOUNT_BTN));
        String finalBefore = driver.findElement(FINAL_AMOUNT_VALUE).getText().trim();
        String discountBefore = driver.findElement(TOTAL_DISCOUNT_VALUE).getText().trim();
        scrollAndJsClick(applyBtn);
        UiSync.waitForBusyIndicatorsToClear(driver);
        waitForCalculationToSettle(finalBefore, discountBefore);
        UiSync.pace();
    }

    /**
     * Waits for the recalculated totals. Invalid or unchanged discounts legitimately leave the totals
     * as they were, so a short bounded wait is used and "no change" is accepted once it expires.
     */
    private void waitForCalculationToSettle(String finalBefore, String discountBefore) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(3)).until(d ->
                    !d.findElement(FINAL_AMOUNT_VALUE).getText().trim().equals(finalBefore)
                    || !d.findElement(TOTAL_DISCOUNT_VALUE).getText().trim().equals(discountBefore));
        } catch (TimeoutException unchanged) {
            // Totals did not change (same, invalid or blank discount) - this is a valid outcome.
        }
    }

    public void applyPercentageDiscount(String percentValue) {
        applyDiscount("percent", percentValue);
    }

    public void applyFixedAmountDiscount(String amountValue) {
        applyDiscount("amount", amountValue);
    }

    public String getDiscountInputValue() {
        WebElement input = wait.until(ExpectedConditions.presenceOfElementLocated(DISCOUNT_INPUT));
        String val = input.getAttribute("value");
        return val == null ? "" : val.trim();
    }

    public String getLatestToastMessage() {
        List<WebElement> toasts = driver.findElements(TOAST_MESSAGES);
        if (toasts.isEmpty()) {
            return "";
        }
        return toasts.get(toasts.size() - 1).getText().trim();
    }

    public String clickSaveAndWaitForToast() {
        int beforeCount = driver.findElements(TOAST_MESSAGES).size();
        WebElement saveBtn = wait.until(ExpectedConditions.presenceOfElementLocated(SAVE_BTN));
        scrollAndJsClick(saveBtn);
        wait.until(d -> {
            List<WebElement> toasts = d.findElements(TOAST_MESSAGES);
            return toasts.size() > beforeCount
                    || toasts.stream().anyMatch(t -> t.getText().toLowerCase().contains("saved"));
        });
        UiSync.waitForBusyIndicatorsToClear(driver);
        String toast = getLatestToastMessage();
        UiSync.pace();
        return toast;
    }

    public void clickSaveRaw() {
        WebElement saveBtn = wait.until(ExpectedConditions.presenceOfElementLocated(SAVE_BTN));
        scrollAndJsClick(saveBtn);
    }

    public void clickCancel() {
        WebElement cancelBtn = wait.until(ExpectedConditions.presenceOfElementLocated(CANCEL_BTN));
        scrollAndJsClick(cancelBtn);
        UiSync.pace();
    }

    /**
     * Clicks Print Invoice, intercepts the generated PDF Blob from {@code URL.createObjectURL},
     * closes the opened preview tab, and returns the extracted PDF text.
     */
    public PdfCaptureResult printInvoiceAndCapturePdf() {
        js.executeScript(
                "window.__lastPdfB64 = null;\n"
                + "window.__lastPdfType = null;\n"
                + "if (!window.__origCreateObjectURL) { window.__origCreateObjectURL = URL.createObjectURL.bind(URL); }\n"
                + "URL.createObjectURL = function(blob) {\n"
                + "  window.__lastPdfType = blob && blob.type ? blob.type : '';\n"
                + "  const reader = new FileReader();\n"
                + "  reader.onloadend = () => {\n"
                + "    if (reader.result && typeof reader.result === 'string') {\n"
                + "      window.__lastPdfB64 = reader.result.split(',')[1];\n"
                + "    }\n"
                + "  };\n"
                + "  reader.readAsDataURL(blob);\n"
                + "  return window.__origCreateObjectURL(blob);\n"
                + "};");

        String originalHandle = driver.getWindowHandle();
        Set<String> handlesBefore = driver.getWindowHandles();

        WebElement printBtn = wait.until(ExpectedConditions.presenceOfElementLocated(PRINT_INVOICE_BTN));
        scrollAndJsClick(printBtn);

        String base64Pdf = wait.until(d -> (String) ((JavascriptExecutor) d).executeScript("return window.__lastPdfB64;"));
        String contentType = (String) js.executeScript("return window.__lastPdfType || '';");

        // The preview tab can open slightly after the PDF data is ready; wait briefly for it
        try {
            new WebDriverWait(driver, Duration.ofSeconds(5))
                    .until(d -> d.getWindowHandles().size() > handlesBefore.size());
        } catch (TimeoutException noNewTab) {
            // Some browsers render the blob inline without a new tab.
        }

        // Close any new PDF preview tab so subsequent steps stay cleanly on the main window
        Set<String> handlesAfter = driver.getWindowHandles();
        boolean openedNewTab = handlesAfter.size() > handlesBefore.size();
        for (String handle : handlesAfter) {
            if (!handlesBefore.contains(handle)) {
                driver.switchTo().window(handle);
                driver.close();
            }
        }
        driver.switchTo().window(originalHandle);

        byte[] pdfBytes = Base64.getDecoder().decode(base64Pdf);
        String header = new String(pdfBytes, 0, Math.min(8, pdfBytes.length), StandardCharsets.ISO_8859_1);
        String extractedText = extractPdfText(pdfBytes);
        UiSync.pace();

        return new PdfCaptureResult(pdfBytes.length, contentType, header.startsWith("%PDF-"), openedNewTab, extractedText);
    }

    /**
     * HIPAA Test Hygiene helper: masks patient names before logging or attaching to assertion failures.
     */
    public static String maskPatientName(String rawName) {
        if (rawName == null || rawName.isBlank()) {
            return "[REDACTED]";
        }
        String[] parts = rawName.trim().split("\\s+");
        StringBuilder masked = new StringBuilder();
        for (String p : parts) {
            if (masked.length() > 0) {
                masked.append(' ');
            }
            masked.append(p.charAt(0)).append("***");
        }
        return masked.toString();
    }

    private String getRowCellText(int cellIndex) {
        List<WebElement> cells = wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(SERVICE_ROW_1_CELLS));
        if (cellIndex >= cells.size()) {
            return "";
        }
        return cells.get(cellIndex).getText().trim();
    }

    private void scrollIntoView(WebElement element) {
        js.executeScript("arguments[0].scrollIntoView({block:'center'});", element);
    }

    private void scrollAndJsClick(WebElement element) {
        scrollIntoView(element);
        js.executeScript("arguments[0].click();", element);
    }

    private static String extractPdfText(byte[] pdfBytes) {
        String raw = new String(pdfBytes, StandardCharsets.ISO_8859_1);
        StringBuilder sb = new StringBuilder();
        Pattern streamPattern = Pattern.compile("stream\\r?\\n(.*?)\\r?\\nendstream", Pattern.DOTALL);
        Matcher streamMatcher = streamPattern.matcher(raw);
        Pattern textLiteralPattern = Pattern.compile("\\(([^()\\\\]*(?:\\\\.[^()\\\\]*)*)\\)");

        while (streamMatcher.find()) {
            byte[] streamData = streamMatcher.group(1).getBytes(StandardCharsets.ISO_8859_1);
            String decoded = tryInflate(streamData);
            if (decoded == null) {
                decoded = streamMatcher.group(1);
            }
            Matcher textMatcher = textLiteralPattern.matcher(decoded);
            while (textMatcher.find()) {
                String token = textMatcher.group(1)
                        .replace("\\(", "(")
                        .replace("\\)", ")")
                        .replace("\\\\", "\\");
                sb.append(token).append(' ');
            }
        }
        return sb.toString().replaceAll("\\s+", " ").trim();
    }

    private static String tryInflate(byte[] data) {
        Inflater inflater = new Inflater();
        try {
            inflater.setInput(data);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buffer = new byte[4096];
            while (!inflater.finished()) {
                int count = inflater.inflate(buffer);
                if (count == 0) {
                    break;
                }
                out.write(buffer, 0, count);
            }
            return out.size() > 0 ? out.toString(StandardCharsets.ISO_8859_1) : null;
        } catch (Exception e) {
            return null;
        } finally {
            inflater.end();
        }
    }

    public static class PdfCaptureResult {
        private final int byteLength;
        private final String contentType;
        private final boolean validPdfHeader;
        private final boolean openedNewTab;
        private final String extractedText;

        public PdfCaptureResult(int byteLength, String contentType, boolean validPdfHeader,
                boolean openedNewTab, String extractedText) {
            this.byteLength = byteLength;
            this.contentType = contentType;
            this.validPdfHeader = validPdfHeader;
            this.openedNewTab = openedNewTab;
            this.extractedText = extractedText;
        }

        public int getByteLength() {
            return byteLength;
        }

        public String getContentType() {
            return contentType;
        }

        public boolean isValidPdfHeader() {
            return validPdfHeader;
        }

        public boolean isOpenedNewTab() {
            return openedNewTab;
        }

        public String getExtractedText() {
            return extractedText;
        }
    }
}
