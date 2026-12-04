@Physician
Feature: Physician Management
  As an authorized staff user
  I want to create, search, view and modify physician records
  So that physician information is maintained correctly

  Background:
    Given User launches the application login page
    When User enters valid staff credentials "${staff.username}" and "${staff.password}"
    And User clicks Authorized Login
    Then User should navigate to staff dashboard "${staff.displayName}"

  @Smoke @Sanity @Regression @PY001
  Scenario: Validate mandatory fields
    When User navigates to Practice Details
    And User opens Physician
    And User opens Create Physician page
    And User leaves all mandatory fields empty
    And User clicks Submit
    Then Mandatory field validation messages should be displayed
    And User should remain on Create Physician page


  @Smoke @Sanity @Regression @PY002
  Scenario: Create Physician with dynamic test data
    When User navigates to Practice Details
    And User opens Physician
    And User opens Create Physician page
    And User selects Physician Type "Practice Rendering Physician/Provider"
    And User enters generated physician First Name, Middle Name and Last Name
    And User selects Specialty "Audiologist"
    And User enters generated Address, City, Email and Contact Number
    And User selects Governorate "02"
    And User enters National ID using valid test data
    And User enters valid Date of Birth
    And User configures Practice and Access details
    And User enters generated Username and valid Password
    And User navigates to Provider Details
    And User enters valid Provider Identification and Billing details
    And User enters valid Regulatory Authority details
    And User navigates to Add Insurance Company
    And User selects Default Physician Provider ID "Other"
    And User adds Insurance Company mapping using configured test data
    And User clicks Final Submission
    Then Physician should be created successfully
    And Success confirmation should be displayed
    And Created physician details should be saved for future scenarios


  @Sanity @Regression @PY003
  Scenario Outline: Validate mandatory First and Last Name fields
    When User navigates to Practice Details
    And User opens Physician
    And User opens Create Physician page
    And User enters First Name "<firstName>"
    And User enters Last Name "<lastName>"
    And User completes remaining mandatory fields
    And User clicks Submit
    Then Physician name validation message "<expectedMessage>" should be displayed
    And Physician should not be created

    Examples:
      | firstName | lastName | expectedMessage           |
      |           | Smith    | First Name is required    |
      | John      |          | Last Name is required     |
      |           |          | Mandatory fields required |

  @Regression @PY004
  Scenario Outline: Validate physician email address
    When User navigates to Practice Details
    And User opens Physician
    And User opens Create Physician page
    And User enters generated physician details
    And User enters email "<email>"
    And User completes remaining mandatory fields
    And User clicks Submit
    Then Email validation result should be "<validationResult>"

    Examples:
      | email               | validationResult |
      | physician@gmail.com | Valid            |
      | physician.gmail.com | Invalid          |
      | physician@          | Invalid          |
      | physician           | Invalid          |


  @Sanity @Regression @PY005
  Scenario: Verify Physician creation with newly created Office Location
    When User navigates to Practice Details
    And User opens Office Location
    And User creates a new Office Location with valid details
    And User saves the Office Location
    Then Newly created Office Location should be displayed successfully
    When User navigates to Physician
    And User opens Create Physician page
    And User selects the newly created Office Location
    And User completes all mandatory physician details with valid test data
    And User clicks Final Submission
    Then Physician should be created successfully
    And Created physician should be associated with the selected Office Location


  @Regression @PY006
  Scenario: Validate minimum age requirement for Physician DOB
    When User navigates to Practice Details
    And User opens Physician
    And User opens Create Physician page
    And User enters Date of Birth for a person below 20 years
    And User completes all other mandatory fields with valid test data
    And User clicks Submit
    Then DOB validation message "Physician should be at least 20 years old" should be displayed
    And Physician should not be created


  @Regression @PY007
  Scenario: Clear button should reset all physician fields including Photo Link and Resume Attachment
    When User navigates to Practice Details
    And User opens Physician
    And User opens Create Physician page
    And User completes all other mandatory fields with valid test data
    And User uploads Photo Link and Resume Attachment files
    And User clicks Clear on Physician page
    Then All entered Physician form fields should be cleared
    And Photo Link and Resume Attachment should be cleared


  @Smoke @Sanity @Regression @PY008
  Scenario: Search and edit an existing Physician
    When User creates a new Physician with valid details
    And User opens Physician search page
    And User searches Physician by created First Name
    And User clicks Edit for the matching Physician
    And User updates Physician City to "Giza"
    And User clicks Submit
    And User opens Physician search page
    And User searches Physician by created First Name
    Then Physician search result should display updated City "Giza"

  @Sanity @Regression @PY009
  Scenario: Search and change status of an existing Physician
    When User creates a new Physician with valid details
    And User opens Physician search page
    And User searches Physician by created First Name
    And User clicks Status for the matching Physician
    And User confirms the Physician status change
    And User searches Physician by created First Name
    Then Physician status should be changed to "INACTIVE"

  @Sanity @Regression @PY010
  Scenario: Search and delete an existing Physician
    When User creates a new Physician with valid details
    And User opens Physician search page
    And User searches Physician by created First Name
    And User clicks Delete for the matching Physician
    And User confirms the Physician deletion
    And User searches Physician by created First Name
    Then Deleted Physician should not be displayed in search results

  @Regression @PY011
  Scenario: Prevent duplicate Physician creation with same National ID and Phone Number
    When User creates a new Physician with valid National ID and Phone Number
    And User opens Create Physician page
    And User enters the same Physician data including National ID and Phone Number
    And User clicks Submit
    Then Duplicate Physician creation should be rejected
    And A second Physician record with the same details should not be created

  # ==================== Provider Details Tab Scenarios ====================

  @Sanity @Regression @PY012
  Scenario: Create Physician with complete Provider Details and verify saved data persists on Edit
    When User navigates to Practice Details
    And User opens Physician
    And User opens Create Physician page
    And User completes all other mandatory fields with valid test data
    And User navigates to Provider Details
    And User enters all valid Provider Details fields and dropdown selections
    And User clicks Submit
    Then Physician should be created successfully
    When User opens Physician search page
    And User searches Physician by created First Name
    And User clicks Edit for the matching Physician
    And User navigates to Provider Details
    Then Saved Provider Details should be displayed on Modify Physician page

  @Regression @PY013
  Scenario: Submitting from Provider Details tab with all mandatory fields empty should block creation
    When User navigates to Practice Details
    And User opens Physician
    And User opens Create Physician page
    And User navigates to Provider Details
    And User leaves all Provider Details fields empty
    And User clicks Submit
    Then Physician should not be created

  @Regression @PY014
  Scenario: Create Physician with valid Physician details and blank Provider Details fields
    When User navigates to Practice Details
    And User opens Physician
    And User opens Create Physician page
    And User completes all other mandatory fields with valid test data
    And User navigates to Provider Details
    And User leaves all Provider Details fields empty
    And User clicks Submit
    Then Physician should be created successfully

  @Regression @PY015
  Scenario: Clear button resets all Provider Details fields and dropdowns
    When User navigates to Practice Details
    And User opens Physician
    And User opens Create Physician page
    And User navigates to Provider Details
    And User enters all valid Provider Details fields and dropdown selections
    And User clicks Clear on Physician page
    Then All Provider Details fields and dropdowns should be cleared

  @Regression @PY016
  Scenario: Cancel button on Provider Details navigates away without creating Physician
    When User navigates to Practice Details
    And User opens Physician
    And User opens Create Physician page
    And User navigates to Provider Details
    And User enters all valid Provider Details fields and dropdown selections
    And User clicks Cancel on Physician page
    Then User should navigate away from Create Physician page without creating Physician

  # ==================== Add Insurance Company Tab Scenarios ====================

  @Sanity @Regression @PY017
  Scenario: Create Physician with Insurance Company mapping and verify saved data persists on Edit
    When User navigates to Practice Details
    And User opens Physician
    And User opens Create Physician page
    And User completes all other mandatory fields with valid test data
    And User navigates to Add Insurance Company
    And User selects Default Physician Provider ID "Other"
    And User adds Insurance Company mapping with unique test data in row 1
    And User clicks Final Submission
    Then Physician should be created successfully
    When User opens Physician search page
    And User searches Physician by created First Name
    And User clicks Edit for the matching Physician
    And User navigates to Add Insurance Company
    Then Saved Insurance Company mapping should be displayed on Modify Physician page

  @Regression @PY018
  Scenario: Add multiple Insurance Company rows using Add More and delete a row
    When User navigates to Practice Details
    And User opens Physician
    And User opens Create Physician page
    And User navigates to Add Insurance Company
    And User adds Insurance Company mapping with unique test data in row 1
    And User clicks Add More on Add Insurance Company tab
    Then Insurance Company mapping table should have 2 rows
    When User adds Insurance Company mapping with unique test data in row 2
    And User deletes Insurance Company mapping row 2
    Then Insurance Company mapping table should have 1 rows
    And Insurance Company mapping row 1 values should remain intact

  @Regression @PY019
  Scenario: Final Submission from Add Insurance Company without mandatory Physician details should block creation
    When User navigates to Practice Details
    And User opens Physician
    And User opens Create Physician page
    And User navigates to Add Insurance Company
    And User adds Insurance Company mapping using configured test data
    And User clicks Final Submission
    Then Physician should not be created

  @Regression @PY020
  Scenario Outline: Validate Medicare Allowable percentage rejects out-of-range values
    When User navigates to Practice Details
    And User opens Physician
    And User opens Create Physician page
    And User completes all other mandatory fields with valid test data
    And User navigates to Add Insurance Company
    And User adds Insurance Company mapping with Medicare Allowable percentage "<medicarePercent>"
    And User clicks Final Submission
    Then Invalid Medicare Allowable percentage "<medicarePercent>" should be rejected

    Examples:
      | medicarePercent |
      | -10             |
      | 150             |

  @Regression @PY021
  Scenario: Verify View Insurance Companies opens Insurance Companies view
    When User navigates to Practice Details
    And User opens Physician
    And User opens Create Physician page
    And User navigates to Add Insurance Company
    And User clicks View Insurance Companies
    Then Insurance Companies list or view should be displayed

  @Regression @PY022
  Scenario: Clear button resets Insurance Company mapping fields
    When User navigates to Practice Details
    And User opens Physician
    And User opens Create Physician page
    And User navigates to Add Insurance Company
    And User selects Default Physician Provider ID "Tax Id"
    And User adds Insurance Company mapping with unique test data in row 1
    And User clicks Clear on Physician page
    Then Insurance Company mapping fields should be cleared

  @Sanity @Regression @PY023
  Scenario: Verify Physician creation with newly created Practice Insurance Company
    When User navigates to Practice Details
    And User creates a new Practice Insurance Company using Insurance Company module
    Then Newly created Practice Insurance Company should be saved successfully
    When User navigates to Physician
    And User opens Create Physician page
    And User completes all other mandatory fields with valid test data
    And User navigates to Add Insurance Company
    And User selects Default Physician Provider ID "Other"
    And User maps the newly created Practice Insurance Company to the Physician
    And User clicks Final Submission
    Then Physician should be created successfully
    And Created physician should be associated with the newly created Practice Insurance Company
