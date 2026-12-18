@EmergencyRoom
Feature: Patient Details - Emergency Room List and Admission Management
  As an authorized Office Manager
  I want to monitor active Emergency Room admissions, admit new ER patients, and update existing ER admissions
  So that emergency triage, SLA tracking, bed assignment, and CodeBlue alerts work reliably

  Background:
    Given User launches the application login page
    When User enters valid staff credentials "${staff.username}" and "${staff.password}"
    And User clicks Authorized Login
    Then User should navigate to staff dashboard "${staff.displayName}"

  # ---------- Access, Navigation & Emergency Room List View ----------
  @ER01 @high
  Scenario: ER01 - Navigate to Emergency Room List via Patient Details menu and verify layout
    When User navigates to Emergency Room List page
    Then Emergency Room List should open with breadcrumb "Home / Emergency Room List" and subtitle

  @ER02 @high
  Scenario: ER02 - Emergency Room List displays all 8 table columns and active admissions summary
    When User navigates to Emergency Room List page
    Then Emergency Room List should display all 8 expected columns and active admissions count

  @ER03 @medium
  Scenario: ER03 - Refresh button reloads Emergency Room List cleanly
    When User navigates to Emergency Room List page
    And User clicks Emergency Room button "Refresh"
    Then Emergency Room List should remain populated cleanly after refresh

  @ER04 @low
  Scenario: ER04 - Breadcrumb Home link navigates to Office Manager Home
    When User navigates to Emergency Room List page
    And User clicks Emergency Room breadcrumb link "Home"
    Then Emergency Room navigation should reach URL containing "/officemanager-home"

  @ER05 @high
  Scenario: ER05 - New Admission button opens Select Patient search with source ERRoom
    When User navigates to Emergency Room List page
    And User clicks Emergency Room button "New Admission"
    Then Emergency Room navigation should reach URL containing "/patient/search?source=ERRoom"

  @ER06 @medium
  Scenario: ER06 - Cancel button on Select Patient for ER Admission navigates back cleanly
    When User navigates to Emergency Room List page
    And User clicks Emergency Room button "New Admission"
    And User clicks Emergency Room button "Cancel"
    Then Emergency Room navigation should leave route "/patient/search"

  @ER07 @medium
  Scenario: ER07 - Emergency Room List displays active admissions pagination entries footer
    When User navigates to Emergency Room List page
    Then Emergency Room List pagination footer should display entries summary

  @ER08 @high
  Scenario: ER08 - Direct unauthenticated access to Emergency Room List redirects to login
    Given User opens Emergency Room route "/appointment/emergency-room" without logging in
    Then Emergency Room unauthenticated user should be redirected to login page

  # ---------- New Emergency Room Admission Form & Validations ----------
  @ER09 @high
  Scenario: ER09 - Selecting a patient via New Admission opens New Admission form with patient banner
    When User navigates to Emergency Room List page
    And User clicks Emergency Room button "New Admission"
    And User searches and selects patient "Ahad" for New Emergency Room Admission
    Then New Emergency Room Admission page should display breadcrumb "Home / Emergency Room List / New Admission" and patient banner for "Ahad Aasif"

  @ER10 @high
  Scenario: ER10 - New Emergency Room Admission displays default fields, pre-filled Admit Time, and Save/Cancel
    When User opens Emergency Room route "/appointment/er-admit?pid=1000350462" directly
    Then New Emergency Room Admission should display default placeholders, pre-filled Admit Time, and Save Cancel buttons

  @ER11 @high
  Scenario: ER11 - Severity Level dropdown lists triage levels and allows selection
    When User opens Emergency Room route "/appointment/er-admit?pid=1000350462" directly
    Then Emergency Room dropdown "severity" should list selectable options and allow selection

  @ER12 @high
  Scenario: ER12 - Attend within dropdown lists SLA time options and allows selection
    When User opens Emergency Room route "/appointment/er-admit?pid=1000350462" directly
    Then Emergency Room dropdown "allowedTime" should list selectable options and allow selection

  @ER13 @medium
  Scenario: ER13 - Emergency Physician dropdown lists physicians and allows selection
    When User opens Emergency Room route "/appointment/er-admit?pid=1000350462" directly
    Then Emergency Room dropdown "doid" should list selectable options and allow selection

  @ER14 @medium
  Scenario: ER14 - Location dropdown lists practice locations and allows selection
    When User opens Emergency Room route "/appointment/er-admit?pid=1000350462" directly
    Then Emergency Room dropdown "oid" should list selectable options and allow selection

  @ER15 @medium
  Scenario: ER15 - Code Blue Yes and No radio buttons toggle cleanly on New Admission
    When User opens Emergency Room route "/appointment/er-admit?pid=1000350462" directly
    And User toggles Emergency Room Code Blue radio to "Yes" and then "No"
    Then Emergency Room Code Blue radio "No" should be selected

  @ER16 @medium
  Scenario: ER16 - Notes field accepts Datafaker clinical triage notes cleanly
    When User opens Emergency Room route "/appointment/er-admit?pid=1000350462" directly
    And User enters Emergency Room clinical notes "${faker.erNote}"
    Then Emergency Room clinical notes field should retain entered text

  @ER17 @high
  Scenario: ER17 - Submitting blank New Emergency Room Admission displays all 3 mandatory errors
    When User opens Emergency Room route "/appointment/er-admit?pid=1000350462" directly
    And User clicks Emergency Room button "Save"
    Then New Emergency Room Admission should display all 3 mandatory validation errors

  @ER18 @high
  Scenario: ER18 - Submitting New Admission with only Severity Level selected blocks on remaining fields
    When User opens Emergency Room route "/appointment/er-admit?pid=1000350462" directly
    And User selects first option in Emergency Room dropdown "severity"
    And User clicks Emergency Room button "Save"
    Then New Emergency Room Admission should still block on missing Attend within and Emergency Room bed

  @ER19 @medium
  Scenario: ER19 - Cancel button on New Admission discards input and returns to Emergency Room List
    When User opens Emergency Room route "/appointment/er-admit?pid=1000350462" directly
    And User enters Emergency Room clinical notes "${faker.erNote}"
    And User clicks Emergency Room button "Cancel"
    Then Emergency Room navigation should reach URL containing "/appointment/emergency-room"

  # ---------- Edit Admission (Change), Bed Selection & Actions ----------
  @ER20 @high
  Scenario: ER20 - Clicking Change on active admission opens Edit Admission page with pre-filled data
    When User navigates to Emergency Room List page
    And User clicks Change on the first active Emergency Room admission
    Then Edit Emergency Room Admission page should open with pre-filled details and Update Cancel buttons

  @ER21 @medium
  Scenario: ER21 - Edit Admission Severity Level and Attend within dropdowns remain selectable
    When User navigates to Emergency Room List page
    And User clicks Change on the first active Emergency Room admission
    Then Emergency Room dropdown "severity" should list selectable options and allow selection
    And Emergency Room dropdown "allowedTime" should list selectable options and allow selection

  @ER22 @medium
  Scenario: ER22 - Emergency Room List breadcrumb link on Edit Admission navigates back to list
    When User navigates to Emergency Room List page
    And User clicks Change on the first active Emergency Room admission
    And User clicks Emergency Room breadcrumb link "Emergency Room List"
    Then Emergency Room navigation should reach URL containing "/appointment/emergency-room"

  @ER23 @medium
  Scenario: ER23 - Cancel button on Edit Admission discards unsaved note changes and returns to list
    When User navigates to Emergency Room List page
    And User clicks Change on the first active Emergency Room admission
    And User enters Emergency Room clinical notes "${faker.erNote}"
    And User clicks Emergency Room button "Cancel"
    Then Emergency Room navigation should reach URL containing "/appointment/emergency-room"

  @ER24 @high
  Scenario: ER24 - Updating clinical notes on Edit Admission saves cleanly and returns to ER List
    When User navigates to Emergency Room List page
    And User clicks Change on the first active Emergency Room admission
    And User enters Emergency Room clinical notes "${faker.erNote}"
    And User clicks Emergency Room button "Update"
    Then Updating Emergency Room Admission should complete cleanly and return to Emergency Room List

  @ER25 @medium
  Scenario: ER25 - Toggling Code Blue radio on Edit Admission works cleanly without error
    When User navigates to Emergency Room List page
    And User clicks Change on the first active Emergency Room admission
    And User toggles Emergency Room Code Blue radio to "No" and then "Yes"
    Then Emergency Room Code Blue radio "Yes" should be selected

  @ER26 @medium
  Scenario: ER26 - Emergency Room List displays Change action on all rows and CodeBlue on eligible rows
    When User navigates to Emergency Room List page
    Then Emergency Room List rows should display Change action on every row and CodeBlue on eligible rows

  @ER27 @high
  Scenario: ER27 - Selecting an available Emergency Room bed populates selected bed ID
    When User opens Emergency Room route "/appointment/er-admit?pid=1000350462" directly
    And User selects an available Emergency Room bed on New Admission
    Then Emergency Room hidden bed input should be populated with selected bed ID

  @ER28 @medium
  Scenario: ER28 - New Admission Admit Time is pre-filled in MM/DD/YYYY hh:mm AM/PM format
    When User opens Emergency Room route "/appointment/er-admit?pid=1000350462" directly
    Then Emergency Room Admit Time field should match MM/DD/YYYY hh:mm AM/PM format

  # ---------- Security, Boundary, Responsive & Confirmed QA Defects ----------
  @ER29 @high
  Scenario: ER29 - Direct unauthenticated access to ER Admit page redirects to login
    Given User opens Emergency Room route "/appointment/er-admit?pid=1000350462" without logging in
    Then Emergency Room unauthenticated user should be redirected to login page

  @ER30 @high
  Scenario: ER30 - XSS payload in Emergency Room Notes is handled safely without alert execution
    When User opens Emergency Room route "/appointment/er-admit?pid=1000350462" directly
    And User enters Emergency Room clinical notes "<script>alert(1)</script>"
    Then Emergency Room page should handle invalid or XSS input safely without alert or crash

  @ER31 @high
  Scenario: ER31 - XSS and SQL Injection payloads in ER Admit query params are handled safely
    When User opens Emergency Room route "/appointment/er-admit?pid=%3Cscript%3Ealert(1)%3C/script%3E&erId=1%27%20OR%20%271%27=%271" directly
    Then Emergency Room page should handle invalid or XSS input safely without alert or crash

  @ER32 @medium
  Scenario: ER32 - Non-existent Faker Patient ID in ER Admit URL is handled safely without crash
    When User opens Emergency Room route "/appointment/er-admit?pid=${faker.invalidErPid}" directly
    Then Emergency Room page should handle invalid or XSS input safely without alert or crash

  @ER33 @medium
  Scenario: ER33 - Long multi-sentence Datafaker clinical notes are accepted safely in ER Notes
    When User opens Emergency Room route "/appointment/er-admit?pid=1000350462" directly
    And User enters Emergency Room clinical notes "${faker.erLongNote}"
    Then Emergency Room clinical notes field should retain entered text

  @ER34 @low
  Scenario: ER34 - Emergency Room List responsive layout remains usable at tablet resolution
    When User navigates to Emergency Room List page
    And User resizes Emergency Room viewport to tablet resolution 1024x768
    Then Emergency Room List should remain usable at tablet resolution without horizontal overflow

  @ER35 @medium @EmergencyRoomBug
  Scenario: ER35 - Emergency Room List Admitted Date should use consistent MM/DD/YYYY format
    When User navigates to Emergency Room List page
    Then Emergency Room List Admitted Date column should use consistent MM/DD/YYYY format

  @ER36 @medium @EmergencyRoomBug
  Scenario: ER36 - Emergency Room List active admissions should not show severely overdue negative SLA timers
    When User navigates to Emergency Room List page
    Then Emergency Room List active admissions should not show severely overdue negative SLA timers

  # ---------- Expanded Positive & Negative Scenarios (ER37 - ER50) ----------
  @ER37 @EmergencyRoomExpanded @high
  Scenario: ER37 - Search patient by Last Name via New Admission and open New Admission form
    When User navigates to Emergency Room List page
    And User clicks Emergency Room button "New Admission"
    And User searches and selects patient by "Last" value "Aasif" for New Emergency Room Admission
    Then New Emergency Room Admission page should display breadcrumb "Home / Emergency Room List / New Admission" and patient banner for "Ahad Aasif"

  @ER38 @EmergencyRoomExpanded @high
  Scenario: ER38 - Search patient by valid Patient ID via New Admission and open New Admission form
    When User navigates to Emergency Room List page
    And User clicks Emergency Room button "New Admission"
    And User searches and selects patient by "Patient ID" value "1000350462" for New Emergency Room Admission
    Then New Emergency Room Admission page should display breadcrumb "Home / Emergency Room List / New Admission" and patient banner for "Ahad Aasif"

  @ER39 @EmergencyRoomExpanded @medium
  Scenario: ER39 - New Admission Location dropdown lists multiple locations and allows switching
    When User opens Emergency Room route "/appointment/er-admit?pid=1000350462" directly
    Then Emergency Room dropdown "oid" should list selectable options and allow selection

  @ER40 @EmergencyRoomExpanded @medium
  Scenario: ER40 - Edit Admission displays pre-selected Code Blue Yes or No option
    When User navigates to Emergency Room List page
    And User clicks Change on the first active Emergency Room admission
    Then Edit Emergency Room Admission Code Blue should have a pre-selected Yes or No option

  @ER41 @EmergencyRoomExpanded @medium
  Scenario: ER41 - Edit Admission accepts clearing and re-entering Datafaker notes before Cancel
    When User navigates to Emergency Room List page
    And User clicks Change on the first active Emergency Room admission
    And User enters Emergency Room clinical notes "${faker.erNote}"
    Then Emergency Room clinical notes field should retain entered text
    When User clicks Emergency Room button "Cancel"
    Then Emergency Room navigation should reach URL containing "/appointment/emergency-room"

  @ER42 @EmergencyRoomExpanded @medium
  Scenario: ER42 - Emergency Room List breadcrumb link on New Admission returns to list cleanly
    When User opens Emergency Room route "/appointment/er-admit?pid=1000350462" directly
    And User clicks Emergency Room breadcrumb link "Emergency Room List"
    Then Emergency Room navigation should reach URL containing "/appointment/emergency-room"

  @ER43 @EmergencyRoomExpanded @high
  Scenario: ER43 - Every active ER List row displays non-empty Patient Name, Age/Sex, Room, Time, and Physician
    When User navigates to Emergency Room List page
    Then Emergency Room List rows should all display non-empty Patient Name, Age Sex, Room, Time, and Physician

  @ER44 @EmergencyRoomExpanded @medium
  Scenario: ER44 - Searching non-existent Faker Patient ID on ER Select Patient returns zero rows
    When User navigates to Emergency Room List page
    And User clicks Emergency Room button "New Admission"
    And User searches patient by "Patient ID" value "${faker.invalidErPid}" on ER Select Patient without selecting
    Then ER Select Patient search should return zero rows safely

  @ER45 @EmergencyRoomExpanded @medium
  Scenario: ER45 - Searching special characters in First Name on ER Select Patient returns zero rows safely
    When User navigates to Emergency Room List page
    And User clicks Emergency Room button "New Admission"
    And User searches patient by "First" value "@#$%^&*" on ER Select Patient without selecting
    Then ER Select Patient search should return zero rows safely

  @ER46 @EmergencyRoomExpanded @high
  Scenario: ER46 - Submitting New Admission with Severity and Attend within but no ER bed blocks with bed error
    When User opens Emergency Room route "/appointment/er-admit?pid=1000350462" directly
    And User selects first option in Emergency Room dropdown "severity"
    And User selects first option in Emergency Room dropdown "allowedTime"
    And User clicks Emergency Room button "Save"
    Then New Emergency Room Admission should block with validation error containing "Emergency Room bed"

  @ER47 @EmergencyRoomExpanded @high
  Scenario: ER47 - Submitting New Admission with only ER bed selected blocks on missing Severity Level
    When User opens Emergency Room route "/appointment/er-admit?pid=1000350462" directly
    And User selects an available Emergency Room bed on New Admission
    And User clicks Emergency Room button "Save"
    Then New Emergency Room Admission should block with validation error containing "Severity Level"

  @ER48 @EmergencyRoomExpanded @medium
  Scenario: ER48 - Direct access to ER Admit route without pid query param handles missing patient safely
    When User opens Emergency Room route "/appointment/er-admit" directly
    Then Emergency Room page should handle invalid or XSS input safely without alert or crash

  @ER49 @EmergencyRoomExpanded @high
  Scenario: ER49 - SQL Injection payload in ER Notes and ER Select Patient is handled safely
    When User opens Emergency Room route "/appointment/er-admit?pid=1000350462" directly
    And User enters Emergency Room clinical notes "' OR 1=1 --"
    Then Emergency Room page should handle invalid or XSS input safely without alert or crash
    When User opens Emergency Room route "/patient/search?source=ERRoom" directly
    And User searches patient by "First" value "' OR 1=1 --" on ER Select Patient without selecting
    Then ER Select Patient search should return zero rows safely

  @ER50 @EmergencyRoomExpanded @high
  Scenario: ER50 - Direct unauthenticated access to Edit ER Admission URL redirects to login
    Given User opens Emergency Room route "/appointment/er-admit?erId=140&pid=1000346536" without logging in
    Then Emergency Room unauthenticated user should be redirected to login page
