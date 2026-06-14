package com.automation.SaveResponse;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.File;

public class SaveJavaObjectToFileInJSONFormat {
    public static void main(String[] args) throws Exception {
        Employee employee = new Employee(101, "Dheeraj", "QA");
        ObjectMapper mapper = new ObjectMapper();
        mapper.writerWithDefaultPrettyPrinter().writeValue(new File(System.getProperty("user.dir")+"src/test/resources/JsonFileGenerated/response.json"), employee);
        System.out.println("JSON Saved Successfully");
    }
}
