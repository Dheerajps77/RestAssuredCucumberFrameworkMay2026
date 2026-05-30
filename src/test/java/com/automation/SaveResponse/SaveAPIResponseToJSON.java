package com.automation.SaveResponse;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.restassured.response.Response;

import java.io.File;
import java.io.IOException;

import static io.restassured.RestAssured.given;

public class SaveAPIResponseToJSON {

    public static void main(String[] args) throws IOException {
        Response response = given()
                        .get("/users");

        String responseBody =response.getBody().asPrettyString();
        ObjectMapper mapper = new ObjectMapper();
        JsonNode jsonNode = mapper.readTree(responseBody);
        mapper.writerWithDefaultPrettyPrinter().writeValue(new File(System.getProperty("user.dir")+"/src/test/resources/JsonFileGenerated/response.json"),jsonNode);
    }
}
