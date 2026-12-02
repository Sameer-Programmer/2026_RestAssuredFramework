package api.test;

import api.endPoints.PetEndPoints;
import api.payload.PetPayload;
import com.github.javafaker.Faker;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.DataProvider;
import org.testng.ITestContext;
import org.testng.annotations.Test;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Base64;
import java.util.List;
import java.util.Map;

public class PetTests {
    public static final String PET_ID_CONTEXT_KEY = "petId";

    private static final String[] CATEGORIES = {"Tiger", "Dog", "Cat", "Elephant", "Fox"};
    private static final String[] TAGS = {"Wild Animal", "Domestic", "Rescue", "Healthy", "Adopt"};
    private static final String[] STATUSES = {"available", "pending", "sold"};
    private static final long NON_EXISTENT_PET_ID = 0L;
    private static final byte[] TEST_PNG = Base64.getDecoder().decode(
            "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mP8/x8AAwMCAO+/lS8AAAAASUVORK5CYII=");

    private final Faker faker = new Faker();
    private PetPayload petPayload;
    private long createdPetId;
    private long deletedPetId;

    @BeforeClass
    public void setup() {
        petPayload = createPetPayload();
    }

    private PetPayload createPetPayload() {
        PetPayload petPayload = new PetPayload();
        PetPayload.Category category = new PetPayload.Category();
        category.setName(faker.options().option(CATEGORIES));
        petPayload.setCategory(category);
        petPayload.setName(faker.name().firstName() + "-pet");
        petPayload.setPhotoUrls(List.of("https://example.com/pets/" + faker.lorem().word() + ".jpg"));

        PetPayload.Tag tag = new PetPayload.Tag();
        tag.setName(faker.options().option(TAGS));
        petPayload.setTags(List.of(tag));
        petPayload.setStatus(faker.options().option(STATUSES));
        return petPayload;
    }

    private void logResponse(String operation, Response response) {
        System.out.println("===== " + operation + " Response =====");
        response.then().log().all();
    }

    @Test
    public void testCreatePet(ITestContext context) {
        Response response = PetEndPoints.createPet(petPayload);
        logResponse("Create Pet", response);

        Assert.assertEquals(response.getStatusCode(), 200, response.asString());
        createdPetId = response.jsonPath().getLong("id");
        Assert.assertTrue(createdPetId > 0, "Create response should contain a generated pet ID.");
        context.setAttribute(PET_ID_CONTEXT_KEY, createdPetId);
        Assert.assertEquals(response.jsonPath().getString("name"), petPayload.getName());
        Assert.assertEquals(response.jsonPath().getString("status"), petPayload.getStatus());
    }



    @Test(dependsOnMethods = "testCreatePet")
    public void testGetPetById(ITestContext context) {
        long petId = getPetIdFromContext(context);
        Response response = PetEndPoints.getPet(petId);
        logResponse("Get Pet by ID", response);

        Assert.assertEquals(response.getStatusCode(), 200, response.asString());
        Assert.assertEquals(response.jsonPath().getLong("id"), petId);
        Assert.assertEquals(response.jsonPath().getString("name"), petPayload.getName());
        Assert.assertEquals(response.jsonPath().getString("category.name"), petPayload.getCategory().getName());
        Assert.assertEquals(response.jsonPath().getString("status"), petPayload.getStatus());
        Assert.assertEquals(response.jsonPath().getList("photoUrls"), petPayload.getPhotoUrls());
        Assert.assertEquals(response.jsonPath().getString("tags[0].name"), petPayload.getTags().get(0).getName());
    }

    @DataProvider(name = "validPetStatuses")
    public Object[][] validPetStatuses() {
        return new Object[][]{{"available"}, {"pending"}, {"sold"}};
    }

    @Test(dataProvider = "validPetStatuses")
    public void testFindPetsByStatus(String status) {
        Response response = PetEndPoints.findPetsByStatus(status);
        logResponse("Find Pets by Status: " + status, response);

        Assert.assertEquals(response.getStatusCode(), 200, response.asString());
        List<Map<String, Object>> pets = response.jsonPath().getList("$");
        Assert.assertNotNull(pets, "Status search response should be a JSON array.");
        Assert.assertTrue(
                pets.stream().allMatch(pet -> status.equals(pet.get("status"))),
                "Every returned pet should have status '" + status + "'.");
    }



    @Test
    public void testGetPetWithUnknownId() {
        Response response = PetEndPoints.getPet(NON_EXISTENT_PET_ID);
        logResponse("Get Pet with Unknown ID", response);

        Assert.assertEquals(response.getStatusCode(), 404, response.asString());
    }



    @Test
    public void testNameAndStatusUpdateWithUnknownId() {
        Response response = PetEndPoints.updatePetNameAndStatus(
                NON_EXISTENT_PET_ID, "Unknown Pet", "available");
        logResponse("Name and Status Update with Unknown ID", response);

        Assert.assertEquals(response.getStatusCode(), 404, response.asString());
    }

    @Test
    public void testDeletePetWithUnknownId() {
        Response response = PetEndPoints.deletePet(NON_EXISTENT_PET_ID);
        logResponse("Delete Pet with Unknown ID", response);

        Assert.assertEquals(response.getStatusCode(), 404, response.asString());
    }

    @Test(dependsOnMethods = "testCreatePet")
    public void testUploadPetImage(ITestContext context) throws IOException {
        long petId = getPetIdFromContext(context);
        File image = Files.createTempFile("pet-test-image-", ".png").toFile();
        try {
            Files.write(image.toPath(), TEST_PNG);
            Response response = PetEndPoints.uploadPetImage(petId, image, "Pet test image");
            logResponse("Upload Pet Image", response);

            Assert.assertEquals(response.getStatusCode(), 200, response.asString());
            Assert.assertEquals(response.jsonPath().getInt("code"), 200, response.asString());
            Assert.assertNotNull(response.jsonPath().getString("message"), "Upload response should include a message.");
        } finally {
            Files.deleteIfExists(image.toPath());
        }
    }

    @Test(dependsOnMethods = "testCreatePet")
    public void testWholePetUpdate(ITestContext context) {
        long petId = getPetIdFromContext(context);
        petPayload.setId(petId);
        petPayload.setName(faker.name().firstName() + "-updated-pet");
        petPayload.setStatus(faker.options().option(STATUSES));

        Response updateResponse = PetEndPoints.updatePet(petPayload);
        logResponse("Whole Pet Update", updateResponse);

        Assert.assertEquals(updateResponse.getStatusCode(), 200, updateResponse.asString());
        Assert.assertEquals(updateResponse.jsonPath().getLong("id"), petId);
        Assert.assertEquals(updateResponse.jsonPath().getString("name"), petPayload.getName());
        Assert.assertEquals(updateResponse.jsonPath().getString("status"), petPayload.getStatus());

        Response getResponse = PetEndPoints.getPet(petId);
        logResponse("Get Pet after Whole Update", getResponse);
        Assert.assertEquals(getResponse.getStatusCode(), 200, getResponse.asString());
        Assert.assertEquals(getResponse.jsonPath().getString("name"), petPayload.getName());
        Assert.assertEquals(getResponse.jsonPath().getString("status"), petPayload.getStatus());
    }

    @Test(dependsOnMethods = "testWholePetUpdate")
    public void testNameAndStatusUpdate(ITestContext context) {
        long petId = getPetIdFromContext(context);
        String updatedName = faker.name().firstName() + "-form-updated-pet";
        String updatedStatus = nextStatus(petPayload.getStatus());

        Response updateResponse =
                PetEndPoints.updatePetNameAndStatus(petId, updatedName, updatedStatus);
        logResponse("Name and Status Update", updateResponse);

        Assert.assertEquals(updateResponse.getStatusCode(), 200, updateResponse.asString());
        Assert.assertEquals(updateResponse.jsonPath().getInt("code"), 200, updateResponse.asString());

        Response getResponse = PetEndPoints.getPet(petId);
        logResponse("Get Pet after Name and Status Update", getResponse);
        Assert.assertEquals(getResponse.getStatusCode(), 200, getResponse.asString());
        Assert.assertEquals(getResponse.jsonPath().getString("name"), updatedName);
        Assert.assertEquals(getResponse.jsonPath().getString("status"), updatedStatus);
        petPayload.setName(updatedName);
        petPayload.setStatus(updatedStatus);
    }

    @Test(dependsOnMethods = "testNameAndStatusUpdate")
    public void testDeletePet(ITestContext context) {
        long petId = getPetIdFromContext(context);
        Response response = PetEndPoints.deletePet(petId);
        logResponse("Delete Pet", response);

        Assert.assertEquals(response.getStatusCode(), 200, response.asString());
        Assert.assertEquals(response.jsonPath().getInt("code"), 200, response.asString());
        deletedPetId = petId;
        createdPetId = 0;
    }

    @Test(dependsOnMethods = "testDeletePet")
    public void testDeletePetAgain() {
        Response response = PetEndPoints.deletePet(deletedPetId);
        logResponse("Delete Pet That Is Already Deleted", response);

        Assert.assertEquals(response.getStatusCode(), 404, response.asString());
    }

    @AfterClass(alwaysRun = true)
    public void deleteCreatedPet() {
        if (createdPetId > 0) {
            Response response = PetEndPoints.deletePet(createdPetId);
            logResponse("Cleanup Delete Pet", response);
            Assert.assertEquals(response.getStatusCode(), 200, response.asString());
        }
    }



    private String nextStatus(String currentStatus) {
        return List.of(STATUSES).stream()
                .filter(status -> !status.equals(currentStatus))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No alternate Pet status is configured."));
    }

    private long getPetIdFromContext(ITestContext context) {
        Object petId = context.getAttribute(PET_ID_CONTEXT_KEY);
        if (!(petId instanceof Number)) {
            throw new IllegalStateException(
                    "Pet ID is missing from TestNG context. Ensure testCreatePet runs successfully first.");
        }
        return ((Number) petId).longValue();
    }

}
