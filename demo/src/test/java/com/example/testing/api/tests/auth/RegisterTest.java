package com.example.testing.api.tests.auth;

import com.example.testing.api.base.BaseApiTest;
import com.example.testing.api.models.auth.RegisterTestData;
import io.qameta.allure.Allure;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

/**
 * Register API test scenarios using TestNG DataProvider.
 * Each dataset executes as an independent TestNG test invocation.
 * All scenarios are based on docs/API_DOCUMENTATION.md section 4.1.
 */
public class RegisterTest extends BaseApiTest {

    private static final String ENDPOINT = "/api/Auth/register";

    @DataProvider(name = "registerDataProvider")
    public Object[][] registerDataProvider() {
        String uniqueEmail = "khachhang." + System.currentTimeMillis() + "@example.com";

        return new Object[][] {
            // REGISTER-01: Valid registration → 200
            new Object[] { new RegisterTestData("REGISTER-01", "Valid user registration",
                    "Nguyen Van", "An", uniqueEmail, "MatKhau@123", "MatKhau@123",
                    200, true, "Đăng ký thành công", uniqueEmail) },

            // REGISTER-02: Duplicate email → 409
            new Object[] { new RegisterTestData("REGISTER-02", "Duplicate email",
                    "Nguyen Van", "An", "admin@example.com", "MatKhau@123", "MatKhau@123",
                    409, false, "Email đã tồn tại.", null) },

            // REGISTER-03: Empty names → 400
            new Object[] { new RegisterTestData("REGISTER-03", "Empty firstName and lastName",
                    "", "", uniqueEmail, "MatKhau@123", "MatKhau@123",
                    400, false, "Họ và tên là bắt buộc.", null) },

            // REGISTER-04: Weak password (less than 6 chars) → 400
            new Object[] { new RegisterTestData("REGISTER-04", "Weak password",
                    "Nguyen Van", "An", uniqueEmail, "123", "123",
                    400, false, null, null) },

            // REGISTER-05: Invalid email format → 400
            new Object[] { new RegisterTestData("REGISTER-05", "Invalid email format",
                    "Nguyen Van", "An", "invalid-email", "MatKhau@123", "MatKhau@123",
                    400, false, null, null) },

            // REGISTER-06: Password mismatch → 400
            new Object[] { new RegisterTestData("REGISTER-06", "Password mismatch",
                    "Nguyen Van", "An", uniqueEmail, "MatKhau@123", "WrongPassword123",
                    400, false, null, null) },
        };
    }

    @Test(dataProvider = "registerDataProvider")
    public void registerScenarios(RegisterTestData testData) {

        // ── Before request ──────────────────────────────────────────────
        System.out.println("═══════════════════════════════════════════════════════════════════════════════");
        System.out.println(" TEST CASE ID : " + testData.getScenarioId());
        System.out.println(" SCENARIO     : " + testData.getScenarioName());
        System.out.println(" METHOD       : POST");
        System.out.println(" ENDPOINT     : " + ENDPOINT);
        System.out.println(" REQUEST BODY : { firstName: \"" + testData.getFirstName() + "\", lastName: \"" +
                testData.getLastName() + "\", email: \"" + testData.getEmail() +
                "\", password: \"" + maskPassword(testData.getPassword()) +
                "\", confirmPassword: \"" + maskPassword(testData.getConfirmPassword()) + "\" }");
        System.out.println("════════════════════════════════════════════════════════════════════════════════");

        long startTime = System.currentTimeMillis();
        Response response = Allure.step("Send registration API request", () -> given()
                .spec(spec)
                .contentType(ContentType.JSON)
                .body(Map.of(
                        "firstName", testData.getFirstName(),
                        "lastName", testData.getLastName(),
                        "email", testData.getEmail(),
                        "password", testData.getPassword(),
                        "confirmPassword", testData.getConfirmPassword()))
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
                    .body("data.message", notNullValue());
            } else if (testData.getExpectedSuccess() != null && !testData.getExpectedSuccess()) {
                // 409 service-layer errors return ExceptionMiddleware format: {"success":false,...}
                // 400 validation errors return Problem Details format: no "success" field
                if (testData.getExpectedStatus() == 409) {
                    response.then()
                        .body("success", equalTo(false));
                    if (testData.getExpectedMessage() != null) {
                        response.then().body("message", equalTo(testData.getExpectedMessage()));
                    }
                }
                // For 400 validation errors, only assert status code (Problem Details format)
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
