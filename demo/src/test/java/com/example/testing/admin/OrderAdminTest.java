package com.example.testing.admin;

import com.example.testing.*;
import com.example.models.Checkout;
import com.example.models.CheckoutData;
import com.example.page.*;
import com.example.page.admin.OrderAdminPage;

import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import static org.testng.Assert.*;


public class OrderAdminTest extends BaseTest {

        @DataProvider(name = "CheckoutValidData")
        public Object[][] getRegisterErrorData() {
                return new Object[][] {
                                { new Checkout("Valid", "Phan", "Bao@example.com", " Phan Dinh Phung Q1 district",
                                                "Ho Chi Minh", "232",
                                                "United Kingdom", "PayPal", null)
                                }
                };
        }

        @Test(groups = {"smoke", "regression"})
        public void check_Url() {
                openUrl("/login");
                var test = new LoginPage(driver).typeLogin("admin@example.com", "Admin@123").clickAdmin().clickOrder();
                assertTrue(driver.getCurrentUrl().contains("/order"));
        }

        @Test(dataProvider = "CheckoutValidData",groups={"wip"})
        public void smoke_testing(Checkout data) {

                openUrl("/login"); // Navigate to base URL + /login

                ProductDetail productDetail = new LoginPage(driver)
                                .typeLogin("admin@example.com", "Admin@123")
                                .clickProductDetail("Structured Chelsea Boot")
                                .clickChooseSize()
                                .clickAddToCart();

                // 1. Capture initial badge count
                int initialCount = productDetail.getCartBadgeCount();

                // 2. Add to cart again and verify badge increments
                productDetail.clickAddToCart()
                                .verifyBadgeIncremented(initialCount);

                // 3. Navigate to Cart -> Checkout -> Fill order info & Submit
                var checkoutPage = productDetail.clickCart()
                                .clickCheckout();
                CheckoutData checkout = checkoutPage.getInfoProduct();

                OrderAdminPage orderPage = checkoutPage.TypeInfomation(data.getFirstName(), data.getLastName(),
                                data.getEmail(), data.getAddress(),
                                data.getCity(), data.getPostalCode(), data.getCountry(), data.getPaymentMethod(),
                                data.getErrorMessage()).clickAdmin().clickOrder();
                assertTrue(orderPage.filterStatus("pending"), " Something crash we can not solve this ");
        }

        @Test(groups = {"smoke", "regression"})
        public void smokeTestChangeStatus() {
                openUrl("/login");
                OrderAdminPage orderPage = new LoginPage(driver).typeLogin("admin@example.com", "Admin@123")
                                .clickAdmin().clickOrder();
                assertTrue(orderPage.changeStatus(203, "Processing"), " not success something happened not as wwe expect "); 
        }
}
