package DemoTestOfJacksonAndGson;

import com.automation.pojo.Employee;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.JsonNode;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;

public class JacksonDemo {

    public static void main(String[] args) throws Exception {
        ObjectMapper mapper = new ObjectMapper();

        // ====================================
        // 1. READ JSON FILE
        // ====================================

        String jsonFileData = Files.readString(Path.of(System.getProperty("user.dir")+"/src/test/resources/testdata/employee.json"));
        System.out.println(jsonFileData);

        // ====================================
        // 2. DESERIALIZATION
        // JSON FILE -> JAVA OBJECT
        // ====================================

        Employee emp = mapper.readValue(new File(System.getProperty("user.dir")+"/src/test/resources/testdata/employee.json"), Employee.class);

        System.out.println(emp.getName());
        System.out.println(emp.getAddress().getCity());
        System.out.println(emp.getSkills().get(0));

        // ====================================
        // 3. VALIDATE JSON FILE DATA
        // ====================================

        assert emp.getId() == 101;
        assert emp.getName().equals("Dheeraj");
        assert emp.getAddress().getCity().equals("Delhi");

        // ====================================
        // 4. SERIALIZATION
        // JAVA OBJECT -> JSON
        // ====================================

        String requestBody = mapper.writerWithDefaultPrettyPrinter().writeValueAsString(emp);
        System.out.println(requestBody);

        // ====================================
        // 5. API RESPONSE (Dummy Example)
        // ====================================
        String apiResponse =
                "{ \"id\":101,\"name\":\"Dheeraj\",\"email\":\"dheeraj@gmail.com\",\"skills\":[\"Java\",\"Selenium\"],\"address\":{\"city\":\"Delhi\",\"pin\":110001}}";

        // ====================================
        // 6. DESERIALIZE API RESPONSE
        // ====================================

        Employee actual =  mapper.readValue( apiResponse, Employee.class);

        // ====================================
        // 7. VALIDATE API RESPONSE
        // ====================================

        assert actual.getName().equals("Dheeraj");
        assert actual.getSkills().contains("Java");

        // ====================================
        // 8. COMPARE FILE WITH RESPONSE
        // ====================================

        JsonNode expectedNode = mapper.readTree(jsonFileData);
        JsonNode actualNode = mapper.readTree(apiResponse);

        System.out.println(expectedNode.equals(actualNode));

    }
}