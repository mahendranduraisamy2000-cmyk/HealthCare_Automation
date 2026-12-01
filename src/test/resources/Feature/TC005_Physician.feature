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

  @Critical @Smoke @PY001
  Scenario: Validate mandatory fields
    When User navigates to Practice Details
    And User opens Physician
    And User opens Create Physician page
    And User leaves all mandatory fields empty
    And User clicks Submit
    Then Mandatory field validation messages should be displayed
    And User should remain on Create Physician page


  @Critical @Smoke @PY002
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


  @Critical @PY003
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


  @Critical @Regression @PY005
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


  @Critical @Regression @PY008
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

  @Critical @Regression @PY009
  Scenario: Search and change status of an existing Physician
    When User creates a new Physician with valid details
    And User opens Physician search page
    And User searches Physician by created First Name
    And User clicks Status for the matching Physician
    And User confirms the Physician status change
    And User searches Physician by created First Name
    Then Physician status should be changed to "INACTIVE"

  @Critical @Regression @PY010
  Scenario: Search and delete an existing Physician
    When User creates a new Physician with valid details
    And User opens Physician search page
    And User searches Physician by created First Name
    And User clicks Delete for the matching Physician
    And User confirms the Physician deletion
    And User searches Physician by created First Name
    Then Deleted Physician should not be displayed in search results
