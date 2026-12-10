
package com.example.page.admin;
import com.example.page.*;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.example.models.admin.*;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class ProductEdit extends BasePage {

    private By ip_ProductName = By.xpath("//label[span[contains(text(), 'Product Name')]]//input");
    private By ip_Slug=By.xpath("//label[span[contains(text(), 'Slug')]]//input");
    private By ip_Desciption=By.xpath("//label[span[contains(text(), 'Description')]]//textarea"); 
    private By ip_Price=By.xpath("//label[span[contains(text(),'Price')]]//input");
    private By ip_SalePrice=By.xpath("//label[span[contains(text(),'Sale Price')]]//input");
    private By ip_Color= By.xpath("//label[span[contains(text(),'Color')]]//input");

    private By select_Brand=By.xpath("//label[span[contains(text(),'Brand')]]//select");
    private String option_Brand="//label[span[contains(text(),'Brand')]]//select //option[normalize-space()='value']";

    private By select_Cate=By.xpath("//label[span[contains(text(),'Category')]]//select");
    private String option_Cate="//label[span[contains(text(),'Category')]] //select //option[normalize-space()='value']";

    private By select_Status=By.xpath("//label[span[contains(text(),'Status')]]//select");

    // ===================== IMAGES (NEW) =====================

    // img attach file
    private By btn_File_Img=By.cssSelector("input[type='file']");

    // a card = a div that has a child div with img, and a child div with a Delete button
    private static final String CARD = "//div[div/img and div/button[normalize-space()='Delete']]";

    private By img_All     = By.xpath(CARD + "//img");
    private By img_Primary = By.xpath(CARD + "[.//span[normalize-space()='Primary']]//img");

    // card of ONE image, found by its src (relative locators start from here)
    private String cardXpath(String src) {
        return "//div[div/img[@src='" + src + "'] and div/button[normalize-space()='Delete']]";
    }

    // button -> save product 
    private By btn_Save_Product= By.xpath("//button[normalize-space()='Save Product']");

    public ProductEdit(WebDriver driver)
    {
        super(driver);
    }

    public ProductsAdminPage EditProduct(ProductEditClass data) {

        // read the id BEFORE saving (the URL changes after save)
        String url = driver.getCurrentUrl();
        String id = url.replaceAll(".*/products/(\\d+)/edit.*", "$1");
        System.out.println("Product id = " + id);   // should print only a number, like 7

        visiableClearThenSendData(ip_ProductName, data.getProductName());
        visiableClearThenSendData(ip_Slug, data.getSlug());
        visiableClearThenSendData(ip_Desciption, data.getDescription());
        
        // Tự động chuyển double/number sang String để sendKeys
        visiableClearThenSendData(ip_Price, String.valueOf(data.getPrice()));
        visiableClearThenSendData(ip_SalePrice, String.valueOf(data.getSalePrice()));
        
        clickSelectBrand(data.getBrand());
        clickSelectCategory(data.getCategory());

        // NEW: upload, then make the new image the primary one
        String newSrc = uploadBannerImage(data.getImg());
        setPrimary(newSrc);

        // driver.findElement(btn_Save_Product).click(); replace by below linecode 
        clickCentered(btn_Save_Product);
        // wait for the row of THIS product, not product 2
        wait.until(ExpectedConditions.visibilityOfElementLocated(
            By.xpath("//tr[@data-testid='product-row-" + id + "']")));
        
        return new ProductsAdminPage(driver);
    }
    public void clickCentered(By by) {
        WebElement el = waitForClickable(by);
        ((JavascriptExecutor) driver).executeScript(
            "arguments[0].scrollIntoView({block:'center'});", el);   // JS only moves the page
        el.click();                                                  // Selenium does a real click
    }

    public void clickSelectBrand(String value)
    {
        String dynamicOption=option_Brand.replace("value",value);
        By elementOption=By.xpath(dynamicOption);
        waitForVisible(select_Brand).click();
        driver.findElement(elementOption).click();
    }

    public void clickSelectCategory(String value)
    {
        String dynamicOption=option_Cate.replace("value",value);
        By elementOption=By.xpath(dynamicOption);
        waitForVisible(select_Cate).click();
        driver.findElement(elementOption).click();
    }

    public void clickSelectStatus(String value)
    {
        String staticOption="//label[span[contains(text(),'Status')]] //select //option[normalize-space()='value']";
        String DynamicOption=staticOption.replace("value",value);
        By addressOptionStatus= By.xpath(DynamicOption);
        waitForVisible(select_Status).click();
        driver.findElement(addressOptionStatus).click();
    }

    // ===================== IMAGE METHODS (NEW) =====================

    // 1. Upload: wait for an image whose src did not exist before. Returns that src.
    public String uploadBannerImage(String filePath) {
        List<String> before = new ArrayList<>();
        for (WebElement i : driver.findElements(img_All)) before.add(i.getDomAttribute("src"));

        driver.findElement(btn_File_Img).sendKeys(filePath);

        return wait.until(d -> {
            for (WebElement i : d.findElements(img_All)) {
                String s = i.getDomAttribute("src");
                if (!before.contains(s)) return s;     // new image found
            }
            return null;                               // not yet, keep waiting
        });
    }

    // 2. Make that image primary, then wait until its card shows the "Primary" badge
    public void setPrimary(String src) {
        String card = cardXpath(src);
        waitForClickable(By.xpath(card + "//button[normalize-space()='Set Primary']")).click();
        waitForVisible(By.xpath(card + "//span[normalize-space()='Primary']"));
    }

    // 3. Delete that image, then wait until its card is gone
    public void deleteImage(String src) {
        String card = cardXpath(src);
        waitForClickable(By.xpath(card + "//button[normalize-space()='Delete']")).click();
        wait.until(ExpectedConditions.invisibilityOfElementLocated(By.xpath(card)));
    }

    // 4. Which image is primary now
    public String getPrimarySrc() {
        return waitForVisible(img_Primary).getDomAttribute("src");
    }

    public boolean isDisplayImg() {
        return driver.findElement(img_Primary).isDisplayed();
    }

    // 5. Compare edit-page src with list-page src: only the real image url (url=... part)
    public static String originalUrl(String src) {
        Matcher m = Pattern.compile("url=([^&]+)").matcher(src);
        return m.find() ? URLDecoder.decode(m.group(1), StandardCharsets.UTF_8) : src;
    }
}