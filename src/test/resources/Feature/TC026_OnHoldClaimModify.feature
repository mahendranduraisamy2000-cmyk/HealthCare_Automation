@OnHoldClaimModify @ClaimsPostFix
Feature: On Hold QC & Claim Search / Modify Claim (ICD10) Post-Fix Automation Suite (CLM-001 to CLM-052)

  # ==================== NAVIGATION & CLAIM DETAILS POSITIVE FLOWS (CLM-001 to CLM-020) ====================

  @CLM-001 @Positive @High
  Scenario: CLM-001 Verify Claim Search page opens successfully
    Given Billing user logs into Claim Modify post-fix module with configured credentials
    When User navigates to Claim Search 10 page
    Then Claim Search 10 page should load cleanly without blank screen or stuck spinner

  @CLM-002 @Positive @High
  Scenario: CLM-002 Verify On Hold QC Claims menu navigation
    Given Billing user logs into Claim Modify post-fix module with configured credentials
    When User navigates to Claim Search 10 page
    And User opens On Hold QC Claims from application menu
    Then On Hold QC Claims Search page should open successfully

  @CLM-003 @Positive @Medium
  Scenario: CLM-003 Close the opened panel using close icon
    Given Billing user logs into Claim Modify post-fix module with configured credentials
    When User opens Modify Claim Details for Claim ID "1000958643"
    And User opens and closes the ICD selection panel twice using the close icon
    Then ICD panel should close cleanly and Modify Claim page should remain usable

  @CLM-004 @Positive @High
  Scenario: CLM-004 Submit search with default criteria
    Given Billing user logs into Claim Modify post-fix module with configured credentials
    When User navigates to Claim Search 10 page
    And User clicks Submit on Claim Search 10 with default criteria
    Then Claim Search 10 should display matching claims or a clear no-records state without error

  @CLM-005 @Positive @High
  Scenario: CLM-005 Open a claim from the Claim ID link
    Given Billing user logs into Claim Modify post-fix module with configured credentials
    When User navigates to Claim Search 10 page
    And User searches Claim Search 10 by Claim ID "1000958643" and clicks the Claim ID link
    Then Modify Claim Details page should open for Claim ID "1000958643"

  @CLM-006 @Positive @High
  Scenario: CLM-006 Verify claim details page is usable after opening
    Given Billing user logs into Claim Modify post-fix module with configured credentials
    When User opens Modify Claim Details for Claim ID "1000958643"
    And User scrolls down and back up on Modify Claim Details page
    Then Modify Claim Details page should remain intact and usable after scrolling

  @CLM-007 @Positive @High
  Scenario: CLM-007 Enter a valid File Ref No
    Given Billing user logs into Claim Modify post-fix module with configured credentials
    When User opens Modify Claim Details for Claim ID "1000958643"
    And User enters File Ref No "1112" on Modify Claim Details
    Then File Ref No field should display "1112"

  @CLM-008 @Positive @High
  Scenario: CLM-008 Open ICD selection panel
    Given Billing user logs into Claim Modify post-fix module with configured credentials
    When User opens Modify Claim Details for Claim ID "1000958643"
    And User clicks the ICD action button for Diagnosis slot 1
    Then ICD selection modal should open and display ICD options

  @CLM-009 @Positive @High
  Scenario: CLM-009 Select ICD category H
    Given Billing user logs into Claim Modify post-fix module with configured credentials
    When User opens Modify Claim Details for Claim ID "1000958643"
    And User opens ICD modal and selects category "H"
    Then ICD category "H" should be highlighted and display related H codes

  @CLM-010 @Positive @High
  Scenario: CLM-010 Select ICD code I50
    Given Billing user logs into Claim Modify post-fix module with configured credentials
    When User opens Modify Claim Details for Claim ID "1000958643"
    And User opens ICD modal for slot 5 searches and selects ICD code "I50"
    Then ICD code starting with "I50" should be applied to Diagnosis slot 5

  @CLM-011 @Positive @High
  Scenario: CLM-011 Add a new line item
    Given Billing user logs into Claim Modify post-fix module with configured credentials
    When User opens Modify Claim Details for Claim ID "1000958643"
    And User clicks Add Line Item on Modify Claim Details
    Then A new editable service line row should be added to the table

  @CLM-012 @Positive @High
  Scenario: CLM-012 Enter a valid line item code
    Given Billing user logs into Claim Modify post-fix module with configured credentials
    When User opens Modify Claim Details for Claim ID "1000958643"
    And User adds a line item and enters Code "5544"
    Then New line item Code field should retain "5544"

  @CLM-013 @Positive @Medium
  Scenario: CLM-013 Enter a valid zero amount before editing
    Given Billing user logs into Claim Modify post-fix module with configured credentials
    When User opens Modify Claim Details for Claim ID "1000958643"
    And User adds a line item and inspects its initial amount field
    Then Initial line item amount should be "0.00" and editable

  @CLM-014 @Positive @High
  Scenario: CLM-014 Update line item amount to 60.00
    Given Billing user logs into Claim Modify post-fix module with configured credentials
    When User opens Modify Claim Details for Claim ID "1000958643"
    And User adds a line item and updates its amount to "60.00"
    Then New line item amount field should display "60.00"

  @CLM-015 @Positive @High
  Scenario: CLM-015 Select On Hold - QC status
    Given Billing user logs into Claim Modify post-fix module with configured credentials
    When User opens Modify Claim Details for Claim ID "1000958643"
    And User adds a line item and selects line status "On Hold - QC"
    Then Line status dropdown should display "On Hold - QC"

  @CLM-016 @Positive @High
  Scenario: CLM-016 Change status to Send to Primary - Green Claim
    Given Billing user logs into Claim Modify post-fix module with configured credentials
    When User opens Modify Claim Details for Claim ID "1000958643"
    And User adds a line item and selects line status "Send to Primary - Green Claim"
    Then Line status dropdown should display "Send to Primary - Green Claim"

  @CLM-017 @Positive @High
  Scenario: CLM-017 Submit claim with valid details
    Given Billing user logs into Claim Modify post-fix module with configured credentials
    When User opens Modify Claim Details for Claim ID "1000958643"
    And User populates File Ref No "1112" verifies ICD and clicks Submit
    Then Validation and Rule Check confirmation dialog should open cleanly

  @CLM-018 @Positive @High
  Scenario: CLM-018 Confirm successful submission dialog
    Given Billing user logs into Claim Modify post-fix module with configured credentials
    When User opens Modify Claim Details for Claim ID "1000958643"
    And User populates File Ref No "1112" submits and clicks OK on confirmation dialog
    Then Claim update should succeed and redirect to Claim Search 10 page

  @CLM-019 @Positive @High
  Scenario: CLM-019 Add multiple line items to one claim
    Given Billing user logs into Claim Modify post-fix module with configured credentials
    When User opens Modify Claim Details for Claim ID "1000958643"
    And User adds two line items with codes "5544" and "8989" and amounts "60.00" and "100.00"
    Then Both line items should retain their respective codes and amounts independently

  @CLM-020 @Positive @Medium
  Scenario: CLM-020 Verify claim remains accessible after scrolling
    Given Billing user logs into Claim Modify post-fix module with configured credentials
    When User opens Modify Claim Details for Claim ID "1000958643"
    And User adds two line items and scrolls to bottom and back to top
    Then Modify Claim Details page should remain intact and usable after scrolling

  # ==================== NEGATIVE & BOUNDARY VALIDATIONS (CLM-021 to CLM-037) ====================

  @CLM-021 @Negative @High
  Scenario: CLM-021 Submit with invalid or unknown claim reference
    Given Billing user logs into Claim Modify post-fix module with configured credentials
    When User navigates to Claim Search 10 page
    And User searches Claim Search 10 by Claim ID "INVALID-000"
    Then Claim Search 10 should return zero matching records without crashing

  @CLM-022 @Negative @Medium
  Scenario: CLM-022 Submit with blank required search criteria
    Given Billing user logs into Claim Modify post-fix module with configured credentials
    When User navigates to Claim Search 10 page
    And User leaves Claim ID and name filters blank and clicks Submit
    Then Claim Search 10 should handle default blank criteria safely without error

  @CLM-023 @Negative @High
  Scenario: CLM-023 Attempt to open a claim with an invalid Claim ID link
    Given Billing user logs into Claim Modify post-fix module with configured credentials
    When User navigates directly to Modify Claim Details for synthetic nonexistent Claim ID
    Then Application should handle invalid Claim ID gracefully without displaying another claim

  @CLM-024 @Negative @Medium
  Scenario: CLM-024 Enter invalid characters in File Ref No
    Given Billing user logs into Claim Modify post-fix module with configured credentials
    When User opens Modify Claim Details for Claim ID "1000958643"
    And User enters unsupported characters "ABC@#" in File Ref No and clicks Submit
    Then Invalid characters in File Ref No should be rejected with validation before proceeding

  @CLM-025 @Negative @High
  Scenario: CLM-025 Attempt to proceed without selecting an ICD code when required
    Given Billing user logs into Claim Modify post-fix module with configured credentials
    When User opens Modify Claim Details for Claim ID "1000958643"
    And User clears all Diagnosis codes enters File Ref No "1112" and clicks Submit
    Then Modify Claim submission should be blocked with toast containing "Diagnosis 1 code is mandatory"

  @CLM-026 @Negative @Medium
  Scenario: CLM-026 Verify unavailable or invalid ICD code cannot be applied
    Given Billing user logs into Claim Modify post-fix module with configured credentials
    When User opens Modify Claim Details for Claim ID "1000958643"
    And User searches unavailable ICD code "INVALID-999" in ICD selection modal
    Then ICD modal should display zero matching codes and not apply an invalid code

  @CLM-027 @Negative @High
  Scenario: CLM-027 Attempt to add a line item with blank Code
    Given Billing user logs into Claim Modify post-fix module with configured credentials
    When User opens Modify Claim Details for Claim ID "1000958643"
    And User clears existing service lines adds a row with blank Code and amount "60.00" and submits
    Then Modify Claim submission should be blocked with toast containing "valid CPT / service line"

  @CLM-028 @Negative @High
  Scenario: CLM-028 Enter alphabetic or special characters in Code
    Given Billing user logs into Claim Modify post-fix module with configured credentials
    When User opens Modify Claim Details for Claim ID "1000958643"
    And User adds a line item with invalid Code "ABC@#" and amount "60.00" enters File Ref No "1112" and clicks Submit
    Then Invalid service line Code "ABC@#" should be rejected or validated before submission

  @CLM-029 @Negative @High
  Scenario: CLM-029 Attempt to submit a line item with blank amount
    Given Billing user logs into Claim Modify post-fix module with configured credentials
    When User opens Modify Claim Details for Claim ID "1000958643"
    And User adds a line item with Code "5544" and blank amount enters File Ref No "1112" and clicks Submit
    Then Blank line item amount should default safely or trigger validation without crashing

  @CLM-030 @Negative @High
  Scenario: CLM-030 Enter negative amount
    Given Billing user logs into Claim Modify post-fix module with configured credentials
    When User opens Modify Claim Details for Claim ID "1000958643"
    And User adds a line item and enters negative amount "-60.00"
    Then Negative amount should be rejected or clamped to non-negative value

  @CLM-031 @Negative @High
  Scenario: CLM-031 Enter alphabetic characters in amount
    Given Billing user logs into Claim Modify post-fix module with configured credentials
    When User opens Modify Claim Details for Claim ID "1000958643"
    And User adds a line item and enters alphabetic amount "ABC"
    Then Alphabetic amount input should be rejected by numeric amount field

  @CLM-032 @Negative @Medium
  Scenario: CLM-032 Enter amount with invalid decimal precision
    Given Billing user logs into Claim Modify post-fix module with configured credentials
    When User opens Modify Claim Details for Claim ID "1000958643"
    And User adds a line item and enters excessive decimal amount "60.12345"
    Then Amount field should round or enforce two decimal currency precision

  @CLM-033 @Negative @High
  Scenario: CLM-033 Attempt to submit without selecting a required status
    Given Billing user logs into Claim Modify post-fix module with configured credentials
    When User opens Modify Claim Details for Claim ID "1000958643"
    And User adds a line item and checks default status enforcement
    Then Line item status should enforce a valid default status rather than remaining blank

  @CLM-034 @Negative @Medium
  Scenario: CLM-034 Verify unsupported status or action cannot be applied
    Given Billing user logs into Claim Modify post-fix module with configured credentials
    When User opens Modify Claim Details for Claim ID "1000958643"
    And User attempts to select unsupported status "UNSUPPORTED_QA_STATUS_99" on a line item
    Then Unsupported status should not be selectable and valid status should remain intact

  @CLM-035 @Negative @High
  Scenario: CLM-035 Prevent duplicate submission on repeated Submit clicks
    Given Billing user logs into Claim Modify post-fix module with configured credentials
    When User opens Modify Claim Details for Claim ID "1000958643"
    And User populates File Ref No "1112" submits and rapidly double-clicks OK on confirmation dialog
    Then Only a single claim update PUT request should be submitted

  @CLM-036 @Negative @Medium
  Scenario: CLM-036 Close confirmation dialog without unintended resubmission
    Given Billing user logs into Claim Modify post-fix module with configured credentials
    When User opens Modify Claim Details for Claim ID "1000958643"
    And User populates File Ref No "1112" clicks Submit and cancels confirmation dialog
    Then Confirmation dialog should close safely with zero PUT requests fired

  @CLM-037 @Negative @High
  Scenario: CLM-037 Verify server or application error is handled gracefully
    Given Billing user logs into Claim Modify post-fix module with configured credentials
    When User opens Modify Claim Details for Claim ID "1000958643"
    And User populates File Ref No "1112" and simulates a server 500 error during claim update
    Then Server error toast should appear with no false success and entered File Ref No retained

  # ==================== EXPANDED CLAIM SEARCH COVERAGE (CLM-038 to CLM-052) ====================

  @CLM-038 @Positive @High
  Scenario: CLM-038 Search claims using an exact valid Claim ID
    Given Billing user logs into Claim Modify post-fix module with configured credentials
    When User navigates to Claim Search 10 page
    And User searches Claim Search 10 by Claim ID "1000958643"
    Then Claim Search 10 results should display only matching Claim ID "1000958643"

  @CLM-039 @Positive @High
  Scenario: CLM-039 Search claims using a valid patient name or patient identifier
    Given Billing user logs into Claim Modify post-fix module with configured credentials
    When User navigates to Claim Search 10 page
    And User searches Claim Search 10 using first name from an existing search row
    Then Claim Search 10 should display matching claims for that patient

  @CLM-040 @Positive @High
  Scenario: CLM-040 Search claims using a valid Start Date
    Given Billing user logs into Claim Modify post-fix module with configured credentials
    When User navigates to Claim Search 10 page
    And User selects valid Start Date "2025-01-01" and clicks Submit on Claim Search 10
    Then Claim Search 10 should display matching claims for the selected Start Date

  @CLM-041 @Positive @High
  Scenario: CLM-041 Search claims using multiple valid criteria together
    Given Billing user logs into Claim Modify post-fix module with configured credentials
    When User navigates to Claim Search 10 page
    And User searches Claim Search 10 with combined Claim ID "1000958643" and Start Date "2025-01-01"
    Then Claim Search 10 results should display only matching Claim ID "1000958643"

  @CLM-042 @Positive @Medium
  Scenario: CLM-042 Verify a new search replaces the previous search results
    Given Billing user logs into Claim Modify post-fix module with configured credentials
    When User navigates to Claim Search 10 page
    And User searches Claim ID "1000958643" and then clears and submits default search
    Then Latest Claim Search 10 results should replace previous single-claim results

  @CLM-043 @Positive @High
  Scenario: CLM-043 Verify matching Claim ID opens the corresponding claim details
    Given Billing user logs into Claim Modify post-fix module with configured credentials
    When User navigates to Claim Search 10 page
    And User searches Claim Search 10 by Claim ID "1000958643" and clicks the Claim ID link
    Then Modify Claim Details page should open for Claim ID "1000958643"

  @CLM-044 @Negative @High
  Scenario: CLM-044 Search using a non-existing Claim ID
    Given Billing user logs into Claim Modify post-fix module with configured credentials
    When User navigates to Claim Search 10 page
    And User searches Claim Search 10 by synthetic non-existing Claim ID
    Then Claim Search 10 should return zero matching records without crashing

  @CLM-045 @Negative @High
  Scenario: CLM-045 Search using an invalid Claim ID format
    Given Billing user logs into Claim Modify post-fix module with configured credentials
    When User navigates to Claim Search 10 page
    And User searches Claim Search 10 by Claim ID "!@#$%^&*()"
    Then Claim Search 10 should return zero matching records without crashing

  @CLM-046 @Negative @Medium
  Scenario: CLM-046 Submit search with all search criteria blank
    Given Billing user logs into Claim Modify post-fix module with configured credentials
    When User navigates to Claim Search 10 page
    And User leaves Claim ID and name filters blank and clicks Submit
    Then Claim Search 10 should handle default blank criteria safely without error

  @CLM-047 @Negative @Medium
  Scenario: CLM-047 Search using a patient who has no associated claims
    Given Billing user logs into Claim Modify post-fix module with configured credentials
    When User navigates to Claim Search 10 page
    And User searches Claim Search 10 by synthetic patient name with no claims
    Then Claim Search 10 should return zero matching records without crashing

  @CLM-048 @Positive @Medium
  Scenario: CLM-048 Search using a partial patient name
    Given Billing user logs into Claim Modify post-fix module with configured credentials
    When User navigates to Claim Search 10 page
    And User searches Claim Search 10 using partial first name "a"
    Then Claim Search 10 should display matching claims or a clear no-records state without error

  @CLM-049 @Positive @High
  Scenario: CLM-049 Verify Reset clears Claim Search filters and results
    Given Billing user logs into Claim Modify post-fix module with configured credentials
    When User navigates to Claim Search 10 page
    And User enters Claim ID "1000958643" submits and clicks Clear on Claim Search 10
    Then Claim Search 10 filters should reset to default values cleanly

  @CLM-050 @Negative @High
  Scenario: CLM-050 Verify search handles server or network failure
    Given Billing user logs into Claim Modify post-fix module with configured credentials
    When User navigates to Claim Search 10 page
    And User simulates a server failure during Claim Search 10 Submit
    Then Claim Search 10 should display an error toast and show zero stale records

  @CLM-051 @Negative @Medium
  Scenario: CLM-051 Verify repeated Search or Submit clicks do not create duplicate or inconsistent results
    Given Billing user logs into Claim Modify post-fix module with configured credentials
    When User navigates to Claim Search 10 page
    And User enters Claim ID "1000958643" and rapidly double-clicks Submit on Claim Search 10
    Then Repeated Claim Search Submit should prevent duplicate requests or keep results consistent

  @CLM-052 @Negative @Medium
  Scenario: CLM-052 Search using a future Start Date
    Given Billing user logs into Claim Modify post-fix module with configured credentials
    When User navigates to Claim Search 10 page
    And User selects future Start Date "2028-01-15" and clicks Submit on Claim Search 10
    Then Future Start Date search on Claim Search 10 should return zero records or show validation
