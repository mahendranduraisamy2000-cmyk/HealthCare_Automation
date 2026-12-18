@OnHoldQcClaims
Feature: On Hold QC Claims Search, Filtering, Patient Modal, and Modify Claim Verification (OQC-001 to OQC-048)

  # ==================== POSITIVE SCENARIOS (OQC-001 to OQC-027) ====================

  @OQC-001 @Positive @High
  Scenario: OQC-001 Verify page opens successfully
    Given Staff user logs into On Hold QC Claims module with configured credentials
    When User opens On Hold QC Claims URL via menu
    Then On Hold QC Claims page should open cleanly with search fields and action buttons

  @OQC-002 @Positive @High
  Scenario: OQC-002 Verify menu navigation
    Given Staff user logs into On Hold QC Claims module with configured credentials
    When User navigates to On Hold QC Claims from application menu
    Then User should be navigated to the On Hold QC Claims search page

  @OQC-003 @Positive @High
  Scenario: OQC-003 Verify search page controls
    Given Staff user logs into On Hold QC Claims module with configured credentials
    When User opens On Hold QC Claims URL via menu
    Then All On Hold QC Claims search controls and buttons should be displayed and usable

  @OQC-004 @Positive @Medium
  Scenario: OQC-004 Submit search with default criteria
    Given Staff user logs into On Hold QC Claims module with configured credentials
    When User opens On Hold QC Claims URL via menu
    And User clicks Submit on On Hold QC Claims without entering filters
    Then On Hold QC Claims search should display matching results or a clear no-records state

  @OQC-005 @Positive @High
  Scenario: OQC-005 Search using a valid Claim ID
    Given Staff user logs into On Hold QC Claims module with configured credentials
    When User opens On Hold QC Claims URL via menu
    And User searches On Hold QC Claims by valid Claim ID "1000958643"
    Then On Hold QC Claims results should display only matching Claim ID "1000958643"

  @OQC-006 @Positive @High
  Scenario: OQC-006 Open claim details from Claim ID link
    Given Staff user logs into On Hold QC Claims module with configured credentials
    When User opens On Hold QC Claims URL via menu
    And User searches On Hold QC Claims by valid Claim ID "1000958643"
    And User clicks Claim ID link "1000958643" in On Hold QC Claims results
    Then Claim Details view should open for Claim ID "1000958643"

  @OQC-007 @Positive @High
  Scenario: OQC-007 Open patient selector
    Given Staff user logs into On Hold QC Claims module with configured credentials
    When User opens On Hold QC Claims URL via menu
    And User clicks Search Patient button on On Hold QC Claims
    Then Patient Search modal should open successfully

  @OQC-008 @Positive @High
  Scenario: OQC-008 Search using valid patient details
    Given Staff user logs into On Hold QC Claims module with configured credentials
    When User opens On Hold QC Claims URL via menu
    And User opens Patient Search modal and searches valid existing patient
    Then Matching patient records should be displayed in Patient Search modal

  @OQC-009 @Positive @High
  Scenario: OQC-009 Select a patient from search results
    Given Staff user logs into On Hold QC Claims module with configured credentials
    When User opens On Hold QC Claims URL via menu
    And User searches and selects a patient from Patient Search modal
    Then Selected patient ID should be populated in On Hold QC Claims search form

  @OQC-010 @Positive @High
  Scenario: OQC-010 Search claims for the selected patient
    Given Staff user logs into On Hold QC Claims module with configured credentials
    When User opens On Hold QC Claims URL via menu
    And User searches and selects a patient from Patient Search modal
    And User clicks Submit on On Hold QC Claims
    Then On Hold QC Claims results should execute for the selected patient without error

  @OQC-011 @Positive @High
  Scenario: OQC-011 Open Start Date picker
    Given Staff user logs into On Hold QC Claims module with configured credentials
    When User opens On Hold QC Claims URL via menu
    And User clicks Start Date picker on On Hold QC Claims
    Then Start Date calendar picker should be open

  @OQC-012 @Positive @Medium
  Scenario: OQC-012 Open year selection
    Given Staff user logs into On Hold QC Claims module with configured credentials
    When User opens On Hold QC Claims URL via menu
    And User clicks Start Date picker on On Hold QC Claims
    And User clicks the year selector in Start Date picker
    Then Year selection options should be displayed in Start Date picker

  @OQC-013 @Positive @Medium
  Scenario: OQC-013 Select year 2020
    Given Staff user logs into On Hold QC Claims module with configured credentials
    When User opens On Hold QC Claims URL via menu
    And User navigates Start Date calendar to year 2020
    Then Start Date calendar header should display year "2020"

  @OQC-014 @Positive @Medium
  Scenario: OQC-014 Select January 2020
    Given Staff user logs into On Hold QC Claims module with configured credentials
    When User opens On Hold QC Claims URL via menu
    And User navigates Start Date calendar to year 2020
    And User navigates Start Date calendar to month 1
    Then Start Date calendar header should display month "Jan"

  @OQC-015 @Positive @High
  Scenario: OQC-015 Select 1 January 2020
    Given Staff user logs into On Hold QC Claims module with configured credentials
    When User opens On Hold QC Claims URL via menu
    And User selects Start Date "2020-01-01" via calendar picker
    Then Start Date field should be populated with "01/01/2020"

  @OQC-016 @Positive @High
  Scenario: OQC-016 Search using selected Start Date
    Given Staff user logs into On Hold QC Claims module with configured credentials
    When User opens On Hold QC Claims URL via menu
    And User selects Start Date "2020-01-01" via calendar picker
    And User clicks Submit on On Hold QC Claims
    Then On Hold QC Claims search should display matching results or a clear no-records state

  @OQC-017 @Positive @High
  Scenario: OQC-017 Search using patient and Start Date together
    Given Staff user logs into On Hold QC Claims module with configured credentials
    When User opens On Hold QC Claims URL via menu
    And User searches and selects a patient from Patient Search modal
    And User selects Start Date "2020-01-01" via calendar picker
    And User clicks Submit on On Hold QC Claims
    Then On Hold QC Claims results should execute for the selected patient without error

  @OQC-018 @Positive @High
  Scenario: OQC-018 Reset entered search criteria
    Given Staff user logs into On Hold QC Claims module with configured credentials
    When User opens On Hold QC Claims URL via menu
    And User searches and selects a patient from Patient Search modal
    And User selects Start Date "2020-01-01" via calendar picker
    And User clicks Reset on On Hold QC Claims
    Then On Hold QC Claims search fields should return to their default values

  @OQC-019 @Positive @Low
  Scenario: OQC-019 Click Reset when form is already at default
    Given Staff user logs into On Hold QC Claims module with configured credentials
    When User opens On Hold QC Claims URL via menu
    And User clicks Reset on On Hold QC Claims
    Then On Hold QC Claims search fields should return to their default values

  @OQC-020 @Positive @High
  Scenario: OQC-020 Verify matching Claim ID is clickable
    Given Staff user logs into On Hold QC Claims module with configured credentials
    When User opens On Hold QC Claims URL via menu
    And User searches On Hold QC Claims by valid Claim ID "1000958643"
    And User clicks Claim ID link "1000958643" in On Hold QC Claims results
    Then Claim Details view should open specifically for Claim ID "1000958643"

  @OQC-021 @Positive @Medium
  Scenario: OQC-021 Verify Cancel button closes current panel/view
    Given Staff user logs into On Hold QC Claims module with configured credentials
    When User opens On Hold QC Claims URL via menu
    And User searches On Hold QC Claims by valid Claim ID "1000958643"
    And User clicks Claim ID link "1000958643" in On Hold QC Claims results
    And User clicks Cancel on Claim Details page
    Then Claim Details panel should close and return cleanly to On Hold QC Claims

  @OQC-022 @Positive @Medium
  Scenario: OQC-022 Verify Go Back action
    Given Staff user logs into On Hold QC Claims module with configured credentials
    When User opens On Hold QC Claims URL via menu
    And User clicks Go Back on On Hold QC Claims
    Then Application should navigate back cleanly without errors

  @OQC-023 @Positive @Medium
  Scenario: OQC-023 Verify browser Back from claim details
    Given Staff user logs into On Hold QC Claims module with configured credentials
    When User opens On Hold QC Claims URL via menu
    And User searches On Hold QC Claims by valid Claim ID "1000958643"
    And User clicks Claim ID link "1000958643" in On Hold QC Claims results
    And User uses browser Back from Claim Details
    Then User should return to On Hold QC Claims search page cleanly

  @OQC-024 @Positive @Low
  Scenario: OQC-024 Verify page scrolling
    Given Staff user logs into On Hold QC Claims module with configured credentials
    When User opens On Hold QC Claims URL via menu
    And User clicks Submit on On Hold QC Claims without entering filters
    And User scrolls down and back up on On Hold QC Claims page
    Then On Hold QC Claims page layout should remain intact after scrolling

  @OQC-025 @Positive @High
  Scenario: OQC-025 Verify a new search replaces previous results
    Given Staff user logs into On Hold QC Claims module with configured credentials
    When User opens On Hold QC Claims URL via menu
    And User runs a first search by Claim ID "1000958643" and then a new search with default criteria
    Then Latest search results should refresh and replace the previous single-claim results

  @OQC-026 @Positive @Medium
  Scenario: OQC-026 Search using a partial patient name
    Given Staff user logs into On Hold QC Claims module with configured credentials
    When User opens On Hold QC Claims URL via menu
    And User searches partial patient name "a" in Patient Search modal
    Then Partial patient name search should display matching patients or a clear no-result message

  @OQC-027 @Positive @Low
  Scenario: OQC-027 Close date picker without selecting a date
    Given Staff user logs into On Hold QC Claims module with configured credentials
    When User opens On Hold QC Claims URL via menu
    And User opens and closes Start Date picker without selecting a date
    Then Start Date picker should close without populating an unintended date

  # ==================== NEGATIVE SCENARIOS (OQC-028 to OQC-048) ====================

  @OQC-028 @Negative @Medium
  Scenario: OQC-028 Search with a non-existing patient
    Given Staff user logs into On Hold QC Claims module with configured credentials
    When User opens On Hold QC Claims URL via menu
    And User searches Patient Search modal with non-existing name "ZZZ_TestPatient_999"
    Then Patient Search modal should display zero unrelated matching records

  @OQC-029 @Negative @Medium
  Scenario: OQC-029 Search patient with special characters
    Given Staff user logs into On Hold QC Claims module with configured credentials
    When User opens On Hold QC Claims URL via menu
    And User searches Patient Search modal with special characters "!@#$%^&*()"
    Then Patient Search modal should safely handle input without crashing or returning unrelated patients

  @OQC-030 @Negative @Critical
  Scenario: OQC-030 Search patient with script/SQL-like input
    Given Staff user logs into On Hold QC Claims module with configured credentials
    When User opens On Hold QC Claims URL via menu
    And User searches Patient Search modal with script and SQL injection payload "' OR '1'='1; <script>alert(1)</script>"
    Then Patient Search modal should treat injection input as data without executing script or exposing records

  @OQC-031 @Negative @Medium
  Scenario: OQC-031 Attempt to select without a patient result
    Given Staff user logs into On Hold QC Claims module with configured credentials
    When User opens On Hold QC Claims URL via menu
    And User searches Patient Search modal with non-existing name "ZZZ_TestPatient_999"
    Then Patient Search modal should not allow applying an invalid patient selection

  @OQC-032 @Negative @Medium
  Scenario: OQC-032 Search with invalid/non-existing Claim ID
    Given Staff user logs into On Hold QC Claims module with configured credentials
    When User opens On Hold QC Claims URL via menu
    And User searches On Hold QC Claims by synthetic non-existing Claim ID
    Then On Hold QC Claims results should show zero records and a clear empty state

  @OQC-033 @Negative @Medium
  Scenario: OQC-033 Enter invalid date format
    Given Staff user logs into On Hold QC Claims module with configured credentials
    When User opens On Hold QC Claims URL via menu
    And User types invalid Start Date "32/15/2026" and clicks Submit
    Then Invalid Start Date "32/15/2026" should be rejected or cleared without crashing

  @OQC-034 @Negative @Low
  Scenario: OQC-034 Select a future Start Date
    Given Staff user logs into On Hold QC Claims module with configured credentials
    When User opens On Hold QC Claims URL via menu
    And User selects future Start Date "2028-01-15" and clicks Submit on On Hold QC Claims
    Then Future Start Date search should return zero records or display date validation

  @OQC-035 @Negative @Low
  Scenario: OQC-035 Search using a date outside the supported range
    Given Staff user logs into On Hold QC Claims module with configured credentials
    When User opens On Hold QC Claims URL via menu
    And User sets Start Date later than End Date on On Hold QC Claims and clicks Submit
    Then Inverted out-of-range dates should display a clear validation message

  @OQC-036 @Negative @High
  Scenario: OQC-036 Verify Reset clears selected patient and date
    Given Staff user logs into On Hold QC Claims module with configured credentials
    When User opens On Hold QC Claims URL via menu
    And User searches and selects a patient from Patient Search modal
    And User selects Start Date "2020-01-01" via calendar picker
    And User clicks Reset on On Hold QC Claims
    Then No stale patient or Start Date criteria should remain after Reset

  @OQC-037 @Negative @Medium
  Scenario: OQC-037 Verify Cancel does not save unintended changes
    Given Staff user logs into On Hold QC Claims module with configured credentials
    When User opens On Hold QC Claims URL via menu
    And User opens Claim Details for "1000958643" modifies a field clicks Cancel and reopens it
    Then Unsaved cancelled modification should not be persisted on Claim Details

  @OQC-038 @Negative @Medium
  Scenario: OQC-038 Click Submit repeatedly
    Given Staff user logs into On Hold QC Claims module with configured credentials
    When User opens On Hold QC Claims URL via menu
    And User rapidly double-clicks Submit on On Hold QC Claims
    Then Only a single On Hold QC search request should be fired

  @OQC-039 @Negative @Critical
  Scenario: OQC-039 Submit search after session expiry
    Given Staff user logs into On Hold QC Claims module with configured credentials
    When User opens On Hold QC Claims URL via menu
    And User expires session storage and cookies and clicks Submit on On Hold QC Claims
    Then Expired session should redirect to login or block unauthorized search

  @OQC-040 @Negative @Critical
  Scenario: OQC-040 Attempt to access claim details without authorization
    Given Unauthenticated user opens On Hold QC Claims browser session
    When Unauthenticated user navigates directly to Claim Details URL for "1000958643"
    Then Unauthorized user should be denied access and redirected to login

  @OQC-041 @Negative @Medium
  Scenario: OQC-041 Verify empty search result handling
    Given Staff user logs into On Hold QC Claims module with configured credentials
    When User opens On Hold QC Claims URL via menu
    And User runs a valid search and then searches synthetic non-existing Claim ID
    Then On Hold QC Claims results should show zero records and a clear empty state

  @OQC-042 @Negative @High
  Scenario: OQC-042 Handle network/server failure during search
    Given Staff user logs into On Hold QC Claims module with configured credentials
    When User opens On Hold QC Claims URL via menu
    And User simulates a network interruption during On Hold QC Claims Submit
    Then On Hold QC Claims should display an error toast and not show stale results as new

  @OQC-043 @Negative @Low
  Scenario: OQC-043 Change date picker selections repeatedly
    Given Staff user logs into On Hold QC Claims module with configured credentials
    When User opens On Hold QC Claims URL via menu
    And User repeatedly changes year and month in Start Date picker and selects "2020-01-01"
    Then Start Date field should be populated with "01/01/2020"

  @OQC-044 @Negative @Low
  Scenario: OQC-044 Refresh the search page
    Given Staff user logs into On Hold QC Claims module with configured credentials
    When User opens On Hold QC Claims URL via menu
    And User refreshes the On Hold QC Claims browser page
    Then Application should reload cleanly without uncaught errors

  @OQC-045 @Negative @Low
  Scenario: OQC-045 Verify layout at different browser zoom levels
    Given Staff user logs into On Hold QC Claims module with configured credentials
    When User opens On Hold QC Claims URL via menu
    And User inspects On Hold QC Claims at 75 percent and 125 percent browser zoom
    Then On Hold QC Claims controls should remain visible and usable across zoom levels

  @OQC-046 @Negative @High
  Scenario: OQC-046 Verify claim details load when clicking Claim ID
    Given Staff user logs into On Hold QC Claims module with configured credentials
    When User opens On Hold QC Claims URL via menu
    And User searches On Hold QC Claims by valid Claim ID "1000958643"
    And User clicks Claim ID link "1000958643" in On Hold QC Claims results
    Then Modify Claim page should load saved claim details for "1000958643" without any claim loading error

  @OQC-047 @Negative @Critical
  Scenario: OQC-047 Verify behavior when claim details fail to load
    Given Staff user logs into On Hold QC Claims module with configured credentials
    When User opens On Hold QC Claims URL via menu
    And User searches On Hold QC Claims by valid Claim ID "1000958643"
    And User clicks Claim ID link "1000958643" in On Hold QC Claims results
    Then When claim details fail to load Update Claim should be disabled or hidden instead of exposing an editable blank form

  @OQC-048 @Negative @Critical
  Scenario: OQC-048 Verify Update Claim is blocked when claim details have not loaded
    Given Staff user logs into On Hold QC Claims module with configured credentials
    When User opens On Hold QC Claims URL via menu
    And User searches On Hold QC Claims by valid Claim ID "1000958643"
    And User clicks Claim ID link "1000958643" in On Hold QC Claims results
    And User attempts to click Update Claim while claim details have failed to load
    Then Application must block Update Claim submission so blank values cannot overwrite claim "1000958643"
