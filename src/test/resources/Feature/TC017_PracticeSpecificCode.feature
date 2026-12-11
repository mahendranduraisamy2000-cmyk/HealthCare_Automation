@PracticeSpecificCode
Feature: Search/Modify - Billing Details - Practice Specific Code (TC01 to TC65)
  As an authorized Office Manager
  I want to search, create, modify, validate, and verify Practice Specific Billing Codes
  So that practice procedural codes, EGP pricing, approval types, and effective dates remain accurate

  # ==================== 1. Navigation, Defaults & Dynamic UI (TC01 - TC06, TC30) ====================

  @Positive @High @PSC_TC01 @PSC_TC02 @PSC_TC06
  Scenario: TC01_TC02_TC06 - Navigate via Search/Modify -> Billing Details -> Practice Specific Code and verify defaults & table headers
    Given Office Manager logs into EgyptHealthBook for Practice Specific Code
    When User navigates to Practice Specific Code via Search Modify Billing Details menu
    Then Practice Specific Code Search page should load with heading "Search Code"
    And Practice Specific Code default filter states and table headers should be displayed

  @Positive @High @PSC_TC03 @PSC_TC30
  Scenario: TC03_TC30 - Verify Category dropdown appears dynamically on Code Type selection and resets on change or clear
    Given Office Manager is on Practice Specific Code Search page
    Then Practice Specific Code Category dropdown should be hidden before Code Type selection
    When User selects Practice Specific Code Type "CPT" on Search Code page
    Then Practice Specific Code Category dropdown should appear defaulting to "All"
    When User switches Practice Specific Code Type to "DRG" and then clears Code Type
    Then Practice Specific Code Category dropdown should update cleanly without stale CPT state

  @Positive @High @PSC_TC04 @PSC_TC05
  Scenario: TC04_TC05 - Verify Go Back, Cancel, and Create CPT Code navigation buttons
    Given Office Manager is on Practice Specific Code Search page
    When User clicks Create CPT Code button on Search Code page
    Then Practice Specific Code form page should load in Create mode with editable code field
    When User clicks Go Back on Practice Specific Code form page
    Then Practice Specific Code Search page should load with heading "Search Code"
    When User clicks Go Back on Practice Specific Code Search page
    Then User should navigate away from Practice Specific Code Search page

  # ==================== 2. Search Code - Positive Single & Multi-Field Combinations (TC07 - TC20, TC25, TC28) ====================

  @Positive @High @PSC_TC07 @PSC_TC08 @PSC_TC20
  Scenario: TC07_TC08_TC20 - Search using mandatory Code Type, Category filter, and verify pagination controls
    Given Office Manager is on Practice Specific Code Search page
    When User selects Practice Specific Code Type "CPT" on Search Code page
    And User clicks Search on Practice Specific Code Search page
    Then Practice Specific Code Search results should display matching "CPT" records
    And Practice Specific Code pagination should switch pages cleanly if multiple pages exist
    When User selects Practice Specific Code Category "All" and clicks Search
    Then Practice Specific Code Search results should display matching "CPT" records

  @Positive @High @PSC_TC09 @PSC_TC10 @PSC_TC28
  Scenario: TC09_TC10_TC28 - Search by exact Code, partial Code, and case-insensitive Description
    Given Office Manager is on Practice Specific Code Search page
    When User selects Practice Specific Code Type "CPT" on Search Code page
    And User enters Practice Specific Code "3412" and clicks Search
    Then Practice Specific Code Search results should contain code "3412" with description "To Test Bone Marrow"
    When User enters Practice Specific Code "34" and clicks Search
    Then Practice Specific Code Search results should contain code "3412"
    When User clears Practice Specific Code Search filters
    And User selects Practice Specific Code Type "CPT" on Search Code page
    And User enters Practice Specific Description "to test bone marrow" and clicks Search
    Then Practice Specific Code Search results should contain code "3412"

  @Positive @Boundary @High @PSC_TC11 @PSC_TC25
  Scenario: TC11_TC25 - Search by Price Greater than or equal boundary values
    Given Office Manager is on Practice Specific Code Search page
    When User selects Practice Specific Code Type "CPT" on Search Code page
    And User enters Practice Specific Code "3412" and Price Greater than or equal "100.00" and clicks Search
    Then Practice Specific Code Search results should contain code "3412"
    When User enters Practice Specific Price Greater than or equal "165.00" and clicks Search
    Then Practice Specific Code Search results should contain code "3412"
    When User enters Practice Specific Price Greater than or equal "165.01" and clicks Search
    Then Practice Specific Code Search results should not contain code "3412"
    When User verifies Price Greater than or equal boundary values "0,0.00,0.01,99999999.99,165.999" safely
    Then Practice Specific Code Search page should remain stable without server errors

  @Positive @High @PSC_TC12 @PSC_TC13 @PSC_TC14 @PSC_TC15
  Scenario: TC12_TC13_TC14_TC15 - Search by Approval Type, Description, Year Range, and Order By sorting
    Given Office Manager is on Practice Specific Code Search page
    When User selects Practice Specific Code Type "CPT" on Search Code page
    And User selects Practice Specific Approval Type "PRE_APPROVED" and clicks Search
    Then Every Practice Specific Code result row should have Approval Type "PRE_APPROVED"
    When User enters Practice Specific Description "Bone Marrow" and clicks Search
    Then Practice Specific Code Search results should contain code "3412"
    When User selects Practice Specific Year Range "Previous Year" and clicks Search
    Then Practice Specific Code Search page should remain stable without server errors
    When User selects Practice Specific Year Range "Current Year" and tests Order By options
    Then Practice Specific Code Search page should remain stable without server errors

  @Positive @High @PSC_TC16 @PSC_TC17 @PSC_TC18 @PSC_TC19
  Scenario: TC16_TC17_TC18_TC19 - Multi-field combined search criteria and Clear reset
    Given Office Manager is on Practice Specific Code Search page
    When User searches Practice Specific Code with combined criteria:
      | codeType     | CPT          |
      | category     | All          |
      | code         | 3412         |
      | priceGte     | 100          |
      | approvalType | PRE_APPROVED |
      | description  | Bone Marrow  |
      | yearRange    | Current Year |
      | orderBy      | Code         |
    Then Practice Specific Code Search results should contain code "3412"
    When User clicks Clear on Practice Specific Code Search page
    Then Practice Specific Code Search filters should reset to defaults

  # ==================== 3. Search Code - Negative, Edge & Security (TC21 - TC24, TC26, TC27, TC29) ====================

  @Negative @High @PSC_TC21
  Scenario: TC21 - Search without selecting mandatory Code Type displays validation error
    Given Office Manager is on Practice Specific Code Search page
    When User enters Practice Specific Code "3412" and clicks Search
    Then Practice Specific Code Search should display validation error containing "Code Type"

  @Negative @Edge @Medium @PSC_TC22 @PSC_TC23 @PSC_TC26 @PSC_TC29
  Scenario: TC22_TC23_TC26_TC29 - Non-existent code, conflicting multi-field criteria, whitespace, and rapid Search clicks
    Given Office Manager is on Practice Specific Code Search page
    When User selects Practice Specific Code Type "CPT" on Search Code page
    And User enters Practice Specific Code "ZZ99999" and clicks Search
    Then Practice Specific Code Search should display No data
    When User enters Practice Specific Code "3412" and Description "NonExistentDescXYZ" and clicks Search
    Then Practice Specific Code Search should display No data
    When User clears Practice Specific Code Search filters
    And User selects Practice Specific Code Type "CPT" on Search Code page
    And User enters Practice Specific Code "   " and Description "   " and clicks Search
    Then Practice Specific Code Search page should remain stable without server errors
    When User enters Practice Specific Code "3412" and clicks Search rapidly 3 times
    Then Practice Specific Code Search should display code "3412" once without stuck loading state

  @Negative @Security @High @PSC_TC24 @PSC_TC27
  Scenario Outline: TC24_TC27 - Invalid Price input, XSS, and SQL injection payloads on Search Code are handled safely
    Given Office Manager is on Practice Specific Code Search page
    When User selects Practice Specific Code Type "CPT" on Search Code page
    And User enters Practice Specific Search negative input "<field>" with value "<payload>" and clicks Search
    Then Practice Specific Code Search page should remain stable without server errors

    Examples:
      | field       | payload                   |
      | priceGte    | -50                       |
      | priceGte    | abc                       |
      | priceGte    | @#$%                      |
      | code        | ' OR 1=1 --               |
      | description | <script>alert(1)</script> |

  # ==================== 4. Positive E2E Interlink Flow: Create -> Search -> Modify -> Persist (TC32 - TC36, TC50 - TC54, TC59) ====================

  @Positive @Critical @PSC_TC32 @PSC_TC50 @PSC_TC51
  Scenario: TC32_TC50_TC51 - Create Practice Specific Code with mandatory fields, search, open Modify link, and verify read-only code
    Given Office Manager is on Practice Specific Code Search page
    When User clicks Create CPT Code button on Search Code page
    And User creates a synthetic Practice Specific Code with mandatory fields:
      | codeType      | CPT        |
      | description   | AutoMand   |
      | effectiveFrom | 12/01/2026 |
      | effectiveTo   | 12/31/2026 |
    Then Practice Specific Code submission should succeed cleanly
    When User searches for the newly created Practice Specific Code on Search Code page
    Then Practice Specific Code Search results should contain the newly created code with matching description
    When User opens the newly created Practice Specific Code via the clickable Code link
    Then Practice Specific Code form page should load in Modify mode with New Practice Specific Code disabled
    And Modify CPT Code fields should match the created Practice Specific Code values

  @Positive @Critical @PSC_TC33 @PSC_TC34 @PSC_TC35 @PSC_TC36
  Scenario: TC33_TC34_TC35_TC36 - Create full-field Practice Specific Code via DataTable, verify Fee Schedule, Approval Type, and Pricing persistence
    Given Office Manager is on Practice Specific Code Search page
    When User clicks Create CPT Code button on Search Code page
    And User creates a synthetic Practice Specific Code with full details:
      | codeType              | CPT          |
      | feeSchedule           | Yes          |
      | modifier              | 26           |
      | defaultInsurancePrice | 200          |
      | percentage            | 25           |
      | adjustedFinalPrice    | 150          |
      | approvalType          | PRE_APPROVED |
      | description           | AutoFullCode |
      | effectiveFrom         | 12/01/2026   |
      | effectiveTo           | 06/30/2027   |
      | remarks               | AutoRemarks  |
    Then Practice Specific Code submission should succeed cleanly
    When User searches for the newly created Practice Specific Code on Search Code page
    Then Practice Specific Code Search results should display insurance price "200.00" and approval type "PRE_APPROVED"
    When User opens the newly created Practice Specific Code via the clickable Code link
    Then Modify CPT Code fields should retain feeSchedule "Yes", modifier "26", and approvalType "PRE_APPROVED"

  @Positive @Critical @PSC_TC52 @PSC_TC53 @PSC_TC54 @PSC_TC59
  Scenario: TC52_TC53_TC54_TC59 - Modify existing automation-created code, verify persistence, and verify Cancel discards unsaved edits
    Given Office Manager has created a synthetic Practice Specific Code for modification
    When User opens the newly created Practice Specific Code via the clickable Code link
    And User updates Modify CPT Code details:
      | feeSchedule           | No                 |
      | modifier              | 59                 |
      | defaultInsurancePrice | 320                |
      | percentage            | 15                 |
      | adjustedFinalPrice    | 272                |
      | approvalType          | NEED_APPROVAL      |
      | description           | UpdatedAutoDesc    |
      | effectiveFrom         | 12/02/2026         |
      | effectiveTo           | 07/15/2027         |
      | remarks               | UpdatedAutoRemarks |
    And User submits the Practice Specific Code form
    Then Practice Specific Code submission should succeed cleanly
    When User searches for the newly created Practice Specific Code on Search Code page
    Then Practice Specific Code Search results should display insurance price "320.00" and approval type "NEED_APPROVAL"
    When User opens the newly created Practice Specific Code via the clickable Code link
    And User modifies Description to "UnsavedDiscardText" and clicks Cancel on Practice Specific Code form
    And User searches for the newly created Practice Specific Code on Search Code page
    Then Practice Specific Code Search results should still contain updated description "UpdatedAutoDesc"

  # ==================== 5. Create & Modify Negative, Boundary & Edge Validations (TC37 - TC49, TC55 - TC58) ====================

  @Negative @Critical @PSC_TC37 @PSC_TC38
  Scenario Outline: TC37_TC38 - Mandatory field validations on Create CPT Code
    Given Office Manager is on Practice Specific Code Create page
    When User submits Create CPT Code for invalid case "<invalidCase>"
    Then Practice Specific Code form submission should be blocked with validation feedback

    Examples:
      | invalidCase            |
      | ALL_BLANK              |
      | MISSING_CODE           |
      | MISSING_DESCRIPTION    |
      | MISSING_EFFECTIVE_FROM |
      | MISSING_EFFECTIVE_TO   |

  @Negative @Medium @PSC_TC40 @PracticeSpecificCodeBug
  Scenario: TC40 - Whitespace-only values in mandatory Create fields should fail validation
    Given Office Manager is on Practice Specific Code Create page
    When User submits Create CPT Code for invalid case "WHITESPACE_ONLY"
    Then Practice Specific Code form submission should be blocked with validation feedback

  @Negative @High @PSC_TC39
  Scenario: TC39 - Duplicate Practice Specific Code submission is handled or blocked cleanly
    Given Office Manager is on Practice Specific Code Create page
    When User submits Create CPT Code with duplicate existing code "3412"
    Then Practice Specific Code duplicate submission should be blocked or handled without creating duplicate rows

  @Negative @Boundary @High @PSC_TC41 @PSC_TC42
  Scenario Outline: TC41_TC42 - Invalid pricing and out-of-range percentage validations on Create CPT Code
    Given Office Manager is on Practice Specific Code Create page
    When User enters synthetic valid code and invalid pricing field "<field>" with value "<value>" and submits
    Then Practice Specific Code form should handle invalid pricing "<field>" value "<value>" safely

    Examples:
      | field                 | value |
      | defaultInsurancePrice | -100  |
      | adjustedFinalPrice    | -10   |
      | percentage            | -1    |
      | percentage            | 150   |
      | percentage            | abc   |

  @Negative @Edge @High @PSC_TC43 @PSC_TC44 @PSC_TC45 @PSC_TC46
  Scenario: TC43_TC44_TC45_TC46 - Date range validations (reversed, equal, malformed) and Previous Year filtering
    Given Office Manager is on Practice Specific Code Create page
    When User enters reversed Effective dates From "05/15/2027" and To "12/01/2026" and submits
    Then Practice Specific Code form should handle date validation cleanly without crashing
    When User enters equal Effective dates From "12/15/2026" and To "12/15/2026" with synthetic code and submits
    Then Practice Specific Code submission should succeed cleanly
    When User opens Practice Specific Code Create page directly
    And User enters malformed Effective date "99/99/2026" and submits
    Then Practice Specific Code form should handle date validation cleanly without crashing

  @Edge @Security @High @PSC_TC47 @PSC_TC48 @PSC_TC49
  Scenario: TC47_TC48_TC49 - Max length, Arabic/multiline/XSS/SQLi inputs, Clear, Cancel, and double-click Submit idempotency
    Given Office Manager is on Practice Specific Code Create page
    When User tests oversized text, Arabic text, multiline text, and XSS and SQLi payloads on Create CPT Code
    Then Practice Specific Code form should remain safe from XSS and database errors
    When User clicks Clear on Practice Specific Code form page
    Then Practice Specific Code form editable fields should clear cleanly
    When User enters a synthetic Practice Specific Code and double-clicks Submit
    Then Only one record should exist for the newly created Practice Specific Code in Search Code

  @Negative @Edge @High @PSC_TC55 @PSC_TC56 @PSC_TC57 @PSC_TC58
  Scenario: TC55_TC56_TC57_TC58 - Modify CPT Code negative validations and Clear button behavior
    Given Office Manager has created a synthetic Practice Specific Code for modification
    When User opens the newly created Practice Specific Code via the clickable Code link
    And User clears mandatory Description on Modify CPT Code and clicks Submit
    Then Practice Specific Code form submission should be blocked with validation feedback
    When User clicks Clear on Practice Specific Code form page
    Then New Practice Specific Code field should remain disabled in Modify mode

  # ==================== 6. Security, Session, URL Tampering, Responsive & Cross-Module (TC31, TC60 - TC65) ====================

  @Edge @Medium @PSC_TC60 @PSC_TC65
  Scenario: TC60_TC65 - URL query tampering on Modify route, page refresh, and tablet responsive viewport (1024x768)
    Given Office Manager is on Practice Specific Code Search page
    When User navigates to tampered Modify URL "/codes/cpt/create?cptcd=INVALID9999&codeType=CPT"
    Then Practice Specific Code form should remain safe from XSS and database errors
    When User opens Practice Specific Code Search page directly and refreshes the browser
    And User resizes viewport to tablet dimensions 1024x768
    Then Practice Specific Code Search page should load with heading "Search Code"

  @Negative @Security @Critical @PSC_TC31 @PSC_TC61 @PSC_TC63
  Scenario: TC31_TC61_TC63 - Unauthenticated direct URL access to Search Code and Create CPT Code redirects to login
    Given User opens a fresh unauthenticated browser for Practice Specific Code
    When User opens Practice Specific Code Search URL directly without login
    Then Unauthenticated user should be redirected to login from Practice Specific Code
    When User opens Practice Specific Code Create URL directly without login
    Then Unauthenticated user should be redirected to login from Practice Specific Code

  @Negative @Security @Critical @PSC_TC62 @PracticeSpecificCodeBug
  Scenario: TC62 - Session expiry before Submit should reject submission instead of saving
    Given User opens a fresh unauthenticated browser for Practice Specific Code
    When Office Manager logs into Practice Specific Code Create page and session expires before Submit
    Then Expired session submit should not falsely report success on Practice Specific Code

  @Positive @High @PSC_TC64
  Scenario: TC64 - Cross-module integration verifying newly created Practice Specific Code in Claim ICD10 CPT lookup
    Given Office Manager has created a synthetic Practice Specific Code for modification
    When User navigates to Billing Details Claim ICD10 and searches the created CPT code
    Then Claim ICD10 CPT lookup should load cleanly without application errors
