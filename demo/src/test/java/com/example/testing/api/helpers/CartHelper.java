package com.example.testing.api.helpers;

import com.example.testing.api.helpers.AuthHelper.AuthData;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.testng.Assert;
import org.testng.SkipException;

import java.util.HashSet;
import java.util.Set;

import static org.hamcrest.Matchers.equalTo;

public final class CartHelper {

    private static final String CART_ENDPOINT = "/api/cart";

    private CartHelper() {
    }

    public static Response getCart(RequestSpecification spec, AuthData auth) {
        return AuthHelper.authenticatedRequest(spec, auth)
                .get(CART_ENDPOINT + "/" + auth.userId())
                .then()
                .statusCode(200)
                .extract().response();
    }

    public static int addTestItem(RequestSpecification spec, AuthData auth, int productVariantId) {
        return addTestItem(spec, auth, productVariantId, 1);
    }

    public static int addTestItem(RequestSpecification spec, AuthData auth, int productVariantId, int quantity) {
        Response response = AuthHelper.authenticatedRequest(spec, auth)
                .contentType("application/json")
                .body(java.util.Map.of("productVariantId", productVariantId, "quantity", quantity))
                .post(CART_ENDPOINT + "/" + auth.userId() + "/add")
                .then()
                .statusCode(201)
                .body("success", equalTo(true))
                .extract().response();

        Integer cartItemId = CartResponseReader.findCartItemId(response, productVariantId);
        Assert.assertNotNull(cartItemId, "Test setup did not return the created cart item.");
        return cartItemId;
    }

    public static void removeTestItemIfPresent(RequestSpecification spec, AuthData auth, int productVariantId) {
        Response cart = getCart(spec, auth);
        Integer cartItemId = CartResponseReader.findCartItemId(cart, productVariantId);
        if (cartItemId != null) {
            AuthHelper.authenticatedRequest(spec, auth)
                    .delete(CART_ENDPOINT + "/" + auth.userId() + "/items/" + cartItemId)
                    .then()
                    .statusCode(200);
        }
    }

    public static int findUnusedCartItemId(RequestSpecification spec, AuthData auth) {
        Set<Integer> existingItemIds = new HashSet<>(
                CartResponseReader.intList(getCart(spec, auth), "data.items.id"));
        long candidate = 1;
        while (candidate <= Integer.MAX_VALUE && existingItemIds.contains((int) candidate)) {
            candidate++;
        }
        if (candidate > Integer.MAX_VALUE) {
            throw new SkipException("No unused positive cart item ID is available.");
        }
        return (int) candidate;
    }
}
