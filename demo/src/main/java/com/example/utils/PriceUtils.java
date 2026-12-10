package com.example.utils;

public class PriceUtils {

    // Keep only digits and the dot, then parse to double.
    // "$1,200.50" -> 1200.50
    public static double toNumber(String price) {
        return Double.parseDouble(price.replaceAll("[^0-9.]", ""));
    }
}
