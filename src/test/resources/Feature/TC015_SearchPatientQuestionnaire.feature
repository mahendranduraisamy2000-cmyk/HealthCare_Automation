@SearchPatientQuestionnaire
Feature: Search Patient Questionnaire

  Background:
    Given User launches the application login page
    When User enters valid staff credentials "${staff.username}" and "${staff.password}"
    And User clicks Authorized Login
    Then User should navigate to staff dashboard "${staff.displayName}"

  # ============================================================
  # 1. Page Access, Layout, Navigation & Clear (SPQ01 - SPQ06)
  # ============================================================

  @SPQ01 @Positive @high
  Scenario: SPQ01 - Access Search Patient Questionnaire via menu and verify breadcrumb
    When User navigates to Search Patient Questionnaire page
    Then Search Patient Questionnaire page should display with breadcrumb "Patient Details / Search Patient Questionnaire"

  @SPQ02 @Positive @medium
  Scenario: SPQ02 - Verify all search fields, default Order by, and buttons on load
    When User navigates to Search Patient Questionnaire page
    Then Search Patient Questionnaire default controls and Order by "Last Name" should be displayed

  @SPQ03 @Positive @low
  Scenario: SPQ03 - Clicking Patient Details breadcrumb navigates to Patient Search
    When User navigates to Search Patient Questionnaire page
    And User clicks Patient Details breadcrumb on Search Patient Questionnaire
    Then User should be navigated to "/patient/search" from Search Patient Questionnaire

  @SPQ04 @Positive @low
  Scenario: SPQ04 - Go Back and Cancel buttons navigate back to Patient Search
    When User navigates to Search Patient Questionnaire page
    And User clicks Go Back on Search Patient Questionnaire
    Then User should be navigated to "/patient/search" from Search Patient Questionnaire
    When User navigates to Search Patient Questionnaire page
    And User clicks Cancel on Search Patient Questionnaire
    Then User should be navigated to "/patient/search" from Search Patient Questionnaire

  @SPQ05 @Negative @high
  Scenario: SPQ05 - Direct URL access without login redirects to login page
    When User opens Search Patient Questionnaire URL directly without login
    Then User should be navigated to "/login" from Search Patient Questionnaire

  @SPQ06 @Positive @medium
  Scenario: SPQ06 - Clear button resets all entered Faker criteria and restores default Order by
    When User navigates to Search Patient Questionnaire page
    And User enters "${faker.pid}" into Search Patient Questionnaire field "pid"
    And User enters "${faker.firstName}" into Search Patient Questionnaire field "firstName"
    And User enters "${faker.lastName}" into Search Patient Questionnaire field "lastName"
    And User enters "${faker.username}" into Search Patient Questionnaire field "usrname"
    And User enters "${faker.medNo}" into Search Patient Questionnaire field "medno"
    And User selects Order by "First Name" on Search Patient Questionnaire
    And User clicks Clear on Search Patient Questionnaire
    Then All Search Patient Questionnaire inputs should be cleared and Order by reset to "Last Name"

  # ============================================================
  # 2. Positive Patient Search Scenarios (SPQ07 - SPQ16)
  # ============================================================

  @SPQ07 @Positive @high
  Scenario: SPQ07 - Search with blank criteria returns paginated list of practice patients
    When User navigates to Search Patient Questionnaire page
    And User clicks Search on Search Patient Questionnaire
    Then Search Patient Questionnaire results should list at least 5 patient rows

  @SPQ08 @Positive @high
  Scenario: SPQ08 - Search patient by valid exact Patient ID
    When User navigates to Search Patient Questionnaire page
    And User enters "1000350462" into Search Patient Questionnaire field "pid"
    And User clicks Search on Search Patient Questionnaire
    Then Search Patient Questionnaire results should contain "Ahad S Aasif"

  @SPQ09 @Positive @high
  Scenario: SPQ09 - Search patient by valid 14-digit National ID auto-formats and finds record
    When User navigates to Search Patient Questionnaire page
    And User enters "74859636251474" into Search Patient Questionnaire field "ssn"
    Then Search Patient Questionnaire field "ssn" value should be "7-485963-62-5147-4"
    When User clicks Search on Search Patient Questionnaire
    Then Search Patient Questionnaire results should contain "Ahad S Aasif"

  @SPQ10 @Positive @high
  Scenario: SPQ10 - Search patient by valid First Name
    When User navigates to Search Patient Questionnaire page
    And User enters "Ahad" into Search Patient Questionnaire field "firstName"
    And User clicks Search on Search Patient Questionnaire
    Then Search Patient Questionnaire results should contain "Ahad S Aasif"

  @SPQ11 @Positive @high
  Scenario: SPQ11 - Search patient by valid Last Name
    When User navigates to Search Patient Questionnaire page
    And User enters "Aasif" into Search Patient Questionnaire field "lastName"
    And User clicks Search on Search Patient Questionnaire
    Then Search Patient Questionnaire results should contain "Ahad S Aasif"

  @SPQ12 @Positive @medium
  Scenario: SPQ12 - Partial First Name search returns matching patients
    When User navigates to Search Patient Questionnaire page
    And User enters "Ah" into Search Patient Questionnaire field "firstName"
    And User clicks Search on Search Patient Questionnaire
    Then Search Patient Questionnaire results should contain "Ahad S Aasif"

  @SPQ13 @Positive @medium
  Scenario: SPQ13 - Case-insensitive First Name search finds matching patient
    When User navigates to Search Patient Questionnaire page
    And User enters "ahad" into Search Patient Questionnaire field "firstName"
    And User clicks Search on Search Patient Questionnaire
    Then Search Patient Questionnaire results should contain "Ahad S Aasif"

  @SPQ14 @Positive @medium
  Scenario: SPQ14 - Search patient by valid Date Of Birth
    When User navigates to Search Patient Questionnaire page
    And User enters "02/04/1997" into Search Patient Questionnaire DOB
    And User clicks Search on Search Patient Questionnaire
    Then Search Patient Questionnaire results should contain "Ahad S Aasif"

  @SPQ15 @Positive @medium
  Scenario: SPQ15 - Combined multi-field search finds exact matching patient
    When User navigates to Search Patient Questionnaire page
    And User enters "1000350462" into Search Patient Questionnaire field "pid"
    And User enters "Ahad" into Search Patient Questionnaire field "firstName"
    And User enters "Aasif" into Search Patient Questionnaire field "lastName"
    And User clicks Search on Search Patient Questionnaire
    Then Search Patient Questionnaire results should contain "Ahad S Aasif"

  @SPQ16 @Positive @medium
  Scenario: SPQ16 - Order by dropdown lists all 5 sort options and re-sorts search results
    When User navigates to Search Patient Questionnaire page
    Then Order by dropdown on Search Patient Questionnaire should list all 5 sort options and allow selection
    When User selects Order by "Patient Id" on Search Patient Questionnaire
    And User clicks Search on Search Patient Questionnaire
    Then Search Patient Questionnaire results should list at least 5 patient rows

  # ============================================================
  # 3. Quick Filter, Pagination, Fill Questionnaire & Print (SPQ17 - SPQ22)
  # ============================================================

  @SPQ17 @Positive @medium
  Scenario: SPQ17 - Quick filter narrows results and handles non-matching Faker query
    When User navigates to Search Patient Questionnaire page
    And User clicks Search on Search Patient Questionnaire
    And User enters "Ahad" in Search Patient Questionnaire Quick filter
    Then Search Patient Questionnaire results should contain "Ahad S Aasif"
    When User enters "${faker.nonExistentFirst}" in Search Patient Questionnaire Quick filter
    Then Search Patient Questionnaire Quick filter should show 0 data rows

  @SPQ18 @Positive @medium
  Scenario: SPQ18 - Pagination navigates to page 2 and updates patient rows
    When User navigates to Search Patient Questionnaire page
    And User clicks Search on Search Patient Questionnaire
    And User captures first row and navigates to page 2 on Search Patient Questionnaire
    Then Page 2 results on Search Patient Questionnaire should differ from page 1

  @SPQ19 @Positive @high
  Scenario: SPQ19 - Clicking Click under Questionnaire opens Fill Questionnaire page for patient
    When User navigates to Search Patient Questionnaire page
    And User enters "1000350462" into Search Patient Questionnaire field "pid"
    And User clicks Search on Search Patient Questionnaire
    And User clicks Click under Questionnaire for first patient row
    Then Fill Questionnaire page should open for patient "1000350462"

  @SPQ20 @Negative @high
  Scenario: SPQ20 - Submitting Fill Questionnaire without selections displays mandatory errors
    When User navigates to Search Patient Questionnaire page
    And User enters "1000350462" into Search Patient Questionnaire field "pid"
    And User clicks Search on Search Patient Questionnaire
    And User clicks Click under Questionnaire for first patient row
    And User clicks Submit on Fill Questionnaire page
    Then Fill Questionnaire mandatory validation errors "Please select a questionnaire" and "Please select visit date" should display

  @SPQ21 @Positive @medium
  Scenario: SPQ21 - Selecting a questionnaire on Fill Questionnaire and clicking Back returns cleanly
    When User navigates to Search Patient Questionnaire page
    And User enters "1000350462" into Search Patient Questionnaire field "pid"
    And User clicks Search on Search Patient Questionnaire
    And User clicks Click under Questionnaire for first patient row
    And User selects first questionnaire on Fill Questionnaire page and clicks Back
    Then User should be navigated to "/patient/question/search" from Search Patient Questionnaire

  @SPQ22 @Positive @medium
  Scenario: SPQ22 - Clicking Print on a patient result row opens a new browser tab
    When User navigates to Search Patient Questionnaire page
    And User enters "1000350462" into Search Patient Questionnaire field "pid"
    And User clicks Search on Search Patient Questionnaire
    And User clicks Print on first patient result row
    Then Print action should open a new browser tab

  # ============================================================
  # 4. Negative, Boundary, Validation & Security (SPQ23 - SPQ34)
  # ============================================================

  @SPQ23 @Negative @high
  Scenario: SPQ23 - Non-existent Faker First Name returns no results message
    When User navigates to Search Patient Questionnaire page
    And User enters "${faker.nonExistentFirst}" into Search Patient Questionnaire field "firstName"
    And User clicks Search on Search Patient Questionnaire
    Then Search Patient Questionnaire should display no results message

  @SPQ24 @Negative @high
  Scenario: SPQ24 - Non-existent Faker Last Name returns no results message
    When User navigates to Search Patient Questionnaire page
    And User enters "${faker.nonExistentLast}" into Search Patient Questionnaire field "lastName"
    And User clicks Search on Search Patient Questionnaire
    Then Search Patient Questionnaire should display no results message

  @SPQ25 @Negative @high
  Scenario: SPQ25 - Non-existent Faker Patient ID returns no results message
    When User navigates to Search Patient Questionnaire page
    And User enters "${faker.nonExistentPid}" into Search Patient Questionnaire field "pid"
    And User clicks Search on Search Patient Questionnaire
    Then Search Patient Questionnaire should display no results message

  @SPQ26 @Negative @medium
  Scenario: SPQ26 - Non-existent Faker User Name returns no results message
    When User navigates to Search Patient Questionnaire page
    And User enters "${faker.nonExistentUser}" into Search Patient Questionnaire field "usrname"
    And User clicks Search on Search Patient Questionnaire
    Then Search Patient Questionnaire should display no results message

  @SPQ27 @Negative @medium
  Scenario: SPQ27 - Non-existent Faker Ext.Med.Rec.No returns no results message
    When User navigates to Search Patient Questionnaire page
    And User enters "${faker.nonExistentMedNo}" into Search Patient Questionnaire field "medno"
    And User clicks Search on Search Patient Questionnaire
    Then Search Patient Questionnaire should display no results message

  @SPQ28 @Negative @high
  Scenario: SPQ28 - Short invalid National ID shows 14-digit validation error
    When User navigates to Search Patient Questionnaire page
    And User enters "12345" into Search Patient Questionnaire field "ssn"
    And User clicks Search on Search Patient Questionnaire
    Then Search Patient Questionnaire validation error containing "National ID must be 14 digits" should display

  @SPQ29 @Negative @medium
  Scenario: SPQ29 - Alphabetic characters entered into National ID are automatically stripped
    When User navigates to Search Patient Questionnaire page
    And User enters "ABCDEFGHIJKLMN" into Search Patient Questionnaire field "ssn"
    Then Search Patient Questionnaire field "ssn" value should be ""

  @SPQ30 @Negative @medium
  Scenario: SPQ30 - Mismatched combined First Name and non-existent Faker Last Name returns no results
    When User navigates to Search Patient Questionnaire page
    And User enters "Ahad" into Search Patient Questionnaire field "firstName"
    And User enters "${faker.nonExistentLast}" into Search Patient Questionnaire field "lastName"
    And User clicks Search on Search Patient Questionnaire
    Then Search Patient Questionnaire should display no results message

  @SPQ31 @Negative @low
  Scenario: SPQ31 - Special characters in First Name and Last Name return no results safely
    When User navigates to Search Patient Questionnaire page
    And User enters "@#$%^&*" into Search Patient Questionnaire field "firstName"
    And User enters "!~+=[]" into Search Patient Questionnaire field "lastName"
    And User clicks Search on Search Patient Questionnaire
    Then Search Patient Questionnaire should display no results message
    And Search Patient Questionnaire should stay safe without XSS execution or DB errors

  @SPQ32 @Negative @medium
  Scenario: SPQ32 - Search inputs enforce configured maximum character lengths
    When User navigates to Search Patient Questionnaire page
    Then Search Patient Questionnaire fields should enforce configured maximum lengths

  @SPQ33 @Negative @high
  Scenario: SPQ33 - XSS and SQL injection payloads in search fields are handled safely
    When User navigates to Search Patient Questionnaire page
    And User enters "<script>alert(1)</script>" into Search Patient Questionnaire field "firstName"
    And User enters "' OR 1=1 --" into Search Patient Questionnaire field "lastName"
    And User clicks Search on Search Patient Questionnaire
    Then Search Patient Questionnaire should stay safe without XSS execution or DB errors

  @SPQ34 @Positive @low
  Scenario: SPQ34 - Page refresh resets form, keyboard Tab navigation and responsive layout work
    When User navigates to Search Patient Questionnaire page
    And User enters "${faker.firstName}" into Search Patient Questionnaire field "firstName"
    And User refreshes Search Patient Questionnaire page
    Then All Search Patient Questionnaire inputs should be cleared and Order by reset to "Last Name"
    And Search Patient Questionnaire keyboard Tab navigation and responsive layout should work

  # ============================================================
  # 5. Verified Live Application Bugs (SPQ35 - SPQ38)
  # ============================================================

  @SPQ35 @Negative @high @SearchPatientQuestionnaireBug
  Scenario: SPQ35 - Alphabetic Patient Id should be rejected instead of returning all patients
    When User navigates to Search Patient Questionnaire page
    And User enters "ABCDE" into Search Patient Questionnaire field "pid"
    And User clicks Search on Search Patient Questionnaire
    Then Alphabetic Patient Id should be rejected or return 0 results

  @SPQ36 @Negative @high @SearchPatientQuestionnaireBug
  Scenario: SPQ36 - Future Date Of Birth should be rejected with a validation message
    When User navigates to Search Patient Questionnaire page
    And User enters "12/31/2099" into Search Patient Questionnaire DOB
    And User clicks Search on Search Patient Questionnaire
    Then Future Date Of Birth should be rejected with a validation message

  @SPQ37 @Negative @medium @SearchPatientQuestionnaireBug
  Scenario: SPQ37 - Spaces-only First Name should be rejected instead of returning all patients
    When User navigates to Search Patient Questionnaire page
    And User enters "   " into Search Patient Questionnaire field "firstName"
    And User clicks Search on Search Patient Questionnaire
    Then Spaces-only First Name should be rejected instead of returning all patients

  @SPQ38 @Negative @low @SearchPatientQuestionnaireBug
  Scenario: SPQ38 - Table column header spelling and practice banner display check
    When User navigates to Search Patient Questionnaire page
    And User clicks Search on Search Patient Questionnaire
    Then Results table headers and practice banner should have no spelling typos or numeric Practice ID
