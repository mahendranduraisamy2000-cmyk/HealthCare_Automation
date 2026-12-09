@ScheduleAppointment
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
    And User enters "7-485963-62-5147-4" into Schedule Appointment field "sosec"
    And User clicks Schedule Appointment button "Search Patient"
    And User selects the first matching patient from search results
    Then Selected Patient panel should display patient "Ahad Aasif" with a Patient ID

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
    When User navigates to Schedule Appointment page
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
