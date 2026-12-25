package com.example.testing.api.base;

import com.example.testing.api.config.ApiConfig;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.specification.RequestSpecification;
import org.testng.annotations.BeforeClass;

/**
 * Base class for API tests using TestNG and Rest Assured.
 * Provides a reusable RequestSpecification with JSON content type and accept headers.
 */
public class BaseApiTest {

    protected RequestSpecification spec;

    @BeforeClass
    public void setUp() {
        spec = new RequestSpecBuilder()
                .setBaseUri(ApiConfig.BASE_URL)
                .setContentType("application/json")
                .addHeader("Accept", "application/json")
                .build(); //  config commond for everyclass tied to it 
    }
}
