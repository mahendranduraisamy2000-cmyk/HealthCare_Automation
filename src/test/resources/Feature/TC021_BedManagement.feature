@BedManagement @Regression @Owner_Harshini
Feature: Bed Management - Create New Bed, Create Room Modal, and Bed Master
  As an authorized hospital staff user
  I want to manage rooms and beds via Create New Bed and Bed Master
  So that bed inventory and room configurations are accurate and easy to maintain

  Background:
    Given User launches the application login page
    When User enters valid staff credentials "${staff.username}" and "${staff.password}"
    And User clicks Authorized Login
    Then User should navigate to staff dashboard "${staff.displayName}"

  @BM001
  Scenario: Verify initial UI state on Create New Bed
    When User navigates to the Create New Bed page
    Then Building, Wing, and Floor fields should be read-only on Create New Bed page
    And Default Room Charge text should be "EGP 0.00" on Create New Bed page
    And Mandatory fields and action buttons should be visible on Create New Bed page

  @BM002
  Scenario: Verify inline validation on Create New Bed clears after entering required values
    When User navigates to the Create New Bed page
    And User clicks Create Bed with blank inputs
    Then Inline validation messages should appear on Create New Bed page
    When User enters all required fields on Create New Bed page
    Then Inline validation messages should clear on Create New Bed page

  @BM003
  Scenario: Verify Create Room modal opens from Room Name dropdown, saves a room, and updates Room Name options without page refresh
    When User navigates to the Create New Bed page
    And User opens the Create Room modal from the Room Name dropdown
    Then Create Room modal should be displayed
    When User fills and submits a dynamically generated room in the Create Room modal with charge "250" and selective optional fields
    Then Create Room modal should close without refreshing the Create New Bed page
    And Newly created room should appear in the Room Name dropdown options without page refresh

  @BM004
  Scenario: Verify Bed Master partial Search, Clear reset, and post-test Delete cleanup for a dynamically created bed
    When User creates a new bed with a dynamically generated Bed Name
    And User navigates to the Bed Master page
    And User searches Bed Master using a partial substring of the created Bed Name
    Then Created bed should appear in the Bed Master partial search results
    When User clicks Clear on Bed Master page
    Then Bed Master filter fields and results should be reset cleanly
    When User deletes the created bed from Bed Master and confirms deletion
    Then Deleted bed should be removed from the Bed Master table

  @BM006
  Scenario: Verify selecting Location, Room Type, and Room Name dynamically updates room details and Cancel returns to Bed Master
    When User navigates to the Create New Bed page
    And User selects Location, Room Type, and Room Name on Create New Bed page
    Then Building, Wing, Floor, and Room Charge should update dynamically on Create New Bed page
    When User clicks Cancel on Create New Bed page
    Then User should navigate back to the Bed Master page

  @BM007 @Negative
  Scenario Outline: Verify single-field missing or empty validation on Create New Bed
    When User navigates to the Create New Bed page
    And User submits Create New Bed with missing field "<missingField>"
    Then Create New Bed submission should be blocked by validation for "<missingField>"

    Examples:
      | missingField          |
      | Location              |
      | Room Type             |
      | Room Name             |
      | Bed Name (blank)      |
      | Bed Name (whitespace) |

  @BM008 @Negative
  Scenario: Verify duplicate Bed Name is rejected within the same Room and Location
    When User creates a new bed with a dynamically generated Bed Name
    And User attempts to create a duplicate bed with the same Bed Name in the same Room and Location
    Then Duplicate bed creation should be rejected on Create New Bed page

  @BM009 @Boundary
  Scenario Outline: Verify Bed Name boundary lengths and special characters on Create New Bed
    When User navigates to the Create New Bed page
    And User submits a bed with "<boundaryCase>" Bed Name boundary case on Create New Bed page
    Then Bed Name boundary outcome should be "<expectedOutcome>" for "<boundaryCase>"

    Examples:
      | boundaryCase  | expectedOutcome       |
      | 1-char        | accepted              |
      | special-chars | accepted              |
      | 50-char       | accepted              |
      | 51-char       | rejected_or_truncated |

  @BM010 @Negative
  Scenario: Verify Create Room modal Cancel discards unsaved room and duplicate Room Name is rejected
    When User navigates to the Create New Bed page
    And User enters an unsaved dynamic room in the Create Room modal and clicks Cancel
    Then Canceled room should not appear in the Room Name dropdown options
    When User creates a dynamic room in the Create Room modal and attempts to create a duplicate with the same Room Name
    Then Duplicate room creation should be rejected in the Create Room modal

  @BM011 @Boundary
  Scenario Outline: Verify Room Charge validation and boundary inputs in Create Room modal
    When User navigates to the Create New Bed page
    And User submits the Create Room modal with Room Charge "<chargeValue>"
    Then Create Room modal Room Charge "<chargeValue>" should be "<expectedOutcome>"

    Examples:
      | chargeValue | expectedOutcome |
      | -100        | rejected        |
      | -0.01       | rejected        |
      | abc         | rejected        |
      | 0.00        | accepted        |
      | 1250.55     | accepted        |
      | 999999.99   | accepted        |

  @BM012 @Boundary
  Scenario: Verify Bed Master 1-char search, non-existent empty state, Clear reset, and human-readable Room Type labels
    When User navigates to the Bed Master page
    And User searches Bed Master with a single-character Bed Name filter
    Then Bed Master should handle the single-character search cleanly
    When User searches Bed Master for non-existent Bed Name "ZZZ_NONEXISTENT_999"
    Then Bed Master should display an empty or no-results state
    When User clicks Clear on Bed Master page
    Then Bed Master filter fields and results should be reset cleanly
    And Bed Master Room Type column should display human-readable labels instead of raw internal codes
