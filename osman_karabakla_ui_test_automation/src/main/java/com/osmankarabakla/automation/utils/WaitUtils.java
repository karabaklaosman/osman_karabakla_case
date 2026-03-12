package com.osmankarabakla.automation.utils;

import com.osmankarabakla.automation.config.ConfigReader;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/**
 * Reusable explicit wait helpers for page interactions.
 */
public class WaitUtils {

    private final WebDriverWait wait;

    public WaitUtils(WebDriver driver) {
        int timeout = Integer.parseInt(
                ConfigReader.getProperty("default.timeout", "30"));
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(timeout));
    }

    public void waitForElementToBeVisible(WebElement element) {
        wait.until(ExpectedConditions.visibilityOf(element));
    }

    public void waitForElementToBeClickable(WebElement element) {
        wait.until(ExpectedConditions.elementToBeClickable(element));
    }

    public void waitForPageLoad() {
        wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("body")));
    }

    public void waitForOptionsToLoad(WebElement selectElement, int minOptions) {
        wait.until(d -> {
            Select select = new Select(selectElement);
            return select.getOptions().size() >= minOptions;
        });
    }

    public void waitForNewWindow(String currentWindowHandle) {
        wait.until(driver -> {
            if (driver.getWindowHandles().size() <= 1) {
                return false;
            }
            for (String h : driver.getWindowHandles()) {
                if (!h.equals(currentWindowHandle)) {
                    driver.switchTo().window(h);
                    return true;
                }
            }
            return false;
        });
    }

    public void waitForListNotEmpty(List<WebElement> elements) {
        wait.until(d -> !elements.isEmpty() && elements.get(0).isDisplayed());
    }

    /** Wait until URL contains given substring (e.g. after filter click). */
    public void waitForUrlContains(String substring) {
        wait.until(d -> d.getCurrentUrl() != null && d.getCurrentUrl().contains(substring));
    }

    /** Wait until at least minCount elements match the locator. */
    public void waitForMinimumElements(By locator, int minCount) {
        wait.until(d -> d.findElements(locator).size() >= minCount);
    }
}
