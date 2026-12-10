package com.example.testing;
import org.testng.asserts.SoftAssert;
import com.example.page.*;
import com.example.models.*;
import com.example.utils.PriceUtils;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import static org.testng.Assert.*;

@Test(groups = {"regression"})
public class OrderTesting extends BaseTest {
    @DataProvider(name = "CheckoutValidData")
    public Object[][] getRegisterErrorData()
     {
        return new Object[][] {
                { new Checkout("Valid", "Phan", "Bao@example.com", " Phan Dinh Phung Q1 district", "Ho Chi Minh", "232",
                        "United Kingdom", "PayPal",null) 
                 }
     };
    }
//     @Test(dataProvider = "CheckoutValidData")
//     public void order_Test_Tab(Checkout data)
//     {
//          openUrl("/login"); // Navigate to base URL + /login

//         ProductDetail productDetail = new LoginPage(driver)
//                 .typeLogin("admin@example.com", "Admin@123")
//                 .clickProductDetail("Structured Chelsea Boot")
//                 .clickChooseSize()
//                 .clickAddToCart();

//         // 1. Capture initial badge count
//         int initialCount = productDetail.getCartBadgeCount();

//         // 2. Add to cart again and verify badge increments
//         productDetail.clickAddToCart()
//                 .verifyBadgeIncremented(initialCount);

//         // 3. Navigate to Cart -> Checkout -> Fill order info & Submit
//          var checkoutPage=productDetail.clickCart()
//                 .clickCheckout();
//         CheckoutData checkout=checkoutPage.getInfoProduct();

//         var order_check_othertab=checkoutPage.TypeInfomation(data.getFirstName(), data.getLastName(), data.getEmail(), data.getAddress(),
//                 data.getCity(), data.getPostalCode(), data.getCountry(), data.getPaymentMethod(),
//                 data.getErrorMessage()).clickOrderPage().checkOtherTabError();
//         assertTrue(order_check_othertab," lol wrong");
//     }

    @Test(dataProvider = "CheckoutValidData") // <-- This connects the DataProvider to the test
    public void testInformationMatchs(Checkout data) {

        openUrl("/login"); // Navigate to base URL + /login

        ProductDetail productDetail = new LoginPage(driver)
                .typeLogin("admin@example.com", "Admin@123")
                .clickProductDetail("Signature Leather Bag")
                .clickChooseSize()
                .clickAddToCart();

        // 1. Capture initial badge count
        int initialCount = productDetail.getCartBadgeCount();

        // 2. Add to cart again and verify badge increments
        productDetail.clickAddToCart()
                .verifyBadgeIncremented(initialCount);

        // 3. Navigate to Cart -> Checkout -> Fill order info & Submit
         CheckoutPage checkoutPage=productDetail.clickCart()
                .clickCheckout();
        CheckoutData expected=checkoutPage.getInfoProduct();

        checkoutPage.TypeInfomation(data.getFirstName(), data.getLastName(), data.getEmail(), data.getAddress(),
        data.getCity(), data.getPostalCode(), data.getCountry(), data.getPaymentMethod(),
        data.getErrorMessage());
        String orderCode = checkoutPage.getOrderCode();
        OrderCustomerPage orderPage= checkoutPage.clickOrderPage();
        System.out.println("ACTUAL: [" + orderPage.getTotal(orderCode) + "]");
        System.out.println("EXPECTED TEXT: [" + expected.getTotalPrice() + "]");

        SoftAssert soft = new SoftAssert();                          // 3. check every field
        soft.assertEquals(orderPage.getStatus(orderCode).toLowerCase(), "pending", "Status");
        soft.assertEquals(orderPage.getName(orderCode).toLowerCase(), expected.getName().trim().toLowerCase(), "Product name");
        soft.assertEquals(orderPage.getSize(orderCode), expected.getSize(), "Size");
        soft.assertEquals(orderPage.getQuantity(orderCode), expected.getQuantity(), "Quantity");
        soft.assertEquals(orderPage.getTotal(orderCode), PriceUtils.toNumber(expected.getTotalPrice()), 0.01, "Total price");
        // soft.assertEquals(orderPage.isOrderOnlyInTab(orderCode,"pending"));
        soft.assertAll();
        
        
    }
}
