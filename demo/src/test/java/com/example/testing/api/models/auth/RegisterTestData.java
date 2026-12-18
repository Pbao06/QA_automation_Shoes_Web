package com.example.testing.api.models.auth;

/**
 * Immutable test data holder for register API scenarios.
 * Encapsulates all input fields and expected results for a single register test case.
 */
public class RegisterTestData {

    private final String scenarioId;
    private final String scenarioName;
    private final String firstName;
    private final String lastName;
    private final String email;
    private final String password;
    private final String confirmPassword;
    private final int expectedStatus;
    private final Boolean expectedSuccess;
    private final String expectedMessage;
    private final String expectedEmail;

    public RegisterTestData(String scenarioId, String scenarioName, String firstName, String lastName,
                            String email, String password, String confirmPassword,
                            int expectedStatus, Boolean expectedSuccess, String expectedMessage, String expectedEmail) {
        this.scenarioId = scenarioId;
        this.scenarioName = scenarioName;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.password = password;
        this.confirmPassword = confirmPassword;
        this.expectedStatus = expectedStatus;
        this.expectedSuccess = expectedSuccess;
        this.expectedMessage = expectedMessage;
        this.expectedEmail = expectedEmail;
    }

    public String getScenarioId() {
        return scenarioId;
    }

    public String getScenarioName() {
        return scenarioName;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }

    public String getConfirmPassword() {
        return confirmPassword;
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
}
