package pages;

import base.BasePage;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import utils.LoggerUtils;

import java.util.List;

/**
 * Page Object for PIM (Personnel Information Management)
 */
public class PIMPage extends BasePage {

    // Employee List
    private final By employeeListTab = By.xpath("//a[normalize-space()='Employee List']");
    private final By addButton = By.xpath("//button[normalize-space()='Add']");
    private final By employeeIdFilter = inputWithLabel("Employee Id");
    private final By searchButton = By.xpath("//button[@type='submit' and normalize-space()='Search']");
    private final By resultRows = By.cssSelector(".oxd-table-body .oxd-table-card");

    // Add Employee form
    private final By firstNameField = By.name("firstName");
    private final By middleNameField = By.name("middleName");
    private final By lastNameField = By.name("lastName");
    private final By employeeIdField = inputWithLabel("Employee Id");
    private final By saveButton = By.xpath("//button[@type='submit' and normalize-space()='Save']");
    private final By successMessage = By.cssSelector(".oxd-toast--success .oxd-text--toast-message");

    public PIMPage(WebDriver driver) {
        super(driver);
    }

    private static By inputWithLabel(String label) {
        return By.xpath("//label[normalize-space()='" + label + "']"
                + "/ancestor::div[contains(@class,'oxd-input-group')]//input");
    }

    @Step("Check PIM page is displayed")
    public boolean isPIMPageDisplayed() {
        return isDisplayed(PAGE_HEADER, "PIM header");
    }

    public String getPIMTitle() {
        return getHeaderText();
    }

    @Step("Open Add Employee form")
    public void clickAdd() {
        click(addButton, "Add button");
        waitForUrlContains("addEmployee");
        waitForFormLoaderToDisappear();
    }

    /**
     * Add an employee (middle name may be empty) with our own unique Employee Id,
     * and wait until the employee's Personal Details page opens.
     * (Not OrangeHRM's generated Id: two forms opened at the same time get the same one.)
     */
    @Step("Add employee {firstName} {lastName} with Employee Id {employeeId}")
    public void addEmployee(String firstName, String middleName, String lastName, String employeeId) {
        LoggerUtils.info("Adding employee: " + firstName + " " + lastName);
        clickAdd();
        type(firstNameField, firstName, "First Name field");
        if (middleName != null && !middleName.isEmpty()) {
            type(middleNameField, middleName, "Middle Name field");
        }
        type(lastNameField, lastName, "Last Name field");
        // wait for the auto-filled Id first, otherwise it could overwrite ours
        waitForGeneratedEmployeeId();
        type(employeeIdField, employeeId, "Employee Id field");
        click(saveButton, "Save button");
        waitForUrlContains("viewPersonalDetails");
        LoggerUtils.info("Employee saved with Employee Id " + employeeId);
    }

    /** OrangeHRM fills in the Employee Id after the form loads; wait for it */
    private void waitForGeneratedEmployeeId() {
        String id = wait.until(d -> {
            String value = d.findElement(employeeIdField).getAttribute("value");
            return (value == null || value.trim().isEmpty()) ? null : value.trim();
        });
        LoggerUtils.info("Auto-filled Employee Id: " + id + " (will be replaced)");
    }

    @Step("Check success message is displayed")
    public boolean isSuccessMessageDisplayed() {
        return isDisplayed(successMessage, "Success message");
    }

    @Step("Check Personal Details page is open")
    public boolean isPersonalDetailsPageDisplayed() {
        try {
            waitForUrlContains("viewPersonalDetails");
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    @Step("Open Employee List")
    public void openEmployeeList() {
        click(employeeListTab, "Employee List tab");
        waitForUrlContains("viewEmployeeList");
        waitForFormLoaderToDisappear();
    }

    @Step("Search employee by Employee Id {employeeId}")
    public void searchByEmployeeId(String employeeId) {
        type(employeeIdFilter, employeeId, "Employee Id filter");
        click(searchButton, "Search button");
    }

    /**
     * True when the search result shows only rows for this Employee Id
     * and one of them has the given first name.
     */
    @Step("Check employee {employeeId} ({firstName}) is in the results")
    public boolean isEmployeeInResults(String employeeId, String firstName) {
        try {
            return wait.until(d -> {
                try {
                    List<WebElement> rows = d.findElements(resultRows);
                    if (rows.isEmpty()) {
                        return null;
                    }
                    boolean allRowsMatchId = rows.stream().allMatch(r -> r.getText().contains(employeeId));
                    boolean hasName = rows.stream().anyMatch(r -> r.getText().contains(firstName));
                    return (allRowsMatchId && hasName) ? Boolean.TRUE : null;
                } catch (StaleElementReferenceException e) {
                    return null; // table re-rendered after search, check again
                }
            });
        } catch (TimeoutException e) {
            LoggerUtils.info("Employee " + employeeId + " not found in search results");
            return false;
        }
    }
}
