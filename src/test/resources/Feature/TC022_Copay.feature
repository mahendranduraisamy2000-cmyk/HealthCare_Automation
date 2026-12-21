@Copay @Regression
Feature: Billing Details - Patient Pay / CoPay
  As an authorized hospital billing staff user
  I want to search patients and record copay or other patient payments
  So that patient billing balances and payment records remain accurate

  Background:
    Given User launches the application login page
    When User enters valid staff credentials "${staff.username}" and "${staff.password}"
    And User clicks Authorized Login
    Then User should navigate to staff dashboard "${staff.displayName}"

  @CP001 @Smoke
  Scenario: Navigate to Patient Pay CoPay, wildcard search, select patient, and verify read-only Create Copay fields
    When User navigates to Billing Details Patient Pay CoPay page
    And User runs a wildcard search on Copay Select Patient page
    And User selects Copay patient ID "1000350462" from search results
    Then Create Copay page should open with read-only patient info for "1000350462" and "Ahad S Aasif"
    And Create Copay Amount field should be read-only with value "0.00"

  @CP004
  Scenario: Search by exact Patient ID on Copay Select Patient page
    When User navigates to Billing Details Patient Pay CoPay page
    And User searches Copay Select Patient by exact Patient ID "1000350462"
    Then Copay Select Patient results table should display patient ID "1000350462"

  @CP008 @Negative
  Scenario Outline: Search with non-existent Patient ID or special characters renders clean empty state without errors
    When User navigates to Billing Details Patient Pay CoPay page
    And User searches Copay Select Patient by exact Patient ID "<query>"
    Then Copay Select Patient should render a clean empty state without errors for "<query>"

    Examples:
      | query      |
      | 9999999999 |
      | @#$%       |

  @CP019
  Scenario: Clear resets search filters and restores Regular Search mode on Copay Select Patient page
    When User navigates to Billing Details Patient Pay CoPay page
    And User enters Copay Select Patient ID "1000350462" and selects search mode "Statement"
    And User clicks Clear on Copay Select Patient page
    Then Copay Select Patient filters should reset and "Regular Search" mode should be selected

  @CP023 @Smoke
  Scenario Outline: Submit valid Create Copay entries across payment types and modes
    When User navigates to Billing Details Patient Pay CoPay page
    And User searches and selects Copay patient ID "1000350462"
    And User enters Create Copay details with amount "<amount>", payment type "<payType>", mode "<mode>", file ref "<fileRef>", and remarks "<remarks>"
    And User submits the Create Copay form
    Then Create Copay submission should succeed

    Examples:
      | amount | payType | mode        | fileRef    | remarks              |
      | 150.00 | C       | Cash        | REF-CP-001 | Standard copay cash  |
      | 200.00 | O       | Credit Card | REF-CP-002 | Other payment card   |
      | 300.00 | B       | Check       | REF-CP-003 | Combined copay check |

  @CP025 @Negative
  Scenario: Rapid double-submit guard and browser back after Copay submission do not expose stale data or duplicate payments
    When User navigates to Billing Details Patient Pay CoPay page
    And User searches and selects Copay patient ID "1000350462"
    And User performs rapid double-submit on Create Copay and triggers browser back navigation
    Then Create Copay double-submit and browser back should not cause duplicate submissions, stale payment data, or server errors

  @CP028 @UI
  Scenario: Switching payment modes on Create Copay toggles mode-specific fields cleanly and clears stale values on reset or reopen
    When User navigates to Billing Details Patient Pay CoPay page
    And User searches and selects Copay patient ID "1000350462"
    Then Switching Create Copay payment modes between Cash, Credit Card, and Check for patient "1000350462" should toggle fields cleanly and leave no stale values after reset or reopen

  @CP029 @UI
  Scenario: Cancel and Reset on Create Copay isolate draft state when reopening the patient form
    When User navigates to Billing Details Patient Pay CoPay page
    And User searches and selects Copay patient ID "1000350462"
    Then Populating Create Copay draft fields, cancelling or resetting, and reopening patient "1000350462" should show a clean form without stale values

  @CP030 @Validation
  Scenario Outline: Verify Create Copay rejects or validates invalid Amount Paid inputs
    When User navigates to Billing Details Patient Pay CoPay page
    And User searches and selects Copay patient ID "1000350462"
    And User submits Create Copay with invalid Amount Paid "<invalidAmount>"
    Then Create Copay submission should be blocked or show validation errors for Amount Paid "<invalidAmount>"

    Examples:
      | invalidAmount |
      |               |
      | -100          |
      | abc           |

  @CP031 @Validation
  Scenario Outline: Verify Create Copay rejects zero amounts and enforces 2-decimal currency precision
    When User navigates to Billing Details Patient Pay CoPay page
    And User searches and selects Copay patient ID "1000350462"
    And User tests Create Copay Amount Paid boundary input "<boundaryAmount>"
    Then Create Copay should reject zero amount or enforce 2-decimal currency precision for "<boundaryAmount>"

    Examples:
      | boundaryAmount |
      | 0              |
      | 0.00           |
      | 125.999        |

  @CP032 @Security @Validation
  Scenario: Create Copay enforces maxlength and safely handles XSS and SQL-style payloads in File Ref and Remarks
    When User navigates to Billing Details Patient Pay CoPay page
    And User searches and selects Copay patient ID "1000350462"
    Then Create Copay File Ref and Remarks should enforce maxlength limits and safely handle XSS and SQL injection inputs

  @CP033 @UI
  Scenario: Submitting Amount Paid above and below displayed Copay Amount handles UI feedback cleanly without crashes
    When User navigates to Billing Details Patient Pay CoPay page
    And User searches and selects Copay patient ID "1000350462"
    Then Submitting Amount Paid above and below the displayed Copay Amount for patient "1000350462" should handle UI feedback cleanly without crashes or hangs

  @CP042
  Scenario: Verify Cancel on Create Copay discards draft values and returns to Select Patient
    When User navigates to Billing Details Patient Pay CoPay page
    And User searches and selects Copay patient ID "1000350462"
    And User enters draft Amount Paid "75.00" and Remarks "Draft copay cancel test" on Create Copay page
    And User clicks Cancel on Create Copay page
    Then User should return to Copay Select Patient page without saving

  @CP044
  Scenario: Clicking New patient on Copay Select Patient opens Patient Demographics with default values
    When User navigates to Billing Details Patient Pay CoPay page
    And User clicks New patient on Copay Select Patient page
    Then Copay Patient Demographics page should open with default field values

  @CP046
  Scenario: Toggling Coverage between Self, Insured, and Discount Card dynamically updates fields cleanly
    When User navigates to Billing Details Patient Pay CoPay page
    And User clicks New patient on Copay Select Patient page
    Then Toggling Copay Patient Demographics Coverage across Self, Insured, Discount Card, and back to Self should work cleanly without stale errors or layout breakage

  @CP050 @Validation
  Scenario: Submitting Copay Patient Demographics with missing mandatory fields displays validation errors
    When User navigates to Billing Details Patient Pay CoPay page
    And User clicks New patient on Copay Select Patient page
    And User clicks Submit on Copay Patient Demographics page without filling mandatory fields
    Then Copay Patient Demographics submission should be blocked with validation errors

  @CP054
  Scenario: Register a new Self patient from Copay Patient Demographics and open Create Copay for that patient
    When User navigates to Billing Details Patient Pay CoPay page
    And User clicks New patient on Copay Select Patient page
    And User registers a new Self patient on Copay Patient Demographics with unique details
    Then New Copay patient registration should succeed
    When User searches and selects the newly registered patient on Copay Select Patient page
    Then Create Copay page should open for the newly registered patient

  @CP055 @Validation @Negative
  Scenario: Duplicate Patient Registration with same National ID and User Name is blocked with clean validation
    When User navigates to Billing Details Patient Pay CoPay page
    And User clicks New patient on Copay Select Patient page
    And User registers a new Self patient on Copay Patient Demographics with unique details
    Then New Copay patient registration should succeed
    When User attempts to register a duplicate patient with the same National ID and User Name on Copay Patient Demographics
    Then Duplicate Copay patient registration should be blocked with a clean validation error

  @CP056 @Validation @Negative
  Scenario: Duplicate National ID and Mobile with a different User Name and Email is blocked independently
    When User navigates to Billing Details Patient Pay CoPay page
    And User clicks New patient on Copay Select Patient page
    And User registers a new Self patient on Copay Patient Demographics with unique details
    Then New Copay patient registration should succeed
    When User attempts to register a second patient reusing only National ID and Mobile with a new unique User Name and Email
    Then Duplicate National ID registration should be blocked independently with a clean validation error

  @CP057 @UI @Validation
  Scenario: Patient Demographics enforces length clamping and validates invalid email and short mobile inputs cleanly
    When User navigates to Billing Details Patient Pay CoPay page
    And User clicks New patient on Copay Select Patient page
    Then Copay Patient Demographics should clamp over-length inputs and reject invalid email and short mobile without layout breakage or server errors
