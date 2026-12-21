package com.example.testing;
import com.example.page.*;
import io.qameta.allure.Allure;
import org.testng.annotations.Test;
import static org.testng.Assert.*;
@Test(groups = {"regression"})
public class HomeTest extends BaseTest {

    
    @Test
    public void search_page()
    {
        driver.get("https://shoes-shop-bice.vercel.app/home");
        Allure.step("Open the search view", () -> new HomePage(driver).clickSearch());
        Allure.step("Verify the search page is displayed", () ->
                assertTrue(driver.getCurrentUrl().contains("Search")));
    }
    @Test
    public void Test_ProductDetail()
    {
        driver.get("https://shoes-shop-bice.vercel.app/home");

        new HomePage(driver).clickProductDetail(" Structured Chelsea Boot");
    }
}
