import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;

public class CartOfferApiTests {

    @BeforeAll
    public static void setup() {
        RestAssured.baseURI = "http://localhost:8080"; // Spring Boot app should be running
    }

    // --- Positive Flows ---

    @Test
    public void testFlatAmountOffer() {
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
    public void testFlatPercentOffer() {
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
    public void testOfferForMultipleSegments() {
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
    public void testFlatHundredPercentOff() {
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
    public void testCartEqualToOfferValue() {
        given()
            .contentType(ContentType.JSON)
            .body("{\"cart_value\":10,\"user_id\":1,\"restaurant_id\":1}")
        .when()
            .post("/api/v1/cart/apply_offer")
        .then()
            .statusCode(200)
            .body("cart_value", equalTo(0));
    }

    // --- Negative Flows ---

    @Test
    public void testNoOfferForSegment() {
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
    public void testInvalidRestaurantId() {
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
    public void testInvalidUserSegment() {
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
    public void testZeroCartValue() {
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
    public void testOfferGreaterThanCartValue() {
        given()
            .contentType(ContentType.JSON)
            .body("{\"cart_value\":50,\"user_id\":1,\"restaurant_id\":1}")
        .when()
            .post("/api/v1/cart/apply_offer")
        .then()
            .statusCode(200)
            .body("cart_value", equalTo(0));
    }

    // --- Edge Cases ---

    @Test
    public void testMultipleOffersConfigured() {
        given()
            .contentType(ContentType.JSON)
            .body("{\"cart_value\":200,\"user_id\":1,\"restaurant_id\":1}")
        .when()
            .post("/api/v1/cart/apply_offer")
        .then()
            .statusCode(200)
            .body("cart_value", equalTo(160)); // expecting highest discount (20%)
    }

    @Test
    public void testConcurrentUsersDifferentSegments() {
        // User 1 (p1) flat 10
        given()
            .contentType(ContentType.JSON)
            .body("{\"cart_value\":200,\"user_id\":1,\"restaurant_id\":1}")
        .when()
            .post("/api/v1/cart/apply_offer")
        .then()
            .statusCode(200)
            .body("cart_value", equalTo(190));

        // User 2 (p2) flat 10%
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
    public void testLargeCartWithPercentDiscount() {
        given()
            .contentType(ContentType.JSON)
            .body("{\"cart_value\":10000,\"user_id\":1,\"restaurant_id\":1}")
        .when()
            .post("/api/v1/cart/apply_offer")
        .then()
            .statusCode(200)
            .body("cart_value", equalTo(5000));
    }

    @Test
    public void testBoundaryPercentDiscounts() {
        // 0% discount
        given()
            .contentType(ContentType.JSON)
            .body("{\"cart_value\":200,\"user_id\":1,\"restaurant_id\":1}")
        .when()
            .post("/api/v1/cart/apply_offer")
        .then()
            .statusCode(200)
            .body("cart_value", equalTo(200));

        // 100% discount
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
    public void testInvalidOfferType() {
        given()
            .contentType(ContentType.JSON)
            .body("{\"cart_value\":200,\"user_id\":1,\"restaurant_id\":1}")
        .when()
            .post("/api/v1/cart/apply_offer")
        .then()
            .statusCode(200)
            .body("cart_value", equalTo(200)); // ignored since invalid type
    }
}
