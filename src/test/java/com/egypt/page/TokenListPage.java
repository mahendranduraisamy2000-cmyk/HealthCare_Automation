package com.egypt.page;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.egypt.utills.BaseClass;
import com.egypt.utills.ConfigReader;

/**
 * Page Object for Patient Details -> Token List (/appointment/token-list)
 * and the interlinked Select Patient flow (/patient/search?source=Token).
 * Uses strict WebDriverWait + ExpectedConditions (zero Thread.sleep) and prioritizes By.id / CSS selectors.
 */
public class TokenListPage extends BaseClass {

    public static final String TOKEN_LIST_PATH = "/appointment/token-list";
    public static final String PATIENT_SELECT_PATH = "/patient/search?source=Token";
    private static final Pattern TOKEN_NO_PATTERN = Pattern.compile("Token\\s*No\\s*:\\s*(\\d+)", Pattern.CASE_INSENSITIVE);

    // ---------- Navigation ----------
    private static final By PATIENT_DETAILS_MENU = By.xpath("//span[contains(@class,'sidebar-label') and normalize-space()='Patient Details']");
    private static final By TOKEN_LIST_MENU = By.cssSelector("a.submenu-item[href*='/appointment/token-list']");

    // ---------- Token List Filters & Actions (By.id / CSS) ----------
    private static final By PAGE_HEADING = By.xpath("//h2[normalize-space()='Token List']");
    private static final By LOCATION_INPUT = By.id("oid");
    private static final By PHYSICIAN_INPUT = By.id("doid");
    private static final By TOKEN_DATE_INPUT = By.id("tokenDate");
    private static final By GO_BACK_BTN = By.xpath("//button[@type='button' and normalize-space()='Go Back']");
    private static final By CLEAR_BTN = By.xpath("//button[@type='button' and normalize-space()='Clear']");
    private static final By SEARCH_BTN = By.cssSelector("button[type='submit']");
    private static final By NEW_TOKEN_BTN = By.xpath("//button[@type='button' and normalize-space()='New Token']");

    // ---------- Token List Table & Feedback ----------
    private static final By TABLE_HEADERS = By.cssSelector("table thead th");
    private static final By TABLE_ROWS = By.cssSelector("tr.ant-table-row");
    private static final By LOADING_SPINNER = By.cssSelector(".ant-spin-spinning");
    private static final By TOAST_OR_ALERT = By.cssSelector(".ant-message-notice-content, .ant-notification-notice, .ant-alert");
    private static final By VISIBLE_SELECT_OPTIONS = By.cssSelector(".ant-select-dropdown:not(.ant-select-dropdown-hidden) .ant-select-item-option");

    // ---------- Select Patient (/patient/search?source=Token) ----------
    private static final By PATIENT_ID_INPUT = By.id("pid");
    private static final By SELECT_PATIENT_HEADING = By.xpath("//h2[normalize-space()='Select Patient'] | //h3[normalize-space()='Select Patient']");
    private static final By FIRST_PATIENT_SELECT_BTN = By.xpath("(//tr[contains(@class,'ant-table-row')]//*[self::button or self::a][normalize-space()='Select'])[1]");

    private final WebDriver driver;
    private final WebDriverWait wait;

    public TokenListPage(WebDriver driver) {
        if (driver == null) {
            throw new IllegalArgumentException("WebDriver is NULL. Initialize driver before creating TokenListPage.");
        }
        this.driver = driver;
        int timeout = Math.max(15, ConfigReader.getInt("wait.explicit"));
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(timeout));
    }

    // ==================== Internal Wait & Interaction Helpers ====================

    private void scrollCenter(WebElement element) {
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({behavior:'instant', block:'center', inline:'nearest'});", element);
    }

    private void safeClick(By locator) {
        WebElement el = wait.until(ExpectedConditions.elementToBeClickable(locator));
        scrollCenter(el);
        try {
            el.click();
        } catch (Exception e) {
            jsClick(el);
        }
    }

    private void waitForSpinnerToFinish() {
        try {
            wait.until(ExpectedConditions.invisibilityOfElementLocated(LOADING_SPINNER));
        } catch (Exception ignored) {
            // Spinner may not appear for fast responses
        }
    }

    private WebElement selectSelectorFor(By inputLocator) {
        WebElement input = wait.until(ExpectedConditions.presenceOfElementLocated(inputLocator));
        return input.findElement(By.xpath("./ancestor::div[contains(@class,'ant-select-selector')][1]"));
    }

    private void openAntSelect(By inputLocator) {
        WebElement selector = selectSelectorFor(inputLocator);
        scrollCenter(selector);
        new Actions(driver).moveToElement(selector).click().perform();
        wait.until(d -> !d.findElements(By.cssSelector(".ant-select-dropdown:not(.ant-select-dropdown-hidden)")).isEmpty());
    }

    private void selectAntOption(By inputLocator, String optionText) {
        if (optionText.equalsIgnoreCase(getAntSelectedText(inputLocator))) {
            return;
        }
        openAntSelect(inputLocator);
        By exactOpt = By.xpath(
                "//div[contains(@class,'ant-select-dropdown') and not(contains(@class,'ant-select-dropdown-hidden'))]"
                        + "//div[contains(@class,'ant-select-item-option') and (normalize-space(@title)='" + optionText
                        + "' or normalize-space()='" + optionText + "')]");
        if (driver.findElements(exactOpt).isEmpty()) {
            WebElement input = driver.findElement(inputLocator);
            input.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
            input.sendKeys(optionText);
            wait.until(d -> !d.findElements(exactOpt).isEmpty() || !d.findElements(VISIBLE_SELECT_OPTIONS).isEmpty());
        }
        By clickTarget = driver.findElements(exactOpt).isEmpty() ? VISIBLE_SELECT_OPTIONS : exactOpt;
        for (int attempt = 0; attempt < 3; attempt++) {
            try {
                WebElement target = wait.until(ExpectedConditions.elementToBeClickable(clickTarget));
                try {
                    target.click();
                } catch (org.openqa.selenium.ElementClickInterceptedException e) {
                    jsClick(wait.until(ExpectedConditions.presenceOfElementLocated(clickTarget)));
                }
                break;
            } catch (org.openqa.selenium.StaleElementReferenceException ignored) {
                // Ant Design virtualized dropdown re-rendered; re-locate on next attempt
            }
        }
        wait.until(ExpectedConditions.invisibilityOfElementLocated(
                By.cssSelector(".ant-select-dropdown:not(.ant-select-dropdown-hidden)")));
    }

    private String getAntSelectedText(By inputLocator) {
        WebElement selector = selectSelectorFor(inputLocator);
        List<WebElement> selected = selector.findElements(By.cssSelector(".ant-select-selection-item"));
        if (!selected.isEmpty()) {
            return selected.get(0).getText().trim();
        }
        List<WebElement> placeholder = selector.findElements(By.cssSelector(".ant-select-selection-placeholder"));
        return placeholder.isEmpty() ? "" : placeholder.get(0).getText().trim();
    }

    // ==================== Navigation ====================

    public void navigateToTokenListViaMenu(String baseUrl) {
        List<WebElement> menuItems = driver.findElements(TOKEN_LIST_MENU);
        boolean menuVisible = !menuItems.isEmpty() && menuItems.get(0).isDisplayed();
        if (!menuVisible) {
            safeClick(PATIENT_DETAILS_MENU);
            wait.until(ExpectedConditions.visibilityOfElementLocated(TOKEN_LIST_MENU));
        }
        safeClick(TOKEN_LIST_MENU);
        waitForTokenListLoaded();
    }

    public void openTokenListDirectly(String baseUrl) {
        goToUrl(baseUrl.replaceAll("/$", "") + TOKEN_LIST_PATH);
    }

    public void waitForTokenListLoaded() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(PAGE_HEADING));
        wait.until(ExpectedConditions.visibilityOfElementLocated(SEARCH_BTN));
        waitForSpinnerToFinish();
    }

    // ==================== Token List Page Verifications ====================

    public boolean isTokenListPageDisplayed() {
        return getApplnUrl().contains(TOKEN_LIST_PATH)
                && !driver.findElements(PAGE_HEADING).isEmpty()
                && !driver.findElements(NEW_TOKEN_BTN).isEmpty()
                && !driver.findElements(SEARCH_BTN).isEmpty();
    }

    public String getSelectedLocation() {
        return getAntSelectedText(LOCATION_INPUT);
    }

    public String getSelectedPhysician() {
        return getAntSelectedText(PHYSICIAN_INPUT);
    }

    public String getTokenDateValue() {
        WebElement dateInput = wait.until(ExpectedConditions.visibilityOfElementLocated(TOKEN_DATE_INPUT));
        String value = dateInput.getDomProperty("value");
        return value == null ? "" : value.trim();
    }

    public List<String> getTableHeaders() {
        wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(TABLE_HEADERS));
        List<String> headers = new ArrayList<>();
        for (WebElement th : driver.findElements(TABLE_HEADERS)) {
            String text = th.getText().trim();
            if (!text.isEmpty()) {
                headers.add(text);
            }
        }
        return headers;
    }

    public boolean areActionButtonsVisible() {
        return !driver.findElements(GO_BACK_BTN).isEmpty()
                && !driver.findElements(CLEAR_BTN).isEmpty()
                && !driver.findElements(SEARCH_BTN).isEmpty()
                && !driver.findElements(NEW_TOKEN_BTN).isEmpty();
    }

    // ==================== Token List Filter & Button Actions ====================

    public void selectLocation(String locationName) {
        selectAntOption(LOCATION_INPUT, locationName);
        waitForSpinnerToFinish();
    }

    public void selectPhysician(String physicianName) {
        selectAntOption(PHYSICIAN_INPUT, physicianName);
    }

    public void enterTokenDate(String mmDdYyyy) {
        WebElement dateInput = wait.until(ExpectedConditions.elementToBeClickable(TOKEN_DATE_INPUT));
        scrollCenter(dateInput);
        // Clear via Ant Picker clear icon if visible on hover, then type and commit with ENTER + blur
        dateInput.click();
        dateInput.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        dateInput.sendKeys(mmDdYyyy);
        dateInput.sendKeys(Keys.ENTER);
        wait.until(d -> mmDdYyyy.equals(getTokenDateValue()));
        driver.findElement(PAGE_HEADING).click();
        wait.until(ExpectedConditions.invisibilityOfElementLocated(
                By.cssSelector(".ant-picker-dropdown:not(.ant-picker-dropdown-hidden)")));
    }

    public void clickSearch() {
        List<WebElement> previousRows = driver.findElements(TABLE_ROWS);
        WebElement firstOldRow = previousRows.isEmpty() ? null : previousRows.get(0);
        safeClick(SEARCH_BTN);
        // Wait for async search cycle (either spinner appears & finishes, or old table rows refresh)
        try {
            new WebDriverWait(driver, Duration.ofSeconds(3))
                    .until(ExpectedConditions.or(
                            ExpectedConditions.visibilityOfElementLocated(LOADING_SPINNER),
                            ExpectedConditions.presenceOfElementLocated(By.cssSelector("button[type='submit'].ant-btn-loading")),
                            firstOldRow != null ? ExpectedConditions.stalenessOf(firstOldRow)
                                    : ExpectedConditions.presenceOfElementLocated(TABLE_ROWS)));
        } catch (Exception ignored) {
            // Fast response may finish before spinner renders
        }
        waitForSpinnerToFinish();
        wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector("button[type='submit'].ant-btn-loading")));
        wait.until(d -> !d.findElements(TABLE_ROWS).isEmpty()
                || !d.findElements(By.cssSelector(".ant-empty, .ant-table-placeholder")).isEmpty());
    }

    public void clickClear() {
        waitForSpinnerToFinish();
        safeClick(CLEAR_BTN);
        wait.until(d -> d.findElements(TABLE_ROWS).isEmpty());
    }

    public void clickGoBack() {
        String beforeUrl = getApplnUrl();
        safeClick(GO_BACK_BTN);
        wait.until(d -> !d.getCurrentUrl().equals(beforeUrl));
    }

    public void clickNewToken() {
        safeClick(NEW_TOKEN_BTN);
        wait.until(ExpectedConditions.urlContains("/patient/search"));
        wait.until(ExpectedConditions.visibilityOfElementLocated(PATIENT_ID_INPUT));
    }

    // ==================== Select Patient Flow (/patient/search?source=Token) ====================

    public boolean isSelectPatientPageDisplayed() {
        return getApplnUrl().contains("/patient/search")
                && !driver.findElements(SELECT_PATIENT_HEADING).isEmpty();
    }

    public void searchPatientForToken(String patientIdOrBlank) {
        WebElement pid = wait.until(ExpectedConditions.visibilityOfElementLocated(PATIENT_ID_INPUT));
        scrollCenter(pid);
        pid.click();
        pid.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        if (patientIdOrBlank != null && !patientIdOrBlank.isEmpty()) {
            pid.sendKeys(patientIdOrBlank);
        }
        safeClick(SEARCH_BTN);
        waitForSpinnerToFinish();
        wait.until(d -> !d.findElements(TABLE_ROWS).isEmpty()
                || !d.findElements(By.cssSelector(".ant-empty, .ant-table-placeholder")).isEmpty());
    }

    public int getPatientSearchRowCount() {
        return driver.findElements(TABLE_ROWS).size();
    }

    public boolean isSelectPatientActionAvailable() {
        return !driver.findElements(FIRST_PATIENT_SELECT_BTN).isEmpty();
    }

    public void selectFirstPatientForToken() {
        WebElement selectBtn = wait.until(ExpectedConditions.elementToBeClickable(FIRST_PATIENT_SELECT_BTN));
        scrollCenter(selectBtn);
        try {
            selectBtn.click();
        } catch (Exception e) {
            jsClick(selectBtn);
        }
        wait.until(ExpectedConditions.urlContains("/appointment/token/create"));
    }

    // ==================== Token List Table Assertions ====================

    public List<String> getTokenRowTexts() {
        List<String> rows = new ArrayList<>();
        for (WebElement row : driver.findElements(TABLE_ROWS)) {
            rows.add(row.getText().trim());
        }
        return rows;
    }

    public int getTokenRowCount() {
        return driver.findElements(TABLE_ROWS).size();
    }

    public String findRowContainingNote(String noteToken) {
        for (WebElement row : driver.findElements(TABLE_ROWS)) {
            String txt = row.getText();
            if (txt.contains(noteToken)) {
                return txt;
            }
        }
        return "";
    }

    public String findRowMatchingTokenAndPhysician(String tokenNo, String physicianName, String noteToken) {
        for (WebElement row : driver.findElements(TABLE_ROWS)) {
            String txt = row.getText();
            boolean matchesToken = tokenNo == null || tokenNo.isEmpty() || txt.startsWith(tokenNo + "\n")
                    || txt.startsWith(tokenNo + " ") || txt.contains(tokenNo);
            boolean matchesPhysician = physicianName == null || physicianName.isEmpty() || txt.contains(physicianName);
            boolean matchesNote = noteToken == null || noteToken.isEmpty() || txt.contains(noteToken);
            if (matchesToken && matchesPhysician && matchesNote) {
                return txt;
            }
        }
        return "";
    }

    public String waitForRowMatchingTokenAndPhysician(String tokenNo, String physicianName, String noteToken) {
        try {
            return wait.until(d -> {
                String match = findRowMatchingTokenAndPhysician(tokenNo, physicianName, noteToken);
                return match.isEmpty() ? null : match;
            });
        } catch (Exception e) {
            return findRowMatchingTokenAndPhysician(tokenNo, physicianName, noteToken);
        }
    }

    public boolean waitForAnyTokenRows() {
        try {
            return wait.until(d -> !d.findElements(TABLE_ROWS).isEmpty());
        } catch (Exception e) {
            return false;
        }
    }

    public boolean waitForAllRowsToMatchPhysician(String expectedPhysician) {
        waitForAnyTokenRows();
        List<String> rows = getTokenRowTexts();
        return !rows.isEmpty() && rows.stream().allMatch(r -> r.contains(expectedPhysician));
    }

    public boolean waitForZeroTokenRows() {
        try {
            return wait.until(d -> d.findElements(TABLE_ROWS).isEmpty());
        } catch (Exception e) {
            return false;
        }
    }

    public String captureSuccessToastAndExtractTokenNo() {
        WebElement toast = wait.until(ExpectedConditions.visibilityOfElementLocated(TOAST_OR_ALERT));
        String message = toast.getText().trim();
        Matcher m = TOKEN_NO_PATTERN.matcher(message);
        return m.find() ? m.group(1) : "";
    }

    public String getVisibleFeedbackMessages() {
        StringBuilder sb = new StringBuilder();
        for (WebElement el : driver.findElements(TOAST_OR_ALERT)) {
            String t = el.getText().trim();
            if (!t.isEmpty()) {
                sb.append(t).append(" | ");
            }
        }
        return sb.toString().trim();
    }
}
