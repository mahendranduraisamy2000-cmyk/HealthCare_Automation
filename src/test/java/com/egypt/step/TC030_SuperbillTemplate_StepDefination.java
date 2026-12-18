package com.egypt.step;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.testng.Assert;

import com.egypt.page.BumpOutPage;
import com.egypt.page.PhysicianWorkingHoursPage;
import com.egypt.page.SuperbillTemplatePage;
import com.egypt.utills.BaseClass;
import com.egypt.utills.ConfigReader;

import io.cucumber.java.en.*;

/**
 * Step definitions for Superbill Template (@SuperbillTemplate: @SBT001 - @SBT036).
 * Delegates all UI, BaseClass Explicit/FluentWait, Faker data, and Create SuperBill E2E
 * workflows to SuperbillTemplatePage.
 *
 * Shared steps (`the user is logged into the HRMS application and navigates to {string}`,
 * `clicks {string}`, `opens the {string} module`, `the user opens the {string} page`,
 * `the user is on the {string} page`) are dispatched via TC009 & TC018 to avoid duplicates.
 */
public class TC030_SuperbillTemplate_StepDefination extends BaseClass {

	private SuperbillTemplatePage sbtPage;
	private PhysicianWorkingHoursPage pwhPage;

	// Per-scenario isolated state (safe for parallel TestNG execution)
	private String currentPhysician = "";
	private String currentPhysicianKey = "";
	private String secondPhysician = "";
	private String secondPhysicianKey = "";
	private String currentTemplateName = "";
	private String secondTemplateName = "";
	private String currentEditUrl = "";
	private String currentGroupName = "";
	private String deletedGroupName = "";
	private String activeCode = "";
	private String secondCode = "";
	private String savedSuperbillUrl = "";
	private String adjustedUnits = "";
	private String adjustedModifier = "";
	private String addedAdhocCode = "";
	private String checkRulesFeedback = "";
	private String aiRulesFeedback = "";
	private String createdDateBeforeUpdate = "";
	private String statusBeforeToggle = "";
	private boolean renameSupported = false;
	private String renamedGroupName = "";

	private List<String> capturedDropdownOptions = new ArrayList<>();
	private List<String> capturedModalRows = new ArrayList<>();
	private List<String> groupOrderBeforeReload = new ArrayList<>();
	private List<String> categoriesBeforeReload = new ArrayList<>();
	private List<String> codesBeforeReload = new ArrayList<>();
	private final List<String> invalidUnitsAccepted = new ArrayList<>();
	private boolean validUnitBoundarySaved = false;
	private boolean spacesRejected = false;
	private boolean backNavOk = false;
	private boolean invalidIdHandledSafely = false;
	private String preRefreshTemplateName = "";

	private SuperbillTemplatePage page() {
		if (sbtPage == null) {
			sbtPage = new SuperbillTemplatePage(driver);
		}
		return sbtPage;
	}

	private PhysicianWorkingHoursPage pwh() {
		if (pwhPage == null) {
			pwhPage = new PhysicianWorkingHoursPage(driver);
		}
		return pwhPage;
	}

	private String baseUrl() {
		return ConfigReader.get("app.url").replaceAll("/$", "");
	}

	// =========================================================================
	// SMOKE & TEMPLATE CREATION (@SBT001 - @SBT008)
	// =========================================================================

	@Then("the page should display the {string} dropdown, {string} field, {string} checkbox, and {string}, {string}, and {string} buttons")
	public void the_page_should_display_create_fields_and_buttons(
			String dropdown, String field, String checkbox, String btn1, String btn2, String btn3) {
		Assert.assertTrue(page().isCreatePageElementsDisplayed(),
				"Create Superbill Template page missing expected elements (" + dropdown + ", " + field + ", "
						+ checkbox + ", " + btn1 + ", " + btn2 + ", " + btn3 + "). URL: " + getApplnUrl());
	}

	@When("the user opens the {string} dropdown and enters a valid physician search text")
	public void the_user_opens_the_dropdown_and_enters_a_valid_physician_search_text(String dropdownName) {
		List<String> allOpts = page().getDropdownOptionsById("doid", "");
		Assert.assertFalse(allOpts.isEmpty(), "Physician dropdown returned no options");
		String sample = allOpts.get(0);
		String query = sample.length() > 6 ? sample.substring(0, 6).trim() : sample;
		if (query.equalsIgnoreCase("Dr") || query.length() < 3) {
			query = sample.split("\\s+").length > 1 ? sample.split("\\s+")[1] : sample;
		}
		capturedDropdownOptions = page().getDropdownOptionsById("doid", query);
		currentPhysician = capturedDropdownOptions.isEmpty() ? sample : capturedDropdownOptions.get(0);
	}

	@Then("matching active physicians should be displayed without duplicate entries")
	public void matching_active_physicians_should_be_displayed_without_duplicate_entries() {
		Assert.assertFalse(capturedDropdownOptions.isEmpty(), "No matching physicians displayed after filtering");
		Set<String> seen = new HashSet<>();
		List<String> duplicates = new ArrayList<>();
		for (String opt : capturedDropdownOptions) {
			if (!seen.add(opt.toLowerCase())) {
				duplicates.add(opt);
			}
		}
		Assert.assertTrue(duplicates.isEmpty(),
				"APP BUG (Duplicate physicians in dropdown): Found duplicate physician entries: " + duplicates);
	}

	@When("the user selects a valid physician from the filtered list")
	public void the_user_selects_a_valid_physician_from_the_filtered_list() {
		currentPhysician = page().selectDropdownById("doid", currentPhysician, true);
		Assert.assertFalse(currentPhysician.isEmpty(), "Failed to select physician from dropdown");
	}

	@Then("the selected physician should be displayed in the dropdown")
	public void the_selected_physician_should_be_displayed_in_the_dropdown() {
		String displayed = page().getSelectedDropdownText("doid");
		Assert.assertFalse(displayed.isEmpty(), "Selected physician is not displayed in dropdown");
		Assert.assertTrue(displayed.toLowerCase().contains(currentPhysician.toLowerCase())
				|| currentPhysician.toLowerCase().contains(displayed.toLowerCase()),
				"Displayed physician '" + displayed + "' did not match selected '" + currentPhysician + "'");
	}

	@When("the user selects a valid physician and enters a unique template name")
	public void the_user_selects_a_valid_physician_and_enters_a_unique_template_name() {
		Map<String, String> phys = pwh().createNewPhysicianForE2E(SuperbillTemplatePage.DEFAULT_LOCATION);
		page().openCreateTemplatePage();
		currentPhysician = page().selectDropdownById("doid", phys.get("firstName"), true);
		currentTemplateName = page().generateUniqueTemplateName("SBT");
		page().enterTemplateName(currentTemplateName);
	}

	@Then("a confirmation toast should appear and the page should open in Edit mode with the {string} field disabled")
	public void confirmation_toast_and_edit_mode_with_field_disabled(String fieldName) {
		Assert.assertTrue(page().isEditModeDisplayed(),
				"Page did not redirect to Edit mode after Add Template. URL: " + getApplnUrl()
						+ " | Toast: '" + page().getLastToast() + "'");
		Assert.assertTrue(page().isPhysicianFieldDisabled(),
				fieldName + " field should be disabled in Edit mode");
		currentEditUrl = getApplnUrl();
	}

	@When("checks {string} and clicks {string}")
	public void checks_and_clicks(String checkboxName, String buttonText) {
		page().setIsDefault(true);
		page().clickAddTemplate();
		currentEditUrl = getApplnUrl();
	}

	@Then("the template should be saved with {string} set to {string} in the {string}")
	public void the_template_should_be_saved_with_is_default_in_list(String col, String expectedVal, String listName) {
		page().openTemplateListPage();
		page().selectPhysicianOnList(currentPhysician);
		Map<String, String> row = page().findRowByTemplateName(currentTemplateName);
		Assert.assertNotNull(row, "Template '" + currentTemplateName + "' not found in " + listName);
		Assert.assertEquals(row.get("isDefault").toLowerCase(), expectedVal.toLowerCase(),
				"Expected " + col + "='" + expectedVal + "' for '" + currentTemplateName + "'");
	}

	@When("the user sets physician selection to {string} and template name to {string}")
	public void the_user_sets_physician_selection_and_template_name(String physicianState, String templateNameState) {
		if ("selected".equalsIgnoreCase(physicianState)) {
			currentPhysician = page().selectDropdownById("doid", "", true);
		}
		if ("blank".equalsIgnoreCase(templateNameState)) {
			page().enterTemplateName("");
		} else {
			page().enterTemplateName(page().generateUniqueTemplateName("SBT"));
		}
	}

	@Then("the system should prevent creation and display required validation for {string}")
	public void system_should_prevent_creation_and_display_required_validation(String expectedField) {
		Assert.assertFalse(page().isEditModeDisplayed(),
				"Template should not have been created when " + expectedField + " is blank");
		Assert.assertTrue(page().isRejectionOrErrorDisplayed(),
				"Expected required validation message for " + expectedField + ". Errors: "
						+ page().getAllFieldErrorText() + " | Toast: '" + page().getLastToast() + "'");
	}

	@Given("a physician already has a template named {string}")
	public void a_physician_already_has_a_template_named(String baseName) {
		currentTemplateName = baseName + "_" + System.currentTimeMillis() % 100000;
		Map<String, String> created = page().createTemplateAndOpenEdit("", currentTemplateName, false);
		currentPhysician = created.get("physician");
		currentEditUrl = created.get("editUrl");
	}

	@When("the user opens the {string} page and selects that physician")
	public void the_user_opens_page_and_selects_that_physician(String pageName) {
		page().openCreateTemplatePage();
		page().selectDropdownById("doid", currentPhysician, false);
	}

	@When("enters {string} in {string} and clicks {string}")
	public void enters_in_and_clicks(String value, String fieldName, String buttonText) {
		String targetVal = "Test".equalsIgnoreCase(value) && !currentTemplateName.isEmpty()
				? currentTemplateName
				: value;
		page().enterTemplateName(targetVal);
		page().clickAddTemplate();
	}

	@Then("the system should reject the duplicate template name and display an error message")
	public void system_should_reject_duplicate_template_name() {
		boolean rejected = !page().isEditModeDisplayed()
				&& (page().isRejectionOrErrorDisplayed() || !page().isSuccessToastDisplayed());
		Assert.assertTrue(rejected,
				"APP BUG (Duplicate Template Name allowed): Created duplicate template '" + currentTemplateName
						+ "' for same physician! URL: " + getApplnUrl() + " | Toast: '" + page().getLastToast() + "'");
	}

	@When("the user selects a valid physician and enters only spaces in {string}")
	public void user_selects_physician_and_enters_only_spaces(String fieldName) {
		currentPhysician = page().selectDropdownById("doid", "", true);
		page().enterTemplateName("     ");
	}

	@Then("spaces-only input should be rejected")
	public void spaces_only_input_should_be_rejected() {
		spacesRejected = !page().isEditModeDisplayed()
				&& (page().isRejectionOrErrorDisplayed() || !page().isSuccessToastDisplayed());
		Assert.assertTrue(spacesRejected,
				"APP BUG (Spaces-only Template Name accepted): Redirected to " + getApplnUrl()
						+ " | Toast: '" + page().getLastToast() + "'");
	}

	@When("the user enters special characters and a string exceeding 255 characters in {string}")
	public void user_enters_special_chars_and_over_255_chars(String fieldName) {
		if (!getApplnUrl().contains("/superbill/template/create")) {
			page().openCreateTemplatePage();
			page().selectDropdownById("doid", currentPhysician, true);
		}
		String longSpecial = "@#$%^&*!_" + page().generateLongString(265);
		page().enterTemplateName(longSpecial);
		page().clickAddTemplate();
	}

	@Then("the input should be handled gracefully without UI distortion or server error")
	public void input_handled_gracefully_without_server_error() {
		Assert.assertFalse(page().hasServerStackTraceOrCrash(),
				"Server crash/stack trace displayed for >255 char special-character Template Name");
	}

	@When("the user selects a valid physician and enters a template name")
	public void user_selects_physician_and_enters_template_name() {
		Map<String, String> phys = pwh().createNewPhysicianForE2E(SuperbillTemplatePage.DEFAULT_LOCATION);
		page().openCreateTemplatePage();
		currentPhysician = page().selectDropdownById("doid", phys.get("firstName"), true);
		currentTemplateName = page().generateUniqueTemplateName("Unsaved");
		page().enterTemplateName(currentTemplateName);
	}

	@When("clicks {string} or {string} without clicking {string}")
	public void clicks_close_or_back_without_adding(String btn1, String btn2, String addBtn) {
		page().clickBack();
		backNavOk = !getApplnUrl().contains("/superbill/template/create");
	}

	@Then("the user should navigate back and no template record should be created")
	public void user_navigates_back_and_no_record_created() {
		Assert.assertTrue(backNavOk, "Back/Close did not navigate away from Create Superbill Template page");
		page().openTemplateListPage();
		page().selectPhysicianOnList(currentPhysician);
		Assert.assertNull(page().findRowByTemplateName(currentTemplateName),
				"Unsaved template '" + currentTemplateName + "' was unexpectedly created!");
	}

	// =========================================================================
	// GROUP & CODE MANAGEMENT IN EDIT MODE (@SBT009 - @SBT017)
	// =========================================================================

	@Given("a Superbill Template is open in Edit mode")
	public void a_superbill_template_is_open_in_edit_mode() {
		Map<String, String> info = page().createTemplateAndOpenEdit("", "", false);
		currentPhysician = info.get("physician");
		currentPhysicianKey = info.get("physicianSearchKey");
		currentTemplateName = info.get("templateName");
		currentEditUrl = info.get("editUrl");
	}

	@When("the user enters {string} in {string} and clicks {string}")
	public void user_enters_group_name_and_clicks(String value, String fieldName, String buttonText) {
		currentGroupName = value;
		page().enterGroupName(value);
		page().clickAddGroup();
	}

	@Then("a {string} toast should appear with a group card containing {string} and {string} buttons")
	public void group_added_toast_and_card_buttons(String expectedToast, String btn1, String btn2) {
		Assert.assertTrue(page().getGroupNames().contains(currentGroupName),
				"Group card '" + currentGroupName + "' not rendered after Add Group. Toast: '"
						+ page().getLastToast() + "'");
		Assert.assertTrue(page().groupCardHasAddCodesAndDelete(currentGroupName),
				"Group card '" + currentGroupName + "' missing '" + btn1 + "' or '" + btn2 + "' button");
	}

	@When("the user adds a second group named {string} and clicks {string}")
	public void user_adds_second_group_and_clicks_update(String group2, String btn) {
		page().addGroup(group2);
		page().clickUpdate();
	}

	@Then("both {string} and {string} groups should persist after reloading")
	public void both_groups_persist_after_reload(String g1, String g2) {
		refresh();
		page().waitForEditTemplateHydrated();
		List<String> groups = page().getGroupNames();
		Assert.assertTrue(groups.contains(g1) && groups.contains(g2),
				"Expected groups [" + g1 + ", " + g2 + "] after reload, but found: " + groups);
	}

	@When("the user clicks {string} on a group, confirms if prompted, and clicks {string}")
	public void user_deletes_group_and_clicks_update(String delBtn, String updateBtn) {
		List<String> groups = page().getGroupNames();
		Assert.assertFalse(groups.isEmpty(), "No group found to delete");
		deletedGroupName = groups.get(groups.size() - 1);
		page().deleteGroup(deletedGroupName);
		page().clickUpdate();
	}

	@Then("the deleted group and its attached codes should remain removed after reload")
	public void deleted_group_remains_removed_after_reload() {
		refresh();
		page().waitForEditTemplateHydrated();
		Assert.assertFalse(page().getGroupNames().contains(deletedGroupName),
				"Deleted group '" + deletedGroupName + "' reappeared after reload!");
	}

	@When("the user leaves {string} empty or enters only spaces and clicks {string}")
	public void user_leaves_group_name_empty_or_spaces(String fieldName, String btn) {
		page().enterGroupName("   ");
		page().clickAddGroup();
	}

	@Then("the system should prevent creating the group and display a validation message")
	public void system_prevents_empty_group_creation() {
		Assert.assertEquals(page().getGroupCount(), 0,
				"APP BUG (Empty/spaces Group Name created): Group count=" + page().getGroupCount());
		Assert.assertTrue(page().isRejectionOrErrorDisplayed(),
				"Expected validation message for empty/spaces Group Name. Toast: '" + page().getLastToast() + "'");
	}

	@Given("a Superbill Template is open in Edit mode and already contains group {string}")
	public void template_in_edit_mode_already_contains_group(String groupName) {
		a_superbill_template_is_open_in_edit_mode();
		currentGroupName = groupName;
		page().addGroup(groupName);
		Assert.assertTrue(page().getGroupNames().contains(groupName), "Prerequisite group not added");
	}

	@Then("the system should prevent adding the duplicate group name or display a warning")
	public void system_prevents_duplicate_group_name() {
		long occurrences = page().getGroupNames().stream()
				.filter(g -> g.equalsIgnoreCase(currentGroupName)).count();
		boolean prevented = occurrences == 1 || page().isRejectionOrErrorDisplayed();
		Assert.assertTrue(prevented,
				"APP BUG (Duplicate Group Name allowed): Group '" + currentGroupName
						+ "' appeared " + occurrences + " times! Toast: '" + page().getLastToast() + "'");
	}

	@Given("a Superbill Template is open in Edit mode with a group")
	public void template_in_edit_mode_with_a_group() {
		a_superbill_template_is_open_in_edit_mode();
		currentGroupName = page().generateUniqueGroupName("Grp");
		page().addGroup(currentGroupName);
		Assert.assertTrue(page().getGroupNames().contains(currentGroupName), "Failed to create prerequisite group");
	}

	@When("the user clicks {string} on the group card and opens the {string} dropdown")
	public void user_clicks_add_codes_and_opens_code_type(String btnText, String dropdownName) {
		page().clickAddCodesOnGroup(currentGroupName);
		capturedDropdownOptions = page().getModalCodeTypeOptions();
	}

	@Then("{string}, {string}, {string}, {string}, {string}, {string}, {string}, and {string} options should be displayed along with {string}, {string}, {string} filter, and {string}")
	public void all_code_types_and_filters_displayed(
			String t1, String t2, String t3, String t4, String t5, String t6, String t7, String t8,
			String f1, String f2, String f3, String f4) {
		List<String> expected = Arrays.asList(t1, t2, t3, t4, t5, t6, t7, t8);
		for (String exp : expected) {
			boolean found = capturedDropdownOptions.stream().anyMatch(o -> o.equalsIgnoreCase(exp));
			Assert.assertTrue(found, "Code Type option '" + exp + "' missing. Found: " + capturedDropdownOptions);
		}
		Assert.assertTrue(page().isAddCodesModalOpen(), "Add Codes modal should remain open");
	}

	@When("the user selects {string}, enters code {string}, and clicks {string}")
	public void user_selects_code_type_enters_code_and_searches(String codeType, String code, String searchBtn) {
		page().selectModalCodeType(codeType);
		page().enterModalCode(code);
		page().enterModalDescription("");
		page().clickModalSearch();
		capturedModalRows = page().getModalResultRowTexts();
	}

	@Then("only matching code {string} should appear with its description and {string} button")
	public void only_matching_code_appears(String code, String addBtn) {
		Assert.assertFalse(capturedModalRows.isEmpty(), "Expected matching code '" + code + "' but 0 rows returned");
		Assert.assertTrue(capturedModalRows.stream().allMatch(r -> r.toUpperCase().contains(code.toUpperCase())),
				"Non-matching rows displayed for code '" + code + "': " + capturedModalRows);
	}

	@When("the user filters by alphabet {string} or a description keyword and then clicks {string}")
	public void user_filters_by_alphabet_and_clicks_all(String letter, String allBtn) {
		page().enterModalCode("");
		page().enterModalDescription("");
		page().clickModalAlphabet(letter);
		List<String> alphaRows = page().getModalResultRowTexts();
		page().clickModalAlphabet(allBtn);
		capturedModalRows = page().getModalResultRowTexts();
		Assert.assertFalse(alphaRows.isEmpty() && capturedModalRows.isEmpty(),
				"Both alphabet '" + letter + "' and '" + allBtn + "' returned 0 codes");
	}

	@Then("results should match the filter and reset cleanly on {string}")
	public void results_match_filter_and_reset_on_all(String allBtn) {
		Assert.assertFalse(capturedModalRows.isEmpty(), "Clicking '" + allBtn + "' did not load codes");
	}

	@When("the user searches for non-existent code {string}")
	public void user_searches_non_existent_code(String fakeCode) {
		page().enterModalCode(fakeCode);
		page().clickModalSearch();
	}

	@Then("a {string} empty state should be displayed without error")
	public void no_data_empty_state_displayed(String expectedEmpty) {
		Assert.assertTrue(page().isModalNoDataDisplayed() || page().getModalResultRowTexts().isEmpty(),
				"Expected '" + expectedEmpty + "' empty state for non-existent code");
	}

	@When("the user browses pagination pages in the modal")
	public void user_browses_pagination_in_modal() {
		page().enterModalCode("");
		page().clickModalSearch();
		Assert.assertTrue(page().hasModalPaginationAndNavigate(),
				"Failed to navigate pagination pages in Add Codes modal");
	}

	@Then("subsequent and previous pages of codes should load accurately")
	public void subsequent_and_previous_pages_load() {
		Assert.assertFalse(page().getModalResultRowTexts().isEmpty(), "Modal code rows empty after pagination");
		page().closeAddCodesModalIfOpen();
	}

	@Given("the {string} modal is open in Edit mode")
	public void modal_is_open_in_edit_mode(String modalName) {
		template_in_edit_mode_with_a_group();
		page().clickAddCodesOnGroup(currentGroupName);
		Assert.assertTrue(page().isAddCodesModalOpen(), modalName + " modal did not open");
	}

	@When("the user selects a code type, enters a matching partial code and description keyword, and clicks {string}")
	public void user_searches_combined_code_and_description(String searchBtn) {
		page().selectModalCodeType("ICD-9");
		page().enterModalCode("349");
		page().enterModalDescription("dura");
		page().clickModalSearch();
		capturedModalRows = page().getModalResultRowTexts();
	}

	@Then("matching codes should be displayed")
	public void matching_codes_displayed() {
		Assert.assertFalse(capturedModalRows.isEmpty(), "Combined Code + Description search returned 0 rows");
	}

	@When("the user enters a mismatched code and description combination and clicks {string}")
	public void user_enters_mismatched_code_and_description(String searchBtn) {
		page().enterModalCode("349.31");
		page().enterModalDescription("ZZZZ_NON_MATCHING_XYZ");
		page().clickModalSearch();
	}

	@Then("{string} should be displayed")
	public void text_should_be_displayed_in_modal(String expectedText) {
		Assert.assertTrue(page().isModalNoDataDisplayed() || page().getModalResultRowTexts().isEmpty(),
				"Expected '" + expectedText + "' for mismatched search");
	}

	@When("the user switches {string} to another option such as {string} or {string}")
	public void user_switches_code_type(String field, String opt1, String opt2) {
		page().selectModalCodeType(opt1);
	}

	@Then("previous search inputs and results should clear without showing mismatched codes from the prior code type")
	public void previous_inputs_and_results_clear_on_type_switch() {
		String codeVal = page().getModalCodeInputValue();
		String descVal = page().getModalDescriptionInputValue();
		List<String> rows = page().getModalResultRowTexts();
		boolean cleared = codeVal.isEmpty() && descVal.isEmpty()
				&& rows.stream().noneMatch(r -> r.contains("349.31"));
		Assert.assertTrue(cleared,
				"APP BUG (Stale filters/results on Code Type switch): codeInput='" + codeVal
						+ "', descInput='" + descVal + "', rows=" + rows.size());
		page().closeAddCodesModalIfOpen();
	}

	@When("the user adds code {string} under {string} and code {string} under {string} or {string} under {string}")
	public void user_adds_codes_across_code_types(
			String c1, String t1, String c2, String t2, String c3, String t3) {
		activeCode = page().addCodeToGroup(currentGroupName, t1, c1);
		secondCode = page().addCodeToGroup(currentGroupName, t3, c3);
		Assert.assertFalse(activeCode.isEmpty(), "Failed to add code " + c1 + " under " + t1);
		Assert.assertFalse(secondCode.isEmpty(), "Failed to add code " + c3 + " under " + t3);
	}

	@Then("added codes should appear grouped under their respective code type sections with accurate code and description details")
	public void added_codes_appear_under_respective_sections() {
		List<String> codes = page().getCodesInGroup(currentGroupName);
		List<String> badges = page().getCategoryHeadersInGroup(currentGroupName);
		Assert.assertTrue(codes.contains(activeCode), "Code '" + activeCode + "' missing in group");
		Assert.assertTrue(codes.contains(secondCode), "Code '" + secondCode + "' missing in group");
		Assert.assertTrue(badges.size() >= 2, "Expected >=2 code type section headers, found: " + badges);
	}

	@When("the user attempts to add code {string} a second time to the same group")
	public void user_attempts_duplicate_code_in_group(String dupCode) {
		page().addCodeToGroup(currentGroupName, "ICD-9", dupCode);
	}

	@Then("the system should prevent duplicate addition or display a validation message")
	public void system_prevents_duplicate_code_in_group() {
		int count = page().countCodeOccurrencesInGroup(currentGroupName, secondCode);
		Assert.assertTrue(count <= 1,
				"APP BUG (Duplicate Code allowed in same group): Code '" + secondCode
						+ "' was added " + count + " times to group '" + currentGroupName + "'!");
	}

	@Given("a Superbill Template is open in Edit mode with a group containing codes across code types")
	public void template_edit_mode_with_codes_across_types() {
		template_in_edit_mode_with_a_group();
		activeCode = page().addCodeToGroup(currentGroupName, "CPT", "1124F");
		secondCode = page().addCodeToGroup(currentGroupName, "ICD-9", "349.31");
		Assert.assertFalse(activeCode.isEmpty() || secondCode.isEmpty(), "Failed to seed codes across types");
	}

	@When("the user clicks the delete icon next to a code and clicks {string} on {string}")
	public void user_clicks_delete_icon_and_cancels(String btnText, String modalTitle) {
		page().clickDeleteIconForCode(activeCode);
		page().clickRemoveCodeModalButton(btnText);
	}

	@Then("the code should remain in the group")
	public void code_remains_in_group() {
		Assert.assertTrue(page().getCodesInGroup(currentGroupName).contains(activeCode),
				"Code '" + activeCode + "' was removed even after clicking Cancel!");
	}

	@When("the user clicks the delete icon again and clicks {string}")
	public void user_clicks_delete_icon_again_and_removes(String btnText) {
		page().clickDeleteIconForCode(activeCode);
		page().clickRemoveCodeModalButton(btnText);
	}

	@Then("a {string} toast should appear and the code should be removed")
	public void code_removed_toast_and_removed(String expectedToast) {
		Assert.assertFalse(page().getCodesInGroup(currentGroupName).contains(activeCode),
				"Code '" + activeCode + "' was NOT removed after confirming Remove!");
	}

	@When("the last code under a specific code type section is removed and confirmed")
	public void last_code_under_code_type_removed() {
		// activeCode was the only CPT code; verify CPT section header already gone while ICD-9 stays
		Assert.assertTrue(page().getCodesInGroup(currentGroupName).contains(secondCode),
				"Remaining code '" + secondCode + "' under other section should still exist");
	}

	@Then("that code type section header should be removed cleanly while other code type sections remain intact")
	public void section_header_removed_while_others_intact() {
		List<String> badges = page().getCategoryHeadersInGroup(currentGroupName);
		boolean cptStillPresent = badges.stream().anyMatch(b -> b.toUpperCase().contains("CPT"));
		boolean icd9StillPresent = badges.stream().anyMatch(b -> b.toUpperCase().contains("ICD-9"));
		Assert.assertFalse(cptStillPresent, "CPT section header still displayed after removing its last code: " + badges);
		Assert.assertTrue(icd9StillPresent, "ICD-9 section header unexpectedly disappeared: " + badges);
	}

	@When("the user adds and removes valid codes for {string}, {string}, {string}, {string}, and {string}")
	public void user_adds_and_removes_five_code_types(
			String t1, String t2, String t3, String t4, String t5) {
		List<String> types = Arrays.asList(t1, t2, t3, t4, t5);
		List<String> errors = new ArrayList<>();
		for (String type : types) {
			String added = page().addCodeToGroup(currentGroupName, type, "");
			if (added.isEmpty()) {
				errors.add(type + ": no codes returned/added");
				continue;
			}
			if (!page().getCodesInGroup(currentGroupName).contains(added)) {
				errors.add(type + ": added code '" + added + "' did not appear in group");
				continue;
			}
			page().clickDeleteIconForCode(added);
			page().clickRemoveCodeModalButton("Remove");
			if (page().getCodesInGroup(currentGroupName).contains(added)) {
				errors.add(type + ": code '" + added + "' failed to remove");
			}
		}
		Assert.assertTrue(errors.isEmpty(), "Code type add/remove issues: " + String.join(" | ", errors));
	}

	@Then("each code type should group under its section and remove cleanly without errors")
	public void each_code_type_grouped_and_removed_cleanly() {
		Assert.assertFalse(page().hasServerStackTraceOrCrash(), "Unexpected server error during multi-code-type test");
	}

	@When("the user adds a new group with no codes attached and clicks {string}")
	public void user_adds_empty_group_and_updates(String btnText) {
		currentGroupName = page().generateUniqueGroupName("EmptyGrp");
		page().addGroup(currentGroupName);
		page().clickUpdate();
	}

	@Then("the template should save without error and display an empty state in View mode")
	public void template_saves_and_shows_empty_state_in_view() {
		String viewUrl = currentEditUrl.replace("mode=edit", "mode=view");
		goToUrl(viewUrl);
		page().waitForEditTemplateHydrated();
		Assert.assertTrue(page().isGroupEmptyStateDisplayed() || page().getGroupNames().contains(currentGroupName),
				"Empty group state not displayed cleanly in View mode");
	}

	@When("the user deletes all groups from a template and clicks {string}")
	public void user_deletes_all_groups_and_updates(String btnText) {
		goToUrl(currentEditUrl);
		page().waitForEditTemplateHydrated();
		int guard = 0;
		while (page().getGroupCount() > 0 && guard++ < 10) {
			page().deleteGroup("");
		}
		page().clickUpdate();
	}

	@Then("the template should update with zero groups and open in {string} without UI or server errors")
	public void template_updates_zero_groups_and_opens_in_superbill(String screenName) {
		Assert.assertEquals(page().getGroupCount(), 0, "Groups still exist after deleting all groups");
		page().openCreateSuperBillForPhysician(SuperbillTemplatePage.DEFAULT_PATIENT_ID, currentPhysicianKey,
				SuperbillTemplatePage.DEFAULT_LOCATION);
		page().selectTemplateInSuperBill(currentTemplateName);
		Assert.assertFalse(page().hasServerStackTraceOrCrash(), "Error when opening zero-group template in " + screenName);
	}

	// =========================================================================
	// TEMPLATE LIST, EDIT, VIEW, STATUS & DEFAULT RULES (@SBT018 - @SBT021)
	// =========================================================================

	@Given("an existing Superbill Template is open in Edit mode")
	public void existing_superbill_template_open_in_edit_mode() {
		a_superbill_template_is_open_in_edit_mode();
	}

	@Then("the {string} field should be disabled and read-only")
	public void physician_field_disabled_and_readonly(String fieldName) {
		Assert.assertTrue(page().isPhysicianFieldDisabled(),
				fieldName + " field is NOT disabled in Edit mode");
	}

	@When("the user updates the template name, toggles {string}, and clicks {string}")
	public void user_updates_template_name_toggles_default_and_updates(String checkbox, String btn) {
		page().waitForEditTemplateHydrated();
		currentTemplateName = page().generateUniqueTemplateName("UpdSBT");
		page().enterTemplateName(currentTemplateName);
		page().setIsDefault(!page().isDefaultChecked());
		page().clickUpdate();
	}

	@Then("a {string} toast should appear and the updated values should reflect in {string}")
	public void template_updated_toast_and_reflected_in_list(String expectedToast, String listName) {
		page().openTemplateListPage();
		page().selectPhysicianOnList(currentPhysician);
		Map<String, String> row = page().findRowByTemplateName(currentTemplateName);
		Assert.assertNotNull(row, "Updated template '" + currentTemplateName + "' not found in " + listName);
		Assert.assertEquals(row.get("isDefault").toLowerCase(), "yes",
				"Updated Is Default flag did not reflect in " + listName);
	}

	@When("the user selects a specific physician")
	public void user_selects_specific_physician_on_list() {
		Map<String, String> created = page().createTemplateAndOpenEdit("", "", false);
		currentPhysician = created.get("physician");
		currentTemplateName = created.get("templateName");
		page().openTemplateListPage();
		page().selectPhysicianOnList(currentPhysician);
	}

	@Then("the table should display {string}, {string}, {string}, {string}, and {string} columns with working sort and pagination")
	public void list_table_displays_expected_columns(
			String c1, String c2, String c3, String c4, String c5) {
		List<String> headers = page().getListTableHeaders();
		for (String expected : Arrays.asList(c1, c2, c3, c4, c5)) {
			Assert.assertTrue(headers.stream().anyMatch(h -> h.equalsIgnoreCase(expected)),
					"Missing column '" + expected + "' in Superbill Template List. Found: " + headers);
		}
		Assert.assertTrue(page().hasListPaginationAndNavigate(), "Pagination navigation failed on template list");
	}

	@Then("only templates belonging to the selected physician should be displayed")
	public void only_templates_belonging_to_physician_displayed() {
		Assert.assertNotNull(page().findRowByTemplateName(currentTemplateName),
				"Created template '" + currentTemplateName + "' not displayed for selected physician");
	}

	@When("the user searches by template name, including case-insensitive or padded text, and clicks {string}")
	public void user_searches_template_name_and_clicks_reset(String resetBtn) {
		page().searchTemplateNameOnList("  " + currentTemplateName.toLowerCase() + "  ");
		Assert.assertNotNull(page().findRowByTemplateName(currentTemplateName),
				"Case-insensitive / padded search failed to find '" + currentTemplateName + "'");
		page().clickListReset();
	}

	@Then("matching templates should filter accurately and {string} should restore the physician's templates")
	public void matching_templates_filter_and_reset_restores(String resetBtn) {
		Assert.assertTrue(page().getTemplateNameValue().isEmpty()
				|| page().findRowByTemplateName(currentTemplateName) != null,
				resetBtn + " did not cleanly reset search filter on Superbill Template List");
	}

	@When("the user clicks {string} on an existing template")
	public void user_clicks_view_on_existing_template(String actionText) {
		Map<String, String> created = page().createTemplateAndOpenEdit("", "", false);
		currentPhysician = created.get("physician");
		currentTemplateName = created.get("templateName");
		page().openTemplateListPage();
		page().selectPhysicianOnList(currentPhysician);
		page().clickActionOnListRow(currentTemplateName, actionText);
	}

	@Then("the template should open in read-only mode with fields disabled and edit\\/delete\\/update actions hidden")
	public void template_opens_in_readonly_mode() {
		Assert.assertTrue(page().isViewModeDisplayed(),
				"Template did not open in read-only View mode. URL: " + getApplnUrl());
		Assert.assertTrue(page().isPhysicianFieldDisabled() && page().isTemplateNameDisabled(),
				"Fields should be disabled in View mode");
	}

	@When("the user toggles a template between {string} and {string} on the list page and refreshes")
	public void user_toggles_template_status_and_refreshes(String st1, String st2) {
		page().openTemplateListPage();
		page().selectPhysicianOnList(currentPhysician);
		Map<String, String> before = page().findRowByTemplateName(currentTemplateName);
		Assert.assertNotNull(before, "Template not found before status toggle");
		statusBeforeToggle = before.get("status");
		Assert.assertTrue(page().clickStatusToggleOnListRow(currentTemplateName),
				"Status toggle button not found for '" + currentTemplateName + "'");
		refresh();
		page().waitForPageReady();
		page().selectPhysicianOnList(currentPhysician);
	}

	@Then("the updated status should persist after refresh")
	public void updated_status_persists_after_refresh() {
		Map<String, String> after = page().findRowByTemplateName(currentTemplateName);
		Assert.assertNotNull(after, "Template missing after refresh");
		Assert.assertNotEquals(after.get("status").toLowerCase(), statusBeforeToggle.toLowerCase(),
				"APP BUG (Status toggle did not persist): Still '" + after.get("status") + "' after refresh!");
	}

	@Given("a physician has two active templates where the first template has {string} set to {string}")
	public void physician_has_two_active_templates_first_default(String col, String val) {
		Map<String, String> t1 = page().createTemplateAndOpenEdit("", page().generateUniqueTemplateName("Def1"), true);
		currentPhysician = t1.get("physician");
		currentTemplateName = t1.get("templateName");

		Map<String, String> t2 = page().createTemplateAndOpenEdit(t1.get("physicianSearchKey"),
				page().generateUniqueTemplateName("Def2"), false);
		secondTemplateName = t2.get("templateName");
		currentEditUrl = t2.get("editUrl");
	}

	@When("the user edits the second template, sets {string} to {string}, and saves")
	public void user_edits_second_template_sets_default(String col, String val) {
		goToUrl(currentEditUrl);
		page().waitForPageReady();
		page().setIsDefault(true);
		page().clickUpdate();
	}

	@Then("only the newly selected default template should remain {string} as {string} or the system should prevent multiple defaults")
	public void only_one_default_template_per_physician(String col, String val) {
		page().openTemplateListPage();
		page().selectPhysicianOnList(currentPhysician);
		List<Map<String, String>> rows = page().getListRows();
		long defaultCount = rows.stream().filter(r -> "yes".equalsIgnoreCase(r.get("isDefault"))).count();
		Assert.assertTrue(defaultCount <= 1,
				"APP BUG (Multiple Default templates allowed for one physician): Found " + defaultCount
						+ " templates with Is Default=Yes! Rows: " + rows);
	}

	// =========================================================================
	// E2E CROSS-MODULE, SECURITY, NAVIGATION & AUDIT (@SBT022 - @SBT028)
	// =========================================================================

	@Given("a physician has active Superbill Templates created in {string}")
	public void physician_has_active_templates_created(String listName) {
		Map<String, String> info = page().createTemplateAndOpenEdit("", page().generateUniqueTemplateName("ActSBT"), false);
		currentPhysician = info.get("physician");
		currentPhysicianKey = info.get("physicianSearchKey");
		currentTemplateName = info.get("templateName");
		currentEditUrl = info.get("editUrl");
		currentGroupName = page().generateUniqueGroupName("E2EGrp");
		page().addGroup(currentGroupName);
		activeCode = page().addCodeToGroup(currentGroupName, "CPT", "1124F");
		page().clickUpdate();
	}

	@When("the user opens {string} for a patient and that physician")
	public void user_opens_create_superbill_for_patient_and_physician(String screenName) {
		savedSuperbillUrl = page().openCreateSuperBillForPhysician(
				SuperbillTemplatePage.DEFAULT_PATIENT_ID, currentPhysicianKey, SuperbillTemplatePage.DEFAULT_LOCATION);
	}

	@Then("all active templates for that physician should appear in {string}")
	public void active_templates_appear_in_select_template(String dropdownName) {
		List<String> opts = page().getSuperBillTemplateDropdownOptions();
		Assert.assertTrue(opts.stream().anyMatch(o -> o.equalsIgnoreCase(currentTemplateName)),
				"Active template '" + currentTemplateName + "' missing in " + dropdownName + ". Options: " + opts);
	}

	@When("the user selects a template and resets {string} back to {string}")
	public void user_selects_template_and_resets_to_select(String dropdown, String resetOpt) {
		page().selectTemplateInSuperBill(currentTemplateName);
		Assert.assertTrue(page().getSuperBillLoadedCodeInputCount() > 0,
				"Selecting template '" + currentTemplateName + "' did not load codes");
		page().selectTemplateInSuperBill(resetOpt);
	}

	@Then("loaded template groups and codes should clear cleanly")
	public void loaded_template_groups_and_codes_clear_cleanly() {
		Assert.assertEquals(page().getSuperBillLoadedCodeInputCount(), 0,
				"APP BUG (Resetting Select Template to Select did not clear loaded codes)");
	}

	@When("the user selects a template, adjusts {string} and {string}, and clicks {string}")
	public void user_selects_template_adjusts_units_modifier_and_saves(String uLbl, String mLbl, String saveBtn) {
		page().selectTemplateInSuperBill(currentTemplateName);
		adjustedUnits = "2";
		adjustedModifier = page().generateRandomModifier();
		page().setFirstUnitAndModifier(adjustedUnits, adjustedModifier);
		page().clickSaveSuperBill();
	}

	@Then("a {string} banner should appear and the selected codes should remain saved upon reopening")
	public void superbill_saved_banner_and_codes_persist(String expectedBanner) {
		Assert.assertTrue(page().isSuperBillSavedBannerDisplayed(),
				"Expected '" + expectedBanner + "' banner after Save. Toast: '" + page().getLastToast() + "'");
		goToUrl(savedSuperbillUrl);
		page().waitForSuperBillHydrated();
		Assert.assertTrue(page().getMainText().contains(activeCode),
				"Saved code '" + activeCode + "' did not persist after reopening SuperBill: " + savedSuperbillUrl);
	}

	@Given("a template for a physician is marked as {string} in {string}")
	public void template_marked_as_inactive(String status, String listName) {
		Map<String, String> info = page().createTemplateAndOpenEdit("", page().generateUniqueTemplateName("InactSBT"), false);
		currentPhysician = info.get("physician");
		currentPhysicianKey = info.get("physicianSearchKey");
		currentTemplateName = info.get("templateName");
		page().openTemplateListPage();
		page().selectPhysicianOnList(currentPhysicianKey);
		Assert.assertTrue(page().clickStatusToggleOnListRow(currentTemplateName),
				"Could not toggle template status to " + status);
	}

	@When("the user opens {string} for that physician and opens {string}")
	public void user_opens_create_superbill_and_opens_select_template(String screen, String dropdown) {
		savedSuperbillUrl = page().openCreateSuperBillForPhysician(
				SuperbillTemplatePage.DEFAULT_PATIENT_ID, currentPhysicianKey, SuperbillTemplatePage.DEFAULT_LOCATION);
		capturedDropdownOptions = page().getSuperBillTemplateDropdownOptions();
	}

	@Then("the {string} template should not be listed in the {string} dropdown")
	public void inactive_template_not_listed(String status, String dropdown) {
		boolean present = capturedDropdownOptions.stream().anyMatch(o -> o.equalsIgnoreCase(currentTemplateName));
		Assert.assertFalse(present,
				"APP BUG (Inactive template listed in Create SuperBill): Inactive '" + currentTemplateName
						+ "' appeared in " + dropdown + "! Options: " + capturedDropdownOptions);
	}

	@Given("{string} has template {string} and a physician has templates {string} and {string}")
	public void cross_physician_templates_setup(String physA, String tplA, String tpl1, String tpl2) {
		// Physician A with template DrA_Temp_<unique>
		currentTemplateName = tplA + "_" + System.currentTimeMillis() % 10000;
		Map<String, String> aInfo = page().createTemplateAndOpenEdit("", currentTemplateName, false);
		currentPhysician = aInfo.get("physician");
		currentPhysicianKey = aInfo.get("physicianSearchKey");

		// Physician B with two distinct templates (each having its own distinct code)
		String bTpl1 = tpl1.replace(" ", "_") + "_" + System.currentTimeMillis() % 10000;
		Map<String, String> b1 = page().createTemplateAndOpenEdit("", bTpl1, false);
		secondPhysician = b1.get("physician");
		secondPhysicianKey = b1.get("physicianSearchKey");
		String grp1 = page().generateUniqueGroupName("G1");
		page().addGroup(grp1);
		activeCode = page().addCodeToGroup(grp1, "CPT", "1124F");
		page().clickUpdate();

		secondTemplateName = tpl2 + "_" + System.currentTimeMillis() % 10000;
		page().createTemplateAndOpenEdit(secondPhysicianKey, secondTemplateName, false);
		String grp2 = page().generateUniqueGroupName("G2");
		page().addGroup(grp2);
		secondCode = page().addCodeToGroup(grp2, "ICD-9", "349.31");
		page().clickUpdate();

		// Store bTpl1 in renamedGroupName field for reuse in switching step
		renamedGroupName = bTpl1;
	}

	@When("the user selects {string} in {string} or {string}")
	public void user_selects_physician_b_in_list_or_superbill(String physB, String listName, String sbName) {
		page().openTemplateListPage();
		page().selectPhysicianOnList(secondPhysicianKey);
	}

	@Then("{string} should not appear under {string}")
	public void dra_temp_should_not_appear_under_physician_b(String tplA, String physB) {
		Assert.assertNull(page().findRowByTemplateName(currentTemplateName),
				"APP BUG (Cross-physician template leak): '" + currentTemplateName + "' appeared under " + physB);
	}

	@When("the user opens {string} for the physician with {string} and {string}, selects {string}, and switches to {string}")
	public void user_switches_templates_in_create_superbill(
			String screen, String t1, String t2, String sel1, String sel2) {
		savedSuperbillUrl = page().openCreateSuperBillForPhysician(
				SuperbillTemplatePage.DEFAULT_PATIENT_ID, secondPhysicianKey, SuperbillTemplatePage.DEFAULT_LOCATION);
		page().selectTemplateInSuperBill(renamedGroupName);
		Assert.assertTrue(page().getMainText().contains(activeCode), "First template code not loaded");
		page().selectTemplateInSuperBill(secondTemplateName);
	}

	@Then("{string} codes should be replaced cleanly by {string} codes without duplicates")
	public void template_codes_replaced_cleanly_without_duplicates(String t1, String t2) {
		String mainTxt = page().getMainText();
		Assert.assertTrue(mainTxt.contains(secondCode),
				"Switched template code '" + secondCode + "' not loaded");
		Assert.assertFalse(mainTxt.contains(activeCode),
				"Previous template code '" + activeCode + "' still displayed after switching templates!");
	}

	@Given("a physician has an active template with {string} set to {string} containing codes")
	public void physician_has_active_default_template_with_codes(String col, String val) {
		Map<String, String> info = page().createTemplateAndOpenEdit("", page().generateUniqueTemplateName("DefAuto"), true);
		currentPhysician = info.get("physician");
		currentPhysicianKey = info.get("physicianSearchKey");
		currentTemplateName = info.get("templateName");
		currentGroupName = page().generateUniqueGroupName("DefGrp");
		page().addGroup(currentGroupName);
		activeCode = page().addCodeToGroup(currentGroupName, "CPT", "1124F");
		secondCode = page().addCodeToGroup(currentGroupName, "ICD-9", "349.31");
		page().clickUpdate();
	}

	@When("the user opens {string} for that physician")
	public void user_opens_create_superbill_for_that_physician(String screenName) {
		savedSuperbillUrl = page().openCreateSuperBillForPhysician(
				SuperbillTemplatePage.DEFAULT_PATIENT_ID, currentPhysicianKey, SuperbillTemplatePage.DEFAULT_LOCATION);
	}

	@Then("the default template should be auto-selected and its groups and codes should load automatically")
	public void default_template_auto_selected() {
		String selected = page().getSelectedTemplateInSuperBill();
		Assert.assertTrue(selected.equalsIgnoreCase(currentTemplateName),
				"APP BUG (Is Default template not auto-selected): Expected '" + currentTemplateName
						+ "' auto-selected, but Select Template showed '" + selected + "'");
		Assert.assertTrue(page().getMainText().contains(activeCode),
				"Default template codes did not auto-load in Create SuperBill");
	}

	@When("the user unchecks a code or group, adds an code via {string}, runs {string} and {string}, and saves")
	public void user_unchecks_adds_adhoc_runs_rules_and_saves(String adhocBtn, String rulesBtn, String aiBtn) {
		page().uncheckFirstCodeCheckboxInSuperBill();
		addedAdhocCode = page().addAdhocCodeInSuperBill("CPT", "");
		checkRulesFeedback = page().clickCheckRulesAndCaptureFeedback();
		aiRulesFeedback = page().clickAiRuleCheckAndCaptureFeedback();
		page().clickSaveSuperBill();
	}

	@Then("only selected\\/checked codes and added ADHOC codes should save without errors and rule checks should respond cleanly")
	public void checked_and_adhoc_codes_save_without_errors() {
		Assert.assertFalse(page().hasServerStackTraceOrCrash(), "Server error during ADHOC/Rule Check save");
		Assert.assertTrue(page().isSuperBillSavedBannerDisplayed() || !page().isRejectionOrErrorDisplayed(),
				"Failed to save SuperBill after unchecking/ADHOC/Rule checks. Toast: '" + page().getLastToast() + "'");
	}

	@Given("a SuperBill has been created and saved using template {string}")
	public void superbill_created_and_saved_using_template(String tplAlias) {
		physician_has_active_templates_created("Superbill Template List");
		savedSuperbillUrl = page().openCreateSuperBillForPhysician(
				SuperbillTemplatePage.DEFAULT_PATIENT_ID, currentPhysicianKey, SuperbillTemplatePage.DEFAULT_LOCATION);
		page().selectTemplateInSuperBill(currentTemplateName);
		page().setFirstUnitAndModifier("1", "");
		page().clickSaveSuperBill();
		Assert.assertTrue(page().isSuperBillSavedBannerDisplayed(), "Prerequisite SuperBill did not save");
	}

	@When("the user edits template {string} in {string} by adding or removing codes and clicks {string}")
	public void user_edits_template_adding_or_removing_codes(String tplAlias, String listName, String btn) {
		goToUrl(currentEditUrl);
		page().waitForEditTemplateHydrated();
		secondCode = page().addCodeToGroup(currentGroupName, "ICD-9", "349.31");
		page().clickUpdate();
	}

	@When("reopens the previously saved SuperBill")
	public void reopens_previously_saved_superbill() {
		goToUrl(savedSuperbillUrl);
		page().waitForSuperBillHydrated();
	}

	@Then("the previously saved SuperBill should retain its original codes while new SuperBills reflect the updated template")
	public void saved_superbill_retains_original_while_new_reflects_updated() {
		String savedText = page().getMainText();
		Assert.assertTrue(savedText.contains(activeCode),
				"Previously saved SuperBill lost its original code '" + activeCode + "'");
		page().openCreateSuperBillForPhysician(
				SuperbillTemplatePage.DEFAULT_PATIENT_ID, currentPhysicianKey, SuperbillTemplatePage.DEFAULT_LOCATION);
		page().selectTemplateInSuperBill(currentTemplateName);
		String newSbText = page().getMainText();
		Assert.assertTrue(newSbText.contains(secondCode),
				"New SuperBill did not pick up updated template code '" + secondCode + "'");
	}

	@Given("the user is on {string} with a template loaded")
	public void user_on_create_superbill_with_template_loaded(String screenName) {
		physician_has_active_templates_created("Superbill Template List");
		savedSuperbillUrl = page().openCreateSuperBillForPhysician(
				SuperbillTemplatePage.DEFAULT_PATIENT_ID, currentPhysicianKey, SuperbillTemplatePage.DEFAULT_LOCATION);
		page().selectTemplateInSuperBill(currentTemplateName);
		Assert.assertTrue(page().getSuperBillLoadedCodeInputCount() > 0, "Template codes not loaded");
	}

	@When("the user enters invalid values such as {string}, {string}, decimals, or alphabets in {string} and clicks {string}")
	public void user_enters_invalid_units_values_and_saves(String v1, String v2, String field, String saveBtn) {
		invalidUnitsAccepted.clear();
		for (String bad : Arrays.asList(v1, v2, "1.5", "abc")) {
			page().setFirstUnitAndModifier(bad, "");
			page().clickSaveSuperBill();
			if (page().isSuperBillSavedBannerDisplayed() && !page().isRejectionOrErrorDisplayed()) {
				invalidUnitsAccepted.add(bad);
			}
		}
		page().setFirstUnitAndModifier("1", "");
		page().clickSaveSuperBill();
		validUnitBoundarySaved = page().isSuperBillSavedBannerDisplayed();
	}

	@Then("invalid values should be rejected with validation while valid positive integer boundaries save properly")
	public void invalid_units_rejected_valid_boundary_saves() {
		Assert.assertTrue(validUnitBoundarySaved, "Valid positive integer boundary Units='1' failed to save");
		Assert.assertTrue(invalidUnitsAccepted.isEmpty(),
				"APP BUG (Invalid Units accepted on Create SuperBill): System saved invalid Units values: "
						+ invalidUnitsAccepted);
	}

	@Given("the user is working with Superbill Templates")
	public void user_working_with_superbill_templates() {
		a_superbill_template_is_open_in_edit_mode();
		preRefreshTemplateName = currentTemplateName;
	}

	@When("the user modifies a template name in Edit mode without saving and presses {string}")
	public void user_modifies_template_name_without_saving_and_f5(String key) {
		page().waitForEditTemplateHydrated();
		page().enterTemplateName("UnsavedF5_" + System.currentTimeMillis());
		refresh();
		page().waitForEditTemplateHydrated();
	}

	@Then("unsaved edits should not persist and previously saved values should reload intact")
	public void unsaved_edits_do_not_persist_after_refresh() {
		Assert.assertEquals(page().getTemplateNameValue(), preRefreshTemplateName,
				"Unsaved template name persisted or original value failed to reload after F5");
	}

	@When("the user uses browser {string} and {string} navigation after creating a template")
	public void user_uses_browser_back_and_forward(String b1, String b2) {
		back();
		page().waitForPageReady();
		forward();
		page().waitForPageReady();
		Assert.assertFalse(page().hasServerStackTraceOrCrash(), "Broken state after Back/Forward navigation");
	}

	@Then("navigation should succeed without duplicate creation or broken page state")
	public void navigation_succeeds_without_duplicate() {
		page().openTemplateListPage();
		page().selectPhysicianOnList(currentPhysician);
		long dupCount = page().getListRows().stream()
				.filter(r -> r.get("templateName").equalsIgnoreCase(currentTemplateName)).count();
		Assert.assertEquals(dupCount, 1L, "Browser Back/Forward created duplicate template records!");
		Map<String, String> row = page().findRowByTemplateName(currentTemplateName);
		createdDateBeforeUpdate = row == null ? "" : row.get("createdDate");
	}

	@When("the user accesses {string} or logs in without Superbill Template permissions and accesses {string} or {string}")
	public void user_accesses_invalid_id_url(String invalidPath, String createPath, String listPath) {
		goToUrl(baseUrl() + invalidPath);
		page().waitForPageReady();
		page().waitForAntSpinnersToDisappear();
		invalidIdHandledSafely = !page().hasServerStackTraceOrCrash();
	}

	@Then("invalid IDs should show a safe error or redirect without stack traces, and unauthorized users should be blocked")
	public void invalid_id_safe_error_no_stack_trace() {
		Assert.assertTrue(invalidIdHandledSafely, "Invalid template ID URL caused server stack trace or crash");
	}

	@When("a template is created and later updated, its {string} in {string} should match {string} and remain unchanged")
	public void created_date_matches_format_and_unchanged(String col, String listName, String format) {
		Assert.assertTrue(page().matchesMmDdYyyy(createdDateBeforeUpdate),
				"Created Date '" + createdDateBeforeUpdate + "' did not match " + format);
		goToUrl(currentEditUrl);
		page().waitForPageReady();
		page().addGroup(page().generateUniqueGroupName("Audit"));
		page().clickUpdate();
		page().openTemplateListPage();
		page().selectPhysicianOnList(currentPhysician);
		Map<String, String> after = page().findRowByTemplateName(currentTemplateName);
		Assert.assertNotNull(after, "Template missing from list after update");
		Assert.assertEquals(after.get("createdDate"), createdDateBeforeUpdate,
				"Created Date changed after updating template!");
	}

	// =========================================================================
	// ADDITIONAL CRITICAL & EDGE SCENARIOS (@SBT029 - @SBT036)
	// =========================================================================

	@Given("a Superbill Template is open in Edit mode with multiple groups and codes across code types")
	public void template_edit_mode_multiple_groups_and_codes() {
		a_superbill_template_is_open_in_edit_mode();
		String g1 = page().generateUniqueGroupName("Alpha");
		String g2 = page().generateUniqueGroupName("Beta");
		page().addGroup(g1);
		page().addGroup(g2);
		page().addCodeToGroup(g1, "CPT", "1124F");
		page().addCodeToGroup(g1, "ICD-9", "349.31");
		page().addCodeToGroup(g2, "CPT", "1124F");
		groupOrderBeforeReload = page().getGroupNames();
		categoriesBeforeReload = page().getCategoryHeadersInGroup(g1);
		codesBeforeReload = page().getCodesInGroup(g1);
		currentGroupName = g1;
	}

	@When("the user updates the template and reloads the page")
	public void user_updates_template_and_reloads() {
		page().clickUpdate();
		refresh();
		page().waitForEditTemplateHydrated();
	}

	@Then("group order and code grouping under each code type section should remain consistent")
	public void group_order_and_code_grouping_consistent() {
		Assert.assertEquals(page().getGroupNames(), groupOrderBeforeReload,
				"Group order changed after Update & reload");
		Assert.assertEquals(page().getCategoryHeadersInGroup(currentGroupName), categoriesBeforeReload,
				"Code category grouping changed after Update & reload");
		Assert.assertEquals(page().getCodesInGroup(currentGroupName), codesBeforeReload,
				"Codes inside group changed after Update & reload");
	}

	@Given("a physician has an active Superbill Template with {string} set to {string}")
	public void physician_has_active_template_with_default_yes(String col, String val) {
		Map<String, String> info = page().createTemplateAndOpenEdit("", page().generateUniqueTemplateName("UnsetDef"), true);
		currentPhysician = info.get("physician");
		currentTemplateName = info.get("templateName");
		currentEditUrl = info.get("editUrl");
	}

	@When("the user edits that template, unchecks {string}, and clicks {string}")
	public void user_edits_template_unchecks_default_and_updates(String cb, String btn) {
		goToUrl(currentEditUrl);
		page().waitForEditTemplateHydrated();
		page().setIsDefault(false);
		page().clickUpdate();
	}

	@Then("{string} should update to {string} in the {string}")
	public void is_default_should_update_to_no_in_list(String col, String expectedVal, String listName) {
		page().openTemplateListPage();
		page().selectPhysicianOnList(currentPhysician);
		Map<String, String> row = page().findRowByTemplateName(currentTemplateName);
		Assert.assertNotNull(row, "Template not found in " + listName);
		Assert.assertEquals(row.get("isDefault").toLowerCase(), expectedVal.toLowerCase(),
				"Expected " + col + "='" + expectedVal + "' after unchecking, but found '" + row.get("isDefault") + "'");
	}

	@Given("a Superbill Template is open in Edit mode with an existing group")
	public void template_edit_mode_with_existing_group() {
		template_in_edit_mode_with_a_group();
		page().clickUpdate();
	}

	@When("the user edits the group name and clicks {string}")
	public void user_edits_group_name_and_updates(String btn) {
		renamedGroupName = page().generateUniqueGroupName("Renamed");
		renameSupported = page().tryRenameGroup(currentGroupName, renamedGroupName);
		if (renameSupported) {
			page().clickUpdate();
		}
	}

	@Then("the updated group name should persist after saving and reloading")
	public void updated_group_name_persists() {
		Assert.assertTrue(renameSupported,
				"APP BUG / Missing Feature (Group Rename): No inline edit/rename control exists on group card header for '"
						+ currentGroupName + "'");
		refresh();
		page().waitForPageReady();
		Assert.assertTrue(page().getGroupNames().contains(renamedGroupName),
				"Renamed group '" + renamedGroupName + "' did not persist after reload");
	}

	@Given("a physician has multiple Superbill Templates across pages in {string}")
	public void physician_has_multiple_templates_in_list(String listName) {
		Map<String, String> t1 = page().createTemplateAndOpenEdit("", page().generateUniqueTemplateName("Pg1"), false);
		currentPhysician = t1.get("physician");
		currentTemplateName = t1.get("templateName");
		page().createTemplateAndOpenEdit(t1.get("physicianSearchKey"), page().generateUniqueTemplateName("Pg2"), false);
		page().openTemplateListPage();
	}

	@When("the user selects that physician and navigates across pagination pages")
	public void user_selects_physician_and_paginates() {
		page().selectPhysicianOnList(currentPhysician);
		Assert.assertTrue(page().hasListPaginationAndNavigate(), "Pagination failed on Superbill Template List");
	}

	@Then("template records should paginate cleanly without duplicate rows or missing actions")
	public void template_records_paginate_cleanly() {
		List<Map<String, String>> rows = page().getListRows();
		Assert.assertTrue(rows.size() >= 2, "Expected >=2 templates for physician, found " + rows.size());
		Set<String> names = new HashSet<>();
		for (Map<String, String> r : rows) {
			Assert.assertTrue(names.add(r.get("templateName")), "Duplicate row found: " + r.get("templateName"));
		}
	}

	@Given("the user has filtered templates by name or physician in {string}")
	public void user_filtered_templates_in_list(String listName) {
		user_selects_specific_physician_on_list();
		page().searchTemplateNameOnList(currentTemplateName);
	}

	@When("the user clears the filter or resets the search criteria")
	public void user_clears_or_resets_filter() {
		page().clickListReset();
	}

	@Then("the template list should update cleanly without stale or mismatched rows")
	public void template_list_updates_cleanly() {
		Assert.assertFalse(page().hasServerStackTraceOrCrash(), "Error after clearing/resetting template list filter");
		Assert.assertTrue(page().getTemplateNameValue().isEmpty(),
				"Search input did not clear after clicking Reset");
	}

	@Given("the {string} modal is open in Edit mode with a code type selected")
	public void add_codes_modal_open_with_code_type(String modalName) {
		modal_is_open_in_edit_mode(modalName);
		page().selectModalCodeType("CPT");
	}

	@When("the user clicks {string} without entering a code, description, or alphabet filter")
	public void user_clicks_search_with_blank_filters(String btn) {
		page().enterModalCode("");
		page().enterModalDescription("");
		page().clickModalSearch();
		capturedModalRows = page().getModalResultRowTexts();
	}

	@Then("available codes for the selected code type should load cleanly without errors")
	public void available_codes_load_cleanly() {
		Assert.assertFalse(capturedModalRows.isEmpty(), "Blank search in Add Codes modal returned 0 codes");
		page().closeAddCodesModalIfOpen();
	}

	@Given("a SuperBill is created and saved using a template with adjusted {string} and {string} values")
	public void superbill_created_and_saved_with_units_and_modifier(String uLbl, String mLbl) {
		physician_has_active_templates_created("Superbill Template List");
		savedSuperbillUrl = page().openCreateSuperBillForPhysician(
				SuperbillTemplatePage.DEFAULT_PATIENT_ID, currentPhysicianKey, SuperbillTemplatePage.DEFAULT_LOCATION);
		page().selectTemplateInSuperBill(currentTemplateName);
		adjustedUnits = "3";
		adjustedModifier = page().generateRandomModifier();
		page().setFirstUnitAndModifier(adjustedUnits, adjustedModifier);
		page().clickSaveSuperBill();
		Assert.assertTrue(page().isSuperBillSavedBannerDisplayed(), "SuperBill did not save cleanly");
	}

	@When("the user reopens that saved SuperBill")
	public void user_reopens_that_saved_superbill() {
		reopens_previously_saved_superbill();
	}

	@Then("the saved codes, {string}, and {string} values should be displayed accurately")
	public void saved_codes_units_and_modifier_displayed(String uLbl, String mLbl) {
		Assert.assertTrue(page().getMainText().contains(activeCode), "Saved code missing after reopen");
		Assert.assertEquals(page().getFirstUnitValue(), adjustedUnits,
				"Saved Units did not persist after reopening SuperBill");
		Assert.assertEquals(page().getFirstModifierValue().toUpperCase(), adjustedModifier.toUpperCase(),
				"Saved Modifier did not persist after reopening SuperBill");
	}

	@Given("an existing Superbill Template is updated by adding or removing codes in Edit mode")
	public void existing_template_updated_with_new_code() {
		physician_has_active_templates_created("Superbill Template List");
		goToUrl(currentEditUrl);
		page().waitForEditTemplateHydrated();
		secondCode = page().addCodeToGroup(currentGroupName, "ICD-9", "349.31");
		page().clickUpdate();
	}

	@When("the user creates a new SuperBill for a patient and selects that updated template")
	public void user_creates_new_superbill_and_selects_updated_template() {
		savedSuperbillUrl = page().openCreateSuperBillForPhysician(
				SuperbillTemplatePage.DEFAULT_PATIENT_ID, currentPhysicianKey, SuperbillTemplatePage.DEFAULT_LOCATION);
		page().selectTemplateInSuperBill(currentTemplateName);
	}

	@Then("the new SuperBill should load the updated codes from the template")
	public void new_superbill_loads_updated_codes() {
		String txt = page().getMainText();
		Assert.assertTrue(txt.contains(activeCode) && txt.contains(secondCode),
				"New SuperBill did not load both original ('" + activeCode + "') and newly added ('"
						+ secondCode + "') template codes!");
	}

	// =========================================================================
	// FULL END-TO-END (E2E) SCENARIO (@SBT021)
	// =========================================================================

	@Given("the user creates a new physician using faker for Superbill Template E2E flow")
	public void user_creates_new_physician_for_superbill_e2e() {
		Map<String, String> phys = pwh().createNewPhysicianForE2E(SuperbillTemplatePage.DEFAULT_LOCATION);
		currentPhysicianKey = phys.get("firstName");
		currentPhysician = phys.get("fullName");
		Assert.assertNotNull(currentPhysicianKey, "Failed to create E2E physician");
	}

	@When("the user creates an active Superbill Template with a group and codes for the new physician")
	public void user_creates_active_template_with_group_and_codes_for_new_physician() {
		currentTemplateName = page().generateUniqueTemplateName("E2ESBT");
		Map<String, String> info = page().createTemplateAndOpenEdit(currentPhysicianKey, currentTemplateName, false);
		currentPhysician = info.get("physician");
		currentEditUrl = info.get("editUrl");

		currentGroupName = page().generateUniqueGroupName("E2EGrp");
		page().addGroup(currentGroupName);
		activeCode = page().addCodeToGroup(currentGroupName, "CPT", "1124F");
		secondCode = page().addCodeToGroup(currentGroupName, "ICD-9", "349.31");
		Assert.assertFalse(activeCode.isEmpty() || secondCode.isEmpty(),
				"Failed to attach CPT/ICD-9 codes to E2E template group");
		page().clickUpdate();
	}

	@Then("the newly created Superbill Template should appear in {string} for that physician")
	public void newly_created_template_appears_in_list_for_physician(String listName) {
		page().openTemplateListPage();
		page().selectPhysicianOnList(currentPhysicianKey);
		Map<String, String> row = page().findRowByTemplateName(currentTemplateName);
		Assert.assertNotNull(row,
				"Newly created E2E template '" + currentTemplateName + "' not found in " + listName);
		Assert.assertEquals(row.get("status").toLowerCase(), "active",
				"Expected newly created E2E template status to be Active");
	}

	@When("the user opens {string} for a patient and the new physician and selects the new template")
	public void user_opens_create_superbill_for_new_physician_and_selects_template(String screenName) {
		savedSuperbillUrl = page().openCreateSuperBillForPhysician(
				SuperbillTemplatePage.DEFAULT_PATIENT_ID, currentPhysicianKey, SuperbillTemplatePage.DEFAULT_LOCATION);
		String selected = page().selectTemplateInSuperBill(currentTemplateName);
		Assert.assertTrue(selected.equalsIgnoreCase(currentTemplateName),
				"Could not select newly created E2E template '" + currentTemplateName + "' in " + screenName);
		Assert.assertTrue(page().getMainText().contains(activeCode) && page().getMainText().contains(secondCode),
				"Template codes ('" + activeCode + "', '" + secondCode + "') did not load in " + screenName);
	}

	@When("updates {string} and {string} using faker and clicks {string}")
	public void updates_units_and_modifier_using_faker_and_saves(String uLbl, String mLbl, String saveBtn) {
		adjustedUnits = "2";
		adjustedModifier = page().generateRandomModifier();
		page().setFirstUnitAndModifier(adjustedUnits, adjustedModifier);
		page().clickSaveSuperBill();
	}

	@Then("the SuperBill should be saved successfully and retain the template codes, {string}, and {string} upon reopening")
	public void superbill_saved_and_retains_codes_units_modifier_on_reopen(String uLbl, String mLbl) {
		Assert.assertTrue(page().isSuperBillSavedBannerDisplayed(),
				"SuperBill Saved Successfully banner did not appear. Toast: '" + page().getLastToast() + "'");
		goToUrl(savedSuperbillUrl);
		page().waitForSuperBillHydrated();
		String txt = page().getMainText();
		Assert.assertTrue(txt.contains(activeCode) && txt.contains(secondCode),
				"Saved template codes ('" + activeCode + "', '" + secondCode + "') missing after reopening SuperBill");
		Assert.assertEquals(page().getFirstUnitValue(), adjustedUnits,
				"Saved " + uLbl + " value did not persist after reopening SuperBill");
		Assert.assertEquals(page().getFirstModifierValue().toUpperCase(), adjustedModifier.toUpperCase(),
				"Saved " + mLbl + " value did not persist after reopening SuperBill");
	}

	// =========================================================================
	// CRITICAL BILLING INTEGRITY, ISOLATION & SECURITY (@SBT022 - @SBT027)
	// =========================================================================

	@Given("Physician A and Physician B each have distinct active Superbill Templates")
	public void physician_a_and_b_have_distinct_templates() {
		currentTemplateName = page().generateUniqueTemplateName("PhysA_Tpl");
		Map<String, String> aInfo = page().createTemplateAndOpenEdit("", currentTemplateName, false);
		currentPhysician = aInfo.get("physician");
		currentPhysicianKey = aInfo.get("physicianSearchKey");

		secondTemplateName = page().generateUniqueTemplateName("PhysB_Tpl");
		Map<String, String> bInfo = page().createTemplateAndOpenEdit("", secondTemplateName, false);
		secondPhysician = bInfo.get("physician");
		secondPhysicianKey = bInfo.get("physicianSearchKey");
	}

	@When("the user checks {string} and {string} for Physician B")
	public void user_checks_list_and_superbill_for_physician_b(String listName, String sbName) {
		page().openTemplateListPage();
		page().selectPhysicianOnList(secondPhysicianKey);
		Assert.assertNull(page().findRowByTemplateName(currentTemplateName),
				"APP BUG (Cross-physician leak in Template List): Physician A's template '"
						+ currentTemplateName + "' appeared under Physician B!");
		page().openCreateSuperBillForPhysician(
				SuperbillTemplatePage.DEFAULT_PATIENT_ID, secondPhysicianKey, SuperbillTemplatePage.DEFAULT_LOCATION);
		capturedDropdownOptions = page().getSuperBillTemplateDropdownOptions();
	}

	@Then("Physician A template should not appear under Physician B in either screen")
	public void physician_a_template_not_under_physician_b() {
		boolean leakedInSuperBill = capturedDropdownOptions.stream()
				.anyMatch(o -> o.equalsIgnoreCase(currentTemplateName));
		Assert.assertFalse(leakedInSuperBill,
				"APP BUG (Cross-physician leak in Create SuperBill): Physician A's template '"
						+ currentTemplateName + "' appeared in Physician B's Select Template dropdown! Options: "
						+ capturedDropdownOptions);
	}

	@Given("a physician has two distinct active Superbill Templates with different codes")
	public void physician_has_two_distinct_active_templates() {
		currentTemplateName = page().generateUniqueTemplateName("SwTpl1");
		Map<String, String> t1 = page().createTemplateAndOpenEdit("", currentTemplateName, false);
		currentPhysician = t1.get("physician");
		currentPhysicianKey = t1.get("physicianSearchKey");
		String g1 = page().generateUniqueGroupName("SwG1");
		page().addGroup(g1);
		activeCode = page().addCodeToGroup(g1, "CPT", "1124F");
		page().clickUpdate();

		secondTemplateName = page().generateUniqueTemplateName("SwTpl2");
		page().createTemplateAndOpenEdit(currentPhysicianKey, secondTemplateName, false);
		String g2 = page().generateUniqueGroupName("SwG2");
		page().addGroup(g2);
		secondCode = page().addCodeToGroup(g2, "ICD-9", "349.31");
		page().clickUpdate();
	}

	@When("the user opens {string} for that physician, selects the first template, and switches to the second template")
	public void user_switches_from_first_to_second_template_in_superbill(String screenName) {
		savedSuperbillUrl = page().openCreateSuperBillForPhysician(
				SuperbillTemplatePage.DEFAULT_PATIENT_ID, currentPhysicianKey, SuperbillTemplatePage.DEFAULT_LOCATION);
		page().selectTemplateInSuperBill(currentTemplateName);
		Assert.assertTrue(page().getMainText().contains(activeCode),
				"First template code '" + activeCode + "' did not load");
		page().selectTemplateInSuperBill(secondTemplateName);
	}

	@Then("only the second template codes should be loaded without duplicates from the first template")
	public void only_second_template_codes_loaded() {
		String txt = page().getMainText();
		Assert.assertTrue(txt.contains(secondCode),
				"Second template code '" + secondCode + "' did not load after switching");
		Assert.assertFalse(txt.contains(activeCode),
				"APP BUG (Template switch merge): First template code '" + activeCode
						+ "' remained after switching to second template!");
	}

	@When("the user resets {string} back to {string}")
	public void user_resets_select_template_back_to_select(String dropdown, String resetOpt) {
		page().selectTemplateInSuperBill(resetOpt);
	}

	@Given("a physician is deactivated to status {string} for Superbill Template validation")
	public void physician_deactivated_for_superbill_template(String status) {
		BumpOutPage bumpPage = new BumpOutPage(driver);
		currentPhysicianKey = bumpPage.createAndDeactivatePhysician();
		Assert.assertFalse(currentPhysicianKey.isEmpty(), "Failed to create & deactivate physician");
	}

	@Then("the inactive physician should not be selectable or Superbill Template creation should be blocked")
	public void inactive_physician_blocked_on_create_template() {
		List<String> loaded = page().getDropdownOptionsById("doid", "");
		Assert.assertFalse(loaded.isEmpty(), "Physician dropdown failed to load options on Create Superbill Template");

		String selected = page().selectDropdownById("doid", currentPhysicianKey, false);
		if (selected.isEmpty()) {
			// Inactive physician properly excluded from dropdown -> PASS!
			return;
		}
		// Inactive physician was selectable -> verify Add Template is blocked
		currentTemplateName = page().generateUniqueTemplateName("InactDocTpl");
		page().enterTemplateName(currentTemplateName);
		page().clickAddTemplate();
		boolean blocked = !page().isEditModeDisplayed()
				&& (page().isRejectionOrErrorDisplayed() || !page().isSuccessToastDisplayed());
		Assert.assertTrue(blocked,
				"APP BUG (Inactive physician allowed in Superbill Template): Deactivated physician '"
						+ currentPhysicianKey + "' was selectable AND template '" + currentTemplateName
						+ "' was created! Toast: '" + page().getLastToast() + "'");
	}

	@Given("a physician has an active Default template with codes that is then toggled to {string}")
	public void default_template_toggled_to_inactive(String status) {
		physician_has_active_default_template_with_codes("Is Default", "Yes");
		page().openTemplateListPage();
		page().selectPhysicianOnList(currentPhysicianKey);
		Assert.assertTrue(page().clickStatusToggleOnListRow(currentTemplateName),
				"Failed to toggle default template '" + currentTemplateName + "' to " + status);
	}

	@Then("the deactivated default template should not be auto-selected or listed in {string}")
	public void deactivated_default_template_not_auto_selected_or_listed(String dropdown) {
		String autoSelected = page().getSelectedTemplateInSuperBill();
		List<String> opts = page().getSuperBillTemplateDropdownOptions();
		boolean listed = opts.stream().anyMatch(o -> o.equalsIgnoreCase(currentTemplateName));
		boolean autoLoaded = autoSelected.equalsIgnoreCase(currentTemplateName);
		Assert.assertFalse(autoLoaded || listed,
				"APP BUG (Deactivated Default template still active in Create SuperBill): Template '"
						+ currentTemplateName + "' autoSelected=" + autoLoaded + ", listedInDropdown=" + listed
						+ " | Options: " + opts);
	}

	@When("the user unchecks a template code, adds an ADHOC code, runs {string} and {string}, and clicks {string}")
	public void user_unchecks_adds_adhoc_runs_rules_and_clicks_save(String r1, String r2, String saveBtn) {
		page().uncheckFirstCodeCheckboxInSuperBill();
		addedAdhocCode = page().addAdhocCodeInSuperBill("CPT", "care");
		page().clickSaveSuperBill();
		checkRulesFeedback = page().clickCheckRulesAndCaptureFeedback();
		aiRulesFeedback = page().clickAiRuleCheckAndCaptureFeedback();
	}

	@Then("the SuperBill should save cleanly with the ADHOC code and rule checks should respond without server errors")
	public void superbill_saves_with_adhoc_and_rules_ok() {
		Assert.assertFalse(page().hasServerStackTraceOrCrash(),
				"Server crash/stack trace after ADHOC code & Check Rules / AI Rule Check");
		Assert.assertFalse(addedAdhocCode.isEmpty(), "Failed to add ADHOC code in Create SuperBill");
		Assert.assertTrue(page().isSuperBillSavedBannerDisplayed(),
				"SuperBill did not save cleanly after unchecking code + adding ADHOC code '" + addedAdhocCode
						+ "'. Toast: '" + page().getLastToast() + "'");
	}
}
