package base;

import org.apache.logging.log4j.ThreadContext;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeSuite;
import org.testng.annotations.Optional;
import org.testng.annotations.Parameters;
import pages.DashboardPage;
import pages.LoginPage;
import utils.ConfigReader;
import utils.LoggerUtils;
import utils.OrangeHrmApi;

import java.lang.reflect.Method;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.function.Consumer;

/**
 * Base Test class with common setup and teardown methods
 * All test classes should extend this class
 *
 * Thread-safe for parallel runs: the driver is NOT kept in a field
 * (one test class instance is shared by all its parallel methods).
 * Each thread gets its own browser from DriverFactory's ThreadLocal.
 *
 * Test data clean-up: a test that creates data registers how to delete it with
 * cleanupAfterTest(...). After the test (passed or failed) the clean-ups run
 * newest first, through the OrangeHRM API, before the browser closes.
 */
public class BaseTest {

    /** Clean-up actions of the test running on this thread, newest first */
    private static final ThreadLocal<Deque<CleanupTask>> CLEANUP_TASKS =
            ThreadLocal.withInitial(ArrayDeque::new);

    @BeforeSuite(alwaysRun = true)
    public void suiteSetup() {
        LoggerUtils.info("===== Test Suite Started =====");
        ConfigReader.loadProperties();
        LoggerUtils.info("Environment: " + ConfigReader.getEnvironment());
    }

    /**
     * Opens the browser for this test.
     * Browser choice, first found wins:
     *   1. -Dbrowser=firefox on the command line
     *   2. <parameter name="browser" value="..."/> in the TestNG suite XML
     *   3. browser in config.properties
     */
    @BeforeMethod(alwaysRun = true)
    @Parameters({"browser"})
    public void setUp(@Optional("") String browserFromXml, Method method) {
        // test name in every log line of this thread (log4j2 pattern %X{test})
        ThreadContext.put("test", method.getName());
        LoggerUtils.info("Setting up test");
        WebDriver driver = DriverFactory.initializeDriver(resolveBrowser(browserFromXml));
        driver.get(ConfigReader.getProperty("url"));
        LoggerUtils.info("Navigated to: " + ConfigReader.getProperty("url"));
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        LoggerUtils.info("Tearing down test");
        runCleanupTasks();
        DriverFactory.quitDriver();
        ThreadContext.remove("test");
    }

    @AfterSuite(alwaysRun = true)
    public void suiteTearDown() {
        LoggerUtils.info("===== Test Suite Completed =====");
    }

    /**
     * Register how to delete data this test creates. Register right BEFORE the
     * step that creates it, so clean-up also runs when a later step fails.
     * Delete actions that look the data up (deleteXByName) do nothing when the
     * data was never created.
     * @param what   short description for the log, e.g. "employee 9123456789"
     * @param action the delete call
     */
    protected void cleanupAfterTest(String what, Consumer<OrangeHrmApi> action) {
        CLEANUP_TASKS.get().push(new CleanupTask(what, action));
    }

    /** API client that uses this test's logged-in browser */
    protected OrangeHrmApi api() {
        return new OrangeHrmApi(getDriver());
    }

    private void runCleanupTasks() {
        Deque<CleanupTask> tasks = CLEANUP_TASKS.get();
        if (tasks.isEmpty()) {
            return;
        }
        try {
            if (getDriver() == null) {
                LoggerUtils.warn("No browser, cannot clean up: " + tasks.size() + " item(s) left behind");
                return;
            }
            OrangeHrmApi api = api();
            while (!tasks.isEmpty()) {
                CleanupTask task = tasks.pop();
                try {
                    LoggerUtils.info("Cleaning up " + task.what);
                    task.action.accept(api);
                } catch (RuntimeException e) {
                    // never fail a test because of clean-up; leave a clear trace instead
                    LoggerUtils.warn("Clean-up failed for " + task.what + ": " + e.getMessage());
                }
            }
        } finally {
            tasks.clear();
        }
    }

    private static final class CleanupTask {
        private final String what;
        private final Consumer<OrangeHrmApi> action;

        private CleanupTask(String what, Consumer<OrangeHrmApi> action) {
            this.what = what;
            this.action = action;
        }
    }

    private String resolveBrowser(String browserFromXml) {
        String fromCommandLine = System.getProperty("browser");
        if (fromCommandLine != null && !fromCommandLine.trim().isEmpty()) {
            return fromCommandLine.trim();
        }
        if (browserFromXml != null && !browserFromXml.trim().isEmpty()) {
            return browserFromXml.trim();
        }
        return ConfigReader.getProperty("browser");
    }

    /**
     * Log in as the admin user of the current environment
     * (username from config, password from ORANGEHRM_ADMIN_PASSWORD)
     * @return the dashboard shown after login
     */
    protected DashboardPage loginAsAdmin() {
        LoginPage loginPage = new LoginPage(getDriver());
        return loginPage.login(ConfigReader.getProperty("valid.username"), ConfigReader.getAdminPassword());
    }

    /**
     * The browser of the current thread
     */
    protected WebDriver getDriver() {
        return DriverFactory.getDriver();
    }
}
