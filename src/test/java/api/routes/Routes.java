package api.routes;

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
    public static final String pet_base_url = ROUTES.getString("pet_base_url");
    public static final String pet_create_url = ROUTES.getString("pet_create_url");
    public static final String pet_get_url = ROUTES.getString("pet_get_url");
    public static final String pet_find_by_status_url = ROUTES.getString("pet_find_by_status_url");
    public static final String pet_upload_image_url = ROUTES.getString("pet_upload_image_url");
    public static final String pet_update_url = ROUTES.getString("pet_update_url");
    public static final String pet_update_name_status_url = ROUTES.getString("pet_update_name_status_url");
    public static final String pet_delete_url = ROUTES.getString("pet_delete_url");
    public static final String store_order_url = ROUTES.getString("store_order_url");

}
