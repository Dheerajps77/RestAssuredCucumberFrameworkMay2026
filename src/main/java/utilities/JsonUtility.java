package utilities;

import java.nio.file.Files;
import java.nio.file.Path;

import io.restassured.path.json.JsonPath;

public class JsonUtility {

    public static String readJsonFile(String path)
            throws Exception {

        return Files.readString(Path.of(path));
    }

    public static String getValue(String json,
                                  String path) {

        JsonPath jp = new JsonPath(json);
        return jp.getString(path);
    }
}
