package pages;

import base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import utils.LoggerUtils;

import java.util.List;

/**
 * Page Object for the Login page
 */
public class LoginPage extends BasePage {

    private final By usernameField = By.name("username");
    private final By passwordField = By.name("password");
    private final By loginButton = By.cssSelector("button[type='submit']");
    private final By errorMessage = By.className("oxd-alert-content-text");
    private final By fieldErrorMessages = By.cssSelector("span.oxd-input-field-error-message");
    private final By loginLogo = By.className("orangehrm-login-branding");
    private final By loginTitle = By.className("orangehrm-login-title");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    /**
     * Log in and return the dashboard
     */
    public DashboardPage login(String username, String password) {
        LoggerUtils.info("Attempting login with username: " + username);
        enterUsername(username);
        enterPassword(password);
        clickLogin();
        return new DashboardPage(driver);
    }

    public void enterUsername(String username) {
        type(usernameField, username, "Username field");
    }

    public void enterPassword(String password) {
        typeSecret(passwordField, password, "Password field");
    }

    public void clickLogin() {
        click(loginButton, "Login button");
    }

    /** Error shown for wrong credentials, e.g. "Invalid credentials" */
    public String getErrorMessage() {
        return getText(errorMessage, "Error message");
    }

    /** Inline validation messages shown under empty fields, e.g. "Required" */
    public List<String> getFieldErrorMessages() {
        List<String> messages = getTexts(fieldErrorMessages);
        LoggerUtils.info("Field error messages: " + messages);
        return messages;
    }

    public boolean isLoginPageDisplayed() {
        return isDisplayed(loginLogo, "Login logo");
    }

    public String getLoginTitle() {
        return getText(loginTitle, "Login title");
    }

    /** True if username, password, login button and logo are all shown */
    public boolean areLoginPageElementsDisplayed() {
        boolean usernamePresent = isDisplayed(usernameField, "Username field");
        boolean passwordPresent = isDisplayed(passwordField, "Password field");
        boolean loginButtonPresent = isDisplayed(loginButton, "Login button");
        boolean logoPresent = isDisplayed(loginLogo, "Login logo");
        return usernamePresent && passwordPresent && loginButtonPresent && logoPresent;
    }
}
