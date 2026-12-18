package com.example.testing.api.models.auth;

/**
 * Immutable test data holder for login API scenarios.
 * Encapsulates all input fields and expected results for a single login test case.
 */
public class LoginTestData {

    private final String scenarioId;
    private final String scenarioName;
    private final String email;
    private final String password;
    private final int expectedStatus;
    private final Boolean expectedSuccess;
    private final String expectedMessage;
    private final String expectedEmail;
    private final String expectedRole;

    public LoginTestData(String scenarioId, String scenarioName, String email, String password,
                         int expectedStatus, Boolean expectedSuccess, String expectedMessage,
                         String expectedEmail, String expectedRole) {
        this.scenarioId = scenarioId;
        this.scenarioName = scenarioName;
        this.email = email;
        this.password = password;
        this.expectedStatus = expectedStatus;
        this.expectedSuccess = expectedSuccess;
        this.expectedMessage = expectedMessage;
        this.expectedEmail = expectedEmail;
        this.expectedRole = expectedRole;
    }

    public String getScenarioId() {
        return scenarioId;
    }

    public String getScenarioName() {
        return scenarioName;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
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

    public String getExpectedEmail() {
        return expectedEmail;
    }

    public String getExpectedRole() {
        return expectedRole;
    }
}
