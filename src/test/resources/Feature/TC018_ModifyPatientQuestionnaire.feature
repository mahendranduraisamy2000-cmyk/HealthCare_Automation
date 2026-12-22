@ModifyPatientQuestionnaire
Feature: Modify Patient Questionnaire
  As an authorized healthcare office manager
  I want to edit and validate existing questionnaire questions and choices from Search Questionnarie results
  So that clinical questionnaires stay accurate, complete, and safe

  Background:
    Given user launches the application
    And user logs in with valid credentials
    And user opens Modify Questionnarie for configured test question


  @MQ001 @Positive @Smoke @High
  Scenario: Open Modify Questionnarie from Search results and verify pre-populated fields
    Then Modify Questionnarie page should be displayed with breadcrumb
    And pre-populated questionnaire fields should match the configured question record

  @MQ002 @Positive @Smoke @High
  Scenario: Update mandatory Question text and verify persistence
    When user updates questionnaire Question to "Fever with cough updated QA check"
    And user clicks questionnaire Submit button
    Then questionnaire update should succeed cleanly
    And updated questionnaire Question "Fever with cough updated QA check" should persist and be restored

  @MQ003 @Positive @High
  Scenario: Update Add To EMR dropdown selection and verify persistence
    When user selects questionnaire Add To EMR option "Yes"
    And user clicks questionnaire Submit button
    Then questionnaire update should succeed cleanly
    And updated questionnaire Add To EMR "Yes" should persist and be restored

  @MQ004 @Positive @High
  Scenario: Update Choice 1 to Choice 4 values for Multiple question and verify persistence
    When user updates questionnaire choices to "Mild", "Moderate", "Severe", "None"
    And user clicks questionnaire Submit button
    Then questionnaire update should succeed cleanly
    And updated questionnaire choices "Mild", "Moderate", "Severe", "None" should persist and be restored

  @MQ005 @Positive @High
  Scenario: Change question type radio from Multiple to Descriptive and verify persistence
    When user selects questionnaire type radio "Descriptive"
    Then questionnaire choice inputs should be hidden
    When user clicks questionnaire Submit button
    Then questionnaire update should succeed cleanly
    And questionnaire type "Descriptive" should persist in results and be restored

  @MQ006 @Positive @High
  Scenario: Change question type radio to Optional with valid choices and verify persistence
    When user selects questionnaire type radio "Optional"
    Then questionnaire choice inputs count should be 4
    When user clicks questionnaire Submit button
    Then questionnaire update should succeed cleanly
    And questionnaire type "Optional" should persist in results and be restored

  @MQ007 @Positive @High
  Scenario: Verify Clear button resets modified fields back to original values
    When user updates questionnaire Question to "Temporary modified text"
    And user clicks questionnaire Clear button
    Then questionnaire Question field should reset to original loaded value

  @MQ008 @Positive @High
  Scenario: Verify Cancel button discards unsaved changes and navigates away
    When user updates questionnaire Question to "Unsaved cancel edit"
    And user clicks questionnaire Cancel button
    Then user should navigate away from Modify Questionnarie page
    And reopening Modify Questionnarie should show original Question text

  @MQ009 @Positive @Medium
  Scenario: Verify Back button navigates back without saving unsaved edits
    When user updates questionnaire Question to "Unsaved back edit"
    And user clicks questionnaire Back button
    Then user should navigate away from Modify Questionnarie page
    And reopening Modify Questionnarie should show original Question text


  @MQ010 @Negative @High
  Scenario: Submit form with empty mandatory Question field
    When user clears questionnaire Question field
    And user clicks questionnaire Submit button
    Then questionnaire validation message should contain "Question is mandatory"

  @MQ011 @Negative @High
  Scenario: Submit Multiple question with all Choice fields empty
    When user clears all four questionnaire Choice fields
    And user clicks questionnaire Submit button
    Then questionnaire validation message should contain "at least two choices"

  @MQ012 @Negative @High
  Scenario: Submit Multiple question with only one Choice populated
    When user updates questionnaire choices to "OnlyOne", "", "", ""
    And user clicks questionnaire Submit button
    Then questionnaire validation message should contain "at least two choices"

  @MQ013 @Negative @High
  Scenario: Submit Optional question with fewer than two Choices populated
    When user selects questionnaire type radio "Optional"
    And user updates questionnaire choices to "SingleOpt", "", "", ""
    And user clicks questionnaire Submit button
    Then questionnaire validation message should contain "at least two choices"

  @MQ014 @Negative @Medium
  Scenario: Submit Multiple question with duplicate Choice values handled safely
    When user updates questionnaire choices to "Yes", "Yes", "", ""
    And user clicks questionnaire Submit button
    Then questionnaire duplicate choices should be handled safely and restored

  @MQ015 @Negative @Medium
  Scenario: Submit Question with special characters only handled cleanly without server error
    When user updates questionnaire Question to "@@@###$$$"
    And user clicks questionnaire Submit button
    Then questionnaire special input should be handled safely and restored

  @MQ016 @Boundary @Medium
  Scenario: BVA - Question textarea enforces 1024 max character limit
    When user enters an over-limit 1050 character string in questionnaire Question
    Then questionnaire Question length should not exceed 1024 characters

  @MQ017 @Boundary @Medium
  Scenario: BVA - Choice fields enforce 200 max character limit
    When user enters an over-limit 220 character string in questionnaire Choice 1
    Then questionnaire Choice 1 length should not exceed 200 characters

  @MQ018 @Boundary @Medium
  Scenario: BVA - Save Multiple question with minimum valid 2 choices and verify persistence
    When user updates questionnaire choices to "Alpha", "Beta", "", ""
    And user clicks questionnaire Submit button
    Then questionnaire update should succeed cleanly
    And updated questionnaire choices "Alpha", "Beta", "", "" should persist and be restored

  @MQ019 @Edge @High
  Scenario: Edge - Whitespace-only Question is blocked by mandatory validation
    When user updates questionnaire Question to "     "
    And user clicks questionnaire Submit button
    Then questionnaire validation message should contain "Question is mandatory"

  @MQ021 @Edge @Medium
  Scenario: Edge - Rapid repeated clicks on Submit and browser refresh discard unsaved edits
    When user updates questionnaire Question to "Unsaved refresh edit"
    And user refreshes Modify Questionnarie page
    Then questionnaire Question field should reset to original loaded value
    When user clicks questionnaire Submit button rapidly 3 times
    Then questionnaire update should succeed cleanly

  @MQ022 @Edge @High
  Scenario: Edge - Direct URL access with invalid Q.NO and after session logout
    When user opens Modify Questionnarie directly with invalid Q.NO "9999999999"
    Then invalid Q.NO should show error and not expose question data
    When user clears session and opens Modify Questionnarie directly
    Then questionnaire user should be redirected to Login page

