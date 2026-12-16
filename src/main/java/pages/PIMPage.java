package pages;

import base.BasePage;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import utils.LoggerUtils;

/**
 * Page Object for PIM (Personnel Information Management) > Employee List
 */
public class PIMPage extends BasePage {

    private final By addEmployeeButton = By.cssSelector("button.oxd-button--secondary");
    private final By employeeNameSearchField = By.xpath("//input[@placeholder='Type for hints...']");
    private final By searchButton = By.cssSelector("button[type='submit']");

    // Add Employee form
    private final By firstNameField = By.name("firstName");
    private final By middleNameField = By.name("middleName");
    private final By lastNameField = By.name("lastName");
    private final By saveButton = By.cssSelector("button[type='submit']");
    private final By successMessage = By.className("oxd-toast-content-text");

    public PIMPage(WebDriver driver) {
        super(driver);
    }

    @Step("Check PIM page is displayed")
    public boolean isPIMPageDisplayed() {
        return isDisplayed(PAGE_HEADER, "PIM header");
    }

    public String getPIMTitle() {
        return getHeaderText();
    }

    @Step("Click Add Employee")
    public void clickAddEmployee() {
        click(addEmployeeButton, "Add Employee button");
    }

    @Step("Add employee {firstName} {lastName}")
    public void addEmployee(String firstName, String middleName, String lastName) {
        LoggerUtils.info("Adding employee: " + firstName + " " + middleName + " " + lastName);
        clickAddEmployee();
        type(firstNameField, firstName, "First Name field");
        type(middleNameField, middleName, "Middle Name field");
        type(lastNameField, lastName, "Last Name field");
        click(saveButton, "Save button");
    }

    @Step("Search employee {employeeName}")
    public void searchEmployee(String employeeName) {
        LoggerUtils.info("Searching for employee: " + employeeName);
        type(employeeNameSearchField, employeeName, "Employee name search field");
        click(searchButton, "Search button");
    }

    public String getSuccessMessage() {
        return getText(successMessage, "Success message");
    }
}
