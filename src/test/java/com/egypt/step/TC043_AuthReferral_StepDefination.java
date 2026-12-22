package com.egypt.step;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.openqa.selenium.WebDriver;
import org.testng.Assert;
import org.testng.asserts.SoftAssert;

import com.egypt.page.AuthReferralPage;
import com.egypt.page.ModifySearchAuthorizationPage;
import com.egypt.utills.BaseClass;
import com.egypt.utills.TestDataGenerator;

import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.qameta.allure.Allure;
import net.datafaker.Faker;

/**
 * Cucumber Step Definitions for Billing Details -> Auth/Referral
 * ("Request Authorization Referral" — {@code TC043_AuthReferral.feature}).
 *
 * <p>Covers automated scenarios {@code @AR001}-{@code @AR027} and
 * {@code @AR031}-{@code @AR047} using explicit {@code WebDriverWait},
 * {@link SoftAssert}, Datafaker ({@code AUTO_AR_} prefix for write-only E2E
 * records), and structured Allure diagnostics.</p>
 */
public class TC043_AuthReferral_StepDefination extends BaseClass {

    private static final Faker FAKER = new Faker(Locale.ENGLISH);
    private static final DateTimeFormatter US_DATE_FMT = DateTimeFormatter.ofPattern("MM/dd/yyyy");

    private AuthReferralPage authPage;

    // Scenario-scoped state
    private String lastCreatedRefPhysicianFullName;
    private String lastCreatedRefPhysicianLastName;
    private String lastCreatedRefNpi;
    private String lastSelectedRenderingPhysician;
    private String lastServiceDateSubmitted;
    private String lastSubmitToast;
    private boolean lastSubmitSuccessToastMatched;

    private WebDriver activeDriver() {
        WebDriver current = getDriver();
        return current != null ? current : driver;
    }

    private AuthReferralPage page() {
        if (authPage == null) {
            authPage = new AuthReferralPage(activeDriver());
        }
        return authPage;
    }

    /** Formats key-value diagnostic fields into a single readable Allure text attachment. */
    private void attachDiagnostics(String title, Map<String, Object> fields) {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, Object> entry : fields.entrySet()) {
            if (sb.length() > 0) {
                sb.append('\n');
            }
            sb.append(entry.getKey()).append('=').append(entry.getValue());
        }
        Allure.addAttachment(title, sb.toString());
    }

    private void attachDiagnostics(String title, Object... keyValuePairs) {
        Map<String, Object> fields = new LinkedHashMap<>();
        for (int i = 0; i + 1 < keyValuePairs.length; i += 2) {
            fields.put(String.valueOf(keyValuePairs[i]), keyValuePairs[i + 1]);
        }
        attachDiagnostics(title, fields);
    }

    private String resolveToken(String raw) {
        if (raw == null) {
            return "";
        }
        return "[SPACES]".equals(raw.trim()) ? "   " : raw;
    }

    private String generateAutoArName(String seed, int maxLen) {
        String clean = seed == null ? "" : seed.replaceAll("[^A-Za-z]", "");
        if (clean.length() < 3) {
            clean = "Ref";
        }
        String combined = "AUTO_AR_" + clean + FAKER.number().digits(3);
        return combined.length() > maxLen ? combined.substring(0, maxLen) : combined;
    }

    private String generateValidNpi10() {
        return "1" + FAKER.number().digits(9);
    }

    private String generateEgyptMobile10() {
        String[] prefixes = { "10", "11", "12", "15" };
        return prefixes[FAKER.number().numberBetween(0, prefixes.length)] + FAKER.number().digits(8);
    }

    // ==================== Navigation & Initial Layout (@AR001, @AR002) ====================

    @When("User navigates to Billing Details Auth Referral page")
    public void user_navigates_to_billing_details_auth_referral_page() {
        authPage = new AuthReferralPage(activeDriver());
        authPage.navigateToAuthReferral();
        Assert.assertTrue(authPage.isAuthReferralPageLoaded(),
                "Request Authorization Referral page did not load. Current URL: " + getApplnUrl());
    }

    @Then("Request Authorization Referral initial layout and all 5 Diagnosis and 5 Procedure slots should be visible")
    public void request_auth_referral_initial_layout_should_be_visible() {
        SoftAssert softAssert = new SoftAssert();
        boolean heading = page().isHeadingVisible();
        boolean selectBtn = page().isSelectPatientButtonVisible();
        boolean submitBtn = page().isSubmitButtonVisible();
        boolean cancelBtn = page().isCancelButtonVisible();
        boolean diag5 = page().areAllFiveDiagnosisSlotsPresent();
        boolean cpt5 = page().areAllFiveProcedureSlotsPresent();
        boolean overflow = page().hasHorizontalOverflow();

        attachDiagnostics("@AR001 Initial Layout Diagnostics",
                "URL", getApplnUrl(),
                "HeadingVisible", heading,
                "SelectPatientVisible", selectBtn,
                "SubmitVisible", submitBtn,
                "CancelVisible", cancelBtn,
                "All5DiagSlotsPresent", diag5,
                "All5CptSlotsPresent", cpt5,
                "HorizontalOverflow", overflow);

        softAssert.assertTrue(heading, "Expected heading 'Request Authorization Referral' to be visible.");
        softAssert.assertTrue(selectBtn, "Expected 'Select Patient' button to be visible.");
        softAssert.assertTrue(submitBtn, "Expected 'Submit' button to be visible.");
        softAssert.assertTrue(cancelBtn, "Expected 'Cancel' button to be visible.");
        softAssert.assertTrue(diag5, "Expected all 5 Diagnosis (#diag1-#diag5) inputs and ICD buttons.");
        softAssert.assertTrue(cpt5, "Expected all 5 Procedure (#cptcd1-#cptcd5) inputs and CPT buttons.");
        softAssert.assertFalse(overflow, "Unexpected horizontal layout overflow on initial page load.");
        softAssert.assertAll();
    }

    @Then("Request Authorization Referral should show expected defaults and enforce read-only on Patient Name and Insurance Name")
    public void request_auth_referral_should_show_expected_defaults_and_readonly() {
        SoftAssert softAssert = new SoftAssert();
        String patName = page().getPatientNameValue();
        boolean patReadOnly = page().isPatientNameReadOnly();
        boolean patAcceptsTyping = page().attemptTypeIntoPatientName("HACK");
        String insName = page().getInsuranceNameValue();
        boolean insReadOnly = page().isInsuranceNameReadOnly();
        boolean insAcceptsTyping = page().attemptTypeIntoInsuranceName("HACK");
        String reqCate = page().getSelectedHealthServiceRequest();
        String certCode = page().getSelectedHealthServiceCertification();
        String serviceDate = page().getServiceDateValue();
        String expectedToday = LocalDate.now().format(US_DATE_FMT);
        String noVisits = page().getNoOfVisitsValue();
        boolean addNewChecked = page().isAddNewReferringChecked();

        attachDiagnostics("@AR002 Defaults & Read-Only Diagnostics",
                "PatientName", "'" + patName + "' (readOnly=" + patReadOnly + ", acceptedTyping=" + patAcceptsTyping + ")",
                "InsuranceName", "'" + insName + "' (readOnly=" + insReadOnly + ", acceptedTyping=" + insAcceptsTyping + ")",
                "HealthServiceRequest", reqCate,
                "HealthServiceCertification", certCode,
                "ServiceDate", serviceDate + " (expectedToday=" + expectedToday + ")",
                "NoOfVisits", noVisits,
                "AddNewChecked", addNewChecked);

        softAssert.assertEquals(patName, "", "Expected initial #patname to be empty.");
        softAssert.assertTrue(patReadOnly && !patAcceptsTyping, "Expected #patname to enforce read-only.");
        softAssert.assertEquals(insName, "SelfPay", "Expected initial Insurance Name default to be 'SelfPay'.");
        softAssert.assertTrue(insReadOnly && !insAcceptsTyping, "Expected Insurance Name to enforce read-only.");
        softAssert.assertEquals(reqCate, "Admission Review", "Unexpected default Health Service Request.");
        softAssert.assertEquals(certCode, "Appeal - Immediate", "Unexpected default Health Service Certification.");
        softAssert.assertTrue(serviceDate.matches("^\\d{2}/\\d{2}/\\d{4}$"),
                "Expected #servicedate in MM/DD/YYYY format, got '" + serviceDate + "'.");
        softAssert.assertEquals(noVisits, "1", "Expected default #novisit to be '1'.");
        softAssert.assertFalse(addNewChecked, "Expected 'Add New' checkbox to start unchecked.");
        softAssert.assertAll();
    }

    // ==================== Select Patient Modal (@AR003 - @AR008, @AR046, @AR047) ====================

    @When("User searches and selects Auth Referral patient ID {string} from modal")
    public void user_searches_and_selects_auth_referral_patient_id_from_modal(String patientId) {
        page().searchAndSelectPatient(patientId);
    }

    @Then("Auth Referral fields should auto-populate for patient {string} with read-only Patient Name and Insurance Name")
    public void auth_referral_fields_should_auto_populate_for_patient(String expectedNameFragment) {
        SoftAssert softAssert = new SoftAssert();
        String patName = page().getPatientNameValue();
        String insName = page().getInsuranceNameValue();
        String doid = page().getSelectedRenderingPhysician();
        String loid = page().getSelectedLocation();
        boolean patReadOnly = page().isPatientNameReadOnly();
        boolean insReadOnly = page().isInsuranceNameReadOnly();

        attachDiagnostics("@AR003 Auto-Population Diagnostics",
                "PatientName", patName,
                "InsuranceName", insName,
                "RenderingPhysician", doid,
                "Location", loid,
                "PatientNameReadOnly", patReadOnly,
                "InsuranceNameReadOnly", insReadOnly);

        softAssert.assertFalse(page().isSelectPatientModalOpen(), "Select Patient modal should auto-close after Select.");
        softAssert.assertTrue(patName.toLowerCase(Locale.ROOT).contains(expectedNameFragment.toLowerCase(Locale.ROOT)),
                "Expected #patname to contain '" + expectedNameFragment + "', got '" + patName + "'.");
        softAssert.assertFalse(insName.isEmpty(), "Expected Insurance Name to auto-populate (non-empty).");
        softAssert.assertFalse(doid.isEmpty() || "Select One".equalsIgnoreCase(doid),
                "Expected Rendering Physician (#doid) to auto-populate, got '" + doid + "'.");
        softAssert.assertFalse(loid.isEmpty() || "Select One".equalsIgnoreCase(loid),
                "Expected Location (#loid) to auto-populate, got '" + loid + "'.");
        softAssert.assertTrue(patReadOnly, "#patname must remain read-only after selection.");
        softAssert.assertTrue(insReadOnly, "Insurance Name must remain read-only after selection.");
        softAssert.assertAll();
    }

    @When("User searches Auth Referral Select Patient modal by {string} with value {string}")
    public void user_searches_auth_referral_modal_by_filter(String filterField, String filterValue) {
        page().openSelectPatientModal();
        switch (filterField.trim()) {
            case "firstName":
                page().enterModalFirstName(filterValue);
                break;
            case "lastName":
                page().enterModalLastName(filterValue);
                break;
            case "ssn":
                page().enterModalNationalId(filterValue);
                break;
            case "usrname":
                page().enterModalUsername(filterValue);
                break;
            case "medno":
                page().enterModalMedNo(filterValue);
                break;
            default:
                throw new IllegalArgumentException("Unsupported Select Patient modal filter: " + filterField);
        }
        page().clickModalSearch();
    }

    @Then("Auth Referral Select Patient modal should display matching rows with expected table headers")
    public void auth_referral_modal_should_display_matching_rows_with_headers() {
        SoftAssert softAssert = new SoftAssert();
        List<String> headers = page().getModalTableHeaders();
        int rowCount = page().getModalResultRowCount();
        attachDiagnostics("@AR004 Modal Alternate Filter Search Diagnostics",
                "Headers", headers,
                "RowCount", rowCount,
                "FirstRow", rowCount > 0 ? page().getModalResultRowTexts().get(0) : "");

        for (String expected : Arrays.asList("PID", "Patient Name", "National ID", "DOB", "Insurance", "Action")) {
            softAssert.assertTrue(headers.stream().anyMatch(h -> h.equalsIgnoreCase(expected)),
                    "Expected modal table header '" + expected + "', actual headers=" + headers);
        }
        softAssert.assertTrue(rowCount >= 1, "Expected at least 1 matching patient row in Select Patient modal.");
        softAssert.assertAll();
    }

    @Then("Filling all Auth Referral Select Patient modal filters and clicking Clear should reset inputs while keeping the modal open")
    public void filling_all_modal_filters_and_clicking_clear_should_reset_and_keep_modal_open() {
        page().openSelectPatientModal();
        page().enterModalPatientId("12345");
        page().enterModalFirstName("TestFirst");
        page().enterModalLastName("TestLast");
        page().enterModalNationalId("29901011234567");
        page().enterModalUsername("testusr");
        page().enterModalMedNo("MRN999");

        page().clickModalClear();
        boolean stillOpen = page().isSelectPatientModalOpen();

        Map<String, Object> diag = new LinkedHashMap<>();
        diag.put("ModalRemainedOpenAfterClear", stillOpen);

        if (!stillOpen) {
            attachDiagnostics("@AR005 Modal Clear Defect Diagnostics", diag);
            Assert.fail("UI DEFECT (@AR005): Clicking 'Clear' inside Select Patient modal unexpectedly dismissed/closed the modal instead of resetting filters in place.");
        }

        SoftAssert softAssert = new SoftAssert();
        for (String id : Arrays.asList("pid", "firstName", "lastName", "ssn", "usrname", "medno")) {
            String val = page().getModalInputValue(id);
            diag.put("AfterClear_" + id, "'" + val + "'");
            softAssert.assertEquals(val, "", "Expected modal input #" + id + " to reset to empty after Clear.");
        }
        attachDiagnostics("@AR005 Modal Clear Diagnostics", diag);
        softAssert.assertAll();
    }

    @Then("Toggling Select By radio between Statement and Regular Search in Auth Referral modal should work cleanly for patient {string}")
    public void toggling_select_by_radio_in_modal_should_work_cleanly(String patientId) {
        page().openSelectPatientModal();
        SoftAssert softAssert = new SoftAssert();

        softAssert.assertTrue(page().isModalSearchBySelected("Regular Search"), "Expected Regular Search selected initially.");
        page().selectModalSearchBy("Statement");
        softAssert.assertTrue(page().isModalSearchBySelected("Statement"), "Expected Statement radio to become selected.");
        page().selectModalSearchBy("Regular Search");
        softAssert.assertTrue(page().isModalSearchBySelected("Regular Search"), "Expected Regular Search to re-select.");

        page().enterModalPatientId(patientId);
        page().clickModalSearch();
        int rows = page().getModalResultRowCount();
        String toast = page().getVisibleToastTextNow();

        attachDiagnostics("@AR006 Modal Select By Radio Diagnostics",
                "PatientId", patientId,
                "RowsAfterToggleSearch", rows,
                "Toast", "'" + toast + "'");

        softAssert.assertTrue(rows >= 1, "Expected modal search to stay usable after Select By radio toggle.");
        softAssert.assertFalse(page().isServerErrorText(toast, page().getVisibleFormValidationErrors()),
                "Unexpected error toast after Select By toggle: '" + toast + "'");
        softAssert.assertAll();
    }

    @Then("Searching Auth Referral Select Patient modal with negative Patient ID {string} should render clean empty state without error toasts")
    public void searching_modal_with_negative_pid_should_render_clean_empty_state(String rawPid) {
        String query = resolveToken(rawPid);
        page().openSelectPatientModal();
        page().enterModalPatientId(query);
        page().clickModalSearch();

        int rows = page().getModalResultRowCount();
        boolean emptyState = page().isModalEmptyStateVisible();
        List<String> inlineErrors = page().getVisibleFormValidationErrors();
        String toast = page().getVisibleToastTextNow();
        boolean serverErr = page().isServerErrorText(toast, inlineErrors);

        attachDiagnostics("@AR007 Negative Modal Search (" + rawPid + ")",
                "Query", "'" + query + "'",
                "RowCount", rows,
                "EmptyState", emptyState,
                "ServerError", serverErr,
                "InlineErrors", inlineErrors,
                "Toast", "'" + toast + "'");

        SoftAssert softAssert = new SoftAssert();
        softAssert.assertFalse(serverErr,
                "DEFECT (@AR007): Negative Patient ID search '" + rawPid + "' triggered an error toast: '" + toast + "'.");
        if (!query.trim().isEmpty()) {
            softAssert.assertEquals(rows, 0,
                    "Expected 0 rows for negative Patient ID '" + rawPid + "', found " + rows + ".");
            softAssert.assertTrue(emptyState || !inlineErrors.isEmpty(),
                    "Expected clean empty state or inline validation for '" + rawPid + "'.");
        }
        softAssert.assertAll();
    }

    @Then("Re-selecting Auth Referral patient ID {string} should overwrite Patient Name, Insurance Name, Rendering Physician, and Location cleanly")
    public void reselecting_second_patient_should_overwrite_fields(String secondPatientId) {
        String firstPat = page().getPatientNameValue();
        String firstIns = page().getInsuranceNameValue();
        String firstDoid = page().getSelectedRenderingPhysician();
        String firstLoid = page().getSelectedLocation();

        page().searchAndSelectPatient(secondPatientId);

        String secondPat = page().getPatientNameValue();
        String secondIns = page().getInsuranceNameValue();
        String secondDoid = page().getSelectedRenderingPhysician();
        String secondLoid = page().getSelectedLocation();

        attachDiagnostics("@AR008 Re-Select Patient Overwrite Diagnostics",
                "FirstPatient", firstPat + " | Ins=" + firstIns + " | doid=" + firstDoid + " | loid=" + firstLoid,
                "SecondPatient(" + secondPatientId + ")", secondPat + " | Ins=" + secondIns + " | doid=" + secondDoid + " | loid=" + secondLoid);

        SoftAssert softAssert = new SoftAssert();
        softAssert.assertFalse(secondPat.isEmpty(), "Second patient #patname should not be empty.");
        softAssert.assertNotEquals(secondPat, firstPat,
                "DEFECT: Re-selecting patient " + secondPatientId + " did not update #patname from '" + firstPat + "'.");
        softAssert.assertFalse(secondIns.isEmpty(), "Second patient Insurance Name should be populated.");
        softAssert.assertFalse(secondDoid.isEmpty() || "Select One".equalsIgnoreCase(secondDoid),
                "Second patient Rendering Physician should be populated.");
        softAssert.assertFalse(secondLoid.isEmpty() || "Select One".equalsIgnoreCase(secondLoid),
                "Second patient Location should be populated.");
        softAssert.assertAll();
    }

    // ==================== Core Dropdowns, Overrides & Service Date (@AR009 - @AR012) ====================

    @Then("Cycling Health Service Request through {string} should persist each selection cleanly")
    public void cycling_health_service_request_options(String csvOptions) {
        SoftAssert softAssert = new SoftAssert();
        Map<String, Object> diag = new LinkedHashMap<>();
        String initialVisits = page().getNoOfVisitsValue();
        for (String opt : csvOptions.split(",")) {
            String trimmed = opt.trim();
            page().selectHealthServiceRequest(trimmed);
            String actual = page().getSelectedHealthServiceRequest();
            diag.put("Selected_" + trimmed, actual);
            softAssert.assertEquals(actual, trimmed, "Health Service Request did not retain '" + trimmed + "'.");
        }
        softAssert.assertEquals(page().getNoOfVisitsValue(), initialVisits,
                "Cycling Health Service Request unexpectedly altered #novisit.");
        attachDiagnostics("@AR009 Health Service Request Options", diag);
        softAssert.assertAll();
    }

    @Then("Cycling Health Service Certification through {string} should persist each selection cleanly")
    public void cycling_health_service_certification_options(String csvOptions) {
        SoftAssert softAssert = new SoftAssert();
        Map<String, Object> diag = new LinkedHashMap<>();
        for (String opt : csvOptions.split(",")) {
            String trimmed = opt.trim();
            page().selectHealthServiceCertification(trimmed);
            String actual = page().getSelectedHealthServiceCertification();
            diag.put("Selected_" + trimmed, actual);
            softAssert.assertEquals(actual, trimmed, "Health Service Certification did not retain '" + trimmed + "'.");
        }
        attachDiagnostics("@AR010 Health Service Certification Options", diag);
        softAssert.assertAll();
    }

    @Then("Overriding Rendering Physician and Location manually should retain the selected values")
    public void overriding_rendering_physician_and_location_manually_should_retain_values() {
        String initialDoid = page().getSelectedRenderingPhysician();
        String initialLoid = page().getSelectedLocation();

        String newDoid = page().selectDifferentRenderingPhysician(initialDoid);
        String newLoid = page().selectDifferentLocation(initialLoid);

        String actualDoid = page().getSelectedRenderingPhysician();
        String actualLoid = page().getSelectedLocation();

        attachDiagnostics("@AR011 Physician & Location Override Diagnostics",
                "InitialDoid", initialDoid, "OverriddenDoid", actualDoid,
                "InitialLoid", initialLoid, "OverriddenLoid", actualLoid);

        SoftAssert softAssert = new SoftAssert();
        softAssert.assertEquals(actualDoid, newDoid, "Manual override on Rendering Physician (#doid) did not stick.");
        softAssert.assertNotEquals(actualDoid, initialDoid, "Rendering Physician should differ from auto-populated default.");
        softAssert.assertEquals(actualLoid, newLoid, "Manual override on Location (#loid) did not stick.");
        softAssert.assertNotEquals(actualLoid, initialLoid, "Location should differ from auto-populated default.");
        softAssert.assertAll();
    }

    @Then("Testing past, future, and malformed Service Date values should work without crashing the form")
    public void testing_service_date_past_future_and_malformed_values() {
        SoftAssert softAssert = new SoftAssert();
        String yesterday = LocalDate.now().minusDays(1).format(US_DATE_FMT);
        String plus30 = LocalDate.now().plusDays(30).format(US_DATE_FMT);

        page().enterServiceDate(yesterday);
        String actualPast = page().getServiceDateValue();

        page().enterServiceDate(plus30);
        String actualFuture = page().getServiceDateValue();

        page().enterServiceDate("99/99/ABCD");
        String actualMalformed = page().getServiceDateValue();
        boolean pageStillAlive = page().isAuthReferralPageLoaded();
        boolean serverErr = page().isErrorToastVisibleNow();

        attachDiagnostics("@AR012 Service Date Diagnostics",
                "PastTyped", yesterday + " -> '" + actualPast + "'",
                "FutureTyped", plus30 + " -> '" + actualFuture + "'",
                "MalformedTyped", "99/99/ABCD -> '" + actualMalformed + "'",
                "PageStillLoaded", pageStillAlive,
                "ErrorToast", serverErr);

        softAssert.assertEquals(actualPast, yesterday, "Expected yesterday's date to be accepted in #servicedate.");
        softAssert.assertEquals(actualFuture, plus30, "Expected +30 days date to be accepted in #servicedate.");
        softAssert.assertTrue(pageStillAlive, "Form crashed or unloaded after malformed date input.");
        softAssert.assertFalse(serverErr, "Malformed date input triggered unexpected error toast.");
        softAssert.assertAll();
    }

    // ==================== ICD & CPT Lookup Modals (@AR013 - @AR019, @AR035 - @AR038) ====================

    @When("User looks up and selects ICD code {string} for Diagnosis slot {int}")
    public void user_looks_up_and_selects_icd_code_for_slot(String code, int slot) {
        page().lookupAndSelectIcdForSlot(slot, code);
    }

    @Then("Auth Referral Diagnosis slot {int} should contain {string}")
    public void auth_referral_diagnosis_slot_should_contain(int slot, String expectedCode) {
        String actual = page().getDiagnosisValue(slot);
        Assert.assertTrue(actual.equalsIgnoreCase(expectedCode) || actual.toUpperCase(Locale.ROOT).startsWith(expectedCode.toUpperCase(Locale.ROOT)),
                "Expected Diagnosis slot " + slot + " to contain '" + expectedCode + "', got '" + actual + "'.");
    }

    @Then("Populating Diagnosis slot 1 with {string}, slot 2 with {string}, and verifying slot 5 modal opens should keep slots isolated")
    public void populating_multiple_diagnosis_slots_should_keep_isolation(String code1, String code2) {
        String picked1 = page().lookupAndSelectIcdForSlot(1, code1);
        String picked2 = page().lookupAndSelectIcdForSlot(2, code2);
        page().openIcdModalForSlot(5);
        boolean slot5Opened = page().isIcdModalOpen();
        page().closeIcdModalViaX();

        String actual1 = page().getDiagnosisValue(1);
        String actual2 = page().getDiagnosisValue(2);
        String actual5 = page().getDiagnosisValue(5);

        attachDiagnostics("@AR014 Multi-Diagnosis Isolation",
                "Slot1", actual1, "Slot2", actual2, "Slot5ModalOpened", slot5Opened, "Slot5Value", "'" + actual5 + "'");

        SoftAssert softAssert = new SoftAssert();
        softAssert.assertEquals(actual1, picked1, "Diagnosis slot 1 was overwritten when populating slot 2.");
        softAssert.assertEquals(actual2, picked2, "Diagnosis slot 2 did not retain selected code.");
        softAssert.assertTrue(slot5Opened, "ICD modal did not open for Diagnosis slot 5.");
        softAssert.assertEquals(actual5, "", "Closing slot 5 modal without selecting should leave #diag5 empty.");
        softAssert.assertAll();
    }

    @Then("Using ICD modal quick-filter tags {string} and {string} for Diagnosis slot 1 should refresh results cleanly")
    public void using_icd_modal_quick_filter_tags(String letterTag, String allTag) {
        page().openIcdModalForSlot(1);
        page().clickIcdAlphabetTag(letterTag);
        List<String> letterCodes = page().getVisibleIcdCodes();

        page().clickIcdAlphabetTag(allTag);
        List<String> allCodes = page().getVisibleIcdCodes();
        String toast = page().getVisibleToastTextNow();
        page().closeIcdModalViaX();

        attachDiagnostics("@AR015 ICD Quick-Filter Tags",
                "LetterTag(" + letterTag + ")_Count", letterCodes.size(),
                "LetterTag_Sample", letterCodes.isEmpty() ? "[]" : letterCodes.subList(0, Math.min(3, letterCodes.size())),
                "AllTag_Count", allCodes.size(),
                "Toast", "'" + toast + "'");

        SoftAssert softAssert = new SoftAssert();
        softAssert.assertFalse(page().isServerErrorText(toast, page().getVisibleFormValidationErrors()),
                "Unexpected error toast when clicking ICD filter tags: '" + toast + "'");
        softAssert.assertTrue(letterCodes.size() > 0 || allCodes.size() > 0,
                "Expected ICD table to display codes after using quick-filter tags.");
        softAssert.assertAll();
    }

    @Then("Searching ICD modal for non-existent code {string} should show empty state without error toast")
    public void searching_icd_modal_for_non_existent_code(String fakeCode) {
        page().openIcdModalForSlot(1);
        page().searchIcdCode("Search by Code", fakeCode);
        int count = page().getIcdResultCount();
        String toast = page().getVisibleToastTextNow();
        boolean err = page().isErrorToastVisibleNow();
        page().closeIcdModalViaX();

        attachDiagnostics("@AR016 ICD Negative Search",
                "Query", fakeCode, "ResultCount", count, "ErrorToast", err, "Toast", "'" + toast + "'");

        SoftAssert softAssert = new SoftAssert();
        softAssert.assertEquals(count, 0, "Expected 0 ICD results for '" + fakeCode + "'.");
        softAssert.assertFalse(err, "Unexpected error toast for non-existent ICD code '" + fakeCode + "': '" + toast + "'");
        softAssert.assertAll();
    }

    @When("User looks up and adds CPT code {string} for Procedure slot {int}")
    public void user_looks_up_and_adds_cpt_code_for_slot(String code, int slot) {
        page().lookupAndAddCptForSlot(slot, code);
    }

    @Then("Auth Referral Procedure slot {int} should contain {string}")
    public void auth_referral_procedure_slot_should_contain(int slot, String expectedCode) {
        Assert.assertEquals(page().getProcedureValue(slot), expectedCode,
                "Unexpected CPT code in Procedure slot " + slot + ".");
    }

    @Then("Populating Procedure slot 1 with {string} and slot 2 with a distinct CPT code should keep slots isolated")
    public void populating_multiple_procedure_slots_should_keep_isolation(String code1) {
        page().lookupAndAddCptForSlot(1, code1);
        page().openCptModalForSlot(2);
        String code2 = page().addNthNonBlankCptFromModal(1);

        String actual1 = page().getProcedureValue(1);
        String actual2 = page().getProcedureValue(2);

        attachDiagnostics("@AR018 Multi-Procedure Isolation",
                "Slot1", actual1, "Slot2", actual2);

        SoftAssert softAssert = new SoftAssert();
        softAssert.assertEquals(actual1, code1, "Procedure slot 1 was overwritten when populating slot 2.");
        softAssert.assertEquals(actual2, code2, "Procedure slot 2 did not retain added code.");
        softAssert.assertAll();
    }

    @Then("Searching CPT modal for non-existent code {string} should show empty state without error toast")
    public void searching_cpt_modal_for_non_existent_code(String fakeCode) {
        page().openCptModalForSlot(1);
        page().searchCptByCode(fakeCode);
        int count = page().getNonBlankCptRowCount();
        String toast = page().getVisibleToastTextNow();
        boolean err = page().isErrorToastVisibleNow();
        page().closeCptModalViaX();

        attachDiagnostics("@AR019 CPT Negative Search",
                "Query", fakeCode, "NonBlankResultCount", count, "ErrorToast", err, "Toast", "'" + toast + "'");

        SoftAssert softAssert = new SoftAssert();
        softAssert.assertEquals(count, 0, "Expected 0 non-blank CPT results for '" + fakeCode + "'.");
        softAssert.assertFalse(err, "Unexpected error toast for non-existent CPT code '" + fakeCode + "': '" + toast + "'");
        softAssert.assertAll();
    }

    @Then("Populating all 5 Diagnosis slots using ICD prefixes {string} and all 5 Procedure slots via CPT modal should keep all 10 codes isolated without layout breakage")
    public void populating_all_5_diag_and_5_cpt_slots_should_keep_isolation(String icdPrefixesCsv) {
        SoftAssert softAssert = new SoftAssert();
        Map<String, Object> diag = new LinkedHashMap<>();
        List<String> chosenDiags = new ArrayList<>();
        List<String> chosenCpts = new ArrayList<>();
        String[] prefixes = icdPrefixesCsv.split(",");

        for (int slot = 1; slot <= 5; slot++) {
            String prefix = prefixes[(slot - 1) % prefixes.length].trim();
            page().openIcdModalForSlot(slot);
            page().searchIcdCode("Search by Code", prefix);
            String code = page().selectNthVisibleIcdCode(0);
            chosenDiags.add(code);
        }
        for (int slot = 1; slot <= 5; slot++) {
            page().openCptModalForSlot(slot);
            String code = page().addNthNonBlankCptFromModal(slot - 1);
            chosenCpts.add(code);
        }

        for (int slot = 1; slot <= 5; slot++) {
            String actualDiag = page().getDiagnosisValue(slot);
            String actualCpt = page().getProcedureValue(slot);
            diag.put("Diag" + slot, actualDiag);
            diag.put("Cpt" + slot, actualCpt);
            softAssert.assertEquals(actualDiag, chosenDiags.get(slot - 1), "Diagnosis slot " + slot + " did not retain code.");
            softAssert.assertEquals(actualCpt, chosenCpts.get(slot - 1), "Procedure slot " + slot + " did not retain code.");
        }
        boolean overflow = page().hasHorizontalOverflow();
        diag.put("HorizontalOverflow", overflow);
        attachDiagnostics("@AR035 All 10 ICD & CPT Slots", diag);
        softAssert.assertFalse(overflow, "Horizontal overflow detected after populating all 10 diagnosis/procedure slots.");
        softAssert.assertAll();
    }

    @Then("Entering duplicate ICD {string} across slots 1-2 and duplicate CPT {string} across slots 1-2 should be handled cleanly without duplicate-key crash")
    public void entering_duplicate_icd_and_cpt_codes_should_handle_cleanly(String dupIcd, String dupCpt) {
        page().lookupAndSelectIcdForSlot(1, dupIcd);
        page().lookupAndSelectIcdForSlot(2, dupIcd);
        page().lookupAndAddCptForSlot(1, dupCpt);
        page().lookupAndAddCptForSlot(2, dupCpt);

        String d1 = page().getDiagnosisValue(1);
        String d2 = page().getDiagnosisValue(2);
        String c1 = page().getProcedureValue(1);
        String c2 = page().getProcedureValue(2);
        List<String> inlineErrors = page().getVisibleFormValidationErrors();
        String toast = page().getVisibleToastTextNow();
        boolean serverErr = page().isServerErrorText(toast, inlineErrors);

        attachDiagnostics("@AR036 Duplicate ICD & CPT Entry",
                "Diag1", d1, "Diag2", d2, "Cpt1", c1, "Cpt2", c2,
                "InlineErrors", inlineErrors, "Toast", "'" + toast + "'", "ServerError", serverErr);

        SoftAssert softAssert = new SoftAssert();
        softAssert.assertFalse(serverErr, "Duplicate ICD/CPT entry caused an unhandled error toast: '" + toast + "'");
        softAssert.assertTrue(page().isAuthReferralPageLoaded(), "Form became unresponsive after duplicate code entry.");
        softAssert.assertAll();
    }

    @Then("Typing invalid manual code {string} directly into Diagnosis 1 and Procedure 1 and submitting should validate or handle cleanly")
    public void typing_invalid_manual_code_and_submitting(String invalidCode) {
        page().enterDiagnosisDirectly(1, invalidCode);
        page().enterProcedureDirectly(1, invalidCode);
        page().clickSubmit();
        String outcome = page().waitForSubmitOutcomeToastOrErrors();
        List<String> errors = page().getVisibleFormValidationErrors();
        String toast = page().getVisibleToastTextNow();
        boolean serverErr = page().isServerErrorText(toast, errors);

        attachDiagnostics("@AR037 Direct Manual Invalid Code Submit",
                "TypedCode", invalidCode,
                "Outcome", outcome,
                "InlineErrors", errors,
                "Toast", "'" + toast + "'",
                "ServerError", serverErr);

        Assert.assertFalse(serverErr,
                "DEFECT (@AR037): Manual invalid ICD/CPT code '" + invalidCode + "' triggered a server/500 error: '" + toast + "'.");
    }

    @Then("Opening and closing Select Patient, ICD, and CPT modals via X and Escape should preserve existing field values")
    public void opening_and_closing_modals_via_x_and_escape_should_preserve_values() {
        String patBefore = page().getPatientNameValue();
        String diagBefore = page().lookupAndSelectIcdForSlot(1, "E11");
        String cptBefore = page().lookupAndAddCptForSlot(1, "1124F");

        // Close Select Patient via X and Escape
        page().openSelectPatientModal();
        page().closeSelectPatientModalViaX();
        page().openSelectPatientModal();
        page().closeModalViaEscape(page().getSelectPatientModalLocator());

        // Close ICD modal via X and Escape
        page().openIcdModalForSlot(1);
        page().closeIcdModalViaX();
        page().openIcdModalForSlot(1);
        page().closeModalViaEscape(page().getIcdModalLocator());

        // Close CPT modal via X and Escape
        page().openCptModalForSlot(1);
        page().closeCptModalViaX();
        page().openCptModalForSlot(1);
        page().closeModalViaEscape(page().getCptModalLocator());

        SoftAssert softAssert = new SoftAssert();
        softAssert.assertEquals(page().getPatientNameValue(), patBefore, "Closing modals altered #patname.");
        softAssert.assertEquals(page().getDiagnosisValue(1), diagBefore, "Closing modals altered #diag1.");
        softAssert.assertEquals(page().getProcedureValue(1), cptBefore, "Closing modals altered #cptcd1.");
        softAssert.assertFalse(page().isSelectPatientModalOpen(), "Select Patient modal remained open.");
        softAssert.assertFalse(page().isIcdModalOpen(), "ICD modal remained open.");
        softAssert.assertFalse(page().isCptModalOpen(), "CPT modal remained open.");
        softAssert.assertAll();
    }

    // ==================== Referring Physician "Add New" Nested Form (@AR020 - @AR022, @AR031 - @AR034) ====================

    @Then("Toggling Add New Referring Physician should disable dropdown, mount all 9 fields with required names, and unmount cleanly")
    public void toggling_add_new_referring_physician_should_mount_and_unmount_cleanly() {
        SoftAssert softAssert = new SoftAssert();

        page().setAddNewReferringChecked(true);
        boolean disabledWhenChecked = page().isReferringPhysicianDisabled();
        boolean all9Visible = page().areAllNineNewReferringFieldsVisible();
        boolean namesMarkedRequired = page().areNewReferringNameFieldsMarkedRequired();

        page().setAddNewReferringChecked(false);
        boolean all9Hidden = page().areAllNineNewReferringFieldsHidden();
        boolean reEnabledWhenUnchecked = !page().isReferringPhysicianDisabled();
        List<String> staleErrors = page().getVisibleFormValidationErrors();

        attachDiagnostics("@AR020 Add New Toggle Diagnostics",
                "DisabledWhenChecked", disabledWhenChecked,
                "All9FieldsVisible", all9Visible,
                "NamesMarkedRequired", namesMarkedRequired,
                "All9FieldsHiddenAfterUncheck", all9Hidden,
                "ReEnabledAfterUncheck", reEnabledWhenUnchecked,
                "StaleErrors", staleErrors);

        softAssert.assertTrue(disabledWhenChecked, "Expected #refdoid dropdown to disable when Add New is checked.");
        softAssert.assertTrue(all9Visible, "Expected all 9 New Referring Physician fields (#dofnm..#npi) to appear.");
        softAssert.assertTrue(namesMarkedRequired, "Expected #dofnm and #dolnm labels to be marked required.");
        softAssert.assertTrue(all9Hidden, "Expected all 9 New Referring Physician fields to unmount when unchecked.");
        softAssert.assertTrue(reEnabledWhenUnchecked, "Expected #refdoid dropdown to re-enable when unchecked.");
        softAssert.assertTrue(staleErrors.isEmpty(), "Expected zero stale validation errors after unchecking Add New.");
        softAssert.assertAll();
    }

    @Then("Submitting Auth Referral with Add New Referring Physician firstName {string} and lastName {string} should block with validation errors")
    public void submitting_add_new_referring_missing_required_names(String firstName, String lastName) {
        page().setAddNewReferringChecked(true);
        if (!firstName.isEmpty()) {
            page().enterNewRefFirstName(firstName);
        }
        if (!lastName.isEmpty()) {
            page().enterNewRefLastName(lastName);
        }
        page().clickSubmit();

        List<String> errors = page().waitForValidationErrors();
        String toast = page().getVisibleToastTextNow();
        boolean savedUnexpectedly = toast.toLowerCase(Locale.ROOT).contains("saved successfully");

        attachDiagnostics("@AR021 Add New Mandatory Name Validation",
                "FirstName", "'" + firstName + "'",
                "LastName", "'" + lastName + "'",
                "InlineErrors", errors,
                "Toast", "'" + toast + "'",
                "SavedUnexpectedly", savedUnexpectedly);

        SoftAssert softAssert = new SoftAssert();
        softAssert.assertFalse(savedUnexpectedly,
                "DEFECT (@AR021): Form saved despite missing required Add New Referring Physician name!");
        softAssert.assertTrue(!errors.isEmpty() || !toast.isEmpty(),
                "DEFECT (@AR021): Expected validation feedback when required #dofnm/#dolnm is missing.");
        softAssert.assertAll();
    }

    @Then("Typing into Add New Referring Physician fields, unchecking, re-checking, and selecting existing Referring Physician should work cleanly")
    public void typing_unchecking_rechecking_add_new_should_work_cleanly() {
        SoftAssert softAssert = new SoftAssert();
        page().setAddNewReferringChecked(true);
        page().enterNewRefFirstName("AUTO_AR_TempF");
        page().enterNewRefLastName("AUTO_AR_TempL");

        page().setAddNewReferringChecked(false);
        softAssert.assertFalse(page().isReferringPhysicianDisabled(), "#refdoid should re-enable after unchecking.");

        page().setAddNewReferringChecked(true);
        String fnAfterRecheck = page().getNewRefFirstNameValue();
        String lnAfterRecheck = page().getNewRefLastNameValue();

        page().setAddNewReferringChecked(false);
        String chosenExisting = page().selectFirstAvailableReferringPhysician();
        List<String> staleErrors = page().getVisibleFormValidationErrors();

        attachDiagnostics("@AR022 Add New Toggle State Diagnostics",
                "AfterRecheck_FirstName", "'" + fnAfterRecheck + "'",
                "AfterRecheck_LastName", "'" + lnAfterRecheck + "'",
                "SelectedExistingRefPhysician", chosenExisting,
                "StaleErrors", staleErrors);

        softAssert.assertFalse(chosenExisting.isEmpty(), "Expected existing #refdoid selection to work after toggling Add New.");
        softAssert.assertTrue(staleErrors.isEmpty(), "Expected no stale validation errors after switching back to existing #refdoid.");
        softAssert.assertAll();
    }

    @Then("Testing NPI inputs {string} on Add New Referring Physician should validate format cleanly")
    public void testing_npi_inputs_on_add_new_referring(String csvNpis) {
        page().setAddNewReferringChecked(true);
        page().enterNewRefFirstName(generateAutoArName("NpiF", 16));
        page().enterNewRefLastName(generateAutoArName("NpiL", 16));

        SoftAssert softAssert = new SoftAssert();
        Map<String, Object> diag = new LinkedHashMap<>();
        for (String npi : csvNpis.split(",")) {
            String trimmed = npi.trim();
            page().enterNewRefNpi(trimmed);
            String domVal = page().getNewRefNpiValue();
            diag.put("Typed_" + trimmed, "'" + domVal + "' (len=" + domVal.length() + ")");
        }
        boolean overflow = page().hasHorizontalOverflow();
        diag.put("HorizontalOverflow", overflow);
        attachDiagnostics("@AR031 NPI Format & Length Diagnostics", diag);

        softAssert.assertTrue(page().isAuthReferralPageLoaded(), "Form became unresponsive during NPI boundary checks.");
        softAssert.assertFalse(overflow, "Unexpected horizontal overflow during NPI checks.");
        softAssert.assertFalse(page().isErrorToastVisibleNow(), "Unexpected error toast while testing NPI inputs.");
        softAssert.assertAll();
    }

    @Then("Testing Add New Referring Physician country prefix switch and Phone No inputs {string} should handle formatting cleanly")
    public void testing_phone_and_country_prefix_on_add_new_referring(String csvPhones) {
        page().setAddNewReferringChecked(true);
        String initialPrefix = page().getSelectedNewRefPhonePrefix();
        String switchedPrefix = page().selectDifferentNewRefPhonePrefix(initialPrefix);

        Map<String, Object> diag = new LinkedHashMap<>();
        diag.put("InitialPrefix", initialPrefix);
        diag.put("SwitchedPrefix", switchedPrefix);

        for (String phone : csvPhones.split(",")) {
            String trimmed = phone.trim();
            page().enterNewRefPhone(trimmed);
            diag.put("TypedPhone_" + trimmed, "'" + page().getNewRefPhoneValue() + "'");
        }
        attachDiagnostics("@AR032 Phone & Country Prefix Diagnostics", diag);

        SoftAssert softAssert = new SoftAssert();
        softAssert.assertNotEquals(switchedPrefix, initialPrefix, "Country prefix dropdown did not switch from '" + initialPrefix + "'.");
        softAssert.assertFalse(page().isErrorToastVisibleNow(), "Unexpected error toast during phone boundary inputs.");
        softAssert.assertAll();
    }

    @Then("Selecting Governorate and entering invalid {string} and valid {string} Postal Code on Add New Referring Physician should not crash form")
    public void testing_governorate_and_postal_code_on_add_new_referring(String invalidZip, String validZip) {
        page().setAddNewReferringChecked(true);
        String chosenGov = page().selectNewRefFirstAvailableGovernorate();
        String actualGov = page().getSelectedNewRefGovernorate();

        page().enterNewRefPostalCode(invalidZip);
        String domInvalidZip = page().getNewRefPostalCodeValue();

        page().enterNewRefPostalCode(validZip);
        String domValidZip = page().getNewRefPostalCodeValue();

        attachDiagnostics("@AR033 Governorate & Postal Code Diagnostics",
                "GovernorateSelected", actualGov,
                "InvalidZip(" + invalidZip + ")", "'" + domInvalidZip + "'",
                "ValidZip(" + validZip + ")", "'" + domValidZip + "'");

        SoftAssert softAssert = new SoftAssert();
        softAssert.assertEquals(actualGov, chosenGov, "Governorate selection did not persist.");
        softAssert.assertEquals(domValidZip, validZip, "Valid Postal Code did not populate cleanly.");
        softAssert.assertFalse(page().isErrorToastVisibleNow(), "Unexpected error toast on Governorate/Postal Code entry.");
        softAssert.assertAll();
    }

    @Then("Testing Add New Referring Physician name input {string} with value {string} should enforce security and validation cleanly")
    public void testing_add_new_referring_name_security_and_validation(String nameCase, String rawValue) {
        String value = resolveToken(rawValue);
        page().setAddNewReferringChecked(true);
        page().enterNewRefFirstName(value);
        page().enterNewRefLastName(value);

        String domFn = page().getNewRefFirstNameValue();
        String domLn = page().getNewRefLastNameValue();
        boolean jsAlert = page().isUnexpectedJsAlertPresent();

        if ("whitespace".equalsIgnoreCase(nameCase)) {
            page().clickSubmit();
            List<String> errs = page().waitForValidationErrors();
            String toast = page().getVisibleToastTextNow();
            boolean saved = toast.toLowerCase(Locale.ROOT).contains("saved successfully");
            attachDiagnostics("@AR034 Whitespace Name Validation",
                    "DomFirstName", "'" + domFn + "'", "InlineErrors", errs, "Toast", "'" + toast + "'", "Saved", saved);
            Assert.assertFalse(saved, "DEFECT (@AR034): Whitespace-only Referring Physician name was allowed to submit!");
            Assert.assertTrue(!errs.isEmpty() || !toast.isEmpty(),
                    "DEFECT (@AR034): Whitespace-only #dofnm/#dolnm should trigger required validation.");
        } else if ("xss".equalsIgnoreCase(nameCase)) {
            attachDiagnostics("@AR034 XSS Name Neutralization",
                    "TypedPayload", value, "DomFirstName", "'" + domFn + "'", "JsAlertFired", jsAlert);
            Assert.assertFalse(jsAlert, "CRITICAL SECURITY DEFECT (@AR034): XSS payload executed a JS alert!");
            Assert.assertFalse(page().isErrorToastVisibleNow(), "XSS input caused unexpected error toast.");
        } else {
            attachDiagnostics("@AR034 Punctuation Name Check",
                    "TypedValue", value, "DomFirstName", "'" + domFn + "'", "DomLastName", "'" + domLn + "'");
            Assert.assertEquals(domFn, value, "Valid hyphen/apostrophe name was mangled in #dofnm.");
            Assert.assertEquals(domLn, value, "Valid hyphen/apostrophe name was mangled in #dolnm.");
        }
    }

    // ==================== Empty-Form Validation, Visits & Cancel (@AR023 - @AR025) ====================

    @When("User clicks Submit on Request Authorization Referral form")
    public void user_clicks_submit_on_request_auth_referral_form() {
        page().clickSubmit();
    }

    @Then("Request Authorization Referral should show exact inline error {string} under Rendering Physician")
    public void request_auth_referral_should_show_exact_rendering_physician_error(String expectedError) {
        List<String> allErrors = page().waitForValidationErrors();
        String doidError = page().getRenderingPhysicianInlineError();
        String toast = page().getVisibleToastTextNow();

        attachDiagnostics("@AR023 Empty-Form Validation",
                "RenderingPhysicianError", "'" + doidError + "'",
                "AllInlineErrors", allErrors,
                "Toast", "'" + toast + "'");

        SoftAssert softAssert = new SoftAssert();
        softAssert.assertEquals(doidError, expectedError,
                "Unexpected inline error under Rendering Physician (#doid).");
        softAssert.assertTrue(page().isAuthReferralPageLoaded(),
                "Expected user to remain on Request Authorization Referral form when empty submit fails.");
        softAssert.assertAll();
    }

    @Then("Submitting Auth Referral with No Of Visits {string} should reject or sanitize invalid input cleanly")
    public void submitting_auth_referral_with_invalid_no_of_visits(String visitsInput) {
        page().enterNoOfVisits(visitsInput);
        String domValBeforeSubmit = page().getNoOfVisitsValue();
        page().clickSubmit();

        String outcome = page().waitForSubmitOutcomeToastOrErrors();
        List<String> errors = page().getVisibleFormValidationErrors();
        String toast = page().getVisibleToastTextNow();
        boolean serverErr = page().isServerErrorText(toast, errors);

        attachDiagnostics("@AR024 No Of Visits Boundary (" + visitsInput + ")",
                "Typed", visitsInput,
                "DomValueBeforeSubmit", "'" + domValBeforeSubmit + "'",
                "Outcome", outcome,
                "InlineErrors", errors,
                "Toast", "'" + toast + "'",
                "ServerError", serverErr);

        Assert.assertFalse(serverErr,
                "DEFECT (@AR024): No. Of Visits '" + visitsInput + "' triggered a server/500 error: '" + toast + "'.");
        boolean rejectedOrSanitized = !toast.toLowerCase(Locale.ROOT).contains("saved successfully")
                || !domValBeforeSubmit.equals(visitsInput);
        Assert.assertTrue(rejectedOrSanitized,
                "DEFECT (@AR024): Invalid No. Of Visits '" + visitsInput + "' was accepted and saved without validation or sanitization!");
    }

    @Then("Populating draft Auth Referral fields with ICD {string}, CPT {string}, visits {string}, and clicking Cancel should discard draft without saving")
    public void populating_draft_and_clicking_cancel_should_discard_without_saving(
            String icdCode, String cptCode, String visits) {
        page().lookupAndSelectIcdForSlot(1, icdCode);
        page().lookupAndAddCptForSlot(1, cptCode);
        page().enterNoOfVisits(visits);
        page().setAddNewReferringChecked(true);

        page().clickCancel();
        String toast = page().getVisibleToastTextNow();
        boolean successToastShown = toast.toLowerCase(Locale.ROOT).contains("saved successfully");

        attachDiagnostics("@AR025 Cancel Draft Discard Diagnostics",
                "URLAfterCancel", getApplnUrl(),
                "StillOnCreateForm", page().isAuthReferralPageLoaded(),
                "Toast", "'" + toast + "'",
                "SuccessToastShown", successToastShown);

        SoftAssert softAssert = new SoftAssert();
        softAssert.assertFalse(successToastShown, "Unexpected save success toast after clicking Cancel.");
        if (page().isAuthReferralPageLoaded()) {
            softAssert.assertEquals(page().getDiagnosisValue(1), "", "Cancel did not clear #diag1.");
            softAssert.assertEquals(page().getProcedureValue(1), "", "Cancel did not clear #cptcd1.");
        }
        softAssert.assertAll();
    }

    // ==================== Write-Only E2E Scenarios (@AR026, @AR027, @AR039, @AR040, @AR045) ====================

    @When("User creates an Auth Referral for patient {string} with existing Referring Physician, request {string}, certification {string}, ICD {string}, CPT {string}, and visits {string}")
    public void user_creates_auth_referral_with_existing_referring_physician(
            String patientId, String requestType, String certType, String icdCode, String cptCode, String visits) {
        performExistingReferringCreate(patientId, requestType, certType, icdCode, cptCode, visits, "Run1");
    }

    private void performExistingReferringCreate(
            String patientId,
            String requestType,
            String certType,
            String icdCode,
            String cptCode,
            String visits,
            String runLabel) {
        page().searchAndSelectPatient(patientId);
        lastSelectedRenderingPhysician = page().getSelectedRenderingPhysician();
        String refPhysician = page().selectFirstAvailableReferringPhysician();
        page().selectHealthServiceRequest(requestType);
        page().selectHealthServiceCertification(certType);
        lastServiceDateSubmitted = page().getServiceDateValue();
        String chosenIcd = page().lookupAndSelectIcdForSlot(1, icdCode);
        String chosenCpt = page().lookupAndAddCptForSlot(1, cptCode);
        page().enterNoOfVisits(visits);

        String autoRunTag = "AUTO_AR_" + runLabel + "_" + FAKER.number().digits(5);
        attachDiagnostics("Write-Only E2E Metadata (" + autoRunTag + ")",
                "RunTag", autoRunTag,
                "PatientId", patientId,
                "PatientName", page().getPatientNameValue(),
                "InsuranceName", page().getInsuranceNameValue(),
                "RenderingPhysician", lastSelectedRenderingPhysician,
                "ReferringPhysician", refPhysician,
                "Location", page().getSelectedLocation(),
                "RequestType", requestType,
                "Certification", certType,
                "ServiceDate", lastServiceDateSubmitted,
                "ICD1", chosenIcd,
                "CPT1", chosenCpt,
                "Visits", visits);

        page().clickSubmit();
        lastSubmitSuccessToastMatched = page().waitForSuccessToast("Authorization Referral Request saved successfully!");
        lastSubmitToast = page().getVisibleToastTextNow();
    }

    @When("User creates an Auth Referral for patient {string} with a new Datafaker Referring Physician, request {string}, certification {string}, ICD {string}, CPT {string}, and visits {string}")
    public void user_creates_auth_referral_with_new_datafaker_referring_physician(
            String patientId, String requestType, String certType, String icdCode, String cptCode, String visits) {
        page().searchAndSelectPatient(patientId);
        lastSelectedRenderingPhysician = page().getSelectedRenderingPhysician();
        page().selectHealthServiceRequest(requestType);
        page().selectHealthServiceCertification(certType);
        lastServiceDateSubmitted = page().getServiceDateValue();
        String chosenIcd = page().lookupAndSelectIcdForSlot(1, icdCode);
        String chosenCpt = page().lookupAndAddCptForSlot(1, cptCode);
        page().enterNoOfVisits(visits);

        page().setAddNewReferringChecked(true);
        String firstName = generateAutoArName(TestDataGenerator.firstName(), 16);
        String lastName = generateAutoArName(TestDataGenerator.lastName(), 16);
        String address1 = TestDataGenerator.address1();
        if (address1.length() > 35) {
            address1 = address1.substring(0, 35).trim();
        }
        String city = FAKER.address().cityName().replaceAll("[^A-Za-z ]", "").trim();
        if (city.isEmpty()) {
            city = "Cairo";
        }
        if (city.length() > 20) {
            city = city.substring(0, 20).trim();
        }
        String phone = generateEgyptMobile10();
        lastCreatedRefNpi = generateValidNpi10();
        lastCreatedRefPhysicianLastName = lastName;
        lastCreatedRefPhysicianFullName = firstName + " " + lastName;

        page().enterNewRefFirstName(firstName);
        page().enterNewRefLastName(lastName);
        page().enterNewRefAddress1(address1);
        page().enterNewRefCity(city);
        page().selectNewRefFirstAvailableGovernorate();
        page().enterNewRefPostalCode(TestDataGenerator.postalCode());
        page().enterNewRefPhone(phone);
        page().enterNewRefNpi(lastCreatedRefNpi);

        attachDiagnostics("Write-Only E2E New Referring Physician Metadata",
                "PatientId", patientId,
                "NewRefPhysician", lastCreatedRefPhysicianFullName,
                "NewRefNPI", lastCreatedRefNpi,
                "NewRefPhone", "+20 " + phone,
                "NewRefCity", city,
                "ICD1", chosenIcd,
                "CPT1", chosenCpt,
                "Visits", visits);

        page().clickSubmit();
        lastSubmitSuccessToastMatched = page().waitForSuccessToast("Authorization Referral Request saved successfully!");
        lastSubmitToast = page().getVisibleToastTextNow();
    }

    @Then("Auth Referral submission should display toast {string} and reset cleanly")
    public void auth_referral_submission_should_display_toast_and_reset_cleanly(String expectedToast) {
        boolean resetCleanly = page().waitForFormResetAfterCreate();
        attachDiagnostics("Auth Referral Create Outcome",
                "ExpectedToast", expectedToast,
                "ActualToast", "'" + lastSubmitToast + "'",
                "ToastMatched", lastSubmitSuccessToastMatched,
                "FormResetCleanly", resetCleanly,
                "InlineErrors", page().getVisibleFormValidationErrors(),
                "URL", getApplnUrl());

        Assert.assertTrue(lastSubmitSuccessToastMatched,
                "Expected toast '" + expectedToast + "', but actual toast='" + lastSubmitToast
                        + "', inlineErrors=" + page().getVisibleFormValidationErrors());
        Assert.assertTrue(resetCleanly,
                "Expected Auth Referral form to reset or navigate cleanly after successful submission.");
    }

    // @AR039 Status: Blocked / Route Not Found in UI (404 on /authorization/search for Office Manager).
    @Then("Newly created Auth Referral for patient {string} should appear in Search Authorization results")
    public void newly_created_auth_referral_should_appear_in_search_authorization(String patientId) {
        ModifySearchAuthorizationPage searchAuthPage = new ModifySearchAuthorizationPage(activeDriver());
        searchAuthPage.navigateToSearchAuthorizationPage();
        Assert.assertTrue(searchAuthPage.isSearchAuthorizationPageDisplayed(),
                "Search Authorization page did not load for @AR039 verification.");

        searchAuthPage.enterPatientId(patientId);
        searchAuthPage.clickSearchButton();
        List<String> rows = searchAuthPage.getResultRowTexts();

        attachDiagnostics("@AR039 SearchAuthorization Post-Create Lookup",
                "PatientId", patientId,
                "ExpectedServiceDate", lastServiceDateSubmitted,
                "ExpectedPhysician", lastSelectedRenderingPhysician,
                "MatchingRowCount", rows.size(),
                "TopRows", rows.isEmpty() ? "[]" : rows.subList(0, Math.min(3, rows.size())));

        Assert.assertTrue(!rows.isEmpty(),
                "Expected newly created Authorization/Referral for patient '" + patientId
                        + "' to appear in Search Authorization results, but table returned 0 rows.");
    }

    @Then("Newly created AUTO_AR Referring Physician should be selectable in the existing Referring Physician dropdown")
    public void newly_created_auto_ar_referring_physician_should_be_in_dropdown() {
        page().refreshAndWaitForPage();
        List<String> matchingOptions = page().getReferringPhysicianOptions(lastCreatedRefPhysicianLastName);

        boolean found = matchingOptions.stream().anyMatch(opt ->
                opt.toLowerCase(Locale.ROOT).contains(lastCreatedRefPhysicianLastName.toLowerCase(Locale.ROOT)));
        List<String> sample = matchingOptions.size() <= 15
                ? matchingOptions
                : matchingOptions.subList(0, 15);

        attachDiagnostics("@AR040 Referring Physician Persistence Check",
                "CreatedPhysician", lastCreatedRefPhysicianFullName,
                "CreatedNPI", lastCreatedRefNpi,
                "TotalScannedOptions", matchingOptions.size(),
                "SampleOptions", sample,
                "FoundInDropdown", found);

        Assert.assertTrue(found,
                "DEFECT (@AR040): Newly created Referring Physician '" + lastCreatedRefPhysicianFullName
                        + "' was not found after scanning " + matchingOptions.size()
                        + " #refdoid dropdown options after reload (sample: " + sample + ")");
    }

    // ==================== Reliability, Navigation, A11y & Modal Advanced (@AR041 - @AR047) ====================

    @Then("Rapidly double-clicking Submit on a valid Auth Referral with ICD {string} and CPT {string} should lock the button and avoid duplicate errors")
    public void rapidly_double_clicking_submit_should_guard_duplicates(String icdCode, String cptCode) {
        page().lookupAndSelectIcdForSlot(1, icdCode);
        page().lookupAndAddCptForSlot(1, cptCode);
        boolean lockedOnClick1 = page().rapidDoubleClickSubmit();
        boolean saved = page().waitForSuccessToast("Authorization Referral Request saved successfully!");
        int successCount = page().getVisibleSuccessNoticeCount();
        String toast = page().getVisibleToastTextNow();
        boolean serverErr = page().isServerErrorText(toast, page().getVisibleFormValidationErrors());

        attachDiagnostics("@AR041 Double-Submit Idempotency Diagnostics",
                "ButtonLockedAfterClick1", lockedOnClick1,
                "SavedSuccessToast", saved,
                "VisibleSuccessNoticeCount", successCount,
                "Toast", "'" + toast + "'",
                "ServerError", serverErr);

        SoftAssert softAssert = new SoftAssert();
        softAssert.assertFalse(serverErr, "Rapid double-submit triggered a server error: '" + toast + "'");
        softAssert.assertTrue(saved, "Expected initial valid submission to succeed.");
        softAssert.assertTrue(successCount <= 1, "DEFECT (@AR041): Rapid double-click created " + successCount + " duplicate success notices.");
        softAssert.assertTrue(lockedOnClick1,
                "DEFECT (@AR041): Submit button did not lock/disable immediately on first click (double-submit risk).");
        softAssert.assertAll();
    }

    @Then("Populating Auth Referral with ICD {string}, CPT {string}, checking Add New, and refreshing should restore clean initial defaults")
    public void populating_and_refreshing_should_restore_clean_defaults(String icdCode, String cptCode) {
        page().lookupAndSelectIcdForSlot(1, icdCode);
        page().lookupAndAddCptForSlot(1, cptCode);
        page().setAddNewReferringChecked(true);

        page().refreshAndWaitForPage();

        SoftAssert softAssert = new SoftAssert();
        String pat = page().getPatientNameValue();
        String ins = page().getInsuranceNameValue();
        String visits = page().getNoOfVisitsValue();
        String diag1 = page().getDiagnosisValue(1);
        String cpt1 = page().getProcedureValue(1);
        boolean addNew = page().isAddNewReferringChecked();

        attachDiagnostics("@AR042 Refresh State Reset Diagnostics",
                "PatientName", "'" + pat + "'",
                "InsuranceName", "'" + ins + "'",
                "Visits", "'" + visits + "'",
                "Diag1", "'" + diag1 + "'",
                "Cpt1", "'" + cpt1 + "'",
                "AddNewChecked", addNew);

        softAssert.assertEquals(pat, "", "Expected #patname to reset to empty after refresh.");
        softAssert.assertEquals(ins, "SelfPay", "Expected Insurance Name to reset to 'SelfPay' after refresh.");
        softAssert.assertEquals(visits, "1", "Expected #novisit to reset to '1' after refresh.");
        softAssert.assertEquals(diag1, "", "Expected #diag1 to reset to empty after refresh.");
        softAssert.assertEquals(cpt1, "", "Expected #cptcd1 to reset to empty after refresh.");
        softAssert.assertFalse(addNew, "Expected Add New checkbox to reset to unchecked after refresh.");
        softAssert.assertAll();
    }

    @Then("Overriding Rendering Physician and Location then switching to patient {string} should cleanly refresh both dropdowns")
    public void overriding_dropdowns_then_switching_patient_should_refresh(String secondPatientId) {
        String initialDoid = page().getSelectedRenderingPhysician();
        String initialLoid = page().getSelectedLocation();
        String overriddenDoid = page().selectDifferentRenderingPhysician(initialDoid);
        String overriddenLoid = page().selectDifferentLocation(initialLoid);

        page().searchAndSelectPatient(secondPatientId);

        String afterSwitchPat = page().getPatientNameValue();
        String afterSwitchDoid = page().getSelectedRenderingPhysician();
        String afterSwitchLoid = page().getSelectedLocation();

        attachDiagnostics("@AR043 Patient Switch After Manual Override",
                "Overridden", "doid=" + overriddenDoid + ", loid=" + overriddenLoid,
                "AfterSwitch(" + secondPatientId + ")", "pat=" + afterSwitchPat + ", doid=" + afterSwitchDoid + ", loid=" + afterSwitchLoid);

        SoftAssert softAssert = new SoftAssert();
        softAssert.assertFalse(afterSwitchPat.isEmpty(), "Expected new patient name to populate.");
        softAssert.assertFalse(afterSwitchDoid.isEmpty() || "Select One".equalsIgnoreCase(afterSwitchDoid),
                "Expected Rendering Physician to refresh for patient " + secondPatientId + ".");
        softAssert.assertFalse(afterSwitchLoid.isEmpty() || "Select One".equalsIgnoreCase(afterSwitchLoid),
                "Expected Location to refresh for patient " + secondPatientId + ".");
        softAssert.assertAll();
    }

    @Then("Tabbing through core Auth Referral inputs and pressing Enter on empty form should preserve focus order and trigger validation cleanly")
    public void tabbing_and_pressing_enter_on_empty_form_should_trigger_validation() {
        List<String> focusedIds = new ArrayList<>();
        page().focusAndTabThroughCoreFields(focusedIds);
        page().pressEnterOnActiveForm();
        List<String> errors = page().waitForValidationErrors();
        String doidError = page().getRenderingPhysicianInlineError();

        attachDiagnostics("@AR044 Keyboard Accessibility Diagnostics",
                "FocusedSequence", focusedIds,
                "InlineErrorsAfterEnter", errors,
                "RenderingPhysicianError", "'" + doidError + "'");

        SoftAssert softAssert = new SoftAssert();
        softAssert.assertTrue(focusedIds.size() >= 3, "Expected Tab navigation to move focus across core inputs.");
        softAssert.assertEquals(doidError, "Select Rendering Physician",
                "Expected Enter key on untouched form to trigger 'Select Rendering Physician' validation.");
        softAssert.assertAll();
    }

    @Then("Creating two sequential Auth Referral records for patient {string} with ICD {string} and CPT {string} should both display {string} without stale state")
    public void creating_two_sequential_records_should_succeed_without_stale_state(
            String patientId, String icdCode, String cptCode, String expectedToast) {
        performExistingReferringCreate(patientId, "Health Services Review", "Initial", icdCode, cptCode, "1", "Seq1");
        Assert.assertTrue(lastSubmitSuccessToastMatched,
                "Sequential create #1 failed. Toast='" + lastSubmitToast + "'");
        Assert.assertTrue(page().waitForFormResetAfterCreate(),
                "Form did not reset cleanly after sequential create #1.");

        // Ensure clean create page for record #2
        if (!page().isAuthReferralPageLoaded()) {
            page().navigateToAuthReferral();
        }
        Assert.assertEquals(page().getDiagnosisValue(1), "", "Stale #diag1 carried over before sequential create #2.");

        performExistingReferringCreate(patientId, "Specialty Care Review", "Renewal", icdCode, cptCode, "2", "Seq2");
        Assert.assertTrue(lastSubmitSuccessToastMatched,
                "Sequential create #2 failed. Toast='" + lastSubmitToast + "'");
        Assert.assertTrue(page().waitForFormResetAfterCreate(),
                "Form did not reset cleanly after sequential create #2.");
    }

    @Then("Testing inline clear icons on Select Patient modal fields and DOB DatePicker navigation should work cleanly")
    public void testing_inline_clear_icons_and_dob_datepicker_in_modal() {
        page().openSelectPatientModal();
        SoftAssert softAssert = new SoftAssert();
        Map<String, Object> diag = new LinkedHashMap<>();

        List<String> targetFields = Arrays.asList("firstName", "lastName", "usrname", "medno");
        page().enterModalFirstName("ClearFn");
        page().enterModalLastName("ClearLn");
        page().enterModalUsername("ClearUsr");
        page().enterModalMedNo("ClearMed");

        for (String id : targetFields) {
            boolean clicked = page().clickModalInlineClearIcon(id);
            String afterVal = page().getModalInputValue(id);
            diag.put("ClearIcon_" + id, "clicked=" + clicked + ", afterVal='" + afterVal + "'");
            if (clicked) {
                softAssert.assertEquals(afterVal, "", "Inline clear icon did not clear #" + id + ".");
            }
        }

        page().selectModalDobViaDatePicker(true);
        String dobToday = page().getModalInputValue("dob");
        page().selectModalDobViaDatePicker(false);
        String dobPast = page().getModalInputValue("dob");

        diag.put("DobToday", "'" + dobToday + "'");
        diag.put("DobPastAfterNav", "'" + dobPast + "'");
        attachDiagnostics("@AR046 Inline Clear Icons & DOB DatePicker", diag);

        softAssert.assertFalse(dobToday.isEmpty(), "Expected DOB DatePicker 'Today' selection to populate #dob.");
        softAssert.assertFalse(dobPast.isEmpty(), "Expected DOB DatePicker month/year navigation to populate #dob.");
        softAssert.assertAll();
    }

    @Then("Verifying Order By options {string} and Sports Type {string} enabling Club Team Name in Select Patient modal should work cleanly")
    public void verifying_order_by_and_sports_type_in_modal(String expectedOrderByCsv, String sportName) {
        page().openSelectPatientModal();
        SoftAssert softAssert = new SoftAssert();
        Map<String, Object> diag = new LinkedHashMap<>();

        List<String> actualOrderBy = page().getModalOrderByOptions();
        diag.put("OrderByOptions", actualOrderBy);
        for (String expected : expectedOrderByCsv.split(",")) {
            String trimmed = expected.trim();
            softAssert.assertTrue(actualOrderBy.stream().anyMatch(o -> o.equalsIgnoreCase(trimmed)),
                    "Expected Order By option '" + trimmed + "' in " + actualOrderBy);
        }

        page().selectModalOrderBy("Patient ID");
        page().clickModalSearch();
        List<String> pidCol = page().getModalResultColumnValues(1);
        diag.put("OrderByPatientIdSample", pidCol.subList(0, Math.min(5, pidCol.size())));

        boolean clubDisabledBefore = page().isModalClubNameDisabled();
        List<String> sportsOptions = page().getModalSportsTypeOptions();
        page().selectModalSportsType(sportName);
        boolean clubEnabledAfter = page().waitForModalClubNameEnabled();

        diag.put("ClubDisabledBeforeSport", clubDisabledBefore);
        diag.put("SportsTypeOptionsCount", sportsOptions.size());
        diag.put("SportsTypeSample", sportsOptions.subList(0, Math.min(8, sportsOptions.size())));
        diag.put("ClubEnabledAfterSport(" + sportName + ")", clubEnabledAfter);
        attachDiagnostics("@AR047 Order By & Sports Type Diagnostics", diag);

        softAssert.assertTrue(clubDisabledBefore, "Expected Club / Team Name (#clubName) to start disabled before Sports Type selection.");
        softAssert.assertTrue(sportsOptions.stream().anyMatch(s -> s.equalsIgnoreCase(sportName)),
                "Expected Sports Type dropdown to include '" + sportName + "'.");
        softAssert.assertTrue(clubEnabledAfter,
                "Expected selecting Sports Type '" + sportName + "' to enable Club / Team Name (#clubName).");
        softAssert.assertAll();
    }
}
