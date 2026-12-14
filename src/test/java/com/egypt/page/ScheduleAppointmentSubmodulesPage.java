package com.egypt.page;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.egypt.utills.BaseClass;
import com.egypt.utills.ConfigReader;

public class ScheduleAppointmentSubmodulesPage extends BaseClass {

    private final WebDriver driver;

    public ScheduleAppointmentSubmodulesPage(WebDriver driver) {
        if (driver == null) {
            throw new IllegalArgumentException("WebDriver is NULL. Initialize driver before creating ScheduleAppointmentSubmodulesPage.");
        }
        this.driver = driver;
    }

    // ---------- Common Helpers ----------
    public void openRelativePath(String relativePath) {
        String base = ConfigReader.get("app.url").replaceAll("/+$", "");
        enterApplnUrl(base + relativePath);
    }

    public void openRelativePathWithoutLogin(String relativePath) {
        driver.manage().deleteAllCookies();
        ((JavascriptExecutor) driver).executeScript("window.localStorage.clear(); window.sessionStorage.clear();");
        openRelativePath(relativePath);
        new WebDriverWait(driver, Duration.ofSeconds(15))
            .until(ExpectedConditions.urlContains("/login"));
    }

    public void openScheduleAppointmentWithPatient(String pid) {
        openRelativePath("/appointment/new-horizontal?pid=" + pid);
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("firstName")));
        wait.until(d -> !getInputValueById("patientid").trim().isEmpty());
    }

    public void waitForUrlContains(String fragment) {
        new WebDriverWait(driver, Duration.ofSeconds(15))
            .until(ExpectedConditions.urlContains(fragment));
    }

    public void waitForHeadingContaining(String expectedText) {
        new WebDriverWait(driver, Duration.ofSeconds(25))
            .until(ExpectedConditions.visibilityOfElementLocated(By.xpath(
                "//h1[contains(normalize-space(),'" + expectedText + "')]"
                    + " | //h2[contains(normalize-space(),'" + expectedText + "')]"
                    + " | //h3[contains(normalize-space(),'" + expectedText + "')]"
            )));
    }

    public void clickButtonByText(String text) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        By locator = By.xpath("//button[normalize-space()='" + text + "' or .//span[normalize-space()='" + text + "']]");
        for (int attempt = 0; attempt < 3; attempt++) {
            try {
                WebElement btn = wait.until(ExpectedConditions.presenceOfElementLocated(locator));
                ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'}); arguments[0].click();", btn);
                return;
            } catch (org.openqa.selenium.StaleElementReferenceException ignored) {
            }
        }
    }

    public boolean isButtonVisible(String text) {
        List<WebElement> btns = driver.findElements(By.xpath(
            "//button[normalize-space()='" + text + "' or .//span[normalize-space()='" + text + "']]"
        ));
        return !btns.isEmpty() && displayedMethod(btns.get(0));
    }

    public boolean isButtonDisabled(String text) {
        List<WebElement> btns = driver.findElements(By.xpath(
            "//button[normalize-space()='" + text + "' or .//span[normalize-space()='" + text + "']]"
        ));
        if (btns.isEmpty()) return false;
        return !btns.get(0).isEnabled() || btns.get(0).getDomAttribute("disabled") != null;
    }

    public boolean isButtonEnabled(String text) {
        List<WebElement> btns = driver.findElements(By.xpath(
            "//button[normalize-space()='" + text + "' or .//span[normalize-space()='" + text + "']]"
        ));
        if (btns.isEmpty()) return false;
        return btns.get(0).isEnabled() && btns.get(0).getDomAttribute("disabled") == null;
    }

    public void clickRadioByLabel(String labelText) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        WebElement radio = wait.until(ExpectedConditions.presenceOfElementLocated(
            By.xpath("//label[contains(@class,'ant-radio-wrapper') and contains(normalize-space(),'" + labelText + "')]")
        ));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'}); arguments[0].click();", radio);
    }

    public boolean isRadioCheckedByLabel(String labelText) {
        List<WebElement> radios = driver.findElements(By.xpath(
            "//label[contains(@class,'ant-radio-wrapper') and contains(normalize-space(),'" + labelText + "')]"
        ));
        if (radios.isEmpty()) return false;
        String cls = radios.get(0).getDomAttribute("class");
        return cls != null && cls.contains("ant-radio-wrapper-checked");
    }

    public void closeActiveModal() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.until(d -> !getVisibleModalText().isEmpty());
        ((JavascriptExecutor) driver).executeScript(
            "var wraps = Array.from(document.querySelectorAll('.ant-modal-wrap')).filter(function(w){ return window.getComputedStyle(w).display !== 'none'; });" +
            "if (wraps.length) { var btn = wraps[wraps.length - 1].querySelector('.ant-modal-close'); if (btn) btn.click(); }"
        );
        wait.until(d -> getVisibleModalText().isEmpty());
    }

    public void clickBreadcrumbLink(String linkText) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        WebElement link = wait.until(ExpectedConditions.presenceOfElementLocated(
            By.xpath("//*[contains(@class,'ant-breadcrumb')]//a[normalize-space()='" + linkText + "']")
        ));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'}); arguments[0].click();", link);
    }

    public boolean hasFileInputPresent() {
        return !driver.findElements(By.cssSelector("input[type='file']")).isEmpty();
    }

    public int getRadioCountOnPage() {
        return driver.findElements(By.cssSelector("input[type='radio']")).size();
    }

    public boolean hasHorizontalOverflow() {
        Object res = ((JavascriptExecutor) driver).executeScript(
            "return document.documentElement.scrollWidth > (document.documentElement.clientWidth + 40);"
        );
        return Boolean.TRUE.equals(res);
    }

    public void waitForPageSettled(String expectedUrlPart, String expectedHeading) {
        waitForUrlContains(expectedUrlPart);
        waitForHeadingContaining(expectedHeading);
    }

    public String getMainContentText() {
        Object res = ((JavascriptExecutor) driver).executeScript(
            "var m = document.querySelector('main, .ant-layout-content'); return m ? m.innerText.replace(/\\s+/g,' ').trim() : document.body.innerText.replace(/\\s+/g,' ').trim();"
        );
        return res == null ? "" : String.valueOf(res);
    }

    public String getBreadcrumbText() {
        List<WebElement> b = driver.findElements(By.cssSelector(".ant-breadcrumb"));
        return b.isEmpty() ? "" : b.get(0).getText().replaceAll("\\s+", " ").trim();
    }

    public String getInputValueById(String id) {
        List<WebElement> els = driver.findElements(By.id(id));
        if (els.isEmpty()) return "";
        String v = els.get(0).getDomProperty("value");
        return v == null ? "" : v;
    }

    public String getInputValueByPlaceholder(String placeholder) {
        List<WebElement> els = driver.findElements(By.xpath("//input[@placeholder='" + placeholder + "']"));
        if (els.isEmpty()) return "";
        String v = els.get(0).getDomProperty("value");
        return v == null ? "" : v;
    }

    public void enterInputById(String id, String text) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id(id)));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'}); arguments[0].focus();", el);
        el.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        if (text != null && !text.isEmpty()) {
            el.sendKeys(text);
        }
    }

    public boolean isInputReadOnly(String idOrPlaceholder) {
        List<WebElement> els = driver.findElements(By.xpath(
            "//input[@id='" + idOrPlaceholder + "' or @placeholder='" + idOrPlaceholder + "']"
        ));
        if (els.isEmpty()) return false;
        String ro = els.get(0).getDomAttribute("readonly");
        return ro != null && ("true".equalsIgnoreCase(ro) || ro.isEmpty() || "readonly".equalsIgnoreCase(ro));
    }

    public String getVisibleToastsNow() {
        Object res = ((JavascriptExecutor) driver).executeScript(
            "return Array.from(document.querySelectorAll('.ant-message-notice'))" +
            ".map(function(e){ return e.innerText.trim(); })" +
            ".filter(function(t){ return t.length > 0 && t.toLowerCase() !== 'welcome back!'; })" +
            ".join(' | ');"
        );
        return res == null ? "" : String.valueOf(res);
    }

    public String waitForToastContaining(String expectedSubstring) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        try {
            wait.until(d -> getVisibleToastsNow().toLowerCase().contains(expectedSubstring.toLowerCase()));
        } catch (Exception ignored) {
        }
        return getVisibleToastsNow();
    }

    public String waitForAnyNonWelcomeToast() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        try {
            wait.until(d -> !getVisibleToastsNow().isEmpty());
        } catch (Exception ignored) {
        }
        return getVisibleToastsNow();
    }

    public List<String> getFormValidationErrors() {
        List<WebElement> els = driver.findElements(By.cssSelector(".ant-form-item-explain-error"));
        List<String> errs = new ArrayList<>();
        for (WebElement el : els) {
            String t = el.getText().trim();
            if (!t.isEmpty()) errs.add(t);
        }
        return errs;
    }

    public String getVisibleModalText() {
        Object res = ((JavascriptExecutor) driver).executeScript(
            "var wraps = Array.from(document.querySelectorAll('.ant-modal-wrap')).filter(function(w){ return window.getComputedStyle(w).display !== 'none' && window.getComputedStyle(w).visibility !== 'hidden'; });" +
            "var contents = wraps.map(function(w){ return w.querySelector('.ant-modal-content'); }).filter(function(c){ return c && c.innerText.trim().length > 0; });" +
            "return contents.length ? contents[contents.length - 1].innerText.replace(/\\s+/g,' ').trim() : '';"
        );
        return res == null ? "" : String.valueOf(res);
    }

    public String waitForVisibleModalText() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.until(d -> !getVisibleModalText().isEmpty());
        return getVisibleModalText();
    }

    public String getDropdownSelectedTextById(String fieldId) {
        List<WebElement> containers = driver.findElements(By.xpath(
            "//input[@id='" + fieldId + "']/ancestor::div[contains(@class,'ant-select')]"
        ));
        if (containers.isEmpty()) return "";
        List<WebElement> items = containers.get(0).findElements(By.cssSelector(".ant-select-selection-item"));
        return items.isEmpty() ? containers.get(0).getText().trim() : items.get(0).getText().trim();
    }

    public List<String> openDropdownByIdAndGetOptions(String fieldId) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        WebElement selector = wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath(
            "//input[@id='" + fieldId + "']/ancestor::div[contains(@class,'ant-select')]//div[contains(@class,'ant-select-selector')]"
        )));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", selector);
        try {
            wait.until(ExpectedConditions.elementToBeClickable(selector)).click();
        } catch (ElementClickInterceptedException e) {
            ((JavascriptExecutor) driver).executeScript(
                "arguments[0].dispatchEvent(new MouseEvent('mousedown',{bubbles:true})); arguments[0].click();", selector
            );
        }
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(
            "(//div[contains(@class,'ant-select-dropdown') and not(contains(@class,'ant-select-dropdown-hidden'))])[last()]//div[contains(@class,'ant-select-item-option')]"
        )));
        Object res = ((JavascriptExecutor) driver).executeScript(
            "var dds = Array.from(document.querySelectorAll('.ant-select-dropdown:not(.ant-select-dropdown-hidden)'));" +
            "var last = dds[dds.length - 1]; if (!last) return [];" +
            "return Array.from(last.querySelectorAll('.ant-select-item-option')).map(function(o){ return o.innerText.trim(); });"
        );
        List<String> options = new ArrayList<>();
        if (res instanceof List<?>) {
            for (Object item : (List<?>) res) {
                if (item != null && !String.valueOf(item).isEmpty()) {
                    options.add(String.valueOf(item));
                }
            }
        }
        driver.findElement(By.tagName("body")).sendKeys(Keys.ESCAPE);
        return options;
    }

    // ---------- Specific Sub-Module Helpers ----------
    public int getMainInputCount() {
        return driver.findElements(By.cssSelector("main input, .ant-layout-content input")).size();
    }

    public int getMainButtonCount() {
        return driver.findElements(By.cssSelector("main button, .ant-layout-content button")).size();
    }

    public boolean isAnyAlertPresent() {
        try {
            driver.switchTo().alert();
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public int getAntTableRowCount() {
        return driver.findElements(By.cssSelector(".ant-table-tbody tr.ant-table-row")).size();
    }

    public int getAntTableHeaderCount() {
        return driver.findElements(By.cssSelector(".ant-table thead th")).size();
    }

    public int getScheduleGridHeaderCount() {
        return driver.findElements(By.xpath("//table//thead//th")).size();
    }

    public int getScheduleAvailableSlotCount() {
        return driver.findElements(By.xpath("//table//tbody//td[contains(@class,'scheduler-cell-available')]")).size();
    }

    public int getScheduleBookedSlotCount() {
        return driver.findElements(By.xpath("//table//tbody//td[contains(@class,'scheduler-cell-booked')]")).size();
    }

    public void clickGridDayToggle() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        WebElement dayEl = wait.until(ExpectedConditions.presenceOfElementLocated(
            By.xpath("//*[normalize-space()='Day' and (self::button or self::span or self::label)]")
        ));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'}); arguments[0].click();", dayEl);
    }

    public String getSelectDisplayedNearLabel(String labelText) {
        Object res = ((JavascriptExecutor) driver).executeScript(
            "var labels = Array.from(document.querySelectorAll('label, span, div')).filter(function(e){ return e.children.length === 0 && e.innerText.trim().replace(/:$/,'') === arguments[0]; });" +
            "for (var i = 0; i < labels.length; i++) {" +
            "  var parent = labels[i].closest('.ant-form-item, .ant-col, .ant-space, div');" +
            "  if (parent) { var sel = parent.querySelector('.ant-select-selection-item'); if (sel) return sel.innerText.trim(); }" +
            "}" +
            "return '';",
            labelText
        );
        return res == null ? "" : String.valueOf(res);
    }

    // ---------- Expanded Core & Sub-Module Helpers (SA125 - SA160) ----------
    public void toggleCheckboxById(String id) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        WebElement cb = wait.until(ExpectedConditions.presenceOfElementLocated(By.id(id)));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'}); arguments[0].click();", cb);
    }

    public boolean isCheckboxCheckedById(String id) {
        List<WebElement> els = driver.findElements(By.id(id));
        return !els.isEmpty() && els.get(0).isSelected();
    }

    public void enterInputByPlaceholder(String placeholder, String text) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//input[@placeholder='" + placeholder + "']")));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'}); arguments[0].focus();", el);
        el.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        if (text != null && !text.isEmpty()) {
            el.sendKeys(text);
        }
    }

    public boolean selectFirstRadioOnPage() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        WebElement radio = wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("input[type='radio']")));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'}); arguments[0].click();", radio);
        return Boolean.TRUE.equals(((JavascriptExecutor) driver).executeScript("return arguments[0].checked;", radio));
    }

    public List<String> getCheckedRadioLabels() {
        Object res = ((JavascriptExecutor) driver).executeScript(
            "return Array.from(document.querySelectorAll('label.ant-radio-wrapper-checked')).map(function(l){ return l.innerText.trim(); });"
        );
        List<String> labels = new ArrayList<>();
        if (res instanceof List<?>) {
            for (Object item : (List<?>) res) {
                if (item != null && !String.valueOf(item).isEmpty()) {
                    labels.add(String.valueOf(item));
                }
            }
        }
        return labels;
    }

    public List<String> getDescriptionLabels() {
        Object res = ((JavascriptExecutor) driver).executeScript(
            "return Array.from(document.querySelectorAll('.ant-descriptions-item-label')).map(function(e){ return e.innerText.trim(); });"
        );
        List<String> labels = new ArrayList<>();
        if (res instanceof List<?>) {
            for (Object item : (List<?>) res) {
                if (item != null && !String.valueOf(item).isEmpty()) {
                    labels.add(String.valueOf(item));
                }
            }
        }
        return labels;
    }

    public int countRowsWithActionButtons() {
        Object res = ((JavascriptExecutor) driver).executeScript(
            "return Array.from(document.querySelectorAll('.ant-table-tbody tr.ant-table-row'))" +
            ".filter(function(r){ var t = r.innerText; return t.indexOf('Reschedule') >= 0 && t.indexOf('Cancel') >= 0; }).length;"
        );
        return res instanceof Number ? ((Number) res).intValue() : 0;
    }

    public int countClickableModalSlots() {
        Object res = ((JavascriptExecutor) driver).executeScript(
            "var wraps = Array.from(document.querySelectorAll('.ant-modal-wrap')).filter(function(w){ return window.getComputedStyle(w).display !== 'none'; });" +
            "if (!wraps.length) return 0;" +
            "var modal = wraps[wraps.length - 1];" +
            "var radios = modal.querySelectorAll('input[type=\"radio\"]');" +
            "if (radios.length > 0) { radios[0].click(); }" +
            "return radios.length;"
        );
        return res instanceof Number ? ((Number) res).intValue() : 0;
    }
}
