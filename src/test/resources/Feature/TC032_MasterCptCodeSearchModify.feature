@MasterCptSearchModify
Feature: Search/Modify - Billing Details - Master CPT Code (TC001 to TC054)
  As an authorized Office Manager
  I want to search, filter, paginate, inspect, and modify Master CPT Code registry records
  So that global procedural identifiers, EGP valuations, descriptions, and validity dates remain accurate

  # ==================== 1. Navigation, Defaults, UI & Currency Parity (TC001 - TC007) ====================

  @Positive @High @MCPT_TC001 @MCPT_TC002 @MCPT_TC003
  Scenario: TC001_TC002_TC003 - Navigate to Search Master CPT Code, verify initial defaults and Order by options
    Given Office Manager logs into EgyptHealthBook for Master CPT Code
    When User navigates to Master CPT Code via Search Modify Billing Details menu
    Then Master CPT Search page should load with heading "Search Master CPT Code"
    And Master CPT Search initial defaults, placeholders, buttons, and hidden grid should be valid
    And Master CPT Search Order by dropdown should list valid sort options and update selection

  @Positive @Medium @MCPT_TC004
  Scenario: TC004 - Control Panel button navigates back to Office Manager Control Panel home
    Given Office Manager is on Master CPT Code Search page
    When User clicks Control Panel button on Master CPT Search page
    Then User should navigate cleanly back to Office Manager Home screen

  @Positive @High @MCPT_TC005 @MCPT_TC007
  Scenario: TC005_TC007 - Default blank search renders Registry Results columns, A-Z bar, badges, and pagination
    Given Office Manager is on Master CPT Code Search page
    When User clicks Search on Master CPT Search page with all filters empty
    Then Master CPT Registry Results should render 10 paginated rows, A-Z bar, columns, badges, and edit icons

  @Positive @Low @MCPT_TC006
  Scenario: TC006 - Verify currency icon parity on Search Price field and Modify Market Valuation EGP
    Given Office Manager is on Master CPT Code Search page
    Then Master CPT Search Price and Modify Market Valuation EGP fields should not display a Dollar icon beside EGP

  # ==================== 2. Single-Field Search, Sorting & A-Z Filter (TC008 - TC017) ====================

  @Positive @High @MCPT_TC008 @MCPT_TC009 @MCPT_TC010
  Scenario: TC008_TC009_TC010 - Search by exact, partial, and case-insensitive CPT Code
    Given Office Manager is on Master CPT Code Search page
    When User searches Master CPT by CPT Code "000 EB"
    Then Master CPT results should contain code "000 EB" with description "ESA, anemia, radio-induced"
    When User searches Master CPT by CPT Code "000"
    Then Master CPT results should contain matching rows for prefix "000"
    When User verifies Master CPT case-insensitive code search for "000 eb" and "0001f"
    Then Master CPT case-insensitive code search should match uppercase results

  @Positive @High @MCPT_TC011 @MCPT_TC012
  Scenario: TC011_TC012 - Search by Price greater than or Equal with positive amounts and boundary values
    Given Office Manager is on Master CPT Code Search page
    When User searches Master CPT by Price greater than or Equal "10"
    Then Every Master CPT result row should have Global Price at least 10.00
    And Master CPT Price greater than or Equal boundaries for 0, 0.00, exact price, and price plus 0.01 should work accurately

  @Positive @High @MCPT_TC013 @MCPT_TC014
  Scenario: TC013_TC014 - Search by exact, partial, and case-insensitive Procedural Description
    Given Office Manager is on Master CPT Code Search page
    When User searches Master CPT by Description "Heart failure assessed"
    Then Master CPT results should contain description matching "Heart failure assessed"
    When User verifies Master CPT partial and case-insensitive Description search for "ANEMIA" and "radio-induced"
    Then Master CPT partial and case-insensitive Description results should match expected records

  @Positive @Medium @MCPT_TC015
  Scenario: TC015 - Sort Master CPT search results using every Order by dropdown option
    Given Office Manager is on Master CPT Code Search page
    When User executes Master CPT search sorted by each available Order by option
    Then Master CPT results should sort cleanly across all Order by options without errors

  @Positive @Medium @MCPT_TC016 @MCPT_TC017
  Scenario: TC016_TC017 - Filter Registry Results via A-Z Alphabet bar and toggle active letter off
    Given Office Manager is on Master CPT Code Search page
    When User clicks Search on Master CPT Search page with all filters empty
    And User filters Master CPT Registry Results by alphabet letters "A" and "C" and toggles off
    Then Master CPT A-Z alphabet filter should highlight active letters, filter results, and restore unfiltered list on toggle

  # ==================== 3. Combined Search, Clear & Pagination (TC018 - TC025) ====================

  @Positive @High @MCPT_TC018 @MCPT_TC019 @MCPT_TC020 @MCPT_TC021
  Scenario: TC018_TC019_TC020_TC021 - Combined multi-field searches return accurate intersection rows
    Given Office Manager is on Master CPT Code Search page
    When User executes the following combined Master CPT searches:
      | cptCode | priceGte | description   | orderBy     | expectedMinRows |
      | 0001F   |          | Heart failure | CPT Code    | 1               |
      | 0001F   | 10       |               | Price       | 1               |
      |         | 10       | Heart failure | Description | 1               |
      | 000 EB  | 0        | anemia        | CPT Code    | 1               |
    Then Every combined Master CPT search should satisfy all active criteria without errors

  @Positive @Medium @MCPT_TC022 @MCPT_TC023
  Scenario: TC022_TC023 - Combined Search plus A-Z filter plus Order by and Clear button reset
    Given Office Manager is on Master CPT Code Search page
    When User combines Master CPT Search filters with A-Z letter "H" and Order by "Description"
    And User clicks Clear on Master CPT Search page
    Then All Master CPT Search filters, Order by, active A-Z filter, and results should reset cleanly

  @Positive @Medium @MCPT_TC024 @MCPT_TC025
  Scenario: TC024_TC025 - Pagination controls and Page Size selector update results dynamically
    Given Office Manager is on Master CPT Code Search page
    When User clicks Search on Master CPT Search page with all filters empty
    Then Master CPT Pagination Next, page 3, Previous, and last page should switch pages cleanly
    And Master CPT Page Size selector should dynamically update visible row count for 20 and 50 per page

  # ==================== 4. Negative & Edge Cases on Search (TC026 - TC032) ====================

  @Negative @High @MCPT_TC026 @MCPT_TC027 @MCPT_TC028
  Scenario: TC026_TC027_TC028 - Non-existent Code, non-existent Description, and conflicting criteria show empty state
    Given Office Manager is on Master CPT Code Search page
    When User searches Master CPT by CPT Code "ZZZ99999"
    Then Master CPT Search should display clean empty state with zero server errors
    When User clicks Clear on Master CPT Search page
    And User searches Master CPT by Description "NonExistentProcedureXYZ987"
    Then Master CPT Search should display clean empty state with zero server errors
    When User clicks Clear on Master CPT Search page
    And User searches Master CPT with conflicting Code "000 EB" and Description "Heart failure assessed"
    Then Master CPT Search should display clean empty state with zero server errors

  @Negative @Medium @MCPT_TC029 @MCPT_TC030
  Scenario: TC029_TC030 - Invalid and boundary numeric inputs in Price greater than or Equal do not crash
    Given Office Manager is on Master CPT Code Search page
    Then Master CPT Search Price field should handle negative, non-numeric, and boundary decimal inputs cleanly without HTTP 500

  @Edge @Medium @MCPT_TC031 @MCPT_TC032
  Scenario: TC031_TC032 - Whitespace handling and rapid repeated Search clicks remain stable
    Given Office Manager is on Master CPT Code Search page
    Then Master CPT Search should handle whitespace-only and padded inputs cleanly
    And Rapid repeated Search clicks on Master CPT should not duplicate rows or leave spinner stuck

  # ==================== 5. Modify Interlink, Pre-Population, Updates & Revert/Cancel (TC033 - TC043) ====================

  @Positive @High @MCPT_TC033 @MCPT_TC034 @MCPT_TC035
  Scenario: TC033_TC034_TC035 - Open Modify Master CPT via CPT link and Edit icon and verify pre-population and counter
    Given Office Manager is on Master CPT Code Search page
    When User searches Master CPT by CPT Code "000 EB"
    Then Clicking CPT Identifier link and Edit pencil icon for "000 EB" should open identical Modify Master CPT pages
    And Modify Master CPT form for "000 EB" should pre-populate all fields and show accurate 1000-character counter

  @Positive @Medium @MCPT_TC036 @MCPT_TC043
  Scenario: TC036_TC043 - Back and Cancel buttons on Modify Master CPT discard unsaved edits
    Given Office Manager is on Master CPT Code Search page
    Then Clicking Back and Cancel on Modify Master CPT for "0000" should discard unsaved edits and return to Search

  @Positive @High @MCPT_TC037 @MCPT_TC038
  Scenario: TC037_TC038 - Modify Procedural Description and Market Valuation EGP persist accurately
    Given Office Manager is on Master CPT Code Search page
    Then Updating Procedural Description and Market Valuation EGP on Master CPT "0000" should persist and restore cleanly

  @Positive @High @MCPT_TC039 @MCPT_TC040
  Scenario: TC039_TC040 - Modify Effective Dates via Calendar and Keyboard plus simultaneous full-field update
    Given Office Manager is on Master CPT Code Search page
    When User performs full-field simultaneous Master CPT update on "0000" with the following data and restores original:
      | valuation | effectiveFrom | effectiveTo |
      | 320.75    | 02/01/2026    | 11/30/2026  |
    Then All modified Master CPT fields should persist in Registry Results and reopened Modify form

  @Edge @Medium @MCPT_TC041
  Scenario: TC041 - Single-day validity equal dates and leap-year date 02/29/2028 persist accurately
    Given Office Manager is on Master CPT Code Search page
    Then Master CPT Modify for "0000" should accept equal dates "12/15/2026" and leap-year date "02/29/2028" and restore cleanly

  @Positive @High @MCPT_TC042
  Scenario: TC042 - Revert Changes button restores all edited fields back to originally loaded values
    Given Office Manager is on Master CPT Code Search page
    When User opens Modify Master CPT page for "0000" and edits all fields without saving
    And User clicks Revert Changes on Modify Master CPT page
    Then Modify Master CPT fields should revert to the originally loaded values instead of clearing to blank

  # ==================== 6. Negative & Boundary Validations on Modify (TC044 - TC052) ====================

  @Negative @High @MCPT_TC044
  Scenario: TC044 - CPT Identifier field is read-only or guarded against unauthorized primary-key tampering
    Given Office Manager is on Master CPT Code Search page
    When User opens Modify Master CPT page for "0000"
    Then Master CPT Identifier field should be read-only or strictly guarded against blank and duplicate key tampering

  @Negative @High @MCPT_TC045
  Scenario Outline: TC045 - Mandatory field validations block Update Registry when <missingField> is blank
    Given Office Manager is on Master CPT Code Search page
    When User opens Modify Master CPT page for "0000"
    And User leaves mandatory Master CPT field "<missingField>" blank and clicks Update Registry
    Then Master CPT Update Registry should be blocked with inline required-field validation error

    Examples:
      | missingField           |
      | Procedural Description |
      | Effective From         |
      | Effective To           |
      | All Blank              |

  @Negative @Medium @MCPT_TC046
  Scenario: TC046 - Whitespace-only Procedural Description is rejected on Modify Master CPT
    Given Office Manager is on Master CPT Code Search page
    When User opens Modify Master CPT page for "0000"
    And User enters whitespace-only Procedural Description and clicks Update Registry
    Then Master CPT Update Registry should block whitespace-only Description with validation error

  @Negative @High @MCPT_TC047
  Scenario Outline: TC047 - Invalid Market Valuation EGP input <invalidPrice> is rejected or blocked
    Given Office Manager is on Master CPT Code Search page
    When User opens Modify Master CPT page for "0000"
    And User tests invalid Market Valuation EGP "<invalidPrice>" on Modify Master CPT
    Then Master CPT Modify should reject or block invalid valuation "<invalidPrice>" without saving negative price

    Examples:
      | invalidPrice |
      | -100         |
      | -0.01        |
      | abc          |
      | @#$          |
      | 999999999999 |

  @Negative @High @MCPT_TC048
  Scenario: TC048 - Reversed date range Effective From greater than Effective To is rejected on Modify
    Given Office Manager is on Master CPT Code Search page
    When User opens Modify Master CPT page for "0000"
    And User enters reversed Master CPT dates Effective From "05/15/2027" and Effective To "12/01/2026" and clicks Update Registry
    Then Master CPT Update Registry should reject the reversed date range without reporting Success

  @Negative @Medium @MCPT_TC049
  Scenario Outline: TC049 - Malformed date <malformedDate> in Effective From and To is handled cleanly
    Given Office Manager is on Master CPT Code Search page
    When User opens Modify Master CPT page for "0000"
    And User enters malformed Master CPT date "<malformedDate>" in Effective From and Effective To
    Then Master CPT DatePicker should reject or clear malformed date "<malformedDate>" without crashing

    Examples:
      | malformedDate |
      | 99/99/2026    |
      | 02/30/2026    |
      | abc/def/ghij  |

  @Edge @Medium @MCPT_TC050 @MCPT_TC051
  Scenario: TC050_TC051 - Description 1000-character limit live counter plus multiline and Arabic Unicode support
    Given Office Manager is on Master CPT Code Search page
    Then Master CPT Modify Description should enforce 1000-char counter boundaries and persist multiline Arabic text cleanly

  @Edge @Medium @MCPT_TC052
  Scenario: TC052 - Rapid double-click on Update Registry is idempotent without duplicate rows or HTTP 500
    Given Office Manager is on Master CPT Code Search page
    Then Rapid double-click on Update Registry for Master CPT "0000" should save once cleanly and restore original

  # ==================== 7. Browser Navigation & Responsive Layout (TC053 - TC054) ====================

  @Edge @Low @MCPT_TC053 @MCPT_TC054
  Scenario: TC053_TC054 - Browser Refresh, Back Forward navigation, and responsive viewports remain stable
    Given Office Manager is on Master CPT Code Search page
    Then Master CPT Search and Modify pages should remain stable on browser Refresh and Back Forward navigation
    And Master CPT Search and Modify pages should render cleanly across 1920x1080, 1366x768, and 1024x768 viewports
