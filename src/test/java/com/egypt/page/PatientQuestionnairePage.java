package com.egypt.page;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashSet;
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

public class PatientQuestionnairePage extends BaseClass {

    // ---------- Sidebar & Header ----------
    private static final String PATIENT_DETAILS_MENU = "//span[@class='sidebar-label' and normalize-space()='Patient Details']";
    private static final String QUESTIONNAIRE_SUBMENU = "//a[contains(@class,'submenu-item') and normalize-space()='Patient Questionnaire']";
    private static final String PAGE_HEADING = "//h2[normalize-space()='Create Questionnaire']";
    private static final String BREADCRUMB = "//nav[contains(@class,'ant-breadcrumb')] | //div[contains(@class,'ant-breadcrumb')]";
    private static final String BREADCRUMB_QUESTIONNAIRES = "//*[contains(@class,'ant-breadcrumb')]//a[normalize-space()='Questionnaires']";

    // ---------- Create Questionnaire Form Controls ----------
    private static final String PHYSICIAN_SELECT = "//input[@id='doid']/ancestor::div[contains(@class,'ant-select')]";
    private static final String QNAME_INPUT = "//input[@id='qname']";
    private static final String QNAME_LABEL = "//label[@for='qname']";
    private static final String ADD_CHART_SELECT = "//input[@id='addChart']/ancestor::div[contains(@class,'ant-select')]";
    private static final String ADD_EMR_SELECT = "//input[@id='addEmr']/ancestor::div[contains(@class,'ant-select')]";
    private static final String QUESTION_TEXTAREA = "//textarea[@id='question']";
    private static final String FILE_INPUT = "//input[@type='file']";
    private static final String CHOICE_1 = "//input[@id='choice1']";
    private static final String CHOICE_2 = "//input[@id='choice2']";
    private static final String CHOICE_3 = "//input[@id='choice3']";
    private static final String CHOICE_4 = "//input[@id='choice4']";

    // ---------- Buttons ----------
    private static final String BACK_BTN = "//button[contains(.,'Back') and not(contains(.,'Go Back'))]";
    private static final String ATTACH_BTN = "//button[contains(.,'Attach')]";
    private static final String SUBMIT_BTN = "//button[contains(.,'Submit')]";
    private static final String CLEAR_BTN = "//button[contains(.,'Clear')]";
    private static final String CANCEL_BTN = "//button[contains(.,'Cancel')]";
    private static final String MODIFY_BTN = "//button[contains(.,'Modify')]";

    // ---------- Review & Search Page ----------
    private static final String REVIEW_BANNER = "//*[contains(text(),'Review questionnaire details before saving')]";
    private static final String SEARCH_BTN = "//button[contains(.,'Search')]";
    private static final String SEARCH_QNAME_SELECT = "//input[@id='qname']/ancestor::div[contains(@class,'ant-select')]";

    // ---------- Common AntD Locators ----------
    private static final String TOAST_NOTICES = "//div[contains(@class,'ant-message-notice')]";
    private static final String VISIBLE_DROPDOWN_OPTIONS = "(//div[contains(@class,'ant-select-dropdown') and not(contains(@class,'ant-select-dropdown-hidden'))])[last()]//div[contains(@class,'ant-select-item-option')]";
    private static final String VISIBLE_DROPDOWN_OPTION_EXACT = "(//div[contains(@class,'ant-select-dropdown') and not(contains(@class,'ant-select-dropdown-hidden'))])[last()]//div[contains(@class,'ant-select-item-option') and normalize-space()='%s']";

    private WebDriver driver;

    public PatientQuestionnairePage(WebDriver driver) {
        if (driver == null) {
            throw new IllegalArgumentException("WebDriver is NULL. Initialize driver before creating PatientQuestionnairePage.");
        }
        this.driver = driver;
        PageFactory.initElements(driver, this);
    }

    @FindBy(xpath = PATIENT_DETAILS_MENU) private WebElement patientDetailsMenu;
    @FindBy(xpath = QUESTIONNAIRE_SUBMENU) private WebElement questionnaireSubmenu;
    @FindBy(xpath = PAGE_HEADING) private WebElement pageHeading;
    @FindBy(xpath = BREADCRUMB) private WebElement breadcrumb;
    @FindBy(xpath = BREADCRUMB_QUESTIONNAIRES) private WebElement breadcrumbQuestionnaires;
    @FindBy(xpath = PHYSICIAN_SELECT) private WebElement physicianSelect;
    @FindBy(xpath = QNAME_INPUT) private WebElement qnameInput;
    @FindBy(xpath = QNAME_LABEL) private WebElement qnameLabel;
    @FindBy(xpath = ADD_CHART_SELECT) private WebElement addChartSelect;
    @FindBy(xpath = ADD_EMR_SELECT) private WebElement addEmrSelect;
    @FindBy(xpath = QUESTION_TEXTAREA) private WebElement questionTextarea;
    @FindBy(xpath = FILE_INPUT) private WebElement fileInput;
    @FindBy(xpath = CHOICE_1) private WebElement choice1;
    @FindBy(xpath = CHOICE_2) private WebElement choice2;
    @FindBy(xpath = CHOICE_3) private WebElement choice3;
    @FindBy(xpath = CHOICE_4) private WebElement choice4;
    @FindBy(xpath = BACK_BTN) private WebElement backBtn;
    @FindBy(xpath = ATTACH_BTN) private WebElement attachBtn;
    @FindBy(xpath = SUBMIT_BTN) private WebElement submitBtn;
    @FindBy(xpath = CLEAR_BTN) private WebElement clearBtn;
    @FindBy(xpath = CANCEL_BTN) private WebElement cancelBtn;

    // ---------- Helpers ----------
    private void scrollAndClick(WebElement element) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center', inline:'nearest'});", element);
        try {
            new WebDriverWait(driver, Duration.ofSeconds(10)).until(ExpectedConditions.elementToBeClickable(element)).click();
        } catch (ElementClickInterceptedException e) {
            jsClick(element);
        }
    }

    private void clearAndType(WebElement el, String text) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        wait.until(ExpectedConditions.visibilityOf(el));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center', inline:'nearest'});", el);
        el.click();
        el.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        if (text != null && !text.isEmpty()) {
            el.sendKeys(text);
        }
    }

    private void openAntSelect(WebElement container) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center', inline:'nearest'});", container);
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.until(ExpectedConditions.visibilityOf(container));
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

    private WebElement getSelectContainerById(String fieldId) {
        return driver.findElement(By.xpath("//input[@id='" + fieldId + "']/ancestor::div[contains(@class,'ant-select')]"));
    }

    // ---------- Navigation ----------
    public void navigateToPatientQuestionnaire() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(25));
        wait.until(ExpectedConditions.visibilityOf(patientDetailsMenu));
        scrollAndClick(patientDetailsMenu);
        wait.until(ExpectedConditions.visibilityOf(questionnaireSubmenu));
        scrollAndClick(questionnaireSubmenu);
        wait.until(ExpectedConditions.urlContains("/templates/questionnaire/create"));
        wait.until(ExpectedConditions.visibilityOf(questionTextarea));
    }

    public void openQuestionnaireDirectlyWithoutSession() {
        driver.manage().deleteAllCookies();
        ((JavascriptExecutor) driver).executeScript("window.localStorage.clear(); window.sessionStorage.clear();");
        String baseUrl = ConfigReader.get("app.url").replaceAll("/+$", "");
        driver.get(baseUrl + "/templates/questionnaire/create");
        new WebDriverWait(driver, Duration.ofSeconds(15))
            .until(ExpectedConditions.urlContains("/login"));
    }

    public void clearSessionStorageAndCookies() {
        driver.manage().deleteAllCookies();
        ((JavascriptExecutor) driver).executeScript("window.localStorage.clear(); window.sessionStorage.clear();");
    }

    public boolean isCreateQuestionnairePageDisplayed() {
        return displayedMethod(pageHeading)
            && displayedMethod(physicianSelect)
            && displayedMethod(qnameInput)
            && displayedMethod(addChartSelect)
            && displayedMethod(addEmrSelect)
            && displayedMethod(questionTextarea)
            && displayedMethod(submitBtn)
            && displayedMethod(clearBtn)
            && displayedMethod(cancelBtn);
    }

    public String getBreadcrumbText() {
        webdriverWait(15, breadcrumb);
        return elementGetText(breadcrumb).replace("\n", " ").replaceAll("\\s+", " ").trim();
    }

    public void clickBreadcrumbQuestionnaires() {
        scrollAndClick(breadcrumbQuestionnaires);
        new WebDriverWait(driver, Duration.ofSeconds(15))
            .until(ExpectedConditions.urlContains("/templates/question/search"));
    }

    public void clickBackButton() {
        scrollAndClick(backBtn);
    }

    public void clickCancelButton() {
        scrollAndClick(cancelBtn);
    }

    public void clickClearButton() {
        scrollAndClick(clearBtn);
    }

    public void clickSubmitButton() {
        scrollAndClick(submitBtn);
    }

    public void clickModifyOnReviewScreen() {
        WebElement modify = new WebDriverWait(driver, Duration.ofSeconds(15))
            .until(ExpectedConditions.elementToBeClickable(By.xpath(MODIFY_BTN)));
        scrollAndClick(modify);
        new WebDriverWait(driver, Duration.ofSeconds(15))
            .until(ExpectedConditions.visibilityOfElementLocated(By.id("question")));
    }

    public boolean isReviewScreenDisplayed() {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.visibilityOfElementLocated(By.xpath(REVIEW_BANNER)));
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public String submitAndConfirmSave() {
        clickSubmitButton();
        new WebDriverWait(driver, Duration.ofSeconds(15))
            .until(ExpectedConditions.visibilityOfElementLocated(By.xpath(REVIEW_BANNER)));
        WebElement confirmSubmit = new WebDriverWait(driver, Duration.ofSeconds(15))
            .until(ExpectedConditions.elementToBeClickable(By.xpath(SUBMIT_BTN)));
        scrollAndClick(confirmSubmit);
        return waitForNonLoginToast(15);
    }

    // ---------- Dropdowns ----------
    public String getSelectedDropdownValue(String fieldId) {
        return getSelectText(getSelectContainerById(fieldId));
    }

    public List<String> openDropdownAndGetOptions(String fieldId) {
        WebElement container = getSelectContainerById(fieldId);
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
        WebElement container = getSelectContainerById(fieldId);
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

    public String selectFirstSpecificPhysician() {
        List<String> opts = openDropdownAndGetOptions("doid");
        for (String opt : opts) {
            if (!"All".equalsIgnoreCase(opt) && !"All Physicians".equalsIgnoreCase(opt)) {
                selectDropdownOption("doid", opt);
                return opt;
            }
        }
        throw new IllegalStateException("No specific physician found in Physician dropdown. Options: " + opts);
    }

    // ---------- Fields & Choices ----------
    public void enterQuestionnaireName(String name) {
        clearAndType(qnameInput, name);
    }

    public String getQuestionnaireName() {
        String val = qnameInput.getDomProperty("value");
        return val == null ? "" : val;
    }

    public void enterQuestion(String text) {
        clearAndType(questionTextarea, text);
    }

    public String getQuestionText() {
        String val = questionTextarea.getDomProperty("value");
        return val == null ? "" : val;
    }

    public void enterChoice(int index, String value) {
        WebElement el = getChoiceElement(index);
        clearAndType(el, value);
    }

    public String getChoiceValue(int index) {
        List<WebElement> els = driver.findElements(By.id("choice" + index));
        if (els.isEmpty()) {
            return "";
        }
        String val = els.get(0).getDomProperty("value");
        return val == null ? "" : val;
    }

    public boolean isChoiceDisabled(int index) {
        List<WebElement> els = driver.findElements(By.id("choice" + index));
        if (els.isEmpty() || !displayedMethod(els.get(0))) {
            return true;
        }
        return "true".equalsIgnoreCase(els.get(0).getDomProperty("disabled"));
    }

    public boolean areAllChoicesDisabled() {
        return isChoiceDisabled(1) && isChoiceDisabled(2) && isChoiceDisabled(3) && isChoiceDisabled(4);
    }

    public boolean areAllChoicesEnabled() {
        return !isChoiceDisabled(1) && !isChoiceDisabled(2) && !isChoiceDisabled(3) && !isChoiceDisabled(4);
    }

    public int getFieldMaxLength(String fieldId) {
        String ml = driver.findElement(By.id(fieldId)).getDomAttribute("maxlength");
        if (ml == null || ml.trim().isEmpty()) {
            return -1;
        }
        return Integer.parseInt(ml.trim());
    }

    private WebElement getChoiceElement(int index) {
        switch (index) {
            case 1: return choice1;
            case 2: return choice2;
            case 3: return choice3;
            case 4: return choice4;
            default: throw new IllegalArgumentException("Invalid choice index: " + index);
        }
    }

    // ---------- Question Type Radios ----------
    public void selectQuestionType(String labelText) {
        WebElement radio = new WebDriverWait(driver, Duration.ofSeconds(10))
            .until(ExpectedConditions.elementToBeClickable(
                By.xpath("//label[contains(@class,'ant-radio-wrapper')][normalize-space()='" + labelText + "']")
            ));
        scrollAndClick(radio);
    }

    public String getSelectedQuestionType() {
        List<WebElement> checked = driver.findElements(
            By.xpath("//label[contains(@class,'ant-radio-wrapper-checked')]")
        );
        return checked.isEmpty() ? "" : checked.get(0).getText().trim();
    }

    public int getCheckedQuestionTypeCount() {
        return driver.findElements(By.cssSelector("input[name='qtype'][type='radio']:checked")).size();
    }

    public boolean isQuestionTypeDisplayed(String labelText) {
        List<WebElement> els = driver.findElements(
            By.xpath("//label[contains(@class,'ant-radio-wrapper')][normalize-space()='" + labelText + "']")
        );
        return !els.isEmpty() && displayedMethod(els.get(0));
    }

    public boolean isAttachButtonDisabled() {
        List<WebElement> btns = driver.findElements(By.xpath(ATTACH_BTN));
        if (btns.isEmpty() || !displayedMethod(btns.get(0))) {
            return true;
        }
        return "true".equalsIgnoreCase(btns.get(0).getDomProperty("disabled"));
    }

    // ---------- File Attachments ----------
    public Path createTempTestFile(String fileName, byte[] content) throws IOException {
        Path dir = Files.createTempDirectory("pq_upload_");
        Path file = dir.resolve(fileName);
        Files.write(file, content);
        file.toFile().deleteOnExit();
        dir.toFile().deleteOnExit();
        return file;
    }

    public void attachFile(Path filePath) {
        fileInput.sendKeys(filePath.toAbsolutePath().toString());
    }

    public boolean isAttachedFileNameVisible(String fileName) {
        return driver.getPageSource().contains(fileName);
    }

    // ---------- Search / List Page ----------
    public boolean isSearchQuestionnairePageDisplayed() {
        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
            wait.until(ExpectedConditions.urlContains("/templates/question/search"));
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(SEARCH_BTN)));
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public String getSearchPageHeading() {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.visibilityOfElementLocated(By.xpath(SEARCH_BTN)));
        } catch (Exception ignored) {
        }
        List<WebElement> hs = driver.findElements(By.xpath("//h2"));
        return hs.isEmpty() ? "" : hs.get(0).getText().trim();
    }

    public String getQuestionnaireNameLabelText() {
        return elementGetText(qnameLabel).trim();
    }

    public boolean hasDuplicatePhysicianOptions() {
        List<String> opts = openDropdownAndGetOptions("doid");
        Set<String> seen = new HashSet<>();
        for (String o : opts) {
            if (!seen.add(o)) {
                return true;
            }
        }
        return false;
    }

    public boolean searchQuestionnaireByName(String questionnaireName) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        wait.until(ExpectedConditions.urlContains("/templates/question/search"));
        WebElement qSelect = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(SEARCH_QNAME_SELECT)));
        openAntSelect(qSelect);
        WebElement inp = driver.findElement(By.id("qname"));
        inp.sendKeys(questionnaireName);
        waitForSeconds();
        List<WebElement> matching = driver.findElements(
            By.xpath(String.format(VISIBLE_DROPDOWN_OPTION_EXACT, questionnaireName))
        );
        if (matching.isEmpty()) {
            driver.findElement(By.tagName("body")).sendKeys(Keys.ESCAPE);
            return false;
        }
        try {
            matching.get(0).click();
        } catch (ElementClickInterceptedException e) {
            jsClick(matching.get(0));
        }
        WebElement sBtn = wait.until(ExpectedConditions.elementToBeClickable(By.xpath(SEARCH_BTN)));
        scrollAndClick(sBtn);
        waitForSeconds();
        List<WebElement> rows = driver.findElements(By.xpath("//table//tbody//tr[not(contains(@class,'ant-table-placeholder'))]"));
        return !rows.isEmpty();
    }

    // ---------- Toasts & Errors ----------
    public String waitForNonLoginToast(int timeoutSec) {
        try {
            return new WebDriverWait(driver, Duration.ofSeconds(timeoutSec)).until(d -> {
                Object res = ((JavascriptExecutor) d).executeScript(
                    "var list = Array.from(document.querySelectorAll('.ant-message-notice,.ant-notification-notice,.ant-alert'))" +
                    ".map(function(e){ return e.innerText.trim(); })" +
                    ".filter(function(t){ return t && t.indexOf('Welcome back') === -1; });" +
                    "return list.length ? list[list.length - 1] : '';"
                );
                String text = res == null ? "" : String.valueOf(res).trim();
                return text.isEmpty() ? null : text;
            });
        } catch (Exception e) {
            return "";
        }
    }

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

    // ---------- Usability & Responsive ----------
    public boolean canNavigateControlsWithTabKey() {
        qnameInput.click();
        qnameInput.sendKeys(Keys.TAB);
        WebElement active1 = driver.switchTo().activeElement();
        active1.sendKeys(Keys.TAB);
        WebElement active2 = driver.switchTo().activeElement();
        return active1 != null && active2 != null && !active1.equals(qnameInput);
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
