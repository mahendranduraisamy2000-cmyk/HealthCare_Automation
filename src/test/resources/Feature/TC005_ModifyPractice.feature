@ModifyPractice
Feature: Modify Practice
  As an authorized Office Manager
  I want to view, validate, and manage Practice Profile and Default Workflow Settings
  So that practice configuration stays accurate and consistent with legacy behavior

  Background:
    Given User launches the application login page
    When User enters valid staff credentials "${staff.username}" and "${staff.password}"
    And User clicks Authorized Login
    Then User should navigate to staff dashboard "${staff.displayName}"

  @MP001
  Scenario: Modify Practice Company Profile page loads with all elements
    When User navigates to Modify Practice page
    Then Modify Practice Company Profile page should load for "NEW VALUE HOSPITAL"

  @MP002
  Scenario: Verify pre-populated Headquarters and Billing address details
    When User navigates to Modify Practice page
    Then pre-populated Headquarters and Billing address details should be displayed

  @MP003
  Scenario: Verify pre-populated Medicine Discounts and Group IDs
    When User navigates to Modify Practice page
    Then pre-populated Medicine Discounts and Group IDs should be displayed

  @MP004
  Scenario: Verify pre-populated Management Profile and read-only Administrative Account
    When User navigates to Modify Practice page
    Then pre-populated Management Profile details should be displayed with read-only account "HOSPVALUE01"

  @MP005
  Scenario: Copy Address to Billing copies Headquarters address into Billing fields
    When User navigates to Modify Practice page
    And User clicks Copy Address to Billing on Modify Practice page
    Then Billing address fields should match Headquarters address fields

  @MP006
  Scenario: Next Step navigates to Default Settings & Workflow tab and Previous returns to Company Profile
    When User navigates to Modify Practice page
    And User clicks Next Step on Modify Practice page
    Then Default Settings & Workflow tab should be active with all settings displayed
    When User clicks Previous on Default Settings & Workflow tab
    Then Company Profile tab should become active on Modify Practice page

  @MP007
  Scenario: Direct tab switching between Company Profile and Default Settings & Workflow
    When User navigates to Modify Practice page
    And User clicks Default Settings & Workflow tab directly
    Then Default Settings & Workflow tab should be active with all settings displayed

  @MP008
  Scenario: Validate mandatory fields and warning toast after clearing form via Reset
    When User navigates to Modify Practice page
    And User clicks Reset on Modify Practice page
    And User clicks Next Step on Modify Practice page
    Then Modify Practice mandatory validation errors and warning toast should be displayed

  @MP009
  Scenario: Validate whitespace-only Practice Legal Name and Main Address 1 are rejected
    When User navigates to Modify Practice page
    And User enters "   " into Modify Practice field "prName"
    And User enters "   " into Modify Practice field "pAddress1"
    And User clicks Next Step on Modify Practice page
    Then Modify Practice validation error "Only spaces are not allowed for Name" should be displayed
    And Modify Practice validation error "Only spaces are not allowed for Address" should be displayed

  @MP010
  Scenario: Validate invalid Practice Email Id format is rejected
    When User navigates to Modify Practice page
    And User enters "invalid-email-format" into Modify Practice field "ptEmail"
    And User clicks Next Step on Modify Practice page
    Then Modify Practice validation error "Specify valid Email Id" should be displayed

  @MP011
  Scenario: Validate invalid Office Manager Email Id format is rejected
    When User navigates to Modify Practice page
    And User enters "bad-om-email" into Modify Practice field "omEmail"
    And User clicks Next Step on Modify Practice page
    Then Modify Practice validation error "Specify valid Email Id" should be displayed

  @MP012
  Scenario: Validate NPI must be 10 digits
    When User navigates to Modify Practice page
    And User enters "12345" into Modify Practice field "npi"
    And User clicks Next Step on Modify Practice page
    Then Modify Practice validation error "NPI should be 10 digits" should be displayed

  @MP013
  Scenario: Validate Office Manager First Name rejects digits
    When User navigates to Modify Practice page
    And User enters "12345" into Modify Practice field "omFirstName"
    And User clicks Next Step on Modify Practice page
    Then Modify Practice validation error "Only alphabets are allowed for First Name" should be displayed

  @MP014
  Scenario: Show and hide Secure Password on Modify Practice page
    When User navigates to Modify Practice page
    Then Modify Practice Secure Password should be hidden
    When User clicks Modify Practice password visibility icon
    Then Modify Practice Secure Password should be visible
    When User clicks Modify Practice password visibility icon
    Then Modify Practice Secure Password should be hidden

  @MP015
  Scenario: Select Network Type, Organization Type, Practice Type, and Sex dropdowns
    When User navigates to Modify Practice page
    And User selects Modify Practice dropdown "networkType" option "In Network"
    And User selects Modify Practice dropdown "orgCode" option "Clinic"
    And User selects Modify Practice dropdown "practype" option "SHR"
    And User selects Modify Practice dropdown "omSex" option "F"
    Then Modify Practice dropdown "networkType" should display "In Network"
    And Modify Practice dropdown "orgCode" should display "Clinic"
    And Modify Practice dropdown "practype" should display "SHR"
    And Modify Practice dropdown "omSex" should display "F"

  @MP016
  Scenario: Verify field maximum length limits on Company Profile
    When User navigates to Modify Practice page
    And User enters "12345678901234567890" into Modify Practice field "pCity"
    And User enters "123456789" into Modify Practice field "pZip"
    And User enters "123456789012345" into Modify Practice field "npi"
    And User enters "ABCD" into Modify Practice field "omMiddleName"
    Then Modify Practice field "pCity" should enforce maximum length 16
    And Modify Practice field "pZip" should enforce maximum length 5
    And Modify Practice field "npi" should enforce maximum length 10
    And Modify Practice field "omMiddleName" should enforce maximum length 1

  @MP017
  Scenario: Edit Medicine Discounts and Practice Description retain entered values
    When User navigates to Modify Practice page
    And User enters "12.50" into Modify Practice field "localDrugDiscount"
    And User enters "Test Hospital Description" into Modify Practice field "prDesc"
    Then Modify Practice field "localDrugDiscount" should retain value "12.50"
    And Modify Practice field "prDesc" should retain value "Test Hospital Description"

  @MP018
  Scenario: Change Headquarters Country dropdown on Modify Practice page
    When User navigates to Modify Practice page
    And User selects Modify Practice Country "pcountry" option "United States"
    Then Modify Practice dropdown "pcountry" should display "United States"

  @MP019
  Scenario: Toggle Automation & Workflow radio options and Fee Calculation radio on Default Settings tab
    When User navigates to Modify Practice page
    And User clicks Default Settings & Workflow tab directly
    And User sets Modify Practice Tab 2 radio "practiceDefaults_aucpt" to "N"
    And User sets Modify Practice Tab 2 radio "practiceDefaults_vsuperbill" to "Y"
    And User sets Modify Practice Tab 2 radio "practiceDefaults_plocation" to "PA"
    Then Modify Practice Tab 2 radio "practiceDefaults_aucpt" should have "N" selected
    And Modify Practice Tab 2 radio "practiceDefaults_vsuperbill" should have "Y" selected
    And Modify Practice Tab 2 radio "practiceDefaults_plocation" should have "PA" selected

  @MP020
  Scenario: Toggle Authorization checkboxes and edit Footer Message on Default Settings tab
    When User navigates to Modify Practice page
    And User clicks Default Settings & Workflow tab directly
    And User toggles Modify Practice authorization checkbox "E-Prescribe Authorization"
    And User enters "Standard Hospital Footer Note" into Modify Practice field "practiceDefaults_foot"
    Then Modify Practice authorization checkbox "E-Prescribe Authorization" state should be toggled
    And Modify Practice field "practiceDefaults_foot" should retain value "Standard Hospital Footer Note"

  @MP021
  Scenario: Verify Tab 2 Default Settings dropdowns and max length restrictions
    When User navigates to Modify Practice page
    And User clicks Default Settings & Workflow tab directly
    And User selects Modify Practice dropdown "practiceDefaults_isresallowbeforepay" option "Yes"
    And User selects Modify Practice dropdown "practiceDefaults_ruleCheck" option "No"
    And User enters "123456" into Modify Practice field "practiceDefaults_areacode"
    And User enters "12345" into Modify Practice field "practiceDefaults_medlocality"
    Then Modify Practice dropdown "practiceDefaults_isresallowbeforepay" should display "Yes"
    And Modify Practice dropdown "practiceDefaults_ruleCheck" should display "No"
    And Modify Practice field "practiceDefaults_areacode" should enforce maximum length 3
    And Modify Practice field "practiceDefaults_medlocality" should enforce maximum length 2

  @MP022
  Scenario: Cancel and Back buttons return to Office Manager Home without saving
    When User navigates to Modify Practice page
    And User clicks Cancel on Modify Practice page
    Then User should return to Office Manager Home page
    When User navigates to Modify Practice page
    And User clicks Back on Modify Practice page
    Then User should return to Office Manager Home page

  @MP023 @LegacyParityBug
  Scenario: Office Manager Date of Birth should be pre-populated as in legacy Modify Practice
    When User navigates to Modify Practice page
    Then Office Manager Date of Birth should be pre-populated with legacy value "12/12/1990"

  @MP024 @LegacyParityBug
  Scenario: Unset Group IDs should load blank instead of zero as in legacy Modify Practice
    When User navigates to Modify Practice page
    Then optional Group IDs Medicare, Medicaid, BCBS, and Tricare should be blank instead of zero as in legacy

  @MP025 @LegacyParityBug
  Scenario: Secure Password field should be editable as in legacy Modify Practice
    When User navigates to Modify Practice page
    Then Secure Password field should be editable as in legacy Modify Practice

  @MP026 @LegacyParityBug
  Scenario: Reset button should restore loaded Practice values instead of wiping the form
    When User navigates to Modify Practice page
    And User enters "TEMP EDIT NAME" into Modify Practice field "prName"
    And User clicks Reset on Modify Practice page
    Then Reset button should restore loaded Practice Name "NEW VALUE HOSPITAL" instead of wiping the form

  @MP027 @LegacyParityBug
  Scenario: Network Type mandatory indicator and Billing Agent default should match legacy
    When User navigates to Modify Practice page
    Then Network Type should be marked mandatory and Billing Agent Name should default to "NONE" as in legacy

  @MP028 @LegacyParityBug
  Scenario: Tax ID format, City alphabets-only, and OM Last Name whitespace validations should match legacy
    When User navigates to Modify Practice page
    And User enters "123" into Modify Practice field "pgTaxId"
    And User enters "12345" into Modify Practice field "pCity"
    And User enters "   " into Modify Practice field "omLastName"
    And User clicks Next Step on Modify Practice page
    Then Tax ID format, City alphabets-only, and Office Manager Last Name whitespace validations should trigger as in legacy

  @MP029 @LegacyParityBug
  Scenario: Management Profile First Name, Last Name, and Ext should enforce legacy max lengths
    When User navigates to Modify Practice page
    Then Management Profile First Name, Last Name, and Ext should enforce legacy maxlength limits 16, 16, and 5

  @MP030 @LegacyParityBug
  Scenario: Header practice banner and Delinquent Alert currency should match legacy Egypt localization
    When User navigates to Modify Practice page
    Then Modify Practice header should display Practice Name "NEW VALUE HOSPITAL" and Delinquent Alert should not hardcode USD symbol
