package DemoValidation;

import DemoOfValidation.User;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;
import utilities.GsonUtility;
import utilities.JacksonUtility;
import utilities.JsonUtility;
import utilities.PropertiesUtility;

import static io.restassured.RestAssured.*;

public class DemoValidationTest {
    @Test
    public void fullDemoValidation() throws Exception {

        // ===============================
        // Load Properties
        // ===============================
        PropertiesUtility.load(
                "src/test/resources/config.properties");

        String baseUrl =
                PropertiesUtility.get("baseUrl");

        String endpoint =
                PropertiesUtility.get("endpoint");

        // ===============================
        // API Call
        // ===============================
        Response response =
                given()
                        .baseUri(baseUrl)
                        .when()
                        .get(endpoint)
                        .then()
                        .statusCode(200)
                        .extract()
                        .response();

        String responseBody = response.asString();
        System.out.println("Response:");
        System.out.println(responseBody);

        // ===============================
        // Read Expected JSON File
        // ===============================
        String expectedJson = JsonUtility.readJsonFile("src/test/resources/expectedUser.json");

        // ===============================
        // JsonPath Validation
        // ===============================
        String actualEmail = JsonUtility.getValue(responseBody, "data.email");
        String expectedEmail = JsonUtility.getValue(expectedJson, "data.email");
        Assert.assertEquals(actualEmail, expectedEmail);

        // ===============================
        // Gson Deserialization
        // ===============================
        User actualUser = GsonUtility.fromJson(response.jsonPath().getString("data"), User.class);
        System.out.println("Actual Name : " + actualUser.getFirst_name());

        // ===============================
        // Jackson Serialization
        // ===============================
        String userJson = JacksonUtility.toJson(actualUser);

        System.out.println("Serialized Again:");
        System.out.println(userJson);

        // ===============================
        // Final Validation
        // ===============================
        Assert.assertEquals(actualUser.getFirst_name(), "Janet");
        Assert.assertEquals(actualUser.getLast_name(), "Weaver");
    }
}