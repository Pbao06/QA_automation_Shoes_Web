package com.example.testing.api.tests.cart;

import com.example.testing.api.base.BaseApiTest;
import com.example.testing.api.helpers.AuthHelper;
import com.example.testing.api.helpers.CartAssertions;
import com.example.testing.api.helpers.CartHelper;
import com.example.testing.api.helpers.CartResponseReader;
import com.example.testing.api.helpers.ProductHelper;
import com.example.testing.api.models.cart.CartTestData;
import com.example.testing.api.models.cart.CartTestData.Input;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

public class CartTest extends BaseApiTest {

    private static final String CART_ENDPOINT = "/api/cart";

    @DataProvider(name = "getCartDataProvider")
    public Object[][] getCartDataProvider() { // get 
        return new Object[][] {
            { new CartTestData("CART-GET-01", "Get own cart", Input.SUCCESS, 0,
                    200, "Lấy giỏ hàng thành công") }
        };
    }

    @DataProvider(name = "addToCartDataProvider") // post 
    public Object[][] addToCartDataProvider() {
        return new Object[][] {
            { new CartTestData("CART-ADD-01", "Add valid product variant", Input.SUCCESS, 1,
                    201, "Thêm sản phẩm vào giỏ hàng thành công") },
            { new CartTestData("CART-ADD-02", "Add nonexistent product variant", Input.INVALID_VARIANT, 1,
                    404, "Không tìm thấy biến thể sản phẩm") },
            { new CartTestData("CART-ADD-03", "Add with zero quantity", Input.ZERO_QUANTITY, 0,
                    400, "Số lượng phải lớn hơn 0") },
            { new CartTestData("CART-ADD-04", "Add with negative quantity", Input.NEGATIVE_QUANTITY, -1,
                    400, "Số lượng phải lớn hơn 0") },
            { new CartTestData("CART-ADD-05", "Add quantity exceeding stock", Input.EXCEEDS_STOCK, 0,
                    400, "Số lượng vượt quá tồn kho hiện có") }
        };
    }

    @DataProvider(name = "updateCartDataProvider") // put / patch
    public Object[][] updateCartDataProvider() {
        return new Object[][] {
            { new CartTestData("CART-UPDATE-01", "Update existing cart item", Input.SUCCESS, 2,
                    200, "Cập nhật giỏ hàng thành công") },
            { new CartTestData("CART-UPDATE-02", "Update with quantity exceeding stock", Input.EXCEEDS_STOCK, 0,
                    400, "Số lượng vượt quá tồn kho hiện có") },
            { new CartTestData("CART-UPDATE-03", "Update nonexistent cart item", Input.NONEXISTENT_ITEM, 0,
                    404, "Không tìm thấy sản phẩm trong giỏ hàng") },
            { new CartTestData("CART-UPDATE-04", "Update with zero quantity removes item", Input.DELETE_ZERO_QUANTITY, 0,
                    200, "Cập nhật giỏ hàng thành công") }
        };
    }

    @DataProvider(name = "removeCartDataProvider") // delete 
    public Object[][] removeCartDataProvider() {
        return new Object[][] {
            { new CartTestData("CART-REMOVE-01", "Remove existing cart item", Input.SUCCESS, 0,
                    200, "Xóa sản phẩm khỏi giỏ hàng thành công") },
            { new CartTestData("CART-REMOVE-02", "Remove nonexistent cart item", Input.NONEXISTENT_ITEM, 0,
                    404, "Không tìm thấy sản phẩm trong giỏ hàng") }
        };
    }

    @DataProvider(name = "clearCartDataProvider")
    public Object[][] clearCartDataProvider() {
        return new Object[][] {
            { new CartTestData("CART-CLEAR-01", "Clear own cart", Input.SUCCESS, 0,
                    200, "Xóa toàn bộ giỏ hàng thành công") }
        };
    }

    @DataProvider(name = "cartAuthorizationDataProvider") // token cases
    public Object[][] cartAuthorizationDataProvider() {
        return new Object[][] {
            { new CartTestData("CART-AUTH-01", "Get cart without token", Input.MISSING_TOKEN, 0, 401, null) },
            { new CartTestData("CART-AUTH-02", "Get cart with invalid token", Input.INVALID_TOKEN, 0, 401, null) },
            { new CartTestData("CART-AUTH-03", "Get cart with mismatched user ID", Input.USER_ID_MISMATCH, 0, 403, null) }
        };
    }

    @Test(dataProvider = "getCartDataProvider")
    public void getCartScenarios(CartTestData testData) {
        AuthHelper.AuthData auth = AuthHelper.login(spec); // API get token  

        Response response = AuthHelper.authenticatedRequest(spec, auth) // put token into request  
                .get(CART_ENDPOINT + "/" + auth.userId())
                .then()
                .statusCode(testData.getExpectedStatus())
                .body("success", equalTo(true))
                .body("message", equalTo(testData.getExpectedMessage()))
                .body("data.items", notNullValue())
                .extract().response();

        Assert.assertNotNull(response.jsonPath().get("data.id"));
    }

    @Test(dataProvider = "addToCartDataProvider")
    public void addToCartScenarios(CartTestData testData) {
        AuthHelper.AuthData auth = AuthHelper.login(spec); // get token 
        ProductHelper.ProductVariant variant = null;
        Integer productVariantId = null;

        try {
            if (testData.getInput() == Input.INVALID_VARIANT) {
                productVariantId = ProductHelper.findUnusedProductVariantId(spec, auth);
                } else {
                    // find product id valid 
                    variant = ProductHelper.findAvailableVariant(spec, auth, 1);
                    productVariantId = variant.id();
                    // int minimumStock = testData.getInput() == Input.EXCEEDS_STOCK ? 1 : 1;
                    // variant = ProductHelper.findAvailableVariant(spec, auth, minimumStock);
                    // productVariantId = variant.id(); -> this bullshit AI slop lol 
                }

                int quantity = testData.getInput() == Input.EXCEEDS_STOCK
                        ? variant.stockQuantity() + 1
                        : testData.getQuantity(); // quanitty here is 1 

            Response response = AuthHelper.authenticatedRequest(spec, auth)
                    .body(java.util.Map.of("productVariantId", productVariantId, "quantity", quantity))
                    .post(CART_ENDPOINT + "/" + auth.userId() + "/add")
                    .then()
                    .statusCode(testData.getExpectedStatus())
                    .extract().response();

            if (testData.getExpectedStatus() == 201) {
                CartAssertions.assertSuccess(response, testData.getExpectedMessage());
                Integer cartItemId = CartResponseReader.findCartItemId(response, productVariantId);
                Assert.assertNotNull(cartItemId, "Added variant should be present in the response cart.");
                Assert.assertEquals(CartResponseReader.getItemQuantity(response, cartItemId), Integer.valueOf(quantity));
            } else {
                CartAssertions.assertError(response, testData.getExpectedMessage());
            }
        } finally {
            if (productVariantId != null) {
                CartHelper.removeTestItemIfPresent(spec, auth, productVariantId);
            }
        }   
    }

    @Test(dataProvider = "updateCartDataProvider")
    public void updateCartScenarios(CartTestData testData) {
        AuthHelper.AuthData auth = AuthHelper.login(spec);
        int minimumStock = testData.getInput() == Input.SUCCESS ? 2 : 1;
        ProductHelper.ProductVariant variant = ProductHelper.findAvailableVariant(spec, auth, minimumStock);

        try {
            int cartItemId = CartHelper.addTestItem(spec, auth, variant.id());
            int targetItemId = testData.getInput() == Input.NONEXISTENT_ITEM
                    ? CartHelper.findUnusedCartItemId(spec, auth)
                    : cartItemId;   
            int quantity;
            if (testData.getInput() == Input.EXCEEDS_STOCK) {
                quantity = variant.stockQuantity() + 1;
            } else {
                quantity = testData.getQuantity();
            }

            Response response = AuthHelper.authenticatedRequest(spec, auth)
                    .contentType("application/json")
                    .body(quantity)
                    .put(CART_ENDPOINT + "/" + auth.userId() + "/items/" + targetItemId)
                    .then()
                    .statusCode(testData.getExpectedStatus())
                    .extract().response();

            if (testData.getExpectedStatus() == 200) {
                CartAssertions.assertSuccess(response, testData.getExpectedMessage());
                if (testData.getInput() == Input.DELETE_ZERO_QUANTITY) {
                    Assert.assertNull(CartResponseReader.findCartItemId(response, variant.id()),
                            "A non-positive update quantity should remove the cart item.");
                } else {
                    Assert.assertEquals(
                            CartResponseReader.getItemQuantity(response, cartItemId), Integer.valueOf(quantity));
                }
            } else {
                CartAssertions.assertError(response, testData.getExpectedMessage());
            }
        } finally {
            CartHelper.removeTestItemIfPresent(spec, auth, variant.id());
        }
    }

    @Test(dataProvider = "removeCartDataProvider")
    public void removeCartScenarios(CartTestData testData) {
        AuthHelper.AuthData auth = AuthHelper.login(spec);
        ProductHelper.ProductVariant variant = ProductHelper.findAvailableVariant(spec, auth, 1);

        try {
            int cartItemId = CartHelper.addTestItem(spec, auth, variant.id());
            int targetItemId = testData.getInput() == Input.NONEXISTENT_ITEM
                    ? CartHelper.findUnusedCartItemId(spec, auth)
                    : cartItemId;

            Response response = AuthHelper.authenticatedRequest(spec, auth)
                    .delete(CART_ENDPOINT + "/" + auth.userId() + "/items/" + targetItemId)
                    .then()
                    .statusCode(testData.getExpectedStatus())
                    .extract().response();

            if (testData.getExpectedStatus() == 200) {
                CartAssertions.assertSuccess(response, testData.getExpectedMessage());
            } else {
                CartAssertions.assertError(response, testData.getExpectedMessage());
            }
        } finally {
            CartHelper.removeTestItemIfPresent(spec, auth, variant.id());
        }
    }

    @Test(dataProvider = "clearCartDataProvider")
    public void clearCartScenarios(CartTestData testData) {
        AuthHelper.AuthData auth = AuthHelper.login(spec);
        Response initialCart = CartHelper.getCart(spec, auth);
        if (!CartResponseReader.intList(initialCart, "data.items.id").isEmpty()) {
            throw new SkipException("Cart clear is skipped to preserve pre-existing cart items.");
        }

        ProductHelper.ProductVariant variant = ProductHelper.findAvailableVariant(spec, auth, 1);
        try {
            CartHelper.addTestItem(spec, auth, variant.id());

            Response response = AuthHelper.authenticatedRequest(spec, auth)
                    .delete(CART_ENDPOINT + "/" + auth.userId() + "/clear")
                    .then()
                    .statusCode(testData.getExpectedStatus())
                    .extract().response();

            CartAssertions.assertSuccess(response, testData.getExpectedMessage());
            Assert.assertTrue(CartResponseReader.intList(CartHelper.getCart(spec, auth), "data.items.id").isEmpty(),
                    "Cart should be empty after clearing the test-created item.");
        } finally {
            CartHelper.removeTestItemIfPresent(spec, auth, variant.id());
        }
    }

    @Test(dataProvider = "cartAuthorizationDataProvider")
    public void cartAuthorizationScenarios(CartTestData testData) {
        AuthHelper.AuthData auth = AuthHelper.login(spec);
        int requestUserId = auth.userId();
        RequestSpecification request = given().spec(spec);

        if (testData.getInput() == Input.INVALID_TOKEN) {
            request.header("Authorization", "Bearer invalid-token-" + System.nanoTime());
        } else if (testData.getInput() == Input.USER_ID_MISMATCH) {
            request = AuthHelper.authenticatedRequest(spec, auth);
            requestUserId = auth.userId() + 1;
        }

        request.get(CART_ENDPOINT + "/" + requestUserId)
                .then()
                .statusCode(testData.getExpectedStatus());
    }

}
