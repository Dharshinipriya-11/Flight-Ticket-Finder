package com.travelautomationframework.utils;

import java.io.InputStream;
import java.util.Properties;

public final class ConfigReader {
    private static final Properties PROPS = new Properties();

    static {
        try (InputStream stream = ConfigReader.class
            .getClassLoader()
            .getResourceAsStream("config.properties")) {
            if (stream == null) {
                throw new IllegalStateException("config.properties not found on classpath");
            }
            PROPS.load(stream);
        } catch (Exception ex) {
            throw new RuntimeException("Failed to load config.properties", ex);
        }
    }

    private ConfigReader() {
    }

    public static String get(String key) {
        return PROPS.getProperty(key);
    }

    public static String get(String key, String defaultValue) {
        return PROPS.getProperty(key, defaultValue);
    }

    public static int getInt(String key, int defaultVal) {
        String value = PROPS.getProperty(key);
        if (value == null) {
            return defaultVal;
        }
        return Integer.parseInt(value.trim());
    }

    public static boolean getBool(String key, boolean defaultVal) {
        String value = PROPS.getProperty(key);
        if (value == null) {
            return defaultVal;
        }
        return Boolean.parseBoolean(value.trim());
    }
}
