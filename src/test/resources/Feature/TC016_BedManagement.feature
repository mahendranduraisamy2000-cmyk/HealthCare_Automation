@BedManagement @Regression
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
