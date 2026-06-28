package DemoValidation;
import static io.restassured.RestAssured.given;

import org.testng.Assert;
import org.testng.annotations.Test;

import io.restassured.response.Response;

public class Retry429DemoTest {

    @Test
    public void verifyRetryMechanismFor429() throws InterruptedException {

        int maxRetries = 3;
        int attempt = 1;
        Response response = null;

        while (attempt <= maxRetries) {
            System.out.println("Attempt : " + attempt);

            response = given()
                    .baseUri("https://api.demo.com")
                    .when()
                    .get("/employees");

            if (response.getStatusCode() == 200) {
                System.out.println("Request Successful.");
                break;
            }

            if (response.getStatusCode() == 429) {
                System.out.println("Received 429 Too Many Requests.");
                // Wait before retrying
                Thread.sleep(3000);
                attempt++;
            } else {
                break;
            }
        }
        Assert.assertEquals(response.getStatusCode(), 200);
        response.prettyPrint();
    }

}