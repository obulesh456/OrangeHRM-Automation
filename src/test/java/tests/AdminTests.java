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
import utils.TestDataUtils;

/**
 * Tests for Admin > User Management
 */
@Feature("Admin - User Management")
public class AdminTests extends BaseTest {

    @Severity(SeverityLevel.CRITICAL)
    @Description("Admin can open the Admin page")
    @Test(groups = {TestGroups.SMOKE, TestGroups.REGRESSION}, priority = 1,
          description = "Verify Admin page is accessible")
    public void testAdminPageAccess() {
        AdminPage adminPage = loginAsAdmin().navigateToAdmin();

        Assert.assertTrue(adminPage.isAdminPageDisplayed(), "Admin page should be displayed");
        Assert.assertEquals(adminPage.getAdminTitle(), "Admin", "Admin title should match");
    }

    @Severity(SeverityLevel.NORMAL)
    @Description("Admin can add a new ESS system user for an employee created by the test")
    @Test(groups = {TestGroups.REGRESSION}, priority = 2,
          description = "Verify adding a new system user")
    public void testAddSystemUser() {
        DashboardPage dashboard = loginAsAdmin();

        // own employee, so the test never depends on what others put in the shared demo data
        String employeeFirstName = TestDataUtils.uniqueName("Adm");
        String employeeId = TestDataUtils.uniqueEmployeeId();
        cleanupAfterTest("employee " + employeeId, api -> api.deleteEmployeeByEmployeeId(employeeId));
        api().createEmployee(employeeFirstName, TestDataUtils.uniqueName("User"), employeeId);

        AdminPage adminPage = dashboard.navigateToAdmin();
        Assert.assertTrue(adminPage.isAdminPageDisplayed(), "Admin page should be displayed");

        String newUsername = TestDataUtils.uniqueName("autouser");
        String newUserPassword = "Auto@123456";
        cleanupAfterTest("system user " + newUsername, api -> api.deleteUserByUsername(newUsername));
        adminPage.addSystemUser("ESS", employeeFirstName, "Enabled", newUsername, newUserPassword);

        Assert.assertTrue(adminPage.isUserTableDisplayed(), "User list should be displayed after saving the user");
    }
}
