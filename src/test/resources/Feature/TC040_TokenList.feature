@TokenListModule
Feature: Patient Details - Token List, Create Token and View Modify Token Management
  As an authorized Office Manager
  I want to filter the Token List, create new patient tokens, and view or modify existing tokens
  So that walk-in and follow-up patient queues are accurately tracked and updated

  Background:
    Given User launches the application login page
    When User enters valid staff credentials "${staff.username}" and "${staff.password}"
    And User clicks Authorized Login
    Then User should navigate to staff dashboard "${staff.displayName}"

  # ---------- Access, Layout, Defaults & Navigation ----------
  @TL01 @high
  Scenario: TL01 - Navigate to Token List via Patient Details menu and verify layout
    When User opens Token List module via Patient Details menu
    Then Token List module should open with breadcrumb "Appointment / Token List" and subtitle

  @TL02 @high
  Scenario: TL02 - Token List displays default Location, Physician, today Date, and action buttons
    When User opens Token List module via Patient Details menu
    Then Token List module should display default filters "NEW VALUE HOSPITAL", "All Physicians", today date, and action buttons

  @TL03 @high
  Scenario: TL03 - Token List table displays all 12 expected columns
    When User opens Token List module via Patient Details menu
    Then Token List module table should display all 12 expected columns

  @TL04 @medium
  Scenario: TL04 - Go Back button navigates from Token List to Office Manager Home
    When User opens Token List module via Patient Details menu
    And User clicks Token List module button "Go Back"
    Then Token List module navigation should reach URL containing "/officemanager-home"

  @TL05 @high
  Scenario: TL05 - New Token button opens Select Patient search with source token
    When User opens Token List module via Patient Details menu
    And User clicks Token List module button "New Token"
    Then Token List module navigation should reach URL containing "/patient/search?source=token"

  @TL06 @medium
  Scenario: TL06 - Cancel button on Select Patient for New Token navigates away cleanly
    When User opens Token List module via Patient Details menu
    And User clicks Token List module button "New Token"
    And User clicks Token List module button "Cancel"
    Then Token List module navigation should leave route "/patient/search"

  @TL07 @high
  Scenario: TL07 - Direct unauthenticated access to Token List redirects to login
    Given User opens Token List module route "/appointment/token-list" without logging in
    Then Token List module unauthenticated user should be redirected to login page

  # ---------- Filtering, Search & Clear ----------
  @TL08 @high
  Scenario: TL08 - Filter Token List by Location and Physician Rasool Basir
    When User opens Token List module via Patient Details menu
    And User selects Token List module dropdown "doid" option "Rasool Basir"
    And User clicks Token List module button "Search"
    Then Token List module displayed rows should all match physician "Rasool Basir"

  @TL09 @high
  Scenario: TL09 - Filter Token List by Location and Physician Karan Appi
    When User opens Token List module via Patient Details menu
    And User selects Token List module dropdown "doid" option "Karan Appi"
    And User clicks Token List module button "Search"
    Then Token List module displayed rows should all match physician "Karan Appi"

  @TL10 @medium
  Scenario: TL10 - Switching Location filter between practices updates dropdown cleanly
    When User opens Token List module via Patient Details menu
    And User selects Token List module dropdown "oid" option "COMMON HEALTH - PHARMACY"
    Then Token List module Location dropdown should reflect "COMMON HEALTH - PHARMACY"
    When User selects Token List module dropdown "oid" option "NEW VALUE HOSPITAL"
    Then Token List module Location dropdown should reflect "NEW VALUE HOSPITAL"

  @TL11 @medium
  Scenario: TL11 - Clear button resets Token List Physician filter back to default
    When User opens Token List module via Patient Details menu
    And User selects Token List module dropdown "doid" option "Karan Appi"
    And User clicks Token List module button "Search"
    And User clicks Token List module button "Clear"
    Then Token List module filters should reset to "NEW VALUE HOSPITAL" and "All Physicians"

  @TL12 @medium
  Scenario: TL12 - Filtering Token List by past date with no tokens displays zero rows safely
    When User opens Token List module via Patient Details menu
    And User enters Token List module date "01/01/2020"
    And User clicks Token List module button "Search"
    Then Token List module should safely display zero rows

  @TL13 @medium
  Scenario: TL13 - Filtering Token List by far future date displays zero rows safely
    When User opens Token List module via Patient Details menu
    And User enters Token List module date "12/31/2030"
    And User clicks Token List module button "Search"
    Then Token List module should safely display zero rows

  @TL14 @medium
  Scenario: TL14 - Active token rows display valid Status and Waiting Time HH:MM:SS format
    When User opens Token List module via Patient Details menu
    Then Token List module rows should display valid Status and Waiting Time HH:MM:SS format

  # ---------- Create New Token Workflow & Validations ----------
  @TL15 @high
  Scenario: TL15 - Selecting patient via New Token opens Create New Token with patient details
    When User opens Token List module via Patient Details menu
    And User clicks Token List module button "New Token"
    And User searches and selects patient "Ahad" on Token List module patient search
    Then Create New Token page should display breadcrumb "Home / Token List / New Token" and patient details for "1000350462"

  @TL16 @high
  Scenario: TL16 - Create a new Token with valid Location, Physician, Purpose, and Datafaker notes
    When User opens Token List module route "/appointment/token/create?pid=1000350462" directly
    And User selects Token List module dropdown "oid" option "NEW VALUE HOSPITAL"
    And User selects Token List module dropdown "doid" option "Karan Appi"
    And User selects Token List module dropdown "reason" option "F/U-Follow Up"
    And User enters Token List module notes "${faker.tokenNote}"
    And User clicks Token List module button "Create Token"
    Then Token creation should succeed with confirmation message or redirect to Token List

  @TL17 @medium
  Scenario: TL17 - Create a new Token with optional Notes field left blank
    When User opens Token List module route "/appointment/token/create?pid=1000350462" directly
    And User selects Token List module dropdown "oid" option "NEW VALUE HOSPITAL"
    And User selects Token List module dropdown "doid" option "Rasool Basir"
    And User selects Token List module dropdown "reason" option "F/U-Follow Up"
    And User clicks Token List module button "Create Token"
    Then Token creation should succeed with confirmation message or redirect to Token List

  @TL18 @medium
  Scenario: TL18 - Cancel button on Create New Token discards input and returns to Token List
    When User opens Token List module route "/appointment/token/create?pid=1000350462" directly
    And User enters Token List module notes "${faker.tokenNote}"
    And User clicks Token List module button "Cancel"
    Then Token List module navigation should reach URL containing "/appointment/token-list"

  @TL19 @medium
  Scenario: TL19 - Location with no assigned physicians shows 0 physicians and active Location loads physicians
    When User opens Token List module route "/appointment/token/create?pid=1000350462" directly
    Then Create Token Physician dropdown should show zero options for Location "Hosp Warehouse" and load physicians for "NEW VALUE HOSPITAL"

  @TL20 @high
  Scenario: TL20 - Submitting Create New Token with all mandatory fields blank displays all 3 validation errors
    When User opens Token List module route "/appointment/token/create?pid=1000350462" directly
    And User clicks Token List module button "Create Token"
    Then Create New Token should display all 3 mandatory validation errors

  @TL21 @high
  Scenario: TL21 - Submitting Create New Token with only Location selected blocks on Physician and Purpose
    When User opens Token List module route "/appointment/token/create?pid=1000350462" directly
    And User selects Token List module dropdown "oid" option "NEW VALUE HOSPITAL"
    And User clicks Token List module button "Create Token"
    Then Create New Token should block submission with Physician and Purpose validation errors

  @TL22 @medium
  Scenario: TL22 - Searching non-existent Faker Patient ID on New Token Select Patient returns zero rows
    When User opens Token List module via Patient Details menu
    And User clicks Token List module button "New Token"
    And User searches Patient ID "${faker.invalidTokenPid}" on Token List module patient search
    Then Token List module patient search should return zero rows safely

  @TL23 @medium
  Scenario: TL23 - Searching alphabetic invalid Patient ID on New Token Select Patient returns zero rows safely
    When User opens Token List module via Patient Details menu
    And User clicks Token List module button "New Token"
    And User searches Patient ID "${faker.alphaTokenPid}" on Token List module patient search
    Then Token List module patient search should return zero rows safely

  # ---------- View / Modify Token Sub-Flow (/appointment/token/{id}) ----------
  @TL24 @high
  Scenario: TL24 - Clicking patient link in Token List opens View / Modify Token page
    When User opens Token List module via Patient Details menu
    And User clicks the first patient link on Token List module
    Then View Modify Token page should open with Token details and Update Cancel buttons

  @TL25 @high
  Scenario: TL25 - View / Modify Token Status dropdown lists selectable token statuses
    When User opens Token List module via Patient Details menu
    And User clicks the first patient link on Token List module
    Then View Modify Token Status dropdown should list selectable statuses

  @TL26 @high
  Scenario: TL26 - Updating notes on View / Modify Token saves cleanly
    When User opens Token List module via Patient Details menu
    And User clicks the first patient link on Token List module
    And User enters Token List module notes "${faker.tokenNote}"
    And User clicks Token List module button "Update Token"
    Then Updating Token should succeed cleanly and return to Token List

  @TL27 @medium
  Scenario: TL27 - Cancel button on View / Modify Token discards unsaved changes and returns to Token List
    When User opens Token List module via Patient Details menu
    And User clicks the first patient link on Token List module
    And User enters Token List module notes "${faker.tokenNote}"
    And User clicks Token List module button "Cancel"
    Then Token List module navigation should reach URL containing "/appointment/token-list"

  @TL28 @medium
  Scenario: TL28 - Token List breadcrumb link on View / Modify Token navigates back cleanly
    When User opens Token List module via Patient Details menu
    And User clicks the first patient link on Token List module
    And User clicks Token List module breadcrumb link "Token List"
    Then Token List module navigation should reach URL containing "/appointment/token-list"

  @TL29 @medium
  Scenario: TL29 - Token List breadcrumb link on Create New Token navigates back cleanly
    When User opens Token List module route "/appointment/token/create?pid=1000350462" directly
    And User clicks Token List module breadcrumb link "Token List"
    Then Token List module navigation should reach URL containing "/appointment/token-list"

  # ---------- Security, Responsive & Confirmed QA Defects ----------
  @TL30 @high
  Scenario: TL30 - Direct unauthenticated access to Create Token URL redirects to login
    Given User opens Token List module route "/appointment/token/create?pid=1000350462" without logging in
    Then Token List module unauthenticated user should be redirected to login page

  @TL31 @high
  Scenario: TL31 - XSS payload in Create Token notes is handled safely without alert execution
    When User opens Token List module route "/appointment/token/create?pid=1000350462" directly
    And User enters Token List module notes "<script>alert(1)</script>"
    Then Token List module page should handle invalid or XSS input safely without alert or crash

  @TL32 @high
  Scenario: TL32 - XSS and SQLi payloads in Token query parameters are handled safely
    When User opens Token List module route "/appointment/token/create?pid=%3Cscript%3Ealert(1)%3C/script%3E" directly
    Then Token List module page should handle invalid or XSS input safely without alert or crash

  @TL33 @low
  Scenario: TL33 - Token List responsive layout remains usable at tablet resolution
    When User opens Token List module via Patient Details menu
    And User resizes Token List module viewport to tablet resolution 1024x768
    Then Token List module page should remain usable at tablet resolution without horizontal overflow

  @TL34 @medium @TokenListBug
  Scenario: TL34 - Token List AGE column should display computed patient age when DOB is present
    When User opens Token List module via Patient Details menu
    Then Token List module AGE column should display computed patient age when DOB is present

  @TL35 @medium @TokenListBug
  Scenario: TL35 - Create New Token Sex/Age should show numeric age instead of dash placeholder
    When User opens Token List module route "/appointment/token/create?pid=1000350462" directly
    Then Create New Token Sex/Age display should show numeric age instead of dash placeholder

  @TL36 @low @TokenListBug
  Scenario: TL36 - Purpose of Visit dropdown should use correct spelling PE-Physical instead of PE-Physicial
    When User opens Token List module route "/appointment/token/create?pid=1000350462" directly
    Then Create New Token Purpose of Visit dropdown should not contain spelling typo PE-Physicial

  # ---------- Expanded Positive & Negative Scenarios (TL37 - TL50) ----------
  @TL37 @TokenListExpanded @high
  Scenario: TL37 - Search patient by Last Name on New Token Select Patient and open Create New Token
    When User opens Token List module via Patient Details menu
    And User clicks Token List module button "New Token"
    And User searches and selects patient by "Last" value "Aasif" on Token List module patient search
    Then Create New Token page should display breadcrumb "Home / Token List / New Token" and patient details for "1000350462"

  @TL38 @TokenListExpanded @high
  Scenario: TL38 - Search patient by valid Patient ID on New Token Select Patient and open Create New Token
    When User opens Token List module via Patient Details menu
    And User clicks Token List module button "New Token"
    And User searches and selects patient by "Patient ID" value "1000350462" on Token List module patient search
    Then Create New Token page should display breadcrumb "Home / Token List / New Token" and patient details for "1000350462"

  @TL39 @TokenListExpanded @medium
  Scenario: TL39 - Create New Token Purpose of Visit dropdown lists at least 5 clinical options
    When User opens Token List module route "/appointment/token/create?pid=1000350462" directly
    Then Create New Token Purpose of Visit dropdown should list at least 5 options including "F/U-Follow Up"

  @TL40 @TokenListExpanded @medium
  Scenario: TL40 - Create New Token accepts long multi-sentence Datafaker clinical notes cleanly
    When User opens Token List module route "/appointment/token/create?pid=1000350462" directly
    And User enters Token List module notes "${faker.tokenLongNote}"
    Then Token List module notes textarea should retain entered text

  @TL41 @TokenListExpanded @high
  Scenario: TL41 - View / Modify Token displays populated Physician and Purpose of Visit dropdowns
    When User opens Token List module via Patient Details menu
    And User clicks the first patient link on Token List module
    Then View Modify Token Physician and Purpose dropdowns should be populated and selectable

  @TL42 @TokenListExpanded @medium
  Scenario: TL42 - View / Modify Token accepts long Datafaker notes before Cancel without saving
    When User opens Token List module via Patient Details menu
    And User clicks the first patient link on Token List module
    And User enters Token List module notes "${faker.tokenLongNote}"
    Then Token List module notes textarea should retain entered text
    When User clicks Token List module button "Cancel"
    Then Token List module navigation should reach URL containing "/appointment/token-list"

  @TL43 @TokenListExpanded @high
  Scenario: TL43 - Token List rows display numeric Token No and non-empty core patient columns
    When User opens Token List module via Patient Details menu
    Then Token List module rows should display numeric Token No and non-empty core patient columns

  @TL44 @TokenListExpanded @high
  Scenario: TL44 - Submitting Create Token with Location and Physician but missing Purpose blocks cleanly
    When User opens Token List module route "/appointment/token/create?pid=1000350462" directly
    And User selects Token List module dropdown "oid" option "NEW VALUE HOSPITAL"
    And User selects Token List module dropdown "doid" option "Karan Appi"
    And User clicks Token List module button "Create Token"
    Then Create New Token should block with validation error containing "Please select purpose"

  @TL45 @TokenListExpanded @high
  Scenario: TL45 - Submitting Create Token with Location and Purpose but missing Physician blocks cleanly
    When User opens Token List module route "/appointment/token/create?pid=1000350462" directly
    And User selects Token List module dropdown "oid" option "NEW VALUE HOSPITAL"
    And User selects Token List module dropdown "reason" option "F/U-Follow Up"
    And User clicks Token List module button "Create Token"
    Then Create New Token should block with validation error containing "Please select physician"

  @TL46 @TokenListExpanded @medium
  Scenario: TL46 - Searching special characters in First Name on New Token Select Patient returns zero rows
    When User opens Token List module via Patient Details menu
    And User clicks Token List module button "New Token"
    And User searches patient by "First" value "@#$%^&*" on Token List module patient search without selecting
    Then Token List module patient search should return zero rows safely

  @TL47 @TokenListExpanded @high
  Scenario: TL47 - SQL Injection payload in New Token Select Patient First Name returns zero rows safely
    When User opens Token List module via Patient Details menu
    And User clicks Token List module button "New Token"
    And User searches patient by "First" value "' OR 1=1 --" on Token List module patient search without selecting
    Then Token List module patient search should return zero rows safely

  @TL48 @TokenListExpanded @medium
  Scenario: TL48 - Direct access to Create Token without pid query parameter handles missing patient safely
    When User opens Token List module route "/appointment/token/create" directly
    Then Token List module page should handle invalid or XSS input safely without alert or crash

  @TL49 @TokenListExpanded @medium
  Scenario: TL49 - Direct access to non-existent Token ID handles invalid token gracefully
    When User opens Token List module route "/appointment/token/999999999" directly
    Then Token List module page should handle invalid or XSS input safely without alert or crash

  @TL50 @TokenListExpanded @high
  Scenario: TL50 - Direct unauthenticated access to View / Modify Token URL redirects to login
    Given User opens Token List module route "/appointment/token/368" without logging in
    Then Token List module unauthenticated user should be redirected to login page
