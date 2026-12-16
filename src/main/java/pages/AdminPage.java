package pages;

import base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

/**
 * Page Object class for Admin Page
 */
public class AdminPage extends BasePage {

    // Page Elements
    @FindBy(css = "h6.oxd-topbar-header-breadcrumb-module")
    private WebElement adminHeader;

    @FindBy(xpath = "//button[normalize-space()='Add']")
    private WebElement addButton;


    @FindBy(xpath = "//input[@placeholder='Type for hints...']")
    private WebElement usernameSearchField;

    @FindBy(css = "button[type='submit']")
    private WebElement searchButton;

    @FindBy(className = "oxd-table")
    private WebElement userTable;

    @FindBy(linkText = "User Management")
    private WebElement userManagementMenu;

    @FindBy(linkText = "Job")
    private WebElement jobMenu;

    @FindBy(linkText = "Organization")
    private WebElement organizationMenu;

    @FindBy(xpath = "(//div[@class='oxd-select-text-input'])[1]")
    private WebElement userRole;

    @FindBy(xpath = "//input[@placeholder='Type for hints...']")
    private WebElement employeeName;

    @FindBy(xpath = "(//div[@class='oxd-select-text-input'])[2]")
    private WebElement statusDropdown;

    @FindBy(xpath = "(//input[@class='oxd-input oxd-input--active'])[2]")
    WebElement usernameField;

    @FindBy(xpath = "(//input[@type='password'])[1]")
    WebElement passwordField;

    @FindBy(xpath = "(//input[@type='password'])[2]")
    WebElement confirmPassword;

    @FindBy(xpath = "//button[@type='submit']")
    WebElement saveButton;


    // Constructor
    public AdminPage(WebDriver driver) {
        super(driver);
    }
    /**
     * Verify Admin page is displayed
     * @return true if admin page is displayed
     */
    public boolean isAdminPageDisplayed() {
        return isDisplayed(adminHeader, "Admin header");
    }

    /**
     * Get Admin page title
     * @return admin title
     */
    public String getAdminTitle() {
        return getText(adminHeader, "Admin header");
    }

    /**
     * Click Add button
     */
    public void clickAdd() {
        click(addButton, "Add button");
    }

    /**
     * Search user by username
     * @param username
     */
    public void searchUser(String username) {
        type(usernameSearchField, username, "Username search field");
        click(searchButton, "Search button");
    }

    /**
     * Verify user table is displayed
     * @return true if table is displayed
     */
    public boolean isUserTableDisplayed() {
        return isDisplayed(userTable, "User table");
    }

    private void clickByText(String text) {
        click(By.xpath("//div[@role='option']//span[text()='" + text + "']"), "Option: " + text);
    }
    public  void searchAndSelectEmployee(String text){
        type(employeeName,text,"employee name search filed");
        clickFirstAutoCompleteOption();
    }
    public void clickFirstAutoCompleteOption(){
        // waits until the hint list shows real names, not "Searching...."
        clickFirstListOption();
    }

    public void addEmployee(String role ,String EmployeeNameSearch,String status,String userName, String passWord) {
        clickAdd();
        // wait for the Add User form (the user list page has the same dropdown locators)
        waitForUrlContains("saveSystemUser");
        waitForFormLoaderToDisappear();
        click(userRole, "user role dorpdown");
        clickByText(role);
        searchAndSelectEmployee(EmployeeNameSearch);
        click(statusDropdown, "Status dropdown");
        clickByText(status);
        type(usernameField,userName, "Username field");
        typeSecret(passwordField,passWord, "password field");
        typeSecret(confirmPassword,passWord, "Confirm field");
        click(saveButton, "Save button");
        // after a successful save OrangeHRM goes back to the user list
        waitForUrlContains("viewSystemUsers");
    }


}
