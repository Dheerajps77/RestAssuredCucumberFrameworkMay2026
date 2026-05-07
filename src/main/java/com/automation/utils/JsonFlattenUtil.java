package com.automation.utils;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.*;

public class JsonFlattenUtil {

    /**
     * Entry method to flatten any JSON string
     */
    public static Map<String, List<String>> flattenJson(String jsonString) {
        Map<String, List<String>> flatMap = new LinkedHashMap<String, List<String>>();
        JSONObject jsonObject = new JSONObject(jsonString);
        flatten("", jsonObject, flatMap);
        return flatMap;
    }

    /**
     * Recursive flatten logic
     */
    private static void flatten(String keyPrefix, Object value, Map<String, List<String>> flatMap) {

        if (value instanceof JSONObject) {
            JSONObject jsonObject = (JSONObject) value;
            Iterator<String> keys = jsonObject.keys();

            while (keys.hasNext()) {
                String key = keys.next();
                String newPrefix;

                if (keyPrefix.length() == 0) {
                    newPrefix = key;
                } else {
                    newPrefix = keyPrefix + "." + key;
                }
                flatten(newPrefix, jsonObject.get(key), flatMap);
            }

        } else if (value instanceof JSONArray) {
            JSONArray jsonArray = (JSONArray) value;

            for (int i = 0; i < jsonArray.length(); i++) {
                String newPrefix = keyPrefix + "[" + i + "]";
                flatten(newPrefix, jsonArray.get(i), flatMap);
            }

        } else {
            // Primitive value
            if (!flatMap.containsKey(keyPrefix)) {
                flatMap.put(keyPrefix, new ArrayList<String>());
            }
            if (value != null) {
                flatMap.get(keyPrefix).add(value.toString());
            } else {
                flatMap.get(keyPrefix).add(null);
            }
        }
    }

    /**
     * Generic value reader by key name
     */
    public static List<String> getValuesByKey(String jsonString, String searchKey) {
        Map<String, List<String>> flatMap = flattenJson(jsonString);
        List<String> result = new ArrayList<String>();

        for (Map.Entry<String, List<String>> entry : flatMap.entrySet()) {
            if (entry.getKey().endsWith(searchKey)) {
                result.addAll(entry.getValue());
            }
        }
        return result;
    }
}