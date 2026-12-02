
package api.endPoints;

import api.payload.PetPayload;
import api.routes.Routes;
import api.utilities.ConfigReader;

import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.io.File;

import static io.restassured.RestAssured.given;

public class PetEndPoints {

    private static RequestSpecification request() {

        return given()
                .header("api_key", ConfigReader.getApiKey())
                .accept(ContentType.JSON);
    }

    // Create Pet
    public static Response createPet(PetPayload payload) {

        return request()
                .contentType(ContentType.JSON)
                .body(payload)
                .when()
                .post(Routes.pet_create_url);
    }

    // Get Pet
    public static Response getPet(long petId) {

        return request()
                .pathParam("petId", petId)
                .when()
                .get(Routes.pet_get_url);
    }

    // Find Pets By Status
    public static Response findPetsByStatus(String status) {

        return request()
                .queryParam("status", status)
                .when()
                .get(Routes.pet_find_by_status_url);
    }

    // Upload Pet Image
    public static Response uploadPetImage(
            long petId, File image, String additionalMetadata) {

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

    // Update Pet
    public static Response updatePet(PetPayload payload) {

        return request()
                .contentType(ContentType.JSON)
                .body(payload)
                .when()
                .put(Routes.pet_update_url);
    }

    // Update Pet Name And Status
    public static Response updatePetNameAndStatus(
            long petId, String name, String status) {

        return request()
                .pathParam("petId", petId)
                .contentType(ContentType.URLENC)
                .formParam("name", name)
                .formParam("status", status)
                .when()
                .post(Routes.pet_update_name_status_url);
    }

    // Delete Pet
    public static Response deletePet(long petId) {

        return request()
                .pathParam("petId", petId)
                .when()
                .delete(Routes.pet_delete_url);
    }
}
