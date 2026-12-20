package com.example.testing.api.helpers;

import com.example.testing.api.helpers.AuthHelper.AuthData;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.testng.SkipException;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static io.restassured.RestAssured.given;

public final class ProductHelper {

    private static final String PRODUCTS_ENDPOINT = "/api/products";
    private static final String ADMIN_PRODUCTS_ENDPOINT = "/api/admin/products";

    private ProductHelper() {
    }

    public static ProductVariant findAvailableVariant(
            RequestSpecification spec, AuthData auth, int minimumStock) {
        Set<Integer> variantsInCart = new HashSet<>(
                CartResponseReader.intList(CartHelper.getCart(spec, auth), "data.items.productVariantId"));
        Response productsResponse = given()
                .spec(spec)
                .get(PRODUCTS_ENDPOINT)
                .then()
                .statusCode(200)
                .extract().response();

        List<Integer> productIds = CartResponseReader.intList(productsResponse, "data.id");
        for (Integer productId : productIds) {
            Response detail = given()
                    .spec(spec)
                    .get(PRODUCTS_ENDPOINT + "/" + productId)
                    .then()
                    .statusCode(200)
                    .extract().response();
            List<Integer> variantIds = CartResponseReader.intList(detail, "data.variants.id");
            List<Integer> stockQuantities = CartResponseReader.intList(detail, "data.variants.stockQuantity");

            for (int index = 0; index < Math.min(variantIds.size(), stockQuantities.size()); index++) {
                int variantId = variantIds.get(index);
                int stockQuantity = stockQuantities.get(index);
                if (stockQuantity >= minimumStock && !variantsInCart.contains(variantId)) {
                    return new ProductVariant(variantId, stockQuantity);
                }
            }
        }

        throw new SkipException("No available product variant with stock " + minimumStock
                + " that is not already in the cart.");
    }

    public static int findUnusedProductVariantId(RequestSpecification spec, AuthData auth) {
        Response productsResponse = AuthHelper.authenticatedRequest(spec, auth)
                .get(ADMIN_PRODUCTS_ENDPOINT)
                .then()
                .statusCode(200)
                .extract().response();
        Set<Integer> existingVariantIds = new HashSet<>();

        for (Integer productId : CartResponseReader.intList(productsResponse, "data.id")) {
            Response variantsResponse = AuthHelper.authenticatedRequest(spec, auth)
                    .get(ADMIN_PRODUCTS_ENDPOINT + "/" + productId + "/variants")
                    .then()
                    .statusCode(200)
                    .extract().response();
            existingVariantIds.addAll(CartResponseReader.intList(variantsResponse, "data.id"));
        }

        long candidate = 1;
        while (candidate <= Integer.MAX_VALUE && existingVariantIds.contains((int) candidate)) {
            candidate++;
        }
        if (candidate > Integer.MAX_VALUE) {
            throw new SkipException("No unused positive product variant ID is available.");
        }
        return (int) candidate;
    }

    public static int getVariantStock(RequestSpecification spec, AuthData auth, int variantId) {
        Response productsResponse = given()
                .spec(spec)
                .get(PRODUCTS_ENDPOINT)
                .then()
                .statusCode(200)
                .extract().response();

        List<Integer> productIds = CartResponseReader.intList(productsResponse, "data.id");
        for (Integer productId : productIds) {
            Response detail = given()
                    .spec(spec)
                    .get(PRODUCTS_ENDPOINT + "/" + productId)
                    .then()
                    .statusCode(200)
                    .extract().response();
            List<Integer> variantIds = CartResponseReader.intList(detail, "data.variants.id");
            List<Integer> stockQuantities = CartResponseReader.intList(detail, "data.variants.stockQuantity");

            for (int index = 0; index < Math.min(variantIds.size(), stockQuantities.size()); index++) {
                if (variantIds.get(index) == variantId) {
                    return stockQuantities.get(index);
                }
            }
        }

        throw new IllegalStateException("Product variant not found: " + variantId);
    }

    public record ProductVariant(int id, int stockQuantity) {
    }
}
