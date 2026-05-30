package com.automation.SaveResponse;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import io.restassured.response.Response;

import java.io.FileWriter;
import java.io.IOException;

import static io.restassured.RestAssured.given;

public class SaveAPIResponseToJSONUsingGson {

    public static void main(String[] args) throws IOException {

        Response response = given()
                .get("/users");
        String responseBody = response.asPrettyString();
        JsonElement jsonElement = JsonParser.parseString(responseBody);

        Gson gson = new GsonBuilder()
                .setPrettyPrinting()
                .create();

        FileWriter writer = new FileWriter(System.getProperty("user.dir")+"/src/test/resources/JsonFileGenerated/response.json");
        gson.toJson(jsonElement, writer);

        writer.flush();
        writer.close();
    }
}
