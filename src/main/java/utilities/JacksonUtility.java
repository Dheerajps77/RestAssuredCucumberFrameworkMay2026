package utilities;

import com.fasterxml.jackson.databind.ObjectMapper;

public class JacksonUtility {

    private static ObjectMapper mapper =
            new ObjectMapper();

    public static String toJson(Object obj)
            throws Exception {

        return mapper.writeValueAsString(obj);
    }

    public static <T> T fromJson(String json,
                                 Class<T> cls)
            throws Exception {

        return mapper.readValue(json, cls);
    }
}
