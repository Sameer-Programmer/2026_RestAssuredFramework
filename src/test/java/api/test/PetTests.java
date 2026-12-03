
package api.test;

import api.endPoints.PetEndPoints;
import api.payload.PetPayloadBuilder;
import api.pojo.Pet;
import api.utilities.DataProviders;

import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.Test;

public class PetTests {

    private Long createdPetId;

    @Test(dataProvider = "PetData", dataProviderClass = DataProviders.class)
    public void testCreateGetUpdateAndDeletePet(
            String caseId,
            String categoryName,
            String petName,
            String photoUrl,
            String tagName,
            String status) {

        System.out.println("Executing Test Case: " + caseId);

        Pet pet = PetPayloadBuilder.createPetPayload(
                categoryName, petName, photoUrl, tagName, status);

        // CREATE
        Response createResponse = PetEndPoints.createPet(pet);
        createResponse.then().log().all();
        Assert.assertEquals(createResponse.getStatusCode(), 200, createResponse.asString());

        createdPetId = createResponse.jsonPath().getLong("id");
        Assert.assertTrue(createdPetId != null && createdPetId > 0,
                "Create response should contain a valid pet ID.");
        Assert.assertEquals(createResponse.jsonPath().getString("name"), petName);
        Assert.assertEquals(createResponse.jsonPath().getString("status"), status);

        // READ
        Response getResponse = PetEndPoints.getPet(createdPetId);
        getResponse.then().log().all();
        Assert.assertEquals(getResponse.getStatusCode(), 200, getResponse.asString());
        Assert.assertEquals(getResponse.jsonPath().getLong("id"), createdPetId);
        Assert.assertEquals(getResponse.jsonPath().getString("name"), petName);
        Assert.assertEquals(getResponse.jsonPath().getString("status"), status);

        // FIND BY STATUS
        Response findResponse = PetEndPoints.findPetsByStatus(status);
        findResponse.then().log().all();
        Assert.assertEquals(findResponse.getStatusCode(), 200, findResponse.asString());

        // UPDATE (full payload update)
        String updatedName = petName + "-Updated";
        String updatedStatus = status.equalsIgnoreCase("available") ? "sold" : "available";
        pet.setId(createdPetId);
        pet.setName(updatedName);
        pet.setStatus(updatedStatus);

        Response updateResponse = PetEndPoints.updatePet(pet);
        updateResponse.then().log().all();
        Assert.assertEquals(updateResponse.getStatusCode(), 200, updateResponse.asString());
        Assert.assertEquals(updateResponse.jsonPath().getString("name"), updatedName);
        Assert.assertEquals(updateResponse.jsonPath().getString("status"), updatedStatus);

        // Verify updated data
        Response updatedGetResponse = PetEndPoints.getPet(createdPetId);
        System.out.println("Below updated Data ");
        updatedGetResponse.then().log().all();
        Assert.assertEquals(updatedGetResponse.getStatusCode(), 200, updatedGetResponse.asString());
        Assert.assertEquals(updatedGetResponse.jsonPath().getString("name"), updatedName);
        Assert.assertEquals(updatedGetResponse.jsonPath().getString("status"), updatedStatus);

        // DELETE
        long deletedPetId = createdPetId;
        Response deleteResponse = PetEndPoints.deletePet(deletedPetId);
        deleteResponse.then().log().all();
        Assert.assertEquals(deleteResponse.getStatusCode(), 200, deleteResponse.asString());

        createdPetId = null;
    }

    @AfterMethod(alwaysRun = true)
    public void cleanupCreatedPet() {
        if (createdPetId != null && createdPetId > 0) {
            Response deleteResponse = PetEndPoints.deletePet(createdPetId);
            deleteResponse.then().log().all();
            createdPetId = null;
        }
    }
}
