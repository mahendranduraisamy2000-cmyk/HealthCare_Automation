@ScheduleAppointment @Owner_Krishna
Feature: Schedule Appointment
  As an authorized Office Manager
  I want to search patients, view provider schedules, manage appointments, and validate controls
  So that appointment scheduling works reliably and matches expected clinical rules

  Background:
    Given User launches the application login page
    When User enters valid staff credentials "${staff.username}" and "${staff.password}"
    And User clicks Authorized Login
    Then User should navigate to staff dashboard "${staff.displayName}"

  # ---------- Access, Layout & Defaults ----------
  @SA01 @high
  Scenario: SA01 - Page access via menu and breadcrumb display
    When User navigates to Schedule Appointment page
    Then Schedule Appointment page should open with breadcrumb "Home / Schedule Appointment"

  @SA02 @medium
  Scenario: SA02 - Page layout displays all scheduling sections
    When User navigates to Schedule Appointment page
    Then all Schedule Appointment layout sections should be displayed

  @SA03 @medium @ScheduleAppointmentBug
  Scenario: SA03 - Default values on load should include today Date and default Day Time
    When User navigates to Schedule Appointment page
    Then Schedule Appointment defaults should pre-fill today Date and default Day Time

  @SA04 @low
  Scenario: SA04 - Breadcrumb Home link navigates to Office Manager home page
    When User navigates to Schedule Appointment page
    And User clicks Home in Schedule Appointment breadcrumb
    Then User should navigate to Schedule Appointment target URL containing "/officemanager-home"

  @SA05 @high
  Scenario: SA05 - Direct access without login redirects to login page
    Given User opens Schedule Appointment URL directly without logging in
    Then User should be redirected to login page for Schedule Appointment

  # ---------- Patient Search, Selection & Validation ----------
  @SA06 @high
  Scenario: SA06 - Search patient by First and Last Name and select
    When User navigates to Schedule Appointment page
    And User enters "Ahad" into Schedule Appointment field "firstName"
    And User enters "Aasif" into Schedule Appointment field "lastName"
    And User clicks Schedule Appointment button "Search Patient"
    And User selects the first matching patient from search results
    Then Selected Patient panel should display patient "Ahad Aasif" with a Patient ID

  @SA07 @high
  Scenario: SA07 - Search patient by valid National ID and select
    When User navigates to Schedule Appointment page
    And User enters "74859636251474" into Schedule Appointment field "sosec"
    And User clicks Schedule Appointment button "Search Patient"
    And User selects the first matching patient from search results
    Then Selected Patient panel should display patient "Ahad" with a Patient ID

  @SA08 @medium
  Scenario: SA08 - Partial First Name search lists matching patients
    When User navigates to Schedule Appointment page
    And User enters "Ah" into Schedule Appointment field "firstName"
    And User clicks Schedule Appointment button "Search Patient"
    Then Schedule Appointment patient search results should contain "Ahad"

  @SA09 @high @ScheduleAppointmentBug
  Scenario: SA09 - Patient details after selection should populate Phone and readable Category
    When User navigates to Schedule Appointment page
    And User enters "Ahad" into Schedule Appointment field "firstName"
    And User clicks Schedule Appointment button "Search Patient"
    And User selects the first matching patient from search results
    Then Selected Patient details should populate Phone and readable Category name

  @SA10 @high @ScheduleAppointmentBug
  Scenario: SA10 - Search with all fields blank should display validation message without navigating
    When User navigates to Schedule Appointment page
    And User clicks Schedule Appointment button "Search Patient"
    Then Blank Search Patient click should show validation message and stay on Schedule Appointment page

  @SA11 @high
  Scenario: SA11 - Search for non-existent patient shows no results
    When User navigates to Schedule Appointment page
    And User enters "${faker.nonExistentPatient}" into Schedule Appointment field "firstName"
    And User clicks Schedule Appointment button "Search Patient"
    Then Schedule Appointment patient search results should contain "Your search did not yield any results"

  @SA12 @medium
  Scenario: SA12 - Search with letters in National ID returns no results safely
    When User navigates to Schedule Appointment page
    And User enters "ABCDEFGH" into Schedule Appointment field "sosec"
    And User clicks Schedule Appointment button "Search Patient"
    Then Schedule Appointment search should handle invalid input safely without script execution

  @SA13 @low
  Scenario: SA13 - Search with special characters in First Name handled safely
    When User navigates to Schedule Appointment page
    And User enters "@#$%^&*" into Schedule Appointment field "firstName"
    And User clicks Schedule Appointment button "Search Patient"
    Then Schedule Appointment search should handle invalid input safely without script execution

  @SA14 @high
  Scenario: SA14 - Injection payloads in search fields are safely sanitized
    When User navigates to Schedule Appointment page
    And User enters "<script>alert(1)</script>" into Schedule Appointment field "firstName"
    And User enters "' OR 1=1 --" into Schedule Appointment field "lastName"
    And User clicks Schedule Appointment button "Search Patient"
    Then Schedule Appointment search should handle invalid input safely without script execution

  @SA15 @medium
  Scenario: SA15 - Clear button resets all search fields and Selected Patient panel
    When User navigates to Schedule Appointment page
    And User enters "Ahad" into Schedule Appointment field "firstName"
    And User clicks Schedule Appointment button "Search Patient"
    And User selects the first matching patient from search results
    And User clicks Schedule Appointment button "Clear"
    Then Schedule Appointment search fields and Selected Patient panel should be reset

  # ---------- Form Dropdowns, Checkbox & Day Time ----------
  @SA16 @medium
  Scenario: SA16 - Reason dropdown lists and selects appointment reasons
    When User navigates to Schedule Appointment page
    And User opens Schedule Appointment dropdown "proreason"
    Then Schedule Appointment dropdown should list at least 5 options including "F/U-Follow Up"
    When User selects Schedule Appointment dropdown "proreason" option "F/U-Follow Up"
    Then Schedule Appointment dropdown "proreason" should display "F/U-Follow Up"

  @SA17 @medium
  Scenario: SA17 - Slot dropdown lists and selects slot counts
    When User navigates to Schedule Appointment page
    And User opens Schedule Appointment dropdown "slots"
    Then Schedule Appointment dropdown should list at least 2 options including "2"
    When User selects Schedule Appointment dropdown "slots" option "2"
    Then Schedule Appointment dropdown "slots" should display "2"

  @SA18 @low
  Scenario: SA18 - Video Call checkbox is unticked by default
    When User navigates to Schedule Appointment page
    Then Video Call checkbox should be unticked by default

  @SA19 @high
  Scenario: SA19 - Location dropdown lists practice locations and allows selection
    When User navigates to Schedule Appointment page
    And User opens Schedule Appointment dropdown "locationId"
    Then Schedule Appointment dropdown should list at least 2 options including "NEW VALUE HOSPITAL"
    When User selects Schedule Appointment dropdown "locationId" option "New Poly Clinic"
    Then Schedule Appointment dropdown "locationId" should display "New Poly Clinic"

  @SA20 @medium
  Scenario: SA20 - Category dropdown lists and selects patient categories
    When User navigates to Schedule Appointment page
    And User opens Schedule Appointment dropdown "category"
    Then Schedule Appointment dropdown should list at least 3 options including "VIP"
    When User selects Schedule Appointment dropdown "category" option "VIP"
    Then Schedule Appointment dropdown "category" should display "VIP"

  @SA21 @high
  Scenario: SA21 - Day Time dropdowns allow selecting Hour, Minute, and AM/PM
    When User navigates to Schedule Appointment page
    And User selects Schedule Appointment dropdown "hr1" option "08"
    And User selects Schedule Appointment dropdown "min1" option "05"
    And User selects Schedule Appointment dropdown "ampm1" option "AM"
    Then Schedule Appointment dropdown "hr1" should display "08"
    And Schedule Appointment dropdown "min1" should display "05"
    And Schedule Appointment dropdown "ampm1" should display "AM"

  # ---------- Booking, Reschedule, Cancel & Status Controls ----------
  @SA22 @high @ScheduleAppointmentBug
  Scenario: SA22 - Booking with missing Reason should be blocked with validation message
    When User navigates to Schedule Appointment page
    And User enters "Ahad" into Schedule Appointment field "firstName"
    And User clicks Schedule Appointment button "Search Patient"
    And User selects the first matching patient from search results
    And User clicks the last Available slot in the weekly grid
    And User clicks Schedule Appointment button "+ New App"
    Then Booking without Reason should be blocked with a required Reason validation message

  @SA23 @high
  Scenario: SA23 - Book a new appointment via available grid slot with Reason and comment
    When User navigates to Schedule Appointment page
    And User enters "Ahad" into Schedule Appointment field "firstName"
    And User clicks Schedule Appointment button "Search Patient"
    And User selects the first matching patient from search results
    And User clicks an Available slot in the weekly grid
    And User selects Schedule Appointment dropdown "proreason" option "F/U-Follow Up"
    And User enters "${faker.comment}" into Schedule Appointment field "comments"
    And User clicks Schedule Appointment button "+ New App"
    And User confirms appointment booking if confirmation modal appears
    Then Schedule Appointment toast message containing "Appointment created successfully" should be displayed

  @SA24 @high
  Scenario: SA24 - Book without selecting a patient is blocked with message
    When User navigates to Schedule Appointment page
    And User clicks Schedule Appointment button "+ New App"
    Then Schedule Appointment toast message containing "Please select a patient first" should be displayed

  @SA25 @high @ScheduleAppointmentBug
  Scenario: SA25 - Book without selecting a slot should show clear select-slot validation
    When User navigates to Schedule Appointment page
    And User enters "Ahad" into Schedule Appointment field "firstName"
    And User clicks Schedule Appointment button "Search Patient"
    And User selects the first matching patient from search results
    And User clicks Schedule Appointment button "+ New App"
    Then Booking without selecting a slot should show a clear select-slot validation message

  @SA26 @high
  Scenario: SA26 - Reschedule without selecting an appointment is blocked
    When User navigates to Schedule Appointment page
    And User clicks Schedule Appointment button "Resch App"
    Then Schedule Appointment toast message containing "Please select a booked appointment to reschedule" should be displayed

  @SA27 @high
  Scenario: SA27 - Cancel without selecting an appointment is blocked
    When User navigates to Schedule Appointment page
    And User clicks Schedule Appointment button "Cancel App"
    Then Schedule Appointment toast message containing "Please select a booked appointment to cancel" should be displayed

  @SA28 @medium
  Scenario: SA28 - Status dropdown lists appointment statuses
    When User navigates to Schedule Appointment page
    And User opens Schedule Appointment dropdown "newstatus"
    Then Schedule Appointment dropdown should list at least 4 options including "Confirmed"
    When User selects Schedule Appointment dropdown "newstatus" option "Confirmed"
    Then Schedule Appointment dropdown "newstatus" should display "Confirmed"

  @SA29 @medium
  Scenario: SA29 - Change status without an appointment selected displays validation message
    When User navigates to Schedule Appointment page
    And User clicks Schedule Appointment button "Change"
    Then Clicking Change status without selecting an appointment should show a validation message

  # ---------- Balance, Providers, Comments, Authorization & Follow Up ----------
  @SA30 @medium
  Scenario: SA30 - Pat Balance field is read-only
    When User navigates to Schedule Appointment page
    Then Pat Balance field should be read-only

  @SA31 @medium
  Scenario: SA31 - Pat Trans without a patient selected is blocked
    When User navigates to Schedule Appointment page
    And User clicks Schedule Appointment button "Pat Trans"
    Then Schedule Appointment toast message containing "Select patient first" should be displayed

  @SA32 @medium
  Scenario: SA32 - Ref Provider and Pri Provider dropdowns list and select providers
    When User navigates to Schedule Appointment page
    And User selects first option in Schedule Appointment dropdown "refdoid"
    And User selects first option in Schedule Appointment dropdown "pridoid"
    Then Schedule Appointment dropdown "refdoid" should not show placeholder "Select Provider"
    And Schedule Appointment dropdown "pridoid" should not show placeholder "Select Provider"

  @SA33 @low
  Scenario: SA33 - Clear Comment button empties the Comments box
    When User navigates to Schedule Appointment page
    And User enters "${faker.comment}" into Schedule Appointment field "comments"
    And User clicks Schedule Appointment button "Clear Comment"
    Then Schedule Appointment Comments field should be empty

  @SA34 @medium
  Scenario: SA34 - Authorization without a patient selected is blocked
    When User navigates to Schedule Appointment page
    And User clicks Schedule Appointment button "Authorization"
    Then Schedule Appointment toast message containing "Select Patient" should be displayed

  @SA35 @high
  Scenario: SA35 - Next Available button opens Next Available Slots modal
    When User navigates to Schedule Appointment page
    And User clicks Schedule Appointment button "Next Available"
    Then Schedule Appointment modal with title containing "Next Available Slots" should open

  # ---------- Weekly Grid & Right Slot Panel ----------
  @SA36 @high
  Scenario: SA36 - Weekly grid loads 7 days with 20-minute available slots
    When User navigates to Schedule Appointment page
    Then Weekly scheduling grid should display 7 days with 20-minute time slots

  @SA37 @high
  Scenario: SA37 - Grid next and previous arrows navigate weekly date range
    When User navigates to Schedule Appointment page
    And User navigates forward and back in the weekly grid
    Then Weekly grid day headers should update to the new date range

  @SA38 @high
  Scenario: SA38 - Grid Location and Physician filters refresh grid
    When User navigates to Schedule Appointment page
    And User changes Grid Physician filter to another physician
    Then Grid Physician filter should update from the initial physician

  @SA39 @high
  Scenario: SA39 - Clicking an Available grid slot syncs Date, Day Time, and Right Slot Panel
    When User navigates to Schedule Appointment page
    And User clicks an Available slot in the weekly grid
    Then Appointment Date, Day Time, and Right Slot Panel should sync with the selected slot

  @SA40 @medium
  Scenario: SA40 - Select Slot without choosing a slot displays validation message
    When User navigates to Schedule Appointment page
    And User clicks Schedule Appointment button "Select Slot"
    Then Schedule Appointment toast message containing "Please select a slot from the grid first" should be displayed

  # ---------- Top Action Toolbar & Responsive Layout ----------
  @SA41 @high
  Scenario: SA41 - Pat Appts opens patient appointments list for selected patient
    When User navigates to Schedule Appointment page
    And User enters "Ahad" into Schedule Appointment field "firstName"
    And User clicks Schedule Appointment button "Search Patient"
    And User selects the first matching patient from search results
    And User clicks Schedule Appointment button "Pat Appts"
    Then User should navigate to Schedule Appointment target URL containing "/patient/view-appointment"

  @SA42 @medium
  Scenario: SA42 - Appts Req and Pre App Req open their respective pages
    When User navigates to Schedule Appointment page
    And User clicks Schedule Appointment button "Appts Req"
    Then User should navigate to Schedule Appointment target URL containing "/appointment/request"
    When User navigates to Schedule Appointment page
    And User clicks Schedule Appointment button "Pre App Req"
    Then User should navigate to Schedule Appointment target URL containing "/appointment/pre-approval"

  @SA43 @medium
  Scenario: SA43 - Bed Allocate button opens Bed Allocation page
    When User opens Schedule Appointment with selected patient "1000354577"
    And User clicks Schedule Appointment button "+ Bed Allocate"
    Then User should navigate to Schedule Appointment target URL containing "/appointment/bed-allocate"

  @SA44 @medium
  Scenario: SA44 - Pat Appts and Change Info without a patient selected are blocked
    When User navigates to Schedule Appointment page
    And User clicks Schedule Appointment button "Pat Appts"
    Then Schedule Appointment toast message containing "Select a patient first" should be displayed
    When User clicks Schedule Appointment button "Change Info"
    Then Schedule Appointment toast message containing "Select a patient first" should be displayed

  @SA45 @medium @ScheduleAppointmentBug
  Scenario: SA45 - Pat Info without a patient selected should be blocked
    When User navigates to Schedule Appointment page
    And User clicks Schedule Appointment button "Pat Info"
    Then Clicking Pat Info without a patient selected should block with a message

  @SA46 @medium @ScheduleAppointmentBug
  Scenario: SA46 - Print Superbill without an appointment selected should be blocked
    When User navigates to Schedule Appointment page
    And User clicks Schedule Appointment button "Print Superbill"
    Then Clicking Print Superbill without an appointment selected should block with a message

  @SA47 @low
  Scenario: SA47 - Responsive layout remains usable at tablet resolution
    When User navigates to Schedule Appointment page
    And User resizes browser viewport to tablet width 1024x768
    Then Schedule Appointment page should remain usable at tablet resolution

  @SA125 @ScheduleAppointmentExpanded @medium
  Scenario: SA125 - Video Call checkbox toggles ON and back OFF cleanly
    When User navigates to Schedule Appointment page
    And User toggles Video Call checkbox ON and back OFF
    Then Video Call checkbox should return to unchecked state

  @SA126 @ScheduleAppointmentExpanded @medium
  Scenario: SA126 - Pat Copay field is read-only with default value 0.00
    When User navigates to Schedule Appointment page
    Then Pat Copay field should be read-only with default value "0.00"

  @SA127 @ScheduleAppointmentExpanded @medium
  Scenario: SA127 - Copay button without a patient selected is blocked with validation toast
    When User navigates to Schedule Appointment page
    And User clicks Schedule Appointment button "Copay"
    Then Sub-module toast containing "Select patient first" should appear

  @SA128 @ScheduleAppointmentExpanded @ScheduleAppointmentBug @medium
  Scenario: SA128 - Modify button without a patient selected should display a validation toast
    When User navigates to Schedule Appointment page
    And User clicks Schedule Appointment button "Modify"
    Then Clicking Modify without selecting an appointment should show a validation toast

  @SA129 @ScheduleAppointmentExpanded @high
  Scenario: SA129 - Pat Trans with selected patient navigates to Patient Transactions page
    When User opens Schedule Appointment with selected patient "1000354577"
    And User clicks Schedule Appointment button "Pat Trans"
    Then User should navigate to Schedule Appointment target URL containing "/patient/transactions?pid=1000354577"

  @SA130 @ScheduleAppointmentExpanded @high
  Scenario: SA130 - Authorization with selected patient navigates to Create Authorization page
    When User opens Schedule Appointment with selected patient "1000354577"
    And User clicks Schedule Appointment button "Authorization"
    Then User should navigate to Schedule Appointment target URL containing "/authorization/create/1000354577"

  @SA131 @ScheduleAppointmentExpanded @medium
  Scenario: SA131 - Follow Up Config section displays default F/Up, for, After controls and Next Available
    When User navigates to Schedule Appointment page
    Then Follow Up Config section should display default F/Up, for, After controls and Next Available button

  @SA132 @ScheduleAppointmentExpanded @medium
  Scenario: SA132 - Comments field handles long Datafaker text with XSS safely and clears cleanly
    When User navigates to Schedule Appointment page
    And User enters long Faker text and XSS payload into Schedule Appointment Comments and clears it
    Then Schedule Appointment Comments should be cleared safely without script execution

  @SA133 @ScheduleAppointmentExpanded @medium
  Scenario: SA133 - Selected Patient panel defaults to No Patient Selected and populates via direct pid
    When User navigates to Schedule Appointment page
    Then Selected Patient panel should display "No Patient Selected" by default
    When User opens Schedule Appointment with selected patient "1000354577"
    Then Schedule Appointment Patient ID input should be populated with "1000354577"

  # ---------- Patient Appointments List Submodule (Pat Appts) ----------
  @SA48 @PatientAppointmentList @high
  Scenario: SA48 - Patient Appointments List displays header, Patient Information card, and all 8 columns
    When User navigates to Schedule Appointment page
    And User enters "Jeeva" into Schedule Appointment field "firstName"
    And User clicks Schedule Appointment button "Search Patient"
    And User selects the first matching patient from search results
    And User clicks Schedule Appointment button "Pat Appts"
    Then Patient Appointments List page should load with header, Patient Information for "Jeeva raj", and all 8 columns

  @SA49 @PatientAppointmentList @high
  Scenario: SA49 - Patient Appointments List pagination navigates between pages and back
    When User navigates to Schedule Appointment page
    And User enters "Jeeva" into Schedule Appointment field "firstName"
    And User clicks Schedule Appointment button "Search Patient"
    And User selects the first matching patient from search results
    And User clicks Schedule Appointment button "Pat Appts"
    And User navigates to page 2 and back to page 1 in Patient Appointments List
    Then Patient Appointments List should return to Page 1 with original first appointment

  @SA50 @PatientAppointmentList @high
  Scenario: SA50 - Go Back button returns to Schedule Appointment preserving selected patient
    When User navigates to Schedule Appointment page
    And User enters "Jeeva" into Schedule Appointment field "firstName"
    And User clicks Schedule Appointment button "Search Patient"
    And User selects the first matching patient from search results
    And User clicks Schedule Appointment button "Pat Appts"
    And User clicks Go Back on Patient Appointments List
    Then User should return to Schedule Appointment with patient "Jeeva" still selected

  @SA51 @PatientAppointmentList @high
  Scenario: SA51 - Cancel confirmation modal dismisses safely when clicking No
    When User navigates to Schedule Appointment page
    And User enters "Jeeva" into Schedule Appointment field "firstName"
    And User clicks Schedule Appointment button "Search Patient"
    And User selects the first matching patient from search results
    And User clicks Schedule Appointment button "Pat Appts"
    And User clicks Cancel on the first row in Patient Appointments List
    Then Cancel confirmation modal "Confirm Cancel Appointment" should appear with No and Yes, Cancel buttons
    When User clicks modal button "No" on Patient Appointments List
    Then Cancel confirmation modal should close and appointment status should remain unchanged

  @SA52 @PatientAppointmentList @high
  Scenario: SA52 - End-to-end Book appointment, verify in Patient Appointments List, and cancel via Yes, Cancel
    When User navigates to Schedule Appointment page
    And User enters "Ahad" into Schedule Appointment field "firstName"
    And User clicks Schedule Appointment button "Search Patient"
    And User selects the first matching patient from search results
    And User clicks the last Available slot in the weekly grid
    And User selects Schedule Appointment dropdown "proreason" option "F/U-Follow Up"
    And User enters "${faker.comment}" into Schedule Appointment field "comments"
    And User clicks Schedule Appointment button "+ New App"
    And User confirms appointment booking if confirmation modal appears
    Then Schedule Appointment toast message containing "Appointment created successfully" should be displayed
    When User clicks Schedule Appointment button "Pat Appts"
    And User confirms cancellation of the top appointment in Patient Appointments List
    Then Cancelled appointment toast "Appointment cancelled successfully" should appear and row status should update to "C"

  @SA53 @PatientAppointmentList @medium
  Scenario: SA53 - Direct access with missing, non-existent, and alphabetic Patient ID handled safely
    When User opens Patient Appointments List directly with query ""
    Then Patient Appointments List should safely display empty message "No appointments found for this patient."
    When User opens Patient Appointments List directly with query "?pid=${faker.invalidPatientId}"
    Then Schedule Appointment toast message containing "Failed to load patient appointments" should be displayed
    And Patient Appointments List should safely display empty message "No appointments found for this patient."
    When User opens Patient Appointments List directly with query "?pid=${faker.alphaPatientId}"
    Then Schedule Appointment toast message containing "Failed to load patient appointments" should be displayed
    And Patient Appointments List should safely display empty message "No appointments found for this patient."

  @SA54 @PatientAppointmentList @high
  Scenario: SA54 - XSS in patientName query param is sanitized and unauthenticated access redirects to login
    When User opens Patient Appointments List directly with query "?pid=1000354577&patientName=%3Cscript%3Ealert(1)%3C/script%3E"
    Then Patient Appointments List should sanitize XSS and display real patient name "Jeeva raj"
    When User opens Patient Appointments List directly without login for patient "1000354577"
    Then User should be redirected to login page for Schedule Appointment

  @SA55 @PatientAppointmentList @low
  Scenario: SA55 - Patient Appointments List responsive layout remains usable at tablet resolution
    When User opens Patient Appointments List directly with query "?pid=1000354577&patientName=Jeeva%20raj"
    And User resizes browser viewport to tablet width 1024x768
    Then Patient Appointments List page should remain usable at tablet resolution without overflow

  @SA56 @PatientAppointmentList @high @ScheduleAppointmentBug
  Scenario: SA56 - Clicking Reschedule should open working Reschedule Appointment page instead of 404
    When User opens Patient Appointments List directly with query "?pid=1000354577&patientName=Jeeva%20raj"
    And User clicks Reschedule on the first row in Patient Appointments List
    Then Reschedule action should open a working Reschedule Appointment page instead of 404

  @SA57 @PatientAppointmentList @high @ScheduleAppointmentBug
  Scenario: SA57 - Already cancelled appointment should disable Cancel and Reschedule buttons
    When User opens Patient Appointments List directly with query "?pid=1000350462&patientName=Ahad%20Aasif"
    Then Already cancelled appointment in Patient Appointments List should disable Cancel and Reschedule buttons

  @SA58 @PatientAppointmentList @medium @ScheduleAppointmentBug
  Scenario: SA58 - Pagination page size selector should update rows displayed when selecting 20 / page
    When User opens Patient Appointments List directly with query "?pid=1000354577&patientName=Jeeva%20raj"
    And User selects page size "20 / page" in Patient Appointments List
    Then Patient Appointments List should update to show more than 10 rows and display "20 / page"

  @SA59 @PatientAppointmentList @low @ScheduleAppointmentBug
  Scenario: SA59 - Patient Information card DOB should match MM/DD/YYYY format used across Schedule Appointment
    When User opens Patient Appointments List directly with query "?pid=1000354577&patientName=Jeeva%20raj"
    Then Patient Information card DOB should use MM/DD/YYYY format matching Schedule Appointment

  @SA60 @PatientAppointmentList @medium @ScheduleAppointmentBug
  Scenario: SA60 - Past-date appointments should disable Reschedule and Cancel buttons
    When User opens Patient Appointments List directly with query "?pid=1000349776&patientName=ASI%20patient"
    Then Past-date appointments in Patient Appointments List should disable Reschedule and Cancel buttons

  @SA134 @PatientAppointmentList @ScheduleAppointmentExpanded @medium
  Scenario: SA134 - Patient Appointments List Patient Information card displays structured metadata labels
    When User opens Patient Appointments List directly with query "?pid=1000354577&patientName=Jeeva%20raj"
    Then Patient Appointments List card should display Patient ID, Name, DOB, and Phone labels for "1000354577"

  @SA135 @PatientAppointmentList @ScheduleAppointmentExpanded @medium
  Scenario: SA135 - Patient Appointments List rows consistently render Reschedule and Cancel actions
    When User opens Patient Appointments List directly with query "?pid=1000354577&patientName=Jeeva%20raj"
    Then Patient Appointments List rows should all display Reschedule and Cancel action controls

  @SA136 @PatientAppointmentList @ScheduleAppointmentExpanded @high
  Scenario: SA136 - SQL Injection payload in Patient Appointments List pid query param is handled safely
    When User opens Schedule Appointment sub-module route "/patient/view-appointment?pid=1000354577%27%20OR%20%271%27=%271" directly
    Then Sub-module page should handle invalid or XSS input safely without alert or crash

  # ---------- 2. Appointment Request Submodule (Appts Req) ----------
  @SA61 @AppointmentRequest @ScheduleAppointmentSubmodules @high
  Scenario: SA61 - Appointment Request opens Confirm Patient Appointments with headers and controls
    When User navigates to Schedule Appointment page
    And User clicks Schedule Appointment button "Appts Req"
    Then Appointment Request page should display Confirm Patient Appointments heading and controls

  @SA62 @AppointmentRequest @ScheduleAppointmentSubmodules @high
  Scenario: SA62 - Confirming Appointment Request with no choice selected shows validation toast
    When User navigates to Schedule Appointment page
    And User clicks Schedule Appointment button "Appts Req"
    And User clicks sub-module button "Confirm Appointment(s)"
    Then Sub-module toast containing "Please select at least one appointment date/time choice" should appear

  @SA63 @AppointmentRequest @ScheduleAppointmentSubmodules @medium
  Scenario: SA63 - Back to Scheduler button returns from Appointment Request to Schedule Appointment
    When User navigates to Schedule Appointment page
    And User clicks Schedule Appointment button "Appts Req"
    And User clicks sub-module button "Back to Scheduler"
    Then User should navigate to Schedule Appointment target URL containing "/appointment/new-horizontal"

  @SA64 @AppointmentRequest @ScheduleAppointmentSubmodules @high
  Scenario: SA64 - Direct unauthenticated access to Appointment Request redirects to login
    When User opens Schedule Appointment sub-module route "/appointment/request" without login
    Then User should be redirected to login page for Schedule Appointment

  @SA65 @AppointmentRequest @ScheduleAppointmentSubmodules @medium @ScheduleAppointmentBug
  Scenario: SA65 - Appointment Request slots should not contain malformed ranges or stale 2023 dates
    When User navigates to Schedule Appointment page
    And User clicks Schedule Appointment button "Appts Req"
    Then Appointment Request date-time slots should not contain malformed ranges or stale 2023 dates

  @SA66 @AppointmentRequest @ScheduleAppointmentSubmodules @medium
  Scenario: SA66 - Cancel button on Appointment Request navigates back cleanly
    When User navigates to Schedule Appointment page
    And User clicks Schedule Appointment button "Appts Req"
    And User clicks sub-module button "Cancel"
    Then User should navigate away from "/appointment/request"

  @SA67 @AppointmentRequest @ScheduleAppointmentSubmodules @medium
  Scenario: SA67 - Appointment Request table displays all 7 columns and selectable radio controls
    When User navigates to Schedule Appointment page
    And User clicks Schedule Appointment button "Appts Req"
    Then Appointment Request table should display all 7 columns and selectable radio controls

  @SA68 @AppointmentRequest @ScheduleAppointmentSubmodules @medium
  Scenario: SA68 - Invalid and XSS query parameters on Appointment Request are handled safely
    When User opens Schedule Appointment sub-module route "/appointment/request?oid=ABCDE&phid=%3Cscript%3Ealert(1)%3C/script%3E" directly
    Then Sub-module page should handle invalid or XSS input safely without alert or crash

  @SA137 @AppointmentRequest @ScheduleAppointmentSubmodules @ScheduleAppointmentExpanded @medium
  Scenario: SA137 - Selecting Date/Time radio choice in Appointment Request highlights selection cleanly
    When User navigates to Schedule Appointment page
    And User clicks Schedule Appointment button "Appts Req"
    And User selects the first Date/Time radio choice in Appointment Request
    Then Selected Appointment Request radio choice should remain checked

  @SA138 @AppointmentRequest @ScheduleAppointmentSubmodules @ScheduleAppointmentExpanded @low
  Scenario: SA138 - Appointment Request responsive layout remains usable at tablet resolution
    When User navigates to Schedule Appointment page
    And User clicks Schedule Appointment button "Appts Req"
    And User resizes browser viewport to tablet width 1024x768
    Then Sub-module page heading "Confirm Patient Appointments" should remain usable at tablet resolution without overflow

  @SA139 @AppointmentRequest @ScheduleAppointmentSubmodules @ScheduleAppointmentExpanded @high
  Scenario: SA139 - SQL Injection payload in Appointment Request query params is handled safely
    When User opens Schedule Appointment sub-module route "/appointment/request?oid=1%27%20OR%20%271%27=%271" directly
    Then Sub-module page should handle invalid or XSS input safely without alert or crash

  # ---------- 3. Patient Information Submodule (Pat Info) ----------
  @SA69 @PatientInformation @ScheduleAppointmentSubmodules @high
  Scenario: SA69 - Pat Info opens Print Patient Info with breadcrumb and pre-filled Patient ID
    When User opens Schedule Appointment with selected patient "1000354577"
    And User clicks Schedule Appointment button "Pat Info"
    Then Print Patient Info page should display breadcrumb "Patient Details / Print Patient Info" and pre-filled Patient ID "1000354577"

  @SA70 @PatientInformation @ScheduleAppointmentSubmodules @medium
  Scenario: SA70 - Go Back returns from Print Patient Info to Schedule Appointment
    When User opens Schedule Appointment with selected patient "1000354577"
    And User clicks Schedule Appointment button "Pat Info"
    And User clicks sub-module button "Go Back"
    Then User should navigate to Schedule Appointment target URL containing "/appointment/new-horizontal"

  @SA71 @PatientInformation @ScheduleAppointmentSubmodules @high
  Scenario: SA71 - Direct unauthenticated access to Print Patient Info redirects to login
    When User opens Schedule Appointment sub-module route "/patient/print-info?pid=1000354577" without login
    Then User should be redirected to login page for Schedule Appointment

  @SA72 @PatientInformation @ScheduleAppointmentSubmodules @medium @ScheduleAppointmentBug
  Scenario: SA72 - Clear button on Print Patient Info should reset pre-filled Patient ID field
    When User opens Schedule Appointment with selected patient "1000354577"
    And User clicks Schedule Appointment button "Pat Info"
    And User clicks sub-module button "Clear"
    Then Print Patient Info Patient ID field should be empty after clicking Clear

  @SA73 @PatientInformation @ScheduleAppointmentSubmodules @medium @ScheduleAppointmentBug
  Scenario: SA73 - Print Patient Info Location dropdown should display readable Location Name
    When User opens Schedule Appointment with selected patient "1000354577"
    And User clicks Schedule Appointment button "Pat Info"
    Then Print Patient Info Location dropdown should display readable location name instead of numeric ID

  @SA74 @PatientInformation @ScheduleAppointmentSubmodules @medium
  Scenario: SA74 - Search button on Print Patient Info opens Select Patient search page
    When User opens Schedule Appointment with selected patient "1000354577"
    And User clicks Schedule Appointment button "Pat Info"
    And User clicks sub-module button "Search"
    Then User should navigate to Schedule Appointment target URL containing "/patient/search"

  @SA75 @PatientInformation @ScheduleAppointmentSubmodules @medium
  Scenario: SA75 - Invalid and XSS Patient ID on Print Patient Info handled safely
    When User opens Schedule Appointment sub-module route "/patient/print-info?pid=%3Cscript%3Ealert(1)%3C/script%3E" directly
    Then Sub-module page should handle invalid or XSS input safely without alert or crash

  @SA76 @PatientInformation @ScheduleAppointmentSubmodules @medium
  Scenario: SA76 - Print Report button provides feedback on Print Patient Info
    When User opens Schedule Appointment with selected patient "1000354577"
    And User clicks Schedule Appointment button "Pat Info"
    And User clicks sub-module button "Clear"
    And User clicks sub-module button "Print Report"
    Then Clicking Print Report with blank Patient ID should display a required Patient ID validation message

  @SA140 @PatientInformation @ScheduleAppointmentSubmodules @ScheduleAppointmentExpanded @medium
  Scenario: SA140 - Print Patient Info displays Location, Patient ID input, and all action buttons
    When User opens Schedule Appointment with selected patient "1000354577"
    And User clicks Schedule Appointment button "Pat Info"
    Then Print Patient Info page should display Practice, Location, Patient ID input, and all action buttons

  @SA141 @PatientInformation @ScheduleAppointmentSubmodules @ScheduleAppointmentExpanded @ScheduleAppointmentBug @medium
  Scenario: SA141 - Print Patient Info should accept manual Patient ID entry when opened directly
    When User opens Schedule Appointment sub-module route "/patient/print-info" directly
    And User manually enters Patient ID "1000354577" on Print Patient Info
    Then Print Patient Info Patient ID field should retain value "1000354577"

  @SA142 @PatientInformation @ScheduleAppointmentSubmodules @ScheduleAppointmentExpanded @low
  Scenario: SA142 - Print Patient Info responsive layout remains usable at tablet resolution
    When User opens Schedule Appointment with selected patient "1000354577"
    And User clicks Schedule Appointment button "Pat Info"
    And User resizes browser viewport to tablet width 1024x768
    Then Sub-module page heading "Print Patient Info" should remain usable at tablet resolution without overflow

  # ---------- 4. Change Patient Information Submodule (Change Info) ----------
  @SA77 @ChangePatientInfo @ScheduleAppointmentSubmodules @high
  Scenario: SA77 - Change Info without a patient selected blocks with Select a patient first toast
    When User navigates to Schedule Appointment page
    And User clicks Schedule Appointment button "Change Info"
    Then Sub-module toast containing "Select a patient first" should appear

  @SA78 @ChangePatientInfo @ScheduleAppointmentSubmodules @high
  Scenario: SA78 - Change Info with selected patient navigates to Modify Patient Demographics
    When User opens Schedule Appointment with selected patient "1000354577"
    And User clicks Schedule Appointment button "Change Info"
    Then Modify Patient Demographics page should open with heading "Modify Patient Demographics"

  @SA79 @ChangePatientInfo @ScheduleAppointmentSubmodules @high @ScheduleAppointmentBug
  Scenario: SA79 - Modify Patient Demographics should render editable inputs and action buttons
    When User opens Schedule Appointment with selected patient "1000354577"
    And User clicks Schedule Appointment button "Change Info"
    Then Modify Patient Demographics page should render editable patient inputs and action buttons

  @SA80 @ChangePatientInfo @ScheduleAppointmentSubmodules @high
  Scenario: SA80 - Direct unauthenticated access to Modify Patient Demographics redirects to login
    When User opens Schedule Appointment sub-module route "/patient/demographics/modify?pid=1000354577" without login
    Then User should be redirected to login page for Schedule Appointment

  @SA81 @ChangePatientInfo @ScheduleAppointmentSubmodules @medium
  Scenario: SA81 - XSS payload in Modify Patient Demographics query param is handled safely
    When User opens Schedule Appointment sub-module route "/patient/demographics/modify?pid=%3Cscript%3Ealert(1)%3C/script%3E" directly
    Then Sub-module page should handle invalid or XSS input safely without alert or crash

  @SA82 @ChangePatientInfo @ScheduleAppointmentSubmodules @medium
  Scenario: SA82 - Modify Patient Demographics displays Patient Search / Patient Demographics breadcrumb
    When User opens Schedule Appointment with selected patient "1000354577"
    And User clicks Schedule Appointment button "Change Info"
    Then Modify Patient Demographics breadcrumb should contain "Patient Search / Patient Demographics"

  @SA83 @ChangePatientInfo @ScheduleAppointmentSubmodules @medium
  Scenario: SA83 - Direct access to Modify Patient Demographics with missing or invalid pid handled safely
    When User opens Schedule Appointment sub-module route "/patient/demographics/modify?pid=${faker.invalidPid}" directly
    Then Sub-module page should handle invalid or XSS input safely without alert or crash

  @SA84 @ChangePatientInfo @ScheduleAppointmentSubmodules @low
  Scenario: SA84 - Modify Patient Demographics responsive layout remains usable at tablet width
    When User opens Schedule Appointment with selected patient "1000354577"
    And User clicks Schedule Appointment button "Change Info"
    And User resizes browser viewport to tablet width 1024x768
    Then Sub-module page heading "Modify Patient Demographics" should remain usable at tablet resolution without overflow

  @SA143 @ChangePatientInfo @ScheduleAppointmentSubmodules @ScheduleAppointmentExpanded @high
  Scenario: SA143 - Change Info carries exact selected Patient ID query parameter in URL
    When User opens Schedule Appointment with selected patient "1000354577"
    And User clicks Schedule Appointment button "Change Info"
    Then User should navigate to Schedule Appointment target URL containing "/patient/demographics/modify?pid=1000354577"

  @SA144 @ChangePatientInfo @ScheduleAppointmentSubmodules @ScheduleAppointmentExpanded @medium
  Scenario: SA144 - Change Info breadcrumb Patient Search link navigates back cleanly
    When User opens Schedule Appointment with selected patient "1000354577"
    And User clicks Schedule Appointment button "Change Info"
    And User clicks breadcrumb link "Patient Search" on sub-module page
    Then User should navigate away from "/patient/demographics/modify"

  @SA145 @ChangePatientInfo @ScheduleAppointmentSubmodules @ScheduleAppointmentExpanded @high
  Scenario: SA145 - SQL Injection payload in Modify Patient Demographics query param is handled safely
    When User opens Schedule Appointment sub-module route "/patient/demographics/modify?pid=1000354577%27%20OR%20%271%27=%271" directly
    Then Sub-module page should handle invalid or XSS input safely without alert or crash

  # ---------- 5. Print Superbill Submodule (Print Superbill) ----------
  @SA85 @PrintSuperbill @ScheduleAppointmentSubmodules @high
  Scenario: SA85 - Print Superbill opens with pre-filled read-only Patient ID and print controls
    When User opens Schedule Appointment with selected patient "1000354577"
    And User clicks Schedule Appointment button "Print Superbill"
    Then Print SuperBill page should load with pre-filled read-only Patient ID "1000354577" and format controls

  @SA86 @PrintSuperbill @ScheduleAppointmentSubmodules @high
  Scenario: SA86 - Clicking HTML View without selecting Template displays required template error
    When User opens Schedule Appointment with selected patient "1000354577"
    And User clicks Schedule Appointment button "Print Superbill"
    And User clicks sub-module button "HTML View"
    Then Print SuperBill should display inline validation error "Please select a template"

  @SA87 @PrintSuperbill @ScheduleAppointmentSubmodules @medium
  Scenario: SA87 - Reset button clears Patient ID and Start Date fields on Print SuperBill
    When User opens Schedule Appointment with selected patient "1000354577"
    And User clicks Schedule Appointment button "Print Superbill"
    And User clicks sub-module button "Reset"
    Then Print SuperBill Patient ID and Start Date fields should be cleared

  @SA88 @PrintSuperbill @ScheduleAppointmentSubmodules @high
  Scenario: SA88 - Direct unauthenticated access to Print SuperBill redirects to login
    When User opens Schedule Appointment sub-module route "/superbill/print-new" without login
    Then User should be redirected to login page for Schedule Appointment

  @SA89 @PrintSuperbill @ScheduleAppointmentSubmodules @high @ScheduleAppointmentBug
  Scenario: SA89 - Print SuperBill Template Name dropdown should load available templates
    When User opens Schedule Appointment with selected patient "1000354577"
    And User clicks Schedule Appointment button "Print Superbill"
    Then Print SuperBill Template Name dropdown should list at least 1 selectable template

  @SA90 @PrintSuperbill @ScheduleAppointmentSubmodules @high
  Scenario: SA90 - Clicking Print SuperBill PDF without selecting Template displays required template error
    When User opens Schedule Appointment with selected patient "1000354577"
    And User clicks Schedule Appointment button "Print Superbill"
    And User clicks sub-module button "Print SuperBill (PDF)"
    Then Print SuperBill should display inline validation error "Please select a template"

  @SA91 @PrintSuperbill @ScheduleAppointmentSubmodules @medium
  Scenario: SA91 - Format and Display radio options toggle cleanly on Print SuperBill
    When User opens Schedule Appointment with selected patient "1000354577"
    And User clicks Schedule Appointment button "Print Superbill"
    And User toggles Print SuperBill Format and Display radio options
    Then Hoz SuperBill Format and Print Selected items only radios should be selected

  @SA92 @PrintSuperbill @ScheduleAppointmentSubmodules @medium
  Scenario: SA92 - Search Patient button on Print SuperBill navigates to patient search
    When User opens Schedule Appointment with selected patient "1000354577"
    And User clicks Schedule Appointment button "Print Superbill"
    And User clicks sub-module button "Search Patient"
    Then User should navigate to Schedule Appointment target URL containing "/patient/search"

  @SA146 @PrintSuperbill @ScheduleAppointmentSubmodules @ScheduleAppointmentExpanded @medium
  Scenario: SA146 - Print SuperBill default Format and Display radios toggle to alternate and restore cleanly
    When User opens Schedule Appointment with selected patient "1000354577"
    And User clicks Schedule Appointment button "Print Superbill"
    And User toggles Print SuperBill radios to alternate and back to defaults
    Then Print SuperBill default Format and Display radios should be restored

  @SA147 @PrintSuperbill @ScheduleAppointmentSubmodules @ScheduleAppointmentExpanded @low
  Scenario: SA147 - Print SuperBill responsive layout remains usable at tablet resolution
    When User opens Schedule Appointment with selected patient "1000354577"
    And User clicks Schedule Appointment button "Print Superbill"
    And User resizes browser viewport to tablet width 1024x768
    Then Sub-module page heading "Print SuperBill" should remain usable at tablet resolution without overflow

  @SA148 @PrintSuperbill @ScheduleAppointmentSubmodules @ScheduleAppointmentExpanded @high
  Scenario: SA148 - XSS payload in Print SuperBill query param is handled safely
    When User opens Schedule Appointment sub-module route "/superbill/print-new?pid=%3Cscript%3Ealert(1)%3C/script%3E" directly
    Then Sub-module page should handle invalid or XSS input safely without alert or crash

  # ---------- 6. Superbill Submodule (Superbill) ----------
  @SA93 @Superbill @ScheduleAppointmentSubmodules @high
  Scenario: SA93 - Superbill opens with pre-filled read-only Patient ID and disabled Search Patient
    When User opens Schedule Appointment with selected patient "1000354577"
    And User clicks Schedule Appointment button "Superbill"
    Then Superbill create page should load with pre-filled read-only Patient ID "1000354577" and disabled Search Patient

  @SA94 @Superbill @ScheduleAppointmentSubmodules @high
  Scenario: SA94 - Creating Superbill with blank required fields displays validation errors
    When User opens Schedule Appointment sub-module route "/superbill/create" directly
    And User clicks sub-module button "Create Super Bill"
    Then Superbill create page should display blank required field validation errors

  @SA95 @Superbill @ScheduleAppointmentSubmodules @high
  Scenario: SA95 - Direct unauthenticated access to Superbill create redirects to login
    When User opens Schedule Appointment sub-module route "/superbill/create" without login
    Then User should be redirected to login page for Schedule Appointment

  @SA96 @Superbill @ScheduleAppointmentSubmodules @medium
  Scenario: SA96 - Back button on Superbill navigates back cleanly
    When User opens Schedule Appointment with selected patient "1000354577"
    And User clicks Schedule Appointment button "Superbill"
    And User clicks sub-module button "Back"
    Then User should navigate away from "/superbill/create"

  @SA97 @Superbill @ScheduleAppointmentSubmodules @medium @ScheduleAppointmentBug
  Scenario: SA97 - Clicking Superbill without a patient selected should block with validation toast
    When User navigates to Schedule Appointment page
    And User clicks Schedule Appointment button "Superbill"
    Then Clicking Superbill without a patient selected should stay on Schedule Appointment with validation message

  @SA98 @Superbill @ScheduleAppointmentSubmodules @medium
  Scenario: SA98 - Cancel button on Superbill navigates away cleanly without saving
    When User opens Schedule Appointment with selected patient "1000354577"
    And User clicks Schedule Appointment button "Superbill"
    And User clicks sub-module button "Cancel"
    Then User should navigate away from "/superbill/create"

  @SA99 @Superbill @ScheduleAppointmentSubmodules @medium
  Scenario: SA99 - Search Patient button is enabled when Superbill opens without pre-selected patient
    When User opens Schedule Appointment sub-module route "/superbill/create" directly
    Then Superbill Search Patient button should be enabled when opened without pre-selected patient

  @SA100 @Superbill @ScheduleAppointmentSubmodules @low @ScheduleAppointmentBug
  Scenario: SA100 - Superbill pre-filled Patient Name should not contain extra double spaces
    When User opens Schedule Appointment with selected patient "1000354577"
    And User clicks Schedule Appointment button "Superbill"
    Then Superbill pre-filled Patient Name should not contain extra double spaces

  @SA149 @Superbill @ScheduleAppointmentSubmodules @ScheduleAppointmentExpanded @medium
  Scenario: SA149 - Superbill Search Patient navigates to Patient Search when opened without pre-selected patient
    When User opens Schedule Appointment sub-module route "/superbill/create" directly
    And User clicks sub-module button "Search Patient"
    Then User should navigate to Schedule Appointment target URL containing "/patient/search"

  @SA150 @Superbill @ScheduleAppointmentSubmodules @ScheduleAppointmentExpanded @low
  Scenario: SA150 - Superbill create responsive layout remains usable at tablet resolution
    When User opens Schedule Appointment with selected patient "1000354577"
    And User clicks Schedule Appointment button "Superbill"
    And User resizes browser viewport to tablet width 1024x768
    Then Sub-module page heading "Superbill" should remain usable at tablet resolution without overflow

  @SA151 @Superbill @ScheduleAppointmentSubmodules @ScheduleAppointmentExpanded @high
  Scenario: SA151 - XSS payload in Superbill create query param is handled safely
    When User opens Schedule Appointment sub-module route "/superbill/create?pid=%3Cscript%3Ealert(1)%3C/script%3E" directly
    Then Sub-module page should handle invalid or XSS input safely without alert or crash

  # ---------- 7. Pre-Authorization Request Submodule (Pre App Req) ----------
  @SA101 @PreAuthRequest @ScheduleAppointmentSubmodules @high
  Scenario: SA101 - Pre App Req opens Pre Approval page with Encounter defaults and controls
    When User navigates to Schedule Appointment page
    And User clicks Schedule Appointment button "Pre App Req"
    Then Pre Approval page should load with Encounter defaults and action buttons

  @SA102 @PreAuthRequest @ScheduleAppointmentSubmodules @medium
  Scenario: SA102 - Search Pre Approval button navigates to Pre Approval Search page
    When User navigates to Schedule Appointment page
    And User clicks Schedule Appointment button "Pre App Req"
    And User clicks sub-module button "Search Pre Approval"
    Then User should navigate to Schedule Appointment target URL containing "/appointment/pre-approval/search"

  @SA103 @PreAuthRequest @ScheduleAppointmentSubmodules @high
  Scenario: SA103 - Direct unauthenticated access to Pre Approval redirects to login
    When User opens Schedule Appointment sub-module route "/appointment/pre-approval" without login
    Then User should be redirected to login page for Schedule Appointment

  @SA104 @PreAuthRequest @ScheduleAppointmentSubmodules @high @ScheduleAppointmentBug
  Scenario: SA104 - Saving Pre Approval with blank required fields should be blocked
    When User opens Schedule Appointment sub-module route "/appointment/pre-approval" directly
    And User clicks sub-module button "Save / Update PreApproval"
    Then Saving blank Pre Approval should be blocked with required field validation instead of succeeding

  @SA105 @PreAuthRequest @ScheduleAppointmentSubmodules @high @ScheduleAppointmentBug
  Scenario: SA105 - Pre App Req opened with selected patient should carry Patient ID
    When User opens Schedule Appointment with selected patient "1000354577"
    And User clicks Schedule Appointment button "Pre App Req"
    Then Pre Approval opened with selected patient "1000354577" should pre-fill Patient ID

  @SA106 @PreAuthRequest @ScheduleAppointmentSubmodules @medium
  Scenario: SA106 - Pre Approval ID is read-only with default DOS and file attachment support
    When User opens Schedule Appointment sub-module route "/appointment/pre-approval" directly
    Then Pre Approval ID should be read-only with default Date of Service and file upload input

  @SA107 @PreAuthRequest @ScheduleAppointmentSubmodules @medium
  Scenario: SA107 - Cancel button on Pre Approval navigates away cleanly without saving
    When User navigates to Schedule Appointment page
    And User clicks Schedule Appointment button "Pre App Req"
    And User clicks sub-module button "Cancel"
    Then User should navigate away from "/appointment/pre-approval"

  @SA108 @PreAuthRequest @ScheduleAppointmentSubmodules @medium
  Scenario: SA108 - XSS payload in Pre Approval query param is handled safely
    When User opens Schedule Appointment sub-module route "/appointment/pre-approval?pid=%3Cscript%3Ealert(1)%3C/script%3E" directly
    Then Sub-module page should handle invalid or XSS input safely without alert or crash

  @SA152 @PreAuthRequest @ScheduleAppointmentSubmodules @ScheduleAppointmentExpanded @medium
  Scenario: SA152 - Pre Approval displays all core clinical sections, read-only ID, attachments, and actions
    When User opens Schedule Appointment sub-module route "/appointment/pre-approval" directly
    Then Pre Approval page should display all clinical sections and action buttons

  @SA153 @PreAuthRequest @ScheduleAppointmentSubmodules @ScheduleAppointmentExpanded @low
  Scenario: SA153 - Pre Approval responsive layout remains usable at tablet resolution
    When User opens Schedule Appointment sub-module route "/appointment/pre-approval" directly
    And User resizes browser viewport to tablet width 1024x768
    Then Sub-module page heading "Pre Approval" should remain usable at tablet resolution without overflow

  @SA154 @PreAuthRequest @ScheduleAppointmentSubmodules @ScheduleAppointmentExpanded @high
  Scenario: SA154 - SQL Injection payload in Pre Approval query param is handled safely
    When User opens Schedule Appointment sub-module route "/appointment/pre-approval?pid=1%27%20OR%20%271%27=%271" directly
    Then Sub-module page should handle invalid or XSS input safely without alert or crash

  # ---------- 8. Bed Allocation Submodule (+ Bed Allocate) ----------
  @SA109 @BedAllocation @ScheduleAppointmentSubmodules @high
  Scenario: SA109 - Bed Allocate opens Bed Management with Patient Admission Details and filters
    When User opens Schedule Appointment with selected patient "1000354577"
    And User clicks Schedule Appointment button "+ Bed Allocate"
    Then Bed Allocation page should load with Patient Admission Details for "Jeeva raj" and filter controls

  @SA110 @BedAllocation @ScheduleAppointmentSubmodules @medium
  Scenario: SA110 - Clear Search resets Faker Bed Allocation text filters
    When User opens Schedule Appointment with selected patient "1000354577"
    And User clicks Schedule Appointment button "+ Bed Allocate"
    And User enters Faker Bed Allocation search filters and clicks Clear Search
    Then All Bed Allocation text filter fields should be reset to empty

  @SA111 @BedAllocation @ScheduleAppointmentSubmodules @high
  Scenario: SA111 - Direct unauthenticated access to Bed Allocation redirects to login
    When User opens Schedule Appointment sub-module route "/appointment/bed-allocate?pid=1000354577" without login
    Then User should be redirected to login page for Schedule Appointment

  @SA112 @BedAllocation @ScheduleAppointmentSubmodules @medium @ScheduleAppointmentBug
  Scenario: SA112 - Bed Allocation Location dropdown should display readable Location Name
    When User opens Schedule Appointment with selected patient "1000354577"
    And User clicks Schedule Appointment button "+ Bed Allocate"
    Then Bed Allocation Location dropdown should display readable location name instead of numeric ID

  @SA113 @BedAllocation @ScheduleAppointmentSubmodules @high @ScheduleAppointmentBug
  Scenario: SA113 - Search Bed should display bed results table or explicit feedback message
    When User opens Schedule Appointment with selected patient "1000354577"
    And User clicks Schedule Appointment button "+ Bed Allocate"
    And User clicks sub-module button "Search Bed"
    Then Clicking Search Bed should display bed results table or explicit feedback message

  @SA114 @BedAllocation @ScheduleAppointmentSubmodules @medium
  Scenario: SA114 - Go Back returns cleanly from Bed Allocation to Schedule Appointment
    When User opens Schedule Appointment with selected patient "1000354577"
    And User clicks Schedule Appointment button "+ Bed Allocate"
    And User clicks sub-module button "Go Back"
    Then User should navigate to Schedule Appointment target URL containing "/appointment/new-horizontal"

  @SA115 @BedAllocation @ScheduleAppointmentSubmodules @medium
  Scenario: SA115 - Special characters and XSS payloads in Bed Allocation filters handled safely
    When User opens Schedule Appointment with selected patient "1000354577"
    And User clicks Schedule Appointment button "+ Bed Allocate"
    And User enters special and XSS payloads into Bed Allocation text filters and clicks Search Bed
    Then Sub-module page should handle invalid or XSS input safely without alert or crash

  @SA116 @BedAllocation @ScheduleAppointmentSubmodules @low
  Scenario: SA116 - Bed Allocation responsive layout remains usable at tablet resolution
    When User opens Schedule Appointment with selected patient "1000354577"
    And User clicks Schedule Appointment button "+ Bed Allocate"
    And User resizes browser viewport to tablet width 1024x768
    Then Sub-module page heading "Bed Management" should remain usable at tablet resolution without overflow

  @SA155 @BedAllocation @ScheduleAppointmentSubmodules @ScheduleAppointmentExpanded @medium
  Scenario: SA155 - Bed Allocation opened without selected patient displays default filters and empty feedback
    When User opens Schedule Appointment sub-module route "/appointment/bed-allocate" directly
    Then Bed Allocation without selected patient should display default filters and No beds found message

  @SA156 @BedAllocation @ScheduleAppointmentSubmodules @ScheduleAppointmentExpanded @medium
  Scenario: SA156 - Bed Allocation Status and Room Type filter dropdowns list selectable options
    When User opens Schedule Appointment sub-module route "/appointment/bed-allocate" directly
    Then Bed Allocation Status and Room Type dropdowns should list selectable options

  @SA157 @BedAllocation @ScheduleAppointmentSubmodules @ScheduleAppointmentExpanded @medium
  Scenario: SA157 - Invalid non-existent Patient ID query param on Bed Allocation is handled safely
    When User opens Schedule Appointment sub-module route "/appointment/bed-allocate?pid=${faker.invalidPid}" directly
    Then Sub-module page should handle invalid or XSS input safely without alert or crash

  # ---------- 9. Physician Availability Submodule (Grid & Next Available) ----------
  @SA117 @PhysicianAvailability @ScheduleAppointmentSubmodules @high
  Scenario: SA117 - Weekly availability grid displays 7 days with available and booked slots
    When User navigates to Schedule Appointment page
    Then Physician Availability weekly grid should display 7 days with available and booked slots

  @SA118 @PhysicianAvailability @ScheduleAppointmentSubmodules @high
  Scenario: SA118 - Next Available modal displays practice, location, physicians, slots, and Submit
    When User navigates to Schedule Appointment page
    And User clicks Schedule Appointment button "Next Available"
    Then Next Available Slots modal should display practice, physicians, time slots, and Submit button

  @SA119 @PhysicianAvailability @ScheduleAppointmentSubmodules @medium
  Scenario: SA119 - Display button refreshes Physician Availability weekly grid cleanly
    When User navigates to Schedule Appointment page
    And User clicks Schedule Appointment button "Display"
    Then Physician Availability weekly grid should display 7 days with available and booked slots

  @SA120 @PhysicianAvailability @ScheduleAppointmentSubmodules @medium @ScheduleAppointmentBug
  Scenario: SA120 - Day view toggle should switch scheduling grid to single-day view
    When User navigates to Schedule Appointment page
    And User clicks Day view toggle in Physician Availability toolbar
    Then Scheduling grid should switch from 7-day Week view to single-day Day view

  @SA121 @PhysicianAvailability @ScheduleAppointmentSubmodules @low @ScheduleAppointmentBug
  Scenario: SA121 - Next Available Slots modal should use correct Afternoon spelling
    When User navigates to Schedule Appointment page
    And User clicks Schedule Appointment button "Next Available"
    Then Next Available Slots modal should use correct Afternoon spelling

  @SA122 @PhysicianAvailability @ScheduleAppointmentSubmodules @medium
  Scenario: SA122 - Closing Next Available Slots modal dismisses modal and keeps grid interactive
    When User navigates to Schedule Appointment page
    And User clicks Schedule Appointment button "Next Available"
    And User closes Next Available Slots modal
    Then Next Available Slots modal should close and scheduling grid should remain interactive

  @SA123 @PhysicianAvailability @ScheduleAppointmentSubmodules @high
  Scenario: SA123 - Weekly availability grid Next and Previous week arrows shift date range cleanly
    When User navigates to Schedule Appointment page
    And User navigates forward and back in the weekly grid
    Then Weekly grid day headers should update to the new date range

  @SA124 @PhysicianAvailability @ScheduleAppointmentSubmodules @medium
  Scenario: SA124 - Selecting slot without clicking a grid cell shows validation message
    When User navigates to Schedule Appointment page
    And User clicks Schedule Appointment button "Select Slot"
    Then Schedule Appointment toast message containing "Please select a slot from the grid first" should be displayed

  @SA158 @PhysicianAvailability @ScheduleAppointmentSubmodules @ScheduleAppointmentExpanded @medium
  Scenario: SA158 - Physician Availability toolbar displays Location, Physician, By filter, and Display controls
    When User navigates to Schedule Appointment page
    Then Physician Availability toolbar should display Location, Physician, By filter, and Display controls

  @SA159 @PhysicianAvailability @ScheduleAppointmentSubmodules @ScheduleAppointmentExpanded @high
  Scenario: SA159 - Next Available Slots modal displays clickable time slots and closes cleanly
    When User navigates to Schedule Appointment page
    And User clicks Schedule Appointment button "Next Available"
    Then Next Available Slots modal should display clickable time slots and close cleanly

  @SA160 @PhysicianAvailability @ScheduleAppointmentSubmodules @ScheduleAppointmentExpanded @medium
  Scenario: SA160 - Weekly availability grid stays interactive after week navigation and Display refresh
    When User navigates to Schedule Appointment page
    And User navigates forward and back in the weekly grid
    And User clicks Schedule Appointment button "Display"
    Then Physician Availability weekly grid should display 7 days with available and booked slots
