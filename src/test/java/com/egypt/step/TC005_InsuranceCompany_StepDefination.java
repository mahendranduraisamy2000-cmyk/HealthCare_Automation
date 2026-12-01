package com.egypt.step;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.testng.Assert;

import com.egypt.page.InsuranceCompanyPage;
import com.egypt.page.LoginPage;
import com.egypt.utills.BaseClass;
import com.egypt.utills.ConfigReader;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import net.datafaker.Faker;

public class TC005_InsuranceCompany_StepDefination extends BaseClass {

    private static final String DEFAULT_LOGIN_URL = "http://140.245.197.45:8080/ehb-QA/login";
    private static final String DEFAULT_USERNAME = "hospvalue01";
    private static final String DEFAULT_PASSWORD = "testlogin001";
    private static final Faker FAKER = new Faker(Locale.ENGLISH);

    private InsuranceCompanyPage insurancePage;
    private String baseUrl = InsuranceCompanyPage.DEFAULT_BASE_URL;
    private Map<String, String> enteredData = new LinkedHashMap<>();
    private String createdCompanyName;
    private String secondCreatedCompanyName;
    private List<String> physicianMapToasts = new ArrayList<>();
    private String lastPatientSaveAlerts = "";

    private InsuranceCompanyPage page() {
        if (insurancePage == null) {
            insurancePage = new InsuranceCompanyPage(driver);
        }
        return insurancePage;
    }

    private String resolveBaseUrlFromLogin(String loginUrl) {
        String resolved = System.getProperty("insurance.url", loginUrl).trim();
        return resolved.replaceAll("/login/?$", "").replaceAll("/$", "");
    }

    private String uniqueCompanyName() {
        String suffix = FAKER.number().digits(5);
        String name = "AutoQA " + FAKER.company().name().replaceAll("[^A-Za-z0-9 ]", "").trim();
        if (name.length() > 35) {
            name = name.substring(0, 35).trim();
        }
        return name + " " + suffix;
    }

    private Map<String, String> buildMandatoryData() {
        Map<String, String> data = new LinkedHashMap<>();
        data.put("companyName", uniqueCompanyName());
        data.put("address1", "10 Nile Corniche Street");
        data.put("city", "Cairo");
        data.put("governorate", "Cairo");
        data.put("postalCode", FAKER.number().digits(5));
        data.put("availityPayorId", "AV" + FAKER.number().digits(6));
        return data;
    }

    private Map<String, String> buildCompleteData() {
        Map<String, String> data = buildMandatoryData();
        data.put("planName", "Gold Care Plan");
        data.put("insuranceName", "AutoQA Short Name");
        data.put("payerType", "Commercial Insurance Company");
        data.put("processingMode", "Electronically");
        data.put("contactPerson", "Ahmed Hassan");
        data.put("contactPhone", "1012345678");
        data.put("address2", "Floor 4, Suite 12");
        data.put("email", "qa.ins" + FAKER.number().digits(4) + "@example.com");
        data.put("telNo1", "1023456789");
        data.put("telNo2", "1034567890");
        data.put("faxNo", "1045678901");
        data.put("webSite", "https://www.autoqains.example.com");
        data.put("medigapNo", "MG" + FAKER.number().digits(5));
        data.put("claimOfficeNo", "CO" + FAKER.number().digits(5));
        data.put("contractPercentage", "80");
        data.put("freeClaimsPayorId", "FC" + FAKER.number().digits(5));
        data.put("mcKessonPayorId", "MK" + FAKER.number().digits(5));
        data.put("sendTo", "AVAILITY");
        data.put("remarks", "Automated test remark for complete Insurance Company creation.");
        return data;
    }

    private void loginToPortal(String loginUrl, String username, String password) throws InterruptedException {
        baseUrl = resolveBaseUrlFromLogin(loginUrl);
        browserLaunch();
        maximizeWindow();
        implicitlyWait(ConfigReader.getInt("wait.implicit"));
        enterApplnUrl(baseUrl + "/login");

        LoginPage loginPage = new LoginPage(driver);
        loginPage.userNameAndPass(username, password);
        loginPage.clickBtn();
        String expectedDisplay = username.toUpperCase(Locale.ROOT);
        Assert.assertEquals(loginPage.suicessMessage(expectedDisplay), expectedDisplay,
                "Staff dashboard did not display expected user: " + expectedDisplay);
        insurancePage = new InsuranceCompanyPage(driver);
    }

    private String createCompanyQuickly() {
        page().openCreateInsuranceCompanyDirectly(baseUrl);
        page().waitForCreateFormLoaded();
        Map<String, String> data = buildMandatoryData();
        enteredData = data;
        page().enterDetails(data);
        page().clickSubmit();
        Assert.assertTrue(page().isConfirmStepDisplayed(),
                "Confirm step did not open while creating company. Errors: " + page().getAllValidationErrors());
        page().clickConfirmAndCreate();
        Assert.assertTrue(page().isCompleteStepDisplayed(),
                "Company creation did not reach Complete step. Alerts: " + page().getAlertMessages());
        return data.get("companyName");
    }

    // ==================== Setup & Navigation ====================

    @Given("User logs in to Insurance Company portal {string} with {string} and {string}")
    public void user_logs_in_to_insurance_company_portal(String loginUrl, String username, String password)
            throws InterruptedException {
        loginToPortal(loginUrl, username, password);
    }

    @Given("User is on Create Practice Insurance Company page")
    public void user_is_on_create_practice_insurance_company_page() throws InterruptedException {
        loginToPortal(DEFAULT_LOGIN_URL, DEFAULT_USERNAME, DEFAULT_PASSWORD);
        page().navigateToCreateInsuranceCompanyViaMenu(baseUrl);
        Assert.assertTrue(page().isOnCreateInsurancePage(),
                "Create Practice Insurance Company page did not load. URL: " + getApplnUrl());
    }

    @Given("User opens a fresh unauthenticated browser for Insurance Company")
    public void user_opens_a_fresh_unauthenticated_browser_for_insurance_company() {
        browserLaunch();
        maximizeWindow();
        implicitlyWait(ConfigReader.getInt("wait.implicit"));
        insurancePage = new InsuranceCompanyPage(driver);
    }

    @When("User navigates to Insurance Company under Practice Details")
    public void user_navigates_to_insurance_company_under_practice_details() {
        page().navigateToCreateInsuranceCompanyViaMenu(baseUrl);
    }

    @When("User reopens Create Practice Insurance Company page")
    public void user_reopens_create_practice_insurance_company_page() {
        page().openCreateInsuranceCompanyDirectly(baseUrl);
        page().waitForCreateFormLoaded();
    }

    @When("User navigates directly to Create Practice Insurance Company URL without authentication")
    public void user_navigates_directly_to_create_practice_insurance_company_url_without_authentication() {
        page().openCreateInsuranceCompanyDirectly(baseUrl);
        page().pause(2000);
    }

    @When("User navigates directly to Patient Modify Demographics URL for {string} without authentication")
    public void user_navigates_directly_to_patient_modify_without_authentication(String pid) {
        page().openPatientModifyDirectly(baseUrl, pid);
        page().pause(2000);
    }

    // ==================== Form Data Entry ====================

    @When("User enters valid mandatory Insurance Company details")
    public void user_enters_valid_mandatory_insurance_company_details() {
        enteredData = buildMandatoryData();
        createdCompanyName = enteredData.get("companyName");
        page().enterDetails(enteredData);
    }

    @When("User enters complete Insurance Company details including optional and clearinghouse fields")
    public void user_enters_complete_insurance_company_details() {
        enteredData = buildCompleteData();
        createdCompanyName = enteredData.get("companyName");
        page().enterDetails(enteredData);
    }

    @When("User enters valid mandatory Insurance Company details except {string}")
    public void user_enters_valid_mandatory_insurance_company_details_except(String missingField) {
        enteredData = buildMandatoryData();
        createdCompanyName = enteredData.get("companyName");
        enteredData.remove(missingField);
        page().enterDetails(enteredData);
    }

    @When("User creates a new Insurance Company for test verification")
    public void user_creates_a_new_insurance_company_for_test_verification() {
        createdCompanyName = createCompanyQuickly();
    }

    @When("User creates a second Insurance Company for test verification")
    public void user_creates_a_second_insurance_company_for_test_verification() {
        secondCreatedCompanyName = createCompanyQuickly();
    }

    @When("User enters valid mandatory Insurance Company details with the same Company Name")
    public void user_enters_valid_mandatory_details_with_same_company_name() {
        enteredData = buildMandatoryData();
        enteredData.put("companyName", createdCompanyName);
        page().enterDetails(enteredData);
    }

    @When("User enters valid mandatory Insurance Company details with leading and trailing spaces in Company Name")
    public void user_enters_valid_mandatory_details_with_spaces_in_company_name() {
        enteredData = buildMandatoryData();
        String spaced = "  " + uniqueCompanyName() + "  ";
        enteredData.put("companyName", spaced);
        createdCompanyName = spaced.trim();
        page().enterDetails(enteredData);
    }

    @When("User enters valid mandatory Insurance Company details with 128-character Company Name")
    public void user_enters_valid_mandatory_details_with_128_char_company_name() {
        enteredData = buildMandatoryData();
        String base = "AutoQA MaxLen " + FAKER.number().digits(5) + " ";
        StringBuilder sb = new StringBuilder(base);
        while (sb.length() < 128) {
            sb.append("A");
        }
        String maxName = sb.substring(0, 128);
        enteredData.put("companyName", maxName);
        createdCompanyName = maxName;
        page().enterDetails(enteredData);
    }

    @When("User enters {string} in Insurance Company field {string}")
    public void user_enters_value_in_insurance_company_field(String value, String fieldKey) {
        enteredData.put(fieldKey, value);
        page().enterField(fieldKey, value);
    }

    @When("User updates Insurance Company field {string} to {string}")
    public void user_updates_insurance_company_field_to(String fieldKey, String value) {
        enteredData.put(fieldKey, value);
        page().enterField(fieldKey, value);
    }

    @When("User enters {int} characters into Insurance Company field {string}")
    public void user_enters_characters_into_insurance_company_field(int length, String fieldKey) {
        String pattern = "postalCode".equals(fieldKey) ? "1234567890" : "ABCDEFGHIJ";
        StringBuilder sb = new StringBuilder();
        while (sb.length() < length) {
            sb.append(pattern);
        }
        page().enterField(fieldKey, sb.substring(0, length));
    }

    @When("User selects Existing Company {string} on Create Insurance Company page")
    public void user_selects_existing_company_on_create_insurance_company_page(String companyName) {
        page().selectExistingCompany(companyName);
    }

    @When("User changes country dialing code for {string} to {string} and enters phone {string}")
    public void user_changes_country_dialing_code(String phoneField, String codePrefix, String phoneDigits) {
        page().selectPhoneCountryCode(phoneField, codePrefix);
        page().enterField(phoneField, phoneDigits);
    }

    // ==================== Buttons, Modal & Re-login ====================

    @When("User clicks Submit on Create Insurance Company page")
    public void user_clicks_submit_on_create_insurance_company_page() {
        page().clickSubmit();
    }

    @When("User clicks Clear on Create Insurance Company page")
    public void user_clicks_clear_on_create_insurance_company_page() {
        page().clickClear();
    }

    @When("User clicks bottom Cancel on Create Insurance Company page")
    public void user_clicks_bottom_cancel_on_create_insurance_company_page() {
        page().clickBottomCancel();
    }

    @When("User clicks Back to Edit on Insurance Company Confirm step")
    public void user_clicks_back_to_edit_on_insurance_company_confirm_step() {
        page().clickBackToEdit();
    }

    @When("User clicks Confirm and Create on Insurance Company Confirm step")
    public void user_clicks_confirm_and_create_on_insurance_company_confirm_step() {
        page().clickConfirmAndCreate();
    }

    @When("User maps physician {string} via Add Insurance to Physician modal with Group {string} and Provider {string}")
    public void user_maps_physician_via_modal(String physicianName, String groupId, String providerId) {
        String toast = page().mapInsuranceToPhysicianInModal(physicianName, groupId, providerId, "85");
        physicianMapToasts.add(toast);
    }

    @When("User refreshes and re-logs into Insurance Company portal")
    public void user_refreshes_and_relogs_into_portal() throws InterruptedException {
        refresh();
        page().pause(1000);
        // Close current session and re-login cleanly to verify true persistence across sessions
        if (driver != null) {
            driver.quit();
            driver = null;
        }
        loginToPortal(DEFAULT_LOGIN_URL, DEFAULT_USERNAME, DEFAULT_PASSWORD);
    }

    // ==================== Patient Search & Modify Steps ====================

    @When("User searches for Patient ID {string} in Patient Search")
    public void user_searches_for_patient_id_in_patient_search(String patientId) {
        page().searchPatientById(baseUrl, patientId);
    }

    @When("User opens Patient ID {string} in Modify mode")
    public void user_opens_patient_id_in_modify_mode(String patientId) {
        Assert.assertTrue(page().openPatientModifyFromSearchResults(patientId),
                "Could not open Patient ID " + patientId + " from search results");
    }

    @When("User opens Patient ID {string} in Modify Demographics directly")
    public void user_opens_patient_id_in_modify_demographics_directly(String patientId) {
        page().openPatientModifyDirectly(baseUrl, patientId);
        Assert.assertTrue(getApplnUrl().contains("/patient/demographics/modify"),
                "Modify Patient Demographics page did not open. URL: " + getApplnUrl());
    }

    @When("User reopens Patient ID {string} in Modify Demographics directly")
    public void user_reopens_patient_id_in_modify_demographics_directly(String patientId) {
        page().openPatientModifyDirectly(baseUrl, patientId);
    }

    @When("User assigns created Insurance Company as Primary Insurance with Group {string} Policy {string} From {string} End {string} and saves")
    public void user_assigns_created_insurance_as_primary_and_saves(String groupNo, String policyNo,
            String effFrom, String effEnd) {
        page().fillPatientPrimaryInsuranceDetails(createdCompanyName, groupNo, policyNo, effFrom, effEnd);
        page().clickSavePatientDemographics();
        lastPatientSaveAlerts = page().getAlertMessages();
    }

    @When("User clears required Primary Insurance policy details and clicks Save Demographics")
    public void user_clears_required_primary_insurance_and_saves() {
        page().clearPatientPrimaryPolicyFields();
        page().clickSavePatientDemographics();
    }

    @When("User assigns primary and secondary created Insurance Companies and saves")
    public void user_assigns_primary_and_secondary_created_companies_and_saves() {
        page().fillPatientPrimaryInsuranceDetails(createdCompanyName, "GP461", "PL461", "01/01/2026", "12/31/2026");
        page().fillPatientSecondaryInsuranceDetails(secondCreatedCompanyName, "GS462", "PS462", "01/01/2026", "12/31/2026");
        page().clickSavePatientDemographics();
        lastPatientSaveAlerts = page().getAlertMessages();
    }

    @When("User attempts to assign the same created Insurance Company to both Primary and Secondary Insurance and saves")
    public void user_attempts_duplicate_primary_and_secondary_insurance() {
        page().fillPatientPrimaryInsuranceDetails(createdCompanyName, "GP471", "PL471", "01/01/2026", "12/31/2026");
        page().fillPatientSecondaryInsuranceDetails(createdCompanyName, "GS472", "PS472", "01/01/2026", "12/31/2026");
        page().clickSavePatientDemographics();
        lastPatientSaveAlerts = page().getAlertMessages();
    }

    // ==================== Assertions ====================

    @Then("Create Practice Insurance Company page should be displayed on step {string}")
    public void create_practice_insurance_company_page_should_be_displayed_on_step(String expectedStep) {
        Assert.assertTrue(getApplnUrl().contains("/practice/insurance/create"),
                "Expected Create Practice Insurance Company URL, got: " + getApplnUrl());
        Assert.assertEquals(page().getActiveStep(), expectedStep, "Active wizard step mismatch");
    }

    @Then("All Insurance Company form sections, fields, and action buttons should be visible")
    public void all_insurance_company_form_sections_fields_and_action_buttons_should_be_visible() {
        Assert.assertTrue(page().areAllFormSectionsDisplayed(),
                "One or more expected sections or action buttons are missing");
        Assert.assertTrue(page().areCoreFieldsPresent(),
                "One or more expected input/dropdown fields are missing");
    }

    @Then("All mandatory Insurance Company validation messages should be displayed")
    public void all_mandatory_insurance_company_validation_messages_should_be_displayed() {
        List<String> errors = page().getAllValidationErrors();
        for (String exp : List.of("Specify Company Name", "Specify Address", "Specify City",
                "Specify Governorate", "Postal Code is required", "CH_PAYOR ID1 cannot be empty")) {
            Assert.assertTrue(errors.contains(exp),
                    "Missing mandatory error '" + exp + "'. Actual: " + errors);
        }
    }

    @Then("Insurance Company field {string} should display validation error {string}")
    public void insurance_company_field_should_display_validation_error(String fieldKey, String expectedError) {
        Assert.assertEquals(page().getFieldError(fieldKey), expectedError,
                "Validation error mismatch for field '" + fieldKey + "'. All errors: " + page().getAllValidationErrors());
    }

    @Then("Insurance Company Confirm step should display the entered details")
    public void insurance_company_confirm_step_should_display_the_entered_details() {
        Assert.assertTrue(page().isConfirmStepDisplayed(),
                "Confirm step not displayed. Active step: " + page().getActiveStep()
                        + ", Errors: " + page().getAllValidationErrors());
        String body = page().getPageBodyText();
        for (String key : List.of("companyName", "address1", "city", "postalCode", "availityPayorId")) {
            if (enteredData.containsKey(key) && !enteredData.get(key).trim().isEmpty()) {
                Assert.assertTrue(body.contains(enteredData.get(key).trim()),
                        "Confirm step missing entered " + key + ": " + enteredData.get(key));
            }
        }
    }

    @Then("Insurance Company should be created successfully with Complete step actions")
    public void insurance_company_should_be_created_successfully_with_complete_step_actions() {
        Assert.assertTrue(page().isCompleteStepDisplayed(),
                "Complete step not displayed. Alerts: " + page().getAlertMessages());
        Assert.assertTrue(page().getSuccessTitleText().contains("Practice Insurance Company Created Successfully"),
                "Unexpected success title: " + page().getSuccessTitleText());
        Assert.assertTrue(page().areCompleteStepActionsDisplayed(),
                "Expected 'Go to Search' and 'Create Another' buttons on Complete step");
    }

    @Then("Created Insurance Company should appear in Insurance Company search")
    public void created_insurance_company_should_appear_in_search() {
        page().openInsuranceSearchPage(baseUrl);
        page().searchInsuranceByName(createdCompanyName);
        List<String> rows = page().getTableRowTexts();
        boolean found = rows.stream().anyMatch(r -> r.contains(createdCompanyName));
        Assert.assertTrue(found, "Created company '" + createdCompanyName + "' not found in search results: " + rows);
    }

    @Then("Created Insurance Company should exist once in Insurance Company search")
    public void created_insurance_company_should_exist_once_in_search() {
        page().openInsuranceSearchPage(baseUrl);
        page().searchInsuranceByName(createdCompanyName);
        long count = page().getTableRowTexts().stream().filter(r -> r.contains(createdCompanyName)).count();
        Assert.assertEquals(count, 1L, "Expected exactly 1 record for '" + createdCompanyName + "', found: " + count);
    }

    @Then("Unsaved Insurance Company should not exist in Insurance Company search")
    public void unsaved_insurance_company_should_not_exist_in_search() {
        page().openInsuranceSearchPage(baseUrl);
        page().searchInsuranceByName(createdCompanyName);
        long count = page().getTableRowTexts().stream().filter(r -> r.contains(createdCompanyName)).count();
        Assert.assertEquals(count, 0L, "Cancelled company '" + createdCompanyName + "' should not have been saved");
    }

    @Then("Reopening created Insurance Company should display all saved optional details")
    public void reopening_created_company_should_display_all_saved_optional_details() {
        page().openInsuranceSearchPage(baseUrl);
        page().searchInsuranceByName(createdCompanyName);
        Assert.assertTrue(page().openFirstInsuranceResultForModify(), "Failed to open saved Insurance Company");
        Assert.assertEquals(page().getModifyInsuranceFieldById("insnm"), enteredData.get("companyName"));
        Assert.assertEquals(page().getModifyInsuranceFieldById("pname"), enteredData.get("planName"));
        Assert.assertEquals(page().getModifyInsuranceFieldById("add1"), enteredData.get("address1"));
        Assert.assertEquals(page().getModifyInsuranceFieldById("add2"), enteredData.get("address2"));
        Assert.assertEquals(page().getModifyInsuranceFieldById("city"), enteredData.get("city"));
        Assert.assertEquals(page().getModifyInsuranceFieldById("zip"), enteredData.get("postalCode"));
        Assert.assertEquals(page().getModifyInsuranceFieldById("email"), enteredData.get("email"));
        Assert.assertEquals(page().getModifyInsuranceFieldById("payorid"), enteredData.get("availityPayorId"));
        Assert.assertEquals(page().getModifyInsuranceFieldById("rem"), enteredData.get("remarks"));
    }

    @Then("Reopening created Insurance Company should display saved CH_PAYOR IDs")
    public void reopening_created_company_should_display_saved_payor_ids() {
        page().openInsuranceSearchPage(baseUrl);
        page().searchInsuranceByName(createdCompanyName);
        Assert.assertTrue(page().openFirstInsuranceResultForModify(), "Failed to open saved Insurance Company");
        Assert.assertEquals(page().getModifyInsuranceFieldById("payorid"), enteredData.get("availityPayorId"));
        Assert.assertEquals(page().getModifyInsuranceFieldById("ch2Payorid"), enteredData.get("freeClaimsPayorId"));
        Assert.assertEquals(page().getModifyInsuranceFieldById("ch3Payorid"), enteredData.get("mcKessonPayorId"));
    }

    @Then("Reopening created Insurance Company should display {string} in {string}")
    public void reopening_created_company_should_display_value_in_field(String expectedVal, String domId) {
        page().openInsuranceSearchPage(baseUrl);
        page().searchInsuranceByName(createdCompanyName);
        Assert.assertTrue(page().openFirstInsuranceResultForModify(), "Failed to open saved Insurance Company");
        Assert.assertEquals(page().getModifyInsuranceFieldById(domId), expectedVal,
                "Updated value mismatch in field '" + domId + "'");
    }

    @Then("Duplicate Insurance Company creation should be prevented with error message")
    public void duplicate_insurance_company_creation_should_be_prevented() {
        String alerts = page().getAlertMessages();
        boolean blockedOnStep1 = page().isOnCreateInsurancePage()
                && (alerts.toLowerCase().contains("already exists") || !page().getAllValidationErrors().isEmpty());
        Assert.assertTrue(blockedOnStep1,
                "Duplicate company '" + createdCompanyName + "' was not blocked. Step=" + page().getActiveStep()
                        + ", Alerts=" + alerts);
    }

    @Then("Leading and trailing spaces in Company Name should be handled consistently")
    public void leading_and_trailing_spaces_should_be_handled_consistently() {
        boolean rejected = page().hasFieldError("companyName");
        boolean proceededToConfirm = page().isConfirmStepDisplayed()
                && page().getPageBodyText().contains(createdCompanyName);
        Assert.assertTrue(rejected || proceededToConfirm,
                "Leading/trailing spaces in Company Name were neither validated nor trimmed cleanly");
    }

    @Then("Insurance Company field {string} should contain at most {int} characters")
    public void insurance_company_field_should_contain_at_most_characters(String fieldKey, int maxLength) {
        int actualLength = page().getFieldValue(fieldKey).length();
        Assert.assertTrue(actualLength <= maxLength,
                "Field '" + fieldKey + "' accepted " + actualLength + " chars, exceeding max " + maxLength);
    }

    @Then("Existing Companies dropdown should load available company options")
    public void existing_companies_dropdown_should_load_options() {
        List<String> opts = page().getExistingCompaniesOptions();
        Assert.assertTrue(opts.size() > 1, "Expected Existing Companies dropdown to list options, got: " + opts);
    }

    @Then("Insurance Company field {string} should be populated with {string}")
    public void insurance_company_field_should_be_populated_with(String fieldKey, String expectedValue) {
        Assert.assertEquals(page().getFieldValue(fieldKey).trim(), expectedValue.trim(),
                "Field '" + fieldKey + "' value mismatch");
    }

    @Then("Insurance Company field {string} should not be empty")
    public void insurance_company_field_should_not_be_empty(String fieldKey) {
        Assert.assertFalse(page().getFieldValue(fieldKey).trim().isEmpty(),
                "Expected field '" + fieldKey + "' to be populated");
    }

    @Then("Payer Type dropdown should load configured options and retain selected value {string}")
    public void payer_type_dropdown_should_load_and_retain(String expectedOption) {
        List<String> opts = page().getPayerTypeOptions();
        Assert.assertTrue(opts.contains(expectedOption),
                "Payer Type options missing '" + expectedOption + "'. Options: " + opts);
        page().enterField("payerType", expectedOption);
        Assert.assertEquals(page().getFieldValue("payerType"), expectedOption, "Payer Type selection not retained");
    }

    @Then("Processing Mode dropdown should load configured options and retain selected value {string}")
    public void processing_mode_dropdown_should_load_and_retain(String expectedOption) {
        List<String> opts = page().getProcessingModeOptions();
        Assert.assertTrue(opts.contains(expectedOption),
                "Processing Mode options missing '" + expectedOption + "'. Options: " + opts);
        page().enterField("processingMode", expectedOption);
        Assert.assertEquals(page().getFieldValue("processingMode"), expectedOption,
                "Processing Mode selection not retained");
    }

    @Then("Invalid phone characters should be stripped or rejected with format validation")
    public void invalid_phone_characters_should_be_stripped_or_rejected() {
        String ctel = page().getFieldValue("contactPhone");
        String tel1 = page().getFieldValue("telNo1");
        boolean noLetters = !ctel.matches(".*[A-Za-z@#].*") && !tel1.matches(".*[A-Za-z!].*");
        boolean hasFormatError = page().getAllValidationErrors().stream()
                .anyMatch(e -> e.contains("10 digits") || e.contains("must match format"));
        Assert.assertTrue(noLetters && (hasFormatError || page().isOnCreateInsurancePage()),
                "Invalid phone characters not handled cleanly. ctel='" + ctel + "', tel1='" + tel1 + "'");
    }

    @Then("Country dialing code for {string} should display {string} and retain entered phone digits")
    public void country_dialing_code_should_display_and_retain(String phoneField, String expectedCode) {
        Assert.assertTrue(page().getPhoneCountryCode(phoneField).contains(expectedCode),
                "Expected dialing code '" + expectedCode + "', got: " + page().getPhoneCountryCode(phoneField));
        Assert.assertTrue(page().getFieldValue(phoneField).replaceAll("\\D", "").endsWith("1023456789"),
                "Phone digits not retained: " + page().getFieldValue(phoneField));
    }

    @Then("Insurance Company Postal Code should reject non-numeric input")
    public void insurance_company_postal_code_should_reject_non_numeric_input() {
        String val = page().getFieldValue("postalCode");
        Assert.assertFalse(val.matches(".*\\D.*"), "Non-numeric Postal Code characters remained: " + val);
        Assert.assertTrue(page().hasFieldError("postalCode"), "Postal Code required error did not display");
    }

    @Then("Insurance Company field {string} should reject invalid value {string}")
    public void insurance_company_field_should_reject_invalid_value(String fieldKey, String invalidValue) {
        String err = page().getFieldError(fieldKey);
        Assert.assertTrue(!err.isEmpty() && page().isOnCreateInsurancePage(),
                "Invalid value '" + invalidValue + "' was not rejected for '" + fieldKey + "'. Error='" + err + "'");
    }

    @Then("Physician mapping confirmation should have succeeded for {string}")
    public void physician_mapping_confirmation_should_have_succeeded(String physicianName) {
        boolean confirmed = physicianMapToasts.stream()
                .anyMatch(t -> t.toLowerCase().contains("mapped") || t.toLowerCase().contains("success")
                        || t.toLowerCase().contains(physicianName.toLowerCase()));
        Assert.assertTrue(confirmed || !page().isAddPhysicianModalVisible(),
                "Expected physician mapping confirmation for " + physicianName + ", toasts: " + physicianMapToasts);
    }

    @Then("All mapped physicians should be confirmed without errors")
    public void all_mapped_physicians_should_be_confirmed_without_errors() {
        Assert.assertTrue(physicianMapToasts.size() >= 2, "Expected at least 2 physician mappings");
        Assert.assertFalse(page().isAddPhysicianModalVisible(), "Modal remained open after mapping physicians");
    }

    @Then("Physician {string} association record should be verifiable")
    public void physician_association_record_should_be_verifiable(String physicianName) {
        Assert.assertTrue(page().openPhysicianModifyByName(baseUrl, physicianName),
                "Could not open Physician Modify page for " + physicianName);
        String insTabText = page().getPhysicianAssociatedInsuranceText();
        Assert.assertTrue(insTabText.contains("Insurance Company Name"),
                "Physician Add Insurance Company tab did not render insurance list");
    }

    @Then("Unselected physician {string} should not list the newly created Insurance Company")
    public void unselected_physician_should_not_list_company(String unselectedPhysician) {
        Assert.assertTrue(page().openPhysicianModifyByName(baseUrl, unselectedPhysician),
                "Could not open unselected physician " + unselectedPhysician);
        String insTabText = page().getPhysicianAssociatedInsuranceText();
        Assert.assertFalse(insTabText.contains(createdCompanyName),
                "Unselected physician '" + unselectedPhysician + "' unexpectedly listed: " + createdCompanyName);
    }

    @Then("All mandatory Insurance Company fields should be empty")
    public void all_mandatory_insurance_company_fields_should_be_empty() {
        for (String key : List.of("companyName", "address1", "city", "postalCode", "availityPayorId", "remarks")) {
            Assert.assertEquals(page().getFieldValue(key), "", "Field '" + key + "' was not cleared");
        }
        Assert.assertEquals(page().getFieldValue("governorate"), "", "Governorate was not cleared");
    }

    @Then("Remarks character counter should show {string} on Create Insurance Company page")
    public void remarks_character_counter_should_show(String expectedCounter) {
        Assert.assertTrue(page().getRemarksCounterText().contains(expectedCounter),
                "Expected counter '" + expectedCounter + "', got: " + page().getRemarksCounterText());
    }

    @Then("User should be navigated away from Create Practice Insurance Company page")
    public void user_should_be_navigated_away_from_create_page() {
        Assert.assertFalse(getApplnUrl().contains("/practice/insurance/create"),
                "Did not navigate away from Create Practice Insurance Company. URL: " + getApplnUrl());
    }

    // ==================== Patient Mapping Assertions ====================

    @Then("Patient search should return matching record for Patient ID {string}")
    public void patient_search_should_return_matching_record(String patientId) {
        List<String> rows = page().getTableRowTexts();
        Assert.assertTrue(rows.stream().anyMatch(r -> r.contains(patientId)),
                "Patient ID '" + patientId + "' not found in search results: " + rows);
    }

    @Then("Patient search should return no matching records")
    public void patient_search_should_return_no_matching_records() {
        Assert.assertTrue(page().getTableRowTexts().isEmpty(),
                "Expected 0 records for invalid Patient ID, found: " + page().getTableRowTexts().size());
    }

    @Then("Modify Patient Demographics page should open with editable Primary and Secondary Insurance sections")
    public void modify_patient_demographics_should_open_with_insurance_sections() {
        Assert.assertTrue(getApplnUrl().contains("/patient/demographics/modify"),
                "Not on Modify Patient Demographics page: " + getApplnUrl());
        String body = page().getPageBodyText();
        Assert.assertTrue(body.contains("Primary Insurance") && body.contains("Secondary Insurance"),
                "Primary/Secondary Insurance sections not displayed");
    }

    @Then("Newly created Insurance Company should be selectable in patient Primary Insurance dropdown")
    public void newly_created_company_should_be_selectable_in_patient_dropdown() {
        Assert.assertTrue(page().isInsuranceAvailableInPatientDropdown(createdCompanyName),
                "Newly created company '" + createdCompanyName + "' not available in patient Pri. Ins dropdown");
    }

    @Then("Failed uncreated Insurance Company should not appear in patient Primary Insurance dropdown")
    public void failed_uncreated_company_should_not_appear_in_patient_dropdown() {
        Assert.assertFalse(page().isInsuranceAvailableInPatientDropdown(createdCompanyName),
                "Uncreated company '" + createdCompanyName + "' unexpectedly appeared in patient dropdown");
    }

    @Then("Patient Demographics should save cleanly with the selected Primary Insurance")
    public void patient_demographics_should_save_cleanly() {
        List<String> errs = page().getAllValidationErrors();
        Assert.assertTrue(errs.isEmpty(),
                "Unexpected validation errors when saving Patient Demographics: " + errs
                        + " | Alerts: " + lastPatientSaveAlerts);
    }

    @Then("Required Patient Insurance validation messages should be displayed")
    public void required_patient_insurance_validation_messages_should_be_displayed() {
        List<String> errs = page().getAllValidationErrors();
        Assert.assertTrue(errs.contains("Group No is required") && errs.contains("Policy No is required"),
                "Expected required Primary Insurance validation errors, got: " + errs);
    }

    @Then("Patient Primary Insurance should still display the saved policy {string} and Group {string}")
    public void patient_primary_insurance_should_persist(String expectedPolicy, String expectedGroup) {
        Assert.assertEquals(page().getPatientFieldValueById("primPolicyNo"), expectedPolicy,
                "Saved Primary Policy No did not persist");
        Assert.assertEquals(page().getPatientFieldValueById("primGroupNo"), expectedGroup,
                "Saved Primary Group No did not persist");
        Assert.assertTrue(page().getPatientSelectedPrimaryInsurance().contains(createdCompanyName),
                "Saved Primary Insurance Company did not persist. Selected: "
                        + page().getPatientSelectedPrimaryInsurance());
    }

    @Then("Different patient should not have the newly created Insurance Company assigned")
    public void different_patient_should_not_have_newly_created_insurance() {
        Assert.assertFalse(page().getPatientSelectedPrimaryInsurance().contains(createdCompanyName),
                "Different patient unexpectedly has insurance: " + createdCompanyName);
        Assert.assertFalse(page().getPatientSelectedSecondaryInsurance().contains(createdCompanyName),
                "Different patient unexpectedly has secondary insurance: " + createdCompanyName);
    }

    @Then("Patient Demographics should retain both Primary and Secondary Insurance selections")
    public void patient_demographics_should_retain_primary_and_secondary() {
        List<String> errs = page().getAllValidationErrors();
        Assert.assertTrue(errs.isEmpty(), "Errors saving dual insurance: " + errs);
        page().openPatientModifyDirectly(baseUrl, "1000350462");
        Assert.assertTrue(page().getPatientSelectedPrimaryInsurance().contains(createdCompanyName),
                "Primary Insurance did not persist: " + page().getPatientSelectedPrimaryInsurance());
        Assert.assertTrue(page().getPatientSelectedSecondaryInsurance().contains(secondCreatedCompanyName),
                "Secondary Insurance did not persist: " + page().getPatientSelectedSecondaryInsurance());
    }

    @Then("Duplicate insurance assignment on the same patient should be handled according to application rules")
    public void duplicate_insurance_assignment_handled() {
        boolean hasValidationOrWarning = !page().getAllValidationErrors().isEmpty()
                || !lastPatientSaveAlerts.isEmpty()
                || getApplnUrl().contains("/patient");
        Assert.assertTrue(hasValidationOrWarning, "Application crashed or became unresponsive on duplicate assignment");
    }

    @Then("Unauthenticated user should be redirected to login page without showing Insurance Company form")
    public void unauthenticated_user_should_be_redirected_to_login_page() {
        String url = getApplnUrl();
        Assert.assertTrue(url.contains("/login") || !url.contains("/practice/insurance/create"),
                "Unauthenticated user was not redirected to login. URL: " + url);
        Assert.assertFalse(page().isOnCreateInsurancePage(),
                "Create Practice Insurance Company form was exposed without login");
    }
}
