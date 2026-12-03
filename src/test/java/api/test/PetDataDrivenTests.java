package api.test;

import api.endPoints.PetEndPoints;
import api.pojo.Pet;
import api.utilities.DataProviders;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.Test;

import java.util.List;

public class PetDataDrivenTests {
    private long createdPetId;

    @Test(dataProvider = "PetData", dataProviderClass = DataProviders.class)
    public void testCreateAndGetPetFromExcel(
            String caseId,
            String categoryName,
            String name,
            String photoUrl,
            String tagName,
            String status) {
        Pet payload = createPetPayload(categoryName, name, photoUrl, tagName, status);

        Response createResponse = PetEndPoints.createPet(payload);
        logResponse("Create Pet [" + caseId + "]", createResponse);

        Assert.assertEquals(createResponse.getStatusCode(), 200, createResponse.asString());
        createdPetId = createResponse.jsonPath().getLong("id");
        Assert.assertTrue(createdPetId > 0, "Create response should contain a generated pet ID.");
        Assert.assertEquals(createResponse.jsonPath().getString("name"), name);
        Assert.assertEquals(createResponse.jsonPath().getString("status"), status);

        Response getResponse = PetEndPoints.getPet(createdPetId);
        logResponse("Get Pet [" + caseId + "]", getResponse);

        Assert.assertEquals(getResponse.getStatusCode(), 200, getResponse.asString());
        Assert.assertEquals(getResponse.jsonPath().getLong("id"), createdPetId);
        Assert.assertEquals(getResponse.jsonPath().getString("category.name"), categoryName);
        Assert.assertEquals(getResponse.jsonPath().getString("name"), name);
        Assert.assertEquals(getResponse.jsonPath().getList("photoUrls"), List.of(photoUrl));
        Assert.assertEquals(getResponse.jsonPath().getString("tags[0].name"), tagName);
        Assert.assertEquals(getResponse.jsonPath().getString("status"), status);
    }

    @AfterMethod(alwaysRun = true)
    public void cleanupCreatedPet() {
        if (createdPetId > 0) {
            Response response = PetEndPoints.deletePet(createdPetId);
            logResponse("Cleanup Pet [" + createdPetId + "]", response);
            Assert.assertEquals(response.getStatusCode(), 200, response.asString());
            createdPetId = 0;
        }
    }

    private Pet createPetPayload(
            String categoryName, String name, String photoUrl, String tagName, String status) {
        Pet payload = new Pet();
        Pet.Category category = new Pet.Category();
        category.setName(categoryName);
        payload.setCategory(category);
        payload.setName(name);
        payload.setPhotoUrls(List.of(photoUrl));

        Pet.Tag tag = new Pet.Tag();
        tag.setName(tagName);
        payload.setTags(List.of(tag));
        payload.setStatus(status);
        return payload;
    }

    private void logResponse(String operation, Response response) {
        System.out.println("===== " + operation + " Response =====");
        response.then().log().all();
    }
}
