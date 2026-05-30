package com.automation.SaveResponse;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.FileWriter;
import java.io.IOException;

public class SavePOJOToJSONUsingGson {

    public static void main(String[] args) throws IOException {
        Employee employee = new Employee(101, "Dheeraj", "QA");
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        FileWriter writer =new FileWriter(System.getProperty("user.dir")+"/src/test/resources/JsonFileGenerated/response.json");
        gson.toJson(employee, writer);
        writer.flush();
        writer.close();
        System.out.println("JSON Saved Successfully");
    }
}
