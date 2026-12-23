package com.egypt.page;

import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.egypt.utills.BaseClass;
import com.egypt.utills.ConfigReader;

import net.datafaker.Faker;

/**
 * Page Object for Staff Access Management (Practice Details -> Staff Access Management),
 * Access Levels (/staff/access-roles/{id}/levels), Dashboard, Reports Menu, and Staff Session Security.
 * All selectors verified against live QA DOM; uses BaseClass Explicit & FluentWaits (zero Thread.sleep).
 */
public class StaffAccessManagementPage extends BaseClass {

	private static final Faker FAKER = new Faker(Locale.ENGLISH);

	// ---------- Sidebar & Navigation ----------
	private static final By PRACTICE_DETAILS_MENU = By.xpath(
			"//span[@class='sidebar-label' and normalize-space()='Practice Details']");
	private static final By SAM_SUBMENU = By.xpath(
			"//a[contains(@class,'submenu-item') and contains(@href,'/staff/access-roles/search') and contains(normalize-space(),'Staff Access Management')]");
	private static final By DASHBOARD_LINK = By.xpath(
			"//a[contains(@href,'om-dashboard')] | //span[@class='sidebar-label' and normalize-space()='Dashboard']/ancestor::a[1]");
	private static final By REPORTS_LINK = By.xpath(
			"//a[contains(@href,'/reports/menu')] | //span[@class='sidebar-label' and normalize-space()='Reports']/ancestor::a[1]");

	// ---------- Staff Access Management List Page ----------
	private static final By PAGE_TITLE = By.xpath(
			"//h2[contains(@class,'staff-modern-title') and contains(normalize-space(),'User Role & Access Management')]");
	private static final By SEARCH_INPUT = By.xpath(
			"//input[contains(@placeholder,'Search by ID') or contains(@placeholder,'role type')]");
	private static final By CREATE_NEW_ROLE_BTN = By.xpath(
			"//button[contains(normalize-space(),'Create New Role')]");
	private static final By ROLE_TABLE = By.cssSelector("table");
	private static final By TABLE_ROWS = By.xpath("//tr[contains(@class,'ant-table-row')]");
	private static final By EMPTY_STATE = By.xpath(
			"//*[contains(@class,'ant-empty-description') or normalize-space()='No data' or contains(normalize-space(),'Showing 0')]");

	// ---------- Create / Edit / Delete Role Modals ----------
	private static final By MODAL_CONTENT = By.cssSelector(".ant-modal-content");
	private static final By ROLE_TYPE_INPUT = By.id("roleType");
	private static final By ROLE_NAME_INPUT = By.id("roleName");
	private static final By MODAL_CREATE_BTN = By.xpath(
			"//div[contains(@class,'ant-modal-content')]//button[@type='submit' or normalize-space()='Create']");
	private static final By MODAL_UPDATE_BTN = By.xpath(
			"//div[contains(@class,'ant-modal-content')]//button[@type='submit' or normalize-space()='Update']");
	private static final By MODAL_CANCEL_BTN = By.xpath(
			"//div[contains(@class,'ant-modal-content')]//button[normalize-space()='Cancel']");
	private static final By MODAL_CLOSE_X = By.xpath(
			"//div[contains(@class,'ant-modal-content')]//button[contains(@class,'ant-modal-close')]");
	private static final By MODAL_FIELD_ERRORS = By.xpath(
			"//div[contains(@class,'ant-modal-content')]//div[contains(@class,'ant-form-item-explain-error')][normalize-space()!='']");
	private static final By CONFIRM_DELETE_BTN = By.xpath(
			"//div[contains(@class,'ant-modal-content') or contains(@class,'ant-popover-inner')]//button[contains(normalize-space(),'Yes, Delete') or normalize-space()='Delete' or normalize-space()='Yes' or normalize-space()='OK']");

	// ---------- Access Level Page (/staff/access-roles/{id}/levels) ----------
	private static final By ACCESS_LEVEL_TITLE = By.xpath(
			"//h3[contains(@class,'access-level-title') and contains(normalize-space(),'Managing Access for:')]");
	private static final By SAVE_ACCESS_BTN = By.xpath(
			"//button[normalize-space()='Save All Access Settings' or normalize-space()='Save']");
	private static final By CANCEL_ACCESS_BTN = By.xpath(
			"//main//button[normalize-space()='Cancel'] | //button[normalize-space()='Cancel']");

	// ---------- Toast / Notification ----------
	private static final By TOAST_NOTICE = By.xpath(
			"//div[contains(@class,'ant-message-notice') or contains(@class,'ant-notification-notice') or (@role='alert' and contains(@class,'ant-alert'))]");

	// ---------- Header Profile & Logout ----------
	private static final By HEADER_USER_NAME = By.xpath("//span[contains(@class,'user-name')]");
	private static final By HEADER_PROFILE_TRIGGER = By.xpath(
			"//span[contains(@class,'user-name')]/ancestor::*[contains(@class,'ant-dropdown-trigger') or self::button or self::div][1]");
	private static final By SIGN_OUT_ITEM = By.xpath(
			"//div[contains(@class,'ant-dropdown') and not(contains(@class,'ant-dropdown-hidden'))]//li[contains(@class,'ant-dropdown-menu-item')][contains(normalize-space(),'Sign Out') or contains(normalize-space(),'Logout')]");

	// ---------- Dashboard & Reports Menu ----------
	private static final By REPORTS_MENU_TITLE = By.xpath(
			"//h2[contains(@class,'reports-menu-title') and contains(normalize-space(),'Report Main Menu')]");
	private static final By REPORT_CATEGORY_HEADERS = By.xpath(
			"//div[contains(@class,'reports-menu-card')]//div[contains(@class,'ant-card-head-title')]");
	private static final By REPORT_MENU_LINKS = By.xpath("//a[contains(@class,'reports-menu-link')]");

	private final WebDriver pageDriver;
	private String lastToast = "";

	public StaffAccessManagementPage(WebDriver driver) {
		if (driver == null) {
			throw new IllegalArgumentException("WebDriver is NULL. Initialize driver before creating StaffAccessManagementPage.");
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

	// ---------------- Dynamic Faker Data ----------------

	/** Role Type has maxlength=10 in QA DOM; generates unique 8-char alphanumeric code. */
	public String generateUniqueRoleType() {
		return "RT" + FAKER.number().digits(6);
	}

	public String generateUniqueRoleName() {
		String word = FAKER.job().position().replaceAll("[^A-Za-z0-9 ]", "").trim();
		if (word.isEmpty() || word.length() > 18) {
			word = "StaffRole";
		}
		return "Auto " + word + " " + FAKER.number().digits(4);
	}

	// ---------------- Navigation ----------------

	public void loginAsAdmin() {
		browserLaunch();
		maximizeWindow();
		implicitlyWait(ConfigReader.getInt("wait.implicit"));
		enterApplnUrl(ConfigReader.get("app.url"));
		LoginPage loginPage = new LoginPage(pageDriver);
		try {
			loginPage.userNameAndPass(ConfigReader.get("staff.username"), ConfigReader.get("staff.password"));
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
		}
		loginPage.clickBtn();
		loginPage.suicessMessage(ConfigReader.get("staff.displayName"));
		waitForPageReady();
	}

	public void ensureAdminLoggedIn() {
		if (getDriver() == null) {
			loginAsAdmin();
			return;
		}
		if (getApplnUrl().contains("/login") || !isVisible(HEADER_USER_NAME)) {
			loginAsAdmin();
		}
	}

	public void navigateToStaffAccessManagement() {
		waitForPageReady();
		if (isOnRoleListPage()) {
			return;
		}
		if (!isVisible(SAM_SUBMENU)) {
			safeClickLocator(PRACTICE_DETAILS_MENU);
			try {
				explicitWaitDriver(5).until(ExpectedConditions.elementToBeClickable(SAM_SUBMENU));
			} catch (Exception e) {
				if (!isVisible(SAM_SUBMENU)) {
					jsClick(pageDriver.findElement(PRACTICE_DETAILS_MENU));
					explicitWaitDriver(5).until(ExpectedConditions.elementToBeClickable(SAM_SUBMENU));
				}
			}
		}
		safeClickLocator(SAM_SUBMENU);
		try {
			explicitWaitDriver(8).until(d -> isOnRoleListPage());
		} catch (Exception e) {
			if (isVisible(SAM_SUBMENU)) {
				jsClick(pageDriver.findElement(SAM_SUBMENU));
			}
		}
		waitForVisibleLocator(PAGE_TITLE);
		waitForAntSpinnersToDisappear();
	}

	public boolean isOnRoleListPage() {
		return isVisible(PAGE_TITLE) && isVisible(CREATE_NEW_ROLE_BTN);
	}

	public boolean isRoleListPageLoadedWithControls() {
		waitForVisibleLocator(PAGE_TITLE);
		return isVisible(PAGE_TITLE) && isVisible(CREATE_NEW_ROLE_BTN) && isVisible(ROLE_TABLE) && isVisible(SEARCH_INPUT);
	}

	// ---------------- Role Search & Table Queries ----------------

	public void searchRoles(String query) {
		WebElement input = waitForVisibleLocator(SEARCH_INPUT);
		safeTypeLocator(SEARCH_INPUT, query == null ? "" : query);
		waitForAntSpinnersToDisappear();
		// Wait briefly for client/server filter to settle
		try {
			explicitWaitDriver(3).until(d -> {
				String val = input.getDomProperty("value");
				return val != null && val.equals(query == null ? "" : query);
			});
		} catch (Exception ignored) {
		}
	}

	public void clearSearch() {
		searchRoles("");
	}

	public List<String> getVisibleRoleRowsText() {
		waitForAntSpinnersToDisappear();
		List<String> rows = new ArrayList<>();
		for (WebElement row : pageDriver.findElements(TABLE_ROWS)) {
			try {
				String txt = row.getText().replaceAll("\\s+", " ").trim();
				if (!txt.isEmpty()) {
					rows.add(txt);
				}
			} catch (StaleElementReferenceException ignored) {
			}
		}
		return rows;
	}

	public boolean isRolePresentInTable(String roleTypeOrName) {
		String needle = roleTypeOrName.toLowerCase(Locale.ROOT);
		for (String row : getVisibleRoleRowsText()) {
			if (row.toLowerCase(Locale.ROOT).contains(needle)) {
				return true;
			}
		}
		return false;
	}

	public String getRowTextForRole(String roleIdentifier) {
		searchRoles(roleIdentifier);
		String needle = roleIdentifier.toLowerCase(Locale.ROOT);
		for (String row : getVisibleRoleRowsText()) {
			if (row.toLowerCase(Locale.ROOT).contains(needle)) {
				return row;
			}
		}
		return "";
	}

	public boolean isEmptyStateDisplayed() {
		return getVisibleRoleRowsText().isEmpty() || isVisible(EMPTY_STATE);
	}

	// ---------------- Create / Edit / Delete Role Modals ----------------

	public void clickCreateNewRole() {
		safeClickLocator(CREATE_NEW_ROLE_BTN);
		waitForVisibleLocator(MODAL_CONTENT);
		waitForVisibleLocator(ROLE_TYPE_INPUT);
	}

	public void enterRoleTypeAndName(String roleType, String roleName) {
		waitForVisibleLocator(ROLE_TYPE_INPUT);
		safeTypeLocator(ROLE_TYPE_INPUT, roleType == null ? "" : roleType);
		safeTypeLocator(ROLE_NAME_INPUT, roleName == null ? "" : roleName);
	}

	public void clickModalCreate() {
		lastToast = "";
		safeClickLocator(MODAL_CREATE_BTN);
		captureToastShortly();
	}

	public void clickModalUpdate() {
		lastToast = "";
		safeClickLocator(MODAL_UPDATE_BTN);
		captureToastShortly();
	}

	public void closeModalIfOpen() {
		if (isVisible(MODAL_CANCEL_BTN)) {
			safeClickLocator(MODAL_CANCEL_BTN);
		} else if (isVisible(MODAL_CLOSE_X)) {
			safeClickLocator(MODAL_CLOSE_X);
		}
		try {
			explicitWaitDriver(4).until(ExpectedConditions.invisibilityOfElementLocated(MODAL_CONTENT));
		} catch (Exception ignored) {
		}
	}

	public boolean isModalOpen() {
		return isVisible(MODAL_CONTENT);
	}

	public List<String> getModalValidationErrors() {
		List<String> errs = new ArrayList<>();
		for (WebElement e : pageDriver.findElements(MODAL_FIELD_ERRORS)) {
			String txt = e.getText().trim();
			if (!txt.isEmpty()) {
				errs.add(txt);
			}
		}
		return errs;
	}

	public boolean isAnyAlertPresent() {
		try {
			Alert a = pageDriver.switchTo().alert();
			a.dismiss();
			return true;
		} catch (Exception e) {
			return false;
		}
	}

	public String captureToastShortly() {
		try {
			WebElement toast = explicitWaitDriver(5).until(d -> {
				List<WebElement> list = d.findElements(TOAST_NOTICE);
				for (WebElement el : list) {
					try {
						if (el.isDisplayed() && !el.getText().trim().isEmpty()) {
							return el;
						}
					} catch (StaleElementReferenceException ignored) {
					}
				}
				return null;
			});
			if (toast != null) {
				lastToast = toast.getText().trim();
			}
		} catch (Exception ignored) {
		}
		waitForAntSpinnersToDisappear();
		return lastToast;
	}

	public String getLastToast() {
		if (lastToast.isEmpty()) {
			captureToastShortly();
		}
		return lastToast;
	}

	public void createRole(String roleType, String roleName) {
		navigateToStaffAccessManagement();
		clickCreateNewRole();
		enterRoleTypeAndName(roleType, roleName);
		clickModalCreate();
		try {
			explicitWaitDriver(6).until(ExpectedConditions.invisibilityOfElementLocated(MODAL_CONTENT));
		} catch (Exception ignored) {
		}
		waitForAntSpinnersToDisappear();
	}

	public void ensureRoleExists(String roleType, String roleName) {
		navigateToStaffAccessManagement();
		searchRoles(roleType);
		boolean exists = isRolePresentInTable(roleType) && isRolePresentInTable(roleName);
		clearSearch();
		if (!exists) {
			createRole(roleType, roleName);
		}
	}

	private By rowActionBtn(String roleIdentifier, String actionText) {
		String lower = roleIdentifier.toLowerCase(Locale.ROOT);
		return By.xpath(
				"//tr[contains(@class,'ant-table-row')][contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'"
						+ lower + "')]//button[contains(normalize-space(),'" + actionText + "')]");
	}

	public void clickEditForRole(String roleIdentifier) {
		searchRoles(roleIdentifier);
		By btn = rowActionBtn(roleIdentifier, "Edit");
		waitForClickableLocator(btn);
		safeClickLocator(btn);
		waitForVisibleLocator(MODAL_CONTENT);
		waitForVisibleLocator(ROLE_TYPE_INPUT);
	}

	public void clickAccessLevelForRole(String roleIdentifier) {
		searchRoles(roleIdentifier);
		By btn = rowActionBtn(roleIdentifier, "Access Level");
		waitForClickableLocator(btn);
		safeClickLocator(btn);
		waitForVisibleLocator(ACCESS_LEVEL_TITLE);
		waitForAntSpinnersToDisappear();
	}

	public void clickDeleteAndConfirmForRole(String roleIdentifier) {
		lastToast = "";
		searchRoles(roleIdentifier);
		By btn = rowActionBtn(roleIdentifier, "Delete");
		waitForClickableLocator(btn);
		safeClickLocator(btn);
		waitForClickableLocator(CONFIRM_DELETE_BTN);
		safeClickLocator(CONFIRM_DELETE_BTN);
		captureToastShortly();
		try {
			explicitWaitDriver(5).until(ExpectedConditions.invisibilityOfElementLocated(CONFIRM_DELETE_BTN));
		} catch (Exception ignored) {
		}
		waitForAntSpinnersToDisappear();
	}

	// ---------------- Access Level Configuration (/staff/access-roles/{id}/levels) ----------------

	public boolean isAccessLevelPageDisplayed() {
		waitForVisibleLocator(ACCESS_LEVEL_TITLE);
		String body = pageDriver.findElement(By.tagName("body")).getText();
		return isVisible(ACCESS_LEVEL_TITLE)
				&& body.contains("Select States")
				&& body.contains("Select Locations")
				&& body.contains("Select Dashboards")
				&& body.contains("Select Reports");
	}

	private By cardRoot(String cardTitle) {
		return By.xpath("//div[contains(@class,'ant-card-head-title') and normalize-space()='" + cardTitle
				+ "']/ancestor::div[contains(concat(' ',normalize-space(@class),' '),' ant-card ')][1]");
	}

	private By reportGroupRoot(String categoryName) {
		return By.xpath("//div[contains(@class,'access-group-title')]//*[starts-with(normalize-space(),'"
				+ categoryName + "')]/ancestor::div[contains(concat(' ',normalize-space(@class),' '),' access-checkbox-group-wrapper ')][1]");
	}

	private void setCheckboxInContainer(By containerLoc, String labelText, boolean shouldCheck) {
		By cbLabelLoc = By.xpath(".//label[contains(@class,'ant-checkbox-wrapper')][normalize-space()='" + labelText + "']");
		for (int attempt = 0; attempt < 3; attempt++) {
			try {
				WebElement container = waitForVisibleLocator(containerLoc);
				WebElement label = explicitWaitDriver(10).until(d -> {
					WebElement c = d.findElement(containerLoc);
					List<WebElement> list = c.findElements(cbLabelLoc);
					return list.isEmpty() ? null : list.get(0);
				});
				WebElement input = label.findElement(By.xpath(".//input[@type='checkbox']"));
				if (input.isSelected() != shouldCheck) {
					scrollElementToCenter(label);
					jsClick(input);
					try {
						explicitWaitDriver(4).until(d -> {
							try {
								WebElement c2 = d.findElement(containerLoc);
								WebElement l2 = c2.findElement(cbLabelLoc);
								return l2.findElement(By.xpath(".//input[@type='checkbox']")).isSelected() == shouldCheck;
							} catch (StaleElementReferenceException se) {
								return false;
							}
						});
					} catch (Exception ignored) {
					}
				}
				return;
			} catch (StaleElementReferenceException ignored) {
			}
		}
	}

	public boolean isCheckboxSelectedInCard(String cardTitle, String labelText) {
		WebElement container = waitForVisibleLocator(cardRoot(cardTitle));
		List<WebElement> list = container.findElements(
				By.xpath(".//label[contains(@class,'ant-checkbox-wrapper')][normalize-space()='" + labelText + "']//input[@type='checkbox']"));
		return !list.isEmpty() && list.get(0).isSelected();
	}

	public boolean isReportCheckboxSelected(String categoryName, String labelText) {
		WebElement container = waitForVisibleLocator(reportGroupRoot(categoryName));
		List<WebElement> list = container.findElements(
				By.xpath(".//label[contains(@class,'ant-checkbox-wrapper')][normalize-space()='" + labelText + "']//input[@type='checkbox']"));
		return !list.isEmpty() && list.get(0).isSelected();
	}

	public void setStateChecked(String stateName, boolean checked) {
		setCheckboxInContainer(cardRoot("Select States"), stateName, checked);
		waitForAntSpinnersToDisappear();
		if (checked) {
			// Wait for Locations card to populate locations for the selected state
			try {
				explicitWaitDriver(8).until(d -> {
					WebElement locCard = d.findElement(cardRoot("Select Locations"));
					return locCard.findElements(By.cssSelector("label.ant-checkbox-wrapper")).size() > 1;
				});
			} catch (Exception ignored) {
			}
		}
	}

	public void setLocationChecked(String locationName, boolean checked) {
		setCheckboxInContainer(cardRoot("Select Locations"), locationName, checked);
	}

	public void setDashboardChecked(String dashboardName, boolean checked) {
		setCheckboxInContainer(cardRoot("Select Dashboards"), dashboardName, checked);
	}

	public void uncheckAllDashboards() {
		By cardLoc = cardRoot("Select Dashboards");
		for (int guard = 0; guard < 10; guard++) {
			try {
				WebElement card = waitForVisibleLocator(cardLoc);
				List<WebElement> checked = card.findElements(By.xpath(".//input[@type='checkbox']"));
				boolean clickedAny = false;
				for (WebElement input : checked) {
					if (input.isSelected()) {
						jsClick(input);
						clickedAny = true;
						break;
					}
				}
				if (!clickedAny) {
					return;
				}
			} catch (StaleElementReferenceException ignored) {
			}
		}
	}

	public void setReportCategoryAllChecked(String categoryName, boolean checked) {
		setCheckboxInContainer(reportGroupRoot(categoryName), "All", checked);
	}

	public void setReportItemChecked(String categoryName, String reportName, boolean checked) {
		setCheckboxInContainer(reportGroupRoot(categoryName), reportName, checked);
	}

	public void uncheckAllReports() {
		for (String cat : List.of("Account Receivable", "Code", "Practice Analysis", "Transaction")) {
			By groupLoc = reportGroupRoot(cat);
			for (int guard = 0; guard < 35; guard++) {
				try {
					List<WebElement> groups = pageDriver.findElements(groupLoc);
					if (groups.isEmpty()) {
						break;
					}
					boolean clickedAny = false;
					for (WebElement input : groups.get(0).findElements(By.xpath(".//input[@type='checkbox']"))) {
						if (input.isSelected()) {
							jsClick(input);
							clickedAny = true;
							break;
						}
					}
					if (!clickedAny) {
						break;
					}
				} catch (StaleElementReferenceException ignored) {
				}
			}
		}
	}

	public String getCardCountBadge(String cardTitle) {
		WebElement card = waitForVisibleLocator(cardRoot(cardTitle));
		List<WebElement> badges = card.findElements(By.cssSelector(".access-count-badge, .ant-badge-count"));
		return badges.isEmpty() ? "" : badges.get(0).getText().trim();
	}

	public String getReportCategoryCountBadge(String categoryName) {
		WebElement group = waitForVisibleLocator(reportGroupRoot(categoryName));
		List<WebElement> badges = group.findElements(By.cssSelector(".access-count-badge, .ant-badge-count"));
		return badges.isEmpty() ? "" : badges.get(0).getText().trim();
	}

	public void clickSaveAccessLevels() {
		lastToast = "";
		WebElement btn = waitForClickableLocator(SAVE_ACCESS_BTN);
		scrollElementToCenter(btn);
		safeClickLocator(SAVE_ACCESS_BTN);
		captureToastShortly();
		waitForAntSpinnersToDisappear();
	}

	public void clickCancelAccessLevels() {
		if (isVisible(CANCEL_ACCESS_BTN)) {
			safeClickLocator(CANCEL_ACCESS_BTN);
			waitForPageReady();
		}
	}

	// ---------------- Office Staff Integration ----------------

	private By officeStaffUserTypeBox() {
		return By.xpath(
				"//input[@id='userType']/ancestor::div[contains(@class,'ant-select-selector')]"
						+ " | //input[@id='roleId']/ancestor::div[contains(@class,'ant-select-selector')]"
						+ " | //div[contains(@class,'ant-form-item')][.//label[contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'user type')]]//div[contains(@class,'ant-select-selector')]");
	}

	public List<String> getOfficeStaffUserTypeOptions() {
		OfficeStaffPage staffPage = new OfficeStaffPage(pageDriver);
		staffPage.openCreatePage();
		By userTypeBox = officeStaffUserTypeBox();
		waitForVisibleLocator(userTypeBox);
		safeClickLocator(userTypeBox);
		By optionsLoc = By.xpath(
				"//div[contains(@class,'ant-select-dropdown') and not(contains(@class,'ant-select-dropdown-hidden'))]//div[contains(@class,'ant-select-item-option')]");
		explicitWaitDriver(8).until(d -> {
			List<WebElement> l = d.findElements(optionsLoc);
			return l.isEmpty() ? null : l;
		});
		List<String> texts = new ArrayList<>();
		JavascriptExecutor jsExec = (JavascriptExecutor) pageDriver;
		By holderLoc = By.xpath(
				"//div[contains(@class,'ant-select-dropdown') and not(contains(@class,'ant-select-dropdown-hidden'))]//div[contains(@class,'rc-virtual-list-holder')]");
		List<WebElement> holders = pageDriver.findElements(holderLoc);
		if (!holders.isEmpty()) {
			WebElement holder = holders.get(0);
			long scrollHeight = ((Number) jsExec.executeScript("return arguments[0].scrollHeight;", holder)).longValue();
			for (long pos = 0; pos <= scrollHeight + 200; pos += 180) {
				jsExec.executeScript("arguments[0].scrollTop = arguments[1];", holder, pos);
				for (WebElement opt : pageDriver.findElements(optionsLoc)) {
					try {
						String title = opt.getDomAttribute("title");
						String txt = (title != null && !title.trim().isEmpty()) ? title.trim() : opt.getText().trim();
						if (!txt.isEmpty() && !texts.contains(txt)) {
							texts.add(txt);
						}
					} catch (StaleElementReferenceException ignored) {
					}
				}
			}
		} else {
			for (WebElement opt : pageDriver.findElements(optionsLoc)) {
				String title = opt.getDomAttribute("title");
				String txt = (title != null && !title.trim().isEmpty()) ? title.trim() : opt.getText().trim();
				if (!txt.isEmpty() && !texts.contains(txt)) {
					texts.add(txt);
				}
			}
		}
		pageDriver.switchTo().activeElement().sendKeys(Keys.ESCAPE);
		return texts;
	}

	public String selectOfficeStaffUserType(String targetRoleName) {
		By userTypeBox = officeStaffUserTypeBox();
		waitForVisibleLocator(userTypeBox);
		safeClickLocator(userTypeBox);
		By optionsLoc = By.xpath(
				"//div[contains(@class,'ant-select-dropdown') and not(contains(@class,'ant-select-dropdown-hidden'))]//div[contains(@class,'ant-select-item-option')]");
		explicitWaitDriver(8).until(d -> {
			List<WebElement> l = d.findElements(optionsLoc);
			return l.isEmpty() ? null : l;
		});
		JavascriptExecutor jsExec = (JavascriptExecutor) pageDriver;
		By holderLoc = By.xpath(
				"//div[contains(@class,'ant-select-dropdown') and not(contains(@class,'ant-select-dropdown-hidden'))]//div[contains(@class,'rc-virtual-list-holder')]");
		List<WebElement> holders = pageDriver.findElements(holderLoc);
		String needle = targetRoleName == null ? "" : targetRoleName.toLowerCase(Locale.ROOT);
		if (!holders.isEmpty()) {
			WebElement holder = holders.get(0);
			long scrollHeight = ((Number) jsExec.executeScript("return arguments[0].scrollHeight;", holder)).longValue();
			for (long pos = 0; pos <= scrollHeight + 200; pos += 180) {
				jsExec.executeScript("arguments[0].scrollTop = arguments[1];", holder, pos);
				for (WebElement opt : pageDriver.findElements(optionsLoc)) {
					try {
						String title = opt.getDomAttribute("title");
						String txt = (title != null && !title.trim().isEmpty()) ? title.trim() : opt.getText().trim();
						if (!needle.isEmpty() && txt.toLowerCase(Locale.ROOT).contains(needle)) {
							jsClick(opt);
							waitForAntSpinnersToDisappear();
							return txt;
						}
					} catch (StaleElementReferenceException ignored) {
					}
				}
			}
		}
		pageDriver.switchTo().activeElement().sendKeys(Keys.ESCAPE);
		return "";
	}

	public Map<String, String> createActiveOfficeStaffWithRole(String roleName, String preferredLocation) {
		OfficeStaffPage staffPage = new OfficeStaffPage(pageDriver);
		Map<String, String> data = staffPage.generateFreshStaffData();
		data.put("userType", roleName);
		staffPage.openCreatePage();
		staffPage.selectLocation(preferredLocation == null ? "New Poly Clinic" : preferredLocation, true);
		staffPage.selectProvider("", true);
		staffPage.fillStaffDetails(data);
		staffPage.fillCredentials(data);
		String chosenRole = selectOfficeStaffUserType(roleName);
		if (chosenRole.isEmpty()) {
			chosenRole = staffPage.selectUserType(roleName);
		}
		data.put("selectedUserType", chosenRole);
		staffPage.clickSave();
		waitForAntSpinnersToDisappear();
		return data;
	}

	public void changeOfficeStaffRole(String usernameOrFirstName, String newRoleName) {
		OfficeStaffPage staffPage = new OfficeStaffPage(pageDriver);
		staffPage.openSearchPage();
		staffPage.searchStaff(usernameOrFirstName, "username");
		staffPage.clickModifyOnFirstRow();
		String chosen = selectOfficeStaffUserType(newRoleName);
		if (chosen.isEmpty()) {
			staffPage.selectUserType(newRoleName);
		}
		staffPage.clickSave();
		waitForAntSpinnersToDisappear();
	}

	public void deactivateOfficeStaff(String usernameOrFirstName) {
		OfficeStaffPage staffPage = new OfficeStaffPage(pageDriver);
		staffPage.openSearchPage();
		staffPage.searchStaff(usernameOrFirstName, "username");
		staffPage.clickStatusOnFirstRow();
		staffPage.confirmStatusChangeYes();
		waitForAntSpinnersToDisappear();
	}

	// ---------------- Logout & Login ----------------

	public void logout() {
		waitForVisibleLocator(HEADER_USER_NAME);
		safeClickLocator(HEADER_PROFILE_TRIGGER);
		waitForClickableLocator(SIGN_OUT_ITEM);
		safeClickLocator(SIGN_OUT_ITEM);
		explicitWaitDriver(15).until(d -> d.getCurrentUrl().contains("/login")
				|| !d.findElements(By.id("loginNm")).isEmpty());
		waitForPageReady();
	}

	public void loginWithCredentials(String portalTab, String username, String password) {
		if (!getApplnUrl().contains("/login") && isVisible(HEADER_USER_NAME)) {
			logout();
		} else if (!getApplnUrl().contains("/login")) {
			goToUrl(baseUrl());
		}
		LoginPage loginPage = new LoginPage(pageDriver);
		if (portalTab != null && portalTab.toLowerCase(Locale.ROOT).contains("patient")) {
			loginPage.selectPatientPortalTab();
		} else {
			loginPage.selectStaffTab();
		}
		try {
			loginPage.userNameAndPass(username, password);
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
		}
		loginPage.clickBtn();
		waitForAntSpinnersToDisappear();
	}

	public String waitForLoggedInHeaderUsername() {
		waitForAntSpinnersToDisappear();
		try {
			explicitWaitDriver(20).until(d -> !d.getCurrentUrl().toLowerCase(Locale.ROOT).contains("/login")
					&& isVisible(HEADER_USER_NAME));
		} catch (org.openqa.selenium.TimeoutException e) {
			if (getApplnUrl().toLowerCase(Locale.ROOT).contains("/login")) {
				throw new AssertionError("Staff login did not redirect away from /login. Alert: "
						+ getLoginErrorMessage() + " | URL: " + getApplnUrl());
			}
			throw e;
		}
		WebElement el = waitForVisibleLocator(HEADER_USER_NAME);
		return el.getText().trim();
	}

	public String getLoginErrorMessage() {
		LoginPage loginPage = new LoginPage(pageDriver);
		try {
			return loginPage.getErrorAlertMessage();
		} catch (Exception e) {
			return captureToastShortly();
		}
	}

	// ---------------- Dashboard & Reports Verification ----------------

	public void openDashboard() {
		waitForAntSpinnersToDisappear();
		if (getApplnUrl().toLowerCase(Locale.ROOT).contains("/login")) {
			throw new AssertionError("Cannot open Dashboard because user is still on /login. Alert: " + getLoginErrorMessage());
		}
		if (isVisible(DASHBOARD_LINK)) {
			safeClickLocator(DASHBOARD_LINK);
		} else {
			goToUrl(baseUrl() + "/om-dashboard");
		}
		explicitWaitDriver(15).until(d -> d.getCurrentUrl().contains("dashboard") || !d.findElements(By.tagName("main")).isEmpty());
		waitForAntSpinnersToDisappear();
	}

	public boolean isDashboardItemVisible(String dashboardName) {
		By loc = By.xpath("//main//*[normalize-space()='" + dashboardName
				+ "'] | //div[contains(@class,'ant-layout-content')]//*[normalize-space()='" + dashboardName + "']");
		for (WebElement el : pageDriver.findElements(loc)) {
			try {
				if (el.isDisplayed()) {
					return true;
				}
			} catch (StaleElementReferenceException ignored) {
			}
		}
		return false;
	}

	public void openReportsMenu() {
		waitForAntSpinnersToDisappear();
		if (getApplnUrl().toLowerCase(Locale.ROOT).contains("/login")) {
			throw new AssertionError("Cannot open Reports Menu because user is still on /login. Alert: " + getLoginErrorMessage());
		}
		if (isVisible(REPORTS_LINK)) {
			safeClickLocator(REPORTS_LINK);
		} else {
			goToUrl(baseUrl() + "/reports/menu");
		}
		explicitWaitDriver(15).until(d -> d.getCurrentUrl().contains("/reports/menu") || isVisible(REPORTS_MENU_TITLE));
		waitForVisibleLocator(REPORTS_MENU_TITLE);
		waitForAntSpinnersToDisappear();
	}

	public List<String> getVisibleReportCategories() {
		waitForAntSpinnersToDisappear();
		List<String> cats = new ArrayList<>();
		for (WebElement el : pageDriver.findElements(REPORT_CATEGORY_HEADERS)) {
			try {
				if (el.isDisplayed()) {
					String txt = el.getText().trim();
					if (!txt.isEmpty()) {
						cats.add(txt);
					}
				}
			} catch (StaleElementReferenceException ignored) {
			}
		}
		return cats;
	}

	public List<String> getVisibleReportLinks() {
		waitForAntSpinnersToDisappear();
		List<String> links = new ArrayList<>();
		for (WebElement el : pageDriver.findElements(REPORT_MENU_LINKS)) {
			try {
				if (el.isDisplayed()) {
					String txt = el.getText().trim();
					if (!txt.isEmpty()) {
						links.add(txt);
					}
				}
			} catch (StaleElementReferenceException ignored) {
			}
		}
		return links;
	}

	public List<String> getVisibleReportLinksUnderCategory(String categoryName) {
		By cardLinks = By.xpath("//div[contains(@class,'reports-menu-card')][.//div[contains(@class,'ant-card-head-title') and contains(normalize-space(),'"
				+ categoryName + "')]]//a[contains(@class,'reports-menu-link')]");
		List<String> links = new ArrayList<>();
		for (WebElement el : pageDriver.findElements(cardLinks)) {
			try {
				if (el.isDisplayed()) {
					links.add(el.getText().trim());
				}
			} catch (StaleElementReferenceException ignored) {
			}
		}
		return links;
	}

	public void clickReportLink(String reportName) {
		By linkLoc = By.xpath("//a[contains(@class,'reports-menu-link') and normalize-space()='" + reportName + "']");
		safeClickLocator(linkLoc);
		waitForPageReady();
		waitForAntSpinnersToDisappear();
	}

	public boolean isReportOpenedWithoutPermissionError() {
		String body = pageDriver.findElement(By.tagName("body")).getText().toLowerCase(Locale.ROOT);
		return !getApplnUrl().contains("/login")
				&& !body.contains("403")
				&& !body.contains("unauthorized")
				&& !body.contains("access denied")
				&& !body.contains("404 page not found");
	}

	// ---------------- Security / Direct URL / Multi-Session Helpers ----------------

	public void navigateToDirectRelativeUrl(String relativePath) {
		String clean = relativePath.startsWith("/") ? relativePath : "/" + relativePath;
		goToUrl(baseUrl() + clean);
		waitForPageReady();
		waitForAntSpinnersToDisappear();
	}

	public boolean isAccessBlockedOrRedirected(String blockedPathFragment) {
		String url = getApplnUrl().toLowerCase(Locale.ROOT);
		String body = pageDriver.findElement(By.tagName("body")).getText().toLowerCase(Locale.ROOT);
		boolean redirectedAway = !url.contains(blockedPathFragment.toLowerCase(Locale.ROOT)) || url.contains("/login");
		boolean showsError = body.contains("unauthorized") || body.contains("access denied")
				|| body.contains("forbidden") || body.contains("403") || body.contains("permission");
		return redirectedAway || showsError;
	}

	public List<String> getVisibleSidebarModuleLabels() {
		List<String> labels = new ArrayList<>();
		for (WebElement el : pageDriver.findElements(By.xpath("//aside//a | //aside//span[contains(@class,'sidebar-label')]"))) {
			try {
				if (el.isDisplayed()) {
					String t = el.getText().trim();
					if (!t.isEmpty() && !labels.contains(t)) {
						labels.add(t);
					}
				}
			} catch (StaleElementReferenceException ignored) {
			}
		}
		return labels;
	}

	/**
	 * Opens an independent second headless/visible browser (Session B) to perform an Admin action
	 * such as deactivating a Staff user while Session A remains open on the current thread.
	 */
	public void deactivateStaffInSecondBrowserSession(String staffUsername) {
		ChromeOptions options = new ChromeOptions();
		boolean headless = BaseClass.isHeadlessMode();
		if (headless) {
			options.addArguments(
					"--headless=new",
					"--window-size=1920,1080",
					"--window-position=0,0",
					"--force-device-scale-factor=1",
					"--no-sandbox",
					"--disable-dev-shm-usage",
					"--disable-gpu",
					"--disable-extensions",
					"--disable-notifications",
					"--disable-popup-blocking",
					"--remote-allow-origins=*");
		}
		WebDriver sessionB = new ChromeDriver(options);
		try {
			sessionB.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(Math.max(60, ConfigReader.getInt("wait.pageload"))));
			sessionB.manage().timeouts().scriptTimeout(Duration.ofSeconds(45));
			if (headless) {
				sessionB.manage().window().setSize(new Dimension(1920, 1080));
			} else {
				sessionB.manage().window().maximize();
			}
			WebDriverWait waitB = new WebDriverWait(sessionB, Duration.ofSeconds(ConfigReader.getInt("wait.explicit")));
			JavascriptExecutor jsB = (JavascriptExecutor) sessionB;

			sessionB.get(ConfigReader.get("app.url"));
			waitB.until(ExpectedConditions.visibilityOfElementLocated(By.id("loginNm")))
					.sendKeys(ConfigReader.get("staff.username"));
			sessionB.findElement(By.id("password")).sendKeys(ConfigReader.get("staff.password"));
			jsB.executeScript("arguments[0].click()", sessionB.findElement(By.xpath("//button[@type='submit']")));
			waitB.until(ExpectedConditions.visibilityOfElementLocated(
					By.xpath("//span[text()='" + ConfigReader.get("staff.displayName") + "']")));

			// Navigate via sidebar Practice Details -> Office Staff -> Back to Search -> Search & Deactivate
			jsB.executeScript("arguments[0].click()", waitB.until(ExpectedConditions.visibilityOfElementLocated(PRACTICE_DETAILS_MENU)));
			WebElement staffMenu = waitB.until(ExpectedConditions.visibilityOfElementLocated(
					By.xpath("//a[contains(@class,'submenu-item') and normalize-space()='Office Staff']")));
			jsB.executeScript("arguments[0].click()", staffMenu);

			List<WebElement> backBtns = waitB.until(d -> {
				List<WebElement> b = d.findElements(By.xpath("//button[contains(normalize-space(),'Back to Search')]"));
				List<WebElement> s = d.findElements(By.xpath("//button[normalize-space()='Search' or normalize-space()='Search Again']"));
				return (!b.isEmpty() || !s.isEmpty()) ? b : null;
			});
			if (backBtns != null && !backBtns.isEmpty()) {
				jsB.executeScript("arguments[0].click()", backBtns.get(0));
			}

			WebElement searchInp = waitB.until(ExpectedConditions.visibilityOfElementLocated(
					By.xpath("//input[@id='loginNm' or @id='userName' or contains(@placeholder,'User')] | (//main//input[@type='text'])[1]")));
			searchInp.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.DELETE, staffUsername);
			WebElement searchBtn = waitB.until(ExpectedConditions.elementToBeClickable(
					By.xpath("//button[@type='submit' and contains(normalize-space(),'Search')] | //button[normalize-space()='Search' or normalize-space()='Search Again']")));
			jsB.executeScript("arguments[0].click()", searchBtn);

			WebElement statusBtn = waitB.until(ExpectedConditions.elementToBeClickable(
					By.xpath("(//tr[contains(@class,'ant-table-row')]//button[contains(normalize-space(),'Status') or normalize-space()='Deactivate'])[1]")));
			jsB.executeScript("arguments[0].click()", statusBtn);

			WebElement yesBtn = waitB.until(ExpectedConditions.elementToBeClickable(
					By.xpath("//div[contains(@class,'ant-modal-content') or contains(@class,'ant-popover-inner')]//button[contains(normalize-space(),'Yes') or normalize-space()='OK' or normalize-space()='Confirm']")));
			jsB.executeScript("arguments[0].click()", yesBtn);
			waitB.until(ExpectedConditions.invisibilityOf(yesBtn));
		} finally {
			try {
				sessionB.quit();
			} catch (Exception ignored) {
			}
		}
	}
}
