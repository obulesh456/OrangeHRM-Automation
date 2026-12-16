package tests;

import base.BaseTest;
import base.TestGroups;
import dataproviders.LoginDataProvider;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.DashboardPage;
import pages.LoginPage;
import utils.ConfigReader;
import utils.ExtentReportManager;

import java.util.List;
import java.util.Map;

/**
 * Tests for the Login page
 */
public class LoginTests extends BaseTest {

    @Test(groups = {TestGroups.SMOKE, TestGroups.REGRESSION}, priority = 1,
          description = "Verify login with valid credentials")
    public void testValidLogin() {
        ExtentReportManager.createTest("Valid Login Test", "Login with valid username and password");

        Assert.assertTrue(new LoginPage(getDriver()).isLoginPageDisplayed(), "Login page should be displayed");

        DashboardPage dashboardPage = loginAsAdmin();

        Assert.assertTrue(dashboardPage.isDashboardDisplayed(), "Dashboard should be displayed after login");
        Assert.assertEquals(dashboardPage.getDashboardTitle(), "Dashboard", "Dashboard title should match");
    }

    @Test(groups = {TestGroups.SMOKE, TestGroups.REGRESSION}, priority = 2,
          description = "Verify login with invalid credentials")
    public void testInvalidLogin() {
        ExtentReportManager.createTest("Invalid Login Test", "Login with invalid credentials shows an error");

        LoginPage loginPage = new LoginPage(getDriver());
        loginPage.login("invalidUser", "invalidPass");

        String errorMessage = loginPage.getErrorMessage();
        Assert.assertTrue(errorMessage.contains("Invalid credentials"),
                "Expected 'Invalid credentials' but got '" + errorMessage + "'");
    }

    @Test(groups = {TestGroups.REGRESSION}, priority = 3,
          description = "Verify login with empty credentials")
    public void testEmptyCredentials() {
        ExtentReportManager.createTest("Empty Credentials Test", "Login with empty username and password");

        LoginPage loginPage = new LoginPage(getDriver());
        loginPage.enterUsername("");
        loginPage.enterPassword("");
        loginPage.clickLogin();

        List<String> fieldErrors = loginPage.getFieldErrorMessages();
        Assert.assertFalse(fieldErrors.isEmpty(), "'Required' messages should be shown");
        Assert.assertTrue(fieldErrors.stream().allMatch("Required"::equals),
                "Expected only 'Required' messages but got " + fieldErrors);
        Assert.assertTrue(loginPage.isLoginPageDisplayed(), "Should remain on login page");
    }

    @Test(groups = {TestGroups.REGRESSION}, priority = 4,
          description = "Verify login page elements")
    public void testLoginPageElements() {
        ExtentReportManager.createTest("Login Page Elements Test", "All login page elements are present");

        Assert.assertTrue(new LoginPage(getDriver()).areLoginPageElementsDisplayed(),
                "All login page elements should be present");
    }

    @Test(groups = {TestGroups.SMOKE, TestGroups.REGRESSION}, priority = 5,
          description = "Verify successful logout")
    public void testLogout() {
        ExtentReportManager.createTest("Logout Test", "Logout returns to the login page");

        DashboardPage dashboardPage = loginAsAdmin();
        Assert.assertTrue(dashboardPage.isDashboardDisplayed(), "Dashboard should be displayed");

        LoginPage loginPage = dashboardPage.logout();
        Assert.assertTrue(loginPage.isLoginPageDisplayed(), "Should be redirected to login page after logout");
    }

    @Test(groups = {TestGroups.REGRESSION}, priority = 6,
          description = "Data-driven login using Excel test data",
          dataProvider = "loginData", dataProviderClass = LoginDataProvider.class)
    public void testLoginWithExcelData(Map<String, String> data) {
        String testCaseId = data.get("TestCaseID");
        String username = data.get("Username");
        // Excel holds "${ORANGEHRM_ADMIN_PASSWORD}" for the real password; resolve it here
        // (not in the data provider) so reports show the placeholder, not the password
        String password = ConfigReader.resolveSecret(data.get("Password"));
        String expectedResult = data.get("ExpectedResult").trim().toUpperCase();
        String expectedMessage = data.get("ExpectedMessage");

        ExtentReportManager.createTest("Login (Excel) - " + testCaseId, data.get("Description"));

        LoginPage loginPage = new LoginPage(getDriver());
        Assert.assertTrue(loginPage.isLoginPageDisplayed(), "Login page should be displayed");

        loginPage.enterUsername(username);
        loginPage.enterPassword(password);
        loginPage.clickLogin();

        switch (expectedResult) {
            case "SUCCESS":
                DashboardPage dashboardPage = new DashboardPage(getDriver());
                Assert.assertTrue(dashboardPage.isDashboardDisplayed(),
                        testCaseId + ": Dashboard should be displayed after login");
                Assert.assertEquals(dashboardPage.getDashboardTitle(), expectedMessage,
                        testCaseId + ": Dashboard title should match");
                break;
            case "INVALID":
                String errorMessage = loginPage.getErrorMessage();
                Assert.assertTrue(errorMessage.contains(expectedMessage),
                        testCaseId + ": Expected '" + expectedMessage + "' but got '" + errorMessage + "'");
                break;
            case "REQUIRED":
                List<String> fieldErrors = loginPage.getFieldErrorMessages();
                Assert.assertFalse(fieldErrors.isEmpty(), testCaseId + ": Field validation should be shown");
                Assert.assertTrue(fieldErrors.stream().allMatch(expectedMessage::equals),
                        testCaseId + ": Expected '" + expectedMessage + "' but got " + fieldErrors);
                Assert.assertTrue(loginPage.isLoginPageDisplayed(),
                        testCaseId + ": Should remain on login page");
                break;
            default:
                Assert.fail(testCaseId + ": Unknown ExpectedResult in Excel: " + expectedResult);
        }
    }
}
