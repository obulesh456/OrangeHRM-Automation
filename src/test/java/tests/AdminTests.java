package tests;

import base.BaseTest;
import base.TestGroups;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.AdminPage;
import utils.ExtentReportManager;

/**
 * Tests for Admin > User Management
 */
public class AdminTests extends BaseTest {

    @Test(groups = {TestGroups.SMOKE, TestGroups.REGRESSION}, priority = 1,
          description = "Verify Admin page is accessible")
    public void testAdminPageAccess() {
        ExtentReportManager.createTest("Admin Page Access Test", "Admin can open the Admin page");

        AdminPage adminPage = loginAsAdmin().navigateToAdmin();

        Assert.assertTrue(adminPage.isAdminPageDisplayed(), "Admin page should be displayed");
        Assert.assertEquals(adminPage.getAdminTitle(), "Admin", "Admin title should match");
    }

    @Test(groups = {TestGroups.REGRESSION}, priority = 2,
          description = "Verify adding a new system user")
    public void testAddSystemUser() {
        ExtentReportManager.createTest("Add System User Test", "Admin can add a new ESS system user");

        AdminPage adminPage = loginAsAdmin().navigateToAdmin();
        Assert.assertTrue(adminPage.isAdminPageDisplayed(), "Admin page should be displayed");

        String newUsername = "autouser" + System.currentTimeMillis();
        String newUserPassword = "Auto@123456";
        adminPage.addSystemUser("ESS", "P", "Enabled", newUsername, newUserPassword);

        Assert.assertTrue(adminPage.isUserTableDisplayed(), "User list should be displayed after saving the user");
    }
}
