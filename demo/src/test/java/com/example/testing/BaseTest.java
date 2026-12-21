package com.example.testing;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.AfterMethod;

import io.github.bonigarcia.wdm.WebDriverManager;
import java.time.Duration;

import com.example.page.HomePage;
import com.example.page.LoginPage;
import com.example.testing.ConfigReader;
import io.qameta.allure.Step;

public class BaseTest {
    protected WebDriver driver;
    protected WebDriverWait wait;

    protected String urlbase;

    // Shared demo-environment credentials (not secrets).
    protected static final String ADMIN_EMAIL = "admin@example.com";
    protected static final String ADMIN_PASSWORD = "Admin@123";

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        urlbase = ConfigReader.getBaseUrl(); // no `new ConfigReader()` needed

        WebDriverManager.chromedriver().setup();
        ChromeOptions options = new ChromeOptions();
        boolean isHeadless = Boolean.parseBoolean(System.getProperty("headless", "false"));
        if (isHeadless) {
            options.addArguments("--headless=new");
            options.addArguments("--no-sandbox");
            options.addArguments("--disable-dev-shm-usage");
        }
        driver = new ChromeDriver(options);

        driver.manage().window().maximize();
        wait = new WebDriverWait(
            driver,
            Duration.ofSeconds(50)
        );
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    @Step("Open application page: {chunks}")
    public void openUrl(String chunks) {
        if (chunks == null || chunks.isBlank()) {
            driver.get(urlbase);
            return;
        }
        String normalizedBase = urlbase.endsWith("/") ? urlbase.substring(0, urlbase.length() - 1) : urlbase;
        String normalizedChunk = chunks.startsWith("/") ? chunks : "/" + chunks;
        driver.get(normalizedBase + normalizedChunk);
    }

    // Standard admin login shared by all admin tests; returns the landing page.
    @Step("Log in with the configured administrator account")
    protected HomePage loginAsAdmin() {
        openUrl("/login");
        return new LoginPage(driver).typeLogin(ADMIN_EMAIL, ADMIN_PASSWORD);
    }
}