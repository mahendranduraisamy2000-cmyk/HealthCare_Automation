@PhysicianWorkingHours
Feature: Physician Working Hours management, validation rules, and schedule availability

  Background:
    Given the user is logged into the HRMS application and navigates to "Practice Details"
    And opens the "Physician Working Hours" page

  @Smoke @Sanity @Regression @PHW001
  Scenario: Verify Physician Working Hours screen and Create form load
    When the user clicks "Physician Working Hrs"
    Then the Physician Working Hours page should open without errors
    When the user clicks the "Create" option
    Then the Create Physician Working Hours form should load with all visible fields and action buttons

  @Sanity @Regression @PHW002
  Scenario Outline: Verify Location Name and Physician Name dropdowns and selection
    Given the user is on the Create Physician Working Hours screen
    When the user opens the "<dropdownName>" dropdown
    Then available "<dropdownName>" options should be displayed
    When the user selects a valid location and physician
    Then the selected location and physician should be displayed correctly

    Examples:
      | dropdownName   |
      | Location Name  |
      | Physician Name |

  @Sanity @Regression @PHW003
  Scenario: Verify Days of Week options and multi-day selection
    Given the user is on the Create Physician Working Hours screen
    Then all days of the week from "Sunday" to "Saturday" should be displayed
    When the user selects multiple days of the week
      | Day       |
      | Monday    |
      | Wednesday |
      | Friday    |
    Then all selected days should remain selected

  @Sanity @Regression @PHW004
  Scenario: Verify Available Date From and To calendars and valid date range acceptance
    Given the user is on the Create Physician Working Hours screen
    When the user opens the "Available Date From" calendar and selects a start date using faker
    And opens the "Available Date To" calendar and selects a later end date using faker
    Then the selected date range should be displayed correctly

  @Regression @PHW005
  Scenario: Reject Available Date To earlier than Available Date From on Create
    Given the user is on the Create Physician Working Hours screen
    When the user selects an "Available Date From" and an earlier "Available Date To" using faker
    Then the system should prevent or display validation for an invalid date range

  @Sanity @Regression @PHW006
  Scenario: Verify Daily Work Timing, Lunch Break, and Repeat Lunch Break time selection
    Given the user is on the Create Physician Working Hours screen
    When the user selects daily working "From Time" and "To Time" using faker
    And selects "Lunch Break From" and "Lunch Break To" timings
    And selects "Repeat Lunch Break From" and "Repeat Lunch Break To" timings
    Then the selected working, lunch break, and repeat lunch timings should be displayed correctly

  @Regression @PHW007
  Scenario: Reject daily working To Time earlier than From Time on Create
    Given the user is on the Create Physician Working Hours screen
    When the user enters valid details with "To Time" earlier than "From Time" using faker
    And clicks "Save"
    Then the system should prevent or display validation for invalid working hours

  @Regression @PHW008
  Scenario: Reject lunch break timings outside daily working hours on Create
    Given the user is on the Create Physician Working Hours screen
    When the user selects daily working hours and enters lunch break timings outside working hours using faker
    And clicks "Save"
    Then the system should prevent or display validation for invalid lunch timings

  @Regression @PHW009
  Scenario Outline: Verify Status and Reason dropdown options
    Given the user is on the Create Physician Working Hours screen
    When the user clicks the "<fieldName>" dropdown
    Then available "<fieldName>" options should be displayed

    Examples:
      | fieldName |
      | Status    |
      | Reason    |

  @Regression @PHW010
  Scenario: Verify Remarks field input and 500-character limit enforcement
    Given the user is on the Create Physician Working Hours screen
    When the user enters dynamic remarks text using faker
    Then the entered remarks should be displayed correctly
    When the user attempts to enter more than 500 characters in the Remarks field using faker
    Then the Remarks field should not accept more than 500 characters

  @Sanity @Regression @PHW011
  Scenario: Verify mandatory field validation on Save when required fields are blank
    Given the user is on the Create Physician Working Hours screen
    When the user leaves required fields blank and clicks "Save"
    Then required field validation should be displayed and the record should not be saved

  @Regression @PHW012
  Scenario: Verify Reset button clears entered form details
    Given the user is on the Create Physician Working Hours screen
    When the user populates form fields with faker data
    And clicks "Reset"
    Then entered details should be cleared or reset to their default values

  @Smoke @Sanity @Regression @PHW013
  Scenario: Create and save Physician Working Hours and verify in search results
    Given the user is on the Create Physician Working Hours screen
    When the user enters all required working hours details using faker
    And clicks "Save"
    Then working hours should be saved successfully and a confirmation message should appear
    When the user opens "Search Physician Working Hours" and selects the physician
    Then saved working hour records should be displayed for the selected physician

  @Regression @PHW014
  Scenario: Verify search results update when switching between physicians
    Given the user is on the "Search Physician Working Hours" screen
    When the user selects the first physician and reviews the records
    And selects a second physician
    Then only the second physician's working hour records should be displayed

  @Smoke @Sanity @Regression @PHW015
  Scenario: Modify and save an existing Physician Working Hours record
    Given the user is on the "Search Physician Working Hours" screen with saved records for a physician
    When the user clicks "Modify" for a working hour record
    Then the selected working hour details should open for editing
    When the user updates the working hour details using faker and clicks "Save"
    Then updated working hour details should be saved and displayed correctly

  @Sanity @Regression @PHW016
  Scenario: Verify working hours search table columns and pagination controls
    Given the user is on the "Search Physician Working Hours" screen with search results
    Then the table should display the following columns
      | Column Name         |
      | Location            |
      | Day                 |
      | Available From Date |
      | Available To Date   |
      | From Time           |
      | To Time             |
      | Action              |
    And pagination controls should navigate across pages when multiple pages exist

  # ============================================================================
  # CRITICAL DEFECT REGRESSION SCENARIOS (BUGS 1 - 9)
  # ============================================================================

  @Regression @PHW017
  Scenario: Prevent overlapping working timings for the same physician across different hospitals
    Given a physician has active Physician Working Hours configured at a primary hospital for a specific date range and time slot using faker
    When the user opens the Create Physician Working Hours screen for a different hospital
    And selects the same physician with overlapping date, day, and working time details
    And clicks "Save"
    Then the system should prevent saving and display an overlapping schedule validation message

  @Regression @PHW018
  Scenario: Prevent modifying Physician Working Hours when a patient appointment is already booked
    Given a physician has active working hours and a patient appointment is booked on "Schedule Appointment" within that schedule
    When the user opens that Physician Working Hours record for editing
    And attempts to modify the schedule details and clicks "Save"
    Then the system should restrict modifying the schedule or display a booked appointment validation warning

  @Regression @PHW019
  Scenario: Prevent booking patient appointments on Schedule Appointment for past available dates
    Given a physician has a Physician Working Hours record with an available date in the past
    When the user opens "Schedule Appointment" and selects that location, physician, and past available date
    And clicks "Display"
    Then past date slots should be disabled or blocked from patient appointment booking

  @Sanity @Regression @PHW020
  Scenario: Verify Status updates properly from Active to Inactive when editing an existing record
    Given an existing Physician Working Hours record with Status "Active" is opened for editing
    When the user changes the Status dropdown to "Inactive" and clicks "Save"
    And reopens or views the updated record in "Search Physician Working Hours"
    Then the record Status should be updated and displayed as "Inactive"

  @Regression @PHW021
  Scenario: Reject lunch break start time later than end time when editing Physician Working Hours
    Given an existing Physician Working Hours record is opened for editing
    When the user enters a "Lunch Break From" time that is later than the "Lunch Break To" time using faker
    And clicks "Save"
    Then the system should prevent saving and display validation for invalid lunch break timings

  @Regression @PHW022
  Scenario: Reject Available Date From later than Available Date To when editing Physician Working Hours
    Given an existing Physician Working Hours record is opened for editing
    When the user sets "Available Date From" to a date later than "Available Date To" using faker
    And clicks "Save"
    Then the system should prevent saving and display validation for an invalid available date range

  @Regression @PHW023
  Scenario: Prevent configuring a lunch break over an already booked appointment slot
    Given a patient appointment is already booked for a specific slot on "Schedule Appointment"
    When the user opens Physician Working Hours for that physician and location
    And configures lunch break timings overlapping the already booked appointment slot and clicks "Save"
    Then the system should prevent saving and display validation that the slot already has a booked appointment

  @Regression @PHW024
  Scenario: Verify slots cannot be booked on Schedule Appointment when Physician Working Hours Status is Inactive
    Given the user creates a Physician Working Hours record with Status set to "Inactive" using faker
    When the user opens "Schedule Appointment" and selects that location, physician, and configured date
    Then no bookable appointment slots should be available for that inactive schedule

  @Regression @PHW025
  Scenario: Verify appointment slots open only within the configured Available Date range on Schedule Appointment
    Given the user creates Physician Working Hours for a specific hospital, physician, days of week, and a defined "Available Date From" and "Available Date To" range using faker
    When the user opens "Schedule Appointment" for that hospital and physician
    Then appointment slots should be displayed as available on dates within the configured date range
    And appointment slots should not be available on dates outside the configured date range

  # ============================================================================
  # END-TO-END FLOW: CREATE PHYSICIAN -> PHYSICIAN WORKING HOURS -> SCHEDULE APPOINTMENT
  # ============================================================================

  @Smoke @Sanity @Regression @PHW026
  Scenario: End-to-End flow from Create Physician to Physician Working Hours and Schedule Appointment booking
    Given the user creates a new physician associated with a valid hospital using faker
    When the user creates active Physician Working Hours for the newly created physician using faker
    Then saved working hour records should be displayed for the newly created physician in "Search Physician Working Hours"
    When the user opens "Schedule Appointment" for the newly created physician and configured date
    Then available appointment slots should be displayed for the newly created physician
    When the user books a patient appointment for the newly created physician on an available slot
    Then the patient appointment should be booked successfully for the newly created physician
