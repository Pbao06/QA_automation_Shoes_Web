package com.example.testing.api.tests.order;

import com.example.testing.api.base.BaseApiTest;
import com.example.testing.api.helpers.AuthHelper;
import com.example.testing.api.helpers.CartAssertions;
import com.example.testing.api.helpers.CartHelper;
import com.example.testing.api.helpers.CartResponseReader;
import com.example.testing.api.helpers.OrderHelper;
import com.example.testing.api.helpers.OrderResponseReader;
import com.example.testing.api.helpers.ProductHelper;
import com.example.testing.api.models.order.OrderTestData;
import com.example.testing.api.models.order.OrderTestData.Input;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.HashMap;
import java.util.Map;

import static io.restassured.RestAssured.given;

public class OrderTest extends BaseApiTest {

    private static final String ORDERS_ENDPOINT = "/api/orders";
    private static final double SHIPPING_FEE = 30000.0;

    @DataProvider(name = "checkoutSuccessDataProvider")
    public Object[][] checkoutSuccessDataProvider() {
        return new Object[][] {
            { new OrderTestData("ORDER-CHECKOUT-01", "Checkout cart with valid shipping info", Input.SUCCESS,
                    201, "Tạo đơn hàng thành công") }
        };
    }

    @Test(dataProvider = "checkoutSuccessDataProvider")
    public void checkoutSuccessScenario(OrderTestData testData) {
        AuthHelper.AuthData auth = AuthHelper.registerAndLogin(spec); // login as a quests 
        int quantity = 1;
        ProductHelper.ProductVariant variant = ProductHelper.findAvailableVariant(spec, auth, quantity);
        int variantId = variant.id();
        int stockBefore = variant.stockQuantity();
        Integer orderId = null;

        try {
            CartHelper.addTestItem(spec, auth, variantId);

            Response response = OrderHelper.checkout(spec, auth, buildValidCheckoutBody());
            Assert.assertEquals(response.statusCode(), testData.getExpectedStatus());
            CartAssertions.assertSuccess(response, testData.getExpectedMessage());

            orderId = OrderResponseReader.orderId(response);// get id of package 
            Assert.assertNotNull(orderId, "Checkout response should return data.id.");
            Assert.assertEquals(OrderResponseReader.status(response), "Pending");
            Assert.assertEquals(OrderResponseReader.paymentStatus(response), "Unpaid");

            Double shippingFee = OrderResponseReader.shippingFee(response);
            Double subtotal = OrderResponseReader.subtotal(response);
            Double totalAmount = OrderResponseReader.totalAmount(response);
            Assert.assertNotNull(shippingFee, "Checkout response should return shippingFee.");
            Assert.assertNotNull(subtotal, "Checkout response should return subtotal or order items.");
            Assert.assertNotNull(totalAmount, "Checkout response should return totalAmount.");
            Assert.assertEquals(shippingFee, SHIPPING_FEE, 0.01);
            Assert.assertEquals(totalAmount, subtotal + SHIPPING_FEE, 0.01);

            int stockAfter = ProductHelper.getVariantStock(spec, auth, variantId);
            Assert.assertEquals(stockAfter, stockBefore - quantity);

            Response cartAfter = CartHelper.getCart(spec, auth);
            Assert.assertTrue(CartResponseReader.intList(cartAfter, "data.items.id").isEmpty(),
                    "Cart should be empty after successful checkout.");
        } finally {
            OrderHelper.cancelIfPending(spec, auth, orderId);// cancel the order 
            CartHelper.removeTestItemIfPresent(spec, auth, variantId); // remove the variant if exist 
        }
    }

    private Map<String, Object> buildValidCheckoutBody() {
        Map<String, Object> body = new HashMap<>();
        body.put("recipientName", "Nguyen Van A");
        body.put("phoneNumber", "0901234567");
        body.put("street", "123 Le Loi");
        body.put("city", "Ho Chi Minh");
        body.put("state", "Ho Chi Minh");
        body.put("postalCode", "700000");
        body.put("country", "Vietnam");
        body.put("paymentMethod", "COD");
        return body;
    }

    @DataProvider(name = "checkoutAuthDataProvider") // tokennnn 
    public Object[][] checkoutAuthDataProvider() {
        return new Object[][] {
            { new OrderTestData("ORDER-CHECKOUT-02", "Checkout without token", Input.MISSING_TOKEN, 401, null) },
            { new OrderTestData("ORDER-CHECKOUT-03", "Checkout with invalid token", Input.INVALID_TOKEN, 401, null) },
            { new OrderTestData("ORDER-CHECKOUT-04", "Checkout with mismatched userId", Input.USER_ID_MISMATCH,
                    403, "Bạn không có quyền truy cập dữ liệu người dùng này.") }
        };
    }

    @Test(dataProvider = "checkoutAuthDataProvider")
    public void checkoutAuthScenarios(OrderTestData testData) {
        AuthHelper.AuthData auth = AuthHelper.login(spec);
        int targetUserId = auth.userId();
        RequestSpecification request = given().spec(spec).body(buildValidCheckoutBody());

        if (testData.getInput() == Input.INVALID_TOKEN) {
            request.header("Authorization", "Bearer invalid-token-" + System.nanoTime()); // fake wrong token 
        } else if (testData.getInput() == Input.USER_ID_MISMATCH) {
            request = AuthHelper.authenticatedRequest(spec, auth)
                    .body(buildValidCheckoutBody());
            targetUserId = auth.userId() + 1;
        }

        Response response = request.post(ORDERS_ENDPOINT + "/" + targetUserId)
                .then()
                .statusCode(testData.getExpectedStatus())
                .extract().response();

        if (testData.getExpectedMessage() != null) {
            CartAssertions.assertError(response, testData.getExpectedMessage());
        }
    }

    @DataProvider(name = "checkoutValidationDataProvider")
    public Object[][] checkoutValidationDataProvider() {
        return new Object[][] {
            { new OrderTestData("ORDER-CHECKOUT-05", "Checkout with empty cart", Input.EMPTY_CART,
                    400, "Giỏ hàng của bạn đang trống") },
            { new OrderTestData("ORDER-CHECKOUT-06", "Checkout with nonexistent addressId", Input.INVALID_ADDRESS_ID,
                    404, "Không tìm thấy địa chỉ giao hàng") },
            { new OrderTestData("ORDER-CHECKOUT-07", "Checkout missing recipientName", Input.MISSING_RECIPIENT,
                    400, "Vui lòng nhập tên người nhận") },
            { new OrderTestData("ORDER-CHECKOUT-08", "Checkout missing street", Input.MISSING_STREET,
                    400, "Vui lòng nhập địa chỉ cụ thể") },
            { new OrderTestData("ORDER-CHECKOUT-09", "Checkout missing city", Input.MISSING_CITY,
                    400, "Vui lòng nhập thành phố") },
            { new OrderTestData("ORDER-CHECKOUT-10", "Checkout missing country", Input.MISSING_COUNTRY,
                    400, "Vui lòng nhập quốc gia") }
        };
    }

    @Test(dataProvider = "checkoutValidationDataProvider")
    public void checkoutValidationScenarios(OrderTestData testData) {
        AuthHelper.AuthData auth = AuthHelper.login(spec);
        Response initialCart = CartHelper.getCart(spec, auth);
        if (!CartResponseReader.intList(initialCart, "data.items.id").isEmpty()) {
            throw new SkipException("Checkout validation is skipped to preserve pre-existing cart items.");
        }

        if (testData.getInput() == Input.EMPTY_CART) {
            Response response = OrderHelper.checkout(spec, auth, buildValidCheckoutBody());
            Assert.assertEquals(response.statusCode(), testData.getExpectedStatus());
            CartAssertions.assertError(response, testData.getExpectedMessage());
            return;
        }

        ProductHelper.ProductVariant variant = ProductHelper.findAvailableVariant(spec, auth, 1);
        int stockBefore = variant.stockQuantity();
        try {
            int cartItemId = CartHelper.addTestItem(spec, auth, variant.id());
            Map<String, Object> body = buildCheckoutBodyForInput(testData.getInput());

            Response response = OrderHelper.checkout(spec, auth, body);
            Assert.assertEquals(response.statusCode(), testData.getExpectedStatus());
            CartAssertions.assertError(response, testData.getExpectedMessage());

            // Transaction must roll back: cart item and stock remain unchanged
            Assert.assertEquals(CartResponseReader.getItemQuantity(CartHelper.getCart(spec, auth), cartItemId),
                    Integer.valueOf(1));
            Assert.assertEquals(ProductHelper.getVariantStock(spec, auth, variant.id()), stockBefore);
        } finally {
            CartHelper.removeTestItemIfPresent(spec, auth, variant.id());
        }
    }

    @DataProvider(name = "checkoutStockDataProvider")
    public Object[][] checkoutStockDataProvider() {
        return new Object[][] {
            { new OrderTestData("ORDER-CHECKOUT-11", "Checkout with insufficient variant stock",
                    Input.INSUFFICIENT_STOCK, 400, "không đủ hàng") }
        };
    }

    @Test(dataProvider = "checkoutStockDataProvider")
    public void checkoutInsufficientStockScenario(OrderTestData testData) {
        AuthHelper.AuthData userA = AuthHelper.registerAndLogin(spec);
        AuthHelper.AuthData userB = AuthHelper.registerAndLogin(spec);
        ProductHelper.ProductVariant variant = ProductHelper.findAvailableVariant(spec, userA, 2);
        int initialStock = variant.stockQuantity();
        Integer helperOrderId = null;

        try {
            int userACartItemId = CartHelper.addTestItem(spec, userA, variant.id(), 2);

            // User B buys (initialStock - 1) so remaining stock becomes 1, below User A's quantity of 2
            helperOrderId = createPendingOrder(userB, variant.id(), initialStock - 1);
            int remainingStock = ProductHelper.getVariantStock(spec, userA, variant.id());
            Assert.assertEquals(remainingStock, 1);

            Response response = OrderHelper.checkout(spec, userA, buildValidCheckoutBody());
            Assert.assertEquals(response.statusCode(), testData.getExpectedStatus());
            Assert.assertEquals(response.jsonPath().getBoolean("success"), false);
            String message = response.jsonPath().getString("message");
            Assert.assertNotNull(message);
            Assert.assertTrue(message.contains(testData.getExpectedMessage()) && message.contains("trong kho."),
                    "Expected insufficient stock message, got: " + message);

            Assert.assertEquals(CartResponseReader.getItemQuantity(CartHelper.getCart(spec, userA), userACartItemId),
                    Integer.valueOf(2));
            Assert.assertEquals(ProductHelper.getVariantStock(spec, userA, variant.id()), remainingStock);
        } finally {
            OrderHelper.cancelIfPending(spec, userB, helperOrderId);
            CartHelper.removeTestItemIfPresent(spec, userA, variant.id());
            CartHelper.removeTestItemIfPresent(spec, userB, variant.id());
        }
    }

    @DataProvider(name = "getOrderDataProvider")
    public Object[][] getOrderDataProvider() {
        return new Object[][] {
            { new OrderTestData("ORDER-GET-01", "Get existing order belonging to user", Input.SUCCESS,
                    200, "Lấy chi tiết đơn hàng thành công") },
            { new OrderTestData("ORDER-GET-02", "Get nonexistent order", Input.NONEXISTENT_ORDER,
                    404, "Không tìm thấy đơn hàng") },
            { new OrderTestData("ORDER-GET-03", "Get another user's order using own userId", Input.OTHER_USER_ORDER,
                    404, "Không tìm thấy đơn hàng") },
            { new OrderTestData("ORDER-GET-04", "Get another user's order using other userId in URL",
                    Input.OTHER_USER_ID_IN_URL, 403, "Bạn không có quyền truy cập dữ liệu người dùng này.") }
        };
    }

    @Test(dataProvider = "getOrderDataProvider")
    public void getOrderScenarios(OrderTestData testData) {
        AuthHelper.AuthData userA = AuthHelper.registerAndLogin(spec);

        if (testData.getInput() == Input.NONEXISTENT_ORDER) {
            int unusedOrderId = OrderHelper.findUnusedOrderId(spec, userA);
            Response response = OrderHelper.getOrder(spec, userA, unusedOrderId);
            Assert.assertEquals(response.statusCode(), testData.getExpectedStatus());
            CartAssertions.assertError(response, testData.getExpectedMessage());
            return;
        }

        if (testData.getInput() == Input.SUCCESS) {
            ProductHelper.ProductVariant variant = ProductHelper.findAvailableVariant(spec, userA, 1);
            Integer orderId = null;
            try {
                orderId = createPendingOrder(userA, variant.id(), 1);
                Response response = OrderHelper.getOrder(spec, userA, orderId);
                Assert.assertEquals(response.statusCode(), testData.getExpectedStatus());
                CartAssertions.assertSuccess(response, testData.getExpectedMessage());
                Assert.assertEquals(OrderResponseReader.orderId(response), orderId);
                Assert.assertEquals(OrderResponseReader.status(response), "Pending");
                Assert.assertEquals(OrderResponseReader.paymentStatus(response), "Unpaid");
                Assert.assertEquals(OrderResponseReader.totalAmount(response),
                        OrderResponseReader.subtotal(response) + SHIPPING_FEE, 0.01);
            } finally {
                OrderHelper.cancelIfPending(spec, userA, orderId);
                CartHelper.removeTestItemIfPresent(spec, userA, variant.id());
            }
            return;
        }

        AuthHelper.AuthData userB = AuthHelper.registerAndLogin(spec);
        ProductHelper.ProductVariant variant = ProductHelper.findAvailableVariant(spec, userB, 1);
        Integer orderB = null;
        try {
            orderB = createPendingOrder(userB, variant.id(), 1);
            int routeUserId = testData.getInput() == Input.OTHER_USER_ID_IN_URL ? userB.userId() : userA.userId();

            Response response = AuthHelper.authenticatedRequest(spec, userA)
                    .get(ORDERS_ENDPOINT + "/" + orderB + "/user/" + routeUserId)
                    .then()
                    .statusCode(testData.getExpectedStatus())
                    .extract().response();

            CartAssertions.assertError(response, testData.getExpectedMessage());
        } finally {
            OrderHelper.cancelIfPending(spec, userB, orderB);
            CartHelper.removeTestItemIfPresent(spec, userB, variant.id());
        }
    }

    @DataProvider(name = "listOrdersDataProvider")
    public Object[][] listOrdersDataProvider() {
        return new Object[][] {
            { new OrderTestData("ORDER-LIST-01", "Retrieve current user's orders", Input.SUCCESS,
                    200, "Lấy danh sách đơn hàng thành công") },
            { new OrderTestData("ORDER-LIST-02", "User has no orders", Input.EMPTY_ORDER_LIST,
                    200, "Lấy danh sách đơn hàng thành công") },
            { new OrderTestData("ORDER-LIST-03", "Only current user's orders are returned", Input.OTHER_USER_ORDER,
                    200, "Lấy danh sách đơn hàng thành công") }
        };
    }

    @Test(dataProvider = "listOrdersDataProvider")
    public void listOrdersScenarios(OrderTestData testData) {
        AuthHelper.AuthData userA = AuthHelper.registerAndLogin(spec);

        if (testData.getInput() == Input.EMPTY_ORDER_LIST) {
            Response response = OrderHelper.listOrders(spec, userA);
            Assert.assertEquals(response.statusCode(), testData.getExpectedStatus());
            CartAssertions.assertSuccess(response, testData.getExpectedMessage());
            Assert.assertTrue(OrderResponseReader.orderIds(response).isEmpty(),
                    "Fresh user should have an empty order list.");
            return;
        }

        if (testData.getInput() == Input.SUCCESS) {
            ProductHelper.ProductVariant variant = ProductHelper.findAvailableVariant(spec, userA, 1);
            Integer orderA = null;
            try {
                orderA = createPendingOrder(userA, variant.id(), 1);
                Response response = OrderHelper.listOrders(spec, userA);
                Assert.assertEquals(response.statusCode(), testData.getExpectedStatus());
                CartAssertions.assertSuccess(response, testData.getExpectedMessage());
                Assert.assertTrue(OrderResponseReader.containsOrder(response, orderA),
                        "Order list should contain the created order.");
            } finally {
                OrderHelper.cancelIfPending(spec, userA, orderA);
                CartHelper.removeTestItemIfPresent(spec, userA, variant.id());
            }
            return;
        }

        AuthHelper.AuthData userB = AuthHelper.registerAndLogin(spec);
        ProductHelper.ProductVariant variant = ProductHelper.findAvailableVariant(spec, userA, 1);
        Integer orderA = null;
        Integer orderB = null;
        try {
            orderA = createPendingOrder(userA, variant.id(), 1);
            orderB = createPendingOrder(userB, variant.id(), 1);

            Response response = OrderHelper.listOrders(spec, userA);
            Assert.assertEquals(response.statusCode(), testData.getExpectedStatus());
            CartAssertions.assertSuccess(response, testData.getExpectedMessage());
            Assert.assertTrue(OrderResponseReader.containsOrder(response, orderA),
                    "User A's order list should contain User A's order.");
            Assert.assertFalse(OrderResponseReader.containsOrder(response, orderB),
                    "User A's order list must not contain User B's order.");
        } finally {
            OrderHelper.cancelIfPending(spec, userA, orderA);
            OrderHelper.cancelIfPending(spec, userB, orderB);
            CartHelper.removeTestItemIfPresent(spec, userA, variant.id());
            CartHelper.removeTestItemIfPresent(spec, userB, variant.id());
        }
    }

    @DataProvider(name = "cancelOrderDataProvider")
    public Object[][] cancelOrderDataProvider() {
        return new Object[][] {
            { new OrderTestData("ORDER-CANCEL-01", "Cancel a Pending order and restore stock", Input.SUCCESS,
                    200, "Hủy đơn hàng thành công") },
            { new OrderTestData("ORDER-CANCEL-02", "Cancel an already Cancelled order", Input.ALREADY_CANCELLED,
                    400, "Đơn hàng này không thể hủy do đã giao hoặc đã kết thúc") },
            { new OrderTestData("ORDER-CANCEL-03", "Cancel a nonexistent order", Input.NONEXISTENT_ORDER,
                    404, "Không tìm thấy đơn hàng") },
            { new OrderTestData("ORDER-CANCEL-04", "Cancel another user's order", Input.OTHER_USER_ORDER,
                    404, "Không tìm thấy đơn hàng") }
        };
    }

    @Test(dataProvider = "cancelOrderDataProvider")
    public void cancelOrderScenarios(OrderTestData testData) {
        AuthHelper.AuthData userA = AuthHelper.registerAndLogin(spec);

        if (testData.getInput() == Input.NONEXISTENT_ORDER) {
            int unusedOrderId = OrderHelper.findUnusedOrderId(spec, userA);
            Response response = OrderHelper.cancelOrder(spec, userA, unusedOrderId);
            Assert.assertEquals(response.statusCode(), testData.getExpectedStatus());
            CartAssertions.assertError(response, testData.getExpectedMessage());
            return;
        }

        if (testData.getInput() == Input.OTHER_USER_ORDER) {
            AuthHelper.AuthData userB = AuthHelper.registerAndLogin(spec);
            ProductHelper.ProductVariant variant = ProductHelper.findAvailableVariant(spec, userB, 1);
            Integer orderB = null;
            try {
                orderB = createPendingOrder(userB, variant.id(), 1);
                Response response = OrderHelper.cancelOrder(spec, userA, orderB);
                Assert.assertEquals(response.statusCode(), testData.getExpectedStatus());
                CartAssertions.assertError(response, testData.getExpectedMessage());

                Response verifyOrderB = OrderHelper.getOrder(spec, userB, orderB);
                Assert.assertEquals(verifyOrderB.statusCode(), 200);
                Assert.assertEquals(OrderResponseReader.status(verifyOrderB), "Pending");
            } finally {
                OrderHelper.cancelIfPending(spec, userB, orderB);
                CartHelper.removeTestItemIfPresent(spec, userB, variant.id());
            }
            return;
        }

        ProductHelper.ProductVariant variant = ProductHelper.findAvailableVariant(spec, userA, 1);
        int stockBefore = variant.stockQuantity();
        Integer orderId = null;
        try {
            orderId = createPendingOrder(userA, variant.id(), 1);
            Assert.assertEquals(ProductHelper.getVariantStock(spec, userA, variant.id()), stockBefore - 1);

            Response cancelResponse = OrderHelper.cancelOrder(spec, userA, orderId);
            if (testData.getInput() == Input.SUCCESS) {
                Assert.assertEquals(cancelResponse.statusCode(), testData.getExpectedStatus());
                CartAssertions.assertSuccess(cancelResponse, testData.getExpectedMessage());
                Assert.assertEquals(OrderResponseReader.orderId(cancelResponse), orderId);
                Assert.assertEquals(OrderResponseReader.status(cancelResponse), "Cancelled");
                Assert.assertEquals(OrderResponseReader.paymentStatus(cancelResponse), "Unpaid");
                Assert.assertEquals(ProductHelper.getVariantStock(spec, userA, variant.id()), stockBefore);

                Response fetchedOrder = OrderHelper.getOrder(spec, userA, orderId);
                Assert.assertEquals(fetchedOrder.statusCode(), 200);
                Assert.assertEquals(OrderResponseReader.status(fetchedOrder), "Cancelled");
            } else {
                Assert.assertEquals(cancelResponse.statusCode(), 200);
                Response secondCancel = OrderHelper.cancelOrder(spec, userA, orderId);
                Assert.assertEquals(secondCancel.statusCode(), testData.getExpectedStatus());
                CartAssertions.assertError(secondCancel, testData.getExpectedMessage());
                Assert.assertEquals(ProductHelper.getVariantStock(spec, userA, variant.id()), stockBefore);
            }
        } finally {
            OrderHelper.cancelIfPending(spec, userA, orderId);
            CartHelper.removeTestItemIfPresent(spec, userA, variant.id());
        }
    }

    private int createPendingOrder(AuthHelper.AuthData auth, int variantId, int quantity) {
        CartHelper.addTestItem(spec, auth, variantId, quantity);
        Response response = OrderHelper.checkout(spec, auth, buildValidCheckoutBody());
        Assert.assertEquals(response.statusCode(), 201, "Setup checkout failed: " + response.asString());
        Integer orderId = OrderResponseReader.orderId(response);
        Assert.assertNotNull(orderId, "Setup checkout did not return orderId.");
        return orderId;
    }

    private Map<String, Object> buildCheckoutBodyForInput(Input input) {
        Map<String, Object> body = buildValidCheckoutBody();
        if (input == Input.INVALID_ADDRESS_ID) {
            body.put("addressId", 999999);
        } else if (input == Input.MISSING_RECIPIENT) {
            body.remove("recipientName");
        } else if (input == Input.MISSING_STREET) {
            body.remove("street");
        } else if (input == Input.MISSING_CITY) {
            body.remove("city");
        } else if (input == Input.MISSING_COUNTRY) {
            body.remove("country");
        }
        return body;
    }
}