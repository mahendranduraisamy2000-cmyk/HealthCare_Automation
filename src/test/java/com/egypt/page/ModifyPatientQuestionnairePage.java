package com.egypt.page;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.egypt.utills.BaseClass;
import com.egypt.utills.ConfigReader;

public class ModifyPatientQuestionnairePage extends BaseClass {

    // ==================== Search Questionnarie Locators ====================
    private static final By QNAME_SELECT_BOX = By.xpath(
            "//input[@id='qname']/ancestor::div[contains(@class,'ant-select')]");
    private static final By QNAME_SEARCH_INPUT = By.id("qname");
    private static final By SEARCH_BTN = By.xpath(
            "//button[.//span[normalize-space()='Search'] or normalize-space()='Search']");
    private static final By ACTIVE_DROPDOWN_OPTIONS = By.xpath(
            "//div[contains(@class,'ant-select-dropdown') and not(contains(@class,'ant-select-dropdown-hidden'))]//div[contains(@class,'ant-select-item-option')]");
    private static final By RESULT_ROWS = By.xpath(
            "//div[contains(@class,'ant-table')]//tbody//tr[not(contains(@class,'ant-table-placeholder')) and not(contains(@class,'ant-table-measure-row'))]");

    // ==================== Modify Questionnarie Locators ====================
    private static final By PAGE_HEADING = By.xpath(
            "//h2[contains(normalize-space(),'Modify Questionnarie') or contains(normalize-space(),'Modify Questionnaire')]");
    private static final By BREADCRUMB = By.cssSelector("nav.ant-breadcrumb");
    private static final By BACK_BTN = By
            .xpath("//button[contains(normalize-space(),'Back') and not(contains(normalize-space(),'Go Back'))]");
    private static final By QUESTION_TEXTAREA = By.id("question");
    private static final By ADD_EMR_SELECT_BOX = By.xpath(
            "//input[@id='addEmr']/ancestor::div[contains(@class,'ant-select')]");
    private static final By ADD_EMR_SELECTED_VALUE = By.xpath(
            "//input[@id='addEmr']/ancestor::div[contains(@class,'ant-select')]//span[contains(@class,'ant-select-selection-item')]");
    private static final By CHOICE_1_INPUT = By.id("choice1");
    private static final By CHOICE_2_INPUT = By.id("choice2");
    private static final By CHOICE_3_INPUT = By.id("choice3");
    private static final By CHOICE_4_INPUT = By.id("choice4");
    private static final By CHOICE_TEXT_INPUTS = By.cssSelector("form input[id^='choice']");
    private static final By SUBMIT_BTN = By
            .xpath("//form//button[@type='submit' or contains(normalize-space(),'Submit')]");
    private static final By CLEAR_BTN = By.xpath("//form//button[normalize-space()='Clear']");
    private static final By CANCEL_BTN = By.xpath("//form//button[normalize-space()='Cancel']");

    // ==================== Validation & Feedback Locators ====================
    private static final By INLINE_ERRORS = By.cssSelector(".ant-form-item-explain-error");
    private static final By TOAST_NOTICES = By.cssSelector(".ant-message-notice, .ant-notification-notice");

    private final List<String> lastSubmitMessages = new ArrayList<>();

    public ModifyPatientQuestionnairePage(WebDriver driver) {
        BaseClass.driver = driver;
        PageFactory.initElements(driver, this);
    }

    // ==================== Navigation ====================

    private void waitForLoginCompleted() {
        explicitWaitDriver(35).until(d -> {
            String url = d.getCurrentUrl().toLowerCase();
            boolean notOnLogin = !url.contains("login") && d.findElements(By.id("loginNm")).isEmpty();
            boolean hasNav = !d.findElements(By.xpath(
                    "//a[contains(normalize-space(),'Search patient')] | //span[contains(normalize-space(),'Search patient')] | //input[@id='qname']"))
                    .isEmpty();
            return notOnLogin && hasNav;
        });
    }

    public void openSearchQuestionnaireAndSearch(String questionnaireName) {
        waitForLoginCompleted();
        String url = ConfigReader.get("app.url").replaceAll("/+$", "") + "/templates/question/search";
        goToUrl(url);
        waitForPageReady();
        waitForAntSpinnersToDisappear();
        waitForVisibleLocator(QNAME_SELECT_BOX);

        // Select Questionnaire Name
        WebElement qBox = waitForVisibleLocator(QNAME_SELECT_BOX);
        scrollElementToCenter(qBox);
        openAntSelectDropdown(qBox);
        waitForSeconds();

        try {
            WebElement qInput = driver.findElement(QNAME_SEARCH_INPUT);
            qInput.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
            qInput.sendKeys(questionnaireName);
            waitForSeconds();
        } catch (Exception ignored) {
        }

        selectVisibleAntOption(qBox, questionnaireName, true);
        waitForSeconds();

        WebElement searchBtn = waitForClickableLocator(SEARCH_BTN);
        jsClick(searchBtn);
        waitForAntSpinnersToDisappear();
        waitForVisibleLocator(RESULT_ROWS);
    }

    public void openModifyQuestionnaireFromSearch(String questionnaireName, String qNo) {
        openSearchQuestionnaireAndSearch(questionnaireName);
        By qNoBtn = By.xpath("//div[contains(@class,'ant-table')]//tbody//button[normalize-space()='" + qNo
                + "'] | //div[contains(@class,'ant-table')]//tbody//a[normalize-space()='" + qNo + "']");
        WebElement link = waitForClickableLocator(qNoBtn);
        jsClick(link);
        waitForModifyPageLoaded();
    }

    public void openModifyDirectlyByQNo(String qNo, String questionnaireName) {
        String encodedName = questionnaireName.replace(" ", "%20");
        String url = ConfigReader.get("app.url").replaceAll("/+$", "")
                + "/questionnaire/modify/" + qNo + "?newqname=" + encodedName;
        goToUrl(url);
        waitForPageReady();
        waitForAntSpinnersToDisappear();
        waitForSeconds();
    }

    public void waitForModifyPageLoaded() {
        waitForPageReady();
        explicitWaitDriver(25).until(d -> d.getCurrentUrl().contains("/questionnaire/modify/")
                && !d.findElements(QUESTION_TEXTAREA).isEmpty()
                && !d.findElements(SUBMIT_BTN).isEmpty());
        waitForAntSpinnersToDisappear();
        waitForSeconds();
    }

    public boolean isModifyQuestionnairePageDisplayed() {
        try {
            waitForVisibleLocator(PAGE_HEADING);
            return displayedMethod(driver.findElement(PAGE_HEADING))
                    && getApplnUrl().contains("/questionnaire/modify/");
        } catch (Exception e) {
            return false;
        }
    }

    public String getBreadcrumbText() {
        WebElement bc = waitForVisibleLocator(BREADCRUMB);
        return elementGetText(bc).replaceAll("\\s+", " ").trim();
    }

    public String getHeadingText() {
        return elementGetText(waitForVisibleLocator(PAGE_HEADING)).trim();
    }

    public boolean isOnSearchQuestionnairePage() {
        try {
            explicitWaitDriver(15).until(ExpectedConditions.urlContains("/templates/question/search"));
            return getApplnUrl().contains("/templates/question/search");
        } catch (Exception e) {
            return getApplnUrl().contains("/templates/question/search");
        }
    }

    public boolean hasNavigatedAwayFromModifyPage() {
        try {
            explicitWaitDriver(15).until(d -> !d.getCurrentUrl().contains("/questionnaire/modify/"));
            return !getApplnUrl().contains("/questionnaire/modify/");
        } catch (Exception e) {
            return !getApplnUrl().contains("/questionnaire/modify/");
        }
    }

    public boolean isOnLoginPage() {
        try {
            explicitWaitDriver(10).until(d -> d.getCurrentUrl().toLowerCase().contains("login")
                    || !d.findElements(By.id("loginNm")).isEmpty());
            return getApplnUrl().toLowerCase().contains("login")
                    || !driver.findElements(By.id("loginNm")).isEmpty();
        } catch (Exception e) {
            return false;
        }
    }

    // ==================== Table Helpers (Search Questionnarie)
    // ====================

    public String getSearchTableRowTextByQNo(String questionnaireName, String qNo) {
        openSearchQuestionnaireAndSearch(questionnaireName);
        List<WebElement> rows = driver.findElements(RESULT_ROWS);
        for (WebElement r : rows) {
            try {
                String t = r.getText();
                if (t != null && t.contains(qNo))
                    return t;
            } catch (Exception ignored) {
            }
        }
        if (rows.isEmpty()) {
            return "";
        }
        try {
            return rows.get(0).getText();
        } catch (Exception e) {
            return "";
        }
    }

    public void clickChangeStatusForQNo(String qNo) {
        By changeBtn = By.xpath("//div[contains(@class,'ant-table')]//tbody//tr[.//*[normalize-space()='" + qNo
                + "']]//button[normalize-space()='Change']");
        WebElement btn = waitForClickableLocator(changeBtn);
        jsClick(btn);
        waitForAntSpinnersToDisappear();
        waitForSeconds();
    }

    // ==================== Field Readers & Writers ====================

    private void clearField(WebElement el) {
        scrollElementToCenter(el);
        try {
            el.click();
        } catch (Exception ignored) {
            jsClick(el);
        }
        el.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
    }

    private void clearAndType(By locator, String value) {
        WebElement el = waitForVisibleLocator(locator);
        clearField(el);
        if (value != null && !value.isEmpty()) {
            el.sendKeys(value);
        }
    }

    private String getValue(By locator) {
        List<WebElement> els = driver.findElements(locator);
        if (els.isEmpty())
            return "";
        String v = getDomProperty(els.get(0), "value");
        return v == null ? "" : v;
    }

    public String getQuestionText() {
        return getValue(QUESTION_TEXTAREA);
    }

    public String getChoice1() {
        return getValue(CHOICE_1_INPUT);
    }

    public String getChoice2() {
        return getValue(CHOICE_2_INPUT);
    }

    public String getChoice3() {
        return getValue(CHOICE_3_INPUT);
    }

    public String getChoice4() {
        return getValue(CHOICE_4_INPUT);
    }

    public void enterQuestion(String text) {
        clearAndType(QUESTION_TEXTAREA, text);
    }

    public void enterChoice1(String text) {
        clearAndType(CHOICE_1_INPUT, text);
    }

    public void enterChoice2(String text) {
        clearAndType(CHOICE_2_INPUT, text);
    }

    public void enterChoice3(String text) {
        clearAndType(CHOICE_3_INPUT, text);
    }

    public void enterChoice4(String text) {
        clearAndType(CHOICE_4_INPUT, text);
    }

    public int getVisibleChoiceInputCount() {
        return driver.findElements(CHOICE_TEXT_INPUTS).size();
    }

    // ==================== Add To EMR Dropdown ====================

    public String getAddToEmrValue() {
        List<WebElement> items = driver.findElements(ADD_EMR_SELECTED_VALUE);
        return items.isEmpty() ? "" : elementGetText(items.get(0)).trim();
    }

    public void selectAddToEmr(String yesOrNo) {
        By selector = By.xpath("//input[@id='addEmr']/ancestor::div[contains(@class,'ant-select')]//div[contains(@class,'ant-select-selector')]");
        WebElement box = waitForVisibleLocator(selector);
        scrollElementToCenter(box);
        openAntSelectDropdown(box);
        selectVisibleAntOption(box, yesOrNo, false);
        waitForSeconds();
    }

    private void openAntSelectDropdown(WebElement containerOrSelector) {
        JavascriptExecutor jse = (JavascriptExecutor) driver;
        jse.executeScript(
                "var s = arguments[0].querySelector('.ant-select-selector') || arguments[0];"
                        + "s.dispatchEvent(new MouseEvent('mousedown', {bubbles:true, cancelable:true, view:window}));"
                        + "s.dispatchEvent(new MouseEvent('mouseup', {bubbles:true, cancelable:true, view:window}));"
                        + "s.click();",
                containerOrSelector);
    }

    private void selectVisibleAntOption(WebElement reopenTarget, String optionText, boolean fallbackToFirst) {
        String target = optionText == null ? "" : optionText.trim();
        JavascriptExecutor jse = (JavascriptExecutor) driver;

        // Wait until an active Ant dropdown renders options, re-opening the selector if needed
        final int[] ticks = {0};
        explicitWaitDriver(20).until(d -> {
            Object count = ((JavascriptExecutor) d).executeScript(
                    "var dds = Array.from(document.querySelectorAll('.ant-select-dropdown'))"
                            + ".filter(function(el){ return !el.classList.contains('ant-select-dropdown-hidden') && el.offsetParent !== null; });"
                            + "if (!dds.length) return 0;"
                            + "return dds[dds.length - 1].querySelectorAll('.ant-select-item-option').length;");
            if (count instanceof Number && ((Number) count).intValue() > 0) {
                return true;
            }
            ticks[0]++;
            if (reopenTarget != null && ticks[0] % 4 == 0) {
                try {
                    openAntSelectDropdown(reopenTarget);
                } catch (Exception ignored) {
                }
            }
            return false;
        });

        for (int attempt = 0; attempt < 40; attempt++) {
            Boolean clicked = (Boolean) jse.executeScript(
                    "var target = arguments[0].toLowerCase();"
                            + "var dds = Array.from(document.querySelectorAll('.ant-select-dropdown'))"
                            + ".filter(function(el){ return !el.classList.contains('ant-select-dropdown-hidden') && el.offsetParent !== null; });"
                            + "if (!dds.length) return false;"
                            + "var opts = Array.from(dds[dds.length - 1].querySelectorAll('.ant-select-item-option'));"
                            + "var exact = opts.find(function(o){ var t = (o.innerText || o.textContent || o.getAttribute('title') || '').trim().toLowerCase(); return t === target; });"
                            + "var match = exact || opts.find(function(o){ var t = (o.innerText || o.textContent || o.getAttribute('title') || '').trim().toLowerCase(); return target.length > 0 && t.indexOf(target) !== -1; });"
                            + "if (match) { match.click(); return true; }"
                            + "return false;",
                    target);
            if (Boolean.TRUE.equals(clicked)) {
                return;
            }
            Boolean scrolled = (Boolean) jse.executeScript(
                    "var dds = Array.from(document.querySelectorAll('.ant-select-dropdown'))"
                            + ".filter(function(el){ return !el.classList.contains('ant-select-dropdown-hidden') && el.offsetParent !== null; });"
                            + "if (!dds.length) return false;"
                            + "var holder = dds[dds.length - 1].querySelector('.rc-virtual-list-holder');"
                            + "if (!holder) return false;"
                            + "var prev = holder.scrollTop;"
                            + "holder.scrollTop = prev + 160;"
                            + "holder.dispatchEvent(new Event('scroll', {bubbles:true}));"
                            + "return holder.scrollTop > prev;");
            if (!Boolean.TRUE.equals(scrolled)) {
                break;
            }
            try {
                Thread.sleep(100);
            } catch (InterruptedException ie) {
                Thread.currentThread().interrupt();
                break;
            }
        }

        if (fallbackToFirst) {
            jse.executeScript(
                    "var dds = Array.from(document.querySelectorAll('.ant-select-dropdown'))"
                            + ".filter(function(el){ return !el.classList.contains('ant-select-dropdown-hidden') && el.offsetParent !== null; });"
                            + "if (!dds.length) return;"
                            + "var first = dds[dds.length - 1].querySelector('.ant-select-item-option');"
                            + "if (first) first.click();");
        }
    }

    // ==================== Question Type Radios ====================

    public void selectQuestionType(String label) {
        By rad = By.xpath(
                "//form//label[contains(@class,'ant-radio-wrapper') and contains(normalize-space(),'" + label + "')]");
        WebElement el = waitForVisibleLocator(rad);
        scrollElementToCenter(el);
        jsClick(el);
        waitForSeconds();
    }

    public String getSelectedQuestionTypeValue() {
        for (WebElement r : driver.findElements(By.cssSelector("input[type='radio'][name='qtype']"))) {
            if (selectedMethod(r)) {
                return r.getAttribute("value");
            }
        }
        return "";
    }

    public String getSelectedQuestionTypeLabel() {
        String val = getSelectedQuestionTypeValue();
        if ("DESC".equalsIgnoreCase(val))
            return "Descriptive";
        if ("MULTI".equalsIgnoreCase(val))
            return "Multiple";
        if ("OPT".equalsIgnoreCase(val))
            return "Optional";
        return val;
    }

    // ==================== Action Buttons & Feedback ====================

    public void clickSubmit() {
        lastSubmitMessages.clear();
        WebElement btn = waitForVisibleLocator(SUBMIT_BTN);
        scrollElementToCenter(btn);
        jsClick(btn);
        // Poll quickly (150ms) so short-lived Ant Design toast notifications are captured before auto-dismiss
        try {
            WebDriverWait fastWait = new WebDriverWait(driver, Duration.ofSeconds(4), Duration.ofMillis(150));
            fastWait.until(d -> {
                if (d.getCurrentUrl().contains("/templates/question/search")) return true;
                List<String> now = collectCurrentMessages();
                if (!now.isEmpty()) {
                    lastSubmitMessages.addAll(now);
                    return true;
                }
                return false;
            });
        } catch (Exception ignored) {
        }
    }

    private List<String> collectCurrentMessages() {
        List<String> msgs = new ArrayList<>();
        for (WebElement el : driver.findElements(INLINE_ERRORS)) {
            try {
                if (el.isDisplayed()) {
                    String t = el.getText().trim();
                    if (!t.isEmpty()) msgs.add(t);
                }
            } catch (Exception ignored) {
            }
        }
        for (WebElement el : driver.findElements(TOAST_NOTICES)) {
            try {
                String t = el.getText().trim();
                if (!t.isEmpty()) msgs.add(t);
            } catch (Exception ignored) {
            }
        }
        return msgs;
    }

    public void clickSubmitRapidly(int times) {
        WebElement btn = waitForVisibleLocator(SUBMIT_BTN);
        scrollElementToCenter(btn);
        for (int i = 0; i < times; i++) {
            try {
                jsClick(btn);
            } catch (Exception ignored) {
                break;
            }
        }
        waitForSeconds();
    }

    public void clickClear() {
        WebElement btn = waitForVisibleLocator(CLEAR_BTN);
        scrollElementToCenter(btn);
        jsClick(btn);
        waitForSeconds();
    }

    public void clickCancel() {
        WebElement btn = waitForVisibleLocator(CANCEL_BTN);
        scrollElementToCenter(btn);
        jsClick(btn);
        waitForPageReady();
    }

    public void clickBack() {
        WebElement btn = waitForVisibleLocator(BACK_BTN);
        scrollElementToCenter(btn);
        jsClick(btn);
        waitForPageReady();
    }

    public boolean waitForUpdateSuccess() {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(15)).until(d -> {
                if (d.getCurrentUrl().contains("/templates/question/search"))
                    return true;
                for (WebElement n : d.findElements(TOAST_NOTICES)) {
                    String txt = n.getText().toLowerCase();
                    if (txt.contains("success") || txt.contains("updated"))
                        return true;
                }
                return false;
            });
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public List<String> getAllValidationAndToastMessages() {
        List<String> msgs = new ArrayList<>(lastSubmitMessages);
        for (String m : collectCurrentMessages()) {
            if (!msgs.contains(m)) msgs.add(m);
        }
        return msgs;
    }

    public void clearSessionAndNavigateDirectly(String qNo, String questionnaireName) {
        driver.manage().deleteAllCookies();
        ((JavascriptExecutor) driver).executeScript(
                "window.localStorage.clear(); window.sessionStorage.clear();");
        openModifyDirectlyByQNo(qNo, questionnaireName);
    }

    public boolean isAlertPresent() {
        try {
            driver.switchTo().alert();
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
