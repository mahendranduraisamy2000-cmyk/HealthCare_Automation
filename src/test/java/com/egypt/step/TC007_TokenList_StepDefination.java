package com.egypt.step;

import java.time.Duration;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;

import com.egypt.page.CreateTokenPage;
import com.egypt.page.LoginPage;
import com.egypt.page.TokenListPage;
import com.egypt.utills.BaseClass;
import com.egypt.utills.ConfigReader;

import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import net.datafaker.Faker;

/**
 * Step Definitions for TC007_TokenList.feature (@TokenList).
 * Follows strict WebDriverWait + ExpectedConditions (zero Thread.sleep),
 * Datafaker synthetic test identifiers, and HIPAA-compliant masked assertions (no raw patient PII logged).
 */
public class TC007_TokenList_StepDefination extends BaseClass {

    private static final Faker FAKER = new Faker(Locale.ENGLISH);
    private static final String DEFAULT_BASE_URL = "http://140.245.197.45:8080/ehb-QA";

    private TokenListPage tokenListPage;
    private CreateTokenPage createTokenPage;
    private String baseUrl = DEFAULT_BASE_URL;

    // Shared scenario state (strictly synthetic/non-PII identifiers for HIPAA test hygiene)
    private String generatedTokenNo = "";
    private String syntheticNoteTag = "";
    private String selectedPhysician = "";
    private String selectedPurpose = "";

    private TokenListPage tokenPage() {
        if (tokenListPage == null) {
            tokenListPage = new TokenListPage(driver);
        }
        return tokenListPage;
    }

    private CreateTokenPage createPage() {
        if (createTokenPage == null) {
            createTokenPage = new CreateTokenPage(driver);
        }
        return createTokenPage;
    }

    private WebDriverWait explicitWait() {
        int timeout = Math.max(15, ConfigReader.getInt("wait.explicit"));
        return new WebDriverWait(driver, Duration.ofSeconds(timeout));
    }

    private String resolveBaseUrl() {
        String configured = ConfigReader.get("app.url");
        return (configured == null || configured.isBlank()) ? DEFAULT_BASE_URL : configured.replaceAll("/$", "");
    }

    /** Generates a synthetic, traceable, non-PII note tag using Datafaker (e.g. "To Test - TOK-48291042"). */
    private String buildSyntheticNote(String baseText) {
        String synthId = "TOK-" + FAKER.number().digits(8);
        return (baseText == null || baseText.isBlank()) ? synthId : baseText.trim() + " - " + synthId;
    }

    /** HIPAA-safe masking helper for any patient identifier logged in assertion errors. */
    private String maskId(String rawId) {
        if (rawId == null || rawId.length() <= 4) {
            return "PID-****";
        }
        return "PID-****" + rawId.substring(rawId.length() - 4);
    }

    private void loginWithConfiguredStaff() throws InterruptedException {
        baseUrl = resolveBaseUrl();
        browserLaunch();
        maximizeWindow();
        implicitlyWait(ConfigReader.getInt("wait.implicit"));
        enterApplnUrl(baseUrl + "/login");

        LoginPage loginPage = new LoginPage(driver);
        String username = ConfigReader.get("staff.username");
        String password = ConfigReader.get("staff.password");
        String displayName = ConfigReader.get("staff.displayName");
        loginPage.userNameAndPass(username, password);
        loginPage.clickBtn();
        Assert.assertEquals(loginPage.suicessMessage(displayName), displayName,
                "Staff login did not reach dashboard for role account.");

        tokenListPage = new TokenListPage(driver);
        createTokenPage = new CreateTokenPage(driver);
    }

    // ==================== Setup & Navigation ====================

    @Given("User logs into Token List portal using configured staff credentials")
    public void user_logs_into_token_list_portal() throws InterruptedException {
        loginWithConfiguredStaff();
    }

    @Given("User is logged in and on Token List page")
    public void user_is_logged_in_and_on_token_list_page() throws InterruptedException {
        loginWithConfiguredStaff();
        tokenPage().navigateToTokenListViaMenu(baseUrl);
        Assert.assertTrue(tokenPage().isTokenListPageDisplayed(),
                "Token List page did not load. Current URL: " + getApplnUrl());
    }

    @Given("User opens a fresh unauthenticated browser for Token List")
    public void user_opens_fresh_unauthenticated_browser_for_token_list() {
        baseUrl = resolveBaseUrl();
        browserLaunch();
        maximizeWindow();
        implicitlyWait(ConfigReader.getInt("wait.implicit"));
        tokenListPage = new TokenListPage(driver);
        createTokenPage = new CreateTokenPage(driver);
    }

    @When("User navigates to Token List under Patient Details")
    public void user_navigates_to_token_list_under_patient_details() {
        tokenPage().navigateToTokenListViaMenu(baseUrl);
    }

    @When("User opens Token List URL directly without logging in")
    public void user_opens_token_list_url_directly_without_logging_in() {
        tokenPage().openTokenListDirectly(baseUrl);
        explicitWait().until(ExpectedConditions.or(
                ExpectedConditions.urlContains("/login"),
                ExpectedConditions.visibilityOfElementLocated(By.id("loginNm"))));
    }

    @When("User opens Create Token URL directly without logging in")
    public void user_opens_create_token_url_directly_without_logging_in() {
        createPage().openCreateTokenDirectly(baseUrl, "1000350462");
        explicitWait().until(ExpectedConditions.or(
                ExpectedConditions.urlContains("/login"),
                ExpectedConditions.visibilityOfElementLocated(By.id("loginNm"))));
    }

    // ==================== Token List Actions ====================

    @When("User filters Token List by Location {string}")
    public void user_filters_token_list_by_location(String location) {
        tokenPage().selectLocation(location);
    }

    @When("User filters Token List by Location {string} and Physician {string}")
    public void user_filters_token_list_by_location_and_physician(String location, String physician) {
        tokenPage().selectLocation(location);
        tokenPage().selectPhysician(physician);
    }

    @When("User enters Token Date {string} on Token List page")
    public void user_enters_token_date_on_token_list_page(String mmDdYyyy) {
        tokenPage().enterTokenDate(mmDdYyyy);
    }

    @When("User clicks Search on Token List page")
    public void user_clicks_search_on_token_list_page() {
        tokenPage().clickSearch();
    }

    @When("User clicks Clear on Token List page")
    public void user_clicks_clear_on_token_list_page() {
        tokenPage().waitForAnyTokenRows();
        tokenPage().clickClear();
    }

    @When("User clicks Go Back on Token List page")
    public void user_clicks_go_back_on_token_list_page() {
        tokenPage().clickGoBack();
    }

    @When("User clicks New Token on Token List page")
    public void user_clicks_new_token_on_token_list_page() {
        tokenPage().clickNewToken();
        Assert.assertTrue(tokenPage().isSelectPatientPageDisplayed(),
                "New Token did not navigate to Select Patient page. URL: " + getApplnUrl());
    }

    @When("User searches Token List for Location {string} and Physician {string}")
    public void user_searches_token_list_for_location_and_physician(String location, String physician) {
        tokenPage().waitForTokenListLoaded();
        tokenPage().selectLocation(location);
        tokenPage().selectPhysician(physician);
        tokenPage().clickSearch();
    }

    // ==================== Select Patient Actions ====================

    @When("User searches and selects a patient on New Token Select Patient page")
    public void user_searches_and_selects_patient_on_select_patient_page() {
        tokenPage().searchPatientForToken("");
        Assert.assertTrue(tokenPage().getPatientSearchRowCount() > 0,
                "Expected at least one QA test patient in Select Patient search results.");
        tokenPage().selectFirstPatientForToken();
        createPage().waitForPageLoaded();
        Assert.assertTrue(createPage().isCreateTokenPageDisplayed(),
                "Create New Token page did not load after selecting patient.");
    }

    @When("User searches Patient ID {string} on New Token Select Patient page")
    public void user_searches_patient_id_on_select_patient_page(String patientId) {
        tokenPage().searchPatientForToken(patientId);
    }

    // ==================== Create New Token Actions ====================

    @When("User verifies Location {string} has no physicians on Create Token page")
    public void user_verifies_location_has_no_physicians(String location) {
        createPage().selectLocation(location);
        List<String> physicians = createPage().getAvailablePhysicianOptions();
        Assert.assertTrue(physicians.isEmpty(),
                "Expected 0 physicians for Location '" + location + "', found: " + physicians.size());
    }

    @When("User submits a new Token on Create Token page with synthetic note using details:")
    public void user_submits_new_token_with_synthetic_note(DataTable dataTable) {
        Map<String, String> data = dataTable.asMap(String.class, String.class);
        String location = data.get("location");
        selectedPhysician = data.get("physician");
        selectedPurpose = data.get("purpose");
        syntheticNoteTag = buildSyntheticNote(data.get("noteBase"));

        createPage().selectLocation(location);
        createPage().selectPhysician(selectedPhysician);
        createPage().selectPurposeOfVisit(selectedPurpose);
        createPage().enterNotes(syntheticNoteTag);
        Assert.assertEquals(createPage().getNotesValue(), syntheticNoteTag,
                "Notes textarea did not retain entered synthetic tag: " + syntheticNoteTag);

        createPage().clickCreateToken();
        generatedTokenNo = tokenPage().captureSuccessToastAndExtractTokenNo();
        explicitWait().until(ExpectedConditions.urlContains(TokenListPage.TOKEN_LIST_PATH));
    }

    @When("User fills Create Token details without submitting:")
    public void user_fills_create_token_details_without_submitting(DataTable dataTable) {
        Map<String, String> data = dataTable.asMap(String.class, String.class);
        selectedPhysician = data.get("physician");
        selectedPurpose = data.get("purpose");
        syntheticNoteTag = buildSyntheticNote(data.get("noteBase"));

        createPage().selectLocation(data.get("location"));
        createPage().selectPhysician(selectedPhysician);
        createPage().selectPurposeOfVisit(selectedPurpose);
        createPage().enterNotes(syntheticNoteTag);
    }

    @When("User submits a new Token on Create Token page without optional notes:")
    public void user_submits_new_token_without_optional_notes(DataTable dataTable) {
        Map<String, String> data = dataTable.asMap(String.class, String.class);
        selectedPhysician = data.get("physician");
        selectedPurpose = data.get("purpose");
        syntheticNoteTag = "";

        createPage().selectLocation(data.get("location"));
        createPage().selectPhysician(selectedPhysician);
        createPage().selectPurposeOfVisit(selectedPurpose);
        createPage().enterNotes("");
        createPage().clickCreateToken();
        generatedTokenNo = tokenPage().captureSuccessToastAndExtractTokenNo();
        explicitWait().until(ExpectedConditions.urlContains(TokenListPage.TOKEN_LIST_PATH));
    }

    @When("User submits a new Token on Create Token page with script payload in notes:")
    public void user_submits_new_token_with_script_payload(DataTable dataTable) {
        Map<String, String> data = dataTable.asMap(String.class, String.class);
        selectedPhysician = data.get("physician");
        selectedPurpose = data.get("purpose");
        syntheticNoteTag = data.get("payload") + " TOK-" + FAKER.number().digits(6);

        createPage().selectLocation(data.get("location"));
        createPage().selectPhysician(selectedPhysician);
        createPage().selectPurposeOfVisit(selectedPurpose);
        createPage().enterNotes(syntheticNoteTag);
        createPage().clickCreateToken();
        // Wait for either redirect back to token-list or inline error on create page
        explicitWait().until(d -> d.getCurrentUrl().contains(TokenListPage.TOKEN_LIST_PATH)
                || !d.findElements(By.cssSelector(".ant-form-item-explain-error, .ant-message-notice")).isEmpty());
    }

    @When("User clicks Cancel on Create Token page")
    public void user_clicks_cancel_on_create_token_page() {
        createPage().clickCancel();
    }

    @When("User clicks Create Token without entering any details")
    public void user_clicks_create_token_without_entering_details() {
        generatedTokenNo = "";
        createPage().clickCreateToken();
    }

    @When("User fills Create Token form omitting {string} and clicks Create Token")
    public void user_fills_create_token_form_omitting_field(String missingField) {
        generatedTokenNo = "";
        if (!"location".equalsIgnoreCase(missingField)) {
            createPage().selectLocation("NEW VALUE HOSPITAL");
        }
        if (!"physician".equalsIgnoreCase(missingField) && !"location".equalsIgnoreCase(missingField)) {
            createPage().selectPhysician("Karan Appi");
        }
        if (!"purpose".equalsIgnoreCase(missingField)) {
            createPage().selectPurposeOfVisit("F/U-Follow Up");
        }
        createPage().clickCreateToken();
    }

    // ==================== Assertions (HIPAA-Safe: Never Log Raw Patient PII) ====================

    @Then("Token List page should be displayed with default Location {string} and Physician {string}")
    public void token_list_page_should_display_defaults(String expectedLoc, String expectedPhys) {
        Assert.assertTrue(tokenPage().isTokenListPageDisplayed(),
                "Token List page is not displayed. URL: " + getApplnUrl());
        Assert.assertEquals(tokenPage().getSelectedLocation(), expectedLoc, "Default Location mismatch");
        Assert.assertEquals(tokenPage().getSelectedPhysician(), expectedPhys, "Default Physician mismatch");
        Assert.assertFalse(tokenPage().getTokenDateValue().isEmpty(), "Default Token Date should be pre-populated");
    }

    @Then("Token List table headers and action buttons should be visible")
    public void token_list_headers_and_action_buttons_should_be_visible() {
        Assert.assertTrue(tokenPage().areActionButtonsVisible(),
                "Expected Go Back, Clear, Search, and New Token buttons on Token List page");
        List<String> headers = tokenPage().getTableHeaders();
        for (String expectedHeader : List.of("TOKEN NO", "ASSIGNED PHYSICIAN", "TOKEN DATE", "PURPOSE OF VISIT",
                "STATUS", "NOTES")) {
            Assert.assertTrue(headers.contains(expectedHeader),
                    "Missing expected Token List header '" + expectedHeader + "'. Found: " + headers);
        }
    }

    @Then("Token creation confirmation banner should display a generated Token Number")
    public void token_creation_confirmation_should_display_token_number() {
        Assert.assertFalse(generatedTokenNo.isEmpty(),
                "Expected generated Token No from confirmation banner, but none was captured.");
        Assert.assertTrue(generatedTokenNo.matches("\\d+"),
                "Generated Token No should be numeric, got: " + generatedTokenNo);
    }

    @Then("Token List should display the newly created Token with status {string} and matching physician and purpose")
    public void token_list_should_display_newly_created_token(String expectedStatus) {
        String matchingRow = tokenPage().waitForRowMatchingTokenAndPhysician(
                generatedTokenNo, selectedPhysician, syntheticNoteTag);
        Assert.assertFalse(matchingRow.isEmpty(),
                "Newly created Token No [" + generatedTokenNo + "] with synthetic tag [" + syntheticNoteTag
                        + "] was not found in Token List for Physician [" + selectedPhysician + "].");
        Assert.assertTrue(matchingRow.contains(expectedStatus),
                "Token No [" + generatedTokenNo + "] did not show expected status [" + expectedStatus + "].");
        Assert.assertTrue(matchingRow.contains(selectedPurpose),
                "Token No [" + generatedTokenNo + "] did not show expected Purpose [" + selectedPurpose + "].");
    }

    @Then("Every displayed Token List row should match assigned physician {string}")
    public void every_displayed_row_should_match_physician(String expectedPhysician) {
        Assert.assertTrue(tokenPage().waitForAllRowsToMatchPhysician(expectedPhysician),
                "Displayed Token List rows did not all match filtered Physician [" + expectedPhysician + "].");
    }

    @Then("Token List filters should reset to Location {string} and Physician {string} with zero rows")
    public void token_list_filters_should_reset(String expectedLoc, String expectedPhys) {
        Assert.assertEquals(tokenPage().getSelectedLocation(), expectedLoc, "Location did not reset after Clear");
        Assert.assertEquals(tokenPage().getSelectedPhysician(), expectedPhys, "Physician did not reset after Clear");
        Assert.assertEquals(tokenPage().getTokenRowCount(), 0, "Table rows were not cleared after clicking Clear");
    }

    @Then("User should be navigated away from Token List to Office Manager Home")
    public void user_should_be_navigated_to_home() {
        Assert.assertFalse(getApplnUrl().contains(TokenListPage.TOKEN_LIST_PATH),
                "Go Back stayed on Token List page. URL: " + getApplnUrl());
        Assert.assertTrue(getApplnUrl().contains("/officemanager-home") || getApplnUrl().contains("/home"),
                "Unexpected destination URL after Go Back: " + getApplnUrl());
    }

    @Then("User should return to Token List and cancelled token should not appear after searching")
    public void user_should_return_to_token_list_without_cancelled_token() {
        tokenPage().waitForTokenListLoaded();
        Assert.assertTrue(tokenPage().isTokenListPageDisplayed(),
                "Cancel did not return to Token List page. URL: " + getApplnUrl());
        tokenPage().clickSearch();
        String found = tokenPage().findRowContainingNote(syntheticNoteTag);
        Assert.assertTrue(found.isEmpty(),
                "Cancelled token with synthetic tag [" + syntheticNoteTag + "] was unexpectedly saved!");
    }

    @Then("Selecting Location {string} on Create Token page should show 0 physicians")
    public void selecting_location_should_show_zero_physicians(String location) {
        createPage().selectLocation(location);
        List<String> physicians = createPage().getAvailablePhysicianOptions();
        Assert.assertEquals(physicians.size(), 0,
                "Expected 0 physicians for Location [" + location + "], found: " + physicians.size());
    }

    @Then("Selecting Location {string} on Create Token page should load physician {string}")
    public void selecting_location_should_load_physician(String location, String expectedPhysician) {
        createPage().selectLocation(location);
        List<String> physicians = createPage().getAvailablePhysicianOptions();
        Assert.assertTrue(physicians.stream().anyMatch(p -> p.contains(expectedPhysician)),
                "Expected Physician [" + expectedPhysician + "] to load for Location [" + location + "].");
    }

    @Then("Create Token page should block submission and display all mandatory validation errors")
    public void create_token_page_should_display_all_mandatory_errors() {
        List<String> errors = createPage().getAllValidationErrors();
        for (String expected : List.of("Please select location", "Please select physician", "Please select purpose")) {
            Assert.assertTrue(errors.contains(expected),
                    "Missing mandatory Create Token error [" + expected + "]. Actual: " + errors);
        }
        Assert.assertTrue(createPage().isCreateTokenPageDisplayed(),
                "Form navigated away despite missing mandatory fields.");
        Assert.assertTrue(generatedTokenNo.isEmpty(), "No Token No should be generated on invalid submission.");
    }

    @Then("Create Token field {string} should display validation error {string}")
    public void create_token_field_should_display_error(String fieldKey, String expectedError) {
        Assert.assertEquals(createPage().getFieldError(fieldKey), expectedError,
                "Validation error mismatch for Create Token field [" + fieldKey + "].");
    }

    @Then("User should remain on Create Token page without generating a token")
    public void user_should_remain_on_create_token_page() {
        Assert.assertTrue(createPage().isCreateTokenPageDisplayed(),
                "Expected user to stay on Create New Token page. URL: " + getApplnUrl());
        Assert.assertTrue(generatedTokenNo.isEmpty(), "No Token No should be generated when validation fails.");
    }

    @Then("New Token Select Patient page should return zero rows with no Select action")
    public void select_patient_page_should_return_zero_rows() {
        Assert.assertEquals(tokenPage().getPatientSearchRowCount(), 0,
                "Expected 0 patient records for invalid patient identifier (" + maskId("invalid") + ").");
        Assert.assertFalse(tokenPage().isSelectPatientActionAvailable(),
                "Select action should not be available when no patient matches.");
    }

    @Then("Token List should display zero token rows cleanly without errors")
    public void token_list_should_display_zero_rows_cleanly() {
        Assert.assertTrue(tokenPage().isTokenListPageDisplayed(),
                "Token List page became unstable on empty date search.");
        Assert.assertTrue(tokenPage().waitForZeroTokenRows(),
                "Expected 0 token rows for past date 01/01/2020, found: " + tokenPage().getTokenRowCount());
    }

    @Then("No browser alert should trigger and Token workflow should handle script input safely")
    public void no_browser_alert_and_script_handled_safely() {
        boolean alertPresent = createPage().isBrowserAlertPresent();
        if (alertPresent) {
            alertDriverAccept();
        }
        Assert.assertFalse(alertPresent, "XSS script payload executed in a browser alert dialog!");
        Assert.assertTrue(getApplnUrl().contains(TokenListPage.TOKEN_LIST_PATH)
                        || createPage().isCreateTokenPageDisplayed(),
                "Unexpected page state after script payload submission. URL: " + getApplnUrl());
    }

    @Then("Unauthenticated user should be redirected to login page from Token module")
    public void unauthenticated_user_redirected_to_login() {
        String url = getApplnUrl();
        Assert.assertTrue(url.contains("/login")
                        || (!url.contains(TokenListPage.TOKEN_LIST_PATH)
                                && !url.contains(CreateTokenPage.CREATE_TOKEN_PATH)),
                "Unauthenticated session was not redirected to /login. Current URL: " + url);
    }
}
