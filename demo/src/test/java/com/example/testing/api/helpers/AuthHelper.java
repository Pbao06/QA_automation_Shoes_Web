package com.example.testing.api.helpers;

import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.util.Map;

import static io.restassured.RestAssured.given;

public final class AuthHelper {

    private static final String ENDPOINT = "/api/Auth/login";
    private static final String EMAIL = "admin@example.com";
    private static final String PASSWORD = "Admin@123";

    private AuthHelper() {
    }

    public static RequestSpecification authenticatedRequest(RequestSpecification spec, AuthData auth) {
        return given().spec(spec).auth().oauth2(auth.token());
    }

    public static AuthData login(RequestSpecification spec) {
        Response response = given()
                .spec(spec)
                .contentType(ContentType.JSON)
                .body(Map.of("email", EMAIL, "password", PASSWORD))
            .when()
                .post(ENDPOINT)
            .then()
                .statusCode(200)
                .extract().response();

        String token = response.jsonPath().getString("data.token");
        Integer userId = response.jsonPath().getObject("data.id", Integer.class);
        if (token == null || token.isBlank() || userId == null) {
            throw new IllegalStateException("Login response did not contain data.token and data.id.");
        }

        return new AuthData(token, userId);
    }

    public record AuthData(String token, int userId) {
    }
}
