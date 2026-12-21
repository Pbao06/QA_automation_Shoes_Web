package com.example.testing.api.helpers;

import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import io.qameta.allure.Step;

import java.util.Map;

import static io.restassured.RestAssured.given;

public final class AuthHelper {

    private static final String ENDPOINT = "/api/Auth/login";
    private static final String REGISTER_ENDPOINT = "/api/Auth/register";
    private static final String EMAIL = "admin@example.com";
    private static final String PASSWORD = "Admin@123";

    private AuthHelper() {
    }

    @Step("Prepare authenticated API request")
    public static RequestSpecification authenticatedRequest(RequestSpecification spec, AuthData auth) {
        return given().spec(spec).auth().oauth2(auth.token());
    }

    @Step("Authenticate with the configured administrator account")
    public static AuthData login(RequestSpecification spec) {
        return login(spec, EMAIL, PASSWORD);
    }

    @Step("Authenticate with the supplied account")
    public static AuthData login(RequestSpecification spec, String email, String password) {
        Response response = given()
                .spec(spec)
                .contentType(ContentType.JSON)
                .body(Map.of("email", email, "password", password))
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

    @Step("Register a temporary user and authenticate")
    public static AuthData registerAndLogin(RequestSpecification spec) {
        String email = "order.test." + System.nanoTime() + "@example.com";
        String password = "User@123";

        given()
                .spec(spec)
                .contentType(ContentType.JSON)
                .body(Map.of(
                        "firstName", "Order",
                        "lastName", "Tester",
                        "email", email,
                        "password", password,
                        "confirmPassword", password))
            .when()
                .post(REGISTER_ENDPOINT)
            .then()
                .statusCode(200);

        return login(spec, email, password);
    }

    public record AuthData(String token, int userId) {
    }
}
