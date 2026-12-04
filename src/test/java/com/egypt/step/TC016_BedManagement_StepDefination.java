package com.egypt.step;

import java.util.List;
import java.util.Locale;

import org.testng.Assert;

import com.egypt.page.BedMasterPage;
import com.egypt.page.CreateNewBedPage;
import com.egypt.utills.BaseClass;
import com.egypt.utills.TestDataGenerator;

import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

/**
 * Cucumber Step Definitions for the Bed Management module
 * (Create New Bed, Create Room Modal, and Bed Master).
 */
public class TC016_BedManagement_StepDefination extends BaseClass {

    private CreateNewBedPage createNewBedPage;
    private BedMasterPage bedMasterPage;

    // Scenario-scoped state
    private String pageSessionToken;
    private String createdRoomName;
    private String createdRoomLocation;
    private String createdRoomType;
    private String appliedBedNameFilter;
    private int initialBedMasterRowCount;

    private CreateNewBedPage createBedPage() {
        if (createNewBedPage == null) {
            createNewBedPage = new CreateNewBedPage(driver);
        }
        return createNewBedPage;
    }

    private BedMasterPage masterPage() {
        if (bedMasterPage == null) {
            bedMasterPage = new BedMasterPage(driver);
        }
        return bedMasterPage;
    }

    // ==================== Create New Bed - Navigation & Initial UI State ====================

    @When("User navigates to the Create New Bed page")
    public void user_navigates_to_the_create_new_bed_page() {
        createNewBedPage = new CreateNewBedPage(driver);
        createNewBedPage.navigateToCreateNewBed();
        Assert.assertTrue(createNewBedPage.isCreateNewBedFormLoaded(),
                "Create New Bed form did not load. Current URL: " + getApplnUrl());
    }

    @Then("Building, Wing, and Floor fields should be read-only on Create New Bed page")
    public void building_wing_and_floor_fields_should_be_read_only_on_create_new_bed_page() {
        Assert.assertTrue(createBedPage().isBuildingReadOnly(),
                "Expected Building (#srchBuilding) field to be read-only on Create New Bed page.");
        Assert.assertTrue(createBedPage().isWingReadOnly(),
                "Expected Wing (#srchWing) field to be read-only on Create New Bed page.");
        Assert.assertTrue(createBedPage().isFloorReadOnly(),
                "Expected Floor (#srchFloor) field to be read-only on Create New Bed page.");
    }

    @Then("Default Room Charge text should be {string} on Create New Bed page")
    public void default_room_charge_text_should_be_on_create_new_bed_page(String expectedCharge) {
        String actualCharge = createBedPage().getRoomChargeText();
        Assert.assertEquals(actualCharge, expectedCharge,
                "Unexpected default Room Charge (Per Day) text on Create New Bed page.");
    }

    @Then("Mandatory fields and action buttons should be visible on Create New Bed page")
    public void mandatory_fields_and_action_buttons_should_be_visible_on_create_new_bed_page() {
        Assert.assertTrue(createBedPage().areMandatoryFieldsVisible(),
                "Expected Location, Room Type, Room Name, and Bed Name fields to be visible.");
        Assert.assertTrue(createBedPage().areCreateAndCancelButtonsVisible(),
                "Expected Create Bed and Cancel buttons to be visible.");
    }

    // ==================== Create New Bed - Inline Validation ====================

    @When("User clicks Create Bed with blank inputs")
    public void user_clicks_create_bed_with_blank_inputs() {
        createBedPage().clickCreateBed();
    }

    @Then("Inline validation messages should appear on Create New Bed page")
    public void inline_validation_messages_should_appear_on_create_new_bed_page() {
        List<String> errors = createBedPage().waitForAndGetFormValidationErrors();
        Assert.assertFalse(errors.isEmpty(),
                "Expected inline validation error messages when submitting Create New Bed with blank inputs.");
    }

    @When("User enters all required fields on Create New Bed page")
    public void user_enters_all_required_fields_on_create_new_bed_page() {
        createBedPage().selectFirstAvailableLocation();
        createBedPage().selectFirstAvailableRoomType();
        createBedPage().selectFirstAvailableRoomName();
        String uniqueBedName = "AutoBed-" + TestDataGenerator.postalCode();
        createBedPage().enterBedName(uniqueBedName);
    }

    @Then("Inline validation messages should clear on Create New Bed page")
    public void inline_validation_messages_should_clear_on_create_new_bed_page() {
        boolean cleared = createBedPage().waitForFormValidationErrorsToClear();
        Assert.assertTrue(cleared,
                "Expected inline validation errors to clear after filling required fields, but remaining errors were: "
                        + createBedPage().getVisibleFormValidationErrors());
    }

    // ==================== Create Room Modal ====================

    @When("User opens the Create Room modal from the Room Name dropdown")
    public void user_opens_the_create_room_modal_from_the_room_name_dropdown() {
        pageSessionToken = createBedPage().markPageSessionToken();
        createBedPage().openCreateRoomModalFromRoomNameDropdown();
    }

    @Then("Create Room modal should be displayed")
    public void create_room_modal_should_be_displayed() {
        Assert.assertTrue(createBedPage().isCreateRoomModalOpen(),
                "Expected Create Room modal to be open after clicking '+ Create Room' in Room Name dropdown.");
    }

    @When("User fills and submits a unique room in the Create Room modal with charge {string}, building {string}, wing {string}, and floor {string}")
    public void user_fills_and_submits_a_unique_room_in_the_create_room_modal(
            String charge, String building, String wing, String floor) {
        createdRoomName = "AutoRoom-" + TestDataGenerator.postalCode();
        createdRoomLocation = createBedPage().selectModalLocation(null);
        createdRoomType = createBedPage().selectModalRoomType(null);
        createBedPage().enterModalRoomCharge(charge);
        createBedPage().enterModalBuilding(building);
        createBedPage().enterModalWing(wing);
        createBedPage().enterModalFloor(floor);
        createBedPage().enterModalRoomName(createdRoomName);
        createBedPage().clickModalCreateRoomSubmit();
    }

    @Then("Create Room modal should close without refreshing the Create New Bed page")
    public void create_room_modal_should_close_without_refreshing_the_create_new_bed_page() {
        boolean closed = createBedPage().waitForCreateRoomModalToClose();
        Assert.assertTrue(closed,
                "Create Room modal did not close after saving. Modal validation errors: "
                        + createBedPage().getModalValidationErrors());
        Assert.assertTrue(createBedPage().isPageSessionTokenIntact(pageSessionToken),
                "Create New Bed page unexpectedly refreshed after closing the Create Room modal.");
    }

    @Then("Newly created room should appear in the Room Name dropdown options without page refresh")
    public void newly_created_room_should_appear_in_the_room_name_dropdown_options_without_page_refresh() {
        // Align parent Location / Room Type filters if blank so cascading Room Name options include the new room
        if (createBedPage().getSelectedLocationText().isEmpty() && createdRoomLocation != null && !createdRoomLocation.isEmpty()) {
            createBedPage().selectLocation(createdRoomLocation);
        }
        if (createBedPage().getSelectedRoomTypeText().isEmpty() && createdRoomType != null && !createdRoomType.isEmpty()) {
            createBedPage().selectRoomType(createdRoomType);
        }

        boolean found = createBedPage().waitForRoomOptionInRoomNameDropdown(createdRoomName);
        Assert.assertTrue(found,
                "Expected newly created room '" + createdRoomName
                        + "' to appear in Room Name dropdown options without page refresh.");
        Assert.assertTrue(createBedPage().isPageSessionTokenIntact(pageSessionToken),
                "Page refreshed while verifying updated Room Name dropdown options.");
    }

    // ==================== Bed Master - Navigation, Search & Clear ====================

    @When("User navigates to the Bed Master page")
    public void user_navigates_to_the_bed_master_page() {
        bedMasterPage = new BedMasterPage(driver);
        bedMasterPage.navigateToBedMaster();
        Assert.assertTrue(bedMasterPage.isBedMasterPageLoaded(),
                "Bed Master page did not load. Current URL: " + getApplnUrl());
    }

    @When("User enters Bed Master search filters and clicks Search")
    public void user_enters_bed_master_search_filters_and_clicks_search() {
        initialBedMasterRowCount = masterPage().getResultRowCount();
        List<String> existingBedNames = masterPage().getColumnValuesByHeader("Bed Name");

        if (!existingBedNames.isEmpty()) {
            appliedBedNameFilter = existingBedNames.get(0);
        } else {
            appliedBedNameFilter = "QA-Filter-" + TestDataGenerator.postalCode();
        }

        masterPage().enterBedName(appliedBedNameFilter);
        masterPage().clickSearch();
    }

    @Then("Bed Master search results should match the applied filter")
    public void bed_master_search_results_should_match_the_applied_filter() {
        List<String> rows = masterPage().getAllTableRowsText();
        if (rows.isEmpty()) {
            Assert.assertTrue(masterPage().isEmptyStateDisplayed() || masterPage().getResultRowCount() == 0,
                    "Expected empty table state when no beds match filter '" + appliedBedNameFilter + "'.");
        } else {
            String expectedLower = appliedBedNameFilter.trim().toLowerCase(Locale.ROOT);
            for (String rowText : rows) {
                Assert.assertTrue(rowText.toLowerCase(Locale.ROOT).contains(expectedLower),
                        "Filtered Bed Master row did not match Bed Name filter '" + appliedBedNameFilter
                                + "'. Actual row: " + rowText);
            }
            if (initialBedMasterRowCount > 0) {
                Assert.assertTrue(rows.size() <= initialBedMasterRowCount,
                        "Expected filtered row count (" + rows.size()
                                + ") not to exceed initial row count (" + initialBedMasterRowCount + ").");
            }
        }
    }

    @When("User clicks Clear on Bed Master page")
    public void user_clicks_clear_on_bed_master_page() {
        masterPage().clickClear();
    }

    @Then("Bed Master filter fields and results should be reset cleanly")
    public void bed_master_filter_fields_and_results_should_be_reset_cleanly() {
        Assert.assertTrue(masterPage().areTextFiltersCleared(),
                "Expected Bed Master text filters to be empty after Clear. BedName='"
                        + masterPage().getBedNameValue() + "', Building='" + masterPage().getBuildingValue()
                        + "', Wing='" + masterPage().getWingValue() + "', Floor='" + masterPage().getFloorValue() + "'");
        Assert.assertTrue(masterPage().isDropdownResetToDefault(masterPage().getSelectedLocationText()),
                "Expected Location filter to reset after Clear, but was: " + masterPage().getSelectedLocationText());
        Assert.assertTrue(masterPage().isDropdownResetToDefault(masterPage().getSelectedRoomTypeText()),
                "Expected Room Type filter to reset after Clear, but was: " + masterPage().getSelectedRoomTypeText());
        Assert.assertTrue(masterPage().isDropdownResetToDefault(masterPage().getSelectedRoomText()),
                "Expected Room filter to reset after Clear, but was: " + masterPage().getSelectedRoomText());
    }
}
