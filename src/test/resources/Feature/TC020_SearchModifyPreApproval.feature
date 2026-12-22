@SearchModifyPreApproval
Feature: Search Preapproval and Modify Pre Approval
  As an authorized healthcare office manager
  I want to search existing pre-approvals and modify Pre Approval details accurately
  So that pre-authorization clinical, encounter, diagnosis, and procedure records remain valid and secure

  Background:
    Given user launches the application
    And user logs in with valid credentials

  @PA001 @Positive @Smoke @High
  Scenario: PA001 - Open Search Preapproval page and verify default filters and 10 table columns
    Given user navigates to Search Preapproval page
    Then Search Preapproval page should display default filters and 10 table columns

  @PA002 @Positive @Smoke @High
  Scenario: PA002 - Search pre-approval by exact valid PreApproval Request Id
    Given user navigates to Search Preapproval page
    When user enters Search Preapproval Request Id "223"
    And user clicks Search Preapproval Submit button
    Then Search Preapproval results should display PreApproval ID "223" for "Locoptpatone lnm"

  @PA003 @Positive @High
  Scenario: PA003 - Search pre-approvals by First Name, Last Name, and Date Range
    Given user navigates to Search Preapproval page
    When user enters Search Preapproval First Name "Locoptpatone"
    And user enters Search Preapproval Last Name "lnm"
    And user enters Search Preapproval From Date "02/05/2020" and To Date "12/17/2026"
    And user clicks Search Preapproval Submit button
    Then Search Preapproval results should display records matching "Locoptpatone lnm"

  @PA004 @Positive @Medium
  Scenario: PA004 - Filter Preapproval List via Search preapprovals input and sort columns
    Given user navigates to Search Preapproval page
    When user filters Preapproval List table with "223"
    Then Search Preapproval results should display PreApproval ID "223" for "Locoptpatone lnm"
    When user clears Preapproval List filter and sorts by "PREAPPROVAL ID"
    Then Search Preapproval table should remain functional after sorting

  @PA005 @Positive @High
  Scenario: PA005 - Clear button resets all Search Preapproval filter criteria
    Given user navigates to Search Preapproval page
    When user enters Search Preapproval Request Id "223"
    And user enters Search Preapproval First Name "Locoptpatone"
    And user enters Search Preapproval Last Name "lnm"
    And user clicks Search Preapproval Clear button
    Then Search Preapproval text filters should be reset cleanly

  @PA006 @Positive @Smoke @High
  Scenario: PA006 - Click PreApproval ID 228 link to open Modify Pre Approval screen
    Given user navigates to Search Preapproval page
    When user clicks PreApproval ID link "223" in Search Preapproval results
    Then Modify Pre Approval page should display Pre Approval ID "223" with all pre-populated details

  @PA007 @Negative @High
  Scenario: PA007 - Search with non-existent PreApproval Request Id shows empty state
    Given user navigates to Search Preapproval page
    When user enters Search Preapproval Request Id "878"
    And user clicks Search Preapproval Submit button
    Then Search Preapproval should display zero matching records without error

  @PA008 @Negative @High
  Scenario: PA008 - Search with alphabets and special characters in PreApproval Request Id
    Given user navigates to Search Preapproval page
    When user enters Search Preapproval Request Id "ABC@@@###"
    And user clicks Search Preapproval Submit button
    Then Search Preapproval should display zero matching records without error

  @PA009 @Negative @High
  Scenario: PA009 - Search with From Date greater than To Date
    Given user navigates to Search Preapproval page
    When user enters Search Preapproval From Date "12/15/2020" and To Date "09/15/2026"
    And user clicks Search Preapproval Submit button
    Then Search Preapproval should reject inverted date range or return zero records

  @PA010 @Boundary @Medium
  Scenario: PA010 - BVA - Same-day search where From Date equals To Date
    Given user navigates to Search Preapproval page
    When user enters Search Preapproval From Date "02/05/2020" and To Date "12/17/2026"
    And user clicks Search Preapproval Submit button
    Then Search Preapproval results should display PreApproval ID "227" for "Ahmed Al Amir"

  @PA011 @Edge @High
  Scenario: PA011 - Edge - Rapid Submit clicks and XSS SQLi payload in Search Preapproval filters
    Given user navigates to Search Preapproval page
    When user clicks Search Preapproval Submit button rapidly 3 times
    And user enters Search Preapproval First Name "<script>alert(1)</script>"
    And user enters Search Preapproval Last Name "' OR '1'='1"
    And user clicks Search Preapproval Submit button
    Then Search Preapproval should handle unsafe input and rapid clicks cleanly

  @PA012 @Edge @High
  Scenario: PA012 - Security - Direct URL access to Search Preapproval after session logout
    Given user navigates to Search Preapproval page
    When user clears session and navigates directly to Search Preapproval URL
    Then Pre Approval unauthorized access should redirect to Login page

  @PA013 @Positive @Smoke @High
  Scenario: PA013 - Verify Pre Approval 228 opens with all pre-populated patient, physician, and encounter details
    Given user opens Modify Pre Approval for ID "227"
    Then Modify Pre Approval page should display Pre Approval ID "227" with all pre-populated details

  @PA014 @Positive @High
  Scenario: PA014 - Verify read-only system fields cannot be manually edited
    Given user opens Modify Pre Approval for ID "227"
    Then all Pre Approval read-only fields should ignore manual edits

  @PA015 @Positive @High
  Scenario: PA015 - Update Pre Auth Date DOS, save, verify persistence, and restore original
    Given user opens Modify Pre Approval for ID "227"
    When user updates Pre Auth Date DOS to "25/06/2026" and saves Pre Approval
    Then Pre Approval save confirmation should appear and DOS "25/06/2026" should persist on reload then restore "25/06/2026"

  @PA016 @Positive @High
  Scenario: PA016 - Update Location, Rend.Physician, and Pro.Physician dropdowns and restore originals
    Given user opens Modify Pre Approval for ID "227"
    When user updates Location to "LocationOptThre" and Physicians to "Dr karan Appi" and saves Pre Approval
    Then updated Location "LocationOptThre" and Physician "Dr karan Appi" should persist on reload then restore originals

  @PA017 @Positive @High
  Scenario: PA017 - Update Encounter Type, Encounter Start Type, and Encounter End Type dropdowns
    Given user opens Modify Pre Approval for ID "227"
    When user updates Encounter dropdowns to alternate options and saves Pre Approval
    Then updated Encounter dropdown values should persist on reload then restore originals

  @PA018 @Positive @High
  Scenario: PA018 - Verify Encounter Transfer Start and End lookup modals and update facility codes
    Given user opens Modify Pre Approval for ID "227"
    When user verifies Transfer Start and Transfer End facility lookup modals and updates codes
    Then updated Transfer facility codes should persist on reload then restore originals

  @PA019 @Positive @High
  Scenario: PA019 - Click Search Patient button to open Patient Search lookup
    Given user opens Modify Pre Approval for ID "227"
    When user clicks Search Patient button on Modify Pre Approval
    Then Patient Search lookup page should open cleanly

  @PA020 @Positive @High
  Scenario: PA020 - Add valid ICD Diagnosis Code, save, and remove cleanly
    Given user opens Modify Pre Approval for ID "227"
    When user adds valid Diagnosis Code "J20.0" via Add Diagnosis Code button
    Then Diagnosis table should include "J20.0" and remove it cleanly after save

  @PA021 @Positive @High
  Scenario: PA021 - Open Add Procedure Codes modal and verify procedure inputs
    Given user opens Modify Pre Approval for ID "227"
    When user opens Add Procedure Codes modal
    Then Add Procedure Code modal should display required procedure inputs and close cleanly

  @PA022 @Positive @High
  Scenario: PA022 - Verify Attach files control and Finalize for Submission readiness
    Given user opens Modify Pre Approval for ID "227"
    Then Attach files control and Finalize for Submission button should be ready on Pre Approval

  @PA023 @Positive @High
  Scenario: PA023 - Verify Search Pre Approval, Cancel, and Close buttons discard unsaved changes
    Given user opens Modify Pre Approval for ID "227"
    When user modifies Transfer Start unsaved and exits via Search Pre Approval, Cancel, and Close buttons
    Then reopening Pre Approval "227" should retain original saved Transfer Start value

  @PA024 @Negative @High
  Scenario: PA024 - Save with mandatory Location cleared blocks save
    Given user opens Modify Pre Approval for ID "227"
    When user clears mandatory Location dropdown and clicks Save Update PreApproval
    Then Pre Approval mandatory validation error should block save

  @PA025 @Negative @High
  Scenario: PA025 - Save with non-existent Patient ID blocks save safely
    Given user opens Modify Pre Approval for ID "223"
    When user sets Patient ID to "9999999999" and clicks Save Update PreApproval
    Then Pre Approval should block invalid Patient ID without corrupting record

  @PA026 @Negative @High
  Scenario: PA026 - Save with blank Pre Auth Date DOS handles safely without saving empty date
    Given user opens Modify Pre Approval for ID "223"
    When user clears Pre Auth Date DOS and clicks Save Update PreApproval
    Then Pre Approval should handle blank DOS safely without saving empty date

  @PA027 @Negative @High
  Scenario: PA027 - Add blank and invalid ICD Diagnosis Code displays validation feedback
    Given user opens Modify Pre Approval for ID "223"
    When user attempts to add blank and invalid Diagnosis Code "BADICD@@@"
    Then invalid Diagnosis Code "BADICD@@@" should not corrupt Diagnosis table

  @PA028 @Negative @High
  Scenario: PA028 - Submit empty Add Procedure Code modal blocks addition with validation
    Given user opens Modify Pre Approval for ID "223"
    When user submits empty Add Procedure Code modal
    Then Add Procedure Code modal should block empty submission with validation message

  @PA029 @Negative @High
  Scenario: PA029 - Security - Invalid preauthId URL and logged-out direct access to Pre Approval 228
    Given user opens Modify Pre Approval for ID "223"
    When user accesses Modify Pre Approval with invalid ID "999" and then accesses "223" after logout
    Then Pre Approval unauthorized access should redirect to Login page

  @PA030 @Boundary @Medium
  Scenario: PA030 - BVA - Leap day DOS, identical Transfer codes, and over-limit length input
    Given user opens Modify Pre Approval for ID "223"
    When user tests boundary leap day "02/29/2024", identical Transfer codes, and over-limit length input
    Then boundary inputs should be handled safely without UI crash

  @PA031 @Edge @High
  Scenario: PA031 - Security - XSS and SQLi payloads in editable Pre Approval inputs
    Given user opens Modify Pre Approval for ID "227"
    When user enters XSS and SQLi payloads into editable Pre Approval fields
    Then Pre Approval page should handle security payloads safely without executing scripts

  @PA032 @Edge @High
  Scenario: PA032 - Edge - Browser refresh discards unsaved edits and rapid repeated Save clicks remain idempotent
    Given user opens Modify Pre Approval for ID "227"
    When user edits Transfer Start without saving, refreshes page, and clicks Save Update PreApproval rapidly 3 times
    Then Pre Approval record should remain idempotent with no duplicate Diagnosis or Procedure rows
