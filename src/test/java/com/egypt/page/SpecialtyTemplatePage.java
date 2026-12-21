package com.egypt.page;

import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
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
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.egypt.utills.BaseClass;
import com.egypt.utills.ConfigReader;

import net.datafaker.Faker;

/**
 * Page Object for Practice Details -> Specialty Template (/codes/specialty/template/create).
 * Covers Specialties dropdown, Existing/New CPT & ICD groups, CPT/ICD Code Selection Modals
 * (search, alphabet filter, pagination, MOD 1, chips, 30-code boundary), Specialty Groups Summary
 * cards, staging banners, unsaved discard modals, and Submit/Clear/Cancel/Back flows.
 *
 * Uses By locators prioritizing id and semantic CSS selectors, 15-second explicit WebDriverWait
 * with ExpectedConditions (zero Thread.sleep), and net.datafaker for synthetic test data.
 */
public class SpecialtyTemplatePage extends BaseClass {

	private static final Duration EXPLICIT_TIMEOUT = Duration.ofSeconds(15);
	private static final Faker FAKER = new Faker(Locale.ENGLISH);
	private static final AtomicInteger GROUP_SEQ = new AtomicInteger(0);

	// ---------------- Sidebar Navigation ----------------
	private static final By PRACTICE_DETAILS_MENU = By.xpath(
			"//span[@class='sidebar-label' and normalize-space()='Practice Details']");
	private static final By SPECIALTY_TEMPLATE_LINK = By.cssSelector("a[href*='/codes/specialty/template/create']");

	// ---------------- Main Page Headings & Notices ----------------
	private static final By PAGE_HEADING = By.xpath("//main//h2[normalize-space()='Create Specialty']");
	private static final By MANDATORY_NOTICE = By.xpath(
			"//main//*[contains(normalize-space(),'All Fields marked with * are mandatory')]");
	private static final By UNSAVED_BANNER = By.cssSelector("main .ant-alert-warning.st-saved-alert");
	private static final By SAVED_ALERT = By.cssSelector("main .ant-alert-success.st-saved-alert");
	private static final By SUMMARY_TITLE = By.cssSelector("main .st-overview-title");
	private static final By SUMMARY_CARDS = By.cssSelector("main .st-groups-grid .st-group-card");

	// ---------------- Form Field IDs ----------------
	public static final By SPECIALTY_INPUT = By.id("specialtyId");
	public static final By EXISTING_CPT_INPUT = By.id("existingCptGroup");
	public static final By NEW_CPT_GROUP_INPUT = By.id("newCptGroup");
	public static final By EXISTING_ICD_INPUT = By.id("existingIcdGroup");
	public static final By NEW_ICD_GROUP_INPUT = By.id("newIcdGroup");

	// ---------------- Main Page Buttons ----------------
	private static final By BACK_BTN = By.xpath("//main//button[normalize-space()='Back']");
	private static final By SUBMIT_BTN = By.xpath("//main//button[normalize-space()='Submit']");
	private static final By CLEAR_BTN = By.xpath("//main//button[normalize-space()='Clear']");
	private static final By CANCEL_BTN = By.xpath("//main//button[normalize-space()='Cancel']");
	private static final By ADD_CPT_CODE_BTN = By.xpath("//main//button[contains(normalize-space(),'Add CPT Code')]");
	private static final By ADD_ICD_CODE_BTN = By.xpath("//main//button[contains(normalize-space(),'Add ICD Code')]");
	private static final By CPT_MODIFY_BTN = By.xpath(
			"(//main//button[contains(@class,'st-row-action-btn') and normalize-space()='Modify'])[1]");
	private static final By ICD_MODIFY_BTN = By.xpath(
			"(//main//button[contains(@class,'st-row-action-btn') and normalize-space()='Modify'])[2]");

	// ---------------- Modal Locators (CPT & ICD Code Picker) ----------------
	private static final By ACTIVE_MODAL = By.cssSelector(".ant-modal-wrap:not([style*='display: none']) .ant-modal-content");
	private static final By MODAL_TITLE = By.cssSelector(".ant-modal-wrap:not([style*='display: none']) .ant-modal-title");
	private static final By MODAL_SEARCH_INPUT = By.cssSelector(
			".ant-modal-wrap:not([style*='display: none']) .ant-modal-content input[type='text']");
	private static final By MODAL_SEARCH_BTN = By.xpath(
			"//div[contains(@class,'ant-modal-wrap') and not(contains(@style,'display: none'))]//button[normalize-space()='Search']");
	private static final By MODAL_RESET_BTN = By.xpath(
			"//div[contains(@class,'ant-modal-wrap') and not(contains(@style,'display: none'))]//button[normalize-space()='Reset']");
	private static final By MODAL_CONFIRM_BTN = By.xpath(
			"//div[contains(@class,'ant-modal-wrap') and not(contains(@style,'display: none'))]//button[contains(normalize-space(),'Add CPT Codes') or contains(normalize-space(),'Add ICD Codes') or contains(normalize-space(),'Update')]");
	private static final By MODAL_CLOSE_BTN = By.xpath(
			"//div[contains(@class,'ant-modal-wrap') and not(contains(@style,'display: none'))]//button[normalize-space()='Close']");
	private static final By MODAL_X_BTN = By.cssSelector(
			".ant-modal-wrap:not([style*='display: none']) button.ant-modal-close");
	private static final By MODAL_TABLE_ROWS = By.cssSelector(
			".ant-modal-wrap:not([style*='display: none']) .ant-modal-content tbody tr.ant-table-row");
	private static final By MODAL_CHIPS = By.cssSelector(
			".ant-modal-wrap:not([style*='display: none']) .st-selected-chip");
	private static final By MODAL_PAGINATION_NEXT = By.cssSelector(
			".ant-modal-wrap:not([style*='display: none']) li.ant-pagination-next:not(.ant-pagination-disabled) button");
	private static final By MODAL_PAGINATION_PREV = By.cssSelector(
			".ant-modal-wrap:not([style*='display: none']) li.ant-pagination-prev:not(.ant-pagination-disabled) button");
	private static final By MODAL_PAGINATION_ACTIVE = By.cssSelector(
			".ant-modal-wrap:not([style*='display: none']) li.ant-pagination-item-active");

	// ---------------- Ant Design Common Locators ----------------
	private static final By VISIBLE_DROPDOWN = By.cssSelector(
			".ant-select-dropdown:not(.ant-select-dropdown-hidden)");
	private static final By VISIBLE_DROPDOWN_OPTIONS = By.cssSelector(
			".ant-select-dropdown:not(.ant-select-dropdown-hidden) .ant-select-item-option");
	private static final By ALL_FIELD_ERRORS = By.cssSelector(".ant-form-item-explain-error");
	private static final By TOAST_NOTICES = By.cssSelector(
			".ant-message-notice, .ant-notification-notice, .ant-alert-error");
	private static final By CONFIRM_DISCARD_MODAL = By.cssSelector(".ant-modal-confirm-body");

	private final WebDriver pageDriver;
	private final WebDriverWait wait15;
	private final JavascriptExecutor jsExec;
	private String lastToast = "";
	private int lastSuccessToastCount = 0;

	public SpecialtyTemplatePage(WebDriver driver) {
		if (driver == null) {
			throw new IllegalArgumentException(
					"WebDriver is NULL. Initialize driver before creating SpecialtyTemplatePage.");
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
			WebElement user = waitWithSeconds(ConfigReader.getInt("wait.login"))
					.until(ExpectedConditions.visibilityOfElementLocated(By.id("loginNm")));
			user.clear();
			user.sendKeys(ConfigReader.get("staff.username"));
			WebElement pass = wait15.until(ExpectedConditions.visibilityOfElementLocated(By.id("password")));
			pass.clear();
			pass.sendKeys(ConfigReader.get("staff.password"));
			scrollAndClick(By.cssSelector("button[type='submit']"));
			waitWithSeconds(ConfigReader.getInt("wait.login")).until(
					d -> !d.getCurrentUrl().toLowerCase().contains("login")
							&& !d.findElements(PRACTICE_DETAILS_MENU).isEmpty());
		}
		waitForPageReady();
	}

	public void navigateToSpecialtyTemplateViaMenu() {
		loginIfNeeded();
		if (!isVisible(SPECIALTY_TEMPLATE_LINK)) {
			scrollAndClick(PRACTICE_DETAILS_MENU);
			wait15.until(ExpectedConditions.visibilityOfElementLocated(SPECIALTY_TEMPLATE_LINK));
		}
		scrollAndClick(SPECIALTY_TEMPLATE_LINK);
		waitForPageLoaded();
	}

	public void openFreshPage() {
		loginIfNeeded();
		pageDriver.get(baseUrl() + "/codes/specialty/template/create");
		waitForPageLoaded();
	}

	public void waitForPageLoaded() {
		try {
			waitForPageReady();
			wait15.until(ExpectedConditions.visibilityOfElementLocated(PAGE_HEADING));
			wait15.until(ExpectedConditions.visibilityOfElementLocated(selectBoxById("specialtyId")));
		} catch (TimeoutException e) {
			pageDriver.navigate().refresh();
			waitForPageReady();
			waitWithSeconds(ConfigReader.getInt("wait.pageload"))
					.until(ExpectedConditions.visibilityOfElementLocated(PAGE_HEADING));
		}
		waitForAntSpinnersToDisappear();
	}

	public String getCurrentUrl() {
		String url = pageDriver.getCurrentUrl();
		return url == null ? "" : url;
	}

	public boolean isPageDisplayed() {
		return getCurrentUrl().toLowerCase().contains("/codes/specialty/template/create")
				&& isVisible(PAGE_HEADING);
	}

	public boolean isInitialStateValid() {
		return isPageDisplayed()
				&& isVisible(MANDATORY_NOTICE)
				&& !isSelectDisabled("specialtyId")
				&& isSelectDisabled("existingCptGroup")
				&& isInputDisabled(NEW_CPT_GROUP_INPUT)
				&& isSelectDisabled("existingIcdGroup")
				&& isInputDisabled(NEW_ICD_GROUP_INPUT)
				&& isButtonDisabled(CPT_MODIFY_BTN)
				&& isButtonDisabled(ADD_CPT_CODE_BTN)
				&& isButtonDisabled(ICD_MODIFY_BTN)
				&& isButtonDisabled(ADD_ICD_CODE_BTN)
				&& isVisible(BACK_BTN)
				&& isVisible(SUBMIT_BTN)
				&& isVisible(CLEAR_BTN)
				&& isVisible(CANCEL_BTN);
	}

	// =========================================================================
	// Element State Checks
	// =========================================================================

	private By selectWrapperById(String id) {
		return By.xpath("//main//input[@id='" + id
				+ "']/ancestor::div[contains(concat(' ', normalize-space(@class), ' '), ' ant-select ')][1]");
	}

	private By selectBoxById(String id) {
		return By.xpath("//main//input[@id='" + id + "']/ancestor::div[contains(@class,'ant-select-selector')]");
	}

	private By selectClearBtnById(String id) {
		return By.xpath("//main//input[@id='" + id
				+ "']/ancestor::div[contains(concat(' ', normalize-space(@class), ' '), ' ant-select ')][1]//span[contains(@class,'ant-select-clear')]");
	}

	public boolean isSelectDisabled(String id) {
		List<WebElement> els = pageDriver.findElements(selectWrapperById(id));
		if (els.isEmpty()) {
			return true;
		}
		String cls = els.get(0).getDomAttribute("class");
		return cls != null && cls.contains("ant-select-disabled");
	}

	public boolean isInputDisabled(By locator) {
		WebElement el = wait15.until(ExpectedConditions.presenceOfElementLocated(locator));
		return !el.isEnabled() || "true".equalsIgnoreCase(el.getDomProperty("disabled"));
	}

	public boolean isButtonDisabled(By locator) {
		List<WebElement> els = pageDriver.findElements(locator);
		if (els.isEmpty()) {
			return true;
		}
		return !els.get(0).isEnabled() || "true".equalsIgnoreCase(els.get(0).getDomProperty("disabled"));
	}

	public boolean isCptModifyButtonDisabled() {
		return isButtonDisabled(CPT_MODIFY_BTN);
	}

	public boolean isIcdModifyButtonDisabled() {
		return isButtonDisabled(ICD_MODIFY_BTN);
	}

	public boolean isAddCptButtonDisabled() {
		return isButtonDisabled(ADD_CPT_CODE_BTN);
	}

	public boolean isAddIcdButtonDisabled() {
		return isButtonDisabled(ADD_ICD_CODE_BTN);
	}

	public boolean isSpecialtyClearIconPresent() {
		List<WebElement> clearBtns = pageDriver.findElements(selectClearBtnById("specialtyId"));
		if (!clearBtns.isEmpty()) {
			return true;
		}
		// Hover the Specialties selector in case Ant Design renders or reveals clear icon on hover
		try {
			WebElement box = pageDriver.findElement(selectBoxById("specialtyId"));
			new org.openqa.selenium.interactions.Actions(pageDriver).moveToElement(box).perform();
			waitWithSeconds(2).until(d -> !d.findElements(selectClearBtnById("specialtyId")).isEmpty());
			return true;
		} catch (Exception e) {
			return !pageDriver.findElements(selectClearBtnById("specialtyId")).isEmpty();
		}
	}

	public boolean isUnsavedBannerVisible() {
		return isVisible(UNSAVED_BANNER);
	}

	public boolean isSavedAlertVisible() {
		return isVisible(SAVED_ALERT);
	}

	// =========================================================================
	// Dropdown Helpers (Specialties, Existing CPT/ICD Groups)
	// =========================================================================

	private By openSelectAndGetOptionsLocator(String id) {
		closeAnyOpenDropdown();
		waitForAntSpinnersToDisappear();
		By boxLoc = selectBoxById(id);
		for (int attempt = 0; attempt < 3; attempt++) {
			try {
				WebElement box = wait15.until(ExpectedConditions.visibilityOfElementLocated(boxLoc));
				scrollElementToCenter(box);
				jsExec.executeScript(
						"arguments[0].dispatchEvent(new MouseEvent('mousedown',{bubbles:true})); arguments[0].click();",
						box);
				waitWithSeconds(5).until(ExpectedConditions.visibilityOfElementLocated(VISIBLE_DROPDOWN));
				break;
			} catch (TimeoutException | StaleElementReferenceException e) {
				if (attempt == 2) {
					throw e;
				}
				waitForAntSpinnersToDisappear();
			}
		}
		List<WebElement> inputs = pageDriver.findElements(By.id(id));
		if (!inputs.isEmpty()) {
			String listId = inputs.get(0).getDomAttribute("aria-controls");
			if (listId != null && !listId.isEmpty()) {
				return By.xpath("//*[@id='" + listId
						+ "']/ancestor::div[contains(@class,'ant-select-dropdown')][1]//div[contains(@class,'ant-select-item-option')]");
			}
		}
		return VISIBLE_DROPDOWN_OPTIONS;
	}

	public List<String> searchSpecialtyOptions(String partialQuery) {
		By optLoc = openSelectAndGetOptionsLocator("specialtyId");
		waitForDropdownOptions(optLoc, 8);
		WebElement inp = wait15.until(ExpectedConditions.presenceOfElementLocated(SPECIALTY_INPUT));
		inp.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.DELETE, partialQuery);
		try {
			waitWithSeconds(4).until(d -> {
				List<WebElement> opts = d.findElements(optLoc);
				boolean empty = !d.findElements(By.cssSelector(
						".ant-select-dropdown:not(.ant-select-dropdown-hidden) .ant-empty-description")).isEmpty();
				return empty || opts.stream().allMatch(o -> {
					try {
						return o.getText().toLowerCase().contains(partialQuery.toLowerCase());
					} catch (Exception e) {
						return false;
					}
				});
			});
		} catch (TimeoutException ignored) {
		}
		List<String> results = new ArrayList<>();
		for (WebElement o : pageDriver.findElements(optLoc)) {
			try {
				String t = o.getText().trim();
				if (!t.isEmpty()) {
					results.add(t);
				}
			} catch (StaleElementReferenceException ignored) {
			}
		}
		return results;
	}

	public boolean isOpenDropdownShowingEmptyState() {
		return isVisible(By.cssSelector(
				".ant-select-dropdown:not(.ant-select-dropdown-hidden) .ant-empty, .ant-select-dropdown:not(.ant-select-dropdown-hidden) .ant-select-item-empty"));
	}

	public void selectSpecialty(String specialtyName) {
		selectSpecialty(specialtyName, true);
	}

	public void selectSpecialty(String specialtyName, boolean autoConfirmDiscardIfPrompted) {
		for (int attempt = 0; attempt < 2; attempt++) {
			By optLoc = openSelectAndGetOptionsLocator("specialtyId");
			waitForDropdownOptions(optLoc, 15);
			WebElement inp = wait15.until(ExpectedConditions.presenceOfElementLocated(SPECIALTY_INPUT));
			jsExec.executeScript("arguments[0].focus();", inp);
			inp.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.DELETE, specialtyName);

			try {
				wait15.until(d -> {
					for (WebElement o : d.findElements(optLoc)) {
						try {
							String txt = o.getText().trim();
							if (txt.isEmpty()) {
								String tc = o.getDomProperty("textContent");
								txt = tc == null ? "" : tc.trim();
							}
							if (txt.equalsIgnoreCase(specialtyName)) {
								return true;
							}
						} catch (StaleElementReferenceException ignored) {
						}
					}
					return false;
				});

				for (WebElement o : pageDriver.findElements(optLoc)) {
					try {
						String txt = o.getText().trim();
						if (txt.isEmpty()) {
							String tc = o.getDomProperty("textContent");
							txt = tc == null ? "" : tc.trim();
						}
						if (txt.equalsIgnoreCase(specialtyName)) {
							jsExec.executeScript("arguments[0].click();", o);
							break;
						}
					} catch (StaleElementReferenceException ignored) {
					}
				}
				break;
			} catch (TimeoutException e) {
				if (attempt == 1) {
					throw e;
				}
				closeAnyOpenDropdown();
			}
		}

		if (autoConfirmDiscardIfPrompted) {
			if (isConfirmDiscardModalVisible()) {
				confirmDiscardUnsavedChanges();
			}
			closeAnyOpenDropdown();
			waitForAntSpinnersToDisappear();
			wait15.until(d -> !isInputDisabled(NEW_CPT_GROUP_INPUT));
		} else {
			// Do not send ESCAPE here because ESCAPE dismisses the Discard Unsaved Changes modal
			waitForAntSpinnersToDisappear();
		}
	}

	public boolean isConfirmDiscardModalVisible() {
		try {
			waitWithSeconds(2).until(ExpectedConditions.visibilityOfElementLocated(CONFIRM_DISCARD_MODAL));
			return true;
		} catch (TimeoutException e) {
			return false;
		}
	}

	public String getConfirmDiscardModalText() {
		if (!isVisible(CONFIRM_DISCARD_MODAL)) {
			return "";
		}
		return pageDriver.findElement(CONFIRM_DISCARD_MODAL).getText().trim();
	}

	public void confirmDiscardUnsavedChanges() {
		By okBtn = By.xpath(
				"//div[contains(@class,'ant-modal-confirm')]//button[contains(@class,'ant-btn-primary') or contains(@class,'ant-btn-dangerous') or normalize-space()='OK' or contains(normalize-space(),'Discard') or normalize-space()='Yes']");
		scrollAndClick(okBtn);
		waitWithSeconds(5).until(ExpectedConditions.invisibilityOfElementLocated(CONFIRM_DISCARD_MODAL));
		waitForAntSpinnersToDisappear();
	}

	public List<String> readExistingGroupDropdownOptions(String dropdownId) {
		By optLoc = openSelectAndGetOptionsLocator(dropdownId);
		List<String> list = new ArrayList<>();
		for (WebElement o : pageDriver.findElements(optLoc)) {
			try {
				String t = o.getText().trim();
				if (!t.isEmpty() && !t.equalsIgnoreCase("Select one")) {
					list.add(t);
				}
			} catch (StaleElementReferenceException ignored) {
			}
		}
		closeAnyOpenDropdown();
		return list;
	}

	public String selectExistingGroup(String dropdownId, String groupNamePrefix) {
		By optLoc = openSelectAndGetOptionsLocator(dropdownId);
		List<WebElement> opts = waitForDropdownOptions(optLoc, 8);
		String chosen = "";
		for (WebElement o : opts) {
			try {
				String t = o.getText().trim();
				if (t.isEmpty() || t.equalsIgnoreCase("Select one")) {
					continue;
				}
				if (groupNamePrefix == null || groupNamePrefix.isEmpty()
						|| t.equalsIgnoreCase(groupNamePrefix)
						|| t.toLowerCase().startsWith(groupNamePrefix.toLowerCase() + " (")
						|| t.toLowerCase().contains(groupNamePrefix.toLowerCase())) {
					jsExec.executeScript("arguments[0].click();", o);
					chosen = t;
					break;
				}
			} catch (StaleElementReferenceException ignored) {
			}
		}
		closeAnyOpenDropdown();
		waitForAntSpinnersToDisappear();
		return chosen;
	}

	public void clearExistingGroupSelection(String dropdownId) {
		List<WebElement> clearBtns = pageDriver.findElements(selectClearBtnById(dropdownId));
		if (!clearBtns.isEmpty()) {
			jsExec.executeScript("arguments[0].dispatchEvent(new MouseEvent('mousedown',{bubbles:true})); arguments[0].click();",
					clearBtns.get(0));
		} else {
			By optLoc = openSelectAndGetOptionsLocator(dropdownId);
			for (WebElement o : pageDriver.findElements(optLoc)) {
				if (o.getText().trim().equalsIgnoreCase("Select one")) {
					jsExec.executeScript("arguments[0].click();", o);
					break;
				}
			}
			closeAnyOpenDropdown();
		}
		waitForAntSpinnersToDisappear();
	}

	public String getSelectedSpecialtyText() {
		List<WebElement> items = pageDriver.findElements(By.xpath(
				"//main//input[@id='specialtyId']/ancestor::div[contains(@class,'ant-select-selector')]//span[contains(@class,'ant-select-selection-item')]"));
		return items.isEmpty() ? "" : items.get(0).getText().trim();
	}

	// =========================================================================
	// New Group Inputs & Modal Open / Close
	// =========================================================================

	public void enterNewCptGroupName(String name) {
		WebElement el = wait15.until(ExpectedConditions.visibilityOfElementLocated(NEW_CPT_GROUP_INPUT));
		scrollElementToCenter(el);
		el.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.DELETE);
		if (name != null && !name.isEmpty()) {
			el.sendKeys(name);
		}
	}

	public void enterNewIcdGroupName(String name) {
		WebElement el = wait15.until(ExpectedConditions.visibilityOfElementLocated(NEW_ICD_GROUP_INPUT));
		scrollElementToCenter(el);
		el.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.DELETE);
		if (name != null && !name.isEmpty()) {
			el.sendKeys(name);
		}
	}

	public String getInputValue(By locator) {
		WebElement el = wait15.until(ExpectedConditions.presenceOfElementLocated(locator));
		String v = el.getDomProperty("value");
		return v == null ? "" : v;
	}

	public void clickAddCptCodeExpectingModal() {
		lastToast = "";
		scrollAndClick(ADD_CPT_CODE_BTN);
		waitForModalOpen();
	}

	public void clickAddIcdCodeExpectingModal() {
		lastToast = "";
		scrollAndClick(ADD_ICD_CODE_BTN);
		waitForModalOpen();
	}

	public void clickAddCptCodeCapturingWarning() {
		lastToast = "";
		scrollAndClick(ADD_CPT_CODE_BTN);
		waitForToastOrModal();
	}

	public void clickAddIcdCodeCapturingWarning() {
		lastToast = "";
		scrollAndClick(ADD_ICD_CODE_BTN);
		waitForToastOrModal();
	}

	public void clickModifyCptGroup() {
		lastToast = "";
		scrollAndClick(CPT_MODIFY_BTN);
		waitForModalOpen();
	}

	public void clickModifyIcdGroup() {
		lastToast = "";
		scrollAndClick(ICD_MODIFY_BTN);
		waitForModalOpen();
	}

	private void waitForModalOpen() {
		wait15.until(ExpectedConditions.visibilityOfElementLocated(ACTIVE_MODAL));
		wait15.until(d -> !d.findElements(MODAL_TABLE_ROWS).isEmpty()
				|| isVisible(By.cssSelector(".ant-modal-content .ant-empty")));
		waitForAntSpinnersToDisappear();
	}

	private void waitForToastOrModal() {
		try {
			waitWithSeconds(5).until(d -> isVisible(ACTIVE_MODAL) || !readVisibleToasts().isEmpty());
		} catch (TimeoutException ignored) {
		}
		lastToast = readVisibleToasts();
	}

	public boolean isCodeModalOpen() {
		return isVisible(ACTIVE_MODAL);
	}

	public String getModalTitle() {
		return isVisible(MODAL_TITLE) ? pageDriver.findElement(MODAL_TITLE).getText().trim() : "";
	}

	public String getModalText() {
		return isVisible(ACTIVE_MODAL) ? pageDriver.findElement(ACTIVE_MODAL).getText() : "";
	}

	public void closeModalViaCloseButton() {
		if (isCodeModalOpen()) {
			scrollAndClick(MODAL_CLOSE_BTN);
			wait15.until(ExpectedConditions.invisibilityOfElementLocated(ACTIVE_MODAL));
		}
	}

	public void closeModalViaXIcon() {
		if (isCodeModalOpen()) {
			scrollAndClick(MODAL_X_BTN);
			wait15.until(ExpectedConditions.invisibilityOfElementLocated(ACTIVE_MODAL));
		}
	}

	// =========================================================================
	// Modal Search, Alphabet Filter, Pagination, Selection, MOD 1, Chips
	// =========================================================================

	public void searchInModal(String query) {
		int rowsBefore = pageDriver.findElements(MODAL_TABLE_ROWS).size();
		WebElement inp = wait15.until(ExpectedConditions.visibilityOfElementLocated(MODAL_SEARCH_INPUT));
		inp.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.DELETE, query);
		scrollAndClick(MODAL_SEARCH_BTN);
		waitForAntSpinnersToDisappear();
		String qLower = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
		try {
			waitWithSeconds(10).until(d -> {
				if (isVisible(By.cssSelector(".ant-modal-content .ant-empty"))) {
					return true;
				}
				List<WebElement> rows = d.findElements(MODAL_TABLE_ROWS);
				if (rows.isEmpty()) {
					return false;
				}
				if (qLower.isEmpty()) {
					return true;
				}
				return rows.size() != rowsBefore
						|| getModalText().toLowerCase(Locale.ROOT).contains(qLower);
			});
		} catch (TimeoutException ignored) {
		}
		waitForAntSpinnersToDisappear();
	}

	public void resetModalSearch() {
		scrollAndClick(MODAL_RESET_BTN);
		waitForAntSpinnersToDisappear();
		wait15.until(d -> {
			List<WebElement> inputs = d.findElements(MODAL_SEARCH_INPUT);
			String val = inputs.isEmpty() ? "" : inputs.get(0).getDomProperty("value");
			boolean inputCleared = (val == null || val.trim().isEmpty());
			return inputCleared && d.findElements(MODAL_TABLE_ROWS).size() >= 5;
		});
		waitForAntSpinnersToDisappear();
	}

	public void clickModalAlphabetFilter(String letterOrAll) {
		By btn = By.xpath(
				"//div[contains(@class,'ant-modal-wrap') and not(contains(@style,'display: none'))]//button[normalize-space()='"
						+ letterOrAll + "']");
		scrollAndClick(btn);
		waitForAntSpinnersToDisappear();
	}

	public List<String> getModalVisibleCodes() {
		List<String> codes = new ArrayList<>();
		for (WebElement row : pageDriver.findElements(MODAL_TABLE_ROWS)) {
			try {
				List<WebElement> tds = row.findElements(By.tagName("td"));
				if (tds.size() >= 2) {
					codes.add(tds.get(1).getText().trim());
				}
			} catch (StaleElementReferenceException ignored) {
			}
		}
		return codes;
	}

	public int getModalSelectedCount() {
		String text = getModalText();
		Matcher m = Pattern.compile("Selected:\\s*(\\d+)\\s*/\\s*30").matcher(text);
		return m.find() ? Integer.parseInt(m.group(1)) : 0;
	}

	public List<String> getModalSelectedChipTexts() {
		List<String> chips = new ArrayList<>();
		for (WebElement chip : pageDriver.findElements(MODAL_CHIPS)) {
			try {
				chips.add(chip.getText().trim());
			} catch (StaleElementReferenceException ignored) {
			}
		}
		return chips;
	}

	public String removeFirstSelectedChipInModal() {
		List<WebElement> chips = pageDriver.findElements(MODAL_CHIPS);
		if (chips.isEmpty()) {
			return "";
		}
		int before = chips.size();
		String removedCode = chips.get(0).getText().trim();
		WebElement closeIcon = chips.get(0).findElement(By.cssSelector(".ant-tag-close-icon"));
		jsExec.executeScript("arguments[0].click();", closeIcon);
		waitWithSeconds(5).until(d -> d.findElements(MODAL_CHIPS).size() < before);
		return removedCode;
	}

	public void deselectAllChipsInModal() {
		for (int guard = 0; guard < 35; guard++) {
			List<WebElement> chips = pageDriver.findElements(MODAL_CHIPS);
			if (chips.isEmpty()) {
				break;
			}
			removeFirstSelectedChipInModal();
		}
	}

	public boolean selectCodeRowInModal(String exactCode, String optionalMod1) {
		for (WebElement row : pageDriver.findElements(MODAL_TABLE_ROWS)) {
			try {
				List<WebElement> tds = row.findElements(By.tagName("td"));
				if (tds.size() >= 2 && tds.get(1).getText().trim().equalsIgnoreCase(exactCode.trim())) {
					WebElement cb = row.findElement(By.cssSelector("input[type='checkbox']"));
					if (!cb.isSelected()) {
						jsExec.executeScript("arguments[0].click();", cb);
					}
					if (optionalMod1 != null && !optionalMod1.isEmpty()) {
						selectModifierOnModalRow(row, optionalMod1);
					}
					return true;
				}
			} catch (StaleElementReferenceException ignored) {
			}
		}
		return false;
	}

	public String selectNonEmptyCodeRowsInModal(int count, boolean pickMod1OnFirst, String mod1Value) {
		int selectedNow = 0;
		String lastPickedCode = "";
		for (WebElement row : pageDriver.findElements(MODAL_TABLE_ROWS)) {
			if (selectedNow >= count) {
				break;
			}
			try {
				List<WebElement> tds = row.findElements(By.tagName("td"));
				if (tds.size() < 2) {
					continue;
				}
				String code = tds.get(1).getText().trim();
				if (code.isEmpty() || code.equals("-")) {
					continue;
				}
				WebElement cb = row.findElement(By.cssSelector("input[type='checkbox']"));
				if (!cb.isSelected() && cb.isEnabled()) {
					jsExec.executeScript("arguments[0].click();", cb);
					lastPickedCode = code;
					if (pickMod1OnFirst && selectedNow == 0 && mod1Value != null && !mod1Value.isEmpty()) {
						selectModifierOnModalRow(row, mod1Value);
					}
					selectedNow++;
				}
			} catch (StaleElementReferenceException ignored) {
			}
		}
		return lastPickedCode;
	}

	public int selectMultipleNonEmptyCodesAcrossPages(int targetTotal) {
		int guardPages = 0;
		while (getModalSelectedCount() < targetTotal && guardPages < 6) {
			int remaining = targetTotal - getModalSelectedCount();
			selectNonEmptyCodeRowsInModal(remaining, false, null);
			if (getModalSelectedCount() >= targetTotal) {
				break;
			}
			if (!goToNextModalPageIfAvailable()) {
				break;
			}
			guardPages++;
		}
		return getModalSelectedCount();
	}

	public boolean attemptSelectOneMoreUncheckedRowInModal() {
		lastToast = "";
		for (WebElement row : pageDriver.findElements(MODAL_TABLE_ROWS)) {
			try {
				List<WebElement> tds = row.findElements(By.tagName("td"));
				if (tds.size() < 2 || tds.get(1).getText().trim().isEmpty()) {
					continue;
				}
				WebElement cb = row.findElement(By.cssSelector("input[type='checkbox']"));
				if (!cb.isSelected()) {
					if (!cb.isEnabled()) {
						return false; // Properly disabled at 30 limit
					}
					jsExec.executeScript("arguments[0].click();", cb);
					lastToast = readVisibleToasts();
					return cb.isSelected();
				}
			} catch (StaleElementReferenceException ignored) {
			}
		}
		return false;
	}

	public void selectModifierOnModalRow(WebElement row, String modValue) {
		try {
			waitWithSeconds(3).until(d -> {
				List<WebElement> wraps = row.findElements(By.cssSelector(".st-modifier-select"));
				if (wraps.isEmpty()) {
					return false;
				}
				String cls = wraps.get(0).getDomAttribute("class");
				return cls != null && !cls.contains("ant-select-disabled");
			});
		} catch (Exception ignored) {
		}
		List<WebElement> mods = row.findElements(By.cssSelector(".st-modifier-select .ant-select-selector"));
		if (mods.isEmpty()) {
			return;
		}
		jsExec.executeScript(
				"arguments[0].dispatchEvent(new MouseEvent('mousedown',{bubbles:true})); arguments[0].click();",
				mods.get(0));
		wait15.until(ExpectedConditions.visibilityOfElementLocated(VISIBLE_DROPDOWN));
		for (WebElement opt : pageDriver.findElements(VISIBLE_DROPDOWN_OPTIONS)) {
			try {
				if (opt.getText().trim().equalsIgnoreCase(modValue)) {
					jsExec.executeScript("arguments[0].click();", opt);
					break;
				}
			} catch (StaleElementReferenceException ignored) {
			}
		}
		// Do NOT press ESCAPE inside an open modal (ESCAPE closes the entire CPT modal).
		try {
			waitWithSeconds(2).until(d -> d.findElements(VISIBLE_DROPDOWN).isEmpty());
		} catch (TimeoutException ignored) {
		}
	}

	public boolean isCodeCheckedInModal(String exactCode) {
		for (WebElement row : pageDriver.findElements(MODAL_TABLE_ROWS)) {
			try {
				List<WebElement> tds = row.findElements(By.tagName("td"));
				if (tds.size() >= 2 && tds.get(1).getText().trim().equalsIgnoreCase(exactCode.trim())) {
					WebElement cb = row.findElement(By.cssSelector("input[type='checkbox']"));
					return cb.isSelected();
				}
			} catch (StaleElementReferenceException ignored) {
			}
		}
		return false;
	}

	public boolean isBlankFirstCptRowSelectable() {
		List<WebElement> rows = pageDriver.findElements(MODAL_TABLE_ROWS);
		if (rows.isEmpty()) {
			return false;
		}
		List<WebElement> tds = rows.get(0).findElements(By.tagName("td"));
		if (tds.size() >= 2 && tds.get(1).getText().trim().isEmpty()) {
			WebElement cb = rows.get(0).findElement(By.cssSelector("input[type='checkbox']"));
			if (!cb.isEnabled()) {
				return false;
			}
			jsExec.executeScript("arguments[0].click();", cb);
			boolean checked = cb.isSelected();
			if (checked) {
				jsExec.executeScript("arguments[0].click();", cb);
			}
			return checked;
		}
		return false;
	}

	public boolean goToNextModalPageIfAvailable() {
		if (!isVisible(MODAL_PAGINATION_NEXT)) {
			return false;
		}
		String before = getModalActivePage();
		scrollAndClick(MODAL_PAGINATION_NEXT);
		wait15.until(d -> !getModalActivePage().equals(before));
		waitForAntSpinnersToDisappear();
		return true;
	}

	public boolean goToPrevModalPageIfAvailable() {
		if (!isVisible(MODAL_PAGINATION_PREV)) {
			return false;
		}
		String before = getModalActivePage();
		scrollAndClick(MODAL_PAGINATION_PREV);
		wait15.until(d -> !getModalActivePage().equals(before));
		waitForAntSpinnersToDisappear();
		return true;
	}

	public void goToModalPageNumber(String pageNum) {
		By item = By.xpath(
				"//div[contains(@class,'ant-modal-wrap') and not(contains(@style,'display: none'))]//li[contains(@class,'ant-pagination-item') and normalize-space()='"
						+ pageNum + "']");
		scrollAndClick(item);
		wait15.until(d -> getModalActivePage().equals(pageNum));
		waitForAntSpinnersToDisappear();
	}

	public String getModalLastPageNumber() {
		List<WebElement> items = pageDriver.findElements(By.cssSelector(
				".ant-modal-wrap:not([style*='display: none']) li.ant-pagination-item"));
		return items.isEmpty() ? "1" : items.get(items.size() - 1).getText().trim();
	}

	public String getModalActivePage() {
		List<WebElement> els = pageDriver.findElements(MODAL_PAGINATION_ACTIVE);
		return els.isEmpty() ? "" : els.get(0).getText().trim();
	}

	public boolean isModalPrevDisabled() {
		return !pageDriver.findElements(By.cssSelector(
				".ant-modal-wrap:not([style*='display: none']) li.ant-pagination-prev.ant-pagination-disabled")).isEmpty();
	}

	public boolean isModalNextDisabled() {
		return !pageDriver.findElements(By.cssSelector(
				".ant-modal-wrap:not([style*='display: none']) li.ant-pagination-next.ant-pagination-disabled")).isEmpty();
	}

	public void clickModalConfirmButton() {
		lastToast = "";
		scrollAndClick(MODAL_CONFIRM_BTN);
		try {
			waitWithSeconds(6).until(d -> !isCodeModalOpen() || !readVisibleToasts().isEmpty());
		} catch (TimeoutException ignored) {
		}
		lastToast = readVisibleToasts();
		String lower = lastToast.toLowerCase();
		if (!lower.contains("select at least one") && !lower.contains("please select")) {
			try {
				waitWithSeconds(6).until(d -> !isCodeModalOpen());
				waitWithSeconds(5).until(d -> !d.findElements(SUMMARY_CARDS).isEmpty());
			} catch (TimeoutException ignored) {
			}
		}
		waitForAntSpinnersToDisappear();
	}

	// =========================================================================
	// Summary Cards, Removal, Submit, Clear, Cancel, Back & Network 500 Stub
	// =========================================================================

	public int getSummaryGroupCount() {
		if (!isVisible(SUMMARY_TITLE)) {
			return 0;
		}
		String title = pageDriver.findElement(SUMMARY_TITLE).getText().trim();
		Matcher m = Pattern.compile("\\((\\d+)\\)").matcher(title);
		return m.find() ? Integer.parseInt(m.group(1)) : pageDriver.findElements(SUMMARY_CARDS).size();
	}

	public Map<String, String> findSummaryCard(String groupName, String optionalType) {
		for (WebElement card : pageDriver.findElements(SUMMARY_CARDS)) {
			try {
				String title = card.findElement(By.cssSelector(".st-group-card-title")).getText().trim();
				String type = card.findElement(By.cssSelector(".st-group-type-badge")).getText().trim();
				if (title.equalsIgnoreCase(groupName.trim())
						&& (optionalType == null || optionalType.isEmpty() || type.equalsIgnoreCase(optionalType))) {
					Map<String, String> info = new LinkedHashMap<>();
					info.put("title", title);
					info.put("type", type);
					info.put("badge", card.findElement(By.cssSelector(".st-group-status-badge")).getText().trim());
					info.put("text", card.getText());
					List<String> codes = new ArrayList<>();
					for (WebElement c : card.findElements(By.cssSelector(".st-code-mono"))) {
						codes.add(c.getText().trim());
					}
					info.put("codes", String.join(",", codes));
					info.put("codeCount", String.valueOf(codes.size()));
					return info;
				}
			} catch (StaleElementReferenceException ignored) {
			}
		}
		return null;
	}

	public boolean clickRemoveOnSummaryCard(String groupName, String optionalType) {
		lastToast = "";
		for (WebElement card : pageDriver.findElements(SUMMARY_CARDS)) {
			try {
				String title = card.findElement(By.cssSelector(".st-group-card-title")).getText().trim();
				String type = card.findElement(By.cssSelector(".st-group-type-badge")).getText().trim();
				if (title.equalsIgnoreCase(groupName.trim())
						&& (optionalType == null || optionalType.isEmpty() || type.equalsIgnoreCase(optionalType))) {
					WebElement remBtn = card.findElement(By.cssSelector(".st-pill-btn-delete"));
					scrollElementToCenter(remBtn);
					jsExec.executeScript("arguments[0].click();", remBtn);
					try {
						waitWithSeconds(6).until(d -> readVisibleToasts().toLowerCase(Locale.ROOT).contains("removed"));
					} catch (TimeoutException ignored) {
					}
					lastToast = readVisibleToasts();
					try {
						waitWithSeconds(3).until(d -> isUnsavedBannerVisible());
					} catch (TimeoutException ignored) {
					}
					return true;
				}
			} catch (StaleElementReferenceException ignored) {
			}
		}
		return false;
	}

	public void clickSubmit() {
		lastToast = "";
		lastSuccessToastCount = 0;
		scrollAndClick(SUBMIT_BTN);
		waitAfterSubmit();
	}

	public void rapidDoubleClickSubmit() {
		lastToast = "";
		lastSuccessToastCount = 0;
		WebElement btn = wait15.until(ExpectedConditions.elementToBeClickable(SUBMIT_BTN));
		scrollElementToCenter(btn);
		jsExec.executeScript("arguments[0].click(); arguments[0].click();", btn);
		waitAfterSubmit();
		lastSuccessToastCount = pageDriver
				.findElements(By.cssSelector(".ant-message-notice-success, .ant-message-notice .ant-message-success"))
				.size();
	}

	private void waitAfterSubmit() {
		try {
			waitWithSeconds(15).until(d -> {
				if (isSavedAlertVisible() || !getAllVisibleFieldErrors().isEmpty()) {
					return true;
				}
				String toast = readVisibleToasts().toLowerCase();
				if (toast.isEmpty()) {
					return false;
				}
				// Ignore lingering staging/removal info toasts from before clicking Submit
				return toast.contains("information has been saved")
						|| toast.contains("error")
						|| toast.contains("fail")
						|| toast.contains("500")
						|| toast.contains("please select");
			});
		} catch (TimeoutException ignored) {
		}
		lastToast = readVisibleToasts();
		waitForAntSpinnersToDisappear();
	}

	public void clickClear() {
		lastToast = "";
		scrollAndClick(CLEAR_BTN);
		waitForAntSpinnersToDisappear();
	}

	public void clickBack() {
		String before = pageDriver.getCurrentUrl();
		scrollAndClick(BACK_BTN);
		wait15.until(d -> !d.getCurrentUrl().equals(before));
		waitForPageReady();
	}

	public void clickCancel() {
		String before = pageDriver.getCurrentUrl();
		scrollAndClick(CANCEL_BTN);
		wait15.until(d -> !d.getCurrentUrl().equals(before));
		waitForPageReady();
	}

	public void injectSimulated500OnSaveRequests() {
		jsExec.executeScript(
				"window.__origFetch = window.fetch;" +
				"window.fetch = function(url, opts) {" +
				"  var m = (opts && opts.method ? opts.method : 'GET').toUpperCase();" +
				"  if (m === 'POST' || m === 'PUT' || m === 'DELETE') {" +
				"    return Promise.resolve(new Response(JSON.stringify({message:'Simulated 500 Internal Server Error'}), {status:500, headers:{'Content-Type':'application/json'}}));" +
				"  }" +
				"  return window.__origFetch.apply(this, arguments);" +
				"};" +
				"window.__origXhrOpen = XMLHttpRequest.prototype.open;" +
				"window.__origXhrSend = XMLHttpRequest.prototype.send;" +
				"XMLHttpRequest.prototype.open = function(method, url) {" +
				"  this.__method = (method || 'GET').toUpperCase();" +
				"  return window.__origXhrOpen.apply(this, arguments);" +
				"};" +
				"XMLHttpRequest.prototype.send = function() {" +
				"  if (this.__method === 'POST' || this.__method === 'PUT' || this.__method === 'DELETE') {" +
				"    var body = '{\"message\":\"Simulated 500 Internal Server Error\"}';" +
				"    Object.defineProperty(this, 'status', {value: 500, configurable: true});" +
				"    Object.defineProperty(this, 'statusText', {value: 'Internal Server Error', configurable: true});" +
				"    Object.defineProperty(this, 'readyState', {value: 4, configurable: true});" +
				"    Object.defineProperty(this, 'responseText', {value: body, configurable: true});" +
				"    Object.defineProperty(this, 'response', {value: body, configurable: true});" +
				"    if (this.onreadystatechange) this.onreadystatechange();" +
				"    if (this.onload) this.onload();" +
				"    if (this.onloadend) this.onloadend();" +
				"    return;" +
				"  }" +
				"  return window.__origXhrSend.apply(this, arguments);" +
				"};");
	}

	public void restoreNetworkHooks() {
		try {
			jsExec.executeScript(
					"if (window.__origFetch) { window.fetch = window.__origFetch; delete window.__origFetch; }" +
					"if (window.__origXhrOpen) { XMLHttpRequest.prototype.open = window.__origXhrOpen; delete window.__origXhrOpen; }" +
					"if (window.__origXhrSend) { XMLHttpRequest.prototype.send = window.__origXhrSend; delete window.__origXhrSend; }");
		} catch (Exception ignored) {
		}
	}

	// =========================================================================
	// Toast / Error Readers & Cleanup Helper
	// =========================================================================

	public List<String> getAllVisibleFieldErrors() {
		List<String> errs = new ArrayList<>();
		for (WebElement e : pageDriver.findElements(ALL_FIELD_ERRORS)) {
			try {
				if (e.isDisplayed() && !e.getText().trim().isEmpty()) {
					errs.add(e.getText().trim());
				}
			} catch (StaleElementReferenceException ignored) {
			}
		}
		return errs;
	}

	private String readVisibleToasts() {
		StringBuilder sb = new StringBuilder();
		for (WebElement e : pageDriver.findElements(TOAST_NOTICES)) {
			try {
				if (e.isDisplayed()) {
					String txt = e.getText().trim();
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

	public int getLastSuccessToastCount() {
		return lastSuccessToastCount;
	}

	public boolean isSavedSuccessDisplayed() {
		if (isSavedAlertVisible()) {
			return true;
		}
		String t = lastToast.toLowerCase();
		if (t.contains("your information has been saved") || t.contains("information has been saved")) {
			return true;
		}
		// Guard against false positives on messages containing "unsaved" or "not saved"
		return t.contains("saved") && !t.contains("unsaved") && !t.contains("not saved")
				&& !t.contains("error") && !t.contains("fail");
	}

	public boolean isErrorToastOrAlertDisplayed() {
		boolean hasErrorEl = !pageDriver.findElements(By.cssSelector(
				".ant-message-error, .ant-message-notice-error, .ant-notification-notice-error, .ant-alert-error"))
				.isEmpty();
		String t = lastToast.toLowerCase();
		boolean hasErrorText = t.contains("error") || t.contains("fail") || t.contains("500")
				|| t.contains("unable") || t.contains("something went wrong");
		return hasErrorEl || hasErrorText;
	}

	public boolean isAlertPresent() {
		try {
			pageDriver.switchTo().alert();
			return true;
		} catch (Exception e) {
			return false;
		}
	}

	public void cleanupSyntheticGroups(Map<String, List<String[]>> specialtyToGroups) {
		if (specialtyToGroups == null || specialtyToGroups.isEmpty()) {
			return;
		}
		restoreNetworkHooks();
		for (Map.Entry<String, List<String[]>> entry : specialtyToGroups.entrySet()) {
			String specialty = entry.getKey();
			List<String[]> groups = entry.getValue();
			if (groups == null || groups.isEmpty()) {
				continue;
			}
			try {
				openFreshPage();
				selectSpecialty(specialty, true);
				boolean removedAny = false;
				for (String[] pair : groups) {
					if (clickRemoveOnSummaryCard(pair[1], pair[0])) {
						removedAny = true;
					}
				}
				if (removedAny) {
					clickSubmit();
					if (!isSavedSuccessDisplayed()) {
						System.err.println("[SpecialtyTemplate Cleanup WARN] Submit confirmation not observed while cleaning specialty '"
								+ specialty + "'. Last toast: " + lastToast);
					}
				}
			} catch (Exception e) {
				System.err.println("[SpecialtyTemplate Cleanup WARN] Failed cleaning synthetic groups for specialty '"
						+ specialty + "': " + e.getMessage());
			}
		}
	}

	// =========================================================================
	// DataFaker Synthetic Group Name Generator (HIPAA Safe)
	// =========================================================================

	public String generateSyntheticGroupName(String prefix) {
		String word = FAKER.medical().diseaseName().replaceAll("[^A-Za-z0-9]", "");
		if (word.length() > 6) {
			word = word.substring(0, 6);
		}
		if (word.isEmpty()) {
			word = "Grp";
		}
		long ts = System.currentTimeMillis() % 46656L; // 3-char base36
		int seq = GROUP_SEQ.incrementAndGet() % 1296;  // 2-char base36
		String token = String.format("%3s%2s",
				Long.toString(ts, 36).toUpperCase(Locale.ROOT),
				Integer.toString(seq, 36).toUpperCase(Locale.ROOT)).replace(' ', '0');
		return prefix + word + token;
	}
}
