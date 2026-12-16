package tests;

import base.BaseTest;
import base.TestGroups;
import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.AddLocationPage;
import utils.TestDataUtils;

/**
 * Tests for Admin > Organization > Locations (positive cases)
 */
@Feature("Admin - Locations")
public class AddLocationTests extends BaseTest {

    @Severity(SeverityLevel.CRITICAL)
    @Description("Admin opens Add Location, fills valid details, saves and sees the location listed")
    @Test(groups = {TestGroups.SMOKE, TestGroups.REGRESSION},
          description = "Verify Admin can add a new location successfully")
    public void testAddLocation() {
        loginAsAdmin();
        AddLocationPage addLocationPage = new AddLocationPage(getDriver());
        addLocationPage.openAddLocationForm();

        String locationName = "Hyderabad Branch " + TestDataUtils.uniqueSuffix();
        cleanupAfterTest("location " + locationName, api -> api.deleteLocationByName(locationName));
        addLocationPage.addLocation(
                locationName,
                "Hyderabad",
                "Telangana",
                "500001",
                "India",
                "+91-40-12345678",
                "+91-40-87654321",
                "Hitech City Road, Madhapur",
                "Automated test location"
        );

        Assert.assertTrue(addLocationPage.isSuccessToastDisplayed(), "Success toast was not displayed");
        String toastMessage = addLocationPage.getSuccessToastMessage();
        Assert.assertTrue(toastMessage.toLowerCase().contains("successfully saved"),
                "Unexpected toast message: " + toastMessage);
        Assert.assertTrue(addLocationPage.isLocationPresentInPage(locationName),
                "Created location not found in table: " + locationName);
    }
}
