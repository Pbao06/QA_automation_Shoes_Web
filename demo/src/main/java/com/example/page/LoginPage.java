package com.example.page;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class LoginPage extends BasePage {
    private By inputEmail = By.cssSelector("input[type='email']");
    private By inputPassword = By.cssSelector("input[type='password']");
    private By clickButton = By.cssSelector("button[type='submit']");
    // locator error response
    private By errorResponse = By.cssSelector("p[role='alert']");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    /**
     * Attempts login and expects success (redirects to /home).
     * Use for valid credentials.
     */
    public HomePage typeLogin(String email, String pass) {
        TypeInput(inputEmail, email);
        TypeInput(inputPassword, pass);
        driver.findElement(clickButton).click();
        wait.until(ExpectedConditions.urlContains("/home"));
        return new HomePage(driver);
    }

    /**
     * Attempts login without waiting for redirect.
     * Use for invalid credentials where we want to capture the error message.
     */
    public LoginPage attemptLogin(String email, String pass) {
        TypeInput(inputEmail, email);
        TypeInput(inputPassword, pass);
        driver.findElement(clickButton).click();
        // Wait briefly for error message to appear (or not)
        wait.until(ExpectedConditions.or(
            ExpectedConditions.urlContains("/home"),
            ExpectedConditions.visibilityOfElementLocated(errorResponse)
        ));
        return this;
    }

    public String getTextError() {
        return waitForVisible(errorResponse).getText();
    }
}
