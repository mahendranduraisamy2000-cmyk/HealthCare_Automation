package com.egypt.step;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.testng.Assert;

import com.egypt.page.InsuranceCompanyPage;
import com.egypt.page.OfficeLocationPage;
import com.egypt.page.PhysicianPage;
import com.egypt.utills.BaseClass;
import com.egypt.utills.ConfigReader;
import com.egypt.utills.TestDataGenerator;

import io.cucumber.java.en.*;

public class TC007_Physician_StepDefination extends BaseClass {

	/**
	 * Shared across scenarios in the same test run for future search / view /
	 * modify scenarios.
	 */
	public static final Map<String, String> SAVED_PHYSICIAN = new ConcurrentHashMap<>();
	public static final Map<String, String> CREATED_LOCATION = new ConcurrentHashMap<>();

	PhysicianPage physicianPage;
	OfficeLocationPage officeLocationPage;
	InsuranceCompanyPage insuranceCompanyPage;
	Map<String, String> currentPhysician = new LinkedHashMap<>();
	Map<String, String> createdLocation = CREATED_LOCATION;
	String createdInsuranceCompanyName = "";

	private PhysicianPage page() {
		if (physicianPage == null) {
			physicianPage = new PhysicianPage(driver);
		}
		return physicianPage;
	}

	private OfficeLocationPage locationPage() {
		if (officeLocationPage == null) {
			officeLocationPage = new OfficeLocationPage(driver);
		}
		return officeLocationPage;
	}

	private InsuranceCompanyPage insurancePage() {
		if (insuranceCompanyPage == null) {
			insuranceCompanyPage = new InsuranceCompanyPage(driver);
		}
		return insuranceCompanyPage;
	}

	private Map<String, String> physicianData() {
		if (currentPhysician.isEmpty()) {
			String first = "Auto" + TestDataGenerator.firstName().replaceAll("[^A-Za-z]", "");
			String middle = first.substring(0, 1).toUpperCase();
			String last = TestDataGenerator.lastName().replaceAll("[^A-Za-z]", "");

			currentPhysician.put("firstName", first);
			currentPhysician.put("middleName", middle);
			currentPhysician.put("lastName", last);
			currentPhysician.put("address1", TestDataGenerator.address1());
			currentPhysician.put("city", ConfigReader.get("location.city"));
			currentPhysician.put("zip", TestDataGenerator.postalCode());
			currentPhysician.put("email", TestDataGenerator.email(first, last));
			currentPhysician.put("dayPhone", TestDataGenerator.egyptPhone());
			currentPhysician.put("userName", (first + TestDataGenerator.postalCode()).toLowerCase());
			currentPhysician.put("password", ConfigReader.get("physician.password"));
			currentPhysician.put("nationalId", ConfigReader.get("physician.nationalId"));
			currentPhysician.put("dob", ConfigReader.get("physician.dob"));
		}
		return currentPhysician;
	}

	// ---------------- Navigation ----------------

	@When("User opens Physician")
	public void user_opens_physician() {
		page().clickPhysicianMenu();
	}

	@When("User opens Create Physician page")
	public void user_opens_create_physician_page() {
		page().openCreatePage();
		Assert.assertTrue(page().isCreatePageDisplayed(), "Create Physician page not displayed. URL: " + getApplnUrl());
	}

	@When("User navigates to Provider Details")
	public void user_navigates_to_provider_details() {
		page().switchToTab("Provider Details");
	}

	@When("User navigates to Add Insurance Company")
	public void user_navigates_to_add_insurance_company() {
		page().switchToTab("Add Insurance Company");
	}

	// ---------------- Create form ----------------

	@When("User selects Physician Type {string}")
	public void user_selects_physician_type(String physicianType) {
		page().selectRadioByLabel(physicianType);
		physicianData().put("physicianType", physicianType);
	}

	@When("User enters generated physician First Name, Middle Name and Last Name")
	public void user_enters_generated_physician_first_name_middle_name_and_last_name() {
		page().enterText("firstName", physicianData().get("firstName"));
		page().enterText("middleName", physicianData().get("middleName"));
		page().enterText("lastName", physicianData().get("lastName"));
	}

	@When("User enters generated physician details")
	public void user_enters_generated_physician_details() {
		page().enterText("firstName", physicianData().get("firstName"));
		page().enterText("middleName", physicianData().get("middleName"));
		page().enterText("lastName", physicianData().get("lastName"));
	}

	@When("User enters First Name {string}")
	public void user_enters_first_name(String firstName) {
		page().enterText("firstName", firstName);
		physicianData().put("firstName", firstName);
	}

	@When("User enters Last Name {string}")
	public void user_enters_last_name(String lastName) {
		page().enterText("lastName", lastName);
		physicianData().put("lastName", lastName);
	}

	@When("User enters email {string}")
	public void user_enters_email(String email) {
		page().enterText("email", email);
		physicianData().put("email", email);
	}

	@When("User completes remaining mandatory fields")
	public void user_completes_remaining_mandatory_fields() {
		page().selectDropdownByText("specialtyCode", "Audiologist");
		page().enterText("address1", physicianData().get("address1"));
		page().enterText("city", physicianData().get("city"));
		page().selectDropdownByText("stateCode", "02");
		page().enterText("zip", physicianData().get("zip"));
		page().enterText("dayPhone", physicianData().get("dayPhone"));
		page().enterText("userName", physicianData().get("userName"));
		page().enterText("password", physicianData().get("password"));
	}

	@When("User selects Specialty {string}")
	public void user_selects_specialty(String specialty) {
		page().selectDropdownByText("specialtyCode", specialty);
		physicianData().put("specialty", specialty);
	}

	@When("User enters generated Address, City, Email and Contact Number")
	public void user_enters_generated_address_city_email_and_contact_number() {
		page().enterText("address1", physicianData().get("address1"));
		page().enterText("city", physicianData().get("city"));
		page().enterText("zip", physicianData().get("zip"));
		page().enterText("email", physicianData().get("email"));
		page().enterText("dayPhone", physicianData().get("dayPhone"));
	}

	@When("User enters National ID using valid test data")
	public void user_enters_national_id_using_valid_test_data() {
		page().enterText("ssn", physicianData().get("nationalId"));
	}

	@When("User enters valid Date of Birth")
	public void user_enters_valid_date_of_birth() {
		page().enterDate("dob", physicianData().get("dob"));
	}

	@When("User configures Practice and Access details")
	public void user_configures_practice_and_access_details() {
		page().configurePracticeAndAccess();
	}

	@When("User enters generated Username and valid Password")
	public void user_enters_generated_username_and_valid_password() {
		page().enterText("userName", physicianData().get("userName"));
		page().enterText("password", physicianData().get("password"));
	}

	@When("User enters valid Provider Identification and Billing details")
	public void user_enters_valid_provider_identification_and_billing_details() {
		page().enterProviderIdentificationAndBilling(
				ConfigReader.get("physician.ein"),
				ConfigReader.get("physician.taxonomyCode"));
	}

	@When("User enters valid Regulatory Authority details")
	public void user_enters_valid_regulatory_authority_details() {
		page().enterRegulatoryAuthorityDetails(ConfigReader.get("physician.mohId"));
	}

	@When("User selects Default Physician Provider ID {string}")
	public void user_selects_default_physician_provider_id(String defaultProviderId) {
		page().selectRadioByLabel(defaultProviderId);
	}

	@When("User adds Insurance Company mapping using configured test data")
	public void user_adds_insurance_company_mapping_using_configured_test_data() {
		page().addInsuranceCompanyMapping(
				ConfigReader.get("physician.insuranceCompany"),
				ConfigReader.get("physician.insuranceGroupId"),
				ConfigReader.get("physician.insuranceProviderId"),
				ConfigReader.get("physician.insuranceMedicarePercent"),
				ConfigReader.get("physician.insuranceGrade"));
	}

	@When("User clicks Submit")
	public void user_clicks_submit() {
		page().clickSubmit();
	}

	@When("User clicks Final Submission")
	public void user_clicks_final_submission() {
		page().clickFinalSubmission();
	}

	// ---------------- Verifications ----------------

	@Then("User should remain on Create Physician page")
	public void user_should_remain_on_create_physician_page() {
		Assert.assertTrue(page().isCreatePageDisplayed(),
				"User navigated away from Create Physician page. URL: " + getApplnUrl());
	}

	@Then("Physician should be created successfully")
	public void physician_should_be_created_successfully() {
		Assert.assertEquals(page().getErrorCount(), 0,
				"Validation errors present after Submit: " + page().getAllErrorMessages()
						+ " | Toast: '" + page().getLastToast() + "'");
		boolean found = page().isPhysicianFoundInSearch(physicianData().get("firstName"));
		Assert.assertTrue(found,
				"Created physician '" + physicianData().get("firstName")
						+ "' was not found in Physician search. Toast: '" + page().getLastToast() + "'");
	}

	// Success confirmation step moved to Common_StepDefination (shared with Office Staff)

	@Then("Created physician details should be saved for future scenarios")
	public void created_physician_details_should_be_saved_for_future_scenarios() {
		SAVED_PHYSICIAN.clear();
		SAVED_PHYSICIAN.putAll(currentPhysician);
		Assert.assertFalse(SAVED_PHYSICIAN.isEmpty(), "Saved physician details should not be empty");
	}

	@Then("Physician name validation message {string} should be displayed")
	public void physician_name_validation_message_should_be_displayed(String expectedMessage) {
		String firstErr = page().getFieldError("firstName");
		String lastErr = page().getFieldError("lastName");
		if (expectedMessage.equalsIgnoreCase("Mandatory fields required")) {
			Assert.assertFalse(firstErr.isEmpty(), "First Name validation message not displayed");
			Assert.assertFalse(lastErr.isEmpty(), "Last Name validation message not displayed");
		} else if (expectedMessage.toLowerCase().contains("first")) {
			Assert.assertTrue(firstErr.equalsIgnoreCase(expectedMessage),
					"Expected '" + expectedMessage + "' but was '" + firstErr + "'");
		} else if (expectedMessage.toLowerCase().contains("last")) {
			Assert.assertTrue(lastErr.equalsIgnoreCase(expectedMessage),
					"Expected '" + expectedMessage + "' but was '" + lastErr + "'");
		} else {
			Assert.assertTrue(page().getAllErrorMessages().toLowerCase().contains(expectedMessage.toLowerCase()),
					"Expected '" + expectedMessage + "' in errors: " + page().getAllErrorMessages());
		}
	}

	@Then("Physician should not be created")
	public void physician_should_not_be_created() {
		Assert.assertTrue(page().isCreatePageDisplayed(),
				"User navigated away from Create Physician page. URL: " + getApplnUrl());
		Assert.assertFalse(page().isSuccessMessageDisplayed(),
				"Physician was unexpectedly created. Toast: '" + page().getLastToast() + "'");
	}

	@Then("Email validation result should be {string}")
	public void email_validation_result_should_be(String validationResult) {
		if ("Valid".equalsIgnoreCase(validationResult)) {
			Assert.assertFalse(page().isFieldErrorDisplayed("email"),
					"Valid email was rejected with error: " + page().getFieldError("email"));
			Assert.assertTrue(page().isInputValid("email"),
					"Valid email failed HTML5 validation: " + physicianData().get("email"));
		} else {
			String fieldError = page().getFieldError("email");
			String browserValidationMsg = page().getInputValidationMessage("email");
			boolean rejected = !fieldError.isEmpty()
					|| (!page().isInputValid("email") && !browserValidationMsg.isEmpty());
			Assert.assertTrue(rejected,
					"Invalid email '" + physicianData().get("email") + "' was accepted without validation. Toast: '"
							+ page().getLastToast() + "'");
			Assert.assertFalse(page().isSuccessMessageDisplayed(),
					"Physician was created with invalid email '" + physicianData().get("email") + "'");
		}
	}

	// ---------------- Cross-module: Office Location + Physician (@ATC005)
	// ----------------

	@When("User creates a new Office Location with valid details")
	public void user_creates_a_new_office_location_with_valid_details() {
		locationPage().openCreateLocation();
		String facilityName = TestDataGenerator.facilityName();
		String first = TestDataGenerator.firstName();
		String last = TestDataGenerator.lastName();

		createdLocation.clear();
		createdLocation.put("facilityName", facilityName);
		createdLocation.put("firstName", first);
		createdLocation.put("lastName", last);
		createdLocation.put("address1", TestDataGenerator.address1());
		createdLocation.put("city", ConfigReader.get("location.city"));
		createdLocation.put("governorate", ConfigReader.get("location.governorate"));
		createdLocation.put("postalCode", TestDataGenerator.postalCode());
		createdLocation.put("dayPhone", TestDataGenerator.egyptPhone());
		createdLocation.put("email", TestDataGenerator.email(first, last));

		locationPage().enterLocationDetails(createdLocation);
		locationPage().clickContinue();
		Assert.assertTrue(locationPage().isConfirmationPageDisplayed(),
				"Office Location confirmation page was not displayed");
	}

	@When("User saves the Office Location")
	public void user_saves_the_office_location() {
		locationPage().clickCreateLocationBtn();
	}

	@Then("Newly created Office Location should be displayed successfully")
	public void newly_created_office_location_should_be_displayed_successfully() {
		Assert.assertTrue(locationPage().isSuccessDisplayed(),
				"Office Location creation success message not displayed. Alerts: " + locationPage().getAlertMessages());
		String locationIdText = locationPage().getLocationIdText();
		Assert.assertTrue(locationIdText.contains(createdLocation.get("facilityName")),
				"Created Office Location name not displayed. Actual: " + locationIdText);
	}

	@When("User navigates to Physician")
	public void user_navigates_to_physician() {
		page().openCreatePage();
	}

	// Select newly created Office Location step moved to Common_StepDefination (shared with Office Staff)

	@When("User completes all mandatory physician details with valid test data")
	public void user_completes_all_mandatory_physician_details_with_valid_test_data() {
		page().enterText("firstName", physicianData().get("firstName"));
		page().enterText("middleName", physicianData().get("middleName"));
		page().enterText("lastName", physicianData().get("lastName"));
		page().selectDropdownByText("specialtyCode", "Audiologist");

		// Keep address/city/governorate populated from Location 1 if present; fill any
		// empty/invalid fields
		if (page().getFieldValue("address1").isEmpty()) {
			page().enterText("address1", createdLocation.getOrDefault("address1", physicianData().get("address1")));
		}
		if (page().getFieldValue("city").isEmpty()) {
			page().enterText("city", createdLocation.getOrDefault("city", physicianData().get("city")));
		}
		if (page().getSelectedDropdownText("stateCode").isEmpty()) {
			page().selectDropdownByText("stateCode", "01");
		}
		if (!page().getFieldValue("zip").matches("\\d{5}")) {
			page().enterText("zip", createdLocation.getOrDefault("postalCode", physicianData().get("zip")));
		}
		if (!page().getFieldValue("dayPhone").startsWith("+20 ")) {
			page().enterText("dayPhone", createdLocation.getOrDefault("dayPhone", physicianData().get("dayPhone")));
		}
		if (page().getFieldValue("email").isEmpty()) {
			page().enterText("email", physicianData().get("email"));
		}

		page().enterText("userName", physicianData().get("userName"));
		page().enterText("password", physicianData().get("password"));
	}

	@Then("Created physician should be associated with the selected Office Location")
	public void created_physician_should_be_associated_with_the_selected_office_location() {
		String locationName = createdLocation.get("facilityName");
		String locationAddress = createdLocation.get("address1");

		// Already on Physician Search results from "Physician should be created
		// successfully"
		String rowText = page().getFirstSearchRowText();
		boolean matchedInSearch = rowText.contains(locationName) || rowText.contains(locationAddress);
		if (!matchedInSearch) {
			page().openFirstSearchResultForEdit();
			String selectedLoc = page().getSelectedDropdownText("locId1");
			String savedAddr = page().getFieldValue("address1");
			Assert.assertTrue(selectedLoc.contains(locationName) || savedAddr.contains(locationAddress),
					"Physician is not associated with Office Location '" + locationName
							+ "'. Location 1='" + selectedLoc + "', Address1='" + savedAddr + "', SearchRow='" + rowText
							+ "'");
		}
	}

	// ---------------- DOB minimum age validation (@PY006) ----------------

	@When("User enters Date of Birth for a person below 20 years")
	public void user_enters_date_of_birth_for_a_person_below_20_years() {
		// Dynamically generate a DOB for an 18-year-old (always below 20 years from
		// today)
		String underageDob = LocalDate.now().minusYears(18).toString();
		physicianData().put("dob", underageDob);
		page().enterDate("dob", underageDob);
	}

	@When("User completes all other mandatory fields with valid test data")
	public void user_completes_all_other_mandatory_fields_with_valid_test_data() {
		page().enterText("firstName", physicianData().get("firstName"));
		page().enterText("middleName", physicianData().get("middleName"));
		page().enterText("lastName", physicianData().get("lastName"));
		page().selectDropdownByText("specialtyCode", "Audiologist");
		page().enterText("address1", physicianData().get("address1"));
		page().enterText("city", physicianData().get("city"));
		page().selectDropdownByText("stateCode", "02");
		page().enterText("zip", physicianData().get("zip"));
		page().enterText("dayPhone", physicianData().get("dayPhone"));
		page().enterText("email", physicianData().get("email"));
		page().enterText("userName", physicianData().get("userName"));
		page().enterText("password", physicianData().get("password"));
	}

	@Then("DOB validation message {string} should be displayed")
	public void dob_validation_message_should_be_displayed(String expectedMessage) {
		String dobError = page().getFieldError("dob");
		String toast = page().getLastToast();
		boolean matched = dobError.toLowerCase().contains(expectedMessage.toLowerCase())
				|| toast.toLowerCase().contains(expectedMessage.toLowerCase());
		Assert.assertTrue(matched,
				"Expected DOB validation '" + expectedMessage + "' but field error='" + dobError
						+ "' and toast='" + toast + "' (entered DOB=" + physicianData().get("dob") + ")");
	}

	// ---------------- Clear button & attachments (@PY007) ----------------

	private String uploadedPhotoName;
	private String uploadedResumeName;

	@When("User uploads Photo Link and Resume Attachment files")
	public void user_uploads_photo_and_resume_attachment_files() throws IOException {
		Path uploadDir = Paths.get("target", "test-uploads").toAbsolutePath();
		Files.createDirectories(uploadDir);

		Path photo = uploadDir.resolve("physician-photo.png");
		Path resume = uploadDir.resolve("physician-resume.pdf");
		// Minimal valid PNG header and PDF header bytes
		Files.write(photo, new byte[] { (byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A });
		Files.writeString(resume, "%PDF-1.4\n%Test resume\n");

		uploadedPhotoName = photo.getFileName().toString();
		uploadedResumeName = resume.getFileName().toString();

		page().uploadPhotoAndResume(photo.toString(), resume.toString());
		Assert.assertTrue(page().isAttachmentDisplayed(uploadedPhotoName), "Photo was not attached before Clear");
		Assert.assertTrue(page().isAttachmentDisplayed(uploadedResumeName), "Resume was not attached before Clear");
	}

	@When("User clicks Clear on Physician page")
	public void user_clicks_clear_on_physician_page() {
		page().clickClear();
	}

	@Then("All entered Physician form fields should be cleared")
	public void all_entered_physician_form_fields_should_be_cleared() {
		for (String field : List.of("firstName", "lastName", "address1", "city", "zip", "email", "userName",
				"password")) {
			Assert.assertEquals(page().getFieldValue(field), "", "Field was not cleared: " + field);
		}
		Assert.assertEquals(page().getSelectedDropdownText("specialtyCode"), "", "Specialty was not cleared");
		Assert.assertEquals(page().getSelectedDropdownText("stateCode"), "", "Governorate was not cleared");
	}

	@Then("Photo Link and Resume Attachment should be cleared")
	public void photo_link_and_resume_attachment_should_be_cleared() {
		boolean photoStillPresent = page().isAttachmentDisplayed(uploadedPhotoName);
		boolean resumeStillPresent = page().isAttachmentDisplayed(uploadedResumeName);
		Assert.assertFalse(photoStillPresent || resumeStillPresent,
				"Clear button did not remove uploaded attachments (Photo present=" + photoStillPresent
						+ ", Resume present=" + resumeStillPresent + ")");
	}

	// ---------------- Search, Edit, Status, Delete (@PY008 - @PY010)
	// ----------------

	@When("User creates a new Physician with valid details")
	public void user_creates_a_new_physician_with_valid_details() {
		page().openCreatePage();
		user_completes_all_other_mandatory_fields_with_valid_test_data();
		page().clickSubmit();
		Assert.assertEquals(page().getErrorCount(), 0,
				"Validation errors while creating Physician: " + page().getAllErrorMessages());
		Assert.assertTrue(page().isPhysicianFoundInSearch(physicianData().get("firstName")),
				"Newly created Physician '" + physicianData().get("firstName") + "' not found in search");
	}

	@When("User opens Physician search page")
	public void user_opens_physician_search_page() {
		page().openSearchPage();
	}

	@When("User searches Physician by created First Name")
	public void user_searches_physician_by_created_first_name() {
		page().searchByFirstName(physicianData().get("firstName"));
	}

	@When("User clicks Edit for the matching Physician")
	public void user_clicks_edit_for_the_matching_physician() {
		page().openFirstSearchResultForEdit();
		Assert.assertTrue(page().isModifyPageDisplayed(), "Modify Physician page not displayed. URL: " + getApplnUrl());
	}

	@When("User updates Physician City to {string}")
	public void user_updates_physician_city_to(String updatedCity) {
		page().enterText("city", updatedCity);
		physicianData().put("city", updatedCity);
	}

	@Then("Physician search result should display updated City {string}")
	public void physician_search_result_should_display_updated_city(String expectedCity) {
		String rowText = page().getFirstSearchRowText();
		Assert.assertFalse(rowText.isEmpty(), "No Physician found after Edit");
		Assert.assertTrue(rowText.contains(expectedCity),
				"Updated City '" + expectedCity + "' not displayed in search result: " + rowText);
	}

	@When("User clicks Status for the matching Physician")
	public void user_clicks_status_for_the_matching_physician() {
		page().clickFirstRowAction("Status");
	}

	@When("User confirms the Physician status change")
	public void user_confirms_the_physician_status_change() {
		page().confirmModalAction("Yes, Change");
	}

	@Then("Physician status should be changed to {string}")
	public void physician_status_should_be_changed_to(String expectedStatus) {
		String rowText = page().getFirstSearchRowText();
		Assert.assertFalse(rowText.isEmpty(), "No Physician found after Status change");
		Assert.assertTrue(rowText.toUpperCase().contains(expectedStatus.toUpperCase()),
				"Expected status '" + expectedStatus + "' not displayed in row: " + rowText);
	}

	@When("User clicks Delete for the matching Physician")
	public void user_clicks_delete_for_the_matching_physician() {
		page().clickFirstRowAction("Delete");
	}

	@When("User confirms the Physician deletion")
	public void user_confirms_the_physician_deletion() {
		page().confirmModalAction("Delete");
	}

	@Then("Deleted Physician should not be displayed in search results")
	public void deleted_physician_should_not_be_displayed_in_search_results() {
		Assert.assertTrue(page().isNoRecordsDisplayed(),
				"Deleted Physician '" + physicianData().get("firstName")
						+ "' still appears in search results: " + page().getFirstSearchRowText());
	}

	// ---------------- Duplicate Physician prevention (@PY011) ----------------

	private void fillPhysicianFormWithNationalIdAndPhone() {
		user_completes_all_other_mandatory_fields_with_valid_test_data();
		page().enterText("ssn", physicianData().get("nationalId"));
		page().enterDate("dob", physicianData().get("dob"));
	}

	@When("User creates a new Physician with valid National ID and Phone Number")
	public void user_creates_a_new_physician_with_valid_national_id_and_phone_number() {
		// Use a fresh unique 14-digit National ID so the initial Physician creation succeeds cleanly
		physicianData().put("nationalId", TestDataGenerator.egyptNationalId());
		page().openCreatePage();
		fillPhysicianFormWithNationalIdAndPhone();
		page().clickSubmit();
		Assert.assertEquals(page().getErrorCount(), 0,
				"Validation errors while creating initial Physician: " + page().getAllErrorMessages()
						+ " | Toast: '" + page().getLastToast() + "'");
		Assert.assertTrue(page().isPhysicianFoundInSearch(physicianData().get("firstName")),
				"Initial Physician '" + physicianData().get("firstName") + "' was not found in search");
	}

	@When("User enters the same Physician data including National ID and Phone Number")
	public void user_enters_the_same_physician_data_including_national_id_and_phone_number() {
		fillPhysicianFormWithNationalIdAndPhone();
	}

	@Then("Duplicate Physician creation should be rejected")
	public void duplicate_physician_creation_should_be_rejected() {
		Assert.assertFalse(page().isSuccessMessageDisplayed(),
				"Duplicate Physician with same National ID '" + physicianData().get("nationalId")
						+ "' and Phone Number '" + physicianData().get("dayPhone")
						+ "' was unexpectedly created. Toast: '" + page().getLastToast() + "'");
		boolean hasErrorFeedback = page().getErrorCount() > 0 || !page().getLastToast().isEmpty();
		Assert.assertTrue(hasErrorFeedback && page().isCreatePageDisplayed(),
				"Expected duplicate rejection error and to remain on Create Physician page. Errors: "
						+ page().getAllErrorMessages() + " | Toast: '" + page().getLastToast()
						+ "' | URL: " + getApplnUrl());
	}

	@Then("A second Physician record with the same details should not be created")
	public void a_second_physician_record_with_the_same_details_should_not_be_created() {
		String firstName = physicianData().get("firstName");
		int count = page().countPhysiciansInSearch(firstName);
		Assert.assertEquals(count, 1,
				"Expected only 1 Physician record for '" + firstName
						+ "' (National ID: " + physicianData().get("nationalId")
						+ ", Phone: " + physicianData().get("dayPhone")
						+ "), but found: " + count);
	}

	// ---------------- Provider Details Tab (@PY012 - @PY016) ----------------

	Map<String, String> providerDetailsData = new LinkedHashMap<>();
	String selectedBillingAs = "";
	String selectedIfIndividualUse = "";

	private Map<String, String> buildValidProviderDetails() {
		Map<String, String> data = new LinkedHashMap<>();
		String suffix = TestDataGenerator.postalCode();
		data.put("ein", ConfigReader.get("physician.ein"));
		data.put("medicareNo", "MCR" + suffix);
		data.put("taxonomyCode", ConfigReader.get("physician.taxonomyCode"));
		data.put("bcbsNo", "BCBS" + suffix);
		data.put("medicaidNo", "MCD" + suffix);
		data.put("upinNo", "UPN" + suffix);
		data.put("tricareNo", "TRC" + suffix);
		data.put("cliaNo", "CLI" + suffix);
		data.put("specialtyLicenceNo", "SPL" + suffix);
		data.put("anesthesiaLicenceNo", "ANL" + suffix);
		data.put("dentistLicenceNo", "DNL" + suffix);
		return data;
	}

	@When("User enters all valid Provider Details fields and dropdown selections")
	public void user_enters_all_valid_provider_details_fields_and_dropdown_selections() {
		providerDetailsData = buildValidProviderDetails();
		providerDetailsData.forEach((key, value) -> page().enterProviderField(key, value));
		selectedBillingAs = page().selectFirstValidOptionByLabel("Billing As");
		selectedIfIndividualUse = page().selectFirstValidOptionByLabel("If Individual, Use");
	}

	@Then("Saved Provider Details should be displayed on Modify Physician page")
	public void saved_provider_details_should_be_displayed_on_modify_physician_page() {
		Assert.assertTrue(page().isProviderDetailsTabDisplayed(),
				"Provider Details tab not displayed on Modify Physician page");
		for (Map.Entry<String, String> entry : providerDetailsData.entrySet()) {
			String actual = page().getProviderFieldValue(entry.getKey());
			Assert.assertEquals(actual, entry.getValue(),
					"Saved Provider Details mismatch for field '" + entry.getKey() + "'");
		}
		if (!selectedBillingAs.isEmpty()) {
			Assert.assertEquals(page().getSelectedDropdownTextByLabel("Billing As"), selectedBillingAs,
					"Saved 'Billing As' selection did not persist on Modify Physician page");
		}
		if (!selectedIfIndividualUse.isEmpty()) {
			Assert.assertEquals(page().getSelectedDropdownTextByLabel("If Individual, Use"), selectedIfIndividualUse,
					"Saved 'If Individual, Use' selection did not persist on Modify Physician page");
		}
	}

	@When("User leaves all Provider Details fields empty")
	public void user_leaves_all_provider_details_fields_empty() {
		page().clearAllProviderFields();
	}

	@Then("All Provider Details fields and dropdowns should be cleared")
	public void all_provider_details_fields_and_dropdowns_should_be_cleared() {
		for (String key : page().getProviderFieldKeys()) {
			Assert.assertEquals(page().getProviderFieldValue(key), "",
					"Provider Details field was not cleared: " + key);
		}
		Assert.assertEquals(page().getSelectedDropdownTextByLabel("Billing As"), "",
				"'Billing As' dropdown was not cleared");
		Assert.assertEquals(page().getSelectedDropdownTextByLabel("If Individual, Use"), "",
				"'If Individual, Use' dropdown was not cleared");
	}

	@When("User clicks Cancel on Physician page")
	public void user_clicks_cancel_on_physician_page() {
		page().clickCancel();
	}

	@Then("User should navigate away from Create Physician page without creating Physician")
	public void user_should_navigate_away_from_create_physician_page_without_creating_physician() {
		Assert.assertFalse(page().isCreatePageDisplayed(),
				"User remained on Create Physician page after clicking Cancel. URL: " + getApplnUrl());
		Assert.assertFalse(page().isSuccessMessageDisplayed(),
				"Physician was unexpectedly created after clicking Cancel. Toast: '" + page().getLastToast() + "'");
	}

	// ---------------- Add Insurance Company Tab (@PY017 - @PY022) ----------------

	Map<String, String> row1InsuranceData = new LinkedHashMap<>();
	int windowCountBeforeViewInsurance = 1;

	private Map<String, String> buildInsuranceRowData() {
		Map<String, String> data = new LinkedHashMap<>();
		String suffix = TestDataGenerator.postalCode();
		data.put("company", ConfigReader.get("physician.insuranceCompany"));
		data.put("groupId", "GRP" + suffix);
		data.put("providerId", "PRV" + suffix);
		data.put("medicarePercent", ConfigReader.get("physician.insuranceMedicarePercent"));
		data.put("grade", ConfigReader.get("physician.insuranceGrade"));
		return data;
	}

	@When("User adds Insurance Company mapping with unique test data in row {int}")
	public void user_adds_insurance_company_mapping_with_unique_test_data_in_row(int rowIndex) {
		Map<String, String> data = buildInsuranceRowData();
		page().addInsuranceCompanyMappingForRow(
				rowIndex,
				data.get("company"),
				data.get("groupId"),
				data.get("providerId"),
				data.get("medicarePercent"),
				data.get("grade"));
		if (rowIndex == 1) {
			row1InsuranceData = data;
		}
	}

	@Then("Saved Insurance Company mapping should be displayed on Modify Physician page")
	public void saved_insurance_company_mapping_should_be_displayed_on_modify_physician_page() {
		Assert.assertTrue(page().getInsuranceRowCount() >= 1,
				"No Insurance Company mapping rows displayed on Modify Physician page");
		Assert.assertEquals(page().getInsuranceRowFieldValue(1, "Group Id"), row1InsuranceData.get("groupId"),
				"Saved Insurance Group Id mismatch on Modify Physician page");
		Assert.assertEquals(page().getInsuranceRowFieldValue(1, "Provider Id"), row1InsuranceData.get("providerId"),
				"Saved Insurance Physician/Provider Id mismatch on Modify Physician page");
		Assert.assertEquals(page().getInsuranceRowFieldValue(1, "%"), row1InsuranceData.get("medicarePercent"),
				"Saved Medicare Allowable % mismatch on Modify Physician page");
		Assert.assertEquals(page().getInsuranceRowFieldValue(1, "Grade"), row1InsuranceData.get("grade"),
				"Saved Insurance Grade mismatch on Modify Physician page");
	}

	@When("User clicks Add More on Add Insurance Company tab")
	public void user_clicks_add_more_on_add_insurance_company_tab() {
		page().clickAddMoreInsurance();
	}

	@Then("Insurance Company mapping table should have {int} rows")
	public void insurance_company_mapping_table_should_have_rows(int expectedRows) {
		Assert.assertEquals(page().getInsuranceRowCount(), expectedRows,
				"Unexpected number of rows in Insurance Company mapping table");
	}

	@When("User deletes Insurance Company mapping row {int}")
	public void user_deletes_insurance_company_mapping_row(int rowIndex) {
		page().deleteInsuranceRow(rowIndex);
	}

	@Then("Insurance Company mapping row 1 values should remain intact")
	public void insurance_company_mapping_row_1_values_should_remain_intact() {
		Assert.assertEquals(page().getInsuranceRowFieldValue(1, "Group Id"), row1InsuranceData.get("groupId"),
				"Row 1 Group Id changed after deleting row 2");
		Assert.assertEquals(page().getInsuranceRowFieldValue(1, "Provider Id"), row1InsuranceData.get("providerId"),
				"Row 1 Provider Id changed after deleting row 2");
		Assert.assertEquals(page().getInsuranceRowFieldValue(1, "%"), row1InsuranceData.get("medicarePercent"),
				"Row 1 Medicare % changed after deleting row 2");
		Assert.assertEquals(page().getInsuranceRowFieldValue(1, "Grade"), row1InsuranceData.get("grade"),
				"Row 1 Grade changed after deleting row 2");
	}

	@When("User adds Insurance Company mapping with Medicare Allowable percentage {string}")
	public void user_adds_insurance_company_mapping_with_medicare_allowable_percentage(String medicarePercent) {
		Map<String, String> data = buildInsuranceRowData();
		page().addInsuranceCompanyMappingForRow(
				1,
				data.get("company"),
				data.get("groupId"),
				data.get("providerId"),
				medicarePercent,
				data.get("grade"));
	}

	@Then("Invalid Medicare Allowable percentage {string} should be rejected")
	public void invalid_medicare_allowable_percentage_should_be_rejected(String invalidPercent) {
		Assert.assertFalse(page().isSuccessMessageDisplayed(),
				"Physician was unexpectedly created with out-of-range Medicare Allowable % '" + invalidPercent
						+ "'. Toast: '" + page().getLastToast() + "'");
		boolean stillOnCreate = page().isCreatePageDisplayed();
		boolean sanitized = stillOnCreate && !page().getInsuranceRowFieldValue(1, "%").equals(invalidPercent);
		boolean rejectedWithError = page().getErrorCount() > 0 || (stillOnCreate && !page().getLastToast().isEmpty());
		Assert.assertTrue(sanitized || rejectedWithError,
				"Out-of-range Medicare Allowable % '" + invalidPercent
						+ "' was accepted without validation. Errors: " + page().getAllErrorMessages()
						+ " | Toast: '" + page().getLastToast() + "' | URL: " + getApplnUrl());
	}

	@When("User clicks View Insurance Companies")
	public void user_clicks_view_insurance_companies() {
		windowCountBeforeViewInsurance = allWindows().size();
		page().clickViewInsuranceCompanies();
	}

	@Then("Insurance Companies list or view should be displayed")
	public void insurance_companies_list_or_view_should_be_displayed() {
		boolean openedNewWindow = allWindows().size() > windowCountBeforeViewInsurance;
		boolean openedModal = page().isModalOrDrawerDisplayed();
		boolean navigatedAway = !page().isCreatePageDisplayed();
		Assert.assertTrue(openedNewWindow || openedModal || navigatedAway,
				"Clicking 'View Insurance Companies' did not open a modal, new tab, or Insurance Companies page. URL: "
						+ getApplnUrl());
	}

	@Then("Insurance Company mapping fields should be cleared")
	public void insurance_company_mapping_fields_should_be_cleared() {
		Assert.assertEquals(page().getInsuranceRowFieldValue(1, "Group Id"), "", "Group Id was not cleared");
		Assert.assertEquals(page().getInsuranceRowFieldValue(1, "Provider Id"), "", "Provider Id was not cleared");
		Assert.assertEquals(page().getInsuranceRowFieldValue(1, "%"), "", "Medicare Allowable % was not cleared");
		Assert.assertEquals(page().getInsuranceRowFieldValue(1, "Grade"), "", "Grade was not cleared");
		Assert.assertEquals(page().getInsuranceRowSelectedCompany(1), "", "Insurance Company dropdown was not cleared");
	}

	// ---------------- Cross-module: Insurance Company + Physician (@PY023) ----------------

	@When("User creates a new Practice Insurance Company using Insurance Company module")
	public void user_creates_a_new_practice_insurance_company_using_insurance_company_module() {
		String baseUrl = ConfigReader.get("app.url").replaceAll("/$", "");
		insurancePage().navigateToCreateInsuranceCompanyViaMenu(baseUrl);
		Assert.assertTrue(insurancePage().isOnCreateInsurancePage(),
				"Create Practice Insurance Company page did not load. URL: " + getApplnUrl());

		String suffix = TestDataGenerator.postalCode();
		createdInsuranceCompanyName = "AutoPhyIns " + TestDataGenerator.lastName() + " " + suffix;
		Map<String, String> insData = new LinkedHashMap<>();
		insData.put("companyName", createdInsuranceCompanyName);
		insData.put("address1", TestDataGenerator.address1());
		insData.put("city", ConfigReader.get("location.city"));
		insData.put("governorate", ConfigReader.get("location.governorate"));
		insData.put("postalCode", suffix);
		insData.put("availityPayorId", "AV" + suffix + "1");

		insurancePage().enterDetails(insData);
		insurancePage().clickSubmit();
		Assert.assertTrue(insurancePage().isConfirmStepDisplayed(),
				"Insurance Company Confirm step was not displayed. Errors: "
						+ insurancePage().getAllValidationErrors());
		insurancePage().clickConfirmAndCreate();
	}

	@Then("Newly created Practice Insurance Company should be saved successfully")
	public void newly_created_practice_insurance_company_should_be_saved_successfully() {
		Assert.assertTrue(insurancePage().isCompleteStepDisplayed(),
				"Practice Insurance Company creation did not reach Complete step. Alerts: "
						+ insurancePage().getAlertMessages());
	}

	@When("User maps the newly created Practice Insurance Company to the Physician")
	public void user_maps_the_newly_created_practice_insurance_company_to_the_physician() {
		Assert.assertFalse(createdInsuranceCompanyName.isEmpty(),
				"No newly created Practice Insurance Company available to map");
		Map<String, String> data = buildInsuranceRowData();
		data.put("company", createdInsuranceCompanyName);
		String selected = page().mapExactInsuranceCompanyForRow(
				1,
				createdInsuranceCompanyName,
				data.get("groupId"),
				data.get("providerId"),
				data.get("medicarePercent"),
				data.get("grade"));
		Assert.assertTrue(selected.toLowerCase().contains(createdInsuranceCompanyName.toLowerCase()),
				"Newly created Insurance Company '" + createdInsuranceCompanyName
						+ "' was not selectable in Physician Add Insurance Company dropdown. Selected: '" + selected + "'");
		row1InsuranceData = data;
	}

	@Then("Created physician should be associated with the newly created Practice Insurance Company")
	public void created_physician_should_be_associated_with_the_newly_created_practice_insurance_company() {
		// Already on Physician Search results from "Physician should be created successfully"
		page().openFirstSearchResultForEdit();
		String associatedText = insurancePage().getPhysicianAssociatedInsuranceText();
		boolean matchedInView = associatedText.toLowerCase().contains(createdInsuranceCompanyName.toLowerCase());
		if (!matchedInView) {
			String selectedInRow = page().getInsuranceRowSelectedCompany(1);
			Assert.assertTrue(selectedInRow.toLowerCase().contains(createdInsuranceCompanyName.toLowerCase()),
					"Created Physician is not associated with newly created Insurance Company '"
							+ createdInsuranceCompanyName + "'. Row company='" + selectedInRow + "'");
		}
	}
}
