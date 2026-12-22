@SearchModifyCopay
Feature: Search Patient Pay Co-Pay and Modify Copay
  As an authorized healthcare office manager
  I want to search Patient Pay / Co-Pay records and modify Copay details accurately
  So that paid amounts, payment dates, payment modes, and remarks remain valid and secure

  Background:
    Given user launches the application
    And user logs in with valid credentials

  # ============================================================
  # PART 1: SEARCH PATIENT PAY / CO-PAY (MCP001 - MCP012)
  # ============================================================

  @MCP001 @Positive @Smoke @High
  Scenario: MCP001 - Open Search Patient Pay Co-Pay and verify default filters and 8 table columns
    Given user navigates to Search Patient Pay Co-Pay page
    When user enters Search Copay From Date "${modifyCopay.searchFromDate}" and To Date "${modifyCopay.searchToDate}"
    And user clicks Search Copay Submit button
    Then Search Patient Pay Co-Pay page should display all filter controls and 8 table columns

  @MCP002 @Positive @Smoke @High
  Scenario: MCP002 - Search by exact valid Patient Pay Copay Id 10200397
    Given user navigates to Search Patient Pay Co-Pay page
    When user enters Search Copay From Date "${modifyCopay.searchFromDate}" and To Date "${modifyCopay.searchToDate}"
    And user enters Search Copay Id "${modifyCopay.copayId}"
    And user clicks Search Copay Submit button
    Then Search Copay results should display Copay Id "${modifyCopay.copayId}" for "${modifyCopay.firstName}"

  @MCP003 @Positive @High
  Scenario: MCP003 - Search by First Name, Last Name, and Date Range
    Given user navigates to Search Patient Pay Co-Pay page
    When user enters Search Copay First Name "${modifyCopay.firstName}" and Last Name "${modifyCopay.lastName}"
    And user enters Search Copay From Date "${modifyCopay.searchFromDate}" and To Date "${modifyCopay.searchToDate}"
    And user clicks Search Copay Submit button
    Then Search Copay results should display Copay Id "${modifyCopay.copayId}" for "${modifyCopay.firstName}"

  @MCP004 @Positive @Medium
  Scenario: MCP004 - Filter Search Copay table live and sort columns
    Given user navigates to Search Patient Pay Co-Pay page
    When user enters Search Copay From Date "${modifyCopay.searchFromDate}" and To Date "${modifyCopay.searchToDate}"
    And user clicks Search Copay Submit button
    And user filters Search Copay table with "${modifyCopay.copayId}" and sorts by "PAID AMOUNT"
    Then Search Copay results table should remain functional after sorting

  @MCP005 @Positive @High
  Scenario: MCP005 - Clear button resets Search Patient Pay Co-Pay filter criteria
    Given user navigates to Search Patient Pay Co-Pay page
    When user enters Search Copay Id "${modifyCopay.copayId}"
    And user enters Search Copay First Name "${modifyCopay.firstName}" and Last Name "${modifyCopay.lastName}"
    And user clicks Search Copay Clear button
    Then Search Copay text filters should be cleared cleanly

  @MCP006 @Positive @Smoke @High
  Scenario: MCP006 - Click Patient Pay Copay Id 10200397 link to open Modify Copay
    Given user navigates to Search Patient Pay Co-Pay page
    When user enters Search Copay From Date "${modifyCopay.searchFromDate}" and To Date "${modifyCopay.searchToDate}"
    And user enters Search Copay Id "${modifyCopay.copayId}"
    And user clicks Search Copay Submit button
    And user clicks Search Copay Id link "${modifyCopay.copayId}"
    Then Modify Copay page should display pre-populated details for "${modifyCopay.copayId}"

  @MCP007 @Negative @High
  Scenario: MCP007 - Search with non-existent Patient Pay Copay Id shows zero rows
    Given user navigates to Search Patient Pay Co-Pay page
    When user enters Search Copay From Date "${modifyCopay.searchFromDate}" and To Date "${modifyCopay.searchToDate}"
    And user enters Search Copay Id "${modifyCopay.invalidCopayId}"
    And user clicks Search Copay Submit button
    Then Search Copay should display zero matching records without error

  @MCP008 @Negative @High
  Scenario: MCP008 - Search with alphabets and special characters in Patient Pay Copay Id
    Given user navigates to Search Patient Pay Co-Pay page
    When user enters Search Copay From Date "${modifyCopay.searchFromDate}" and To Date "${modifyCopay.searchToDate}"
    And user enters Search Copay Id "ABC@@@###"
    And user clicks Search Copay Submit button
    Then Search Copay should display zero matching records without error

  @MCP009 @Negative @High
  Scenario: MCP009 - Search with From Date greater than To Date
    Given user navigates to Search Patient Pay Co-Pay page
    When user enters Search Copay From Date "${modifyCopay.searchToDate}" and To Date "${modifyCopay.searchFromDate}"
    And user clicks Search Copay Submit button
    Then Search Copay should reject inverted date range or return zero records

  @MCP010 @Boundary @Medium
  Scenario: MCP010 - BVA - Same-day search where From Date equals To Date
    Given user navigates to Search Patient Pay Co-Pay page
    When user enters Search Copay From Date "${modifyCopay.sameDayDate}" and To Date "${modifyCopay.sameDayDate}"
    And user clicks Search Copay Submit button
    Then Search Copay results should display Copay Id "${modifyCopay.copayId}" for "${modifyCopay.firstName}"

  @MCP011 @Edge @High
  Scenario: MCP011 - Edge - Rapid Submit clicks and XSS SQLi payloads in Search Copay filters
    Given user navigates to Search Patient Pay Co-Pay page
    When user enters Search Copay From Date "${modifyCopay.searchFromDate}" and To Date "${modifyCopay.searchToDate}"
    And user clicks Search Copay Submit button rapidly 3 times
    And user enters Search Copay First Name "<script>alert(1)</script>" and Last Name "' OR '1'='1"
    And user clicks Search Copay Submit button
    Then Search Copay should handle unsafe input and rapid clicks cleanly

  @MCP012 @Edge @High
  Scenario: MCP012 - Security - Direct URL access to Search Copay after session logout
    Given user navigates to Search Patient Pay Co-Pay page
    When user clears session and navigates directly to Search Copay URL
    Then Modify Copay unauthorized access should redirect to Login page

  # ============================================================
  # PART 2: MODIFY COPAY #10200397 - WASIM AHMED SHAIKH (MCP013 - MCP032)
  # ============================================================

  @MCP013 @Positive @Smoke @High
  Scenario: MCP013 - Verify Modify Copay 10200397 loads all pre-populated details
    Given user opens Modify Copay for ID "${modifyCopay.copayId}"
    Then Modify Copay page should display pre-populated details for "${modifyCopay.copayId}"

  @MCP014 @Positive @High
  Scenario: MCP014 - Verify read-only fields and Cash-disabled Check and Credit Card fields
    Given user opens Modify Copay for ID "${modifyCopay.copayId}"
    Then Modify Copay read-only fields and Cash-disabled Check and Card fields should be locked

  @MCP015 @Positive @High
  Scenario: MCP015 - Update Amount Paid 50.00 to 75.00, save, verify persistence, and restore
    Given user opens Modify Copay for ID "${modifyCopay.copayId}"
    When user updates Modify Copay Amount Paid to "${modifyCopay.altAmountPaid}" and submits
    Then Modify Copay should persist Amount Paid "${modifyCopay.altAmountPaid}" on reload then restore baseline

  @MCP016 @Positive @High
  Scenario: MCP016 - Update Location and File Ref No, save, verify persistence, and restore
    Given user opens Modify Copay for ID "${modifyCopay.copayId}"
    When user updates Modify Copay Location to "${modifyCopay.altLocation}" and File Ref No to "${modifyCopay.fileRef}" and submits
    Then Modify Copay should persist Location "${modifyCopay.altLocation}" and File Ref No "${modifyCopay.fileRef}" then restore baseline

  @MCP017 @Positive @High
  Scenario: MCP017 - Update Service Date, Deposit Date, and Date of Payment, save, and restore
    Given user opens Modify Copay for ID "${modifyCopay.copayId}"
    When user updates Modify Copay Service Date, Deposit Date, and Date of Payment to "${modifyCopay.altDate}" and submits
    Then Modify Copay should persist updated dates "${modifyCopay.altDate}" on reload then restore baseline

  @MCP018 @Positive @Medium
  Scenario: MCP018 - Switch Payment Type radio to Other Payment, save, verify, and restore
    Given user opens Modify Copay for ID "${modifyCopay.copayId}"
    When user switches Modify Copay Payment Type to "O" and submits
    Then Modify Copay should persist Payment Type "O" on reload then restore baseline

  @MCP019 @Positive @High
  Scenario: MCP019 - Switch Mode of Payment to Check, enter Check details, save, and restore Cash
    Given user opens Modify Copay for ID "${modifyCopay.copayId}"
    When user switches Mode of Payment to Check, verifies fields enable, fills valid Check details, and submits
    Then Modify Copay should persist Check payment mode and details then restore baseline

  @MCP020 @Positive @High
  Scenario: MCP020 - Switch Mode of Payment to Credit Card, enter Card details, save, and restore Cash
    Given user opens Modify Copay for ID "${modifyCopay.copayId}"
    When user switches Mode of Payment to Credit Card, verifies fields enable, fills valid Card details, and submits
    Then Modify Copay should persist Credit Card payment mode and details then restore baseline

  @MCP021 @Positive @High
  Scenario: MCP021 - Verify Attachment and comments controls and save Remarks
    Given user opens Modify Copay for ID "${modifyCopay.copayId}"
    When user verifies Attachment and comments controls and saves Remarks "Verified copay receipt #CP-2026"
    Then Modify Copay should persist Remarks "Verified copay receipt #CP-2026" on reload then restore baseline

  @MCP022 @Positive @High
  Scenario: MCP022 - Verify Clear, Cancel, and Go Back buttons discard unsaved edits
    Given user opens Modify Copay for ID "${modifyCopay.copayId}"
    When user tests Clear, Cancel, and Go Back buttons after unsaved Modify Copay edits
    Then reopening Modify Copay "${modifyCopay.copayId}" should retain original Amount Paid 50.00

  @MCP023 @Negative @High
  Scenario: MCP023 - Submit with negative Amount Paid should be blocked
    Given user opens Modify Copay for ID "${modifyCopay.copayId}"
    When user enters invalid Amount Paid "-25.00" and clicks Modify Copay Submit
    Then Modify Copay should block invalid Amount Paid without corrupting saved record

  @MCP024 @Negative @High
  Scenario: MCP024 - Submit with blank mandatory Service Date should be blocked
    Given user opens Modify Copay for ID "${modifyCopay.copayId}"
    When user clears mandatory Service Date on Modify Copay and clicks Submit
    Then Modify Copay should block missing mandatory date with validation feedback

  @MCP025 @Negative @High
  Scenario: MCP025 - Submit with far future Service Date 12/31/2035 should be rejected
    Given user opens Modify Copay for ID "${modifyCopay.copayId}"
    When user enters future Service Date "12/31/2035" on Modify Copay and clicks Submit
    Then Modify Copay should reject far future Service Date cleanly

  @MCP026 @Negative @High
  Scenario: MCP026 - Submit Check mode with empty Check No and Bank Issued should be blocked
    Given user opens Modify Copay for ID "${modifyCopay.copayId}"
    When user selects Check mode with empty Check fields and clicks Submit
    Then Modify Copay should block incomplete conditional payment mode details

  @MCP027 @Negative @High
  Scenario: MCP027 - Submit Credit Card mode with empty Card Number should be blocked
    Given user opens Modify Copay for ID "${modifyCopay.copayId}"
    When user selects Credit Card mode with empty Card fields and clicks Submit
    Then Modify Copay should block incomplete conditional payment mode details

  @MCP028 @Negative @High
  Scenario: MCP028 - Non-numeric Amount Paid should be rejected without NaN or crash
    Given user opens Modify Copay for ID "${modifyCopay.copayId}"
    When user enters non-numeric "abc@#$" into Amount Paid on Modify Copay
    Then Modify Copay should reject non-numeric Amount Paid without NaN or crash

  @MCP029 @Negative @High
  Scenario: MCP029 - Security - Invalid Copay ID URL and logged-out direct access to Modify Copay
    Given user opens Modify Copay for ID "${modifyCopay.copayId}"
    When user accesses Modify Copay with invalid ID "${modifyCopay.invalidCopayId}" and then accesses "${modifyCopay.copayId}" after logout
    Then Modify Copay unauthorized access should redirect to Login page

  @MCP030 @Boundary @High
  Scenario: MCP030 - BVA - Amount Paid boundary values 0.01, 50.555, 00050.00, and -0.01
    Given user opens Modify Copay for ID "${modifyCopay.copayId}"
    When user tests boundary Amount Paid values 0.01, 50.555, 00050.00, and -0.01
    Then Modify Copay should block invalid Amount Paid without corrupting saved record

  @MCP031 @Boundary @Medium
  Scenario: MCP031 - BVA - File Ref No and Remarks boundary lengths and Arabic Unicode text
    Given user opens Modify Copay for ID "${modifyCopay.copayId}"
    When user tests File Ref No and Remarks boundary lengths and Arabic Unicode text
    Then boundary text inputs should be handled safely then restore baseline

  @MCP032 @Edge @High
  Scenario: MCP032 - Edge and Security - XSS SQLi in Remarks, refresh discard, and rapid Submit clicks
    Given user opens Modify Copay for ID "${modifyCopay.copayId}"
    When user tests XSS SQLi in Remarks, refreshes to discard unsaved edits, and rapidly clicks Submit 3 times
    Then Modify Copay should stay idempotent with no errors then restore baseline
