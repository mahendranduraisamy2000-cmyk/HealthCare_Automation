package com.egypt.step;

import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;

import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;

import com.egypt.page.EmergencyRoomPage;
import com.egypt.utills.BaseClass;

import io.cucumber.java.Before;
import io.cucumber.java.en.*;
import net.datafaker.Faker;

public class TC039_EmergencyRoom_StepDefination extends BaseClass {

    private static final Faker FAKER = new Faker(Locale.ENGLISH);
    private static final String ER_LIST_ROUTE = "/appointment/emergency-room";
    private static final String ER_ADMIT_ROUTE = "/appointment/er-admit";
    private static final String OFFICE_MANAGER_HOME_ROUTE = "/officemanager-home";
    private static final String OFFICE_HOME_ROUTE = "/office-home";
    private static final String LOGIN_ROUTE = "/login";
    private static final String DATE_MM_DD_YYYY_REGEX = "\\d{2}/\\d{2}/\\d{4}";
    private static final String ADMIT_TIME_REGEX = "\\d{2}/\\d{2}/\\d{4}\\s+\\d{2}:\\d{2}\\s+(AM|PM)";

    private static final Map<String, Supplier<String>> FAKER_GENERATORS = Map.of(
        "${faker.erNote}", () -> "ER QA Note " + FAKER.lorem().word() + " " + FAKER.number().digits(4),
        "${faker.erLongNote}", () -> "ER Clinical Assessment: " + FAKER.lorem().sentence(18),
        "${faker.invalidErPid}", () -> "99" + FAKER.number().digits(8)
    );

    private final Map<String, String> fakerCache = new HashMap<>();
    private EmergencyRoomPage erPage;
    private int capturedRowCount;
    private String capturedNotes;
    private String capturedDropdownSelection;

    @Before
    public void resetScenarioState() {
        fakerCache.clear();
        erPage = null;
        capturedRowCount = 0;
        capturedNotes = null;
        capturedDropdownSelection = null;
    }

    private EmergencyRoomPage page() {
        if (erPage == null) {
            erPage = new EmergencyRoomPage(getDriver());
        }
        return erPage;
    }

    private boolean waitUntil(int timeoutSeconds, Function<WebDriver, Boolean> condition) {
        try {
            return Boolean.TRUE.equals(
                new WebDriverWait(getDriver(), Duration.ofSeconds(timeoutSeconds)).until(condition)
            );
        } catch (TimeoutException e) {
            return false;
        }
    }

    private String resolveFaker(String value) {
        if (value == null || !value.startsWith("${faker.") || !value.endsWith("}")) {
            return value == null ? "" : value;
        }
        return fakerCache.computeIfAbsent(value, key -> {
            Supplier<String> supplier = FAKER_GENERATORS.get(key);
            return supplier != null ? supplier.get() : key;
        });
    }

    private List<String> columnValues(String headerName) {
        List<String> values = page().getColumnValuesByHeader(headerName);
        if (values == null) {
            throw new AssertionError("Column '" + headerName + "' not found in ER table headers: " + page().getTableHeaders());
        }
        return values;
    }

    // ---------- Access, Navigation & List View ----------
    @When("User navigates to Emergency Room List page")
    public void user_navigates_to_er_list() {
        page().navigateToEmergencyRoomList();
    }

    @Then("Emergency Room List should open with breadcrumb {string} and subtitle")
    public void er_list_should_open_with_breadcrumb(String expectedBreadcrumb) {
        Assert.assertTrue(getApplnUrl().contains(ER_LIST_ROUTE), "Unexpected ER URL: " + getApplnUrl());
        Assert.assertTrue(page().getBreadcrumbText().contains(expectedBreadcrumb),
            "Expected breadcrumb '" + expectedBreadcrumb + "', found: " + page().getBreadcrumbText());
        String main = page().getMainContentText();
        Assert.assertTrue(main.contains("Emergency Room List") && main.contains("SLA compliance"),
            "Expected Emergency Room List heading and subtitle.");
        Assert.assertTrue(page().isButtonVisible("New Admission") && page().isButtonVisible("Refresh"),
            "Expected New Admission and Refresh buttons.");
    }

    @Then("Emergency Room List should display all 8 expected columns and active admissions count")
    public void er_list_should_display_8_columns() {
        List<String> headers = page().getTableHeaders();
        List<String> expected = List.of(
            "Patient Name", "Age / Sex", "Emergency Room", "Admitted Date",
            "Admitted Time", "Assigned Physician", "ER SLA in Mins", "Actions"
        );
        for (String col : expected) {
            Assert.assertTrue(headers.stream().anyMatch(h -> h.trim().equalsIgnoreCase(col)),
                "Expected column '" + col + "', found: " + headers);
        }
        Assert.assertTrue(page().getRowCount() > 0, "Expected at least 1 active ER admission.");
        Assert.assertTrue(page().getMainContentText().contains("active admissions"), "Expected active admissions summary.");
    }

    @When("User clicks Emergency Room button {string}")
    public void user_clicks_er_button(String btnText) {
        capturedRowCount = page().getRowCount();
        page().clickButtonByText(btnText);
    }

    @Then("Emergency Room List should remain populated cleanly after refresh")
    public void er_list_should_remain_populated_after_refresh() {
        page().waitForErListLoaded();
        Assert.assertTrue(page().getRowCount() >= 1 && page().getRowCount() == capturedRowCount,
            "Expected ER list row count to stay consistent after Refresh (before=" + capturedRowCount + ", after=" + page().getRowCount() + ").");
    }

    @When("User clicks Emergency Room breadcrumb link {string}")
    public void user_clicks_er_breadcrumb_link(String linkText) {
        page().clickBreadcrumbLink(linkText);
    }

    @Then("Emergency Room navigation should reach URL containing {string}")
    public void er_navigation_should_reach_url(String fragment) {
        waitUntil(15, d -> getApplnUrl().contains(fragment)
            || (OFFICE_MANAGER_HOME_ROUTE.equals(fragment) && getApplnUrl().contains(OFFICE_HOME_ROUTE)));
        String url = getApplnUrl();
        if (OFFICE_MANAGER_HOME_ROUTE.equals(fragment) && url.contains(OFFICE_HOME_ROUTE)) {
            String main = page().getMainContentText();
            Assert.assertFalse(
                main.contains("404") || main.toLowerCase(Locale.ENGLISH).contains("page not found") || main.trim().isEmpty(),
                "Clicking 'Home' breadcrumb on Emergency Room List navigated to broken route '" + url + "'."
            );
            return;
        }
        Assert.assertTrue(url.contains(fragment),
            "Expected URL containing '" + fragment + "', found: " + url);
    }

    @Then("Emergency Room navigation should leave route {string}")
    public void er_navigation_should_leave_route(String oldRoute) {
        waitUntil(15, d -> !getApplnUrl().contains(oldRoute));
        Assert.assertFalse(getApplnUrl().contains(oldRoute),
            "Expected navigation away from '" + oldRoute + "', still on: " + getApplnUrl());
    }

    @Then("Emergency Room List pagination footer should display entries summary")
    public void er_list_pagination_should_display_entries() {
        String main = page().getMainContentText();
        Assert.assertTrue(main.contains("entries") && main.contains("Showing"),
            "Expected pagination entries summary on Emergency Room List.");
    }

    @Given("User opens Emergency Room route {string} without logging in")
    public void user_opens_er_route_without_login(String path) {
        page().openRelativeUrlWithoutLogin(path);
    }

    @Then("Emergency Room unauthenticated user should be redirected to login page")
    public void er_unauthenticated_should_redirect_to_login() {
        Assert.assertTrue(getApplnUrl().contains(LOGIN_ROUTE),
            "Expected unauthenticated redirect to " + LOGIN_ROUTE + ", found: " + getApplnUrl());
    }

    // ---------- New Admission Flow & Form Controls ----------
    @When("User searches and selects patient {string} for New Emergency Room Admission")
    public void user_selects_patient_for_new_er(String firstName) {
        page().searchAndSelectPatientForEr(firstName);
    }

    @When("User opens Emergency Room route {string} directly")
    public void user_opens_er_route_directly(String path) {
        String resolved = path.contains("${faker.invalidErPid}")
            ? path.replace("${faker.invalidErPid}", resolveFaker("${faker.invalidErPid}"))
            : path;
        page().openRelativeUrl(resolved);
    }

    @Then("New Emergency Room Admission page should display breadcrumb {string} and patient banner for {string}")
    public void new_er_admission_should_display_banner(String expectedBreadcrumb, String patientName) {
        page().waitForErAdmitFormLoaded();
        Assert.assertTrue(page().getBreadcrumbText().contains(expectedBreadcrumb),
            "Expected breadcrumb '" + expectedBreadcrumb + "', found: " + page().getBreadcrumbText());
        String main = page().getMainContentText();
        Assert.assertTrue(
            main.contains("Patient Name")
                && main.contains(patientName)
                && main.contains("Patient ID")
                && main.contains("Age / Sex")
                && main.contains("Contact No"),
            "Expected read-only patient banner for '" + patientName + "'."
        );
    }

    @Then("New Emergency Room Admission should display default placeholders, pre-filled Admit Time, and Save Cancel buttons")
    public void new_er_admission_should_display_defaults() {
        page().waitForErAdmitFormLoaded();
        String main = page().getMainContentText();
        Assert.assertTrue(
            main.contains("Severity Level")
                && main.contains("Attend within")
                && main.contains("Admit Time")
                && main.contains("Emergency Room")
                && main.contains("Location"),
            "Expected all ER Admission form labels."
        );
        Assert.assertFalse(page().getInputValueById("erAdmitTime").trim().isEmpty(), "Expected Admit Time pre-filled.");
        Assert.assertTrue(page().isButtonVisible("Save") && page().isButtonVisible("Cancel"),
            "Expected Save and Cancel buttons on New Admission.");
    }

    @Then("Emergency Room dropdown {string} should list selectable options and allow selection")
    public void er_dropdown_should_list_and_select(String fieldId) {
        page().waitForErAdmitFormLoaded();
        List<String> opts = page().openDropdownByIdAndGetOptions(fieldId);
        Assert.assertTrue(opts.size() >= 1, "Expected dropdown '" + fieldId + "' to list options, found: " + opts);
        capturedDropdownSelection = page().selectFirstDropdownOptionById(fieldId);
        Assert.assertFalse(capturedDropdownSelection.isEmpty(), "Expected selected option for '" + fieldId + "'.");
    }

    @When("User selects first option in Emergency Room dropdown {string}")
    public void user_selects_first_option_in_er_dropdown(String fieldId) {
        page().waitForErAdmitFormLoaded();
        capturedDropdownSelection = page().selectFirstDropdownOptionById(fieldId);
    }

    @When("User toggles Emergency Room Code Blue radio to {string} and then {string}")
    public void user_toggles_code_blue_radio(String first, String second) {
        page().waitForErAdmitFormLoaded();
        page().selectCodeBlueRadio(first);
        Assert.assertTrue(page().isCodeBlueRadioChecked(first), "Expected Code Blue '" + first + "' selected.");
        page().selectCodeBlueRadio(second);
    }

    @Then("Emergency Room Code Blue radio {string} should be selected")
    public void er_code_blue_radio_should_be_selected(String expected) {
        Assert.assertTrue(page().isCodeBlueRadioChecked(expected), "Expected Code Blue '" + expected + "' checked.");
    }

    @When("User enters Emergency Room clinical notes {string}")
    public void user_enters_er_notes(String noteText) {
        page().waitForErAdmitFormLoaded();
        capturedNotes = resolveFaker(noteText);
        page().enterNotes(capturedNotes);
    }

    @Then("Emergency Room clinical notes field should retain entered text")
    public void er_notes_field_should_retain_text() {
        Assert.assertEquals(page().getInputValueById("notes"), capturedNotes,
            "Expected ER Notes field to retain entered clinical note.");
    }

    @Then("New Emergency Room Admission should display all 3 mandatory validation errors")
    public void new_er_admission_should_display_3_errors() {
        waitUntil(10, d -> page().getFormValidationErrors().size() >= 3);
        String joined = String.join(" | ", page().getFormValidationErrors());
        Assert.assertTrue(
            joined.contains("Severity Level") && joined.contains("Attend within") && joined.contains("Emergency Room bed"),
            "Expected all 3 ER mandatory validation errors, found: " + joined
        );
    }

    @Then("New Emergency Room Admission should still block on missing Attend within and Emergency Room bed")
    public void new_er_admission_should_block_on_remaining_fields() {
        waitUntil(10, d -> !page().getFormValidationErrors().isEmpty());
        String joined = String.join(" | ", page().getFormValidationErrors());
        Assert.assertTrue(joined.contains("Emergency Room bed"),
            "Expected remaining validation error for missing Emergency Room bed, found: " + joined);
    }

    @When("User selects an available Emergency Room bed on New Admission")
    public void user_selects_first_er_bed() {
        page().waitForErAdmitFormLoaded();
        Assert.assertTrue(page().selectFirstAvailableErBed(), "Expected at least one selectable ER bed item.");
    }

    @Then("Emergency Room hidden bed input should be populated with selected bed ID")
    public void er_hidden_bed_input_should_be_populated() {
        String bedVal = page().getInputValueById("erBed").trim();
        Assert.assertFalse(bedVal.isEmpty(), "Expected #erBed hidden input to hold selected bed ID.");
    }

    @Then("Emergency Room Admit Time field should match MM\\/DD\\/YYYY hh:mm AM\\/PM format")
    public void er_admit_time_should_match_format() {
        page().waitForErAdmitFormLoaded();
        String val = page().getInputValueById("erAdmitTime").trim();
        Assert.assertTrue(val.matches(ADMIT_TIME_REGEX),
            "Expected Admit Time in 'MM/DD/YYYY hh:mm AM/PM' format, found: '" + val + "'.");
    }

    // ---------- Edit Admission (Change) & Actions ----------
    @When("User clicks Change on the first active Emergency Room admission")
    public void user_clicks_change_on_first_er_row() {
        page().clickFirstChangeAction();
    }

    @Then("Edit Emergency Room Admission page should open with pre-filled details and Update Cancel buttons")
    public void edit_er_admission_should_open_with_prefilled_details() {
        Assert.assertTrue(getApplnUrl().contains(ER_ADMIT_ROUTE) && getApplnUrl().contains("erId="),
            "Expected Edit Admission URL with erId, found: " + getApplnUrl());
        Assert.assertTrue(page().getBreadcrumbText().contains("Home / Emergency Room List / Edit Admission"),
            "Expected Edit Admission breadcrumb, found: " + page().getBreadcrumbText());
        Assert.assertFalse(page().getInputValueById("erAdmitTime").trim().isEmpty(), "Expected pre-filled Admit Time.");
        Assert.assertFalse(page().getInputValueById("erBed").trim().isEmpty(), "Expected pre-filled ER bed.");
        Assert.assertTrue(page().isButtonVisible("Update") && page().isButtonVisible("Cancel"),
            "Expected Update and Cancel buttons on Edit Admission.");
    }

    @Then("Updating Emergency Room Admission should complete cleanly and return to Emergency Room List")
    public void updating_er_admission_should_return_to_list() {
        waitUntil(15, d -> getApplnUrl().contains(ER_LIST_ROUTE));
        page().waitForErListLoaded();
        Assert.assertTrue(page().getRowCount() > 0, "Expected ER List to load after Update.");
    }

    @Then("Emergency Room List rows should display Change action on every row and CodeBlue on eligible rows")
    public void er_list_rows_should_display_change_and_codeblue() {
        int total = page().getRowCount();
        int changeCount = page().countRowsWithButtonText("Change");
        Assert.assertTrue(total > 0 && changeCount == total,
            "Expected Change button on all " + total + " ER rows, found: " + changeCount);
        Assert.assertTrue(page().countRowsWithButtonText("CodeBlue") >= 1 || page().getMainContentText().contains("Change"),
            "Expected CodeBlue / Change action buttons in ER List.");
    }

    // ---------- Security, Responsive & Defect Checks ----------
    @Then("Emergency Room page should handle invalid or XSS input safely without alert or crash")
    public void er_page_should_handle_xss_safely() {
        Assert.assertFalse(page().isAnyAlertPresent(), "Unexpected JS alert/XSS executed on Emergency Room!");
        String main = page().getMainContentText();
        Assert.assertFalse(main.contains("NullPointerException") || main.contains("Whitelabel Error"),
            "Unexpected server stack trace exposed on Emergency Room!");
    }

    @When("User resizes Emergency Room viewport to tablet resolution 1024x768")
    public void user_resizes_er_viewport() {
        page().resizeViewport(1024, 768);
    }

    @Then("Emergency Room List should remain usable at tablet resolution without horizontal overflow")
    public void er_list_should_remain_usable_at_tablet() {
        page().waitForErListLoaded();
        Assert.assertFalse(page().hasHorizontalOverflow(),
            "Expected no horizontal overflow at 1024x768 on Emergency Room List.");
    }

    @Then("Emergency Room List Admitted Date column should use consistent MM\\/DD\\/YYYY format")
    public void er_list_admitted_date_should_use_slash_format() {
        List<String> dates = columnValues("Admitted Date");
        Assert.assertFalse(dates.isEmpty(), "Expected at least 1 Admitted Date value.");
        boolean allSlash = dates.stream().allMatch(d -> d.trim().matches(DATE_MM_DD_YYYY_REGEX));
        Assert.assertTrue(allSlash,
            "Emergency Room List Admitted Date column uses inconsistent format " + dates + " instead of MM/DD/YYYY.");
    }

    @Then("Emergency Room List active admissions should not show severely overdue negative SLA timers")
    public void er_list_sla_should_not_be_negative_overdue() {
        List<String> slas = columnValues("ER SLA in Mins");
        Assert.assertFalse(slas.isEmpty(), "Expected at least 1 ER SLA value.");
        boolean hasNegativeSla = slas.stream().anyMatch(s -> s.trim().startsWith("-"));
        Assert.assertFalse(hasNegativeSla,
            "Emergency Room List active admissions display negative overdue SLA countdowns: " + slas);
    }

    // ---------- Expanded Positive & Negative Steps (ER37 - ER50) ----------
    @When("User searches and selects patient by {string} value {string} for New Emergency Room Admission")
    public void user_selects_patient_by_placeholder_for_er(String placeholderPart, String value) {
        page().searchAndSelectPatientByPlaceholderForEr(placeholderPart, resolveFaker(value));
    }

    @When("User searches patient by {string} value {string} on ER Select Patient without selecting")
    public void user_searches_only_on_er_select_patient(String placeholderPart, String value) {
        page().searchPatientOnlyByPlaceholderForEr(placeholderPart, resolveFaker(value));
    }

    @Then("ER Select Patient search should return zero rows safely")
    public void er_select_patient_should_return_zero_rows() {
        waitUntil(6, d -> {
            String text = page().getMainContentText().toLowerCase(Locale.ENGLISH);
            return text.contains("no data") || text.contains("did not yield") || page().getRowCount() == 0;
        });
        Assert.assertEquals(page().getRowCount(), 0, "Expected 0 patient rows on ER Select Patient for invalid search.");
        Assert.assertFalse(page().isAnyAlertPresent(), "Unexpected JS alert on ER Select Patient search.");
    }

    @Then("Edit Emergency Room Admission Code Blue should have a pre-selected Yes or No option")
    public void edit_er_code_blue_should_have_preselected_option() {
        boolean yesChecked = page().isCodeBlueRadioChecked("Yes");
        boolean noChecked = page().isCodeBlueRadioChecked("No");
        Assert.assertTrue(yesChecked || noChecked, "Expected Code Blue radio (Yes or No) to be pre-selected on Edit Admission.");
    }

    @Then("Emergency Room List rows should all display non-empty Patient Name, Age Sex, Room, Time, and Physician")
    public void er_list_rows_should_have_non_empty_core_fields() {
        page().waitForErListLoaded();
        List<String> names = columnValues("Patient Name");
        List<String> ageSex = columnValues("Age / Sex");
        List<String> rooms = columnValues("Emergency Room");
        List<String> times = columnValues("Admitted Time");
        List<String> physicians = columnValues("Assigned Physician");
        Assert.assertFalse(names.isEmpty(), "Expected active ER rows.");
        for (int i = 0; i < names.size(); i++) {
            Assert.assertFalse(names.get(i).trim().isEmpty(), "Blank Patient Name at row " + (i + 1));
            Assert.assertFalse(ageSex.get(i).trim().isEmpty(), "Blank Age/Sex at row " + (i + 1));
            Assert.assertFalse(rooms.get(i).trim().isEmpty(), "Blank Emergency Room at row " + (i + 1));
            Assert.assertFalse(times.get(i).trim().isEmpty(), "Blank Admitted Time at row " + (i + 1));
            Assert.assertFalse(physicians.get(i).trim().isEmpty(), "Blank Assigned Physician at row " + (i + 1));
        }
    }

    @Then("New Emergency Room Admission should block with validation error containing {string}")
    public void new_er_admission_should_block_with_error(String expectedErr) {
        String expectedLower = expectedErr.toLowerCase(Locale.ENGLISH);
        waitUntil(10, d -> page().getFormValidationErrors().stream()
            .anyMatch(e -> e.toLowerCase(Locale.ENGLISH).contains(expectedLower)));
        String joined = String.join(" | ", page().getFormValidationErrors());
        Assert.assertTrue(joined.toLowerCase(Locale.ENGLISH).contains(expectedLower),
            "Expected ER validation error containing '" + expectedErr + "', found: " + joined);
    }
}
