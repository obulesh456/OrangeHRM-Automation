package pages;

import base.BasePage;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import utils.LoggerUtils;

/**
 * Page Object for the Dashboard page (and the main menu / user menu shown on every page)
 */
public class DashboardPage extends BasePage {

    private final By userDropdown = By.className("oxd-userdropdown-name");
    private final By logoutLink = By.linkText("Logout");
    private final By adminMenu = By.linkText("Admin");
    private final By pimMenu = By.linkText("PIM");
    private final By leaveMenu = By.linkText("Leave");
    private final By timeMenu = By.linkText("Time");
    private final By recruitmentMenu = By.linkText("Recruitment");
    private final By myInfoMenu = By.linkText("My Info");

    public DashboardPage(WebDriver driver) {
        super(driver);
    }

    @Step("Read dashboard title")
    public String getDashboardTitle() {
        return getHeaderText();
    }

    @Step("Check dashboard is displayed")
    public boolean isDashboardDisplayed() {
        return isDisplayed(PAGE_HEADER, "Dashboard header");
    }

    @Step("Open Admin module")
    public AdminPage navigateToAdmin() {
        click(adminMenu, "Admin menu");
        return new AdminPage(driver);
    }

    @Step("Open PIM module")
    public PIMPage navigateToPIM() {
        click(pimMenu, "PIM menu");
        return new PIMPage(driver);
    }

    @Step("Open Recruitment module")
    public RecruitmentPage navigateToRecruitment() {
        click(recruitmentMenu, "Recruitment menu");
        return new RecruitmentPage(driver);
    }

    @Step("Open Leave module")
    public void navigateToLeave() {
        click(leaveMenu, "Leave menu");
    }

    @Step("Open My Info")
    public void navigateToMyInfo() {
        click(myInfoMenu, "My Info menu");
    }

    @Step("Log out")
    public LoginPage logout() {
        LoggerUtils.info("Logging out");
        click(userDropdown, "User dropdown");
        click(logoutLink, "Logout link");
        return new LoginPage(driver);
    }

    @Step("Read logged-in user name")
    public String getLoggedInUsername() {
        return getText(userDropdown, "User dropdown");
    }

    /** True if the Admin, PIM, Leave, Time and Recruitment menus are all shown */
    @Step("Check main menu items are displayed")
    public boolean areMainMenusDisplayed() {
        boolean admin = isDisplayed(adminMenu, "Admin menu");
        boolean pim = isDisplayed(pimMenu, "PIM menu");
        boolean leave = isDisplayed(leaveMenu, "Leave menu");
        boolean time = isDisplayed(timeMenu, "Time menu");
        boolean recruitment = isDisplayed(recruitmentMenu, "Recruitment menu");
        return admin && pim && leave && time && recruitment;
    }
}
