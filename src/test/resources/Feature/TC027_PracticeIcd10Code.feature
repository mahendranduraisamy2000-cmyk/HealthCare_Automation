@PracticeIcd10Code
Feature: Practice ICD-10 Code Maintenance End-to-End Automation Suite (ICD10-P01 to ICD10-P16, ICD10-N01 to ICD10-N20)

  Background:
    Given Staff user logs into Practice ICD-10 Code module with configured credentials

  # ==================== Positive Scenarios (ICD10-P01 to ICD10-P16) ====================

  @ICD10-P01 @Positive @High
  Scenario: ICD10-P01 Open ICD-10 create page
    When User opens Practice ICD-10 Code create page
    Then Practice ICD-10 Code create page should display all required fields and actions

  @ICD10-P02 @Positive @High
  Scenario: ICD10-P02 Fetch description using valid base ICD code
    When User opens Practice ICD-10 Code create page
    And User looks up base ICD-10 code "D003" on create page
    Then Practice ICD-10 description should be auto-fetched and populated for base code "D003"

  @ICD10-P03 @Positive @High
  Scenario: ICD10-P03 Enter a new practice ICD code
    When User opens Practice ICD-10 Code create page
    And User enters new Practice ICD-10 code "D003-NEW"
    Then Practice ICD-10 code field should display "D003-NEW"

  @ICD10-P04 @Positive @High
  Scenario: ICD10-P04 Enter description
    When User opens Practice ICD-10 Code create page
    And User enters Practice ICD-10 description "To test Density of blood"
    Then Practice ICD-10 description field should display "To test Density of blood"

  @ICD10-P05 @Positive @High
  Scenario: ICD10-P05 Select Effective From date
    When User opens Practice ICD-10 Code create page
    And User selects Practice ICD-10 Effective From date "2026-01-01"
    Then Practice ICD-10 Effective From field should display "01/01/2026"

  @ICD10-P06 @Positive @High
  Scenario: ICD10-P06 Select Effective To date
    When User opens Practice ICD-10 Code create page
    And User selects Practice ICD-10 Effective From date "2026-01-01"
    And User selects Practice ICD-10 Effective To date "2027-12-31"
    Then Practice ICD-10 Effective To field should display "12/31/2027"

  @ICD10-P07 @Positive @Critical
  Scenario: ICD10-P07 Submit with all valid mandatory details
    When User opens Practice ICD-10 Code create page
    And User creates a valid Practice ICD-10 Code from "2026-01-01" to "2027-12-31" with base code "D003"
    Then Practice ICD-10 Code submission should succeed with confirmation feedback

  @ICD10-P08 @Positive @Critical
  Scenario: ICD10-P08 Verify saved record through search
    When User opens Practice ICD-10 Code create page
    And User creates a valid Practice ICD-10 Code from "2026-01-01" to "2027-12-31" with base code "D003"
    Then Practice ICD-10 Code submission should succeed with confirmation feedback
    And Newly saved Practice ICD-10 Code should be found via Search Practice ICD-10 Code

  @ICD10-P09 @Positive @High
  Scenario: ICD10-P09 Search by exact ICD code
    When User ensures exact Practice ICD-10 record "A09" is searchable
    And User opens Practice ICD-10 Code search page
    And User searches Practice ICD-10 Code for "A09"
    Then Practice ICD-10 search results should contain exact code "A09"

  @ICD10-P10 @Positive @Medium
  Scenario: ICD10-P10 Search by partial code if supported
    When User opens Practice ICD-10 Code search page
    And User searches Practice ICD-10 Code for "A0"
    Then Practice ICD-10 partial search should return matching records or clear empty state without error

  @ICD10-P11 @Positive @Medium
  Scenario: ICD10-P11 Clear search criteria
    When User opens Practice ICD-10 Code search page
    And User enters search criteria "A09" and "Density" on Practice ICD-10 search page
    And User clicks Clear on Practice ICD-10 page
    Then Practice ICD-10 search criteria fields should be reset to empty

  @ICD10-P12 @Positive @High
  Scenario: ICD10-P12 Close create panel without saving
    When User opens Practice ICD-10 Code create page
    And User enters unsaved synthetic Practice ICD-10 details and navigates back without submitting
    Then User should leave Practice ICD-10 create page cleanly without saving

  @ICD10-P13 @Positive @Medium
  Scenario: ICD10-P13 Verify date picker month and year navigation
    When User opens Practice ICD-10 Code create page
    And User selects Practice ICD-10 Effective From date "2026-01-01"
    And User selects Practice ICD-10 Effective To date "2027-12-31"
    Then Practice ICD-10 Effective From field should display "01/01/2026"
    And Practice ICD-10 Effective To field should display "12/31/2027"

  @ICD10-P14 @Positive @Medium
  Scenario: ICD10-P14 Select a leap-year date
    When User opens Practice ICD-10 Code create page
    And User selects Practice ICD-10 Effective To date "2028-02-29"
    Then Practice ICD-10 Effective To field should display "02/29/2028"

  @ICD10-P15 @Positive @Medium
  Scenario: ICD10-P15 Verify boundary date at month end
    When User opens Practice ICD-10 Code create page
    And User selects Practice ICD-10 Effective To date "2027-12-31"
    Then Practice ICD-10 Effective To field should display "12/31/2027"

  @ICD10-P16 @Positive @High
  Scenario: ICD10-P16 Verify data persists after successful save
    When User opens Practice ICD-10 Code create page
    And User creates a valid Practice ICD-10 Code from "2026-01-01" to "2027-12-31" with base code "D003"
    Then Practice ICD-10 Code submission should succeed with confirmation feedback
    And Saved Practice ICD-10 Code in search results should match submitted code description and dates "01/01/2026" to "12/31/2027"

  # ==================== Negative Scenarios (ICD10-N01 to ICD10-N20) ====================

  @ICD10-N01 @Negative @Critical
  Scenario: ICD10-N01 Submit with base ICD code empty
    When User opens Practice ICD-10 Code create page
    And User submits Practice ICD-10 Code with blank base ICD code and valid other details
    Then Practice ICD-10 submission should be blocked when base ICD code is empty

  @ICD10-N02 @Negative @Critical
  Scenario: ICD10-N02 Submit with practice ICD code empty
    When User opens Practice ICD-10 Code create page
    And User submits Practice ICD-10 Code with blank practice ICD code
    Then Practice ICD-10 submission should be blocked with required field validation

  @ICD10-N03 @Negative @High
  Scenario: ICD10-N03 Submit with description empty
    When User opens Practice ICD-10 Code create page
    And User submits Practice ICD-10 Code with blank description
    Then Practice ICD-10 submission should be blocked with required field validation

  @ICD10-N04 @Negative @High
  Scenario: ICD10-N04 Submit with Effective From empty
    When User opens Practice ICD-10 Code create page
    And User submits Practice ICD-10 Code with blank Effective From date
    Then Practice ICD-10 submission should be blocked with required field validation

  @ICD10-N05 @Negative @High
  Scenario: ICD10-N05 Submit with Effective To empty
    When User opens Practice ICD-10 Code create page
    And User submits Practice ICD-10 Code with blank Effective To date
    Then Practice ICD-10 submission should be blocked with required field validation

  @ICD10-N06 @Negative @High
  Scenario: ICD10-N06 Enter invalid base ICD code
    When User opens Practice ICD-10 Code create page
    And User looks up base ICD-10 code "ZZZZ999" on create page
    Then Invalid base ICD-10 lookup should leave description empty and notify user clearly

  @ICD10-N07 @Negative @High
  Scenario: ICD10-N07 Enter invalid practice ICD code format
    When User opens Practice ICD-10 Code create page
    And User submits Practice ICD-10 Code with invalid code format "@@@###"
    Then Practice ICD-10 submission with invalid code format should be rejected

  @ICD10-N08 @Negative @Critical
  Scenario: ICD10-N08 Enter duplicate practice ICD code
    When User opens Practice ICD-10 Code create page
    And User creates a valid Practice ICD-10 Code from "2026-01-01" to "2027-12-31" with base code "D003"
    And User attempts to submit the exact same Practice ICD-10 Code again
    Then Duplicate Practice ICD-10 Code submission should be prevented with a clear duplicate warning

  @ICD10-N09 @Negative @High
  Scenario: ICD10-N09 Enter only spaces in practice ICD code
    When User opens Practice ICD-10 Code create page
    And User submits Practice ICD-10 Code with whitespace-only practice code "   "
    Then Practice ICD-10 submission should be blocked for whitespace-only practice code

  @ICD10-N10 @Negative @Medium
  Scenario: ICD10-N10 Enter only spaces in description
    When User opens Practice ICD-10 Code create page
    And User submits Practice ICD-10 Code with whitespace-only description "   "
    Then Practice ICD-10 submission should be blocked for whitespace-only description

  @ICD10-N11 @Negative @Critical
  Scenario: ICD10-N11 Effective To earlier than Effective From
    When User opens Practice ICD-10 Code create page
    And User submits Practice ICD-10 Code with Effective From "2027-12-31" and Effective To "2026-01-01"
    Then Practice ICD-10 submission with inverted effective date range should be rejected

  @ICD10-N12 @Negative @Medium
  Scenario: ICD10-N12 Effective From equals Effective To
    When User opens Practice ICD-10 Code create page
    And User submits Practice ICD-10 Code with Effective From "2026-01-01" and Effective To "2026-01-01"
    Then Practice ICD-10 same-day effective date range should be handled consistently without error

  @ICD10-N13 @Negative @High
  Scenario: ICD10-N13 Enter malformed date manually
    When User opens Practice ICD-10 Code create page
    And User types malformed date "32/13/2026" into Practice ICD-10 Effective From
    Then Practice ICD-10 Effective From should reject malformed date "32/13/2026"

  @ICD10-N14 @Negative @Medium
  Scenario: ICD10-N14 Enter description beyond maximum length
    When User opens Practice ICD-10 Code create page
    And User enters Practice ICD-10 description exceeding maximum length 1024
    Then Practice ICD-10 description field should enforce maximum length limit

  @ICD10-N15 @Negative @Medium
  Scenario: ICD10-N15 Search using nonexistent ICD code
    When User opens Practice ICD-10 Code search page
    And User searches Practice ICD-10 Code for "ZZZZ999"
    Then Practice ICD-10 search should display zero matching records safely

  @ICD10-N16 @Negative @Medium
  Scenario: ICD10-N16 Click Search Again with empty search field
    When User opens Practice ICD-10 Code search page
    And User searches Practice ICD-10 Code for ""
    Then Practice ICD-10 empty search should execute safely without application error

  @ICD10-N17 @Negative @Low
  Scenario: ICD10-N17 Click Clear when fields are already empty
    When User opens Practice ICD-10 Code search page
    And User clicks Clear on Practice ICD-10 page
    Then Practice ICD-10 search criteria fields should be reset to empty

  @ICD10-N18 @Negative @High
  Scenario: ICD10-N18 Close panel and verify unsaved data is not persisted
    When User opens Practice ICD-10 Code create page
    And User enters unsaved synthetic Practice ICD-10 details and navigates back without submitting
    Then Unsaved Practice ICD-10 Code should not exist in Search Practice ICD-10 Code

  @ICD10-N19 @Negative @Critical
  Scenario: ICD10-N19 Double-click Final Submission
    When User opens Practice ICD-10 Code create page
    And User double-clicks Final Submission for a valid unique Practice ICD-10 Code
    Then Search Practice ICD-10 Code should contain at most one record for the submitted code

  @ICD10-N20 @Negative @High
  Scenario: ICD10-N20 Verify application behavior on session expiry during submission
    When User opens Practice ICD-10 Code create page
    And User session expires during Practice ICD-10 submission
    Then Practice ICD-10 should enforce session policy and not silently save unsaved data
