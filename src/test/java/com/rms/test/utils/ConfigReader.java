package com.rms.test.utils;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class ConfigReader {
    private static Properties properties;
    
    static {
        loadProperties();
    }
    
    private static void loadProperties() {
        properties = new Properties();
        try (InputStream input = ConfigReader.class
                .getClassLoader()
                .getResourceAsStream("application.properties")) {
            if (input != null) {
                properties.load(input);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    public static String getProperty(String key) {
        return properties.getProperty(key);
    }
    
    public static String getBaseUrl() {
        return properties.getProperty("rms.api.base.url");
    }
    
    public static String getEndpoint() {
        return properties.getProperty("rms.api.endpoint");
    }
    
    public static int getTimeout() {
        return Integer.parseInt(properties.getProperty("test.timeout", "30000"));
    }
}