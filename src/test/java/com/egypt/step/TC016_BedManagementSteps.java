package com.egypt.step;

import java.util.List;
import java.util.Locale;

import org.testng.Assert;

import com.egypt.page.BedMasterPage;
import com.egypt.page.CreateNewBedPage;
import com.egypt.utills.BaseClass;

import io.cucumber.java.After;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import net.datafaker.Faker;

/**
 * Cucumber Step Definitions for the Bed Management module
 * (Create New Bed, Create Room Modal, and Bed Master).
 *
 * <p>Uses {@link Faker} for unique runtime Bed Names, Room Names, and selective
 * optional fields, verifies partial-string Bed Name search on Bed Master, and
 * performs post-test cleanup for any bed created during test execution.</p>
 */
public class TC016_BedManagementSteps extends BaseClass {

    private static final Faker FAKER = new Faker(Locale.ENGLISH);

    private CreateNewBedPage createNewBedPage;
    private BedMasterPage bedMasterPage;

    // Scenario-scoped context
    private String pageSessionToken;
    private String createdRoomName;
    private String createdRoomLocation;
    private String createdRoomType;
    private String createdBedLocation;
    private String createdBedName;
    private String partialBedSearchQuery;
    private String pendingCleanupBedName;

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

    // ==================== Dynamic Test Data Generators (Datafaker) ====================

    /**
     * Generates a unique alphabetic-prefixed Bed Name (e.g., "Harsh4821") so
     * {@code bedName.substring(0, 3)} produces a realistic partial search term.
     */
    private String generateDynamicBedName() {
        String alpha = FAKER.name().firstName().replaceAll("[^A-Za-z]", "");
        if (alpha.length() < 4) {
            alpha = "Ward";
        }
        if (alpha.length() > 8) {
            alpha = alpha.substring(0, 8);
        }
        return alpha + FAKER.number().digits(4);
    }

    /** Generates a unique Room Name using Datafaker (e.g., "CarterRm482"). */
    private String generateDynamicRoomName() {
        String base = FAKER.name().lastName().replaceAll("[^A-Za-z]", "");
        if (base.length() < 3) {
            base = "Suite";
        }
        if (base.length() > 8) {
            base = base.substring(0, 8);
        }
        return base + "Rm" + FAKER.number().digits(3);
    }

    /** Generates a selective optional Building label using Datafaker. */
    private String generateDynamicBuilding() {
        return "Bldg " + FAKER.letterify("?").toUpperCase(Locale.ROOT) + FAKER.number().digits(2);
    }

    /** Generates a selective optional Floor value using Datafaker. */
    private String generateDynamicFloor() {
        return String.valueOf(FAKER.number().numberBetween(1, 9));
    }

    // ==================== Post-Test Safety Cleanup Hook ====================

    /**
     * Safety-net cleanup hook running before {@code Hooks.closeBrowser()}
     * (higher order runs first in Cucumber {@code @After}) so created QA bed
     * records are still deleted even if an assertion fails mid-scenario.
     */
    @After(value = "@BedManagement", order = 20000)
    public void cleanupCreatedBedIfRemaining() {
        if (pendingCleanupBedName != null && !pendingCleanupBedName.isEmpty() && driver != null) {
            try {
                BedMasterPage page = new BedMasterPage(driver);
                page.deleteBedAndVerifyRemoved(pendingCleanupBedName);
            } catch (Exception e) {
                System.out.println("Post-test bed cleanup warning for '" + pendingCleanupBedName + "': " + e.getMessage());
            } finally {
                pendingCleanupBedName = null;
            }
        }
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
        createBedPage().enterBedName(generateDynamicBedName());
    }

    @Then("Inline validation messages should clear on Create New Bed page")
    public void inline_validation_messages_should_clear_on_create_new_bed_page() {
        boolean cleared = createBedPage().waitForFormValidationErrorsToClear();
        Assert.assertTrue(cleared,
                "Expected inline validation errors to clear after filling required fields, but remaining errors were: "
                        + createBedPage().getVisibleFormValidationErrors());
    }

    // ==================== Create Room Modal (Dynamic Faker + Selective Optional Fields) ====================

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

    @When("User fills and submits a dynamically generated room in the Create Room modal with charge {string} and selective optional fields")
    public void user_fills_and_submits_a_dynamically_generated_room_in_the_create_room_modal(String charge) {
        createdRoomName = generateDynamicRoomName();
        createdRoomLocation = createBedPage().selectModalLocation(null);
        createdRoomType = createBedPage().selectModalRoomType(null);
        createBedPage().enterModalRoomCharge(charge);
        // Selective optional fields: populate Building and Floor only, leaving Wing blank
        createBedPage().enterModalBuilding(generateDynamicBuilding());
        createBedPage().enterModalFloor(generateDynamicFloor());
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

    // ==================== End-to-End Bed Creation, Partial Search, Clear & Cleanup ====================

    @When("User creates a new bed with a dynamically generated Bed Name")
    public void user_creates_a_new_bed_with_a_dynamically_generated_bed_name() {
        createNewBedPage = new CreateNewBedPage(driver);
        createNewBedPage.navigateToCreateNewBed();
        String existingLoc = createBedPage().getSelectedLocationText();
        createdBedLocation = existingLoc.isEmpty()
                ? createBedPage().selectFirstAvailableLocation()
                : existingLoc;
        createBedPage().selectFirstAvailableRoomType();
        createBedPage().selectFirstAvailableRoomName();

        createdBedName = generateDynamicBedName();
        createBedPage().enterBedName(createdBedName);

        boolean created = createBedPage().submitBedAndWaitForCreation();
        Assert.assertTrue(created,
                "Failed to create bed '" + createdBedName + "'. Validation errors: "
                        + createBedPage().getVisibleFormValidationErrors());
        pendingCleanupBedName = createdBedName;
        System.out.println("[BedManagement] Created bed='" + createdBedName + "' at location='" + createdBedLocation + "'");
    }

    @When("User navigates to the Bed Master page")
    public void user_navigates_to_the_bed_master_page() {
        bedMasterPage = new BedMasterPage(driver);
        bedMasterPage.navigateToBedMaster();
        Assert.assertTrue(bedMasterPage.isBedMasterPageLoaded(),
                "Bed Master page did not load. Current URL: " + getApplnUrl());
    }

    @When("User searches Bed Master using a partial substring of the created Bed Name")
    public void user_searches_bed_master_using_a_partial_substring_of_the_created_bed_name() {
        Assert.assertNotNull(createdBedName, "Expected createdBedName to be stored in scenario context.");
        String currentMasterLocation = masterPage().getSelectedLocationText();
        if (createdBedLocation != null && !createdBedLocation.isEmpty()
                && !currentMasterLocation.isEmpty()
                && !createdBedLocation.equalsIgnoreCase(currentMasterLocation)) {
            masterPage().selectLocation(createdBedLocation);
        }
        partialBedSearchQuery = createdBedName.substring(0, Math.min(3, createdBedName.length()));
        System.out.println("[BedManagement] Searching Bed Master with partial Bed Name='" + partialBedSearchQuery
                + "' at location='" + masterPage().getSelectedLocationText() + "'");
        // Selective filter: enter only the partial Bed Name substring, leaving optional filters blank
        masterPage().enterBedName(partialBedSearchQuery);
        masterPage().clickSearch();
    }

    @Then("Created bed should appear in the Bed Master partial search results")
    public void created_bed_should_appear_in_the_bed_master_partial_search_results() {
        boolean found = masterPage().waitForBedPresentInTable(createdBedName);
        Assert.assertTrue(found,
                "Expected created bed '" + createdBedName + "' to appear when searching by partial substring '"
                        + partialBedSearchQuery + "'. Actual rows: " + masterPage().getAllTableRowsText());

        String expectedLower = partialBedSearchQuery.trim().toLowerCase(Locale.ROOT);
        for (String rowText : masterPage().getAllTableRowsText()) {
            Assert.assertTrue(rowText.toLowerCase(Locale.ROOT).contains(expectedLower),
                    "Filtered Bed Master row did not match partial Bed Name filter '" + partialBedSearchQuery
                            + "'. Actual row: " + rowText);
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

    @When("User deletes the created bed from Bed Master and confirms deletion")
    public void user_deletes_the_created_bed_from_bed_master_and_confirms_deletion() {
        Assert.assertNotNull(createdBedName, "Expected createdBedName to be present for post-test cleanup.");
        boolean removed = masterPage().deleteBedAndVerifyRemoved(createdBedName);
        Assert.assertTrue(removed,
                "Expected created bed '" + createdBedName + "' to be deleted after confirming deletion prompt.");
        pendingCleanupBedName = null;
    }

    @Then("Deleted bed should be removed from the Bed Master table")
    public void deleted_bed_should_be_removed_from_the_bed_master_table() {
        Assert.assertFalse(masterPage().isBedPresentInTable(createdBedName),
                "Deleted test bed '" + createdBedName + "' is still visible in the Bed Master table.");
    }
}
