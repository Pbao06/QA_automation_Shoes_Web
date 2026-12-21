package com.example.testing;

import com.example.page.LoginPage;
import io.qameta.allure.Allure;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import static org.testng.Assert.*;

@Test(groups = {"smoke", "regression"})
public class LoginTest extends BaseTest {

    // ==================== DATA PROVIDERS ====================

    @DataProvider(name = "validLoginData")
    public Object[][] getValidLoginData() {
        return new Object[][] {
            // Valid admin login
            { ADMIN_EMAIL, ADMIN_PASSWORD, "/home", "Admin should land on home page" }
            // Add valid customer login here if test data exists:
            // { "customer@example.com", "Customer@123", "/home", "Customer should land on home page" }
        };
    }

    @DataProvider(name = "invalidLoginData")
    public Object[][] getInvalidLoginData() {
        return new Object[][] {
            // Empty email (required validation)
            { "", "Admin@123", "Email là bắt buộc." },

            // Invalid email formats
            { "plainaddress", "Admin@123", "Email không đúng định dạng." },
            { "user@", "Admin@123", "Email không đúng định dạng." },
            { "@domain.com", "Admin@123", "Email không đúng định dạng." },

            // Empty password (required validation)
            { ADMIN_EMAIL, "", "Mật khẩu là bắt buộc." },

            // Both empty
            { "", "", "Email là bắt buộc." },

            // Unregistered email with valid password
            { "unregistered@example.com", "ValidPass123", "Email hoặc mật khẩu không đúng." },

            // Valid email with wrong password
            { ADMIN_EMAIL, "WrongPassword", "Email hoặc mật khẩu không đúng." }
        };
    }

    // ==================== TEST METHODS ====================

    @Test(dataProvider = "validLoginData")
    public void validLogin(String email, String password, String expectedUrl, String message) {
        openUrl("/login");
        Allure.step("Submit valid login credentials", () ->
                new LoginPage(driver).typeLogin(email, password));
        Allure.step("Verify successful login navigation", () ->
                assertTrue(driver.getCurrentUrl().contains(expectedUrl), message));
    }

    @Test(dataProvider = "invalidLoginData")
    public void invalidLogin(String email, String password, String expectedError) {
        openUrl("/login");
        Allure.step("Submit login credentials and capture validation result", () -> {
            String actualError = new LoginPage(driver)
                .attemptLogin(email, password)
                .getTextError();
            Allure.step("Verify login validation message", () ->
                    assertEquals(actualError, expectedError,
                            "Error message mismatch for email='" + email + "', password='" + password + "'"));
        });
    }
}
