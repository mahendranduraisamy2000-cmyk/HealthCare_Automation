package com.egypt.page;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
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

import net.datafaker.Faker;

/**
 * Page Object for Practice Details > Bump Out (/system/bump/create)
 * and E2E helpers for Physician Leave Detail, Inactive entities, and Schedule Appointment.
 * Built exclusively on BaseClass Explicit & FluentWait helpers (zero Thread.sleep) for CI/CD stability.
 */
public class BumpOutPage extends BaseClass {

	private static final Faker FAKER = new Faker(Locale.ENGLISH);
	public static final DateTimeFormatter UI_DATE_FMT = DateTimeFormatter.ofPattern("MM/dd/yyyy");
	public static final DateTimeFormatter ISO_DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

	// ---------- Navigation ----------
	private static final By PRACTICE_DETAILS_MENU = By.xpath(
			"//span[@class='sidebar-label' and normalize-space()='Practice Details']");
	private static final By BUMP_OUT_MENU = By.xpath(
			"//a[contains(@class,'submenu-item') and contains(@href,'/system/bump/create')]");

	// ---------- Create Bump Out Locators ----------
	private static final By CREATE_HEADER = By.xpath(
			"//main//h2[contains(normalize-space(),'Create Bump Out')]");
	private static final By BACK_TO_SEARCH_BTN = By.xpath(
			"//main//button[contains(normalize-space(),'Back to Search')]");
	private static final By SUBMIT_BTN = By.xpath(
			"//main//button[@type='submit' and normalize-space()='Submit'] | //main//button[normalize-space()='Submit']");
	private static final By RESET_BTN = By.xpath(
			"//main//button[normalize-space()='Reset']");
	private static final By CANCEL_BTN = By.xpath(
			"//main//button[normalize-space()='Cancel']");
	private static final By REMARKS_TEXTAREA = By.id("rem");

	// ---------- Ant Design Controls ----------
	private static final By VISIBLE_DROPDOWN_OPTIONS = By.xpath(
			"(//div[contains(@class,'ant-select-dropdown') and not(contains(@class,'ant-select-dropdown-hidden'))])[last()]//div[contains(@class,'ant-select-item-option')]");
	private static final By OPEN_DATE_POPUP = By.xpath(
			"//div[contains(@class,'ant-picker-dropdown') and not(contains(@class,'ant-picker-dropdown-hidden'))]");
	private static final By ALL_FIELD_ERRORS = By.xpath(
			"//div[contains(@class,'ant-form-item-explain-error')][normalize-space()!='']");

	// ---------- Shared Cross-Step State (ThreadLocal for parallel execution safety) ----------
	private static final ThreadLocal<String> LATEST_BUMP_TOAST = ThreadLocal.withInitial(() -> "");
	private static final ThreadLocal<Boolean> LATEST_DATE_BLOCKED = ThreadLocal.withInitial(() -> false);

	private final WebDriver pageDriver;
	private String lastToast = "";
	private boolean lastDateBlockedByCalendar = false;

	public BumpOutPage(WebDriver driver) {
		if (driver == null) {
			throw new IllegalArgumentException("WebDriver is NULL. Initialize driver before creating BumpOutPage.");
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

	// ---------------- Navigation ----------------

	public void openBumpOutFromSidebar() {
		waitForPageReady();
		if (!isVisible(BUMP_OUT_MENU)) {
			safeClickLocator(PRACTICE_DETAILS_MENU);
			waitForVisibleLocator(BUMP_OUT_MENU);
		}
		safeClickLocator(BUMP_OUT_MENU);
		waitForPageReady();
		waitUntilFluent(d -> isCreateBumpOutPageDisplayed() && isVisible(By.id("doid")));
		waitForAntSpinnersToDisappear();
	}

	public void openCreateBumpOutPage(boolean forceFresh) {
		waitForPageReady();
		if (forceFresh || !isCreateBumpOutPageDisplayed() || !isVisible(By.id("doid"))) {
			goToUrl(baseUrl() + "/system/bump/create");
			waitForPageReady();
		}
		waitUntilFluent(d -> isCreateBumpOutPageDisplayed() && isVisible(By.id("doid")));
		waitForAntSpinnersToDisappear();
	}

	public boolean isCreateBumpOutPageDisplayed() {
		return getApplnUrl().toLowerCase().contains("/system/bump/create")
				|| (isVisible(CREATE_HEADER) && isVisible(By.id("doid")));
	}

	public boolean isCreateFormComplete() {
		return isVisible(CREATE_HEADER)
				&& !pageDriver.findElements(By.id("doid")).isEmpty()
				&& !pageDriver.findElements(By.id("oid")).isEmpty()
				&& !pageDriver.findElements(By.id("cfdate")).isEmpty()
				&& !pageDriver.findElements(By.id("ctdate")).isEmpty()
				&& !pageDriver.findElements(REMARKS_TEXTAREA).isEmpty()
				&& isVisible(SUBMIT_BTN)
				&& isVisible(RESET_BTN)
				&& isVisible(BACK_TO_SEARCH_BTN);
	}

	public void clickBackToSearch() {
		safeClickLocator(BACK_TO_SEARCH_BTN);
		waitForPageReady();
		waitForAntSpinnersToDisappear();
	}

	public String getMainText() {
		List<WebElement> mains = pageDriver.findElements(By.tagName("main"));
		if (!mains.isEmpty()) {
			return mains.get(0).getText().replaceAll("\\s+", " ").trim();
		}
		return pageDriver.findElement(By.tagName("body")).getText().replaceAll("\\s+", " ").trim();
	}

	public boolean is404Displayed() {
		String text = getMainText().toLowerCase();
		return text.contains("404") || text.contains("page not found") || text.contains("/system/bump/search");
	}

	// ---------------- Dropdown Helpers ----------------

	private By selectBoxById(String id) {
		return By.xpath("//main//input[@id='" + id + "']/ancestor::div[contains(@class,'ant-select-selector')]");
	}

	private By selectedItemById(String id) {
		return By.xpath("//main//input[@id='" + id + "']/ancestor::div[contains(@class,'ant-select-selector')]//span[contains(@class,'ant-select-selection-item')]");
	}

	private By openSelectAndGetOptionsLocator(String id) {
		waitForDropdownsClosed();
		waitForAntSpinnersToDisappear();
		By boxLoc = selectBoxById(id);
		for (int attempt = 0; attempt < 3; attempt++) {
			try {
				WebElement box = waitForVisibleLocator(boxLoc);
				scrollElementToCenter(box);
				try {
					waitForClickableLocator(boxLoc).click();
				} catch (Exception e) {
					WebElement fresh = waitForVisibleLocator(boxLoc);
					((JavascriptExecutor) pageDriver).executeScript(
							"arguments[0].dispatchEvent(new MouseEvent('mousedown', {bubbles:true})); arguments[0].click();",
							fresh);
				}
				By scoped = VISIBLE_DROPDOWN_OPTIONS;
				List<WebElement> inputs = waitForVisibleLocator(boxLoc).findElements(By.xpath(".//input[@aria-controls]"));
				if (!inputs.isEmpty()) {
					String listId = inputs.get(0).getDomAttribute("aria-controls");
					if (listId != null && !listId.isEmpty()) {
						scoped = By.xpath("//*[@id='" + listId
								+ "']/ancestor::div[contains(@class,'ant-select-dropdown')][1]//div[contains(@class,'ant-select-item-option')]");
					}
				}
				return scoped;
			} catch (StaleElementReferenceException e) {
				if (attempt == 2) {
					throw e;
				}
				waitForAntSpinnersToDisappear();
			}
		}
		return VISIBLE_DROPDOWN_OPTIONS;
	}

	public List<String> getDropdownOptions(String id) {
		By optLoc = openSelectAndGetOptionsLocator(id);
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
		By optLoc = openSelectAndGetOptionsLocator(id);
		List<WebElement> inputs = pageDriver.findElements(By.xpath("//main//input[@id='" + id + "']"));
		if (!inputs.isEmpty() && targetText != null && !targetText.isEmpty()
				&& !"true".equalsIgnoreCase(getDomProperty(inputs.get(0), "readOnly"))) {
			WebElement input = inputs.get(0);
			input.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.DELETE);
			input.sendKeys(targetText);
		}
		List<WebElement> opts = waitForDropdownOptions(optLoc, 6);
		if (opts.isEmpty()) {
			opts = waitForDropdownOptions(VISIBLE_DROPDOWN_OPTIONS, 3);
		}
		String chosen = clickMatchingOption(opts, targetText, false);
		if (chosen.isEmpty() && targetText != null && !targetText.isEmpty()) {
			for (int i = 0; i < 40 && chosen.isEmpty(); i++) {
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

	// ---------------- Date Pickers (MM/dd/yyyy) ----------------

	public void enterDate(String id, LocalDate date) {
		lastDateBlockedByCalendar = false;
		LATEST_DATE_BLOCKED.set(false);
		String uiText = date.format(UI_DATE_FMT);
		String isoTitle = date.format(ISO_DATE_FMT);
		By inputLoc = By.id(id);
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
			String cls = cell.getDomAttribute("class");
			if (cls != null && cls.contains("ant-picker-cell-disabled")) {
				lastDateBlockedByCalendar = true;
				LATEST_DATE_BLOCKED.set(true);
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
		List<WebElement> els = pageDriver.findElements(By.id(id));
		if (els.isEmpty()) {
			return "";
		}
		String v = getDomProperty(els.get(0), "value");
		return v == null ? "" : v.trim();
	}

	public boolean wasLastDateBlockedByCalendar() {
		return lastDateBlockedByCalendar || Boolean.TRUE.equals(LATEST_DATE_BLOCKED.get());
	}

	// ---------------- Remarks ----------------

	public void enterRemarks(String text) {
		waitForVisibleLocator(REMARKS_TEXTAREA);
		safeTypeLocator(REMARKS_TEXTAREA, text);
	}

	public String getRemarks() {
		List<WebElement> els = pageDriver.findElements(REMARKS_TEXTAREA);
		if (els.isEmpty()) {
			return "";
		}
		String v = getDomProperty(els.get(0), "value");
		return v == null ? "" : v;
	}

	// ---------------- Actions & Verifications ----------------

	public void clickSubmit() {
		lastToast = "";
		LATEST_BUMP_TOAST.set("");
		safeClickLocator(SUBMIT_BTN);
		if (getVisibleFieldErrorCount() == 0) {
			lastToast = waitForToastMessage(8);
			LATEST_BUMP_TOAST.set(lastToast);
		}
		waitForAntSpinnersToDisappear();
	}

	public void clickReset() {
		lastToast = "";
		LATEST_BUMP_TOAST.set("");
		safeClickLocator(RESET_BTN);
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
		return !lastToast.isEmpty() ? lastToast : LATEST_BUMP_TOAST.get();
	}

	public boolean isSuccessToastDisplayed() {
		String t = getLastToast().toLowerCase();
		return t.contains("success") || t.contains("saved") || t.contains("created") || t.contains("bump");
	}

	public boolean isRejectionOrValidationDisplayed() {
		if (wasLastDateBlockedByCalendar() || getVisibleFieldErrorCount() > 0) {
			return true;
		}
		String t = getLastToast().toLowerCase();
		if (t.isEmpty()) {
			return false;
		}
		return !isSuccessToastDisplayed()
				|| t.contains("error") || t.contains("invalid") || t.contains("cannot")
				|| t.contains("conflict") || t.contains("overlap") || t.contains("already")
				|| t.contains("duplicate") || t.contains("leave") || t.contains("booked")
				|| t.contains("working") || t.contains("past") || t.contains("earlier")
				|| t.contains("inactive") || t.contains("warning");
	}

	// ---------------- Faker Helpers ----------------

	public String generateRemarks() {
		return "AutoBumpOut " + FAKER.lorem().sentence(6);
	}

	public LocalDate generateFutureDate(int minDays, int maxDays) {
		return LocalDate.now().plusDays(FAKER.number().numberBetween(minDays, maxDays));
	}

	public LocalDate generatePastDate(int minDaysAgo, int maxDaysAgo) {
		return LocalDate.now().minusDays(FAKER.number().numberBetween(minDaysAgo, maxDaysAgo));
	}

	// ---------------- High-Level Workflows ----------------

	public Map<String, String> createBumpOutRecord(
			String physician, String location, LocalDate fromDate, LocalDate toDate, String remarks) {
		openCreateBumpOutPage(true);
		Map<String, String> data = new LinkedHashMap<>();
		String selectedDoc = selectDropdownById("doid", physician, true);
		String selectedLoc = selectDropdownById("oid", location, true);
		enterDate("cfdate", fromDate);
		enterDate("ctdate", toDate);
		enterRemarks(remarks);
		clickSubmit();

		data.put("physician", selectedDoc);
		data.put("location", selectedLoc);
		data.put("fromDate", fromDate.format(UI_DATE_FMT));
		data.put("toDate", toDate.format(UI_DATE_FMT));
		data.put("remarks", remarks);
		data.put("toast", getLastToast());
		return data;
	}

	/**
	 * Creates a Physician Leave Detail record (/physician/leave/create) for @BO012.
	 */
	public Map<String, String> createPhysicianLeaveRecord(
			String physician, LocalDate fromDate, LocalDate toDate, String reason) {
		goToUrl(baseUrl() + "/physician/leave/create");
		waitForPageReady();
		waitUntilFluent(d -> !d.findElements(By.id("doid")).isEmpty() && !d.findElements(By.id("fldate")).isEmpty());
		waitForAntSpinnersToDisappear();

		String selectedDoc = selectDropdownById("doid", physician, true);
		enterDateTimePicker("fldate", fromDate, "09:00 AM");
		enterDateTimePicker("ftdate", toDate, "05:00 PM");
		safeTypeLocator(By.id("rsn"), reason);
		safeTypeLocator(By.id("rem"), "AutoLeave for BumpOut E2E conflict test");
		safeClickLocator(By.xpath("//main//button[@type='submit' and normalize-space()='Submit'] | //main//button[normalize-space()='Submit']"));
		String leaveToast = waitForToastMessage(8);
		waitForAntSpinnersToDisappear();

		Map<String, String> data = new LinkedHashMap<>();
		data.put("physician", selectedDoc);
		data.put("fromDate", fromDate.format(UI_DATE_FMT));
		data.put("toDate", toDate.format(UI_DATE_FMT));
		data.put("toast", leaveToast);
		return data;
	}

	private void enterDateTimePicker(String id, LocalDate date, String timeStr) {
		String uiText = date.format(UI_DATE_FMT) + " " + timeStr;
		String isoTitle = date.format(ISO_DATE_FMT);
		By inputLoc = By.id(id);
		WebElement input = waitForVisibleLocator(inputLoc);
		scrollElementToCenter(input);
		safeTypeLocator(inputLoc, uiText);

		By cellLoc = By.xpath(
				"//div[contains(@class,'ant-picker-dropdown') and not(contains(@class,'ant-picker-dropdown-hidden'))]//td[contains(@class,'ant-picker-cell') and @title='"
						+ isoTitle + "']");
		try {
			WebElement cell = explicitWaitDriver(3).until(d -> {
				List<WebElement> list = d.findElements(cellLoc);
				return list.isEmpty() ? null : list.get(0);
			});
			jsClick(cell);
		} catch (Exception ignored) {
		}
		By okBtn = By.xpath(
				"//div[contains(@class,'ant-picker-dropdown') and not(contains(@class,'ant-picker-dropdown-hidden'))]//button[normalize-space()='OK']");
		List<WebElement> oks = pageDriver.findElements(okBtn);
		if (!oks.isEmpty()) {
			jsClick(oks.get(0));
		} else {
			input.sendKeys(Keys.TAB);
		}
		waitForDatePopupsClosed();
	}

	/**
	 * Creates a fresh physician and deactivates them so @BO010 (physician) never depends on pre-existing QA data.
	 */
	public String createAndDeactivatePhysician() {
		PhysicianWorkingHoursPage pwh = new PhysicianWorkingHoursPage(pageDriver);
		Map<String, String> phys = pwh.createNewPhysicianForE2E("NEW VALUE HOSPITAL");
		String firstName = phys.get("firstName");

		PhysicianPage physPage = new PhysicianPage(pageDriver);
		physPage.openSearchPage();
		physPage.searchByFirstName(firstName);
		physPage.clickFirstRowAction("Status");
		physPage.confirmModalAction("Yes, Change");
		waitForAntSpinnersToDisappear();
		return firstName;
	}

	/**
	 * Verifies and returns a real Office Location whose Status is genuinely "Inactive" on its View page.
	 * Note: The Office Location module UI (/location/search, /location/create, /location/{id}/modify)
	 * does not expose a Status toggle or Status column in the search table — Status is displayed on
	 * the View -> Location Details page. Therefore we open Search, inspect rows via View, and confirm
	 * an actual location with Status = "Inactive" (never falling back to a fake name).
	 */
	public String findOrPrepareInactiveLocation() {
		goToUrl(baseUrl() + "/location/search");
		waitForPageReady();
		waitForAntSpinnersToDisappear();

		By searchBtnLoc = By.xpath("//main//button[normalize-space()='Search' or normalize-space()='Search Again']");
		By tableRowsLoc = By.xpath("//main//tr[contains(@class,'ant-table-row')]");

		safeClickLocator(searchBtnLoc);
		waitForAntSpinnersToDisappear();
		explicitWaitDriver(15).until(d -> !d.findElements(tableRowsLoc).isEmpty());

		int rowCount = Math.min(pageDriver.findElements(tableRowsLoc).size(), 10);
		for (int i = 0; i < rowCount; i++) {
			List<WebElement> rows = pageDriver.findElements(tableRowsLoc);
			if (i >= rows.size()) {
				break;
			}
			WebElement row = rows.get(i);
			List<WebElement> cells = row.findElements(By.tagName("td"));
			String candidateName = cells.isEmpty() ? "" : cells.get(0).getText().trim();
			if (candidateName.isEmpty()) {
				continue;
			}

			// Open View page to inspect actual Location Status
			List<WebElement> viewBtns = row.findElements(By.xpath(".//button[normalize-space()='View']"));
			if (viewBtns.isEmpty()) {
				continue;
			}
			scrollElementToCenter(viewBtns.get(0));
			jsClick(viewBtns.get(0));
			waitForPageReady();
			waitForAntSpinnersToDisappear();

			By tabLoc = By.xpath("//div[@role='tab' and normalize-space()='Location Details']");
			waitForVisibleLocator(tabLoc);
			String viewText = getMainText();
			boolean isInactive = viewText.matches("(?is).*\\bStatus\\s*:?\\s*Inactive\\b.*");
			if (isInactive) {
				// Confirm exact Facility Name from View page if available
				java.util.regex.Matcher m = java.util.regex.Pattern
						.compile("(?i)Location\\s*:\\s*([^\\r\\n]+?)(?:\\s+Back\\b|\\s+Modify\\b|$)")
						.matcher(viewText);
				if (m.find() && !m.group(1).trim().isEmpty()) {
					return m.group(1).trim();
				}
				return candidateName;
			}

			// Navigate back to search results to inspect next row
			goToUrl(baseUrl() + "/location/search");
			waitForPageReady();
			waitForAntSpinnersToDisappear();
			safeClickLocator(searchBtnLoc);
			waitForAntSpinnersToDisappear();
			explicitWaitDriver(15).until(d -> !d.findElements(tableRowsLoc).isEmpty());
		}

		throw new IllegalStateException(
				"No genuine Inactive Office Location found on /location/search View pages (Office Location UI has no Status toggle on Create/Modify/Search).");
	}
}
