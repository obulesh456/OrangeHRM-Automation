package tests;

import base.BaseTest;
import base.TestGroups;
import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.RecruitmentPage;
import utils.TestDataUtils;

/**
 * Tests for Recruitment > Candidates
 */
@Feature("Recruitment")
public class RecruitmentTests extends BaseTest {

    @Severity(SeverityLevel.NORMAL)
    @Description("Admin can open the Recruitment page")
    @Test(groups = {TestGroups.REGRESSION}, priority = 1,
          description = "Verify Recruitment page is accessible")
    public void testRecruitmentPageAccess() {
        RecruitmentPage recruitmentPage = loginAsAdmin().navigateToRecruitment();

        Assert.assertTrue(recruitmentPage.isRecruitmentPageDisplayed(), "Recruitment page should be displayed");
        Assert.assertEquals(recruitmentPage.getRecruitmentTitle(), "Recruitment", "Recruitment title should match");
    }

    @Severity(SeverityLevel.NORMAL)
    @Description("Admin can add a new candidate")
    @Test(groups = {TestGroups.REGRESSION}, priority = 2,
          description = "Verify adding a new candidate")
    public void testAddCandidate() {
        RecruitmentPage recruitmentPage = loginAsAdmin().navigateToRecruitment();

        recruitmentPage.addCandidate("John", "", TestDataUtils.uniqueName("Doe"),
                TestDataUtils.uniqueEmail("john.doe"), "", "");
        // read the toast first: it fades while the candidate page opens
        boolean successShown = recruitmentPage.isSuccessMessageDisplayed();
        int candidateId = recruitmentPage.getSavedCandidateId();
        cleanupAfterTest("candidate " + candidateId, api -> api.deleteCandidate(candidateId));

        Assert.assertTrue(successShown, "Success message should be displayed after adding a candidate");
    }

    @Severity(SeverityLevel.NORMAL)
    @Description("Candidate with only required fields")
    @Test(groups = {TestGroups.REGRESSION}, priority = 3,
          description = "Verify adding a candidate with only the required fields")
    public void testAddCandidateMinimalDetails() {
        RecruitmentPage recruitmentPage = loginAsAdmin().navigateToRecruitment();

        recruitmentPage.addCandidate("Jane", null, TestDataUtils.uniqueName("Smith"),
                TestDataUtils.uniqueEmail("jane.smith"), null, null);
        // read the toast first: it fades while the candidate page opens
        boolean successShown = recruitmentPage.isSuccessMessageDisplayed();
        int candidateId = recruitmentPage.getSavedCandidateId();
        cleanupAfterTest("candidate " + candidateId, api -> api.deleteCandidate(candidateId));

        Assert.assertTrue(successShown, "Success message should be displayed after adding a candidate");
    }

    @Severity(SeverityLevel.CRITICAL)
    @Description("Candidates table is shown")
    @Test(groups = {TestGroups.SMOKE, TestGroups.REGRESSION}, priority = 4,
          description = "Verify candidates table is displayed")
    public void testCandidatesTableDisplay() {
        RecruitmentPage recruitmentPage = loginAsAdmin().navigateToRecruitment();

        Assert.assertTrue(recruitmentPage.isCandidatesTableDisplayed(),
                "Candidates table should be displayed on Recruitment page");
    }
}
