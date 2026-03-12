package com.osmankarabakla.automation.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

public class LeverPage extends BasePage {

    private static final String LEVER_DOMAIN = "lever.co";

    public LeverPage(WebDriver driver) {
        super(driver);
    }

    public boolean isLeverUrl() {
        String url = driver.getCurrentUrl();
        return url != null && url.contains(LEVER_DOMAIN);
    }

    public boolean hasPostingHeadline() {
        try {
            WebElement h = driver.findElement(By.cssSelector(".posting-headline h2, .posting-headline h1"));
            return h.isDisplayed() && !h.getText().trim().isEmpty();
        } catch (Exception e) {
            return false;
        }
    }

    public boolean hasApplyLink() {
        try {
            WebElement a = driver.findElement(By.cssSelector("a[href*='/apply']"));
            return a.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public boolean hasInsiderOneText() {
        try {
            String body = driver.findElement(By.tagName("body")).getText();
            return body.contains("Insider One");
        } catch (Exception e) {
            return false;
        }
    }

    public boolean hasJobTitleInHeadline(String expectedTitle) {
        try {
            WebElement h = driver.findElement(By.cssSelector(".posting-headline h2, .posting-headline h1, .posting-headline"));
            return h.isDisplayed() && h.getText().trim().contains(expectedTitle);
        } catch (Exception e) {
            return false;
        }
    }

    public boolean hasLocationOnPage(String locationFragment) {
        try {
            String body = driver.findElement(By.tagName("body")).getText();
            return body.contains(locationFragment);
        } catch (Exception e) {
            return false;
        }
    }

    public boolean hasDepartmentOnPage(String departmentFragment) {
        try {
            String body = driver.findElement(By.tagName("body")).getText();
            return body.contains(departmentFragment);
        } catch (Exception e) {
            return false;
        }
    }

    public boolean hasAboutUsInsiderOneText() {
        try {
            String body = driver.findElement(By.tagName("body")).getText();
            return body.contains("Insider One") && (body.contains("platform") || body.contains("About us"));
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isExpectedJobApplicationPage(String expectedTitle, String expectedLocation, String expectedDepartment) {
        if (!isLeverUrl()) return false;
        return hasJobTitleInHeadline(expectedTitle)
                && hasLocationOnPage(expectedLocation)
                && hasDepartmentOnPage(expectedDepartment)
                && hasInsiderOneText();
    }
}
