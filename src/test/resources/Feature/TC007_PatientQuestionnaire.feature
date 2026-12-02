@PatientQuestionnaire
Feature: Patient Questionnaire

  Background:
    Given User launches the application login page
    When User enters valid staff credentials "${staff.username}" and "${staff.password}"
    And User clicks Authorized Login
    Then User should navigate to staff dashboard "${staff.displayName}"

  # ============================================================
  # 1. Page Access & Navigation (PQ01 - PQ05)
  # ============================================================

  @PQ01 @high
  Scenario: PQ01 - Verify questionnaire page access and breadcrumb display
    When User navigates to Patient Questionnaire page
    Then Create Questionnaire page should be displayed with breadcrumb "Home / Questionnaires / Create Questionnaire"

  @PQ02 @medium
  Scenario: PQ02 - Verify default form values on page load
    When User navigates to Patient Questionnaire page
    Then Patient Questionnaire default values should be valid

  @PQ03 @medium
  Scenario: PQ03 - Navigate to questionnaire search list via Questionnaires breadcrumb
    When User navigates to Patient Questionnaire page
    And User clicks Questionnaires in the breadcrumb
    Then Questionnaires search list page should be displayed

  @PQ04 @low
  Scenario: PQ04 - Navigate back via Back and Cancel buttons
    When User navigates to Patient Questionnaire page
    And User clicks Patient Questionnaire Back button
    Then User should return to previous home page
    When User navigates to Patient Questionnaire page
    And User clicks Patient Questionnaire Cancel button
    Then User should return to previous home page

  @PQ05 @high
  Scenario: PQ05 - Direct URL access without login redirects to login page
    When User opens Patient Questionnaire URL directly without login
    Then User should be redirected to login page from Patient Questionnaire

  # ============================================================
  # 2. Physician Selection (PQ06 - PQ08)
  # ============================================================

  @PQ06 @high
  Scenario: PQ06 - Physician dropdown displays All and practice physicians
    When User navigates to Patient Questionnaire page
    Then Physician dropdown should list All and practice physicians

  @PQ07 @high
  Scenario: PQ07 - Create questionnaire for a specific physician
    When User navigates to Patient Questionnaire page
    And User selects a specific physician on Patient Questionnaire
    And User enters unique Questionnaire Name with prefix "PQ_SpecDoc"
    And User enters Question "Do you have any known drug allergies?"
    And User submits and confirms Patient Questionnaire save
    Then Patient Questionnaire should be saved successfully

  @PQ08 @high
  Scenario: PQ08 - Create questionnaire for All physicians
    When User navigates to Patient Questionnaire page
    And User selects Patient Questionnaire dropdown "doid" option "All"
    And User enters unique Questionnaire Name with prefix "PQ_AllDocs"
    And User enters Question "Have you had surgery in the last 12 months?"
    And User submits and confirms Patient Questionnaire save
    Then Patient Questionnaire should be saved successfully

  # ============================================================
  # 3. Questionnaire Name Validation (PQ09 - PQ14)
  # ============================================================

  @PQ09 @medium
  Scenario: PQ09 - Enter valid Questionnaire Name with letters, numbers, and spaces
    When User navigates to Patient Questionnaire page
    And User enters Questionnaire Name "Medical History"
    Then Questionnaire Name field value should be "Medical History"
    When User enters Questionnaire Name "Intake Form 2"
    Then Questionnaire Name field value should be "Intake Form 2"

  @PQ10 @medium
  Scenario: PQ10 - Enter Questionnaire Name in Arabic
    When User navigates to Patient Questionnaire page
    And User enters Questionnaire Name "التاريخ الطبي للمريض"
    Then Questionnaire Name field value should be "التاريخ الطبي للمريض"

  @PQ11 @medium
  Scenario: PQ11 - Submit questionnaire with blank optional Questionnaire Name proceeds to Review
    When User navigates to Patient Questionnaire page
    And User enters Question "Optional questionnaire name check?"
    And User clicks Patient Questionnaire Submit button
    Then Patient Questionnaire Review screen should be displayed

  @PQ12 @medium @PatientQuestionnaireBug
  Scenario: PQ12 - Spaces-only Questionnaire Name should be rejected as empty
    When User navigates to Patient Questionnaire page
    And User enters Questionnaire Name "   "
    And User enters Question "Whitespace questionnaire name check?"
    And User clicks Patient Questionnaire Submit button
    Then Spaces-only Questionnaire Name should be rejected as empty

  @PQ13 @low
  Scenario: PQ13 - Questionnaire Name with special characters is handled safely
    When User navigates to Patient Questionnaire page
    And User enters Questionnaire Name "Intake @#$% Form!"
    Then Questionnaire Name field value should be "Intake @#$% Form!"
    And No script should execute and no database error should be exposed

  @PQ14 @medium @PatientQuestionnaireBug
  Scenario: PQ14 - Questionnaire Name should enforce a maximum length limit
    When User navigates to Patient Questionnaire page
    Then Questionnaire Name should enforce a maximum length limit

  # ============================================================
  # 4. Add To Chart & Add To EMR (PQ15 - PQ17)
  # ============================================================

  @PQ15 @medium
  Scenario: PQ15 - Verify Add To Chart and Add To EMR dropdown options
    When User navigates to Patient Questionnaire page
    Then Add To Chart and Add To EMR dropdowns should both offer Yes and No

  @PQ16 @medium
  Scenario: PQ16 - Submit valid questionnaire with Add To Chart Yes and Add To EMR Yes
    When User navigates to Patient Questionnaire page
    And User enters unique Questionnaire Name with prefix "PQ_ChartEmrYes"
    And User selects Patient Questionnaire dropdown "addChart" option "Yes"
    And User selects Patient Questionnaire dropdown "addEmr" option "Yes"
    And User enters Question "Include in both Chart and EMR?"
    And User submits and confirms Patient Questionnaire save
    Then Patient Questionnaire should be saved successfully

  @PQ17 @medium
  Scenario: PQ17 - Submit valid questionnaire with Add To Chart No and Add To EMR No
    When User navigates to Patient Questionnaire page
    And User enters unique Questionnaire Name with prefix "PQ_ChartEmrNo"
    And User selects Patient Questionnaire dropdown "addChart" option "No"
    And User selects Patient Questionnaire dropdown "addEmr" option "No"
    And User enters Question "Exclude from Chart and EMR?"
    And User submits and confirms Patient Questionnaire save
    Then Patient Questionnaire should be saved successfully

  # ============================================================
  # 5. Question Field Validation (PQ18 - PQ22)
  # ============================================================

  @PQ18 @high
  Scenario: PQ18 - Enter valid English and Arabic questions
    When User navigates to Patient Questionnaire page
    And User enters Question "Do you have diabetes?"
    And User enters Question "هل تعاني من مرض السكري؟"
    And User enters unique Questionnaire Name with prefix "PQ_ArabicQ"
    And User submits and confirms Patient Questionnaire save
    Then Patient Questionnaire should be saved successfully

  @PQ19 @medium
  Scenario: PQ19 - Multiline question preserves line breaks
    When User navigates to Patient Questionnaire page
    And User enters multiline Question
    Then Question field should retain multiline line break

  @PQ20 @high
  Scenario: PQ20 - Submit with empty Question displays validation message
    When User navigates to Patient Questionnaire page
    And User clicks Patient Questionnaire Submit button
    Then Patient Questionnaire validation error containing "Question is mandatory" should be displayed

  @PQ21 @high
  Scenario: PQ21 - Submit with spaces-only Question displays validation message
    When User navigates to Patient Questionnaire page
    And User enters Question "   "
    And User clicks Patient Questionnaire Submit button
    Then Patient Questionnaire validation error containing "Question is mandatory" should be displayed

  @PQ22 @medium
  Scenario: PQ22 - Question field enforces maximum length of 1024 characters
    When User navigates to Patient Questionnaire page
    Then Question field should enforce maximum length of 1024 characters

  # ============================================================
  # 6. Question Types (PQ23 - PQ27)
  # ============================================================

  @PQ23 @high
  Scenario: PQ23 - All four question types are available and mutually exclusive
    When User navigates to Patient Questionnaire page
    Then All 4 question types should be displayed and mutually exclusive

  @PQ24 @high
  Scenario: PQ24 - Multiple and Option enable Choice fields while Descriptive disables them
    When User navigates to Patient Questionnaire page
    And User selects Question Type "Multiple"
    Then Choice fields should be enabled
    When User selects Question Type "Option"
    Then Choice fields should be enabled
    When User selects Question Type "Descriptive"
    Then Choice fields should be disabled

  @PQ25 @high @PatientQuestionnaireBug
  Scenario: PQ25 - Selecting Form Attach should keep Choice fields disabled
    When User navigates to Patient Questionnaire page
    And User selects Question Type "Form Attach"
    Then Form Attach should keep Choice fields disabled

  @PQ26 @medium
  Scenario: PQ26 - Switching from Multiple to Descriptive clears and disables entered choices
    When User navigates to Patient Questionnaire page
    And User selects Question Type "Multiple"
    And User enters Choice 1 as "Temporary Choice"
    And User selects Question Type "Descriptive"
    Then Choice 1 should be cleared and disabled

  @PQ27 @medium @PatientQuestionnaireBug
  Scenario: PQ27 - Attach button should be disabled when Descriptive question type is selected
    When User navigates to Patient Questionnaire page
    And User selects Question Type "Descriptive"
    Then Attach button should be disabled when Descriptive is selected

  # ============================================================
  # 7. Choice Field Validation (PQ28 - PQ33)
  # ============================================================

  @PQ28 @high
  Scenario: PQ28 - Create Multiple question with four valid choices
    When User navigates to Patient Questionnaire page
    And User enters unique Questionnaire Name with prefix "PQ_Multi4"
    And User enters Question "Select all symptoms you experience:"
    And User selects Question Type "Multiple"
    And User enters Choice 1 as "Fever"
    And User enters Choice 2 as "Cough"
    And User enters Choice 3 as "Headache"
    And User enters Choice 4 as "Fatigue"
    And User submits and confirms Patient Questionnaire save
    Then Patient Questionnaire should be saved successfully

  @PQ29 @high
  Scenario: PQ29 - Create Option question with two valid choices
    When User navigates to Patient Questionnaire page
    And User enters unique Questionnaire Name with prefix "PQ_Opt2"
    And User enters Question "Do you smoke?"
    And User selects Question Type "Option"
    And User enters Choice 1 as "Yes"
    And User enters Choice 2 as "No"
    And User submits and confirms Patient Questionnaire save
    Then Patient Questionnaire should be saved successfully

  @PQ30 @high
  Scenario: PQ30 - Multiple with 0 choices and Option with 1 choice show minimum-choices validation
    When User navigates to Patient Questionnaire page
    And User enters Question "Missing choices test?"
    And User selects Question Type "Multiple"
    And User clicks Patient Questionnaire Submit button
    Then Patient Questionnaire validation error containing "Please give at least two choices" should be displayed
    When User selects Question Type "Option"
    And User enters Choice 1 as "Single Choice"
    And User clicks Patient Questionnaire Submit button
    Then Patient Questionnaire validation error containing "Please give at least two choices" should be displayed

  @PQ31 @medium @PatientQuestionnaireBug
  Scenario: PQ31 - Duplicate choice values should be blocked with validation message
    When User navigates to Patient Questionnaire page
    And User enters Question "Duplicate choice check?"
    And User selects Question Type "Multiple"
    And User enters Choice 1 as "Same"
    And User enters Choice 2 as "Same"
    And User clicks Patient Questionnaire Submit button
    Then Duplicate choices should be blocked with a validation message

  @PQ32 @medium
  Scenario: PQ32 - Spaces-only choices are rejected as empty
    When User navigates to Patient Questionnaire page
    And User enters Question "Spaces-only choices check?"
    And User selects Question Type "Multiple"
    And User enters Choice 1 as "   "
    And User enters Choice 2 as "   "
    And User clicks Patient Questionnaire Submit button
    Then Patient Questionnaire validation error containing "Please give at least two choices" should be displayed

  @PQ33 @medium
  Scenario: PQ33 - Gap between Choice 1 and Choice 3 plus Arabic and 200-char max length
    When User navigates to Patient Questionnaire page
    And User selects Question Type "Multiple"
    Then Choice fields should enforce maximum length of 200 characters and accept Arabic text
    When User enters Question "Gap choices check?"
    And User enters Choice 1 as "Alpha"
    And User enters Choice 2 as ""
    And User enters Choice 3 as "Gamma"
    And User clicks Patient Questionnaire Submit button
    Then Patient Questionnaire Review screen should be displayed

  # ============================================================
  # 8. File Attachment (PQ34 - PQ37)
  # ============================================================

  @PQ34 @high
  Scenario: PQ34 - Attach valid PDF file and replace with PNG image
    When User navigates to Patient Questionnaire page
    And User selects Question Type "Form Attach"
    And User attaches valid PDF file "intake_form.pdf"
    Then Attached file "intake_form.pdf" should be accepted with toast containing "attached successfully"
    When User attaches valid PNG file "consent_scan.png"
    Then Attached file "consent_scan.png" should be accepted with toast containing "attached successfully"

  @PQ35 @high @PatientQuestionnaireBug
  Scenario: PQ35 - Submit Form Attach without attaching a file should be blocked
    When User navigates to Patient Questionnaire page
    And User enters Question "Upload your signed consent form"
    And User selects Question Type "Form Attach"
    And User clicks Patient Questionnaire Submit button
    Then Form Attach submit without file should be blocked with a validation message

  @PQ36 @high
  Scenario: PQ36 - Unsupported double-extension file is rejected and special-character filename is handled safely
    When User navigates to Patient Questionnaire page
    And User selects Question Type "Form Attach"
    And User attaches unsupported file "form.pdf.exe"
    Then Unsupported file should be rejected with toast containing "Only PDF, PNG, JPEG, and JPG files are allowed"
    When User attaches valid PDF file "patient_form_special_(2026)-v1.pdf"
    Then Attached file "patient_form_special_(2026)-v1.pdf" should be accepted with toast containing "attached successfully"

  @PQ37 @medium @PatientQuestionnaireBug
  Scenario: PQ37 - Empty 0 KB file should be rejected
    When User navigates to Patient Questionnaire page
    And User selects Question Type "Form Attach"
    And User attaches empty 0 KB file "empty.pdf"
    Then Empty 0 KB file should be rejected with a validation message

  # ============================================================
  # 9. Review, Clear, Persistence, Security & Usability (PQ38 - PQ42)
  # ============================================================

  @PQ38 @high
  Scenario: PQ38 - Modify on Review screen returns to form and Clear resets all fields
    When User navigates to Patient Questionnaire page
    And User enters Questionnaire Name "Review Modify Test"
    And User enters Question "Verify Modify and Clear flow?"
    And User clicks Patient Questionnaire Submit button
    Then Patient Questionnaire Review screen should be displayed
    When User clicks Modify on Review screen
    And User clicks Patient Questionnaire Clear button
    Then Patient Questionnaire form should reset to defaults

  @PQ39 @high
  Scenario: PQ39 - Verify newly created questionnaire appears in Questionnaires search list
    When User navigates to Patient Questionnaire page
    And User enters unique Questionnaire Name with prefix "PQ_ListVerify"
    And User enters Question "Verify saved questionnaire appears in list?"
    And User submits and confirms Patient Questionnaire save
    Then Patient Questionnaire should be saved successfully
    And Created questionnaire should appear in Questionnaires search list

  @PQ40 @high
  Scenario: PQ40 - Security checks for XSS and SQL injection inputs
    When User navigates to Patient Questionnaire page
    And User enters Questionnaire Name "<script>alert(1)</script>"
    And User enters Question "' OR 1=1 -- <script>alert(2)</script>"
    And User selects Question Type "Multiple"
    And User enters Choice 1 as "<img src=x onerror=alert(3)>"
    And User enters Choice 2 as "Safe Choice"
    And User clicks Patient Questionnaire Submit button
    Then No script should execute and no database error should be exposed

  @PQ41 @medium
  Scenario: PQ41 - Page refresh resets form, keyboard Tab navigation and responsive layout work
    When User navigates to Patient Questionnaire page
    And User enters Questionnaire Name "Temp Refresh"
    And User enters Question "Temp question before refresh"
    And User refreshes the Patient Questionnaire page
    Then Patient Questionnaire form should reset to defaults
    And Keyboard Tab navigation and responsive layout should work cleanly

  @PQ42 @low @PatientQuestionnaireBug
  Scenario: PQ42 - UI spelling and Physician dropdown parity check
    When User navigates to Patient Questionnaire page
    Then Questionnaire labels, headings, and physician dropdown should have no typos or duplicates

  @PQ43 @high @PatientQuestionnaireBug
  Scenario: PQ43 - Submit after clearing session should redirect to login instead of saving
    When User navigates to Patient Questionnaire page
    And User enters Questionnaire Name "PQ_SessionExpired"
    And User enters Question "Should block after session expires?"
    And User clears session and attempts to submit Patient Questionnaire
    Then Expired session submit should redirect to login page
