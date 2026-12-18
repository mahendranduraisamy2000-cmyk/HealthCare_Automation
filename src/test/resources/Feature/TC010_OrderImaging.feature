@OrderImaging
Feature: Order Imaging End-to-End Automation Suite (TC-IMG-001 to TC-IMG-032)

  # ==================== Patient Search & Selection (TC-IMG-001 to TC-IMG-005) ====================

  @TC-IMG-001 @Positive @High @PatientSearch
  Scenario: TC-IMG-001 Open Order Imaging patient search page
    Given Staff user logs into Order Imaging module with configured credentials
    When User navigates to Order Imaging patient search page
    Then Order Imaging patient search page title and search controls should be visible without errors

  @TC-IMG-002 @Positive @High @PatientSearch
  Scenario: TC-IMG-002 Search patients for an imaging order
    Given Staff user logs into Order Imaging module with configured credentials
    When User navigates to Order Imaging patient search page
    And User searches Order Imaging patient by ID "1000347234"
    Then Order Imaging patient search results should contain only matching patient "1000347234"

  @TC-IMG-003 @Positive @Medium @PatientSearch
  Scenario: TC-IMG-003 Navigate through patient search result pages
    Given Staff user logs into Order Imaging module with configured credentials
    When User navigates to Order Imaging patient search page
    And User searches Order Imaging patient by ID ""
    And User navigates to Order Imaging search results page 2
    Then Order Imaging search results page 2 should be active with patient records

  @TC-IMG-004 @Positive @High @PatientSelection
  Scenario: TC-IMG-004 Select a patient and open a new imaging order
    Given Staff user logs into Order Imaging module with configured credentials
    When User navigates to Order Imaging patient search page
    And User searches Order Imaging patient by ID "1000347234"
    And User selects patient "1000347234" from Order Imaging search results
    Then Order Imaging new order page should be open for patient "1000347234"

  @TC-IMG-005 @Positive @High @OrderImaging
  Scenario: TC-IMG-005 Verify imaging order form loads for selected patient
    Given Staff user logs into Order Imaging module with configured credentials
    And Order Imaging form is open for patient "1000347234"
    Then Order Imaging form should display patient context and order entry sections without errors

  # ==================== Provider & ICD Diagnosis Selection (TC-IMG-006 to TC-IMG-010) ====================

  @TC-IMG-006 @Positive @High @ProviderSelection
  Scenario: TC-IMG-006 Select an imaging provider or facility
    Given Staff user logs into Order Imaging module with configured credentials
    And Order Imaging form is open for patient "1000347234"
    When User selects Order Imaging provider "Alfa Scan"
    Then Selected Order Imaging provider should display "Alfa Scan"

  @TC-IMG-007 @Positive @High @Diagnosis
  Scenario: TC-IMG-007 Open ICD diagnosis selection
    Given Staff user logs into Order Imaging module with configured credentials
    And Order Imaging form is open for patient "1000347234" with provider "Alfa Scan"
    When User opens Order Imaging ICD modal for diagnosis slot 1
    Then Order Imaging ICD selection modal should be open and usable

  @TC-IMG-008 @Positive @High @Diagnosis
  Scenario: TC-IMG-008 Add first ICD diagnosis to imaging order
    Given Staff user logs into Order Imaging module with configured credentials
    And Order Imaging form is open for patient "1000347234" with provider "Alfa Scan"
    When User selects Order Imaging ICD code "A09" in diagnosis slot 1
    Then Order Imaging diagnosis slot 1 should contain "A09"

  @TC-IMG-009 @Positive @Medium @Diagnosis
  Scenario: TC-IMG-009 Add second ICD diagnosis to imaging order
    Given Staff user logs into Order Imaging module with configured credentials
    And Order Imaging form is open for patient "1000347234" with provider "Alfa Scan"
    When User selects Order Imaging ICD code "A09" in diagnosis slot 1
    And User selects Order Imaging ICD code "A18.6" in diagnosis slot 2
    Then Order Imaging diagnosis slot 1 should contain "A09"
    And Order Imaging diagnosis slot 2 should contain "A18.6"

  @TC-IMG-010 @Positive @High @Diagnosis
  Scenario: TC-IMG-010 Associate selected diagnoses with the imaging order
    Given Staff user logs into Order Imaging module with configured credentials
    And Order Imaging form is open for patient "1000347234" with provider "Alfa Scan"
    And User selects Order Imaging ICD code "A09" in diagnosis slot 1
    And User selects Order Imaging ICD code "A18.6" in diagnosis slot 2
    When User selects diagnosis checkboxes 1 and 2 for Order Imaging procedure "75756"
    Then Diagnosis checkboxes 1 and 2 for Order Imaging procedure "75756" should be selected

  # ==================== Procedure Selection (TC-IMG-011 to TC-IMG-012) ====================

  @TC-IMG-011 @Positive @High @ProcedureSelection
  Scenario: TC-IMG-011 Select an imaging procedure or service code
    Given Staff user logs into Order Imaging module with configured credentials
    And Order Imaging form is open for patient "1000347234" with provider "Alfa Scan"
    And User selects Order Imaging ICD code "A09" in diagnosis slot 1
    When User associates diagnosis slot 1 and selects Order Imaging procedure "75756"
    Then Order Imaging Selected Procedures List should contain "75756"

  @TC-IMG-012 @Positive @Medium @ProcedureSelection
  Scenario: TC-IMG-012 Select an additional imaging procedure code
    Given Staff user logs into Order Imaging module with configured credentials
    And Order Imaging form is open for patient "1000347234" with provider "Alfa Scan"
    And User selects Order Imaging ICD code "A09" in diagnosis slot 1
    When User associates diagnosis slot 1 and selects Order Imaging procedure "75756"
    And User associates diagnosis slot 1 and selects Order Imaging procedure "3020023"
    Then Order Imaging Selected Procedures List should contain "75756"
    And Order Imaging Selected Procedures List should contain "3020023"

  # ==================== Order Validation: Check Rules & AI Rules Check (TC-IMG-013 to TC-IMG-015) ====================

  @TC-IMG-013 @Positive @High @OrderValidation
  Scenario: TC-IMG-013 Validate imaging order using Check Rules
    Given Staff user logs into Order Imaging module with configured credentials
    And Order Imaging form is ready for patient "1000347234" with provider "Alfa Scan" diagnosis "A09" and procedure "75756"
    When User clicks Order Imaging Check Rules button
    Then Order Imaging Check Rules should display a readable validation result or guidance message

  @TC-IMG-014 @Positive @Medium @OrderValidation
  Scenario: TC-IMG-014 Run AI Rules Check
    Given Staff user logs into Order Imaging module with configured credentials
    And Order Imaging form is ready for patient "1000347234" with provider "Alfa Scan" diagnosis "A09" and procedure "75756"
    When User clicks Order Imaging AI Rules Check button
    Then Order Imaging AI Rules Check should display validation results for procedure "75756"

  @TC-IMG-015 @Positive @Low @OrderValidation
  Scenario: TC-IMG-015 Close the rule-check panel
    Given Staff user logs into Order Imaging module with configured credentials
    And Order Imaging form is ready for patient "1000347234" with provider "Alfa Scan" diagnosis "A09" and procedure "75756"
    When User clicks Order Imaging AI Rules Check button
    And User closes the open Order Imaging modal
    Then Order Imaging modal should close cleanly and retain diagnosis "A09" and procedure "75756"

  # ==================== Attachments (TC-IMG-016 to TC-IMG-018) ====================

  @TC-IMG-016 @Positive @Medium @Attachments
  Scenario: TC-IMG-016 Open attachment panel for imaging order
    Given Staff user logs into Order Imaging module with configured credentials
    And Order Imaging form is open for patient "1000347234"
    When User opens Order Imaging Attachment panel
    Then Order Imaging Attachment panel and file chooser should be visible

  @TC-IMG-017 @Positive @Medium @Attachments
  Scenario: TC-IMG-017 Upload a valid attachment to imaging order
    Given Staff user logs into Order Imaging module with configured credentials
    And Order Imaging form is open for patient "1000347234"
    When User opens Order Imaging Attachment panel
    And User uploads valid Order Imaging attachment "Order Medication Error.png"
    Then Order Imaging Attachment panel should display attached file "Order Medication Error.png"

  @TC-IMG-018 @Positive @Medium @Attachments
  Scenario: TC-IMG-018 Close attachment panel without uploading
    Given Staff user logs into Order Imaging module with configured credentials
    And Order Imaging form is open for patient "1000347234"
    When User opens Order Imaging Attachment panel
    And User selects Order Imaging file "Order Medication Error.png" without clicking Add
    And User closes the open Order Imaging modal
    And User opens Order Imaging Attachment panel
    Then Order Imaging Attachment panel should not falsely show "Order Medication Error.png" as uploaded

  # ==================== Order Submission, Order List, Details & Skip Approval (TC-IMG-019 to TC-IMG-023) ====================

  @TC-IMG-019 @Positive @Critical @OrderSubmission
  Scenario: TC-IMG-019 Submit a valid imaging order
    Given Staff user logs into Order Imaging module with configured credentials
    And Order Imaging form is ready for patient "1000347234" with provider "Alfa Scan" diagnosis "A09" and procedure "75756"
    When User clicks Order Imaging Send Order button
    Then Order Imaging submission should succeed with a generated Order ID
    And Newly generated Order Imaging record should appear in Image Order List with provider "Alfa Scan"

  @TC-IMG-020 @Positive @High @OrderList
  Scenario: TC-IMG-020 Verify submitted imaging order in order list
    Given Staff user logs into Order Imaging module with configured credentials
    And Order Imaging form is ready for patient "1000347234" with provider "Alfa Scan" diagnosis "A09" and procedure "75756"
    When User clicks Order Imaging Send Order button
    Then Order Imaging submission should succeed with a generated Order ID
    And Newly generated Order Imaging record should appear in Image Order List with provider "Alfa Scan"

  @TC-IMG-021 @Positive @High @OrderDetails
  Scenario: TC-IMG-021 Open submitted imaging order details
    Given Staff user logs into Order Imaging module with configured credentials
    And Order Imaging form is ready for patient "1000347234" with provider "Alfa Scan" diagnosis "A09" and procedure "75756"
    When User clicks Order Imaging Send Order button
    Then Order Imaging submission should succeed with a generated Order ID
    When User opens the generated Order Imaging record in Scan Order Details
    Then Scan Order Details should display the generated Order ID and patient "1000347234"

  @TC-IMG-022 @Positive @Low @OrderDetails
  Scenario: TC-IMG-022 Close imaging order details view
    Given Staff user logs into Order Imaging module with configured credentials
    And Order Imaging form is ready for patient "1000347234" with provider "Alfa Scan" diagnosis "A09" and procedure "75756"
    When User clicks Order Imaging Send Order button
    Then Order Imaging submission should succeed with a generated Order ID
    When User opens the generated Order Imaging record in Scan Order Details
    And User clicks Close on Scan Order Details
    Then User should return to Image Order List cleanly

  @TC-IMG-023 @Positive @High @Approval
  Scenario: TC-IMG-023 Use Skip Approval action for an eligible order
    Given Staff user logs into Order Imaging module with configured credentials
    And Order Imaging form is ready for patient "1000347234" with provider "Alfa Scan" diagnosis "A09" and procedure "75756"
    When User clicks Order Imaging Send Order button
    Then Order Imaging submission should succeed with a generated Order ID
    When User opens Image Order List and triggers Skip Approval for the generated order
    Then Order Imaging Skip Approval should update approval status or display clear confirmation

  # ==================== Negative & Validation Scenarios (TC-IMG-024 to TC-IMG-030) ====================

  @TC-IMG-024 @Negative @High @PatientSearch
  Scenario: TC-IMG-024 Verify mandatory patient selection validation
    Given Staff user logs into Order Imaging module with configured credentials
    When User opens Order Imaging entry URL without selecting a patient
    And User attempts to send Order Imaging without patient selection
    Then Order Imaging submission without patient should be blocked and no order ID generated

  @TC-IMG-025 @Negative @Medium @PatientSearch
  Scenario: TC-IMG-025 Verify patient search with no matching record
    Given Staff user logs into Order Imaging module with configured credentials
    When User navigates to Order Imaging patient search page
    And User searches Order Imaging patient using a non-existing synthetic patient ID
    Then Order Imaging patient search should display zero matching patients

  @TC-IMG-026 @Negative @Medium @Diagnosis
  Scenario: TC-IMG-026 Verify ICD diagnosis is not selected when checkbox is unchecked
    Given Staff user logs into Order Imaging module with configured credentials
    And Order Imaging form is open for patient "1000347234" with provider "Alfa Scan"
    And User selects Order Imaging ICD code "A09" in diagnosis slot 1
    When User attempts to add Order Imaging procedure "75756" with diagnosis checkbox 1 unchecked
    Then Unchecked diagnosis should block adding procedure "75756" to Selected Procedures List

  @TC-IMG-027 @Negative @Critical @OrderValidation
  Scenario: TC-IMG-027 Verify order validation with missing required information
    Given Staff user logs into Order Imaging module with configured credentials
    And Order Imaging form is open for patient "1000347234"
    When User clicks Order Imaging Send Order button
    Then Order Imaging should display required field validation and create no order

  @TC-IMG-028 @Negative @Medium @Attachments
  Scenario: TC-IMG-028 Verify invalid or unsupported attachment is rejected
    Given Staff user logs into Order Imaging module with configured credentials
    And Order Imaging form is open for patient "1000347234"
    When User opens Order Imaging Attachment panel
    And User uploads unsupported Order Imaging attachment "unsupported_imaging_test.exe"
    Then Order Imaging should reject unsupported attachment and not show it as uploaded

  @TC-IMG-029 @Negative @High @OrderSubmission
  Scenario: TC-IMG-029 Verify duplicate Send Order action does not create duplicate orders
    Given Staff user logs into Order Imaging module with configured credentials
    And User records current Order Imaging list count before submission
    And Order Imaging form is ready for patient "1000347234" with provider "Alfa Scan" diagnosis "A09" and procedure "75756"
    When User clicks Order Imaging Send Order button rapidly 2 times
    Then Image Order List should contain at most one new order from the repeated submission

  @TC-IMG-030 @Negative @High @Approval
  Scenario: TC-IMG-030 Verify user cannot skip approval without authorization
    Given Unauthorized user attempts to access Order Imaging approval controls
    Then Unauthorized user should be denied Skip Approval access

  # ==================== Persistence & Consistency (TC-IMG-031 to TC-IMG-032) ====================

  @TC-IMG-031 @Positive @Medium @OrderImaging
  Scenario: TC-IMG-031 Verify order data persists after navigating between order sections
    Given Staff user logs into Order Imaging module with configured credentials
    And Order Imaging form is open for patient "1000347234" with provider "Alfa Scan"
    And User selects Order Imaging ICD code "A09" in diagnosis slot 1
    And User selects Order Imaging ICD code "A18.6" in diagnosis slot 2
    And User associates diagnosis slot 1 and selects Order Imaging procedure "75756"
    When User navigates across Order Imaging panels and scrolls the order form
    Then Order Imaging provider "Alfa Scan" diagnoses "A09" and "A18.6" and procedure "75756" should remain intact

  @TC-IMG-032 @Positive @High @OrderDetails
  Scenario: TC-IMG-032 Verify order details are read consistently after submission
    Given Staff user logs into Order Imaging module with configured credentials
    And Order Imaging form is ready for patient "1000347234" with provider "Alfa Scan" diagnosis "A09" and procedure "75756"
    When User clicks Order Imaging Send Order button
    Then Order Imaging submission should succeed with a generated Order ID
    When User opens the generated Order Imaging record in Scan Order Details
    Then Scan Order Details should match submitted patient "1000347234" provider "Alfa Scan" and procedure "75756"
