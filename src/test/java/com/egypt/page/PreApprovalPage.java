package com.egypt.page;

import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

import org.openqa.selenium.By;
import org.openqa.selenium.ElementNotInteractableException;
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
import com.egypt.utills.ConfigReader;

/**
 * Page Object Model for EgyHB Pro "Billing Details -> Pre Approval"
 * ({@code /ehb-QA/appointment/pre-approval}), including its Search Patient
 * flow ({@code /ehb-QA/patient/search?source=preApproval}), Transfer Facility
 * modals, post-save Diagnosis (ICD) & Procedure (CPT) modals, File Upload,
 * Finalization, and Search Pre Approval ({@code /ehb-QA/appointment/pre-approval/search}).
 *
 * <p>Uses explicit {@link WebDriverWait} throughout with zero {@code Thread.sleep()}.</p>
 */
public class PreApprovalPage extends BaseClass {

    /**
     * Lightweight snapshot of an active patient row discovered dynamically from
     * Search Patient so tests avoid hardcoded patient IDs.
     */
    public static final class ActivePatientSummary {
        private final String pid;
        private final String name;
        private final String dob;
        private final String nationalId;
        private final String phone;
        private final String insurance;
        private final String status;

        public ActivePatientSummary(String pid, String name, String dob, String nationalId,
                String phone, String insurance, String status) {
            this.pid = pid == null ? "" : pid.trim();
            this.name = name == null ? "" : name.trim();
            this.dob = dob == null ? "" : dob.trim();
            this.nationalId = nationalId == null ? "" : nationalId.trim();
            this.phone = phone == null ? "" : phone.trim();
            this.insurance = insurance == null ? "" : insurance.trim();
            this.status = status == null ? "" : status.trim();
        }

        public String getPid() { return pid; }
        public String getName() { return name; }
        public String getDob() { return dob; }
        public String getNationalId() { return nationalId; }
        public String getPhone() { return phone; }
        public String getInsurance() { return insurance; }
        public String getStatus() { return status; }

        public String getFirstNameToken() {
            String[] parts = name.trim().split("\\s+");
            return parts.length > 0 ? parts[0] : "";
        }

        public String getLastNameToken() {
            String[] parts = name.trim().split("\\s+");
            return parts.length > 1 ? parts[parts.length - 1] : getFirstNameToken();
        }

        @Override
        public String toString() {
            return "ActivePatient{pid='" + pid + "', name='" + name + "', dob='" + dob
                    + "', nid='" + nationalId + "', insurance='" + insurance + "', status='" + status + "'}";
        }
    }

    // ==================== 1. Sidebar Navigation & Page Shell ====================

    private static final By BILLING_DETAILS_MENU = By.xpath(
            "//span[contains(@class,'sidebar-label') and normalize-space()='Billing Details']");
    private static final By PRE_APPROVAL_SUBMENU = By.xpath(
            "//a[contains(@class,'submenu-item') and normalize-space()='Pre Approval']"
            + " | //a[contains(@href,'/appointment/pre-approval') and not(contains(@href,'/search'))]"
            + " | //span[contains(@class,'submenu-item') and normalize-space()='Pre Approval']");
    private static final By COLLAPSE_MENU_TRIGGER = By.xpath(
            "//button[contains(.,'Collapse menu')] | //div[contains(@class,'sidebar')]//*[normalize-space()='Collapse menu']");

    private static final By PAGE_HEADING = By.xpath(
            "//h2[normalize-space()='Pre Approval'] | //*[self::h1 or self::h2 or self::h3][contains(normalize-space(),'Pre Approval') and not(contains(normalize-space(),'Search'))]");
    private static final By TOP_SEARCH_PRE_APPROVAL_BTN = By.xpath(
            "//button[.//span[normalize-space()='Search Pre Approval'] or normalize-space()='Search Pre Approval']");
    private static final By TOP_CANCEL_BTN = By.xpath(
            "//button[@type='button' and (.//span[normalize-space()='Cancel'] or normalize-space()='Cancel')]");
    private static final By SAVE_UPDATE_BTN = By.xpath(
            "//button[.//span[contains(normalize-space(),'Save / Update PreApproval')] or contains(normalize-space(),'Save / Update PreApproval')]");
    private static final By CLOSE_BTN = By.xpath(
            "//button[@type='button' and (.//span[normalize-space()='Close'] or normalize-space()='Close')][not(ancestor::div[contains(@class,'ant-modal')])]");
    private static final By ATTACH_FILES_BTN = By.xpath(
            "//span[contains(@class,'ant-upload')]//button[.//span[contains(normalize-space(),'Attach files')] or contains(normalize-space(),'Attach files')]");
    private static final By ATTACH_FILES_INPUT = By.xpath(
            "//span[contains(@class,'ant-upload')]//input[@type='file']");
    private static final By FINALIZE_BTN = By.xpath(
            "//button[contains(@class,'preapproval-finalize-btn') or .//span[contains(normalize-space(),'Finalize for Submission')] or contains(normalize-space(),'Finalize for Submission')]");

    // ==================== 2. Header & Core Form Fields ====================

    private static final By PID_INPUT = By.id("pid");
    private static final By SEARCH_PATIENT_BTN = By.xpath(
            "//button[.//span[normalize-space()='Search Patient'] or normalize-space()='Search Patient']");
    private static final By PRE_AUTH_ID_INPUT = By.id("preauthid");
    private static final By DOS_INPUT = By.id("appdate");

    private static final By LOCATION_INPUT = By.id("oid");
    private static final By LOCATION_SELECTOR = By.xpath(
            "//input[@id='oid']/ancestor::div[contains(@class,'ant-select-selector')][1]");
    private static final By REND_PHYSICIAN_INPUT = By.id("doid");
    private static final By REND_PHYSICIAN_SELECTOR = By.xpath(
            "//input[@id='doid']/ancestor::div[contains(@class,'ant-select-selector')][1]");
    private static final By PRO_PHYSICIAN_INPUT = By.id("proddoid");
    private static final By PRO_PHYSICIAN_SELECTOR = By.xpath(
            "//input[@id='proddoid']/ancestor::div[contains(@class,'ant-select-selector')][1]");

    private static final By ENCOUNTER_TYPE_INPUT = By.id("encounterType");
    private static final By ENCOUNTER_TYPE_SELECTOR = By.xpath(
            "//input[@id='encounterType']/ancestor::div[contains(@class,'ant-select-selector')][1]");
    private static final By ENCOUNTER_START_TYPE_INPUT = By.id("encounterStartType");
    private static final By ENCOUNTER_START_TYPE_SELECTOR = By.xpath(
            "//input[@id='encounterStartType']/ancestor::div[contains(@class,'ant-select-selector')][1]");
    private static final By ENCOUNTER_END_TYPE_INPUT = By.id("encounterEndType");
    private static final By ENCOUNTER_END_TYPE_SELECTOR = By.xpath(
            "//input[@id='encounterEndType']/ancestor::div[contains(@class,'ant-select-selector')][1]");

    private static final By TRANSFER_START_INPUT = By.id("encounterTransferStartPreAuth");
    private static final By TRANSFER_START_SEARCH_BTN = By.xpath(
            "//input[@id='encounterTransferStartPreAuth']/following::button[.//span[normalize-space()='Search'] or normalize-space()='Search'][1]");
    private static final By TRANSFER_END_INPUT = By.id("encounterTransferEndPreAuth");
    private static final By TRANSFER_END_SEARCH_BTN = By.xpath(
            "//input[@id='encounterTransferEndPreAuth']/following::button[.//span[normalize-space()='Search'] or normalize-space()='Search'][1]");

    // ==================== 3. Transfer Facility Modals ====================

    private static final String TRANSFER_START_MODAL_ROOT =
            "//div[contains(@class,'ant-modal-wrap') and not(contains(@style,'display: none'))]"
            + "//div[contains(@class,'ant-modal') and .//div[contains(@class,'ant-modal-title') and contains(normalize-space(),'Transfer Start Facility')]]";
    private static final String TRANSFER_END_MODAL_ROOT =
            "//div[contains(@class,'ant-modal-wrap') and not(contains(@style,'display: none'))]"
            + "//div[contains(@class,'ant-modal') and .//div[contains(@class,'ant-modal-title') and contains(normalize-space(),'Transfer End Facility')]]";

    // ==================== 4. Search Patient Route (/patient/search?source=preApproval) ====================

    private static final By SP_HEADING = By.xpath(
            "//*[self::h1 or self::h2 or self::h3 or self::div][normalize-space()='Select Patient']");
    private static final By SP_PID_INPUT = By.id("pid");
    private static final By SP_SSN_INPUT = By.id("ssn");
    private static final By SP_FIRST_NAME_INPUT = By.id("firstName");
    private static final By SP_LAST_NAME_INPUT = By.id("lastName");
    private static final By SP_USERNAME_INPUT = By.id("usrname");
    private static final By SP_MEDNO_INPUT = By.id("medno");
    private static final By SP_DOB_INPUT = By.id("dob");
    private static final By SP_ORDER_BY_SELECTOR = By.xpath(
            "//input[@id='orderby']/ancestor::div[contains(@class,'ant-select-selector')][1]");
    private static final By SP_SPORTS_TYPE_SELECTOR = By.xpath(
            "//input[@id='sportType']/ancestor::div[contains(@class,'ant-select-selector')][1]");
    private static final By SP_CLUB_NAME_CONTAINER = By.xpath(
            "//input[@id='clubName']/ancestor::div[contains(concat(' ', normalize-space(@class), ' '), ' ant-select ')][1]");
    private static final By SP_CLUB_NAME_INPUT = By.id("clubName");
    private static final By SP_REGULAR_RADIO = By.xpath(
            "//input[@name='selectBy' and @value='Regular Search']");
    private static final By SP_REGULAR_LABEL = By.xpath(
            "//input[@name='selectBy' and @value='Regular Search']/ancestor::label[1]");
    private static final By SP_STATEMENT_RADIO = By.xpath(
            "//input[@name='selectBy' and @value='Statement']");
    private static final By SP_STATEMENT_LABEL = By.xpath(
            "//input[@name='selectBy' and @value='Statement']/ancestor::label[1]");
    private static final By SP_CLEAR_BTN = By.xpath(
            "//button[.//span[normalize-space()='Clear'] or normalize-space()='Clear']");
    private static final By SP_SEARCH_BTN = By.xpath(
            "//button[@type='submit' and (.//span[normalize-space()='Search'] or normalize-space()='Search')]");
    private static final By SP_NEW_PATIENT_BTN = By.xpath(
            "//button[.//span[normalize-space()='New patient'] or normalize-space()='New patient']");
    private static final By SP_CANCEL_BTN = By.xpath(
            "//button[.//span[normalize-space()='Cancel'] or normalize-space()='Cancel']");
    private static final By SP_TABLE_HEADERS = By.xpath(
            "//div[contains(@class,'ant-table')]//thead//th");
    private static final By SP_TABLE_ROWS = By.xpath(
            "//tbody[contains(@class,'ant-table-tbody')]//tr[contains(@class,'ant-table-row')]");
    private static final By SP_EMPTY_STATE = By.xpath(
            "//*[contains(@class,'ant-empty') or contains(@class,'ant-table-placeholder')"
            + " or contains(normalize-space(),'No data') or contains(normalize-space(),'No patients')"
            + " or contains(normalize-space(),'did not yield any results')]");

    // ==================== 5. Post-Save Diagnosis (ICD) & Procedures (CPT) ====================

    private static final By DIAG_ICD_INPUT = By.xpath(
            "//input[contains(@class,'preapproval-icd-input') or @placeholder='Enter ICD Code']");
    private static final By DIAG_SEARCH_BTN = By.xpath(
            "//input[contains(@class,'preapproval-icd-input') or @placeholder='Enter ICD Code']/following::button[.//span[normalize-space()='Search'] or normalize-space()='Search'][1]");
    private static final By DIAG_ADD_BTN = By.xpath(
            "//button[.//span[contains(normalize-space(),'Add Diagnosis Code')] or contains(normalize-space(),'Add Diagnosis Code')]");
    private static final By DIAG_TABLE_ROWS = By.xpath(
            "//table[.//th[contains(normalize-space(),'Diagnosis Code')]]//tbody//tr[not(contains(@class,'ant-table-placeholder')) and not(contains(@class,'ant-table-measure-row')) and not(contains(normalize-space(),'No data available'))]");

    private static final String ICD_MODAL_ROOT =
            "//div[contains(@class,'ant-modal-wrap') and not(contains(@style,'display: none'))]"
            + "//div[contains(@class,'ant-modal') and .//div[contains(@class,'ant-modal-title') and contains(normalize-space(),'Search ICD Diagnosis Code')]]";
    private static final By ICD_MODAL = By.xpath(ICD_MODAL_ROOT);
    private static final By ICD_MODAL_CLOSE = By.xpath(ICD_MODAL_ROOT + "//button[contains(@class,'ant-modal-close')]");
    private static final By ICD_MODAL_SEARCH_BY = By.xpath("(" + ICD_MODAL_ROOT + "//div[contains(@class,'ant-select-selector')])[1]");
    private static final By ICD_MODAL_INPUT = By.xpath(ICD_MODAL_ROOT + "//input[@placeholder='Enter search keyword...' or contains(@class,'ant-input')]");
    private static final By ICD_MODAL_SEARCH_BTN = By.xpath(ICD_MODAL_ROOT + "//button[.//span[normalize-space()='Search'] or normalize-space()='Search']");
    private static final By ICD_MODAL_LINKS = By.xpath(ICD_MODAL_ROOT + "//tbody//td//a[normalize-space()!='']");
    private static final By ICD_MODAL_EMPTY = By.xpath(ICD_MODAL_ROOT + "//*[contains(@class,'ant-empty') or contains(normalize-space(),'No data')]");

    private static final By ADD_PROC_OPEN_BTN = By.xpath(
            "//button[.//span[contains(normalize-space(),'Add Procedure Codes')] or contains(normalize-space(),'Add Procedure Codes')]");
    private static final By PROC_TABLE_ROWS = By.xpath(
            "//table[.//th[contains(normalize-space(),'Procedure Code')]]//tbody//tr[not(contains(@class,'ant-table-placeholder')) and not(contains(@class,'ant-table-measure-row')) and not(contains(normalize-space(),'No data available'))]");

    private static final String PROC_MODAL_ROOT =
            "//div[contains(@class,'ant-modal-wrap') and not(contains(@style,'display: none'))]"
            + "//div[contains(@class,'ant-modal') and .//div[contains(@class,'ant-modal-title') and normalize-space()='Add Procedure Code']]";
    private static final By PROC_MODAL = By.xpath(PROC_MODAL_ROOT);
    private static final By PROC_MODAL_CLOSE_X = By.xpath(PROC_MODAL_ROOT + "//button[contains(@class,'ant-modal-close')]");
    private static final By PROC_MODAL_CLOSE_BTN = By.xpath(PROC_MODAL_ROOT + "//button[@type='button' and (.//span[normalize-space()='Close'] or normalize-space()='Close')]");
    private static final By PROC_MODAL_SUBMIT_BTN = By.xpath(PROC_MODAL_ROOT + "//button[@type='submit' or .//span[contains(normalize-space(),'Add Procedure')]]");
    private static final By PROC_FROM_DATE = By.xpath(PROC_MODAL_ROOT + "//input[@id='fromDate']");
    private static final By PROC_TO_DATE = By.xpath(PROC_MODAL_ROOT + "//input[@id='toDate']");
    private static final By PROC_CODE_TYPE_SELECTOR = By.xpath(PROC_MODAL_ROOT + "//input[@id='codeType']/ancestor::div[contains(@class,'ant-select-selector')][1]");
    private static final By PROC_CODE_INPUT = By.xpath(PROC_MODAL_ROOT + "//input[@id='procCode']");
    private static final By PROC_CODE_SEARCH_BTN = By.xpath(PROC_MODAL_ROOT + "//input[@id='procCode']/following::button[.//span[normalize-space()='Search'] or normalize-space()='Search'][1]");
    private static final By PROC_UNITS_SELECTOR = By.xpath(PROC_MODAL_ROOT + "//input[@id='units']/ancestor::div[contains(@class,'ant-select-selector')][1]");
    private static final By PROC_CHARGES_INPUT = By.xpath(PROC_MODAL_ROOT + "//input[@id='amt']");
    private static final By PROC_STATUS_SELECTOR = By.xpath(PROC_MODAL_ROOT + "//input[@id='status']/ancestor::div[contains(@class,'ant-select-selector')][1]");

    private static final String CPT_MODAL_ROOT =
            "//div[contains(@class,'ant-modal-wrap') and not(contains(@style,'display: none'))]"
            + "//div[contains(@class,'ant-modal') and .//div[contains(@class,'ant-modal-title') and contains(normalize-space(),'Search CPT Codes')]]";
    private static final By CPT_MODAL = By.xpath(CPT_MODAL_ROOT);
    private static final By CPT_MODAL_CODE_INPUT = By.xpath("(" + CPT_MODAL_ROOT + "//input[contains(@class,'ant-input')])[1]");
    private static final By CPT_MODAL_SEARCH_BTN = By.xpath(CPT_MODAL_ROOT + "//button[.//span[normalize-space()='Search'] or normalize-space()='Search']");
    private static final By CPT_MODAL_ROWS = By.xpath(CPT_MODAL_ROOT + "//tbody[contains(@class,'ant-table-tbody')]//tr[contains(@class,'ant-table-row')]");
    private static final By CPT_MODAL_CLOSE = By.xpath(CPT_MODAL_ROOT + "//button[contains(@class,'ant-modal-close')]");

    // ==================== 6. Search Pre Approval Screen ====================

    private static final By SEARCH_PA_HEADING = By.xpath(
            "//h2[contains(normalize-space(),'Search Preapproval') or contains(normalize-space(),'Search Pre Approval')]");
    private static final By SEARCH_PA_CLAIMID = By.id("claimid");
    private static final By SEARCH_PA_SUBMIT = By.xpath(
            "//button[.//span[normalize-space()='Submit'] or normalize-space()='Submit']");
    private static final By SEARCH_PA_CLEAR = By.xpath(
            "//button[.//span[normalize-space()='Clear'] or normalize-space()='Clear']");

    // ==================== 7. Shared Ant Design Popups & Feedback ====================

    private static final By VISIBLE_DROPDOWN_POPUP = By.cssSelector(".ant-select-dropdown:not(.ant-select-dropdown-hidden)");
    private static final By DROPDOWN_OPTION_ITEMS = By.cssSelector(".ant-select-item-option");
    private static final By LOADING_SPINNER = By.cssSelector(".ant-spin-spinning");
    private static final By FORM_VALIDATION_ERRORS = By.xpath(
            "//div[contains(@class,'ant-form-item-explain-error')][normalize-space()!='']");
    private static final By TOAST_MESSAGES = By.cssSelector(
            ".ant-message-notice-content, .ant-notification-notice-message, .ant-notification-notice-description");
    private static final By SUCCESS_NOTICE = By.cssSelector(
            ".ant-message-success, .ant-notification-notice-success, .ant-alert-success");
    private static final By ERROR_NOTICE = By.cssSelector(
            ".ant-message-error, .ant-notification-notice-error, .ant-alert-error");
    private static final By WARNING_NOTICE = By.cssSelector(
            ".ant-message-warning, .ant-notification-notice-warning, .ant-alert-warning");
    private static final By VISIBLE_DATE_PICKER_DROPDOWN = By.cssSelector(
            ".ant-picker-dropdown:not(.ant-picker-dropdown-hidden)");

    private final WebDriver driver;
    private final int explicitWaitSeconds;

    public PreApprovalPage(WebDriver driver) {
        if (driver == null) {
            throw new IllegalArgumentException("WebDriver is null. Initialize browser before creating PreApprovalPage.");
        }
        this.driver = driver;
        int configured = 20;
        try {
            configured = ConfigReader.getInt("wait.explicit");
        } catch (Exception ignored) {
            // Default 20s
        }
        this.explicitWaitSeconds = Math.max(configured, 10);
    }

    // ==================== Low-Level Explicit Wait Helpers ====================

    private WebDriverWait waitExplicit() {
        return new WebDriverWait(driver, Duration.ofSeconds(explicitWaitSeconds));
    }

    private WebDriverWait waitShort(int seconds) {
        return new WebDriverWait(driver, Duration.ofSeconds(seconds));
    }

    private Keys selectAllModifier() {
        String os = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
        return os.contains("mac") ? Keys.COMMAND : Keys.CONTROL;
    }

    private WebElement waitVisible(By locator) {
        return waitExplicit().until(d -> {
            for (WebElement el : d.findElements(locator)) {
                try {
                    if (el.isDisplayed()) {
                        return el;
                    }
                } catch (StaleElementReferenceException ignored) {
                    // Retry
                }
            }
            return null;
        });
    }

    private WebElement waitClickable(By locator) {
        return waitExplicit().until(d -> {
            for (WebElement el : d.findElements(locator)) {
                try {
                    if (el.isDisplayed() && el.isEnabled()) {
                        return el;
                    }
                } catch (StaleElementReferenceException ignored) {
                    // Retry
                }
            }
            return null;
        });
    }

    private void scrollIntoView(WebElement el) {
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({block:'center', inline:'nearest'});", el);
    }

    private void safeClick(By locator) {
        WebElement el = waitClickable(locator);
        clickElementSafely(el);
    }

    private void clickElementSafely(WebElement el) {
        scrollIntoView(el);
        try {
            el.click();
        } catch (ElementNotInteractableException | StaleElementReferenceException e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", el);
        }
    }

    private void clickViaJs(WebElement el) {
        scrollIntoView(el);
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", el);
    }

    private void clearAndType(By locator, String value) {
        WebElement el = waitVisible(locator);
        scrollIntoView(el);
        try {
            el.click();
        } catch (ElementNotInteractableException e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", el);
        }
        el.sendKeys(Keys.chord(selectAllModifier(), "a"), Keys.BACK_SPACE);
        String current = el.getDomProperty("value");
        if (current != null && !current.isEmpty()) {
            el.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        }
        if (value != null && !value.isEmpty()) {
            el.sendKeys(value);
        }
    }

    private WebElement findFirstVisible(By locator) {
        for (WebElement el : driver.findElements(locator)) {
            try {
                if (el.isDisplayed()) {
                    return el;
                }
            } catch (StaleElementReferenceException ignored) {
                // Skip
            }
        }
        return null;
    }

    public boolean isElementVisibleNow(By locator) {
        return findFirstVisible(locator) != null;
    }

    private String getInputValue(By locator) {
        WebElement el = waitVisible(locator);
        String val = el.getDomProperty("value");
        if (val == null) {
            val = el.getAttribute("value");
        }
        return val == null ? "" : val.trim();
    }

    private void waitForSpinnersGone() {
        try {
            waitShort(12).until(d -> d.findElements(LOADING_SPINNER).stream().noneMatch(el -> {
                try {
                    return el.isDisplayed();
                } catch (StaleElementReferenceException e) {
                    return false;
                }
            }));
        } catch (TimeoutException ignored) {
            // Proceed
        }
    }

    // ==================== Ant Design Select & DatePicker Helpers ====================

    private WebElement openAntSelectAndGetPopup(By selectorLocator) {
        WebElement selector = waitClickable(selectorLocator);
        clickElementSafely(selector);
        return waitExplicit().until(d -> {
            List<WebElement> popups = d.findElements(VISIBLE_DROPDOWN_POPUP);
            for (int i = popups.size() - 1; i >= 0; i--) {
                try {
                    if (popups.get(i).isDisplayed()) {
                        return popups.get(i);
                    }
                } catch (StaleElementReferenceException ignored) {
                    // Retry
                }
            }
            return null;
        });
    }

    private void waitForDropdownPopupToClose() {
        try {
            waitShort(4).until(d -> d.findElements(VISIBLE_DROPDOWN_POPUP).stream().noneMatch(p -> {
                try {
                    return p.isDisplayed();
                } catch (StaleElementReferenceException e) {
                    return false;
                }
            }));
        } catch (TimeoutException ignored) {
            // Proceed
        }
    }

    private String extractOptionLabel(WebElement opt) {
        String title = opt.getDomAttribute("title");
        if (title != null && !title.trim().isEmpty()) {
            return title.trim();
        }
        String text = opt.getText();
        return text == null ? "" : text.trim();
    }

    private boolean isPlaceholderOption(String label) {
        if (label == null || label.trim().isEmpty()) {
            return true;
        }
        String lower = label.trim().toLowerCase(Locale.ROOT);
        return lower.equals("select")
                || lower.equals("select one")
                || lower.equals("-- select --")
                || lower.startsWith("select ")
                || lower.equals("none");
    }

    private String selectAntOption(By selectorLocator, By inputLocator, String targetText) {
        openAntSelectAndGetPopup(selectorLocator);
        String expected = targetText.trim();

        if (inputLocator != null) {
            List<WebElement> inputs = driver.findElements(inputLocator);
            if (!inputs.isEmpty()) {
                try {
                    WebElement inp = inputs.get(0);
                    String ro = inp.getDomAttribute("readonly");
                    if (ro == null && inp.isEnabled()) {
                        inp.sendKeys(Keys.chord(selectAllModifier(), "a"), Keys.BACK_SPACE);
                        inp.sendKeys(expected);
                    }
                } catch (Exception ignored) {
                    // Non-searchable select
                }
            }
        }

        WebElement matched = waitExplicit().until(d -> {
            List<WebElement> popups = d.findElements(VISIBLE_DROPDOWN_POPUP);
            for (int i = popups.size() - 1; i >= 0; i--) {
                WebElement popup = popups.get(i);
                try {
                    if (!popup.isDisplayed()) {
                        continue;
                    }
                    List<WebElement> options = popup.findElements(DROPDOWN_OPTION_ITEMS);
                    for (WebElement opt : options) {
                        if (extractOptionLabel(opt).equalsIgnoreCase(expected)) {
                            return opt;
                        }
                    }
                    for (WebElement opt : options) {
                        if (extractOptionLabel(opt).toLowerCase(Locale.ROOT)
                                .contains(expected.toLowerCase(Locale.ROOT))) {
                            return opt;
                        }
                    }
                } catch (StaleElementReferenceException ignored) {
                    // Retry
                }
            }
            return null;
        });

        String chosen = extractOptionLabel(matched);
        clickElementSafely(matched);
        waitForDropdownPopupToClose();
        return chosen;
    }

    private String selectFirstValidAntOption(By selectorLocator, String excludeLabel) {
        openAntSelectAndGetPopup(selectorLocator);
        String excluded = excludeLabel == null ? "" : excludeLabel.trim();

        WebElement chosen = waitExplicit().until(d -> {
            List<WebElement> popups = d.findElements(VISIBLE_DROPDOWN_POPUP);
            for (int i = popups.size() - 1; i >= 0; i--) {
                WebElement popup = popups.get(i);
                try {
                    if (!popup.isDisplayed()) {
                        continue;
                    }
                    for (WebElement opt : popup.findElements(DROPDOWN_OPTION_ITEMS)) {
                        String label = extractOptionLabel(opt);
                        if (!isPlaceholderOption(label)
                                && (excluded.isEmpty() || !label.equalsIgnoreCase(excluded))) {
                            return opt;
                        }
                    }
                } catch (StaleElementReferenceException ignored) {
                    // Retry
                }
            }
            return null;
        });

        String label = extractOptionLabel(chosen);
        clickElementSafely(chosen);
        waitForDropdownPopupToClose();
        return label;
    }

    private List<String> getAntDropdownOptions(By selectorLocator) {
        WebElement popup = openAntSelectAndGetPopup(selectorLocator);
        try {
            waitShort(5).until(d -> !popup.findElements(DROPDOWN_OPTION_ITEMS).isEmpty());
        } catch (TimeoutException ignored) {
            // Empty
        }
        List<String> options = new ArrayList<>();
        for (WebElement opt : popup.findElements(DROPDOWN_OPTION_ITEMS)) {
            try {
                String label = extractOptionLabel(opt);
                if (!label.isEmpty() && !options.contains(label)) {
                    options.add(label);
                }
            } catch (StaleElementReferenceException ignored) {
                // Skip
            }
        }
        new Actions(driver).sendKeys(Keys.ESCAPE).perform();
        waitForDropdownPopupToClose();
        return options;
    }

    private String getSelectedText(By selectorLocator) {
        WebElement selector = waitVisible(selectorLocator);
        List<WebElement> selected = selector.findElements(By.cssSelector(".ant-select-selection-item"));
        if (!selected.isEmpty()) {
            return selected.get(0).getText().trim();
        }
        List<WebElement> placeholder = selector.findElements(By.cssSelector(".ant-select-selection-placeholder"));
        return placeholder.isEmpty() ? "" : placeholder.get(0).getText().trim();
    }

    private void setDatePickerValue(By inputLocator, String mmDdYyyy) {
        WebElement input = waitVisible(inputLocator);
        clickElementSafely(input);
        input.sendKeys(Keys.chord(selectAllModifier(), "a"), Keys.BACK_SPACE);
        String remaining = input.getDomProperty("value");
        if (remaining != null && !remaining.isEmpty()) {
            input.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        }
        if (mmDdYyyy != null && !mmDdYyyy.isEmpty()) {
            input.sendKeys(mmDdYyyy);
            input.sendKeys(Keys.ENTER);
        }
        input.sendKeys(Keys.TAB);
    }

    // ==================== 1. Navigation & Shell ====================

    public void navigateToPreApproval() {
        if (isPreApprovalPageLoaded() && !driver.getCurrentUrl().contains("pid=") && !driver.getCurrentUrl().contains("preauthid=")) {
            return;
        }
        String currentUrl = driver.getCurrentUrl();
        if (currentUrl != null && currentUrl.toLowerCase(Locale.ROOT).contains("/login")) {
            throw new IllegalStateException("Must be logged in before navigating to Pre Approval. URL: " + currentUrl);
        }
        waitVisible(BILLING_DETAILS_MENU);
        if (findFirstVisible(PRE_APPROVAL_SUBMENU) == null) {
            safeClick(BILLING_DETAILS_MENU);
            waitExplicit().until(d -> findFirstVisible(PRE_APPROVAL_SUBMENU) != null);
        }
        WebElement submenu = waitExplicit().until(d -> findFirstVisible(PRE_APPROVAL_SUBMENU));
        clickElementSafely(submenu);
        waitForPreApprovalReady();
    }

    public void collapseSidebarIfExpanded() {
        WebElement collapseBtn = findFirstVisible(COLLAPSE_MENU_TRIGGER);
        if (collapseBtn != null) {
            String text = collapseBtn.getText();
            if (text != null && text.toLowerCase(Locale.ROOT).contains("collapse menu")) {
                clickElementSafely(collapseBtn);
            }
        }
    }

    public void waitForPreApprovalReady() {
        waitVisible(PAGE_HEADING);
        waitVisible(PRE_AUTH_ID_INPUT);
        waitVisible(SAVE_UPDATE_BTN);
        waitForSpinnersGone();
    }

    public boolean isPreApprovalPageLoaded() {
        String url = driver.getCurrentUrl();
        return url != null
                && url.toLowerCase(Locale.ROOT).contains("/appointment/pre-approval")
                && !url.toLowerCase(Locale.ROOT).contains("/search")
                && isElementVisibleNow(PAGE_HEADING)
                && isElementVisibleNow(PRE_AUTH_ID_INPUT);
    }

    public boolean isHeadingVisible() { return isElementVisibleNow(PAGE_HEADING); }
    public boolean isSearchPreApprovalButtonVisible() { return isElementVisibleNow(TOP_SEARCH_PRE_APPROVAL_BTN); }
    public boolean isCancelButtonVisible() { return isElementVisibleNow(TOP_CANCEL_BTN); }
    public boolean isSaveUpdateButtonVisible() { return isElementVisibleNow(SAVE_UPDATE_BTN); }
    public boolean isCloseButtonVisible() { return isElementVisibleNow(CLOSE_BTN); }
    public boolean isSearchPatientButtonVisible() { return isElementVisibleNow(SEARCH_PATIENT_BTN); }
    public boolean isAttachFilesButtonVisible() { return isElementVisibleNow(ATTACH_FILES_BTN); }

    public void clickTopCancel() {
        safeClick(TOP_CANCEL_BTN);
        waitShort(10).until(d -> !isPreApprovalPageLoaded());
    }

    public void clickBottomClose() {
        safeClick(CLOSE_BTN);
        waitShort(10).until(d -> !d.getCurrentUrl().equals(driver.getCurrentUrl()) || !isPreApprovalPageLoaded());
    }

    public String clickBottomCloseAndWaitForNavigation(String previousUrl) {
        safeClick(CLOSE_BTN);
        try {
            waitShort(12).until(d -> {
                String u = d.getCurrentUrl();
                return u != null && !u.equals(previousUrl);
            });
        } catch (TimeoutException ignored) {
            // Return current URL for assertion
        }
        return driver.getCurrentUrl();
    }

    public void clickSearchPreApprovalTopBar() {
        safeClick(TOP_SEARCH_PRE_APPROVAL_BTN);
        waitExplicit().until(d ->
                d.getCurrentUrl().toLowerCase(Locale.ROOT).contains("/pre-approval/search")
                        && isElementVisibleNow(SEARCH_PA_HEADING));
        waitForSpinnersGone();
    }

    public boolean isSearchPreApprovalPageLoaded() {
        return driver.getCurrentUrl().toLowerCase(Locale.ROOT).contains("/pre-approval/search")
                && isElementVisibleNow(SEARCH_PA_HEADING)
                && isElementVisibleNow(SEARCH_PA_CLAIMID)
                && isElementVisibleNow(SEARCH_PA_SUBMIT)
                && isElementVisibleNow(SEARCH_PA_CLEAR);
    }

    // ==================== 2. Header Identifiers & Read-Only Checks ====================

    private By headerInputByLabel(String labelPrefix) {
        return By.xpath(
                "//label[starts-with(normalize-space(),'" + labelPrefix + "')]"
                + "/ancestor::div[contains(concat(' ', normalize-space(@class), ' '), ' ant-form-item ')][1]//input"
                + " | //label[starts-with(normalize-space(),'" + labelPrefix + "')]/following::input[1]");
    }

    public String getPatientIdValue() { return getInputValue(PID_INPUT); }
    public String getPreApprovalIdValue() { return getInputValue(PRE_AUTH_ID_INPUT); }
    public String getDosValue() { return getInputValue(DOS_INPUT); }

    public int getPreApprovalIdInt() {
        try {
            return Integer.parseInt(getPreApprovalIdValue().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    public String getReadOnlyHeaderFieldValue(String labelPrefix) {
        return getInputValue(headerInputByLabel(labelPrefix));
    }

    public boolean isHeaderFieldReadOnly(String labelPrefix) {
        By locator = "Pre Approval ID".equalsIgnoreCase(labelPrefix) ? PRE_AUTH_ID_INPUT : headerInputByLabel(labelPrefix);
        WebElement el = waitVisible(locator);
        String ro = el.getDomAttribute("readonly");
        String dis = el.getDomAttribute("disabled");
        boolean attrLocked = ro != null || dis != null || !el.isEnabled();
        String before = el.getDomProperty("value");
        try {
            el.sendKeys("TEST999");
        } catch (Exception ignored) {
            return true;
        }
        String after = el.getDomProperty("value");
        return attrLocked && String.valueOf(before).equals(String.valueOf(after));
    }

    // ==================== 3. Core Form Fields & Encounters ====================

    public String getSelectedLocation() { return getSelectedText(LOCATION_SELECTOR); }
    public String selectFirstValidLocation() { return selectFirstValidAntOption(LOCATION_SELECTOR, null); }
    public String selectDifferentLocation(String current) { return selectFirstValidAntOption(LOCATION_SELECTOR, current); }

    public String getSelectedRendPhysician() { return getSelectedText(REND_PHYSICIAN_SELECTOR); }
    public String selectFirstValidRendPhysician() { return selectFirstValidAntOption(REND_PHYSICIAN_SELECTOR, null); }
    public String selectDifferentRendPhysician(String current) { return selectFirstValidAntOption(REND_PHYSICIAN_SELECTOR, current); }

    public String getSelectedProPhysician() { return getSelectedText(PRO_PHYSICIAN_SELECTOR); }
    public String selectFirstValidProPhysician() { return selectFirstValidAntOption(PRO_PHYSICIAN_SELECTOR, null); }
    public String selectDifferentProPhysician(String current) { return selectFirstValidAntOption(PRO_PHYSICIAN_SELECTOR, current); }

    public void setDosDate(String mmDdYyyy) { setDatePickerValue(DOS_INPUT, mmDdYyyy); }

    public String getSelectedEncounterType() { return getSelectedText(ENCOUNTER_TYPE_SELECTOR); }
    public List<String> getEncounterTypeOptions() { return getAntDropdownOptions(ENCOUNTER_TYPE_SELECTOR); }
    public String selectEncounterType(String opt) { return selectAntOption(ENCOUNTER_TYPE_SELECTOR, ENCOUNTER_TYPE_INPUT, opt); }

    public String getSelectedEncounterStartType() { return getSelectedText(ENCOUNTER_START_TYPE_SELECTOR); }
    public List<String> getEncounterStartTypeOptions() { return getAntDropdownOptions(ENCOUNTER_START_TYPE_SELECTOR); }
    public String selectEncounterStartType(String opt) { return selectAntOption(ENCOUNTER_START_TYPE_SELECTOR, ENCOUNTER_START_TYPE_INPUT, opt); }

    public String getSelectedEncounterEndType() { return getSelectedText(ENCOUNTER_END_TYPE_SELECTOR); }
    public List<String> getEncounterEndTypeOptions() { return getAntDropdownOptions(ENCOUNTER_END_TYPE_SELECTOR); }
    public String selectEncounterEndType(String opt) { return selectAntOption(ENCOUNTER_END_TYPE_SELECTOR, ENCOUNTER_END_TYPE_INPUT, opt); }

    // ==================== 4. Transfer Start & Transfer End Modals ====================

    public String getTransferStartCode() { return getInputValue(TRANSFER_START_INPUT); }
    public String getTransferEndCode() { return getInputValue(TRANSFER_END_INPUT); }

    public void openTransferStartModal() {
        collapseSidebarIfExpanded();
        safeClick(TRANSFER_START_SEARCH_BTN);
        waitVisible(By.xpath(TRANSFER_START_MODAL_ROOT));
        waitForSpinnersGone();
    }

    public void openTransferEndModal() {
        collapseSidebarIfExpanded();
        safeClick(TRANSFER_END_SEARCH_BTN);
        waitVisible(By.xpath(TRANSFER_END_MODAL_ROOT));
        waitForSpinnersGone();
    }

    public boolean isTransferModalOpen(boolean isStart) {
        return isElementVisibleNow(By.xpath(isStart ? TRANSFER_START_MODAL_ROOT : TRANSFER_END_MODAL_ROOT));
    }

    public String filterAndSelectFacilityInTransferModal(boolean isStart, String letterTag, String keyword) {
        String root = isStart ? TRANSFER_START_MODAL_ROOT : TRANSFER_END_MODAL_ROOT;
        if (letterTag != null && !letterTag.isEmpty()) {
            By tag = By.xpath(root + "//span[contains(@class,'ant-tag-checkable') and normalize-space()='" + letterTag + "']");
            WebElement tagEl = findFirstVisible(tag);
            if (tagEl != null) {
                clickViaJs(tagEl);
                waitForSpinnersGone();
            }
        }
        if (keyword != null && !keyword.isEmpty()) {
            By searchInput = By.xpath(root + "//input[@placeholder='Enter search text...' or contains(@class,'ant-input')]");
            clearAndType(searchInput, keyword);
            safeClick(By.xpath(root + "//button[.//span[normalize-space()='Search'] or normalize-space()='Search']"));
            waitForSpinnersGone();
        }
        By facilityLinks = By.xpath(root + "//tbody//td//a[normalize-space()!='']");
        if (driver.findElements(facilityLinks).isEmpty()) {
            WebElement allTag = findFirstVisible(By.xpath(root + "//span[contains(@class,'ant-tag-checkable') and normalize-space()='All']"));
            if (allTag != null) {
                clickViaJs(allTag);
                waitForSpinnersGone();
            }
        }
        WebElement firstLink = waitExplicit().until(d -> {
            List<WebElement> links = d.findElements(facilityLinks);
            return links.isEmpty() ? null : links.get(0);
        });
        String code = firstLink.getText().trim();
        clickViaJs(firstLink);
        waitExplicit().until(d -> !isTransferModalOpen(isStart));
        return code;
    }

    public void closeTransferModalViaX(boolean isStart) {
        String root = isStart ? TRANSFER_START_MODAL_ROOT : TRANSFER_END_MODAL_ROOT;
        safeClick(By.xpath(root + "//button[contains(@class,'ant-modal-close')]"));
        waitExplicit().until(d -> !isTransferModalOpen(isStart));
    }

    // ==================== 5. Search Patient Route Actions ====================

    public void clickSearchPatient() {
        safeClick(SEARCH_PATIENT_BTN);
        waitExplicit().until(d ->
                d.getCurrentUrl().toLowerCase(Locale.ROOT).contains("/patient/search")
                        && isElementVisibleNow(SP_SEARCH_BTN));
        waitForSpinnersGone();
    }

    public boolean isSearchPatientPageLoaded() {
        return driver.getCurrentUrl().toLowerCase(Locale.ROOT).contains("/patient/search")
                && isElementVisibleNow(SP_SEARCH_BTN)
                && isElementVisibleNow(SP_PID_INPUT);
    }

    public void clickSpSearch() {
        safeClick(SP_SEARCH_BTN);
        waitForSpinnersGone();
        waitExplicit().until(d ->
                !d.findElements(SP_TABLE_ROWS).isEmpty()
                        || isElementVisibleNow(SP_EMPTY_STATE)
                        || isElementVisibleNow(ERROR_NOTICE));
    }

    public void clickSpClear() {
        safeClick(SP_CLEAR_BTN);
    }

    public void clickSpCancel() {
        safeClick(SP_CANCEL_BTN);
        try {
            waitShort(10).until(d -> !d.getCurrentUrl().toLowerCase(Locale.ROOT).contains("/patient/search"));
        } catch (TimeoutException ignored) {
            // Let caller assert resulting URL/page
        }
        waitForSpinnersGone();
    }

    public void clickSpNewPatient() {
        safeClick(SP_NEW_PATIENT_BTN);
        waitExplicit().until(d ->
                d.getCurrentUrl().toLowerCase(Locale.ROOT).contains("/patient/demographics")
                        || isElementVisibleNow(By.id("firstName")));
        waitForSpinnersGone();
    }

    public void enterSpPatientId(String pid) { clearAndType(SP_PID_INPUT, pid); }
    public void enterSpNationalId(String ssn) { clearAndType(SP_SSN_INPUT, ssn); }
    public void enterSpFirstName(String fn) { clearAndType(SP_FIRST_NAME_INPUT, fn); }
    public void enterSpLastName(String ln) { clearAndType(SP_LAST_NAME_INPUT, ln); }
    public void enterSpUsername(String usr) { clearAndType(SP_USERNAME_INPUT, usr); }
    public void enterSpMedNo(String med) { clearAndType(SP_MEDNO_INPUT, med); }

    public String getSpInputValue(String id) { return getInputValue(By.id(id)); }

    public String pickSpDobViaDatePicker() {
        WebElement dob = waitVisible(SP_DOB_INPUT);
        clickElementSafely(dob);
        WebElement panel = waitExplicit().until(d -> findFirstVisible(VISIBLE_DATE_PICKER_DROPDOWN));
        List<WebElement> prevYear = panel.findElements(By.cssSelector("button.ant-picker-header-super-prev-btn"));
        if (!prevYear.isEmpty()) {
            clickViaJs(prevYear.get(0));
        }
        List<WebElement> cells = panel.findElements(
                By.cssSelector("td.ant-picker-cell-in-view:not(.ant-picker-cell-disabled)"));
        if (!cells.isEmpty()) {
            clickViaJs(cells.get(Math.min(10, cells.size() - 1)));
        }
        return getInputValue(SP_DOB_INPUT);
    }

    public void setSpDobText(String dobValue) {
        setDatePickerValue(SP_DOB_INPUT, dobValue);
    }

    public List<String> getSpOrderByOptions() { return getAntDropdownOptions(SP_ORDER_BY_SELECTOR); }
    public String getSpSelectedOrderBy() { return getSelectedText(SP_ORDER_BY_SELECTOR); }
    public String selectSpOrderBy(String opt) { return selectAntOption(SP_ORDER_BY_SELECTOR, null, opt); }

    public List<String> getSpSportsTypeOptions() { return getAntDropdownOptions(SP_SPORTS_TYPE_SELECTOR); }
    public String selectSpSportsType(String sport) { return selectAntOption(SP_SPORTS_TYPE_SELECTOR, null, sport); }

    public boolean isSpClubNameDisabled() {
        WebElement container = waitVisible(SP_CLUB_NAME_CONTAINER);
        String cls = container.getDomAttribute("class");
        boolean containerDisabled = cls != null && cls.contains("ant-select-disabled");
        List<WebElement> inputs = driver.findElements(SP_CLUB_NAME_INPUT);
        boolean inputDisabled = !inputs.isEmpty()
                && (inputs.get(0).getDomAttribute("disabled") != null || !inputs.get(0).isEnabled());
        return containerDisabled || inputDisabled;
    }

    public boolean waitForSpClubNameEnabled() {
        try {
            return Boolean.TRUE.equals(waitShort(6).until(d -> !isSpClubNameDisabled()));
        } catch (TimeoutException e) {
            return false;
        }
    }

    public void selectSpRadio(String mode) {
        if ("Statement".equalsIgnoreCase(mode)) {
            safeClick(SP_STATEMENT_LABEL);
            waitShort(5).until(d -> isSpRadioSelected("Statement"));
        } else {
            safeClick(SP_REGULAR_LABEL);
            waitShort(5).until(d -> isSpRadioSelected("Regular Search"));
        }
    }

    public boolean isSpRadioSelected(String mode) {
        By radio = "Statement".equalsIgnoreCase(mode) ? SP_STATEMENT_RADIO : SP_REGULAR_RADIO;
        List<WebElement> els = driver.findElements(radio);
        return !els.isEmpty() && els.get(0).isSelected();
    }

    public List<String> getSpTableHeaders() {
        List<String> headers = new ArrayList<>();
        for (WebElement th : driver.findElements(SP_TABLE_HEADERS)) {
            if (th.isDisplayed()) {
                String txt = th.getText().trim();
                if (!txt.isEmpty()) {
                    headers.add(txt);
                }
            }
        }
        return headers;
    }

    public int getSpResultRowCount() {
        return driver.findElements(SP_TABLE_ROWS).size();
    }

    public List<ActivePatientSummary> getSpVisiblePatients() {
        List<ActivePatientSummary> list = new ArrayList<>();
        for (WebElement row : driver.findElements(SP_TABLE_ROWS)) {
            try {
                List<WebElement> cells = row.findElements(By.tagName("td"));
                if (cells.size() >= 8) {
                    list.add(new ActivePatientSummary(
                            cells.get(0).getText(),
                            cells.get(1).getText(),
                            cells.get(2).getText(),
                            cells.get(3).getText(),
                            cells.get(4).getText(),
                            cells.get(5).getText(),
                            cells.get(7).getText()));
                }
            } catch (StaleElementReferenceException ignored) {
                // Skip
            }
        }
        return list;
    }

    public List<ActivePatientSummary> getSpActivePatients() {
        List<ActivePatientSummary> all = getSpVisiblePatients();
        List<ActivePatientSummary> active = new ArrayList<>();
        for (ActivePatientSummary p : all) {
            if (!p.getPid().isEmpty()
                    && (p.getStatus().isEmpty() || p.getStatus().toLowerCase(Locale.ROOT).contains("active"))) {
                active.add(p);
            }
        }
        return active.isEmpty() ? all : active;
    }

    public ActivePatientSummary selectSpPatientByIndex(int zeroBasedIndex) {
        List<ActivePatientSummary> active = getSpActivePatients();
        if (active.size() <= zeroBasedIndex) {
            throw new IllegalStateException("Expected at least " + (zeroBasedIndex + 1)
                    + " active patients in Search Patient results, found " + active.size());
        }
        ActivePatientSummary target = active.get(zeroBasedIndex);
        selectSpPatientById(target.getPid());
        return target;
    }

    public void selectSpPatientById(String pid) {
        By selectBtn = By.xpath(
                "//tbody[contains(@class,'ant-table-tbody')]//tr[contains(@class,'ant-table-row') and "
                + "(@data-row-key='" + pid + "' or .//td[1][normalize-space()='" + pid + "'])]"
                + "//button[.//span[normalize-space()='Select'] or normalize-space()='Select']");
        safeClick(selectBtn);
        waitForPreApprovalReady();
        waitExplicit().until(d ->
                !getPatientIdValue().isEmpty()
                        && !"-".equals(getReadOnlyHeaderFieldValue("Patient Name"))
                        && !getReadOnlyHeaderFieldValue("Patient Name").isEmpty());
        waitForSpinnersGone();
    }

    public ActivePatientSummary searchAndSelectActivePatient(int zeroBasedIndex) {
        clickSearchPatient();
        clickSpSearch();
        return selectSpPatientByIndex(zeroBasedIndex);
    }

    // ==================== 6. Save / Update PreApproval & Expansion ====================

    public void clickSaveUpdatePreApproval() {
        safeClick(SAVE_UPDATE_BTN);
        waitForSpinnersGone();
    }

    public boolean rapidDoubleClickSaveUpdate() {
        WebElement btn = waitClickable(SAVE_UPDATE_BTN);
        scrollIntoView(btn);
        btn.click();
        boolean locked = false;
        try {
            String cls = btn.getDomAttribute("class");
            locked = !btn.isEnabled() || (cls != null && cls.contains("ant-btn-loading"));
            if (!locked) {
                btn.click();
            }
        } catch (Exception ignored) {
            locked = true;
        }
        waitForSpinnersGone();
        return locked;
    }

    public boolean waitForPreApprovalSaved() {
        try {
            return Boolean.TRUE.equals(waitShort(15).until(d ->
                    getPreApprovalIdInt() > 0 || isElementVisibleNow(DIAG_ADD_BTN)));
        } catch (TimeoutException e) {
            return false;
        }
    }

    public boolean areExpandedControlsVisible() {
        return isElementVisibleNow(DIAG_ICD_INPUT)
                && isElementVisibleNow(DIAG_ADD_BTN)
                && isElementVisibleNow(ADD_PROC_OPEN_BTN)
                && isElementVisibleNow(ATTACH_FILES_BTN)
                && isElementVisibleNow(FINALIZE_BTN);
    }

    public void ensureValidDraftSaved(int patientIndex) {
        searchAndSelectActivePatient(patientIndex);
        if (isPlaceholderOption(getSelectedLocation())) {
            selectFirstValidLocation();
        }
        if (isPlaceholderOption(getSelectedRendPhysician())) {
            selectFirstValidRendPhysician();
        }
        clickSaveUpdatePreApproval();
        waitForPreApprovalSaved();
    }

    // ==================== 7. Diagnosis (ICD) Actions ====================

    public void enterDiagnosisCodeDirectly(String code) {
        clearAndType(DIAG_ICD_INPUT, code);
    }

    public String getDiagnosisInputValue() {
        return getInputValue(DIAG_ICD_INPUT);
    }

    public void clickAddDiagnosisCode() {
        safeClick(DIAG_ADD_BTN);
        waitForSpinnersGone();
    }

    public void openIcdModal() {
        collapseSidebarIfExpanded();
        safeClick(DIAG_SEARCH_BTN);
        waitVisible(ICD_MODAL);
        waitForSpinnersGone();
    }

    public boolean isIcdModalOpen() {
        return isElementVisibleNow(ICD_MODAL);
    }

    public void closeIcdModal() {
        safeClick(ICD_MODAL_CLOSE);
        waitExplicit().until(d -> !isIcdModalOpen());
    }

    public void clickIcdAlphabetTag(String tagText) {
        By tag = By.xpath(ICD_MODAL_ROOT + "//span[contains(@class,'ant-tag-checkable') and normalize-space()='" + tagText + "']");
        WebElement el = waitVisible(tag);
        clickViaJs(el);
        waitForSpinnersGone();
    }

    public void searchIcdInModal(String searchByOption, String keyword) {
        if (searchByOption != null && !searchByOption.isEmpty()) {
            selectAntOption(ICD_MODAL_SEARCH_BY, null, searchByOption);
        }
        clearAndType(ICD_MODAL_INPUT, keyword);
        safeClick(ICD_MODAL_SEARCH_BTN);
        waitForSpinnersGone();
        waitShort(10).until(d ->
                !d.findElements(ICD_MODAL_LINKS).isEmpty()
                        || isElementVisibleNow(ICD_MODAL_EMPTY)
                        || isElementVisibleNow(ERROR_NOTICE));
    }

    public List<String> getVisibleIcdModalCodes() {
        List<String> codes = new ArrayList<>();
        for (WebElement link : driver.findElements(ICD_MODAL_LINKS)) {
            try {
                String txt = link.getText().trim();
                if (!txt.isEmpty()) {
                    codes.add(txt);
                }
            } catch (StaleElementReferenceException ignored) {
                // Skip
            }
        }
        return codes;
    }

    public String clickIcdCodeInModal(String exactOrPrefix) {
        WebElement target = waitExplicit().until(d -> {
            List<WebElement> links = d.findElements(ICD_MODAL_LINKS);
            for (WebElement l : links) {
                if (l.getText().trim().equalsIgnoreCase(exactOrPrefix.trim())) {
                    return l;
                }
            }
            for (WebElement l : links) {
                if (l.getText().trim().toLowerCase(Locale.ROOT)
                        .startsWith(exactOrPrefix.trim().toLowerCase(Locale.ROOT))) {
                    return l;
                }
            }
            return links.isEmpty() ? null : links.get(0);
        });
        String chosen = target.getText().trim();
        clickViaJs(target);
        waitExplicit().until(d -> !isIcdModalOpen());
        return chosen;
    }

    public String lookupAndAddDiagnosis(String codeQuery) {
        int before = getDiagnosisTableRowCount();
        openIcdModal();
        searchIcdInModal("Search by Code", codeQuery);
        String chosen = clickIcdCodeInModal(codeQuery);
        clickAddDiagnosisCode();
        waitShort(10).until(d -> getDiagnosisTableRowCount() > before || isErrorOrWarningToastVisible());
        return chosen;
    }

    public int getDiagnosisTableRowCount() {
        return driver.findElements(DIAG_TABLE_ROWS).size();
    }

    public List<String> getDiagnosisTableRowTexts() {
        List<String> texts = new ArrayList<>();
        for (WebElement row : driver.findElements(DIAG_TABLE_ROWS)) {
            try {
                if (row.isDisplayed()) {
                    texts.add(row.getText().trim());
                }
            } catch (StaleElementReferenceException ignored) {
                // Skip
            }
        }
        return texts;
    }

    public boolean removeFirstDiagnosisRow() {
        By removeBtn = By.xpath(
                "//table[.//th[contains(normalize-space(),'Diagnosis Code')]]//tbody//tr//button[contains(normalize-space(),'Remove')]");
        WebElement btn = findFirstVisible(removeBtn);
        if (btn == null) {
            return false;
        }
        int before = getDiagnosisTableRowCount();
        clickElementSafely(btn);
        // Handle optional Ant popconfirm if shown
        WebElement confirm = findFirstVisible(By.xpath(
                "//div[contains(@class,'ant-popover') and not(contains(@class,'ant-popover-hidden'))]//button[contains(@class,'ant-btn-primary')]"));
        if (confirm != null) {
            clickElementSafely(confirm);
        }
        waitForSpinnersGone();
        try {
            waitShort(8).until(d -> getDiagnosisTableRowCount() < before);
            return true;
        } catch (TimeoutException e) {
            return getDiagnosisTableRowCount() < before;
        }
    }

    // ==================== 8. Procedures (CPT) Modal Actions ====================

    public void openAddProcedureModal() {
        collapseSidebarIfExpanded();
        safeClick(ADD_PROC_OPEN_BTN);
        waitVisible(PROC_MODAL);
        waitVisible(PROC_CODE_INPUT);
    }

    public boolean isAddProcedureModalOpen() {
        return isElementVisibleNow(PROC_MODAL);
    }

    public String getProcFromDate() { return getInputValue(PROC_FROM_DATE); }
    public String getProcToDate() { return getInputValue(PROC_TO_DATE); }
    public String getProcCodeType() { return getSelectedText(PROC_CODE_TYPE_SELECTOR); }
    public String getProcCodeValue() { return getInputValue(PROC_CODE_INPUT); }
    public String getProcUnits() { return getSelectedText(PROC_UNITS_SELECTOR); }
    public List<String> getProcUnitsOptions() { return getAntDropdownOptions(PROC_UNITS_SELECTOR); }
    public String getProcCharges() { return getInputValue(PROC_CHARGES_INPUT); }
    public String getProcStatus() { return getSelectedText(PROC_STATUS_SELECTOR); }

    public void enterProcCode(String code) { clearAndType(PROC_CODE_INPUT, code); }
    public void selectProcUnits(String units) { selectAntOption(PROC_UNITS_SELECTOR, null, units); }
    public void enterProcCharges(String charges) { clearAndType(PROC_CHARGES_INPUT, charges); }
    public void selectProcStatus(String status) { selectAntOption(PROC_STATUS_SELECTOR, null, status); }

    public String lookupAndSelectFirstNonBlankCpt() {
        safeClick(PROC_CODE_SEARCH_BTN);
        waitVisible(CPT_MODAL);
        waitForSpinnersGone();
        if (findFirstNonBlankCptRow() == null) {
            safeClick(CPT_MODAL_SEARCH_BTN);
            waitForSpinnersGone();
        }
        WebElement row = waitExplicit().until(d -> findFirstNonBlankCptRow());
        List<WebElement> cells = row.findElements(By.tagName("td"));
        String code = cells.get(0).getText().trim();
        WebElement addBtn = row.findElement(By.xpath(".//button[contains(normalize-space(),'Add')]"));
        clickViaJs(addBtn);
        waitExplicit().until(d -> !isElementVisibleNow(CPT_MODAL));
        return code;
    }

    private WebElement findFirstNonBlankCptRow() {
        for (WebElement row : driver.findElements(CPT_MODAL_ROWS)) {
            try {
                List<WebElement> tds = row.findElements(By.tagName("td"));
                if (tds.size() >= 3 && !tds.get(0).getText().trim().isEmpty()) {
                    return row;
                }
            } catch (StaleElementReferenceException ignored) {
                // Skip
            }
        }
        return null;
    }

    public void clickAddProcedureSubmit() {
        safeClick(PROC_MODAL_SUBMIT_BTN);
        waitForSpinnersGone();
    }

    public void closeAddProcedureModalViaButton() {
        if (isElementVisibleNow(PROC_MODAL_CLOSE_BTN)) {
            safeClick(PROC_MODAL_CLOSE_BTN);
        } else {
            safeClick(PROC_MODAL_CLOSE_X);
        }
        waitExplicit().until(d -> !isAddProcedureModalOpen());
    }

    public void closeAddProcedureModalViaX() {
        safeClick(PROC_MODAL_CLOSE_X);
        waitExplicit().until(d -> !isAddProcedureModalOpen());
    }

    public int getProcedureTableRowCount() {
        return driver.findElements(PROC_TABLE_ROWS).size();
    }

    public List<String> getProcedureTableRowTexts() {
        List<String> rows = new ArrayList<>();
        for (WebElement row : driver.findElements(PROC_TABLE_ROWS)) {
            try {
                if (row.isDisplayed()) {
                    rows.add(row.getText().trim());
                }
            } catch (StaleElementReferenceException ignored) {
                // Skip
            }
        }
        return rows;
    }

    // ==================== 9. Attachments & Finalization ====================

    public void attachFile(Path filePath) {
        WebElement fileInput = waitExplicit().until(ExpectedConditions.presenceOfElementLocated(ATTACH_FILES_INPUT));
        fileInput.sendKeys(filePath.toAbsolutePath().toString());
        waitForSpinnersGone();
    }

    public boolean isAttachmentListed(String fileName) {
        return !driver.findElements(By.xpath(
                "//*[contains(@class,'ant-upload-list') or contains(@class,'ant-table')]//*[contains(normalize-space(),'" + fileName + "')]"))
                .isEmpty();
    }

    public void clickFinalizeForSubmission() {
        safeClick(FINALIZE_BTN);
        // Handle optional confirmation modal if rendered
        WebElement confirm = findFirstVisible(By.xpath(
                "//div[contains(@class,'ant-modal-confirm') or contains(@class,'ant-popover')]//button[contains(@class,'ant-btn-primary')]"));
        if (confirm != null) {
            clickElementSafely(confirm);
        }
        waitForSpinnersGone();
    }

    // ==================== 10. Feedback, Errors & Layout ====================

    public List<String> getVisibleFormValidationErrors() {
        List<String> errors = new ArrayList<>();
        for (WebElement el : driver.findElements(FORM_VALIDATION_ERRORS)) {
            try {
                if (el.isDisplayed()) {
                    String txt = el.getText().trim();
                    if (!txt.isEmpty() && !errors.contains(txt)) {
                        errors.add(txt);
                    }
                }
            } catch (StaleElementReferenceException ignored) {
                // Skip
            }
        }
        return errors;
    }

    public String getVisibleToastTextNow() {
        List<String> parts = new ArrayList<>();
        for (WebElement el : driver.findElements(TOAST_MESSAGES)) {
            try {
                if (el.isDisplayed()) {
                    String txt = el.getText().trim();
                    if (!txt.isEmpty() && !parts.contains(txt)) {
                        parts.add(txt);
                    }
                }
            } catch (StaleElementReferenceException ignored) {
                // Skip
            }
        }
        return String.join(" | ", parts);
    }

    public boolean waitForToastContaining(String expectedSubstring) {
        try {
            return Boolean.TRUE.equals(waitShort(10).until(d ->
                    getVisibleToastTextNow().toLowerCase(Locale.ROOT)
                            .contains(expectedSubstring.toLowerCase(Locale.ROOT))));
        } catch (TimeoutException e) {
            return false;
        }
    }

    public boolean isSuccessToastVisibleNow() {
        return isElementVisibleNow(SUCCESS_NOTICE);
    }

    public boolean isErrorToastVisibleNow() {
        return isElementVisibleNow(ERROR_NOTICE);
    }

    public boolean isErrorOrWarningToastVisible() {
        return isElementVisibleNow(ERROR_NOTICE) || isElementVisibleNow(WARNING_NOTICE);
    }

    public boolean isServerErrorText(String toast, List<String> inlineErrors) {
        StringBuilder sb = new StringBuilder();
        if (toast != null) {
            sb.append(toast).append(' ');
        }
        if (inlineErrors != null) {
            for (String e : inlineErrors) {
                sb.append(e).append(' ');
            }
        }
        String lower = sb.toString().toLowerCase(Locale.ROOT);
        for (String marker : Arrays.asList("500", "internal server error", "whitelabel",
                "an error occurred", "unexpected error", "network error")) {
            if (lower.contains(marker)) {
                return true;
            }
        }
        return false;
    }

    public boolean hasHorizontalOverflow() {
        Object res = ((JavascriptExecutor) driver).executeScript(
                "return document.documentElement.scrollWidth > (window.innerWidth + 8);");
        return Boolean.TRUE.equals(res);
    }
}
