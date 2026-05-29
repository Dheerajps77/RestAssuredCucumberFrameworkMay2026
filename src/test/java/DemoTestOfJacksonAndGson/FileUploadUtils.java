package DemoTestOfJacksonAndGson;

import com.automation.specifications.RequestSpecificationBuilder;
import com.automation.specifications.RequestSpecificationManager;
import io.restassured.response.Response;

import java.io.File;

import static io.restassured.RestAssured.given;

public class FileUploadUtils {

    public static Response uploadFile(String endpoint,File file) {
        Response response = given()
                        .spec(RequestSpecificationManager.getBaseRequestSpecification())
                        .multiPart("file", file)
                        .post(endpoint);
        return response;
    }

    public static Response uploadDocument(String endpoint,File file,String documentType) {
        Response response = given()
                        .spec(RequestSpecificationManager.getBaseRequestSpecification())
                        .multiPart("file", file)
                        .formParam("documentType",documentType)
                        .post(endpoint);
        return response;
    }
}