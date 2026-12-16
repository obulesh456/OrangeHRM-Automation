package tests;

import base.BaseTest;
import base.TestGroups;
import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.PIMPage;
import utils.TestDataUtils;

/**
 * Tests for PIM > Employees. Every employee gets unique names, so tests
 * can run in parallel and again without clashing with old data.
 */
@Feature("PIM")
public class PIMTests extends BaseTest {

    @Severity(SeverityLevel.CRITICAL)
    @Description("Admin can open the PIM module")
    @Test(groups = {TestGroups.SMOKE, TestGroups.REGRESSION}, priority = 1,
          description = "Verify PIM page is accessible")
    public void testPIMPageAccess() {
        PIMPage pimPage = loginAsAdmin().navigateToPIM();

        Assert.assertTrue(pimPage.isPIMPageDisplayed(), "PIM page should be displayed");
        Assert.assertEquals(pimPage.getPIMTitle(), "PIM", "PIM title should match");
    }

    @Severity(SeverityLevel.NORMAL)
    @Description("Admin adds an employee with unique names and the Personal Details page opens")
    @Test(groups = {TestGroups.REGRESSION}, priority = 2,
          description = "Verify adding a new employee")
    public void testAddEmployee() {
        PIMPage pimPage = loginAsAdmin().navigateToPIM();

        String firstName = TestDataUtils.uniqueName("Auto");
        String lastName = TestDataUtils.uniqueName("Emp");
        String employeeId = TestDataUtils.uniqueEmployeeId();
        cleanupAfterTest("employee " + employeeId, api -> api.deleteEmployeeByEmployeeId(employeeId));
        pimPage.addEmployee(firstName, "QA", lastName, employeeId);

        Assert.assertTrue(pimPage.isPersonalDetailsPageDisplayed(),
                "Personal Details page should open after saving the employee");
    }

    @Severity(SeverityLevel.NORMAL)
    @Description("A new employee can be found in the Employee List by Employee Id")
    @Test(groups = {TestGroups.REGRESSION}, priority = 3,
          description = "Verify a new employee can be searched by Employee Id")
    public void testSearchEmployeeById() {
        PIMPage pimPage = loginAsAdmin().navigateToPIM();

        String firstName = TestDataUtils.uniqueName("Find");
        String lastName = TestDataUtils.uniqueName("Emp");
        String employeeId = TestDataUtils.uniqueEmployeeId();
        cleanupAfterTest("employee " + employeeId, api -> api.deleteEmployeeByEmployeeId(employeeId));
        pimPage.addEmployee(firstName, "", lastName, employeeId);

        pimPage.openEmployeeList();
        pimPage.searchByEmployeeId(employeeId);

        Assert.assertTrue(pimPage.isEmployeeInResults(employeeId, firstName),
                "Employee " + employeeId + " (" + firstName + ") should be in the search results");
    }
}
