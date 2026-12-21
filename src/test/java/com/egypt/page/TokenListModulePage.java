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

public class TokenListModulePage extends BaseClass {

    private static final String PATIENT_DETAILS_MENU = "//span[@class='sidebar-label' and normalize-space()='Patient Details']";
    private static final String TOKEN_LIST_SUBMENU = "//a[contains(@class,'submenu-item') and contains(@href,'/appointment/token-list') and normalize-space()='Token List']";
    private static final String TOKEN_LIST_HEADING = "//*[self::h1 or self::h2 or self::h3][contains(normalize-space(),'Token List')]";
    private static final String CREATE_TOKEN_HEADING = "//*[self::h1 or self::h2 or self::h3][contains(normalize-space(),'Create New Token')]";
    private static final String VIEW_TOKEN_HEADING = "//*[self::h1 or self::h2 or self::h3][contains(normalize-space(),'View / Modify Token')]";
    private static final String TABLE_HEADERS = "//table//thead//th";
    private static final String TABLE_ROWS = "//tbody[contains(@class,'ant-table-tbody')]//tr[contains(@class,'ant-table-row')]";

    private final WebDriver driver;

    public TokenListModulePage(WebDriver driver) {
        if (driver == null) {
            throw new IllegalArgumentException("WebDriver is NULL. Initialize driver before creating TokenListModulePage.");
        }
        this.driver = driver;
    }

    public void jsScrollClick(WebElement el) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'}); arguments[0].click();", el);
    }

    // ---------- Navigation ----------
    public void navigateToTokenList() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(25));
        WebElement menu = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(PATIENT_DETAILS_MENU)));
        jsScrollClick(menu);
        WebElement sub = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(TOKEN_LIST_SUBMENU)));
        jsScrollClick(sub);
        waitForTokenListLoaded();
    }

    public void waitForTokenListLoaded() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(25));
        wait.until(ExpectedConditions.urlContains("/appointment/token-list"));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(TOKEN_LIST_HEADING)));
        wait.until(d -> d.findElements(By.xpath(TABLE_HEADERS)).size() >= 10);
        wait.until(d -> {
            String loc = getDropdownSelectedTextById("oid");
            return !loc.isEmpty() && !loc.toLowerCase().contains("select location");
        });
    }

    public void waitForCreateTokenLoaded() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(25));
        wait.until(ExpectedConditions.urlContains("/appointment/token/create"));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(CREATE_TOKEN_HEADING)));
        wait.until(ExpectedConditions.presenceOfElementLocated(By.id("notes")));
    }

    public void waitForViewModifyTokenLoaded() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(25));
        wait.until(ExpectedConditions.urlContains("/appointment/token/"));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(VIEW_TOKEN_HEADING)));
        wait.until(ExpectedConditions.presenceOfElementLocated(By.id("notes")));
        wait.until(d -> {
            String main = getMainContentText();
            Object spin = ((JavascriptExecutor) d).executeScript("return document.querySelectorAll('.ant-spin-spinning').length;");
            boolean notSpinning = spin instanceof Number && ((Number) spin).intValue() == 0;
            return notSpinning && main.contains("Patient & Token Information") && main.contains("Token No");
        });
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
        List<WebElement> anchors = driver.findElements(By.xpath(
            "//*[contains(@class,'ant-breadcrumb')]//a[normalize-space()='" + linkText + "']"
        ));
        if (!anchors.isEmpty()) {
            jsScrollClick(anchors.get(0));
            return;
        }
        WebElement el = wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath(
            "//*[contains(@class,'ant-breadcrumb')]//*[self::a or self::span][normalize-space()='" + linkText + "']"
        )));
        jsScrollClick(el);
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

    // ---------- Table Helpers ----------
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
        return driver.findElements(By.xpath(TABLE_ROWS)).size();
    }

    public List<String> getColumnValues(int zeroBasedColIndex) {
        Object res = ((JavascriptExecutor) driver).executeScript(
            "var idx = arguments[0];" +
            "return Array.from(document.querySelectorAll('tbody.ant-table-tbody tr.ant-table-row'))" +
            ".map(function(r){ var tds = r.querySelectorAll('td'); return tds.length > idx ? tds[idx].innerText.replace(/\\s+/g,' ').trim() : ''; });",
            zeroBasedColIndex
        );
        List<String> vals = new ArrayList<>();
        if (res instanceof List<?>) {
            for (Object item : (List<?>) res) {
                vals.add(item == null ? "" : String.valueOf(item));
            }
        }
        return vals;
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

    public void clickFirstPatientLinkInTokenList() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        wait.until(d -> getRowCount() > 0);
        WebElement link = wait.until(ExpectedConditions.presenceOfElementLocated(
            By.xpath("(//tbody[contains(@class,'ant-table-tbody')]//tr[contains(@class,'ant-table-row')]//a)[1]")
        ));
        jsScrollClick(link);
        waitForViewModifyTokenLoaded();
    }

    // ---------- Dropdown & Input Helpers ----------
    public String getDropdownSelectedTextById(String fieldId) {
        List<WebElement> containers = driver.findElements(By.xpath(
            "//input[@id='" + fieldId + "']/ancestor::div[contains(@class,'ant-select')]"
        ));
        if (containers.isEmpty()) return "";
        List<WebElement> items = containers.get(0).findElements(By.cssSelector(".ant-select-selection-item"));
        return items.isEmpty() ? containers.get(0).getText().trim() : items.get(0).getText().trim();
    }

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
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(
                "(//div[contains(@class,'ant-select-dropdown') and not(contains(@class,'ant-select-dropdown-hidden'))])[last()]"
            )));
        } catch (Exception ignored) {
        }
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

    public void selectDropdownOptionById(String fieldId, String optionText) {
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
        jsScrollClick(opt);
    }

    public String getInputValueById(String id) {
        List<WebElement> els = driver.findElements(By.id(id));
        if (els.isEmpty()) return "";
        String v = els.get(0).getDomProperty("value");
        return v == null ? "" : v;
    }

    public void enterTokenDate(String dateText) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        WebElement input = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("tokenDate")));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'}); arguments[0].click();", input);
        input.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE, dateText, Keys.ENTER);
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

    // ---------- Select Patient (source=token) ----------
    public void searchAndSelectPatientForToken(String firstName) {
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
        waitForCreateTokenLoaded();
    }

    public void searchPatientByIdOnTokenSelectPage(String pidValue) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        wait.until(ExpectedConditions.urlContains("/patient/search"));
        WebElement pidInput = wait.until(ExpectedConditions.visibilityOfElementLocated(
            By.xpath("//input[contains(@placeholder,'Patient ID') or contains(@placeholder,'Patient Id')]")
        ));
        pidInput.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE, pidValue);
        clickButtonByText("Search");
    }

    public void searchAndSelectPatientByPlaceholderForToken(String placeholderPart, String value) {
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
        waitForCreateTokenLoaded();
    }

    public void searchPatientOnlyByPlaceholderForToken(String placeholderPart, String value) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        wait.until(ExpectedConditions.urlContains("/patient/search"));
        WebElement input = wait.until(ExpectedConditions.visibilityOfElementLocated(
            By.xpath("//input[contains(@placeholder,'" + placeholderPart + "')]")
        ));
        input.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE, value);
        clickButtonByText("Search");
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
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(12));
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
