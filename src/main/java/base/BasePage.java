package base;

import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import utils.ConfigReader;
import utils.LoggerUtils;

import java.time.Duration;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Base class for all page objects.
 *
 * Page style used in this framework:
 *   - locators are private final By fields (no Selenium page factory)
 *   - pages call the helpers below, which all use explicit waits
 *   - no implicit wait and no Thread.sleep anywhere
 */
public abstract class BasePage {

    /** Module title in the top bar (Dashboard, Admin, PIM, Recruitment ...) */
    protected static final By PAGE_HEADER = By.cssSelector("h6.oxd-topbar-header-breadcrumb-module");
    private static final By FORM_LOADER = By.cssSelector(".oxd-form-loader");
    private static final By FIRST_LIST_OPTION = By.xpath("//div[@role='listbox']//div[@role='option'][1]");

    protected final WebDriver driver;
    protected final WebDriverWait wait;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver,
                Duration.ofSeconds(Long.parseLong(ConfigReader.getProperty("timeout"))));
    }

    // ---------- waits ----------

    protected WebElement waitForVisible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    protected WebElement waitForClickable(By locator) {
        return wait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    /** Wait for the page URL to contain the given text (page navigation finished) */
    protected void waitForUrlContains(String urlPart) {
        wait.until(ExpectedConditions.urlContains(urlPart));
    }

    /** Wait for OrangeHRM's form loading spinner to go away, so clicks are not blocked by it */
    protected void waitForFormLoaderToDisappear() {
        wait.until(ExpectedConditions.invisibilityOfElementLocated(FORM_LOADER));
    }

    // ---------- actions ----------

    /**
     * Click an element once it is clickable. If another element (overlay, toast)
     * covers it, fall back to a JavaScript click and log a warning.
     * If the page re-renders the element before the click (stale element),
     * find it again and retry, up to 3 tries.
     */
    protected void click(By locator, String elementName) {
        final int maxTries = 3;
        for (int attempt = 1; ; attempt++) {
            try {
                clickOnce(locator, elementName);
                LoggerUtils.info("Clicked on: " + elementName);
                return;
            } catch (StaleElementReferenceException e) {
                if (attempt == maxTries) {
                    throw e;
                }
                LoggerUtils.warn(elementName + " was re-rendered before the click, retrying (" + attempt + ")");
            }
        }
    }

    private void clickOnce(By locator, String elementName) {
        WebElement element = waitForVisible(locator);
        scrollIntoView(element);
        element = waitForClickable(locator);
        try {
            element.click();
        } catch (ElementClickInterceptedException e) {
            LoggerUtils.warn("Normal click on " + elementName + " was intercepted, using JavaScript click");
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
        }
    }

    /** Type text into a field (logged) */
    protected void type(By locator, String text, String elementName) {
        enterText(locator, text);
        LoggerUtils.info("Typed '" + text + "' into: " + elementName);
    }

    /** Type a secret (password) into a field. The value is masked in the logs. */
    protected void typeSecret(By locator, String text, String elementName) {
        enterText(locator, text);
        LoggerUtils.info("Typed '" + mask(text) + "' into: " + elementName);
    }

    /**
     * Empty a field. OrangeHRM (Vue) can put a pre-filled value back after
     * WebElement.clear(), e.g. the auto Employee Id; then select all and delete with the keyboard.
     */
    private void clearField(WebElement element) {
        element.clear();
        String value = element.getAttribute("value");
        if (value != null && !value.isEmpty()) {
            element.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        }
    }

    /**
     * Clear and type, retrying if the page re-renders the field (stale element)
     */
    private void enterText(By locator, String text) {
        wait.until(d -> {
            try {
                WebElement element = d.findElement(locator);
                if (!element.isDisplayed()) {
                    return false;
                }
                scrollIntoView(element);
                clearField(element);
                element.sendKeys(text);
                return true;
            } catch (StaleElementReferenceException | NoSuchElementException e) {
                return false;
            }
        });
    }

    protected String getText(By locator, String elementName) {
        String text = waitForVisible(locator).getText().trim();
        LoggerUtils.info("Got text '" + text + "' from: " + elementName);
        return text;
    }

    /** Texts of all elements that match the locator (waits for the first one) */
    protected List<String> getTexts(By locator) {
        waitForVisible(locator);
        return driver.findElements(locator).stream()
                .map(e -> e.getText().trim())
                .collect(Collectors.toList());
    }

    /**
     * True if the element becomes visible within the timeout.
     * Only a timeout means "not displayed"; any other error is a real problem and is thrown.
     */
    protected boolean isDisplayed(By locator, String elementName) {
        try {
            waitForVisible(locator);
            LoggerUtils.info(elementName + " is displayed");
            return true;
        } catch (TimeoutException e) {
            LoggerUtils.info(elementName + " is not displayed");
            return false;
        }
    }

    /** True if the element is visible right now (no waiting) */
    protected boolean isVisibleNow(By locator) {
        try {
            List<WebElement> found = driver.findElements(locator);
            return !found.isEmpty() && found.get(0).isDisplayed();
        } catch (StaleElementReferenceException e) {
            return false;
        }
    }

    protected void scrollIntoView(WebElement element) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", element);
    }

    /** Click an option with the given text in an open dropdown list */
    protected void selectListOption(String optionText) {
        click(By.xpath("//div[@role='listbox']//div[@role='option'][normalize-space()='" + optionText + "']"),
                "Option: " + optionText);
    }

    /**
     * Click the first option of an open autocomplete/dropdown list.
     * Waits until the list has real results (not the "Searching...." placeholder).
     */
    protected void clickFirstListOption() {
        WebElement option = wait.until(d -> {
            try {
                WebElement el = d.findElement(FIRST_LIST_OPTION);
                String text = el.getText().trim();
                return (el.isDisplayed() && !text.isEmpty() && !text.startsWith("Searching")) ? el : null;
            } catch (NoSuchElementException | StaleElementReferenceException e) {
                return null;
            }
        });
        String text = option.getText().trim();
        option.click();
        LoggerUtils.info("Selected first list option: " + text);
    }

    // ---------- page info ----------

    /** Module title shown in the top bar, e.g. "Dashboard" or "Admin" */
    public String getHeaderText() {
        return getText(PAGE_HEADER, "Page header");
    }

    public String getPageTitle() {
        String title = driver.getTitle();
        LoggerUtils.info("Page title: " + title);
        return title;
    }

    public String getCurrentUrl() {
        String url = driver.getCurrentUrl();
        LoggerUtils.info("Current URL: " + url);
        return url;
    }

    /**
     * Mask a secret for logging: always "********", or "" when the value is empty
     * (so logs still show when an empty password was typed, without showing its length)
     */
    protected static String mask(String secret) {
        return (secret == null || secret.isEmpty()) ? "" : "********";
    }
}
