package api.utilities;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

public class ConfigReader {

    public static String getApiKey() {

        Properties prop = new Properties();

        try {
            FileInputStream fis = new FileInputStream(".env");
            prop.load(fis);
            fis.close();

        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        return prop.getProperty("API_KEY");
    }
}