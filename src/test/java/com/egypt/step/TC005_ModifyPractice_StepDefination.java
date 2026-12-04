package com.egypt.step;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;

import com.egypt.page.ModifyPracticePage;
import com.egypt.utills.BaseClass;

import io.cucumber.java.en.*;

public class TC005_ModifyPractice_StepDefination extends BaseClass {

	ModifyPracticePage modifyPracticePage;
	private boolean initialCheckboxState;

	private ModifyPracticePage page() {
		if (modifyPracticePage == null) {
			modifyPracticePage = new ModifyPracticePage(driver);
		}
		return modifyPracticePage;
	}

	@When("User navigates to Modify Practice page")
	public void user_navigates_to_modify_practice_page() {
		modifyPracticePage = new ModifyPracticePage(driver);
		modifyPracticePage.navigateToModifyPractice();
	}

	@Then("Modify Practice Company Profile page should load for {string}")
	public void modify_practice_company_profile_page_should_load_for(String expectedPracticeName) {
		Assert.assertTrue(
			getApplnUrl().contains("/practice/modify"),
			"Expected URL to contain /practice/modify, found: " + getApplnUrl()
		);
		Assert.assertTrue(
			page().areModifyPracticeTab1ElementsDisplayed(),
			"Expected all Modify Practice Company Profile elements to be displayed."
		);
		Assert.assertTrue(
			page().isCompanyProfileTabActive(),
			"Expected Company Profile tab to be active by default."
		);
		Assert.assertTrue(
			page().getPageHeadingText().contains(expectedPracticeName),
			"Expected page heading to contain '" + expectedPracticeName + "', found: " + page().getPageHeadingText()
		);
	}

	@Then("pre-populated Headquarters and Billing address details should be displayed")
	public void pre_populated_headquarters_and_billing_address_details_should_be_displayed() {
		Assert.assertEquals(page().getFieldValueById("prName").trim(), "NEW VALUE HOSPITAL");
		Assert.assertFalse(page().getFieldValueById("pAddress1").trim().isEmpty(), "Expected Main Address 1 to be populated.");
		Assert.assertFalse(page().getFieldValueById("pCity").trim().isEmpty(), "Expected Main City to be populated.");
		Assert.assertEquals(page().getSelectedDropdownValue("pcountry"), "Egypt");
		Assert.assertEquals(page().getSelectedDropdownValue("pStateCode"), "Cairo");
		Assert.assertFalse(page().getFieldValueById("ptAddress1").trim().isEmpty(), "Expected Pay to Address 1 to be populated.");
		Assert.assertFalse(page().getFieldValueById("ptCity").trim().isEmpty(), "Expected Pay to City to be populated.");
	}

	@Then("pre-populated Medicine Discounts and Group IDs should be displayed")
	public void pre_populated_medicine_discounts_and_group_ids_should_be_displayed() {
		Assert.assertFalse(page().getFieldValueById("localDrugDiscount").trim().isEmpty());
		Assert.assertFalse(page().getFieldValueById("importDrugDiscount").trim().isEmpty());
		Assert.assertFalse(page().getFieldValueById("tpaChronicDiscount").trim().isEmpty());
		Assert.assertFalse(page().getFieldValueById("tpaNonChronicDiscount").trim().isEmpty());
		Assert.assertFalse(page().getFieldValueById("chronicDiscount").trim().isEmpty());
		Assert.assertFalse(page().getFieldValueById("nonChronicDiscount").trim().isEmpty());
		Assert.assertEquals(page().getFieldValueById("pgTaxId").trim(), "57-2555444");
		Assert.assertEquals(page().getFieldValueById("npi").trim(), "4564564566");
	}

	@Then("pre-populated Management Profile details should be displayed with read-only account {string}")
	public void pre_populated_management_profile_details_should_be_displayed(String expectedAccount) {
		Assert.assertEquals(page().getSelectedDropdownValue("omPrefix"), "Mr");
		Assert.assertEquals(page().getFieldValueById("omFirstName").trim(), "FRONT");
		Assert.assertEquals(page().getFieldValueById("omLastName").trim(), "OFFICE");
		Assert.assertFalse(page().getFieldValueById("omSSN").trim().isEmpty());
		Assert.assertEquals(page().getFieldValueById("pUserName").trim(), expectedAccount);
		Assert.assertTrue(page().isAdminAccountReadOnly(), "Expected Administrative Account field to be read-only.");
	}

	@When("User clicks Copy Address to Billing on Modify Practice page")
	public void user_clicks_copy_address_to_billing() {
		page().clickCopyAddressToBilling();
	}

	@Then("Billing address fields should match Headquarters address fields")
	public void billing_address_fields_should_match_headquarters_address_fields() {
		Assert.assertEquals(page().getFieldValueById("ptAddress1").trim(), page().getFieldValueById("pAddress1").trim());
		Assert.assertEquals(page().getFieldValueById("ptAddress2").trim(), page().getFieldValueById("pAddress2").trim());
		Assert.assertEquals(page().getFieldValueById("ptCity").trim(), page().getFieldValueById("pCity").trim());
		Assert.assertEquals(page().getFieldValueById("ptZip").trim(), page().getFieldValueById("pZip").trim());
		Assert.assertEquals(page().getSelectedDropdownValue("ptcountry"), page().getSelectedDropdownValue("pcountry"));
		Assert.assertEquals(page().getSelectedDropdownValue("ptStateCode"), page().getSelectedDropdownValue("pStateCode"));
	}

	@When("User clicks Next Step on Modify Practice page")
	public void user_clicks_next_step_on_modify_practice_page() {
		page().clickNextStep();
	}

	@Then("Default Settings & Workflow tab should be active with all settings displayed")
	public void default_settings_workflow_tab_should_be_active_with_all_settings_displayed() {
		new WebDriverWait(driver, Duration.ofSeconds(10))
			.until(d -> page().isDefaultSettingsTabActive());
		Assert.assertTrue(page().isDefaultSettingsTabActive(), "Expected Default Settings & Workflow tab to be active.");
		Assert.assertTrue(page().areDefaultSettingsElementsDisplayed(), "Expected Default Settings & Workflow controls to be displayed.");
	}

	@When("User clicks Previous on Default Settings & Workflow tab")
	public void user_clicks_previous_on_default_settings_tab() {
		page().clickPrevious();
	}

	@Then("Company Profile tab should become active on Modify Practice page")
	public void company_profile_tab_should_become_active() {
		new WebDriverWait(driver, Duration.ofSeconds(10))
			.until(d -> page().isCompanyProfileTabActive());
		Assert.assertTrue(page().isCompanyProfileTabActive(), "Expected Company Profile tab to become active.");
	}

	@When("User clicks Default Settings & Workflow tab directly")
	public void user_clicks_default_settings_tab_directly() {
		page().clickDefaultSettingsTab();
	}

	@When("User clicks Reset on Modify Practice page")
	public void user_clicks_reset_on_modify_practice_page() {
		page().clickReset();
	}

	@Then("Modify Practice mandatory validation errors and warning toast should be displayed")
	public void modify_practice_mandatory_validation_errors_and_warning_toast_should_be_displayed() {
		Assert.assertTrue(page().isCompanyProfileTabActive(), "Expected Next Step to stay on Company Profile when required fields are empty.");
		List<String> errors = page().getFormValidationMessages();
		Assert.assertTrue(errors.contains("Please specify Practice / Company Name"), "Missing Practice Name error. Found: " + errors);
		Assert.assertTrue(errors.contains("Please select Classification"), "Missing Classification error. Found: " + errors);
		Assert.assertTrue(errors.contains("Please specify Practice Address"), "Missing Main Address error. Found: " + errors);
		Assert.assertTrue(errors.contains("Please specify City"), "Missing Main City error. Found: " + errors);
		Assert.assertTrue(errors.contains("Please specify Pay to Address"), "Missing Pay to Address error. Found: " + errors);
		Assert.assertTrue(errors.contains("Phone No is required"), "Missing Phone No error. Found: " + errors);
		Assert.assertTrue(errors.contains("Please select Organization Type"), "Missing Organization Type error. Found: " + errors);
		Assert.assertTrue(errors.contains("Please specify Office Manager First Name"), "Missing OM First Name error. Found: " + errors);
		Assert.assertTrue(errors.contains("Please specify Office Manager Last Name"), "Missing OM Last Name error. Found: " + errors);
		Assert.assertTrue(
			errors.stream().anyMatch(e -> e.contains("National ID is required")),
			"Missing National ID error. Found: " + errors
		);
		String toast = page().getToastMessageText();
		Assert.assertTrue(toast.contains("Please complete all required fields"), "Expected warning toast, found: " + toast);
	}

	@When("User enters {string} into Modify Practice field {string}")
	public void user_enters_into_modify_practice_field(String value, String fieldId) {
		page().enterFieldById(fieldId, value);
	}

	@Then("Modify Practice validation error {string} should be displayed")
	public void modify_practice_validation_error_should_be_displayed(String expectedError) {
		List<String> errors = page().getFormValidationMessages();
		Assert.assertTrue(
			errors.stream().anyMatch(e -> e.contains(expectedError)),
			"Expected validation error '" + expectedError + "', found: " + errors
		);
	}

	@When("User clicks Modify Practice password visibility icon")
	public void user_clicks_modify_practice_password_visibility_icon() {
		page().clickPasswordEyeIcon();
	}

	@Then("Modify Practice Secure Password should be visible")
	public void modify_practice_secure_password_should_be_visible() {
		Assert.assertEquals(page().getPasswordInputType(), "text");
	}

	@Then("Modify Practice Secure Password should be hidden")
	public void modify_practice_secure_password_should_be_hidden() {
		Assert.assertEquals(page().getPasswordInputType(), "password");
	}

	@When("User selects Modify Practice dropdown {string} option {string}")
	public void user_selects_modify_practice_dropdown_option(String fieldId, String optionText) {
		page().selectDropdownById(fieldId, optionText);
	}

	@Then("Modify Practice dropdown {string} should display {string}")
	public void modify_practice_dropdown_should_display(String fieldId, String expectedText) {
		Assert.assertTrue(
			page().getSelectedDropdownValue(fieldId).contains(expectedText),
			"Expected dropdown '" + fieldId + "' to display '" + expectedText + "', found: " + page().getSelectedDropdownValue(fieldId)
		);
	}

	@When("User selects Modify Practice Country {string} option {string}")
	public void user_selects_modify_practice_country_option(String fieldId, String countryName) {
		page().selectSearchableCountry(fieldId, countryName);
	}

	@Then("Modify Practice field {string} should retain value {string}")
	public void modify_practice_field_should_retain_value(String fieldId, String expectedVal) {
		Assert.assertEquals(page().getFieldValueById(fieldId), expectedVal);
	}

	@Then("Modify Practice field {string} should enforce maximum length {int}")
	public void modify_practice_field_should_enforce_maximum_length(String fieldId, int expectedMax) {
		Assert.assertEquals(page().getFieldMaxLength(fieldId), expectedMax, "Unexpected maxlength on field: " + fieldId);
		Assert.assertEquals(page().getFieldValueById(fieldId).length(), expectedMax, "Field value length exceeded maxlength on: " + fieldId);
	}

	@When("User sets Modify Practice Tab 2 radio {string} to {string}")
	public void user_sets_modify_practice_tab2_radio(String radioName, String value) {
		page().selectTab2Radio(radioName, value);
	}

	@Then("Modify Practice Tab 2 radio {string} should have {string} selected")
	public void modify_practice_tab2_radio_should_have_selected(String radioName, String value) {
		Assert.assertTrue(
			page().isTab2RadioSelected(radioName, value),
			"Expected radio '" + radioName + "' value '" + value + "' to be selected."
		);
	}

	@When("User toggles Modify Practice authorization checkbox {string}")
	public void user_toggles_modify_practice_authorization_checkbox(String labelText) {
		initialCheckboxState = page().isAuthorizationCheckboxChecked(labelText);
		page().toggleAuthorizationCheckbox(labelText);
	}

	@Then("Modify Practice authorization checkbox {string} state should be toggled")
	public void modify_practice_authorization_checkbox_state_should_be_toggled(String labelText) {
		Assert.assertEquals(
			page().isAuthorizationCheckboxChecked(labelText),
			!initialCheckboxState,
			"Expected checkbox '" + labelText + "' state to toggle."
		);
	}

	@When("User clicks Cancel on Modify Practice page")
	public void user_clicks_cancel_on_modify_practice_page() {
		page().clickCancel();
	}

	@When("User clicks Back on Modify Practice page")
	public void user_clicks_back_on_modify_practice_page() {
		page().clickBack();
	}

	@Then("User should return to Office Manager Home page")
	public void user_should_return_to_office_manager_home_page() {
		new WebDriverWait(driver, Duration.ofSeconds(10))
			.until(ExpectedConditions.urlContains("/officemanager-home"));
		Assert.assertTrue(
			getApplnUrl().contains("/officemanager-home"),
			"Expected URL to contain /officemanager-home, found: " + getApplnUrl()
		);
	}

	// ---------- Legacy Parity Bug Assertions (@LegacyParityBug) ----------
	@Then("Office Manager Date of Birth should be pre-populated with legacy value {string}")
	public void om_dob_should_be_pre_populated_with_legacy_value(String expectedDob) {
		String actualDob = page().getFieldValueById("omDob").trim();
		Assert.assertFalse(
			actualDob.isEmpty(),
			"[LEGACY PARITY BUG] Legacy createpractice.jsp pre-populates Office Manager Date of Birth with '" + expectedDob + "', but migrated /practice/modify loads omDob empty ('')."
		);
	}

	@Then("optional Group IDs Medicare, Medicaid, BCBS, and Tricare should be blank instead of zero as in legacy")
	public void optional_group_ids_should_be_blank_instead_of_zero() {
		String med = page().getFieldValueById("pgMedicare").trim();
		String mcd = page().getFieldValueById("pgMedicaid").trim();
		String bcbs = page().getFieldValueById("pgBcBs").trim();
		String tri = page().getFieldValueById("pgTericareChampus").trim();
		boolean anyZero = "0".equals(med) || "0".equals(mcd) || "0".equals(bcbs) || "0".equals(tri);
		Assert.assertFalse(
			anyZero,
			"[LEGACY PARITY BUG] Legacy createpractice.jsp leaves unset Group IDs blank, but migrated /practice/modify pre-fills them with '0': Medicare='" + med + "', Medicaid='" + mcd + "', BC/BS='" + bcbs + "', Tricare='" + tri + "'."
		);
	}

	@Then("Secure Password field should be editable as in legacy Modify Practice")
	public void secure_password_field_should_be_editable_as_in_legacy() {
		Assert.assertFalse(
			page().isPasswordReadOnly(),
			"[LEGACY PARITY BUG] Legacy createpractice.jsp allows editing Office Manager Password (ppasswd is editable), but migrated /practice/modify marks pPassword as readonly."
		);
	}

	@Then("Reset button should restore loaded Practice Name {string} instead of wiping the form")
	public void reset_button_should_restore_loaded_practice_name(String expectedName) {
		String actualName = page().getFieldValueById("prName").trim();
		Assert.assertEquals(
			actualName,
			expectedName,
			"[LEGACY PARITY BUG] Legacy Modify Practice Reset restores pre-loaded practice values ('" + expectedName + "'), but migrated Reset wipes all fields blank (prName='" + actualName + "')."
		);
	}

	@Then("Network Type should be marked mandatory and Billing Agent Name should default to {string} as in legacy")
	public void network_type_mandatory_and_billing_agent_none(String expectedBillingAgent) {
		boolean networkReq = page().isLabelMarkedRequired("networkType");
		String billingVal = page().getSelectedDropdownValue("pomba");
		Assert.assertTrue(
			networkReq && expectedBillingAgent.equalsIgnoreCase(billingVal),
			"[LEGACY PARITY BUG] Legacy createpractice.jsp marks 'Network Type*' as mandatory (migrated required=" + networkReq + ") and defaults Billing Agent to '" + expectedBillingAgent + "' (migrated displays '" + billingVal + "')."
		);
	}

	@Then("Tax ID format, City alphabets-only, and Office Manager Last Name whitespace validations should trigger as in legacy")
	public void tax_id_city_and_om_last_name_validations_should_trigger() {
		List<String> errors = page().getFormValidationMessagesOrEmpty();
		boolean hasTaxErr = errors.stream().anyMatch(e -> e.toLowerCase().contains("tax"));
		boolean hasCityErr = errors.stream().anyMatch(e -> e.toLowerCase().contains("valid") && e.toLowerCase().contains("city"));
		boolean hasLastSpaceErr = errors.stream().anyMatch(e -> e.toLowerCase().contains("last name") && e.toLowerCase().contains("space"));
		Assert.assertTrue(
			hasTaxErr && hasCityErr && hasLastSpaceErr,
			"[LEGACY PARITY BUG] Legacy createpracticevalidations.js rejects invalid Tax ID ('123'), numeric City ('12345'), and whitespace-only OM Last Name ('   '), but migrated form missed them. Actual errors: " + errors
		);
	}

	@Then("Management Profile First Name, Last Name, and Ext should enforce legacy maxlength limits 16, 16, and 5")
	public void management_profile_fields_should_enforce_legacy_maxlength() {
		int fnMax = page().getFieldMaxLength("omFirstName");
		int lnMax = page().getFieldMaxLength("omLastName");
		int extMax = page().getFieldMaxLength("ext");
		Assert.assertTrue(
			fnMax == 16 && lnMax == 16 && extMax == 5,
			"[LEGACY PARITY BUG] Legacy createpractice.jsp enforces maxlength 16/16/5 on OM First Name, Last Name, and Ext, but migrated fields have maxlength=" + fnMax + "/" + lnMax + "/" + extMax + "."
		);
	}

	@Then("Modify Practice header should display Practice Name {string} and Delinquent Alert should not hardcode USD symbol")
	public void modify_practice_header_and_currency_parity(String expectedPracticeName) {
		String banner = page().getHeaderPracticeBannerText();
		page().clickDefaultSettingsTab();
		String delinquentPrefix = page().getDelinquentAlertPrefixText();
		Assert.assertTrue(
			banner.contains(expectedPracticeName) && !delinquentPrefix.contains("$"),
			"[LEGACY PARITY BUG] Legacy header displays '" + expectedPracticeName + "--HOSPVALUE01' (migrated shows '" + banner + "') and Delinquent Alert shows USD '$' symbol ('" + delinquentPrefix + "') under Egypt localization."
		);
	}
}
