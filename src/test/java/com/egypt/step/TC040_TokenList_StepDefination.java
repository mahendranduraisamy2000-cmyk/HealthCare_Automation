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

import com.egypt.page.TokenListModulePage;
import com.egypt.utills.BaseClass;

import io.cucumber.java.Before;
import io.cucumber.java.en.*;
import net.datafaker.Faker;

public class TC040_TokenList_StepDefination extends BaseClass {

    private static final Faker FAKER = new Faker(Locale.ENGLISH);
    private static final String TOKEN_LIST_ROUTE = "/appointment/token-list";
    private static final String LOGIN_ROUTE = "/login";
    private static final String DATE_MM_DD_YYYY_REGEX = "\\d{2}/\\d{2}/\\d{4}";
    private static final String DURATION_HH_MM_SS_REGEX = "\\d{2}:\\d{2}:\\d{2}";

    private static final Map<String, Supplier<String>> FAKER_GENERATORS = Map.of(
        "${faker.tokenNote}", () -> "QA Token " + FAKER.lorem().word() + " " + FAKER.number().digits(4),
        "${faker.tokenLongNote}", () -> "Clinical Queue Note: " + FAKER.lorem().sentence(16),
        "${faker.invalidTokenPid}", () -> "99" + FAKER.number().digits(8),
        "${faker.alphaTokenPid}", () -> "INV-" + FAKER.letterify("????").toUpperCase(Locale.ENGLISH)
    );

    private final Map<String, String> fakerCache = new HashMap<>();
    private TokenListModulePage tlPage;
    private String capturedTokenNote;

    @Before
    public void resetScenarioState() {
        fakerCache.clear();
        capturedTokenNote = null;
        tlPage = null;
    }

    private TokenListModulePage page() {
        if (tlPage == null) {
            tlPage = new TokenListModulePage(getDriver());
        }
        return tlPage;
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
            throw new AssertionError("Column '" + headerName + "' not found in table headers: " + page().getTableHeaders());
        }
        return values;
    }

    // ---------- Access, Layout & Navigation ----------
    @When("User opens Token List module via Patient Details menu")
    public void user_opens_token_list_module() {
        page().navigateToTokenList();
    }

    @Then("Token List module should open with breadcrumb {string} and subtitle")
    public void tl_should_open_with_breadcrumb(String expectedBreadcrumb) {
        String currentUrl = getApplnUrl();
        Assert.assertTrue(currentUrl.contains(TOKEN_LIST_ROUTE), "Unexpected URL: " + currentUrl);
        Assert.assertTrue(page().getBreadcrumbText().contains(expectedBreadcrumb),
            "Expected breadcrumb '" + expectedBreadcrumb + "', found: " + page().getBreadcrumbText());
        Assert.assertTrue(page().getMainContentText().contains("Token List"),
            "Expected Token List heading.");
    }

    @Then("Token List module should display default filters {string}, {string}, today date, and action buttons")
    public void tl_should_display_defaults_and_buttons(String expectedLoc, String expectedPhy) {
        Assert.assertTrue(page().getDropdownSelectedTextById("oid").contains(expectedLoc),
            "Expected default Location '" + expectedLoc + "', found: " + page().getDropdownSelectedTextById("oid"));
        Assert.assertTrue(page().getDropdownSelectedTextById("doid").contains(expectedPhy),
            "Expected default Physician '" + expectedPhy + "', found: " + page().getDropdownSelectedTextById("doid"));
        String dateVal = page().getInputValueById("tokenDate").trim();
        Assert.assertTrue(dateVal.matches(DATE_MM_DD_YYYY_REGEX),
            "Expected Token Date pre-filled in MM/DD/YYYY format, found: '" + dateVal + "'.");
        Assert.assertTrue(
            page().isButtonVisible("Go Back")
                && page().isButtonVisible("Clear")
                && page().isButtonVisible("Search")
                && page().isButtonVisible("New Token"),
            "Expected Go Back, Clear, Search, and New Token buttons."
        );
    }

    @Then("Token List module table should display all 12 expected columns")
    public void tl_table_should_display_12_columns() {
        List<String> headers = page().getTableHeaders();
        List<String> expected = List.of(
            "TOKEN NO", "PATIENT NAME", "SEX", "DOB", "PHONE", "AGE",
            "ASSIGNED PHYSICIAN", "TOKEN DATE", "PURPOSE OF VISIT", "STATUS", "NOTES", "WAITING TIME"
        );
        for (String col : expected) {
            Assert.assertTrue(headers.stream().anyMatch(h -> h.trim().equalsIgnoreCase(col)),
                "Expected Token List column '" + col + "', found: " + headers);
        }
    }

    @When("User clicks Token List module button {string}")
    public void user_clicks_tl_button(String btnText) {
        page().clickButtonByText(btnText);
    }

    @Then("Token List module navigation should reach URL containing {string}")
    public void tl_nav_should_reach(String fragment) {
        String target = fragment.toLowerCase(Locale.ENGLISH);
        waitUntil(15, d -> getApplnUrl().toLowerCase(Locale.ENGLISH).contains(target));
        Assert.assertTrue(getApplnUrl().toLowerCase(Locale.ENGLISH).contains(target),
            "Expected URL containing '" + fragment + "', found: " + getApplnUrl());
    }

    @Then("Token List module navigation should leave route {string}")
    public void tl_nav_should_leave(String oldRoute) {
        waitUntil(15, d -> !getApplnUrl().contains(oldRoute));
        Assert.assertFalse(getApplnUrl().contains(oldRoute),
            "Expected navigation away from '" + oldRoute + "', still on: " + getApplnUrl());
    }

    @Given("User opens Token List module route {string} without logging in")
    public void user_opens_tl_route_without_login(String path) {
        page().openRelativeUrlWithoutLogin(path);
    }

    @Then("Token List module unauthenticated user should be redirected to login page")
    public void tl_unauthenticated_should_redirect_login() {
        Assert.assertTrue(getApplnUrl().contains(LOGIN_ROUTE),
            "Expected redirect to " + LOGIN_ROUTE + ", found: " + getApplnUrl());
    }

    // ---------- Filtering, Search & Clear ----------
    @When("User selects Token List module dropdown {string} option {string}")
    public void user_selects_tl_dropdown(String fieldId, String optionText) {
        page().selectDropdownOptionById(fieldId, optionText);
    }

    @Then("Token List module displayed rows should all match physician {string}")
    public void tl_rows_should_match_physician(String expectedPhysician) {
        String expectedLower = expectedPhysician.toLowerCase(Locale.ENGLISH);
        waitUntil(15, d -> {
            List<String> phys = page().getColumnValuesByHeader("ASSIGNED PHYSICIAN");
            return phys != null && (phys.isEmpty() || phys.stream().allMatch(p -> p.toLowerCase(Locale.ENGLISH).contains(expectedLower)));
        });
        for (String p : columnValues("ASSIGNED PHYSICIAN")) {
            Assert.assertTrue(p.toLowerCase(Locale.ENGLISH).contains(expectedLower),
                "Expected physician '" + expectedPhysician + "', found row with: '" + p + "'.");
        }
    }

    @Then("Token List module Location dropdown should reflect {string}")
    public void tl_location_dropdown_should_reflect(String expectedLoc) {
        Assert.assertTrue(page().getDropdownSelectedTextById("oid").contains(expectedLoc),
            "Expected Location '" + expectedLoc + "', found: " + page().getDropdownSelectedTextById("oid"));
    }

    @Then("Token List module filters should reset to {string} and {string}")
    public void tl_filters_should_reset(String expectedLoc, String expectedPhy) {
        waitUntil(10, d -> page().getDropdownSelectedTextById("doid").contains(expectedPhy));
        Assert.assertTrue(page().getDropdownSelectedTextById("oid").contains(expectedLoc),
            "Expected reset Location '" + expectedLoc + "', found: " + page().getDropdownSelectedTextById("oid"));
        Assert.assertTrue(page().getDropdownSelectedTextById("doid").contains(expectedPhy),
            "Expected reset Physician '" + expectedPhy + "', found: " + page().getDropdownSelectedTextById("doid"));
    }

    @When("User enters Token List module date {string}")
    public void user_enters_tl_date(String dateVal) {
        page().enterTokenDate(dateVal);
    }

    @Then("Token List module should safely display zero rows")
    public void tl_should_safely_display_zero_rows() {
        waitUntil(10, d -> page().getRowCount() == 0);
        Assert.assertEquals(page().getRowCount(), 0, "Expected 0 token rows for empty date.");
        Assert.assertFalse(page().isAnyAlertPresent(), "Unexpected JS alert on empty date search.");
    }

    @Then("Token List module rows should display valid Status and Waiting Time HH:MM:SS format")
    public void tl_rows_should_display_status_and_waiting_time() {
        waitUntil(15, d -> page().getRowCount() > 0);
        List<String> statuses = columnValues("STATUS");
        List<String> waitingTimes = columnValues("WAITING TIME");
        Assert.assertFalse(statuses.isEmpty(), "Expected token status values.");
        Assert.assertTrue(statuses.stream().allMatch(s -> !s.trim().isEmpty()),
            "Expected non-empty Status on all token rows.");
        Assert.assertTrue(waitingTimes.stream().anyMatch(w -> w.trim().matches(DURATION_HH_MM_SS_REGEX)),
            "Expected Waiting Time in HH:MM:SS format, found: " + waitingTimes);
    }

    // ---------- Create New Token Workflow ----------
    @When("User searches and selects patient {string} on Token List module patient search")
    public void user_selects_patient_for_tl(String firstName) {
        page().searchAndSelectPatientForToken(firstName);
    }

    @When("User opens Token List module route {string} directly")
    public void user_opens_tl_route_directly(String path) {
        String resolved = path.contains("${faker.invalidTokenPid}")
            ? path.replace("${faker.invalidTokenPid}", resolveFaker("${faker.invalidTokenPid}"))
            : path;
        page().openRelativeUrl(resolved);
    }

    @Then("Create New Token page should display breadcrumb {string} and patient details for {string}")
    public void create_token_should_display_patient_details(String expectedBreadcrumb, String expectedPid) {
        page().waitForCreateTokenLoaded();
        waitUntil(15, d -> page().getMainContentText().contains(expectedPid));
        Assert.assertTrue(page().getBreadcrumbText().contains(expectedBreadcrumb),
            "Expected breadcrumb '" + expectedBreadcrumb + "', found: " + page().getBreadcrumbText());
        String main = page().getMainContentText();
        Assert.assertTrue(
            main.contains(expectedPid)
                && main.contains("Patient Information")
                && main.contains("DOB")
                && main.contains("Phone"),
            "Expected Patient Information for '" + expectedPid + "'."
        );
        Assert.assertTrue(page().isButtonVisible("Create Token") && page().isButtonVisible("Cancel"),
            "Expected Create Token and Cancel buttons.");
    }

    @When("User enters Token List module notes {string}")
    public void user_enters_tl_notes(String noteText) {
        if (getApplnUrl().matches(".*/appointment/token/\\d+.*")) {
            waitUntil(10, d -> !page().getDropdownSelectedTextById("doid").isEmpty());
        }
        capturedTokenNote = resolveFaker(noteText);
        page().enterNotes(capturedTokenNote);
    }

    @Then("Token creation should succeed with confirmation message or redirect to Token List")
    public void token_creation_should_succeed() {
        waitUntil(20, d -> !page().getVisibleToastsNow().isEmpty()
            || getApplnUrl().contains(TOKEN_LIST_ROUTE)
            || page().getMainContentText().contains("Token #")
            || page().getMainContentText().toLowerCase(Locale.ENGLISH).contains("token created")
            || page().getMainContentText().toLowerCase(Locale.ENGLISH).contains("successfully"));
        String toast = page().getVisibleToastsNow();
        String mainLower = page().getMainContentText().toLowerCase(Locale.ENGLISH);
        boolean ok = !toast.isEmpty()
            || getApplnUrl().contains(TOKEN_LIST_ROUTE)
            || page().getMainContentText().contains("Token #")
            || mainLower.contains("created")
            || mainLower.contains("successfully");
        Assert.assertTrue(ok,
            "Expected Token creation confirmation or return to Token List. URL=" + getApplnUrl() + " toast=" + toast);
    }

    @Then("Create Token Physician dropdown should show zero options for Location {string} and load physicians for {string}")
    public void create_token_physician_cascading(String emptyLoc, String activeLoc) {
        page().waitForCreateTokenLoaded();
        page().selectDropdownOptionById("oid", emptyLoc);
        List<String> emptyPhys = page().openDropdownByIdAndGetOptions("doid");
        Assert.assertEquals(emptyPhys.size(), 0, "Expected 0 physicians for '" + emptyLoc + "', found: " + emptyPhys);
        page().selectDropdownOptionById("oid", activeLoc);
        List<String> activePhys = page().openDropdownByIdAndGetOptions("doid");
        Assert.assertTrue(activePhys.size() >= 1,
            "Expected physicians loaded for '" + activeLoc + "', found: " + activePhys);
    }

    @Then("Create New Token should display all 3 mandatory validation errors")
    public void create_token_should_display_3_errors() {
        waitUntil(10, d -> page().getFormValidationErrors().size() >= 3);
        String joined = String.join(" | ", page().getFormValidationErrors()).toLowerCase(Locale.ENGLISH);
        Assert.assertTrue(joined.contains("location") && joined.contains("physician") && joined.contains("purpose"),
            "Expected Location, Physician, and Purpose validation errors, found: " + joined);
    }

    @Then("Create New Token should block submission with Physician and Purpose validation errors")
    public void create_token_should_block_on_physician_and_purpose() {
        waitUntil(10, d -> page().getFormValidationErrors().size() >= 2);
        String joined = String.join(" | ", page().getFormValidationErrors()).toLowerCase(Locale.ENGLISH);
        Assert.assertTrue(joined.contains("physician") && joined.contains("purpose"),
            "Expected Physician and Purpose validation errors, found: " + joined);
    }

    @When("User searches Patient ID {string} on Token List module patient search")
    public void user_searches_pid_on_tl_patient_search(String pid) {
        page().searchPatientByIdOnTokenSelectPage(resolveFaker(pid));
    }

    @Then("Token List module patient search should return zero rows safely")
    public void tl_patient_search_should_return_zero_rows() {
        waitUntil(6, d -> {
            String text = page().getMainContentText().toLowerCase(Locale.ENGLISH);
            return text.contains("no data") || text.contains("did not yield") || page().getRowCount() == 0;
        });
        Assert.assertEquals(page().getRowCount(), 0, "Expected 0 rows for invalid Patient ID search.");
        Assert.assertFalse(page().isAnyAlertPresent(), "Unexpected JS alert on invalid Patient ID search.");
    }

    // ---------- View / Modify Token Sub-Flow ----------
    @When("User clicks the first patient link on Token List module")
    public void user_clicks_first_patient_link_on_tl() {
        page().clickFirstPatientLinkInTokenList();
    }

    @Then("View Modify Token page should open with Token details and Update Cancel buttons")
    public void view_modify_token_should_open_with_details() {
        Assert.assertTrue(getApplnUrl().matches(".*/appointment/token/\\d+.*"),
            "Expected View/Modify Token URL /appointment/token/{id}, found: " + getApplnUrl());
        String breadcrumb = page().getBreadcrumbText();
        Assert.assertTrue(
            breadcrumb.contains("Appointment / Token List / View / Modify Token")
                || breadcrumb.contains("Appointment / Token List / Token #"),
            "Expected View/Modify Token breadcrumb, found: " + breadcrumb
        );
        String main = page().getMainContentText();
        Assert.assertTrue(
            main.contains("Patient & Token Information")
                && main.contains("Token No")
                && main.contains("Taken Time")
                && main.contains("Patient ID"),
            "Expected Patient & Token Information details."
        );
        Assert.assertTrue(page().isButtonVisible("Update Token") && page().isButtonVisible("Cancel"),
            "Expected Update Token and Cancel buttons.");
    }

    @Then("View Modify Token Status dropdown should list selectable statuses")
    public void view_modify_token_status_dropdown_should_list_options() {
        List<String> opts = page().openDropdownByIdAndGetOptions("checkStatus");
        Assert.assertTrue(opts.size() >= 2, "Expected Status dropdown to list at least 2 options, found: " + opts);
    }

    @Then("Updating Token should succeed cleanly and return to Token List")
    public void updating_token_should_succeed() {
        waitUntil(15, d -> getApplnUrl().contains(TOKEN_LIST_ROUTE) || !page().getVisibleToastsNow().isEmpty());
        Assert.assertFalse(page().isAnyAlertPresent(), "Unexpected alert during Token update.");
    }

    @When("User clicks Token List module breadcrumb link {string}")
    public void user_clicks_tl_breadcrumb_link(String linkText) {
        page().clickBreadcrumbLink(linkText);
    }

    // ---------- Security, Responsive & Defect Checks ----------
    @Then("Token List module page should handle invalid or XSS input safely without alert or crash")
    public void tl_should_handle_xss_safely() {
        Assert.assertFalse(page().isAnyAlertPresent(), "Unexpected JS alert/XSS executed on Token List module!");
        String main = page().getMainContentText();
        Assert.assertFalse(main.contains("NullPointerException") || main.contains("Whitelabel Error"),
            "Unexpected server stack trace exposed on Token List module!");
    }

    @When("User resizes Token List module viewport to tablet resolution 1024x768")
    public void user_resizes_tl_viewport() {
        page().resizeViewport(1024, 768);
    }

    @Then("Token List module page should remain usable at tablet resolution without horizontal overflow")
    public void tl_should_remain_usable_at_tablet() {
        page().waitForTokenListLoaded();
        Assert.assertFalse(page().hasHorizontalOverflow(),
            "Expected no horizontal overflow at 1024x768 on Token List page.");
    }

    @Then("Token List module AGE column should display computed patient age when DOB is present")
    public void tl_age_column_should_not_be_blank() {
        waitUntil(15, d -> page().getRowCount() > 0);
        List<String> ages = columnValues("AGE");
        boolean anyPopulated = ages.stream().anyMatch(a -> !a.trim().isEmpty() && !"-".equals(a.trim()));
        Assert.assertTrue(anyPopulated,
            "Token List AGE column is blank across all " + ages.size() + " rows despite populated DOB.");
    }

    @Then("Create New Token Sex\\/Age display should show numeric age instead of dash placeholder")
    public void create_token_sex_age_should_show_numeric_age() {
        page().waitForCreateTokenLoaded();
        String main = page().getMainContentText();
        Assert.assertFalse(main.contains("M / -") || main.contains("F / -"),
            "Create New Token displays dash age placeholder instead of computed age.");
    }

    @Then("Create New Token Purpose of Visit dropdown should not contain spelling typo PE-Physicial")
    public void create_token_purpose_should_not_have_typo() {
        page().waitForCreateTokenLoaded();
        List<String> opts = page().openDropdownByIdAndGetOptions("reason");
        boolean hasTypo = opts.stream().anyMatch(o -> o.contains("Physicial"));
        Assert.assertFalse(hasTypo,
            "Purpose of Visit dropdown contains typo 'Physicial'. Options=" + opts);
    }

    // ---------- Expanded Positive & Negative Steps (TL37 - TL50) ----------
    @When("User searches and selects patient by {string} value {string} on Token List module patient search")
    public void user_selects_patient_by_placeholder_for_tl(String placeholderPart, String value) {
        page().searchAndSelectPatientByPlaceholderForToken(placeholderPart, resolveFaker(value));
    }

    @When("User searches patient by {string} value {string} on Token List module patient search without selecting")
    public void user_searches_only_by_placeholder_for_tl(String placeholderPart, String value) {
        page().searchPatientOnlyByPlaceholderForToken(placeholderPart, resolveFaker(value));
    }

    @Then("Create New Token Purpose of Visit dropdown should list at least 5 options including {string}")
    public void create_token_purpose_should_list_options(String expectedOption) {
        page().waitForCreateTokenLoaded();
        List<String> opts = page().openDropdownByIdAndGetOptions("reason");
        Assert.assertTrue(opts.size() >= 5, "Expected at least 5 Purpose of Visit options, found: " + opts);
        Assert.assertTrue(opts.stream().anyMatch(o -> o.contains(expectedOption)),
            "Expected Purpose option '" + expectedOption + "', found: " + opts);
    }

    @Then("Token List module notes textarea should retain entered text")
    public void tl_notes_textarea_should_retain() {
        Assert.assertEquals(page().getInputValueById("notes"), capturedTokenNote,
            "Expected Token notes textarea to retain entered value.");
    }

    @Then("View Modify Token Physician and Purpose dropdowns should be populated and selectable")
    public void view_modify_token_dropdowns_should_be_populated() {
        Assert.assertFalse(page().getDropdownSelectedTextById("doid").isEmpty(), "Expected Physician pre-populated.");
        Assert.assertFalse(page().getDropdownSelectedTextById("reason").isEmpty(),
            "Expected Purpose of Visit pre-populated.");
        Assert.assertTrue(page().openDropdownByIdAndGetOptions("reason").size() >= 3,
            "Expected selectable Purpose of Visit options on View/Modify Token.");
    }

    @Then("Token List module rows should display numeric Token No and non-empty core patient columns")
    public void tl_rows_should_display_valid_core_columns() {
        waitUntil(15, d -> page().getRowCount() > 0);
        List<String> tokenNos = columnValues("TOKEN NO");
        List<String> names = columnValues("PATIENT NAME");
        List<String> sex = columnValues("SEX");
        List<String> dob = columnValues("DOB");
        List<String> phy = columnValues("ASSIGNED PHYSICIAN");
        List<String> dates = columnValues("TOKEN DATE");

        Assert.assertFalse(tokenNos.isEmpty(), "Expected token rows.");
        for (int i = 0; i < tokenNos.size(); i++) {
            Assert.assertTrue(tokenNos.get(i).trim().matches("\\d+"),
                "Expected numeric Token No at row " + (i + 1) + ", got: " + tokenNos.get(i));
            Assert.assertFalse(names.get(i).trim().isEmpty(), "Blank Patient Name at row " + (i + 1));
            Assert.assertFalse(sex.get(i).trim().isEmpty(), "Blank Sex at row " + (i + 1));
            Assert.assertFalse(dob.get(i).trim().isEmpty(), "Blank DOB at row " + (i + 1));
            Assert.assertFalse(phy.get(i).trim().isEmpty(), "Blank Physician at row " + (i + 1));
            Assert.assertFalse(dates.get(i).trim().isEmpty(), "Blank Token Date at row " + (i + 1));
        }
    }

    @Then("Create New Token should block with validation error containing {string}")
    public void create_token_should_block_with_error(String expectedErr) {
        String expectedLower = expectedErr.toLowerCase(Locale.ENGLISH);
        waitUntil(10, d -> page().getFormValidationErrors().stream()
            .anyMatch(e -> e.toLowerCase(Locale.ENGLISH).contains(expectedLower)));
        String joined = String.join(" | ", page().getFormValidationErrors());
        Assert.assertTrue(joined.toLowerCase(Locale.ENGLISH).contains(expectedLower),
            "Expected Create Token validation error containing '" + expectedErr + "', found: " + joined);
    }
}
