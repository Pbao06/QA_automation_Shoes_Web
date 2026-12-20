package com.example.testing.api.helpers;

import io.restassured.response.Response;

import java.util.List;

public final class OrderResponseReader {

    private OrderResponseReader() {
    }

    public static Integer orderId(Response response) {
        return response.jsonPath().getObject("data.id", Integer.class);
    }

    public static List<Integer> orderIds(Response listResponse) {
        return CartResponseReader.intList(listResponse, "data.id");
    }

    public static boolean containsOrder(Response listResponse, int orderId) {
        for (Integer id : orderIds(listResponse)) {
            if (id != null && id == orderId) {
                return true;
            }
        }
        return false;
    }

    public static String status(Response response) {
        return response.jsonPath().getString("data.status");
    }

    public static String paymentStatus(Response response) {
        return response.jsonPath().getString("data.paymentStatus");
    }

    public static Double shippingFee(Response response) {
        return toDouble(response, "data.shippingFee");
    }

    public static Double totalAmount(Response response) {
        return toDouble(response, "data.totalAmount");
    }

    public static Double subtotal(Response response) {
        Double directSubtotal = toDouble(response, "data.subtotal");
        if (directSubtotal != null) {
            return directSubtotal;
        }

        // Compute subtotal from order items if data.subtotal is not returned directly
        String itemsPath = response.jsonPath().get("data.items") != null ? "data.items" : "data.orderItems";
        List<Number> prices = response.jsonPath().getList(itemsPath + ".unitPrice", Number.class);
        List<Integer> quantities = response.jsonPath().getList(itemsPath + ".quantity", Integer.class);
        if (prices == null || quantities == null || prices.isEmpty()) {
            return null;
        }

        double sum = 0.0;
        for (int index = 0; index < Math.min(prices.size(), quantities.size()); index++) {
            sum += prices.get(index).doubleValue() * quantities.get(index);
        }
        return sum;
    }

    private static Double toDouble(Response response, String path) {
        Number value = response.jsonPath().get(path);
        return value == null ? null : value.doubleValue();
    }
}
