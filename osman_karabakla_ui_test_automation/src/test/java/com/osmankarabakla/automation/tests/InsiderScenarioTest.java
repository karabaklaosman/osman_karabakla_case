package com.osmankarabakla.automation.tests;

import com.osmankarabakla.automation.base.BaseTest;
import com.osmankarabakla.automation.config.ConfigReader;
import com.osmankarabakla.automation.pages.HomePage;
import com.osmankarabakla.automation.pages.LeverPage;
import com.osmankarabakla.automation.pages.QACareersPage;
import io.qameta.allure.Description;
import org.testng.annotations.Test;
import static org.assertj.core.api.Assertions.assertThat;

public class InsiderScenarioTest extends BaseTest {

    private static final String LOCATION_ISTANBUL = ConfigReader.getProperty("filter.location.istanbul", "Istanbul, Turkey");
    private static final String DEPARTMENT_QA = ConfigReader.getProperty("filter.department.qa", "Quality Assurance");
    private static final String TARGET_JOB_TITLE = "Software Quality Assurance Engineer (Remote)";
    private static final String TARGET_JOB_LOCATION = "Istanbul, Turkiye";

    @Test
    @Description("Home -> QA careers -> See all QA jobs -> filter Location Istanbul & Department QA -> verify list contains target job -> Apply -> assert Lever job page")
    public void testInsiderScenario() {
        HomePage homePage = new HomePage(driver);
        homePage.openHomePage();
        assertThat(homePage.isHomePageOpened()).as("Insider home page is opened").isTrue();
        assertThat(homePage.areMainBlocksLoaded()).as("All main blocks are loaded").isTrue();

        QACareersPage qaCareersPage = new QACareersPage(driver);
        qaCareersPage.openQACareersPage();
        qaCareersPage.clickSeeAllQAJobs();
        qaCareersPage.filterByLocation(LOCATION_ISTANBUL);
        assertThat(qaCareersPage.isLocationFilterApplied())
                .as("Location filter applied (URL contains location=Istanbul)")
                .isTrue();

        qaCareersPage.filterByDepartment(DEPARTMENT_QA);
        assertThat(qaCareersPage.isJobsListPresent()).as("Jobs list present after filtering").isTrue();

        qaCareersPage.clickApplyForJob(TARGET_JOB_TITLE, TARGET_JOB_LOCATION);
        LeverPage leverPage = new LeverPage(driver);
        assertThat(leverPage.isLeverUrl()).as("Redirects to Lever").isTrue();
        assertThat(leverPage.isExpectedJobApplicationPage(TARGET_JOB_TITLE, TARGET_JOB_LOCATION, DEPARTMENT_QA))
                .as("Lever page shows correct job: title, location Istanbul Turkiye, department Quality Assurance")
                .isTrue();
        assertThat(leverPage.hasAboutUsInsiderOneText())
                .as("Lever page contains Insider One / About us (correct company)")
                .isTrue();
        assertThat(leverPage.hasPostingHeadline() || leverPage.hasApplyLink())
                .as("Lever page shows job posting (headline or Apply link)")
                .isTrue();
    }

}
