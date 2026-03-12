package com.osmankarabakla.automation.pages;

import com.osmankarabakla.automation.utils.WaitUtils;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.PageFactory;

public abstract class BasePage {

    protected final WebDriver driver;
    protected final WaitUtils waitUtils;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.waitUtils = new WaitUtils(driver);
        PageFactory.initElements(driver, this);
    }

    protected void click(WebElement element) {
        waitUtils.waitForElementToBeClickable(element);
        element.click();
    }

    protected boolean isDisplayed(WebElement element) {
        try {
            waitUtils.waitForElementToBeVisible(element);
            return element.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    protected void waitForPageLoad() {
        waitUtils.waitForPageLoad();
    }
}
