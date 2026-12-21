package com.example.testing;

import com.example.page.*;
import io.qameta.allure.Allure;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import static org.testng.Assert.*;

@Test(groups = {"regression"})
public class RegisterTest extends BaseTest {

    // ==================== DATA PROVIDERS ====================

    @DataProvider(name = "validRegisterData")
    public Object[][] getValidRegisterData() {
        return new Object[][] {
            // Valid registration with unique email (timestamp for uniqueness)
            { "John", "Doe", "john.doe." + System.currentTimeMillis() + "@example.com", "Password123", "Password123" }
        };
    }

    @DataProvider(name = "invalidRegisterData")
    public Object[][] getInvalidRegisterData() {
        return new Object[][] {
            // ===== FirstName validation =====
            // Empty FirstName
            { "", "Tester", "test1@example.com", "Password123", "Password123", "Họ và tên là bắt buộc." },
            // FirstName too short (1 char, min 2)
            { "A", "Tester", "test2@example.com", "Password123", "Password123", "First Name must be at least 2 characters." },
            // FirstName too long (>100 chars)
            { "A".repeat(101), "Tester", "test3@example.com", "Password123", "Password123", "Họ và tên không được vượt quá 100 ký tự." },
            // ===== LastName validation =====
            // Empty LastName
            { "John", "", "test4@example.com", "Password123", "Password123", "Họ và tên là bắt buộc." },
            // LastName too short (1 char, min 2)
            { "John", "B", "test5@example.com", "Password123", "Password123", "Họ và tên phải có ít nhất 2 ký tự." },
            // LastName too long (>100 chars)
            { "John", "B".repeat(101), "test6@example.com", "Password123", "Password123", "Họ và tên không được vượt quá 100 ký tự." },

            // ===== Email validation =====
            // Empty Email
            { "John", "Doe", "", "Password123", "Password123", "Email là bắt buộc." },
            // Invalid email formats
            { "John", "Doe", "invalid", "Password123", "Password123", "Email không đúng định dạng." },
            { "John", "Doe", "user@", "Password123", "Password123", "Email không đúng định dạng." },
            { "John", "Doe", "user@domain", "Password123", "Password123", "Email không đúng định dạng." },
            { "John", "Doe", "@domain.com", "Password123", "Password123", "Email không đúng định dạng." },
            // Already registered email (using admin email which should exist)
            { "John", "Doe", ADMIN_EMAIL, "Password123", "Password123", "Email đã được đăng ký." },

            // ===== Password validation =====
            // Empty Password
            { "John", "Doe", "test7@example.com", "", "Password123", "Mật khẩu là bắt buộc." },
            // Password too short (< 6 chars)
            { "John", "Doe", "test8@example.com", "12345", "12345", "Mật khẩu phải có ít nhất 6 ký tự." },

            // ===== ConfirmPassword validation =====
            // Empty ConfirmPassword
            { "John", "Doe", "test9@example.com", "Password123", "", "Xác nhận mật khẩu là bắt buộc." },
            // ConfirmPassword does not match Password
            { "John", "Doe", "test10@example.com", "Password123", "DifferentPass", "Mật khẩu xác nhận không khớp." }
        };
    }

    // ==================== TEST METHODS ====================

    @Test(dataProvider = "validRegisterData", groups = {"smoke"})
    public void validRegistration(String firstName, String lastName, String email,
                                   String password, String confirmPassword) {
        openUrl("/register");
        Allure.step("Submit valid registration details", () ->
                new RegisterPage(driver).Register(firstName, lastName, email, password, confirmPassword));
        // Valid registration should redirect away from /register (to login or home)
        Allure.step("Verify successful registration navigation", () ->
                assertFalse(driver.getCurrentUrl().contains("/register"),
                        "Registration should redirect away from the register page on success"));
    }

    @Test(dataProvider = "invalidRegisterData")
    public void invalidRegistration(String firstName, String lastName, String email,
                                     String password, String confirmPassword, String expectedError) {
        openUrl("/register");
        Allure.step("Submit registration details and capture validation result", () -> {
            String actualError = new RegisterPage(driver)
                .Register(firstName, lastName, email, password, confirmPassword)
                .getTextError();

            Allure.step("Verify registration validation message", () ->
                    assertEquals(actualError, expectedError,
                            "Validation error mismatch for firstName='" + firstName + "', lastName='" + lastName
                                    + "', email='" + email + "', password='" + password + "'"));
        });
    }
}
