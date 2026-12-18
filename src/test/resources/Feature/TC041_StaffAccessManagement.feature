@StaffAccessManagement @Owner_Mahendran
Feature: Staff Access Management and End-to-End Role Permission Enforcement
  As an Office Manager / Practice Admin
  I want to create and manage custom Staff Roles and Access Levels
  So that Office Staff users only access their assigned States, Locations, Dashboards, Reports, and Modules

  # =========================================================================
  # 1. SMOKE & CORE ROLE CRUD (Create, Search, Edit, Delete)
  # =========================================================================

  @Smoke @Sanity @SAM001
  Scenario Outline: Verify Staff Access Management page load and role search functionality
    Given the Admin user is logged into EgyptHealthBook
    When the Admin navigates to "Practice Details" -> "Staff Access Management"
    Then the "User Role & Access Management" page should load with the role table and "+ Create New Role" button
    When the Admin searches for "<searchInput>" in the role search bar
    Then the role table should display "<expectedResult>"

    Examples:
      | searchInput | expectedResult                      |
      | 184         | matching record with Role ID #184   |
      | User 11     | matching record with Role Type      |
      | Sup admin   | matching record with Role Name      |
      | ZZZ999      | empty state with 0 matching entries |

  @Smoke @Regression @SAM002
  Scenario: Verify complete lifecycle of an unassigned Staff Role (Create, Edit, and Delete)
    Given the Admin user is on the "Staff Access Management" page
    When the Admin clicks "+ Create New Role"
    And the Admin enters a unique Role Type and a unique Role Name
    And the Admin clicks "Create"
    Then the success toast "Role created successfully" should be displayed
    And the newly created role should appear in the table with status "Active"
    When the Admin clicks "Edit" for the newly created role
    And the Admin updates the Role Type and Role Name with valid unique values and clicks "Update"
    Then the updated Role Type and Role Name should be displayed in the role table
    When the Admin clicks "Delete" for the updated role and confirms deletion
    Then the role should be removed from the role table with a confirmation message

  # =========================================================================
  # 2. ROLE CREATION & DELETION VALIDATIONS
  # =========================================================================

  @Regression @SAM003
  Scenario Outline: Verify mandatory and whitespace-only validation on Create New Staff Role modal
    Given the Admin user is on the "Staff Access Management" page
    When the Admin clicks "+ Create New Role"
    And the Admin enters "<roleType>" in Role Type and "<roleName>" in Role Name
    And the Admin clicks "Create"
    Then role creation should be blocked with required field validation messages

    Examples:
      | roleType | roleName    |
      |          |             |
      | ROLE_01  |             |
      |          | Test Role 1 |
      | SPACES   | SPACES      |

  @Regression @SAM004
  Scenario Outline: Verify duplicate Role Type and Role Name validation including case and spaces
    Given the Admin user is on the "Staff Access Management" page
    And an active role exists with Role Type "ADML2" and Role Name "Admin Level 2"
    When the Admin clicks "+ Create New Role"
    And the Admin enters "<roleType>" in Role Type and "<roleName>" in Role Name
    And the Admin clicks "Create"
    Then role creation should be rejected with a duplicate validation error message

    Examples:
      | roleType | roleName      |
      | ADML2    | Unique Role A |
      | UNQ01    | Admin Level 2 |
      | adml2    | Unique Role B |
      |  ADML2   | Unique Role C |
      | UNQ02    | admin level 2 |

  @Regression @SAM005
  Scenario Outline: Verify rejection or sanitization of special characters, XSS, and SQL injection inputs
    Given the Admin user is on the "Staff Access Management" page
    When the Admin clicks "+ Create New Role"
    And the Admin enters "<roleType>" in Role Type and "<roleName>" in Role Name
    And the Admin clicks "Create"
    Then unsafe or special-character-only inputs should be rejected with a validation error without executing scripts

    Examples:
      | roleType                  | roleName  |
      | @@@@@@                    | ####      |
      | <script>alert(1)</script> | XSS Role  |
      | ' OR '1'='1               | SQLi Role |

  @Regression @SAM006
  Scenario: Verify that a Staff Role assigned to an active Office Staff user cannot be deleted
    Given a custom Staff Role is created and assigned to an active Office Staff user
    When the Admin navigates to "Practice Details" -> "Staff Access Management"
    And the Admin clicks "Delete" for the assigned Staff Role and confirms
    Then the system should prevent deletion and display a dependency warning indicating the role is in use
    And the Staff Role should remain Active in the role table

  # =========================================================================
  # 3. ACCESS LEVEL CONFIGURATION & PERSISTENCE
  # =========================================================================

  @Smoke @Regression @SAM007
  Scenario: Verify configuring and persisting Access Levels for States, Locations, Dashboards, and Reports
    Given the Admin user is on the "Staff Access Management" page
    And a custom Staff Role exists for permission configuration
    When the Admin clicks "Access Level" for the custom Staff Role
    Then the "Managing Access for:" page should open with States, Locations, Dashboards, and Reports sections
    When the Admin selects State "Cairo"
    And the Admin selects Locations "New Poly Clinic" and "Amrith"
    And the Admin checks "All" under "Select Dashboards"
    And the Admin checks "All" under Report category "Code"
    Then the count badges should display "2" for Locations, "3" for Dashboards, and "11" for Code reports
    When the Admin clicks "Save"
    Then the success toast "Access levels saved successfully" should be displayed
    When the Admin reopens "Access Level" for the same custom Staff Role
    Then all previously saved States, Locations, Dashboards, and Code reports should remain selected

  # =========================================================================
  # 4. OFFICE STAFF INTEGRATION & E2E PERMISSION ENFORCEMENT
  # =========================================================================

  @E2E @Regression @SAM008
  Scenario: Verify Staff Role sync with Office Staff User Type dropdown on Create, Edit, and Delete
    Given the Admin creates a new active Staff Role with Access Levels saved
    When the Admin navigates to "Practice Details" -> "Office Staff" -> "Add New Office Staff"
    And the Admin opens the "User Type" dropdown
    Then the newly created Staff Role should be listed in the "User Type" dropdown
    When the Admin edits the Staff Role Name in "Staff Access Management" and saves
    Then the updated Staff Role Name should appear in the Office Staff "User Type" dropdown
    When the Admin deletes the unassigned Staff Role in "Staff Access Management"
    Then the deleted Staff Role should no longer appear in the Office Staff "User Type" dropdown

  @E2E @Regression @SAM009
  Scenario: E2E - Verify only assigned Dashboards are visible after logging in as mapped Office Staff
    Given a custom Staff Role is configured with Dashboards "Practice Analysis" and "Clinical Analysis" only
    And an active Office Staff user is created with that custom Staff Role selected in "User Type"
    When the Admin logs out and logs in via "Staff / Provider" tab using the new Office Staff credentials
    Then the Staff user should log in successfully with their username displayed in the header
    When the Staff user navigates to "Dashboard"
    Then "Practice Analysis" and "Clinical Analysis" dashboards should be visible and accessible
    And the unassigned "Billing Analysis" dashboard should not be visible

  @E2E @Regression @SAM010
  Scenario: E2E - Verify partial and category-level Report permissions in Staff Reports Menu
    Given a custom Staff Role is configured with only "CPT Codes" and "ICD Codes" under Report category "Code"
    And no reports are selected under "Account Receivable", "Practice Analysis", or "Transaction"
    And an active Office Staff user is mapped to that custom Staff Role
    When the Staff user logs in and clicks "Reports" in the top navigation menu
    Then the "Reports Menu" should display only the "Code" section with "CPT Codes" and "ICD Codes"
    And the unchecked "Code" reports such as "UB-04" and "HCFA-1500" should not be visible
    And "Account Receivable", "Practice Analysis", and "Transaction" sections should not be displayed
    When the Staff user clicks "CPT Codes"
    Then the "CPT Codes" report should open without permission errors

  @E2E @Regression @SAM011
  Scenario: E2E - Verify assigned States, Locations, and permitted Modules for logged-in Office Staff
    Given a custom Staff Role is configured with State "Cairo" and Locations "New Poly Clinic" and "Amrith"
    And an active Office Staff user is mapped to that custom Staff Role
    When the Staff user logs in and checks Location and State dropdowns across permitted modules
    Then only assigned State "Cairo" and Locations "New Poly Clinic" and "Amrith" should be available
    And unassigned Locations and States should not be selectable
    And permitted navigation modules should open without errors while restricted modules stay hidden

  # =========================================================================
  # 5. E2E PERMISSION UPDATE & ROLE REASSIGNMENT REGRESSION
  # =========================================================================

  @E2E @Regression @SAM012
  Scenario: E2E Regression - Verify granting and revoking permissions updates Staff access on re-login
    Given an active Office Staff user is mapped to a custom Staff Role with "Code" reports only
    When the Admin grants "Account Receivable" reports to that role and saves
    And the Staff user logs in again and opens "Reports Menu"
    Then both "Code" and "Account Receivable" reports should be visible and accessible
    When the Admin revokes "Code" reports from that role and saves
    And the Staff user logs out, logs back in, and opens "Reports Menu"
    Then "Code" reports should no longer appear while "Account Receivable" reports remain visible

  @E2E @Regression @SAM013
  Scenario: E2E Regression - Verify changing an Office Staff user from Role A to Role B updates permissions
    Given Role A has only "Code" reports assigned and Role B has only "Practice Analysis" reports assigned
    And an active Office Staff user is initially assigned to Role A
    When the Admin edits the Office Staff user, changes "User Type" to Role B, and saves
    And the Staff user logs in and opens "Reports Menu"
    Then only "Practice Analysis" reports from Role B should be displayed
    And "Code" reports from Role A should no longer be visible

  # =========================================================================
  # 6. AUTHENTICATION, URL BYPASS & SESSION SECURITY
  # =========================================================================

  @Regression @SAM014
  Scenario Outline: Verify login blocking for invalid credentials, inactive staff, and wrong portal tab
    Given the user is on the EgyptHealthBook Login page
    When the user selects the "<portalTab>" tab
    And the user enters username "<usernameType>" and password "<passwordType>" and clicks "Authorized Login"
    Then login should be rejected with an appropriate authentication error message

    Examples:
      | portalTab        | usernameType       | passwordType |
      | Staff / Provider | validActiveStaff   | invalidPass  |
      | Staff / Provider | validInactiveStaff | validPass    |
      | Patient Portal   | validActiveStaff   | validPass    |

  @Regression @SAM015
  Scenario: Verify direct URL bypass prevention for unauthorized admin pages and unassigned reports
    Given a Staff user is logged in with access only to "CPT Codes" under Report category "Code"
    And the Staff user does not have access to "Staff Access Management" or the "UB-04" report
    When the Staff user manually navigates to "/staff/access-roles/search"
    Then the system should block access with an Unauthorized error or safe redirect
    When the Staff user manually navigates to the direct URL of the unassigned "UB-04" report
    Then the system should block access and prevent viewing report data

  @Regression @SAM016
  Scenario: Verify active-session revocation and post-logout browser Back button protection
    Given an active Office Staff user is logged into Browser Session A and viewing "Reports Menu"
    When the Admin deactivates that Office Staff user in Browser Session B
    And the Staff user refreshes "Reports Menu" in Browser Session A
    Then the deactivated Staff user session should be blocked and redirected to the Login page
    When an active Office Staff user logs in, views "Reports Menu", clicks "Logout", and clicks the browser Back button
    Then the application should remain on the Login page and must not display cached report screens

  # =========================================================================
  # 7. MASTER END-TO-END FLOW
  # =========================================================================

  @Smoke @E2E @Regression @SAM017
  Scenario: Complete End-to-End Flow - Role Creation, Access Level Setup, Office Staff Mapping, Login Verification, and Permission Update
    Given the Admin user is logged into EgyptHealthBook
    When the Admin navigates to "Practice Details" -> "Staff Access Management"
    And the Admin creates a new Staff Role with unique Role Type and Role Name
    Then the success toast "Role created successfully" should be displayed
    And the newly created Staff Role should appear in the table with status "Active"
    When the Admin clicks "Access Level" for the newly created Staff Role
    And the Admin selects State "Cairo" and Locations "New Poly Clinic" and "Amrith"
    And the Admin selects Dashboards "Practice Analysis" and "Clinical Analysis" only
    And the Admin selects Report category "Code" (all 11 reports) and leaves other categories unchecked
    And the Admin clicks "Save"
    Then the success toast "Access levels saved successfully" should be displayed
    When the Admin navigates to "Practice Details" -> "Office Staff" -> "Add New Office Staff"
    And the Admin fills all mandatory Office Staff details
    And the Admin selects the newly created Staff Role in the "User Type" dropdown
    And the Admin sets Status as "Active", enters a unique User Name and valid Password, and saves
    Then the Office Staff account should be created successfully
    When the Admin logs out of the application
    And the user logs in via the "Staff / Provider" tab using the newly created Office Staff credentials
    Then the Staff user should log in successfully with their username displayed in the header
    When the Staff user navigates to "Dashboard"
    Then "Practice Analysis" and "Clinical Analysis" dashboards should be visible
    And "Billing Analysis" dashboard should not be visible
    When the Staff user clicks "Reports" in the top navigation menu
    Then the "Reports Menu" should display only the "Code" section with all 11 assigned reports
    And "Account Receivable", "Practice Analysis", and "Transaction" sections should not be displayed
    When the Staff user clicks "CPT Codes" under "Code"
    Then the "CPT Codes" report should open without permission errors
    And only assigned State "Cairo" and Locations "New Poly Clinic" and "Amrith" should be selectable in permitted modules
    When the Staff user logs out and the Admin logs back in
    And the Admin opens "Access Level" for the custom Staff Role, grants "Account Receivable" reports, revokes "Code" reports, and saves
    And the Admin logs out and the Staff user logs back in
    And the Staff user opens "Reports Menu"
    Then "Account Receivable" reports should be visible and "Code" reports should no longer be displayed
