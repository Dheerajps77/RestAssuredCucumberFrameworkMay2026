package utilities;

import com.google.gson.Gson;

public class GsonUtility {

    private static Gson gson = new Gson();

    //Serializes object to JSON using Gson (compact format).
    public static String toJson(Object obj) {
        return gson.toJson(obj);
    }

    //  Deserializes JSON string to object using Gson.
    public static <T> T fromJson(String json, Class<T> cls) {
        return gson.fromJson(json, cls);
    }
}
