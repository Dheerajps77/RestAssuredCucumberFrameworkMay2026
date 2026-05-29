package DemoTestOfJacksonAndGson;

import com.automation.specifications.RequestSpecificationManager;
import io.restassured.RestAssured;
import io.restassured.response.Response;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import static io.restassured.RestAssured.given;

public class FileDownloadUtils {

    public static File downloadFile(String endpoint, String destinationPath) {
        try {
            Response response = given()
                    .spec(RequestSpecificationManager.getBaseRequestSpecification())
                    .get(endpoint);
            response.then().statusCode(200);

            byte[] fileData = response.asByteArray();
            Path path = Paths.get(destinationPath);
            Files.write(path, fileData);

            File downloadedFile = path.toFile();
            if (!downloadedFile.exists()) {
                throw new RuntimeException("Download failed");
            }

            if (downloadedFile.length() <= 0) {
                throw new RuntimeException("Empty file downloaded");
            }

            return downloadedFile;

        } catch (Exception e) {
            throw new RuntimeException("Download validation failed", e);
        }
    }

    public static boolean isFileDownloadedSelenium(String downloadPath, String fileName) {
        File file = new File(downloadPath + File.separator + fileName);
        int waitTime = 20;

        while (waitTime > 0) {
            if (file.exists()) {
                return true;
            }
            waitTime--;
            try {
                Thread.sleep(1000);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return false;
    }
}