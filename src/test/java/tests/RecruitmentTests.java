package tests;

import base.BaseTest;
import base.TestGroups;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.RecruitmentPage;
import utils.ExtentReportManager;

/**
 * Tests for Recruitment > Candidates
 */
public class RecruitmentTests extends BaseTest {

    @Test(groups = {TestGroups.REGRESSION}, priority = 1,
          description = "Verify Recruitment page is accessible")
    public void testRecruitmentPageAccess() {
        ExtentReportManager.createTest("Recruitment Page Access Test", "Admin can open the Recruitment page");

        RecruitmentPage recruitmentPage = loginAsAdmin().navigateToRecruitment();

        Assert.assertTrue(recruitmentPage.isRecruitmentPageDisplayed(), "Recruitment page should be displayed");
        Assert.assertEquals(recruitmentPage.getRecruitmentTitle(), "Recruitment", "Recruitment title should match");
    }

    @Test(groups = {TestGroups.REGRESSION}, priority = 2,
          description = "Verify adding a new candidate")
    public void testAddCandidate() {
        ExtentReportManager.createTest("Add Candidate Test", "Admin can add a new candidate");

        RecruitmentPage recruitmentPage = loginAsAdmin().navigateToRecruitment();

        long id = System.currentTimeMillis();
        recruitmentPage.addCandidate("John", "", "Doe" + id, "john.doe" + id + "@test.com", "", "");

        Assert.assertTrue(recruitmentPage.isSuccessMessageDisplayed(),
                "Success message should be displayed after adding a candidate");
    }

    @Test(groups = {TestGroups.REGRESSION}, priority = 3,
          description = "Verify adding a candidate with only the required fields")
    public void testAddCandidateMinimalDetails() {
        ExtentReportManager.createTest("Add Candidate Minimal Details Test", "Candidate with only required fields");

        RecruitmentPage recruitmentPage = loginAsAdmin().navigateToRecruitment();

        long id = System.currentTimeMillis();
        recruitmentPage.addCandidate("Jane", null, "Smith" + id, "jane.smith" + id + "@test.com", null, null);

        Assert.assertTrue(recruitmentPage.isSuccessMessageDisplayed(),
                "Success message should be displayed after adding a candidate");
    }

    @Test(groups = {TestGroups.SMOKE, TestGroups.REGRESSION}, priority = 4,
          description = "Verify candidates table is displayed")
    public void testCandidatesTableDisplay() {
        ExtentReportManager.createTest("Candidates Table Display Test", "Candidates table is shown");

        RecruitmentPage recruitmentPage = loginAsAdmin().navigateToRecruitment();

        Assert.assertTrue(recruitmentPage.isCandidatesTableDisplayed(),
                "Candidates table should be displayed on Recruitment page");
    }
}
