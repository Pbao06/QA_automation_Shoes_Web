package com.example.testing.api.models.product;

import java.util.Map;

/**
 * Immutable test data holder for product API scenarios.
 * Encapsulates all input fields and expected results for a single product test case.
 */
public class ProductTestData {

    private final String scenarioId;
    private final String scenarioName;
    private final String httpMethod;
    private final String endpoint;
    private final Map<String, String> queryParams;
    private final int expectedStatus;
    private final Boolean expectedSuccess;
    private final String expectedMessage;
    private final String expectedFirstProductId;

    public ProductTestData(String scenarioId, String scenarioName, String httpMethod,
                           String endpoint, Map<String, String> queryParams,
                           int expectedStatus, Boolean expectedSuccess, String expectedMessage,
                           String expectedFirstProductId) {
        this.scenarioId = scenarioId;
        this.scenarioName = scenarioName;
        this.httpMethod = httpMethod;
        this.endpoint = endpoint;
        this.queryParams = queryParams;
        this.expectedStatus = expectedStatus;
        this.expectedSuccess = expectedSuccess;
        this.expectedMessage = expectedMessage;
        this.expectedFirstProductId = expectedFirstProductId;
    }

    public String getScenarioId() {
        return scenarioId;
    }

    public String getScenarioName() {
        return scenarioName;
    }

    public String getHttpMethod() {
        return httpMethod;
    }

    public String getEndpoint() {
        return endpoint;
    }

    public Map<String, String> getQueryParams() {
        return queryParams;
    }

    public int getExpectedStatus() {
        return expectedStatus;
    }

    public Boolean getExpectedSuccess() {
        return expectedSuccess;
    }

    public String getExpectedMessage() {
        return expectedMessage;
    }

    public String getExpectedFirstProductId() {
        return expectedFirstProductId;
    }
}
