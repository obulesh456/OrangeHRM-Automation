package base;

import org.apache.logging.log4j.ThreadContext;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeSuite;
import utils.ConfigReader;
import utils.ExtentReportManager;
import utils.LoggerUtils;

import java.lang.reflect.Method;

/**
 * Base Test class with common setup and teardown methods
 * All test classes should extend this class
 *
 * Thread-safe for parallel runs: the driver is NOT kept in a field
 * (one test class instance is shared by all its parallel methods).
 * Each thread gets its own browser from DriverFactory's ThreadLocal.
 */
public class BaseTest {

    @BeforeSuite(alwaysRun = true)
    public void suiteSetup() {
        LoggerUtils.info("===== Test Suite Started =====");
        ConfigReader.loadProperties();
        LoggerUtils.info("Environment: " + ConfigReader.getEnvironment());
        ExtentReportManager.initReport();
    }

    @BeforeMethod(alwaysRun = true)
    public void setUp(Method method) {
        // test name in every log line of this thread (log4j2 pattern %X{test})
        ThreadContext.put("test", method.getName());
        LoggerUtils.info("Setting up test");
        WebDriver driver = DriverFactory.initializeDriver();
        driver.get(ConfigReader.getProperty("url"));
        LoggerUtils.info("Navigated to: " + ConfigReader.getProperty("url"));
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        LoggerUtils.info("Tearing down test");
        DriverFactory.quitDriver();
        ThreadContext.remove("test");
    }

    @AfterSuite(alwaysRun = true)
    public void suiteTearDown() {
        LoggerUtils.info("===== Test Suite Completed =====");
        ExtentReportManager.flushReport();
    }

    /**
     * The browser of the current thread
     */
    protected WebDriver getDriver() {
        return DriverFactory.getDriver();
    }
}
