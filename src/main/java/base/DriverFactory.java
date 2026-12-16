package base;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.Capabilities;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.remote.RemoteWebDriver;
import utils.ConfigReader;
import utils.LoggerUtils;

import java.net.MalformedURLException;
import java.net.URI;
import java.time.Duration;

/**
 * Factory class for WebDriver initialization
 * Supports Chrome, Firefox, and Edge browsers
 * Runs locally by default, or on Selenium Grid with -Dgrid=true
 */
public class DriverFactory {

    private static ThreadLocal<WebDriver> driver = new ThreadLocal<>();

    /**
     * Initialize WebDriver with the browser from config (or -Dbrowser)
     * @return WebDriver instance
     */
    public static WebDriver initializeDriver() {
        return initializeDriver(ConfigReader.getProperty("browser"));
    }

    /**
     * Initialize WebDriver for the given browser: chrome, firefox or edge
     * @param browser browser name (from testng.xml @Parameters, -Dbrowser or config)
     * @return WebDriver instance
     */
    public static WebDriver initializeDriver(String browser) {
        boolean headless = Boolean.parseBoolean(ConfigReader.getProperty("headless"));

        // NEW: run on Selenium Grid only when -Dgrid=true is given
        boolean useGrid = Boolean.parseBoolean(System.getProperty("grid", "false"));
        String gridUrl = System.getProperty("gridUrl", "http://localhost:4444");

        LoggerUtils.info("Initializing " + browser + " driver"
                + (useGrid ? " on Selenium Grid: " + gridUrl : " locally"));

        switch (browser.toLowerCase()) {
            case "chrome":
                ChromeOptions chromeOptions = new ChromeOptions();
                if (headless) {
                    chromeOptions.addArguments("--headless=new");
                    chromeOptions.addArguments("--no-sandbox");
                    chromeOptions.addArguments("--disable-dev-shm-usage");
                }
                chromeOptions.addArguments("--start-maximized");
                chromeOptions.addArguments("--disable-notifications");
                chromeOptions.addArguments("--disable-popup-blocking");
                chromeOptions.addArguments("--disable-gpu");
                chromeOptions.addArguments("--window-size=1920,1080");

                if (useGrid) {
                    driver.set(createRemoteDriver(gridUrl, chromeOptions));
                } else {
                    WebDriverManager.chromedriver().setup();
                    driver.set(new ChromeDriver(chromeOptions));
                }
                break;

            case "firefox":
                FirefoxOptions firefoxOptions = new FirefoxOptions();
                if (headless) {
                    firefoxOptions.addArguments("--headless");
                }

                if (useGrid) {
                    driver.set(createRemoteDriver(gridUrl, firefoxOptions));
                } else {
                    WebDriverManager.firefoxdriver().setup();
                    driver.set(new FirefoxDriver(firefoxOptions));
                }
                break;

            case "edge":
                EdgeOptions edgeOptions = new EdgeOptions();
                if (headless) {
                    edgeOptions.addArguments("--headless");
                }

                if (useGrid) {
                    driver.set(createRemoteDriver(gridUrl, edgeOptions));
                } else {
                    WebDriverManager.edgedriver().setup();
                    driver.set(new EdgeDriver(edgeOptions));
                }
                break;

            default:
                throw new IllegalArgumentException("Browser not supported: " + browser);
        }

        // No implicit wait: the framework uses explicit waits only (BasePage).
        // Mixing implicit and explicit waits gives unpredictable timeouts.
        // Page-load timeout: a page that never finishes loading fails the test
        // instead of hanging the run.
        getDriver().manage().timeouts().pageLoadTimeout(
                Duration.ofSeconds(Long.parseLong(ConfigReader.getProperty("page.load.timeout"))));
        if (headless) {
            // maximize() has no real screen in headless mode and shrinks the window
            // (about 780px wide), which switches OrangeHRM to its mobile layout
            getDriver().manage().window().setSize(new Dimension(1920, 1080));
        } else {
            getDriver().manage().window().maximize();
        }
        LoggerUtils.info("Browser window size: " + getDriver().manage().window().getSize());

        LoggerUtils.info(browser + " driver initialized successfully");
        return getDriver();
    }

    /**
     * NEW: Create a browser session on Selenium Grid
     * @param gridUrl address of the Grid hub, for example http://localhost:4444
     * @param options browser options (Chrome, Firefox or Edge)
     * @return RemoteWebDriver connected to the Grid
     */
    private static WebDriver createRemoteDriver(String gridUrl, Capabilities options) {
        try {
            return new RemoteWebDriver(URI.create(gridUrl).toURL(), options);
        } catch (MalformedURLException e) {
            throw new IllegalArgumentException("Invalid Grid URL: " + gridUrl, e);
        }
    }

    /**
     * Get the current WebDriver instance
     * @return WebDriver
     */
    public static WebDriver getDriver() {
        return driver.get();
    }

    /**
     * Quit the WebDriver and clean up
     */
    public static void quitDriver() {
        if (driver.get() != null) {
            LoggerUtils.info("Quitting driver");
            try {
                driver.get().quit();
            } finally {
                // always free this thread's slot, even if quit() fails
                driver.remove();
            }
        }
    }
}