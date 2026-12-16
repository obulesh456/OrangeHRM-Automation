package tests;

import base.BaseTest;
import base.TestGroups;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import pages.AddLocationPage;
import utils.ExtentReportManager;

/**
 * Tests for Admin > Organization > Locations (validation / negative cases)
 */
public class AddLocationNegativeTests extends BaseTest {

    private AddLocationPage openAddLocationForm() {
        loginAsAdmin();
        AddLocationPage addLocationPage = new AddLocationPage(getDriver());
        addLocationPage.openAddLocationForm();
        return addLocationPage;
    }

    @Test(groups = {TestGroups.SMOKE, TestGroups.REGRESSION}, priority = 1,
          description = "Verify Required validation when Name and Country are empty")
    public void testEmptyRequiredFields() {
        ExtentReportManager.createTest("Add Location Negative - Empty Required Fields",
                "Required error for Name and Country when Save is clicked empty");

        AddLocationPage addLocationPage = openAddLocationForm();
        addLocationPage.clickSave();

        Assert.assertEquals(addLocationPage.getFieldErrorMessage("Name"), "Required", "Name required error mismatch");
        Assert.assertEquals(addLocationPage.getFieldErrorMessage("Country"), "Required", "Country required error mismatch");
    }

    @Test(groups = {TestGroups.REGRESSION}, priority = 2,
          description = "Verify error when duplicate location name is entered")
    public void testDuplicateLocationName() {
        ExtentReportManager.createTest("Add Location Negative - Duplicate Name",
                "Error message for an already existing location name");

        AddLocationPage addLocationPage = openAddLocationForm();
        addLocationPage.enterName("Texas R&D");
        addLocationPage.selectCountry("United States");
        addLocationPage.clickSave();

        Assert.assertEquals(addLocationPage.getFieldErrorMessage("Name"), "Already exists", "Duplicate name error mismatch");
    }

    @DataProvider(name = "invalidPhoneFaxData")
    public Object[][] invalidPhoneFaxData() {
        return new Object[][]{
                {"Phone", "invalid_phone_abc"},
                {"Fax", "invalid_fax_xyz"}
        };
    }

    @Test(groups = {TestGroups.REGRESSION}, priority = 3, dataProvider = "invalidPhoneFaxData",
          description = "Verify invalid format error for Phone and Fax")
    public void testInvalidPhoneAndFax(String fieldLabel, String invalidValue) {
        ExtentReportManager.createTest("Add Location Negative - Invalid " + fieldLabel,
                "Format validation on the " + fieldLabel + " field");

        AddLocationPage addLocationPage = openAddLocationForm();
        addLocationPage.enterName("Hyderabad Test " + fieldLabel);
        addLocationPage.selectCountry("India");
        if ("Phone".equals(fieldLabel)) {
            addLocationPage.enterPhone(invalidValue);
        } else {
            addLocationPage.enterFax(invalidValue);
        }
        addLocationPage.clickSave();

        Assert.assertEquals(addLocationPage.getFieldErrorMessage(fieldLabel),
                "Allows numbers and only + - / ( )", fieldLabel + " format error mismatch");
    }

    @DataProvider(name = "maxLengthData")
    public Object[][] maxLengthData() {
        return new Object[][]{
                {"Name", "A".repeat(105), "Should not exceed 100 characters"},
                {"City", "C".repeat(55), "Should not exceed 50 characters"},
                {"State/Province", "S".repeat(55), "Should not exceed 50 characters"},
                {"Zip/Postal Code", "9".repeat(35), "Should not exceed 30 characters"},
                {"Address", "D".repeat(255), "Should not exceed 250 characters"},
                {"Notes", "N".repeat(255), "Should not exceed 250 characters"}
        };
    }

    @Test(groups = {TestGroups.REGRESSION}, priority = 4, dataProvider = "maxLengthData",
          description = "Verify max length validation across Add Location fields")
    public void testMaxLengthFields(String fieldLabel, String overLimitText, String expectedError) {
        ExtentReportManager.createTest("Add Location Negative - Max Length (" + fieldLabel + ")",
                "Character limit error for " + fieldLabel);

        AddLocationPage addLocationPage = openAddLocationForm();
        addLocationPage.enterName("Hyderabad Valid Base");
        addLocationPage.selectCountry("India");

        switch (fieldLabel) {
            case "Name":
                addLocationPage.enterName(overLimitText);
                break;
            case "City":
                addLocationPage.enterCity(overLimitText);
                break;
            case "State/Province":
                addLocationPage.enterState(overLimitText);
                break;
            case "Zip/Postal Code":
                addLocationPage.enterZip(overLimitText);
                break;
            case "Address":
                addLocationPage.enterAddress(overLimitText);
                break;
            case "Notes":
                addLocationPage.enterNotes(overLimitText);
                break;
            default:
                Assert.fail("Unknown field in maxLengthData: " + fieldLabel);
        }
        addLocationPage.clickSave();

        Assert.assertEquals(addLocationPage.getFieldErrorMessage(fieldLabel), expectedError,
                fieldLabel + " length error mismatch");
    }
}
