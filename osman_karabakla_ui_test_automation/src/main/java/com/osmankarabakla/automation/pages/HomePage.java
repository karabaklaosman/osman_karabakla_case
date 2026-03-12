package com.osmankarabakla.automation.pages;

import com.osmankarabakla.automation.config.ConfigReader;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

public class HomePage extends BasePage {

    private static final String HOME_URL = ConfigReader.getProperty("insider.homepage.url");

    @FindBy(tagName = "body")
    private WebElement body;

    @FindBy(css = "header, [role='banner'], .header, nav")
    private WebElement headerBlock;

    @FindBy(css = "main, [role='main'], #main, .main-content")
    private WebElement mainBlock;

    @FindBy(css = "footer, [role='contentinfo'], .footer")
    private WebElement footerBlock;

    public HomePage(WebDriver driver) {
        super(driver);
    }

    public void openHomePage() {
        driver.get(HOME_URL);
        waitForPageLoad();
    }

    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }

    public boolean isHomePageOpened() {
        String url = getCurrentUrl();
        return url != null && (url.equals(HOME_URL) || url.equals(HOME_URL.replaceAll("/$", "")));
    }

    public boolean areMainBlocksLoaded() {
        if (!isDisplayed(body)) {
            return false;
        }
        boolean hasHeader = false;
        boolean hasMain = false;
        boolean hasFooter = false;
        try {
            if (headerBlock != null) hasHeader = isDisplayed(headerBlock);
            if (mainBlock != null) hasMain = isDisplayed(mainBlock);
            if (footerBlock != null) hasFooter = isDisplayed(footerBlock);
        } catch (Exception e) {
            return false;
        }
        return hasHeader && hasMain && hasFooter;
    }
}
