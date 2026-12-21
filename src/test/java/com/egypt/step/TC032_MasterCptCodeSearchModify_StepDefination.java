package com.egypt.step;

import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.openqa.selenium.Dimension;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;

import com.egypt.page.LoginPage;
import com.egypt.page.MasterCptModifyPage;
import com.egypt.page.MasterCptSearchPage;
import com.egypt.utills.BaseClass;
import com.egypt.utills.ConfigReader;

import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import net.datafaker.Faker;

/**
 * Cucumber Step Definitions for Search/Modify -> Billing Details -> Master CPT Code (TC001 to TC054).
 *
 * Technical & Compliance Standards:
 * - Zero Thread.sleep(): all waits use explicit WebDriverWait + ExpectedConditions (15s+).
 * - Synthetic non-PII test data via Datafaker (net.datafaker.Faker for Java 17+).
 * - HIPAA Test Hygiene: never hardcode real patient PII; assertion messages log only synthetic CPT codes.
 * - Parallel-safe: serialized lock around live record mutation/restoration on test record "0000".
 * - Eclipse Cucumber Plugin 2.x clean: no escaped slashes in Cucumber Expressions; ASCII Unicode escapes.
 */
public class TC032_MasterCptCodeSearchModify_StepDefination extends BaseClass {

    private static final Faker FAKER = new Faker(Locale.ENGLISH);
    private static final DateTimeFormatter UI_DATE_FMT = DateTimeFormatter.ofPattern("MM/dd/yyyy");
    private static final Object MASTER_RECORD_MUTATION_LOCK = new Object();

    private MasterCptSearchPage searchPage;
    private MasterCptModifyPage modifyPage;

    // Scenario-scoped state (strictly synthetic CPT codes, zero patient PII)
    private String baseUrl;
    private List<String> comboFailures = new ArrayList<>();
    private List<String> sortFailures = new ArrayList<>();
    private boolean alphaHighlightedOk;
    private boolean alphaFilteredOk;
    private boolean alphaResetOk;
    private boolean caseInsensitiveOk;
    private boolean partialDescOk;
    private String origCptCode = "";
    private String origValuation = "";
    private String origDescription = "";
    private String origEffFrom = "";
    private String origEffTo = "";
    private String lastFeedback = "";
    private String lastUrlBeforeSubmit = "";
    private String lastValuationAfterTyping = "";
    private boolean fullUpdateVerified;

    private String safeCell(Map<String, String> row, String key, String defaultVal) {
        String v = row.get(key);
        return v == null ? defaultVal : v.trim();
    }

    private String resolveBaseUrl() {
        if (baseUrl == null || baseUrl.isEmpty()) {
            baseUrl = ConfigReader.get("app.url").replaceAll("/$", "");
        }
        return baseUrl;
    }

    private MasterCptSearchPage searchPage() {
        if (searchPage == null) {
            searchPage = new MasterCptSearchPage(driver);
        }
        return searchPage;
    }

    private MasterCptModifyPage modifyPage() {
        if (modifyPage == null) {
            modifyPage = new MasterCptModifyPage(driver);
        }
        return modifyPage;
    }

    private String generateSyntheticDesc(String prefix) {
        String word = FAKER.lorem().word().replaceAll("[^A-Za-z0-9]", "").trim();
        if (word.isEmpty()) {
            word = "Procedure";
        }
        String text = prefix + " " + word + " " + FAKER.number().digits(4);
        return text.length() > 80 ? text.substring(0, 80).trim() : text;
    }

    private void launchAndLoginAsOfficeManager() throws InterruptedException {
        resolveBaseUrl();
        if (getDriver() == null) {
            browserLaunch();
            if ("true".equalsIgnoreCase(System.getProperty("headless", "false"))) {
                getDriver().manage().window().setSize(new org.openqa.selenium.Dimension(1920, 1080));
            } else {
                maximizeWindow();
            }
            implicitlyWait(ConfigReader.getInt("wait.implicit"));
        }
        enterApplnUrl(baseUrl + "/login");
        LoginPage loginPage = new LoginPage(driver);
        loginPage.userNameAndPass(ConfigReader.get("staff.username"), ConfigReader.get("staff.password"));
        loginPage.clickBtn();
        String expectedDisplay = ConfigReader.get("staff.displayName");
        Assert.assertEquals(loginPage.suicessMessage(expectedDisplay), expectedDisplay,
                "Staff login failed before Master CPT Code Search/Modify workflow.");
    }

    private void openModifyForCode(String code) {
        searchPage().openDirectly(resolveBaseUrl());
        searchPage().enterCptCode(code);
        searchPage().clickSearchAndWait();
        Assert.assertTrue(searchPage().getResultRowCount() > 0,
                "Expected at least one Registry Results row for Master CPT code [" + code + "].");
        searchPage().clickCptCodeLinkByCode(code);
        modifyPage().waitForPageLoaded();
    }

    private void captureOriginalModifyFields() {
        origCptCode = modifyPage().getCptIdentifierValue();
        origValuation = modifyPage().getMarketValuationValue();
        origDescription = modifyPage().getDescriptionValue();
        origEffFrom = modifyPage().getEffectiveFromValue();
        origEffTo = modifyPage().getEffectiveToValue();
    }

    private void restoreMasterCptRecord(String code, String val, String desc, String fromDate, String toDate) {
        try {
            openModifyForCode(code);
            modifyPage().enterMarketValuation(val == null || val.isEmpty() ? "0" : val);
            modifyPage().enterDescription(desc);
            modifyPage().enterEffectiveFromByKeyboard(fromDate);
            modifyPage().enterEffectiveToByKeyboard(toDate);
            modifyPage().clickUpdateRegistryAndCaptureFeedback();
        } catch (Exception ignored) {
            // Best-effort cleanup so QA master data is never left altered
        }
    }

    private boolean isSuccessFeedback(String feedback) {
        String low = feedback == null ? "" : feedback.toLowerCase(Locale.ROOT);
        return low.contains("success") || low.contains("updated") || low.contains("saved");
    }

    // ==================== 1. Navigation, Defaults, UI & Currency Parity ====================

    @Given("Office Manager logs into EgyptHealthBook for Master CPT Code")
    public void officeManagerLogsIntoEgyptHealthBookForMasterCptCode() throws InterruptedException {
        launchAndLoginAsOfficeManager();
    }

    @Given("Office Manager is on Master CPT Code Search page")
    public void officeManagerIsOnMasterCptCodeSearchPage() throws InterruptedException {
        launchAndLoginAsOfficeManager();
        searchPage().openDirectly(resolveBaseUrl());
    }

    @When("User navigates to Master CPT Code via Search Modify Billing Details menu")
    public void userNavigatesToMasterCptCodeViaMenu() {
        searchPage().navigateViaMenu();
    }

    @Then("Master CPT Search page should load with heading {string}")
    public void masterCptSearchPageShouldLoadWithHeading(String expectedHeading) {
        Assert.assertTrue(searchPage().isSearchPageDisplayed(),
                "Search Master CPT Code page did not load cleanly.");
        Assert.assertEquals(searchPage().getPageHeading(), expectedHeading,
                "Search Master CPT Code heading mismatch.");
        Assert.assertTrue(searchPage().isControlPanelButtonVisible(),
                "Control Panel button should be visible on Search Master CPT Code page.");
    }

    @Then("Master CPT Search initial defaults, placeholders, buttons, and hidden grid should be valid")
    public void masterCptSearchInitialDefaultsShouldBeValid() {
        Assert.assertEquals(searchPage().getCptCodePlaceholder(), "Exact match...",
                "CPT Code placeholder mismatch.");
        Assert.assertEquals(searchPage().getPricePlaceholder(), "0.00",
                "Price greater than or Equal placeholder mismatch.");
        Assert.assertEquals(searchPage().getDescriptionPlaceholder(), "Keywords...",
                "Description placeholder mismatch.");
        Assert.assertEquals(searchPage().getSelectedOrderBy(), "CPT Code",
                "Order by should default to 'CPT Code'.");
        Assert.assertTrue(searchPage().areActionButtonsVisible(),
                "Search, Clear, and Control Panel buttons should all be visible.");
        Assert.assertFalse(searchPage().isResultsTableVisible(),
                "Registry Results table should remain hidden before Search is clicked.");
    }

    @Then("Master CPT Search Order by dropdown should list valid sort options and update selection")
    public void masterCptSearchOrderByDropdownShouldWork() {
        List<String> options = searchPage().getOrderByOptions();
        Assert.assertTrue(options.contains("CPT Code"),
                "Order by dropdown must include 'CPT Code'. Found: " + options);
        Assert.assertTrue(options.size() >= 2,
                "Order by dropdown should list multiple sort options. Found: " + options);
        for (String opt : options) {
            searchPage().selectOrderBy(opt);
            Assert.assertEquals(searchPage().getSelectedOrderBy(), opt,
                    "Order by selection did not update to [" + opt + "].");
        }
        searchPage().selectOrderBy("CPT Code");
    }

    @When("User clicks Control Panel button on Master CPT Search page")
    public void userClicksControlPanelButton() {
        searchPage().clickControlPanel();
    }

    @Then("User should navigate cleanly back to Office Manager Home screen")
    public void userShouldNavigateCleanlyBackToOfficeManagerHome() {
        String currentUrl = getApplnUrl();
        Assert.assertFalse(currentUrl.contains(MasterCptSearchPage.SEARCH_PATH),
                "Control Panel button did not navigate away from Search Master CPT Code.");
        Assert.assertTrue(currentUrl.contains("officemanager-home"),
                "DEFECT (TC004): Clicking 'Control Panel' as an Office Manager redirected to [" + currentUrl
                        + "] instead of Office Manager Home (/officemanager-home).");
    }

    @When("User clicks Search on Master CPT Search page with all filters empty")
    public void userClicksSearchWithAllFiltersEmpty() {
        searchPage().clickSearchAndWait();
    }

    @Then("Master CPT Registry Results should render 10 paginated rows, A-Z bar, columns, badges, and edit icons")
    public void masterCptRegistryResultsShouldRenderCorrectly() {
        Assert.assertTrue(searchPage().isResultsTableVisible(),
                "Registry Results table should be visible after default Search.");
        Assert.assertEquals(searchPage().getAlphabetButtonsCount(), 26,
                "A-Z Alphabet Filter bar should display 26 letter buttons.");
        List<String> expectedHeaders = Arrays.asList(
                "CPT Identifier", "Procedural Description", "Global Price", "Validity Period", "Actions");
        Assert.assertEquals(searchPage().getTableHeaders(), expectedHeaders,
                "Registry Results table headers mismatch.");
        List<Map<String, String>> rows = searchPage().getResultRows();
        Assert.assertEquals(rows.size(), 10,
                "Default blank search should render 10 rows on page 1.");
        Map<String, String> first = rows.get(0);
        Assert.assertEquals(first.get("hasLink"), "true",
                "CPT Identifier cell should render a clickable link/button.");
        Assert.assertEquals(first.get("hasEditIcon"), "true",
                "Actions cell should render an Edit pencil icon.");
        Assert.assertTrue(first.get("fromDate").matches("\\d{2}/\\d{2}/\\d{4}")
                        && first.get("toDate").matches("\\d{2}/\\d{2}/\\d{4}"),
                "Validity Period should display From/To dates in MM/DD/YYYY format. Found: " + first.get("validityRaw"));
        Assert.assertTrue(searchPage().isPaginationVisible(),
                "Pagination bar should be visible.");
        Assert.assertTrue(searchPage().getPageSizeText().contains("10"),
                "Page Size selector should default to '10 / page'. Found: " + searchPage().getPageSizeText());
    }

    @Then("Master CPT Search Price and Modify Market Valuation EGP fields should not display a Dollar icon beside EGP")
    public void masterCptCurrencyIconParityCheck() {
        boolean searchHasDollar = searchPage().hasDollarIconOnPriceField();
        openModifyForCode("000 EB");
        boolean modifyHasDollar = modifyPage().hasDollarIconOnValuationField();
        Assert.assertFalse(searchHasDollar || modifyHasDollar,
                "DEFECT (TC006): USD Dollar ($) icon is displayed instead of EGP currency symbol "
                        + "(Search Price hasDollar=" + searchHasDollar
                        + ", Modify Market Valuation (EGP) hasDollar=" + modifyHasDollar + ").");
    }

    // ==================== 2. Single-Field Search, Sorting & A-Z Filter ====================

    @When("User searches Master CPT by CPT Code {string}")
    public void userSearchesMasterCptByCode(String code) {
        searchPage().enterCptCode(code);
        searchPage().clickSearchAndWait();
    }

    @Then("Master CPT results should contain code {string} with description {string}")
    public void masterCptResultsShouldContainCodeAndDescription(String code, String desc) {
        List<Map<String, String>> rows = searchPage().getResultRows();
        Assert.assertFalse(rows.isEmpty(), "No rows returned for CPT Code [" + code + "].");
        boolean matched = rows.stream().anyMatch(r ->
                r.get("code").equalsIgnoreCase(code)
                        && r.get("description").toLowerCase(Locale.ROOT).contains(desc.toLowerCase(Locale.ROOT)));
        Assert.assertTrue(matched,
                "Expected CPT Code [" + code + "] with description [" + desc + "] in Registry Results.");
    }

    @Then("Master CPT results should contain matching rows for prefix {string}")
    public void masterCptResultsShouldContainMatchingPrefix(String prefix) {
        List<Map<String, String>> rows = searchPage().getResultRows();
        Assert.assertFalse(rows.isEmpty(), "Partial CPT Code search [" + prefix + "] returned 0 rows.");
        boolean allContain = rows.stream().allMatch(r ->
                r.get("code").toLowerCase(Locale.ROOT).contains(prefix.toLowerCase(Locale.ROOT)));
        Assert.assertTrue(allContain,
                "Every returned CPT code should contain partial query [" + prefix + "].");
    }

    @When("User verifies Master CPT case-insensitive code search for {string} and {string}")
    public void userVerifiesCaseInsensitiveCodeSearch(String lower1, String lower2) {
        searchPage().clickClear();
        searchPage().enterCptCode(lower1);
        searchPage().clickSearchAndWait();
        boolean match1 = searchPage().getResultRows().stream()
                .anyMatch(r -> r.get("code").equalsIgnoreCase(lower1));

        searchPage().clickClear();
        searchPage().enterCptCode(lower2);
        searchPage().clickSearchAndWait();
        boolean match2 = searchPage().getResultRows().stream()
                .anyMatch(r -> r.get("code").equalsIgnoreCase(lower2));

        caseInsensitiveOk = match1 && match2;
    }

    @Then("Master CPT case-insensitive code search should match uppercase results")
    public void masterCptCaseInsensitiveCodeSearchShouldMatch() {
        Assert.assertTrue(caseInsensitiveOk,
                "Lowercase CPT Code searches ('000 eb', '0001f') did not match uppercase records.");
    }

    @When("User searches Master CPT by Price greater than or Equal {string}")
    public void userSearchesMasterCptByPriceGte(String price) {
        searchPage().enterPriceGte(price);
        searchPage().clickSearchAndWait();
    }

    @Then("Every Master CPT result row should have Global Price at least {double}")
    public void everyMasterCptRowShouldHavePriceAtLeast(double minPrice) {
        List<Map<String, String>> rows = searchPage().getResultRows();
        Assert.assertFalse(rows.isEmpty(),
                "Expected Master CPT records with Global Price >= " + minPrice);
        for (Map<String, String> row : rows) {
            Double actual = MasterCptSearchPage.parsePriceValue(row.get("price"));
            Assert.assertNotNull(actual,
                    "Expected numeric Global Price for CPT [" + row.get("code") + "], found: " + row.get("price"));
            Assert.assertTrue(actual >= minPrice,
                    "CPT [" + row.get("code") + "] price " + actual + " is less than threshold " + minPrice);
        }
    }

    @Then("Master CPT Price greater than or Equal boundaries for 0, 0.00, exact price, and price plus 0.01 should work accurately")
    public void masterCptPriceBoundaryVerification() {
        List<Map<String, String>> pricedRows = searchPage().getResultRows();
        Assert.assertFalse(pricedRows.isEmpty(), "Need at least one priced row to validate price boundaries.");
        String sampleCode = pricedRows.get(0).get("code");
        Double samplePrice = MasterCptSearchPage.parsePriceValue(pricedRows.get(0).get("price"));
        Assert.assertNotNull(samplePrice, "Sample row price must be numeric for code [" + sampleCode + "].");

        // Price >= 0 and 0.00
        searchPage().clickClear();
        searchPage().enterPriceGte("0");
        searchPage().clickSearchAndWait();
        Assert.assertTrue(searchPage().getResultRowCount() > 0, "Price >= '0' should return records.");

        searchPage().clickClear();
        searchPage().enterPriceGte("0.00");
        searchPage().clickSearchAndWait();
        Assert.assertTrue(searchPage().getResultRowCount() > 0, "Price >= '0.00' should return records.");

        // Exact price P includes the sample record
        searchPage().clickClear();
        searchPage().enterCptCode(sampleCode);
        searchPage().enterPriceGte(String.format(Locale.US, "%.2f", samplePrice));
        searchPage().clickSearchAndWait();
        boolean includedAtP = searchPage().getResultRows().stream().anyMatch(r -> {
            Double p = MasterCptSearchPage.parsePriceValue(r.get("price"));
            return r.get("code").equalsIgnoreCase(sampleCode) && p != null && Math.abs(p - samplePrice) < 0.001;
        });
        Assert.assertTrue(includedAtP,
                "Price >= exact price (" + samplePrice + ") should include CPT [" + sampleCode + "].");

        // Price >= P + 0.01 excludes rows priced at exact P
        double above = samplePrice + 0.01;
        searchPage().enterPriceGte(String.format(Locale.US, "%.2f", above));
        searchPage().clickSearchAndWait();
        for (Map<String, String> row : searchPage().getResultRows()) {
            Double p = MasterCptSearchPage.parsePriceValue(row.get("price"));
            Assert.assertTrue(p != null && p >= above - 0.0001,
                    "Row with price " + p + " leaked into Price >= " + above + " boundary search.");
        }
    }

    @When("User searches Master CPT by Description {string}")
    public void userSearchesMasterCptByDescription(String desc) {
        searchPage().enterDescription(desc);
        searchPage().clickSearchAndWait();
    }

    @Then("Master CPT results should contain description matching {string}")
    public void masterCptResultsShouldContainDescription(String desc) {
        List<Map<String, String>> rows = searchPage().getResultRows();
        Assert.assertFalse(rows.isEmpty(), "Expected rows matching Description [" + desc + "].");
        boolean allMatch = rows.stream().allMatch(r ->
                r.get("description").toLowerCase(Locale.ROOT).contains(desc.toLowerCase(Locale.ROOT)));
        Assert.assertTrue(allMatch,
                "Every returned row description should contain [" + desc + "].");
    }

    @When("User verifies Master CPT partial and case-insensitive Description search for {string} and {string}")
    public void userVerifiesPartialCaseInsensitiveDescription(String kw1, String kw2) {
        searchPage().clickClear();
        searchPage().enterDescription(kw1);
        searchPage().clickSearchAndWait();
        List<Map<String, String>> rows1 = searchPage().getResultRows();
        boolean ok1 = !rows1.isEmpty() && rows1.stream()
                .allMatch(r -> r.get("description").toLowerCase(Locale.ROOT).contains(kw1.toLowerCase(Locale.ROOT)));

        searchPage().clickClear();
        searchPage().enterDescription(kw2);
        searchPage().clickSearchAndWait();
        List<Map<String, String>> rows2 = searchPage().getResultRows();
        boolean ok2 = !rows2.isEmpty() && rows2.stream()
                .allMatch(r -> r.get("description").toLowerCase(Locale.ROOT).contains(kw2.toLowerCase(Locale.ROOT)));

        partialDescOk = ok1 && ok2;
    }

    @Then("Master CPT partial and case-insensitive Description results should match expected records")
    public void masterCptPartialDescriptionShouldMatch() {
        Assert.assertTrue(partialDescOk,
                "Partial/case-insensitive Description searches ('ANEMIA', 'radio-induced') failed to return matching rows.");
    }

    @When("User executes Master CPT search sorted by each available Order by option")
    public void userExecutesSearchSortedByEachOrderByOption() {
        sortFailures.clear();
        List<String> options = searchPage().getOrderByOptions();
        for (String opt : options) {
            searchPage().selectOrderBy(opt);
            searchPage().clickSearchAndWait();
            if (searchPage().getResultRowCount() == 0 || searchPage().hasServerErrorMessage()) {
                sortFailures.add("Order by [" + opt + "] failed or returned 0 rows.");
            }
        }
        searchPage().selectOrderBy("CPT Code");
    }

    @Then("Master CPT results should sort cleanly across all Order by options without errors")
    public void masterCptResultsShouldSortCleanly() {
        Assert.assertTrue(sortFailures.isEmpty(),
                "Order by sort failures: " + String.join("; ", sortFailures));
    }

    @When("User filters Master CPT Registry Results by alphabet letters {string} and {string} and toggles off")
    public void userFiltersByAlphabetLettersAndTogglesOff(String letter1, String letter2) {
        String initialFirstCode = searchPage().getResultRows().get(0).get("code");

        searchPage().clickAlphabetLetter(letter1);
        boolean active1 = searchPage().isAlphabetLetterActive(letter1);
        List<Map<String, String>> rows1 = searchPage().getResultRows();
        boolean match1 = !rows1.isEmpty() && rows1.stream().allMatch(r ->
                r.get("description").toUpperCase(Locale.ROOT).startsWith(letter1.toUpperCase(Locale.ROOT))
                        || r.get("code").toUpperCase(Locale.ROOT).startsWith(letter1.toUpperCase(Locale.ROOT)));

        searchPage().clickAlphabetLetter(letter2);
        boolean active2 = searchPage().isAlphabetLetterActive(letter2) && !searchPage().isAlphabetLetterActive(letter1);
        List<Map<String, String>> rows2 = searchPage().getResultRows();
        boolean match2 = !rows2.isEmpty() && rows2.stream().allMatch(r ->
                r.get("description").toUpperCase(Locale.ROOT).startsWith(letter2.toUpperCase(Locale.ROOT))
                        || r.get("code").toUpperCase(Locale.ROOT).startsWith(letter2.toUpperCase(Locale.ROOT)));

        // Toggle off active letter2 by clicking it again
        searchPage().clickAlphabetLetter(letter2);
        boolean inactiveAfterToggle = !searchPage().isAlphabetLetterActive(letter2);
        String restoredFirstCode = searchPage().getResultRows().isEmpty()
                ? "" : searchPage().getResultRows().get(0).get("code");

        alphaHighlightedOk = active1 && active2;
        alphaFilteredOk = match1 && match2;
        alphaResetOk = inactiveAfterToggle && restoredFirstCode.equalsIgnoreCase(initialFirstCode);
    }

    @Then("Master CPT A-Z alphabet filter should highlight active letters, filter results, and restore unfiltered list on toggle")
    public void masterCptAlphabetFilterAssertions() {
        Assert.assertTrue(alphaHighlightedOk, "A-Z alphabet buttons did not highlight active selection.");
        Assert.assertTrue(alphaFilteredOk, "A-Z alphabet filter did not filter rows by selected starting letter.");
        Assert.assertTrue(alphaResetOk, "Toggling active A-Z letter off did not restore unfiltered Registry Results.");
    }

    // ==================== 3. Combined Search, Clear & Pagination ====================

    @When("User executes the following combined Master CPT searches:")
    public void userExecutesCombinedMasterCptSearches(DataTable table) {
        comboFailures.clear();
        for (Map<String, String> row : table.asMaps(String.class, String.class)) {
            searchPage().clickClear();
            String code = safeCell(row, "cptCode", "");
            String price = safeCell(row, "priceGte", "");
            String desc = safeCell(row, "description", "");
            String order = safeCell(row, "orderBy", "CPT Code");
            int expectedMin = Integer.parseInt(safeCell(row, "expectedMinRows", "1"));

            if (!code.isEmpty()) {
                searchPage().enterCptCode(code);
            }
            if (!price.isEmpty()) {
                searchPage().enterPriceGte(price);
            }
            if (!desc.isEmpty()) {
                searchPage().enterDescription(desc);
            }
            if (!order.isEmpty()) {
                searchPage().selectOrderBy(order);
            }
            searchPage().clickSearchAndWait();

            List<Map<String, String>> results = searchPage().getResultRows();
            if (results.size() < expectedMin) {
                comboFailures.add("Combo [code=" + code + ", price=" + price + ", desc=" + desc
                        + ", order=" + order + "] returned " + results.size() + " rows (expected >= " + expectedMin + ")");
                continue;
            }
            for (Map<String, String> res : results) {
                if (!code.isEmpty() && !res.get("code").toLowerCase(Locale.ROOT).contains(code.toLowerCase(Locale.ROOT))) {
                    comboFailures.add("Code mismatch for combo [" + code + "]: got " + res.get("code"));
                }
                if (!desc.isEmpty() && !res.get("description").toLowerCase(Locale.ROOT).contains(desc.toLowerCase(Locale.ROOT))) {
                    comboFailures.add("Description mismatch for combo [" + desc + "]: got " + res.get("description"));
                }
                if (!price.isEmpty()) {
                    double threshold = Double.parseDouble(price);
                    if (threshold > 0) {
                        Double actual = MasterCptSearchPage.parsePriceValue(res.get("price"));
                        if (actual == null || actual < threshold) {
                            comboFailures.add("Price mismatch for combo [>=" + price + "]: got " + res.get("price"));
                        }
                    }
                }
            }
        }
    }

    @Then("Every combined Master CPT search should satisfy all active criteria without errors")
    public void everyCombinedMasterCptSearchShouldPass() {
        Assert.assertTrue(comboFailures.isEmpty(),
                "Combined search validation failures: " + String.join(" | ", comboFailures));
    }

    @When("User combines Master CPT Search filters with A-Z letter {string} and Order by {string}")
    public void userCombinesSearchWithAlphabetAndOrder(String letter, String orderBy) {
        searchPage().enterCptCode("0001F");
        searchPage().enterPriceGte("10");
        searchPage().enterDescription("Heart");
        searchPage().selectOrderBy(orderBy);
        searchPage().clickSearchAndWait();
        Assert.assertFalse(searchPage().hasServerErrorMessage(),
                "Combined search + Order by produced a server error.");
        if (searchPage().getAlphabetButtonsCount() == 26) {
            searchPage().clickAlphabetLetter(letter);
            Assert.assertFalse(searchPage().hasServerErrorMessage(),
                    "Combining search filters with A-Z letter [" + letter + "] produced a server error.");
        }
    }

    @When("User clicks Clear on Master CPT Search page")
    public void userClicksClearOnMasterCptSearchPage() {
        searchPage().clickClear();
    }

    @Then("All Master CPT Search filters, Order by, active A-Z filter, and results should reset cleanly")
    public void allMasterCptSearchFiltersShouldResetCleanly() {
        Assert.assertEquals(searchPage().getCptCodeValue(), "", "CPT Code did not clear.");
        Assert.assertEquals(searchPage().getPriceValue(), "", "Price >= did not clear.");
        Assert.assertEquals(searchPage().getDescriptionValue(), "", "Description did not clear.");
        Assert.assertEquals(searchPage().getSelectedOrderBy(), "CPT Code", "Order by did not reset to 'CPT Code'.");
        Assert.assertEquals(searchPage().getActiveAlphabetLetter(), "", "Active A-Z letter filter did not clear.");
        Assert.assertFalse(searchPage().isResultsTableVisible(), "Registry Results grid did not reset on Clear.");
    }

    @Then("Master CPT Pagination Next, page 3, Previous, and last page should switch pages cleanly")
    public void masterCptPaginationShouldSwitchPagesCleanly() {
        Assert.assertEquals(searchPage().getActivePageNumber(), 1, "Initial active page should be 1.");
        Assert.assertTrue(searchPage().isPrevPageDisabled(), "Previous button should be disabled on page 1.");
        String page1FirstCode = searchPage().getResultRows().get(0).get("code");

        searchPage().clickNextPage();
        Assert.assertEquals(searchPage().getActivePageNumber(), 2, "Next click should activate page 2.");
        Assert.assertFalse(searchPage().isPrevPageDisabled(), "Previous should be enabled on page 2.");

        searchPage().clickPageNumber(3);
        Assert.assertEquals(searchPage().getActivePageNumber(), 3, "Clicking page 3 should activate page 3.");

        searchPage().clickPrevPage();
        Assert.assertEquals(searchPage().getActivePageNumber(), 2, "Previous from page 3 should activate page 2.");

        int lastPage = searchPage().getLastPageNumber();
        Assert.assertTrue(lastPage > 5, "Expected large paginated dataset (> 5 pages), found lastPage=" + lastPage);
        searchPage().clickLastPage();
        Assert.assertEquals(searchPage().getActivePageNumber(), lastPage, "Last page did not activate.");
        Assert.assertTrue(searchPage().getResultRowCount() > 0, "Last page returned 0 rows.");

        // Return to page 1 for page-size check
        searchPage().clickPageNumber(1);
        Assert.assertEquals(searchPage().getResultRows().get(0).get("code"), page1FirstCode,
                "Returning to page 1 did not restore initial first record.");
    }

    @Then("Master CPT Page Size selector should dynamically update visible row count for 20 and 50 per page")
    public void masterCptPageSizeSelectorShouldWork() {
        searchPage().selectPageSize(20);
        Assert.assertEquals(searchPage().getResultRowCount(), 20,
                "Selecting '20 / page' should display 20 rows in Registry Results.");

        searchPage().selectPageSize(50);
        Assert.assertEquals(searchPage().getResultRowCount(), 50,
                "Selecting '50 / page' should display 50 rows in Registry Results.");
    }

    // ==================== 4. Negative & Edge Cases on Search ====================

    @When("User searches Master CPT with conflicting Code {string} and Description {string}")
    public void userSearchesConflictingCriteria(String code, String desc) {
        searchPage().enterCptCode(code);
        searchPage().enterDescription(desc);
        searchPage().clickSearchAndWait();
    }

    @Then("Master CPT Search should display clean empty state with zero server errors")
    public void masterCptSearchShouldDisplayEmptyState() {
        Assert.assertTrue(searchPage().isEmptyStateDisplayed(),
                "Expected empty/No data state, but found " + searchPage().getResultRowCount() + " rows.");
        Assert.assertFalse(searchPage().hasServerErrorMessage(),
                "Unexpected server error message displayed: " + searchPage().getToastMessages());
    }

    @Then("Master CPT Search Price field should handle negative, non-numeric, and boundary decimal inputs cleanly without HTTP 500")
    public void masterCptSearchPriceInvalidAndBoundaryInputs() {
        List<String> invalidInputs = Arrays.asList("-50", "abc", "@#$%");
        for (String bad : invalidInputs) {
            searchPage().clickClear();
            searchPage().enterPriceGte(bad);
            searchPage().clickSearchAndWait();
            Assert.assertFalse(searchPage().hasServerErrorMessage(),
                    "Invalid Search Price [" + bad + "] triggered server error: " + searchPage().getToastMessages());
            Assert.assertFalse(searchPage().isAnyAlertPresentAndDismiss(),
                    "Unexpected JS alert triggered for Search Price [" + bad + "].");
        }

        List<String> boundaryInputs = Arrays.asList("0.01", "99999999.99", "123.456789");
        for (String bound : boundaryInputs) {
            searchPage().clickClear();
            searchPage().enterPriceGte(bound);
            searchPage().clickSearchAndWait();
            Assert.assertFalse(searchPage().hasServerErrorMessage(),
                    "Boundary Search Price [" + bound + "] triggered server error: " + searchPage().getToastMessages());
        }
    }

    @Then("Master CPT Search should handle whitespace-only and padded inputs cleanly")
    public void masterCptSearchWhitespaceHandling() {
        searchPage().clickClear();
        searchPage().enterCptCode("     ");
        searchPage().enterDescription("     ");
        searchPage().clickSearchAndWait();
        Assert.assertFalse(searchPage().hasServerErrorMessage(),
                "Whitespace-only search caused server error.");

        searchPage().clickClear();
        searchPage().enterCptCode("  000 EB  ");
        searchPage().clickSearchAndWait();
        Assert.assertFalse(searchPage().hasServerErrorMessage(),
                "Padded CPT Code search caused server error.");
        Assert.assertTrue(searchPage().getResultRowCount() > 0,
                "DEFECT (TC031): Leading/trailing spaces in CPT Code ('  000 EB  ') were not trimmed and returned 0 rows.");
    }

    @Then("Rapid repeated Search clicks on Master CPT should not duplicate rows or leave spinner stuck")
    public void rapidRepeatedSearchClicksStability() {
        searchPage().clickClear();
        searchPage().enterCptCode("0000");
        searchPage().rapidClickSearch(4);
        Assert.assertFalse(searchPage().hasServerErrorMessage(),
                "Rapid Search clicks triggered server error.");
        int count = searchPage().getResultRowCount();
        Assert.assertTrue(count > 0 && count <= 10,
                "Rapid Search clicks produced unexpected row count on page 1: " + count);
    }

    // ==================== 5. Modify Interlink, Pre-Population, Updates & Revert/Cancel ====================

    @Then("Clicking CPT Identifier link and Edit pencil icon for {string} should open identical Modify Master CPT pages")
    public void clickingLinkAndEditIconOpenIdenticalModifyPages(String code) {
        searchPage().clickCptCodeLinkByCode(code);
        modifyPage().waitForPageLoaded();
        String urlViaLink = getApplnUrl();
        Assert.assertTrue(urlViaLink.contains(MasterCptModifyPage.MODIFY_PATH),
                "Clicking CPT Identifier link did not open Modify Master CPT page.");
        Assert.assertEquals(modifyPage().getPageHeading(), "Modify Master CPT Code",
                "Modify Master CPT Code heading mismatch.");
        Assert.assertTrue(modifyPage().areAllSectionAndActionElementsVisible(),
                "Expected Code Metadata, Life-cycle & Validity sections and Back/Update Registry/Revert Changes/Cancel buttons.");

        modifyPage().clickBack();
        searchPage().waitForPageLoaded();
        searchPage().enterCptCode(code);
        searchPage().clickSearchAndWait();
        searchPage().clickEditIconByCode(code);
        modifyPage().waitForPageLoaded();
        String urlViaIcon = getApplnUrl();
        Assert.assertEquals(urlViaIcon, urlViaLink,
                "Edit pencil icon URL [" + urlViaIcon + "] differed from CPT Identifier link URL [" + urlViaLink + "].");
    }

    @Then("Modify Master CPT form for {string} should pre-populate all fields and show accurate 1000-character counter")
    public void modifyMasterCptPrePopulationAndCounter(String code) {
        Assert.assertEquals(modifyPage().getCptIdentifierValue(), code,
                "Pre-populated CPT Identifier mismatch.");
        String desc = modifyPage().getDescriptionValue();
        Assert.assertFalse(desc.isEmpty(), "Pre-populated Procedural Description should not be empty.");
        String expectedCounter = desc.length() + " / 1000";
        Assert.assertEquals(modifyPage().getDescriptionCounterText(), expectedCounter,
                "Live character counter mismatch on Modify Master CPT Code.");
        Assert.assertTrue(modifyPage().getEffectiveFromValue().matches("\\d{2}/\\d{2}/\\d{4}"),
                "Pre-populated Effective From should match MM/DD/YYYY.");
        Assert.assertTrue(modifyPage().getEffectiveToValue().matches("\\d{2}/\\d{2}/\\d{4}"),
                "Pre-populated Effective To should match MM/DD/YYYY.");
    }

    @Then("Clicking Back and Cancel on Modify Master CPT for {string} should discard unsaved edits and return to Search")
    public void clickingBackAndCancelDiscardUnsavedEdits(String code) {
        synchronized (MASTER_RECORD_MUTATION_LOCK) {
            openModifyForCode(code);
            captureOriginalModifyFields();

            // Test Back button
            modifyPage().enterDescription(generateSyntheticDesc("UnsavedBack"));
            modifyPage().clickBack();
            searchPage().waitForPageLoaded();

            openModifyForCode(code);
            Assert.assertEquals(modifyPage().getDescriptionValue(), origDescription,
                    "Back button persisted an unsaved description change.");

            // Test Cancel button
            modifyPage().enterDescription(generateSyntheticDesc("UnsavedCancel"));
            modifyPage().enterMarketValuation("777.77");
            modifyPage().clickCancel();
            searchPage().waitForPageLoaded();

            openModifyForCode(code);
            Assert.assertEquals(modifyPage().getDescriptionValue(), origDescription,
                    "Cancel button persisted an unsaved description change.");
            Assert.assertEquals(modifyPage().getMarketValuationValue(), origValuation,
                    "Cancel button persisted an unsaved valuation change.");
        }
    }

    @Then("Updating Procedural Description and Market Valuation EGP on Master CPT {string} should persist and restore cleanly")
    public void updatingDescriptionAndValuationPersists(String code) {
        synchronized (MASTER_RECORD_MUTATION_LOCK) {
            openModifyForCode(code);
            captureOriginalModifyFields();
            try {
                // TC037: Modify Description only
                String newDesc = generateSyntheticDesc("QA Master Desc");
                modifyPage().enterDescription(newDesc);
                String fb1 = modifyPage().clickUpdateRegistryAndCaptureFeedback();
                Assert.assertTrue(isSuccessFeedback(fb1) || getApplnUrl().contains(MasterCptSearchPage.SEARCH_PATH),
                        "Updating Procedural Description did not confirm success. Feedback: " + fb1);

                openModifyForCode(code);
                Assert.assertEquals(modifyPage().getDescriptionValue(), newDesc,
                        "Updated Procedural Description did not persist on Modify Master CPT.");

                // TC038: Modify Market Valuation (EGP) with integer then decimal
                modifyPage().enterMarketValuation("250");
                String fb2 = modifyPage().clickUpdateRegistryAndCaptureFeedback();
                Assert.assertTrue(isSuccessFeedback(fb2) || getApplnUrl().contains(MasterCptSearchPage.SEARCH_PATH),
                        "Updating integer Market Valuation failed. Feedback: " + fb2);

                openModifyForCode(code);
                modifyPage().enterMarketValuation("149.95");
                String fb3 = modifyPage().clickUpdateRegistryAndCaptureFeedback();
                Assert.assertTrue(isSuccessFeedback(fb3) || getApplnUrl().contains(MasterCptSearchPage.SEARCH_PATH),
                        "Updating decimal Market Valuation failed. Feedback: " + fb3);

                searchPage().openDirectly(resolveBaseUrl());
                searchPage().enterCptCode(code);
                searchPage().clickSearchAndWait();
                Map<String, String> updatedRow = searchPage().getResultRows().stream()
                        .filter(r -> r.get("code").equalsIgnoreCase(code))
                        .findFirst().orElse(null);
                Assert.assertNotNull(updatedRow, "Updated row not found in Registry Results for [" + code + "].");
                Assert.assertEquals(updatedRow.get("description"), newDesc,
                        "Registry Results did not display updated Procedural Description.");
                Double savedPrice = MasterCptSearchPage.parsePriceValue(updatedRow.get("price"));
                Assert.assertNotNull(savedPrice, "Global Price should display saved EGP amount.");
                Assert.assertEquals(savedPrice, 149.95, 0.01,
                        "Global Price in Registry Results did not match saved 149.95 EGP.");
            } finally {
                restoreMasterCptRecord(code, origValuation, origDescription, origEffFrom, origEffTo);
            }
        }
    }

    @When("User performs full-field simultaneous Master CPT update on {string} with the following data and restores original:")
    public void userPerformsFullFieldSimultaneousUpdate(String code, DataTable dataTable) {
        synchronized (MASTER_RECORD_MUTATION_LOCK) {
            fullUpdateVerified = false;
            Map<String, String> data = dataTable.asMaps(String.class, String.class).get(0);
            String newVal = data.get("valuation").trim();
            String newFrom = data.get("effectiveFrom").trim();
            String newTo = data.get("effectiveTo").trim();
            String newDesc = generateSyntheticDesc("QA FullUpdate");

            openModifyForCode(code);
            captureOriginalModifyFields();
            try {
                // TC039: Use Calendar Picker for Effective From and keyboard for Effective To
                LocalDate fromLocal = LocalDate.parse(newFrom, UI_DATE_FMT);
                modifyPage().enterMarketValuation(newVal);
                modifyPage().enterDescription(newDesc);
                modifyPage().selectEffectiveFromCalendar(fromLocal);
                modifyPage().enterEffectiveToByKeyboard(newTo);
                String fb = modifyPage().clickUpdateRegistryAndCaptureFeedback();
                Assert.assertTrue(isSuccessFeedback(fb) || getApplnUrl().contains(MasterCptSearchPage.SEARCH_PATH),
                        "Full-field Update Registry did not confirm success. Feedback: " + fb);

                searchPage().openDirectly(resolveBaseUrl());
                searchPage().enterCptCode(code);
                searchPage().clickSearchAndWait();
                Map<String, String> row = searchPage().getResultRows().stream()
                        .filter(r -> r.get("code").equalsIgnoreCase(code))
                        .findFirst().orElse(null);
                Assert.assertNotNull(row, "Updated Master CPT [" + code + "] missing in Registry Results.");
                Assert.assertEquals(row.get("description"), newDesc, "Description mismatch in Registry Results.");
                Assert.assertEquals(row.get("fromDate"), newFrom, "From date mismatch in Registry Results.");
                Assert.assertEquals(row.get("toDate"), newTo, "To date mismatch in Registry Results.");

                searchPage().clickCptCodeLinkByCode(code);
                modifyPage().waitForPageLoaded();
                Assert.assertEquals(modifyPage().getDescriptionValue(), newDesc,
                        "Reopened Modify description mismatch.");
                Assert.assertEquals(modifyPage().getEffectiveFromValue(), newFrom,
                        "Reopened Modify Effective From mismatch.");
                Assert.assertEquals(modifyPage().getEffectiveToValue(), newTo,
                        "Reopened Modify Effective To mismatch.");
                fullUpdateVerified = true;
            } finally {
                restoreMasterCptRecord(code, origValuation, origDescription, origEffFrom, origEffTo);
            }
        }
    }

    @Then("All modified Master CPT fields should persist in Registry Results and reopened Modify form")
    public void allModifiedMasterCptFieldsShouldPersist() {
        Assert.assertTrue(fullUpdateVerified,
                "Full-field simultaneous Master CPT update verification did not complete.");
    }

    @Then("Master CPT Modify for {string} should accept equal dates {string} and leap-year date {string} and restore cleanly")
    public void masterCptModifyEqualAndLeapYearDates(String code, String equalDate, String leapDate) {
        synchronized (MASTER_RECORD_MUTATION_LOCK) {
            openModifyForCode(code);
            captureOriginalModifyFields();
            try {
                // Verify leap-year date 02/29/2028 first
                modifyPage().enterEffectiveFromByKeyboard("01/01/2028");
                modifyPage().enterEffectiveToByKeyboard(leapDate);
                String fbLeap = modifyPage().clickUpdateRegistryAndCaptureFeedback();
                Assert.assertTrue(isSuccessFeedback(fbLeap) || getApplnUrl().contains(MasterCptSearchPage.SEARCH_PATH),
                        "Leap-year Effective To [" + leapDate + "] was rejected. Feedback: " + fbLeap);

                openModifyForCode(code);
                Assert.assertEquals(modifyPage().getEffectiveToValue(), leapDate,
                        "Leap-year date [" + leapDate + "] did not persist accurately.");

                // Verify single-day equal dates (Effective From == Effective To)
                modifyPage().enterEffectiveFromByKeyboard(equalDate);
                modifyPage().enterEffectiveToByKeyboard(equalDate);
                String fbEq = modifyPage().clickUpdateRegistryAndCaptureFeedback();
                Assert.assertTrue(isSuccessFeedback(fbEq) || getApplnUrl().contains(MasterCptSearchPage.SEARCH_PATH),
                        "DEFECT (TC041): Single-day equal validity (Effective From == Effective To = " + equalDate
                                + ") was rejected [Feedback: " + fbEq
                                + "] (Note: leap-year 02/29/2028 persisted cleanly).");

                openModifyForCode(code);
                Assert.assertEquals(modifyPage().getEffectiveFromValue(), equalDate,
                        "Saved equal Effective From date mismatch.");
                Assert.assertEquals(modifyPage().getEffectiveToValue(), equalDate,
                        "Saved equal Effective To date mismatch.");
            } finally {
                restoreMasterCptRecord(code, origValuation, origDescription, origEffFrom, origEffTo);
            }
        }
    }

    @When("User opens Modify Master CPT page for {string}")
    public void userOpensModifyMasterCptPageForCode(String code) {
        openModifyForCode(code);
        captureOriginalModifyFields();
    }

    @When("User opens Modify Master CPT page for {string} and edits all fields without saving")
    public void userOpensModifyAndEditsAllFieldsWithoutSaving(String code) {
        openModifyForCode(code);
        captureOriginalModifyFields();
        modifyPage().enterMarketValuation("555.55");
        modifyPage().enterDescription(generateSyntheticDesc("EditedBeforeRevert"));
        modifyPage().enterEffectiveFromByKeyboard("03/03/2026");
        modifyPage().enterEffectiveToByKeyboard("09/09/2026");
    }

    @When("User clicks Revert Changes on Modify Master CPT page")
    public void userClicksRevertChanges() {
        modifyPage().clickRevertChanges();
    }

    @Then("Modify Master CPT fields should revert to the originally loaded values instead of clearing to blank")
    public void modifyMasterCptFieldsShouldRevertToOriginal() {
        String actualCode = modifyPage().getCptIdentifierValue();
        String actualDesc = modifyPage().getDescriptionValue();
        String actualFrom = modifyPage().getEffectiveFromValue();
        String actualTo = modifyPage().getEffectiveToValue();
        Assert.assertEquals(actualCode, origCptCode,
                "DEFECT (TC042): 'Revert Changes' wiped CPT Identifier to [" + actualCode
                        + "] instead of restoring [" + origCptCode + "].");
        Assert.assertEquals(actualDesc, origDescription,
                "DEFECT (TC042): 'Revert Changes' wiped Procedural Description to [" + actualDesc
                        + "] instead of restoring [" + origDescription + "].");
        Assert.assertEquals(actualFrom, origEffFrom,
                "DEFECT (TC042): 'Revert Changes' wiped Effective From to [" + actualFrom
                        + "] instead of restoring [" + origEffFrom + "].");
        Assert.assertEquals(actualTo, origEffTo,
                "DEFECT (TC042): 'Revert Changes' wiped Effective To to [" + actualTo
                        + "] instead of restoring [" + origEffTo + "].");
    }

    // ==================== 6. Negative & Boundary Validations on Modify ====================

    @Then("Master CPT Identifier field should be read-only or strictly guarded against blank and duplicate key tampering")
    public void masterCptIdentifierReadOnlyOrGuarded() {
        boolean readOnly = modifyPage().isCptIdentifierReadOnlyOrDisabled();
        Assert.assertTrue(readOnly,
                "DEFECT (TC044): Primary-key field 'CPT Identifier*' on Modify Master CPT Code is editable "
                        + "(disabled=false, readOnly=false) instead of being locked/read-only like Modify ICD Code.");
    }

    @When("User leaves mandatory Master CPT field {string} blank and clicks Update Registry")
    public void userLeavesMandatoryFieldBlankAndClicksUpdate(String missingField) {
        switch (missingField) {
            case "Procedural Description":
                modifyPage().clearDescription();
                break;
            case "Effective From":
                modifyPage().clearEffectiveFrom();
                break;
            case "Effective To":
                modifyPage().clearEffectiveTo();
                break;
            case "All Blank":
                modifyPage().clearDescription();
                modifyPage().clearEffectiveFrom();
                modifyPage().clearEffectiveTo();
                break;
            default:
                throw new IllegalArgumentException("Unsupported missingField: " + missingField);
        }
        lastUrlBeforeSubmit = getApplnUrl();
        lastFeedback = modifyPage().clickUpdateRegistryAndCaptureFeedback();
    }

    @Then("Master CPT Update Registry should be blocked with inline required-field validation error")
    public void masterCptUpdateShouldBeBlockedWithInlineError() {
        List<String> errors = modifyPage().getInlineErrors();
        Assert.assertTrue(modifyPage().isModifyPageDisplayed(),
                "Submission should remain blocked on Modify Master CPT page. Feedback: " + lastFeedback);
        Assert.assertFalse(errors.isEmpty(),
                "Expected inline required-field validation error(s), found none. Feedback: " + lastFeedback);
    }

    @When("User enters whitespace-only Procedural Description and clicks Update Registry")
    public void userEntersWhitespaceOnlyDescriptionAndClicksUpdate() {
        synchronized (MASTER_RECORD_MUTATION_LOCK) {
            modifyPage().enterDescription("     ");
            lastUrlBeforeSubmit = getApplnUrl();
            lastFeedback = modifyPage().clickUpdateRegistryAndCaptureFeedback();
            // If QA app erroneously saved whitespace, restore immediately before asserting
            if (isSuccessFeedback(lastFeedback) || getApplnUrl().contains(MasterCptSearchPage.SEARCH_PATH)) {
                restoreMasterCptRecord(origCptCode, origValuation, origDescription, origEffFrom, origEffTo);
            }
        }
    }

    @Then("Master CPT Update Registry should block whitespace-only Description with validation error")
    public void masterCptShouldBlockWhitespaceDescription() {
        boolean blocked = !isSuccessFeedback(lastFeedback)
                && (!modifyPage().getInlineErrors().isEmpty()
                || lastFeedback.toLowerCase(Locale.ROOT).contains("required")
                || lastFeedback.toLowerCase(Locale.ROOT).contains("error"));
        Assert.assertTrue(blocked,
                "DEFECT (TC046): Whitespace-only Procedural Description ('     ') was accepted instead of being blocked. "
                        + "Feedback: " + lastFeedback);
    }

    @When("User tests invalid Market Valuation EGP {string} on Modify Master CPT")
    public void userTestsInvalidMarketValuation(String invalidPrice) {
        synchronized (MASTER_RECORD_MUTATION_LOCK) {
            modifyPage().enterMarketValuation(invalidPrice);
            lastValuationAfterTyping = modifyPage().getMarketValuationValue();
            lastUrlBeforeSubmit = getApplnUrl();
            // If Ant InputNumber already sanitized/clamped negative or non-numeric input before submit, skip save
            boolean isNegative = invalidPrice.startsWith("-");
            boolean isAlphaOrSym = !isNegative && invalidPrice.matches(".*[^0-9.].*");
            if ((isNegative && !lastValuationAfterTyping.startsWith("-"))
                    || (isAlphaOrSym && lastValuationAfterTyping.matches("[0-9.]*"))) {
                lastFeedback = "SANITIZED_BY_INPUT:" + lastValuationAfterTyping;
                return;
            }
            lastFeedback = modifyPage().clickUpdateRegistryAndCaptureFeedback();
            // Safety net: if QA app saved an invalid/negative price, restore immediately before failing test
            if (isSuccessFeedback(lastFeedback) || getApplnUrl().contains(MasterCptSearchPage.SEARCH_PATH)) {
                restoreMasterCptRecord(origCptCode, origValuation, origDescription, origEffFrom, origEffTo);
            }
        }
    }

    @Then("Master CPT Modify should reject or block invalid valuation {string} without saving negative price")
    public void masterCptShouldRejectInvalidValuation(String invalidPrice) {
        boolean isNegative = invalidPrice.startsWith("-");
        boolean isOverflow = invalidPrice.length() >= 12;
        if (lastFeedback.startsWith("SANITIZED_BY_INPUT:")) {
            Assert.assertFalse(lastValuationAfterTyping.startsWith("-"),
                    "Negative sign persisted in Market Valuation input: " + lastValuationAfterTyping);
            return;
        }
        if (isNegative) {
            Assert.assertFalse(isSuccessFeedback(lastFeedback),
                    "DEFECT (TC047): Negative Market Valuation [" + invalidPrice
                            + "] (retained in input as '" + lastValuationAfterTyping
                            + "') was accepted by Update Registry instead of being blocked. Feedback: " + lastFeedback);
        } else if (isOverflow) {
            Assert.assertFalse(lastFeedback.contains("500"),
                    "Overflow Market Valuation [" + invalidPrice + "] triggered HTTP 500.");
            Assert.assertFalse(isSuccessFeedback(lastFeedback),
                    "DEFECT (TC047): Unrealistic overflow valuation [" + invalidPrice
                            + "] saved without numeric limit validation. Feedback: " + lastFeedback);
        } else {
            Assert.assertFalse(lastFeedback.contains("500"),
                    "Non-numeric Market Valuation [" + invalidPrice + "] triggered HTTP 500.");
            Assert.assertFalse(modifyPage().isAnyAlertPresentAndDismiss(),
                    "Unexpected JS alert for valuation [" + invalidPrice + "].");
        }
    }

    @When("User enters reversed Master CPT dates Effective From {string} and Effective To {string} and clicks Update Registry")
    public void userEntersReversedDatesAndClicksUpdate(String fromDate, String toDate) {
        synchronized (MASTER_RECORD_MUTATION_LOCK) {
            modifyPage().enterEffectiveFromByKeyboard(fromDate);
            modifyPage().enterEffectiveToByKeyboard(toDate);
            lastUrlBeforeSubmit = getApplnUrl();
            lastFeedback = modifyPage().clickUpdateRegistryAndCaptureFeedback();
            if (isSuccessFeedback(lastFeedback) || getApplnUrl().contains(MasterCptSearchPage.SEARCH_PATH)) {
                restoreMasterCptRecord(origCptCode, origValuation, origDescription, origEffFrom, origEffTo);
            }
        }
    }

    @Then("Master CPT Update Registry should reject the reversed date range without reporting Success")
    public void masterCptShouldRejectReversedDateRange() {
        Assert.assertFalse(isSuccessFeedback(lastFeedback),
                "DEFECT (TC048): Reversed date range (Effective From > Effective To) was accepted and reported success: ["
                        + lastFeedback + "].");
        Assert.assertTrue(modifyPage().isModifyPageDisplayed() || !modifyPage().getInlineErrors().isEmpty(),
                "Reversed date range should remain blocked on Modify page with a validation error.");
    }

    @When("User enters malformed Master CPT date {string} in Effective From and Effective To")
    public void userEntersMalformedDate(String malformedDate) {
        modifyPage().enterEffectiveFromByKeyboard(malformedDate);
        modifyPage().enterEffectiveToByKeyboard(malformedDate);
    }

    @Then("Master CPT DatePicker should reject or clear malformed date {string} without crashing")
    public void masterCptDatePickerShouldHandleMalformedDate(String malformedDate) {
        String actualFrom = modifyPage().getEffectiveFromValue();
        String actualTo = modifyPage().getEffectiveToValue();
        Assert.assertFalse(actualFrom.equals(malformedDate),
                "Effective From DatePicker accepted malformed date [" + malformedDate + "].");
        Assert.assertFalse(actualTo.equals(malformedDate),
                "Effective To DatePicker accepted malformed date [" + malformedDate + "].");
        Assert.assertFalse(modifyPage().isAnyAlertPresentAndDismiss(),
                "Malformed date [" + malformedDate + "] triggered unexpected browser alert.");
    }

    @Then("Master CPT Modify Description should enforce 1000-char counter boundaries and persist multiline Arabic text cleanly")
    public void masterCptDescriptionLengthCounterAndUnicodeSupport() {
        synchronized (MASTER_RECORD_MUTATION_LOCK) {
            openModifyForCode("0000");
            captureOriginalModifyFields();
            try {
                // TC050: 999, 1000, and 1050 chars
                String s999 = String.join("", Collections.nCopies(999, "A"));
                modifyPage().enterDescription(s999);
                Assert.assertEquals(modifyPage().getDescriptionCounterText(), "999 / 1000",
                        "Counter did not display '999 / 1000' for 999-char input.");

                String s1000 = String.join("", Collections.nCopies(1000, "B"));
                modifyPage().enterDescription(s1000);
                Assert.assertEquals(modifyPage().getDescriptionCounterText(), "1000 / 1000",
                        "Counter did not display '1000 / 1000' for 1000-char input.");

                String s1050 = String.join("", Collections.nCopies(1050, "C"));
                modifyPage().enterDescription(s1050);
                Assert.assertTrue(modifyPage().getDescriptionValue().length() <= 1000,
                        "Procedural Description allowed more than 1000 characters: "
                                + modifyPage().getDescriptionValue().length());
                Assert.assertEquals(modifyPage().getDescriptionCounterText(), "1000 / 1000",
                        "Counter should cap at '1000 / 1000' when entering 1050 chars.");

                // TC051: Multiline + Arabic Unicode (ASCII escapes for Eclipse safety)
                String multilineArabic = "Line 1: Master CPT Clinical Procedure\nLine 2: \u0641\u062d\u0635 \u0637\u0628\u064a \u0634\u0627\u0645\u0644";
                modifyPage().enterDescription(multilineArabic);
                Assert.assertEquals(modifyPage().getDescriptionCounterText(),
                        multilineArabic.length() + " / 1000",
                        "Counter mismatch for multiline Arabic description.");
                String fb = modifyPage().clickUpdateRegistryAndCaptureFeedback();
                Assert.assertTrue(isSuccessFeedback(fb) || getApplnUrl().contains(MasterCptSearchPage.SEARCH_PATH),
                        "Saving multiline + Arabic description failed. Feedback: " + fb);

                openModifyForCode("0000");
                Assert.assertTrue(modifyPage().getDescriptionValue().contains("\u0641\u062d\u0635 \u0637\u0628\u064a"),
                        "Arabic/Unicode text was garbled or lost after Update Registry.");
            } finally {
                restoreMasterCptRecord("0000", origValuation, origDescription, origEffFrom, origEffTo);
            }
        }
    }

    @Then("Rapid double-click on Update Registry for Master CPT {string} should save once cleanly and restore original")
    public void rapidDoubleClickUpdateRegistryIdempotency(String code) {
        synchronized (MASTER_RECORD_MUTATION_LOCK) {
            openModifyForCode(code);
            captureOriginalModifyFields();
            try {
                String updatedDesc = generateSyntheticDesc("QA DoubleClick");
                modifyPage().enterDescription(updatedDesc);
                String fb = modifyPage().doubleClickUpdateRegistryAndCaptureFeedback();
                Assert.assertFalse(fb.contains("500"),
                        "Rapid double-click on Update Registry triggered HTTP 500: " + fb);

                searchPage().openDirectly(resolveBaseUrl());
                searchPage().enterCptCode(code);
                searchPage().clickSearchAndWait();
                long matchingRows = searchPage().getResultRows().stream()
                        .filter(r -> r.get("code").equalsIgnoreCase(code))
                        .count();
                Assert.assertEquals(matchingRows, 1L,
                        "Rapid double-click created duplicate rows for Master CPT [" + code + "]. Count=" + matchingRows);
            } finally {
                restoreMasterCptRecord(code, origValuation, origDescription, origEffFrom, origEffTo);
            }
        }
    }

    // ==================== 7. Browser Navigation & Responsive Layout ====================

    @Then("Master CPT Search and Modify pages should remain stable on browser Refresh and Back Forward navigation")
    public void browserRefreshAndBackForwardStability() {
        searchPage().enterCptCode("000 EB");
        searchPage().clickSearchAndWait();
        searchPage().clickCptCodeLinkByCode("000 EB");
        modifyPage().waitForPageLoaded();

        // Browser Refresh (F5)
        driver.navigate().refresh();
        modifyPage().waitForPageLoaded();
        Assert.assertEquals(modifyPage().getCptIdentifierValue(), "000 EB",
                "Modify page lost CPT record after Browser Refresh.");

        // Browser Back -> Search
        driver.navigate().back();
        searchPage().waitForPageLoaded();
        Assert.assertTrue(searchPage().isSearchPageDisplayed(),
                "Browser Back did not restore Search Master CPT Code cleanly.");

        // Browser Forward -> Modify
        driver.navigate().forward();
        modifyPage().waitForPageLoaded();
        Assert.assertEquals(modifyPage().getCptIdentifierValue(), "000 EB",
                "Browser Forward did not restore Modify Master CPT Code cleanly.");
    }

    @Then("Master CPT Search and Modify pages should render cleanly across 1920x1080, 1366x768, and 1024x768 viewports")
    public void responsiveLayoutVerification() {
        int[][] viewports = {{1920, 1080}, {1366, 768}, {1024, 768}};
        try {
            for (int[] vp : viewports) {
                driver.manage().window().setSize(new Dimension(vp[0], vp[1]));
                searchPage().openDirectly(resolveBaseUrl());
                searchPage().clickSearchAndWait();
                Assert.assertTrue(searchPage().isSearchPageDisplayed() && searchPage().isResultsTableVisible(),
                        "Search Master CPT page broke at viewport " + vp[0] + "x" + vp[1]);
                Assert.assertFalse(searchPage().hasHorizontalOverflow(),
                        "Horizontal overflow detected on Search Master CPT at " + vp[0] + "x" + vp[1]);

                searchPage().clickCptCodeLinkByCode("000 EB");
                modifyPage().waitForPageLoaded();
                Assert.assertTrue(modifyPage().isModifyPageDisplayed() && modifyPage().areAllSectionAndActionElementsVisible(),
                        "Modify Master CPT page broke at viewport " + vp[0] + "x" + vp[1]);
                Assert.assertFalse(modifyPage().hasHorizontalOverflow(),
                        "Horizontal overflow detected on Modify Master CPT at " + vp[0] + "x" + vp[1]);
            }
        } finally {
            if ("true".equalsIgnoreCase(System.getProperty("headless", "false"))) {
                getDriver().manage().window().setSize(new org.openqa.selenium.Dimension(1920, 1080));
            } else {
                maximizeWindow();
            }
        }
    }
}
