package com.example.testing.api.models.cart;

public class CartTestData {

    public enum Input {
        SUCCESS,
        INVALID_VARIANT,
        ZERO_QUANTITY,
        NEGATIVE_QUANTITY,
        EXCEEDS_STOCK,
        NONEXISTENT_ITEM,
        DELETE_ZERO_QUANTITY,
        MISSING_TOKEN,
        INVALID_TOKEN,
        USER_ID_MISMATCH
    }

    private final String scenarioId;
    private final String scenarioName;
    private final Input input;
    private final int quantity;
    private final int expectedStatus;
    private final String expectedMessage;

    public CartTestData(String scenarioId, String scenarioName, Input input, int quantity,
                        int expectedStatus, String expectedMessage) {
        this.scenarioId = scenarioId;
        this.scenarioName = scenarioName;
        this.input = input;
        this.quantity = quantity;
        this.expectedStatus = expectedStatus;
        this.expectedMessage = expectedMessage;
    }

    public String getScenarioId() {
        return scenarioId;
    }

    public String getScenarioName() {
        return scenarioName;
    }

    public Input getInput() {
        return input;
    }

    public int getQuantity() {
        return quantity;
    }

    public int getExpectedStatus() {
        return expectedStatus;
    }

    public String getExpectedMessage() {
        return expectedMessage;
    }
}
