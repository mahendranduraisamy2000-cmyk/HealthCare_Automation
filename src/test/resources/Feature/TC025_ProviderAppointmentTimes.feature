@ProviderAppointmentTimes
Feature: Provider Appointment Times Management (Create, Copy, Search, Modify, Review, Delete & Validations)
  Tag Strategy:
    - @Smoke      : Tight critical path only (TC001 Open, TC018 Create, TC026 Search, TC034 Modify & Save, TC039 Delete)
    - @Sanity     : Core functional flows and field validations
    - @Regression : Full suite (TC001-TC046)

  Test Data & Preconditions:
    - Synthetic Appt Reason values are generated via DataFaker with a unique timestamp + sequence suffix
      (<= 32 chars to match input maxlength) so repeated or parallel runs never collide with duplicate checks (TC043).
    - All synthetic records created during a scenario are automatically deleted in the @After cleanup hook.

  Background:
    Given the user is logged into the application for Provider Appointment Times

  @Smoke @Sanity @Regression @PAT001
  Scenario: TC001 - Verify that the Provider Appointment Times page opens successfully
    When the user navigates to Practice Details and opens Provider Appt Times
    Then the Create Provider Appointment Times page should open without errors

  @Sanity @Regression @PAT002
  Scenario: TC002 - Verify that all required fields are displayed on the create page
    Given the user is on the Create Provider Appointment Times page
    Then all required Provider Appointment Times fields should be displayed on the create page

  @Sanity @Regression @PAT003
  Scenario: TC003 - Verify that the Location dropdown displays available locations
    Given the user is on the Create Provider Appointment Times page
    When the user opens the Provider Appt Times Location dropdown
    Then available practice locations should be displayed in the Location dropdown

  @Sanity @Regression @PAT004
  Scenario: TC004 - Verify that the Physician/Provider dropdown prompts to select a location first
    Given the user is on the Create Provider Appointment Times page
    When the user opens the Provider Appt Times Physician dropdown without selecting a location
    Then a prompt message to select a location first should be displayed

  @Sanity @Regression @PAT005
  Scenario: TC005 - Verify that providers are displayed based on the selected location
    Given the user is on the Create Provider Appointment Times page
    When the user selects a practice location on Provider Appt Times and opens the Physician dropdown
    Then only providers associated with the selected location should be displayed

  @Regression @PAT006
  Scenario: TC006 - Verify that the provider dropdown supports searching
    Given the user is on the Create Provider Appointment Times page
    When the user selects a practice location and searches for a provider name in the Physician dropdown
    Then matching provider names should be displayed in the Physician dropdown

  @Sanity @Regression @PAT007
  Scenario: TC007 - Verify that the appointment reason field accepts valid text
    Given the user is on the Create Provider Appointment Times page
    When the user enters a valid synthetic appointment reason
    Then the entered appointment reason should be accepted in the Appt Reason field

  @Sanity @Regression @PAT008
  Scenario: TC008 - Verify that the appointment reason field does not accept blank values
    Given the user is on the Create Provider Appointment Times page
    When the user fills all fields except Appt Reason and submits Provider Appt Times
    Then a mandatory validation message for Appt Reason should be displayed

  @Sanity @Regression @PAT009
  Scenario: TC009 - Verify that the Minutes field accepts a valid duration
    Given the user is on the Create Provider Appointment Times page
    When the user enters a valid numeric duration in the Minutes field
    Then the entered duration should be accepted in the Minutes field

  @Regression @PAT010
  Scenario Outline: TC010 - Verify that the Minutes field rejects zero or negative values (<invalidMinutes>)
    Given the user is on the Create Provider Appointment Times page
    When the user fills valid Provider Appt Times details with invalid Minutes "<invalidMinutes>" and clicks Submit
    Then the invalid Minutes duration should be rejected and submission should be blocked

    Examples:
      | invalidMinutes |
      | 0              |
      | -10            |

  @Regression @PAT011
  Scenario: TC011 - Verify that the Minutes field accepts only numeric values
    Given the user is on the Create Provider Appointment Times page
    When the user enters non-numeric characters "abc@#!" in the Minutes field
    Then non-numeric characters should not be accepted in the Minutes field

  @Sanity @Regression @PAT012
  Scenario: TC012 - Verify that Max per Shift accepts a valid patient count
    Given the user is on the Create Provider Appointment Times page
    When the user enters a valid numeric patient count in the Max per Shift field
    Then the entered patient count should be accepted in the Max per Shift field

  @Regression @PAT013
  Scenario Outline: TC013 - Verify that Max per Shift rejects zero or negative values (<invalidShift>)
    Given the user is on the Create Provider Appointment Times page
    When the user fills valid Provider Appt Times details with invalid Max per Shift "<invalidShift>" and clicks Submit
    Then the invalid Max per Shift limit should be rejected and submission should be blocked

    Examples:
      | invalidShift |
      | 0            |
      | -5           |

  @Regression @PAT014
  Scenario: TC014 - Verify that Max per Shift accepts only numeric values
    Given the user is on the Create Provider Appointment Times page
    When the user enters non-numeric characters "xyz$%!" in the Max per Shift field
    Then non-numeric characters should not be accepted in the Max per Shift field

  @Regression @PAT015
  Scenario: TC015 - Verify that the Color dropdown displays available colors with color indicators
    Given the user is on the Create Provider Appointment Times page
    When the user opens the Provider Appt Times Color dropdown
    Then available colors should be displayed with color swatch indicators

  @Regression @PAT016
  Scenario: TC016 - Verify that a color can be selected for an appointment reason
    Given the user is on the Create Provider Appointment Times page
    When the user selects color "Orange" in the Provider Appt Times Color dropdown
    Then the selected color "Orange" should be displayed in the Color field

  @Sanity @Regression @PAT017
  Scenario: TC017 - Verify that the form cannot be submitted when mandatory fields are empty
    Given the user is on the Create Provider Appointment Times page
    When the user leaves all Provider Appt Times mandatory fields empty and clicks Submit
    Then mandatory validation messages should be displayed for all required Provider Appt Times fields

  @Smoke @Sanity @Regression @PAT018
  Scenario: TC018 - Verify that an appointment reason can be created with valid details
    Given the user is on the Create Provider Appointment Times page
    When the user submits a valid Provider Appointment Time with a unique DataFaker Appt Reason
      | ApptReasonPattern             | Minutes | MaxPerShift | Color |
      | PAT <fakerSymptom> <uniqueId> | 20      | 6           | Green |
    Then the appointment reason should be created successfully with a confirmation message

  @Regression @PAT019
  Scenario: TC019 - Verify that the form is cleared when Clear is clicked
    Given the user is on the Create Provider Appointment Times page
    When the user populates all Provider Appt Times create form fields and clicks Clear
    Then all entered Provider Appt Times form values should be cleared

  @Regression @PAT020
  Scenario: TC020 - Verify that Cancel exits the create form without saving
    Given the user is on the Create Provider Appointment Times page
    When the user populates the Provider Appt Times create form and clicks Cancel
    Then the user should exit the create page and the appointment reason should not be created

  @Regression @PAT021
  Scenario: TC021 - Verify that the Copy Appointment Reasons section is displayed
    Given the user is on the Create Provider Appointment Times page
    When the user scrolls to the Copy Appointment Reasons section
    Then the Copy Appointment Reasons controls should all be displayed

  @Regression @PAT022
  Scenario: TC022 - Verify that source providers depend on the selected source location
    Given the user is on the Create Provider Appointment Times page
    When the user selects a Source Location in Copy Appointment Reasons and opens Source Physician dropdown
    Then source providers associated with the selected source location should be displayed

  @Sanity @Regression @PAT023
  Scenario: TC023 - Verify that appointment reasons are displayed for the selected source provider
    Given an appointment reason exists for a source location and provider
    When the user selects that Source Location and Source Physician and opens Source Appt Reason dropdown
    Then appointment reasons configured for that source provider should be displayed

  @Sanity @Regression @PAT024
  Scenario: TC024 - Verify that Copy copies the selected appointment reason
    Given an appointment reason exists for a source location and provider
    When the user selects a destination location and provider and copies the selected source appointment reason
    Then the selected appointment reason should be copied successfully with a confirmation message

  @Sanity @Regression @PAT025
  Scenario: TC025 - Verify that Copy All copies all appointment reasons from the selected source
    Given an appointment reason exists for a source location and provider
    When the user selects a destination location and provider and clicks Copy All from the source provider
    Then all available appointment reasons should be copied successfully with a confirmation message

  @Smoke @Sanity @Regression @PAT026
  Scenario: TC026 - Verify that the search page displays configured appointment time records
    When the user opens Search/Modify and selects Provider Appt Times
    Then the Provider Appt Times search page should display configured appointment time records

  @Sanity @Regression @PAT027
  Scenario: TC027 - Verify that the search table displays all expected columns
    Given the user is on the Provider Appt Times search page
    Then the Provider Appt Times search table should display the expected columns
      | Column Header           |
      | APPTIME.NO              |
      | PHYSICIAN/PROVIDER NAME |
      | LOCATION                |
      | REASON                  |
      | MINUTES                 |
      | SHIFT                   |
      | COLOR                   |
      | ACTION                  |

  @Sanity @Regression @PAT028
  Scenario: TC028 - Verify that the created appointment reason appears in search results
    Given the user creates a synthetic Provider Appointment Time record
    When the user opens the Provider Appt Times search page
    Then the created Provider Appointment Time record should appear in search results with matching details

  @Sanity @Regression @PAT029
  Scenario: TC029 - Verify that Modify opens the selected appointment record
    Given the user creates a synthetic Provider Appointment Time record
    When the user opens the Provider Appt Times search page and clicks Modify on the created record
    Then the Modify Provider Appointment Times page should open for the selected record

  @Sanity @Regression @PAT030
  Scenario: TC030 - Verify that existing appointment details are populated correctly in Modify
    Given the user creates a synthetic Provider Appointment Time record
    When the user opens the Provider Appt Times search page and clicks Modify on the created record
    Then existing Provider Appointment Time details should be populated accurately on the Modify page

  @Sanity @Regression @PAT031
  Scenario: TC031 - Verify that appointment details can be updated
    Given the user creates a synthetic Provider Appointment Time record
    When the user opens the created record in Modify and updates Minutes to "35" and Max per Shift to "8" and clicks Submit
    Then the review page should display the updated Minutes "35" and Max per Shift "8"

  @Sanity @Regression @PAT032
  Scenario: TC032 - Verify that the review page displays updated details before saving
    Given the user creates a synthetic Provider Appointment Time record
    When the user opens the created record in Modify and updates Minutes to "40" and Max per Shift to "9" and clicks Submit
    Then the review confirmation screen should display all updated details and review action buttons

  @Regression @PAT033
  Scenario: TC033 - Verify that Modify returns to the edit page from the review screen
    Given the user creates a synthetic Provider Appointment Time record
    When the user opens the created record in Modify and updates Minutes to "45" and Max per Shift to "7" and clicks Submit
    And the user clicks Modify on the Provider Appt Times review page
    Then the Modify edit page should reopen with Minutes "45" and Max per Shift "7" retained

  @Smoke @Sanity @Regression @PAT034
  Scenario: TC034 - Verify that Confirm & Save updates the appointment record
    Given the user creates a synthetic Provider Appointment Time record
    When the user opens the created record in Modify and updates Minutes to "30" and Max per Shift to "6" and clicks Submit
    And the user clicks Confirm & Save on the Provider Appt Times review page
    Then the appointment record should be updated successfully with a confirmation message

  @Regression @PAT035
  Scenario: TC035 - Verify that Cancel on the review page does not save changes
    Given the user creates a synthetic Provider Appointment Time record
    When the user opens the created record in Modify and updates Minutes to "55" and Max per Shift to "11" and clicks Submit
    And the user clicks Cancel on the Provider Appt Times review page
    Then the updated changes should not be saved in the Provider Appt Times search results

  @Sanity @Regression @PAT036
  Scenario: TC036 - Verify that updated details are reflected in search results
    Given the user creates a synthetic Provider Appointment Time record
    When the user modifies the created record to Minutes "25" and Max per Shift "4" and confirms save
    Then the Provider Appt Times search results should reflect Minutes "25" and Max per Shift "4" for the record

  @Regression @PAT037
  Scenario: TC037 - Verify that Clear resets the values on the Modify page
    Given the user creates a synthetic Provider Appointment Time record
    When the user opens the Provider Appt Times search page and clicks Modify on the created record
    And the user clicks Clear on the Modify Provider Appointment Times page
    Then editable fields on the Modify Provider Appointment Times page should be cleared

  @Regression @PAT038
  Scenario: TC038 - Verify that Delete is available for an existing appointment record
    Given the user creates a synthetic Provider Appointment Time record
    When the user opens the Provider Appt Times search page and clicks Modify on the created record
    Then the Delete button should be displayed and enabled on the Modify page

  @Smoke @Sanity @Regression @PAT039
  Scenario: TC039 - Verify that an appointment record can be deleted
    Given the user creates a synthetic Provider Appointment Time record
    When the user opens the created record in Modify and deletes it with confirmation
    Then the deleted Provider Appointment Time record should no longer appear in search results

  @Regression @PAT040
  Scenario: TC040 - Verify that pagination works when multiple records are available
    Given the user is on the Provider Appt Times search page
    When the user navigates to the next page in Provider Appt Times search results
    Then the next page of Provider Appointment Time records should be displayed correctly

  @Regression @PAT041
  Scenario: TC041 - Verify that the selected appointment color is displayed correctly in search results
    Given the user creates a synthetic Provider Appointment Time record with color "Violet"
    When the user opens the Provider Appt Times search page
    Then the search results should display color "Violet" with a visible color swatch indicator for the record

  @Regression @PAT042
  Scenario: TC042 - Verify that different appointment reasons can be configured for the same provider
    Given the user is on the Create Provider Appointment Times page
    When the user creates two different synthetic appointment reasons for the same location and provider
    Then both appointment reasons should be saved and displayed in the Provider Appt Times search results

  @Regression @PAT043
  Scenario: TC043 - Verify duplicate appointment reason handling for the same provider
    Given the user creates a synthetic Provider Appointment Time record
    When the user attempts to create a duplicate appointment reason with the same location and provider
    Then the application should prevent duplicate appointment reason creation or show a validation message

  @Sanity @Regression @PAT044
  Scenario: TC044 - Verify that an appointment reason is associated with the selected location and provider
    Given the user creates a synthetic Provider Appointment Time record
    When the user opens the Provider Appt Times search page
    Then the saved appointment reason should be associated with the exact selected location and provider

  @Regression @PAT045
  Scenario: TC045 - Verify Minute field does not accept duration more than 4 digits
    Given the user is on the Create Provider Appointment Times page
    When the user fills valid Provider Appt Times details with a 5-digit Minutes value "12345" and clicks Submit
    Then the 5-digit Minutes duration should not be accepted

  @Regression @PAT046
  Scenario: TC046 - Verify Max per Shift does not accept patient count more than 4 digits
    Given the user is on the Create Provider Appointment Times page
    When the user fills valid Provider Appt Times details with a 5-digit Max per Shift value "12345" and clicks Submit
    Then the 5-digit Max per Shift patient count should not be accepted

