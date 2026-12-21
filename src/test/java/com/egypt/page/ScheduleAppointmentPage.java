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
    private static final String MODAL_TITLE = "//*[contains(@class,'ant-modal-title') or contains(@class,'ant-modal-confirm-title')]";
    private static final String MODAL_CONTENT = "//div[contains(@class,'ant-modal-content')]";
    private static final String VISIBLE_DROPDOWN_OPTIONS = "(//div[contains(@class,'ant-select-dropdown') and not(contains(@class,'ant-select-dropdown-hidden'))])[last()]//div[contains(@class,'ant-select-item-option')]";
    private static final String VISIBLE_DROPDOWN_OPTION_EXACT = "(//div[contains(@class,'ant-select-dropdown') and not(contains(@class,'ant-select-dropdown-hidden'))])[last()]//div[contains(@class,'ant-select-item-option') and normalize-space()='%s']";

    private WebDriver driver;
    private boolean lastClickedButtonDisabled = false;
    private String lastCapturedToast = "";

    public boolean wasLastClickedButtonDisabled() {
        return lastClickedButtonDisabled;
    }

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
        List<WebElement> submenus = driver.findElements(By.xpath(SCHEDULE_APPT_SUBMENU));
        boolean submenuVisible = !submenus.isEmpty() && displayedMethod(submenus.get(0));
        if (!submenuVisible) {
            wait.until(ExpectedConditions.visibilityOf(patientDetailsMenu));
            scrollAndClick(patientDetailsMenu);
        }
        WebElement sub = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(SCHEDULE_APPT_SUBMENU)));
        scrollAndClick(sub);
        wait.until(ExpectedConditions.urlContains("/appointment/new-horizontal"));
        wait.until(ExpectedConditions.visibilityOf(firstName));
        wait.until(d -> d.findElements(By.xpath(GRID_ROWS)).size() > 0);
    }

    public void clickBreadcrumbHome() {
        scrollAndClick(breadcrumbHome);
    }

    // ---------- Page Layout & Defaults ----------
    public String getBreadcrumbText() {
        List<WebElement> b = driver.findElements(By.cssSelector(".ant-breadcrumb"));
        return b.isEmpty() ? "" : b.get(0).getText().replaceAll("\\s+", " ").trim();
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
        lastClickedButtonDisabled = false;
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        WebElement btn = wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath(
            "//button[normalize-space()='" + buttonText + "' or .//span[normalize-space()='" + buttonText + "']]"
        )));
        if (!btn.isEnabled() || btn.getDomAttribute("disabled") != null) {
            lastClickedButtonDisabled = true;
            return;
        }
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
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(12));
        By optLoc = By.xpath(String.format(VISIBLE_DROPDOWN_OPTION_EXACT, optionText));
        if (driver.findElements(optLoc).isEmpty()) {
            // Scroll virtualized AntD list if option is below the fold
            ((JavascriptExecutor) driver).executeScript(
                "var dds = Array.from(document.querySelectorAll('.ant-select-dropdown:not(.ant-select-dropdown-hidden)'));" +
                "var last = dds[dds.length - 1];" +
                "if (last) { var h = last.querySelector('.rc-virtual-list-holder'); if (h) h.scrollTop = h.scrollHeight; }"
            );
        }
        WebElement opt = wait.until(ExpectedConditions.presenceOfElementLocated(optLoc));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'}); arguments[0].click();", opt);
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
        By selectBtnLoc = By.xpath("//table//tbody//tr[not(contains(@class,'ant-table-placeholder'))][1]//button[contains(.,'Select')]");
        wait.until(d -> !d.findElements(selectBtnLoc).isEmpty()
            || getMainContentText().contains("Your search did not yield any results"));
        if (driver.findElements(selectBtnLoc).isEmpty()) {
            throw new AssertionError("[SCHEDULE APPOINTMENT BUG - SA07] Patient search returned 0 rows ('Your search did not yield any results').");
        }
        WebElement selectBtn = wait.until(ExpectedConditions.elementToBeClickable(selectBtnLoc));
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
        for (int attempt = 0; attempt < 3; attempt++) {
            try {
                List<WebElement> cells = driver.findElements(By.xpath(AVAILABLE_GRID_CELLS));
                WebElement cell = cells.get(0);
                ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'}); arguments[0].click();", cell);
                break;
            } catch (org.openqa.selenium.StaleElementReferenceException ignored) {
                wait.until(d -> getAvailableSlotCount() > 0);
            }
        }
        wait.until(d -> !getFieldValueById("appdate").trim().isEmpty());
    }

    public void clickLastAvailableGridSlot() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        wait.until(d -> getAvailableSlotCount() > 0);
        for (int attempt = 0; attempt < 3; attempt++) {
            try {
                List<WebElement> cells = driver.findElements(By.xpath(AVAILABLE_GRID_CELLS));
                WebElement cell = cells.get(cells.size() - 1);
                ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'}); arguments[0].click();", cell);
                break;
            } catch (org.openqa.selenium.StaleElementReferenceException ignored) {
                wait.until(d -> getAvailableSlotCount() > 0);
            }
        }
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
        if (lastCapturedToast != null && !lastCapturedToast.isEmpty()) {
            String cached = lastCapturedToast;
            lastCapturedToast = "";
            return cached;
        }
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        wait.until(d -> {
            String t = getVisibleToastsNow();
            return !t.isEmpty() && !t.equalsIgnoreCase("Welcome back!");
        });
        return getVisibleToastsNow();
    }

    public String waitForToastContaining(String expectedSubstring) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        try {
            wait.until(d -> getVisibleToastsNow().toLowerCase().contains(expectedSubstring.toLowerCase()));
        } catch (Exception ignored) {
        }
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
        wait.until(d -> !getVisibleModalText().isEmpty());
        List<WebElement> titles = driver.findElements(By.xpath(MODAL_TITLE));
        for (WebElement t : titles) {
            try {
                if (t.isDisplayed() && !t.getText().trim().isEmpty()) {
                    return t.getText().trim();
                }
            } catch (Exception ignored) {
            }
        }
        return getVisibleModalText();
    }

    public String getVisibleModalText() {
        Object res = ((JavascriptExecutor) driver).executeScript(
            "var wraps = Array.from(document.querySelectorAll('.ant-modal-wrap')).filter(function(w){ return window.getComputedStyle(w).display !== 'none' && window.getComputedStyle(w).visibility !== 'hidden'; });" +
            "var contents = wraps.map(function(w){ return w.querySelector('.ant-modal-content'); }).filter(function(c){ return c && c.innerText.trim().length > 0; });" +
            "return contents.length ? contents[contents.length - 1].innerText.replace(/\\s+/g,' ').trim() : '';"
        );
        return res == null ? "" : String.valueOf(res);
    }

    public void confirmBookingModalIfVisible() {
        lastCapturedToast = "";
        By modalBtnLoc = By.xpath("//div[contains(@class,'ant-modal-content')]//button[.//span[normalize-space()='Book' or normalize-space()='Confirm' or normalize-space()='Yes' or normalize-space()='OK'] or normalize-space()='Book' or normalize-space()='Confirm']");
        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(6));
            wait.until(d -> !getVisibleToastsNow().isEmpty() || !d.findElements(modalBtnLoc).isEmpty());
            String toastNow = getVisibleToastsNow();
            if (!toastNow.isEmpty()) {
                lastCapturedToast = toastNow;
                return;
            }
            List<WebElement> btns = driver.findElements(modalBtnLoc);
            if (!btns.isEmpty()) {
                ((JavascriptExecutor) driver).executeScript("arguments[0].click();", btns.get(0));
            }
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

    // ---------- Patient Appointments List Submodule (/patient/view-appointment) ----------
    private static final String PAL_HEADING = "//h2[contains(normalize-space(),'Patient Appointments List')]";
    private static final String PAL_SUBTITLE = "//span[contains(@class,'ant-typography-secondary') and contains(normalize-space(),'View, Reschedule, or Cancel Appointments')]";
    private static final String PAL_PATIENT_INFO_CARD = "//div[contains(@class,'ant-descriptions')]";
    private static final String PAL_TABLE_HEADERS = "//div[contains(@class,'ant-table')]//thead//th";
    private static final String PAL_TABLE_ROWS = "//tbody[contains(@class,'ant-table-tbody')]//tr[contains(@class,'ant-table-row')]";
    private static final String PAL_PAGINATION_PREV = "//li[contains(@class,'ant-pagination-prev')]";
    private static final String PAL_PAGINATION_NEXT = "//li[contains(@class,'ant-pagination-next')]";
    private static final String PAL_SIZE_SELECTOR = "//li[contains(@class,'ant-pagination-options')]//div[contains(@class,'ant-select-selector')]";
    private static final String PAL_SIZE_SELECTED_TEXT = "//li[contains(@class,'ant-pagination-options')]//span[contains(@class,'ant-select-selection-item')]";

    public void waitForPatientAppointmentsListLoaded() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        wait.until(ExpectedConditions.urlContains("/patient/view-appointment"));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(PAL_HEADING)));
        wait.until(d -> d.findElements(By.xpath(PAL_TABLE_ROWS)).size() > 0
            || d.getPageSource().contains("No appointments found for this patient."));
    }

    public void waitForPatientAppointmentsListWithRows() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        wait.until(ExpectedConditions.urlContains("/patient/view-appointment"));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(PAL_HEADING)));
        wait.until(d -> d.findElements(By.xpath(PAL_TABLE_ROWS)).size() > 0);
    }

    public void openPatientAppointmentsListDirectly(String querySuffix) {
        String url = ConfigReader.get("app.url") + "/patient/view-appointment" + (querySuffix == null ? "" : querySuffix);
        enterApplnUrl(url);
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(PAL_HEADING)));
    }

    public void openPatientAppointmentsListWithoutLogin(String pid) {
        driver.manage().deleteAllCookies();
        ((JavascriptExecutor) driver).executeScript("window.localStorage.clear(); window.sessionStorage.clear();");
        enterApplnUrl(ConfigReader.get("app.url") + "/patient/view-appointment?pid=" + pid);
        new WebDriverWait(driver, Duration.ofSeconds(15))
            .until(ExpectedConditions.urlContains("/login"));
    }

    public boolean isPalHeaderAndSubtitleDisplayed() {
        List<WebElement> h = driver.findElements(By.xpath(PAL_HEADING));
        List<WebElement> s = driver.findElements(By.xpath(PAL_SUBTITLE));
        return !h.isEmpty() && displayedMethod(h.get(0))
            && !s.isEmpty() && displayedMethod(s.get(0))
            && isButtonDisplayed("Go Back");
    }

    public String getPalPatientInfoText() {
        List<WebElement> cards = driver.findElements(By.xpath(PAL_PATIENT_INFO_CARD));
        if (cards.isEmpty()) return "";
        return cards.get(0).getText().replaceAll("\\s+", " ").trim();
    }

    public String getPalPatientInfoFieldValue(String label) {
        List<WebElement> vals = driver.findElements(By.xpath(
            "//div[contains(@class,'ant-descriptions')]//span[contains(@class,'ant-descriptions-item-label') and normalize-space()='"
                + label + "']/following-sibling::span[contains(@class,'ant-descriptions-item-content')]"
        ));
        return vals.isEmpty() ? "" : vals.get(0).getText().trim();
    }

    public List<String> getPalTableHeaders() {
        List<WebElement> ths = driver.findElements(By.xpath(PAL_TABLE_HEADERS));
        List<String> headers = new ArrayList<>();
        for (WebElement th : ths) {
            String t = th.getText().replaceAll("\\s+", " ").trim();
            if (!t.isEmpty()) {
                headers.add(t);
            }
        }
        return headers;
    }

    public int getPalRowCount() {
        return driver.findElements(By.xpath(PAL_TABLE_ROWS)).size();
    }

    public String getPalFirstRowApptId() {
        List<WebElement> rows = driver.findElements(By.xpath(PAL_TABLE_ROWS));
        if (rows.isEmpty()) return "";
        return rows.get(0).findElement(By.cssSelector("td:first-child")).getText().trim();
    }

    public String getPalRowStatusByApptId(String apptId) {
        List<WebElement> rows = driver.findElements(By.xpath(
            PAL_TABLE_ROWS + "[td[1][normalize-space()='" + apptId + "']]"
        ));
        if (rows.isEmpty()) return "";
        List<WebElement> tds = rows.get(0).findElements(By.tagName("td"));
        return tds.size() >= 7 ? tds.get(6).getText().trim() : "";
    }

    public boolean isPalButtonDisabledForApptId(String apptId, String buttonText) {
        List<WebElement> btns = driver.findElements(By.xpath(
            PAL_TABLE_ROWS + "[td[1][normalize-space()='" + apptId + "']]//button[contains(.,'" + buttonText + "')]"
        ));
        if (btns.isEmpty()) return true;
        return !btns.get(0).isEnabled() || btns.get(0).getDomAttribute("disabled") != null;
    }

    public boolean isPalRowButtonDisabled(int oneBasedRowIndex, String buttonText) {
        List<WebElement> btns = driver.findElements(By.xpath(
            "(" + PAL_TABLE_ROWS + ")[" + oneBasedRowIndex + "]//button[contains(.,'" + buttonText + "')]"
        ));
        if (btns.isEmpty()) return true;
        return !btns.get(0).isEnabled() || btns.get(0).getDomAttribute("disabled") != null;
    }

    public String getPalRowDate(int oneBasedRowIndex) {
        List<WebElement> cells = driver.findElements(By.xpath(
            "(" + PAL_TABLE_ROWS + ")[" + oneBasedRowIndex + "]//td[2]"
        ));
        return cells.isEmpty() ? "" : cells.get(0).getText().trim();
    }

    public void clickPalRowAction(int oneBasedRowIndex, String buttonText) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        WebElement btn = wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath(
            "(" + PAL_TABLE_ROWS + ")[" + oneBasedRowIndex + "]//button[contains(.,'" + buttonText + "')]"
        )));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'}); arguments[0].click();", btn);
    }

    public void clickPalActionForApptId(String apptId, String buttonText) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        WebElement btn = wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath(
            PAL_TABLE_ROWS + "[td[1][normalize-space()='" + apptId + "']]//button[contains(.,'" + buttonText + "')]"
        )));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'}); arguments[0].click();", btn);
    }

    public void clickModalButton(String buttonText) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.until(d -> !getVisibleModalText().isEmpty());
        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(By.xpath(
            "(//div[contains(@class,'ant-modal-content')]//button[normalize-space()='" + buttonText
                + "' or .//span[normalize-space()='" + buttonText + "']])[last()]"
        )));
        jsClick(btn);
    }

    public boolean isAnyModalVisible() {
        return !getVisibleModalText().isEmpty();
    }

    public boolean isPalPrevPageDisabled() {
        WebElement prev = driver.findElement(By.xpath(PAL_PAGINATION_PREV));
        String cls = prev.getDomAttribute("class");
        String aria = prev.getDomAttribute("aria-disabled");
        return (cls != null && cls.contains("ant-pagination-disabled")) || "true".equalsIgnoreCase(aria);
    }

    public void clickPalPageNumber(int pageNum) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        WebElement item = wait.until(ExpectedConditions.presenceOfElementLocated(
            By.cssSelector(".ant-pagination-item-" + pageNum)
        ));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'}); arguments[0].click();", item);
    }

    public void clickPalPrevPage() {
        WebElement btn = driver.findElement(By.xpath(PAL_PAGINATION_PREV + "//button"));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'}); arguments[0].click();", btn);
    }

    public void clickPalNextPage() {
        WebElement btn = driver.findElement(By.xpath(PAL_PAGINATION_NEXT + "//button"));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'}); arguments[0].click();", btn);
    }

    public void selectPalPageSize(String optionText) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        WebElement sel = wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath(PAL_SIZE_SELECTOR)));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", sel);
        try {
            wait.until(ExpectedConditions.elementToBeClickable(sel)).click();
        } catch (ElementClickInterceptedException e) {
            ((JavascriptExecutor) driver).executeScript(
                "arguments[0].dispatchEvent(new MouseEvent('mousedown',{bubbles:true})); arguments[0].click();", sel
            );
        }
        WebElement opt = wait.until(ExpectedConditions.elementToBeClickable(By.xpath(
            "(//div[contains(@class,'ant-select-dropdown') and not(contains(@class,'ant-select-dropdown-hidden'))])[last()]//div[contains(@class,'ant-select-item-option') and contains(.,'" + optionText + "')]"
        )));
        try {
            opt.click();
        } catch (ElementClickInterceptedException e) {
            jsClick(opt);
        }
    }

    public String getPalSelectedPageSizeText() {
        List<WebElement> items = driver.findElements(By.xpath(PAL_SIZE_SELECTED_TEXT));
        return items.isEmpty() ? "" : items.get(0).getText().trim();
    }

    public String getPalTableText() {
        List<WebElement> tables = driver.findElements(By.cssSelector(".ant-table"));
        return tables.isEmpty() ? "" : tables.get(0).getText().replaceAll("\\s+", " ").trim();
    }

    public String getMainContentText() {
        Object res = ((JavascriptExecutor) driver).executeScript(
            "var m = document.querySelector('main, .ant-layout-content'); return m ? m.innerText.replace(/\\s+/g,' ').trim() : document.body.innerText.replace(/\\s+/g,' ').trim();"
        );
        return res == null ? "" : String.valueOf(res);
    }

    public String findFirstCancelledApptId() {
        List<WebElement> rows = driver.findElements(By.xpath(PAL_TABLE_ROWS));
        for (WebElement row : rows) {
            List<WebElement> tds = row.findElements(By.tagName("td"));
            if (tds.size() >= 7) {
                String st = tds.get(6).getText().trim();
                if ("C".equalsIgnoreCase(st) || "CAN".equalsIgnoreCase(st) || st.toLowerCase().contains("cancel")) {
                    return tds.get(0).getText().trim();
                }
            }
        }
        return "";
    }

    // ---------- All 9 Schedule Appointment Sub-Modules & Expanded Controls Helpers ----------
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

    public void waitForPageSettled(String expectedUrlPart, String expectedHeading) {
        waitForUrlContains(expectedUrlPart);
        waitForHeadingContaining(expectedHeading);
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

    public int getMainInputCount() {
        return driver.findElements(By.cssSelector("main input, .ant-layout-content input")).size();
    }

    public int getMainButtonCount() {
        return driver.findElements(By.cssSelector("main button, .ant-layout-content button")).size();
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
