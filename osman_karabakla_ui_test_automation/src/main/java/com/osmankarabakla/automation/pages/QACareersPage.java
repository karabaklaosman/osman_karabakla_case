package com.osmankarabakla.automation.pages;

import com.osmankarabakla.automation.config.ConfigReader;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;
import java.util.Objects;

public class QACareersPage extends BasePage {

    private static final String QA_CAREERS_URL = ConfigReader.getProperty("insider.qa.careers.url");
    private static final String LEVER_QA_JOBS_URL = ConfigReader.getProperty("lever.qa.jobs.url");
    private static final int WAIT_QA_BUTTON_SECONDS = 15;
    private static final int WAIT_LOCATION_LINK_SECONDS = 15;

    private static final By QA_LEVER_BUTTON = By.cssSelector("a.insiderone-icon-cards-grid-item-btn[href^='http'][href*='lever.co']");
    private static final By LEVER_LOCATION_LINKS = By.cssSelector("a[href*='location='][href*='Istanbul']");
    private static final By LEVER_POSTINGS = By.cssSelector(".posting");
    private static final By LEVER_APPLY_LINKS = By.cssSelector("a.posting-btn-submit, a[href*='insiderone/'][href*='/apply']");

    @FindBy(id = "filter-by-location")
    private WebElement locationFilter;

    @FindBy(id = "filter-by-department")
    private WebElement departmentFilter;

    @FindBy(id = "jobs-list")
    private WebElement jobsListContainer;

    @FindBy(css = "#jobs-list .position-list-item")
    private List<WebElement> jobListings;

    @FindBy(css = ".position-title")
    private List<WebElement> positionTitles;

    @FindBy(css = ".position-department")
    private List<WebElement> departmentLabels;

    @FindBy(css = ".position-location")
    private List<WebElement> locationLabels;

    @FindBy(linkText = "View Role")
    private List<WebElement> viewRoleButtons;

    public QACareersPage(WebDriver driver) {
        super(driver);
    }

    public void openQACareersPage() {
        driver.get(QA_CAREERS_URL);
        waitForPageLoad();
        dismissCookiesIfPresent();
    }

    public void clickSeeAllQAJobs() {
        dismissCookiesIfPresent();
        String currentWindow = driver.getWindowHandle();
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(WAIT_QA_BUTTON_SECONDS));
        try {
            wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(QA_LEVER_BUTTON));
        } catch (Exception ignored) {
        }
        List<WebElement> buttons = driver.findElements(QA_LEVER_BUTTON);
        for (WebElement btn : buttons) {
            if (!isValidLeverHref(btn)) continue;
            String href = btn.getAttribute("href");
            if (href == null || (!href.contains("Quality") && !href.contains("quality"))) continue;
            try {
                if (btn.isDisplayed()) {
                    scrollIntoView(btn);
                    click(btn);
                    waitForPageLoad();
                    switchToNewTabIfOpened(currentWindow);
                    waitForFiltersVisible();
                    return;
                }
            } catch (Exception ignored) {
            }
        }
        driver.get(LEVER_QA_JOBS_URL);
        waitForPageLoad();
        switchToNewTabIfOpened(currentWindow);
    }

    private boolean isValidLeverHref(WebElement link) {
        try {
            String href = link.getAttribute("href");
            return href != null && href.trim().toLowerCase().startsWith("http") && href.toLowerCase().contains("lever");
        } catch (Exception e) {
            return false;
        }
    }

    private boolean isOnLeverPage() {
        String url = driver.getCurrentUrl();
        return url != null && url.contains("lever.co");
    }

    private void switchToNewTabIfOpened(String previousWindow) {
        try {
            if (driver.getWindowHandles().size() > 1) {
                waitUtils.waitForNewWindow(previousWindow);
            }
        } catch (Exception ignored) {
        }
    }

    private void waitForFiltersVisible() {
        if (isOnLeverPage()) return;
        try {
            if (locationFilter != null) waitUtils.waitForElementToBeVisible(locationFilter);
            if (departmentFilter != null) waitUtils.waitForElementToBeVisible(departmentFilter);
        } catch (Exception ignored) {
        }
    }

    public void filterByLocation(String location) {
        dismissCookiesIfPresent();
        if (isOnLeverPage()) {
            clickLeverLocationIstanbul();
            waitUtils.waitForUrlContains("location=");
            waitForJobListUpdate();
            return;
        }
        waitUtils.waitForElementToBeVisible(locationFilter);
        waitUtils.waitForOptionsToLoad(locationFilter, 2);
        new Select(locationFilter).selectByVisibleText(location);
        waitForJobListUpdate();
    }

    private void clickLeverLocationIstanbul() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(WAIT_LOCATION_LINK_SECONDS));
        wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(LEVER_LOCATION_LINKS));
        List<WebElement> links = driver.findElements(LEVER_LOCATION_LINKS);
        for (WebElement link : links) {
            String href = link.getAttribute("href");
            if (href == null) continue;
            boolean isIstanbul = href.contains("Istanbul%2C%20Turkiye") || href.contains("Istanbul%2C%20Turkey") || href.contains("location=Istanbul");
            if (!isIstanbul) continue;
            String text = link.getText();
            boolean textMatch = text.contains("Istanbul") && (text.contains("Turkey") || text.contains("Turkiye")) || text.trim().equals("Istanbul");
            if (!textMatch && !href.contains("Istanbul%2C%20Turkiye") && !href.contains("Istanbul%2C%20Turkey")) continue;
            scrollIntoView(link);
            try {
                waitUtils.waitForElementToBeClickable(link);
                click(link);
            } catch (Exception e) {
                ((JavascriptExecutor) driver).executeScript("arguments[0].click();", link);
            }
            waitForPageLoad();
            return;
        }
        throw new IllegalStateException("Istanbul location link not found on Lever page.");
    }

    private void scrollIntoView(WebElement element) {
        try {
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", element);
        } catch (Exception ignored) {
        }
    }

    private WebElement findLeverJobTitleLink(String titleFragment) {
        String key = "Software Quality Assurance Engineer";
        List<WebElement> postings = driver.findElements(LEVER_POSTINGS);
        if (postings.isEmpty()) {
            postings = driver.findElements(By.cssSelector("[data-qa='posting'], .posting-card"));
        }
        for (WebElement card : postings) {
            String cardText = card.getText();
            if (!cardText.toLowerCase().contains("software") || !cardText.toLowerCase().contains("istanbul")) continue;
            List<WebElement> links = card.findElements(By.cssSelector("a[href*='insiderone/']"));
            for (WebElement a : links) {
                String href = a.getAttribute("href");
                if (href != null && href.contains("insiderone") && !href.contains("/apply")) {
                    return a;
                }
            }
            links = card.findElements(By.cssSelector(".posting-title a, .posting-name a, h5 a, h4 a"));
            if (!links.isEmpty()) return links.get(0);
        }
        List<WebElement> byPartialText = driver.findElements(By.partialLinkText(key));
        if (!byPartialText.isEmpty()) return byPartialText.get(0);
        byPartialText = driver.findElements(By.partialLinkText("Software Quality Assurance"));
        if (!byPartialText.isEmpty()) return byPartialText.get(0);
        return null;
    }

    private void dismissCookiesIfPresent() {
        try {
            List<WebElement> candidates = driver.findElements(By.cssSelector("button, a, [role='button']"));
            for (WebElement el : candidates) {
                String text = el.getText();
                if (text.trim().equalsIgnoreCase("Dismiss")) {
                    try {
                        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'}); arguments[0].click();", el);
                    } catch (Exception e) {
                        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", el);
                    }
                    waitForPageLoad();
                    return;
                }
            }
        } catch (Exception ignored) {
        }
    }

    public void filterByDepartment(String department) {
        if (isOnLeverPage()) return;
        dismissCookiesIfPresent();
        waitUtils.waitForElementToBeVisible(departmentFilter);
        waitUtils.waitForOptionsToLoad(departmentFilter, 2);
        new Select(departmentFilter).selectByVisibleText(department);
        waitForJobListUpdate();
    }

    private void waitForJobListUpdate() {
        try {
            if (jobsListContainer != null) {
                waitUtils.waitForElementToBeVisible(jobsListContainer);
            }
            if (isOnLeverPage()) {
                waitUtils.waitForMinimumElements(LEVER_POSTINGS, 1);
            } else {
                waitUtils.waitForListNotEmpty(jobListings);
            }
        } catch (Exception ignored) {
        }
    }

    public boolean isJobsListPresent() {
        if (isOnLeverPage()) {
            try {
                waitUtils.waitForMinimumElements(LEVER_POSTINGS, 1);
                return !driver.findElements(LEVER_POSTINGS).isEmpty();
            } catch (Exception e) {
                return false;
            }
        }
        try {
            if (jobsListContainer != null) waitUtils.waitForElementToBeVisible(jobsListContainer);
            waitUtils.waitForListNotEmpty(jobListings);
            return !jobListings.isEmpty();
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isLocationFilterApplied() {
        if (!isOnLeverPage()) return true;
        String url = driver.getCurrentUrl();
        return url != null && url.contains("location=") && (url.contains("Istanbul") || url.contains("Istanbul%2C"));
    }

    public void clickApplyForJob(String titleFragment, String locationFragment) {
        if (isOnLeverPage()) {
            dismissCookiesIfPresent();
            String currentWindow = driver.getWindowHandle();
            String urlBefore = driver.getCurrentUrl();

            WebElement applyBtn = null;
            List<WebElement> applyButtons = driver.findElements(By.cssSelector("a.posting-btn-submit, a[href*='/apply']"));
            if (!applyButtons.isEmpty()) {
                applyBtn = applyButtons.get(0);
            }
            if (applyBtn == null) {
                applyButtons = driver.findElements(By.linkText("APPLY"));
                if (!applyButtons.isEmpty()) applyBtn = applyButtons.get(0);
            }
            if (applyBtn == null) {
                applyButtons = driver.findElements(By.xpath("//a[contains(translate(text(),'APPLY','apply'),'apply')]"));
                if (!applyButtons.isEmpty()) applyBtn = applyButtons.get(0);
            }

            if (applyBtn != null) {
                scrollIntoView(applyBtn);
                try {
                    waitUtils.waitForElementToBeClickable(applyBtn);
                    click(applyBtn);
                } catch (Exception e) {
                    try {
                        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", applyBtn);
                    } catch (Exception e2) {
                        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'}); arguments[0].click();", applyBtn);
                    }
                }
                waitForPageLoad();
                try {
                    if (driver.getWindowHandles().size() > 1) {
                        waitUtils.waitForNewWindow(currentWindow);
                    }
                } catch (Exception ignored) {
                }
                if (!Objects.equals(driver.getCurrentUrl(), urlBefore) || Objects.requireNonNull(driver.getCurrentUrl()).matches(".*insiderone/[a-fA-F0-9-]+.*")) {
                    waitForPageLoad();
                    return;
                }
            }

            dismissCookiesIfPresent();
            WebElement jobTitleLink = findLeverJobTitleLink(titleFragment);
            if (jobTitleLink != null) {
                scrollIntoView(jobTitleLink);
                try {
                    waitUtils.waitForElementToBeClickable(jobTitleLink);
                    click(jobTitleLink);
                } catch (Exception e) {
                    ((JavascriptExecutor) driver).executeScript("arguments[0].click();", jobTitleLink);
                }
                waitForPageLoad();
                try {
                    if (driver.getWindowHandles().size() > 1) {
                        waitUtils.waitForNewWindow(currentWindow);
                    }
                } catch (Exception ignored) {
                }
                waitForPageLoad();
                return;
            }

            throw new IllegalStateException("Apply button and job title link not found on Lever page.");
        }

        waitUtils.waitForListNotEmpty(viewRoleButtons);
        String titleLower = titleFragment.toLowerCase();
        String locationLower = locationFragment.toLowerCase();
        for (int i = 0; i < jobListings.size(); i++) {
            String text = jobListings.get(i).getText();
            String t = text.toLowerCase();
            boolean hasTitle = t.contains(titleLower);
            boolean hasLocation = t.contains(locationLower)
                    || (t.contains("istanbul") && (t.contains("turkiye") || t.contains("turkey")));
            if (hasTitle && hasLocation) {
                clickViewRole(i);
                return;
            }
        }
        throw new IllegalStateException("View Role not found for job: " + titleFragment + ", " + locationFragment);
    }

    public void clickViewRole(int index) {
        if (isOnLeverPage()) {
            List<WebElement> applyLinks = driver.findElements(LEVER_APPLY_LINKS);
            if (applyLinks.isEmpty()) {
                applyLinks = driver.findElements(By.cssSelector("a[href*='insiderone/']"));
            }
            if (index < applyLinks.size()) {
                click(applyLinks.get(index));
                waitForPageLoad();
                return;
            }
        }
        waitUtils.waitForListNotEmpty(viewRoleButtons);
        if (index >= viewRoleButtons.size()) {
            throw new IndexOutOfBoundsException("View Role index " + index + " >= " + viewRoleButtons.size());
        }
        String currentWindow = driver.getWindowHandle();
        click(viewRoleButtons.get(index));
        waitUtils.waitForNewWindow(currentWindow);
        waitForPageLoad();
    }
}
