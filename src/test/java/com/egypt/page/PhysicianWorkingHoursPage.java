package com.egypt.page;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.PageFactory;

import com.egypt.utills.BaseClass;
import com.egypt.utills.ConfigReader;
import com.egypt.utills.TestDataGenerator;

import net.datafaker.Faker;

/**
 * Page Object for Practice Details > Physician Working Hours (Create, Search, Modify modal)
 * and Schedule Appointment availability verification.
 * Uses BaseClass Explicit & FluentWait helpers exclusively (zero Thread.sleep) for CI/CD reliability.
 */
public class PhysicianWorkingHoursPage extends BaseClass {

	private static final Faker FAKER = new Faker(Locale.ENGLISH);
	public static final DateTimeFormatter UI_DATE_FMT = DateTimeFormatter.ofPattern("MM/dd/yyyy");
	public static final DateTimeFormatter ISO_DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

	// ---------- Navigation Locators ----------
	private static final By PRACTICE_DETAILS_MENU = By.xpath(
			"//span[@class='sidebar-label' and normalize-space()='Practice Details']");
	private static final By PWH_CREATE_MENU = By.xpath(
			"//a[contains(@class,'submenu-item') and contains(@href,'/physician/working-hours/create')]");
	private static final By PWH_SEARCH_MENU = By.xpath(
			"//a[contains(@href,'/physician/working-hours/search')]");

	// ---------- Page Headers & Modals ----------
	private static final By CREATE_HEADER = By.xpath(
			"//main//h2[contains(normalize-space(),'Physician Working Hours')]");
	private static final By SEARCH_HEADER = By.xpath(
			"//main//h2[contains(normalize-space(),'Search Physician Working Hours')]");
	private static final By MODIFY_MODAL = By.xpath(
			"//div[contains(@class,'ant-modal-content')][.//div[contains(@class,'ant-modal-title') and contains(normalize-space(),'Modify Physician Working Hours')]]");

	// ---------- Buttons ----------
	private static final By CREATE_SAVE_BTN = By.xpath(
			"//main//button[@type='submit' and normalize-space()='Save'] | //main//button[normalize-space()='Save']");
	private static final By CREATE_RESET_BTN = By.xpath(
			"//main//button[normalize-space()='Reset']");
	private static final By CREATE_BACK_BTN = By.xpath(
			"//main//button[normalize-space()='Back']");
	private static final By MODAL_SAVE_BTN = By.xpath(
			"//div[contains(@class,'ant-modal-content')]//button[normalize-space()='Submit' or normalize-space()='Save']");
	private static final By MODAL_CANCEL_BTN = By.xpath(
			"//div[contains(@class,'ant-modal-content')]//button[normalize-space()='Cancel']");

	// ---------- Ant Design Controls ----------
	private static final By VISIBLE_DROPDOWN_OPTIONS = By.xpath(
			"(//div[contains(@class,'ant-select-dropdown') and not(contains(@class,'ant-select-dropdown-hidden'))])[last()]//div[contains(@class,'ant-select-item-option')]");
	private static final By OPEN_DATE_POPUP = By.xpath(
			"//div[contains(@class,'ant-picker-dropdown') and not(contains(@class,'ant-picker-dropdown-hidden'))]");
	private static final By ALL_FIELD_ERRORS = By.xpath(
			"//div[contains(@class,'ant-form-item-explain-error')][normalize-space()!='']");

	// ---------- Search Table & Pagination ----------
	private static final By TABLE_HEADERS = By.xpath("//main//table//thead//th");
	private static final By TABLE_ROWS = By.xpath("//main//tr[contains(@class,'ant-table-row')]");
	private static final By EMPTY_TABLE = By.xpath(
			"//main//*[contains(@class,'ant-empty-description') or normalize-space()='No data']");
	private static final By PAGINATION_CONTAINER = By.xpath("//main//ul[contains(@class,'ant-pagination')]");
	private static final By PAGINATION_NEXT = By.xpath(
			"//main//li[contains(@class,'ant-pagination-next') and not(contains(@class,'ant-pagination-disabled'))]/button");
	private static final By PAGINATION_ACTIVE = By.xpath(
			"//main//li[contains(@class,'ant-pagination-item-active')]");

	private final WebDriver pageDriver;
	private String lastToast = "";
	private boolean lastDatePreventedByCalendar = false;

	public PhysicianWorkingHoursPage(WebDriver driver) {
		if (driver == null) {
			throw new IllegalArgumentException("WebDriver is NULL. Initialize driver before creating PhysicianWorkingHoursPage.");
		}
		this.pageDriver = driver;
		PageFactory.initElements(driver, this);
	}

	private String baseUrl() {
		return ConfigReader.get("app.url").replaceAll("/$", "");
	}

	private boolean isVisible(By locator) {
		List<WebElement> els = pageDriver.findElements(locator);
		if (els.isEmpty()) {
			return false;
		}
		try {
			return displayedMethod(els.get(0));
		} catch (StaleElementReferenceException e) {
			return false;
		}
	}

	private String activeScopeXpath() {
		return isModifyModalOpen()
				? "//div[contains(@class,'ant-modal-content')]"
				: "//main";
	}

	private void waitForDropdownsClosed() {
		try {
			explicitWaitDriver(3).until(d -> d.findElements(By.xpath(
					"//div[contains(@class,'ant-select-dropdown') and not(contains(@class,'ant-select-dropdown-hidden'))]"))
					.isEmpty());
		} catch (Exception ignored) {
		}
	}

	private void waitForDatePopupsClosed() {
		try {
			explicitWaitDriver(2).until(d -> d.findElements(OPEN_DATE_POPUP).isEmpty());
		} catch (Exception ignored) {
		}
	}

	// ---------------- Login & Navigation ----------------

	public void loginAndOpenPracticeDetails() {
		LoginPage loginPage = new LoginPage(pageDriver);
		goToUrl(ConfigReader.get("app.url"));
		waitForPageReady();
		if (getApplnUrl().toLowerCase().contains("login") || isVisible(By.id("loginNm"))) {
			loginPage.enterUsername(ConfigReader.get("staff.username"));
			loginPage.enterPassword(ConfigReader.get("staff.password"));
			loginPage.clickBtn();
			explicitWaitDriver(Integer.parseInt(ConfigReader.get("wait.login")))
					.until(d -> !d.getCurrentUrl().toLowerCase().contains("login")
							&& !d.findElements(PRACTICE_DETAILS_MENU).isEmpty());
		}
		waitForPageReady();
		if (!isVisible(PWH_CREATE_MENU)) {
			safeClickLocator(PRACTICE_DETAILS_MENU);
			waitForVisibleLocator(PWH_CREATE_MENU);
		}
	}

	public void clickPhysicianWorkingHrsMenu() {
		waitForPageReady();
		if (!isVisible(PWH_CREATE_MENU)) {
			safeClickLocator(PRACTICE_DETAILS_MENU);
			waitForVisibleLocator(PWH_CREATE_MENU);
		}
		safeClickLocator(PWH_CREATE_MENU);
		waitForPageReady();
		waitUntilFluent(d -> isCreatePageDisplayed() && isVisible(By.id("oid")));
	}

	public void openCreatePage() {
		waitForPageReady();
		if (isModifyModalOpen()) {
			closeModifyModalIfOpen();
		}
		if (!isCreatePageDisplayed() || !isVisible(By.id("oid"))) {
			goToUrl(baseUrl() + "/physician/working-hours/create");
			waitForPageReady();
		}
		waitUntilFluent(d -> isCreatePageDisplayed() && isVisible(By.id("oid")));
		waitForAntSpinnersToDisappear();
	}

	public void openFreshCreatePage() {
		waitForPageReady();
		goToUrl(baseUrl() + "/physician/working-hours/create");
		waitForPageReady();
		waitUntilFluent(d -> isCreatePageDisplayed() && isVisible(By.id("oid")));
		waitForAntSpinnersToDisappear();
	}

	public void openSearchPage() {
		waitForPageReady();
		if (!isSearchPageDisplayed()) {
			if (isVisible(PWH_SEARCH_MENU)) {
				safeClickLocator(PWH_SEARCH_MENU);
			} else {
				goToUrl(baseUrl() + "/physician/working-hours/search");
			}
			waitForPageReady();
		}
		waitUntilFluent(d -> isSearchPageDisplayed() && isVisible(By.id("doid")));
		waitForAntSpinnersToDisappear();
	}

	public boolean isCreatePageDisplayed() {
		return getApplnUrl().toLowerCase().contains("/physician/working-hours/create")
				|| (isVisible(CREATE_HEADER) && isVisible(By.id("oid")));
	}

	public boolean isSearchPageDisplayed() {
		return getApplnUrl().toLowerCase().contains("/physician/working-hours/search")
				|| isVisible(SEARCH_HEADER);
	}

	public boolean isModifyModalOpen() {
		return isVisible(MODIFY_MODAL);
	}

	public void closeModifyModalIfOpen() {
		if (isModifyModalOpen() && isVisible(MODAL_CANCEL_BTN)) {
			safeClickLocator(MODAL_CANCEL_BTN);
			try {
				explicitWaitDriver(5).until(d -> !isModifyModalOpen());
			} catch (Exception ignored) {
			}
		}
	}

	public boolean isCreateFormLoadedWithAllFieldsAndButtons() {
		String[] requiredIds = {
				"oid", "doid", "availableDateFrom", "availableDateTo",
				"startHr", "startMin", "startAmpm",
				"endHr", "endMin", "endAmpm",
				"lunchFromHr", "lunchToHr", "lunchRepFromHr", "lunchRepToHr",
				"status", "reason", "remarks"
		};
		for (String id : requiredIds) {
			if (pageDriver.findElements(By.id(id)).isEmpty()) {
				return false;
			}
		}
		return isVisible(CREATE_SAVE_BTN)
				&& isVisible(CREATE_RESET_BTN)
				&& isVisible(CREATE_BACK_BTN)
				&& getDisplayedDayLabels().size() == 7;
	}

	// ---------------- Dropdown Helpers ----------------

	public String mapDropdownLabelToId(String labelName) {
		String key = labelName == null ? "" : labelName.trim().toLowerCase();
		if (key.contains("location")) {
			return "oid";
		}
		if (key.contains("physician") || key.contains("provider")) {
			return "doid";
		}
		if (key.contains("status")) {
			return "status";
		}
		if (key.contains("reason")) {
			return "reason";
		}
		throw new IllegalArgumentException("Unsupported dropdown label: " + labelName);
	}

	private By selectBoxById(String id) {
		return By.xpath(activeScopeXpath() + "//input[@id='" + id + "']/ancestor::div[contains(@class,'ant-select-selector')]");
	}

	private By selectedItemById(String id) {
		return By.xpath(activeScopeXpath() + "//input[@id='" + id + "']/ancestor::div[contains(@class,'ant-select-selector')]//span[contains(@class,'ant-select-selection-item')]");
	}

	private By openDropdownAndGetOptionsLocator(String id) {
		waitForDropdownsClosed();
		waitForAntSpinnersToDisappear();
		By boxLoc = selectBoxById(id);
		WebElement box = null;
		for (int attempt = 0; attempt < 3; attempt++) {
			try {
				box = waitForVisibleLocator(boxLoc);
				scrollElementToCenter(box);
				try {
					waitForClickableLocator(boxLoc).click();
				} catch (Exception e) {
					WebElement freshBox = waitForVisibleLocator(boxLoc);
					((JavascriptExecutor) pageDriver).executeScript(
							"arguments[0].dispatchEvent(new MouseEvent('mousedown', {bubbles:true})); arguments[0].click();",
							freshBox);
				}
				By scopedOptions = VISIBLE_DROPDOWN_OPTIONS;
				List<WebElement> inputs = waitForVisibleLocator(boxLoc).findElements(By.xpath(".//input[@aria-controls]"));
				if (!inputs.isEmpty()) {
					String listId = inputs.get(0).getDomAttribute("aria-controls");
					if (listId != null && !listId.isEmpty()) {
						scopedOptions = By.xpath("//*[@id='" + listId
								+ "']/ancestor::div[contains(@class,'ant-select-dropdown')][1]//div[contains(@class,'ant-select-item-option')]");
					}
				}
				return scopedOptions;
			} catch (StaleElementReferenceException e) {
				if (attempt == 2) {
					throw e;
				}
				waitForAntSpinnersToDisappear();
			}
		}
		return VISIBLE_DROPDOWN_OPTIONS;
	}

	public List<String> openDropdownAndReadOptions(String id) {
		By optLoc = openDropdownAndGetOptionsLocator(id);
		List<WebElement> opts = waitForDropdownOptions(optLoc, 8);
		if (opts.isEmpty()) {
			opts = waitForDropdownOptions(VISIBLE_DROPDOWN_OPTIONS, 5);
		}
		List<String> values = new ArrayList<>();
		for (WebElement opt : opts) {
			try {
				String title = opt.getDomAttribute("title");
				String txt = (title != null && !title.trim().isEmpty()) ? title.trim() : opt.getText().trim();
				if (!txt.isEmpty()) {
					values.add(txt);
				}
			} catch (StaleElementReferenceException ignored) {
			}
		}
		pageDriver.switchTo().activeElement().sendKeys(Keys.ESCAPE);
		waitForDropdownsClosed();
		return values;
	}

	public String selectDropdownById(String id, String targetText, boolean allowFallback) {
		By optLoc = openDropdownAndGetOptionsLocator(id);

		// If searchable select and targetText provided, type to filter (with stale-element retry)
		By inputLoc = By.xpath(activeScopeXpath() + "//input[@id='" + id + "']");
		for (int attempt = 0; attempt < 2; attempt++) {
			try {
				List<WebElement> inputEls = pageDriver.findElements(inputLoc);
				if (!inputEls.isEmpty() && targetText != null && !targetText.isEmpty()
						&& !"true".equalsIgnoreCase(getDomProperty(inputEls.get(0), "readOnly"))) {
					WebElement input = inputEls.get(0);
					input.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.DELETE);
					input.sendKeys(targetText);
				}
				break;
			} catch (StaleElementReferenceException ignored) {
				waitForAntSpinnersToDisappear();
			}
		}

		List<WebElement> opts = waitForDropdownOptions(optLoc, 8);
		if (opts.isEmpty()) {
			opts = waitForDropdownOptions(VISIBLE_DROPDOWN_OPTIONS, 5);
		}

		String chosen = clickMatchingOption(opts, targetText, false);
		if (chosen.isEmpty() && targetText != null && !targetText.isEmpty()) {
			for (int i = 0; i < 65 && chosen.isEmpty(); i++) {
				pageDriver.switchTo().activeElement().sendKeys(Keys.ARROW_DOWN);
				chosen = clickMatchingOption(pageDriver.findElements(optLoc), targetText, false);
			}
		}
		if (chosen.isEmpty() && allowFallback) {
			chosen = clickMatchingOption(pageDriver.findElements(optLoc), "", true);
		}
		if (chosen.isEmpty()) {
			pageDriver.switchTo().activeElement().sendKeys(Keys.ESCAPE);
		}
		waitForDropdownsClosed();
		waitForAntSpinnersToDisappear();
		return chosen;
	}

	public String selectDropdownByIndex(String id, int index) {
		By optLoc = openDropdownAndGetOptionsLocator(id);
		List<WebElement> opts = waitForDropdownOptions(optLoc, 8);
		if (opts.isEmpty()) {
			opts = waitForDropdownOptions(VISIBLE_DROPDOWN_OPTIONS, 5);
		}
		int validIdx = 0;
		WebElement lastValid = null;
		String lastValidText = "";
		for (WebElement opt : opts) {
			try {
				String title = opt.getDomAttribute("title");
				String txt = (title != null && !title.trim().isEmpty()) ? title.trim() : opt.getText().trim();
				if (txt.isEmpty() || txt.equalsIgnoreCase("Select One") || txt.equalsIgnoreCase("Select")) {
					continue;
				}
				lastValid = opt;
				lastValidText = txt;
				if (validIdx == index) {
					jsClick(opt);
					waitForDropdownsClosed();
					waitForAntSpinnersToDisappear();
					return txt;
				}
				validIdx++;
			} catch (StaleElementReferenceException ignored) {
			}
		}
		if (lastValid != null) {
			jsClick(lastValid);
			waitForDropdownsClosed();
			waitForAntSpinnersToDisappear();
			return lastValidText;
		}
		pageDriver.switchTo().activeElement().sendKeys(Keys.ESCAPE);
		waitForDropdownsClosed();
		return "";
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
				if (txt.isEmpty() || txt.equalsIgnoreCase("Select One") || txt.equalsIgnoreCase("Select")) {
					continue;
				}
				if (firstValid == null) {
					firstValid = opt;
					firstValidText = txt;
				}
				if (targetText != null && !targetText.isEmpty()) {
					if (txt.equalsIgnoreCase(targetText)) {
						jsClick(opt);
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
			jsClick(containsMatch);
			return containsText;
		}
		if (allowFallback && firstValid != null) {
			jsClick(firstValid);
			return firstValidText;
		}
		return "";
	}

	public String getSelectedDropdownText(String id) {
		List<WebElement> items = pageDriver.findElements(selectedItemById(id));
		if (items.isEmpty()) {
			return "";
		}
		String txt = items.get(0).getText().trim();
		return (txt.equalsIgnoreCase("Select One") || txt.equalsIgnoreCase("Select")) ? "" : txt;
	}

	// ---------------- Days of Week ----------------

	public List<String> getDisplayedDayLabels() {
		List<String> days = new ArrayList<>();
		By loc = By.xpath(activeScopeXpath() + "//label[contains(@class,'ant-checkbox-wrapper')]");
		for (WebElement el : pageDriver.findElements(loc)) {
			String txt = el.getText().trim();
			if (!txt.isEmpty()) {
				days.add(txt);
			}
		}
		return days;
	}

	public void uncheckAllDays() {
		waitForAntSpinnersToDisappear();
		By checkedLoc = By.xpath(activeScopeXpath() + "//label[contains(@class,'ant-checkbox-wrapper-checked')]");
		for (int attempt = 0; attempt < 12; attempt++) {
			List<WebElement> checked = pageDriver.findElements(checkedLoc);
			if (checked.isEmpty()) {
				break;
			}
			try {
				WebElement el = checked.get(0);
				scrollElementToCenter(el);
				jsClick(el);
			} catch (StaleElementReferenceException ignored) {
				// Re-query on next iteration after React re-render
			}
		}
	}

	public void selectDays(List<String> dayNames) {
		waitForAntSpinnersToDisappear();
		for (String day : dayNames) {
			By dayLoc = By.xpath(activeScopeXpath()
					+ "//label[contains(@class,'ant-checkbox-wrapper')][normalize-space()='" + day
					+ "' or .//span[normalize-space()='" + day + "']]");
			for (int attempt = 0; attempt < 3; attempt++) {
				try {
					WebElement cb = waitForVisibleLocator(dayLoc);
					String cls = cb.getDomAttribute("class");
					if (cls == null || !cls.contains("ant-checkbox-wrapper-checked")) {
						scrollElementToCenter(cb);
						jsClick(cb);
					}
					break;
				} catch (StaleElementReferenceException ignored) {
				}
			}
		}
	}

	public boolean isDaySelected(String dayName) {
		By dayLoc = By.xpath(activeScopeXpath()
				+ "//label[contains(@class,'ant-checkbox-wrapper')][normalize-space()='" + dayName + "']");
		List<WebElement> els = pageDriver.findElements(dayLoc);
		if (els.isEmpty()) {
			return false;
		}
		String cls = els.get(0).getDomAttribute("class");
		return cls != null && cls.contains("ant-checkbox-wrapper-checked");
	}

	public int getSelectedDayCount() {
		By checkedLoc = By.xpath(activeScopeXpath() + "//label[contains(@class,'ant-checkbox-wrapper-checked')]");
		return pageDriver.findElements(checkedLoc).size();
	}

	public String dayNameFor(LocalDate date) {
		DayOfWeek dow = date.getDayOfWeek();
		String name = dow.name().toLowerCase(Locale.ENGLISH);
		return Character.toUpperCase(name.charAt(0)) + name.substring(1);
	}

	// ---------------- Date Pickers (MM/dd/yyyy) ----------------

	public void enterDate(String id, LocalDate date) {
		lastDatePreventedByCalendar = false;
		String uiText = date.format(UI_DATE_FMT);
		String isoTitle = date.format(ISO_DATE_FMT);
		By inputLoc = By.xpath(activeScopeXpath() + "//input[@id='" + id + "']");
		WebElement input = waitForVisibleLocator(inputLoc);
		scrollElementToCenter(input);
		safeTypeLocator(inputLoc, uiText);

		By exactCell = By.xpath(
				"//div[contains(@class,'ant-picker-dropdown') and not(contains(@class,'ant-picker-dropdown-hidden'))]//td[contains(@class,'ant-picker-cell') and @title='"
						+ isoTitle + "']");
		try {
			WebElement cell = explicitWaitDriver(3).until(d -> {
				List<WebElement> list = d.findElements(exactCell);
				return list.isEmpty() ? null : list.get(0);
			});
			String cellCls = cell.getDomAttribute("class");
			if (cellCls != null && cellCls.contains("ant-picker-cell-disabled")) {
				lastDatePreventedByCalendar = true;
				input.sendKeys(Keys.ESCAPE);
				waitForDatePopupsClosed();
				return;
			}
			jsClick(cell);
		} catch (Exception ignored) {
			input.sendKeys(Keys.TAB);
		}
		waitForDatePopupsClosed();
	}

	public String getDateValue(String id) {
		By inputLoc = By.xpath(activeScopeXpath() + "//input[@id='" + id + "']");
		List<WebElement> els = pageDriver.findElements(inputLoc);
		if (els.isEmpty()) {
			return "";
		}
		String v = getDomProperty(els.get(0), "value");
		return v == null ? "" : v.trim();
	}

	public boolean wasLastDatePreventedByCalendar() {
		return lastDatePreventedByCalendar;
	}

	// ---------------- Time Selectors ----------------

	public void selectTime(String prefix, String hr, String min, String ampm) {
		selectDropdownById(prefix + "Hr", hr, false);
		selectDropdownById(prefix + "Min", min, false);
		selectDropdownById(prefix + "Ampm", ampm, false);
	}

	public String getSelectedTime(String prefix) {
		String hr = getSelectedDropdownText(prefix + "Hr");
		String min = getSelectedDropdownText(prefix + "Min");
		String ampm = getSelectedDropdownText(prefix + "Ampm");
		if (hr.isEmpty() && min.isEmpty() && ampm.isEmpty()) {
			return "";
		}
		return hr + ":" + min + " " + ampm;
	}

	// ---------------- Remarks ----------------

	public void enterRemarks(String text) {
		By loc = By.xpath(activeScopeXpath() + "//textarea[@id='remarks']");
		waitForVisibleLocator(loc);
		safeTypeLocator(loc, text);
	}

	public String getRemarks() {
		By loc = By.xpath(activeScopeXpath() + "//textarea[@id='remarks']");
		List<WebElement> els = pageDriver.findElements(loc);
		if (els.isEmpty()) {
			return "";
		}
		String v = getDomProperty(els.get(0), "value");
		return v == null ? "" : v;
	}

	// ---------------- Save / Reset / Validations ----------------

	public void clickSave() {
		lastToast = "";
		boolean wasModal = isModifyModalOpen();
		By targetBtn = wasModal ? MODAL_SAVE_BTN : CREATE_SAVE_BTN;
		safeClickLocator(targetBtn);
		// Wait briefly for either inline validation errors or a toast / spinner settle
		if (getVisibleFieldErrorCount() == 0) {
			lastToast = waitForToastMessage(8);
		}
		waitForAntSpinnersToDisappear();
		if (wasModal && isSuccessToastDisplayed()) {
			try {
				explicitWaitDriver(5).until(d -> !isModifyModalOpen());
			} catch (Exception ignored) {
			}
		}
	}

	public void clickReset() {
		lastToast = "";
		safeClickLocator(CREATE_RESET_BTN);
		waitForAntSpinnersToDisappear();
	}

	public int getVisibleFieldErrorCount() {
		int count = 0;
		for (WebElement e : pageDriver.findElements(ALL_FIELD_ERRORS)) {
			try {
				if (displayedMethod(e) && !e.getText().trim().isEmpty()) {
					count++;
				}
			} catch (StaleElementReferenceException ignored) {
			}
		}
		return count;
	}

	public String getAllVisibleErrorMessages() {
		StringBuilder sb = new StringBuilder();
		for (WebElement e : pageDriver.findElements(ALL_FIELD_ERRORS)) {
			try {
				if (displayedMethod(e)) {
					String txt = e.getText().trim();
					if (!txt.isEmpty()) {
						sb.append("[").append(txt).append("] ");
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

	public boolean isSuccessToastDisplayed() {
		String t = lastToast.toLowerCase();
		return t.contains("success") || t.contains("saved") || t.contains("created") || t.contains("updated");
	}

	public boolean isErrorOrValidationDisplayed() {
		if (getVisibleFieldErrorCount() > 0) {
			return true;
		}
		String t = lastToast.toLowerCase();
		if (t.isEmpty()) {
			return false;
		}
		return !isSuccessToastDisplayed()
				|| t.contains("error") || t.contains("invalid") || t.contains("cannot")
				|| t.contains("earlier") || t.contains("later") || t.contains("greater")
				|| t.contains("less") || t.contains("overlap") || t.contains("conflict")
				|| t.contains("already") || t.contains("booked") || t.contains("outside")
				|| t.contains("between") || t.contains("must be") || t.contains("required");
	}

	// ---------------- Search & Modify Workflows ----------------

	public String selectPhysicianOnSearch(String physicianName) {
		if (isModifyModalOpen()) {
			closeModifyModalIfOpen();
		}
		openSearchPage();
		String prevSnapshot = getFirstRowText();
		String chosen = selectDropdownById("doid", physicianName, true);
		waitForSearchTableSettled(prevSnapshot);
		return chosen;
	}

	public String selectPhysicianOnSearchByIndex(int index) {
		openSearchPage();
		String prevSnapshot = getFirstRowText();
		String chosen = selectDropdownByIndex("doid", index);
		waitForSearchTableSettled(prevSnapshot);
		return chosen;
	}

	private void waitForSearchTableSettled(String previousFirstRow) {
		waitForAntSpinnersToDisappear();
		try {
			fluentWaitFor(10, 250).until(d -> {
				if (!d.findElements(By.cssSelector(".ant-spin-spinning")).isEmpty()) {
					return false;
				}
				if (isVisible(EMPTY_TABLE)) {
					return true;
				}
				String now = getFirstRowText();
				return !now.isEmpty() && !now.equals(previousFirstRow);
			});
		} catch (Exception ignored) {
		}
	}

	public List<String> getTableColumnHeaders() {
		List<String> cols = new ArrayList<>();
		for (WebElement th : pageDriver.findElements(TABLE_HEADERS)) {
			String txt = th.getText().replaceAll("\\s+", " ").trim();
			if (!txt.isEmpty()) {
				cols.add(txt);
			}
		}
		return cols;
	}

	public int getSearchRowCount() {
		return pageDriver.findElements(TABLE_ROWS).size();
	}

	public String getFirstRowText() {
		List<WebElement> rows = pageDriver.findElements(TABLE_ROWS);
		if (rows.isEmpty()) {
			return "";
		}
		try {
			return rows.get(0).getText().replaceAll("\\s+", " ").trim();
		} catch (StaleElementReferenceException e) {
			return "";
		}
	}

	public List<String> getAllRowTexts() {
		List<String> list = new ArrayList<>();
		for (WebElement r : pageDriver.findElements(TABLE_ROWS)) {
			try {
				list.add(r.getText().replaceAll("\\s+", " ").trim());
			} catch (StaleElementReferenceException ignored) {
			}
		}
		return list;
	}

	public void clickModifyOnFirstRow() {
		waitForAntSpinnersToDisappear();
		By searchBtn = By.xpath("//main//button[normalize-space()='Search']");
		if (pageDriver.findElements(TABLE_ROWS).isEmpty() && isVisible(searchBtn)) {
			safeClickLocator(searchBtn);
			waitForAntSpinnersToDisappear();
		}
		if (pageDriver.findElements(TABLE_ROWS).isEmpty()) {
			throw new AssertionError("No Working Hours rows found in search table to click Modify.");
		}
		By firstModify = By.xpath("(//main//tr[contains(@class,'ant-table-row')]//button[contains(normalize-space(),'Modify')])[1]");
		safeClickLocator(firstModify);
		waitUntilFluent(d -> isModifyModalOpen() && !getDateValue("availableDateFrom").isEmpty());
	}

	public boolean clickModifyOnMatchingRow(String mustContain1, String mustContain2) {
		List<WebElement> rows = pageDriver.findElements(TABLE_ROWS);
		for (WebElement row : rows) {
			try {
				String txt = row.getText().replaceAll("\\s+", " ").toLowerCase();
				boolean m1 = mustContain1 == null || mustContain1.isEmpty() || txt.contains(mustContain1.toLowerCase());
				boolean m2 = mustContain2 == null || mustContain2.isEmpty() || txt.contains(mustContain2.toLowerCase());
				if (m1 && m2) {
					WebElement btn = row.findElement(By.xpath(".//button[contains(normalize-space(),'Modify')]"));
					scrollElementToCenter(btn);
					jsClick(btn);
					waitUntilFluent(d -> isModifyModalOpen() && !getDateValue("availableDateFrom").isEmpty());
					return true;
				}
			} catch (StaleElementReferenceException ignored) {
			}
		}
		return false;
	}

	public boolean verifyPaginationNavigationIfMultiplePages() {
		if (!isVisible(PAGINATION_CONTAINER) || !isVisible(PAGINATION_NEXT)) {
			return true; // Single page - pagination not needed
		}
		String pageBefore = pageDriver.findElement(PAGINATION_ACTIVE).getText().trim();
		safeClickLocator(PAGINATION_NEXT);
		waitUntilFluent(d -> {
			List<WebElement> active = d.findElements(PAGINATION_ACTIVE);
			return !active.isEmpty() && !active.get(0).getText().trim().equals(pageBefore);
		});
		return getSearchRowCount() > 0;
	}

	// ---------------- Faker Data Helpers ----------------

	public String generateFakerRemarks() {
		return "AutoPWH " + FAKER.lorem().sentence(6);
	}

	public String generateOver500CharRemarks() {
		return FAKER.lorem().characters(550, true, false);
	}

	public LocalDate generateFutureStartDate(int minDaysAhead, int maxDaysAhead) {
		int offset = FAKER.number().numberBetween(minDaysAhead, maxDaysAhead);
		return LocalDate.now().plusDays(offset);
	}

	public LocalDate generatePastDate(int minDaysAgo, int maxDaysAgo) {
		int offset = FAKER.number().numberBetween(minDaysAgo, maxDaysAgo);
		return LocalDate.now().minusDays(offset);
	}

	/**
	 * Populates and saves a complete Physician Working Hours record on Create.
	 * Returns map with actual selected location, physician, day, dates, times, status, remarks.
	 */
	public Map<String, String> createWorkingHoursRecord(
			String preferredLocation,
			String preferredPhysician,
			List<String> days,
			LocalDate fromDate,
			LocalDate toDate,
			String startHr, String startMin, String startAmpm,
			String endHr, String endMin, String endAmpm,
			String status,
			String remarks) {

		openCreatePage();
		Map<String, String> record = new LinkedHashMap<>();

		String loc = selectDropdownById("oid", preferredLocation, true);
		String doc = selectDropdownById("doid", preferredPhysician, true);
		uncheckAllDays();
		selectDays(days);
		enterDate("availableDateFrom", fromDate);
		enterDate("availableDateTo", toDate);
		selectTime("start", startHr, startMin, startAmpm);
		selectTime("end", endHr, endMin, endAmpm);
		if (status != null && !status.isEmpty()) {
			selectDropdownById("status", status, false);
		}
		if (remarks != null && !remarks.isEmpty()) {
			enterRemarks(remarks);
		}

		record.put("location", loc);
		record.put("physician", doc);
		record.put("day", days.get(0));
		record.put("fromDate", fromDate.format(UI_DATE_FMT));
		record.put("toDate", toDate.format(UI_DATE_FMT));
		record.put("fromTime", startHr + ":" + startMin + " " + startAmpm);
		record.put("toTime", endHr + ":" + endMin + " " + endAmpm);
		record.put("status", getSelectedDropdownText("status"));
		record.put("remarks", remarks == null ? "" : remarks);

		clickSave();
		return record;
	}

	// ---------------- E2E Physician Creation Helper ----------------

	/**
	 * Creates a brand-new Physician linked to the target hospital using existing PhysicianPage
	 * for the End-to-End flow (Create Physician -> Physician Working Hours -> Schedule Appointment).
	 */
	public Map<String, String> createNewPhysicianForE2E(String hospitalName) {
		PhysicianPage physPage = new PhysicianPage(pageDriver);
		physPage.openCreatePage();
		waitForPageReady();

		String first = "E2EDoc" + TestDataGenerator.firstName().replaceAll("[^A-Za-z]", "");
		if (first.length() > 14) {
			first = first.substring(0, 14);
		}
		String last = TestDataGenerator.lastName().replaceAll("[^A-Za-z]", "");
		if (last.length() > 14) {
			last = last.substring(0, 14);
		}
		String zip = TestDataGenerator.postalCode();
		String userName = ("e2ed" + zip + first.substring(0, 3)).toLowerCase();

		Map<String, String> data = new LinkedHashMap<>();
		data.put("location", hospitalName);
		data.put("firstName", first);
		data.put("middleName", "M");
		data.put("lastName", last);
		data.put("fullName", "Dr " + first + " " + last);
		data.put("address1", TestDataGenerator.address1());
		data.put("city", ConfigReader.get("location.city"));
		data.put("zip", zip);
		data.put("email", TestDataGenerator.email(first, last));
		data.put("dayPhone", "010" + zip + "12");
		data.put("nationalId", TestDataGenerator.egyptNationalId());
		data.put("dob", ConfigReader.get("physician.dob"));
		data.put("userName", userName);
		data.put("password", ConfigReader.get("physician.password"));

		physPage.selectDropdownByText("locId1", hospitalName);
		waitForAntSpinnersToDisappear();
		physPage.enterText("firstName", first);
		physPage.enterText("middleName", "M");
		physPage.enterText("lastName", last);
		physPage.selectDropdownByText("specialtyCode", "Audiologist");
		if (physPage.getFieldValue("address1").isEmpty()) {
			physPage.enterText("address1", data.get("address1"));
		}
		if (physPage.getFieldValue("city").isEmpty()) {
			physPage.enterText("city", data.get("city"));
		}
		if (physPage.getSelectedDropdownText("stateCode").isEmpty()) {
			physPage.selectDropdownByText("stateCode", "02");
		}
		if (physPage.getFieldValue("zip").isEmpty()) {
			physPage.enterText("zip", zip);
		}
		physPage.enterText("email", data.get("email"));
		if (physPage.getFieldValue("dayPhone").isEmpty()) {
			physPage.enterText("dayPhone", data.get("dayPhone"));
		}
		physPage.enterText("ssn", data.get("nationalId"));
		physPage.enterDate("dob", data.get("dob"));
		physPage.configurePracticeAndAccess();
		physPage.enterText("userName", userName);
		physPage.enterText("password", data.get("password"));
		physPage.clickSubmit();
		waitForAntSpinnersToDisappear();

		data.put("errors", physPage.getAllErrorMessages());
		data.put("toast", physPage.getLastToast());
		return data;
	}

	// ---------------- Schedule Appointment Integration Helpers ----------------

	public ScheduleAppointmentPage openScheduleAppointmentPage() {
		ScheduleAppointmentPage apptPage = new ScheduleAppointmentPage(pageDriver);
		goToUrl(baseUrl() + "/appointment/new-horizontal");
		waitForPageReady();
		waitUntilFluent(d -> d.getCurrentUrl().contains("/appointment/new-horizontal")
				&& !d.findElements(By.id("appdate")).isEmpty());
		waitForAntSpinnersToDisappear();
		return apptPage;
	}

	public void selectLocationPhysicianAndDateOnScheduleAppointment(
			ScheduleAppointmentPage apptPage, String location, String physician, LocalDate date) {
		if (location != null && !location.isEmpty()) {
			try {
				apptPage.selectGridLocation(location);
				waitForAntSpinnersToDisappear();
			} catch (Exception ignored) {
			}
		}
		if (physician != null && !physician.isEmpty()) {
			try {
				By gridDocSelect = By.xpath("(//*[normalize-space()='Physician:']/following::div[contains(@class,'ant-select-selector')])[1]");
				WebElement box = waitForVisibleLocator(gridDocSelect);
				safeClickLocator(gridDocSelect);
				// Type to filter if searchable
				List<WebElement> searchInputs = box.findElements(By.xpath(".//input"));
				if (!searchInputs.isEmpty() && !"true".equalsIgnoreCase(getDomProperty(searchInputs.get(0), "readOnly"))) {
					searchInputs.get(0).sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.DELETE);
					searchInputs.get(0).sendKeys(physician);
				}
				List<WebElement> opts = waitForDropdownOptions(VISIBLE_DROPDOWN_OPTIONS, 6);
				String chosen = clickMatchingOption(opts, physician, false);
				if (chosen.isEmpty()) {
					for (int i = 0; i < 80 && chosen.isEmpty(); i++) {
						pageDriver.switchTo().activeElement().sendKeys(Keys.ARROW_DOWN);
						chosen = clickMatchingOption(pageDriver.findElements(VISIBLE_DROPDOWN_OPTIONS), physician, false);
					}
				}
				waitForDropdownsClosed();
				waitForAntSpinnersToDisappear();
			} catch (Exception ignored) {
			}
		}
		if (date != null) {
			By appDateLoc = By.id("appdate");
			WebElement dateEl = waitForVisibleLocator(appDateLoc);
			scrollElementToCenter(dateEl);
			safeTypeLocator(appDateLoc, date.format(UI_DATE_FMT));
			By cellLoc = By.xpath(
					"//div[contains(@class,'ant-picker-dropdown') and not(contains(@class,'ant-picker-dropdown-hidden'))]//td[contains(@class,'ant-picker-cell') and @title='"
							+ date.format(ISO_DATE_FMT) + "']");
			List<WebElement> cells = pageDriver.findElements(cellLoc);
			if (!cells.isEmpty() && !String.valueOf(cells.get(0).getDomAttribute("class")).contains("ant-picker-cell-disabled")) {
				jsClick(cells.get(0));
			} else {
				dateEl.sendKeys(Keys.TAB);
			}
			waitForDatePopupsClosed();
		}
	}

	public void clickDisplayOnScheduleAppointment(ScheduleAppointmentPage apptPage) {
		apptPage.clickButton("Display");
		waitForAntSpinnersToDisappear();
		try {
			explicitWaitDriver(6).until(d -> d.findElements(By.cssSelector(".ant-spin-spinning")).isEmpty());
		} catch (Exception ignored) {
		}
	}

	/**
	 * Counts available grid slots in the column matching a target date (or across the grid if date column not found).
	 */
	public int getAvailableSlotsForDateOnGrid(LocalDate date) {
		String mmdd = date.format(DateTimeFormatter.ofPattern("MM/dd"));
		String dayNum = String.valueOf(date.getDayOfMonth());
		String monthShort = date.format(DateTimeFormatter.ofPattern("MMM", Locale.ENGLISH));
		Object result = ((JavascriptExecutor) pageDriver).executeScript(
				"var headers = Array.from(document.querySelectorAll('table thead th'));"
						+ "var targetCol = -1;"
						+ "for (var i = 0; i < headers.length; i++) {"
						+ "  var t = headers[i].innerText.replace(/\\s+/g,' ').trim();"
						+ "  if (t.includes(arguments[0]) || (t.includes(arguments[1]) && t.includes(arguments[2]))) { targetCol = i; break; }"
						+ "}"
						+ "if (targetCol === -1) return document.querySelectorAll('table tbody td.scheduler-cell-available').length;"
						+ "var count = 0;"
						+ "document.querySelectorAll('table tbody tr').forEach(function(tr) {"
						+ "  var tds = tr.querySelectorAll('td');"
						+ "  if (tds[targetCol] && tds[targetCol].classList.contains('scheduler-cell-available')) count++;"
						+ "});"
						+ "return count;",
				mmdd, monthShort, dayNum);
		return result instanceof Number ? ((Number) result).intValue() : 0;
	}

	/**
	 * Books the first available slot for a patient on Schedule Appointment for the selected location, physician, and date.
	 * Returns map containing booked slot details (appDate, hr, min, ampm) or empty if no slot was available.
	 */
	public Map<String, String> bookAppointmentForSchedule(
			ScheduleAppointmentPage apptPage, String location, String physician, LocalDate date) {
		Map<String, String> booked = new LinkedHashMap<>();
		selectLocationPhysicianAndDateOnScheduleAppointment(apptPage, location, physician, date);
		clickDisplayOnScheduleAppointment(apptPage);

		if (apptPage.getAvailableSlotCount() == 0) {
			return booked;
		}
		// Select an existing patient
		apptPage.clickButton("Search Patient");
		apptPage.selectFirstPatientFromSearchResults();
		waitForAntSpinnersToDisappear();

		// Re-apply location/physician/date after returning from Select Patient
		selectLocationPhysicianAndDateOnScheduleAppointment(apptPage, location, physician, date);
		clickDisplayOnScheduleAppointment(apptPage);
		if (apptPage.getAvailableSlotCount() == 0) {
			return booked;
		}

		apptPage.clickFirstAvailableGridSlot();
		waitForAntSpinnersToDisappear();

		booked.put("appDate", apptPage.getFieldValueById("appdate"));
		booked.put("hr", apptPage.getSelectedDropdownValue("hr1"));
		booked.put("min", apptPage.getSelectedDropdownValue("min1"));
		booked.put("ampm", apptPage.getSelectedDropdownValue("ampm1"));

		apptPage.clickButton("Select Slot");
		apptPage.confirmBookingModalIfVisible();
		waitForAntSpinnersToDisappear();
		booked.put("toast", apptPage.getVisibleToastsNow());
		return booked;
	}

	public static List<String> allSevenDays() {
		return Arrays.asList("Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday");
	}
}
