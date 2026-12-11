package com.egypt.page;

import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

import org.openqa.selenium.Alert;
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
 * Page Object for Provider Appointment Times:
 * - Create Provider Appointment Times (/physician/appointment-times/create)
 * - Copy Appointment Reasons section
 * - Search / View Provider Appt Time and Reason (/physician/appointment-times/search)
 * - Modify & Review Provider Appointment Times (/physician/appointment-times/modify/{id})
 *
 * Uses By locators prioritizing id and CSS selectors, 15-second explicit WebDriverWait
 * with ExpectedConditions (zero Thread.sleep), and net.datafaker for synthetic test data.
 */
public class ProviderAppointmentTimesPage extends BaseClass {

	private static final Duration EXPLICIT_TIMEOUT = Duration.ofSeconds(15);
	private static final Faker FAKER = new Faker(Locale.ENGLISH);
	private static final AtomicInteger REASON_SEQ = new AtomicInteger(0);

	// ---------------- Sidebar Navigation Locators ----------------
	private static final By PRACTICE_DETAILS_MENU = By.xpath(
			"//span[@class='sidebar-label' and normalize-space()='Practice Details']");
	private static final By SEARCH_MODIFY_MENU = By.xpath(
			"//span[@class='sidebar-label' and normalize-space()='Search/Modify']");
	private static final By CREATE_MENU_LINK = By.cssSelector(
			"a[href*='/physician/appointment-times/create']");
	private static final By SEARCH_MENU_LINK = By.cssSelector(
			"a[href*='/physician/appointment-times/search']");

	// ---------------- Page Headings ----------------
	private static final By CREATE_HEADING = By.xpath(
			"//main//h2[contains(normalize-space(),'Create Provider Appointment Times')]");
	private static final By SEARCH_HEADING = By.xpath(
			"//main//h2[contains(normalize-space(),'View Provider Appt Time and Reason')]");
	private static final By MODIFY_HEADING = By.xpath(
			"//main//h2[contains(normalize-space(),'Modify Provider Appointment Times')]");
	private static final By COPY_CARD_TITLE = By.xpath(
			"//main//div[contains(@class,'ant-card-head-title') and normalize-space()='Copy Appointment Reasons']");
	private static final By REVIEW_BANNER = By.xpath(
			"//main//*[contains(normalize-space(),'Please review the details before saving')]");

	// ---------------- Create Form Field IDs ----------------
	public static final By LOCATION_INPUT = By.id("locid");
	public static final By PHYSICIAN_INPUT = By.id("doid");
	public static final By APPT_REASON_INPUT = By.id("apptrsn");
	public static final By MINUTES_INPUT = By.id("appttime");
	public static final By MAX_PER_SHIFT_INPUT = By.id("shift");
	public static final By COLOR_INPUT = By.id("color");

	// ---------------- Copy Appointment Reasons Field IDs ----------------
	public static final By SOURCE_LOCATION_INPUT = By.id("sourceLocId");
	public static final By SOURCE_PHYSICIAN_INPUT = By.id("sourceDoid");
	public static final By SOURCE_APPT_REASON_INPUT = By.id("sourceApptReason");

	// ---------------- Modify Form Locators ----------------
	private static final By MODIFY_MINUTES_INPUT = By.cssSelector("main input[placeholder='Enter minutes']");
	private static final By MODIFY_SHIFT_INPUT = By.cssSelector("main input[placeholder='Max patients per shift']");
	private static final By MODIFY_SELECT_BOXES = By.cssSelector("main .ant-select .ant-select-selector");

	// ---------------- Buttons ----------------
	private static final By SUBMIT_BTN = By.xpath("//main//button[normalize-space()='Submit']");
	private static final By CLEAR_BTN = By.xpath("//main//button[normalize-space()='Clear']");
	private static final By CANCEL_BTN = By.xpath("//main//button[normalize-space()='Cancel']");
	private static final By BACK_TO_SEARCH_BTN = By.xpath("//main//button[normalize-space()='Back to Search']");
	private static final By COPY_BTN = By.xpath("//main//button[normalize-space()='Copy']");
	private static final By COPY_ALL_BTN = By.xpath("//main//button[normalize-space()='Copy All']");
	private static final By DELETE_BTN = By.xpath("//main//button[normalize-space()='Delete']");
	private static final By REVIEW_MODIFY_BTN = By.xpath("//main//button[normalize-space()='Modify']");
	private static final By CONFIRM_AND_SAVE_BTN = By.xpath("//main//button[contains(normalize-space(),'Confirm & Save')]");

	// ---------------- Ant Design Common Locators ----------------
	private static final By VISIBLE_DROPDOWN = By.cssSelector(
			".ant-select-dropdown:not(.ant-select-dropdown-hidden)");
	private static final By VISIBLE_DROPDOWN_OPTIONS = By.cssSelector(
			".ant-select-dropdown:not(.ant-select-dropdown-hidden) .ant-select-item-option");
	private static final By ALL_FIELD_ERRORS = By.cssSelector(
			".ant-form-item-explain-error");
	private static final By TOAST_NOTICES = By.cssSelector(
			".ant-message-notice, .ant-notification-notice, .ant-alert[role='alert']");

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
	private String lastAlertText = "";

	public ProviderAppointmentTimesPage(WebDriver driver) {
		if (driver == null) {
			throw new IllegalArgumentException(
					"WebDriver is NULL. Initialize driver before creating ProviderAppointmentTimesPage.");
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
		List<WebElement> elements = pageDriver.findElements(locator);
		if (elements.isEmpty()) {
			return false;
		}
		try {
			return elements.get(0).isDisplayed();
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

	private void waitForDropdownsClosed() {
		try {
			waitWithSeconds(3).until(d -> d.findElements(VISIBLE_DROPDOWN).isEmpty());
		} catch (TimeoutException ignored) {
		}
	}

	private void closeAnyOpenDropdown() {
		if (!pageDriver.findElements(VISIBLE_DROPDOWN).isEmpty()) {
			try {
				pageDriver.switchTo().activeElement().sendKeys(Keys.ESCAPE);
			} catch (Exception ignored) {
			}
			waitForDropdownsClosed();
		}
	}

	// =========================================================================
	// Login & Navigation
	// =========================================================================

	public void loginIfNeeded() {
		String currentUrl = pageDriver.getCurrentUrl();
		if (currentUrl == null || !currentUrl.startsWith("http") || currentUrl.toLowerCase().contains("login")) {
			pageDriver.get(ConfigReader.get("app.url"));
			waitForPageReady();
		}
		if (pageDriver.getCurrentUrl().toLowerCase().contains("login") || isVisible(By.id("loginNm"))) {
			WebElement userField = waitWithSeconds(ConfigReader.getInt("wait.login"))
					.until(ExpectedConditions.visibilityOfElementLocated(By.id("loginNm")));
			userField.clear();
			userField.sendKeys(ConfigReader.get("staff.username"));
			WebElement passField = wait15.until(ExpectedConditions.visibilityOfElementLocated(By.id("password")));
			passField.clear();
			passField.sendKeys(ConfigReader.get("staff.password"));
			scrollAndClick(By.cssSelector("button[type='submit']"));
			waitWithSeconds(ConfigReader.getInt("wait.login")).until(
					d -> !d.getCurrentUrl().toLowerCase().contains("login")
							&& !d.findElements(PRACTICE_DETAILS_MENU).isEmpty());
		}
		waitForPageReady();
	}

	public void navigateToCreateViaPracticeDetailsMenu() {
		loginIfNeeded();
		if (!isVisible(CREATE_MENU_LINK)) {
			scrollAndClick(PRACTICE_DETAILS_MENU);
			wait15.until(ExpectedConditions.visibilityOfElementLocated(CREATE_MENU_LINK));
		}
		scrollAndClick(CREATE_MENU_LINK);
		waitForCreatePageLoaded();
	}

	public void openCreatePage() {
		loginIfNeeded();
		if (!isCreatePageDisplayed()) {
			pageDriver.get(baseUrl() + "/physician/appointment-times/create");
		}
		waitForCreatePageLoaded();
	}

	public void openFreshCreatePage() {
		loginIfNeeded();
		pageDriver.get(baseUrl() + "/physician/appointment-times/create");
		waitForCreatePageLoaded();
	}

	public void waitForCreatePageLoaded() {
		try {
			waitForPageReady();
			wait15.until(ExpectedConditions.visibilityOfElementLocated(CREATE_HEADING));
			wait15.until(ExpectedConditions.visibilityOfElementLocated(APPT_REASON_INPUT));
		} catch (TimeoutException e) {
			pageDriver.navigate().refresh();
			waitForPageReady();
			waitWithSeconds(ConfigReader.getInt("wait.pageload"))
					.until(ExpectedConditions.visibilityOfElementLocated(CREATE_HEADING));
			wait15.until(ExpectedConditions.visibilityOfElementLocated(APPT_REASON_INPUT));
		}
		waitForAntSpinnersToDisappear();
	}

	public void navigateToSearchViaSearchModifyMenu() {
		loginIfNeeded();
		if (!isVisible(SEARCH_MENU_LINK)) {
			scrollAndClick(SEARCH_MODIFY_MENU);
			// Search/Modify contains a nested Practice Details group; expand it if needed
			try {
				waitWithSeconds(3).until(ExpectedConditions.visibilityOfElementLocated(SEARCH_MENU_LINK));
			} catch (TimeoutException e) {
				List<WebElement> nestedPractice = pageDriver.findElements(By.xpath(
						"//span[normalize-space()='Search/Modify']/ancestor::li[1]//*[normalize-space()='Practice Details']"));
				if (!nestedPractice.isEmpty()) {
					jsExec.executeScript("arguments[0].click();", nestedPractice.get(0));
				}
			}
		}
		if (isVisible(SEARCH_MENU_LINK)) {
			scrollAndClick(SEARCH_MENU_LINK);
		} else {
			pageDriver.get(baseUrl() + "/physician/appointment-times/search");
		}
		waitForSearchPageLoaded();
	}

	public void openSearchPage() {
		loginIfNeeded();
		if (isCreatePageDisplayed() && isVisible(BACK_TO_SEARCH_BTN)) {
			scrollAndClick(BACK_TO_SEARCH_BTN);
		} else {
			pageDriver.get(baseUrl() + "/physician/appointment-times/search");
		}
		waitForSearchPageLoaded();
	}

	public void openFreshSearchPage() {
		loginIfNeeded();
		pageDriver.get(baseUrl() + "/physician/appointment-times/search");
		waitForSearchPageLoaded();
	}

	public void waitForSearchPageLoaded() {
		waitForPageReady();
		wait15.until(ExpectedConditions.visibilityOfElementLocated(SEARCH_HEADING));
		waitForTableSettled(TABLE_ROWS, EMPTY_TABLE);
		waitForAntSpinnersToDisappear();
	}

	public boolean isCreatePageDisplayed() {
		return pageDriver.getCurrentUrl().toLowerCase().contains("/physician/appointment-times/create")
				&& isVisible(CREATE_HEADING);
	}

	public boolean isSearchPageDisplayed() {
		return pageDriver.getCurrentUrl().toLowerCase().contains("/physician/appointment-times/search")
				&& isVisible(SEARCH_HEADING);
	}

	public boolean isModifyPageDisplayed() {
		return pageDriver.getCurrentUrl().toLowerCase().contains("/physician/appointment-times/modify/")
				&& isVisible(MODIFY_HEADING);
	}

	public boolean isReviewPageDisplayed() {
		return isModifyPageDisplayed() && isVisible(REVIEW_BANNER) && isVisible(CONFIRM_AND_SAVE_BTN);
	}

	// =========================================================================
	// Create Form Field Checks & Input Methods
	// =========================================================================

	public boolean areAllCreateRequiredFieldsDisplayed() {
		return isVisible(selectBoxById("locid"))
				&& isVisible(selectBoxById("doid"))
				&& isVisible(APPT_REASON_INPUT)
				&& isVisible(MINUTES_INPUT)
				&& isVisible(MAX_PER_SHIFT_INPUT)
				&& isVisible(selectBoxById("color"));
	}

	public boolean areAllCopySectionControlsDisplayed() {
		WebElement title = wait15.until(ExpectedConditions.visibilityOfElementLocated(COPY_CARD_TITLE));
		scrollElementToCenter(title);
		return isVisible(COPY_CARD_TITLE)
				&& isVisible(selectBoxById("sourceLocId"))
				&& isVisible(selectBoxById("sourceDoid"))
				&& isVisible(selectBoxById("sourceApptReason"))
				&& isVisible(COPY_BTN)
				&& isVisible(COPY_ALL_BTN);
	}

	public void enterApptReason(String reason) {
		WebElement input = wait15.until(ExpectedConditions.visibilityOfElementLocated(APPT_REASON_INPUT));
		scrollElementToCenter(input);
		input.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.DELETE);
		if (reason != null && !reason.isEmpty()) {
			input.sendKeys(reason);
		}
	}

	public String getApptReasonValue() {
		WebElement input = wait15.until(ExpectedConditions.visibilityOfElementLocated(APPT_REASON_INPUT));
		String val = input.getDomProperty("value");
		return val == null ? "" : val;
	}

	public void enterMinutes(String minutes) {
		WebElement input = wait15.until(ExpectedConditions.visibilityOfElementLocated(MINUTES_INPUT));
		scrollElementToCenter(input);
		input.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.DELETE);
		if (minutes != null && !minutes.isEmpty()) {
			input.sendKeys(minutes);
		}
	}

	public String getMinutesValue() {
		WebElement input = wait15.until(ExpectedConditions.visibilityOfElementLocated(MINUTES_INPUT));
		String val = input.getDomProperty("value");
		return val == null ? "" : val;
	}

	public void enterMaxPerShift(String shift) {
		WebElement input = wait15.until(ExpectedConditions.visibilityOfElementLocated(MAX_PER_SHIFT_INPUT));
		scrollElementToCenter(input);
		input.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.DELETE);
		if (shift != null && !shift.isEmpty()) {
			input.sendKeys(shift);
		}
	}

	public String getMaxPerShiftValue() {
		WebElement input = wait15.until(ExpectedConditions.visibilityOfElementLocated(MAX_PER_SHIFT_INPUT));
		String val = input.getDomProperty("value");
		return val == null ? "" : val;
	}

	public boolean isHtml5InputValid(By inputLocator) {
		for (int attempt = 0; attempt < 3; attempt++) {
			try {
				WebElement input = wait15.until(ExpectedConditions.presenceOfElementLocated(inputLocator));
				Object valid = jsExec.executeScript("return arguments[0].validity ? arguments[0].validity.valid : true;",
						input);
				return Boolean.TRUE.equals(valid);
			} catch (StaleElementReferenceException e) {
				if (attempt == 2) {
					return true;
				}
			}
		}
		return true;
	}

	public String getHtml5ValidationMessage(By inputLocator) {
		for (int attempt = 0; attempt < 3; attempt++) {
			try {
				WebElement input = wait15.until(ExpectedConditions.presenceOfElementLocated(inputLocator));
				Object msg = jsExec.executeScript("return arguments[0].validationMessage || '';", input);
				return msg == null ? "" : msg.toString().trim();
			} catch (StaleElementReferenceException e) {
				if (attempt == 2) {
					return "";
				}
			}
		}
		return "";
	}

	// =========================================================================
	// Ant Design Dropdown Helpers (Create & Copy Sections)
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
								"arguments[0].dispatchEvent(new MouseEvent('mousedown', {bubbles:true})); arguments[0].click();",
								box);
					}
				} else {
					jsExec.executeScript(
							"arguments[0].dispatchEvent(new MouseEvent('mousedown', {bubbles:true})); arguments[0].click();",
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

	public String openDropdownAndReadPopupText(String inputId) {
		openSelectAndGetOptionsLocator(inputId);
		WebElement popup = wait15.until(ExpectedConditions.visibilityOfElementLocated(VISIBLE_DROPDOWN));
		String text = popup.getText().trim();
		closeAnyOpenDropdown();
		return text;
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
				String text = (title != null && !title.trim().isEmpty()) ? title.trim() : opt.getText().trim();
				if (!text.isEmpty() && !isPlaceholderOption(text)) {
					values.add(text);
				}
			} catch (StaleElementReferenceException ignored) {
			}
		}
		closeAnyOpenDropdown();
		return values;
	}

	public List<String> searchInDropdownAndReadMatchingOptions(String inputId, String query) {
		By optLoc = openSelectAndGetOptionsLocator(inputId);
		WebElement input = wait15.until(ExpectedConditions.presenceOfElementLocated(By.id(inputId)));
		input.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.DELETE);
		input.sendKeys(query);

		waitWithSeconds(8).until(d -> {
			List<WebElement> opts = d.findElements(optLoc);
			if (opts.isEmpty()) {
				opts = d.findElements(VISIBLE_DROPDOWN_OPTIONS);
			}
			for (WebElement o : opts) {
				try {
					if (o.getText().toLowerCase().contains(query.toLowerCase())) {
						return true;
					}
				} catch (StaleElementReferenceException ignored) {
				}
			}
			return false;
		});

		List<WebElement> opts = pageDriver.findElements(optLoc);
		if (opts.isEmpty()) {
			opts = pageDriver.findElements(VISIBLE_DROPDOWN_OPTIONS);
		}
		List<String> matches = new ArrayList<>();
		for (WebElement o : opts) {
			try {
				String txt = o.getText().trim();
				if (!txt.isEmpty() && !isPlaceholderOption(txt)) {
					matches.add(txt);
				}
			} catch (StaleElementReferenceException ignored) {
			}
		}
		closeAnyOpenDropdown();
		return matches;
	}

	public Map<String, String> openColorDropdownAndReadColorsWithSwatches() {
		By optLoc = openSelectAndGetOptionsLocator("color");
		List<WebElement> opts = waitForDropdownOptions(optLoc, 10);
		Map<String, String> colorSwatches = new LinkedHashMap<>();
		for (WebElement opt : opts) {
			try {
				String name = opt.getText().trim();
				if (name.isEmpty() || isPlaceholderOption(name)) {
					continue;
				}
				List<WebElement> swatches = opt.findElements(By.cssSelector("span[style*='background']"));
				String bg = swatches.isEmpty() ? "" : swatches.get(0).getCssValue("background-color");
				colorSwatches.put(name, bg);
			} catch (StaleElementReferenceException ignored) {
			}
		}
		closeAnyOpenDropdown();
		return colorSwatches;
	}

	public String selectDropdownOption(String inputId, String targetText, boolean allowFirstFallback) {
		By optLoc = openSelectAndGetOptionsLocator(inputId);
		List<WebElement> inputEls = pageDriver.findElements(By.id(inputId));
		if (!inputEls.isEmpty() && targetText != null && !targetText.isEmpty()
				&& !"true".equalsIgnoreCase(inputEls.get(0).getDomProperty("readOnly"))) {
			WebElement input = inputEls.get(0);
			input.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.DELETE);
			input.sendKeys(targetText);
		}

		List<WebElement> opts = waitForDropdownOptions(optLoc, 10);
		if (opts.isEmpty()) {
			opts = waitForDropdownOptions(VISIBLE_DROPDOWN_OPTIONS, 5);
		}

		String chosen = clickMatchingOption(opts, targetText, allowFirstFallback);
		if (chosen.isEmpty() && targetText != null && !targetText.isEmpty()) {
			for (int i = 0; i < 40 && chosen.isEmpty(); i++) {
				pageDriver.switchTo().activeElement().sendKeys(Keys.ARROW_DOWN);
				chosen = clickMatchingOption(pageDriver.findElements(optLoc), targetText, false);
			}
		}
		if (chosen.isEmpty()) {
			closeAnyOpenDropdown();
		} else {
			waitForDropdownsClosed();
			waitForAntSpinnersToDisappear();
		}
		return chosen;
	}

	private String clickMatchingOption(List<WebElement> options, String targetText, boolean allowFirstFallback) {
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
		if (allowFirstFallback && firstValid != null) {
			jsExec.executeScript("arguments[0].click();", firstValid);
			return firstValidText;
		}
		return "";
	}

	private boolean isPlaceholderOption(String text) {
		String lower = text.trim().toLowerCase();
		return lower.equals("select one")
				|| lower.equals("select")
				|| lower.equals("select source location")
				|| lower.equals("select source physician/provider")
				|| lower.equals("select appt reason to copy")
				|| lower.equals("select a location first");
	}

	public String getSelectedDropdownText(String inputId) {
		List<WebElement> items = pageDriver.findElements(selectedItemById(inputId));
		if (items.isEmpty()) {
			return "";
		}
		String txt = items.get(0).getText().trim();
		return isPlaceholderOption(txt) ? "" : txt;
	}

	public void waitForSourceApptReasonEnabled() {
		By wrapper = By.xpath("//main//input[@id='sourceApptReason']/ancestor::div[contains(@class,'ant-select')][1]");
		wait15.until(d -> {
			List<WebElement> els = d.findElements(wrapper);
			if (els.isEmpty()) {
				return false;
			}
			String cls = els.get(0).getDomAttribute("class");
			return cls != null && !cls.contains("ant-select-disabled");
		});
	}

	// =========================================================================
	// Create & Copy Actions + Validation Readers
	// =========================================================================

	public void clickSubmitOnCreate() {
		lastToast = "";
		scrollAndClick(SUBMIT_BTN);
		waitForPostSubmitState();
	}

	private void waitForPostSubmitState() {
		boolean hasHtml5Invalid = !isHtml5InputValid(MINUTES_INPUT) || !isHtml5InputValid(MAX_PER_SHIFT_INPUT);
		if (hasHtml5Invalid) {
			return;
		}
		try {
			waitWithSeconds(12).until(d -> {
				String t = readVisibleToasts();
				if (!t.isEmpty()) {
					lastToast = t;
					return true;
				}
				return !getAllVisibleFieldErrors().isEmpty();
			});
		} catch (TimeoutException ignored) {
		}
		if (lastToast.isEmpty()) {
			lastToast = readVisibleToasts();
		}
		waitForAntSpinnersToDisappear();
	}

	public void clickClear() {
		lastToast = "";
		scrollAndClick(CLEAR_BTN);
		waitForAntSpinnersToDisappear();
	}

	public void clickCancel() {
		lastToast = "";
		String beforeUrl = pageDriver.getCurrentUrl();
		scrollAndClick(CANCEL_BTN);
		wait15.until(d -> !d.getCurrentUrl().equals(beforeUrl));
		waitForPageReady();
	}

	public void clickCopy() {
		lastToast = "";
		scrollAndClick(COPY_BTN);
		lastToast = waitForToastMessage(10);
		waitForAntSpinnersToDisappear();
	}

	public void clickCopyAll() {
		lastToast = "";
		scrollAndClick(COPY_ALL_BTN);
		lastToast = waitForToastMessage(10);
		waitForAntSpinnersToDisappear();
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
		for (WebElement el : pageDriver.findElements(TOAST_NOTICES)) {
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

	public String getLastAlertText() {
		return lastAlertText;
	}

	public boolean isCreationSuccessToast() {
		String t = lastToast.toLowerCase();
		return t.contains("created") || t.contains("success");
	}

	public boolean isCopySuccessToast() {
		String t = lastToast.toLowerCase();
		return t.contains("copied") && !t.contains("please select");
	}

	public boolean isModifySuccessToast() {
		String t = lastToast.toLowerCase();
		return t.contains("modified") || t.contains("updated") || t.contains("success");
	}

	public boolean isDeleteSuccessToast() {
		String t = lastToast.toLowerCase();
		return t.contains("deleted") || t.contains("success");
	}

	// =========================================================================
	// Search Page Helpers (Table, Color Indicator, Pagination, Modify Lookup)
	// =========================================================================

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
		List<String> rows = new ArrayList<>();
		for (WebElement tr : pageDriver.findElements(TABLE_ROWS)) {
			try {
				rows.add(tr.getText().replaceAll("\\s+", " ").trim());
			} catch (StaleElementReferenceException ignored) {
			}
		}
		return rows;
	}

	public Map<String, String> findRecordInSearchTable(String reasonText, int maxPages) {
		openFreshSearchPage();
		for (int page = 1; page <= maxPages; page++) {
			List<WebElement> rows = pageDriver.findElements(TABLE_ROWS);
			for (WebElement row : rows) {
				try {
					List<WebElement> cells = row.findElements(By.tagName("td"));
					if (cells.size() >= 7 && cells.get(3).getText().trim().equalsIgnoreCase(reasonText.trim())) {
						return extractRowData(cells);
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

	private Map<String, String> extractRowData(List<WebElement> cells) {
		Map<String, String> data = new LinkedHashMap<>();
		data.put("apptTimeNo", cells.get(0).getText().trim());
		data.put("provider", cells.get(1).getText().trim());
		data.put("location", cells.get(2).getText().trim());
		data.put("reason", cells.get(3).getText().trim());
		data.put("minutes", cells.get(4).getText().trim());
		data.put("shift", cells.get(5).getText().trim());
		data.put("color", cells.get(6).getText().trim());
		List<WebElement> swatches = cells.get(6).findElements(By.cssSelector("span[style*='background']"));
		data.put("colorSwatchBg", swatches.isEmpty() ? "" : swatches.get(0).getCssValue("background-color"));
		return data;
	}

	public boolean clickModifyForReason(String reasonText, int maxPages) {
		openFreshSearchPage();
		for (int page = 1; page <= maxPages; page++) {
			List<WebElement> rows = pageDriver.findElements(TABLE_ROWS);
			for (WebElement row : rows) {
				try {
					List<WebElement> cells = row.findElements(By.tagName("td"));
					if (cells.size() >= 8 && cells.get(3).getText().trim().equalsIgnoreCase(reasonText.trim())) {
						WebElement modBtn = row.findElement(
								By.xpath(".//button[contains(normalize-space(),'Modify')]"));
						scrollElementToCenter(modBtn);
						jsExec.executeScript("arguments[0].click();", modBtn);
						waitForModifyPageLoaded();
						return true;
					}
				} catch (StaleElementReferenceException ignored) {
				}
			}
			if (!goToNextSearchPageIfAvailable()) {
				break;
			}
		}
		return false;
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
			String nowPage = getActivePaginationPage();
			return !nowPage.isEmpty() && !nowPage.equals(pageBefore);
		});
		waitForAntSpinnersToDisappear();
		// Wait briefly for table rows to refresh if page changed
		try {
			waitWithSeconds(5).until(d -> {
				List<String> rows = getCurrentPageRowTexts();
				return !rows.isEmpty() && !rows.get(0).equals(firstRowBefore);
			});
		} catch (TimeoutException ignored) {
		}
		return true;
	}

	// =========================================================================
	// Modify & Review Page Helpers
	// =========================================================================

	public void waitForModifyPageLoaded() {
		waitForPageReady();
		wait15.until(ExpectedConditions.visibilityOfElementLocated(MODIFY_HEADING));
		wait15.until(ExpectedConditions.visibilityOfElementLocated(MODIFY_MINUTES_INPUT));
		wait15.until(ExpectedConditions.visibilityOfElementLocated(SUBMIT_BTN));
		waitForAntSpinnersToDisappear();
	}

	public Map<String, String> readModifyFormValues() {
		waitForModifyPageLoaded();
		Map<String, String> values = new LinkedHashMap<>();
		List<WebElement> selects = pageDriver.findElements(MODIFY_SELECT_BOXES);
		values.put("location", selects.size() > 0 ? readSelectorDisplayText(selects.get(0)) : "");
		values.put("provider", selects.size() > 1 ? readSelectorDisplayText(selects.get(1)) : "");
		values.put("reason", selects.size() > 2 ? readSelectorDisplayText(selects.get(2)) : "");
		values.put("color", selects.size() > 3 ? readSelectorDisplayText(selects.get(3)) : "");
		String minVal = pageDriver.findElement(MODIFY_MINUTES_INPUT).getDomProperty("value");
		String shiftVal = pageDriver.findElement(MODIFY_SHIFT_INPUT).getDomProperty("value");
		values.put("minutes", minVal == null ? "" : minVal.trim());
		values.put("shift", shiftVal == null ? "" : shiftVal.trim());
		return values;
	}

	private String readSelectorDisplayText(WebElement selector) {
		List<WebElement> items = selector.findElements(By.cssSelector(".ant-select-selection-item"));
		if (items.isEmpty()) {
			return "";
		}
		String txt = items.get(0).getText().trim();
		return isPlaceholderOption(txt) ? "" : txt;
	}

	public void updateModifyMinutesAndShift(String minutes, String shift) {
		WebElement minEl = wait15.until(ExpectedConditions.visibilityOfElementLocated(MODIFY_MINUTES_INPUT));
		scrollElementToCenter(minEl);
		minEl.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.DELETE);
		minEl.sendKeys(minutes);

		WebElement shiftEl = wait15.until(ExpectedConditions.visibilityOfElementLocated(MODIFY_SHIFT_INPUT));
		scrollElementToCenter(shiftEl);
		shiftEl.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.DELETE);
		shiftEl.sendKeys(shift);
	}

	public void clickSubmitOnModifyToOpenReview() {
		scrollAndClick(SUBMIT_BTN);
		wait15.until(ExpectedConditions.visibilityOfElementLocated(REVIEW_BANNER));
		wait15.until(ExpectedConditions.visibilityOfElementLocated(CONFIRM_AND_SAVE_BTN));
	}

	public String getReviewPageText() {
		wait15.until(ExpectedConditions.visibilityOfElementLocated(REVIEW_BANNER));
		return wait15.until(ExpectedConditions.visibilityOfElementLocated(By.tagName("main"))).getText();
	}

	public boolean areReviewActionButtonsDisplayed() {
		return isVisible(REVIEW_MODIFY_BTN) && isVisible(CANCEL_BTN) && isVisible(CONFIRM_AND_SAVE_BTN);
	}

	public void clickModifyOnReviewPage() {
		scrollAndClick(REVIEW_MODIFY_BTN);
		waitForModifyPageLoaded();
	}

	public void clickConfirmAndSaveOnReviewPage() {
		lastToast = "";
		scrollAndClick(CONFIRM_AND_SAVE_BTN);
		wait15.until(ExpectedConditions.urlContains("/physician/appointment-times/search"));
		lastToast = waitForToastMessage(8);
		waitForSearchPageLoaded();
	}

	public void clickCancelOnReviewPage() {
		scrollAndClick(CANCEL_BTN);
		wait15.until(ExpectedConditions.urlContains("/physician/appointment-times/search"));
		waitForSearchPageLoaded();
	}

	public boolean isDeleteButtonDisplayedAndEnabled() {
		List<WebElement> btns = pageDriver.findElements(DELETE_BTN);
		return !btns.isEmpty() && btns.get(0).isDisplayed() && btns.get(0).isEnabled();
	}

	public void clickDeleteAndConfirm() {
		lastToast = "";
		lastAlertText = "";
		scrollAndClick(DELETE_BTN);
		Alert alert = wait15.until(ExpectedConditions.alertIsPresent());
		lastAlertText = alert.getText();
		alert.accept();
		wait15.until(ExpectedConditions.urlContains("/physician/appointment-times/search"));
		lastToast = waitForToastMessage(8);
		waitForSearchPageLoaded();
	}

	// =========================================================================
	// High-Level Composite Workflows & Cleanup Helpers
	// =========================================================================

	public Map<String, String> createSyntheticRecord(
			String location, String provider, String minutes, String shift, String color) {
		openFreshCreatePage();
		String chosenLoc = selectDropdownOption("locid", location, true);
		String chosenProv = selectDropdownOption("doid", provider, true);
		String reason = generateSyntheticReason();
		enterApptReason(reason);
		enterMinutes(minutes);
		enterMaxPerShift(shift);
		String chosenColor = selectDropdownOption("color", color, true);
		clickSubmitOnCreate();

		Map<String, String> rec = new LinkedHashMap<>();
		rec.put("location", chosenLoc);
		rec.put("provider", chosenProv);
		rec.put("reason", reason);
		rec.put("minutes", minutes);
		rec.put("shift", shift);
		rec.put("color", chosenColor);
		return rec;
	}

	public void deleteAllMatchingReasonsSafely(List<String> reasons) {
		if (reasons == null || reasons.isEmpty()) {
			return;
		}
		for (String reason : new ArrayList<>(reasons)) {
			if (reason == null || reason.trim().isEmpty()) {
				continue;
			}
			// Delete up to 3 occurrences in case duplicates or copies were created
			for (int attempt = 0; attempt < 3; attempt++) {
				try {
					if (!clickModifyForReason(reason, 3)) {
						break;
					}
					clickDeleteAndConfirm();
				} catch (Exception ignored) {
					break;
				}
			}
		}
	}

	// =========================================================================
	// DataFaker Synthetic Data Generators (HIPAA Safe - Zero Real PII)
	// =========================================================================

	/**
	 * Generates a unique synthetic Appt Reason using DataFaker + a timestamp/sequence token,
	 * strictly capped at 32 characters (matching #apptrsn maxlength="32") so repeated or
	 * parallel test runs never collide with duplicate-reason checks (TC043).
	 */
	public String generateSyntheticReason() {
		String raw = FAKER.medical().symptoms().replaceAll("[^A-Za-z0-9 ]", "").trim();
		if (raw.length() > 12) {
			raw = raw.substring(0, 12).trim();
		}
		if (raw.isEmpty()) {
			raw = "Consult";
		}
		long timeSlice = System.currentTimeMillis() % 1_679_616L; // 4-char base36 window
		int seq = REASON_SEQ.incrementAndGet() % 1296;            // 2-char base36 sequence
		String uniqueToken = String.format("%4s%2s",
				Long.toString(timeSlice, 36).toUpperCase(Locale.ROOT),
				Integer.toString(seq, 36).toUpperCase(Locale.ROOT)).replace(' ', '0');
		String reason = "PAT " + raw + " " + uniqueToken;
		return reason.length() > 32 ? reason.substring(0, 32).trim() : reason;
	}

	public String generateValidMinutes() {
		int[] standardSlots = { 10, 15, 20, 25, 30, 45, 60 };
		return String.valueOf(standardSlots[FAKER.number().numberBetween(0, standardSlots.length)]);
	}

	public String generateValidMaxPerShift() {
		return String.valueOf(FAKER.number().numberBetween(2, 15));
	}
}
