@AuthReferral @Regression
Feature: Billing Details - Request Authorization Referral
  As an authorized hospital billing staff user
  I want to create and validate Authorization Referral requests
  So that patient referrals, diagnosis/procedure codes, and referring physicians are recorded accurately

  # Tracked Manual / Known UI Defects (do not mask):
  # @AR028 (@Manual @Defect): Missing client-side Patient Name validation on empty submit (only #doid shows inline error).
  # @AR029 (@Manual @Defect): ICD Search-by dropdown initially renders raw "icddesc" label; description search for "fever"/"pain" returns [].
  # @AR030 (@Manual @Defect): CPT empty search returns blank first row with active "+ Add"; expanded sidebar clips left 60-80px of ICD/CPT modals; Add New mounts nested <form>.
  # @AR039 (@KnownDefect @E2E): Blocked / Route Not Found in UI (404 on /authorization/search for Office Manager).
  # Post-Submit Reset Quirk: After successful Auth/Referral submission, Insurance Name remains on the previously selected patient's insurance (e.g., "Hama Life Silver") instead of resetting to default "SelfPay".
  # Reproduced Known Defects / Stateful Cases tagged @KnownDefect (excluded from default smoke runs without deleting assertions): @AR007, @AR024, @AR034, @AR039, @AR040, @AR047.

  Background:
    Given User launches the application login page
    When User enters valid staff credentials "${staff.username}" and "${staff.password}"
    And User clicks Authorized Login
    Then User should navigate to staff dashboard "${staff.displayName}"

  @AR001 @Smoke @UI
  Scenario: Navigation and initial Request Authorization Referral form layout
    When User navigates to Billing Details Auth Referral page
    Then Request Authorization Referral initial layout and all 5 Diagnosis and 5 Procedure slots should be visible

  @AR002 @Smoke @UI
  Scenario: Default values and read-only enforcement on Request Authorization Referral
    When User navigates to Billing Details Auth Referral page
    Then Request Authorization Referral should show expected defaults and enforce read-only on Patient Name and Insurance Name

  @AR003 @Smoke @Modal
  Scenario: Search by valid Patient ID in Select Patient modal and auto-populate fields
    When User navigates to Billing Details Auth Referral page
    And User searches and selects Auth Referral patient ID "1000350462" from modal
    Then Auth Referral fields should auto-populate for patient "Ahad" with read-only Patient Name and Insurance Name

  @AR004 @Modal
  Scenario Outline: Search by alternate filters in Auth Referral Select Patient modal
    When User navigates to Billing Details Auth Referral page
    And User searches Auth Referral Select Patient modal by "<filterField>" with value "<filterValue>"
    Then Auth Referral Select Patient modal should display matching rows with expected table headers

    Examples:
      | filterField | filterValue        |
      | firstName   | Ahad               |
      | lastName    | Aasif              |
      | ssn         | 7-485963-62-5147-4 |
      | usrname     | ahad               |

  @AR005 @Modal @UI
  Scenario: Clear button resets all Auth Referral Select Patient modal filters without dismissing modal
    When User navigates to Billing Details Auth Referral page
    Then Filling all Auth Referral Select Patient modal filters and clicking Clear should reset inputs while keeping the modal open

  @AR006 @Modal @UI
  Scenario: Select By radio toggle between Regular Search and Statement works cleanly
    When User navigates to Billing Details Auth Referral page
    Then Toggling Select By radio between Statement and Regular Search in Auth Referral modal should work cleanly for patient "1000350462"

  @AR007 @Modal @Negative @KnownDefect
  Scenario Outline: Negative patient search in Auth Referral Select Patient modal renders clean empty state
    When User navigates to Billing Details Auth Referral page
    Then Searching Auth Referral Select Patient modal with negative Patient ID "<negativePid>" should render clean empty state without error toasts

    Examples:
      | negativePid |
      | 9999999999  |
      | @#$%        |
      | [SPACES]    |

  @AR008 @Modal @UI
  Scenario: Re-selecting a different patient overwrites auto-populated fields cleanly
    When User navigates to Billing Details Auth Referral page
    And User searches and selects Auth Referral patient ID "1000350462" from modal
    Then Re-selecting Auth Referral patient ID "1000346540" should overwrite Patient Name, Insurance Name, Rendering Physician, and Location cleanly

  @AR009 @UI
  Scenario: Health Service Request options select and persist cleanly
    When User navigates to Billing Details Auth Referral page
    Then Cycling Health Service Request through "Admission Review,Health Services Review,Specialty Care Review" should persist each selection cleanly

  @AR010 @UI
  Scenario: Health Service Certification options select and persist cleanly
    When User navigates to Billing Details Auth Referral page
    Then Cycling Health Service Certification through "Appeal - Immediate,Appeal - Standard,Cancel,Extension,Initial,Renewal,Revised" should persist each selection cleanly

  @AR011 @UI
  Scenario: Manual overrides to Rendering Physician and Location persist after patient selection
    When User navigates to Billing Details Auth Referral page
    And User searches and selects Auth Referral patient ID "1000350462" from modal
    Then Overriding Rendering Physician and Location manually should retain the selected values

  @AR012 @UI @Validation
  Scenario: Service Date handles past, future, and malformed date entries cleanly
    When User navigates to Billing Details Auth Referral page
    Then Testing past, future, and malformed Service Date values should work without crashing the form

  @AR013 @Smoke @Modal
  Scenario: Single ICD lookup and selection populates Diagnosis 1
    When User navigates to Billing Details Auth Referral page
    And User looks up and selects ICD code "E11" for Diagnosis slot 1
    Then Auth Referral Diagnosis slot 1 should contain "E11"

  @AR014 @Modal
  Scenario: Multiple Diagnosis slots populate independently without overwriting earlier slots
    When User navigates to Billing Details Auth Referral page
    Then Populating Diagnosis slot 1 with "E11", slot 2 with "I10", and verifying slot 5 modal opens should keep slots isolated

  @AR015 @Modal @UI
  Scenario: ICD modal A-Z and All quick-filter tags refresh table cleanly
    When User navigates to Billing Details Auth Referral page
    Then Using ICD modal quick-filter tags "E" and "All" for Diagnosis slot 1 should refresh results cleanly

  @AR016 @Modal @Negative
  Scenario: ICD lookup with non-existent code renders clean empty state
    When User navigates to Billing Details Auth Referral page
    Then Searching ICD modal for non-existent code "ZZZZZ999" should show empty state without error toast

  @AR017 @Smoke @Modal
  Scenario: Single CPT lookup and Add populates Procedure 1
    When User navigates to Billing Details Auth Referral page
    And User looks up and adds CPT code "1124F" for Procedure slot 1
    Then Auth Referral Procedure slot 1 should contain "1124F"

  @AR018 @Modal
  Scenario: Multiple Procedure slots populate independently without overwriting earlier slots
    When User navigates to Billing Details Auth Referral page
    Then Populating Procedure slot 1 with "1124F" and slot 2 with a distinct CPT code should keep slots isolated

  @AR019 @Modal @Negative
  Scenario: CPT lookup with non-existent code renders clean empty state
    When User navigates to Billing Details Auth Referral page
    Then Searching CPT modal for non-existent code "99999ZZ" should show empty state without error toast

  @AR020 @Smoke @UI
  Scenario: Add New Referring Physician checkbox mounts and unmounts all 9 fields cleanly
    When User navigates to Billing Details Auth Referral page
    Then Toggling Add New Referring Physician should disable dropdown, mount all 9 fields with required names, and unmount cleanly

  @AR021 @Validation
  Scenario Outline: Add New Referring Physician mandatory validation blocks missing required names
    When User navigates to Billing Details Auth Referral page
    And User searches and selects Auth Referral patient ID "1000350462" from modal
    Then Submitting Auth Referral with Add New Referring Physician firstName "<firstName>" and lastName "<lastName>" should block with validation errors

    Examples:
      | firstName | lastName |
      |           |          |
      | AUTO_AR_A |          |
      |           | AUTO_AR_B |

  @AR022 @UI
  Scenario: Unchecking Add New after typing handles nested state cleanly without blocking existing dropdown
    When User navigates to Billing Details Auth Referral page
    Then Typing into Add New Referring Physician fields, unchecking, re-checking, and selecting existing Referring Physician should work cleanly

  @AR023 @Validation
  Scenario: Empty-form Submit displays exact Rendering Physician required error
    When User navigates to Billing Details Auth Referral page
    And User clicks Submit on Request Authorization Referral form
    Then Request Authorization Referral should show exact inline error "Select Rendering Physician" under Rendering Physician

  @AR024 @Negative @Validation @KnownDefect
  Scenario Outline: No Of Visits boundary and invalid inputs are rejected or sanitized cleanly
    When User navigates to Billing Details Auth Referral page
    And User searches and selects Auth Referral patient ID "1000350462" from modal
    Then Submitting Auth Referral with No Of Visits "<visits>" should reject or sanitize invalid input cleanly

    Examples:
      | visits |
      | 0      |
      | -5     |
      | abc    |
      | 9999   |
      | 2.5    |

  @AR025 @UI
  Scenario: Cancel discards draft Auth Referral changes cleanly without saving
    When User navigates to Billing Details Auth Referral page
    And User searches and selects Auth Referral patient ID "1000350462" from modal
    Then Populating draft Auth Referral fields with ICD "E11", CPT "1124F", visits "3", and clicking Cancel should discard draft without saving

  # Defect note: Post-submit reset keeps Insurance Name on the previously selected patient's insurance (e.g., "Hama Life Silver") instead of resetting to "SelfPay".
  @AR026 @Smoke @E2E
  Scenario: End-to-end Auth Referral creation with existing Referring Physician
    When User navigates to Billing Details Auth Referral page
    And User creates an Auth Referral for patient "1000350462" with existing Referring Physician, request "Health Services Review", certification "Initial", ICD "E11", CPT "1124F", and visits "2"
    Then Auth Referral submission should display toast "Authorization Referral Request saved successfully!" and reset cleanly

  @AR027 @E2E
  Scenario: End-to-end Auth Referral creation with Add New Referring Physician
    When User navigates to Billing Details Auth Referral page
    And User creates an Auth Referral for patient "1000350462" with a new Datafaker Referring Physician, request "Health Services Review", certification "Initial", ICD "E11", CPT "1124F", and visits "2"
    Then Auth Referral submission should display toast "Authorization Referral Request saved successfully!" and reset cleanly

  @AR031 @Validation
  Scenario: NPI field validates format and length boundaries on Add New Referring Physician
    When User navigates to Billing Details Auth Referral page
    And User searches and selects Auth Referral patient ID "1000350462" from modal
    Then Testing NPI inputs "123,12345678901,ABC1234567,1234567890" on Add New Referring Physician should validate format cleanly

  @AR032 @Validation
  Scenario: Phone No and country prefix selector handle invalid and valid values cleanly
    When User navigates to Billing Details Auth Referral page
    Then Testing Add New Referring Physician country prefix switch and Phone No inputs "abc,123,101234567890123" should handle formatting cleanly

  @AR033 @Validation
  Scenario: Postal Code and Governorate selection handle invalid characters cleanly
    When User navigates to Billing Details Auth Referral page
    Then Selecting Governorate and entering invalid "@#$" and valid "34544" Postal Code on Add New Referring Physician should not crash form

  @AR034 @Validation @Security @KnownDefect
  Scenario Outline: Add New Referring Physician handles whitespace-only, XSS, and special-char names safely
    When User navigates to Billing Details Auth Referral page
    And User searches and selects Auth Referral patient ID "1000350462" from modal
    Then Testing Add New Referring Physician name input "<nameCase>" with value "<nameValue>" should enforce security and validation cleanly

    Examples:
      | nameCase   | nameValue                 |
      | whitespace | [SPACES]                  |
      | xss        | <script>alert(1)</script> |
      | validPunct | O'Connor-Test             |

  @AR035 @Modal @UI
  Scenario: All 5 Diagnosis and 5 Procedure slots populate independently via lookup modals
    When User navigates to Billing Details Auth Referral page
    Then Populating all 5 Diagnosis slots using ICD prefixes "A,E,I,J,M" and all 5 Procedure slots via CPT modal should keep all 10 codes isolated without layout breakage

  @AR036 @Modal @Negative
  Scenario: Duplicate ICD and CPT code entry across slots is handled without crash
    When User navigates to Billing Details Auth Referral page
    And User searches and selects Auth Referral patient ID "1000350462" from modal
    Then Entering duplicate ICD "E11" across slots 1-2 and duplicate CPT "1124F" across slots 1-2 should be handled cleanly without duplicate-key crash

  @AR037 @UI @Negative
  Scenario: Direct manual typing of invalid ICD and CPT codes is validated or rejected cleanly
    When User navigates to Billing Details Auth Referral page
    And User searches and selects Auth Referral patient ID "1000350462" from modal
    Then Typing invalid manual code "INVALID99" directly into Diagnosis 1 and Procedure 1 and submitting should validate or handle cleanly

  @AR038 @UI
  Scenario: Closing Select Patient, ICD, and CPT modals via X or Escape leaves form values untouched
    When User navigates to Billing Details Auth Referral page
    And User searches and selects Auth Referral patient ID "1000350462" from modal
    Then Opening and closing Select Patient, ICD, and CPT modals via X and Escape should preserve existing field values

  # Status: Blocked / Route Not Found in UI (404 on /authorization/search for Office Manager).
  @AR039 @E2E @KnownDefect
  Scenario: Newly created Auth Referral record appears in SearchAuthorizationPage
    When User navigates to Billing Details Auth Referral page
    And User creates an Auth Referral for patient "1000350462" with existing Referring Physician, request "Health Services Review", certification "Initial", ICD "E11", CPT "1124F", and visits "2"
    Then Auth Referral submission should display toast "Authorization Referral Request saved successfully!" and reset cleanly
    And Newly created Auth Referral for patient "1000350462" should appear in Search Authorization results

  @AR040 @E2E @KnownDefect
  Scenario: Newly created Add New Referring Physician persists in existing Referring Physician dropdown
    When User navigates to Billing Details Auth Referral page
    And User creates an Auth Referral for patient "1000350462" with a new Datafaker Referring Physician, request "Health Services Review", certification "Initial", ICD "E11", CPT "1124F", and visits "2"
    Then Auth Referral submission should display toast "Authorization Referral Request saved successfully!" and reset cleanly
    And Newly created AUTO_AR Referring Physician should be selectable in the existing Referring Physician dropdown

  @AR041 @Reliability
  Scenario: Rapid double-click Submit idempotency guard prevents duplicate submissions
    When User navigates to Billing Details Auth Referral page
    And User searches and selects Auth Referral patient ID "1000350462" from modal
    Then Rapidly double-clicking Submit on a valid Auth Referral with ICD "E11" and CPT "1124F" should lock the button and avoid duplicate errors

  @AR042 @UI
  Scenario: Page refresh and browser history navigation reset Auth Referral form safely
    When User navigates to Billing Details Auth Referral page
    And User searches and selects Auth Referral patient ID "1000350462" from modal
    Then Populating Auth Referral with ICD "E11", CPT "1124F", checking Add New, and refreshing should restore clean initial defaults

  @AR043 @UI
  Scenario: Changing patient refreshes previously overridden Rendering Physician and Location
    When User navigates to Billing Details Auth Referral page
    And User searches and selects Auth Referral patient ID "1000350462" from modal
    Then Overriding Rendering Physician and Location then switching to patient "1000346540" should cleanly refresh both dropdowns

  @AR044 @UI
  Scenario: Keyboard accessibility Tab focus order and Enter submit validation on core form
    When User navigates to Billing Details Auth Referral page
    Then Tabbing through core Auth Referral inputs and pressing Enter on empty form should preserve focus order and trigger validation cleanly

  @AR045 @Smoke @E2E
  Scenario: Multiple sequential Auth Referral creates in the same session succeed without stale bleed
    When User navigates to Billing Details Auth Referral page
    Then Creating two sequential Auth Referral records for patient "1000350462" with ICD "E11" and CPT "1124F" should both display "Authorization Referral Request saved successfully!" without stale state

  @AR046 @Modal @UI
  Scenario: Inline field clear x icons and DOB DatePicker in Select Patient modal
    When User navigates to Billing Details Auth Referral page
    Then Testing inline clear icons on Select Patient modal fields and DOB DatePicker navigation should work cleanly

  @AR047 @Modal @UI @KnownDefect
  Scenario: Order By sorting and Sports Type to Club Team Name enablement in Select Patient modal
    When User navigates to Billing Details Auth Referral page
    Then Verifying Order By options "Last Name,First Name,Username,National ID,Patient ID" and Sports Type "Archery" enabling Club Team Name in Select Patient modal should work cleanly
