@ModifyPatientDemographics
Feature: Modify Patient Demographics
  As an authorized healthcare office manager
  I want to edit and validate existing patient demographic details from Select Patient search results
  So that patient records remain accurate, complete, and secure

  Background:
    Given user launches the application
    And user logs in with valid credentials
    And user opens Modify Patient Demographics for configured test patient


  @MPD001 @Positive @Smoke @High
  Scenario: Open Modify Patient Demographics from Select Patient results and verify pre-populated data
    Then Modify Patient Demographics page should be displayed with breadcrumb
    And pre-populated patient demographic fields should match the selected patient record

  @MPD002 @Positive @Smoke @High
  Scenario: Update patient Name fields and verify persistence
    When user updates demographics Middle Name to "Kumar"
    And user clicks Save Demographics button
    Then demographics update should succeed cleanly
    And updated demographics Middle Name "Kumar" should persist on reload and be restored

  @MPD003 @Positive @High
  Scenario: Update Date of Birth and verify automatic read-only Age recalculation
    Then demographics Age field should be read-only and Practice field should be locked
    When user updates demographics Date of Birth to "08/12/2015"
    Then demographics Age field should automatically recalculate
    When user clicks Save Demographics button
    Then demographics update should succeed cleanly
    And demographics Date of Birth should be restored to original value

  @MPD004 @Positive @High
  Scenario: Update National ID with a valid unique 14-digit formatted ID
    When user updates demographics National ID to "3-433423-42-3545-9"
    And user clicks Save Demographics button
    Then demographics update should succeed cleanly
    And updated demographics National ID "3-433423-42-3545-9" should persist on reload and be restored

  @MPD005 @Positive @High
  Scenario: Update Address and Contact details and verify persistence
    When user updates demographics Address 2 to "Suite 204"
    And user toggles demographics WhatsApp No to "No"
    And user clicks Save Demographics button
    Then demographics update should succeed cleanly
    And updated demographics Address 2 "Suite 204" should persist on reload and be restored

  @MPD006 @Positive @High
  Scenario: Switch patient coverage radio between Self, Insured, and Discount Card
    When user selects demographics coverage radio "Insured"
    Then demographics form should expand for "Insured" coverage
    When user selects demographics coverage radio "Discount Card"
    Then demographics form should expand for "Discount Card" coverage
    When user selects demographics coverage radio "Self"
    Then demographics coverage radio "Self" should be selected

  @MPD007 @Positive @High
  Scenario: Verify Cancel button discards unsaved changes and returns to Select Patient
    When user updates demographics First Name to "UnsavedEdit"
    And user updates demographics City to "UnsavedCity"
    And user clicks demographics Cancel button
    Then user should be returned to Select Patient page
    And reopening Modify Patient Demographics should show original First Name and City

  @MPD008 @Positive @High
  Scenario: Verify saved demographic updates reflect in Select Patient Search Results
    When user updates demographics First Name to "karthitest"
    And user clicks Save Demographics button
    Then demographics update should succeed cleanly
    And Select Patient search results should reflect updated First Name "karthitest" and restore original


  @MPD009 @Negative @High
  Scenario: Submit form with empty mandatory First Name or Last Name
    When user clears demographics First Name field
    And user clears demographics Last Name field
    And user clicks Save Demographics button
    Then demographics inline validation error should block save

  @MPD010 @Negative @High
  Scenario: Submit form with blank or invalidly formatted National ID
    When user updates demographics National ID to "12345"
    And user clicks Save Demographics button
    Then demographics inline validation error should mention "National ID"

  @MPD011 @Negative @High
  Scenario: Update National ID to a duplicate value belonging to another existing patient
    When user enters another patient's existing National ID in demographics
    And user clicks Save Demographics button
    Then demographics duplicate or error handling should protect patient record and restore original

  @MPD012 @Negative @High
  Scenario: Submit form with empty Date of Birth
    When user clears demographics Date of Birth field
    And user clicks Save Demographics button
    Then demographics inline validation error should block save

  @MPD013 @Negative @High
  Scenario: Submit form with empty Address 1, empty City, or invalid Mobile number
    When user clears demographics Address 1 field
    And user clears demographics City field
    And user updates demographics Mobile to "1234"
    And user clicks Save Demographics button
    Then demographics inline validation error should mention "Mobile"

  @MPD014 @Negative @High
  Scenario Outline: Submit form with malformed Email address
    When user updates demographics Email to "<invalidEmail>"
    And user clicks Save Demographics button
    Then demographics inline validation error should mention "email"

    Examples:
      | invalidEmail |
      | plainaddress |
      | user@        |
      | @domain.com  |

  @MPD015 @Negative @High
  Scenario: Submit form with empty mandatory User Name or Password
    When user clears demographics User Name field
    And user clears demographics Password field
    And user clicks Save Demographics button
    Then demographics inline validation error should block save

  @MPD016 @Negative @High
  Scenario: Verify mandatory dropdowns have valid active selections and cannot submit blank
    Then demographics mandatory dropdowns Sex, Location, Physician, and Exception Pool should have valid values

 
  @MPD017 @Boundary @High
  Scenario: BVA - National ID enforces 14-digit exact format and blocks 13-digit and overflow input
    When user updates demographics National ID to "1234567890123"
    And user clicks Save Demographics button
    Then demographics inline validation error should mention "National ID"
    When user updates demographics National ID to "12345678901234567890"
    Then demographics National ID input length should not exceed 18 characters

  @MPD018 @Boundary @High
  Scenario: BVA - Date of Birth leap day handling and valid age recalculation
    When user updates demographics Date of Birth to "02/29/2020"
    Then demographics Age field should automatically recalculate without negative value
    And demographics form should remain stable without errors

  @MPD019 @Boundary @Medium
  Scenario: BVA - Mobile phone enforces 10-digit mask and rejects under-length input
    When user updates demographics Mobile to "634565365"
    And user clicks Save Demographics button
    Then demographics inline validation error should mention "Mobile"
    When user updates demographics Mobile to "63456536569999"
    Then demographics Mobile input length should not exceed 14 characters

  @MPD020 @Boundary @Medium
  Scenario: BVA - Name, Address, City, and Postal Code enforce field maximum lengths
    When user enters over-limit boundary strings into First Name, Last Name, Address 1, City, and Postal Code
    Then demographics fields should enforce their configured maximum lengths cleanly

  
  @MPD021 @Edge @High
  Scenario: Edge - Leading and trailing spaces in First Name are handled safely on save
    When user updates demographics First Name to "  karthi  "
    And user clicks Save Demographics button
    Then demographics save or validation should handle whitespace safely and restore original

  @MPD022 @Edge @High
  Scenario: Edge - Security check with XSS and SQL injection payloads in Special Instructions
    When user updates demographics Special Instructions to "<script>alert(1)</script> ' OR '1'='1"
    And user clicks Save Demographics button
    Then no browser script alert should trigger and Special Instructions should be restored safely

  @MPD023 @Edge @High
  Scenario: Edge - Editing demographics for an Inactive patient preserves Inactive status
    When user updates demographics Special Instructions to "Inactive status check"
    And user clicks Save Demographics button
    Then demographics update should succeed cleanly
    And Select Patient search results should still show patient Status as "Inactive" and restore original

  @MPD024 @Edge @High
  Scenario: Edge - Rapid double-click on Save Demographics and direct access with invalid Patient ID
    When user clicks Save Demographics button rapidly 3 times
    Then demographics update should succeed cleanly
    When user opens Modify Patient Demographics directly with invalid Patient ID "9999999999"
    
    
    Then Modify Patient Demographics should not expose another patient's data
    When user clears session and opens Modify Patient Demographics directly
    Then user should be redirected to Login page
