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
        Pet pet = PetPayloadBuilder.createPetPayload(categoryName, petName, photoUrl, tagName, status);

        Response response = PetEndPoints.createPet(pet);
        response.then().log().all();
        long petId = response.jsonPath().getLong("id");
        // I want to capture the pet id with help of itest context
        context.setAttribute("petId_"+caseId, petId);
        Assert.assertEquals(response.getStatusCode(), 200, response.asString());
        Assert.assertEquals(response.jsonPath().getString("name"), petName);
        Assert.assertEquals(response.jsonPath().getString("status"), status);

    }

}
/*
Part	Meaning
"petId_" + caseId	Key
petId	Value
 */