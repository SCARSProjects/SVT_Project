package com.shopmart.person2;

import com.shopmart.CartItem;
import com.shopmart.PriceUtils;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Person 2 - Suite 6: API & Negative / Security Testing
 * Uses Java 21 HttpClient to verify REST endpoints, auth guards, negative inputs, and SQLi resilience.
 */
@DisplayName("Person 2: API & Negative/Security Testing")
class ApiNegativeSecurityTest {

    private static final String BASE_URL = System.getProperty("app.url", "http://127.0.0.1:3000");
    private static final HttpClient CLIENT = HttpClient.newBuilder()
            .version(HttpClient.Version.HTTP_1_1)
            .connectTimeout(Duration.ofSeconds(10))
            .build();
    private static boolean serverUp = false;

    @BeforeAll
    static void checkServer() {
        try {
            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "/api/categories"))
                    .GET()
                    .timeout(Duration.ofSeconds(15))
                    .build();
            HttpResponse<String> res = CLIENT.send(req, HttpResponse.BodyHandlers.ofString());
            serverUp = (res.statusCode() == 200);
        } catch (Exception e) {
            System.err.println("[ApiNegativeSecurityTest] checkServer failed: " + e.getClass().getName() + " - " + e.getMessage());
            serverUp = false;
        }
    }

    @Test
    @DisplayName("GET /api/categories returns 200 and seeded categories JSON")
    void testGetCategories() throws Exception {
        Assumptions.assumeTrue(serverUp, "Next.js server not running on " + BASE_URL);

        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/api/categories"))
                .GET()
                .build();
        HttpResponse<String> res = CLIENT.send(req, HttpResponse.BodyHandlers.ofString());

        assertEquals(200, res.statusCode());
        assertTrue(res.body().contains("electronics"));
    }

    @Test
    @DisplayName("GET /api/products returns 200 and non-empty product list")
    void testGetProducts() throws Exception {
        Assumptions.assumeTrue(serverUp, "Next.js server not running on " + BASE_URL);

        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/api/products"))
                .GET()
                .build();
        HttpResponse<String> res = CLIENT.send(req, HttpResponse.BodyHandlers.ofString());

        assertEquals(200, res.statusCode());
        assertTrue(res.body().startsWith("["));
        assertTrue(res.body().contains("price"));
    }

    @Test
    @DisplayName("Negative: POST /api/checkout without authentication returns 401")
    void testUnauthenticatedCheckoutBlocked() throws Exception {
        Assumptions.assumeTrue(serverUp, "Next.js server not running on " + BASE_URL);

        String body = "{\"items\":[{\"productId\":\"p1\",\"quantity\":1}],\"shippingName\":\"Test\",\"shippingPhone\":\"01700000000\",\"shippingAddress\":\"Dhaka\"}";
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/api/checkout"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();
        HttpResponse<String> res = CLIENT.send(req, HttpResponse.BodyHandlers.ofString());

        assertEquals(401, res.statusCode());
    }

    @Test
    @DisplayName("Security: POST /api/categories without ADMIN role returns 403")
    void testUnauthorizedCategoryCreationBlocked() throws Exception {
        Assumptions.assumeTrue(serverUp, "Next.js server not running on " + BASE_URL);

        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/api/categories"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString("{\"name\":\"Unauthorized Cat\"}"))
                .build();
        HttpResponse<String> res = CLIENT.send(req, HttpResponse.BodyHandlers.ofString());

        assertEquals(403, res.statusCode());
    }

    @Test
    @DisplayName("Negative: POST /api/register with duplicate email returns 409")
    void testDuplicateRegistrationReturns409() throws Exception {
        Assumptions.assumeTrue(serverUp, "Next.js server not running on " + BASE_URL);

        String body = "{\"name\":\"Dup\",\"email\":\"admin@shopmart.test\",\"password\":\"password123\"}";
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/api/register"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();
        HttpResponse<String> res = CLIENT.send(req, HttpResponse.BodyHandlers.ofString());

        assertEquals(409, res.statusCode());
    }

    @ParameterizedTest(name = "SQLi payload resilience: {0}")
    @ValueSource(strings = {
        "' OR '1'='1",
        "admin@shopmart.test' --",
        "'; DROP TABLE users; --",
        "1' UNION SELECT * FROM users --"
    })
    @DisplayName("Security: SQL Injection payloads do not crash /api/register with 500")
    void testSqlInjectionResilience(String payload) throws Exception {
        Assumptions.assumeTrue(serverUp, "Next.js server not running on " + BASE_URL);

        String safeJsonPayload = payload.replace("\"", "\\\"");
        String email = UUID.randomUUID().toString().substring(0, 6) + "@exploit.test";
        String body = String.format(
                "{\"name\":\"%s\",\"email\":\"%s\",\"password\":\"validPass123\"}",
                safeJsonPayload, email
        );

        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/api/register"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();
        HttpResponse<String> res = CLIENT.send(req, HttpResponse.BodyHandlers.ofString());

        assertNotEquals(500, res.statusCode(), "Server must safely parameterize inputs.");
        assertTrue(res.statusCode() == 201 || res.statusCode() == 400 || res.statusCode() == 409);
    }

    @Test
    @DisplayName("Negative: Negative price or stock throws IllegalArgumentException")
    void testNegativeUnitInputsThrowExceptions() {
        assertThrows(IllegalArgumentException.class, () -> PriceUtils.formatPrice(-100));
        assertThrows(IllegalArgumentException.class, () -> new CartItem("p1", "Item", -50, 10, null));
        assertThrows(IllegalArgumentException.class, () -> new CartItem("p1", "Item", 50, -1, null));
        assertThrows(IllegalArgumentException.class, () -> new CartItem("", "Item", 50, 10, null));
    }
}
