package pages;

import base.BasePage;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Page Object for Recruitment > Candidates
 */
public class RecruitmentPage extends BasePage {

    private final By addButton = By.xpath("//button[normalize-space()='Add']");
    private final By candidatesTable = By.className("oxd-table");

    // Add Candidate form
    private final By firstNameField = By.name("firstName");
    private final By middleNameField = By.name("middleName");
    private final By lastNameField = By.name("lastName");
    private final By vacancyDropdown = By.xpath("(//div[@class='oxd-select-text-input'])[1]");
    private final By emailField = By.xpath("//label[text()='Email']/parent::div/following-sibling::div//input");
    private final By contactNumberField = By.xpath("//label[text()='Contact Number']/parent::div/following-sibling::div//input");
    private final By dateOfApplicationField = By.xpath("//label[text()='Date of Application']/parent::div/following-sibling::div//input");
    private final By consentCheckbox = By.xpath("//span[contains(@class,'oxd-checkbox-input')]");
    private final By saveButton = By.cssSelector("button[type='submit']");
    private final By successMessage = By.cssSelector("p.oxd-text--toast-message");

    public RecruitmentPage(WebDriver driver) {
        super(driver);
    }

    @Step("Check Recruitment page is displayed")
    public boolean isRecruitmentPageDisplayed() {
        return isDisplayed(PAGE_HEADER, "Recruitment header");
    }

    public String getRecruitmentTitle() {
        return getHeaderText();
    }

    /** Open the Add Candidate form and wait until it has loaded */
    @Step("Open Add Candidate form")
    public void clickAdd() {
        click(addButton, "Add button");
        waitForVisible(firstNameField);
        waitForFormLoaderToDisappear();
    }

    @Step("Check candidates table is displayed")
    public boolean isCandidatesTableDisplayed() {
        return isDisplayed(candidatesTable, "Candidates table");
    }

    @Step("Check success message is displayed")
    public boolean isSuccessMessageDisplayed() {
        return isDisplayed(successMessage, "Success message");
    }

    /**
     * Add a candidate. Optional values (middle name, contact number, date) may be null or empty.
     * Waits until the success message is shown.
     * @param dateOfApplication format yyyy-MM-dd
     */
    @Step("Add candidate {firstName} {lastName}")
    public void addCandidate(String firstName, String middleName, String lastName, String email,
                             String contactNumber, String dateOfApplication) {
        clickAdd();

        type(firstNameField, firstName, "First Name field");
        if (isNotEmpty(middleName)) {
            type(middleNameField, middleName, "Middle Name field");
        }
        type(lastNameField, lastName, "Last Name field");

        // Vacancy: pick the first option in the list
        click(vacancyDropdown, "Vacancy dropdown");
        clickFirstListOption();

        type(emailField, email, "Email field");
        if (isNotEmpty(contactNumber)) {
            type(contactNumberField, contactNumber, "Contact Number field");
        }
        if (isNotEmpty(dateOfApplication)) {
            type(dateOfApplicationField, dateOfApplication, "Date of Application field");
        }

        click(consentCheckbox, "Consent checkbox");
        click(saveButton, "Save button");
        waitForVisible(successMessage);
    }

    /**
     * Id of the candidate just saved. After Save, OrangeHRM opens the candidate
     * at .../recruitment/addCandidate/{id}.
     */
    public int getSavedCandidateId() {
        wait.until(ExpectedConditions.urlMatches("/recruitment/addCandidate/\\d+"));
        String url = driver.getCurrentUrl();
        Matcher matcher = Pattern.compile("/recruitment/addCandidate/(\\d+)").matcher(url);
        if (!matcher.find()) {
            throw new IllegalStateException("No candidate id in url: " + url);
        }
        return Integer.parseInt(matcher.group(1));
    }

    private static boolean isNotEmpty(String value) {
        return value != null && !value.isEmpty();
    }
}
