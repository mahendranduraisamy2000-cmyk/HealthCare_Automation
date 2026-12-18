@OfficeLocation @Owner_Mahendran
Feature: Office Location Management
  As an authorized staff user
  I want to create, search, view and modify office locations
  So that office location records are maintained correctly

  Background:
    Given User launches the application login page
    When User enters valid staff credentials "${staff.username}" and "${staff.password}"
    And User clicks Authorized Login
    Then User should navigate to staff dashboard "${staff.displayName}"

  @Smoke @Sanity @Regression @ATC001
  Scenario: Validate mandatory fields
    When User navigates to Practice Details
    And User opens Office Location
    And User opens Create Location page
    And User leaves all mandatory fields empty
    And User clicks Continue
    Then Mandatory field validation messages should be displayed
    And User should remain on Create Location page

  @Sanity @Regression @ATC002
  Scenario Outline: Validate invalid email address
    When User opens Create Location page
    And User enters the following location details:
      | facilityName | <facilityName> |
      | firstName    | <firstName>    |
      | lastName     | <lastName>     |
      | address1     | <address1>     |
      | city         | <city>         |
      | email        | <email>        |
    And User clicks Continue
    Then Email validation message should be displayed

    Examples:
      | facilityName | firstName | lastName | address1       | city  | email         |
      | Auto Clinic  | John      | Smith    | 10 Main Street | Cairo | invalid-email |

  @Smoke @Sanity @Regression @ATC003
  Scenario Outline: Create a new Office Location
    When User opens Create Location page
    And User enters the following mandatory location details:
      | facilityName | <facilityName> |
      | firstName    | <firstName>    |
      | lastName     | <lastName>     |
      | address1     | <address1>     |
      | city         | <city>         |
      | email        | <email>        |
    And User clicks Continue
    Then Confirmation page should display the entered location details
    When User clicks Create Location
    Then Location should be created successfully
    And Location ID should be displayed

    Examples:
      | facilityName      | firstName | lastName | address1       | city  | email                  |
      | ${random.facilityName} | ${random.firstName} | ${random.lastName} | ${random.address1} | Cairo | ${random.email} |

  @Sanity @Regression @ATC004
  Scenario: Verify Back to Edit retains entered details
    When User opens Create Location page
    And User enters valid mandatory location details
    And User clicks Continue
    And User clicks Back to Edit
    Then Previously entered location details should be retained

  @Smoke @Sanity @Regression @ATC005
  Scenario Outline: Search for an existing Office Location
    When User navigates to Practice Details
    And User opens Office Location search
    And User searches using Facility Name "<facilityName>"
    And User clicks Search Again
    Then Matching location records for "<facilityName>" should be displayed

    Examples:
      | facilityName      |
      | ${location.existingFacility} |

  @Smoke @Sanity @Regression @ATC006
  Scenario Outline: Modify an existing Office Location
    When User creates a new Office Location
    And User searches for Facility Name "<facilityName>"
    And User opens the matching location for modification
    And User updates the City to "<updatedCity>"
    And User saves the location changes
    Then The updated City "<updatedCity>" should be displayed for the location

    Examples:
      | facilityName      | updatedCity |
      | ${created.facilityName} | Giza        |

  @Sanity @Regression @ATC007
  Scenario Outline: Search using multiple criteria
    When User opens Office Location search
    And User enters Facility Name "<facilityName>"
    And User enters City "<city>"
    And User selects Governorate "<governorate>"
    And User clicks Search Again
    Then Search results should match the entered criteria

    Examples:
      | facilityName      | city  | governorate |
      | ${location.existingFacility} | Cairo | Cairo       |

  @Regression @ATC008
  Scenario Outline: Search when no matching location exists
    When User opens Office Location search
    And User searches using Facility Name "<facilityName>"
    And User clicks Search Again
    Then No matching location records should be displayed

    Examples:
      | facilityName                   |
      | Location_Does_Not_Exist_987654 |

  @Sanity @Regression @ATC009
  Scenario Outline: View an existing location
    When User searches for Facility Name "<facilityName>"
    And User clicks View for the matching location
    Then Location ID, Facility Name, Status and address should be displayed correctly

    Examples:
      | facilityName      |
      | ${location.existingFacility} |

  @Sanity @Regression @ATC010
  Scenario Outline: Verify saved location details across tabs
    When User searches for Facility Name "<facilityName>"
    And User opens the location using View
    Then Location Details tab should display the saved location information
    And Contact Person tab should display the saved contact information
    And Facility Licenses tab should display the saved license information
    And Discounts tab should display the saved discount information

    Examples:
      | facilityName      |
      | ${location.existingFacility} |

  @Regression @ATC011
  Scenario Outline: Allow duplicate facility creation as per application functionality
    When User opens Create Location page
    And User enters the following mandatory location details:
      | facilityName | <facilityName> |
      | firstName    | <firstName>    |
      | lastName     | <lastName>     |
      | address1     | <address1>     |
      | city         | <city>         |
      | email        | <email>        |
    And User clicks Continue
    And User clicks Create Location
    Then Location should be created successfully

    Examples:
      | facilityName      | firstName | lastName | address1       | city  | email                |
      | ${location.existingFacility} | ${random.firstName} | ${random.lastName} | ${random.address1} | Cairo | ${random.email} |

  @Regression @ATC012
  Scenario Outline: Validate invalid phone number
    When User opens Create Location page
    And User enters Day Phone "<phone>"
    And User completes all other mandatory fields with valid data
    And User clicks Continue
    Then Phone number validation should be displayed

    Examples:
      | phone    |
      | 123      |
      | ABC12345 |

  @Regression @ATC013
  Scenario: Treat spaces-only mandatory fields as empty
    When User opens Create Location page
    And User enters spaces only in mandatory text fields
    And User completes remaining mandatory fields with valid data
    And User clicks Continue
    Then Spaces-only values should fail mandatory validation

  @Sanity @Regression @ATC014
  Scenario Outline: Reject discount values outside the permitted range
    When User opens Create Location page
    And User enters discount "<discount>" in the "<discountField>" field
    And User completes all mandatory fields with valid data
    And User clicks Continue
    Then Discount validation should be displayed

    Examples:
      | discountField     | discount |
      | Local Medicine    | -1       |
      | Imported Medicine | 101      |

  @Sanity @Regression @ATC015
  Scenario: Reject expiry date earlier than issue date
    When User opens Create Location page
    And User enters valid mandatory location details
    And User enters license Issue Date "2026-12-31"
    And User enters license Expiry Date "2026-01-01"
    And User clicks Continue
    Then License date range validation should be displayed

  @Regression @ATC016
  Scenario Outline: Prevent duplicate submission when Create Location is clicked twice
    When User opens Create Location page
    And User enters valid mandatory location details with Facility Name "<facilityName>"
    And User clicks Continue
    And User double-clicks Create Location
    Then Only one location record should exist with Facility Name "<facilityName>"

    Examples:
      | facilityName            |
      | ${random.facilityName} |

  @Regression @ATC017
  Scenario Outline: Create location with optional fields left blank
    When User opens Create Location page
    And User enters all mandatory location details:
      | facilityName | <facilityName> |
      | firstName    | <firstName>    |
      | lastName     | <lastName>     |
      | address1     | <address1>     |
      | city         | <city>         |
      | email        | <email>        |
    And User leaves optional fields blank
    And User clicks Continue
    And User clicks Create Location
    Then Location should be created successfully

    Examples:
      | facilityName         | firstName | lastName | address1       | city  | email                  |
      | ${random.facilityName} | ${random.firstName} | ${random.lastName} | ${random.address1} | Cairo | ${random.email} |

  
  @Regression @ATC018
  Scenario Outline: Each mandatory field is validated individually
    When User opens Create Location page
    And User enters valid data in all mandatory fields except "<field>"
    And User clicks Continue
    Then Field validation should be displayed for "<field>"
    And User should remain on Create Location page

    Examples:
      | field        |
      | facilityName |
      | firstName    |
      | lastName     |
      | address1     |
      | city         |
      | dayPhone     |
      | governorate  |

  @Regression @ATC019
  Scenario Outline: Email address format validation
    When User opens Create Location page
    And User completes all mandatory fields with valid data
    And User enters Email "<email>"
    And User clicks Continue
    Then Field validation should be displayed for "email"

    Examples:
      | email               |
      | john@               |
      | @example.com        |
      | john example.com    |
      | john@@example.com   |
      | john@example        |

  @Regression @ATC020
  Scenario Outline: Text fields do not accept more than the allowed length
    When User opens Create Location page
    And User enters <length> characters in "<field>"
    Then "<field>" should contain at most <maxLength> characters

    Examples:
      | field        | length | maxLength |
      | facilityName | 40     | 32        |
      | address1     | 70     | 64        |
      | city         | 20     | 16        |
      | postalCode   | 8      | 5         |

  @Regression @ATC021
  Scenario Outline: Postal Code accepts only digits
    When User opens Create Location page
    And User completes all mandatory fields with valid data
    And User enters Postal Code "<postalCode>"
    And User clicks Continue
    Then Postal Code should be rejected

    Examples:
      | postalCode |
      | ABCDE      |
      | 12@#5      |

  @Regression @ATC022
  Scenario Outline: Discount fields reject non-numeric values
    When User opens Create Location page
    And User enters discount "<discount>" in the "<discountField>" field
    And User completes all mandatory fields with valid data
    And User clicks Continue
    Then Non-numeric discount should be rejected

    Examples:
      | discountField     | discount |
      | Local Medicine    | abc      |
      | Imported Medicine | 10%      |

  @Regression @ATC023
  Scenario Outline: Discount boundary values 0 and 100 are accepted
    When User opens Create Location page
    And User enters discount "<discount>" in the "<discountField>" field
    And User completes all mandatory fields with valid data
    And User clicks Continue
    Then No validation error should be displayed for "<discountKey>"

    Examples:
      | discountField     | discountKey              | discount |
      | Local Medicine    | localMedicineDiscount    | 0        |
      | Imported Medicine | importedMedicineDiscount | 100      |

  @Sanity @Regression @ATC024
  Scenario: Clear button resets the entered location details
    When User opens Create Location page
    And User completes all mandatory fields with valid data
    And User clicks Clear
    Then All mandatory text fields should be empty

  @Regression @ATC025
  Scenario: Company Name is read-only on Create Location page
    When User opens Create Location page
    Then "companyName" field should be read-only

  @Regression @ATC026
  Scenario: Back to Search navigates to the Office Location search page
    When User opens Create Location page
    And User clicks Back to Search
    Then Office Location search page should be displayed

  @Regression @ATC027
  Scenario Outline: Script / HTML input in Facility Name is not executed
    When User opens Create Location page
    And User completes all mandatory fields with valid data
    And User enters Facility Name value "<value>"
    And User clicks Continue
    Then No browser alert should be triggered
    And Facility Name input should be either rejected or shown as plain text "<value>"

    Examples:
      | value                         |
      | <script>alert(1)</script>     |
      | <img src=x onerror=alert(1)>  |

 

  @Sanity @Regression @ATC028
  Scenario: Verify Create Another opens a blank form without previous location details
    When User creates a new Office Location
    And User clicks Create Another
    Then Create Location form should be empty without previous location details

  @Sanity @Regression @ATC029
  Scenario: Verify Governorate displays name instead of numeric code on Create and View pages
    When User opens Create Location page
    And User selects Create Governorate "Cairo"
    Then Create Governorate field should display Governorate name instead of numeric code
    When User searches for Facility Name "${location.existingFacility}"
    And User clicks View for the matching location
    Then View Location Details should display Governorate name instead of numeric code

  @Sanity @Regression @ATC030
  Scenario Outline: Verify Discount input box restricts typing values greater than 100
    When User opens Create Location page
    And User enters discount "<discount>" in the "<discountField>" field
    Then "<discountKey>" input box should not allow entering values greater than 100

    Examples:
      | discountField     | discountKey              | discount |
      | Local Medicine    | localMedicineDiscount    | 150      |
      | Imported Medicine | importedMedicineDiscount | 800000   |

  @Sanity @Regression @ATC031
  Scenario: Verify Governorate filter on Office Location search page filters results correctly
    When User opens Office Location search
    And User selects Governorate "Cairo"
    And User clicks Search Again
    Then Filtered location records for Governorate "Cairo" should be displayed
