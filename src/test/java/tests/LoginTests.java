package tests;

import base.BaseTest;
import base.TestGroups;
import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import dataproviders.LoginDataProvider;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.DashboardPage;
import pages.LoginPage;
import utils.ConfigReader;

import java.util.List;
import java.util.Map;

/**
 * Tests for the Login page
 */
@Feature("Login")
public class LoginTests extends BaseTest {

    @Severity(SeverityLevel.CRITICAL)
    @Description("Login with valid username and password")
    @Test(groups = {TestGroups.SMOKE, TestGroups.REGRESSION}, priority = 1,
          description = "Verify login with valid credentials")
    public void testValidLogin() {
        Assert.assertTrue(new LoginPage(getDriver()).isLoginPageDisplayed(), "Login page should be displayed");

        DashboardPage dashboardPage = loginAsAdmin();

        Assert.assertTrue(dashboardPage.isDashboardDisplayed(), "Dashboard should be displayed after login");
        Assert.assertEquals(dashboardPage.getDashboardTitle(), "Dashboard", "Dashboard title should match");
    }

    @Severity(SeverityLevel.CRITICAL)
    @Description("Login with invalid credentials shows an error")
    @Test(groups = {TestGroups.SMOKE, TestGroups.REGRESSION}, priority = 2,
          description = "Verify login with invalid credentials")
    public void testInvalidLogin() {
        LoginPage loginPage = new LoginPage(getDriver());
        loginPage.login("invalidUser", "invalidPass");

        String errorMessage = loginPage.getErrorMessage();
        Assert.assertTrue(errorMessage.contains("Invalid credentials"),
                "Expected 'Invalid credentials' but got '" + errorMessage + "'");
    }

    @Severity(SeverityLevel.NORMAL)
    @Description("Login with empty username and password")
    @Test(groups = {TestGroups.REGRESSION}, priority = 3,
          description = "Verify login with empty credentials")
    public void testEmptyCredentials() {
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

    @Severity(SeverityLevel.NORMAL)
    @Description("All login page elements are present")
    @Test(groups = {TestGroups.REGRESSION}, priority = 4,
          description = "Verify login page elements")
    public void testLoginPageElements() {
        Assert.assertTrue(new LoginPage(getDriver()).areLoginPageElementsDisplayed(),
                "All login page elements should be present");
    }

    @Severity(SeverityLevel.CRITICAL)
    @Description("Logout returns to the login page")
    @Test(groups = {TestGroups.SMOKE, TestGroups.REGRESSION}, priority = 5,
          description = "Verify successful logout")
    public void testLogout() {
        DashboardPage dashboardPage = loginAsAdmin();
        Assert.assertTrue(dashboardPage.isDashboardDisplayed(), "Dashboard should be displayed");

        LoginPage loginPage = dashboardPage.logout();
        Assert.assertTrue(loginPage.isLoginPageDisplayed(), "Should be redirected to login page after logout");
    }

    @Severity(SeverityLevel.NORMAL)
    @Description("Data-driven login using Excel test data")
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
