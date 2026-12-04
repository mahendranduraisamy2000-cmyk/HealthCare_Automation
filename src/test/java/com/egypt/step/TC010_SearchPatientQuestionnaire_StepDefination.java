package com.egypt.step;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.testng.Assert;

import com.egypt.page.SearchPatientQuestionnairePage;
import com.egypt.utills.BaseClass;
import com.egypt.utills.TestDataGenerator;

import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import net.datafaker.Faker;

public class TC010_SearchPatientQuestionnaire_StepDefination extends BaseClass {

    private static final Faker FAKER = new Faker(Locale.ENGLISH);
    private final Map<String, String> fakerCache = new HashMap<>();

    private SearchPatientQuestionnairePage spqPage;
    private String capturedFirstRowPage1;
    private int capturedWindowCount;

    private SearchPatientQuestionnairePage page() {
        if (spqPage == null) {
            spqPage = new SearchPatientQuestionnairePage(driver);
        }
        return spqPage;
    }

    private String resolveFaker(String value) {
        if (value == null) return "";
        if (!value.startsWith("${faker.") || !value.endsWith("}")) {
            return value;
        }
        return fakerCache.computeIfAbsent(value, k -> {
            switch (k) {
                case "${faker.pid}":
                    return FAKER.number().digits(6);
                case "${faker.nonExistentPid}":
                    return "999" + FAKER.number().digits(7);
                case "${faker.firstName}":
                    return TestDataGenerator.firstName().replaceAll("[^A-Za-z]", "");
                case "${faker.lastName}":
                    return TestDataGenerator.lastName().replaceAll("[^A-Za-z]", "");
                case "${faker.nonExistentFirst}":
                    return "NoFirst" + FAKER.number().digits(7);
                case "${faker.nonExistentLast}":
                    return "NoLast" + FAKER.number().digits(7);
                case "${faker.nonExistentUser}":
                    return "nouser" + FAKER.number().digits(7);
                case "${faker.nonExistentMedNo}":
                    return "NOMRN" + FAKER.number().digits(7);
                case "${faker.username}":
                    return ("usr" + FAKER.number().digits(6)).toLowerCase();
                case "${faker.medNo}":
                    return "MRN" + FAKER.number().digits(6);
                default:
                    return value;
            }
        });
    }

    // ---------- Navigation & Layout ----------
    @When("User navigates to Search Patient Questionnaire page")
    public void user_navigates_to_search_patient_questionnaire_page() {
        spqPage = new SearchPatientQuestionnairePage(driver);
        spqPage.navigateToSearchPatientQuestionnaire();
    }

    @Then("Search Patient Questionnaire page should display with breadcrumb {string}")
    public void spq_page_should_display_with_breadcrumb(String expectedBreadcrumb) {
        Assert.assertTrue(getApplnUrl().contains("/patient/question/search"),
            "Expected /patient/question/search, found: " + getApplnUrl());
        Assert.assertTrue(page().areAllSearchControlsDisplayed(),
            "All Search Patient Questionnaire controls should be displayed");
        String actualBc = page().getBreadcrumbText();
        Assert.assertTrue(actualBc.contains(expectedBreadcrumb),
            "Expected breadcrumb containing '" + expectedBreadcrumb + "', found: " + actualBc);
    }

    @Then("Search Patient Questionnaire default controls and Order by {string} should be displayed")
    public void spq_default_controls_and_orderby(String expectedOrderBy) {
        Assert.assertTrue(page().areAllSearchControlsDisplayed(), "All search controls must be visible");
        Assert.assertEquals(page().getSelectedOrderBy(), expectedOrderBy, "Unexpected default Order by");
        Assert.assertEquals(page().getFieldValueById("pid"), "");
        Assert.assertEquals(page().getFieldValueById("ssn"), "");
        Assert.assertEquals(page().getFieldValueById("firstName"), "");
        Assert.assertEquals(page().getFieldValueById("lastName"), "");
    }

    @When("User clicks Patient Details breadcrumb on Search Patient Questionnaire")
    public void user_clicks_patient_details_breadcrumb() {
        page().clickBreadcrumbPatientDetails();
    }

    @When("User clicks Go Back on Search Patient Questionnaire")
    public void user_clicks_go_back_on_spq() {
        page().clickGoBack();
    }

    @When("User clicks Cancel on Search Patient Questionnaire")
    public void user_clicks_cancel_on_spq() {
        page().clickCancel();
    }

    @Then("User should be navigated to {string} from Search Patient Questionnaire")
    public void user_should_be_navigated_to_from_spq(String expectedUrlPart) {
        Assert.assertTrue(getApplnUrl().contains(expectedUrlPart),
            "Expected URL containing '" + expectedUrlPart + "', actual: " + getApplnUrl());
    }

    @When("User opens Search Patient Questionnaire URL directly without login")
    public void user_opens_spq_directly_without_login() {
        spqPage = new SearchPatientQuestionnairePage(driver);
        spqPage.openDirectlyWithoutLogin();
    }

    // ---------- Search Inputs & Clear ----------
    @When("User enters {string} into Search Patient Questionnaire field {string}")
    public void user_enters_into_spq_field(String value, String fieldId) {
        page().enterFieldById(fieldId, resolveFaker(value));
    }

    @When("User enters {string} into Search Patient Questionnaire DOB")
    public void user_enters_into_spq_dob(String dob) {
        page().enterDob(dob);
    }

    @When("User clicks Search on Search Patient Questionnaire")
    public void user_clicks_search_on_spq() {
        page().clickSearch();
    }

    @When("User clicks Clear on Search Patient Questionnaire")
    public void user_clicks_clear_on_spq() {
        page().clickClear();
    }

    @Then("All Search Patient Questionnaire inputs should be cleared and Order by reset to {string}")
    public void all_spq_inputs_should_be_cleared(String expectedOrderBy) {
        Assert.assertEquals(page().getFieldValueById("pid"), "");
        Assert.assertEquals(page().getFieldValueById("ssn"), "");
        Assert.assertEquals(page().getFieldValueById("firstName"), "");
        Assert.assertEquals(page().getFieldValueById("lastName"), "");
        Assert.assertEquals(page().getFieldValueById("usrname"), "");
        Assert.assertEquals(page().getFieldValueById("medno"), "");
        Assert.assertEquals(page().getFieldValueById("dob"), "");
        Assert.assertEquals(page().getSelectedOrderBy(), expectedOrderBy);
    }

    @Then("Search Patient Questionnaire field {string} value should be {string}")
    public void spq_field_value_should_be(String fieldId, String expected) {
        String actual = page().getFieldValueById(fieldId);
        if ("ssn".equals(fieldId) && expected.contains("-")) {
            String digitsOnly = expected.replace("-", "");
            Assert.assertTrue(actual.equals(expected) || actual.equals(digitsOnly),
                "Expected NID '" + expected + "' (or raw digits '" + digitsOnly + "'), found: '" + actual + "'");
        } else {
            Assert.assertEquals(actual, expected);
        }
    }

    // ---------- Order By ----------
    @Then("Order by dropdown on Search Patient Questionnaire should list all 5 sort options and allow selection")
    public void spq_orderby_should_list_all_5_options() {
        List<String> opts = page().openOrderByAndGetOptions();
        Assert.assertTrue(opts.size() >= 5, "Expected at least 5 Order by options, found: " + opts);
        String[] requiredSubstrings = {"Last Name", "First Name", "User Name", "National ID", "Patient Id"};
        for (String sub : requiredSubstrings) {
            String matched = opts.stream().filter(o -> o.contains(sub)).findFirst().orElse(null);
            Assert.assertNotNull(matched, "Missing Order by option containing '" + sub + "'. Found: " + opts);
            page().selectOrderBy(matched);
            Assert.assertTrue(page().getSelectedOrderBy().contains(sub),
                "Expected selected Order by containing '" + sub + "', found: " + page().getSelectedOrderBy());
        }
    }

    @When("User selects Order by {string} on Search Patient Questionnaire")
    public void user_selects_orderby_on_spq(String option) {
        page().selectOrderBy(option);
    }

    // ---------- Results, Quick Filter & Pagination ----------
    @Then("Search Patient Questionnaire results should list at least {int} patient rows")
    public void spq_results_should_list_at_least_rows(int minRows) {
        int actual = page().getResultRowCount();
        Assert.assertTrue(actual >= minRows, "Expected at least " + minRows + " rows, got: " + actual);
    }

    @Then("Search Patient Questionnaire results should contain {string}")
    public void spq_results_should_contain(String expectedText) {
        List<String> rows = page().getResultRowTexts();
        Assert.assertFalse(rows.isEmpty(), "Expected matching patient rows, found 0");
        boolean found = rows.stream().anyMatch(r -> r.toLowerCase().contains(expectedText.toLowerCase()));
        Assert.assertTrue(found, "Expected results containing '" + expectedText + "', found: " + rows);
    }

    @Then("Search Patient Questionnaire should display no results message")
    public void spq_should_display_no_results() {
        Assert.assertTrue(page().isNoResultsMessageDisplayed(),
            "Expected 'Your search did not yield any results' with 0 rows, actual rows=" + page().getResultRowCount());
    }

    @When("User enters {string} in Search Patient Questionnaire Quick filter")
    public void user_enters_in_spq_quick_filter(String filterText) {
        page().enterQuickFilter(resolveFaker(filterText));
    }

    @Then("Search Patient Questionnaire Quick filter should show {int} data rows")
    public void spq_quick_filter_should_show_rows(int expectedCount) {
        Assert.assertEquals(page().getResultRowCount(), expectedCount,
            "Unexpected row count after Quick filter");
    }

    @When("User captures first row and navigates to page {int} on Search Patient Questionnaire")
    public void user_captures_first_row_and_goes_to_page(int pageNum) {
        capturedFirstRowPage1 = page().getFirstRowText();
        Assert.assertFalse(capturedFirstRowPage1.isEmpty(), "Page 1 should display at least one row");
        page().clickPaginationPage(pageNum);
    }

    @Then("Page 2 results on Search Patient Questionnaire should differ from page 1")
    public void page2_results_should_differ_from_page1() {
        String page2Row = page().getFirstRowText();
        Assert.assertFalse(page2Row.isEmpty(), "Page 2 should display rows");
        Assert.assertNotEquals(page2Row, capturedFirstRowPage1,
            "Expected Page 2 first row to differ from Page 1 first row");
    }

    // ---------- Fill Questionnaire & Print ----------
    @When("User clicks Click under Questionnaire for first patient row")
    public void user_clicks_questionnaire_link_first_row() {
        page().clickFirstRowQuestionnaireLink();
    }

    @Then("Fill Questionnaire page should open for patient {string}")
    public void fill_questionnaire_page_should_open_for_patient(String expectedPid) {
        Assert.assertTrue(page().isFillQuestionnairePageDisplayed(),
            "Expected Fill Questionnaire page with qname, dos, doid, and Submit controls");
        Assert.assertTrue(getApplnUrl().contains("/patient/" + expectedPid + "/questionnaire/answer"),
            "Expected URL containing '/patient/" + expectedPid + "/questionnaire/answer', actual: " + getApplnUrl());
    }

    @When("User clicks Submit on Fill Questionnaire page")
    public void user_clicks_submit_on_fill_questionnaire() {
        page().clickFillQuestionnaireSubmit();
    }

    @Then("Fill Questionnaire mandatory validation errors {string} and {string} should display")
    public void fill_q_mandatory_errors_should_display(String err1, String err2) {
        List<String> errs = page().getVisibleFieldValidationErrors();
        Assert.assertTrue(errs.stream().anyMatch(e -> e.contains(err1)),
            "Missing error '" + err1 + "', actual: " + errs);
        Assert.assertTrue(errs.stream().anyMatch(e -> e.contains(err2)),
            "Missing error '" + err2 + "', actual: " + errs);
    }

    @When("User selects first questionnaire on Fill Questionnaire page and clicks Back")
    public void user_selects_first_q_and_clicks_back() {
        page().selectFirstQuestionnaireOnFillPage();
        Assert.assertFalse(page().getSelectedFillQuestionnaireName().isEmpty(),
            "Expected selected questionnaire name to be populated");
        page().clickFillQuestionnaireBack();
    }

    @When("User clicks Print on first patient result row")
    public void user_clicks_print_first_row() {
        capturedWindowCount = page().clickFirstRowPrintAndGetWindowCount();
    }

    @Then("Print action should open a new browser tab")
    public void print_action_should_open_new_tab() {
        Assert.assertTrue(capturedWindowCount >= 2,
            "Expected Print button to open a new browser tab (>=2 windows), actual: " + capturedWindowCount);
    }

    // ---------- Validation, MaxLength, Security & Usability ----------
    @Then("Search Patient Questionnaire validation error containing {string} should display")
    public void spq_validation_error_should_display(String expectedErr) {
        List<String> errs = page().getVisibleFieldValidationErrors();
        Assert.assertTrue(errs.stream().anyMatch(e -> e.contains(expectedErr)),
            "Expected validation error containing '" + expectedErr + "', actual: " + errs);
    }

    @Then("Search Patient Questionnaire fields should enforce configured maximum lengths")
    public void spq_fields_should_enforce_max_lengths() {
        Assert.assertEquals(page().getFieldMaxLength("pid"), 32, "pid maxlength");
        Assert.assertEquals(page().getFieldMaxLength("firstName"), 32, "firstName maxlength");
        Assert.assertEquals(page().getFieldMaxLength("lastName"), 32, "lastName maxlength");
        Assert.assertEquals(page().getFieldMaxLength("usrname"), 16, "usrname maxlength");
        Assert.assertEquals(page().getFieldMaxLength("medno"), 16, "medno maxlength");

        String long40 = "A".repeat(40);
        page().enterFieldById("firstName", long40);
        page().enterFieldById("usrname", long40);
        Assert.assertEquals(page().getFieldValueById("firstName").length(), 32);
        Assert.assertEquals(page().getFieldValueById("usrname").length(), 16);
    }

    @Then("Search Patient Questionnaire should stay safe without XSS execution or DB errors")
    public void spq_should_stay_safe() {
        Assert.assertFalse(page().hasAlertDialogOpen(), "XSS alert executed!");
        Assert.assertFalse(page().hasDatabaseErrorLeaked(), "Database stack trace leaked!");
    }

    @When("User refreshes Search Patient Questionnaire page")
    public void user_refreshes_spq_page() {
        page().refreshAndWaitReady();
    }

    @Then("Search Patient Questionnaire keyboard Tab navigation and responsive layout should work")
    public void spq_keyboard_and_responsive_should_work() {
        Assert.assertTrue(page().canNavigateControlsWithTabKey(), "Tab key should move focus through search inputs");
        Assert.assertFalse(page().hasHorizontalOverflowAt(1366, 768), "Horizontal overflow at 1366x768");
        Assert.assertFalse(page().hasHorizontalOverflowAt(1024, 768), "Horizontal overflow at 1024x768");
    }

    // ---------- Verified Application Bugs (@SearchPatientQuestionnaireBug) ----------
    @Then("Alphabetic Patient Id should be rejected or return 0 results")
    public void alphabetic_pid_should_be_rejected_or_empty() {
        List<String> errs = page().getVisibleFieldValidationErrors();
        int rows = page().getResultRowCount();
        Assert.assertTrue(!errs.isEmpty() || rows == 0,
            "[SEARCH PATIENT QUESTIONNAIRE BUG - SPQ35] Entering non-numeric Patient Id ('ABCDE') produced no validation error and returned " + rows + " patient rows instead of rejecting invalid Patient ID.");
    }

    @Then("Future Date Of Birth should be rejected with a validation message")
    public void future_dob_should_be_rejected() {
        List<String> errs = page().getVisibleFieldValidationErrors();
        int rows = page().getResultRowCount();
        Assert.assertTrue(!errs.isEmpty() || rows == 0,
            "[SEARCH PATIENT QUESTIONNAIRE BUG - SPQ36] Searching with future DOB ('12/31/2099') was accepted with no validation error and returned " + rows + " patient rows.");
    }

    @Then("Spaces-only First Name should be rejected instead of returning all patients")
    public void spaces_only_first_name_should_be_rejected() {
        List<String> errs = page().getVisibleFieldValidationErrors();
        int rows = page().getResultRowCount();
        Assert.assertTrue(!errs.isEmpty() || rows == 0,
            "[SEARCH PATIENT QUESTIONNAIRE BUG - SPQ37] Searching with spaces-only First Name ('   ') showed no validation error and returned " + rows + " patient rows.");
    }

    @Then("Results table headers and practice banner should have no spelling typos or numeric Practice ID")
    public void table_headers_and_banner_should_have_no_typos() {
        List<String> headers = page().getTableColumnHeaders();
        String banner = page().getHeaderPracticeBannerText();
        boolean hasTypo = headers.stream().anyMatch(h -> h.equalsIgnoreCase("QUESTIONARIE"));
        boolean hasNumericPractice = banner.contains("Practice 10002806");
        Assert.assertTrue(!hasTypo && !hasNumericPractice,
            "[SEARCH PATIENT QUESTIONNAIRE BUG - SPQ38] UI issues: Table headers=" + headers
                + " (misspelled 'QUESTIONARIE'), Header banner='" + banner + "' (shows numeric Practice ID instead of 'NEW VALUE HOSPITAL').");
    }
}
