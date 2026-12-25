package com.example.testing;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public final class ConfigReader {

    private static final String CONFIG_FILE = "config.properties";
    private static final Properties PROPERTIES = loadProperties();

    private ConfigReader() {
    }

    private static Properties loadProperties() {
        Properties props = new Properties();
        try (InputStream input = ConfigReader.class.getClassLoader().getResourceAsStream(CONFIG_FILE)) {
            if (input != null) {
                props.load(input);//Reads the file and stores its key-value information inside props.
            }
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load " + CONFIG_FILE, e);
        }
        return props;
    }

    public static String getBaseUrl() {
        String sysProp = System.getProperty("base.url");
        if (sysProp != null && !sysProp.isBlank()) {
            return stripTrailingSlash(sysProp.trim());
        }

        String envVar = System.getenv("BASE_URL");
        if (envVar != null && !envVar.isBlank()) {
            return stripTrailingSlash(envVar.trim());
        }

        String propVal = PROPERTIES.getProperty("base.url");
        if (propVal != null && !propVal.isBlank()) {
            return stripTrailingSlash(propVal.trim());
        }

        throw new IllegalStateException("Missing 'base.url' in " + CONFIG_FILE + ", system properties, or environment variables.");
    }

    private static String stripTrailingSlash(String url) { // remove final / if exists
        return url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
    }
}