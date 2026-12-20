package com.example.testing.api.models.order;

public class OrderTestData {
    // Nhãn cho test biết case này phải dựng request kiểu nào
    public enum Input {
        SUCCESS,
        EMPTY_CART,
        MISSING_RECIPIENT,
        MISSING_STREET,
        MISSING_CITY,
        MISSING_COUNTRY,
        INVALID_ADDRESS_ID,
        INSUFFICIENT_STOCK,
        MISSING_TOKEN,
        INVALID_TOKEN,
        USER_ID_MISMATCH,
        NONEXISTENT_ORDER,
        OTHER_USER_ORDER,
        OTHER_USER_ID_IN_URL,
        EMPTY_ORDER_LIST,
        ALREADY_CANCELLED
    }

    private final String testCaseId;
    private final String description;
    private final Input input;
    private final int expectedStatus;
    private final String expectedMessage;

    public OrderTestData(String testCaseId, String description, Input input,
                         int expectedStatus, String expectedMessage) {
        this.testCaseId = testCaseId;
        this.description = description;
        this.input = input;
        this.expectedStatus = expectedStatus;
        this.expectedMessage = expectedMessage;
    }

    public String getTestCaseId() { return testCaseId; }
    public String getDescription() { return description; }
    public Input getInput() { return input; }
    public int getExpectedStatus() { return expectedStatus; }
    public String getExpectedMessage() { return expectedMessage; }

}
