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
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.egypt.utills.BaseClass;
import com.egypt.utills.ConfigReader;

public class ScheduleAppointmentPage extends BaseClass {

    // ---------- Sidebar & Header ----------
    private static final String PATIENT_DETAILS_MENU = "//span[@class='sidebar-label' and normalize-space()='Patient Details']";
    private static final String SCHEDULE_APPT_SUBMENU = "//a[contains(@class,'submenu-item') and contains(@href,'/appointment/new-horizontal') and normalize-space()='Schedule Appointment']";
    private static final String PAGE_HEADING = "//h2[normalize-space()='Schedule Appointment']";
    private static final String BREADCRUMB = "//nav[contains(@class,'ant-breadcrumb')] | //div[contains(@class,'ant-breadcrumb')]";
    private static final String BREADCRUMB_HOME = "//nav[contains(@class,'ant-breadcrumb')]//a[normalize-space()='Home'] | //div[contains(@class,'ant-breadcrumb')]//a[normalize-space()='Home']";

    // ---------- Search & Booking Form Fields ----------
    private static final String FIRST_NAME = "//input[@id='firstName']";
    private static final String LAST_NAME = "//input[@id='lastName']";
    private static final String NATIONAL_ID = "//input[@id='sosec']";
    private static final String PHONE = "//input[@id='phone']";
    private static final String DOB = "//input[@id='dob']";
    private static final String REASON_SELECT = "//input[@id='proreason']/ancestor::div[contains(@class,'ant-select')]";
    private static final String SLOT_SELECT = "//input[@id='slots']/ancestor::div[contains(@class,'ant-select')]";
    private static final String VIDEO_CALL_CB = "//input[@id='videoCall']";
    private static final String APP_DATE = "//input[@id='appdate']";
    private static final String LOCATION_SELECT = "//input[@id='locationId']/ancestor::div[contains(@class,'ant-select')]";
    private static final String CATEGORY_SELECT = "//input[@id='category']/ancestor::div[contains(@class,'ant-select')]";
    private static final String HOUR_SELECT = "//input[@id='hr1']/ancestor::div[contains(@class,'ant-select')]";
    private static final String MIN_SELECT = "//input[@id='min1']/ancestor::div[contains(@class,'ant-select')]";
    private static final String AMPM_SELECT = "//input[@id='ampm1']/ancestor::div[contains(@class,'ant-select')]";
    private static final String PATIENT_ID = "//input[@id='patientid']";
    private static final String PAT_BALANCE = "//input[@id='txtBalance']";
    private static final String PAT_COPAY = "//input[@id='txtCopay']";
    private static final String STATUS_SELECT = "//input[@id='newstatus']/ancestor::div[contains(@class,'ant-select')]";
    private static final String REF_PROVIDER_SELECT = "//input[@id='refdoid']/ancestor::div[contains(@class,'ant-select')]";
    private static final String PRI_PROVIDER_SELECT = "//input[@id='pridoid']/ancestor::div[contains(@class,'ant-select')]";
    private static final String COMMENTS = "//textarea[@id='comments']";

    // ---------- Weekly Grid & Right Panel ----------
    private static final String GRID_TABLE = "//table";
    private static final String GRID_HEADERS = "//table//thead//th";
    private static final String GRID_ROWS = "//table//tbody//tr";
    private static final String AVAILABLE_GRID_CELLS = "//table//tbody//td[contains(@class,'scheduler-cell-available')]";
    private static final String GRID_NEXT_ARROW = "//button[.//*[contains(@class,'anticon-arrow-right') or contains(@class,'anticon-right')]] | //button[@aria-label='right']";
    private static final String GRID_PREV_ARROW = "//button[.//*[contains(@class,'anticon-arrow-left') or contains(@class,'anticon-left')]] | //button[@aria-label='left']";
    private static final String GRID_LOCATION_SELECT = "(//*[normalize-space()='Location:']/following::div[contains(@class,'ant-select')])[1]";
    private static final String GRID_PHYSICIAN_SELECT = "(//*[normalize-space()='Physician:']/following::div[contains(@class,'ant-select')])[1]";

    // ---------- Common AntD Locators ----------
    private static final String TOAST_NOTICES = "//div[contains(@class,'ant-message-notice')]";
    private static final String MODAL_TITLE = "//div[contains(@class,'ant-modal-title')]";
    private static final String MODAL_CONTENT = "//div[contains(@class,'ant-modal-content')]";
    private static final String VISIBLE_DROPDOWN_OPTIONS = "(//div[contains(@class,'ant-select-dropdown') and not(contains(@class,'ant-select-dropdown-hidden'))])[last()]//div[contains(@class,'ant-select-item-option')]";
    private static final String VISIBLE_DROPDOWN_OPTION_EXACT = "(//div[contains(@class,'ant-select-dropdown') and not(contains(@class,'ant-select-dropdown-hidden'))])[last()]//div[contains(@class,'ant-select-item-option') and normalize-space()='%s']";

    private WebDriver driver;

    public ScheduleAppointmentPage(WebDriver driver) {
        if (driver == null) {
            throw new IllegalArgumentException("WebDriver is NULL. Initialize driver before creating ScheduleAppointmentPage.");
        }
        this.driver = driver;
        PageFactory.initElements(driver, this);
    }

    @FindBy(xpath = PATIENT_DETAILS_MENU) private WebElement patientDetailsMenu;
    @FindBy(xpath = SCHEDULE_APPT_SUBMENU) private WebElement scheduleApptSubmenu;
    @FindBy(xpath = PAGE_HEADING) private WebElement pageHeading;
    @FindBy(xpath = BREADCRUMB) private WebElement breadcrumb;
    @FindBy(xpath = BREADCRUMB_HOME) private WebElement breadcrumbHome;
    @FindBy(xpath = FIRST_NAME) private WebElement firstName;
    @FindBy(xpath = LAST_NAME) private WebElement lastName;
    @FindBy(xpath = NATIONAL_ID) private WebElement nationalId;
    @FindBy(xpath = PHONE) private WebElement phone;
    @FindBy(xpath = DOB) private WebElement dob;
    @FindBy(xpath = REASON_SELECT) private WebElement reasonSelect;
    @FindBy(xpath = SLOT_SELECT) private WebElement slotSelect;
    @FindBy(xpath = VIDEO_CALL_CB) private WebElement videoCallCb;
    @FindBy(xpath = APP_DATE) private WebElement appDate;
    @FindBy(xpath = LOCATION_SELECT) private WebElement locationSelect;
    @FindBy(xpath = CATEGORY_SELECT) private WebElement categorySelect;
    @FindBy(xpath = HOUR_SELECT) private WebElement hourSelect;
    @FindBy(xpath = MIN_SELECT) private WebElement minSelect;
    @FindBy(xpath = AMPM_SELECT) private WebElement ampmSelect;
    @FindBy(xpath = PATIENT_ID) private WebElement patientId;
    @FindBy(xpath = PAT_BALANCE) private WebElement patBalance;
    @FindBy(xpath = PAT_COPAY) private WebElement patCopay;
    @FindBy(xpath = STATUS_SELECT) private WebElement statusSelect;
    @FindBy(xpath = REF_PROVIDER_SELECT) private WebElement refProviderSelect;
    @FindBy(xpath = PRI_PROVIDER_SELECT) private WebElement priProviderSelect;
    @FindBy(xpath = COMMENTS) private WebElement comments;

    // ---------- Helpers ----------
    private void scrollAndClick(WebElement el) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        wait.until(ExpectedConditions.visibilityOf(el));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center', inline:'nearest'});", el);
        try {
            wait.until(ExpectedConditions.elementToBeClickable(el)).click();
        } catch (ElementClickInterceptedException e) {
            jsClick(el);
        }
    }

    private void clearAndType(WebElement el, String text) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        wait.until(ExpectedConditions.visibilityOf(el));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center', inline:'nearest'}); arguments[0].focus();", el);
        el.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        if (text != null && !text.isEmpty()) {
            el.sendKeys(text);
        }
    }

    private void openAntSelect(WebElement selectContainer) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center', inline:'nearest'});", selectContainer);
        wait.until(ExpectedConditions.visibilityOf(selectContainer));
        WebElement selector = selectContainer.findElement(By.cssSelector(".ant-select-selector"));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center', inline:'nearest'});", selector);
        try {
            wait.until(ExpectedConditions.elementToBeClickable(selector)).click();
        } catch (ElementClickInterceptedException e) {
            ((JavascriptExecutor) driver).executeScript(
                "arguments[0].dispatchEvent(new MouseEvent('mousedown', {bubbles: true})); arguments[0].click();",
                selector
            );
        }
    }

    private String getSelectText(WebElement selectContainer) {
        List<WebElement> items = selectContainer.findElements(By.cssSelector(".ant-select-selection-item"));
        if (!items.isEmpty()) {
            return items.get(0).getText().trim();
        }
        return selectContainer.getText().trim();
    }

    // ---------- Navigation ----------
    public void openDirectUrlWithoutLogin() {
        driver.manage().deleteAllCookies();
        ((JavascriptExecutor) driver).executeScript("window.localStorage.clear(); window.sessionStorage.clear();");
        enterApplnUrl(ConfigReader.get("app.url") + "/appointment/new-horizontal");
        new WebDriverWait(driver, Duration.ofSeconds(15))
            .until(ExpectedConditions.urlContains("/login"));
    }

    public void navigateToScheduleAppointment() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(25));
        wait.until(ExpectedConditions.visibilityOf(patientDetailsMenu));
        scrollAndClick(patientDetailsMenu);
        wait.until(ExpectedConditions.visibilityOf(scheduleApptSubmenu));
        scrollAndClick(scheduleApptSubmenu);
        wait.until(ExpectedConditions.urlContains("/appointment/new-horizontal"));
        wait.until(ExpectedConditions.visibilityOf(firstName));
        wait.until(d -> d.findElements(By.xpath(GRID_ROWS)).size() > 0);
    }

    public void clickBreadcrumbHome() {
        scrollAndClick(breadcrumbHome);
    }

    // ---------- Page Layout & Defaults ----------
    public String getBreadcrumbText() {
        return elementGetText(breadcrumb).replaceAll("\\s+", " ").trim();
    }

    public boolean areAllMainLayoutSectionsDisplayed() {
        boolean basic = displayedMethod(pageHeading)
            && displayedMethod(firstName)
            && displayedMethod(lastName)
            && displayedMethod(nationalId)
            && displayedMethod(phone)
            && displayedMethod(patBalance)
            && displayedMethod(patCopay)
            && displayedMethod(statusSelect)
            && displayedMethod(comments)
            && isButtonDisplayed("+ New App")
            && isButtonDisplayed("Search Patient")
            && isButtonDisplayed("Next Available")
            && isButtonDisplayed("Display")
            && isButtonDisplayed("Select Slot");
        boolean hasGrid = driver.findElements(By.xpath(GRID_TABLE)).size() > 0
            && driver.findElements(By.xpath(GRID_ROWS)).size() > 0;
        boolean hasFollowUp = driver.getPageSource().contains("Follow Up Config");
        return basic && hasGrid && hasFollowUp;
    }

    public boolean isButtonDisplayed(String buttonText) {
        List<WebElement> btns = driver.findElements(By.xpath(
            "//button[normalize-space()='" + buttonText + "' or .//span[normalize-space()='" + buttonText + "']]"
        ));
        return !btns.isEmpty() && displayedMethod(btns.get(0));
    }

    public void clickButton(String buttonText) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        WebElement btn = wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath(
            "//button[normalize-space()='" + buttonText + "' or .//span[normalize-space()='" + buttonText + "']]"
        )));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center', inline:'nearest'});", btn);
        scrollAndClick(btn);
    }

    public String getFieldValueById(String id) {
        String val = driver.findElement(By.id(id)).getDomProperty("value");
        return val == null ? "" : val;
    }

    public void enterFieldById(String id, String value) {
        clearAndType(driver.findElement(By.id(id)), value);
    }

    public String getSelectedDropdownValue(String fieldId) {
        WebElement container = driver.findElement(By.xpath("//input[@id='" + fieldId + "']/ancestor::div[contains(@class,'ant-select')]"));
        return getSelectText(container);
    }

    public List<String> openDropdownAndGetOptions(String fieldId) {
        WebElement container = driver.findElement(By.xpath("//input[@id='" + fieldId + "']/ancestor::div[contains(@class,'ant-select')]"));
        openAntSelect(container);
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(VISIBLE_DROPDOWN_OPTIONS)));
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

    public void selectDropdownOption(String fieldId, String optionText) {
        WebElement container = driver.findElement(By.xpath("//input[@id='" + fieldId + "']/ancestor::div[contains(@class,'ant-select')]"));
        openAntSelect(container);
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        WebElement opt = wait.until(ExpectedConditions.elementToBeClickable(
            By.xpath(String.format(VISIBLE_DROPDOWN_OPTION_EXACT, optionText))
        ));
        try {
            opt.click();
        } catch (ElementClickInterceptedException e) {
            jsClick(opt);
        }
        wait.until(d -> getSelectText(container).contains(optionText));
    }

    public void selectFirstDropdownOption(String fieldId) {
        WebElement container = driver.findElement(By.xpath("//input[@id='" + fieldId + "']/ancestor::div[contains(@class,'ant-select')]"));
        openAntSelect(container);
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        WebElement opt = wait.until(ExpectedConditions.elementToBeClickable(
            By.xpath("(" + VISIBLE_DROPDOWN_OPTIONS + ")[1]")
        ));
        try {
            opt.click();
        } catch (ElementClickInterceptedException e) {
            jsClick(opt);
        }
    }

    public boolean isVideoCallChecked() {
        return selectedMethod(videoCallCb);
    }

    public void setVideoCall(boolean checked) {
        if (isVideoCallChecked() != checked) {
            jsClick(videoCallCb);
        }
    }

    public boolean isPatBalanceReadOnly() {
        String ro = patBalance.getDomAttribute("readonly");
        return ro != null && ("true".equalsIgnoreCase(ro) || ro.isEmpty() || "readonly".equalsIgnoreCase(ro));
    }

    // ---------- Patient Search & Select ----------
    public void selectFirstPatientFromSearchResults() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        wait.until(ExpectedConditions.urlContains("/patient/search"));
        WebElement selectBtn = wait.until(ExpectedConditions.elementToBeClickable(
            By.xpath("//table//tbody//tr[not(contains(@class,'ant-table-placeholder'))][1]//button[contains(.,'Select')]")
        ));
        scrollAndClick(selectBtn);
        wait.until(ExpectedConditions.urlContains("/appointment/new-horizontal"));
        wait.until(d -> !getFieldValueById("patientid").trim().isEmpty());
    }

    public String getSelectPatientSearchResultText() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        wait.until(ExpectedConditions.urlContains("/patient/search"));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//h2[contains(normalize-space(),'Select Patient')]")));
        WebElement results = wait.until(ExpectedConditions.visibilityOfElementLocated(
            By.xpath("//div[contains(@class,'search-results-section')]")
        ));
        wait.until(d -> {
            String t = results.getText().trim();
            return !t.isEmpty() && !t.contains("Loading");
        });
        return results.getText().replaceAll("\\s+", " ").trim();
    }

    public String getSelectedPatientPanelText() {
        Object res = ((JavascriptExecutor) driver).executeScript(
            "var m = document.body.innerText.match(/Selected Patient:[\\s\\S]{0,180}/);" +
            "return m ? m[0].replace(/\\s+/g,' ').trim() : '';"
        );
        return res == null ? "" : String.valueOf(res);
    }

    public boolean isAnyAlertPresent() {
        try {
            driver.switchTo().alert();
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    // ---------- Grid & Right Slot Panel ----------
    public List<String> getGridDayHeaders() {
        List<WebElement> ths = driver.findElements(By.xpath(GRID_HEADERS));
        List<String> headers = new ArrayList<>();
        for (WebElement th : ths) {
            headers.add(th.getText().replaceAll("\\s+", " ").trim());
        }
        return headers;
    }

    public int getGridRowCount() {
        return driver.findElements(By.xpath(GRID_ROWS)).size();
    }

    public int getAvailableSlotCount() {
        return driver.findElements(By.xpath(AVAILABLE_GRID_CELLS)).size();
    }

    public void clickFirstAvailableGridSlot() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        wait.until(d -> getAvailableSlotCount() > 0);
        WebElement cell = driver.findElements(By.xpath(AVAILABLE_GRID_CELLS)).get(0);
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'}); arguments[0].click();", cell);
        wait.until(d -> !getFieldValueById("appdate").trim().isEmpty());
    }

    public void clickLastAvailableGridSlot() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        wait.until(d -> getAvailableSlotCount() > 0);
        List<WebElement> cells = driver.findElements(By.xpath(AVAILABLE_GRID_CELLS));
        WebElement cell = cells.get(cells.size() - 1);
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'}); arguments[0].click();", cell);
        wait.until(d -> !getFieldValueById("appdate").trim().isEmpty());
    }

    public String getRightSlotPanelText() {
        Object res = ((JavascriptExecutor) driver).executeScript(
            "var cards = Array.from(document.querySelectorAll('.ant-card'));" +
            "var target = cards.find(function(c){ return c.innerText.includes('Select Slot'); });" +
            "return target ? target.innerText.replace(/\\s+/g,' ').trim() : '';"
        );
        return res == null ? "" : String.valueOf(res);
    }

    public void clickGridNextWeekArrow() {
        List<WebElement> arrows = driver.findElements(By.xpath(GRID_NEXT_ARROW));
        if (!arrows.isEmpty()) {
            scrollAndClick(arrows.get(0));
        }
    }

    public void clickGridPrevWeekArrow() {
        List<WebElement> arrows = driver.findElements(By.xpath(GRID_PREV_ARROW));
        if (!arrows.isEmpty()) {
            scrollAndClick(arrows.get(0));
        }
    }

    public void selectGridLocation(String locName) {
        WebElement sel = driver.findElement(By.xpath(GRID_LOCATION_SELECT));
        openAntSelect(sel);
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        WebElement opt = wait.until(ExpectedConditions.elementToBeClickable(
            By.xpath(String.format(VISIBLE_DROPDOWN_OPTION_EXACT, locName))
        ));
        jsClick(opt);
    }

    public String getGridLocationText() {
        return getSelectText(driver.findElement(By.xpath(GRID_LOCATION_SELECT)));
    }

    public void selectGridPhysicianSecondOption() {
        WebElement sel = driver.findElement(By.xpath(GRID_PHYSICIAN_SELECT));
        openAntSelect(sel);
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(VISIBLE_DROPDOWN_OPTIONS)));
        List<WebElement> opts = driver.findElements(By.xpath(VISIBLE_DROPDOWN_OPTIONS));
        WebElement target = opts.size() > 1 ? opts.get(1) : opts.get(0);
        jsClick(target);
    }

    public String getGridPhysicianText() {
        return getSelectText(driver.findElement(By.xpath(GRID_PHYSICIAN_SELECT)));
    }

    // ---------- Toasts, Modals & Responsive Check ----------
    public String waitForToastText() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.until(d -> {
            String t = getVisibleToastsNow();
            return !t.isEmpty() && !t.equalsIgnoreCase("Welcome back!");
        });
        return getVisibleToastsNow();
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

    public String waitForModalTitle() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        WebElement title = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(MODAL_TITLE)));
        return title.getText().trim();
    }

    public String getVisibleModalText() {
        List<WebElement> modals = driver.findElements(By.xpath(MODAL_CONTENT));
        for (WebElement m : modals) {
            if (m.isDisplayed()) {
                return m.getText().replaceAll("\\s+", " ").trim();
            }
        }
        return "";
    }

    public void confirmBookingModalIfVisible() {
        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(4));
            WebElement bookBtn = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//div[contains(@class,'ant-modal-content')]//button[.//span[normalize-space()='Book'] or normalize-space()='Book']")
            ));
            jsClick(bookBtn);
        } catch (Exception ignored) {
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
