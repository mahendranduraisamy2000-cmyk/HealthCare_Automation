@PracticeIcd10SearchModify
Feature: Search/Modify - Billing Details - Practice ICD10 Code (TC001 to TC053)
  As an authorized Office Manager
  I want to search, filter, sort, open, modify, and validate Practice ICD-10 Codes
  So that practice diagnosis codes, descriptions, and effective date ranges remain accurate

  # ==================== 1. Navigation, Defaults & Results Grid (TC001 - TC006) ====================

  @Positive @High @ICD10_SM_TC001 @ICD10_SM_TC002 @ICD10_SM_TC003 @ICD10_SM_TC004
  Scenario: TC001_TC002_TC003_TC004 - Navigate via Search/Modify menu, verify defaults, Order By options, and Cancel
    Given Office Manager logs in for Practice ICD-10 Search Modify
    When User opens Practice ICD-10 Search via Search Modify Billing Details menu
    Then Practice ICD-10 Search page should load with heading "Search Practice ICD-10 Code"
    And Practice ICD-10 Search default fields, placeholders, and buttons should be displayed
    And Practice ICD-10 Order By dropdown should contain "ICD Code" and "Description" options
    When User clicks Cancel on Practice ICD-10 Search page
    Then User should navigate away from Practice ICD-10 Search page

  @Positive @High @ICD10_SM_TC005 @ICD10_SM_TC006
  Scenario: TC005_TC006 - Default blank search returns Current Year records with expected table headers and clickable links
    Given Office Manager is on Practice ICD-10 Search page
    When User clicks Search Again with default empty filters on Practice ICD-10 Search page
    Then Practice ICD-10 Search results should display table headers and clickable ICD Code links

  # ==================== 2. Search - Positive Single & Multi-Field Combinations (TC007 - TC021) ====================

  @Positive @High @ICD10_SM_TC007 @ICD10_SM_TC008 @ICD10_SM_TC009
  Scenario: TC007_TC008_TC009 - Search by exact ICD Code, partial prefix ICD Code, and lowercase ICD Code
    Given Office Manager is on Practice ICD-10 Search page
    When User searches Practice ICD-10 by ICD Code "E11"
    Then Practice ICD-10 Search results should contain code "E11" with description "Type 2 diabetes mellitus"
    And Practice ICD-10 Search results should also include prefix match "E11.65"
    When User searches Practice ICD-10 by ICD Code "E11.6"
    Then Practice ICD-10 Search results should contain code "E11.65"
    When User searches Practice ICD-10 by ICD Code "e11"
    Then Practice ICD-10 Search results should contain code "E11"

  @Positive @High @ICD10_SM_TC010 @ICD10_SM_TC011
  Scenario: TC010_TC011 - Search by exact Description, partial Description, and case-insensitive Description
    Given Office Manager is on Practice ICD-10 Search page
    When User searches Practice ICD-10 by Description "Type 2 diabetes mellitus"
    Then Practice ICD-10 Search results should contain code "E11"
    When User searches Practice ICD-10 by Description "HYPERGLYCEMIA"
    Then Practice ICD-10 Search results should contain code "E11.65"
    When User searches Practice ICD-10 by Description "diabetes"
    Then Every Practice ICD-10 Search result row description should contain "diabetes"

  @Positive @High @ICD10_SM_TC012 @ICD10_SM_TC013 @ICD10_SM_TC014 @ICD10_SM_TC015
  Scenario: TC012_TC013_TC014_TC015 - Year Range Current vs Previous toggle and Order By sorting
    Given Office Manager is on Practice ICD-10 Search page
    When User enters Practice ICD-10 code "E11" with Year Range "Current Year" and searches
    Then Practice ICD-10 Search results should contain code "E11"
    When User switches Practice ICD-10 Year Range to "Previous Year" and searches
    Then Practice ICD-10 Search page should remain stable without errors
    When User switches Practice ICD-10 Year Range to "Current Year" and searches
    Then Practice ICD-10 Search results should contain code "E11"
    When User verifies Practice ICD-10 Order By sorting for "ICD Code" and "Description"
    Then Practice ICD-10 Search page should remain stable without errors

  @Positive @High @ICD10_SM_TC016 @ICD10_SM_TC017 @ICD10_SM_TC018 @ICD10_SM_TC019 @ICD10_SM_TC020
  Scenario: TC016_TC017_TC018_TC019_TC020 - Multi-field search combinations via DataTable and Clear reset
    Given Office Manager is on Practice ICD-10 Search page
    When User searches Practice ICD-10 with combined criteria:
      | icdCode     | E11.65        |
      | description | hyperglycemia |
      | yearRange   | Current Year  |
      | orderBy     | ICD Code      |
    Then Practice ICD-10 Search results should contain code "E11.65"
    When User searches Practice ICD-10 with combined criteria:
      | icdCode     | E11           |
      | description |               |
      | yearRange   | Previous Year |
      | orderBy     | Description   |
    Then Practice ICD-10 Search page should remain stable without errors
    When User searches Practice ICD-10 with combined criteria:
      | icdCode     |              |
      | description | diabetes     |
      | yearRange   | Current Year |
      | orderBy     | Description  |
    Then Every Practice ICD-10 Search result row description should contain "diabetes"
    When User searches Practice ICD-10 with combined criteria:
      | icdCode     | E11             |
      | description | Type 2 diabetes |
      | yearRange   | Current Year    |
      | orderBy     | ICD Code        |
    Then Practice ICD-10 Search results should contain code "E11"
    When User clicks Clear on Practice ICD-10 Search page
    Then Practice ICD-10 Search filters should reset to default values

  @Positive @Medium @ICD10_SM_TC021
  Scenario: TC021 - Multiple effective-date rows for same ICD Code render distinctly with pagination
    Given Office Manager is on Practice ICD-10 Search page
    When User searches Practice ICD-10 by ICD Code "E11"
    Then Practice ICD-10 Search results should display distinct Effective From rows for "E11.65"
    And Practice ICD-10 Search pagination should switch pages cleanly if multiple pages exist

  # ==================== 3. Search - Negative & Edge Cases (TC022 - TC030) ====================

  @Negative @High @ICD10_SM_TC022 @ICD10_SM_TC023 @ICD10_SM_TC024
  Scenario: TC022_TC023_TC024 - Non-existent ICD Code, non-existent Description, and conflicting combination return empty state
    Given Office Manager is on Practice ICD-10 Search page
    When User searches Practice ICD-10 by ICD Code "ZZZ99999"
    Then Practice ICD-10 Search should return zero rows safely
    When User clicks Clear on Practice ICD-10 Search page
    And User searches Practice ICD-10 by Description "NonExistentDiagnosisXYZ987"
    Then Practice ICD-10 Search should return zero rows safely
    When User clicks Clear on Practice ICD-10 Search page
    And User searches Practice ICD-10 with combined criteria:
      | icdCode     | E11               |
      | description | Fracture of femur |
      | yearRange   | Current Year      |
      | orderBy     | ICD Code          |
    Then Practice ICD-10 Search should return zero rows safely

  @Negative @Edge @Medium @ICD10_SM_TC025 @ICD10_SM_TC026 @ICD10_SM_TC027 @ICD10_SM_TC028 @ICD10_SM_TC029 @ICD10_SM_TC030
  Scenario: TC025_to_TC030 - Whitespace, trimming, special characters, oversized multiline, Arabic text, and rapid clicks
    Given Office Manager is on Practice ICD-10 Search page
    When User searches Practice ICD-10 with whitespace-only inputs
    Then Practice ICD-10 Search page should remain stable without errors
    When User searches Practice ICD-10 by ICD Code "  E11  "
    Then Practice ICD-10 Search page should remain stable without errors
    When User clicks Clear on Practice ICD-10 Search page
    And User searches Practice ICD-10 by Description "  diabetes  "
    Then Practice ICD-10 Search page should remain stable without errors
    When User tests special characters, oversized multiline text, and Arabic text on Practice ICD-10 Search
    Then Practice ICD-10 Search page should remain stable without errors
    When User clicks Clear on Practice ICD-10 Search page
    And User enters Practice ICD-10 code "E11" and clicks Search Again rapidly 4 times
    Then Practice ICD-10 Search results should contain code "E11" without stuck loading state

  # ==================== 4. Modify ICD Code - Interlink Navigation, Composite Key & Positive Updates (TC031 - TC040) ====================

  @Positive @High @ICD10_SM_TC031 @ICD10_SM_TC032 @ICD10_SM_TC033
  Scenario: TC031_TC032_TC033 - Interlink navigation to Modify ICD Code, composite-key row match, and read-only ICD Code
    Given Office Manager is on Practice ICD-10 Search page
    When User searches Practice ICD-10 by ICD Code "E11"
    And User clicks ICD Code link "E11" for Effective From "12/01/2026"
    Then Modify ICD Code page should load for code "E11" and effdate "12/01/2026" with mandatory notice
    And Practice ICD Code field on Modify ICD Code should be read-only and reject edits
    When User opens Practice ICD-10 Search page directly
    And User searches Practice ICD-10 by ICD Code "E11"
    And User clicks ICD Code link "E11.65" for Effective From "09/30/2024"
    Then Modify ICD Code page should load for code "E11.65" and effdate "09/30/2024" with mandatory notice

  @Positive @Critical @ICD10_SM_TC034 @ICD10_SM_TC035 @ICD10_SM_TC036 @ICD10_SM_TC037
  Scenario: TC034_TC035_TC036_TC037 - Modify Description, Effective From, Effective To, and full-field update on synthetic record
    Given Office Manager has seeded a synthetic Practice ICD-10 record for Modify testing
    When User opens the synthetic Practice ICD-10 record in Modify ICD Code
    And User updates Modify ICD Code Description to "UpdatedDescOnly" and submits
    Then Modify ICD Code update should succeed and persist updated description in Search results
    When User opens the synthetic Practice ICD-10 record in Modify ICD Code
    And User updates Modify ICD Code Effective From date via calendar to "2026-02-01" and submits
    Then Modify ICD Code update should succeed and persist Effective From "02/01/2026" in Search results
    When User opens the synthetic Practice ICD-10 record in Modify ICD Code
    And User updates Modify ICD Code Effective To date via calendar to "2027-06-30" and submits
    Then Modify ICD Code update should succeed and persist Effective To "06/30/2027" in Search results
    When User opens the synthetic Practice ICD-10 record in Modify ICD Code
    And User updates all editable Modify ICD Code fields:
      | description   | UpdatedFullRecord |
      | effectiveFrom | 2026-03-01        |
      | effectiveTo   | 2027-09-15        |
    Then Modify ICD Code full update should persist in Search results and reopened Modify page

  @Boundary @Medium @ICD10_SM_TC038
  Scenario: TC038 - Single-day validity boundary where Effective From equals Effective To
    Given Office Manager has seeded a synthetic Practice ICD-10 record for Modify testing
    When User opens the synthetic Practice ICD-10 record in Modify ICD Code
    And User sets Modify ICD Code dates to equal boundary "2026-12-15" and "2026-12-15" and submits
    Then Modify ICD Code update should succeed and persist Effective From "12/15/2026" and Effective To "12/15/2026"

  @Positive @Boundary @High @ICD10_SM_TC039 @ICD10_SM_TC040
  Scenario: TC039_TC040 - Leap-year and year-end dates persistence, and Cancel discards unsaved edits
    Given Office Manager has seeded a synthetic Practice ICD-10 record for Modify testing
    When User opens the synthetic Practice ICD-10 record in Modify ICD Code
    And User sets Modify ICD Code dates to year-end "2026-12-31" and leap-year "2028-02-29" and submits
    Then Modify ICD Code update should succeed and persist Effective From "12/31/2026" and Effective To "02/29/2028"
    When User opens the synthetic Practice ICD-10 record in Modify ICD Code
    And User edits Modify Description to "UnsavedDiscardCheck" and clicks Cancel
    Then Unsaved Modify ICD Code edits should be discarded in Search results

  # ==================== 5. Modify ICD Code - Negative, Boundary & Edge Validations (TC041 - TC051) ====================

  @Negative @Critical @ICD10_SM_TC041 @ICD10_SM_TC042 @ICD10_SM_TC043 @ICD10_SM_TC044
  Scenario Outline: TC041_to_TC044 - Mandatory field validations block submission on Modify ICD Code
    Given Office Manager opens existing ICD Code "E11" with effdate "12/01/2026" in Modify ICD Code
    When User submits Modify ICD Code for mandatory invalid case "<invalidCase>"
    Then Modify ICD Code submission should be blocked with inline error containing "<expectedError>"

    Examples:
      | invalidCase            | expectedError                   |
      | MISSING_DESCRIPTION    | Description is required         |
      | MISSING_EFFECTIVE_FROM | Effective From Date is required |
      | MISSING_EFFECTIVE_TO   | Effective To Date is required   |
      | ALL_BLANK              | Description is required         |

  @Negative @Medium @ICD10_SM_TC045
  Scenario: TC045 - Whitespace-only Description on Modify ICD Code is rejected
    Given Office Manager opens existing ICD Code "E11" with effdate "12/01/2026" in Modify ICD Code
    When User enters whitespace-only Description on Modify ICD Code and clicks Submit
    Then Modify ICD Code submission should be blocked with validation feedback

  @Negative @High @ICD10_SM_TC046
  Scenario: TC046 - Reversed date range (Effective From greater than Effective To) is rejected on Modify ICD Code
    Given Office Manager has seeded a synthetic Practice ICD-10 record for Modify testing
    When User opens the synthetic Practice ICD-10 record in Modify ICD Code
    And User enters reversed dates From "2027-05-15" and To "2026-12-01" on Modify ICD Code and clicks Submit
    Then Modify ICD Code submission should be blocked with validation feedback

  @Negative @High @ICD10_SM_TC047
  Scenario Outline: TC047 - Malformed calendar dates in Effective From and Effective To are handled safely
    Given Office Manager opens existing ICD Code "E11" with effdate "12/01/2026" in Modify ICD Code
    When User types malformed date "<badDate>" on Modify ICD Code and clicks Submit
    Then Modify ICD Code should reject or safely handle malformed date without crashing

    Examples:
      | badDate      |
      | 99/99/2026   |
      | 02/30/2026   |
      | abc/def/ghij |

  @Edge @High @ICD10_SM_TC048
  Scenario: TC048 - Clear button on Modify ICD Code clears editable fields while keeping Practice ICD Code intact and read-only
    Given Office Manager opens existing ICD Code "E11" with effdate "12/01/2026" in Modify ICD Code
    When User clicks Clear on Modify ICD Code page
    Then Modify ICD Code editable fields should clear while Practice ICD Code retains "E11" and remains read-only

  @Edge @High @ICD10_SM_TC049 @ICD10_SM_TC050
  Scenario: TC049_TC050 - Oversized multiline Arabic text and rapid double-click Submit idempotency on Modify ICD Code
    Given Office Manager has seeded a synthetic Practice ICD-10 record for Modify testing
    When User opens the synthetic Practice ICD-10 record in Modify ICD Code
    And User enters oversized multiline Arabic description on Modify ICD Code and submits
    Then Modify ICD Code page should remain safe without server errors
    When User opens the synthetic Practice ICD-10 record in Modify ICD Code
    And User updates Modify Description to "DoubleSubmitClean" and double-clicks Submit
    Then Only one matching record should exist for the synthetic Practice ICD-10 code in Search results

  @Edge @High @ICD10_SM_TC051
  Scenario: TC051 - Modifying Effective From to collide with another existing row for the same ICD Code
    Given Office Manager is on Practice ICD-10 Search page
    When User searches Practice ICD-10 by ICD Code "E11.65"
    And User tests composite-key collision on existing multi-row ICD Code "E11.65" from "09/30/2024" to "10/01/2023"
    Then Practice ICD-10 composite-key collision should be handled safely without server crash or data corruption

  # ==================== 6. Browser History, Refresh & Responsive Layout (TC052 - TC053) ====================

  @Edge @Medium @ICD10_SM_TC052 @ICD10_SM_TC053
  Scenario: TC052_TC053 - Browser Refresh, Back and Forward navigation, and responsive desktop and tablet viewports
    Given Office Manager is on Practice ICD-10 Search page
    When User searches Practice ICD-10 by ICD Code "E11"
    And User clicks ICD Code link "E11" for Effective From "12/01/2026"
    Then Modify ICD Code page should load for code "E11" and effdate "12/01/2026" with mandatory notice
    When User refreshes Modify ICD Code page and navigates Back to Search page
    Then Practice ICD-10 Search page should load with heading "Search Practice ICD-10 Code"
    When User verifies Search and Modify ICD-10 responsive layout across desktop and tablet viewports
    Then Both Practice ICD-10 Search and Modify pages should render cleanly without overflow or errors
