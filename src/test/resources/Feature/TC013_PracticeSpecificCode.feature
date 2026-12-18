@PracticeSpecificCode
Feature: Practice Specific Code End-to-End Automation Suite (PSC-CR-001 to PSC-CR-055)

  Background:
    Given Staff user logs into Practice Specific Code module with configured credentials

  # ==================== Code Type Dropdown Selection (PSC-CR-001 to PSC-CR-011) ====================

  @PSC-CR-001 @Positive @Critical @DropdownSelection
  Scenario: PSC-CR-001 Verify SCIENTIFIC is available and selectable in Code Type dropdown
    When User opens Practice Specific Code create page
    And User selects exact Practice Specific Code type "SCIENTIFIC" in Code Type dropdown
    Then Selected Practice Specific Code type should exactly match "SCIENTIFIC"

  @PSC-CR-002 @Positive @Critical @DropdownSelection
  Scenario: PSC-CR-002 Verify CANTEEN is available and selectable in Code Type dropdown
    When User opens Practice Specific Code create page
    And User selects exact Practice Specific Code type "CANTEEN" in Code Type dropdown
    Then Selected Practice Specific Code type should exactly match "CANTEEN"

  @PSC-CR-003 @Positive @Critical @DropdownSelection
  Scenario: PSC-CR-003 Verify ROOMS is available and selectable in Code Type dropdown
    When User opens Practice Specific Code create page
    And User selects exact Practice Specific Code type "ROOMS" in Code Type dropdown
    Then Selected Practice Specific Code type should exactly match "ROOMS"

  @PSC-CR-004 @Positive @Critical @DropdownSelection
  Scenario: PSC-CR-004 Verify LINEN is available and selectable in Code Type dropdown
    When User opens Practice Specific Code create page
    And User selects exact Practice Specific Code type "LINEN" in Code Type dropdown
    Then Selected Practice Specific Code type should exactly match "LINEN"

  @PSC-CR-005 @Positive @Critical @DropdownSelection
  Scenario: PSC-CR-005 Verify LAB is available and selectable in Code Type dropdown
    When User opens Practice Specific Code create page
    And User selects exact Practice Specific Code type "LAB" in Code Type dropdown
    Then Selected Practice Specific Code type should exactly match "LAB"

  @PSC-CR-006 @Positive @Critical @DropdownSelection
  Scenario: PSC-CR-006 Verify IMG is available and selectable in Code Type dropdown
    When User opens Practice Specific Code create page
    And User selects exact Practice Specific Code type "IMG" in Code Type dropdown
    Then Selected Practice Specific Code type should exactly match "IMG"

  @PSC-CR-007 @Positive @Critical @DropdownSelection
  Scenario: PSC-CR-007 Verify CPT is available and selectable in Code Type dropdown
    When User opens Practice Specific Code create page
    And User selects exact Practice Specific Code type "CPT" in Code Type dropdown
    Then Selected Practice Specific Code type should exactly match "CPT"

  @PSC-CR-008 @Positive @Critical @DropdownSelection
  Scenario: PSC-CR-008 Verify HCPCS is available and selectable in Code Type dropdown
    When User opens Practice Specific Code create page
    And User selects exact Practice Specific Code type "HCPCS" in Code Type dropdown
    Then Selected Practice Specific Code type should exactly match "HCPCS"

  @PSC-CR-009 @Positive @Critical @DropdownSelection
  Scenario: PSC-CR-009 Verify DRUG is available and selectable in Code Type dropdown
    When User opens Practice Specific Code create page
    And User selects exact Practice Specific Code type "DRUG" in Code Type dropdown
    Then Selected Practice Specific Code type should exactly match "DRUG"

  @PSC-CR-010 @Positive @Critical @DropdownSelection
  Scenario: PSC-CR-010 Verify SERVICE is available and selectable in Code Type dropdown
    When User opens Practice Specific Code create page
    And User selects exact Practice Specific Code type "SERVICE" in Code Type dropdown
    Then Selected Practice Specific Code type should exactly match "SERVICE"

  @PSC-CR-011 @Positive @Critical @DropdownSelection
  Scenario: PSC-CR-011 Verify DRG is available and selectable in Code Type dropdown
    When User opens Practice Specific Code create page
    And User selects exact Practice Specific Code type "DRG" in Code Type dropdown
    Then Selected Practice Specific Code type should exactly match "DRG"

  # ==================== Code Creation per Code Type (PSC-CR-012 to PSC-CR-022) ====================

  @PSC-CR-012 @Positive @Critical @CodeCreation
  Scenario: PSC-CR-012 Create a valid Practice Specific Code for SCIENTIFIC
    When User opens Practice Specific Code create page
    And User creates a valid Practice Specific Code for type "SCIENTIFIC" with price "200" percentage "33" adjusted "650" feeSchedule "Yes"
    Then Practice Specific Code should be saved successfully and retrievable via search for type "SCIENTIFIC"

  @PSC-CR-013 @Positive @Critical @CodeCreation
  Scenario: PSC-CR-013 Create a valid Practice Specific Code for CANTEEN
    When User opens Practice Specific Code create page
    And User creates a valid Practice Specific Code for type "CANTEEN" with price "200" percentage "33" adjusted "650" feeSchedule "Yes"
    Then Practice Specific Code should be saved successfully and retrievable via search for type "CANTEEN"

  @PSC-CR-014 @Positive @Critical @CodeCreation
  Scenario: PSC-CR-014 Create a valid Practice Specific Code for ROOMS
    When User opens Practice Specific Code create page
    And User creates a valid Practice Specific Code for type "ROOMS" with price "200" percentage "33" adjusted "650" feeSchedule "Yes"
    Then Practice Specific Code should be saved successfully and retrievable via search for type "ROOMS"

  @PSC-CR-015 @Positive @Critical @CodeCreation
  Scenario: PSC-CR-015 Create a valid Practice Specific Code for LINEN
    When User opens Practice Specific Code create page
    And User creates a valid Practice Specific Code for type "LINEN" with price "200" percentage "33" adjusted "650" feeSchedule "Yes"
    Then Practice Specific Code should be saved successfully and retrievable via search for type "LINEN"

  @PSC-CR-016 @Positive @Critical @CodeCreation
  Scenario: PSC-CR-016 Create a valid Practice Specific Code for LAB
    When User opens Practice Specific Code create page
    And User creates a valid Practice Specific Code for type "LAB" with price "200" percentage "33" adjusted "650" feeSchedule "Yes"
    Then Practice Specific Code should be saved successfully and retrievable via search for type "LAB"

  @PSC-CR-017 @Positive @Critical @CodeCreation
  Scenario: PSC-CR-017 Create a valid Practice Specific Code for IMG
    When User opens Practice Specific Code create page
    And User creates a valid Practice Specific Code for type "IMG" with price "200" percentage "33" adjusted "650" feeSchedule "Yes"
    Then Practice Specific Code should be saved successfully and retrievable via search for type "IMG"

  @PSC-CR-018 @Positive @Critical @CodeCreation
  Scenario: PSC-CR-018 Create a valid Practice Specific Code for CPT
    When User opens Practice Specific Code create page
    And User creates a valid Practice Specific Code for type "CPT" with price "200" percentage "33" adjusted "650" feeSchedule "Yes"
    Then Practice Specific Code should be saved successfully and retrievable via search for type "CPT"

  @PSC-CR-019 @Positive @Critical @CodeCreation
  Scenario: PSC-CR-019 Create a valid Practice Specific Code for HCPCS
    When User opens Practice Specific Code create page
    And User creates a valid Practice Specific Code for type "HCPCS" with price "200" percentage "33" adjusted "650" feeSchedule "Yes"
    Then Practice Specific Code should be saved successfully and retrievable via search for type "HCPCS"

  @PSC-CR-020 @Positive @Critical @CodeCreation
  Scenario: PSC-CR-020 Create a valid Practice Specific Code for DRUG
    When User opens Practice Specific Code create page
    And User creates a valid Practice Specific Code for type "DRUG" with price "200" percentage "33" adjusted "650" feeSchedule "Yes"
    Then Practice Specific Code should be saved successfully and retrievable via search for type "DRUG"

  @PSC-CR-021 @Positive @Critical @CodeCreation
  Scenario: PSC-CR-021 Create a valid Practice Specific Code for SERVICE
    When User opens Practice Specific Code create page
    And User creates a valid Practice Specific Code for type "SERVICE" with price "200" percentage "33" adjusted "650" feeSchedule "Yes"
    Then Practice Specific Code should be saved successfully and retrievable via search for type "SERVICE"

  @PSC-CR-022 @Positive @Critical @CodeCreation
  Scenario: PSC-CR-022 Create a valid Practice Specific Code for DRG
    When User opens Practice Specific Code create page
    And User creates a valid Practice Specific Code for type "DRG" with price "200" percentage "33" adjusted "650" feeSchedule "Yes"
    Then Practice Specific Code should be saved successfully and retrievable via search for type "DRG"

  # ==================== Mandatory New Practice Specific Code Validation (PSC-CR-023 to PSC-CR-033) ====================

  @PSC-CR-023 @Negative @Critical @MandatoryValidation
  Scenario: PSC-CR-023 Verify mandatory New Practice Specific Code validation for SCIENTIFIC
    When User opens Practice Specific Code create page
    And User submits Practice Specific Code for type "SCIENTIFIC" with blank New Practice Specific Code
    Then Practice Specific Code submission should be blocked with mandatory code validation

  @PSC-CR-024 @Negative @Critical @MandatoryValidation
  Scenario: PSC-CR-024 Verify mandatory New Practice Specific Code validation for CANTEEN
    When User opens Practice Specific Code create page
    And User submits Practice Specific Code for type "CANTEEN" with blank New Practice Specific Code
    Then Practice Specific Code submission should be blocked with mandatory code validation

  @PSC-CR-025 @Negative @Critical @MandatoryValidation
  Scenario: PSC-CR-025 Verify mandatory New Practice Specific Code validation for ROOMS
    When User opens Practice Specific Code create page
    And User submits Practice Specific Code for type "ROOMS" with blank New Practice Specific Code
    Then Practice Specific Code submission should be blocked with mandatory code validation

  @PSC-CR-026 @Negative @Critical @MandatoryValidation
  Scenario: PSC-CR-026 Verify mandatory New Practice Specific Code validation for LINEN
    When User opens Practice Specific Code create page
    And User submits Practice Specific Code for type "LINEN" with blank New Practice Specific Code
    Then Practice Specific Code submission should be blocked with mandatory code validation

  @PSC-CR-027 @Negative @Critical @MandatoryValidation
  Scenario: PSC-CR-027 Verify mandatory New Practice Specific Code validation for LAB
    When User opens Practice Specific Code create page
    And User submits Practice Specific Code for type "LAB" with blank New Practice Specific Code
    Then Practice Specific Code submission should be blocked with mandatory code validation

  @PSC-CR-028 @Negative @Critical @MandatoryValidation
  Scenario: PSC-CR-028 Verify mandatory New Practice Specific Code validation for IMG
    When User opens Practice Specific Code create page
    And User submits Practice Specific Code for type "IMG" with blank New Practice Specific Code
    Then Practice Specific Code submission should be blocked with mandatory code validation

  @PSC-CR-029 @Negative @Critical @MandatoryValidation
  Scenario: PSC-CR-029 Verify mandatory New Practice Specific Code validation for CPT
    When User opens Practice Specific Code create page
    And User submits Practice Specific Code for type "CPT" with blank New Practice Specific Code
    Then Practice Specific Code submission should be blocked with mandatory code validation

  @PSC-CR-030 @Negative @Critical @MandatoryValidation
  Scenario: PSC-CR-030 Verify mandatory New Practice Specific Code validation for HCPCS
    When User opens Practice Specific Code create page
    And User submits Practice Specific Code for type "HCPCS" with blank New Practice Specific Code
    Then Practice Specific Code submission should be blocked with mandatory code validation

  @PSC-CR-031 @Negative @Critical @MandatoryValidation
  Scenario: PSC-CR-031 Verify mandatory New Practice Specific Code validation for DRUG
    When User opens Practice Specific Code create page
    And User submits Practice Specific Code for type "DRUG" with blank New Practice Specific Code
    Then Practice Specific Code submission should be blocked with mandatory code validation

  @PSC-CR-032 @Negative @Critical @MandatoryValidation
  Scenario: PSC-CR-032 Verify mandatory New Practice Specific Code validation for SERVICE
    When User opens Practice Specific Code create page
    And User submits Practice Specific Code for type "SERVICE" with blank New Practice Specific Code
    Then Practice Specific Code submission should be blocked with mandatory code validation

  @PSC-CR-033 @Negative @Critical @MandatoryValidation
  Scenario: PSC-CR-033 Verify mandatory New Practice Specific Code validation for DRG
    When User opens Practice Specific Code create page
    And User submits Practice Specific Code for type "DRG" with blank New Practice Specific Code
    Then Practice Specific Code submission should be blocked with mandatory code validation

  # ==================== Search / Filter by Code Type (PSC-CR-034 to PSC-CR-044) ====================

  @PSC-CR-034 @Positive @Critical @SearchFilter
  Scenario: PSC-CR-034 Search and filter records by SCIENTIFIC
    When User opens Practice Specific Code search page
    And User filters Practice Specific Code records by type "SCIENTIFIC"
    Then Practice Specific Code search results should contain only records of type "SCIENTIFIC"

  @PSC-CR-035 @Positive @Critical @SearchFilter
  Scenario: PSC-CR-035 Search and filter records by CANTEEN
    When User opens Practice Specific Code search page
    And User filters Practice Specific Code records by type "CANTEEN"
    Then Practice Specific Code search results should contain only records of type "CANTEEN"

  @PSC-CR-036 @Positive @Critical @SearchFilter
  Scenario: PSC-CR-036 Search and filter records by ROOMS
    When User opens Practice Specific Code search page
    And User filters Practice Specific Code records by type "ROOMS"
    Then Practice Specific Code search results should contain only records of type "ROOMS"

  @PSC-CR-037 @Positive @Critical @SearchFilter
  Scenario: PSC-CR-037 Search and filter records by LINEN
    When User opens Practice Specific Code search page
    And User filters Practice Specific Code records by type "LINEN"
    Then Practice Specific Code search results should contain only records of type "LINEN"

  @PSC-CR-038 @Positive @Critical @SearchFilter
  Scenario: PSC-CR-038 Search and filter records by LAB
    When User opens Practice Specific Code search page
    And User filters Practice Specific Code records by type "LAB"
    Then Practice Specific Code search results should contain only records of type "LAB"

  @PSC-CR-039 @Positive @Critical @SearchFilter
  Scenario: PSC-CR-039 Search and filter records by IMG
    When User opens Practice Specific Code search page
    And User filters Practice Specific Code records by type "IMG"
    Then Practice Specific Code search results should contain only records of type "IMG"

  @PSC-CR-040 @Positive @Critical @SearchFilter
  Scenario: PSC-CR-040 Search and filter records by CPT
    When User opens Practice Specific Code search page
    And User filters Practice Specific Code records by type "CPT"
    Then Practice Specific Code search results should contain only records of type "CPT"

  @PSC-CR-041 @Positive @Critical @SearchFilter
  Scenario: PSC-CR-041 Search and filter records by HCPCS
    When User opens Practice Specific Code search page
    And User filters Practice Specific Code records by type "HCPCS"
    Then Practice Specific Code search results should contain only records of type "HCPCS"

  @PSC-CR-042 @Positive @Critical @SearchFilter
  Scenario: PSC-CR-042 Search and filter records by DRUG
    When User opens Practice Specific Code search page
    And User filters Practice Specific Code records by type "DRUG"
    Then Practice Specific Code search results should contain only records of type "DRUG"

  @PSC-CR-043 @Positive @Critical @SearchFilter
  Scenario: PSC-CR-043 Search and filter records by SERVICE
    When User opens Practice Specific Code search page
    And User filters Practice Specific Code records by type "SERVICE"
    Then Practice Specific Code search results should contain only records of type "SERVICE"

  @PSC-CR-044 @Positive @Critical @SearchFilter
  Scenario: PSC-CR-044 Search and filter records by DRG
    When User opens Practice Specific Code search page
    And User filters Practice Specific Code records by type "DRG"
    Then Practice Specific Code search results should contain only records of type "DRG"

  # ==================== Common Critical Validations & Data Integrity (PSC-CR-045 to PSC-CR-055) ====================

  @PSC-CR-045 @Negative @Critical @CommonValidation
  Scenario: PSC-CR-045 Prevent duplicate New Practice Specific Code
    When User opens Practice Specific Code create page
    And User creates a valid Practice Specific Code for type "CPT" with price "200" percentage "33" adjusted "650" feeSchedule "Yes"
    And User attempts to create a duplicate Practice Specific Code with the same code and type "CPT"
    Then Duplicate Practice Specific Code submission should be prevented with a clear warning

  @PSC-CR-046 @Negative @High @CommonValidation
  Scenario: PSC-CR-046 Validate Enter Code when blank
    When User opens Practice Specific Code create page
    And User submits Practice Specific Code for type "CPT" with blank Enter Code and valid required fields
    Then Practice Specific Code blank Enter Code behavior should follow application validation rules cleanly

  @PSC-CR-047 @Negative @Critical @CommonValidation
  Scenario: PSC-CR-047 Reject negative Default Insurance Price
    When User opens Practice Specific Code create page
    And User submits Practice Specific Code for type "CPT" with Default Insurance Price "-1"
    Then Practice Specific Code should reject negative Default Insurance Price and not save

  @PSC-CR-048 @Negative @Critical @CommonValidation
  Scenario: PSC-CR-048 Validate non-numeric Default Insurance Price
    When User opens Practice Specific Code create page
    And User enters non-numeric value "ABC" in Practice Specific Code Default Insurance Price
    Then Practice Specific Code Default Insurance Price should reject alphabetic input

  @PSC-CR-049 @Negative @Critical @CommonValidation
  Scenario: PSC-CR-049 Validate Percentage above allowed limit
    When User opens Practice Specific Code create page
    And User submits Practice Specific Code for type "CPT" with Percentage "101"
    Then Practice Specific Code should reject Percentage above 100 and not save

  @PSC-CR-050 @Negative @Critical @CommonValidation
  Scenario: PSC-CR-050 Validate negative Percentage
    When User opens Practice Specific Code create page
    And User submits Practice Specific Code for type "CPT" with Percentage "-1"
    Then Practice Specific Code should reject negative Percentage and not save

  @PSC-CR-051 @Positive @Critical @CommonValidation
  Scenario: PSC-CR-051 Verify Fee Schedule = No
    When User opens Practice Specific Code create page
    And User creates a valid Practice Specific Code for type "CPT" with price "200" percentage "33" adjusted "650" feeSchedule "No"
    Then Practice Specific Code should save cleanly when Fee Schedule is "No"

  @PSC-CR-052 @Positive @Critical @CommonValidation
  Scenario: PSC-CR-052 Verify Fee Schedule = Yes
    When User opens Practice Specific Code create page
    And User creates a valid Practice Specific Code for type "CPT" with price "200" percentage "33" adjusted "650" feeSchedule "Yes"
    Then Practice Specific Code should be saved successfully and retain price "200" for type "CPT"

  @PSC-CR-053 @Negative @Critical @CommonValidation
  Scenario: PSC-CR-053 Verify adjusted price validation
    When User opens Practice Specific Code create page
    And User submits Practice Specific Code for type "CPT" with Adjusted Final Price "-10"
    Then Practice Specific Code should reject negative Adjusted Final Price and not save

  @PSC-CR-054 @Positive @Critical @CommonValidation
  Scenario: PSC-CR-054 Verify Modifier field behaviour
    When User opens Practice Specific Code create page
    And User creates a valid Practice Specific Code for type "CPT" with Modifier "26"
    Then Practice Specific Code Modifier "26" should be accepted and record saved cleanly

  @PSC-CR-055 @Positive @Critical @DataIntegrity
  Scenario: PSC-CR-055 Verify saved record values after creation
    When User opens Practice Specific Code create page
    And User creates a full Practice Specific Code record for type "CPT" with modifier "26" price "200" percentage "33" adjusted "650" feeSchedule "Yes"
    Then Saved Practice Specific Code record in search results should accurately match all submitted values for type "CPT"
