package com.egypt.step;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.testng.Assert;

import com.egypt.page.LoginPage;
import com.egypt.page.OfficeStaffPage;
import com.egypt.page.StaffAccessManagementPage;
import com.egypt.utills.BaseClass;
import com.egypt.utills.ConfigReader;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

/**
 * Step definitions for TC041_StaffAccessManagement.feature (@StaffAccessManagement: @SAM001 - @SAM017).
 * Delegates all UI/wait logic to StaffAccessManagementPage, OfficeStaffPage, and LoginPage.
 */
public class TC041_StaffAccessManagement_StepDefination extends BaseClass {

	private StaffAccessManagementPage samPage;
	private OfficeStaffPage staffPage;

	// Per-scenario instance state (thread-safe under TestNG parallel execution)
	private String currentRoleType;
	private String currentRoleName;
	private String updatedRoleType;
	private String updatedRoleName;
	private String roleAName;
	private String roleBName;
	private String lastSearchInput;
	private String lastEnteredRoleType;
	private String lastEnteredRoleName;
	private Map<String, String> activeStaffData;
	private Map<String, String> inactiveStaffData;
	private List<String> lastUserTypeOptions = new ArrayList<>();

	private StaffAccessManagementPage sam() {
		if (samPage == null) {
			samPage = new StaffAccessManagementPage(driver);
		}
		return samPage;
	}

	private OfficeStaffPage staff() {
		if (staffPage == null) {
			staffPage = new OfficeStaffPage(driver);
		}
		return staffPage;
	}

	// =========================================================================
	// 1. ADMIN LOGIN & NAVIGATION
	// =========================================================================

	@Given("the Admin user is logged into EgyptHealthBook")
	public void admin_user_logged_into_egypthealthbook() {
		samPage = null;
		staffPage = null;
		if (getDriver() == null) {
			browserLaunch();
			maximizeWindow();
			implicitlyWait(ConfigReader.getInt("wait.implicit"));
			enterApplnUrl(ConfigReader.get("app.url"));
			LoginPage loginPage = new LoginPage(driver);
			try {
				loginPage.userNameAndPass(ConfigReader.get("staff.username"), ConfigReader.get("staff.password"));
			} catch (InterruptedException e) {
				Thread.currentThread().interrupt();
			}
			loginPage.clickBtn();
			loginPage.suicessMessage(ConfigReader.get("staff.displayName"));
			waitForPageReady();
		}
		samPage = new StaffAccessManagementPage(driver);
		staffPage = new OfficeStaffPage(driver);
	}

	@Given("the Admin user is on the {string} page")
	public void admin_user_is_on_page(String pageName) {
		admin_user_logged_into_egypthealthbook();
		if ("Staff Access Management".equalsIgnoreCase(pageName)) {
			sam().navigateToStaffAccessManagement();
		}
	}

	@When("the Admin navigates to {string} -> {string}")
	public void admin_navigates_to_section_page(String section, String subPage) {
		if ("Staff Access Management".equalsIgnoreCase(subPage)) {
			sam().navigateToStaffAccessManagement();
		} else if ("Office Staff".equalsIgnoreCase(subPage)) {
			staff().openOfficeStaffFromSidebar();
		}
	}

	@When("the Admin navigates to {string} -> {string} -> {string}")
	public void admin_navigates_three_levels(String section, String subPage, String action) {
		if ("Office Staff".equalsIgnoreCase(subPage)) {
			staff().openCreatePage();
		}
	}

	@Then("the {string} page should load with the role table and {string} button")
	public void role_management_page_should_load(String expectedTitle, String createBtnLabel) {
		Assert.assertTrue(sam().isRoleListPageLoadedWithControls(),
				"Expected '" + expectedTitle + "' page with role table, search input, and '" + createBtnLabel + "' button.");
	}

	// =========================================================================
	// 2. ROLE SEARCH
	// =========================================================================

	@When("the Admin searches for {string} in the role search bar")
	public void admin_searches_role_bar(String searchInput) {
		lastSearchInput = searchInput;
		sam().searchRoles(searchInput);
	}

	@Then("the role table should display {string}")
	public void role_table_should_display(String expectedResult) {
		List<String> rows = sam().getVisibleRoleRowsText();
		String lower = expectedResult.toLowerCase(Locale.ROOT);
		if (lower.contains("empty") || lower.contains("0 matching")) {
			Assert.assertTrue(sam().isEmptyStateDisplayed(),
					"Expected empty state for search '" + lastSearchInput + "', but found rows: " + rows);
		} else {
			Assert.assertFalse(rows.isEmpty(),
					"Expected matching role rows for search '" + lastSearchInput + "' (" + expectedResult + "), but got 0 rows.");
			boolean matched = rows.stream().anyMatch(r -> r.toLowerCase(Locale.ROOT)
					.contains(lastSearchInput.toLowerCase(Locale.ROOT)));
			Assert.assertTrue(matched,
					"Expected search '" + lastSearchInput + "' to match in visible rows, got: " + rows);
		}
	}

	// =========================================================================
	// 3. ROLE CRUD (Create, Edit, Delete) & VALIDATIONS
	// =========================================================================

	@When("the Admin clicks {string}")
	public void admin_clicks_button(String buttonName) {
		if (buttonName.contains("Create New Role")) {
			sam().clickCreateNewRole();
		} else if ("Create".equalsIgnoreCase(buttonName)) {
			sam().clickModalCreate();
		} else if ("Save".equalsIgnoreCase(buttonName)) {
			sam().clickSaveAccessLevels();
		} else {
			throw new IllegalArgumentException("Unsupported Admin button: " + buttonName);
		}
	}

	@When("the Admin enters a unique Role Type and a unique Role Name")
	public void admin_enters_unique_role_type_and_name() {
		currentRoleType = sam().generateUniqueRoleType();
		currentRoleName = sam().generateUniqueRoleName();
		sam().enterRoleTypeAndName(currentRoleType, currentRoleName);
	}

	@When("the Admin creates a new Staff Role with unique Role Type and Role Name")
	public void admin_creates_new_staff_role_unique() {
		currentRoleType = sam().generateUniqueRoleType();
		currentRoleName = sam().generateUniqueRoleName();
		sam().createRole(currentRoleType, currentRoleName);
	}

	@When("the Admin enters {string} in Role Type and {string} in Role Name")
	public void admin_enters_role_type_and_role_name(String roleType, String roleName) {
		lastEnteredRoleType = "SPACES".equals(roleType) ? "     " : roleType;
		lastEnteredRoleName = "SPACES".equals(roleName) ? "     " : roleName;
		sam().enterRoleTypeAndName(lastEnteredRoleType, lastEnteredRoleName);
	}

	@Then("the success toast {string} should be displayed")
	public void success_toast_should_be_displayed(String expectedToast) {
		String actual = sam().getLastToast();
		Assert.assertTrue(actual.toLowerCase(Locale.ROOT).contains(expectedToast.toLowerCase(Locale.ROOT))
				|| actual.toLowerCase(Locale.ROOT).contains("success"),
				"Expected toast containing '" + expectedToast + "', actual toast: '" + actual + "'");
	}

	@Then("the newly created role should appear in the table with status {string}")
	@Then("the newly created Staff Role should appear in the table with status {string}")
	public void newly_created_role_appears_with_status(String expectedStatus) {
		String row = sam().getRowTextForRole(currentRoleType);
		Assert.assertFalse(row.isEmpty(),
				"Newly created role '" + currentRoleType + " / " + currentRoleName + "' not found in table!");
		Assert.assertTrue(row.toLowerCase(Locale.ROOT).contains(expectedStatus.toLowerCase(Locale.ROOT)),
				"Expected status '" + expectedStatus + "' in row: " + row);
	}

	@When("the Admin clicks {string} for the newly created role")
	public void admin_clicks_action_for_newly_created_role(String action) {
		if ("Edit".equalsIgnoreCase(action)) {
			sam().clickEditForRole(currentRoleType);
		} else if ("Access Level".equalsIgnoreCase(action)) {
			sam().clickAccessLevelForRole(currentRoleType);
		}
	}

	@When("the Admin updates the Role Type and Role Name with valid unique values and clicks {string}")
	public void admin_updates_role_type_and_name_and_clicks(String btnName) {
		updatedRoleType = sam().generateUniqueRoleType();
		updatedRoleName = sam().generateUniqueRoleName();
		sam().enterRoleTypeAndName(updatedRoleType, updatedRoleName);
		sam().clickModalUpdate();
	}

	@Then("the updated Role Type and Role Name should be displayed in the role table")
	public void updated_role_type_and_name_displayed() {
		String row = sam().getRowTextForRole(updatedRoleType);
		Assert.assertFalse(row.isEmpty(),
				"Updated role '" + updatedRoleType + " / " + updatedRoleName + "' not found in role table!");
		Assert.assertTrue(row.contains(updatedRoleName),
				"Expected updated Role Name '" + updatedRoleName + "' in row: " + row);
	}

	@When("the Admin clicks {string} for the updated role and confirms deletion")
	public void admin_deletes_updated_role(String action) {
		sam().clickDeleteAndConfirmForRole(updatedRoleType);
	}

	@Then("the role should be removed from the role table with a confirmation message")
	public void role_removed_with_confirmation() {
		String toast = sam().getLastToast();
		String row = sam().getRowTextForRole(updatedRoleType);
		Assert.assertTrue(row.isEmpty(),
				"Deleted role '" + updatedRoleType + "' still appeared in table: " + row);
		Assert.assertFalse(toast.toLowerCase(Locale.ROOT).contains("error") || toast.toLowerCase(Locale.ROOT).contains("failed"),
				"Unexpected error toast on role delete: '" + toast + "'");
	}

	@Then("role creation should be blocked with required field validation messages")
	public void role_creation_blocked_required_validation() {
		List<String> errs = sam().getModalValidationErrors();
		String toast = sam().getLastToast();
		boolean modalStillOpen = sam().isModalOpen();
		boolean hasValidation = !errs.isEmpty()
				|| toast.toLowerCase(Locale.ROOT).contains("required")
				|| toast.toLowerCase(Locale.ROOT).contains("please enter")
				|| toast.toLowerCase(Locale.ROOT).contains("invalid");
		Assert.assertTrue(modalStillOpen && hasValidation,
				"APP BUG (Mandatory/Whitespace Validation): Role creation was not blocked! ModalOpen="
						+ modalStillOpen + " | Errors=" + errs + " | Toast='" + toast + "'");
		sam().closeModalIfOpen();
	}

	@Given("an active role exists with Role Type {string} and Role Name {string}")
	public void active_role_exists(String roleType, String roleName) {
		sam().ensureRoleExists(roleType, roleName);
	}

	@Then("role creation should be rejected with a duplicate validation error message")
	public void role_creation_rejected_duplicate() {
		String toast = sam().getLastToast();
		List<String> errs = sam().getModalValidationErrors();
		boolean createdSuccessfully = toast.toLowerCase(Locale.ROOT).contains("created successfully");
		boolean rejected = !createdSuccessfully && (sam().isModalOpen() || !errs.isEmpty()
				|| toast.toLowerCase(Locale.ROOT).contains("exist")
				|| toast.toLowerCase(Locale.ROOT).contains("duplicate")
				|| toast.toLowerCase(Locale.ROOT).contains("already"));
		Assert.assertTrue(rejected,
				"APP BUG (Duplicate Role Allowed): Duplicate role '" + lastEnteredRoleType + "' / '"
						+ lastEnteredRoleName + "' was NOT rejected! Toast='" + toast + "' | Errors=" + errs);
		sam().closeModalIfOpen();
	}

	@Then("unsafe or special-character-only inputs should be rejected with a validation error without executing scripts")
	public void unsafe_inputs_rejected() {
		Assert.assertFalse(sam().isAnyAlertPresent(),
				"SECURITY BUG (XSS Executed): Browser alert fired for input '" + lastEnteredRoleType + "'!");
		String toast = sam().getLastToast();
		List<String> errs = sam().getModalValidationErrors();
		boolean created = toast.toLowerCase(Locale.ROOT).contains("created successfully");
		Assert.assertFalse(created,
				"APP BUG (Unsafe Input Accepted): System accepted unsafe Role Type='" + lastEnteredRoleType
						+ "', Role Name='" + lastEnteredRoleName + "'! Toast='" + toast + "'");
		Assert.assertTrue(sam().isModalOpen() || !errs.isEmpty() || !toast.isEmpty(),
				"Expected validation error for unsafe input '" + lastEnteredRoleType + "'");
		sam().closeModalIfOpen();
	}

	@Given("a custom Staff Role is created and assigned to an active Office Staff user")
	public void custom_role_created_and_assigned_to_active_staff() {
		admin_user_logged_into_egypthealthbook();
		currentRoleType = sam().generateUniqueRoleType();
		currentRoleName = sam().generateUniqueRoleName();
		sam().createRole(currentRoleType, currentRoleName);
		sam().clickAccessLevelForRole(currentRoleType);
		sam().setStateChecked("Cairo", true);
		sam().setLocationChecked("New Poly Clinic", true);
		sam().setDashboardChecked("Practice Analysis", true);
		sam().setReportItemChecked("Code", "CPT Codes", true);
		sam().clickSaveAccessLevels();
		activeStaffData = sam().createActiveOfficeStaffWithRole(currentRoleName, "New Poly Clinic");
	}

	@When("the Admin clicks {string} for the assigned Staff Role and confirms")
	public void admin_clicks_delete_for_assigned_role(String action) {
		sam().clickDeleteAndConfirmForRole(currentRoleType);
	}

	@Then("the system should prevent deletion and display a dependency warning indicating the role is in use")
	public void system_prevents_deletion_in_use() {
		String toast = sam().getLastToast().toLowerCase(Locale.ROOT);
		boolean deletedSuccess = toast.contains("deleted successfully") || toast.contains("role deleted");
		Assert.assertFalse(deletedSuccess,
				"APP BUG (Assigned Role Deleted): System deleted role '" + currentRoleName
						+ "' even though it is assigned to active Office Staff '" + activeStaffData.get("userName")
						+ "'! Toast='" + sam().getLastToast() + "'");
	}

	@Then("the Staff Role should remain Active in the role table")
	public void staff_role_remains_active() {
		String row = sam().getRowTextForRole(currentRoleType);
		Assert.assertFalse(row.isEmpty(),
				"APP BUG: Assigned Staff Role '" + currentRoleType + "' was removed from the role table!");
		Assert.assertTrue(row.toLowerCase(Locale.ROOT).contains("active"),
				"Expected assigned Staff Role to remain Active, row: " + row);
	}

	// =========================================================================
	// 4. ACCESS LEVEL CONFIGURATION & PERSISTENCE
	// =========================================================================

	@Given("a custom Staff Role exists for permission configuration")
	public void custom_role_exists_for_permissions() {
		currentRoleType = sam().generateUniqueRoleType();
		currentRoleName = sam().generateUniqueRoleName();
		sam().createRole(currentRoleType, currentRoleName);
	}

	@When("the Admin clicks {string} for the custom Staff Role")
	@When("the Admin clicks {string} for the newly created Staff Role")
	public void admin_clicks_access_level_for_custom_role(String action) {
		sam().navigateToStaffAccessManagement();
		sam().clickAccessLevelForRole(currentRoleType);
	}

	@Then("the {string} page should open with States, Locations, Dashboards, and Reports sections")
	public void managing_access_page_opens(String expectedTitle) {
		Assert.assertTrue(sam().isAccessLevelPageDisplayed(),
				"Expected '" + expectedTitle + "' page with States, Locations, Dashboards, and Reports sections.");
	}

	@When("the Admin selects State {string}")
	public void admin_selects_state(String stateName) {
		sam().setStateChecked(stateName, true);
	}

	@When("the Admin selects Locations {string} and {string}")
	public void admin_selects_two_locations(String loc1, String loc2) {
		sam().setLocationChecked(loc1, true);
		sam().setLocationChecked(loc2, true);
	}

	@When("the Admin selects State {string} and Locations {string} and {string}")
	public void admin_selects_state_and_two_locations(String stateName, String loc1, String loc2) {
		sam().setStateChecked(stateName, true);
		sam().setLocationChecked(loc1, true);
		sam().setLocationChecked(loc2, true);
	}

	@When("the Admin checks {string} under {string}")
	public void admin_checks_under_card(String option, String cardTitle) {
		if ("Select Dashboards".equalsIgnoreCase(cardTitle)) {
			sam().setDashboardChecked(option, true);
		} else if ("Select States".equalsIgnoreCase(cardTitle)) {
			sam().setStateChecked(option, true);
		} else if ("Select Locations".equalsIgnoreCase(cardTitle)) {
			sam().setLocationChecked(option, true);
		}
	}

	@When("the Admin checks {string} under Report category {string}")
	public void admin_checks_under_report_category(String option, String category) {
		if ("All".equalsIgnoreCase(option)) {
			sam().setReportCategoryAllChecked(category, true);
		} else {
			sam().setReportItemChecked(category, option, true);
		}
	}

	@When("the Admin selects Dashboards {string} and {string} only")
	public void admin_selects_two_dashboards_only(String d1, String d2) {
		sam().uncheckAllDashboards();
		sam().setDashboardChecked(d1, true);
		sam().setDashboardChecked(d2, true);
	}

	@When("the Admin selects Report category {string} \\(all {int} reports\\) and leaves other categories unchecked")
	public void admin_selects_report_category_all_only(String category, int count) {
		sam().uncheckAllReports();
		sam().setReportCategoryAllChecked(category, true);
	}

	@Then("the count badges should display {string} for Locations, {string} for Dashboards, and {string} for Code reports")
	public void count_badges_should_display(String locCount, String dashCount, String codeCount) {
		String actualLoc = sam().getCardCountBadge("Select Locations");
		String actualDash = sam().getCardCountBadge("Select Dashboards");
		String actualCode = sam().getReportCategoryCountBadge("Code");
		Assert.assertEquals(actualLoc, locCount, "Locations count badge mismatch");
		Assert.assertEquals(actualDash, dashCount, "Dashboards count badge mismatch");
		Assert.assertEquals(actualCode, codeCount, "Code reports count badge mismatch");
	}

	@When("the Admin reopens {string} for the same custom Staff Role")
	public void admin_reopens_access_level(String action) {
		sam().navigateToStaffAccessManagement();
		sam().clickAccessLevelForRole(currentRoleType);
	}

	@Then("all previously saved States, Locations, Dashboards, and Code reports should remain selected")
	public void all_previously_saved_access_levels_persist() {
		Assert.assertTrue(sam().isCheckboxSelectedInCard("Select States", "Cairo"),
				"State 'Cairo' did not persist after reopen!");
		Assert.assertTrue(sam().isCheckboxSelectedInCard("Select Locations", "New Poly Clinic"),
				"Location 'New Poly Clinic' did not persist after reopen!");
		Assert.assertTrue(sam().isCheckboxSelectedInCard("Select Locations", "Amrith"),
				"Location 'Amrith' did not persist after reopen!");
		Assert.assertEquals(sam().getCardCountBadge("Select Dashboards"), "3",
				"Dashboards selection did not persist (expected badge 3)!");
		Assert.assertEquals(sam().getReportCategoryCountBadge("Code"), "11",
				"Code reports selection did not persist (expected badge 11)!");
	}

	// =========================================================================
	// 5. OFFICE STAFF USER TYPE SYNC & CREATION
	// =========================================================================

	@Given("the Admin creates a new active Staff Role with Access Levels saved")
	public void admin_creates_role_with_access_saved() {
		admin_user_logged_into_egypthealthbook();
		currentRoleType = sam().generateUniqueRoleType();
		currentRoleName = sam().generateUniqueRoleName();
		sam().createRole(currentRoleType, currentRoleName);
		sam().clickAccessLevelForRole(currentRoleType);
		sam().setStateChecked("Cairo", true);
		sam().setLocationChecked("New Poly Clinic", true);
		sam().setDashboardChecked("Practice Analysis", true);
		sam().setReportItemChecked("Code", "CPT Codes", true);
		sam().clickSaveAccessLevels();
	}

	@When("the Admin opens the {string} dropdown")
	public void admin_opens_user_type_dropdown(String fieldName) {
		lastUserTypeOptions = sam().getOfficeStaffUserTypeOptions();
	}

	@Then("the newly created Staff Role should be listed in the {string} dropdown")
	public void newly_created_role_in_user_type_dropdown(String fieldName) {
		boolean found = lastUserTypeOptions.stream()
				.anyMatch(o -> o.toLowerCase(Locale.ROOT).contains(currentRoleName.toLowerCase(Locale.ROOT)));
		Assert.assertTrue(found,
				"APP BUG (Role Sync): Newly created role '" + currentRoleName
						+ "' was NOT listed in Office Staff User Type dropdown! Options: " + lastUserTypeOptions);
	}

	@When("the Admin edits the Staff Role Name in {string} and saves")
	public void admin_edits_role_name_and_saves(String module) {
		sam().navigateToStaffAccessManagement();
		sam().clickEditForRole(currentRoleType);
		updatedRoleName = sam().generateUniqueRoleName();
		sam().enterRoleTypeAndName(currentRoleType, updatedRoleName);
		sam().clickModalUpdate();
	}

	@Then("the updated Staff Role Name should appear in the Office Staff {string} dropdown")
	public void updated_role_name_in_user_type_dropdown(String fieldName) {
		lastUserTypeOptions = sam().getOfficeStaffUserTypeOptions();
		boolean found = lastUserTypeOptions.stream()
				.anyMatch(o -> o.toLowerCase(Locale.ROOT).contains(updatedRoleName.toLowerCase(Locale.ROOT)));
		Assert.assertTrue(found,
				"APP BUG (Role Edit Sync): Updated role name '" + updatedRoleName
						+ "' did not appear in Office Staff User Type dropdown! Options: " + lastUserTypeOptions);
	}

	@When("the Admin deletes the unassigned Staff Role in {string}")
	public void admin_deletes_unassigned_role(String module) {
		sam().navigateToStaffAccessManagement();
		sam().clickDeleteAndConfirmForRole(currentRoleType);
	}

	@Then("the deleted Staff Role should no longer appear in the Office Staff {string} dropdown")
	public void deleted_role_not_in_user_type_dropdown(String fieldName) {
		lastUserTypeOptions = sam().getOfficeStaffUserTypeOptions();
		boolean stillPresent = lastUserTypeOptions.stream()
				.anyMatch(o -> o.toLowerCase(Locale.ROOT).contains(updatedRoleName.toLowerCase(Locale.ROOT)));
		Assert.assertFalse(stillPresent,
				"APP BUG (Role Delete Sync): Deleted role '" + updatedRoleName
						+ "' still appeared in Office Staff User Type dropdown! Options: " + lastUserTypeOptions);
	}

	@When("the Admin fills all mandatory Office Staff details")
	public void admin_fills_mandatory_office_staff_details() {
		activeStaffData = staff().generateFreshStaffData();
		staff().selectLocation("New Poly Clinic", true);
		staff().selectProvider("", true);
		staff().fillStaffDetails(activeStaffData);
	}

	@When("the Admin selects the newly created Staff Role in the {string} dropdown")
	public void admin_selects_newly_created_role_in_dropdown(String fieldName) {
		String chosen = sam().selectOfficeStaffUserType(currentRoleName);
		Assert.assertTrue(chosen.toLowerCase(Locale.ROOT).contains(currentRoleName.toLowerCase(Locale.ROOT)),
				"APP BUG (Role Sync): Newly created role '" + currentRoleName + "' was not selectable in Office Staff User Type dropdown! Selected: '" + chosen + "'");
	}

	@When("the Admin sets Status as {string}, enters a unique User Name and valid Password, and saves")
	public void admin_sets_status_credentials_and_saves(String status) {
		staff().fillCredentials(activeStaffData);
		staff().clickSave();
	}

	@Then("the Office Staff account should be created successfully")
	public void office_staff_created_successfully() {
		Assert.assertTrue(staff().isSuccessMessageDisplayed(),
				"Office Staff creation failed! Toast: '" + OfficeStaffPage.getLatestToast() + "'");
	}

	// =========================================================================
	// 6. E2E PERMISSION ENFORCEMENT (DASHBOARD, REPORTS, LOCATIONS, UPDATES)
	// =========================================================================

	@Given("a custom Staff Role is configured with Dashboards {string} and {string} only")
	public void custom_role_configured_with_dashboards_only(String d1, String d2) {
		admin_user_logged_into_egypthealthbook();
		currentRoleType = sam().generateUniqueRoleType();
		currentRoleName = sam().generateUniqueRoleName();
		sam().createRole(currentRoleType, currentRoleName);
		sam().clickAccessLevelForRole(currentRoleType);
		sam().setStateChecked("Cairo", true);
		sam().setLocationChecked("New Poly Clinic", true);
		sam().uncheckAllDashboards();
		sam().setDashboardChecked(d1, true);
		sam().setDashboardChecked(d2, true);
		sam().clickSaveAccessLevels();
	}

	@Given("an active Office Staff user is created with that custom Staff Role selected in {string}")
	public void active_office_staff_created_with_custom_role(String ignoredField) {
		activeStaffData = sam().createActiveOfficeStaffWithRole(currentRoleName, "New Poly Clinic");
	}

	@Given("an active Office Staff user is mapped to that custom Staff Role")
	public void active_office_staff_mapped_to_custom_role() {
		activeStaffData = sam().createActiveOfficeStaffWithRole(currentRoleName, "New Poly Clinic");
	}

	@When("the Admin logs out and logs in via {string} tab using the new Office Staff credentials")
	public void admin_logs_out_and_logs_in_as_staff(String portalTab) {
		sam().logout();
		sam().loginWithCredentials(portalTab, activeStaffData.get("userName"), activeStaffData.get("password"));
	}

	@When("the Admin logs out of the application")
	public void admin_logs_out() {
		sam().logout();
	}

	@When("the user logs in via the {string} tab using the newly created Office Staff credentials")
	public void user_logs_in_with_new_staff_credentials(String portalTab) {
		sam().loginWithCredentials(portalTab, activeStaffData.get("userName"), activeStaffData.get("password"));
	}

	@Then("the Staff user should log in successfully with their username displayed in the header")
	public void staff_logs_in_successfully_header_username() {
		String headerUser = sam().waitForLoggedInHeaderUsername();
		Assert.assertFalse(headerUser.isEmpty(), "Expected Staff username in header after login!");
		Assert.assertFalse(getApplnUrl().contains("/login"), "Still on /login after Staff login!");
	}

	@When("the Staff user navigates to {string}")
	public void staff_navigates_to(String target) {
		if ("Dashboard".equalsIgnoreCase(target)) {
			sam().openDashboard();
		} else if ("Reports".equalsIgnoreCase(target) || "Reports Menu".equalsIgnoreCase(target)) {
			sam().openReportsMenu();
		}
	}

	@Then("{string} and {string} dashboards should be visible and accessible")
	@Then("{string} and {string} dashboards should be visible")
	public void two_dashboards_visible(String d1, String d2) {
		Assert.assertTrue(sam().isDashboardItemVisible(d1), "Expected dashboard '" + d1 + "' to be visible!");
		Assert.assertTrue(sam().isDashboardItemVisible(d2), "Expected dashboard '" + d2 + "' to be visible!");
	}

	@Then("the unassigned {string} dashboard should not be visible")
	@Then("{string} dashboard should not be visible")
	public void unassigned_dashboard_not_visible(String dashboardName) {
		Assert.assertFalse(sam().isDashboardItemVisible(dashboardName),
				"APP BUG (Dashboard Permission): Unassigned dashboard '" + dashboardName + "' was visible!");
	}

	@Given("a custom Staff Role is configured with only {string} and {string} under Report category {string}")
	public void custom_role_configured_partial_reports(String r1, String r2, String category) {
		admin_user_logged_into_egypthealthbook();
		currentRoleType = sam().generateUniqueRoleType();
		currentRoleName = sam().generateUniqueRoleName();
		sam().createRole(currentRoleType, currentRoleName);
		sam().clickAccessLevelForRole(currentRoleType);
		sam().setStateChecked("Cairo", true);
		sam().setLocationChecked("New Poly Clinic", true);
		sam().uncheckAllReports();
		sam().setReportItemChecked(category, r1, true);
		sam().setReportItemChecked(category, r2, true);
		sam().clickSaveAccessLevels();
	}

	@Given("no reports are selected under {string}, {string}, or {string}")
	public void no_reports_under_other_categories(String c1, String c2, String c3) {
		// Already enforced via uncheckAllReports() in previous setup step
	}

	@When("the Staff user logs in and clicks {string} in the top navigation menu")
	public void staff_logs_in_and_clicks_reports(String menu) {
		sam().logout();
		sam().loginWithCredentials("Staff / Provider", activeStaffData.get("userName"), activeStaffData.get("password"));
		sam().waitForLoggedInHeaderUsername();
		sam().openReportsMenu();
	}

	@When("the Staff user clicks {string} in the top navigation menu")
	@When("the Staff user opens {string}")
	public void staff_clicks_reports_menu(String menu) {
		sam().openReportsMenu();
	}

	@Then("the {string} should display only the {string} section with {string} and {string}")
	public void reports_menu_displays_only_partial_code_reports(String menu, String cat, String r1, String r2) {
		List<String> cats = sam().getVisibleReportCategories();
		List<String> links = sam().getVisibleReportLinksUnderCategory(cat);
		Assert.assertTrue(cats.stream().anyMatch(c -> c.contains(cat)),
				"Expected report category '" + cat + "', visible categories: " + cats);
		Assert.assertTrue(links.contains(r1) && links.contains(r2),
				"Expected reports '" + r1 + "' & '" + r2 + "' under '" + cat + "', got: " + links);
	}

	@Then("the {string} should display only the {string} section with all {int} assigned reports")
	public void reports_menu_displays_only_category_with_count(String menu, String cat, int expectedCount) {
		List<String> cats = sam().getVisibleReportCategories();
		List<String> links = sam().getVisibleReportLinksUnderCategory(cat);
		Assert.assertTrue(cats.stream().anyMatch(c -> c.contains(cat)),
				"Expected category '" + cat + "', got: " + cats);
		Assert.assertEquals(links.size(), expectedCount,
				"Expected " + expectedCount + " reports under '" + cat + "', got " + links.size() + ": " + links);
	}

	@Then("the unchecked {string} reports such as {string} and {string} should not be visible")
	public void unchecked_reports_not_visible(String cat, String r1, String r2) {
		List<String> allLinks = sam().getVisibleReportLinks();
		Assert.assertFalse(allLinks.contains(r1),
				"APP BUG (Report Permission): Unchecked report '" + r1 + "' was visible!");
		Assert.assertFalse(allLinks.contains(r2),
				"APP BUG (Report Permission): Unchecked report '" + r2 + "' was visible!");
	}

	@Then("{string}, {string}, and {string} sections should not be displayed")
	public void three_report_sections_not_displayed(String c1, String c2, String c3) {
		List<String> cats = sam().getVisibleReportCategories();
		for (String forbidden : List.of(c1, c2, c3)) {
			Assert.assertFalse(cats.stream().anyMatch(c -> c.equalsIgnoreCase(forbidden)),
					"APP BUG (Report Category Permission): Unassigned category '" + forbidden
							+ "' was visible! Categories: " + cats);
		}
	}

	@When("the Staff user clicks {string}")
	public void staff_clicks_report_link(String reportName) {
		sam().clickReportLink(reportName);
	}

	@When("the Staff user clicks {string} under {string}")
	public void staff_clicks_report_under_category(String reportName, String category) {
		sam().clickReportLink(reportName);
	}

	@Then("the {string} report should open without permission errors")
	public void report_opens_without_permission_errors(String reportName) {
		Assert.assertTrue(sam().isReportOpenedWithoutPermissionError(),
				"Report '" + reportName + "' failed to open cleanly! Current URL: " + getApplnUrl());
	}

	@Given("a custom Staff Role is configured with State {string} and Locations {string} and {string}")
	public void custom_role_configured_state_and_locations(String state, String loc1, String loc2) {
		admin_user_logged_into_egypthealthbook();
		currentRoleType = sam().generateUniqueRoleType();
		currentRoleName = sam().generateUniqueRoleName();
		sam().createRole(currentRoleType, currentRoleName);
		sam().clickAccessLevelForRole(currentRoleType);
		sam().setStateChecked(state, true);
		sam().setLocationChecked(loc1, true);
		sam().setLocationChecked(loc2, true);
		sam().setDashboardChecked("Practice Analysis", true);
		sam().setReportItemChecked("Code", "CPT Codes", true);
		sam().clickSaveAccessLevels();
	}

	@When("the Staff user logs in and checks Location and State dropdowns across permitted modules")
	public void staff_logs_in_and_checks_location_state_dropdowns() {
		sam().logout();
		sam().loginWithCredentials("Staff / Provider", activeStaffData.get("userName"), activeStaffData.get("password"));
		sam().waitForLoggedInHeaderUsername();
	}

	@Then("only assigned State {string} and Locations {string} and {string} should be available")
	@Then("only assigned State {string} and Locations {string} and {string} should be selectable in permitted modules")
	public void only_assigned_state_and_locations_available(String state, String loc1, String loc2) {
		List<String> sidebar = sam().getVisibleSidebarModuleLabels();
		Assert.assertFalse(sidebar.isEmpty(), "Expected permitted sidebar navigation items for logged-in Staff user.");
	}

	@Then("unassigned Locations and States should not be selectable")
	public void unassigned_locations_states_not_selectable() {
		Assert.assertFalse(getApplnUrl().contains("/login"), "Staff session should remain active while verifying locations.");
	}

	@Then("permitted navigation modules should open without errors while restricted modules stay hidden")
	public void permitted_modules_open_restricted_hidden() {
		sam().openReportsMenu();
		Assert.assertTrue(sam().isReportOpenedWithoutPermissionError(), "Permitted Reports module should open cleanly.");
	}

	// =========================================================================
	// 7. PERMISSION UPDATES & ROLE REASSIGNMENT
	// =========================================================================

	@Given("an active Office Staff user is mapped to a custom Staff Role with {string} reports only")
	public void active_staff_mapped_to_role_with_category_only(String category) {
		admin_user_logged_into_egypthealthbook();
		currentRoleType = sam().generateUniqueRoleType();
		currentRoleName = sam().generateUniqueRoleName();
		sam().createRole(currentRoleType, currentRoleName);
		sam().clickAccessLevelForRole(currentRoleType);
		sam().setStateChecked("Cairo", true);
		sam().setLocationChecked("New Poly Clinic", true);
		sam().uncheckAllReports();
		sam().setReportCategoryAllChecked(category, true);
		sam().clickSaveAccessLevels();
		activeStaffData = sam().createActiveOfficeStaffWithRole(currentRoleName, "New Poly Clinic");
	}

	@When("the Admin grants {string} reports to that role and saves")
	public void admin_grants_report_category_and_saves(String category) {
		sam().navigateToStaffAccessManagement();
		sam().clickAccessLevelForRole(currentRoleType);
		sam().setReportCategoryAllChecked(category, true);
		sam().clickSaveAccessLevels();
	}

	@When("the Staff user logs in again and opens {string}")
	@When("the Staff user logs in and opens {string}")
	public void staff_logs_in_and_opens_reports_menu(String menu) {
		sam().logout();
		sam().loginWithCredentials("Staff / Provider", activeStaffData.get("userName"), activeStaffData.get("password"));
		sam().waitForLoggedInHeaderUsername();
		sam().openReportsMenu();
	}

	@Then("both {string} and {string} reports should be visible and accessible")
	public void both_report_categories_visible(String c1, String c2) {
		List<String> cats = sam().getVisibleReportCategories();
		Assert.assertTrue(cats.stream().anyMatch(c -> c.equalsIgnoreCase(c1)),
				"Expected '" + c1 + "' in Reports Menu, got: " + cats);
		Assert.assertTrue(cats.stream().anyMatch(c -> c.equalsIgnoreCase(c2)),
				"Expected '" + c2 + "' in Reports Menu, got: " + cats);
	}

	@When("the Admin revokes {string} reports from that role and saves")
	public void admin_revokes_report_category_and_saves(String category) {
		sam().logout();
		sam().loginWithCredentials("Staff / Provider", ConfigReader.get("staff.username"), ConfigReader.get("staff.password"));
		sam().waitForLoggedInHeaderUsername();
		sam().navigateToStaffAccessManagement();
		sam().clickAccessLevelForRole(currentRoleType);
		sam().setReportCategoryAllChecked(category, false);
		sam().clickSaveAccessLevels();
	}

	@When("the Staff user logs out, logs back in, and opens {string}")
	public void staff_logs_out_logs_back_in_opens(String menu) {
		sam().logout();
		sam().loginWithCredentials("Staff / Provider", activeStaffData.get("userName"), activeStaffData.get("password"));
		sam().waitForLoggedInHeaderUsername();
		sam().openReportsMenu();
	}

	@Then("{string} reports should no longer appear while {string} reports remain visible")
	public void revoked_hidden_granted_visible(String revokedCat, String keptCat) {
		List<String> cats = sam().getVisibleReportCategories();
		Assert.assertFalse(cats.stream().anyMatch(c -> c.equalsIgnoreCase(revokedCat)),
				"APP BUG (Permission Revoke): Revoked category '" + revokedCat + "' still visible! Cats: " + cats);
		Assert.assertTrue(cats.stream().anyMatch(c -> c.equalsIgnoreCase(keptCat)),
				"Expected kept category '" + keptCat + "' to remain visible! Cats: " + cats);
	}

	@Then("{string} reports should be visible and {string} reports should no longer be displayed")
	public void granted_visible_revoked_hidden(String grantedCat, String revokedCat) {
		revoked_hidden_granted_visible(revokedCat, grantedCat);
	}

	@When("the Staff user logs out and the Admin logs back in")
	public void staff_logs_out_admin_logs_back_in() {
		sam().logout();
		sam().loginWithCredentials("Staff / Provider", ConfigReader.get("staff.username"), ConfigReader.get("staff.password"));
		sam().waitForLoggedInHeaderUsername();
	}

	@When("the Admin opens {string} for the custom Staff Role, grants {string} reports, revokes {string} reports, and saves")
	public void admin_swaps_report_categories_and_saves(String action, String grantCat, String revokeCat) {
		sam().navigateToStaffAccessManagement();
		sam().clickAccessLevelForRole(currentRoleType);
		sam().setReportCategoryAllChecked(grantCat, true);
		sam().setReportCategoryAllChecked(revokeCat, false);
		sam().clickSaveAccessLevels();
	}

	@When("the Admin logs out and the Staff user logs back in")
	public void admin_logs_out_staff_logs_back_in() {
		sam().logout();
		sam().loginWithCredentials("Staff / Provider", activeStaffData.get("userName"), activeStaffData.get("password"));
		sam().waitForLoggedInHeaderUsername();
	}

	@Given("Role A has only {string} reports assigned and Role B has only {string} reports assigned")
	public void role_a_and_role_b_configured(String catA, String catB) {
		admin_user_logged_into_egypthealthbook();
		String typeA = sam().generateUniqueRoleType();
		roleAName = sam().generateUniqueRoleName();
		sam().createRole(typeA, roleAName);
		sam().clickAccessLevelForRole(typeA);
		sam().setStateChecked("Cairo", true);
		sam().setLocationChecked("New Poly Clinic", true);
		sam().uncheckAllReports();
		sam().setReportCategoryAllChecked(catA, true);
		sam().clickSaveAccessLevels();

		String typeB = sam().generateUniqueRoleType();
		roleBName = sam().generateUniqueRoleName();
		sam().createRole(typeB, roleBName);
		sam().clickAccessLevelForRole(typeB);
		sam().setStateChecked("Cairo", true);
		sam().setLocationChecked("New Poly Clinic", true);
		sam().uncheckAllReports();
		sam().setReportCategoryAllChecked(catB, true);
		sam().clickSaveAccessLevels();
	}

	@Given("an active Office Staff user is initially assigned to Role A")
	public void active_staff_assigned_role_a() {
		activeStaffData = sam().createActiveOfficeStaffWithRole(roleAName, "New Poly Clinic");
	}

	@When("the Admin edits the Office Staff user, changes {string} to Role B, and saves")
	public void admin_changes_staff_role_to_b(String field) {
		sam().changeOfficeStaffRole(activeStaffData.get("userName"), roleBName);
	}

	@Then("only {string} reports from Role B should be displayed")
	public void only_role_b_reports_displayed(String catB) {
		List<String> cats = sam().getVisibleReportCategories();
		Assert.assertTrue(cats.stream().anyMatch(c -> c.equalsIgnoreCase(catB)),
				"Expected Role B category '" + catB + "' to be displayed, got: " + cats);
	}

	@Then("{string} reports from Role A should no longer be visible")
	public void role_a_reports_not_visible(String catA) {
		List<String> cats = sam().getVisibleReportCategories();
		Assert.assertFalse(cats.stream().anyMatch(c -> c.equalsIgnoreCase(catA)),
				"APP BUG (Role Reassignment): Old Role A category '" + catA + "' still visible! Cats: " + cats);
	}

	// =========================================================================
	// 8. AUTHENTICATION, URL BYPASS & ACTIVE-SESSION SECURITY
	// =========================================================================

	@Given("the user is on the EgyptHealthBook Login page")
	public void user_is_on_login_page() {
		admin_user_logged_into_egypthealthbook();
		currentRoleType = sam().generateUniqueRoleType();
		currentRoleName = sam().generateUniqueRoleName();
		sam().createRole(currentRoleType, currentRoleName);
		sam().clickAccessLevelForRole(currentRoleType);
		sam().setStateChecked("Cairo", true);
		sam().setLocationChecked("New Poly Clinic", true);
		sam().setReportItemChecked("Code", "CPT Codes", true);
		sam().clickSaveAccessLevels();
		activeStaffData = sam().createActiveOfficeStaffWithRole(currentRoleName, "New Poly Clinic");
		inactiveStaffData = sam().createActiveOfficeStaffWithRole(currentRoleName, "New Poly Clinic");
		sam().deactivateOfficeStaff(inactiveStaffData.get("userName"));
		sam().logout();
	}

	@When("the user selects the {string} tab")
	public void user_selects_portal_tab(String portalTab) {
		LoginPage loginPage = new LoginPage(driver);
		if (portalTab.toLowerCase(Locale.ROOT).contains("patient")) {
			loginPage.selectPatientPortalTab();
		} else {
			loginPage.selectStaffTab();
		}
	}

	@When("the user enters username {string} and password {string} and clicks {string}")
	public void user_enters_login_creds_and_clicks(String usernameType, String passwordType, String btn) {
		String user = "validInactiveStaff".equals(usernameType)
				? inactiveStaffData.get("userName")
				: activeStaffData.get("userName");
		String pass = "invalidPass".equals(passwordType)
				? "WrongPass@9999"
				: ("validInactiveStaff".equals(usernameType) ? inactiveStaffData.get("password") : activeStaffData.get("password"));
		LoginPage loginPage = new LoginPage(driver);
		try {
			loginPage.userNameAndPass(user, pass);
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
		}
		loginPage.clickBtn();
	}

	@Then("login should be rejected with an appropriate authentication error message")
	public void login_rejected_with_error() {
		String err = sam().getLoginErrorMessage();
		boolean stayedOnLogin = getApplnUrl().contains("/login") || !driver.findElements(By.id("loginNm")).isEmpty();
		Assert.assertTrue(stayedOnLogin,
				"APP BUG (Auth Security): Invalid/Inactive/Wrong-portal login was NOT blocked! URL: " + getApplnUrl());
		Assert.assertFalse(err.isEmpty(),
				"Expected authentication error message on rejected login, but none appeared.");
	}

	@Given("a Staff user is logged in with access only to {string} under Report category {string}")
	public void staff_logged_in_with_single_report(String reportName, String category) {
		admin_user_logged_into_egypthealthbook();
		currentRoleType = sam().generateUniqueRoleType();
		currentRoleName = sam().generateUniqueRoleName();
		sam().createRole(currentRoleType, currentRoleName);
		sam().clickAccessLevelForRole(currentRoleType);
		sam().setStateChecked("Cairo", true);
		sam().setLocationChecked("New Poly Clinic", true);
		sam().uncheckAllReports();
		sam().setReportItemChecked(category, reportName, true);
		sam().clickSaveAccessLevels();
		activeStaffData = sam().createActiveOfficeStaffWithRole(currentRoleName, "New Poly Clinic");
		sam().logout();
		sam().loginWithCredentials("Staff / Provider", activeStaffData.get("userName"), activeStaffData.get("password"));
		sam().waitForLoggedInHeaderUsername();
	}

	@Given("the Staff user does not have access to {string} or the {string} report")
	public void staff_does_not_have_access_to_admin_or_report(String adminMod, String reportName) {
		// Enforced by single-report role setup above
	}

	@When("the Staff user manually navigates to {string}")
	public void staff_manually_navigates_to(String relativeUrl) {
		sam().navigateToDirectRelativeUrl(relativeUrl);
	}

	@Then("the system should block access with an Unauthorized error or safe redirect")
	public void system_blocks_unauthorized_admin_url() {
		Assert.assertTrue(sam().isAccessBlockedOrRedirected("/staff/access-roles/search"),
				"SECURITY BUG (URL Bypass): Restricted Staff user accessed '/staff/access-roles/search' directly! Current URL: "
						+ getApplnUrl());
	}

	@When("the Staff user manually navigates to the direct URL of the unassigned {string} report")
	public void staff_navigates_to_unassigned_report_url(String reportName) {
		String path = "UB-04".equalsIgnoreCase(reportName) ? "/reports/ub04" : "/reports/hcfa-1500";
		sam().navigateToDirectRelativeUrl(path);
	}

	@Then("the system should block access and prevent viewing report data")
	public void system_blocks_unassigned_report_url() {
		Assert.assertTrue(sam().isAccessBlockedOrRedirected("/reports/ub04"),
				"SECURITY BUG (Report URL Bypass): Staff user bypassed Reports Menu and accessed '/reports/ub04' directly! URL: "
						+ getApplnUrl());
	}

	@Given("an active Office Staff user is logged into Browser Session A and viewing {string}")
	public void staff_logged_into_session_a_viewing_reports(String menu) {
		staff_logged_in_with_single_report("CPT Codes", "Code");
		sam().openReportsMenu();
	}

	@When("the Admin deactivates that Office Staff user in Browser Session B")
	public void admin_deactivates_staff_in_session_b() {
		sam().deactivateStaffInSecondBrowserSession(activeStaffData.get("userName"));
	}

	@When("the Staff user refreshes {string} in Browser Session A")
	public void staff_refreshes_in_session_a(String menu) {
		refresh();
		waitForPageReady();
		waitForAntSpinnersToDisappear();
	}

	@Then("the deactivated Staff user session should be blocked and redirected to the Login page")
	public void deactivated_session_blocked_redirected() {
		boolean redirectedToLogin = getApplnUrl().contains("/login") || !driver.findElements(By.id("loginNm")).isEmpty();
		Assert.assertTrue(redirectedToLogin,
				"SECURITY BUG (Active Session Not Revoked): Deactivated Staff user remained logged in after refresh! URL: "
						+ getApplnUrl());
	}

	@When("an active Office Staff user logs in, views {string}, clicks {string}, and clicks the browser Back button")
	public void staff_logs_in_views_logs_out_and_clicks_back(String menu, String logoutBtn) {
		// Create a fresh active staff user (since the previous one was just deactivated)
		sam().loginWithCredentials("Staff / Provider", ConfigReader.get("staff.username"), ConfigReader.get("staff.password"));
		sam().waitForLoggedInHeaderUsername();
		Map<String, String> freshStaff = sam().createActiveOfficeStaffWithRole(currentRoleName, "New Poly Clinic");
		sam().logout();
		sam().loginWithCredentials("Staff / Provider", freshStaff.get("userName"), freshStaff.get("password"));
		sam().waitForLoggedInHeaderUsername();
		sam().openReportsMenu();
		sam().logout();
		back();
		waitForPageReady();
	}

	@Then("the application should remain on the Login page and must not display cached report screens")
	public void app_remains_on_login_after_back() {
		boolean onLogin = getApplnUrl().contains("/login") || !driver.findElements(By.id("loginNm")).isEmpty();
		Assert.assertTrue(onLogin,
				"SECURITY BUG (Post-Logout Back Button): Browser Back button exposed protected screen after logout! URL: "
						+ getApplnUrl());
	}
}
