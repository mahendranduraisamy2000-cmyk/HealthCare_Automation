package com.egypt.page;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.egypt.utills.BaseClass;
import com.egypt.utills.ConfigReader;

public class SearchPatientQuestionnairePage extends BaseClass {

    // ---------- Sidebar & Header ----------
    private static final String PATIENT_DETAILS_MENU = "//span[@class='sidebar-label' and normalize-space()='Patient Details']";
    private static final String QUESTIONNAIRE_ANSWER_SUBMENU = "//a[contains(@class,'submenu-item') and normalize-space()='Questionnaire/Answer']";
    private static final String PAGE_HEADING = "//h2[normalize-space()='Search Patient']";
    private static final String BREADCRUMB = "//nav[contains(@class,'ant-breadcrumb')] | //div[contains(@class,'ant-breadcrumb')]";
    private static final String BREADCRUMB_PATIENT_DETAILS = "//*[contains(@class,'ant-breadcrumb')]//a[normalize-space()='Patient Details']";
    private static final String HEADER_PRACTICE_BANNER = "//*[not(*) and contains(normalize-space(),'HOSPVALUE01') and contains(normalize-space(),'--')]";

    // ---------- Search Criteria Form ----------
    private static final String PID_INPUT = "//input[@id='pid']";
    private static final String NID_INPUT = "//input[@id='ssn']";
    private static final String FIRST_NAME_INPUT = "//input[@id='firstName']";
    private static final String LAST_NAME_INPUT = "//input[@id='lastName']";
    private static final String USERNAME_INPUT = "//input[@id='usrname']";
    private static final String MEDNO_INPUT = "//input[@id='medno']";
    private static final String DOB_INPUT = "//input[@id='dob']";
    private static final String ORDER_BY_SELECT = "//input[@id='orderby']/ancestor::div[contains(@class,'ant-select')]";

    // ---------- Action Buttons ----------
    private static final String GO_BACK_BTN = "//button[contains(.,'Go Back')]";
    private static final String SEARCH_BTN = "//button[@type='submit' and contains(.,'Search')]";
    private static final String CLEAR_BTN = "//button[contains(.,'Clear')]";
    private static final String CANCEL_BTN = "//button[contains(.,'Cancel')]";

    // ---------- Results Table & Pagination ----------
    private static final String QUICK_FILTER_INPUT = "//input[contains(@placeholder,'Quick filter')]";
    private static final String TABLE_HEADERS = "//table//thead//th";
    private static final String TABLE_DATA_ROWS = "//table//tbody//tr[not(contains(@class,'ant-table-placeholder'))]";
    private static final String EMPTY_TABLE_MSG = "//*[contains(normalize-space(),'Your search did not yield any results')]";
    private static final String FIRST_ROW_CLICK_BTN = "(//table//tbody//tr[not(contains(@class,'ant-table-placeholder'))])[1]//button[contains(.,'Click')] | (//table//tbody//tr[not(contains(@class,'ant-table-placeholder'))])[1]//a[normalize-space()='Click']";
    private static final String FIRST_ROW_PRINT_BTN = "(//table//tbody//tr[not(contains(@class,'ant-table-placeholder'))])[1]//button[contains(.,'Print')] | (//table//tbody//tr[not(contains(@class,'ant-table-placeholder'))])[1]//a[contains(.,'Print')]";

    // ---------- Fill Questionnaire Detail Page (/patient/{id}/questionnaire/answer) ----------
    private static final String FILL_Q_HEADING = "//h2[normalize-space()='Fill Questionnaire']";
    private static final String FILL_Q_QNAME_SELECT = "//input[@id='qname']/ancestor::div[contains(@class,'ant-select')]";
    private static final String FILL_Q_DOS_SELECT = "//input[@id='dos']/ancestor::div[contains(@class,'ant-select')]";
    private static final String FILL_Q_DOID_SELECT = "//input[@id='doid']/ancestor::div[contains(@class,'ant-select')]";
    private static final String FILL_Q_SUBMIT_BTN = "//button[contains(.,'Submit')]";
    private static final String FILL_Q_BACK_BTN = "//button[contains(.,'Back') and not(contains(.,'Go Back'))]";

    // ---------- Common AntD Locators ----------
    private static final String VISIBLE_DROPDOWN_OPTIONS = "(//div[contains(@class,'ant-select-dropdown') and not(contains(@class,'ant-select-dropdown-hidden'))])[last()]//div[contains(@class,'ant-select-item-option')]";
    private static final String VISIBLE_DROPDOWN_OPTION_EXACT = "(//div[contains(@class,'ant-select-dropdown') and not(contains(@class,'ant-select-dropdown-hidden'))])[last()]//div[contains(@class,'ant-select-item-option') and normalize-space()='%s']";

    private WebDriver driver;

    public SearchPatientQuestionnairePage(WebDriver driver) {
        if (driver == null) {
            throw new IllegalArgumentException("WebDriver is NULL. Initialize driver before creating SearchPatientQuestionnairePage.");
        }
        this.driver = driver;
        PageFactory.initElements(driver, this);
    }

    @FindBy(xpath = PATIENT_DETAILS_MENU) private WebElement patientDetailsMenu;
    @FindBy(xpath = QUESTIONNAIRE_ANSWER_SUBMENU) private WebElement questionnaireAnswerSubmenu;
    @FindBy(xpath = PAGE_HEADING) private WebElement pageHeading;
    @FindBy(xpath = BREADCRUMB) private WebElement breadcrumb;
    @FindBy(xpath = BREADCRUMB_PATIENT_DETAILS) private WebElement breadcrumbPatientDetails;
    @FindBy(xpath = PID_INPUT) private WebElement pidInput;
    @FindBy(xpath = NID_INPUT) private WebElement nidInput;
    @FindBy(xpath = FIRST_NAME_INPUT) private WebElement firstNameInput;
    @FindBy(xpath = LAST_NAME_INPUT) private WebElement lastNameInput;
    @FindBy(xpath = USERNAME_INPUT) private WebElement usernameInput;
    @FindBy(xpath = MEDNO_INPUT) private WebElement mednoInput;
    @FindBy(xpath = DOB_INPUT) private WebElement dobInput;
    @FindBy(xpath = ORDER_BY_SELECT) private WebElement orderBySelect;
    @FindBy(xpath = GO_BACK_BTN) private WebElement goBackBtn;
    @FindBy(xpath = SEARCH_BTN) private WebElement searchBtn;
    @FindBy(xpath = CLEAR_BTN) private WebElement clearBtn;
    @FindBy(xpath = CANCEL_BTN) private WebElement cancelBtn;

    // ---------- Helpers ----------
    private void scrollAndClick(WebElement element) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center', inline:'nearest'});", element);
        try {
            new WebDriverWait(driver, Duration.ofSeconds(12)).until(ExpectedConditions.elementToBeClickable(element)).click();
        } catch (ElementClickInterceptedException e) {
            jsClick(element);
        }
    }

    private void clearAndType(WebElement el, String text) {
        new WebDriverWait(driver, Duration.ofSeconds(15)).until(ExpectedConditions.visibilityOf(el));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center', inline:'nearest'});", el);
        el.click();
        el.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        if (text != null && !text.isEmpty()) {
            el.sendKeys(text);
        }
    }

    private void openAntSelect(WebElement container) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center', inline:'nearest'});", container);
        new WebDriverWait(driver, Duration.ofSeconds(12)).until(ExpectedConditions.visibilityOf(container));
        WebElement selector = container.findElement(By.cssSelector(".ant-select-selector"));
        try {
            selector.click();
        } catch (Exception e) {
            jsClick(selector);
        }
        try {
            new WebDriverWait(driver, Duration.ofSeconds(3))
                .until(ExpectedConditions.visibilityOfElementLocated(By.xpath(VISIBLE_DROPDOWN_OPTIONS)));
        } catch (Exception ignored) {
            ((JavascriptExecutor) driver).executeScript(
                "arguments[0].dispatchEvent(new MouseEvent('mousedown', {bubbles:true})); arguments[0].click();",
                selector
            );
        }
    }

    private String getSelectText(WebElement container) {
        List<WebElement> items = container.findElements(By.cssSelector(".ant-select-selection-item"));
        if (!items.isEmpty()) {
            return items.get(0).getText().trim();
        }
        List<WebElement> ph = container.findElements(By.cssSelector(".ant-select-selection-placeholder"));
        return ph.isEmpty() ? "" : ph.get(0).getText().trim();
    }

    // ---------- Navigation ----------
    public void navigateToSearchPatientQuestionnaire() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(25));
        wait.until(ExpectedConditions.visibilityOf(patientDetailsMenu));
        scrollAndClick(patientDetailsMenu);
        wait.until(ExpectedConditions.visibilityOf(questionnaireAnswerSubmenu));
        scrollAndClick(questionnaireAnswerSubmenu);
        wait.until(ExpectedConditions.urlContains("/patient/question/search"));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(PAGE_HEADING)));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("firstName")));
    }

    public void openDirectlyWithoutLogin() {
        driver.manage().deleteAllCookies();
        ((JavascriptExecutor) driver).executeScript("window.localStorage.clear(); window.sessionStorage.clear();");
        String baseUrl = ConfigReader.get("app.url").replaceAll("/+$", "");
        driver.get(baseUrl + "/patient/question/search");
        new WebDriverWait(driver, Duration.ofSeconds(15))
            .until(ExpectedConditions.urlContains("/login"));
    }

    public boolean areAllSearchControlsDisplayed() {
        return displayedMethod(pageHeading)
            && displayedMethod(pidInput)
            && displayedMethod(nidInput)
            && displayedMethod(firstNameInput)
            && displayedMethod(lastNameInput)
            && displayedMethod(usernameInput)
            && displayedMethod(mednoInput)
            && displayedMethod(dobInput)
            && displayedMethod(orderBySelect)
            && displayedMethod(goBackBtn)
            && displayedMethod(searchBtn)
            && displayedMethod(clearBtn)
            && displayedMethod(cancelBtn);
    }

    public String getBreadcrumbText() {
        new WebDriverWait(driver, Duration.ofSeconds(15)).until(ExpectedConditions.visibilityOf(breadcrumb));
        return elementGetText(breadcrumb).replace("\n", " ").replaceAll("\\s+", " ").trim();
    }

    public void clickBreadcrumbPatientDetails() {
        scrollAndClick(breadcrumbPatientDetails);
        new WebDriverWait(driver, Duration.ofSeconds(15))
            .until(ExpectedConditions.urlContains("/patient/search"));
    }

    public void clickGoBack() {
        scrollAndClick(goBackBtn);
        new WebDriverWait(driver, Duration.ofSeconds(15))
            .until(ExpectedConditions.urlContains("/patient/search"));
    }

    public void clickCancel() {
        scrollAndClick(cancelBtn);
        new WebDriverWait(driver, Duration.ofSeconds(15))
            .until(ExpectedConditions.urlContains("/patient/search"));
    }

    // ---------- Search Inputs & Actions ----------
    public void enterFieldById(String fieldId, String value) {
        WebElement el = new WebDriverWait(driver, Duration.ofSeconds(15))
            .until(ExpectedConditions.visibilityOfElementLocated(By.id(fieldId)));
        clearAndType(el, value);
    }

    public void enterDob(String mmDdYyyy) {
        clearAndType(dobInput, mmDdYyyy);
        dobInput.sendKeys(Keys.ENTER);
    }

    public String getFieldValueById(String fieldId) {
        String val = driver.findElement(By.id(fieldId)).getDomProperty("value");
        return val == null ? "" : val;
    }

    public int getFieldMaxLength(String fieldId) {
        String ml = driver.findElement(By.id(fieldId)).getDomAttribute("maxlength");
        if (ml == null || ml.trim().isEmpty()) {
            return -1;
        }
        return Integer.parseInt(ml.trim());
    }

    public String getSelectedOrderBy() {
        return getSelectText(orderBySelect);
    }

    public List<String> openOrderByAndGetOptions() {
        openAntSelect(orderBySelect);
        new WebDriverWait(driver, Duration.ofSeconds(10))
            .until(ExpectedConditions.visibilityOfElementLocated(By.xpath(VISIBLE_DROPDOWN_OPTIONS)));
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

    public void selectOrderBy(String optionText) {
        openAntSelect(orderBySelect);
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        WebElement opt = wait.until(ExpectedConditions.elementToBeClickable(
            By.xpath(String.format(VISIBLE_DROPDOWN_OPTION_EXACT, optionText))
        ));
        try {
            opt.click();
        } catch (ElementClickInterceptedException e) {
            jsClick(opt);
        }
        wait.until(d -> getSelectText(orderBySelect).contains(optionText));
    }

    public void clickSearch() {
        scrollAndClick(searchBtn);
        waitForSearchSettled();
    }

    public void clickClear() {
        scrollAndClick(clearBtn);
        waitForSeconds();
    }

    private void waitForSearchSettled() {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(12)).until(d -> {
                Boolean ready = (Boolean) ((JavascriptExecutor) d).executeScript(
                    "var spin = document.querySelector('.ant-spin-spinning');" +
                    "if (spin) return false;" +
                    "var err = document.querySelectorAll('.ant-form-item-explain-error').length > 0;" +
                    "var tbl = document.querySelectorAll('table tbody tr').length > 0;" +
                    "var empty = document.body.innerText.indexOf('Your search did not yield any results') !== -1;" +
                    "return err || tbl || empty;"
                );
                return Boolean.TRUE.equals(ready);
            });
        } catch (Exception ignored) {
        }
    }

    // ---------- Results, Quick Filter, Pagination ----------
    public List<String> getTableColumnHeaders() {
        List<String> cols = new ArrayList<>();
        for (WebElement th : driver.findElements(By.xpath(TABLE_HEADERS))) {
            String t = th.getText().trim();
            if (!t.isEmpty()) cols.add(t);
        }
        return cols;
    }

    public int getResultRowCount() {
        return driver.findElements(By.xpath(TABLE_DATA_ROWS)).size();
    }

    public List<String> getResultRowTexts() {
        List<String> rows = new ArrayList<>();
        for (WebElement tr : driver.findElements(By.xpath(TABLE_DATA_ROWS))) {
            rows.add(tr.getText().replace("\n", " ").replaceAll("\\s+", " ").trim());
        }
        return rows;
    }

    public String getFirstRowText() {
        List<String> rows = getResultRowTexts();
        return rows.isEmpty() ? "" : rows.get(0);
    }

    public boolean isNoResultsMessageDisplayed() {
        return !driver.findElements(By.xpath(EMPTY_TABLE_MSG)).isEmpty()
            && getResultRowCount() == 0;
    }

    public void enterQuickFilter(String text) {
        WebElement qf = new WebDriverWait(driver, Duration.ofSeconds(15))
            .until(ExpectedConditions.visibilityOfElementLocated(By.xpath(QUICK_FILTER_INPUT)));
        clearAndType(qf, text);
        waitForSeconds();
    }

    public void clickPaginationPage(int pageNumber) {
        WebElement pageItem = new WebDriverWait(driver, Duration.ofSeconds(12))
            .until(ExpectedConditions.elementToBeClickable(
                By.xpath("//li[contains(@class,'ant-pagination-item-" + pageNumber + "')]")
            ));
        scrollAndClick(pageItem);
        waitForSeconds();
    }

    public String getHeaderPracticeBannerText() {
        List<WebElement> els = driver.findElements(By.xpath(HEADER_PRACTICE_BANNER));
        return els.isEmpty() ? "" : els.get(0).getText().trim();
    }

    // ---------- Row Actions: Fill Questionnaire & Print ----------
    public void clickFirstRowQuestionnaireLink() {
        WebElement btn = new WebDriverWait(driver, Duration.ofSeconds(15))
            .until(ExpectedConditions.elementToBeClickable(By.xpath(FIRST_ROW_CLICK_BTN)));
        scrollAndClick(btn);
        new WebDriverWait(driver, Duration.ofSeconds(20))
            .until(ExpectedConditions.urlContains("/questionnaire/answer"));
        new WebDriverWait(driver, Duration.ofSeconds(20))
            .until(ExpectedConditions.visibilityOfElementLocated(By.xpath(FILL_Q_HEADING)));
    }

    public boolean isFillQuestionnairePageDisplayed() {
        return getApplnUrl().contains("/questionnaire/answer")
            && !driver.findElements(By.xpath(FILL_Q_HEADING)).isEmpty()
            && !driver.findElements(By.xpath(FILL_Q_QNAME_SELECT)).isEmpty()
            && !driver.findElements(By.xpath(FILL_Q_DOS_SELECT)).isEmpty()
            && !driver.findElements(By.xpath(FILL_Q_DOID_SELECT)).isEmpty()
            && !driver.findElements(By.xpath(FILL_Q_SUBMIT_BTN)).isEmpty();
    }

    public void clickFillQuestionnaireSubmit() {
        WebElement btn = new WebDriverWait(driver, Duration.ofSeconds(12))
            .until(ExpectedConditions.elementToBeClickable(By.xpath(FILL_Q_SUBMIT_BTN)));
        scrollAndClick(btn);
        waitForSeconds();
    }

    public void selectFirstQuestionnaireOnFillPage() {
        WebElement qSel = new WebDriverWait(driver, Duration.ofSeconds(15))
            .until(ExpectedConditions.visibilityOfElementLocated(By.xpath(FILL_Q_QNAME_SELECT)));
        openAntSelect(qSel);
        WebElement firstOpt = new WebDriverWait(driver, Duration.ofSeconds(10))
            .until(ExpectedConditions.elementToBeClickable(By.xpath("(" + VISIBLE_DROPDOWN_OPTIONS + ")[1]")));
        try {
            firstOpt.click();
        } catch (ElementClickInterceptedException e) {
            jsClick(firstOpt);
        }
        waitForSeconds();
    }

    public String getSelectedFillQuestionnaireName() {
        WebElement qSel = driver.findElement(By.xpath(FILL_Q_QNAME_SELECT));
        return getSelectText(qSel);
    }

    public void clickFillQuestionnaireBack() {
        WebElement btn = new WebDriverWait(driver, Duration.ofSeconds(12))
            .until(ExpectedConditions.elementToBeClickable(By.xpath(FILL_Q_BACK_BTN)));
        scrollAndClick(btn);
        waitForSeconds();
    }

    public int clickFirstRowPrintAndGetWindowCount() {
        String mainHandle = driver.getWindowHandle();
        WebElement btn = new WebDriverWait(driver, Duration.ofSeconds(15))
            .until(ExpectedConditions.elementToBeClickable(By.xpath(FIRST_ROW_PRINT_BTN)));
        scrollAndClick(btn);
        try {
            new WebDriverWait(driver, Duration.ofSeconds(10)).until(d -> d.getWindowHandles().size() > 1);
        } catch (Exception ignored) {
        }
        Set<String> handles = driver.getWindowHandles();
        int count = handles.size();
        for (String h : handles) {
            if (!h.equals(mainHandle)) {
                driver.switchTo().window(h);
                driver.close();
            }
        }
        driver.switchTo().window(mainHandle);
        return count;
    }

    // ---------- Validation, Security & Usability ----------
    public List<String> getVisibleFieldValidationErrors() {
        Object res = ((JavascriptExecutor) driver).executeScript(
            "return Array.from(document.querySelectorAll('.ant-form-item-explain-error'))" +
            ".map(function(e){ return e.innerText.trim(); }).filter(Boolean);"
        );
        List<String> errs = new ArrayList<>();
        if (res instanceof List<?>) {
            for (Object item : (List<?>) res) {
                errs.add(String.valueOf(item));
            }
        }
        return errs;
    }

    public boolean hasAlertDialogOpen() {
        try {
            driver.switchTo().alert();
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public boolean hasDatabaseErrorLeaked() {
        String text = driver.findElement(By.tagName("body")).getText();
        return text.contains("SQLException") || text.contains("JDBCConnectionException")
            || text.contains("ORA-") || text.contains("stacktrace") || text.contains("NullPointerException");
    }

    public void refreshAndWaitReady() {
        driver.navigate().refresh();
        new WebDriverWait(driver, Duration.ofSeconds(20))
            .until(ExpectedConditions.visibilityOfElementLocated(By.id("firstName")));
    }

    public boolean canNavigateControlsWithTabKey() {
        pidInput.click();
        pidInput.sendKeys(Keys.TAB);
        WebElement active1 = driver.switchTo().activeElement();
        active1.sendKeys(Keys.TAB);
        WebElement active2 = driver.switchTo().activeElement();
        return active1 != null && active2 != null && !active1.equals(pidInput);
    }

    public boolean hasHorizontalOverflowAt(int width, int height) {
        Dimension original = driver.manage().window().getSize();
        try {
            driver.manage().window().setSize(new Dimension(width, height));
            waitForSeconds();
            Long overflow = (Long) ((JavascriptExecutor) driver).executeScript(
                "return Math.max(0, document.documentElement.scrollWidth - document.documentElement.clientWidth);"
            );
            return overflow != null && overflow > 20;
        } finally {
            driver.manage().window().setSize(original);
        }
    }
}
