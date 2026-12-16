package dataproviders;

import org.testng.annotations.DataProvider;
import utils.ConfigReader;
import utils.ExcelUtils;

/**
 * TestNG data providers that read login test data from Excel (Apache POI).
 * File: testdata.path in config.properties, sheet: "Login".
 */
public class LoginDataProvider {

    public static final String LOGIN_SHEET = "Login";

    @DataProvider(name = "loginData")
    public static Object[][] loginData() {
        String filePath = ConfigReader.getProperty("testdata.path",
                "src/test/resources/testdata/TestData.xlsx");
        return ExcelUtils.getTestData(filePath, LOGIN_SHEET);
    }
}
