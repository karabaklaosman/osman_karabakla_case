package com.petstore.test.automation.config;

import java.io.InputStream;
import java.util.Properties;

public final class ApiConfig {

    private static final Properties PROPS = new Properties();

    static {
        try (InputStream is = ApiConfig.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (is != null) {
                PROPS.load(is);
            }
        } catch (Exception e) {
            throw new IllegalStateException("Failed to load config.properties", e);
        }
    }

    private ApiConfig() {
    }

    public static String getBaseUrl() {
        return PROPS.getProperty("base.url", "https://petstore.swagger.io/v2");
    }

    public static int getApiTimeout() {
        return Integer.parseInt(PROPS.getProperty("api.timeout", "30000"));
    }
}
