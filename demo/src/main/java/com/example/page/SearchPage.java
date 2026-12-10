package com.example.page;
import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class SearchPage extends BasePage{
    private By inputSearch = By.cssSelector("input[placeholder='Search products...']");
    private By product_id3=By.cssSelector("a[href='/product/3']");
    private String baseString = "//h3[contains(translate(normalize-space(), 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'),'%s')]/ancestor::a[@href]";
    private String baseNameH1= "//h1[contains(translate(normalize-space(), 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'),'%s')]";
        public SearchPage(WebDriver driver)
        {
            super(driver);
        }
    public boolean clickProductFound(String Name)
    {  
        String nameD = Name.trim().toLowerCase();
        TypeInput(inputSearch,nameD);
        String finalCheck = String.format(baseString,nameD);
        String elementCheck= String.format(baseNameH1,nameD);
        try
        {
            waitForVisible(By.xpath(finalCheck)).click(); // explicity waits here 
            waitForVisible(By.xpath(elementCheck));
            return true;
        }catch(Exception e)
        {
            System.out.println(" System doesn't work ");
            return false;
        }         
    }
    

}
