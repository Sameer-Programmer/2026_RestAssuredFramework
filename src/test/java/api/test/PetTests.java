package api.test;

import api.endPoints.PetEndPoints;
import api.payload.PetPayloadBuilder;
import api.pojo.Pet;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.ITestContext;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.io.File;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

public class PetTests {

    static final String PET_IDS_CONTEXT_KEY = "petIdsByCaseId";

    @BeforeClass
    public void initializePetIds(ITestContext context) {
        context.setAttribute(PET_IDS_CONTEXT_KEY, new ConcurrentHashMap<String, Long>());
    }

    @Test(dataProvider = "PetData",
            dataProviderClass = api.utilities.DataProviders.class)
    public void testCreatePet(
            ITestContext context,
            String caseId,
            String categoryName,
            String petName,
            String photoUrl,
            String tagName,
            String status) {
        Pet pet = PetPayloadBuilder.createPetPayload(
                categoryName, petName, photoUrl, tagName, status);

        Response response = PetEndPoints.createPet(pet);
        response.then().log().all();
        Assert.assertEquals(response.getStatusCode(), 200, response.asString());
        Assert.assertEquals(response.jsonPath().getString("name"), petName);
        Assert.assertEquals(response.jsonPath().getString("status"), status);

        long petId = response.jsonPath().getLong("id");
        Assert.assertTrue(petId > 0, "Create response should contain a valid pet ID.");
        storePetId(context, caseId, petId);
    }

    @Test(
            dependsOnMethods = "api.test.StoreTests.testCreateStoreOrderUsingContextPetId",
            dataProvider = "PetData",
            dataProviderClass = api.utilities.DataProviders.class)
    public void testGetPet(
            ITestContext context,
            String caseId,
            String categoryName,
            String petName,
            String photoUrl,
            String tagName,
            String status) {
        long petId = getPetId(context, caseId);

        Response response = PetEndPoints.getPet(petId);
        response.then().log().all();
        Assert.assertEquals(response.getStatusCode(), 200, response.asString());
        Assert.assertEquals(response.jsonPath().getLong("id"), petId);
        Assert.assertEquals(response.jsonPath().getString("name"), petName);
        Assert.assertEquals(response.jsonPath().getString("status"), status);
    }

    @Test(
            dependsOnMethods = "testGetPet",
            dataProvider = "PetData",
            dataProviderClass = api.utilities.DataProviders.class)
    public void testGetPetsByStatus(
            ITestContext context,
            String caseId,
            String categoryName,
            String petName,
            String photoUrl,
            String tagName,
            String status) {
        Response response = PetEndPoints.findPetsByStatus(status);
        response.then().log().all();
        Assert.assertEquals(response.getStatusCode(), 200, response.asString());
        Assert.assertTrue(
                response.jsonPath().getList("id", Long.class).contains(getPetId(context, caseId)),
                "The pet created for this workflow should appear in the status results.");
    }

    @Test(
            dependsOnMethods = "testGetPetsByStatus",
            dataProvider = "PetData",
            dataProviderClass = api.utilities.DataProviders.class)
    public void testUploadPetImage(
            ITestContext context,
            String caseId,
            String categoryName,
            String petName,
            String photoUrl,
            String tagName,
            String status) {
        File image = new File(
                System.getProperty("user.dir"),
                "src/test/java/api/utilities/PetDataProvider Logic Infographic.png");
        Assert.assertTrue(image.isFile(), "Pet image test file does not exist: " + image);

        Response response = PetEndPoints.uploadPetImage(
                getPetId(context, caseId), image, "Pet test image upload");
        response.then().log().all();
        Assert.assertEquals(response.getStatusCode(), 200, response.asString());
    }

    @Test(
            dependsOnMethods = "testUploadPetImage",
            dataProvider = "PetData",
            dataProviderClass = api.utilities.DataProviders.class)
    public void testUpdatePet(
            ITestContext context,
            String caseId,
            String categoryName,
            String petName,
            String photoUrl,
            String tagName,
            String status) {
        long petId = getPetId(context, caseId);
        String updatedName = petName + "-Updated";
        String updatedStatus = getUpdatedStatus(status);
        Pet pet = PetPayloadBuilder.createPetPayload(
                categoryName, updatedName, photoUrl, tagName, updatedStatus);
        pet.setId(petId);

        Response response = PetEndPoints.updatePet(pet);
        response.then().log().all();
        Assert.assertEquals(response.getStatusCode(), 200, response.asString());
        Assert.assertEquals(response.jsonPath().getLong("id"), petId);
        Assert.assertEquals(response.jsonPath().getString("name"), updatedName);
        Assert.assertEquals(response.jsonPath().getString("status"), updatedStatus);
    }

    @Test(
            dependsOnMethods = "testUpdatePet",
            dataProvider = "PetData",
            dataProviderClass = api.utilities.DataProviders.class)
    public void testUpdatePetNameAndStatus(
            ITestContext context,
            String caseId,
            String categoryName,
            String petName,
            String photoUrl,
            String tagName,
            String status) {
        long petId = getPetId(context, caseId);
        String name = petName + "-Updated-form";
        String updatedStatus = getUpdatedStatus(status);

        Response response = PetEndPoints.updatePetNameAndStatus(petId, name, updatedStatus);
        response.then().log().all();
        Assert.assertEquals(response.getStatusCode(), 200, response.asString());

        Response getResponse = PetEndPoints.getPet(petId);
        getResponse.then().log().all();
        Assert.assertEquals(getResponse.getStatusCode(), 200, getResponse.asString());
        Assert.assertEquals(getResponse.jsonPath().getString("name"), name);
        Assert.assertEquals(getResponse.jsonPath().getString("status"), updatedStatus);
    }

    @Test(
            dependsOnMethods = "testUpdatePetNameAndStatus",
            dataProvider = "PetData",
            dataProviderClass = api.utilities.DataProviders.class)
    public void testDeletePet(
            ITestContext context,
            String caseId,
            String categoryName,
            String petName,
            String photoUrl,
            String tagName,
            String status) {
        long petId = getPetId(context, caseId);

        Response response = PetEndPoints.deletePet(petId);
        response.then().log().all();
        Assert.assertEquals(response.getStatusCode(), 200, response.asString());
        removePetId(context, caseId);
    }

    @AfterClass(alwaysRun = true)
    public void cleanupPetIfWorkflowFails(ITestContext context) {
        ConcurrentMap<String, Long> petIds = getPetIds(context);
        for (Long petId : petIds.values()) {
            Response response = PetEndPoints.deletePet(petId);
            response.then().log().all();
            Assert.assertEquals(response.getStatusCode(), 200, response.asString());
        }
        context.removeAttribute(PET_IDS_CONTEXT_KEY);
    }

    static void storePetId(ITestContext context, String caseId, long petId) {
        getPetIds(context).put(caseId, petId);
    }

    static long getPetId(ITestContext context, String caseId) {
        Long petId = getPetIds(context).get(caseId);
        Assert.assertNotNull(petId, "Pet ID is missing from the TestNG context for " + caseId);
        return petId;
    }

    static void removePetId(ITestContext context, String caseId) {
        getPetIds(context).remove(caseId);
    }

    private static ConcurrentMap<String, Long> getPetIds(ITestContext context) {
        Object value = context.getAttribute(PET_IDS_CONTEXT_KEY);
        Assert.assertTrue(
                value instanceof ConcurrentMap<?, ?>,
                "Pet ID context attribute has not been initialized correctly.");
        @SuppressWarnings("unchecked")
        ConcurrentMap<String, Long> petIds = (ConcurrentMap<String, Long>) value;
        return petIds;
    }

    private String getUpdatedStatus(String status) {
        return status.equalsIgnoreCase("available") ? "sold" : "available";
    }

}
