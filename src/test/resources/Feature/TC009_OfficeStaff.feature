@OfficeStaff
Feature: Office Staff Management
  As an authorized staff user
  I want to create, search, view and modify office staff
  So that office staff records are maintained correctly

  Background:
    Given User launches the application login page
    When User enters valid staff credentials "${staff.username}" and "${staff.password}"
    And User clicks Authorized Login
    Then User should navigate to staff dashboard "${staff.displayName}"

  @Smoke @Sanity @Regression @AT001
  Scenario: Create Office Staff with valid details
    When User navigates to Practice Details
    And User opens Office Staff
    And User opens Create Office Staff page
    And User selects Location "Cairo Main Branch"
    And User selects Provider "Dr. John Smith"
    And User enters valid staff details
    And User enters valid username and password
    And User selects User Type "Type1"
    And User clicks Save
    Then Office Staff should be created successfully
    And Success confirmation should be displayed

  @Sanity @Regression @AT002
  Scenario: Verify Office Staff creation with newly created Office Location
    When User opens Office Staff
    And User opens Create Office Staff page
    And User selects the newly created Office Location
    And User selects an available Provider
    And User enters valid staff details
    And User enters valid username and password
    And User clicks Save
    Then Office Staff should be created successfully
    And Created staff should be associated with the selected Office Location

  @Smoke @Sanity @Regression @AT003
  Scenario: Verify Office Staff modification
    When User opens Office Staff
    And User searches for an existing staff record
    And User clicks Modify
    And User updates First Name and Last Name
    And User clicks Save
    Then Office Staff details should be updated successfully
    And Updated staff details should be displayed correctly

  @Sanity @Regression @AT004
  Scenario: Verify Cancel functionality during modification
    When User opens Office Staff
    And User searches for an existing staff record
    And User clicks Modify
    And User updates staff details
    And User clicks Cancel
    Then User should navigate back without saving changes
    And Original staff details should remain unchanged

  @Sanity @Regression @AT005
  Scenario: Verify Office Staff deactivation
    When User opens Office Staff
    And User searches for an active staff record
    And User clicks Status
    And User confirms the status change by clicking Yes
    Then Office Staff status should be changed to "Inactive"

  @Regression @AT006
  Scenario: Verify duplicate username validation
    When User opens Create Office Staff page
    And User enters an existing username
    And User completes remaining mandatory fields with valid test data
    And User clicks Save
    Then Duplicate username validation message should be displayed
    And Duplicate Office Staff record should not be created

  @Regression @AT007
  Scenario Outline: Verify Office Staff creation with different User Types
    When User opens Create Office Staff page
    And User selects Location "Cairo Main Branch"
    And User selects an available Provider
    And User enters valid staff details
    And User selects User Type "<userType>"
    And User enters valid username and password
    And User clicks Save
    Then Office Staff should be created successfully
    And Selected User Type "<userType>" should be saved correctly

    Examples:
      | userType |
      | Type1    |
      | Type2    |

  @Sanity @Regression @AT008
  Scenario: Verify saved Office Staff details persistence
    When User opens Office Staff
    And User searches for an existing staff record
    And User clicks Modify
    Then Previously saved staff details should be displayed correctly
    And Selected Location Provider and User Type should be retained

  @Regression @AT009
  Scenario: Verify duplicate Office Staff creation with the same set of data
    When User opens Create Office Staff page
    And User enters the same Office Staff details as an existing record
    And User clicks Save
    Then Duplicate Office Staff validation message should be displayed
    And Duplicate Office Staff record should not be created

  @Smoke @Sanity @Regression @AT010
  Scenario: Verify modifying all editable Office Staff fields and persistence
    When User opens Office Staff
    And User searches for an existing staff record
    And User clicks Modify
    And User updates all editable Office Staff fields with valid details
    And User clicks Save
    Then Office Staff details should be updated successfully
    And All updated Office Staff fields should be persisted correctly

  @Sanity @Regression @AT011
  Scenario: Verify mandatory field validation when clearing required fields during modification
    When User opens Office Staff
    And User searches for an existing staff record
    And User clicks Modify
    And User clears all mandatory editable fields on Modify Office Staff page
    And User clicks Save
    Then Mandatory field validation messages should be displayed on Modify Office Staff page
    And Office Staff modification should not be saved

  @Regression @AT012
  Scenario: Verify invalid email validation during Office Staff modification
    When User opens Office Staff
    And User searches for an existing staff record
    And User clicks Modify
    And User enters invalid email "invalid-email-format" on Modify Office Staff page
    And User clicks Save
    Then Field validation message should be displayed for "Email Id" on Modify Office Staff page
    And Office Staff modification should not be saved

  @Regression @AT013
  Scenario: Verify invalid National ID Postal Code and Phone format validation during modification
    When User opens Office Staff
    And User searches for an existing staff record
    And User clicks Modify
    And User enters invalid National ID "12345" Postal Code "12" and Day Phone "123" on Modify Office Staff page
    And User clicks Save
    Then Format validation messages should be displayed for National ID Postal Code and Day Phone on Modify Office Staff page
    And Office Staff modification should not be saved

  @Regression @AT014
  Scenario: Verify short password validation during Office Staff modification
    When User opens Office Staff
    And User searches for an existing staff record
    And User clicks Modify
    And User enters short password "123" on Modify Office Staff page
    And User clicks Save
    Then Field validation message should be displayed for "Password" on Modify Office Staff page
    And Office Staff modification should not be saved

  @Regression @AT015
  Scenario: Verify Practice Name and User Name are read-only during Office Staff modification
    When User opens Office Staff
    And User searches for an existing staff record
    And User clicks Modify
    Then Practice Name and User Name fields should be read-only on Modify Office Staff page
    And User Name should not change when attempting to edit it on Modify Office Staff page

  @Regression @AT016
  Scenario: Verify Clear button resets modified fields to original values on Modify page
    When User opens Office Staff
    And User searches for an existing staff record
    And User clicks Modify
    And User edits multiple staff fields on Modify Office Staff page
    And User clicks Clear on Modify Office Staff page
    Then Modified Office Staff fields should be reset to original saved values
