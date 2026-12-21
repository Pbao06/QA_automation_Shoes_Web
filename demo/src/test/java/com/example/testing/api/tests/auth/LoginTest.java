package com.example.testing.api.tests.auth;

import com.example.testing.api.base.BaseApiTest;
import com.example.testing.api.models.auth.LoginTestData;
import io.qameta.allure.Allure;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.not;

/**
 * Login API test scenarios using TestNG DataProvider.
 * Each dataset executes as an independent TestNG test invocation.
 */
public class LoginTest extends BaseApiTest {

    private static final String ENDPOINT = "/api/Auth/login";

    @DataProvider(name = "loginDataProvider")
    public Object[][] loginDataProvider() {
        return new Object[][] {
            new Object[] { new LoginTestData("LOGIN-01", "Valid Admin login", "admin@example.com", "Admin@123",
                    200, true, "Đăng nhập thành công", "admin@example.com", "Admin") },
            new Object[] { new LoginTestData("LOGIN-02", "Empty email", "", "Admin@123",
                    400, null, null, null, null) },
            new Object[] { new LoginTestData("LOGIN-03", "Empty password", "admin@example.com", "",
                    400, null, null, null, null) },
            new Object[] { new LoginTestData("LOGIN-04", "Both fields empty", "", "",
                    400, null, null, null, null) },
            new Object[] { new LoginTestData("LOGIN-05", "Invalid email format", "not-an-email", "Admin@123",
                    400, null, null, null, null) },
            new Object[] { new LoginTestData("LOGIN-06", "Incorrect password", "admin@example.com", "WrongPassword123",
                    401, false, "Email hoặc mật khẩu không đúng.", null, null) },
            new Object[] { new LoginTestData("LOGIN-07", "Unregistered email", "nonexistent@example.com", "Admin@123",
                    401, false, "Email hoặc mật khẩu không đúng.", null, null) },
        };
    }
    @Test(dataProvider = "loginDataProvider")
    public void loginScenarios(LoginTestData testData) {

        // ── Before request ──────────────────────────────────────────────
        System.out.println("═══════════════════════════════════════════════════════════════════════════════");
        System.out.println(" TEST CASE ID : " + testData.getScenarioId());
        System.out.println(" SCENARIO     : " + testData.getScenarioName());
        System.out.println(" METHOD       : POST");
        System.out.println(" ENDPOINT     : " + ENDPOINT);
        System.out.println(" REQUEST BODY : { email: \"" + testData.getEmail() + "\", password: \"" + maskPassword(testData.getPassword()) + "\" }");
        System.out.println("════════════════════════════════════════════════════════════════════════════════");

        long startTime = System.currentTimeMillis();
        Response response = Allure.step("Send login API request", () -> given()
                .spec(spec)
                .contentType(ContentType.JSON)
                .body(Map.of("email", testData.getEmail(), "password", testData.getPassword()))
            .when()
                .post(ENDPOINT)
            .then()
                .extract().response());
        long responseTime = System.currentTimeMillis() - startTime;

        String responseBody = response.getBody().asString();

        // ── After response ───────────────────────────────────────────────
        System.out.println("═══════════════════════════════════════════════════════════════════════════════");
        System.out.println(" TEST CASE ID : " + testData.getScenarioId());
        System.out.println(" SCENARIO     : " + testData.getScenarioName());
        System.out.println(" STATUS CODE  : " + response.getStatusCode() + " (expected: " + testData.getExpectedStatus() + ")");
        System.out.println(" RESPONSE TIME: " + responseTime + " ms");
        System.out.println(" RESPONSE BODY: " + responseBody);
        System.out.println("════════════════════════════════════════════════════════════════════════════════");

        // ── Assertions ──────────────────────────────────────────────────
        try {
            org.testng.Assert.assertEquals(response.getStatusCode(), testData.getExpectedStatus(),
                "Status code mismatch for scenario: " + testData.getScenarioName());

            if (testData.getExpectedStatus() == 200) {
                response.then()
                    .body("success", equalTo(true))
                    .body("message", equalTo(testData.getExpectedMessage()))
                    .body("data.email", equalTo(testData.getExpectedEmail()))
                    .body("data.role", equalTo(testData.getExpectedRole()))
                    .body("data.token", notNullValue())
                    .body("data.token", not(""));
            } else if (testData.getExpectedSuccess() != null && !testData.getExpectedSuccess()) {
                response.then()
                    .body("success", equalTo(false))
                    .body("message", equalTo(testData.getExpectedMessage()));
            }

            System.out.println(" RESULT      : PASS - " + testData.getScenarioName());
        } catch (AssertionError e) {
            System.out.println(" RESULT      : FAIL - " + testData.getScenarioName() + " | " + e.getMessage());
            throw e;
        }

        System.out.println("════════════════════════════════════════════════════════════════════════════════");
    }

    private String maskPassword(String password) {
        if (password == null || password.isEmpty()) {
            return password;
        }
        return "****";
    }
}
