package tests;

import base.BaseTest;
import base.TestGroups;
import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.AdminPage;
import pages.DashboardPage;
import pages.PIMPage;

/**
 * Tests for the Dashboard page and main menu
 */
@Feature("Dashboard")
public class DashboardTests extends BaseTest {

    @Severity(SeverityLevel.CRITICAL)
    @Description("Dashboard is shown after login")
    @Test(groups = {TestGroups.SMOKE, TestGroups.REGRESSION}, priority = 1,
          description = "Verify dashboard is displayed after login")
    public void testDashboardDisplay() {
        DashboardPage dashboardPage = loginAsAdmin();

        Assert.assertTrue(dashboardPage.isDashboardDisplayed(), "Dashboard should be displayed");
        Assert.assertEquals(dashboardPage.getDashboardTitle(), "Dashboard", "Dashboard title should match");
    }

    @Severity(SeverityLevel.NORMAL)
    @Description("All main menu items are present")
    @Test(groups = {TestGroups.REGRESSION}, priority = 2,
          description = "Verify all main menu items are present")
    public void testMainMenuItems() {
        DashboardPage dashboardPage = loginAsAdmin();

        Assert.assertTrue(dashboardPage.areMainMenusDisplayed(), "All main menu items should be present");
    }

    @Severity(SeverityLevel.NORMAL)
    @Description("Admin menu opens the Admin module")
    @Test(groups = {TestGroups.REGRESSION}, priority = 3,
          description = "Verify navigation to Admin module")
    public void testNavigateToAdmin() {
        AdminPage adminPage = loginAsAdmin().navigateToAdmin();

        Assert.assertTrue(adminPage.isAdminPageDisplayed(), "Admin page should be displayed");
        Assert.assertEquals(adminPage.getAdminTitle(), "Admin", "Admin title should match");
    }

    @Severity(SeverityLevel.NORMAL)
    @Description("PIM menu opens the PIM module")
    @Test(groups = {TestGroups.REGRESSION}, priority = 4,
          description = "Verify navigation to PIM module")
    public void testNavigateToPIM() {
        PIMPage pimPage = loginAsAdmin().navigateToPIM();

        Assert.assertTrue(pimPage.isPIMPageDisplayed(), "PIM page should be displayed");
        Assert.assertEquals(pimPage.getPIMTitle(), "PIM", "PIM title should match");
    }

    @Severity(SeverityLevel.NORMAL)
    @Description("User dropdown shows the logged-in user name")
    @Test(groups = {TestGroups.REGRESSION}, priority = 5,
          description = "Verify user dropdown displays username")
    public void testUserDropdown() {
        String username = loginAsAdmin().getLoggedInUsername();

        Assert.assertNotNull(username, "Username should be displayed");
        Assert.assertFalse(username.isEmpty(), "Username should not be empty");
    }
}
