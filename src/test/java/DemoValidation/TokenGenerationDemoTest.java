package DemoValidation;

import static io.restassured.RestAssured.given;

import org.testng.Assert;
import org.testng.annotations.Test;

import io.restassured.response.Response;

public class TokenGenerationDemoTest {

    private String token = "OLD_OR_EXPIRED_TOKEN";

    @Test
    public void verifyTokenExpiryHandling() {

        // If token is null or empty, generate a new one
        if (token == null || token.trim().isEmpty()) {
            token = generateToken();
        }

        // First API call
        Response response = callEmployeeAPI(token);

        // If token expired, refresh and retry once
        if (response.getStatusCode() == 401) {
            System.out.println("Token expired. Generating a new token...");
            token = generateToken();
            response = callEmployeeAPI(token);
        }

        Assert.assertEquals(response.getStatusCode(), 200);
        response.prettyPrint();
    }

    private Response callEmployeeAPI(String token) {
        return given()
                .baseUri("https://api.demo.com")
                .header("Authorization", "Bearer " + token)
                .when()
                .get("/employees/1");
    }

    private String generateToken() {
        Response response = given()
                .baseUri("https://api.demo.com")
                .contentType("application/json")
                .body("""
                        {
                          "username":"admin",
                          "password":"admin123"
                        }
                        """)
                .when()
                .post("/login");

        Assert.assertEquals(response.getStatusCode(), 200);
        return response.jsonPath().getString("access_token");
    }

}