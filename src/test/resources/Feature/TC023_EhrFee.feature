@EhrFee
Feature: EHR Fee - Select Patient, Invoice Billing, Discounts, Save & Print

  As an authorized Billing Specialist
  I want to search and select patients under Billing Details > EHR Fee, review EHR001 invoices, apply valid discounts, save changes, and print accurate PDF invoices
  So that patient billing and printed statements stay accurate and HIPAA-compliant

  # ==========================================================================
  # NAVIGATION & ACCESS (EHR-TC-001 to EHR-TC-003, EHR-TC-020)
  # ==========================================================================

  @EHR-TC-001 @EHR-TC-020 @Navigation @High
  Scenario: EHR-TC-001 & EHR-TC-020 - Open EHR Fee and verify default search mode
    Given User is logged in and navigates to Billing Details EHR Fee
    Then EHR Fee Select Patient page should open in EHR Fee context
    And EHR Fee default search mode should display Order By "Last Name" and a valid Select By option

  @EHR-TC-002 @Navigation @High
  Scenario: EHR-TC-002 - Cancel patient selection returns to previous screen
    Given User is logged in and navigates to Billing Details EHR Fee
    When User clicks Cancel on EHR Fee Select Patient page
    Then User should navigate away from EHR Fee Select Patient page

  @EHR-TC-003 @Navigation @High
  Scenario: EHR-TC-003 - Unauthenticated direct access to EHR Fee enforces login
    Given User navigates directly to EHR Fee Select Patient URL without authentication
    Then User should be redirected to the login page from EHR Fee

  # ==========================================================================
  # PATIENT SEARCH (EHR-TC-004 to EHR-TC-024)
  # ==========================================================================

  @EHR-TC-004 @EHR-TC-005 @EHR-TC-006 @EHR-TC-007 @EHR-TC-008 @EHR-TC-010 @PatientSearch @High
  Scenario Outline: <tcId> - Search EHR Fee patient by <criterion>
    Given User is logged in and navigates to Billing Details EHR Fee
    When User enters EHR Fee search criterion "<criterion>" with value "<value>"
    And User clicks Search on EHR Fee Select Patient page
    Then EHR Fee search results should include patient ID "${searchPatient.patientId}"

    Examples:
      | tcId       | criterion   | value                       |
      | EHR-TC-004 | Patient ID  | ${searchPatient.patientId}  |
      | EHR-TC-005 | National ID | ${searchPatient.nationalId} |
      | EHR-TC-006 | First Name  | ${searchPatient.firstName}  |
      | EHR-TC-007 | Last Name   | ${searchPatient.lastName}   |
      | EHR-TC-008 | Username    | ${searchPatient.username}   |
      | EHR-TC-010 | DOB         | ${searchPatient.dob}        |

  @EHR-TC-009 @EHR-TC-011 @EHR-TC-012 @PatientSearch @High
  Scenario: EHR-TC-009, EHR-TC-011 & EHR-TC-012 - Combined, conflicting, and external MRN search
    Given User is logged in and navigates to Billing Details EHR Fee
    When User enters EHR Fee search criterion "Patient ID" with value "${searchPatient.patientId}"
    And User enters EHR Fee search criterion "First Name" with value "${searchPatient.firstName}"
    And User clicks Search on EHR Fee Select Patient page
    Then EHR Fee search results should include patient ID "${searchPatient.patientId}"
    When User clicks Clear on EHR Fee Select Patient page
    And User enters EHR Fee search criterion "Patient ID" with value "${searchPatient.patientId}"
    And User enters EHR Fee search criterion "Last Name" with value "${faker.unrelatedLastName}"
    And User clicks Search on EHR Fee Select Patient page
    Then EHR Fee search should return no matching patient records
    When User clicks Clear on EHR Fee Select Patient page
    And User enters EHR Fee search criterion "Ext Med Rec No" with value "${faker.mrn}"
    And User clicks Search on EHR Fee Select Patient page
    Then EHR Fee search should complete cleanly without application error

  @EHR-TC-013 @EHR-TC-014 @EHR-TC-015 @EHR-TC-016 @PatientSearch @High
  Scenario: EHR-TC-013 to EHR-TC-016 - Unknown ID, empty search, whitespace, and special characters
    Given User is logged in and navigates to Billing Details EHR Fee
    When User enters EHR Fee search criterion "Patient ID" with value "${faker.unknownPatientId}"
    And User clicks Search on EHR Fee Select Patient page
    Then EHR Fee search should return no matching patient records
    When User clicks Clear on EHR Fee Select Patient page
    And User clicks Search on EHR Fee Select Patient page
    Then EHR Fee search should complete cleanly without application error
    When User clicks Clear on EHR Fee Select Patient page
    And User enters EHR Fee search criterion "First Name" with value "  ${searchPatient.firstName}  "
    And User clicks Search on EHR Fee Select Patient page
    Then EHR Fee search should complete cleanly without application error
    When User clicks Clear on EHR Fee Select Patient page
    And User enters EHR Fee search criterion "First Name" with value "O'Brien-Test!"
    And User clicks Search on EHR Fee Select Patient page
    Then EHR Fee search should complete cleanly without application error

  @EHR-TC-017 @EHR-TC-018 @EHR-TC-019 @EHR-TC-021 @PatientSearch @High
  Scenario: EHR-TC-017, EHR-TC-018, EHR-TC-019 & EHR-TC-021 - Order By, Regular Search, Statement, and Clear
    Given User is logged in and navigates to Billing Details EHR Fee
    When User verifies all EHR Fee Order By options with patient ID "${searchPatient.patientId}"
    And User selects EHR Fee Select By mode "Regular Search" and searches patient ID "${searchPatient.patientId}"
    Then EHR Fee search results should include patient ID "${searchPatient.patientId}"
    When User selects EHR Fee Select By mode "Statement" and searches patient ID "${searchPatient.patientId}"
    Then EHR Fee search should complete cleanly without application error
    When User clicks Clear on EHR Fee Select Patient page
    Then EHR Fee search criteria fields should be reset to blank

  @EHR-TC-022 @EHR-TC-023 @EHR-TC-024 @PatientSearch @Medium
  Scenario: EHR-TC-022, EHR-TC-023 & EHR-TC-024 - Sports Type, Club filter, and New patient navigation
    Given User is logged in and navigates to Billing Details EHR Fee
    Then EHR Fee Club dropdown should be disabled before selecting a Sports Type
    When User selects EHR Fee Sports Type "${searchPatient.sport}" and searches
    Then EHR Fee search should complete cleanly without application error
    When User selects the first available EHR Fee Club or Team Name and searches
    Then EHR Fee search should complete cleanly without application error
    When User clicks New patient on EHR Fee Select Patient page
    Then EHR Fee New patient registration workflow should open without saving

  # ==========================================================================
  # PATIENT SELECTION (EHR-TC-025 to EHR-TC-027)
  # ==========================================================================

  @EHR-TC-025 @EHR-TC-026 @EHR-TC-027 @PatientSelection @Critical
  Scenario: EHR-TC-025 to EHR-TC-027 - Select patient, verify context, and switch patient without stale data
    Given User is logged in and navigates to Billing Details EHR Fee
    When User searches and selects EHR Fee patient ID "${searchPatient.patientId}"
    Then EHR Fee claim screen should display patient ID "${searchPatient.patientId}" with EHR001 selected
    When User clicks Search Patient on EHR Fee claim screen and selects patient ID "${searchPatient.secondPatientId}"
    Then EHR Fee claim screen should display patient ID "${searchPatient.secondPatientId}" with no stale context from "${searchPatient.patientId}"

  # ==========================================================================
  # INVOICE BILLING BASELINE (EHR-TC-028 to EHR-TC-034)
  # ==========================================================================

  @EHR-TC-028 @EHR-TC-029 @EHR-TC-030 @EHR-TC-031 @EHR-TC-032 @EHR-TC-033 @EHR-TC-034 @InvoiceBilling @Critical
  Scenario: EHR-TC-028 to EHR-TC-034 - Create EHR001 invoice and verify billing baseline via DataTable
    Given User is logged in and navigates to Billing Details EHR Fee
    When User searches, selects patient ID "${searchPatient.patientId}", and creates an EHR Visit Fee invoice
    Then EHR Fee Invoice Billing page should display the expected baseline details:
      | Field               | ExpectedValue              |
      | PatientId           | ${searchPatient.patientId} |
      | ServiceCode         | EHR001                     |
      | ServiceDescription  | EHR FEE                    |
      | Quantity            | 1                          |
      | Rate                | 30.00                      |
      | TotalRate           | 30.00                      |
      | TotalDiscount       | 0.00                       |
      | FinalInvoiceAmount  | 30.00                      |
      | BalanceDue          | 30.00                      |
    And EHR Fee Invoice Billing should satisfy quantity-rate consistency, balance formula, and EGP two-decimal precision

  # ==========================================================================
  # DISCOUNT CALCULATIONS & BOUNDARY VALIDATIONS (EHR-TC-035 to EHR-TC-047)
  # ==========================================================================

  @EHR-TC-035 @Discount @Critical
  Scenario: EHR-TC-035 - Apply 10 percent discount on 30 EGP invoice
    Given User is logged in on a fresh isolated EHR Fee invoice for patient ID "${searchPatient.patientId}"
    When User applies EHR Fee "percent" discount of "10"
    Then EHR Fee invoice totals should show discount "3.00", final amount "27.00", and balance due "27.00"

  @EHR-TC-036 @EHR-TC-037 @EHR-TC-038 @EHR-TC-043 @Discount @High
  Scenario Outline: <tcId> - Apply valid percentage discount boundary (<percent>%)
    Given User is logged in on a fresh isolated EHR Fee invoice for patient ID "${searchPatient.patientId}"
    When User applies EHR Fee "percent" discount of "<percent>"
    Then EHR Fee invoice totals should show discount "<expectedDiscount>", final amount "<expectedFinal>", and balance due "<expectedBalance>"

    Examples:
      | tcId       | percent | expectedDiscount | expectedFinal | expectedBalance |
      | EHR-TC-036 | 0       | 0.00             | 30.00         | 30.00           |
      | EHR-TC-037 | 50      | 15.00            | 15.00         | 15.00           |
      | EHR-TC-038 | 100     | 30.00            | 0.00          | 0.00            |
      | EHR-TC-043 | 12.5    | 3.75             | 26.25         | 26.25           |

  @EHR-TC-039 @EHR-TC-040 @EHR-TC-041 @EHR-TC-042 @Discount @Critical
  Scenario Outline: <tcId> - Negative and invalid percentage discount handling (<description>)
    Given User is logged in on a fresh isolated EHR Fee invoice for patient ID "${searchPatient.patientId}"
    When User applies EHR Fee "percent" discount of "<input>"
    Then EHR Fee invoice totals should remain non-negative and uncorrupted with expected final "<expectedFinal>"

    Examples:
      | tcId       | description     | input | expectedFinal |
      | EHR-TC-039 | Excessive 101%  | 101   | 0.00          |
      | EHR-TC-040 | Negative -10%   | -10   | 30.00         |
      | EHR-TC-041 | Blank input     |       | 30.00         |
      | EHR-TC-042 | Non-numeric abc | abc   | 30.00         |

  @EHR-TC-044 @EHR-TC-045 @Discount @Critical
  Scenario: EHR-TC-044 & EHR-TC-045 - Reapply same discount non-cumulatively and change applied discount
    Given User is logged in on a fresh isolated EHR Fee invoice for patient ID "${searchPatient.patientId}"
    When User applies EHR Fee "percent" discount of "10"
    And User applies EHR Fee "percent" discount of "10"
    Then EHR Fee invoice totals should show discount "3.00", final amount "27.00", and balance due "27.00"
    When User applies EHR Fee "percent" discount of "20"
    Then EHR Fee invoice totals should show discount "6.00", final amount "24.00", and balance due "24.00"

  @EHR-TC-046 @EHR-TC-047 @Discount @Critical
  Scenario: EHR-TC-046 & EHR-TC-047 - Fixed amount discount and fixed discount exceeding invoice
    Given User is logged in on a fresh isolated EHR Fee invoice for patient ID "${searchPatient.patientId}"
    When User applies EHR Fee "amount" discount of "5"
    Then EHR Fee invoice totals should show discount "5.00", final amount "25.00", and balance due "25.00"
    When User applies EHR Fee "amount" discount of "31"
    Then EHR Fee invoice totals should remain non-negative and uncorrupted with expected final "0.00"

  # ==========================================================================
  # SAVE & PERSISTENCE (EHR-TC-048 to EHR-TC-050)
  # ==========================================================================

  @EHR-TC-050 @Save @High
  Scenario: EHR-TC-050 - Navigate away with unsaved discount discards unsaved change
    Given User is logged in on a fresh isolated EHR Fee invoice for patient ID "${searchPatient.patientId}"
    When User applies EHR Fee "percent" discount of "10"
    And User navigates away from Invoice Billing without saving and reopens the same invoice
    Then EHR Fee invoice totals should show discount "0.00", final amount "30.00", and balance due "30.00"

  @EHR-TC-048 @EHR-TC-049 @Save @Critical
  Scenario: EHR-TC-048 & EHR-TC-049 - Save discounted invoice, verify persistence, and repeat Save safely
    Given User is logged in on a dedicated writable EHR Fee invoice for patient ID "${searchPatient.patientId}"
    When User applies EHR Fee "percent" discount of "10"
    And User clicks Save on EHR Fee Invoice Billing
    Then EHR Fee invoice save confirmation should be displayed
    When User reloads the same EHR Fee invoice
    Then EHR Fee invoice totals should show discount "3.00", final amount "27.00", and balance due "27.00"
    When User clicks Save on EHR Fee Invoice Billing
    Then EHR Fee invoice save confirmation should be displayed
    And EHR Fee invoice totals should show discount "3.00", final amount "27.00", and balance due "27.00"

  # ==========================================================================
  # PRINT INVOICE & KNOWN DEFECT (EHR-TC-051 to EHR-TC-056)
  # ==========================================================================

  @EHR-TC-051 @PrintInvoice @Critical @KnownDefect
  Scenario: EHR-TC-051 - Print invoice after applying 10 percent discount without separate Save (Known Defect)
    Given User is logged in on a fresh isolated EHR Fee invoice for patient ID "${searchPatient.patientId}"
    When User applies EHR Fee "percent" discount of "10"
    Then EHR Fee invoice totals should show discount "3.00", final amount "27.00", and balance due "27.00"
    When User prints the EHR Fee invoice without saving
    Then the generated EHR Fee PDF should reflect discount "3.00", final amount "27.00", and balance due "27.00"

  @EHR-TC-052 @PrintInvoice @Critical
  Scenario: EHR-TC-052 - Save then print discounted invoice reflects saved discount in PDF
    Given User is logged in on a dedicated writable EHR Fee invoice for patient ID "${searchPatient.patientId}"
    When User applies EHR Fee "percent" discount of "10"
    And User clicks Save on EHR Fee Invoice Billing
    And User prints the EHR Fee invoice
    Then the generated EHR Fee PDF should reflect discount "3.00", final amount "27.00", and balance due "27.00"

  @EHR-TC-053 @EHR-TC-054 @EHR-TC-055 @EHR-TC-056 @PrintInvoice @Critical
  Scenario: EHR-TC-053 to EHR-TC-056 - Print undiscounted invoice, verify PDF consistency, currency, and repeated print
    Given User is logged in on a fresh isolated EHR Fee invoice for patient ID "${searchPatient.patientId}"
    When User prints the EHR Fee invoice
    Then the generated EHR Fee PDF should reflect discount "0.00", final amount "30.00", and balance due "30.00"
    And the generated EHR Fee PDF should match the active Claim ID, patient ID "${searchPatient.patientId}", service "EHR001", and currency "EGP"
    When User prints the EHR Fee invoice a second time
    Then both printed EHR Fee PDFs should have identical totals and leave invoice UI unchanged at "30.00"

  # ==========================================================================
  # REGRESSION & SECURITY (EHR-TC-057, EHR-TC-059, EHR-TC-060)
  # ==========================================================================

  @EHR-TC-057 @EHR-TC-059 @Regression @Critical
  Scenario: EHR-TC-057 & EHR-TC-059 - Reopen EHR Fee after printing and verify no cross-patient data leakage
    Given User is logged in on a fresh isolated EHR Fee invoice for patient ID "${searchPatient.patientId}"
    When User prints the EHR Fee invoice
    And User returns to Billing Details EHR Fee and creates an invoice for patient ID "${searchPatient.secondPatientId}"
    Then EHR Fee Invoice Billing should belong strictly to patient ID "${searchPatient.secondPatientId}" with no data leakage from "${searchPatient.patientId}"

  @EHR-TC-060 @Regression @High
  Scenario: EHR-TC-060 - Session expiry during billing prevents unauthorized posting
    Given User is logged in on a fresh isolated EHR Fee invoice for patient ID "${searchPatient.patientId}"
    When User applies EHR Fee "percent" discount of "10"
    And User expires the active browser session on Invoice Billing
    Then refreshing EHR Fee Invoice Billing should enforce secure session re-authentication
