package com.example.testing.api.config;

/**
 * Centralized API configuration.
 * Reuses the existing backend base URL defined in config.properties.
 */
public class ApiConfig {

    public static final String BASE_URL = "https://shoes-shop-d713.onrender.com";

    private ApiConfig() {
        // Utility class - prevent instantiation
    }
}
