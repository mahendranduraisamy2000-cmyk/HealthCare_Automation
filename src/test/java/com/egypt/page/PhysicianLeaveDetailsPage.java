package com.egypt.page;

import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.egypt.utills.BaseClass;
import com.egypt.utills.ConfigReader;

import net.datafaker.Faker;

/**
 * Page Object for Physician Leave Details:
 * - Search Physician Leave Details (/physician/leave/search)
 * - Create Physician Leave Details (/physician/leave/create)
 * - Confirm Physician Leave Details (review before create/modify save)
 * - Modify Physician Leave Details (/physician/leave/modify?...)
 * - Delete confirmation modal
 *
 * Uses By locators prioritizing id and CSS selectors, 15-second explicit WebDriverWait
 * with ExpectedConditions (zero Thread.sleep), and thread-safe DataFaker synthetic data.
 */
public class PhysicianLeaveDetailsPage extends BaseClass {

	private static final Duration EXPLICIT_TIMEOUT = Duration.ofSeconds(15);
	private static final Faker FAKER = new Faker(Locale.ENGLISH);
	private static final AtomicInteger REASON_SEQ = new AtomicInteger(0);
	private static final AtomicInteger DATE_SLOT_COUNTER = new AtomicInteger(0);

	public static final DateTimeFormatter UI_DATE_FMT = DateTimeFormatter.ofPattern("MM/dd/yyyy");

	// ---------------- Sidebar Navigation Locators ----------------
	private static final By PRACTICE_DETAILS_MENU = By.xpath(
			"//span[@class='sidebar-label' and normalize-space()='Practice Details']");
	private static final By LEAVE_CREATE_MENU_LINK = By.cssSelector("a[href*='/physician/leave/create']");
	private static final By LEAVE_SEARCH_MENU_LINK = By.cssSelector("a[href*='/physician/leave/search']");

	// ---------------- Page Headings ----------------
	private static final By SEARCH_HEADING = By.xpath(
			"//main//h2[contains(normalize-space(),'Search Physician Leave Details')]");
	private static final By CREATE_HEADING = By.xpath(
			"//main//h2[contains(normalize-space(),'Create Physician Leave Details')]");
	private static final By CONFIRM_HEADING = By.xpath(
			"//main//h2[contains(normalize-space(),'Confirm Physician Leave Details')]");
	private static final By MODIFY_HEADING = By.xpath(
			"//main//h2[contains(normalize-space(),'Modify Physician Leave Details')]");
	private static final By PROFILE_HEADING = By.xpath(
			"//main//h2[contains(normalize-space(),'Modify Physician') or contains(normalize-space(),'Physician')]");
	private static final By WORKING_HOURS_HEADING = By.xpath(
			"//main//h2[contains(normalize-space(),'Physician Working Hours')]");

	// ---------------- Create & Search Field IDs ----------------
	public static final By PHYSICIAN_INPUT = By.id("doid");
	public static final By LEAVE_FROM_INPUT = By.id("fldate");
	public static final By LEAVE_TO_INPUT = By.id("ftdate");
	public static final By REASON_TEXTAREA = By.id("rsn");
	public static final By REMARKS_TEXTAREA = By.id("rem");

	// ---------------- Modify Field IDs ----------------
	public static final By MODIFY_FROM_CALENDAR = By.id("fromCalendarPicker");
	public static final By MODIFY_TO_CALENDAR = By.id("toCalendarPicker");
	public static final By MODIFY_FROM_YEAR = By.id("datefromyy");
	public static final By MODIFY_TO_YEAR = By.id("datetoyy");

	// ---------------- Buttons ----------------
	private static final By CREATE_LEAVE_BTN = By.xpath("//main//button[normalize-space()='Create Leave']");
	private static final By PROFILE_BTN = By.xpath("//main//button[contains(normalize-space(),'Physician/Provider Profile')]");
	private static final By WORKING_HOURS_BTN = By.xpath("//main//button[contains(normalize-space(),'Physician/Provider Working Hours')]");
	private static final By BACK_TO_SEARCH_BTN = By.xpath("//main//button[normalize-space()='Back to Search']");
	private static final By SUBMIT_BTN = By.xpath("//main//button[normalize-space()='Submit']");
	private static final By CLEAR_BTN = By.xpath("//main//button[normalize-space()='Clear']");
	private static final By CANCEL_BTN = By.xpath("//main//button[normalize-space()='Cancel']");
	private static final By DELETE_BTN = By.xpath("//main//button[normalize-space()='Delete']");
	private static final By CONFIRM_MODIFY_BTN = By.xpath("(//main//button[normalize-space()='Modify'])[last()]");

	// ---------------- Ant Design Common Locators ----------------
	private static final By VISIBLE_DROPDOWN = By.cssSelector(
			".ant-select-dropdown:not(.ant-select-dropdown-hidden)");
	private static final By VISIBLE_DROPDOWN_OPTIONS = By.cssSelector(
			".ant-select-dropdown:not(.ant-select-dropdown-hidden) .ant-select-item-option");
	private static final By VISIBLE_DATE_PICKER = By.cssSelector(
			".ant-picker-dropdown:not(.ant-picker-dropdown-hidden)");
	private static final By DATE_PICKER_OK_BTN = By.cssSelector(
			".ant-picker-dropdown:not(.ant-picker-dropdown-hidden) .ant-picker-ok button");
	private static final By ALL_FIELD_ERRORS = By.cssSelector(".ant-form-item-explain-error");
	private static final By TOAST_AND_ALERTS = By.cssSelector(
			".ant-message-notice, .ant-notification-notice, .ant-alert[role='alert'], .ant-alert-success, .ant-alert-error, .ant-alert-warning");
	private static final By DELETE_MODAL = By.cssSelector(".ant-modal-content");
	private static final By DELETE_MODAL_CONFIRM_BTN = By.xpath(
			"//div[contains(@class,'ant-modal-content')]//button[contains(normalize-space(),'Yes, Delete') or normalize-space()='Delete' or normalize-space()='Yes']");
	private static final By DELETE_MODAL_CANCEL_BTN = By.xpath(
			"//div[contains(@class,'ant-modal-content')]//button[normalize-space()='Cancel']");

	// ---------------- Search Table & Pagination Locators ----------------
	private static final By TABLE_HEADERS = By.cssSelector("main table thead th");
	private static final By TABLE_ROWS = By.cssSelector("main tbody tr.ant-table-row");
	private static final By EMPTY_TABLE = By.cssSelector("main .ant-empty-description");
	private static final By PAGINATION_CONTAINER = By.cssSelector("main ul.ant-pagination");
	private static final By PAGINATION_ACTIVE_ITEM = By.cssSelector("main li.ant-pagination-item-active");
	private static final By PAGINATION_NEXT_ENABLED = By.cssSelector(
			"main li.ant-pagination-next:not(.ant-pagination-disabled) button");

	private final WebDriver pageDriver;
	private final WebDriverWait wait15;
	private final JavascriptExecutor jsExec;
	private String lastToast = "";

	public PhysicianLeaveDetailsPage(WebDriver driver) {
		if (driver == null) {
			throw new IllegalArgumentException(
					"WebDriver is NULL. Initialize driver before creating PhysicianLeaveDetailsPage.");
		}
		this.pageDriver = driver;
		this.wait15 = new WebDriverWait(driver, EXPLICIT_TIMEOUT);
		this.jsExec = (JavascriptExecutor) driver;
	}

	private String baseUrl() {
		return ConfigReader.get("app.url").replaceAll("/$", "");
	}

	private WebDriverWait waitWithSeconds(long seconds) {
		return new WebDriverWait(pageDriver, Duration.ofSeconds(seconds));
	}

	private boolean isVisible(By locator) {
		List<WebElement> els = pageDriver.findElements(locator);
		if (els.isEmpty()) {
			return false;
		}
		try {
			return els.get(0).isDisplayed();
		} catch (StaleElementReferenceException e) {
			return false;
		}
	}

	private void scrollAndClick(By locator) {
		WebElement el = wait15.until(ExpectedConditions.elementToBeClickable(locator));
		scrollElementToCenter(el);
		try {
			el.click();
		} catch (ElementClickInterceptedException e) {
			jsExec.executeScript("arguments[0].click();", el);
		}
	}

	private void closeAnyOpenDropdown() {
		if (!pageDriver.findElements(VISIBLE_DROPDOWN).isEmpty()) {
			try {
				pageDriver.switchTo().activeElement().sendKeys(Keys.ESCAPE);
			} catch (Exception ignored) {
			}
			try {
				waitWithSeconds(3).until(d -> d.findElements(VISIBLE_DROPDOWN).isEmpty());
			} catch (TimeoutException ignored) {
			}
		}
	}

	private void closeAnyOpenDatePicker() {
		if (!pageDriver.findElements(VISIBLE_DATE_PICKER).isEmpty()) {
			try {
				pageDriver.switchTo().activeElement().sendKeys(Keys.ESCAPE);
			} catch (Exception ignored) {
			}
			try {
				waitWithSeconds(3).until(d -> d.findElements(VISIBLE_DATE_PICKER).isEmpty());
			} catch (TimeoutException ignored) {
			}
		}
	}

	// =========================================================================
	// Login & Navigation
	// =========================================================================

	public void loginIfNeeded() {
		String url = pageDriver.getCurrentUrl();
		if (url == null || !url.startsWith("http") || url.toLowerCase().contains("login")) {
			pageDriver.get(ConfigReader.get("app.url"));
			waitForPageReady();
		}
		if (pageDriver.getCurrentUrl().toLowerCase().contains("login") || isVisible(By.id("loginNm"))) {
			WebElement userEl = waitWithSeconds(ConfigReader.getInt("wait.login"))
					.until(ExpectedConditions.visibilityOfElementLocated(By.id("loginNm")));
			userEl.clear();
			userEl.sendKeys(ConfigReader.get("staff.username"));
			WebElement passEl = wait15.until(ExpectedConditions.visibilityOfElementLocated(By.id("password")));
			passEl.clear();
			passEl.sendKeys(ConfigReader.get("staff.password"));
			scrollAndClick(By.cssSelector("button[type='submit']"));
			waitWithSeconds(ConfigReader.getInt("wait.login")).until(
					d -> !d.getCurrentUrl().toLowerCase().contains("login")
							&& !d.findElements(PRACTICE_DETAILS_MENU).isEmpty());
		}
		waitForPageReady();
	}

	public void navigateToPhysicianLeaveViaPracticeDetails() {
		loginIfNeeded();
		if (!isVisible(LEAVE_CREATE_MENU_LINK)) {
			scrollAndClick(PRACTICE_DETAILS_MENU);
			wait15.until(ExpectedConditions.visibilityOfElementLocated(LEAVE_CREATE_MENU_LINK));
		}
		scrollAndClick(LEAVE_CREATE_MENU_LINK);
		waitForPageReady();
		wait15.until(d -> isCreatePageDisplayed() || isSearchPageDisplayed());
		waitForAntSpinnersToDisappear();
	}

	public void openFreshSearchPage() {
		loginIfNeeded();
		pageDriver.get(baseUrl() + "/physician/leave/search");
		waitForSearchPageLoaded();
	}

	public void waitForSearchPageLoaded() {
		try {
			waitForPageReady();
			wait15.until(ExpectedConditions.visibilityOfElementLocated(SEARCH_HEADING));
			wait15.until(ExpectedConditions.visibilityOfElementLocated(selectBoxById("doid")));
		} catch (TimeoutException e) {
			pageDriver.navigate().refresh();
			waitForPageReady();
			waitWithSeconds(ConfigReader.getInt("wait.pageload"))
					.until(ExpectedConditions.visibilityOfElementLocated(SEARCH_HEADING));
		}
		waitForAntSpinnersToDisappear();
	}

	public void openFreshCreatePage() {
		loginIfNeeded();
		pageDriver.get(baseUrl() + "/physician/leave/create");
		waitForCreatePageLoaded();
	}

	public void waitForCreatePageLoaded() {
		try {
			waitForPageReady();
			wait15.until(ExpectedConditions.visibilityOfElementLocated(CREATE_HEADING));
			wait15.until(ExpectedConditions.visibilityOfElementLocated(LEAVE_FROM_INPUT));
		} catch (TimeoutException e) {
			pageDriver.navigate().refresh();
			waitForPageReady();
			waitWithSeconds(ConfigReader.getInt("wait.pageload"))
					.until(ExpectedConditions.visibilityOfElementLocated(CREATE_HEADING));
			wait15.until(ExpectedConditions.visibilityOfElementLocated(LEAVE_FROM_INPUT));
		}
		waitForAntSpinnersToDisappear();
	}

	public void clickCreateLeaveButton() {
		scrollAndClick(CREATE_LEAVE_BTN);
		waitForCreatePageLoaded();
	}

	public void clickBackToSearch() {
		scrollAndClick(BACK_TO_SEARCH_BTN);
		waitForSearchPageLoaded();
	}

	public void clickProfileButton() {
		scrollAndClick(PROFILE_BTN);
		waitForPageReady();
		wait15.until(d -> d.getCurrentUrl().toLowerCase().contains("/physician/")
				&& d.getCurrentUrl().toLowerCase().contains("/modify"));
		wait15.until(ExpectedConditions.visibilityOfElementLocated(PROFILE_HEADING));
	}

	public void clickWorkingHoursButton() {
		scrollAndClick(WORKING_HOURS_BTN);
		waitForPageReady();
		wait15.until(ExpectedConditions.urlContains("/physician/working-hours/"));
		wait15.until(ExpectedConditions.visibilityOfElementLocated(WORKING_HOURS_HEADING));
	}

	public boolean isSearchPageDisplayed() {
		return pageDriver.getCurrentUrl().toLowerCase().contains("/physician/leave/search")
				&& isVisible(SEARCH_HEADING);
	}

	public boolean isCreatePageDisplayed() {
		return pageDriver.getCurrentUrl().toLowerCase().contains("/physician/leave/create")
				&& isVisible(CREATE_HEADING);
	}

	public boolean isConfirmationPageDisplayed() {
		return isVisible(CONFIRM_HEADING);
	}

	public boolean isModifyPageDisplayed() {
		return pageDriver.getCurrentUrl().toLowerCase().contains("/physician/leave/modify")
				&& isVisible(MODIFY_HEADING);
	}

	public boolean isCreateLeaveButtonDisplayed() {
		return isVisible(CREATE_LEAVE_BTN);
	}

	public boolean isProfilePageDisplayed() {
		return pageDriver.getCurrentUrl().toLowerCase().contains("/physician/")
				&& pageDriver.getCurrentUrl().toLowerCase().contains("/modify")
				&& isVisible(PROFILE_HEADING);
	}

	public boolean isWorkingHoursPageDisplayed() {
		return pageDriver.getCurrentUrl().toLowerCase().contains("/physician/working-hours/")
				&& isVisible(WORKING_HOURS_HEADING);
	}

	// =========================================================================
	// Ant Design Dropdown Helpers (Physician, Modify Date/Time Selects)
	// =========================================================================

	private By selectBoxById(String inputId) {
		return By.xpath("//main//input[@id='" + inputId + "']/ancestor::div[contains(@class,'ant-select-selector')]");
	}

	private By selectedItemById(String inputId) {
		return By.xpath("//main//input[@id='" + inputId
				+ "']/ancestor::div[contains(@class,'ant-select-selector')]//span[contains(@class,'ant-select-selection-item')]");
	}

	private By openSelectAndGetOptionsLocator(String inputId) {
		closeAnyOpenDropdown();
		closeAnyOpenDatePicker();
		waitForAntSpinnersToDisappear();
		By boxLoc = selectBoxById(inputId);
		for (int attempt = 0; attempt < 3; attempt++) {
			try {
				WebElement box = wait15.until(ExpectedConditions.visibilityOfElementLocated(boxLoc));
				scrollElementToCenter(box);
				if (attempt == 0) {
					try {
						wait15.until(ExpectedConditions.elementToBeClickable(boxLoc)).click();
					} catch (Exception e) {
						jsExec.executeScript(
								"arguments[0].dispatchEvent(new MouseEvent('mousedown',{bubbles:true})); arguments[0].click();",
								box);
					}
				} else {
					jsExec.executeScript(
							"arguments[0].dispatchEvent(new MouseEvent('mousedown',{bubbles:true})); arguments[0].click();",
							box);
				}
				waitWithSeconds(5).until(ExpectedConditions.visibilityOfElementLocated(VISIBLE_DROPDOWN));
				break;
			} catch (TimeoutException | StaleElementReferenceException e) {
				if (attempt == 2) {
					throw e;
				}
				waitForAntSpinnersToDisappear();
			}
		}
		List<WebElement> inputs = pageDriver.findElements(By.id(inputId));
		if (!inputs.isEmpty()) {
			String listId = inputs.get(0).getDomAttribute("aria-controls");
			if (listId != null && !listId.isEmpty()) {
				return By.xpath("//*[@id='" + listId
						+ "']/ancestor::div[contains(@class,'ant-select-dropdown')][1]//div[contains(@class,'ant-select-item-option')]");
			}
		}
		return VISIBLE_DROPDOWN_OPTIONS;
	}

	public List<String> openDropdownAndReadOptions(String inputId) {
		By optLoc = openSelectAndGetOptionsLocator(inputId);
		List<WebElement> opts = waitForDropdownOptions(optLoc, 10);
		if (opts.isEmpty()) {
			opts = waitForDropdownOptions(VISIBLE_DROPDOWN_OPTIONS, 5);
		}
		List<String> values = new ArrayList<>();
		for (WebElement opt : opts) {
			try {
				String title = opt.getDomAttribute("title");
				String txt = (title != null && !title.trim().isEmpty()) ? title.trim() : opt.getText().trim();
				if (!txt.isEmpty() && !isPlaceholderOption(txt)) {
					values.add(txt);
				}
			} catch (StaleElementReferenceException ignored) {
			}
		}
		closeAnyOpenDropdown();
		return values;
	}

	public String selectDropdownOption(String inputId, String queryText, boolean allowFallback) {
		By optLoc = openSelectAndGetOptionsLocator(inputId);
		// Wait for initial options to populate before filtering
		waitForDropdownOptions(optLoc, 10);

		String normalizedQuery = queryText == null ? "" : queryText.replaceFirst("(?i)^dr\\.?\\s+", "").trim();
		List<WebElement> inputEls = pageDriver.findElements(By.id(inputId));
		if (!inputEls.isEmpty() && !normalizedQuery.isEmpty()
				&& !"true".equalsIgnoreCase(inputEls.get(0).getDomProperty("readOnly"))) {
			WebElement input = inputEls.get(0);
			input.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.DELETE);
			input.sendKeys(normalizedQuery);
		}

		List<WebElement> opts = waitForDropdownOptions(optLoc, 8);
		if (opts.isEmpty()) {
			opts = waitForDropdownOptions(VISIBLE_DROPDOWN_OPTIONS, 5);
		}

		String chosen = clickMatchingOption(opts, normalizedQuery, allowFallback);
		if (chosen.isEmpty() && !normalizedQuery.isEmpty()) {
			for (int i = 0; i < 30 && chosen.isEmpty(); i++) {
				pageDriver.switchTo().activeElement().sendKeys(Keys.ARROW_DOWN);
				chosen = clickMatchingOption(pageDriver.findElements(optLoc), normalizedQuery, false);
			}
		}
		if (chosen.isEmpty()) {
			closeAnyOpenDropdown();
		} else {
			try {
				waitWithSeconds(3).until(d -> d.findElements(VISIBLE_DROPDOWN).isEmpty());
			} catch (TimeoutException ignored) {
				closeAnyOpenDropdown();
			}
			waitForAntSpinnersToDisappear();
		}
		return chosen;
	}

	private String clickMatchingOption(List<WebElement> options, String targetText, boolean allowFallback) {
		WebElement firstValid = null;
		String firstValidText = "";
		WebElement containsMatch = null;
		String containsText = "";

		for (WebElement opt : options) {
			try {
				String title = opt.getDomAttribute("title");
				String txt = (title != null && !title.trim().isEmpty()) ? title.trim() : opt.getText().trim();
				if (txt.isEmpty() || isPlaceholderOption(txt)) {
					continue;
				}
				if (firstValid == null) {
					firstValid = opt;
					firstValidText = txt;
				}
				if (targetText != null && !targetText.isEmpty()) {
					if (txt.equalsIgnoreCase(targetText)) {
						jsExec.executeScript("arguments[0].click();", opt);
						return txt;
					}
					if (containsMatch == null && txt.toLowerCase().contains(targetText.toLowerCase())) {
						containsMatch = opt;
						containsText = txt;
					}
				}
			} catch (StaleElementReferenceException ignored) {
			}
		}
		if (containsMatch != null) {
			jsExec.executeScript("arguments[0].click();", containsMatch);
			return containsText;
		}
		if (allowFallback && firstValid != null) {
			jsExec.executeScript("arguments[0].click();", firstValid);
			return firstValidText;
		}
		return "";
	}

	private boolean isPlaceholderOption(String text) {
		String l = text.trim().toLowerCase();
		return l.equals("select one") || l.equals("select") || l.equals("select physician");
	}

	public String getSelectedDropdownText(String inputId) {
		List<WebElement> items = pageDriver.findElements(selectedItemById(inputId));
		if (items.isEmpty()) {
			return "";
		}
		String txt = items.get(0).getText().trim();
		return isPlaceholderOption(txt) ? "" : txt;
	}

	// =========================================================================
	// Create Form Date/Time Pickers, Reason & Remarks
	// =========================================================================

	public void openDateTimePicker(By pickerInputLocator) {
		closeAnyOpenDropdown();
		closeAnyOpenDatePicker();
		WebElement input = wait15.until(ExpectedConditions.visibilityOfElementLocated(pickerInputLocator));
		scrollElementToCenter(input);
		try {
			wait15.until(ExpectedConditions.elementToBeClickable(pickerInputLocator)).click();
		} catch (Exception e) {
			jsExec.executeScript("arguments[0].click();", input);
		}
		wait15.until(ExpectedConditions.visibilityOfElementLocated(VISIBLE_DATE_PICKER));
	}

	public boolean isDateTimePickerPopupVisible() {
		return isVisible(VISIBLE_DATE_PICKER)
				&& !pageDriver.findElements(By.cssSelector(
						".ant-picker-dropdown:not(.ant-picker-dropdown-hidden) .ant-picker-time-panel-column"))
						.isEmpty();
	}

	/**
	 * Interactively selects a calendar day, hour, minute, and AM/PM inside the open Ant DateTimePicker
	 * and clicks OK (TC015).
	 */
	public String selectDateTimeViaPickerControls(By pickerInputLocator, String hour, String minute, String ampm) {
		openDateTimePicker(pickerInputLocator);
		WebElement popup = wait15.until(ExpectedConditions.visibilityOfElementLocated(VISIBLE_DATE_PICKER));

		// Pick an active in-view day cell
		List<WebElement> inViewCells = popup.findElements(By.cssSelector(
				"td.ant-picker-cell-in-view:not(.ant-picker-cell-disabled)"));
		if (!inViewCells.isEmpty()) {
			WebElement targetCell = inViewCells.get(Math.min(14, inViewCells.size() - 1));
			targetCell.click();
		}

		// Re-query time columns after date selection and click the li.ant-picker-time-panel-cell items
		wait15.until(d -> d.findElements(By.cssSelector(
				".ant-picker-dropdown:not(.ant-picker-dropdown-hidden) .ant-picker-time-panel-column")).size() >= 3);
		clickTimeColumnCell(0, hour);
		clickTimeColumnCell(1, minute);
		clickTimeColumnCell(2, ampm);

		WebElement okBtn = wait15.until(ExpectedConditions.presenceOfElementLocated(DATE_PICKER_OK_BTN));
		jsExec.executeScript("arguments[0].click();", okBtn);
		waitWithSeconds(5).until(d -> d.findElements(VISIBLE_DATE_PICKER).isEmpty());
		return getInputValue(pickerInputLocator);
	}

	private void clickTimeColumnCell(int colIndex, String expectedText) {
		By colLocator = By.cssSelector(
				".ant-picker-dropdown:not(.ant-picker-dropdown-hidden) .ant-picker-time-panel-column");
		List<WebElement> cols = pageDriver.findElements(colLocator);
		if (cols.size() <= colIndex) {
			return;
		}
		WebElement col = cols.get(colIndex);
		for (WebElement cellLi : col.findElements(By.cssSelector("li.ant-picker-time-panel-cell"))) {
			String cellText = cellLi.getDomProperty("textContent");
			if (cellText != null && cellText.trim().equalsIgnoreCase(expectedText.trim())) {
				// Scroll only the time column ul container (not the whole page) so the cell is in view
				jsExec.executeScript("arguments[0].scrollTop = arguments[1].offsetTop;", col, cellLi);
				WebElement inner = cellLi.findElement(By.cssSelector(".ant-picker-time-panel-cell-inner"));
				jsExec.executeScript("arguments[0].click();", inner);
				try {
					waitWithSeconds(3).until(d -> {
						String cls = cellLi.getDomAttribute("class");
						return cls != null && cls.contains("ant-picker-time-panel-cell-selected");
					});
				} catch (Exception ignored) {
				}
				return;
			}
		}
	}

	/**
	 * Types a formatted date/time ("MM/DD/YYYY hh:mm AM/PM") into an Ant DateTimePicker and confirms via OK/TAB
	 * (never pressing ENTER so the enclosing Ant Form is not prematurely submitted).
	 */
	public void enterDateTime(By pickerInputLocator, String dateTimeText) {
		closeAnyOpenDropdown();
		closeAnyOpenDatePicker();
		WebElement input = wait15.until(ExpectedConditions.visibilityOfElementLocated(pickerInputLocator));
		scrollElementToCenter(input);
		jsExec.executeScript("arguments[0].click();", input);
		input.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.DELETE);
		if (dateTimeText != null && !dateTimeText.isEmpty()) {
			input.sendKeys(dateTimeText);
		}
		List<WebElement> okBtns = pageDriver.findElements(DATE_PICKER_OK_BTN);
		if (!okBtns.isEmpty() && okBtns.get(0).isDisplayed()) {
			jsExec.executeScript("arguments[0].click();", okBtns.get(0));
		} else {
			input.sendKeys(Keys.TAB);
		}
		closeAnyOpenDatePicker();
	}

	public void enterRawDateTextAndBlur(By pickerInputLocator, String rawText) {
		closeAnyOpenDropdown();
		closeAnyOpenDatePicker();
		WebElement input = wait15.until(ExpectedConditions.visibilityOfElementLocated(pickerInputLocator));
		scrollElementToCenter(input);
		jsExec.executeScript("arguments[0].click();", input);
		input.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.DELETE);
		input.sendKeys(rawText);
		input.sendKeys(Keys.TAB);
		closeAnyOpenDatePicker();
	}

	public void enterReason(String text) {
		WebElement el = wait15.until(ExpectedConditions.visibilityOfElementLocated(REASON_TEXTAREA));
		scrollElementToCenter(el);
		el.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.DELETE);
		if (text != null && !text.isEmpty()) {
			el.sendKeys(text);
		}
	}

	public void enterRemarks(String text) {
		WebElement el = wait15.until(ExpectedConditions.visibilityOfElementLocated(REMARKS_TEXTAREA));
		scrollElementToCenter(el);
		el.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.DELETE);
		if (text != null && !text.isEmpty()) {
			el.sendKeys(text);
		}
	}

	public String getInputValue(By locator) {
		WebElement el = wait15.until(ExpectedConditions.presenceOfElementLocated(locator));
		String v = el.getDomProperty("value");
		return v == null ? "" : v;
	}

	// =========================================================================
	// Create & Confirmation Form Actions
	// =========================================================================

	public void clickSubmitOnForm() {
		lastToast = "";
		closeAnyOpenDropdown();
		closeAnyOpenDatePicker();
		scrollAndClick(SUBMIT_BTN);
		try {
			waitWithSeconds(10).until(d -> isConfirmationPageDisplayed()
					|| !getAllVisibleFieldErrors().isEmpty()
					|| !readVisibleToasts().isEmpty());
		} catch (TimeoutException ignored) {
		}
		lastToast = readVisibleToasts();
		waitForAntSpinnersToDisappear();
	}

	public void clickFinalSubmitOnConfirmation() {
		lastToast = "";
		wait15.until(ExpectedConditions.visibilityOfElementLocated(CONFIRM_HEADING));
		scrollAndClick(SUBMIT_BTN);
		try {
			waitWithSeconds(12).until(d -> {
				String t = readVisibleToasts();
				if (!t.isEmpty()) {
					lastToast = t;
					return true;
				}
				return d.getCurrentUrl().toLowerCase().contains("/physician/leave/search");
			});
		} catch (TimeoutException ignored) {
		}
		if (lastToast.isEmpty()) {
			lastToast = readVisibleToasts();
		}
		waitForAntSpinnersToDisappear();
	}

	public void clickModifyOnConfirmation() {
		wait15.until(ExpectedConditions.visibilityOfElementLocated(CONFIRM_HEADING));
		scrollAndClick(CONFIRM_MODIFY_BTN);
		wait15.until(d -> isCreatePageDisplayed() || isModifyPageDisplayed());
		waitForAntSpinnersToDisappear();
	}

	public void clickClear() {
		lastToast = "";
		scrollAndClick(CLEAR_BTN);
		waitForAntSpinnersToDisappear();
	}

	public void clickCancelOnCreate() {
		scrollAndClick(CANCEL_BTN);
		wait15.until(ExpectedConditions.urlContains("/physician/leave/search"));
		waitForSearchPageLoaded();
	}

	public String getMainPageText() {
		return wait15.until(ExpectedConditions.visibilityOfElementLocated(By.tagName("main"))).getText();
	}

	public List<String> getConfirmationTextareaValues() {
		List<String> values = new ArrayList<>();
		for (WebElement ta : pageDriver.findElements(By.cssSelector("main textarea"))) {
			String v = ta.getDomProperty("value");
			values.add(v == null ? "" : v);
		}
		return values;
	}

	public List<String> getAllVisibleFieldErrors() {
		List<String> errors = new ArrayList<>();
		for (WebElement el : pageDriver.findElements(ALL_FIELD_ERRORS)) {
			try {
				if (el.isDisplayed()) {
					String txt = el.getText().trim();
					if (!txt.isEmpty()) {
						errors.add(txt);
					}
				}
			} catch (StaleElementReferenceException ignored) {
			}
		}
		return errors;
	}

	private String readVisibleToasts() {
		StringBuilder sb = new StringBuilder();
		for (WebElement el : pageDriver.findElements(TOAST_AND_ALERTS)) {
			try {
				if (el.isDisplayed()) {
					String txt = el.getText().trim();
					if (!txt.isEmpty() && !sb.toString().contains(txt)) {
						sb.append(txt).append(' ');
					}
				}
			} catch (StaleElementReferenceException ignored) {
			}
		}
		return sb.toString().trim();
	}

	public String getLastToast() {
		return lastToast;
	}

	public boolean isSaveSuccessToast() {
		String t = lastToast.toLowerCase();
		return t.contains("saved") || t.contains("success") || t.contains("updated");
	}

	public boolean isDeleteSuccessToast() {
		String t = lastToast.toLowerCase();
		return t.contains("deleted") || t.contains("success");
	}

	public boolean isErrorToastOrFieldErrorDisplayed() {
		if (!getAllVisibleFieldErrors().isEmpty()) {
			return true;
		}
		String t = lastToast.toLowerCase();
		return t.contains("error") || t.contains("already exist") || t.contains("greater")
				|| t.contains("less than") || t.contains("overlap") || t.contains("invalid")
				|| t.contains("past") || t.contains("cannot") || t.contains("can not");
	}

	// =========================================================================
	// Search Table, Physician Switching & Pagination
	// =========================================================================

	public String selectPhysicianOnSearch(String physicianName) {
		waitForSearchPageLoaded();
		String firstRowBefore = getCurrentPageRowTexts().isEmpty() ? "" : getCurrentPageRowTexts().get(0);
		String chosen = selectDropdownOption("doid", physicianName, true);
		waitForTableSettled(TABLE_ROWS, EMPTY_TABLE);
		try {
			waitWithSeconds(5).until(d -> {
				List<String> now = getCurrentPageRowTexts();
				return isVisible(EMPTY_TABLE) || (!now.isEmpty() && !now.get(0).equals(firstRowBefore));
			});
		} catch (TimeoutException ignored) {
		}
		waitForAntSpinnersToDisappear();
		return chosen;
	}

	public List<String> getSearchTableHeaders() {
		wait15.until(ExpectedConditions.visibilityOfElementLocated(TABLE_HEADERS));
		List<String> headers = new ArrayList<>();
		for (WebElement th : pageDriver.findElements(TABLE_HEADERS)) {
			String txt = th.getText().replaceAll("\\s+", " ").trim();
			if (!txt.isEmpty()) {
				headers.add(txt);
			}
		}
		return headers;
	}

	public int getSearchRowCount() {
		return pageDriver.findElements(TABLE_ROWS).size();
	}

	public List<String> getCurrentPageRowTexts() {
		List<String> list = new ArrayList<>();
		for (WebElement tr : pageDriver.findElements(TABLE_ROWS)) {
			try {
				list.add(tr.getText().replaceAll("\\s+", " ").trim());
			} catch (StaleElementReferenceException ignored) {
			}
		}
		return list;
	}

	public String getActivePaginationPage() {
		List<WebElement> active = pageDriver.findElements(PAGINATION_ACTIVE_ITEM);
		return active.isEmpty() ? "" : active.get(0).getText().trim();
	}

	public boolean hasNextSearchPage() {
		return isVisible(PAGINATION_CONTAINER) && isVisible(PAGINATION_NEXT_ENABLED);
	}

	public boolean goToNextSearchPageIfAvailable() {
		if (!hasNextSearchPage()) {
			return false;
		}
		String pageBefore = getActivePaginationPage();
		String firstRowBefore = getCurrentPageRowTexts().isEmpty() ? "" : getCurrentPageRowTexts().get(0);
		scrollAndClick(PAGINATION_NEXT_ENABLED);
		wait15.until(d -> {
			String now = getActivePaginationPage();
			return !now.isEmpty() && !now.equals(pageBefore);
		});
		try {
			waitWithSeconds(5).until(d -> {
				List<String> now = getCurrentPageRowTexts();
				return !now.isEmpty() && !now.get(0).equals(firstRowBefore);
			});
		} catch (TimeoutException ignored) {
		}
		waitForAntSpinnersToDisappear();
		return true;
	}

	/**
	 * Searches across paginated rows for a leave matching either reason (when non-empty)
	 * or exact fromDate+toDate, optionally filtered by location.
	 */
	public Map<String, String> findLeaveRecordInSearch(
			String physicianName, String reason, String fromDate, String locationFilter, int maxPages) {
		openFreshSearchPage();
		selectPhysicianOnSearch(physicianName);
		for (int page = 1; page <= maxPages; page++) {
			for (WebElement row : pageDriver.findElements(TABLE_ROWS)) {
				try {
					List<WebElement> cells = row.findElements(By.tagName("td"));
					if (cells.size() >= 7 && rowMatches(cells, reason, fromDate, locationFilter)) {
						return extractLeaveRow(cells);
					}
				} catch (StaleElementReferenceException ignored) {
				}
			}
			if (!goToNextSearchPageIfAvailable()) {
				break;
			}
		}
		return null;
	}

	public Map<String, String> openModifyForLeaveRecord(
			String physicianName, String reason, String fromDate, String locationFilter, int maxPages) {
		openFreshSearchPage();
		selectPhysicianOnSearch(physicianName);
		for (int page = 1; page <= maxPages; page++) {
			for (WebElement row : pageDriver.findElements(TABLE_ROWS)) {
				try {
					List<WebElement> cells = row.findElements(By.tagName("td"));
					if (cells.size() >= 7 && rowMatches(cells, reason, fromDate, locationFilter)) {
						Map<String, String> data = extractLeaveRow(cells);
						WebElement modBtn = row.findElement(
								By.xpath(".//button[contains(normalize-space(),'Modify')]"));
						scrollElementToCenter(modBtn);
						jsExec.executeScript("arguments[0].click();", modBtn);
						waitForModifyPageLoaded();
						return data;
					}
				} catch (StaleElementReferenceException ignored) {
				}
			}
			if (!goToNextSearchPageIfAvailable()) {
				break;
			}
		}
		return null;
	}

	private boolean rowMatches(List<WebElement> cells, String reason, String fromDate, String locationFilter) {
		String rowLoc = cells.get(0).getText().trim();
		String rowFrom = cells.get(1).getText().trim();
		String rowReason = cells.get(5).getText().trim();
		if (locationFilter != null && !locationFilter.isEmpty() && !rowLoc.equalsIgnoreCase(locationFilter)) {
			return false;
		}
		if (reason != null && !reason.isEmpty()) {
			return rowReason.equalsIgnoreCase(reason.trim());
		}
		return fromDate != null && !fromDate.isEmpty() && rowFrom.equals(fromDate.trim());
	}

	private Map<String, String> extractLeaveRow(List<WebElement> cells) {
		Map<String, String> data = new LinkedHashMap<>();
		data.put("location", cells.get(0).getText().trim());
		data.put("fromDate", cells.get(1).getText().trim());
		data.put("toDate", cells.get(2).getText().trim());
		data.put("fromTime", cells.get(3).getText().trim());
		data.put("toTime", cells.get(4).getText().trim());
		data.put("reason", cells.get(5).getText().trim());
		return data;
	}

	// =========================================================================
	// Modify & Delete Helpers
	// =========================================================================

	public void waitForModifyPageLoaded() {
		waitForPageReady();
		wait15.until(ExpectedConditions.visibilityOfElementLocated(MODIFY_HEADING));
		wait15.until(ExpectedConditions.visibilityOfElementLocated(MODIFY_FROM_CALENDAR));
		waitForAntSpinnersToDisappear();
	}

	public Map<String, String> readModifyPageValues() {
		waitForModifyPageLoaded();
		Map<String, String> map = new LinkedHashMap<>();
		map.put("fromDate", getInputValue(MODIFY_FROM_CALENDAR));
		map.put("toDate", getInputValue(MODIFY_TO_CALENDAR));
		map.put("fromHr", getSelectedDropdownText("timefromhr2"));
		map.put("fromMin", getSelectedDropdownText("timfrommin2"));
		map.put("toHr", getSelectedDropdownText("time2tohr"));
		map.put("toMin", getSelectedDropdownText("timetomin"));
		map.put("reason", getInputValue(REASON_TEXTAREA));
		map.put("remarks", getInputValue(REMARKS_TEXTAREA));
		map.put("pageText", getMainPageText());
		return map;
	}

	public void updateModifyDates(String newFromDateMmDdYyyy, String newToDateMmDdYyyy) {
		enterDateTime(MODIFY_FROM_CALENDAR, newFromDateMmDdYyyy);
		enterDateTime(MODIFY_TO_CALENDAR, newToDateMmDdYyyy);
	}

	public void updateModifyTimes(String fromHr, String fromMin, String toHr, String toMin) {
		selectDropdownOption("timefromhr2", fromHr, false);
		selectDropdownOption("timfrommin2", fromMin, false);
		selectDropdownOption("time2tohr", toHr, false);
		selectDropdownOption("timetomin", toMin, false);
	}

	public boolean isDeleteButtonDisplayedAndEnabled() {
		List<WebElement> btns = pageDriver.findElements(DELETE_BTN);
		return !btns.isEmpty() && btns.get(0).isDisplayed() && btns.get(0).isEnabled();
	}

	public void clickDeleteAndConfirmModal() {
		lastToast = "";
		scrollAndClick(DELETE_BTN);
		wait15.until(ExpectedConditions.visibilityOfElementLocated(DELETE_MODAL));
		scrollAndClick(DELETE_MODAL_CONFIRM_BTN);
		wait15.until(ExpectedConditions.urlContains("/physician/leave/search"));
		lastToast = waitForToastMessage(8);
		waitForSearchPageLoaded();
	}

	public void clickDeleteAndCancelModal() {
		scrollAndClick(DELETE_BTN);
		wait15.until(ExpectedConditions.visibilityOfElementLocated(DELETE_MODAL));
		scrollAndClick(DELETE_MODAL_CANCEL_BTN);
		wait15.until(ExpectedConditions.invisibilityOfElementLocated(DELETE_MODAL));
	}

	// =========================================================================
	// Composite Create + Cleanup Workflows & Synthetic Data Generators
	// =========================================================================

	public Map<String, String> createSyntheticLeaveRecord(
			String physician, LocalDate fromDate, LocalDate toDate,
			String fromTime, String toTime, String reason, String remarks) {
		openFreshCreatePage();
		String chosenPhysician = selectDropdownOption("doid", physician, true);
		String fromDateStr = fromDate.format(UI_DATE_FMT);
		String toDateStr = toDate.format(UI_DATE_FMT);
		enterDateTime(LEAVE_FROM_INPUT, fromDateStr + " " + fromTime);
		enterDateTime(LEAVE_TO_INPUT, toDateStr + " " + toTime);
		enterReason(reason);
		enterRemarks(remarks);
		clickSubmitOnForm();
		if (isConfirmationPageDisplayed()) {
			clickFinalSubmitOnConfirmation();
		}

		Map<String, String> rec = new LinkedHashMap<>();
		rec.put("physician", chosenPhysician);
		rec.put("fromDate", fromDateStr);
		rec.put("toDate", toDateStr);
		rec.put("fromTime", fromTime);
		rec.put("toTime", toTime);
		rec.put("reason", reason == null ? "" : reason);
		rec.put("remarks", remarks == null ? "" : remarks);
		return rec;
	}

	public void deleteAllMatchingLeavesSafely(String physician, String reason, String fromDate) {
		if ((reason == null || reason.isEmpty()) && (fromDate == null || fromDate.isEmpty())) {
			return;
		}
		for (int attempt = 0; attempt < 8; attempt++) {
			try {
				Map<String, String> opened = openModifyForLeaveRecord(physician, reason, fromDate, null, 6);
				if (opened == null) {
					break;
				}
				clickDeleteAndConfirmModal();
			} catch (Exception ignored) {
				break;
			}
		}
	}

	/**
	 * Allocates a unique non-overlapping future start date window per scenario (safe for parallel runs).
	 */
	public LocalDate allocateUniqueFutureStartDate() {
		int slot = DATE_SLOT_COUNTER.incrementAndGet();
		return LocalDate.of(2027, 2, 1).plusDays(slot * 10L);
	}

	/**
	 * Generates a unique synthetic leave reason using DataFaker + base-36 timestamp & atomic sequence
	 * (strictly <= 128 chars, zero real PII).
	 */
	public String generateSyntheticLeaveReason() {
		String raw = FAKER.medical().symptoms().replaceAll("[^A-Za-z0-9 ]", "").trim();
		if (raw.length() > 24) {
			raw = raw.substring(0, 24).trim();
		}
		if (raw.isEmpty()) {
			raw = "Conference";
		}
		long timeSlice = System.currentTimeMillis() % 1_679_616L;
		int seq = REASON_SEQ.incrementAndGet() % 1296;
		String token = String.format("%4s%2s",
				Long.toString(timeSlice, 36).toUpperCase(Locale.ROOT),
				Integer.toString(seq, 36).toUpperCase(Locale.ROOT)).replace(' ', '0');
		return "PLD " + raw + " " + token;
	}

	public String generateSyntheticRemarks() {
		return "AutoPLD note: " + FAKER.lorem().sentence(6);
	}

	public String generateOver128CharReason() {
		return FAKER.lorem().characters(150, true, false);
	}
}
