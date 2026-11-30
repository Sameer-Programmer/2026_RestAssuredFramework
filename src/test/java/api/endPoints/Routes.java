package api.endPoints;

import java.util.Locale;
import java.util.ResourceBundle;

public class Routes {

    private static final String environment =
            System.getProperty("env", "dev").toLowerCase(Locale.ROOT);

    private static final ResourceBundle ROUTES =
            ResourceBundle.getBundle(environment + "Routes");

    public static final String base_url = ROUTES.getString("base_url");
    public static final String post_url = ROUTES.getString("post_url");
    public static final String get_url = ROUTES.getString("get_url");
    public static final String update_url = ROUTES.getString("update_url");
    public static final String delete_url = ROUTES.getString("delete_url");

}
