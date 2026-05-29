package DemoTestOfJacksonAndGson;

import com.automation.specifications.RequestSpecificationManager;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

public class RetryExecutor {

    private static final int MAX_RETRY = 3;

    public static Response executeGet(String endpoint) {
        int retry = 0;
        while (retry < MAX_RETRY) {
            Response response = given()
                    .spec(RequestSpecificationManager.getBaseRequestSpecification())
                    .get(endpoint);

            if (response.statusCode() != 429) {
                return response;
            }
            waitForRetry(response);
            retry++;
        }
        throw new RuntimeException("Rate limit exceeded");
    }

    private static void waitForRetry(Response response) {
        try {
            String retryAfter = response.getHeader("Retry-After");
            int waitTime = 2;

            if (retryAfter != null) {
                waitTime = Integer.parseInt(retryAfter);
            }
            Thread.sleep(waitTime * 1000L);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}