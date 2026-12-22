@ModifyPatientPayment
Feature: Search Claim Results (Copay) and Modify Patient Payment
  As an authorized healthcare office manager
  I want to search Copay patient payment transactions and edit Modify Payment details accurately
  So that deposit dates, payment dates, patient co-pay figures, and comments remain valid and secure

  Background:
    Given user launches the application
    And user logs in with valid credentials

  @MPY001 @Positive @Smoke @High
  Scenario: MPY001 - Verify Copay Search Claim Results UI, KPI cards, and 10 table columns
    Given user navigates to Copay Search Claim Results page
    Then Copay Search Claim Results should display KPI summary cards and 10 table columns

  @MPY002 @Positive @Smoke @High
  Scenario: MPY002 - Live search Copay results by exact Patient ID 1000354393
    Given user navigates to Copay Search Claim Results page
    When user filters Copay Search Claim Results with "1000354393"
    Then Copay Search Claim Results should display Patient "1000354393" with Claim "1000354393"

  @MPY003 @Positive @High
  Scenario: MPY003 - Live search Copay results by exact and partial Claim No
    Given user navigates to Copay Search Claim Results page
    When user filters Copay Search Claim Results with "10200408"
    Then Copay Search Claim Results should display Patient "1000346531" with Claim "10200408"
    When user filters Copay Search Claim Results with "10200408"
    Then Copay Search Claim Results should display Patient "1000346531" with Claim "10200408"

  @MPY004 @Positive @Medium
  Scenario: MPY004 - Sort Copay Search Claim Results columns ascending and descending
    Given user navigates to Copay Search Claim Results page
    When user sorts Copay Search Claim Results by "1000346531"
    And user sorts Copay Search Claim Results by "10200408"
    Then Copay Search Claim Results should remain functional with rows after sorting

  @MPY005 @Positive @High
  Scenario: MPY005 - Verify KPI cards match sum of loaded Charges and Copay rows
    Given user navigates to Copay Search Claim Results page
    Then Copay KPI totals should match sum of loaded Charges and Copay rows

  @MPY006 @Positive @Smoke @High
  Scenario: MPY006 - Click Claim No 1000815676 for Patient 1000346533 to open Modify Payment
    Given user navigates to Copay Search Claim Results page
    When user clicks Copay Claim No link "10200408"
    Then Modify Payment page should display pre-populated details for Patient "1000815676" Claim "10200408"

  @MPY007 @Positive @Medium
  Scenario: MPY007 - Click Back to Criteria returns to Payment Search Criteria page
    Given user navigates to Copay Search Claim Results page
    When user clicks Back to Criteria on Copay Search Claim Results
    Then Payment Search Criteria page should be displayed cleanly

  @MPY008 @Negative @High
  Scenario: MPY008 - Live search with non-existent Patient ID shows empty table
    Given user navigates to Copay Search Claim Results page
    When user filters Copay Search Claim Results with "2000815676"
    Then Copay Search Claim Results should show empty table without error

  @MPY009 @Negative @Medium
  Scenario: MPY009 - Live search with special characters shows empty table safely
    Given user navigates to Copay Search Claim Results page
    When user filters Copay Search Claim Results with "@@@###$$$"
    Then Copay Search Claim Results should show empty table without error

  @MPY010 @Boundary @Medium
  Scenario: MPY010 - BVA - Search box single char, exact ID, and 100-char over-limit string
    Given user navigates to Copay Search Claim Results page
    When user tests single-char, exact ID, and 100-char inputs in Copay live search
    Then Copay Search Claim Results should show empty table without error

  @MPY011 @Edge @High
  Scenario: MPY011 - Security - XSS and SQLi payloads in Copay live search box
    Given user navigates to Copay Search Claim Results page
    When user enters XSS and SQLi payloads into Copay live search
    Then Copay Search Claim Results should show empty table without error

  @MPY012 @Edge @High
  Scenario: MPY012 - Security - Direct URL access to Copay Search Claim Results after session logout
    Given user navigates to Copay Search Claim Results page
    When user clears session and navigates directly to Copay Search Claim Results URL
    Then Modify Payment unauthorized access should redirect to Login page

  

  @MPY013 @Positive @Smoke @High
  Scenario: MPY013 - Verify Modify Payment loads all pre-populated details for Patient 1000346533
    Given user opens Modify Payment for Patient "1000815676" Claim "10200408"
    Then Modify Payment page should display pre-populated details for Patient "1000815676" Claim "10200408"

  @MPY014 @Positive @High
  Scenario: MPY014 - Verify all 5 read-only system fields ignore manual edits
    Given user opens Modify Payment for Patient "1000815676" Claim "10200408"
    Then all 5 Modify Payment read-only system fields should ignore manual edits

  @MPY015 @Positive @High
  Scenario: MPY015 - Update mandatory Deposit Date to valid within-1-year date and verify persistence
    Given user opens Modify Payment for Patient "1000815676" Claim "10200408"
    When user updates Modify Payment Deposit Date to "${modifyPayment.validDate}" and Payment Date to "${modifyPayment.validDate}" and submits
    Then Modify Payment should save cleanly and persist Deposit Date "${modifyPayment.validDate}" on reload

  @MPY016 @Positive @High
  Scenario: MPY016 - Update Payment Date, verify persistence on reload, and restore baseline
    Given user opens Modify Payment for Patient "${modifyPayment.patientId}" Claim "${modifyPayment.claimNo}"
    When user updates Modify Payment Deposit Date to "${modifyPayment.validDate}" and Payment Date to "${modifyPayment.altValidDate}" and submits
    Then Modify Payment should persist Payment Date "${modifyPayment.altValidDate}" on reload and restore baseline

  @MPY017 @Positive @High
  Scenario: MPY017 - Update Patient Co-pay EGP, verify persistence on reload, and restore baseline
    Given user opens Modify Payment for Patient "${modifyPayment.patientId}" Claim "${modifyPayment.claimNo}"
    When user updates Patient Co-pay EGP to "${modifyPayment.altCopay}" with valid Deposit Date "${modifyPayment.validDate}" and submits
    Then Modify Payment should persist Copay "${modifyPayment.altCopay}" on reload and update KPI then restore baseline

  @MPY018 @Positive @High
  Scenario: MPY018 - Update Comments billing notes, verify persistence, and restore baseline
    Given user opens Modify Payment for Patient "${modifyPayment.patientId}" Claim "${modifyPayment.claimNo}"
    When user updates Modify Payment Comments to "Verified copay receipt #R-2026" with valid Deposit Date "${modifyPayment.validDate}" and submits
    Then Modify Payment should persist Comments "Verified copay receipt #R-2026" on reload then restore baseline

  @MPY019 @Positive @High
  Scenario: MPY019 - Modify all editable Modify Payment fields together and restore baseline
    Given user opens Modify Payment for Patient "${modifyPayment.patientId}" Claim "${modifyPayment.claimNo}"
    When user updates all editable Modify Payment fields together and submits
    Then all updated Modify Payment fields should persist on reload then restore baseline

  @MPY020 @Positive @High
  Scenario: MPY020 - Cancel and Back buttons discard unsaved Modify Payment edits
    Given user opens Modify Payment for Patient "${modifyPayment.patientId}" Claim "${modifyPayment.claimNo}"
    When user makes unsaved edits on Modify Payment and exits via Cancel and Back buttons
    Then reopening Modify Payment should retain original saved Copay 5.00

  @MPY021 @Negative @High
  Scenario: MPY021 - Clear mandatory Deposit Date to blank blocks submission
    Given user opens Modify Payment for Patient "${modifyPayment.patientId}" Claim "${modifyPayment.claimNo}"
    When user clears mandatory Deposit Date to blank and clicks Submit
    Then Modify Payment should block submission with validation feedback

  @MPY022 @Negative @High
  Scenario: MPY022 - Deposit Date older than 1 year triggers 1-year date validation error
    Given user opens Modify Payment for Patient "${modifyPayment.patientId}" Claim "${modifyPayment.claimNo}"
    When user enters invalid Deposit Date "${modifyPayment.oldDate}" and clicks Submit
    Then Modify Payment should reject date with 1-year range validation message

  @MPY023 @Negative @High
  Scenario: MPY023 - Future Deposit Date triggers date validation error
    Given user opens Modify Payment for Patient "${modifyPayment.patientId}" Claim "${modifyPayment.claimNo}"
    When user enters invalid Deposit Date "${modifyPayment.futureDate}" and clicks Submit
    Then Modify Payment should reject date with 1-year range validation message

  @MPY024 @Negative @High
  Scenario: MPY024 - Negative Patient Co-pay EGP should be rejected
    Given user opens Modify Payment for Patient "${modifyPayment.patientId}" Claim "${modifyPayment.claimNo}"
    When user enters invalid Copay "-10.00" with valid Deposit Date "${modifyPayment.validDate}" and clicks Submit
    Then Modify Payment should reject invalid Copay without saving corrupted value

  @MPY025 @Negative @High
  Scenario: MPY025 - Patient Co-pay EGP exceeding Claim Amount 120 should be rejected
    Given user opens Modify Payment for Patient "${modifyPayment.patientId}" Claim "${modifyPayment.claimNo}"
    When user enters invalid Copay "150.00" with valid Deposit Date "${modifyPayment.validDate}" and clicks Submit
    Then Modify Payment should reject invalid Copay without saving corrupted value

  @MPY026 @Negative @High
  Scenario: MPY026 - Non-numeric and blank Patient Co-pay EGP handled cleanly without crash
    Given user opens Modify Payment for Patient "${modifyPayment.patientId}" Claim "${modifyPayment.claimNo}"
    When user enters non-numeric "abc@#$" and blank Copay and submits
    Then Modify Payment should handle non-numeric and blank Copay cleanly without crash

  @MPY027 @Negative @High
  Scenario: MPY027 - Security - Invalid paymentId URL and logged-out direct access to Modify Payment
    Given user opens Modify Payment for Patient "${modifyPayment.patientId}" Claim "${modifyPayment.claimNo}"
    When user accesses Modify Payment with invalid paymentId "${modifyPayment.invalidPaymentId}" and then accesses "${modifyPayment.paymentId}" after logout
    Then Modify Payment unauthorized access should redirect to Login page

  @MPY028 @Boundary @High
  Scenario: MPY028 - BVA - Lower boundary Patient Co-pay EGP values 0.01 and -0.01
    Given user opens Modify Payment for Patient "${modifyPayment.patientId}" Claim "${modifyPayment.claimNo}"
    When user tests lower boundary Copay values 0.01 and -0.01
    Then Modify Payment should reject invalid Copay without saving corrupted value

  @MPY029 @Boundary @High
  Scenario: MPY029 - BVA - Upper boundary Patient Co-pay EGP values 120.00 and 120.01
    Given user opens Modify Payment for Patient "${modifyPayment.patientId}" Claim "${modifyPayment.claimNo}"
    When user tests upper boundary Copay values 120.00 and 120.01
    Then Modify Payment should reject invalid Copay without saving corrupted value

  @MPY030 @Boundary @Medium
  Scenario: MPY030 - BVA - Multi-decimal precision, leading zeros, and numeric overflow in Copay
    Given user opens Modify Payment for Patient "${modifyPayment.patientId}" Claim "${modifyPayment.claimNo}"
    When user tests decimal 12.345, leading zeros 0005.50, and overflow 999999999999.99 in Copay
    Then Modify Payment should reject invalid Copay without saving corrupted value

  @MPY031 @Boundary @Medium
  Scenario: MPY031 - BVA - Comments boundary length, Arabic Unicode, and today date boundary
    Given user opens Modify Payment for Patient "${modifyPayment.patientId}" Claim "${modifyPayment.claimNo}"
    When user tests Comments boundary lengths, Arabic Unicode, and today date boundary "${modifyPayment.todayDate}"
    Then boundary Comments and today date should save cleanly then restore baseline

  @MPY032 @Edge @High
  Scenario: MPY032 - Edge and Security - XSS SQLi in Comments, refresh discard, and rapid Submit clicks
    Given user opens Modify Payment for Patient "${modifyPayment.patientId}" Claim "${modifyPayment.claimNo}"
    When user tests XSS SQLi in Comments, refreshes to discard unsaved edits, and rapidly clicks Submit 3 times
    Then Modify Payment should remain idempotent with no duplicate records then restore baseline
