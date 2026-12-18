@RespondCase
Feature: Respond Case - Search Pending Cases, Details, Clarifications, Closure & Resolved Report

  As an authorized Office Manager
  I want to search pending cases under Case Mgt > Respond Case, inspect details, submit clarifications, close eligible cases, and verify resolved records
  So that pending cases are tracked accurately and safely

  # Traceability: 74 independently reportable 1:1 scenarios (RC-TC-001 to RC-TC-074).
  #   - 57 non-guarded scenarios executed sequentially in visible Chrome by default.
  #   - 17 @Guarded scenarios (044, 056-062, 064, 066-072, 074) excluded by default and
  #     runtime-guarded behind -Drc.allowWrites=true and -Drc.caseId=<approved-synthetic-id>.
  # Manual-Only (1 non-automated case):
  #   - RC-TC-075 (Cross-check open case details in legacy vs migrated) requires read-only
  #     dual-site legacy access and cannot be automated inside the single-app migrated UI.

  Background:
    Given User is logged in and opens Case Mgt Respond Case

  # ==========================================================================
  # NAVIGATION & SEARCH FORM (RC-TC-001 to RC-TC-005)
  # ==========================================================================

  @RC_TC_001 @Positive @High
  Scenario: RC-TC-001 - Open Respond Case from Case Mgt
    Then Respond Cases search page should display Start Date, End Date, Select By, Submit and Cancel

  @RC_TC_002 @Positive @High
  Scenario: RC-TC-002 - Verify Start Date and End Date default to current QA date
    Then Respond Case Start Date and End Date should display today's date

  @RC_TC_003 @Positive @Medium
  Scenario: RC-TC-003 - Verify Select By defaults to Modify Date with Create Date available
    Then Respond Case Select By should default to Modify Date with Create Date available

  @RC_TC_004 @Positive @High
  Scenario: RC-TC-004 - Switch Select By radio option to Create Date
    When User selects Create Date on Respond Case search
    Then Respond Case Create Date should be selected and Modify Date deselected

  @RC_TC_005 @Positive @Medium
  Scenario: RC-TC-005 - Cancel Respond Case search form without submitting
    When User changes Respond Case search dates and clicks Cancel
    Then Respond Case search should cancel without modifying any case

  # ==========================================================================
  # DATE SEARCH & BOUNDARIES (RC-TC-006 to RC-TC-020)
  # ==========================================================================

  @RC_TC_006 @Positive @High
  Scenario: RC-TC-006 - Search today's cases by Modify Date
    When User searches Respond Case for today using "Modify Date"
    Then Search Pending Result should open with Matching Cases and Full List visible

  @RC_TC_007 @Positive @High
  Scenario: RC-TC-007 - Search today's cases by Create Date using dynamic open fixture
    When User retrieves a dynamic open case created today and searches today by Create Date
    Then Matching Cases should contain the captured dynamic Case ID

  @RC_TC_008 @Positive @High
  Scenario: RC-TC-008 - Search across a multi-day range using Create Date
    When User retrieves a dynamic open case and searches a 30-day Create Date range around it
    Then Matching Cases should contain the captured dynamic Case ID

  @RC_TC_009 @Boundary @High
  Scenario: RC-TC-009 - Include open case on exact Start Date boundary
    When User retrieves a dynamic open case and searches with its created date as Start Date
    Then Matching Cases should contain the captured dynamic Case ID

  @RC_TC_010 @Boundary @High
  Scenario: RC-TC-010 - Include open case on exact End Date boundary
    When User retrieves a dynamic open case and searches with its created date as End Date
    Then Matching Cases should contain the captured dynamic Case ID

  @RC_TC_011 @Boundary @High
  Scenario: RC-TC-011 - Exclude open case created one day before Start Date
    When User retrieves a dynamic open case and searches starting one day after its created date
    Then Matching Cases should exclude the captured dynamic Case ID

  @RC_TC_012 @Boundary @High
  Scenario: RC-TC-012 - Exclude open case created one day after End Date
    When User retrieves a dynamic open case and searches ending one day before its created date
    Then Matching Cases should exclude the captured dynamic Case ID

  @RC_TC_013 @Negative @High
  Scenario: RC-TC-013 - Start Date later than End Date is validated cleanly
    When User submits Respond Case search with Start Date "12/31/2026" and End Date "01/01/2020"
    Then Respond Case should reject or cleanly validate the invalid date order

  @RC_TC_014 @Negative @High
  Scenario: RC-TC-014 - Missing Start Date is validated cleanly
    When User submits Respond Case search with Start Date "" and End Date "today"
    Then Respond Case should reject or cleanly validate the missing required date

  @RC_TC_015 @Negative @High
  Scenario: RC-TC-015 - Missing End Date is validated cleanly
    When User submits Respond Case search with Start Date "today" and End Date ""
    Then Respond Case should reject or cleanly validate the missing required date

  @RC_TC_016 @Negative @High
  Scenario: RC-TC-016 - Both Start Date and End Date missing are validated cleanly
    When User submits Respond Case search with Start Date "" and End Date ""
    Then Respond Case should reject or cleanly validate the missing required date

  @RC_TC_017 @Negative @Medium
  Scenario: RC-TC-017 - Invalid calendar date 02/30/2026 cannot be submitted as valid
    When User submits Respond Case search with Start Date "02/30/2026" and End Date "today"
    Then Respond Case should reject or normalize the invalid calendar date

  @RC_TC_018 @Edge @High
  Scenario: RC-TC-018 - No matching cases for selected range shows empty state while Full List remains
    When User searches Respond Case for empty historical range "01/01/2024" to "01/02/2024"
    Then Matching Cases should show empty state while Full List remains visible

  @RC_TC_019 @Positive @High
  Scenario: RC-TC-019 - Compare Create Date and Modify Date for a case created earlier and modified today
    When User locates a dynamic case created before today and modified today
    Then searching today by Modify Date should include it while Create Date should exclude it

  @RC_TC_020 @Positive @High
  Scenario: RC-TC-020 - Modify Search from results updates range and reloads results
    When User searches Respond Case for today using "Modify Date"
    And User clicks Modify Search and searches the past 30 days using "Modify Date"
    Then Search Pending Result should open with Matching Cases and Full List visible

  # ==========================================================================
  # RESULTS, SEARCH, SORTING & PAGINATION (RC-TC-021 to RC-TC-036)
  # ==========================================================================

  @RC_TC_021 @Positive @High
  Scenario: RC-TC-021 - Verify Matching Cases and Full List headings and columns
    When User searches Respond Case for the past 30 days using "Modify Date"
    Then both Respond Case result tables should display the expected 8 columns

  @RC_TC_022 @Positive @High
  Scenario: RC-TC-022 - Active Filter reflects submitted date basis and date range
    When User searches Respond Case for today using "Modify Date"
    Then Respond Case Active Filter should reflect "Modify Date" and today's date

  @RC_TC_023 @Positive @Medium
  Scenario: RC-TC-023 - Matching Cases count agrees with visible single-page rows
    When User searches Respond Case for the past 30 days using "Modify Date"
    Then Matching Cases displayed count should agree with visible rows when on a single page

  @RC_TC_024 @Positive @High
  Scenario: RC-TC-024 - Full List contains pending cases outside matching range
    When User searches Respond Case for empty historical range "01/01/2024" to "01/02/2024"
    Then Full List should contain pending cases even when Matching Cases is empty

  @RC_TC_025 @Integration @High
  Scenario: RC-TC-025 - Newly created synthetic case appears in Respond Case
    When User searches Respond Case for the newly created synthetic Case ID from Create Case
    Then the approved synthetic Case ID should appear in Matching Cases and Full List

  @RC_TC_026 @Positive @High
  Scenario: RC-TC-026 - Search Matching Cases by exact Case ID
    When User searches Respond Case for the past 30 days using "Modify Date"
    And User filters Matching Cases by its first retrieved Case ID
    Then Matching Cases should narrow strictly to that Case ID

  @RC_TC_027 @Positive @High
  Scenario: RC-TC-027 - Search Full List by exact Case ID
    When User searches Respond Case for today using "Modify Date"
    And User filters Full List by its first retrieved Case ID
    Then Full List should narrow strictly to that Case ID

  @RC_TC_028 @Positive @Medium
  Scenario: RC-TC-028 - Search Matching Cases by patient name from first matching row
    When User searches Respond Case for the past 30 days using "Modify Date"
    And User filters Matching Cases by the patient name of its first retrieved row
    Then Matching Cases should still include the first retrieved Case ID

  @RC_TC_029 @Negative @High
  Scenario: RC-TC-029 - Search Full List by unknown synthetic Case ID returns empty state
    When User searches Respond Case for today using "Modify Date"
    And User filters Full List by an unknown synthetic Case ID
    Then Full List should return no matching records cleanly

  @RC_TC_030 @Positive @Medium
  Scenario: RC-TC-030 - Clear result search restores eligible records without affecting other table
    When User searches Respond Case for the past 30 days using "Modify Date"
    And User filters and clears Full List search text
    Then Full List row count should be restored without altering Matching Cases

  @RC_TC_031 @Positive @Medium
  Scenario: RC-TC-031 - Sort Full List by Case ID toggles ordering cleanly
    When User searches Respond Case for today using "Modify Date"
    And User toggles Case ID sort on Full List
    Then Full List Case ID sorting should execute cleanly without error

  @RC_TC_032 @Positive @Medium
  Scenario: RC-TC-032 - Sort Full List by Created Date toggles ordering cleanly
    When User searches Respond Case for today using "Modify Date"
    And User toggles C.Date sort on Full List
    Then Full List C.Date sorting should execute cleanly without error

  @RC_TC_033 @Positive @Medium
  Scenario: RC-TC-033 - Navigate Full List to next page loads different rows
    When User searches Respond Case for today using "Modify Date"
    And User navigates Full List to the next page
    Then Full List should display page 2 with updated records

  @RC_TC_034 @Positive @Medium
  Scenario: RC-TC-034 - Navigate Full List back to previous page restores page 1
    When User searches Respond Case for today using "Modify Date"
    And User navigates Full List to the next page and back to the previous page
    Then Full List should return to page 1 with restored records

  @RC_TC_035 @Boundary @Medium
  Scenario: RC-TC-035 - Pagination first and last page boundary controls are enforced
    When User searches Respond Case for today using "Modify Date"
    Then Full List pagination prev button should be disabled on page 1 and next disabled on last page

  @RC_TC_036 @Edge @High
  Scenario: RC-TC-036 - Repeated identical search does not duplicate Case IDs within a table
    When User searches Respond Case for today using "Modify Date"
    And User repeats the same Respond Case search
    Then Full List should contain unique Case IDs with no duplicates

  # ==========================================================================
  # CASE DETAILS & READ-ONLY CHECKS (RC-TC-037 to RC-TC-043)
  # ==========================================================================

  @RC_TC_037 @Positive @High
  Scenario: RC-TC-037 - Open case detail page through Matching Cases Case ID link
    When User searches Respond Case for the past 30 days using "Modify Date"
    And User opens the first case from Matching Cases
    Then Respond to Pending Item detail page should open for that exact Case ID

  @RC_TC_038 @Positive @High
  Scenario: RC-TC-038 - Open case detail page through Full List Case ID link
    When User searches Respond Case for today using "Modify Date"
    And User opens the first case from Full List
    Then Respond to Pending Item detail page should open for that exact Case ID

  @RC_TC_039 @Positive @High
  Scenario: RC-TC-039 - Verify detail header identity and Open status
    When User searches Respond Case for today using "Modify Date"
    And User opens the first case from Full List
    Then Respond to Pending Item detail header should show Open status and matching Case ID

  @RC_TC_040 @Positive @High
  Scenario: RC-TC-040 - Verify existing Location and Pending Type are displayed
    When User searches Respond Case for today using "Modify Date"
    And User opens the first case from Full List
    Then Respond to Pending Item detail should display populated Location and Pending Type

  @RC_TC_041 @Positive @High
  Scenario: RC-TC-041 - View prior query in History field
    When User searches Respond Case for today using "Modify Date"
    And User opens the first case from Full List
    Then Respond to Pending Item History should display prior query text

  @RC_TC_042 @Positive @Medium
  Scenario: RC-TC-042 - Verify No file attached state on case without attachments
    When User searches Respond Case for today using "Modify Date"
    And User opens the first case from Full List
    Then Respond to Pending Item Attached Files should show clean state without broken links

  @RC_TC_043 @Positive @Medium
  Scenario: RC-TC-043 - Click Back from case details returns without saving changes
    When User searches Respond Case for today using "Modify Date"
    And User opens the first case from Full List
    And User clicks Back on Respond to Pending Item detail page
    Then User should return from Respond to Pending Item without error

  # ==========================================================================
  # DRAFT CLARIFICATION & FIELD VALIDATIONS (RC-TC-045 to RC-TC-055, RC-TC-063, RC-TC-065)
  # Note: Never clicks final Submit confirmation or Yes, Close!
  # ==========================================================================

  @RC_TC_045 @Positive @High
  Scenario: RC-TC-045 - Enter valid synthetic clarification draft without submitting
    When User opens the first pending case from Full List
    And User enters a synthetic clarification draft
    Then Respond Case clarification field should retain the entered draft

  @RC_TC_046 @Positive @Medium
  Scenario: RC-TC-046 - Edit clarification draft before submission
    When User opens the first pending case from Full List
    And User enters a synthetic clarification draft and replaces it with a revised draft
    Then Respond Case clarification field should retain the revised draft

  @RC_TC_047 @Boundary @Medium
  Scenario: RC-TC-047 - Enter single character clarification draft without submitting
    When User opens the first pending case from Full List
    And User sets clarification draft to "A"
    Then Respond Case clarification field should handle single character draft safely

  @RC_TC_048 @Negative @High
  Scenario: RC-TC-048 - Click Submit with blank clarification checks validation without saving
    When User opens the first pending case from Full List
    And User sets clarification draft to "" and clicks Submit without confirming
    Then Respond Case should handle blank clarification safely without saving

  @RC_TC_049 @Negative @High
  Scenario: RC-TC-049 - Click Submit with whitespace-only clarification checks validation without saving
    When User opens the first pending case from Full List
    And User sets clarification draft to "   " and clicks Submit without confirming
    Then Respond Case should handle whitespace clarification safely without saving

  @RC_TC_050 @Positive @Medium
  Scenario: RC-TC-050 - Enter numbers and punctuation in clarification draft
    When User opens the first pending case from Full List
    And User sets clarification draft to "Ref #12345: Verified, OK (2026)!"
    Then Respond Case clarification field should retain "Ref #12345: Verified, OK (2026)!"

  @RC_TC_051 @Edge @Medium
  Scenario: RC-TC-051 - Enter multiline clarification draft without submitting
    When User opens the first pending case from Full List
    And User enters a two-line synthetic clarification draft
    Then Respond Case clarification field should retain both lines cleanly

  @RC_TC_052 @Boundary @Medium
  Scenario: RC-TC-052 - Enter long clarification input without submitting
    When User opens the first pending case from Full List
    And User enters a 500-character synthetic clarification draft
    Then Respond Case clarification field should accept or constrain the long draft without crash

  @RC_TC_053 @Positive @Medium
  Scenario: RC-TC-053 - Edit File Ref No draft without saving
    When User opens the first pending case from Full List
    And User enters a synthetic File Ref No draft
    Then Respond Case File Ref No field should retain the entered reference within max length

  @RC_TC_054 @Positive @Medium
  Scenario: RC-TC-054 - Toggle Need to verify by TL checkbox without saving
    When User opens the first pending case from Full List
    When User toggles Need to verify by TL checkbox on and back off
    Then Need to verify by TL checkbox should return to its original state

  @RC_TC_055 @Positive @High
  Scenario: RC-TC-055 - Clicking Submit with valid clarification opens confirmation dialog
    When User opens the first pending case from Full List
    And User enters a synthetic clarification draft and clicks Submit without confirming
    Then Respond Case confirmation dialog should open and be dismissed cleanly

  @RC_TC_063 @Positive @Medium
  Scenario: RC-TC-063 - Open Attach control and dismiss without selecting a file
    When User opens the first pending case from Full List
    And User clicks Attach and dismisses any modal without uploading
    Then Respond Case detail page should remain stable with attachments unchanged

  @RC_TC_065 @Positive @High
  Scenario: RC-TC-065 - Clicking Close opens closure confirmation dialog with matching Case ID
    When User searches Respond Case for today using "Modify Date"
    And User clicks Close on the first Full List row
    Then closure confirmation dialog should show the exact Case ID with Cancel and Yes, Close buttons

  # ==========================================================================
  # RESOLVED REPORT READ-ONLY SEARCH (RC-TC-073)
  # ==========================================================================

  @RC_TC_073 @Integration @High
  Scenario: RC-TC-073 - Search Resolved Report by approved closed Case ID
    When User searches Resolved Report by approved closed synthetic Case ID
    Then Resolved Report should display the approved closed Case ID

  # ==========================================================================
  # GUARDED WRITE / LIFECYCLE SCENARIOS (17 cases — EXCLUDED BY DEFAULT)
  # Require -Drc.allowWrites=true and -Drc.caseId=<approved-synthetic-id>
  # ==========================================================================

  @RC_TC_044 @Guarded @Negative @High
  Scenario: RC-TC-044 - Guarded cancel draft clarification does not save to History
    When User executes guarded Respond Case flow "cancel-draft"
    Then guarded Respond Case flow "cancel-draft" should complete safely

  @RC_TC_056 @Guarded @Negative @High
  Scenario: RC-TC-056 - Guarded cancel response confirmation does not save response
    When User executes guarded Respond Case flow "cancel-confirm"
    Then guarded Respond Case flow "cancel-confirm" should complete safely

  @RC_TC_057 @Guarded @Positive @High
  Scenario: RC-TC-057 - Guarded confirm Submit saves response to dedicated case
    When User executes guarded Respond Case flow "submit-response"
    Then guarded Respond Case flow "submit-response" should complete safely

  @RC_TC_058 @Guarded @Integration @High
  Scenario: RC-TC-058 - Guarded saved answer appears in Matching Cases
    When User executes guarded Respond Case flow "verify-matching-answer"
    Then guarded Respond Case flow "verify-matching-answer" should complete safely

  @RC_TC_059 @Guarded @Integration @High
  Scenario: RC-TC-059 - Guarded saved answer appears in Full List
    When User executes guarded Respond Case flow "verify-fulllist-answer"
    Then guarded Respond Case flow "verify-fulllist-answer" should complete safely

  @RC_TC_060 @Guarded @Integration @High
  Scenario: RC-TC-060 - Guarded response does not auto-close case
    When User executes guarded Respond Case flow "verify-remains-pending"
    Then guarded Respond Case flow "verify-remains-pending" should complete safely

  @RC_TC_061 @Guarded @Integration @High
  Scenario: RC-TC-061 - Guarded response persists in History on reopening
    When User executes guarded Respond Case flow "verify-history-persist"
    Then guarded Respond Case flow "verify-history-persist" should complete safely

  @RC_TC_062 @Guarded @Edge @High
  Scenario: RC-TC-062 - Guarded prevent duplicate response on repeated confirmation
    When User executes guarded Respond Case flow "duplicate-confirm-guard"
    Then guarded Respond Case flow "duplicate-confirm-guard" should complete safely

  @RC_TC_064 @Guarded @Positive @Medium
  Scenario: RC-TC-064 - Guarded attach permitted synthetic file to dedicated case
    When User executes guarded Respond Case flow "attach-synthetic-file"
    Then guarded Respond Case flow "attach-synthetic-file" should complete safely

  @RC_TC_066 @Guarded @Negative @High
  Scenario: RC-TC-066 - Guarded cancel closure keeps case open
    When User executes guarded Respond Case flow "cancel-close"
    Then guarded Respond Case flow "cancel-close" should complete safely

  @RC_TC_067 @Guarded @Positive @High
  Scenario: RC-TC-067 - Guarded confirm closure of responded case
    When User executes guarded Respond Case flow "confirm-close"
    Then guarded Respond Case flow "confirm-close" should complete safely

  @RC_TC_068 @Guarded @Integration @High
  Scenario: RC-TC-068 - Guarded closed case removed from both pending lists
    When User executes guarded Respond Case flow "verify-removed-pending"
    Then guarded Respond Case flow "verify-removed-pending" should complete safely

  @RC_TC_069 @Guarded @Negative @High
  Scenario: RC-TC-069 - Guarded non-creator cannot close case
    When User executes guarded Respond Case flow "non-creator-close"
    Then guarded Respond Case flow "non-creator-close" should complete safely

  @RC_TC_070 @Guarded @Integration @High
  Scenario: RC-TC-070 - Guarded closed case appears in Resolved Report
    When User executes guarded Respond Case flow "verify-resolved-present"
    Then guarded Respond Case flow "verify-resolved-present" should complete safely

  @RC_TC_071 @Guarded @Integration @High
  Scenario: RC-TC-071 - Guarded resolved record retains original query and answer
    When User executes guarded Respond Case flow "verify-resolved-qa"
    Then guarded Respond Case flow "verify-resolved-qa" should complete safely

  @RC_TC_072 @Guarded @Integration @High
  Scenario: RC-TC-072 - Guarded resolved case identity and dates remain consistent
    When User executes guarded Respond Case flow "verify-resolved-identity"
    Then guarded Respond Case flow "verify-resolved-identity" should complete safely

  @RC_TC_074 @Guarded @Integration @High
  Scenario: RC-TC-074 - Guarded end-to-end Create -> Respond -> Close -> Resolved lifecycle
    When User executes guarded Respond Case flow "e2e-lifecycle"
    Then guarded Respond Case flow "e2e-lifecycle" should complete safely
