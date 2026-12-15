@PhysicianLeaveDetails
Feature: Physician Leave Details Management (Search, Create, Confirm, Modify, Delete & Validations)
  Tag Strategy:
    - @Smoke      : Tight critical path only (TC001 Open, TC004 Search, TC024 Create & Save, TC034 Modify & Save, TC037 Delete)
    - @Sanity     : Core functional flows and mandatory validations
    - @Regression : Full suite (TC001-TC048)

  Test Data & Parallel Execution Hygiene:
    - Synthetic leave reasons and remarks are generated via DataFaker with a unique timestamp + sequence suffix
      (<= 128 chars) and non-overlapping future date windows per scenario for thread-safe parallel runs.
    - All synthetic leave records created during a scenario are automatically deleted in the @After cleanup hook.

  Background:
    Given the user is logged into the application for Physician Leave Details

  @Smoke @Sanity @Regression @PLD001
  Scenario: TC001 - Verify that the Physician Leave Details page opens successfully
    When the user navigates to Practice Details and clicks Physician Leave Detail
    Then the Physician Leave Details page should open without errors

  @Sanity @Regression @PLD002
  Scenario: TC002 - Verify that the Create Leave button is displayed
    Given the user is on the Physician Leave Details search page
    Then the Create Leave button should be displayed on the Physician Leave Details search page

  @Sanity @Regression @PLD003
  Scenario: TC003 - Verify that the physician dropdown displays available physicians
    Given the user is on the Physician Leave Details search page
    When the user opens the Physician Leave Details search physician dropdown
    Then available physician names should be displayed in the Physician Leave Details dropdown

  @Smoke @Sanity @Regression @PLD004
  Scenario: TC004 - Verify that leave records are displayed for the selected physician
    Given the user is on the Physician Leave Details search page
    When the user selects a physician with leave records on Physician Leave Details search
    Then leave records related to the selected physician should be displayed

  @Regression @PLD005
  Scenario: TC005 - Verify that the Physician/Provider Profile button works correctly
    Given the user is on the Physician Leave Details search page
    When the user selects a physician and clicks Physician/Provider Profile
    Then the selected physician profile page should open successfully

  @Regression @PLD006
  Scenario: TC006 - Verify that the Physician/Provider Working Hours button works correctly
    Given the user is on the Physician Leave Details search page
    When the user selects a physician and clicks Physician/Provider Working Hours
    Then the selected physician working hours page should open successfully

  @Sanity @Regression @PLD007
  Scenario: TC007 - Verify that the search table displays all expected columns
    Given the user is on the Physician Leave Details search page
    When the user selects a physician with leave records on Physician Leave Details search
    Then the Physician Leave Details search table should display the expected columns
      | Column Header   |
      | LOCATION        |
      | LEAVE FROM DATE |
      | LEAVE TO DATE   |
      | LEAVE FROM TIME |
      | LEAVE TO TIME   |
      | REASON          |
      | ACTION          |

  @Sanity @Regression @PLD008
  Scenario: TC008 - Verify that the Create Leave form opens successfully
    Given the user is on the Physician Leave Details search page
    When the user clicks Create Leave on the Physician Leave Details search page
    Then the Create Physician Leave Details form should open successfully

  @Sanity @Regression @PLD009
  Scenario: TC009 - Verify that the physician field is mandatory
    Given the user is on the Create Physician Leave Details page
    When the user leaves Physician Name empty and submits Create Physician Leave
    Then a mandatory validation message for Physician Name should be displayed

  @Sanity @Regression @PLD010
  Scenario: TC010 - Verify that the physician dropdown displays available names in the create form
    Given the user is on the Create Physician Leave Details page
    When the user opens the Create Physician Leave physician dropdown
    Then available physician names should be displayed in the Physician Leave Details dropdown

  @Sanity @Regression @PLD011
  Scenario: TC011 - Verify that Leave From Date is mandatory
    Given the user is on the Create Physician Leave Details page
    When the user selects a physician, leaves Leave From Date empty, enters Leave To Date and clicks Submit
    Then a mandatory validation message for Leave From Date should be displayed

  @Sanity @Regression @PLD012
  Scenario: TC012 - Verify that Leave To Date is mandatory
    Given the user is on the Create Physician Leave Details page
    When the user selects a physician, enters Leave From Date, leaves Leave To Date empty and clicks Submit
    Then a mandatory validation message for Leave To Date should be displayed

  @Regression @PLD013
  Scenario: TC013 - Verify that the Leave From Date calendar opens
    Given the user is on the Create Physician Leave Details page
    When the user opens the Leave From Date calendar picker
    Then the Physician Leave date and time picker popup should be displayed

  @Regression @PLD014
  Scenario: TC014 - Verify that the Leave To Date calendar opens
    Given the user is on the Create Physician Leave Details page
    When the user opens the Leave To Date calendar picker
    Then the Physician Leave date and time picker popup should be displayed

  @Sanity @Regression @PLD015
  Scenario: TC015 - Verify that the user can select date and time from the picker
    Given the user is on the Create Physician Leave Details page
    When the user selects date, hour, minute and AM/PM from the Leave From Date picker and clicks OK
    Then the selected date and time should be displayed in the Leave From Date field

  @Sanity @Regression @PLD016
  Scenario: TC016 - Verify that Leave From Date cannot be later than Leave To Date
    Given the user is on the Create Physician Leave Details page
    When the user enters a Leave From Date later than Leave To Date and clicks Submit
    Then a date range validation message should be displayed and the leave should not be saved

  @Sanity @Regression @PLD017
  Scenario: TC017 - Verify that the leave can be created for the same date with a valid time range
    Given the user is on the Create Physician Leave Details page
    When the user submits a same-day leave with Leave From Time earlier than Leave To Time
    Then the leave confirmation page should open and final save should succeed

  @Sanity @Regression @PLD018
  Scenario: TC018 - Verify that the leave can be created for multiple days
    Given the user is on the Create Physician Leave Details page
    When the user submits a multi-day Physician Leave with unique DataFaker details
      | DurationDays | FromTime | ToTime   |
      | 2            | 09:00 AM | 05:00 PM |
    Then the leave confirmation page should open and final save should succeed

  @Regression @PLD019
  Scenario: TC019 - Verify that the Reason For Leave field accepts text
    Given the user is on the Create Physician Leave Details page
    When the user enters a synthetic Reason For Leave text
    Then the entered Reason For Leave should be displayed accurately

  @Regression @PLD020
  Scenario: TC020 - Verify that the Remarks field accepts additional information
    Given the user is on the Create Physician Leave Details page
    When the user enters synthetic Remarks text on Create Physician Leave
    Then the entered Remarks text should be displayed accurately

  @Regression @PLD021
  Scenario: TC021 - Verify that the leave can be submitted when optional fields are empty
    Given the user is on the Create Physician Leave Details page
    When the user submits valid Physician Leave dates with Reason and Remarks left empty
    Then the leave confirmation page should open and final save should succeed

  @Sanity @Regression @PLD022
  Scenario: TC022 - Verify that the confirmation page displays the entered leave details
    Given the user is on the Create Physician Leave Details page
    When the user enters complete synthetic Physician Leave details and clicks Submit to review
    Then the Physician Leave confirmation page should display the physician, dates, times, reason and remarks

  @Regression @PLD023
  Scenario: TC023 - Verify that the user can modify leave details from the confirmation page
    Given the user is on the Create Physician Leave Details page
    When the user enters complete synthetic Physician Leave details and clicks Submit to review
    And the user clicks Modify on the Physician Leave confirmation page
    Then the Create Physician Leave form should reopen with the entered details retained

  @Smoke @Sanity @Regression @PLD024
  Scenario: TC024 - Verify that the leave details are saved after final confirmation
    Given the user is on the Create Physician Leave Details page
    When the user enters complete synthetic Physician Leave details and clicks Submit to review
    And the user clicks final Submit on the Physician Leave confirmation page
    Then a leave saved confirmation message should be displayed

  @Regression @PLD025
  Scenario: TC025 - Verify that Clear removes the entered values from the create form
    Given the user is on the Create Physician Leave Details page
    When the user populates all Create Physician Leave fields and clicks Clear
    Then all entered values on Create Physician Leave should be cleared

  @Regression @PLD026
  Scenario: TC026 - Verify that Cancel exits the create form without saving
    Given the user is on the Create Physician Leave Details page
    When the user populates Create Physician Leave fields and clicks Cancel
    Then the user should exit Create Physician Leave and the leave record should not be saved

  @Regression @PLD027
  Scenario: TC027 - Verify that Back to Search navigates to the search page
    Given the user is on the Create Physician Leave Details page
    When the user clicks Back to Search on Create Physician Leave Details
    Then the Physician Leave Details search page should be displayed

  @Sanity @Regression @PLD028
  Scenario: TC028 - Verify that Modify opens the selected leave record
    Given the user creates a synthetic Physician Leave record
    When the user opens the created Physician Leave record in Modify from Search
    Then the Modify Physician Leave Details page should open for the selected record

  @Sanity @Regression @PLD029
  Scenario: TC029 - Verify that existing leave details are populated correctly in Modify
    Given the user creates a synthetic Physician Leave record
    When the user opens the created Physician Leave record in Modify from Search
    Then existing Physician Leave details should be populated accurately on the Modify page

  @Sanity @Regression @PLD030
  Scenario: TC030 - Verify that the user can update leave dates
    Given the user creates a synthetic Physician Leave record
    When the user updates the leave dates on Modify Physician Leave and clicks Submit
    Then the Modify confirmation page should display the updated leave dates

  @Sanity @Regression @PLD031
  Scenario: TC031 - Verify that the user can update leave times
    Given the user creates a synthetic Physician Leave record
    When the user updates the leave times on Modify Physician Leave and clicks Submit
    Then the Modify confirmation page should display the updated leave times

  @Regression @PLD032
  Scenario: TC032 - Verify that the user can update the Reason For Leave
    Given the user creates a synthetic Physician Leave record
    When the user updates Reason For Leave on Modify Physician Leave and confirms save
    Then the updated Reason For Leave should be confirmed and saved successfully

  @Regression @PLD033
  Scenario: TC033 - Verify that the user can update Remarks
    Given the user creates a synthetic Physician Leave record
    When the user updates Remarks on Modify Physician Leave and confirms save
    Then the updated Remarks should be confirmed and saved successfully

  @Smoke @Sanity @Regression @PLD034
  Scenario: TC034 - Verify that updated leave details are reflected in the search results
    Given the user creates a synthetic Physician Leave record
    When the user modifies Reason For Leave and dates on the created leave record and confirms save
    Then the Physician Leave search results should reflect the latest updated leave details

  @Regression @PLD035
  Scenario: TC035 - Verify that Clear works on the Modify page
    Given the user creates a synthetic Physician Leave record
    When the user opens the created Physician Leave record in Modify, edits Reason and Remarks, and clicks Clear
    Then the Modify Physician Leave fields should reset or clear according to application behavior

  @Regression @PLD036
  Scenario: TC036 - Verify that the Delete option is available for an existing leave record
    Given the user creates a synthetic Physician Leave record
    When the user opens the created Physician Leave record in Modify from Search
    Then the Delete button should be displayed and enabled on Modify Physician Leave

  @Smoke @Sanity @Regression @PLD037
  Scenario: TC037 - Verify that an existing leave record can be deleted
    Given the user creates a synthetic Physician Leave record
    When the user opens the created Physician Leave record in Modify and confirms deletion
    Then a Physician Leave deletion confirmation message should be displayed

  @Sanity @Regression @PLD038
  Scenario: TC038 - Verify that a deleted leave record is no longer displayed in search results
    Given the user creates a synthetic Physician Leave record
    When the user opens the created Physician Leave record in Modify and confirms deletion
    Then the deleted Physician Leave record should no longer appear in search results for that location

  @Sanity @Regression @PLD039
  Scenario: TC039 - Verify that leave records are displayed correctly when switching between physicians
    Given the user is on the Physician Leave Details search page
    When the user selects a first physician and then switches to a second physician on Physician Leave Details search
    Then leave records displayed should update for the newly selected physician

  @Regression @PLD040
  Scenario: TC040 - Verify that pagination works when multiple leave records are available
    Given the user is on the Physician Leave Details search page
    When the user selects a physician with multiple pages of leave records and clicks the next page arrow
    Then the next page of Physician Leave records should be displayed correctly

  @Sanity @Regression @PLD041
  Scenario: TC041 - Verify that saving leave with Leave From Time later than Leave To Time on same date is prevented
    Given the user is on the Create Physician Leave Details page
    When the user enters the same date with Leave From Time later than Leave To Time and clicks Submit
    Then a date range validation message should be displayed and the leave should not be saved

  @Regression @PLD042
  Scenario: TC042 - Verify that creating an overlapping leave schedule for the same physician is prevented
    Given the user creates a synthetic Physician Leave record
    When the user attempts to create an overlapping leave schedule for the same physician
    Then the system should prevent saving the overlapping leave schedule and show a validation message

  @Sanity @Regression @PLD043
  Scenario: TC043 - Verify that creating an exact duplicate leave schedule for the same physician is prevented
    Given the user creates a synthetic Physician Leave record
    When the user attempts to create an exact duplicate leave schedule with the same dates and times
    Then the system should prevent creating the duplicate leave schedule and show a validation message

  @Sanity @Regression @PLD044
  Scenario: TC044 - Verify that the system does not accept an invalid date or time format
    Given the user is on the Create Physician Leave Details page
    When the user enters an invalid date and time format "99/99/abcd 25:99 XX" in Leave From Date and clicks Submit
    Then the invalid date and time should not be accepted and a validation message should be displayed

  @Regression @PLD045
  Scenario: TC045 - Verify that the system does not allow scheduling a leave date in the past
    Given the user is on the Create Physician Leave Details page
    When the user attempts to create a Physician Leave with past dates
    Then past leave scheduling should be prevented with a validation message

  @Regression @PLD046
  Scenario: TC046 - Verify that Reason For Leave does not accept more than 128 characters
    Given the user is on the Create Physician Leave Details page
    When the user enters more than 128 characters in Reason For Leave
    Then Reason For Leave should restrict input to at most 128 characters

  @Regression @PLD047
  Scenario: TC047 - Verify that cancelling delete confirmation leaves the leave record unchanged
    Given the user creates a synthetic Physician Leave record
    When the user opens the created Physician Leave record in Modify, clicks Delete, and cancels the confirmation modal
    Then the Physician Leave record should remain unchanged in search results

  @Sanity @Regression @PLD048
  Scenario: TC048 - Verify that an invalid date range is not saved when modifying an existing leave record
    Given the user creates a synthetic Physician Leave record
    When the user sets Leave From Date later than Leave To Date on Modify Physician Leave and clicks Submit
    Then a Modify date validation message should be displayed and the leave should not be updated

