package tests;

import base.BaseTest;
import base.TestGroups;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.AdminPage;
import pages.DashboardPage;
import pages.PIMPage;
import utils.ExtentReportManager;

/**
 * Tests for the Dashboard page and main menu
 */
public class DashboardTests extends BaseTest {

    @Test(groups = {TestGroups.SMOKE, TestGroups.REGRESSION}, priority = 1,
          description = "Verify dashboard is displayed after login")
    public void testDashboardDisplay() {
        ExtentReportManager.createTest("Dashboard Display Test", "Dashboard is shown after login");

        DashboardPage dashboardPage = loginAsAdmin();

        Assert.assertTrue(dashboardPage.isDashboardDisplayed(), "Dashboard should be displayed");
        Assert.assertEquals(dashboardPage.getDashboardTitle(), "Dashboard", "Dashboard title should match");
    }

    @Test(groups = {TestGroups.REGRESSION}, priority = 2,
          description = "Verify all main menu items are present")
    public void testMainMenuItems() {
        ExtentReportManager.createTest("Main Menu Items Test", "All main menu items are present");

        DashboardPage dashboardPage = loginAsAdmin();

        Assert.assertTrue(dashboardPage.areMainMenusDisplayed(), "All main menu items should be present");
    }

    @Test(groups = {TestGroups.REGRESSION}, priority = 3,
          description = "Verify navigation to Admin module")
    public void testNavigateToAdmin() {
        ExtentReportManager.createTest("Navigate to Admin Test", "Admin menu opens the Admin module");

        AdminPage adminPage = loginAsAdmin().navigateToAdmin();

        Assert.assertTrue(adminPage.isAdminPageDisplayed(), "Admin page should be displayed");
        Assert.assertEquals(adminPage.getAdminTitle(), "Admin", "Admin title should match");
    }

    @Test(groups = {TestGroups.REGRESSION}, priority = 4,
          description = "Verify navigation to PIM module")
    public void testNavigateToPIM() {
        ExtentReportManager.createTest("Navigate to PIM Test", "PIM menu opens the PIM module");

        PIMPage pimPage = loginAsAdmin().navigateToPIM();

        Assert.assertTrue(pimPage.isPIMPageDisplayed(), "PIM page should be displayed");
        Assert.assertEquals(pimPage.getPIMTitle(), "PIM", "PIM title should match");
    }

    @Test(groups = {TestGroups.REGRESSION}, priority = 5,
          description = "Verify user dropdown displays username")
    public void testUserDropdown() {
        ExtentReportManager.createTest("User Dropdown Test", "User dropdown shows the logged-in user name");

        String username = loginAsAdmin().getLoggedInUsername();

        Assert.assertNotNull(username, "Username should be displayed");
        Assert.assertFalse(username.isEmpty(), "Username should not be empty");
    }
}
