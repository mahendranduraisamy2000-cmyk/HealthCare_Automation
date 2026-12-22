@ModifySearchAuthorization
Feature: Modify Search Authorization
  As an authorized healthcare office manager
  I want to search active patient insurance authorizations
  So that I can quickly look up valid authorization records accurately and safely

  Background:
    Given user launches the application
    And user logs in with valid credentials
    And user navigates to the Modify Search Authorization page

  @SAU001 @Positive @Smoke @High
  Scenario: Verify Modify Search Authorization page UI layout, headers, and default state
    Then Modify Search Authorization page should be displayed
    And all Modify Search Authorization fields and table headers should be visible
    And Modify Search Authorization Order by dropdown should default to "Patient Id"

  @SAU002 @Positive @Smoke @High
  Scenario: Search authorization using exact valid Patient ID
    When user enters authorization Patient ID "1000346531"
    And user clicks authorization Search button
    Then matching authorization for "Asim Gyasi" with Auth No "123556" and Auth ID "121452" should be displayed

  @SAU003 @Positive @High
  Scenario: Search authorization using valid First Name
    When user enters authorization First Name "Asim"
    And user clicks authorization Search button
    Then all displayed authorization records should match "Asim"

  @SAU004 @Positive @High
  Scenario: Search authorization using valid Last Name
    When user enters authorization Last Name "Gyasi"
    And user clicks authorization Search button
    Then all displayed authorization records should match "Gyasi"

  @SAU005 @Positive @Smoke @High
  Scenario: Search authorization using multiple combined valid criteria
    When user enters authorization Patient ID "1000346531"
    And user enters authorization First Name "Asim"
    And user enters authorization Last Name "Gyasi"
    And user clicks authorization Search button
    Then matching authorization for "Asim Gyasi" should be displayed

  @SAU006 @Positive @Medium
  Scenario Outline: Sort authorization search results using Order by dropdown
    When user selects authorization Order by "<orderOption>"
    And user clicks authorization Search button
    Then authorization search results should be displayed cleanly

    Examples:
      | orderOption |
      | Patient Id  |
      | First Name  |
      | Last Name   |

  @SAU007 @Positive @High
  Scenario: Verify multiple active authorizations for a single patient with no duplicates
    When user enters authorization Patient ID "1000346531"
    And user clicks authorization Search button
    Then multiple authorization records should be displayed without duplicates

  @SAU008 @Positive @Medium
  Scenario: Verify Go Back button navigates away from Modify Search Authorization page
    When user clicks authorization Go Back button
    Then user should be navigated away from Modify Search Authorization page

  @SAU009 @Negative @High
  Scenario: Search authorization with non-existent Patient ID
    When user enters authorization Patient ID "100035447745"
    And user clicks authorization Search button
    Then no authorization records should be displayed with empty state message

  @SAU010 @Negative @High
  Scenario: Search authorization for existing patient with no active authorizations
    When user enters authorization Patient ID "1000354477"
    And user clicks authorization Search button
    Then no authorization records should be displayed with empty state message

  @SAU011 @Negative @Medium
  Scenario: Search authorization with non-existing First Name
    When user enters authorization First Name "karthi"
    And user clicks authorization Search button
    Then no authorization records should be displayed with empty state message

  @SAU012 @Negative @Medium
  Scenario: Search authorization with non-existing Last Name
    When user enters authorization Last Name "reddy"
    And user clicks authorization Search button
    Then no authorization records should be displayed with empty state message

  @SAU013 @Negative @Medium
  Scenario Outline: Search authorization with invalid characters in Patient ID
    When user enters authorization Patient ID "<patientId>"
    And user clicks authorization Search button
    Then invalid authorization input should be rejected or return no records

    Examples:
      | patientId |
      | @@@###    |

  @SAU014 @Negative @Medium
  Scenario Outline: Search authorization with special characters or numbers in First Name
    When user enters authorization First Name "<firstName>"
    And user clicks authorization Search button
    Then invalid authorization input should be rejected or return no records

    Examples:
      | firstName |
      | Asim123@  |

  @SAU015 @Negative @High
  Scenario: Search authorization with mismatching Patient ID and Last Name
    When user enters authorization Patient ID "1000354477"
    And user enters authorization Last Name "Khan"
    And user clicks authorization Search button
    Then no authorization records should be displayed with empty state message

  @SAU016 @Boundary @Medium
  Scenario Outline: BVA - Search authorization with lower boundary Patient ID values
    When user enters authorization Patient ID "<patientId>"
    And user clicks authorization Search button
    Then authorization boundary input should be handled safely without server error

    Examples:
      | patientId |
      | -1        |
      | 10003     |

  @SAU017 @Boundary @High
  Scenario: BVA - Search authorization with Patient ID exceeding maximum length
    When user enters authorization Patient ID "100034653199999"
    And user clicks authorization Search button
    Then invalid authorization input should be rejected or return no records

  @SAU018 @Boundary @Medium
  Scenario: BVA - Search authorization with maximum length First Name and User Name
    When user enters authorization First Name "ABCDEFGHIJKLMNOPQRSTUVWXYZABCDEFGHIJKLMNOPQRSTUVWX"
    And user clicks authorization Search button
    Then authorization boundary input should be handled safely without server error

  @SAU019 @Edge @Medium
  Scenario: Edge - Blank search without entering any criteria loads active authorizations cleanly
    When user clicks authorization Search button
    Then authorization search results should be displayed cleanly

  @SAU020 @Edge @Medium
  Scenario: Edge - Search authorization with whitespace-only First Name
    When user enters authorization First Name "  Asim   "
    And user clicks authorization Search button
    Then authorization boundary input should be handled safely without server error

  @SAU021 @Edge @Medium
  Scenario Outline: Edge - Case-insensitivity and partial prefix search on First Name
    When user enters authorization First Name "<nameValue>"
    And user clicks authorization Search button
    Then authorization text search "<nameValue>" should follow configured matching rules

    Examples:
      | nameValue |
      | ASIM      |
      | asim      |

  @SAU022 @Edge @Medium
  Scenario: Edge - Rapid repeated clicks on Search button return consistent non-duplicate results
    When user enters authorization Patient ID "1000346531"
    And user clicks authorization Search button multiple times rapidly
    Then multiple authorization records should be displayed without duplicates
