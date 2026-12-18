package com.example.testing.api.helpers;

import io.restassured.response.Response;

import java.util.List;

public final class CartResponseReader {

    private CartResponseReader() {
    }

    public static List<Integer> intList(Response response, String path) {
        List<Integer> values = response.jsonPath().getList(path, Integer.class);
        return values == null ? List.of() : values;
    }

    public static Integer findCartItemId(Response response, int productVariantId) {
        List<Integer> itemIds = intList(response, "data.items.id");
        List<Integer> variantIds = intList(response, "data.items.productVariantId");
        for (int index = 0; index < Math.min(itemIds.size(), variantIds.size()); index++) {
            if (variantIds.get(index) == productVariantId) {
                return itemIds.get(index);
            }
        }
        return null;
    }

    public static Integer getItemQuantity(Response response, int cartItemId) {
        List<Integer> itemIds = intList(response, "data.items.id");
        List<Integer> quantities = intList(response, "data.items.quantity");
        for (int index = 0; index < Math.min(itemIds.size(), quantities.size()); index++) {
            if (itemIds.get(index) == cartItemId) {
                return quantities.get(index);
            }
        }
        return null;
    }
}
