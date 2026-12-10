package com.example.page.admin;

import com.example.page.*;
import com.example.models.admin.*;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;

public class ProductsAdminPage extends BasePage {
    // this was refactored 
    // ===================== BASE LOCATORS =====================

    // Row found by NAME (name must be lowercase, see row(name))
    private static final String ROW = "//p[contains(translate(text(), 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), '%s')]"
            + "/ancestor::tr[starts-with(@data-testid, 'product-row-')][1]";

    // Row found by ID (used when we already know the id)
    private static final String ROW_BY_ID = "//tr[@data-testid='product-row-%d']";

    // Suffixes: always RELATIVE to a row xpath
    private static final String SLUG = "//p[2]";
    private static final String NAME = "//p[1]";
    private static final String BRAND = "/td[2]";
    private static final String CATEGORY = "/td[3]";
    private static final String SALE_PRICE = "/td[4]//span[1]"; // bold
    private static final String PRICE = "/td[4]//span[2]"; // strikethrough
    private static final String EDIT = "//a[contains(@href,'/edit')]";
    private static final String DELETE = "//button[@aria-label='Delete product']";

    // ===================== OTHER LOCATORS =====================

    private By deleteButtonModel = By.xpath(" //button[normalize-space()='Delete']");
    private By newProductBtn = By.cssSelector("a[href='/admin/products/new']");

    // ===================== LOCATOR HELPERS =====================

    private String row(String name) {
        return String.format(ROW, name.toLowerCase().trim());
    }

    private String rowId(int id) {
        return String.format(ROW_BY_ID, id);
    }

    // by name
    private By rowBy(String name) {
        return By.xpath(row(name));
    }

    private By slugBy(String name) {
        return By.xpath(row(name) + SLUG);
    }

    private By brandBy(String name) {
        return By.xpath(row(name) + BRAND);
    }

    private By categoryBy(String name) {
        return By.xpath(row(name) + CATEGORY);
    }

    private By salePriceBy(String name) {
        return By.xpath(row(name) + SALE_PRICE);
    }

    private By priceBy(String name) {
        return By.xpath(row(name) + PRICE);
    }

    private By editBy(String name) {
        return By.xpath(row(name) + EDIT);
    }

    private By deleteBy(String name) {
        return By.xpath(row(name) + DELETE);
    }

    // read text of an element
    private String text(By by) {
        return waitForVisible(by).getText().trim();
    }

    public ProductsAdminPage(WebDriver driver) {
        super(driver);
    }

    // ===================== DELETE =====================

    public boolean deleteProductPre(int id) // id user want to delete
    {
        waitForVisible(By.xpath(rowId(id) + DELETE)).click();
        waitForVisible(deleteButtonModel).click();
        WebDriverWait waitTemp = new WebDriverWait(
                driver,
                Duration.ofSeconds(50));
        try {
            return waitTemp.until(ExpectedConditions.invisibilityOfElementLocated(By.xpath(rowId(id))));
        } catch (TimeoutException e) {
            return false;
        }
    }

    public void clickDelete(String name) {
        waitForClickable(deleteBy(name)).click();
        waitForVisible(deleteButtonModel).click();
    }

    // ===================== GETTERS BY NAME =====================

    public String getBrand(String name) {
        return text(brandBy(name));
    }

    public String getCategory(String name) {
        return text(categoryBy(name));
    }

    public String getSlug(String name) {
        return text(slugBy(name));
    }

    public String getSalePrice(String name) {
        return text(salePriceBy(name));
    }

    public String getPrice(String name) {
        return text(priceBy(name));
    }

    public int getProductId(String name) {
        String testId = waitForVisible(rowBy(name)).getAttribute("data-testid"); // product-row-7
        return Integer.parseInt(testId.replace("product-row-", ""));
    }

    // ===================== NAVIGATION =====================

    public ProductNew clickAddProduct() {
        waitForClickable(newProductBtn).click();
        // wait until any element of product new page
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//h1[contains(text(),'New Product')]")));
        return new ProductNew(driver);
    }

    public ProductEdit clickProductEdit(String name) {
        int id = getProductId(name); // read id BEFORE clicking
        waitForClickable(editBy(name)).click();
        wait.until(ExpectedConditions.urlContains("/products/" + id + "/edit"));
        return new ProductEdit(driver);
    }

    // ===================== CHECKS =====================

    private String formatCurrency(double amount) {
        return String.format("$%.2f", amount);
    }

    // Same signature as before. Row is found by the NEW product name (after edit).
    public boolean isEditSuccess(ProductEditClass data) {
        String name = data.getProductName();

        String actualSlug = getSlug(name).toLowerCase();
        String actualBrand = getBrand(name).toLowerCase();
        String actualCate = getCategory(name).toLowerCase();
        String actualPrice = getPrice(name);
        String actualSalePrice = getSalePrice(name);

        String expectedSlug = data.getSlug().trim().toLowerCase();
        String expectedBrand = data.getBrand().trim().toLowerCase();
        String expectedCategory = data.getCategory().trim().toLowerCase();
        String expectedPrice = formatCurrency(data.getPrice());
        String expectedSalePrice = formatCurrency(data.getSalePrice());

        // the name is already proven by finding the row, so we check the rest
        if (!actualSlug.contains(expectedSlug)) {
            System.err.printf("❌ SLUG LỆCH | Expected: '%s' | Actual UI: '%s'%n", expectedSlug, actualSlug);
            return false;
        }
        if (!actualBrand.contains(expectedBrand)) {
            System.err.printf("❌ BRAND LỆCH | Expected: '%s' | Actual UI: '%s'%n", expectedBrand, actualBrand);
            return false;
        }
        if (!actualCate.contains(expectedCategory)) {
            System.err.printf("❌ CATEGORY LỆCH | Expected: '%s' | Actual UI: '%s'%n", expectedCategory, actualCate);
            return false;
        }
        if (!actualPrice.contains(expectedPrice)) {
            System.err.printf("❌ PRICE LỆCH | Expected: '%s' | Actual UI: '%s'%n", expectedPrice, actualPrice);
            return false;
        }
        if (!actualSalePrice.contains(expectedSalePrice)) {
            System.err.printf("❌ SALE PRICE LỆCH | Expected: '%s' | Actual UI: '%s'%n", expectedSalePrice,
                    actualSalePrice);
            return false;
        }
        return true;
    }

    // Count total products shown in the table
    public int getProductCount() {
        wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(
                By.cssSelector("tr[data-testid^='product-row-']")));
        return driver.findElements(
                By.cssSelector("tr[data-testid^='product-row-']")).size(); // use size because it is list (findElements)
    }

    // Find a product's ID by its name (exact match); returns -1 if not found
    public int findProductIdByName(String productName) {
        List<WebElement> rows = driver.findElements(
                By.cssSelector("tr[data-testid^='product-row-']"));
        for (WebElement row : rows) {
            String testId = row.getAttribute("data-testid");
            int productId = Integer.parseInt(testId.replace("product-row-", ""));
            WebElement nameElement = row.findElement(By.xpath(".//p[1]"));
            if (nameElement.getText().trim().equals(productName)) {
                return productId;
            }
        }
        return -1;
    }

    // compare one field (case-insensitive), print the same error format as before
    private boolean sameText(String label, String expected, String actual) {
        if (!actual.equalsIgnoreCase(expected)) {
            System.err.printf("❌ %s LỆCH | Expected: '%s' | Actual: '%s'%n", label, expected, actual);
            return false;
        }
        return true;
    }

    // Verify new product was added: count increased by 1 AND all fields match
    public boolean checkNewProduct(NewProduct data, int countBefore) {
        // 1. Verify count increased by 1
        int countAfter = getProductCount();
        if (countAfter != countBefore + 1) {
            System.err.printf("❌ COUNT LỆCH | Expected: %d | Actual: %d%n", countBefore + 1, countAfter);
            return false;
        }

        // 2. Find product by name (exact) -> id, then use the row by id
        int productId = findProductIdByName(data.getName());
        if (productId == -1) {
            System.err.printf("❌ SẢN PHẨM KHÔNG TÌM THẤY | Name: '%s'%n", data.getName());
            return false;
        }
        String row = rowId(productId);

        // 3. Verify fields
        if (!sameText("NAME", data.getName(), text(By.xpath(row + NAME))))
            return false;
        if (!sameText("SLUG", data.getSlug(), text(By.xpath(row + SLUG))))
            return false;
        if (!sameText("BRAND", data.getBrand(), text(By.xpath(row + BRAND))))
            return false;
        if (!sameText("CATEGORY", data.getCategory(), text(By.xpath(row + CATEGORY))))
            return false;

        // Price: span[1] = sale price (bold), span[2] = regular price (strikethrough)
        if (!sameText("SALE PRICE", formatCurrency(data.getSalePrice()), text(By.xpath(row + SALE_PRICE))))
            return false;
        if (!sameText("REGULAR PRICE", formatCurrency(data.getPrice()), text(By.xpath(row + PRICE))))
            return false;

        return true;
    }
}