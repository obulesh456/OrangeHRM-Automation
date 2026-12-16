package tests;

import base.BaseTest;
import base.TestGroups;
import com.aventstack.extentreports.Status;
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
 * Test class for Login functionality
 */
public class LoginTests extends BaseTest {
    
    @Test(groups = {TestGroups.SMOKE, TestGroups.REGRESSION}, priority = 1, description = "Verify login with valid credentials")
    public void testValidLogin() {
        ExtentReportManager.createTest("Valid Login Test", "Test login with valid username and password");
        
        LoginPage loginPage = new LoginPage(getDriver());
        ExtentReportManager.getTest().log(Status.INFO, "Navigated to login page");
        
        Assert.assertTrue(loginPage.isLoginPageDisplayed(), "Login page should be displayed");
        ExtentReportManager.getTest().log(Status.PASS, "Login page displayed successfully");
        
        String username = ConfigReader.getProperty("valid.username");
        String password = ConfigReader.getAdminPassword();
        
        DashboardPage dashboardPage = loginPage.login(username, password);
        ExtentReportManager.getTest().log(Status.INFO, "Entered credentials and clicked login");
        
        Assert.assertTrue(dashboardPage.isDashboardDisplayed(), "Dashboard should be displayed after login");
        ExtentReportManager.getTest().log(Status.PASS, "Login successful - Dashboard displayed");
        
        String dashboardTitle = dashboardPage.getDashboardTitle();
        Assert.assertEquals(dashboardTitle, "Dashboard", "Dashboard title should match");
        ExtentReportManager.getTest().log(Status.PASS, "Test completed successfully");
    }
    
    @Test(groups = {TestGroups.SMOKE, TestGroups.REGRESSION}, priority = 2, description = "Verify login with invalid credentials")
    public void testInvalidLogin() {
        ExtentReportManager.createTest("Invalid Login Test", "Test login with invalid credentials");
        
        LoginPage loginPage = new LoginPage(getDriver());
        ExtentReportManager.getTest().log(Status.INFO, "Navigated to login page");
        
        loginPage.login("invalidUser", "invalidPass");
        ExtentReportManager.getTest().log(Status.INFO, "Entered invalid credentials");
        
        String errorMessage = loginPage.getErrorMessage();
        Assert.assertTrue(errorMessage.contains("Invalid credentials"), 
            "Error message should be displayed");
        ExtentReportManager.getTest().log(Status.PASS, "Error message displayed correctly: " + errorMessage);
    }
    
    @Test(groups = {TestGroups.REGRESSION}, priority = 3, description = "Verify login with empty credentials")
    public void testEmptyCredentials() {
        ExtentReportManager.createTest("Empty Credentials Test", "Test login with empty username and password");
        
        LoginPage loginPage = new LoginPage(getDriver());
        ExtentReportManager.getTest().log(Status.INFO, "Navigated to login page");
        
        loginPage.enterUsername("");
        loginPage.enterPassword("");
        loginPage.clickLogin();
        ExtentReportManager.getTest().log(Status.INFO, "Clicked login with empty credentials");
        
        Assert.assertTrue(loginPage.isLoginPageDisplayed(), "Should remain on login page");
        ExtentReportManager.getTest().log(Status.PASS, "Remained on login page as expected");
    }
    
    @Test(groups = {TestGroups.REGRESSION}, priority = 4, description = "Verify login page elements")
    public void testLoginPageElements() {
        ExtentReportManager.createTest("Login Page Elements Test", "Verify all login page elements are present");
        
        LoginPage loginPage = new LoginPage(getDriver());
        ExtentReportManager.getTest().log(Status.INFO, "Navigated to login page");
        
        Assert.assertTrue(loginPage.verifyLoginPageElements(), 
            "All login page elements should be present");
        ExtentReportManager.getTest().log(Status.PASS, "All login page elements verified successfully");
    }
    
    @Test(groups = {TestGroups.REGRESSION}, priority = 6, description = "Data-driven login using Excel test data",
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
        ExtentReportManager.getTest().log(Status.INFO, "Test data: username='" + username
                + "', expected=" + expectedResult);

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
        ExtentReportManager.getTest().log(Status.PASS, testCaseId + " passed");
    }

    @Test(groups = {TestGroups.SMOKE, TestGroups.REGRESSION}, priority = 5, description = "Verify successful logout")
    public void testLogout() {
        ExtentReportManager.createTest("Logout Test", "Test logout functionality");
        
        LoginPage loginPage = new LoginPage(getDriver());
        
        String username = ConfigReader.getProperty("valid.username");
        String password = ConfigReader.getAdminPassword();
        
        DashboardPage dashboardPage = loginPage.login(username, password);
        ExtentReportManager.getTest().log(Status.INFO, "Logged in successfully");
        
        Assert.assertTrue(dashboardPage.isDashboardDisplayed(), "Dashboard should be displayed");
        
        loginPage = dashboardPage.logout();
        ExtentReportManager.getTest().log(Status.INFO, "Clicked logout");
        
        Assert.assertTrue(loginPage.isLoginPageDisplayed(), "Should be redirected to login page after logout");
        ExtentReportManager.getTest().log(Status.PASS, "Logout successful");
    }
}
