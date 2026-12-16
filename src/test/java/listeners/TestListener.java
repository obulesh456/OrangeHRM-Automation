package listeners;

import base.DriverFactory;
import io.qameta.allure.Allure;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;
import utils.ConfigReader;
import utils.LoggerUtils;
import utils.ScreenshotUtils;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

/**
 * TestNG listener for logging and reporting.
 *
 * Report entries are created here and by Allure's own TestNG listener
 * (allure-testng), so test methods contain no reporting code:
 *  - every test becomes an Allure test case automatically
 *  - on failure this listener attaches a screenshot to the Allure test case
 *    and saves a copy in screenshots/
 *  - at the start it writes environment info (env, url, browser) for the Allure report
 */
public class TestListener implements ITestListener {

    private static final String ALLURE_RESULTS_DIR = "target/allure-results";

    @Override
    public void onStart(ITestContext context) {
        LoggerUtils.info("Test Suite Started: " + context.getName());
        writeAllureEnvironment(context);
    }

    @Override
    public void onTestStart(ITestResult result) {
        LoggerUtils.info("Test Started: " + result.getMethod().getMethodName());
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        LoggerUtils.info("Test PASSED: " + result.getMethod().getMethodName());
    }

    @Override
    public void onTestFailure(ITestResult result) {
        String testName = result.getMethod().getMethodName();
        LoggerUtils.error("Test FAILED: " + testName, result.getThrowable());

        WebDriver driver = DriverFactory.getDriver();
        if (driver == null) {
            LoggerUtils.warn("No browser for " + testName + ", so no screenshot");
            return;
        }
        attachScreenshotToAllure(driver, testName);
        ScreenshotUtils.captureScreenshot(driver, testName);
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        // A test that will be retried is reported as skipped first
        LoggerUtils.warn("Test SKIPPED: " + result.getMethod().getMethodName()
                + (result.getThrowable() == null ? "" : " - " + result.getThrowable().getMessage()));
    }

    @Override
    public void onFinish(ITestContext context) {
        LoggerUtils.info("Test Suite Finished: " + context.getName()
                + " | Passed: " + context.getPassedTests().size()
                + " | Failed: " + context.getFailedTests().size()
                + " | Skipped: " + context.getSkippedTests().size());
    }

    private void attachScreenshotToAllure(WebDriver driver, String testName) {
        try {
            byte[] screenshot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
            Allure.addAttachment("Screenshot on failure - " + testName, "image/png",
                    new ByteArrayInputStream(screenshot), "png");
        } catch (WebDriverException e) {
            // the browser may already be gone; the test failure itself is still reported
            LoggerUtils.error("Could not take screenshot for Allure: " + e.getMessage(), e);
        }
    }

    /**
     * Allure shows target/allure-results/environment.properties on the report overview
     */
    private void writeAllureEnvironment(ITestContext context) {
        Properties env = new Properties();
        env.setProperty("Environment", ConfigReader.getEnvironment());
        env.setProperty("URL", ConfigReader.getProperty("url"));
        String browser = System.getProperty("browser",
                context.getCurrentXmlTest().getParameter("browser") != null
                        ? context.getCurrentXmlTest().getParameter("browser")
                        : ConfigReader.getProperty("browser"));
        env.setProperty("Browser", browser);
        env.setProperty("Headless", ConfigReader.getProperty("headless"));
        env.setProperty("Java", System.getProperty("java.version"));
        env.setProperty("OS", System.getProperty("os.name"));

        Path dir = Paths.get(ALLURE_RESULTS_DIR);
        try {
            Files.createDirectories(dir);
            try (OutputStream out = Files.newOutputStream(dir.resolve("environment.properties"))) {
                env.store(out, "Allure environment");
            }
        } catch (IOException e) {
            LoggerUtils.error("Could not write Allure environment.properties: " + e.getMessage(), e);
        }
    }
}
