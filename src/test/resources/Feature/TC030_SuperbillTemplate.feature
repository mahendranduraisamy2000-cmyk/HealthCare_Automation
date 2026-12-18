@SuperbillTemplate
Feature: Superbill Template management

  Background:
    Given the user is logged into the HRMS application and navigates to "Practice Details"
    And opens the "Super Bill Template" module

  # ============================================================================
  # SMOKE & CORE TEMPLATE CREATION SCENARIOS
  # ============================================================================

  @Smoke @SBT001
  Scenario: Verify Superbill Template creation page opens with expected fields and buttons
    When the user opens the "Create Superbill Template" page
    Then the page should display the "Physician" dropdown, "Template Name" field, "Is Default" checkbox, and "Add Template", "Close", and "Back" buttons

  @Smoke @SBT002
  Scenario: Verify Physician dropdown lists available physicians, filters by search, and avoids duplicates
    Given the user is on the "Create Superbill Template" page
    When the user opens the "Physician" dropdown and enters a valid physician search text
    Then matching active physicians should be displayed without duplicate entries
    When the user selects a valid physician from the filtered list
    Then the selected physician should be displayed in the dropdown

  @Smoke @SBT003
  Scenario: Verify creating a new Superbill Template with valid data redirects to Edit mode
    Given the user is on the "Create Superbill Template" page
    When the user selects a valid physician and enters a unique template name
    And clicks "Add Template"
    Then a confirmation toast should appear and the page should open in Edit mode with the "Physician" field disabled

  @Regression @SBT004
  Scenario: Verify creating a Superbill Template with Is Default checked
    Given the user is on the "Create Superbill Template" page
    When the user selects a valid physician and enters a unique template name
    And checks "Is Default" and clicks "Add Template"
    Then the template should be saved with "Is Default" set to "Yes" in the "Superbill Template List"

  @Regression @SBT005
  Scenario Outline: Verify mandatory field validation on Create Superbill Template
    Given the user is on the "Create Superbill Template" page
    When the user sets physician selection to "<physicianState>" and template name to "<templateNameState>"
    And clicks "Add Template"
    Then the system should prevent creation and display required validation for "<expectedField>"

    Examples:
      | physicianState | templateNameState | expectedField               |
      | unselected     | blank             | Physician and Template Name |
      | selected       | blank             | Template Name               |

  @Regression @SBT006
  Scenario: Verify duplicate Template Name is rejected for the same Physician
    Given a physician already has a template named "Test"
    When the user opens the "Create Superbill Template" page and selects that physician
    And enters "Test" in "Template Name" and clicks "Add Template"
    Then the system should reject the duplicate template name and display an error message

  @Regression @SBT007
  Scenario: Verify Template Name boundary and edge inputs
    Given the user is on the "Create Superbill Template" page
    When the user selects a valid physician and enters only spaces in "Template Name"
    And clicks "Add Template"
    Then spaces-only input should be rejected
    When the user enters special characters and a string exceeding 255 characters in "Template Name"
    Then the input should be handled gracefully without UI distortion or server error

  # ============================================================================
  # GROUP & CODE MANAGEMENT IN EDIT MODE
  # ============================================================================

  @Smoke @SBT008
  Scenario: Verify adding a group, adding multiple groups, and deleting a group in Edit mode
    Given a Superbill Template is open in Edit mode
    When the user enters "First" in "Group Name" and clicks "Add Group"
    Then a "Group added successfully" toast should appear with a group card containing "+ Add Codes" and "Delete" buttons
    When the user adds a second group named "Second" and clicks "Update"
    Then both "First" and "Second" groups should persist after reloading
    When the user clicks "Delete" on a group, confirms if prompted, and clicks "Update"
    Then the deleted group and its attached codes should remain removed after reload

  @Regression @SBT009
  Scenario: Verify validation when adding a group with empty or spaces-only Group Name
    Given a Superbill Template is open in Edit mode
    When the user leaves "Group Name" empty or enters only spaces and clicks "Add Group"
    Then the system should prevent creating the group and display a validation message

  @Regression @SBT010
  Scenario: Verify duplicate Group Name is prevented within the same template
    Given a Superbill Template is open in Edit mode and already contains group "First"
    When the user enters "First" in "Group Name" and clicks "Add Group"
    Then the system should prevent adding the duplicate group name or display a warning

  @Regression @SBT011
  Scenario: Verify Add Codes modal opens with all Code Types, search filters, empty state, and pagination
    Given a Superbill Template is open in Edit mode with a group
    When the user clicks "+ Add Codes" on the group card and opens the "Code Type" dropdown
    Then "CPT", "ICD-10", "ICD-9", "DRG", "Dental", "HCPCS", "Service", and "Drug" options should be displayed along with "Code", "Description", "A-Z" filter, and "Search"
    When the user selects "ICD-9", enters code "349.31", and clicks "Search"
    Then only matching code "349.31" should appear with its description and "+ Add" button
    When the user filters by alphabet "I" or a description keyword and then clicks "All"
    Then results should match the filter and reset cleanly on "All"
    When the user searches for non-existent code "ZZZ999"
    Then a "No data" empty state should be displayed without error
    When the user browses pagination pages in the modal
    Then subsequent and previous pages of codes should load accurately

  @Regression @SBT012
  Scenario: Verify adding codes across multiple Code Types and preventing duplicate codes in a group
    Given a Superbill Template is open in Edit mode with a group
    When the user adds code "1124F" under "CPT" and code "J20.1" under "ICD-10" or "349.31" under "ICD-9"
    Then added codes should appear grouped under their respective code type sections with accurate code and description details
    When the user attempts to add code "349.31" a second time to the same group
    Then the system should prevent duplicate addition or display a validation message

  @Regression @SBT013
  Scenario: Verify removing a code with confirmation and removing last code of a Code Type
    Given a Superbill Template is open in Edit mode with a group containing codes across code types
    When the user clicks the delete icon next to a code and clicks "Cancel" on "Remove Code?"
    Then the code should remain in the group
    When the user clicks the delete icon again and clicks "Remove"
    Then a "Code removed successfully" toast should appear and the code should be removed
    When the last code under a specific code type section is removed and confirmed
    Then that code type section header should be removed cleanly while other code type sections remain intact

  # ============================================================================
  # TEMPLATE LIST, EDIT, VIEW, STATUS & CREATE SUPERBILL RULES
  # ============================================================================

  @Regression @SBT014
  Scenario: Verify updating Template Name and Is Default in Edit mode while Physician stays read-only
    Given an existing Superbill Template is open in Edit mode
    Then the "Physician" field should be disabled and read-only
    When the user updates the template name, toggles "Is Default", and clicks "Update"
    Then a "Template updated successfully" toast should appear and the updated values should reflect in "Superbill Template List"

  @Regression @SBT015
  Scenario: Verify Superbill Template List columns, sorting, pagination, search, reset, and physician filter
    Given the user is on the "Superbill Template List" page
    When the user selects a specific physician
    Then the table should display "Template Name", "Created Date", "Is Default", "Status", and "Action" columns with working sort and pagination
    And only templates belonging to the selected physician should be displayed
    When the user searches by template name, including case-insensitive or padded text, and clicks "Reset"
    Then matching templates should filter accurately and "Reset" should restore the physician's templates

  @Regression @SBT016
  Scenario: Verify View mode is read-only and toggling Active/Inactive status persists
    Given the user is on the "Superbill Template List" page
    When the user clicks "View" on an existing template
    Then the template should open in read-only mode with fields disabled and edit/delete/update actions hidden
    When the user toggles a template between "Active" and "Inactive" on the list page and refreshes
    Then the updated status should persist after refresh

  @Regression @SBT017
  Scenario: Verify only one template remains Is Default per Physician
    Given a physician has two active templates where the first template has "Is Default" set to "Yes"
    When the user edits the second template, sets "Is Default" to "Yes", and saves
    Then only the newly selected default template should remain "Is Default" as "Yes" or the system should prevent multiple defaults

  @Regression @SBT018
  Scenario: Verify Inactive templates do not appear in Create SuperBill dropdown
    Given a template for a physician is marked as "Inactive" in "Superbill Template List"
    When the user opens "Create SuperBill" for that physician and opens "Select Template"
    Then the "Inactive" template should not be listed in the "Select Template" dropdown

  @Regression @SBT019
  Scenario: Verify Is Default template auto-selection in Create SuperBill
    Given a physician has an active template with "Is Default" set to "Yes" containing codes
    When the user opens "Create SuperBill" for that physician
    Then the default template should be auto-selected and its groups and codes should load automatically

  @Regression @SBT020
  Scenario: Verify Units field boundary and invalid input validation in Create SuperBill
    Given the user is on "Create SuperBill" with a template loaded
    When the user enters invalid values such as "0", "-1", decimals, or alphabets in "Units" and clicks "Save"
    Then invalid values should be rejected with validation while valid positive integer boundaries save properly

  # ============================================================================
  # FULL END-TO-END (E2E) SCENARIO
  # ============================================================================

  @E2E @Smoke @Regression @SBT021
  Scenario: E2E - Create Physician, create Superbill Template with groups and codes, verify in list, and save SuperBill
    Given the user creates a new physician using faker for Superbill Template E2E flow
    When the user creates an active Superbill Template with a group and codes for the new physician
    Then the newly created Superbill Template should appear in "Superbill Template List" for that physician
    When the user opens "Create SuperBill" for a patient and the new physician and selects the new template
    And updates "Units" and "Modifier" using faker and clicks "Save"
    Then the SuperBill should be saved successfully and retain the template codes, "Units", and "Modifier" upon reopening

  # ============================================================================
  # CRITICAL BILLING INTEGRITY, ISOLATION & SECURITY SCENARIOS
  # ============================================================================

  @Regression @SBT022
  Scenario: Verify cross-physician template isolation in Superbill Template List and Create SuperBill
    Given Physician A and Physician B each have distinct active Superbill Templates
    When the user checks "Superbill Template List" and "Create SuperBill" for Physician B
    Then Physician A template should not appear under Physician B in either screen

  @Regression @SBT023
  Scenario: Verify editing a template after saving a SuperBill does not corrupt existing SuperBill codes
    Given a SuperBill has been created and saved using template "Test"
    When the user edits template "Test" in "Superbill Template List" by adding or removing codes and clicks "Update"
    And reopens the previously saved SuperBill
    Then the previously saved SuperBill should retain its original codes while new SuperBills reflect the updated template

  @Regression @SBT024
  Scenario: Verify switching templates and resetting Select Template clears codes without duplicates in Create SuperBill
    Given a physician has two distinct active Superbill Templates with different codes
    When the user opens "Create SuperBill" for that physician, selects the first template, and switches to the second template
    Then only the second template codes should be loaded without duplicates from the first template
    When the user resets "Select Template" back to "Select"
    Then loaded template groups and codes should clear cleanly

  @Regression @SBT025
  Scenario: Verify Inactive physician is restricted from creating a new Superbill Template
    Given a physician is deactivated to status "Inactive" for Superbill Template validation
    When the user opens the "Create Superbill Template" page
    Then the inactive physician should not be selectable or Superbill Template creation should be blocked

  @Regression @SBT026
  Scenario: Verify deactivating a Default template prevents it from appearing or auto-loading in Create SuperBill
    Given a physician has an active Default template with codes that is then toggled to "Inactive"
    When the user opens "Create SuperBill" for that physician
    Then the deactivated default template should not be auto-selected or listed in "Select Template"

  @Regression @SBT027
  Scenario: Verify unchecking template codes, adding ADHOC codes, and running Check Rules and AI Rule Check in Create SuperBill
    Given the user is on "Create SuperBill" with a template loaded
    When the user unchecks a template code, adds an ADHOC code, runs "Check Rules" and "AI Rule Check", and clicks "Save"
    Then the SuperBill should save cleanly with the ADHOC code and rule checks should respond without server errors
