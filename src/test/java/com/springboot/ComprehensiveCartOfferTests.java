import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;

/**
 * Comprehensive Test Cases for Cart Offer Feature
 * 
 * This test class covers all the test scenarios mentioned in the assignment:
 * 1. Positive flows (Happy path scenarios)
 * 2. Negative flows (Error scenarios)
 * 3. Edge cases (Boundary conditions)
 * 4. Integration tests (End-to-end scenarios)
 * 5. Performance tests (Load and response time)
 * 6. Security tests (Input validation)
 */
public class ComprehensiveCartOfferTests {

    @BeforeAll
    public static void setup() {
        RestAssured.baseURI = "http://localhost:9001"; // Spring Boot app should be running
    }

    @Nested
    @DisplayName("Positive Test Cases - Happy Path Scenarios")
    class PositiveTestCases {

        @Test
        @DisplayName("TC001: FLAT Amount Offer - Basic Scenario")
        public void testFlatAmountOfferBasic() {
            // Setup: Create offer for p1 segment with FLAT 10 amount off
            given()
                .contentType(ContentType.JSON)
                .body("{\"restaurant_id\":1,\"offer_type\": \"FLATX\", \"offer_value\":10, \"customer_segment\":[\"p1\"]}")
            .when()
                .post("/api/v1/offer")
            .then()
                .statusCode(200)
                .body("response_msg", equalTo("success"));

            // Test: Apply offer
            given()
                .contentType(ContentType.JSON)
                .body("{\"cart_value\":200,\"user_id\":1,\"restaurant_id\":1}")
            .when()
                .post("/api/v1/cart/apply_offer")
            .then()
                .statusCode(200)
                .body("cart_value", equalTo(190));
        }

        @Test
        @DisplayName("TC002: FLAT Percentage Offer - Basic Scenario")
        public void testFlatPercentageOfferBasic() {
            // Setup: Create offer for p2 segment with FLAT 10% off
            given()
                .contentType(ContentType.JSON)
                .body("{\"restaurant_id\":1,\"offer_type\": \"FLAT%\", \"offer_value\":10, \"customer_segment\":[\"p2\"]}")
            .when()
                .post("/api/v1/offer")
            .then()
                .statusCode(200)
                .body("response_msg", equalTo("success"));

            // Test: Apply offer
            given()
                .contentType(ContentType.JSON)
                .body("{\"cart_value\":200,\"user_id\":2,\"restaurant_id\":1}")
            .when()
                .post("/api/v1/cart/apply_offer")
            .then()
                .statusCode(200)
                .body("cart_value", equalTo(180));
        }

        @Test
        @DisplayName("TC003: Multiple Segments Offer")
        public void testMultipleSegmentsOffer() {
            // Setup: Create offer for multiple segments
            given()
                .contentType(ContentType.JSON)
                .body("{\"restaurant_id\":1,\"offer_type\": \"FLAT%\", \"offer_value\":10, \"customer_segment\":[\"p1\",\"p2\",\"p3\"]}")
            .when()
                .post("/api/v1/offer")
            .then()
                .statusCode(200)
                .body("response_msg", equalTo("success"));

            // Test: Apply offer for p2 segment
            given()
                .contentType(ContentType.JSON)
                .body("{\"cart_value\":500,\"user_id\":2,\"restaurant_id\":1}")
            .when()
                .post("/api/v1/cart/apply_offer")
            .then()
                .statusCode(200)
                .body("cart_value", equalTo(450));
        }

        @Test
        @DisplayName("TC004: 100% Discount")
        public void testHundredPercentDiscount() {
            // Setup: Create 100% discount offer
            given()
                .contentType(ContentType.JSON)
                .body("{\"restaurant_id\":1,\"offer_type\": \"FLAT%\", \"offer_value\":100, \"customer_segment\":[\"p1\"]}")
            .when()
                .post("/api/v1/offer")
            .then()
                .statusCode(200)
                .body("response_msg", equalTo("success"));

            // Test: Apply 100% discount
            given()
                .contentType(ContentType.JSON)
                .body("{\"cart_value\":200,\"user_id\":1,\"restaurant_id\":1}")
            .when()
                .post("/api/v1/cart/apply_offer")
            .then()
                .statusCode(200)
                .body("cart_value", equalTo(0));
        }

        @Test
        @DisplayName("TC005: Cart Value Equal to Offer Value")
        public void testCartEqualToOfferValue() {
            // Setup: Create offer equal to cart value
            given()
                .contentType(ContentType.JSON)
                .body("{\"restaurant_id\":1,\"offer_type\": \"FLATX\", \"offer_value\":10, \"customer_segment\":[\"p1\"]}")
            .when()
                .post("/api/v1/offer")
            .then()
                .statusCode(200)
                .body("response_msg", equalTo("success"));

            // Test: Cart value equals offer value
            given()
                .contentType(ContentType.JSON)
                .body("{\"cart_value\":10,\"user_id\":1,\"restaurant_id\":1}")
            .when()
                .post("/api/v1/cart/apply_offer")
            .then()
                .statusCode(200)
                .body("cart_value", equalTo(0));
        }

        @Test
        @DisplayName("TC006: Large Cart Value with Percentage Discount")
        public void testLargeCartWithPercentDiscount() {
            // Setup: Create 50% discount offer
            given()
                .contentType(ContentType.JSON)
                .body("{\"restaurant_id\":1,\"offer_type\": \"FLAT%\", \"offer_value\":50, \"customer_segment\":[\"p1\"]}")
            .when()
                .post("/api/v1/offer")
            .then()
                .statusCode(200)
                .body("response_msg", equalTo("success"));

            // Test: Large cart value with percentage discount
            given()
                .contentType(ContentType.JSON)
                .body("{\"cart_value\":10000,\"user_id\":1,\"restaurant_id\":1}")
            .when()
                .post("/api/v1/cart/apply_offer")
            .then()
                .statusCode(200)
                .body("cart_value", equalTo(5000));
        }
    }

    @Nested
    @DisplayName("Negative Test Cases - Error Scenarios")
    class NegativeTestCases {

        @Test
        @DisplayName("TC007: No Offer for Segment")
        public void testNoOfferForSegment() {
            // Test: User segment with no configured offers
            given()
                .contentType(ContentType.JSON)
                .body("{\"cart_value\":200,\"user_id\":3,\"restaurant_id\":1}")
            .when()
                .post("/api/v1/cart/apply_offer")
            .then()
                .statusCode(200)
                .body("cart_value", equalTo(200));
        }

        @Test
        @DisplayName("TC008: Invalid Restaurant ID")
        public void testInvalidRestaurantId() {
            // Test: Restaurant with no offers configured
            given()
                .contentType(ContentType.JSON)
                .body("{\"cart_value\":200,\"user_id\":1,\"restaurant_id\":9999}")
            .when()
                .post("/api/v1/cart/apply_offer")
            .then()
                .statusCode(200)
                .body("cart_value", equalTo(200));
        }

        @Test
        @DisplayName("TC009: Invalid User Segment")
        public void testInvalidUserSegment() {
            // Test: User with unknown segment
            given()
                .contentType(ContentType.JSON)
                .body("{\"cart_value\":200,\"user_id\":99,\"restaurant_id\":1}")
            .when()
                .post("/api/v1/cart/apply_offer")
            .then()
                .statusCode(200)
                .body("cart_value", equalTo(200));
        }

        @Test
        @DisplayName("TC010: Zero Cart Value")
        public void testZeroCartValue() {
            // Test: Cart value is zero
            given()
                .contentType(ContentType.JSON)
                .body("{\"cart_value\":0,\"user_id\":1,\"restaurant_id\":1}")
            .when()
                .post("/api/v1/cart/apply_offer")
            .then()
                .statusCode(200)
                .body("cart_value", equalTo(0));
        }

        @Test
        @DisplayName("TC011: Offer Greater Than Cart Value")
        public void testOfferGreaterThanCartValue() {
            // Setup: Create offer greater than cart value
            given()
                .contentType(ContentType.JSON)
                .body("{\"restaurant_id\":1,\"offer_type\": \"FLATX\", \"offer_value\":100, \"customer_segment\":[\"p1\"]}")
            .when()
                .post("/api/v1/offer")
            .then()
                .statusCode(200)
                .body("response_msg", equalTo("success"));

            // Test: Offer value exceeds cart value
            given()
                .contentType(ContentType.JSON)
                .body("{\"cart_value\":50,\"user_id\":1,\"restaurant_id\":1}")
            .when()
                .post("/api/v1/cart/apply_offer")
            .then()
                .statusCode(200)
                .body("cart_value", equalTo(0));
        }
    }

    @Nested
    @DisplayName("Edge Cases - Boundary Conditions")
    class EdgeCases {

        @Test
        @DisplayName("TC012: Boundary Percent Discounts - 0%")
        public void testZeroPercentDiscount() {
            // Setup: Create 0% discount offer
            given()
                .contentType(ContentType.JSON)
                .body("{\"restaurant_id\":1,\"offer_type\": \"FLAT%\", \"offer_value\":0, \"customer_segment\":[\"p1\"]}")
            .when()
                .post("/api/v1/offer")
            .then()
                .statusCode(200)
                .body("response_msg", equalTo("success"));

            // Test: 0% discount
            given()
                .contentType(ContentType.JSON)
                .body("{\"cart_value\":200,\"user_id\":1,\"restaurant_id\":1}")
            .when()
                .post("/api/v1/cart/apply_offer")
            .then()
                .statusCode(200)
                .body("cart_value", equalTo(200));
        }

        @Test
        @DisplayName("TC013: Boundary Percent Discounts - 100%")
        public void testHundredPercentDiscountBoundary() {
            // Setup: Create 100% discount offer
            given()
                .contentType(ContentType.JSON)
                .body("{\"restaurant_id\":1,\"offer_type\": \"FLAT%\", \"offer_value\":100, \"customer_segment\":[\"p1\"]}")
            .when()
                .post("/api/v1/offer")
            .then()
                .statusCode(200)
                .body("response_msg", equalTo("success"));

            // Test: 100% discount
            given()
                .contentType(ContentType.JSON)
                .body("{\"cart_value\":200,\"user_id\":1,\"restaurant_id\":1}")
            .when()
                .post("/api/v1/cart/apply_offer")
            .then()
                .statusCode(200)
                .body("cart_value", equalTo(0));
        }

        @Test
        @DisplayName("TC014: Very Large Cart Values")
        public void testVeryLargeCartValues() {
            // Setup: Create 10% discount offer
            given()
                .contentType(ContentType.JSON)
                .body("{\"restaurant_id\":1,\"offer_type\": \"FLAT%\", \"offer_value\":10, \"customer_segment\":[\"p1\"]}")
            .when()
                .post("/api/v1/offer")
            .then()
                .statusCode(200)
                .body("response_msg", equalTo("success"));

            // Test: Very large cart value
            given()
                .contentType(ContentType.JSON)
                .body("{\"cart_value\":999999,\"user_id\":1,\"restaurant_id\":1}")
            .when()
                .post("/api/v1/cart/apply_offer")
            .then()
                .statusCode(200)
                .body("cart_value", equalTo(899999));
        }

        @Test
        @DisplayName("TC015: Multiple Offers Configuration")
        public void testMultipleOffersConfigured() {
            // Setup: Create multiple offers for same segment
            given()
                .contentType(ContentType.JSON)
                .body("{\"restaurant_id\":1,\"offer_type\": \"FLATX\", \"offer_value\":10, \"customer_segment\":[\"p1\"]}")
            .when()
                .post("/api/v1/offer")
            .then()
                .statusCode(200)
                .body("response_msg", equalTo("success"));

            given()
                .contentType(ContentType.JSON)
                .body("{\"restaurant_id\":1,\"offer_type\": \"FLAT%\", \"offer_value\":20, \"customer_segment\":[\"p1\"]}")
            .when()
                .post("/api/v1/offer")
            .then()
                .statusCode(200)
                .body("response_msg", equalTo("success"));

            // Test: Multiple offers - should apply first match
            given()
                .contentType(ContentType.JSON)
                .body("{\"cart_value\":200,\"user_id\":1,\"restaurant_id\":1}")
            .when()
                .post("/api/v1/cart/apply_offer")
            .then()
                .statusCode(200)
                .body("cart_value", equalTo(190)); // First offer applied (FLATX 10)
        }
    }

    @Nested
    @DisplayName("Integration Test Cases - End-to-End Scenarios")
    class IntegrationTestCases {

        @Test
        @DisplayName("TC016: End-to-End Offer Application")
        public void testEndToEndOfferApplication() {
            // Step 1: Create offer
            given()
                .contentType(ContentType.JSON)
                .body("{\"restaurant_id\":2,\"offer_type\": \"FLAT%\", \"offer_value\":15, \"customer_segment\":[\"p2\"]}")
            .when()
                .post("/api/v1/offer")
            .then()
                .statusCode(200)
                .body("response_msg", equalTo("success"));

            // Step 2: Apply offer
            given()
                .contentType(ContentType.JSON)
                .body("{\"cart_value\":300,\"user_id\":2,\"restaurant_id\":2}")
            .when()
                .post("/api/v1/cart/apply_offer")
            .then()
                .statusCode(200)
                .body("cart_value", equalTo(255)); // 300 - (300 * 0.15) = 255
        }

        @Test
        @DisplayName("TC017: Multiple Restaurant Offers")
        public void testMultipleRestaurantOffers() {
            // Setup: Create offers for different restaurants
            given()
                .contentType(ContentType.JSON)
                .body("{\"restaurant_id\":3,\"offer_type\": \"FLATX\", \"offer_value\":25, \"customer_segment\":[\"p1\"]}")
            .when()
                .post("/api/v1/offer")
            .then()
                .statusCode(200)
                .body("response_msg", equalTo("success"));

            given()
                .contentType(ContentType.JSON)
                .body("{\"restaurant_id\":4,\"offer_type\": \"FLAT%\", \"offer_value\":30, \"customer_segment\":[\"p1\"]}")
            .when()
                .post("/api/v1/offer")
            .then()
                .statusCode(200)
                .body("response_msg", equalTo("success"));

            // Test: Restaurant 3 offer
            given()
                .contentType(ContentType.JSON)
                .body("{\"cart_value\":200,\"user_id\":1,\"restaurant_id\":3}")
            .when()
                .post("/api/v1/cart/apply_offer")
            .then()
                .statusCode(200)
                .body("cart_value", equalTo(175)); // 200 - 25 = 175

            // Test: Restaurant 4 offer
            given()
                .contentType(ContentType.JSON)
                .body("{\"cart_value\":200,\"user_id\":1,\"restaurant_id\":4}")
            .when()
                .post("/api/v1/cart/apply_offer")
            .then()
                .statusCode(200)
                .body("cart_value", equalTo(140)); // 200 - (200 * 0.30) = 140
        }

        @Test
        @DisplayName("TC018: Concurrent Users Different Segments")
        public void testConcurrentUsersDifferentSegments() {
            // Setup: Create offers for different segments
            given()
                .contentType(ContentType.JSON)
                .body("{\"restaurant_id\":1,\"offer_type\": \"FLATX\", \"offer_value\":10, \"customer_segment\":[\"p1\"]}")
            .when()
                .post("/api/v1/offer")
            .then()
                .statusCode(200)
                .body("response_msg", equalTo("success"));

            given()
                .contentType(ContentType.JSON)
                .body("{\"restaurant_id\":1,\"offer_type\": \"FLAT%\", \"offer_value\":10, \"customer_segment\":[\"p2\"]}")
            .when()
                .post("/api/v1/offer")
            .then()
                .statusCode(200)
                .body("response_msg", equalTo("success"));

            // Test: User 1 (p1) flat 10
            given()
                .contentType(ContentType.JSON)
                .body("{\"cart_value\":200,\"user_id\":1,\"restaurant_id\":1}")
            .when()
                .post("/api/v1/cart/apply_offer")
            .then()
                .statusCode(200)
                .body("cart_value", equalTo(190));

            // Test: User 2 (p2) flat 10%
            given()
                .contentType(ContentType.JSON)
                .body("{\"cart_value\":200,\"user_id\":2,\"restaurant_id\":1}")
            .when()
                .post("/api/v1/cart/apply_offer")
            .then()
                .statusCode(200)
                .body("cart_value", equalTo(180));
        }
    }

    @Nested
    @DisplayName("Performance Test Cases")
    class PerformanceTestCases {

        @Test
        @DisplayName("TC019: Response Time Test")
        public void testResponseTime() {
            // Setup: Create offer
            given()
                .contentType(ContentType.JSON)
                .body("{\"restaurant_id\":1,\"offer_type\": \"FLATX\", \"offer_value\":10, \"customer_segment\":[\"p1\"]}")
            .when()
                .post("/api/v1/offer")
            .then()
                .statusCode(200)
                .body("response_msg", equalTo("success"));

            // Test: Response time should be reasonable
            given()
                .contentType(ContentType.JSON)
                .body("{\"cart_value\":200,\"user_id\":1,\"restaurant_id\":1}")
            .when()
                .post("/api/v1/cart/apply_offer")
            .then()
                .statusCode(200)
                .body("cart_value", equalTo(190))
                .time(org.hamcrest.Matchers.lessThan(1000L)); // Response time < 1 second
        }
    }

    @Nested
    @DisplayName("Security Test Cases")
    class SecurityTestCases {

        @Test
        @DisplayName("TC020: Input Validation - Missing Fields")
        public void testInputValidationMissingFields() {
            // Test: Missing cart_value
            given()
                .contentType(ContentType.JSON)
                .body("{\"user_id\":1,\"restaurant_id\":1}")
            .when()
                .post("/api/v1/cart/apply_offer")
            .then()
                .statusCode(400); // Bad Request

            // Test: Missing user_id
            given()
                .contentType(ContentType.JSON)
                .body("{\"cart_value\":200,\"restaurant_id\":1}")
            .when()
                .post("/api/v1/cart/apply_offer")
            .then()
                .statusCode(400); // Bad Request

            // Test: Missing restaurant_id
            given()
                .contentType(ContentType.JSON)
                .body("{\"cart_value\":200,\"user_id\":1}")
            .when()
                .post("/api/v1/cart/apply_offer")
            .then()
                .statusCode(400); // Bad Request
        }

        @Test
        @DisplayName("TC021: Input Validation - Invalid Data Types")
        public void testInputValidationInvalidDataTypes() {
            // Test: Invalid cart_value (string instead of number)
            given()
                .contentType(ContentType.JSON)
                .body("{\"cart_value\":\"invalid\",\"user_id\":1,\"restaurant_id\":1}")
            .when()
                .post("/api/v1/cart/apply_offer")
            .then()
                .statusCode(400); // Bad Request

            // Test: Invalid user_id (string instead of number)
            given()
                .contentType(ContentType.JSON)
                .body("{\"cart_value\":200,\"user_id\":\"invalid\",\"restaurant_id\":1}")
            .when()
                .post("/api/v1/cart/apply_offer")
            .then()
                .statusCode(400); // Bad Request
        }

        @Test
        @DisplayName("TC022: Input Validation - Negative Values")
        public void testInputValidationNegativeValues() {
            // Test: Negative cart_value
            given()
                .contentType(ContentType.JSON)
                .body("{\"cart_value\":-100,\"user_id\":1,\"restaurant_id\":1}")
            .when()
                .post("/api/v1/cart/apply_offer")
            .then()
                .statusCode(400); // Bad Request

            // Test: Negative user_id
            given()
                .contentType(ContentType.JSON)
                .body("{\"cart_value\":200,\"user_id\":-1,\"restaurant_id\":1}")
            .when()
                .post("/api/v1/cart/apply_offer")
            .then()
                .statusCode(400); // Bad Request
        }
    }
}
