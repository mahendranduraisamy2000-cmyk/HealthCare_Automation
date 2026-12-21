@PreApproval @Regression
Feature: Billing Details - Pre Approval
  As an authorized hospital billing staff user
  I want to create, edit, attach files to, and finalize patient Pre Approvals
  So that pre-authorization requests, diagnosis/procedure codes, and facility transfers are recorded accurately

  # Manual Sign-Off / Defect Verification Checks (PA043 - PA048 — tracked manually, not automated):
  # PA043 (Manual - Defect Proof): Reproduce blank Save / Update PreApproval and capture incrementing ID/toast (e.g., 240/241) for defect sheet.
  # PA044 (Manual - Post-Save State): Visually inspect Diagnosis/Procedure tables and buttons after ID assignment for clipped buttons or overlapping columns.
  # PA045 (Manual - Routing Check): Complete finalisation and inspect redirected claim details page context and status.
  # PA046 (Manual - Data Hygiene): Inspect ICD lookup list for test/seed pollution (e.g., "AmrithAdded icd") and flag hygiene issues.
  # PA047 (Manual - Modals & Sidebar): Open ICD, CPT, and Transfer modals with sidebar expanded to verify left-rail clipping.
  # PA048 (Manual - Cross-Screen): Locate saved Pre Approval ID in Search Pre Approval and confirm header, codes, and status match.

  Background:
    Given User launches the application login page
    When User enters valid staff credentials "${staff.username}" and "${staff.password}"
    And User clicks Authorized Login
    Then User should navigate to staff dashboard "${staff.displayName}"

  # ==================== Entry, Layout & Navigation (PA001 - PA005) ====================

  @PA001 @Smoke @UI
  Scenario: PA001 Pre Approval initial load renders header, encounter blocks, ID 0, today DOS, and action buttons
    When User navigates to Billing Details Pre Approval page
    Then Pre Approval initial layout, read-only ID "0", today DOS, and core action buttons should be visible

  @PA002 @Smoke @UI
  Scenario: PA002 Read-only header identifiers display placeholders and reject direct typing before selection
    When User navigates to Billing Details Pre Approval page
    Then Pre Approval read-only header identifiers should display placeholders and reject direct typing

  @PA003 @UI
  Scenario: PA003 Top-right Cancel exits Pre Approval draft without creating a record
    When User navigates to Billing Details Pre Approval page
    Then Clicking top-right Cancel on Pre Approval should exit draft cleanly without saving

  @PA004 @UI
  Scenario: PA004 Initial Close exits Pre Approval draft without saving
    When User navigates to Billing Details Pre Approval page
    Then Clicking initial Close on Pre Approval should exit draft cleanly without saving

  @PA005 @Smoke @UI
  Scenario: PA005 Search Pre Approval entry opens lookup screen cleanly
    When User navigates to Billing Details Pre Approval page
    Then Clicking Search Pre Approval from top bar should open the lookup screen without errors

  # ==================== Empty Save Validation (PA006) ====================

  @PA006 @Validation @Negative @KnownDefect
  Scenario: PA006 Empty Save Update PreApproval blocks submission and keeps ID at 0
    When User navigates to Billing Details Pre Approval page
    Then Clicking Save Update PreApproval with blank required fields should block submission and keep ID at "0"

  # ==================== Search Patient Flow (PA007 - PA018) ====================

  @PA007 @Smoke @PatientSearch
  Scenario: PA007 Open Search Patient and run default search loads active patients table
    When User navigates to Billing Details Pre Approval page
    Then Opening Search Patient and running default search should display active patients with expected columns

  @PA008 @Smoke @PatientSearch
  Scenario: PA008 Search by dynamic active Patient ID selects cleanly
    When User navigates to Billing Details Pre Approval page
    Then Searching Pre Approval patient by first active Patient ID should display matching row and select cleanly

  @PA009 @PatientSearch
  Scenario: PA009 Search by National ID, First Name, and Last Name displays matching rows
    When User navigates to Billing Details Pre Approval page
    Then Searching Pre Approval patient by active National ID, First Name, and Last Name should return matching rows

  @PA010 @PatientSearch
  Scenario: PA010 Search by Username and Ext Med Rec No filters without errors
    When User navigates to Billing Details Pre Approval page
    Then Searching Pre Approval patient by Username "ahad" and Ext Med Rec No "1" should execute without errors

  @PA011 @PatientSearch
  Scenario: PA011 DOB date picker selection updates calendar and filters cleanly
    When User navigates to Billing Details Pre Approval page
    Then Picking a date in Pre Approval Search Patient DOB picker and searching should filter cleanly

  @PA012 @PatientSearch
  Scenario: PA012 Order By dropdown reorders Search Patient table cleanly
    When User navigates to Billing Details Pre Approval page
    Then Changing Order By dropdown in Pre Approval Search Patient should reorder results cleanly

  @PA013 @PatientSearch @KnownDefect
  Scenario: PA013 Sports Type selection checks Club Team Name enablement
    When User navigates to Billing Details Pre Approval page
    Then Selecting Sports Type "Archery" in Pre Approval Search Patient should enable Club Team Name

  @PA014 @PatientSearch
  Scenario: PA014 Regular Search vs Statement radio toggles cleanly
    When User navigates to Billing Details Pre Approval page
    Then Toggling Statement and Regular Search radios in Pre Approval Search Patient should work cleanly

  @PA015 @PatientSearch
  Scenario: PA015 Clear resets Search Patient filters cleanly
    When User navigates to Billing Details Pre Approval page
    Then Filling multiple Pre Approval Search Patient filters and clicking Clear should reset inputs cleanly

  @PA016 @PatientSearch @Negative @KnownDefect
  Scenario Outline: PA016 Negative Search Patient inputs render clean empty state without error toast
    When User navigates to Billing Details Pre Approval page
    Then Searching Pre Approval Search Patient with negative Patient ID "<negativeInput>" should render clean empty state without errors

    Examples:
      | negativeInput |
      | 9999999999    |
      | @#$%          |
      | [SPACES]      |

  @PA017 @PatientSearch @KnownDefect
  Scenario: PA017 Cancel inside Select Patient returns to Pre Approval without altering fields
    When User navigates to Billing Details Pre Approval page
    Then Clicking Cancel inside Pre Approval Select Patient should return to Pre Approval with untouched fields

  @PA018 @PatientSearch
  Scenario: PA018 New patient inside Select Patient opens Patient Demographics cleanly
    When User navigates to Billing Details Pre Approval page
    Then Clicking New patient in Pre Approval Select Patient should open Patient Demographics cleanly

  # ==================== Patient Auto-Fill & Core Fields (PA019 - PA027) ====================

  @PA019 @Smoke @UI
  Scenario: PA019 Selecting first active patient populates read-only header fields
    When User navigates to Billing Details Pre Approval page
    Then Selecting the first active patient should populate Pre Approval header identifiers and keep them read-only

  @PA020 @UI
  Scenario: PA020 Re-selecting a second distinct active patient overwrites header cleanly
    When User navigates to Billing Details Pre Approval page
    Then Selecting first then second active patient should cleanly overwrite Pre Approval header with no stale data

  @PA021 @UI
  Scenario: PA021 Location selection persists without clearing other inputs
    When User navigates to Billing Details Pre Approval page
    Then Choosing a valid Location on Pre Approval should persist without clearing other fields

  @PA022 @UI
  Scenario: PA022 Rendering Physician selection persists across interactions
    When User navigates to Billing Details Pre Approval page
    Then Choosing a valid Rendering Physician on Pre Approval should persist cleanly

  @PA023 @UI
  Scenario: PA023 Provider Physician selection persists without overriding Rendering Physician
    When User navigates to Billing Details Pre Approval page
    Then Choosing a valid Provider Physician on Pre Approval should persist without overriding Rendering Physician

  @PA024 @UI
  Scenario: PA024 Pre Auth Date DOS edits to past and future valid dates cleanly
    When User navigates to Billing Details Pre Approval page
    Then Editing Pre Auth Date DOS to past and future valid dates should update cleanly

  @PA025 @UI
  Scenario: PA025 Encounter Type options cycle and persist cleanly
    When User navigates to Billing Details Pre Approval page
    Then Cycling Encounter Type options on Pre Approval should persist each selected value

  @PA026 @UI
  Scenario: PA026 Encounter Start Type options cycle and persist cleanly
    When User navigates to Billing Details Pre Approval page
    Then Cycling Encounter Start Type options on Pre Approval should persist each selected value

  @PA027 @UI
  Scenario: PA027 Encounter End Type options cycle and persist cleanly
    When User navigates to Billing Details Pre Approval page
    Then Cycling Encounter End Type options on Pre Approval should persist each selected value

  # ==================== Transfer Facility Modals (PA028 - PA030) ====================

  @PA028 @Modal
  Scenario: PA028 Transfer Start lookup populates Transfer Start Code without touching Transfer End
    When User navigates to Billing Details Pre Approval page
    Then Looking up and selecting a Transfer Start facility should populate Transfer Start Code only

  @PA029 @Modal
  Scenario: PA029 Transfer End lookup populates Transfer End Code without touching Transfer Start
    When User navigates to Billing Details Pre Approval page
    Then Looking up and selecting a Transfer End facility should populate Transfer End Code only

  @PA030 @Modal
  Scenario: PA030 Dismissing Transfer Start and End modals via X leaks no code
    When User navigates to Billing Details Pre Approval page
    Then Opening and closing Transfer Start and Transfer End modals via X should leave both codes empty

  # ==================== Draft Save, Expansion & Double-Click Guard (PA031 - PA032) ====================

  @PA031 @Smoke @E2E
  Scenario: PA031 Valid Pre Approval draft saves, assigns ID greater than 0, and expands controls
    When User navigates to Billing Details Pre Approval page
    Then Saving a valid Pre Approval draft should show success toast, assign ID greater than 0, and expand ICD, CPT, Attach, and Finalize controls

  @PA032 @Reliability @E2E
  Scenario: PA032 Rapid double-click Save Update PreApproval prevents race errors
    When User navigates to Billing Details Pre Approval page
    Then Rapidly double-clicking Save Update PreApproval on a valid draft should avoid duplicate or race errors

  # ==================== Diagnosis / ICD Flows (PA033 - PA037) ====================

  @PA033 @Diagnosis
  Scenario: PA033 ICD modal A-Z and All filters refresh code list cleanly
    When User navigates to Billing Details Pre Approval page
    And User saves a valid Pre Approval draft for the first active patient
    Then Filtering Pre Approval ICD modal via letter "J" and "All" tags should refresh codes cleanly

  @PA034 @Smoke @Diagnosis
  Scenario: PA034 ICD search by code J20.1 and add populates Diagnosis table
    When User navigates to Billing Details Pre Approval page
    And User saves a valid Pre Approval draft for the first active patient
    Then Searching ICD code "J20.1" and adding it should display a matching row in Pre Approval Diagnosis table

  @PA035 @Diagnosis
  Scenario: PA035 ICD search by description keyword updates or shows clean empty state
    When User navigates to Billing Details Pre Approval page
    And User saves a valid Pre Approval draft for the first active patient
    Then Searching Pre Approval ICD modal by description keyword "bronchitis" should update results cleanly without errors

  @PA036 @Diagnosis @Validation
  Scenario: PA036 Missing or invalid ICD shows clear validation feedback
    When User navigates to Billing Details Pre Approval page
    And User saves a valid Pre Approval draft for the first active patient
    Then Clicking Add Diagnosis Code with blank ICD input should display clear validation feedback without adding a row

  @PA037 @Diagnosis
  Scenario: PA037 Multiple diagnosis rows stay distinct and Remove updates table cleanly
    When User navigates to Billing Details Pre Approval page
    And User saves a valid Pre Approval draft for the first active patient
    Then Adding ICD codes "J20.1" and "E11" and removing a row should update Pre Approval Diagnosis table cleanly

  # ==================== Procedures / CPT Flows (PA038 - PA041) ====================

  @PA038 @Procedures
  Scenario: PA038 Add Procedure Codes modal opens with expected defaults
    When User navigates to Billing Details Pre Approval page
    And User saves a valid Pre Approval draft for the first active patient
    Then Opening Add Procedure Codes modal should display today From and To dates, CPT, Units "1", Charges "0.00", and Status "Initiated"

  @PA039 @Smoke @Procedures
  Scenario: PA039 Adding valid CPT procedure renders matching row in Procedures table
    When User navigates to Billing Details Pre Approval page
    And User saves a valid Pre Approval draft for the first active patient
    Then Adding a valid CPT procedure with Units "2", Charges "150.00", and Status "Initiated" should appear in Pre Approval Procedures table

  @PA040 @Procedures @Validation
  Scenario: PA040 Procedure boundary inputs reject blank CPT and invalid charges before row creation
    When User navigates to Billing Details Pre Approval page
    And User saves a valid Pre Approval draft for the first active patient
    Then Submitting Add Procedure with blank CPT and invalid Charges "-50" should reject before appending a row

  @PA041 @Procedures
  Scenario: PA041 Closing Add Procedure Code modal appends no blank row
    When User navigates to Billing Details Pre Approval page
    And User saves a valid Pre Approval draft for the first active patient
    Then Closing Add Procedure Code modal via Close and X should leave Procedures table unchanged

  # ==================== Attachments, Finalize & Claim Routing (PA042) ====================

  @PA042 @Smoke @E2E
  Scenario: PA042 Attach test file, update draft, Finalize for Submission, and Close routes to claim details
    When User navigates to Billing Details Pre Approval page
    And User saves a valid Pre Approval draft for the first active patient
    Then Attaching a test file, updating draft, clicking Finalize for Submission, and clicking Close should route cleanly
