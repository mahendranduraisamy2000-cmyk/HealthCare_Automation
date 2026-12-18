@SearchPractice @ModifyPracticeProfile
Feature: Search and Modify Practice Profile
  As an application user
  I want to search, select, and modify an existing practice profile
  So that I can view and update the correct practice information

  Background:
    Given user launches the application
    And user logs in with valid credentials
    And user navigates to Search Modify Practice
    And Modify Practice search page is displayed

  # MP001 - Exact Practice Name

  @MP001 @Smoke @High
  Scenario Outline: Search practice using exact Practice Name
    When user enters Practice Name "<practiceName>"
    And user clicks Search Practices
    Then matching practice "<practiceName>" should be displayed
    And result should display Classification "<classification>"
    And result should display Location "<city>"
    And result should display ZIP "<zipCode>"
    And result should display Organization Type "<organizationType>"
    And Edit action should be available

    Examples:
      | practiceName       | classification       | city | zipCode | organizationType |
      | NEW VALUE HOSPITAL | Hospital - Inpatient | Jass | 43434   | Solo Practice    |

  # MP002 - Partial Practice Name

  @MP002 @Medium
  Scenario Outline: Search practice using partial Practice Name
    When user enters Practice Name "<partialName>"
    And user clicks Search Practices
    Then matching practices containing "<partialName>" should be displayed

    Examples:
      | partialName           |
      | Miot Elite Pvt Ltd    |
      | Miot SunShine Pvt ltd |

  # MP003 - Classification Filter

  @MP003 @Smoke @High
  Scenario Outline: Search practice using Classification
    When user selects Classification "<classification>"
    And user clicks Search Practices
    Then all displayed practices should have Classification "<classification>"

    Examples:
      | classification |
      | office         |
      | pharmacy       |

  # MP004 - Organization Type Filter

  @MP004 @Smoke @High
  Scenario Outline: Search practice using Organization Type
    When user selects Organization Type "<organizationType>"
    And user clicks Search Practices
    Then all displayed practices should have Organization Type "<organizationType>"

    Examples:
      | organizationType |
      | Solo practice    |

  # MP005 - City Filter

  @MP005 @Medium
  Scenario Outline: Search practice using City
    When user enters City "<city>"
    And user clicks Search Practices
    Then all displayed practices should belong to City "<city>"

    Examples:
      | city  |
      | Dubai |

  # MP006 - Governorate Filter

  @MP006 @Medium
  Scenario Outline: Search practice using Governorate
    When user selects Governorate "<governorate>"
    And user clicks Search Practices
    Then all displayed practices should belong to Governorate "<governorate>"

    Examples:
      | governorate |
      | Aswan       |

  # MP007 - Postal Code Filter

  @MP007 @Medium
  Scenario Outline: Search practice using Postal Code
    When user enters Postal Code "<postalCode>"
    And user clicks Search Practices
    Then matching practices with Postal Code "<postalCode>" should be displayed

    Examples:
      | postalCode |
      | 55887      |

  # MP008 - Multiple Search Criteria

  @MP008 @Smoke @High
  Scenario Outline: Search practice using multiple criteria
    When user enters Practice Name "<practiceName>"
    And user selects Classification "<classification>"
    And user selects Organization Type "<organizationType>"
    And user enters Postal Code "<postalCode>"
    And user clicks Search Practices
    Then only practices matching all entered criteria should be displayed

    Examples:
      | practiceName       | classification       | organizationType | postalCode |
      | NEW VALUE HOSPITAL | Hospital - Inpatient | Solo Practice    | 43434      |

  # MP009 - Empty Search

  @MP009 @Negative @Medium
  Scenario: Search practice without entering criteria
    When user clicks Search Practices without entering criteria
    Then application should follow configured empty search behavior
    And no application error should occur

  # MP010 - Non-existing Practice

  @MP010 @Negative @Medium
  Scenario: Search with non-existing Practice Name
    When user enters Practice Name "Avail"
    And user clicks Search Practices
    Then no matching practice records should be displayed
    And No Records Found message should appear

  # MP011 - Invalid Postal Code

  @MP011 @Negative @Medium
  Scenario Outline: Search using invalid Postal Code
    When user enters Postal Code "<postalCode>"
    And user clicks Search Practices
    Then invalid Postal Code should be rejected or handled correctly

    Examples:
      | postalCode |
      | ABCDE      |

  # MP012 - Reset Search

  @MP012 @Medium
  Scenario: Verify Reset search filters
    When user enters Practice Name "New value Hospital"
    And user selects Classification " Hospital - Inpatient"
    And user selects Organization Type "Solo practice"
    And user enters City "Dubai"
    And user selects Governorate "Aswan"
    And user enters Postal Code "55887"
    And user clicks Reset
    Then Practice Name should be empty
    And City should be empty
    And Postal Code should be empty
    And Classification should return to default
    And Organization Type should return to default
    And Governorate should return to default

  # MP013 - Result Count and Pagination

  @MP013 @Medium
  Scenario: Verify search result count and pagination
    When user enters Practice Name "Miot SunShine Pvt ltd"
    And user clicks Search Practices
    Then total search result count should be displayed
    And result records should be displayed correctly
    When user navigates to the next page
    Then next page records should be displayed
    When user navigates to the previous page
    Then previous page records should be displayed
    And duplicate or missing records should not occur

  # MP014 - Open Practice for Modification

  @MP014 @Smoke @High
  Scenario Outline: Open selected practice for modification
    When user enters Practice Name "<practiceName>"
    And user clicks Search Practices
    And user clicks Edit for practice "<practiceName>"
    Then Modify Profile page should be displayed
    And selected practice "<practiceName>" should be opened

    Examples:
      | practiceName          |
      | Miot Elite Pvt Ltd    |
    

  # MP015 - Company Profile

  @MP015 @Smoke @High
  Scenario: Verify Company Profile fields
    Given user searches for Practice Name "NEW VALUE HOSPITAL"
    And user clicks Edit for the selected practice
    And Modify Profile page is displayed
    When user opens Company Profile tab
    Then Practice Legal Name should be displayed
    And Network Type should be displayed
    And Classification should be displayed
    And saved practice identification details should be loaded

  # MP016 - Mandatory Practice Legal Name

  @MP016 @Negative @High
  Scenario: Validate mandatory Practice Legal Name
    Given user searches for Practice Name "NEW VALUE HOSPITAL"
    And user clicks Edit for the selected practice
    And Modify Profile page is displayed
    When user opens Company Profile tab
    And user clears Practice Legal Name
    And user clicks Next Step
    Then Practice Legal Name mandatory validation should appear
    And user should not proceed to the next step

  # MP017 - Mandatory Classification

  @MP017 @Negative @High
  Scenario: Validate mandatory Classification
    Given user searches for Practice Name "NEW VALUE HOSPITAL"
    And user clicks Edit for the selected practice
    And Modify Profile page is displayed
    When user opens Company Profile tab
    And user clears Classification if clearing is supported
    And user clicks Next Step
    Then Classification mandatory validation should appear

  # MP018 - Address Details

  @MP018 @High
  Scenario: Verify Headquarters and Billing Address
    Given user searches for Practice Name "NEW VALUE HOSPITAL"
    And user clicks Edit for the selected practice
    And Modify Profile page is displayed
    When user opens Company Profile tab
    Then Headquarters Address details should be displayed
    And Billing Address details should be displayed
    And address values should be associated with correct fields

  # MP019 - Copy Address

  @MP019 @Medium
  Scenario: Copy Headquarters Address to Billing Address
    Given user searches for Practice Name "NEW VALUE HOSPITAL"
    And user clicks Edit for the selected practice
    And Modify Profile page is displayed
    When user enters Headquarters Address details
      | address | 100 Main Street |
      | city    | Dallas          |
      | country | USA             |
      | zipCode | 75001           |
    And user clicks Copy Address to Billing
    Then Billing Address should contain the copied address values
    And Billing City should be "Dallas"
    And Billing Postal Code should be "75001"

  # MP020 - Phone Validation

  @MP020 @Negative @High
  Scenario Outline: Validate phone number format
    Given user searches for Practice Name "NEW VALUE HOSPITAL"
    And user clicks Edit for the selected practice
    And Modify Profile page is displayed
    When user opens Company Profile tab
    And user enters Phone Number "<phone>"
    And user clicks Next Step
    Then phone number should be validated according to configured rules

    Examples:
      | phone              |
      | ABCDEFG            |
      | 123                |
      | 1234567890         |
      | 123456789012345678 |

  # MP021 - Email Validation

  @MP021 @Negative @Medium
  Scenario Outline: Validate email address format
    Given user searches for Practice Name "NEW VALUE HOSPITAL"
    And user clicks Edit for the selected practice
    And Modify Profile page is displayed
    When user opens Company Profile tab
    And user enters Email Address "<email>"
    And user clicks Next Step
    Then invalid email validation should be displayed

    Examples:
      | email            |
      | user@            |
      | user.example.com |
      | user@domain      |
      | @domain.com      |

  # MP022 - Negative Discount

  @MP022 @Negative @High
  Scenario: Validate negative Medicine Discount
    Given user searches for Practice Name "NEW VALUE HOSPITAL"
    And user clicks Edit for the selected practice
    And Modify Profile page is displayed
    When user opens Company Profile tab
    And user enters Local Medicine Discount "-5"
    And user clicks Next Step
    Then negative discount value should be rejected

  # MP023 - Maximum Discount

  @MP023 @Boundary @High
  Scenario Outline: Validate Medicine Discount maximum limit
    Given user searches for Practice Name "NEW VALUE HOSPITAL"
    And user clicks Edit for the selected practice
    And Modify Profile page is displayed
    When user opens Company Profile tab
    And user enters Local Medicine Discount "<discount>"
    And user clicks Next Step
    Then discount should be validated according to configured maximum

    Examples:
      | discount |
      | 100      |
      | 101      |

  # MP024 - Management Profile Mandatory Fields

  @MP024 @Negative @High
  Scenario Outline: Validate Management Profile mandatory fields
    Given user searches for Practice Name "NEW VALUE HOSPITAL"
    And user clicks Edit for the selected practice
    And Modify Profile page is displayed
    When user opens Management Profile
    And user clears mandatory field "<field>"
    And user clicks Next Step
    Then mandatory validation should appear for "<field>"

    Examples:
      | field       |
      | Prefix      |
      | First Name  |
      | Last Name   |
      | Mobile No   |
      | National ID |

  # MP025 - Update Practice Profile

  @MP025 @Smoke @High
  Scenario: Update Practice Profile with valid changes
    Given user searches for Practice Name "NEW VALUE HOSPITAL"
    And user clicks Edit for the selected practice
    And Modify Profile page is displayed
    When user opens Company Profile tab
    And user updates Footer Message to "Updated through automation testing"
    And user clicks Update Profile
    Then Practice Profile should be updated successfully
    And success confirmation message should be displayed

  # MP026 - Verify Updated Data Persistence

  @MP026 @Regression @High
  Scenario: Verify updated practice values persist
    Given user searches for Practice Name "NEW VALUE HOSPITAL"
    And user clicks Edit for the selected practice
    And Modify Profile page is displayed
    When user opens Company Profile tab
    And user updates Footer Message to "Automation Persistence Check"
    And user clicks Update Profile
    Then success confirmation message should be displayed
    When user navigates back to Practice search
    And user searches for Practice Name "NEW VALUE HOSPITAL"
    And user opens the selected practice
    And user opens Company Profile tab
    Then Footer Message should display "Automation Persistence Check"
