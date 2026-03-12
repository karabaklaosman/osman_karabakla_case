package com.osmankarabakla.automation.utils;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

/**
 * Creates WebDriver instances for the requested browser (Chrome or Firefox).
 */
public final class DriverFactory {

    private DriverFactory() {
    }

    public static WebDriver createDriver(BrowserType type) {
        switch (type) {
            case CHROME:
                WebDriverManager.chromedriver().setup();
                ChromeOptions chromeOpts = new ChromeOptions();
                chromeOpts.addArguments("--start-maximized");
                return new ChromeDriver(chromeOpts);
            case FIREFOX:
                WebDriverManager.firefoxdriver().setup();
                FirefoxOptions firefoxOpts = new FirefoxOptions();
                firefoxOpts.addArguments("--start-maximized");
                return new FirefoxDriver(firefoxOpts);
            default:
                throw new IllegalArgumentException("Unsupported browser: " + type);
        }
    }

    public static WebDriver createDriver(String browserName) {
        return createDriver(BrowserType.fromString(browserName));
    }
}
