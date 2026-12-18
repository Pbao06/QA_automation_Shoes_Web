package com.example.testing.api.helpers;

import io.restassured.response.Response;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

public final class CartAssertions {

    private CartAssertions() {
    }

    public static void assertSuccess(Response response, String expectedMessage) {
        response.then()
                .body("success", equalTo(true))
                .body("message", equalTo(expectedMessage))
                .body("data", notNullValue());
    }

    public static void assertError(Response response, String expectedMessage) {
        response.then()
                .body("success", equalTo(false))
                .body("message", equalTo(expectedMessage));
    }
}
