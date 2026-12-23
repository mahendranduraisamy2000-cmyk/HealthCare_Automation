package com.egypt.page;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;

import com.egypt.utills.BaseClass;
import com.egypt.utills.ConfigReader;

import net.datafaker.Faker;

/**
 * Page Object for Superbill Template (@SuperbillTemplate: @SBT001 - @SBT036)
 * and Create SuperBill E2E integration.
 *
 * Uses BaseClass Explicit & FluentWaits exclusively (zero Thread.sleep) and
 * ThreadLocal state for CI/CD and parallel execution stability.
 */
public class SuperbillTemplatePage extends BaseClass {

	private static final Faker FAKER = new Faker(Locale.ENGLISH);
	private static final ThreadLocal<String> LATEST_TOAST = ThreadLocal.withInitial(() -> "");

	public static final String DEFAULT_PATIENT_ID = "1000350462";
	public static final String DEFAULT_LOCATION = "NEW VALUE HOSPITAL";

	// ---------- Navigation ----------
	private static final By PRACTICE_DETAILS_MENU = By.xpath(
			"//span[@class='sidebar-label' and normalize-space()='Practice Details']");
	private static final By SUPERBILL_TEMPLATE_MENU = By.xpath(
			"//a[contains(@class,'submenu-item') and contains(@href,'/superbill/template/create')]");

	// ---------- Create / Edit / View Superbill Template ----------
	private static final By PHYSICIAN_INPUT = By.id("doid");
	private static final By TEMPLATE_NAME_INPUT = By.id("templateName");
	private static final By IS_DEFAULT_CHECKBOX = By.id("isDefault");
	private static final By ADD_TEMPLATE_BTN = By.xpath("//main//button[normalize-space()='Add Template']");
	private static final By UPDATE_BTN = By.xpath("//main//button[normalize-space()='Update']");
	private static final By CLOSE_BTN = By.xpath("//main//button[normalize-space()='Close']");
	private static final By BACK_BTN = By.xpath("//main//button[normalize-space()='Back']");

	// ---------- Edit Mode: Groups & Codes ----------
	private static final By GROUP_NAME_INPUT = By.xpath("//main//input[@placeholder='Enter Group Name']");
	private static final By ADD_GROUP_BTN = By.xpath("//main//button[contains(normalize-space(),'Add Group')]");
	private static final By GROUP_CARDS = By.cssSelector("main .sb-group-card");
	private static final By GROUP_TITLES = By.cssSelector("main .sb-group-title");

	// ---------- Add Codes Modal ----------
	private static final By ACTIVE_MODAL = By.xpath(
			"(//div[contains(@class,'ant-modal-wrap') and not(contains(@style,'display: none'))]//div[contains(@class,'ant-modal-content')])[last()]");
	private static final By MODAL_CLOSE_BTN = By.xpath(
			"(//div[contains(@class,'ant-modal-wrap') and not(contains(@style,'display: none'))]//button[contains(@class,'ant-modal-close')])[last()]");

	// ---------- Template List (/superbill/inv-template-list) ----------
	private static final By LIST_SEARCH_BTN = By.xpath("//main//button[normalize-space()='Search']");
	private static final By LIST_RESET_BTN = By.xpath(
			"//main//button[.//span[@aria-label='reload'] or contains(normalize-space(),'Reset')]");
	private static final By TABLE_HEADERS = By.xpath("//main//thead//th");
	private static final By TABLE_ROWS = By.xpath("//main//tr[contains(@class,'ant-table-row')]");
	private static final By EMPTY_STATE = By.xpath(
			"//main//*[contains(@class,'ant-empty-description') or normalize-space()='No data']");

	// ---------- Create SuperBill (/inv-superbill) ----------
	private static final By CREATE_SUPERBILL_BTN = By.xpath("//main//button[contains(normalize-space(),'Create Super Bill')]");
	private static final By SB_SAVE_BTN = By.xpath("//main//button[normalize-space()='Save']");
	private static final By SB_ADD_ADHOC_BTN = By.xpath("//main//button[contains(normalize-space(),'Add ADHOC Codes')]");
	private static final By SB_CHECK_RULES_BTN = By.xpath("//main//button[contains(normalize-space(),'Check Rules')]");
	private static final By SB_AI_RULE_CHECK_BTN = By.xpath("//main//button[contains(normalize-space(),'AI Rule Check')]");
	private static final By SB_UNIT_INPUTS = By.cssSelector("main input.unit-input");
	private static final By SB_MODI_INPUTS = By.cssSelector("main input.modi-input");
	private static final By SB_CHECKBOXES = By.cssSelector("main input.ant-checkbox-input");

	// ---------- Common Ant Design ----------
	private static final By VISIBLE_DROPDOWN_OPTIONS = By.xpath(
			"(//div[contains(@class,'ant-select-dropdown') and not(contains(@class,'ant-select-dropdown-hidden'))])[last()]//div[contains(@class,'ant-select-item-option') and not(contains(@class,'ant-select-item-option-content'))]");
	private static final By ALL_FIELD_ERRORS = By.xpath(
			"//div[contains(@class,'ant-form-item-explain-error')][normalize-space()!='']");

	private final WebDriver pageDriver;
	private String lastToast = "";

	public SuperbillTemplatePage(WebDriver driver) {
		if (driver == null) {
			throw new IllegalArgumentException("WebDriver is NULL. Initialize driver before creating SuperbillTemplatePage.");
		}
		this.pageDriver = driver;
		PageFactory.initElements(driver, this);
	}

	private String baseUrl() {
		return ConfigReader.get("app.url").replaceAll("/$", "");
	}

	// ---------------- Dynamic Faker Data Generators ----------------

	public String generateUniqueTemplateName(String prefix) {
		String word = FAKER.lorem().word().replaceAll("[^A-Za-z]", "");
		if (word.length() > 8) {
			word = word.substring(0, 8);
		}
		if (word.isEmpty()) {
			word = "Panel";
		}
		return prefix + "_" + word + "_" + FAKER.number().digits(5);
	}

	public String generateUniqueGroupName(String prefix) {
		String word = FAKER.commerce().department().replaceAll("[^A-Za-z]", "");
		if (word.length() > 8) {
			word = word.substring(0, 8);
		}
		if (word.isEmpty()) {
			word = "Grp";
		}
		return prefix + "_" + word + "_" + FAKER.number().digits(4);
	}

	public String generateLongString(int length) {
		StringBuilder sb = new StringBuilder();
		while (sb.length() < length) {
			sb.append(FAKER.lorem().characters(30, false, false));
		}
		return sb.substring(0, length);
	}

	public String generateRandomModifier() {
		String[] mods = { "25", "59", "76", "91", "LT", "RT" };
		return mods[FAKER.number().numberBetween(0, mods.length)];
	}

	// ---------------- Visibility & Navigation ----------------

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

	public void openSuperBillTemplateFromSidebar() {
		if (!isVisible(SUPERBILL_TEMPLATE_MENU) && isVisible(PRACTICE_DETAILS_MENU)) {
			safeClickLocator(PRACTICE_DETAILS_MENU);
		}
		if (isVisible(SUPERBILL_TEMPLATE_MENU)) {
			safeClickLocator(SUPERBILL_TEMPLATE_MENU);
		} else {
			goToUrl(baseUrl() + "/superbill/template/create");
		}
		waitForPageReady();
		waitForVisibleLocator(TEMPLATE_NAME_INPUT);
	}

	public void openCreateTemplatePage() {
		goToUrl(baseUrl() + "/superbill/template/create");
		waitForPageReady();
		waitForAntSpinnersToDisappear();
		if (!isVisible(TEMPLATE_NAME_INPUT)) {
			openSuperBillTemplateFromSidebar();
		}
		waitForVisibleLocator(TEMPLATE_NAME_INPUT);
		waitForAntSpinnersToDisappear();
	}

	public void openTemplateListPage() {
		goToUrl(baseUrl() + "/superbill/inv-template-list");
		waitForPageReady();
		waitForVisibleLocator(TEMPLATE_NAME_INPUT);
		waitForAntSpinnersToDisappear();
	}

	public boolean isCreatePageElementsDisplayed() {
		return isVisible(selectBoxById("doid"))
				&& isVisible(TEMPLATE_NAME_INPUT)
				&& !pageDriver.findElements(IS_DEFAULT_CHECKBOX).isEmpty()
				&& isVisible(ADD_TEMPLATE_BTN)
				&& isVisible(CLOSE_BTN)
				&& isVisible(BACK_BTN);
	}

	public boolean isEditModeDisplayed() {
		return getApplnUrl().contains("mode=edit") || isVisible(UPDATE_BTN) || isVisible(GROUP_NAME_INPUT);
	}

	public boolean isViewModeDisplayed() {
		return getApplnUrl().contains("mode=view")
				|| (isPhysicianFieldDisabled() && isTemplateNameDisabled() && !isVisible(UPDATE_BTN));
	}

	public boolean isOnTemplateListPage() {
		return getApplnUrl().contains("/superbill/inv-template-list")
				|| getMainText().contains("Superbill Template List");
	}

	public boolean isPhysicianFieldDisabled() {
		List<WebElement> els = pageDriver.findElements(PHYSICIAN_INPUT);
		if (els.isEmpty()) {
			return false;
		}
		String disabledProp = getDomProperty(els.get(0), "disabled");
		if ("true".equalsIgnoreCase(disabledProp)) {
			return true;
		}
		List<WebElement> disabledSelect = pageDriver.findElements(By.xpath(
				"//main//input[@id='doid']/ancestor::div[contains(@class,'ant-select-disabled')]"));
		return !disabledSelect.isEmpty();
	}

	public boolean isTemplateNameDisabled() {
		List<WebElement> els = pageDriver.findElements(TEMPLATE_NAME_INPUT);
		return !els.isEmpty() && ("true".equalsIgnoreCase(getDomProperty(els.get(0), "disabled"))
				|| "true".equalsIgnoreCase(getDomProperty(els.get(0), "readOnly")));
	}

	public boolean isIsDefaultDisabled() {
		List<WebElement> els = pageDriver.findElements(IS_DEFAULT_CHECKBOX);
		return !els.isEmpty() && "true".equalsIgnoreCase(getDomProperty(els.get(0), "disabled"));
	}

	public String getMainText() {
		List<WebElement> mains = pageDriver.findElements(By.tagName("main"));
		if (!mains.isEmpty()) {
			return mains.get(0).getText().replaceAll("\\s+", " ").trim();
		}
		return pageDriver.findElement(By.tagName("body")).getText().replaceAll("\\s+", " ").trim();
	}

	// ---------------- Ant Design Dropdown Helpers ----------------

	private By selectBoxById(String id) {
		return By.xpath("//main//input[@id='" + id + "']/ancestor::div[contains(@class,'ant-select-selector')]");
	}

	private By selectedItemById(String id) {
		return By.xpath("//main//input[@id='" + id + "']/ancestor::div[contains(@class,'ant-select-selector')]//span[contains(@class,'ant-select-selection-item')]");
	}

	private void waitForDropdownsClosed() {
		try {
			explicitWaitDriver(3).until(d -> d.findElements(By.xpath(
					"//div[contains(@class,'ant-select-dropdown') and not(contains(@class,'ant-select-dropdown-hidden'))]"))
					.isEmpty());
		} catch (Exception ignored) {
		}
	}

	private void closeActiveDropdown() {
		try {
			pageDriver.switchTo().activeElement().sendKeys(Keys.ESCAPE);
		} catch (Exception ignored) {
		}
		waitForDropdownsClosed();
	}

	public By openSelectById(String id) {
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
								+ "']/ancestor::div[contains(@class,'ant-select-dropdown')][1]//div[contains(@class,'ant-select-item-option') and not(contains(@class,'ant-select-item-option-content'))]");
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

	public List<String> getDropdownOptionsById(String id, String filterText) {
		By optLoc = openSelectById(id);
		List<WebElement> inputs = pageDriver.findElements(By.id(id));
		boolean isReadOnly = !inputs.isEmpty() && "true".equalsIgnoreCase(getDomProperty(inputs.get(0), "readOnly"));
		if (filterText != null && !filterText.isEmpty() && !isReadOnly && !inputs.isEmpty()) {
			inputs.get(0).sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.DELETE);
			inputs.get(0).sendKeys(filterText);
			waitForAntSpinnersToDisappear();
		}
		List<WebElement> opts = waitForDropdownOptions(optLoc, 8);
		if (opts.isEmpty()) {
			opts = waitForDropdownOptions(VISIBLE_DROPDOWN_OPTIONS, 4);
		}
		List<String> values = new ArrayList<>();
		if (isReadOnly && (filterText == null || filterText.isEmpty())) {
			// Collect across virtual-scroll holder so options beyond top 10 are included
			Set<String> collected = new LinkedHashSet<>();
			By holderLoc = By.xpath(
					"(//div[contains(@class,'ant-select-dropdown') and not(contains(@class,'ant-select-dropdown-hidden'))])[last()]//div[contains(@class,'rc-virtual-list-holder')]");
			JavascriptExecutor jse = (JavascriptExecutor) pageDriver;
			for (int step = 0; step < 120; step++) {
				List<WebElement> cur = pageDriver.findElements(optLoc);
				if (cur.isEmpty()) {
					cur = pageDriver.findElements(VISIBLE_DROPDOWN_OPTIONS);
				}
				for (WebElement o : cur) {
					try {
						String txt = optionLabel(o);
						if (!txt.isEmpty()) {
							collected.add(txt);
						}
					} catch (StaleElementReferenceException ignored) {
					}
				}
				List<WebElement> holders = pageDriver.findElements(holderLoc);
				if (holders.isEmpty()) {
					break;
				}
				Object moved = jse.executeScript(
						"var el = arguments[0]; var prev = el.scrollTop; el.scrollTop = prev + 220; return el.scrollTop > prev;",
						holders.get(0));
				if (!Boolean.TRUE.equals(moved)) {
					break;
				}
			}
			values.addAll(collected);
		} else {
			for (WebElement opt : opts) {
				try {
					String txt = optionLabel(opt);
					if (!txt.isEmpty()) {
						values.add(txt);
					}
				} catch (StaleElementReferenceException ignored) {
				}
			}
		}
		closeActiveDropdown();
		return values;
	}

	public String selectDropdownById(String id, String preferredText, boolean fallbackToFirstValid) {
		By optLoc = openSelectById(id);
		List<WebElement> opts = waitForDropdownOptions(optLoc, 10);
		if (opts.isEmpty()) {
			opts = waitForDropdownOptions(VISIBLE_DROPDOWN_OPTIONS, 5);
		}
		if (preferredText != null && !preferredText.trim().isEmpty()) {
			List<WebElement> inputs = pageDriver.findElements(By.id(id));
			boolean isReadOnly = !inputs.isEmpty() && "true".equalsIgnoreCase(getDomProperty(inputs.get(0), "readOnly"));
			if (!inputs.isEmpty() && !isReadOnly) {
				try {
					inputs.get(0).sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.DELETE);
					inputs.get(0).sendKeys(preferredText.trim());
					waitForAntSpinnersToDisappear();
				} catch (Exception ignored) {
				}
				String needle = preferredText.trim().toLowerCase();
				try {
					explicitWaitDriver(4).until(d -> {
						for (WebElement o : d.findElements(optLoc)) {
							try {
								if (optionLabel(o).toLowerCase().contains(needle)) {
									return true;
								}
							} catch (StaleElementReferenceException ignored) {
							}
						}
						return false;
					});
				} catch (Exception ignored) {
				}
				opts = pageDriver.findElements(optLoc);
				if (opts.isEmpty()) {
					opts = pageDriver.findElements(VISIBLE_DROPDOWN_OPTIONS);
				}
			} else if (isReadOnly) {
				// Non-searchable Ant Design virtual-scroll dropdown: scroll virtual holder until matching option renders
				WebElement foundByScroll = scrollVirtualDropdownToMatch(optLoc, preferredText.trim());
				if (foundByScroll != null) {
					String chosen = optionLabel(foundByScroll);
					jsClick(foundByScroll);
					waitForDropdownsClosed();
					waitForAntSpinnersToDisappear();
					String sel = getSelectedDropdownText(id);
					return sel.isEmpty() ? chosen : sel;
				}
				opts = pageDriver.findElements(optLoc);
				if (opts.isEmpty()) {
					opts = pageDriver.findElements(VISIBLE_DROPDOWN_OPTIONS);
				}
			}
		}

		WebElement match = null;
		if (preferredText != null && !preferredText.trim().isEmpty()) {
			String needle = preferredText.trim().toLowerCase();
			for (WebElement opt : opts) {
				try {
					String label = optionLabel(opt);
					if (label.equalsIgnoreCase(preferredText.trim())) {
						match = opt;
						break;
					}
					if (match == null && label.toLowerCase().contains(needle)) {
						match = opt;
					}
				} catch (StaleElementReferenceException ignored) {
				}
			}
		}
		if (match == null && fallbackToFirstValid) {
			for (WebElement opt : opts) {
				try {
					String label = optionLabel(opt);
					if (!label.isEmpty() && !label.equalsIgnoreCase("Select")
							&& !label.equalsIgnoreCase("Select One")
							&& !label.equalsIgnoreCase("Select Physician")) {
						match = opt;
						break;
					}
				} catch (StaleElementReferenceException ignored) {
				}
			}
		}
		if (match == null) {
			closeActiveDropdown();
			return "";
		}
		String chosen = optionLabel(match);
		jsClick(match);
		waitForDropdownsClosed();
		waitForAntSpinnersToDisappear();
		String selected = getSelectedDropdownText(id);
		return selected.isEmpty() ? chosen : selected;
	}

	private WebElement scrollVirtualDropdownToMatch(By optLoc, String preferredText) {
		String needle = preferredText.toLowerCase();
		By holderLoc = By.xpath(
				"(//div[contains(@class,'ant-select-dropdown') and not(contains(@class,'ant-select-dropdown-hidden'))])[last()]//div[contains(@class,'rc-virtual-list-holder')]");
		JavascriptExecutor jse = (JavascriptExecutor) pageDriver;
		for (int step = 0; step < 250; step++) {
			List<WebElement> opts = pageDriver.findElements(optLoc);
			if (opts.isEmpty()) {
				opts = pageDriver.findElements(VISIBLE_DROPDOWN_OPTIONS);
			}
			for (WebElement o : opts) {
				try {
					String label = optionLabel(o);
					if (label.toLowerCase().contains(needle)) {
						return o;
					}
				} catch (StaleElementReferenceException ignored) {
				}
			}
			List<WebElement> holders = pageDriver.findElements(holderLoc);
			if (holders.isEmpty()) {
				break;
			}
			WebElement holder = holders.get(0);
			Object moved = jse.executeScript(
					"var el = arguments[0]; var prev = el.scrollTop; el.scrollTop = prev + 220; return el.scrollTop > prev;",
					holder);
			if (!Boolean.TRUE.equals(moved)) {
				break;
			}
		}
		return null;
	}

	private String optionLabel(WebElement opt) {
		String title = opt.getDomAttribute("title");
		if (title != null && !title.trim().isEmpty()) {
			return title.trim();
		}
		return opt.getText().trim();
	}

	public String getSelectedDropdownText(String id) {
		List<WebElement> items = pageDriver.findElements(selectedItemById(id));
		if (items.isEmpty()) {
			return "";
		}
		try {
			String title = items.get(0).getDomAttribute("title");
			if (title != null && !title.trim().isEmpty()) {
				return title.trim();
			}
			return items.get(0).getText().trim();
		} catch (StaleElementReferenceException e) {
			return "";
		}
	}

	// ---------------- Create / Edit Template Form Actions ----------------

	public void enterTemplateName(String name) {
		waitForAntSpinnersToDisappear();
		if (!isVisible(TEMPLATE_NAME_INPUT)) {
			openCreateTemplatePage();
		}
		if (isTemplateNameDisabled()) {
			return;
		}
		safeTypeLocator(TEMPLATE_NAME_INPUT, name);
	}

	public String getTemplateNameValue() {
		List<WebElement> els = pageDriver.findElements(TEMPLATE_NAME_INPUT);
		if (els.isEmpty()) {
			return "";
		}
		String v = getDomProperty(els.get(0), "value");
		return v == null ? "" : v;
	}

	public boolean isDefaultChecked() {
		List<WebElement> els = pageDriver.findElements(IS_DEFAULT_CHECKBOX);
		return !els.isEmpty() && els.get(0).isSelected();
	}

	public void setIsDefault(boolean desired) {
		WebElement cb = waitUntilFluent(d -> {
			List<WebElement> els = d.findElements(IS_DEFAULT_CHECKBOX);
			return els.isEmpty() ? null : els.get(0);
		});
		if (cb.isSelected() != desired) {
			scrollElementToCenter(cb);
			jsClick(cb);
		}
	}

	public void clickAddTemplate() {
		lastToast = "";
		LATEST_TOAST.set("");
		safeClickLocator(ADD_TEMPLATE_BTN);
		if (getVisibleFieldErrorCount() == 0) {
			lastToast = waitForToastMessage(8);
			LATEST_TOAST.set(lastToast);
		}
		waitForAntSpinnersToDisappear();
	}

	public void clickUpdate() {
		lastToast = "";
		LATEST_TOAST.set("");
		safeClickLocator(UPDATE_BTN);
		lastToast = waitForToastMessage(8);
		LATEST_TOAST.set(lastToast);
		waitForAntSpinnersToDisappear();
	}

	public void clickClose() {
		safeClickLocator(CLOSE_BTN);
		waitForPageReady();
		waitForAntSpinnersToDisappear();
	}

	public void clickBack() {
		safeClickLocator(BACK_BTN);
		waitForPageReady();
		waitForAntSpinnersToDisappear();
	}

	/**
	 * Helper: creates a fresh physician (when physicianName is null/empty) or uses preferred physician,
	 * creates a Superbill Template, waits for Edit mode redirect, and returns {physician, templateName, editUrl}.
	 */
	public Map<String, String> createTemplateAndOpenEdit(String preferredPhysician, String templateName, boolean isDefault) {
		String physician = preferredPhysician;
		if (physician == null || physician.trim().isEmpty()) {
			PhysicianWorkingHoursPage pwh = new PhysicianWorkingHoursPage(pageDriver);
			Map<String, String> phys = pwh.createNewPhysicianForE2E(DEFAULT_LOCATION);
			physician = phys.get("firstName");
		}
		openCreateTemplatePage();
		String selectedPhys = selectDropdownById("doid", physician, true);
		String tplName = (templateName == null || templateName.isEmpty())
				? generateUniqueTemplateName("AutoTpl")
				: templateName;
		enterTemplateName(tplName);
		setIsDefault(isDefault);
		clickAddTemplate();

		explicitWaitDriver(15).until(d -> d.getCurrentUrl().contains("mode=edit")
				|| !d.findElements(GROUP_NAME_INPUT).isEmpty());
		waitForEditTemplateHydrated();

		Map<String, String> info = new LinkedHashMap<>();
		info.put("physician", selectedPhys);
		info.put("physicianSearchKey", physician);
		info.put("templateName", tplName);
		info.put("editUrl", getApplnUrl());
		return info;
	}

	/**
	 * Waits until React has finished fetching and hydrating the Edit/View Superbill Template form
	 * (Template Name input populated and spinners gone) so subsequent edits are never overwritten.
	 */
	public void waitForEditTemplateHydrated() {
		waitForPageReady();
		waitForAntSpinnersToDisappear();
		try {
			fluentWaitFor(15, 250).until(d -> !getTemplateNameValue().isEmpty());
		} catch (TimeoutException ignored) {
		}
		waitForAntSpinnersToDisappear();
	}

	public void waitForToastsGone() {
		By toastLocator = By.xpath(
				"//div[contains(@class,'ant-message-notice') or contains(@class,'ant-notification-notice')]");
		try {
			explicitWaitDriver(5).until(d -> d.findElements(toastLocator).isEmpty());
		} catch (Exception ignored) {
		}
	}

	// ---------------- Edit Mode: Groups & Codes Actions ----------------

	public void enterGroupName(String groupName) {
		waitForEditTemplateHydrated();
		safeTypeLocator(GROUP_NAME_INPUT, groupName);
		if (groupName != null && !groupName.isEmpty()) {
			try {
				fluentWaitFor(4, 200).until(d -> {
					List<WebElement> els = d.findElements(GROUP_NAME_INPUT);
					if (els.isEmpty()) {
						return false;
					}
					String v = getDomProperty(els.get(0), "value");
					return v != null && v.equals(groupName);
				});
			} catch (TimeoutException ignored) {
			}
		}
	}

	public void clickAddGroup() {
		waitForToastsGone();
		int beforeCount = getGroupCount();
		lastToast = "";
		LATEST_TOAST.set("");
		safeClickLocator(ADD_GROUP_BTN);
		try {
			fluentWaitFor(8, 250).until(d -> getGroupCount() > beforeCount
					|| getVisibleFieldErrorCount() > 0
					|| !waitForToastMessage(1).isEmpty());
		} catch (TimeoutException ignored) {
		}
		String t = waitForToastMessage(3);
		if (!t.isEmpty()) {
			lastToast = t;
			LATEST_TOAST.set(lastToast);
		}
		waitForAntSpinnersToDisappear();
	}

	public void addGroup(String groupName) {
		enterGroupName(groupName);
		clickAddGroup();
	}

	public List<String> getGroupNames() {
		List<String> names = new ArrayList<>();
		for (WebElement el : pageDriver.findElements(GROUP_TITLES)) {
			try {
				String t = el.getDomAttribute("title");
				String txt = (t != null && !t.trim().isEmpty()) ? t.trim() : el.getText().trim();
				if (!txt.isEmpty()) {
					names.add(txt);
				}
			} catch (StaleElementReferenceException ignored) {
			}
		}
		return names;
	}

	public int getGroupCount() {
		return pageDriver.findElements(GROUP_CARDS).size();
	}

	public boolean groupCardHasAddCodesAndDelete(String groupName) {
		By card = groupCardByName(groupName);
		if (pageDriver.findElements(card).isEmpty()) {
			return false;
		}
		WebElement el = pageDriver.findElement(card);
		boolean hasAdd = !el.findElements(By.cssSelector(".sb-pill-btn-add")).isEmpty();
		boolean hasDel = !el.findElements(By.cssSelector(".sb-pill-btn-delete")).isEmpty();
		return hasAdd && hasDel;
	}

	private By groupCardByName(String groupName) {
		return By.xpath("//main//div[contains(@class,'sb-group-card')][.//span[contains(@class,'sb-group-title') and (normalize-space()='"
				+ groupName + "' or @title='" + groupName + "')]]");
	}

	public void clickAddCodesOnGroup(String groupName) {
		By btn = (groupName != null && !groupName.isEmpty())
				? By.xpath("//main//div[contains(@class,'sb-group-card')][.//span[contains(@class,'sb-group-title') and (normalize-space()='"
						+ groupName + "' or @title='" + groupName + "')]]//button[contains(@class,'sb-pill-btn-add')]")
				: By.xpath("(//main//button[contains(@class,'sb-pill-btn-add')])[1]");
		safeClickLocator(btn);
		waitForVisibleLocator(ACTIVE_MODAL);
		waitForAntSpinnersToDisappear();
	}

	public void deleteGroup(String groupName) {
		int beforeCount = getGroupCount();
		By delBtn = (groupName != null && !groupName.isEmpty())
				? By.xpath("//main//div[contains(@class,'sb-group-card')][.//span[contains(@class,'sb-group-title') and (normalize-space()='"
						+ groupName + "' or @title='" + groupName + "')]]//button[contains(@class,'sb-pill-btn-delete')]")
				: By.xpath("(//main//button[contains(@class,'sb-pill-btn-delete')])[1]");
		safeClickLocator(delBtn);
		// Confirm modal/popconfirm if prompted ("Delete Group?" -> "Delete")
		By confirmBtn = By.xpath(
				"(//div[contains(@class,'ant-modal-wrap') and not(contains(@style,'display: none'))]//div[contains(@class,'ant-modal-content')] | //div[contains(@class,'ant-popover-inner')])//button[normalize-space()='Delete' or normalize-space()='Remove' or normalize-space()='Yes' or normalize-space()='OK']");
		try {
			WebElement c = explicitWaitDriver(5).until(ExpectedConditions.elementToBeClickable(confirmBtn));
			jsClick(c);
		} catch (Exception ignored) {
		}
		try {
			fluentWaitFor(8, 250).until(d -> getGroupCount() < beforeCount);
		} catch (TimeoutException ignored) {
		}
		waitForAntSpinnersToDisappear();
	}

	public boolean isGroupEditControlPresent(String groupName) {
		By card = groupCardByName(groupName);
		List<WebElement> cards = pageDriver.findElements(card);
		if (cards.isEmpty()) {
			return false;
		}
		WebElement header = cards.get(0).findElement(By.cssSelector(".sb-group-header"));
		List<WebElement> editCtrls = header.findElements(By.xpath(
				".//button[contains(translate(@title,'EDIT','edit'),'edit') or contains(normalize-space(),'Edit') or .//span[@aria-label='edit']] | .//input"));
		return !editCtrls.isEmpty();
	}

	public boolean tryRenameGroup(String oldName, String newName) {
		if (!isGroupEditControlPresent(oldName)) {
			return false;
		}
		WebElement header = pageDriver.findElement(groupCardByName(oldName)).findElement(By.cssSelector(".sb-group-header"));
		List<WebElement> editBtns = header.findElements(By.xpath(
				".//button[contains(translate(@title,'EDIT','edit'),'edit') or contains(normalize-space(),'Edit') or .//span[@aria-label='edit']]"));
		if (!editBtns.isEmpty()) {
			jsClick(editBtns.get(0));
		}
		List<WebElement> inputs = header.findElements(By.tagName("input"));
		if (inputs.isEmpty()) {
			return false;
		}
		inputs.get(0).sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.DELETE, newName, Keys.ENTER);
		waitForAntSpinnersToDisappear();
		return true;
	}

	public List<String> getCategoryHeadersInGroup(String groupName) {
		By loc = (groupName != null && !groupName.isEmpty())
				? By.xpath("//main//div[contains(@class,'sb-group-card')][.//span[contains(@class,'sb-group-title') and (normalize-space()='"
						+ groupName + "' or @title='" + groupName + "')]]//span[contains(@class,'sb-code-category-badge')]")
				: By.cssSelector("main .sb-code-category-badge");
		List<String> badges = new ArrayList<>();
		for (WebElement b : pageDriver.findElements(loc)) {
			String txt = b.getText().trim();
			if (!txt.isEmpty()) {
				badges.add(txt);
			}
		}
		return badges;
	}

	public List<String> getCodesInGroup(String groupName) {
		By loc = (groupName != null && !groupName.isEmpty())
				? By.xpath("//main//div[contains(@class,'sb-group-card')][.//span[contains(@class,'sb-group-title') and (normalize-space()='"
						+ groupName + "' or @title='" + groupName + "')]]//td[contains(@class,'sb-code-pill')]")
				: By.cssSelector("main td.sb-code-pill");
		List<String> codes = new ArrayList<>();
		for (WebElement c : pageDriver.findElements(loc)) {
			String txt = c.getText().trim();
			if (!txt.isEmpty()) {
				codes.add(txt);
			}
		}
		return codes;
	}

	public int countCodeOccurrencesInGroup(String groupName, String code) {
		int count = 0;
		for (String c : getCodesInGroup(groupName)) {
			if (c.equalsIgnoreCase(code.trim())) {
				count++;
			}
		}
		return count;
	}

	public boolean isGroupEmptyStateDisplayed() {
		return !pageDriver.findElements(By.cssSelector("main .sb-group-empty")).isEmpty()
				|| getMainText().toLowerCase().contains("no codes");
	}

	public void clickDeleteIconForCode(String code) {
		By delLoc = (code != null && !code.isEmpty())
				? By.xpath("//main//table[contains(@class,'sb-codes-table')]//tr[./td[contains(@class,'sb-code-pill') and normalize-space()='"
						+ code + "']]//button[contains(@class,'sb-code-delete-btn')]")
				: By.xpath("(//main//button[contains(@class,'sb-code-delete-btn')])[1]");
		safeClickLocator(delLoc);
		waitForVisibleLocator(By.xpath(
				"(//div[contains(@class,'ant-modal-wrap') and not(contains(@style,'display: none'))]//div[contains(@class,'ant-modal-content')] | //div[contains(@class,'ant-popover-inner')])//button[normalize-space()='Remove' or normalize-space()='Cancel']"));
	}

	public void clickRemoveCodeModalButton(String buttonText) {
		int beforeCount = getCodesInGroup("").size();
		lastToast = "";
		LATEST_TOAST.set("");
		By btnLoc = By.xpath(
				"(//div[contains(@class,'ant-modal-wrap') and not(contains(@style,'display: none'))]//div[contains(@class,'ant-modal-content')] | //div[contains(@class,'ant-popover-inner')])//button[normalize-space()='"
						+ buttonText + "']");
		safeClickLocator(btnLoc);
		if ("Remove".equalsIgnoreCase(buttonText)) {
			try {
				fluentWaitFor(8, 250).until(d -> getCodesInGroup("").size() < beforeCount);
			} catch (TimeoutException ignored) {
			}
			lastToast = waitForToastMessage(4);
			LATEST_TOAST.set(lastToast);
		}
		waitForAntSpinnersToDisappear();
	}

	// ---------------- Add Codes Modal Actions ----------------

	public boolean isAddCodesModalOpen() {
		return isVisible(ACTIVE_MODAL);
	}

	public void closeAddCodesModalIfOpen() {
		if (isVisible(MODAL_CLOSE_BTN)) {
			try {
				jsClick(pageDriver.findElement(MODAL_CLOSE_BTN));
			} catch (Exception ignored) {
			}
			try {
				explicitWaitDriver(4).until(d -> d.findElements(ACTIVE_MODAL).isEmpty());
			} catch (Exception ignored) {
			}
		}
	}

	public List<String> getModalCodeTypeOptions() {
		WebElement modal = waitForVisibleLocator(ACTIVE_MODAL);
		WebElement sel = modal.findElement(By.xpath(".//div[contains(@class,'ant-select-selector')]"));
		scrollElementToCenter(sel);
		sel.click();
		List<WebElement> opts = waitForDropdownOptions(VISIBLE_DROPDOWN_OPTIONS, 8);
		Set<String> unique = new LinkedHashSet<>();
		for (WebElement o : opts) {
			try {
				String t = optionLabel(o);
				if (!t.isEmpty()) {
					unique.add(t);
				}
			} catch (StaleElementReferenceException ignored) {
			}
		}
		closeActiveDropdown();
		return new ArrayList<>(unique);
	}

	public void selectModalCodeType(String codeType) {
		WebElement modal = waitForVisibleLocator(ACTIVE_MODAL);
		WebElement sel = modal.findElement(By.xpath(".//div[contains(@class,'ant-select-selector')]"));
		scrollElementToCenter(sel);
		sel.click();
		List<WebElement> opts = waitForDropdownOptions(VISIBLE_DROPDOWN_OPTIONS, 8);
		for (WebElement o : opts) {
			try {
				if (optionLabel(o).equalsIgnoreCase(codeType.trim())) {
					jsClick(o);
					waitForDropdownsClosed();
					waitForAntSpinnersToDisappear();
					return;
				}
			} catch (StaleElementReferenceException ignored) {
			}
		}
		closeActiveDropdown();
	}

	public void enterModalCode(String code) {
		WebElement modal = waitForVisibleLocator(ACTIVE_MODAL);
		List<WebElement> inputs = modal.findElements(By.xpath(".//input[@type='text']"));
		if (!inputs.isEmpty()) {
			inputs.get(0).sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.DELETE);
			if (code != null && !code.isEmpty()) {
				inputs.get(0).sendKeys(code);
			}
		}
	}

	public void enterModalDescription(String desc) {
		WebElement modal = waitForVisibleLocator(ACTIVE_MODAL);
		List<WebElement> inputs = modal.findElements(By.xpath(".//input[@type='text']"));
		if (inputs.size() >= 2) {
			inputs.get(1).sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.DELETE);
			if (desc != null && !desc.isEmpty()) {
				inputs.get(1).sendKeys(desc);
			}
		}
	}

	public String getModalCodeInputValue() {
		WebElement modal = waitForVisibleLocator(ACTIVE_MODAL);
		List<WebElement> inputs = modal.findElements(By.xpath(".//input[@type='text']"));
		if (inputs.isEmpty()) {
			return "";
		}
		String v = getDomProperty(inputs.get(0), "value");
		return v == null ? "" : v;
	}

	public String getModalDescriptionInputValue() {
		WebElement modal = waitForVisibleLocator(ACTIVE_MODAL);
		List<WebElement> inputs = modal.findElements(By.xpath(".//input[@type='text']"));
		if (inputs.size() < 2) {
			return "";
		}
		String v = getDomProperty(inputs.get(1), "value");
		return v == null ? "" : v;
	}

	public void clickModalSearch() {
		WebElement modal = waitForVisibleLocator(ACTIVE_MODAL);
		WebElement btn = modal.findElement(By.xpath(".//button[contains(normalize-space(),'Search')]"));
		scrollElementToCenter(btn);
		jsClick(btn);
		waitForModalTableSettled();
	}

	public void clickModalAlphabet(String letterOrAll) {
		WebElement modal = waitForVisibleLocator(ACTIVE_MODAL);
		By alphaLoc = By.xpath(".//*[self::button or self::span or self::a or self::div][normalize-space()='"
				+ letterOrAll + "']");
		List<WebElement> els = modal.findElements(alphaLoc);
		for (WebElement el : els) {
			try {
				if (displayedMethod(el)) {
					jsClick(el);
					waitForModalTableSettled();
					return;
				}
			} catch (StaleElementReferenceException ignored) {
			}
		}
	}

	private void waitForModalTableSettled() {
		waitForAntSpinnersToDisappear();
		try {
			fluentWaitFor(10, 250).until(d -> {
				List<WebElement> modals = d.findElements(ACTIVE_MODAL);
				if (modals.isEmpty()) {
					return true;
				}
				WebElement m = modals.get(0);
				if (!m.findElements(By.cssSelector(".ant-spin-spinning")).isEmpty()) {
					return false;
				}
				return !m.findElements(By.xpath(".//tr[contains(@class,'ant-table-row')]")).isEmpty()
						|| !m.findElements(By.xpath(".//*[contains(@class,'ant-empty-description') or normalize-space()='No data']")).isEmpty();
			});
		} catch (TimeoutException ignored) {
		}
	}

	public List<String> getModalResultRowTexts() {
		List<String> rows = new ArrayList<>();
		List<WebElement> modals = pageDriver.findElements(ACTIVE_MODAL);
		if (modals.isEmpty()) {
			return rows;
		}
		for (WebElement tr : modals.get(0).findElements(By.xpath(".//tr[contains(@class,'ant-table-row')]"))) {
			try {
				String txt = tr.getText().replaceAll("\\s+", " ").trim();
				if (!txt.isEmpty()) {
					rows.add(txt);
				}
			} catch (StaleElementReferenceException ignored) {
			}
		}
		return rows;
	}

	public boolean isModalNoDataDisplayed() {
		List<WebElement> modals = pageDriver.findElements(ACTIVE_MODAL);
		if (modals.isEmpty()) {
			return false;
		}
		return !modals.get(0).findElements(By.xpath(
				".//*[contains(@class,'ant-empty-description') or normalize-space()='No data']")).isEmpty();
	}

	public boolean hasModalPaginationAndNavigate() {
		List<WebElement> modals = pageDriver.findElements(ACTIVE_MODAL);
		if (modals.isEmpty()) {
			return false;
		}
		WebElement modal = modals.get(0);
		List<WebElement> nextBtns = modal.findElements(By.xpath(
				".//li[contains(@class,'ant-pagination-next') and not(contains(@class,'ant-pagination-disabled'))]"));
		if (nextBtns.isEmpty()) {
			return true; // Single page of results — no next page to click
		}
		List<String> page1Rows = getModalResultRowTexts();
		jsClick(nextBtns.get(0));
		waitForModalTableSettled();
		List<String> page2Rows = getModalResultRowTexts();
		List<WebElement> prevBtns = pageDriver.findElement(ACTIVE_MODAL).findElements(By.xpath(
				".//li[contains(@class,'ant-pagination-prev') and not(contains(@class,'ant-pagination-disabled'))]"));
		if (!prevBtns.isEmpty()) {
			jsClick(prevBtns.get(0));
			waitForModalTableSettled();
		}
		return !page2Rows.isEmpty() && (!page1Rows.equals(page2Rows) || page2Rows.size() > 0);
	}

	/**
	 * Opens + Add Codes on groupName, selects codeType, searches code (or blank if code is empty to pick first available),
	 * clicks Add on the matching row, and returns the exact added code text.
	 */
	public String addCodeToGroup(String groupName, String codeType, String codeQuery) {
		clickAddCodesOnGroup(groupName);
		selectModalCodeType(codeType);
		enterModalCode(codeQuery == null ? "" : codeQuery);
		enterModalDescription("");
		clickModalSearch();

		List<WebElement> modals = pageDriver.findElements(ACTIVE_MODAL);
		if (modals.isEmpty()) {
			return "";
		}
		List<WebElement> rows = modals.get(0).findElements(By.xpath(".//tr[contains(@class,'ant-table-row')]"));
		if (rows.isEmpty()) {
			closeAddCodesModalIfOpen();
			return "";
		}
		WebElement targetRow = rows.get(0);
		if (codeQuery != null && !codeQuery.isEmpty()) {
			for (WebElement r : rows) {
				if (r.getText().toUpperCase().contains(codeQuery.trim().toUpperCase())) {
					targetRow = r;
					break;
				}
			}
		}
		String addedCode = targetRow.findElements(By.tagName("td")).get(0).getText().trim();
		WebElement addBtn = targetRow.findElement(By.xpath(".//button"));
		lastToast = "";
		LATEST_TOAST.set("");
		jsClick(addBtn);
		lastToast = waitForToastMessage(4);
		LATEST_TOAST.set(lastToast);
		closeAddCodesModalIfOpen();
		waitForAntSpinnersToDisappear();
		return addedCode;
	}

	// ---------------- Template List Page Actions ----------------

	public void selectPhysicianOnList(String physicianName) {
		selectDropdownById("doid", physicianName, true);
		waitForListTableSettled();
	}

	public void searchTemplateNameOnList(String text) {
		safeTypeLocator(TEMPLATE_NAME_INPUT, text);
		safeClickLocator(LIST_SEARCH_BTN);
		waitForListTableSettled();
	}

	public void clickListReset() {
		safeClickLocator(LIST_RESET_BTN);
		waitForAntSpinnersToDisappear();
		waitForListTableSettled();
	}

	public void waitForListTableSettled() {
		waitForAntSpinnersToDisappear();
		try {
			fluentWaitFor(10, 250).until(d -> d.findElements(By.cssSelector(".ant-spin-spinning")).isEmpty()
					&& (!d.findElements(TABLE_ROWS).isEmpty() || !d.findElements(EMPTY_STATE).isEmpty()));
		} catch (TimeoutException ignored) {
		}
	}

	public List<String> getListTableHeaders() {
		List<String> headers = new ArrayList<>();
		for (WebElement th : pageDriver.findElements(TABLE_HEADERS)) {
			String txt = th.getText().trim();
			if (!txt.isEmpty()) {
				headers.add(txt);
			}
		}
		return headers;
	}

	public List<Map<String, String>> getListRows() {
		List<Map<String, String>> data = new ArrayList<>();
		for (WebElement tr : pageDriver.findElements(TABLE_ROWS)) {
			try {
				List<WebElement> tds = tr.findElements(By.tagName("td"));
				if (tds.size() >= 4) {
					Map<String, String> row = new LinkedHashMap<>();
					row.put("templateName", tds.get(0).getText().trim());
					row.put("createdDate", tds.get(1).getText().trim());
					row.put("isDefault", tds.get(2).getText().trim());
					row.put("status", tds.get(3).getText().trim());
					data.add(row);
				}
			} catch (StaleElementReferenceException ignored) {
			}
		}
		return data;
	}

	public Map<String, String> findRowByTemplateName(String templateName) {
		for (Map<String, String> row : getListRows()) {
			if (row.get("templateName").equalsIgnoreCase(templateName.trim())) {
				return row;
			}
		}
		return null;
	}

	public void clickActionOnListRow(String templateName, String actionText) {
		By rowBtn;
		if (templateName != null && !templateName.isEmpty()) {
			rowBtn = By.xpath("//main//tr[contains(@class,'ant-table-row')][./td[1][normalize-space()='"
					+ templateName + "']]//button[contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'"
					+ actionText.toLowerCase() + "')]");
		} else {
			rowBtn = By.xpath("(//main//tr[contains(@class,'ant-table-row')]//button[contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'"
					+ actionText.toLowerCase() + "')])[1]");
		}
		lastToast = "";
		LATEST_TOAST.set("");
		safeClickLocator(rowBtn);
		// Handle confirmation modal if status toggle prompts
		if (actionText.toLowerCase().contains("active")) {
			By confirmBtn = By.xpath(
					"//div[contains(@class,'ant-modal-content') or contains(@class,'ant-popover-inner')]//button[contains(normalize-space(),'Yes') or normalize-space()='OK' or normalize-space()='Confirm']");
			try {
				WebElement c = explicitWaitDriver(2).until(ExpectedConditions.elementToBeClickable(confirmBtn));
				jsClick(c);
			} catch (Exception ignored) {
			}
			lastToast = waitForToastMessage(6);
			LATEST_TOAST.set(lastToast);
		}
		waitForPageReady();
		waitForAntSpinnersToDisappear();
	}

	public boolean clickStatusToggleOnListRow(String templateName) {
		By toggleLoc = (templateName != null && !templateName.isEmpty())
				? By.xpath("//main//tr[contains(@class,'ant-table-row')][./td[1][normalize-space()='"
						+ templateName + "']]//button[contains(normalize-space(),'Active') or contains(normalize-space(),'In Active') or contains(normalize-space(),'Inactive')]")
				: By.xpath("(//main//tr[contains(@class,'ant-table-row')]//button[contains(normalize-space(),'Active') or contains(normalize-space(),'In Active') or contains(normalize-space(),'Inactive')])[1]");
		if (pageDriver.findElements(toggleLoc).isEmpty()) {
			return false;
		}
		lastToast = "";
		LATEST_TOAST.set("");
		safeClickLocator(toggleLoc);
		By confirmBtn = By.xpath(
				"//div[contains(@class,'ant-modal-content') or contains(@class,'ant-popover-inner')]//button[contains(normalize-space(),'Yes') or normalize-space()='OK' or normalize-space()='Confirm']");
		try {
			WebElement c = explicitWaitDriver(2).until(ExpectedConditions.elementToBeClickable(confirmBtn));
			jsClick(c);
		} catch (Exception ignored) {
		}
		lastToast = waitForToastMessage(6);
		LATEST_TOAST.set(lastToast);
		waitForAntSpinnersToDisappear();
		waitForListTableSettled();
		return true;
	}

	public boolean hasListPaginationAndNavigate() {
		List<WebElement> nextBtns = pageDriver.findElements(By.xpath(
				"//main//li[contains(@class,'ant-pagination-next') and not(contains(@class,'ant-pagination-disabled'))]"));
		if (nextBtns.isEmpty()) {
			return true; // Only 1 page exists
		}
		List<Map<String, String>> p1 = getListRows();
		jsClick(nextBtns.get(0));
		waitForListTableSettled();
		List<Map<String, String>> p2 = getListRows();
		return !p2.isEmpty() && !p1.equals(p2);
	}

	// ---------------- Create SuperBill E2E Actions ----------------

	public String openCreateSuperBillForPhysician(String patientId, String physicianSearchKey, String locationName) {
		String pid = (patientId == null || patientId.isEmpty()) ? DEFAULT_PATIENT_ID : patientId;
		String loc = (locationName == null || locationName.isEmpty()) ? DEFAULT_LOCATION : locationName;
		goToUrl(baseUrl() + "/inv-superbill?pid=" + pid);
		waitForPageReady();
		waitForAntSpinnersToDisappear();
		waitForVisibleLocator(selectBoxById("doid"));

		String selectedPhys = selectDropdownById("doid", physicianSearchKey, false);
		if (selectedPhys.isEmpty() && physicianSearchKey != null) {
			// Fallback: extract token without "Dr " prefix / middle initial
			String[] parts = physicianSearchKey.replaceFirst("(?i)^Dr\\.?\\s+", "").trim().split("\\s+");
			if (parts.length > 0) {
				selectedPhys = selectDropdownById("doid", parts[0], true);
			}
		}
		selectDropdownById("oid", loc, true);
		safeClickLocator(CREATE_SUPERBILL_BTN);

		explicitWaitDriver(20).until(d -> d.getCurrentUrl().contains("superbillId=")
				|| !d.findElements(By.id("templateId")).isEmpty());
		waitForPageReady();
		waitForAntSpinnersToDisappear();
		return getApplnUrl();
	}

	public void waitForSuperBillHydrated() {
		waitForPageReady();
		waitForAntSpinnersToDisappear();
		try {
			fluentWaitFor(12, 250).until(d -> getSuperBillLoadedCodeInputCount() > 0
					|| !getSelectedTemplateInSuperBill().isEmpty());
		} catch (TimeoutException ignored) {
		}
		waitForAntSpinnersToDisappear();
	}

	public List<String> getSuperBillTemplateDropdownOptions() {
		return getDropdownOptionsById("templateId", "");
	}

	public String selectTemplateInSuperBill(String templateName) {
		String selected = selectDropdownById("templateId", templateName, false);
		waitForAntSpinnersToDisappear();
		if (templateName != null && !"Select".equalsIgnoreCase(templateName.trim())) {
			try {
				fluentWaitFor(8, 250).until(d -> getSuperBillLoadedCodeInputCount() > 0
						|| getMainText().contains("No codes mapped"));
			} catch (TimeoutException ignored) {
			}
		} else {
			try {
				fluentWaitFor(5, 250).until(d -> getSuperBillLoadedCodeInputCount() == 0);
			} catch (TimeoutException ignored) {
			}
		}
		return selected;
	}

	public String getSelectedTemplateInSuperBill() {
		return getSelectedDropdownText("templateId");
	}

	public int getSuperBillLoadedCodeInputCount() {
		return pageDriver.findElements(SB_UNIT_INPUTS).size();
	}

	public void setFirstUnitAndModifier(String units, String modifier) {
		List<WebElement> unitInputs = pageDriver.findElements(SB_UNIT_INPUTS);
		if (!unitInputs.isEmpty() && units != null) {
			WebElement u = unitInputs.get(0);
			scrollElementToCenter(u);
			u.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.DELETE);
			u.sendKeys(units);
		}
		List<WebElement> modiInputs = pageDriver.findElements(SB_MODI_INPUTS);
		if (!modiInputs.isEmpty() && modifier != null) {
			WebElement m = modiInputs.get(0);
			scrollElementToCenter(m);
			m.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.DELETE);
			m.sendKeys(modifier);
		}
	}

	public String getFirstUnitValue() {
		List<WebElement> unitInputs = pageDriver.findElements(SB_UNIT_INPUTS);
		if (unitInputs.isEmpty()) {
			return "";
		}
		String v = getDomProperty(unitInputs.get(0), "value");
		return v == null ? "" : v.trim();
	}

	public String getFirstModifierValue() {
		List<WebElement> modiInputs = pageDriver.findElements(SB_MODI_INPUTS);
		if (modiInputs.isEmpty()) {
			return "";
		}
		String v = getDomProperty(modiInputs.get(0), "value");
		return v == null ? "" : v.trim();
	}

	public void uncheckFirstCodeCheckboxInSuperBill() {
		List<WebElement> cbs = pageDriver.findElements(SB_CHECKBOXES);
		for (int i = cbs.size() - 1; i >= 0; i--) {
			if (cbs.get(i).isSelected()) {
				scrollElementToCenter(cbs.get(i));
				jsClick(cbs.get(i));
				return;
			}
		}
	}

	public String addAdhocCodeInSuperBill(String codeType, String searchText) {
		safeClickLocator(SB_ADD_ADHOC_BTN);
		waitForVisibleLocator(ACTIVE_MODAL);
		waitForVisibleLocator(By.id("searchText"));

		String query = (searchText == null || searchText.isEmpty()) ? "a" : searchText;
		safeTypeLocator(By.id("searchText"), query);
		WebElement modal = waitForVisibleLocator(ACTIVE_MODAL);
		WebElement searchBtn = modal.findElement(By.xpath(".//button[contains(normalize-space(),'Search')]"));
		jsClick(searchBtn);
		waitForModalTableSettled();

		List<WebElement> modals = pageDriver.findElements(ACTIVE_MODAL);
		if (modals.isEmpty()) {
			return "";
		}
		List<WebElement> rows = modals.get(0).findElements(By.xpath(".//tr[contains(@class,'ant-table-row')]"));
		if (rows.isEmpty()) {
			closeAddCodesModalIfOpen();
			return "";
		}
		WebElement firstRow = rows.get(0);
		List<WebElement> tds = firstRow.findElements(By.tagName("td"));
		String added = tds.size() >= 2 ? tds.get(1).getText().trim() : tds.get(0).getText().trim();
		List<WebElement> cbs = firstRow.findElements(By.xpath(".//input[@type='checkbox']"));
		if (!cbs.isEmpty() && !cbs.get(0).isSelected()) {
			jsClick(cbs.get(0));
		}
		WebElement addSelectedBtn = modals.get(0).findElement(By.xpath(".//button[contains(normalize-space(),'Add Selected')]"));
		jsClick(addSelectedBtn);
		try {
			explicitWaitDriver(6).until(d -> d.findElements(ACTIVE_MODAL).isEmpty());
		} catch (Exception ignored) {
			closeAddCodesModalIfOpen();
		}
		waitForAntSpinnersToDisappear();
		return added;
	}

	public String clickCheckRulesAndCaptureFeedback() {
		List<WebElement> btns = pageDriver.findElements(SB_CHECK_RULES_BTN);
		if (btns.isEmpty() || !displayedMethod(btns.get(0)) || !enabledMethod(btns.get(0))) {
			return "disabled";
		}
		safeClickLocator(SB_CHECK_RULES_BTN);
		waitForAntSpinnersToDisappear();
		String feedback = waitForToastMessage(5);
		if (isVisible(ACTIVE_MODAL)) {
			feedback += " " + pageDriver.findElement(ACTIVE_MODAL).getText();
			closeAddCodesModalIfOpen();
		}
		return feedback.trim();
	}

	public String clickAiRuleCheckAndCaptureFeedback() {
		List<WebElement> btns = pageDriver.findElements(SB_AI_RULE_CHECK_BTN);
		if (btns.isEmpty() || !displayedMethod(btns.get(0)) || !enabledMethod(btns.get(0))) {
			return "disabled";
		}
		safeClickLocator(SB_AI_RULE_CHECK_BTN);
		waitForAntSpinnersToDisappear();
		String feedback = waitForToastMessage(6);
		if (isVisible(ACTIVE_MODAL)) {
			feedback += " " + pageDriver.findElement(ACTIVE_MODAL).getText();
			closeAddCodesModalIfOpen();
		}
		return feedback.trim();
	}

	public void clickSaveSuperBill() {
		lastToast = "";
		LATEST_TOAST.set("");
		safeClickLocator(SB_SAVE_BTN);
		lastToast = waitForToastMessage(8);
		LATEST_TOAST.set(lastToast);
		waitForAntSpinnersToDisappear();
	}

	public boolean isSuperBillSavedBannerDisplayed() {
		String combined = (getLastToast() + " " + getMainText()).toLowerCase();
		return combined.contains("superbill saved successfully")
				|| combined.contains("saved successfully")
				|| combined.contains("updated successfully");
	}

	// ---------------- Common Errors & Toasts ----------------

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

	public String getAllFieldErrorText() {
		StringBuilder sb = new StringBuilder();
		for (WebElement e : pageDriver.findElements(ALL_FIELD_ERRORS)) {
			try {
				if (displayedMethod(e)) {
					String t = e.getText().trim();
					if (!t.isEmpty()) {
						sb.append("[").append(t).append("] ");
					}
				}
			} catch (StaleElementReferenceException ignored) {
			}
		}
		return sb.toString().trim();
	}

	public String getLastToast() {
		return !lastToast.isEmpty() ? lastToast : LATEST_TOAST.get();
	}

	public boolean isSuccessToastDisplayed() {
		String t = getLastToast().toLowerCase();
		return t.contains("success") || t.contains("saved") || t.contains("added")
				|| t.contains("updated") || t.contains("created") || t.contains("removed");
	}

	public boolean isRejectionOrErrorDisplayed() {
		if (getVisibleFieldErrorCount() > 0) {
			return true;
		}
		String t = getLastToast().toLowerCase();
		return t.contains("error") || t.contains("invalid") || t.contains("already")
				|| t.contains("exist") || t.contains("duplicate") || t.contains("required")
				|| t.contains("cannot") || t.contains("please") || t.contains("warning")
				|| t.contains("failed");
	}

	public boolean hasServerStackTraceOrCrash() {
		String txt = getMainText().toLowerCase();
		return txt.contains("whitelabel error") || txt.contains("nullpointerexception")
				|| txt.contains("java.lang.") || txt.contains("500 internal server error");
	}

	public boolean matchesMmDdYyyy(String dateStr) {
		if (dateStr == null) {
			return false;
		}
		Matcher m = Pattern.compile("^\\d{2}/\\d{2}/\\d{4}$").matcher(dateStr.trim());
		return m.matches();
	}
}
