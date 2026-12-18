@Createcase @CaseManagement
Feature: Case Management - Create Pending End-to-End Automation Suite (CM-001 to CM-046)

  # ==================== NAVIGATION & PRACTICE/LOCATION (CM-001 to CM-006) ====================

  @CM-001 @Positive @High
  Scenario: CM-001 Open Case Management menu
    Given Staff user logs into Case Management module with configured credentials
    When User opens the Case Management menu
    Then Case Management menu and its available options should be displayed

  @CM-002 @Positive @High
  Scenario: CM-002 Open Create Pending page
    Given Staff user logs into Case Management module with configured credentials
    When User navigates to Create Pending page from Case Management menu
    Then Create Pending page should open and display all expected form sections

  @CM-003 @Positive @High
  Scenario: CM-003 Verify default Practice Name
    Given Staff user logs into Case Management module with configured credentials
    When User navigates to Create Pending page from Case Management menu
    Then Practice Name field should be populated with the user mapped practice

  @CM-004 @Positive @High
  Scenario: CM-004 Verify Location dropdown values
    Given Staff user logs into Case Management module with configured credentials
    When User navigates to Create Pending page from Case Management menu
    And User reviews available Location options on Create Pending
    Then Available locations for the practice should be displayed

  @CM-005 @Positive @High
  Scenario: CM-005 Select a valid Location
    Given Staff user logs into Case Management module with configured credentials
    When User navigates to Create Pending page from Case Management menu
    And User selects a valid Location on Create Pending
    Then Selected Location should be displayed and retained in the form

  @CM-006 @Negative @High
  Scenario: CM-006 Attempt to proceed without Location
    Given Staff user logs into Case Management module with configured credentials
    When User navigates to Create Pending page from Case Management menu
    And User leaves Location at default unselected and attempts to submit with other mandatory fields completed
    Then Location handling should match configured mandatory or default-All rule without crashing

  # ==================== PATIENT SEARCH (CM-007 to CM-011) ====================

  @CM-007 @Positive @High
  Scenario: CM-007 Search patient using valid name
    Given Staff user logs into Case Management module with configured credentials
    When User navigates to Create Pending page from Case Management menu
    And User clicks Patient Search and searches with valid patient name "a"
    Then Matching patients should be returned and selectable

  @CM-008 @Negative @High
  Scenario: CM-008 Search patient with no matching record
    Given Staff user logs into Case Management module with configured credentials
    When User navigates to Create Pending page from Case Management menu
    And User clicks Patient Search and searches with a synthetic non-existing patient name
    Then No unrelated patient should be returned or selected

  @CM-009 @Negative @Medium
  Scenario: CM-009 Search with blank patient criteria
    Given Staff user logs into Case Management module with configured credentials
    When User navigates to Create Pending page from Case Management menu
    And User clicks Patient Search and searches with blank criteria
    Then System should handle blank patient search safely without selecting an unintended patient

  @CM-010 @Positive @Medium
  Scenario: CM-010 Clear selected patient
    Given Staff user logs into Case Management module with configured credentials
    When User navigates to Create Pending page from Case Management menu
    And User selects a patient from Patient Search for Create Pending
    And User clicks the clear icon in Patient Name on Create Pending
    Then Patient selection should be cleared from the Create Pending form

  @CM-011 @Positive @High
  Scenario: CM-011 Verify selected patient identity
    Given Staff user logs into Case Management module with configured credentials
    When User navigates to Create Pending page from Case Management menu
    And User selects a patient from Patient Search for Create Pending
    Then Selected Patient Name and URL PID should match the patient chosen by the user

  # ==================== PENDING DETAILS (CM-012 to CM-021) ====================

  @CM-012 @Positive @High
  Scenario: CM-012 Verify Pending Status options
    Given Staff user logs into Case Management module with configured credentials
    When User navigates to Create Pending page from Case Management menu
    And User opens Pending Status dropdown on Create Pending
    Then Pending Status options should include Both, Internal, and Client

  @CM-013 @Positive @High
  Scenario: CM-013 Select a valid Pending Status
    Given Staff user logs into Case Management module with configured credentials
    When User navigates to Create Pending page from Case Management menu
    And User selects Pending Status "Internal" on Create Pending
    Then Pending Status "Internal" should be displayed and retained

  @CM-014 @Negative @High
  Scenario: CM-014 Submit without Pending Status
    Given Staff user logs into Case Management module with configured credentials
    When User navigates to Create Pending page from Case Management menu
    And User verifies Pending Status default selection and attempts submit without clearing it
    Then Pending Status should enforce a valid default or block empty submission cleanly

  @CM-015 @Positive @High
  Scenario: CM-015 Verify Pending Type options
    Given Staff user logs into Case Management module with configured credentials
    When User navigates to Create Pending page from Case Management menu
    And User opens Pending Type dropdown on Create Pending
    Then Pending Type dropdown should display Demographics, Superbill, Claim, Payment, Verification, and Statement

  @CM-016 @Positive @High
  Scenario: CM-016 Select each available Pending Type
    Given Staff user logs into Case Management module with configured credentials
    When User navigates to Create Pending page from Case Management menu
    Then Each available Pending Type should be individually selectable and displayed accurately

  @CM-017 @Negative @High
  Scenario: CM-017 Submit without Pending Type
    Given Staff user logs into Case Management module with configured credentials
    When User navigates to Create Pending page from Case Management menu
    And User leaves Pending Type at default Select and attempts to submit with mandatory fields completed
    Then Pending Type handling should match configured optional or mandatory rule cleanly

  @CM-018 @Positive @Medium
  Scenario: CM-018 Enter File Reference Number
    Given Staff user logs into Case Management module with configured credentials
    When User navigates to Create Pending page from Case Management menu
    And User enters a valid synthetic File Reference Number
    Then Entered File Reference Number should be accepted and retained in the form

  @CM-019 @Negative @Medium
  Scenario: CM-019 Enter invalid File Reference Number
    Given Staff user logs into Case Management module with configured credentials
    When User navigates to Create Pending page from Case Management menu
    And User enters unsupported special characters "!@#$%^&*()<script>" in File Reference Number with valid mandatory details
    Then Invalid File Reference Number characters should be rejected or validated before saving

  @CM-020 @Positive @Medium
  Scenario: CM-020 Verify TL verification checkbox
    Given Staff user logs into Case Management module with configured credentials
    When User navigates to Create Pending page from Case Management menu
    And User checks Need to verify by TL checkbox
    Then Need to verify by TL checkbox should show selected state

  @CM-021 @Positive @Medium
  Scenario: CM-021 Create request with TL verification unchecked
    Given Staff user logs into Case Management module with configured credentials
    When User navigates to Create Pending page from Case Management menu
    And User submits a valid pending request with TL verification unchecked
    Then Pending request should be created successfully with a unique Pending ID

  # ==================== ASSIGNMENT (CM-022 to CM-025) ====================

  @CM-022 @Positive @High
  Scenario: CM-022 Open Users selector
    Given Staff user logs into Case Management module with configured credentials
    When User navigates to Create Pending page from Case Management menu
    And User opens Users dropdown on Create Pending
    Then Available assignable users should be displayed

  @CM-023 @Positive @High
  Scenario: CM-023 Assign one user
    Given Staff user logs into Case Management module with configured credentials
    When User navigates to Create Pending page from Case Management menu
    And User assigns 1 valid user from Users dropdown
    Then Assigned 1 user should be displayed and retained in Users field

  @CM-024 @Positive @Medium
  Scenario: CM-024 Assign multiple users
    Given Staff user logs into Case Management module with configured credentials
    When User navigates to Create Pending page from Case Management menu
    And User assigns 2 valid users from Users dropdown
    Then Assigned 2 users should be displayed and retained in Users field

  @CM-025 @Negative @High
  Scenario: CM-025 Submit without assigned user
    Given Staff user logs into Case Management module with configured credentials
    When User navigates to Create Pending page from Case Management menu
    And User leaves Users blank fills valid DOS and Clarification Query and clicks Submit
    Then Submission should be blocked with validation message "Select user to address"

  # ==================== DATE OF SERVICE (CM-026 to CM-028) ====================

  @CM-026 @Positive @High
  Scenario: CM-026 Select valid Date of Service
    Given Staff user logs into Case Management module with configured credentials
    When User navigates to Create Pending page from Case Management menu
    And User selects a valid past Date of Service from calendar picker
    Then Selected Date of Service should be displayed in MM/DD/YYYY format and retained

  @CM-027 @Negative @High
  Scenario: CM-027 Submit without Date of Service
    Given Staff user logs into Case Management module with configured credentials
    When User navigates to Create Pending page from Case Management menu
    And User clears Date of Service fills valid Users and Clarification Query and clicks Submit
    Then Submission should be blocked with validation message "DOS should not be empty"

  @CM-028 @Negative @Boundary @Medium
  Scenario: CM-028 Select future Date of Service
    Given Staff user logs into Case Management module with configured credentials
    When User navigates to Create Pending page from Case Management menu
    And User checks future Date of Service enforcement on Create Pending
    Then Future Date of Service should be disabled in calendar or rejected with clear validation

  # ==================== CLARIFICATION QUERY (CM-029 to CM-032) ====================

  @CM-029 @Positive @High
  Scenario: CM-029 Enter valid Clarification Query
    Given Staff user logs into Case Management module with configured credentials
    When User navigates to Create Pending page from Case Management menu
    And User enters a valid synthetic Clarification Query
    Then Entered Clarification Query should be accepted and remain visible

  @CM-030 @Negative @High
  Scenario: CM-030 Submit with blank Clarification Query
    Given Staff user logs into Case Management module with configured credentials
    When User navigates to Create Pending page from Case Management menu
    And User selects valid Users keeps DOS leaves Clarification Query blank and clicks Submit
    Then Submission should be blocked with validation message "Enter Clarification Query"

  @CM-031 @Positive @Boundary @Medium
  Scenario: CM-031 Enter query with punctuation and special characters
    Given Staff user logs into Case Management module with configured credentials
    When User navigates to Create Pending page from Case Management menu
    And User enters Clarification Query with permitted punctuation "Verify CPT 99213 & ICD-10: E11.9 (Follow-up #2) - 100% covered?"
    Then Permitted punctuation in Clarification Query should be accepted and retained safely

  @CM-032 @Negative @Boundary @Medium
  Scenario: CM-032 Enter query exceeding maximum length
    Given Staff user logs into Case Management module with configured credentials
    When User navigates to Create Pending page from Case Management menu
    And User enters an excessively long 5500-character Clarification Query with valid Users and attempts Submit
    Then Clarification Query should enforce a maximum character length or show clear validation feedback

  # ==================== ATTACHMENTS (CM-033 to CM-035) ====================

  @CM-033 @Positive @High
  Scenario: CM-033 Upload supported attachment
    Given Staff user logs into Case Management module with configured credentials
    When User navigates to Create Pending page from Case Management menu
    And User attaches a supported synthetic TXT file within size limit
    Then Uploaded file name should be visible in Attached Files summary

  @CM-034 @Negative @High
  Scenario: CM-034 Upload unsupported file type
    Given Staff user logs into Case Management module with configured credentials
    When User navigates to Create Pending page from Case Management menu
    And User attempts to attach an unsupported EXE file
    Then Unsupported file type should be rejected with a clear message and not attached

  @CM-035 @Negative @Boundary @Medium
  Scenario: CM-035 Upload file exceeding maximum size
    Given Staff user logs into Case Management module with configured credentials
    When User navigates to Create Pending page from Case Management menu
    And User attempts to attach a file exceeding the 4 MB size limit
    Then Oversized file upload should be blocked with a clear 4 MB size validation message

  # ==================== SUBMISSION, RECOVERY, NAVIGATION, DATA INTEGRITY & SECURITY (CM-036 to CM-046) ====================

  @CM-036 @Positive @Critical
  Scenario: CM-036 Submit with all valid mandatory details
    Given Staff user logs into Case Management module with configured credentials
    When User navigates to Create Pending page from Case Management menu
    And User completes all valid mandatory details with attachment and submits
    Then Pending request should be created successfully with a unique Pending ID

  @CM-037 @Positive @Critical
  Scenario: CM-037 Verify generated Pending ID and saved record
    Given Staff user logs into Case Management module with configured credentials
    When User navigates to Create Pending page from Case Management menu
    And User creates a valid pending request and opens the saved record by Pending ID
    Then Saved pending record should be retrievable and match the submitted values

  @CM-038 @Negative @High
  Scenario: CM-038 Prevent duplicate creation on repeated Submit click
    Given Staff user logs into Case Management module with configured credentials
    When User navigates to Create Pending page from Case Management menu
    And User completes valid mandatory details and rapidly double-clicks Submit on confirmation modal
    Then Only a single pending creation request should be submitted

  @CM-039 @Positive @Recovery @High
  Scenario: CM-039 Retain entered values after validation failure
    Given Staff user logs into Case Management module with configured credentials
    When User navigates to Create Pending page from Case Management menu
    And User fills form values leaves Users blank and clicks Submit
    Then Validation failure should occur while retaining all previously entered valid field values

  @CM-040 @Positive @Medium
  Scenario: CM-040 Cancel pending creation
    Given Staff user logs into Case Management module with configured credentials
    When User navigates to Create Pending page from Case Management menu
    And User enters unsaved data and clicks Cancel on Create Pending
    Then User should leave Create Pending workflow without creating a pending record

  @CM-041 @Positive @Medium
  Scenario: CM-041 Use Back navigation without submitting
    Given Staff user logs into Case Management module with configured credentials
    When User navigates to Create Pending page from Case Management menu
    And User clicks Back without submitting on Create Pending
    Then User should leave Create Pending workflow without creating a pending record

  @CM-042 @Positive @Medium
  Scenario: CM-042 Verify validation clears after correcting field
    Given Staff user logs into Case Management module with configured credentials
    When User navigates to Create Pending page from Case Management menu
    And User triggers missing Users validation then selects a valid User and clicks Submit
    Then Validation should clear and Confirm Pending Creation modal should open

  @CM-043 @Positive @Critical
  Scenario: CM-043 Verify patient, practice and location association
    Given Staff user logs into Case Management module with configured credentials
    When User navigates to Create Pending page from Case Management menu
    And User selects a patient and location creates a pending request and inspects the saved record
    Then Saved pending record should match the selected patient, practice, and location

  @CM-044 @Negative @Critical
  Scenario: CM-044 Attempt Create Pending with unauthorized role
    Given Unauthenticated user opens Case Management browser session
    When Unauthenticated user navigates directly to Create Pending URL
    Then Unauthorized access to Create Pending should be denied and redirected to login

  @CM-045 @Negative @High
  Scenario: CM-045 Submit after session expiry
    Given Staff user logs into Case Management module with configured credentials
    When User navigates to Create Pending page from Case Management menu
    And User fills valid mandatory fields expires session storage and cookies and submits
    Then Expired session submission should be blocked or redirected to login without creating a pending record

  @CM-046 @Positive @Medium
  Scenario: CM-046 Verify form state after successful submission
    Given Staff user logs into Case Management module with configured credentials
    When User navigates to Create Pending page from Case Management menu
    And User submits a valid pending request with TL verification unchecked
    Then Post-submit state should display the generated Pending ID and reset form inputs to prevent silent duplicates
