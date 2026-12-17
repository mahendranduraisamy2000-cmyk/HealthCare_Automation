@MasterIcdSearchModify
Feature: Search/Modify - Billing Details - Master ICD Code (TC001 to TC052)
  As an authorized Office Manager
  I want to search, sort, filter, paginate, inspect, and modify Master ICD Code registry records
  So that global diagnosis codes, clinical terminology descriptions, and validity timelines remain accurate

  # ==================== 1. Navigation, Defaults & Results Grid (TC001 - TC006) ====================

  @Positive @High @MICD_TC001 @MICD_TC002 @MICD_TC003
  Scenario: TC001_TC002_TC003 - Navigate to Search Master ICD Code, verify defaults and Order By options
    Given Office Manager logs into EgyptHealthBook for Master ICD Code
    When User navigates to Master ICD Code via Search Modify Billing Details menu
    Then Master ICD Search page should load with heading "Search Master ICD Code"
    And Master ICD Search initial defaults, placeholders, A-Z bar, and buttons should be valid
    And Master ICD Search Order By dropdown should list valid sort options and update selection

  @Positive @Medium @MICD_TC004
  Scenario: TC004 - Top-right Back button on Search Master ICD Code navigates cleanly away
    Given Office Manager logs into EgyptHealthBook for Master ICD Code
    When User navigates to Master ICD Code via Search Modify Billing Details menu
    And User clicks top-right Back button on Master ICD Search page
    Then User should navigate cleanly away from Master ICD Search page

  @Positive @High @MICD_TC005 @MICD_TC006
  Scenario: TC005_TC006 - Default blank search renders Identification Results count, columns, pills, icons, and 12 per page pagination
    Given Office Manager is on Master ICD Code Search page
    When User clicks Search ICD on Master ICD Search page with all filters empty
    Then Master ICD Identification Results should render 12 paginated rows, 5 columns, sort arrows, date pills, and edit icons

  # ==================== 2. Single-Field Search, Sorting & A-Z Filter (TC007 - TC016) ====================

  @Positive @High @MICD_TC007 @MICD_TC008 @MICD_TC009
  Scenario: TC007_TC008_TC009 - Search by exact, partial decimal prefix, and case-insensitive ICD Code
    Given Office Manager is on Master ICD Code Search page
    When User searches Master ICD by ICD Code "00.01"
    Then Master ICD results should contain code "00.01" with description "Therapeutic ultrasound of vessels of head and neck"
    When User searches Master ICD by ICD Code "00.0"
    Then Master ICD results should contain matching decimal prefix rows for "00.0"
    And Master ICD alphanumeric code search should be case-insensitive

  @Positive @High @MICD_TC010 @MICD_TC011
  Scenario: TC010_TC011 - Search by exact, partial, and case-insensitive Clinical Description
    Given Office Manager is on Master ICD Code Search page
    When User searches Master ICD by Description "Therapeutic ultrasound of heart"
    Then Master ICD results should contain description matching "Therapeutic ultrasound of heart"
    When User verifies Master ICD partial and case-insensitive Description search for "ULTRASOUND" and "vessels of head"
    Then Master ICD partial and case-insensitive Description results should match expected records

  @Positive @Medium @MICD_TC012 @MICD_TC013
  Scenario: TC012_TC013 - Sort Master ICD results using Order By dropdown and table column-header sort arrows
    Given Office Manager is on Master ICD Code Search page
    When User executes Master ICD search sorted by each available Order By option
    Then Master ICD results should sort cleanly across all Order By options and column headers without errors

  @Positive @High @MICD_TC014 @MICD_TC015
  Scenario: TC014_TC015 - Filter Identification Results via A-Z Alphabet bar and reset active letter filter
    Given Office Manager is on Master ICD Code Search page
    When User filters Master ICD Identification Results by alphabet letters "A", "C", and "T" and resets active letter
    Then Master ICD A-Z alphabet filter should highlight active letters, filter results, and restore unfiltered list cleanly

  @Positive @Medium @MICD_TC016
  Scenario: TC016 - Multiple historical validity periods for same ICD Code render distinct date ranges cleanly
    Given Office Manager is on Master ICD Code Search page
    When User searches Master ICD by ICD Code "00.01"
    Then Multiple validity rows for Master ICD "00.01" should display distinct Effective From and Effective To date ranges

  # ==================== 3. Combined Search, Reset & Pagination (TC017 - TC024) ====================

  @Positive @High @MICD_TC017 @MICD_TC018 @MICD_TC019 @MICD_TC020
  Scenario: TC017_TC018_TC019_TC020 - Combined multi-field searches return accurate intersection rows
    Given Office Manager is on Master ICD Code Search page
    When User executes the following combined Master ICD searches:
      | icdCode | description            | orderBy     | expectedMinRows |
      | 00.01   | vessels of head        | ICD Code    | 1               |
      | 00.0    |                        | Description | 1               |
      |         | Therapeutic ultrasound | Description | 1               |
      | 00.02   | heart                  | ICD Code    | 1               |
    Then Every combined Master ICD search should satisfy all active criteria without errors

  @Positive @High @MICD_TC021 @MICD_TC022
  Scenario: TC021_TC022 - Combined Search plus A-Z filter plus Order By and Reset button cleanup
    Given Office Manager is on Master ICD Code Search page
    When User combines Master ICD Search filters with A-Z letter "T" and Order By "Description"
    And User clicks Reset on Master ICD Search page
    Then All Master ICD Search filters, Order By, and active A-Z filter should reset cleanly

  @Positive @High @MICD_TC023 @MICD_TC024
  Scenario: TC023_TC024 - Pagination controls and 12 per page Page Size selector update results dynamically
    Given Office Manager is on Master ICD Code Search page
    When User clicks Search ICD on Master ICD Search page with all filters empty
    Then Master ICD Pagination Next, page 3, Previous, and last page should switch pages cleanly
    And Master ICD Page Size selector should dynamically update visible row count for 20 and 50 per page

  # ==================== 4. Negative & Edge Cases on Search (TC025 - TC030) ====================

  @Negative @High @MICD_TC025 @MICD_TC026 @MICD_TC027
  Scenario: TC025_TC026_TC027 - Non-existent Code, non-existent Description, and conflicting criteria show empty state
    Given Office Manager is on Master ICD Code Search page
    When User searches Master ICD by ICD Code "ZZZ99999"
    Then Master ICD Search should display clean empty state with zero server errors
    When User clicks Reset on Master ICD Search page
    And User searches Master ICD by Description "NonExistentDiagnosisXYZ987"
    Then Master ICD Search should display clean empty state with zero server errors
    When User clicks Reset on Master ICD Search page
    And User searches Master ICD with conflicting Code "00.02" and Description "vessels of head"
    Then Master ICD Search should display clean empty state with zero server errors

  @Edge @Medium @MICD_TC028 @MICD_TC029 @MICD_TC030
  Scenario: TC028_TC029_TC030 - Whitespace handling, 500-char oversized search input, and rapid Search clicks remain stable
    Given Office Manager is on Master ICD Code Search page
    Then Master ICD Search should handle whitespace-only and padded inputs cleanly
    And Master ICD Search should handle 500-character oversized input and rapid Search clicks without crashing

  # ==================== 5. Modify Interlink, Pre-Population, Updates, Revert & Isolation (TC031 - TC042) ====================

  @Positive @High @MICD_TC031 @MICD_TC032 @MICD_TC033
  Scenario: TC031_TC032_TC033 - Open Modify Master ICD via Code link and Edit icon and verify banner, sections, badges, and counter
    Given Office Manager is on Master ICD Code Search page
    When User searches Master ICD by ICD Code "00"
    Then Clicking ICD Diagnosis Code link and Edit pencil icon for "00" row "10/01/2002" should open identical Modify Master ICD pages
    And Modify Master ICD form for "00" should pre-populate all fields and show accurate 1000-character counter

  @Positive @High @MICD_TC034 @MICD_TC041
  Scenario: TC034_TC041 - Registry and Cancel buttons on Modify Master ICD discard unsaved edits and return to Search
    Given Office Manager is on Master ICD Code Search page
    Then Clicking Registry and Cancel on Modify Master ICD for "00" row "10/01/2002" should discard unsaved edits and return to Search

  @Positive @High @MICD_TC035 @MICD_TC036 @MICD_TC037
  Scenario: TC035_TC036_TC037 - Modify Description, Effective Dates via Calendar and Keyboard, and simultaneous full-field update
    Given Office Manager is on Master ICD Code Search page
    When User performs Description, Date, and full-field simultaneous Master ICD updates on "00" row "10/01/2002" with the following data and restores original:
      | effectiveFrom | effectiveTo |
      | 02/01/2026    | 11/30/2026  |
    Then All modified Master ICD fields should persist in Identification Results and reopened Modify form

  @Edge @Medium @MICD_TC038 @MICD_TC039
  Scenario: TC038_TC039 - Leap-year date 02/29/2028, cross-year boundary 12/31/2026 to 01/01/2027, and equal dates 12/16/2026
    Given Office Manager is on Master ICD Code Search page
    Then Master ICD Modify for "00" row "10/01/2002" should handle leap-year "02/29/2028", cross-year "12/31/2026" to "01/01/2027", and equal dates "12/16/2026" and restore cleanly

  @Positive @High @MICD_TC040
  Scenario: TC040 - Revert Entries button restores all edited fields back to originally loaded values
    Given Office Manager is on Master ICD Code Search page
    When User opens Modify Master ICD page for "00" row "10/01/2002" and edits all fields without saving
    And User clicks Revert Entries on Modify Master ICD page
    Then Modify Master ICD fields should revert to the originally loaded values instead of clearing to blank

  @Edge @High @MICD_TC042
  Scenario: TC042 - Modifying one validity row of multi-period ICD Code 00 does not alter sibling validity row
    Given Office Manager is on Master ICD Code Search page
    Then Updating Master ICD "00" row "10/01/2002" should not alter sibling row "10/01/2004" and should restore cleanly

  # ==================== 6. Negative & Boundary Validations on Modify (TC043 - TC050) ====================

  @Negative @High @MICD_TC043
  Scenario: TC043 - ICD Diagnosis Identifier field is read-only or locked against primary-key tampering
    Given Office Manager is on Master ICD Code Search page
    When User opens Modify Master ICD page for "00" row "10/01/2002"
    Then Master ICD Identifier field should be read-only or disabled as primary key

  @Negative @High @MICD_TC044
  Scenario Outline: TC044 - Mandatory field validations block Save Registry Changes when <missingField> is blank
    Given Office Manager is on Master ICD Code Search page
    When User opens Modify Master ICD page for "00" row "10/01/2002"
    And User leaves mandatory Master ICD field "<missingField>" blank and clicks Save Registry Changes
    Then Master ICD Save Registry Changes should be blocked with inline required-field validation error

    Examples:
      | missingField         |
      | Clinical Description |
      | Effective From       |
      | Effective To         |
      | All Blank            |

  @Negative @Medium @MICD_TC045
  Scenario: TC045 - Whitespace-only Clinical Terminology Description is rejected cleanly on Modify Master ICD
    Given Office Manager is on Master ICD Code Search page
    When User opens Modify Master ICD page for "00" row "10/01/2002"
    And User enters whitespace-only Master ICD Description and clicks Save Registry Changes
    Then Master ICD Save Registry Changes should block whitespace-only Description with inline validation error

  @Negative @High @MICD_TC046
  Scenario: TC046 - Reversed date range Effective From greater than Effective To is rejected on Modify Master ICD
    Given Office Manager is on Master ICD Code Search page
    When User opens Modify Master ICD page for "00" row "10/01/2002"
    And User enters reversed Master ICD dates Effective From "05/15/2027" and Effective To "12/01/2026" and clicks Save Registry Changes
    Then Master ICD Save Registry Changes should reject the reversed date range without reporting Success

  @Negative @High @MICD_TC047
  Scenario Outline: TC047 - Malformed date <malformedDate> in Effective From and To is handled cleanly
    Given Office Manager is on Master ICD Code Search page
    When User opens Modify Master ICD page for "00" row "10/01/2002"
    And User enters malformed Master ICD date "<malformedDate>" in Effective From and Effective To
    Then Master ICD DatePicker should reject or clear malformed date "<malformedDate>" without crashing

    Examples:
      | malformedDate |
      | 99/99/2026    |
      | 02/30/2026    |
      | abc/def/ghij  |

  @Edge @High @MICD_TC048 @MICD_TC049
  Scenario: TC048_TC049 - Description 1000-character limit live counter plus multiline and Arabic Unicode support
    Given Office Manager is on Master ICD Code Search page
    Then Master ICD Modify Description should enforce 1000-char counter boundaries and persist multiline Arabic text cleanly

  @Edge @High @MICD_TC050
  Scenario: TC050 - Rapid double-click on Save Registry Changes is idempotent without duplicate rows or HTTP 500
    Given Office Manager is on Master ICD Code Search page
    Then Rapid double-click on Save Registry Changes for Master ICD "00" row "10/01/2002" should save once cleanly and restore original

  # ==================== 7. Browser Navigation & Responsive Layout (TC051 - TC052) ====================

  @Edge @Low @MICD_TC051 @MICD_TC052
  Scenario: TC051_TC052 - Browser Refresh, Back Forward navigation, and responsive viewports remain stable
    Given Office Manager is on Master ICD Code Search page
    Then Master ICD Search and Modify pages should remain stable on browser Refresh and Back Forward navigation
    And Master ICD Search and Modify pages should render cleanly across 1920x1080, 1366x768, and 1024x768 viewports
