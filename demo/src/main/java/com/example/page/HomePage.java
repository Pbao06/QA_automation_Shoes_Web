package com.example.page;
import com.example.page.admin.*;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.By;

public class HomePage extends BasePage {
    private By cardProduct = By.cssSelector("a[href='/product/4']");
    private By searchIcon= By.cssSelector("a[aria-label='Search']");
    private String baseName ="//h3[contains(translate(normalize-space(), 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'),'%s')]/ancestor::article//a[@href][1]";
    private By accountIcon=By.cssSelector("button[aria-label='Account']");
    private By accountDropDown=By.xpath("//a[@href='/admin' and normalize-space()='Admin']");

    public HomePage(WebDriver driver) {
        super(driver);
    }

    public ProductDetail clickProductDetail(String NamePara) {
        String solvedName=NamePara.trim().toLowerCase();
        String finalString = String.format(baseName,solvedName);
        waitForClickable(By.xpath(finalString)).click();
        String baseTitle= "//h1[contains(translate(normalize-space(), 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'),'%s')]";
        String finalTitle=String.format(baseTitle,solvedName);
         waitForVisible(By.xpath(finalTitle));
        return new ProductDetail(driver);
    }
    public SearchPage clickSearch()
    {
        waitForClickable(searchIcon).click();
        wait.until(ExpectedConditions.urlContains("/search"));
        return new SearchPage(driver);
    }
    public DashBoardPage clickAdmin()
    {
         TypeClick(accountIcon);
         waitForClickable(accountDropDown).click();
         wait.until(ExpectedConditions.urlContains("/admin")); 
        return new DashBoardPage(driver);
    }
}
