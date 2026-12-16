package pages;

import base.BasePage;
import io.qameta.allure.Allure;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Page Object for Admin > User Management (System Users)
 */
public class AdminPage extends BasePage {

    private final By addButton = By.xpath("//button[normalize-space()='Add']");
    private final By userTable = By.className("oxd-table");

    // Add User form
    private final By userRoleDropdown = By.xpath("(//div[@class='oxd-select-text-input'])[1]");
    private final By employeeNameField = By.xpath("//input[@placeholder='Type for hints...']");
    private final By statusDropdown = By.xpath("(//div[@class='oxd-select-text-input'])[2]");
    private final By usernameField = By.xpath("(//input[@class='oxd-input oxd-input--active'])[2]");
    private final By passwordField = By.xpath("(//input[@type='password'])[1]");
    private final By confirmPasswordField = By.xpath("(//input[@type='password'])[2]");
    private final By saveButton = By.xpath("//button[@type='submit']");

    public AdminPage(WebDriver driver) {
        super(driver);
    }

    @Step("Check Admin page is displayed")
    public boolean isAdminPageDisplayed() {
        return isDisplayed(PAGE_HEADER, "Admin header");
    }

    public String getAdminTitle() {
        return getHeaderText();
    }

    @Step("Click Add")
    public void clickAdd() {
        click(addButton, "Add button");
    }

    @Step("Check user list is displayed")
    public boolean isUserTableDisplayed() {
        return isDisplayed(userTable, "User table");
    }

    /**
     * Create a system user and wait until OrangeHRM returns to the user list.
     * @param role               "Admin" or "ESS"
     * @param employeeNameHint   text to type in Employee Name; the first suggestion is picked
     * @param status             "Enabled" or "Disabled"
     */
    public void addSystemUser(String role, String employeeNameHint, String status,
                              String username, String password) {
        // Allure.step (not @Step) so the password argument is not stored in the report files
        Allure.step("Add system user " + username + " with role " + role,
                () -> fillAndSaveSystemUser(role, employeeNameHint, status, username, password));
    }

    private void fillAndSaveSystemUser(String role, String employeeNameHint, String status,
                                       String username, String password) {
        clickAdd();
        // wait for the Add User form (the user list page has the same dropdown locators)
        waitForUrlContains("saveSystemUser");
        waitForFormLoaderToDisappear();
        click(userRoleDropdown, "User Role dropdown");
        selectListOption(role);
        type(employeeNameField, employeeNameHint, "Employee Name field");
        clickFirstListOption();
        click(statusDropdown, "Status dropdown");
        selectListOption(status);
        type(usernameField, username, "Username field");
        typeSecret(passwordField, password, "Password field");
        typeSecret(confirmPasswordField, password, "Confirm Password field");
        click(saveButton, "Save button");
        // after a successful save OrangeHRM goes back to the user list
        waitForUrlContains("viewSystemUsers");
    }
}
