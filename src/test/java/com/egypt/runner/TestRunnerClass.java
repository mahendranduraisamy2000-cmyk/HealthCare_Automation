package com.egypt.runner;

import org.testng.annotations.DataProvider;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;

@CucumberOptions(features = "src/test/resources/Feature", glue = { "com.egypt.step", "com.egypt.hooks" },

//<<<<<<< HEAD
        tags = "@TC01 or @TC02 or @TC03 or @TC04 or @TC05 or @TC06 or @TC07 or @TC08 or @TC09 or @TC10 or @TC11 or @TC12 or @TC13 or @TC14 or @TC15 or @TC16 or @TC17 or @TC18 or @TC19 or @OfficeLocation or @OfficeStaff or @PhysicianWorkingHours or @BumpOut or @ClaimICD10 or @PatientRegistration or @ClaimForDayICD10 or @SearchPatient or @ModifyPractice or @ScheduleAppointment or @PatientQuestionnaire or @SearchPatientQuestionnaire or @Physician or @SearchPractice or @ModifyPracticeProfile or @SearchAuthorization or @Copay",
//=======
//    tags = "@TC02",
//>>>>>>> branch 'HealthCare_QA' of https://github.com/mahendranduraisamy2000-cmyk/HealthCare_Automation.git

        plugin = {
                "pretty",
                "html:target/cucumber-reports/cucumber-pretty.html",
                "json:target/cucumber-reports/cucumber-report.json",
                "rerun:target/failed_scenarios.txt",
                "io.qameta.allure.cucumber7jvm.AllureCucumber7Jvm"
        },

        monochrome = true)

public class TestRunnerClass extends AbstractTestNGCucumberTests {

        @Override
        @DataProvider(parallel = true)
        public Object[][] scenarios() {
                return super.scenarios();
        }
}
