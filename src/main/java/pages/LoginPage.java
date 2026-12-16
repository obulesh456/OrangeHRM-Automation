package pages;

import base.BasePage;
import io.qameta.allure.Param;
import io.qameta.allure.Step;
import io.qameta.allure.model.Parameter;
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
    @Step("Log in as {username}")
    public DashboardPage login(String username, @Param(name = "password", mode = Parameter.Mode.MASKED) String password) {
        LoggerUtils.info("Attempting login with username: " + username);
        enterUsername(username);
        enterPassword(password);
        clickLogin();
        return new DashboardPage(driver);
    }

    @Step("Enter username {username}")
    public void enterUsername(String username) {
        type(usernameField, username, "Username field");
    }

    @Step("Enter password")
    public void enterPassword(@Param(name = "password", mode = Parameter.Mode.MASKED) String password) {
        typeSecret(passwordField, password, "Password field");
    }

    @Step("Click Login")
    public void clickLogin() {
        click(loginButton, "Login button");
    }

    /** Error shown for wrong credentials, e.g. "Invalid credentials" */
    @Step("Read login error message")
    public String getErrorMessage() {
        return getText(errorMessage, "Error message");
    }

    /** Inline validation messages shown under empty fields, e.g. "Required" */
    @Step("Read field validation messages")
    public List<String> getFieldErrorMessages() {
        List<String> messages = getTexts(fieldErrorMessages);
        LoggerUtils.info("Field error messages: " + messages);
        return messages;
    }

    @Step("Check login page is displayed")
    public boolean isLoginPageDisplayed() {
        return isDisplayed(loginLogo, "Login logo");
    }

    public String getLoginTitle() {
        return getText(loginTitle, "Login title");
    }

    /** True if username, password, login button and logo are all shown */
    @Step("Check login page elements are displayed")
    public boolean areLoginPageElementsDisplayed() {
        boolean usernamePresent = isDisplayed(usernameField, "Username field");
        boolean passwordPresent = isDisplayed(passwordField, "Password field");
        boolean loginButtonPresent = isDisplayed(loginButton, "Login button");
        boolean logoPresent = isDisplayed(loginLogo, "Login logo");
        return usernamePresent && passwordPresent && loginButtonPresent && logoPresent;
    }
}
