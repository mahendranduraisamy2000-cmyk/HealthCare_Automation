@WriteOff
Feature: Reports - Write-Off Claims End-to-End Automation Suite (TC_WO_001 to TC_WO_036)
  Verify Write-Off page load, interlinked Patient Search criteria, date range filtering,
  pagination, claim selection, reason validation, status-specific write-off workflows,
  duplicate submission prevention, server failure handling, navigation, and usability.

  Background:
    Given Staff user logs into Write-Off module with configured credentials

  @TC_WO_001 @Positive @High
  Scenario: TC_WO_001 Open Write-Off page
    When User navigates to Reports Write-Off page
    Then Write-Off search page should load cleanly with all expected controls

  @TC_WO_002 @Positive @High
  Scenario: TC_WO_002 Search patient using valid Patient ID
    When User navigates to Reports Write-Off page
    And User searches patient in Write-Off using an existing Patient ID
    Then Matching patient record should be displayed for the searched Patient ID

  @TC_WO_003 @Positive @High
  Scenario: TC_WO_003 Search patient using valid National ID
    When User navigates to Reports Write-Off page
    And User searches patient in Write-Off using an existing National ID
    Then Matching patient record should be displayed for the searched National ID

  @TC_WO_004 @Positive @Medium
  Scenario: TC_WO_004 Search patient using First Name
    When User navigates to Reports Write-Off page
    And User searches patient in Write-Off using an existing First Name
    Then Matching patient records should be displayed for the searched First Name

  @TC_WO_005 @Positive @Medium
  Scenario: TC_WO_005 Search patient using Last Name
    When User navigates to Reports Write-Off page
    And User searches patient in Write-Off using an existing Last Name
    Then Matching patient records should be displayed for the searched Last Name

  @TC_WO_006 @Positive @Medium
  Scenario: TC_WO_006 Search patient using Date of Birth
    When User navigates to Reports Write-Off page
    And User searches patient in Write-Off using an existing Date of Birth
    Then Matching patient records should be displayed for the searched Date of Birth

  @TC_WO_007 @Positive @High
  Scenario: TC_WO_007 Search using valid SSN
    When User navigates to Reports Write-Off page
    And User searches patient in Write-Off using an existing SSN
    Then Matching patient record should be displayed for the searched SSN

  @TC_WO_008 @Positive @Medium
  Scenario: TC_WO_008 Search using multiple supported criteria
    When User navigates to Reports Write-Off page
    And User searches patient in Write-Off using combined Patient ID and Name criteria
    Then Matching patient record should satisfy all entered search criteria

  @TC_WO_009 @Negative @High
  Scenario: TC_WO_009 Search with a non-existing Patient ID
    When User navigates to Reports Write-Off page
    And User searches patient in Write-Off with a synthetic non-existing Patient ID
    Then Patient search should display zero records and a clear no-results message

  @TC_WO_010 @Negative @Medium
  Scenario: TC_WO_010 Search with an invalid National ID format
    When User navigates to Reports Write-Off page
    And User searches patient in Write-Off with invalid National ID format "@@@INVALID###"
    Then Invalid National ID search should be validated or return zero results stably

  @TC_WO_011 @Negative @High
  Scenario: TC_WO_011 Search with blank criteria
    When User navigates to Reports Write-Off page
    And User submits patient search in Write-Off with blank criteria
    Then Blank patient search should follow defined behavior without auto-selecting a patient

  @TC_WO_012 @Negative @Medium
  Scenario: TC_WO_012 Search with unsupported or future Date of Birth
    When User navigates to Reports Write-Off page
    And User searches patient in Write-Off with future Date of Birth "12/31/2035"
    Then Future Date of Birth search should be prevented or return validation or zero results

  @TC_WO_013 @Positive @Low
  Scenario: TC_WO_013 Close patient search panel without selecting a patient
    When User navigates to Reports Write-Off page
    And User opens Search Patient panel and closes it without selecting a patient
    Then User should return to Write-Off page with no patient selected

  @TC_WO_014 @Positive @Medium
  Scenario: TC_WO_014 Reset patient search criteria
    When User navigates to Reports Write-Off page
    And User enters patient search criteria and clicks Clear
    Then Patient search fields should reset to empty values

  @TC_WO_015 @Positive @High
  Scenario: TC_WO_015 Search using valid Start Date
    When User navigates to Reports Write-Off page
    And User selects a valid Start Date one year ago and submits Write-Off search
    Then Write-Off search results should display unpaid claims correctly

  @TC_WO_016 @Positive @High
  Scenario: TC_WO_016 Search using a date range
    When User navigates to Reports Write-Off page
    And User submits Write-Off search for valid date range from one year ago to today
    Then All returned Write-Off claims should fall within the selected date range

  @TC_WO_017 @Negative @High
  Scenario: TC_WO_017 Search with Start Date later than End Date
    When User navigates to Reports Write-Off page
    And User submits Write-Off search with Start Date later than End Date
    Then System should display validation or prevent inverted Write-Off date range

  @TC_WO_018 @Negative @Medium
  Scenario: TC_WO_018 Search with no matching date range
    When User navigates to Reports Write-Off page
    And User submits Write-Off search for date range "2005-01-01" to "2005-01-15" with no data
    Then Write-Off search should display zero claims and no-data message

  @TC_WO_019 @Positive @Medium
  Scenario: TC_WO_019 Navigate through result pages
    When User navigates to Reports Write-Off page
    And User submits default Write-Off search and navigates to result page 2
    Then Write-Off result pagination should advance to page 2 and display next page records

  @TC_WO_020 @Positive @High
  Scenario: TC_WO_020 Select one eligible write-off record
    When User navigates to Reports Write-Off page
    And User submits default Write-Off search and selects 1 eligible record
    Then Exactly 1 Write-Off record checkbox should be selected

  @TC_WO_021 @Positive @High
  Scenario: TC_WO_021 Select multiple eligible records
    When User navigates to Reports Write-Off page
    And User submits default Write-Off search and selects 2 eligible records
    Then Exactly 2 Write-Off record checkboxes should be selected

  @TC_WO_022 @Negative @High
  Scenario: TC_WO_022 Apply Write-Off without selecting a record
    When User navigates to Reports Write-Off page
    And User submits default Write-Off search and clicks Apply Write-Off without selecting any record
    Then System should prevent write-off and display a selection validation warning

  @TC_WO_023 @Negative @High
  Scenario: TC_WO_023 Attempt to select a record in an ineligible status
    When User navigates to Reports Write-Off page
    And User submits default Write-Off search and locates a Paid status record
    Then Ineligible Paid status record should not be selectable for write-off

  @TC_WO_024 @Positive @High
  Scenario: TC_WO_024 Enter a valid write-off reason or comment
    When User navigates to Reports Write-Off page
    And User submits default Write-Off search and enters a valid synthetic write-off reason
    Then Write-Off comments field should accept and retain the entered reason

  @TC_WO_025 @Negative @High
  Scenario: TC_WO_025 Submit without a required write-off reason
    When User navigates to Reports Write-Off page
    And User submits default Write-Off search and applies Write-Off with blank reason
    Then System should block Write-Off submission when reason is blank

  @TC_WO_026 @Negative @Medium
  Scenario: TC_WO_026 Enter an over-length or unsupported comment
    When User navigates to Reports Write-Off page
    And User submits default Write-Off search and enters an over-length unsupported write-off comment
    Then Write-Off comments field should enforce a maximum length or reject unsupported input

  @TC_WO_027 @Positive @High
  Scenario: TC_WO_027 Apply Write-Off to a selected eligible record
    When User navigates to Reports Write-Off page
    And User submits default Write-Off search and applies Write-Off to an eligible record with valid reason
    Then Write-Off submission should succeed with confirmation feedback

  @TC_WO_028 @Positive @High
  Scenario: TC_WO_028 Verify processing for record in On Hold - QC status
    When User navigates to Reports Write-Off page
    And User submits default Write-Off search and applies Write-Off to a record in status "On Hold - QC"
    Then System should process the "On Hold - QC" record and display workflow outcome feedback

  @TC_WO_029 @Positive @High
  Scenario: TC_WO_029 Verify processing for record in Paid status
    When User navigates to Reports Write-Off page
    And User submits default Write-Off search and applies Write-Off to a record in status "Paid"
    Then System should process the "Paid" record and display workflow outcome feedback

  @TC_WO_030 @Positive @High
  Scenario: TC_WO_030 Verify processing for record in Send for Authorization status
    When User navigates to Reports Write-Off page
    And User submits default Write-Off search and applies Write-Off to a record in status "Send for Authorization"
    Then System should process the "Send for Authorization" record and display workflow outcome feedback

  @TC_WO_031 @Negative @High
  Scenario: TC_WO_031 Prevent duplicate submission on repeated clicks
    When User navigates to Reports Write-Off page
    And User submits default Write-Off search and rapidly double-clicks Apply Write-Off on a selected record
    Then Only a single write-off submission request should be sent

  @TC_WO_032 @Negative @High
  Scenario: TC_WO_032 Handle server or network failure during submission
    When User navigates to Reports Write-Off page
    And User simulates a server failure during Write-Off submission for a selected record
    Then Write-Off page should display an error without false success and keep data consistent

  @TC_WO_033 @Positive @High
  Scenario: TC_WO_033 Verify selected record after successful submission
    When User navigates to Reports Write-Off page
    And User submits default Write-Off search and applies Write-Off to an eligible record with valid reason
    And User searches again for the processed Write-Off Claim ID
    Then Processed Write-Off record should not remain available for duplicate processing

  @TC_WO_034 @Positive @Low
  Scenario: TC_WO_034 Return to previous page using back arrow
    When User navigates to Reports Write-Off page
    And User clicks Go Back arrow from Write-Off page
    Then Application should return cleanly to the previous page

  @TC_WO_035 @Positive @Low
  Scenario: TC_WO_035 Verify page remains usable after browser back navigation
    When User navigates to Reports Write-Off page
    And User opens Search Patient and uses browser Back navigation
    Then Write-Off page should remain usable with no duplicate write-off action triggered

  @TC_WO_036 @Positive @Low
  Scenario: TC_WO_036 Scroll through page and access lower controls
    When User navigates to Reports Write-Off page
    And User submits default Write-Off search
    Then User should be able to scroll smoothly down and up and access lower Write-Off controls
