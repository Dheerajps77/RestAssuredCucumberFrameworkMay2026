package DemoTestOfJacksonAndGson;

import com.automation.pojo.Employee;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;

import java.nio.file.Files;
import java.nio.file.Path;

public class GsonDemo {

    public static void main(String[] args) throws Exception {

        Gson gson = new GsonBuilder()
                        .setPrettyPrinting()
                        .create();

        // ====================================
        // 1. READ JSON FILE
        // ====================================
        String jsonFileData = Files.readString(Path.of( System.getProperty("user.dir")+"/src/test/resources/testdata/employee.json"));
        System.out.println(jsonFileData);

        // ====================================
        // 2. DESERIALIZATION
        // FILE -> OBJECT
        // ====================================
        Employee emp = gson.fromJson(jsonFileData, Employee.class);
        System.out.println(emp.getName());
        System.out.println(emp.getAddress().getCity());
        System.out.println(emp.getSkills().get(0));

        // ====================================
        // 3. VALIDATE FILE DATA
        // ====================================

        assert emp.getId() == 101;
        assert emp.getName().equals("Dheeraj");
        assert emp.getAddress().getCity().equals("Delhi");

        // ====================================
        // 4. SERIALIZATION
        // OBJECT -> JSON
        // ====================================
        String requestBody = gson.toJson(emp);
        System.out.println(requestBody);

        // ====================================
        // 5. API RESPONSE
        // ====================================

        String apiResponse =
                "{ \"id\":101,\"name\":\"Dheeraj\",\"email\":\"dheeraj@gmail.com\",\"skills\":[\"Java\",\"Selenium\"],\"address\":{\"city\":\"Delhi\",\"pin\":110001}}";

        // ====================================
        // 6. DESERIALIZE RESPONSE
        // ====================================
        Employee actual = gson.fromJson(apiResponse, Employee.class);

        // ====================================
        // 7. VALIDATE RESPONSE
        // ====================================

        assert actual.getSkills().contains("Java");
        assert actual.getAddress().getCity().equals("Delhi");

        // ====================================
        // 8. COMPARE FILE WITH RESPONSE
        // ====================================

        JsonElement expected = JsonParser.parseString(jsonFileData);
        JsonElement response = JsonParser.parseString(apiResponse);
        System.out.println(expected.equals(response));

    }
}
