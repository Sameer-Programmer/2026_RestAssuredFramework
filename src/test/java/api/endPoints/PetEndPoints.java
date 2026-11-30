package api.endPoints;

import api.payload.Pet;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static io.restassured.RestAssured.given;

public class PetEndPoints {

    private static RequestSpecification request() {
        String apiKey = System.getProperty("api_key");
        if (apiKey == null || apiKey.isBlank()) {
            apiKey = System.getenv("API_KEY");
        }
        if (apiKey == null || apiKey.isBlank()) {
            apiKey = readApiKeyFromEnvFile();
        }
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException(
                    "Petstore API key not found. Set api_key in the project-root .env file, "
                            + "API_KEY environment variable, or -Dapi_key JVM property.");
        }

        return given()
                .header("api_key", apiKey)
                .accept(ContentType.JSON);
    }

    private static String readApiKeyFromEnvFile() {
        Path envFile = Path.of(".env");
        if (!Files.exists(envFile)) {
            return null;
        }

        try {
            for (String line : Files.readAllLines(envFile, StandardCharsets.UTF_8)) {
                String trimmedLine = line.trim();
                if (trimmedLine.isEmpty() || trimmedLine.startsWith("#")) {
                    continue;
                }

                int separator = trimmedLine.indexOf('=');
                if (separator < 0) {
                    continue;
                }

                String key = trimmedLine.substring(0, separator).trim();
                if (!key.equals("API_KEY") && !key.equals("api_key")) {
                    continue;
                }

                String value = trimmedLine.substring(separator + 1).trim();
                if (value.length() >= 2
                        && ((value.startsWith("\"") && value.endsWith("\""))
                        || (value.startsWith("'") && value.endsWith("'")))) {
                    value = value.substring(1, value.length() - 1);
                }
                return value;
            }
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to read the project-root .env file.", exception);
        }
        return null;
    }

    public static Response createPet(Pet payload) {
        return request()
                .contentType(ContentType.JSON)
                .body(payload)
                .when()
                .post(Routes.pet_create_url);
    }

    public static Response getPet(long petId) {
        return request()
                .pathParam("petId", petId)
                .when()
                .get(Routes.pet_get_url);
    }

    public static Response findPetsByStatus(String status) {
        return request()
                .queryParam("status", status)
                .when()
                .get(Routes.pet_find_by_status_url);
    }

    public static Response uploadPetImage(long petId, File image, String additionalMetadata) {
        RequestSpecification request = request()
                .pathParam("petId", petId)
                .multiPart("file", image);
        if (additionalMetadata != null) {
            request.multiPart("additionalMetadata", additionalMetadata);
        }
        return request
                .when()
                .post(Routes.pet_upload_image_url);
    }

    public static Response updatePet(Pet payload) {
        return request()
                .contentType(ContentType.JSON)
                .body(payload)
                .when()
                .put(Routes.pet_update_url);
    }

    public static Response updatePetNameAndStatus(long petId, String name, String status) {
        return request()
                .pathParam("petId", petId)
                .contentType(ContentType.URLENC)
                .formParam("name", name)
                .formParam("status", status)
                .when()
                .post(Routes.pet_update_name_status_url);
    }

    public static Response deletePet(long petId) {
        return request()
                .pathParam("petId", petId)
                .when()
                .delete(Routes.pet_delete_url);
    }
}
