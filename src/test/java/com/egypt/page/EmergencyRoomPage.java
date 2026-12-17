package com.egypt.page;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.egypt.utills.BaseClass;
import com.egypt.utills.ConfigReader;

public class EmergencyRoomPage extends BaseClass {

    private static final String PATIENT_DETAILS_MENU = "//span[@class='sidebar-label' and normalize-space()='Patient Details']";
    private static final String ER_SUBMENU = "//a[contains(@class,'submenu-item') and contains(@href,'/appointment/emergency-room') and normalize-space()='Emergency Room']";
    private static final String ER_LIST_HEADING = "//*[self::h1 or self::h2 or self::h3][contains(normalize-space(),'Emergency Room List')]";
    private static final String ER_FORM_HEADING = "//*[self::h1 or self::h2 or self::h3][normalize-space()='Emergency Room']";
    private static final String ER_TABLE_HEADERS = "//table//thead//th";
    private static final String ER_TABLE_ROWS = "//tbody[contains(@class,'ant-table-tbody')]//tr[contains(@class,'ant-table-row')]";

    private final WebDriver driver;

    public EmergencyRoomPage(WebDriver driver) {
        if (driver == null) {
            throw new IllegalArgumentException("WebDriver is NULL. Initialize driver before creating EmergencyRoomPage.");
        }
        this.driver = driver;
    }

    // ---------- Navigation ----------
    public void navigateToEmergencyRoomList() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(25));
        WebElement menu = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(PATIENT_DETAILS_MENU)));
        jsScrollClick(menu);
        WebElement sub = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(ER_SUBMENU)));
        jsScrollClick(sub);
        waitForErListLoaded();
    }

    public void waitForErListLoaded() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(25));
        wait.until(ExpectedConditions.urlContains("/appointment/emergency-room"));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(ER_LIST_HEADING)));
        wait.until(d -> d.findElements(By.xpath(ER_TABLE_HEADERS)).size() >= 8);
        wait.until(d -> {
            Object spinning = ((JavascriptExecutor) d).executeScript("return document.querySelectorAll('.ant-spin-spinning').length;");
            boolean notSpinning = spinning instanceof Number && ((Number) spinning).intValue() == 0;
            return notSpinning && (d.findElements(By.xpath(ER_TABLE_ROWS)).size() > 0
                || getMainContentText().contains("active admissions"));
        });
        try {
            new WebDriverWait(driver, Duration.ofSeconds(8))
                .until(d -> d.findElements(By.xpath(ER_TABLE_ROWS)).size() > 0);
        } catch (org.openqa.selenium.TimeoutException ignored) {
        }
    }

    public void waitForErAdmitFormLoaded() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(25));
        wait.until(ExpectedConditions.urlContains("/appointment/er-admit"));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(ER_FORM_HEADING)));
        wait.until(ExpectedConditions.presenceOfElementLocated(By.id("notes")));
    }

    public void openRelativeUrl(String relativePath) {
        String base = ConfigReader.get("app.url").replaceAll("/+$", "");
        enterApplnUrl(base + relativePath);
    }

    public void openRelativeUrlWithoutLogin(String relativePath) {
        driver.manage().deleteAllCookies();
        ((JavascriptExecutor) driver).executeScript("window.localStorage.clear(); window.sessionStorage.clear();");
        openRelativeUrl(relativePath);
        new WebDriverWait(driver, Duration.ofSeconds(15))
            .until(ExpectedConditions.urlContains("/login"));
    }

    public void jsScrollClick(WebElement el) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'}); arguments[0].click();", el);
    }

    public void clickButtonByText(String text) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        By locator = By.xpath("//button[normalize-space()='" + text + "' or .//span[normalize-space()='" + text + "'] or contains(normalize-space(),'" + text + "')]");
        for (int attempt = 0; attempt < 3; attempt++) {
            try {
                WebElement btn = wait.until(ExpectedConditions.presenceOfElementLocated(locator));
                jsScrollClick(btn);
                return;
            } catch (org.openqa.selenium.StaleElementReferenceException ignored) {
            }
        }
    }

    public boolean isButtonVisible(String text) {
        List<WebElement> btns = driver.findElements(By.xpath(
            "//button[normalize-space()='" + text + "' or .//span[normalize-space()='" + text + "'] or contains(normalize-space(),'" + text + "')]"
        ));
        return !btns.isEmpty() && displayedMethod(btns.get(0));
    }

    public void clickBreadcrumbLink(String linkText) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        WebElement link = wait.until(ExpectedConditions.presenceOfElementLocated(
            By.xpath("//*[contains(@class,'ant-breadcrumb')]//a[normalize-space()='" + linkText + "']")
        ));
        jsScrollClick(link);
    }

    public String getBreadcrumbText() {
        List<WebElement> b = driver.findElements(By.cssSelector(".ant-breadcrumb"));
        return b.isEmpty() ? "" : b.get(0).getText().replaceAll("\\s+", " ").trim();
    }

    public String getMainContentText() {
        Object res = ((JavascriptExecutor) driver).executeScript(
            "var m = document.querySelector('main, .ant-layout-content'); return m ? m.innerText.replace(/\\s+/g,' ').trim() : document.body.innerText.replace(/\\s+/g,' ').trim();"
        );
        return res == null ? "" : String.valueOf(res);
    }

    // ---------- ER List Table Helpers ----------
    public List<String> getTableHeaders() {
        Object res = ((JavascriptExecutor) driver).executeScript(
            "return Array.from(document.querySelectorAll('table thead th'))" +
            ".map(function(th){ return th.innerText.replace(/\\s+/g,' ').trim(); })" +
            ".filter(function(t){ return t.length > 0; });"
        );
        List<String> headers = new ArrayList<>();
        if (res instanceof List<?>) {
            for (Object item : (List<?>) res) {
                if (item != null && !String.valueOf(item).isEmpty()) {
                    headers.add(String.valueOf(item));
                }
            }
        }
        return headers;
    }

    public int getRowCount() {
        return driver.findElements(By.xpath(ER_TABLE_ROWS)).size();
    }

    public List<String> getColumnValues(int zeroBasedColIndex) {
        return getColumnValuesAtomic(zeroBasedColIndex);
    }

    public List<String> getColumnValuesByHeader(String headerName) {
        Object res = ((JavascriptExecutor) driver).executeScript(
            "var target = arguments[0].trim().toLowerCase();" +
            "var ths = Array.from(document.querySelectorAll('table thead th'));" +
            "var idx = ths.findIndex(function(th){ return th.innerText.replace(/\\s+/g,' ').trim().toLowerCase() === target; });" +
            "if (idx < 0) return null;" +
            "return Array.from(document.querySelectorAll('tbody.ant-table-tbody tr.ant-table-row'))" +
            ".map(function(r){ var tds = r.querySelectorAll('td'); return tds.length > idx ? tds[idx].innerText.replace(/\\s+/g,' ').trim() : ''; });",
            headerName
        );
        if (res == null) {
            return null;
        }
        List<String> vals = new ArrayList<>();
        if (res instanceof List<?>) {
            for (Object item : (List<?>) res) {
                vals.add(item == null ? "" : String.valueOf(item));
            }
        }
        return vals;
    }

    public int countRowsWithButtonText(String btnText) {
        int count = 0;
        for (WebElement row : driver.findElements(By.xpath(ER_TABLE_ROWS))) {
            if (row.getText().contains(btnText)) count++;
        }
        return count;
    }

    public void clickFirstChangeAction() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        wait.until(d -> getRowCount() > 0);
        WebElement btn = wait.until(ExpectedConditions.presenceOfElementLocated(
            By.xpath("(//tbody[contains(@class,'ant-table-tbody')]//tr[contains(@class,'ant-table-row')]//*[self::button or self::a][contains(normalize-space(),'Change')])[1]")
        ));
        jsScrollClick(btn);
        waitForErAdmitFormLoaded();
    }

    // ---------- Select Patient (source=ERRoom) ----------
    public void searchAndSelectPatientForEr(String firstName) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        wait.until(ExpectedConditions.urlContains("/patient/search"));
        WebElement fnInput = wait.until(ExpectedConditions.visibilityOfElementLocated(
            By.xpath("//input[contains(@placeholder,'First')]")
        ));
        fnInput.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE, firstName);
        clickButtonByText("Search");
        WebElement selectBtn = wait.until(ExpectedConditions.presenceOfElementLocated(
            By.xpath("(//tbody//*[self::button or self::a][normalize-space()='Select'])[1]")
        ));
        jsScrollClick(selectBtn);
        waitForErAdmitFormLoaded();
    }

    public void searchAndSelectPatientByPlaceholderForEr(String placeholderPart, String value) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        wait.until(ExpectedConditions.urlContains("/patient/search"));
        WebElement input = wait.until(ExpectedConditions.visibilityOfElementLocated(
            By.xpath("//input[contains(@placeholder,'" + placeholderPart + "')]")
        ));
        input.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE, value);
        clickButtonByText("Search");
        WebElement selectBtn = wait.until(ExpectedConditions.presenceOfElementLocated(
            By.xpath("(//tbody//*[self::button or self::a][normalize-space()='Select'])[1]")
        ));
        jsScrollClick(selectBtn);
        waitForErAdmitFormLoaded();
    }

    public void searchPatientOnlyByPlaceholderForEr(String placeholderPart, String value) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        wait.until(ExpectedConditions.urlContains("/patient/search"));
        WebElement input = wait.until(ExpectedConditions.visibilityOfElementLocated(
            By.xpath("//input[contains(@placeholder,'" + placeholderPart + "')]")
        ));
        input.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE, value);
        clickButtonByText("Search");
    }

    public List<String> getColumnValuesAtomic(int zeroBasedColIndex) {
        Object res = ((JavascriptExecutor) driver).executeScript(
            "var idx = arguments[0];" +
            "return Array.from(document.querySelectorAll('tbody.ant-table-tbody tr.ant-table-row'))" +
            ".map(function(r){ var tds = r.querySelectorAll('td'); return tds.length > idx ? tds[idx].innerText.replace(/\\s+/g,' ').trim() : ''; });",
            zeroBasedColIndex
        );
        List<String> vals = new ArrayList<>();
        if (res instanceof List<?>) {
            for (Object item : (List<?>) res) vals.add(item == null ? "" : String.valueOf(item));
        }
        return vals;
    }

    // ---------- ER Admit / Edit Form Controls ----------
    public List<String> openDropdownByIdAndGetOptions(String fieldId) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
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
                if (item != null && !String.valueOf(item).isEmpty()) options.add(String.valueOf(item));
            }
        }
        driver.findElement(By.tagName("body")).sendKeys(Keys.ESCAPE);
        return options;
    }

    public String selectFirstDropdownOptionById(String fieldId) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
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
        WebElement opt = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(
            "((//div[contains(@class,'ant-select-dropdown') and not(contains(@class,'ant-select-dropdown-hidden'))])[last()]//div[contains(@class,'ant-select-item-option')])[1]"
        )));
        String chosen = opt.getText().trim();
        jsScrollClick(opt);
        return chosen;
    }

    public String selectDropdownOptionById(String fieldId, String optionText) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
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
        WebElement opt = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(
            "(//div[contains(@class,'ant-select-dropdown') and not(contains(@class,'ant-select-dropdown-hidden'))])[last()]//div[contains(@class,'ant-select-item-option') and contains(normalize-space(),'" + optionText + "')]"
        )));
        String chosen = opt.getText().trim();
        jsScrollClick(opt);
        return chosen;
    }

    public String getDropdownSelectedTextById(String fieldId) {
        List<WebElement> containers = driver.findElements(By.xpath(
            "//input[@id='" + fieldId + "']/ancestor::div[contains(@class,'ant-select')]"
        ));
        if (containers.isEmpty()) return "";
        List<WebElement> items = containers.get(0).findElements(By.cssSelector(".ant-select-selection-item"));
        return items.isEmpty() ? containers.get(0).getText().trim() : items.get(0).getText().trim();
    }

    public String getInputValueById(String id) {
        List<WebElement> els = driver.findElements(By.id(id));
        if (els.isEmpty()) return "";
        String v = els.get(0).getDomProperty("value");
        return v == null ? "" : v;
    }

    public void enterNotes(String text) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        WebElement ta = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("notes")));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'}); arguments[0].focus();", ta);
        ta.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        if (text != null && !text.isEmpty()) {
            ta.sendKeys(text);
        }
    }

    public void selectCodeBlueRadio(String yesOrNo) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        WebElement radio = wait.until(ExpectedConditions.presenceOfElementLocated(
            By.xpath("//label[contains(@class,'ant-radio-wrapper') and normalize-space()='" + yesOrNo + "']")
        ));
        jsScrollClick(radio);
    }

    public boolean isCodeBlueRadioChecked(String yesOrNo) {
        List<WebElement> radios = driver.findElements(By.xpath(
            "//label[contains(@class,'ant-radio-wrapper') and normalize-space()='" + yesOrNo + "']"
        ));
        if (radios.isEmpty()) return false;
        String cls = radios.get(0).getDomAttribute("class");
        return cls != null && cls.contains("ant-radio-wrapper-checked");
    }

    public boolean selectFirstAvailableErBed() {
        Object clicked = ((JavascriptExecutor) driver).executeScript(
            "var items = Array.from(document.querySelectorAll('main div, main span, main button, .ant-layout-content div, .ant-layout-content span, .ant-layout-content button'))" +
            ".filter(function(e){ return e.children.length === 0 && /\\/\\s*(Bed|0\\d|\\d+)/i.test(e.innerText.trim()) && e.innerText.trim().length < 40; });" +
            "if (items.length > 0) { items[0].scrollIntoView({block:'center'}); items[0].click(); return true; } return false;"
        );
        return Boolean.TRUE.equals(clicked);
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

    public String getVisibleToastsNow() {
        Object res = ((JavascriptExecutor) driver).executeScript(
            "return Array.from(document.querySelectorAll('.ant-message-notice'))" +
            ".map(function(e){ return e.innerText.trim(); })" +
            ".filter(function(t){ return t.length > 0 && t.toLowerCase() !== 'welcome back!'; })" +
            ".join(' | ');"
        );
        return res == null ? "" : String.valueOf(res);
    }

    public String waitForAnyNonWelcomeToast() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        try {
            wait.until(d -> !getVisibleToastsNow().isEmpty());
        } catch (Exception ignored) {
        }
        return getVisibleToastsNow();
    }

    public boolean isAnyAlertPresent() {
        try {
            driver.switchTo().alert();
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public void resizeViewport(int width, int height) {
        driver.manage().window().setSize(new Dimension(width, height));
    }

    public boolean hasHorizontalOverflow() {
        Object res = ((JavascriptExecutor) driver).executeScript(
            "return document.documentElement.scrollWidth > (document.documentElement.clientWidth + 40);"
        );
        return Boolean.TRUE.equals(res);
    }
}
