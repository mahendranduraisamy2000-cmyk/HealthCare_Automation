package com.egypt.step;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

import org.testng.Assert;

import com.egypt.page.SpecialtyTemplatePage;
import com.egypt.utills.BaseClass;

import io.cucumber.java.After;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

/**
 * Step definitions for Specialty Template (@SpecialtyTemplate: TC_01 - TC_44).
 *
 * Parallel & Reliability Architecture:
 * - Per-specialty ReentrantLock (acquired in sorted order to prevent deadlocks) serializes
 *   scenarios mutating the same Specialty under @DataProvider(parallel = true), preventing
 *   concurrent full-specialty DB overwrites while allowing different Specialties to run concurrently.
 * - Cohesive ScenarioContext isolates per-scenario state without brittle cross-step hardcoding.
 * - Strict assertions eliminate false-pass OR-conditions and stale-toast collisions.
 * - Guaranteed @After(order = 20000) restores network hooks, cleans up synthetic data with
 *   explicit error logging, and releases all acquired specialty locks before browser quit.
 */
public class TC041_SpecialtyTemplate_StepDefination extends BaseClass {

	private static final ConcurrentHashMap<String, ReentrantLock> SPECIALTY_LOCKS = new ConcurrentHashMap<>();

	private SpecialtyTemplatePage stPage;
	private final ScenarioContext ctx = new ScenarioContext();

	/**
	 * Cohesive scenario-scoped state container (one instance per Cucumber scenario thread).
	 */
	private static final class ScenarioContext {
		// Parallel lock & cleanup lifecycle
		final List<ReentrantLock> heldLocks = new ArrayList<>();
		final Map<String, List<String[]>> createdGroupsBySpecialty = new LinkedHashMap<>();

		// Core Specialty / Group state
		String activeSpecialty = "";
		String activeCptGroupName = "";
		String activeIcdGroupName = "";
		String secondCptGroupName = "";
		String initialSavedCode = "";
		String addedCode = "";
		String selectedModifier = "25";
		int summaryCountBefore = 0;

		// Search, Alphabet, Pagination & Chip observations
		List<String> searchedSpecialtyResults = new ArrayList<>();
		String searchedCode = "";
		String searchedDescription = "";
		List<String> modalCodeSearchResults = new ArrayList<>();
		List<String> modalResetResults = new ArrayList<>();
		String modalDescSearchText = "";
		List<String> alphabetFilteredCodes = new ArrayList<>();
		List<String> alphabetAllCodes = new ArrayList<>();
		String page2Active = "";
		String page2Text = "";
		List<String> page2Codes = new ArrayList<>();
		String page3Active = "";
		String lastPageNum = "";
		boolean lastPageNextDisabled = false;
		String afterPrevActive = "";
		String removedChipCode = "";
		boolean removedChipStillChecked = false;
		int modalSelectedCountSnapshot = 0;
		int countAfterRemove1 = 0;
		int countAfterAddDifferent = 0;
		boolean select31stSucceeded = false;
		int persistedStage5ChipsCount = 0;

		// Navigation, Exclusivity & Switching observations
		String urlAfterBack = "";
		String urlAfterCancel = "";
		String switchSpec1 = "";
		String switchSpec2 = "";
		int spec1CountFirst = -1;
		int spec2Count = -1;
		int spec1CountSecond = -1;
		boolean cptModifyEnabledWhenSelected = false;
		boolean newCptDisabledWhenExistingSelected = false;
		boolean addCptDisabledWhenExistingSelected = false;
		boolean newCptReEnabledAfterClear = false;
		boolean icdModifyEnabledWhenSelected = false;
		boolean newIcdDisabledWhenExistingSelected = false;
		boolean addIcdDisabledWhenExistingSelected = false;
		boolean newIcdReEnabledAfterClear = false;

		// Validation, Boundary, XSS & Edge observations
		String duplicateCptToast = "";
		String duplicateCaseToast = "";
		String duplicateIcdToast = "";
		boolean duplicateModalOpened = false;
		boolean alertFiredOnXss = false;
		String xssCardText = "";
		boolean xssGroupRejected = false;
		boolean dropdownEmptyShown = false;
		boolean modalEmptyShown = false;
		int modalResetCountAfterEmpty = 0;
		String oneCharInputVal = "";
		String long150InputVal = "";
		String paddedDupToast = "";
		boolean paddedDupModalOpened = false;
		String trimmedGroupName = "";
		String switchFromSpecialty = "";
		String switchToSpecialty = "";
		boolean discardModalAppeared = false;
		String discardModalText = "";
		boolean blankFirstRowSelectable = false;
		String sameNameAcrossSpecialties = "";
		String isolationPrimarySpecialty = "";
		String isolationSecondarySpecialty = "";
		int highVolumeCodesPerGroup = 0;
		final List<String> multiGroupCptNames = new ArrayList<>();
		final List<String> multiGroupIcdNames = new ArrayList<>();
	}

	private SpecialtyTemplatePage page() {
		if (stPage == null) {
			stPage = new SpecialtyTemplatePage(getDriver());
		}
		return stPage;
	}

	/**
	 * Acquires per-specialty locks in deterministic alphabetical order to prevent deadlocks
	 * when scenarios touch multiple specialties (e.g., TC_41) under parallel execution.
	 */
	private void lockSpecialties(String... specialties) {
		if (specialties == null || specialties.length == 0) {
			return;
		}
		String[] sorted = Arrays.stream(specialties)
				.filter(s -> s != null && !s.trim().isEmpty())
				.map(s -> s.trim().toLowerCase(Locale.ROOT))
				.distinct()
				.sorted()
				.toArray(String[]::new);
		for (String key : sorted) {
			ReentrantLock lock = SPECIALTY_LOCKS.computeIfAbsent(key, k -> new ReentrantLock(true));
			if (!lock.isHeldByCurrentThread()) {
				lock.lock();
				ctx.heldLocks.add(lock);
			}
		}
	}

	private void releaseAllHeldLocks() {
		for (int i = ctx.heldLocks.size() - 1; i >= 0; i--) {
			ReentrantLock lock = ctx.heldLocks.get(i);
			if (lock.isHeldByCurrentThread()) {
				lock.unlock();
			}
		}
		ctx.heldLocks.clear();
	}

	private void trackForCleanup(String specialty, String type, String groupName) {
		if (specialty == null || specialty.isEmpty() || groupName == null || groupName.isEmpty()) {
			return;
		}
		ctx.createdGroupsBySpecialty.computeIfAbsent(specialty, k -> new ArrayList<>())
				.add(new String[] { type, groupName });
	}

	private String stageNewCptGroup(String specialty, String prefix, int codeCount, boolean pickMod1, String mod1Value) {
		String groupName = page().generateSyntheticGroupName(prefix);
		trackForCleanup(specialty, "CPT", groupName);
		page().enterNewCptGroupName(groupName);
		page().clickAddCptCodeExpectingModal();
		String picked = page().selectNonEmptyCodeRowsInModal(codeCount, pickMod1, mod1Value);
		Assert.assertFalse(picked.isEmpty(), "Failed to select CPT code(s) for group '" + groupName + "'.");
		Assert.assertEquals(page().getModalSelectedCount(), codeCount,
				"Expected " + codeCount + " CPT code(s) selected in modal for group '" + groupName + "'.");
		page().clickModalConfirmButton();
		ctx.activeCptGroupName = groupName;
		ctx.initialSavedCode = picked;
		return groupName;
	}

	private String stageNewIcdGroup(String specialty, String prefix, int codeCount) {
		String groupName = page().generateSyntheticGroupName(prefix);
		trackForCleanup(specialty, "ICD", groupName);
		page().enterNewIcdGroupName(groupName);
		page().clickAddIcdCodeExpectingModal();
		String picked = page().selectNonEmptyCodeRowsInModal(codeCount, false, null);
		Assert.assertFalse(picked.isEmpty(), "Failed to select ICD code(s) for group '" + groupName + "'.");
		Assert.assertEquals(page().getModalSelectedCount(), codeCount,
				"Expected " + codeCount + " ICD code(s) selected in modal for group '" + groupName + "'.");
		page().clickModalConfirmButton();
		ctx.activeIcdGroupName = groupName;
		ctx.initialSavedCode = picked;
		return groupName;
	}

	private void submitAndVerifySaved(String actionDescription) {
		page().clickSubmit();
		Assert.assertTrue(page().isSavedSuccessDisplayed(),
				"Expected save confirmation after " + actionDescription + ". Last toast: " + page().getLastToast());
	}

	private void reloadSpecialty(String specialty) {
		page().openFreshPage();
		page().selectSpecialty(specialty);
	}

	/**
	 * Runs BEFORE Hooks.closeBrowser() (default order 10000) to restore network hooks,
	 * remove any synthetic CPT/ICD groups saved during the scenario, and release specialty locks.
	 */
	@After(value = "@SpecialtyTemplate", order = 20000)
	public void cleanupSyntheticSpecialtyTemplateData() {
		try {
			if (getDriver() != null) {
				page().restoreNetworkHooks();
				if (page().isCodeModalOpen()) {
					page().closeModalViaCloseButton();
				}
				if (!ctx.createdGroupsBySpecialty.isEmpty()) {
					page().cleanupSyntheticGroups(ctx.createdGroupsBySpecialty);
				}
			}
		} catch (Exception e) {
			System.err.println("[SpecialtyTemplate @After Cleanup WARN] Cleanup encountered an error: "
					+ e.getMessage());
		} finally {
			ctx.createdGroupsBySpecialty.clear();
			releaseAllHeldLocks();
		}
	}

	// =========================================================================
	// Background & TC_01 - TC_02
	// =========================================================================

	@Given("the user is logged into the application for Specialty Template")
	public void the_user_is_logged_into_the_application_for_specialty_template() {
		if (getDriver() == null) {
			browserLaunch();
			maximizeWindow();
		}
		page().loginIfNeeded();
	}

	@When("the user navigates to Practice Details and opens Specialty Template")
	public void the_user_navigates_to_practice_details_and_opens_specialty_template() {
		page().navigateToSpecialtyTemplateViaMenu();
	}

	@Then("the Create Specialty page should load in its expected initial state")
	public void the_create_specialty_page_should_load_in_its_expected_initial_state() {
		Assert.assertTrue(page().isPageDisplayed(),
				"Create Specialty page did not load. Current URL: " + page().getCurrentUrl());
		Assert.assertTrue(page().isInitialStateValid(),
				"Create Specialty initial state mismatch: expected Specialties enabled, CPT/ICD controls disabled, and action buttons visible.");
	}

	@Given("the user is on the Create Specialty Template page")
	public void the_user_is_on_the_create_specialty_template_page() {
		page().openFreshPage();
		Assert.assertTrue(page().isPageDisplayed(),
				"Failed to open Create Specialty Template page. Current URL: " + page().getCurrentUrl());
	}

	@When("the user searches {string} in the Specialties dropdown and selects {string}")
	public void the_user_searches_in_the_specialties_dropdown_and_selects(String query, String specialty) {
		ctx.searchedSpecialtyResults = page().searchSpecialtyOptions(query);
		page().selectSpecialty(specialty);
		ctx.activeSpecialty = specialty;
	}

	@Then("{string} should be selected with clear icon, enabled CPT\\/ICD controls, and Specialty Groups Summary loaded")
	public void should_be_selected_with_clear_icon_enabled_cpt_icd_controls_and_specialty_groups_summary_loaded(
			String specialty) {
		Assert.assertTrue(
				ctx.searchedSpecialtyResults.stream().anyMatch(s -> s.equalsIgnoreCase(specialty)),
				"Expected search results to contain '" + specialty + "', found: " + ctx.searchedSpecialtyResults);
		Assert.assertEquals(page().getSelectedSpecialtyText(), specialty,
				"Selected specialty text mismatch.");
		Assert.assertTrue(page().isSpecialtyClearIconPresent(),
				"Expected clear icon (x) to appear on selected Specialty dropdown.");
		Assert.assertFalse(page().isInputDisabled(SpecialtyTemplatePage.NEW_CPT_GROUP_INPUT),
				"New CPT Group Name input should be enabled after selecting a specialty.");
		Assert.assertFalse(page().isInputDisabled(SpecialtyTemplatePage.NEW_ICD_GROUP_INPUT),
				"New ICD Group Name input should be enabled after selecting a specialty.");
		Assert.assertFalse(page().isAddCptButtonDisabled(),
				"Add CPT Code button should be enabled after selecting a specialty.");
		Assert.assertFalse(page().isAddIcdButtonDisabled(),
				"Add ICD Code button should be enabled after selecting a specialty.");
		Assert.assertTrue(page().getSummaryGroupCount() >= 1,
				"Expected Specialty Groups Summary to display saved groups for " + specialty);
	}

	// =========================================================================
	// TC_03 - TC_06 (Create CPT, Multi-Code+MOD1, Create ICD, Combined)
	// =========================================================================

	@When("the user selects Specialty {string} and stages a new synthetic CPT Group with code {string}")
	public void the_user_selects_specialty_and_stages_a_new_synthetic_cpt_group_with_code(String specialty,
			String code) {
		lockSpecialties(specialty);
		ctx.activeSpecialty = specialty;
		page().selectSpecialty(specialty);
		ctx.summaryCountBefore = page().getSummaryGroupCount();
		ctx.activeCptGroupName = page().generateSyntheticGroupName("STCpt");
		trackForCleanup(specialty, "CPT", ctx.activeCptGroupName);
		page().enterNewCptGroupName(ctx.activeCptGroupName);
		page().clickAddCptCodeExpectingModal();
		page().searchInModal(code);
		Assert.assertTrue(page().selectCodeRowInModal(code, null),
				"Failed to select CPT code '" + code + "' in modal.");
		ctx.initialSavedCode = code;
		page().clickModalConfirmButton();
	}

	@Then("the CPT Group should appear staged with unsaved badge and banner")
	public void the_cpt_group_should_appear_staged_with_unsaved_badge_and_banner() {
		Assert.assertFalse(page().isCodeModalOpen(), "CPT modal should close after staging.");
		Assert.assertTrue(page().isUnsavedBannerVisible(),
				"Expected unsaved staged changes warning banner after staging CPT group.");
		Map<String, String> card = page().findSummaryCard(ctx.activeCptGroupName, "CPT");
		Assert.assertNotNull(card, "Staged CPT Group card '" + ctx.activeCptGroupName + "' not found in Summary.");
		String badge = card.get("badge").toLowerCase(Locale.ROOT);
		Assert.assertTrue(badge.contains("new") && badge.contains("unsaved"),
				"Expected 'New (unsaved)' badge, found: " + card.get("badge"));
		Assert.assertTrue(card.get("codes").contains(ctx.initialSavedCode),
				"Expected staged CPT card to contain code " + ctx.initialSavedCode + ", found: " + card.get("codes"));
	}

	@When("the user submits the Specialty Template and re-selects {string}")
	public void the_user_submits_the_specialty_template_and_re_selects(String specialty) {
		submitAndVerifySaved("Specialty Template Submit");
		reloadSpecialty(specialty);
	}

	@Then("the created CPT Group should persist with Saved badge in Specialty Groups Summary")
	public void the_created_cpt_group_should_persist_with_saved_badge_in_specialty_groups_summary() {
		Map<String, String> card = page().findSummaryCard(ctx.activeCptGroupName, "CPT");
		Assert.assertNotNull(card,
				"Saved CPT Group '" + ctx.activeCptGroupName + "' did not persist after reload.");
		Assert.assertEquals(card.get("badge"), "Saved",
				"Expected 'Saved' badge after reload, found: " + card.get("badge"));
		Assert.assertTrue(card.get("codes").contains(ctx.initialSavedCode),
				"Expected persisted CPT group to contain code " + ctx.initialSavedCode);
	}

	@When("the user selects Specialty {string} and creates a synthetic CPT Group with {int} CPT codes and MOD 1 selected")
	public void the_user_selects_specialty_and_creates_a_synthetic_cpt_group_with_cpt_codes_and_mod_1_selected(
			String specialty, int codeCount) {
		lockSpecialties(specialty);
		ctx.activeSpecialty = specialty;
		ctx.selectedModifier = "25";
		page().selectSpecialty(specialty);
		stageNewCptGroup(specialty, "STMod", codeCount, true, ctx.selectedModifier);
		submitAndVerifySaved("multi-code CPT group creation");
		reloadSpecialty(specialty);
	}

	@Then("all {int} CPT codes with selected modifier, price, and description should persist in Specialty Groups Summary")
	public void all_cpt_codes_with_selected_modifier_price_and_description_should_persist_in_specialty_groups_summary(
			int expectedCount) {
		Map<String, String> card = page().findSummaryCard(ctx.activeCptGroupName, "CPT");
		Assert.assertNotNull(card, "Multi-code CPT group '" + ctx.activeCptGroupName + "' not found after reload.");
		Assert.assertEquals(Integer.parseInt(card.get("codeCount")), expectedCount,
				"Expected " + expectedCount + " persisted CPT codes, found: " + card.get("codes"));
		Assert.assertTrue(card.get("text").contains(ctx.selectedModifier),
				"Expected MOD 1 value '" + ctx.selectedModifier + "' in card details. Card text: " + card.get("text"));
		Assert.assertEquals(card.get("badge"), "Saved",
				"Expected Saved badge on card, found: " + card.get("badge"));
	}

	@When("the user selects Specialty {string} and stages a new synthetic ICD Group with an ICD code")
	public void the_user_selects_specialty_and_stages_a_new_synthetic_icd_group_with_an_icd_code(String specialty) {
		lockSpecialties(specialty);
		ctx.activeSpecialty = specialty;
		page().selectSpecialty(specialty);
		ctx.summaryCountBefore = page().getSummaryGroupCount();
		stageNewIcdGroup(specialty, "STIcd", 1);
	}

	@Then("the ICD Group should appear staged with unsaved badge and banner")
	public void the_icd_group_should_appear_staged_with_unsaved_badge_and_banner() {
		Assert.assertFalse(page().isCodeModalOpen(), "ICD modal should close after staging.");
		Assert.assertTrue(page().isUnsavedBannerVisible(),
				"Expected unsaved staged changes banner after staging ICD group.");
		Map<String, String> card = page().findSummaryCard(ctx.activeIcdGroupName, "ICD");
		Assert.assertNotNull(card, "Staged ICD Group card '" + ctx.activeIcdGroupName + "' not found in Summary.");
		String badge = card.get("badge").toLowerCase(Locale.ROOT);
		Assert.assertTrue(badge.contains("new") && badge.contains("unsaved"),
				"Expected 'New (unsaved)' badge, found: " + card.get("badge"));
	}

	@Then("the created ICD Group should persist with Saved badge in Specialty Groups Summary")
	public void the_created_icd_group_should_persist_with_saved_badge_in_specialty_groups_summary() {
		Map<String, String> card = page().findSummaryCard(ctx.activeIcdGroupName, "ICD");
		Assert.assertNotNull(card, "Saved ICD Group '" + ctx.activeIcdGroupName + "' did not persist after reload.");
		Assert.assertEquals(card.get("badge"), "Saved",
				"Expected Saved badge on ICD card, found: " + card.get("badge"));
		Assert.assertTrue(card.get("codes").contains(ctx.initialSavedCode),
				"Expected ICD code '" + ctx.initialSavedCode + "' in persisted card.");
	}

	@When("the user selects Specialty {string} and stages both a new synthetic CPT Group and a new synthetic ICD Group")
	public void the_user_selects_specialty_and_stages_both_a_new_synthetic_cpt_group_and_a_new_synthetic_icd_group(
			String specialty) {
		lockSpecialties(specialty);
		ctx.activeSpecialty = specialty;
		page().selectSpecialty(specialty);
		ctx.summaryCountBefore = page().getSummaryGroupCount();
		stageNewCptGroup(specialty, "STBothC", 1, false, null);
		stageNewIcdGroup(specialty, "STBothI", 1);
	}

	@Then("both staged groups should appear in Summary and Existing dropdowns marked with asterisk")
	public void both_staged_groups_should_appear_in_summary_and_existing_dropdowns_marked_with_asterisk() {
		Assert.assertNotNull(page().findSummaryCard(ctx.activeCptGroupName, "CPT"),
				"Staged CPT group missing from Summary.");
		Assert.assertNotNull(page().findSummaryCard(ctx.activeIcdGroupName, "ICD"),
				"Staged ICD group missing from Summary.");
		List<String> cptOpts = page().readExistingGroupDropdownOptions("existingCptGroup");
		List<String> icdOpts = page().readExistingGroupDropdownOptions("existingIcdGroup");
		Assert.assertTrue(
				cptOpts.stream().anyMatch(o -> o.contains(ctx.activeCptGroupName) && o.contains("*")),
				"Expected staged CPT group with '*' in Existing CPT dropdown, found: " + cptOpts);
		Assert.assertTrue(
				icdOpts.stream().anyMatch(o -> o.contains(ctx.activeIcdGroupName) && o.contains("*")),
				"Expected staged ICD group with '*' in Existing ICD dropdown, found: " + icdOpts);
	}

	@Then("both groups should persist and Specialty Groups Summary count should increase by {int}")
	public void both_groups_should_persist_and_specialty_groups_summary_count_should_increase_by(int delta) {
		Assert.assertNotNull(page().findSummaryCard(ctx.activeCptGroupName, "CPT"),
				"Persisted CPT group missing after reload.");
		Assert.assertNotNull(page().findSummaryCard(ctx.activeIcdGroupName, "ICD"),
				"Persisted ICD group missing after reload.");
		Assert.assertEquals(page().getSummaryGroupCount(), ctx.summaryCountBefore + delta,
				"Expected Specialty Groups Summary count to increase by " + delta);
	}

	// =========================================================================
	// TC_07 - TC_11 (Modify Saved/Staged, Remove, Undo with Clear)
	// =========================================================================

	@Given("a saved synthetic CPT Group exists under Specialty {string}")
	public void a_saved_synthetic_cpt_group_exists_under_specialty(String specialty) {
		lockSpecialties(specialty);
		ctx.activeSpecialty = specialty;
		page().openFreshPage();
		page().selectSpecialty(specialty);
		stageNewCptGroup(specialty, "STSavedC", 1, false, null);
		submitAndVerifySaved("precondition CPT group save");
		reloadSpecialty(specialty);
		Assert.assertNotNull(page().findSummaryCard(ctx.activeCptGroupName, "CPT"),
				"Precondition saved CPT group not found after reload.");
	}

	@When("the user selects the saved CPT Group in Existing CPT Group Name, clicks Modify, adds another code with MOD 1, and submits")
	public void the_user_selects_the_saved_cpt_group_in_existing_cpt_group_name_clicks_modify_adds_another_code_with_mod_1_and_submits() {
		ctx.selectedModifier = "26";
		String picked = page().selectExistingGroup("existingCptGroup", ctx.activeCptGroupName);
		Assert.assertFalse(picked.isEmpty(), "Could not select existing CPT group '" + ctx.activeCptGroupName + "'.");
		page().clickModifyCptGroup();
		ctx.addedCode = page().selectNonEmptyCodeRowsInModal(1, true, ctx.selectedModifier);
		Assert.assertFalse(ctx.addedCode.isEmpty(), "Failed to add a second CPT code during Modify.");
		page().clickModalConfirmButton();
		submitAndVerifySaved("modifying CPT group");
	}

	@Then("the updated CPT Group codes and modifier should persist after reloading {string}")
	public void the_updated_cpt_group_codes_and_modifier_should_persist_after_reloading(String specialty) {
		reloadSpecialty(specialty);
		Map<String, String> card = page().findSummaryCard(ctx.activeCptGroupName, "CPT");
		Assert.assertNotNull(card, "Modified CPT group missing after reload.");
		Assert.assertEquals(Integer.parseInt(card.get("codeCount")), 2,
				"Expected 2 codes after Modify, found: " + card.get("codes"));
		Assert.assertTrue(card.get("codes").contains(ctx.addedCode),
				"Expected newly added code '" + ctx.addedCode + "' in persisted card: " + card.get("codes"));
		Assert.assertTrue(card.get("text").contains(ctx.selectedModifier),
				"Expected modifier '" + ctx.selectedModifier + "' persisted in card.");
	}

	@Given("a saved synthetic ICD Group exists under Specialty {string}")
	public void a_saved_synthetic_icd_group_exists_under_specialty(String specialty) {
		lockSpecialties(specialty);
		ctx.activeSpecialty = specialty;
		page().openFreshPage();
		page().selectSpecialty(specialty);
		stageNewIcdGroup(specialty, "STSavedI", 1);
		submitAndVerifySaved("precondition ICD group save");
		reloadSpecialty(specialty);
		Assert.assertNotNull(page().findSummaryCard(ctx.activeIcdGroupName, "ICD"),
				"Precondition saved ICD group not found after reload.");
	}

	@When("the user selects the saved ICD Group in Existing ICD Group Name, clicks Modify, adds another ICD code, and submits")
	public void the_user_selects_the_saved_icd_group_in_existing_icd_group_name_clicks_modify_adds_another_icd_code_and_submits() {
		String picked = page().selectExistingGroup("existingIcdGroup", ctx.activeIcdGroupName);
		Assert.assertFalse(picked.isEmpty(), "Could not select existing ICD group '" + ctx.activeIcdGroupName + "'.");
		page().clickModifyIcdGroup();
		ctx.addedCode = page().selectNonEmptyCodeRowsInModal(1, false, null);
		Assert.assertFalse(ctx.addedCode.isEmpty(), "Failed to add a second ICD code during Modify.");
		page().clickModalConfirmButton();
		submitAndVerifySaved("modifying ICD group");
	}

	@Then("the updated ICD Group codes should persist after reloading {string}")
	public void the_updated_icd_group_codes_should_persist_after_reloading(String specialty) {
		reloadSpecialty(specialty);
		Map<String, String> card = page().findSummaryCard(ctx.activeIcdGroupName, "ICD");
		Assert.assertNotNull(card, "Modified ICD group missing after reload.");
		Assert.assertEquals(Integer.parseInt(card.get("codeCount")), 2,
				"Expected 2 ICD codes after Modify, found: " + card.get("codes"));
		Assert.assertTrue(card.get("codes").contains(ctx.addedCode),
				"Expected added ICD code '" + ctx.addedCode + "' in card: " + card.get("codes"));
	}

	@When("the user selects Specialty {string} and stages a new synthetic CPT Group with {int} code")
	public void the_user_selects_specialty_and_stages_a_new_synthetic_cpt_group_with_code_count(String specialty,
			int codeCount) {
		lockSpecialties(specialty);
		ctx.activeSpecialty = specialty;
		page().selectSpecialty(specialty);
		stageNewCptGroup(specialty, "STStgM", codeCount, false, null);
	}

	@And("the user selects the staged CPT Group marked with asterisk in Existing CPT Group Name, modifies it to {int} codes, and submits")
	public void the_user_selects_the_staged_cpt_group_marked_with_asterisk_in_existing_cpt_group_name_modifies_it_to_codes_and_submits(
			int targetCodes) {
		String chosen = page().selectExistingGroup("existingCptGroup", ctx.activeCptGroupName);
		Assert.assertTrue(chosen.contains(ctx.activeCptGroupName) && chosen.contains("*"),
				"Expected staged CPT group with '*' in dropdown, selected: " + chosen);
		page().clickModifyCptGroup();
		int need = Math.max(1, targetCodes - page().getModalSelectedCount());
		ctx.addedCode = page().selectNonEmptyCodeRowsInModal(need, false, null);
		Assert.assertEquals(page().getModalSelectedCount(), targetCodes,
				"Expected " + targetCodes + " codes selected after modifying staged CPT group.");
		page().clickModalConfirmButton();
		submitAndVerifySaved("modifying staged CPT group");
	}

	@Then("the modified staged CPT Group with {int} codes should persist after reloading {string}")
	public void the_modified_staged_cpt_group_with_codes_should_persist_after_reloading(int expectedCount,
			String specialty) {
		reloadSpecialty(specialty);
		Map<String, String> card = page().findSummaryCard(ctx.activeCptGroupName, "CPT");
		Assert.assertNotNull(card, "Modified staged CPT group did not persist.");
		Assert.assertEquals(Integer.parseInt(card.get("codeCount")), expectedCount,
				"Expected " + expectedCount + " codes in persisted group, found: " + card.get("codes"));
	}

	@When("the user clicks Remove on the saved CPT Group card in Specialty Groups Summary")
	public void the_user_clicks_remove_on_the_saved_cpt_group_card_in_specialty_groups_summary() {
		boolean clicked = page().clickRemoveOnSummaryCard(ctx.activeCptGroupName, "CPT");
		Assert.assertTrue(clicked, "Failed to click Remove on saved CPT group '" + ctx.activeCptGroupName + "'.");
	}

	@Then("a removal staging toast and unsaved banner should appear and the card should disappear")
	public void a_removal_staging_toast_and_unsaved_banner_should_appear_and_the_card_should_disappear() {
		Assert.assertTrue(page().isUnsavedBannerVisible(),
				"Expected unsaved staged changes banner after clicking Remove.");
		Assert.assertNull(page().findSummaryCard(ctx.activeCptGroupName, "CPT"),
				"Removed CPT group card should disappear immediately from Summary.");
		Assert.assertTrue(page().getLastToast().toLowerCase(Locale.ROOT).contains("removed"),
				"Expected removal staging toast containing 'removed', got: " + page().getLastToast());
	}

	@Then("the removed CPT Group should no longer exist in Specialty Groups Summary")
	public void the_removed_cpt_group_should_no_longer_exist_in_specialty_groups_summary() {
		Assert.assertNull(page().findSummaryCard(ctx.activeCptGroupName, "CPT"),
				"Removed CPT group '" + ctx.activeCptGroupName + "' still exists after Submit & reload.");
	}

	@When("the user clicks Remove on the saved CPT Group and clicks Clear without submitting")
	public void the_user_clicks_remove_on_the_saved_cpt_group_and_clicks_clear_without_submitting() {
		Assert.assertTrue(page().clickRemoveOnSummaryCard(ctx.activeCptGroupName, "CPT"),
				"Could not remove saved CPT group.");
		page().clickClear();
	}

	@Then("the Specialty Template form should reset and reloading {string} should still display the saved CPT Group")
	public void the_specialty_template_form_should_reset_and_reloading_should_still_display_the_saved_cpt_group(
			String specialty) {
		Assert.assertTrue(page().getSelectedSpecialtyText().isEmpty(),
				"Expected Specialty selection to reset after Clear, found: " + page().getSelectedSpecialtyText());
		Assert.assertFalse(page().isUnsavedBannerVisible(),
				"Unsaved banner should disappear after Clear.");
		page().selectSpecialty(specialty);
		Assert.assertNotNull(page().findSummaryCard(ctx.activeCptGroupName, "CPT"),
				"Saved CPT group should still exist because Clear discarded staged removal without submitting.");
	}

	// =========================================================================
	// TC_12 - TC_19 (Exclusivity, Search, Alphabet, Pagination, Chips, Close, Nav, Switch)
	// =========================================================================

	@When("the user selects Specialty {string} and toggles Existing CPT and ICD Group selections")
	public void the_user_selects_specialty_and_toggles_existing_cpt_and_icd_group_selections(String specialty) {
		page().selectSpecialty(specialty);
		String cptPicked = page().selectExistingGroup("existingCptGroup", "");
		Assert.assertFalse(cptPicked.isEmpty(), "Expected at least one Existing CPT group under " + specialty);
		ctx.cptModifyEnabledWhenSelected = !page().isCptModifyButtonDisabled();
		ctx.newCptDisabledWhenExistingSelected = page().isInputDisabled(SpecialtyTemplatePage.NEW_CPT_GROUP_INPUT);
		ctx.addCptDisabledWhenExistingSelected = page().isAddCptButtonDisabled();
		page().clearExistingGroupSelection("existingCptGroup");
		ctx.newCptReEnabledAfterClear = !page().isInputDisabled(SpecialtyTemplatePage.NEW_CPT_GROUP_INPUT);

		String icdPicked = page().selectExistingGroup("existingIcdGroup", "");
		Assert.assertFalse(icdPicked.isEmpty(), "Expected at least one Existing ICD group under " + specialty);
		ctx.icdModifyEnabledWhenSelected = !page().isIcdModifyButtonDisabled();
		ctx.newIcdDisabledWhenExistingSelected = page().isInputDisabled(SpecialtyTemplatePage.NEW_ICD_GROUP_INPUT);
		ctx.addIcdDisabledWhenExistingSelected = page().isAddIcdButtonDisabled();
		page().clearExistingGroupSelection("existingIcdGroup");
		ctx.newIcdReEnabledAfterClear = !page().isInputDisabled(SpecialtyTemplatePage.NEW_ICD_GROUP_INPUT);
	}

	@Then("selecting an Existing group should enable Modify and disable New Group inputs, and clearing should restore them")
	public void selecting_an_existing_group_should_enable_modify_and_disable_new_group_inputs_and_clearing_should_restore_them() {
		Assert.assertTrue(ctx.cptModifyEnabledWhenSelected,
				"CPT Modify should be enabled when existing CPT group is selected.");
		Assert.assertTrue(ctx.newCptDisabledWhenExistingSelected,
				"New CPT Group input should be disabled when existing CPT group is selected.");
		Assert.assertTrue(ctx.addCptDisabledWhenExistingSelected,
				"Add CPT Code button should be disabled when existing CPT group is selected.");
		Assert.assertTrue(ctx.newCptReEnabledAfterClear,
				"New CPT Group input should re-enable after clearing existing CPT selection.");

		Assert.assertTrue(ctx.icdModifyEnabledWhenSelected,
				"ICD Modify should be enabled when existing ICD group is selected.");
		Assert.assertTrue(ctx.newIcdDisabledWhenExistingSelected,
				"New ICD Group input should be disabled when existing ICD group is selected.");
		Assert.assertTrue(ctx.addIcdDisabledWhenExistingSelected,
				"Add ICD Code button should be disabled when existing ICD group is selected.");
		Assert.assertTrue(ctx.newIcdReEnabledAfterClear,
				"New ICD Group input should re-enable after clearing existing ICD selection.");
	}

	@When("the user opens the CPT modal under {string} and searches by code {string}, resets, and searches by description {string}")
	public void the_user_opens_the_cpt_modal_under_and_searches_by_code_resets_and_searches_by_description(
			String specialty, String code, String descQuery) {
		ctx.searchedCode = code;
		ctx.searchedDescription = descQuery;
		page().selectSpecialty(specialty);
		page().enterNewCptGroupName(page().generateSyntheticGroupName("STSrch"));
		page().clickAddCptCodeExpectingModal();

		page().searchInModal(code);
		ctx.modalCodeSearchResults = page().getModalVisibleCodes();

		page().resetModalSearch();
		ctx.modalResetResults = page().getModalVisibleCodes();

		page().searchInModal(descQuery);
		ctx.modalDescSearchText = page().getModalText();
		page().closeModalViaCloseButton();
	}

	@Then("matching rows should display for code and description searches and Reset should restore the full list")
	public void matching_rows_should_display_for_code_and_description_searches_and_reset_should_restore_the_full_list() {
		Assert.assertTrue(
				ctx.modalCodeSearchResults.stream().anyMatch(c -> c.equalsIgnoreCase(ctx.searchedCode)),
				"Expected code search to return '" + ctx.searchedCode + "', got: " + ctx.modalCodeSearchResults);
		Assert.assertTrue(ctx.modalResetResults.size() >= 5,
				"Expected Reset to restore full paginated list (>=5 rows), got: " + ctx.modalResetResults.size());
		Assert.assertTrue(
				ctx.modalDescSearchText.toLowerCase(Locale.ROOT).contains(ctx.searchedDescription.toLowerCase(Locale.ROOT)),
				"Expected description search for '" + ctx.searchedDescription + "' to return matching rows.");
	}

	@When("the user opens the CPT modal under {string} and clicks alphabet filter {string} then {string}")
	public void the_user_opens_the_cpt_modal_under_and_clicks_alphabet_filter_then(String specialty, String letter,
			String allLabel) {
		page().selectSpecialty(specialty);
		page().enterNewCptGroupName(page().generateSyntheticGroupName("STAlph"));
		page().clickAddCptCodeExpectingModal();
		page().clickModalAlphabetFilter(letter);
		ctx.alphabetFilteredCodes = page().getModalVisibleCodes();
		page().clickModalAlphabetFilter(allLabel);
		ctx.alphabetAllCodes = page().getModalVisibleCodes();
		page().closeModalViaCloseButton();
	}

	@Then("letter {string} should filter matching entries and {string} should restore the complete dataset")
	public void letter_should_filter_matching_entries_and_should_restore_the_complete_dataset(String letter,
			String allLabel) {
		Assert.assertFalse(ctx.alphabetFilteredCodes.isEmpty(),
				"Alphabet filter '" + letter + "' returned no rows.");
		Assert.assertTrue(ctx.alphabetAllCodes.size() >= 8,
				"Clicking '" + allLabel + "' did not restore the full code page (rows: "
						+ ctx.alphabetAllCodes.size() + ").");
	}

	@When("the user opens the CPT modal under {string} and navigates across page 2, next, last page, and previous")
	public void the_user_opens_the_cpt_modal_under_and_navigates_across_page_2_next_last_page_and_previous(
			String specialty) {
		page().selectSpecialty(specialty);
		page().enterNewCptGroupName(page().generateSyntheticGroupName("STPag"));
		page().clickAddCptCodeExpectingModal();

		page().goToModalPageNumber("2");
		ctx.page2Active = page().getModalActivePage();
		ctx.page2Text = page().getModalText();
		ctx.page2Codes = page().getModalVisibleCodes();

		page().goToNextModalPageIfAvailable();
		ctx.page3Active = page().getModalActivePage();

		ctx.lastPageNum = page().getModalLastPageNumber();
		page().goToModalPageNumber(ctx.lastPageNum);
		ctx.lastPageNextDisabled = page().isModalNextDisabled();

		page().goToPrevModalPageIfAvailable();
		ctx.afterPrevActive = page().getModalActivePage();
		page().closeModalViaCloseButton();
	}

	@Then("each page should display the corresponding 10-row slice with accurate range text and pagination button states")
	public void each_page_should_display_the_corresponding_10_row_slice_with_accurate_range_text_and_pagination_button_states() {
		Assert.assertEquals(ctx.page2Active, "2", "Active page should be 2.");
		Assert.assertEquals(ctx.page2Codes.size(), 10, "Page 2 should display 10 CPT rows.");
		Assert.assertTrue(
				ctx.page2Text.contains("11-20") || ctx.page2Text.contains("11 - 20") || ctx.page2Text.contains("11–20"),
				"Expected range text 11-20 on page 2.");
		Assert.assertEquals(ctx.page3Active, "3", "Next button from page 2 should land on page 3.");
		Assert.assertTrue(ctx.lastPageNextDisabled,
				"Next pagination button should be disabled on last page (" + ctx.lastPageNum + ").");
		Assert.assertEquals(Integer.parseInt(ctx.afterPrevActive), Integer.parseInt(ctx.lastPageNum) - 1,
				"Previous button from last page should navigate to page " + (Integer.parseInt(ctx.lastPageNum) - 1));
	}

	@When("the user opens the CPT modal under {string}, selects {int} codes, and removes {int} chip using its x icon")
	public void the_user_opens_the_cpt_modal_under_selects_codes_and_removes_chip_using_its_x_icon(String specialty,
			int pickCount, int removeCount) {
		page().selectSpecialty(specialty);
		page().enterNewCptGroupName(page().generateSyntheticGroupName("STChip"));
		page().clickAddCptCodeExpectingModal();
		page().selectNonEmptyCodeRowsInModal(pickCount, false, null);
		Assert.assertEquals(page().getModalSelectedCount(), pickCount, "Expected " + pickCount + " codes selected.");
		for (int i = 0; i < removeCount; i++) {
			ctx.removedChipCode = page().removeFirstSelectedChipInModal();
		}
		ctx.removedChipStillChecked = page().isCodeCheckedInModal(ctx.removedChipCode);
		ctx.modalSelectedCountSnapshot = page().getModalSelectedCount();
		page().closeModalViaCloseButton();
	}

	@Then("the chip should be removed, checkbox unchecked, and counter updated to {string}")
	public void the_chip_should_be_removed_checkbox_unchecked_and_counter_updated_to(String expectedCounter) {
		Assert.assertFalse(ctx.removedChipCode.isEmpty(), "No chip was removed.");
		Assert.assertFalse(ctx.removedChipStillChecked,
				"Checkbox for removed chip '" + ctx.removedChipCode + "' should be unchecked.");
		Assert.assertEquals("Selected: " + ctx.modalSelectedCountSnapshot + " / 30", expectedCounter,
				"Modal selected counter mismatch after chip removal.");
	}

	@When("the user selects {string}, enters a new CPT Group name, opens the modal, selects a code, and clicks Close")
	public void the_user_selects_enters_a_new_cpt_group_name_opens_the_modal_selects_a_code_and_clicks_close(
			String specialty) {
		page().selectSpecialty(specialty);
		ctx.activeCptGroupName = page().generateSyntheticGroupName("STCls");
		page().enterNewCptGroupName(ctx.activeCptGroupName);
		page().clickAddCptCodeExpectingModal();
		page().selectNonEmptyCodeRowsInModal(1, false, null);
		page().closeModalViaCloseButton();
	}

	@Then("the modal should close without staging, no unsaved banner should appear, and the entered group name should remain")
	public void the_modal_should_close_without_staging_no_unsaved_banner_should_appear_and_the_entered_group_name_should_remain() {
		Assert.assertFalse(page().isCodeModalOpen(), "Modal should be closed.");
		Assert.assertFalse(page().isUnsavedBannerVisible(),
				"Unsaved banner must not appear when closing without staging.");
		Assert.assertNull(page().findSummaryCard(ctx.activeCptGroupName, "CPT"),
				"Group should not be staged after clicking Close.");
		Assert.assertEquals(page().getInputValue(SpecialtyTemplatePage.NEW_CPT_GROUP_INPUT), ctx.activeCptGroupName,
				"Entered group name should remain intact in input after closing modal.");
	}

	@When("the user clicks Back and then reopens Specialty Template and clicks Cancel")
	public void the_user_clicks_back_and_then_reopens_specialty_template_and_clicks_cancel() {
		page().clickBack();
		ctx.urlAfterBack = page().getCurrentUrl();
		page().openFreshPage();
		page().clickCancel();
		ctx.urlAfterCancel = page().getCurrentUrl();
	}

	@Then("both Back and Cancel should navigate cleanly back to the Practice Dashboard")
	public void both_back_and_cancel_should_navigate_cleanly_back_to_the_practice_dashboard() {
		Assert.assertTrue(ctx.urlAfterBack.toLowerCase(Locale.ROOT).contains("officemanager-home"),
				"Back button did not navigate to Practice Dashboard. URL: " + ctx.urlAfterBack);
		Assert.assertTrue(ctx.urlAfterCancel.toLowerCase(Locale.ROOT).contains("officemanager-home"),
				"Cancel button did not navigate to Practice Dashboard. URL: " + ctx.urlAfterCancel);
	}

	@When("the user switches from {string} to {string} and back to {string}")
	public void the_user_switches_from_to_and_back_to(String spec1, String spec2, String spec3) {
		ctx.switchSpec1 = spec1;
		ctx.switchSpec2 = spec2;
		page().selectSpecialty(spec1);
		ctx.spec1CountFirst = page().getSummaryGroupCount();
		page().selectSpecialty(spec2);
		ctx.spec2Count = page().getSummaryGroupCount();
		page().selectSpecialty(spec3);
		ctx.spec1CountSecond = page().getSummaryGroupCount();
	}

	@Then("each specialty should display only its own groups without stale data leaking across specialties")
	public void each_specialty_should_display_only_its_own_groups_without_stale_data_leaking_across_specialties() {
		Assert.assertEquals(ctx.spec1CountFirst, 0,
				"Expected 0 saved groups for " + ctx.switchSpec1 + " initially.");
		Assert.assertTrue(ctx.spec2Count >= 1,
				"Expected saved groups for " + ctx.switchSpec2 + ", found: " + ctx.spec2Count);
		Assert.assertEquals(ctx.spec1CountSecond, 0,
				"Stale " + ctx.switchSpec2 + " groups leaked when switching back to " + ctx.switchSpec1
						+ "! Count: " + ctx.spec1CountSecond);
	}

	// =========================================================================
	// TC_20 - TC_31 (Negative Validations, XSS, Empty States, 500 Error)
	// =========================================================================

	@When("the user clicks Submit on Specialty Template without selecting a Specialty")
	public void the_user_clicks_submit_on_specialty_template_without_selecting_a_specialty() {
		page().clickSubmit();
	}

	@Then("submission should be blocked with a validation message prompting to select a Specialty")
	public void submission_should_be_blocked_with_a_validation_message_prompting_to_select_a_specialty() {
		List<String> errs = page().getAllVisibleFieldErrors();
		String combined = String.join(" | ", errs) + " " + page().getLastToast();
		Assert.assertFalse(page().isSavedAlertVisible(),
				"Submission should be blocked when Specialty is not selected.");
		Assert.assertTrue(combined.toLowerCase(Locale.ROOT).contains("specialty"),
				"Expected Specialty required validation message, found: " + combined);
	}

	@When("the user selects {string}, enters whitespace {string} in New CPT Group Name, and clicks Add CPT Code")
	public void the_user_selects_enters_whitespace_in_new_cpt_group_name_and_clicks_add_cpt_code(String specialty,
			String whitespace) {
		page().selectSpecialty(specialty);
		page().enterNewCptGroupName(whitespace);
		page().clickAddCptCodeCapturingWarning();
	}

	@Then("the CPT modal should not open and a validation warning for CPT Group Name should be displayed")
	public void the_cpt_modal_should_not_open_and_a_validation_warning_for_cpt_group_name_should_be_displayed() {
		Assert.assertFalse(page().isCodeModalOpen(),
				"CPT modal must not open when New CPT Group Name is empty/whitespace.");
		Assert.assertTrue(page().getLastToast().toLowerCase(Locale.ROOT).contains("cpt group"),
				"Expected warning toast for New CPT Group Name, got: " + page().getLastToast());
	}

	@When("the user selects {string}, enters whitespace {string} in New ICD Group Name, and clicks Add ICD Code")
	public void the_user_selects_enters_whitespace_in_new_icd_group_name_and_clicks_add_icd_code(String specialty,
			String whitespace) {
		page().selectSpecialty(specialty);
		page().enterNewIcdGroupName(whitespace);
		page().clickAddIcdCodeCapturingWarning();
	}

	@Then("the ICD modal should not open and a validation warning for ICD Group Name should be displayed")
	public void the_icd_modal_should_not_open_and_a_validation_warning_for_icd_group_name_should_be_displayed() {
		Assert.assertFalse(page().isCodeModalOpen(),
				"ICD modal must not open when New ICD Group Name is empty/whitespace.");
		Assert.assertTrue(page().getLastToast().toLowerCase(Locale.ROOT).contains("icd group"),
				"Expected warning toast for New ICD Group Name, got: " + page().getLastToast());
	}

	@When("the user opens the CPT modal under {string} and clicks Add CPT Codes with 0 codes selected")
	public void the_user_opens_the_cpt_modal_under_and_clicks_add_cpt_codes_with_0_codes_selected(String specialty) {
		page().selectSpecialty(specialty);
		ctx.activeCptGroupName = page().generateSyntheticGroupName("STZero");
		page().enterNewCptGroupName(ctx.activeCptGroupName);
		page().clickAddCptCodeExpectingModal();
		Assert.assertEquals(page().getModalSelectedCount(), 0, "Expected 0 codes selected initially.");
		page().clickModalConfirmButton();
	}

	@Then("staging an empty group should be blocked with a validation warning")
	public void staging_an_empty_group_should_be_blocked_with_a_validation_warning() {
		String toast = page().getLastToast();
		boolean stillOpen = page().isCodeModalOpen();
		if (stillOpen) {
			page().closeModalViaCloseButton();
		}
		Assert.assertTrue(stillOpen,
				"Modal should remain open when attempting to stage 0 CPT codes. Toast: " + toast);
		Assert.assertTrue(toast.toLowerCase(Locale.ROOT).contains("select at least one"),
				"Expected validation warning prompting to select at least one code, got: " + toast);
		Assert.assertNull(page().findSummaryCard(ctx.activeCptGroupName, "CPT"),
				"Empty group with 0 codes must not be staged into Summary.");
	}

	@When("the user selects {string} and attempts to create duplicate CPT group {string}, case-variant {string}, and duplicate ICD group {string}")
	public void the_user_selects_and_attempts_to_create_duplicate_cpt_group_case_variant_and_duplicate_icd_group(
			String specialty, String dupCpt, String caseVariantCpt, String dupIcd) {
		page().selectSpecialty(specialty);

		page().enterNewCptGroupName(dupCpt);
		page().clickAddCptCodeCapturingWarning();
		ctx.duplicateCptToast = page().getLastToast();
		if (page().isCodeModalOpen()) {
			ctx.duplicateModalOpened = true;
			page().closeModalViaCloseButton();
		}

		page().enterNewCptGroupName(caseVariantCpt);
		page().clickAddCptCodeCapturingWarning();
		ctx.duplicateCaseToast = page().getLastToast();
		if (page().isCodeModalOpen()) {
			ctx.duplicateModalOpened = true;
			page().closeModalViaCloseButton();
		}

		page().enterNewIcdGroupName(dupIcd);
		page().clickAddIcdCodeCapturingWarning();
		ctx.duplicateIcdToast = page().getLastToast();
		if (page().isCodeModalOpen()) {
			ctx.duplicateModalOpened = true;
			page().closeModalViaCloseButton();
		}
	}

	@Then("duplicate group creation should be prevented with clear duplicate validation warnings")
	public void duplicate_group_creation_should_be_prevented_with_clear_duplicate_validation_warnings() {
		Assert.assertFalse(ctx.duplicateModalOpened,
				"APP BUG (TC_24): Modal opened for duplicate CPT/ICD group name!");
		Assert.assertTrue(ctx.duplicateCptToast.toLowerCase(Locale.ROOT).contains("already exists"),
				"Expected duplicate CPT warning, got: " + ctx.duplicateCptToast);
		Assert.assertTrue(ctx.duplicateCaseToast.toLowerCase(Locale.ROOT).contains("already exists"),
				"Expected case-insensitive duplicate CPT warning, got: " + ctx.duplicateCaseToast);
		Assert.assertTrue(ctx.duplicateIcdToast.toLowerCase(Locale.ROOT).contains("already exists"),
				"Expected duplicate ICD warning, got: " + ctx.duplicateIcdToast);
	}

	@When("the user selects {string} and clicks Submit with no staged changes")
	public void the_user_selects_and_clicks_submit_with_no_staged_changes(String specialty) {
		lockSpecialties(specialty);
		ctx.activeSpecialty = specialty;
		page().selectSpecialty(specialty);
		ctx.summaryCountBefore = page().getSummaryGroupCount();
		page().clickSubmit();
	}

	@Then("the system should handle no-op submit gracefully without losing any existing saved groups")
	public void the_system_should_handle_no_op_submit_gracefully_without_losing_any_existing_saved_groups() {
		reloadSpecialty(ctx.activeSpecialty);
		Assert.assertEquals(page().getSummaryGroupCount(), ctx.summaryCountBefore,
				"Existing saved groups count changed after no-op Submit!");
	}

	@When("the user selects {string} and enters {string} in New CPT Group Name and stages a code")
	public void the_user_selects_and_enters_in_new_cpt_group_name_and_stages_a_code(String specialty, String payload) {
		ctx.activeSpecialty = specialty;
		ctx.activeCptGroupName = payload;
		page().selectSpecialty(specialty);
		page().enterNewCptGroupName(payload);
		page().clickAddCptCodeCapturingWarning();
		if (page().isCodeModalOpen()) {
			page().selectNonEmptyCodeRowsInModal(1, false, null);
			page().clickModalConfirmButton();
			ctx.alertFiredOnXss = page().isAlertPresent();
			Map<String, String> card = page().findSummaryCard(payload, "CPT");
			ctx.xssCardText = card != null ? card.get("title") : "";
			page().clickClear();
		} else {
			ctx.xssGroupRejected = true;
			ctx.alertFiredOnXss = page().isAlertPresent();
		}
	}

	@Then("no script should execute and the group name should be safely escaped or rejected")
	public void no_script_should_execute_and_the_group_name_should_be_safely_escaped_or_rejected() {
		Assert.assertFalse(ctx.alertFiredOnXss,
				"SECURITY BUG (TC_26): XSS script executed via browser alert!");
		Assert.assertTrue(ctx.xssGroupRejected || ctx.xssCardText.contains("<script>"),
				"Expected XSS payload to be either rejected or rendered literally as escaped text. Rejected="
						+ ctx.xssGroupRejected + ", cardText=" + ctx.xssCardText);
	}

	@When("the user searches for non-existent specialty {string} in the Specialties dropdown")
	public void the_user_searches_for_non_existent_specialty_in_the_specialties_dropdown(String invalidQuery) {
		ctx.searchedSpecialtyResults = page().searchSpecialtyOptions(invalidQuery);
		ctx.dropdownEmptyShown = page().isOpenDropdownShowingEmptyState();
	}

	@Then("the Specialties dropdown should display a clean empty state without errors")
	public void the_specialties_dropdown_should_display_a_clean_empty_state_without_errors() {
		Assert.assertTrue(ctx.searchedSpecialtyResults.isEmpty(),
				"Expected 0 matching specialties for invalid query, found: " + ctx.searchedSpecialtyResults);
		Assert.assertTrue(ctx.dropdownEmptyShown,
				"Expected Ant Design empty state ('No data') in Specialties dropdown.");
	}

	@When("the user opens the CPT modal under {string} and searches for non-existent code {string}")
	public void the_user_opens_the_cpt_modal_under_and_searches_for_non_existent_code(String specialty,
			String invalidCode) {
		page().selectSpecialty(specialty);
		page().enterNewCptGroupName(page().generateSyntheticGroupName("STNoCd"));
		page().clickAddCptCodeExpectingModal();
		page().searchInModal(invalidCode);
		ctx.modalCodeSearchResults = page().getModalVisibleCodes();
		ctx.modalEmptyShown = page().getModalText().toLowerCase(Locale.ROOT).contains("no data");
		page().resetModalSearch();
		ctx.modalResetCountAfterEmpty = page().getModalVisibleCodes().size();
		page().closeModalViaCloseButton();
	}

	@Then("the modal table should display an empty state and Reset should restore the code list")
	public void the_modal_table_should_display_an_empty_state_and_reset_should_restore_the_code_list() {
		Assert.assertTrue(ctx.modalCodeSearchResults.isEmpty(),
				"Expected 0 table rows for non-existent code search, found: " + ctx.modalCodeSearchResults);
		Assert.assertTrue(ctx.modalEmptyShown,
				"Expected 'No data' empty state inside CPT modal table.");
		Assert.assertTrue(ctx.modalResetCountAfterEmpty >= 5,
				"Reset did not restore full CPT list after empty search (rows: " + ctx.modalResetCountAfterEmpty + ").");
	}

	@When("the user opens the saved CPT Group in Modify, deselects all codes, and attempts to confirm")
	public void the_user_opens_the_saved_cpt_group_in_modify_deselects_all_codes_and_attempts_to_confirm() {
		page().selectExistingGroup("existingCptGroup", ctx.activeCptGroupName);
		page().clickModifyCptGroup();
		page().deselectAllChipsInModal();
		Assert.assertEquals(page().getModalSelectedCount(), 0,
				"Expected 0 selected codes after deselecting all chips.");
		page().clickModalConfirmButton();
	}

	@Then("confirming a group with 0 codes should be prevented with a validation warning")
	public void confirming_a_group_with_0_codes_should_be_prevented_with_a_validation_warning() {
		boolean stillOpen = page().isCodeModalOpen();
		String toast = page().getLastToast();
		if (stillOpen) {
			page().closeModalViaCloseButton();
		}
		Assert.assertTrue(stillOpen,
				"Modal should remain open when attempting to confirm 0 codes in Modify. Toast: " + toast);
		Assert.assertTrue(toast.toLowerCase(Locale.ROOT).contains("select at least one"),
				"Expected Modify 0-code validation warning, got: " + toast);
	}

	@When("the user selects {string} and leaves Existing CPT and ICD Group dropdowns unselected")
	public void the_user_selects_and_leaves_existing_cpt_and_icd_group_dropdowns_unselected(String specialty) {
		page().selectSpecialty(specialty);
	}

	@Then("both CPT and ICD Modify buttons should remain disabled and open no modal")
	public void both_cpt_and_icd_modify_buttons_should_remain_disabled_and_open_no_modal() {
		Assert.assertTrue(page().isCptModifyButtonDisabled(),
				"CPT Modify button must remain disabled when no Existing CPT group is selected.");
		Assert.assertTrue(page().isIcdModifyButtonDisabled(),
				"ICD Modify button must remain disabled when no Existing ICD group is selected.");
		Assert.assertFalse(page().isCodeModalOpen(), "No modal should open.");
	}

	@When("the user selects {string}, stages a synthetic CPT Group, simulates a 500 API error, and clicks Submit")
	public void the_user_selects_stages_a_synthetic_cpt_group_simulates_a_500_api_error_and_clicks_submit(
			String specialty) {
		ctx.activeSpecialty = specialty;
		page().selectSpecialty(specialty);
		ctx.activeCptGroupName = page().generateSyntheticGroupName("ST500");
		page().enterNewCptGroupName(ctx.activeCptGroupName);
		page().clickAddCptCodeExpectingModal();
		page().selectNonEmptyCodeRowsInModal(1, false, null);
		page().clickModalConfirmButton();

		page().injectSimulated500OnSaveRequests();
		try {
			page().clickSubmit();
		} finally {
			page().restoreNetworkHooks();
		}
	}

	@Then("an error notification should appear, no success toast should show, and staged changes should remain intact in UI")
	public void an_error_notification_should_appear_no_success_toast_should_show_and_staged_changes_should_remain_intact_in_ui() {
		Assert.assertFalse(page().isSavedAlertVisible(),
				"Success alert must NOT display when Submit API returns HTTP 500.");
		Assert.assertFalse(page().isSavedSuccessDisplayed(),
				"Success toast must NOT appear on HTTP 500 failure. Toast: " + page().getLastToast());
		Assert.assertTrue(page().isErrorToastOrAlertDisplayed(),
				"Expected an error notification/toast when Submit API returns HTTP 500. Captured toast: "
						+ page().getLastToast());
		Assert.assertNotNull(page().findSummaryCard(ctx.activeCptGroupName, "CPT"),
				"Staged CPT group should remain intact in UI after a failed 500 Submit.");
	}

	// =========================================================================
	// TC_32 - TC_44 (Boundaries, Concurrency, Edge Cases & High Volume)
	// =========================================================================

	@When("the user opens the CPT modal under {string}, selects {int} codes across pages, and attempts to select a 31st code")
	public void the_user_opens_the_cpt_modal_under_selects_codes_across_pages_and_attempts_to_select_a_31st_code(
			String specialty, int maxLimit) {
		page().selectSpecialty(specialty);
		page().enterNewCptGroupName(page().generateSyntheticGroupName("STMax"));
		page().clickAddCptCodeExpectingModal();
		int reached = page().selectMultipleNonEmptyCodesAcrossPages(maxLimit);
		Assert.assertEquals(reached, maxLimit, "Failed to reach " + maxLimit + " selected codes.");
		ctx.select31stSucceeded = page().attemptSelectOneMoreUncheckedRowInModal();
		ctx.modalSelectedCountSnapshot = page().getModalSelectedCount();
		page().closeModalViaCloseButton();
	}

	@Then("the counter should stay at {string} and the 31st code selection should be blocked")
	public void the_counter_should_stay_at_and_the_31st_code_selection_should_be_blocked(String expectedCounter) {
		Assert.assertFalse(ctx.select31stSucceeded,
				"APP BUG (TC_32): 31st CPT code was selectable beyond the 30-code limit!");
		Assert.assertEquals("Selected: " + ctx.modalSelectedCountSnapshot + " / 30", expectedCounter,
				"Counter should remain locked at " + expectedCounter);
	}

	@When("the user reaches {string} in the CPT modal under {string}, removes {int} code via chip, and selects a different code")
	public void the_user_reaches_in_the_cpt_modal_under_removes_code_via_chip_and_selects_a_different_code(
			String limitText, String specialty, int removeCount) {
		page().selectSpecialty(specialty);
		page().enterNewCptGroupName(page().generateSyntheticGroupName("STRec"));
		page().clickAddCptCodeExpectingModal();
		int reached = page().selectMultipleNonEmptyCodesAcrossPages(30);
		Assert.assertEquals("Selected: " + reached + " / 30", limitText, "Failed to reach 30/30 limit.");
		for (int i = 0; i < removeCount; i++) {
			page().removeFirstSelectedChipInModal();
		}
		ctx.countAfterRemove1 = page().getModalSelectedCount();
		page().attemptSelectOneMoreUncheckedRowInModal();
		ctx.countAfterAddDifferent = page().getModalSelectedCount();
		page().closeModalViaCloseButton();
	}

	@Then("the counter should drop to {string} and return to {string} with the new code selected")
	public void the_counter_should_drop_to_and_return_to_with_the_new_code_selected(String expectedDropped,
			String expectedRecovered) {
		Assert.assertEquals("Selected: " + ctx.countAfterRemove1 + " / 30", expectedDropped,
				"Counter should drop to " + expectedDropped + " after removing 1 chip.");
		Assert.assertEquals("Selected: " + ctx.countAfterAddDifferent + " / 30", expectedRecovered,
				"Counter should return to " + expectedRecovered + " after selecting a replacement code.");
	}

	@When("the user opens the CPT modal under {string} and selects codes across Page 1, Page 2, Search, and Alphabet filter {string}")
	public void the_user_opens_the_cpt_modal_under_and_selects_codes_across_page_1_page_2_search_and_alphabet_filter(
			String specialty, String letter) {
		ctx.activeSpecialty = specialty;
		page().selectSpecialty(specialty);
		ctx.activeCptGroupName = page().generateSyntheticGroupName("STPrs");
		page().enterNewCptGroupName(ctx.activeCptGroupName);
		page().clickAddCptCodeExpectingModal();

		page().selectNonEmptyCodeRowsInModal(2, false, null);
		page().goToModalPageNumber("2");
		page().selectNonEmptyCodeRowsInModal(1, false, null);
		page().searchInModal("29405");
		if (!page().selectCodeRowInModal("29405", null)) {
			page().selectNonEmptyCodeRowsInModal(1, false, null);
		}
		page().resetModalSearch();
		page().clickModalAlphabetFilter(letter);
		page().selectNonEmptyCodeRowsInModal(1, false, null);

		ctx.persistedStage5ChipsCount = page().getModalSelectedCount();
		page().clickModalConfirmButton();
	}

	@Then("all {int} selected codes should persist as chips and stage cleanly into the CPT Group")
	public void all_selected_codes_should_persist_as_chips_and_stage_cleanly_into_the_cpt_group(int expectedCount) {
		Assert.assertEquals(ctx.persistedStage5ChipsCount, expectedCount,
				"Expected " + expectedCount + " codes to persist across pagination, search, and alphabet filter.");
		Map<String, String> card = page().findSummaryCard(ctx.activeCptGroupName, "CPT");
		Assert.assertNotNull(card, "Staged CPT group card missing in Summary.");
		Assert.assertEquals(Integer.parseInt(card.get("codeCount")), expectedCount,
				"Expected all " + expectedCount + " codes staged inside Summary card.");
	}

	@When("the user selects {string} and tests 1-character and 150-character strings in New CPT Group Name")
	public void the_user_selects_and_tests_1_character_and_150_character_strings_in_new_cpt_group_name(
			String specialty) {
		page().selectSpecialty(specialty);
		page().enterNewCptGroupName("A");
		ctx.oneCharInputVal = page().getInputValue(SpecialtyTemplatePage.NEW_CPT_GROUP_INPUT);

		StringBuilder sb = new StringBuilder();
		for (int i = 0; i < 150; i++) {
			sb.append('X');
		}
		page().enterNewCptGroupName(sb.toString());
		ctx.long150InputVal = page().getInputValue(SpecialtyTemplatePage.NEW_CPT_GROUP_INPUT);
	}

	@Then("1-character input should be accepted and 150-character input should be truncated at maxlength 100 without layout breakage")
	public void character_input_should_be_accepted_and_150_character_input_should_be_truncated_at_maxlength_100_without_layout_breakage() {
		Assert.assertEquals(ctx.oneCharInputVal, "A", "1-character group name should be accepted.");
		Assert.assertEquals(ctx.long150InputVal.length(), 100,
				"150-character group name should be truncated cleanly at maxlength=100, actual length: "
						+ ctx.long150InputVal.length());
	}

	@When("the user selects {string} and enters {string} in New CPT Group Name, then tests {string} under {string}")
	public void the_user_selects_and_enters_in_new_cpt_group_name_then_tests_under(String dupSpecialty,
			String paddedDup, String paddedNewBase, String cleanSpecialty) {
		lockSpecialties(cleanSpecialty);
		page().selectSpecialty(dupSpecialty);
		page().enterNewCptGroupName(paddedDup);
		page().clickAddCptCodeCapturingWarning();
		ctx.paddedDupToast = page().getLastToast();
		if (page().isCodeModalOpen()) {
			ctx.paddedDupModalOpened = true;
			page().closeModalViaCloseButton();
		}

		ctx.activeSpecialty = cleanSpecialty;
		reloadSpecialty(cleanSpecialty);
		String uniqueSuffix = page().generateSyntheticGroupName("Tr").replaceAll("[^A-Za-z0-9]", "");
		ctx.trimmedGroupName = paddedNewBase.trim() + uniqueSuffix;
		trackForCleanup(cleanSpecialty, "CPT", ctx.trimmedGroupName);
		page().enterNewCptGroupName("  " + ctx.trimmedGroupName + "  ");
		page().clickAddCptCodeExpectingModal();
		page().selectNonEmptyCodeRowsInModal(1, false, null);
		page().clickModalConfirmButton();
		submitAndVerifySaved("trimmed CPT group save");
		reloadSpecialty(cleanSpecialty);
	}

	@Then("whitespace-padded duplicate {string} should be caught as duplicate and trimmed new group should save cleanly")
	public void whitespace_padded_duplicate_should_be_caught_as_duplicate_and_trimmed_new_group_should_save_cleanly(
			String paddedDup) {
		Assert.assertFalse(ctx.paddedDupModalOpened,
				"APP BUG (TC_36): Whitespace-padded duplicate '" + paddedDup + "' bypassed duplicate check!");
		Assert.assertTrue(ctx.paddedDupToast.toLowerCase(Locale.ROOT).contains("already exists"),
				"Expected duplicate warning for '" + paddedDup + "', got: " + ctx.paddedDupToast);
		Map<String, String> card = page().findSummaryCard(ctx.trimmedGroupName, "CPT");
		Assert.assertNotNull(card,
				"Trimmed CPT group '" + ctx.trimmedGroupName + "' did not persist cleanly after reload.");
		Assert.assertEquals(card.get("title"), ctx.trimmedGroupName,
				"Group name should be trimmed without leading/trailing whitespace.");
	}

	@When("the user selects {string}, stages a synthetic CPT Group, and rapidly double-clicks Submit")
	public void the_user_selects_stages_a_synthetic_cpt_group_and_rapidly_double_clicks_submit(String specialty) {
		lockSpecialties(specialty);
		ctx.activeSpecialty = specialty;
		page().selectSpecialty(specialty);
		stageNewCptGroup(specialty, "STDbl", 1, false, null);
		page().rapidDoubleClickSubmit();
	}

	@Then("only a single saved group should persist and no duplicate stacked success toasts should appear")
	public void only_a_single_saved_group_should_persist_and_no_duplicate_stacked_success_toasts_should_appear() {
		int toastCount = page().getLastSuccessToastCount();
		reloadSpecialty(ctx.activeSpecialty);
		Assert.assertNotNull(page().findSummaryCard(ctx.activeCptGroupName, "CPT"),
				"Double-clicked CPT group failed to persist.");
		Assert.assertTrue(toastCount <= 1,
				"APP BUG (TC_37): Rapid double-click on Submit produced " + toastCount
						+ " stacked duplicate success toasts (Submit button was not debounced/disabled while saving).");
	}

	@When("the user selects {string}, stages a synthetic CPT Group, and switches Specialty to {string}")
	public void the_user_selects_stages_a_synthetic_cpt_group_and_switches_specialty_to(String firstSpec,
			String secondSpec) {
		ctx.switchFromSpecialty = firstSpec;
		ctx.switchToSpecialty = secondSpec;
		page().selectSpecialty(firstSpec);
		ctx.activeCptGroupName = page().generateSyntheticGroupName("STSwt");
		page().enterNewCptGroupName(ctx.activeCptGroupName);
		page().clickAddCptCodeExpectingModal();
		page().selectNonEmptyCodeRowsInModal(1, false, null);
		page().clickModalConfirmButton();

		// Switch without auto-confirming so we inspect the discard confirmation modal first
		page().selectSpecialty(secondSpec, false);
		ctx.discardModalAppeared = page().isConfirmDiscardModalVisible();
		ctx.discardModalText = page().getConfirmDiscardModalText();
		if (ctx.discardModalAppeared) {
			page().confirmDiscardUnsavedChanges();
		}
	}

	@Then("an unsaved changes confirmation warning should appear and Cardiology's staged group should not leak into Anesthesiologist")
	public void an_unsaved_changes_confirmation_warning_should_appear_and_cardiology_s_staged_group_should_not_leak_into_anesthesiologist() {
		Assert.assertTrue(ctx.discardModalAppeared,
				"Expected 'Discard Unsaved Changes?' confirmation modal when switching from "
						+ ctx.switchFromSpecialty + " to " + ctx.switchToSpecialty + ".");
		String lower = ctx.discardModalText.toLowerCase(Locale.ROOT);
		Assert.assertTrue(lower.contains("discard") && lower.contains("unsaved"),
				"Unexpected discard confirmation text: " + ctx.discardModalText);
		Assert.assertNull(page().findSummaryCard(ctx.activeCptGroupName, "CPT"),
				ctx.switchFromSpecialty + "'s staged CPT group leaked into " + ctx.switchToSpecialty + "!");
		Assert.assertEquals(page().getSummaryGroupCount(), 0,
				ctx.switchToSpecialty + " should have 0 groups after discarding staged group.");
	}

	@When("the user selects {string}, stages a synthetic CPT Group, and refreshes the page without submitting")
	public void the_user_selects_stages_a_synthetic_cpt_group_and_refreshes_the_page_without_submitting(
			String specialty) {
		ctx.activeSpecialty = specialty;
		page().selectSpecialty(specialty);
		ctx.activeCptGroupName = page().generateSyntheticGroupName("STRef");
		page().enterNewCptGroupName(ctx.activeCptGroupName);
		page().clickAddCptCodeExpectingModal();
		page().selectNonEmptyCodeRowsInModal(1, false, null);
		page().clickModalConfirmButton();
		Assert.assertNotNull(page().findSummaryCard(ctx.activeCptGroupName, "CPT"),
				"Staged CPT group should appear before refresh.");
		getDriver().navigate().refresh();
		page().waitForPageLoaded();
	}

	@Then("the unsaved staged CPT Group should not persist in the database upon reloading {string}")
	public void the_unsaved_staged_cpt_group_should_not_persist_in_the_database_upon_reloading(String specialty) {
		page().selectSpecialty(specialty);
		Assert.assertNull(page().findSummaryCard(ctx.activeCptGroupName, "CPT"),
				"Unsaved staged CPT group '" + ctx.activeCptGroupName + "' should not persist after refresh!");
	}

	@When("the user selects {string}, saves two synthetic CPT Groups sharing code {string}, then removes the second group and submits")
	public void the_user_selects_saves_two_synthetic_cpt_groups_sharing_code_then_removes_the_second_group_and_submits(
			String specialty, String code) {
		lockSpecialties(specialty);
		ctx.activeSpecialty = specialty;
		page().selectSpecialty(specialty);

		ctx.activeCptGroupName = page().generateSyntheticGroupName("STSh1");
		ctx.secondCptGroupName = page().generateSyntheticGroupName("STSh2");
		trackForCleanup(specialty, "CPT", ctx.activeCptGroupName);
		trackForCleanup(specialty, "CPT", ctx.secondCptGroupName);

		page().enterNewCptGroupName(ctx.activeCptGroupName);
		page().clickAddCptCodeExpectingModal();
		page().searchInModal(code);
		Assert.assertTrue(page().selectCodeRowInModal(code, null), "Could not pick code " + code + " for group 1.");
		page().clickModalConfirmButton();

		page().enterNewCptGroupName(ctx.secondCptGroupName);
		page().clickAddCptCodeExpectingModal();
		page().searchInModal(code);
		Assert.assertTrue(page().selectCodeRowInModal(code, null), "Could not pick code " + code + " for group 2.");
		page().clickModalConfirmButton();

		submitAndVerifySaved("saving two groups sharing code " + code);

		reloadSpecialty(specialty);
		Assert.assertTrue(page().clickRemoveOnSummaryCard(ctx.secondCptGroupName, "CPT"),
				"Failed to remove second CPT group '" + ctx.secondCptGroupName + "'.");
		submitAndVerifySaved("removing second shared-code group");
		reloadSpecialty(specialty);
	}

	@Then("removing the second CPT Group must not delete code {string} from the first CPT Group")
	public void removing_the_second_cpt_group_must_not_delete_code_from_the_first_cpt_group(String code) {
		Assert.assertNull(page().findSummaryCard(ctx.secondCptGroupName, "CPT"),
				"Second CPT group should be removed.");
		Map<String, String> firstCard = page().findSummaryCard(ctx.activeCptGroupName, "CPT");
		Assert.assertNotNull(firstCard, "First CPT group '" + ctx.activeCptGroupName + "' must remain intact.");
		Assert.assertTrue(firstCard.get("codes").contains(code),
				"Shared code '" + code + "' was unexpectedly lost from first group! Codes: " + firstCard.get("codes"));
	}

	@When("the user saves a CPT Group and an ICD Group with the same synthetic name under {string} and a CPT Group with the same name under {string}")
	public void the_user_saves_a_cpt_group_and_an_icd_group_with_the_same_synthetic_name_under_and_a_cpt_group_with_the_same_name_under(
			String spec1, String spec2) {
		lockSpecialties(spec1, spec2);
		ctx.isolationPrimarySpecialty = spec1;
		ctx.isolationSecondarySpecialty = spec2;
		ctx.sameNameAcrossSpecialties = page().generateSyntheticGroupName("STIso");
		trackForCleanup(spec1, "CPT", ctx.sameNameAcrossSpecialties);
		trackForCleanup(spec1, "ICD", ctx.sameNameAcrossSpecialties);
		trackForCleanup(spec2, "CPT", ctx.sameNameAcrossSpecialties);

		// Specialty 1: CPT + ICD with same name
		page().selectSpecialty(spec1);
		page().enterNewCptGroupName(ctx.sameNameAcrossSpecialties);
		page().clickAddCptCodeExpectingModal();
		page().selectNonEmptyCodeRowsInModal(1, false, null);
		page().clickModalConfirmButton();

		page().enterNewIcdGroupName(ctx.sameNameAcrossSpecialties);
		page().clickAddIcdCodeExpectingModal();
		page().selectNonEmptyCodeRowsInModal(1, false, null);
		page().clickModalConfirmButton();
		submitAndVerifySaved("saving CPT & ICD same-name groups under " + spec1);

		// Specialty 2: CPT with same name
		reloadSpecialty(spec2);
		page().enterNewCptGroupName(ctx.sameNameAcrossSpecialties);
		page().clickAddCptCodeExpectingModal();
		page().selectNonEmptyCodeRowsInModal(1, false, null);
		page().clickModalConfirmButton();
		submitAndVerifySaved("saving same-name CPT group under " + spec2);

		// Remove only Specialty 2 CPT group
		reloadSpecialty(spec2);
		Assert.assertTrue(page().clickRemoveOnSummaryCard(ctx.sameNameAcrossSpecialties, "CPT"),
				"Failed removing CPT group under " + spec2);
		submitAndVerifySaved("removing CPT group under " + spec2);
	}

	@Then("all three groups should be isolated by Specialty and code type, and removing one should not affect the others")
	public void all_three_groups_should_be_isolated_by_specialty_and_code_type_and_removing_one_should_not_affect_the_others() {
		reloadSpecialty(ctx.isolationPrimarySpecialty);
		Assert.assertNotNull(page().findSummaryCard(ctx.sameNameAcrossSpecialties, "CPT"),
				"CPT group under " + ctx.isolationPrimarySpecialty + " was unexpectedly affected by "
						+ ctx.isolationSecondarySpecialty + " removal.");
		Assert.assertNotNull(page().findSummaryCard(ctx.sameNameAcrossSpecialties, "ICD"),
				"ICD group under " + ctx.isolationPrimarySpecialty + " was unexpectedly affected by "
						+ ctx.isolationSecondarySpecialty + " removal.");

		reloadSpecialty(ctx.isolationSecondarySpecialty);
		Assert.assertNull(page().findSummaryCard(ctx.sameNameAcrossSpecialties, "CPT"),
				"Removed CPT group under " + ctx.isolationSecondarySpecialty + " should no longer exist.");
	}

	@When("the user opens the CPT modal under {string} and inspects the blank master CPT row")
	public void the_user_opens_the_cpt_modal_under_and_inspects_the_blank_master_cpt_row(String specialty) {
		page().selectSpecialty(specialty);
		page().enterNewCptGroupName(page().generateSyntheticGroupName("STBlk"));
		page().clickAddCptCodeExpectingModal();
		ctx.blankFirstRowSelectable = page().isBlankFirstCptRowSelectable();
		page().closeModalViaCloseButton();
	}

	@Then("blank master CPT rows should not be selectable")
	public void blank_master_cpt_rows_should_not_be_selectable() {
		Assert.assertFalse(ctx.blankFirstRowSelectable,
				"APP BUG (TC_42): Blank/empty master CPT row (Row 1 with empty code & 0.00 price) has an enabled selectable checkbox!");
	}

	@When("the user removes the saved CPT Group, immediately stages a new CPT Group with the exact same name and a different code, and clicks Submit")
	public void the_user_removes_the_saved_cpt_group_immediately_stages_a_new_cpt_group_with_the_exact_same_name_and_a_different_code_and_clicks_submit() {
		Assert.assertTrue(page().clickRemoveOnSummaryCard(ctx.activeCptGroupName, "CPT"),
				"Failed to remove saved CPT group '" + ctx.activeCptGroupName + "'.");
		page().enterNewCptGroupName(ctx.activeCptGroupName);
		page().clickAddCptCodeExpectingModal();
		String candidateCode = ctx.initialSavedCode.equalsIgnoreCase("1124F") ? "29405" : "1124F";
		page().searchInModal(candidateCode);
		ctx.addedCode = candidateCode;
		Assert.assertTrue(page().selectCodeRowInModal(ctx.addedCode, null),
				"Failed to select replacement code '" + ctx.addedCode + "'.");
		page().clickModalConfirmButton();
		submitAndVerifySaved("remove + recreate CPT group with same name");
	}

	@Then("after reloading {string} the group should contain only the newly selected code")
	public void after_reloading_the_group_should_contain_only_the_newly_selected_code(String specialty) {
		reloadSpecialty(specialty);
		Map<String, String> card = page().findSummaryCard(ctx.activeCptGroupName, "CPT");
		Assert.assertNotNull(card, "Re-created CPT group '" + ctx.activeCptGroupName + "' missing after reload.");
		Assert.assertEquals(Integer.parseInt(card.get("codeCount")), 1,
				"Expected only 1 code in re-created group, found: " + card.get("codes"));
		Assert.assertTrue(card.get("codes").contains(ctx.addedCode),
				"Expected re-created group to contain '" + ctx.addedCode + "', found: " + card.get("codes"));
		Assert.assertFalse(card.get("codes").contains(ctx.initialSavedCode),
				"Previous code '" + ctx.initialSavedCode + "' should NOT remain after remove + recreate!");
	}

	@When("the user selects {string} and creates {int} CPT groups and {int} ICD groups each with {int} codes and submits")
	public void the_user_selects_and_creates_cpt_groups_and_icd_groups_each_with_codes_and_submits(String specialty,
			int cptCount, int icdCount, int codesPerGroup) {
		lockSpecialties(specialty);
		ctx.activeSpecialty = specialty;
		ctx.highVolumeCodesPerGroup = codesPerGroup;
		page().selectSpecialty(specialty);
		ctx.summaryCountBefore = page().getSummaryGroupCount();
		ctx.multiGroupCptNames.clear();
		ctx.multiGroupIcdNames.clear();

		for (int i = 0; i < cptCount; i++) {
			String grp = page().generateSyntheticGroupName("STHvC" + (i + 1));
			ctx.multiGroupCptNames.add(grp);
			trackForCleanup(specialty, "CPT", grp);
			page().enterNewCptGroupName(grp);
			page().clickAddCptCodeExpectingModal();
			int picked = page().selectMultipleNonEmptyCodesAcrossPages(codesPerGroup);
			Assert.assertEquals(picked, codesPerGroup,
					"Failed to select " + codesPerGroup + " CPT codes for group " + grp);
			page().clickModalConfirmButton();
		}

		for (int i = 0; i < icdCount; i++) {
			String grp = page().generateSyntheticGroupName("STHvI" + (i + 1));
			ctx.multiGroupIcdNames.add(grp);
			trackForCleanup(specialty, "ICD", grp);
			page().enterNewIcdGroupName(grp);
			page().clickAddIcdCodeExpectingModal();
			int picked = page().selectMultipleNonEmptyCodesAcrossPages(codesPerGroup);
			Assert.assertEquals(picked, codesPerGroup,
					"Failed to select " + codesPerGroup + " ICD codes for group " + grp);
			page().clickModalConfirmButton();
		}

		submitAndVerifySaved("high-volume multi-group creation");
		reloadSpecialty(specialty);
	}

	@Then("Specialty Groups Summary should render all {int} saved groups accurately in the grid with matching count")
	public void specialty_groups_summary_should_render_all_saved_groups_accurately_in_the_grid_with_matching_count(
			int expectedAddedGroups) {
		Assert.assertEquals(page().getSummaryGroupCount(), ctx.summaryCountBefore + expectedAddedGroups,
				"Specialty Groups Summary total count mismatch after high-volume save.");
		for (String cpt : ctx.multiGroupCptNames) {
			Map<String, String> card = page().findSummaryCard(cpt, "CPT");
			Assert.assertNotNull(card, "High-volume CPT group '" + cpt + "' missing after reload.");
			Assert.assertEquals(Integer.parseInt(card.get("codeCount")), ctx.highVolumeCodesPerGroup,
					"Expected " + ctx.highVolumeCodesPerGroup + " codes in CPT group '" + cpt + "', found: "
							+ card.get("codeCount"));
		}
		for (String icd : ctx.multiGroupIcdNames) {
			Map<String, String> card = page().findSummaryCard(icd, "ICD");
			Assert.assertNotNull(card, "High-volume ICD group '" + icd + "' missing after reload.");
			Assert.assertEquals(Integer.parseInt(card.get("codeCount")), ctx.highVolumeCodesPerGroup,
					"Expected " + ctx.highVolumeCodesPerGroup + " codes in ICD group '" + icd + "', found: "
							+ card.get("codeCount"));
		}
	}
}
