@InsuranceCompany
Feature: Practice Details - Insurance Company End-to-End Test Suite (INS-001 to INS-050)
  As an authorized Office Manager
  I want to create, validate, persist, map to physicians, and map to patients practice insurance companies
  So that insurance billing and patient coverage workflows operate accurately

  # ==================== Navigation ====================

  @Positive @High @INS-001
  Scenario: INS-001 - Open Create Practice Insurance Company page
    Given User logs in to Insurance Company portal "http://140.245.197.45:8080/ehb-QA/login" with "hospvalue01" and "testlogin001"
    When User navigates to Insurance Company under Practice Details
    Then Create Practice Insurance Company page should be displayed on step "Insurance Details"
    And All Insurance Company form sections, fields, and action buttons should be visible

  # ==================== Mandatory Validation ====================

  @Negative @Critical @INS-002
  Scenario: INS-002 - Submit with all mandatory fields blank
    Given User is on Create Practice Insurance Company page
    When User clicks Submit on Create Insurance Company page
    Then All mandatory Insurance Company validation messages should be displayed
    And Create Practice Insurance Company page should be displayed on step "Insurance Details"

  @Negative @Critical @INS-003
  Scenario: INS-003 - Validate New Company Name is mandatory
    Given User is on Create Practice Insurance Company page
    When User enters valid mandatory Insurance Company details except "companyName"
    And User clicks Submit on Create Insurance Company page
    Then Insurance Company field "companyName" should display validation error "Specify Company Name"
    And Create Practice Insurance Company page should be displayed on step "Insurance Details"

  @Negative @High @INS-004
  Scenario: INS-004 - Validate Address1 is mandatory
    Given User is on Create Practice Insurance Company page
    When User enters valid mandatory Insurance Company details except "address1"
    And User clicks Submit on Create Insurance Company page
    Then Insurance Company field "address1" should display validation error "Specify Address"
    And Create Practice Insurance Company page should be displayed on step "Insurance Details"

  @Negative @High @INS-005
  Scenario: INS-005 - Validate City is mandatory
    Given User is on Create Practice Insurance Company page
    When User enters valid mandatory Insurance Company details except "city"
    And User clicks Submit on Create Insurance Company page
    Then Insurance Company field "city" should display validation error "Specify City"
    And Create Practice Insurance Company page should be displayed on step "Insurance Details"

  @Negative @High @INS-006
  Scenario: INS-006 - Validate Governorate is mandatory
    Given User is on Create Practice Insurance Company page
    When User enters valid mandatory Insurance Company details except "governorate"
    And User clicks Submit on Create Insurance Company page
    Then Insurance Company field "governorate" should display validation error "Specify Governorate"
    And Create Practice Insurance Company page should be displayed on step "Insurance Details"

  @Negative @High @INS-007
  Scenario: INS-007 - Validate Postal Code is mandatory
    Given User is on Create Practice Insurance Company page
    When User enters valid mandatory Insurance Company details except "postalCode"
    And User clicks Submit on Create Insurance Company page
    Then Insurance Company field "postalCode" should display validation error "Postal Code is required"
    And Create Practice Insurance Company page should be displayed on step "Insurance Details"

  @Negative @High @INS-008
  Scenario: INS-008 - Validate CH_PAYOR ID1 (Availity) is mandatory
    Given User is on Create Practice Insurance Company page
    When User enters valid mandatory Insurance Company details except "availityPayorId"
    And User clicks Submit on Create Insurance Company page
    Then Insurance Company field "availityPayorId" should display validation error "CH_PAYOR ID1 cannot be empty"
    And Create Practice Insurance Company page should be displayed on step "Insurance Details"

  # ==================== Company Information ====================

  @Positive @Critical @INS-009
  Scenario: INS-009 - Create company with mandatory fields only
    Given User is on Create Practice Insurance Company page
    When User enters valid mandatory Insurance Company details
    And User clicks Submit on Create Insurance Company page
    Then Insurance Company Confirm step should display the entered details
    When User clicks Confirm and Create on Insurance Company Confirm step
    Then Insurance Company should be created successfully with Complete step actions
    And Created Insurance Company should appear in Insurance Company search

  @Positive @High @INS-010
  Scenario: INS-010 - Create company with all supported optional fields populated
    Given User is on Create Practice Insurance Company page
    When User enters complete Insurance Company details including optional and clearinghouse fields
    And User clicks Submit on Create Insurance Company page
    Then Insurance Company Confirm step should display the entered details
    When User clicks Confirm and Create on Insurance Company Confirm step
    Then Insurance Company should be created successfully with Complete step actions
    And Reopening created Insurance Company should display all saved optional details

  @Negative @High @INS-011
  Scenario: INS-011 - Attempt to create duplicate company name
    Given User is on Create Practice Insurance Company page
    When User creates a new Insurance Company for test verification
    And User reopens Create Practice Insurance Company page
    And User enters valid mandatory Insurance Company details with the same Company Name
    And User clicks Submit on Create Insurance Company page
    Then Duplicate Insurance Company creation should be prevented with error message

  @Boundary @Medium @INS-012
  Scenario: INS-012 - Enter leading and trailing spaces in company name
    Given User is on Create Practice Insurance Company page
    When User enters valid mandatory Insurance Company details with leading and trailing spaces in Company Name
    And User clicks Submit on Create Insurance Company page
    Then Leading and trailing spaces in Company Name should be handled consistently

  @Boundary @Medium @INS-013
  Scenario: INS-013 - Enter maximum supported company-name length
    Given User is on Create Practice Insurance Company page
    When User enters valid mandatory Insurance Company details with 128-character Company Name
    And User clicks Submit on Create Insurance Company page
    Then Insurance Company Confirm step should display the entered details

  @Negative @Medium @INS-014
  Scenario: INS-014 - Enter company name beyond supported length
    Given User is on Create Practice Insurance Company page
    When User enters 145 characters into Insurance Company field "companyName"
    Then Insurance Company field "companyName" should contain at most 128 characters

  # ==================== Dropdowns ====================

  @Positive @Medium @INS-015
  Scenario: INS-015 - Verify Existing Companies dropdown loads options
    Given User is on Create Practice Insurance Company page
    Then Existing Companies dropdown should load available company options

  @Positive @High @INS-016
  Scenario: INS-016 - Select an existing company
    Given User is on Create Practice Insurance Company page
    When User selects Existing Company "1199 NATIONAL BENEFIT FUND" on Create Insurance Company page
    Then Insurance Company field "companyName" should be populated with "1199 NATIONAL BENEFIT FUND"
    And Insurance Company field "address1" should not be empty

  @Negative @Medium @INS-017
  Scenario: INS-017 - Verify behavior when no existing company is selected
    Given User is on Create Practice Insurance Company page
    When User enters valid mandatory Insurance Company details
    And User clicks Submit on Create Insurance Company page
    Then Insurance Company Confirm step should display the entered details

  @Positive @Medium @INS-018
  Scenario: INS-018 - Verify Payer Type options
    Given User is on Create Practice Insurance Company page
    Then Payer Type dropdown should load configured options and retain selected value "Commercial Insurance Company"

  @Positive @Medium @INS-019
  Scenario: INS-019 - Verify Processing Mode options
    Given User is on Create Practice Insurance Company page
    Then Processing Mode dropdown should load configured options and retain selected value "Electronically"

  # ==================== Address & Contact ====================

  @Negative @Medium @INS-020
  Scenario: INS-020 - Enter invalid email address
    Given User is on Create Practice Insurance Company page
    When User enters valid mandatory Insurance Company details
    And User enters "user@" in Insurance Company field "email"
    And User clicks Submit on Create Insurance Company page
    Then Insurance Company field "email" should display validation error "Specify valid value for Email Id"
    And Create Practice Insurance Company page should be displayed on step "Insurance Details"

  @Boundary @Medium @INS-021
  Scenario: INS-021 - Enter invalid characters in phone number
    Given User is on Create Practice Insurance Company page
    When User enters valid mandatory Insurance Company details
    And User enters "ABC@#123" in Insurance Company field "contactPhone"
    And User enters "XYZ!12" in Insurance Company field "telNo1"
    And User clicks Submit on Create Insurance Company page
    Then Invalid phone characters should be stripped or rejected with format validation

  @Positive @Low @INS-022
  Scenario: INS-022 - Change country dialing code
    Given User is on Create Practice Insurance Company page
    When User changes country dialing code for "telNo1" to "+61" and enters phone "1023456789"
    Then Country dialing code for "telNo1" should display "+61" and retain entered phone digits

  @Boundary @Medium @INS-023
  Scenario: INS-023 - Enter invalid postal code
    Given User is on Create Practice Insurance Company page
    When User enters valid mandatory Insurance Company details except "postalCode"
    And User enters "ABCDE" in Insurance Company field "postalCode"
    And User clicks Submit on Create Insurance Company page
    Then Insurance Company Postal Code should reject non-numeric input
    When User enters 10 characters into Insurance Company field "postalCode"
    Then Insurance Company field "postalCode" should contain at most 5 characters

  # ==================== Clearinghouse ====================

  @Negative @Medium @INS-024
  Scenario: INS-024 - Enter invalid Contract Percentage
    Given User is on Create Practice Insurance Company page
    When User enters valid mandatory Insurance Company details
    And User enters "-5" in Insurance Company field "contractPercentage"
    And User clicks Submit on Create Insurance Company page
    Then Insurance Company field "contractPercentage" should reject invalid value "-5"
    When User enters "150" in Insurance Company field "contractPercentage"
    And User clicks Submit on Create Insurance Company page
    Then Insurance Company field "contractPercentage" should reject invalid value "150"
    When User enters "50" in Insurance Company field "contractPercentage"
    And User clicks Submit on Create Insurance Company page
    Then Insurance Company Confirm step should display the entered details

  @Boundary @High @INS-025
  Scenario: INS-025 - Verify CH_PAYOR ID fields accept supported values
    Given User is on Create Practice Insurance Company page
    When User enters valid mandatory Insurance Company details
    And User enters "FC55443" in Insurance Company field "freeClaimsPayorId"
    And User enters "MK77889" in Insurance Company field "mcKessonPayorId"
    And User clicks Submit on Create Insurance Company page
    And User clicks Confirm and Create on Insurance Company Confirm step
    Then Insurance Company should be created successfully with Complete step actions
    And Reopening created Insurance Company should display saved CH_PAYOR IDs

  # ==================== Physician Mapping ====================

  @Positive @Critical @INS-026
  Scenario: INS-026 - Add one physician while creating insurance company
    Given User is on Create Practice Insurance Company page
    When User enters valid mandatory Insurance Company details
    And User maps physician "Dr Doctor FName D DLastName" via Add Insurance to Physician modal with Group "GRP101" and Provider "PRV101"
    And User clicks Submit on Create Insurance Company page
    And User clicks Confirm and Create on Insurance Company Confirm step
    Then Insurance Company should be created successfully with Complete step actions
    And Physician mapping confirmation should have succeeded for "Dr Doctor FName D DLastName"

  @Positive @High @INS-027
  Scenario: INS-027 - Add multiple physicians while creating insurance company
    Given User is on Create Practice Insurance Company page
    When User enters valid mandatory Insurance Company details
    And User maps physician "Dr Doctor FName D DLastName" via Add Insurance to Physician modal with Group "GRP201" and Provider "PRV201"
    And User maps physician "Dr HosphyDGH" via Add Insurance to Physician modal with Group "GRP202" and Provider "PRV202"
    And User clicks Submit on Create Insurance Company page
    And User clicks Confirm and Create on Insurance Company Confirm step
    Then Insurance Company should be created successfully with Complete step actions
    And All mapped physicians should be confirmed without errors

  @Negative @High @INS-028
  Scenario: INS-028 - Submit without selecting a physician
    Given User is on Create Practice Insurance Company page
    When User enters valid mandatory Insurance Company details
    And User clicks Submit on Create Insurance Company page
    Then Insurance Company Confirm step should display the entered details
    When User clicks Confirm and Create on Insurance Company Confirm step
    Then Insurance Company should be created successfully with Complete step actions

  @Positive @Critical @INS-029
  Scenario: INS-029 - Verify physician association after creation
    Given User is on Create Practice Insurance Company page
    When User enters valid mandatory Insurance Company details
    And User maps physician "Dr Doctor FName D DLastName" via Add Insurance to Physician modal with Group "GRP301" and Provider "PRV301"
    And User clicks Submit on Create Insurance Company page
    And User clicks Confirm and Create on Insurance Company Confirm step
    Then Insurance Company should be created successfully with Complete step actions
    And Physician "Dr Doctor FName D DLastName" association record should be verifiable

  @Negative @High @INS-030
  Scenario: INS-030 - Verify unselected physician is not associated
    Given User is on Create Practice Insurance Company page
    When User enters valid mandatory Insurance Company details
    And User maps physician "Dr Doctor FName D DLastName" via Add Insurance to Physician modal with Group "GRP401" and Provider "PRV401"
    And User clicks Submit on Create Insurance Company page
    And User clicks Confirm and Create on Insurance Company Confirm step
    Then Insurance Company should be created successfully with Complete step actions
    And Unselected physician "Dr HosphyDSD" should not list the newly created Insurance Company

  # ==================== Wizard Flow ====================

  @Positive @High @INS-031
  Scenario: INS-031 - Proceed from Insurance Details to Confirm
    Given User is on Create Practice Insurance Company page
    When User enters complete Insurance Company details including optional and clearinghouse fields
    And User clicks Submit on Create Insurance Company page
    Then Insurance Company Confirm step should display the entered details

  @Positive @Critical @INS-032
  Scenario: INS-032 - Confirm and complete insurance creation
    Given User is on Create Practice Insurance Company page
    When User enters valid mandatory Insurance Company details
    And User clicks Submit on Create Insurance Company page
    Then Insurance Company Confirm step should display the entered details
    When User clicks Confirm and Create on Insurance Company Confirm step
    Then Insurance Company should be created successfully with Complete step actions
    And Created Insurance Company should exist once in Insurance Company search

  @Negative @Medium @INS-033
  Scenario: INS-033 - Return from Confirm and correct entered data
    Given User is on Create Practice Insurance Company page
    When User enters valid mandatory Insurance Company details
    And User clicks Submit on Create Insurance Company page
    Then Insurance Company Confirm step should display the entered details
    When User clicks Back to Edit on Insurance Company Confirm step
    And User updates Insurance Company field "city" to "Alexandria"
    And User clicks Submit on Create Insurance Company page
    Then Insurance Company Confirm step should display the entered details
    When User clicks Confirm and Create on Insurance Company Confirm step
    Then Insurance Company should be created successfully with Complete step actions
    And Reopening created Insurance Company should display "Alexandria" in "city"

  # ==================== Form Actions ====================

  @Positive @Medium @INS-034
  Scenario: INS-034 - Clear form values
    Given User is on Create Practice Insurance Company page
    When User enters complete Insurance Company details including optional and clearinghouse fields
    And User clicks Clear on Create Insurance Company page
    Then All mandatory Insurance Company fields should be empty
    And Remarks character counter should show "0 / 4000" on Create Insurance Company page

  @Positive @Medium @INS-035
  Scenario: INS-035 - Cancel company creation
    Given User is on Create Practice Insurance Company page
    When User enters valid mandatory Insurance Company details
    And User clicks bottom Cancel on Create Insurance Company page
    Then User should be navigated away from Create Practice Insurance Company page
    And Unsaved Insurance Company should not exist in Insurance Company search

  # ==================== Persistence ====================

  @Positive @Critical @INS-036
  Scenario: INS-036 - Verify company persists after refresh and re-login
    Given User is on Create Practice Insurance Company page
    When User creates a new Insurance Company for test verification
    And User refreshes and re-logs into Insurance Company portal
    Then Created Insurance Company should appear in Insurance Company search

  # ==================== Patient Mapping ====================

  @Positive @Critical @INS-037
  Scenario: INS-037 - Find existing patient by valid patient identifier
    Given User is on Create Practice Insurance Company page
    When User searches for Patient ID "1000350462" in Patient Search
    Then Patient search should return matching record for Patient ID "1000350462"

  @Negative @High @INS-038
  Scenario: INS-038 - Search patient using invalid identifier
    Given User is on Create Practice Insurance Company page
    When User searches for Patient ID "9999999999" in Patient Search
    Then Patient search should return no matching records

  @Positive @High @INS-039
  Scenario: INS-039 - Open patient profile in modify mode
    Given User is on Create Practice Insurance Company page
    When User searches for Patient ID "1000350462" in Patient Search
    And User opens Patient ID "1000350462" in Modify mode
    Then Modify Patient Demographics page should open with editable Primary and Secondary Insurance sections

  @Positive @Critical @INS-040
  Scenario: INS-040 - Verify newly created insurance appears in patient insurance selector
    Given User is on Create Practice Insurance Company page
    When User creates a new Insurance Company for test verification
    And User opens Patient ID "1000350462" in Modify Demographics directly
    Then Newly created Insurance Company should be selectable in patient Primary Insurance dropdown

  @Positive @Critical @INS-041
  Scenario: INS-041 - Add newly created insurance to patient
    Given User is on Create Practice Insurance Company page
    When User creates a new Insurance Company for test verification
    And User opens Patient ID "1000350462" in Modify Demographics directly
    And User assigns created Insurance Company as Primary Insurance with Group "G1001" Policy "P1001" From "01/01/2026" End "12/31/2026" and saves
    Then Patient Demographics should save cleanly with the selected Primary Insurance

  @Negative @High @INS-042
  Scenario: INS-042 - Attempt to save patient insurance without required insurance details
    Given User is on Create Practice Insurance Company page
    When User opens Patient ID "1000350462" in Modify Demographics directly
    And User clears required Primary Insurance policy details and clicks Save Demographics
    Then Required Patient Insurance validation messages should be displayed

  @Positive @Critical @INS-043
  Scenario: INS-043 - Verify patient insurance persists after reopening profile
    Given User is on Create Practice Insurance Company page
    When User creates a new Insurance Company for test verification
    And User opens Patient ID "1000350462" in Modify Demographics directly
    And User assigns created Insurance Company as Primary Insurance with Group "G2001" Policy "P2001" From "01/01/2026" End "12/31/2026" and saves
    And User reopens Patient ID "1000350462" in Modify Demographics directly
    Then Patient Primary Insurance should still display the saved policy "P2001" and Group "G2001"

  @Negative @High @INS-044
  Scenario: INS-044 - Verify insurance is not assigned to a different patient
    Given User is on Create Practice Insurance Company page
    When User creates a new Insurance Company for test verification
    And User opens Patient ID "1000350462" in Modify Demographics directly
    And User assigns created Insurance Company as Primary Insurance with Group "G3001" Policy "P3001" From "01/01/2026" End "12/31/2026" and saves
    And User opens Patient ID "1000346540" in Modify Demographics directly
    Then Different patient should not have the newly created Insurance Company assigned

  @Positive @High @INS-045
  Scenario: INS-045 - Modify existing patient insurance
    Given User is on Create Practice Insurance Company page
    When User creates a new Insurance Company for test verification
    And User opens Patient ID "1000350462" in Modify Demographics directly
    And User assigns created Insurance Company as Primary Insurance with Group "G4001" Policy "P4001" From "02/01/2026" End "12/31/2026" and saves
    Then Patient Demographics should save cleanly with the selected Primary Insurance

  @Boundary @Medium @INS-046
  Scenario: INS-046 - Add a second insurance to a patient
    Given User is on Create Practice Insurance Company page
    When User creates a new Insurance Company for test verification
    And User creates a second Insurance Company for test verification
    And User opens Patient ID "1000350462" in Modify Demographics directly
    And User assigns primary and secondary created Insurance Companies and saves
    Then Patient Demographics should retain both Primary and Secondary Insurance selections

  @Negative @Medium @INS-047
  Scenario: INS-047 - Verify duplicate insurance handling on same patient
    Given User is on Create Practice Insurance Company page
    When User creates a new Insurance Company for test verification
    And User opens Patient ID "1000350462" in Modify Demographics directly
    And User attempts to assign the same created Insurance Company to both Primary and Secondary Insurance and saves
    Then Duplicate insurance assignment on the same patient should be handled according to application rules

  # ==================== End-to-End ====================

  @Positive @Critical @INS-048
  Scenario: INS-048 - Create insurance, map physician, map patient and verify both
    Given User is on Create Practice Insurance Company page
    When User enters valid mandatory Insurance Company details
    And User maps physician "Dr Doctor FName D DLastName" via Add Insurance to Physician modal with Group "GRP480" and Provider "PRV480"
    And User clicks Submit on Create Insurance Company page
    And User clicks Confirm and Create on Insurance Company Confirm step
    Then Insurance Company should be created successfully with Complete step actions
    And Physician mapping confirmation should have succeeded for "Dr Doctor FName D DLastName"
    When User opens Patient ID "1000350462" in Modify Demographics directly
    And User assigns created Insurance Company as Primary Insurance with Group "G4800" Policy "P4800" From "01/01/2026" End "12/31/2026" and saves
    And User reopens Patient ID "1000350462" in Modify Demographics directly
    Then Patient Primary Insurance should still display the saved policy "P4800" and Group "G4800"

  @Negative @High @INS-049
  Scenario: INS-049 - Verify patient mapping is not available when company creation fails
    Given User is on Create Practice Insurance Company page
    When User enters valid mandatory Insurance Company details except "availityPayorId"
    And User clicks Submit on Create Insurance Company page
    Then Insurance Company field "availityPayorId" should display validation error "CH_PAYOR ID1 cannot be empty"
    When User opens Patient ID "1000350462" in Modify Demographics directly
    Then Failed uncreated Insurance Company should not appear in patient Primary Insurance dropdown

  # ==================== Security / Authorization ====================

  @Negative @High @INS-050
  Scenario: INS-050 - Verify unauthorized or unauthenticated user cannot create or modify insurance
    Given User opens a fresh unauthenticated browser for Insurance Company
    When User navigates directly to Create Practice Insurance Company URL without authentication
    Then Unauthenticated user should be redirected to login page without showing Insurance Company form
    When User navigates directly to Patient Modify Demographics URL for "1000350462" without authentication
    Then Unauthenticated user should be redirected to login page without showing Insurance Company form
