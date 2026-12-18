package com.example.testing.api.tests.product;

import com.example.testing.api.base.BaseApiTest;
import com.example.testing.api.models.product.ProductTestData;
import io.restassured.response.Response;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

/**
 * Product API test scenarios using TestNG DataProvider.
 * Each dataset executes as an independent TestNG test invocation.
 * All scenarios are based on docs/API_DOCUMENTATION.md section 4.2 (C_ProductController).
 */
public class ProductTest extends BaseApiTest {

    private static final String ENDPOINT_PRODUCTS = "/api/products";

    @DataProvider(name = "productDataProvider")
    public Object[][] productDataProvider() {
        return new Object[][] {
            // PRODUCT-01: Default product list → 200
            new Object[] { new ProductTestData("PRODUCT-01", "Get default product list",
                    "GET", ENDPOINT_PRODUCTS, Map.of(),
                    200, true, "Get Product Success", null) },

            // PRODUCT-02: Filter by category name → 200
            new Object[] { new ProductTestData("PRODUCT-02", "Filter products by category name",
                    "GET", ENDPOINT_PRODUCTS, Map.of("category", "Shoes"),
                    200, true, "Get Product Success", null) },

            // PRODUCT-03: Filter by categoryId → 200
            new Object[] { new ProductTestData("PRODUCT-03", "Filter products by categoryId",
                    "GET", ENDPOINT_PRODUCTS, Map.of("categoryId", "1"),
                    200, true, "Get Product Success", null) },

            // PRODUCT-04: Filter by brandId → 200
            new Object[] { new ProductTestData("PRODUCT-04", "Filter products by brandId",
                    "GET", ENDPOINT_PRODUCTS, Map.of("brandId", "1"),
                    200, true, "Get Product Success", null) },

            // PRODUCT-05: Search by keyword → 200
            new Object[] { new ProductTestData("PRODUCT-05", "Search products by keyword",
                    "GET", ENDPOINT_PRODUCTS, Map.of("q", "Loafer"),
                    200, true, "Get Product Success", null) },

            // PRODUCT-06: Sort by price low to high → 200
            new Object[] { new ProductTestData("PRODUCT-06", "Sort products price low to high",
                    "GET", ENDPOINT_PRODUCTS, Map.of("sortBy", "Price: low to high"),
                    200, true, "Get Product Success", null) },

            // PRODUCT-07: Sort by price high to low → 200
            new Object[] { new ProductTestData("PRODUCT-07", "Sort products price high to low",
                    "GET", ENDPOINT_PRODUCTS, Map.of("sortBy", "Price: high to low"),
                    200, true, "Get Product Success", null) },

            // PRODUCT-08: Pagination page=1, pageSize=5 → 200
            new Object[] { new ProductTestData("PRODUCT-08", "Paginated product list",
                    "GET", ENDPOINT_PRODUCTS, Map.of("page", "1", "pageSize", "5"),
                    200, true, "Get Product Success", null) },

            // PRODUCT-09: Valid product ID → 200
            new Object[] { new ProductTestData("PRODUCT-09", "Get product details by valid ID",
                    "GET", "/api/products/1", Map.of(),
                    200, true, "Get product success", "1") },

            // PRODUCT-10: Nonexistent product ID → 404
            new Object[] { new ProductTestData("PRODUCT-10", "Get product details with nonexistent ID",
                    "GET", "/api/products/999", Map.of(),
                    404, false, null, null) },
        };
    }

    @Test(dataProvider = "productDataProvider")
    public void productScenarios(ProductTestData testData) {

        // ── Before request ──────────────────────────────────────────────
        System.out.println("═══════════════════════════════════════════════════════════════════════════════");
        System.out.println(" TEST CASE ID : " + testData.getScenarioId());
        System.out.println(" SCENARIO     : " + testData.getScenarioName());
        System.out.println(" METHOD       : " + testData.getHttpMethod());
        System.out.println(" ENDPOINT     : " + testData.getEndpoint());
        System.out.println(" QUERY PARAMS : " + testData.getQueryParams());
        System.out.println("════════════════════════════════════════════════════════════════════════════════");

        long startTime = System.currentTimeMillis();
        Response response = given()
                .spec(spec)
                .queryParams(testData.getQueryParams())
            .when()
                .get(testData.getEndpoint())
            .then()
                .extract().response();
        long responseTime = System.currentTimeMillis() - startTime;

        String responseBody = response.getBody().asString();

        // ── After response ───────────────────────────────────────────────
        System.out.println("═══════════════════════════════════════════════════════════════════════════════");
        System.out.println(" TEST CASE ID : " + testData.getScenarioId());
        System.out.println(" SCENARIO     : " + testData.getScenarioName());
        System.out.println(" STATUS CODE  : " + response.getStatusCode() + " (expected: " + testData.getExpectedStatus() + ")");
        System.out.println(" RESPONSE TIME: " + responseTime + " ms");
        System.out.println(" RESPONSE BODY: " + responseBody);
        System.out.println("════════════════════════════════════════════════════════════════════════════════");

        // ── Assertions ──────────────────────────────────────────────────
        try {
            org.testng.Assert.assertEquals(response.getStatusCode(), testData.getExpectedStatus(),
                "Status code mismatch for scenario: " + testData.getScenarioName());

            if (testData.getExpectedStatus() == 200) {
                response.then()
                    .body("success", equalTo(true))
                    .body("message", equalTo(testData.getExpectedMessage()))
                    .body("data", notNullValue());
            } else if (testData.getExpectedSuccess() != null && !testData.getExpectedSuccess()) {
                // 404 service-layer errors may return ExceptionMiddleware format or Problem Details
                if (testData.getExpectedStatus() == 404) {
                    // 404 may return either format; assert status code only
                }
            }

            System.out.println(" RESULT      : PASS - " + testData.getScenarioName());
        } catch (AssertionError e) {
            System.out.println(" RESULT      : FAIL - " + testData.getScenarioName() + " | " + e.getMessage());
            throw e;
        }

        System.out.println("════════════════════════════════════════════════════════════════════════════════");
    }
}
