
package api.test;

import api.endPoints.PetEndPoints;
import api.payload.PetPayload;
import api.utilities.DataProviders;
import io.restassured.response.Response;
import org.testng.annotations.Test;

import java.util.List;

import static org.testng.Assert.assertEquals;

public class Test {

    @Test(dataProvider = "PetData",
            dataProviderClass = DataProviders.class)

    public void testCreatePet(
            String caseId,
            String categoryName,
            String petName,
            String photoUrl,
            String tagName,
            String status) {

        // 1. Create PetPayload object
        PetPayload pet = new PetPayload();

        // 2. Set Category details
        PetPayload.Category category = new PetPayload.Category();
        category.setName(categoryName);

        pet.setCategory(category);

        // 3. Set Pet name
        pet.setName(petName);

        // 4. Set Photo URL
        pet.setPhotoUrls(List.of(photoUrl));

        // 5. Set Tag details
        PetPayload.Tag tag = new PetPayload.Tag();
        tag.setName(tagName);

        pet.setTags(List.of(tag));

        // 6. Set Pet status
        pet.setStatus(status);

        // 7. Send POST request to create Pet
        Response rs = PetEndPoints.createPet(pet);

        // 8. Print Test Case ID
        System.out.println("Test Case ID: " + caseId);

        // 9. Print API response
        rs.then().log().all();

        // 10. Validate HTTP status code
        assertEquals(rs.getStatusCode(), 200);

        // 11. Validate Pet name
        assertEquals(
                rs.jsonPath().getString("name"),
                petName
        );

        // 12. Validate Category name
        assertEquals(
                rs.jsonPath().getString("category.name"),
                categoryName
        );

        // 13. Validate Pet status
        assertEquals(
                rs.jsonPath().getString("status"),
                status
        );

        // 14. Validate Tag name
        assertEquals(
                rs.jsonPath().getString("tags[0].name"),
                tagName
        );
    }
}