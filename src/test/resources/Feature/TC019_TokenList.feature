@TokenList
Feature: Patient Details - Token List and Create New Token Management
  As an authorized Office Manager
  I want to filter the Token List, search and select patients, and create new patient tokens
  So that walk-in and follow-up patient queues are accurately tracked by location and physician

  # ==================== Positive Scenarios ====================

  @Positive @Critical @TOK_01
  Scenario: TOK_01 - Navigate to Token List under Patient Details and verify default layout
    Given User logs into Token List portal using configured staff credentials
    When User navigates to Token List under Patient Details
    Then Token List page should be displayed with default Location "NEW VALUE HOSPITAL" and Physician "All Physicians"
    And Token List table headers and action buttons should be visible

  @Positive @Critical @TOK_02
  Scenario: TOK_02 - End-to-End interlink flow from recorded Token List workflow
    Given User is logged in and on Token List page
    When User filters Token List by Location "COMMON HEALTH - PHARMACY"
    And User filters Token List by Location "NEW VALUE HOSPITAL" and Physician "Rasool Basir"
    And User clicks Search on Token List page
    And User clicks New Token on Token List page
    And User searches and selects a patient on New Token Select Patient page
    And User verifies Location "Hosp Warehouse" has no physicians on Create Token page
    And User submits a new Token on Create Token page with synthetic note using details:
      | location | NEW VALUE HOSPITAL                  |
      | physician| Karan Appi                          |
      | purpose  | F/U ER-Follow Up From Emergency Room|
      | noteBase | To Test                             |
    Then Token creation confirmation banner should display a generated Token Number
    When User searches Token List for Location "NEW VALUE HOSPITAL" and Physician "Karan Appi"
    Then Token List should display the newly created Token with status "Pending" and matching physician and purpose

  @Positive @High @TOK_03
  Scenario: TOK_03 - Create New Token with Physical Exam purpose via DataTable and verify in Token List
    Given User is logged in and on Token List page
    When User clicks New Token on Token List page
    And User searches and selects a patient on New Token Select Patient page
    And User submits a new Token on Create Token page with synthetic note using details:
      | location | NEW VALUE HOSPITAL |
      | physician| Rasool Basir       |
      | purpose  | PE-Physicial       |
      | noteBase | AutoQA Physical    |
    Then Token creation confirmation banner should display a generated Token Number
    When User searches Token List for Location "NEW VALUE HOSPITAL" and Physician "Rasool Basir"
    Then Token List should display the newly created Token with status "Pending" and matching physician and purpose

  @Positive @High @TOK_04
  Scenario: TOK_04 - Filter Token List by Location and specific Physician
    Given User is logged in and on Token List page
    When User filters Token List by Location "NEW VALUE HOSPITAL" and Physician "Karan Appi"
    And User clicks Search on Token List page
    Then Every displayed Token List row should match assigned physician "Karan Appi"

  @Positive @Medium @TOK_05
  Scenario: TOK_05 - Verify Clear button resets Token List filters and clears table rows
    Given User is logged in and on Token List page
    When User filters Token List by Location "NEW VALUE HOSPITAL" and Physician "Karan Appi"
    And User clicks Search on Token List page
    And User clicks Clear on Token List page
    Then Token List filters should reset to Location "NEW VALUE HOSPITAL" and Physician "All Physicians" with zero rows

  @Positive @Medium @TOK_06
  Scenario: TOK_06 - Verify Go Back button navigates from Token List to Office Manager Home
    Given User is logged in and on Token List page
    When User clicks Go Back on Token List page
    Then User should be navigated away from Token List to Office Manager Home

  @Positive @Medium @TOK_07
  Scenario: TOK_07 - Verify Cancel button on Create New Token discards unsaved input and returns to Token List
    Given User is logged in and on Token List page
    When User clicks New Token on Token List page
    And User searches and selects a patient on New Token Select Patient page
    And User fills Create Token details without submitting:
      | location | NEW VALUE HOSPITAL                  |
      | physician| Karan Appi                          |
      | purpose  | F/U ER-Follow Up From Emergency Room|
      | noteBase | Cancelled Token                     |
    And User clicks Cancel on Create Token page
    Then User should return to Token List and cancelled token should not appear after searching

  @Positive @Medium @TOK_08
  Scenario: TOK_08 - Verify Location with no assigned physicians shows empty Physician list and switching loads physicians
    Given User is logged in and on Token List page
    When User clicks New Token on Token List page
    And User searches and selects a patient on New Token Select Patient page
    Then Selecting Location "Hosp Warehouse" on Create Token page should show 0 physicians
    And Selecting Location "NEW VALUE HOSPITAL" on Create Token page should load physician "Karan Appi"

  @Positive @Medium @TOK_09
  Scenario: TOK_09 - Create New Token with optional Notes field left blank
    Given User is logged in and on Token List page
    When User clicks New Token on Token List page
    And User searches and selects a patient on New Token Select Patient page
    And User submits a new Token on Create Token page without optional notes:
      | location | NEW VALUE HOSPITAL |
      | physician| Karan Appi         |
      | purpose  | F/U-Follow Up      |
    Then Token creation confirmation banner should display a generated Token Number

  # ==================== Negative, Boundary & Security Scenarios ====================

  @Negative @Critical @TOK_10
  Scenario: TOK_10 - Validate all mandatory fields when submitting Create New Token form empty
    Given User is logged in and on Token List page
    When User clicks New Token on Token List page
    And User searches and selects a patient on New Token Select Patient page
    And User clicks Create Token without entering any details
    Then Create Token page should block submission and display all mandatory validation errors

  @Negative @Critical @TOK_11
  Scenario Outline: TOK_11 - Validate each mandatory Create New Token field individually
    Given User is logged in and on Token List page
    When User clicks New Token on Token List page
    And User searches and selects a patient on New Token Select Patient page
    And User fills Create Token form omitting "<missingField>" and clicks Create Token
    Then Create Token field "<missingField>" should display validation error "<expectedError>"
    And User should remain on Create Token page without generating a token

    Examples:
      | missingField | expectedError           |
      | location     | Please select location  |
      | physician    | Please select physician |
      | purpose      | Please select purpose   |

  @Negative @High @TOK_12
  Scenario Outline: TOK_12 - Search non-existing or invalid Patient ID on New Token Select Patient page
    Given User is logged in and on Token List page
    When User clicks New Token on Token List page
    And User searches Patient ID "<invalidPatientId>" on New Token Select Patient page
    Then New Token Select Patient page should return zero rows with no Select action

    Examples:
      | invalidPatientId |
      | 9999999999       |
      | INVALID-PAT-99   |

  @Negative @Medium @TOK_13
  Scenario: TOK_13 - Filter Token List by a past date with no tokens
    Given User is logged in and on Token List page
    When User enters Token Date "01/01/2020" on Token List page
    And User clicks Search on Token List page
    Then Token List should display zero token rows cleanly without errors

  @Boundary @Security @High @TOK_14
  Scenario: TOK_14 - Verify script or HTML input in Notes is handled safely without XSS execution
    Given User is logged in and on Token List page
    When User clicks New Token on Token List page
    And User searches and selects a patient on New Token Select Patient page
    And User submits a new Token on Create Token page with script payload in notes:
      | location | NEW VALUE HOSPITAL |
      | physician| Karan Appi         |
      | purpose  | F/U-Follow Up      |
      | payload  | <script>alert(1)</script> |
    Then No browser alert should trigger and Token workflow should handle script input safely

  @Negative @Critical @Security @TOK_15
  Scenario: TOK_15 - Direct unauthenticated URL access to Token List and Create Token redirects to login
    Given User opens a fresh unauthenticated browser for Token List
    When User opens Token List URL directly without logging in
    Then Unauthenticated user should be redirected to login page from Token module
    When User opens Create Token URL directly without logging in
    Then Unauthenticated user should be redirected to login page from Token module
