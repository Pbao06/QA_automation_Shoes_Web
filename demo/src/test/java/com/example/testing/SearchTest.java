package com.example.testing;
import com.example.page.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.annotations.Test;
import static org.testng.Assert.*;
@Test(groups = {"smoke", "regression"})
public class SearchTest extends BaseTest {
    @Test
    public void search_specific()
    {
        openUrl("home");
        var search= new HomePage(driver).clickSearch();
        
        assertTrue(search.clickProductFound("Signature Leather Bag")," Fail idk exactly reasonable");
    }
}
