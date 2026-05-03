package utilities;

import java.io.FileInputStream;
import java.util.Properties;

public class PropertiesUtility {

    private static Properties prop = new Properties();

    public static void load(String path) throws Exception {
        FileInputStream fis = new FileInputStream(path);
        prop.load(fis);
    }

    public static String get(String key) {
        return prop.getProperty(key);
    }

    public static int getInt(String key) {
        return Integer.parseInt(prop.getProperty(key));
    }
}
