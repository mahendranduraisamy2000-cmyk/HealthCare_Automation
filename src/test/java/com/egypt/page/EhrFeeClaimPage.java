package com.egypt.page;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.egypt.utills.BaseClass;
import com.egypt.utills.UiSync;

/**
 * Page Object Model for the EHR Fee creation screen
 * ({@code /ehb-QA/superbill/ehr-fee-claim?pid=<patientId>}).
 */
public class EhrFeeClaimPage extends BaseClass {

    private static final Duration WAIT_TIMEOUT = UiSync.timeout();

    private static final By PAGE_HEADING = By.xpath("//h2[normalize-space()='EHR Fee']");
    private static final By PATIENT_NAME_INPUT = By.id("patientName");
    private static final By PATIENT_ID_INPUT = By.id("pid");
    private static final By EHR_VISIT_FEE_RADIO = By.cssSelector("input[name='feeType'][value='EHR001']");
    private static final By EHR_ANNUAL_FEE_RADIO = By.cssSelector("input[name='feeType'][value='EHR002']");
    private static final By SEARCH_PATIENT_BTN =
            By.xpath("//button[@type='button' and (normalize-space()='Search Patient' or .//span[normalize-space()='Search Patient'])]");
    private static final By CREATE_BTN =
            By.cssSelector("form button[type='submit']");

    private final WebDriver driver;
    private final WebDriverWait wait;
    private final JavascriptExecutor js;

    public EhrFeeClaimPage(WebDriver driver) {
        if (driver == null) {
            throw new IllegalArgumentException("WebDriver is null. Initialize driver before creating EhrFeeClaimPage.");
        }
        this.driver = driver;
        this.wait = new WebDriverWait(driver, WAIT_TIMEOUT);
        this.js = (JavascriptExecutor) driver;
    }

    public void waitForPageLoad() {
        wait.until(ExpectedConditions.urlContains("/superbill/ehr-fee-claim"));
        wait.until(ExpectedConditions.visibilityOfElementLocated(PAGE_HEADING));
        wait.until(ExpectedConditions.visibilityOfElementLocated(PATIENT_ID_INPUT));
        waitForPageReady();
        UiSync.waitForBusyIndicatorsToClear(driver);
    }

    public boolean isDisplayed() {
        return driver.getCurrentUrl().contains("/superbill/ehr-fee-claim")
                && !driver.findElements(PAGE_HEADING).isEmpty();
    }

    public String getDisplayedPatientId() {
        WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(PATIENT_ID_INPUT));
        String val = el.getAttribute("value");
        return val == null ? "" : val.trim();
    }

    public String getDisplayedPatientName() {
        WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(PATIENT_NAME_INPUT));
        String val = el.getAttribute("value");
        return val == null ? "" : val.trim();
    }

    public boolean isEhrVisitFeeSelected() {
        return wait.until(ExpectedConditions.presenceOfElementLocated(EHR_VISIT_FEE_RADIO)).isSelected();
    }

    public void selectEhrVisitFee() {
        WebElement radio = wait.until(ExpectedConditions.presenceOfElementLocated(EHR_VISIT_FEE_RADIO));
        if (!radio.isSelected()) {
            js.executeScript("arguments[0].scrollIntoView({block:'center'}); arguments[0].click();", radio);
            wait.until(d -> d.findElement(EHR_VISIT_FEE_RADIO).isSelected());
            UiSync.pace();
        }
    }

    public void selectEhrAnnualFee() {
        WebElement radio = wait.until(ExpectedConditions.presenceOfElementLocated(EHR_ANNUAL_FEE_RADIO));
        if (!radio.isSelected()) {
            js.executeScript("arguments[0].scrollIntoView({block:'center'}); arguments[0].click();", radio);
            wait.until(d -> d.findElement(EHR_ANNUAL_FEE_RADIO).isSelected());
            UiSync.pace();
        }
    }

    public void clickSearchPatient() {
        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(SEARCH_PATIENT_BTN));
        js.executeScript("arguments[0].scrollIntoView({block:'center'}); arguments[0].click();", btn);
        wait.until(ExpectedConditions.urlContains("/patient/search"));
        UiSync.pace();
    }

    public void clickCreateAndOpenInvoiceBilling() {
        selectEhrVisitFee();
        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(CREATE_BTN));
        js.executeScript("arguments[0].scrollIntoView({block:'center'}); arguments[0].click();", btn);
        wait.until(ExpectedConditions.urlContains("/claims/invoice-billing"));
        UiSync.waitForBusyIndicatorsToClear(driver);
        UiSync.pace();
    }
}
