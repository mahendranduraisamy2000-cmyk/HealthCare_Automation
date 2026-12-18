@PaymentRecords
Feature: Billing Details - Payment Records End-to-End Automation Suite (SPR-001 to SPR-050)
  Verify Payment Records page load, default filters, patient name & ID search,
  provider filtering, date range & Entry Date/DOS switching, reset, grid column integrity,
  row/header selection, pagination, navigation, server failure handling, and apply payment workflows.

  Background:
    Given Staff user logs into Search Payment Records module with configured credentials

  @SPR-001 @Positive @High
  Scenario: SPR-001 Verify page opens successfully
    When User navigates to Billing Details Search Payment Records page
    Then Search Payment Records page should display all search fields and action buttons

  @SPR-002 @Positive @Medium
  Scenario: SPR-002 Verify default filter values
    When User navigates to Billing Details Search Payment Records page
    Then Default Search Payment Records filters should show ALL provider Entry Date selected and default dates

  @SPR-003 @Positive @High
  Scenario: SPR-003 Search patient using a valid patient name
    When User navigates to Billing Details Search Payment Records page
    And User searches payment records using an existing valid patient name
    Then Payment search results should display only records matching that patient name

  @SPR-004 @Positive @Medium
  Scenario: SPR-004 Search using a partial patient name
    When User navigates to Billing Details Search Payment Records page
    And User searches payment records using a partial patient name
    Then Payment search results should display only records matching the partial patient name

  @SPR-005 @Positive @Low
  Scenario: SPR-005 Search using a patient name with leading and trailing spaces
    When User navigates to Billing Details Search Payment Records page
    And User searches payment records using a valid patient name padded with leading and trailing spaces
    Then Payment search results should trim spaces and display only records matching that patient name

  @SPR-006 @Negative @Medium
  Scenario: SPR-006 Search with a non-existing patient name
    When User navigates to Billing Details Search Payment Records page
    And User searches payment records with non-existing patient name "ZZZ_TestPatient_999"
    Then Payment search should return zero records and no-results message

  @SPR-007 @Negative @Medium
  Scenario: SPR-007 Search with special characters in patient name
    When User navigates to Billing Details Search Payment Records page
    And User searches payment records with patient name "!@#$%^&*()"
    Then Payment search should safely validate or return zero unrelated records

  @SPR-008 @Negative @Critical
  Scenario: SPR-008 Search with script or SQL-like input
    When User navigates to Billing Details Search Payment Records page
    And User searches payment records with injection payload "' OR '1'='1; <script>alert(1)</script>"
    Then Payment search should treat payload as data without returning unauthorized records

  @SPR-009 @Positive @High
  Scenario: SPR-009 Open patient selector using Search Patient
    When User navigates to Billing Details Search Payment Records page
    And User clicks Search Patient button on Search Payment Records
    Then Patient selection page should open and allow selecting a patient

  @SPR-010 @Positive @High
  Scenario: SPR-010 Select a valid patient and search
    When User navigates to Billing Details Search Payment Records page
    And User selects an existing patient with unapplied payments via Search Patient and searches
    Then Selected Patient ID should be populated and results restricted to that patient

  @SPR-011 @Negative @Medium
  Scenario: SPR-011 Search without selecting a patient ID
    When User navigates to Billing Details Search Payment Records page
    And User leaves Patient ID blank and clicks Search on Search Payment Records
    Then Blank Patient ID search should execute cleanly without error or unintended patient filter

  @SPR-012 @Negative @Medium
  Scenario: SPR-012 Verify invalid or unavailable patient selection
    When User navigates to Billing Details Search Payment Records page
    And User searches an unavailable synthetic Patient ID in Search Patient selector
    Then Patient selector should show zero selectable records and a clear no-results message

  @SPR-013 @Positive @High
  Scenario: SPR-013 Search with the default ALL provider
    When User navigates to Billing Details Search Payment Records page
    And User searches payment records with default ALL provider
    Then Payment search results should return eligible unapplied records across providers

  @SPR-014 @Positive @High
  Scenario: SPR-014 Filter by a specific physician or provider
    When User navigates to Billing Details Search Payment Records page
    And User filters payment records by an existing provider with unapplied payments
    Then Payment search results should display only records for the selected provider

  @SPR-015 @Positive @Medium
  Scenario: SPR-015 Change provider filter between searches
    When User navigates to Billing Details Search Payment Records page
    And User searches payment records for Provider A and then switches to Provider B
    Then Second search results should contain only Provider B records with no stale Provider A rows

  @SPR-016 @Negative @Medium
  Scenario: SPR-016 Search with a provider having no unapplied payments
    When User navigates to Billing Details Search Payment Records page
    And User filters payment records by a provider with no unapplied payments
    Then Payment search should return zero records and no-results message

  @SPR-017 @Positive @High
  Scenario: SPR-017 Search using a valid date range
    When User navigates to Billing Details Search Payment Records page
    And User searches payment records for valid date range from one year ago to today
    Then All returned payment records should fall within the selected date range

  @SPR-018 @Positive @Medium
  Scenario: SPR-018 Search using the same From Date and End Date
    When User navigates to Billing Details Search Payment Records page
    And User searches payment records using the same From Date and End Date from an existing record
    Then Same-day payment search should execute without date-range error and show matching records

  @SPR-019 @Negative @Medium
  Scenario: SPR-019 Search using a range with no matching records
    When User navigates to Billing Details Search Payment Records page
    And User searches default payment records and then searches empty range "2005-01-01" to "2005-01-15"
    Then Payment search should clear stale rows and display zero records with no-results message

  @SPR-020 @Negative @High
  Scenario: SPR-020 Validate From Date later than End Date
    When User navigates to Billing Details Search Payment Records page
    And User searches payment records with From Date later than End Date
    Then Payment search should prevent inverted dates or display a clear date-range validation message

  @SPR-021 @Negative @Medium
  Scenario: SPR-021 Validate invalid date format or impossible date
    When User navigates to Billing Details Search Payment Records page
    And User types invalid date "32/15/2026" in From Date and clicks Search
    Then Invalid date should be rejected or cleared without crashing or storing invalid text

  @SPR-022 @Negative @Low
  Scenario: SPR-022 Verify future date range handling
    When User navigates to Billing Details Search Payment Records page
    And User searches payment records for future date range "2030-01-01" to "2030-01-31"
    Then Future date range search should return zero unrelated records or display validation

  @SPR-023 @Positive @High
  Scenario: SPR-023 Search by Entry Date
    When User navigates to Billing Details Search Payment Records page
    And User selects Entry Date basis and searches payment records
    Then Payment search should filter using Entry Date basis

  @SPR-024 @Positive @High
  Scenario: SPR-024 Search by DOS
    When User navigates to Billing Details Search Payment Records page
    And User selects DOS basis and searches payment records
    Then Payment search should filter using DOS basis

  @SPR-025 @Positive @High
  Scenario: SPR-025 Switch between Entry Date and DOS
    When User navigates to Billing Details Search Payment Records page
    And User searches by Entry Date and switches to DOS with the same date range
    Then Payment search should recalculate results using the newly selected date basis

  @SPR-026 @Positive @High
  Scenario: SPR-026 Reset all search filters
    When User navigates to Billing Details Search Payment Records page
    And User modifies Search Payment Records filters and clicks Reset
    Then All Search Payment Records filters should return to their default values

  @SPR-027 @Positive @Low
  Scenario: SPR-027 Click Reset when no filters have been changed
    When User navigates to Billing Details Search Payment Records page
    And User clicks Reset on default Search Payment Records page
    Then Default Search Payment Records filters should show ALL provider Entry Date selected and default dates

  @SPR-028 @Positive @High
  Scenario: SPR-028 Verify unapplied payment record columns
    When User navigates to Billing Details Search Payment Records page
    And User searches payment records with default ALL provider
    Then Payment results grid should display all 10 expected unapplied payment columns

  @SPR-029 @Positive @Critical
  Scenario: SPR-029 Verify only unapplied payment records are listed
    When User navigates to Billing Details Search Payment Records page
    And User searches payment records with default ALL provider
    Then Displayed payment records should contain only eligible unapplied payments

  @SPR-030 @Positive @High
  Scenario: SPR-030 Verify payment details displayed for each row
    When User navigates to Billing Details Search Payment Records page
    And User searches payment records with default ALL provider
    Then Each displayed payment row should match its source payment record details

  @SPR-031 @Positive @High
  Scenario: SPR-031 Select one payment record
    When User navigates to Billing Details Search Payment Records page
    And User searches payment records and selects 1 row
    Then Exactly 1 payment record row should be selected

  @SPR-032 @Positive @High
  Scenario: SPR-032 Select multiple payment records
    When User navigates to Billing Details Search Payment Records page
    And User searches payment records and selects 2 rows
    Then Exactly 2 payment record rows should be selected

  @SPR-033 @Positive @High
  Scenario: SPR-033 Select all records using header checkbox
    When User navigates to Billing Details Search Payment Records page
    And User searches payment records and clicks the header select-all checkbox
    Then All visible payment record rows on the page should be selected

  @SPR-034 @Positive @Medium
  Scenario: SPR-034 Deselect one row after selecting all
    When User navigates to Billing Details Search Payment Records page
    And User selects all visible payment records and unchecks the first row
    Then First payment row should be deselected while remaining rows stay selected with partial header state

  @SPR-035 @Negative @High
  Scenario: SPR-035 Click Apply Selected without selecting any record
    When User navigates to Billing Details Search Payment Records page
    And User searches payment records and clicks Apply Selected with zero rows selected
    Then System should block payment apply and display a selection required warning

  @SPR-043 @Negative @Critical
  Scenario: SPR-043 Handle server or network failure during application
    When User navigates to Billing Details Search Payment Records page
    And User simulates a server failure during Apply Selected on a valid payment record
    Then System should show an error without false success and keep the payment unapplied

  @SPR-044 @Positive @High
  Scenario: SPR-044 Navigate to the next results page
    When User navigates to Billing Details Search Payment Records page
    And User searches multi-page payment records and navigates to the next page
    Then Pagination should display page 2 with next page payment records

  @SPR-045 @Positive @Medium
  Scenario: SPR-045 Navigate to the previous results page
    When User navigates to Billing Details Search Payment Records page
    And User searches multi-page payment records navigates to page 2 and returns to page 1
    Then Pagination should return to page 1 and display page 1 payment records

  @SPR-046 @Negative @High
  Scenario: SPR-046 Verify selection behavior when changing pages
    When User navigates to Billing Details Search Payment Records page
    And User selects row 1 on page 1 and navigates to page 2
    Then Page 2 should not have unintended rows automatically checked

  @SPR-047 @Negative @Low
  Scenario: SPR-047 Navigate beyond the last page
    When User navigates to Billing Details Search Payment Records page
    And User navigates to the last page of payment search results
    Then Next pagination control should be disabled on the last page

  @SPR-048 @Positive @Medium
  Scenario: SPR-048 Use Go Back button
    When User navigates to Billing Details Search Payment Records page
    And User clicks Go Back on Search Payment Records page
    Then Application should return cleanly to the previous page without error

  @SPR-049 @Positive @High
  Scenario: SPR-049 Verify new search replaces previous results
    When User navigates to Billing Details Search Payment Records page
    And User searches payment records for Provider A and then switches to Provider B
    Then Second search results should contain only Provider B records with no stale Provider A rows

  @SPR-050 @Positive @High
  Scenario: SPR-050 Verify search with all optional filters blank or default
    When User navigates to Billing Details Search Payment Records page
    And User searches payment records with default ALL provider
    Then Payment search results should return eligible unapplied records across providers

  @SPR-036 @Positive @Critical
  Scenario: SPR-036 Apply one selected unapplied payment
    When User navigates to Billing Details Search Payment Records page
    And User applies 1 selected unapplied payment record
    Then Selected payment should be applied with confirmation and removed from unapplied list

  @SPR-037 @Positive @Critical
  Scenario: SPR-037 Apply multiple selected unapplied payments
    When User navigates to Billing Details Search Payment Records page
    And User applies 2 selected unapplied payment records
    Then Both selected payments should be applied and removed while unselected records remain

  @SPR-038 @Positive @Critical
  Scenario: SPR-038 Verify applied record is not available as unapplied after refresh
    When User navigates to Billing Details Search Payment Records page
    And User refreshes and searches again for the previously applied Copay ID
    Then Previously applied Copay ID should not appear in Unapplied Payment Records

  @SPR-039 @Negative @Critical
  Scenario: SPR-039 Prevent duplicate application on repeated click
    When User navigates to Billing Details Search Payment Records page
    And User rapidly double-clicks Apply Selected on a selected unapplied payment record
    Then Only a single payment apply request should be sent

  @SPR-040 @Negative @Critical
  Scenario: SPR-040 Handle payment becoming unavailable before apply
    When User navigates to Billing Details Search Payment Records page
    And User selects a payment already applied by concurrent Session B and clicks Apply Selected
    Then System should detect unavailable payment and prevent duplicate false success

  @SPR-041 @Positive @High
  Scenario: SPR-041 Verify selected and unselected records after applying
    When User navigates to Billing Details Search Payment Records page
    And User selects 1 of multiple unapplied payment records and clicks Apply Selected
    Then Selected payment should be removed while unselected payment remains available

  @SPR-042 @Positive @High
  Scenario: SPR-042 Verify success message after applying payment
    When User navigates to Billing Details Search Payment Records page
    And User applies 1 selected unapplied payment record
    Then Exact payment apply success notification should be displayed
