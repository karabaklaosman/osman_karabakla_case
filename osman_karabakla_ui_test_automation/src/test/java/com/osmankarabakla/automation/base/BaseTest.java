package com.osmankarabakla.automation.base;

import com.osmankarabakla.automation.config.ConfigReader;
import com.osmankarabakla.automation.utils.DriverFactory;
import com.osmankarabakla.automation.utils.ScreenshotUtils;
import io.qameta.allure.Allure;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Listeners;

import java.io.ByteArrayInputStream;

@Listeners(io.qameta.allure.testng.AllureTestNg.class)
public abstract class BaseTest {

    protected WebDriver driver;

    @BeforeMethod
    public void setUp() {
        String browser = ConfigReader.getProperty("default.browser", "chrome");
        driver = DriverFactory.createDriver(browser);
        driver.manage().window().maximize();
    }

    @AfterMethod
    public void tearDown(ITestResult result) {
        if (result.getStatus() == ITestResult.FAILURE && driver != null) {
            ScreenshotUtils.takeScreenshot(driver, result.getName());
            byte[] screenshot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
            Allure.addAttachment("Screenshot on failure", "image/png",
                    new ByteArrayInputStream(screenshot), ".png");
        }
        if (driver != null) {
            driver.quit();
        }
    }
}
