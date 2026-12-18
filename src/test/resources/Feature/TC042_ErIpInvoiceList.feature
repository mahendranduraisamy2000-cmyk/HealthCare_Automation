@ErIpInvoiceList
Feature: Search/Modify - Billing Details - ER / IP Invoice List (TC001 to TC059)
  As an authorized Office Manager
  I want to search, filter, view, apply discounts, authorize claims, and manage payments on ER and IP invoices
  So that inpatient and emergency billing records remain accurate and auditable

  # ==================== 1. Navigation, UI Defaults & Grid Structure (TC001 - TC006) ====================

  @Positive @High @ERIP_TC001 @ERIP_TC002
  Scenario: TC001_TC002 - Navigate via Search Modify Billing Details to ER IP Invoice List and verify default filter controls
    Given Office Manager logs into EgyptHealthBook for ER IP Invoice List
    When User navigates to ER IP Invoice List via Search Modify Billing Details menu
    Then ER IP Invoice List page should load cleanly with heading "ER & IP Invoice List"
    And ER IP Invoice List default filter fields, dates, dropdowns, and action buttons should be displayed

  @Positive @Medium @ERIP_TC003
  Scenario: TC003 - Verify Payment Status and Patient Status dropdown options open and update selection
    Given Office Manager is on ER IP Invoice List page
    Then ER IP Payment Status dropdown should list "All", "Paid", and "Pending" and update selection
    And ER IP Patient Status dropdown should list "All", "Admitted", and "Discharged" and update selection

  @Positive @High @ERIP_TC004 @ERIP_TC005
  Scenario: TC004_TC005 - Verify 9 table headers, empty state, View Invoice actions, badges, and conditional Discharge Date
    Given Office Manager is on ER IP Invoice List page
    When User searches ER IP invoices with Admit From Date "11/01/2024" and default Admit To Date
    Then ER IP Invoice List table should render all 9 headers and View Invoice buttons
    And ER IP Invoice List badges and conditional Discharge Date formatting should be accurate

  @Positive @Medium @ERIP_TC006
  Scenario: TC006 - Verify Admit From Date and Admit To Date calendar picker navigation, Today shortcut, and clear icon
    Given Office Manager is on ER IP Invoice List page
    Then ER IP Admit From Date and Admit To Date calendar pickers should support navigation, clear, and Today shortcut

  # ==================== 2. Single-Field Search, Reset & Pagination (TC007 - TC016) ====================

  @Positive @High @ERIP_TC007
  Scenario: TC007 - Wide Admit Date range returns paginated ER and IP invoice records
    Given Office Manager is on ER IP Invoice List page
    When User searches ER IP invoices with Admit From Date "11/01/2024" and default Admit To Date
    Then ER IP Invoice List should return paginated invoice rows within the selected Admit Date range

  @Positive @High @ERIP_TC008
  Scenario: TC008 - Search by exact existing Invoice Id returns the matching invoice record
    Given Office Manager is on ER IP Invoice List page
    When User captures an existing Invoice Id from wide date search and searches by that exact Invoice Id
    Then ER IP Invoice List should return the exact matching invoice record

  @Positive @Medium @ERIP_TC009
  Scenario: TC009 - Search by partial prefix Invoice Id handles exact vs partial match cleanly
    Given Office Manager is on ER IP Invoice List page
    When User searches ER IP invoices by partial Invoice Id prefix "10008170" with Admit From Date "11/01/2024"
    Then ER IP Invoice List search should execute cleanly with zero errors or alerts

  @Positive @High @ERIP_TC010
  Scenario: TC010 - Filter by Payment Status Paid returns exclusively Paid invoices
    Given Office Manager is on ER IP Invoice List page
    When User searches ER IP invoices from "11/01/2024" with Payment Status "Paid" and Patient Status "All"
    Then Every returned ER IP invoice row should have Payment Status "Paid"

  @Positive @High @ERIP_TC011
  Scenario: TC011 - Filter by Payment Status Pending returns exclusively Pending invoices
    Given Office Manager is on ER IP Invoice List page
    When User searches ER IP invoices from "11/01/2024" with Payment Status "Pending" and Patient Status "All"
    Then Every returned ER IP invoice row should have Payment Status "Pending"

  @Positive @High @ERIP_TC012
  Scenario: TC012 - Filter by Patient Status Admitted returns exclusively Admitted patients
    Given Office Manager is on ER IP Invoice List page
    When User searches ER IP invoices from "11/01/2024" with Payment Status "All" and Patient Status "Admitted"
    Then Every returned ER IP invoice row should have Patient Status "Admitted" with dash Discharge Date

  @Positive @High @ERIP_TC013
  Scenario: TC013 - Filter by Patient Status Discharged returns exclusively Discharged patients
    Given Office Manager is on ER IP Invoice List page
    When User searches ER IP invoices from "11/01/2024" with Payment Status "All" and Patient Status "Discharged"
    Then Every returned ER IP invoice row should have Patient Status "Discharged" with valid Discharge Date

  @Positive @Medium @ERIP_TC014
  Scenario: TC014 - Search with cleared Admit From Date and Admit To Date executes cleanly
    Given Office Manager is on ER IP Invoice List page
    Then Open-ended and blank Admit Date searches should execute cleanly without errors

  @Positive @High @ERIP_TC015
  Scenario: TC015 - Reset button clears Invoice Id, restores default dates and All dropdowns
    Given Office Manager is on ER IP Invoice List page
    When User populates all ER IP filters, runs Search, and clicks Reset
    Then ER IP Invoice List filters should reset back to initial defaults cleanly

  @Positive @High @ERIP_TC016
  Scenario: TC016 - Pagination controls navigate multi-page ER IP invoice results accurately
    Given Office Manager is on ER IP Invoice List page
    When User searches ER IP invoices with Admit From Date "11/01/2024" and default Admit To Date
    Then ER IP Invoice List pagination should switch pages smoothly with distinct rows and disabled boundary arrows

  # ==================== 3. Multi-Field Combinations & Date Boundaries (TC017 - TC022) ====================

  @Positive @High @ERIP_TC017 @ERIP_TC018
  Scenario: TC017_TC018 - Combined Admit Date Range with Payment Status and Patient Status filters
    Given Office Manager is on ER IP Invoice List page
    Then Combined Admit Date Range with Payment Status and Patient Status filters should return matching rows

  @Positive @High @ERIP_TC019
  Scenario: TC019 - Combined Payment Status and Patient Status across all 4 matrix combinations
    Given Office Manager is on ER IP Invoice List page
    When User executes all ER IP status matrix combinations from "11/01/2024":
      | paymentStatus | patientStatus |
      | Pending       | Discharged    |
      | Pending       | Admitted      |
      | Paid          | Discharged    |
      | Paid          | Admitted      |
    Then All ER IP status matrix combinations should strictly match both filter criteria

  @Positive @High @ERIP_TC020
  Scenario: TC020 - All 5 filters combined search returns the matching invoice record
    Given Office Manager is on ER IP Invoice List page
    When User executes all-5-fields combined ER IP search for an existing invoice
    Then ER IP Invoice List should return the exact matching invoice record

  @Boundary @Medium @ERIP_TC021 @ERIP_TC022
  Scenario: TC021_TC022 - Single-day Admit Date boundary, cross-year range, and leap-year date filter cleanly
    Given Office Manager is on ER IP Invoice List page
    Then Same-day, cross-year, and leap-year Admit Date boundaries should execute accurately without errors

  # ==================== 4. Search Negative & Edge Cases (TC023 - TC029) ====================

  @Negative @High @ERIP_TC023 @ERIP_TC024 @ERIP_TC025
  Scenario Outline: TC023_TC024_TC025 - Negative Invoice Id and conflicting filter searches return clean empty state
    Given Office Manager is on ER IP Invoice List page
    When User searches ER IP negative scenario "<caseType>" with Invoice Id "<invoiceId>", Payment Status "<payStatus>", Patient Status "<patStatus>"
    Then ER IP Invoice List should display clean empty state with zero server errors or alerts

    Examples:
      | caseType         | invoiceId    | payStatus | patStatus  |
      | NonExistentId    | 9999999999   | All       | All        |
      | InvalidChars     | INV-ABC!@#   | All       | All        |
      | ConflictingCombo | 1000817028   | Paid      | Admitted   |

  @Negative @High @ERIP_TC026
  Scenario: TC026 - Reversed Admit Date range blocks or handles safely without HTTP 500
    Given Office Manager is on ER IP Invoice List page
    When User searches ER IP invoices with reversed Admit From Date "12/17/2026" and Admit To Date "11/01/2024"
    Then ER IP reversed date search should return zero rows or clear validation without server errors

  @Edge @Medium @ERIP_TC027
  Scenario: TC027 - Malformed manual dates in Admit From Date and Admit To Date are handled cleanly
    Given Office Manager is on ER IP Invoice List page
    Then Malformed manual Admit Dates should be cleared or rejected cleanly with zero JS alerts

  @Edge @Medium @ERIP_TC028
  Scenario: TC028 - Whitespace-only and leading trailing padded spaces in Invoice Id
    Given Office Manager is on ER IP Invoice List page
    Then Whitespace-only Invoice Id should not crash and padded valid Invoice Id should trim and match

  @Edge @Medium @ERIP_TC029
  Scenario: TC029 - Verify TYPE column is populated as ER or IP for every listed invoice row
    Given Office Manager is on ER IP Invoice List page
    When User searches ER IP invoices with Admit From Date "11/01/2024" and default Admit To Date
    Then Every listed ER IP invoice row should display a non-empty TYPE of ER or IP

  # ==================== 5. ER / IP Invoice Details, Discounts, Summary, Save, Print & Cancel (TC030 - TC044) ====================

  @Positive @High @ERIP_TC030 @ERIP_TC031 @ERIP_TC032
  Scenario: TC030_TC031_TC032 - View Invoice interlink, read-only Header and Patient Details, and Diagnosis accordion
    Given Office Manager is on ER IP Invoice List page
    When User searches wide Admit Dates and opens the first ER IP invoice via View Invoice
    Then ER IP Invoice Details should load with correct URL params, breadcrumb, heading, and Back button
    And ER IP Invoice Header and Patient Details should be populated and read-only
    And ER IP Diagnosis accordion should expand and collapse cleanly

  @Edge @High @ERIP_TC033
  Scenario: TC033 - Verify Invoice Transaction Details 11 columns and per-line calculation accuracy
    Given Office Manager is on ER IP Invoice List page
    When User searches wide Admit Dates and opens the first ER IP invoice via View Invoice
    Then ER IP Invoice Transaction Details should render all 11 columns with accurate per-line math

  @Positive @High @ERIP_TC034
  Scenario: TC034 - Update single line item DISCOUNT percent recalculates Discount Amount, Net Amount, and Summary
    Given Office Manager is on ER IP Invoice List page
    When User opens a clean pending ER IP invoice and updates row 1 Discount Percent to "10"
    Then Row 1 Discount Amount, Net Amount, and Invoice Summary should recalculate accurately and restore cleanly

  @Positive @High @ERIP_TC035
  Scenario: TC035 - Update single line item DISCOUNT AMOUNT recalculates Discount percent, Net Amount, and Summary
    Given Office Manager is on ER IP Invoice List page
    When User opens a clean pending ER IP invoice and updates row 1 Discount Amount to "5"
    Then Row 1 Discount Percent, Net Amount, and Invoice Summary should recalculate accurately and restore cleanly

  @Negative @High @ERIP_TC036
  Scenario: TC036 - Negative and boundary line-item discount validations prevent invalid Net Amount
    Given Office Manager is on ER IP Invoice List page
    When User opens a clean pending ER IP invoice for line-item negative discount checks
    Then Invalid line-item Discount Percent and Discount Amount values should never produce negative Net Amount

  @Positive @High @ERIP_TC037 @ERIP_TC038 @ERIP_TC039
  Scenario: TC037_TC038_TC039 - Invoice-level Discount By Percentage, EGP Amount, and mode toggle reset
    Given Office Manager is on ER IP Invoice List page
    When User opens a clean pending ER IP invoice and exercises invoice-level Discount By modes
    Then Invoice-level Percentage and EGP Amount discounts and mode toggle should compute accurately

  @Negative @High @ERIP_TC040
  Scenario: TC040 - Negative and boundary invoice-level Discount By validations prevent negative Balance Due
    Given Office Manager is on ER IP Invoice List page
    When User opens a clean pending ER IP invoice for invoice-level negative discount checks
    Then Invalid invoice-level Discount By values should be blocked and never yield negative Balance Due

  @Edge @High @ERIP_TC041
  Scenario: TC041 - Verify Invoice Calculation Summary financial reconciliation with Line Items and applied Payments
    Given Office Manager is on ER IP Invoice List page
    When User searches wide Admit Dates and opens the first ER IP invoice via View Invoice
    Then ER IP Invoice Calculation Summary should reconcile exactly with line items and applied payments

  @Positive @High @ERIP_TC042
  Scenario: TC042 - Click Save persists invoice discount changes across page refresh
    Given Office Manager is on ER IP Invoice List page
    When User opens a clean pending ER IP invoice, applies a synthetic discount, clicks Save, and refreshes
    Then Saved invoice totals should persist across page refresh and restore cleanly

  @Positive @Medium @ERIP_TC043
  Scenario: TC043 - Click Print Invoice triggers clean printable invoice preview with zero errors
    Given Office Manager is on ER IP Invoice List page
    When User searches wide Admit Dates and opens the first ER IP invoice via View Invoice
    Then Clicking Print Invoice should open printable preview cleanly with zero errors

  @Positive @High @ERIP_TC044
  Scenario: TC044 - Click Back and Cancel discard unsaved edits and return to ER IP Invoice List
    Given Office Manager is on ER IP Invoice List page
    Then Clicking Back and Cancel on ER IP Invoice Details should discard unsaved edits and return to list

  # ==================== 6. Claim Authorization Modal (TC045 - TC049) ====================

  @Positive @High @ERIP_TC045 @ERIP_TC046 @ERIP_TC049
  Scenario: TC045_TC046_TC049 - Claim Authorization modal UI, checkbox toggles, and Cancel or X close
    Given Office Manager is on ER IP Invoice List page
    When User searches wide Admit Dates and opens the first ER IP invoice via View Invoice
    Then Claim Authorization modal should display 10 columns, 3 buttons, working checkboxes, and close cleanly

  @Negative @High @ERIP_TC047
  Scenario: TC047 - Submitting Send Authorization with zero rows selected is blocked with warning
    Given Office Manager is on ER IP Invoice List page
    When User searches wide Admit Dates and opens the first ER IP invoice via View Invoice
    Then Clicking Send Authorization with zero rows selected should be blocked with a validation warning

  @Positive @Medium @ERIP_TC048
  Scenario: TC048 - Clicking AI Rule Check inside Claim Authorization modal runs cleanly without errors
    Given Office Manager is on ER IP Invoice List page
    When User searches wide Admit Dates and opens the first ER IP invoice via View Invoice
    Then Clicking AI Rule Check with a selected service line should complete cleanly without errors

  # ==================== 7. Payment Details, Receipt, Make Payment & Advance Payment (TC050 - TC057) ====================

  @Positive @High @ERIP_TC050
  Scenario: TC050 - Payment Details renders payment history and Receipt button opens payment receipt
    Given Office Manager is on ER IP Invoice List page
    When User searches wide Admit Dates and opens the first ER IP invoice via View Invoice
    Then Payment Details table should display payment history and Receipt button should open receipt cleanly

  @Positive @High @ERIP_TC051 @ERIP_TC052
  Scenario: TC051_TC052 - Make Payment modal on Pending invoice vs overpayment guard on Paid invoice
    Given Office Manager is on ER IP Invoice List page
    Then Pending invoice should open Make Payment modal with Balance Due and Payment Modes while Paid invoice blocks overpayment

  @Positive @High @ERIP_TC053 @ERIP_TC056
  Scenario: TC053_TC056 - Advance Payment opens Create Copay with pre-populated locked fields and returns via Go Back or Cancel
    Given Office Manager is on ER IP Invoice List page
    When User searches wide Admit Dates and opens the first ER IP invoice via View Invoice
    Then Clicking Advance Payment should open Create Copay with locked patient fields and return cleanly via Go Back and Cancel

  @Positive @High @ERIP_TC054
  Scenario: TC054 - Create Copay supports all Payment Types, Payment Modes, and valid synthetic Advance Payment
    Given Office Manager is on ER IP Invoice List page
    When User opens Create Copay from a pending ER IP invoice via Advance Payment
    Then User should be able to toggle all Payment Types and Payment Modes and submit a synthetic advance payment

  @Negative @High @ERIP_TC055
  Scenario: TC055 - Create Copay negative and boundary validations block invalid amounts and blank mandatory dates
    Given Office Manager is on ER IP Invoice List page
    When User opens Create Copay from a pending ER IP invoice via Advance Payment
    Then Invalid Amount Paid, blank mandatory dates, and oversized Remarks should be validated cleanly on Create Copay

  @Edge @High @ERIP_TC057
  Scenario: TC057 - Rapid double-click on row Update, Apply Discount, and Save is idempotent
    Given Office Manager is on ER IP Invoice List page
    When User opens a clean pending ER IP invoice and rapidly double-clicks Update, Apply, and Save
    Then Invoice calculations should remain idempotent with zero errors or duplicate entries

  # ==================== 8. Browser Navigation & Responsive Layout (TC058 - TC059) ====================

  @Edge @Medium @ERIP_TC058 @ERIP_TC059
  Scenario: TC058_TC059 - Browser Refresh, Back Forward navigation, and responsive layout across desktop and tablet
    Given Office Manager is on ER IP Invoice List page
    Then Browser Refresh and Back Forward navigation should preserve stability across List, Details, and Create Copay
    And ER IP Invoice screens should render with zero horizontal overflow at desktop and tablet viewports
