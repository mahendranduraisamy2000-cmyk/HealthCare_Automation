package com.egypt.step;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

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
 * <p>Covers regression scenarios {@code @BM001}–{@code @BM004} and
 * {@code @BM006}–{@code @BM012} (with {@code @BM005} parked). Uses {@link Faker}
 * for unique runtime Bed Names, Room Names, and selective optional fields, and
 * tracks all dynamically created beds/rooms for reliable post-test cleanup.</p>
 */
public class TC021_BedManagement_StepDefination extends BaseClass {

    private static final Faker FAKER = new Faker(Locale.ENGLISH);
    private static final Pattern ROOM_CHARGE_FORMAT = Pattern.compile("^EGP\\s+\\d[\\d,]*\\.\\d{2}$");

    private CreateNewBedPage createNewBedPage;
    private BedMasterPage bedMasterPage;

    // Scenario-scoped context
    private String pageSessionToken;
    private String initialRoomChargeText;
    private String createdRoomName;
    private String createdRoomLocation;
    private String createdRoomType;
    private String unsavedRoomName;
    private String duplicateRoomName;
    private String createdBedLocation;
    private String createdBedRoomType;
    private String createdBedRoomName;
    private String createdBedName;
    private String partialBedSearchQuery;
    private String singleCharSearchQuery;

    // Boundary test context (@BM009 & @BM011)
    private String boundaryBedNameInput;
    private String boundaryBedNameActualInField;
    private boolean boundaryInputWasTruncated;
    private boolean boundarySubmitSucceeded;
    private boolean boundarySubmitRejected;
    private String modalChargeValueBeforeSubmit;
    private String modalChargeInputDebugInfo;

    // Multi-record post-test cleanup tracking
    private final List<String> pendingCleanupBedNames = new ArrayList<>();
    private final List<String> createdRoomNamesForTracking = new ArrayList<>();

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

    private void registerBedForCleanup(String bedName) {
        if (bedName != null && !bedName.trim().isEmpty() && !pendingCleanupBedNames.contains(bedName)) {
            pendingCleanupBedNames.add(bedName);
        }
    }

    private void markBedCleanedUp(String bedName) {
        pendingCleanupBedNames.remove(bedName);
    }

    private void trackCreatedRoom(String roomName) {
        if (roomName != null && !roomName.trim().isEmpty() && !createdRoomNamesForTracking.contains(roomName)) {
            createdRoomNamesForTracking.add(roomName);
        }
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

    /** Generates a unique alphanumeric string of exact requested length. */
    private String generateExactLengthBedName(int targetLength) {
        String prefix = "Bed" + targetLength + "_";
        String suffix = FAKER.number().digits(4);
        int fillLen = Math.max(0, targetLength - prefix.length() - suffix.length());
        StringBuilder sb = new StringBuilder(prefix);
        while (sb.length() < prefix.length() + fillLen) {
            sb.append(FAKER.letterify("????").replaceAll("[^A-Za-z]", "X"));
        }
        String body = sb.substring(0, prefix.length() + fillLen);
        return (body + suffix).substring(0, targetLength);
    }

    // ==================== Post-Test Multi-Record Safety Cleanup Hook ====================

    /**
     * Safety-net cleanup hook running before {@code Hooks.closeBrowser()}
     * (higher order runs first in Cucumber {@code @After}) so all dynamically
     * created QA bed records in a scenario are deleted even if an assertion
     * fails mid-scenario.
     */
    @After(value = "@BedManagement", order = 20000)
    public void cleanupCreatedRecordsIfRemaining() {
        if (driver != null && !pendingCleanupBedNames.isEmpty()) {
            List<String> toDelete = new ArrayList<>(pendingCleanupBedNames);
            Collections.reverse(toDelete);
            BedMasterPage page = new BedMasterPage(driver);
            for (String bedName : toDelete) {
                try {
                    // Close any open modal blocking navigation before deleting
                    if (createNewBedPage != null && createNewBedPage.isCreateRoomModalOpen()) {
                        createNewBedPage.clickModalCancel();
                    }
                    boolean removed = page.deleteBedAndVerifyRemoved(bedName);
                    System.out.println("[BedManagement Cleanup] Bed '" + bedName + "' removed=" + removed);
                } catch (Exception e) {
                    System.out.println("[BedManagement Cleanup] Warning deleting bed '" + bedName + "': " + e.getMessage());
                }
            }
            pendingCleanupBedNames.clear();
        }
        if (!createdRoomNamesForTracking.isEmpty()) {
            System.out.println("[BedManagement Cleanup] Created test rooms during scenario (no Room delete UI in Bed Master): "
                    + createdRoomNamesForTracking);
            createdRoomNamesForTracking.clear();
        }
    }

    // ==================== Create New Bed - Navigation & Initial UI State (@BM001) ====================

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

    // ==================== Create New Bed - Inline Validation (@BM002) ====================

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

    // ==================== Create Room Modal (@BM003) ====================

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
        trackCreatedRoom(createdRoomName);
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

    // ==================== End-to-End Bed Creation, Partial Search, Clear & Cleanup (@BM004) ====================

    @When("User creates a new bed with a dynamically generated Bed Name")
    public void user_creates_a_new_bed_with_a_dynamically_generated_bed_name() {
        createNewBedPage = new CreateNewBedPage(driver);
        createNewBedPage.navigateToCreateNewBed();
        String existingLoc = createBedPage().getSelectedLocationText();
        createdBedLocation = existingLoc.isEmpty()
                ? createBedPage().selectFirstAvailableLocation()
                : existingLoc;
        createdBedRoomType = createBedPage().selectFirstAvailableRoomType();
        createdBedRoomName = createBedPage().selectFirstAvailableRoomName();

        createdBedName = generateDynamicBedName();
        createBedPage().enterBedName(createdBedName);

        boolean created = createBedPage().submitBedAndWaitForCreation();
        Assert.assertTrue(created,
                "Failed to create bed '" + createdBedName + "'. Validation errors: "
                        + createBedPage().getVisibleFormValidationErrors());
        registerBedForCleanup(createdBedName);
        System.out.println("[BedManagement] Created bed='" + createdBedName + "' at location='"
                + createdBedLocation + "', roomType='" + createdBedRoomType + "', room='" + createdBedRoomName + "'");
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
        markBedCleanedUp(createdBedName);
    }

    @Then("Deleted bed should be removed from the Bed Master table")
    public void deleted_bed_should_be_removed_from_the_bed_master_table() {
        Assert.assertFalse(masterPage().isBedPresentInTable(createdBedName),
                "Deleted test bed '" + createdBedName + "' is still visible in the Bed Master table.");
    }

    // ==================== @BM006: Dynamic Room Metadata Update & Cancel Back to Bed Master ====================

    @When("User selects Location, Room Type, and Room Name on Create New Bed page")
    public void user_selects_location_room_type_and_room_name_on_create_new_bed_page() {
        initialRoomChargeText = createBedPage().getRoomChargeText();
        String existingLoc = createBedPage().getSelectedLocationText();
        if (existingLoc.isEmpty()) {
            createBedPage().selectFirstAvailableLocation();
        }
        createBedPage().selectFirstAvailableRoomType();
        createBedPage().selectFirstAvailableRoomName();
    }

    @Then("Building, Wing, Floor, and Room Charge should update dynamically on Create New Bed page")
    public void building_wing_floor_and_room_charge_should_update_dynamically_on_create_new_bed_page() {
        boolean updated = createBedPage().waitForRoomDetailsPopulated(initialRoomChargeText);
        String building = createBedPage().getBuildingValue();
        String wing = createBedPage().getWingValue();
        String floor = createBedPage().getFloorValue();
        String charge = createBedPage().getRoomChargeText();

        Assert.assertTrue(updated,
                "Expected Building, Wing, Floor, or Room Charge to update dynamically after selecting a Room. "
                        + "Building='" + building + "', Wing='" + wing + "', Floor='" + floor
                        + "', Charge='" + charge + "' (initial='" + initialRoomChargeText + "').");
        Assert.assertTrue(ROOM_CHARGE_FORMAT.matcher(charge).matches(),
                "Expected Room Charge to match 'EGP X.XX' format after room selection, but was: '" + charge + "'");
        Assert.assertTrue(createBedPage().isBuildingReadOnly()
                        && createBedPage().isWingReadOnly()
                        && createBedPage().isFloorReadOnly(),
                "Building, Wing, and Floor should remain read-only after room details auto-populate.");
    }

    @When("User clicks Cancel on Create New Bed page")
    public void user_clicks_cancel_on_create_new_bed_page() {
        createBedPage().clickCancel();
    }

    @Then("User should navigate back to the Bed Master page")
    public void user_should_navigate_back_to_the_bed_master_page() {
        bedMasterPage = new BedMasterPage(driver);
        bedMasterPage.waitForBedMasterReady();
        Assert.assertTrue(bedMasterPage.isBedMasterPageLoaded(),
                "Expected Cancel on Create New Bed to navigate back to Bed Master. Current URL: " + getApplnUrl());
    }

    // ==================== @BM007: Single-Field Missing/Empty Negative Validation ====================

    @When("User submits Create New Bed with missing field {string}")
    public void user_submits_create_new_bed_with_missing_field(String missingField) {
        switch (missingField) {
            case "Location":
                boolean cleared = createBedPage().clearLocationIfSelected();
                Assert.assertTrue(cleared,
                        "Location dropdown on Create New Bed could not be cleared to test missing Location validation.");
                createBedPage().enterBedName(generateDynamicBedName());
                break;
            case "Room Type":
                if (createBedPage().getSelectedLocationText().isEmpty()) {
                    createBedPage().selectFirstAvailableLocation();
                }
                createBedPage().enterBedName(generateDynamicBedName());
                break;
            case "Room Name":
                if (createBedPage().getSelectedLocationText().isEmpty()) {
                    createBedPage().selectFirstAvailableLocation();
                }
                createBedPage().selectFirstAvailableRoomType();
                createBedPage().enterBedName(generateDynamicBedName());
                break;
            case "Bed Name (blank)":
                if (createBedPage().getSelectedLocationText().isEmpty()) {
                    createBedPage().selectFirstAvailableLocation();
                }
                createBedPage().selectFirstAvailableRoomType();
                createBedPage().selectFirstAvailableRoomName();
                createBedPage().enterBedNameRaw("");
                break;
            case "Bed Name (whitespace)":
                if (createBedPage().getSelectedLocationText().isEmpty()) {
                    createBedPage().selectFirstAvailableLocation();
                }
                createBedPage().selectFirstAvailableRoomType();
                createBedPage().selectFirstAvailableRoomName();
                createBedPage().enterBedNameRaw("   ");
                break;
            default:
                throw new IllegalArgumentException("Unsupported missingField case: " + missingField);
        }
        createBedPage().clickCreateBed();
    }

    @Then("Create New Bed submission should be blocked by validation for {string}")
    public void create_new_bed_submission_should_be_blocked_by_validation_for(String missingField) {
        boolean rejected = createBedPage().waitForCreateBedRejection();
        Assert.assertTrue(rejected,
                "Expected Create New Bed submission to be rejected when '" + missingField
                        + "' is missing/empty. Form errors=" + createBedPage().getVisibleFormValidationErrors()
                        + ", toast='" + createBedPage().getVisibleToastTextNow() + "', URL=" + getApplnUrl());
        Assert.assertTrue(createBedPage().isCreateNewBedFormLoaded(),
                "Expected user to remain on Create New Bed page when '" + missingField + "' is missing/empty.");
    }

    // ==================== @BM008: Duplicate Bed Name Rejection ====================

    @When("User attempts to create a duplicate bed with the same Bed Name in the same Room and Location")
    public void user_attempts_to_create_a_duplicate_bed_with_the_same_bed_name_in_the_same_room_and_location() {
        Assert.assertNotNull(createdBedName, "Expected an existing createdBedName from the first bed creation.");
        createNewBedPage = new CreateNewBedPage(driver);
        createNewBedPage.navigateToCreateNewBed();
        if (createdBedLocation != null && !createdBedLocation.isEmpty()
                && !createdBedLocation.equalsIgnoreCase(createBedPage().getSelectedLocationText())) {
            createBedPage().selectLocation(createdBedLocation);
        }
        createBedPage().selectRoomType(createdBedRoomType);
        createBedPage().selectRoomName(createdBedRoomName);
        createBedPage().enterBedName(createdBedName);
        createBedPage().clickCreateBed();
    }

    @Then("Duplicate bed creation should be rejected on Create New Bed page")
    public void duplicate_bed_creation_should_be_rejected_on_create_new_bed_page() {
        boolean rejected = createBedPage().waitForCreateBedRejection();
        Assert.assertTrue(rejected,
                "Expected duplicate Bed Name '" + createdBedName + "' in Room '" + createdBedRoomName
                        + "' to be rejected, but no duplicate error or validation message appeared. Toast='"
                        + createBedPage().getVisibleToastTextNow() + "', URL=" + getApplnUrl());
        Assert.assertTrue(createBedPage().isCreateNewBedFormLoaded(),
                "Expected user to remain on Create New Bed page after duplicate bed submission.");
    }

    // ==================== @BM009: Bed Name Boundaries & Special Characters ====================

    @When("User submits a bed with {string} Bed Name boundary case on Create New Bed page")
    public void user_submits_a_bed_with_bed_name_boundary_case_on_create_new_bed_page(String boundaryCase) {
        boundaryInputWasTruncated = false;
        boundarySubmitSucceeded = false;
        boundarySubmitRejected = false;

        String existingLoc = createBedPage().getSelectedLocationText();
        createdBedLocation = existingLoc.isEmpty()
                ? createBedPage().selectFirstAvailableLocation()
                : existingLoc;
        createdBedRoomType = createBedPage().selectFirstAvailableRoomType();
        createdBedRoomName = createBedPage().selectFirstAvailableRoomName();

        switch (boundaryCase) {
            case "1-char":
                boundaryBedNameInput = FAKER.letterify("?").toUpperCase(Locale.ROOT);
                break;
            case "special-chars":
                boundaryBedNameInput = "CR-27/B_" + FAKER.number().digits(2);
                break;
            case "50-char":
                boundaryBedNameInput = generateExactLengthBedName(50);
                break;
            case "51-char":
                boundaryBedNameInput = generateExactLengthBedName(51);
                break;
            default:
                throw new IllegalArgumentException("Unsupported Bed Name boundary case: " + boundaryCase);
        }

        createBedPage().enterBedNameRaw(boundaryBedNameInput);
        boundaryBedNameActualInField = createBedPage().getBedNameRawValue();

        if ("51-char".equals(boundaryCase)) {
            if (boundaryBedNameActualInField.length() <= 50) {
                boundaryInputWasTruncated = true;
                return;
            }
            createBedPage().clickCreateBed();
            boundarySubmitRejected = createBedPage().waitForCreateBedRejection();
            if (!boundarySubmitRejected) {
                // App accepted an over-limit bed name — register for cleanup before assertion fails
                registerBedForCleanup(boundaryBedNameActualInField);
            }
        } else {
            boundarySubmitSucceeded = createBedPage().submitBedAndWaitForCreation();
            if (boundarySubmitSucceeded) {
                registerBedForCleanup(boundaryBedNameActualInField);
            }
        }
    }

    @Then("Bed Name boundary outcome should be {string} for {string}")
    public void bed_name_boundary_outcome_should_be_for(String expectedOutcome, String boundaryCase) {
        if ("accepted".equalsIgnoreCase(expectedOutcome)) {
            Assert.assertEquals(boundaryBedNameActualInField, boundaryBedNameInput,
                    "Bed Name input unexpectedly altered/truncated valid '" + boundaryCase + "' value.");
            Assert.assertTrue(boundarySubmitSucceeded,
                    "Expected valid '" + boundaryCase + "' Bed Name '" + boundaryBedNameInput
                            + "' to be accepted. Validation errors=" + createBedPage().getVisibleFormValidationErrors()
                            + ", toast='" + createBedPage().getVisibleToastTextNow() + "'");
        } else if ("rejected_or_truncated".equalsIgnoreCase(expectedOutcome)) {
            Assert.assertTrue(boundaryInputWasTruncated || boundarySubmitRejected,
                    "Expected over-limit '" + boundaryCase + "' Bed Name (length="
                            + boundaryBedNameActualInField.length()
                            + ") to be truncated to <= 50 chars or rejected on submit, but it was accepted.");
        } else {
            throw new IllegalArgumentException("Unsupported expectedOutcome: " + expectedOutcome);
        }
    }

    // ==================== @BM010: Create Room Modal Cancel Discard & Duplicate Room Rejection ====================

    @When("User enters an unsaved dynamic room in the Create Room modal and clicks Cancel")
    public void user_enters_an_unsaved_dynamic_room_in_the_create_room_modal_and_clicks_cancel() {
        createBedPage().openCreateRoomModalFromRoomNameDropdown();
        unsavedRoomName = generateDynamicRoomName();
        createBedPage().selectModalLocation(null);
        createBedPage().selectModalRoomType(null);
        createBedPage().enterModalRoomCharge("300");
        createBedPage().enterModalBuilding(generateDynamicBuilding());
        createBedPage().enterModalRoomName(unsavedRoomName);
        createBedPage().clickModalCancel();
    }

    @Then("Canceled room should not appear in the Room Name dropdown options")
    public void canceled_room_should_not_appear_in_the_room_name_dropdown_options() {
        Assert.assertFalse(createBedPage().isCreateRoomModalOpen(),
                "Expected Create Room modal to close after clicking Cancel.");
        boolean present = createBedPage().isRoomPresentInRoomNameDropdownNow(unsavedRoomName);
        Assert.assertFalse(present,
                "Unsaved/canceled room '" + unsavedRoomName + "' unexpectedly appeared in Room Name dropdown options.");
    }

    @When("User creates a dynamic room in the Create Room modal and attempts to create a duplicate with the same Room Name")
    public void user_creates_a_dynamic_room_and_attempts_duplicate_in_modal() {
        duplicateRoomName = generateDynamicRoomName();

        // 1. Create and save initial room
        createBedPage().openCreateRoomModalFromRoomNameDropdown();
        String modalLoc = createBedPage().selectModalLocation(null);
        String modalType = createBedPage().selectModalRoomType(null);
        createBedPage().enterModalRoomCharge("350");
        createBedPage().enterModalBuilding(generateDynamicBuilding());
        createBedPage().enterModalRoomName(duplicateRoomName);
        createBedPage().clickModalCreateRoomSubmit();
        Assert.assertTrue(createBedPage().waitForCreateRoomModalToClose(),
                "Initial room '" + duplicateRoomName + "' failed to save before duplicate check.");
        trackCreatedRoom(duplicateRoomName);

        // 2. Reopen modal and attempt to save the exact same Room Name in the same Location & Room Type
        createBedPage().openCreateRoomModalFromRoomNameDropdown();
        createBedPage().selectModalLocation(modalLoc);
        createBedPage().selectModalRoomType(modalType);
        createBedPage().enterModalRoomCharge("350");
        createBedPage().enterModalBuilding(generateDynamicBuilding());
        createBedPage().enterModalRoomName(duplicateRoomName);
        createBedPage().clickModalSaveRoomButtonOnly();
    }

    @Then("Duplicate room creation should be rejected in the Create Room modal")
    public void duplicate_room_creation_should_be_rejected_in_the_create_room_modal() {
        boolean rejected = createBedPage().waitForModalRejection();
        String errors = createBedPage().getModalValidationErrors().toString();
        String toast = createBedPage().getVisibleToastTextNow();
        if (createBedPage().isCreateRoomModalOpen()) {
            createBedPage().clickModalCancel();
        }
        Assert.assertTrue(rejected,
                "Expected duplicate Room Name '" + duplicateRoomName
                        + "' to be rejected inside Create Room modal. Modal errors=" + errors + ", toast='" + toast + "'");
    }

    // ==================== @BM011: Create Room Modal Room Charge Boundaries ====================

    @When("User submits the Create Room modal with Room Charge {string}")
    public void user_submits_the_create_room_modal_with_room_charge(String chargeValue) {
        createBedPage().openCreateRoomModalFromRoomNameDropdown();
        createBedPage().selectModalLocation(null);
        createBedPage().selectModalRoomType(null);
        createBedPage().enterModalRoomChargeRaw(chargeValue);
        // Capture field value and DOM attributes BEFORE clicking Save Room (while modal is still open)
        modalChargeValueBeforeSubmit = createBedPage().getModalRoomChargeValue();
        modalChargeInputDebugInfo = createBedPage().getModalRoomChargeInputDebugInfo();
        System.out.println("[BM011] Typed Room Charge='" + chargeValue + "' -> pre-submit state: " + modalChargeInputDebugInfo);
        createBedPage().enterModalBuilding(generateDynamicBuilding());
        createdRoomName = generateDynamicRoomName();
        createBedPage().enterModalRoomName(createdRoomName);
        createBedPage().clickModalSaveRoomButtonOnly();
    }

    @Then("Create Room modal Room Charge {string} should be {string}")
    public void create_room_modal_room_charge_should_be(String chargeValue, String expectedOutcome) {
        if ("rejected".equalsIgnoreCase(expectedOutcome)) {
            boolean rejected = createBedPage().waitForModalRejection();
            String errors = createBedPage().getModalValidationErrors().toString();
            String toast = createBedPage().getVisibleToastTextNow();
            if (createBedPage().isCreateRoomModalOpen()) {
                createBedPage().clickModalCancel();
            }
            if (!rejected) {
                String behaviorDetail;
                if (modalChargeValueBeforeSubmit == null || modalChargeValueBeforeSubmit.isEmpty()) {
                    behaviorDetail = "Room Charge input masked/cleared '" + chargeValue
                            + "' to blank ('') before submit, and modal still allowed saving an empty Room Charge "
                            + "(missing required-field validation on Room Charge).";
                } else if (!modalChargeValueBeforeSubmit.equals(chargeValue)) {
                    behaviorDetail = "Room Charge input normalized/masked '" + chargeValue
                            + "' to '" + modalChargeValueBeforeSubmit
                            + "' before submit, and modal closed/saved without rejecting the invalid input.";
                } else {
                    behaviorDetail = "Room Charge input retained '" + modalChargeValueBeforeSubmit
                            + "' and modal closed/saved without validation error.";
                }
                Assert.fail("Expected invalid Room Charge '" + chargeValue + "' to be rejected in Create Room modal. "
                        + behaviorDetail + " Pre-submit DOM=[" + modalChargeInputDebugInfo
                        + "], modalErrors=" + errors + ", toast='" + toast + "'");
            }
        } else if ("accepted".equalsIgnoreCase(expectedOutcome)) {
            boolean closed = createBedPage().waitForCreateRoomModalToClose();
            if (!closed && createBedPage().isCreateRoomModalOpen()) {
                String errors = createBedPage().getModalValidationErrors().toString();
                String toast = createBedPage().getVisibleToastTextNow();
                createBedPage().clickModalCancel();
                Assert.fail("Expected Room Charge '" + chargeValue + "' (pre-submit='" + modalChargeValueBeforeSubmit
                        + "') to be accepted and close modal. Errors=" + errors + ", toast='" + toast + "'");
            }
            trackCreatedRoom(createdRoomName);
        } else {
            throw new IllegalArgumentException("Unsupported expectedOutcome for Room Charge: " + expectedOutcome);
        }
    }

    // ==================== @BM012: Bed Master 1-Char Search, Empty State, Clear & Room Type Labels ====================

    @When("User searches Bed Master with a single-character Bed Name filter")
    public void user_searches_bed_master_with_a_single_character_bed_name_filter() {
        List<String> existingBeds = masterPage().getColumnValuesByHeader("Bed Name");
        if (!existingBeds.isEmpty() && !existingBeds.get(0).isEmpty()) {
            singleCharSearchQuery = existingBeds.get(0).substring(0, 1);
        } else {
            singleCharSearchQuery = "B";
        }
        masterPage().enterBedName(singleCharSearchQuery);
        masterPage().clickSearch();
    }

    @Then("Bed Master should handle the single-character search cleanly")
    public void bed_master_should_handle_the_single_character_search_cleanly() {
        Assert.assertFalse(masterPage().isErrorAlertDisplayed(),
                "Unexpected error alert shown on Bed Master during 1-character search '" + singleCharSearchQuery + "'.");
        List<String> rows = masterPage().getAllTableRowsText();
        if (rows.isEmpty()) {
            Assert.assertTrue(masterPage().isEmptyStateDisplayed() || masterPage().getResultRowCount() == 0,
                    "Expected empty state when 1-character search '" + singleCharSearchQuery + "' matches no rows.");
        } else {
            String target = singleCharSearchQuery.toLowerCase(Locale.ROOT);
            for (String rowText : rows) {
                Assert.assertTrue(rowText.toLowerCase(Locale.ROOT).contains(target),
                        "Row returned for 1-character search '" + singleCharSearchQuery
                                + "' did not contain the search character: " + rowText);
            }
        }
    }

    @When("User searches Bed Master for non-existent Bed Name {string}")
    public void user_searches_bed_master_for_non_existent_bed_name(String nonExistentBedName) {
        masterPage().enterBedName(nonExistentBedName);
        masterPage().clickSearch();
    }

    @Then("Bed Master should display an empty or no-results state")
    public void bed_master_should_display_an_empty_or_no_results_state() {
        boolean empty = masterPage().waitForEmptySearchResults();
        Assert.assertTrue(empty && (masterPage().getResultRowCount() == 0 || masterPage().isEmptyStateDisplayed()),
                "Expected empty/no-results table state for non-existent Bed Name search, but found "
                        + masterPage().getResultRowCount() + " rows.");
    }

    @Then("Bed Master Room Type column should display human-readable labels instead of raw internal codes")
    public void bed_master_room_type_column_should_display_human_readable_labels_instead_of_raw_internal_codes() {
        Assert.assertTrue(masterPage().waitForTableRowsLoaded(),
                "Expected Bed Master table rows to reload after Clear before verifying Room Type labels.");
        int roomTypeColIdx = masterPage().getColumnIndexByHeader("Room Type");
        Assert.assertTrue(roomTypeColIdx >= 0,
                "Could not locate 'ROOM TYPE' column header in Bed Master results table.");

        List<String> roomTypeValues = masterPage().getColumnValuesByHeader("Room Type");
        Assert.assertFalse(roomTypeValues.isEmpty(),
                "Expected at least one Room Type value in Bed Master results table.");

        List<String> rawCodes = BedMasterPage.findRawRoomTypeCodes(roomTypeValues);
        Assert.assertTrue(rawCodes.isEmpty(),
                "Bed Master ROOM TYPE column displayed raw internal codes instead of human-readable labels: " + rawCodes);
    }
}
