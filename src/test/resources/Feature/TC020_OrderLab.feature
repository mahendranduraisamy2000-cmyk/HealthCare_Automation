@OrderLab
Feature: Create Order - Order Lab End-to-End Automation Suite (LAB-001 to LAB-050)

  Background:
    Given Staff user logs into Order Lab module with configured credentials

  # ==================== Patient Search (LAB-001 to LAB-006) ====================

  @LAB-001 @Positive @High @PatientSearch
  Scenario: LAB-001 Search patient using valid patient ID
    When User navigates to Order Lab patient search page
    And User searches Order Lab patient by ID "1000346562"
    Then Order Lab patient search results should contain patient ID "1000346562"

  @LAB-002 @Positive @High @PatientSearch
  Scenario: LAB-002 Open selected patient record
    When User navigates to Order Lab patient search page
    And User searches Order Lab patient by ID "1000346562"
    And User opens patient record "1000346562" from Order Lab search results
    Then Order Lab entry page should be open for patient ID "1000346562"

  @LAB-003 @Negative @High @PatientSearch
  Scenario: LAB-003 Search using an invalid patient ID
    When User navigates to Order Lab patient search page
    And User searches Order Lab patient by ID "9999999999"
    Then Order Lab patient search should display zero matching patients

  @LAB-004 @Negative @Medium @PatientSearch
  Scenario: LAB-004 Search with blank patient criteria
    When User navigates to Order Lab patient search page
    And User searches Order Lab patient by ID ""
    Then User should remain on Order Lab patient search page without opening a patient

  @LAB-005 @Positive @Boundary @Medium @PatientSearch
  Scenario: LAB-005 Search using partial patient ID or name
    When User navigates to Order Lab patient search page
    And User searches Order Lab patient using partial criteria "a"
    Then Order Lab patient search should display matching patient records

  @LAB-006 @Positive @High @PatientSearch
  Scenario: LAB-006 Verify patient identity before placing order
    When User opens Order Lab form for patient ID "1000346562"
    Then Order Lab workflow should confirm selected patient identity "1000346562"

  # ==================== Laboratory Selection (LAB-007 to LAB-010) ====================

  @LAB-007 @Positive @High @LabSelection
  Scenario: LAB-007 Search and select a valid laboratory
    Given Order Lab form is open for patient ID "1000346562"
    When User selects Order Lab laboratory "COMMON HEALTH- LAB"
    Then Selected Order Lab laboratory should display "COMMON HEALTH- LAB"

  @LAB-008 @Negative @Medium @LabSelection
  Scenario: LAB-008 Search for a laboratory that does not exist
    Given Order Lab form is open for patient ID "1000346562"
    When User searches for a non-existing synthetic laboratory in Search Lab modal
    Then Search Lab modal should indicate no laboratories found and no unrelated lab is selected

  @LAB-009 @Negative @High @LabSelection
  Scenario: LAB-009 Proceed without selecting a laboratory
    Given Order Lab form is open for patient ID "1000346562"
    When User attempts to open Order Lab ICD selector without choosing a laboratory
    Then Order Lab should show laboratory required validation message

  @LAB-010 @Positive @Medium @LabSelection
  Scenario: LAB-010 Change the selected laboratory
    Given Order Lab form is open for patient ID "1000346562"
    When User selects Order Lab laboratory "COMMON HEALTH- LAB"
    And User selects Order Lab laboratory "Al Noor Lab"
    Then Selected Order Lab laboratory should display "Al Noor Lab"

  # ==================== ICD / Diagnosis (LAB-011 to LAB-018) ====================

  @LAB-011 @Positive @High @Diagnosis
  Scenario: LAB-011 Open ICD selection window
    Given Order Lab form is open for patient ID "1000346562" with laboratory "COMMON HEALTH- LAB"
    When User opens Order Lab ICD selection modal for diagnosis slot 1
    Then Order Lab ICD selection modal should be visible and usable

  @LAB-012 @Positive @High @Diagnosis
  Scenario: LAB-012 Select valid ICD code A09
    Given Order Lab form is open for patient ID "1000346562" with laboratory "COMMON HEALTH- LAB"
    When User selects Order Lab ICD code "A09" in diagnosis slot 1
    Then Order Lab diagnosis slot 1 should contain "A09"

  @LAB-013 @Positive @High @Diagnosis
  Scenario: LAB-013 Select valid ICD code A04.71
    Given Order Lab form is open for patient ID "1000346562" with laboratory "COMMON HEALTH- LAB"
    When User selects Order Lab ICD code "A04.71" in diagnosis slot 1
    Then Order Lab diagnosis slot 1 should contain "A04.71"

  @LAB-014 @Negative @Medium @Diagnosis
  Scenario: LAB-014 Search ICD using invalid code
    Given Order Lab form is open for patient ID "1000346562" with laboratory "COMMON HEALTH- LAB"
    When User opens Order Lab ICD selection modal for diagnosis slot 1
    And User searches Order Lab ICD modal for "ZZZ999"
    Then Order Lab ICD modal should show zero results and diagnosis slot 1 remains empty

  @LAB-015 @Negative @Low @Diagnosis
  Scenario: LAB-015 Attempt ICD search with blank input
    Given Order Lab form is open for patient ID "1000346562" with laboratory "COMMON HEALTH- LAB"
    When User opens Order Lab ICD selection modal for diagnosis slot 1
    And User searches Order Lab ICD modal for ""
    Then Order Lab ICD modal should handle blank search safely without selecting a diagnosis

  @LAB-016 @Positive @High @Diagnosis
  Scenario: LAB-016 Select multiple diagnosis codes
    Given Order Lab form is open for patient ID "1000346562" with laboratory "COMMON HEALTH- LAB"
    When User selects Order Lab ICD code "A09" in diagnosis slot 1
    And User selects Order Lab ICD code "A04.71" in diagnosis slot 2
    Then Order Lab diagnosis slot 1 should contain "A09"
    And Order Lab diagnosis slot 2 should contain "A04.71"

  @LAB-017 @Positive @Medium @Diagnosis
  Scenario: LAB-017 Remove or deselect a selected diagnosis
    Given Order Lab form is open for patient ID "1000346562" with laboratory "COMMON HEALTH- LAB"
    And User selects Order Lab ICD code "A09" in diagnosis slot 1
    And User selects Order Lab ICD code "A04.71" in diagnosis slot 2
    When User removes Order Lab diagnosis in slot 1
    Then Order Lab diagnosis slot 1 should be empty
    And Order Lab diagnosis slot 2 should contain "A04.71"

  @LAB-018 @Negative @Boundary @Medium @Diagnosis
  Scenario: LAB-018 Verify duplicate diagnosis selection handling
    Given Order Lab form is open for patient ID "1000346562" with laboratory "COMMON HEALTH- LAB"
    And User selects Order Lab ICD code "A09" in diagnosis slot 1
    When User attempts to select duplicate Order Lab ICD code "A09" in diagnosis slot 2
    Then Order Lab should prevent duplicate diagnosis entry or notify the user

  # ==================== Order / Diagnosis Association (LAB-019 to LAB-023) ====================

  @LAB-019 @Positive @High @OrderAssociation
  Scenario: LAB-019 Open order/reference 100000926
    Given Order Lab form is open for patient ID "1000346562" with laboratory "COMMON HEALTH- LAB"
    And User selects Order Lab ICD code "A09" in diagnosis slot 1
    When User associates diagnosis slot 1 and selects Order Lab procedure "100000926"
    Then Order Lab Selected Procedures List should contain "100000926"

  @LAB-020 @Positive @High @OrderAssociation
  Scenario: LAB-020 Select DIAGNOSIS option
    Given Order Lab form is open for patient ID "1000346562" with laboratory "COMMON HEALTH- LAB"
    And User selects Order Lab ICD code "A09" in diagnosis slot 1
    When User toggles diagnosis checkbox 1 for Order Lab procedure "100000926"
    Then Diagnosis checkbox 1 for Order Lab procedure "100000926" should be checked

  @LAB-021 @Positive @Boundary @Medium @OrderAssociation
  Scenario: LAB-021 Toggle DIAGNOSIS selection off and on
    Given Order Lab form is open for patient ID "1000346562" with laboratory "COMMON HEALTH- LAB"
    And User selects Order Lab ICD code "A09" in diagnosis slot 1
    When User toggles diagnosis checkbox 1 for Order Lab procedure "100000926"
    Then Diagnosis checkbox 1 for Order Lab procedure "100000926" should be checked
    When User toggles diagnosis checkbox 1 for Order Lab procedure "100000926"
    Then Diagnosis checkbox 1 for Order Lab procedure "100000926" should be unchecked

  @LAB-022 @Positive @High @OrderAssociation
  Scenario: LAB-022 Verify diagnosis association after navigating between order details
    Given Order Lab form is open for patient ID "1000346562" with laboratory "COMMON HEALTH- LAB"
    And User selects Order Lab ICD code "A09" in diagnosis slot 1
    And User selects Order Lab ICD code "A04.71" in diagnosis slot 2
    When User associates diagnosis slots 1 and 2 and selects Order Lab procedure "100000926"
    Then Order Lab Selected Procedures List should retain procedure "100000926" with diagnoses "A09" and "A04.71"

  @LAB-023 @Positive @Medium @OrderAssociation
  Scenario: LAB-023 Verify association for procedure/code 29878
    Given Order Lab form is open for patient ID "1000346562" with laboratory "COMMON HEALTH- LAB"
    And User selects Order Lab ICD code "A09" in diagnosis slot 1
    When User associates diagnosis slot 1 and selects Order Lab procedure "29878"
    Then Order Lab Selected Procedures List should contain "29878"

  # ==================== Patient Education Material (LAB-024 to LAB-026) ====================

  @LAB-024 @Positive @Medium @EducationMaterial
  Scenario: LAB-024 Open Patient Education Material
    Given Order Lab form has patient "1000346562" with lab "COMMON HEALTH- LAB" diagnosis "A09" and procedure "100000926"
    When User opens Order Lab Patient Education Material modal
    Then Order Lab Patient Education Material modal should be open with content

  @LAB-025 @Positive @Low @EducationMaterial
  Scenario: LAB-025 Close Patient Education Material without changes
    Given Order Lab form has patient "1000346562" with lab "COMMON HEALTH- LAB" diagnosis "A09" and procedure "100000926"
    When User opens Order Lab Patient Education Material modal
    And User closes the open Order Lab modal
    Then Order Lab modal should be closed and diagnosis "A09" with procedure "100000926" remain intact

  @LAB-026 @Positive @Medium @EducationMaterial
  Scenario: LAB-026 Verify content availability in education material
    Given Order Lab form has patient "1000346562" with lab "COMMON HEALTH- LAB" diagnosis "A09" and procedure "100000926"
    When User opens Order Lab Patient Education Material modal
    Then Order Lab Patient Education Material content should be readable and clinically relevant

  # ==================== Rules Check (LAB-027 to LAB-029) ====================

  @LAB-027 @Positive @High @RulesCheck
  Scenario: LAB-027 Run Check Rules with completed order details
    Given Order Lab form has patient "1000346562" with lab "COMMON HEALTH- LAB" diagnosis "A09" and procedure "100000926"
    When User clicks Order Lab Check Rules button
    Then Order Lab Check Rules should display rule-check status or guidance message

  @LAB-028 @Negative @High @RulesCheck
  Scenario: LAB-028 Run Check Rules with missing required details
    Given Order Lab form is open for patient ID "1000346562"
    When User clicks Order Lab Check Rules button
    Then Order Lab Check Rules should block or display validation guidance for missing details

  @LAB-029 @Positive @High @RulesCheck
  Scenario: LAB-029 Review rule-check findings
    Given Order Lab form has patient "1000346562" with lab "COMMON HEALTH- LAB" diagnosis "A09" and procedure "100000926"
    When User clicks Order Lab Check Rules button
    Then Order Lab rule-check findings or status message should be readable and non-empty

  # ==================== AI Rules Check (LAB-030 to LAB-032) ====================

  @LAB-030 @Positive @Medium @AIRulesCheck
  Scenario: LAB-030 Open AI Rules Check
    Given Order Lab form has patient "1000346562" with lab "COMMON HEALTH- LAB" diagnosis "A09" and procedure "100000926"
    When User clicks Order Lab AI Rules Check button
    Then Order Lab AI Rules Check modal should display validation results for procedure "100000926"

  @LAB-031 @Positive @Low @AIRulesCheck
  Scenario: LAB-031 Close AI Rules Check dialog
    Given Order Lab form has patient "1000346562" with lab "COMMON HEALTH- LAB" diagnosis "A09" and procedure "100000926"
    When User clicks Order Lab AI Rules Check button
    And User closes the open Order Lab modal
    Then Order Lab modal should be closed and diagnosis "A09" with procedure "100000926" remain intact

  @LAB-032 @Negative @Medium @AIRulesCheck
  Scenario: LAB-032 Run AI Rules Check with incomplete order information
    Given Order Lab form is open for patient ID "1000346562" with laboratory "COMMON HEALTH- LAB"
    When User clicks Order Lab AI Rules Check button
    Then Order Lab should gracefully report missing lab test information for AI Rules Check

  # ==================== Attachment (LAB-033 to LAB-039) ====================

  @LAB-033 @Positive @Medium @Attachment
  Scenario: LAB-033 Open attachment dialog
    Given Order Lab form is open for patient ID "1000346562"
    When User opens Order Lab Attachment dialog
    Then Order Lab Attachment dialog should be open

  @LAB-034 @Positive @High @Attachment
  Scenario: LAB-034 Choose and add a valid file
    Given Order Lab form is open for patient ID "1000346562"
    When User opens Order Lab Attachment dialog
    And User uploads valid Order Lab attachment file "Token List failure.png"
    Then Order Lab Attachment dialog should display attached file "Token List failure.png"

  @LAB-035 @Negative @Medium @Attachment
  Scenario: LAB-035 Attempt to add without choosing a file
    Given Order Lab form is open for patient ID "1000346562"
    When User opens Order Lab Attachment dialog
    And User clicks Add in Order Lab Attachment dialog without selecting a file
    Then Order Lab Attachment dialog should not add any empty attachment

  @LAB-036 @Negative @Medium @Attachment
  Scenario: LAB-036 Upload unsupported file type
    Given Order Lab form is open for patient ID "1000346562"
    When User opens Order Lab Attachment dialog
    And User uploads unsupported Order Lab attachment file "unsupported_test.exe"
    Then Order Lab should reject unsupported attachment type or validate file extension

  @LAB-037 @Boundary @Medium @Attachment
  Scenario: LAB-037 Upload file exceeding maximum allowed size
    Given Order Lab form is open for patient ID "1000346562"
    When User opens Order Lab Attachment dialog
    And User uploads oversized Order Lab attachment file "oversized_test.png"
    Then Order Lab should reject oversized attachment or enforce size validation

  @LAB-038 @Positive @High @Attachment
  Scenario: LAB-038 Verify attachment name and association
    Given Order Lab form has patient "1000346562" with lab "COMMON HEALTH- LAB" diagnosis "A09" and procedure "100000926"
    When User opens Order Lab Attachment dialog
    And User uploads valid Order Lab attachment file "Token List failure.png"
    Then Order Lab Attachment dialog should display attached file "Token List failure.png"
    And Order Lab attachment confirmation should associate file with pending order submission

  @LAB-039 @Positive @Low @Attachment
  Scenario: LAB-039 Close attachment dialog
    Given Order Lab form has patient "1000346562" with lab "COMMON HEALTH- LAB" diagnosis "A09" and procedure "100000926"
    When User opens Order Lab Attachment dialog
    And User uploads valid Order Lab attachment file "Token List failure.png"
    And User closes the open Order Lab modal
    Then Order Lab modal should be closed and diagnosis "A09" with procedure "100000926" remain intact

  # ==================== Send Order to Lab (LAB-040 to LAB-046) ====================

  @LAB-040 @Positive @Critical @SendOrder
  Scenario: LAB-040 Submit a complete valid lab order
    Given Order Lab form has patient "1000346562" with lab "COMMON HEALTH- LAB" diagnosis "A09" and procedure "100000926"
    And User enters a synthetic clinical note in Order Lab
    And User attaches valid file "Token List failure.png" to the Order Lab order
    When User clicks Send Order to Lab
    Then Order Lab submission should succeed with a confirmation state

  @LAB-041 @Negative @Critical @SendOrder
  Scenario: LAB-041 Submit without selecting a patient
    When User opens Order Lab entry URL without a patient ID
    And User attempts to send Order Lab without patient selection
    Then Order Lab submission without a patient should be blocked

  @LAB-042 @Negative @Critical @SendOrder
  Scenario: LAB-042 Submit without laboratory selection
    Given Order Lab form is open for patient ID "1000346562"
    When User clicks Send Order to Lab
    Then Order Lab should block submission and display laboratory required validation

  @LAB-043 @Negative @High @SendOrder
  Scenario: LAB-043 Submit without required diagnosis/order details
    Given Order Lab form is open for patient ID "1000346562" with laboratory "COMMON HEALTH- LAB"
    When User clicks Send Order to Lab
    Then Order Lab should block submission and display missing lab test validation

  @LAB-044 @Negative @Boundary @High @SendOrder
  Scenario: LAB-044 Prevent duplicate submission on repeated click
    Given Order Lab form has patient "1000346562" with lab "COMMON HEALTH- LAB" diagnosis "A09" and procedure "100000926"
    When User clicks Send Order to Lab repeatedly 3 times
    Then Order Lab should safely handle repeated clicks without creating duplicate orders

  @LAB-045 @Positive @Critical @SendOrder
  Scenario: LAB-045 Verify submission confirmation and order status
    Given Order Lab form has patient "1000346562" with lab "COMMON HEALTH- LAB" diagnosis "A09" and procedure "100000926"
    When User clicks Send Order to Lab
    Then Order Lab submission should display confirmation status and identifiable order reference

  @LAB-046 @Positive @High @SendOrder
  Scenario: LAB-046 Verify data persists after submission
    Given Order Lab form has patient "1000346562" with lab "COMMON HEALTH- LAB" diagnosis "A09" and procedure "100000926"
    And User attaches valid file "Token List failure.png" to the Order Lab order
    When User clicks Send Order to Lab
    Then Submitted Order Lab details should persist in Lab Order List

  # ==================== Navigation / UI (LAB-047 to LAB-048) ====================

  @LAB-047 @Positive @Low @NavigationUI
  Scenario: LAB-047 Verify page scroll does not lose entered data
    Given Order Lab form has patient "1000346562" with lab "COMMON HEALTH- LAB" diagnosis "A09" and procedure "100000926"
    And User enters a synthetic clinical note in Order Lab
    When User scrolls Order Lab page down and up
    Then Order Lab entered laboratory diagnosis procedure and synthetic note should remain unchanged

  @LAB-048 @Positive @Boundary @Low @NavigationUI
  Scenario: LAB-048 Verify dialogs open and close repeatedly
    Given Order Lab form has patient "1000346562" with lab "COMMON HEALTH- LAB" diagnosis "A09" and procedure "100000926"
    When User repeatedly opens and closes ICD Education AI Rules and Attachment dialogs
    Then All Order Lab dialogs should close cleanly without stuck overlays

  # ==================== Session / Reliability (LAB-049 to LAB-050) ====================

  @LAB-049 @Negative @High @SessionReliability
  Scenario: LAB-049 Handle session expiry during order entry
    Given Order Lab form has patient "1000346562" with lab "COMMON HEALTH- LAB" diagnosis "A09" and procedure "100000926"
    When User session expires during Order Lab entry and user attempts Send Order to Lab
    Then Order Lab should enforce session policy and not silently submit unsaved data

  @LAB-050 @Negative @High @SessionReliability
  Scenario: LAB-050 Verify error handling during service/network failure
    Given Order Lab form has patient "1000346562" with lab "COMMON HEALTH- LAB" diagnosis "A09" and procedure "100000926"
    When Service failure is simulated during Order Lab submission
    Then Order Lab should display an error message and never falsely report success
