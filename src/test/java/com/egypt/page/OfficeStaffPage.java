package com.egypt.page;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.PageFactory;

import com.egypt.utills.BaseClass;
import com.egypt.utills.ConfigReader;
import com.egypt.utills.TestDataGenerator;

/**
 * Office Staff page object (Practice Details > Office Staff).
 * All page/form/workflow logic lives here and uses BaseClass Explicit & FluentWait methods
 * for CI/CD stability (no fixed Thread.sleep).
 */
public class OfficeStaffPage extends BaseClass {

	// ---------- Sidebar & Navigation ----------
	private static final By PRACTICE_DETAILS_MENU = By.xpath(
			"//span[@class='sidebar-label' and normalize-space()='Practice Details']");
	private static final By OFFICE_STAFF_MENU = By.xpath(
			"//a[contains(@class,'submenu-item') and normalize-space()='Office Staff']");
	private static final By BACK_TO_SEARCH_BTN = By.xpath(
			"//button[contains(normalize-space(),'Back to Search')]");
	private static final By CREATE_NAV_BTN = By.xpath(
			"//button[contains(normalize-space(),'Create') or contains(normalize-space(),'New Staff') or contains(normalize-space(),'Add Staff') or contains(normalize-space(),'Add Office Staff')]");

	// ---------- Page headers ----------
	private static final By CREATE_HEADER = By.xpath(
			"//*[self::h1 or self::h2 or self::h3 or self::h4][contains(normalize-space(),'Create') and contains(normalize-space(),'Staff')]");
	private static final By MODIFY_HEADER = By.xpath(
			"//*[self::h1 or self::h2 or self::h3 or self::h4][(contains(normalize-space(),'Modify') or contains(normalize-space(),'Edit') or contains(normalize-space(),'Update')) and contains(normalize-space(),'Staff')]");
	private static final By SEARCH_HEADER = By.xpath(
			"//*[self::h1 or self::h2 or self::h3 or self::h4][contains(normalize-space(),'Search') and contains(normalize-space(),'Staff')]");

	// ---------- Ant Design controls ----------
	private static final By VISIBLE_OPTIONS = By.xpath(
			"//div[contains(@class,'ant-select-dropdown') and not(contains(@class,'ant-select-dropdown-hidden'))]//div[contains(@class,'ant-select-item-option')]");
	private static final By SAVE_BTN = By.xpath(
			"//button[@type='submit' and (normalize-space()='Save' or normalize-space()='Submit' or contains(normalize-space(),'Create') or contains(normalize-space(),'Update'))] | //button[normalize-space()='Save' or normalize-space()='Submit']");
	private static final By CANCEL_BTN = By.xpath("//button[normalize-space()='Cancel']");
	private static final By SEARCH_BTN = By.xpath(
			"//button[@type='submit' and contains(normalize-space(),'Search')] | //button[normalize-space()='Search' or normalize-space()='Search Again']");
	private static final By CLEAR_BTN = By.xpath("//button[normalize-space()='Clear' or normalize-space()='Reset']");

	// ---------- Search table & row actions ----------
	private static final By RESULT_ROWS = By.xpath("//tr[contains(@class,'ant-table-row')]");
	private static final By EMPTY_STATE = By.xpath(
			"//*[contains(@class,'ant-empty-description') or contains(normalize-space(),'did not yield any results') or contains(normalize-space(),'No staff') or contains(normalize-space(),'No records') or normalize-space()='No data']");
	private static final By FIRST_MODIFY_BTN = By.xpath(
			"(//tr[contains(@class,'ant-table-row')]//button[normalize-space()='Modify' or normalize-space()='Edit'])[1]");
	private static final By FIRST_STATUS_BTN = By.xpath(
			"(//tr[contains(@class,'ant-table-row')]//button[contains(normalize-space(),'Status') or normalize-space()='Deactivate' or normalize-space()='Activate'])[1]");
	private static final By MODAL_CONFIRM_YES_BTN = By.xpath(
			"//div[contains(@class,'ant-modal-content') or contains(@class,'ant-popover-inner')]//button[contains(normalize-space(),'Yes') or normalize-space()='OK' or normalize-space()='Confirm']");

	// ---------- Errors & confirmations ----------
	private static final By ALL_FIELD_ERRORS = By.xpath(
			"//div[contains(@class,'ant-form-item-explain-error')][normalize-space()!='']");
	private static final By SUCCESS_BANNER = By.xpath(
			"//*[not(*) and (contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'created successfully')"
					+ " or contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'saved successfully')"
					+ " or contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'updated successfully')"
					+ " or contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'staff created'))]");

	private static final ThreadLocal<String> LATEST_TOAST = ThreadLocal.withInitial(() -> "");
	private static volatile String discoveredStaffBaseRoute = "";

	private WebDriver pageDriver;
	private String lastToast = "";

	public OfficeStaffPage(WebDriver driver) {
		if (driver == null) {
			throw new IllegalArgumentException("WebDriver is NULL. Initialize driver before creating OfficeStaffPage.");
		}
		this.pageDriver = driver;
		PageFactory.initElements(driver, this);
	}

	private String baseUrl() {
		return ConfigReader.get("app.url").replaceAll("/$", "");
	}

	private boolean isVisible(By locator) {
		List<WebElement> list = pageDriver.findElements(locator);
		if (list.isEmpty()) {
			return false;
		}
		try {
			return displayedMethod(list.get(0));
		} catch (StaleElementReferenceException e) {
			return false;
		}
	}

	// ---------------- Test Data Generation ----------------

	public Map<String, String> generateFreshStaffData() {
		Map<String, String> data = new LinkedHashMap<>();
		String first = "AutoStaff" + TestDataGenerator.firstName().replaceAll("[^A-Za-z]", "");
		if (first.length() > 16) {
			first = first.substring(0, 16);
		}
		String last = TestDataGenerator.lastName().replaceAll("[^A-Za-z]", "");
		data.put("firstName", first);
		data.put("lastName", last);
		data.put("prefix", "Mr");
		data.put("nationalId", TestDataGenerator.egyptNationalId());
		data.put("sex", "Male");
		data.put("address1", TestDataGenerator.address1());
		data.put("city", ConfigReader.get("location.city"));
		data.put("governorate", ConfigReader.get("location.governorate"));
		data.put("zip", TestDataGenerator.postalCode());
		data.put("email", TestDataGenerator.email(first, last));
		data.put("dayPhone", "010" + TestDataGenerator.postalCode() + "12");
		data.put("userName", ("stf" + TestDataGenerator.postalCode() + first.substring(0, 3)).toLowerCase());
		data.put("password", ConfigReader.get("officestaff.password"));
		data.put("userType", ConfigReader.get("officestaff.defaultUserType"));
		return data;
	}

	public String generateUpdatedFirstName(String prefix) {
		String name = prefix + TestDataGenerator.firstName().replaceAll("[^A-Za-z]", "");
		return name.length() > 16 ? name.substring(0, 16) : name;
	}

	public String generateUpdatedLastName() {
		return TestDataGenerator.lastName().replaceAll("[^A-Za-z]", "");
	}

	// ---------------- Navigation ----------------

	public void openOfficeStaffFromSidebar() {
		waitForPageReady();
		boolean clickedMenu = false;
		try {
			if (!isVisible(OFFICE_STAFF_MENU)) {
				safeClickLocator(PRACTICE_DETAILS_MENU);
				try {
					explicitWaitDriver(5).until(d -> isVisible(OFFICE_STAFF_MENU));
				} catch (Exception ignored) {
					safeClickLocator(PRACTICE_DETAILS_MENU);
					explicitWaitDriver(5).until(d -> isVisible(OFFICE_STAFF_MENU));
				}
			}
			WebElement menu = waitForVisibleLocator(OFFICE_STAFF_MENU);
			String href = menu.getDomAttribute("href");
			if (href != null && !href.isEmpty()) {
				String clean = href.replaceFirst("^https?://[^/]+", "")
						.replaceFirst("^/[^/]+(?=/(staff|office-staff|officestaff))", "")
						.replaceFirst("/(create|search|modify|list).*$", "");
				if (!clean.isEmpty()) {
					discoveredStaffBaseRoute = clean;
				}
			}
			safeClickLocator(OFFICE_STAFF_MENU);
			clickedMenu = true;
		} catch (Exception ignored) {
		}
		if (!clickedMenu) {
			goToUrl(staffRoute("create"));
		}
		waitForPageReady();
		try {
			explicitWaitDriver(15).until(d -> d.getCurrentUrl().toLowerCase().contains("staff")
					|| isCreatePageDisplayed() || isSearchPageDisplayed());
		} catch (Exception ignored) {
		}
		waitForAntSpinnersToDisappear();
	}

	private String staffRoute(String action) {
		String prefix = !discoveredStaffBaseRoute.isEmpty() ? discoveredStaffBaseRoute : "/staff/office-staff";
		return baseUrl() + prefix + "/" + action;
	}

	public void openCreatePage() {
		waitForPageReady();
		By formReadyLoc = selectBoxByIdOrLabel(
				new String[] { "oid", "locationId", "locId", "locId1", "officeLocation" }, "Location");
		if (isCreatePageDisplayed() && isVisible(formReadyLoc)) {
			return;
		}
		if (!getApplnUrl().toLowerCase().contains("/staff/office")) {
			openOfficeStaffFromSidebar();
			if (isCreatePageDisplayed() && isVisible(formReadyLoc)) {
				return;
			}
		}
		if (getApplnUrl().toLowerCase().contains("/staff/office") && isVisible(CREATE_NAV_BTN)) {
			safeClickLocator(CREATE_NAV_BTN);
		} else if (!isCreatePageDisplayed()) {
			openOfficeStaffFromSidebar();
			if (!isCreatePageDisplayed() && isVisible(CREATE_NAV_BTN)) {
				safeClickLocator(CREATE_NAV_BTN);
			} else if (!isCreatePageDisplayed()) {
				goToUrl(staffRoute("create"));
			}
		}
		waitForPageReady();
		fluentWaitFor().withMessage("OfficeStaffPage.openCreatePage: form did not load. URL: " + getApplnUrl())
				.until(d -> isCreatePageDisplayed() && (isVisible(formReadyLoc) || isVisible(SAVE_BTN)));
		waitForAntSpinnersToDisappear();
	}

	public void openSearchPage() {
		waitForPageReady();
		if (isSearchPageDisplayed()) {
			return;
		}
		if (!getApplnUrl().toLowerCase().contains("/staff/office")) {
			openOfficeStaffFromSidebar();
			if (isSearchPageDisplayed()) {
				return;
			}
		}
		if (isVisible(BACK_TO_SEARCH_BTN)) {
			safeClickLocator(BACK_TO_SEARCH_BTN);
		} else {
			goToUrl(staffRoute("search"));
		}
		waitForPageReady();
		waitUntilFluent(d -> isSearchPageDisplayed() || isVisible(SEARCH_BTN));
	}

	public boolean isCreatePageDisplayed() {
		return isVisible(CREATE_HEADER) || getApplnUrl().toLowerCase().matches(".*staff.*/create.*");
	}

	public boolean isModifyPageDisplayed() {
		return isVisible(MODIFY_HEADER) || getApplnUrl().toLowerCase().matches(".*staff.*/(modify|edit).*");
	}

	public boolean isSearchPageDisplayed() {
		return isVisible(SEARCH_HEADER) || getApplnUrl().toLowerCase().matches(".*staff.*/search.*");
	}

	// ---------------- Dynamic Ant Design Locators ----------------

	private By inputByIdOrLabel(String[] ids, String... labelKeywords) {
		StringBuilder xpath = new StringBuilder();
		for (String id : ids) {
			if (xpath.length() > 0) {
				xpath.append(" | ");
			}
			xpath.append("//input[@id='").append(id).append("']");
		}
		for (String kw : labelKeywords) {
			if (xpath.length() > 0) {
				xpath.append(" | ");
			}
			String lower = kw.toLowerCase();
			xpath.append("//div[contains(@class,'ant-form-item')][.//label[contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'")
					.append(lower).append("')]]//input[not(@type='search') and not(@type='radio') and not(@type='checkbox')]");
		}
		return By.xpath(xpath.toString());
	}

	private By selectBoxByIdOrLabel(String[] ids, String... labelKeywords) {
		StringBuilder xpath = new StringBuilder();
		for (String id : ids) {
			if (xpath.length() > 0) {
				xpath.append(" | ");
			}
			xpath.append("//input[@id='").append(id).append("']/ancestor::div[contains(@class,'ant-select-selector')]");
		}
		for (String kw : labelKeywords) {
			if (xpath.length() > 0) {
				xpath.append(" | ");
			}
			String lower = kw.toLowerCase();
			xpath.append("//div[contains(@class,'ant-form-item')][.//label[contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'")
					.append(lower).append("')]]//div[contains(@class,'ant-select-selector')]");
		}
		return By.xpath(xpath.toString());
	}

	private By selectedItemByIdOrLabel(String[] ids, String... labelKeywords) {
		StringBuilder xpath = new StringBuilder();
		for (String id : ids) {
			if (xpath.length() > 0) {
				xpath.append(" | ");
			}
			xpath.append("//input[@id='").append(id)
					.append("']/ancestor::div[contains(@class,'ant-select-selector')]//span[contains(@class,'ant-select-selection-item')]");
		}
		for (String kw : labelKeywords) {
			if (xpath.length() > 0) {
				xpath.append(" | ");
			}
			String lower = kw.toLowerCase();
			xpath.append("//div[contains(@class,'ant-form-item')][.//label[contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'")
					.append(lower).append("')]]//span[contains(@class,'ant-select-selection-item')]");
		}
		return By.xpath(xpath.toString());
	}

	private boolean isFieldPresent(By locator) {
		return !pageDriver.findElements(locator).isEmpty();
	}

	private void enterFieldIfPresent(String[] ids, String value, String... labelKeywords) {
		By locator = inputByIdOrLabel(ids, labelKeywords);
		if (isFieldPresent(locator)) {
			safeTypeLocator(locator, value);
		}
	}

	private void enterFieldRequired(String[] ids, String value, String... labelKeywords) {
		By locator = inputByIdOrLabel(ids, labelKeywords);
		waitForVisibleLocator(locator);
		safeTypeLocator(locator, value);
	}

	private String getFieldValue(String[] ids, String... labelKeywords) {
		By locator = inputByIdOrLabel(ids, labelKeywords);
		List<WebElement> els = pageDriver.findElements(locator);
		if (els.isEmpty()) {
			return "";
		}
		String val = getDomProperty(els.get(0), "value");
		return val == null ? "" : val.trim();
	}

	private void waitForDropdownsClosed() {
		try {
			explicitWaitDriver(3).until(d -> d.findElements(VISIBLE_OPTIONS).isEmpty());
		} catch (Exception ignored) {
		}
	}

	private String selectDropdownOption(String[] ids, String targetText, boolean allowFallback, String... labelKeywords) {
		waitForDropdownsClosed();
		By boxLocator = selectBoxByIdOrLabel(ids, labelKeywords);
		By scopedOptions = VISIBLE_OPTIONS;
		for (int attempt = 0; attempt < 3; attempt++) {
			try {
				waitForVisibleLocator(boxLocator);
				safeClickLocator(boxLocator);
				WebElement freshBox = waitForVisibleLocator(boxLocator);
				List<WebElement> inputs = freshBox.findElements(By.xpath(".//input[@aria-controls]"));
				if (!inputs.isEmpty()) {
					String listId = inputs.get(0).getDomAttribute("aria-controls");
					if (listId != null && !listId.isEmpty()) {
						scopedOptions = By.xpath("//*[@id='" + listId
								+ "']/ancestor::div[contains(@class,'ant-select-dropdown')][1]//div[contains(@class,'ant-select-item-option')]");
					}
				}
				break;
			} catch (StaleElementReferenceException e) {
				if (attempt == 2) {
					throw e;
				}
				waitForAntSpinnersToDisappear();
			}
		}

		List<WebElement> options = waitForDropdownOptions(scopedOptions, 8);
		if (options.isEmpty()) {
			options = waitForDropdownOptions(VISIBLE_OPTIONS, 5);
		}
		String chosen = clickMatchingOption(options, targetText, allowFallback);
		if (chosen.isEmpty() && targetText != null && !targetText.isEmpty()) {
			for (int i = 0; i < 60 && chosen.isEmpty(); i++) {
				pageDriver.switchTo().activeElement().sendKeys(Keys.ARROW_DOWN);
				chosen = clickMatchingOption(pageDriver.findElements(scopedOptions), targetText, false);
			}
		}
		if (chosen.isEmpty()) {
			pageDriver.switchTo().activeElement().sendKeys(Keys.ESCAPE);
		}
		waitForDropdownsClosed();
		waitForAntSpinnersToDisappear();
		return chosen;
	}

	private String selectDropdownOptionByIndex(String[] ids, int index, String... labelKeywords) {
		waitForDropdownsClosed();
		By boxLocator = selectBoxByIdOrLabel(ids, labelKeywords);
		WebElement box = waitForVisibleLocator(boxLocator);
		safeClickLocator(boxLocator);

		By scopedOptions = VISIBLE_OPTIONS;
		List<WebElement> inputs = box.findElements(By.xpath(".//input[@aria-controls]"));
		if (!inputs.isEmpty()) {
			String listId = inputs.get(0).getDomAttribute("aria-controls");
			if (listId != null && !listId.isEmpty()) {
				scopedOptions = By.xpath("//*[@id='" + listId
						+ "']/ancestor::div[contains(@class,'ant-select-dropdown')][1]//div[contains(@class,'ant-select-item-option')]");
			}
		}

		List<WebElement> options = waitForDropdownOptions(scopedOptions, 8);
		if (options.isEmpty()) {
			options = waitForDropdownOptions(VISIBLE_OPTIONS, 5);
		}
		int validIdx = 0;
		WebElement lastValid = null;
		String lastValidText = "";
		for (WebElement opt : options) {
			try {
				String title = opt.getDomAttribute("title");
				String text = (title != null && !title.trim().isEmpty()) ? title.trim() : opt.getText().trim();
				if (text.isEmpty() || text.equalsIgnoreCase("Select One") || text.equalsIgnoreCase("SELECT")
						|| text.equalsIgnoreCase("Select")) {
					continue;
				}
				lastValid = opt;
				lastValidText = text;
				if (validIdx == index) {
					jsClick(opt);
					waitForDropdownsClosed();
					return text;
				}
				validIdx++;
			} catch (StaleElementReferenceException ignored) {
			}
		}
		if (lastValid != null) {
			jsClick(lastValid);
			waitForDropdownsClosed();
			return lastValidText;
		}
		pageDriver.switchTo().activeElement().sendKeys(Keys.ESCAPE);
		waitForDropdownsClosed();
		return "";
	}

	private String clickMatchingOption(List<WebElement> options, String targetText, boolean allowFallback) {
		WebElement firstValid = null;
		String firstValidText = "";
		for (WebElement opt : options) {
			try {
				String title = opt.getDomAttribute("title");
				String text = (title != null && !title.trim().isEmpty()) ? title.trim() : opt.getText().trim();
				if (text.isEmpty() || text.equalsIgnoreCase("Select One") || text.equalsIgnoreCase("SELECT")
						|| text.equalsIgnoreCase("Select")) {
					continue;
				}
				if (firstValid == null) {
					firstValid = opt;
					firstValidText = text;
				}
				if (targetText != null && !targetText.isEmpty()
						&& (text.equalsIgnoreCase(targetText) || text.toLowerCase().contains(targetText.toLowerCase()))) {
					jsClick(opt);
					return text;
				}
			} catch (StaleElementReferenceException ignored) {
			}
		}
		if (allowFallback && firstValid != null) {
			jsClick(firstValid);
			return firstValidText;
		}
		return "";
	}

	private String getSelectedDropdownValue(String[] ids, String... labelKeywords) {
		By locator = selectedItemByIdOrLabel(ids, labelKeywords);
		List<WebElement> items = pageDriver.findElements(locator);
		if (items.isEmpty()) {
			return "";
		}
		String text = items.get(0).getText().trim();
		return (text.equalsIgnoreCase("Select One") || text.equalsIgnoreCase("SELECT")) ? "" : text;
	}

	// ---------------- Office Staff Field Actions ----------------

	public String selectLocation(String locationName, boolean allowFallback) {
		String preferred = (locationName == null || locationName.isEmpty()) ? "NEW VALUE HOSPITAL" : locationName;
		String selected = selectDropdownOption(
				new String[] { "oid", "locationId", "locId", "locId1", "officeLocation" },
				preferred,
				allowFallback,
				"Location");
		if (selected.isEmpty() && allowFallback) {
			selected = selectDropdownOption(
					new String[] { "oid", "locationId", "locId", "locId1", "officeLocation" },
					"",
					true,
					"Location");
		}
		return selected;
	}

	public String getSelectedLocation() {
		return getSelectedDropdownValue(
				new String[] { "oid", "locationId", "locId", "locId1", "officeLocation" },
				"Location");
	}

	public String selectProvider(String providerName, boolean allowFallback) {
		String selected = selectDropdownOption(
				new String[] { "doid", "providerId", "physicianId", "docId", "doctorId" },
				providerName,
				allowFallback,
				"Provider", "Physician");
		// If the chosen Location has no assigned providers, switch to NEW VALUE HOSPITAL which has active providers
		if (selected.isEmpty() && allowFallback) {
			selectDropdownOption(
					new String[] { "oid", "locationId", "locId", "locId1", "officeLocation" },
					"NEW VALUE HOSPITAL",
					true,
					"Location");
			selected = selectDropdownOption(
					new String[] { "doid", "providerId", "physicianId", "docId", "doctorId" },
					providerName,
					true,
					"Provider", "Physician");
		}
		return selected;
	}

	public String getSelectedProvider() {
		return getSelectedDropdownValue(
				new String[] { "doid", "providerId", "physicianId", "docId", "doctorId" },
				"Provider", "Physician");
	}

	public String selectPrefix(String prefix) {
		return selectDropdownOption(new String[] { "prefix", "sPrefix", "titlePrefix" }, prefix, true, "Prefix");
	}

	public String selectSex(String sex) {
		return selectDropdownOption(new String[] { "sex", "gender", "sSex" }, sex, true, "Sex", "Gender");
	}

	public void enterNationalId(String nationalId) {
		enterFieldIfPresent(new String[] { "ssn", "nationalId", "nid", "sosec" }, nationalId, "National ID");
	}

	public String selectUserType(String userType) {
		By radioLocator = By.xpath(
				"//label[contains(@class,'ant-radio-wrapper')][.//span[contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'"
						+ userType.toLowerCase() + "')]]");
		if (isFieldPresent(radioLocator)) {
			safeClickLocator(radioLocator);
			return userType;
		}
		// Feature file uses logical aliases Type1 / Type2 -> map to Admin Level 1 / Admin Level 2 or option index 0 / 1
		if ("Type1".equalsIgnoreCase(userType)) {
			String matched = selectDropdownOption(new String[] { "userType", "staffType", "roleType" }, "Level 1", false, "User Type");
			return !matched.isEmpty() ? matched : selectDropdownOptionByIndex(new String[] { "userType", "staffType", "roleType" }, 0, "User Type");
		}
		if ("Type2".equalsIgnoreCase(userType)) {
			String matched = selectDropdownOption(new String[] { "userType", "staffType", "roleType" }, "Level 2", false, "User Type");
			return !matched.isEmpty() ? matched : selectDropdownOptionByIndex(new String[] { "userType", "staffType", "roleType" }, 1, "User Type");
		}
		return selectDropdownOption(
				new String[] { "userType", "staffType", "roleType" },
				userType,
				true,
				"User Type");
	}

	public String getSelectedUserType() {
		By checkedRadio = By.xpath(
				"//div[contains(@class,'ant-form-item')][.//label[contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'user type')]]//label[contains(@class,'ant-radio-wrapper-checked')]");
		List<WebElement> radios = pageDriver.findElements(checkedRadio);
		if (!radios.isEmpty()) {
			return radios.get(0).getText().trim();
		}
		return getSelectedDropdownValue(new String[] { "userType", "staffType", "roleType" }, "User Type");
	}

	public void enterFirstName(String firstName) {
		enterFieldRequired(new String[] { "firstName", "sFirstName", "staffFirstName" }, firstName, "First Name", "First");
	}

	public String getFirstName() {
		return getFieldValue(new String[] { "firstName", "sFirstName", "staffFirstName" }, "First Name", "First");
	}

	public void enterLastName(String lastName) {
		enterFieldRequired(new String[] { "lastName", "sLastName", "staffLastName" }, lastName, "Last Name", "Last");
	}

	public String getLastName() {
		return getFieldValue(new String[] { "lastName", "sLastName", "staffLastName" }, "Last Name", "Last");
	}

	public void enterEmail(String email) {
		enterFieldIfPresent(new String[] { "email", "sEmail", "emailId" }, email, "Email");
	}

	public String getEmail() {
		return getFieldValue(new String[] { "email", "sEmail", "emailId" }, "Email");
	}

	public void enterPhone(String phone) {
		enterFieldIfPresent(new String[] { "dayPhone", "phone", "telephone", "sTelephone", "mobile" }, phone,
				"Phone", "Telephone", "Mobile");
	}

	public void enterAddressDetails(String address1, String city, String governorate, String postalCode) {
		enterFieldIfPresent(new String[] { "address1", "sAddress1" }, address1, "Address 1", "Address1", "Address");
		enterFieldIfPresent(new String[] { "city", "sCity" }, city, "City");
		By govSelect = selectBoxByIdOrLabel(new String[] { "stateCode", "sStateCode", "governorate" },
				"Governorate", "State");
		if (isFieldPresent(govSelect)) {
			selectDropdownOption(new String[] { "stateCode", "sStateCode", "governorate" },
					governorate, true, "Governorate", "State");
		}
		enterFieldIfPresent(new String[] { "zip", "postalCode", "sZip" }, postalCode, "Postal Code", "Zip");
	}

	public void enterUsername(String username) {
		enterFieldRequired(new String[] { "userName", "username", "loginNm" }, username, "User Name", "Username");
	}

	public String getUsername() {
		return getFieldValue(new String[] { "userName", "username", "loginNm" }, "User Name", "Username");
	}

	public void enterPassword(String password) {
		enterFieldRequired(new String[] { "password", "passWord" }, password, "Password");
		enterFieldIfPresent(new String[] { "confirmPassword", "rePassword" }, password, "Confirm Password");
	}

	// ---------------- High-Level Business Workflows ----------------

	public void fillStaffDetails(Map<String, String> data) {
		selectPrefix(data.getOrDefault("prefix", "Mr"));
		enterFirstName(data.get("firstName"));
		enterLastName(data.get("lastName"));
		enterNationalId(data.getOrDefault("nationalId", TestDataGenerator.egyptNationalId()));
		selectSex(data.getOrDefault("sex", "Male"));
		enterAddressDetails(data.get("address1"), data.get("city"), data.get("governorate"), data.get("zip"));
		enterEmail(data.get("email"));
		enterPhone(data.get("dayPhone"));
	}

	public void fillCredentials(Map<String, String> data) {
		enterUsername(data.get("userName"));
		enterPassword(data.get("password"));
		if (getSelectedUserType().isEmpty()) {
			String chosenType = selectUserType(data.getOrDefault("userType", ConfigReader.get("officestaff.defaultUserType")));
			if (!chosenType.isEmpty()) {
				data.put("userType", chosenType);
			}
		}
	}

	public void fillRemainingMandatoryFields(Map<String, String> data) {
		selectLocation("", true);
		selectProvider("", true);
		fillStaffDetails(data);
		enterPassword(data.get("password"));
		selectUserType(data.get("userType"));
	}

	public void fillCompleteStaffForm(Map<String, String> data) {
		String selectedLoc = selectLocation(data.getOrDefault("location", ""), true);
		String selectedProv = selectProvider(data.getOrDefault("provider", ""), true);
		fillStaffDetails(data);
		fillCredentials(data);
		String selectedType = selectUserType(data.getOrDefault("userType", ConfigReader.get("officestaff.defaultUserType")));
		if (!selectedLoc.isEmpty()) {
			data.put("location", selectedLoc);
		}
		if (!selectedProv.isEmpty()) {
			data.put("provider", selectedProv);
		}
		if (!selectedType.isEmpty()) {
			data.put("userType", selectedType);
		}
	}

	/** Creates a fresh active Office Staff record so standalone CI/CD runs never depend on prior scenarios. */
	public Map<String, String> createSeedStaffRecord() {
		Map<String, String> seed = generateFreshStaffData();
		openCreatePage();
		fillCompleteStaffForm(seed);
		clickSave();
		return seed;
	}

	/** Creates a new Office Location and returns to Create Office Staff page for @AT002. */
	public String createPrerequisiteOfficeLocation() {
		OfficeLocationPage locPage = new OfficeLocationPage(pageDriver);
		locPage.openCreateLocation();
		String facilityName = TestDataGenerator.facilityName();
		String first = TestDataGenerator.firstName();
		String last = TestDataGenerator.lastName();

		Map<String, String> locData = new LinkedHashMap<>();
		locData.put("facilityName", facilityName);
		locData.put("firstName", first);
		locData.put("lastName", last);
		locData.put("address1", TestDataGenerator.address1());
		locData.put("city", ConfigReader.get("location.city"));
		locData.put("governorate", ConfigReader.get("location.governorate"));
		locData.put("postalCode", TestDataGenerator.postalCode());
		locData.put("dayPhone", TestDataGenerator.egyptPhone());
		locData.put("email", TestDataGenerator.email(first, last));

		locPage.enterLocationDetails(locData);
		locPage.clickContinue();
		if (!locPage.isConfirmationPageDisplayed()) {
			throw new IllegalStateException("Office Location confirmation page was not displayed");
		}
		locPage.clickCreateLocationBtn();
		if (!locPage.isSuccessDisplayed()) {
			throw new IllegalStateException("Failed to create prerequisite Office Location. Alerts: "
					+ locPage.getAlertMessages());
		}
		openOfficeStaffFromSidebar();
		openCreatePage();
		waitForPageReady();
		return facilityName;
	}

	public void updateFirstAndLastName(String firstName, String lastName) {
		enterFirstName(firstName);
		enterLastName(lastName);
	}

	// ---------------- Form & Search Actions ----------------

	public void clickSave() {
		lastToast = "";
		LATEST_TOAST.set("");
		safeClickLocator(SAVE_BTN);
		// If Ant Design inline validation errors appear immediately, form submission was blocked client-side
		if (getErrorCount() == 0) {
			lastToast = waitForToastMessage(8);
			LATEST_TOAST.set(lastToast);
		}
		waitForAntSpinnersToDisappear();
	}

	public void clickCancel() {
		lastToast = "";
		LATEST_TOAST.set("");
		safeClickLocator(CANCEL_BTN);
		waitForPageReady();
	}

	public void searchStaff(String searchKey, String fieldType) {
		openSearchPage();
		waitForAntSpinnersToDisappear();

		By targetInput;
		if ("username".equalsIgnoreCase(fieldType)) {
			targetInput = inputByIdOrLabel(new String[] { "userName", "username", "loginNm" }, "User Name", "Username");
		} else {
			targetInput = inputByIdOrLabel(new String[] { "firstName", "sFirstName", "staffFirstName" }, "First Name", "First");
		}
		waitForVisibleLocator(targetInput);
		safeTypeLocator(targetInput, searchKey);
		// Explicitly wait until the React input reflects the typed search key
		waitUntilFluent(d -> {
			List<WebElement> els = d.findElements(targetInput);
			if (els.isEmpty()) {
				return false;
			}
			String v = getDomProperty(els.get(0), "value");
			return v != null && v.trim().equalsIgnoreCase(searchKey.trim());
		});

		String previousRowSnapshot = getFirstRowText();
		safeClickLocator(SEARCH_BTN);
		waitForAntSpinnersToDisappear();
		// Wait briefly for search results to settle without throwing Broken TimeoutException when results match previous row
		try {
			fluentWaitFor(10, 250).until(d -> {
				for (WebElement spinner : d.findElements(By.cssSelector(".ant-spin-spinning"))) {
					try {
						if (displayedMethod(spinner)) {
							return false;
						}
					} catch (StaleElementReferenceException ignored) {
						return false;
					}
				}
				if (countMatchingRows(searchKey) >= 1) {
					return true;
				}
				if (isVisible(EMPTY_STATE)) {
					return true;
				}
				String currentRow = getFirstRowText();
				return !currentRow.isEmpty() && !currentRow.equals(previousRowSnapshot);
			});
		} catch (org.openqa.selenium.TimeoutException ignored) {
			waitForAntSpinnersToDisappear();
		}
	}

	public int countMatchingRows(String text) {
		int count = 0;
		for (WebElement row : pageDriver.findElements(RESULT_ROWS)) {
			try {
				if (row.getText().toLowerCase().contains(text.toLowerCase())) {
					count++;
				}
			} catch (StaleElementReferenceException ignored) {
			}
		}
		return count;
	}

	public String getFirstRowText() {
		List<WebElement> rows = pageDriver.findElements(RESULT_ROWS);
		return rows.isEmpty() ? "" : rows.get(0).getText().trim();
	}

	public void clickModifyOnFirstRow() {
		lastToast = "";
		LATEST_TOAST.set("");
		if (pageDriver.findElements(RESULT_ROWS).isEmpty()) {
			throw new AssertionError("No Office Staff search result rows found to click Modify.");
		}
		safeClickLocator(FIRST_MODIFY_BTN);
		waitForPageReady();
		// Wait until Modify Office Staff API finishes populating the form inputs (past the loading spinner)
		fluentWaitFor().withMessage("OfficeStaffPage.clickModifyOnFirstRow: Modify form did not populate. URL: " + getApplnUrl())
				.until(d -> (isModifyPageDisplayed() || isVisible(SAVE_BTN)) && !getFirstName().isEmpty());
	}

	public void clickStatusOnFirstRow() {
		safeClickLocator(FIRST_STATUS_BTN);
		waitForVisibleLocator(MODAL_CONFIRM_YES_BTN);
	}

	public void confirmStatusChangeYes() {
		lastToast = "";
		LATEST_TOAST.set("");
		safeClickLocator(MODAL_CONFIRM_YES_BTN);
		lastToast = waitForToastMessage(8);
		LATEST_TOAST.set(lastToast);
		waitForAntSpinnersToDisappear();
	}

	public boolean isAssociatedWithLocation(String expectedLocation) {
		String rowText = getFirstRowText();
		if (rowText.toLowerCase().contains(expectedLocation.toLowerCase())) {
			return true;
		}
		clickModifyOnFirstRow();
		return getSelectedLocation().toLowerCase().contains(expectedLocation.toLowerCase());
	}

	public boolean isUserTypeSavedCorrectly(String expectedUserType) {
		String rowText = getFirstRowText();
		if (rowText.toLowerCase().contains(expectedUserType.toLowerCase())) {
			return true;
		}
		clickModifyOnFirstRow();
		String saved = getSelectedUserType().toLowerCase();
		return !saved.isEmpty() && saved.contains(expectedUserType.toLowerCase());
	}

	// ---------------- Verifications ----------------

	public int getErrorCount() {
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

	public String getAllErrorMessages() {
		StringBuilder sb = new StringBuilder();
		for (WebElement e : pageDriver.findElements(ALL_FIELD_ERRORS)) {
			try {
				String text = e.getText().trim();
				if (!text.isEmpty()) {
					sb.append("[").append(text).append("] ");
				}
			} catch (StaleElementReferenceException ignored) {
			}
		}
		return sb.toString().trim();
	}

	public String getLastToast() {
		return lastToast.isEmpty() ? LATEST_TOAST.get() : lastToast;
	}

	public static String getLatestToast() {
		return LATEST_TOAST.get();
	}

	public boolean isSuccessMessageDisplayed() {
		String toast = getLastToast().toLowerCase();
		return toast.contains("success") || toast.contains("created") || toast.contains("saved")
				|| toast.contains("updated") || isVisible(SUCCESS_BANNER);
	}

	public boolean isDuplicateRejected() {
		if (isSuccessMessageDisplayed()) {
			return false;
		}
		boolean hasFeedback = getErrorCount() > 0 || !getLastToast().isEmpty();
		return hasFeedback && isCreatePageDisplayed();
	}

	// ---------------- Extended All-Fields Modify & Negative Helpers ----------------

	private void enterDateById(String id, String dateValue) {
		By locator = By.id(id);
		if (!isFieldPresent(locator)) {
			return;
		}
		WebElement field = waitForVisibleLocator(locator);
		scrollElementToCenter(field);
		safeTypeLocator(locator, dateValue);
		// Ant Design DatePicker displays MM/DD/YYYY while calendar cell @title uses YYYY-MM-DD
		String cellTitle = dateValue;
		if (dateValue.matches("\\d{2}/\\d{2}/\\d{4}")) {
			String[] parts = dateValue.split("/");
			cellTitle = parts[2] + "-" + parts[0] + "-" + parts[1];
		}
		By exactCell = By.xpath(
				"//div[contains(@class,'ant-picker-dropdown') and not(contains(@class,'ant-picker-dropdown-hidden'))]//td[contains(@class,'ant-picker-cell') and @title='"
						+ cellTitle + "']");
		try {
			WebElement cell = explicitWaitDriver(3).until(d -> {
				List<WebElement> list = d.findElements(exactCell);
				return list.isEmpty() ? null : list.get(0);
			});
			jsClick(cell);
		} catch (Exception ignored) {
			field.sendKeys(Keys.TAB);
		}
		try {
			explicitWaitDriver(2).until(d -> d.findElements(By.xpath(
					"//div[contains(@class,'ant-picker-dropdown') and not(contains(@class,'ant-picker-dropdown-hidden'))]"))
					.isEmpty());
		} catch (Exception ignored) {
		}
	}

	private void typeById(String id, String value) {
		By locator = By.id(id);
		if (isFieldPresent(locator)) {
			safeTypeLocator(locator, value);
		}
	}

	private void clearInputById(String id) {
		By locator = By.id(id);
		WebElement field = waitForVisibleLocator(locator);
		scrollElementToCenter(field);
		field.click();
		field.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.DELETE);
		field.sendKeys(Keys.TAB);
	}

	private String getValueById(String id) {
		List<WebElement> els = pageDriver.findElements(By.id(id));
		if (els.isEmpty()) {
			return "";
		}
		String val = getDomProperty(els.get(0), "value");
		return val == null ? "" : val.trim();
	}

	private String digitsOnly(String value) {
		return value == null ? "" : value.replaceAll("\\D", "");
	}

	private void selectRadioInFormItem(String labelKeyword, String optionLabel) {
		By radio = By.xpath(
				"//div[contains(@class,'ant-form-item')][.//label[contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'"
						+ labelKeyword.toLowerCase()
						+ "')]]//label[contains(@class,'ant-radio-wrapper')][normalize-space()='" + optionLabel + "']");
		if (isFieldPresent(radio)) {
			safeClickLocator(radio);
		}
	}

	private String getSelectedRadioInFormItem(String labelKeyword) {
		By checked = By.xpath(
				"//div[contains(@class,'ant-form-item')][.//label[contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'"
						+ labelKeyword.toLowerCase()
						+ "')]]//label[contains(@class,'ant-radio-wrapper-checked')]");
		List<WebElement> els = pageDriver.findElements(checked);
		return els.isEmpty() ? "" : els.get(0).getText().trim();
	}

	public String selectDepartment(String dept) {
		return selectDropdownOption(new String[] { "dept" }, dept, true, "Department");
	}

	public String getSelectedDepartment() {
		return getSelectedDropdownValue(new String[] { "dept" }, "Department");
	}

	public void enterTitle(String title) {
		enterFieldIfPresent(new String[] { "title" }, title, "Title");
	}

	public String getTitle() {
		return getValueById("title");
	}

	public String getSelectedPrefix() {
		return getSelectedDropdownValue(new String[] { "prefix", "sPrefix", "titlePrefix" }, "Prefix");
	}

	public void enterMiddleName(String middle) {
		enterFieldIfPresent(new String[] { "middleName" }, middle, "Middle");
	}

	public String getMiddleName() {
		return getValueById("middleName");
	}

	public String getNationalId() {
		return getValueById("ssn");
	}

	public void enterDateOfBirth(String dob) {
		enterDateById("dob", dob);
	}

	public String getDateOfBirth() {
		return getValueById("dob");
	}

	public String getSelectedSex() {
		return getSelectedDropdownValue(new String[] { "sex", "gender", "sSex" }, "Sex", "Gender");
	}

	public void enterAddress1(String address1) {
		enterFieldRequired(new String[] { "address1", "sAddress1" }, address1, "Address1", "Address 1");
	}

	public String getAddress1() {
		return getValueById("address1");
	}

	public void enterAddress2(String address2) {
		enterFieldIfPresent(new String[] { "address2", "sAddress2" }, address2, "Address2", "Address 2");
	}

	public String getAddress2() {
		return getValueById("address2");
	}

	public void enterCity(String city) {
		enterFieldRequired(new String[] { "city", "sCity" }, city, "City");
	}

	public String getCity() {
		return getValueById("city");
	}

	public String selectGovernorate(String governorate) {
		return selectDropdownOption(new String[] { "stateCode", "sStateCode", "governorate" },
				governorate, true, "Governorate", "State");
	}

	public String getSelectedGovernorate() {
		return getSelectedDropdownValue(new String[] { "stateCode", "sStateCode", "governorate" },
				"Governorate", "State");
	}

	public void enterPostalCode(String zip) {
		enterFieldIfPresent(new String[] { "zip", "postalCode", "sZip" }, zip, "Postal Code", "Zip");
	}

	public String getPostalCode() {
		return getValueById("zip");
	}

	public void enterDayPhone(String phone) {
		typeById("dayPhone", phone);
	}

	public String getDayPhone() {
		return getValueById("dayPhone");
	}

	public void enterDayPhoneExt(String ext) {
		typeById("dayPhoneExt", ext);
	}

	public String getDayPhoneExt() {
		return getValueById("dayPhoneExt");
	}

	public void enterEvePhone(String phone) {
		typeById("evePhone", phone);
	}

	public String getEvePhone() {
		return getValueById("evePhone");
	}

	public void enterMobileNo(String mobile) {
		typeById("cell", mobile);
	}

	public String getMobileNo() {
		return getValueById("cell");
	}

	public void enterEmergencyName(String name) {
		typeById("emergencyName", name);
	}

	public String getEmergencyName() {
		return getValueById("emergencyName");
	}

	public void enterEmergencyPhone(String phone) {
		typeById("emergencyTelephone", phone);
	}

	public String getEmergencyPhone() {
		return getValueById("emergencyTelephone");
	}

	public String selectStatus(String status) {
		return selectDropdownOption(new String[] { "status" }, status, true, "Status");
	}

	public String getSelectedStatus() {
		return getSelectedDropdownValue(new String[] { "status" }, "Status");
	}

	public String getPassword() {
		return getValueById("password");
	}

	public void enterDirectAddress(String addr) {
		enterFieldIfPresent(new String[] { "directAddress" }, addr, "Direct Address");
	}

	public String getDirectAddress() {
		return getValueById("directAddress");
	}

	public void enterDirectPassword(String pwd) {
		enterFieldIfPresent(new String[] { "directPassword" }, pwd, "Direct Password");
	}

	public String getDirectPassword() {
		return getValueById("directPassword");
	}

	public void enterDhaDetails(String dhaId, String issueDate, String expiryDate) {
		enterFieldIfPresent(new String[] { "dhaId" }, dhaId, "DHA ID");
		enterDateById("dhaIdIssue", issueDate);
		enterDateById("dhaIdExpiry", expiryDate);
	}

	public void enterHaadDetails(String haadId, String issueDate, String expiryDate) {
		enterFieldIfPresent(new String[] { "haadId" }, haadId, "HAAD ID");
		enterDateById("haadIdIssue", issueDate);
		enterDateById("haadIdExpiry", expiryDate);
	}

	public void enterMohDetails(String mohId, String issueDate, String expiryDate) {
		enterFieldIfPresent(new String[] { "mohId" }, mohId, "MOH ID");
		enterDateById("mohIdIssue", issueDate);
		enterDateById("mohIdExpiry", expiryDate);
	}

	public String selectCaseManagement(String option) {
		return selectDropdownOption(new String[] { "casetype" }, option, true, "Case Management");
	}

	public String getSelectedCaseManagement() {
		return getSelectedDropdownValue(new String[] { "casetype" }, "Case Management");
	}

	public void selectUserStatusRadio(String option) {
		selectRadioInFormItem("user status", option);
	}

	public String getSelectedUserStatusRadio() {
		return getSelectedRadioInFormItem("user status");
	}

	public void selectSelectByRadio(String option) {
		selectRadioInFormItem("select by", option);
	}

	public String getSelectedSelectByRadio() {
		return getSelectedRadioInFormItem("select by");
	}

	public void enterRemarks(String remarks) {
		By locator = By.id("remarks");
		if (isFieldPresent(locator)) {
			safeTypeLocator(locator, remarks);
		}
	}

	public String getRemarks() {
		return getValueById("remarks");
	}

	/** Generates fresh valid data covering ALL editable fields on the Modify Office Staff page. */
	public Map<String, String> generateFullModifyData() {
		Map<String, String> data = new LinkedHashMap<>();
		String first = generateUpdatedFirstName("ModAll");
		String last = generateUpdatedLastName();
		if (last.length() > 16) {
			last = last.substring(0, 16);
		}
		String zip = TestDataGenerator.postalCode();
		String email = ("m" + zip + "@test.com").toLowerCase();

		data.put("department", "Admin");
		data.put("title", "Senior Staff Coordinator");
		data.put("prefix", "Ms");
		data.put("firstName", first);
		data.put("middleName", "K");
		data.put("lastName", last);
		data.put("nationalId", TestDataGenerator.egyptNationalId());
		data.put("dob", "06/15/1990");
		data.put("sex", "Female");
		data.put("address1", "45 Nile Corniche Street");
		data.put("address2", "Floor 4 Suite 402");
		data.put("city", "Giza");
		data.put("governorate", "Cairo");
		data.put("zip", zip);
		data.put("dayPhone", "010" + zip + "34");
		data.put("dayPhoneExt", "4021");
		data.put("evePhone", "011" + zip + "56");
		data.put("cell", "012" + zip + "78");
		data.put("email", email);
		data.put("emergencyName", "Ahmed Hassan");
		data.put("emergencyTelephone", "015" + zip + "90");
		data.put("userType", "Type2");
		data.put("status", "Active");
		data.put("password", "ModPass@2026");
		data.put("directAddress", "direct." + zip + "@ehb.org");
		data.put("directPassword", "DirPass@2026");
		data.put("dhaId", "DHA" + zip);
		data.put("dhaIdIssue", "01/10/2024");
		data.put("dhaIdExpiry", "01/10/2028");
		data.put("haadId", "HAAD" + zip);
		data.put("haadIdIssue", "02/15/2024");
		data.put("haadIdExpiry", "02/15/2028");
		data.put("mohId", "MOH" + zip);
		data.put("mohIdIssue", "03/20/2024");
		data.put("mohIdExpiry", "03/20/2028");
		data.put("caseManagement", "No");
		data.put("userStatus", "Client");
		data.put("selectBy", "Practice");
		data.put("remarks", "Updated all editable staff fields via automated regression test.");
		return data;
	}

	/** Updates EVERY editable field across all sections on the Modify Office Staff page. */
	public void updateAllEditableFields(Map<String, String> data) {
		String loc = selectLocation("", true);
		if (!loc.isEmpty()) {
			data.put("location", loc);
		}
		String prov = selectProvider("", true);
		if (!prov.isEmpty()) {
			data.put("provider", prov);
		}
		String dept = selectDepartment(data.get("department"));
		if (!dept.isEmpty()) {
			data.put("department", dept);
		}
		enterTitle(data.get("title"));
		String prefix = selectPrefix(data.get("prefix"));
		if (!prefix.isEmpty()) {
			data.put("prefix", prefix);
		}
		enterFirstName(data.get("firstName"));
		enterMiddleName(data.get("middleName"));
		enterLastName(data.get("lastName"));
		enterNationalId(data.get("nationalId"));
		enterDateOfBirth(data.get("dob"));
		String sex = selectSex(data.get("sex"));
		if (!sex.isEmpty()) {
			data.put("sex", sex);
		}
		enterAddress1(data.get("address1"));
		enterAddress2(data.get("address2"));
		enterCity(data.get("city"));
		String gov = selectGovernorate(data.get("governorate"));
		if (!gov.isEmpty()) {
			data.put("governorate", gov);
		}
		enterPostalCode(data.get("zip"));
		enterDayPhone(data.get("dayPhone"));
		enterDayPhoneExt(data.get("dayPhoneExt"));
		enterEvePhone(data.get("evePhone"));
		enterMobileNo(data.get("cell"));
		enterEmail(data.get("email"));
		enterEmergencyName(data.get("emergencyName"));
		enterEmergencyPhone(data.get("emergencyTelephone"));
		String userType = selectUserType(data.get("userType"));
		if (!userType.isEmpty()) {
			data.put("userType", userType);
		}
		String status = selectStatus(data.get("status"));
		if (!status.isEmpty()) {
			data.put("status", status);
		}
		enterPassword(data.get("password"));
		enterDirectAddress(data.get("directAddress"));
		enterDirectPassword(data.get("directPassword"));
		enterDhaDetails(data.get("dhaId"), data.get("dhaIdIssue"), data.get("dhaIdExpiry"));
		enterHaadDetails(data.get("haadId"), data.get("haadIdIssue"), data.get("haadIdExpiry"));
		enterMohDetails(data.get("mohId"), data.get("mohIdIssue"), data.get("mohIdExpiry"));
		String caseMgmt = selectCaseManagement(data.get("caseManagement"));
		if (!caseMgmt.isEmpty()) {
			data.put("caseManagement", caseMgmt);
		}
		selectUserStatusRadio(data.get("userStatus"));
		selectSelectByRadio(data.get("selectBy"));
		enterRemarks(data.get("remarks"));
	}

	/** Verifies all modified fields persisted after re-opening Modify; returns any mismatches. */
	public List<String> verifyAllModifiedFieldsPersisted(Map<String, String> expected) {
		List<String> mismatches = new ArrayList<>();
		checkEquals(mismatches, "Location", expected.get("location"), getSelectedLocation(), true);
		checkEquals(mismatches, "Provider", expected.get("provider"), getSelectedProvider(), true);
		checkEquals(mismatches, "Department", expected.get("department"), getSelectedDepartment(), true);
		checkEquals(mismatches, "Title", expected.get("title"), getTitle(), false);
		checkEquals(mismatches, "Prefix", expected.get("prefix"), getSelectedPrefix(), true);
		checkEquals(mismatches, "First Name", expected.get("firstName"), getFirstName(), false);
		checkEquals(mismatches, "Middle Name", expected.get("middleName"), getMiddleName(), false);
		checkEquals(mismatches, "Last Name", expected.get("lastName"), getLastName(), false);
		checkDigitsEquals(mismatches, "National ID", expected.get("nationalId"), getNationalId());
		checkEquals(mismatches, "Date of Birth", expected.get("dob"), getDateOfBirth(), false);
		checkEquals(mismatches, "Sex", expected.get("sex"), getSelectedSex(), true);
		checkEquals(mismatches, "Address1", expected.get("address1"), getAddress1(), false);
		checkEquals(mismatches, "Address2", expected.get("address2"), getAddress2(), false);
		checkEquals(mismatches, "City", expected.get("city"), getCity(), false);
		checkEquals(mismatches, "Governorate", expected.get("governorate"), getSelectedGovernorate(), true);
		checkEquals(mismatches, "Postal Code", expected.get("zip"), getPostalCode(), false);
		checkDigitsEquals(mismatches, "Day Phone No", expected.get("dayPhone"), getDayPhone());
		checkEquals(mismatches, "Day Phone Ext", expected.get("dayPhoneExt"), getDayPhoneExt(), false);
		checkDigitsEquals(mismatches, "Eve Phone", expected.get("evePhone"), getEvePhone());
		checkDigitsEquals(mismatches, "Mobile No", expected.get("cell"), getMobileNo());
		checkEquals(mismatches, "Email Id", expected.get("email"), getEmail(), true);
		checkEquals(mismatches, "Emergency Cont. Person Name", expected.get("emergencyName"), getEmergencyName(), false);
		checkDigitsEquals(mismatches, "Emergency Phone No", expected.get("emergencyTelephone"), getEmergencyPhone());
		checkEquals(mismatches, "User Type", expected.get("userType"), getSelectedUserType(), true);
		checkEquals(mismatches, "Status", expected.get("status"), getSelectedStatus(), true);
		checkEquals(mismatches, "Password", expected.get("password"), getPassword(), false);
		checkEquals(mismatches, "Direct Address", expected.get("directAddress"), getDirectAddress(), false);
		checkEquals(mismatches, "Direct Password", expected.get("directPassword"), getDirectPassword(), false);
		checkEquals(mismatches, "DHA ID", expected.get("dhaId"), getValueById("dhaId"), false);
		checkEquals(mismatches, "DHA Issue Date", expected.get("dhaIdIssue"), getValueById("dhaIdIssue"), false);
		checkEquals(mismatches, "DHA Expiry Date", expected.get("dhaIdExpiry"), getValueById("dhaIdExpiry"), false);
		checkEquals(mismatches, "HAAD ID", expected.get("haadId"), getValueById("haadId"), false);
		checkEquals(mismatches, "HAAD Issue Date", expected.get("haadIdIssue"), getValueById("haadIdIssue"), false);
		checkEquals(mismatches, "HAAD Expiry Date", expected.get("haadIdExpiry"), getValueById("haadIdExpiry"), false);
		checkEquals(mismatches, "MOH ID", expected.get("mohId"), getValueById("mohId"), false);
		checkEquals(mismatches, "MOH Issue Date", expected.get("mohIdIssue"), getValueById("mohIdIssue"), false);
		checkEquals(mismatches, "MOH Expiry Date", expected.get("mohIdExpiry"), getValueById("mohIdExpiry"), false);
		checkEquals(mismatches, "Case Management", expected.get("caseManagement"), getSelectedCaseManagement(), true);
		checkEquals(mismatches, "User Status", expected.get("userStatus"), getSelectedUserStatusRadio(), true);
		checkEquals(mismatches, "Select By", expected.get("selectBy"), getSelectedSelectByRadio(), true);
		checkEquals(mismatches, "Remarks", expected.get("remarks"), getRemarks(), false);
		return mismatches;
	}

	private void checkEquals(List<String> mismatches, String field, String expected, String actual, boolean ignoreCase) {
		if (expected == null || expected.isEmpty()) {
			return;
		}
		boolean match = ignoreCase ? expected.equalsIgnoreCase(actual) : expected.equals(actual);
		if (!match) {
			mismatches.add(field + " [expected='" + expected + "', actual='" + actual + "']");
		}
	}

	private void checkDigitsEquals(List<String> mismatches, String field, String expected, String actual) {
		if (expected == null || expected.isEmpty()) {
			return;
		}
		String expDigits = digitsOnly(expected);
		String actDigits = digitsOnly(actual);
		if (!expDigits.equals(actDigits)) {
			mismatches.add(field + " [expectedDigits='" + expDigits + "', actual='" + actual + "']");
		}
	}

	/** Clears all mandatory editable text fields on Modify Office Staff page. */
	public void clearAllMandatoryEditableFields() {
		for (String id : new String[] { "firstName", "lastName", "address1", "city", "password" }) {
			clearInputById(id);
		}
	}

	/** Returns the inline Ant Design validation error displayed for a specific form label. */
	public String getFieldErrorByLabel(String fieldLabel) {
		String lower = fieldLabel.toLowerCase();
		By exactLocator = By.xpath(
				"//div[contains(@class,'ant-form-item')][.//label[translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz')='"
						+ lower
						+ "']]//div[contains(@class,'ant-form-item-explain-error')][normalize-space()!='']");
		By containsLocator = By.xpath(
				"//div[contains(@class,'ant-form-item')][.//label[contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'"
						+ lower
						+ "')]]//div[contains(@class,'ant-form-item-explain-error')][normalize-space()!='']");
		try {
			return explicitWaitDriver(3).until(d -> {
				for (WebElement e : d.findElements(exactLocator)) {
					String txt = e.getText().trim();
					if (!txt.isEmpty()) {
						return txt;
					}
				}
				for (WebElement e : d.findElements(containsLocator)) {
					String txt = e.getText().trim();
					if (!txt.isEmpty()) {
						return txt;
					}
				}
				return null;
			});
		} catch (Exception ignored) {
			return "";
		}
	}

	public boolean isFieldReadOnlyByLabel(String labelKeyword) {
		By locator = By.xpath(
				"//div[contains(@class,'ant-form-item')][.//label[contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'"
						+ labelKeyword.toLowerCase()
						+ "')]]//input");
		WebElement input = waitForVisibleLocator(locator);
		return "true".equalsIgnoreCase(getDomProperty(input, "readOnly"))
				|| "true".equalsIgnoreCase(getDomProperty(input, "disabled"));
	}

	public String attemptToEditReadOnlyUsername(String attemptedValue) {
		WebElement input = waitForVisibleLocator(By.id("userName"));
		scrollElementToCenter(input);
		try {
			input.click();
			input.sendKeys(Keys.chord(Keys.CONTROL, "a"), attemptedValue);
		} catch (Exception ignored) {
		}
		return getUsername();
	}

	public Map<String, String> captureEditableSnapshot() {
		Map<String, String> snap = new LinkedHashMap<>();
		snap.put("title", getTitle());
		snap.put("firstName", getFirstName());
		snap.put("lastName", getLastName());
		snap.put("address1", getAddress1());
		snap.put("remarks", getRemarks());
		return snap;
	}

	public void clickClear() {
		lastToast = "";
		LATEST_TOAST.set("");
		safeClickLocator(CLEAR_BTN);
		waitForAntSpinnersToDisappear();
	}
}
