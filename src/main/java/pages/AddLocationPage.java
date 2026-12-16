package pages;

import base.BasePage;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import utils.LoggerUtils;

import java.util.List;

/**
 * Page Object for Admin > Organization > Locations > Add Location
 */
public class AddLocationPage extends BasePage {

    // Navigation
    private final By adminMenu = By.xpath("//a[.//span[normalize-space()='Admin']]");
    private final By moreTab = By.xpath("//li[contains(@class,'oxd-topbar-body-nav-tab') and .//span[normalize-space()='More']]");
    private final By organizationTab = By.xpath("//*[contains(@class,'oxd-topbar-body-nav-tab') and normalize-space()='Organization' or contains(@class,'oxd-topbar-body-nav-tab-item') and normalize-space()='Organization']");
    private final By locationsMenuItem = By.xpath("//a[normalize-space()='Locations']");
    private final By addButton = By.xpath("//button[@type='button' and normalize-space()='Add']");

    // Form
    private final By nameInput = By.xpath("//label[contains(normalize-space(.),'Name')]/ancestor::div[contains(@class,'oxd-input-group')]//input");
    private final By cityInput = By.xpath("//label[contains(normalize-space(.),'City')]/ancestor::div[contains(@class,'oxd-input-group')]//input");
    private final By stateInput = By.xpath("//label[contains(normalize-space(.),'State/Province')]/ancestor::div[contains(@class,'oxd-input-group')]//input");
    private final By zipInput = By.xpath("//label[contains(normalize-space(.),'Zip/Postal Code')]/ancestor::div[contains(@class,'oxd-input-group')]//input");
    private final By countryDropdown = By.xpath("//label[contains(normalize-space(.),'Country')]/ancestor::div[contains(@class,'oxd-input-group')]//div[contains(@class,'oxd-select-text')]");
    private final By countryOptions = By.xpath("//div[@role='listbox']//div[@role='option']");
    private final By phoneInput = By.xpath("//label[contains(normalize-space(.),'Phone')]/ancestor::div[contains(@class,'oxd-input-group')]//input");
    private final By faxInput = By.xpath("//label[contains(normalize-space(.),'Fax')]/ancestor::div[contains(@class,'oxd-input-group')]//input");
    private final By addressTextarea = By.xpath("//label[contains(normalize-space(.),'Address')]/ancestor::div[contains(@class,'oxd-input-group')]//textarea");
    private final By notesTextarea = By.xpath("//label[contains(normalize-space(.),'Notes')]/ancestor::div[contains(@class,'oxd-input-group')]//textarea");
    private final By saveButton = By.xpath("//button[@type='submit' and normalize-space(.)='Save']");

    // Results
    private final By successToast = By.xpath("//div[contains(@class,'oxd-toast--success')]");
    private final By toastMessageText = By.xpath("//div[contains(@class,'oxd-toast--success')]//p[contains(@class,'oxd-text--toast-message')]");

    public AddLocationPage(WebDriver driver) {
        super(driver);
    }

    // ---------- navigation ----------

    @Step("Open Add Location form")
    public void openAddLocationForm() {
        click(adminMenu, "Admin menu");
        openOrganizationMenu();
        click(locationsMenuItem, "Locations menu item");
        click(addButton, "Add button");
        waitForVisible(nameInput);
    }

    /**
     * On narrow screens "Organization" is hidden under "More".
     * Wait until the top bar has loaded, then open "More" only if needed.
     */
    private void openOrganizationMenu() {
        wait.until(d -> isVisibleNow(organizationTab) || isVisibleNow(moreTab));
        if (!isVisibleNow(organizationTab)) {
            click(moreTab, "More tab");
        }
        click(organizationTab, "Organization tab");
    }

    // ---------- form ----------

    /**
     * Pick a country in the long Country list. Scrolls to the option and
     * checks the dropdown shows the chosen country afterwards.
     */
    @Step("Select country {countryName}")
    public void selectCountry(String countryName) {
        click(countryDropdown, "Country dropdown");
        wait.until(d -> {
            List<WebElement> options = d.findElements(countryOptions);
            for (WebElement option : options) {
                try {
                    if (option.getText().trim().equalsIgnoreCase(countryName)) {
                        scrollIntoView(option);
                        try {
                            option.click();
                        } catch (ElementClickInterceptedException e) {
                            LoggerUtils.warn("Click on country option was intercepted, using JavaScript click");
                            ((JavascriptExecutor) d).executeScript("arguments[0].click();", option);
                        }
                        return true;
                    }
                } catch (StaleElementReferenceException e) {
                    return false; // list re-rendered, try again
                }
            }
            return false;
        });
        wait.until(d -> {
            try {
                return d.findElement(countryDropdown).getText().trim().equalsIgnoreCase(countryName);
            } catch (StaleElementReferenceException e) {
                return false;
            }
        });
        LoggerUtils.info("Selected country: " + countryName);
    }

    @Step("Enter location name")
    public void enterName(String name) {
        type(nameInput, name, "Name field");
    }

    @Step("Enter city")
    public void enterCity(String city) {
        type(cityInput, city, "City field");
    }

    @Step("Enter state/province")
    public void enterState(String state) {
        type(stateInput, state, "State/Province field");
    }

    @Step("Enter zip/postal code")
    public void enterZip(String zip) {
        type(zipInput, zip, "Zip/Postal Code field");
    }

    @Step("Enter phone {phone}")
    public void enterPhone(String phone) {
        type(phoneInput, phone, "Phone field");
    }

    @Step("Enter fax {fax}")
    public void enterFax(String fax) {
        type(faxInput, fax, "Fax field");
    }

    @Step("Enter address")
    public void enterAddress(String address) {
        type(addressTextarea, address, "Address field");
    }

    @Step("Enter notes")
    public void enterNotes(String notes) {
        type(notesTextarea, notes, "Notes field");
    }

    @Step("Click Save")
    public void clickSave() {
        click(saveButton, "Save button");
    }

    @Step("Add location {name}")
    public void addLocation(String name, String city, String state, String zip,
                            String country, String phone, String fax,
                            String address, String notes) {
        enterName(name);
        enterCity(city);
        enterState(state);
        enterZip(zip);
        selectCountry(country);
        enterPhone(phone);
        enterFax(fax);
        enterAddress(address);
        enterNotes(notes);
        clickSave();
    }

    // ---------- checks ----------

    @Step("Check success toast is displayed")
    public boolean isSuccessToastDisplayed() {
        return isDisplayed(successToast, "Success toast");
    }

    @Step("Read success toast message")
    public String getSuccessToastMessage() {
        return getText(toastMessageText, "Success toast message");
    }

    @Step("Check location {locationName} is listed")
    public boolean isLocationPresentInPage(String locationName) {
        By locationCell = By.xpath("//div[contains(@class,'oxd-table-body')]//div[normalize-space()='" + locationName + "']");
        return isDisplayed(locationCell, "Location row '" + locationName + "'");
    }

    /** Validation message under the field with the given label, e.g. "Required" */
    @Step("Read validation message for {fieldLabel}")
    public String getFieldErrorMessage(String fieldLabel) {
        By errorLocator = By.xpath("//label[normalize-space(.)='" + fieldLabel + "']/ancestor::div[contains(@class,'oxd-input-group')]//span[contains(@class,'oxd-input-field-error-message')]");
        return wait.until(d -> {
            try {
                List<WebElement> errors = d.findElements(errorLocator);
                if (errors.isEmpty() || !errors.get(0).isDisplayed()) {
                    return null;
                }
                String message = errors.get(0).getText().trim();
                return message.isEmpty() ? null : message;
            } catch (StaleElementReferenceException e) {
                return null;
            }
        });
    }
}
