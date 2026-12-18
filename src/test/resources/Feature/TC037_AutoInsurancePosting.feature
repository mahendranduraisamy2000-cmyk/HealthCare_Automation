@AutoInsurancePosting
Feature: Auto Insurance Posting - Cheque Search, Selection, Calculations, Denials & Attachments

  As an authorized Office Manager
  I want to search primary or secondary insurance claims by cheque details and DOS range, verify line calculations, manage denials and attachments, and safeguard payment posting
  So that insurance cheque posting remains accurate and compliant

  # Safety: All 8 guarded scenarios (@Guarded: AIP-TC-052, 053, 055, 056, 057, 058, 059, 060)
  # are excluded from regular regression and are additionally runtime-guarded behind
  # -Daip.allowPosting=true plus -Daip.postingClaimId=<approved-isolated-synthetic-claim>.

  Background:
    Given User is logged in and opens Billing Details Auto Insurance Posting

  # ==========================================================================
  # NAVIGATION & INSURANCE TYPE (AIP-TC-001 to AIP-TC-003, AIP-TC-062)
  # ==========================================================================

  @AIP_TC_001 @AIP_TC_002 @AIP_TC_003 @Routine @Positive @High
  Scenario: AIP-TC-001 to AIP-TC-003 - Open Payment Posting and toggle Primary and Secondary Insurance exclusively
    Then Auto Insurance Posting form should be displayed
    And Auto Insurance Posting Primary Insurance should be selected exclusively by default
    When User selects Secondary Insurance on Auto Insurance Posting
    Then Auto Insurance Posting Secondary Insurance should be selected exclusively
    When User selects Primary Insurance on Auto Insurance Posting
    Then Auto Insurance Posting Primary Insurance should be selected exclusively by default

  @AIP_TC_062 @Routine @Positive @Medium
  Scenario: AIP-TC-062 - Click Back from untouched Auto Insurance Posting form
    When User clicks Back on untouched Auto Insurance Posting form
    Then Auto Insurance Posting should navigate back without unexpected error

  # ==========================================================================
  # CHEQUE NUMBER VALIDATIONS (AIP-TC-004 to AIP-TC-008, AIP-TC-063)
  # ==========================================================================

  @AIP_TC_004 @AIP_TC_005 @AIP_TC_006 @AIP_TC_007 @AIP_TC_008 @High
  Scenario Outline: <tcId> - Check No input validation (<description>)
    When User prepares valid Auto Insurance Posting baseline with Check No "<checkNo>"
    And User clicks Search Claims on Auto Insurance Posting
    Then Auto Insurance Posting Check No outcome should satisfy "<expectation>"

    Examples:
      | tcId       | description      | checkNo          | expectation        |
      | AIP-TC-004 | Unique numeric   | ${faker.checkNo} | retained           |
      | AIP-TC-005 | Blank Check No   |                  | required-error     |
      | AIP-TC-006 | Whitespace only  | ${spaces}        | required-error     |
      | AIP-TC-007 | Letters symbols  | CHK-AB#12        | safe-format        |
      | AIP-TC-008 | Very long 256ch  | ${long.256}      | max-length-capped  |

  @AIP_TC_063 @Routine @Positive @Medium
  Scenario: AIP-TC-063 - Paste numeric cheque number into Check No field
    When User pastes synthetic numeric cheque number into Auto Insurance Posting Check No
    Then Auto Insurance Posting Check No should retain the pasted digits accurately

  # ==========================================================================
  # CHEQUE AMOUNT VALIDATIONS (AIP-TC-009 to AIP-TC-016, AIP-TC-064 to AIP-TC-066)
  # ==========================================================================

  @AIP_TC_009 @AIP_TC_010 @AIP_TC_011 @AIP_TC_012 @AIP_TC_013 @AIP_TC_014 @AIP_TC_015 @AIP_TC_016 @AIP_TC_064 @AIP_TC_065 @AIP_TC_066 @High
  Scenario Outline: <tcId> - Cheque Amount validation (<description>)
    When User prepares valid Auto Insurance Posting baseline with Check Amount "<amount>"
    And User clicks Search Claims on Auto Insurance Posting
    Then Auto Insurance Posting Amount outcome should satisfy "<expectation>" for "<amount>"

    Examples:
      | tcId       | description        | amount       | expectation       |
      | AIP-TC-009 | Valid 100 EGP      | 100          | retained          |
      | AIP-TC-010 | Blank Amount       |              | required-error    |
      | AIP-TC-011 | Zero amount        | 0            | non-positive      |
      | AIP-TC-012 | Negative -1        | -1           | non-positive      |
      | AIP-TC-013 | Smallest cent 0.01 | 0.01         | retained          |
      | AIP-TC-014 | Precision 10.001   | 10.001       | safe-numeric      |
      | AIP-TC-015 | Non-numeric abc    | abc          | rejected-or-empty |
      | AIP-TC-016 | Large 999999999999 | 999999999999 | safe-numeric      |
      | AIP-TC-064 | Spaces only        | ${spaces}    | required-error    |
      | AIP-TC-065 | Decimal 100.50     | 100.50       | retained-decimal  |
      | AIP-TC-066 | Scientific 1e3     | 1e3          | safe-numeric      |

  # ==========================================================================
  # DATE VALIDATIONS (AIP-TC-017 to AIP-TC-025, AIP-TC-061)
  # ==========================================================================

  @AIP_TC_017 @AIP_TC_018 @AIP_TC_019 @AIP_TC_020 @AIP_TC_021 @High
  Scenario: AIP-TC-017 to AIP-TC-021 - Check Date and Deposit Date required and ordering checks
    When User prepares valid Auto Insurance Posting baseline with Check Date "today" and Deposit Date "today"
    Then Auto Insurance Posting Check Date and Deposit Date should retain "today"
    When User clears Auto Insurance Posting Check Date and clicks Search Claims
    Then Auto Insurance Posting should display required date validation "Enter Check Date"
    When User restores Auto Insurance Posting Check Date to "today", clears Deposit Date, and clicks Search Claims
    Then Auto Insurance Posting should display required date validation "Enter Deposit Date"
    When User sets Auto Insurance Posting Check Date to "today" and Deposit Date to "yesterday" and clicks Search Claims
    Then Auto Insurance Posting should handle deposit date before check date safely without posting

  @AIP_TC_022 @AIP_TC_024 @High
  Scenario: AIP-TC-022 & AIP-TC-024 - Valid DOS range and inclusive same-day DOS search
    When User prepares valid Auto Insurance Posting baseline with DOS From "01/01/2020" and DOS To "today"
    And User clicks Search Claims on Auto Insurance Posting
    Then Auto Insurance Posting should return matching claim line items
    When User sets Auto Insurance Posting same-day DOS from retrieved claim and clicks Search Claims
    Then Auto Insurance Posting same-day DOS search should complete cleanly without error

  @AIP_TC_023 @Routine @Negative @High
  Scenario: AIP-TC-023 - Reversed DOS range (From later than To) is rejected cleanly
    When User prepares valid Auto Insurance Posting baseline with DOS From "12/31/2026" and DOS To "01/01/2020"
    And User clicks Search Claims on Auto Insurance Posting
    Then Auto Insurance Posting reversed DOS range should be rejected with validation and zero rows

  @AIP_TC_025 @AIP_TC_061 @Routine @Negative @High
  Scenario: AIP-TC-025 & AIP-TC-061 - Required validation when DOS From Date or DOS To Date is cleared
    When User prepares valid Auto Insurance Posting baseline with DOS From "01/01/2020" and DOS To "today"
    And User clears Auto Insurance Posting DOS From Date and clicks Search Claims
    Then Auto Insurance Posting should display required date validation "Enter From Date"
    When User restores Auto Insurance Posting DOS From Date to "01/01/2020", clears To Date, and clicks Search Claims
    Then Auto Insurance Posting should display required date validation "Enter To Date"

  # ==========================================================================
  # SEARCH, FILTERS, DROPDOWNS & CLEAR (AIP-TC-026 to AIP-TC-033, AIP-TC-067 to AIP-TC-071)
  # ==========================================================================

  @AIP_TC_026 @AIP_TC_027 @AIP_TC_028 @AIP_TC_032 @AIP_TC_033 @High
  Scenario: AIP-TC-026, 027, 028, 032 & 033 - Valid search, known Claim Id, nonexistent Claim Id, Received filter, and Clear
    When User performs a valid Auto Insurance Posting search for wide DOS range
    Then Auto Insurance Posting should return matching claim line items
    When User searches Auto Insurance Posting with the first retrieved Claim Id
    Then Auto Insurance Posting should return only line items matching that Claim Id
    When User searches Auto Insurance Posting with a nonexistent synthetic Claim Id
    Then Auto Insurance Posting should return no unrelated claims
    When User searches Auto Insurance Posting with synthetic Received filter "QA-RCV"
    Then Auto Insurance Posting search should complete cleanly with zero payments posted
    When User clicks Clear on Auto Insurance Posting
    Then Auto Insurance Posting inputs and results should be reset

  @AIP_TC_067 @AIP_TC_068 @Routine @Negative @High
  Scenario: AIP-TC-067 & AIP-TC-068 - Alphabetic and whitespace-only Claim Id search handling
    When User prepares valid Auto Insurance Posting baseline and searches with Claim Id "ABCXYZ"
    Then Auto Insurance Posting should handle invalid Claim Id cleanly without server error
    When User prepares valid Auto Insurance Posting baseline and searches with Claim Id "${spaces}"
    Then Auto Insurance Posting should handle whitespace Claim Id cleanly without server error

  @AIP_TC_069 @Conditional @Edge @Medium
  Scenario: AIP-TC-069 - Repeat identical search twice without introducing duplicate rows
    When User performs a valid Auto Insurance Posting search for wide DOS range
    And User repeats the identical Auto Insurance Posting search
    Then Auto Insurance Posting repeated search should not introduce duplicate rows

  @AIP_TC_070 @AIP_TC_071 @Routine @Positive @Medium
  Scenario: AIP-TC-070 & AIP-TC-071 - Open and close Payor Id and Insurance dropdowns without error
    When User opens and closes Auto Insurance Posting Payor Id dropdown
    And User opens and closes Auto Insurance Posting Insurance dropdown
    Then Auto Insurance Posting dropdowns should open and close cleanly without error

  @AIP_TC_029 @AIP_TC_030 @AIP_TC_031 @Conditional @High
  Scenario: AIP-TC-029 to AIP-TC-031 - Filter by Payor Id, Insurance, and conflicting filters
    When User prepares valid Auto Insurance Posting baseline with Payor Id filter and clicks Search Claims
    Then Auto Insurance Posting search should complete cleanly with zero payments posted
    When User prepares valid Auto Insurance Posting baseline with Insurance filter and clicks Search Claims
    Then Auto Insurance Posting search should complete cleanly with zero payments posted
    When User combines Auto Insurance Posting Insurance filter with a nonexistent Claim Id and clicks Search Claims
    Then Auto Insurance Posting should return no unrelated claims

  # ==========================================================================
  # SELECTION & PAGINATION (AIP-TC-034 to AIP-TC-038, AIP-TC-072, AIP-TC-073)
  # ==========================================================================

  @AIP_TC_034 @AIP_TC_035 @AIP_TC_036 @AIP_TC_037 @AIP_TC_038 @Conditional @High
  Scenario: AIP-TC-034 to AIP-TC-038 - APP checkbox visibility, single/header toggle, pagination, and multi-line isolation
    When User performs a valid Auto Insurance Posting search for wide DOS range
    Then Auto Insurance Posting APP checkbox should be visible on row 1 and across pagination
    When User selects and deselects Auto Insurance Posting row 1 APP checkbox
    Then Auto Insurance Posting row 1 selection should toggle cleanly without affecting row 2
    When User toggles Auto Insurance Posting header APP checkbox on and off
    Then Auto Insurance Posting header APP toggle should update visible row selections cleanly
    When User selects Auto Insurance Posting row 1 and navigates to next page and back
    Then Auto Insurance Posting pagination should remain stable without selecting wrong rows

  @AIP_TC_072 @AIP_TC_073 @Conditional @High
  Scenario: AIP-TC-072 & AIP-TC-073 - Navigate to last available results page and back to first page
    When User performs a valid Auto Insurance Posting search for wide DOS range
    And User navigates to the last available Auto Insurance Posting results page
    Then Auto Insurance Posting last page row count should agree with pagination range
    When User navigates back to the first Auto Insurance Posting results page
    Then Auto Insurance Posting first page should load with APP controls visible

  # ==========================================================================
  # ROW FINANCIAL CALCULATIONS (AIP-TC-039 to AIP-TC-048, AIP-TC-074)
  # ==========================================================================

  @AIP_TC_039 @AIP_TC_040 @AIP_TC_041 @AIP_TC_042 @AIP_TC_043 @AIP_TC_044 @AIP_TC_045 @Conditional @High
  Scenario: AIP-TC-039 to AIP-TC-045 - Inline Allowed and Paid calculation boundaries without posting
    When User performs a valid Auto Insurance Posting search for wide DOS range
    Then Auto Insurance Posting inline calculations on row 1 should handle Allowed, full Paid, partial Paid, zero, negative, overpayment, and allowed above charges without posting

  @AIP_TC_046 @Conditional @Boundary @High
  Scenario: AIP-TC-046 - Inline decimal paid 0.01 exact cent arithmetic without posting
    When User performs a valid Auto Insurance Posting search for wide DOS range
    Then Auto Insurance Posting row 1 should retain exact decimal paid "0.01" without posting

  @AIP_TC_074 @Conditional @Negative @High
  Scenario: AIP-TC-074 - Reject alphabetic text in inline Paid field without posting
    When User performs a valid Auto Insurance Posting search for wide DOS range
    Then Auto Insurance Posting row 1 Paid field should reject alphabetic input "abc" cleanly without posting

  @AIP_TC_047 @AIP_TC_048 @Conditional @High
  Scenario: AIP-TC-047 & AIP-TC-048 - Allocate cheque 100 across two rows (40+60) and test excess allocation (101)
    When User performs a valid Auto Insurance Posting search with cheque amount "100"
    Then Auto Insurance Posting multi-row allocation of 40 and 60 across rows 1 and 2 and excess 101 should be handled safely without posting

  # ==========================================================================
  # DENIALS, COMMENTS & NON-GUARDED ATTACHMENT (AIP-TC-049 to AIP-TC-051, AIP-TC-054, AIP-TC-075)
  # ==========================================================================

  @AIP_TC_049 @AIP_TC_050 @AIP_TC_054 @Conditional @Medium
  Scenario: AIP-TC-049, AIP-TC-050 & AIP-TC-054 - Denial code, status selection, invalid denial code, and staff comments
    When User performs a valid Auto Insurance Posting search for wide DOS range
    And User sets Auto Insurance Posting row 1 denial code "CO45", selects a denial status, and enters staff comments
    Then Auto Insurance Posting denial fields and staff comments should retain entered values safely
    When User enters invalid denial code "INVALID-999" on Auto Insurance Posting row 1
    Then Auto Insurance Posting should handle invalid denial code without crash or posting

  @AIP_TC_075 @Routine @Edge @Medium
  Scenario: AIP-TC-075 - Enter multiline staff comments without submitting
    When User enters multiline synthetic staff comments on Auto Insurance Posting
    Then Auto Insurance Posting multiline staff comments should remain readable without error

  @AIP_TC_051 @Conditional @Positive @Medium
  Scenario: AIP-TC-051 - Open Attach modal and close without uploading a file
    When User performs a valid Auto Insurance Posting search for wide DOS range
    And User opens and closes Auto Insurance Posting row 1 Attach modal without uploading a file
    Then Auto Insurance Posting Attach modal should close cleanly with no attachment added

  # ==========================================================================
  # GUARDED WRITE / UPLOAD / POSTING SCENARIOS (8 cases: AIP-TC-052, 053, 055, 056, 057, 058, 059, 060)
  # Excluded from regular regression AND runtime-guarded against accidental execution.
  # ==========================================================================

  @AIP_TC_052 @AIP_TC_053 @Guarded @High
  Scenario: AIP-TC-052 & AIP-TC-053 - Guarded synthetic PDF upload and unsupported EXE rejection on approved isolated claim
    When User verifies guarded execution prerequisites for Auto Insurance Posting
    And User searches the approved isolated Auto Insurance Posting claim
    And User uploads a harmless synthetic PDF in Auto Insurance Posting row 1 Attach modal
    Then Auto Insurance Posting attachment upload should complete safely without crash
    When User attempts to upload an unsupported ".exe" file in Auto Insurance Posting row 1 Attach modal
    Then Auto Insurance Posting should reject or safely handle the unsupported executable file

  @AIP_TC_055 @AIP_TC_059 @Guarded @High
  Scenario: AIP-TC-055 & AIP-TC-059 - Guarded Apply without selected line and Cancel with unsaved edits persist zero payments
    When User verifies guarded execution prerequisites for Auto Insurance Posting
    And User searches the approved isolated Auto Insurance Posting claim
    And User edits row 1 Paid amount to "10" without selecting any APP checkbox
    Then Auto Insurance Posting should not persist any payment when Apply Payments is clicked without selection or when cancelling

  @AIP_TC_056 @AIP_TC_057 @AIP_TC_058 @AIP_TC_060 @Guarded @High
  Scenario Outline: <tcId> - Guarded payment posting (<kind>) on approved isolated synthetic claim
    When User executes guarded Auto Insurance Posting "<kind>" on the approved isolated synthetic claim
    Then guarded Auto Insurance Posting "<kind>" should reconcile with at most one financial transaction

    Examples:
      | tcId       | kind          |
      | AIP-TC-056 | full          |
      | AIP-TC-057 | partial       |
      | AIP-TC-058 | double-click  |
      | AIP-TC-060 | retry-guard   |
