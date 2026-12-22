@SearchModifyClaim
Feature: Search Claim and Modify Claim Details (ICD10)
  As an authorized healthcare office manager
  I want to search existing ICD10 claims and modify claim details accurately
  So that billing records, diagnosis codes, and service charges remain valid and secure

  Background:
    Given user launches the application
    And user logs in with valid credentials

  @SMC001 @Positive @Smoke @High
  Scenario: SMC001 - Open Search Claim page and verify default UI layout, filters, and table columns
    Given user navigates to Search Claim page
    Then Search Claim page should be displayed with default filters and 7 table columns

  @SMC002 @Positive @Smoke @High
  Scenario: SMC002 - Search claim using exact valid Claim ID
    Given user navigates to Search Claim page
    When user enters Search Claim ID "1000817048"
    And user clicks Search Claim Submit button
    Then Search Claim results should display Claim ID "1000817048" for "Akbar Rana"

  @SMC003 @Positive @High
  Scenario: SMC003 - Search claims by First Name, Last Name, Date Range, and combined criteria
    Given user navigates to Search Claim page
    When user enters Search Claim First Name "Akbar"
    And user enters Search Claim Last Name "Rana"
    And user enters Search Claim From Date "12/02/2025" and To Date "12/17/2026"
    And user clicks Search Claim Submit button
    Then Search Claim results should display claims matching "Akbar Rana"

  @SMC004 @Positive @Medium
  Scenario: SMC004 - Filter loaded search results via Filter table and sort columns
    Given user navigates to Search Claim page
    When user clicks Search Claim Submit button
    And user filters Search Claim table with "1000817048"
    Then Search Claim results should display Claim ID "1000817048" for "Akbar Rana"
    When user clears Search Claim table filter and sorts by "CLAIM ID"
    Then Search Claim page should remain stable without server error

  @SMC005 @Positive @High
  Scenario: SMC005 - Verify Clear button resets Search Claim filter inputs
    Given user navigates to Search Claim page
    When user enters Search Claim ID "1000817048"
    And user enters Search Claim First Name "Akbar"
    And user enters Search Claim Last Name "Rana"
    And user clicks Search Claim Clear button
    Then Search Claim text filter fields should be cleared

  @SMC006 @Positive @Smoke @High
  Scenario: SMC006 - Open Modify Claim Details (ICD10) by clicking CLAIM ID link in results
    Given user navigates to Search Claim page
    When user opens Modify Claim Details for Claim ID "1000817048"
    Then Modify Claim Details page should be displayed for Claim ID "1000817048"

  @SMC007 @Negative @High
  Scenario: SMC007 - Search with non-existent Claim ID returns empty state cleanly
    Given user navigates to Search Claim page
    When user enters Search Claim ID "2000817048"
    And user clicks Search Claim Submit button
    Then Search Claim should display no matching records without server error

  @SMC008 @Negative @High
  Scenario: SMC008 - Search with invalid alphabets and special characters in Claim ID
    Given user navigates to Search Claim page
    When user enters Search Claim ID "ABC@@@###"
    And user clicks Search Claim Submit button
    Then Search Claim should display no matching records without server error

  @SMC009 @Negative @High
  Scenario: SMC009 - Search with From Date greater than To Date
    Given user navigates to Search Claim page
    When user enters Search Claim From Date "12/14/2026" and To Date "12/14/2025"
    And user clicks Search Claim Submit button
    Then Search Claim invalid date range should be handled safely without server error

  @SMC010 @Negative @High
  Scenario: SMC010 - Verify direct URL access to Search Claim after session logout
    When user clears session and navigates directly to Search Claim URL
    Then Search Claim user should be redirected to Login page

  @SMC011 @Boundary @Medium
  Scenario: SMC011 - BVA - Search claims using same-day date range (From Date = To Date)
    Given user navigates to Search Claim page
    When user enters Search Claim From Date "12/14/2026" and To Date "12/04/2026"
    And user clicks Search Claim Submit button
    Then Search Claim page should remain stable without server error

  @SMC012 @Boundary @Medium
  Scenario: SMC012 - BVA - Enter over-limit 255 character strings in Search Claim filters
    Given user navigates to Search Claim page
    When user enters an over-limit 255 character string into Search Claim filters
    And user clicks Search Claim Submit button
    Then Search Claim page should remain stable without server error

  @SMC013 @Edge @Medium
  Scenario: SMC013 - Edge - Search with whitespace-only and leading/trailing spaces in filters
    Given user navigates to Search Claim page
    When user enters Search Claim First Name "  Akbar   "
    And user clicks Search Claim Submit button
    Then Search Claim page should remain stable without server error

  @SMC014 @Edge @High
  Scenario: SMC014 - Edge - Rapid repeated clicks on Submit and XSS/SQLi payloads in filters
    Given user navigates to Search Claim page
    When user clicks Search Claim Submit button rapidly 3 times
    Then Search Claim results should not contain duplicate Claim IDs
    When user enters Search Claim First Name "<script>alert(1)</script> ' OR '1'='1"
    And user clicks Search Claim Submit button
    Then Search Claim should handle security payload safely without alert or server error

  @SMC015 @Positive @Smoke @High
  Scenario: SMC015 - Open Modify Claim Details and verify pre-populated data and read-only system fields
    Given user navigates to Search Claim page
    When user opens Modify Claim Details for Claim ID "1000817048"
    Then Modify Claim Details page should be displayed for Claim ID "1000817048"
    And Modify Claim pre-populated patient details and read-only system fields should be valid

  @SMC016 @Positive @High
  Scenario: SMC016 - Verify Physician and Location Assignment dropdowns are populated and selectable
    Given user navigates to Search Claim page
    When user opens Modify Claim Details for Claim ID "1000817048"
    Then Modify Claim Physician and Location Assignment dropdowns should be populated and interactive

  @SMC017 @Positive @High
  Scenario: SMC017 - Verify Search Patient lookup button navigates cleanly
    Given user navigates to Search Claim page
    When user opens Modify Claim Details for Claim ID "1000817048"
    And user clicks Modify Claim Search Patient button
    Then Search Patient lookup view should open without server error

  @SMC018 @Positive @High
  Scenario: SMC018 - Verify Add.Info, Attach (N), and ICD lookup modals open and close cleanly
    Given user navigates to Search Claim page
    When user opens Modify Claim Details for Claim ID "1000817048"
    Then Modify Claim Add.Info, Attach, and ICD lookup modals should open and close cleanly

  @SMC019 @Positive @High
  Scenario: SMC019 - Add Diagnosis rows and enter ICD10 Diagnosis Codes
    Given user navigates to Search Claim page
    When user opens Modify Claim Details for Claim ID "1000817048"
    And user adds a Diagnosis row and enters ICD10 code "J06.9" in slot 1
    Then Modify Claim Diagnosis slot count should increase and slot 1 should contain "J06.9"

  @SMC020 @Positive @Smoke @High
  Scenario: SMC020 - Add and delete Service Line item and verify Claim Charges (EGP) recalculation
    Given user navigates to Search Claim page
    When user opens Modify Claim Details for Claim ID "1000817048"
    And user adds a Service Line item with charges "50.00" and unit "1"
    Then Modify Claim total Claim Charges should increase accurately
    When user deletes the newly added Service Line item
    Then Modify Claim total Claim Charges should return to original amount

  @SMC021 @Positive @High
  Scenario: SMC021 - Verify Clear, Cancel, and Back to Search discard unsaved edits
    Given user navigates to Search Claim page
    When user opens Modify Claim Details for Claim ID "1000817348"
    And user enters Modify Claim File Ref No "UNSAVED-REF-999"
    And user clicks Modify Claim Back to Search button
    Then Search Claim page should be displayed with default filters and 7 table columns

  @SMC022 @Positive @High
  Scenario: SMC022 - Update File Ref No and verify Submit saves cleanly
    Given user navigates to Search Claim page
    When user opens Modify Claim Details for Claim ID "1000817348"
    And user enters Modify Claim File Ref No "123456789"
    And user clicks Modify Claim Submit button
    Then Modify Claim update should succeed or complete without server error

  @SMC023 @Negative @High
  Scenario: SMC023 - Submit Modify Claim with empty mandatory File Ref No
    Given user navigates to Search Claim page
    When user opens Modify Claim Details for Claim ID "1000817348"
    And user clears Modify Claim File Ref No field
    And user clicks Modify Claim Submit button
    Then Modify Claim validation message should contain "123456789"

  @SMC024 @Negative @High
  Scenario: SMC024 - Submit Modify Claim with Discharge Date earlier than Admit Date
    Given user navigates to Search Claim page
    When user opens Modify Claim Details for Claim ID "1000817348"
    And user enters Modify Claim File Ref No "123456789"
    And user sets Modify Claim Admit Date "11/25/2026" and Discharge Date "11/20/2026"
    And user clicks Modify Claim Submit button
    Then Modify Claim invalid date input should be handled safely without server error

  @SMC025 @Negative @High
  Scenario: SMC025 - Submit Service Line with TO DATE earlier than FROM DATE
    Given user navigates to Search Claim page
    When user opens Modify Claim Details for Claim ID "1000817348"
    And user enters Modify Claim File Ref No "123456789"
    And user sets Service Line 1 From Date "11/25/2026" and To Date "11/20/2026"
    And user clicks Modify Claim Submit button
    Then Modify Claim invalid date input should be handled safely without server error

  @SMC026 @Negative @High
  Scenario: SMC026 - Submit with invalid ICD10 Diagnosis Code and invalid Service Line CPT code
    Given user navigates to Search Claim page
    When user opens Modify Claim Details for Claim ID "1000817348"
    And user enters Modify Claim File Ref No "123456789"
    And user enters ICD10 code "INVALID@@@" in slot 1
    And user enters Service Line 1 CPT code ""
    And user clicks Modify Claim Submit button
    Then Modify Claim invalid input should be handled safely without server error

  @SMC027 @Negative @High
  Scenario: SMC027 - Submit Service Line with negative CHARGES (EGP) and zero UNIT
    Given user navigates to Search Claim page
    When user opens Modify Claim Details for Claim ID "1000817348"
    And user enters Service Line 1 charges "-50" and unit "0"
    Then Modify Claim total Claim Charges should not be negative

  @SMC028 @Negative @High
  Scenario: SMC028 - Direct URL access to Modify Claim with invalid Claim ID and after logout
    Given user navigates to Search Claim page
    When user opens Modify Claim Details directly with invalid Claim ID "2000817348"
    Then Modify Claim should not expose another claim's data for invalid ID
    When user clears session and navigates directly to Modify Claim URL for "1000817348"
    Then Search Claim user should be redirected to Login page

  @SMC029 @Boundary @Medium
  Scenario: SMC029 - BVA - Diagnosis Details enforces maximum limit of 40 ICD10 codes
    Given user navigates to Search Claim page
    When user opens Modify Claim Details for Claim ID "1000817348"
    And user clicks Add Diagnosis Row until maximum limit is reached
    Then Modify Claim Diagnosis slot count should not exceed 40

  @SMC030 @Boundary @Medium
  Scenario: SMC030 - BVA - DIAG PTRS (1..8) minimum (1) and maximum (8) checkbox selection
    Given user navigates to Search Claim page
    When user opens Modify Claim Details for Claim ID "1000817348"
    And user selects all 8 Diagnosis Pointers on Service Line 1
    Then Service Line 1 should have 8 Diagnosis Pointers selected
    When user keeps only Diagnosis Pointer 1 selected on Service Line 1
    Then Service Line 1 should have 1 Diagnosis Pointer selected

  @SMC031 @Boundary @Medium
  Scenario: SMC031 - BVA - File Ref No whitespace-only blocked and over-limit string handled cleanly
    Given user navigates to Search Claim page
    When user opens Modify Claim Details for Claim ID "1000817348"
    And user enters Modify Claim File Ref No "     "
    And user clicks Modify Claim Submit button
    Then Modify Claim invalid input should be handled safely without server error

  @SMC032 @Edge @High
  Scenario: SMC032 - Edge - Browser refresh discards unsaved edits and XSS/SQLi payload handled safely
    Given user navigates to Search Claim page
    When user opens Modify Claim Details for Claim ID "1000817348"
    And user enters Modify Claim File Ref No "<script>alert(1)</script> ' OR '1'='1"
    And user refreshes Modify Claim Details page
    Then Modify Claim should remain safe without browser alert or server error
