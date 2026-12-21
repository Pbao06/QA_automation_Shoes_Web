package com.example.testing;
import com.example.page.*;
import io.qameta.allure.Allure;
import org.testng.annotations.Test;
import static org.testng.Assert.*;

@Test(groups = {"smoke", "regression"})
public class ProductDetailTest extends BaseTest {
    @Test
    public void Flow_AddToCart_() 
    {
        openUrl("/login"); // get driver at baselink + login home 
        final ProductDetail[] productDetailHolder = new ProductDetail[1];
        Allure.step("Log in and add the selected product to the cart", () ->
                productDetailHolder[0] = new LoginPage(driver)
                        .typeLogin("admin@example.com", "Admin@123")
                        .clickProductDetail("Structured Chelsea Boot")
                        .clickChooseSize()
                        .clickAddToCart());

        ProductDetail productDetail = productDetailHolder[0];
        //  wait.until(ExpectedConditions.urlContains("/home"));
        // 2. Capture initial badge count (e.g., 2)
        int initialCount = productDetail.getCartBadgeCount(); // getting current number on icon bag 
        Allure.step("Add the product again and verify the cart badge increments", () -> {
            productDetail.clickAddToCart()
                    .verifyBadgeIncremented(initialCount);
            int updatedCount = productDetail.getCartBadgeCount(); // this is new number when updated
            assertEquals(updatedCount, initialCount + 1, " Not success ");
        });
    }
}
