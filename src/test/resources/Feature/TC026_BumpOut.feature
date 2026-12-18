@BumpOut
Feature: Physician / Provider Bump Out management, validations, and E2E scheduling impact

  Background:
    Given the user is logged into the HRMS application and navigates to "Practice Details"
    And opens the "Bump Out" module

  
  # SMOKE & CORE FUNCTIONAL SCENARIOS
  # ============================================================================

  @Smoke @BO001
  Scenario: Verify Create Bump Out page loads successfully
    When the user opens the "Create Bump Out" page
    Then the "Create Bump Out" page should be displayed without errors

  @Smoke @BO002
  Scenario: Create and save a valid Bump Out record
    Given the user is on the "Create Bump Out" page
    When the user selects a valid physician and location
    And selects a valid future date range
    And enters valid remarks
    And clicks "Submit"
    Then a success notification confirming the provider Bump Out was saved should be displayed

  @Smoke @BO003
  Scenario: Verify Back to Search navigates cleanly without 404 error
    Given the user is on the "Create Bump Out" page
    When the user clicks "Back to Search"
    Then the Bump Out search page should open without displaying a "404 Page Not Found" screen or "/system/bump/search" error

  @Reg @BO004
  Scenario: Verify mandatory field validation when required Bump Out fields are missing
    Given the user is on the "Create Bump Out" page
    When the user leaves mandatory fields blank and clicks "Submit"
    Then required field validation messages should be displayed and no Bump Out record should be saved

  @Reg @BO005
  Scenario: Verify form reset clears entered Bump Out fields
    Given the user is on the "Create Bump Out" page
    When the user selects a valid physician and location
    And populates the date range and remarks
    And clicks "Reset"
    Then entered form fields should be cleared or reset to default values


  # VALIDATION & NEGATIVE SCENARIOS
  # ============================================================================

  @Reg @BO006
  Scenario: Reject To date earlier than Available Date From on Create Bump Out
    Given the user is on the "Create Bump Out" page
    When the user selects a valid physician and location
    And selects an "Available Date From" and an earlier "To" date
    And clicks "Submit"
    Then the system should prevent saving the invalid date range and display a validation message

  @Reg @BO007
  Scenario: Prevent duplicate Bump Out entry for same provider, location, and date range
    Given a valid Bump Out record already exists for a physician, location, and future date range
    When the user opens the "Create Bump Out" page again
    And enters the same physician, location, and date range
    And clicks "Submit"
    Then the system should prevent saving the duplicate Bump Out entry and display a validation message

  @Reg @BO008
  Scenario: Prevent partial or overlapping Bump Out date range with an existing Bump Out
    Given an existing Bump Out record is saved for a physician and location over a future date range
    When the user opens the "Create Bump Out" page for the same physician and location
    And enters a partially overlapping date range
    And clicks "Submit"
    Then the system should detect the overlapping date range and prevent saving with a validation error

  @Reg @BO009
  Scenario: Prevent creating Bump Out for a past date
    Given the user is on the "Create Bump Out" page
    When the user selects a valid physician and location
    And selects a past date earlier than today in "Available Date From"
    And clicks "Submit"
    Then past dates should be disabled or the system should prevent submission with a validation error

  @Reg @BO010
  Scenario Outline: Restrict Bump Out creation for Inactive physician or Inactive office location
    Given a "<entityType>" is set to status "Inactive"
    When the user opens the "Create Bump Out" page
    Then the inactive "<entityType>" should not be selectable or submission for it should be blocked

    Examples:
      | entityType |
      | physician  |
      | location   |

  
  # END-TO-END (E2E) CROSS-MODULE SCENARIOS
  # ============================================================================

  @E2E @Reg @BO011
  Scenario: E2E - Block same-day appointment booking after creating Bump Out for configured working hours
    Given a physician has active Physician Working Hours configured from "09:00 AM" to "09:00 PM" at the primary hospital for today
    When the user creates and saves a Bump Out for that physician and hospital for today with valid remarks
    And navigates to "Schedule Appointment" for the same physician, hospital, and date
    Then the physician should not be available for new appointment bookings on the Bump Out date

  @E2E @Reg @BO012
  Scenario: E2E - Prevent Bump Out creation on dates when physician already has approved leave
    Given a physician has an approved leave record in "Physician Leave Detail" for a future date range
    When the user navigates to "Create Bump Out" and selects the same physician and location
    And selects an overlapping date range within the physician's leave period
    And enters valid remarks and clicks "Submit"
    Then the system should prevent saving the Bump Out record and display a leave conflict validation message

  @E2E @Reg @BO013
  Scenario: E2E - Prevent Bump Out creation when physician has no working hours configured
    Given a physician has no configured working hours in "Physician Working Hours" for a selected location and future date
    When the user opens "Create Bump Out" and selects that physician, location, and date
    And enters valid remarks and clicks "Submit"
    Then the system should prevent creating the Bump Out record and display a missing working hours validation message

  @E2E @Reg @BO014
  Scenario: E2E - Verify Bump Out at one hospital does not block availability at another hospital
    Given a physician has active working hours from "09:00 AM" to "05:00 PM" at both "Hospital A" and "Hospital B"
    When the user creates a Bump Out for the physician at "Hospital A" on a future date
    And navigates to "Schedule Appointment" to check availability for the same physician at "Hospital B" on that date
    Then "Hospital B" appointment slots should remain available and unaffected by the "Hospital A" Bump Out

  @E2E @Reg @BO015
  Scenario: E2E - Handle or block Bump Out creation when a patient appointment is already booked
    Given a physician has active working hours from "09:00 AM" to "05:00 PM" and a patient appointment is booked on "Schedule Appointment" for a future date
    When the user navigates to "Create Bump Out" for that physician, location, and booked date
    And enters valid remarks and clicks "Submit"
    Then the system should prevent saving or display a warning for existing booked patient appointments
