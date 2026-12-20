package com.example.testing.api.helpers;

import com.example.testing.api.helpers.AuthHelper.AuthData;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.util.Map;

public final class OrderHelper {

    private static final String ORDERS_ENDPOINT = "/api/orders";

    private OrderHelper() {
    }

    public static Response checkout(RequestSpecification spec, AuthData auth, Map<String, Object> body) {
        return AuthHelper.authenticatedRequest(spec, auth) // call to get token 
                .contentType("application/json")
                .body(body)
                .post(ORDERS_ENDPOINT + "/" + auth.userId())
                .then()
                .extract().response();
    }

    public static Response getOrder(RequestSpecification spec, AuthData auth, int orderId) {
        return AuthHelper.authenticatedRequest(spec, auth)
                .get(ORDERS_ENDPOINT + "/" + orderId + "/user/" + auth.userId())
                .then()
                .extract().response();
    }

    public static Response listOrders(RequestSpecification spec, AuthData auth) {
        return AuthHelper.authenticatedRequest(spec, auth)
                .get(ORDERS_ENDPOINT + "/user/" + auth.userId())
                .then()
                .extract().response();
    }

    public static int findUnusedOrderId(RequestSpecification spec, AuthData auth) {
        Response listResponse = listOrders(spec, auth);
        int candidate = 999999;
        for (Integer id : OrderResponseReader.orderIds(listResponse)) {
            if (id != null && id >= candidate) {
                candidate = id + 1000;
            }
        }
        return candidate;
    }

    public static Response cancelOrder(RequestSpecification spec, AuthData auth, int orderId) {
        return AuthHelper.authenticatedRequest(spec, auth)
                .post(ORDERS_ENDPOINT + "/" + orderId + "/cancel/user/" + auth.userId())
                .then()
                .extract().response();
    }

    // Cancel only when the order is still Pending so cleanup never triggers a 400 on double cancel
    public static void cancelIfPending(RequestSpecification spec, AuthData auth, Integer orderId) {
        if (orderId == null) {
            System.out.println(" Order Id is null or empty ");
            return;
        }
        Response orderResponse = getOrder(spec, auth, orderId);
        if (orderResponse.statusCode() == 200 && "Pending".equals(OrderResponseReader.status(orderResponse))) {
            cancelOrder(spec, auth, orderId)
                    .then()
                    .statusCode(200);
        }
    }
}
