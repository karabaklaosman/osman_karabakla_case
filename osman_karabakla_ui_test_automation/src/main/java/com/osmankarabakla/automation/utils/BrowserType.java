package com.osmankarabakla.automation.utils;

/**
 * Supported browsers for test execution (parametrically changeable via testng.xml).
 */
public enum BrowserType {
    CHROME("chrome"),
    FIREFOX("firefox");

    private final String name;

    BrowserType(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public static BrowserType fromString(String value) {
        if (value == null) {
            return CHROME;
        }
        for (BrowserType t : values()) {
            if (t.name.equalsIgnoreCase(value.trim())) {
                return t;
            }
        }
        throw new IllegalArgumentException("Unsupported browser: " + value);
    }
}
