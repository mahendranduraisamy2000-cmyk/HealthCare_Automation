@SpecialtyTemplate
Feature: Specialty Template Management (CPT/ICD Groups, Modals, Staging, Validations & Edge Cases)
  Tag Strategy:
    - @Smoke      : Tight critical path only (TC_01 Open, TC_03 Create CPT, TC_05 Create ICD, TC_07 Modify CPT, TC_10 Remove)
    - @Sanity     : Core functional flows and key negative validations
    - @Regression : Full suite (TC_01-TC_44)

  Test Data & Parallel Hygiene:
    - Synthetic CPT/ICD group names are generated via DataFaker + base-36 timestamp & atomic sequence so repeated runs never collide.
    - All synthetic groups created during test execution are automatically removed in @After, leaving pre-existing QA data intact.

  Background:
    Given the user is logged into the application for Specialty Template

  @Smoke @Sanity @Regression @ST001
  Scenario: TC_01 - Verify navigation and initial layout of the Create Specialty page
    When the user navigates to Practice Details and opens Specialty Template
    Then the Create Specialty page should load in its expected initial state

  @Sanity @Regression @ST002
  Scenario: TC_02 - Verify searching and selecting a Specialty from the Specialties dropdown
    Given the user is on the Create Specialty Template page
    When the user searches "Cardio" in the Specialties dropdown and selects "Cardiology"
    Then "Cardiology" should be selected with clear icon, enabled CPT/ICD controls, and Specialty Groups Summary loaded

  @Smoke @Sanity @Regression @ST003
  Scenario: TC_03 - Verify creating and saving a new CPT Group with a single CPT code
    Given the user is on the Create Specialty Template page
    When the user selects Specialty "Audiologist" and stages a new synthetic CPT Group with code "1124F"
    Then the CPT Group should appear staged with unsaved badge and banner
    When the user submits the Specialty Template and re-selects "Audiologist"
    Then the created CPT Group should persist with Saved badge in Specialty Groups Summary

  @Sanity @Regression @ST004
  Scenario: TC_04 - Verify creating a new CPT Group with multiple CPT codes and a Modifier (MOD 1)
    Given the user is on the Create Specialty Template page
    When the user selects Specialty "Audiologist" and creates a synthetic CPT Group with 3 CPT codes and MOD 1 selected
    Then all 3 CPT codes with selected modifier, price, and description should persist in Specialty Groups Summary

  @Smoke @Sanity @Regression @ST005
  Scenario: TC_05 - Verify creating and saving a new ICD Group with one or more ICD codes
    Given the user is on the Create Specialty Template page
    When the user selects Specialty "Audiologist" and stages a new synthetic ICD Group with an ICD code
    Then the ICD Group should appear staged with unsaved badge and banner
    When the user submits the Specialty Template and re-selects "Audiologist"
    Then the created ICD Group should persist with Saved badge in Specialty Groups Summary

  @Sanity @Regression @ST006
  Scenario: TC_06 - Verify adding both a new CPT Group and a new ICD Group in a single submission
    Given the user is on the Create Specialty Template page
    When the user selects Specialty "Audiologist" and stages both a new synthetic CPT Group and a new synthetic ICD Group
    Then both staged groups should appear in Summary and Existing dropdowns marked with asterisk
    When the user submits the Specialty Template and re-selects "Audiologist"
    Then both groups should persist and Specialty Groups Summary count should increase by 2

  @Smoke @Sanity @Regression @ST007
  Scenario: TC_07 - Verify modifying an existing saved CPT Group
    Given a saved synthetic CPT Group exists under Specialty "Audiologist"
    When the user selects the saved CPT Group in Existing CPT Group Name, clicks Modify, adds another code with MOD 1, and submits
    Then the updated CPT Group codes and modifier should persist after reloading "Audiologist"

  @Sanity @Regression @ST008
  Scenario: TC_08 - Verify modifying an existing saved ICD Group
    Given a saved synthetic ICD Group exists under Specialty "Audiologist"
    When the user selects the saved ICD Group in Existing ICD Group Name, clicks Modify, adds another ICD code, and submits
    Then the updated ICD Group codes should persist after reloading "Audiologist"

  @Regression @ST009
  Scenario: TC_09 - Verify modifying a newly added unsaved CPT Group before submitting
    Given the user is on the Create Specialty Template page
    When the user selects Specialty "Audiologist" and stages a new synthetic CPT Group with 1 code
    And the user selects the staged CPT Group marked with asterisk in Existing CPT Group Name, modifies it to 2 codes, and submits
    Then the modified staged CPT Group with 2 codes should persist after reloading "Audiologist"

  @Smoke @Sanity @Regression @ST010
  Scenario: TC_10 - Verify removing an existing saved CPT Group and saving the change
    Given a saved synthetic CPT Group exists under Specialty "Audiologist"
    When the user clicks Remove on the saved CPT Group card in Specialty Groups Summary
    Then a removal staging toast and unsaved banner should appear and the card should disappear
    When the user submits the Specialty Template and re-selects "Audiologist"
    Then the removed CPT Group should no longer exist in Specialty Groups Summary

  @Sanity @Regression @ST011
  Scenario: TC_11 - Verify undoing an unsaved group removal using the Clear button
    Given a saved synthetic CPT Group exists under Specialty "Audiologist"
    When the user clicks Remove on the saved CPT Group and clicks Clear without submitting
    Then the Specialty Template form should reset and reloading "Audiologist" should still display the saved CPT Group

  @Regression @ST012
  Scenario: TC_12 - Verify mutual exclusivity between modifying an Existing Group and creating a New Group
    Given the user is on the Create Specialty Template page
    When the user selects Specialty "Cardiology" and toggles Existing CPT and ICD Group selections
    Then selecting an Existing group should enable Modify and disable New Group inputs, and clearing should restore them

  @Regression @ST013
  Scenario: TC_13 - Verify searching CPT codes by code and by description inside the popup and resetting search
    Given the user is on the Create Specialty Template page
    When the user opens the CPT modal under "Cardiology" and searches by code "1124F", resets, and searches by description "Cardiology"
    Then matching rows should display for code and description searches and Reset should restore the full list

  @Regression @ST014
  Scenario: TC_14 - Verify filtering CPT codes using the A-Z Alphabet bar and All option
    Given the user is on the Create Specialty Template page
    When the user opens the CPT modal under "Cardiology" and clicks alphabet filter "C" then "All"
    Then letter "C" should filter matching entries and "All" should restore the complete dataset

  @Regression @ST015
  Scenario: TC_15 - Verify navigating pages inside the CPT code popup using pagination controls
    Given the user is on the Create Specialty Template page
    When the user opens the CPT modal under "Cardiology" and navigates across page 2, next, last page, and previous
    Then each page should display the corresponding 10-row slice with accurate range text and pagination button states

  @Regression @ST016
  Scenario: TC_16 - Verify deselecting a CPT code using its selected chip remove icon
    Given the user is on the Create Specialty Template page
    When the user opens the CPT modal under "Cardiology", selects 2 codes, and removes 1 chip using its x icon
    Then the chip should be removed, checkbox unchecked, and counter updated to "Selected: 1 / 30"

  @Regression @ST017
  Scenario: TC_17 - Verify closing the CPT code popup without adding changes
    Given the user is on the Create Specialty Template page
    When the user selects "Audiologist", enters a new CPT Group name, opens the modal, selects a code, and clicks Close
    Then the modal should close without staging, no unsaved banner should appear, and the entered group name should remain

  @Regression @ST018
  Scenario: TC_18 - Verify navigating away from Specialty Template using Back and Cancel buttons
    Given the user is on the Create Specialty Template page
    When the user clicks Back and then reopens Specialty Template and clicks Cancel
    Then both Back and Cancel should navigate cleanly back to the Practice Dashboard

  @Sanity @Regression @ST019
  Scenario: TC_19 - Verify switching between Specialties with and without saved groups
    Given the user is on the Create Specialty Template page
    When the user switches from "Anesthesiologist" to "Cardiology" and back to "Anesthesiologist"
    Then each specialty should display only its own groups without stale data leaking across specialties

  @Sanity @Regression @ST020
  Scenario: TC_20 - Verify validation when clicking Submit without selecting a Specialty
    Given the user is on the Create Specialty Template page
    When the user clicks Submit on Specialty Template without selecting a Specialty
    Then submission should be blocked with a validation message prompting to select a Specialty

  @Sanity @Regression @ST021
  Scenario: TC_21 - Verify validation when clicking Add CPT Code with an empty or whitespace-only group name
    Given the user is on the Create Specialty Template page
    When the user selects "Audiologist", enters whitespace "   " in New CPT Group Name, and clicks Add CPT Code
    Then the CPT modal should not open and a validation warning for CPT Group Name should be displayed

  @Sanity @Regression @ST022
  Scenario: TC_22 - Verify validation when clicking Add ICD Code with an empty or whitespace-only group name
    Given the user is on the Create Specialty Template page
    When the user selects "Audiologist", enters whitespace "   " in New ICD Group Name, and clicks Add ICD Code
    Then the ICD modal should not open and a validation warning for ICD Group Name should be displayed

  @Sanity @Regression @ST023
  Scenario: TC_23 - Verify validation when attempting to add a CPT group with zero codes selected
    Given the user is on the Create Specialty Template page
    When the user opens the CPT modal under "Audiologist" and clicks Add CPT Codes with 0 codes selected
    Then staging an empty group should be blocked with a validation warning

  @Sanity @Regression @ST024
  Scenario: TC_24 - Verify duplicate group name prevention (exact match and case-insensitive match)
    Given the user is on the Create Specialty Template page
    When the user selects "Cardiology" and attempts to create duplicate CPT group "675", case-variant "U786", and duplicate ICD group "7865"
    Then duplicate group creation should be prevented with clear duplicate validation warnings

  @Regression @ST025
  Scenario: TC_25 - Verify clicking Submit after selecting a Specialty without making any changes
    Given the user is on the Create Specialty Template page
    When the user selects "Cardiology" and clicks Submit with no staged changes
    Then the system should handle no-op submit gracefully without losing any existing saved groups

  @Sanity @Regression @ST026
  Scenario: TC_26 - Verify security handling when entering script tags in New CPT Group Name
    Given the user is on the Create Specialty Template page
    When the user selects "Audiologist" and enters "<script>alert(1)</script>" in New CPT Group Name and stages a code
    Then no script should execute and the group name should be safely escaped or rejected

  @Regression @ST027
  Scenario: TC_27 - Verify empty state when searching for a non-existent Specialty
    Given the user is on the Create Specialty Template page
    When the user searches for non-existent specialty "XYZ_Invalid_Specialty" in the Specialties dropdown
    Then the Specialties dropdown should display a clean empty state without errors

  @Regression @ST028
  Scenario: TC_28 - Verify empty state when searching for a non-existent CPT code and recovering via Reset
    Given the user is on the Create Specialty Template page
    When the user opens the CPT modal under "Cardiology" and searches for non-existent code "INVALID99999"
    Then the modal table should display an empty state and Reset should restore the code list

  @Regression @ST029
  Scenario: TC_29 - Verify validation when deselecting all codes while modifying an existing CPT Group
    Given a saved synthetic CPT Group exists under Specialty "Audiologist"
    When the user opens the saved CPT Group in Modify, deselects all codes, and attempts to confirm
    Then confirming a group with 0 codes should be prevented with a validation warning

  @Regression @ST030
  Scenario: TC_30 - Verify Modify buttons remain disabled when no Existing Group is selected
    Given the user is on the Create Specialty Template page
    When the user selects "Cardiology" and leaves Existing CPT and ICD Group dropdowns unselected
    Then both CPT and ICD Modify buttons should remain disabled and open no modal

  @Sanity @Regression @ST031
  Scenario: TC_31 - Verify error handling and data retention when the Save request fails with a server error
    Given the user is on the Create Specialty Template page
    When the user selects "Audiologist", stages a synthetic CPT Group, simulates a 500 API error, and clicks Submit
    Then an error notification should appear, no success toast should show, and staged changes should remain intact in UI

  @Sanity @Regression @ST032
  Scenario: TC_32 - Verify maximum selection limit of 30 codes per CPT Group
    Given the user is on the Create Specialty Template page
    When the user opens the CPT modal under "Audiologist", selects 30 codes across pages, and attempts to select a 31st code
    Then the counter should stay at "Selected: 30 / 30" and the 31st code selection should be blocked

  @Regression @ST033
  Scenario: TC_33 - Verify ability to select a new code after deselecting one at the 30-code limit
    Given the user is on the Create Specialty Template page
    When the user reaches "Selected: 30 / 30" in the CPT modal under "Audiologist", removes 1 code via chip, and selects a different code
    Then the counter should drop to "Selected: 29 / 30" and return to "Selected: 30 / 30" with the new code selected

  @Sanity @Regression @ST034
  Scenario: TC_34 - Verify selected CPT codes persist across pagination, search, and alphabet filters
    Given the user is on the Create Specialty Template page
    When the user opens the CPT modal under "Audiologist" and selects codes across Page 1, Page 2, Search, and Alphabet filter "C"
    Then all 5 selected codes should persist as chips and stage cleanly into the CPT Group

  @Regression @ST035
  Scenario: TC_35 - Verify minimum and maximum character length handling for New CPT Group Name
    Given the user is on the Create Specialty Template page
    When the user selects "Audiologist" and tests 1-character and 150-character strings in New CPT Group Name
    Then 1-character input should be accepted and 150-character input should be truncated at maxlength 100 without layout breakage

  @Regression @ST036
  Scenario: TC_36 - Verify leading and trailing whitespace trimming for New CPT Group Name
    Given the user is on the Create Specialty Template page
    When the user selects "Cardiology" and enters "  675  " in New CPT Group Name, then tests "  TrimmedGrp  " under "Audiologist"
    Then whitespace-padded duplicate "  675  " should be caught as duplicate and trimmed new group should save cleanly

  @Sanity @Regression @ST037
  Scenario: TC_37 - Verify duplicate submission prevention when rapidly double-clicking Submit
    Given the user is on the Create Specialty Template page
    When the user selects "Audiologist", stages a synthetic CPT Group, and rapidly double-clicks Submit
    Then only a single saved group should persist and no duplicate stacked success toasts should appear

  @Sanity @Regression @ST038
  Scenario: TC_38 - Verify unsaved changes warning when switching Specialties with pending edits
    Given the user is on the Create Specialty Template page
    When the user selects "Cardiology", stages a synthetic CPT Group, and switches Specialty to "Anesthesiologist"
    Then an unsaved changes confirmation warning should appear and Cardiology's staged group should not leak into Anesthesiologist

  @Regression @ST039
  Scenario: TC_39 - Verify unsaved changes are discarded upon browser refresh without saving
    Given the user is on the Create Specialty Template page
    When the user selects "Audiologist", stages a synthetic CPT Group, and refreshes the page without submitting
    Then the unsaved staged CPT Group should not persist in the database upon reloading "Audiologist"

  @Regression @ST040
  Scenario: TC_40 - Verify assigning the same CPT code to two groups within the same Specialty
    Given the user is on the Create Specialty Template page
    When the user selects "Audiologist", saves two synthetic CPT Groups sharing code "10001041", then removes the second group and submits
    Then removing the second CPT Group must not delete code "10001041" from the first CPT Group

  @Regression @ST041
  Scenario: TC_41 - Verify reusing the same group name across different Specialties and across CPT and ICD
    Given the user is on the Create Specialty Template page
    When the user saves a CPT Group and an ICD Group with the same synthetic name under "Audiologist" and a CPT Group with the same name under "Chiropractor"
    Then all three groups should be isolated by Specialty and code type, and removing one should not affect the others

  @Regression @ST042
  Scenario: TC_42 - Verify handling of blank master CPT rows
    Given the user is on the Create Specialty Template page
    When the user opens the CPT modal under "Audiologist" and inspects the blank master CPT row
    Then blank master CPT rows should not be selectable

  @Regression @ST043
  Scenario: TC_43 - Verify removing a saved CPT Group and re-creating a group with the exact same name before Submit
    Given a saved synthetic CPT Group exists under Specialty "Audiologist"
    When the user removes the saved CPT Group, immediately stages a new CPT Group with the exact same name and a different code, and clicks Submit
    Then after reloading "Audiologist" the group should contain only the newly selected code

  @Regression @ST044
  Scenario: TC_44 - Verify high-volume saving and rendering of 8 groups (20 codes each) in Specialty Groups Summary
    Given the user is on the Create Specialty Template page
    When the user selects "Chiropractor" and creates 4 CPT groups and 4 ICD groups each with 20 codes and submits
    Then Specialty Groups Summary should render all 8 saved groups accurately in the grid with matching count

