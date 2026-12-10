package com.example.page;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class RegisterPage extends BasePage {
    private By firstName = By.cssSelector("input[data-testid='register-first-name']");
    private By lastName = By.cssSelector("input[data-testid='register-last-name']");
    private By email = By.cssSelector("input[data-testid='register-email']");
    private By password = By.cssSelector("input[data-testid='register-password']");
    private By confirmPassword = By.cssSelector("input[data-testid='register-confirm-password']");
    private By buttonSubmit = By.cssSelector("button[data-testid='register-submit-button']");
    // get log error specific
    public By validation = By.cssSelector("p[data-testid='register-validation-error']");

    public RegisterPage(WebDriver driver) {
        super(driver);
    }

    /**
     * Fills and submits the registration form.
     * Waits for either a validation error or a redirect (successful registration).
     */
    public RegisterPage Register(String first, String last, String mail, String pass, String confirm) {
        TypeInput(firstName, first);
        TypeInput(lastName, last);
        TypeInput(email, mail);
        TypeInput(password, pass);
        TypeInput(confirmPassword, confirm);
        TypeClick(buttonSubmit);
        // Wait for either an error message or a URL change (redirect)
        wait.until(ExpectedConditions.or(
            ExpectedConditions.visibilityOfElementLocated(validation),
            ExpectedConditions.urlContains("/login"),
            ExpectedConditions.urlContains("/home")
        ));
        return this;
    }

    /**
     * Returns true if a validation error is currently displayed.
     */
    public boolean hasValidationError() {
        try {
            return waitForVisible(validation).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public String getTextError() {
        return waitForVisible(validation).getText();
    }
}