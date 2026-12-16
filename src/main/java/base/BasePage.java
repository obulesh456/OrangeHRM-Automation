package base;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import utils.ConfigReader;
import utils.LoggerUtils;

import java.time.Duration;

/**
 * Base Page class with common web element operations
 * All Page Object classes should extend this class
 */
public class BasePage {
    
    protected WebDriver driver;
    protected WebDriverWait wait;
    
    public BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, 
            Duration.ofSeconds(Long.parseLong(ConfigReader.getProperty("timeout"))));
        PageFactory.initElements(driver, this);
    }

    
    /**
     * Wait for element to be visible
     */
    protected void waitForElementVisible(WebElement element) {
        wait.until(ExpectedConditions.visibilityOf(element));
    }
    
    /**
     * Wait for element to be clickable
     */
    protected void waitForElementClickable(WebElement element) {
        wait.until(ExpectedConditions.elementToBeClickable(element));
    }

    /**
     * Wait for an element found by locator to be visible
     */
    protected WebElement waitForVisible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    /**
     * Wait for the page URL to contain the given text (page navigation finished)
     */
    protected void waitForUrlContains(String urlPart) {
        wait.until(ExpectedConditions.urlContains(urlPart));
    }

    /**
     * Wait for OrangeHRM's form loading spinner to go away, so clicks are not blocked by it
     */
    protected void waitForFormLoaderToDisappear() {
        wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector(".oxd-form-loader")));
    }

    /**
     * Click on element found by locator, once it is clickable
     */
    protected void click(By locator, String elementName) {
        wait.until(ExpectedConditions.elementToBeClickable(locator)).click();
        LoggerUtils.info("Clicked on: " + elementName);
    }

    /**
     * Click the first option of an open autocomplete/dropdown list.
     * Waits until the list has real results (not the "Searching...." placeholder).
     */
    protected void clickFirstListOption() {
        By firstOption = By.xpath("//div[@role='listbox']//div[@role='option'][1]");
        WebElement option = wait.until(d -> {
            try {
                WebElement el = d.findElement(firstOption);
                String text = el.getText().trim();
                return (el.isDisplayed() && !text.isEmpty() && !text.startsWith("Searching")) ? el : null;
            } catch (org.openqa.selenium.NoSuchElementException
                     | org.openqa.selenium.StaleElementReferenceException e) {
                return null;
            }
        });
        String text = option.getText().trim();
        option.click();
        LoggerUtils.info("Selected first list option: " + text);
    }
    
    /**
     * Click on element
     */
    protected void click(WebElement element, String elementName) {
        waitForElementClickable(element);
        element.click();
        LoggerUtils.info("Clicked on: " + elementName);
    }
    
    /**
     * Type text into element
     */
    protected void type(WebElement element, String text, String elementName) {
        waitForElementVisible(element);
        element.clear();
        element.sendKeys(text);
        LoggerUtils.info("Typed '" + text + "' into: " + elementName);
    }

    /**
     * Type a secret (password) into element. The value is masked in the logs.
     */
    protected void typeSecret(WebElement element, String text, String elementName) {
        waitForElementVisible(element);
        element.clear();
        element.sendKeys(text);
        LoggerUtils.info("Typed '" + mask(text) + "' into: " + elementName);
    }

    /**
     * Mask a secret for logging: always "********", or "" when the value is empty
     * (so logs still show when an empty password was typed, without showing its length)
     */
    protected static String mask(String secret) {
        return (secret == null || secret.isEmpty()) ? "" : "********";
    }
    
    /**
     * Get text from element
     */
    protected String getText(WebElement element, String elementName) {
        waitForElementVisible(element);
        String text = element.getText();
        LoggerUtils.info("Got text '" + text + "' from: " + elementName);
        return text;
    }
    
    /**
     * Check if element is displayed
     */
    protected boolean isDisplayed(WebElement element, String elementName) {
        try {
            waitForElementVisible(element);
            boolean displayed = element.isDisplayed();
            LoggerUtils.info(elementName + " is displayed: " + displayed);
            return displayed;
        } catch (Exception e) {
            LoggerUtils.error(elementName + " is not displayed");
            return false;
        }
    }
    
    /**
     * Get page title
     */
    public String getPageTitle() {
        String title = driver.getTitle();
        LoggerUtils.info("Page title: " + title);
        return title;
    }
    
    /**
     * Get current URL
     */
    public String getCurrentUrl() {
        String url = driver.getCurrentUrl();
        LoggerUtils.info("Current URL: " + url);
        return url;
    }
}
