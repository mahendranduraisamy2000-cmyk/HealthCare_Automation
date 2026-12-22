@EhrFeeInvoiceModify
Feature: EHR Fee List and Modify Invoice Details
  As an authorized healthcare office manager
  I want to search invoices in EHR Fee List and edit or modify Invoice Details accurately
  So that discounts, net amounts, and invoice balances remain accurate and secure

  Background:
    Given user launches the application
    And user logs in with valid credentials

  @EFL001 @Positive @Smoke @High
  Scenario: EFL001 - Open EHR Fee List page and verify default filters, buttons, and 5 table columns
    Given user navigates to EHR Fee List page
    Then EHR Fee List page should display default filters, buttons, and 5 table columns

  @EFL002 @Positive @Smoke @High
  Scenario: EFL002 - Search invoice by exact valid Invoice Id for Hesham Abbas
    Given user navigates to EHR Fee List page
    When user enters EHR Fee List From Date "02/12/2020" and To Date "12/17/2026"
    And user enters EHR Fee List Invoice Id "1000817528"
    And user clicks EHR Fee List Search Invoice button
    Then EHR Fee List results should display Invoice "1000817528" for "Hesham Abbas"

  @EFL003 @Positive @High
  Scenario: EFL003 - Search invoices by From Date, To Date, and Payment Status Not Paid
    Given user navigates to EHR Fee List page
    When user enters EHR Fee List From Date "02/12/2020" and To Date "12/17/2026"
    And user selects EHR Fee List Payment Status "Not Paid"
    And user clicks EHR Fee List Search Invoice button
    Then EHR Fee List results should contain only "Not Paid" status rows

  @EFL004 @Positive @Medium
  Scenario: EFL004 - Filter EHR Fee List by Payment Status dropdown options
    Given user navigates to EHR Fee List page
    When user enters EHR Fee List From Date "02/12/2020" and To Date "12/17/2026"
    Then EHR Fee List should cycle through All, Paid, and Not Paid Payment Status options cleanly

  @EFL005 @Positive @High
  Scenario: EFL005 - Cancel button resets EHR Fee List filter criteria
    Given user navigates to EHR Fee List page
    When user enters EHR Fee List Invoice Id "1000817528"
    And user clicks EHR Fee List Cancel button
    Then EHR Fee List Invoice Id filter should be cleared cleanly

  @EFL006 @Positive @Smoke @High
  Scenario: EFL006 - Click View button on Hesham Abbas invoice to open Invoice Details
    Given user navigates to EHR Fee List page
    When user enters EHR Fee List From Date "02/12/2020" and To Date "${ehrFeeInvoice.toDate}"
    And user enters EHR Fee List Invoice Id "1000817528"
    And user clicks EHR Fee List Search Invoice button
    And user clicks View button for EHR Fee Invoice "1000817528"
    Then Invoice Details page should display Invoice "1000817528" for "Hesham Abbas" with EHR001 and 30.00 balance

  @EFL007 @Negative @High
  Scenario: EFL007 - Search with non-existent Invoice Id shows empty table
    Given user navigates to EHR Fee List page
    When user enters EHR Fee List From Date "02/12/2020" and To Date "12/17/2026"
    And user enters EHR Fee List Invoice Id "2000817528"
    And user clicks EHR Fee List Search Invoice button
    Then EHR Fee List should display zero matching records without error

  @EFL008 @Negative @High
  Scenario: EFL008 - Search with alphabets and special characters in Invoice Id
    Given user navigates to EHR Fee List page
    When user enters EHR Fee List From Date "02/12/2020" and To Date "12/17/2026"
    And user enters EHR Fee List Invoice Id "ABC@@@###"
    And user clicks EHR Fee List Search Invoice button
    Then EHR Fee List should display zero matching records without error

  @EFL009 @Negative @High
  Scenario: EFL009 - Search with From Date greater than To Date
    Given user navigates to EHR Fee List page
    When user enters EHR Fee List From Date "12/17/2026" and To Date "02/12/2020"
    And user clicks EHR Fee List Search Invoice button
    Then EHR Fee List should reject inverted date range or return zero records

  @EFL010 @Boundary @Medium
  Scenario: EFL010 - BVA - Same-day search where From Date equals To Date
    Given user navigates to EHR Fee List page
    When user enters EHR Fee List From Date "12/17/2026" and To Date "12/17/2026"
    And user clicks EHR Fee List Search Invoice button
    Then EHR Fee List results should display Invoice "1000817528" for "Hesham Abbas"

  @EFL011 @Edge @High
  Scenario: EFL011 - Edge - Rapid Search Invoice clicks and XSS SQLi payload in Invoice Id
    Given user navigates to EHR Fee List page
    When user enters EHR Fee List From Date "02/12/2020" and To Date "${ehrFeeInvoice.toDate}"
    And user clicks EHR Fee List Search Invoice button rapidly 3 times
    And user enters EHR Fee List Invoice Id "<script>alert(1)</script>"
    And user clicks EHR Fee List Search Invoice button
    Then EHR Fee List should handle unsafe input and rapid clicks cleanly

  @EFL012 @Edge @High
  Scenario: EFL012 - Security - Direct URL access to EHR Fee List after session logout
    Given user navigates to EHR Fee List page
    When user clears session and navigates directly to EHR Fee List URL
    Then EHR Fee unauthorized access should redirect to Login page

  @EFL013 @Positive @Smoke @High
  Scenario: EFL013 - Verify Invoice Details 1000817528 loads all pre-populated details for Hesham Abbas
    Given user opens EHR Fee Invoice Details for "1000817528"
    Then Invoice Details page should display Invoice "1000817528" for "Hesham Abbas" with EHR001 and 30.00 balance

  @EFL014 @Positive @High
  Scenario: EFL014 - Verify all Financial Summary fields are disabled and read-only
    Given user opens EHR Fee Invoice Details for "1000817528"
    Then all 8 Invoice Details Financial Summary fields should be disabled and read-only

  @EFL015 @Positive @High
  Scenario: EFL015 - Edit line-item DISCOUNT percent 10, save, verify persistence, and restore
    Given user opens EHR Fee Invoice Details for "1000817528"
    When user updates line-item DISCOUNT percent to "10" and saves Invoice Details
    Then Invoice Details should show Total Discount "3.00" and Balance Due "27.00", persist on reload, then restore zero

  @EFL016 @Positive @High
  Scenario: EFL016 - Edit line-item DISCOUNT AMT 6.00, save, verify persistence, and restore
    Given user opens EHR Fee Invoice Details for "1000817528"
    When user updates line-item DISCOUNT AMT to "6" and saves Invoice Details
    Then Invoice Details should show Total Discount "6.00" and Balance Due "24.00", persist on reload, then restore zero

  @EFL017 @Positive @High
  Scenario: EFL017 - Apply invoice-level Percentage discount 10, save, verify persistence, and restore
    Given user opens EHR Fee Invoice Details for "1000817528"
    When user applies invoice-level Percentage discount "10" and saves Invoice Details
    Then Invoice Details should show Total Discount "3.00" and Balance Due "27.00", persist on reload, then restore zero

  @EFL018 @Positive @High
  Scenario: EFL018 - Apply invoice-level Amount discount 5.00, save, verify persistence, and restore
    Given user opens EHR Fee Invoice Details for "1000817528"
    When user applies invoice-level Amount discount "5" and saves Invoice Details
    Then Invoice Details should show Total Discount "5.00" and Balance Due "25.00", persist on reload, then restore zero

  @EFL019 @Positive @Medium
  Scenario: EFL019 - Switch between Percentage and Amount discount radios without double-discounting
    Given user opens EHR Fee Invoice Details for "1000817528"
    When user applies Percentage discount "10" and then switches to Amount discount "6"
    Then Invoice Details should replace discount cleanly with Total Discount "6.00" and Balance Due "24.00"

  @EFL020 @Positive @High
  Scenario: EFL020 - Reset applied discount back to 0, save, and verify original 30.00 balance restores
    Given user opens EHR Fee Invoice Details for "1000817528"
    When user applies "10" percent discount, saves, resets discount to 0, and saves again
    Then reloading Invoice Details should restore Total Discount 0 and Balance Due 30.00

  @EFL021 @Positive @High
  Scenario: EFL021 - Verify Save, Print Invoice, Submit Claim, Make Payment, Cancel, and Back buttons are ready
    Given user opens EHR Fee Invoice Details for "1000817528"
    Then Save, Print Invoice, Submit Claim, Make Payment, Cancel, and Back buttons should all be visible and enabled

  @EFL022 @Positive @High
  Scenario: EFL022 - Verify Cancel and Back buttons discard unsaved discount edits
    Given user opens EHR Fee Invoice Details for "1000817528"
    When user enters unsaved discount "25" and exits via Cancel and Back buttons
    Then reopening Invoice "1000817528" should retain original 0 discount and 30.00 balance

  @EFL023 @Negative @High
  Scenario: EFL023 - Negative Percentage discount should be rejected without inflating Balance Due
    Given user opens EHR Fee Invoice Details for "1000817528"
    When user enters negative Percentage discount "-10" and clicks Apply
    Then Invoice Details should reject negative discount and never inflate Balance Due above 30.00

  @EFL024 @Negative @High
  Scenario: EFL024 - Negative Amount discount should be rejected without inflating Balance Due
    Given user opens EHR Fee Invoice Details for "1000817528"
    When user enters negative Amount discount "-5" and clicks Apply
    Then Invoice Details should reject negative discount and never inflate Balance Due above 30.00

  @EFL025 @Negative @High
  Scenario: EFL025 - Percentage discount above 100 should be blocked without negative Balance Due
    Given user opens EHR Fee Invoice Details for "1000817528"
    When user enters over-100 Percentage discount "150" and clicks Apply
    Then Invoice Details should reject excessive discount and never produce negative Balance Due

  @EFL026 @Negative @High
  Scenario: EFL026 - Amount discount exceeding Total Invoice Amount should be blocked
    Given user opens EHR Fee Invoice Details for "1000817528"
    When user enters over-total Amount discount "50" and clicks Apply
    Then Invoice Details should reject excessive discount and never produce negative Balance Due

  @EFL027 @Negative @High
  Scenario: EFL027 - Non-numeric and blank discount inputs should not produce NaN or crash
    Given user opens EHR Fee Invoice Details for "1000817528"
    When user enters non-numeric "abc@#$" and blank values into Invoice Details discount inputs
    Then Invoice Details should remain free of NaN or Infinity and avoid server crash

  @EFL028 @Negative @High
  Scenario: EFL028 - Directly entering negative NET AMOUNT should be rejected or constrained
    Given user opens EHR Fee Invoice Details for "1000817528"
    When user edits line-item NET AMOUNT directly to "-10"
    Then Invoice Details should prevent negative or out-of-range NET AMOUNT balance

  @EFL029 @Negative @High
  Scenario: EFL029 - Security - Invalid Invoice ID URL and logged-out direct access to Invoice 1000817528
    Given user opens EHR Fee Invoice Details for "1000817528"
    When user accesses Invoice Details with invalid ID "${ehrFeeInvoice.invalidInvoiceId}" and then accesses "1000817528" after logout
    Then EHR Fee unauthorized access should redirect to Login page

  @EFL030 @Boundary @High
  Scenario: EFL030 - BVA - Exact boundary discounts 0, 100 percent and 30.00 EGP amount
    Given user opens EHR Fee Invoice Details for "1000817528"
    When user verifies exact boundary discounts 0, 100 percent and 30.00 EGP amount
    Then boundary discount calculations should remain accurate without overflow

  @EFL031 @Boundary @Medium
  Scenario: EFL031 - BVA - Multi-decimal precision, leading zeros, and numeric overflow handling
    Given user opens EHR Fee Invoice Details for "1000817528"
    When user tests multi-decimal 33.333 percent, 10.555 EGP, leading zeros 00010, and numeric overflow
    Then precision and overflow discount inputs should be handled safely

  @EFL032 @Edge @High
  Scenario: EFL032 - Edge and Security - XSS SQLi payloads, browser refresh discard, and rapid Apply Save clicks
    Given user opens EHR Fee Invoice Details for "1000817528"
    When user tests XSS SQLi payloads, refreshes page to discard unsaved edits, and rapidly clicks Apply and Save 3 times
    Then Invoice Details should stay idempotent after rapid saves and restore zero cleanly
