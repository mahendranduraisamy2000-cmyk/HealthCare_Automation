package com.egypt.step;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.SkipException;

import com.egypt.page.InsurancePaymentPage;
import com.egypt.utills.BaseClass;
import com.egypt.utills.ConfigReader;
import com.egypt.utills.UiSync;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.qameta.allure.Allure;
import net.datafaker.Faker;

/**
 * Step definitions for TC036_InsurancePayment.feature (Billing Details -> Insurance Payment).
 *
 * Safety: payment posting steps run only with -Dip.allowPosting=true and -Dip.postingClaimId=<approved claim>;
 * otherwise the scenario is skipped. Assertions avoid patient names (synthetic IDs only).
 */
public class TC036_InsurancePayment_StepDefination extends BaseClass {

    private static final DateTimeFormatter US_DATE = DateTimeFormatter.ofPattern("MM/dd/yyyy");
    private static final Faker FAKER = new Faker(Locale.ENGLISH);

    /** Fallback test data used when the key is not present in config.properties. */
    private static final Map<String, String> DEFAULT_DATA = new HashMap<>();

    static {
        DEFAULT_DATA.put("insurancePayment.claimId", "1000817434");
        DEFAULT_DATA.put("insurancePayment.serviceDate", "12/09/2026");
    }

    private InsurancePaymentPage page;

    private String lastFeedback = "";
    private String lastSearchFieldId = InsurancePaymentPage.PATIENT_ID;
    private String lastFrom = "";
    private String lastTo = "";
    private Map<String, String> selectedLine = new LinkedHashMap<>();
    private final Map<String, String> observedAmounts = new LinkedHashMap<>();
    private String enteredDenialCode = "";
    private String enteredDenialReason = "";
    private String enteredComment = "";
    private int writesBeforePosting;
    private BigDecimal postedPaidAmount;
    private BigDecimal outstandingBeforePosting;
    private String postedClaimNo = "";
    private String postedLineNo = "";

    private InsurancePaymentPage page() {
        if (page == null) {
            page = new InsurancePaymentPage(driver);
        }
        return page;
    }

    // =========================================================================
    // Test data helpers
    // =========================================================================

    private String data(String raw) {
        if (raw == null) {
            return "";
        }
        String text = raw.replace("[NL]", "\n");
        if (text.contains("${faker.unknownPatientId}")) {
            // valid 10-digit format inside the supported numeric range, not used by QA records
            text = text.replace("${faker.unknownPatientId}", "1999" + FAKER.number().digits(6));
        }
        if (text.contains("${faker.unknownClaimId}")) {
            text = text.replace("${faker.unknownClaimId}", "1998" + FAKER.number().digits(6));
        }
        int start = text.indexOf("${");
        while (start >= 0) {
            int end = text.indexOf('}', start);
            if (end < 0) {
                break;
            }
            String key = text.substring(start + 2, end);
            String value;
            if (key.startsWith("long.")) {
                value = syntheticText(Integer.parseInt(key.substring(5)));
            } else {
                value = optionalConfig(key);
            }
            text = text.substring(0, start) + value + text.substring(end + 1);
            start = text.indexOf("${", start + value.length());
        }
        return text;
    }

    private String optionalConfig(String key) {
        try {
            return ConfigReader.get(key);
        } catch (IllegalArgumentException missing) {
            String fallback = DEFAULT_DATA.get(key);
            if (fallback == null) {
                throw missing;
            }
            return fallback;
        }
    }

    private static String syntheticText(int length) {
        StringBuilder sb = new StringBuilder();
        while (sb.length() < length) {
            sb.append("Synthetic QA text ");
        }
        return sb.substring(0, length);
    }

    private String date(String token) {
        String t = data(token).trim();
        if ("today".equalsIgnoreCase(t)) {
            return LocalDate.now().format(US_DATE);
        }
        if ("tomorrow".equalsIgnoreCase(t)) {
            return LocalDate.now().plusDays(1).format(US_DATE);
        }
        return t;
    }

    private static String dateFieldId(String label) {
        switch (label.trim().toLowerCase(Locale.ROOT)) {
            case "dos from":
                return InsurancePaymentPage.DOS_FROM;
            case "dos to":
                return InsurancePaymentPage.DOS_TO;
            case "deposit date":
                return InsurancePaymentPage.DEPOSIT_DATE;
            default:
                throw new IllegalArgumentException("Unknown Insurance Payment date field: " + label);
        }
    }

    private static String amountFieldId(String label) {
        String id = InsurancePaymentPage.AMOUNT_FIELDS.get(label.trim());
        if (id == null) {
            throw new IllegalArgumentException("Unknown Insurance Payment amount field: " + label);
        }
        return id;
    }

    private static BigDecimal money(String text) {
        String cleaned = text == null ? "" : text.replaceAll("[^0-9.\\-]", "");
        return cleaned.isEmpty() ? BigDecimal.ZERO : new BigDecimal(cleaned);
    }

    private static boolean isZeroOrBlank(String value) {
        if (value == null || value.isBlank()) {
            return true;
        }
        try {
            return new BigDecimal(value.trim()).compareTo(BigDecimal.ZERO) == 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private String blockedReason(String what) {
        String api = page().getLastClaimsResponseSummary();
        return "BLOCKED - " + what + ". The screen showed: '" + page().getVisibleMessages() + "'"
                + (api.isEmpty() ? "" : "; claims service response: " + api)
                + ". This scenario cannot continue until claim line items load in QA.";
    }

    private void evidence(String title, String body) {
        Allure.addAttachment(title, body == null ? "" : body);
    }

    // =========================================================================
    // Login & page
    // =========================================================================

    @Given("User is logged in and opens Billing Details Insurance Payment")
    public void user_is_logged_in_and_opens_billing_details_insurance_payment() {
        browserLaunch();
        maximizeWindow();
        enterApplnUrl(ConfigReader.get("app.url"));
        WebDriverWait wait = new WebDriverWait(driver, UiSync.timeout());
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("loginNm")))
                .sendKeys(ConfigReader.get("staff.username"));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("password")))
                .sendKeys(ConfigReader.get("staff.password"));
        UiSync.pace();
        wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector("button[type='submit']"))).click();
        new WebDriverWait(driver, Duration.ofSeconds(ConfigReader.getInt("wait.login"))).until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.xpath("//span[contains(@class,'sidebar-label') and normalize-space()='Billing Details']")));
        UiSync.waitForBusyIndicatorsToClear(driver);
        UiSync.pace();
        page().openFromBillingMenu();
    }

    @Then("Insurance Payment page should show the line item search and Post Payment sections")
    public void insurance_payment_page_should_show_sections() {
        Assert.assertEquals(page().getHeadingText(), "Payment Line Item Posting", "Unexpected Insurance Payment heading.");
        Assert.assertTrue(page().isSearchSectionDisplayed(),
                "Search section (names, Patient ID, Claim ID, DOS range, Retrieve Line Items) is not fully displayed.");
        Assert.assertTrue(page().isPostPaymentSectionDisplayed(),
                "Post Payment section (title and Apply Payments) is not displayed.");
    }

    // =========================================================================
    // Searches
    // =========================================================================

    @When("User searches Insurance Payment by patient name {string} and {string} with padding {string}")
    public void user_searches_by_patient_name(String first, String last, String padding) {
        String f = data(first);
        String l = data(last);
        if ("yes".equalsIgnoreCase(padding.trim())) {
            f = "  " + f + "  ";
            l = "  " + l + "  ";
        }
        lastFeedback = page().searchByPatientName(f, l);
    }

    @Then("Insurance Payment patient name search should be handled as {string}")
    public void patient_name_search_should_be_handled_as(String expectation) {
        String technical = page().findVisibleTechnicalError();
        Assert.assertNull(technical, "A technical error was shown to the user after the name search: " + technical);

        if (!"match-and-populate".equals(expectation)) {
            evidence("Name search result", "On patient search page: " + page().isOnPatientNameSearchPage()
                    + "\nPatient IDs returned: " + page().getNameSearchPatientIds()
                    + "\nMessage: " + lastFeedback);
            return;
        }
        String expectedPid = data("${searchPatient.patientId}");
        Assert.assertTrue(page().isOnPatientNameSearchPage(),
                "Search PatientName did not open the patient search page. Message: '" + lastFeedback + "'");
        Assert.assertTrue(page().getNameSearchPatientIds().contains(expectedPid),
                "IP-TC-002: the expected synthetic patient " + expectedPid + " was not returned. Returned: "
                        + page().getNameSearchPatientIds());
        String toast = page().selectPatientFromNameSearch(expectedPid);
        Assert.assertTrue(page().isReadOnly(InsurancePaymentPage.PATIENT_NAME),
                "IP-TC-044: Patient Name is expected to be a protected (read-only) field.");
        Assert.assertFalse(page().getValue(InsurancePaymentPage.PATIENT_NAME).isBlank(),
                "IP-TC-044: Patient Name is read-only but was not filled after selecting patient " + expectedPid
                        + ". Message: '" + toast + "'; claims service response: " + page().getLastClaimsResponseSummary());
    }

    @When("User searches Insurance Payment by Patient ID {string}")
    public void user_searches_by_patient_id(String patientId) {
        lastSearchFieldId = InsurancePaymentPage.PATIENT_ID;
        lastFeedback = page().searchByPatientId(data(patientId));
    }

    @When("User searches Insurance Payment by Claim ID {string}")
    public void user_searches_by_claim_id(String claimId) {
        lastSearchFieldId = InsurancePaymentPage.CLAIM_ID;
        lastFeedback = page().searchByClaimId(data(claimId));
    }

    @Then("Insurance Payment should load the selected patient's details")
    public void should_load_selected_patient_details() {
        Assert.assertFalse(page().getValue(InsurancePaymentPage.PATIENT_NAME).isBlank(),
                blockedReason("patient details did not load after Search Patient"));
    }

    @Then("Insurance Payment ID search should be handled as {string} with message {string}")
    public void id_search_should_be_handled_as(String expectation, String expectedMessage) {
        String fieldValue = page().getValue(lastSearchFieldId);
        evidence("ID search outcome", "Field: " + lastSearchFieldId + "\nValue kept: " + fieldValue
                + "\nMessage: " + lastFeedback + "\nClaims response: " + page().getLastClaimsResponseSummary());
        String technical = page().findVisibleTechnicalError();
        Assert.assertNull(technical, "A technical error was shown to the user: " + technical + " (message: '" + lastFeedback + "')");

        switch (expectation) {
            case "validation":
                Assert.assertTrue(lastFeedback.contains(expectedMessage) || page().getVisibleMessages().contains(expectedMessage),
                        "Expected validation message '" + expectedMessage + "' but got '" + lastFeedback + "'");
                break;
            case "max-length":
                Integer max = page().getMaxLength(lastSearchFieldId);
                Assert.assertNotNull(max, "Field has no maximum length.");
                Assert.assertTrue(fieldValue.length() <= max,
                        "Field kept " + fieldValue.length() + " characters; maximum is " + max);
                Assert.assertEquals(max.intValue(), 10, "Expected a 10-digit maximum length.");
                return;
            case "safe":
                break;
            default:
                throw new IllegalArgumentException("Unknown expectation: " + expectation);
        }
        Assert.assertEquals(page().getLineItemCount(), 0, "Invalid input must not return claim line items.");
        Assert.assertTrue(page().getValue(InsurancePaymentPage.PATIENT_NAME).isBlank(),
                "Invalid input must not resolve a patient.");
    }

    @Then("Insurance Payment should return line items for claim {string}")
    public void should_return_line_items_for_claim(String claimId) {
        String claim = data(claimId);
        Assert.assertTrue(page().getLineItemCount() > 0, blockedReason("no line items were returned for claim " + claim));
        boolean found = page().getLineItems().stream().anyMatch(r -> claim.equals(r.get("CLAIM NO.")));
        Assert.assertTrue(found, "Line items were returned but none belong to claim " + claim);
    }

    @Then("Insurance Payment should show no record and no stale posting context")
    public void should_show_no_record_and_no_stale_context() {
        Assert.assertNull(page().findVisibleTechnicalError(), "A technical error was shown to the user.");
        Assert.assertEquals(page().getLineItemCount(), 0, "An unknown ID returned line items.");
        Assert.assertTrue(page().getValue(InsurancePaymentPage.PATIENT_NAME).isBlank(), "An unknown ID resolved a patient.");
        Assert.assertTrue(page().getValue(InsurancePaymentPage.FOR_CLAIM_NO).isBlank(), "A claim line is still selected for posting.");
        evidence("Unknown ID message", lastFeedback);
    }

    @When("User clicks Retrieve Line Items on Insurance Payment without any criteria")
    public void user_clicks_retrieve_without_criteria() {
        lastFeedback = page().clickRetrieveLineItems();
    }

    @Then("Insurance Payment should show the message {string} and no line items")
    public void should_show_message_and_no_line_items(String message) {
        Assert.assertTrue(lastFeedback.contains(message), "Expected message '" + message + "' but got '" + lastFeedback + "'");
        Assert.assertEquals(page().getLineItemCount(), 0, "Line items appeared without search criteria.");
    }

    // =========================================================================
    // Line items & dates of service
    // =========================================================================

    @When("User retrieves Insurance Payment line items for patient {string} from {string} to {string}")
    public void user_retrieves_line_items_with_range(String patientId, String from, String to) {
        lastFrom = date(from);
        lastTo = date(to);
        page().typeInto(InsurancePaymentPage.PATIENT_ID, data(patientId));
        page().typeDate(InsurancePaymentPage.DOS_FROM, lastFrom);
        page().typeDate(InsurancePaymentPage.DOS_TO, lastTo);
        lastFeedback = page().clickRetrieveLineItems();
    }

    @When("User retrieves Insurance Payment line items for patient {string}")
    public void user_retrieves_line_items_for_patient(String patientId) {
        lastFeedback = page().searchByPatientId(data(patientId));
        Assert.assertTrue(page().getLineItemCount() > 0, blockedReason("claim line items could not be retrieved"));
    }

    @Then("Insurance Payment line items should be returned within the date range")
    public void line_items_within_range() {
        Assert.assertTrue(page().getLineItemCount() > 0, blockedReason("no line items were returned for the date range"));
        LocalDate from = LocalDate.parse(lastFrom, US_DATE);
        LocalDate to = LocalDate.parse(lastTo, US_DATE);
        for (Map<String, String> row : page().getLineItems()) {
            LocalDate d = LocalDate.parse(row.get("DATE"), US_DATE);
            Assert.assertFalse(d.isBefore(from) || d.isAfter(to),
                    "Line item for claim " + row.get("CLAIM NO.") + " dated " + d + " is outside " + lastFrom + " - " + lastTo);
        }
    }

    @Then("Insurance Payment date range result should be {string}")
    public void date_range_result_should_be(String expectation) {
        Assert.assertNull(page().findVisibleTechnicalError(), "A technical error was shown to the user.");
        if ("lines-on-that-date".equals(expectation)) {
            Assert.assertTrue(page().getLineItemCount() > 0, blockedReason("no same-day line items were returned"));
            for (Map<String, String> row : page().getLineItems()) {
                Assert.assertEquals(row.get("DATE"), lastFrom, "Same-day search returned a line from another date.");
            }
        } else {
            evidence("Reversed range message", lastFeedback);
            Assert.assertEquals(page().getLineItemCount(), 0, "A reversed date range returned line items (misleading results).");
        }
    }

    @When("User enters {string} in the Insurance Payment {string} date")
    public void user_enters_date(String value, String field) {
        page().typeDate(dateFieldId(field), date(value));
    }

    @When("User clears the Insurance Payment {string} date")
    public void user_clears_date(String field) {
        page().typeDate(dateFieldId(field), "");
    }

    @Then("the Insurance Payment {string} date should not keep the invalid value {string}")
    public void date_should_not_keep_invalid_value(String field, String invalid) {
        String kept = page().getValue(dateFieldId(field));
        evidence(field + " after invalid entry", "Typed: " + invalid + "\nKept: '" + kept + "'\nMessages: " + page().getVisibleMessages());
        Assert.assertNotEquals(kept, invalid, field + " kept the invalid date '" + invalid + "'.");
    }

    @Then("the Insurance Payment {string} date should be {string}")
    public void date_should_be(String field, String expected) {
        Assert.assertEquals(page().getValue(dateFieldId(field)), date(expected), field + " did not keep the entered date.");
    }

    @Then("the future Deposit Date handling should be recorded without creating a payment")
    public void future_deposit_date_recorded() {
        String tomorrow = date("tomorrow");
        String kept = page().getValue(InsurancePaymentPage.DEPOSIT_DATE);
        evidence("Future Deposit Date (rule pending legacy confirmation)",
                "Typed: " + tomorrow + "\nKept: '" + kept + "'\nAccepted: " + tomorrow.equals(kept)
                        + "\nMessages: " + page().getVisibleMessages());
        Assert.assertNull(page().findVisibleTechnicalError(), "A technical error was shown to the user.");
        Assert.assertEquals(page().getSuccessfulPaymentWriteCount(), 0, "A payment was created while testing the Deposit Date.");
    }

    // =========================================================================
    // Clear, selection & context
    // =========================================================================

    @When("User enters unsaved Insurance Payment amounts and comments")
    public void user_enters_unsaved_amounts_and_comments() {
        page().typeAndLeave(InsurancePaymentPage.ALLOWED_AMOUNT, "10.00");
        page().typeAndLeave(InsurancePaymentPage.PAID_AMOUNT, "5.00");
        page().typeAndLeave(InsurancePaymentPage.PATIENT_COPAY, "1.00");
        page().typeInto(InsurancePaymentPage.PAYMENT_COMMENTS, "Synthetic unsaved payment comment");
        page().typeInto(InsurancePaymentPage.STAFF_COMMENTS, "Synthetic unsaved staff comment");
        page().typeInto(InsurancePaymentPage.DENIAL_CODE, "D1");
        page().typeInto(InsurancePaymentPage.DENIAL_REASON, "Synthetic reason");
    }

    @When("User clicks the Insurance Payment Post Payment Clear button")
    public void user_clicks_post_payment_clear() {
        page().clickPostPaymentClear();
    }

    @Then("Insurance Payment Post Payment fields should be reset to defaults")
    public void post_payment_fields_reset() {
        for (Map.Entry<String, String> f : InsurancePaymentPage.AMOUNT_FIELDS.entrySet()) {
            Assert.assertTrue(isZeroOrBlank(page().getValue(f.getValue())),
                    f.getKey() + " was not reset by Clear (value '" + page().getValue(f.getValue()) + "').");
        }
        for (String id : new String[] { InsurancePaymentPage.PAYMENT_COMMENTS, InsurancePaymentPage.STAFF_COMMENTS,
                InsurancePaymentPage.DENIAL_CODE, InsurancePaymentPage.DENIAL_REASON }) {
            Assert.assertTrue(page().getValue(id).isBlank(), "Field " + id + " was not reset by Clear.");
        }
        Assert.assertEquals(page().getSuccessfulPaymentWriteCount(), 0, "Clear must not create a payment.");
    }

    @When("User selects Insurance Payment line item {int}")
    public void user_selects_line_item(int number) {
        List<Map<String, String>> lines = page().getLineItems();
        Assert.assertTrue(lines.size() >= number,
                blockedReason("line item " + number + " is not available (" + lines.size() + " line(s) returned)"));
        selectedLine = lines.get(number - 1);
        page().selectLineItem(number - 1);
    }

    @When("User clicks the Insurance Payment search Clear button")
    public void user_clicks_search_clear() {
        page().clickSearchClear();
    }

    @Then("Insurance Payment search and selected line context should be cleared")
    public void search_and_line_context_cleared() {
        Assert.assertTrue(page().getValue(InsurancePaymentPage.PATIENT_ID).isBlank(), "Patient ID was not cleared.");
        Assert.assertTrue(page().getValue(InsurancePaymentPage.PATIENT_NAME).isBlank(), "Patient Name was not cleared.");
        Assert.assertEquals(page().getLineItemCount(), 0, "Line items were not cleared.");
        Assert.assertTrue(page().getValue(InsurancePaymentPage.FOR_CLAIM_NO).isBlank(),
                "The previously selected claim line is still available for posting after Clear.");
    }

    @Then("Insurance Payment Post Payment fields should match the selected line item")
    public void post_payment_fields_match_selected_line() {
        Assert.assertEquals(page().getValue(InsurancePaymentPage.FOR_CLAIM_NO), selectedLine.get("CLAIM NO."), "Claim number mismatch.");
        Assert.assertEquals(page().getValue(InsurancePaymentPage.LINE_NO), selectedLine.get("LINE NO."), "Line number mismatch.");
        Assert.assertEquals(money(page().getValue(InsurancePaymentPage.CLAIM_AMOUNT)).compareTo(money(selectedLine.get("CLAIM AMOUNT(EGP)"))), 0,
                "Claim amount mismatch.");
        Assert.assertEquals(money(page().getValue(InsurancePaymentPage.OUTSTANDING_BALANCE)).compareTo(money(selectedLine.get("BALANCE DUE"))), 0,
                "Outstanding balance mismatch.");
    }

    @Then("Insurance Payment context buttons should open without posting")
    public void context_buttons_open_without_posting() {
        StringBuilder sb = new StringBuilder();
        for (String button : new String[] { "Demographics", "Claim", "Transactions" }) {
            String result = page().openContext(button);
            sb.append(button).append(": ").append(result).append('\n');
            page().returnToPaymentPage();
        }
        sb.append("Apply Copay visible (not clicked): ").append(page().isApplyCopayDisplayed());
        evidence("Context navigation", sb.toString());
        Assert.assertEquals(page().getSuccessfulPaymentWriteCount(), 0, "Context navigation created a payment.");
    }

    @When("User enters {string} in the Insurance Payment {string} field")
    public void user_enters_amount_in_field(String value, String field) {
        page().typeAndLeave(amountFieldId(field), data(value));
    }

    @Then("the unsaved paid amount should not carry over to the newly selected line")
    public void unsaved_paid_amount_not_carried_over() {
        Assert.assertEquals(page().getValue(InsurancePaymentPage.FOR_CLAIM_NO), selectedLine.get("CLAIM NO."), "Second line was not selected.");
        Assert.assertEquals(page().getValue(InsurancePaymentPage.LINE_NO), selectedLine.get("LINE NO."), "Second line was not selected.");
        Assert.assertTrue(isZeroOrBlank(page().getValue(InsurancePaymentPage.PAID_AMOUNT)),
                "The unsaved paid amount carried over to the newly selected line ('" + page().getValue(InsurancePaymentPage.PAID_AMOUNT) + "').");
    }

    @Then("Insurance Payment derived fields should be protected from editing")
    public void derived_fields_protected() {
        List<String> problems = new ArrayList<>();
        for (Map.Entry<String, String> f : InsurancePaymentPage.PROTECTED_FIELDS.entrySet()) {
            String before = page().getValue(f.getValue());
            page().attemptTyping(f.getValue(), "999");
            String after = page().getValue(f.getValue());
            if (!page().isReadOnly(f.getValue()) || !after.equals(before)) {
                problems.add(f.getKey() + " (before '" + before + "', after '" + after + "')");
            }
        }
        Assert.assertTrue(problems.isEmpty(), "These derived fields could be edited: " + problems);
    }

    @When("User clicks Apply Payments on Insurance Payment without selecting a line")
    public void user_clicks_apply_without_line() {
        lastFeedback = page().isApplyPaymentsEnabled() ? page().clickApplyPayments() : "(Apply Payments is disabled)";
    }

    @Then("no Insurance Payment should be created and the user should be told why")
    public void no_payment_created_and_user_told() {
        evidence("Apply without line", "Message: " + lastFeedback + "\nWrite requests: " + page().getPaymentWriteRequests());
        Assert.assertEquals(page().getSuccessfulPaymentWriteCount(), 0, "A payment was created without a selected line.");
        Assert.assertFalse(lastFeedback.isBlank(), "Apply Payments gave no message and no visible reason when no line was selected.");
    }

    @Then("only one Insurance Payment type should be selectable at a time")
    public void only_one_payment_type_selectable() {
        StringBuilder sb = new StringBuilder();
        for (String type : InsurancePaymentPage.PAYMENT_TYPES) {
            page().selectPaymentType(type);
            List<String> selected = page().getSelectedPaymentTypes();
            Assert.assertEquals(selected.size(), 1, "More than one payment type is selected: " + selected);
            Assert.assertTrue(selected.get(0).equalsIgnoreCase(type), "Selected '" + selected.get(0) + "' instead of '" + type + "'.");
            sb.append(type).append(" -> ").append(page().describeEditableFields()).append('\n');
        }
        page().selectPaymentType(InsurancePaymentPage.PAYMENT_TYPES[0]);
        evidence("Fields per payment type (IP-TC-042 refund modes)", sb.toString());
        Assert.assertEquals(page().getSuccessfulPaymentWriteCount(), 0, "Changing payment type created a payment.");
    }

    // =========================================================================
    // Amount & text inputs
    // =========================================================================

    @Then("Insurance Payment amount fields should reject {string} and {string}")
    public void amount_fields_reject(String bad1, String bad2) {
        for (Map.Entry<String, String> f : InsurancePaymentPage.AMOUNT_FIELDS.entrySet()) {
            for (String bad : new String[] { bad1, bad2 }) {
                page().typeAndLeave(f.getValue(), bad);
                String kept = page().getValue(f.getValue());
                Assert.assertTrue(kept.isEmpty() || kept.matches("-?\\d*(\\.\\d+)?"),
                        f.getKey() + " accepted a non-numeric value '" + kept + "' for input '" + bad + "'.");
            }
        }
    }

    @When("User enters {string} in each Insurance Payment amount field")
    public void user_enters_in_each_amount_field(String amount) {
        observedAmounts.clear();
        for (Map.Entry<String, String> f : InsurancePaymentPage.AMOUNT_FIELDS.entrySet()) {
            page().typeAndLeave(f.getValue(), amount);
            observedAmounts.put(f.getKey(), page().getValue(f.getValue()));
        }
        evidence("Amount entry '" + amount + "'", observedAmounts.toString());
    }

    @Then("each Insurance Payment amount field should handle {string} as {string}")
    public void each_amount_field_should_handle(String amount, String expectation) {
        Assert.assertNull(page().findVisibleTechnicalError(), "A technical error was shown to the user.");
        for (Map.Entry<String, String> e : observedAmounts.entrySet()) {
            String kept = e.getValue();
            Assert.assertFalse(kept.toLowerCase(Locale.ROOT).contains("e") || kept.contains("NaN"),
                    e.getKey() + " shows a corrupted value '" + kept + "' for '" + amount + "'.");
            if (!kept.isEmpty()) {
                try {
                    new BigDecimal(kept);
                } catch (NumberFormatException nfe) {
                    Assert.fail(e.getKey() + " shows a non-numeric value '" + kept + "'.");
                }
            }
            if ("retained".equals(expectation)) {
                Assert.assertFalse(kept.isEmpty(), e.getKey() + " did not keep '" + amount + "'.");
                Assert.assertEquals(new BigDecimal(kept).compareTo(new BigDecimal(amount)), 0,
                        e.getKey() + " changed '" + amount + "' to '" + kept + "'.");
            }
        }
        Assert.assertEquals(page().getSuccessfulPaymentWriteCount(), 0, "Entering amounts created a payment.");
    }

    @Then("Insurance Payment status options should be available")
    public void status_options_available() {
        List<String> options = page().getStatusOptions();
        evidence("Status options", options.toString());
        Assert.assertFalse(options.isEmpty(), "The Status dropdown has no options.");
        String denial = options.stream().filter(o -> o.toLowerCase(Locale.ROOT).contains("den")).findFirst().orElse(options.get(0));
        page().selectStatus(denial);
    }

    @When("User enters denial code {string} and denial reason {string}")
    public void user_enters_denial_code_and_reason(String code, String reason) {
        enteredDenialCode = data(code);
        enteredDenialReason = data(reason);
        page().typeInto(InsurancePaymentPage.DENIAL_CODE, enteredDenialCode);
        page().typeInto(InsurancePaymentPage.DENIAL_REASON, enteredDenialReason);
    }

    @Then("Insurance Payment denial code and reason should respect their length limits")
    public void denial_code_and_reason_limits() {
        String code = page().getValue(InsurancePaymentPage.DENIAL_CODE);
        String reason = page().getValue(InsurancePaymentPage.DENIAL_REASON);
        Integer codeMax = page().getMaxLength(InsurancePaymentPage.DENIAL_CODE);
        Integer reasonMax = page().getMaxLength(InsurancePaymentPage.DENIAL_REASON);
        evidence("Denial fields", "Code typed '" + enteredDenialCode + "' kept '" + code + "' (max " + codeMax + ")\nReason kept "
                + reason.length() + " of " + enteredDenialReason.length() + " characters (max " + reasonMax + ")");
        Assert.assertNull(page().findVisibleTechnicalError(), "A technical error was shown to the user.");
        if (codeMax != null) {
            Assert.assertTrue(code.length() <= codeMax, "Denial Code kept more than " + codeMax + " characters.");
        }
        if (reasonMax != null) {
            Assert.assertTrue(reason.length() <= reasonMax, "Denial Reason kept more than " + reasonMax + " characters.");
        }
        String expectedCode = codeMax == null || enteredDenialCode.length() <= codeMax ? enteredDenialCode
                : enteredDenialCode.substring(0, codeMax);
        Assert.assertEquals(code, expectedCode, "Denial Code was changed unexpectedly.");
    }

    @When("User enters {string} in the Insurance Payment comment fields")
    public void user_enters_comment(String text) {
        enteredComment = data(text);
        page().typeInto(InsurancePaymentPage.PAYMENT_COMMENTS, enteredComment);
        page().typeInto(InsurancePaymentPage.STAFF_COMMENTS, enteredComment);
    }

    @Then("the Insurance Payment comment fields should handle the text as {string}")
    public void comment_fields_should_handle(String expectation) {
        Assert.assertNull(page().findVisibleTechnicalError(), "A technical error was shown to the user.");
        for (String id : new String[] { InsurancePaymentPage.PAYMENT_COMMENTS, InsurancePaymentPage.STAFF_COMMENTS }) {
            String kept = page().getValue(id).replace("\r\n", "\n");
            if ("retained".equals(expectation)) {
                Assert.assertEquals(kept, enteredComment, "Field " + id + " did not keep the comment text exactly.");
            } else {
                Assert.assertFalse(kept.isEmpty(), "Field " + id + " lost the long comment.");
                evidence("Long comment in " + id, "Kept " + kept.length() + " of " + enteredComment.length() + " characters");
            }
        }
    }

    @When("User attaches a harmless synthetic PDF to the Insurance Payment line")
    public void user_attaches_synthetic_pdf() throws IOException {
        Path pdf = Files.createTempFile("ip-synthetic-", ".pdf");
        String content = "%PDF-1.4\n1 0 obj<<>>endobj\ntrailer<<>>\n%%EOF\n";
        Files.write(pdf, content.getBytes(StandardCharsets.ISO_8859_1));
        pdf.toFile().deleteOnExit();
        lastFeedback = page().attachFile(pdf.toAbsolutePath().toString());
    }

    @Then("the attachment should be accepted or clearly rejected")
    public void attachment_accepted_or_rejected() {
        evidence("Attachment result", lastFeedback);
        Assert.assertNull(page().findVisibleTechnicalError(), "A technical error was shown to the user.");
        Assert.assertFalse(lastFeedback.isBlank(), "Attach gave no confirmation and no clear rejection message.");
    }

    // =========================================================================
    // Guarded posting (shared database) - skipped unless explicitly approved
    // =========================================================================

    private String requirePostingApproval() {
        if (!"true".equalsIgnoreCase(System.getProperty("ip.allowPosting"))) {
            throw new SkipException("Payment posting is disabled. Run with -Dip.allowPosting=true and -Dip.postingClaimId=<approved claim>.");
        }
        String claim = System.getProperty("ip.postingClaimId", "").trim();
        if (claim.isEmpty()) {
            throw new SkipException("No approved posting claim. Pass -Dip.postingClaimId=<isolated test claim ID>.");
        }
        return claim;
    }

    @When("User retrieves Insurance Payment line items for the approved posting claim")
    public void user_retrieves_line_items_for_approved_claim() {
        String claim = requirePostingApproval();
        lastFeedback = page().searchByClaimId(claim);
        Assert.assertTrue(page().getLineItemCount() > 0, blockedReason("line items for approved claim " + claim + " could not be retrieved"));
    }

    @Then("posting to Secondary Insurance should be refused when the claim has no secondary coverage")
    public void posting_to_secondary_refused() {
        requirePostingApproval();
        if (!page().getValue(InsurancePaymentPage.SECONDARY_INSURANCE).isBlank()) {
            throw new SkipException("The approved claim has secondary coverage; use a claim without secondary insurance.");
        }
        page().selectPaymentType("Secondary Insurance");
        page().typeAndLeave(InsurancePaymentPage.PAID_AMOUNT, "0.01");
        int before = page().getSuccessfulPaymentWriteCount();
        lastFeedback = page().clickApplyPayments();
        evidence("Secondary insurance posting attempt", lastFeedback);
        Assert.assertEquals(page().getSuccessfulPaymentWriteCount(), before, "A payment was posted to non-existent secondary coverage.");
        Assert.assertFalse(lastFeedback.isBlank(), "No message explained why the posting was refused.");
    }

    @Then("Apply Payments should be refused while Deposit Date is missing")
    public void apply_refused_without_deposit_date() {
        requirePostingApproval();
        page().typeAndLeave(InsurancePaymentPage.PAID_AMOUNT, "0.01");
        int before = page().getSuccessfulPaymentWriteCount();
        lastFeedback = page().clickApplyPayments();
        evidence("Apply without Deposit Date", lastFeedback);
        Assert.assertEquals(page().getSuccessfulPaymentWriteCount(), before, "A payment was posted without a Deposit Date.");
        Assert.assertFalse(lastFeedback.isBlank(), "No message explained that Deposit Date is required.");
    }

    @When("User posts a {string} Insurance Payment once")
    public void user_posts_payment_once(String kind) {
        requirePostingApproval();
        postedClaimNo = page().getValue(InsurancePaymentPage.FOR_CLAIM_NO);
        postedLineNo = page().getValue(InsurancePaymentPage.LINE_NO);
        outstandingBeforePosting = money(page().getValue(InsurancePaymentPage.OUTSTANDING_BALANCE));
        if (outstandingBeforePosting.compareTo(new BigDecimal("0.02")) < 0) {
            throw new SkipException("The approved line has no outstanding balance to post against.");
        }
        postedPaidAmount = "full".equals(kind) ? outstandingBeforePosting
                : outstandingBeforePosting.divide(new BigDecimal("2"), 2, RoundingMode.DOWN);
        page().typeAndLeave(InsurancePaymentPage.ALLOWED_AMOUNT, outstandingBeforePosting.toPlainString());
        page().typeAndLeave(InsurancePaymentPage.PAID_AMOUNT, postedPaidAmount.toPlainString());
        writesBeforePosting = page().getSuccessfulPaymentWriteCount();
        lastFeedback = page().clickApplyPayments();
        evidence("Posted " + kind + " payment", "Claim " + postedClaimNo + " line " + postedLineNo + "\nPaid " + postedPaidAmount
                + "\nMessage: " + lastFeedback + "\nWrites: " + page().getPaymentWriteRequests());
    }

    @Then("exactly one Insurance Payment transaction should be created and the balance should reconcile")
    public void exactly_one_transaction_and_balance_reconciles() {
        Assert.assertEquals(page().getSuccessfulPaymentWriteCount(), writesBeforePosting + 1, "Expected exactly one posting request to succeed.");
        page().searchByClaimId(postedClaimNo);
        BigDecimal expected = outstandingBeforePosting.subtract(postedPaidAmount);
        Map<String, String> line = page().getLineItems().stream()
                .filter(r -> postedClaimNo.equals(r.get("CLAIM NO.")) && postedLineNo.equals(r.get("LINE NO.")))
                .findFirst().orElse(null);
        Assert.assertNotNull(line, "The posted line is no longer listed for claim " + postedClaimNo);
        Assert.assertEquals(money(line.get("BALANCE DUE")).compareTo(expected), 0,
                "Balance did not reconcile: expected " + expected + " but found " + line.get("BALANCE DUE"));
    }

    @When("User enters a paid amount of outstanding balance {string} without submitting")
    public void user_enters_paid_relative_to_outstanding(String offset) {
        requirePostingApproval();
        BigDecimal outstanding = money(page().getValue(InsurancePaymentPage.OUTSTANDING_BALANCE));
        BigDecimal paid = outstanding.add(new BigDecimal(offset));
        page().typeAndLeave(InsurancePaymentPage.ALLOWED_AMOUNT, outstanding.toPlainString());
        page().typeAndLeave(InsurancePaymentPage.PAID_AMOUNT, paid.toPlainString());
        evidence("Paid vs outstanding", "Outstanding " + outstanding + ", paid " + paid
                + "\nAdjustment " + page().getValue(InsurancePaymentPage.ADJUSTMENT) + ", balance due " + page().getValue(InsurancePaymentPage.BALANCE_DUE));
    }

    @Then("Insurance Payment derived adjustment and balance should stay consistent")
    public void derived_adjustment_and_balance_consistent() {
        for (String id : new String[] { InsurancePaymentPage.ADJUSTMENT, InsurancePaymentPage.BALANCE_DUE }) {
            String v = page().getValue(id);
            Assert.assertTrue(v.isEmpty() || v.matches("-?\\d+(\\.\\d+)?"), "Derived field " + id + " shows '" + v + "'.");
        }
        Assert.assertEquals(page().getSuccessfulPaymentWriteCount(), 0, "A payment was created without pressing Apply Payments.");
    }

    @When("User attempts to submit the same Insurance Payment again")
    public void user_attempts_duplicate_submission() {
        requirePostingApproval();
        lastFeedback = page().clickApplyPayments();
        evidence("Duplicate submission attempt", lastFeedback + "\nWrites: " + page().getPaymentWriteRequests());
    }

    @Then("no unintended duplicate Insurance Payment transaction should exist")
    public void no_duplicate_transaction() {
        Assert.assertEquals(page().getSuccessfulPaymentWriteCount(), writesBeforePosting + 1,
                "A duplicate payment was posted: " + page().getPaymentWriteRequests());
    }
}
