package com.example.testing;
import org.testng.annotations.BeforeSuite;
import org.testng.annotations.AfterSuite;
import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
public class BaseSuite {
    private ExtentReports extent;
    @BeforeSuite
    public void TestSuit()
    {
      System.out.println("===== BIG SHOES TEST SUITE STARTED =====");
      /*
      // 1. Define where the HTML report will be saved
        ExtentSparkReporter spark =
            new ExtentSparkReporter("test-output/BigShoesReport.html");

        // 2. Create the report manager
        extent = new ExtentReports();

        // 3. Connect the report manager to the HTML reporter
        extent.attachReporter(spark);

        // 4. Add project information
        extent.setSystemInfo("Project", "Big Shoes");
        extent.setSystemInfo("Framework", "Selenium + TestNG");

        System.out.println("Big Shoes Report Initialized");
      */
    }
    @AfterSuite
    public void After()
    {
         /*
         // Save the report
        if (extent != null) {
            extent.flush();
        }
        */

        System.out.println("Testing Done");
    }
}
