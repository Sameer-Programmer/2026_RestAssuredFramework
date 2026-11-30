package api.test;

import api.endPoints.PetEndPoints;
import api.payload.Pet;
import com.github.javafaker.Faker;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Base64;
import java.util.List;
import java.util.Map;

public class PetTests {
    private static final String[] CATEGORIES = {"Tiger", "Dog", "Cat", "Elephant", "Fox"};
    private static final String[] TAGS = {"Wild Animal", "Domestic", "Rescue", "Healthy", "Adopt"};
    private static final String[] STATUSES = {"available", "pending", "sold"};
    private static final long NON_EXISTENT_PET_ID = 0L;
    private static final byte[] TEST_PNG = Base64.getDecoder().decode(
            "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mP8/x8AAwMCAO+/lS8AAAAASUVORK5CYII=");

    private final Faker faker = new Faker();
    private Pet petPayload;
    private long createdPetId;
    private long deletedPetId;

    @BeforeClass
    public void setup() {
        petPayload = createPetPayload();
    }

    private Pet createPetPayload() {
        Pet pet = new Pet();
        Pet.Category category = new Pet.Category();
        category.setName(faker.options().option(CATEGORIES));
        pet.setCategory(category);
        pet.setName(faker.name().firstName() + "-pet");
        pet.setPhotoUrls(List.of("https://example.com/pets/" + faker.lorem().word() + ".jpg"));

        Pet.Tag tag = new Pet.Tag();
        tag.setName(faker.options().option(TAGS));
        pet.setTags(List.of(tag));
        pet.setStatus(faker.options().option(STATUSES));
        return pet;
    }

    private void logResponse(String operation, Response response) {
        System.out.println("===== " + operation + " Response =====");
        response.then().log().all();
    }

    @Test
    public void testCreatePet() {
        Response response = PetEndPoints.createPet(petPayload);
        logResponse("Create Pet", response);

        Assert.assertEquals(response.getStatusCode(), 200, response.asString());
        createdPetId = response.jsonPath().getLong("id");
        Assert.assertTrue(createdPetId > 0, "Create response should contain a generated pet ID.");
        Assert.assertEquals(response.jsonPath().getString("name"), petPayload.getName());
        Assert.assertEquals(response.jsonPath().getString("status"), petPayload.getStatus());
    }

    @Test
    public void testCreatePetWithoutRequiredName() {
        Pet invalidPet = new Pet();
        invalidPet.setPhotoUrls(List.of("https://example.com/pets/missing-name.jpg"));

        Response response = PetEndPoints.createPet(invalidPet);
        logResponse("Create Pet without Required Name", response);

        if (response.getStatusCode() == 200) {
            long unexpectedlyCreatedId = response.jsonPath().getLong("id");
            if (unexpectedlyCreatedId > 0) {
                Response cleanupResponse = PetEndPoints.deletePet(unexpectedlyCreatedId);
                logResponse("Cleanup Pet Created from Invalid Payload", cleanupResponse);
                Assert.assertEquals(cleanupResponse.getStatusCode(), 200, cleanupResponse.asString());
            }
        }
        Assert.assertEquals(response.getStatusCode(), 405, response.asString());
    }

    @Test(dependsOnMethods = "testCreatePet")
    public void testGetPetById() {
        Response response = PetEndPoints.getPet(createdPetId);
        logResponse("Get Pet by ID", response);

        Assert.assertEquals(response.getStatusCode(), 200, response.asString());
        Assert.assertEquals(response.jsonPath().getLong("id"), createdPetId);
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
    public void testFindPetsByInvalidStatus() {
        Response response = PetEndPoints.findPetsByStatus("not-a-valid-status");
        logResponse("Find Pets by Invalid Status", response);

        Assert.assertEquals(response.getStatusCode(), 400, response.asString());
    }

    @Test
    public void testGetPetWithUnknownId() {
        Response response = PetEndPoints.getPet(NON_EXISTENT_PET_ID);
        logResponse("Get Pet with Unknown ID", response);

        Assert.assertEquals(response.getStatusCode(), 404, response.asString());
    }

    @Test
    public void testWholeUpdateWithUnknownId() {
        Pet unknownPet = createPetPayload();
        unknownPet.setId(NON_EXISTENT_PET_ID);

        Response response = PetEndPoints.updatePet(unknownPet);
        logResponse("Whole Update with Unknown ID", response);

        if (response.getStatusCode() == 200) {
            long unexpectedlyCreatedId = response.jsonPath().getLong("id");
            if (unexpectedlyCreatedId > 0) {
                Response cleanupResponse = PetEndPoints.deletePet(unexpectedlyCreatedId);
                logResponse("Cleanup Unexpectedly Created Pet", cleanupResponse);
                Assert.assertEquals(cleanupResponse.getStatusCode(), 200, cleanupResponse.asString());
            }
        }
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
    public void testUploadPetImage() throws IOException {
        File image = Files.createTempFile("pet-test-image-", ".png").toFile();
        try {
            Files.write(image.toPath(), TEST_PNG);
            Response response = PetEndPoints.uploadPetImage(createdPetId, image, "Pet test image");
            logResponse("Upload Pet Image", response);

            Assert.assertEquals(response.getStatusCode(), 200, response.asString());
            Assert.assertEquals(response.jsonPath().getInt("code"), 200, response.asString());
            Assert.assertNotNull(response.jsonPath().getString("message"), "Upload response should include a message.");
        } finally {
            Files.deleteIfExists(image.toPath());
        }
    }

    @Test(dependsOnMethods = "testCreatePet")
    public void testWholePetUpdate() {
        petPayload.setId(createdPetId);
        petPayload.setName(faker.name().firstName() + "-updated-pet");
        petPayload.setStatus(faker.options().option(STATUSES));

        Response updateResponse = PetEndPoints.updatePet(petPayload);
        logResponse("Whole Pet Update", updateResponse);

        Assert.assertEquals(updateResponse.getStatusCode(), 200, updateResponse.asString());
        Assert.assertEquals(updateResponse.jsonPath().getLong("id"), createdPetId);
        Assert.assertEquals(updateResponse.jsonPath().getString("name"), petPayload.getName());
        Assert.assertEquals(updateResponse.jsonPath().getString("status"), petPayload.getStatus());

        Response getResponse = PetEndPoints.getPet(createdPetId);
        logResponse("Get Pet after Whole Update", getResponse);
        Assert.assertEquals(getResponse.getStatusCode(), 200, getResponse.asString());
        Assert.assertEquals(getResponse.jsonPath().getString("name"), petPayload.getName());
        Assert.assertEquals(getResponse.jsonPath().getString("status"), petPayload.getStatus());
    }

    @Test(dependsOnMethods = "testWholePetUpdate")
    public void testNameAndStatusUpdate() {
        String updatedName = faker.name().firstName() + "-form-updated-pet";
        String updatedStatus = nextStatus(petPayload.getStatus());

        Response updateResponse =
                PetEndPoints.updatePetNameAndStatus(createdPetId, updatedName, updatedStatus);
        logResponse("Name and Status Update", updateResponse);

        Assert.assertEquals(updateResponse.getStatusCode(), 200, updateResponse.asString());
        Assert.assertEquals(updateResponse.jsonPath().getInt("code"), 200, updateResponse.asString());

        Response getResponse = PetEndPoints.getPet(createdPetId);
        logResponse("Get Pet after Name and Status Update", getResponse);
        Assert.assertEquals(getResponse.getStatusCode(), 200, getResponse.asString());
        Assert.assertEquals(getResponse.jsonPath().getString("name"), updatedName);
        Assert.assertEquals(getResponse.jsonPath().getString("status"), updatedStatus);
        petPayload.setName(updatedName);
        petPayload.setStatus(updatedStatus);
    }

    @Test(dependsOnMethods = "testNameAndStatusUpdate")
    public void testDeletePet() {
        Response response = PetEndPoints.deletePet(createdPetId);
        logResponse("Delete Pet", response);

        Assert.assertEquals(response.getStatusCode(), 200, response.asString());
        Assert.assertEquals(response.jsonPath().getInt("code"), 200, response.asString());
        deletedPetId = createdPetId;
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


}
