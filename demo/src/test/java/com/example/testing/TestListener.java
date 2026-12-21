package com.example.testing;

import com.example.testing.BaseTest;
import com.example.testing.BaseFlowTest;
import io.qameta.allure.Allure;
import io.qameta.allure.Attachment;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class TestListener implements ITestListener {

    private static final Path SCREENSHOT_DIR = Paths.get("test-output", "screenshots");
    private static final DateTimeFormatter TIMESTAMP =
            DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS");

    static {
        try {
            Files.createDirectories(SCREENSHOT_DIR);
        } catch (IOException e) {
            System.err.println("WARNING: Could not create screenshot directory: " + e.getMessage());
        }
    }

    @Override
    public void onTestStart(ITestResult result) {
        System.out.println("[TestListener] START: " + getTestName(result));
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        System.out.println("[TestListener] PASSED: " + getTestName(result));
    }

    @Override
    public void onTestFailure(ITestResult result) {
        String testName = getTestName(result); //get method object test 
        System.out.println("[TestListener] FAILED: " + testName);

        WebDriver driver = getDriver(result); // get the driver from instance 
        if (driver != null) {
            String screenshotPath = captureScreenshot(driver, testName);
            if (screenshotPath != null) {
                attachScreenshotToAllure(screenshotPath, testName);
            }
        }
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        System.out.println("[TestListener] SKIPPED: " + getTestName(result));
    }

    @Override
    public void onTestFailedButWithinSuccessPercentage(ITestResult result) {
        // Not used
    }

    @Override
    public void onStart(ITestContext context) {
        System.out.println("[TestListener] Suite started: " + context.getName());
    }

    @Override
    public void onFinish(ITestContext context) {
        System.out.println("[TestListener] Suite finished: " + context.getName());
    }

    /* ------------------------------------------------------------------ */
    /* Helpers                                                            */
    /* ------------------------------------------------------------------ */

    private String getTestName(ITestResult result) {
        String className = result.getTestClass() != null
                ? result.getTestClass().getRealClass().getSimpleName()
                : "UnknownClass";
        return className + "." + result.getMethod().getMethodName();
    }

    /**
     * Safely retrieves the WebDriver from the test instance.
     * Supports both BaseTest (@BeforeMethod) and BaseFlowTest (@BeforeClass).
     * Never throws; returns null if driver is unavailable.
     */
    private WebDriver getDriver(ITestResult result) {
        Object instance = result.getInstance();
        if (instance == null) {
            return null;
        }

        WebDriver driver = null;

        if (instance instanceof BaseTest) {
            driver = ((BaseTest) instance).driver;
        } else if (instance instanceof BaseFlowTest) {
            driver = ((BaseFlowTest) instance).driver; // get the driver field inside object
        }

        if (driver == null) {
            return null;// 
        }

        // Verify the driver is still usable (not closed/quit)
        try {
            driver.getTitle();
            return driver;
        } catch (WebDriverException e) {
            System.err.println("[TestListener] WebDriver is not usable: " + e.getMessage());
            return null;
        }
    }
    /**
     * Captures a screenshot using TakesScreenshot.
     * Returns the absolute file path, or null on any failure.
     * Screenshot failures must never interrupt TestNG execution.
     */
    private String captureScreenshot(WebDriver driver, String testName) {
        if (!(driver instanceof TakesScreenshot)) { // check driver does it support ? 
            System.err.println("[TestListener] WebDriver does not support TakesScreenshot");
            return null;
        }
        // setting name cho img  -> fileName = tenMethod + time(at the moment) + .png
        String timestamp = LocalDateTime.now().format(TIMESTAMP);
        String safeTestName = sanitizeFileName(testName); // standardlize name -> clean 
        String fileName = safeTestName + "_" + timestamp + ".png";
        Path screenshotFile = SCREENSHOT_DIR.resolve(fileName);// duong dan luu file 
        //private static final Path SCREENSHOT_DIR = Paths.get("test-output", "screenshots");
            try {
                byte[] screenshotBytes = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES); // chup anh luu o dang bytes
                Files.write(screenshotFile, screenshotBytes); // chinh thuc luu vao  dia chi + bytes 
                return screenshotFile.toAbsolutePath().toString(); // return path absolutePath
            } catch (WebDriverException e) { // bug when screenshot 
                System.err.println("[TestListener] Screenshot capture failed (WebDriver): " + e.getMessage());
                return null;
            } catch (IOException e) {// bug when fail at saving to disk 
                System.err.println("[TestListener] Screenshot capture failed (IO): " + e.getMessage());
                return null;
            }
    }

    /**
     * Attaches the screenshot to the Allure report as image/png.
     * Failures here are swallowed so they never break reporting.
     */
    @Attachment(value = "{0}", fileExtension = ".png", type = "image/png")
    private byte[] attachScreenshot(String path) {
        try (InputStream is = new FileInputStream(path)) {
            return is.readAllBytes();
        } catch (IOException e) {
            System.err.println("[TestListener] Could not attach screenshot to Allure: " + e.getMessage());
            return new byte[0];
        }
    }

    private void attachScreenshotToAllure(String screenshotPath, String testName) {
        try {
            Allure.addAttachment(testName, "image/png", new FileInputStream(screenshotPath), ".png");
        } catch (IOException e) {
            System.err.println("[TestListener] Allure attachment failed: " + e.getMessage());
        }
    }

    private String sanitizeFileName(String name) {
        return name.replaceAll("[^a-zA-Z0-9._-]", "_");
    }
}
