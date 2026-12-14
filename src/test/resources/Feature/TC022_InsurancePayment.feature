@InsurancePayment
Feature: Insurance Payment - Payment Line Item Posting

  As an authorized billing user
  I want to find patient or claim line items and post insurance or patient payments
  So that claim balances stay accurate

  # Scenarios tagged @Guarded post real payments and are excluded from normal runs.
  # They only run on purpose, with -Dip.allowPosting=true and -Dip.postingClaimId=<approved claim>.

  Background:
    Given User is logged in and opens Billing Details Insurance Payment

  # ---------------------------------------------------------------------------
  # Page & search
  # ---------------------------------------------------------------------------

  @IP_S01 @IP-TC-001 @High
  Scenario: IP-S01 - Open Insurance Payment
    Then Insurance Payment page should show the line item search and Post Payment sections

  @IP_S02 @IP-TC-002 @IP-TC-003 @IP-TC-044 @High
  Scenario Outline: IP-S02 - Patient name search (<case>)
    When User searches Insurance Payment by patient name "<firstName>" and "<lastName>" with padding "<padding>"
    Then Insurance Payment patient name search should be handled as "<expectation>"

    Examples:
      | case                         | firstName                  | lastName                  | padding | expectation         |
      | IP-TC-002 / IP-TC-044 valid  | ${searchPatient.firstName} | ${searchPatient.lastName} | no      | match-and-populate  |
      | IP-TC-003 padded name        | ${searchPatient.firstName} | ${searchPatient.lastName} | yes     | no-technical-error  |
      | IP-TC-003 hyphen apostrophe  | O'Brien-Test               | Smith-Jones               | no      | no-technical-error  |

  @IP_S03 @IP-TC-004 @High
  Scenario: IP-S03 - Search by Patient ID
    When User searches Insurance Payment by Patient ID "${searchPatient.patientId}"
    Then Insurance Payment should load the selected patient's details

  @IP_S04 @IP-TC-005 @IP-TC-006 @IP-TC-045 @High
  Scenario Outline: IP-S04 - Patient ID length, non-numeric and overflow (<case>)
    When User searches Insurance Payment by Patient ID "<patientId>"
    Then Insurance Payment ID search should be handled as "<expectation>" with message "<message>"

    Examples:
      | case                     | patientId   | expectation | message                |
      | IP-TC-005 9 digits       | 100035046   | validation  | Enter Valid Patient ID |
      | IP-TC-005 11 digits      | 12345678901 | max-length  |                        |
      | IP-TC-006 letters        | abc12       | validation  | Enter Valid Patient ID |
      | IP-TC-006 symbols        | 12#$%       | safe        |                        |
      | IP-TC-045 2147483646     | 2147483646  | safe        |                        |
      | IP-TC-045 2147483647     | 2147483647  | safe        |                        |
      | IP-TC-045 2147483648     | 2147483648  | safe        |                        |
      | IP-TC-045 9999999999     | 9999999999  | safe        |                        |

  @IP_S05 @IP-TC-007 @High
  Scenario: IP-S05 - Search by Claim ID
    When User searches Insurance Payment by Claim ID "${insurancePayment.claimId}"
    Then Insurance Payment should return line items for claim "${insurancePayment.claimId}"

  @IP_S06 @IP-TC-008 @IP-TC-009 @High
  Scenario Outline: IP-S06 - Claim ID length and non-numeric (<case>)
    When User searches Insurance Payment by Claim ID "<claimId>"
    Then Insurance Payment ID search should be handled as "<expectation>" with message ""

    Examples:
      | case                | claimId     | expectation |
      | IP-TC-008 9 digits  | 100081743   | safe        |
      | IP-TC-008 11 digits | 12345678901 | max-length  |
      | IP-TC-009 letters   | abcde       | safe        |
      | IP-TC-009 symbols   | 12#$%       | safe        |

  @IP_S07 @IP-TC-010 @High
  Scenario: IP-S07 - Unknown patient or claim
    When User searches Insurance Payment by Patient ID "${faker.unknownPatientId}"
    Then Insurance Payment should show no record and no stale posting context
    When User searches Insurance Payment by Claim ID "${faker.unknownClaimId}"
    Then Insurance Payment should show no record and no stale posting context

  @IP_S08 @IP-TC-011 @High
  Scenario: IP-S08 - Retrieve without criteria
    When User clicks Retrieve Line Items on Insurance Payment without any criteria
    Then Insurance Payment should show the message "Enter Patient ID" and no line items

  # ---------------------------------------------------------------------------
  # Line items & dates of service
  # ---------------------------------------------------------------------------

  @IP_S09 @IP-TC-012 @High
  Scenario: IP-S09 - Retrieve matching line items
    When User retrieves Insurance Payment line items for patient "${searchPatient.patientId}" from "01/01/2020" to "today"
    Then Insurance Payment line items should be returned within the date range

  @IP_S10 @IP-TC-013 @IP-TC-014 @High
  Scenario Outline: IP-S10 - Dates of service range (<case>)
    When User retrieves Insurance Payment line items for patient "${searchPatient.patientId}" from "<from>" to "<to>"
    Then Insurance Payment date range result should be "<expectation>"

    Examples:
      | case               | from                             | to                               | expectation             |
      | IP-TC-013 same day | ${insurancePayment.serviceDate}  | ${insurancePayment.serviceDate}  | lines-on-that-date      |
      | IP-TC-014 reversed | 12/31/2026                       | 01/01/2026                       | no-misleading-results   |

  @IP_S11 @IP-TC-015 @High
  Scenario: IP-S11 - Invalid date of service
    When User enters "02/30/2026" in the Insurance Payment "DOS From" date
    Then the Insurance Payment "DOS From" date should not keep the invalid value "02/30/2026"

  @IP_S12 @IP-TC-016 @IP-TC-041 @Critical
  Scenario: IP-S12 - Post Payment Clear and search Clear with stale context
    When User enters unsaved Insurance Payment amounts and comments
    And User clicks the Insurance Payment Post Payment Clear button
    Then Insurance Payment Post Payment fields should be reset to defaults
    When User retrieves Insurance Payment line items for patient "${searchPatient.patientId}"
    And User selects Insurance Payment line item 1
    And User clicks the Insurance Payment search Clear button
    Then Insurance Payment search and selected line context should be cleared

  @IP_S13 @IP-TC-017 @IP-TC-043 @Critical
  Scenario: IP-S13 - Select claim line and context navigation
    When User retrieves Insurance Payment line items for patient "${searchPatient.patientId}"
    And User selects Insurance Payment line item 1
    Then Insurance Payment Post Payment fields should match the selected line item
    And Insurance Payment context buttons should open without posting

  @IP_S14 @IP-TC-018 @Critical
  Scenario: IP-S14 - Switch selected line
    When User retrieves Insurance Payment line items for patient "${searchPatient.patientId}"
    And User selects Insurance Payment line item 1
    And User enters "1.00" in the Insurance Payment "Paid Amount" field
    And User selects Insurance Payment line item 2
    Then the unsaved paid amount should not carry over to the newly selected line

  @IP_S15 @IP-TC-019 @High
  Scenario: IP-S15 - Protected derived fields
    Then Insurance Payment derived fields should be protected from editing

  @IP_S16 @IP-TC-020 @Critical
  Scenario: IP-S16 - Apply without a selected line
    When User clicks Apply Payments on Insurance Payment without selecting a line
    Then no Insurance Payment should be created and the user should be told why

  @IP_S17 @IP-TC-021 @IP-TC-042 @High
  Scenario: IP-S17 - Payment type radios and refund modes
    Then only one Insurance Payment type should be selectable at a time

  # ---------------------------------------------------------------------------
  # Dates, amounts & text inputs (no posting)
  # ---------------------------------------------------------------------------

  @IP_S18 @IP-TC-022 @Critical @Guarded
  Scenario: IP-S18 - Secondary insurance absent
    When User retrieves Insurance Payment line items for the approved posting claim
    And User selects Insurance Payment line item 1
    Then posting to Secondary Insurance should be refused when the claim has no secondary coverage

  @IP_S19 @IP-TC-023 @High @Guarded
  Scenario: IP-S19 - Deposit Date required
    When User retrieves Insurance Payment line items for the approved posting claim
    And User selects Insurance Payment line item 1
    And User clears the Insurance Payment "Deposit Date" date
    Then Apply Payments should be refused while Deposit Date is missing

  @IP_S20 @IP-TC-024 @High
  Scenario: IP-S20 - Deposit Date today and tomorrow
    When User enters "today" in the Insurance Payment "Deposit Date" date
    Then the Insurance Payment "Deposit Date" date should be "today"
    When User enters "tomorrow" in the Insurance Payment "Deposit Date" date
    Then the future Deposit Date handling should be recorded without creating a payment

  @IP_S21 @IP-TC-025 @High
  Scenario: IP-S21 - Invalid deposit date
    When User enters "02/30/2026" in the Insurance Payment "Deposit Date" date
    Then the Insurance Payment "Deposit Date" date should not keep the invalid value "02/30/2026"
    When User enters "abc" in the Insurance Payment "Deposit Date" date
    Then the Insurance Payment "Deposit Date" date should not keep the invalid value "abc"

  @IP_S22 @IP-TC-026 @Critical
  Scenario: IP-S22 - Amount fields reject non-numeric input
    Then Insurance Payment amount fields should reject "abc" and "!@#"

  @IP_S23 @IP-TC-027 @IP-TC-028 @IP-TC-029 @High
  Scenario Outline: IP-S23 - Amount boundaries (<case>)
    When User enters "<amount>" in each Insurance Payment amount field
    Then each Insurance Payment amount field should handle "<amount>" as "<expectation>"

    Examples:
      | case                | amount | expectation |
      | IP-TC-027 zero      | 0      | retained    |
      | IP-TC-028 0.01 EGP  | 0.01   | retained    |
      | IP-TC-029 -0.01     | -0.01  | recorded    |
      | IP-TC-029 -100      | -100   | recorded    |

  @IP_S24 @IP-TC-030 @IP-TC-031 @High
  Scenario Outline: IP-S24 - Decimal precision and large amounts (<case>)
    When User enters "<amount>" in each Insurance Payment amount field
    Then each Insurance Payment amount field should handle "<amount>" as "no-corruption"

    Examples:
      | case                     | amount        |
      | IP-TC-030 1.001          | 1.001         |
      | IP-TC-030 1.005          | 1.005         |
      | IP-TC-031 999999999.99   | 999999999.99  |
      | IP-TC-031 one more digit | 9999999999.99 |

  # ---------------------------------------------------------------------------
  # Posting (guarded - shared database)
  # ---------------------------------------------------------------------------

  @IP_S25 @IP-TC-032 @IP-TC-033 @Critical @Guarded
  Scenario Outline: IP-S25 - Insurance payment posting (<case>)
    When User retrieves Insurance Payment line items for the approved posting claim
    And User selects Insurance Payment line item 1
    And User posts a "<paymentKind>" Insurance Payment once
    Then exactly one Insurance Payment transaction should be created and the balance should reconcile

    Examples:
      | case                      | paymentKind |
      | IP-TC-032 full payment    | full        |
      | IP-TC-033 partial payment | partial     |

  @IP_S26 @IP-TC-034 @IP-TC-035 @Critical @Guarded
  Scenario Outline: IP-S26 - Paid versus outstanding balance (<case>)
    When User retrieves Insurance Payment line items for the approved posting claim
    And User selects Insurance Payment line item 1
    And User enters a paid amount of outstanding balance "<offset>" without submitting
    Then Insurance Payment derived adjustment and balance should stay consistent

    Examples:
      | case                     | offset |
      | IP-TC-034 minus 0.01     | -0.01  |
      | IP-TC-034 exact          | 0      |
      | IP-TC-034 plus 0.01      | 0.01   |

  # ---------------------------------------------------------------------------
  # Status, comments, attachments
  # ---------------------------------------------------------------------------

  @IP_S27 @IP-TC-036 @IP-TC-037 @High
  Scenario Outline: IP-S27 - Status and denial fields (<case>)
    Then Insurance Payment status options should be available
    When User enters denial code "<code>" and denial reason "<reason>"
    Then Insurance Payment denial code and reason should respect their length limits

    Examples:
      | case              | code     | reason                                                            |
      | IP-TC-037 blank   |          |                                                                   |
      | IP-TC-037 punct   | A-1!     | Synthetic reason: denied, see note (test).                        |
      | IP-TC-037 long    | ABCDEFGH | ${long.60}                                                        |

  @IP_S28 @IP-TC-038 @Medium
  Scenario Outline: IP-S28 - Payment and staff comments (<case>)
    When User enters "<text>" in the Insurance Payment comment fields
    Then the Insurance Payment comment fields should handle the text as "<expectation>"

    Examples:
      | case        | text                                         | expectation |
      | normal      | Synthetic payment comment for QA             | retained    |
      | multiline   | First line[NL]Second line                    | retained    |
      | punctuation | Comment: paid, partial; ref #123 (test)!     | retained    |
      | long        | ${long.1000}                                 | no-crash    |

  @IP_S29 @IP-TC-039 @Medium
  Scenario: IP-S29 - Attach supporting document
    When User retrieves Insurance Payment line items for patient "${searchPatient.patientId}"
    And User selects Insurance Payment line item 1
    And User attaches a harmless synthetic PDF to the Insurance Payment line
    Then the attachment should be accepted or clearly rejected

  @IP_S30 @IP-TC-040 @Critical @Guarded
  Scenario: IP-S30 - Duplicate payment submission
    When User retrieves Insurance Payment line items for the approved posting claim
    And User selects Insurance Payment line item 1
    And User posts a "partial" Insurance Payment once
    And User attempts to submit the same Insurance Payment again
    Then no unintended duplicate Insurance Payment transaction should exist
