package pages;

import base.BasePage;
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

    public String getDashboardTitle() {
        return getHeaderText();
    }

    public boolean isDashboardDisplayed() {
        return isDisplayed(PAGE_HEADER, "Dashboard header");
    }

    public AdminPage navigateToAdmin() {
        click(adminMenu, "Admin menu");
        return new AdminPage(driver);
    }

    public PIMPage navigateToPIM() {
        click(pimMenu, "PIM menu");
        return new PIMPage(driver);
    }

    public RecruitmentPage navigateToRecruitment() {
        click(recruitmentMenu, "Recruitment menu");
        return new RecruitmentPage(driver);
    }

    public void navigateToLeave() {
        click(leaveMenu, "Leave menu");
    }

    public void navigateToMyInfo() {
        click(myInfoMenu, "My Info menu");
    }

    public LoginPage logout() {
        LoggerUtils.info("Logging out");
        click(userDropdown, "User dropdown");
        click(logoutLink, "Logout link");
        return new LoginPage(driver);
    }

    public String getLoggedInUsername() {
        return getText(userDropdown, "User dropdown");
    }

    /** True if the Admin, PIM, Leave, Time and Recruitment menus are all shown */
    public boolean areMainMenusDisplayed() {
        boolean admin = isDisplayed(adminMenu, "Admin menu");
        boolean pim = isDisplayed(pimMenu, "PIM menu");
        boolean leave = isDisplayed(leaveMenu, "Leave menu");
        boolean time = isDisplayed(timeMenu, "Time menu");
        boolean recruitment = isDisplayed(recruitmentMenu, "Recruitment menu");
        return admin && pim && leave && time && recruitment;
    }
}
